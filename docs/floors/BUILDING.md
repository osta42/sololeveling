# Building a floor of the descent

The base is on branch `claude/floor-plans`. A floor is found by its number, so its session writes only its own files and never a shared one. Read `FloorSample.java` first: a whole floor in 230 lines. NN is the floor's number in two digits.

| File | What it holds |
|---|---|
| `src/main/java/com/sololeveling/FloorNN.java` | `extends FloorPlan`: room, blocks, shapes, the fight. No-argument constructor calling `super(NN)` |
| `src/main/java/com/sololeveling/FloorNN*.java` | more classes if it gets long (creatures, shapes) |
| `src/main/java/com/sololeveling/client/FloorNNArt.java` | `extends FloorArt`: how shapes move, fog, light |
| `src/main/resources/assets/floorNN/lang/en_us.json` | its words: `entity.solo_leveling.fNN_name`, and `floorNN.key` for `stage.say("key")` |
| `src/main/resources/assets/floorNN/sounds.json`, `sounds/` | its own sounds, only if you make them; else use the game's with pitch and volume |

If the base lacks something, or has a fault, do not change it: write to the session that started you, with what you need.

## Places
Counted from the floor's middle: x east, z south, y 0 at hunters' feet, floor blocks at y -1. The lift is at `entry()` at the south end; keep a circle of radius 3.3, 6 high, free there. Room: at most 120 to each side, 60 down, 190 up.

## Blocks: `build(FloorCanvas c)`
- `c.set(x, y, z, block or state or material)`, `fill`, `put` (only where empty), `air`, `clear`. Materials of the built halls are in `Sculpt`: `DEEP`, `DTILE`, `BLACK`, `TUFF`, `PALE`, `OAK`, `SPRUCE`, `RED` (runner), `OLDBRASS`, `BRASS`, `GOLD`, `CANDLE` and more; they bring their own wear. `Halls.state` shows which block each becomes.
- `WALL` is an unseen barrier (under a drawn thing that must not be walked through), `UNSEEN` an unseen light.
- `FloorBlocks.BLACK_ICE.get()`, `CLEAR_ICE.get()` (pale blue) and `PALE_ICE.get()` (milky): frameless, not slippery, never melt. The game's own glass shows a frame on every block, so a wide sheet of it looks like a grid.
- `Sculpt.hash(x, y, z)` for chance. No `Random`, no clock: it is built twice in the test and must come out the same.
- Laid in slices during the ride. Nothing in it can be broken. Hollow behind what is seen.
- To change blocks during a fight use `stage.level.setBlock(...)`, and put them back in `begin`: the place may be kept for the next fight.

## Shapes: `shape(String name, SculptProps s)`
- Units are 1/16 block; feet at y 0, facing south (+z). Bones: `s.bone(name, parent, pivot)`, then what belongs to it: `box`, `limb`, `bar`, `disc`, `ring`, `tube`, `shard`, `gear`. Look at `SculptBodies` (the bosses), `SculptHalls` (`statue`, `jar`, `bed`) and `SculptProps`.
- For the halls' fittings make one shape named `hall`: call `s.blocksAt(0, 0, 0, 0)` first to count in blocks. Put it with `stage.prop("hall", 0, 0, 0, 0, 0)`. One entity with many bones is far cheaper than many entities. Things that move alone or are used get their own shape.
- A shape other than `hall` that reaches more than 24 blocks from its place: say so in `reach(shape)`, or it vanishes at the edge of the screen.
- List every shape in `shapes()`. At most 24,000 boxes in all; a common creature 60 to 200, an elite up to 500.
- Avoid the plain cube look: taper, tilt, layer cloth, vary thickness, break outlines. Never two faces in the same plane.

## Creatures: `extends FloorMob`
- Register in `register()`: `watcher = FloorMob.type(NN, "watcher", Watcher::new, wide, high)`; numbers in `attributes(event)`: `FloorMob.stats(health, damage, speed)`, multiples as in the plan.
- `fight(level, hunter, distance)`: awake and free: `stalk(hunter, near, speed)`, and when `gap <= 0` begin an attack with `act(NUMBER)`, numbers from `FIRST`. `attack(level, act)`: played each tick, `age` counts; end with `done(ticks until the next)`.
- Blows: `swing(reach, arc, power)` (can be parried; `parried(player)` then tells you), `mark(x, y, z, radius, ticks, power, colour, then)` (warned on the floor, cannot be parried), `patch(...)` (ground that burns), `burnt(player, power)`, `lunge(speed, up)`. `power` multiplies its damage. A heavy attack warns 20 ticks at least, any other 12.
- Asleep until its group wakes (`stage.wake(n)`), a hunter comes within `senses()`, or it is struck, which wakes the whole group. `form(n)` for phases; `waking()`, `dying()` for how long those are played; `flag(bit, on)` for what its art must know.
- An elite passes a colour for its bar: `super(type, level, BossEvent.BossBarColor.RED)`.

## The fight
If the plan reshapes its family's twist: `ownTwist()` true, do your own in `tick`, and put `floorNN.twist` (name) and `floorNN.twist.desc` (one line) in your language file for the menu. The general twist is then not laid on this floor.

`begin(stage)`: things with `stage.prop`, creatures with `stage.add(group, type, x, y, z, yaw)`. Everything counts from the start, asleep or not. For ones who come later: `stage.owe(n)`, then `stage.paid()` as each is added. `tick(stage)` each tick: `stage.past(z)`, `near`, `down(group)`, `progress()`, `after(ticks, ...)`, `memory`. The room's own blows: `stage.hurt(player or creature, share of full health)`, at most 0.25 for a hunter, always warned. `won(stage)`: the machines run down, the light changes. Falls below `fallBelow()` are handled; `fell(stage, player)` tells you of one.

## Art: `FloorNNArt`
`pose(FloorMob ...)` and `pose(FloorProp ...)`: turn bones by time with `ramp`, `hold`, `sin`. Give every state its look: asleep, waking, resting, walking, each attack with its warning, staggered (`REEL`), dying. `fog()`, `fogNear()`, `fogFar()`, `light(...)`.

## Before you say it is done
1. `bash tools/floor-compile.sh`: it waits its turn, since many floor sessions share this PC. Never start gradle any other way.
2. Give `views()`: the lift door, the great thing, the moment, each creature in each attack, a high view. The lead takes the pictures and fights the floor in batches: `runDeepClient -Ponly=fNN`.
3. The self-test checks by itself (`FloorCheck`): same blocks twice, inside its room, at most 250,000, the lift's place free, the heart and every creature within walking reach, nobody in a wall, no empty shape, and that the floor is won when all are down.
4. Commit your files by name, push your branch, say what you could not check.
