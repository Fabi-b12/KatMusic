package com.streaming.KatMusic.controller;

import com.streaming.KatMusic.model.Artista;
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
@RequestMapping("/artista")
@RequiredArgsConstructor
public class ArtistaController {

    private final ArtistaService artistaService;

    @GetMapping
    public String listArtistas(Model model) {
        List<Artista> artistas = artistaService.getAllArtistas();
        model.addAttribute("artistas", artistas);
        return "artista_list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("artista", new Artista());
        return "artista_form";
    }

    @PostMapping
    public String createArtista(@Valid @ModelAttribute Artista artista,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Error en los datos del formulario");
            return "redirect:/artista/new";
        }

        try {
            artistaService.createArtista(artista);
            redirectAttributes.addFlashAttribute("success", "Artista creado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear el artista: " + e.getMessage());
            return "redirect:/artista/new";
        }

        return "redirect:/artista";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Artista artista = artistaService.getArtistaById(id)
                    .orElseThrow(() -> new RuntimeException("Artista no encontrado"));
            model.addAttribute("artista", artista);
            return "artista_form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Artista no encontrado");
            return "redirect:/artista";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateArtista(@PathVariable Long id,
            @Valid @ModelAttribute Artista artista,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Error en los datos del formulario");
            return "redirect:/artista/edit/" + id;
        }

        try {
            artista.setIdArtista(id);
            artistaService.updateArtista(artista);
            redirectAttributes.addFlashAttribute("success", "Artista actualizado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar el artista: " + e.getMessage());
            return "redirect:/artista/edit/" + id;
        }

        return "redirect:/artista";
    }

    @GetMapping("/delete/{id}")
    public String deleteArtista(@PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            artistaService.deleteArtista(id);
            redirectAttributes.addFlashAttribute("success", "Artista eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar el artista: " + e.getMessage());
        }

        return "redirect:/artista";
    }
}
