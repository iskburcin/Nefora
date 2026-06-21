package com.nefora.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_recommendation", indexes = {
        @Index(name = "idx_recommend_user_dismissed", columnList = "user_id, is_dismissed"),
        @Index(name = "idx_recommend_user_created", columnList = "user_id, created_at")
})
public class AiRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 30, nullable = false)
    private RecommendationType type;

    @Column(name = "title_en", length = 120, nullable = false)
    private String titleEn;

    @Column(name = "title_tr", length = 120, nullable = false)
    private String titleTr;

    @Column(name = "body_en", length = 500, nullable = false)
    private String bodyEn;

    @Column(name = "body_tr", length = 500, nullable = false)
    private String bodyTr;

    @Enumerated(EnumType.STRING)
    @Column(name = "ref_type", length = 40)
    private RefType refType;

    @Column(name = "ref_id")
    private Long refId;

    @Column(name = "is_dismissed", nullable = false)
    private Boolean isDismissed = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public RecommendationType getType() {
        return type;
    }

    public void setType(RecommendationType type) {
        this.type = type;
    }

    public String getTitleEn() {
        return titleEn;
    }

    public void setTitleEn(String titleEn) {
        this.titleEn = titleEn;
    }

    public String getTitleTr() {
        return titleTr;
    }

    public void setTitleTr(String titleTr) {
        this.titleTr = titleTr;
    }

    public String getBodyEn() {
        return bodyEn;
    }

    public void setBodyEn(String bodyEn) {
        this.bodyEn = bodyEn;
    }

    public String getBodyTr() {
        return bodyTr;
    }

    public void setBodyTr(String bodyTr) {
        this.bodyTr = bodyTr;
    }

    public RefType getRefType() {
        return refType;
    }

    public void setRefType(RefType refType) {
        this.refType = refType;
    }

    public Long getRefId() {
        return refId;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public Boolean getDismissed() {
        return isDismissed;
    }

    public void setDismissed(Boolean dismissed) {
        isDismissed = dismissed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
