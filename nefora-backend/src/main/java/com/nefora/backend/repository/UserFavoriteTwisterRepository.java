package com.nefora.backend.repository;

import com.nefora.backend.entity.TongueTwister;
import com.nefora.backend.entity.User;
import com.nefora.backend.entity.UserFavoriteTwister;
import com.nefora.backend.entity.UserFavoriteTwisterId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserFavoriteTwisterRepository extends JpaRepository<UserFavoriteTwister, UserFavoriteTwisterId> {

    List<UserFavoriteTwister> findAllByUser(User user);

    Optional<UserFavoriteTwister> findByUserAndTwister(User user, TongueTwister twister);

    boolean existsByUserAndTwister(User user, TongueTwister twister);

    List<UserFavoriteTwister> findByTwister(TongueTwister twister);
}
