# Gate d4: The Glass Dunes
Rank D. Lord: Vorrum, Who Swallowed the Storm (original). Planned 2026-12-26. Look: `docs/shots/gates/worlds/d4-glass-dunes.png`. "Desert struck to glass by a storm, green and clear", "glass floors show where it digs, and break" and "sand flows back over the glass" come from `README.md`. Everything else is Claude's choice, for the owner to change (section 11).

**Numbers.** Places are (x, y, z): x east, z south, y 0 where hunters come in. 20 ticks are a second. Health 1.0 is an ordinary monster of the level; "share" is `power(share)`.

## 1. In one paragraph
A storm stood over this desert for one night and struck the same sand until it ran. In the morning there was a lake of green glass between the dunes, clear enough to look down through, with waves of it standing where the sand had been thrown up. The storm is still there on the horizon. It is looking for its lightning, which something ate. That something is under the floor: a light goes round and round beneath the big pan. The glass is what it cannot see and you can: you always know where it is. Then Vorrum lies down, the lightning goes home up the tree in its back, and the sand comes in from the dunes and covers the glass as if nothing had been.

## 2. The two rules
**Dark glass does not break.** Four panes of the big pan are thicker and darker. Vorrum follows you under the floor a little slower than you run. Stand on a dark pane when it comes up and it runs its head through and sticks: 5 seconds, and it takes a quarter more. Each pane takes that twice, then it goes.

**Sand carries no lightning.** Everything that comes up breaks plates, and a broken plate is a hole one block deep with sand in it. In the second half Vorrum lets its lightning into the floor: whoever stands on glass within 18 blocks is struck, whoever stands on sand is not. The holes it made are your shelter. Lightning that hits open sand turns it to glass again, so shelter also goes.
- It only does that when at least 14 plates are open, so there is always somewhere to stand; the rim of the pan is sand too.
- Nobody has to use the panes. They are a gift for who sees them.
- Each rule is told once: "The dark glass stopped it.", "Sand carries no lightning."

## 3. The place
| | Where | Size |
|---|---|---|
| The big pan | middle (0, -12) | 50 across, flat clear glass at y -1, a lit hollow under it |
| The small pan | (-3, 26), or (3, 26) | 26 across, joined to the big one by a neck |
| Dark panes | four in the big pan | 5.4 across each |
| The dunes | all round | up to about 20 high, a glass crust at their feet |
| The waves | on the dunes | four sheets of glass thrown up and gone hard, drawn |

- **Way in:** (0, 0, 33), looking north. Heart and chest: (0, 0, -12).
- **Arrangement 1** is the same from the other side, with other places for the panes.
- **To find:** a kit of the Chimefoxes, asleep in a hollow beside the small pan. It sits up when it is touched, and does no harm.
- Nothing may be dug: there is a hollow under the glass.

## 4. The three kinds (11 for one hunter, in two groups)
**Chimefox** (6; health 0.6): a desert fox gone to glass, ears as big as its head. *Quick, circles you.*
- *Pounce:* 13 ticks coiled, 6 blocks along a lit lane (share 0.6). A parry throws it on its back for 2 seconds.
- *Chime:* rings its ears, a circle of 2.9 blocks, 17 ticks (0.5).

**Dune Skate** (3; health 1.0): a ray that swims in what is under the glass; you see its shadow. *Comes from below.*
- *Leap:* it sinks, follows you, a ring for 20 ticks, then up through the floor (0.8, 1.8 round). It lies on the glass for 2 seconds afterwards: that is when to hit it. It breaks a few plates.
- *Tail:* 160 degrees, 3.2 blocks, 14 ticks (0.6). A parry turns it over.

**Flashhorn** (2; health 2.0): an antelope with fulgurite horns that call the lightning. *The strong one.*
- *Charge:* scrapes twice, 20 ticks, 9 blocks (1.0). A parry sits it down.
- *Call:* three bolts, 25 ticks and then every 6, one under a hunter (0.75 each). Lightning closes broken plates.

They work together: the skates open the floor and the Flashhorns close it. Nobody wakes until a hunter has moved; then one after the other.

## 5. Vorrum, Who Swallowed the Storm
A digger as long as a cart and a horse, plated in sand gone to glass, with spades for hands. It has no eyes. The nose opens in four like a flower, and the storm is inside. The lightning has grown a tree of fulgurite out of its back.

| Attack | From | Warning | What | Share |
|---|---|---|---|---|
| Spades | start | 19, then 14 | Right claw, left claw, 130 degrees, 5.2 blocks. Parry: dazed 48 ticks, +25% | 1.0, 0.9 |
| Storm breath | start | 24 | A lane 16 long, 2.4 wide. Turns open sand in it back to glass | 1.1 |
| Dive | start | 28, then its light under you, then 22 with ring and cracks | Follows you up to 90 ticks, comes up 3.3 round, breaks the floor. Under a dark pane it sticks 104 ticks, +25% | 1.3 |
| Clap | second half | 46, veins of light run out through the glass | Everything on glass within 18 | 1.3 |

- Never more than two other attacks between two dives: the dive is what can be used against it.
- Under the glass nothing hurts it.
- **The turn** (half health): it rears, breaks the floor open 4.2 round itself, throws everyone back and hurts nobody. The storm on the horizon comes nearer.

## 6. The light
Green and clear: deep teal cloud above, a pale yellow-green horizon, a low sun behind you. Warnings are orange-red (0xFF7048), the one colour the place does not have. After the storm: warm gold.

## 7. The ending (300 ticks)
| Tick | |
|---|---|
| 0 | Vorrum lies down as a dog does |
| 50 | The lightning goes home: one bolt, from the tree in its back up into the cloud |
| 50 to 230 | The storm clears from green to gold |
| 90 to 230 | Tongues of sand run in from the rim and stay: real sand over the whole pan. Whoever stands in a hole is lifted |
| 244 | A fox, somewhere |

## 8. Files
`GateD4`, `GateD4Pan` (shared numbers), `GateD4Place`, `GateD4Floor` (what breaks and mends), `GateD4Vorrum`, `GateD4Fox`, `GateD4Skate`, `GateD4Oryx`, `GateD4Shapes`, `GateD4Bodies`; `client/GateD4Art`; `assets/gated4`; `assets/solo_leveling/{blockstates,models/block,textures/block}/gd4_glass*`; `tools/GateD4Pictures.java`, `tools/GateConceptD4.java`; `tools/gate-preview/gates/d4.txt`.

## 9. As built (2026-12-26)
Checked with the gate preview, never in a game: it compiles; the walk check is clean for both arrangements, purge and hunt; 38,462 and 39,087 blocks of 90,000; 6,019 carved boxes of 24,000; every picture looked at. The preview's 13 creatures are the twist of double elites (four Flashhorns); without it there are 11. World pictures: `d4-glass-dunes.png` is the concept, `d4-glass-dunes-built.png` a render of the place as it is.

- **The glass is this gate's own block**, `gd4_glass` (Storm Glass): green, see-through, a thin seam round each plate, three pictures turned four ways, drawn by `tools/GateD4Pictures.java`. The clear ice of the other floors could not be seen here. No item and no recipe.
- **Under it** a hollow one block high over dark prismarine, so that a light down there shows; bright roads where lightning ran.
- **A broken plate** is laid out from below first, so nobody ever stands over the hollow. Glass that closes again lifts whoever stands in it.
- **Before the fight** Vorrum's light goes round under the big pan. When the creatures are dead it stops, and it comes up in the middle.
- **Who wakes:** nobody until a hunter has moved, then the nearest, one every three seconds. The second group comes when at most one of the first is left.
- Warnings, cracks and lightning are carved, so they show with shaders too.

## 10. What only a game can show
Whether Vorrum can be led under a dark pane without a hint, and whether its pace under the glass is right; how fast the floor fills with holes, and whether there is always sand near when the lightning comes; the step down of one block in a hard fight; the sand flowing in at the end (the preview draws only the moment after); how the glass looks with shaders and at the seams; balance; sounds; the frame rate.

## 11. Choices made, for the owner to change
1. The Lord: a blind digger that ate the lightning. It is hungry, not cruel, and in the end it gives the storm back.
2. "Shows where it digs" is a light, not a shadow: easier to see in green glass.
3. Dark panes hold twice each, so eight times in all; no need to use one.
4. The lightning in the floor only comes in the second half, and never before 14 plates are open.
5. Lightning mends glass, both the Flashhorns' and Vorrum's breath: shelter can be lost.
6. Orange-red warnings, the one colour the place has not.
7. A sleeping kit to find. It cannot be hurt.
