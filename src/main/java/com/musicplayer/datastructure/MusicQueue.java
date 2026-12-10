package com.musicplayer.datastructure;

import com.musicplayer.model.Song;

public class MusicQueue {
    private static class QueueNode {
        Song data;
        QueueNode next;

        QueueNode(Song data) {
            this.data = data;
        }
    }

    private QueueNode front;
    private QueueNode rear;
    private int size;

    public MusicQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }

    // Enqueue (masuk dari belakang/rear)
    public void insert(Song song) {
        if (song == null) {
            return;
        }
        QueueNode newNode = new QueueNode(song);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    // Dequeue (keluar dari depan/front)
    public Song remove() {
        if (isEmpty()) {
            return null;
        }
        Song removed = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return removed;
    }

    public Song peekFront() {
        return isEmpty() ? null : front.data;
    }

    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    public Song[] toArray() {
        Song[] result = new Song[size];
        QueueNode cursor = front;
        int idx = 0;
        while (cursor != null) {
            result[idx++] = cursor.data;
            cursor = cursor.next;
        }
        return result;
    }
}