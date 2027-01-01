# Overnight build, from 2027-01-01 02:00

The owner asked for a massive overnight build, and then: "can we build the map story and all other things and have a very solid foundation for all chapters?" This goes before the rule in `OUTLINE.md` that chapter 2 waits until chapter 1 has been played. The lead session joins everything on `claude/campaign`.

1. **First wave:** chapter 1 can be played from the cart to the last picture on seed 3220, and chapters 2 to 8 are written scene by scene.
2. **Second wave,** as builders come free: a first version of Emptyfold, Madder, the Casting Yard and the camp at the wall on the map, their people and foes, the road with its stops, and the fittings of chapters 6 to 8.
3. **Third:** the scenes of chapter 2 and on, in order, as far as the night goes. A chapter that can be played comes before three that are begun.

## Rules for every builder
1. Read `CLAUDE.md`, this page, `OUTLINE.md`, `CHAPTER-1.md`, `NEEDS.md` section 6, and the code in `campaign/`. Design choices are yours: decide, build on, write each down in your own doc page. Ask nobody; do not wait for the owner.
2. **First commands:** `git fetch origin` and `git switch -c claude/campaign-<your name> origin/claude/campaign`. Commit small steps by file name, push that branch only. Never touch `claude/campaign`, `mc-1.21.1`, `main` or another builder's branch. Never a bare `git stash`. Commit messages end with `Co-Authored-By: Claude Opus 5.6 <noreply@anthropic.com>`.
3. **Touch only your own files** (table below). If a shared file must change, do not change it: say exactly what you need in your report. Do not edit `HANDOFF.md`, `docs/CHECKLIST.md`, `docs/PROGRESS-LOG.md`, `campaign/build.gradle`, `Campaign.java`, `lang/en_us.json` (list your lines in the report).
4. **Nothing is installed.** Never write into the Modrinth folder. No downloads, no new mods, no terms accepted. Stop only programs you started.
5. **Test games only through** `bash hollowcrown/tools/test-game.sh <task>` (at most two at once on this PC, shared by all; it waits its turn, and waits while the owner plays). Set `LIMIT=5m NEED=5`, run it in the background, and do not hold a slot longer than you need. Tests: `:campaign:runFieldServer -Pfield=<name>`; pictures: `:campaign:runViewsClient -Pviews=<name>`. Patterns to copy: `RuddockTest.java`, `client/TessShots.java`. **Look at your pictures and improve what is not good.** Say plainly what failed or was not tested.
6. **The owner's wishes:** visual quality matters most, no cheap textures or UI. Everything original: no names, characters, places or texts from any existing work. Our places use the game's own blocks. The story must be easy to follow: one plain goal at a time, one to three short lines, then act. Modded blocks in the land stay.
7. **Spoilers:** `SEALED.md`, `docs/story/` and every twist stay out of reports, commit messages and all other docs. Mark such things **(kept back)**.
8. No node or python on this PC: bash, awk, sed, java (a single file runs with `java X.java`). Gradle: see `test-game.sh` for its path, always `--offline`.
9. Terrain mods for pictures on the real land: copy `mods` and `config` from `C:/Users/kitsc/custom mods/sololeveling/.claude/worktrees/campaign/campaign/run/land/` into your own `campaign/run/land/`, then `-Pdir=land` and a world of seed 3220. Making land is slow: build on a flat field first, go to the land when the thing is good.

## Who builds what
| Builder | Files | What |
|---|---|---|
| `town` | `places/Town*.java`, `places/Road*.java`, `docs/campaign/TOWN.md`, pictures `views=town` | Threescore, the post house, the hedge road with the ditch and the lying cart, the hill with the view |
| `pit` | `places/TollPit*.java`, `docs/campaign/PIT.md`, `views=pit` | The Toll Pit with its three ways in |
| `people` | `people/`, `client/People*`, `client/Folk*`, `tools/Folk*`, textures `entity/folk/`, talks `talk/folk_*.json`, `docs/campaign/PEOPLE.md` | Osbert, Marrit, Greer, and the townspeople, with days of their own |
| `foes` | `foes/`, `client/Foe*`, `client/Foes*`, `tools/Foe*`, textures `entity/foes/`, talks `talk/foe_*.json`, `docs/campaign/FOES.md` | Three kinds of toll men, the Weigher, the man with the cold, the overseer's whistle |
| `scenes` | `scenes/`, `client/Scene*`, `client/Scenes*`, talks `talk/scene_*.json`, `docs/campaign/SCENES.md` | The stage for scenes, and scenes 1 to 11 with the three side stories |
| `writer` | `docs/campaign/CHAPTER-2.md` to `CHAPTER-8.md`, `docs/campaign/ROAD-STOPS.md` | Chapters 2 to 8 as `CHAPTER-1.md` is, and the 14 stops |

## What they agree on
- **A place** puts itself into `Places.ALL` in its own `init()` and builds with the same result every time; it takes its ground from `SEED.md`, fits itself to the real height, and sets its `Spots`. It must also build on a flat field (give `build` an origin of its own inside the class) so that it can be tried without the land.
- **Spots** are feet positions on free ground, with the yaw somebody there looks along.
- **A talk's `do`** for anything new: `Talk.ACTS.put("foes.", ...)`, by its beginning. `done.<step>` ends a step of the road.
- **Story words** (`Story.of(hunter).set`) begin with the builder's own word: `foes.cold=friend`. Shared ones: `past`, `where`, `step`, `tess.met`, `ruddock.end` = `work`, `town` or `walk`; `pit.way` = `front`, `drain` or `crane`; `foes.cold` = `friend`, `sneaked` or `beaten`; `pit.freed` = a number; `town.chimneys` = 9 or 12.
- **People and foes** are made by `People.make(ServerLevel, String who, Spot)` and `Foes.make(ServerLevel, String kind, Spot)`, both returning a `Mob`; `who`: `osbert`, `marrit`, `greer`, `ansel`, `posy`, `cook`, `folk1` and on; `kind`: `toll_sword`, `toll_shield`, `toll_waiter`, `toll_cold`, `weigher`. The two builders push a first version with these methods within their first hour. Until both are joined, `scenes` calls them through a small table of its own and uses stand-ins in tests.

### Names of spots
| Place | Names |
|---|---|
| Road | `road.cart` (the bench), `road.start`, `road.ditch`, `road.tollmen.1` to `.3` (they come from here), `road.tess`, `road.load` (the five weapons), `road.hill` (the view), `road.pitbend` (the man with the cold) |
| Town | `town.gate`, `town.square`, `town.founders`, `town.sign`, `town.smithy`, `town.bellpost`, `town.posthouse.door`, `town.posthouse.bed`, `town.posthouse.board` (the loose board), `town.toll` (Ruddock comes from here), `town.table.1` to `.14`, `town.inn`, `town.streetend` (Greer), `town.home.1` and on (doors), `town.walk.1` and on (places to stand by day) |
| Pit | `pit.road`, `pit.gate`, `pit.drain`, `pit.crane`, `pit.terrace.1` and on, `pit.guard.1` and on, `pit.shed`, `pit.cage`, `pit.weigher`, `pit.counting`, `pit.ledger`, `pit.overseer`, `pit.ruddock`, `pit.wake` (where one wakes after a fall), `pit.rim` (scene 10), `pit.slate.1` and on (under the hanging loads) |
