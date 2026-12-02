package com.erp.approvalrequest.service;

import com.erp.approvalrequest.entity.ApprovalRequest;
import com.erp.approvalrequest.repository.ApprovalRequestRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

/**
 * requestId 를 MongoDB 원자 연산(findAndModify $inc)으로 발급한다.
 * 이전 구현(findAll 후 max+1)은 O(n) 이고 비원자적이라 동시 요청·다중 복제본에서 중복 ID 를 만들었다.
 * - counters 컬렉션의 단일 문서 {_id: "approvalRequest", seq: N} 를 $inc 로 증가시켜 복제본 수와 무관하게 유일성을 보장한다.
 * - 최초 1회는 기존 데이터의 최대 requestId 로 카운터를 시드해 기존 번호와 충돌하지 않게 한다.
 * - approvalRequests.requestId 에 고유 인덱스를 보장해 DB 수준에서도 중복을 막는다.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RequestIdGenerator {

    static final String COUNTER_COLLECTION = "counters";
    static final String COUNTER_ID = "approvalRequest";

    private final MongoOperations mongo;
    private final ApprovalRequestRepository repository;

    @PostConstruct
    void init() {
        seedCounterIfMissing();
        ensureUniqueIndex();
    }

    /** 다음 requestId 를 원자적으로 발급한다. */
    public int next() {
        Document doc = mongo.findAndModify(
                Query.query(Criteria.where("_id").is(COUNTER_ID)),
                new Update().inc("seq", 1),
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                Document.class, COUNTER_COLLECTION);
        if (doc == null || doc.get("seq") == null) {
            throw new IllegalStateException("requestId counter unavailable");
        }
        return ((Number) doc.get("seq")).intValue();
    }

    private void seedCounterIfMissing() {
        try {
            boolean exists = mongo.exists(Query.query(Criteria.where("_id").is(COUNTER_ID)), COUNTER_COLLECTION);
            if (exists) return;
            int max = repository.findTopByOrderByRequestIdDesc()
                    .map(ApprovalRequest::getRequestId).orElse(0);
            // 여러 복제본이 동시에 시드해도 _id 충돌로 한 번만 들어간다
            mongo.insert(new Document("_id", COUNTER_ID).append("seq", max), COUNTER_COLLECTION);
            log.info("requestId counter seeded at {}", max);
        } catch (Exception e) {
            log.warn("requestId counter seed skipped: {}", e.getMessage());
        }
    }

    private void ensureUniqueIndex() {
        try {
            mongo.indexOps(ApprovalRequest.class)
                    .ensureIndex(new Index().on("requestId", Sort.Direction.ASC).unique().named("ux_requestId"));
            log.info("unique index ux_requestId ensured");
        } catch (Exception e) {
            // 기존 데이터에 중복이 있으면 인덱스 생성이 실패한다. 발급은 카운터로 계속 유일하다.
            log.warn("unique index on requestId not created (existing duplicates?): {}", e.getMessage());
        }
    }
}
