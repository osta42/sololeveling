# The Citadel's enemies and loot (session `enemies`)

Code: `CitadelHostiles` (who stands where), `CitadelLoot` (which chest holds what, and the vault's seal), `CitadelCheck` (new: the checks), `loot_table/citadel/`. Bosses, `CitadelFights` and `boss.json` are untouched.

**State: done, with 14 more rooms added on 2026-12-23** (13 to 15, 26 to 29, 42 to 44, 51 to 54), on top of the merged rooms. Pictures of the groups in the whole pack: `docs/shots/hollow-crown/citadel-enemies/`.

## Guarded rooms
Built from the guarded lists of the four room sessions, bounds and open floor included. Every room not listed here is quiet; the room pages of the four sessions still call the 14 newest quiet, and this list is the one that counts. The company appears when a hunter who has not cleared the room steps in, and never comes back once it is dead.

**Ids are for ever once a version is installed:** a cleared room is remembered by its id. Add new ones, never change or reuse one. West 0 to 15, east 16 to 31, grounds 32 to 47, keep 48 to 63. 50 rooms and 103 monsters today, 14 ids free: east 30 and 31, grounds 45 to 47, keep 55 to 63. The west has none left.

| Id | Room | x, z inside the walls | Floor y | Company |
|---|---|---|---|---|
| 0 | The infirmary ward | -60 to -36, 14 to 22 | 120 | Mutant Zombie, Haunted Guard |
| 1 | The baths | -60 to -36, 24 to 32 | 130 | Haunted Guard, Beheaded Knight |
| 2 | The operating theatre | -60 to -36, 14 to 32 | 140 | Mutant Skeleton, Beheaded Knight |
| 3 | The long ward | -60 to -36, 14 to 22 | 150 | 2 Mutant Zombie |
| 4 | The examination room | -53 to -36, 47 to 56 | 120 | 2 Haunted Guard |
| 5 | The consulting room | -72 to -55, 58 to 67 | 120 | Beheaded Knight, Haunted Guard |
| 6 | The soldier's room | -53 to -36, 47 to 56 | 130 | 2 Beheaded Knight |
| 7 | The scholar's room | -72 to -55, 58 to 67 | 130 | Mutant Skeleton |
| 8 | The fallen suite | -53 to -36, 58 to 67 | 140 | Mutant Zombie |
| 9 | The general's suite | -72 to -55, 58 to 67 | 140 | 2 Beheaded Knight, Haunted Guard |
| 10 | The kitchen | -62 to -36, 83 to 92 | 120 | Mutant Zombie |
| 11 | The dining hall | -62 to -36, 94 to 104 | 120 | 2 Haunted Guard, Beheaded Knight |
| 12 | The ambassador's rooms | -62 to -36, 83 to 92 | 130 | Haunted Guard, Beheaded Knight |
| 13 | The bone-setter's room | -53 to -36, 58 to 67 | 120 | Mutant Skeleton, Haunted Guard |
| 14 | The leech room | -53 to -36, 69 to 78 | 120 | Beheaded Knight, Haunted Guard |
| 15 | The visiting physician's rooms | -62 to -36, 94 to 104 | 130 | Mutant Zombie, Beheaded Knight |
| 16 | The reception | 36 to 60, 14 to 22 | 120 | 2 Fractured |
| 17 | The great laboratory | 36 to 60, 24 to 32 | 130 | Amethyst Crab, Wandering Eye |
| 18 | The broken cell | 36 to 60, 24 to 32 | 140 | Mutant Enderman |
| 19 | The collection | 36 to 60, 34 to 42 | 150 | 2 Fractured, Wandering Eye |
| 20 | The loading hall | 55 to 72, 58 to 67 | 120 | Mutant Creeper |
| 21 | The enchantment room | 55 to 72, 58 to 67 | 130 | 2 Wandering Eye |
| 22 | The creature containment | 55 to 72, 47 to 56 | 140 | Mutant Enderman, Fractured |
| 23 | The circle | 55 to 72, 58 to 67 | 140 | Fractured, Wandering Eye |
| 24 | The herb room | 36 to 58, 91 to 100 | 120 | Wandering Eye, Fractured |
| 25 | The archives | 36 to 58, 81 to 89 | 130 | 2 Fractured, Wandering Eye |
| 26 | The cold store | 55 to 72, 47 to 56 | 120 | 2 Fractured, Wandering Eye |
| 27 | The hall of the charged stone | 36 to 53, 47 to 56 | 130 | Mutant Creeper, Wandering Eye |
| 28 | The threshold | 36 to 53, 47 to 56 | 140 | Mutant Enderman, Fractured |
| 29 | The proving room | 36 to 60, 34 to 42 | 140 | Amethyst Crab, Fractured |
| 32 | The gate passage | -8 to 8, 106 to 122 | 120 | 2 Guard |
| 33 | The guard hall | -8 to 8, 106 to 122 | 130 | 2 Knight, Guard |
| 34 | The arms store | -25 to -11, 100 to 108 | 120 | Knight |
| 35 | The quartermaster's workshop | 11 to 25, 100 to 108 | 130 | Guard, Knight |
| 36 | The hall of petitions | -48 to -30, -38 to -14 | 120 | 3 Draugr |
| 37 | The war room | -48 to -30, -38 to -14 | 140 | 2 Haunted Knight |
| 38 | The sealed council | -48 to -30, -38 to -14 | 160 | Royal Draugr, Elite Draugr |
| 39 | The medical registry | 30 to 48, -36 to -14 | 120 | Haunted Knight, 2 Draugr |
| 40 | The inquest | 30 to 48, -36 to -14 | 150 | 2 Elite Draugr |
| 41 | The hall of the great balance | 28 to 40, -9 to 9 | 120 | 2 Resurrected Knight |
| 42 | The restricted records | 30 to 48, -36 to -14 | 140 | 2 Haunted Knight |
| 43 | The cabinet of relics | -48 to -30, -38 to -14 | 150 | Royal Draugr, Elite Draugr |
| 44 | The music room | 28 to 40, -9 to 9 | 176 | 2 Resurrected Knight |
| 48 | The physicians' common room | -8 to 8, -8 to 8 | 168 | 2 Elite Draugr |
| 49 | The royal antechamber | -8 to 8, -8 to 8 | 176 | Royal Draugr, Haunted Knight |
| 50 | The bell chamber | -10 to 10, -10 to 10 | 240 | 2 Resurrected Knight |
| 51 | The winter garden | -12 to 12, -43 to -20 | 168 | 2 Haunted Knight |
| 52 | The royal guest chamber | -12 to 12, -42 to -20 | 176 | Royal Draugr, Haunted Knight |
| 53 | The archive behind the grille | -11 to 11, -45 to -26 | 144 | 2 Resurrected Knight |
| 54 | The stone king's apse | -11 to 11, -32 to -24 | 120 | Royal Draugr, 2 Elite Draugr |

- The roster is the approved one, each monster in its own part of the castle. One to three stand in a room.
- A monster is placed only where its whole body fits: solid floor under it, no block or water in it, not inside another. It looks first in the room's open part, at least 7 blocks from the hunter, then closer, then anywhere in the room.
- The open part leaves out places cut off from the rest: behind the dining hall's barricade, the kitchen's far side, bays behind furniture, and the bell chamber's corners, which lie behind its eight-sided wall.
- A hunter who stands behind the dining hall's barricade is safe from the big ones there, because they are too wide for the gap.
- **Chosen for the owner, easy to change:** the 14 newest are rooms with a wide clear floor whose mood allows a fight. Left quiet on purpose: the chapel, the library's reading floor, the glass garden, the observation room, the healer's shrine, and the patients' rooms with a story (duchess, family, sailor, painter, midwife, last rites). The stone king's apse and the archive behind the grille open off boss halls, so they are the two to look at first if the way there feels too long.
- If a monster's mod is missing, a vanilla one stands in (husk, stray, vindicator, wither skeleton and so on).
- A Mutant Zombie gets up three times after it falls, unless it is burning at the time. The room counts as cleared after its last fall.
- Nothing appears on Peaceful, where it would vanish at once and appear again every second.

## Loot
> Since 2026-12-23 every kind holds endgame loot (last section of docs/GEAR.md). The "Holds" column below is the first version; the places still count.

| Table | Holds | Chests |
|---|---|---|
| common | Food, arrows, coal, iron, leather, a few emeralds | Belongings, family, sailor, duchess, kitchen pantry, ambassador, records office, rookery (8) |
| medical | Healing and regeneration potions, golden carrots, herbs, wart, golden apples | Dispensary, instruments, sight room, chief physician, still room, herb loft, glass garden (7) |
| research | Enchanted books, amethyst, lapis, redstone, bottles, pearls | Archive, collector, map room, observatory, potion gallery, broken cell, study, restricted supplies, artifacts, sealed archive, scriptorium (11) |
| military | Enchanted, worn iron arms (now and then diamond), arrows, iron, strength | Guard hall, armoury, signal post, engine loft (4) |
| rare | Diamonds, a level 30 book or diamond gear, golden apples, bottles, rarely netherite scrap | Library's closed bay, chapel, bell chamber, observation room, vault west, relic shrine, sealed council, artifact vault (8) |
| vault | The finds of a rare chest, a treasure roll, one great find and one strongly enchanted piece | Vault east (1) |

- 93 chests since 2026-12-23 (39 before): common 19, medical 21, research 19, military 14, rare 19 and the vault; the new ones are named in `CitadelLoot.PLACED`. Each table also takes one roll of a fitting vanilla chest table.
- **Fault found and fixed:** Solo Leveling adds its finds only to tables with "chest" in their id, so no Citadel chest could ever hold one. Chests now ask for `citadel/chests/<kind>`, which passes on to `citadel/<kind>`. The old ids still work for chests already in a world.
- The boss chests had the same gap; closed by the lead: `CitadelFights` now asks for `citadel/chests/boss`, which passes on to `citadel/boss`.

## The sealed chest
The vault's east chest (8, 108, 0) opens only for a hunter who has beaten Maledictus; others read "Sealed while Maledictus holds the throne." It reads the hunter's saved boss state and needs no change in any other file. The chest, the floor under it and the blocks beside it cannot be used or broken before that, so a hopper or a second chest does not get round it. It goes by place, not by block, because the pack's Lootr swaps in its own chest. Creative players pass.

## Check it
Look for `[citadel check]` and `[citadel walk]` in the log.
- Tables, chest places, seal, placement, cut-off places, no window (2 minutes): `JAVA_TOOL_OPTIONS=-Dhollowcrown.citadelcheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none`. Add `-Dhollowcrown.citadelmaps=11,50` to print the floors of those rooms.
- The walk: `-Dhollowcrown.citadelwalk=true` with `:hollowcrown:runShotsClient -Pviews=... -Pwait=130` (or `runPackShotsClient`). The views file gives each room 6 to 8 views in a row from inside it, then the throne room (0.5, 217.5, 2.5), then the vault (0.5, 109, 4.5). Each group is checked, let loose on a survival hunter who stands on the floor and cannot be hurt, then killed; nothing may come back. Maledictus and every chest follow.
- `-Dhollowcrown.citadelrepeat=30` as well: each room is fought again for as long as the views stay in it.
- `-Dhollowcrown.citadelreopen=true` as well: the same run closes the world after the vault, opens it again and enters every room. Add twelve more vault views at the end for it.

## Tested in the whole pack, Normal difficulty, real monsters
- **Placement:** all 50 groups stood whole, in clear ground, in their own rooms.
- **Reaching the hunter:** in all 50 rooms the whole group struck the hunter or came within 2.5 blocks. Slowest: the cabinet of relics, 11 to 19 seconds, round its display.
- **Rooms fought again and again:** dining hall 10 of 11 times, bell chamber 8 of 9, consulting room 3 of 3, scholar 5 of 5, general 3 of 3, kitchen 3 of 3, proving room 9 of 10. In each miss one monster was still on its way after 20 seconds; in the proving room the wide crab filled the gateway in front of it.
- **Clearing:** every group was killed and nothing came back, in every run since the refill fault was fixed (a room could fill again in the second before it was marked cleared).
- **Reload:** the world was closed and opened again in the same run, once with the first 36 rooms and once with the 14 new ones. All were still cleared and no monster stood in any. (Room 8 was missed the first time and passed in the next run.) A room taken off the list filled again, so an empty room means something.
- **On the joined code** (93 chests, Solo Leveling 2.38.0): the check without a window passes for all 50 rooms before 2.38.0 came in; the 14 new rooms, Maledictus, his chest, the seal, all 93 chests and the reload pass with it. The first 36 rooms were not fought again after the new chests went in; the check shows their floors are still clear and joined.
- **Maledictus:** he stands in the throne room and dies. His chest appears about five seconds later, when his body is gone, and holds boss loot with Solo Leveling's finds.

## Faults found and fixed
- Two big monsters could stand behind the dining hall's barricade and never get out.
- A knight could stand in a corner behind the bell chamber's wall. Four other rooms had a few such places. The check now looks for them in every room.

## Not tested
- **How hard the fights are.** The test hunter could not be hurt. Before the monsters were made harder, a Beheaded Knight killed an earlier test hunter, new and without gear, with one blow of 27 damage.
- Two hunters at once.
- A boss fight spilling into the stone king's apse or the archive, whose groups would join in.
- One whole-pack game crashed inside Windows (0xC0000409) while closing, after every step was done. The later full runs closed cleanly.
