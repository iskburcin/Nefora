package com.nefora.backend.repository;

import com.nefora.backend.entity.ExerciseCategory;
import com.nefora.backend.entity.ExerciseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExerciseItemRepository extends JpaRepository<ExerciseItem, Long> {

    List<ExerciseItem> findAllByCategoryAndIsActiveTrueOrderBySortOrderAsc(ExerciseCategory category);

    Optional<ExerciseItem> findByCode(String code);
}
