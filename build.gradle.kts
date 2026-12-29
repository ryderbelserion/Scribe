plugins {
    `publish-plugin`
}

rootProject.group = "com.ryderbelserion.scribe"
rootProject.description = "A lightweight logger utility wrapping around Java's logger util."
rootProject.version = "2.0.0"

dependencies {
    api(libs.jspecify)
}