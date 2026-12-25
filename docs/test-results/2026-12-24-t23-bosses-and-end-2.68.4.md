# T23 on the testing PC: the bosses' damage FAILS, the End and the self-test pass

**Please open T23 again.** It was ticked from eddiespc's run, but on the testing PC the Possessed Paladin, the Cloud Golem and the Obliterator still lose only 22 to 33 health a second.

Commit 7a92a0f: Solo Leveling 2.68.4, Hollow Crown 0.19.2, Legendary Monsters 2.2.4. Whole pack copy with Silent Gear Expansion **2.5.3** (not 2.6.1). Level 100 hunter, normal difficulty.

No tool for parts 1 and 2 was in the repository, so I wrote one: `2026-12-24-t23-bosses-and-end-2.68.4/T23Trial.java.txt`. As with `boss-trial.sh`, it was copied in for each run and removed afterwards; no mod code was changed.

## Part 1, the bosses: FAILED
120 blows of 3,000 (player attack), one every 10 ticks, for 60 seconds. "Reported" is `LivingDamageEvent.Post`; "health lost" is the fall in `getHealth()`, tick by tick.

| Boss (its own health) | Reported damage | Reported a second | Health lost | **Really lost a second** | First blow: reported / lost |
|---|---|---|---|---|---|
| Possessed Paladin (30,410) | 77,403 | 1,290 | 1,976 | **33** | 1,953 / 18 |
| Cloud Golem (16,139) | 76,125 | 1,269 | 1,353 | **23** | 1,606 / 17 |
| The Obliterator (27,132) | 77,142 | 1,286 | 1,583 | **26** | 2,035 / 14 |
| Withered Abomination, for comparison (9,477) | 9,507 | - | all | **dead after 5.1 s** | 2,067 / 2,067 |

An earlier run with the three bosses' health raised to 400,000 gave the same: 33, 22 and 28 a second. The boss bars in the pictures agree: after 30 seconds of blows the Paladin stands at 29,439 of 30,410.

At 33 a second a Citadel Paladin with 21,000 health would take over ten minutes, however hard the hunter hits.

### Cause (read from the boss mod's compiled classes)
Legendary Monsters' full bosses do not lose health the usual way:
- `IAnimatedBoss.setHealth` does nothing on the server after the first tick, and `getHealth` returns `getMaxHealth() - totalDamageTaken`.
- `totalDamageTaken` grows only in `IAnimatedBoss.addDamage(float, DamageSource)`. `ForgeEvents.addDamage` calls it from **`LivingIncomingDamageEvent`**.
- `addDamage` takes `Math.min(amount, damageCap())` **itself** and then applies armour. `BossCapMixin` changes the `damageCap()` call in `hurt` only, so the limit in `addDamage` still holds.
- The limits in the copy's `legendary_monsters-common.toml` are still 21 (Paladin), 18 (Cloud Golem) and 20 (Obliterator). Only the mini-boss limit is 1,000.

Two things to mind in a fix:
- Lifting the limit in `addDamage` alone would leave **no limit a second**: `CitadelSpoils.onBossHurt` works on `LivingDamageEvent.Pre`, which these bosses' health never follows.
- A test must compare `getHealth()` before and after. The damage event says about 1,290 a second while the health hardly moves. eddiespc's 1,311 to 1,314 are close to my "reported" numbers, so they may have been read from the event; I have not seen how they were measured.

No mixin error naming Solo Leveling or Legendary Monsters in any of the three logs.

## Part 2, the End: PASSED
Ten minutes in each place, one hunter, simulation distance 12, nothing removed.

| | `the_end`, 400 80 0 | `end_barrens`, -1823 118 480 |
|---|---|---|
| Endermen in that biome | 562 | 405 |
| Wild Nulljaws | 0 | 4 came, **never more than 4 at once** |
| Anything else in that biome | nothing | nothing |
| Endermen by minute (all biomes near) | 100 60 48 60 52 50 36 56 44 56 | 106 56 52 54 54 51 63 55 55 47 |

- No Behender, no mutant enderman, nothing of Alex's Mobs anywhere.
- 9 zombies, 10 skeletons and 4 phantoms came near the barrens, all of them in Stellarity's own lands beside it (`end_shrubland`, `ender_wastes`), where the game's own creatures are allowed.
- 400 80 0 is empty air in this world: a first run there without ground gave nothing at all and does not count. The numbers above are with a 97 x 97 platform of end stone at height 54.
- The totals are lower than eddiespc's 7,363 and 11,049 because here nothing was killed or taken away; the room for monsters stayed full at about 70.

## Part 3: PASSED
`runSelftestServer`: **813 passed, 0 failed**. The mods list says Solo Leveling System 2.68.4.

## Seen along the way
The Paladin has a large flat cyan effect of his own that fills much of the picture close up (`posessed_paladin-30s.jpg`). That may be what covered T21's picture `again`; T18 part 4 is still to be checked properly.

## Still open here
T18's pictures wait for the owner's own yes on this PC to download Silent Gear Expansion 2.6.1; T22 waits for its questions too.
