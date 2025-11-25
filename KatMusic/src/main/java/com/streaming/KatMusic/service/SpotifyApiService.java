package com.streaming.KatMusic.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SpotifyApiService {

    private final WebClient webClient;
    private final WebClient authWebClient;
    private final ObjectMapper objectMapper;

    @Value("${spotify.client.id}")
    private String clientId;

    @Value("${spotify.client.secret}")
    private String clientSecret;    

    private static final String SPOTIFY_API_BASE = "https://api.spotify.com/v1";
    private static final String SPOTIFY_AUTH_BASE = "https://accounts.spotify.com";

    private String accessToken;
    private Instant tokenExpiry;

    public SpotifyApiService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.baseUrl(SPOTIFY_API_BASE).build();
        this.authWebClient = webClientBuilder.baseUrl(SPOTIFY_AUTH_BASE).build();
        this.objectMapper = objectMapper;
    }

    private Mono<String> getAccessToken() {
        if (accessToken != null && tokenExpiry != null && Instant.now().isBefore(tokenExpiry)) {
            return Mono.just(accessToken);
        }

        String credentials = clientId + ":" + clientSecret;
        String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes());

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");

        return authWebClient.post()
                .uri("/api/token")
                .header("Authorization", "Basic " + encodedCredentials)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .body(BodyInserters.fromFormData(body))
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseTokenResponse);
    }

    private String parseTokenResponse(String tokenResponse) {
        try {
            JsonNode tokenNode = objectMapper.readTree(tokenResponse);
            this.accessToken = tokenNode.get("access_token").asText();
            int expiresIn = tokenNode.get("expires_in").asInt();
            this.tokenExpiry = Instant.now().plusSeconds(expiresIn - 60);
            return this.accessToken;
        } catch (Exception e) {
            throw new RuntimeException("Error parsing token response: " + e.getMessage(), e);
        }
    }

    public Mono<JsonNode> searchTracks(String query, int limit) {
        return getAccessToken()
                .flatMap(token -> webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/search")
                                .queryParam("q", query)
                                .queryParam("type", "track")
                                .queryParam("limit", limit)
                                .build())
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::parseJson));
    }

    public Mono<JsonNode> searchArtists(String query, int limit) {
        return getAccessToken()
                .flatMap(token -> webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/search")
                                .queryParam("q", query)
                                .queryParam("type", "artist")
                                .queryParam("limit", limit)
                                .build())
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::parseJson));
    }

    public Mono<JsonNode> searchAlbums(String query, int limit) {
        return getAccessToken()
                .flatMap(token -> webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/search")
                                .queryParam("q", query)
                                .queryParam("type", "album")
                                .queryParam("limit", limit)
                                .build())
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::parseJson));
    }

    public Mono<JsonNode> getTrackById(String trackId) {
        return getAccessToken()
                .flatMap(token -> webClient.get()
                        .uri("/tracks/{id}", trackId)
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::parseJson));
    }

    public Mono<JsonNode> getArtistById(String artistId) {
        return getAccessToken()
                .flatMap(token -> webClient.get()
                        .uri("/artists/{id}", artistId)
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::parseJson));
    }

    public Mono<JsonNode> getAlbumById(String albumId) {
        return getAccessToken()
                .flatMap(token -> webClient.get()
                        .uri("/albums/{id}", albumId)
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::parseJson));
    }

    public Mono<JsonNode> getAlbumTracks(String albumId, int limit) {
        return getAccessToken()
                .flatMap(token -> webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/albums/{id}/tracks")
                                .queryParam("limit", limit)
                                .build(albumId))
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::parseJson));
    }

    public Mono<JsonNode> getArtistTopTracks(String artistId, String market) {
        return getAccessToken()
                .flatMap(token -> webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/artists/{id}/top-tracks")
                                .queryParam("market", market != null ? market : "US")
                                .build(artistId))
                        .header("Authorization", "Bearer " + token)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .bodyToMono(String.class)
                        .map(this::parseJson));
    }

    private JsonNode parseJson(String jsonString) {
        try {
            return objectMapper.readTree(jsonString);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing JSON response: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> createTrackObject(JsonNode trackNode) {
        Map<String, Object> track = new HashMap<>();
        track.put("id", trackNode.get("id").asText());
        track.put("title", trackNode.get("name").asText());
        track.put("duration", trackNode.get("duration_ms").asInt() / 1000);

        if (trackNode.has("artists") && trackNode.get("artists").isArray() && trackNode.get("artists").size() > 0) {
            JsonNode artistNode = trackNode.get("artists").get(0);
            Map<String, Object> artist = new HashMap<>();
            artist.put("id", artistNode.get("id").asText());
            artist.put("name", artistNode.get("name").asText());
            track.put("artist", artist);
        }

        if (trackNode.has("album")) {
            JsonNode albumNode = trackNode.get("album");
            Map<String, Object> album = new HashMap<>();
            album.put("id", albumNode.get("id").asText());
            album.put("title", albumNode.get("name").asText());
            if (albumNode.has("images") && albumNode.get("images").isArray() && albumNode.get("images").size() > 0) {
                album.put("cover", albumNode.get("images").get(0).get("url").asText());
            }
            track.put("album", album);
        }

        if (trackNode.has("preview_url") && !trackNode.get("preview_url").isNull()) {
            track.put("preview", trackNode.get("preview_url").asText());
        }

        return track;
    }

    public List<Map<String, Object>> processSearchResults(JsonNode searchResponse) {
        List<Map<String, Object>> tracks = new ArrayList<>();

        if (searchResponse.has("tracks") && searchResponse.get("tracks").has("items")) {
            JsonNode items = searchResponse.get("tracks").get("items");
            if (items.isArray()) {
                for (JsonNode trackNode : items) {
                    tracks.add(createTrackObject(trackNode));
                }
            }
        }

        return tracks;
    }

    public List<Map<String, Object>> processArtistSearchResults(JsonNode searchResponse) {
        List<Map<String, Object>> artists = new ArrayList<>();

        if (searchResponse.has("artists") && searchResponse.get("artists").has("items")) {
            JsonNode items = searchResponse.get("artists").get("items");
            if (items.isArray()) {
                for (JsonNode artistNode : items) {
                    Map<String, Object> artist = new HashMap<>();
                    artist.put("id", artistNode.get("id").asText());
                    artist.put("name", artistNode.get("name").asText());
                    if (artistNode.has("images") && artistNode.get("images").isArray() && artistNode.get("images").size() > 0) {
                        artist.put("image", artistNode.get("images").get(0).get("url").asText());
                    }
                    artists.add(artist);
                }
            }
        }

        return artists;
    }

    public List<Map<String, Object>> processAlbumSearchResults(JsonNode searchResponse) {
        List<Map<String, Object>> albums = new ArrayList<>();

        if (searchResponse.has("albums") && searchResponse.get("albums").has("items")) {
            JsonNode items = searchResponse.get("albums").get("items");
            if (items.isArray()) {
                for (JsonNode albumNode : items) {
                    Map<String, Object> album = new HashMap<>();
                    album.put("id", albumNode.get("id").asText());
                    album.put("title", albumNode.get("name").asText());
                    if (albumNode.has("images") && albumNode.get("images").isArray() && albumNode.get("images").size() > 0) {
                        album.put("cover", albumNode.get("images").get(0).get("url").asText());
                    }
                    if (albumNode.has("artists") && albumNode.get("artists").isArray() && albumNode.get("artists").size() > 0) {
                        album.put("artist", albumNode.get("artists").get(0).get("name").asText());
                    }
                    albums.add(album);
                }
            }
        }

        return albums;
    }
}
