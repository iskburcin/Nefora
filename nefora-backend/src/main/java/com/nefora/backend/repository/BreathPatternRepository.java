package com.nefora.backend.repository;

import com.nefora.backend.entity.BreathPattern;
import com.nefora.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BreathPatternRepository extends JpaRepository<BreathPattern, Long> {

    Optional<BreathPattern> findByCode(String code);

    List<BreathPattern> findAllByOwnerUserIsNullAndIsActiveTrueOrderBySortOrderAsc();

    @Query("SELECT bp FROM BreathPattern bp WHERE (bp.ownerUser IS NULL OR bp.ownerUser = :user) AND bp.isActive = true ORDER BY bp.sortOrder ASC, bp.createdAt DESC")
    List<BreathPattern> findAvailablePatternsForUser(@Param("user") User user);

    @Query("SELECT bp FROM BreathPattern bp WHERE bp.ownerUser IS NULL AND bp.isActive = true ORDER BY bp.sortOrder ASC")
    List<BreathPattern> findSystemPatterns();
}
