# Gear: Silent Gear tied to the System

The owner's quiz of 2026-12-21 (Silent Gear Expansion polish, HANDOFF section 7, item 2). Nothing here is built yet. The code goes mostly in Silent Gear Expansion (`osta42/sgexpansion`, branch `mc-1.21.1`), with the drop and System-message side in Solo Leveling.

## Decisions

**Our own system, not Apotheosis.** The owner thought of adding Apotheosis, then chose to build our own: "I want a little more than just basic Silent Gear smithing, I want the boss stuff to feel special." Apotheosis is not downloaded and not in the pack.

**Mining and smithing stay the base.** Ores spawn as they do now: no ring or depth changes. Mined materials are plain (ungraded).

**Graded materials (the owner's idea).** Any Silent Gear material can carry a grade from E to S, for example "S-grade Crimson Iron".
- A grade **raises the material's own stats** (E +0%, rising to about +60% at S; the exact steps are for the builder to propose), **and from C up carries 1 to 3 rolled attributes**.
- **Attributes are System stats**: Strength, Agility, crit chance, posture damage, mana regen, lifesteal, a monster family's bane, and similar. Gear and the System use one language. They pass from the material into gear made with it.
- Where graded materials come from:
  - **Bosses by rank**: raid, gate and Spire bosses. The boss's rank sets the grade odds, and an S-rank boss can drop S grade. This is what makes boss drops special: high-grade materials that forge incredible gear.
  - **Dungeon chests**: found-dungeon and camp chests hold low to mid grades (E to C).
  - **A refining station**: plain materials can be refined up a grade or two for mana stones and essence, capped (around B) so S grade stays a boss reward.
  - Mining never rolls a grade.

**Crafted gear has a tier (E to S)** worked out from the grades of the materials in it. It can change after crafting in two ways:
- **Swap a part**: Silent Gear's normal part swap. A higher-grade head raises the tier when it is recalculated.
- **Awaken through use**: kills and boss clears slowly raise the tier, up to one grade above its materials.
- Rerolling attributes and infusing at a station were not chosen.

**The System names and rates gear** (earlier answers, same quiz): drops are mostly finished gear rather than raw materials; every piece shows a System rank, the tooltip frame takes the rank's colour, and dropped gear gets a System-made name and a System message on pickup. *To settle with the owner before building: the later graded-materials answer makes boss drops graded materials, so how much finished gear still drops is open.*

**No rank gate.** "High tier gear should be perfectly normal across all levels." Anyone can use any gear at full power. Balance comes from where graded materials drop.

**Crafting**: leave recipes as they are. **Merge duplicate metals**: where two mods add the same metal, keep one and convert the other's items to it (the list of duplicates still has to be drawn up). No JEI guide pages were asked for.

## Textures (art-vanilla-overhaul)
The owner saw the before/after sheets (`docs/shots/sgexpansion/*.png`). Verdict: **merge, with fixes first**, in three groups:
- **Blocks and stations**: "look straight out of a 2015 mod showcase and not from current day Minecraft". Redo to current vanilla's look (1.21 block textures: grain, soft value range, material read).
- **Weapons and parts**: some don't read as what they are, the **rapier and battleaxe** named; detail is below vanilla's level. Redo so each shape reads at a glance with vanilla-level detail.
- **Armour icons**: in the redo list too (no detail given).
- Items and materials were not marked: they can stay as redrawn.
