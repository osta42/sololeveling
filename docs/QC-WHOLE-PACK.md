# Whole-pack quality check (owner, 2026-12-24)

The owner: "once all the floors are complete and designed and integrated smoothly I want you to make a new sessions to quaility check the modpack as a whole finding good settings and checking for issues or bugs and making the experience smoother".

**Starts when** all 18 floors are merged and have passed the joined run in the whole pack. Not before. The session that leads the descent starts it.

Read first: `QC-REPORT.md` (the check of 2026-12-21), `PERFORMANCE.md` (machine, how to measure), `PLAYTEST.md`, `CLASH-AUDIT.md`. Build on them; do not repeat what is settled.

## What to do
1. **Bugs.** Read the owner's logs and crash reports, both self-tests, a new world in the whole pack: errors in the log, missing words or textures, broken quests and recipes, mods that clash.
2. **Smoothness.** Frame rate, server time a tick, stalls when new land loads, memory over a long run, start-up time. Measure before and after, one change at a time.
3. **Settings.** Video, shader, simulation distance, memory and Java flags, and mod configs, chosen for this PC by measurement. Offer a smooth set and a beautiful set if one cannot do both.
4. **The way through.** From a new hunter to floor 20: where one gets lost, stuck, swamped in messages, or where the difficulty jumps. Sound levels, key clashes, screens that cover each other.
5. **Report** in `QC-REPORT.md`: finding, how bad, fixed or not, proof.

## Already known, look at these
- Grimoire of Gaia's Bone Knight (met 2026-12-24) loses at most 20 health a blow however strong the blow: at a high level (3,234 health) that is over 160 blows, even with the best gear. Look for a setting, and for other pack monsters that cap a blow; raids, camps and gates may still pick them.

## Rules
- Work in the copy of the pack, never in the owner's. Changes to the owner's pack wait for their yes: the one of 2026-12-24 covers only the descent.
- C2ME stays off. No mod is added or removed without asking. Downloads need a yes. Nothing is uploaded (spark's profiler uploads its report).
- Never lower the look to win frames without showing both pictures.
