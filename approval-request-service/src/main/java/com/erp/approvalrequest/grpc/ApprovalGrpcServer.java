package com.erp.approvalrequest.grpc;

import com.erp.approval.grpc.ApprovalGrpc;
import com.erp.approval.grpc.ApprovalResultRequest;
import com.erp.approval.grpc.ApprovalResultResponse;
import com.erp.approvalrequest.entity.ApprovalRequest;
import com.erp.approvalrequest.entity.Step;
import com.erp.approvalrequest.repository.ApprovalRequestRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApprovalGrpcServer extends ApprovalGrpc.ApprovalImplBase {

    private final ApprovalRequestRepository approvalRequestRepository;
    private final ApprovalGrpcClient approvalGrpcClient;  // gRPC Client 주입
    private final com.erp.approvalrequest.service.NotificationService notificationService;  // Notification Service 주입

    /**
     * Processing Service로부터 결재 결과를 받는 gRPC 메서드
     */
    @Override
    public void returnApprovalResult(ApprovalResultRequest request,
                                     StreamObserver<ApprovalResultResponse> responseObserver) {

        log.info("Received approval result: requestId={}, step={}, approverId={}, status={}",
                request.getRequestId(), request.getStep(), request.getApproverId(), request.getStatus());

        try {
            // 1. 해당 결재 요청 조회
            ApprovalRequest approval = approvalRequestRepository
                    .findByRequestId(request.getRequestId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Approval request not found: " + request.getRequestId()));

            // 2. 해당 단계의 상태 업데이트
            updateStepStatus(approval, request.getStep(), request.getStatus());

            // 3. 상태에 따른 처리
            if ("rejected".equals(request.getStatus())) {
                handleRejection(approval);
            } else if ("approved".equals(request.getStatus())) {
                handleApproval(approval);
            }

            // 4. MongoDB에 저장
            approval.setUpdatedAt(LocalDateTime.now());
            approvalRequestRepository.save(approval);

            log.info("Approval result processed successfully: requestId={}", request.getRequestId());

            // 5. 응답 반환
            ApprovalResultResponse response = ApprovalResultResponse.newBuilder()
                    .setStatus("success")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("Failed to process approval result: requestId={}, error={}",
                    request.getRequestId(), e.getMessage());

            responseObserver.onError(e);
        }
    }

    /**
     * 특정 단계의 상태 업데이트
     */
    private void updateStepStatus(ApprovalRequest approval, int stepNumber, String status) {
        List<Step> steps = approval.getSteps();

        for (Step step : steps) {
            if (step.getStep() == stepNumber) {
                step.setStatus(status);
                step.setUpdatedAt(LocalDateTime.now());
                log.info("Updated step status: requestId={}, step={}, status={}",
                        approval.getRequestId(), stepNumber, status);
                break;
            }
        }
    }

    /**
     * 반려 처리
     */
    private void handleRejection(ApprovalRequest approval) {
        log.info("Handling rejection: requestId={}", approval.getRequestId());

        // finalStatus를 rejected로 변경
        approval.setFinalStatus("rejected");

        // TODO: Notification Service를 호출하여 requester에게 반려 알림 전송
        sendRejectionNotification(approval);
    }

    /**
     * 승인 처리
     */
    private void handleApproval(ApprovalRequest approval) {
        log.info("Handling approval: requestId={}", approval.getRequestId());

        // 다음 PENDING 단계 찾기
        Step nextPendingStep = findNextPendingStep(approval.getSteps());

        if (nextPendingStep != null) {
            // 다음 결재자가 있으면 Processing Service에 재전달
            log.info("Found next pending step: requestId={}, step={}, approverId={}",
                    approval.getRequestId(), nextPendingStep.getStep(), nextPendingStep.getApproverId());

            sendToProcessingService(approval);

        } else {
            // 모든 단계가 완료되면 최종 승인
            log.info("All steps approved: requestId={}", approval.getRequestId());

            approval.setFinalStatus("approved");

            // TODO: Notification Service를 호출하여 requester에게 최종 승인 알림 전송
            sendApprovalNotification(approval);
        }
    }

    /**
     * 다음 PENDING 단계 찾기
     */
    private Step findNextPendingStep(List<Step> steps) {
        return steps.stream()
                .filter(step -> "pending".equals(step.getStatus()))
                .findFirst()
                .orElse(null);
    }

    /**
     * gRPC를 통해 Processing Service에 다음 단계 전달
     */
    private void sendToProcessingService(ApprovalRequest approval) {
        log.info("Sending next approval step to Processing Service: requestId={}", approval.getRequestId());

        try {
            // ApprovalGrpcClient를 통해 Processing Service로 전송
            approvalGrpcClient.sendApprovalRequest(approval);

            log.info("Successfully sent to Processing Service: requestId={}", approval.getRequestId());

        } catch (Exception e) {
            log.error("Failed to send to Processing Service: requestId={}, error={}",
                    approval.getRequestId(), e.getMessage(), e);
            // 에러가 발생해도 일단 저장은 완료되었으므로 예외를 던지지 않음
        }
    }

    /**
     * Notification Service에 반려 알림 전송
     */
    private void sendRejectionNotification(ApprovalRequest approval) {
        log.info("Sending rejection notification to requester: requesterId={}", approval.getRequesterId());

        try {
            notificationService.sendRejectionNotification(
                    approval.getRequesterId(),
                    approval.getRequestId(),
                    approval.getTitle()
            );
        } catch (Exception e) {
            log.error("Failed to send rejection notification: requestId={}, error={}",
                    approval.getRequestId(), e.getMessage());
            // 알림 실패는 전체 플로우를 중단시키지 않음
        }
    }

    /**
     * Notification Service에 승인 완료 알림 전송
     */
    private void sendApprovalNotification(ApprovalRequest approval) {
        log.info("Sending approval notification to requester: requesterId={}", approval.getRequesterId());

        try {
            notificationService.sendApprovalNotification(
                    approval.getRequesterId(),
                    approval.getRequestId(),
                    approval.getTitle()
            );
        } catch (Exception e) {
            log.error("Failed to send approval notification: requestId={}, error={}",
                    approval.getRequestId(), e.getMessage());
            // 알림 실패는 전체 플로우를 중단시키지 않음
        }
    }
}