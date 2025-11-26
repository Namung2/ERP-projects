package com.erp.approvalrequest.dto;

import com.erp.approvalrequest.entity.Step;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StepDto {

    @NotNull(message = "Step number is required")
    private Integer step;

    @NotNull(message = "Approver ID is required")
    private Integer approverId;

    private String status;  // pending, approved, rejected
    private LocalDateTime updatedAt;

    // Entity → DTO
    public static StepDto from(Step step) {
        return StepDto.builder()
                .step(step.getStep())
                .approverId(step.getApproverId())
                .status(step.getStatus())
                .updatedAt(step.getUpdatedAt())
                .build();
    }

    // DTO → Entity
    public Step toEntity() {
        return Step.builder()
                .step(this.step)
                .approverId(this.approverId)
                .status(this.status)
                .updatedAt(this.updatedAt)
                .build();
    }
}