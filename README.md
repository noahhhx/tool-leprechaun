# tool-leprechaun

A monorepo of RuneLite plugins built with Gradle. Shared code lives in `common/`; each other subproject is one plugin.

Enter the dev shell with `direnv allow` (or `devenv shell`). Build, test, and lint with `./gradlew build`, and start RuneLite with a plugin loaded via `./gradlew :hello-world:run`. Dependency versions live in `gradle/libs.versions.toml`.

The flake builds every plugin as a JAR for RuneLite's sideloading: `nix build` puts them all under `result/share/runelite/sideloaded-plugins/`, and `nix build .#<plugin>` builds one. Nix fetches Gradle dependencies from the hashes in `deps.json`. After changing dependencies, regenerate it with `nix build .#default.mitmCache.updateScript && ./result`.

## Plugins

- `familiar/`: a side panel to start, watch, reply to and stop several coding-agent sessions. The backend is picked in the plugin config. The first one, "Herdr + pi", runs each session as interactive `pi` in a Herdr Core (`hc`) terminal, in the Herdr space named in the config, so you can pick a session up in the Herdr app. The panel reads like a text thread: it shows your messages and pi's replies from pi's session file, without thinking or tool calls. Sessions outlive RuneLite. It needs `hc` and `herdr-app` on RuneLite's `PATH`, or their paths set in the config. To add a backend, implement `AgentBackend` and add a constant to `BackendKind`.
