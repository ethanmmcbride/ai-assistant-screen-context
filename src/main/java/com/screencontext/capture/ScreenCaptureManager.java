package com.screencontext.capture;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.CompletableFuture;

/**
 * Captures a user-selected region of the screen via a transparent overlay.
 * The user clicks and drags to define the capture area.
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

    /**
     * Shows a fullscreen transparent overlay and lets the user drag to select a region.
     * Returns a CompletableFuture that completes with the captured BufferedImage.
     * Must be called from a coroutine / background thread — blocks until user finishes selection.
     */
    public BufferedImage captureWithSelection() throws Exception {
        CompletableFuture<Rectangle> selectionFuture = new CompletableFuture<>();

        SwingUtilities.invokeLater(() -> showSelectionOverlay(selectionFuture));

        // Block until user finishes dragging
        Rectangle selected = selectionFuture.get();

        if (selected == null || selected.width < 10 || selected.height < 10) {
            throw new IllegalStateException("Selection too small or cancelled.");
        }

        // Small delay to let the overlay disappear before capturing
        Thread.sleep(150);

        return robot.createScreenCapture(selected);
    }

    private void showSelectionOverlay(CompletableFuture<Rectangle> future) {
        // Get full screen dimensions
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        JWindow overlay = new JWindow();
        overlay.setBounds(0, 0, screen.width, screen.height);
        overlay.setAlwaysOnTop(true);

        SelectionPanel panel = new SelectionPanel(() -> {
            Rectangle sel = ((SelectionPanel) overlay.getContentPane()).getSelection();
            overlay.dispose();
            future.complete(sel);
        });

        overlay.setContentPane(panel);
        overlay.setVisible(true);
        panel.requestFocusInWindow();
    }

    /** Full capture fallback (not used in main flow but kept for utility) */
    public BufferedImage captureFullScreen() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        return robot.createScreenCapture(new Rectangle(screenSize));
    }

    // ── Inner panel that draws the overlay and handles drag selection ────────

    static class SelectionPanel extends JPanel {

        private Point start;
        private Point end;
        private final Runnable onComplete;

        SelectionPanel(Runnable onComplete) {
            this.onComplete = onComplete;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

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
                    repaint();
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

            // Allow Escape to cancel
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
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
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();

            // Subtle dark tint over entire screen
            g2.setColor(new Color(0, 0, 0, 100));
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (start != null && end != null) {
                Rectangle sel = getSelection();

                // Clear (bright) window over selected region
                g2.setComposite(AlphaComposite.Clear);
                g2.fillRect(sel.x, sel.y, sel.width, sel.height);

                // Draw selection border
                g2.setComposite(AlphaComposite.SrcOver);
                g2.setColor(new Color(124, 106, 247)); // purple accent
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(sel.x, sel.y, sel.width, sel.height);

                // Dimension label
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
                g2.drawString(sel.width + " × " + sel.height,
                    sel.x + 4, sel.y - 6 > 14 ? sel.y - 6 : sel.y + 16);
            }

            // Instruction hint
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setColor(new Color(255, 255, 255, 180));
            g2.setFont(new Font("Monospaced", Font.PLAIN, 13));
            String hint = "Click and drag to select • Esc to cancel";
            FontMetrics fm = g2.getFontMetrics();
            int hintX = (getWidth() - fm.stringWidth(hint)) / 2;
            g2.drawString(hint, hintX, 30);

            g2.dispose();
        }
    }
}
