# The Mage's damage, measured

Written by `gradle --offline -PwithSpells runMageServer` (MageSim). A level 100 Mage, 100 Intelligence, no robes, no runes, no critical hits, no combo, a plain staff of the spell's own element (Skyforged, Emberheart, Leviathan, Equilibrium for holy), every stat point spent, one level 100 vindicator 3 blocks away. "Measured" is the whole cast on that one creature. "On the bench" is the same with the bench's 69.3 spell power, to compare with the aim in MageNumbers.

| Spell | School | Kind | Time | Cooldown | Mana paid | Spell power | Hits | Measured | On the bench | Aim | Off by |
|---|---|---|---|---|---|---|---|---|---|---|---|
| paladins:barrier | holy | cast | 0.5 s | 40 s | 150 | 122.1 | 0 | **0** | 0 | 20000 | nothing landed here |
| paladins:battle_banner | holy | cast | 0.0 s | 45 s | 150 | 122.1 | 0 | **0** | 0 | 20000 | nothing landed here |
| paladins:blessed_strikes | holy | held | 2.5 s | 12 s | 122 | 122.1 | 0 | **0** | 0 | 14500 | nothing landed here |
| paladins:circle_of_healing | holy | cast | 0.5 s | 10 s | 100 | 122.1 | 0 | **0** | 0 | 10000 | nothing landed here |
| paladins:divine_protection | holy | cast | 0.0 s | 30 s | 150 | 122.1 | 0 | **0** | 0 | 20000 | nothing landed here |
| paladins:flash_heal | holy | cast | 0.5 s | 6 s | 0 | 122.1 | 0 | **0** | 0 | 8125 | nothing landed here |
| paladins:heal | holy | cast | 1.0 s | 4 s | 0 | 122.1 | 0 | **0** | 0 | 6250 | nothing landed here |
| paladins:holy_beam | holy | held | 5.0 s | 10 s | 125 | 122.1 | 37 | **31516** | 17887 | 15000 | +19% |
| paladins:holy_shock | holy | cast | 1.5 s | 3 s | 62 | 122.1 | 5 | **9364** | 5315 | 5313 | +0% |
| paladins:immolation | holy | cast | 0.0 s | 12 s | 110 | 122.1 | 5 | **30414** | 17262 | 12000 | +44% |
| paladins:judgement | other | cast | 0.5 s | 15 s | 125 | 0.0 | 5 | **118** | 0 | 15000 | -100% |
| paladins:levitate | holy | held | 1.5 s | 24 s | 150 | 122.1 | 0 | **0** | 0 | 20000 | nothing landed here |
| paladins:lightwell | holy | cast | 0.0 s | 45 s | 150 | 122.1 | 0 | **0** | 0 | 20000 | nothing landed here |
| paladins:lightwell_heal | holy | cast | 0.0 s | 2 s | 0 | 122.1 | 0 | **0** | 0 | 3906 | nothing landed here |
| paladins:penance | holy | held | 1.5 s | 12 s | 118 | 122.1 | 9 | **26964** | 15304 | 13500 | +13% |
| sgexpansion:forked_arc | lightning | cast | 1.0 s | 9 s | 100 | 85.1 | 1 | **12286** | 10000 | 10000 | +0% |
| sgexpansion:skybreak | lightning | held | 5.0 s | 24 s | 150 | 85.1 | 10 | **20099** | 16360 | 20000 | -18% |
| sgexpansion:static_dart | lightning | cast | 1.0 s | 0 s | 40 | 85.1 | 1 | **2457** | 2000 | 2000 | +0% |
| sgexpansion:thunderclap | lightning | cast | 0.8 s | 10 s | 100 | 85.1 | 1 | **12286** | 10000 | 10000 | +0% |
| wizards:arcane_barrage | arcane | cast | 0.0 s | 24 s | 150 | 85.1 | 36 | **24557** | 19988 | 20000 | -0% |
| wizards:arcane_beam | arcane | held | 5.0 s | 10 s | 125 | 85.1 | 39 | **18620** | 15156 | 15000 | +1% |
| wizards:arcane_blast | arcane | cast | 1.5 s | 0 s | 40 | 97.9 | 1 | **3072** | 2174 | 2500 | -13% |
| wizards:arcane_blink | arcane | cast | 0.0 s | 12 s | 110 | 85.1 | 0 | **0** | 0 | 12000 | nothing landed here |
| wizards:arcane_bolt | arcane | cast | 1.0 s | 0 s | 40 | 85.1 | 1 | **2457** | 2000 | 2000 | +0% |
| wizards:arcane_evocation | arcane | held | 5.0 s | 45 s | 150 | 85.1 | 0 | **0** | 0 | 20000 | nothing landed here |
| wizards:arcane_explosion | arcane | cast | 1.5 s | 10 s | 100 | 85.1 | 1 | **12286** | 10000 | 10000 | +0% |
| wizards:arcane_missile | arcane | held | 4.0 s | 2 s | 85 | 85.1 | 19 | **10078** | 8203 | 8125 | +1% |
| wizards:fire_blast | fire | cast | 1.5 s | 0 s | 40 | 76.6 | 6 | **2767** | 2505 | 2500 | +0% |
| wizards:fire_breath | fire | held | 5.0 s | 10 s | 125 | 76.6 | 35 | **20696** | 18733 | 15000 | +25% |
| wizards:fire_hydra | fire | cast | 0.0 s | 30 s | 150 | 76.6 | 62 | **61265** | 55456 | 20000 | +177% |
| wizards:fire_meteor | fire | cast | 1.0 s | 10 s | 100 | 76.6 | 8 | **12650** | 11450 | 10000 | +15% |
| wizards:fire_scorch | fire | cast | 1.2 s | 0 s | 40 | 76.6 | 6 | **2436** | 2205 | 2200 | +0% |
| wizards:fire_slash | fire | cast | 1.0 s | 8 s | 100 | 76.6 | 6 | **11053** | 10005 | 10000 | +0% |
| wizards:fire_storm | fire | held | 5.0 s | 20 s | 150 | 76.6 | 21 | **29843** | 27013 | 20000 | +35% |
| wizards:fire_wall | fire | cast | 0.0 s | 24 s | 150 | 76.6 | 15 | **22100** | 20004 | 20000 | +0% |
| wizards:fireball | fire | cast | 1.5 s | 0 s | 40 | 76.6 | 6 | **2850** | 2580 | 2500 | +3% |
| wizards:frost_blizzard | frost | held | 8.0 s | 16 s | 150 | 101.6 | 29 | **39384** | 26853 | 20000 | +34% |
| wizards:frost_elemental | frost | cast | 0.0 s | 30 s | 150 | 101.6 | 31 | **29254** | 19946 | 20000 | -0% |
| wizards:frost_lance | frost | cast | 1.5 s | 8 s | 100 | 101.6 | 1 | **15973** | 10891 | 10000 | +9% |
| wizards:frost_nova | frost | cast | 0.5 s | 10 s | 100 | 101.6 | 1 | **18996** | 12952 | 10000 | +30% |
| wizards:frost_shard | frost | cast | 1.0 s | 0 s | 40 | 101.6 | 1 | **3222** | 2197 | 2000 | +10% |
| wizards:frost_shield | frost | cast | 0.0 s | 30 s | 150 | 101.6 | 0 | **0** | 0 | 20000 | nothing landed here |
| wizards:frost_spikes | frost | cast | 0.0 s | 8 s | 100 | 101.6 | 1 | **16399** | 11181 | 10000 | +12% |
| wizards:frostbolt | frost | cast | 1.1 s | 0 s | 40 | 101.6 | 1 | **3307** | 2255 | 2100 | +7% |

## Cooldown spells outside 10,000 to 20,000

The owner tunes these while playing. Everything is in `src/main/java/com/sololeveling/MageNumbers.java`: `SHORT` and `LONG` move all cooldown spells, `QUICK` and `QUICK_SLOW` the quick ones. For one spell alone, set its line in `LANDED` (add one if it has none): half the number there makes the spell twice as strong. `BENCH` stands for 69.3 spell power; a staff with more hits harder in proportion. Judgement is a blow with a weapon, not magic: its damage follows the weapon in hand.

| Spell | Measured | Aim |
|---|---|---|
| paladins:holy_beam | 31516 | 15000 |
| paladins:immolation | 30414 | 12000 |
| paladins:judgement | 118 | 15000 |
| paladins:penance | 26964 | 13500 |
| sgexpansion:skybreak | 20099 | 20000 |
| wizards:arcane_barrage | 24557 | 20000 |
| wizards:fire_breath | 20696 | 15000 |
| wizards:fire_hydra | 61265 | 20000 |
| wizards:fire_storm | 29843 | 20000 |
| wizards:fire_wall | 22100 | 20000 |
| wizards:frost_blizzard | 39384 | 20000 |
| wizards:frost_elemental | 29254 | 20000 |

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
| paladins:heal heals its caster and costs mana | yes | health 31.525, mana paid 70.0 |
| paladins:flash_heal heals its caster and costs mana | yes | health 74.26, mana paid 85.0 |
| a beam of 25 ticks is one step of the combo | yes | 1 |
| and takes a fifth of the posture, which stays while it lands | yes | 80.0 of 400.0 |

## The Mage's skills (skill level 10, Skyforged staff)

| Skill | Mana paid | Staff power | Measured | Aim | Off by |
|---|---|---|---|---|---|
| arcane_lance | 28 | 85.1 | **9656** | 8000 | +21% |
| rimebind | 32 | 85.1 | **6040** | 5000 | +21% |
| ember_field | 56 | 85.1 | **7187** | 6000 | +20% |
| last_word | 1375 | 85.1 | **18138** | 15000 | +21% |

## Element marks (quick spells, Equilibrium staff)

| Mark, then spell | What it does | Spell alone | Mark adds on the target | On a creature 2 blocks beside | Its mark |
|---|---|---|---|---|---|
| fire then frost | burst | 3526 | 1921 | 1816 |  |
| fire then lightning | overload | 3737 | 2240 | 0 |  |
| frost then lightning | conduct | 3737 | 1493 | 1495 |  |
| arcane then fire | wildfire | 4111 | 1026 | 0 | marked |
| arcane then frost | shatter | 3737 | 2802 | 0 |  |
| arcane then lightning | siphon | 3737 | 933 | 0 |  |
