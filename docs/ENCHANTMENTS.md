# Enchantments

Owner, 2026-12-25: "i want them to have no overlaps or stupid enchantments just cool ones". The keep and remove list was okayed the same day ("yes thats perfect").

The pack's mods add about 233 usable enchantments. 158 stay, 75 are out of circulation since Solo Leveling 2.70.0.

## How it works
- The list is one file: `src/main/resources/data/solo_leveling/tags/enchantment/retired.json`. Take a line out to bring one back, add a line to retire another. A datapack can change it too.
- `Retired.java` does the work. No mod is removed and no enchantment is deleted: **gear that has one keeps it**, and `/enchant` still knows them.
- Enchanting table, trades, random loot, mob gear: `TagLoaderMixin` takes the list out of the game's own seven tags after every mod's files.
- Loot tables that name one directly: `CommonHooksMixin` strips it from the loot. Loot left with no enchantment gets one still in use, never a curse. Broken blocks are skipped, since they may hand back a player's own item.
- Smithing results: `SmithingTransformRecipeMixin` (only Lushier's Veronze tools, which came with Germination).
- Creative menu: their books are hidden.
- Not covered: items placed ready-made inside a structure or handed out by a command.

## Left alone
Alex's Caves and Alex's Mobs, Silent Gear Expansion, Spell Power, Spell Engine, Critical Strike, Species, Supplementaries, Backstabbing, Guardbreaker. Also the ones mods use inside their own items and bosses: Stellarity's lockets, Daybroken, Draconic, Soul Harvest, Infernal Infusion and Mighty Wind; Dungeons and Taverns' boss_behaviour, shulker_boss and shulker_miniboss. Never retire those.

## Which one won
| Effect | Kept |
|---|---|
| Life steal, poison, reach, attack speed, XP, magnet, night vision, vein miner, health | NeoEnchant |
| Wither | Wither Coated (melee), Ender Zoology Withering (bow) |
| Soulbound | Silent Gear Expansion |
| Smelting | Silent Gear Expansion's Magma Touch |
| Timber | none: Tree Harvester does it |
| Speed and step | Traveler |
| Sun repair | Photosynthesis |
| Elytra armour | Plated |

## Level 10 is the top (Solo Leveling 2.82.4, installed 2026-12-27 20:16)
Owner, 2026-12-27, after playing with level 10 enchantments and Equilibrium armour ("the entirety of the game was a doozy"): "globally level 10 enchants is more then good enough", and "cap them lower to not have redundant levels". This replaces "unlimited" below.
- `Limitless.TOP` = 10, on the anvil and at the enchanting table. The rest of the two sections below still holds (books, prices, shelves).
- **Protection enchantments stop at most 70% of a blow for a hunter** (`Limitless.PROTECTION_LIMIT`, `LivingEntityMixin`); the game's limit is 80%. A full set of Protection IV still stops 64%. Falls keep 80%, creatures too.
- Lower tops, where more levels would do nothing (`Limitless.USEFUL`):

| Enchantment | Top | Why |
|---|---|---|
| Protection | 5 | V on four pieces reaches the 70% |
| Swift Sneak | 5 | as fast as walking |
| Feather Falling | 7 | reaches the 80% against falls by itself |
| Thorns, Repellent, Life Steal | 7 | 15% a level: works on every blow |
| Breach | 7 | 15% a level: goes through all armour |

- At their own maximum, by `capped.json`: Fire, Blast, Projectile and Magic Protection (4; each level counts double), Depth Strider (3), Kinetic Protection (5).
- Choice: a higher level already on an item or book is kept. Its Protection is still held to the 70%.
- Compiled only: the changed self-test checks have not been run, nor a game (owner: "you dont gotta test this").
- **Watch in play:** Life+ X gives 20 health a piece, 80 on a full set. It excludes Protection.

## No limit (Solo Leveling 2.71.0; replaced 2026-12-27, see above)
Owner, 2026-12-25: "i want to have enchantments go unlimited", "Yes, build it".
- On an anvil two equal levels make the next one, past the maximum. The game itself stores nothing above 255. `Limitless.java`, `AnvilMenuMixin`.
- Never "Too Expensive"; `AnvilScreenMixin` shows the price. An item's earlier anvil work adds at most 20 levels to the price (choice: it doubles each time and would end combining at about ten). What grows is the enchantment's own cost and the material: every level takes twice as many books.
- A stack of items still cannot be enchanted at once: one book would do all of it.
- One-level enchantments stay at one. So do those in `data/solo_leveling/tags/enchantment/capped.json`: those made for fixed levels (Alex's Caves, Silent Gear Expansion, Species, straddleboards, special effects run by functions), and Lure, Quick Charge, Frost Walker, Lava Walker, Harvest and Scyther, which break or clear huge areas higher up. A level already past the maximum is kept.
- Quark's Ancient Tomes and Matrix Enchanting go off with this version ("screw the puzzle table"); they are off in `pack/config/quark-common.toml`.
- **Watch in play:** high Sharpness and Protection against the balance targets.

## The enchanting table without a limit (Solo Leveling 2.72.0, with Iron Bookshelves 1.21.1-1.4.13)
Owner, 2026-12-25: "yes lets remove the minecraft table limit to unlimited to roll crazy enchants with iron bookshelves".
- Iron Bookshelves (Modrinth, checksum good, no dependencies, no mixins) only adds shelves of more power: iron 2, gold 3, diamond 5, emerald 6, obsidian 7, crying obsidian 8, netherite 10; set in its own config.
- `EnchantmentHelperMixin`: the table counts all shelf power, not 15. Offers up to 30 roll exactly as in the plain game.
- `Limitless.roll` (`EnchantmentMenuMixin`) for offers above 30: past an enchantment's maximum, one more level for each 10 of the offer (more where the enchantment itself climbs in bigger steps). So roughly level = offer / 10: 50 gives V, 100 X, 150 XV, 300 XXVIII to XXX. One-level and capped ones stay at their maximum, retired ones never come.
- Loot, trades and mob gear roll as before.
- Price (choice): the player needs the levels of the offer, as always, and pays 1, 2 or 3 plus one for every 10 above 30: 15 for an offer of 150, 30 for 300.
- Mean offers, worked out: 15 plain shelves 6/13/30; 15 diamond 26/53/150; 15 netherite 51/104/300.
- **Watch in play:** Life+, Reach and Attack Speed at X and above. To tame one, add it to `capped.json`; to slow all, raise `Limitless.LEAST_STEP`.

## The 75

`agility_enchantment:agility`, `anti_knockback_enchantment:anti_knockback`, `attack_speed_enchantment:attack_speed`, `bloxysstructures:purple_poison_enchantment`, `burnless_enchantment:burnless`, `deeper_dark:darkspeed`, `deeper_dark:safefall`, `downfall_enchantment:downfall`, `dungeons_arise:lolths_curse`, `dungeons_arise:voltaic_shot`, `enchantplus:armor/venom_protection`, `enchantplus:axe/timber`, `enchantplus:boots/agility`, `enchantplus:boots/step_assist`, `enchantplus:bow/breezing_arrow`, `enchantplus:bow/rebound`, `enchantplus:durability/curse_of_breaking`, `enchantplus:durability/curse_of_enchant`, `enchantplus:elytra/armored`, `enchantplus:helmet/auto_feed`, `enchantplus:hoe/seiors_oblivion`, `enchantplus:leggings/dwarfed`, `enchantplus:leggings/leaping`, `enchantplus:leggings/oversize`, `enchantplus:mace/striker`, `enchantplus:mace/wind_propulsion`, `enchantplus:midas_touch`, `enchantplus:pickaxe/bedrock_breaker`, `enchantplus:pickaxe/spawner_touch`, `enchantplus:sword/critical`, `enchantplus:sword/death_touch`, `enchantplus:sword/dimensional_hit`, `enchantplus:sword/fear`, `enchantplus:sword/last_hope`, `enchantplus:sword/pull`, `enchantplus:sword/runic_despair`, `enchantplus:tools/auto_smelt`, `enchantplus:tools/miningplus`, `enderzoology:decay`, `enderzoology:soulbound`, `eternal_enchantment:eternal`, `freezing_enchantment:freezing`, `going_underground:germination`, `gravity_enchantment:gravity`, `health_enchantment:health`, `leaping_enchantment:leaping`, `life_steal_enchantment:life_steal`, `longevity_enchantment:longevity`, `magnetic_enchantment:magnetic`, `nova_structures:antidote`, `nova_structures:conductivity_curse`, `nova_structures:ghasted`, `nova_structures:illagers_bane`, `nova_structures:multishot`, `nova_structures:outreach`, `nova_structures:piercing`, `nova_structures:power`, `path_speed_enchantment:path_speed`, `poisoning_enchantment:poisoning`, `reach_enchantment:reach`, `smelting_enchantment:smelting`, `soulbound_enchantment:soulbound`, `spectral_enchantment:spectral`, `stellarity:critical_strike`, `stellarity:dune_speed`, `stellarity:void_shot`, `stellarity:void_strike`, `swiftness_enchantment:swiftness`, `timber_enchantment:timber`, `toughness_enchantment:toughness`, `true_shot_enchantment:true_shot`, `veinminer_enchantment:veinminer`, `vision_enchantment:vision`, `withering_enchantment:withering`, `xp_boost_enchantment:xp_boost`
