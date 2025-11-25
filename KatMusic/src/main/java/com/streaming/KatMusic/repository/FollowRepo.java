package com.streaming.KatMusic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.streaming.KatMusic.model.Artista;
import com.streaming.KatMusic.model.Follow;
import com.streaming.KatMusic.model.User;

public interface FollowRepo extends JpaRepository<Follow, Long> {

    Optional<Follow> findByFollowerAndFollowed(User follower, Artista followed);

    List<Follow> findByFollower(User follower);

    boolean existsByFollowerAndFollowed(User follower, Artista followed);
}
