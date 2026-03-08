package com.mengzhou.payment;

import com.mengzhou.demo.proto.Order;

public record OrderResponse(String orderId, String customerId, String status, double totalAmount) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getOrderId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount()
        );
    }
}
