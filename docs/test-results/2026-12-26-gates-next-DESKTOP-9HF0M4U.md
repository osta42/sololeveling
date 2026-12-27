# The next 13 gates (2.79.0), on the testing PC

`NEXT-FOR-THE-TESTING-PC.md` was read. Under test: `claude/gates-next` **bc155497**. Nothing was installed and nothing was merged into `mc-1.21.1`.

| Part | Result |
|---|---|
| N0a, data kept for each fight | **done**, 5958f689: the ten maps named in the list are `StageMap`s now. Maps keyed by a player stayed |
| N0b, the trap of s3 | **done**, f2d3ef97: every delayed step and every tick of the 13 was read. Two mended: c8 shut the saloon door 116 ticks after the Lord came, even when he had fallen by then; e8's doubles could begin a blow after the Groom had fallen. By reading only: neither was seen to happen |
| N0c, boss bars | **merged**, 38c56599, compiles; check for `nameScale` added to `ClientSelfTest` (bc155497). A fallen Lord's bar is empty in the pictures (e4, c4, b7, s7: "0%") |
| N1, self-tests | **passed**: 1,036 + 1,114 + 1,092 passed, 0 failed, out of memory 0 three times |
| N2, client self-test | **passed**: 426 passed, 0 failed |
| N3, all 13 played (`-purge`) and seen (`-views`) | **passed**: 13 of 13 WON, chest with things in it, way out "home" |
| N4, hunt, hold, red | **passed**: 13 of 13 WON, the c4 hold only after a fault was mended, see below |
| N5, the whole pack, for all 23 | **passed** twice: d440e950, and **82ab9bd9** after the one fault found was mended |

## N3
Three or four games ran beside each other, so the frame rates only say that nothing collapses.

| Gate | Won after (ticks) | Lord, seconds | Heaviest blow taken | Lowest fps |
|---|---|---|---|---|
| e3 | 1,818 | 36 | 12 | 115 |
| e4 | 2,398 | 34 | 26 | 117 |
| e7 | 2,047 | 28 | 12 | 117 |
| e8 | 1,807 | 28 | 12 | 117 |
| c4 | 2,178 | 35 | 12 | 113 |
| c6 | 2,097 | 27 | 11 | 117 |
| c8 | 2,608 | 35 | 12 | 115 |
| b6 | 2,647 | 31 | 25 | 116 |
| b7 | 2,978 | 42 | 47 | 116 |
| a6 | 4,278 | 41 | 12 | 117 |
| s4 | 4,557 | 42 | 29 | 113 |
| s7 | 4,377 | 48 | 13 | 117 |
| s8 | 7,207 | 43 | 20 | 117 |

Pictures: looked at as one sheet for each gate beside its concept (all of arrangement 0, a third of arrangement 1, the fight, a quarter of the ending), so small things can have been missed. Every place looks like its concept; nothing floating or cut off was seen.
- Cameras, not places: `c4-high`, `c6-high` and `s4-above` stand on the ground in the game and show only grass or paving.
- Nearly black: `s4-purge-2160` and `s8-purge-240` (the test hunter's head is inside a block) and `s4-purge-4080` (inside the Lord). `s8-purge-1920`: the hunter is below the islands. The test puts its hunter beside its target by itself, which probably explains it; whether a player can get into those spots was not tried.
- "No blow counts, left for now" twice, for a moment: `ge7_crosshatch` (e7, t531) and `gb7_croupier` at 0 13 -36 (b7, t2484). Both gates were won after it.

## N4 of the 13
On 989e4051 (bc155497 with the last ten gates merged; the code of the 13 is the same). WON, full chest, home: hunt e3, e4, c6, b7, s8; hold b6, s4; red e7, e8, c8, a6, s7. Lowest fps 113.

**c4 hold: NOT WON**, three times (the wagon gone in wave 4). A fault of the gate: its waves appeared 6 to 12 blocks from the bell wagon, which stood at 50 of 100 after 20 seconds. Mended together with the three below.

"No blow counts" again on `gb7_croupier` at 0 13 -36 (hunt) and on a `ge7_crosshatch` (red), as in N3; for ten seconds, and both were won. Not looked into further.

# The last ten gates (c3 b4 a8 d3 b5 a5 d8 b8 d2 d4), same branch

`NEXT-FOR-THE-TESTING-PC.md` of 20:45 and the new part of 21:05 were read; the map part is being built on `claude/party-map`. The holds were won on **d440e950** (c3 and b4 on 172d31c1), with the self-tests of a8, b4, c3 and c4 at 1,026 passed, 0 failed each. One earlier self-test (c4, d83eca39) had 2 of 1,026 failed, both in Twin Tempest ("the next cut lands at once", "it does not reach behind"); five others with the same code of that skill passed, so probably a creature strayed into reach.

| Part | Result |
|---|---|
| N0a | all ten use `StageMap` already |
| N0b | read for the ten: one mended, d2 (5e3558eb), the falling water could still push hunters after the win |
| N1 | **passed**: 1,110 + 1,096 passed, 0 failed; client 426 passed, 0 failed |
| N3, `-purge` and `-views` | **passed**: ten of ten WON, chest full, home (eight against the stand-in elite; the pack's Lords come in N5) |
| Hunt, hold, red | see the table |

| Gate | Purge, ticks | Lord, s | Hunt | Hold | Red | Lowest fps |
|---|---|---|---|---|---|---|
| c3 | 2,217 | 33 | WON | **lost**, mended | WON | 117 |
| b4 | 2,788 | 32 | WON | **lost**, mended | WON | 110 |
| a8 | 4,197 | 48 | WON | **lost**, mended | WON | 113 |
| d3 | 2,058 | 32 | WON | - | WON | 117 |
| b5 | 2,658 | 32 | WON | WON | WON | 117 |
| a5 | 3,598 | 38 | WON | WON | WON | 116 |
| d8 | 1,919 | 30 | WON | - | WON | 115 |
| b8 | 2,588 | 32 | WON | WON | WON | 113 |
| d2 | 2,538 | 33 | WON | - | WON | 115 |
| d4 | 2,468 | 45 | WON | - | WON | 117 |

**Four holds could not be won: c3, b4, a8 and c4.** The test hunter needs 13 blows for one creature, and three or more creatures stood at the anchor meanwhile. Mended on `claude/gates-next`, and each fought again until it was won:

| Gate | What was wrong | What was done | Left of the anchor when the Lord came, of 100 |
|---|---|---|---|
| c3 | the laddermen went on for the Standard while the Lord was there | nobody goes for it once he has come (c8bcce77) | 50, 70 |
| b4 | the knights rose too near the candle | they come from the far end of the hall, three Ramblers fewer, nobody goes for the candle once the Lord is there (f4c2f5f5); the anchor wears half as fast | 53, 53 |
| c4 | the waves appeared 6 to 12 blocks from the wagon | 14 to 21 blocks, three Heelers fewer in all; the anchor wears half as fast | 43 (15 and 50 before the last Heeler was taken out) |
| a8 | the household takes half damage in the light, so there is no time for all of them | 20 creatures in place of 26; the anchor wears half as fast | 55, 38 |

"Wears half as fast": a creature at the anchor takes 1 of 100 every ten ticks there in place of 2 (`GateStage.wear`), only in b4, c4 and a8. **For the owner to judge:** whether these holds now feel too easy for a party; they were measured with one hunter alone. Holds of the 25 older gates were not fought in this round.
- The gate test writes down what is left of the anchor every ten seconds of a hold now (0bd43625).

Pictures, looked at as sheets beside the concepts: each place looks like its concept. Two cameras stand in rock (`a5-cave`, `a5-1-east`). In `d4-0-beam` the beam is flat grey: glowing faces turned away from the light are drawn at 40 percent by the shared drawing code, in every floor and gate. Not a fault of d4, left as it is.

# N5: the whole pack, for all 23
`tools/gate-pack.sh`, alone on the PC, 21:45 to 22:05, on **d440e950**, with a copy of New World (3); the owner's world is unchanged. The script can fight chosen gates now (`ONLY=c3-purge,...`).

- The old gate opens. A new one the world placed by itself (rank A, one of the 48) was found, entered and WON, chest full, home; lowest 78 fps.
- **The eight pack Lords, each in their own gate: 8 of 8 WON**, chest full, home. The pack's Lord came every time, never the stand-in.

| Gate | Lord | Health | Seconds from rising to falling | Lowest fps |
|---|---|---|---|---|
| c3 | Possessed Paladin | 3,104 | 20 | 114 |
| b4 | Overgrown Colossus | 1,931 | 9 | 92 |
| a8 | Ancient Remnant | 7,999 | 9 | 68 |
| d3 | Warped Fungussus | 416 | 7 | 109 |
| b5 | Moon Priest | 3,180 | 6 | 111 |
| a5 | Earthloong | 4,444 | 7 | 108 |
| d8 | Cloud Golem | 1,456 | 26 | 112 |
| b8 | Basalt Wyvern | 2,499 | 6 | 107 |

The test hunter takes 8 percent of a Lord's health with each blow, so these seconds say that nothing sticks, not how long a real fight lasts.

**Do bosses of other mods leave blocks alone and drop nothing?** 16 of 16 had their turn.
- Drops: none of theirs. The 3 sticks, 11 wheat and 33 seeds counted with the Tide Specter lie there in every run: about 14 dry stalks of the place s6 itself fall off. s6 is installed already, so it was left alone.
- Blocks: 15 of 16 changed none. **The Cloud Golem broke three slabs:** bosses of Legendary Monsters break what stands round them when they are struck, which is the hunter's turn, not theirs. In the run of this afternoon its lightning had also lit two fires. Mended in 82ab9bd9: they are refused, and lightning sent by a guest counts as the guest.
- The Ferrous Wroughtnaut takes no blow from the front and stood still; it is no Lord of a gate.

## Second run, on 82ab9bd9: passed
22:12 to 22:30. The owner's world is unchanged. **16 of 16 bosses had their turn and none changed a block.** The new gate WON again; d8, c3, b4 and d3 (the Lords from Legendary Monsters) WON again, chest full, home; lowest 82 fps. The Possessed Paladin's body was still there when the watch ended: it was dead, its dying takes about 14 seconds, and it did the same before the change.

Self-tests on 82ab9bd9, all 23 gates: 1,110 + 1,096 + 1,036 + 1,114 + 1,092 passed, 0 failed, out of memory 0. The client self-test last passed on 989e4051 (426, 0 failed); on 82ab9bd9 it has not run yet.

# 3b: Party Map and the newest gates together in the whole pack
`NEXT-FOR-THE-TESTING-PC.md` of 22:33 was read, with the new word on usage. Started 22:30: gates from **82ab9bd9** (2.79.0), Party Map 1.0.0 from **6d86d138** (sha256 744848e35139), a copy of New World (3).
- The pack starts, the world opens, "party members are shown on: minimap yes, world map yes", both of Xaero's mods registered it.
- One gate (rank A, placed by the world) entered and **WON**.
- **No new errors:** compared with both runs of N5, the only different lines are random ids in messages of other mods.
- Only one player was in it, so no friend was drawn in the whole pack itself; that was seen in the two-client trial. The rest of the run (the 16 bosses) was still going when this was written.
- Tested with 2.79.0, not with the 2.78.0 the owner plays with; that pair passed in the two-client trial, without the rest of the pack.

The run ended with **PASSED**: 16 of 16 bosses, no block changed, no new errors to the end, lowest 74 fps, the owner's world unchanged.

# 4: the holds of the 25 older gates, light game, one hunter
On 82ab9bd9. **Only 17 of the 25 can be a hold** (ranks E and D never roll one). **5 won, 12 lost.** This is so in the installed 2.79.0 as well: until it is mended, a hunter alone will probably lose most holds.

| Won | Left of 100 when the Lord came |
|---|---|
| c1 | 80 |
| b2 | 42 |
| c5 | 42 |
| s1 | 40 |
| a1 | **30** |

| Lost | After (ticks) |
|---|---|
| s6 | 457 |
| b3 | 507 |
| c7 | 807 |
| s2 | 1,007 |
| a2 | 1,087 |
| c2, s5 | 1,137 |
| a3 | 1,367 |
| b1 | 1,607 |
| a7 | 2,097 |
| a4 | 2,267 (won once in the whole pack) |
| s3 | 2,297 |

So many are not faults of single gates: every creature near the anchor took 2 of 100 every ten ticks, also while it fought the hunter. **Being mended for all gates at once** (e69634fa, not yet tested): for one or two hunters a creature takes 1, an elite 2, and all together never more than 2 for each hunter; from three hunters on a creature counts as before. The special case for b4, c4 and a8 is gone again.

The client self-test on 82ab9bd9: 426 passed, 0 failed.

## The holds, mended (not in the installed 2.79.0)
On `claude/gates-next` up to **8c16f8c8**, for every gate:
- for one or two hunters a creature at the anchor takes 1 of 100 every ten ticks (2 before) and an elite 2 (3 before);
- all together never take more than 2 for each hunter of the party;
- for one or two hunters the anchor gets 12 back for each wave beaten;
- once the Lord is there, no other creature goes for the anchor.

From three hunters on only the upper limit and the last point are new. Smaller waves: c4, b4, a8 (see above), b3, s6, s2. The numbers are my choice, for the owner to change; no fight with a party was tested.

**32 gates have a hold; 31 are won by one hunter now.** Left of the anchor when the Lord came:

| Left | Gates |
|---|---|
| 60 and more | c1 100, c3 100, c8 100, a5 100, b6 98, b5 98, c5 85, b8 85, b2 87, s1 99, s3 88, a4 77, b4 77, s7 77, a8 73, b1 72, b7 62 |
| 30 to 59 | s5 100 (31 at the end: its Lord fights at the anchor), c2 58, c4 52, c6 52, a1 50, c7 50, a3 44, a7 33, a6 30 |
| **under 30** | s6 26, a2 25, b3 15 and 25, s4 17, s2 18 (won once, lost once) |
| **lost** | s8, after 1,477 ticks |

s2 and s8 got smaller waves after that and are being fought again. Self-tests with it (8c16f8c8 and 9867e75e): all passed, 0 failed.

**On fb010e3f all 32 holds are won by one hunter.** s2 three times of three (31, 41 and 36 left), s8 twice of two (57 and 25 left), s6 once more (15 left). Self-test of s2 and s8: 1,048 passed, 0 failed. Close ones, under 30 at least once: s6 15, b3 15, s4 17, a2 25, s8 25.

Still running (00:10): four holds in the whole pack (c3 b3 a8 s8), then hunt and red of the 25 older gates, then the client self-test on fb010e3f. **The mended holds are not in the installed 2.79.0;** installing them needs the owner's yes.

# 4a: both passed on fb010e3f (2.79.1 without its number)
`NEXT-FOR-THE-TESTING-PC.md` of 00:21 was read.
- **Four holds in the whole pack: PASSED.** c3, b3, a8 and s8 WON, chest full, home; 16 of 16 bosses had their turn and changed no block; a new gate WON; lowest 76 fps.
- **Client self-test: 426 passed, 0 failed.**

**To know before it is installed: in the whole pack these holds were easy.** The anchor never fell below 97 of 100, in the light game the same gates came down to 15 to 73. The test hunter of the pack carries the pack's gear and kills far faster (60 to 100 blows for a whole gate, 275 to 450 in the light game). So the rule was made on the light game's weak hunter, and "a hunter alone will probably lose most holds" (above) may well be wrong for the pack. How the old rule of 2.79.0 does there was not measured, except a4, which was won. I measure it next: the same four gates and s6 on 2.79.0 in the whole pack. **If they are won there too, the old rule, or something between the two, may be the better one.** The owner's yes was given before this was known.

# 01:20: 2.79.2 (fuller chests) is pushed but NOT tested; please do not install it yet
The title of fddc9618 says "checked with 1,000 chests a rank". That is wrong: the check is written, it had never run. It compiles, no more. Self-test and pictures of the chests of E, B and S are running now (bdade3c3); the result comes here.

**Hunt and red of the 25 older gates (fb010e3f):** so far all won but three hunts, a4, a7 and s3.
- a4 and a7: **the test is at fault, not the gates.** Between two visits the Lord is 24 or 26 blocks up, not to be hurt, and comes back only beside a hunter who stands on ground. The test hunter jumped up after him and hung there. It now waits on the ground (bdade3c3); both are being fought again.
- s3: the Lord stands in the wall and no blow counts for the rest of the time. Being looked into.

# 01:40: 2.79.2, the fuller chests: passed in the light game
- **Self-test 1,085 passed, 0 failed** (bdade3c3), with 1,000 chests for each rank, red and not. It found no missing item, no empty chest, and no limit broken.
- **Open chests looked at:** e1 8 stacks, b1 14, s1 18 (with a scroll). Everything has its picture, nothing is crowded.
- Client self-test once more on fb010e3f: 426 passed, 0 failed.
- **Not done yet:** the chests in the whole pack, with the other mods' items. That comes with the pack run below; wait for it before installing.

# Hunt and red of the 25 older gates: all red gates won, all hunts won but a7
- **s3 Hunt had a real fault, in the installed version too.** In the first part of the hunt the Lord came out only for hunters on one of the four terraces. Whoever waited on the last stair, before the shut Weir, where the lamp leads them, would have waited for ever; walking back up helped. He now comes out on the last terrace after ten seconds (f050f38d). WON after it, purge too; self-test of s3, a4, a7 1,084 passed, 0 failed.
- **a4 Hunt: WON** with the mended test (the test hunter had hung in the air, see above).
- **a7 Hunt: not won yet.** With the mended test the Lord came back once, then not again: he looked for room exactly 7 blocks from the hunter and found none. He and the Lord of a4 now look nearer and farther after ten seconds (d6c4399b). In play it only happens to a hunter who stands still in a narrow place. Being fought again.
All of this is in 2.79.2, none of it in the installed 2.79.1.

**Why the holds were easy in the pack:** the test sets its hunter to level 160 for every gate, whatever its rank. `<id>-plain` is new: a hold with a hunter of just the gate's rank and level, a sword and armour crafted the pack's way from a common material of that rank (graded two below it), real swings, time to run between creatures, no skills, no job. It is being measured with both rules.

# 01:40: hunt and red of the 25 older gates: finished, all won
**a7 Hunt WON** (4,618 ticks) and a4 Hunt won again, both on d6c4399b; s3 Hunt won on f050f38d. With the runs on fb010e3f every hunt and every red gate of the 25 is won by the test hunter.

First two holds with the ordinary hunter, light game, new rule (vanilla gear, as Silent Gear is only in the pack): c3 WON, anchor down to 42 at the lowest reading; s8 WON, down to 21. So with ordinary gear a hold is a real fight, not the walk it was for the level 160 hunter. The whole pack with six holds (c3 c7 b3 a2 s8 s6), new rule and then the rule of 2.79.0, is running.

# 27 December: a hold in the whole pack with an ordinary hunter, both rules
The note up to 543d8fe8 was read: 4c is being worked on (branch `claude/scroll-buff`), the party pings are written, points 6 and 7 and the new usage limit (stop at 92, begin nothing after 88) too. **V1 of the valley has been started here** on `claude/valley-journey-build`.

Six gates, one hunter alone, whole pack copy. "Left" is the lowest reading of the anchor of 100 (read every 10 seconds).

| Gate | Rule of 2.79.0 | Rule of 2.79.1, installed (run on 2.79.2) |
|---|---|---|
| c3 | **lost** | won, 60 left |
| c7 | **lost** | won, 33 |
| b3 | **lost** | won, 48 |
| a2 | won, 92 | won, 91 |
| s6 | won, 14 | won, 92 |
| s8 | won, 20 | won, 89 |

The hunter: just the gate's level, no job, no skills, half the points in Strength, a quarter each in Vitality and Intelligence, real swing speed, time to run between creatures. Sword and armour of one metal, crafted the pack's way, graded two below the metal's rank:

| Rank | Level | Gear | Damage of a swing |
|---|---|---|---|
| C | 25 | Azure Silver | 22.5 |
| B | 40 | Crimson Steel | 33 |
| A | 60 | Tyrian Steel | 57 |
| S | 80 | Skyforged Alloy | 85 to 122 |

(The hunter of the first pack run was level 160 with a Crystalline Life-Staff and no armour; that is why every hold was easy there.)

**What it says:** the rule of 2.79.1 is right for ranks C and B, where a hunter of the rank lost every hold before. At A and S it is rather kind: s6 and s8 went from 14 and 20 to about 90.

**Proposal for the owner, nothing is changed:**
1. Leave it as it is (my advice: a hold should be winnable alone, and only six of 32 were measured this way).
2. If A and S should press harder: no mending of 12 between waves for those two ranks. By sum, not measured, s6 and s8 would then end near 70.

**Both runs ended with "FAIL" in the script, and why:** all six gates were won with a full chest, but the hunter was not taken home. The test is at fault: making the hunter ordinary wiped all his notes, also the one of where he came from. Mended on `claude/gates-next` (34ba5150); being checked in the light game. In every earlier run hunters went home.

Also seen: a new gate WON, 16 of 16 bosses had their turn and changed no block, own world unchanged, in both runs. Lowest 69 frames a second, but for a2, which fell once to 32 or 33 in each run (all its other readings 114 to 119).

**2.79.2 in the whole pack:** a rank A chest held 16 stacks with the pack's own items in them (metals, gems, runes), looked at, fine.

**03:15, the way home:** with the mended test the ordinary hunter goes home in both gates tried (c3 and s8, light game, 34ba5150). It was only the test. **2.79.2 may be installed, on the owner's yes.** The two holds were won again, 42 and 33 left at the lowest.
