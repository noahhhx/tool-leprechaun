# AGENTS.md

- Gradle monorepo of RuneLite plugins. `common/` holds shared code; every other subproject is a plugin.
- The JDK comes from devenv: run commands via `devenv shell -- <cmd>`.
- Verify with `./gradlew build` (compile, tests, RuneLite checkstyle).
- Versions live in `gradle/libs.versions.toml`; shared build config in the root `build.gradle.kts`.
- New plugin: copy `hello-world/`, rename its package and launcher, and add it to `include(...)` in `settings.gradle.kts`.
