# The last ten gates: built on the testing PC

**New, 2026-12-26 20:00 (owner): first bring the gates in work to their next push, then test the 13 merged gates (`docs/gates/TESTS-NEXT.md` on `claude/gates-next`), then go on here.**

Owner, 2026-12-26 about 18:35, their last word on it: "switch the coding over". The testing PC tests **and** builds these ten; for them it may write mod code, an exception to `docs/TEST-PC.md`. Nobody builds them on eddiespc.

1. **First the tests:** G1 to G4 of `TESTS-OTHER-PC.md` (branch `claude/gates-40`), pushed. The install of the first 25 waits for them.
2. `git fetch`, then for each gate a worktree of its own: `git worktree add .claude/worktrees/gate-<id> -b claude/gate-<id> origin/claude/gates-guests`. Never compile in a folder a game runs from. Take the worktree away when the gate is pushed; keep 25 GB of disk free.
3. Read `NEXT-GATE.md` (the brief), your row and the rules in `README.md`, `BUILDING.md`, `docs/MOB-BUILD.md`. For the quality wanted: `GateC1*.java` here, and `docs/gates/s7-burning-minute.md` on `claude/gate-s7`.
4. **Use the machine:** 16 cores, 31 GB of memory. Three gates at once, one helper session or agent for each in its own worktree, while no whole-pack game runs; one light game may run beside them. Compiles and previews take turns by themselves (memory). Push after every step. Usage is shared by both PCs: at 80 percent of the week push what there is, stop and tell the owner.
5. No merge, no install into the owner's pack, no downloads without their yes.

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

## Two small faults to mend
Found in G3; the mending also belongs to the testing PC (owner: no coding on eddiespc). It is written but **not compiled or tried**, on `claude/gates-bossbars` (from `claude/gates-guests`): a fallen boss's own bar kept its last 2 percent while it died (`DeepBoss.baseTick`), and a long name was cut off in the bar (`BossBars.nameScale`). Compile it, add a check for `nameScale` to `ClientSelfTest`, look at a fallen Lord's bar and at a1's name in a picture, and push to that branch. It is not part of 2.78.0. The two missing tab icons on the skill page are no fault: the pictures come from the pack's skill tree mod, which the light test game does not have.

## Drafts to go on from
Eight sessions on eddiespc had begun before the coding moved; all are stopped since 18:43. What they wrote is on branches `claude/draft-<id>` (each made from `claude/gates-guests`): **unfinished, not known to compile, mostly not seen in a picture.** Begin a gate from its draft: `git worktree add .claude/worktrees/gate-<id> -b claude/gate-<id> origin/claude/draft-<id>`. Change or throw away whatever is not good enough.

| Gate | What is there |
|---|---|
| d2 | the whole plan with an original Lord (Marl the Lockkeeper), place, fight, both creatures and the Lord: about 1,700 lines, never compiled. Missing: the `GateD2` class, shapes, art, names, pictures. `claude/gate-d2` holds the plan alone; the draft goes on from it |
| b5 | plan, crater (compiles), names, biome, four bodies never seen. The one concept render was black: its camera stood inside the ground. `claude/gate-b5` holds the first part; the draft goes on from it |
| d3 | village, churchyard, church and caps in blocks; figures and moving parts. No plan, no fight |
| a8 | the temple's ground for both arrangements, the sun's path and the shadows. No fight |
| a5 | concept picture and the path |
| b4, d4 | bodies and the concept picture's program |
| c3 | plan and concept picture only. The testing PC had begun c3 itself: keep yours, take ideas from the draft if they help |
| d8, b8 | nothing yet |

For a8, read from the Cataclysm 3.33 jar, not tried in a game: when `ancient_remnant` charges (attack state 11) into a wall it stuns itself (state 12, about 120 ticks), so standing stones can be the answer to the fight, and a low step may count as a wall. Arrows do nothing to it unless it is stunned: archers need another way. State 2 is its waking, unhurtable meanwhile. Turn `ambushes()` off and place it yourself: the base does not ask whether a Lord 4.35 wide fits.

For a5, read from the mod's code, not tried in a game: the Earthloong counts down to its next move in its persistent data under `havetarget` (15 for a bite, 60 for gathering charge, 75 for the storm roar). The roar lands 27 ticks after its start and reaches about 7 blocks: the gate can draw its warning. The bite lands after 5 ticks: hold the count back to give a fair warning.

For c3, read from Legendary Monsters 2.2.4, not tried in a game: the paladin seems to take no damage from a target more than 4 blocks above or below him, so the fight belongs on one level, not on the wall. He may heal while he has no target. He has a second phase of his own that renames his boss bar. He breaks blocks in three of his moves only.

## When a gate is done
It compiles, the walk check passes, every picture was looked at beside the concept, `claude/gate-<id>` is pushed. Add a line to `docs/test-results/<date>-gates-built-<computer name>.md` on the branch `test-results`: id, commit, what only a game can show. The lead session on eddiespc reads that and merges, on the owner's word.
