package com.erp.approvalprocessing.grpc;

import com.erp.approval.grpc.ApprovalGrpc;
import com.erp.approval.grpc.ApprovalRequest;
import com.erp.approval.grpc.ApprovalResponse;
import com.erp.approvalprocessing.model.PendingApproval;
import com.erp.approvalprocessing.service.InMemoryQueueService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApprovalGrpcServer extends ApprovalGrpc.ApprovalImplBase {

    private final InMemoryQueueService queueService;

    /**
     * Approval Request Service로부터 결재 요청을 받는 gRPC 메서드
     */
    @Override
    public void requestApproval(ApprovalRequest request,
                                StreamObserver<ApprovalResponse> responseObserver) {

        log.info("Received approval request: requestId={}, title={}",
                request.getRequestId(), request.getTitle());

        try {
            // 1. 첫 번째 pending 단계 찾기
            Integer currentApproverId = findFirstPendingApproverId(request);

            if (currentApproverId == null) {
                log.warn("No pending approver found for requestId={}", request.getRequestId());

                ApprovalResponse response = ApprovalResponse.newBuilder()
                        .setStatus("no_pending_approver")
                        .build();

                responseObserver.onNext(response);
                responseObserver.onCompleted();
                return;
            }

            // 2. PendingApproval 객체 생성
            PendingApproval pendingApproval = convertToPendingApproval(request);

            // 3. In-Memory Queue에 저장
            queueService.addToQueue(currentApproverId, pendingApproval);

            log.info("Approval request stored in queue: approverId={}, requestId={}",
                    currentApproverId, request.getRequestId());

            // 4. 응답 반환
            ApprovalResponse response = ApprovalResponse.newBuilder()
                    .setStatus("received")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Failed to process approval request: requestId={}, error={}",
                    request.getRequestId(), e.getMessage());

            responseObserver.onError(e);
        }
    }

    /**
     * 첫 번째 pending 단계의 approverId 찾기
     */
    private Integer findFirstPendingApproverId(ApprovalRequest request) {
        return request.getStepsList().stream()
                .filter(step -> "pending".equals(step.getStatus()))
                .map(com.erp.approval.grpc.Step::getApproverId)
                .findFirst()
                .orElse(null);
    }

    /**
     * gRPC 메시지를 In-Memory 모델로 변환
     */
    private PendingApproval convertToPendingApproval(ApprovalRequest request) {
        List<PendingApproval.StepInfo> steps = request.getStepsList().stream()
                .map(step -> PendingApproval.StepInfo.builder()
                        .step(step.getStep())
                        .approverId(step.getApproverId())
                        .status(step.getStatus())
                        .build())
                .collect(Collectors.toList());

        return PendingApproval.builder()
                .requestId(request.getRequestId())
                .requesterId(request.getRequesterId())
                .title(request.getTitle())
                .content(request.getContent())
                .steps(steps)
                .build();
    }
}