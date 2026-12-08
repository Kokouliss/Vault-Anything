plugins {
    alias(libs.plugins.app.android.feature)
    alias(libs.plugins.app.android.screenshots)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.kokouliss.vaultanything.feature.documents"
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core)
    implementation(libs.androidx.print)
    implementation(libs.google.play.services.document.scanner)
    implementation(libs.kotlinx.serialization)
    // Only the password on a PDF is used; Bouncy Castle is for certificates and signatures, and a few MB.
    implementation(libs.pdfbox.android) { exclude(group = "org.bouncycastle") }

    testImplementation(libs.bundles.unit.test)
}
