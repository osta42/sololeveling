# The Toll Pit

Built 2027-01-01 in `campaign/` (`places/TollPit*.java`). Chapter 1, scenes 7 to 10. Every choice here is Claude's until the owner changes it. `/campaign build pit` puts it on the land of seed 3220; on a flat world it lays its own ground first.

**Where:** middle at x -30250, z -3496, floor at y 50 (the rise there is bare grey rock, y 84 to 120, steep on the south and west). The hole is about 95 wide; the floor lies 35 under the gate and up to 70 under the high ground in the north-east.

**What happened here.** Threescore cut its roofs here for generations, one bench after the other. Ruddock put a gate on the road, a cage in the wall and a counting house over the water. The old workings above the top bench stand empty; the new ones go down.

**First look.** From the gate, straight north: five benches of lamps, the fall in the sheer north-west wall, the black water, the counting house on its stilts, and through the middle of it all the **Long Crane**, which is also what one sees of the Pit from the plain.

## Plan
Heights count from the floor (0). North is up; the gate is in the south.

```
                    N
        old workings, sheer, up to 70
      ______________________________________
     |  28  top bench, no road: quiet, cover |
     |   ____bunks (21)_______________       |
  C==|==| fall   R2 21>14 ->         |       |     C  Long Crane: foot, tower, bridge, mast
  cr |  |   \  _______________  shed |       |     R  ramps of the cart road
  foot  | R3 | M    counting  | (14) |  hall |
     |  | 28 | black  house   |  R1  |  ....D|...> D  drain: hollow in the east
     |  | >21| water___(4)____|14>7  | stage |
     |  |    R0  yard (0)     | cage |  (24) |
     |  | 7>0|  Ruddock       | (7)  |       |
     |  |     \_______________|      |       |
     |   \      Weigher (7)         /        |
     |    \__________ 14 __________/         |
      \   R4 35>28  <-  \_ 21 _/            /
       \______________[GATE]____[rim 35]___/
                        \__ road to the plain
```

## Three ways in
| | How it goes | Feels like |
|---|---|---|
| **The front road** (`pit.gate`) | Gate with a loft over it, then one cart road that winds down once round the whole pit, clockwise: S, W, N, E, S, W. About 260 steps, every guard on it | A fight, longer with each bench |
| **The drain** (`pit.drain`) | Rain gathers in the hollow east of the pit. A narrow cutting with steps down from the grass, a broken grate, steps, a settling hall with still water, steps under the benches, a landing with a stair up into the sorting shed, then water to the chin, a short dive, and out into the black pool. A ladder leads up to the counting house porch | Dark, water, alone. No guard |
| **The crane** (`pit.crane`) | Steps up the steep west side, a ladder up the wheel tower, a bridge of 32 blocks over the benches, then 50 blocks down the mast with four landings. Or jump: the water is 7 deep | A climb, and the best view |

**Workers' steps** (two wide, steep) cut the road short: top bench to 21 in the east, 21 to 14 in the south, 14 to 7 above the Weigher.

## The whistle
- `pit.guard.1` to `.16`, eight pairs (1 and 2, 3 and 4 ...). **Every second pair stands empty, and at the whistle all move on by one pair** (`FOES.md`). The round goes down by the road and up by the workers' steps: gate, west bench (21), shed and cage, yard, Weigher's bench, south bench (21), top bench in the east, top bench in the south-east, gate. Keep the number of pairs even, or two neighbours stand at once.
- `pit.hide.1` to `.20`: places behind a stack or a cart, at least one on the bench of every post. A crouching hunter there is out of every guard's sight at one watch or at both (tested with the sight in `FOES.md`).
- `pit.overseer`: a boarded stage high in the east, seen from everywhere, and seeing everything.

## Spots beyond the agreed names
`pit.crane.top` (end of the bridge, the view), `pit.cage.door` (before the bars; `pit.cage` is inside), `pit.hide.*`, `pit.hand.1` to `.22` (where the twenty-two stand at work: ten in the sorting shed).
`TollPit.openCage(level)` takes the bars out of Marrit's cage; building again puts them back.

## Ruddock's floor
17 by 17 of level slate between two trestles, 10 blocks free over it. Six loads of slate hang over `pit.slate.1` to `.6`, from beams at 16. `pit.wake` is at the foot of the eastern trestle.

## The Weigher's ground
About 29 by 16 blocks of level stone on the bench at 7, one drop of 7 along its north side.

## The way out for the freed
From the shed (`pit.shed`) south along the bench and into a **side drain** in its east wall, where the rain of the bench ran in; it meets the steps up to `pit.drain`. 51 blocks. It is there because captives look for a way only 16 blocks far, and the stair behind the stacks leads away from where they want to go. A hunter can use it too.

## To find
- The drainkeeper's corner in the settling hall: a chest, a candle that somebody still lights.
- Behind the falling water, at the level of the pool: a dry hollow with a chest. Nobody in the Pit knows it.
- The chest in the counting house.

## How it is made
Everything is drawn into an array first and written once, so a second build changes nothing. The height of the land is kept with the world at the first build (`hunter_campaign_pit`). Every cut face is backed with rock, so caves and water behind it stay shut. The water of the pool has a swamp's colour (the biome of the pool alone is changed); all else is blocks.

## Tests
`bash hollowcrown/tools/test-game.sh :campaign:runFieldServer -Pfield=pit`: on a flat field and on a copy of the real rise. Second build equal; nothing runs or falls in six seconds; all spots free; Ruddock's floor; the front road and the way from the shed out through the drain by the game's own path finding; all three ways block by block; nobody can get stuck anywhere, however they fell; the hiding places; light; and what the foes ask of the ground, with a captive's own body: every guard's way to the other post of his pair and to the next pair, looking again every three blocks as the foes do; the ten freed from the shed to the drain; the Weigher's ground.
Pictures: `:campaign:runViewsClient -Pviews=pit`, and with `-Pdir=land` on the real land (`TollPitShots.java` says how). The land run builds with the command itself and, when the pictures are done, asks all the questions above of the pit on the real land (only not the second build).
