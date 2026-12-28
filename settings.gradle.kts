rootProject.name = "tool-leprechaun"

dependencyResolutionManagement {
    repositories {
        maven("https://repo.runelite.net") {
            content { includeGroupByRegex("net\\.runelite.*") }
        }
        mavenCentral()
    }
}

include("common", "character-info", "familiar", "zulrah", "aoe-warnings", "inferno", "alchemical-hydra")
