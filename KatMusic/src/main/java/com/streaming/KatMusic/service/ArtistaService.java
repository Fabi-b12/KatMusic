package com.streaming.KatMusic.service;

import com.streaming.KatMusic.model.Artista;
import com.streaming.KatMusic.repository.ArtistaRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ArtistaService {

    private final ArtistaRepo artistaRepo;

    public Artista createArtista(Artista artista) {
        if (artista.getNombre() == null || artista.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del artista es obligatorio");
        }
        return artistaRepo.save(artista);
    }

    public List<Artista> getAllArtistas() {
        return artistaRepo.findAll();
    }
    public Optional<Artista> getArtistaById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del artista no puede ser nulo");
        }
        return artistaRepo.findById(id);
    }

    public Optional<Artista> findByNombre(String nombre) {
        return artistaRepo.findByNombre(nombre);
    }
    public Artista updateArtista(Artista artista) {
        if (artista.getNombre() == null || artista.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del artista es obligatorio");
        }
        return artistaRepo.save(artista);
    }

    public void deleteArtista(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del artista no puede ser nulo");
        }
        artistaRepo.deleteById(id);
    }
}
