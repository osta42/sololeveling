# Gate c3: The Siege of Nowhere
Rank C. One castle wall, 94 blocks long and 13 high, with a gatehouse of 25, and nothing behind it. Lord: the pack's **Possessed Paladin**, called here **The Last Besieger**; where the pack is missing, **The Ram**. Planned 2026-12-26. Drawing: [c3-siege-of-nowhere.svg](c3-siege-of-nowhere.svg) ([picture](c3-siege-of-nowhere.png)). Look: `docs/shots/gates/worlds/c3-siege-of-nowhere.png`. Everything here is Claude's default, for the owner to change (section 14).

**How to read the numbers.** Places are (x, z) or (x, y, z) from the middle of the yard's north edge: x east, z south, y 0 is the grass. The enemy is in the north. 20 ticks are one second. Health "1.0" is an ordinary monster of the gate's level. Power is the share given to `power(...)`.

## 1. In one paragraph
A paved road comes out of nothing, crosses a piece of grass, and runs up to the greatest gate you have ever seen. There is a wall to both sides of it, as high as six men, with towers, stairs, oil and lamps. It guards the grass. There is no castle, no town, no far side: behind you the road stops at an edge. Every night an army comes over the moor and attacks it, and every night the wall holds. Those who held it left long ago. They left a fire burning and a chair beside it, so the army believes that somebody is still at home. The men who carried the ladders are long gone too. **What they carried comes on by itself.** When the last of them falls, the horn sounds once more, and nobody comes. The sun rises through the open gate.

## 2. The idea to play: hold the wall
| | |
|---|---|
| **Everything that lies about gets up** | A ladder on the grass, a shield left standing, a basket of earth. They are the enemy, asleep |
| **Ladders** | In a fight, ladders come up against the outside. A horn, a knock, and two iron hooks sit on the battlements. **Strike the head of the ladder: it goes over backwards with whoever is on it.** Whoever is not thrown down comes over |
| **Oil** | Two cauldrons hang over the yard, left and right of the gate, each with a rope to the ground. **Strike the rope, and a second later it pours.** Everything in the ring burns, the Lord too: he is slowed for 3 seconds. A third cauldron stands in the room over the gate, for the ram |
| **The lee of the wall** | The grass is full of old arrows, except close behind the wall, where none ever fell. When the volley comes, that is where to stand |

## 3. The place
| | Part | Where | What |
|---|---|---|---|
| A | **The road and the yard** | x -50 to 50, z 1 to 47 | Grass, 600 old arrows, three empty tents, a cabbage bed, a well, the watch fire (-7, 24) and its chair. **The Lord's ground**: heart and chest (0, 0, 18). Hunters arrive on the road at (0, 0, 40) |
| B | **The wall** | z -7 to 0, x -47 to 47 | Walk at y 13, 7 wide and 9 where boards widen it. Battlements outside, a rail inside. Its ends are broken off |
| C | **The gatehouse** | x -10 to 10, z -11 to 3 | 25 high. Passage 7 wide, 10 high. The walk goes through the room over the passage |
| D | **Two round bastions** | x ±39, z -4 | Radius 8, open on top, level with the walk |
| E | **The moor** | z -12 to -70 | A ditch with a causeway, stakes, two siege towers, the ram, and the host: four hundred helmets in rows, with torches |

- **First look.** *Near:* the road, the fire, the empty chair. *The fight:* the gate. *Far:* two siege towers and a red sky look over the wall. **The great thing is the gate.** The second sight is from the wall: the whole host, standing still, at night.
- **Edges.** The ground is a piece torn out of somewhere. Its rim is ragged; lower than -12 is a fall: a tenth of the health, and back.
- **Nobody goes out to them.** Whoever crosses z -30 is shot at: a ring, and an arrow in it, every second.

### The two arrangements
| | 0, "West stair" | 1, "East stair" |
|---|---|---|
| Way up | Stone stair x -32 to -20 | The mirror of it |
| Tents and cabbages | East | West |
| Where the wall breaks | East, x 19 to 29 | West |
| Siege tower that docks | West, x -15 | East |

## 4. Materials, light, sky
| Part | Blocks |
|---|---|
| Wall | `stone_bricks`, `cracked_stone_bricks`, `andesite`, `cobblestone`; darker foot `deepslate_bricks`, `tuff_bricks` |
| Trim | `polished_andesite`, `stone_brick_slab`, `stone_brick_wall` |
| Timber | `spruce_planks`, `stripped_spruce_log`, `spruce_fence`, `spruce_slab` |
| Yard | `grass_block`, `coarse_dirt`, `moss_block`; road `gravel`, `cobblestone`, `stone_bricks` |
| Moor | `podzol`, `mud`, `coarse_dirt`, `packed_mud` |

Carved: gates, ladders, towers, ram, cauldrons, arrows, flags, the host, the fire, the chair.
**Accent: siege fire, `#ff8a3c`.** Everything else is moonlit blue. **Warnings are pale blue, `#8cf0ff`:** on this side of the wall fire means light, so a warning must not be orange. **Fog** dark violet, near 60, far 230. **Red gate:** the moon is red.

| Mood | Sky |
|---|---|
| 0 Night | Moon in the north-west, orange along the north horizon |
| 1 Assault | The orange stands higher |
| 2 Breach | Red half way up, smoke banks |
| 3 Silence | The orange goes out. Only the moon |
| 4 Dawn | Grey, rose, gold. The sun comes up in the north, in line with the gate |

## 5. Creatures
Three kinds, fifteen in all. **None of them has a body.** Asleep they are things.

### Rung (6)
A folding ladder that walks on its own two halves like a pair of compasses; two iron hooks at the top, an empty kettle hat hung between them. 1.0 x 2.7. Health 0.75, damage 0.85, speed 0.30. **Its job: climb and leap.** It strides round you and comes from above.

| Attack | Warning | Blow | Power | Answer | Way back |
|---|---|---|---|---|---|
| **Hooks.** A leap of up to 6 blocks, both hooks down | 14: folds shut, crouches | Along its line, 1.0 wide | 0.7 + Bleed | Parry: open 40 | 18 |
| **Clap.** Its halves shut like shears | 12 | Reach 2.6 | 0.5 | Parry: open 26 | 16 |
| **Timber.** Falls its full length | 22: stands straight up, a lane | Lane 4.4 long, 1.3 wide | 1.2 | No parry; step aside | Lies there 32: open |

### Pavise (5)
A shield as high as a hunter, painted with arms nobody remembers, on two boots, with a crossbow over its top. 1.5 x 2.4. Health 1.7, damage 1.0, speed 0.21. **Its job: guard and shoot.** From the front it takes a quarter of a blow, unless it is open or bashing.

| Attack | Warning | Blow | Power | Answer | Way back |
|---|---|---|---|---|---|
| **Bolt** | 24: the crossbow is wound, a line on the ground, still for the last 8 | Line 18 long, 0.8 wide | 0.9 | Step out of the line, or stand behind another Pavise: it stops the bolt and is open 30 | 24 |
| **Bash** | 14: leans back | Reach 3, throws 4 | 0.8 + Dent | Parry: falls on its back, open 50 | 18 |

### Sapper (4)
A basket of earth that digs. Two mattocks, a tin hat, a candle on the hat. 1.2 x 1.5. Health 1.1, damage 1.0, speed 0.25. **Its job: burrow and burst.**

| Attack | Warning | Blow | Power | Answer | Way back |
|---|---|---|---|---|---|
| **Mine.** Goes under the grass, a line of turned earth runs to you, stops | 20 where it stops | Ring of 2.0, throws 3 up | 1.1 | Leave the ring. Stand on stone: it cannot dig there | Stuck to the waist 30: open |
| **Fire pot** | 20 | Ring of 1.6, 5 to 15 away; burns 3 seconds | 0.7 | Move | 18 |
| **Mattock.** Left, right | 12, then 8 | Reach 2.6 | 0.5 each | Parry either: open 30 | 16 |

**Awake together:** at most six for one hunter. Two attack at the same time, and one more for each further hunter.

## 6. Purge, hunt, hold
**Purge.** Group 1 in the yard, 7: 2 Rung, 2 Pavise, 3 Sapper. Group 2 on the wall, 8: 4 Rung, 3 Pavise, 1 Sapper. When two of group 2 are down, two ladders come up, each with one Rung that pays nothing: here ladders are learned.
**The moment.** All fifteen are down. Silence. Then, from outside, one horn. The ram comes over the causeway and knocks: the leaves of the gate jump in their hinges, dust falls. It knocks until the hunters stand in the yard. At the last blow both leaves fly in, the ram draws back, smoke rolls in with the light of the camp, and **he walks through it.**
**The oil over the gate** may be poured on the ram while it knocks. It burns. He then opens the gate himself.
**Hunt.** Nine: group 1 has 2 Rung, 1 Pavise, 2 Sapper; group 2 has 2 Rung, 2 Pavise. The gate is open from the start and he comes in from the causeway.
**Hold.** The **watch fire** at (-7, 0, 24). As long as it burns somebody is at home. Five waves:

| Wave | Who | From where |
|---|---|---|
| 1 | 4 Rung | Two ladders beside the stair |
| 2 | 3 Sapper, 2 Rung | Under the grass at the edges; one ladder |
| 3 | 3 Pavise, 2 Rung | The siege tower docks, its bridge falls on the battlements |
| 4 | 3 Sapper, 3 Rung; the ram begins to knock | All ladders |
| 5 | 3 Pavise, 3 Rung, 1 Sapper | Through the gate. If the ram was burnt: over the wall, by ladder and tower |

A climber thrown down with its ladder is dead, and counts. Then he comes.
**Twists:** the base's own.

## 7. The Last Besieger (`legendary_monsters:posessed_paladin`)
His body, his moves and his second shape are his own mod's: a sword, a shield, daggers, a trident, a leap. **What was read in his mod (2.2.4):** he cannot be hurt by anyone more than 4 blocks above or below him; he walks slowly and leaps; he heals when he has no one to fight; he has a parry; his second shape comes by itself. So the fight is **in the yard, on one level**, and nobody can shoot him from the wall.

What the gate adds, by his health:

| Phase | The place | Answer |
|---|---|---|
| **1, from full to half: the gate** | Every 24 seconds one ladder, with one Rung that pays nothing. At most one such creature alive for one hunter, and one more for each further hunter | Oil. He walks slowly: draw him into the ring and strike the rope. 4% of his health, 3 seconds slowed, 5 burning. A cauldron is hot again after 40 seconds |
| **Half: the wall** | Sparks run along the foot of the wall for 3 seconds: they have dug under it. **A piece ten blocks wide goes up** and leaves a gap full of rubble; through it one sees the moor on fire | Keep off the ring |
| **2, from half: the volley** | The horn; 2 seconds later arrows, in a band that walks from north to south over the yard, 5 to 9 rings. Every 15 seconds. The ladders go on, and Rungs come through the gap | Stand close behind the wall (z under 7), or read the rings. 0.7 of an ordinary blow each |
| **3, only in a red gate** | The arrows burn: each ring stays alight for 3 seconds | The same |

**Better with a party:** one goes up and keeps the ladders off. **One hunter alone** need never go up: one Rung at a time is all that comes.

## 8. The Ram (where the pack is missing)
The same ram that broke the gate. It does not draw back; it comes in. A trunk with an iron ram's head, slung under a roof of wet hides, on six legs that were men once and are now only boots. 2.4 x 3.2, 6 long. A `GateLord` of rank C with the base's numbers, damage 1.45, speed 0.25. In a full pack nobody meets it.

| | Attack | Warning | Blow | Power | Answer | Then |
|---|---|---|---|---|---|---|
| 1 | **Knock.** Runs 17 blocks | 28, a lane | 2.8 wide, throws 6 | 1.4 | Aside. If it meets stone or timber: open 70 | 26 |
| 2 | **Swing.** The trunk, forward, twice | 20, then 14 | Reach 5.6, arc 70 | 0.9 each | Parry either: open 44. Or be beside it | 20 |
| 3 | **Stamp.** Rears and comes down | 24 | Ring of 4.4 | 1.2 | Out of the ring | Open 24 |
| 4 | **Embers** (roof on fire). Shakes itself | 22 | Five rings of 1.5, burning 3 seconds | 0.6 | Move | 20 |

**The roof** takes a third of every blow. Oil sets it on fire: it burns off, and the Ram stands open for 50. At half health it burns by itself.

## 9. The ending: nobody comes (420 ticks)
| Seconds | What is seen | Heard |
|---|---|---|
| 0 | He goes down. Whatever else is awake falls over: a ladder, a shield, a basket | Wood |
| 2 | The horn, as before every attack | One horn, far |
| 3 to 6 | Out on the moor the torches go out, row by row | Drums, slower. One. |
| 6.5 | The helmets drop. There was nobody under them | Like a tray of tin, very far away |
| 8 | Nothing. Wind. The gate stands open | Nothing |
| 10 | A line of grey, then rose, over the moor, exactly in the gate | |
| 12 to 17 | **The sun comes up in the gateway.** A road of light runs through the passage, over the paving, as far as where the hunters came in | A lark |
| 14 to 19 | Poppies come up in the grass, and in the breach | |
| 18 | The watch fire has burnt down. A thread of smoke. The chair is empty; it always was | |
| 21 | The chest is up on the road, in the light | |

## 10. Stone and leak
Ring of `stone_bricks`, `cracked_stone_bricks`, `polished_andesite`. Arrows stick in its north side, none in its south side. A little smoke and now and then a spark drift out.

## 11. The thing to find
**The sentry box on the bastion that no stair leads to directly** (east in arrangement 0, west in 1). In it a stool, a wall of tally marks, one for each night, and **the watchman's horn**. Touch it: it is blown (`find(hunter)`). After four seconds, very far away, **from the south, where there is nothing, another horn answers.** In the ending it answers again, nearer; and when the sun is up a lantern stands at the edge where the road breaks off, still warm.

## 12. Sounds
All from the game: raid horn and goat horns, `NOTE_BLOCK_BASEDRUM`, `ZOMBIE_ATTACK_WOODEN_DOOR` far down for the ram, `ANVIL_LAND`, `LAVA_POP` and `FIRE_EXTINGUISH` for oil, `ARROW_HIT`, `CROSSBOW_*`, `LADDER_STEP`, `ROOTED_DIRT_BREAK`. None of our own.

## 13. Limits
120,000 blocks: planned 75,000. 35 carved models in view, 12 moving: planned 22 and 10. No jump is needed anywhere. The host is one shape.

## 14. Choices the owner may want to change
1. **The siege has no soldiers left, only their gear.** So nothing here has a face.
2. **The Lord is the attacker, not the defender.** The fight is in the yard and not on the wall, because he cannot be hurt from above.
3. **His name.** "The Last Besieger" on the bar; his mod calls him Possessed Paladin.
4. **The Ram** stands in for him where his mod is missing. It could also be met beside him, as an elite.
5. **Oil takes 4% of his health.** It is there to give a moment, not to win.
6. **The wall breaks at half health**, always on the side away from the stair.
7. **Nobody comes.** The answering horn is only heard if the horn in the sentry box was found.
8. Warnings are pale blue.
