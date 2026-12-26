# Gate b6: The Walking Hill
Rank B. Lord: the Goad. 128 x 134 x 118 blocks. Planned 2026-12-26. Drawing: `b6-walking-hill.svg` / `.png`. The look is that of `docs/shots/gates/worlds/b6-walking-hill.png`, drawn by `tools/GateConceptB6.java`. Every choice here is Claude's default, for the owner to change.

**How to read the numbers.** Places are (x, y, z) from the middle: x grows east, z grows south, y 0 is where feet are on the back. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. "Share" is what a blow is given as in the code (`power(share)`).

## 0. What was built, and where it differs (2026-12-26)
**Built whole:** both arrangements, the walk, the four spurs and the hand, three creatures and the Farrier, the Goad with all his attacks, purge, hunt and hold, darkness and double elites, the red gate, the ending, the splinter, the stone, the tune, 27 views. **It has not run in a game yet.** Checked without one: the base's own `FloorCheck` over both arrangements and all three clears (no fault; about 47,000 blocks; 11,131 boxes), the way on foot to every creature, every shape in its poses, and the views, drawn with the gate's own art, light and sky.

Where it differs from the first plan (the text below agrees with this):
- **The Flinch** has its strips 32 degrees apart, so that there is room to stand between two of them near him. The bursts run out at 1.5 blocks a tick; the single long one at 2.6.
- **The Haul** is shown for 34 ticks; the stones roll at 0.75 blocks a tick. In the second half a second set comes from the other side.
- **A boulder breaks on a spur** that is still in, on the hawthorn and on anything a hunter has built.
- **Before he shows himself** the spurs do not give. They sit as fast as he does.
- **The hand** needs him on the shoulders. In a hunt it waits until he comes back there.
- **Whoever falls on to the round of its side,** where there is no way up, is set back like any other who falls.
- **In the ending** the head comes round over its right shoulder, looks at the hunters where the fight was, and stays turned to them as it lies down. The lids shut at 316.
- **The giant's body, the land and the far hills are carved shapes,** since they move. Everything a hunter can stand on is real blocks.

**Strength and loot** (owner, 2026-12-26: never above the Citadel). Everything here is put down by the base, which holds it to the ceiling of rank B: 23,100 health for one hunter. Nothing raises health or attack afterwards. What the splinter and the chest give is `GateSpoils`' business.

Only a game can show: whether the steps are felt without troubling anybody (sound from the side the foot comes down on, half a degree of rocking); whether the land below stays drawn at every view distance and with shaders; the hand closing on him, on a slow line too; whether four spurs are too quick for a party of four; whether the tune stays in step with the feet.

## 1. In one paragraph
A cool morning, high over fields and rivers. The hill under your feet has standing stones for a spine, two empty crofts, an orchard, and baskets as big as barns at its sides. Then the ground takes a step. It is the back of a giant that has walked for an age. In the nape of its neck sits the one who drives it: the Goad, who has been there so long that he has grown in. **The giant is never the enemy.** The hunters pull out the spurs he has driven into it, and it reaches back over its own shoulder to help. When he is gone it takes two more steps, looks round to see who was so kind, sits down in the evening, and sleeps.

## 2. The place
The back is 116 long and 28 to 90 wide. Around it is nothing but air and, 46 below, the land going by.

| Mark | Area | Where | Feet at y | Purpose |
|---|---|---|---|---|
| A | The Hips | x -12..12, z 44..58 | 5 | Way in, `entry()` (0, 5, 52). Safe. The whole back and the great head are seen from here |
| B | The Crofts | west, z 10..40 | 0 | Two crofts, a ruin, a sheepfold, a garden. Group 1 in arrangement 0 |
| C | The Orchard | east, z 10..40 | 0 | Seven standing stones, a rain pond, bees. Group 1 in arrangement 1 |
| D | The Spine | x -1..2, z -4..38 | - | Knobs of bone and moss with a dry wall between; one gap, z 12..17 |
| E | The Flank | the other side, z -8..11 | 0 | Group 2 |
| F | The Pannier | x 38..50 (or west), z 4..20 | 0 | Side way: the Farrier; in a red gate a guest |
| G | The Girth | z -10..-8 | 0 | The strap across the back; its buckle is the gate, 7 wide |
| H | **The Shoulders** | round (0, -28), radius 19 | 0 | The Lord's ground, a hawthorn on it, four spurs in it |

`heart()` and `chest()` (0, 0, -24). `anchor()` beside the hawthorn, (-5, 0, -27). `lordReach()` 13. `fallBelow()` -8.

- **From the entrance.** *Near:* steps down between low walls. *The fight:* the spine leading north to the girth and the shoulders. *Far:* the head, forty high, trees for hair; now and then it turns and an amber eye is seen. *Below and round:* the land, which moves.
- **Edges.** The back rounds off for three blocks and is gone. Falling costs a tenth of a hunter's health and sets them back. Nobody is thrown over by the hill itself.

### The two arrangements
| | 0: By the crofts | 1: By the orchard |
|---|---|---|
| Way | A, west side, gap, east side, G | A, east side, gap, west side, G |
| Closed by brambles | East at z 39, west at z 9 | West at z 39, east at z 9 |
| Side way | East pannier | West pannier |
| The thing to find | West flank, behind the brambles | East flank |

## 3. The steps
The feeling of walking is made of everything except the hunter, who is never moved.
1. **The land goes by.** Twelve strips of country, 480 blocks round, pass from north to south at 4 blocks a second: fields, hedges, woods, a river, villages, hills whose tops are level with the hunter.
2. **Every two seconds a foot comes down.** Four limbs, one after another, drawn with knees and elbows, each foot planted on the moving land and carried back with it. When one lands: a thud from that side, the land dips by 0.4 of a block and rocks by half a degree, and so does the sky; the head nods; dust goes up; petals and leaves fall where hunters stand.
3. **Nobody is thrown.** No push, no camera shake, no slowed feet. Whoever is sensitive to motion sees half a degree and nothing more.

## 4. Freeing the giant
1. **Four spurs,** barbed iron as tall as a hunter, stand in its shoulders at (±11, -21) and (±12, -36). A chain goes from each to his seat.
2. **Four blows pull one out** (anyone, any weapon; or four pulls by hand). The chain whips back: he **reels, open for 60 ticks** (a third more damage).
3. **Both on one side out:** that arm is free. The giant's hand comes up over its shoulder and closes on him, lifts him, shakes him, drops him: 8% of his health and **90 ticks open**. Hunters under the hand are not hurt.
4. **He drives them in again** after 25 seconds: 40 ticks of warning, a violet ring round each hole. Never while the hand has him.
5. It is the giant that hurts him, and only him. **Nothing of the giant can harm a hunter, and hunters cannot harm it.**

## 5. Drawing
[b6-walking-hill.svg](b6-walking-hill.svg): both arrangements on a 10-block grid, a section with the limbs, the attacks.

## 6. Materials, light and sky
| Part | Blocks |
|---|---|
| Ground | `grass_block`, `moss_block`, `dirt_path`, `coarse_dirt`; under it `stone`, `andesite`, `tuff`, `mossy_cobblestone` |
| Spine | `calcite`, `diorite`, `tuff`, `moss_block` |
| Crofts | `cobblestone`, `mossy_cobblestone`, `spruce_planks`, turf roofs, `spruce_door`, `barrel`, `hay_block`, `composter` |
| Trees | `dark_oak_log`, `oak_leaves`, `azalea_leaves`, `flowering_azalea_leaves`, all leaning south |
| Harness | `brown_terracotta`, `brown_wool`, `dark_oak_planks`, `waxed_cut_copper` |
| Panniers | `bamboo_mosaic`, `stripped_bamboo_block`, `spruce_log`, `oak_planks`, wool, barrels |

- **Accent: moss green, `#8fbf5a`. Warnings: violet, `#c83cff`.** Nothing else here is violet.
- **Sky:** pale gold low, clear blue above, long clouds, the sun in the east. Mist lies in the land. The ending goes to gold and the first stars.
- **Red gate:** a sick red dawn. **Darkness:** walking through a cloud; lanterns are what there is.

## 7. Carved models
| Shape | What |
|---|---|
| `hall` | the land, four limbs, neck, head with moving eyes and ears, reins, birds |
| `spur`, `buckle`, `stone` (a boulder), `splinter`, `goad` (what is left of him) | things |
| `burr`, `gadfly`, `hobbler`, `farrier`, `lord` | who is here |

## 8. Creatures
Three kinds and an elite, 18 for one hunter. **All of them live on a beast that may not rest.** Never more than 6 awake for one hunter.

### Burr (0.6). Job: rush
A hooked seed the size of a sheep, with a mouth across it. Rolls.

| Attack | Warning | Reach | Share | Answer | Parry | Wound |
|---|---|---|---|---|---|---|
| Roll | Winds up, violet strip, 15 ticks | 8 long, 1.2 wide | 0.7 | Leave the strip. **Parry: on its back, 45 ticks** | Yes | - |
| Snap | Opens wide, 10 ticks | 2.2, 90 degrees | 0.6 | Step back | Yes | Bleed |

### Gadfly (0.7). Job: fly and stab
As long as an arm, green glass eyes, a steel needle. It hums before it stabs.

| Attack | Warning | Reach | Share | Answer | Parry | Wound |
|---|---|---|---|---|---|---|
| Stab | Hangs still, hum rises, 17 ticks | 9 long, 1.2 wide | 0.7 | Leave the strip: **it sticks in the turf, 40 ticks**. Parry: the same | Yes | Venom |

### Hobbler (2.2). Job: hold
A sack of straw in a horse's collar, chained at its own ankles, with a maul.

| Attack | Warning | Reach | Share | Answer | Parry | Wound |
|---|---|---|---|---|---|---|
| Maul | Over the shoulder, 17 ticks | 3.4, 110 degrees | 1.1 | Parry, or behind it | Yes | Dent |
| Hobble | Swings a chain low, 20 ticks | 9 long, 1.4 wide | 0.4, feet held 30 ticks | Leave the strip. **Parry: it trips itself, 50 ticks** | Yes | - |

**How they work together.** A Gadfly near a hunter whose feet are held stabs at once.

### The Farrier (elite, 5.0). In the pannier
3.9 tall, an anvil for a breastplate, a horseshoe for a head. It made the spurs.

| Attack | Warning | Reach | Share | Answer | Parry | Wound |
|---|---|---|---|---|---|---|
| Hammer | 16 ticks | 4.2, 130 degrees | 1.2 | Parry: **open 40** | Yes | Dent |
| Nails | Draws five from its back, fan on the ground, 22 ticks | 11, 60 degrees | 0.8 | Leave the fan, or come close beside it | No | Bleed |
| Stamp | Lifts a shod foot, 20 ticks | ring 3.2 | 1.2 | Leave the ring | No | - |
| Tongs | Opens them, strip, 18 ticks | 4.6 | 0.4, holds, throws inward | Parry; a friend's blow | Yes | - |

## 9. The Goad
- **Look.** 6 tall. Wine-red leather coat, an ox yoke across his shoulders with empty bows, a bridle with nobody in it for a head, a bone plume. Six roots where legs were. A goad 9 blocks long; reins in the other hand.
- **Numbers.** `GateLord.lord(Rank.B, 1.5, 0.27)`, two phases (three in a red gate), held by the base to rank B's ceiling: 23,100 health for one hunter. Nothing raises it.
- **First half: grown in.** He sits in the nape, (0, 0, -43), and does not move. His reach is what he fights with.
- **Second half: torn loose.** His roots pull out (60 ticks) and he walks. The reins are gone: the giant holds its head up from now on.

| Attack | Warning | Reach | Share | Answer | Parry | Opening |
|---|---|---|---|---|---|---|
| **Prick** | Goad drawn back, strip, 16; again 14 later | 11 long, 1.4 wide | 0.9, 0.9 | Parry either, leave the strip | Yes | 34 |
| **Lash** | Rein laid out behind, 18 | 8.5, 170 degrees | 0.8, Bleed | Parry, step out | Yes | 30 |
| **Flinch** | Goad raised in both hands, 24, driven into the giant | five strips (seven all round once loose), 22 long, the turf bursts outward along them | 1.0 | Stand between two strips | No | The goad sticks, **44** |
| **Haul** | Leans on the reins, 34; the hill leans | three boulders roll across along warned strips | 0.9 | Leave the strips, or stand behind tree or spur; **they hit him too: open 50** | No | 24 |
| **Rein in** | Whirls the rein, strip, 20 | 13 long, 1.2 wide; pulls to him, then a ring round him, 16 ticks | 0.4, then 1.0 | Leave the strip, parry; out of the ring | First yes | 30 if it misses |
| **Charge** (loose) | Goad lowered, strip, 24 | 17 long, 2.2 wide | 1.2 | Leave the strip: **led into tree or stone he sticks, 70** | Yes | 20 |
| **All the spurs** (red, last phase) | Three Flinches, each turned from the last | all round | 0.9 | Move with the gaps | No | 60 |

- **Far away hunters.** Whoever stands off gets one long Flinch straight at them, 40 long.
- **For a party.** One pulls spurs while the others hold his eye. The rein is for one; the ring after it for all who came to help.
- **Death.** The leather comes down empty. The roots dry up. The goad is left standing in the turf.

## 10. The fight, clear by clear
- **Purge.** Two groups and the side way (not needed), then the buckle opens. He pushes up out of the nape when a hunter is within 13 of the heart.
- **Hunt.** Loose from the start and walking the whole back. The gate stands open. At half he goes back to the shoulders and stays, as long as somebody will meet him there. Spurs work whenever he is on the shoulders.
- **Hold.** Round the hawthorn. What the hunters keep safe is the only thing on the giant that it planted itself. Waves come up over the flanks. Then he comes.

| Wave | 1 | 2 | 3 | 4 | 5 | 6 and on |
|---|---|---|---|---|---|---|
| Who | BBB | GGB | HBB | GGBB | HGGB | HHGBB |

- **Twists.** Darkness: section 6. Double elites: a second Farrier at the end of group 2. No healing, time limit: the base's.
- **Red gate.** `cataclysm:kobolediator` waits in the pannier; without its mod, the Farrier.

## 11. Music
A walking song on `note_block.flute` over `note_block.banjo` and a slow drum, one bar to a step, so that the tune and the feet are one thing. With the Lord a second drum and a harder bass. In the ending it slows down with the giant.

## 12. The ending, 360 ticks: it sits down
| Tick | What |
|---|---|
| 0 | He falls. Every chain drops. The tune stops |
| 0 to 110 | Slower and slower. Two last steps. The land stands still |
| 60 to 120 | The great head comes round over its shoulder. An amber eye as wide as a door looks at the hunters, and blinks twice |
| 60 on | Morning goes over into a golden evening |
| 160 to 260 | It sits down: the land comes up to meet the edge of the back, gently, with one long sound and dust far below |
| 270 | Birds come down. The tune once more, slow |
| 290 | It lays its head down and shuts its eyes. First stars |
| 360 | The chest |

## 13. The thing to find
On the flank nobody needs to visit, a splinter of the harness as long as an arm sits in the turf, and the ground round it is sore. Pull three times. It comes out; the whole hill sighs, and the head turns to look: `stage.find(hunter)`.

## 14. Its stone in the world
`mossy_cobblestone`, `moss_block`, `stripped_dark_oak_log`. Every few seconds a far thud. Leaks petals.

## 15. Limits
About 47,000 of 160,000 blocks, about 11,100 of 24,000 boxes. No jump is needed anywhere. The ground may be dug, but not the girth, the panniers or the shoulders.
