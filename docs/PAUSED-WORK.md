# Paused work (2026-12-23)

The owner stopped every session and test on 2026-12-23 ("end every test and session right now and then record the work they had planned here"). Nothing below resumes without the owner's word. Taken from each session's own reports; items marked "not verified" were not checked by the session that wrote this file.

## 1. Citadel interior redesign (branch `citadel-interiors`)
**State:** branch made from `castle-1`, now including the room enemies. No room code changed yet.

**The owner's decisions**
- The floor plan stays fixed; everything inside it is remodelled.
- The owner's master brief ("Hollow Crown, the Citadel: master interior redesign") is the spec, saved word for word in `docs/CITADEL_INTERIOR_BRIEF.md`.
- No story page: the owner does not care about the story. The room ranking is Claude's call.
- Order: the interior first, then the boss content is recoded as a second job. Boss code stays as it is until then.
- Agreed adjustments: build area by area with pictures between; damage only where a room explains it; purple light stays in the alchemy and research rooms, with another colour for the chapel and vault; only small optional side rooms may be locked; vanilla fallback for any modded block; two storey-3 surgery rooms (wing A) joined; the big side rooms on keep levels 48 and 56 split in two; the vault's best loot locked behind Maledictus.

**Planned, not started**
1. Room inventory and ranking (about 15 landmark rooms, some rooms left quiet).
2. Change plan, for the owner to see.
3. Grand hall and throne room: design, build, pictures.
4. Then the library and chapel, the healing wing, the research wing, corridors and small rooms.
5. A per-room list (quiet, guarded, ambush) for the room enemies; loot tables by kind of room (every chest shares one table today).
6. After the interior: the boss content.

## 2. Room enemies ("Hunter Pack quality check and polish", main folder, branch `castle-1`)
**State:** backed up as `9d026e7` on `castle-1` (WIP, compiles): `CitadelHostiles.java` (new), `HollowCrown.java`, `client/Shots.java`. Not in the installed 0.12.0.
- 33 sections. Enemies were seen in 30 over two test runs; the infirmary ward was cleared and stayed empty.

**Left to do**
1. Test the last change in game: a section counts as cleared only when every body is gone (Mutant Zombies can get back up).
2. Confirm the treatment rooms, surgery and storage rooms.
3. Commit the finished version.
4. Recheck placement after the interior redesign, and follow its per-room list.

## 3. Mountains, meadow and foliage ("Redesign Hollow Crown mountains and meadow", branch `claude/crown-mountains-meadow-996490`)
**Now part of queue number three, `docs/MEADOW_VALLEY_BRIEF.md`.** Its larch change must stay out of the mountains.
**State:** the foliage pass is pushed as `c5c1ddd`. Not merged or installed; needs a new world. It is also numbered 0.12.0, the same number as the different build installed from `castle-1`, so it needs a new number at the merge.
- Backed up as `ede5afb` on the same branch (WIP, compiles): `Trees.java` (fix for thin firs with a bare trunk and floating tip; also changes the golden larches; not seen in game), `HANDOFF.md`, `docs/PROGRESS-LOG.md`.

**Left to do**
1. Retake the "after" pictures (11 of 18 were blank; keep the test window open, not minimised).
2. Rerun the two-seed check with the fir fix (it passed on the pushed version).
3. Merge when the owner says.

## 4. Meadow terrain and vegetation overhaul ("Hollow Crown meadow and castle overhaul")
**Replaced by queue number three, `docs/MEADOW_VALLEY_BRIEF.md`.** The form is no longer needed.
**State:** nothing built. Waiting for the owner to fill in the form: https://claude.ai/artifact/2ReLmPbn8dJsZ1T4q4E5bG
- In: meadow terrain and vegetation; the circular path round the castle goes.
- Out: ruins, the Greywaste, the Citadel.

**Left to do**
1. The owner's form answers.
2. Find the circular path's code first. It is the ring road in `Citadel.java` (`Citadel.outside`), a file item 1 also edits.
3. Build. Settle with item 3 first: both change the same meadow.

## 5. Hollow Crown travel rules ("Modpack design feedback")
**State:** nothing built; its question "Build the missing travel rules now?" is unanswered.

**Offered**
1. No flying from the fog wall inward (now blocked only within 1,000 blocks of the centre; the fog wall is at 3,000).
2. Nether portals and Waystones off inside the region.
3. Leaving the region by teleport only from a camp.

**Can wait:** calling party members to a Spire floor; elite patrols in the valley.
**Only the owner can do:** the play-test list (`docs/PLAYTEST.md`), the gear balance choice (`docs/balance/measured-gear.md`), the Sovereign boss.
**Small fix:** `docs/RAIDS.md` still lists a boss's shade as a reward, though shades were cut.

## 6. Branch clean-up ("Modpack feature integration")
**State:** finished. Four old branches deleted locally and kept as `archive/` tags.
- Open: `build-gates` still exists on GitHub; deleting it needs the owner's yes.
- Not verified: whether the archived `claude/build-nether-end-gates-ce9054` repeated the existing Nether and End locks.

## Suggested order to resume
1. Finish testing the room enemies (item 2).
2. Finish the foliage pass (item 3).
3. Citadel interiors (item 1).
4. The meadow overhaul (item 4), once the form is filled in.
5. Travel rules (item 5), if wanted.

## Backup, 2026-12-23 (before the multi-instance overhaul)
Owner: "commit all the changes and handoffs as a backup, we are gonna do a multi instance overhaul". All unsaved work was committed and pushed; restore points are tags:

| Tag | What it holds |
|---|---|
| `backup-20261223/castle` | `castle-1` with the room enemies (WIP) |
| `backup-20261223/meadow` | the foliage pass with the fir fix (WIP) |
| `backup-20261223/interiors` | `citadel-interiors`: the room enemies, this file, the owner's brief |
| `backup-20261223/live` | `mc-1.21.1` as it stood |
| `backup-20261223/old-environment` | a one-line fix in `Fill.java` left by the old environment session (also branch `backup/hollowcrown-environment`) |

The code in all of them compiles. The WIP parts are not fully tested in game, and none of it is installed.
