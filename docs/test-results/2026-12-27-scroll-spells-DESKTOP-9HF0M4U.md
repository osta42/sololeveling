# The Mage's scroll spells, 2.79.3 (point 4c)

Testing PC, 27 December, 03:45. Branch `claude/scroll-buff`, **771256bd**, from the finished 2.79.2. The note up to 27d2659c (points 1 to 8) was read.

**Finished and passed. Not installed; it waits for the owner's yes.** (This replaces the first report of 03:15, whose explanation of the Barrage was wrong; see below.)

## In the whole pack
Mage of level 100, Attack path, Skyforged staff, no robes, runes or charms, on a level 100 creature. Silent Gear Expansion 2.8.1, built here from `origin/starter-kit` (this PC only had 2.6.1).

| Spell | 2.79.2: hits, one hit, whole cast | 2.79.3: hits, one hit, whole cast |
|---|---|---|
| Arcane Explosion | 1, 6,143, **6,143** | 1, 12,286, **12,286** |
| Static Dart | 1, 2,457, **2,457** | the same |
| Skybreak | 10, 1,005, **10,118** | 10, 2,010, **20,140** |
| Fire Hydra (fire staff) | 36, up to 1,677, **59,167** | 36, 1,691, **61,265** |
| Frost Blizzard (frost staff) | 30, up to 1,050, **18,191** | 27, up to 2,100, **35,804** |
| Arcane Barrage | 28, about 740, **21,309** | 28, 843, **24,611** |
| Frost Elemental (frost staff) | 31, 44, **2,245** | 31, 981, **29,254** |

- **Arcane Explosion is not at fault:** one blow in the thousands, before too.
- **Hydra and Blizzard with a Skyforged staff,** by sum, not measured: about 37,000 and 16,000 (Blizzard before: 8,000).
- The test hunter of the pack has 100 Intelligence, the owner's save about 119 counted.

## What was found
1. **The bolts of the Barrage and the Hydra counted as the hunter's own quick spells,** each with that spell's far larger factor and a step of the combo. Only with a real player: the hunter of the small world is made up, and the bolts could not find him, so there it showed 4,449 and 9,446. In play they did 21,309 and 59,167. Now each bolt belongs to the summoning spell, one cast in all, and the small world agrees with the pack.
2. **`LANDED` of the Barrage was about right** (28 bolts land). The 10 bolts of the first report came from the same made-up hunter.
3. **The Frost Elemental's fists** (29 of its 31 blows) did not count as its Mage's magic: 44 each. Now they do.

## What was changed
- `SHORT` 5,000 to 10,000, `LONG` 10,000 to 20,000. Quick spells, the System's skills and mana unchanged.
- Spells with a cooldown under 8 seconds rise too, as they lie between: Holy Shock 6,061 to 9,364, Arcane Missile 5,471 to 10,100.
- Barrage and Elemental are on the new aim (bench 20,033 and 19,946 of 20,000).
- All 34 spells: `docs/balance/spells.md`.

**For the owner to choose: the Hydra.** On its aim it would do 22,000, a good third of what it did in play until now. As the wish was stronger scrolls, it was **left as strong as it was**, three times its aim. `LANDED` 15.5 instead of 5.6 puts it on the aim.
Also well over the aim, as before: Blizzard, Immolation, Fire Storm, Holy Beam, Penance.

## A gate Lord against this Mage alone (whole pack, Purge)
Seconds from his rising to his fall. The hunter cannot die, stands near him and always casts the strongest spell that is ready.

| Lord | Health | Scrolls only, before | now | With Arcane Lance, before | now |
|---|---|---|---|---|---|
| A (a8) | 7,999 | 7.0 | **5.3** | 0.05 | 0.05 |
| S (s8) | 37,800 | 20.8 | **18.5** | 21.0 | 21.0 |

**The rank A Lord falls to a single Arcane Lance** (9,690), before this change too: Mage magic has no boss limit (owner). The S Lord hardly falls faster, though the spells do twice as much. Why was not looked into; probably his phases, in which he cannot be hurt. One fight each, so half a second here or there means nothing.

## Self-tests (771256bd)
- Server, with the real spell mods: **1,046 passed, 0 failed** (gates: c3 only, nothing of the gates was changed).
- Client: **426 passed, 0 failed**.
- Whole pack: own world unchanged, lowest 95 frames a second. The script says "FAIL" at its end because this short run leaves out the new gate and the 16 bosses it looks for; all four gates were won.
