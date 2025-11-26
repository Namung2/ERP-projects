package com.erp.approvalrequest.repository;

import com.erp.approvalrequest.entity.ApprovalRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApprovalRequestRepository extends MongoRepository<ApprovalRequest, String> {

    // requestId로 조회
    Optional<ApprovalRequest> findByRequestId(Integer requestId);

    // requestId 존재 여부 확인
    boolean existsByRequestId(Integer requestId);

    // 가장 큰 requestId 조회 (자동 증가용)
    @Query(value = "{}", sort = "{ requestId: -1 }")
    Optional<ApprovalRequest> findTopByOrderByRequestIdDesc();

    // requesterId로 조회
    Iterable<ApprovalRequest> findByRequesterId(Integer requesterId);

    // finalStatus로 조회
    Iterable<ApprovalRequest> findByFinalStatus(String finalStatus);
}