# One magic system under Silent Gear

**Owner, 2026-12-26:** "i need to make aone unifyed magic system dont you agree i want to bind everything under silent gears magic system", then "canwe take the robes nad paladin stuff and integrate those features into the silent gear stuff because the elements are so well made but clash with teh cohesiveness".

The direction is the owner's. Everything below is a builder's pick (worked out by a Claude session, not signed off in detail), so any of it can change. Nothing here is installed.

## Order
Each step lands and is tested on its own.
1. **Staff and spells**, with the Mage (docs/SKILLS.md, checklist O22).
2. **Armour runes.**
3. **Holy.**

## 1. Staff
- The Silent Gear staff is the only casting weapon for spells. Its materials set the element: Inferno fire, Abyss arcane, Storm lightning and some arcane, Tide frost, Equilibrium all. Off-element spells work at half power (as since sgexpansion 2.7.0).
- No Spell Books. A spell is learned once from a scroll and kept; the player puts picks into the staff. Slots by grade, 3 at the bottom to 8 at S.
- Mana replaces rune costs for everyone. Quick spells about 40, cooldown spells 100 to 150 by size. No mana, no cast, with a clear message. Rune stones stay as crafting materials.
- Lantern Focus boosts its element; Void Tome holds one charged spell. Right-click bolt, number keys spells, R the Art.
- Lightning: Wizards has no lightning spells, so about four original ones.

## 2. Spell runes (instead of robes)
**Owner, 2026-12-26:** first "i was thinkning we can take the attributes and apply them to certain metals and then with smithing armor pieces can get those attributes", then "so like maybe we can take the attributes and put them into runes and so we can get the paladin and mage stuff with silent gear". So no separate cloth robe set, no spell coating and no holy metal: runes for the sockets Silent Gear pieces already have. The idea is the owner's; the numbers and rules are builder's picks.

- Five new runes: fire, frost, arcane, lightning, holy.
- **In armour:** the matching robe's bonuses, spell power (up to about +35% a piece) and the second bonus below; lightning has haste.
- **At most one spell rune a piece**, whatever its element, so four pieces stop at about +140%. The other sockets stay for normal runes.
- A spell rune costs the piece about a third of its armour, so the Mage stays glass; holy costs none, for Guardians.
- **In a staff:** that element's spells work at full power beside the staff's own. A holy rune makes it a healing staff.
- **Strength from metals:** a rune is made of a rune slate, the Runes mod's matching stones and a branch metal, which sets its tier. Three tiers, the best from Skyforged, Null Matter, Emberheart or Leviathan. Holy has no branch: a fitting existing metal for each tier.
- **Swapping:** another spell rune at the anvil replaces the old one, which is lost.
- Second bonuses, as Armory's top robes have them (`config/armory_rpgs/equipment_v3.json`, chest pieces; +35% base spell power a piece):

| Element | Set and second bonus |
|---|---|
| Arcane | Astral haste 3%, Tempest crit damage 8% |
| Fire | Scarlet crit chance 3%, Smouldering haste 3% |
| Frost | Rimeweave crit chance 3%, Glacier crit damage 8% |
| Holy | Absolution crit chance 3%, Avatar haste 5% |

- The Mage's 5,000 to 10,000 is WITH four matching runes.
- **Sockets today** (sgexpansion `Endgame`): nine runes, 1 socket, 2 from Silent Gear rarity 60, 3 from 100 (iron 20, diamond 70, Skyforged 115), each kind once a piece, five levels at an anvil. A piece stores its runes by id only, so the three tiers need ids of their own or a second component. No code takes a rune out again: swapping is new.

## 3. Holy
- The holy rune is the way in; healing moves from Tide to holy.
- In a mace, warhammer, greatsword or shield it gives that weapon the matching Paladins skills. A holy staff heals.
- Guardians already count holy at full strength (`Jobs.styleFactor`), so they become the pack's paladin.

## Looks
Wizards, Paladins and Armory are "All Rights Reserved": **never copy their models or textures into our jars.** The mods stay installed; a piece with a spell rune shows the matching robe or Paladin model from there, simpler ones at the low tiers, Armory's at the top. Each player can switch that off and keep the armour's own look.

## Old items
- Their staffs, wands, books, robes, plate and weapons leave crafting, loot and trades. Owned ones keep working and can be converted into the matching rune. Nothing is deleted from an inventory.
- Quests that ask for wands, runes or the binding table are mended (`pack/config/ftbquests`, jobs chapter).
- Jewelry, Relics, Archers and Rogues gear and the skill trees stay.

## What the installed mods allow (read from their files 2026-12-26, not yet seen in a game)
- **A staff can hold its own spells: yes.** Spell Engine 1.10.9 keeps an item's spells in a data component on the stack (`SpellDataComponents.SPELL_CONTAINER`: access, pool, slot, most spells, list of ids), with public `addSpell` and `removeSpell`. The main hand is one of the places it collects spells from.
- **Rune costs can be turned off: yes.** `config/spell_engine/server.json5` has `spell_cost_item_allowed`. `SpellEvents.CASTING_ATTEMPT` can refuse a cast and `COST_CONSUME` runs when it is paid: the places for mana. Its own refusals are only "missing item" and "on cooldown", so the message for no mana is ours.
- **The borrowed looks work without copying: yes, by the code.** All three draw armour through Armor Model API 1.1.0 (MIT). It reads `custom_data.armor_model_api` with `model`, `texture`, `glowmask` and `trim` from each stack, so one Silent Gear item can show another set's installed model by material and grade. Without the mod, the piece must fall back to its own look.
- Still to see in a game: how Silent Gear's armour and that override get along, and first-person and inventory icons (those are item models, not covered by the override).
