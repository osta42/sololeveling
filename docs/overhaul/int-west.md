# West wing (healing): what was built

Session `int-west`, branch `claude/int-west-08040e`, December 2026. `docs/OVERHAUL-RULES.md` outranks this page.

34 rooms and nine corridors in blocks A, B and C, each drawn one by one. The bottom is an ordinary, busy hospital. Going up and going south there are fewer people and worse reasons for the rooms.

## How it is built
Each storey of each block is drawn once on a sheet in memory (`HealingCanvas`) and generation reads single blocks from it. The result depends on position only, so chunk edges match. Nothing here looks at the world or the seed.

| File | Holds |
|---|---|
| `HealingRooms` | Entry points, partitions, doorways, floors, the sheet store |
| `HealingCanvas` | The sheet and the drawing helpers (vaults, arches, hearths, beds, lamps, joining of walls, panes and stairs) |
| `HealingWards` | Block A |
| `HealingSuites` | Block B |
| `HealingTable` | Block C |
| `HealingCorridors` | The nine corridors and the stair shafts |

## Rooms
Bounds are the inside of the room: x from east to west, z from north to south. Floor block at y 120 on storey 0, then 130, 140 and 150. "Guarded" is the room my floor plan leaves clear for monsters; `CitadelHostiles` decides what stands there.

### Block A, storey 0: arrivals
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Infirmary ward (landmark) | −36 to −60 | 14 to 22 | Beds in niches under arches, stove in the middle, mosaic floor in the open bay | Guarded | |
| Triage | −36 to −60 | 24 to 32 | Three coloured lines in the floor lead to three cots of the same colours | Quiet | |
| Laundry | −36 to −60 | 34 to 42 | Brick vault, copper boiler, sheets on lines, drain | Quiet | −59, 41 |

### Block A, storey 1: treatment
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Treatment bays | −36 to −60 | 14 to 22 | Four low bays, each for one treatment, beside a high aisle | Quiet | |
| Baths | −36 to −60 | 24 to 32 | Raised pool behind four columns, green tile | Guarded | −58, 26 |
| Dispensary | −36 to −60 | 34 to 42 | Drawers to the ceiling, long counter, still, drying herbs | Quiet | −56, 35 |

### Block A, storey 2: surgery
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Operating theatre (landmark) | −36 to −60 | 14 to 32 | Two of the three surgery rooms joined, so it counts as two of the 34. Sunken floor, railed viewing steps on three sides, ring of lamps over the table | Guarded | −59, 23 |
| Instruments | −36 to −60 | 34 to 42 | Copper steriliser, glass case, gowns on pegs | Quiet | −59, 35 |

### Block A, storey 3: the long ward
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Long ward | −36 to −60 | 14 to 22 | Bare iron frames, holed plaster, one bed still made | Guarded | −48, 22 |
| Watch room | −36 to −60 | 24 to 32 | A desk behind glass facing three cells: a child's, a scratched one, one opened from the inside | Quiet | −37, 31 |
| Belongings | −36 to −60 | 34 to 42 | Shelves of what nobody came back for, a candle for each name | Quiet | −58, 35 |

### Block B, storey 0: consulting rooms
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Examination | −36 to −53 | 47 to 56 | Copper balance on the wall, painted chart of the body | Guarded | |
| Sight room | −55 to −72 | 47 to 56 | Dark walls, white letter board, marks to stand on | Quiet | −68, 55 |
| Bone-setter | −36 to −53 | 58 to 67 | Traction frame, crutches, plaster tubs, a skeleton on its stand | Quiet | −47, 58 |
| Consulting room | −55 to −72 | 58 to 67 | Books, carpet, hearth, desk before the bay | Guarded | |
| Leech room | −36 to −53 | 69 to 78 | Tanks of dark water, two reclining chairs with basins | Quiet | −53, 69 |
| Midwife | −55 to −72 | 69 to 78 | Painted sky, two cradles, hearth; the warmest room here | Quiet | |

### Block B, storey 1: people who stayed
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| The soldier | −36 to −53 | 47 to 56 | Walking rails, straw man, his campaign painted on the wall | Guarded | −52, 56 |
| The painter | −55 to −72 | 47 to 56 | North light, an unfinished canvas on the easel, pictures on every wall | Quiet | |
| The gardener | −36 to −53 | 58 to 67 | Asked for one plant; the path between the doors is what is left of the floor | Quiet | −49, 67 |
| The scholar | −55 to −72 | 58 to 67 | Drifts of books, pages on the floor, a ladder | Guarded | |
| The family | −36 to −53 | 69 to 78 | A big bed and a small one, table for four, patchwork | Quiet | −50, 69 |
| The sailor | −55 to −72 | 69 to 78 | Ship's ribs, a half-built hull, a hammock, the leak he complained of | Quiet | −70, 70 |

### Block B, storey 2: the noble suites
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| The vigil | −36 to −53 | 47 to 56 | Two rows of chairs turned to the duchess's door, grey hangings, wreaths | Quiet | |
| The duchess | −55 to −72 | 47 to 56 | Pale walls, gold, canopied bed; kept exactly as it was | Quiet | −68, 55 |
| Fallen suite | −36 to −53 | 58 to 67 | The ceiling came down on it; a bed's end shows under the stone | Guarded | −49, 59 |
| The general | −55 to −72 | 58 to 67 | A bier for a bed, red banners, the last campaign on a table | Guarded | −69, 60 |
| The bound guest | −36 to −53 | 69 to 78 | An iron room inside the room, four chains, a keeper's ledger | Quiet | |
| Last rites | −55 to −72 | 69 to 78 | Narrow altar, rows of candles, coffins made to measure | Quiet | −63, 77 |

### Block C
| Room | Storey | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|---|
| Kitchen (landmark) | 0 | −36 to −62 | 83 to 92 | Hearth wide enough for an ox, pantry behind slats, hatch to the hall | Guarded | −62, 89 |
| Dining hall (landmark) | 0 | −36 to −62 | 94 to 104 | Hammer beams, one table left mid-meal, the other thrown over as a barricade | Guarded | −62, 95 |
| Ambassador | 1 | −36 to −62 | 83 to 92 | Red and gold, four-poster, hearth, table for two | Guarded | −58, 84 |
| Visiting physician | 1 | −36 to −62 | 94 to 104 | Built round the tower, a curved wall of books | Quiet | −47, 94 |

The round corner tower takes the south-west end of both southern rooms.

### Corridors (x −31 to −34)
| Block | Storey 0 | Storey 1 | Storey 2 | Storey 3 |
|---|---|---|---|---|
| A | Pale vaults, coloured lines to triage | Green tile and pale floor | Cold stone | Bare boards, cobwebs, holes in the plaster |
| B | Panelling and a plain runner | Carpeted, the guests' own things by their doors | Hung with black cloth | |
| C | Stone kitchen passage | Red guest passage | | |

## Chests
24 in all, 15 of them new. "Table now" is what `CitadelLoot.kind` gives at that spot today; where it differs from what the chest deserves, it is in bold.

### New, 23 December 2026
| x y z | Room | How it is found | Deserves | Table now |
|---|---|---|---|---|
| −59 121 41 | Laundry | In the gap behind the copper boiler | common | **medical** |
| −58 131 26 | Baths (guarded) | Sunk in the pool under the lilies, behind the last column. The chest is waterlogged | medical | medical |
| −59 143 23 | Operating theatre (guarded) | Plain sight: on the top tier opposite the door, up the steps | rare | **medical** |
| −48 151 22 | Long ward (guarded) | Behind the torn linen screen | medical | **common** |
| −37 151 31 | Watch room | In the child's cell, behind the toy box | common | common |
| −34 151 14 | Block A, storey 3 corridor | Dead north end, behind a cot frame stood on its side | common | common |
| −47 121 58 | Bone-setter | Plain sight: at the feet of the skeleton | medical | medical |
| −53 121 69 | Leech room | Round the far end of the tanks | medical | medical |
| −52 131 56 | The soldier (guarded) | Behind the hay bales | military | **common** |
| −49 132 67 | The gardener | Dug in behind the tree. Hidden from the front door, open on the far side | common | common |
| −49 143 59 | Fallen suite (guarded) | Plain sight: on top of the rubble, a short climb | rare | **common** |
| −69 141 60 | The general (guarded) | Plain sight: at the foot of the bier | military | **common** |
| −63 141 77 | Last rites | Inside the open coffin | rare | **common** |
| −62 121 95 | Dining hall (guarded) | Beyond the barricade, under the west window | common | common |
| −47 131 94 | Visiting physician | Plain sight: among the travelling trunks | medical | **common** |

### From the rebuild
| x y z | Room | Deserves | Table now |
|---|---|---|---|
| −56 131 35 | Dispensary | medical | medical |
| −59 141 35 | Instruments | medical | medical |
| −58 151 35 | Belongings | common | common |
| −68 121 55 | Sight room | medical | medical |
| −50 131 69 | The family | common | common |
| −70 132 70 | The sailor | common | common |
| −68 141 55 | The duchess | rare | **common** |
| −62 121 89 | Kitchen (guarded) | common | common |
| −58 131 84 | Ambassador (guarded) | rare | **common** |

## Quiet rooms that could take a fight
For the enemies session. The square is the best 7 by 7 with 4 blocks of air, as x z to x z. The count is how many of its 49 cells are clear. The west wing has three section ids left (13 to 15).

**Kept clear for new fights** (lead, 23 December): bone-setter −52 60 to −37 64, leech room −52 72 to −37 75, visiting physician −49 96 to −37 101. No chest or furniture stands in them, only the physician's carpet; the corner cell −49 101 is the round tower's own wall.

| Room | Floor above ground | Best square | Clear | Advice |
|---|---|---|---|---|
| Laundry | 0 | −52 34 to −46 40 | 49 | Good: long, open, now holds a chest |
| Belongings | 30 | −56 35 to −50 41 | 49 | Good, though the clerk's table stands beside it |
| Bone-setter | 0 | −53 59 to −47 65 | 49 | Good, but it is the way through to the consulting room, itself guarded |
| Visiting physician | 10 | −48 95 to −42 101 | 49 | Good: puts a fight on the way to the round tower |
| Sight room | 0 | −71 48 to −65 54 | 49 | Possible |
| Bound guest | 20 | −42 71 to −36 77 | 47 | Best story: something got out of the cage |
| Vigil | 20 | −49 49 to −43 55 | 47 | Possible, among the chairs |
| Triage | 0 | −42 25 to −36 31 | 47 | Possible, but only the low waiting end is open |
| Sailor | 10 | −72 71 to −66 77 | 47 | Possible, small |
| Duchess | 20 | −62 49 to −56 55 | 48 | Fits, but better left untouched: the room is about nothing being out of place |
| Midwife, family | 0, 10 | −62 71 to −56 77; −51 70 to −45 76 | 49, 47 | Fit, but better quiet: the wing needs its two warm rooms |

Too tight: leech room and last rites (46), instruments (46), painter (45), gardener (44), treatment and dispensary (42), watch room (40).

If I had three to give: the bound guest, the laundry and the visiting physician.

## Choices to change if you disagree
- **13 guarded rooms**, 21 quiet. Rooms divided by curtains, cells or bays are all quiet.
- **24 chests**: nine from the rebuild and 15 added on 23 December 2026 when the owner asked for more. Five of the new ones stand in plain sight, ten are found by looking. See "Chests" above.
- **Light:** white hooded lamps in medical rooms, lanterns and hearths where people lived, blue-green lanterns only where things went wrong. No glowing floors, no purple.
- **All doors stand open**, the watch-room cells too.
- **Damage** is only in the long ward, watch room and storey-3 corridor (abandoned), the fallen suite (its ceiling) and the sailor's boards (his leak).
- **People, not monsters, explain the horror.** No gore. The worst rooms are the tidy ones.

## A flaw in the shell, worked round
The stairs in block A cross the middle door of storeys 2 and 3: on storey 2 it opens on the stair's solid side, on storey 3 over the stair shaft. Moving the stairs is not mine to do. On storey 2 the theatre joins the two rooms and is entered by the north door, with the middle one walled up inside. On storey 3 the watch room has its own doorway from the long ward. East block D has the same flaw.

## Tested
- **Two seeds, one castle** (before the new chests, which use position only like the rest): seeds 1 and 2 give the same checksum at all five castle sites (`citadel-nw` 91e038a2d596c56c, `citadel-sw` 3a6478732ce1dd27; the west wing lies in these two).
- **Walking:** a search over the drawn blocks, from the corridor, reaches every open floor cell but three (two on B storey 2, one on C storey 1), which are corners shut in behind furniture.
- **Stairs:** foot and head of block A's three flights are clear. The only thing over a step is the thin rail at the shaft's edge.
- **Guarded rooms:** clear cells, 4 high, in the best 7 by 7 square (of 49): ward 43, baths 45, theatre 49, long ward 47, examination 49, consulting 49, soldier 49, scholar 49, fallen suite 49, general 46, kitchen 48, dining hall 45, ambassador 48.
- **Pictures:** every room and corridor looked at in the offline preview, then 67 pictures of the finished code in the real game (Hollow Crown alone, no shaders), covering every room and corridor. Block B storey 2 is the darkest part, on purpose.
- **New chests (23 December):** checked without starting the game. Both mods compile. In the whole castle 17 blocks changed: 15 chests, and two of earth and plants beside the gardener's. All 24 chests can be walked to, clicked from a standing place, and have a free lid; none stands beside another. The clear floor of all 13 guarded rooms is the same as before. Each new chest was looked at in the offline pictures.

## Not tested
- The new chests in the running game, the waterlogged one in the baths above all (Lootr replaces chests with its own).
- Fights: whether the pack's monsters move well in these rooms.
- The whole pack with shaders.
- Nobody has walked it by hand. The walking and stairs results come from a program reading the blocks.

## For the lead
- The window recesses in the shell are still purple brick, in the west wing too. Purple is meant for the research wing only, and that code is not mine.
