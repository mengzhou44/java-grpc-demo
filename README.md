# java-grpc-demo

Order service (gRPC server) + Payment service (gRPC client, REST API). No service discovery by default; payment-service uses a static or DNS address to reach order-service.

## Run locally

1. Build and run order-service (port 8081 HTTP, 9090 gRPC), then payment-service (port 8082).
2. Payment-service is configured with `static://localhost:9090` for the order-service gRPC client.

## Run with Docker Compose

```bash
docker-compose up --build -d
```

- order-service: 8081 (HTTP), 9090 (gRPC)
- payment-service: 8082 (REST)

```bash
curl http://localhost:8082/payment/order/123
```

## Horizontal scaling (e.g. Kubernetes)

When you scale **order-service** to multiple pods:

- **Option A – Use Kubernetes DNS (recommended)**  
  Point the gRPC client at the service name so the platform or gRPC can load-balance:
  - Set `grpc.client.order-service.address=dns:///order-service:9090` (same namespace) or use the full DNS name for another namespace.
  - Activate the `k8s` profile in payment-service so it uses DNS + round_robin:  
    `spring.profiles.active=k8s` (or set in your K8s deployment).

- **Option B – Headless Service for client-side LB**  
  For gRPC round-robin across pod IPs (not just the Service VIP):
  - Define a **headless** Service for order-service (`clusterIP: None`).
  - K8s DNS then returns multiple A records (one per pod).
  - With `application-k8s.yml` (profile `k8s`), the client uses `dns:///order-service:9090` and `default-load-balancing-policy: round_robin`, so calls are spread across all order-service pods.

So: no Eureka needed; for scaling you use **DNS** (and optionally a headless Service + round_robin).
