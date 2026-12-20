# Balance measurements

Written by `runBalanceServer` (BalanceSim). Each hunter has half their stat points in Strength and a quarter each in Vitality and Intelligence, weapon mastery at a tenth of their level, a diamond sword and armour below level 50 and netherite from 50, Sharpness V. Monsters are zombies (20 health, 3 damage before levels).

## Melee against a same-level zombie

| Level | Zombie health | Strength rank | Sword damage | One hit | Hits to kill | Hits to kill a surge (x1.5+5) |
|---|---|---|---|---|---|---|
| 10 | 42 | 20 | 8.1 | 11.2 | 3.7 | 5.9 (level 20) |
| 30 | 90 | 40 | 9.2 | 12.8 | 7.0 | 10.8 (level 50) |
| 50 | 138 | 53 | 11.4 | 15.6 | 8.8 | 13.5 (level 80) |
| 100 | 258 | 60 | 11.8 | 17.5 | 14.7 | 22.2 (level 155) |
| 200 | 498 | 60 | 11.8 | 17.5 | 28.4 | 42.8 (level 305) |
| 300 | 738 | 60 | 11.8 | 17.5 | 42.1 | 63.3 (level 455) |

## A same-level zombie against the hunter

| Level | Zombie blow | After armour | Hunter health | Blows to kill the hunter |
|---|---|---|---|---|
| 10 | 3.8 | 0.9 | 26 | 28.8 |
| 30 | 5.6 | 1.4 | 33 | 23.4 |
| 50 | 7.4 | 1.9 | 38 | 19.9 |
| 100 | 11.9 | 3.4 | 47 | 13.7 |
| 200 | 14.9 | 4.5 | 50 | 11.0 |
| 300 | 17.9 | 5.8 | 50 | 8.6 |

## Bosses, melee only

Seconds of non-stop full swings (sword speed) to kill a same-level boss, by its health before levels; bosses gain 5% health a level. Staggers (x1.5 damage) and skills shorten this; dodging and walking lengthen it.

| Level | 300 health (Wither) | 500 (Warden) | 1000 (big boss-mod boss) |
|---|---|---|---|
| 10 | 31 s | 52 s | 104 s |
| 30 | 42 s | 70 s | 140 s |
| 50 | 46 s | 77 s | 154 s |
| 100 | 68 s | 113 s | 226 s |
| 200 | 121 s | 202 s | 405 s |
| 300 | 175 s | 292 s | 583 s |

## Skills (skill level 10)

Total damage over 10 s against four same-level zombies (one close, two behind, one 9 blocks out); best = most on one target. Per mana = total / mana. A dash means the cast failed in the test (it needs a condition: a fall, a hit taken, a target in reach).

| Skill | Source | Mana | Cooldown | L10 total / best | L30 total / best | L50 total / best | L100 total / best | L200 total / best | L300 total / best | Per mana at 100 |
|---|---|---|---|---|---|---|---|---|---|---|
| QUICKSTEP | GENERAL | 15 | 4.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| GRASP | GENERAL | 20 | 8.0 s | 11 / 11 | 14 / 14 | 16 / 16 | 21 / 21 | 23 / 23 | 23 / 23 | 1.0 |
| REND | GENERAL | 25 | 10.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| DREAD | GENERAL | 35 | 25.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| VEIL | GENERAL | 30 | 30.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| TEMPEST | GENERAL | 30 | 20.0 s | - | - | - | - | - | - | - |
| RIFTSTEP | GENERAL | 25 | 8.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| SUNDER | GENERAL | 35 | 12.0 s | 57 / 14 | 61 / 15 | 67 / 17 | 69 / 17 | 69 / 17 | 69 / 17 | 2.0 |
| SECOND_WIND | GENERAL | 40 | 45.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| GRAVEWELL | GENERAL | 50 | 30.0 s | 69 / 17 | 86 / 21 | 96 / 24 | 118 / 29 | 126 / 31 | 126 / 31 | 2.4 |
| SEVERANCE | GENERAL | 45 | 25.0 s | 2 / 2 | 2 / 2 | 2 / 2 | 2 / 2 | 2 / 2 | 2 / 2 | 0.0 |
| ZENITH | GENERAL | 80 | 120.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| RIBBON_CUT | BLADE_DANCER | 25 | 7.0 s | 42 / 10 | 47 / 12 | 58 / 15 | 61 / 15 | 61 / 15 | 61 / 15 | 2.4 |
| MIRRORSTEP | BLADE_DANCER | 20 | 12.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| BLOOD_OATH | BERSERKER | 0 | 30.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | - |
| RUIN | BERSERKER | 30 | 15.0 s | 22 / 22 | 24 / 24 | 30 / 30 | 31 / 31 | 31 / 31 | 31 / 31 | 1.0 |
| ARCANE_LANCE | MAGE | 28 | 8.0 s | 44 / 22 | 60 / 30 | 71 / 35 | 92 / 46 | 100 / 50 | 100 / 50 | 3.3 |
| RIMEBIND | MAGE | 32 | 20.0 s | 19 / 6 | 27 / 9 | 33 / 11 | 43 / 14 | 47 / 16 | 47 / 16 | 1.3 |
| FANFIRE | RANGER | 25 | 8.0 s | 44 / 15 | 44 / 15 | 44 / 15 | 44 / 15 | 44 / 15 | 44 / 15 | 1.8 |
| QUARRY_MARK | RANGER | 20 | 15.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| BULWARK | GUARDIAN | 30 | 25.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| AEGIS | GUARDIAN | 40 | 30.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| BREAKING_ROAR | BOSS | 45 | 30.0 s | 51 / 13 | 51 / 13 | 51 / 13 | 51 / 13 | 51 / 13 | 51 / 13 | 1.1 |
| ECHO_EDGE | BOSS | 50 | 45.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| UNDYING_EMBER | BOSS | 60 | 180.0 s | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0.0 |
| CINDERFALL | BOSS | 55 | 25.0 s | 83 / 28 | 85 / 28 | 88 / 29 | 89 / 30 | 89 / 30 | 89 / 30 | 1.6 |

## Leveling pace

Kills of same-level zombies for one level (a monster pays its health in XP, at most 100), quests (a fifth of a level's basis), and a same-level boss (15% of the basis, at least 500). Rewards stop growing at level 100; the cost keeps rising 3% a level.

| Level | XP for the next level | Zombie pays | Zombie kills | Quests | Bosses |
|---|---|---|---|---|---|
| 10 | 732 | 42 | 17 | 5.0 | 1.2 |
| 30 | 3,386 | 90 | 38 | 5.0 | 5.6 |
| 50 | 7,171 | 100 | 72 | 5.0 | 6.7 |
| 100 | 10,171 | 100 | 102 | 5.0 | 6.7 |
| 150 | 44,589 | 100 | 446 | 21.9 | 29.2 |
| 200 | 195,474 | 100 | 1,955 | 96.1 | 128.1 |
| 300 | 3,756,743 | 100 | 37,567 | 1,847.0 | 2,461.8 |
| 500 | 1,387,574,889 | 100 | 13,875,749 | 682,190.2 | 909,288.9 |
