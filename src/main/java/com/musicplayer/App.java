package com.musicplayer;

import com.formdev.flatlaf.FlatLightLaf;
import com.musicplayer.controller.MusicPlayerController;
import com.musicplayer.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        try {
            FlatLightLaf.setup();
        } catch (Exception ex) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        SwingUtilities.invokeLater(() -> {
            MusicPlayerController controller = new MusicPlayerController();
            MainFrame frame = new MainFrame(controller);
            controller.loadBundledFallbackSamples();
            frame.setVisible(true);
        });
    }
}