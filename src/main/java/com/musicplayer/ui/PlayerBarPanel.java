package com.musicplayer.ui;

import com.musicplayer.controller.MusicPlayerController;
import com.musicplayer.model.Song;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

public class PlayerBarPanel extends JPanel {
    private final MusicPlayerController controller;

    private final JLabel lblNowPlaying;
    private final JLabel lblSource;
    private final JLabel lblDllPointers;
    private final JCheckBox chkLoop;

    public PlayerBarPanel(MusicPlayerController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(12, 6));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(215, 222, 232)),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        // Kiri: Informasi lagu aktif & pointer DLL
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);

        lblNowPlaying = new JLabel("Belum ada lagu yang diputar");
        lblNowPlaying.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblNowPlaying.setForeground(new Color(22, 33, 56));

        lblSource = new JLabel("[Sumber: -]");
        lblSource.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSource.setForeground(new Color(45, 98, 224));

        titleRow.add(lblNowPlaying);
        titleRow.add(lblSource);

        lblDllPointers = new JLabel("Pointer DLL: Prev [null]  <---  [Current: null]  --->  Next [null]");
        lblDllPointers.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDllPointers.setForeground(new Color(95, 108, 128));
        lblDllPointers.setBorder(BorderFactory.createEmptyBorder(4, 8, 0, 0));

        infoPanel.add(titleRow);
        infoPanel.add(Box.createVerticalStrut(2));
        infoPanel.add(lblDllPointers);

        // Kanan: Tombol kontrol pemutar
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        controlsPanel.setOpaque(false);

        JButton btnPrev = new JButton("|<< Prev");
        JButton btnPlay = new JButton("> Play");
        JButton btnStop = new JButton("[] Stop");
        JButton btnNext = new JButton("Next >>|");
        chkLoop = new JCheckBox("Loop Playlist");
        chkLoop.setOpaque(false);

        btnPlay.setBackground(new Color(45, 98, 224));
        btnPlay.setForeground(Color.WHITE);

        btnPrev.addActionListener(e -> controller.playPrevious());
        btnPlay.addActionListener(e -> controller.playCurrentOrStart());
        btnStop.addActionListener(e -> controller.stopPlayback());
        btnNext.addActionListener(e -> controller.playNext());
        chkLoop.addActionListener(e -> controller.setLoopPlaylist(chkLoop.isSelected()));

        controlsPanel.add(chkLoop);
        controlsPanel.add(btnPrev);
        controlsPanel.add(btnPlay);
        controlsPanel.add(btnStop);
        controlsPanel.add(btnNext);

        add(infoPanel, BorderLayout.CENTER);
        add(controlsPanel, BorderLayout.EAST);
    }

    public void refreshData() {
        Song active = controller.getNowPlaying();
        if (active != null) {
            String stateTag = controller.isAudioPlaying() ? "MEMUTAR" : "BERHENTI";
            lblNowPlaying.setText(stateTag + ": " + active.getTitle() + " - " + active.getArtist());
            lblSource.setText("[Sumber: " + controller.getPlaySource() + "]");
        } else {
            lblNowPlaying.setText("Belum ada lagu yang diputar");
            lblSource.setText("[Sumber: -]");
        }

        Song prev = controller.getPlaylistPrevPreview();
        Song curr = controller.getPlaylistCurrentSong();
        Song next = controller.getPlaylistNextPreview();

        String prevText = (prev != null) ? shorten(prev.getTitle()) : "null";
        String currText = (curr != null) ? shorten(curr.getTitle()) : "null";
        String nextText = (next != null) ? shorten(next.getTitle()) : "null";

        lblDllPointers.setText("Pointer DLL: Prev [" + prevText + "]  <---  [Current: " + currText + "]  --->  Next [" + nextText + "]");
        chkLoop.setSelected(controller.isLoopPlaylist());
    }

    private String shorten(String text) {
        if (text == null) {
            return "null";
        }
        return text.length() > 22 ? text.substring(0, 19) + "..." : text;
    }
}