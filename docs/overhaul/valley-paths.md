# The valley's paths and camps (session `valley-paths`)

Branch `claude/valley-paths-1888ca`. Steps 6 and 7 of `docs/MEADOW_VALLEY_BRIEF.md`, on top of `valley-land` (e89a8da is merged in).

## What was built
- **Four routes.** Outside 376 blocks they keep their winding lines. Inside, each bends round its gate camp's wall and finds its own way to the causeway's foot at 0, 214. North joins west, then west and east join south. No ring, no straight road.
- **Surface.** Earth, coarse dirt and gravel in the valley, turning to cobble, mossy cobble and old brick near the castle. Width varies and grass eats into the edges. Each route has its own mix.
- **Side trails.** 14, wandering a block or two either way, plus a short spur to each gate camp's entrance. They lead to the stone rings, clearings, hilltops and lookouts. Six are half lost in the plants.
- **Wayside pieces.** 12 milestones, 14 lantern posts, 10 signposts (arrows point the true way), 6 lookouts with a seat, 10 small chests. All placed by hand, none evenly spaced.
- **Inner camps.** Built again (they were switched off with the Citadel) and closed at the back, where they used to stand open to the palace wall. The valley's plants grow right up to the wall.
- **Round the mouth camps.** Each route used to end against the back wall of the camp at its valley's mouth. It now goes round the camp as far as the locked land, a few blocks short of the old road there.
- **Mouth camps.** All four had water in their ditches, not only the west one. On the valley's own columns the ditch is now dry: grass, moss, bare earth and fern.

## Where it lives
| File | What |
|---|---|
| `ValleyPaths` | lines, widths and surfaces of routes and trails; the lookouts |
| `ValleyWayside` | milestones, lanterns, signs, seats, chests |
| `loot_table/valley/cache.json` | the chests' loot |
| `CampBuild` | the closed wall, `meadow`, `dryDitch` |
| `Camps.pad`, `Marks` | the circle a camp stands on; the call that places the wayside pieces |

Three one-line edits are in `valley-land`'s files, in commit 317a500: `ValleyPlants` uses `Camps.pad`, the woods in `Valley` thin along the four routes only, and `ValleyFlora.avenue` follows `ValleyPaths.avenue`.

## Choices the owner can change
- Names on the signs: The Downs, The Brow, High Clearing, The Knoll, Standing Stones, The Royal Pass, The Frost Road, The Ember Road, The Verdant Way.
- Loot is modest: bread, arrows, torches, a few iron, gold or emeralds, now and then a golden apple or one diamond. No gear.
- Each inner camp keeps one fallen stretch in its wall, as every camp in the design has. It lies somewhere in the back half.
- The mouth camps stand across the lock line. Their columns on the mountain side keep their water, because locked columns may not change. A low bank separates the wet part from the dry.
- The camp list, ids, places and sizes are unchanged.

## Tools
- `block-check.sh save|compare <file>`: every written block, all camps and the castle included, against an older version, without the game.
- `render-valley.sh <views> <folder> [names]`: draws a place without the game. Plants show as solid boxes.
- `camp-trial.sh "<Solo Leveling jar>"`: takes two camps in a test game with both mods.


## Tested (2026-12-23)
- **Locked land.** Every written block compared with the version before this work, after the last merge of `valley-land`: 2,872,247 locked columns and 35,489 castle columns, 0 different.
- **Water.** 0 of the valley's columns hold water, the crag's foot left out (828 did before).
- **Two seeds.** `runProofServer` with seeds 1 and 2: all 19 sites marked `*` give the same checksum. Falls whole.
- **Game pictures.** 46 views, then 20 of what was redone: routes, trails, all six lookouts, signs, inner and mouth camps. Redone after the first round: routes that ended at a wall, trails that ran too straight, a seat broken over a step, signs on the path.
- **Camp trial, passed on Normal difficulty.** `camp-trial.sh`, Solo Leveling 2.36.0 and Hollow Crown together, at `c700516`. West mouth camp: 19 monsters, none in a wall or in water, killed, secured, waygate lit. Travelled to the inner west camp: 21 monsters, the same result. Travelled back. In both camps a walker finds a way from outside the entrance to the waygate.
- **Does not count: the first pass at the west mouth camp.** That run was on Peaceful, where Minecraft removes most monsters the moment they appear. It fought only 6, and the inner camp then counted as secured with no fight. A second run on Peaceful failed the same way at the mouth camp. The fault was in the test world, not in the camps. The trial now sets Normal itself.
- **After the join.** `6afa47e` (`citadel-interiors`) has the same camp, path, valley and land files as `c700516`, and the same Solo Leveling `Camps.java`, checked by diff. The trial was not run again on the joined code.

## Not verified
- The trial called Solo Leveling's own accept and travel code. Nobody clicked through the question or the camp map, and the monsters were killed by set damage, so how hard the fights are was not tested.
- Only the two western camps were taken. The other six in the valley were seen in pictures only.
- The valley paths were not looked at in the whole pack with shaders, and not walked from end to end by a player.
- The chests were seen in place; none was opened to check its loot.
- Speed was not measured again after the paths went in.
