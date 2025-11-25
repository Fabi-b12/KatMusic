package com.streaming.KatMusic.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.streaming.KatMusic.model.Music;
import com.streaming.KatMusic.service.MusicService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


@Controller
@RequestMapping("/music")
@RequiredArgsConstructor
public class MusicController {

    private final MusicService musicService;

    @GetMapping
    public String listMusic(Model model) {
        List<Music> musicList = musicService.getAllMusic();
        model.addAttribute("musicList", musicList);
        return "music_list";
    }

    @GetMapping("/search")
    public String showSearchPage(Model model) {
        return "music_search";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("music", new Music());
        return "music_form";
    }
    @PostMapping
    public String createMusic(@Valid @ModelAttribute Music music, BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Error en los datos del formulario");
            return "redirect:/music/new";
        }

        try {
            musicService.createMusic(music);
            redirectAttributes.addFlashAttribute("success", "Canción creada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear la canción: " + e.getMessage());
            return "redirect:/music/new";
        }

        return "redirect:/music";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Music music = musicService.getMusicById(id)
                    .orElseThrow(() -> new RuntimeException("Canción no encontrada"));
            model.addAttribute("music", music);
            return "music_form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Canción no encontrada");
            return "redirect:/music";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateMusic(@PathVariable Long id, @Valid @ModelAttribute Music music,
            BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Error en los datos del formulario");
            return "redirect:/music/edit/" + id;
        }

        try {
            music.setIdMusic(id);
            musicService.updateMusic(music);
            redirectAttributes.addFlashAttribute("success", "Canción actualizada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la canción: " + e.getMessage());
            return "redirect:/music/edit/" + id;
        }

        return "redirect:/music";
    }

    @GetMapping("/delete/{id}")
    public String deleteMusic(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            musicService.deleteMusic(id);
            redirectAttributes.addFlashAttribute("success", "Canción eliminada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la canción: " + e.getMessage());
        }

        return "redirect:/music";
    }

    @GetMapping("/delete-all")
    public String deleteAllMusic(RedirectAttributes redirectAttributes) {
        try {
            musicService.deleteAllMusic();
            redirectAttributes.addFlashAttribute("success", "Todas las canciones han sido eliminadas exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar todas las canciones: " + e.getMessage());
        }

        return "redirect:/music";
    }
}
