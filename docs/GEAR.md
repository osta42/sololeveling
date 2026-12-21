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

## Built: graded materials (2026-12-21, step 1)
The owner picked graded materials to build first. Numbers below were left to the builder by the quiz.
- **Silent Gear Expansion 2.4.0** (`osta42/sgexpansion` branch `graded-materials`; its DESIGN.md "Graded materials" has the detail): the `sgexpansion:grade` component on a material stack, which Silent Gear carries into parts and gear. Stat boost E 0%, D 10%, C 20%, B 32%, A 45%, S 60%, weighted by part (main parts 3, others 1). Gear tier = nearest grade to that boost, plus one if Awakened. Bonuses: C 1, B 2, A 2–3, S 3, from Strength, Vitality, Agility, Intelligence, Perception (+2/3/4/6 ranks at C/B/A/S), crit chance (2/3/5/7%), posture damage and mana regen (5/8/12/18%), lifesteal (1/1.5/2.5/4%), Bane of one family (8/12/18/25%), each ±20%. Tooltips show "[S] Iron Ingot" and "[A] Iron Sword" with the tier, boost and bonuses. `/sgexpansion grade <E..S>` grades the held material (admin). Self-test 947/0.
- **Solo Leveling 2.31.0** (`GearGrades.java`): reads the bonuses of the gear in both hands and the four armour slots once a second (graded materials held in hand don't count) and applies them: stat ranks through each stat's own attribute bonuses; crit chance for 1.5x damage with crit sparks; posture and mana regeneration multipliers; lifesteal heals part of the damage dealt; Bane multiplies damage to that family. No rank gate. Self-test 615/0.
- **Not built yet:** where grades come from (bosses by rank, dungeon and camp chests, the refining station capped near B), System names and a pickup message on drops, and a rank-coloured tooltip frame. **Not seen in a client yet.**
