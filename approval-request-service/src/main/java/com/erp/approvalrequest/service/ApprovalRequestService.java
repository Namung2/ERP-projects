package com.erp.approvalrequest.service;

import com.erp.approvalrequest.dto.ApprovalCreateRequest;
import com.erp.approvalrequest.dto.StepDto;
import com.erp.approvalrequest.entity.Step;
import com.erp.approvalrequest.grpc.ApprovalGrpcClient;
import com.erp.approvalrequest.repository.ApprovalRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalRequestService {

    private final ApprovalRequestRepository approvalRequestRepository;
    private final EmployeeValidationService employeeValidationService;
    private final ApprovalGrpcClient approvalGrpcClient;

    /**
     * 결재 요청 생성
     */
    @Transactional
    public Integer createApprovalRequest(ApprovalCreateRequest request) {
        log.info("Creating approval request: title={}", request.getTitle());
        log.info("Creating approval: requesterId={}, title={}",
                request.getRequesterId(), request.getTitle());

        // 1. requesterId와 모든 approverId 검증
        validateEmployees(request);

        // 2. steps가 1부터 오름차순인지 검증
        validateSteps(request.getSteps());

        // 3. requestId 자동 생성 (증가)
        Integer nextRequestId = getNextRequestId();

        // 4. Entity 생성
        com.erp.approvalrequest.entity.ApprovalRequest approval =
                com.erp.approvalrequest.entity.ApprovalRequest.builder()
                        .requestId(nextRequestId)
                        .requesterId(request.getRequesterId())
                        .title(request.getTitle())
                        .content(request.getContent())
                        .steps(request.getSteps().stream()
                                .map(stepDto -> Step.builder()
                                        .step(stepDto.getStep())
                                        .approverId(stepDto.getApproverId())
                                        .status("pending")
                                        .build())
                                .collect(Collectors.toList()))
                        .finalStatus("in_progress")
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();

        // 5. MongoDB에 저장
        approvalRequestRepository.save(approval);
        log.info("Approval request saved: requestId={}", nextRequestId);

        // 6. gRPC를 통해 Approval Processing Service에 전달
        sendToProcessingService(approval);

        return nextRequestId;
    }

    /**
     * 직원 검증
     */
    private void validateEmployees(ApprovalCreateRequest request) {
        // requesterId 검증
        if (!employeeValidationService.existsById(request.getRequesterId())) {
            throw new IllegalArgumentException("Requester not found: " + request.getRequesterId());
        }

        // 모든 approverId 검증
        for (StepDto step : request.getSteps()) {
            if (!employeeValidationService.existsById(step.getApproverId())) {
                throw new IllegalArgumentException("Approver not found: " + step.getApproverId());
            }
        }
    }

    /**
     * 결재 단계 검증 (1부터 오름차순)
     */
    private void validateSteps(List<StepDto> steps) {
        if (steps == null || steps.isEmpty()) {
            throw new IllegalArgumentException("At least one approval step is required");
        }

        // 1. 순서 검증
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).getStep() != i + 1) {
                throw new IllegalArgumentException("Steps must be in ascending order starting from 1");
            }
        }

        // 2. 중복 결재자 검증
        Set<Integer> approverIds = new HashSet<>();
        for (StepDto step : steps) {
            if (!approverIds.add(step.getApproverId())) {
                throw new IllegalArgumentException(
                        "Duplicate approver found: approverId=" + step.getApproverId());
            }
        }
    }

    /**
     * 다음 requestId 생성 (자동 증가) - 개선된 버전
     */
    private Integer getNextRequestId() {
        try {
            List<com.erp.approvalrequest.entity.ApprovalRequest> all =
                    approvalRequestRepository.findAll();

            if (all.isEmpty()) {
                log.info("No existing approvals, starting from requestId=1");
                return 1;
            }

            // 모든 requestId 중 최댓값 찾기
            Integer maxId = all.stream()
                    .map(com.erp.approvalrequest.entity.ApprovalRequest::getRequestId)
                    .max(Integer::compareTo)
                    .orElse(0);

            Integer nextId = maxId + 1;
            log.info("Generated next requestId: {} (current max: {})", nextId, maxId);

            return nextId;

        } catch (Exception e) {
            log.error("Failed to generate requestId, using timestamp-based fallback", e);
            // Fallback: 타임스탬프 기반 ID 생성
            return (int) (System.currentTimeMillis() % 1000000);
        }
    }

    /**
     * gRPC를 통해 Approval Processing Service에 결재 요청 전달
     */
    private void sendToProcessingService(com.erp.approvalrequest.entity.ApprovalRequest approval) {
        try {
            log.info("Sending approval request to Processing Service: requestId={}", approval.getRequestId());

            approvalGrpcClient.sendApprovalRequest(approval);

            log.info("Approval request sent successfully: requestId={}", approval.getRequestId());

        } catch (Exception e) {
            log.error("Failed to send approval to Processing Service: requestId={}, error={}",
                    approval.getRequestId(), e.getMessage(), e);
        }
    }

    /**
     * 전체 결재 요청 목록 조회
     */
    public List<com.erp.approvalrequest.dto.ApprovalResponse> getAllApprovals() {
        log.info("Fetching all approval requests");

        return approvalRequestRepository.findAll().stream()
                .map(com.erp.approvalrequest.dto.ApprovalResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 특정 결재 요청 조회
     */
    public com.erp.approvalrequest.dto.ApprovalResponse getApprovalById(Integer requestId) {
        log.info("Fetching approval request: requestId={}", requestId);

        return approvalRequestRepository.findByRequestId(requestId)
                .map(com.erp.approvalrequest.dto.ApprovalResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Approval request not found: " + requestId));
    }
}