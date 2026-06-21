package com.nefora.backend.repository;

import com.nefora.backend.entity.ExerciseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExerciseCategoryRepository extends JpaRepository<ExerciseCategory, Long> {

    List<ExerciseCategory> findAllByIsActiveTrueOrderBySortOrderAsc();

    Optional<ExerciseCategory> findByCode(String code);
}
