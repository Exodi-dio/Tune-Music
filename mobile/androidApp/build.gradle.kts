import org.gradle.process.ExecOperations
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties
import javax.inject.Inject

abstract class SubsetMaterialSymbolsFontTask @Inject constructor(
    private val execOperations: ExecOperations,
) : DefaultTask() {

    @get:InputFile
    abstract val symbolsKt: RegularFileProperty

    @get:InputFile
    abstract val sourceFont: RegularFileProperty

    @get:InputFile
    abstract val subsetScript: RegularFileProperty

    @get:OutputFile
    abstract val outputFont: RegularFileProperty

    @get:Input
    @get:Optional
    abstract val python3Executable: Property<String>

    @TaskAction
    fun run() {
        val out = outputFont.get().asFile
        out.parentFile.mkdirs()
        execOperations.exec {
            commandLine(
                python3(),
                subsetScript.get().asFile.absolutePath,
                symbolsKt.get().asFile.absolutePath,
                sourceFont.get().asFile.absolutePath,
                out.absolutePath,
            )
        }
    }

    private fun python3(): String =
        python3Executable.orNull?.takeIf { it.isNotBlank() } ?: "python3"
}

val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use { load(it) }
}
val releaseKeystoreFile = providers.environmentVariable("MOBILE_KEYSTORE_FILE").orNull
val releaseKeystorePassword = providers.environmentVariable("MOBILE_KEYSTORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("MOBILE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("MOBILE_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(
    releaseKeystoreFile,
    releaseKeystorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { !it.isNullOrBlank() }

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinSerialization)
}

val subsetMaterialSymbolsFont =
    tasks.register<SubsetMaterialSymbolsFontTask>("subsetMaterialSymbolsFont") {
        symbolsKt = file("src/main/kotlin/me/misa198/airmedy/ui/components/MaterialSymbols.kt")
        sourceFont = rootProject.file("tools/fonts/material_symbols_rounded.ttf")
        subsetScript = rootProject.file("tools/font-subset/subset_font.py")
        outputFont = file("src/main/res/font/material_symbols_rounded.ttf")

        // Honour an explicit path set in local.properties:  python3=/path/to/python3
        localProperties.getProperty("python3")?.let { python3Executable = it }
    }

val lyricsPluginAssets = tasks.register<Sync>("lyricsPluginAssets") {
    from(rootProject.file("../Airmedy/Resources/LyricsPlugins.bundle"))
    include("*/plugin.json", "*/main.lua")
    into(layout.buildDirectory.dir("generated/lyricsPluginAssets/lyrics-plugins"))
}

tasks.named("preBuild") { dependsOn(subsetMaterialSymbolsFont, lyricsPluginAssets) }

tasks.withType<Test>().configureEach {
    testLogging {
        showStandardStreams = true
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    systemProperty("airmedy.lyrics.bundle", rootProject.file("../Airmedy/Resources/LyricsPlugins.bundle").absolutePath)
    providers.gradleProperty("lyricsHostLibrary").orNull?.let {
        systemProperty("airmedy.lyrics.hostLibrary", rootProject.file(it).absolutePath)
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

dependencies {
    implementation(project(":sharedLogic"))

    implementation(libs.androidx.window)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.lifecycle.viewmodelKtx)

    implementation(libs.compose.material3)
    implementation(libs.compose.materialIconsExtended)
    implementation(libs.compose.lucideIcons)
    implementation(libs.androidx.appcompat)
    implementation(libs.compose.uiToolingPreview)
    // BitChord artwork palettes and Android SF Symbols vectors. Coil/Palette use
    // BitChord's pinned versions; only the pixel-reading artifacts are needed.
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.palette)
    // The SF Symbols artifact requests Compose 1.12.1. Its plain ImageVectors
    // need only Music's existing Compose, so do not upgrade that stack transitively.
    implementation(libs.jetpack.sfSymbols) {
        isTransitive = false
    }
    implementation(libs.haze.core)
    implementation(libs.haze.blur)
    implementation(libs.haze.blur.materials)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.camera.mlkit)
    implementation(libs.mlkit.barcode)
    implementation(libs.hivemq.mqtt)
    implementation(libs.eddsa)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.reorderable)
    implementation(libs.vico.compose)
    implementation(libs.richtext.ui.material3)
    implementation(libs.richtext.commonmark)
    implementation(libs.androidsvg)
    implementation(libs.jsoup)
    // BitChord canvas/video only. Music audio remains native FFmpeg/AAudio.
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.common)
    implementation(libs.media3.datasource.okhttp)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.protobuf.javalite)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.room.testing)
    androidTestImplementation(libs.androidx.testExt.junit)
    androidTestImplementation(libs.compose.uiTestJunit4)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.compose.uiTooling)
    debugImplementation(libs.compose.uiTestManifest)
}

android {
    sourceSets.getByName("main").assets.directories.add(layout.buildDirectory.dir("generated/lyricsPluginAssets").get().asFile.path)
    namespace = "me.misa198.airmedy"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    ndkVersion = "30.0.16248370"


    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 35
        versionName = "2.0.21"

        val lastFmApiKey = localProperties.getProperty("LASTFM_API_KEY")
            ?: providers.environmentVariable("LASTFM_API_KEY").getOrElse("")
        val lastFmApiSecret = localProperties.getProperty("LASTFM_API_SECRET")
            ?: providers.environmentVariable("LASTFM_API_SECRET").getOrElse("")
        buildConfigField("String", "LASTFM_API_KEY", "\"${lastFmApiKey.replace("\"", "\\\"")}\"")
        buildConfigField(
            "String",
            "LASTFM_API_SECRET",
            "\"${lastFmApiSecret.replace("\"", "\\\"")}\""
        )

        externalNativeBuild {
            cmake {
                cppFlags += listOf("-std=c++20", "-fexceptions", "-frtti")
            }
        }
        ndk {
            abiFilters += setOf("arm64-v8a")
        }
    }
    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationId = "me.misa198.airmedy.app.dev"
        }
        create("prod") {
            dimension = "environment"
            applicationId = "me.misa198.airmedy.app"
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/INDEX.LIST"
            excludes += "/META-INF/io.netty.versions.properties"
        }
    }
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystoreFile!!)
                storePassword = releaseKeystorePassword!!
                keyAlias = releaseKeyAlias!!
                keyPassword = releaseKeyPassword!!
                storeType = "PKCS12"
                enableV1Signing = true
                enableV2Signing = true
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}
