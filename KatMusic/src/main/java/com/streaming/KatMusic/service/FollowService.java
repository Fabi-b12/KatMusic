package com.streaming.KatMusic.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.streaming.KatMusic.model.Artista;
import com.streaming.KatMusic.model.Follow;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.repository.ArtistaRepo;
import com.streaming.KatMusic.repository.FollowRepo;
import com.streaming.KatMusic.repository.UserRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FollowService {

    private final FollowRepo followRepo;
    private final UserRepo userRepo;
    private final ArtistaRepo artistaRepo;

    public boolean followArtist(Long userId, Long artistaId) {
        if (userId == null || artistaId == null) {
            throw new IllegalArgumentException("El ID del usuario y del artista no pueden ser nulos");
        }
        User user = userRepo.findById(userId).orElse(null);
        Artista artista = artistaRepo.findById(artistaId).orElse(null);

        if (user == null || artista == null) {
            return false;
        }

        if (followRepo.existsByFollowerAndFollowed(user, artista)) {
            return false;
        }

        Follow follow = new Follow();
        follow.setFollower(user);
        follow.setFollowed(artista);

        followRepo.save(follow);
        return true;
    }

    public boolean unfollowArtist(Long userId, Long artistaId) {
        if (userId == null || artistaId == null) {
            throw new IllegalArgumentException("El ID del usuario y del artista no pueden ser nulos");
        }
        User user = userRepo.findById(userId).orElse(null);
        Artista artista = artistaRepo.findById(artistaId).orElse(null);

        if (user == null || artista == null) {
            return false;
        }

        Optional<Follow> followOpt = followRepo.findByFollowerAndFollowed(user, artista);
        if (followOpt.isPresent()) {
            Follow follow = followOpt.get();
            if (follow != null) {
                followRepo.delete(follow);
            }
            return true;
        }

        return false;
    }

    public boolean isFollowing(Long userId, Long artistaId) {
        if (userId == null || artistaId == null) {
            throw new IllegalArgumentException("El ID del usuario y del artista no pueden ser nulos");
        }
        User user = userRepo.findById(userId).orElse(null);
        Artista artista = artistaRepo.findById(artistaId).orElse(null);

        if (user == null || artista == null) {
            return false;
        }

        return followRepo.existsByFollowerAndFollowed(user, artista);
    }

    public List<Follow> getFollowsByUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) {
            return List.of();
        }
        return followRepo.findByFollower(user);
    }
}
