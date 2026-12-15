# Handoff: read this first

State of Solo Leveling System 2.0, so a new session can continue without the old chat. The plan is in DESIGN.md.

## Status (2026-12-15)
- Project scaffolded: build files, design, entity tags copied from 1.0.2.
- Phase 1 server side is done and tested: player data, XP and levels, stats, mana, ranks, packets, commands, migration (`gradle runSelftestServer`: 40 checks pass). The migration from the `sl.level` scoreboard is written but not covered by the self-test.
- Phase 1 client side (status window, System messages, HUD, lang file) is not written yet.
- Nothing is installed in the owner's instance. The instance still runs the data-only 1.0.2 jar.

## Next steps
1. Write the client: `client/SoloLevelingClient` (K key, HUD layer, handler for `Net.SystemMessage`), `client/StatusScreen`, `assets/solo_leveling/lang/en_us.json`. Draw the panel with fills, no vanilla buttons.
2. Add a client self-test that opens a world, opens the window and saves a screenshot (copy the approach of `../sgexpansion` `client/ClientSelfTest`).
3. Build, run both self-tests, then ask the owner before installing.

## Build and test (Windows, Git Bash)
Same toolchain as `../sgexpansion` (see its HANDOFF.md):
- JDK 25: `~/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2` (set `JAVA_HOME` to its Windows path).
- Gradle 9.2.1: `~/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle`.
- `gradle compileJava`, `gradle jar`, `gradle runSelftestServer`, `gradle --offline runSelftestClient`.
- Python isn't installed. Edit with the Edit tool, sed or perl.
- Game sources for API lookups: `../sgexpansion/build/moddev/artifacts/minecraft-patched-26.2.0.95-sources.jar`. `../sgexpansion` and `../saintsdragons-neoforge` have working 26.2 examples of payloads, attachments, key mappings and screens (`GuiGraphicsExtractor`, `extractRenderState`).

## Rules from the owner
- Work from this repo: commit and push after each finished step, and keep this file current, so sessions stay short.
- Never install into the Modrinth instance (`profiles/New instance (1)`) without an explicit yes. Back up first; disable old jars by renaming them to `.jar.disabled`.
- Visual quality matters most to the owner. No cheap textures or UI.
- Skills, jobs and characters are originals, not copies of the series.
