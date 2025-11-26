package com.erp.notification.controller;

import com.erp.notification.dto.NotificationMessage;
import com.erp.notification.websocket.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final SessionManager sessionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 알림 전송 API
     * POST /notifications/send
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> sendNotification(@RequestBody NotificationMessage notification) {
        log.info("Received notification request: userId={}, type={}, requestId={}",
                notification.getUserId(), notification.getType(), notification.getRequestId());

        try {
            // 사용자의 WebSocket 세션 확인
            if (!sessionManager.isSessionOpen(notification.getUserId())) {
                log.warn("User not connected: userId={}", notification.getUserId());

                Map<String, String> response = new HashMap<>();
                response.put("status", "user_offline");
                response.put("message", "User is not connected to WebSocket");

                return ResponseEntity.ok(response);
            }

            // WebSocket으로 알림 전송
            WebSocketSession session = sessionManager.getSession(notification.getUserId());
            String jsonMessage = objectMapper.writeValueAsString(notification);

            session.sendMessage(new TextMessage(jsonMessage));

            log.info("Notification sent successfully: userId={}, type={}",
                    notification.getUserId(), notification.getType());

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Notification sent successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to send notification: userId={}, error={}",
                    notification.getUserId(), e.getMessage(), e);

            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Failed to send notification: " + e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 활성 세션 수 조회
     * GET /notifications/status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        log.info("Fetching notification service status");

        Map<String, Object> status = new HashMap<>();
        status.put("activeConnections", sessionManager.getActiveSessionCount());
        status.put("service", "running");

        return ResponseEntity.ok(status);
    }

    /**
     * 특정 사용자 연결 상태 확인
     * GET /notifications/check/{userId}
     */
    @GetMapping("/check/{userId}")
    public ResponseEntity<Map<String, Object>> checkUserConnection(@PathVariable Integer userId) {
        log.info("Checking connection status for userId={}", userId);

        boolean isConnected = sessionManager.isSessionOpen(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("connected", isConnected);

        return ResponseEntity.ok(response);
    }
}