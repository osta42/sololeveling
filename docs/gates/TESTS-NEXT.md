# Tests of the next 23 gates, on the testing PC

**New, 2026-12-26 20:10 (owner: "merge the ten gates"): the last ten are merged here too,** all 48 compile together: **c3 b4 a8 d3 b5 a5 d8 b8 d2 d4**. They get the same tests as the 13 below. What only a game can show of each is in your own list, `docs/test-results/2026-12-26-gates-built-DESKTOP-9HF0M4U.md`. If parts have run on an earlier commit, the parts that touch none of the ten stand; add these:
- **N0a and N0b also for the ten.**
- **N1:** two more parts, `selftestA:c3,b4,a8,d3,b5 selftestB:a5,d8,b8,d2,d4`.
- **N3:** `<id>-purge` and `<id>-views` for the ten. The light game lacks the pack's bosses, so eight of them are won there against the stand-in elite; **N5** must fight each of the eight in its own gate in the whole pack: c3 b4 a8 d3 b5 a5 d8 b8.
- **After everything has passed:** build the party ping and the friend markers, `docs/PARTY-PING.md` (owner: "Yes add both").

Branch **`claude/gates-next`**, Solo Leveling 2.79.0: the installed 2.78.0, `GateGuests` (a boss of another mod breaks nothing and drops nothing in a gate) and 13 gates nobody has played: **e3 e4 e7 e8 c4 c6 c8 b6 b7 a6 s4 s7 s8**. Merged and compiled on eddiespc on 2026-12-26 on the owner's word ("Merge them and wait in the other pc"); no test of any kind has run on it. The machine rules are those of `TESTS-OTHER-PC.md` ("Use the whole machine"): four light games at once, each in a folder of its own; the whole pack and frame rates alone; nobody touches the test window.

**Order:** these come before the last ten gates. A gate already begun may be brought to its next push first. Mend what you find on `claude/gates-next`, one commit for each fault, compile, push, and run again what the mending touches.

## Before the first game
- [ ] **N0a. Data kept for each gate** goes in a `StageMap`, never in a `WeakHashMap` keyed by the stage: `GateA6` (RUNS), `GateA6Hedges`, `GateA6Thread`, `GateB6` (mornings), `GateB7Table`, `GateC4Fight`, `GateC8` (JOURNEYS), `GateE3Fight`, `GateE7` (INKS), `GateS4` (RUNS). Maps keyed by a prop, a creature or a player may stay.
- [ ] **N0b. The trap of s3:** a delayed step or timer that moves a hunter, floods, shuts or hurts must do nothing once `stage.won`. Search the 13 for it.
- [ ] **N0c.** Merge `claude/gates-bossbars` once it is compiled (see `LAST-TEN.md`).

## The tests
- [ ] **N1. Self-test, three parts** (lanes): `selftest7:e3,e4,e7,e8 selftest8:c4,c6,c8,b6,b7 selftest9:a6,s4,s7,s8` with `tools/gate-round.sh`. Wanted: 0 failed, out of memory 0. New in it: "a guest's turn changes no block, another's does".
- [ ] **N2. Client self-test.** Wanted: 0 failed (425 on 2.78.0).
- [ ] **N3. Every gate played and seen:** `<id>-purge` and `<id>-views` for all 13, three or four gates to a game, in lanes. Wanted: WON, a full chest, "home". Look at every picture beside the gate's concept (`docs/shots/gates/worlds/`) and its document (`docs/gates/<id>-*.md`): can one read the ground and the blows, does the place look like its concept, is anything black, floating or cut off?
- [ ] **N4. Hunt, hold and red**, once each, spread over the 13 (e3 hunt, c4 hold, s7 red and so on; write down which).
- [ ] **N5. The whole pack:** `tools/gate-pack.sh`, alone. Also: do bosses of other mods now leave blocks alone and drop nothing (`GateGuests`)?

Results as before, on the branch `test-results`, one page `<date>-gates-next-<computer name>.md`, pushed after each part. End with the commit that passed. **It is not installed without a new yes from the owner.**
