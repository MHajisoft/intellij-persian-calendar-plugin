plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.10.5"
}

group = "com.example.persiancalendar"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // Target the IntelliJ IDEA Community platform. Change to "IU" for Ultimate,
        // or swap create("IC", ...) for any other IntelliJ-based IDE (PyCharm, WebStorm, etc.)
        create("RD", "2026.1")
    }

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
}

intellijPlatform {
    // Skips launching a full headless IDE just to index the Settings page for
    // IDE-wide search. Not essential — the settings page still works fine,
    // it just won't show up when searching "Persian" in Settings' search box.
    buildSearchableOptions = false

    pluginConfiguration {
        id.set("com.example.persiancalendar")
        name.set("Persian (Jalali) Calendar")
        version.set(project.version.toString())

        ideaVersion {
            sinceBuild.set("233")
            // No untilBuild cap: this plugin only touches long-stable platform APIs
            // (status bar widgets, tool windows, editor inlays, settings pages), so
            // there's no reason to block it from running on newer IDE builds.
        }
    }

    publishing {
        // token.set(providers.environmentVariable("PUBLISH_TOKEN"))
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks {
    test {
        useJUnitPlatform()
    }
}
