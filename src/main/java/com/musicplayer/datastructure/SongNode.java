package com.musicplayer.datastructure;

import com.musicplayer.model.Song;

public class SongNode {
    public Song data;
    public SongNode next;
    public SongNode previous;

    public SongNode(Song data) {
        this.data = data;
    }
}