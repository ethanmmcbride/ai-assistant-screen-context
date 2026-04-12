package com.screencontext.ocr;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import java.awt.image.BufferedImage;

/**
 * Tess4J OCR engine.
 *
 * REQUIRES: brew install tesseract (Intel Mac)
 * Tessdata path for Intel Mac: /usr/local/share/tessdata
 * Tessdata path for Apple Silicon: /opt/homebrew/share/tessdata
 */
public class OcrEngine {

    private final Tesseract tesseract;

    public OcrEngine() {
        tesseract = new Tesseract();
        tesseract.setDatapath("/usr/local/share/tessdata"); // Intel Mac — change if Apple Silicon
        tesseract.setLanguage("eng");
        tesseract.setPageSegMode(3);  // Auto page segmentation
        tesseract.setOcrEngineMode(1); // LSTM neural net
    }

    public String extractText(BufferedImage image) throws TesseractException {
        String raw = tesseract.doOCR(image);
        return raw == null ? "" : raw.trim();
    }

    /** Strips non-printable characters and collapses whitespace. Called before sending to Claude. */
    public static String clean(String raw) {
        return raw
            .replaceAll("[^\\x20-\\x7E\\n]", "")
            .replaceAll("[ \\t]{2,}", " ")
            .replaceAll("\\n{3,}", "\n\n")
            .trim();
    }
}
