# T13, automatic part: all the Citadel's bosses (2026-12-24)

Commit 479b3fe, Solo Leveling 2.56.0, Hollow Crown 0.17.1, whole pack. Run on DESKTOP-9HF0M4U, 17:49:30 to 18:04:44: `boss-trial.sh "$P"`.

**PASSED, 0 failures.** 144 checks ok, every boss came with the health asked for, no "Can't keep up". 59 pictures, all looked at.
**The by-hand half (one hit from each, without armour and in netherite) has not been done.**

| Boss | Health | Netherite sword: blows, health taken | Fight pictures |
|---|---|---|---|
| Ferrous Wroughtnaut (pass) | 21,000 | 25, **0** | good |
| Frostmaw (frost) | 21,000 | 12, 84.4 | good, but its death was not tested, see below |
| Ignis (ember) | 21,000 | 25, 70.3 | good |
| Void Blossom (verdant) | 21,000 | 25, 170.2 | good |
| Possessed Paladin | 21,000 | 14, 28.9 | good |
| Aptrgangr | 22,000 | 14, 77.1 | good |
| Fractured Apostle | 23,000 | 0 (never in reach) | the boss is small and far off |
| Withered Abomination | 24,000 | 14, 46.8 | very dark, only an outline |
| Maledictus | 25,000 | 14, 73.3 | good |

Each left one chest, stayed away from a hunter who had beaten it, and lost its body. The lift, the vault, the basement and floor 1 passed too. The test's hits on the hunter are cancelled, so the run says nothing about how hard anyone hits.

## What the check marks do not show
1. **The Frostmaw's death was not tested.** In `boss-warden1-dead` the dying boss is a Wroughtnaut. The test leaves the Frostmaw by flying 1,800 blocks west, and `CitadelFights.java:131` then rightly takes the hunter to come by the pass. So the boss that "came back" and died was the pass's warden. That is the test's route, not a fault of the mod, but the Frostmaw's return, death and chest are uncovered. The test only counts who came back; it does not check which boss it is.
2. **Ignis, the Void Blossom and the Aptrgangr got their health back during the fight.** The sword took 70, 170 and 77 from them, yet each stood at full health in the lines around and after the blows (the Void Blossom once at 20,993). The Frostmaw, the Paladin, the Abomination and Maledictus kept their losses. T3 gave "healed 0" for Ignis with blows struck by the test itself, so the two runs do not agree. What heals them is not in this log; T9 asks that question about Ignis and is queued.
3. **Five fights ended by the game's own kill**, because blows of 60 did not finish the boss in 300 ticks. The test first sets the health to 2 in 100 (420). Left at that moment:

| Boss | Health left |
|---|---|
| Wroughtnaut (twice) | 509 both times |
| Void Blossom | 1,424 |
| Ignis | 4,690 |
| Paladin | 20,855 |

   All are above 420. Either they healed, or the lowering did not fully take; the log does not say which. It matters most for the Paladin, who was nearly full.
4. The Wroughtnaut lost nothing to 25 sword blows from the front. Whether that is meant was not checked.

![Whose death is this? Picture boss-warden1-dead](2026-12-24-t13-citadel-bosses-2.56.0/warden1-dead.jpg)

## Floor 1's creatures
In the lift part they had 2,050 health, the porters 9,900. T14 expects about 2,285 and 11,030 at hunter level 110; the hunter's level is not in this log, so this does not answer T14.

## Pictures
![1](2026-12-24-t13-citadel-bosses-2.56.0/sheet-all-1.jpg)
![2](2026-12-24-t13-citadel-bosses-2.56.0/sheet-all-2.jpg)
![3](2026-12-24-t13-citadel-bosses-2.56.0/sheet-all-3.jpg)
![4](2026-12-24-t13-citadel-bosses-2.56.0/sheet-all-4.jpg)
![5](2026-12-24-t13-citadel-bosses-2.56.0/sheet-all-5.jpg)
