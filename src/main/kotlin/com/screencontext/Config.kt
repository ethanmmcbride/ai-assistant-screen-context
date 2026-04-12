package com.screencontext

/**
 * Central config — all values are injected via JVM system properties
 * from local.properties through build.gradle.kts.
 * Never hardcode keys here.
 */
object Config {
    val anthropicApiKey: String
        get() = System.getProperty("ANTHROPIC_API_KEY", "")

    val firebaseProjectId: String
        get() = System.getProperty("FIREBASE_PROJECT_ID", "")

    // Tesseract data path — Intel Mac Homebrew default
    // Change to /opt/homebrew/share/tessdata for Apple Silicon
    const val TESSDATA_PATH = "/usr/local/share/tessdata"

    // Max OCR characters sent to Claude (keeps token cost low)
    const val MAX_OCR_CHARS = 2000

    // Model — haiku is cheapest (~$0.00025/call). Swap to claude-sonnet-4-5 for better quality.
    const val CLAUDE_MODEL = "claude-haiku-4-5"
}
