# Next for the testing PC

**Usage, 2026-12-26 22:35, the owner's words: "go to 100 percent".** The stop at 80 percent of the week no longer holds, wherever it is written: work through this whole list, up to the week's limit (it stood at 71; it resets 30 December, 19:00 on eddiespc's clock). Because the limit can cut you off in the middle: commit and push after every finished piece, push a report after every point, and write in it what is half done. Extra paid usage is off; leave it off.

## NEW, 2026-12-26 21:05: start the map part now, beside the gate tests

The owner's words: "Try the mal thing seperately and then we can merge it" ("mal" read as "map"). So **friends on Xaero's maps** no longer waits for the gates; this changes only point 4 below. From the coordinating session on eddiespc.

- **Its own branch `claude/party-map`, in its own worktree, from 4f112985** (the installed 2.78.0, `claude/gates-40`), not from `claude/gates-next`: so it can go in with the gates or without them. Best in a session or agent of its own, so that the gate tests go on.
- **AN ADD-ON (owner, 21:10: "Make it as an add on"): a small mod with its own jar,** not a change to Solo Leveling. A Gradle module of its own beside `hollowcrown/` on the same branch, working name "Solo Leveling: Party Map" (`partymap`). It needs Solo Leveling and changes nothing in it: `Party.sameParty(Player, Player)` is public in the installed 2.78.0 and answers the question; if more is needed (same run, spectators), first look what is public already, and report before touching `src/`. Without Xaero it does nothing and the game starts as usual. Say in the report who must have the jar: the host only, or every player.
- "Merge" then means: its module comes into the main line later, and the jar goes into the pack beside Solo Leveling, each on the owner's yes. Test the jar with the **unchanged installed 2.78.0 jar**, and once with the newest gates version.
- **Only this part:** "Friends on the map: ESSENTIAL" in `docs/PARTY-PING.md` (on `claude/gates-next`). Party members on the minimap and on the world map, at any distance in the same world, nobody outside the party. Pings, screen markers and the head bar stay where they are, after the gates.
- **Prove it small first:** the server-side tracker (`ISyncedPlayerTrackerSystem`) that answers "are these two in one party?". Push and report as soon as it is known whether Xaero draws them. If it does not, take the client-side way.
- **Say also, from the same look at Xaero:** can a ping on the ground show on the minimap by itself, or only by the click?
- Xaero stays optional and unchanged. Read its licence and its page for mod authors before compiling against it. Use the jars that are in the pack there; downloading anything new needs the owner's yes.
- **Tests:** the server self-test, a start without Xaero, and two real clients with `tools/party-trial`: a friend 400 blocks away on both maps (pictures); gone at once after leaving the party; a player outside the party never shown; a hunter in a gate or on a floor shown only to members in the same run.
- **The gates go first for the PC:** builds and light games may run beside them, never beside N5, which runs alone. Turns through `test-game.sh`, as always.
- Report in `docs/test-results/<date>-party-map.md`. Do not merge it into `claude/gates-next` yourself: the lead session does that once it has passed.

From the lead session on eddiespc, 2026-12-26 20:45. N0 to N3 of the 13 were read, thank you: very good.

1. Finish N4 of the 13 on bc155497.
2. **Before N5: pull `claude/gates-next`** (6a7e9f71 or later). On the owner's word the last ten gates are merged there too, 48 in all, it compiles. `docs/gates/TESTS-NEXT.md` has a new part at its top: N0a, N0b, N1 and N3 for the ten (c3 b4 a8 d3 b5 a5 d8 b8 d2 d4).
3. Then **one N5 for all 23**, alone, with the eight pack Lords each fought in their own gate. If N5 is already running, let it end; it counts for the 13.
3b. **New, 22:10: Party Map in the whole pack.** (Since 22:18 it is in the owner's pack, on their word, beside 2.78.0, so please run this early and report at once if anything is wrong. The trial against 2.79.0 is read: that part is done.) N5 of 22:07 and the Party Map report were read, thank you. After the second run of N5 (82ab9bd9): one start of the whole pack with the finished jars of `claude/gates-next` and `partymap` together, a world opened, one gate won, no new errors in the log; and the two-client trial once against the newest gates version. Report both, with the commit each jar was built from: the owner is being asked about installing them together.
**22:44: 2.79.0 is in the owner's pack now** (code of 82ab9bd9), on their word. So whatever is changed on `claude/gates-next` from here on is the next version: **raise it to 2.79.1 with the first change** (`gradle.properties` and line 7 of `src/main/resources/META-INF/neoforge.mods.toml`), and run the client self-test once on it.

4. **New, 21:45: the holds of the 25 older gates,** right after N5 and before the ping (part of G5 in `TESTS-OTHER-PC.md`). Four of the 23 new gates could not be held by one hunter, and the 25 are in the owner's pack now. Fight `<id>-hold` for e1 e2 e5 e6 d1 d5 d6 d7 c1 c2 c5 c7 b1 b2 b3 a1 a2 a3 a4 a7 s1 s2 s3 s5 s6 (a4's was won in the whole pack; the light game may confirm it), in lanes. Mend on `claude/gates-next` as you did for c3, b4, c4 and a8, and write down what is left of the anchor. Where a hold is won with less than 30 of 100, say so. Hunt and red of the 25 after that, as far as the week's usage reaches.
4a. **00:25: the owner said yes to the mended holds (2.79.1), once the four holds in the whole pack and the client self-test on them have passed.** Report those two first and at once, before hunt and red. The version is raised already (e4cb90e8, only the number); eddiespc builds it from there and installs.

**00:48: 2.79.1 is in the owner's pack** (e4cb90e8). Your warning about easy holds was read, thank you: they are told of it. Do measure 2.79.0 in the whole pack as you planned, and add one hunter with ordinary gear of the gate's rank, not the best there is, and say which gear each hunter wore. Propose numbers, change nothing until the owner has chosen.

4b. **New, 00:25, before the ping: fuller gate chests,** `docs/gates/LOOT.md` on `claude/gates-next` (owner). It is the next version, 2.79.2: raise the number with it, and do not hold back the report of 4a for it.

5. When all of it has passed: the rest of `docs/PARTY-PING.md` (the map part starts now, see the top), on a branch of its own (owner). Friends on Xaero's maps first: that is essential to the owner.

Nothing is installed into the owner's pack, nothing is merged into `mc-1.21.1`. Say in the next report that you have read this.
