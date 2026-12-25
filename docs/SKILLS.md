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
| Fanfire | Ranger | job | 25 | 8 s | A 40-degree fan of 5 arrows (6 at L4, 7 at L7, 8 at L10), 2 + 0.25 x L + 0.08 x Perception base damage each (Perception added in the 2026-12-20 balance pass). Real arrows, so the Ranger's +15% applies. They cannot be picked up. |
| Quarry Mark | Ranger | job | 20 | 15 s | Mark the creature in sight (up to 32 blocks) for 15 s + 1 s x L: it glows, and takes 20% + 1% x L more from every hunter, the party included. |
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
