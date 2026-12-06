plugins {
    alias(libs.plugins.app.android.library)
    alias(libs.plugins.app.android.library.compose)
}

android {
    namespace = "com.kokouliss.vaultanything.core.ui"
}

androidComponents {
    onVariants { variant ->
        // The design tokens the OpenDesigner engine exports (DsSpace, DsMotion). Regenerate with engine.py build, never edit.
        variant.sources.kotlin?.addStaticSourceDirectory(rootProject.file("opendesigner/build/compose").path)
    }
}

dependencies {
    api(project(":core:domain"))
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.ui)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.core)
}
