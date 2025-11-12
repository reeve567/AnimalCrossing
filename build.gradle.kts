group = "dev.reeve"
version = "1.0"

plugins {
    kotlin("jvm") version "1.9.0"
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

subprojects {
    group = "dev.reeve"
    version = "1.0"
    repositories {
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://oss.sonatype.org/content/repositories/snapshots")
        maven("https://oss.sonatype.org/content/repositories/central")
        mavenLocal()
    }
}

allprojects {
    repositories {
        mavenCentral()
        jcenter()
    }
}


tasks {
    compileKotlin {
        kotlinOptions.jvmTarget = "21"
    }

    compileTestKotlin {
        kotlinOptions.jvmTarget = "21"
    }

    tasks {
        shadowJar {
            minimize()
            configurations = mutableListOf(project.configurations.implementation.get())
        }
    }
}