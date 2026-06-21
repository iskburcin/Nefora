package com.nefora.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "achievement", indexes = {
        @Index(name = "idx_achievement_code", columnList = "code", unique = true),
        @Index(name = "idx_achievement_category", columnList = "category")
})
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", length = 60, nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 30, nullable = false)
    private AchievementCategory category;

    @Column(name = "threshold_value", nullable = false)
    private Integer thresholdValue;

    @Column(name = "icon_name", length = 60, nullable = false)
    private String iconName;

    @Column(name = "title_en", length = 120, nullable = false)
    private String titleEn;

    @Column(name = "title_tr", length = 120, nullable = false)
    private String titleTr;

    @Column(name = "description_en", length = 300, nullable = false)
    private String descriptionEn;

    @Column(name = "description_tr", length = 300, nullable = false)
    private String descriptionTr;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public AchievementCategory getCategory() {
        return category;
    }

    public void setCategory(AchievementCategory category) {
        this.category = category;
    }

    public Integer getThresholdValue() {
        return thresholdValue;
    }

    public void setThresholdValue(Integer thresholdValue) {
        this.thresholdValue = thresholdValue;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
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

    public String getDescriptionEn() {
        return descriptionEn;
    }

    public void setDescriptionEn(String descriptionEn) {
        this.descriptionEn = descriptionEn;
    }

    public String getDescriptionTr() {
        return descriptionTr;
    }

    public void setDescriptionTr(String descriptionTr) {
        this.descriptionTr = descriptionTr;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }
}
