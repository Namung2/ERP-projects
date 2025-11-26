package com.erp.approvalrequest.dto;

import com.erp.approvalrequest.entity.ApprovalRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalResponse {

    private Integer requestId;
    private Integer requesterId;
    private String title;
    private String content;
    private List<StepDto> steps;
    private String finalStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Entity → DTO
    public static ApprovalResponse from(ApprovalRequest approval) {
        return ApprovalResponse.builder()
                .requestId(approval.getRequestId())
                .requesterId(approval.getRequesterId())
                .title(approval.getTitle())
                .content(approval.getContent())
                .steps(approval.getSteps().stream()
                        .map(StepDto::from)
                        .collect(Collectors.toList()))
                .finalStatus(approval.getFinalStatus())
                .createdAt(approval.getCreatedAt())
                .updatedAt(approval.getUpdatedAt())
                .build();
    }
}