package com.musicplayer.ui;

import com.musicplayer.controller.MusicPlayerController;
import com.musicplayer.model.Song;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class QueuePanel extends JPanel {
    private final MusicPlayerController controller;
    private final DefaultTableModel tableModel;

    public QueuePanel(MusicPlayerController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(12, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Antrian Lagu Sisipan (Queue - FIFO)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(new Color(22, 33, 56));
        JLabel lblSub = new JLabel("Lagu yang pertama masuk (FRONT) akan diputar lebih dulu saat tombol Next ditekan.");
        lblSub.setForeground(new Color(100, 112, 130));
        headerPanel.add(lblTitle);
        headerPanel.add(lblSub);

        String[] columns = {"Urutan", "ID", "Judul", "Artis", "Durasi", "Posisi Queue"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable queueTable = new JTable(tableModel);
        queueTable.setRowHeight(28);
        queueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        queueTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(queueTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 235)));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionPanel.setOpaque(false);

        JButton btnDequeuePlay = new JButton("Putar Antrian Terdepan (Dequeue / Next)");
        JButton btnClearQueue = new JButton("Kosongkan Antrian");

        btnDequeuePlay.setBackground(new Color(45, 98, 224));
        btnDequeuePlay.setForeground(Color.WHITE);

        btnDequeuePlay.addActionListener(e -> controller.playNext());
        btnClearQueue.addActionListener(e -> controller.clearQueue());

        actionPanel.add(btnDequeuePlay);
        actionPanel.add(btnClearQueue);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    public void refreshData() {
        Song[] songs = controller.getQueueSnapshot();
        tableModel.setRowCount(0);

        for (int i = 0; i < songs.length; i++) {
            Song s = songs[i];
            String posisi;
            if (songs.length == 1) {
                posisi = "FRONT & REAR";
            } else if (i == 0) {
                posisi = "FRONT (Berikutnya)";
            } else if (i == songs.length - 1) {
                posisi = "REAR (Terakhir Masuk)";
            } else {
                posisi = "Mengantri";
            }

            tableModel.addRow(new Object[]{
                    i + 1,
                    s.getId(),
                    s.getTitle(),
                    s.getArtist(),
                    s.getFormattedDuration(),
                    posisi
            });
        }
    }
}