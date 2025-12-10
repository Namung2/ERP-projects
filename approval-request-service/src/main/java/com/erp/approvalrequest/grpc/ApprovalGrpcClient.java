package com.erp.approvalrequest.grpc;

import com.erp.approval.grpc.ApprovalGrpc;
import com.erp.approval.grpc.ApprovalRequest;
import com.erp.approval.grpc.ApprovalResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ApprovalGrpcClient {

    @Value("${grpc.client.approval-processing.address:localhost:9083}")
    private String processingServiceAddress;

    private ManagedChannel channel;
    private ApprovalGrpc.ApprovalBlockingStub blockingStub;

    @PostConstruct
    public void init() {
        // gRPC 채널 생성
        String[] parts = processingServiceAddress.replace("static://", "").split(":");
        String host = parts[0];
        int port = Integer.parseInt(parts[1]);

        channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();

        blockingStub = ApprovalGrpc.newBlockingStub(channel);

        log.info("gRPC Client initialized: target={}", processingServiceAddress);
    }

    @PreDestroy
    public void cleanup() {
        if (channel != null && !channel.isShutdown()) {
            channel.shutdown();
            log.info("gRPC Client channel shutdown");
        }
    }

    /**
     * Approval Processing Service로 결재 요청 전송
     */
    public void sendApprovalRequest(com.erp.approvalrequest.entity.ApprovalRequest approval) {
        log.info("Sending approval request to Processing Service: requestId={}, title={}",
                approval.getRequestId(), approval.getTitle());

        try {
            // Entity를 gRPC 메시지로 변환
            ApprovalRequest grpcRequest = ApprovalRequest.newBuilder()
                    .setRequestId(approval.getRequestId())
                    .setRequesterId(approval.getRequesterId())
                    .setTitle(approval.getTitle())
                    .setContent(approval.getContent())
                    .addAllSteps(approval.getSteps().stream()
                            .map(step -> com.erp.approval.grpc.Step.newBuilder()
                                    .setStep(step.getStep())
                                    .setApproverId(step.getApproverId())
                                    .setStatus(step.getStatus())
                                    .build())
                            .collect(Collectors.toList()))
                    .build();

            // gRPC 호출
            ApprovalResponse response = blockingStub.requestApproval(grpcRequest);

            log.info("Approval request sent successfully: requestId={}, response={}",
                    approval.getRequestId(), response.getStatus());

        } catch (Exception e) {
            log.error("Failed to send approval request: requestId={}, error={}",
                    approval.getRequestId(), e.getMessage(), e);
            throw new RuntimeException("Failed to send approval request to Processing Service", e);
        }
    }
}