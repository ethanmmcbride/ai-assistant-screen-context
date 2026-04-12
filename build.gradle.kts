import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.util.Properties

// ── Load local.properties ──────────────────────────────────────────────────
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) load(f.inputStream())
}

plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.compose") version "2.0.21"
    id("org.jetbrains.compose") version "1.7.3"
}

group = "com.screencontext"
version = "1.0.0"

repositories {
    mavenCentral()
    google()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

dependencies {
    // Compose Multiplatform Desktop
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)

    // Kotlin coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.8.0")

    // HTTP client for Claude API
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // JSON parsing
    implementation("org.json:json:20240303")

    // Tess4J (Tesseract OCR wrapper — Java)
    implementation("net.sourceforge.tess4j:tess4j:5.11.0")

    // Firebase Admin SDK for Firestore sync
    implementation("com.google.firebase:firebase-admin:9.2.0")
}

compose.desktop {
    application {
        mainClass = "com.screencontext.MainKt"

        // ── Inject keys from local.properties as JVM system properties ──
        jvmArgs += listOf(
            "-DANTHROPIC_API_KEY=${localProps["ANTHROPIC_API_KEY"] ?: ""}",
            "-DFIREBASE_PROJECT_ID=${localProps["FIREBASE_PROJECT_ID"] ?: ""}"
        )

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "ScreenContextAI"
            packageVersion = "1.0.0"
            macOS {
                bundleID = "com.screencontext.app"
            }
        }
    }
}

sourceSets {
    main {
        java { srcDirs("src/main/java") }
        kotlin { srcDirs("src/main/kotlin") }
        resources { srcDirs("src/main/resources") }
    }
}

tasks.withType<ProcessResources>().configureEach {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

tasks.withType<JavaCompile>().configureEach {
    sourceCompatibility = "21"
    targetCompatibility = "21"
}