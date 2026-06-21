package com.nefora.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "category_translation", uniqueConstraints = {
        @UniqueConstraint(name = "uq_category_locale", columnNames = {"category_id", "locale"})
})
public class CategoryTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private ExerciseCategory category;

    @Column(name = "locale", length = 5, nullable = false)
    private String locale;

    @Column(name = "name", length = 120, nullable = false)
    private String name;

    @Column(name = "description", length = 500, nullable = false)
    private String description;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ExerciseCategory getCategory() {
        return category;
    }

    public void setCategory(ExerciseCategory category) {
        this.category = category;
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
}
