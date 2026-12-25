# T9, who heals Ignis, and how much (2026-12-24)

Commit 479b3fe, Solo Leveling 2.56.0, Hollow Crown 0.17.1, whole pack. Run on DESKTOP-9HF0M4U, 18:18:38 to 18:31:40: `boss-trial.sh "$P" timeagain`. **PASSED, 0 failures**, exit 0. Limits 1,250 a blow and a second in every fight.

## In short
- **Solo Leveling heals him, by its own Regenerating affix**, when he happens to roll it: 1.5% of his health a second, which is **315 a second** for Ignis with 21,000. In the second fight he ended at full health after 240 s.
- **Ignis' own healing is tiny:** 178 in a whole fight.
- With neither he heals 0, as in all four fights of T3.

## The three fights
A blow every 13 ticks, 10 armour.

| Fight | Blows of | Result | Struck | Health went down | Lost | Healed | Left |
|---|---|---|---|---|---|---|---|
| 1 | 150 | dead after 226 s | 344 | 156 times | 21,000 | 0 | 0 |
| **2** | 60 | **NOT dead after 240 s** | 366 | 141 times | 8,523 | **8,523** | **21,000** |
| 3 | 150 | dead after 165 s | 250 | 139 times | 21,178 | 178 | 0 |

## Who healed him
"healed by" adds up what the heal calls ask for; "healed" is what his health really gained.

| Fight | Who | Asked for |
|---|---|---|
| 1 | nobody | 0 |
| 2 | `Affixes.onServerTick` (Solo Leveling) | 34,650 |
| 3 | `Ignis_Entity.AreaAttack` | 192 |
| 3 | `Ignis_Entity.positionRider` | 12 |
| 3 | `Ignis_Fireball_Entity.onHitEntity` | 5 |

Fight 2 fits the code exactly: `Affixes.java:228` heals `getMaxHealth() * REGEN_SHARE` (0.015) once a second while he is hurt. 0.015 x 21,000 = 315, and 34,650 is exactly 110 x 315.

## Why it matters
- **No rate measured so far beats 315 a second.** Blows of 150 took about 93 a second from him in fight 1 and 127 in fight 3; T3's blows of 400 took about 212. At those rates a Regenerating Ignis does not die; only a burst near the end of his health could finish him.
- The share is of full health, so it grows with the boss: 1.5% a second refills any boss from nothing in 67 s, whatever his health.
- **How often:** by `Affixes.count` a boss rolls one affix in half of all cases, and `pick` takes one of six at random. That makes about 1 boss in 12 Regenerating, if Ignis counts as a boss when he rolls. Seen here: 1 of 3 fights, and 0 of 4 in T3.
- The game log does not name a boss' affixes, so this only showed through the heal calls.

## T13's bosses
There Ignis, the Void Blossom and the Aptrgangr regained what a sword took. The same affix is a possible cause, but it is **not proven**: that part does not record heal calls, and three of seven bosses would be many for a chance of 1 in 12.

## Also
- "Can't keep up" came once, 2.8 s behind, at 18:20:25.
- This part takes no pictures, so there were none to look at.
