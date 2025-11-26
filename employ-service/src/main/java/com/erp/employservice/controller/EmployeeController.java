package com.erp.employservice.controller;

import com.erp.employservice.dto.EmployeeCreateRequest;
import com.erp.employservice.dto.EmployeeResponse;
import com.erp.employservice.dto.EmployeeUpdateRequest;
import com.erp.employservice.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * POST /employees - 직원 생성
     */
    @PostMapping
    public ResponseEntity<Map<String, Long>> createEmployee(@Valid @RequestBody EmployeeCreateRequest request) {
        log.info("POST /employees - Creating employee: {}", request.getName());

        Long employeeId = employeeService.createEmployee(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("id", employeeId));
    }

    /**
     * GET /employees - 직원 목록 조회
     * 쿼리 파라미터: department, position
     */
    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getEmployees(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String position) {

        log.info("GET /employees - department: {}, position: {}", department, position);

        List<EmployeeResponse> employees = employeeService.getEmployees(department, position);

        return ResponseEntity.ok(employees);
    }

    /**
     * GET /employees/{id} - 직원 상세 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployee(@PathVariable Long id) {
        log.info("GET /employees/{} - Fetching employee", id);

        EmployeeResponse employee = employeeService.getEmployee(id);

        return ResponseEntity.ok(employee);
    }

    /**
     * PUT /employees/{id} - 직원 수정
     */
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeUpdateRequest request) {

        log.info("PUT /employees/{} - Updating employee", id);

        EmployeeResponse updatedEmployee = employeeService.updateEmployee(id, request);

        return ResponseEntity.ok(updatedEmployee);
    }

    /**
     * DELETE /employees/{id} - 직원 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        log.info("DELETE /employees/{} - Deleting employee", id);

        employeeService.deleteEmployee(id);

        return ResponseEntity.noContent().build();
    }

    /**
     * GET /employees/{id}/exists - 직원 존재 여부 확인 (다른 서비스용)
     */
    @GetMapping("/{id}/exists")
    public ResponseEntity<Map<String, Boolean>> checkEmployeeExists(@PathVariable Long id) {
        log.info("GET /employees/{}/exists - Checking existence", id);

        boolean exists = employeeService.existsById(id);

        return ResponseEntity.ok(Map.of("exists", exists));
    }
}