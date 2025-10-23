														Bootcamp | OMS On-Boarding
														==========================
1.  Spring Boot Kickoff:
	-------------------
	1. created the project using the spring initializer in the eclipse and added the required dependencies.
	2. configured the application.properties and changed the port of the serverand created a simple hello end point which returns hello
	3. created the entity,repository and service in this i checked the conditons of null,email and mobile phone validation and the contoller to trigger the endpoints.

2. Apache Kafka Fundamentals:
   -------------------------
    1. created the docker-compose.yml file with kafka and zookeeper and i have run using docker-compose up -d and created two projects producer and consumer
    2. the topic name i have configured in the application.properties order.created and i have run the both applications and i sent the message and the consumer 
	  consumed it and all this i have monitored using the offset explorer.
	  
3. Avro + Schema Registry:
   -----------------------
    1. for the above created containers i have added the schemaregistry and kafka ui containers using the network name so they can communicate and the schemaregistry
	   and kafka-ui containers are running.
	2. I have created the avro file for the OrderCreatedEvent and added the required dependencies to generate avro class to use in project
	3. I have created the project in which it contains both producer and consumer and i have sent the OrderCreatedEvent and the consumer consumed it i can monitor 
	   it using the kafka-ui and if we change the shema then u can compare both the versions.
	 
4. DocumentDB / MongoDB:
   --------------------
    1. I have added the mongo and mongoexpress containers for the above network and created the containers and i have run it.
    2. created the model class with OrderLifecycleDocument ,OrderEvent which contains the event details and i am storing only the events of 4. orderPlaced, orderPaid, orderShipped.
       and i have created the repository and controllers for triggering the end point.
	3. In the service class i generated the order id and stored the order in monogdb and stored as orderplaced event and then for orderpaid i have checked if the 
	   order is placed or not and order is not paid for not paying again in the same way i checked for the order-shipped and all of them i stored in the mongodb.
	   
5. Combine All Together(order-service):
   ------------------------------------
    1. for the above containers group i have added the postgres and added the dependencies required for the project 
    2. i am accepting the json and i am checking conditions of null and required conditions and i am Persisting to Postgres and generating the orderid and then 
	  emiting the OrderCreatedEvent and storing the event in the mongodb.

6. Understand Docker & containerization:
   ------------------------------------
    1. for the above order service project i have created the docker file using OpenJDK base image and i have Build using the docker build -t order-service 
      and docker image is genereted and i have used that image to create the container with same network as above projects 
	2. I run the all contianers then published OrderCreatedEvent using the Postman and i have observed how all the services react inside containers

7. Event Handling + Retry Logic( payment-service): 
   -----------------------------------------------
    1. I have used the above order service to Consume orderCreatedevent and all the containers which are all running after consuming the orderCreatedevent i have 
      simulated the payment processing using the sleep and random success/fail and each retry i am storing it in the mongodb collection and the final status
	  i am storing in the postgres and mongodb and produced PaymentProessedEvent or PaymentFailedEvent depending on the random function
	  
8. Saga Flow (Orchestration/Inventory service):
   --------------------------------------------
    1. I have created the Inventory service in which it listens for the PaymentProcessedEvent and i am creating one table for the inventory in the postgres for 
	   inventory check and i am checking the inventory in the inventory table and depending on that i am emitting InventoryReserveRequestedEvent or orderCancelledevent
	   and storing the state in mongdb.

9.	Saga Flow (Choreography):
    -------------------------
	1. In this i have created four services order-service,payment-service,inventory-service and shipping-service each service listens to events and reacts autonomously
	   i have used the kafka to communicate between each service.
	2. the first service is order service in which i am accepting the order json from the controller and i am checking the required conditions and added the 
	   email field which is requiered for the notification service after the shipping service and items to check for the inventory and the address for shipping 
	   the order and status as created and i have create the order using the psotgres and i have sent the ordercreatedevent and stored the required details in the 
	   mongdb and i have seen the ordercreatedevent in the kafka-ui and status as created.
	3. the second service is payment-service which listens for the event ordercreatedevent sent by the order service and in the payment service i have created the 
	   logic of payment processed/failed as the same in the onw i have done in the activity 7 and created the avro classes for payment-processed/failed,orderCreatedevent
	   created the prodcuers and consumers and in the payment failed i have added the reason why payment failed and in the payment processed i have added the required 
	   fields and generated the payment id and customer email should be propogate to each service as the notification-service needed to send the email to customer and 
	   items for the inventory service for checking the inventory and the address for shipping service and orderDate when it created. and status is stored as processed 
	   if the payment is processed or it is stored as payment-failed in the mongodb.
	4. the third service is inventory-service which listens for the payment-processed event and checks the inventory table for inventory and depending on that inventory-
	   reserved or reserve-failed event is produced and in the inventory-reserve-failed event I have added the reason which inventory is not available and in the 
	   inventory-reserve event i sent the email for notification-service and address for shipping-service and store the stauts and allocated.
    5. the last service is shipping service in which it listens for the inventory-reserve event and produces the ShipmentCreatedEvent with the shipmentId,email,
	   carrier(bluedart/Delhivery),trackingNumber, shipmentDate which is set to now and estimatedDeliveryDate current date plus random 3 to 5 days and then the 
	   ShipmentCreatedEvent is emitted and we store the status as shipped.
	   
10. End-to-End Workflow:
    --------------------
	1. In the above activity i have checked the independent services if it is working or not in this activity i am implementing the full order workflow by running 
	   all the projects and then i have send the json for the order service it creates the order and it will publish the orderCreatedevent and payment-service 
	   listens for the orderCreatedevent and processes payment and emits result and then the inventory-service listend for payment-processed event and then it 
	   resevers inventory and it will publish inventory-reserve or inventory-reserve-failed depending on the inventory and the shippping service will listen for the 
	   InventoryReserveRequestedEvent and schedules shipment in this each step consumes event and perform some action and emits next event and updates the state in 
	   mongodb for order-service : created,payment-service : processed,inventory-service : allocated,shipping-service : shipped.

11. Add a Notification Feature (Optional):
    --------------------------------------
	1. first i have created the mailhog container with above containers network in which it can communicate with above containers and it acts as a fake smtp server
	   in which instead of sending the email to the user we can see the email in the ui and i have added the dependencies and configurtions required and using the 
       javaMailSender i am sending the email with the subject and body.
	2. we will subscibe to the orderShipped event and in that it contains the email of the customer to send email by using the above email we will send the email
	   we will monitor it using the mailhog port and see the email in the browser and store the notification logs in the mongodb.