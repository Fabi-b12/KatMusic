package com.streaming.KatMusic.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.streaming.KatMusic.model.Album;
import com.streaming.KatMusic.model.Artista;
import com.streaming.KatMusic.model.Music;
import com.streaming.KatMusic.repository.AlbumRepo;
import com.streaming.KatMusic.repository.ArtistaRepo;
import com.streaming.KatMusic.repository.MusicRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MusicService {

    private final MusicRepo musicRepo;
    private final ArtistaRepo artistaRepo;
    private final AlbumRepo albumRepo;

    public Music createMusic(Music music) {
        if (music.getRutaArchivo() == null || music.getRutaArchivo().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo es obligatoria");
        }
        return musicRepo.save(music);
    }

    public Music createMusicFromDeezer(String titulo, String artistaNombre, String albumTitulo, String duracion, String rutaArchivo) {
        Artista artista = artistaRepo.findByNombre(artistaNombre)
                .orElseGet(() -> {
                    Artista nuevoArtista = new Artista();
                    nuevoArtista.setNombre(artistaNombre);
                    return artistaRepo.save(nuevoArtista);
                });

        Album album = null;
        if (albumTitulo != null && !albumTitulo.trim().isEmpty()) {
            album = albumRepo.findByTitulo(albumTitulo)
                    .orElseGet(() -> {
                        Album nuevoAlbum = new Album();
                        nuevoAlbum.setTitulo(albumTitulo);
                        nuevoAlbum.setArtista(artista);
                        return albumRepo.save(nuevoAlbum);
                    });
        }

        Music music = new Music();
        music.setTitulo(titulo);
        music.setArtista(artista);
        music.setAlbum(album);
        music.setDuracion(duracion);
        music.setReproducciones(0);
        music.setRutaArchivo(rutaArchivo);

        return musicRepo.save(music);
    }

    public Music createMusicFromSpotify(String titulo, String artistaNombre, String albumTitulo, String duracion, String rutaArchivo) {
        Artista artista = artistaRepo.findByNombre(artistaNombre)
                .orElseGet(() -> {
                    Artista nuevoArtista = new Artista();
                    nuevoArtista.setNombre(artistaNombre);
                    return artistaRepo.save(nuevoArtista);
                });

        Album album = null;
        if (albumTitulo != null && !albumTitulo.trim().isEmpty()) {
            album = albumRepo.findByTitulo(albumTitulo)
                    .orElseGet(() -> {
                        Album nuevoAlbum = new Album();
                        nuevoAlbum.setTitulo(albumTitulo);
                        nuevoAlbum.setArtista(artista);
                        return albumRepo.save(nuevoAlbum);
                    });
        }

        Music music = new Music();
        music.setTitulo(titulo);
        music.setArtista(artista);
        music.setAlbum(album);
        music.setDuracion(duracion);
        music.setReproducciones(0);
        music.setRutaArchivo(rutaArchivo);

        return musicRepo.save(music);
    }

    public List<Music> getAllMusic() {
        List<Music> musicList = musicRepo.findAll();
        musicList.forEach(music -> {
            if (music.getArtista() != null) {
                music.getArtista().getNombre();
            }
            if (music.getAlbum() != null) {
                music.getAlbum().getTitulo();
            }
        });
        return musicList;
    }

    public Optional<Music> getMusicById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID de la música no puede ser nulo");
        }
        return musicRepo.findById(id);
    }

    public Music updateMusic(Music music) {
        if (music.getRutaArchivo() == null || music.getRutaArchivo().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo es obligatoria");
        }
        return musicRepo.save(music);
    }

    public void deleteMusic(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El ID de la música no puede ser nulo");
        }
        musicRepo.deleteById(id);
    }

    public void deleteAllMusic() {
        musicRepo.deleteAll();
    }
}
