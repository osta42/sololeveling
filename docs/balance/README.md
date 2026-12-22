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
| A hunter's damage against creatures grows 3.2% a level past 10 (`Mobs.hunterDamage`) | "Hunter level adds damage" | same-level zombie: 3.7 hits at 10, 15 at 100, 42 at 300 | 3.7 to 4.3 hits at every level |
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
