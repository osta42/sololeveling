# T5. The Citadel's chests in the whole pack (2026-12-24)

**All 158 chests PASS, and every pictured chest stands properly.** Two other lines say FAIL; both come from the test's route, not from the chests (below). **Before the install: the mod still calls itself 0.16.1.**

Commit c2db456, Solo Leveling 2.46.0, Hollow Crown as built from that commit (0.17.1 in `build.gradle`). Boss limits at 500. Run on DESKTOP-9HF0M4U, 15:41 to 15:47, T6 beside it.

## To mend before the install
**The version number.** `hollowcrown/build.gradle` says 0.17.1, but `hollowcrown/src/main/resources/META-INF/neoforge.mods.toml` still says `version="0.16.1"`. The game's mod list and the log show "Hollow Crown 0.16.1", so nobody can tell from inside the game which one is installed. The code itself is the new one: the 65 new chests are there.

## The walk
| | |
|---|---|
| Lines "PASS chest ..." | **158 of 158**: 26 rare, 25 research, 27 medical, 22 common, 17 military, 14 hoard, 26 stash, 1 vault |
| Maledictus' own chest | PASS |
| 200 boss chests rolled | all 200 hold a Solo Leveling find |
| The guarded rooms' monsters | PASS in every room visited: the right number, none in a wall |

A PASS means the chest has the right loot table and opens with something in it. The test opens it directly, so it does not prove that a hunter can walk up to it; the pictures have to show that.

### The two FAIL lines
- **"Maledictus stands in the throne room".** The check counts from the moment the hunter is within 12 of the room's middle. `loot-hoard07` is taken at (10.3, 3.5): inside that, but 12.04 from his place at (0.5, 10.5), and he only comes within 12. So he was asked for where he could not be. In the throne pictures later in the run he came, fell and left his chest.
- **"1 of the 8 rooms visited are cleared at the end".** `loot-views.txt` stops in each room once, for about 130 ticks; the walk is written for two visits. Five of the eight rooms never got as far as the "reached the hunter" line. Very likely the same cause, but not proven here.

Both would go away if the walk skipped the rooms and the throne check in a run that is only about chests.

## Pictures
All 40 were looked at (they are named `hc-loot-*.png`), then 17 more taken for four chests that were not clear.

- **23 of 26 chest pictures:** the chest stands on the floor, in its corner or niche, not in furniture. `rare01`, `rare02` and `rare04` are very dark; the chest is only just visible, but free.
- **The other three showed no chest, and `hoard03` had something in front of it.** Taken again without the walk, from several sides:

| Chest | What was wrong with the picture | What the new ones show |
|---|---|---|
| `hoard02`, globe room | the camera looked at a pillar | at the end of a niche between bookshelves, free floor in front |
| `hoard13`, music room | probably the walk moved the hunter | in the corner beside the lecterns, free in front |
| `stash09`, midwife | the camera looked at a dark wall | in the corner beside the bed, free in front, very dark |
| `hoard03`, reading bay | a hanging lantern right before the camera | in its niche under the window, free from both sides |

Only a sample of the new chests has pictures: all 14 hoards, 5 of the 7 new rare ones and 7 of the 26 stashes; none of the 18 new military, medical, research and common ones. Those without a picture are proven by the walk's line alone.

![globe room](2026-12-24-t5-citadel-chests/hc-again-hoard02-near.jpg)
![reading bay](2026-12-24-t5-citadel-chests/hc-again-hoard03-left.jpg)
![music room](2026-12-24-t5-citadel-chests/hc-again-hoard13-first.jpg)
![midwife](2026-12-24-t5-citadel-chests/hc-again-stash09-north.jpg)

`again-hoard02-near` shows a red chest with a ribbon: Minecraft's own Christmas chest, because of today's date.

## In the log
No error found that comes from our two mods. The first two pictures ran at 16 to 17 fps while the castle was still loading; after that 43 to 118.
