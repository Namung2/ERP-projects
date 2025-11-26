package com.erp.approvalrequest.controller;

import com.erp.approvalrequest.dto.ApprovalCreateRequest;
import com.erp.approvalrequest.dto.ApprovalResponse;
import com.erp.approvalrequest.service.ApprovalRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/approvals")
@RequiredArgsConstructor
@Slf4j
public class ApprovalRequestController {

    private final ApprovalRequestService approvalRequestService;

    /**
     * POST /approvals - 결재 요청 생성
     */
    @PostMapping
    public ResponseEntity<Map<String, Integer>> createApproval(
            @Valid @RequestBody ApprovalCreateRequest request) {

        log.info("POST /approvals - Creating approval: title={}", request.getTitle());

        Integer requestId = approvalRequestService.createApprovalRequest(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("requestId", requestId));
    }

    /**
     * GET /approvals - 결재 요청 목록 조회
     */
    @GetMapping
    public ResponseEntity<List<ApprovalResponse>> getAllApprovals() {
        log.info("GET /approvals - Fetching all approval requests");

        List<ApprovalResponse> approvals = approvalRequestService.getAllApprovals();

        return ResponseEntity.ok(approvals);
    }

    /**
     * GET /approvals/{requestId} - 결재 요청 상세 조회
     */
    @GetMapping("/{requestId}")
    public ResponseEntity<ApprovalResponse> getApproval(@PathVariable Integer requestId) {
        log.info("GET /approvals/{} - Fetching approval request", requestId);

        ApprovalResponse approval = approvalRequestService.getApprovalById(requestId);

        return ResponseEntity.ok(approval);
    }
}