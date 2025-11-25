package com.streaming.KatMusic.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.streaming.KatMusic.service.FollowService;
import com.streaming.KatMusic.service.NodeJsApiService;
import com.streaming.KatMusic.service.SpotifyApiService;
import com.streaming.KatMusic.service.UserService;
import com.streaming.KatMusic.model.User;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
public class ExternalApiController {

    private final SpotifyApiService spotifyApiService;
    private final NodeJsApiService nodeJsApiService;
    private final FollowService followService;
    private final UserService userService;

    @GetMapping("/nodejs/search/tracks")
    public ResponseEntity<List<Map<String, Object>>> searchNodeJsTracks(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> tracks = nodeJsApiService.searchTracks(query, limit)
                    .map(nodeJsApiService::processSearchResults)
                    .block();
            return ResponseEntity.ok(tracks != null ? tracks : new ArrayList<>());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    @GetMapping("/spotify/search/artists")
    public ResponseEntity<List<Map<String, Object>>> searchSpotifyArtists(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> artists = spotifyApiService.searchArtists(query, limit)
                    .map(spotifyApiService::processArtistSearchResults)
                    .block();
            return ResponseEntity.ok(artists != null ? artists : new ArrayList<>());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    @GetMapping("/nodejs/search/artists")
    public ResponseEntity<List<Map<String, Object>>> searchNodeJsArtists(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> artists = nodeJsApiService.searchArtists(query, limit)
                    .map(nodeJsApiService::processArtistSearchResults)
                    .block();
            return ResponseEntity.ok(artists != null ? artists : new ArrayList<>());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    @GetMapping("/spotify/search/albums")
    public ResponseEntity<List<Map<String, Object>>> searchSpotifyAlbums(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> albums = spotifyApiService.searchAlbums(query, limit)
                    .map(spotifyApiService::processAlbumSearchResults)
                    .block();
            return ResponseEntity.ok(albums != null ? albums : new ArrayList<>());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    @GetMapping("/nodejs/search/albums")
    public ResponseEntity<List<Map<String, Object>>> searchNodeJsAlbums(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> albums = nodeJsApiService.searchAlbums(query, limit)
                    .map(nodeJsApiService::processAlbumSearchResults)
                    .block();
            return ResponseEntity.ok(albums != null ? albums : new ArrayList<>());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    @GetMapping("/unified/search/tracks")
    public ResponseEntity<Map<String, List<Map<String, Object>>>> unifiedSearchTracks(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int limit) {
        Map<String, List<Map<String, Object>>> results = new java.util.HashMap<>();

        try {
            List<Map<String, Object>> spotifyTracks = spotifyApiService.searchTracks(query, limit)
                    .map(spotifyApiService::processSearchResults)
                    .block();
            results.put("spotify", spotifyTracks != null ? spotifyTracks : new ArrayList<>());
        } catch (Exception e) {
            results.put("spotify", new ArrayList<>());
        }

        try {
            List<Map<String, Object>> nodeJsTracks = nodeJsApiService.searchTracks(query, limit)
                    .map(nodeJsApiService::processSearchResults)
                    .block();
            results.put("nodejs", nodeJsTracks != null ? nodeJsTracks : new ArrayList<>());
        } catch (Exception e) {
            results.put("nodejs", new ArrayList<>());
        }

        return ResponseEntity.ok(results);
    }

    @PostMapping("/follow/artist")
    public ResponseEntity<Map<String, Object>> followArtist(
            @RequestParam Long artistId,
            Principal principal) {

        Map<String, Object> response = new java.util.HashMap<>();

        if (principal == null) {
            response.put("success", false);
            response.put("message", "Debes iniciar sesión para seguir artistas");
            return ResponseEntity.status(401).body(response);
        }

        User user = userService.getUserByEmail(principal.getName());

        try {
            boolean followed = followService.followArtist(user.getUser_id(), artistId);
            if (followed) {
                response.put("success", true);
                response.put("message", "Artista seguido exitosamente");
                response.put("following", true);
            } else {
                response.put("success", false);
                response.put("message", "Ya sigues a este artista");
                response.put("following", true);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al seguir al artista: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/unfollow/artist")
    public ResponseEntity<Map<String, Object>> unfollowArtist(
            @RequestParam Long artistId,
            Principal principal) {

        Map<String, Object> response = new java.util.HashMap<>();

        if (principal == null) {
            response.put("success", false);
            response.put("message", "Debes iniciar sesión para dejar de seguir artistas");
            return ResponseEntity.status(401).body(response);
        }

        User user = userService.getUserByEmail(principal.getName());

        try {
            boolean unfollowed = followService.unfollowArtist(user.getUser_id(), artistId);
            if (unfollowed) {
                response.put("success", true);
                response.put("message", "Has dejado de seguir al artista");
                response.put("following", false);
            } else {
                response.put("success", false);
                response.put("message", "No estabas siguiendo a este artista");
                response.put("following", false);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al dejar de seguir al artista: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/follow/status")
    public ResponseEntity<Map<String, Object>> checkFollowStatus(
            @RequestParam Long artistId,
            Principal principal) {

        Map<String, Object> response = new java.util.HashMap<>();

        if (principal == null) {
            response.put("loggedIn", false);
            response.put("following", false);
            return ResponseEntity.ok(response);
        }

        User user = userService.getUserByEmail(principal.getName());

        try {
            boolean following = followService.isFollowing(user.getUser_id(), artistId);
            response.put("loggedIn", true);
            response.put("following", following);
        } catch (Exception e) {
            response.put("loggedIn", true);
            response.put("following", false);
            response.put("error", e.getMessage());
        }

        return ResponseEntity.ok(response);
    }
}
