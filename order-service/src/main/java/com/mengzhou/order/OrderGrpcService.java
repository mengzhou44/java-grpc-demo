package com.mengzhou.order;

import com.mengzhou.demo.proto.GetOrderRequest;
import com.mengzhou.demo.proto.Order;
import com.mengzhou.demo.proto.OrderServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class OrderGrpcService extends OrderServiceGrpc.OrderServiceImplBase {

    @Override
    public void getOrder(GetOrderRequest request, StreamObserver<Order> responseObserver) {
        try {
            String orderId = request.getOrderId();
            if (orderId == null || orderId.isBlank()) {
                responseObserver.onError(Status.INVALID_ARGUMENT.withDescription("order_id is required").asRuntimeException());
                return;
            }
            Order order = Order.newBuilder()
                    .setOrderId(orderId)
                    .setCustomerId("customer-" + orderId)
                    .setStatus("CONFIRMED")
                    .setTotalAmount(99.99)
                    .build();
            responseObserver.onNext(order);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }
}
