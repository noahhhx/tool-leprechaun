# AGENTS.md

- Gradle monorepo of RuneLite plugins. `common/` holds shared code; every other subproject is a plugin.
- The JDK comes from devenv: run commands via `devenv shell -- <cmd>`.
- Verify with `./gradlew build` (compile, tests, RuneLite checkstyle).
- Versions live in `gradle/libs.versions.toml`; shared build config in the root `build.gradle.kts`.
- New plugin: copy an existing plugin such as `character-info/`, rename its package and launcher, and add it to `include(...)` in `settings.gradle.kts`.
- `flake.nix` packages each plugin directory as a sideloadable JAR. After changing dependencies, regenerate `deps.json` with `nix build .#default.mitmCache.updateScript && ./result`, then check with `nix build`.
