package com.streaming.KatMusic.controller;

import com.streaming.KatMusic.model.Album;
import com.streaming.KatMusic.model.Artista;
import com.streaming.KatMusic.service.AlbumService;
import com.streaming.KatMusic.service.ArtistaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Controller
@RequestMapping("/album")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;
    private final ArtistaService artistaService;

    @GetMapping
    public String listAlbums(Model model) {
        List<Album> albums = albumService.getAllAlbums();
        model.addAttribute("albums", albums);
        return "album_list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<Artista> artistas = artistaService.getAllArtistas();
        model.addAttribute("album", new Album());
        model.addAttribute("artistas", artistas);
        return "album_form";
    }

    @PostMapping
    public String createAlbum(@Valid @ModelAttribute Album album,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Error en los datos del formulario");
            return "redirect:/album/new";
        }

        try {
            albumService.createAlbum(album);
            redirectAttributes.addFlashAttribute("success", "Álbum creado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear el álbum: " + e.getMessage());
            return "redirect:/album/new";
        }

        return "redirect:/album";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Album album = albumService.getAlbumById(id)
                    .orElseThrow(() -> new RuntimeException("Álbum no encontrado"));
            List<Artista> artistas = artistaService.getAllArtistas();
            model.addAttribute("album", album);
            model.addAttribute("artistas", artistas);
            return "album_form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Álbum no encontrado");
            return "redirect:/album";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateAlbum(@PathVariable Long id,
            @Valid @ModelAttribute Album album,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Error en los datos del formulario");
            return "redirect:/album/edit/" + id;
        }

        try {
            album.setIdAlbum(id);
            albumService.updateAlbum(album);
            redirectAttributes.addFlashAttribute("success", "Álbum actualizado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el álbum: " + e.getMessage());
            return "redirect:/album/edit/" + id;
        }

        return "redirect:/album";
    }

    @GetMapping("/delete/{id}")
    public String deleteAlbum(@PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            albumService.deleteAlbum(id);
            redirectAttributes.addFlashAttribute("success", "Álbum eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el álbum: " + e.getMessage());
        }

        return "redirect:/album";
    }
}
