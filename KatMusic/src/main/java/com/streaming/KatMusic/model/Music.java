package com.streaming.KatMusic.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "music")
public class Music {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMusic;

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 1, max = 100, message = "El título debe tener entre 1 y 100 caracteres")
    private String titulo;

    @NotBlank(message = "La duración es obligatoria")
    @Pattern(regexp = "^\\d{1,2}:\\d{2}$", message = "La duración debe tener formato MM:SS o M:SS")
    private String duracion;

    @Min(value = 0, message = "Las reproducciones no pueden ser negativas")
    private int reproducciones;

    @NotBlank(message = "La ruta del archivo es obligatoria")
    private String rutaArchivo;

    @NotNull(message = "El artista es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_artista", nullable = false)
    private Artista artista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_album")
    private Album album;

    @ManyToMany(mappedBy = "musicList")
    private List<Playlist> playlists = new ArrayList<>();

}
