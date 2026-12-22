---
name: runelite-plugin
description: Write, change, review, or debug a RuneLite plugin in this repo. Covers the client thread and lifecycle, events vs scene scans, overlays, gameval IDs, config, injected services, file and HTTP I/O, logging, researching OSRS mechanics and IDs, unit tests, and handing in-game testing to the user.
---

# RuneLite plugins

Distilled from RuneLite's [example-plugin AGENTS.md](https://github.com/runelite/example-plugin/blob/master/AGENTS.md), the [MobCheck](https://github.com/xuanmn/MobCheck) runelite-plugin-developer skill, and the [Microbot](https://github.com/chsami/Microbot) agent docs. The repo's `AGENTS.md` wins where it is more specific.

This repo's plugins are sideloaded and won't be published to the Plugin Hub, so Hub-only rules don't apply.

## Workflow

1. Read the plugin's `*Plugin`, config interface, overlays, and tests before editing. Check `common/` for shared code.
2. Find prior art before designing a feature or touching an unfamiliar API: RuneLite's [core plugins](https://github.com/runelite/runelite/tree/master/runelite-client/src/main/java/net/runelite/client/plugins) and the [Plugin Hub](https://runelite.net/plugin-hub) manifests in [runelite/plugin-hub](https://github.com/runelite/plugin-hub). Check the license before copying, and keep attribution on copied classes.
3. Research mechanics on the [OSRS Wiki](https://oldschool.runescape.wiki/). Player slang often resolves through wiki redirects, so follow the redirect, not just the search hits.
4. Look up every ID with `scripts/gameval.sh` (below) and use the gameval constant. Confirm IDs that the wiki and gameval disagree on with RuneLite's Developer Tools in game, through the user.
5. Put game logic in plain classes that take values, not `Client`, so unit tests can cover it (see `zulrah/PhaseTracker`, `character-info/SnapshotFactory`). Keep `Client` access in the plugin and overlay.
6. Run `./gradlew build`, then hand off in-game testing (below).

## Threading

- Most event handlers, overlays, and `clientThread.invoke*` run on the client thread. `ConfigChanged` fires on whichever thread set the value, often the EDT. Read and write game state only there. Widget methods such as `isHidden()` and `getBounds()`, and menu entries, are client-thread only.
- Never block the client thread: no `Thread.sleep`, no network or disk I/O, no `Future.get()`. Send blocking work to an executor or OkHttp's pool (`enqueue()`), and come back with `clientThread.invoke()`. Swing state changes go through `SwingUtilities.invokeLater`.
- `startUp()` and `shutDown()` run on the EDT. Keep them fast, make them safe to call repeatedly, and don't wait in them. Use `shutdownNow()`, not `awaitTermination()`. Known exception: `character-info` waits up to 2 s so its last logged-out write lands before a re-enable starts a second writer. Cancel each `ScheduledFuture` as well as the executor.
- Pass a timeout to `Process.waitFor()`. Batch async work with `CompletableFuture.allOf()`, not `CountDownLatch`.
- Restore the interrupt flag when catching `InterruptedException`, then stop the loop.

## Game state

- Track entities from events (`NpcSpawned`/`NpcDespawned`, `GameObjectSpawned`, `ProjectileMoved`, ...) into your own collection. Don't scan the NPC list or the scene every tick or frame.
- Drop held `NPC`/`Actor`/object references on their despawn event and on `GameStateChanged` to `LOGIN_SCREEN` and `HOPPING`. Scene loads invalidate them.
- A game tick is about 600 ms. `GameTick` fires once per tick, `ClientTick` every 20 ms client cycle (30 per tick), and `BeforeRender` once per frame.
- Compute once per tick and let overlays read the cached result, so one frame never draws half-updated state.
- Overlay `render()` runs every frame. Project and draw there, nothing else. Hoist constants such as strokes and fonts out of it.
- Multi-tile NPCs: `Perspective.getCanvasTileAreaPoly(client, lp, npc.getComposition().getSize())`. The true (server) tile is `LocalPoint.fromWorld(client, npc.getWorldLocation())`.
- Prefer editing an existing widget (`Widget#setText`) to drawing over it. Modify only the child layer that owns what you change; never recurse a widget tree blindly. Avoid broad sprite overrides; sprites are shared across interfaces.

## IDs and constants

- Use `net.runelite.api.gameval` (`ItemID`, `NpcID`, `ObjectID`, `AnimationID`, `SpotanimID`, `VarbitID`, `VarPlayerID`, `InventoryID`, `InterfaceID`). Not the deprecated `net.runelite.api` ID classes (`ItemID`, `NpcID`, `AnimationID`, `Varbits`, ...), and never a bare number.
- Look one up by name or value against the RuneLite version in `gradle/libs.versions.toml`:

  ```sh
  devenv shell -- .agents/skills/runelite-plugin/scripts/gameval.sh AnimationID snakeboss
  devenv shell -- .agents/skills/runelite-plugin/scripts/gameval.sh NpcID 2042
  devenv shell -- .agents/skills/runelite-plugin/scripts/gameval.sh 'InterfaceID$Bankmain' items
  ```

- Pass widget component IDs from `InterfaceID` straight to `client.getWidget(...)`. Don't combine group and child IDs by hand.
- Gate generic IDs (common arrows, basic spells) to the region or encounter they belong to, or they fire everywhere.
- If no gameval constant exists, name the number in a `private static final` with a comment saying where it came from.

## Services and I/O

- Inject what RuneLite provides: `Client`, `ClientThread`, `ConfigManager`, `OverlayManager`, `ClientToolbar`, `ItemManager`, `Notifier`, `OkHttpClient`, `Gson`. Never `new Gson()`; derive with `gson.newBuilder()`.
- Don't declare RuneLite's transitive dependencies (Gson, Guice, OkHttp) as dependencies. They come from `runelite-client`.
- HTTP goes through the injected `OkHttpClient`, never `HttpURLConnection` or `java.net.http`.
- Open URLs with `LinkBrowser`, not `java.awt.Desktop`. Load bundled resources with `getResourceAsStream`.
- Shared files live under `~/.runelite/tool-leprechaun/` (see `common/CharacterFile`), where other tools read them.
- Write files to a temp file and move it into place, so readers never see a partial file (`character-info/SnapshotStore`).
- Stay Java 11 compatible; the build sets `release = 11`.

## Config

- Group names must be specific to the plugin (`tlzulrah`, not `zulrah`) so they never collide with another plugin. `familiar` predates this rule; renaming it needs a migration.
- Never rename a group or key without migrating the old value through `ConfigManager`. A rename silently resets users' settings.

## Lifecycle and logging

- Undo in `shutDown()` everything `startUp()` added: overlays, navigation buttons, infoboxes, executors, scheduled tasks, listeners. Clear tracked state, so a re-enable starts clean.
- Talk between plugins through the event bus or a file, not static state. RuneLite gives each sideloaded JAR its own class loader.
- RuneLite logs at INFO in production. Use `log.debug` for diagnostics. Keep `log.info` for rare events. Never log credentials or account identifiers.

## Tests

- Unit-test the logic classes with JUnit 5. Mock RuneLite interfaces with Mockito only at the edge. Assert what the user would see (the phase shown, the JSON written), not which methods ran.
- For behavior that depends on a live event sequence, record the events once and replay them as a fixture instead of hand-writing a sequence you guess at.
- Each plugin's `src/test` holds a `*PluginTest` launcher with a `main` that starts RuneLite with that plugin: `./gradlew :<plugin>:run`.

## In-game testing

A clean JVM start is not a passing test.

When the code builds:

1. Offer to start the client with `./gradlew :<plugin>:run`.
2. Tell the user to log in per [Using Jagex Accounts](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).
3. List what to check: the golden path, the changed behavior, and the edge cases (logout, world hop, plugin toggled off and on mid-activity).
4. Don't call gameplay-facing work done until the user confirms it in game.

For a bug only the live client shows, sketch the event sequence (server, client events, plugin state, overlay output) before asking the user to reproduce it, and add `log.debug` lines that confirm or refute it.

## Review priorities

- P0: client crashes, blocking the client thread or EDT, leaks that survive `shutDown()`, lost user config, exposed credentials.
- P1: overlay correctness, stale entity references, per-frame or per-tick waste, noisy logging, magic IDs.

## Sources

- [RuneLite Developer Guide](https://github.com/runelite/runelite/wiki/Developer-Guide)
- [RuneLite API Javadocs](https://static.runelite.net/runelite-api/apidocs/)
