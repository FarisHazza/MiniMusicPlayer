package com.musicplayer.datastructure;

import com.musicplayer.model.Song;

public class SongHashTable {
    private static class HashNode {
        String key;
        Song value;
        HashNode next;

        HashNode(String key, Song value) {
            this.key = key;
            this.value = value;
        }
    }

    private final HashNode[] buckets;
    private final int capacity;
    private int count;

    public SongHashTable(int capacity) {
        this.capacity = Math.max(7, capacity);
        this.buckets = new HashNode[this.capacity];
        this.count = 0;
    }

    private String normalizeKey(String rawKey) {
        return rawKey.trim().toLowerCase();
    }

    public int hashFunc(String rawKey) {
        String key = normalizeKey(rawKey);
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = 31 * hash + key.charAt(i);
        }
        return (hash & 0x7fffffff) % capacity;
    }

    // Mengembalikan false jika key sudah ada (berguna untuk deteksi anti-duplikat)
    public boolean insert(String rawKey, Song song) {
        if (rawKey == null || rawKey.isBlank() || song == null) {
            return false;
        }
        String key = normalizeKey(rawKey);
        int index = hashFunc(key);

        HashNode cursor = buckets[index];
        while (cursor != null) {
            if (cursor.key.equals(key)) {
                return false;
            }
            cursor = cursor.next;
        }

        HashNode newNode = new HashNode(key, song);
        newNode.next = buckets[index];
        buckets[index] = newNode;
        count++;
        return true;
    }

    public Song find(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            return null;
        }
        String key = normalizeKey(rawKey);
        int index = hashFunc(key);

        HashNode cursor = buckets[index];
        while (cursor != null) {
            if (cursor.key.equals(key)) {
                return cursor.value;
            }
            cursor = cursor.next;
        }
        return null;
    }

    public boolean containsKey(String rawKey) {
        return find(rawKey) != null;
    }

    public Song delete(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            return null;
        }
        String key = normalizeKey(rawKey);
        int index = hashFunc(key);

        HashNode cursor = buckets[index];
        HashNode previous = null;

        while (cursor != null) {
            if (cursor.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = cursor.next;
                } else {
                    previous.next = cursor.next;
                }
                count--;
                return cursor.value;
            }
            previous = cursor;
            cursor = cursor.next;
        }
        return null;
    }

    public int size() {
        return count;
    }

    public int getCapacity() {
        return capacity;
    }
}