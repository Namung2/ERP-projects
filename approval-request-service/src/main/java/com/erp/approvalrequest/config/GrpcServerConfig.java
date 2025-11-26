package com.erp.approvalrequest.config;

import com.erp.approvalrequest.grpc.ApprovalGrpcServer;
import io.grpc.ServerBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class GrpcServerConfig {

    private final ApprovalGrpcServer approvalGrpcServer;

    @Value("${grpc.server.port:9082}")
    private int grpcServerPort;

    @Bean
    public io.grpc.Server grpcServer() throws Exception {
        io.grpc.Server server = ServerBuilder
                .forPort(grpcServerPort)
                .addService(approvalGrpcServer)
                .build();

        server.start();

        log.info("gRPC Server started on port: {}", grpcServerPort);

        // Shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutting down gRPC server");
            server.shutdown();
        }));

        return server;
    }
}