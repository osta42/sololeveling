# How to add a place or a Lord

For sessions that build one place or one Lord of [WASTELAND.md](../WASTELAND.md), or a place anywhere else on the map (the valley too). Everything is found by its name, so you only make **new files** and no two sessions touch the same one. What is not built is simply not in the game. Read as examples: `WasteSiteBeaconNorthWest` (a place), `WasteSiteSampleGround` with `AshLordSample` (a Lord's ground; for tests, never in a real game).

## 1. A place (`hollowcrown/`)

| File | What |
|---|---|
| `com/hollowcrown/WasteSite<Name>.java` | the place. `dry-quay` is `WasteSiteDryQuay`; empty constructor calling `super("dry-quay")` |
| `assets/waste_<name_with_underscores>/lang/en_us.json` | `place.hollow_crown.<name>` (required), all its other texts as `waste_<name>.<key>` |

Middle, reach and company ids of all 21 are in `Places.PLAN`. A place that is not in it needs one line there (that is the only shared line): company ids 55 to 63 are free, and an id is never used again for something else.

Methods of `WasteSite`:

- **`build(WasteKit k)`** (required): all blocks. `x`, `z` count from the middle, `y` is the world's; `k.y0` is the ground at the middle, `k.g(x, z)` the ground anywhere. Useful: `foot`, `box`, `worn`, `beam`, `tube`, `heap`, `chest(x, y, z, facing, table)` (tables `cache`, `ruin`, `vault`), `keep` (no ash here: every room and way), `drifts` last. Only real Minecraft blocks and the mod's loose ash.
- **`ground(dx, dz, land)`**: the height wanted, where `land` is what the land has. Count from `middle()`. It is joined to the land over `blend()` blocks beyond the reach (at least 16); still let it come back to `land` at the edge where you can. No world, no random numbers: many threads ask.
- `held()`: true (as given) flattens the ash's dunes there first.
- `rank()`: size for the traveller's eye.
- **`companies()`** and `k.guard(company, x, y, z)`: who guards it and where they stand; `guarded(level)`: whether they are about now (night only, for example). Who there is: the constants in `WasteHostiles`, or `WasteHostiles.who(id, standIn)`.
- `used(level, player, at, state)`: a right click on a block within the reach. Return true if you answered it.
- `seen(level)`: once a second while a hunter is within 340 blocks, for signs seen from far.
- `lord()`: see 2. `ready(level)`: a condition for the Lord to stand there.

Rules: build **inside the circle** of the reach, at most 120,000 blocks, no reading of the world in `build` or `ground`, and nothing that another place's code must know.

## 2. A Lord's ground

In the place: `lord()` returns `new LordGround.Lord("solo_leveling:<code>_lord", standIn, health, attack, dx, dz, yaw)`: where it waits and looks (0 south, 90 west, 180 north). The stand-in is a vanilla creature for when Solo Leveling is missing.

The frame (`LordGround`) then does all this, do not build it again:

- it rises when a hunter is within 176 blocks, `ready` says yes and nobody stands within 7 blocks of its spot;
- its ground is the reach and 16 blocks more. Beyond that nobody can hurt it and it sees nobody; carried out, it is set back as hurt as it was;
- 20 seconds with nobody on the ground: it goes, and a whole one rises;
- fallen, it is away for 144,000 ticks (two hours of play), also after a restart;
- the ash's everyday creatures and elites keep away from a fight;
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

## 4. Tests to run

1. `bash hollowcrown/tools/slot.sh compile`, and Gradle's `compileJava` for `src/`.
2. `bash hollowcrown/tools/check-all.sh places land`, then read `hollowcrown/build/checks/places.txt` (no `NOT STANDING FREE`, `out of reach`, `loose`, `outside the circle`) and `land.txt` (your place "joined to the land").
3. Pictures without the game: a view file like `hollowcrown/tools/place-views.txt` (name, x, +height over the ground, z, yaw, pitch), then `YLOW=40 YHIGH=145 bash hollowcrown/tools/slot.sh bash hollowcrown/tools/render-waste.sh <views> <folder>`. Look at them.
4. A Lord: `bash hollowcrown/tools/test-game.sh runSelftestServer -Pgates=none`. It tests every built Lord by itself: numbers, waking, edge, party, phases, chest.
5. The frame, only if you changed `LordGround`: `JAVA_TOOL_OPTIONS=-Dhollowcrown.wastecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none -Psample`. Without `-Psample` the same command checks every company. With both mods and the test Lord: `bash hollowcrown/tools/test-game.sh runAshServer`.
6. In a game, as operator: `/hollowcrown waste list`, `/hollowcrown waste go <place>`, and `/hollowcrown waste return <place>`, which brings a fallen Lord back at once.

## 5. Choices made here (change them as you like)

- The stand-in Lord and its ground exist only with a test switch.
- The chest is a creature that looks like the game's chest, so nobody can break or empty it for others. It stays as long as the Lord is away. Those who struck the Lord may open it, and party members who stood on the ground.
- A hunter past the Lord's level makes it stronger the way the castle's bosses get stronger.
- Every Lord has a language folder of its own (`ash<name>`), not one shared `ashlords`: otherwise all would write in one file.
- The beacon's lamp can be lit now; marking the places on the chart comes with the second half of piece 1.
