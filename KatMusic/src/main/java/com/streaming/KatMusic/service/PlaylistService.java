package com.streaming.KatMusic.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.streaming.KatMusic.model.Music;
import com.streaming.KatMusic.model.Playlist;
import com.streaming.KatMusic.model.Role;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.repository.MusicRepo;
import com.streaming.KatMusic.repository.PlaylistRepo;
import com.streaming.KatMusic.repository.UserRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepo playlistRepo;
    private final UserRepo userRepo;
    private final MusicRepo musicRepo;

    public Playlist createPlaylist(Playlist playlist, Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        if (playlist.getNombre() == null || playlist.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la playlist es obligatorio");
        }

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String nombreTrimmed = playlist.getNombre().trim();
        if (playlistRepo.existsByNombreAndUser(nombreTrimmed, user)) {
            throw new IllegalArgumentException(
                    "Ya existe una playlist con el nombre '" + nombreTrimmed + "' para tu usuario");
        }
        if (user.getRole() == Role.USER) {
            long playlistCount = playlistRepo.countByUser(user);
            if (playlistCount >= 3) {
                throw new IllegalArgumentException(
                        "Usuarios Free solo pueden crear 3 playlists. Actualiza a Premium para playlists ilimitadas.");
            }
        }

        Playlist newPlaylist = new Playlist();
        newPlaylist.setNombre(nombreTrimmed);
        newPlaylist.setUser(user);
        return playlistRepo.save(newPlaylist);
    }

    public List<Playlist> getPlaylistsByUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return playlistRepo.findByUser(user);
    }

    public Optional<Playlist> getPlaylistById(Long playlistId) {
        if (playlistId == null) {
            throw new IllegalArgumentException("El ID de la playlist no puede ser nulo");
        }
        return playlistRepo.findById(playlistId);
    }

    public Playlist updatePlaylist(Long playlistId, String newName, Long userId) {
        if (playlistId == null || userId == null) {
            throw new IllegalArgumentException("El ID de la playlist y del usuario no pueden ser nulos");
        }
        Playlist playlist = playlistRepo.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist no encontrada"));

        if (!playlist.getUser().getUser_id().equals(userId)) {
            throw new RuntimeException("No tienes permisos para modificar esta playlist");
        }

        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la playlist es obligatorio");
        }

        String nombreTrimmed = newName.trim();

        if (!playlist.getNombre().equals(nombreTrimmed)) {
            User user = playlist.getUser();
            if (playlistRepo.existsByNombreAndUser(nombreTrimmed, user)) {
                throw new IllegalArgumentException(
                        "Ya existe una playlist con el nombre '" + nombreTrimmed + "' para tu usuario");
            }
        }

        playlist.setNombre(nombreTrimmed);
        return playlistRepo.save(playlist);
    }

    public void deletePlaylist(Long playlistId, Long userId) {
        if (playlistId == null || userId == null) {
            throw new IllegalArgumentException("El ID de la playlist y del usuario no pueden ser nulos");
        }
        Playlist playlist = playlistRepo.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist no encontrada"));

        if (!playlist.getUser().getUser_id().equals(userId)) {
            throw new RuntimeException("No tienes permisos para eliminar esta playlist");
        }

        playlistRepo.delete(playlist);
    }

    public Playlist addMusicToPlaylist(Long playlistId, Long musicId, Long userId) {
        if (playlistId == null || musicId == null || userId == null) {
            throw new IllegalArgumentException("Los IDs de la playlist, música y usuario no pueden ser nulos");
        }
        Playlist playlist = playlistRepo.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist no encontrada"));

        if (!playlist.getUser().getUser_id().equals(userId)) {
            throw new RuntimeException("No tienes permisos para modificar esta playlist");
        }

        Music music = musicRepo.findById(musicId)
                .orElseThrow(() -> new RuntimeException("Canción no encontrada"));

        if (!playlist.getMusicList().contains(music)) {
            playlist.getMusicList().add(music);
            return playlistRepo.save(playlist);
        }

        return playlist;
    }

    public Playlist removeMusicFromPlaylist(Long playlistId, Long musicId, Long userId) {
        if (playlistId == null || musicId == null || userId == null) {
            throw new IllegalArgumentException("Los IDs de la playlist, música y usuario no pueden ser nulos");
        }
        Playlist playlist = playlistRepo.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist no encontrada"));

        if (!playlist.getUser().getUser_id().equals(userId)) {
            throw new RuntimeException("No tienes permisos para modificar esta playlist");
        }

        Music music = musicRepo.findById(musicId)
                .orElseThrow(() -> new RuntimeException("Canción no encontrada"));

        playlist.getMusicList().remove(music);
        return playlistRepo.save(playlist);
    }

    public Playlist createPlaylistFromDeezer(String nombre, Long userId, List<Long> musicIds) {
        if (userId == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la playlist es obligatorio");
        }

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String nombreTrimmed = nombre.trim();

        if (playlistRepo.existsByNombreAndUser(nombreTrimmed, user)) {
            throw new IllegalArgumentException(
                    "Ya existe una playlist con el nombre '" + nombreTrimmed + "' para tu usuario");
        }

        Playlist playlist = new Playlist();
        playlist.setNombre(nombreTrimmed);
        playlist.setUser(user);

        for (Long musicId : musicIds) {
            if (musicId != null) {
                Music music = musicRepo.findById(musicId).orElse(null);
                if (music != null) {
                    playlist.getMusicList().add(music);
                }
            }
        }

        return playlistRepo.save(playlist);
    }
}
