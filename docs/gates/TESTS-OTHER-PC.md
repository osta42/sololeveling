# The gates' last tests, on the testing PC only

Owner, 2026-12-26 about 18:26: "run teh tests only on the other pc". So no test game or self-test starts on `eddiespc`. The general rules of the testing PC are in `docs/TEST-PC.md`: muted, never the owner's own pack, never while they play there, no change to mod code, no install, no downloads without their yes.

**Under test:** branch `claude/gates-40`, Solo Leveling 2.78.0 (25 gates, the melee classes of 2.77.1 merged in). Note the commit in the results.

## Start
```
git fetch
git switch claude/gates-40 && git merge --ff-only origin/claude/gates-40
./gradlew jar :hollowcrown:jar
```
Run everything in the background. The light games (G1 to G3) go one after another in one queue; the whole pack (G4) runs alone. Look at every picture yourself.

- [ ] **G1. The five self-test parts** (about 5 minutes each):
  `bash tools/gate-round.sh selftest2:e1,e2,e5,e6,d1 selftest3:d5,d6,d7,c1,c2 selftest4:c5,c7,b1,b2,b3 selftest5:a1,a2,a3,a4,a7 selftest6:s1,s2,s3,s5,s6`
  The answers are in `run/round1/summary.log`. Wanted: `PASSED ... 0 failed` and "out of memory: 0" five times. Name every FAIL line.
- [ ] **G2. The client self-test:** `bash hollowcrown/tools/test-game.sh runSelftestClient -PwithTooltips -PwithJei -PwithPuffish`. Wanted: 0 failed (423 passed on 2.77.1).
- [ ] **G3. Three gates again:** `bash tools/gate-round.sh q11:s1-purge,c1-views,a1-purge`. Wanted: two RESULT lines with WON, a chest and "home". Pictures in `run/gateworlds-s1/screenshots/`:
  - s1: is the forge light enough to read, and still a forge?
  - c1: has the dome's inside no more black patches that look like holes?
  - a1: at which moment is the frame rate lowest (it fell to 18 once on eddiespc)?
- [ ] **G4. The whole pack:** `bash tools/gate-pack.sh "$(cygpath -m "$PWD/hollowcrown/run/pack")" "<any saved world of an older version>" "$(cygpath -m "$PWD")/build/libs/solo-leveling-system-1.21.1-neoforge-2.78.0.jar"`, about 15 minutes. The world is copied, never changed. No older world there: say so and leave G4 open. Wanted: `PASSED: gates in the whole pack`.
  - Most of it was seen on eddiespc (below). Still open: the bosses `cataclysm:kobolediator`, `threateningly_mobs:the_regalhart` and `threateningly_mobs:solscarab_maximus` (their GUEST lines), and whether the game closes by itself with code 0.
  - The old gate was entered with 0 creatures at that moment. Do creatures come in it a little later (picture `gate-old-in.png`)?
- [ ] **G5. Only after G1 to G4 are pushed: the other ways to clear.** For each of the 25 ids, `-hunt`, `-hold` and `-red`, several in one start: `bash tools/gate-round.sh h1:e1-hunt,e1-hold,e2-hunt,e2-hold h2:...`. A way a gate does not have is skipped by itself. Name every one that is NOT WON.

## Results
`docs/test-results/<date>-gates-<computer name>.md` on the branch `test-results`: commit, command, what passed, what failed with the log's lines, frame rates. **Push G1 to G4 as soon as each is done**, not all at the end: the install waits for them.

## Seen on eddiespc before the move (2026-12-26, 18:11 to 18:26, whole pack, 2.78.0)
- A copy of an older world (New World (13)) opens. Its old rank E gate is entered. The world's own dice put a new gate on new land (b1, rank B): found, entered with 16 creatures, won, chest and way out. Lowest 14 fps, near the start; at the picture moments 23 to 77.
- The other mods' bosses in a real gate, 22 seconds each against one hunter who cannot fall. All can be made by code; none left the 48 blocks around it:

| Boss | Health | Fell and went | Blocks it broke | Drops of its own |
|---|---|---|---|---|
| tide_specter (d2) | 1,056, and only 1 wide, 2 high: small for a Lord | yes | none | kelp, wheat, nuggets |
| warped_fungussus (d3) | 4,402 | yes | none | none |
| dracoscorpius (d4) | 2,201, 0.6 wide, 1.8 high: small for a Lord | yes | none | obsidian, its sting |
| cloud_golem (d8) | 15,406 | yes, slower | **5** | none |
| posessed_paladin (c3) | 17,606 | yes, gone only 14 seconds later | **46, forty of them barriers** | none |
| overgrown_colossus (b4) | 7,483 | yes | none | none |
| moon_priest (b5) | 12,324 | yes | none | wool, emeralds, moon dust |
| basalt_wyvern (b8) | 9,684 | yes | none | blaze powder, fire charges, meat |
| the_earthloong (a5) | 11,004 | yes | none | logs, meat, horns |
| ancient_remnant (a8) | 19,807 | yes | **15 slabs** | none |
| ferrous_wroughtnaut (guest) | 1,761 | **no: it never woke and no blow counted** | none | |
| frostmaw (guest) | 11,004 | yes, but it slept through | none | none |
| coralssus (guest) | 7,043 | yes | none | none |
- For the ten gates to come: whatever may break blocks must be kept from it in a gate (the paladin went through invisible walls), their own drops must not reach the hunters, and d2 and d4 need something bigger or an original Lord.
- Not finished here: the last three guests. Stopped on the owner's word.
