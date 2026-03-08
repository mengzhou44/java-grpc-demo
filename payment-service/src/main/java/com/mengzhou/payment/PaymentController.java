package com.mengzhou.payment;

import com.mengzhou.demo.proto.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final OrderClientService orderClientService;

    public PaymentController(OrderClientService orderClientService) {
        this.orderClientService = orderClientService;
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable String orderId) {
        try {
            Order order = orderClientService.getOrderById(orderId);
            if (order == null) {
                return ResponseEntity.status(404).body("Order not found");
            }
            return ResponseEntity.ok(OrderResponse.from(order));
        } catch (Exception e) {
            return ResponseEntity.status(503)
                    .body("Failed to get order from order-service: " + e.getMessage());
        }
    }
}
