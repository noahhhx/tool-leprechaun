rootProject.name = "tool-leprechaun"

dependencyResolutionManagement {
    repositories {
        maven("https://repo.runelite.net") {
            content { includeGroupByRegex("net\\.runelite.*") }
        }
        mavenCentral()
    }
}

include("common", "hello-world", "goodbye-world", "character-info", "familiar")
