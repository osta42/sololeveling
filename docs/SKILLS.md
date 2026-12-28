# Skills: every active skill, for the owner to review

Written 2026-12-17 for the rough playable draft ("Skills: add all three kinds"). Every name and effect is an original
of this mod. **All numbers are first guesses**: unlock levels, mana, cooldowns, damage and durations are there to be
changed after play. Tell the next session which rows to change and how; the numbers live in `Skills.Skill` (unlock,
mana, cooldown) and in the small functions at the top of `MoreSkills.java` (everything else).

How every skill works (unchanged system):
- **Your level adds to every skill (balance pass, 2026-12-20):** against creatures, all of a hunter's damage (blows, arrows, skills) is multiplied by 1 + 0.032 x (level - 10) past level 10 (x3.88 at 100). The formulas below are before that.
- Two bars (sets) of four slots, 8 in all (owner, 2026-12-18). The keys Z X C and the grave key cast from the live set; the
  **Swap Skill Set** key (default: mouse button 5, the side button next to Parry's) swaps sets. The HUD shows a small
  I / II tag left of the slots, the live set lit. Slots are set on the Skills page with two rows of 1-4 chips (set I over
  set II). Saves from the one-bar days keep their four slots as set 1 (they were "slot.0" to "slot.3", which set 1 still is).
  The live set is kept as "skillset" in the player data.
- **Weapon Art slot** (with Silent Gear Expansion 2.3.0 or later): when the weapon in hand has a Weapon Art (an
  expansion weapon, or a Silent Gear sword, katana, machete, dagger, knife, spear, mace or axe; or Parry with gauntlets
  and an empty hand), one more slot shows left of the I / II tag: the weapon as its icon, framed in its element's colour
  with cut corners, the Art's cooldown sweeping down with the seconds left, and the Art key's name under it. The Art's
  name rises above the slot for two seconds whenever the Art in hand changes, and the frame flashes when it comes ready.
  The Art still fires from the expansion's own Art key (default R); the slot only shows it. Before the first skill
  unlocks, the Art slot shows alone where the bar will be. Read by reflection from `com.sgexpansion.api.SkillBarArt`
  (`client/ArtSlot.java`); without the expansion nothing changes.
- Mana and a cooldown per cast. Mages pay 20% less mana.
- Casting trains a skill to level 5 (15 casts per level); levels 6 to 10 each take a Skill Rune.
- "L" below is the skill's level, 1 to 10. "ATK" is the hunter's attack damage, "INT" their Intelligence rank.
  "STAFF" (2026-12-24, 2.64.0; the owner: "make the mage skills count staff power") is the strongest school of spell power the
  hunter has, with staff, robes, enchantments, Intelligence and job in it; or, if higher, a Silent Gear Expansion staff's bolt
  damage times Intelligence and job. 0.8 is an Arcane Blast's share, so the Lance keeps up with a Ribbon Cut. Grasp and
  Gravewell are general skills and stay on Intelligence alone. Code: `StaffPower`.
- A cast that finds nothing to act on (no creature in sight, no room to land) costs nothing and starts no cooldown.

The Skills page is one scrolling list (six rows show at a time; mouse wheel, or drag the slim bar on the right) in three
groups, as the owner chose on 2026-12-18: **Job** (every job's skills, the hunter's own job first and marked YOUR JOB;
locked ones say which trial opens them), **General** (by level, with **Mistward** at 85: always on, no slot, marked
PASSIVE) and **Boss skills** (sealed until learned, with where the scroll comes from).

## Fighting styles and stronger skills (2026-12-24, Solo Leveling 2.65.0)
The owner: "Magic ... should be pretty strong, like pretty overpowered ... glass cannon", "my main worry is that being a melee class ... is just gonna like far overshadow the other two", "I don't want you to be able to ... be like a mage that can also just pull out an OP sword".
**These formulas replace the ones in the tables below.** Damage at a level 100 hunter with 82 in every stat, skill level 10, netherite weapon, on a level 100 monster; a plain sword hit is 127.

| Skill | Formula | Lands |
|---|---|---|
| Grasp | 4 + 1.3 x INT + 0.65 x L + STAFF | 380, Mage 505 |
| Rending Leap | 4 + 3 x POWER + 0.6 x L | 411 |
| Sundering Line | 3 + 3.7 x POWER + 0.5 x L | 493 |
| Gravewell | 4 + 3.5 x INT + L + 2.5 x STAFF | 974, Mage 1,283 |
| Ribbon Cut | 250% + 15% x L of the main hand | 507 |
| Mirrorstep | 300% + 20% x L of the main hand | 633 |
| Ruinous Blow | ATK x (5 + 0.3 x L) x (1 + missing health) | 1,033 |
| Arcane Lance | 4.5 + 1.2 x INT + 0.9 x L + 5.4 x STAFF | 1,100 |
| Rimebind | 2 + 0.5 x INT + 2.6 x STAFF | 496 |
| Fanfire | each arrow 1 + 0.1 x L + 0.16 x BOW, before its speed; all arrows count on one target | about 120 an arrow |
| Breaking Roar | 4.5 + 3.5 x POWER + 1.5 x L | 504 |
| Cinderfall | 8 + 7.3 x POWER + 1.2 x L | 987 |
| Aegis | shield of 10% + 1.5% x L of the caster's health | 64 of 258 |

- **POWER** is the weapon of the hunter's own style: blade for the melee jobs, STAFF for a Mage, BOW (a full draw, Perception in it) for a Ranger; the best in hand without a job. Code: `Jobs.power`.
- **Styles:** a job deals 40% outside its own (`Jobs.OFF_STYLE`): Mage magic, Ranger bows and crossbows, the other three melee. Twin Tempest follows the blades. Holy spells are full for a Guardian too. No job: everything open.
- **Magic:** spells of the spell mods do x2 for anyone, x1.75 more for a Mage. A Silent Gear staff's bolts now grow with Intelligence and the job, but get no x2: they fire fast and cost no stones.
- **The Mage is frail:** 20% less health, and a creature's blow up close does 25% more.
- **Ranger (owner, 2026-12-26: "i need to be doing around 1-2k per hit ... with skyforged bow with power ten and 100 of the stat"; 2.76.0; measured in the pack 2026-12-26: 2,449 to 7,850, too much; with `Archery.ranged` 1,003 to 2,638, average 1,480, crits in it, see docs/PROGRESS-LOG.md):** bows and crossbows x3 (`Jobs.RANGER_BOW`, was x1.5).
  - **Worked out, not measured,** for that bow at level 100, all points spent, on a creature of level 100: arrow 4 x 6 (Perception) + 5 (Power X) = 29, x 3.3 speed x 3.88 level x 0.8 defence x 3 = 891, and the full draw's 1.1 to 1.6 on top: **980 to 1,430, about 1,200**. Bow mastery 10: 1,180 to 1,710. With the longest combo as well: 1,420 to 2,070. Before: 410 to 590. Quarry Mark and critical strikes come on top; bosses lose 3,500 a second at most.
  - **Power works again (`Archery`, every bow user):** Ranged Weapon API worked out a full draw without it, and on quick shots multiplied it by an arrow speed that Perception raises about 17 times. Now it counts once on every shot. Quick shots with Power are weaker for it.
  - **Draws 30% faster** (`ranged_weapon:haste`; builder's choice, to keep up with melee's 800 and more a swing). It adds to Perception's 45% at 100: 1.75 times as fast instead of 1.45. It reaches Silent Gear bows: the time drawn is what grows, and those bows count from that.
  - Arrows build the combo like blows (3% a step, one step a shot; a miss does not end it). Fanfire's arrows use the combo but do not build it.
  - A full draw counts in full for posture (was half), but takes at most a fifth of a creature's posture (`Combat.ARROW_POSTURE`), any other arrow a tenth: a boss's posture is 600, so one arrow would have staggered it every other shot.
  - Perception gives +0.75% critical damage a rank, as Strength does. Quarry Mark 30% + 2% x L (50% at 10).
  - Fanfire on one creature with that bow: about 930 at level 1, 1,640 at level 10, every 8 s. Left as it is.
  - Left as it is: 100 Perception makes arrows about 17 times as fast (+0.5 `ranged_weapon:velocity` a rank on a base of 3). It no longer changes damage. Owner's call.
- **Job Change Rune** (owner, 2026-12-24: "We can make a job change rune"; 2.66.0): hold to absorb it, pick another job on the Job page and pass its usual trial (25 kills, 2 elites). The old job, its bonuses and skills stay until then, so nobody is ever without one; the rune is spent when absorbed. One comes from the Citadel's last chests, one from the first clear of descent floors 10 and 20, 10% from a hoard chest, or crafted: 4 Skill Runes, 4 Amethyst Shards, 1 Nether Star. The builder's picks.
- **Mended:** Echo Edge and Severance counted level and stats twice, about three times what is written here; now a share is a share.

## The Mage (2026-12-26, checklist O22)
The owner: "we need to full flesh the mage system"; "insane damage such as 5=10k" is fine for cooldown spells, because a Mage is glass and pays with cooldowns and mana; "just leave the numbers ra for now ill tune them later". The 5,000 to 10,000 was the owner's. **2.79.3 doubles it** (2026-12-27: "im using spells and they dont do that much dmage jsut in the hundred maybe they need a buff, the system spells totally dominate the scroll"); how much more is a builder's pick, the owner may change it. Everything else here is a builder's pick. **Every number is in `MageNumbers.java`.** Replaces the Mage's rows in the tables above and below.

**2.84.2 (owner, 2026-12-27; replaces the numbers further down).** Everything in `MageNumbers.java`; the exact numbers are a builder's picks.
- Damage stays at the 10 percent cut of 2.84.1. The owner asked for another 15 percent and took it back the same evening ("revert the other 15 percent change").
- *"buff the system skills as they are far outclassed, not the full mana bar skill tho"*: for a Mage, Lance x1.75, Rimebind x3, Ember Field x4; Grasp, Rending Leap, Sundering Line, Gravewell, Breaking Roar and Cinderfall x8. After the cut, on the bench: Lance 12,600, Rimebind 13,500, Ember Field 21,600 to the end, the general ones about 4,700 to 12,000. Last Word is not buffed: 13,500 from full mana. Other jobs' skills do not change.
- *"make scroll spells use mana i was able to string 8 spells"*, *"make it so that i cant jsut spam 8 spells in 10 seconds and repeat"*: they did pay, but 100 to 150 of a pool of 1,375 with 41 a second coming back. Now an Attack Mage's spells with a cooldown cost more the deeper the pool (`MANA_POOL`): with 1,375 mana, 193 at 8 to 10 s and 320 at 20 s and more, so a full bar is about five or six of them and then one every 5 to 8 seconds. Quick spells stay at 40. Overchannel still doubles it. A Support Mage, other jobs and System skills pay what they did.

**A tenth less since 2.84.1** (owner, 2026-12-27: "nerf the mage damage stats by 10 percent"): all of a Mage's damage is multiplied by 0.9 at the end (`MageNumbers.DAMAGE`): spells, staff bolts, skills, summons and element marks, for both paths. The damage numbers in this section are before it. Choice: healing, shields, mana and cooldowns stay as they were.

**Spell damage** for a level 100 Mage, 100 Intelligence, a plain staff of the spell's element, no robes, runes, critical hits or combo, the whole cast on one creature:
- No cooldown: 2,000 (a cast of 1 s) to 2,500 (1.5 s). Under 8 s of cooldown: between 2,500 and 10,000.
- 8 to 10 s of cooldown: 10,000, rising to 20,000 at 20 s and more. The seconds of a held spell count as cooldown.
- Each spell's own factor is worked out from its file, so spells added later need no line of code. How many stars or summons land is the one thing listed by hand (`MageNumbers.LANDED`). Measured: `docs/balance/spells.md`.
- Mages only. Other jobs keep x2 and their 40% off-style rule.

**Mana, for every job:** no rune stones any more (arrows still count). A Mage pays 40 for a quick spell, 100 at 8 to 10 s, 150 at 20 s and more; others 50 to 188. A held spell pays as it goes and ends when the mana does. Too little mana: no cast, with a message.

**Staff mastery:** the ninth weapon. One lesson and one combo step a cast, however often it lands. Only a spell from a staff or wand trains it.

**Posture:** a cast takes a fifth of a creature's posture at most, a quick one a tenth.

**Element marks** (a Mage's spells; 8 s). A spell leaves its element on what it hits; another element sets the mark off. Shares are of the spell that sets it off, a held spell counting as five of its hits. What a mark does leaves no mark.

| Pair | Name | What happens |
|---|---|---|
| Fire, frost | Burst | Half to the target and everything within 4 blocks |
| Frost, arcane | Shatter | Three quarters, on the target alone |
| Arcane, fire | Wildfire | A quarter, and the mark goes over to up to 6 creatures within 7 blocks |
| Lightning, frost | Conduct | 40% to the target and 3 more, leaping up to 6 blocks |
| Lightning, fire | Overload | 60%, and the target is thrown (not bosses) |
| Lightning, arcane | Siphon | A quarter, and half the spell's mana comes back |

**Skills** (damage on the same bench at skill level 10):

| Skill | Level | Mana (Mage) | Cooldown | What it does |
|---|---|---|---|---|
| Arcane Lance | job | 28 | 8 s | 10 + 2 x INT + 4 x L + 33.6 x STAFF: 8,000 to each creature on its line; an arcane spell to the marks |
| Rimebind | job | 32 | 20 s | 2 + INT + 3 x L + 21.3 x STAFF: 5,000; a frost spell |
| Mana Shell | 40 | always on | | A quarter of every blow is paid with mana, 1 for 1 |
| Overchannel | 55 | 32 | 60 s | 7 to 10 s: spells come at once and do half as much again, for twice the mana. Held spells run twice as fast. Also Lance, Rimebind and Ember Field; not Last Word |
| Ember Field | 70 | 56 | 30 s | 8 s of burning ground, 4.5 blocks round: 6,000 in all; sets off marks, leaves none |
| Last Word | 100 | all of it | 120 s | One creature, up to 28 blocks: 20 + 3 x INT + 10 x L + 63.7 x STAFF: 15,000 from full mana, less in proportion; needs a tenth |

**Still glass:** 20% less health, 25% more from blows up close.
The Veil and Echo Edge still answer a spell as they did.

**Measured** (2026-12-26, real spells from a real staff in a small test world; the test staff hits 21% harder than the bench the skill numbers above stand for): Arcane Lance 9,656, Rimebind 6,040, Ember Field 7,290, Last Word 18,138. The four lightning spells: Static Dart 2,457, Forked Arc 6,143, Thunderclap 6,143, Skybreak 10,090; the last three do 12,286, 12,286 and 20,099 since 2.79.3. All 34 spells: `docs/balance/spells.md`.
**Over the aim since 2.79.3, left for the owner to tune** (2026-12-27, one creature, test staff of the spell's own element): Hydra 61,000 (left as strong as it was, see below), Blizzard 37,200, Holy Beam 31,500, Immolation 30,400, Fire Storm 29,800, Elemental 29,300, Penance 27,000, Barrage 24,400, Fire Wall 22,100, Fire Breath 20,700. Part of it is the stronger test staff (21%, frost 47%). Judgement 127 is a blow with the weapon in hand, not magic; no fault of the Mage. To change one spell, set its line in `MageNumbers.LANDED`: half the number makes it twice as strong. `SHORT` and `LONG` there move all cooldown spells.
**Three summons mended in 2.79.3.** The bolts of the Arcane Barrage and the Fire Hydra are cast in the hunter's own name, so each counted as a quick spell of its own, with that spell's far larger factor and a step of the combo; now they are one cast of the summoning spell. In real play the Barrage did 21,300 and the Hydra 59,200 (with a fire staff) already; the 4,449 and 9,446 of the first table came from a test hunter the bolts could not find. The Hydra keeps its strength; on its aim it would do 22,000 (`LANDED` 15.5 instead of 5.6). The Frost Elemental did 2,245, as its punches (29 of its 31 blows) did not count as its Mage's magic: 44 each, now 981. They also give and set off marks.
**Not checked:** the Mage in the whole pack, with shaders, or in real play; that is the owner's to feel.

## The Support Mage (built and tested 2026-12-26, not installed)

Owner: "let's have an attack mage and support mage that can give buffs and shield and healing. While the attack mage is obv attacking", then "Agreed, I like it. Build it". The two paths are the owner's; the numbers and names are a builder's picks, all in `MageNumbers`. The code is `Support.java`. Apples stay as they are (owner: "Nah leave the apples").

**Choosing:** two cards on the Job page of a Mage. A new or existing Mage is an Attack Mage until they choose. It can be changed any time after 10 seconds without a blow given or taken. Each path keeps its own skill slots.
**Both paths:** Arcane Lance, Rimebind, Mana Shell, every staff spell, 20% less health, 25% more from blows up close.
**Attack Mage:** as before (element marks, Overchannel, Ember Field, Last Word), but its healing spells do half of what they did, so that healing is the support's.
**Support Mage:** half of all damage, no element marks.

| Skill | Level | Mana (Mage) | Cooldown | What it does (L is the skill's level; shares are of the target's full health) |
|---|---|---|---|---|
| Mending Light | job | 32 | 6 s | Heals one friend 18% + 1.2% x L |
| Warding Shell | job | 36 | 15 s | Shield of 25% + 1.5% x L on one friend for 12 s |
| Battle Hymn | job | 16 | 2 s | Party within 24 blocks, for as long as the support lives: 10% + 1% x L more damage, or as much less taken, or quicker blows, shots and spells. One at a time; each cast goes on to the next |
| Clear Waters | 60 | 40 | 20 s | Takes wounds, harmful effects, fire and frost off the party within 16 blocks; heals 5% + 0.5% x L |
| Aureole | 70 | 64 | 30 s | Shield of 12% + 0.8% x L on the party within 16 blocks for 10 s |
| None Shall Fall | 100 | 120 | 180 s | Heals the party within 24 blocks 30% + 2% x L; for 5 s + 0.3 s x L no blow takes them below 1 health |

- **Whom a skill for one friend goes to:** the hunter looked at, anywhere from feet to face (in the party or not); else the most hurt of the party in sight; sneaking, oneself.
- **Paladins' healing spells** in a support's hands: Heal 15%, Flash Heal 35%, Circle of Healing 20%, Holy Shock 12%, Lightwell 5% a time; never less than the spell itself gives.
- **Staff, runes and Intelligence** make a share x0.5 (no power) to x1.75; x1 at 122 power.
- **Oneself:** half of every heal and shield.
- **Healed too much:** half of the rest becomes a shield for 8 s, a tenth of full health at most.
- **No adding up:** the bigger shield stands; two hymns of one kind count once, two different ones both work.
- **Learning:** healing and shielding train the staff. Level XP comes from the party's kills, which are split evenly already; a support without a party gets none for healing.

**Tested 2026-12-26:** self-test 951 passed, 0 failed; two connected players 49 passed, 0 failed (`bash tools/party-trial.sh support`); every picture looked at; the damage spells do what they did. Found and mended: a friend within about 4 blocks who was looked at in the face was not the one meant.

**Tested in the whole pack 2026-12-26** (without shaders; the owner: "nah dont worry about shaders just core functions is enough"; Silent Gear Expansion 2.8.1): a Mage saved by 2.76.0 keeps level, skills and slots; both cards work; all six skills reach a friend. The spell Heal on a friend with 330 health: Attack Mage 30.5, support 61, with a holy rune in the staff 61, with four more on the armour 152.6 (the rune in the staff alone adds nothing). The owner: "i think the healing is pervectly fine too": **not to be tuned.**
- **A fight on floor 10** with a melee friend (115,110 health, won in 35 s): the boss dealt the friend 898 in 5 blows, the support gave back 572 (64%): None Shall Fall 106, Mending Light 127, Warding Shell 175, Aureole 42, the staff's Heal 122.
- **A blow the Mana Shell did not pay for** was a dodged one: 88 Agility gives 22% (`spell_engine:evasion_chance`). Of 200 blows 149 landed, and the shell paid for 149.
- **Mended:** the Attack Mage's card named Overchannel twice.
- **Not checked:** shaders; two real players in the whole pack (the friend was a stand-in); a person playing it.
## The three who fight up close (2026-12-26, checklist O25, branch `claude/classes-buff-8b5fa2`)
Owner: "i want teh classes to all be up to standard", then "variety change is good, buit the stat buffs need to be reverted": new skills and gauges, nothing old made stronger. Every number is in `ClassNumbers.java`; why, and what it comes to beside the Mage and the Ranger: `docs/CLASSES.md`. L is the skill's level.

Each has a gauge beside the mana bar, always on. **Resolve** (Guardian): blows taken, parried and dealt; up to 20% less damage taken, and when full the next Aegis or Gatebreaker is half as strong again. **Fury** (Berserker): blows dealt and health lost; up to 2% health a blow. **Flow** (Blade Dancer): blows dealt, and far more for one slipped or parried; a slipped blow takes 1 s off their skills, and at full Flow one creature's blow in five misses.

| Skill | Job | Unlock | Mana | Cooldown | Effect |
|---|---|---|---|---|---|
| Gatebreaker | Guardian | 55 | 30 | 12 s | All in front within 5 blocks: POWER x (4 + 0.2 x L), thrown back, 40% of their posture (bosses 20%, not thrown). Costs nothing if nobody is there. |
| Sanctum | Guardian | 70 | 50 | 40 s | 10 s of ground, 7 blocks round: each second heals the party on it 2% + 0.1% x L and burns foes for POWER x (1 + 0.04 x L), slowing them. |
| Oathwall | Guardian | 100 | 70 | 150 s | 8 s + 0.4 s x L: party members within 16 blocks take 80% less, a third of that reaches the Guardian, who takes half of everything. Then a burst, 8 blocks round: POWER x (10 + 0.5 x L), up to three times that for what was held. |
| Warpath | Berserker | 55 | 35 | 18 s | A charge of 10 + 0.4 x L blocks that carries off what it meets (not bosses) and slams it down: POWER x (6 + 0.4 x L). +10 Fury each. |
| Red Harvest | Berserker | 70 | 45 | 28 s | Three sweeps of 3, 4.5 and 6 blocks: POWER x (4 + 0.2 x L) each; 4% health for each creature cut, 20% a sweep at most. |
| Unbowed | Berserker | 100 | 60 | 150 s | 8 s + 0.4 s x L: no blow takes the last point of health and Fury stays full. 30% health at the end. The void still kills. |
| Slipstream | Blade Dancer | 55 | 30 | 30 s | 8 s + 0.4 s x L: dodges cost no stamina and cut what they pass, 4.5 blocks: POWER x (0.3 + 0.02 x L). |
| Razor Waltz | Blade Dancer | 70 | 45 | 26 s | 4 s of blades round the dancer, 4.5 blocks: 16 cuts of POWER x (0.3 + 0.02 x L). |
| Last Dance | Blade Dancer | 100 | 60 | 120 s | One creature within 8 blocks, the dancer unhurtable: 12 cuts of POWER x (1 + 0.05 x L) and a last of POWER x (10 + 0.8 x L). Half as strong without Flow; spends all of it. Goes on to the next foe if the first falls. |

Also: Bulwark Cry strikes back at whoever strikes the Guardian (POWER x 1.5, twice a second at most for one creature). Sanctum, Red Harvest, Oathwall, Razor Waltz and Last Dance's search for a new foe leave villagers and animals alone.

## The six skills that already existed (levels 5 to 30)

| Skill | Source | Unlock | Mana | Cooldown | Effect |
|---|---|---|---|---|---|
| Quickstep | General | 5 | 15 | 4 s | Dash forward; nothing can hurt you for 8 ticks. |
| Grasp | General | 10 | 20 | 8 s | Pull the creature in sight to you; 4 + 0.3 x INT + 0.65 x L damage (raised a quarter in the 2026-12-20 balance pass). Bosses are not moved. |
| Rending Leap | General | 15 | 25 | 10 s | Leap; on landing 4 + 0.6 x ATK + 0.6 x L to everything within 3.5 + 0.15 x L blocks. |
| Dread | General | 20 | 35 | 25 s | Creatures within 8 + 0.4 x L blocks flee, weakened, for 5 s + 0.5 s x L. |
| Veil | General | 25 | 30 | 30 s | Unseen for 8 s + 1 s x L; the first strike out of it does x(1.5 + 0.1 x L). |
| Twin Tempest | General | 30 | 30 | 20 s | A weapon in each hand: 6 + L cuts, each 35% + 1.5% x L of that hand's weapon. |

## New general skills (levels 40 to 100)

| Skill | Source | Unlock | Mana | Cooldown | Effect |
|---|---|---|---|---|---|
| Riftstep | General | 40 | 25 | 8 s | Blink up to 10 + L blocks to the point in sight. Never through a wall: it stops where the body fits. 6 ticks unhurtable. |
| Sundering Line | General | 50 | 35 | 12 s | The ground bursts along a line 8 + 0.5 x L blocks ahead: 3 + 0.8 x ATK + 0.5 x L to everything on it, thrown up (not bosses), heavy on posture. |
| Second Wind | General | 60 | 40 | 45 s | Heal 25% + 2% x L of maximum health at once, lose every harmful effect and fire, then 5 s of Regeneration. |
| Gravewell | General | 70 | 50 | 30 s | A well opens where you look (up to 20 blocks): for 3 s it drags creatures within 6 + 0.2 x L blocks to its middle (not bosses), then bursts for 4 + 0.3 x INT + L. |
| Severance | General | 85 | 45 | 25 s | Mark the creature in sight (up to 20 blocks) for 4 s. When the mark closes it takes 2 + (40% + 3% x L) of all the damage you dealt it meanwhile. |
| Zenith | General | 100 | 80 | 120 s | For 15 s + 0.5 s x L: you deal 30% more, take 30% less, and every other skill's cooldown is halved. |

## Job skills (open when the job's trial is passed; close if the job is taken away)

| Skill | Source | Unlock | Mana | Cooldown | Effect |
|---|---|---|---|---|---|
| Ribbon Cut | Blade Dancer | job | 25 | 7 s | Flash 6 + 0.3 x L blocks forward along the ground; everything you pass through takes (80% + 5% x L) of your main hand's damage. 8 ticks unhurtable. |
| Mirrorstep | Blade Dancer | job | 20 | 12 s | A stance for 2 s + 0.1 s x L: the next melee blow at you misses, you appear behind the attacker and strike for (120% + 10% x L) of your main hand, heavy on posture. |
| Blood Oath | Berserker | job | 0 (costs 20% of current health) | 30 s | For 10 s + 0.5 s x L your own blows do 25% + 1% x L more and 15% of what they deal heals you. Refused at 4 health or less. |
| Ruinous Blow | Berserker | job | 30 | 15 s | One blow at the creature in front: ATK x (1.5 + 0.1 x L) x (1 + share of your health missing), and 60% of its posture. |
| Arcane Lance | Mage | job | 35 | 8 s | A lance of force 20 blocks ahead (stopped by blocks) through every creature on the line: 4.5 + 0.54 x INT + 0.9 x L + 0.8 x STAFF each (trimmed a tenth in the 2026-12-20 balance pass). |
| Rimebind | Mage | job | 40 | 20 s | Creatures within 5 + 0.2 x L blocks are frozen in place (Slowness VII, Weakness II, frost) for 3 s + 0.25 s x L (bosses: half as long, Slowness III); 2 + 0.2 x INT + 0.3 x STAFF damage. |
| Fanfire | Ranger | job | 25 | 8 s | A 40-degree fan of 5 arrows (6 at L4, 7 at L7, 8 at L10), 1 + 0.1 x L + 0.16 x BOW base damage each. Real arrows, so the Ranger's x3 applies. They cannot be picked up. |
| Quarry Mark | Ranger | job | 20 | 15 s | Mark the creature in sight (up to 32 blocks) for 15 s + 1 s x L: it glows, and takes 30% + 2% x L more from every hunter, the party included. |
| Bulwark Cry | Guardian | job | 30 | 25 s | Hostile creatures within 12 blocks turn on you. For 5 s + 0.25 s x L you take 40% less from creatures and cannot be knocked back. |
| Aegis | Guardian | job | 40 | 30 s | You and every party member within 12 blocks get Absorption for 10 s + 0.5 s x L (4 health; 8 at L3, 12 at L6, 16 at L9); creatures within 4 blocks are pushed off. |

## Boss skills (learned only from a Skill Scroll)

A raid boss (the boss of a raid with a boss seat) drops a Skill Scroll 35% of the time; a Spire guardian (the named
creature of a guardian floor, the Sovereign included) 25% of the time. The scroll is always one the killer does not
know yet, while one is left. Using the scroll learns the skill for good; a scroll for a skill already known is kept, so
it can be given to someone else.

| Skill | Source | Unlock | Mana | Cooldown | Effect |
|---|---|---|---|---|---|
| Breaking Roar | Raid bosses | scroll | 45 | 30 s | Everything in a 60-degree cone up to 8 + 0.3 x L blocks ahead: its posture breaks at once (bosses: half their bar), 4.5 + 1.5 x L damage (half again in the 2026-12-20 balance pass), pushed back. |
| Echo Edge | Raid bosses | scroll | 50 | 45 s | For 10 s + 0.5 s x L, every melee blow you land is struck again half a second later for 40% + 3% x L of it. |
| Undying Ember | Spire guardians | scroll | 60 | 180 s | A ward for 30 s + 1.5 s x L: the next blow that would kill you leaves you at 20% + 1% x L of maximum health with 3 s unhurtable. /kill and the void still kill. |
| Cinderfall | Spire guardians | scroll | 55 | 25 s | A burning star falls 1.5 s later on the creature in sight or where you look (up to 24 blocks): 8 + 0.5 x ATK + 1.2 x L to everything within 4 + 0.15 x L blocks, set alight for 5 s. Breaks no blocks. |

## Questions for the owner (not decided)
- **Job skills at level 40 exactly.** They open with the job's trial, which opens at 40. Should a job get a third skill later (for example at level 70)?
- **Boss scroll chances** (35% raid boss, 25% Spire guardian) and whether a known scroll should drop at all.
