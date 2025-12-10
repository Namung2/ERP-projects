package com.erp.approvalprocessing.grpc;

import com.erp.approval.grpc.ApprovalGrpc;
import com.erp.approval.grpc.ApprovalResultRequest;
import com.erp.approval.grpc.ApprovalResultResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
@Slf4j
public class ApprovalGrpcClient {

    @Value("${grpc.client.approval-request.address:localhost:9082}")
    private String approvalRequestAddress;

    private ManagedChannel channel;
    private ApprovalGrpc.ApprovalBlockingStub blockingStub;

    @PostConstruct
    public void init() {
        // gRPC 채널 생성
        String[] parts = approvalRequestAddress.replace("static://", "").split(":");
        String host = parts[0];
        int port = Integer.parseInt(parts[1]);

        channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();

        blockingStub = ApprovalGrpc.newBlockingStub(channel);

        log.info("gRPC Client initialized: target={}", approvalRequestAddress);
    }

    @PreDestroy
    public void cleanup() {
        if (channel != null && !channel.isShutdown()) {
            channel.shutdown();
            log.info("gRPC Client channel shutdown");
        }
    }

    /**
     * 결재 결과를 Approval Request Service에 전송
     */
    public void sendApprovalResult(Integer requestId, Integer step, Integer approverId, String status) {
        log.info("Sending approval result: requestId={}, step={}, approverId={}, status={}",
                requestId, step, approverId, status);

        try {
            ApprovalResultRequest request = ApprovalResultRequest.newBuilder()
                    .setRequestId(requestId)
                    .setStep(step)
                    .setApproverId(approverId)
                    .setStatus(status)  // "approved" or "rejected"
                    .build();

            ApprovalResultResponse response = blockingStub.returnApprovalResult(request);

            log.info("Result sent successfully: requestId={}, response={}", requestId, response.getStatus());

        } catch (Exception e) {
            log.error("Failed to send approval result: requestId={}, error={}", requestId, e.getMessage(), e);
            throw new RuntimeException("Failed to send approval result", e);
        }
    }
}