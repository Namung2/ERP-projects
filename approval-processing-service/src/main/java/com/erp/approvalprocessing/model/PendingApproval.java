package com.erp.approvalprocessing.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PendingApproval {

    private Integer requestId;
    private Integer requesterId;
    private String title;
    private String content;
    private List<StepInfo> steps;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StepInfo {
        private Integer step;
        private Integer approverId;
        private String status;  // pending, approved, rejected
    }
}