package com.erp.employservice.repository;

import com.erp.employservice.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // 부서로 직원 찾기
    List<Employee> findByDepartment(String department);

    // 직책으로 직원 찾기
    List<Employee> findByPosition(String position);

    // 부서와 직책으로 직원 찾기 (쿼리 파라미터용)
    List<Employee> findByDepartmentAndPosition(String department, String position);

    // 부서로 찾기 (Optional)
    List<Employee> findByDepartmentContaining(String department);
}