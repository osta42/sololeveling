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

## No limit (Solo Leveling 2.71.0)
Owner, 2026-12-25: "i want to have enchantments go unlimited", "Yes, build it".
- On an anvil two equal levels make the next one, past the maximum. The game itself stores nothing above 255. `Limitless.java`, `AnvilMenuMixin`.
- Never "Too Expensive"; `AnvilScreenMixin` shows the price. An item's earlier anvil work adds at most 20 levels to the price (choice: it doubles each time and would end combining at about ten). What grows is the enchantment's own cost and the material: every level takes twice as many books.
- A stack of items still cannot be enchanted at once: one book would do all of it.
- One-level enchantments stay at one. So do the 65 in `data/solo_leveling/tags/enchantment/capped.json`: those made for fixed levels (Alex's Caves, Silent Gear Expansion, Species, straddleboards, special effects run by functions), and Lure, Quick Charge, Frost Walker, Lava Walker, Harvest and Scyther, which break or clear huge areas higher up. A level already past the maximum is kept.
- The enchanting table still rolls normal levels.
- Quark's Ancient Tomes and Matrix Enchanting go off with this version ("screw the puzzle table"); they are off in `pack/config/quark-common.toml`.
- **Open: stronger bookshelves** (owner asked for a mod). Apothic Enchanting 1.21.1-1.6.4 exists for NeoForge, but it overhauls enchanting as a whole. Suggested instead: shelves of our own in Solo Leveling. Waits for the owner.
- Search of 2026-12-25 (Modrinth, NeoForge 1.21.1): Iron Bookshelves 1.21.1-1.4.13 (shelves of power 2 to 12, no dependencies; by its page it only raises shelf power, and the game counts no more than 15, so Solo Leveling would have to lift that) and Enchanting Infuser 21.1.4 (choose the enchantments; needs Puzzles Lib, which is in the pack). Offered to the owner, nothing downloaded.
- **Watch in play:** high Sharpness and Protection against the balance targets.

## The 75

`agility_enchantment:agility`, `anti_knockback_enchantment:anti_knockback`, `attack_speed_enchantment:attack_speed`, `bloxysstructures:purple_poison_enchantment`, `burnless_enchantment:burnless`, `deeper_dark:darkspeed`, `deeper_dark:safefall`, `downfall_enchantment:downfall`, `dungeons_arise:lolths_curse`, `dungeons_arise:voltaic_shot`, `enchantplus:armor/venom_protection`, `enchantplus:axe/timber`, `enchantplus:boots/agility`, `enchantplus:boots/step_assist`, `enchantplus:bow/breezing_arrow`, `enchantplus:bow/rebound`, `enchantplus:durability/curse_of_breaking`, `enchantplus:durability/curse_of_enchant`, `enchantplus:elytra/armored`, `enchantplus:helmet/auto_feed`, `enchantplus:hoe/seiors_oblivion`, `enchantplus:leggings/dwarfed`, `enchantplus:leggings/leaping`, `enchantplus:leggings/oversize`, `enchantplus:mace/striker`, `enchantplus:mace/wind_propulsion`, `enchantplus:midas_touch`, `enchantplus:pickaxe/bedrock_breaker`, `enchantplus:pickaxe/spawner_touch`, `enchantplus:sword/critical`, `enchantplus:sword/death_touch`, `enchantplus:sword/dimensional_hit`, `enchantplus:sword/fear`, `enchantplus:sword/last_hope`, `enchantplus:sword/pull`, `enchantplus:sword/runic_despair`, `enchantplus:tools/auto_smelt`, `enchantplus:tools/miningplus`, `enderzoology:decay`, `enderzoology:soulbound`, `eternal_enchantment:eternal`, `freezing_enchantment:freezing`, `going_underground:germination`, `gravity_enchantment:gravity`, `health_enchantment:health`, `leaping_enchantment:leaping`, `life_steal_enchantment:life_steal`, `longevity_enchantment:longevity`, `magnetic_enchantment:magnetic`, `nova_structures:antidote`, `nova_structures:conductivity_curse`, `nova_structures:ghasted`, `nova_structures:illagers_bane`, `nova_structures:multishot`, `nova_structures:outreach`, `nova_structures:piercing`, `nova_structures:power`, `path_speed_enchantment:path_speed`, `poisoning_enchantment:poisoning`, `reach_enchantment:reach`, `smelting_enchantment:smelting`, `soulbound_enchantment:soulbound`, `spectral_enchantment:spectral`, `stellarity:critical_strike`, `stellarity:dune_speed`, `stellarity:void_shot`, `stellarity:void_strike`, `swiftness_enchantment:swiftness`, `timber_enchantment:timber`, `toughness_enchantment:toughness`, `true_shot_enchantment:true_shot`, `veinminer_enchantment:veinminer`, `vision_enchantment:vision`, `withering_enchantment:withering`, `xp_boost_enchantment:xp_boost`
