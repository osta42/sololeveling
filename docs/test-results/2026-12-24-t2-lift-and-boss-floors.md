# T2. The lift and the two boss floors in the whole pack (2026-12-24)

Commit b342e9b. The log confirms Solo Leveling 2.42.1 and Hollow Crown 0.16.1. Run on DESKTOP-9HF0M4U, one after the other, nothing else running.

| Run | Command | Result | Time |
|---|---|---|---|
| Lift | `bash hollowcrown/tools/boss-trial.sh "$P" lift` | **PASSED, 0 failures** | 3 min 41 s |
| Boss floors | `bash hollowcrown/tools/boss-trial.sh "$P" deep` | **PASSED, 0 failures** (floors 10 and 20 won) | 6 min 4 s |

The lift run covered: down to the vault and back, both chests opened, the way down staying shut while a boss stands, the basement, the bridge, the dial's menu, the gate, the ride to floor 1, floor 1 won, on to floor 2, and home again.

The boss damage limits in this pack are the old ones, not 130 (see README.md). The test does not measure how long the fights last, so this result does not answer T3.

## Pictures
All 49 were looked at, on sheets at about half size. No missing textures, no holes, no missing scenery seen in the hall, vault, basement, car, shaft, floors 1 and 2, the theatre, the nave and the void.

### Pictures that do not show enough
- **The Head Surgeon's fight** (`boss-deep-fight10-1` to `-6`): 1, 3, 4 and 6 show the empty floor, with the boss out of view or only at the edge. 2 and 5 show parts of it, very close. `boss-deep-surgeon` shows it whole, but small and dark.
- **The First Patient's fight** (`boss-deep-fight20-8` to `-11`): four almost equal pictures, with a glowing purple shape filling the middle.
So the fights are proven by the checks, but how both bosses look and move in a fight cannot be judged from these. Cameras that follow the boss from further off would settle it.

### For the owner's eye, not faults
- Floor 1 is very dark from the car (`boss-lift-floor`, `boss-lift-floor-out`).
- `boss-lift-ride-up`: the block in the middle of the car's ceiling is a dull blue-grey, while the lamps on the walls glow.

![floor 1 from the car](2026-12-24-t2-lift-and-boss-floors/boss-lift-floor-out.jpg)
![the Surgeon's fight](2026-12-24-t2-lift-and-boss-floors/boss-deep-fight10-3.jpg)
![the Patient's fight](2026-12-24-t2-lift-and-boss-floors/boss-deep-fight20-9.jpg)
![the car's ceiling](2026-12-24-t2-lift-and-boss-floors/boss-lift-ride-up.jpg)

## In the logs
- One "Can't keep up" in each run, 2.3 s and 2.1 s behind, about 16 s after the log's first view distance change, right as it changes to 32.
- 1433 error lines in each run, the same number both times. The most frequent are Inventory Particles looking for items that this Minecraft version does not have, and a missing subtitle text. A search found no error or stack trace naming our two mods.
