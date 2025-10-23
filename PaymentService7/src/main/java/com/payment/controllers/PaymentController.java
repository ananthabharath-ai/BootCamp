package com.payment.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.payment.model.OrderCreatedEvent;
import com.payment.services.PaymentService;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /*
     	An end point to manually trigger the payment processing logic.
        This is useful for testing or re processing failed orders.
     	orderEvent The details of the order to process.
        A response entity indicating the result of the initial attempt.
    */
    @PostMapping("/process")
    public ResponseEntity<?> processPaymentManually(@RequestBody OrderCreatedEvent orderEvent) {
        try {
            paymentService.processPayment(orderEvent);

            Map<String, String> successResponse = Map.of(
                    "status", "202 Accepted",
                    "message", "Payment processing initiated for orderId: " + orderEvent.getOrderId()
            );
            return new ResponseEntity<>(successResponse, HttpStatus.ACCEPTED);

        } catch (IllegalArgumentException ie) {
            // This specifically catches bad data sent by the client like the fields are missing
            log.warn("Bad request for processPaymentManually: {}", ie.getMessage());

            Map<String, String> errorResponse = Map.of(
                    "status", String.valueOf(HttpStatus.BAD_REQUEST.value()),
                    "error", HttpStatus.BAD_REQUEST.getReasonPhrase(),
                    "message", ie.getMessage() // Return the specific validation message
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

        } catch (Exception e) {
            log.error("Internal Server Error during processPaymentManually for orderId: {}", orderEvent.getOrderId(), e);

            Map<String, String> errorResponse = Map.of(
                    "status", String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    "error", HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                    "message", "An unexpected internal error occurred while trying to process the payment."
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}



/*
```

### What Changed and Why?

1.  **Added a Specific `catch` Block:** There are now two `catch` blocks, ordered from most specific to most general.
    * `catch (IllegalArgumentException ie)`: This block will **only** execute if the `PaymentService` throws an `IllegalArgumentException`, which it does for your validation checks (null fields, amount <= 0, wrong status).
    * `catch (Exception e)`: This block now acts as a safety net, catching any **other** unexpected server-side error, such as a database connection failure or a Kafka broker being down.

2.  **Appropriate HTTP Status Codes:**
    * The `IllegalArgumentException` now correctly returns a **`400 Bad Request`**, signaling that the client sent invalid data.
    * Any other exception correctly returns a **`500 Internal Server Error`**, signaling that something went wrong on the server.

### Example Error Responses

**Before (Unhelpful):**
If you sent a request with `totalAmount: 0`, you would get a generic 500 error.

**After (Helpful and Correct):**
Now, if you send a request with `totalAmount: 0`, you will get this clear and actionable response:

* **Status:** `400 Bad Request`
* **Body:**
    ```json
    {
        "status": "400",
        "error": "Bad Request",
        "message": "Total Amount must be a positive number."
    }
## How This Works
1.  **`@RestController` and `@RequestMapping("/payment")`**: This sets up the class to handle web requests at the `/payment` path.
2.  **`@PostMapping("/process")`**: This creates a new endpoint that listens for `POST` requests at `/payment/process`.
3.  **`@RequestBody OrderCreatedEvent orderEvent`**: This tells Spring to take the JSON you send in the request body and automatically convert it into an `OrderCreatedEvent` Java object.
4.  **`paymentService.processPayment(orderEvent)`**: The controller then simply calls the **exact same `PaymentService` method** that your Kafka consumer uses. This is the key part—it reuses all your existing logic, including the payment simulation, the `@Retryable` logic, the database saves, and the final Kafka event production.

### How to Send the Request with `curl`

You can now trigger the entire process by sending a `POST` request to this new endpoint. Open your Command Prompt (CMD) and run the following command:

```bash
curl -X POST http://localhost:8086/payment/process ^
-H "Content-Type: application/json" ^
-d "{
    \"orderId\": \"ORD01\",
    \"customerId\": \"CUST2002\",
    \"orderDate\": \"2002-05-01\",
    \"totalAmount\": 4564.67,
    \"address\": \"Hebbal,Banglore, India\",
    \"status\": \"PROCESSED\"
}"
*/