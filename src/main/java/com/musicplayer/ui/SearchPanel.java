package com.musicplayer.ui;

import com.musicplayer.controller.MusicPlayerController;
import com.musicplayer.model.Song;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

public class SearchPanel extends JPanel {
    private final MusicPlayerController controller;
    private final JTextField txtQuery;
    private final JButton btnSearch;
    private final JLabel lblSearchStatus;
    private final DefaultTableModel tableModel;
    private final JTable resultTable;

    private Song[] lastResults;

    public SearchPanel(MusicPlayerController controller) {
        this.controller = controller;
        this.lastResults = new Song[0];

        setLayout(new BorderLayout(12, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        JPanel topSection = new JPanel(new BorderLayout(0, 10));
        topSection.setOpaque(false);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Cari Lagu Online (Deezer API)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(new Color(22, 33, 56));
        JLabel lblSub = new JLabel("Hasil pencarian menyediakan stream audio MP3 (preview 30 detik) untuk dimasukkan ke Playlist atau Queue.");
        lblSub.setForeground(new Color(100, 112, 130));
        headerPanel.add(lblTitle);
        headerPanel.add(lblSub);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);

        txtQuery = new JTextField(26);
        btnSearch = new JButton("Cari Lagu");
        btnSearch.setBackground(new Color(45, 98, 224));
        btnSearch.setForeground(Color.WHITE);

        lblSearchStatus = new JLabel("Masukkan judul lagu atau nama artis.");
        lblSearchStatus.setForeground(new Color(90, 102, 120));

        searchBar.add(txtQuery);
        searchBar.add(btnSearch);
        searchBar.add(lblSearchStatus);

        topSection.add(headerPanel, BorderLayout.NORTH);
        topSection.add(searchBar, BorderLayout.SOUTH);

        String[] columns = {"No", "ID", "Judul", "Artis", "Durasi Asli"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultTable = new JTable(tableModel);
        resultTable.setRowHeight(28);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 235)));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionPanel.setOpaque(false);

        JButton btnAddLast = new JButton("+ Tambah Akhir Playlist (insertLast)");
        JButton btnAddFirst = new JButton("+ Tambah Awal Playlist (insertFirst)");
        JButton btnInsertAfterCurrent = new JButton("+ Sisipkan Setelah Lagu Aktif (insertAfter)");
        JButton btnAddQueue = new JButton("+ Masuk Queue (FIFO)");

        btnAddLast.setBackground(new Color(45, 98, 224));
        btnAddLast.setForeground(Color.WHITE);

        actionPanel.add(btnAddLast);
        actionPanel.add(btnAddFirst);
        actionPanel.add(btnInsertAfterCurrent);
        actionPanel.add(btnAddQueue);

        // Event Listeners
        btnSearch.addActionListener(e -> executeSearch());
        txtQuery.addActionListener(e -> executeSearch());

        btnAddLast.addActionListener(e -> {
            Song selected = getSelectedResult();
            if (selected != null) {
                controller.addSongToPlaylistLast(selected);
            }
        });

        btnAddFirst.addActionListener(e -> {
            Song selected = getSelectedResult();
            if (selected != null) {
                controller.addSongToPlaylistFirst(selected);
            }
        });

        btnInsertAfterCurrent.addActionListener(e -> {
            Song selected = getSelectedResult();
            if (selected == null) {
                return;
            }
            Song current = controller.getPlaylistCurrentSong();
            if (current == null) {
                JOptionPane.showMessageDialog(this, "Playlist masih kosong. Tambahkan minimal 1 lagu dulu sebelum memakai insertAfter.");
                return;
            }
            controller.insertSongAfter(current.getId(), selected);
        });

        btnAddQueue.addActionListener(e -> {
            Song selected = getSelectedResult();
            if (selected != null) {
                controller.enqueueSong(selected);
            }
        });

        add(topSection, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private Song getSelectedResult() {
        int row = resultTable.getSelectedRow();
        if (row < 0 || row >= lastResults.length) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu lagu dari tabel hasil pencarian terlebih dahulu.");
            return null;
        }
        return lastResults[row];
    }

    private void executeSearch() {
        String keyword = txtQuery.getText().trim();
        if (keyword.isEmpty()) {
            lblSearchStatus.setText("Kata kunci pencarian tidak boleh kosong.");
            return;
        }

        btnSearch.setEnabled(false);
        lblSearchStatus.setText("Mencari \"" + keyword + "\" di Deezer API...");
        tableModel.setRowCount(0);
        lastResults = new Song[0];

        SwingWorker<Song[], Void> worker = new SwingWorker<>() {
            @Override
            protected Song[] doInBackground() throws Exception {
                return controller.searchOnline(keyword);
            }

            @Override
            protected void done() {
                btnSearch.setEnabled(true);
                try {
                    Song[] results = get();
                    lastResults = results;
                    tableModel.setRowCount(0);

                    for (int i = 0; i < results.length; i++) {
                        Song s = results[i];
                        tableModel.addRow(new Object[]{
                                i + 1,
                                s.getId(),
                                s.getTitle(),
                                s.getArtist(),
                                s.getFormattedDuration()
                        });
                    }

                    lblSearchStatus.setText("Ditemukan " + results.length + " lagu dengan audio preview.");
                } catch (Exception ex) {
                    lblSearchStatus.setText("Gagal terhubung ke API.");
                    JOptionPane.showMessageDialog(
                            SearchPanel.this,
                            "Gagal mencari lagu online:\n" + ex.getMessage()
                                    + "\n\nAnda tetap bisa menambahkan file .mp3 lokal di menu Playlist.",
                            "Koneksi API Gagal",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }
}