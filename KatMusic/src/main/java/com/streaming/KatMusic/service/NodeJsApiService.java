package com.streaming.KatMusic.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NodeJsApiService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${nodejs.api.base.url}")
    private String nodeApiBase;

    public NodeJsApiService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper,
            @Value("${nodejs.api.base.url}") String nodeApiBase) {
        if (webClientBuilder == null || objectMapper == null || nodeApiBase == null || nodeApiBase.trim().isEmpty()) {
            throw new IllegalArgumentException("WebClient builder, ObjectMapper y nodeApiBase no pueden ser nulos");
        }
        this.webClient = webClientBuilder.baseUrl(nodeApiBase).build();
        this.objectMapper = objectMapper;
        this.nodeApiBase = nodeApiBase;
    }

    public Mono<JsonNode> searchTracks(String query, int limit) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/search/tracks")
                        .queryParam("q", query)
                        .queryParam("limit", limit)
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseJson);
    }

    public Mono<JsonNode> searchArtists(String query, int limit) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/search/artists")
                        .queryParam("q", query)
                        .queryParam("limit", limit)
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseJson);
    }

    public Mono<JsonNode> searchAlbums(String query, int limit) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/search/albums")
                        .queryParam("q", query)
                        .queryParam("limit", limit)
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseJson);
    }

    public Mono<JsonNode> getTrackById(String trackId) {
        return webClient.get()
                .uri("/api/tracks/{id}", trackId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseJson);
    }

    public Mono<JsonNode> getArtistById(String artistId) {
        return webClient.get()
                .uri("/api/artists/{id}", artistId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseJson);
    }

    public Mono<JsonNode> getAlbumById(String albumId) {
        return webClient.get()
                .uri("/api/albums/{id}", albumId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseJson);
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
        } else if (searchResponse.isArray()) {
            for (JsonNode trackNode : searchResponse) {
                tracks.add(createTrackObject(trackNode));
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
                    if (artistNode.has("images") && artistNode.get("images").isArray()
                            && artistNode.get("images").size() > 0) {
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
                    if (albumNode.has("images") && albumNode.get("images").isArray()
                            && albumNode.get("images").size() > 0) {
                        album.put("cover", albumNode.get("images").get(0).get("url").asText());
                    }
                    if (albumNode.has("artists") && albumNode.get("artists").isArray()
                            && albumNode.get("artists").size() > 0) {
                        album.put("artist", albumNode.get("artists").get(0).get("name").asText());
                    }
                    albums.add(album);
                }
            }
        }

        return albums;
    }
}
