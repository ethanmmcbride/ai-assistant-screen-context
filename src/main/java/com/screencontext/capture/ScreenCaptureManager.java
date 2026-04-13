package com.screencontext.capture;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.CompletableFuture;

/**
 * Minimal screen capture — no overlay, no rendering, no flicker.
 * Shows a crosshair cursor, user drags to select, captures on release.
 */
public class ScreenCaptureManager {

    private final Robot robot;

    public ScreenCaptureManager() {
        try {
            this.robot = new Robot();
        } catch (AWTException e) {
            throw new RuntimeException("Failed to initialise AWT Robot: " + e.getMessage(), e);
        }
    }

    public BufferedImage captureWithSelection() throws Exception {
        CompletableFuture<Rectangle> selectionFuture = new CompletableFuture<>();
        SwingUtilities.invokeLater(() -> showCrosshairSelector(selectionFuture));
        Rectangle selected = selectionFuture.get();
        if (selected == null || selected.width < 5 || selected.height < 5) {
            throw new IllegalStateException("Selection too small or cancelled.");
        }
        // Brief delay to ensure the invisible window is gone before capture
        Thread.sleep(100);
        return robot.createScreenCapture(selected);
    }

    private void showCrosshairSelector(CompletableFuture<Rectangle> future) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        // Fully transparent window — invisible but captures mouse events
        JWindow window = new JWindow();
        window.setBounds(0, 0, screen.width, screen.height);
        window.setAlwaysOnTop(true);
        window.setBackground(new Color(0, 0, 0, 0));

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        window.setContentPane(panel);

        final Point[] startPoint = {null};

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                startPoint[0] = e.getPoint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                window.dispose();
                if (startPoint[0] == null) {
                    future.complete(null);
                    return;
                }
                Point end = e.getPoint();
                int x = Math.min(startPoint[0].x, end.x);
                int y = Math.min(startPoint[0].y, end.y);
                int w = Math.abs(end.x - startPoint[0].x);
                int h = Math.abs(end.y - startPoint[0].y);
                future.complete(new Rectangle(x, y, w, h));
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    window.dispose();
                    future.complete(null);
                }
            }
        });
        panel.setFocusable(true);

        window.setVisible(true);
        panel.requestFocusInWindow();
    }

    public BufferedImage captureFullScreen() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        return robot.createScreenCapture(new Rectangle(screenSize));
    }
}
