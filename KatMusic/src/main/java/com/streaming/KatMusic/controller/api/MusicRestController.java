package com.streaming.KatMusic.controller.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.streaming.KatMusic.model.Music;
import com.streaming.KatMusic.service.MusicService;
import com.streaming.KatMusic.service.SpotifyApiService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/music")
@RequiredArgsConstructor
public class MusicRestController {

    private final MusicService musicService;
    @SuppressWarnings("unused")
    private final SpotifyApiService spotifyApiService;

    @GetMapping("/search")
    public List<Map<String, Object>> searchTracks(@RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {

        return new ArrayList<>();
    }

    @PostMapping("/spotify")
    public ResponseEntity<?> addMusicFromSpotify(@RequestBody Map<String, Object> musicData) {
        try {
            String titulo = (String) musicData.get("titulo");
            String artistaNombre = (String) musicData.get("artista");
            String albumTitulo = (String) musicData.get("album");
            String duracion = (String) musicData.get("duracion");
            String rutaArchivo = (String) musicData.get("rutaArchivo");

            if (titulo == null || titulo.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El título es obligatorio");
            }
            if (artistaNombre == null || artistaNombre.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El artista es obligatorio");
            }
            if (duracion == null || duracion.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("La duración es obligatoria");
            }
            if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("La ruta del archivo es obligatoria");
            }

            Music nuevaMusica = musicService.createMusicFromSpotify(titulo, artistaNombre, albumTitulo, duracion,
                    rutaArchivo);
            return ResponseEntity.ok(nuevaMusica);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al agregar la canción: " + e.getMessage());
        }
    }
}
