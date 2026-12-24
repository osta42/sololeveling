# The Citadel's enemies and loot (session `enemies`)

Code: `CitadelHostiles` (who stands where), `CitadelLoot` (which chest holds what, and the vault's seal), `CitadelCheck` (new: the checks), `loot_table/citadel/`. Bosses, `CitadelFights` and `boss.json` are untouched.

**State: both parts done**, on top of the merged rooms. Pictures of the groups in the whole pack: `docs/shots/hollow-crown/citadel-enemies/`.

## Guarded rooms
Built from the guarded lists of the four room sessions, bounds and open floor included. Every room not listed here is quiet. The company appears when a hunter who has not cleared the room steps in, and never comes back once it is dead.

**Ids are for ever once a version is installed:** a cleared room is remembered by its id. Add new ones, never change or reuse one. West 0 to 15, east 16 to 31, grounds 32 to 47, keep 48 to 63. 36 rooms and 73 monsters today, 28 ids free.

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
| 48 | The physicians' common room | -8 to 8, -8 to 8 | 168 | 2 Elite Draugr |
| 49 | The royal antechamber | -8 to 8, -8 to 8 | 176 | Royal Draugr, Haunted Knight |
| 50 | The bell chamber | -10 to 10, -10 to 10 | 240 | 2 Resurrected Knight |

- The roster is the approved one, each monster in its own part of the castle. One to three stand in a room.
- A monster is placed only where its whole body fits: solid floor under it, no block or water in it, not inside another. It looks first in the room's open part, at least 7 blocks from the hunter, then closer, then anywhere in the room.
- If a monster's mod is missing, a vanilla one stands in (husk, stray, vindicator, wither skeleton and so on).
- A Mutant Zombie gets up three times after it falls, unless it is burning at the time. The room counts as cleared after its last fall.
- Nothing appears on Peaceful, where it would vanish at once and appear again every second.

## Loot
| Table | Holds | Chests |
|---|---|---|
| common | Food, arrows, coal, iron, leather, a few emeralds | Belongings, family, sailor, duchess, kitchen pantry, ambassador, records office, rookery (8) |
| medical | Healing and regeneration potions, golden carrots, herbs, wart, golden apples | Dispensary, instruments, sight room, chief physician, still room, herb loft, glass garden (7) |
| research | Enchanted books, amethyst, lapis, redstone, bottles, pearls | Archive, collector, map room, observatory, potion gallery, broken cell, study, restricted supplies, artifacts, sealed archive, scriptorium (11) |
| military | Enchanted, worn iron arms (now and then diamond), arrows, iron, strength | Guard hall, armoury, signal post, engine loft (4) |
| rare | Diamonds, a level 30 book or diamond gear, golden apples, bottles, rarely netherite scrap | Library's closed bay, chapel, bell chamber, observation room, vault west, relic shrine, sealed council, artifact vault (8) |
| vault | The finds of a rare chest, a treasure roll, one great find and one strongly enchanted piece | Vault east (1) |

- 39 chests. Each table also takes one roll of a fitting vanilla chest table.
- **Fault found and fixed:** Solo Leveling adds its finds only to tables with "chest" in their id, so no Citadel chest could ever hold one. Chests now ask for `citadel/chests/<kind>`, which passes on to `citadel/<kind>`. The old ids still work for chests already in a world.
- The boss chests had the same gap; closed by the lead: `CitadelFights` now asks for `citadel/chests/boss`, which passes on to `citadel/boss`.

## The sealed chest
The vault's east chest (8, 108, 0) opens only for a hunter who has beaten Maledictus; others read "Sealed while Maledictus holds the throne." It reads the hunter's saved boss state and needs no change in any other file. The chest, the floor under it and the blocks beside it cannot be used or broken before that, so a hopper or a second chest does not get round it. It goes by place, not by block, because the pack's Lootr swaps in its own chest. Creative players pass.

## Check it
Use a file of views that visits each room twice, 160 ticks a view, and ends with three views in the vault (0.5, 109, 4.5). Look for `[citadel check]` and `[citadel walk]` in the log.
- Tables, chest places, seal, placement, no window (2 minutes): `JAVA_TOOL_OPTIONS=-Dhollowcrown.citadelcheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none`
- The walk: the same with `-Dhollowcrown.citadelwalk=true` and `:hollowcrown:runShotsClient -Pviews=... -Pwait=160` (or `runPackShotsClient`). It checks each group, kills it, watches that nothing comes back, then opens every chest.
- That world opened again: `_JAVA_OPTIONS="-Dhollowcrown.shots=false -Dhollowcrown.citadelreload=true"` and `:hollowcrown:runShotsClient`.

## Tested
- **Whole pack, real monsters:** all 36 groups seen whole, standing in clear ground in their own rooms, none in a block. Each was killed and nothing came back (three runs together cover all 36).
- **Bug found there and fixed:** a room could fill again in the second between the last death and being marked cleared. No room did so in the runs after the fix.
- **Reload (light game, vanilla stand-ins):** after clearing all 36 the world was closed and opened again: 36 still cleared, every room entered, nothing in any. One room taken off the list filled again, so the empty rooms mean something.
- **Chests, whole pack:** all 39 open, as Lootr chests, each with its own kind of loot. Solo Leveling's finds are in them (22 Reward Boxes in one round of 39).
- **Seal, whole pack:** the vault's east chest stays shut for a hunter who has not beaten Maledictus and opens for one who has.
- **Tables rolled 2,000 times each:** none empty, none over a chest's 27 slots. A rare chest holds about 4 diamonds, a boss chest about 5 and far more netherite; the vault chest is about equal to a boss chest.

## Not tested
- The fights themselves: the test hunter was in creative and the groups were killed by command, so how hard each room is has not been judged.
- Two hunters at once, and the reload in the whole pack (the same code runs there).
