package com.erp.approvalprocessing.controller;

import com.erp.approvalprocessing.dto.ProcessingRequest;
import com.erp.approvalprocessing.model.PendingApproval;
import com.erp.approvalprocessing.service.ProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/processing")
@RequiredArgsConstructor
@Slf4j
public class ProcessingController {

    private final ProcessingService processingService;

    /**
     * 결재자의 대기 목록 조회
     * GET /processing/pending/{approverId}
     */
    @GetMapping("/pending/{approverId}")
    public ResponseEntity<List<PendingApproval>> getPendingApprovals(
            @PathVariable Integer approverId) {

        log.info("GET /processing/pending/{}: Fetching pending approvals", approverId);

        List<PendingApproval> approvals = processingService.getPendingApprovals(approverId);

        return ResponseEntity.ok(approvals);
    }

    /**
     * 결재 처리 (승인/반려)
     * POST /processing/process
     */
    @PostMapping("/process")
    public ResponseEntity<Map<String, String>> processApproval(
            @RequestBody ProcessingRequest request) {

        log.info("POST /processing/process: approverId={}, requestId={}, action={}",
                request.getApproverId(), request.getRequestId(), request.getAction());

        try {
            processingService.processApproval(request);

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Approval processed successfully");

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Invalid request: {}", e.getMessage());

            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());

            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            log.error("Failed to process approval", e);

            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Internal server error");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 대기열 상태 조회 (디버깅용)
     * GET /processing/status
     */
    @GetMapping("/status")
    public ResponseEntity<Object> getQueueStatus() {
        log.info("GET /processing/status: Fetching queue status");
        return ResponseEntity.ok(processingService.getQueueStatus());
    }
}