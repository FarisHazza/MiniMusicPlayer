package com.musicplayer.service;

import com.musicplayer.model.Song;
import javazoom.jl.player.Player;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public class AudioPlayerService {
    private final AtomicLong playbackSession = new AtomicLong(0);
    private volatile Player activePlayer;
    private volatile boolean playing;

    public boolean isPlaying() {
        return playing;
    }

    public synchronized void stop() {
        playbackSession.incrementAndGet();
        playing = false;
        Player playerToClose = activePlayer;
        activePlayer = null;
        if (playerToClose != null) {
            try {
                playerToClose.close();
            } catch (Exception ignored) {
                // Abaikan error minor saat menutup stream
            }
        }
    }

    public void play(Song song, Runnable onNaturalFinish, Consumer<String> onError) {
        if (song == null || song.getAudioUrl() == null || song.getAudioUrl().isBlank()) {
            if (onError != null) {
                onError.accept("URL atau lokasi audio lagu tidak valid.");
            }
            return;
        }

        stop();
        final long sessionId = playbackSession.incrementAndGet();

        Thread audioThread = new Thread(() -> {
            InputStream stream = null;
            Player player = null;
            boolean finishedNaturally = false;

            try {
                stream = openAudioStream(song);

                // Batalkan jika user sudah menekan Stop/Next saat koneksi baru selesai
                if (sessionId != playbackSession.get()) {
                    return;
                }

                player = new Player(stream);
                synchronized (AudioPlayerService.this) {
                    if (sessionId != playbackSession.get()) {
                        player.close();
                        return;
                    }
                    activePlayer = player;
                    playing = true;
                }

                player.play();

                if (sessionId == playbackSession.get()) {
                    finishedNaturally = true;
                }
            } catch (Exception ex) {
                if (sessionId == playbackSession.get() && onError != null) {
                    onError.accept("Gagal memutar audio (" + song.getTitle() + "): " + ex.getMessage());
                }
            } finally {
                if (player != null) {
                    try {
                        player.close();
                    } catch (Exception ignored) {
                    }
                }
                if (stream != null) {
                    try {
                        stream.close();
                    } catch (IOException ignored) {
                    }
                }
                synchronized (AudioPlayerService.this) {
                    if (sessionId == playbackSession.get()) {
                        playing = false;
                        activePlayer = null;
                    }
                }
            }

            if (finishedNaturally && onNaturalFinish != null) {
                onNaturalFinish.run();
            }
        }, "AudioPlayer-Thread-" + sessionId);

        audioThread.setDaemon(true);
        audioThread.start();
    }

    private InputStream openAudioStream(Song song) throws IOException {
        String source = song.getAudioUrl();

        if (song.isLocal()) {
            if (source.startsWith("/")) {
                InputStream resourceStream = AudioPlayerService.class.getResourceAsStream(source);
                if (resourceStream == null) {
                    throw new IOException("Resource lokal tidak ditemukan: " + source);
                }
                return new BufferedInputStream(resourceStream);
            } else {
                File file = new File(source);
                if (!file.exists() || !file.isFile()) {
                    throw new IOException("File MP3 lokal tidak ditemukan: " + source);
                }
                return new BufferedInputStream(new FileInputStream(file));
            }
        }

        HttpURLConnection conn = (HttpURLConnection) URI.create(source).toURL().openConnection();
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(15_000);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("User-Agent", "MiniMusicPlayer/1.0");

        int status = conn.getResponseCode();
        if (status != HttpURLConnection.HTTP_OK) {
            throw new IOException("Server audio menolak permintaan (HTTP " + status + ")");
        }
        return new BufferedInputStream(conn.getInputStream());
    }
}