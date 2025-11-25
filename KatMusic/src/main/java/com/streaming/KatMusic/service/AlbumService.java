package com.streaming.KatMusic.service;

import com.streaming.KatMusic.model.Album;
import com.streaming.KatMusic.model.Artista;
import com.streaming.KatMusic.repository.AlbumRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Transactional
public class AlbumService {

    private final AlbumRepo albumRepo;

    public Album createAlbum(Album album) {
        if (album.getTitulo() == null || album.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título del álbum es obligatorio");
        }
        if (album.getArtista() == null) {
            throw new IllegalArgumentException("El artista es obligatorio");
        }
        return albumRepo.save(album);
    }

    public List<Album> getAllAlbums() {
        return albumRepo.findAll();
    }

    public Optional<Album> getAlbumById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del álbum no puede ser nulo");
        }
        return albumRepo.findById(id);
    }

    /**
     * Buscar álbum por título
     */
    public Optional<Album> findByTitulo(String titulo) {
        return albumRepo.findByTitulo(titulo);
    }

    public List<Album> findByArtista(Artista artista) {
        return albumRepo.findByArtista(artista);
    }

    public Album updateAlbum(Album album) {
        if (album.getTitulo() == null || album.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título del álbum es obligatorio");
        }
        if (album.getArtista() == null) {
            throw new IllegalArgumentException("El artista es obligatorio");
        }
        return albumRepo.save(album);
    }

    public void deleteAlbum(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del álbum no puede ser nulo");
        }
        albumRepo.deleteById(id);
    }
}
