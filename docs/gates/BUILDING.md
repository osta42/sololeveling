# Building a gate

For a session that builds one of the 48 gates. Read first: `README.md` here (the rules), the gate's own plan, `docs/floors/BUILDING.md` (canvas, shapes, creatures, props: all of it holds for gates), `docs/MOB-BUILD.md` (the combat). `GateSample.java` is the smallest whole gate, `client/GateSampleArt.java` its art.

**State, 2026-12-26: the base and the first eight gates compile together. The game run of the eight is under way; its fixes come to `claude/gate-worlds` first and then to `claude/gates-40`.** The eight (`GateA1`, `GateB1`, `GateS2` and so on) are the best examples to read.

## Files of a gate (for b1)
| File | What |
|---|---|
| `src/main/java/com/sololeveling/GateB1.java`, `GateB1*.java` | the gate, its creatures, its Lord |
| `src/main/java/com/sololeveling/client/GateB1Art.java` | how its shapes move, its fog, light and sky |
| `src/main/resources/assets/gateb1/lang/en_us.json`, `sounds/`, `sounds.json` | words and sounds |

They stand beside the floors' classes and not in packages of their own, because the floor code they use is private to its package. A gate is found by its id: with the class there, it is in the game; nothing is to be registered elsewhere. Touch no other file. If the base lacks something, write it down for the lead instead of changing it.

Words needed: `gateb1.name`, `gateb1.lord`, `entity.solo_leveling.gb1_<name>` for each creature.

## `GatePlan`
`super("b1", 0xE8A83A)`: id and colour (its name, its rift). As for a floor: `room`, `entry`, `heart`, `shape`, `shapes`, `views`, `register`, `attributes`, `enemies`, `fallBelow`, `fallCost`, `safe`, `sight`. Besides:

| Method | What |
|---|---|
| `build(canvas, arrangement)` | the blocks, for arrangement 0 and 1. `room`, `entry`, `heart` and `chest` are the same for both. **Leave the way to the Lord open here**: close it in `begin`, or the walking check fails |
| `areas()` | how many groups stand before the Lord: groups 1 to this |
| `begin(stage)` | things and creatures. In a hold only the things |
| `opened(stage)` | purge: all groups are down, open the way |
| `lord(stage)` | raise the Lord: `stage.lord(TYPE.get(), x, y, z, yaw)`, or `stage.lord("mod:boss", ...)` for one of the pack |
| `wave(stage, wave, waves)` | hold: its creatures, in `stage.waveGroup()`, then `rouse()` them |
| `anchor(arrangement)` | hold: the block defended. The plan draws the thing itself |
| `turned(stage, phase)` | the Lord has begun this phase |
| `ending(stage, t)`, `endingTicks()` | the end of the place, tick by tick; 200 ticks unless you say so |
| `chest()` | where the chest rises. Needs a floor after the ending |
| `lordReach()` | purge: how near the heart hunters come before the Lord rises |
| `stone()`, `leak()` | the ring in the world: its blocks, and the particles that drift out |
| `ambushes()` | hunt: false if the Lord finds hunters its own way |

Creature types: `FloorMob.type("gb1", "drone", Drone::new, wide, high)`. Shapes are called `gb1/name`.

The base does by itself: the entrance panel, the seal, death and the wipe, the twists, the bar, the hunt's ambush, the hold's anchor and wave clock, XP, chest, exit. During the ending nothing can hurt a hunter, the gate's creatures are gone and `stage.won` is true.

## `GateStage`
All of `FloorStage`, and: `clear`, `twist`, `red`, `arrangement`, `party`; `count(n)` (n for one hunter, a third more for each other); `elites(n)` (doubled by the twist); `most()` and `awake()` (never more than `most()` awake: 6 for one hunter); `pack("mod:creature", ...)` for one of the pack, **null when its mod is missing: always have something of ours to take its place**; `lord()`; `find(hunter)` for the hidden thing.

Monster levels are set by the base: the land's level, 6 more for the Lord. A Lord has 60% more health for each hunter after the first. Whatever falls out of the place is put back.

## `GateLord`
A `FloorMob` with a bar and phases that no blow can skip. `strike(level, act)` is one tick of an attack (acts from `FIRST` = 10; 99 is taken), `turning(level, phase)` one tick of the turn to a new phase, during which nothing hurts it. `form()` is the phase, for the art as well. Numbers: `GateLord.lord(Rank.B, damage, speed).build()`. Health by rank, in ordinary monsters of its level: 10, 14, 22, 32, 45, 60. **These are guesses until played.**

## Art and sky
`GateB1Art extends FloorArt`: `pose` for creatures and for things, `fog`, `fogNear`, `fogFar`, `light`. A gate also has `sky(GateSky)`: `dome` (colours from straight down to straight up; of five the third is the horizon), `disc` (sun, moon, black sun), `stars`, `bank` (clouds, far hills), from the farthest to the nearest. Make `fog()` the colour of the horizon. There is no daylight in the gates' dimension: an open gate gets its brightness from `light`.

## Added after the first eight plans (2026-12-26)
Use these instead of a plan's way round.

| Want | Use |
|---|---|
| Light, sky and fog that follow the fight | `stage.mood(n)`, any number of your own; in the art `mood()`, `moodSince()`, `roll()` (arrangement, twist, red), `phase()` |
| The chest where the fight ended | `chest(clear)` |
| Ground that changes | `fallBelow(stage)`, `safe(stage, x, y, z)`, `back(stage)` (where one who fell, or got out of the room, is set down) |
| Blocks that may not be dug | `digs(stage, place)` |
| A hold far from the way in | the first wave waits until a hunter is within 24 of the anchor, 60 seconds at most |
| The anchor's strength, the time left | `stage.anchor()` 100 to 0, `stage.timeLeft()` in ticks or -1 |
| A hold's creatures left alone for a while | `stage.drawn = false` |
| A guest in the side way of a hold | whoever stands there before wave 1 does not hold the waves up |
| A Lord who draws back in a hunt | in `turned`, `stage.move(stage.lord(), x, y, z)`. The base does not do it for you |
| Moving the whole party | `stage.watchers()`: the fallen who only watch are in it, in `everyone()` they are not |
| A shorter throw | override `throwing()`, in blocks (a Lord's is 7) |
| Things hung on the world's stone, or a drift of its own | `dress(level, foot, ring)`, `drift(level, at, ring, now)` |
| A sky that rolls, an aurora | `GateSky.roll(degrees)`, `GateSky.curtain(...)` |
| Sand with nothing under it | `FloorBlocks.STILL_SAND`, `STILL_SAND_SLAB` |

Still so, plan round it: carved shapes are solid, never clear; `Fight.hurl` throws blocks only; `most()` is counted, not enforced; the ending begins on the tick the Lord dies, while its death plays (`stage.lord().isRemoved()` tells when the body is gone); a red gate of rank A or S gains no phase.

## Added after batch 1 was built (2026-12-26)
| Want | Use |
|---|---|
| The chest by arrangement too | `chest(clear, arrangement)` |
| An ending whose length depends on the fight | `endingTicks(stage)` |
| To forget what you kept about a fight | `ended(stage)`, called once, won or lost |
| A creature that pays no XP (raised again, called without end) | `GateStage.worthless(mob)` |

The kick at hunters behind a creature, and bursts set with `mark`, now use `throwing()` too. In a hold, creatures without gravity steer to the anchor through the air. `most()` is still only counted: wake your groups with it in mind. A pack guest keeps its own bar; it is one creature with one bar.

## What the first eight taught
- **Look at it before a game does.** Every builder who drew their shapes, poses and views outside the game found real faults: weapons floating out of hands, a helm dropping through the chest, a wing folded outwards, a mask awake too early. Compile the art and shape classes against small stand-ins in your scratch folder and draw pictures of every creature at rest, in each attack (warning, blow, way back), dying, and of the place from each of your `views()`. If `tools/gate-preview/` is in the branch, use that. **One preview at a time on this PC:** `bash tools/preview-turn.sh java -Xmx1500m ...` waits its turn; never start a drawing or walking program without it.
- **Walk it on paper.** Run a small search over your `build` blocks: entry to heart, to every group and to the anchor, in both arrangements, with no jump; large creatures fit where they stand and along their way; nothing stands in a wall; block count within the limit.
- `views()`: the entry, each area, the heart, the side way, then the Lord and each creature in its main attacks (`creature` is the name without the code). The camera run takes these; without them nobody sees your gate.
- Limit how many are awake yourself: wake groups with `most()` in mind.
- The arena must fit the throws: a Lord on small ground overrides `throwing()`.
- No falling blocks for ground (sand, gravel): `FloorBlocks.STILL_SAND`, or blocks that stay. No fluid that can flow over the place.
- What is kept about a stage goes in a `WeakHashMap`, and is dropped in `ended(stage)`.
- Ids of the game's or another mod's things: look them up in the jar, do not guess.
- Colour of warnings: they must stand out from the gate's own accent colour. If they do not, choose another for the whole gate and say so in the plan.
- **Strength has a ceiling** (owner, 2026-12-26: gates must not "outclass the citadel in loot power or difficulty"). When a creature is put down, `GateLords.limit` holds it to a share of the Citadel's weakest boss, by rank: 8,400 health at E, 12,600, 16,800, 23,100, 29,400 and 37,800 at S, for one hunter. So Lords of the higher ranks have the ceiling's health, whatever number you give: make a fight long by what happens in it. Never raise health or attack after a creature is down: that goes past the limit. Chests and finds come from `GateSpoils` only: no graded metal, no finished gear, nothing of your own.

## Checks
- `bash tools/floor-compile.sh`, never gradle by hand: other sessions compile here too.
- The self-test looks at both arrangements of every gate (`FloorCheck`): same blocks twice, inside the room, block limit of the rank, a way to heart and anchor, a floor under the chest, creatures not in walls.
- `/system gateplace <player> b1 [clear twist arrangement red]` puts its stone before you. Clear 0 purge, 1 hunt, 2 hold; twist 0 none to 5.
- No game, no self-test and no picture run without the lead's word (`docs/TEST-QUEUE.md`).

## Pictures and fights in a game
Only once the owner allows a run. `gradle --offline runGateWorldsClient -Ponly=b1` opens a real gate, takes every one of its `views()` in both arrangements, then fights it through by itself: purge (arrangement 0), hunt (1), hold (0) and a red purge (1), each with pictures of the fight and of the ending every second and a half. Parts: `b1-views`, `b1-purge`, `b1-hunt`, `b1-hold`, `b1-red`. The hunter cannot fall, so it shows that a gate can be won and what every attack looks like, not how hard it is. Pictures are in `run/gateworlds-b1/screenshots/`; in the log, look for `gateworlds` lines: `RESULT WON`, `left for now` (no blow counts on that creature), `lowest N fps`. Pack guests are not in this game, so their stand-ins fight.

## How it is saved
`GateRoll.Roll.pack()`: bits 0 to 10 as before, bits 11 to 16 the gate's number (e1 = 1 to s8 = 48, 0 = one of the four old environments), bit 17 the arrangement. Gates found before this version read as 0 and stay what they were. A saved gate whose class is missing falls back to its old environment. **Never change a gate's id.**

A new gate takes none of the places of the seven nearest gates of its rank. A rank with fewer than four gates of its own still rolls the old environments too (1 built: 1 in 4 is new; 2: half; 3: three in four).

## Notes for each fight: `StageMap`, never `WeakHashMap`
What a gate keeps for a fight in progress belongs in `new StageMap<GateStage, ...>()`. A `WeakHashMap` whose value knows its stage never lets go of it, so every gate ever cleared stayed in memory (found 2026-12-26 in many gates and in floors 2, 5, 8 and 15 to 19). The shared base forgets a finished fight when the next one begins; the self-test checks it ("no finished gate is kept in memory").
