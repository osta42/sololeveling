# Tamed dragons grow with their owner

Owner, 2026-12-29: "how can we stop the dragons from getting outscaled as our pets", then "Build it". Branch `claude/dragon-pets`, Solo Leveling 2.89.0, class `Dragons`. The dragon mod's own jar and settings are not changed.

## What was wrong
- Damage: every attack is a fixed number from the dragon mod's `attributes.toml`. A Raevyx's bite of 15 needs about 130 bites for a level 100 zombie (1,597 health). A few of Varasuchus' attacks alone grew with the level of the land it came from.
- Food heals fixed amounts (5 to 35).
- Health: a wild dragon does get a level from the land it appears in (it counts as an elite), and keeps that health when tamed. It never grew after that, so one from low land stays weak.

## The rules (numbers to tune are constants at the top of `Dragons`)
| | Level 25 | Level 50 | Level 100 | Level 200 |
|---|---|---|---|---|
| Damage | x1.9 | x3.8 | x25 | x151 |
| Damage to bosses (half of what is added) | x1.5 | x2.4 | x13 | x76 |
| Health | x1.7 | x2.5 | x4.9 | x8.5 |

- The level is the **owner's**, looked at every 2 seconds and saved with the dragon, so it holds while the owner is away.
- **Damage** follows creatures' health and defence without the doubling of 2026-12-26, times `DAMAGE_SHARE` (0.5): about 5 Raevyx bites for a same-level zombie at every level. Never below x1. Biting, breath, fireballs and abilities, ridden or not.
- **Health** follows creatures' damage. A dragon whose own level already gives more keeps that: nothing is ever taken away. The share of health it has left stays the same when its owner levels.
- **Food** heals as many times more as the dragon's health has grown, by either level.
- **An Atroxiia without a saddle takes no food from its owner's hand.** That is the dragon mod's own doing: it answers "needs a saddle" before it looks at the food. With a saddle on, food heals it, and grows as above.
- **Ignivorus' ridden ultimate** left it at a set 50 health; now at the same share of its health.
- **Not scaled:** wild dragons (owner, 2026-12-26: ignore them), blows on players and on tamed animals, Cindervane's crash damage to itself, the Regeneration of a Hearty Meal.
- Varasuchus: its land level's attack bonus is taken off once its owner's is as large, or both would count.

## Code
Three attacks name no attacker (Atroxiia's Gungnir stab, Cindervane's burning body, the burst of a fire breath): `DragonGungnirMixin`, `DragonFireBodyMixin` and `DragonBlastMixin` tell `Dragons` whose they are; `DragonUltimateMixin` is the ultimate's price. If the dragon mod is updated and a method is gone, that one attack just stops growing. These blows meet a creature's defence (level 50 and up) like every other blow of the dragon, since the damage is worked out to meet it. Until 2026-12-29 they skipped it and landed too hard by that share (`Mobs.onLevelledDamage`).

## Tests
`SelfTestDragons`, all eight dragons: `gradle --offline -PwithDragons :runSelftestServer -Pgates=none` (jars in `libs/dragons`, copied from the pack: Saint's Dragons, GeckoLib, AttributeFix, Bookshelf, Prickle). 2026-12-29 on `claude/dragon-selftest-fix`: 1508 passed, 0 failed.
