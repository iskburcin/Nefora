package com.nefora.backend.repository;

import com.nefora.backend.entity.TrainingPlan;
import com.nefora.backend.entity.TrainingPlanItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingPlanItemRepository extends JpaRepository<TrainingPlanItem, Long> {

    List<TrainingPlanItem> findAllByPlanOrderByOrderIndexAsc(TrainingPlan plan);
}
