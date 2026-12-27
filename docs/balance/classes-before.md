# The three close fighters as installed (2.76.0, 054be6b), measured with the same run

Written by `gradle --offline runClassServer` (ClassSim). The bench of `docs/CLASSES.md`: level 100, the stats that matter at 100, a plain Skyforged sword, mastery 10, skill level 10, on level 100 vindicators that cannot die. A minute of swings at full speed, each on one creature (the pack's own swings strike several), and of every job skill the moment it is ready. Every creature strikes once a second and every fourth blow is dodged; the Blade Dancer dodges once a second in the Slipstream. Mana is given freely and only counted. Netherite armour. No staggers, no critical strikes, no enchantments, no second weapon.

| Class | Creatures | Attack damage | Swings a second | A swing | The biggest hit | A second, all creatures | In the minute | Mana |
|---|---|---|---|---|---|---|---|---|
| Blade Dancer | 1 | 83.4 | 2.72 | **416** | 1900 | **1,414** | 84,847 | 325 |
| Berserker, unhurt | 1 | 84.8 | 2.56 | **495** | 3090 | **1,433** | 86,001 | 120 |
| Berserker at a tenth of their health | 1 | 84.8 | 2.56 | **492** | 7192 | **1,594** | 95,629 | 120 |
| Guardian | 1 | 83.4 | 2.56 | **394** | 552 | **1,010** | 60,603 | 170 |
| Blade Dancer | 5 | 83.4 | 2.72 | **422** | 1086 | **1,634** | 98,017 | 325 |
| Berserker, unhurt | 5 | 84.8 | 2.56 | **495** | 3090 | **1,435** | 86,117 | 120 |
| Berserker at a tenth of their health | 5 | 84.8 | 2.56 | **493** | 7192 | **1,594** | 95,657 | 120 |
| Guardian | 5 | 83.4 | 2.56 | **394** | 552 | **1,010** | 60,603 | 170 |

## How long they stand

The same, but the hunter's health is their own, with no food, potions or natural healing. "Lands" is the first blow after armour and the class's own guard. A hunter who falls starts again at full health.

| Class | Creatures | Health | A blow | Lands | Stands | Damage a second meanwhile |
|---|---|---|---|---|---|---|
| Blade Dancer | 1 | 330 | 24.6 | 18.2 | 60 s (1 falls) | 1,422 |
| Berserker | 1 | 330 | 24.6 | 18.2 | the whole minute | 1,486 |
| Guardian | 1 | 338 | 24.6 | 7.6 | the whole minute | 1,010 |
| Blade Dancer | 3 | 330 | 24.6 | 18.2 | 12 s (5 falls) | 1,373 |
| Berserker | 3 | 330 | 24.6 | 18.2 | 30 s (2 falls) | 1,527 |
| Guardian | 3 | 338 | 24.6 | 3.9 | 30 s (2 falls) | 1,010 |

## Where it comes from

| Class, creatures | From | Blows | Each | The hardest | In the minute | Share |
|---|---|---|---|---|---|---|
| Blade Dancer, 1 | a swing | 164 | 416 | 579 | 68,185 | 80% |
| Blade Dancer, 1 | mirrorstep | 5 | 1248 | 1900 | 6,242 | 7% |
| Blade Dancer, 1 | ribbon_cut | 9 | 1158 | 1520 | 10,421 | 12% |
| Berserker, unhurt, 1 | a swing | 154 | 495 | 757 | 76,166 | 89% |
| Berserker, unhurt, 1 | ruin | 4 | 2459 | 3090 | 9,834 | 11% |
| Berserker at a tenth of their health, 1 | a swing | 154 | 492 | 687 | 75,800 | 79% |
| Berserker at a tenth of their health, 1 | ruin | 4 | 4957 | 7192 | 19,829 | 21% |
| Guardian, 1 | a swing | 154 | 394 | 552 | 60,603 | 100% |
| Blade Dancer, 5 | a swing | 164 | 422 | 579 | 69,142 | 71% |
| Blade Dancer, 5 | mirrorstep | 5 | 1086 | 1086 | 5,428 | 6% |
| Blade Dancer, 5 | ribbon_cut | 27 | 868 | 868 | 23,447 | 24% |
| Berserker, unhurt, 5 | a swing | 154 | 495 | 768 | 76,283 | 89% |
| Berserker, unhurt, 5 | ruin | 4 | 2459 | 3090 | 9,834 | 11% |
| Berserker at a tenth of their health, 5 | a swing | 154 | 493 | 694 | 75,865 | 79% |
| Berserker at a tenth of their health, 5 | ruin | 4 | 4948 | 7192 | 19,792 | 21% |
| Guardian, 5 | a swing | 154 | 394 | 552 | 60,603 | 100% |
