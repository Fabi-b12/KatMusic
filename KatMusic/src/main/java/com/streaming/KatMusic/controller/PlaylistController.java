package com.streaming.KatMusic.controller;

import java.util.List;
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.streaming.KatMusic.model.Playlist;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.service.PlaylistService;
import com.streaming.KatMusic.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/playlist")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;
    private final UserService userService;

    @GetMapping
    public String listPlaylists(Model model, Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        List<Playlist> playlists = playlistService.getPlaylistsByUser(user.getUser_id());
        model.addAttribute("playlists", playlists);
        return "playlist_list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("playlist", new Playlist());
        return "playlist_form";
    }

    @PostMapping
    public String createPlaylist(@ModelAttribute Playlist playlist,
            RedirectAttributes redirectAttributes,
            Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        try {
            playlistService.createPlaylist(playlist, user.getUser_id());
            redirectAttributes.addFlashAttribute("success", "Playlist creada exitosamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/playlist/new";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear la playlist: " + e.getMessage());
            return "redirect:/playlist/new";
        }

        return "redirect:/playlist";
    }

    @GetMapping("/{id}")
    public String showPlaylistDetail(@PathVariable Long id, Model model,
            Principal principal, RedirectAttributes redirectAttributes) {
        User user = userService.getUserByEmail(principal.getName());
        try {
            Playlist playlist = playlistService.getPlaylistById(id)
                    .orElseThrow(() -> new RuntimeException("Playlist no encontrada"));

            // Verificar que la playlist pertenece al usuario
            if (!playlist.getUser().getUser_id().equals(user.getUser_id())) {
                redirectAttributes.addFlashAttribute("error", "No tienes acceso a esta playlist");
                return "redirect:/playlist";
            }

            model.addAttribute("playlist", playlist);
            return "playlist_detail";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Playlist no encontrada");
            return "redirect:/playlist";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model,
            Principal principal, RedirectAttributes redirectAttributes) {
        User user = userService.getUserByEmail(principal.getName());
        try {
            Playlist playlist = playlistService.getPlaylistById(id)
                    .orElseThrow(() -> new RuntimeException("Playlist no encontrada"));

            // Verificar que la playlist pertenece al usuario
            if (!playlist.getUser().getUser_id().equals(user.getUser_id())) {
                redirectAttributes.addFlashAttribute("error", "No tienes permisos para editar esta playlist");
                return "redirect:/playlist";
            }

            model.addAttribute("playlist", playlist);
            return "playlist_form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Playlist no encontrada");
            return "redirect:/playlist";
        }
    }

    @PostMapping("/edit/{id}")
    public String updatePlaylist(@PathVariable Long id, @RequestParam String nombre,
            RedirectAttributes redirectAttributes, Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        try {
            playlistService.updatePlaylist(id, nombre, user.getUser_id());
            redirectAttributes.addFlashAttribute("success", "Playlist actualizada exitosamente");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/playlist/edit/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la playlist: " + e.getMessage());
            return "redirect:/playlist/edit/" + id;
        }

        return "redirect:/playlist";
    }

    @GetMapping("/delete/{id}")
    public String deletePlaylist(@PathVariable Long id, RedirectAttributes redirectAttributes,
            Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        try {
            playlistService.deletePlaylist(id, user.getUser_id());
            redirectAttributes.addFlashAttribute("success", "Playlist eliminada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la playlist: " + e.getMessage());
        }

        return "redirect:/playlist";
    }

    @PostMapping("/{playlistId}/add-music/{musicId}")
    public String addMusicToPlaylist(@PathVariable Long playlistId, @PathVariable Long musicId,
            RedirectAttributes redirectAttributes, Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        try {
            playlistService.addMusicToPlaylist(playlistId, musicId, user.getUser_id());
            redirectAttributes.addFlashAttribute("success", "Canción agregada a la playlist");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al agregar la canción: " + e.getMessage());
        }

        return "redirect:/music";
    }

    @GetMapping("/{playlistId}/remove-music/{musicId}")
    public String removeMusicFromPlaylist(@PathVariable Long playlistId, @PathVariable Long musicId,
            RedirectAttributes redirectAttributes, Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        try {
            playlistService.removeMusicFromPlaylist(playlistId, musicId, user.getUser_id());
            redirectAttributes.addFlashAttribute("success", "Canción removida de la playlist");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al remover la canción: " + e.getMessage());
        }

        return "redirect:/playlist/" + playlistId;
    }

}
