# How to add a place or a Lord

For sessions that build one place or one Lord of [WASTELAND.md](../WASTELAND.md), or a place anywhere else on the map (the valley too). Everything is found by its name, so you only make **new files** and no two sessions touch the same one. What is not built is simply not in the game. Read as examples: `WasteSiteBeaconNorthWest` (a place), `ValeSiteSampleYard` (a valley place; for tests only), `WasteSiteSampleGround` with `AshLordSample` (a Lord's ground; for tests, never in a real game).

## 1. A place (`hollowcrown/`)

| File | What |
|---|---|
| `com/hollowcrown/WasteSite<Name>.java` | the place. `dry-quay` is `WasteSiteDryQuay`; empty constructor calling `super("dry-quay")` |
| `assets/waste_<name_with_underscores>/lang/en_us.json` | `place.hollow_crown.<name>` (required), all its other texts as `waste_<name>.<key>` |

Middle, reach and company ids of all 21 are in `Places.PLAN`. A place that is not in it needs one line there (that is the only shared line): company ids 55 to 63 are free, and an id is never used again for something else.

**Regions** (`Places.Area`). Every place belongs to one:

| | `ASH` ("ash") | `VALLEY` ("valley"), for the valley and the wood round it |
|---|---|---|
| Where | the ring from 1,500 to 3,000 blocks | 0 to 1,500 |
| Row in `Places.PLAN` | `row(name, x, z, reach, firstId, ids)` | `vale(name, x, z, reach, firstId, ids)` |
| Class | `WasteSite<Name>` | `ValeSite<Name>`, also extends `WasteSite` |
| Company ids | 55 to 63 free | its own 0 to 63, all free |
| Ground | `ground()` shapes it | **never shaped, `ground()` is not asked:** build footings from `k.g(x, z)`. So camps, castle and locked columns keep their heights |
| Trees | none grow there anyway | kept off the reach; `clearing()` gives more blocks beyond it |
| Saved with a hunter: companies / the rest | `hc_waste_places` / `hc_ash_known` | `hc_vale_places` / `hc_vale_known` |
| Saved with the world: fallen Lords | `hollow_crown_lords` | `hollow_crown_vale_lords` |
| Ticks between two hints of the System | `every` 7,200 | `every` 4,800 |
| Counts as seen, blocks beyond the reach | `sight` 60 | `sight` 24 |

The ash's roads, finds and everyday life know only the ash's places. `check-all.sh places` says if a valley place builds on a locked column (`Valley.locked`).

Methods of `WasteSite`:

- **`build(WasteKit k)`** (required): all blocks. `x`, `z` count from the middle, `y` is the world's; `k.y0` is the ground at the middle, `k.g(x, z)` the ground anywhere. Useful: `foot`, `box`, `worn`, `beam`, `tube`, `heap`, `chest(x, y, z, facing, table)` (tables `cache`, `ruin`, `vault`), `keep` (no ash here: every room and way), `drifts` last. Only real Minecraft blocks and the mod's loose ash.
- **`ground(dx, dz, land)`**: the height wanted, where `land` is what the land has. Count from `middle()`. It is joined to the land over `blend()` blocks beyond the reach (at least 16); still let it come back to `land` at the edge where you can. No world, no random numbers: many threads ask.
- `held()`: true (as given) flattens the ash's dunes there first.
- `rank()`: size for the traveller's eye. `kind()`: what the System calls it before it is seen, a word of `kind.hollow_crown.*` (`major`, `medium`, `under`, `rift`, `beacon`, `lord`).
- **Marking places for a hunter:** `Pointing.nearest(player, this.area, 3)` (the nearest not yet seen), `Pointing.all(player, this.area)`, `Pointing.quarter(player, this)` (a beacon's; `lampOf` calls it by itself). Each writes one line for each place in chat, with a click for the map.
- **`companies()`** and `k.guard(company, x, y, z)`: who guards it and where they stand; `guarded(level)`: whether they are about now (night only, for example); `rises()`: false if something must be done there first, as at the Old Kings' Barrow: call `WasteHostiles.rouse` yourself, and give the place its own check, because `WasteCheck` then only sees that a visit wakes nobody. Who there is: the constants in `WasteHostiles`, or `WasteHostiles.who(id, standIn)`.
- `used(level, player, at, state)`: a right click on a block within the reach. Return true if you answered it.
- `gate(dx, y, dz)`: true for the blocks of a gate that something in the place opens; the check on paper then takes it as open.
- `seen(level)`: once a second while a hunter is within 340 blocks.
- `sign(brush)`: what shows a Lord's ground from far off while the Lord waits. The seven grounds have theirs in `FarSigns` already, others get one column of smoke; draw your own if the ground asks for it.
- `lord()`: see 2. `ready(level)`: a condition for the Lord to stand there.

**No block in a static field of the place's own class** (`static final Block X = Blocks.Y`): the land asks for its places before the game has blocks, and the drawing tools and land checks then stop with "Not bootstrapped". Put such lists in a small class inside it (`ValeSiteStoneYard.Of`) or in `build`.

**A trail and a board in the valley** (`ValleyPaths.LEADS`, `ValleyWayside.guide`): all planned ones are written down already and switch on by themselves with the place's class. To see them all in a check: `-Dhollowcrown.valeleads=true`.

**The Mourners' Ring** (`MournersRing`, its line in `RingLine`/`RingPath`) passes every planned place of the ash 10 to 45 blocks from its edge. As soon as your class is there, a signpost stands at the road, the next places' signposts name you, and a trodden trail runs to your edge; if one of the four roads runs within 460 blocks, a signpost there names you too. The short name on the boards is `sign.hollow_crown.<name>` (there for all 21). The trail comes from the nearest point of the road: a way in on that side is found first. `RingLine.way(x, z)`: blocks to the road.

Rules: build **inside the circle** of the reach, at most 120,000 blocks, no reading of the world in `build` or `ground`, and nothing that another place's code must know.

## 2. A Lord's ground

In the place: `lord()` returns who holds the ground. The stand-in is a vanilla creature for when the other mod is missing. `at(dx, dz, yaw)` is where it waits and looks (0 south, 90 west, 180 north).

- **A Lord of the ash:** `LordGround.Lord.ash("cortege", "aco", standIn, health, attack).at(0, -12, 0)`. The first word is the name it is remembered by (below), for ever; health and attack are only for the stand-in.
- **Any other creature of any mod:** `new LordGround.Lord("gate-sergeant", "some_mod:some_creature", standIn, 12000, 150).at(0, 6, 180).back(72000)`. Its name on the screen is `lord.hollow_crown.<place>` in the place's language file.

| Setting | Without it | For an ash Lord |
|---|---|---|
| health, attack | exactly these for one hunter | from `AshPlan.ROWS` |
| `back(ticks)` | 144,000 (6 days); 72,000 is 3 days | works too |
| `party(share)` | 0.6 more health for each further hunter, up to 8 | its own |
| `second(share)` | 0, no second phase. 0.5: no blow goes past half, two seconds nothing hurts it, `turned` is called | its own |
| `size(times)` | 1 | its own |
| `loot("waste/chests/cache")` | "" none. A table of `hollow_crown`, rolled for each hunter who was there; only that hunter can pick it up | its chest |

**The place's own rule in the fight,** methods of `WasteSite`, for every kind of Lord:

- `begun(level, lord)`: lower the gate, stand things to strike: `LordGround.thing(level, this, "voice", x, y, z, wide, high)` is an unseen box round what you built or show.
- `fighting(level, lord, hunters, tick)`: every tick; `hunters` are those on the ground.
- `open(level, lord, source)`: false and the blow does not count.
- `struck(level, player, thing, body, used)`: a thing was struck, or used with a right click. `body.discard()` takes it away; stand it again when you like.
- `turned(level, lord)`: the second phase (only with `second`).
- `ended(level, won)`: set everything back. The things are gone already.
- Levers and other blocks: `used(...)`, as everywhere.

Example of all of them: `WasteSiteSampleGround`. Blocks that a rule changes must be right again after a restart in mid-fight, when `ended` was not called: set them in `begun` too.

The frame (`LordGround`) then does all this, do not build it again:

- it rises when a hunter is within 176 blocks, `ready` says yes and nobody stands within 7 blocks of its spot;
- its ground is the reach and 16 blocks more. Beyond that nobody can hurt it and it sees nobody; carried out, it is set back as hurt as it was;
- 20 seconds with nobody on the ground: it goes, and a whole one rises;
- fallen, it is away for its return time, also after a restart; everybody on the ground, and whoever struck it and is still near, has beaten it;
- the ash's everyday creatures and elites keep away from a fight, and their blows do nothing to it: only hunters begin a fight;
- not in a peaceful world.

## 3. The Lord itself (`src/`)

| File | What |
|---|---|
| `com/sololeveling/AshLord<Name>.java` | extends `AshPlan`, `super("<Name>")`; inside it the creature, which extends `AshLord` |
| `com/sololeveling/client/AshLord<Name>Art.java` | extends `FloorArt`: how the shapes move |
| `assets/ash<name>/lang/en_us.json` | `entity.solo_leveling.<code>_lord`, `ash<name>.keepsake`, `ash<name>.keepsake.line`, its own lines |

| Name | Code | Place | Name | Code | Place |
|---|---|---|---|---|---|
| Vael | `ava` | rays-shoal | Ignace | `aig` | unlit-pyre |
| Cairn | `aca` | cairn-saddle | Veda | `ave` | pale-kneel |
| Morrow | `amo` | dry-quay | Crake | `acr` | open-graves |
| Cortege | `aco` | vigil-field (three phases) | | | |

In the plan: `register()` (`AshLord.lord(this, Lord::new, wide, high)`), `attributes(event)` (`GateLord.lord(Rank.A, damage, speed)`), `shape(name, sculpt)`, `keepsake()` (`this.keepsake(Items.X)`). Health, attack, level and phases come from `AshPlan.ROWS`; do not set them yourself.

In the creature: `shape()`, `scale()`, `fight(level, hunter, distance)` (choose with `act(...)` while `gap <= 0`), `strike(level, act)` (one tick of an attack; end with `done(gap)`), `turning(level, phase)` (the turn; `turns()` is its length). Attack numbers start at `FIRST`; 99 is the turn. Also there: `settles` (stand props before it wakes), `begins`, `prop(shape, dx, dz, yaw, size)`, `floorAt(x, z)`, `onGround(x, z)`, `mark`, `swing`, `reach()`, `home`.

Done for you: it sleeps until a hunter is within 24 blocks (`senses()`) or strikes it (that first blow counts, as for a gate's Lord), phases no blow can skip, nothing hurts it during the turn, six tenths more health for each further hunter, and a chest with each hunter's own spoils where it fell (`AshSpoils`).

Traps:

- `stage` is always null: no `stage.` call works out here.
- The land is not level. Every mark and prop needs `floorAt`, never `home`'s height.
- Never change a block of the land in a fight; use props and marks.
- `closest()` and `nearest()` can be null at any tick: everybody may have left.
- It is never saved: after a restart a whole one rises.
- Blows are shares of its attack (`swing(reach, arc, power)`); 1.0 is a full one.

## 4. What is saved for each hunter

Everyone who was there has it, not only whoever struck last. By name, kept through death.

- **A place seen:** within 60 blocks of its reach in the ash, 24 in the valley. By itself, old places too.
- **A watch lamp:** call `Explored.lampOf(player, this)` for everybody who stands by it burning, not only who lit it (see `gather` in the beacon).
- **A Lord beaten:** by itself, under the Lord's first word (`cortege`).

To ask, in Solo Leveling: `com.sololeveling.Explored`, which is safe without the Hollow Crown. `seen(player, place)`, `lamp(player, place)`, `beaten(player, lord)`, `allSeen`, `allLamps`, `allBeaten(player)` (count these), `at(player, place)` (stands on its ground now), `places("ash")`, `where(place)`, `loaded(level, place)`. `fire(player)` (the king is at rest and a beacon's great basket burns within 60 blocks). Something new: `Explored.listen((player, what) -> ...)`, once at the mod's start; `what` is `seen/<place>`, `lamp/<place>` or `beaten/<lord>`. In the Hollow Crown the same names are in `com.hollowcrown.Explored`.

`where("mourners-ring")` is a spot, not a place: the empty lectern beside the bench where the Ring crosses the Mourners' Way, kept free for the story's piece v34. `at(player, "mourners-ring")` is within 8 blocks of it.

**What tells a piece of the story works for every hunter, also one who comes later:** a book on a lectern can be read but not taken; no story piece lies in a chest that is rolled once for the world; a lamp that burns already still counts for whoever climbs up later. Names and texts come from `docs/story/`, nobody invents one.

## 5. Tests to run

1. `bash hollowcrown/tools/slot.sh compile`, and Gradle's `compileJava` for `src/`.
2. `bash hollowcrown/tools/check-all.sh places land ring`, then read `hollowcrown/build/checks/places.txt` (no `NOT STANDING FREE`, `out of reach`, `loose`, `outside the circle`) and `land.txt` (your place "joined to the land").
3. Pictures without the game: a view file like `hollowcrown/tools/place-views.txt` (name, x, +height over the ground, z, yaw, pitch), then `YLOW=40 YHIGH=145 bash hollowcrown/tools/slot.sh bash hollowcrown/tools/render-waste.sh <views> <folder>`. Look at them. A seventh word with a `k` in it draws the view by night, with the light of the lamps that stand there (`yard-views.txt`).
4. A Lord: `bash hollowcrown/tools/test-game.sh runSelftestServer -Pgates=none`. It tests every built Lord by itself: numbers, waking, edge, party, phases, chest.
5. The frame, only if you changed `LordGround`: `JAVA_TOOL_OPTIONS=-Dhollowcrown.wastecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none -Psample`. With `-Pcaptain` as well, the ground is held by a creature that is no ash Lord, with every setting and a rule. Without `-Psample` the same command checks every company. With both mods and the test Lord: `bash hollowcrown/tools/test-game.sh runAshServer`.
6. In a game, as operator: `/hollowcrown waste list` (or `list ash`, `list valley`), `/hollowcrown waste go <place>`, and `/hollowcrown waste return <place>`, which brings a fallen Lord back at once.
7. **How a Lord looks, without the game** (a minute and a half): `bash tools/gate-preview/run.sh ash-<name>`, pictures in `build/gate-preview/ash-<name>/`. Which attacks at which ticks stands in `tools/gate-preview/gates/ash-<name>.txt`; it also names bones the art turns that the shape has not.
8. **Whole fights on its own ground**, both mods, four kinds of hunter (two minutes): `bash hollowcrown/tools/test-game.sh runAshDuelServer -Plord=Crake@open-graves`, then read `[ash duel]` in the log: how long, which attacks came or never came, what each takes. Swings only, no skills. They step out of marks, and parry when they can; what is no mark hits them, so real hunters are struck less.
9. **A fight in pictures**, through a hunter's eyes: `bash hollowcrown/tools/test-game.sh runAshShotsClient -Plord=<Name>@<place> -Pviews=<file with one view near it>`, pictures in `run/ashshots/screenshots/`, named by phase and attack. Look for what stands behind the hunter: they never see it.

**Before you report a Lord finished:** delete `run/server/world` in your own worktree and run the self-test once more; a kept test world hid helpers that stayed behind. Whatever a Lord raises, it discards in `onRemovedFromLevel` (see `AshLordCrake`).

## 6. Choices made here (change them as you like)

- Everyday creatures and elites of the ash that stray into a place let go of their hunter and turn back; 10 blocks inside its edge they are gone (`WasteHostiles.QUIET_DEEP`). An elite that goes this way has not fallen and may come again. While a hunter stands in a place none come out for them, nor do the game's own monsters in its cellars. This holds for every place with a file of its own, by itself; the old small ruins have no such edge.

- `block-check.sh` against anything saved before `c547892b` shows 50 locked columns on the east road as different (x 2867 to 2873 and nearby, z -94 to -81). Meant: loose ash in the bed of the four roads became solid tuff (`WasteRoads.road`), because it left holes one could not walk out of without a jump. Save a new baseline.

- When a Lord of the ash falls, the System says one line to every hunter it counts for ("Vael may rest."). The frame does this; the short names are `rest.hollow_crown.<place>`, without the title, because of the comma in it. Not for the valley's bosses.

- The Ring is 16,850 blocks long, dark stone with a broken pale line, so it is not taken for one of the four roads. It is laid for all 21 places, built or not; `hollowcrown/tools/RingPlan.java` lays it anew if a place moves. It keeps clear of where the Black Table and the Long Cut will come. Three bridges, where a channel is narrow enough; elsewhere it goes through gently.
- What stands beside it (414 things: lamps, few of them lit, milestones, benches, shrines, cairns) is spread by rule, not by hand (`RingSide`).

- "Seen" begins 60 blocks from a place's edge in the ash (the plan), 24 in the valley, where the trees are close and the places too.
- The System's hint gives only the kind; charts give names. A chart is a list in chat, one click for each place: Xaero's map takes one mark at a time. The keeper's chart can be read again by whoever has the lamp.
- Hints can be turned off by each hunter for themselves: Mods, Hollow Crown, Config (file `hollow_crown-client.toml`).
- Loot of a Lord that is no ash Lord lies where it fell and stays until its hunter takes it.

- The stand-in Lord and its ground exist only with a test switch.
- The chest is a creature that looks like the game's chest, so nobody can break or empty it for others. It stays as long as the Lord is away. Those who struck the Lord may open it, and party members who stood on the ground.
- A hunter past the Lord's level makes it stronger the way the castle's bosses get stronger.
- Every Lord has a language folder of its own (`ash<name>`), not one shared `ashlords`: otherwise all would write in one file.

