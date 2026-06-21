package com.nefora.backend.repository;

import com.nefora.backend.entity.BreathSession;
import com.nefora.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BreathSessionRepository extends JpaRepository<BreathSession, Long> {

    List<BreathSession> findAllByUserOrderByStartedAtDesc(User user);

    @Query("SELECT bs FROM BreathSession bs JOIN FETCH bs.pattern WHERE bs.user = :user ORDER BY bs.endedAt DESC")
    List<BreathSession> findRecentSessionsForUser(@Param("user") User user);

    @Query("SELECT bs FROM BreathSession bs WHERE bs.user = :user AND bs.completed = true AND bs.startedAt >= :since ORDER BY bs.startedAt DESC")
    List<BreathSession> findCompletedSessionsSince(@Param("user") User user, @Param("since") LocalDateTime since);

    @Query("SELECT COALESCE(SUM(bs.durationSeconds), 0) FROM BreathSession bs WHERE bs.user = :user AND bs.startedAt >= :start AND bs.startedAt < :end")
    Integer sumDurationSecondsInPeriod(@Param("user") User user, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT DISTINCT CAST(bs.startedAt AS date) FROM BreathSession bs WHERE bs.user = :user AND bs.completed = true ORDER BY CAST(bs.startedAt AS date) DESC")
    List<java.sql.Date> findCompletedSessionDates(@Param("user") User user);

    long countByCompleted(boolean completed);
}
