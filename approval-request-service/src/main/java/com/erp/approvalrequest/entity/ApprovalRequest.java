package com.erp.approvalrequest.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "approvalRequests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalRequest {

    @Id
    private String id;  // MongoDB _id (자동 생성)

    @Field("requestId")
    private Integer requestId;  // 비즈니스 ID (자동 증가)

    @Field("requesterId")
    private Integer requesterId;  // 요청한 직원 ID

    @Field("title")
    private String title;  // 결재 제목

    @Field("content")
    private String content;  // 결재 내용

    @Field("steps")
    private List<Step> steps;  // 결재 단계 목록

    @Field("finalStatus")
    private String finalStatus;  // in_progress, approved, rejected

    @Field("createdAt")
    private LocalDateTime createdAt;  // 요청 생성 시간

    @Field("updatedAt")
    private LocalDateTime updatedAt;  // 마지막 수정 시간
}