package com.musicplayer.controller;

public interface PlayerStateListener {
    void onStateChanged(String statusMessage);
    void onPlaybackError(String errorMessage);
}