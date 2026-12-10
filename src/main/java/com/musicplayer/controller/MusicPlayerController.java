package com.musicplayer.controller;

import com.musicplayer.datastructure.HistoryStack;
import com.musicplayer.datastructure.MusicQueue;
import com.musicplayer.datastructure.PlaylistDLL;
import com.musicplayer.datastructure.PlaylistSorter;
import com.musicplayer.datastructure.SongHashTable;
import com.musicplayer.model.Song;
import com.musicplayer.service.AudioPlayerService;
import com.musicplayer.service.LocalFallbackLoader;
import com.musicplayer.service.MusicApiClient;

import java.io.File;
import java.io.IOException;

public class MusicPlayerController {
    private final PlaylistDLL playlist;
    private final MusicQueue queue;
    private final HistoryStack history;
    private final SongHashTable idIndex;
    private final SongHashTable titleIndex;

    private final AudioPlayerService audioService;
    private final MusicApiClient apiClient;
    private final LocalFallbackLoader localLoader;

    private PlayerStateListener listener;
    private Song nowPlaying;
    private String playSource;
    private boolean loopPlaylist;

    public MusicPlayerController() {
        this.playlist = new PlaylistDLL();
        this.queue = new MusicQueue();
        this.history = new HistoryStack();
        this.idIndex = new SongHashTable(53);
        this.titleIndex = new SongHashTable(53);

        this.audioService = new AudioPlayerService();
        this.apiClient = new MusicApiClient();
        this.localLoader = new LocalFallbackLoader();

        this.nowPlaying = null;
        this.playSource = "-";
        this.loopPlaylist = false;
    }

    public void setListener(PlayerStateListener listener) {
        this.listener = listener;
    }

    public void loadBundledFallbackSamples() {
        Song[] samples = localLoader.loadAvailableSamples();
        int added = 0;
        for (int i = 0; i < samples.length; i++) {
            if (addSongToPlaylistLast(samples[i])) {
                added++;
            }
        }
        if (added > 0) {
            notifyStateChanged(added + " lagu fallback lokal dimuat ke playlist.");
        }
    }

    public Song createLocalSong(File mp3File, String artist) {
        return localLoader.createSongFromLocalFile(mp3File, artist);
    }

    // ==================== OPERASI PLAYLIST (DOUBLY LINKED LIST + HASH TABLE) ====================

    public boolean addSongToPlaylistLast(Song song) {
        if (song == null || idIndex.containsKey(song.getId())) {
            notifyStateChanged("Gagal: lagu sudah ada di playlist (terdeteksi oleh Hash Table).");
            return false;
        }
        playlist.insertLast(song);
        idIndex.insert(song.getId(), song);
        titleIndex.insert(song.getTitle(), song);
        notifyStateChanged("Ditambahkan di akhir playlist: " + song.getTitle());
        return true;
    }

    public boolean addSongToPlaylistFirst(Song song) {
        if (song == null || idIndex.containsKey(song.getId())) {
            notifyStateChanged("Gagal: lagu sudah ada di playlist (terdeteksi oleh Hash Table).");
            return false;
        }
        playlist.insertFirst(song);
        idIndex.insert(song.getId(), song);
        titleIndex.insert(song.getTitle(), song);
        notifyStateChanged("Ditambahkan di awal playlist: " + song.getTitle());
        return true;
    }

    public boolean insertSongAfter(String targetSongId, Song newSong) {
        if (newSong == null || targetSongId == null) {
            return false;
        }
        if (idIndex.containsKey(newSong.getId())) {
            notifyStateChanged("Gagal: lagu sudah ada di playlist (terdeteksi oleh Hash Table).");
            return false;
        }
        boolean inserted = playlist.insertAfter(targetSongId, newSong);
        if (inserted) {
            idIndex.insert(newSong.getId(), newSong);
            titleIndex.insert(newSong.getTitle(), newSong);
            notifyStateChanged("Disisipkan setelah ID " + targetSongId + ": " + newSong.getTitle());
        } else {
            notifyStateChanged("Target lagu untuk insertAfter tidak ditemukan.");
        }
        return inserted;
    }

    public boolean removeSongFromPlaylist(String songId) {
        if (songId == null) {
            return false;
        }
        boolean isCurrentlyPlayingThis = nowPlaying != null
                && nowPlaying.getId().equals(songId)
                && "Playlist".equals(playSource);

        if (isCurrentlyPlayingThis) {
            audioService.stop();
            nowPlaying = null;
            playSource = "-";
        }

        Song removed = playlist.deleteKey(songId);
        if (removed == null) {
            notifyStateChanged("Lagu tidak ditemukan di playlist.");
            return false;
        }

        idIndex.delete(removed.getId());
        titleIndex.delete(removed.getTitle());
        notifyStateChanged("Dihapus dari playlist: " + removed.getTitle());
        return true;
    }

    // ==================== OPERASI QUEUE (FIFO) ====================

    public void enqueueSong(Song song) {
        if (song == null) {
            return;
        }
        queue.insert(song);
        notifyStateChanged("Masuk antrian (Queue FIFO): " + song.getTitle());
    }

    public void clearQueue() {
        queue.clear();
        notifyStateChanged("Antrian Queue dikosongkan.");
    }

    // ==================== OPERASI STACK (LIFO RECENTLY PLAYED) ====================

    public void playFromHistoryPop() {
        Song lastPlayed = history.pop();
        if (lastPlayed == null) {
            notifyStateChanged("Riwayat pemutaran (Stack) masih kosong.");
            return;
        }
        startPlayback(lastPlayed, "Riwayat (Stack Pop)", false);
    }

    public void clearHistory() {
        history.clear();
        notifyStateChanged("Riwayat pemutaran dikosongkan.");
    }

    // ==================== KONTROL PEMUTARAN (DLL + QUEUE + STACK) ====================

    public void playPlaylistSongById(String songId) {
        Song selected = playlist.selectById(songId);
        if (selected == null) {
            notifyStateChanged("Lagu tidak ditemukan di playlist.");
            return;
        }
        startPlayback(selected, "Playlist", true);
    }

    public void playCurrentOrStart() {
        if (playlist.getCurrentSong() != null) {
            startPlayback(playlist.getCurrentSong(), "Playlist", true);
        } else if (!queue.isEmpty()) {
            Song queued = queue.remove();
            startPlayback(queued, "Queue", true);
        } else {
            notifyStateChanged("Playlist dan Queue kosong. Tambahkan lagu terlebih dahulu.");
        }
    }

    public void stopPlayback() {
        audioService.stop();
        notifyStateChanged("Pemutaran dihentikan.");
    }

    public void playNext() {
        // Prioritas 1: ambil dari Queue (FIFO) tanpa menggeser pointer current DLL
        if (!queue.isEmpty()) {
            Song nextFromQueue = queue.remove();
            startPlayback(nextFromQueue, "Queue", true);
            return;
        }

        // Prioritas 2: geser maju di Doubly Linked List
        Song nextFromPlaylist = playlist.moveNext(loopPlaylist);
        if (nextFromPlaylist != null) {
            startPlayback(nextFromPlaylist, "Playlist", true);
        } else {
            audioService.stop();
            notifyStateChanged("Sudah mencapai akhir playlist.");
        }
    }

    public void playPrevious() {
        // Jika sedang memutar lagu sisipan dari Queue, kembali dulu ke node current di Playlist
        if ("Queue".equals(playSource) && playlist.getCurrentSong() != null) {
            startPlayback(playlist.getCurrentSong(), "Playlist", true);
            return;
        }

        Song prevFromPlaylist = playlist.movePrevious(loopPlaylist);
        if (prevFromPlaylist != null) {
            startPlayback(prevFromPlaylist, "Playlist", true);
        } else {
            notifyStateChanged("Sudah berada di awal playlist.");
        }
    }

    private void startPlayback(Song targetSong, String sourceLabel, boolean recordPreviousToHistory) {
        if (recordPreviousToHistory && nowPlaying != null) {
            history.push(nowPlaying);
        }

        nowPlaying = targetSong;
        playSource = sourceLabel;
        notifyStateChanged("Memutar [" + sourceLabel + "]: " + targetSong.getTitle() + " - " + targetSong.getArtist());

        audioService.play(
                targetSong,
                () -> {
                    // Otomatis lanjut ke lagu berikutnya jika lagu selesai secara alami
                    playNext();
                },
                errorMessage -> {
                    if (listener != null) {
                        listener.onPlaybackError(errorMessage);
                    }
                    notifyStateChanged("Pemutaran gagal.");
                }
        );
    }

    // ==================== QUICK SORT & HASH TABLE SEARCH ====================

    public void sortPlaylist(PlaylistSorter.SortBy criteria, boolean ascending) {
        if (playlist.size() <= 1) {
            notifyStateChanged("Minimal 2 lagu di playlist untuk menjalankan Quick Sort.");
            return;
        }
        Song[] snapshot = playlist.toArray();
        PlaylistSorter.quickSort(snapshot, criteria, ascending);
        playlist.rebuildFromArray(snapshot);

        String arah = ascending ? "Ascending" : "Descending";
        notifyStateChanged("Playlist diurutkan dengan Quick Sort (" + criteria + " - " + arah + ").");
    }

    // Pencarian O(1) exact match lewat Hash Table (ID atau Judul persis)
    public Song findSongExactByHash(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        Song byId = idIndex.find(key);
        if (byId != null) {
            return byId;
        }
        return titleIndex.find(key);
    }

    // Filter parsial (contains) secara linear untuk kotak pencarian tabel
    public Song[] filterPlaylistPartial(String keyword) {
        Song[] all = playlist.toArray();
        if (keyword == null || keyword.isBlank()) {
            return all;
        }

        String q = keyword.trim().toLowerCase();
        Song[] temp = new Song[all.length];
        int count = 0;

        for (int i = 0; i < all.length; i++) {
            if (all[i].getTitle().toLowerCase().contains(q)
                    || all[i].getArtist().toLowerCase().contains(q)
                    || all[i].getId().toLowerCase().contains(q)) {
                temp[count++] = all[i];
            }
        }

        Song[] filtered = new Song[count];
        System.arraycopy(temp, 0, filtered, 0, count);
        return filtered;
    }

    // ==================== PENCARIAN API ONLINE ====================

    public Song[] searchOnline(String keyword) throws IOException, InterruptedException {
        return apiClient.searchSongs(keyword);
    }

    // ==================== GETTER STATUS UNTUK UI ====================

    public Song[] getPlaylistSnapshot() {
        return playlist.toArray();
    }

    public Song[] getQueueSnapshot() {
        return queue.toArray();
    }

    public Song[] getHistorySnapshot() {
        return history.toArray();
    }

    public Song getNowPlaying() {
        return nowPlaying;
    }

    public String getPlaySource() {
        return playSource;
    }

    public boolean isAudioPlaying() {
        return audioService.isPlaying();
    }

    public Song getPlaylistCurrentSong() {
        return playlist.getCurrentSong();
    }

    public Song getPlaylistPrevPreview() {
        return playlist.getPreviousSongPreview();
    }

    public Song getPlaylistNextPreview() {
        return playlist.getNextSongPreview();
    }

    public int getPlaylistSize() {
        return playlist.size();
    }

    public int getQueueSize() {
        return queue.size();
    }

    public int getHistorySize() {
        return history.size();
    }

    public boolean isLoopPlaylist() {
        return loopPlaylist;
    }

    public void setLoopPlaylist(boolean loopPlaylist) {
        this.loopPlaylist = loopPlaylist;
        notifyStateChanged("Mode Loop Playlist: " + (loopPlaylist ? "AKTIF" : "NONAKTIF"));
    }

    public void shutdown() {
        audioService.stop();
    }

    private void notifyStateChanged(String message) {
        if (listener != null) {
            listener.onStateChanged(message);
        }
    }
}