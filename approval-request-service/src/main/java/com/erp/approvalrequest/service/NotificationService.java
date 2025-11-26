package com.erp.approvalrequest.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class NotificationService {

    @Value("${notification.service.url}")
    private String notificationServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 승인 완료 알림 전송
     */
    public void sendApprovalNotification(Integer userId, Integer requestId, String title) {
        log.info("Sending approval notification: userId={}, requestId={}", userId, requestId);

        Map<String, Object> notification = new HashMap<>();
        notification.put("userId", userId);
        notification.put("type", "approval");
        notification.put("title", "결재 승인 완료");
        notification.put("message", String.format("'%s' 결재가 최종 승인되었습니다.", title));
        notification.put("requestId", requestId);
        notification.put("timestamp", LocalDateTime.now().toString());

        sendNotification(notification);
    }

    /**
     * 반려 알림 전송
     */
    public void sendRejectionNotification(Integer userId, Integer requestId, String title) {
        log.info("Sending rejection notification: userId={}, requestId={}", userId, requestId);

        Map<String, Object> notification = new HashMap<>();
        notification.put("userId", userId);
        notification.put("type", "rejection");
        notification.put("title", "결재 반려");
        notification.put("message", String.format("'%s' 결재가 반려되었습니다.", title));
        notification.put("requestId", requestId);
        notification.put("timestamp", LocalDateTime.now().toString());

        sendNotification(notification);
    }

    /**
     * HTTP POST로 알림 전송
     */
    private void sendNotification(Map<String, Object> notification) {
        try {
            String url = notificationServiceUrl + "/notifications/send";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(notification, headers);

            restTemplate.postForObject(url, request, Map.class);

            log.info("Notification sent successfully to Notification Service");

        } catch (Exception e) {
            log.error("Failed to send notification: error={}", e.getMessage(), e);
            // 알림 실패는 전체 플로우를 중단시키지 않음
        }
    }
}