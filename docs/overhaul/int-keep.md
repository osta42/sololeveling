# Inside the keep and the chapel (session `int-keep`)

Positions are x, height, z from the middle of the Citadel: x east, z south, height above the ground floor (add 120 for the game's y). "Out" is the eight-sided distance from the middle.

## Rooms

| Room | Bounds | Floor, height | Purpose and focus | Use | Chests |
|---|---|---|---|---|---|
| Grand hall | out to 25; arms and stair hall are `int-grounds`' | 0, 24 | Compass-rose floor, fan vault, purple royal cloths, fire bowls. A stone king with an empty hood in the apse | boss | boss's |
| Hall apse | x -11..11, z -45..-23 | 0, 24 | The stone king | quiet | 1 |
| Library | out to 25, galleries at 32 and 40 | 24, 24 | Three storeys of books round an open well, a copper armillary sphere, a ring of lamps; part of the north upper gallery has come down | boss | 2 |
| Closed bay | x 4..8, z -24..-21 | 40, 7 | Hidden behind the shelves; a gap two high at 4, 41, -21 | quiet | in the row above |
| Archive (apse) | x -11..11, z -45..-25 | 24, 24 | Shut off by an iron grille whose gate stands open | quiet | 1 |
| Physicians' common room | x, z -8..8 | 48, 8 | Benches and books round a bare floor | **guarded** | 1 |
| Chief physician's study | x -8..8, z -17..-10 | 48, 8 | Desk, examination table, bones and jars | quiet | 1 |
| Stillroom and winter garden | x -20..20, z -45..-19 | 48, 8 | Copper still, herb beds under the windows, herbs drying | quiet | 1 |
| Royal surgeon | x -8..8, z 10..17 | 48, 8 | White table under its lamps, glazed cabinets | quiet | 1 |
| Recovery room | x -20..20, z 19..25 | 48, 8 | Curtained beds | quiet | none |
| Senior researcher | x 10..24, z -8..-1 | 48, 8 | Blackboards and books | quiet | 1 |
| Research assistant | x 10..24, z 1..8 | 48, 8 | Things left on the floor, a cot | quiet | none |
| Visiting physician | x -24..-10, z -8..-1 | 48, 8 | Trunks never unpacked, a map table | quiet | none |
| Medical administrator | x -24..-10, z 1..8 | 48, 8 | A wall of file drawers, a counter | quiet | none |
| Royal antechamber | x, z -8..8 | 56, 8 | Great carpet between four stone guards | **guarded** | 1 |
| Queen's dressing and music room | x -8..8, z -17..-10 | 56, 8 | Looms, bolts of cloth, an instrument | quiet | none |
| Royal guest chamber | x -20..20, z -45..-19 | 56, 8 | Canopy bed in the apse, two hearths, bath, writing table | quiet | 1 |
| Guard officers' mess | x -8..8, z 10..17 | 56, 8 | Long table, racks, target, forge tools | quiet | 1 |
| Royal attendants | x -20..20, z 19..25 | 56, 8 | A row of narrow beds | quiet | none |
| Senior official | x 10..24, z -8..-1 | 56, 8 | Hearth, chairs, desk | quiet | none |
| Gaming room | x 10..24, z 1..8 | 56, 8 | A game left half played | quiet | none |
| Noble guest | x -24..-10, z -8..-1 | 56, 8 | Bed, mirror, wardrobes, hearth | quiet | none |
| Collector | x -24..-10, z 1..8 | 56, 8 | Curiosities on plinths | quiet | 1 |
| Chapel | out to 25 | 64, 32 | Pale stone, white candles, dark blue cloth, organ, saints over the stair doors; the south-east aisle vault has fallen | boss | boss's, 1 |
| Chapel apse | x -11..11, z -45..-23 | 64, 24 | Split altar under a canopy, sculk growing out of it | quiet | 1, behind the altar |
| Throne room | out to 17 | 96, 24 | Black, gold and crimson; giant throne against a gilt sunburst, the stopped clock's wheels on the south wall | boss | boss's, 1 |
| Bell chamber | out to 10 | 120, 16 | Cracked great bell in an oak frame, ringers' walk at 128 with a ladder at each end | **guarded** | 1 |
| Observation room | out to 10 | 136, 16 | Brass telescope under a painted night sky, a globe | quiet | 1 |
| Vault | out to 11 | -13 | Round dark prismarine chamber, twelve leaning stones, sea-lantern slots, bare floor | quiet | 2 |

Guarded groups suggested for the keep: 3 (the two middle quarters rooms and the bell chamber). The bosses are not counted. The budget was 10; the other rooms are small and read better quiet.

**The keep's first chests, 7** (x, height, z): library 6, 41, -23 and -4, 25, -42; study 8, 49, -15; collector -24, 57, 7; chapel 0, 65, -44; bell chamber 7, 121, -6; observation 7, 137, -6. The vault's two stand at 8 and -8, one above its floor, z 0 (moved in from 9 by the lead: the stones stood on them). The four chests in the tops of the stair turrets (`CitadelTowers`) were there before and are not touched or counted.

The vault's east chest stays sealed until Maledictus is beaten (`CitadelLoot`, by the enemies session).

## Eleven more chests (owner, 2026-12-23)
The owner found the dungeon's chests far too few. Each new one stands in its own way, and each has a free place to stand right beside it.

| x, height, z | Room | Where | Loot it deserves |
|---|---|---|---|
| 1, 4, -43 | Hall apse | on the plinth at the stone king's heel; three one-block jumps up | rare |
| 5, 97, -7 | Throne room | behind the throne, against the stair drum | rare |
| 2, 57, -43 | Royal guest chamber | between the great bed and the window | rare |
| 8, 57, 2 | Royal antechamber | in plain sight at the end of a bench: the prize of its fight | military |
| 4, 57, 10 | Guard officers' mess | in plain sight beside the target | military |
| -4, 49, -8 | Physicians' common room | in plain sight in a gap of the shelves: the prize of its fight | medical |
| 8, 49, 13 | Royal surgeon | by the patient's bed | medical |
| 0, 49, -38 | Winter garden | behind the copper still, out of sight from the door | medical |
| 21, 49, -7 | Senior researcher | in the nook behind a bookcase | research |
| -21, 33, 7 | Library, lower gallery | behind a pillar in the west arm | research |
| -1, 65, 24 | Chapel | in the crawl behind the organ | common |

For the lead: `CitadelLoot.kind` (as of a0191b1) gives eight of these another kind. It says common for the stone king, the royal guest, the antechamber, the mess, the common room, the surgeon and the senior researcher, and rare for the crawl behind the organ.

Still without one: recovery room, research assistant, visiting physician, administrator, dressing room, attendants, senior official, gaming room, noble guest.

**Floors kept free for the new guarded rooms** (x, z; no chest inside): winter garden -7..7, -32..-21; royal guest chamber -7..7, -33..-22; archive -10..10, -32..-27; the stone king's apse -8..8, -30..-24. The winter garden's two potting tables (x 4..7 and -4..-7, z -29) were there before and stand inside its area.

**Quiet rooms that could take a fight** (at least 7 by 7 clear, 4 high; x and z are the clear floor):
- Royal guest chamber, height 56, x -8..8, z -32..-22: the best one. Two or three royal guards or a fallen noble with an escort; its chest is rare.
- Stillroom and winter garden, height 48, x -6..6, z -28..-21: two or three plague or plant creatures, or one brute among the herbs. The roots hang at 5, so nothing taller than 4.
- Royal surgeon, height 48, x -3..3, z 11..17: just 7 by 7 with the table's end beside it. One strong single enemy, no more.

Every other quiet room is too full or too narrow.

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
- **Castle checksums** from the real world generator (`runProofServer`, not the previewer's `sum`), on the joined code (`7cbc850`), the same for seeds 1 and 2: nw `102a11d6e810cd46`, ne `da66c8ae579b41a9`, sw `1c34a8eddd6f80cc`, se `702db92d281676f2`, south `870db319b4046324`. With the round tower's new slits merged since, sw is `b279e3870240d2ec` (seed 1 only), the rest the same. The eleven chests came later: these sums are out of date and need a new run.
- **Pictures:** 36 views of the keep and chapel in the light test game on the merged branch (`9760b8a` merged in), every room, most from two sides. The boss rooms, hall and vault also with the whole pack and Bliss.
- Walk check in the previewer: all ten keep floors reached on foot by their doors and stairs, all seven keep chests in reach (18 with the later eleven, those by the picture previewer and the walk check only), no hanging or leaning piece without support.

## Boss fights and the lift, whole pack
`hollowcrown/tools/boss-trial.sh "<pack folder>" [short]` plays all nine fights (four Gate Wardens, five in the castle) and the lift in one start, on Normal, in survival. The hunter is level 1; every hit on them is counted and cancelled. Second full run: no failures. The short run (off its ground, Peaceful; on `7cbc850`): no failures.

| Fight | Came | Way to the hunter | Hits on the hunter | 14 to 25 sword blows took (of its health) |
|---|---|---|---|---|
| Ferrous Wroughtnaut (pass) | yes | yes | 7 | 0 of 626: only hurt from behind while its axe is stuck, as its mod means it |
| Frostmaw (frost) | yes | yes | 11, after the first blow | 220 of 2860 |
| Ignis (ember) | yes | yes, once near | 16 | 24 of 5526 |
| Void Blossom (verdant) | yes | it is rooted | 14 | 221 of 5516 |
| Possessed Paladin | yes | to the next block | 18 | 43 of 6880 |
| Aptrgangr | yes | yes | 15 | 127 of 1869 |
| Fractured Apostle | yes | to the next block | 18 | 8 of 596, one blow only |
| Withered Abomination | yes | to the next block | 12 | 117 of 2516 |
| Maledictus | yes | yes, once near | 75 | 75 of 6922, 8 blows |

- Each stood clear of walls and water. Each death cleared the hunter and left one filled chest that opened by a click; none came back within some 15 seconds.
- The route a hunter comes by was saved right for all four, and called the right warden.
- Seven were left alone at 40% health, by 110 or 1800 blocks: gone, then one whole one on return (Ignis and the Void Blossom were not tried).
- Lift: down, up and down again by a real crouch, landing on the ground and out of walls. Both vault chests opened from the floor and the dais can be walked to; stepping on it opens the Spire's floor menu.

**Fixed in `CitadelFights`**
- The Void Blossom empties the block it stands in, and so deleted its own chest. A boss's chest now comes when the body is gone (one to 14 seconds), and a new boss stands three blocks behind an older chest.
- On the causeway an older chest counted as ground, so chests would have stacked. It no longer does.
- A boss let go of with its chunk (the hunter died or travelled far) was saved wounded. It is now dropped, and a whole one appears.
- Ignis fell from the causeway to the meadow in the first run. A boss 7 below or 40 away from its place is put back (tried on Ignis and Maledictus, moved 11 down and 47 away: back within 1.5 seconds).
- No boss appears on Peaceful (tried in the grand hall: nobody in 10 seconds, and one as soon as it is Normal again).

**Not verified**
- A whole fight fought to the end by blows alone. Each boss was brought to 2% health first, and the Wroughtnaut, Frostmaw, Ignis, Paladin and Maledictus then still needed the game's own kill.
- Several hunters at once, a hunter really dying in a fight, closing the game in the middle of a fight or while a body lies there, and saving and loading the world.
- The four routes walked: the hunter was put 460 blocks out on each side.

**For the owner to decide**
- **Fight length.** The pack's Cataclysm settings hold damage to Ignis at 14 a second and to Maledictus at 13, while Solo Leveling's levels gave them 5000 to 7600 health here. That is six to ten minutes at the very least. Neither was changed.
- **Frostmaw sleeps** until it is hit, as in its own mod. It could be woken as soon as a hunter comes near.

## Known
- **Clouds inside the castle: fixed** (`client/RoomClouds`, `mixin/OptionsMixin`). The game's clouds (y 192 to 196) drifted through the chapel without shaders; now there are none while the camera is under a roof of the castle within 12 blocks of their height, so none through those windows either. Pictures with and without it, no shaders: gone in the chapel, still there around the castle outside. In two tower rooms it switched on, but no cloud was passing in the picture without it. Not tried: walking through a door or along a window, and Sodium or Bliss.
- A band of plain stone between the keep and the apse on each floor belongs to the shell; it cuts the carpet in the royal guest chamber.
