package com.nefora.backend.repository;

import com.nefora.backend.entity.ExerciseItem;
import com.nefora.backend.entity.ExerciseItemTranslation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExerciseItemTranslationRepository extends JpaRepository<ExerciseItemTranslation, Long> {

    Optional<ExerciseItemTranslation> findByExerciseItemAndLocale(ExerciseItem exerciseItem, String locale);

    List<ExerciseItemTranslation> findByExerciseItem(ExerciseItem exerciseItem);
}
