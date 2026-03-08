# Build stage: need demo-proto and mvnw from repo root.
# Use linux/amd64; we install protoc and run it manually so gRPC code is generated reliably.
FROM --platform=linux/amd64 eclipse-temurin:17-jdk AS builder
RUN apt-get update && apt-get install -y --no-install-recommends curl unzip && rm -rf /var/lib/apt/lists/*
WORKDIR /build

COPY mvnw .
COPY .mvn ./.mvn
COPY demo-proto demo-proto
COPY payment-service payment-service
RUN chmod +x mvnw

# Install protoc and protoc-gen-grpc-java for linux-x86_64 from Maven Central (reliable in Docker).
RUN curl -sL -o /tmp/protoc https://repo.maven.apache.org/maven2/com/google/protobuf/protoc/3.25.1/protoc-3.25.1-linux-x86_64.exe \
    && chmod +x /tmp/protoc \
    && curl -sL -o /tmp/grpc_java_plugin https://repo.maven.apache.org/maven2/io/grpc/protoc-gen-grpc-java/1.63.0/protoc-gen-grpc-java-1.63.0-linux-x86_64.exe \
    && chmod +x /tmp/grpc_java_plugin

RUN mkdir -p /build/demo-proto/target/generated-sources/protobuf/java /build/demo-proto/target/generated-sources/protobuf/grpc-java \
    && /tmp/protoc \
        --java_out=/build/demo-proto/target/generated-sources/protobuf/java \
        --plugin=protoc-gen-grpc_java=/tmp/grpc_java_plugin \
        --grpc_java_out=/build/demo-proto/target/generated-sources/protobuf/grpc-java \
        --proto_path=/build/demo-proto/src/main/proto \
        /build/demo-proto/src/main/proto/order.proto

# Build demo-proto (skip Maven proto plugin; we generated above) then payment-service.
RUN ./mvnw -f demo-proto/pom.xml install -DskipTests -DskipProto=true && \
    ./mvnw -f payment-service/pom.xml package -DskipTests

# Run stage (curl for healthcheck)
FROM eclipse-temurin:17-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app

COPY --from=builder /build/payment-service/target/*.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
