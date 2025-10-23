package com.Shipping.kafka.consumers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.Inventory.model.InventoryReservedEvent;
import com.Shipping.servcies.ShippingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class InventoryConsumer {
	
	@Autowired
	private ShippingService shippingService;
	
	@KafkaListener(
			topics = "${app.kafka.topic.inventory-reserved}",
			groupId = "${spring.kafka.consumer.group-id}"
	)
	public void consumeInventory(InventoryReservedEvent inventory) {
		log.info("Received InventoryReservedEvent for order {}", inventory.getOrderId());
		try {
			shippingService.scheduleShipment(inventory);
		}catch(Exception e) {
			log.error("Shipping Failed Error for order id {}. Full stack trace:", inventory.getOrderId(), e);		}
	}
}

/*
#Incoming events
app.kafka.topic.inventory-reserved=inventory-reserved9
#outgoing consumer
spring.kafka.consumer.group-id=shipping-service-group9

*/