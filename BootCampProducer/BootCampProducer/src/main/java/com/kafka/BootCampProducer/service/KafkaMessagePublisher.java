package com.kafka.BootCampProducer.service;

import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

@Service
public class KafkaMessagePublisher {

	@Autowired
	private KafkaTemplate<String,Object> kafkaTemplate;
	
	//KafkaTemplate it is spring class used for send message to kafka topic
	// we are passing message from controller
	public void sendMessageToTopic(String message) {
		
		// we can inject template through that we can talk with kafka
		CompletableFuture<SendResult<String, Object>>	feature = kafkaTemplate.send("order.created",message);
		
		feature.whenComplete((result,ex)->
		{
			if (ex==null)
			{
				System.out.println("Sent Message: " + message + 
						" to the topic: " + result.getRecordMetadata().topic() +
					    " with offset: " + result.getRecordMetadata().offset());
			}
			else
			{
				System.out.println("Unable to sent message: "+ message + " due to: "+ex.getMessage());
			}
		});
	}
}