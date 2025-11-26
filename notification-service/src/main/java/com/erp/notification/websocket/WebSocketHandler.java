package com.erp.notification.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketHandler extends TextWebSocketHandler {

    private final SessionManager sessionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * WebSocket 연결 시 호출
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket connected: sessionId={}", session.getId());

        // URI에서 userId 추출: /ws/notifications?userId=1
        String query = session.getUri().getQuery();
        Integer userId = extractUserId(query);

        if (userId != null) {
            sessionManager.addSession(userId, session);

            // 연결 성공 메시지 전송
            String welcomeMessage = String.format(
                    "{\"type\":\"connected\",\"message\":\"WebSocket connected for userId=%d\"}", userId);
            session.sendMessage(new TextMessage(welcomeMessage));

            log.info("User {} connected successfully", userId);
        } else {
            log.warn("Connection rejected: userId not provided");
            session.close(CloseStatus.BAD_DATA);
        }
    }

    /**
     * 클라이언트로부터 메시지 수신 시 호출
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.info("Received message from client: sessionId={}, message={}", session.getId(), payload);

        // 클라이언트가 보낸 메시지 처리 (예: ping/pong)
        if ("ping".equals(payload)) {
            session.sendMessage(new TextMessage("pong"));
        }
    }

    /**
     * WebSocket 연결 종료 시 호출
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("WebSocket disconnected: sessionId={}, status={}", session.getId(), status);

        // 세션에서 userId 찾아서 제거
        String query = session.getUri().getQuery();
        Integer userId = extractUserId(query);

        if (userId != null) {
            sessionManager.removeSession(userId);
            log.info("User {} disconnected", userId);
        }
    }

    /**
     * 에러 발생 시 호출
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("WebSocket error: sessionId={}, error={}", session.getId(), exception.getMessage());
        session.close(CloseStatus.SERVER_ERROR);
    }

    /**
     * Query String에서 userId 추출
     */
    private Integer extractUserId(String query) {
        if (query == null || query.isEmpty()) {
            return null;
        }

        try {
            // userId=123 형태에서 추출
            String[] params = query.split("&");
            for (String param : params) {
                String[] keyValue = param.split("=");
                if (keyValue.length == 2 && "userId".equals(keyValue[0])) {
                    return Integer.parseInt(keyValue[1]);
                }
            }
        } catch (Exception e) {
            log.error("Failed to parse userId from query: {}", query, e);
        }

        return null;
    }
}