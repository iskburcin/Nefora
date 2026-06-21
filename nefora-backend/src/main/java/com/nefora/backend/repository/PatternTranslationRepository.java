package com.nefora.backend.repository;

import com.nefora.backend.entity.BreathPattern;
import com.nefora.backend.entity.PatternTranslation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatternTranslationRepository extends JpaRepository<PatternTranslation, Long> {

    Optional<PatternTranslation> findByPatternAndLocale(BreathPattern pattern, String locale);

    List<PatternTranslation> findByPattern(BreathPattern pattern);
}
