package com.nefora.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "pattern_translation", uniqueConstraints = {
        @UniqueConstraint(name = "uq_pattern_locale", columnNames = {"pattern_id", "locale"})
})
public class PatternTranslation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pattern_id", nullable = false)
    private BreathPattern pattern;

    @Column(name = "locale", length = 5, nullable = false)
    private String locale;

    @Column(name = "name", length = 120, nullable = false)
    private String name;

    @Column(name = "subtitle", length = 200, nullable = false)
    private String subtitle;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BreathPattern getPattern() {
        return pattern;
    }

    public void setPattern(BreathPattern pattern) {
        this.pattern = pattern;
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

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }
}
