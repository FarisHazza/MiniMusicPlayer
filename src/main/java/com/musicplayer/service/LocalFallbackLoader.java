package com.musicplayer.service;

import com.musicplayer.model.Song;

import java.io.File;

public class LocalFallbackLoader {

    private static final String[][] BUNDLED_SAMPLES = {
            {"LOC-01", "Sample Track 1", "Local Demo", "30", "/audio/sample1.mp3"},
            {"LOC-02", "Sample Track 2", "Local Demo", "30", "/audio/sample2.mp3"},
            {"LOC-03", "Sample Track 3", "Local Demo", "30", "/audio/sample3.mp3"}
    };

    public Song[] loadAvailableSamples() {
        Song[] temp = new Song[BUNDLED_SAMPLES.length];
        int count = 0;

        for (int i = 0; i < BUNDLED_SAMPLES.length; i++) {
            String path = BUNDLED_SAMPLES[i][4];
            if (LocalFallbackLoader.class.getResource(path) != null) {
                temp[count++] = new Song(
                        BUNDLED_SAMPLES[i][0],
                        BUNDLED_SAMPLES[i][1],
                        BUNDLED_SAMPLES[i][2],
                        Integer.parseInt(BUNDLED_SAMPLES[i][3]),
                        path,
                        true
                );
            }
        }

        Song[] available = new Song[count];
        System.arraycopy(temp, 0, available, 0, count);
        return available;
    }

    public Song createSongFromLocalFile(File mp3File, String customArtist) {
        String rawName = mp3File.getName();
        String title = rawName.toLowerCase().endsWith(".mp3")
                ? rawName.substring(0, rawName.length() - 4)
                : rawName;

        String artist = (customArtist == null || customArtist.isBlank())
                ? "Local File"
                : customArtist.trim();

        String id = "FILE-" + Math.abs(mp3File.getAbsolutePath().hashCode());
        return new Song(id, title, artist, 0, mp3File.getAbsolutePath(), true);
    }
}