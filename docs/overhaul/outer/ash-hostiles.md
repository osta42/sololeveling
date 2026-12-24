# The Greywaste's creatures (session `ash-hostiles`)

Code: `WasteHostiles` (everyday life, companies, elites), `WasteWanderer` (the roaming boss), `WasteCheck` (the test), and the `spawners` part of `greywaste.json`. No other file was touched: the classes register themselves.

Every monster is one of the pack's own. Where its mod is missing, the vanilla stand-in in brackets appears. Levels are Solo Leveling's: `Mobs.onJoin` gives each its level by the land as it appears (about 85 to 92 here, with its usual spread, more for elites and bosses). Nothing is added to that. Nothing appears on Peaceful.

## Everyday life
One small list per land. A meeting comes about once in a minute and a half by day and twice as often at night, 46 to 80 blocks away, out of the ash with a puff of dust. At most four such creatures are round one hunter (a last group may go over by two). Never within 50 blocks of a camp's build, near a place, or where there is lamplight or anything built, so a hunter's own base with lights stays quiet.

| Land | Who | Why |
|---|---|---|
| Dunes | 1-2 Mummies (Husk); 1 Guster (Husk) | dried dead out of the sand; a dust devil is what a dune would send |
| Ridges | 2-3 Dread Hounds (Spider); 1-2 Bone Imps (Cave Spider) | black hunters among black rock, seen when they leave it |
| Channels | 1-2 blind Ghouls from Species (Husk); 1 Rocky Roller (Spider) | pale things in the shade of the banks; a boulder that is not one |
| Craters | 1-2 Burned (Husk); 1 Seared Spirit (Blaze) | what the fire left; embers against soot |
| Flats | 2-3 Dire Wolves (Spider); 1-2 Soul Vultures (Spider) | the only land open enough for a pack and for wings, seen from far |
| Buried | 1-3 Decrepit Skeletons (Stray); 1 Revenant (Husk) | the settlement's own dead, ash-grey already |

The game's own spawning is shut off above ground in the whole Greywaste, whatever other mods add to it. From 16 blocks under the land the biome's short list holds (skeleton, zombie, cave spider, one or two at a time), joined by Undead Miners and Decrepit Skeletons.

## Companies
As in the Citadel: they appear when a hunter who has not cleared the place comes within 4 blocks of its reach, and never come back for that hunter once all are dead. If everyone leaves first, they come back whole. A place counts as cleared within a second of the last death blow, even while a great body still lies dying (up to a quarter of a minute), so a hunter may walk off. The Mutant Zombie is no such death: it gets up again until it is set alight, as its mod means it to. Below ground they appear only when the hunter is on their floor and near.

**Ids are for ever once a version is installed.** 21 used, the rest free. What a hunter has cleared is the number `hc_waste_places`.

| Id | Place | Company (stand-in) | Why |
|---|---|---|---|
| 0 | `broken-arch` | Ancient Guardian (Ravager) | a stone guard as big as the gallery asks for |
| 1 | `sunken-tower` | Reaper (Wither Skeleton), 2 Wraiths (Stray) | black shapes that float where the stair is broken |
| 2 | `petrified-giants` | Skeletosaurus (Ravager) | a bone beast that lairs under stone roots |
| 3 | `fallen-bastion` | Fallen Chaos Knight (Wither Skeleton), 2 Skeleton Thrashers (Wither Skeleton) | the last of its garrison |
| 4 | `west-watchtower` | 2 Bone Imps (Cave Spider), Thrasher | small climbers in a ruin |
| 5 | `east-watchtower` | 2 Thrashers | the watch, still on duty: the towers differ |
| 6 | `ash-shrine` | Wraith (Stray) | one quiet guardian, as its builder asks |
| 7 | `old-crossroads` | Haunted Knight (Wither Skeleton) | the Citadel's outrider, a first sight of what is ahead |
| 8 | `channel-bridge` | Mutant Zombie (Ravager) | the troll at the bridge |
| 9 | `mining-works` | 3 Undead Miners (Husk) | they never left the shift |
| 10 | `crater-hold` | Ignited Berserker (Wither Skeleton), 2 Burned (Husk) | the craters' fire has a keep |
| 11 | `singing-stones` | 2 Wandering Eyes (Witch) | strange, not dead |
| 12 | `roofless-hall` | 2 Dune Sentinels (Vindicator) | statues of the hall that still move |
| 16 | `drowned-stair` | 2 Drowned Hosts (Drowned) | |
| 17 | `under-ruin` | 2 Graveyard Ghouls (Husk) | |
| 18 | `stone-lift` | Undead Miner (Husk), Bluff (Vindicator) | the lift's man and the rock itself |
| 19 | `buried-arch` | 2 Mummies (Husk) | |
| 20 | `rock-crack` | 2 Black Recluses (Spider) | a cave, not a ruin |
| 24 | `rift-west` | Mutant Enderman (Enderman) | each rift its own creature, all from the void |
| 25 | `rift-east` | Chorusent (Enderman), 2 Choruslings (Endermite) | |
| 26 | `rift-south` | Ender Golem (Enderman) | |

**Where they stand:** first the places their builders named, copied into `WasteHostiles.PLACES` from `ash-arch`, `ash-bastion`, `ash-giants`, `ash-ruins-a` and `ash-under`. Where none is named (the tower, `ash-ruins-b`'s places, the rifts), none fits, or nothing is built yet, they look for themselves: clear, dry, open ground nearest the site's middle, at least 5 blocks from the hunter, up to four blocks over the bare land (not a roof). Below ground: the chamber round the named places, else round its chests, else any roofed floor under the land.

## Wandering elites
One for each land, at most one of each in the world. About one in ten minutes spent in its land. After its death it rests three days.

| Land | Elite (stand-in) | Why |
|---|---|---|
| Dunes | Kobolediator (Ravager) | a desert giant with a great blade |
| Ridges | Dire Hound Leader (Ravager) | the hounds' lord |
| Channels | Mutant Skeleton (Wither Skeleton) | bones the water laid bare |
| Craters | Ignited Revenant (Blaze) | the one light in the soot |
| Flats | Nightmare Stalker (Wither Skeleton) | tall and black on pale crust |
| Buried | Supreme Bonescaller (Evoker) | calls up the settlement's dead |

## The wanderer
**Cataclysm's Ancient Remnant** (Ravager): a walking fossil about five blocks tall, dark bone and gold. Nothing else in the pack has that outline, it belongs to dust and sand, and it fights with sandstorm, roar and charge. Looked at and not taken: Netherite Monstrosity (dark, but plainly the Nether's), Luxtructosaurus (needs its own cave and lava), Skeletosaurus (white on white; it has the stone trees instead).

- **Round:** 2,713 blocks over eastern dunes and flats (`ROUND`): ring, southern flats, eastern flats, great dunes, home. About twenty minutes, and two of rest in `wanderers-ring`. On the plan it stays 550 blocks from every camp and out to r 2,715.
- **Before it is seen:** within 340 blocks a plume of ash stands over the land where it walks and its voice comes from that side; nearer, its tread. Within 112 blocks it is there and walks.
- **Its ground:** a hunter who stands ten seconds in the middle of the ring calls it home. This is the sure way to meet it.
- **Bounds:** a fight may lead it 100 blocks from its round. Past that it turns home, and at 140, or within 80 of a camp or past r 2,850, the ash takes it and puts it back on its round, as hurt as it was.
- **After its death:** gone for twelve days (four hours of play). One in a world, not one per hunter. It leaves only its mod's own drops.
- **Daylight:** none of the Greywaste's own creatures burns or fades by day. The game's sun rule is off for them (`MobSunMixin`), and so is the one Born in Chaos has of its own (`ChaosSunMixin`): it set Decrepit Skeletons and Thrashers alight and took the Nightmare Stalker out of the world at once.
- **It breaks nothing.** Its charge would level ruins and hunters' houses. That is stopped for all the creatures here.

## Cost
No search each tick. Each hunter in the ash: a distance to each place once a second, a look for new life every ten seconds. The boss is two numbers while nobody is within 340 blocks.

## Choices for the owner, and where to change them
| Choice | In the code |
|---|---|
| Who lives where, how many | `LIFE`, `ELITES`, `company(...)` in `WasteHostiles` |
| How empty the land feels | `LIFE_MOST`, `LIFE_DAY`, `LIFE_NIGHT`, `ELITE_CHANCE` |
| How long elites and the boss stay away | `ELITE_REST`; `GONE` in `WasteWanderer` |
| Which boss, its round, how far it is felt | `BOSS`, `ROUND`, `FELT` |

## Checked
- It compiles against this branch.
- Worked out from the plan, without a game: the round's length, its lands, no step of more than one block, 578 blocks from the nearest camp's middle, 202 from the ember road; every company at least 211 blocks from a camp's middle. All on the old ground: `ash-land`'s dunes come with the merge.
- Behaviour read from the mods' own code: who sleeps until woken (Kobolediator, Ancient Remnant: both are started awake), who burns by day (The Graveyard's: told not to), who breaks blocks (stopped).

## Not checked: no creature has yet appeared in a game
`WasteCheck` is written but **has never run to its end**. Its one start (23:31 on 2026-12-23) reached "2 tests are now running" and was cut off when the test games were put on hold because the owner is playing. Nothing was learnt from it, and the check itself was changed since. When games are allowed again:

`JAVA_TOOL_OPTIONS=-Dhollowcrown.wastecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none` (in the pack, with its own monsters: see TESTS.md, section 2)

About three minutes; look for `[waste check]`, the last line must be "ended, all passed". It raises every company with vanilla stand-ins (whole, free, dead once, gone for good), each land's life and elite, and the wanderer (walks its round, brought back when lured off, comes to its ring when called, stays away once dead). Best run on the merged branch, where it also tries the builders' named places.

Then in the whole pack: how the real monsters stand, move and look; the Ancient Remnant's walk between fights, its size in the ring; how hard the fights are.

## For the lead
- `greywaste.json`: mine is only the `monster` list. `ash-weather` takes the `particle` entry out; keep both changes.
- When `ash-ruins-b`, `ash-tower` and the rifts name standing places, add a line each to `WasteHostiles.PLACES`.
- `wanderers-ring` must have open ground of about 14 blocks round its middle, level enough for a body 3 wide and 5 high, and a gap in its teeth that wide on the north side, where the round comes home (from 2190, 1000).
- The round is a straight line between points. If the new dunes are too steep somewhere, `WasteCheck` counts the steps; move a point of `ROUND`.
- `.git/slot-1.lock` has been an empty folder since 23:11 (others saw it too): one of the four slots is lost until it is removed. I left it.
