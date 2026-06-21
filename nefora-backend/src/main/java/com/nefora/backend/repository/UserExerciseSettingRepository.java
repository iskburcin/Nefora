package com.nefora.backend.repository;

import com.nefora.backend.entity.RefType;
import com.nefora.backend.entity.User;
import com.nefora.backend.entity.UserExerciseSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserExerciseSettingRepository extends JpaRepository<UserExerciseSetting, Long> {

    Optional<UserExerciseSetting> findByUserAndRefTypeAndRefId(User user, RefType refType, Long refId);
}
