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

## Quiz, round 2 (2026-12-21): where grades come from
- **Duplicate metals:** checked every ingot and ore in the pack's 220 jars; no metal is added by two mods (bronze/bronzite, silver/azure silver are different materials). Nothing to merge. Recheck when a mod is added.
- **Bosses drop graded materials only**, no finished gear. That settles the open point above: the System names materials and the gear you forge from them.
- **Grade odds: the boss's rank is the ceiling.** Usually one or two grades below its rank, its own rank about 20% of the time. S stays rare even from S-rank bosses.
- **Which material: fits the rank.** Low ranks drop everyday metals (iron, crimson iron), high ranks the expansion's endgame materials; an S-grade drop from an S-rank boss is the best material in the game.
- **Refining: a new System Refinery block** in the System's look. Each step costs XP levels plus a Mana Vial, rising per grade, with a chance to fail at higher steps. Capped around B.
- **Drop moment: a System box for every graded drop** ("S-GRADE MATERIAL ACQUIRED") with the reward chime.
- **Tooltip frames take the grade's colour** on graded materials and gear: E grey, D green, C cyan, B blue, A violet, S gold.
- **Chests: inside System loot** (20% of structure chests at the coast to 50% at land level 85): a graded material about a third of the time, grade rising with land level, capped at C.

## Built: where grades come from (2026-12-21, step 2, Solo Leveling 2.32.0)
- **Boss drops** (`GearGrades.bossDrop`), on: a found-dungeon boss raid cleared (`Raids.finish`, the raid's rank), a timed gate cleared (`Gates.clear`), a sealed gate's Lord (`SealedGates.clear`), a Spire guardian (`Floors.clear`; floor 10 counts as B, 20 as A, 30 and 40 as S). Count: 1 from E to C, 2 at B and A, 3 at S. Grade: the rank is the ceiling, its own rank 20%, one below 44%, two below 36% (measured 10,000 rolls). Material: from the rank's list in `GearGrades.MATERIALS` (E iron, copper, gold, flint; D crimson iron, diamond, emerald, fulgurite; C azure silver, blaze gold, stormite, infernite, prismatic coral; B crimson steel, azure electrum, echo steel, abyssium, cinderglass, netherite; A tyrian steel, tempest steel, starmetal, frostbound iron, abyssal pearl; S Skyforged, Null Matter, Emberheart, Equilibrium, Leviathan scale), falling back a rank if none is in the pack.
- **System box** for every boss drop: "SYSTEM - S-GRADE MATERIAL ACQUIRED", "Grade S Skyforged Alloy Ingot obtained.", reward chime (packet kind 92). Chest finds have no box: they are found, not won.
- **Chests**: a third of System loot finds add a graded material; the ceiling is E below land level 30, D from 30, C from 60, rolled the same way.
- **System Refinery** (`Refinery.java`, the mod's first block): use it with a material in hand. Plain or E to D: 5 levels and a Minor Mana Vial, never fails; D to C: 10 levels and a Greater vial, 20% to fail; C to B: 20 levels and a Supreme vial, 35% to fail. A failure spends the cost and keeps the material; a success rerolls the bonuses at the new grade. Nothing past B. Creative is free. Empty hand: a line saying what it does. Recipe: deepslate tiles, amethyst shards, a diamond, polished deepslate. A pedestal of dark System stone with cyan rune inlays and a glowing rune pool lit at full brightness (`tools/GenRefinery.java`), light level 7, end-rod motes rising from the pool.
- **Tooltip frames by grade**: frames 4 to 9 of `tooltip_frames.png` (E grey, D green, C cyan, B blue, A violet, S gold), chosen by Legendary Tooltips' tooltip-text selector on the "Grade X" / "System tier X" lines, above the rarity frames.
- Self-test 624/0. **Not seen in a client yet**: the Refinery shot (`sl-refinery.png`) is in the client test, which was not run because the owner was in the game.

## Texture redo targets (owner's quiz, 2026-12-21, from a sheet of modern vanilla blocks)
- **Metal and gem storage blocks: the ore-rich raw look** (vanilla amethyst block, raw iron block): chunky natural masses, each metal its own crystal or nugget shape.
- **Stations: the crafter / blast furnace look**: working machines with visible parts (vents, gears, grates) on solid modern stone and metal.
- **Rapier, battleaxe, armour icons: vanilla-sword clarity**, silhouette first: a long thin rapier blade with a swept guard, a big double-bit battleaxe head on a long haft, at vanilla sword and axe detail; armour icons shaded like vanilla iron armour in our colours and trims.

## Built: the texture redo (2026-12-21, sgexpansion branch `art-fixes`, from `art-vanilla-overhaul`)
- Metal and gem storage blocks on vanilla's raw iron, raw gold, raw copper and amethyst blocks, each metal its own construction, with its own accents (storm glints, embers, void specks, stars; Equilibrium flecked with the four branch colours). The two raw blocks sit lower and duller on their ramps.
- Infernal Kiln on vanilla's blast furnace (blackstone and iron, the lit mouth burning in two frames); Salvage Grinder on vanilla's crafter (dark steel and muted brass), with toothed rollers in the front opening and the crafter grid as a feed grate. Anvil, crucible and basin keep their vanilla-shaped models.
- Rapier: a two-pixel needle blade, a solid cross guard, a swept knuckle bow from guard to pommel. Battleaxe: two crescent bits flaring from a narrow socket either side of a long haft, honed edges brightest, a short top spike. The endgame rapiers and battleaxes (Skyforged, Emberheart, Null, Leviathan, Equilibrium) follow the new shapes.
- Armour icons on vanilla's iron icons in each set's colours, keeping the sets' wings, horns, spikes, fins and trims.
- Sheets: `docs/shots/sgexpansion/7-redo-metal-blocks.png` to `11-redo-armour-all.png`. The branch merges cleanly with `graded-materials` (checked with git merge-tree). Not seen in a client yet.

## Quiz, round 3 (2026-12-21)
- **Drop names: a grade title prefix** on S and A materials; lower grades keep the plain name. "Monarch" was the quiz's example, but the pack uses original names only, so S is **Sovereign-Grade** and A **Vanguard-Grade**.
- **Finished gear from bosses: materials only.** Bosses drop graded materials; all gear is smithed.
- **Conductive Anvil, Abyssal Crucible, Tidal Basin: redraw all three** in the crafter / blast furnace feel, keeping their shapes.
- **Built (sgexpansion 2.5.1, branch `grades-art`, self-test 948/0 on the second run; the first run had one flaky Crosscut check):** S materials read "[S] Sovereign-Grade Iron Ingot", A ones "[A] Vanguard-Grade ...", in the grade's colour (tooltip name only). Anvil wound with copper coils and a charged cell, copper rails on its face; crucible in blast-furnace banding with a sculk-lit vent grille; basin walls in sea-stone banding, floor a copper grate over dark water with the sea-glass ring (`docs/shots/sgexpansion/12-redo-anvil-crucible-basin.png`). Note: "Sovereign" also appears in the boss name Hollow Sovereign.

## Seen in the whole pack (2026-12-21)
Graded materials' tooltips in the owner's full pack: the grade frame (purple for S, blue-grey for C), "[S] Sovereign-Grade" before the name, the System bonus lines and the main-stat line (`docs/shots/quests/pack-grade-s.png`, `pack-grade-c.png`). The System Refinery placed at night: deepslate body, cyan glyphs, a lit pool on top (`pack-refinery.png`).

## Overnight close-out (2026-12-21)
The lead passed on the owner's word for the night: settle open Silent Gear choices with the recommended pick and write them here. None were left open. Bosses drop materials only (round 3), there are no duplicate metals to merge (round 2), there is no rank gate (round 1), and the texture redo is in the installed 2.5.1. Still unseen: the grade-coloured tooltip frames (Legendary Tooltips keeps using the rarity frames; see `docs/CHECKLIST.md` A4) and the Art slot (needs a crafted weapon; first play).

## The Citadel's endgame loot (owner, 2026-12-23, Solo Leveling 2.37.0)
**The owner's words:** "i want the SG expansion loot and endgame gear, not cheap loot. this whoel dungeon is supposed to be extremely diffucult to clear so the loot must be strong enough to supply the elevator phase because thats EVEN harder".

**What this changes:** the C ceiling on chest grades and "no finished gear" (round 2 and 3 above) no longer hold inside the Citadel. Everywhere else they do. Code: `CitadelSpoils`. The numbers are the builder's, for the owner to change.

**Raised on 2026-12-24 (Solo Leveling 2.43.0, Hollow Crown 0.17.0).** The owner: "make the citadel loot stronger and add more chests, some with weaker loot some with stronger loot. exploring it isnt very rewrading". The numbers are the builder's, for the owner to change (`CitadelSpoils`, one line for each kind):

| Chest | How many | Graded materials | Grades | Finished Silent Gear | Also |
|---|---|---|---|---|---|
| Stash (new, the weak one) | 26 | 1 stack of 2 or 3; 10% an endgame alloy | A 25%, B 75% | 12%, of a rank A metal | Often a Supreme Mana Vial, 35% a Reward Box, 8% a rune |
| A room's (common, medical, research, military) | 91 | 2 stacks of 2 or 3; 40% endgame alloys | S 8%, A 47%, B 45% | 45%, of a rank A metal | Half a Reward Box, 65% a vial, 18% a rune, 3% a scroll |
| Rare | 26 | 3 stacks of 2 or 3; 75% endgame alloys | S 30%, A 70% | 80%, of an endgame alloy | A box, 2 vials, 50% a rune, 15% a scroll |
| Hidden hoard (new, the strong one) | 14 | 4 stacks of 2 to 4, all endgame alloys | S 60%, A 40% | A weapon and an armour piece | 2 boxes, 2 vials, a rune, 35% a scroll, 15% an Awakening Catalyst |
| A boss's | 5 | 4 stacks of 2 to 4, all endgame alloys | S 65%, A 35% | A weapon and an armour piece | 3 boxes, 3 vials, 2 runes, 50% a scroll, 10% a catalyst |
| Maledictus' and the sealed vault | 2 | 5 stacks of 2 to 6, all endgame alloys | All S | Three pieces, weapon and armour by turns | A catalyst, 4 boxes, 3 vials, 3 runes, a scroll |

Each hoard stands where it cannot be seen from the way through its room; the first time a hunter opens one, a line says how many of the 14 they have found. The places are in `docs/overhaul/enemies.md`.

- Endgame alloys: Skyforged, Null Matter, Emberheart, Equilibrium, Leviathan Scale. Just below: Tyrian Steel, Tempest Steel, Starmetal, Frostbound Iron, Abyssal Pearl.
- Weapons: sword, katana, greatsword, battleaxe, glaive, warhammer, rapier, scythe, twinblades, on a Tyrian Steel rod. Armour: all four pieces. Made by the pack's own recipes, so they are the gear a hunter would smith.
- The Spire bosses' own materials (Voidwarden Plate, Maledict Soulsteel, Hellforge Shell, Ascendant Ember) are never here: they stay the Spire's reward.
- The vanilla part of every castle table was rewritten too: no more bread, iron or village loot. Netherite, diamonds, level 30 and better books, enchanted golden apples, totems, strong potions.
- **Guardbreaker** (2.38.0) is in the chests too: see the last section of docs/balance/README.md.
- **The climb.** The castle's monsters no longer roll a random level (a boss could be anything from about 74 to nearly 200). Grounds 86 to 89, wings 90 to 93, keep 95 to 98; bosses 88, 91, 93, 95, 97 and Maledictus 100. A stronger hunter lifts them, never past 100, because the Spire starts at 101. Room monsters have half as much health again, and everything in the castle hits a fifth harder.

## The Citadel's bosses outclass its guards (2026-12-24, Solo Leveling 2.39.0)
From the owner's play: "the bosses seem to have weaker stats then some monsters". The guards' 8,000 health is right; the bosses were still at their own mods' numbers times the land's level (the Gate Warden near 500).
- **Least health** (`CitadelSpoils.BOSS_HEALTH`, Gate Warden to Maledictus): 12,000, 12,000, 13,000, 13,000, 14,000, 16,000. **Least blow:** 90. A creature already above these keeps its own. **Raised in 2.47.0: see the last section.**
- **Boss bars** for the three that had none (Aptrgangr, Fractured Apostle, Withered Abomination; the Possessed Paladin was on this list by mistake until 2.69.1: his mod gives him one, so he had two. Owner, 2026-12-25: one bar per boss, "disable the mod boss bar and only use the system boss bar": since 2.69.3 the System draws every bar before any mod is asked, because Legendary Monsters and Mowzie's Mobs drew theirs first; the two saints of Threateningly Mobs have ours too), seen from 48 blocks. Ordinary monsters have none.
- **Damage limits:** Cataclysm and Legendary Monsters cap what a boss takes per blow and per second. At the pack's old values (20 and 13 to 21) the new health would take 15 to 20 minutes, so the caps went to 130, then to 500, then to 1,250 on the owner's word (2026-12-24, see the last section; 1,000 for Legendary Monsters). Set in the pack's config, with the install.
- **Damage follows spent stats** (owner: "make sure the damage of un specced player is default even at level 111"). The bonus against levelled monsters is the level's bonus times the share of stat points spent. None spent: the weapon's own damage. The monster's defence still applies (about 20% at level 100, so a diamond sword's 7 lands as about 5.6).

## The descent's floor rewards (2026-12-24, Solo Leveling 2.44.0)
The owner: "yes better floor rewards". No numbers were given; these are the builder's, one line each in `CitadelSpoils` (`FLOOR_1` to `PATIENT`), for the owner to change. Before, 18 of the 20 floors paid XP only and both bosses less than Maledictus.

| Floors | Graded materials | Grades | Finished Silent Gear | Also |
|---|---|---|---|---|
| 1 to 4 | 3 stacks of 2 or 3; 75% endgame alloys | S 35%, A 65% | 70%, one piece | 1 Reward Box, 1 vial, 50% a rune, 10% a Skill Scroll |
| 5 to 9 | 3 stacks of 2 to 4; 90% endgame alloys | S 50%, A 50% | 90%, one piece | 1 box, 2 vials, 75% a rune, 15% a scroll, 3% an Awakening Catalyst |
| 11 to 14 | 4 stacks of 2 to 4, all endgame alloys | S 65%, A 35% | Always one piece | 2 boxes, 2 vials, a rune, 25% a scroll, 8% a catalyst |
| 15 to 19 | 4 stacks of 2 to 5, all endgame alloys | S 80%, A 20% | A weapon and an armour piece | 2 boxes, 3 vials, a rune, 35% a scroll, 15% a catalyst |
| 10, the Head Surgeon | 5 stacks of 2 to 7, all endgame alloys | All S | Three pieces | 5 boxes, 4 vials, 3 runes, a scroll, a catalyst, and all the chest held before (Voidwarden Plate, Maledict Soulsteel) |
| 20, the First Patient | 6 stacks of 2 to 8, all endgame alloys | All S | Four pieces | 6 boxes, 5 vials, 4 runes, a scroll, 2 catalysts, and all the chest held before (Hellforge Shell, Ascendant Ember) |

- **A chest for every hunter,** theirs alone to open. On the 18 ordinary floors it stands beside the way out of the lift, where they came in, since those fights can end anywhere; the bosses' stay where the boss fell. Floors without a boss also give three finds of diamonds, netherite, golden apples, a totem or XP bottles (`loot_table/spire/floor.json`).
- **A replay pays about a quarter,** like its XP: one stack, a quarter of the odds of everything else, no scroll.
- **Left without opening it?** The loot comes along into the bag, what does not fit into the ender chest: a first clear pays only once.
- The four bosses' own materials stay the bosses' alone. The floor menu's reward line now says "+ chest".
- Reward Boxes grow with the hunter since 2.46.0: next section.

## Reward Boxes (2026-12-24, Solo Leveling 2.46.0)
**2.85.1 (2026-12-28):** the last box of a stack lost its first find: that find landed in the hand the box had just left, and the game empties the hand after an item that came back empty. The box now hands back what is in the hand; the self-test opens 20 last boxes the way a player does.

The owner: "reward boxes are terrible past the first day of playing so make them scale with teh player level". What is in a box follows the hunter's level when they open it (`BoxLoot.STEPS`, one line a step; the numbers are the builder's).

| Level | Finds | Graded metal | Also |
|---|---|---|---|
| 1 to 9 | 1: iron, gold, emeralds, 1 to 3 diamonds or XP bottles; carrots | none | 8% a rune (as before) |
| 10 to 24 | 2: 2 to 4 diamonds, emeralds, gold, golden apples, XP; carrots | 50%, 1 or 2 of a rank D metal, grade E or D | 30% a Greater vial, 10% a rune |
| 25 to 39 | 2: 4 to 7 diamonds, netherite scrap, golden apples, emeralds, XP | 75%, 1 or 2 of rank C, grade D or C | 50% a vial, 12% a rune |
| 40 to 59 | 2: 7 to 11 diamonds, 2 to 4 scrap, golden apples, pearls, XP | 1 or 2 of rank B, grade C or B | 60% a vial, 14% a rune |
| 60 to 79 | 2: 10 to 16 diamonds, 1 or 2 netherite, an enchanted golden apple, a totem, XP | 1 to 3 of rank A, grade B or A | 70% a vial, 16% a rune, 5% finished gear, 1% a Skill Scroll |
| 80 to 99 | 3: 2 or 3 diamond blocks, 2 or 3 netherite, 1 or 2 enchanted apples, a totem, XP | 1 to 3, 15% an endgame alloy, grade B or A | 80% a vial, 18% a rune, 8% gear, 2% a scroll |
| 100 and up | 3: 3 to 5 diamond blocks, 3 to 5 netherite, 2 or 3 enchanted apples, a totem, 64 XP bottles | 1 to 4, 35% an endgame alloy, grade A, 12% S | A Supreme vial, 20% a rune, 12% gear, 3% a scroll |

Boxes also lie in ordinary chests, so the best box stays below a Citadel room's chest in metal and gear. This is the one place outside the Citadel and the descent where grades go past C, and only for hunters of rank B and up. Opening one lists what was in it over the hotbar.

## Bosses into the hundreds, 50 a blow from everything else (2026-12-24, Solo Leveling 2.47.0)
The owner: "i want to upscale all the damage they do and upscale the health more. the mobs can remain the same. all mobs at level 100 should be more then one shotting a naked player", "same with the descent floor mobs", "i want them all to do min 50 dmg, a player with specced vitality and high enchanted armor needs to feel some pressure until they satrted crafting loot with teh citadel loot", "then bosses can go into hundreds if that is balanced". The numbers below are the builder's.

| Boss | Health, before | Health, now | Least attack, before | Now |
|---|---|---|---|---|
| Gate Warden (Wroughtnaut's own is 143) | 12,000 | 21,000 | 90 | 150 |
| Possessed Paladin | 12,000 | 21,000 | 90, really 9 to 20 | 150 |
| Aptrgangr | 13,000 | 22,000 | 90 | 150 |
| Fractured Apostle | 13,000 | 23,000 | 90, really 14 and 4 | 155 |
| Withered Abomination | 14,000 | 24,000 | 90, really 10 to 21 | 165 |
| Maledictus | 16,000 | 25,000 | 90 | 180 |

- **Why three were weak:** Legendary Monsters writes each blow as a fixed number and never asks for the creature's attack. `CitadelSpoils.blow` now grows such a blow by what the attack has grown, to at most 1.2 times the attack; the Apostle's dagger, which goes past armour, to at most a quarter of it.
- **Castle and descent monsters:** every real blow does at least 50 before armour; their health is unchanged. Light touches of the floors' own creatures stay light, what goes past armour takes half of the raise, burning and poison only tick. The descent: next section.
- **What lands** (worked out, not measured; a hunter has 37 to 62 health): 50 is 30 in plain netherite, 11 with Protection IV on it, 4 in enchanted S gear of armour 35. 180 is 151, 54 and 41. So bosses kill in one blow without protection enchantments, and in two with them. Hunters below a boss's level (88 to 100) take up to twice as much.
- **Fight length:** Maledictus' 16,000 took 108 s at blows of 150; 25,000 is just under three minutes at the same pace. The health was 30,000 to 50,000 in 2.47.0; the owner: "i think between 21-25k is enogh for citadel" (2.47.1).

## The descent follows the hunter (2026-12-24, Solo Leveling 2.48.0)
The owner: "the system levels up the mobs as we progress so depenmding on how the system applies levels it can be more then that and thats intetional. next step is tuining all the descent mobs and bosses to match with the game progression". The numbers are the builder's.

- **Levels.** Each floor keeps its own level (101 on floor 1, 200 on floor 20) as the least. If the strongest hunter there is higher when the fight begins, everything on the floor has that hunter's level. The Citadel no longer stops at 100 either: a hunter past 100 lifts its monsters and bosses, and the bosses' health and attack grow from the numbers above (Maledictus: 25,000 at 100, about 27,300 at 110).
- **The hunter this is meant for:** level 110 on floor 1 and about 133 on floor 20 (first clears give about 18 levels, kills a few), in grade B to A gear on floors 1 to 5, A to S to floor 10, S after. From about floor 8 the monsters are 20 levels and more above them and hit twice as hard (`Mobs.gapDamage`), which the numbers below include.
- **Ordinary monsters:** health unchanged, it already climbs well. Least blow 50 at level 100 and 0.25 more a level: 74 on floor 19. Of what a heavy blow adds to that, half counts, so none reaches a boss (at most about 104 on floor 19).
- **Elites:** the Mortician (floor 5) 7,200 to 16,000 health, the Mother (floor 15) 16,600 to 30,000; attack 55 to 81 and 56 to 108.
- **Bosses:** the Head Surgeon 14,900 to 36,000 health, heaviest blow 95 to about 112; the First Patient 21,100 to 50,000, 121 to about 131. Doubled on a hunter of the expected level: about 220 and 260.

Worked out with the armour formula and the gear table of `docs/balance/measured-gear.md`, not measured. Hits are weapon hits only (no skills, staggers or misses); damage is what one blow takes from a hunter with Protection IV, who has about 50 to 73 health.

| Floor | Its level | Hunter | Hits for a soldier | Hits for the leader, elite or boss | A soldier's blow on grade A gear, S Skyforged | The heaviest blow on the same |
|---|---|---|---|---|---|---|
| 1 | 101 | 110 | 3 | 10 | 4, 4 | 5, 5 |
| 5 | 122 | 115 | 4 | 65 | 5, 5 | 8, 8 |
| 6 | 127 | 116 | 4 | 13 | 6, 6 | 12, 9 |
| 10 | 148 | 121 | 5 | 116 | 12, 9 | 57, 16 |
| 11 | 153 | 122 | 6 | 16 | 13, 9 | 36, 13 |
| 15 | 174 | 127 | 7 | 84 | 17, 10 | 55, 16 |
| 16 | 179 | 128 | 8 | 24 | 18, 10 | 48, 14 |
| 19 | 195 | 132 | 9 | 27 | 21, 11 | 53, 15 |
| 20 | 200 | 133 | 11 | 146 | 23, 11 | 67, 19 |

**With the stronger stats of 2.49.0 and 2.50.0** the table above is out of date in two ways, both in the hunter's favour. 60 bought ranks now give +300% damage (+48% before), so fights take well under half the hits; the owner worked out the new lengths and left the monsters as they are. And a hunter has far more health: level 110 with a quarter of the points in Vitality 83 (38 before), with half of them 170 (50 before), and A gear adds about 25, S gear about 49. So a mob's 50 is felt less by whoever invests in Vitality, while a hunter without any still has 20 and dies at once. Monsters were left as they are; if fights turn out too easy, raise `CitadelSpoils.LEAST_BLOW` and `BOSS_BLOW` first.

## Floor 1 a little stronger than the castle (2026-12-24, Solo Leveling 2.51.0)
The owner: "make the floor 1s marginally stronger then a citadel mob of simialr rank". Which castle creature stands for which rank, the exact numbers and how the deeper floors climb are the builder's (`CitadelSpoils.FloorRank`, `deeper`). This replaces "Ordinary monsters: health unchanged" and the elites' numbers above.

Both sides against a level 110 hunter, who lifts the castle and floor 1 to 110 alike; an ordinary blow, before armour:

| Rank | Floor 1 | The castle's match |
|---|---|---|
| Small | 2,285 health, 54.5 | Draugr, up to 2,160, 52.5 |
| Soldier | 3,680, 57.5 | Haunted Guard, 3,380, 52.5 |
| Heavy | 11,030, 77.5 | Mutant Zombie, 10,140, 74 |
| Leader | 14,710, 82.5 | Mutant Enderman and Amethyst Crab, 13,520, 52.5 and 80 |

Health climbs a little every floor: a leader has 16,000 on floor 5, 19,300 on 11 and 26,900 on 19, under every descent boss. The Mortician (floor 5) has 20,000 with attack 97, the Mother (floor 15) 30,000 with 108. Only part of what a heavy swing adds counts, so none reaches the bosses' heaviest blow.

## Bosses scale like other monsters (2026-12-24, Solo Leveling 2.52.0)
The owner: "Make all bosses scale like mobs too". Regular monsters gain more a level past 50 and jump every 25 levels; bosses did not, so from about level 175 a floor's leaders and the castle's largest guards passed them.

- **Gate, raid and world bosses:** 2.05 times the health they had at level 75, 3.1 at 100, 7.3 at 200, and 12%, 24% and 72% more damage.
- **The Citadel's six** still have 21,000 to 25,000 health and 150 to 180 attack at 100, now exactly, and grow from there like the guards: Maledictus 28,200 and 188 at 110, 44,600 health at 133.
- **The descent's bosses** are unchanged for a hunter of the expected level (36,000 and 50,000). The two elites also follow the hunter, the Mother from about 143 and the Mortician from about 122, which keeps them above every leader. The two bosses follow Maledictus, see below.

**With stats to 100** (same version; `DESIGN.md`, "Stats") a level 110 hunter in A gear with Strength full hits about 45% harder than with 60 ranks: about 3, 4, 12 and 16 hits for floor 1's small, soldier, heavy and leader; about 32 for the Surgeon and 41 for the Patient in S gear. Worked out, not measured; attack speed, crits and skills come on top. Full Vitality is 330 health before gear.

## The descent's bosses stay above Maledictus (2026-12-24, Solo Leveling 2.53.0)
The owner: "Shouldn't head surgeon and first patient be stronger than maledictus". In 2.52.0 he passed the Surgeon's health for a hunter near 125 and the Patient's near 150, and hit harder than both once the hunter was close to their level. Now, for any hunter, the Surgeon has at least 12% more health than he has and the Patient 20% more, and their heaviest blows are about 8% and 20% above his attack (`CitadelSpoils.deepHealth`, `deepBlow`). Health and heaviest blow, the level gap counted, before armour:

| Hunter | Maledictus | Head Surgeon | First Patient |
|---|---|---|---|
| 110 | 28,200, 188 | 36,000, 224 | 50,000, 262 |
| 121 (floor 10, first time) | 31,900, 196 | 36,000, 224 | 50,000, 262 |
| 133 (floor 20, first time) | 44,600, 216 | 50,000, 235 | 53,500, 262 |
| 150 | 61,500, 242 | 68,800, 262 | 73,800, 290 |
| 200 | 113,700, 313 | 127,400, 339 | 136,500, 375 |

For Maledictus the number is his attack; his own mod may add to it for single moves.

## Damage limits at 1,250, the descent's bosses too (2026-12-24, Solo Leveling 2.54.0)
The owner: "make the damage limit 1250 so if players get that strong it's fair to kill fast and then apply that to the descent bosses".

- **Ignis and Maledictus:** then 1,250 a blow and 1,250 a second, now 3,500 a second (`pack/config/cataclysm-common.toml`; both were 500).
- **The seven outside the Citadel** (Ender Guardian, Netherite Monstrosity, Harbinger, Leviathan, Ancient Remnant, Scylla, Clawdian): 3,500 a second as well (owner, 2026-12-26: "Yes, raise them too"). Their mod let 20 to 25 a blow and 12 to 20 a second through.
- **The Head Surgeon and the First Patient:** the same two limits, in the mod (`DeepBoss.LIMIT`), on what is really lost after armour and defence. They had none.
- **The Paladin and the Abomination:** 1,000 a blow, none a second. Legendary Monsters takes no more than 1,000 there; a higher number is put back to its default of 21 at the start.
- The Wroughtnaut, the Frostmaw and the Apostle have none that the pack sets.

At the limit a fight takes at least 23 s (Maledictus at 110), 36 s (133), 29 s (the Surgeon at 121) and 43 s (the Patient at 133), without phases in which they cannot be hurt.

## Refining goes to S (2026-12-24, Solo Leveling 2.56.0)
The owner: "Refining should also go S but it is EXTREMELY hard to do". This replaces the cap at B (rounds 1 and 2 above). The steps to B are unchanged; the numbers are the builder's, in `Refinery.STEPS`:

| Step | Levels | Cost | Fails | On average for one material |
|---|---|---|---|---|
| B to A | 40 | 4 Supreme Mana Vials | 50% | 2 tries: 80 levels, 8 vials |
| A to S | 100 | 8 Supreme Mana Vials and an Awakening Catalyst | 80% | 5 tries: 500 levels, 40 vials, 5 catalysts |

A failure spends the cost and keeps the material, as before. Levels are the vanilla experience levels. Bosses and chests stay the usual way to S.

## Armour against the Citadel and the descent (2026-12-24, Solo Leveling 2.57.0)
The owner: "i want them all to do min 50 dmg, a player with specced vitality and high enchanted armor needs to feel some pressure until they satrted crafting loot with teh citadel loot", and "Let's do that" to this table. Until now a guard's 50 landed as about 4 on any good armour with Protection IV. The guards are unchanged; armour and Protection together stop at most this much of a blow from the Citadel's and the descent's creatures and bosses (`CitadelSpoils.STOPS_B`, `STOPS_A`, `STOPS_S`):

| Armour | Stops at most | A guard's 50 lands as |
|---|---|---|
| Grade B or lower, ungraded, none | 70% | 15 |
| Grade A | 80% | 10 |
| Grade S | 90% | 5 |

Each of the four slots counts a quarter, so mixed sets lie in between. Resistance, absorption, shields and dodges still work on top. Everywhere else armour is as it was. Worked out, not measured: at level 100 with a quarter of the points in Vitality about 22, 34 and 73 guard blows to die.

## No limit on a blow, 1,250 a second (2026-12-24, Solo Leveling 2.60.0)
The owner: "remove the damage limit but keep a damage per second limit". On Ignis, Maledictus, the Possessed Paladin, the Withered Abomination and the descent's two bosses a blow lands whole, but counts against the seconds after it (`CitadelSpoils.A_SECOND`, `Pace`): while no more than a second's worth is owed blows land in full, then less and less, and nothing past two seconds' worth. Over a fight that is 1,250 a second.
- Cataclysm counts its per-second limit inside its limit for a blow, so one cannot go without the other: both are off in `pack/config` (1,000,000) and the mod counts instead. **The config and the mod must be installed together.**
- Legendary Monsters' settings allow at most 1,000 a blow, so `MiniBossCapMixin` lifts it, for all its mini-bosses.
- The Paladin and the Abomination had no limit a second before; the other Citadel bosses still have none.

## 3,500 a second (2026-12-26, Solo Leveling 2.76.0)
The owner: "from my testing its very probable to be doing north of 800 plus per swing and with dual wileding and max agi its very high dps so i also think the boss damage limit per second needs to go to 3.5k". Both limits are 3,500 now (`CitadelSpoils.A_SECOND`, was 1,250, and `DEEP_SECOND`, was 600). Compiled only.
- 800 and more a swing is what the owner saw in play. Where the sums here or BalanceSim say much less for Skyforged with high stats, the owner's number counts.
- Boss health was unchanged at first: at the limit the Surgeon's 72,000 lasted about 21 s and the Patient's 100,000 about 29 s. **Doubled in 2.77.1** (owner, 2026-12-26: "the descent bosses could take another health double"): about 144,000 and 200,000 on a first descent, 41 s and 57 s at the limit; for any hunter 2.24 and 2.4 times what Maledictus has. Attack, the elites and the Citadel are as they were (`Deep`, `CitadelSpoils.deepHealth`).
- No boss mod's own cap holds these eight below it: Ignis and Maledictus are off in `pack/config`, Legendary Monsters' are lifted by our mixins. No config changes.
- **Not touched, owner's call:** seven Cataclysm bosses outside the Citadel still have the mod's own limits of 12 to 20 a second (Ender Guardian, Netherite Monstrosity, Harbinger, Leviathan, Ancient Remnant, Scylla, Clawdian).

### A Mage's magic has no limit a second (2026-12-26, with the Support Mage, not installed)
The owner: "remove the damage boss cap for mage damage". `CitadelSpoils.onBossHurt` leaves out what `Jobs.mageDamage` names: spells, the staff and skills of a Mage, on both paths. It holds for all 15 bosses that had the 3,500 (the Citadel's six, the seven Cataclysm bosses outside, the descent's two).
- Builder's picks: a Mage's sword or bow still counts against the limit, and a Mage's magic uses up nothing of what the rest of the party may do in that second.
- Other jobs keep 3,500 a second. Boss health is unchanged. A blow that a boss's own phase makes weaker (the First Patient risen, a shield) stays weaker: that is the fight, not a limit.
- **Tested 2026-12-26 in the whole pack** (`PART=all` and `PART=rest bash tools/support-pack.sh`): spells of a Mage land whole one after the other on all 13 bosses of other mods; swords, bows, tridents, a Mage's own plain blow and another job's spells stay held; a friend's blow right after a Mage's spells lands, and the other way round. The Surgeon, the Patient (through all three forms) and Maledictus die as they should when single spells take a quarter of their health.
- **How long a boss lasts against one Attack Mage** of level 100, 100 Intelligence, frost staff, no armour, no runes: floor 10 (71,944 health) 15 s, floor 20 (100,002) 60 s, mostly waiting for the Patient to open, Maledictus at his castle health (50,000) 12 s. The first two would have killed that Mage 2 and 11 times; the trial only counted it. Not tuned.
- A thing to know when testing: the Leviathan cannot be hurt out of water (his mod's rule, `ImmuneOutofWater`).

## Silent Gear Expansion trimmed (2026-12-24, Silent Gear Expansion 2.6.0 and Solo Leveling 2.63.0)
The owner: "I think we need to trim the content down, I like the new gears but I don't really like the bosses".
- **Out: the five bosses** (Tempest Herald, Hollow Sovereign, Forgemaster Ignis, Leviathan, the Equilibrium). They never stood in the world: a crafted sigil called each. The sigils have no recipe and are hidden; the bosses' advancements, guide page and places in the boss ladder are gone. The code is still there, so they can come back.
- **Their drops come from bosses the pack has:** Storm Essence from Scylla, Abyss Essence from the Ender Guardian, Inferno Essence from Ignis, Tide Essence from Cataclysm's Leviathan (each with a 25% Awakened Echo book); the Equilibrium Core, an Awakening Catalyst and the books from Maledictus. The alloys they also dropped are made at an alloy forge as before.
- **The five endgame quests** ask for those five bosses now, in the same places and with the same ids.
- **Out: 39 filler materials** made of other mods' odds and ends (straw, fur, hide, fishbone, penguin feather and so on). The items stay in their mods, they only no longer make gear. 61 materials are left: every one of the mod's own, and 31 from boss drops, gems and runes. The list is `TRIMMED` in `tools/gen/Compat.java` there.
- **Kept:** every weapon, armour set and Weapon Art, grades, refining, stations, infusion, runes, the four dungeons (which never had bosses) and the ores.
- Install both mods and `pack/config` together. Gear already made of a trimmed material loses that part's stats.

## Rarest ores eased (2026-12-25, Silent Gear Expansion 2.6.2)
The owner: "make ember and voidstone the same as stormite" and "up netherite odds aswell".
- **Voidstone:** 6 veins of 4 a chunk (was 4 of 3). **Ember Vein:** 2 veins of 4 (was 3 of 3). Each is about 4 times rarer than diamonds at its best height, as Stormite is (25 and 12 times before; worked out by simulating the veins, in solid host rock). Ember Vein still only stands in basalt and blackstone.
- **Ancient debris:** twice as common. One large and two small tries a chunk are added to the one and two that Incendium sets. Twice is our pick; the owner gave no number.
- Only newly generated chunks change. Installed 2026-12-25 13:51; not run in a game.

**2026-12-26, 2.76.0 (not installed):** every creature with a level has twice the health of the tables above, the Citadel's six 42,000 to 50,000 (owner: "honestly just double the health of EVERYTHING"; this goes past their "between 21-25k is enogh" of 2026-12-24). Blows and armour limits changed too: `docs/MOB-OVERHAUL.md`, section 2.

## The descent harder, its last boss much harder (2026-12-27, Solo Leveling 2.82.6)
The owner: "for the descent can we tune all mobs with 15 percent more damage and double health. and then make the final boss ALOT stronger up to you how to do this". Code: `CitadelSpoils.deadly`, `descentHealth`, `descentDamage`.

- **Everything on every floor, the Head Surgeon too: twice the health, 15% more damage.** The damage is counted when a blow arrives, so areas, thrown things and wounds have it as well. Traps and falls of the floors themselves are as they were.
- **The First Patient, on top of that: half as much health again and 30% more damage.** Together three times the health (about 600,000 on a first descent, was 200,000) and 1.5 times the damage. The Surgeon has about 288,000 (was 144,000). At the 3,500 a second limit that is at least 171 s and 82 s.
- **What he does more of:** `docs/floors/20-first-patient.md`, "Much stronger".
- Choices: a kill pays the same XP as before; loot is unchanged; the Citadel and the gates are unchanged; posture grows with health, as it always has.
- **`pack/config/attributefix/minecraft/generic.max_health.json` must be installed with the jar.** The pack stops all health at 1,000,000, which he would pass with three hunters. Without the file he stops there.
- The numbers to change: `DEEP_HEALTH`, `DEEP_DAMAGE`, `LAST_HEALTH`, `LAST_DAMAGE`.


## The descent's levels climb faster (2026-12-27, Solo Leveling 2.84.0)
The owner: "increase the mob level ramp a bit too, i wanne be fighting level 200s half way thru the descent". Code: `Floors.mobLevel`; the numbers to change: `HALF`, `HALF_LEVEL`, `LAST_LEVEL`.

- **Floor 1 is 101 as before, floor 10 is 200 (was 148), floor 20 is 250 (was 200).** Eleven levels a floor down to floor 10, five after. The 250 is our pick: the owner named only the 200, and the second half should still climb.
- **Ordinary creatures grow with it** (worked out, for a level 120 hunter): about 25% more health on floor 10's depth, 22% on floor 15, 20% on floor 19. They shrug off 40% of a blow from floor 10 on (was 30% there, 39% on floor 19), which is as high as defence goes. The set blows of each rank stay; only light blows on the first floors gain.
- **The two bosses keep the health and blows they had** (about 288,000 and 600,000 on a first descent): by level alone the Surgeon would have had 640,000, more than the last boss, right after both were doubled. Their own numbers in `Deep` are smaller by as much as the level adds. The Surgeon does shrug off 40% now instead of 30%, so he lasts about 17% longer.
- A kill pays more XP on floors 2 to 9, as a creature far above the hunter always does (at most twice).
- A hunter above a floor's level still lifts it to their own. Loot, Citadel and gates are unchanged.
- Not fought in a game at the new levels.
