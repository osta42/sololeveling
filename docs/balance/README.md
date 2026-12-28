# Balance pass (2026-12-20)

Owner's quiz: all four areas (fights, leveling pace, skills and jobs, Spire, gates and loot). Method: simulate first,
change, simulate again, and report before any install. Targets: a same-level ordinary monster takes **3 to 5 good
hits**; a same-level boss takes **1 to 3 minutes** solo.

- `measured-before.md`: the game before the pass. `measured.md`: after. Both written by `gradle --offline runBalanceServer`
  (`BalanceSim.java`), which fights real level-scaled husks and casts every skill through the game's own damage code.
- Assumed hunter: half the stat points in Strength, a quarter each in Vitality and Intelligence (Perception for Ranger
  skills); mastery a tenth of the level; diamond gear and sword below 50, netherite from 50, Sharpness V. The pack's
  other gear (Silent Gear and the rest) is not in the test.

## What changed (Solo Leveling 2.28.0)

| Change | Owner's choice | Before | After |
|---|---|---|---|
| A hunter's damage against creatures grows 3.2% a level past 10 (`Mobs.hunterDamage`) | "Hunter level adds damage" | same-level zombie: 3.7 hits at 10, 15 at 100, 42 at 300 | 3.7 to 4.3 hits at every level  Since 2026-12-24 the bonus counts only for the share of stat points spent: with none spent the weapon does its own damage (owner). |
| Bosses gain 12% health a level, like other monsters (was 5%) | same | 500-health boss, melee only: 52 s at 10, 292 s at 300 | 64 to 85 s at every level |
| Rewards (quests, bosses, gates, Spire floors, hunts, job levels) keep growing past 100 (`Sys.rewardBasis`) | "Rewards keep growing" | level 200: 96 quests | 5 quests a level at any level; monster kills still cap at 100 XP |
| Creatures above the hunter's level hit 5% harder per level above, at most double (`Mobs.gapDamage`) | "Level gaps bite" | a surge zombie at 100: 13.7 blows to kill the hunter | 5.8 blows |
| Grasp +25%, Breaking Roar +50%, Arcane Lance -10%, Fanfire grows with Perception | left to the builder | see the skill tables | see the skill tables |

Not measured: buffs and movement skills, Rend's landing slam (the fake hunter never lands), Tempest (needs two
weapons), Severance and Echo Edge (they need a hit taken or a delay), loot values.

## The pack's real gear (2026-12-21, QC D4)

`measured-gear.md`: the same hunter in Silent Gear, plain and graded, written by `/system balance gear` in the whole-pack copy (`gradle --offline :hollowcrown:runPackShotsClient -Ponly=gear-balance -Pwait=200`, then copy `hollowcrown/run/pack/balance-gear.md`). Plain mid and high materials and every grade from C up fall under the 3 to 5 hit target; a full S set kills a same-level monster in one swing. No numbers were changed: the owner decides how.

## Graded gear: options for the owner (QC D4, nothing changed yet)
Cause: every graded material in a piece adds its whole bonus, and a full set holds about 26 materials.
1. **Average per piece (recommended):** a piece takes the average of its materials' bonuses, not the sum. A full S set then gives about a fifth of what it gives now; grades still matter, mixed pieces are no longer a way to stack.
2. **Cap per piece:** keep the sum but stop each piece at a fixed ceiling per stat.
3. **Main material only:** only the main material's grade counts.
4. **Leave it:** graded gear is the power fantasy; raise monsters instead.
The change would be in Silent Gear Expansion (`Grades.bonuses`), then `/system balance gear` again.

## Harder monsters, one-hit stagger, defence (owner, 2026-12-23, Solo Leveling 2.38.0)
**The owner's words:** "i found that no stat points and no enchants with end game loot most mobs that are not bosses get eviscerated and the stagger needs to only be applied to the single next hit. increase the damage multi a little bit but have the stagger only apply once untill reapplies. and then make all mobs above 50 scale more and then every 25 levels after is a huge jump". Then: "add a defense stat to all mobs too that isnt too OP but will start at level 50 mobs and using an enchant or skill (up to you) you can bypass percentages of that stat". This settles "Graded gear: options" above with option 4: the gear stays, the monsters rise. The numbers are the builder's.

- **Stagger** (`Combat`): the next hit on a staggered monster deals 1.75x (was 1.5x) and ends the stagger; it can move and strike again until its posture is broken anew. Fire and falls do not use it up. From level 50 a monster's posture is at least 30% of its health, so endgame blows do not break it every swing. The big cyan number now marks that one hit only.
- **The climb** (`Mobs.healthFactor`, `monsterDamage`), for everything but bosses, on top of the old 12% health a level. Up to 50 nothing changes.

| Level | 50 | 74 | 75 | 100 | 125 | 150 | 200 |
|---|---|---|---|---|---|---|---|
| Extra health | none | x1.24 | x2.05 | x3.10 | x4.15 | x5.20 | x7.30 |
| Extra damage | none | x1.05 | x1.12 | x1.24 | x1.36 | x1.48 | x1.72 |

- **Bosses** climb the same way since 2.52.0 (owner, 2026-12-24: "Make all bosses scale like mobs too"). Until then they kept their old health and damage.
- **Defence** (`Mobs.defence`), bosses too: blows do 10% less at level 50, 20% at 100, 30% at 150, 40% from 200 on, never more. Shown as "DEF 20%" at the left of the health bar.
- **Guardbreaker**, an enchantment (I to V) for every melee and ranged weapon, but no staff (owner, 2026-12-27; one that has it from before gets nothing from it): each level ignores 12% of that defence, 60% at V. Past V, for mods that lift the enchantment limit (owner: "make the custom encahnt compataible with the enchant limit removal mod"), each level ignores 12% of what is left: 79% at X, 94% at XX, never all. No such mod is in the pack on 2026-12-23 (nearest: Enchanting Commands, whose `/ec` goes past the limit), so that pairing is untested. The readout turns gold and shows what is left. From the enchanting table and villagers' books, and in the Citadel's chests as a book (I to III in rooms, III or IV in rare chests, IV from bosses, V from Maledictus and the vault), half the time also on the weapon found there.
- Monsters already in a world keep their old health and damage; defence and the stagger apply to them too.
- **The first gear measurement was too kind to the hunter:** its 25 swings in a row staggered the test zombie, and every hit in a stagger paid 1.5x then.

**Measured in the whole pack** (`measured-gear.md`, 2026-12-23; good hits to kill a same-level zombie, Sharpness V and stat points spent):

| Gear | Level 50 | Level 100 | Level 200 |
|---|---|---|---|
| Tyrian, plain / A / S | 2.8 / 1.4 / 1.1 | 8.6 / 4.4 / 3.4 | 28 / 14.5 / 9.8 |
| Skyforged, plain / A / S | 2.4 / 1.0 / 0.8 | 6.9 / 3.2 / 2.5 | 17.5 / 10.3 / 6.9 |

Level 100, where the castle ends, is inside the 3 to 5 hit target for A and S gear. At exactly level 50 the best gear still kills in one hit: the climb only starts there. The same run read finished castle gear with its A and S grades intact.

**The other side of it** (`measured.md`, vanilla netherite): 15 good hits at level 100 and 49 at 200, and the Spire's last floor takes a level 200 hunter 37 (level 100: 68). Past level 75 the monsters are now built for Silent Gear's endgame metals; netherite falls far behind. If that is too much, `JUMP_HEALTH` in `Mobs` is the number to lower.

## Stats raised (2026-12-24, Solo Leveling 2.49.0)
60 bought ranks give +300% melee, spell or ranged damage (2.50.0), Agility no walking speed, the rest about half as strong again a rank, Vitality 150 health when full (was 30): `DESIGN.md`, "Stats". `measured.md` and `measured-gear.md` are from before this and show less damage and health than a hunter has now.
