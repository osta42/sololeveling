# Health bars over creatures

Asked for by the owner on 2026-12-27: "okay another thing i want to do is have a system health bar system aswell for ranged players to see healthbars". Branch `claude/health-bars`, Solo Leveling 2.83.0, from `mc-1.21.1` (2.82.5). Every choice below is a default the owner may change. Not installed without a yes.

## What there was
- **The target frame** at the top of the screen: name, level, rank, health, posture, affixes, but only for what stands within a sword's reach.
- **Level plates** over creatures, up to 24 blocks, without health.
- **Boss bars.** So an archer or a mage saw no health at all beyond a few blocks.
- **Other mods of the pack** (looked through on 2026-12-27): Jade could show a creature's health, but its creature display is off in the pack (`config/jade/jade.json`, `displayEntities: false`). The boss mods' own bars are already taken over by ours. Nothing else draws one, so nothing had to be switched off.

## What a hunter sees
- **The creature aimed at** has the whole bar over its head: name, level, rank letter, health with its numbers, posture (gold) and affixes. It stays 2.5 seconds after the aim has left it, or goes to the next creature at once.
- **Every creature that was wounded in the last 6 seconds,** by anybody, has a small bar: level, rank, health.
- What was just lost shows pale for a moment and then runs out; the frame lights up at a hit and is gold while the creature is staggered.
- A bar keeps the same size at any distance. It is drawn on the HUD like the party's marks, on whole pixels, so letters stay sharp and shaders and darkness do not touch it.

## Choices
| Point | Default | Where |
|---|---|---|
| Who sees them | Every hunter, whatever they hold. Close up the target frame does the work as before | |
| How far | Up to 128 blocks, fading from 112. The game itself stops drawing an ordinary monster at about 67 blocks (big ones later) with "Entity Distance" at 100%; a creature that is not drawn has no bar | `MobBars.RANGE`, `FADE` |
| Which creatures, when aimed at | All that have a level or fight, and angry peaceful ones. Not quiet animals, not somebody's pet, and **not a creature of a gate or floor that still lies in wait**, so a bar gives no ambush away | `MobBars.fights` |
| Which creatures, when wounded | All but hunters (friends have the head bar) and armour stands | |
| One creature, one bar | None over a creature with a boss bar, none over the one in the target frame; the level plate goes while a bar is there. A boss whose own bar is not on the screen is treated like any creature | `MobBars.may` |
| Walls | No bar through walls, leaves count as a wall, glass and grass do not; none for the invisible | |
| Arrows fall | With a bow, crossbow or spear in the hand, aiming above a far creature still means it, as high as a full shot falls on the way | `MobBars.drop` |
| The crosshair | No bar covers it: the whole bar steps up, small ones step aside and go a little faint | `MobBars.inTheWay` |
| Many creatures | 12 bars at most, the aimed one first, then the nearest creatures. They move apart and keep off the crosshair and the party's marks; a small one that finds no room close to its creature is left out, so a crowd has no tower of bars over it | `MobBars.MOST`, `STRAY` |
| Settings | Hunter Board (H), SETTINGS: "Enemy health bars" on or off, "Size of the enemy bars" small, normal or large. Kept for each player in `config/solo_leveling-marks.toml` (`enemies.bars`, `enemies.size`) | `MarkSettings` |

The settings page has a line more, so its explanations are one line each now.

## Several players
Each game draws its own bars from what it knows of a creature. Health, most health and level are values the game itself sends to every player who has the creature loaded, so nothing new goes over the network and a bar is right for everybody, on a server too. A wound by one hunter shows on the other's screen as well.

## For later, if the owner wants it
Monsters beyond about 67 blocks are not drawn by the game at all. Video settings, "Entity Distance" at 150%, brings that to about 100 blocks and costs some frames. Not changed.

## Tests
- `client/BarShots`: pictures `run/client/screenshots/sl-bars-*.png` at 9, 26, 60 and 100 blocks, by day, by night, on snow, at GUI scale 2 and 3, and the checks beside them. Alone: `runSelftestClient -Ponly=bars`; otherwise at the end of the client self-test.
- Two connected players: `bash tools/party-trial.sh bars`.

**Results, 2026-12-27 on eddiespc, on 2.82.5:** bar test 33 passed, client self-test 486, server self-test (`-Pgates=none`) 1204, none failed. With 80 wounded creatures in sight the bars take 0.5 ms a frame. All distances, night and snow looked at in pictures.

**Not run yet:** the two connected players (compiled only) and a look with shaders in the whole pack. Both need more memory than there is while the owner plays.
