# AGENTS.md

- Gradle monorepo of RuneLite plugins. `common/` holds shared code; every other subproject is a plugin.
- The JDK comes from devenv: run commands via `devenv shell -- <cmd>`.
- Verify with `./gradlew build` (compile, tests, RuneLite checkstyle).
- Versions live in `gradle/libs.versions.toml`; shared build config in the root `build.gradle.kts`.
- New plugin: copy an existing plugin such as `character-info/`, rename its package and launcher, and add it to `include(...)` in `settings.gradle.kts`.
- Before writing or reviewing plugin code, read `.agents/skills/runelite-plugin/SKILL.md`. It holds the RuneLite rules (threading, lifecycle, gameval IDs, config, I/O) and `scripts/gameval.sh` for looking up IDs.
- Non-negotiable: never block the client thread or the EDT (`startUp`/`shutDown` run on the EDT); use gameval constants, not bare IDs. Hand in-game testing to the user with `./gradlew :<plugin>:run` and a list of what to check.
- `flake.nix` packages each plugin directory as a sideloadable JAR. After changing dependencies, regenerate `deps.json` with `nix build .#default.mitmCache.updateScript && ./result`, then check with `nix build`.
