package com.erp.notification.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class SessionManager {

    // Key: userId, Value: WebSocketSession
    private final Map<Integer, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /**
     * 세션 등록
     */
    public void addSession(Integer userId, WebSocketSession session) {
        sessions.put(userId, session);
        log.info("WebSocket session added: userId={}, sessionId={}", userId, session.getId());
        log.info("Total active sessions: {}", sessions.size());
    }

    /**
     * 세션 제거
     */
    public void removeSession(Integer userId) {
        WebSocketSession removed = sessions.remove(userId);
        if (removed != null) {
            log.info("WebSocket session removed: userId={}, sessionId={}", userId, removed.getId());
        }
        log.info("Total active sessions: {}", sessions.size());
    }

    /**
     * 특정 사용자의 세션 조회
     */
    public WebSocketSession getSession(Integer userId) {
        return sessions.get(userId);
    }

    /**
     * 세션이 존재하고 열려있는지 확인
     */
    public boolean isSessionOpen(Integer userId) {
        WebSocketSession session = sessions.get(userId);
        return session != null && session.isOpen();
    }

    /**
     * 모든 활성 세션 수 조회
     */
    public int getActiveSessionCount() {
        return sessions.size();
    }

    /**
     * 특정 세션 닫기
     */
    public void closeSession(Integer userId) {
        WebSocketSession session = sessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.close();
                log.info("Closed WebSocket session: userId={}", userId);
            } catch (IOException e) {
                log.error("Failed to close session: userId={}, error={}", userId, e.getMessage());
            }
        }
        removeSession(userId);
    }

    /**
     * 모든 세션 닫기 (종료 시)
     */
    public void closeAllSessions() {
        log.info("Closing all WebSocket sessions...");
        sessions.forEach((userId, session) -> {
            try {
                if (session.isOpen()) {
                    session.close();
                }
            } catch (IOException e) {
                log.error("Failed to close session: userId={}, error={}", userId, e.getMessage());
            }
        });
        sessions.clear();
        log.info("All sessions closed");
    }
}