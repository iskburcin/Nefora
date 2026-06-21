package com.nefora.backend.repository;

import com.nefora.backend.entity.TongueTwister;
import com.nefora.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TongueTwisterRepository extends JpaRepository<TongueTwister, Long> {

    List<TongueTwister> findAllByLanguageAndIsActiveTrue(String language);

    java.util.Optional<TongueTwister> findByTextAndLanguage(String text, String language);

    @Query("SELECT tt FROM TongueTwister tt WHERE (tt.ownerUser IS NULL OR tt.ownerUser = :user) AND tt.language = :language AND tt.isActive = true ORDER BY tt.createdAt DESC")
    List<TongueTwister> findAvailableTwistersForUser(@Param("user") User user, @Param("language") String language);

    @Query("SELECT tt FROM TongueTwister tt WHERE tt.ownerUser IS NULL AND tt.language = :language AND tt.isActive = true ORDER BY tt.id ASC")
    List<TongueTwister> findSystemTwisters(@Param("language") String language);
}
