package com.erp.approvalprocessing.config;

import com.erp.approvalprocessing.grpc.ApprovalGrpcServer;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class GrpcServerConfig {

    @Value("${grpc.server.port:9083}")
    private int grpcPort;

    private final ApprovalGrpcServer approvalGrpcServer;
    private Server server;

    @PostConstruct
    public void startGrpcServer() throws IOException {
        server = ServerBuilder.forPort(grpcPort)
                .addService(approvalGrpcServer)
                .build()
                .start();

        log.info("gRPC Server started on port: {}", grpcPort);

        // JVM 종료 시 gRPC 서버도 종료
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutting down gRPC server...");
            if (server != null) {
                server.shutdown();
            }
        }));
    }

    @PreDestroy
    public void stopGrpcServer() {
        if (server != null && !server.isShutdown()) {
            server.shutdown();
            log.info("gRPC Server stopped");
        }
    }
}