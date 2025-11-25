package com.streaming.KatMusic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.streaming.KatMusic.model.Playlist;
import com.streaming.KatMusic.model.User;

public interface PlaylistRepo extends JpaRepository<Playlist, Long> {

    List<Playlist> findByUser(User user);

    /**
     * Verifica si existe una playlist con el nombre especificado para un usuario
     */
    boolean existsByNombreAndUser(String nombre, User user);

    /**
     * Busca una playlist por nombre y usuario
     */
    Optional<Playlist> findByNombreAndUser(String nombre, User user);

    /**
     * Cuenta el número de playlists de un usuario
     */
    long countByUser(User user);
}
