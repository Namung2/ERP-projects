package com.erp.approvalrequest.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeValidationService {

    private final WebClient.Builder webClientBuilder;

    @Value("${employee.service.url}")
    private String employeeServiceUrl;

    /**
     * 직원 존재 여부 확인
     */
    public boolean existsById(Integer employeeId) {
        try {
            log.info("Validating employee existence: employeeId={}", employeeId);

            String url = employeeServiceUrl + "/employees/" + employeeId + "/exists";

            Map<String, Boolean> response = webClientBuilder.build()
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            boolean exists = response != null && Boolean.TRUE.equals(response.get("exists"));

            log.info("Employee validation result: employeeId={}, exists={}", employeeId, exists);

            return exists;

        } catch (Exception e) {
            log.error("Failed to validate employee: employeeId={}, error={}", employeeId, e.getMessage());
            throw new IllegalArgumentException("Employee service is unavailable or employee not found: " + employeeId);
        }
    }

    /**
     * 여러 직원 ID 일괄 검증
     */
    public void validateEmployees(Integer... employeeIds) {
        for (Integer employeeId : employeeIds) {
            if (!existsById(employeeId)) {
                throw new IllegalArgumentException("Employee not found: " + employeeId);
            }
        }
    }
}