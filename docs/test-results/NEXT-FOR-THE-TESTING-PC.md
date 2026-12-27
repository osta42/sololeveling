# Next for the testing PC

**USAGE NOW: STOP AT 92 PERCENT OF THE WEEK, begin nothing new after 88 (point 6, the owner's newer word, 27 December).** The paragraph below is older; what it says about pushing often still holds.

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

4c. **New, 27 December 01:45, before the ping: the Mage's scroll spells are too weak beside the System's skills** (owner, playing 2.79.1: "im using spells and they dont do that much dmage jsut in the hundred maybe they need a buff, the system spells totally dominate the scroll"). From the coordinating session. **Its own branch `claude/scroll-buff` from the finished 2.79.2, version 2.79.3,** so that the chests' install does not wait for it.
   - **Why, from `docs/balance/spells.md`:** Skybreak does 10,131, but in 16 hits of about 630 over a held 5 s. Static Dart, free and without a cooldown, does 2,457 a second: over those 5 s that is more than Skybreak. Arcane Lance does 9,656 in one blow, at once, every 8 s; Last Word 18,138. So on one creature a cooldown scroll is worth no more than the free bolt.
   - **The owner's own save, read only:** Mage, Attack path, level 100, spell power modifier 5.975 (about 119 counted Intelligence), Skyforged staff with 11.875 magic damage, no runes. The job was set at 01:28:49 and level 100 at 01:30:54, so some of the hits they saw were before that.
   - **Default numbers, the owner may change them** (`MageNumbers`): `SHORT` 5,000 to 10,000 and `LONG` 10,000 to 20,000. `QUICK`, the System skills and mana stay as they are. No other job changes.
   - **Mend what misses its aim:** Arcane Barrage (4,449) and Frost Elemental (2,245) come within a fifth of the new aim. For both, first find out whether the summon misses or `LANDED` is wrong; do not multiply a miss.
   - **Check in the whole pack, not only in the small world:** a Mage as above on a level 100 creature, one line for each of Arcane Explosion, Static Dart, Skybreak, Fire Hydra and Frost Blizzard: hits, one hit, whole cast. Arcane Explosion was on the owner's staff and must show one blow in the thousands; if it does hundreds in the pack, that is a fault to find BEFORE any number is raised.
   - Hydra and Blizzard get about half their power from a Skyforged staff (fire and frost). Leave the rule; write down what they do with it.
   - Also say how long a gate Lord of rank A and S stands against this Mage alone, before and after: Mage magic has no boss limit (owner).
   - Measure all spells again into `docs/balance/spells.md`, bring docs/SKILLS.md up to date, run the server and client self-tests. No install without the owner's own yes.

5. When all of it has passed: the rest of `docs/PARTY-PING.md` (the map part starts now, see the top), on a branch of its own (owner). Friends on Xaero's maps first: that is essential to the owner.

6. **New, 27 December 02:45: build the wasteland overhaul, with as many sessions as you need** (owner, going to sleep: "code an entire wasteland overhaul using as many sessions as you need. leaving up to 5-8 percent of usage remaing for the week"; "you can go absoluteley crazy with sessions testing and content but since its the overworld minimal custom blocks or none would be optimal"). From the wasteland session on eddiespc.
   - **The plan:** `docs/overhaul/WASTELAND.md` on the branch `claude/wasteland-content-a5f370`. Seven original Lords, fourteen more places, a way to find them all, and land shaped for them.
   - **Changed 27 December, the owner: "nah just go crazy for a new world. dont worry about anythign beforehand".** It is made for a NEW world: the ground, the old places and all positions may change, and nothing is laid into old land any more. If you read the plan before this line stood here, pull it again: sections 3, 4, 6 and 9 are new.
   - **Build on `claude/wasteland`,** cut from the newest `claude/gates-next` with that branch merged in. Hollow Crown 0.20.0; Solo Leveling the next free number.
   - **Order:** the chests' whole-pack run and 4c come first, then the party pings (point 5), which were promised to the owner earlier. The wasteland may run **beside** them in sessions of its own there: start its piece 1 (the base, one session alone) now if the PC has room; whole-pack games of the points above go first. After piece 1 up to four sessions at a time, as section 9 of the plan splits it. Its files hardly touch theirs; `FloorPlan`, `FloorMob` and `SystemLoot` are the shared ones, changed only in piece 1.
   - **The owner's limit is new: stop at 92 percent of the week's usage,** all work of all sessions together, this list included (it stood at 73). It replaces the "100 percent" at the top. Finish and push what is begun, begin nothing new after 88.
   - **Only real Minecraft blocks** in the overworld, no new custom blocks. Models are for the Lords and moving props.
   - Every piece: tested as section 9 says, pictures looked at and improved, pushed, a report here (`docs/test-results/<date>-wasteland-<piece>.md`). Begin with piece 1 and say in the first report that you have read this.
   - Old saves need no test. No install and no merge into `mc-1.21.1` without the owner's own yes.
   - Names and lore may still change: a story session writes `docs/story/LORE.md` beside this and will add its own point. Keep every name in the language files.

Nothing is installed into the owner's pack, nothing is merged into `mc-1.21.1`. Say in the next report that you have read this.
