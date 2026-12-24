# The descent's 18 floors: shared rulebook

Owner, 2026-12-24: "Come up with concepts for the 18", "You can make them bigger if you'd like, whatever is best for immersion", and on the list below "That's fine created detailed plans for mobs and environments and split into a session per floor". The names, ideas and sizes are Claude's and the owner accepted them. Everything else here is Claude's default, for the owner to change.

One session plans one floor. It writes only its own files: `docs/floors/<NN>-<slug>.md`, `docs/floors/<NN>-<slug>.svg` and a picture of that drawing, `<NN>-<slug>.png`. Step one is planning: no Java, no assets, no test games. In both steps, no changes to this file, `HANDOFF.md`, `docs/CHECKLIST.md` or `docs/PROGRESS-LOG.md`: the session that started the floors gathers the results there.

**Step two is building** (owner, 2026-12-24: "You can code them all and test in doable batches"). The lead of the floors (branch `claude/floor-plans`) builds the shared base meanwhile: how a floor registers its hall, monsters and moment, so that each floor lives in its own files and no two sessions edit the same one. Do not start on code until that session says the base is ready and gives the branch to take it from. Then the same session builds the floor it planned. Whole-game tests are run in batches by the lead of the floors; a floor session compiles, and starts no game unless told to.

## The story every floor serves
Under the Citadel lies the hospital that kept one man alive. The First Patient was a king who would not die. The Head Surgeon (floor 10) kept him going, and each floor down shows more of the price. Floors 1 to 5 are a hospital that still believes it is one. 6 to 9 are the treatment: machines, water, medicine, faith. 11 to 15 are what was kept: bodies, blood, bone. 16 to 19 are the king himself: his crowns, heirs, dream, bed. Tell it through things in the room. No books of lore, no speeches.

## The floors
Sizes are width (x) by length (z) by height, in blocks, and may move by about a tenth where the plan needs it. The lift is at the south end (+z) and hunters look north, as on the boss floors.

| Floor | File | Name | Family | Level | Size | Idea | Its moment |
|---|---|---|---|---|---|---|---|
| 1 | `01-admitting-hall` | The Admitting Hall | Undead | 101 | 90 x 120 x 35 | Rows of benches face one desk; the dead still wait, and rise as you pass | The bell on the desk rings by itself |
| 2 | `02-long-ward` | The Long Ward | Undead | 106 | 60 x 180 x 30 | One endless aisle of curtained beds, shadows moving behind the cloth | The lamps go out one by one toward you |
| 3 | `03-instrument-works` | The Instrument Works | Constructs | 111 | 110 x 110 x 45 | The factory of the surgeon's tools; belts and presses cut the floor into lanes | A half-built arm on the line grabs at you |
| 4 | `04-kennels` | The Kennels | Beasts | 117 | 120 x 120 x 40 | Three rings of cages round a feeding pit, each bent open from inside | The biggest cage is empty and still warm |
| 5 | `05-mortuary` | The Mortuary | Undead, elite | 122 | 100 x 100 x 60 | A round tower of body drawers with a spiral walk; the elite is the Mortician | Drawers slide open above you mid-fight |
| 6 | `06-pump-house` | The Pump House | Constructs | 127 | 130 x 90 x 55 | Glass pistons drive violet fluid upward; catwalks over tanks | The pumps beat like a heart, faster as you win |
| 7 | `07-drowned-stables` | The Drowned Stables | Beasts | 132 | 120 x 140 x 35 | Flooded stalls and broken carriages, knee-deep black water between dry islands | Ripples circle you before anything surfaces |
| 8 | `08-physic-garden` | The Physic Garden | Forest | 137 | 140 x 140 x 60 | An underground glasshouse of medicine plants gone wild under failing sun-lamps | The patients were planted, and they are growing |
| 9 | `09-root-chapel` | The Root Chapel | Forest | 143 | 90 x 150 x 70 | The staff's chapel swallowed by one tree: roots for pews, trunk for altar | The tree is fed by tubes from below |
| 11 | `11-cold-store` | The Cold Store | Frost | 153 | 100 x 160 x 40 | Aisles of ice blocks, a figure in each: a maze half seen through | One of the figures turns its head |
| 12 | `12-frozen-reservoir` | The Frozen Reservoir | Frost | 158 | 160 x 160 x 70 | A wide lake of black ice, icicles above, a sunken ward beneath | Lights are still on down there |
| 13 | `13-marrow-quarry` | The Marrow Quarry | Drakes | 164 | 160 x 160 x 80 | A dragon's skeleton the size of a hill, mined for its marrow | You walk in through its jaw |
| 14 | `14-incinerator` | The Incinerator | Flame | 169 | 110 x 130 x 65 | Furnace mouths line both walls, chutes drop from above; fire sweeps lane by lane | A wall of names, burned black |
| 15 | `15-bleeding-pens` | The Bleeding Pens | Drakes, elite | 174 | 150 x 150 x 75 | A chained arena where drakes were bled; the elite is the Broodmother in her harness | She breaks one chain at a time and reaches farther each time |
| 16 | `16-crown-foundry` | The Crown Foundry | Flame | 179 | 130 x 130 x 70 | Rivers of molten gold, hundreds of rejected crowns in heaps | Every crown is the same size |
| 17 | `17-hall-of-heirs` | The Hall of Heirs | Drakes | 184 | 100 x 200 x 70 | A gallery of thrones and statues, each heir less human than the last; drakes nest on the thrones | The last plinth is empty |
| 18 | `18-sleeping-city` | The Sleeping City | Void | 190 | 180 x 180 x 90 | His dream of the city above: houses upside down, streets that end in stars | The Citadel, tiny, under a glass dome |
| 19 | `19-last-corridor` | The Last Corridor | Void | 195 | 70 x 220 x 60 | Floor 2's ward again, torn into floating pieces; every bed is his | The bell from floor 1 rings |

Floors 10 (Great Theatre, level 148) and 20 (Buried Cathedral, then the Void, level 200) are built: see `docs/HOLLOW_CROWN.md`, "As built, step two", pictures in `docs/shots/hollow-crown/descent/`.

## Threads between floors
Plan your end of these so that both ends match. Do not plan the other floor.
- **The bell:** a brass desk bell, one clear note, on the admitting desk (1); the same bell and note on 19.
- **The ward:** 2 fixes the bed, its curtain rail and the ward lamp; 19 breaks that same ward apart. The bed is the built one on floor 20 (`SculptProps.bed`). Bays of 12 blocks, beds on both sides, a red runner 5 wide.
- **Violet fluid:** made from the drakes (13, 15), pumped at 6, drunk by the tree at 9, fed to him at 20. Always violet with a faint glow, in brass-banded glass tubes, and always flowing down, toward him. At 6 the pistons lift it only to reach the main that drops.
- **The arms:** the ones built at 3 are the Surgeon's at 10 (saw, hook, needle, lantern, scalpel).
- **The cage at 4:** what left it is the Broodmother of 15 when young. Hint only, by the shape of the bend and the claw marks.
- **The crowns (16)** fit the heirs of 17 and the king of 20: the built crown of `FirstPatient`.
- **The dead:** drawers at 5, planted at 8, frozen at 11, burned at 14. A brass toe tag with a number is on all of them.

## Look
- Dark, grand and precise, like the built halls: deepslate, tuff, blackstone, oxidised copper and brass, dark oak, a red runner. Each floor adds two or three materials of its own and one accent colour of light. It must be possible to tell any two floors apart from one picture.
- Three depths in every view: something near, the fight, something far. One great thing seen from the lift door. Ceilings and edges are designed, never a flat lid.
- Light from things that would give light. Hunters can always read the ground and an attack's warning, also with shaders, which make dark floors much darker (the built cathedral showed it).
- Blocks for structure; carved models (as in `HallProp`) for what blocks cannot make: figures, curtains, chains, glass, machinery. No plain cube shapes standing in for objects.
- Original designs only. No name, character or creature from another work.

## Limits
- One floor's place is up to 60 blocks below the hunters' floor and 190 above; places are 1,024 apart. Nothing in the boss halls can be broken or built on, and these floors follow that.
- At most about 250,000 blocks laid (hollow behind what is seen), laid in slices during the ride; at most about 60 carved models in view, 20 of them moving. The built halls run at about 100 frames a second: stay there.
- A fall never kills: it costs some health and sets the hunter back at the nearest edge.
- Works for one hunter and for a party of four. No dead ends without a reason to visit, no jumps needed to win, no place where monsters or hunters get stuck.
- Nobody dies on a floor. The floor is won when everything the System put there is down. The car waits at the lift, 10 minutes after a win.

## Monsters
- Two to four kinds of the floor's own, original, in its family, drawn as carved models like the two bosses. Today's floors take random creatures from other mods; these replace them.
- An ordinary floor has 10 to 18 monsters in all, met in groups along the way, at most 6 awake at once for one hunter. An elite floor has 6 to 10 and its elite.
- Give health and damage as multiples of an ordinary monster of that level (1.0). Guide: weak 0.5, soldier 1.0, heavy 2.5, elite 6 to 8. Since 2.48.0 the bosses' heaviest blow is about 112 before armour at floor 10 and 131 at floor 20, and every real blow of an ordinary creature does at least 50 (74 on floor 19): `docs/GEAR.md`, last section.
- Every attack: its warning (seen and heard, at least 12 ticks, 20 for heavy ones), reach, damage, cooldown, the answer to it, and whether it can be parried (blows from a weapon or limb can; what comes from above or the floor cannot).
- Each kind asks something different of the hunter, and the room is part of the fight.
- The family's twist (`docs/HOLLOW_CROWN.md`, table under "The eight landscapes") stays, reshaped to fit the room if that is better. Say so if you change it.
- Rewards stay as they are.

## What a plan contains, in this order
1. **In one paragraph:** what the hunter sees and feels from the lift door to the win.
2. **Layout:** each area with its size, floor height and purpose; the main way, a second way, the places to rest one's back; how it looks from the lift.
3. **Drawing** (the `.svg`): plan from above, to scale, on a 10-block grid, north up, plus one long section. Same marks everywhere: lift = gold square; main way = gold dashed line; second way = grey dashed line; monster groups = red circles, numbered in the order met; the moment = violet star; elite = large red ring; danger = orange hatching; height labels in blocks; scale bar; key. Background `#0c0d14`, text `#d5d3de`, Georgia for titles, Segoe UI for the rest.
4. **Materials and light:** blocks by name (1.21.1), where each is used; every light source; the accent colour.
5. **Carved models:** list with size, count, what moves.
6. **Monsters:** for each kind, look (outline, size in blocks, materials, what makes it recognisable from 30 blocks), behaviour, attacks as a table, numbers, sounds, how it dies.
7. **The fight, minute by minute:** groups, what wakes them, how the room joins in, aim of 3 to 6 minutes for one hunter of the floor's level (5 to 8 on an elite floor).
8. **The moment:** exactly what triggers it and what is seen and heard, second by second.
9. **Sound and air:** background, particles, fog.
10. **Building notes:** block count estimate, what can be reused from the code, the hard parts, the order to build in.
11. **Choices made:** a short list for the owner to change.

Aim for a plan someone can build from without asking, 150 to 300 lines. Plain English, short sentences.

## When it is done
Render the drawing to `.png` and look at it: nothing overlapping, all labels readable, sizes agreeing with the text. Check the plan against this file. Commit your three files by name and push your own branch. Do not merge. End with the floor's idea in two sentences and the choices the owner might want to change.
