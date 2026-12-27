# The 48 gates: shared rulebook

Owner, 2026-12-26: "overhaul gates like we did with the floors, brand new custom designs ... high quality like the descent with enough variety to not feel stale"; "full creative freedom to go insane"; "as many sessions as you need to make it as detailed and immersive as possible"; "obviously it has to scale with the ranks"; "you are allowed to choose a preset boss or make new bosses and mobs"; "they also need the new mob combat"; "maybe 8 gates per rank".

So: **eight gates for each rank, E to S, 48 in all, each a place of its own.** Everything beyond the words above is Claude's default, for the owner to change. Pictures of the first eight: `docs/shots/gates/worlds/`, drawn by `tools/GateConcept.java`. They replace the four environments of `docs/RAIDS.md` ("Sealed gates as built"); that page's rules stay (entry, seal, death, wipe, ban, tally, spoils). The timed rifts (`Gates.java`) are not touched.

## The one idea behind all of them
**Every gate is a place that should have ended and never did.** The war nobody called off, the wave that never broke, the market that never closed. It is the king's sickness, seen elsewhere: something there would not let go. That something is the Lord.

**When the Lord falls, the place is allowed to end**, and the hunters see it: the wave comes down, the sand runs out, the lanterns go out and it is morning. This ending is every gate's great moment and plays while the chest rises. It never hurts anyone. As in the descent, nothing explains it: no books, no speeches.

## How a gate scales
A gate belongs to one rank. A higher rank is a larger, longer, stranger place, not the same one with more health.

| | E | D | C | B | A | S |
|---|---|---|---|---|---|---|
| Size, blocks across | 60 | 80 | 100 | 130 | 160 | 200 |
| Areas before the Lord's ground | 1 | 1 | 2 | 2 and a side way | 3 and a side way | 4 and a side way |
| Kinds of creature | 2 | 2 | 3 | 3 and an elite | 3 and two elites | 4 and two elites |
| Creatures in all (one hunter) | 8 | 11 | 15 | 19 | 24 | 30 |
| Lord's phases | 1 | 1, and a turn at half | 2 | 2 | 3 | 3, the last while the place ends round them |
| Lord's attacks | 3 | 4 | 5 | 6 | 8 | 10 |
| Lord's size, blocks tall | 3 to 4 | 4 | 5 | 6 | 7 to 9 | 9 and up |
| Minutes for one hunter of the level | 5 | 7 | 10 | 13 | 16 | 20 |
| Clears it can roll | purge | purge, hunt | purge, hunt, hold | the same | the same | the same |
| Twist | none | 1 in 3 | 1 in 2 | 2 in 3 | always | always |
| Blocks laid at most | 60,000 | 90,000 | 120,000 | 160,000 | 200,000 | 250,000 |
| Carved models in view, moving | 20, 8 | 25, 10 | 35, 12 | 45, 15 | 60, 20 | 60, 20 |

- **Monster levels** are the land's, held to the gate's rank, as today. Health, damage and party size follow the System's own rules (`Mobs`, `Fight`): a plan gives multiples of an ordinary monster of the level, never fixed numbers.
- At most 6 creatures awake at once for one hunter, at any rank.
- **Never past the Citadel** (owner, 2026-12-26: "make sure the gates hold loot corresponding to the rank, and don't outclass the citadel in loot power or difficulty"). Shares are Claude's. For one hunter nothing in a gate has more than this share of the Gate Warden's 42,000 health and 270 attack: E 20%, D 30%, C 40%, B 55%, A 70%, S 90% (`GateLords.MOST`, `limit`, done by the base for every creature). A chest holds at most 2 runes and a scroll in 45 of 100 (a red S gate), a boss of the Citadel 2 and 50; no graded metal and no finished gear (`GateSpoils`). Self-tests watch both.
- **Red gates** (5%): the Lord gains a phase (three at most) and spoils go one tier up. In a red gate of rank B or more a **guest** from the pack stands in the side way (list below).
- Rank, place, clear, twist and Lord are shown before entering. No gate lies about its rank.
- XP, the ban and the tally stay as they are. The chest gets fuller: [LOOT.md](LOOT.md) (owner, 2026-12-27).

## Why it does not go stale
1. 48 places. No two of a rank share a shape, a light, a season or a kind of Lord.
2. **Two arrangements each:** the way through, the groups and the side way differ. Rolled with the gate.
3. The clear changes the job, the twist changes the rules.
4. **No gate stands near its double:** a new gate takes, of its rank's eight, one that none of the seven nearest gates of that rank has.
5. **One thing to find in each** that no quest or marker mentions, with a small reward from the gate's own chest table.

## The gates
**Lord:** N is new and ours, carved like the descent's bosses. P is a boss of the pack, put in our place with our entrance, its own attacks, and the System's level and health. **Ends** is what is seen when the Lord falls. All names are placeholders. Places marked * are drawn.

### Rank E: one small place, one clear idea
| Id | Gate | The place | Lord | What the fight asks | Ends |
|---|---|---|---|---|---|
| e1 | The Last Lamp | The top of a lighthouse over a sea of fog | N Wick, the Lampkeeper | Things in the fog can only be hurt in the turning beam | The lamp goes out; the fog lifts on a calm sea at dawn |
| e2 | The Unreaped Field | Wheat over head height, a gold evening, scarecrows | N Old Straw | Scarecrows move only while nobody looks at them | The wheat falls, all at once |
| e3 | The Tollbridge | One long stone bridge over a gorge | N The Toll, a troll grown into the bridge | Hold your footing: it shoves, and the parapet breaks away | The bridge lets go behind you, arch by arch |
| e4 | The Wishing Well | The bottom of a huge well, coins for a floor, sky as small as a coin | N Gulp | It dives into the coins and comes up under you | Rain falls and the well fills, gently, lifting everyone |
| e5 | The Puppet Cart | A travelling stage unfolded at night, wooden players life-size | N Mother Strings | Cut strings: what hangs from them drops | The curtain closes |
| e6 | Kite Hill | A round green hill, hundreds of kites in a gale | N The Kitemaker | Gusts push both sides; fight with the wind | The wind drops and every kite comes down |
| e7 | The Blank Page | A white world drawn in black ink, no other colour | N The Blot | It draws walls and beasts; wet ink can be cut, dry ink cannot | Colour runs in from the edges |
| e8 | The Fox Wedding | A lantern procession in a forest, rain in sunshine | N The Groom | One of three is real: only his shadow is a man's | The sun shower stops |

### Rank D: one place that turns on you
| Id | Gate | The place | Lord | What the fight asks | Ends |
|---|---|---|---|---|---|
| d1 | The Kiln Village | Potters' lanes, clay people, bottle kilns glowing | N The Potter | Clay heals; lure them to the kilns, baked clay shatters | The kilns go cold and rain softens the dead back to earth |
| d2 | The Chained Falls | A waterfall held up by iron chains | P Tide Specter (Threateningly Mobs) | Each broken chain floods a tier: climb | The river falls again |
| d3 | The Mushroom Parish | A village under giant glowing caps | P Warped Fungussus (Legendary Monsters) | Spore clouds: fight upwind, burst caps at it | The caps close for the night |
| d4 | The Glass Dunes | Desert struck to glass by a storm, green and clear | P Dracoscorpius (Threateningly Mobs) | Glass floors show where it digs, and break | Sand flows back over the glass |
| d5 | The Crows' Assize | A bare hill, a hanging tree, ten thousand crows | N The Crow Judge | He names one hunter guilty; the others must keep the flock off them | The crows leave, and the tree is empty |
| d6 | The Iron Carousel | A fairground in the rain, still lit, still turning | N The Ringmaster | The floor turns, faster each half; horses charge along it | The music winds down |
| d7 | The Low-Tide Court | A beach at the lowest tide, thrones of shell and wreck | N The Barnacle King | His shell opens only when he strikes | The tide comes in |
| d8 | Cloud Moorings | Piers above the clouds, tethered sky-boats | P Cumulonimbus (Legendary Monsters) | Lightning takes the highest hunter: use the piers' steps | The moorings slip and the boats sail |

### Rank C: two phases, a place with a rhythm
| Id | Gate | The place | Lord | What the fight asks | Ends |
|---|---|---|---|---|---|
| c1 | The Moth Observatory | A dome with a great telescope, moonlight, pale wings | N The Pale Astronomer | Moths follow the light: turn the telescope on him | The shutter closes |
| c2 | The Salt Saints | Rose-coloured salt caverns, rows of carved figures | N The Carver | Every figure he finishes gets up: break the unfinished | The salt weeps, and the faces smooth away |
| c3 | The Siege of Nowhere | One castle wall and nothing behind it, attacked every night | P Possessed Paladin (Legendary Monsters) | Hold the wall: ladders, oil, a ram | Nobody comes, and the sun rises |
| c4 | The Thunder Herd | Open steppe, a storm that is also a herd | N The Drover | Read the lanes, use the stampede against him | The herd runs on, over the horizon |
| c5 | Rope City | Houses hung on ropes across a canyon | N The Ropewalker | He cuts what you stand on; pull him down with him | The ropes are let down, slowly |
| c6 | Drum Mountain | Terraces in mist, drums as big as houses | N The Drummer | He strikes on the beat; jump the rings, answer on the off beat | The echo comes back last, and stops |
| c7 | The Giant's Table | Hunters the size of mice on a table laid for a feast | N Crumb, the Rat King | Candles, cutlery and jelly are the ground | Someone very large blows out the candle |
| c8 | The Night Train | A train in the dark: carriages, then the roof, then the engine | N The Conductor | Fight forward; he uncouples what is behind | It pulls into a station |

### Rank B: large, with a side way and an elite
| Id | Gate | The place | Lord | What the fight asks | Ends |
|---|---|---|---|---|---|
| b1 | The Amber Court * | A city of comb, honey and wax light | N Quessith, the Amber Queen | Honey slows her too; break the cells she feeds from | The honey sets, and she is kept in it |
| b2 | The Lantern Night * | A steep market street under a thousand red lanterns | N Madam Nine, the Mask Broker | Each mask is a way of fighting: break it and she loses it | The lanterns go out one by one and it is morning |
| b3 | The Mirror Lake | A lake with another world hanging under it | N The Heron Twins | One above, one below: they share one life and swap sides | A first ripple |
| b4 | Thornkeep | A castle asleep in briars, its knights still at table | P Overgrown Colossus (Legendary Monsters) | The briars close behind: keep moving, burn a way | The briars flower, and the knights lie down |
| b5 | The Foundling Moon | A piece of the moon in a crater, everything light as down | P Moon Priest (Threateningly Mobs) | Long jumps, slow falls: fight in the air | It goes home |
| b6 | The Walking Hill | The back of a giant that has walked for an age | N The Goad, a rider grown into its neck | The ground takes steps; free the giant, do not kill it | It sits down |
| b7 | The Long Odds | A river casino on a paddle boat | N The Croupier | Each phase he deals a rule, seen on the table; bets can be turned | The house closes |
| b8 | The Obsidian Flower | An eruption frozen as petals of black glass | P Basalt Wyvern (Threateningly Mobs) | Petals are cover, and they shatter | The petals fall, and it was only a hill |

### Rank A: three phases, and the place is a sight
| Id | Gate | The place | Lord | What the fight asks | Ends |
|---|---|---|---|---|---|
| a1 | The Last Charge * | A battlefield under a black sun, both armies dead and still fighting | N Oskarn, the Unrelieved Marshal | Mounted, then on foot, then the whole field charges with him | The sun comes out and the banners drop |
| a2 | The Held Blossom * | Isles in a pink sky round one great tree, petals that never land | N Orrin, the Last Gardener | He prunes the isle: less ground each phase | The petals land |
| a3 | The Unspent Hour * | The inside of an hourglass as big as a hill | N Meridian, the Hourkeeper | He turns the glass: up is down, and sand moves the floor | The sand runs out |
| a4 | The Long Fall | A tower that has been falling through clouds for a hundred years | N The Architect | Cross from piece to piece; he rearranges them | It lands, softly, as a ruin with grass on it |
| a5 | The Serpent Stair | A mountain shrine, a stone serpent coiled round it | P Earthloong (Threateningly Mobs) | The stair you climbed is its back | It turns to stone again, looking the other way |
| a6 | The Red Thread | A maze of hedges and walls that shift, one red thread | N The Threadbound Bull | A hunt: he follows the thread, so lay it as a trap | The hedges sink |
| a7 | The Sky Whalers | A fleet of black ships among whales in the northern lights | N The Harpooner | Board by board, on ropes; free the whales and they help | The whales sing and go |
| a8 | The Sun's Tomb | A temple built to bury the sun, still too hot to look at | P Ancient Remnant (Cataclysm) | Stay in shadow, and shadows move | It sets |

### Rank S: the greatest, ending round you
| Id | Gate | The place | Lord | What the fight asks | Ends |
|---|---|---|---|---|---|
| s1 | The Giant's Anvil * | An anvil the size of a square, on chains over a lake of fire | N Brazhal, the Unfinished Smith | The hammer above comes down at last, on his call: be elsewhere, or make him be there | The work is finished, and quenched |
| s2 | The Stilled Storm * | A sea frozen at the height of a storm, ships in the wave | N Ysveld, the Drowned Helmsman | The ice thaws by phases: waves begin to move | The wave comes down |
| s3 | The Parted Sea * | A road on the sea bed between two walls of water | N Old Fathom, the Lamp Below | The walls close in; what swims in them reaches out | The sea closes over, and you are on the shore |
| s4 | The Eclipse Wyrm | The backs of two dragons in flight above the clouds | N Umbral, the wyrm that swallowed the light | From one back to the other, then onto the wyrm itself | Daylight |
| s5 | The Orrery | A machine of brass worlds; the planets are the ground | N The Mainspring | Orbits bring ground, cover and blows; time them | The worlds stop in line |
| s6 | The Thousand Swords | A bare hill, a sword for everyone he beat | N The Last Duelist | One man, no helpers, every blow can be parried and hurts | He bows |
| s7 | The Burning Minute | A city in the one minute it burned, flames still as glass | N The Phoenix | It dies three times; the fire moves a second more each time | The minute passes, and there is a quiet ash field with green in it |
| s8 | Where Gates Go | Pieces of all the lost gates, adrift, joined by doors | N The Gatewarden | It fights with other gates' rules, one at a time | Every door closes but yours |

38 Lords are new, 10 come from the pack. **Guests for red gates** of rank B and up, from the pack: Ferrous Wroughtnaut and Frostmaw (Mowzie's Mobs), Coralssus and Kobolediator (Cataclysm), Regalhart and Solscarab Maximus (Threateningly Mobs). Names were read from the pack's jars on 2026-12-26; none has been tried in a gate. **To check for each P and guest before building on it:** can it be spawned by code, does it stay in its place, does it break blocks, does its own bar hide (one bar per boss), what does it drop.

**Ids, read from the pack's jars on 2026-12-26** (that they exist, not how they behave in our places: nobody has tried that yet). Lords: d2 `threateningly_mobs:tide_specter`, d3 `legendary_monsters:warped_fungussus`, d4 `threateningly_mobs:dracoscorpius`, d8 `legendary_monsters:cloud_golem` (its name in the game is Cumulonimbus), c3 `legendary_monsters:posessed_paladin` (spelled so), b4 `legendary_monsters:overgrown_colossus`, b5 `threateningly_mobs:moon_priest`, b8 `threateningly_mobs:basalt_wyvern`, a5 `threateningly_mobs:the_earthloong`, a8 `cataclysm:ancient_remnant`. Guests: `mowziesmobs:ferrous_wroughtnaut`, `mowziesmobs:frostmaw`, `cataclysm:coralssus`, `cataclysm:kobolediator`, `threateningly_mobs:the_regalhart`, `threateningly_mobs:solscarab_maximus`. If one cannot be spawned, sized or moved in its place, make an original Lord and write that down.

**Tried in a real gate, in the whole pack, 2026-12-26** (all numbers: `TESTS-OTHER-PC.md`). All ten Lords come by `stage.lord(id, ...)`, fight, stay near and die.
- Their own loot stays out of the world, and no block changes while one has its turn (`GateGuests`, compiled, not seen in a game yet). So a place that must break under a Lord has to be broken by the gate's own code.
- `tide_specter` (1 by 2 blocks) and `dracoscorpius` (0.6 by 1.8) are the size of a hunter: **d2 and d4 get an original Lord** (chosen by the lead session; the owner can change it). So eight Lords come from the pack, 40 are new.
- Sizes of the others, width by height: warped_fungussus 1 by 2.5, cloud_golem 1.5 by 2.5 (it rises to 7), posessed_paladin 1 by 3 (falls slowly: 14 seconds until it is gone), overgrown_colossus see log, moon_priest 2 by 6, basalt_wyvern 3 by 3 (rises to 8), the_earthloong 2.75 by 2 (one blow took 53), ancient_remnant 4.35 by 5.
- Guests: coralssus works. Ferrous Wroughtnaut never woke and could not be hurt, Frostmaw slept until struck: use neither before that is solved.

Kept clear of the descent on purpose: no wards, theatres, cages, morgues, glasshouses, ice mazes, dragon skeletons, molten gold, statue halls or upside-down cities.

## The new mob combat: a requirement
Gate creatures and Lords are built on `FloorMob` (over `DeepBoss`), so they have the 2.76.0 combat. Read `docs/MOB-BUILD.md`; its tools are the only way to hurt, throw, seize or wound. In particular:
- **No creature only walks up and swings.** Each kind has a job (`docs/jobs/`): flank, guard, leap, charge, shoot, grab, burst, burrow, fly, swim, cast or pick. The kinds of one gate have different jobs that work together.
- They circle, keep their distance, take turns and back off after a blow; never into a wall or off an edge.
- Every attack: a warning seen and heard (12 ticks, 20 for heavy ones), its own movement, a way back to rest. Weapon and limb blows can be parried; what comes from above or the ground cannot.
- One or two attacks of a kind leave a wound (`Wounds`). A blow is `power(share)`: 1.0 usual, 1.3 to 1.6 heavy, 0.5 to 0.7 quick.
- **Lords:** a real opening after each heavy attack. A phase brings something new, not more health. The place takes part. Each has at least one attack that a party handles better than one hunter, and none that one hunter cannot handle.
- P Lords and guests get their extra moves through `MobJobs`, as other mods' creatures do.

This combat has been compiled but never run in a game (2026-12-26), so the gates carry that risk too.

## Look
- One great thing seen from the entrance. Three depths: near, the fight, far. Edges and ceilings are designed: an open gate has a sky of its own.
- One accent colour of light for each gate, and the ground stays readable in the dark and with shaders.
- **Owner's rule (2026-12-26, their words): "im hoping they use actualy minecraft blocksa s well as the custom stuff".** Ground, walls, buildings and landscape are built mainly from real Minecraft blocks. Carved models (`shape`) come on top, for what blocks cannot show: figures, cloth, chains, wings, machinery, and what must move. No plain cube shapes standing in for objects. `docs/floors/BUILDING.md` holds here too.
- A Lord is known by its outline from 40 blocks.
- **The gate stone shows its gate:** the ring in the world is dressed in the gate's own materials, leaks a little of it (sand, petals, snow, lantern light), and grows with rank, from 5 blocks tall at E to 16 at S.
- Original only: no name, place, character or creature from another work.

## Limits
- A gate's room: up to 60 below the hunters' feet, 190 above, 120 to each side. Places are 1,024 apart.
- No jump is needed to win unless the gate is about jumping, and then a fall sets the hunter back at the nearest edge for a tenth of their health. A fall never kills.
- Works for one hunter and for a party of four; nobody gets stuck; all creatures can be reached.
- Hunters may build and dig in a gate (owner, 2026-12-25). A Lord's ground must still work then.

## Files
A gate is found by its id (`e1` to `s8`), so a session writes only its own files:

| File | What |
|---|---|
| `docs/gates/<id>-<slug>.md`, `.svg`, `.png` | the plan and its drawing |
| `src/main/java/com/sololeveling/Gate<ID>*.java` | the gate: blocks, shapes, creatures, fight, ending |
| `src/main/java/com/sololeveling/client/Gate<ID>Art.java` | how its shapes move, its air and sky |
| `src/main/resources/assets/gate<id>/` | its words and sounds |

How to build one: `docs/gates/BUILDING.md`.

## What a plan contains
As for a floor (`docs/floors/README.md`, "What a plan contains", with the same drawing marks), with these changes: the way in takes the lift's place (hunters arrive at the south end, looking north); both arrangements are drawn; the fight is given for each clear its rank can roll; the Lord has a section of its own (look, phases, every attack as a table, openings, how the place joins in); then the ending, second by second; then the thing to find. 150 to 300 lines, plain English, short sentences.

## Order of work
1. **The base** (lead, `claude/gate-worlds`): gates on the descent's room, stage and creature code; the wider save (48 gates and two arrangements, old gates still open); rank table; ending; gate stone; `BUILDING.md`.
2. **Batch 1, the eight drawn gates:** b1, b2, a1, a2, a3, s1, s2, s3. Planned while the base is made, then built.
3. **The eight run in a game** while the other 40 are begun (owner, 2026-12-26: "Yes start them all"; before that the plan was to wait).
4. (2026-12-26 12:15: 25 of 48 built and together here; next e3 e7 c4 c8 b6 b7 a6 s4, then e4 e8 c6 s7 s8, then the ten with a Lord of the pack.) **The other 40**, on `claude/gates-40`, one session for each gate, which plans and builds it; about eight sessions at a time, new ones as others finish. First e1, e5, d1, d6, c1, c7, a4, s6. Gates with a Lord of the pack come after the first of those Lords has been tried. Until a rank has four gates of its own it rolls the four old environments too.

Gate sessions write only their own files (and their concept picture: `tools/GateConcept<ID>.java`, `docs/shots/gates/worlds/<id>-<slug>.png`), and never this one, `HANDOFF.md`, `docs/CHECKLIST.md` or `docs/PROGRESS-LOG.md`. No session starts a game, installs anything or merges.
