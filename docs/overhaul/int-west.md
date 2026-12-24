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
| Laundry | −36 to −60 | 34 to 42 | Brick vault, copper boiler, sheets on lines, drain | Quiet | |

### Block A, storey 1: treatment
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Treatment bays | −36 to −60 | 14 to 22 | Four low bays, each for one treatment, beside a high aisle | Quiet | |
| Baths | −36 to −60 | 24 to 32 | Raised pool behind four columns, green tile | Guarded | |
| Dispensary | −36 to −60 | 34 to 42 | Drawers to the ceiling, long counter, still, drying herbs | Quiet | −56, 35 |

### Block A, storey 2: surgery
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Operating theatre (landmark) | −36 to −60 | 14 to 32 | Two of the three surgery rooms joined, so it counts as two of the 34. Sunken floor, railed viewing steps on three sides, ring of lamps over the table | Guarded | |
| Instruments | −36 to −60 | 34 to 42 | Copper steriliser, glass case, gowns on pegs | Quiet | −59, 35 |

### Block A, storey 3: the long ward
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Long ward | −36 to −60 | 14 to 22 | Bare iron frames, holed plaster, one bed still made | Guarded | |
| Watch room | −36 to −60 | 24 to 32 | A desk behind glass facing three cells: a child's, a scratched one, one opened from the inside | Quiet | |
| Belongings | −36 to −60 | 34 to 42 | Shelves of what nobody came back for, a candle for each name | Quiet | −58, 35 |

### Block B, storey 0: consulting rooms
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| Examination | −36 to −53 | 47 to 56 | Copper balance on the wall, painted chart of the body | Guarded | |
| Sight room | −55 to −72 | 47 to 56 | Dark walls, white letter board, marks to stand on | Quiet | −68, 55 |
| Bone-setter | −36 to −53 | 58 to 67 | Traction frame, crutches, plaster tubs, a skeleton on its stand | Quiet | |
| Consulting room | −55 to −72 | 58 to 67 | Books, carpet, hearth, desk before the bay | Guarded | |
| Leech room | −36 to −53 | 69 to 78 | Tanks of dark water, two reclining chairs with basins | Quiet | |
| Midwife | −55 to −72 | 69 to 78 | Painted sky, two cradles, hearth; the warmest room here | Quiet | |

### Block B, storey 1: people who stayed
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| The soldier | −36 to −53 | 47 to 56 | Walking rails, straw man, his campaign painted on the wall | Guarded | |
| The painter | −55 to −72 | 47 to 56 | North light, an unfinished canvas on the easel, pictures on every wall | Quiet | |
| The gardener | −36 to −53 | 58 to 67 | Asked for one plant; the path between the doors is what is left of the floor | Quiet | |
| The scholar | −55 to −72 | 58 to 67 | Drifts of books, pages on the floor, a ladder | Guarded | |
| The family | −36 to −53 | 69 to 78 | A big bed and a small one, table for four, patchwork | Quiet | −50, 69 |
| The sailor | −55 to −72 | 69 to 78 | Ship's ribs, a half-built hull, a hammock, the leak he complained of | Quiet | −70, 70 |

### Block B, storey 2: the noble suites
| Room | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|
| The vigil | −36 to −53 | 47 to 56 | Two rows of chairs turned to the duchess's door, grey hangings, wreaths | Quiet | |
| The duchess | −55 to −72 | 47 to 56 | Pale walls, gold, canopied bed; kept exactly as it was | Quiet | −68, 55 |
| Fallen suite | −36 to −53 | 58 to 67 | The ceiling came down on it; a bed's end shows under the stone | Guarded | |
| The general | −55 to −72 | 58 to 67 | A bier for a bed, red banners, the last campaign on a table | Guarded | |
| The bound guest | −36 to −53 | 69 to 78 | An iron room inside the room, four chains, a keeper's ledger | Quiet | |
| Last rites | −55 to −72 | 69 to 78 | Narrow altar, rows of candles, coffins made to measure | Quiet | |

### Block C
| Room | Storey | x | z | What it is | Use | Chest |
|---|---|---|---|---|---|---|
| Kitchen (landmark) | 0 | −36 to −62 | 83 to 92 | Hearth wide enough for an ox, pantry behind slats, hatch to the hall | Guarded | −62, 89 |
| Dining hall (landmark) | 0 | −36 to −62 | 94 to 104 | Hammer beams, one table left mid-meal, the other thrown over as a barricade | Guarded | |
| Ambassador | 1 | −36 to −62 | 83 to 92 | Red and gold, four-poster, hearth, table for two | Guarded | −58, 84 |
| Visiting physician | 1 | −36 to −62 | 94 to 104 | Built round the tower, a curved wall of books | Quiet | |

The round corner tower takes the south-west end of both southern rooms.

### Corridors (x −31 to −34)
| Block | Storey 0 | Storey 1 | Storey 2 | Storey 3 |
|---|---|---|---|---|
| A | Pale vaults, coloured lines to triage | Green tile and pale floor | Cold stone | Bare boards, cobwebs, holes in the plaster |
| B | Panelling and a plain runner | Carpeted, the guests' own things by their doors | Hung with black cloth | |
| C | Stone kitchen passage | Red guest passage | | |

## Choices to change if you disagree
- **13 guarded rooms**, 21 quiet. Rooms divided by curtains, cells or bays are all quiet.
- **Nine chests**, placed where someone would have kept something. No chest in a landmark room except the pantry.
- **Light:** white hooded lamps in medical rooms, lanterns and hearths where people lived, blue-green lanterns only where things went wrong. No glowing floors, no purple.
- **All doors stand open**, the watch-room cells too.
- **Damage** is only in the long ward, watch room and storey-3 corridor (abandoned), the fallen suite (its ceiling) and the sailor's boards (his leak).
- **People, not monsters, explain the horror.** No gore. The worst rooms are the tidy ones.

## A flaw in the shell, worked round
The stairs in block A cross the middle door of storeys 2 and 3: on storey 2 it opens on the stair's solid side, on storey 3 over the stair shaft. Moving the stairs is not mine to do. On storey 2 the theatre joins the two rooms and is entered by the north door, with the middle one walled up inside. On storey 3 the watch room has its own doorway from the long ward. East block D has the same flaw.

## Tested
- **Two seeds, one castle:** seeds 1 and 2 give the same checksum at all five castle sites (`citadel-nw` 91e038a2d596c56c, `citadel-sw` 3a6478732ce1dd27; the west wing lies in these two).
- **Walking:** a search over the drawn blocks, from the corridor, reaches every open floor cell but three (two on B storey 2, one on C storey 1), which are corners shut in behind furniture.
- **Stairs:** foot and head of block A's three flights are clear. The only thing over a step is the thin rail at the shaft's edge.
- **Chests:** all nine can be reached and opened.
- **Guarded rooms:** clear cells, 4 high, in the best 7 by 7 square (of 49): ward 43, baths 45, theatre 49, long ward 47, examination 49, consulting 49, soldier 49, scholar 49, fallen suite 49, general 46, kitchen 48, dining hall 45, ambassador 48.
- **Pictures:** every room and corridor looked at in the offline preview, then 67 pictures of the finished code in the real game (Hollow Crown alone, no shaders), covering every room and corridor. Block B storey 2 is the darkest part, on purpose.

## Not tested
- Fights: whether the pack's monsters move well in these rooms.
- The whole pack with shaders.
- Nobody has walked it by hand. The walking and stairs results come from a program reading the blocks.

## For the lead
- The window recesses in the shell are still purple brick, in the west wing too. Purple is meant for the research wing only, and that code is not mine.
