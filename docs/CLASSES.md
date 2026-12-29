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

## 2. What was built

**The owner, 2026-12-26: "variety change is good, buit the stat buffs need to be reverted".** So the three have new things to do, and no bigger numbers. The first plan's stronger blows (x1.4 to x2.1), the Guardian's 25% health, the raised older skills, the limit on Blood Oath's healing and the damage from Fury and Flow were built and taken out the same day; everything 2.76.0 had is as it was. (Commit 4177e16 on the branch still has them.)

For all three:
- A **gauge** of its own, 0 to 100, beside the mana bar, that fills through what the class should be doing. Always on from the job's trial. None of them adds damage.
- **Three new skills** at 55, 70 and 100, like the Mage's. POWER below is plain attack damage. "On the bench" is worked out at skill level 10.

### Guardian: the wall the party stands behind
- **Resolve** (gauge): fills by blows taken (half a full bar of health lost fills it), parries (+15) and blows dealt (+2). Up to 20% less damage taken from creatures. When full, the next Aegis or Gatebreaker is half as strong again and spends it.
- **Always on:** party members within 10 blocks take 15% less from creatures. A creature the Guardian strikes turns from their friends to them.
- **Bulwark Cry** also strikes back at whoever strikes the Guardian: 1.5 x POWER, twice a second at most for one creature (about 390).

| Skill | Level | Mana | Cooldown | What it does (L: skill level) | On the bench |
|---|---|---|---|---|---|
| Gatebreaker | 55 | 30 | 12 s | shoulder first, 5 blocks: (4 + 0.2 x L) x POWER to all in front, 40% of their posture (bosses 20%) | 1,550 |
| Sanctum | 70 | 50 | 40 s | 10 s of hallowed ground, 7 blocks round: each second heals the party in it 2% + 0.1% x L and burns foes for (1 + 0.04 x L) x POWER | 3,600 in all, 30% health |
| Oathwall | 100 | 70 | 150 s | for 8 s + 0.4 s x L the party within 16 blocks takes 80% less; a third of what is held off reaches the Guardian, who takes half of everything. Then it bursts, 8 blocks round, for (10 + 0.5 x L) x POWER, up to three times that by what was held | 3,900 to 11,600 |

### Berserker: nearer to death, harder to stop
- **Fury** (gauge): fills by blows dealt (+4) and health lost (a third of full health fills it). Each blow heals up to 2% of full health.

| Skill | Level | Mana | Cooldown | What it does | On the bench |
|---|---|---|---|---|---|
| Warpath | 55 | 35 | 18 s | charges 10 + 0.4 x L blocks, pushing what is in the way along in front, and slams it down: (6 + 0.4 x L) x POWER; +10 Fury each | 2,600 |
| Red Harvest | 70 | 45 | 28 s | three sweeps, wider each time (3, 4.5 and 6 blocks): (4 + 0.2 x L) x POWER each; every creature struck heals 4%, 20% a sweep at most | 4,700 |
| Unbowed | 100 | 60 | 150 s | for 8 s + 0.4 s x L no blow takes the last of the health and Fury stays full; at its end heals 30% | no damage |

### Blade Dancer: never where the blow lands
- **Flow** (gauge): +6 for a blow, +25 for a blow slipped by a dodge, Quickstep or Mirrorstep, or parried. A slipped blow also takes 1 s off the dancer's own cooldowns. At full Flow one creature's blow in five misses by itself.
- Flow and Fury drain away 5 s after the last blow; Resolve after 10 s.

| Skill | Level | Mana | Cooldown | What it does | On the bench |
|---|---|---|---|---|---|
| Slipstream | 55 | 30 | 30 s | for 8 s + 0.4 s x L dodges cost no stamina and cut what they pass: (0.3 + 0.02 x L) x POWER | 130 a dodge |
| Razor Waltz | 70 | 45 | 26 s | 4 s of blades whirling round the dancer, 4.5 blocks: 16 cuts of (0.3 + 0.02 x L) x POWER | 2,100 |
| Last Dance | 100 | 60 | 120 s | on one creature within 8 blocks, unhurtable: 12 cuts of (1 + 0.05 x L) and a last of (10 + 0.8 x L) x POWER. Half as strong without Flow; spends it all | 4,600 to 9,300 |

### Choices the owner may want to change
- The new skills do damage of their own, since a skill that does nothing is not variety: that is the only way these classes hit harder than before.
- Resolve (20% less damage taken) and the cover for the party (15%) are kept as what a Guardian is for, not as stat buffs.
- The Guardian's holy spells are left as they are. No walking speed anywhere (owner, 2026-12-24).
- The Ranger has only two skills and is now the least full class.
- Names: Resolve, Fury, Flow, Gatebreaker, Sanctum, Oathwall, Warpath, Red Harvest, Unbowed, Slipstream, Razor Waltz, Last Dance.

### Any two weapons (owner, 2026-12-28, Solo Leveling 2.86.0)
"make them all dualwield able with the system". Better Combat refuses a pair with a two-hander in it and hides the off hand. `DualGrip` and the `combatmixin` classes change that:
- Any two melee weapons are a pair, two-handers too: claymore, greatsword, katana, hammer, scythe, glaive, spear, battleaxe, double axe, twinblades.
- In a pair each hand swings by itself, with the one-handed form of each move. Damage, reach, angle, timing and sound stay the weapon's own.
- Better Combat's 20% faster attacks for a pair, Dual Wield mastery and Twin Tempest count for these pairs as for any other.
- A two-hander alone is untouched. Beside a two-hander, bows, crossbows, staves, wands, shields and tools stay hidden as before.
- To change: `DualGrip.melee` says what may pair, `DualGrip.move` which swing it gets. No damage cut for two two-handers; if they are too strong in play, that is the number to add.

### Weapon moves (owner, 2026-12-28, Solo Leveling 2.87.0)
The owner: "why cant i use the puffer fish sword skills with the silent gear stuff", "it should use mana and stuff i also dotn know how to ues different melee skills from the same mod".
- Spell Engine gives each kind of melee weapon one move, on right-click (the number key 1 when something in either hand has a right-click of its own, such as a shield). The Weapon Skills tree (Skill Tree, on Puffish Skills) only makes a move better.
- It knows weapons by name, so the katana, machete, rapier, scythe and Silent Gear's spear had none. `data/silentgear` and `data/sgexpansion` `spell_assignments` give them theirs: katana and machete Swift Strikes, spear Impale, rapier Thrust, scythe Swipe. Chakram, harpoon and trident keep their own throw.
- The moves, and the rogue and warrior skills (`rogues:`), cost mana: 25 at 8 s of cooldown to 45 at 30 s and more, in fives (`MageNumbers.SKILL_MANA`), like the System's own skills. They cost nothing before.
- **In first person every skill has its own motion (owner, 2026-12-29: "tehre no animation for any of the sword skills we gotta get taht going", then "make them unique"; 2.88.0, client only).** From behind every skill was animated all along; in first person Punchy draws the arms and knew nothing of a skill, so the blow landed and the weapon stood still. `client/SkillHands` watches Spell Engine's two animation layers on the player, knows the skill from the cast check (`SpellCastingMixin`, `Spells.lastTried`; Charge and Shadow Step share the body's animation) and plays our own clip for it through Punchy's public API.
  - The motions are ours: the pose table `tools/skill-clips.txt`, written to `assets/solo_leveling/punchy/animations/skills.json` by `perl tools/skill-clips.pl` (command at its top), mirrored for left-handers. Change a pose there, run the tool, film it. Punchy reads clips from any mod's assets (wiki.punchymod.com/punchy/api).
  - Swift Strikes: two level cuts. Flurry: a falling and a rising diagonal. Swipe: a low reaping pull. Cleave: shoulder to hip. Mortal Strike: both hands, straight down. Ground Slam: head down, driven into the ground, the view shakes. Smash: an uppercut. Thrust: drawn back, full reach. Impale: from the ear, thrown, a new grip. Shattering Throw: behind the head, end over end, gone and drawn again. Whirlwind: round and round. Fan of Knives: arms crossed, flung open. Slice & Dice: the blade spun once in the hand. Mutilate: a cross cut (both at once with two weapons). Shadow Step: blade turned over, driven down into the back. Vanish: forearms crossed, then out of sight. Shock Powder, Bear Trap, Throw Net: the free hand. Shout: arms wide, head back. Charge: the free arm as a ram. Last Stand: down on the planted weapon, then up with it. Judgement: lifted, then called down.
  - Staffs and wands are left alone. A skill we do not know borrows one of ours by the body's animation (`LIKE`). Punchy is all rights reserved: public API and its wiki only, do not take its classes apart.
  Pictures: `-PwithSpells -Panims=punchy runMageShotsClient` (the pack's Punchy, player animation, Entity Model and Texture Features and 3D Skin Layers jars in `run/skillanims-punchy/mods`, its `config/punchy*` beside them), with `-Ponly=all` (every skill; `-Psome=slam,whirl` for a few), or `-Ponly=poses` (clips named in `run/skillanims-punchy/poses.txt`).

## 3. Measured, before and after
2026-12-26, `gradle --offline runClassServer`, the same run on 2.76.0 (054be6b) and on this branch: `docs/balance/classes-before.md`, `docs/balance/classes.md`. Damage a second at level 100 on the bench, every job skill used the moment it is ready.

| | One creature: 2.76.0 | now | | Five creatures: 2.76.0 | now | Biggest hit: 2.76.0 | now | Against three, stands: 2.76.0 | now |
|---|---|---|---|---|---|---|---|---|---|
| Blade Dancer | 1,414 | 1,811 | +28% | 1,634 | 3,147 | 1,900 | 3,908 | 12 s | 15 s |
| Berserker, unhurt | 1,433 | 1,896 | +32% | 1,435 | 3,524 | 3,090 | 3,863 | 30 s | the whole minute |
| Berserker at a tenth of their health | 1,594 | 2,169 | +36% | 1,594 | 4,161 | 7,192 | 7,192 | | |
| Guardian | 1,010 | 1,378 | +36% | 1,010 | 3,118 | 552 | 3,338 (6,753 behind a full Oathwall) | 30 s | the whole minute |

- **A plain swing is unchanged** (411, 497, 401 against 416, 495, 394: chance in the combo). All that is added comes from the new skills.
- **Toned down after the first measurement:** the Blade Dancer did 2,723 on one and 7,499 on five, the Guardian 1,487 and 3,832. Slipstream is at a sixth, Razor Waltz and Gatebreaker at about half of the first plan, a slipped blow brings skills back 1 s sooner (was 2). Meant: about a third more on one creature.
- **Bosses lose 3,500 a second at most:** on this bench no class reaches that against one creature. The owner's own gear hits about twice as hard as the bench, so there it may.
- **Too kind:** mana was free. A hunter without Intelligence has 300 and gains about 360 a minute; the Blade Dancer's minute asks 770, the others 455 to 490. Real fights come out lower.
- **Not in it:** a second weapon, enchantments, critical strikes, several creatures struck by one swing, staggers, food and potions. The Mage and the Ranger need the pack's mods and are not on this bench: their own measurements stand in section 1.
- **Seen in a game window (2026-12-26, `gradle --offline runClassShotsClient`):** all nine skills, the gauges and the skill pages. Changed after looking: Warpath's vanilla puffs, its carried creature now goes in front of the hunter, the gauges' lines fit beside PASSIVE.
- **Only a game with people can show:** how Warpath and Slipstream feel, the Guardian's cover with real friends. The party rules are checked with pretend hunters only.
