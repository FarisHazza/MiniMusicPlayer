package com.musicplayer.ui;

import com.musicplayer.controller.MusicPlayerController;
import com.musicplayer.datastructure.PlaylistSorter;
import com.musicplayer.model.Song;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

public class PlaylistPanel extends JPanel {
    private final MusicPlayerController controller;
    private final DefaultTableModel tableModel;
    private final JTable playlistTable;
    private final JTextField txtHashSearch;
    private final JTextField txtPartialFilter;
    private final JComboBox<String> cmbSortBy;
    private final JComboBox<String> cmbSortOrder;

    public PlaylistPanel(MusicPlayerController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(12, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        // Header + Baris Kontrol Pencarian & Sorting
        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        headerPanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Playlist Utama (Doubly Linked List)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(new Color(22, 33, 56));
        JLabel lblSub = new JLabel("Navigasi maju-mundur (next/prev), sisip tengah (insertAfter), Hash Table O(1), dan Quick Sort.");
        lblSub.setForeground(new Color(100, 112, 130));
        headerPanel.add(lblTitle);
        headerPanel.add(lblSub);

        JPanel toolsPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        toolsPanel.setOpaque(false);

        // Baris 1: Hash Table O(1) Search + Filter Parsial
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setOpaque(false);

        txtHashSearch = new JTextField(16);
        txtHashSearch.setToolTipText("Masukkan ID atau Judul lagu persis");
        JButton btnHashFind = new JButton("Cari Cepat Hash O(1)");
        btnHashFind.setBackground(new Color(45, 98, 224));
        btnHashFind.setForeground(Color.WHITE);

        txtPartialFilter = new JTextField(16);
        txtPartialFilter.setToolTipText("Ketik potongan judul/artis untuk menyaring tabel");

        searchRow.add(new JLabel("Hash Search (ID/Judul Persis):"));
        searchRow.add(txtHashSearch);
        searchRow.add(btnHashFind);
        searchRow.add(new JLabel("   Filter Tabel:"));
        searchRow.add(txtPartialFilter);

        // Baris 2: Quick Sort
        JPanel sortRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sortRow.setOpaque(false);

        cmbSortBy = new JComboBox<>(new String[]{"Judul (Title)", "Artis (Artist)", "Durasi (Duration)"});
        cmbSortOrder = new JComboBox<>(new String[]{"Ascending (A-Z / Kecil-Besar)", "Descending (Z-A / Besar-Kecil)"});
        JButton btnSort = new JButton("Urutkan (Quick Sort)");

        sortRow.add(new JLabel("Urutkan Berdasarkan:"));
        sortRow.add(cmbSortBy);
        sortRow.add(cmbSortOrder);
        sortRow.add(btnSort);

        toolsPanel.add(searchRow);
        toolsPanel.add(sortRow);

        topSection.add(headerPanel, BorderLayout.NORTH);
        topSection.add(toolsPanel, BorderLayout.SOUTH);

        // Tabel Playlist
        String[] columns = {"No", "ID", "Judul", "Artis", "Durasi", "Sumber", "Status Node"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        playlistTable = new JTable(tableModel);
        playlistTable.setRowHeight(28);
        playlistTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        playlistTable.getTableHeader().setReorderingAllowed(false);

        playlistTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    playSelectedSong();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(playlistTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 235)));

        // Baris Tombol Aksi DLL & Queue
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actionPanel.setOpaque(false);

        JButton btnPlaySelected = new JButton("Putar Dipilih");
        JButton btnAddToQueue = new JButton("+ Masuk Queue (FIFO)");
        JButton btnAddLocal = new JButton("+ Tambah MP3 Lokal");
        JButton btnInsertAfterLocal = new JButton("Sisipkan MP3 Setelah Dipilih (insertAfter)");
        JButton btnDelete = new JButton("Hapus Lagu (deleteKey)");

        btnPlaySelected.setBackground(new Color(45, 98, 224));
        btnPlaySelected.setForeground(Color.WHITE);

        actionPanel.add(btnPlaySelected);
        actionPanel.add(btnAddToQueue);
        actionPanel.add(btnAddLocal);
        actionPanel.add(btnInsertAfterLocal);
        actionPanel.add(btnDelete);

        // Event Listeners
        btnHashFind.addActionListener(e -> performHashSearch());
        txtHashSearch.addActionListener(e -> performHashSearch());

        txtPartialFilter.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshData();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshData();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshData();
            }
        });

        btnSort.addActionListener(e -> performQuickSort());
        btnPlaySelected.addActionListener(e -> playSelectedSong());
        btnAddToQueue.addActionListener(e -> enqueueSelectedSong());
        btnAddLocal.addActionListener(e -> pickAndAddLocalMp3(false));
        btnInsertAfterLocal.addActionListener(e -> pickAndAddLocalMp3(true));
        btnDelete.addActionListener(e -> deleteSelectedSong());

        add(topSection, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    public void refreshData() {
        String filterKeyword = txtPartialFilter.getText();
        Song[] songs = controller.filterPlaylistPartial(filterKeyword);
        Song currentNodeSong = controller.getPlaylistCurrentSong();

        tableModel.setRowCount(0);
        for (int i = 0; i < songs.length; i++) {
            Song s = songs[i];
            String status = (currentNodeSong != null && currentNodeSong.getId().equals(s.getId()))
                    ? ">> AKTIF (current)"
                    : "-";
            String sumber = s.isLocal() ? "Lokal MP3" : "Deezer API";

            tableModel.addRow(new Object[]{
                    i + 1,
                    s.getId(),
                    s.getTitle(),
                    s.getArtist(),
                    s.getFormattedDuration(),
                    sumber,
                    status
            });
        }
    }

    private String getSelectedSongId() {
        int row = playlistTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return (String) tableModel.getValueAt(row, 1);
    }

    private void playSelectedSong() {
        String id = getSelectedSongId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu lagu di tabel playlist terlebih dahulu.");
            return;
        }
        controller.playPlaylistSongById(id);
    }

    private void enqueueSelectedSong() {
        String id = getSelectedSongId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Pilih lagu yang ingin dimasukkan ke antrian Queue.");
            return;
        }
        Song song = controller.findSongExactByHash(id);
        if (song != null) {
            controller.enqueueSong(song);
        }
    }

    private void deleteSelectedSong() {
        String id = getSelectedSongId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Pilih lagu yang ingin dihapus dari playlist.");
            return;
        }
        controller.removeSongFromPlaylist(id);
    }

    private void performHashSearch() {
        String query = txtHashSearch.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan ID atau Judul persis untuk pencarian Hash Table.");
            return;
        }

        Song found = controller.findSongExactByHash(query);
        if (found == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lagu \"" + query + "\" tidak ditemukan di Hash Table.\nPastikan ID atau Judul diketik persis.",
                    "Hasil Hash Table O(1)",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Ditemukan via Hash Table (O(1)):\n"
                        + "ID: " + found.getId() + "\n"
                        + "Judul: " + found.getTitle() + "\n"
                        + "Artis: " + found.getArtist() + "\n\n"
                        + "Putar lagu ini sekarang?",
                "Lagu Ditemukan",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            controller.playPlaylistSongById(found.getId());
        }
    }

    private void performQuickSort() {
        PlaylistSorter.SortBy criteria;
        int selectedCriteria = cmbSortBy.getSelectedIndex();
        if (selectedCriteria == 1) {
            criteria = PlaylistSorter.SortBy.ARTIST;
        } else if (selectedCriteria == 2) {
            criteria = PlaylistSorter.SortBy.DURATION;
        } else {
            criteria = PlaylistSorter.SortBy.TITLE;
        }
        boolean ascending = cmbSortOrder.getSelectedIndex() == 0;
        controller.sortPlaylist(criteria, ascending);
    }

    private void pickAndAddLocalMp3(boolean insertAfterSelected) {
        String targetId = null;
        if (insertAfterSelected) {
            targetId = getSelectedSongId();
            if (targetId == null) {
                JOptionPane.showMessageDialog(this, "Pilih dulu lagu acuan di tabel untuk operasi insertAfter.");
                return;
            }
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih File Audio MP3");
        chooser.setFileFilter(new FileNameExtensionFilter("MP3 Audio (*.mp3)", "mp3"));

        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        String artist = JOptionPane.showInputDialog(this, "Masukkan nama artis (opsional):", "Local File");
        Song localSong = controller.createLocalSong(file, artist);

        if (insertAfterSelected) {
            controller.insertSongAfter(targetId, localSong);
        } else {
            controller.addSongToPlaylistLast(localSong);
        }
    }
}