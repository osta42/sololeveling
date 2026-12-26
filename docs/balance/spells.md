# The Mage's damage, measured

Written by `gradle --offline -PwithSpells runMageServer` (MageSim). A level 100 Mage, 100 Intelligence, no robes, no runes, no critical hits, no combo, a plain staff of the spell's own element (Skyforged, Emberheart, Leviathan, Equilibrium for holy), every stat point spent, one level 100 vindicator 3 blocks away. "Measured" is the whole cast on that one creature. "On the bench" is the same with the bench's 69.3 spell power, to compare with the aim in MageNumbers.

| Spell | School | Kind | Time | Cooldown | Mana paid | Spell power | Hits | Measured | On the bench | Aim | Off by |
|---|---|---|---|---|---|---|---|---|---|---|---|
| paladins:barrier | holy | cast | 0.5 s | 40 s | 150 | 122.1 | 0 | **0** | 0 | 10000 | nothing landed here |
| paladins:battle_banner | holy | cast | 0.0 s | 45 s | 150 | 122.1 | 0 | **0** | 0 | 10000 | nothing landed here |
| paladins:blessed_strikes | holy | held | 2.5 s | 12 s | 122 | 122.1 | 0 | **0** | 0 | 7250 | nothing landed here |
| paladins:circle_of_healing | holy | cast | 0.5 s | 10 s | 100 | 122.1 | 0 | **0** | 0 | 5000 | nothing landed here |
| paladins:divine_protection | holy | cast | 0.0 s | 30 s | 150 | 122.1 | 0 | **0** | 0 | 10000 | nothing landed here |
| paladins:flash_heal | holy | cast | 0.5 s | 6 s | 0 | 122.1 | 0 | **0** | 0 | 4375 | nothing landed here |
| paladins:heal | holy | cast | 1.0 s | 4 s | 0 | 122.1 | 0 | **0** | 0 | 3750 | nothing landed here |
| paladins:holy_beam | holy | held | 5.0 s | 10 s | 125 | 122.1 | 41 | **15799** | 8967 | 7500 | +20% |
| paladins:holy_shock | holy | cast | 1.5 s | 3 s | 62 | 122.1 | 5 | **6061** | 3440 | 3438 | +0% |
| paladins:immolation | holy | cast | 0.0 s | 12 s | 110 | 122.1 | 5 | **15209** | 8632 | 6000 | +44% |
| paladins:judgement | other | cast | 0.5 s | 15 s | 125 | 0.0 | 5 | **118** | 0 | 7500 | -100% |
| paladins:levitate | holy | held | 1.5 s | 24 s | 150 | 122.1 | 0 | **0** | 0 | 10000 | nothing landed here |
| paladins:lightwell | holy | cast | 0.0 s | 45 s | 150 | 122.1 | 0 | **0** | 0 | 10000 | nothing landed here |
| paladins:lightwell_heal | holy | cast | 0.0 s | 2 s | 0 | 122.1 | 0 | **0** | 0 | 2969 | nothing landed here |
| paladins:penance | holy | held | 1.5 s | 12 s | 118 | 122.1 | 9 | **13485** | 7654 | 6750 | +13% |
| sgexpansion:forked_arc | lightning | cast | 1.0 s | 9 s | 100 | 85.1 | 1 | **6143** | 5000 | 5000 | +0% |
| sgexpansion:skybreak | lightning | held | 5.0 s | 24 s | 150 | 85.1 | 15 | **10118** | 8235 | 10000 | -18% |
| sgexpansion:static_dart | lightning | cast | 1.0 s | 0 s | 40 | 85.1 | 1 | **2457** | 2000 | 2000 | +0% |
| sgexpansion:thunderclap | lightning | cast | 0.8 s | 10 s | 100 | 85.1 | 1 | **6143** | 5000 | 5000 | +0% |
| wizards:arcane_barrage | arcane | cast | 0.0 s | 24 s | 150 | 85.1 | 10 | **4672** | 3803 | 10000 | -62% |
| wizards:arcane_beam | arcane | held | 5.0 s | 10 s | 125 | 85.1 | 37 | **9378** | 7634 | 7500 | +2% |
| wizards:arcane_blast | arcane | cast | 1.5 s | 0 s | 40 | 97.9 | 1 | **3072** | 2174 | 2500 | -13% |
| wizards:arcane_blink | arcane | cast | 0.0 s | 12 s | 110 | 97.9 | 0 | **0** | 0 | 6000 | nothing landed here |
| wizards:arcane_bolt | arcane | cast | 1.0 s | 0 s | 40 | 97.9 | 1 | **2826** | 2000 | 2000 | +0% |
| wizards:arcane_evocation | arcane | held | 5.0 s | 45 s | 150 | 97.9 | 0 | **0** | 0 | 10000 | nothing landed here |
| wizards:arcane_explosion | arcane | cast | 1.5 s | 10 s | 100 | 97.9 | 1 | **7065** | 5000 | 5000 | +0% |
| wizards:arcane_missile | arcane | held | 4.0 s | 2 s | 85 | 97.9 | 15 | **6222** | 4404 | 4375 | +1% |
| wizards:fire_blast | fire | cast | 1.5 s | 0 s | 40 | 76.6 | 6 | **2767** | 2505 | 2500 | +0% |
| wizards:fire_breath | fire | held | 5.0 s | 10 s | 125 | 76.6 | 35 | **10353** | 9371 | 7500 | +25% |
| wizards:fire_hydra | fire | cast | 0.0 s | 30 s | 150 | 76.6 | 62 | **9320** | 8436 | 10000 | -16% |
| wizards:fire_meteor | fire | cast | 1.0 s | 10 s | 100 | 76.6 | 8 | **6327** | 5727 | 5000 | +15% |
| wizards:fire_scorch | fire | cast | 1.2 s | 0 s | 40 | 76.6 | 6 | **2436** | 2205 | 2200 | +0% |
| wizards:fire_slash | fire | cast | 1.0 s | 8 s | 100 | 76.6 | 6 | **5529** | 5005 | 5000 | +0% |
| wizards:fire_storm | fire | held | 5.0 s | 20 s | 150 | 76.6 | 21 | **14928** | 13512 | 10000 | +35% |
| wizards:fire_wall | fire | cast | 0.0 s | 24 s | 150 | 76.6 | 15 | **9985** | 9038 | 10000 | -10% |
| wizards:fireball | fire | cast | 1.5 s | 0 s | 40 | 76.6 | 6 | **2850** | 2580 | 2500 | +3% |
| wizards:frost_blizzard | frost | held | 8.0 s | 16 s | 150 | 101.6 | 31 | **20676** | 14097 | 10000 | +41% |
| wizards:frost_elemental | frost | cast | 0.0 s | 30 s | 150 | 101.6 | 31 | **2245** | 1531 | 10000 | -85% |
| wizards:frost_lance | frost | cast | 1.5 s | 8 s | 100 | 101.6 | 1 | **7766** | 5295 | 5000 | +6% |
| wizards:frost_nova | frost | cast | 0.5 s | 10 s | 100 | 101.6 | 1 | **9498** | 6476 | 5000 | +30% |
| wizards:frost_shard | frost | cast | 1.0 s | 0 s | 40 | 101.6 | 1 | **3222** | 2197 | 2000 | +10% |
| wizards:frost_shield | frost | cast | 0.0 s | 30 s | 150 | 101.6 | 0 | **0** | 0 | 10000 | nothing landed here |
| wizards:frost_spikes | frost | cast | 0.0 s | 8 s | 100 | 101.6 | 1 | **8199** | 5591 | 5000 | +12% |
| wizards:frostbolt | frost | cast | 1.1 s | 0 s | 40 | 101.6 | 1 | **3307** | 2255 | 2100 | +7% |

## Rules checked on real spells

| Rule | Holds | Seen |
|---|---|---|
| a staff is a staff to mastery | yes | 1 sgexpansion:staff |
| a spell in the staff may be cast with no book and no rune | yes | arcane bolt |
| with 39 mana a spell of 40 is refused | yes | 39.0 |
| and costs nothing | yes | 39.0 |
| with 40 it goes, and the mana is gone | yes | 0.0 |
| a spell that lands trains the staff | yes | 40 |
| a spell leaves its mark | yes | ARCANE |
| paladins:heal heals its caster and costs mana | yes | health 62.05, mana paid 70.0 |
| paladins:flash_heal heals its caster and costs mana | yes | health 147.52, mana paid 85.0 |
| a beam of 25 ticks is one step of the combo | yes | 1 |
| and takes a fifth of the posture, which stays while it lands | yes | 80.0 of 400.0 |

## The Mage's skills (skill level 10, Skyforged staff)

| Skill | Mana paid | Staff power | Measured | Aim | Off by |
|---|---|---|---|---|---|
| arcane_lance | 28 | 85.1 | **9656** | 8000 | +21% |
| rimebind | 32 | 85.1 | **6040** | 5000 | +21% |
| ember_field | 56 | 85.1 | **7290** | 6000 | +21% |
| last_word | 1375 | 85.1 | **18138** | 15000 | +21% |

## Element marks (quick spells, Equilibrium staff)

| Mark, then spell | What it does | Spell alone | Mark adds on the target | On a creature 2 blocks beside | Its mark |
|---|---|---|---|---|---|
| fire then frost | burst | 3526 | 1920 | 1816 |  |
| fire then lightning | overload | 3737 | 2240 | 0 |  |
| frost then lightning | conduct | 3737 | 1493 | 1495 |  |
| arcane then fire | wildfire | 4111 | 1026 | 0 | marked |
| arcane then frost | shatter | 3737 | 2802 | 0 |  |
| arcane then lightning | siphon | 3737 | 933 | 0 |  |
