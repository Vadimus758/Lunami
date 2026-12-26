import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.vadimus.lunami"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.vadimus.lunami"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    sourceSets["main"].res.srcDir(layout.buildDirectory.dir("generated/lunamiRes"))
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.2")

    implementation(platform("androidx.compose:compose-bom:2024.09.02"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.navigation:navigation-compose:2.8.1")
    implementation("androidx.biometric:biometric:1.1.0")

    implementation(platform("com.google.firebase:firebase-bom:32.7.4"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")

    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.google.zxing:core:3.5.3")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}

val generateLunamiAssets = tasks.register("generateLunamiAssets") {
    val resDir = file("src/main/res")
    val drawableNodpi = File(resDir, "drawable-nodpi")
    val outRes = layout.buildDirectory.dir("generated/lunamiRes").get().asFile
    val drawableOut = File(outRes, "drawable")
    val mipmapOut = File(outRes, "mipmap-anydpi-v26")

    outputs.dir(outRes)

    doLast {
        outRes.deleteRecursively()
        drawableOut.mkdirs()
        mipmapOut.mkdirs()

        val colors = listOf(
            "violet", "blue", "cyan", "green",
            "yellow", "orange", "red", "pink", "mono"
        )

        colors.forEach { color ->
            val png = File(drawableNodpi, "ic_icon_$color.png")
            if (png.exists()) {
                val fgXml = """
                    <?xml version="1.0" encoding="utf-8"?>
                    <inset xmlns:android="http://schemas.android.com/apk/res/android"
                        android:drawable="@drawable/ic_icon_$color"
                        android:inset="17.5%" />
                """.trimIndent()
                File(drawableOut, "ic_fg_$color.xml").writeText(fgXml)
            }

            val adaptiveXml = """
                <?xml version="1.0" encoding="utf-8"?>
                <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                    <background android:drawable="@android:color/black" />
                    <foreground android:drawable="@drawable/ic_fg_$color" />
                    <monochrome android:drawable="@drawable/ic_fg_mono" />
                </adaptive-icon>
            """.trimIndent()
            File(mipmapOut, "ic_launcher_$color.xml").writeText(adaptiveXml)
        }

        val rawSend = File(drawableNodpi, "ic_send_lunveil.png")
        if (rawSend.exists()) {
            val img = javax.imageio.ImageIO.read(rawSend)
            var minX = img.width
            var minY = img.height
            var maxX = -1
            var maxY = -1
            val outImg = java.awt.image.BufferedImage(
                img.width,
                img.height,
                java.awt.image.BufferedImage.TYPE_INT_ARGB
            )

            for (y in 0 until img.height) {
                for (x in 0 until img.width) {
                    val rgb = img.getRGB(x, y)
                    val r = (rgb shr 16) and 0xFF
                    val g = (rgb shr 8) and 0xFF
                    val b = rgb and 0xFF
                    val lum = maxOf(r, g, b)
                    if (lum > 25) {
                        if (x < minX) minX = x
                        if (y < minY) minY = y
                        if (x > maxX) maxX = x
                        if (y > maxY) maxY = y
                    }
                    val alpha = if (lum > 10) lum else 0
                    val argb = (alpha shl 24) or 0xFFFFFF
                    outImg.setRGB(x, y, argb)
                }
            }

            val cropped = if (maxX >= minX && maxY >= minY) {
                val pad = 10
                val sx = (minX - pad).coerceAtLeast(0)
                val sy = (minY - pad).coerceAtLeast(0)
                val ex = (maxX + pad).coerceAtMost(img.width - 1)
                val ey = (maxY + pad).coerceAtMost(img.height - 1)
                outImg.getSubimage(sx, sy, ex - sx + 1, ey - sy + 1)
            } else {
                outImg
            }

            javax.imageio.ImageIO.write(cropped, "png", File(drawableOut, "ic_send_mono.png"))
        }
    }
}

tasks.matching {
    it.name == "preBuild" || (it.name.startsWith("merge") && it.name.endsWith("Resources"))
}.configureEach {
    dependsOn(generateLunamiAssets)
}