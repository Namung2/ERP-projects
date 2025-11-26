package com.erp.approvalprocessing.service;

import com.erp.approvalprocessing.dto.ProcessingRequest;
import com.erp.approvalprocessing.grpc.ApprovalGrpcClient;
import com.erp.approvalprocessing.model.PendingApproval;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProcessingService {

    private final InMemoryQueueService queueService;
    private final ApprovalGrpcClient grpcClient;

    /**
     * 결재자의 대기 목록 조회
     */
    public List<PendingApproval> getPendingApprovals(Integer approverId) {
        log.info("Fetching pending approvals for approverId={}", approverId);
        return queueService.getQueueByApproverId(approverId);
    }

    /**
     * 결재 처리 (승인/반려)
     */
    public void processApproval(ProcessingRequest request) {
        log.info("Processing approval: approverId={}, requestId={}, action={}",
                request.getApproverId(), request.getRequestId(), request.getAction());

        // 1. 대기열에서 해당 결재 찾기
        PendingApproval approval = queueService.findApproval(
                        request.getApproverId(),
                        request.getRequestId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Approval not found: requestId=" + request.getRequestId()));

        // 2. 현재 처리할 단계 찾기
        PendingApproval.StepInfo currentStep = approval.getSteps().stream()
                .filter(step -> step.getApproverId().equals(request.getApproverId()))
                .filter(step -> "pending".equals(step.getStatus()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No pending step for approverId=" + request.getApproverId()));

        // 3. 액션 검증
        if (!"approve".equals(request.getAction()) && !"reject".equals(request.getAction())) {
            throw new IllegalArgumentException("Invalid action: " + request.getAction());
        }

        // 4. 상태 결정
        String status = "approve".equals(request.getAction()) ? "approved" : "rejected";

        // 5. gRPC로 결과 전송 (Approval Request Service로)
        try {
            grpcClient.sendApprovalResult(
                    request.getRequestId(),
                    currentStep.getStep(),
                    request.getApproverId(),
                    status
            );

            log.info("Approval result sent successfully: requestId={}, status={}", request.getRequestId(), status);

        } catch (Exception e) {
            log.error("Failed to send approval result: requestId={}", request.getRequestId(), e);
            throw new RuntimeException("Failed to process approval", e);
        }

        // 6. 대기열에서 제거
        queueService.removeFromQueue(request.getApproverId(), request.getRequestId());

        log.info("Approval processing completed: requestId={}, final status={}",
                request.getRequestId(), status);
    }

    /**
     * 전체 대기열 상태 조회 (디버깅용)
     */
    public Object getQueueStatus() {
        return queueService.getQueueStatus();
    }
}