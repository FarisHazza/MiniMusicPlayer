package com.musicplayer.ui;

import com.musicplayer.controller.MusicPlayerController;
import com.musicplayer.controller.PlayerStateListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame implements PlayerStateListener {
    private static final String CARD_PLAYLIST = "PLAYLIST";
    private static final String CARD_QUEUE = "QUEUE";
    private static final String CARD_HISTORY = "HISTORY";
    private static final String CARD_SEARCH = "SEARCH";

    private static final Color SIDEBAR_BG = new Color(22, 33, 56);
    private static final Color NAV_IDLE_BG = new Color(33, 47, 76);
    private static final Color NAV_ACTIVE_BG = new Color(45, 98, 224);

    private final MusicPlayerController controller;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;

    private final PlaylistPanel playlistPanel;
    private final QueuePanel queuePanel;
    private final HistoryPanel historyPanel;
    private final SearchPanel searchPanel;
    private final PlayerBarPanel playerBarPanel;

    private final JButton btnNavPlaylist;
    private final JButton btnNavQueue;
    private final JButton btnNavHistory;
    private final JButton btnNavSearch;
    private final JLabel lblStatusMessage;

    private String activeCard;

    public MainFrame(MusicPlayerController controller) {
        this.controller = controller;
        this.activeCard = CARD_PLAYLIST;

        setTitle("Mini Music Player | UAS Praktikum Struktur Data");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1140, 720);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar Kiri
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 16, 18, 16));

        JLabel lblBrand = new JLabel("MiniPlayer");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblBrandSub = new JLabel("STRUKTUR DATA UAS");
        lblBrandSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblBrandSub.setForeground(new Color(148, 163, 184));
        lblBrandSub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblMenuTitle = new JLabel("WORKSPACE");
        lblMenuTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblMenuTitle.setForeground(new Color(120, 138, 166));
        lblMenuTitle.setAlignmentX(LEFT_ALIGNMENT);

        btnNavPlaylist = createNavButton("Playlist Utama (0)");
        btnNavQueue = createNavButton("Antrian Queue (0)");
        btnNavHistory = createNavButton("Riwayat Stack (0)");
        btnNavSearch = createNavButton("Cari Lagu Online");

        btnNavPlaylist.addActionListener(e -> switchCard(CARD_PLAYLIST));
        btnNavQueue.addActionListener(e -> switchCard(CARD_QUEUE));
        btnNavHistory.addActionListener(e -> switchCard(CARD_HISTORY));
        btnNavSearch.addActionListener(e -> switchCard(CARD_SEARCH));

        JLabel lblFooterInfo = new JLabel("<html>DLL • Queue LL • Stack LL<br/>Hash Table • Quick Sort</html>");
        lblFooterInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblFooterInfo.setForeground(new Color(148, 163, 184));
        lblFooterInfo.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createVerticalStrut(2));
        sidebar.add(lblBrandSub);
        sidebar.add(Box.createVerticalStrut(26));
        sidebar.add(lblMenuTitle);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnNavPlaylist);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnNavQueue);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnNavHistory);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnNavSearch);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(lblFooterInfo);

        // Area Kerja Tengah + Bar Status Atas
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(Color.WHITE);

        JPanel topStatusBar = new JPanel(new BorderLayout());
        topStatusBar.setBackground(new Color(248, 250, 252));
        topStatusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 226, 235)),
                BorderFactory.createEmptyBorder(8, 24, 8, 24)
        ));

        lblStatusMessage = new JLabel("Siap digunakan. Cari lagu online atau tambahkan file MP3 lokal.");
        lblStatusMessage.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatusMessage.setForeground(new Color(71, 85, 105));
        topStatusBar.add(lblStatusMessage, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        playlistPanel = new PlaylistPanel(controller);
        queuePanel = new QueuePanel(controller);
        historyPanel = new HistoryPanel(controller);
        searchPanel = new SearchPanel(controller);

        contentPanel.add(playlistPanel, CARD_PLAYLIST);
        contentPanel.add(queuePanel, CARD_QUEUE);
        contentPanel.add(historyPanel, CARD_HISTORY);
        contentPanel.add(searchPanel, CARD_SEARCH);

        mainArea.add(topStatusBar, BorderLayout.NORTH);
        mainArea.add(contentPanel, BorderLayout.CENTER);

        // Panel Pemutar Bawah
        playerBarPanel = new PlayerBarPanel(controller);

        add(sidebar, BorderLayout.WEST);
        add(mainArea, BorderLayout.CENTER);
        add(playerBarPanel, BorderLayout.SOUTH);

        controller.setListener(this);

        // Pastikan audio berhenti saat aplikasi ditutup
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.shutdown();
            }
        });

        updateNavHighlight();
        refreshAllViews();
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(200, 40));
        btn.setFocusPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setBackground(NAV_IDLE_BG);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        return btn;
    }

    private void switchCard(String cardName) {
        activeCard = cardName;
        cardLayout.show(contentPanel, cardName);
        updateNavHighlight();
    }

    private void updateNavHighlight() {
        btnNavPlaylist.setBackground(CARD_PLAYLIST.equals(activeCard) ? NAV_ACTIVE_BG : NAV_IDLE_BG);
        btnNavQueue.setBackground(CARD_QUEUE.equals(activeCard) ? NAV_ACTIVE_BG : NAV_IDLE_BG);
        btnNavHistory.setBackground(CARD_HISTORY.equals(activeCard) ? NAV_ACTIVE_BG : NAV_IDLE_BG);
        btnNavSearch.setBackground(CARD_SEARCH.equals(activeCard) ? NAV_ACTIVE_BG : NAV_IDLE_BG);
    }

    private void refreshAllViews() {
        btnNavPlaylist.setText("Playlist Utama (" + controller.getPlaylistSize() + ")");
        btnNavQueue.setText("Antrian Queue (" + controller.getQueueSize() + ")");
        btnNavHistory.setText("Riwayat Stack (" + controller.getHistorySize() + ")");

        playlistPanel.refreshData();
        queuePanel.refreshData();
        historyPanel.refreshData();
        playerBarPanel.refreshData();
    }

    @Override
    public void onStateChanged(String statusMessage) {
        SwingUtilities.invokeLater(() -> {
            if (statusMessage != null && !statusMessage.isBlank()) {
                lblStatusMessage.setText(statusMessage);
            }
            refreshAllViews();
        });
    }

    @Override
    public void onPlaybackError(String errorMessage) {
        SwingUtilities.invokeLater(() -> {
            lblStatusMessage.setText(errorMessage);
            JOptionPane.showMessageDialog(
                    this,
                    errorMessage,
                    "Error Pemutaran Audio",
                    JOptionPane.ERROR_MESSAGE
            );
            refreshAllViews();
        });
    }
}