# The classes: what each does, and the plan to bring them level

Owner, 2026-12-26: "the other classes need to be mega buffed. starting with archer", then "i want teh classes to all be up to standard mainly the mage". Archer: 1,000 to 2,000 a hit. Mage: cooldown spells of 5,000 to 10,000. Played in parties on a server.
The classes and their names are the owner's. **Every other choice and number on this page is a builder's pick**, there to be changed. All of them stand in one file: `ClassNumbers.java`.
Branch `claude/classes-buff-8b5fa2`, cut from the installed 2.76.0. The Mage and the Ranger are not touched.

## The bench
A level 100 hunter, every stat that matters at 100, a plain Skyforged sword (13.9 damage before Strength), skill level 10, on a level 100 creature. No enchantments, runes, grades or critical strikes. Then:
- one point of attack damage is 3.1 on the creature (level x3.88, defence x0.8);
- a full swing is 83 attack damage, **258**. Weapon mastery 10 and a full combo make it x1.45 (Blade Dancer x1.52);
- 100 Agility gives 2.56 swings a second (Blade Dancer 2.7).

Sharpness, grades and runes come on top for all three alike: the owner's own swings did "800 and more" before this. "Worked out" means from the formulas in the code; "measured" means counted in a running game.

## 1. Before (Solo Leveling 2.76.0, as installed)

There are five classes. Only the Mage has paths (attack and support, the latter on `claude/support-mage`).

| | Blade Dancer | Berserker | Guardian | Ranger (the standard) | Mage (the standard) |
|---|---|---|---|---|---|
| One hit | 258, with mastery and combo 393 | 262, 381; up to 25% more near death | 258, 375 | measured 1,003 to 2,638, average 1,480 a full draw | measured 2,000 to 2,500 a quick spell, 5,000 to 10,000 and more on a cooldown |
| A minute on one creature (worked out) | about 80,000 | about 80,000 | about 58,000 | about 145,000, with Quarry Mark 215,000 | about 195,000 while the mana lasts |
| Survival | nothing of its own but Mirrorstep | Blood Oath heals 15% of what is dealt, without a limit | 6 armour and 8 health: 2% of the 330 health a hunter has at level 100 | range | glass: 20% less health; Mana Shell takes a quarter of a blow |
| Worth to a party | none | none | draws foes (Bulwark Cry), a shield (Aegis) | Quarry Mark: 50% more from everyone | marks, freezing; the support path heals and shields |
| Skills | 2 | 2 | 2, neither does damage | 2 | 5, and one always on; support 8 |
| Skill damage | Ribbon Cut 1,033, Mirrorstep 1,292 | Ruinous Blow 2,100 | none | Fanfire 1,640 | Lance 8,000, Rimebind 5,000, Ember Field 6,000, Last Word 15,000 (measured a fifth higher) |
| New after level 40 | nothing | nothing | nothing | nothing | 55, 70 and 100 |
| Resource | mana only | mana, health for the Oath | mana only | mana only | mana for everything, element marks |
| Class multiplier on its weapon | x1 | x1.1 | x1 | x3 | x1.75 and more, on top of x2 |
| Gear made for it (`docs/MAGIC.md`) | rogue runes, 2 versions | warrior runes, 2 versions | holy plate runes, 2 versions; holy weapons | archer runes, 2 versions | 8 spell versions, 2 for healers |

**What each lacks**
- **Blade Dancer:** a fifth of a Ranger's hit. Its identity is two extra combo steps. Dodging, which is what a dancer does, earns nothing.
- **Berserker:** near death is worth 25%, so the risk does not pay. The Oath heals a third of full health a swing, so the danger is not real either.
- **Guardian:** the weakest by far: no damage of its own, no skill that hurts, and what makes it tough is lost beside a level 100 hunter's health. Whoever takes Vitality instead of Strength hits like a novice.
- **All three:** nothing to look forward to after level 40, nothing on the screen that is theirs.

(`docs/balance/measured.md` shows smaller figures: netherite, half of the points, and from before the stats of 2026-12-24.)

## 2. The plan

For all three:
- A **gauge** of its own, 0 to 100, beside the mana bar, that fills through what the class should be doing. Always on from the job's trial.
- **Three new skills** at 55, 70 and 100, like the Mage's.
- Their **weapon multiplier**, which general skills of blows (Rending Leap, Sundering Line, Cinderfall, Breaking Roar) and Weapon Arts get too. POWER below is attack damage with that in it.
- Glass hits hardest, tough and helping classes come for something else. The order meant, on one creature: Mage and a Berserker at the brink, Blade Dancer, Ranger, a calm Berserker, Guardian.
- The Ranger stays as it is. With two skills it is now the least *full* class, though not a weak one: a later round if the owner wants it.

### Guardian: the wall the party stands behind
Built first, as the weakest. A blow is worth taking for others, and gives something back.
- **Hits x(1 + 8% of full health / attack damage):** about x1.4 on the bench, more for whoever put everything in Vitality. 25% more health instead of 8.
- **Resolve** (gauge): fills by blows taken (half a full bar of health lost fills it), parries (+15) and blows dealt (+2). Up to 20% less damage taken. When full, the next Aegis or Gatebreaker is half as strong again and spends it.
- **Always on:** party members within 10 blocks take 15% less from creatures. A creature the Guardian strikes turns from their friends to them.

| Skill | Level | Mana | Cooldown | What it does (L: skill level) | On the bench |
|---|---|---|---|---|---|
| Bulwark Cry | job | 30 | 25 s | as before; and who strikes the Guardian meanwhile is struck back for 1.5 x POWER, twice a second at most | 540 a time |
| Aegis | job | 40 | 30 s | shield of 15% + 1.5% x L of the Guardian's health (was 10%) | 124 health each |
| Gatebreaker | 55 | 30 | 12 s | shoulder first, 5 blocks: (7 + 0.4 x L) x POWER to all in front, 40% of their posture (bosses 20%) | 4,000 |
| Sanctum | 70 | 50 | 40 s | 10 s of hallowed ground, 7 blocks round: each second heals the party in it 2% + 0.1% x L and burns foes for (1 + 0.04 x L) x POWER | 5,000 in all, 30% health |
| Oathwall | 100 | 70 | 150 s | for 8 s + 0.4 s x L the party within 16 blocks takes 80% less; a third of what is held off reaches the Guardian, who takes half of everything. Then it bursts, 8 blocks round, for (10 + 0.5 x L) x POWER, up to three times that by what was held | 5,400 to 16,200 |

### Berserker: nearer to death, harder to stop
- **Hits x1.7, x2.1 with axes, hammers, maces and great blades**, which are slow. 50% more near death (was 25%).
- **Fury** (gauge): fills by blows dealt (+4) and health lost (a third of full health fills it). Up to 30% more damage, and each blow heals up to 2% of full health.
- **Blood Oath** heals at most 8% of full health a blow. It had no limit; with these numbers it would mean never being hurt.

| Skill | Level | Mana | Cooldown | What it does | On the bench |
|---|---|---|---|---|---|
| Blood Oath | job | 20% health | 30 s | as before, with the limit | 35% more |
| Ruinous Blow | job | 30 | 15 s | (7 + 0.4 x L) x POWER x (1 + half the share of health missing) | 4,900 unhurt, 14,000 at the brink with full Fury |
| Warpath | 55 | 35 | 18 s | charges 10 + 0.4 x L blocks, carrying off what is in the way, and slams it down: (6 + 0.4 x L) x POWER; +10 Fury each | 4,500 |
| Red Harvest | 70 | 45 | 28 s | three sweeps, wider each time (3, 4.5 and 6 blocks): (4 + 0.2 x L) x POWER each; every creature struck heals 4%, 20% a sweep at most | 8,000 |
| Unbowed | 100 | 60 | 150 s | for 8 s + 0.4 s x L no blow takes the last of the health and Fury stays full; at its end heals 30% | 12 s at full strength |

### Blade Dancer: never where the blow lands
- **Hits x1.5.** +2 combo steps and faster hands as before.
- **Flow** (gauge): +6 for a blow, +25 for a blow slipped by a dodge, Quickstep or Mirrorstep, or parried. Up to 20% more damage. A slipped blow also takes 2 s off the dancer's own cooldowns. At full Flow one creature's blow in five misses by itself.
- Flow and Fury drain away 5 s after the last blow; Resolve after 10 s.

| Skill | Level | Mana | Cooldown | What it does | On the bench |
|---|---|---|---|---|---|
| Ribbon Cut | job | 25 | 7 s | (4.5 + 0.35 x L) x POWER to all it passes | 3,100 |
| Mirrorstep | job | 20 | 12 s | answers with (7 + 0.5 x L) x POWER | 4,650 |
| Slipstream | 55 | 30 | 30 s | for 8 s + 0.4 s x L dodges cost no stamina and cut what they pass: (2 + 0.1 x L) x POWER | 1,160 a dodge |
| Razor Waltz | 70 | 45 | 26 s | 4 s of blades whirling round the dancer, 4.5 blocks: 16 cuts of (0.8 + 0.04 x L) x POWER | 7,400 |
| Last Dance | 100 | 60 | 120 s | on one creature within 8 blocks, unhurtable: 12 cuts of (1 + 0.05 x L) and a last of (10 + 0.8 x L) x POWER. Half as strong without Flow; spends it all | 7,000 to 13,900 |

### Meant to come to (worked out, one creature, a minute)
Blade Dancer 210,000. Berserker 165,000 calm, 255,000 at the brink. Guardian 115,000, and the party takes 15% less, more with its skills. Bosses lose 3,500 a second at most (210,000 a minute), so a party of two strong classes already meets that wall.

### Choices the owner may want to change
- The Blood Oath's limit is the one thing that got weaker.
- The Guardian's holy spells are left as they are.
- No walking speed anywhere (owner, 2026-12-24).
- Names: Resolve, Fury, Flow, Gatebreaker, Sanctum, Oathwall, Warpath, Red Harvest, Unbowed, Slipstream, Razor Waltz, Last Dance.

## 3. After
Being built.
