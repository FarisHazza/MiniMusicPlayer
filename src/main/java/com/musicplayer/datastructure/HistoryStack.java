package com.musicplayer.datastructure;

import com.musicplayer.model.Song;

public class HistoryStack {
    private static class StackNode {
        Song data;
        StackNode next;

        StackNode(Song data) {
            this.data = data;
        }
    }

    private StackNode top;
    private int size;

    public HistoryStack() {
        this.top = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }

    public void push(Song song) {
        if (song == null) {
            return;
        }
        // Cegah duplikasi beruntun jika lagu yang sama diputar ulang
        if (top != null && top.data.getId().equals(song.getId())) {
            return;
        }
        StackNode newNode = new StackNode(song);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public Song pop() {
        if (isEmpty()) {
            return null;
        }
        Song popped = top.data;
        top = top.next;
        size--;
        return popped;
    }

    public Song peek() {
        return isEmpty() ? null : top.data;
    }

    public void clear() {
        top = null;
        size = 0;
    }

    public Song[] toArray() {
        Song[] result = new Song[size];
        StackNode cursor = top;
        int idx = 0;
        while (cursor != null) {
            result[idx++] = cursor.data;
            cursor = cursor.next;
        }
        return result;
    }
}