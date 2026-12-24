# Citadel interior: the east (research) wing

The wing is 34 rooms in three blocks, and a corridor five wide on every storey. It gets darker as you climb: offices, stores and herbs on the ground, laboratories above them, restricted and forbidden work on the third storey, and the head researcher's own rooms at the top.

Code: `ResearchRooms.java` (which room stands where, walls, floors, corridors), `ResearchGround.java`, `ResearchLabs.java`, `ResearchUpper.java` (one method per room), `ResearchKit.java` (ceilings, lamps, shelves, hearths and other shared pieces).

Bounds are x and z in the castle's own coordinates. Floors stand at y 120, 130, 140 and 150; every room is nine blocks high inside. "Clear" is the open floor a guarded room keeps, counted from the room's north-west corner (u east, v south).

## Block D (north): x 36 to 60

| Floor | z | Room | Focus | Use | Chest (x, y, z) |
|---|---|---|---|---|---|
| 1 | 14 to 22 | Reception | The counter and the notice board | Guarded, clear u 3 to 14 | |
| 1 | 24 to 32 | Waiting hall | A plastered vault and one fire still lit | Quiet | |
| 1 | 34 to 42 | Records office | Stacks from both walls, the registrar's desk | Quiet | 59, 121, 41 |
| 2 | 14 to 22 | Still house | Three copper stills on one pipe | Quiet | |
| 2 | 24 to 32 | **Great laboratory** | The glass vessel, lit violet | Guarded, clear u 3 to 14, v 1 to 7 | |
| 2 | 34 to 42 | Potion gallery | The burst experiment, crystal growing from it | Quiet | 47, 131, 42 |
| 3 | 14 to 22 | Engine room | A riveted boiler with one lit eye | Quiet | |
| 3 | 24 to 32 | Broken cell | Glass and iron torn open from inside | Guarded, clear u 3 to 14, v 1 to 7 | 59, 141, 29 |
| 3 | 34 to 42 | Proving room | A burned firing range | Quiet | |
| 4 | 14 to 22 | Study | The great desk, the hearth, the books | Quiet | 59, 151, 21 |
| 4 | 24 to 32 | Private chamber | The curtained bed, the bath behind a screen | Quiet | |
| 4 | 34 to 42 | The collection | Glass cases, a flying machine overhead | Guarded, clear u 2 to 21, v 1 to 7 | |

## Block E (middle): inner rooms x 36 to 53, outer rooms x 55 to 72

| Floor | Side, z | Room | Focus | Use | Chest (x, y, z) |
|---|---|---|---|---|---|
| 1 | inner, 47 to 56 | Ingredients | A wall of drawers, bundles drying overhead | Quiet | |
| 1 | inner, 58 to 67 | Equipment | Open racks of glass and copper | Quiet | |
| 1 | inner, 69 to 76 | Restricted supplies | The iron cage | Quiet | 51, 121, 69 |
| 1 | outer, 47 to 56 | Cold store | Ice in stone alcoves | Quiet | |
| 1 | outer, 58 to 67 | Loading hall | The hoist | Guarded, clear u 5 to 14, v 1 to 7 | |
| 1 | outer, 69 to 76 | Broken store | A fallen beam; opens on the round turret | Quiet | |
| 2 | inner, 47 to 56 | Magical energy | A copper coil round a charged stone | Quiet | |
| 2 | inner, 58 to 67 | Minerals | A lit geode in the wall | Quiet | |
| 2 | inner, 69 to 76 | Artifacts | One thing on a table under a lens | Quiet | 39, 131, 76 |
| 2 | outer, 47 to 56 | Creature research | A long mounted skeleton | Quiet | |
| 2 | outer, 58 to 67 | Enchantment | The table in a niche of books | Guarded, clear u 5 to 13, v 1 to 7 | |
| 2 | outer, 69 to 76 | Optics | Lenses in line with the turret's brass heavens | Quiet | |
| 3 | inner, 47 to 56 | Threshold | The iron frame everyone was searched under | Quiet | |
| 3 | inner, 58 to 67 | Sealed archive | Books behind iron and chain | Quiet | 37, 141, 59 |
| 3 | inner, 69 to 76 | Last treatment | One bed with straps | Quiet | |
| 3 | outer, 47 to 56 | **Creature containment** | Three cells, the middle one burst outward | Guarded, clear u 1 to 15, v 3 to 9 | |
| 3 | outer, 58 to 67 | The circle | The ring of candles, the wall driven in | Guarded, clear u 5 to 12, v 1 to 8 | |
| 3 | outer, 69 to 76 | Artifact vault | Caged niches; the chained black heart in the turret | Quiet | 66, 141, 71 |

## Block FF (south): x 36 to 58

| Floor | z | Room | Focus | Use | Chest (x, y, z) |
|---|---|---|---|---|---|
| 1 | 81 to 89 | Apothecary | A long counter and a wall of jars | Quiet | |
| 1 | 91 to 100 | Herb room | Plants everywhere, the garden coming in at its door | Guarded, clear u 4 to 18, v 1 to 7 | |
| 2 | 81 to 89 | **Archives** | A timber vault over walls of books | Guarded, clear u 3 to 13, v 1 to 7 | |
| 2 | 91 to 100 | Scriptorium | Copyists' desks at the south windows | Quiet | 54, 131, 91 |

Ten rooms are planned as guarded and 24 as quiet; no fights are placed by this work. The first nine chests are in the tables above; 16 more are listed below. The scriptorium's chest is in a closet with no door on that side: the way in is a gap behind the archives' last stack.

## The 16 chests added on 2026-12-23

The owner asked for more loot. Coordinates are the block's own x y z. "Today" is the kind `CitadelLoot` gives that spot now, where it differs from what the chest deserves.

| x y z | Room | Where | Deserves | Today |
|---|---|---|---|---|
| 52 121 15 | Reception (guarded) | Hidden behind the counter | common | |
| 51 121 83 | Apothecary | Hidden under the back of the counter | medical | research |
| 58 121 94 | Herb room (guarded) | In the open, in the east bench | medical | research |
| 60 131 29 | Great laboratory (guarded) | In the end bench, behind the vessel | research | |
| 67 132 47 | Creature research | On a shelf among the specimen jars | research | |
| 53 131 82 | Archives (guarded) | Hidden at the dead end between two stacks | research | |
| 64 131 86 | Turret, second storey | Hidden in a gap in the bookshelves | research | common |
| 49 141 16 | Engine room | Hidden under the boiler | common | research |
| 50 142 47 | Threshold | In the one open locker | military | research |
| 64 141 48 | Creature containment (guarded) | In the open, in the burst cell | rare | research |
| 49 141 69 | Last treatment | Hidden behind the screen | medical | research |
| 48 151 24 | Private chamber | In the wardrobe with a missing door | common | research |
| 60 151 38 | The collection (guarded) | In the open, at the end of the carpet | rare | research |
| 63 121 47 | Cold store (fight planned) | Between the blocks of ice, north wall | medical | research |
| 47 131 47 | Magical energy, the charged stone (fight planned) | In the corner beside the coil | research | |
| 53 141 41 | Proving room (fight planned) | Hidden behind the far shield | military | research |

None stands inside a guarded room's open part, beside another chest, or under a block that would keep it shut.

## Quiet rooms that could take a fight

Measured: at least 7 by 7 clear and 4 high. The square may start right at the door.

| Room | Floor y | Clear square (x, z) | Chest in the room |
|---|---|---|---|
| Waiting hall | 120 | 36 to 42, 25 to 31 | none |
| Cold store | 120 | 55 to 61, 49 to 55 | none |
| Potion gallery | 130 | 45 to 52, 34 to 41 | 47 131 42 |
| Minerals | 130 | 42 to 48, 60 to 66 | none |
| Threshold | 140 | 36 to 43, 48 to 55 | 50 142 47 |

Every other quiet room is 6 by 6 or less.

The lead has since planned four fights, and these areas stay free of chests and furniture (x, z, floor y): cold store 56 to 71, 50 to 54, y 120; charged stone 37 to 52, 51 to 54, y 130; threshold 37 to 52, 49 to 54, y 140; proving room 46 to 56, 35 to 39, y 140. Still inside them: two posts of the threshold's iron frame at 45 49 and 45 54, and in the proving room carpet and half-high slabs. The threshold's chest, 50 142 47, is outside its area.

## Corridors and turret

- Corridors (x 30 to 34): a different ceiling, floor and wall dressing on each storey. Timber beams and grey carpet, then copper ribs and pipes, then black arches and violet candles, then a quiet red-carpeted landing.
- Turret (middle 64, 80): a drying tower for herbs, a brass orrery, and a black stone heart held in chains, one above the other.

## My choices, easy to change

- Violet light is kept for the laboratories, research and forbidden rooms. Reception, stores, apothecary and study are lit by lanterns and fire only.
- The three laboratory rooms on the second storey of D are joined by wide arches, so the landmark reads as one place.
- On D's third storey the middle room's corridor door opened onto the side of the stairs, so the room could not be entered. That door is now barricaded from inside, and the way in is the hole the creature broke through to the proving room.
- On D's fourth storey a small arch joins the study to the private chamber, whose own door has a one-block jump from the stairs.
- The story is told by objects only. Nothing is written on signs or in books.
- Lanterns on brackets stand beside the doors of every room except the circle, which stays dark on purpose. They were added after the first pictures in the game showed the far walls too dark.

## Tested

- Pictures of every room, both ends of most, every corridor storey and all three turret storeys, in the real game without the pack. Weak rooms were redone and pictured again.
- On foot, by the preview tool's walking check: every storey's stairs can be climbed, every room entered and all 25 chests reached (the 16 new ones on 2026-12-23). About a dozen single floor cells behind furniture cannot be stood on.
- Two seeds: all five Citadel checksums are the same on seeds 1 and 2, on the blocks as they were before the 16 new chests (2026-12-23).
- The whole pack with shaders: 33 of the 34 rooms pictured, most from one end only, plus the second storey's corridor and the turret's third storey. The waiting hall was nearly black there; it now has four low lamps and a lantern in each alcove, and was pictured again from the window end. No other room pictured needed more light; the dark ones are dark on purpose.

## Not tested

- The 16 new chests were looked at in the preview tool only, which draws a chest as a plain box. They have not been seen or opened in the game, and the two-seed check was not repeated after them.
- With shaders: the creature research room, the other corridors, and the turret's lower two storeys. They were only pictured without the pack.
- Speed in the pack: the picture runs showed averages of 8 to 98 frames a second, but other games were running on the PC, so those numbers say little.
- Nobody has walked the wing by hand in the game, and no fights have been tried in the guarded rooms.
- Reception's largest clear square is 6 by 6, not 7 by 7, because the papers pinned to the notice board count as blocks.
