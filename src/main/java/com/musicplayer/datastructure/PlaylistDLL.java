package com.musicplayer.datastructure;

import com.musicplayer.model.Song;

public class PlaylistDLL {
    private SongNode first;
    private SongNode last;
    private SongNode current;
    private int size;

    public PlaylistDLL() {
        this.first = null;
        this.last = null;
        this.current = null;
        this.size = 0;
    }

    public boolean isEmpty() {
        return first == null;
    }

    public int size() {
        return size;
    }

    public Song getCurrentSong() {
        return (current != null) ? current.data : null;
    }

    public Song getPreviousSongPreview() {
        return (current != null && current.previous != null) ? current.previous.data : null;
    }

    public Song getNextSongPreview() {
        return (current != null && current.next != null) ? current.next.data : null;
    }

    public void insertFirst(Song song) {
        SongNode newNode = new SongNode(song);
        if (isEmpty()) {
            first = newNode;
            last = newNode;
            current = newNode;
        } else {
            first.previous = newNode;
            newNode.next = first;
            first = newNode;
        }
        size++;
    }

    public void insertLast(Song song) {
        SongNode newNode = new SongNode(song);
        if (isEmpty()) {
            first = newNode;
            last = newNode;
            current = newNode;
        } else {
            last.next = newNode;
            newNode.previous = last;
            last = newNode;
        }
        size++;
    }

    public boolean insertAfter(String targetSongId, Song newSong) {
        if (isEmpty() || targetSongId == null) {
            return false;
        }

        SongNode cursor = first;
        while (cursor != null && !cursor.data.getId().equals(targetSongId)) {
            cursor = cursor.next;
        }

        if (cursor == null) {
            return false;
        }

        SongNode newNode = new SongNode(newSong);
        if (cursor == last) {
            newNode.next = null;
            last = newNode;
        } else {
            newNode.next = cursor.next;
            cursor.next.previous = newNode;
        }
        newNode.previous = cursor;
        cursor.next = newNode;
        size++;
        return true;
    }

    public Song deleteFirst() {
        if (isEmpty()) {
            return null;
        }
        return unlink(first);
    }

    public Song deleteLast() {
        if (isEmpty()) {
            return null;
        }
        return unlink(last);
    }

    public Song deleteKey(String songId) {
        if (isEmpty() || songId == null) {
            return null;
        }

        SongNode cursor = first;
        while (cursor != null && !cursor.data.getId().equals(songId)) {
            cursor = cursor.next;
        }

        if (cursor == null) {
            return null;
        }

        return unlink(cursor);
    }

    private Song unlink(SongNode target) {
        // Jika lagu yang dihapus sedang aktif, geser pointer current terlebih dahulu
        if (target == current) {
            if (target.next != null) {
                current = target.next;
            } else {
                current = target.previous;
            }
        }

        if (target == first) {
            first = target.next;
        } else {
            target.previous.next = target.next;
        }

        if (target == last) {
            last = target.previous;
        } else {
            target.next.previous = target.previous;
        }

        target.next = null;
        target.previous = null;
        size--;
        return target.data;
    }

    public Song selectById(String songId) {
        if (isEmpty() || songId == null) {
            return null;
        }
        SongNode cursor = first;
        while (cursor != null) {
            if (cursor.data.getId().equals(songId)) {
                current = cursor;
                return current.data;
            }
            cursor = cursor.next;
        }
        return null;
    }

    public Song moveNext(boolean loop) {
        if (current == null) {
            return null;
        }
        if (current.next != null) {
            current = current.next;
            return current.data;
        }
        if (loop) {
            current = first;
            return current.data;
        }
        return null;
    }

    public Song movePrevious(boolean loop) {
        if (current == null) {
            return null;
        }
        if (current.previous != null) {
            current = current.previous;
            return current.data;
        }
        if (loop) {
            current = last;
            return current.data;
        }
        return null;
    }

    // Traversal manual dari first --> last untuk menyuplai JTable dan Quick Sort
    public Song[] toArray() {
        Song[] result = new Song[size];
        SongNode cursor = first;
        int idx = 0;
        while (cursor != null) {
            result[idx++] = cursor.data;
            cursor = cursor.next;
        }
        return result;
    }

    // Membangun ulang Doubly Linked List setelah diurutkan sambil mempertahankan lagu aktif
    public void rebuildFromArray(Song[] sortedSongs) {
        String activeId = (current != null) ? current.data.getId() : null;

        first = null;
        last = null;
        current = null;
        size = 0;

        if (sortedSongs == null) {
            return;
        }

        for (int i = 0; i < sortedSongs.length; i++) {
            insertLast(sortedSongs[i]);
        }

        if (activeId != null) {
            selectById(activeId);
        }
    }
}