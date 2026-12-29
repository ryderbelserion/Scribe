import com.vanniktech.maven.publish.Checksum

plugins {
    id("com.vanniktech.maven.publish")
    id("java-plugin")
}

mavenPublishing {
    checksums(Checksum.MD5, Checksum.SHA1, Checksum.SHA256, Checksum.SHA512)
    excludeSignatureChecksums(false)

    publishToMavenCentral(automaticRelease = true)
    signAllPublications()

    coordinates("com.ryderbelserion.scribe", "scribe", "1.0.0")

    pom {
        name.set("Scribe")

        description.set("A lightweight logger utility wrapping around Java's logger util.")

        inceptionYear.set("2026")

        url.set("https://github.com/ryderbelserion/Scribe/")

        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
            }
        }

        developers {
            developer {
                id.set("ryderbelserion")
                name.set("Ryder Belserion")
                url.set("https://github.com/ryderbelserion/")
            }
        }

        scm {
            url.set("https://github.com/ryderbelserion/Scribe/")
            connection.set("scm:git:git://github.com/ryderbelserion/Scribe.git")
            developerConnection.set("scm:git:ssh://git@github.com/ryderbelserion/Scribe.git")
        }
    }
}

publishing {
    repositories {
        maven {
            url = uri("https://repo.crazycrew.us/releases")
            name = "Scribe"

            credentials {
                username = System.getenv().getOrDefault("GRADLE_USERNAME", "")
                password = System.getenv().getOrDefault("GRADLE_PASSWORD", "")
            }
        }
    }
}