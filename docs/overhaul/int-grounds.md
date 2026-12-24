# Citadel interior: the grounds

Gatehouse, south range, the two blocks behind the keep, stair hall, side arms, bays, the nine rooms at the top of the winding stairs, the glass garden's inside and the courtyard.

Code: `GateRooms.java`, `RearRooms.java`, `ArmRooms.java` (new: stair hall and arms), `TowerRooms.java`, `GardenRooms.java`, `Courtyard.java`, `GroundsKit.java` (new: shaped blocks, drawn floor plans, vaults, beams, fence joining).

Bounds are x and z in the castle's own coordinates. The ground floor lies at y 120 and each storey is 10 higher; in the stair hall and arms the floors are at 120, 144, 168, 176 and 184. "Clear" is the biggest open floor measured in the finished room, 4 high, as size and north-west corner.

**Guarded: 10** (the grounds may have 12). **Chests: 24**, the nine at the top of the stairs, three from the first round and the twelve below.

## Shell files

- `CitadelTowers.java` and `GlassHouse.java` were changed with the lead's OK, in one commit (795bdf8): stair-top rooms may fill 13 blocks up, and the garden's inside is drawn for its full height.
- `CitadelKeep.java`: the lead applied the line that joins the library arms' book galleries (y 152 and 160) to the keep's.

## Gatehouse: x -8 to 8, z 106 to 122

| Floor | Room | Focus | Use | Chest (x, y, z) |
|---|---|---|---|---|
| 1 | Gate passage | A ribbed vault with three murder holes | Guarded, clear 11 by 9 at -5, 112 | |
| 2 | **Guard hall** (landmark) | Hammer beams, the great hearth, the portcullis windlass | Guarded, clear 11 by 12 at -5, 109 | 8, 131, 109 |
| 3 | Captain's loft | Bed and desk under the roof | Quiet | |

## South range: x -25 to 25, z 100 to 108

| Floor | x | Room | Focus | Use |
|---|---|---|---|---|
| 1 | -25 to -11 | Arms store | Caged weapon racks | Guarded, clear 12 by 7 at -22, 101 |
| 1 | -10 to 10 | Entry bay | The way from gate to court | Quiet |
| 1 | 11 to 25 | Toll office | Counter and shelves | Quiet |
| 2 | -25 to -11 | Barracks | Rows of beds | Quiet |
| 2 | -10 to 10 | Watch walk | A long firing gallery | Quiet |
| 2 | 11 to 25 | Quartermaster's workshop | Looms, grindstones, mending | Guarded, clear 14 by 7 at 11, 101 |

## Behind the keep, north-west: x -48 to -30, z -38 to -14

| Floor | Room | Focus | Use | Chest |
|---|---|---|---|---|
| 1 | Hall of petitions | The judges' dais under a canopy | Guarded, clear 10 by 8 at -40, -22 | |
| 2 | Personnel records | Stacks and a clerk's desk | Quiet | |
| 3 | War room | The model of the valley on its table | Guarded, clear 7 by 10 at -37, -24 | |
| 4 | Cabinet of relics | Things on plinths, tiled floor | Quiet | |
| 5 | Sealed council | The ring table under a copper crown | Guarded, clear 8 by 7 at -47, -22 | -33, 161, -38 |

## Behind the keep, north-east: x 30 to 48, z -36 to -14

| Floor | Room | Focus | Use |
|---|---|---|---|
| 1 | Medical registry | The counter and drawers | Guarded, clear 11 by 15 at 31, -29 |
| 2 | Four senior researchers' offices | One aisle, four different desks | Quiet |
| 3 | Restricted records | Barred stacks | Quiet |
| 4 | The inquest | Seats round a table for the dead | Guarded, clear 8 by 7 at 31, -30 |

## Stair hall and side arms

Stair hall: x -11 to 11, z 24 to 42, statues along a cross vault; the founders' gallery over it at y 144. Quiet. The arms are x 28 to 40 on both sides, z -9 to 9.

| y | West arm | East arm |
|---|---|---|
| 120 | Healer's shrine, a tall statue and candles; quiet | Great balance; guarded, clear 7 by 17 at 28, -8 |
| 144 | Globe room, two book galleries; quiet | Reading bay with a fallen press, two book galleries; quiet |
| 168 | Solar; quiet | Bath house, tiled; quiet |
| 176 | Parlour; quiet | Music room; quiet |
| 184 | Reliquary, tiled, cold lamps; quiet | Vestry; quiet |

## Bays (all quiet)

West, x -78 to -77, z 56 to 66: nurses' wash bench, then convalescents' window seat. East, x 77 to 78, z 54 to 64: weighing bay, then specimen sill.

## Rooms at the top of the winding stairs (all quiet, one chest each)

| Tower (x, z) | Floor y | Room | Focus | Chest (x, y, z) |
|---|---|---|---|---|
| -17, -17 | 225 | Relic shrine | A crystal on the stair's newel, candles | -21, 226, -15 |
| 17, -17 | 221 | Still room | Copper column, cauldrons, jars | 19, 222, -13 |
| -17, 17 | 219 | Armoury | Anvils, spears, targets | -21, 220, 19 |
| 17, 17 | 217 | Map room | Charts, books, an inlaid ceiling | 21, 218, 15 |
| -46, -44 | 221 | Observatory | The great telescope, planets on chains | -54, 222, -44 |
| 44, -38 | 201 | Rookery | Nest boxes, perches, hay | 39, 202, -41 |
| -58, 108 | 181 | Herb loft | A tree grown up into the spire | -53, 182, 116 |
| -14, 120 | 151 | Signal post | A lit brazier, signal cloth | -14, 152, 126 |
| 14, 120 | 151 | Engine loft | A bolt thrower on its carriage | 18, 152, 116 |

## Glass garden (landmark): middle 70, 104, 11 blocks out

The old tree in a broken basin, four beds, hanging baskets, creepers. Quiet. Chest at 65, 121, 110.

## Courtyard (landmark): x -27 to 27, z 12 to 97

- The Paladin's ground, 9 blocks out from 0, 58, is bare paving, and the road from the gate to the keep is open. Biggest clear square: 13 by 13.
- Cloister on three sides with pointed openings; one bay of the west walk has fallen in.
- Fountain with a hooded figure at 0, 71.
- North-west physic beds, north-east apple court, south-west wild quarter, south-east resting court.
- West yard: well and wash place. East yard: the healers' graves, one opened.

## Choices

- Warm lamps everywhere; cold ones only in the reliquary. No purple light in any of these rooms. Purple cloth is kept to a few banners.
- The side arms have a screen at x 28 with doorways at z 4 to 6 on both sides of the middle, on y 168, 176 and 184.
- Tiled or flagged floors in the guard hall, relics, bath house and reliquary.

## Tested

- Pictures of every room in the real game (small test game, not the whole pack) and drawn with `room-preview.sh` and judged; the weak ones were redone (stair-top rooms, council, shrine, barracks, courtyard).
- Walking, with the new keep: every storey, gallery and arm can be reached from the courtyard, and a player can get to within two blocks of every chest. No chest lid is blocked. Climbing into the stair-top rooms takes one jump at the head of the stair; the stair is the shell's.
- Nothing pokes out of a spire or the glass dome: every added block has the shell over it, and none replaced a block of the shell.
- Nothing in these rooms hangs from thin air (lamps, chains, candles, beds).
- Two seeds: a proof server run with seed 1 and one with seed 2 gave the same checksum for all five castle sites (nw 155cfc3ea8e7303f, ne 7dad2cb833708e3f, sw 4922aebddcecc307, se d28da25d0f3beb4a, south cef4581ff7e14f37), at db58490.

**Not tested:** the whole pack (its look, shaders and monsters in the guarded rooms), and a person walking through in the game.

## Known

- `room-preview.sh sum` printed the same number before and after big changes, so do not rely on it. Use the proof server.

## Floor the walking check could not reach (joined castle, 6afa47e)

`WHOLE=1 bash hollowcrown/tools/room-preview.sh walk` listed 365 floor cells in the keep. Heights are above the castle's ground floor; ± means both sides.

**Cut off by mistake, now open:**

- Library, upper gallery (40): the fallen part of the north gallery had taken the only way into the reading bay at x -7..-5, z -25..-20. A ledge now holds along the ends of the bookcases (z -20 and -19); the hole and the rubble under it stay. `KeepLibrary.room`.
- Chapel (64): the feet of the two south pillars closed the window bays beside the organ (x ±7..±11, z 21..25) and the passage behind it. The row of foot stones at z 20 is gone. `KeepChapel.room`.

**Left as they are; no room among them:**

| Height | Place | What it is |
|---|---|---|
| 0, 24, 32, 40 | ±12, 22..23 | narrow gap inside the wall beside the south stairs |
| 24, 32, 40 | corners by the turrets: ±9..±12, -24..-21 and ±21..±24, ±9..±12 | dead corner behind the bookcases |
| 32 | ±5, 21..25 | ledge on the outer side of a wall, over the open stairwell |
| 48, 56 | ±20..±24, ±10..±12 | sealed space behind the rooms' corner walls |
| 48 / 56 | ±9, -19 / ±9, 19 | one-block gap beside a pillar, behind furniture |
| 56 | -2..2, -46..-45 | behind the hangings at the head of the royal guest's bed |
| 136 | ±3, -4 and ±2, -3 | lip of the stair opening |

After the two fixes 288 cells are left, all in the table. The two vault chests need the lift. The 18 changed blocks are all inside the keep's rooms, so the outline is the same (`render-citadel.sh diff`). Checked with the drawn tools only, not in the game; the two-seed proof was not run again.

## Twelve more chests (2026-12-23)

The owner found 39 chests in the Citadel too few. These bring it to 51. Each stands in a room that had none; none touches another chest. The nine stair-top rooms and the garden already had one each and keep it. The kind is what the room deserves; `CitadelLoot` decides.

| x, y, z | Room | How it is found | Kind |
|---|---|---|---|
| -21, 121, 108 | Arms store (guarded) | In plain sight, in a niche between the racks | military |
| 24, 131, 100 | Quartermaster's workshop (guarded) | In plain sight, in the corner past the looms | military |
| -40, 141, -14 | War room (guarded) | In plain sight, between the two map cabinets | military |
| 39, 151, -14 | The inquest (guarded) | In plain sight, at the end of the aisle through the benches | medical |
| -17, 131, 108 | Barracks | By a bed, where the other beds have a barrel | common |
| -6, 141, 115 | Captain's loft | Behind the screen, on the lookout's side | military |
| -35, 151, -37 | Cabinet of relics | Behind the lamp pillar by the north wall | rare |
| 32, 141, -15 | Restricted records | In the forced cage, round the end of the fallen books | research |
| 31, 177, 9 | Music room | In plain sight, between the jukebox and the bookcase | common |
| -37, 185, 0 | Reliquary | On the window side of the tomb | rare |
| 18, 120, 39 | Courtyard, east yard | Sunk in the opened grave, its lid level with the ground | medical |
| -27, 121, 81 | Courtyard, west walk | At the wall, behind the roof that fell in; seen from the north | common |

`CitadelLoot.kind` goes by place and does not know these yet: the war room, inquest, relics, restricted records, reliquary and grave fall under its "common" or a wider rule.

**Checked:** the walk reaches all twelve and no lid is blocked; drawn pictures of each (`gch-...` in `citadel-views.txt`); both mods compile; the outline is unchanged. The guarded rooms' open floor (`open` in `CitadelHostiles`) is untouched. Not looked at in the game.

### Quiet rooms that could take a fight

Measured in the finished rooms, 4 high, nothing on the floor thicker than a carpet:

| Room | y | Clear floor | From (x, z) |
|---|---|---|---|
| Captain's loft | 141 | 7 by 7 | -1, 107 |
| Cabinet of relics | 151 | 10 by 7 | -44, -21 |
| Restricted records | 141 | 7 by 10 | 35, -29 |
| Stair hall | 121 | 7 by 15 | -3, 28 |
| Solar (west arm) | 169 | 8 by 9 | -36, -1 |
| Music room (east arm) | 177 | 8 by 10 | 29, -2 |
| Courtyard, physic beds | 121 | 12 by 11 | -22, 49 |
| Courtyard, wild quarter | 121 | 8 by 9 | -19, 84 |
| Courtyard, resting court | 121 | 7 by 7 | 10, 75 |
| Courtyard, west yard | 121 | 10 by 9 | -25, 26 |

Best picks: the cabinet of relics and the restricted records (each now holds a good chest), then the music room and the solar. The stair hall is the main way into the keep, and the courtyard quarters lie beside the Paladin's ground, so a fight there could run into his. One row short: personnel records (6 by 7), senior offices (6 by 15), healer's shrine (6 by 17).

### Areas kept clear for new guarded rooms

The lead's areas (x, z): restricted records 35, -31 to 41, -16; cabinet of relics -46, -33 to -36, -29; music room 30, -1 to 38, 7. No chest stands in them. Furniture that was there before:

- Restricted records: the barred front of the forced cage at x 36, z -19 to -16 (its gate gap at -17), and one block of the stair landing at 40, -31. Free of both: 35, -30 to 41, -20.
- Music room: the corner of the long table at x 37 and 38, z 0 and 1, and a chair at each side of it (38, -1 and 38, 2). Free: 30, -1 to 36, 7.
- Cabinet of relics: nothing.
