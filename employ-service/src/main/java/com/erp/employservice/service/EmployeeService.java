package com.erp.employservice.service;

import com.erp.employservice.dto.EmployeeCreateRequest;
import com.erp.employservice.dto.EmployeeResponse;
import com.erp.employservice.dto.EmployeeUpdateRequest;
import com.erp.employservice.entity.Employee;
import com.erp.employservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    /**
     * 직원 생성
     */
    @Transactional
    public Long createEmployee(EmployeeCreateRequest request) {
        log.info("Creating employee: {}", request.getName());

        Employee employee = Employee.builder()
                .name(request.getName())
                .department(request.getDepartment())
                .position(request.getPosition())
                .build();

        Employee savedEmployee = employeeRepository.save(employee);
        log.info("Employee created with ID: {}", savedEmployee.getId());

        return savedEmployee.getId();
    }

    /**
     * 직원 목록 조회 (필터링 옵션)
     */
    public List<EmployeeResponse> getEmployees(String department, String position) {
        log.info("Fetching employees - department: {}, position: {}", department, position);

        List<Employee> employees;

        if (department != null && position != null) {
            // 부서와 직책 모두 필터링
            employees = employeeRepository.findByDepartmentAndPosition(department, position);
        } else if (department != null) {
            // 부서만 필터링
            employees = employeeRepository.findByDepartment(department);
        } else if (position != null) {
            // 직책만 필터링
            employees = employeeRepository.findByPosition(position);
        } else {
            // 전체 조회
            employees = employeeRepository.findAll();
        }

        return employees.stream()
                .map(EmployeeResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 직원 상세 조회
     */
    public EmployeeResponse getEmployee(Long id) {
        log.info("Fetching employee with ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + id));

        return EmployeeResponse.from(employee);
    }

    /**
     * 직원 수정 (department, position만 수정 가능)
     */
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request) {
        log.info("Updating employee with ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + id));

        // department와 position만 수정 (name은 수정 불가)
        employee.setDepartment(request.getDepartment());
        employee.setPosition(request.getPosition());

        Employee updatedEmployee = employeeRepository.save(employee);
        log.info("Employee updated: {}", updatedEmployee.getId());

        return EmployeeResponse.from(updatedEmployee);
    }

    /**
     * 직원 삭제
     */
    @Transactional
    public void deleteEmployee(Long id) {
        log.info("Deleting employee with ID: {}", id);

        if (!employeeRepository.existsById(id)) {
            throw new IllegalArgumentException("Employee not found with id: " + id);
        }

        employeeRepository.deleteById(id);
        log.info("Employee deleted: {}", id);
    }

    /**
     * 직원 존재 여부 확인 (다른 서비스에서 호출용)
     */
    public boolean existsById(Long id) {
        return employeeRepository.existsById(id);
    }
}