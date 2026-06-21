package com.nefora.backend.repository;

import com.nefora.backend.entity.TrainingPlan;
import com.nefora.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingPlanRepository extends JpaRepository<TrainingPlan, Long> {

    List<TrainingPlan> findAllByUserAndIsActiveTrue(User user);
}
