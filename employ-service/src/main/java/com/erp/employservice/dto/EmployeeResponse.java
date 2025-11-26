package com.erp.employservice.dto;

import com.erp.employservice.entity.Employee;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponse {

    private Long id;
    private String name;
    private String department;
    private String position;
    private LocalDateTime createdAt;

    // Entity → DTO 변환 메서드 ( DB에서 App으로..)
    public static EmployeeResponse from(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .department(employee.getDepartment())
                .position(employee.getPosition())
                .createdAt(employee.getCreatedAt())
                .build();
    }
}