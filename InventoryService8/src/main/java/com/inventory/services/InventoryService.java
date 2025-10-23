package com.inventory.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.inventory.kafka.producers.InventoryEventProducer;
import com.inventory.model.InventoryReserveRequestedEvent;
import com.inventory.model.InventoryStatus;
import com.inventory.model.Item;
import com.inventory.model.OrderCancelledEvent;
import com.inventory.model.OrderStatus;
import com.inventory.mongodb.models.OrderSagaState;
import com.inventory.mongodb.repositories.OrderSagaRepository;
import com.inventory.postgres.model.Inventory;
import com.inventory.postgres.repositories.InventoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryService {

	@Autowired
    private InventoryRepository inventoryRepo;
   
	@Autowired
	private OrderSagaRepository sagaRepo;
	
	@Autowired
	private InventoryEventProducer eventProducer;

    public boolean isInventoryAvailable(List<Item> items) {
        for (Item item : items) {
            Inventory inv = inventoryRepo.findById(item.getProductId().toString()).orElse(null);
            if (inv == null || inv.getQuantity() < item.getQuantity()) {
                return false;
            }
        }
        return true;
    }

    @Transactional
    public void processPaymentEvent(String orderId, String paymentId, double amount, List<Item> items) {

    	//1 .Validation of the fields
    	if(!StringUtils.hasText(orderId)) {
    		throw new IllegalArgumentException("order id cannot be null or empty");
    	}
    	if(!StringUtils.hasText(paymentId)) {
    		throw new IllegalArgumentException("payment id cannot be null or empty");
    	}
    	if(!paymentId.toLowerCase().startsWith("paid")) {
    		throw new IllegalArgumentException("payment is not paid for the order");
    	}
    	
    	 if (amount <= 0.0) {
             throw new IllegalArgumentException("amount must be greater than 0");
         }
    	
    	// 2. Main Logic
        if (isInventoryAvailable(items)) {
            // Inventory available
            InventoryReserveRequestedEvent reserveEvent = InventoryReserveRequestedEvent.newBuilder()
                    .setOrderId(orderId)
                    .setPaymentId(paymentId)
                    .setAmount(amount)
                    .setItems(items)
                    .setStatus(InventoryStatus.ALLOCATED)
                    .build();

            eventProducer.sendInventoryReserveEvent(reserveEvent);
            saveSagaState(orderId, "ALLOCATED");

        } else {
            // Inventory not available
            OrderCancelledEvent cancelledEvent = OrderCancelledEvent.newBuilder()
                    .setOrderId(orderId)
                    .setReason("Inventory not available")
                    .setTimestamp(System.currentTimeMillis())
                    .setStatus(OrderStatus.CANCELLED)
                    .build();

            eventProducer.sendOrderCancelledEvent(cancelledEvent);
            saveSagaState(orderId, "CANCELLED");
        }
    }

    @Transactional
    public void saveSagaState(String orderId, String status) {
        OrderSagaState saga = sagaRepo.findById(orderId).orElse(new OrderSagaState());
        saga.setOrderId(orderId);
        saga.setStatus(status);
        sagaRepo.save(saga);
    }
}