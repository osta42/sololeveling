# The Mage's scroll spells, 2.79.3 (point 4c)

Testing PC, 27 December. Branch `claude/scroll-buff`, 01f57db1, from the finished 2.79.2. The whole of the note up to 27d2659c (points 1 to 8) was read.

**State 03:15: built, self-tested, measured in the small world. The whole pack is running now (old numbers first, then new) and comes below. Not installed.**

## Before anything was changed
Measured again on 2.79.2 with Silent Gear Expansion 2.8.1 (built here from `origin/starter-kit`; this PC only had 2.6.1): the table of 26 December comes out again, to within 2 percent.

**Neither summon misses.**
- **Arcane Barrage** (4,449): 10 bolts land, about 27 were assumed. `LANDED` 5.4 was wrong; it is 1.96.
- **Frost Elemental** (2,245): 29 of its 31 blows are its fists, and those did not count as its Mage's magic at all: 44 each. Now they do (`SummonBlowMixin`), and `LANDED` follows what is measured.

## What was changed
- `SHORT` 5,000 to 10,000, `LONG` 10,000 to 20,000.
- The two above, and `LANDED` of Hydra and Fire Wall set to what they really land (they fell a quarter to a third short of the new aim).
- Quick spells, the System's skills and mana: unchanged. **Held or quick spells with a cooldown under 8 seconds rise too,** as they lie between the quick ones and `SHORT`: Holy Shock 6,061 to 9,364, Arcane Missile 5,471 to 10,105.

| Spell | Before | Now |
|---|---|---|
| Static Dart (no cooldown) | 2,457 | 2,457 |
| Arcane Explosion | 6,143 | 12,286 |
| Forked Arc, Thunderclap | 6,143 | 12,286 |
| Arcane Beam | 9,433 | 18,566 |
| Skybreak | 10,104 | 20,099 |
| Arcane Barrage | 4,449 | 25,742 |
| Frost Elemental | 2,245 | 28,273 |
| Fire Hydra | 9,446 | 22,083 |
| Fire Wall | 9,985 | 22,100 |
| Frost Blizzard | 19,630 | 37,271 |

One level 100 creature, the whole cast, a staff of the spell's own element. All 34: `docs/balance/spells.md`. On the scale of the aim itself (bench) Barrage is 5 percent over and the Elemental 4 percent under.

**Far over the aim, as before, not touched:** Blizzard, Holy Beam 31,516, Immolation 30,414, Fire Storm 29,843, Penance 26,964.

## Self-tests (01f57db1)
- Server, with the real spell mods: **1,045 passed, 0 failed** (gates: c3 only, nothing of the gates was changed).
- Client: **426 passed, 0 failed**.
