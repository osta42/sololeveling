# Balance measurements

Written by `runBalanceServer` (BalanceSim). Each hunter has half their stat points in Strength and a quarter each in Vitality and Intelligence, weapon mastery at a tenth of their level, a diamond sword and armour below level 50 and netherite from 50, Sharpness V. Monsters are zombies (20 health, 3 damage before levels).

## Melee against a same-level zombie

| Level | Zombie health | Strength rank | Sword damage | One hit | Hits to kill | Hits to kill a surge (x1.5+5) |
|---|---|---|---|---|---|---|
| 10 | 42 | 8 | 7.4 | 10.5 | 4.0 | 6.3 (level 20) |
| 30 | 90 | 22 | 8.2 | 19.2 | 4.7 | 7.2 (level 50) |
| 50 | 138 | 34 | 10.2 | 29.3 | 4.7 | 15.0 (level 80) |
| 100 | 799 | 56 | 11.6 | 53.5 | 14.9 | 38.3 (level 155) |
| 200 | 3632 | 60 | 11.8 | 74.4 | 48.8 | 116.3 (level 305) |
| 300 | 8482 | 60 | 11.8 | 108.1 | 78.5 | 183.3 (level 455) |

## A same-level zombie against the hunter

| Level | Zombie blow | After armour | Hunter health | Blows to kill the hunter | A zombie 10 levels above | A surge (x1.5+5) |
|---|---|---|---|---|---|---|
| 10 | 3.8 | 0.9 | 22 | 24.3 | 12.6 | 12.6 |
| 30 | 5.6 | 1.4 | 26 | 18.2 | 10.1 | 6.5 |
| 50 | 7.4 | 1.9 | 30 | 15.5 | 8.8 | 4.5 |
| 100 | 14.8 | 4.6 | 37 | 8.1 | 5.1 | 2.6 |
| 200 | 25.6 | 9.7 | 48 | 4.9 | 3.1 | 1.3 |
| 300 | 39.4 | 18.7 | 50 | 2.7 | 1.7 | 0.6 |

## Bosses, melee only

Seconds of non-stop full swings (sword speed) to kill a same-level boss, by its health before levels; bosses gain 12% health a level. Staggers (x1.75 on one hit) and skills shorten this; dodging and walking lengthen it.

| Level | 300 health (Wither) | 500 (Warden) | 1000 (big boss-mod boss) |
|---|---|---|---|
| 10 | 54 s | 91 s | 181 s |
| 30 | 53 s | 88 s | 177 s |
| 50 | 50 s | 84 s | 167 s |
| 100 | 49 s | 81 s | 162 s |
| 200 | 65 s | 108 s | 217 s |
| 300 | 66 s | 109 s | 219 s |

## The Spire (monster levels 101 to 200)

Hits for a hunter to kill a floor's zombie, and blows that zombie needs to kill the hunter.

| Hunter | Floor 1 | Floor 20 | Floor 40 |
|---|---|---|---|
| 100 | 15.1 hits / 10.6 blows | 30.8 hits / 4.0 blows | 68.0 hits / 2.6 blows | 
| 130 | 12.1 hits / 11.1 blows | 24.7 hits / 4.1 blows | 54.5 hits / 2.6 blows | 
| 160 | 10.1 hits / 11.1 blows | 20.6 hits / 8.0 blows | 45.5 hits / 2.6 blows | 
| 200 | 8.3 hits / 11.1 blows | 16.9 hits / 8.0 blows | 37.2 hits / 5.2 blows | 

## Skills (skill level 10)

Total damage over 10 s against four same-level zombies (one close, two behind, one 9 blocks out); best = most on one target. Per mana = total / mana. A dash means the cast failed in the test (it needs a condition: a fall, a hit taken, a target in reach).

| Skill | Source | Mana | Cooldown | L10 total / best | L30 total / best | L50 total / best | L100 total / best | L200 total / best | L300 total / best | Per mana at 100 |
|---|---|---|---|---|---|---|---|---|---|---|
| QUICKSTEP | GENERAL | 15 | 4.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| GRASP | GENERAL | 20 | 8.0 s | 12 / 12 | 23 / 23 | 33 / 33 | 63 / 63 | 114 / 114 | 173 / 173 | 3.2 |
| REND | GENERAL | 25 | 10.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| DREAD | GENERAL | 35 | 25.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| VEIL | GENERAL | 30 | 30.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| TEMPEST | GENERAL | 30 | 20.0 s | - | - | - | - | - | - | - |
| RIFTSTEP | GENERAL | 25 | 8.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| SUNDER | GENERAL | 35 | 12.0 s | 125 / 31 | 131 / 33 | 130 / 33 | 211 / 53 | 292 / 73 | 424 / 106 | 6.0 |
| SECOND_WIND | GENERAL | 40 | 45.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| GRAVEWELL | GENERAL | 50 | 30.0 s | 175 / 44 | 202 / 51 | 204 / 51 | 296 / 74 | 515 / 129 | 777 / 194 | 5.9 |
| SEVERANCE | GENERAL | 45 | 25.0 s | 7 / 7 | 7 / 7 | 6 / 6 | 6 / 6 | 8 / 8 | 12 / 12 | 0.1 |
| ZENITH | GENERAL | 80 | 120.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| RIBBON_CUT | BLADE_DANCER | 25 | 7.0 s | 38 / 10 | 69 / 17 | 107 / 27 | 184 / 46 | 257 / 64 | 374 / 93 | 7.4 |
| MIRRORSTEP | BLADE_DANCER | 20 | 12.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| BLOOD_OATH | BERSERKER | 0 | 30.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | - |
| RUIN | BERSERKER | 30 | 15.0 s | 20 / 20 | 36 / 36 | 55 / 55 | 95 / 95 | 132 / 132 | 192 / 192 | 3.2 |
| ARCANE_LANCE | MAGE | 28 | 8.0 s | 31 / 15 | 64 / 32 | 96 / 48 | 195 / 97 | 366 / 183 | 557 / 279 | 7.0 |
| RIMEBIND | MAGE | 32 | 20.0 s | 14 / 5 | 27 / 9 | 41 / 14 | 87 / 29 | 172 / 57 | 261 / 87 | 2.7 |
| FANFIRE | RANGER | 25 | 8.0 s | 48 / 16 | 89 / 30 | 118 / 39 | 221 / 74 | 365 / 125 | 558 / 188 | 8.9 |
| QUARRY_MARK | RANGER | 20 | 15.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| BULWARK | GUARDIAN | 30 | 25.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| AEGIS | GUARDIAN | 40 | 30.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| BREAKING_ROAR | BOSS | 45 | 30.0 s | 77 / 19 | 126 / 31 | 157 / 39 | 238 / 60 | 326 / 82 | 473 / 118 | 5.3 |
| ECHO_EDGE | BOSS | 50 | 45.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| UNDYING_EMBER | BOSS | 60 | 180.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| CINDERFALL | BOSS | 55 | 25.0 s | 82 / 27 | 129 / 43 | 164 / 55 | 248 / 83 | 337 / 112 | 484 / 161 | 4.5 |

## Leveling pace

Kills of same-level zombies for one level (a monster pays its health in XP, at most 100), quests (a fifth of a level's basis), and a same-level boss (15% of the basis, at least 500). Rewards grow with the level (they used to stop at 100); the cost rises 3% a level past 100.

| Level | XP for the next level | Zombie pays | Zombie kills | Quests | Bosses |
|---|---|---|---|---|---|
| 10 | 732 | 42 | 17 | 5.0 | 1.2 |
| 30 | 3,386 | 90 | 38 | 5.0 | 5.6 |
| 50 | 7,171 | 100 | 72 | 5.0 | 6.7 |
| 100 | 10,171 | 100 | 102 | 5.0 | 6.7 |
| 150 | 44,589 | 100 | 446 | 5.0 | 6.7 |
| 200 | 195,474 | 100 | 1,955 | 5.0 | 6.7 |
| 300 | 3,756,743 | 100 | 37,567 | 5.0 | 6.7 |
| 500 | 1,387,574,889 | 100 | 13,875,749 | 5.0 | 6.7 |
