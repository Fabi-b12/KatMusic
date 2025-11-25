package com.streaming.KatMusic.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.streaming.KatMusic.model.Artista;

public interface ArtistaRepo extends JpaRepository<Artista, Long> {

    Optional<Artista> findByNombre(String nombre);
}
