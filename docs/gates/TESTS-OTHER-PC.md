# The gates' last tests, on the testing PC only

Owner, 2026-12-26 about 18:26: "run teh tests only on the other pc". So no test game or self-test starts on `eddiespc`. The general rules of the testing PC are in `docs/TEST-PC.md`: muted, never the owner's own pack, never while they play there, no change to mod code, no install, no downloads without their yes.

**Under test:** branch `claude/gates-40`, Solo Leveling 2.78.0 (25 gates, the melee classes of 2.77.1 merged in). Note the commit in the results.

## Use the whole machine
Owner, 2026-12-26: "make sure there in instrcutions to use teh stronger system and run teh tests as best as we can for speed". This PC has 16 cores and 31 GB of memory: cores are plenty, **memory is the limit**.
- **Four light games at once,** each in a folder of its own: `tools/gates-lanes.sh` does that for G1, G2 and half of G3. Never two games in one folder: they share a test world.
- **Alone, with nothing beside it:** the whole pack (G4), and anything whose frame rate is measured (a1). A number taken beside other games is worthless.
- Before the start close what the owner does not need open (ask them), and stop old Gradle helpers of yours (`./gradlew --stop`, only while no game runs). `test-game.sh` waits for 6 GB of free memory before each game; do not go round that.
- One game with "out of memory", or a FAIL that only comes in the lanes: run that one part again alone before you call it a fault. If two parts run out of memory, take two lanes.
- Skip nothing and shorten no test. What has already passed on this commit's mod code need not run again.
- While the pack or a game runs, write up the results of the one before. Building gates (`LAST-TEN.md` on `claude/gates-guests`) starts when G4 is pushed; after that a build and one light game may run side by side.

## Start
In the folder `tools/test-pc-setup.sh` was run in (it has `libs/` and the pack copy). A test already running: let it end first.
```
git fetch
git switch claude/gates-40 && git merge --ff-only origin/claude/gates-40
./gradlew jar :hollowcrown:jar
bash tools/gates-lanes.sh        # in the background; the answers: run/lanes/summary.log
```
- [ ] **G1. The five self-test parts** (lanes). Wanted: `self-test parts passed: 5 of 5` and "out of memory: 0" five times. Name every FAIL line.
- [ ] **G2. The client self-test** (lane 2). Wanted: 0 failed (423 passed on 2.77.1).
- [ ] **G3. Three gates again.** s1's fight and c1's views run in lane 3 (pictures in `.claude/worktrees/lane-3/run/gateworlds-s1/screenshots/`). Then alone: `bash tools/gate-round.sh q12:a1-purge`. Wanted: both RESULT lines WON, with a chest and "home".
  - s1: is the forge light enough to read, and still a forge?
  - c1: has the dome's inside no more black patches that look like holes?
  - a1: at which moment is the frame rate lowest (it fell to 18 once on eddiespc)?
### G4, after the runs of 18:51 and 19:03 (read in the code on eddiespc, nothing changed or run there)
The new gate that "never opened" can be the test's own fault. `GateTrial.toNew` takes the first chunk the dice name and `built` waits for a site at exactly that x and z. By design the mod does something else in three cases:
1. water at the spot: `SealedGates.build` moves the gate by 8 or 12 blocks, so the site has another x and z and the test never sees it;
2. water at all seven spots: state `SKIPPED`, no gate;
3. another gate closer than `SPACING`: `consider` records nothing.

First find out which it was (the site list of the third run: is there a site within 12 blocks, and in which state?). If it is none of these three, it is a fault of the gates: say so at once. Else mend the test on `claude/gates-40`:
- `built` accepts a site within 12 blocks of the goal; if that site is `SKIPPED`, or none is recorded 30 seconds after the chunk is there, go on to the next chunk the dice name, five at most, and log why each was left;
- a dead hunter is revived before anything else (run 1);
- the last line of `tools/gate-pack.sh` must not count "NOT WON" as won.

Only `GateTrial`, `GateWorldShots` and the script may change, so G1 to G3 stand; compile, push, and run G4 again. It passes when a naturally placed gate opens, is entered, is won, gives its chest and the way out. Give the commit: **that one is installed.**
Also look: does the old gate have creatures further in (0 at the entrance is only a question if none ever come)?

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
