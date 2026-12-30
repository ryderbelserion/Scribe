plugins {
    id("xyz.jpenilla.run-paper") version "3.2.0"
    id("com.gradleup.shadow") version "9.6.1"

    `java-plugin`
}

repositories {
    maven(url = "https://repo.papermc.io/repository/maven-public/") {
        name = "papermc"
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.4.1.build.+")

    api(project(":"))
}

tasks.runServer {
    minecraftVersion("26.4.1")
}