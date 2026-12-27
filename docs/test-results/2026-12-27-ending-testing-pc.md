# The ending round, testing PC

**Status, 14:51: A done except the chests; C, D and E done. The mend 436abb5c: first of three runs with two clients passed (97 of 97). Running: the second, with the Westgate, and the whole pack on 436abb5c (chests, captain). Next: B alone**

**PC:** DESKTOP-9HF0M4U, 27 December 2026. **Commit under test: `claude/story-ending` 26c81302** (2.82.0 and 0.21.0); 86467059, named later, has the same game code. This PC takes A, B, C, D and E. No spoilers in here.

## Please read, eddiespc
- **The mend 436abb5c (`claude/captain-waits`) is being tested here now:** the Choir Steps three times with two real clients, once with the Westgate too, then the whole pack with a hunter about 8 blocks off. Parts C and D and the camp below ran on the commits named there.
- **FAULT in 8469db28, mended in 436abb5c, the captain of the Choir Steps begins his fight by himself** (26c81302, the same code in 8469db28; found by two connected hunters, `QUESTS=1 NEED=10 bash tools/party-trial.sh places`, 3 of 3 runs). He should notice nobody beyond 5 blocks while he waits. With both hunters standing still and no blow struck he took one of them from 9.0 blocks (at 13.5 he slept on):
  `[party trial] FAIL choir: he waits, whole, while they stand there for ten seconds, 7.5 to 14 blocks away: he is meant to see 5 (in tick 4929 he takes Rowan as his target from 9.0 blocks, his follow range is 4.9 ...)`
  Likely cause, read in the code: `ValeSiteChoirSteps.sight(lord, SIGHT)` lowers FOLLOW_RANGE after the creature is made, but the game's `NearestAttackableTargetGoal` keeps the range it had when it was made (12 blocks) for picking a player. Then `LordGround` line 242 takes any target for a fight begun. `ValeSiteWestgate` line 171 lowers the sight the same way (9 blocks): not tested, worth a look. `ChoirCheck` may not see it, as its hunters are not real players. The fight itself, the reward and coming later all work. **In the whole pack it did not show:** the pack's own creature (`graveyard:acolyte`) took nobody, with one survival hunter in plain sight at 10.8 to 9.4 blocks and then 6.7 to 5.8 blocks, about 14 seconds each, in two games. That is a short look, so the pack is not proven safe. After a mend, `choir` in the same tool (part C) reruns this in four minutes.
- **Distant Horizons cannot be tested here as things stand.** The pack's test copy has no Distant Horizons, nor has this PC's own pack; the only jars on this PC are for other Minecraft versions (1.20.1 and 26.3), and this round allows no downloads. If the owner's pack on eddiespc has it, that one check has to run there.

## A. The whole pack, a new world, shader on (26c81302; the pack's test copy with Silent Gear Expansion 2.8.1 and Party Map 1.0.0)
**Places: PASSED.** 79 pictures, all looked at: Choir Steps 26 and 5 of the captain, Cistern Deep 15, Headstone Quarry 19, the last quiet place 10 (its first state), and 4 to let the land load.
- All four stand whole on their land, by day, dusk and night. No holes, nothing floating, nothing cut off. Lights, levers, water, lecterns and chests are where they should be. One look at the quarry fell into the pack's sandstorm and shows little; the other 18 are clear.
- The captain of the Choir Steps waits, sings and sets out his voices, with the pack's own creatures (Graveyard's acolytes and wraiths), 12,000 health.
- The pale puff in the middle of some pictures comes from the pack; this morning's pictures have it too.
- **Log:** 1678 errors, against 1683 this morning. From our mods only "Missing entity icon settings", harmless. No crash.

**The pack's own creatures: PASSED at the new places, two other lines to look at.** `-Dhollowcrown.wastecheck=true ... :hollowcrown:runPackShotsClient -Pviews=hollowcrown/tools/waste-check-view.txt -Pwait=9999999 -Prd=12`, in an ordinary new world with 260 mods.
- 44 of 44 kinds of monster are installed. 48 of 48 companies stood up whole, died once and stayed gone; the barrow's stayed down on a visit, as it should. The three new places have all of theirs. The Cistern's levers, water and gate are right with the pack too.
- `FAIL 47 of 48 stood free and stayed where they were put`: an older place, not one of the new. `roofless-hall` (company 12): `not free: legendary_monsters:dune_sentinel at -1613, 94, 1130, in a block, health 8479 of 8479`. It lived and fell as it should; the pack's own creature is probably larger than the room at that spot.
- `FAIL the water heals slowly: 1.0 after five seconds, from a half` (the Steam Terraces, not new): in the pack the hunter was quite healed after five seconds. Whether the water does that or another mod of the pack was not looked into.

**The captain of the Choir Steps in the pack:** he did not begin by himself in two games, see the top.

**Chests:** not settled. In the Cistern, the Choir Steps and the quarry the first chest opened with 16 to 18 stacks, the pack's and ours, as a Lootr chest. At the others my test came before Lootr had changed them and could not open them. Probably my test; it is being mended and runs again.

## C. Two connected hunters, 8469db28
Two games joined over the network, Hollow Crown and the pack's quest book with them, light game (stand-ins for the pack's creatures).

| Part | Result |
|---|---|
| The story's last steps together (`party-trial.sh stone`) | 28 passed, 0 failed |
| The same world after both games were started again (`again`) | 7 passed, 0 failed |
| The Cistern Deep and the Choir Steps from start to end, and a hunter who leaves and joins later (new part `places`) | 156 passed, **1 failed: the captain begins by himself, see the top** |
| Story pages, the fourth question, the last floor's page and a hunter who comes back later (`story,fourth,last`) | 57 passed, 0 failed |

- **Cistern Deep:** passed for both: guards, the three levers pulled in turn, the water sinking in both games, the gate, the chests, the thing to read, the milestone and its page, also for the one who joined late.
- **Choir Steps:** passed for both: guards, the fight, the milestones and pages, the spoils, leaving in the middle of the fight and coming back. Whoever comes only after the win gets no milestone and no spoils, as the code means it; they can read, open the chest and fight him themselves an hour of play later.
- **Test tool:** `tools/party-trial.sh` and `PartyTrial.java` have new parts `places` and `choir` here on this PC (`QUESTS=1 NEED=10 bash tools/party-trial.sh choir` runs only the captain's place, about four minutes). The change lies beside this report: `2026-12-27-ending-testing-pc/party-trial-places.patch` (`git apply` on 8469db28).
- **Not covered here:** Lootr's chest for each hunter (this light game has the ordinary chest; part A looks at them in the pack), the walk between the spots (hunters were teleported) and a fight at normal strength (the test dealt most of the damage).

## D. The 48 gates' own self-tests: PASSED, every gate, on 26c81302
`bash tools/gate-round.sh selftestA:e1,e2,e3,e4,e5` and so on, ten groups, up to four at once beside the whole pack.

| Group | Result |
|---|---|
| e1 e2 e3 e4 e5 | 1236 passed, 0 failed |
| e6 e7 e8 d1 d2 | 1254 passed, 0 failed, twice; the run before: 2 failed (1) |
| d3 d4 d5 d6 d7 | 1278 passed, 0 failed |
| d8 c1 c2 c3 c4 | 1302 passed, 0 failed, twice; the runs before: 2 failed (1), 1 failed (2); in one of the two good ones Vael's own test had 2 failed (3) |
| c5 c6 c7 c8 b1 | 1308 passed, 0 failed |
| b2 b3 b4 b5 b6 | 1310 passed, 0 failed |
| b7 b8 a1 a2 a3 | 1308 passed, 0 failed |
| a4 a5 a6 a7 a8 | 1308 passed, 0 failed |
| s1 s2 s3 s4 | 1285 passed, 0 failed |
| s5 s6 s7 s8 | 1286 passed, 0 failed |

**No check of a gate failed in any run. Three other tests fail now and then** (4 of 20 runs, each time passed when run again, the same commit):
1. Twin Tempest, `SelfTest.java` 3043 and 3047, 2 runs:
   `[co.so.SelfTest/]: [sololeveling selftest] FAIL: the next cut lands at once, from the other hand`
   `[co.so.SelfTest/]: [sololeveling selftest] FAIL: it does not reach behind`
2. `AshLordTest.java` 122, 1 run: `[co.so.SelfTest/]: [sololeveling selftest] FAIL: Lord Crake sees the hunter on it`
3. Vael's own test, 1 run: `FAIL: Vael: it swims round the rock (94 of 1200 ticks in it)` and `FAIL: Vael: after it, it is in the ash again`

What they may share, not proven: the test's hunter begins at another spot in every run (between -5 and 8 in x, -5 and 9 in z, height 280 or 281). A print beside check 1 showed only the test's cow and a dead zombie in five runs, but none of those five failed. All were seen with several games running at once.

## E. The whole pack: one camp, one gate, floor 2 (8469db28; Silent Gear Expansion 2.8.1, Party Map 1.0.0)
- **Camp pass-gate: PASSED.** 21 of 21 monsters rose, none in a wall or in water; the camp cannot be taken while they live; all dead after 1298 ticks, then secured and the keystone lit. The walk on to the castle arrived: 30 fps at the lowest, 82 on average (another test ran beside it). Pictures looked at. 1679 errors in the log, as many as this morning, no crash.
  The test's last line says `FAILED at step 4 ... travel refused`: my doing. I gave it one camp only, so it asked to travel from that camp to itself. **Travel between two camps was not tested in this run.**
- **Gate: PASSED** (`gate-pack.sh`, in a copy of the camp's world). The dice put a rank B gate on new land: entered as one of the 48, 18 creatures, its Lord rose, won after 3318 ticks, the chest full, the way out led home, never under 74 fps. An old gate can still be entered. The party's marks: 7 of 7. All 16 of the pack's bosses had their turn; no blocks changed. Two were not gone in their time, both as in earlier rounds: `ferrous_wroughtnaut` (never wakes, no blow counts) and `posessed_paladin` (dead, not yet gone).
- **Floor 2: PASSED.** Won after 2385 ticks, 311 blows struck. The heaviest blow taken was 270. The chest was left shut on purpose and its loot came along, as the message says.
- 1678 errors in each of the two logs, no crash. A selection of the pictures of both was looked at: nothing wrong.
