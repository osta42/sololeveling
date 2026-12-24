# ash-under: the five ways down

**State, 2026-12-24: all five pass the walk on the merged land.** Not yet seen in a game.

Code: `WasteUnder` (picks the place, lists the guards), `WasteUnderKit` (digs a hollow, lines every block it touches, joins walls and bars), one class per place. Loot: `loot_table/waste/chests/*.json`, item tags `tags/item/waste/*.json`. Tool: `hollowcrown/tools/under-view.sh` (pictures with the game's light, and the walk).

## What was built
| Place | Seen from outside | Below | Chests |
|---|---|---|---|
| `drowned-stair` (`WasteUnderStair`) | A walled stair well, one tall gate pier, half an arch, graves, a ragged hole | Stair half choked by its fallen vault; landing; flooded nave with a broken causeway and a deep basin under the hole; tomb in the apse; dry bone room | cache on the landing, ruin in the bone room, vault behind the tomb |
| `under-ruin` (`WasteUnderStore`) | The corner of a house over the hollow that took the rest | Cave with a dead camp; a heap of rubble down into a vaulted store with racks, clay jars, a crane and rails; strongroom behind a torn grille | cache in the cave, ruin by the crane, vault in the strongroom |
| `stone-lift` (`WasteUnderLift`) | Two great piers, a broken beam, a stone wheel over a square shaft | Stair round the shaft behind arches with sills; platform jammed halfway; hall with the fallen counterweight and the winch; workshop | ruin on the platform, vault in the hall, cache in the workshop |
| `buried-arch` (`WasteUnderStreet`) | The crown of a town gate in a dune, two rows of merlons | Slide of ash to a buried street: house fronts, dry fountain, shop, an open house of two floors, a small temple | cache and ruin in the house, vault in the temple |
| `rock-crack` (`WasteUnderCrack`) | A dark layered crag split top to foot | The split winds down to a ledge in a cave with a huge skeleton, a pool and a camp; a pale crystal cave beside it | vault under the ribs, cache at the camp, rift in the crystal cave |

## Guards, for `ash-hostiles`
dx, dy, dz of the feet from the site's middle and its ground (`WastePiece.y0`). Also in code: `WasteUnder.GUARDS`.
| Place | Spots |
|---|---|
| `drowned-stair` | -13 -13 -5, -3 -13 -5, 11 -13 -5, 0 -13 11 |
| `under-ruin` | -4 -11 -11, 0 -20 9, 9 -20 3, 9 -20 -8 |
| `stone-lift` | -5 -23 0, -11 -23 -6, -9 -23 4, -8 -23 13 |
| `buried-arch` | 0 -12 -1, -2 -12 -8, -9 -12 -3, 2 -12 -9 |
| `rock-crack` | 6 -24 4, -8 -24 0, 0 -24 9 |

## Choices made for the owner
- Light is soul lanterns, soul torches, soul fire, glow lichen, sea pickles, pale crystal needles (end rods) and daylight. Change it in each class.
- The crystal cave holds a `rift` chest in place of a `ruin` one.
- Loot stays below the Citadel's: no totems, enchanted apples, netherite ingots, graded or finished gear in these tables. Best here: a few diamonds, one netherite scrap, a level 24 to 30 book, a few plain rank B metals. Boss essences are left out. Solo Leveling still adds its own finds, as to any chest.
- Mod items are in tags marked not required, so the tables still load when a mod is missing.

## What was checked
- Round two, before the last changes, with `ash-land`'s first relief: in `drowned-stair`, `under-ruin`, `stone-lift` and `buried-arch` the walk reached every chest and found a way back from every spot. No water would run.
- `rock-crack` **failed** that walk: no way back up, vault and rift chests not reached, no cache chest placed. The crack's floor and ledge were rewritten since.
- 2026-12-24, merged land: all five clean. `rock-crack`'s mouth had been cut three blocks under the land beside the bank, so one could drop in but not climb out; its first two stretches now run down from the land's own height.
- Every item id in the tables and tags exists in vanilla or the pack's jars. The tables have not been loaded in a game.
- The code compiles.

## Still to test (when the owner allows testing)
1. `under-view.sh` on all five: `rock-crack`'s way back and its three chests first; the other four again.
2. The new light. Before it, `under-ruin` had 292 dark spots of 706 and a mean of 3.3.
3. The two moved guard places (`drowned-stair` 0 -13 11, `stone-lift` -5 -23 0) and all of `rock-crack`'s.
4. The looks of the lift's new colours and wheel, the street's pale plaster, the wider hole over the crypt.
5. The four tables in a game, and the places in a game. No pictures are kept yet: the ones made show the state before these changes.

## For the lead
- Plants must keep off these places (`Waste.near`): on this branch alone a boulder can stand on an entrance. `ash-flora` was adding this.
- The rooms count their depth from `y0`, the openings follow the land. Run the walk again on the merged land.
