package com.musicplayer.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.musicplayer.model.Song;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class MusicApiClient {
    private static final String DEEZER_SEARCH_URL = "https://api.deezer.com/search?limit=15&q=";
    private final HttpClient httpClient;

    public MusicApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public Song[] searchSongs(String keyword) throws IOException, InterruptedException {
        if (keyword == null || keyword.isBlank()) {
            return new Song[0];
        }

        String encodedQuery = URLEncoder.encode(keyword.trim(), StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DEEZER_SEARCH_URL + encodedQuery))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("User-Agent", "MiniMusicPlayer/1.0")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("API mengembalikan status HTTP " + response.statusCode());
        }

        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
        if (!root.has("data") || !root.get("data").isJsonArray()) {
            return new Song[0];
        }

        JsonArray dataArray = root.getAsJsonArray("data");
        Song[] temp = new Song[dataArray.size()];
        int validCount = 0;

        for (int i = 0; i < dataArray.size(); i++) {
            JsonElement elem = dataArray.get(i);
            if (!elem.isJsonObject()) {
                continue;
            }
            JsonObject item = elem.getAsJsonObject();

            String previewUrl = getStringSafe(item, "preview");
            if (previewUrl.isBlank()) {
                // Lewati track yang tidak menyediakan URL stream MP3
                continue;
            }

            String id = "DZ-" + getStringSafe(item, "id");
            String title = getStringSafe(item, "title");
            int duration = item.has("duration") && !item.get("duration").isJsonNull()
                    ? item.get("duration").getAsInt()
                    : 30;

            String artistName = "Unknown Artist";
            if (item.has("artist") && item.get("artist").isJsonObject()) {
                String parsedArtist = getStringSafe(item.getAsJsonObject("artist"), "name");
                if (!parsedArtist.isBlank()) {
                    artistName = parsedArtist;
                }
            }

            temp[validCount++] = new Song(id, title, artistName, duration, previewUrl, false);
        }

        Song[] results = new Song[validCount];
        System.arraycopy(temp, 0, results, 0, validCount);
        return results;
    }

    private String getStringSafe(JsonObject obj, String field) {
        if (!obj.has(field) || obj.get(field).isJsonNull()) {
            return "";
        }
        return obj.get(field).getAsString();
    }
}