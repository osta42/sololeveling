# Inside the keep and the chapel (session `int-keep`)

Positions are x, height, z from the middle of the Citadel: x east, z south, height above the ground floor (add 120 for the game's y). "Out" is the eight-sided distance from the middle.

## Rooms

| Room | Bounds | Floor, height | Purpose and focus | Use | Chests |
|---|---|---|---|---|---|
| Grand hall | out to 25; arms and stair hall are `int-grounds`' | 0, 24 | Compass-rose floor, fan vault, purple royal cloths, fire bowls. A stone king with an empty hood in the apse | boss | boss's |
| Hall apse | x -11..11, z -45..-23 | 0, 24 | The stone king | quiet | none |
| Library | out to 25, galleries at 32 and 40 | 24, 24 | Three storeys of books round an open well, a copper armillary sphere, a ring of lamps; part of the north upper gallery has come down | boss | 1 |
| Closed bay | x 4..8, z -24..-21 | 40, 7 | Hidden behind the shelves; a gap two high at 4, 41, -21 | quiet | in the row above |
| Archive (apse) | x -11..11, z -45..-25 | 24, 24 | Shut off by an iron grille whose gate stands open | quiet | 1 |
| Physicians' common room | x, z -8..8 | 48, 8 | Benches and books round a bare floor | **guarded** | none |
| Chief physician's study | x -8..8, z -17..-10 | 48, 8 | Desk, examination table, bones and jars | quiet | 1 |
| Stillroom and winter garden | x -20..20, z -45..-19 | 48, 8 | Copper still, herb beds under the windows, herbs drying | quiet | none |
| Royal surgeon | x -8..8, z 10..17 | 48, 8 | White table under its lamps, glazed cabinets | quiet | none |
| Recovery room | x -20..20, z 19..25 | 48, 8 | Curtained beds | quiet | none |
| Senior researcher | x 10..24, z -8..-1 | 48, 8 | Blackboards and books | quiet | none |
| Research assistant | x 10..24, z 1..8 | 48, 8 | Things left on the floor, a cot | quiet | none |
| Visiting physician | x -24..-10, z -8..-1 | 48, 8 | Trunks never unpacked, a map table | quiet | none |
| Medical administrator | x -24..-10, z 1..8 | 48, 8 | A wall of file drawers, a counter | quiet | none |
| Royal antechamber | x, z -8..8 | 56, 8 | Great carpet between four stone guards | **guarded** | none |
| Queen's dressing and music room | x -8..8, z -17..-10 | 56, 8 | Looms, bolts of cloth, an instrument | quiet | none |
| Royal guest chamber | x -20..20, z -45..-19 | 56, 8 | Canopy bed in the apse, two hearths, bath, writing table | quiet | none |
| Guard officers' mess | x -8..8, z 10..17 | 56, 8 | Long table, racks, target, forge tools | quiet | none |
| Royal attendants | x -20..20, z 19..25 | 56, 8 | A row of narrow beds | quiet | none |
| Senior official | x 10..24, z -8..-1 | 56, 8 | Hearth, chairs, desk | quiet | none |
| Gaming room | x 10..24, z 1..8 | 56, 8 | A game left half played | quiet | none |
| Noble guest | x -24..-10, z -8..-1 | 56, 8 | Bed, mirror, wardrobes, hearth | quiet | none |
| Collector | x -24..-10, z 1..8 | 56, 8 | Curiosities on plinths | quiet | 1 |
| Chapel | out to 25 | 64, 32 | Pale stone, white candles, dark blue cloth, organ, saints over the stair doors; the south-east aisle vault has fallen | boss | boss's |
| Chapel apse | x -11..11, z -45..-23 | 64, 24 | Split altar under a canopy, sculk growing out of it | quiet | 1, behind the altar |
| Throne room | out to 17 | 96, 24 | Black, gold and crimson; giant throne against a gilt sunburst, the stopped clock's wheels on the south wall | boss | boss's |
| Bell chamber | out to 10 | 120, 16 | Cracked great bell in an oak frame, ringers' walk at 128 with a ladder at each end | **guarded** | 1 |
| Observation room | out to 10 | 136, 16 | Brass telescope under a painted night sky, a globe | quiet | 1 |
| Vault | out to 11 | -13 | Round dark prismarine chamber, twelve leaning stones, sea-lantern slots, bare floor | quiet | 2 |

Guarded groups suggested for the keep: 3 (the two middle quarters rooms and the bell chamber). The bosses are not counted. The budget was 10; the other rooms are small and read better quiet.

**Keep chests, 7 of 8** (x, height, z): library 6, 41, -23 and -4, 25, -42; study 8, 49, -15; collector -24, 57, 7; chapel 0, 65, -44; bell chamber 7, 121, -6; observation 7, 137, -6. The vault's two stand at 8 and -8, one above its floor, z 0 (moved in from 9 by the lead: the stones stood on them). The four chests in the tops of the stair turrets (`CitadelTowers`) were there before and are not touched or counted.

**For the lead:** the vault's best chest was agreed to need Maledictus beaten first. Nothing enforces that yet; `RoomKit` only places the chests.

## Choices made
- Light: warm lamps where people lived, white candles and cold blue in the chapel, teal in the vault, gold and fire in the throne room. Purple is only the royal cloth, the carpet of the antechamber and the glass.
- Unseen light blocks (`glow`) lift the high rooms so that nothing on the floor has to shine.
- Boss places are open and nothing hangs low over them: hall 0.5/0/-4.5, library 2.5/24/2.5, chapel 0.5/64/-16.5, throne 0.5/96/10.5.
- The vault marker, the lift stone at 0, -16 and seven blocks of flat bare floor round the marker are kept for Solo Leveling.
- Rooms on the quarters floors are drawn as plans of letters (`RoomPlan`), so moving a table means moving a letter in `KeepQuarters`.
- Scenery barrels hold nothing.

## Changed outside my own files, and floors
Nothing. Floor patterns go through the hooks the lead added (`KeepRooms.floor` and `KeepRooms.apseFloor`); `CitadelKeep.java` is exactly as on `citadel-interiors` 9760b8a. The band of plain stone between the keep and the apse on each floor is part of the shell and has no hook.

The lift stone at 0, -16 has a frame of lighter stone round it and an unseen light above.

## Faults found in the old castle
- Both library galleries, both quarters floors and the observation room could not be reached: books, partitions and a carpet closed their doors and the stair hole. Fixed.
- Two library chests could not be reached. Replaced.
- The throne room had open sky above the four stair turrets. Fixed by `ext-keep`; merged here.

## Files
`KeepRooms` sends each floor to `KeepHall`, `KeepLibrary`, `KeepQuarters`, `KeepChapel`, `KeepThrone` or `KeepTop`; `KeepVault` stands alone. Shared: `RoomKit`, `RoomPlan`. Tool: `hollowcrown/tools/room-preview.sh` (`shots`, `walk`, `sum`).

## Tested
- Castle checksums from the real world generator (`runProofServer`, not the previewer's `sum`; taken at `b9d498d`, before the other rooms were merged), the same for seeds 1 and 2: nw `0014ec75f8224403`, ne `5fd82b368ed8cd35`, sw `42d8c4496022e08f`, se `c8b4adc858c495b6`, south `363623fb89e2d51b`. The last three are the same as before this work: only the two parts that hold the keep and chapel changed.
- Walk check in the previewer: all ten keep floors reached on foot by their doors and stairs, all seven keep chests in reach, no hanging or leaning piece without support.
