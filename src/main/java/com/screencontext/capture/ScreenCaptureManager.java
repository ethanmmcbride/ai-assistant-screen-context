package com.screencontext.capture;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.CompletableFuture;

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
        SwingUtilities.invokeLater(() -> showSelectionOverlay(selectionFuture));
        Rectangle selected = selectionFuture.get();
        if (selected == null || selected.width < 10 || selected.height < 10) {
            throw new IllegalStateException("Selection too small or cancelled.");
        }
        Thread.sleep(150);
        return robot.createScreenCapture(selected);
    }

    private void showSelectionOverlay(CompletableFuture<Rectangle> future) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        JWindow overlay = new JWindow();
        overlay.setBounds(0, 0, screen.width, screen.height);
        overlay.setAlwaysOnTop(true);
        overlay.setBackground(new Color(0, 0, 0, 0));

        SelectionPanel panel = new SelectionPanel(screen.width, screen.height, () -> {
            Rectangle sel = ((SelectionPanel) overlay.getContentPane()).getSelection();
            overlay.dispose();
            future.complete(sel);
        });

        overlay.setContentPane(panel);
        overlay.setVisible(true);
        panel.requestFocusInWindow();
    }

    public BufferedImage captureFullScreen() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        return robot.createScreenCapture(new Rectangle(screenSize));
    }

    static class SelectionPanel extends JPanel {

        private Point start;
        private Point end;
        private final Runnable onComplete;
        private BufferedImage buffer;
        private final int screenW;
        private final int screenH;

        SelectionPanel(int screenW, int screenH, Runnable onComplete) {
            this.screenW = screenW;
            this.screenH = screenH;
            this.onComplete = onComplete;
            setOpaque(false);
            setBackground(new Color(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

            // Pre-allocate off-screen buffer once
            buffer = new BufferedImage(screenW, screenH, BufferedImage.TYPE_INT_ARGB);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    start = e.getPoint();
                    end = e.getPoint();
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    end = e.getPoint();
                    onComplete.run();
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    end = e.getPoint();
                    repaint();
                }
            });

            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        start = null;
                        end = null;
                        onComplete.run();
                    }
                }
            });
            setFocusable(true);
        }

        Rectangle getSelection() {
            if (start == null || end == null) return null;
            int x = Math.min(start.x, end.x);
            int y = Math.min(start.y, end.y);
            int w = Math.abs(end.x - start.x);
            int h = Math.abs(end.y - start.y);
            return new Rectangle(x, y, w, h);
        }

        @Override
        protected void paintComponent(Graphics g) {
            // Render into off-screen buffer
            Graphics2D g2 = buffer.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Clear buffer to fully transparent
            g2.setComposite(AlphaComposite.Clear);
            g2.fillRect(0, 0, screenW, screenH);
            g2.setComposite(AlphaComposite.SrcOver);

            // Subtle dark tint over full screen
            g2.setColor(new Color(0, 0, 0, 35));
            g2.fillRect(0, 0, screenW, screenH);

            if (start != null && end != null) {
                Rectangle sel = getSelection();

                // Punch a clear hole inside the selection
                g2.setComposite(AlphaComposite.Clear);
                g2.fillRect(sel.x, sel.y, sel.width, sel.height);

                // Draw purple border — no labels, no hint text
                g2.setComposite(AlphaComposite.SrcOver);
                g2.setColor(new Color(124, 106, 247));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(sel.x, sel.y, sel.width, sel.height);
            }

            g2.dispose();

            // Blit buffer to screen in one atomic operation — eliminates flicker
            g.drawImage(buffer, 0, 0, null);
        }
    }
}
