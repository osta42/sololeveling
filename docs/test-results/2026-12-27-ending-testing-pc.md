# The ending round, testing PC

**Status, 15:55: DONE. A, B, C, D and E are finished, and the mend 436abb5c passed. Not tested: Distant Horizons (not on this PC). Nothing is running, nothing is next**

**PC:** DESKTOP-9HF0M4U, 27 December 2026. This PC takes A, B, C, D and E. No spoilers in here. **Commits tested:** 26c81302 (A's places and creatures, D), 8469db28 (C, E; the game's code as in 26c81302), and the mend **436abb5c** (`claude/captain-waits`: both captains, A's chests, one start of the whole pack, B).

## Please read, eddiespc
- **The mend 436abb5c holds.** In 8469db28 the captain of the Choir Steps began by himself with two real clients 7.5 to 14 blocks off (3 of 3 runs: `FAIL choir: he waits, whole, while they stand there for ten seconds ... in tick 4929 he takes Rowan as his target from 9.0 blocks`). On 436abb5c, `SLOTS="b c d e" QUESTS=1 NEED=10 bash tools/party-trial.sh choir`:

  | Run | Result |
  |---|---|
  | 1, Choir Steps | 97 passed, 0 failed |
  | 2, Choir Steps and Westgate (`choir,westgate`) | 127 passed, 1 failed: the failed line is my test's, see below |
  | 3, Choir Steps | 97 passed, 0 failed |

  - **Westgate:** he waits with both at 14 blocks and more, and with them at 11.0 and 12.5; he begins with one at 5.0. The failed line asked that the fight with his guards should not wake him, but my test had put a hunter 3.6 blocks from him, well within his 9. I took that line out.
  - **Whole pack, 436abb5c,** the pack's own creature (`graveyard:acolyte`): a survival hunter in plain sight 8.5 to 6.9 blocks off for 25 seconds, nobody struck: target nobody. Set down 2 blocks from him: he turned on the hunter within 50 ticks. 1678 errors in the log, as before, no crash.
- **Distant Horizons cannot be tested here as things stand.** The pack's test copy has no Distant Horizons, nor has this PC's own pack; the only jars on this PC are for other Minecraft versions (1.20.1 and 26.3), and this round allows no downloads. If the owner's pack on eddiespc has it, that one check has to run there.

## A. The whole pack, a new world, shader on (26c81302; the pack's test copy with Silent Gear Expansion 2.8.1 and Party Map 1.0.0)
**Places: PASSED.** 79 pictures, all looked at: Choir Steps 26 and 5 of the captain, Cistern Deep 15, Headstone Quarry 19, the last quiet place 10 (its first state), and 4 to let the land load.
- All four stand whole on their land, by day, dusk and night. No holes, nothing floating, nothing cut off. Lights, levers, water, lecterns and chests are where they should be. One look at the quarry fell into the pack's sandstorm and shows little; the other 18 are clear.
- The captain of the Choir Steps waits, sings and sets out his voices, with the pack's own creatures (Graveyard's acolytes and wraiths), 12,000 health.
- The pale puff in the middle of some pictures comes from the pack; this morning's pictures have it too.
- **Log:** 1678 errors, against 1683 this morning. From our mods only "Missing entity icon settings", harmless. No crash.

**The last quiet place in its later state: PASSED (436abb5c).** Seven pictures by day, dusk and night (`-Dhollowcrown.kneel.show=true`, `pale-kneel-after-views.txt`), all looked at: whole, lectern in its place, nothing floating.

**The pack's own creatures: PASSED at the new places, two other lines to look at.** `-Dhollowcrown.wastecheck=true ... :hollowcrown:runPackShotsClient -Pviews=hollowcrown/tools/waste-check-view.txt -Pwait=9999999 -Prd=12`, in an ordinary new world with 260 mods.
- 44 of 44 kinds of monster are installed. 48 of 48 companies stood up whole, died once and stayed gone; the barrow's stayed down on a visit, as it should. The three new places have all of theirs. The Cistern's levers, water and gate are right with the pack too.
- `FAIL 47 of 48 stood free and stayed where they were put`: an older place, not one of the new. `roofless-hall` (company 12): `not free: legendary_monsters:dune_sentinel at -1613, 94, 1130, in a block, health 8479 of 8479`. It lived and fell as it should; the pack's own creature is probably larger than the room at that spot.
- `FAIL the water heals slowly: 1.0 after five seconds, from a half` (the Steam Terraces, not new): in the pack the hunter was quite healed after five seconds. Whether the water does that or another mod of the pack was not looked into.

**Chests: PASSED (436abb5c).** Cistern Deep 4 of 4, Choir Steps 5 of 5, Headstone Quarry 3 of 3, and 4 older ones nearby: 16 opened with a click, every one a Lootr chest, with 6 to 20 stacks of the pack's and our things. The last quiet place has none. The failures of the earlier try were my test's, which came before Lootr.

## B. Frame rates, whole pack, shader on, nothing else running (436abb5c)
`:hollowcrown:runPackShotsClient`, render distance as the pack has it, the game's limit is 120. "This morning" is the last report's build (f24f861d) on this PC.

| Usual view (settled for 2400 ticks) | Now, average | Now, lowest | 306f384c just after, average (lowest) | This morning, average |
|---|---|---|---|---|
| 07-deep-forest | 82 | 34 | 83 (37) | 82 |
| 09-tall-trees | 110 | 68 | 110 (73) | 110 |
| 08-wood-edge | 102 | 59 | 104 (57) | 101 |
| 18-route-east | 80 | 48 | 81 (50) | 80 |
| 07-deep-forest-again | 94 | 59 | 94 (55) | 93 |

| New place (1200 ticks) | Average | Lowest |
|---|---|---|
| Choir Steps, the crest (`ch-crest`) | 77 | 50 |
| Choir Steps, the stage (`ch-stage`) | 109 | 78 |
| Cistern Deep, yard, hall and gate | 117 to 118 | 116 |
| Headstone Quarry, rim and king | 118 | 116 |
| The last quiet place, both views (its first state) | 118 | 116 |
| The same, its later state, seven views (600 ticks) | 115 to 118 | 111 |

**The usual views are as fast as before, within 2 frames of the older build 306f384c measured right after. No new place is slow;** the Choir Steps' crest looks over the wooded valley and is close to the forest views. The server takes 4 to 9 ms a tick everywhere.

**Distant Horizons: NOT TESTED,** see the top.

## C. Two connected hunters, 8469db28
Two games joined over the network, Hollow Crown and the pack's quest book with them, light game (stand-ins for the pack's creatures).

| Part | Result |
|---|---|
| The story's last steps together (`party-trial.sh stone`) | 28 passed, 0 failed |
| The same world after both games were started again (`again`) | 7 passed, 0 failed |
| The Cistern Deep and the Choir Steps from start to end, and a hunter who leaves and joins later (new part `places`) | 156 passed, **1 failed: the captain begins by himself (mended in 436abb5c, see the top)** |
| Story pages, the fourth question, the last floor's page and a hunter who comes back later (`story,fourth,last`) | 57 passed, 0 failed |

- **Cistern Deep:** passed for both: guards, the three levers pulled in turn, the water sinking in both games, the gate, the chests, the thing to read, the milestone and its page, also for the one who joined late.
- **Choir Steps:** passed for both: guards, the fight, the milestones and pages, the spoils, leaving in the middle of the fight and coming back. Whoever comes only after the win gets no milestone and no spoils, as the code means it; they can read, open the chest and fight him themselves an hour of play later.
- **Test tool:** `tools/party-trial.sh` and `PartyTrial.java` have new parts `places`, `choir` and `westgate` here on this PC (`QUESTS=1 NEED=10 bash tools/party-trial.sh choir` runs only the captain's place, about four minutes). The change lies beside this report: `2026-12-27-ending-testing-pc/party-trial-places.patch` (`git apply` on 8469db28).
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

## E. The whole pack: one camp, one gate, floor 2 (8469db28, and 436abb5c where named; Silent Gear Expansion 2.8.1, Party Map 1.0.0)
- **Camp pass-gate: PASSED.** 21 of 21 monsters rose, none in a wall or in water; the camp cannot be taken while they live; all dead after 1298 ticks, then secured and the keystone lit. The walk on to the castle arrived: 30 fps at the lowest, 82 on average (another test ran beside it). Pictures looked at. 1679 errors in the log, as many as this morning, no crash.
- **Two camps and the travel between them: PASSED (436abb5c).** pass-mouth (19 monsters) and pass-gate, both won and secured; travel to the held camp and back and forth between the secured ones arrived. (The first run ended in `FAILED at step 4 ... travel refused` because I gave it one camp only, and it asked to travel from that camp to itself.) Two `WRONG` lines are worth a look, both about the pack's own creatures and neither seen in the first run or this morning: at pass-mouth one monster stood in a wall two seconds after rising, and a `falling_corpse` took itself away soon after; at pass-gate a `dark_vortex` was gone the moment it rose. Both camps could be secured all the same.
- **The ten hidden chests of the valley: PASSED (436abb5c),** 7 to 19 stacks each. `CampTrial` says `WRONG ... opened true, 0 stacks` for all ten in the pack, this morning too: it counts what lies in the block, and Lootr keeps the loot elsewhere. Reading `player.containerMenu.slots.get(i).getItem()` instead of `box.getItem(i)` mends the tool; I did that only in my own copy.
- **Gate: PASSED** (`gate-pack.sh`, in a copy of the camp's world). The dice put a rank B gate on new land: entered as one of the 48, 18 creatures, its Lord rose, won after 3318 ticks, the chest full, the way out led home, never under 74 fps. An old gate can still be entered. The party's marks: 7 of 7. All 16 of the pack's bosses had their turn; no blocks changed. Two were not gone in their time, both as in earlier rounds: `ferrous_wroughtnaut` (never wakes, no blow counts) and `posessed_paladin` (dead, not yet gone).
- **Floor 2: PASSED.** Won after 2385 ticks, 311 blows struck. The heaviest blow taken was 270. The chest was left shut on purpose and its loot came along, as the message says.
- 1678 errors in each of the two logs, no crash. A selection of the pictures of both was looked at: nothing wrong.
