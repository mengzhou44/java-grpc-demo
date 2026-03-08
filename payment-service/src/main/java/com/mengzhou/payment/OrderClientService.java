package com.mengzhou.payment;

import com.mengzhou.demo.proto.GetOrderRequest;
import com.mengzhou.demo.proto.Order;
import com.mengzhou.demo.proto.OrderServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
public class OrderClientService {

    @GrpcClient("order-service")
    private OrderServiceGrpc.OrderServiceBlockingStub orderServiceStub;

    public Order getOrderById(String orderId) {
        GetOrderRequest request = GetOrderRequest.newBuilder().setOrderId(orderId).build();
        return orderServiceStub.getOrder(request);
    }
}
