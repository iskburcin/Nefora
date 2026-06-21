package com.nefora.backend.repository;

import com.nefora.backend.entity.PracticeLog;
import com.nefora.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PracticeLogRepository extends JpaRepository<PracticeLog, Long> {

    List<PracticeLog> findAllByUserOrderByCreatedAtDesc(User user);

    @Query("SELECT COALESCE(SUM(pl.durationSeconds), 0) FROM PracticeLog pl WHERE pl.user = :user AND pl.createdAt >= :start AND pl.createdAt < :end")
    Integer sumDurationSecondsInPeriod(@Param("user") User user, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT DISTINCT CAST(pl.createdAt AS date) FROM PracticeLog pl WHERE pl.user = :user AND pl.completed = true ORDER BY CAST(pl.createdAt AS date) DESC")
    List<java.sql.Date> findCompletedPracticeDates(@Param("user") User user);
}
