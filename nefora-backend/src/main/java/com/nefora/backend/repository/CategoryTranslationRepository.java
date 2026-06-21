package com.nefora.backend.repository;

import com.nefora.backend.entity.CategoryTranslation;
import com.nefora.backend.entity.ExerciseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryTranslationRepository extends JpaRepository<CategoryTranslation, Long> {

    Optional<CategoryTranslation> findByCategoryAndLocale(ExerciseCategory category, String locale);

    List<CategoryTranslation> findByCategory(ExerciseCategory category);
}
