# Merging `claude/story` and `claude/party-ping`: how each clash is solved

Tried on eddiespc in a throwaway folder: `claude/story` (14ceb9e9) with `claude/party-ping` (75f6a81a). Three files clash in four places, everything else merges by itself. **Solved as below it compiles, and the server self-test passes: 1106 passed, 0 failed.** Client self-test of the merged code: 457 passed, 0 failed. Nothing of this was merged into a branch.

**Rule: keep both sides everywhere.** Only the last one is a line to write anew.

| File | Where | Solution |
|---|---|---|
| `SelfTest.java` | after the last checks, one call each | both: first the `try { new SelfTestLore(...).run(); } catch (IOException e) { ... }` block, then `this.partyMarks(level, player);` |
| `SoloLevelingClient.java`, constructor | `registerConfig` | both `registerConfig` lines (`solo_leveling-reading.toml`, `solo_leveling-marks.toml`: two files, two names) and the four `Net.clientLore...` lines |
| `SoloLevelingClient.java`, leaving a world | `clear()` | all three: `LoreHud.clear(); RecordsPage.clear(); MarkHud.clear();` |
| `StatusScreen.java`, `enum Page` | the list | `STATUS, SKILLS, QUESTS, JOB, MASTERY, WORK, RECORDS, PARTY, RAIDS, BOSSES, SETTINGS, GUIDE;` |

`board()` below the list comes out right by itself (`PARTY, RAIDS, BOSSES, SETTINGS`): Records stays in the Status window, Settings on the Board.

**After the merge**
- `Milestones.ALL.size()` in `SelfTest` stays 130, unless a branch adds milestones.
- `mod_version`: the higher one.
- `tools/party-trial`: both add a part of their own (`story` and `marks`) in different places; no clash. `story` with the quest book: `ORG_GRADLE_PROJECT_withQuests=1 bash tools/party-trial.sh story`, with the pack's `config/ftbquests/quests` copied to `run/party-host/config/ftbquests/`.

**`claude/wasteland` with `claude/story`** (looked at, not tried): no clash in Java. `HANDOFF.md` and `docs/PROGRESS-LOG.md`: keep both entries. `gradle.properties`, `hollowcrown/build.gradle` and both `neoforge.mods.toml`: version lines, the higher ones, and Hollow Crown must ask for the Solo Leveling version it is shipped with. `build.gradle`: keep both sides' runs. **`claude/valley-journey-build` with `claude/story`: no clash.**
