package com.erp.approvalprocessing.dto;

import lombok.Data;

@Data
public class ProcessingRequest {
    private Integer approverId;    // 결재자 ID
    private Integer requestId;     // 결재 요청 ID
    private String action;         // "approve" or "reject"
    private String comment;        // 결재 의견 (선택)
}