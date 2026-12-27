# Results from the testing PC

Written by the testing PC on the branch `test-results` only (docs/TEST-PC.md). One page per test, newest first below.

| The testing PC | |
|---|---|
| Name | DESKTOP-9HF0M4U |
| Processor | AMD Ryzen 9 9950X, 16 cores |
| Graphics card | NVIDIA GeForce RTX 4060 (the processor's own AMD Radeon graphics are also present) |
| Memory | 31.1 GB |
| Screen | one, 1920x1080, so test windows open on the main screen |
| Free disk space | about 271 GB on C: before setup |
| Setup | `READY` on 2026-12-24, commit b342e9b, Temurin JDK 21.0.13, Gradle 9.2.1 |

## The pack here differs from eddiespc's
- **Boss damage limits:** the test copy had the 500 limits from `pack/config` from 2026-12-24 15:27, and has had 1,250 (Legendary Monsters 1,000) since the runs on 479b3fe that began at 16:42. T1, T2 and T4 ran before that; T2 is the only one of them that used the pack. The Modrinth pack on this PC still has the old values (mostly 18 to 25) and is not touched.
- Silent Gear Expansion was 2.5.3 here until 2026-12-25 10:05, and is 2.6.1 (c228b85) since. T18 is the first test with it.

## Notes on this PC
- Norton 360 inspects secure connections with its own certificate, which Java does not know. Gradle's downloads fail with "PKIX path building failed" unless Java uses the Windows certificate list: `JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStore=NUL"`, set for each command, test runs included.

## Results
| Date | Test | Commit | Result |
|---|---|---|---|
| 2026-12-26 | [The gates, G1 to G4](2026-12-26-gates-DESKTOP-9HF0M4U.md) | c4a82e8f | **G1 PASSED**, five parts, 0 failed, never out of memory. **G2 PASSED**, 425/0. **G3 PASSED**: s1 and a1 won, c1 without holes, a1 never under 103 fps here. **G4**: a new gate WON (rank A, lowest 92 fps) and all 16 bosses stood, in two different runs; in one world the new gate never opened, cause still open; `gate-pack.sh` of c4a82e8f says PASSED for "NOT WON" |
| 2026-12-26 | [T29, T31, T32, the mob round](2026-12-26-t29-t31-t32-mob-round-DESKTOP-9HF0M4U.md) | e4720df | **NOT PASSED: floor 14 crashes the game, 2 of 2** (`Floor14Fight.until`, index -1). Floors 11 to 13 and 15 to 19 won; self-tests **819/0** and **338/0**; lift, deep and the Citadel's six PASSED (not the merged version). Asked: 79 s of nobody on floor 18 |
| 2026-12-25 | [T26, one boss, one boss bar](2026-12-25-t26-boss-bars-2.69.2.md) | 10bdebe | **NOT PASSED on 2.69.2**: the Paladin and the Frostmaw have their mod's bar and our target frame over it; the other four have one bar. 2.69.3 not run. Two bosses at once and the Paladin's last phase still open; tests ended by the owner |
| 2026-12-25 | [T28, the keys once more](2026-12-25-t28-keys-2.69.2.md) | 10bdebe | Keys passed on 2.69.2: 171 of 171, H opens the Hunter Board, no Punchy key lost, also when killed while loading. Four menu and tooltip keys on R and Left Alt keep a red mark. Self-tests **813/0** and **338/0** |
| 2026-12-25 | [T25, the pack's default keys](2026-12-25-t25-keys-2.69.0.md) | c4f4def | **NOT PASSED, do not install yet**: ten Punchy keys are added too late and never get the list's values, so H opens no Hunter Board (also on 2.68.5); the first start removes saved Punchy keys from `options.txt`; red marks on R, G, H, Left Alt. Dragon, Ctrl, weapon art, Curios, sword and `[` all right; self-tests **813/0** and **337/0** |
| 2026-12-25 | [T24, the three bosses really lose health](2026-12-25-t24-three-bosses-2.68.5.md) | 10421f5 | **PASSED**: 1,235 to 1,288 health a second, event and health agree on every blow, each dies once with animation and loot; self-test **813/0**. **Raise the version in `neoforge.mods.toml`: it still shows 2.68.4** |
| 2026-12-25 | [T18, the pictures in the whole pack](2026-12-25-t18-pictures-2.68.4.md) | 1918928, 10421f5 | Good: quest book, hunter's pages, skill trees, land and camp names; the cyan picture is the Paladin's own cape seen from very near. **2.68.5 still shows as 2.68.4 in the mods list** |
| 2026-12-24 | [T23 on the testing PC: bosses and the End](2026-12-24-t23-bosses-and-end-2.68.4.md) | 7a92a0f | **FAILED: Paladin, Cloud Golem and Obliterator still lose only 22 to 33 health a second** though the damage event says 1,290 (their own `addDamage` keeps the old limit); the End passes; self-test **813/0** |
| 2026-12-24 | [T16, T18, T20 and T23, run on eddiespc](2026-12-24-t16-t18-t20-t23-eddiespc.md) | 6511acf, d405e9f, 7a92a0f | T16 and T20 passed; **T23's three bosses were wrongly called passed, see the line above**; the End passed; 2.68.4 self-test **813/0**; **T18: the 15 chapter pictures, a look at 4 screens and the names on the HUD and map are left, handed to the testing PC** |
| 2026-12-24 | [T19, the fog wall under Bliss](2026-12-24-t19-fog-wall-bliss-0.19.2.md) | 7e4657f | Straight sides, holes and the jump are gone; **left: speckled edges while it opens, and a ragged top by day**; card time 0.44 → 2.03 ms; Unbound as before |
| 2026-12-24 | [T17, four floors see farther](2026-12-24-t17-floors-see-farther-2.68.1.md) | 7e4657f | Works: 12, 10, 10 and 12 chunks and back to 8, all four gaps closed, 109 to 118 fps |
| 2026-12-24 | [T21 with T16's bells: the thicker flowers](2026-12-24-t21-flowers-and-bells-0.19.2.md) | 7e4657f | PASSED, 0 failures; 1,999 flowers instead of 1,276, **clearly whiter but not close to white**; stutter not measured; the boss's return picture is almost all cyan |
| 2026-12-24 | [T15, both self-tests of the big update](2026-12-24-t15-selftests-2.68.1.md) | 6511acf | Server **813/0**, client **335/0**. **The quest book says the End opens at level 50, the game opens it at 60.** Silent Gear Expansion 2.6.1 is not in the copy yet, so T16 to T20 wait |
| 2026-12-24 | [T9, who heals Ignis](2026-12-24-t9-who-heals-ignis-2.56.0.md) | 479b3fe | PASSED, 0 failures. **Solo Leveling's own Regenerating affix heals him 315 a second when he rolls it**; at blows of 60 he ended at full health. His own healing is 178 in a fight, or nothing |
| 2026-12-24 | [T10 and T12, how far one sees on the lift's floors](2026-12-24-t10-t12-lift-view-distance-2.56.0.md) | 479b3fe | T12 works: floors 11 and 15 go to 10 chunks and back (118 and 81 fps). T10: **at 8 chunks the far ends of floors 2, 12, 13 and 19 have gaps**; 12 and 13 are whole at 10, 2 and 19 only at 12; the two nave pictures are void |
| 2026-12-24 | [T13, automatic part: the Citadel's bosses](2026-12-24-t13-citadel-bosses-2.56.0.md) | 479b3fe | PASSED, 0 failures, every health right; but **the Frostmaw's death was not tested** (a Wroughtnaut came back in its place), and Ignis, the Void Blossom and the Aptrgangr regained what a sword took; hits by hand not done |
| 2026-12-24 | [T8, the fog wall](2026-12-24-t8-fog-wall-2.56.0.md) | 479b3fe | Good without a pack and with both Complementary packs; **with Bliss the trees behind are hidden now, but the wall has straight hard sides and a jagged top**; costs about 0.45 ms a frame with a pack |
| 2026-12-24 | [T3, Ignis and Maledictus at 1,250](2026-12-24-t3-boss-times-at-1250.md) | 479b3fe | Limits right in every fight; neither boss's health ever rose; Ignis dead after 236 s at blows of 150 and 99 s at 400, Maledictus after 91 s and 33 s; **ended FAILED on two "clear of walls" lines**, probably the test's own check; T9 is needed |
| 2026-12-24 | [T6, both self-tests on 2.56.0](2026-12-24-t6-selftests-2.56.0.md) | 479b3fe | Server **790/0**, client **335/0** in its third run; the first two gave 333/2 because the window stayed at 854x480 (cause not known); floor 20's reward now fits; Work page at level 110 still open |
| 2026-12-24 | [T7 and T14 part 1, both floor bosses on 2.56.0](2026-12-24-t7-floor-bosses-chests-2.56.0.md) | 479b3fe | Lift and deep PASSED, 0 failures; 9, 20 and 25 finds; Surgeon beaten in 73 s, Patient in 126 s; floor 20 gave the same scroll twice |
| 2026-12-24 | [T3, first half: Ignis at 500](2026-12-24-t3-ignis-at-500.md) | 04b3019 | Stopped for the new limits of 1,250; in all four fights Ignis healed 0; dead after 207 s at blows of 150 and 94 s at 400 |
| 2026-12-24 | [T7, both floor bosses' chests on 2.51.0](2026-12-24-t7-floor-bosses-chests-2.51.0.md) | 04b3019 | Lift and deep PASSED, 0 failures; 8, 21 and 24 finds, with three and four finished Silent Gear pieces on floors 10 and 20 |
| 2026-12-24 | [T6, both self-tests on 2.51.0](2026-12-24-t6-selftests-2.51.0.md) | 04b3019 | **777/2** and 335/0; both FAILs look like old numbers in the checks, **one is still there in 2.53.0**; floor 20's reward still overlaps "Reward" |
| 2026-12-24 | [T5, the Citadel's chests](2026-12-24-t5-citadel-chests.md) | c2db456 | All 158 PASS and stand properly; two FAIL lines from the test's route; **Hollow Crown still calls itself 0.16.1** |
| 2026-12-24 | [T6, both self-tests on 2.46.0](2026-12-24-t6-selftests-2.46.0.md) | c2db456 | Checks pass (767/0 and 335/0); solo text now whole; on floor 20 the reward runs into the word "Reward" |
| 2026-12-24 | [T4, every floor fought](2026-12-24-t4-every-floor-fought.md) | b342e9b | All 18 floors WON, on 2.42.1; floor 14 stands empty for 102 s if the hunter stops short of the court |
| 2026-12-24 | [T2, the lift and the two boss floors](2026-12-24-t2-lift-and-boss-floors.md) | b342e9b | Both PASSED, 0 failures; the fight pictures show too little of the bosses to judge their looks |
| 2026-12-24 | [T1, both self-tests](2026-12-24-t1-selftests.md) | b342e9b | Checks pass (724/0 and 335/0); one cut-off text found in the pictures, one picture shows nothing useful |
