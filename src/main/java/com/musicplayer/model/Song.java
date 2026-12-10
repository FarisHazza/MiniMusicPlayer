package com.musicplayer.model;

public class Song {
    private final String id;
    private final String title;
    private final String artist;
    private final int durationSec;
    private final String audioUrl;
    private final boolean local;

    public Song(String id, String title, String artist, int durationSec, String audioUrl, boolean local) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.durationSec = Math.max(0, durationSec);
        this.audioUrl = audioUrl;
        this.local = local;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public int getDurationSec() {
        return durationSec;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public boolean isLocal() {
        return local;
    }

    public String getFormattedDuration() {
        int minutes = durationSec / 60;
        int seconds = durationSec % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    public String toString() {
        return title + " - " + artist + " (" + getFormattedDuration() + ")";
    }
}