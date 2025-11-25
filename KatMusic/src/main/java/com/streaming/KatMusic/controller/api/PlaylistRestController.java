package com.streaming.KatMusic.controller.api;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.streaming.KatMusic.model.Playlist;
import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.service.PlaylistService;
import com.streaming.KatMusic.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/playlists")
@RequiredArgsConstructor
public class PlaylistRestController {

    private final PlaylistService playlistService;
    private final UserService userService;

    @GetMapping("/user")
    public ResponseEntity<List<Playlist>> getUserPlaylists(Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }
        User user = userService.getUserByEmail(principal.getName());
        List<Playlist> playlists = playlistService.getPlaylistsByUser(user.getUser_id());
        return ResponseEntity.ok(playlists);
    }
}
