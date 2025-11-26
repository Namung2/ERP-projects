package com.erp.approvalrequest.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Step {

    private Integer step;           // 결재 단계 번호
    private Integer approverId;     // 결재자 직원 ID
    private String status;          // pending, approved, rejected
    private LocalDateTime updatedAt; // 상태 변경 시간
}