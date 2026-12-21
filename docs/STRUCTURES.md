# Structure catalogue

Made on 2026-12-17 for the raids plan (`docs/RAIDS.md`, "Which structures are raids"). Research only: no game code was changed and nothing in the Modrinth instance was touched.

This lists every worldgen structure the pack can generate and sorts each into **raid**, **site** or **scenery**. Raids get a grade from 1 to 5. The full data is `docs/structure-catalogue.tsv`, one line per structure. Everything here is a first pass for the owner to correct. The 55 structures marked unclear are yours to decide, one by one.

## How it was made

`tools/Catalogue.java` reads all 222 jars in `Hunter-Pack-1.21.1/mods` (read only, `.disabled` jars skipped). Run it again when the mod list changes:

```
java tools/Catalogue.java "<mods folder>" docs
```

A third and fourth argument write a details file (everything found per structure) and the tables of this document.

For each structure it reads:
- the structure file: type, biomes, step, terrain adaptation, start height, jigsaw depth and `max_distance_from_center`;
- the structure set: spacing and separation;
- the template pools, starting at the start pool and following the jigsaw blocks inside each piece, no deeper than the structure's depth;
- every piece NBT: size, spawners and the monsters they name, containers with a loot table, saved entities, beds, bells, workstations, mod blocks named altar, summon, boss, spawner or ritual, and data markers.

Read in this run: 1036 structures, 13084 piece files, none unreadable. Dimension is taken from the biome tags. Optional biomes of mods that are not in the pack are ignored.

**Numbers for one generated structure are estimates.** A jigsaw picks pieces at random, so the tool fills level by level, weighting each piece by its pool weight, until 30% of the square allowed by `max_distance_from_center` is used. The 30% is a guess. `pieces` in the data file is the count of different piece files that can appear, not how many are placed.

### The score

| Part | Points |
|---|---|
| Footprint | side length / 4, at most 25 |
| Height | tallest piece / 8, at most 8 |
| Pieces | 3 x log2(1 + expected pieces), at most 12 |
| Spawners | 3 each, at most 20 |
| Saved monsters | 1 each, at most 10 |
| Boss | 25 for a boss entity; 12 for a strong named monster, an altar block or a boss marker |
| Loot containers | 1.5 each, at most 15 |
| Village signs | minus 30 for villagers, a villager pool, or a bell with 3 or more beds; minus 10 for a bell, a stray villager, or 4 beds with 2 workstations |

Bosses come from each mod's own `bosses` entity tag plus a short list in the tool. Elder guardians and the mods' named elites count as strong monsters, not bosses.

### Class and grade

- **Scenery:** strong village signs and no boss, or no danger and no loot.
- **Raid:** a real fight (a spawner, 4 or more saved monsters, a strong monster or a boss hint) and a score of 30 or more. A spawner room in an underground or dungeon-named structure counts from a score of 12, so the one-room dungeons are grade 1 raids and not sites.
- **Site:** the rest that has danger or loot. Outposts and camps without a boss are sites up to a score of 45, as RAIDS.md names them.
- **Grade:** 1 below 30, 2 from 30, 3 from 45, 4 from 60. Grade 5 only with a boss.
- **Unclear** is set when the score is within 2 points of the raid line, a boss is only hinted, a boss sits in a small or open place, village signs and danger meet, a "village" is hostile, or there is no piece data.

Hand decisions are a table (`OVERRIDES`) in the tool: 8 Cataclysm arenas, 4 Bosses of Mass Destruction places, Dungeon Crawl, YUNG's spider dungeon, Stellarity's old stronghold, 4 Silent Gear Expansion places, 9 Alex's Caves terrain shapers, and all vanilla structures. Each one says so in its `reason` column.

## Results

### Totals

| | Count |
|---|---|
| Structures | 1036 |
| Raid | 299 |
| Site | 371 |
| Scenery | 366 |
| Flagged unclear | 55 |

| Grade | Raids |
|---|---|
| 1 | 29 |
| 2 | 38 |
| 3 | 84 |
| 4 | 113 |
| 5 | 35 |

### Per mod

| Mod | Structures | Raid | Site | Scenery | G1 | G2 | G3 | G4 | G5 | Unclear |
|---|---|---|---|---|---|---|---|---|---|---|
| Alex's Caves Continued | 14 | 0 | 0 | 14 | 0 | 0 | 0 | 0 | 0 | 0 |
| ATi Structures Vanilla | 55 | 31 | 9 | 15 | 2 | 6 | 11 | 10 | 2 | 2 |
| BloxysStructures | 7 | 2 | 3 | 2 | 1 | 0 | 1 | 0 | 0 | 1 |
| Born in Chaos  | 31 | 5 | 6 | 20 | 0 | 2 | 0 | 3 | 0 | 0 |
| Bosses of Mass Destruction | 4 | 4 | 0 | 0 | 0 | 0 | 0 | 0 | 4 | 4 |
| deadly deadly dungeon | 8 | 8 | 0 | 0 | 0 | 0 | 0 | 8 | 0 | 0 |
| deeper dark | 6 | 0 | 4 | 2 | 0 | 0 | 0 | 0 | 0 | 0 |
| Dungeon Crawl | 1 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 1 |
| dungeons | 11 | 9 | 1 | 1 | 9 | 0 | 0 | 0 | 0 | 0 |
| dungeons and taverns | 96 | 21 | 47 | 28 | 0 | 1 | 7 | 13 | 0 | 0 |
| dungeons and taverns (replaces vanilla) | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| dungeons and taverns ancient city overhaul (replaces vanilla) | 1 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 1 |
| dungeons and taverns stronghold overhaul (replaces vanilla) | 1 | 1 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| dungeons and taverns swamp hut overhaul (replaces vanilla) | 1 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| Epic Jungle Temples | 3 | 3 | 0 | 0 | 0 | 1 | 0 | 2 | 0 | 2 |
| epic structures dungeons | 12 | 9 | 0 | 3 | 0 | 0 | 2 | 7 | 0 | 3 |
| epic structures igloo | 2 | 0 | 1 | 1 | 0 | 0 | 0 | 0 | 0 | 1 |
| Epic Witch Huts | 1 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 1 |
| Explorify | 23 | 2 | 16 | 5 | 1 | 0 | 0 | 1 | 0 | 0 |
| Friends&Foes | 4 | 2 | 1 | 1 | 0 | 1 | 0 | 0 | 1 | 1 |
| Illager Invasion | 5 | 2 | 1 | 2 | 0 | 1 | 1 | 0 | 0 | 0 |
| Improved Village Placement | 5 | 0 | 0 | 5 | 0 | 0 | 0 | 0 | 0 | 0 |
| Incendium | 9 | 7 | 1 | 1 | 0 | 1 | 4 | 2 | 0 | 1 |
| Infinity Cave | 8 | 0 | 7 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| Integrated Dungeons and Structures | 81 | 18 | 25 | 38 | 1 | 5 | 4 | 7 | 1 | 3 |
| L_Ender's Cataclysm 1.21.1 | 15 | 12 | 1 | 2 | 0 | 0 | 2 | 2 | 8 | 4 |
| legendary_monsters | 13 | 11 | 2 | 0 | 0 | 0 | 0 | 0 | 11 | 6 |
| Lio's Seafaring Dungeons | 5 | 5 | 0 | 0 | 0 | 0 | 0 | 5 | 0 | 0 |
| Lushier | 4 | 0 | 3 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| Minecraft (vanilla, not parsed) | 30 | 8 | 17 | 5 | 1 | 2 | 2 | 3 | 0 | 0 |
| MoogsEndStructures universal | 29 | 9 | 17 | 3 | 0 | 2 | 4 | 3 | 0 | 1 |
| MoogsNetherStructures universal | 58 | 5 | 20 | 33 | 0 | 0 | 1 | 4 | 0 | 0 |
| MoogsVoyagerStructures universal | 130 | 5 | 37 | 88 | 1 | 0 | 4 | 0 | 0 | 0 |
| Mowzie's Mobs | 4 | 2 | 2 | 0 | 0 | 1 | 0 | 0 | 1 | 3 |
| Nullscape | 2 | 0 | 0 | 2 | 0 | 0 | 0 | 0 | 0 | 0 |
| Repurposed Structures | 107 | 48 | 43 | 16 | 8 | 3 | 34 | 3 | 0 | 4 |
| Silent Gear Expansion | 4 | 4 | 0 | 0 | 0 | 0 | 0 | 0 | 4 | 4 |
| Species | 4 | 0 | 0 | 4 | 0 | 0 | 0 | 0 | 0 | 0 |
| Stellarity | 11 | 1 | 5 | 5 | 0 | 0 | 1 | 0 | 0 | 1 |
| Stellarity (replaces vanilla) | 1 | 1 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| Structory | 15 | 1 | 7 | 7 | 0 | 1 | 0 | 0 | 0 | 0 |
| Structory: Towers | 21 | 0 | 21 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| subsurface | 12 | 0 | 0 | 12 | 0 | 0 | 0 | 0 | 0 | 0 |
| Supplementaries | 2 | 0 | 1 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| Terralith | 28 | 8 | 10 | 10 | 1 | 6 | 0 | 1 | 0 | 0 |
| The Graveyard | 22 | 5 | 12 | 5 | 0 | 3 | 0 | 2 | 0 | 3 |
| Threateningly Mobs | 13 | 7 | 6 | 0 | 2 | 2 | 0 | 0 | 3 | 3 |
| Towns and Towers | 60 | 1 | 33 | 26 | 0 | 0 | 1 | 0 | 0 | 1 |
| Underground Villages Mod | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| Underground Worlds | 9 | 1 | 7 | 1 | 0 | 0 | 0 | 1 | 0 | 0 |
| Villages&Pillages | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| When Dungeons Arise | 40 | 33 | 4 | 3 | 0 | 0 | 1 | 32 | 0 | 3 |
| YUNG's Better Dungeons | 5 | 5 | 0 | 0 | 2 | 0 | 2 | 1 | 0 | 1 |

A `(?)` after a name means it is in the owner's list below.

### Raids by grade

#### Grade 5 (35)

| Structure | Mod | Where | Size (est.) | Pieces | Spawners | Loot | Boss | Score |
|---|---|---|---|---|---|---|---|---|
| `ati_structures:warden_monument` | ATi Structures Vanilla | overworld | 48x48, h 48 | 1 | 0 | 35 | minecraft:warden | 62.0 |
| `ati_structures:ancient_vessel` (?) | ATi Structures Vanilla | overworld | 43x19, h 35 | 1 | 0 | 11 | minecraft:warden | 45.5 |
| `bosses_of_mass_destruction:lich_tower` (?) | Bosses of Mass Destruction | overworld | ~42x42, h ~48 | 2 | 2 | 5 | block bosses_of_mass_destruction:chiseled_stone_altar x4 | 46.9 |
| `bosses_of_mass_destruction:gauntlet_arena` (?) | Bosses of Mass Destruction | nether | 47x47, h 26 | 1 | 0 | 0 |  | 18.0 |
| `bosses_of_mass_destruction:obsidilith_arena` (?) | Bosses of Mass Destruction | end | 33x33, h 47 | 1 | 0 | 0 |  | 17.1 |
| `bosses_of_mass_destruction:void_blossom` (?) | Bosses of Mass Destruction | overworld |  | 0 | 0 | 0 |  | 0.0 |
| `friendsandfoes:citadel` | Friends&Foes | nether | ~38x38, h ~33 | 29 | 0 | 40 | friendsandfoes:wildfire | 74.7 |
| `idas:ruins_of_the_deep` | Integrated Dungeons and Structures | overworld | ~75x75, h ~42 | 4 | 8.3 | 27 | alexscaves:hullbreaker | 89.8 |
| `cataclysm:acropolis` | L_Ender's Cataclysm 1.21.1 | overworld | ~187x187, h ~48 | 39 | 0 | 17 | cataclysm:cindaria (mini), cataclysm:clawdian (mini), cataclysm:hip... | 93.0 |
| `cataclysm:frosted_prison` | L_Ender's Cataclysm 1.21.1 | overworld | ~167x167, h ~48 | 30 | 0 | 14 | cataclysm:aptrgangr (mini) | 70.0 |
| `cataclysm:sunken_city` | L_Ender's Cataclysm 1.21.1 | overworld | ~229x229 (all 32 pieces), h ~48 | 32 | 0 | 18 | block cataclysm:altar_of_abyss x1, block cataclysm:altar_of_amethys... | 70.0 |
| `cataclysm:ruined_citadel` | L_Ender's Cataclysm 1.21.1 | end | ~155x155 (all 18 pieces), h ~45 | 18 | 0 | 13 | block cataclysm:altar_of_void x1 | 69.6 |
| `cataclysm:ancient_factory` | L_Ender's Cataclysm 1.21.1 | overworld | ~77x77, h ~32 | 9 | 0 | 0 | cataclysm:the_harbinger, cataclysm:the_prowler (mini) | 60.3 |
| `cataclysm:soul_black_smith` | L_Ender's Cataclysm 1.21.1 | nether | ~76x76, h ~42 | 10 | 0 | 0 | cataclysm:netherite_ministrosity (mini), cataclysm:netherite_monstr... | 59.5 |
| `cataclysm:burning_arena` | L_Ender's Cataclysm 1.21.1 | nether | ~120x120 (all 8 pieces), h ~48 | 8 | 0 | 0 | block cataclysm:altar_of_fire x1 | 52.5 |
| `cataclysm:cursed_pyramid` | L_Ender's Cataclysm 1.21.1 | overworld | ~132x132 (all 11 pieces), h ~48 | 11 | 0 | 26 |  | 46.8 |
| `legendary_monsters:space_station` | legendary_monsters | end | ~186x186, h ~136 | 10 | 0 | 46 | legendary_monsters:annihilation_pursuer | 92.7 |
| `legendary_monsters:ancient_stronghold` | legendary_monsters | overworld | 75x75, h 24 | 1 | 3 | 20 | legendary_monsters:ancient_guardian | 83.8 |
| `legendary_monsters:cloudy_temple` | legendary_monsters | overworld | ~70x70, h ~39 | 7 | 0 | 14 | legendary_monsters:cloud_golem, legendary_monsters:hovering_hurrica... | 81.5 |
| `legendary_monsters:collapsed_kingdom` | legendary_monsters | overworld | ~50x50, h ~81 | 31 | 0 | 8.3 | legendary_monsters:beheaded_knight (mini), legendary_monsters:fract... | 74.9 |
| `legendary_monsters:shulker_tower` | legendary_monsters | end | 33x33, h 43 | 1 | 0 | 10 | legendary_monsters:shulker_mimic | 65.6 |
| `legendary_monsters:ancient_tower_remains` | legendary_monsters | end | 39x39, h 27 | 1 | 3 | 2 | legendary_monsters:endersent | 54.1 |
| `legendary_monsters:soul_fortress_remains` | legendary_monsters | nether | 37x37, h 11 | 1 | 2 | 4 | legendary_monsters:withered_abomination | 51.6 |
| `legendary_monsters:frostbitten_temple` (?) | legendary_monsters | overworld | 45x45, h 39 | 1 | 0 | 3 | legendary_monsters:frostbitten_golem | 49.6 |
| `legendary_monsters:ruined_pyramid` (?) | legendary_monsters | overworld | 37x37, h 18 | 1 | 4 | 4 | legendary_monsters:dune_sentinel | 48.5 |
| `legendary_monsters:mossy_temple` (?) | legendary_monsters | overworld | 47x47, h 22 | 1 | 0 | 0 | legendary_monsters:overgrown_colossus | 43.5 |
| `legendary_monsters:skeletosaurus_nest` (?) | legendary_monsters | nether | 29x29, h 12 | 1 | 0 | 3 | legendary_monsters:skeletosaurus | 42.3 |
| `mowziesmobs:monastery` | Mowzie's Mobs | overworld | ~79x79 (all 111 pieces), h ~40 | 111 | 2 | 13 | mowziesmobs:sculptor | 84.8 |
| `sgexpansion:abyssal_vault` (?) | Silent Gear Expansion | overworld |  | 0 | 0 | 0 |  | 0.0 |
| `sgexpansion:drowned_reliquary` (?) | Silent Gear Expansion | overworld |  | 0 | 0 | 0 |  | 0.0 |
| `sgexpansion:infernal_forge` (?) | Silent Gear Expansion | nether |  | 0 | 0 | 0 |  | 0.0 |
| `sgexpansion:storm_spire` (?) | Silent Gear Expansion | overworld |  | 0 | 0 | 0 |  | 0.0 |
| `threateningly_mobs:forestpalace` | Threateningly Mobs | overworld | ~39x39, h ~30 | 16 | 6.4 | 6.1 | threateningly_mobs:re_rock_snail (mini), threateningly_mobs:the_ear... | 75.6 |
| `threateningly_mobs:flamepalace` | Threateningly Mobs | overworld | ~40x40, h ~35 | 16 | 5.5 | 4.5 | threateningly_mobs:armor_desert (mini), threateningly_mobs:scorch_g... | 71.2 |
| `threateningly_mobs:icepalace` | Threateningly Mobs | overworld | ~40x40, h ~35 | 16 | 5.8 | 3.7 | threateningly_mobs:ferox_iceworm (mini), threateningly_mobs:hydra, ... | 71.0 |

#### Grade 4 (113)

| Structure | Mod | Where | Size (est.) | Pieces | Spawners | Loot | Boss | Score |
|---|---|---|---|---|---|---|---|---|
| `ati_structures:arachnid_dwelling` | ATi Structures Vanilla | overworld | ~114x114, h ~48 | 3 | 8 | 15 |  | 84.4 |
| `ati_structures:jungle_grotto` | ATi Structures Vanilla | overworld | ~114x114, h ~48 | 3 | 6 | 51 |  | 82.2 |
| `ati_structures:steam_house` | ATi Structures Vanilla | overworld | ~114x114, h ~48 | 3 | 1 | 61 | minecraft:elder_guardian (mini) | 69.2 |
| `ati_structures:ati_stoneworks` | ATi Structures Vanilla | overworld | ~102x102, h ~48 | 14 | 0 | 43 |  | 68.0 |
| `ati_structures:woodland_keep` | ATi Structures Vanilla | overworld | ~133x133, h ~48 | 3 | 0 | 29 |  | 65.5 |
| `ati_structures:ancient_temple` | ATi Structures Vanilla | overworld | ~114x114, h ~48 | 3 | 0 | 12 |  | 64.2 |
| `ati_structures:desert_outpost` | ATi Structures Vanilla | overworld | ~114x114, h ~48 | 3 | 0 | 18 |  | 64.2 |
| `ati_structures:overgrown_outpost` | ATi Structures Vanilla | overworld | ~107x107, h ~48 | 3 | 0 | 17 |  | 64.1 |
| `ati_structures:castillo` | ATi Structures Vanilla | overworld | ~98x98, h ~24 | 2 | 0 | 9 |  | 63.0 |
| `ati_structures:old_residence` | ATi Structures Vanilla | overworld | ~105x105, h ~48 | 3 | 2 | 16 |  | 60.0 |
| `born_in_chaos_v1:dark_tower_forest` | Born in Chaos  | overworld | 21x21, h 48 | 1 | 8 | 9 | born_in_chaos_v1:supreme_bonescaller_not_despawn (mini) | 69.8 |
| `born_in_chaos_v1:dark_tower_plain` | Born in Chaos  | overworld | 21x21, h 48 | 1 | 8 | 9 | born_in_chaos_v1:supreme_bonescaller_not_despawn (mini) | 69.8 |
| `born_in_chaos_v1:dark_tower_taiga` | Born in Chaos  | overworld | 21x21, h 48 | 1 | 8 | 9 | born_in_chaos_v1:supreme_bonescaller_not_despawn (mini) | 69.8 |
| `ddd:spider_lair` | deadly deadly dungeon | overworld | ~118x118, h ~47 | 154 | 66 | 13 |  | 77.9 |
| `ddd:major_dungeon_desert` | deadly deadly dungeon | overworld | ~119x119, h ~47 | 516 | 71 | 82 |  | 67.9 |
| `ddd:major_dungeon_frozen` | deadly deadly dungeon | overworld | ~119x119, h ~47 | 678 | 61 | 73 |  | 67.9 |
| `ddd:major_dungeon_plains` | deadly deadly dungeon | overworld | ~119x119, h ~47 | 491 | 44 | 45 |  | 67.9 |
| `ddd:minor_dungeon_desert` | deadly deadly dungeon | overworld | ~119x119, h ~47 | 517 | 81 | 83 |  | 67.9 |
| `ddd:minor_dungeon_frozen` | deadly deadly dungeon | overworld | ~119x119, h ~47 | 510 | 81 | 83 |  | 67.9 |
| `ddd:minor_dungeon_plains` | deadly deadly dungeon | overworld | ~119x119, h ~47 | 492 | 49 | 44 |  | 67.9 |
| `ddd:monolithic_tower` | deadly deadly dungeon | overworld | ~46x46, h ~48 | 52 | 79 | 26 |  | 64.6 |
| `dungeoncrawl:dungeon` (?) | Dungeon Crawl | overworld |  | 0 | 0 | 0 |  | 0.0 |
| `nova_structures:end_castle` | dungeons and taverns | end | ~153x153, h ~48 | 370 | 11 | 186 |  | 88.0 |
| `nova_structures:toxic_lair` | dungeons and taverns | overworld | ~143x143, h ~48 | 195 | 8.1 | 179 |  | 88.0 |
| `nova_structures:lone_citadel` | dungeons and taverns | overworld | ~162x162, h ~45 | 294 | 7.8 | 79 |  | 87.6 |
| `nova_structures:nether_keep` | dungeons and taverns | nether | ~153x153, h ~24 | 133 | 18 | 245 |  | 85.0 |
| `nova_structures:undead_crypt` | dungeons and taverns | overworld | ~120x120, h ~23 | 31 | 23 | 708 |  | 84.9 |
| `nova_structures:piglin_outstation` | dungeons and taverns | nether | ~124x124, h ~28 | 55 | 3.8 | 211 |  | 75.4 |
| `nova_structures:creeping_crypt` | dungeons and taverns | overworld | ~146x146, h ~45 | 49 | 2.9 | 94 |  | 70.4 |
| `nova_structures:nether_port` | dungeons and taverns | nether | ~136x136, h ~32 | 11 | 1 | 566 |  | 69.0 |
| `nova_structures:desert_ruins` | dungeons and taverns | overworld | ~135x135, h ~32 | 39 | 0 | 140 |  | 66.0 |
| `nova_structures:stray_fort` | dungeons and taverns | overworld | ~123x123, h ~25 | 73 | 0 | 268 |  | 65.1 |
| `nova_structures:trident_trial_monument` | dungeons and taverns | overworld | ~113x113, h ~33 | 340 | 2.8 | 0.3 | minecraft:elder_guardian (mini), minecraft:elder_guardian (mini, sp... | 62.5 |
| `nova_structures:illager_manor` | dungeons and taverns | overworld | ~148x148, h ~37 | 189 | 0.1 | 32 |  | 61.8 |
| `nova_structures:nether_skeleton_tower_waste` | dungeons and taverns | nether | ~89x89, h ~31 | 22 | 0 | 12 |  | 60.6 |
| `minecraft:ancient_city` (?) | dungeons and taverns ancient city overhaul (replaces vanilla) | overworld | ~150x150, h ~31 | 122 | 0 | 125 |  | 45.9 |
| `epic:epic_temple_large` (?) | Epic Jungle Temples | overworld | ~114x114, h ~47 | 38 | 23 | 140 |  | 57.9 |
| `epic:epic_temple` (?) | Epic Jungle Temples | overworld | ~61x61, h ~48 | 38 | 8 | 56 |  | 43.9 |
| `epic:medium_sand_dungeon` | epic structures dungeons | overworld | ~114x114, h ~32 | 10 | 35 | 103 |  | 86.0 |
| `epic:medium_ice_dungeon` | epic structures dungeons | overworld | ~112x112, h ~48 | 43 | 36 | 60 |  | 78.0 |
| `epic:large_dungeon` | epic structures dungeons | overworld | ~114x114, h ~48 | 21 | 46 | 94 |  | 71.0 |
| `epic:small_ice_dungeon` | epic structures dungeons | overworld | 48x48, h 48 | 1 | 14 | 36 |  | 66.0 |
| `epic:large_sand_dungeon` (?) | epic structures dungeons | overworld | ~114x114, h ~48 | 27 | 39 | 146 |  | 56.9 |
| `epic:large_ice_dungeon` (?) | epic structures dungeons | overworld | ~114x114, h ~48 | 30 | 38 | 67 |  | 56.2 |
| `epic:medium_plains_dungeon` (?) | epic structures dungeons | overworld | ~114x114, h ~25 | 15 | 33 | 67 |  | 55.1 |
| `epic:witch_hut` (?) | Epic Witch Huts | overworld | ~114x114, h ~48 | 16 | 14 | 57 |  | 58.0 |
| `explorify:black_spiral` | Explorify | nether | ~134x134, h ~48 | 15 | 34 | 79 |  | 78.0 |
| `incendium:pipeline` | Incendium | nether | ~96x96, h ~17 | 20 | 3.3 | 51 |  | 73.0 |
| `incendium:sanctum` | Incendium | nether | ~156x156, h ~62 | 10 | 4 | 101 |  | 71.8 |
| `idas:labyrinth` | Integrated Dungeons and Structures | overworld | ~72x72, h ~27 | 5 | 7.5 | 11 | quark:forgotten (mini), quark:forgotten (mini, spawner) | 84.2 |
| `idas:tinkers_citadel` | Integrated Dungeons and Structures | overworld | ~79x79, h ~63 | 4 | 10 | 35 | quark:forgotten (mini, spawner) | 81.7 |
| `idas:ancient_mines` | Integrated Dungeons and Structures | overworld | ~73x73, h ~48 | 19 | 5 | 6.2 | quark:forgotten (mini), quark:forgotten (mini, spawner) | 78.8 |
| `idas:haunted_manor` | Integrated Dungeons and Structures | overworld | ~61x61, h ~48 | 4 | 5 | 24 |  | 64.9 |
| `idas:necromancers_spire` | Integrated Dungeons and Structures | nether | ~45x45, h ~46 | 4 | 4 | 16 |  | 60.4 |
| `idas:collectors_museum` (?) | Integrated Dungeons and Structures | overworld | ~257x257, h ~78 | 2 | 14 | 53 |  | 51.9 |
| `idas:pillager_fortress` (?) | Integrated Dungeons and Structures | overworld | ~76x76, h ~48 | 8 | 14 | 24 |  | 48.6 |
| `cataclysm:desert_site` | L_Ender's Cataclysm 1.21.1 | overworld | ~48x48, h ~48 | 3 | 0 | 8 | cataclysm:wadjet (mini) | 64.0 |
| `cataclysm:abandoned_spire` | L_Ender's Cataclysm 1.21.1 | overworld | ~48x48, h ~48 | 7 | 0 | 6 | cataclysm:aptrgangr (mini) | 61.0 |
| `seafaring:mossy_ocean_dungeon2` | Lio's Seafaring Dungeons | overworld | ~131x131, h ~17 | 84 | 101 | 143 | minecraft:elder_guardian (mini, spawner) | 86.8 |
| `seafaring:sandstone_ocean_dungeon2` | Lio's Seafaring Dungeons | overworld | ~131x131, h ~17 | 84 | 101 | 143 | minecraft:elder_guardian (mini, spawner) | 86.1 |
| `seafaring:mossy_ocean_dungeon` | Lio's Seafaring Dungeons | overworld | ~92x92, h ~17 | 84 | 51 | 68 | minecraft:elder_guardian (mini, spawner) | 84.4 |
| `seafaring:sandstone_ocean_dungeon` | Lio's Seafaring Dungeons | overworld | ~92x92, h ~17 | 84 | 51 | 68 | minecraft:elder_guardian (mini, spawner) | 84.0 |
| `seafaring:undergrounddungeon` | Lio's Seafaring Dungeons | overworld | ~128x128, h ~17 | 36 | 35 | 127 |  | 74.1 |
| `minecraft:bastion_remnant` | Minecraft (vanilla, not parsed) | nether | ~90x90, h ~70 | 0 | 0-1 | ~15 | minecraft:piglin_brute (mini) |  |
| `minecraft:mansion` | Minecraft (vanilla, not parsed) | overworld | ~70x70, h ~30 | 0 | 0-1 | ~10 | minecraft:evoker (mini) |  |
| `minecraft:monument` | Minecraft (vanilla, not parsed) | overworld | 58x58, h 23 | 0 | 0 | 0 | minecraft:elder_guardian x3 |  |
| `mes:mega_ship_deepslate_2` | MoogsEndStructures universal | end | ~88x88, h ~48 | 13 | 0 | 25 |  | 65.0 |
| `mes:mega_ship_deepslate_3` | MoogsEndStructures universal | end | ~87x87, h ~48 | 10 | 0 | 36 |  | 64.8 |
| `mes:mega_ship_basic` | MoogsEndStructures universal | end | ~74x74, h ~48 | 9 | 0 | 32 |  | 61.4 |
| `mns:dragon_arena` | MoogsNetherStructures universal | nether | ~137x137, h ~41 | 24 | 12 | 9.7 |  | 86.6 |
| `mns:large_arena` | MoogsNetherStructures universal | nether | ~74x74, h ~47 | 10 | 24 | 32 |  | 81.4 |
| `mns:mega_fortress` | MoogsNetherStructures universal | nether | ~164x164, h ~48 | 196 | 18 | 281 |  | 78.0 |
| `mns:small_arena` | MoogsNetherStructures universal | nether | ~62x62, h ~18 | 8 | 8 | 28 |  | 70.9 |
| `repurposed_structures:stronghold_end` | Repurposed Structures | end | ~90x90, h ~35 | 23 | 16 | 51 |  | 84.0 |
| `repurposed_structures:stronghold_nether` | Repurposed Structures | nether | ~90x90, h ~11 | 22 | 16 | 44 |  | 71.6 |
| `repurposed_structures:village_ocean` (?) | Repurposed Structures | overworld | ~94x94, h ~13 | 67 | 0 | 12 |  | 62.0 |
| `terralith:spire` | Terralith | overworld | ~127x127, h ~51 | 6 | 4.3 | 11 |  | 66.3 |
| `graveyard:crypt` | The Graveyard | overworld | ~102x102, h ~24 | 33 | 19 | 230 |  | 75.0 |
| `graveyard:large_graveyard` | The Graveyard | overworld | ~81x81, h ~26 | 47 | 11 | 124 |  | 60.5 |
| `undergroundworlds:archives` | Underground Worlds | overworld | ~105x105, h ~24 | 9 | 0 | 82 |  | 65.0 |
| `dungeons_arise:heavenly_challenger` | When Dungeons Arise | end+overworld | ~151x151, h ~48 | 14 | 107 | 35 |  | 88.0 |
| `dungeons_arise:illager_fort` | When Dungeons Arise | overworld | ~142x142, h ~43 | 21 | 6.7 | 159 |  | 87.4 |
| `dungeons_arise:bandit_village` (?) | When Dungeons Arise | overworld | ~127x127, h ~30 | 31 | 40 | 256 |  | 85.8 |
| `dungeons_arise:undead_pirate_ship` | When Dungeons Arise | overworld | ~83x83, h ~48 | 7 | 205 | 93 |  | 83.7 |
| `dungeons_arise:illager_galley` | When Dungeons Arise | overworld | ~70x70, h ~48 | 4 | 44 | 27 |  | 80.6 |
| `dungeons_arise:illager_corsair` | When Dungeons Arise | overworld | ~69x69, h ~48 | 5 | 30 | 36 |  | 80.3 |
| `dungeons_arise:infested_temple` | When Dungeons Arise | overworld | ~169x169, h ~181 | 24 | 13 | 29 |  | 80.0 |
| `dungeons_arise:keep_kayra` | When Dungeons Arise | overworld | ~214x214, h ~250 | 10 | 122 | 145 |  | 80.0 |
| `dungeons_arise:mining_complex` | When Dungeons Arise | overworld | ~145x145, h ~197 | 59 | 51 | 159 |  | 80.0 |
| `dungeons_arise:mechanical_nest` | When Dungeons Arise | overworld | ~143x143, h ~48 | 160 | 8.6 | 40 |  | 79.2 |
| `dungeons_arise:foundry` | When Dungeons Arise | overworld | ~133x133, h ~48 | 45 | 8.2 | 16 |  | 78.0 |
| `dungeons_arise:heavenly_conqueror` | When Dungeons Arise | end+overworld | ~142x142, h ~48 | 8 | 58 | 79 |  | 78.0 |
| `dungeons_arise:small_blimp` | When Dungeons Arise | overworld | ~126x126, h ~48 | 6 | 58 | 41 |  | 78.0 |
| `dungeons_arise:thornborn_towers` | When Dungeons Arise | overworld | ~123x123, h ~45 | 33 | 7.4 | 50 |  | 77.6 |
| `dungeons_arise:heavenly_rider` | When Dungeons Arise | end+overworld | ~142x142, h ~32 | 11 | 33 | 32 |  | 76.0 |
| `dungeons_arise:mining_system` | When Dungeons Arise | none (no biomes) | ~131x131, h ~32 | 8 | 15 | 64 |  | 76.0 |
| `dungeons_arise:shiraz_palace` | When Dungeons Arise | overworld | ~151x151, h ~32 | 41 | 17 | 47 |  | 76.0 |
| `dungeons_arise:scorched_mines` | When Dungeons Arise | overworld | ~131x131, h ~26 | 21 | 24 | 22 |  | 75.3 |
| `dungeons_arise:giant_mushroom` | When Dungeons Arise | overworld | ~142x142, h ~38 | 14 | 12 | 8.8 |  | 74.9 |
| `dungeons_arise:aviary` | When Dungeons Arise | end | ~151x151, h ~32 | 32 | 6.1 | 19 |  | 74.3 |
| `dungeons_arise:bandit_towers` | When Dungeons Arise | overworld | ~127x127, h ~18 | 26 | 42 | 121 |  | 74.3 |
| `dungeons_arise:plague_asylum` | When Dungeons Arise | overworld | ~123x123, h ~18 | 33 | 26 | 69 |  | 74.3 |
| `dungeons_arise:coliseum` | When Dungeons Arise | overworld | ~142x142, h ~32 | 6 | 28 | 0 |  | 71.0 |
| `dungeons_arise:kisegi_sanctuary` | When Dungeons Arise | overworld | ~182x182, h ~215 | 23 | 33 | 110 |  | 70.0 |
| `dungeons_arise:illager_windmill` | When Dungeons Arise | overworld | ~151x151, h ~32 | 10 | 0 | 15 |  | 66.0 |
| `dungeons_arise:mushroom_mines` | When Dungeons Arise | overworld | ~142x142, h ~32 | 11 | 0 | 103 |  | 66.0 |
| `dungeons_arise:jungle_tree_house` | When Dungeons Arise | overworld | ~84x84, h ~48 | 4 | 0 | 32 |  | 64.0 |
| `dungeons_arise:illager_campsite` | When Dungeons Arise | overworld | ~133x133, h ~10 | 21 | 0 | 45 |  | 63.3 |
| `dungeons_arise:bathhouse` | When Dungeons Arise | overworld | ~85x85, h ~27 | 20 | 20 | 56 |  | 61.7 |
| `dungeons_arise:mushroom_house` | When Dungeons Arise | overworld | ~77x77, h ~31 | 13 | 19 | 18 |  | 60.1 |
| `dungeons_arise:greenwood_pub` (?) | When Dungeons Arise | overworld | ~129x129, h ~48 | 35 | 77 | 697 |  | 58.0 |
| `dungeons_arise:mushroom_village` (?) | When Dungeons Arise | overworld | ~150x150, h ~45 | 9 | 31 | 50 |  | 47.6 |
| `betterdungeons:skeleton_dungeon` | YUNG's Better Dungeons | overworld | ~105x105, h ~13 | 58 | 42 | 107 |  | 73.6 |

#### Grade 3 (84)

| Structure | Mod | Where | Size (est.) | Pieces | Spawners | Loot | Boss | Score |
|---|---|---|---|---|---|---|---|---|
| `ati_structures:quarry` | ATi Structures Vanilla | overworld | ~76x76, h ~26 | 12 | 0 | 24 |  | 59.1 |
| `ati_structures:monastery_tower` | ATi Structures Vanilla | overworld | ~69x69, h ~45 | 2 | 0 | 8 |  | 54.5 |
| `ati_structures:manor` | ATi Structures Vanilla | overworld | ~114x114, h ~48 | 3 | 0 | 20 |  | 54.4 |
| `ati_structures:catalonian_castle` | ATi Structures Vanilla | overworld | ~111x111, h ~48 | 3 | 0 | 23 |  | 54.2 |
| `ati_structures:marble_chateau` | ATi Structures Vanilla | overworld | ~114x114, h ~48 | 3 | 0 | 57 |  | 54.2 |
| `ati_structures:dojo` | ATi Structures Vanilla | overworld | ~107x107, h ~48 | 3 | 0 | 11 |  | 54.1 |
| `ati_structures:nomadic_camp` | ATi Structures Vanilla | overworld | ~107x107, h ~48 | 4 | 0 | 5 |  | 54.1 |
| `ati_structures:small_keep` | ATi Structures Vanilla | overworld | ~69x69, h ~38 | 2 | 0 | 7 |  | 52.0 |
| `ati_structures:dark_keep` | ATi Structures Vanilla | overworld | ~69x69, h ~35 | 2 | 0 | 7 |  | 51.7 |
| `ati_structures:wither_keep` | ATi Structures Vanilla | overworld | ~70x70, h ~47 | 2 | 0 | 10 |  | 47.9 |
| `ati_structures:dark_tower` | ATi Structures Vanilla | overworld | ~70x70, h ~24 | 2 | 0 | 10 |  | 45.0 |
| `bloxysstructures:mothership` (?) | BloxysStructures | overworld | 137x96, h 75 | 15 | 0.1 | 1.2 | block bloxysstructures:altar_bloxy x1 | 51.2 |
| `nova_structures:end_lighthouse` | dungeons and taverns | end | ~52x52, h ~30 | 10 | 3 | 11 |  | 58.9 |
| `nova_structures:hamlet` | dungeons and taverns | nether | ~60x60, h ~20 | 20 | 1 | 107 |  | 57.4 |
| `nova_structures:nether_skeleton_tower_crimson` | dungeons and taverns | nether | ~89x89, h ~31 | 22 | 0 | 10 |  | 57.4 |
| `nova_structures:nether_skeleton_tower_warped` | dungeons and taverns | nether | ~89x89, h ~31 | 22 | 0 | 11 |  | 57.4 |
| `nova_structures:nether_skeleton_tower_soul` | dungeons and taverns | nether | ~89x89, h ~31 | 22 | 0 | 9.9 |  | 57.3 |
| `nova_structures:jungle_ruins` | dungeons and taverns | overworld | ~135x135, h ~32 | 39 | 0 | 555 |  | 56.0 |
| `nova_structures:badlands_miner_outpost` | dungeons and taverns | overworld | ~112x112, h ~26 | 39 | 0 | 174 |  | 55.3 |
| `minecraft:stronghold` | dungeons and taverns stronghold overhaul (replaces vanilla) | overworld | ~133x133, h ~45 | 446 | 0.4 | 26 |  | 67.3 |
| `epic:small_sand_dungeon` | epic structures dungeons | overworld | 47x47, h 47 | 1 | 16 | 36 |  | 55.6 |
| `epic:small_plains_dungeon` | epic structures dungeons | overworld | 48x48, h 44 | 1 | 20 | 50 |  | 55.5 |
| `illagerinvasion:labyrinth` | Illager Invasion | overworld | ~55x55, h ~62 | 30 | 0 | 5.2 |  | 51.4 |
| `incendium:nether_reactor` | Incendium | nether | ~91x91, h ~48 | 6 | 0 | 16 |  | 59.4 |
| `incendium:piglin_village` (?) | Incendium | nether | ~95x95, h ~40 | 42 | 0 | 94 |  | 55.7 |
| `incendium:abandoned_tower` | Incendium | nether | ~64x64, h ~44 | 14 | 0 | 19 |  | 52.4 |
| `incendium:ruined_lab` | Incendium | nether | 51x52, h 34 | 1 | 0 | 16 |  | 45.1 |
| `idas:tinkers_workshop` | Integrated Dungeons and Structures | overworld | ~57x57, h ~44 | 8 | 1.4 | 12 | quark:forgotten (mini), quark:forgotten (mini, spawner) | 52.2 |
| `idas:ancient_portal/nether_ancient_portal` | Integrated Dungeons and Structures | nether | ~46x46, h ~35 | 2 | 6 | 8 |  | 50.6 |
| `idas:hunters_cabin` | Integrated Dungeons and Structures | overworld | 26x31, h 19 | 1 | 4 | 10 |  | 47.5 |
| `idas:apothecary_abode` | Integrated Dungeons and Structures | overworld | ~49x49, h ~39 | 2 | 3 | 7 |  | 47.4 |
| `cataclysm:abandoned_temple` | L_Ender's Cataclysm 1.21.1 | overworld | ~48x48, h ~23 | 7 | 0 | 6 | cataclysm:aptrgangr (mini) | 56.7 |
| `cataclysm:abandoned_village` (?) | L_Ender's Cataclysm 1.21.1 | overworld | ~48x48, h ~20 | 6 | 0 | 24 |  | 51.5 |
| `minecraft:fortress` | Minecraft (vanilla, not parsed) | nether | ~150x150, h ~30 | 0 | 1-2 | ~3 |  |  |
| `minecraft:trial_chambers` | Minecraft (vanilla, not parsed) | overworld | ~130x130, h ~40 | 0 | ~15 (trial) | ~20 (vaults, pots) |  |  |
| `mes:mega_ship_deepslate` | MoogsEndStructures universal | end | ~68x68, h ~48 | 6 | 0 | 83 |  | 56.4 |
| `mes:mega_ship_crashed_2` | MoogsEndStructures universal | end | ~72x72, h ~48 | 4 | 3 | 8 |  | 51.4 |
| `mes:mega_ship_crashed_deepslate` | MoogsEndStructures universal | end | ~74x74, h ~48 | 4 | 3 | 6 |  | 48.7 |
| `mes:mega_ship_crashed` | MoogsEndStructures universal | end | ~72x72, h ~48 | 4 | 3 | 6 |  | 48.4 |
| `mns:hanging_spire` | MoogsNetherStructures universal | nether | ~30x30, h ~48 | 4 | 7 | 14 |  | 57.6 |
| `mvs:red_tower` | MoogsVoyagerStructures universal | overworld | ~58x58, h ~48 | 3 | 0 | 53 |  | 57.2 |
| `mvs:cathedral` | MoogsVoyagerStructures universal | overworld | ~63x63, h ~32 | 30 | 8.3 | 96 |  | 56.7 |
| `mvs:ocean_tower` | MoogsVoyagerStructures universal | overworld | 32x30, h 44 | 1 | 14 | 16 |  | 51.2 |
| `mvs:jungle_tower` | MoogsVoyagerStructures universal | overworld | ~78x78, h ~47 | 3 | 4 | 4 |  | 49.3 |
| `repurposed_structures:ancient_city_ocean` | Repurposed Structures | overworld | ~110x110, h ~31 | 59 | 0 | 5.5 |  | 59.1 |
| `repurposed_structures:fortress_jungle` | Repurposed Structures | overworld | ~95x95, h ~17 | 17 | 3 | 8.1 |  | 58.9 |
| `repurposed_structures:mineshaft_basalt` | Repurposed Structures | nether | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_birch` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_crimson` | Repurposed Structures | nether | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_dark_forest` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_desert` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_end` | Repurposed Structures | end | ~94x94, h ~10 | 15 | 22 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_icy` | Repurposed Structures | overworld | ~94x94, h ~10 | 15 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_jungle` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_nether` | Repurposed Structures | nether | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_ocean` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_savanna` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_soul` | Repurposed Structures | nether | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_stone` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_swamp` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_taiga` | Repurposed Structures | overworld | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:mineshaft_warped` | Repurposed Structures | nether | ~94x94, h ~10 | 14 | 12 | 0 |  | 56.7 |
| `repurposed_structures:ancient_city_nether` | Repurposed Structures | nether | ~110x110, h ~32 | 57 | 0.1 | 5 |  | 53.8 |
| `repurposed_structures:monument_desert` | Repurposed Structures | overworld | ~68x68 (all 23 pieces), h ~22 | 23 | 0 | 8 |  | 53.8 |
| `repurposed_structures:monument_icy` | Repurposed Structures | overworld | ~68x68 (all 23 pieces), h ~22 | 23 | 0 | 8 |  | 53.8 |
| `repurposed_structures:monument_jungle` | Repurposed Structures | overworld | ~68x68 (all 23 pieces), h ~22 | 23 | 0 | 8 |  | 53.8 |
| `repurposed_structures:monument_nether` | Repurposed Structures | nether | ~68x68 (all 23 pieces), h ~22 | 23 | 0 | 8 |  | 53.8 |
| `repurposed_structures:mansion_birch` | Repurposed Structures | overworld | ~82x82 (all 74 pieces), h ~22 | 74 | 1 | 79 |  | 53.1 |
| `repurposed_structures:mansion_desert` | Repurposed Structures | overworld | ~82x82 (all 74 pieces), h ~22 | 74 | 1 | 79 |  | 53.1 |
| `repurposed_structures:mansion_jungle` | Repurposed Structures | overworld | ~82x82 (all 74 pieces), h ~22 | 74 | 1 | 79 |  | 53.1 |
| `repurposed_structures:mansion_mangrove` | Repurposed Structures | overworld | ~82x82 (all 74 pieces), h ~22 | 74 | 1 | 79 |  | 53.1 |
| `repurposed_structures:mansion_oak` | Repurposed Structures | overworld | ~82x82 (all 74 pieces), h ~22 | 74 | 1 | 79 |  | 53.1 |
| `repurposed_structures:mansion_savanna` | Repurposed Structures | overworld | ~82x82 (all 74 pieces), h ~22 | 74 | 1 | 79 |  | 53.1 |
| `repurposed_structures:mansion_snowy` | Repurposed Structures | overworld | ~82x82 (all 74 pieces), h ~22 | 74 | 1 | 78 |  | 53.1 |
| `repurposed_structures:mansion_taiga` | Repurposed Structures | overworld | ~82x82 (all 74 pieces), h ~22 | 74 | 1 | 79 |  | 53.1 |
| `repurposed_structures:village_warped` (?) | Repurposed Structures | nether | ~94x94, h ~14 | 113 | 0 | 7.7 |  | 48.8 |
| `repurposed_structures:village_crimson` (?) | Repurposed Structures | nether | ~94x94, h ~14 | 113 | 0 | 7.7 |  | 48.7 |
| `repurposed_structures:outpost_end` | Repurposed Structures | end | ~64x64, h ~30 | 12 | 0 | 4 |  | 47.8 |
| `stellarity:old_stronghold` (?) | Stellarity | overworld |  | 0 | 0 | 0 |  | 0.0 |
| `minecraft:end_city` | Stellarity (replaces vanilla) | end | ~55x55 (all 20 pieces), h ~32 | 20 | 0 | 0 |  | 29.8 |
| `towns_and_towers:exclusives/village_piglin` (?) | Towns and Towers | none (no biomes) | ~83x83, h ~18 | 28 | 0 | 44 |  | 56.0 |
| `dungeons_arise:abandoned_temple` | When Dungeons Arise | overworld | ~142x142, h ~48 | 11 | 0 | 4 |  | 59.0 |
| `betterdungeons:zombie_dungeon` | YUNG's Better Dungeons | overworld | ~145x145, h ~15 | 69 | 1.3 | 16 |  | 57.7 |
| `betterdungeons:spider_dungeon` (?) | YUNG's Better Dungeons | overworld |  | 0 | 0 | 0 |  | 0.0 |

#### Grade 2 (38)

| Structure | Mod | Where | Size (est.) | Pieces | Spawners | Loot | Boss | Score |
|---|---|---|---|---|---|---|---|---|
| `ati_structures:spider_nest` | ATi Structures Vanilla | overworld | 45x45, h 32 | 1 | 0 | 8 |  | 40.3 |
| `ati_structures:mud_tower` | ATi Structures Vanilla | overworld | ~68x68, h ~25 | 2 | 0 | 3 |  | 39.1 |
| `ati_structures:gnome_hut` | ATi Structures Vanilla | overworld | 24x23, h 41 | 2 | 0 | 8 |  | 36.0 |
| `ati_structures:wither_cavern` | ATi Structures Vanilla | overworld | 45x45, h 45 | 1 | 0 | 5 |  | 35.4 |
| `ati_structures:underground_monument` | ATi Structures Vanilla | overworld | 45x45, h 11 | 1 | 0 | 5 |  | 33.1 |
| `ati_structures:jungle_settlement` (?) | ATi Structures Vanilla | overworld | 48x48, h 17 | 1 | 0 | 32 |  | 32.1 |
| `born_in_chaos_v1:observation_tower_forest` | Born in Chaos  | overworld | 13x13, h 48 | 1 | 3 | 5 | born_in_chaos_v1:door_knight_not_despawn (mini) | 34.8 |
| `born_in_chaos_v1:observation_tower_plains` | Born in Chaos  | overworld | 13x13, h 48 | 1 | 3 | 5 | born_in_chaos_v1:door_knight_not_despawn (mini) | 34.8 |
| `nova_structures:end_ship` | dungeons and taverns | end | ~48x48, h ~32 | 122 | 0.2 | 9.4 |  | 40.4 |
| `epic:epic_temple_ruin` | Epic Jungle Temples | overworld | ~41x41, h ~45 | 50 | 0.4 | 5.7 |  | 36.7 |
| `friendsandfoes:iceologer_cabin` | Friends&Foes | overworld | ~24x24, h ~8 | 6 | 0 | 4 | friendsandfoes:iceologer (mini) | 33.4 |
| `illagerinvasion:illager_fort` | Illager Invasion | overworld | ~28x28, h ~30 | 4 | 0 | 4 |  | 38.6 |
| `incendium:quartz_kitchen` | Incendium | nether | 32x64, h 36 | 1 | 0 | 10 |  | 41.8 |
| `idas:frozen_crypt` | Integrated Dungeons and Structures | overworld | ~36x36, h ~15 | 2 | 5 | 4 |  | 37.5 |
| `idas:ancient_portal/ancient_portal` | Integrated Dungeons and Structures | overworld | ~46x46, h ~35 | 2 | 2 | 6 |  | 35.6 |
| `idas:sunken_ship/sunken_ship` | Integrated Dungeons and Structures | overworld | 17x45, h 28 | 2 | 2 | 8.7 |  | 32.4 |
| `idas:sunken_ship/sunken_ship_coral` (?) | Integrated Dungeons and Structures | overworld | 17x45, h 28 | 1 | 1 | 9 |  | 31.9 |
| `idas:wizard_tower` | Integrated Dungeons and Structures | overworld | ~35x35, h ~42 | 6 | 1.3 | 4.3 |  | 30.2 |
| `minecraft:mineshaft` | Minecraft (vanilla, not parsed) | overworld | ~200x200, h ~30 | 0 | several | several |  |  |
| `minecraft:mineshaft_mesa` | Minecraft (vanilla, not parsed) | overworld | ~200x200, h ~30 | 0 | several | several |  |  |
| `mes:mega_ship` | MoogsEndStructures universal | end | ~73x73, h ~48 | 9 | 0 | 0 |  | 39.7 |
| `mes:phantom_citadel` | MoogsEndStructures universal | end | 35x34, h 34 | 1 | 4 | 3 |  | 32.4 |
| `mowziesmobs:umvuthana_grove` (?) | Mowzie's Mobs | overworld | ~32x32 (all 14 pieces), h ~17 | 14 | 0 | 0 | marker umvuthi | 33.9 |
| `repurposed_structures:pyramid_end` | Repurposed Structures | end | ~24x24, h ~15 | 2 | 4 | 5 |  | 38.1 |
| `repurposed_structures:city_nether` (?) | Repurposed Structures | nether | ~30x30, h ~21 | 42 | 0 | 2 |  | 30.3 |
| `repurposed_structures:pyramid_flower_forest` | Repurposed Structures | overworld | ~30x30, h ~15 | 2 | 0 | 4 |  | 30.1 |
| `structory:taiga_ruin_underground` | Structory | overworld | ~21x21, h ~17 | 25 | 0 | 6.9 |  | 33.6 |
| `terralith:mage_complex` | Terralith | overworld | ~29x29, h ~58 | 11 | 0 | 5 |  | 42.8 |
| `terralith:mage_tower` | Terralith | overworld | ~24x24, h ~58 | 5 | 0 | 4 |  | 35.8 |
| `terralith:mage_tower_autumn` | Terralith | overworld | ~24x24, h ~58 | 5 | 0 | 4 |  | 35.8 |
| `terralith:mage_tower_spring` | Terralith | overworld | ~24x24, h ~58 | 5 | 0 | 4 |  | 35.8 |
| `terralith:mage_tower_summer` | Terralith | overworld | ~24x24, h ~58 | 5 | 0 | 4 |  | 35.8 |
| `terralith:mage_tower_winter` | Terralith | overworld | ~24x24, h ~58 | 5 | 0 | 4 |  | 35.8 |
| `graveyard:lich_prison` (?) | The Graveyard | overworld | 48x48, h 48 | 1 | 0 | 0 | block graveyard:altar x1, block graveyard:altar_center x3, block gr... | 33.0 |
| `graveyard:small_desert_graveyard` (?) | The Graveyard | overworld | 27x20, h 17 | 1 | 2 | 14 |  | 31.9 |
| `graveyard:haunted_house` (?) | The Graveyard | overworld | ~34x34, h ~29 | 2 | 4 | 34 |  | 13.8 |
| `threateningly_mobs:worm_nest` | Threateningly Mobs | overworld | ~40x40, h ~21 | 5 | 6.1 | 2.1 |  | 44.7 |
| `threateningly_mobs:saintpalace` (?) | Threateningly Mobs | overworld | ~66x66, h ~24 | 3 | 0 | 0 | block threateningly_mobs:saint_summon_altar x1 | 40.4 |

#### Grade 1 (29)

| Structure | Mod | Where | Size (est.) | Pieces | Spawners | Loot | Boss | Score |
|---|---|---|---|---|---|---|---|---|
| `ati_structures:underwater_dungeon` | ATi Structures Vanilla | overworld | 15x15, h 10 | 1 | 1 | 6 |  | 28.0 |
| `ati_structures:silverfish_nest` | ATi Structures Vanilla | overworld | 15x15, h 10 | 1 | 1 | 2 |  | 17.0 |
| `bloxysstructures:battletower` | BloxysStructures | overworld | ~29x29, h ~6 | 45 | 2.3 | 0 |  | 21.0 |
| `dungeons_plus:frozen_dungeon` | dungeons | overworld | 23x15, h 14 | 3 | 1 | 8 |  | 24.4 |
| `dungeons_plus:cold_dungeon` | dungeons | overworld | 23x15, h 11 | 3 | 1 | 8 |  | 24.0 |
| `dungeons_plus:mouldy_dungeon` | dungeons | overworld | 13x13, h 13 | 3 | 1 | 6 |  | 19.9 |
| `dungeons_plus:deepwater_dungeon` | dungeons | overworld | 13x13, h 12 | 3 | 1 | 6 |  | 19.8 |
| `dungeons_plus:webbed_dungeon` | dungeons | overworld | 15x11, h 11 | 3 | 1 | 6 |  | 19.6 |
| `dungeons_plus:muddy_dungeon` | dungeons | overworld | 17x15, h 11 | 3 | 1 | 5 |  | 18.9 |
| `dungeons_plus:lush_dungeon` | dungeons | overworld | 13x13, h 10 | 3 | 1 | 5 |  | 18.0 |
| `dungeons_plus:dusty_tomb` | dungeons | overworld | 13x11, h 11 | 3 | 1 | 4 |  | 16.4 |
| `dungeons_plus:scorched_tomb` | dungeons | overworld | 13x11, h 11 | 3 | 1 | 2 |  | 13.4 |
| `explorify:mausoleum` | Explorify | overworld | 11x11, h 12 | 2 | 1 | 2 |  | 13.3 |
| `idas:nexus` | Integrated Dungeons and Structures | overworld | 58x57, h 24 | 6 | 1 | 0 |  | 23.4 |
| `minecraft:monster_room (feature)` | Minecraft (vanilla, not parsed) | overworld | 7x7, h 6 | 1 | 1 | 1-2 |  |  |
| `mvs:small_pillager_tower` | MoogsVoyagerStructures universal | overworld | 13x13, h 27 | 1 | 2 | 6 |  | 14.6 |
| `repurposed_structures:temple_nether_warped` | Repurposed Structures | nether | 12x15, h 14 | 1 | 1 | 11 |  | 26.1 |
| `repurposed_structures:pyramid_badlands` | Repurposed Structures | overworld | ~22x22, h ~15 | 2 | 2 | 4 |  | 24.2 |
| `repurposed_structures:pyramid_snowy` | Repurposed Structures | overworld | ~22x22, h ~15 | 2 | 2 | 4 |  | 24.2 |
| `repurposed_structures:temple_nether_crimson` | Repurposed Structures | nether | 12x15, h 14 | 1 | 1 | 7 |  | 21.6 |
| `repurposed_structures:temple_nether_soul` | Repurposed Structures | nether | 12x15, h 14 | 1 | 1 | 7 |  | 21.6 |
| `repurposed_structures:temple_nether_wasteland` | Repurposed Structures | nether | 12x15, h 14 | 1 | 1 | 6 |  | 20.1 |
| `repurposed_structures:temple_nether_basalt` | Repurposed Structures | nether | 12x15, h 15 | 1 | 1 | 5 |  | 18.7 |
| `repurposed_structures:pyramid_nether` | Repurposed Structures | nether | 21x21, h 13 | 1 | 2 | 1 |  | 17.4 |
| `terralith:underground/frosted_dungeon` | Terralith | overworld | 25x25, h 20 | 1 | 1 | 6 |  | 23.8 |
| `threateningly_mobs:dracoscorpius_nest` | Threateningly Mobs | overworld | 12x12, h 5 | 1 | 4 | 4 |  | 24.6 |
| `threateningly_mobs:distortion_dungeon` | Threateningly Mobs | overworld | 11x11, h 6 | 1 | 4 | 2 |  | 21.5 |
| `betterdungeons:small_dungeon` | YUNG's Better Dungeons | overworld | ~11x11, h ~7 | 16 | 1 | 9.3 |  | 28.3 |
| `betterdungeons:small_nether_dungeon` | YUNG's Better Dungeons | nether | ~13x13, h ~13 | 83 | 1 | 2.4 |  | 20.8 |

## For the owner to decide

Each line is the tool's best guess and the question to answer. 55 in total.

| Structure | Mod | Best guess | Why unclear | Question |
|---|---|---|---|---|
| `ati_structures:ancient_vessel` | ATi Structures Vanilla | raid 5 | boss in a small structure | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `ati_structures:jungle_settlement` | ATi Structures Vanilla | raid 2 | most piece files missing | Piece files were not found. Class by hand. |
| `bloxysstructures:mothership` | BloxysStructures | raid 3 | boss only hinted by a block or marker | Is there a real boss fight here? If yes it is a raid of grade 4 or 5. |
| `bosses_of_mass_destruction:gauntlet_arena` | Bosses of Mass Destruction | raid 5 | boss in a small structure; wakes from a block | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `bosses_of_mass_destruction:lich_tower` | Bosses of Mass Destruction | raid 5 | boss in a small structure; summoned at an altar | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `bosses_of_mass_destruction:obsidilith_arena` | Bosses of Mass Destruction | raid 5 | boss in a small structure; summoned at an altar | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `bosses_of_mass_destruction:void_blossom` | Bosses of Mass Destruction | raid 5 | boss in a small structure; cave built by code, graded from knowledge | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `dungeoncrawl:dungeon` | Dungeon Crawl | raid 4 | built by code: many floors, spawners and loot, no boss; graded from knowledge | Graded from what the mod is known to build, not from data. Confirm. |
| `minecraft:ancient_city` | dungeons and taverns ancient city overhaul (replaces vanilla) | raid 4 | the Warden is summoned by noise, not a set boss fight | Confirm the class and the grade. |
| `epic:epic_temple` | Epic Jungle Temples | raid 4 | village signs but 8 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `epic:epic_temple_large` | Epic Jungle Temples | raid 4 | village signs but 23 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `epic:large_ice_dungeon` | epic structures dungeons | raid 4 | village signs but 38 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `epic:large_sand_dungeon` | epic structures dungeons | raid 4 | village signs but 39 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `epic:medium_plains_dungeon` | epic structures dungeons | raid 4 | village signs but 33 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `epic:large_igloo` | epic structures igloo | scenery | village signs but a strong monster | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `epic:witch_hut` | Epic Witch Huts | raid 4 | village signs but 14 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `friendsandfoes:illusioner_shack` | Friends&Foes | scenery | village signs but a strong monster | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `incendium:piglin_village` | Incendium | raid 3 | named a village but hostile | A hostile village. Raid, site or scenery? |
| `idas:collectors_museum` | Integrated Dungeons and Structures | raid 4 | village signs but 14 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `idas:pillager_fortress` | Integrated Dungeons and Structures | raid 4 | village signs but 14 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `idas:sunken_ship/sunken_ship_coral` | Integrated Dungeons and Structures | raid 2 | score on the raid/site line | Small but dangerous. Raid (grade 2) or just a site? |
| `cataclysm:abandoned_village` | L_Ender's Cataclysm 1.21.1 | raid 3 | named a village but hostile | A hostile village. Raid, site or scenery? |
| `cataclysm:amethyst_nest` | L_Ender's Cataclysm 1.21.1 | site | score on the raid/site line | Small but dangerous. Raid (grade 1 or 2) or just a site? |
| `cataclysm:desert_occupied_village` | L_Ender's Cataclysm 1.21.1 | scenery | village signs but a strong monster | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `cataclysm:desert_temple` | L_Ender's Cataclysm 1.21.1 | scenery | village signs but a strong monster | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `legendary_monsters:frostbitten_temple` | legendary_monsters | raid 5 | boss in a small structure | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `legendary_monsters:lava_eater_spawn` | legendary_monsters | site | boss in the open, no dungeon around it | A boss standing in the open. World boss site, or a grade 5 raid? |
| `legendary_monsters:mossy_temple` | legendary_monsters | raid 5 | boss in a small structure | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `legendary_monsters:ruined_pyramid` | legendary_monsters | raid 5 | boss in a small structure | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `legendary_monsters:skeletosaurus_nest` | legendary_monsters | raid 5 | boss in a small structure | A boss in a small place. Boss seat (5), small raid, or summoned boss only? |
| `legendary_monsters:warped_fungussus_nest` | legendary_monsters | site | boss in the open, no dungeon around it | A boss standing in the open. World boss site, or a grade 5 raid? |
| `mes:enderwatch_tower` | MoogsEndStructures universal | site | score on the raid/site line | Small but dangerous. Raid (grade 1 or 2) or just a site? |
| `mowziesmobs:frostmaw_spawn` | Mowzie's Mobs | site | boss in the open, no dungeon around it | A boss standing in the open. World boss site, or a grade 5 raid? |
| `mowziesmobs:umvuthana_grove` | Mowzie's Mobs | raid 2 | boss only hinted by a block or marker | Is there a real boss fight here? If yes it is a raid of grade 4 or 5. |
| `mowziesmobs:wrought_chamber` | Mowzie's Mobs | site | boss in the open, no dungeon around it | A boss standing in the open. World boss site, or a grade 5 raid? |
| `repurposed_structures:city_nether` | Repurposed Structures | raid 2 | score on the raid/site line | Small but dangerous. Raid (grade 2) or just a site? |
| `repurposed_structures:village_crimson` | Repurposed Structures | raid 3 | named a village but hostile | A hostile village. Raid, site or scenery? |
| `repurposed_structures:village_ocean` | Repurposed Structures | raid 4 | named a village but hostile | A hostile village. Raid, site or scenery? |
| `repurposed_structures:village_warped` | Repurposed Structures | raid 3 | named a village but hostile | A hostile village. Raid, site or scenery? |
| `sgexpansion:abyssal_vault` | Silent Gear Expansion | raid 5 | no piece data (built by code); the mod tags one boss per place | Built by code, nothing to measure. Raid, site or scenery? |
| `sgexpansion:drowned_reliquary` | Silent Gear Expansion | raid 5 | no piece data (built by code); the mod tags one boss per place | Built by code, nothing to measure. Raid, site or scenery? |
| `sgexpansion:infernal_forge` | Silent Gear Expansion | raid 5 | no piece data (built by code); the mod tags one boss per place | Built by code, nothing to measure. Raid, site or scenery? |
| `sgexpansion:storm_spire` | Silent Gear Expansion | raid 5 | no piece data (built by code); the mod tags one boss per place | Built by code, nothing to measure. Raid, site or scenery? |
| `stellarity:old_stronghold` | Stellarity | raid 3 | the vanilla stronghold builder reused; graded from knowledge | Graded from what the mod is known to build, not from data. Confirm. |
| `graveyard:haunted_house` | The Graveyard | raid 2 | village signs but 4 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `graveyard:lich_prison` | The Graveyard | raid 2 | boss only hinted by a block or marker | Is there a real boss fight here? If yes it is a raid of grade 4 or 5. |
| `graveyard:small_desert_graveyard` | The Graveyard | raid 2 | score on the raid/site line | Small but dangerous. Raid (grade 2) or just a site? |
| `threateningly_mobs:saintpalace` | Threateningly Mobs | raid 2 | boss only hinted by a block or marker | Is there a real boss fight here? If yes it is a raid of grade 4 or 5. |
| `threateningly_mobs:titan_summon_altar` | Threateningly Mobs | site | boss only hinted by a block or marker | Is there a real boss fight here? If yes it is a raid of grade 4 or 5. |
| `threateningly_mobs:underwater_altar` | Threateningly Mobs | site | boss only hinted by a block or marker | Is there a real boss fight here? If yes it is a raid of grade 4 or 5. |
| `towns_and_towers:exclusives/village_piglin` | Towns and Towers | raid 3 | named a village but hostile; has no biomes, does not generate | A hostile village. Raid, site or scenery? |
| `dungeons_arise:bandit_village` | When Dungeons Arise | raid 4 | named a village but hostile | A hostile village. Raid, site or scenery? |
| `dungeons_arise:greenwood_pub` | When Dungeons Arise | raid 4 | village signs but 77 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `dungeons_arise:mushroom_village` | When Dungeons Arise | raid 4 | village signs but 31 spawners | Beds, a bell or villagers next to real danger. Raid or scenery? |
| `betterdungeons:spider_dungeon` | YUNG's Better Dungeons | raid 3 | built by code: a spider nest with spawners; graded from knowledge | Graded from what the mod is known to build, not from data. Confirm. |


## Overlap, and what the catalogue suggests cutting

These are suggestions from the data. Nothing was removed.

1. **Three mods build the same big underground maze.** Dungeon Crawl (1 structure, built by code), Deadly Deadly Dungeon (8, all grade 4) and Epic Structures Dungeons (12, 9 raids). Suggest cutting **Dungeon Crawl** first: it is the only one the catalogue cannot read, so its boundary and contents would have to be found another way. Then keep one of the other two.
2. **One-room dungeons come from four places.** Dungeons Plus (9 grade 1 rooms), YUNG's Better Dungeons (small and small nether dungeon), the vanilla monster room, and Repurposed Structures' nether temples (5). Suggest keeping YUNG's and the vanilla room and cutting **Dungeons Plus**, unless grade 1 variety is wanted.
3. **Repurposed Structures is mostly reskins.** 107 structures: 16 mineshafts, 8 mansions, 17 outposts, 11 pyramids, 14 villages. It gives 48 raids, 34 of them grade 3. Towns and Towers adds 31 more pillager outposts and Structory Towers 21 small towers. Suggest trimming Repurposed Structures by its own config (mineshafts, mansions and outposts first) instead of cutting it.
4. **When Dungeons Arise crowds grade 4.** 32 of its 40 structures land in grade 4, out of 113 grade 4 raids in total. The grades may need a finer split at the top, or its spacing raised.
5. **The ancient city exists five times.** Dungeons and Taverns' overhaul replaces the vanilla one, BloxysStructures ships a copy of the same 122 pieces for its own biome, and Repurposed Structures adds end, nether and ocean versions.
6. **Strongholds:** the Dungeons and Taverns overhaul replaces vanilla, Repurposed Structures adds nether and end ones, Stellarity adds an "old stronghold" and also defines `minecraft:stronghold`. Progression depends on this one; it needs a test in game.
7. **Legendary Monsters, Bosses of Mass Destruction and Threateningly Mobs put bosses in small places.** 13 of the unclear ones are a boss in a small or open structure. They do not overlap each other, but they decide how many grade 5 seats there are (35 now).
8. **Scenery overlap, not a raid problem:** villages come from vanilla, Towns and Towers (25), Repurposed Structures, Dungeons and Taverns, Epic Structures Villages, Better Village, Improved Village Placement, Underground Villages and Villages and Pillages.
9. **Mods with no structures at all:** Rotten Creatures, Grimoire of Gaia, Alex's Mobs, Mutant Monsters. They only add monsters, so the catalogue has no say on them.
10. **A jar for the wrong game version:** `Structory_26.2_v1.3.7.jar` is in the 1.21.1 pack. Its 15 structures were read, but check that it loads.

Raids outside the overworld: 50 in the Nether and 23 in the End (3 more generate in both the overworld and the End), 12 of them grade 5. RAIDS.md has not decided how those are placed.

## Not checked, and limits

- **Vanilla was not parsed.** The vanilla jar is not in the mods folder. The 30 vanilla rows are a fixed table from knowledge of the game, with no score. Four vanilla structures are replaced by pack mods and were parsed from those: ancient city, stronghold, swamp hut (Dungeons and Taverns overhauls) and end city (Stellarity). `minecraft:village_taiga` is redefined by Dungeons and Taverns but still uses vanilla pieces.
- **The vanilla dungeon is a feature, not a structure.** It has a row (`minecraft:monster_room (feature)`, grade 1) because RAIDS.md names it, but the structure hook cannot band it.
- **Code-built structures.** Where a mod builds in code, the tool matched piece files by name (Cataclysm, Mowzie's Mobs, Repurposed Structures mansions and monuments, Species, Alex's Caves). Their sizes add up all matched pieces, which is too large when the pieces are alternatives. Nothing could be measured for Dungeon Crawl, YUNG's spider dungeon, the Void Blossom cave, Stellarity's old stronghold and the four Silent Gear Expansion places.
- **Bosses spawned by code are not seen.** A boss shows only if it is saved in a piece, named by a spawner, or hinted by an altar block or marker. Cataclysm's arenas were set by hand for this reason. Any other mod doing the same would be missed.
- **Alex's Caves caverns are biomes, not structures.** The catalogue cannot see them. Its 9 terrain shapers (volcano, acid pit and so on) are listed as scenery. Its ruins and huts (deep one ruins, forlorn huts, toxic and magnetic ruins, caveman houses) are placed by biome code and have no structure entry.
- **Sizes are estimates,** as explained above. Spawner and loot counts for big jigsaws can be far off in either direction. Tall towers are underestimated, since the fill rule works on area.
- **Loot** counts containers that carry a loot table. Suspicious sand and gravel are not counted. Chests filled by code or by data markers are missed.
- **Processors and configs are not read.** A processor list can swap blocks at generation. Mods with config files (Repurposed Structures, Towns and Towers, Integrated Dungeons and Structures, Sparse Structures) can change spacing or switch structures off. Sparse Structures multiplies all spacing; the numbers here are the raw ones.
- **Spacing** comes from the structure set in the same jar where there is one. Several mods redefine `minecraft:villages` and other vanilla sets; which one wins depends on load order.
- **13 structures are in no structure set** (Improved Village Placement's small villages, Stellarity's old stronghold and others). They may be placed another way or not at all. 8 structures have an empty biome list and do not generate; their `reason` says so.
- **Village signs can mislead.** Beds, bells and workstations are also decoration. The 15 "village signs with danger" cases are in the owner's list.
- **Deadly Deadly Dungeon:** its spawner pieces are template pool pieces, not structures, so they were never counted on their own. Its 8 real structures are listed.
- **Mod names** come from each jar's own metadata or file name, so some read oddly ("dungeons" is Dungeons Plus, "L_Ender's Cataclysm 1.21.1" is Cataclysm).

### Skipped


- idas:ars_nouveau/archmages_tower (Integrated Dungeons and Structures): needs a mod that is not in the pack
- idas:iceandfire/dread_citadel (Integrated Dungeons and Structures): needs a mod that is not in the pack
- idas:iceandfire/sirens_cove (Integrated Dungeons and Structures): needs a mod that is not in the pack

### Files that could not be parsed

- JSON not parsed: dungeons-and-taverns-v4.4.4.jar data/minecraft/worldgen/template_pool/illager_mansion/illager_mansion_room_basement.json (unexpected 'i' at 234)

## Added since the catalogue (checked 2026-12-21)
Of the pack's 920 structures, five were not in the catalogue. All five are **scenery** (no raid):
- `saintsdragons:ignivorus_roost`, `saintsdragons:varasuchus_roost`: dragon roosts. A raid would force the player to kill the dragons they come to tame.
- `saintsdragons:ivy_house`: home of a friendly character (the "meet Ivy" advancement).
- `saintsdragons:draconian_nucleus`: where the Draconian swarm is summoned and fought through Saint's Dragons' own event. Worth a second look after play: if the swarm fight is a real dungeon, list it as a drakes raid of grade 4.
- `moogs_structures:houses/barn`: a farm building.
