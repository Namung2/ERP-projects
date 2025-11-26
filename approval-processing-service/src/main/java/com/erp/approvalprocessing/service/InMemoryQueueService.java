package com.erp.approvalprocessing.service;

import com.erp.approvalprocessing.model.PendingApproval;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class InMemoryQueueService {

    // Key: ApproverId, Value: 해당 결재자의 대기 목록
    private final Map<Integer, List<PendingApproval>> approvalQueues = new ConcurrentHashMap<>();

    /**
     * 결재 요청을 대기열에 추가
     */
    public void addToQueue(Integer approverId, PendingApproval approval) {
        log.info("Adding approval to queue: approverId={}, requestId={}", approverId, approval.getRequestId());

        approvalQueues.computeIfAbsent(approverId, k -> new ArrayList<>()).add(approval);

        log.debug("Queue size for approverId {}: {}", approverId, approvalQueues.get(approverId).size());
    }

    /**
     * 결재자의 대기 목록 조회
     */
    public List<PendingApproval> getQueueByApproverId(Integer approverId) {
        log.info("Fetching queue for approverId={}", approverId);

        return approvalQueues.getOrDefault(approverId, Collections.emptyList());
    }

    /**
     * 결재 처리 후 대기열에서 제거
     */
    public boolean removeFromQueue(Integer approverId, Integer requestId) {
        log.info("Removing approval from queue: approverId={}, requestId={}", approverId, requestId);

        List<PendingApproval> queue = approvalQueues.get(approverId);

        if (queue == null) {
            log.warn("No queue found for approverId={}", approverId);
            return false;
        }

        boolean removed = queue.removeIf(approval -> approval.getRequestId().equals(requestId));

        if (removed) {
            log.info("Successfully removed requestId={} from approverId={} queue", requestId, approverId);
        } else {
            log.warn("RequestId={} not found in approverId={} queue", requestId, approverId);
        }

        return removed;
    }

    /**
     * 특정 결재 요청 찾기
     */
    public Optional<PendingApproval> findApproval(Integer approverId, Integer requestId) {
        List<PendingApproval> queue = approvalQueues.get(approverId);

        if (queue == null) {
            return Optional.empty();
        }

        return queue.stream()
                .filter(approval -> approval.getRequestId().equals(requestId))
                .findFirst();
    }

    /**
     * 전체 대기열 상태 조회 (디버깅용)
     */
    public Map<Integer, Integer> getQueueStatus() {
        Map<Integer, Integer> status = new HashMap<>();
        approvalQueues.forEach((approverId, queue) -> status.put(approverId, queue.size()));
        return status;
    }
}