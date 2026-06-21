package com.nefora.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "exercise_item_translation", uniqueConstraints = {
        @UniqueConstraint(name = "uq_exercise_locale", columnNames = {"exercise_item_id", "locale"})
})
public class ExerciseItemTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_item_id", nullable = false)
    private ExerciseItem exerciseItem;

    @Column(name = "locale", length = 5, nullable = false)
    private String locale;

    @Column(name = "name", length = 120, nullable = false)
    private String name;

    @Column(name = "description", length = 500, nullable = false)
    private String description;

    @Column(name = "instruction_text", columnDefinition = "TEXT")
    private String instructionText;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ExerciseItem getExerciseItem() {
        return exerciseItem;
    }

    public void setExerciseItem(ExerciseItem exerciseItem) {
        this.exerciseItem = exerciseItem;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInstructionText() {
        return instructionText;
    }

    public void setInstructionText(String instructionText) {
        this.instructionText = instructionText;
    }
}
