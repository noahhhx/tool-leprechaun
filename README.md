# tool-leprechaun

A monorepo of RuneLite plugins built with Gradle. Shared code lives in `common/`; each other subproject is one plugin.

Enter the dev shell with `direnv allow` (or `devenv shell`). Build, test, and lint with `./gradlew build`, and start RuneLite with a plugin loaded via `./gradlew :hello-world:run`. Dependency versions live in `gradle/libs.versions.toml`.
