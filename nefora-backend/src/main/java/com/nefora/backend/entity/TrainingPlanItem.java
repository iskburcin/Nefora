package com.nefora.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "training_plan_item", indexes = {
        @Index(name = "idx_plan_item_plan", columnList = "plan_id"),
        @Index(name = "idx_plan_item_order", columnList = "plan_id, order_index")
})
public class TrainingPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private TrainingPlan plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "ref_type", length = 40, nullable = false)
    private RefType refType;

    @Column(name = "ref_id", nullable = false)
    private Long refId;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex = 0;

    @Column(name = "override_duration_seconds")
    private Integer overrideDurationSeconds;

    @Column(name = "override_reps")
    private Integer overrideReps;

    @Column(name = "rest_after_seconds", nullable = false)
    private Integer restAfterSeconds = 30;

    @Column(name = "metronome_enabled", nullable = false)
    private Boolean metronomeEnabled = false;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TrainingPlan getPlan() {
        return plan;
    }

    public void setPlan(TrainingPlan plan) {
        this.plan = plan;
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

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public Integer getOverrideDurationSeconds() {
        return overrideDurationSeconds;
    }

    public void setOverrideDurationSeconds(Integer overrideDurationSeconds) {
        this.overrideDurationSeconds = overrideDurationSeconds;
    }

    public Integer getOverrideReps() {
        return overrideReps;
    }

    public void setOverrideReps(Integer overrideReps) {
        this.overrideReps = overrideReps;
    }

    public Integer getRestAfterSeconds() {
        return restAfterSeconds;
    }

    public void setRestAfterSeconds(Integer restAfterSeconds) {
        this.restAfterSeconds = restAfterSeconds;
    }

    public Boolean getMetronomeEnabled() {
        return metronomeEnabled;
    }

    public void setMetronomeEnabled(Boolean metronomeEnabled) {
        this.metronomeEnabled = metronomeEnabled;
    }
}
