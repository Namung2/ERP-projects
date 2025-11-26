package com.erp.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationMessage {

    private Integer userId;           // 알림 받을 사용자 ID
    private String type;              // "approval", "rejection", "request"
    private String title;             // 알림 제목
    private String message;           // 알림 내용
    private Integer requestId;        // 관련 결재 요청 ID
    private String timestamp;         // 알림 시간 (String으로 변경)

    /**
     * 승인 완료 알림 생성
     */
    public static NotificationMessage createApprovalNotification(Integer userId, Integer requestId, String title) {
        return NotificationMessage.builder()
                .userId(userId)
                .type("approval")
                .title("결재 승인 완료")
                .message(String.format("'%s' 결재가 최종 승인되었습니다.", title))
                .requestId(requestId)
                .timestamp(java.time.LocalDateTime.now().toString())  // String으로 변환
                .build();
    }

    /**
     * 반려 알림 생성
     */
    public static NotificationMessage createRejectionNotification(Integer userId, Integer requestId, String title) {
        return NotificationMessage.builder()
                .userId(userId)
                .type("rejection")
                .title("결재 반려")
                .message(String.format("'%s' 결재가 반려되었습니다.", title))
                .requestId(requestId)
                .timestamp(java.time.LocalDateTime.now().toString())  // String으로 변환
                .build();
    }

    /**
     * 결재 요청 알림 생성
     */
    public static NotificationMessage createRequestNotification(Integer userId, Integer requestId, String title) {
        return NotificationMessage.builder()
                .userId(userId)
                .type("request")
                .title("새로운 결재 요청")
                .message(String.format("'%s' 결재 요청이 도착했습니다.", title))
                .requestId(requestId)
                .timestamp(java.time.LocalDateTime.now().toString())  // String으로 변환
                .build();
    }
}