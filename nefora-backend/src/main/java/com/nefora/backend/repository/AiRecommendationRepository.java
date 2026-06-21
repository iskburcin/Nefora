package com.nefora.backend.repository;

import com.nefora.backend.entity.AiRecommendation;
import com.nefora.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiRecommendationRepository extends JpaRepository<AiRecommendation, Long> {

    List<AiRecommendation> findAllByUserAndIsDismissedFalseOrderByCreatedAtDesc(User user);
}
