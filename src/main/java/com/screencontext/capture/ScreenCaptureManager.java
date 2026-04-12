package com.screencontext.capture;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Java AWT Robot — captures the primary screen as a BufferedImage.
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

    public BufferedImage captureFullScreen() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Rectangle screenRect = new Rectangle(screenSize);
        return robot.createScreenCapture(screenRect);
    }

    public BufferedImage captureRegion(int x, int y, int width, int height) {
        return robot.createScreenCapture(new Rectangle(x, y, width, height));
    }
}
