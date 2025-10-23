package com.order.services;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.io.JsonEncoder;
import org.apache.avro.specific.SpecificDatumWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.order.model.OrderCreatedEvent;
import com.order.mongo.model.OrderSaga;
import com.order.mongo.repositories.OrderSagaRepository;
import com.order.postgres.model.Order;
import com.order.postgres.model.OutBox;
import com.order.postgres.repositories.OrderRepository;
import com.order.postgres.repositories.OutboxEventRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
	
    @Autowired
    private OrderRepository orderRepo;
	
    @Autowired
    private OrderSagaRepository orderSagaRepo;
	
    @Autowired
    private OutboxEventRepository outboxEventRepository;

    private static final SpecificDatumWriter<OrderCreatedEvent> WRITER = 
            new SpecificDatumWriter<>(OrderCreatedEvent.getClassSchema());
	
    @Transactional 
    public Order createOrder(Order order) {
		
        // --- 1. Validation Logic ---
        if(order.getItems() == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
		
        order.setStatus("Created");
        double totalAmount = order.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
		
        if(totalAmount <= 0){
            throw new IllegalArgumentException("Total amount must be greater than 0");
        }
		
        order.setTotalAmount(totalAmount);
        order.setOrderDate(LocalDateTime.now().toString());
		
        // --- 2. Save NEW Order to Postgres ---
        Order savedOrder = orderRepo.save(order);
		
        // --- 3. Save NEW Saga State to Mongo ---
        OrderSaga saga = OrderSaga.builder()
                .orderId(savedOrder.getOrderId())
                .status("ORDER_CREATED")
                .lastUpdated(Instant.now())
                .build();
        orderSagaRepo.save(saga);
		
        // --- 4. Publish the event with replayId = null ---
        publishOrderEvent(savedOrder, null); 

        return savedOrder;
    }

    @Transactional
    public Order replayOrder(Order order) {
        // --- 1. Validation Logic ---
        if (order.getOrderId() == null || order.getOrderId() <= 0) {
            throw new IllegalArgumentException("Must provide a valid 'orderId' in the request body for a replay");
        }
        if (order.getItems() == null || order.getItems().isEmpty()) {
            throw new IllegalArgumentException("Must provide 'items' in the request body for a replay");
        }

        // --- THIS IS THE FIX ---
        // Re-calculate the total amount from the items,
        // just in case it's missing from the replay request.
        double totalAmount = order.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
        if (totalAmount <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than 0");
        }
        order.setTotalAmount(totalAmount); // Set the calculated amount on the object
        // --- END OF FIX ---

        // --- 2. Generate a replayId string ---
        String replayId = "replay-" + UUID.randomUUID().toString();

        // --- 3. Save new Saga state to see the replay ---
        OrderSaga saga = OrderSaga.builder()
                .orderId(order.getOrderId())
                .status("ORDER_REPLAY_SIMULATED")
                .lastUpdated(Instant.now())
                .build();
        orderSagaRepo.save(saga);

        // --- 4. Publish the event with the replayId string ---
        publishOrderEvent(order, replayId);

        return order;
    }

    private void publishOrderEvent(Order order, String replayId) {
        OrderCreatedEvent event = buildAvroEvent(order, order.getItems(), replayId);

        String eventPayload = serialize(event);    

        if (eventPayload == null) {
            throw new RuntimeException("Failed to serialize Avro event for orderId: " + order.getOrderId());
        }

        OutBox outboxEvent = new OutBox (
                UUID.randomUUID(),
                "ORDER_CREATED",
                order.getOrderId(), 
                Instant.now(),
                eventPayload
        );
        outboxEventRepository.save(outboxEvent);
    }

    private OrderCreatedEvent buildAvroEvent(Order order, 
                                             List<com.order.postgres.model.OrderItemDto> itemDtos, 
                                             String replayId) {
        
        List<com.order.model.OrderItem> avroItems = itemDtos.stream()
            .map(itemDto -> com.order.model.OrderItem.newBuilder()
                    .setProductId(itemDto.getProductId())
                    .setQuantity(itemDto.getQuantity())
                    .setPrice(itemDto.getPrice())
                    .build())
            .collect(Collectors.toList());

        return OrderCreatedEvent.newBuilder()
            .setOrderId(order.getOrderId())
            .setCustomerId(order.getCustomerId())
            .setEmail(order.getEmail())
            .setTotalAmount(order.getTotalAmount()) // This line will no longer fail
            .setItems(avroItems)
            .setAddress(order.getAddress())
            .setOrderDate(order.getOrderDate())
            .setTimestamp(System.currentTimeMillis())
            .setStatus(order.getStatus())
            .setReplayId(replayId)
            .build();
    }

    private String serialize(OrderCreatedEvent event) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            JsonEncoder encoder = EncoderFactory.get().jsonEncoder(OrderCreatedEvent.getClassSchema(), out);
            
            WRITER.write(event, encoder);
            encoder.flush();
            out.close();
            return new String(out.toByteArray());
        } catch (IOException e) {
            System.err.println("Failed to serialize Avro event: " + e.getMessage());
            return null;
        }
    }
}