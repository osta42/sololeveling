# One magic system under Silent Gear

**Owner, 2026-12-26:** "i need to make aone unifyed magic system dont you agree i want to bind everything under silent gears magic system", then "canwe take the robes nad paladin stuff and integrate those features into the silent gear stuff because the elements are so well made but clash with teh cohesiveness".

The direction is the owner's. Everything below is a builder's pick (worked out by a Claude session, not signed off in detail), so any of it can change. Nothing here is installed.

## Order
Each step lands and is tested on its own.
1. **Staff and spells**, with the Mage (docs/SKILLS.md, checklist O22).
2. **Armour runes.**
3. **Archer rune**, and **holy**, whichever is easier first.
4. **Rogue and warrior runes**, last.

## 1. Staff
- The Silent Gear staff is the only casting weapon for spells. Its materials set the element: Inferno fire, Abyss arcane, Storm lightning and some arcane, Tide frost, Equilibrium all. Off-element spells work at half power (as since sgexpansion 2.7.0).
- No Spell Books. A spell is learned once from a scroll and kept; the player puts picks into the staff. Slots by grade, 3 at the bottom to 8 at S.
- Mana replaces rune costs for everyone. Quick spells about 40, cooldown spells 100 to 150 by size. No mana, no cast, with a clear message. Rune stones stay as crafting materials.
- **Vaulted (owner, 2026-12-26: "list out the spells from the other mods, and then vualt thebase silent gear spells"):** the staff's bolt, its Art Tempest, and the Void Tome's rift (the tome too: "Keep it vaulted"). A staff casts the spell mods' spells only. The code stays; the server config of Silent Gear Expansion brings each back. Part of its branch `unified-magic`. A Mage's bolt is x2.5 if it is ever brought back.
- **The spells a staff can hold:** Wizards' 25 (8 arcane, 9 fire, 8 frost) and Paladins' 13 holy ones: Heal, Holy Shock, Flash Heal, Holy Light, Blessed Strikes, Levitate, Penance, Circle of Healing, Divine Protection, Barrier, Battle Banner, Immolation, Lightwell. Not Judgement (a melee blow) nor the Lightwell's own heal. Archers' 6 and Rogues' 12 skills need a bow or a blade.
- Lantern Focus boosts its element; Void Tome holds one charged spell (still to build). Number keys cast the spells.
- **Lightning, four original spells** (in Silent Gear Expansion): Static Dart (quick), Forked Arc (leaps between foes, 9 s), Thunderclap (around the caster, 10 s), Skybreak (a storm, held 5 s, 24 s).
- **How it works (built 2026-12-26):** right-click a scroll and its spell is known for good; a scroll of a known spell stays, to give away. `=` with the staff in hand opens the spell screen: click or drag spells into its slots. Spells sit on the number keys. A new staff fills with known spells by itself. The spells in a Spell Book you carry or wear are learned, the book stays.
- **Getting scrolls:** the first quick scroll of each element (Arcane Bolt, Scorch, Frost Shard, Static Dart, Heal) is craftable. The spell mods' chests drop the rest. New (`SpellLoot.java`, tiers 0 to 4, builder's odds): Citadel stash 8% (tier 1-2), room 15% (1-3), rare 35% (2-3), hoard 60% and boss 80% (3-4), Maledictus's chest always tier 4; the descent 30 to 50%, rising to tier 4 on floors 16 and up, its two bosses always tier 4, replays 10%; raid bosses 50% (2-3).

## 2. Job runes (instead of robes)
**Owner, 2026-12-26:** "so like maybe we can take the attributes and put them into runes and so we can get the paladin and mage stuff with silent gear" (first idea, the same day: the attributes on metals, given to armour by smithing). Asked whether four matching runes should give the set bonuses: "Yes, add them". Archers: "isnt there content for archers too? do the same". Rogue and Warrior gear: "Yes, them too". Numbers: "nah just leave the numbers ra for now ill tune them later dont worry about that" ("ra" read as "raw").

So no cloth robe set, no spell coating and no holy metal: runes for the sockets Silent Gear pieces already have. The rest is builder's picks, with the mods' own values and nothing lowered to make up for them.

Rules
- **One job rune a piece** (spell, holy, archer, rogue or warrior). The other sockets stay for normal runes.
- Two versions of each, one per Armory set; three tiers, the table is the top one, the low ones near the mods' lesser gear.
- **Set bonuses:** worn armour only, and only the same version: one set of four or two of two. Old Armory pieces do not add their own set bonus on top.
- **Armour loss:** about a third of the piece for spell runes and the healers' holy ones; none for plate, archer, rogue and warrior.
- **Made of** a rune slate, a branch metal for the tier (best from Skyforged, Null Matter, Emberheart or Leviathan; for holy a fitting existing metal) and the Runes mod's matching stones, or a fitting ingredient for the archer, rogue and warrior ones.
- **Swapping:** another job rune at the anvil replaces the old one, which is lost.
- Our versions get original names in the game; the set names below are for reference only.
- All magic numbers stand together in one place in the code, so the owner can tune them.

| Version | Per piece at the top | 2 matching | 4 matching |
|---|---|---|---|
| Arcane, Astral | arcane +35%, haste 3% | arcane +10% | improved_arcane_beam |
| Arcane, Tempest | arcane +35%, crit damage 8% | haste 5% | improved_arcane_barrage |
| Fire, Scarlet | fire +35%, crit chance 3% | fire +10% | improved_meteor |
| Fire, Smouldering | fire +35%, haste 3% | crit chance 5% | improved_firestorm |
| Frost, Glacier | frost +35%, crit damage 8% | frost +10% | improved_frost_shield |
| Frost, Rimeweave | frost +35%, crit chance 3% | crit damage 10% | improved_ice_lance |
| Lightning, haste | lightning +35%, haste 3% | lightning +10% | Branching Arc: Forked Arc leaps to two more foes, 6 instead of 4 |
| Lightning, crit | lightning +35%, crit | crit damage 10% | Heavy Thunder: Thunderclap's critical strikes do 25% more of its damage, as Rimeweave does for Ice Lance |
| Holy healer, Avatar | healing +35%, haste 5% | healing +10% | improved_circle_of_healing |
| Holy healer, Absolution | healing +35%, crit chance 3% | haste 5% | improved_penance |
| Holy plate, Justicar | healing +1.5, toughness 1 | healing +2 | improved_divine_protection |
| Holy plate, Lightbringer | healing +1.25, toughness 1, attack damage 3% | attack damage 5% | improved_judgement |
| Archer, Strider | ranged damage +10%, haste 5% | ranged damage +5% | improved_barrage |
| Archer, Riftstalker | ranged damage +10%, dodge 4% | ranged haste +5% | improved_spirit_wolf |
| Rogue, Deathmantle | dodge 5%, attack speed 5%, damage 6% | attack speed 5% | improved_shadow_step |
| Rogue, Slayer | dodge 5%, attack speed 5%, damage 6% | damage 5% | improved_bear_trap |
| Warrior, Destroyer | damage 6%, toughness 1, knockback resistance 0.1 | damage 5% | improved_charge |
| Warrior, Onslaught | damage 6%, toughness 1, attack speed 4% | attack speed 5% | improved_shout |

Deathmantle's own two-piece bonus is movement speed; the owner took walking speed out on 2026-12-24 ("lets remove the player swiftness"), hence attack speed.

In a weapon a rune opens skills, learned once from scrolls, slotted by grade and paid with mana:
- **Staff:** a spell rune makes that element work at full power beside the staff's own; a holy one makes it a healing staff.
- **Bow, crossbow:** the archer skills (Barrage, Magic Arrow, Power Shot, Rain of Arrows, Entangling Roots, Spirit Wolf Pack). They count as bow damage: full for a Ranger, 40% for others, never the spells' x2 as well as the bow's x3.
- **Light blades** (dagger, twinblades, sword, katana, rapier): the rogue skills (Slice & Dice, Shock Powder, Shadowstep, Vanish, Bear Trap, Mutilate).
- **Heavy weapons** (greatsword, axes, warhammer, mace, glaive): the warrior skills (Shattering Throw, Throw Net, Charge, Demoralizing Shout, Last Stand, Mortal Strike), or holy, not both. Both kinds count as melee in `Jobs.styleFactor`.

To check when built: ranged haste from runes comes on top of the Ranger's 30% and Perception (1.75 times already), so very fast draws must still work; Auto-Fire Hook on Silent Gear bows.

**Sockets today** (sgexpansion `Endgame`): nine runes, 1 socket, 2 from Silent Gear rarity 60, 3 from 100 (iron 20, diamond 70, Skyforged 115), each kind once a piece, five levels at an anvil. A piece stores its runes by id only, so tiers need ids of their own or a second component. No code takes a rune out again: swapping is new.

## 3. Holy
- The holy rune is the way in; healing moves from Tide to holy.
- In a mace, warhammer, greatsword or shield it gives that weapon the matching Paladins skills. A holy staff heals.
- Guardians already count holy at full strength (`Jobs.styleFactor`), so they become the pack's paladin.

## Looks
Wizards, Paladins, Archers, Rogues and Armory are "All Rights Reserved": **never copy their models or textures into our jars.** The mods stay installed; a piece with a job rune shows the matching model from there, simpler ones at the low tiers, Armory's at the top. Each player can switch that off and keep the armour's own look.

## Old items
- The staffs, wands, books, manuals, robes, plate, armour, bows and weapons of those mods leave crafting, loot and trades. Owned ones keep working and can be converted into the matching rune. Nothing is deleted from an inventory.
- Quests that ask for wands, runes or the binding table are mended (`pack/config/ftbquests`, jobs chapter).
- Jewelry, Relics, quivers and the skill trees stay.

## What the installed mods allow (read from their files 2026-12-26, not yet seen in a game)
- **A staff can hold its own spells: yes.** Spell Engine 1.10.9 keeps an item's spells in a data component on the stack (`SpellDataComponents.SPELL_CONTAINER`: access, pool, slot, most spells, list of ids), with public `addSpell` and `removeSpell`. The main hand is one of the places it collects spells from.
- **Rune costs can be turned off: yes.** `config/spell_engine/server.json5` has `spell_cost_item_allowed`. `SpellEvents.CASTING_ATTEMPT` can refuse a cast and `COST_CONSUME` runs when it is paid: the places for mana. Its own refusals are only "missing item" and "on cooldown", so the message for no mana is ours.
- **The borrowed looks work without copying: yes, by the code.** All three draw armour through Armor Model API 1.1.0 (MIT). It reads `custom_data.armor_model_api` with `model`, `texture`, `glowmask` and `trim` from each stack, so one Silent Gear item can show another set's installed model by material and grade. Without the mod, the piece must fall back to its own look.
- Still to see in a game: how Silent Gear's armour and that override get along, and first-person and inventory icons (those are item models, not covered by the override).
