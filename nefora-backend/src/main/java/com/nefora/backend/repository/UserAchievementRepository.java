package com.nefora.backend.repository;

import com.nefora.backend.entity.User;
import com.nefora.backend.entity.UserAchievement;
import com.nefora.backend.entity.UserAchievementId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, UserAchievementId> {

    List<UserAchievement> findAllByUser(User user);

    List<UserAchievement> findAllByUserAndNotifiedFalse(User user);
}
