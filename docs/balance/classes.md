# The Blade Dancer, the Berserker and the Guardian, measured

Written by `gradle --offline runClassServer` (ClassSim). The bench of `docs/CLASSES.md`: level 100, the stats that matter at 100, a plain Skyforged sword, mastery 10, skill level 10, on level 100 vindicators that cannot die. A minute of swings at full speed, each on one creature (the pack's own swings strike several), and of every job skill the moment it is ready. Every creature strikes once a second and every fourth blow is dodged; the Blade Dancer dodges once a second in the Slipstream. Mana is given freely and only counted. Netherite armour. No staggers, no critical strikes, no enchantments, no second weapon.

| Class | Creatures | Attack damage | Swings a second | A swing | The biggest hit | A second, all creatures | In the minute | Mana |
|---|---|---|---|---|---|---|---|---|
| Blade Dancer | 1 | 83.4 | 2.72 | **411** | 3908 | **1,811** | 108,645 | 770 |
| Berserker, unhurt | 1 | 84.8 | 2.56 | **497** | 3863 | **1,896** | 113,764 | 455 |
| Berserker at a tenth of their health | 1 | 84.8 | 2.56 | **491** | 7192 | **2,169** | 130,154 | 455 |
| Guardian | 1 | 83.4 | 2.56 | **401** | 3338 | **1,378** | 82,681 | 490 |
| Blade Dancer | 5 | 83.4 | 2.72 | **414** | 3908 | **3,147** | 188,847 | 770 |
| Berserker, unhurt | 5 | 84.8 | 2.56 | **498** | 3863 | **3,524** | 211,443 | 455 |
| Berserker at a tenth of their health | 5 | 84.8 | 2.56 | **491** | 7192 | **4,161** | 249,682 | 455 |
| Guardian | 5 | 83.4 | 2.56 | **401** | 6753 | **3,118** | 187,069 | 490 |

## How long they stand

The same, but the hunter's health is their own, with no food, potions or natural healing. "Lands" is the first blow after armour and the class's own guard. A hunter who falls starts again at full health.

| Class | Creatures | Health | A blow | Lands | Stands | Damage a second meanwhile |
|---|---|---|---|---|---|---|
| Blade Dancer | 1 | 330 | 24.6 | 18.2 | 60 s (1 falls) | 1,817 |
| Berserker | 1 | 330 | 24.6 | 18.2 | the whole minute | 1,926 |
| Guardian | 1 | 338 | 24.6 | 4.2 | the whole minute | 1,378 |
| Blade Dancer | 3 | 330 | 24.6 | 18.2 | 15 s (4 falls) | 2,267 |
| Berserker | 3 | 330 | 24.6 | 18.2 | the whole minute | 2,907 |
| Guardian | 3 | 338 | 24.6 | 4.3 | the whole minute | 2,198 |

## Where it comes from

| Class, creatures | From | Blows | Each | The hardest | In the minute | Share |
|---|---|---|---|---|---|---|
| Blade Dancer, 1 | a swing | 159 | 411 | 579 | 65,360 | 60% |
| Blade Dancer, 1 | last_dance | 13 | 695 | 3908 | 9,037 | 8% |
| Blade Dancer, 1 | mirrorstep | 7 | 1202 | 1900 | 8,413 | 8% |
| Blade Dancer, 1 | razor_waltz | 58 | 135 | 190 | 7,843 | 7% |
| Blade Dancer, 1 | ribbon_cut | 12 | 1086 | 1520 | 13,026 | 12% |
| Blade Dancer, 1 | slipstream | 36 | 138 | 190 | 4,966 | 5% |
| Berserker, unhurt, 1 | a swing | 153 | 497 | 757 | 76,021 | 67% |
| Berserker, unhurt, 1 | red_harvest | 9 | 1876 | 2318 | 16,885 | 15% |
| Berserker, unhurt, 1 | ruin | 4 | 1766 | 1766 | 7,063 | 6% |
| Berserker, unhurt, 1 | warpath | 4 | 3449 | 3863 | 13,795 | 12% |
| Berserker at a tenth of their health, 1 | a swing | 153 | 491 | 687 | 75,100 | 58% |
| Berserker at a tenth of their health, 1 | red_harvest | 9 | 2296 | 2839 | 20,661 | 16% |
| Berserker at a tenth of their health, 1 | ruin | 4 | 4880 | 7192 | 19,522 | 15% |
| Berserker at a tenth of their health, 1 | warpath | 4 | 3718 | 4732 | 14,871 | 11% |
| Guardian, 1 | a swing | 154 | 401 | 552 | 61,785 | 75% |
| Guardian, 1 | bulwark | 7 | 361 | 570 | 2,524 | 3% |
| Guardian, 1 | gatebreaker | 5 | 1563 | 1954 | 7,816 | 9% |
| Guardian, 1 | oathwall | 1 | 3338 | 3338 | 3,338 | 4% |
| Guardian, 1 | sanctum | 20 | 361 | 532 | 7,219 | 9% |
| Blade Dancer, 5 | a swing | 159 | 414 | 579 | 65,751 | 35% |
| Blade Dancer, 5 | last_dance | 13 | 695 | 3908 | 9,037 | 5% |
| Blade Dancer, 5 | mirrorstep | 7 | 1434 | 1900 | 10,041 | 5% |
| Blade Dancer, 5 | razor_waltz | 320 | 128 | 190 | 41,086 | 22% |
| Blade Dancer, 5 | ribbon_cut | 36 | 1104 | 1520 | 39,729 | 21% |
| Blade Dancer, 5 | slipstream | 180 | 129 | 190 | 23,203 | 12% |
| Berserker, unhurt, 5 | a swing | 153 | 498 | 768 | 76,142 | 36% |
| Berserker, unhurt, 5 | red_harvest | 45 | 1611 | 2318 | 72,506 | 34% |
| Berserker, unhurt, 5 | ruin | 4 | 1766 | 1766 | 7,063 | 3% |
| Berserker, unhurt, 5 | warpath | 20 | 2787 | 3863 | 55,732 | 26% |
| Berserker at a tenth of their health, 5 | a swing | 153 | 491 | 695 | 75,192 | 30% |
| Berserker at a tenth of their health, 5 | red_harvest | 45 | 1972 | 2839 | 88,724 | 36% |
| Berserker at a tenth of their health, 5 | ruin | 4 | 4880 | 7192 | 19,522 | 8% |
| Berserker at a tenth of their health, 5 | warpath | 20 | 3312 | 4732 | 66,243 | 27% |
| Guardian, 5 | a swing | 154 | 401 | 552 | 61,785 | 33% |
| Guardian, 5 | bulwark | 40 | 332 | 570 | 13,270 | 7% |
| Guardian, 5 | gatebreaker | 25 | 2058 | 3419 | 51,453 | 28% |
| Guardian, 5 | oathwall | 5 | 4438 | 6753 | 22,188 | 12% |
| Guardian, 5 | sanctum | 100 | 384 | 532 | 38,373 | 21% |
