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

public class HistoryPanel extends JPanel {
    private final MusicPlayerController controller;
    private final DefaultTableModel tableModel;

    public HistoryPanel(MusicPlayerController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(12, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Riwayat Pemutaran (Stack - LIFO)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(new Color(22, 33, 56));
        JLabel lblSub = new JLabel("Lagu yang terakhir diputar berada di posisi TOP dan dapat dipanggil kembali via operasi pop().");
        lblSub.setForeground(new Color(100, 112, 130));
        headerPanel.add(lblTitle);
        headerPanel.add(lblSub);

        String[] columns = {"Urutan", "ID", "Judul", "Artis", "Durasi", "Posisi Stack"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable historyTable = new JTable(tableModel);
        historyTable.setRowHeight(28);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 235)));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionPanel.setOpaque(false);

        JButton btnPopPlay = new JButton("Putar Ulang Terakhir (Stack Pop)");
        JButton btnClearHistory = new JButton("Kosongkan Riwayat");

        btnPopPlay.setBackground(new Color(45, 98, 224));
        btnPopPlay.setForeground(Color.WHITE);

        btnPopPlay.addActionListener(e -> controller.playFromHistoryPop());
        btnClearHistory.addActionListener(e -> controller.clearHistory());

        actionPanel.add(btnPopPlay);
        actionPanel.add(btnClearHistory);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    public void refreshData() {
        Song[] songs = controller.getHistorySnapshot();
        tableModel.setRowCount(0);

        for (int i = 0; i < songs.length; i++) {
            Song s = songs[i];
            String posisi;
            if (songs.length == 1) {
                posisi = "TOP & BOTTOM";
            } else if (i == 0) {
                posisi = "TOP (Terbaru)";
            } else if (i == songs.length - 1) {
                posisi = "BOTTOM (Terlama)";
            } else {
                posisi = "Tumpukan";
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