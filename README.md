# tool-leprechaun

A monorepo of RuneLite plugins built with Gradle. Shared code lives in `common/`; each other subproject is one plugin.

Enter the dev shell with `direnv allow` (or `devenv shell`). Build, test, and lint with `./gradlew build`, and start RuneLite with a plugin loaded via `./gradlew :hello-world:run`. Dependency versions live in `gradle/libs.versions.toml`.

The flake builds every plugin as a JAR for RuneLite's sideloading: `nix build` puts them all under `result/share/runelite/sideloaded-plugins/`, and `nix build .#<plugin>` builds one. Nix fetches Gradle dependencies from the hashes in `deps.json`. After changing dependencies, regenerate it with `nix build .#default.mitmCache.updateScript && ./result`.
