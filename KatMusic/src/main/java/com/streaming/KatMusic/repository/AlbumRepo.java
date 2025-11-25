package com.streaming.KatMusic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.streaming.KatMusic.model.Album;
import com.streaming.KatMusic.model.Artista;

public interface AlbumRepo extends JpaRepository<Album, Long> {

    Optional<Album> findByTitulo(String titulo);

    List<Album> findByArtista(Artista artista);
}
