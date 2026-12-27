# The last ten gates, built on the testing PC

Owner, 2026-12-26: "Yes start them all" (all 48), then "build the last ten on the otehr pc". So for these ten gates the testing PC writes mod code too: an exception to `docs/TEST-PC.md`, for this list only. It still installs nothing into the owner's pack, merges nothing and downloads nothing without their yes.

**First the tests:** `TESTS-OTHER-PC.md`, G1 to G4, pushed. The install of the first 25 waits for them. G5 (the long games) comes after the building or between two gates. **While a game or a self-test runs, do not compile in the folder it runs from:** build in a worktree of its own.

## The work
1. `git fetch`, then one worktree for each gate in work: `git worktree add .claude/worktrees/gate-<id> -b claude/gate-<id> origin/claude/gates-guests`. Take it away again when the gate is pushed. Keep 25 GB of disk free.
2. Read in this order: `docs/gates/NEXT-GATE.md` (the brief), your row and the rules in `docs/gates/README.md`, `docs/gates/BUILDING.md`, `docs/MOB-BUILD.md`. As examples of the quality wanted: `docs/gates/s7-burning-minute.md` on `claude/gate-s7` and any of the 25 that are here (`GateC1*.java`).
3. One gate after another, or two to three at once if memory allows (a compile and a preview take turns by themselves).
4. Push after each step. Usage is shared by both PCs: at 80 percent of the week, push what there is, stop and tell the owner.

| Order | Gate | Lord |
|---|---|---|
| 1 | c3, The Siege of Nowhere | pack: `legendary_monsters:posessed_paladin` |
| 2 | b4, Thornkeep | pack: `legendary_monsters:overgrown_colossus` |
| 3 | a8, The Sun's Tomb | pack: `cataclysm:ancient_remnant` |
| 4 | d3, The Mushroom Parish | pack: `legendary_monsters:warped_fungussus` |
| 5 | b5, The Foundling Moon | pack: `threateningly_mobs:moon_priest` |
| 6 | a5, The Serpent Stair | pack: `threateningly_mobs:the_earthloong` |
| 7 | d8, Cloud Moorings | pack: `legendary_monsters:cloud_golem` |
| 8 | b8, The Obsidian Flower | pack: `threateningly_mobs:basalt_wyvern` |
| 9 | d2, The Chained Falls | original, yours to invent: the pack's one is the size of a hunter |
| 10 | d4, The Glass Dunes | original, yours to invent: the pack's one is the size of a hunter |

The other creatures of every gate are ours, on the new mob combat. The light test game does not have the other mods, so a pack Lord can only be fought in the whole pack.

## When a gate is done
It compiles, the walk check passes, every picture was looked at beside the concept, the branch `claude/gate-<id>` is pushed. Add a line to `docs/test-results/<date>-gates-built-<computer name>.md` on the branch `test-results`: id, commit, what only a game can show. The lead session on eddiespc reads that branch and does the merging, on the owner's word.
