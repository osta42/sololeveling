# Raids: found dungeons and gates

Status on 2026-12-16: **a draft, agreed in conversation with the owner, nothing built. It is open to improvement:** every rule here is a starting point to be changed by play, by the final mod list and by better ideas. Numbers are placeholders. Lines marked *(Claude)* are Claude's suggestions that the owner did not object to but did not explicitly confirm.

**Locked by the owner on 2026-12-17** after a short quiz; the answers are written into the rules below and marked "locked 2026-12-17". What stays open on purpose: gate spoils and gate rarity (wait for the final mod list and play), bosses in the Nether and the End, and whether a joining outsider may open the per-player chests.

When it is built: after the Hollow Crown's terrain and structures are finished, in the "harmony" stage. Found dungeons first (the rooms and bosses already exist in the pack's mods), gates later.

## The idea in one paragraph
Hunters raid ranked dungeons, E to S. There are two kinds. **Found dungeons** are structures from the pack's dungeon mods, graded, placed by distance from the centre and run through the System: the steady, repeatable supply where hunters gear up. **Gates** are rare sealed pocket raids of our own making with high stakes and the best spoils: where a party tests whether the gear was enough. A dungeon's rank belongs to the dungeon, never to whoever walks in.

| | Found dungeons | Gates |
|---|---|---|
| Rooms and boss | From the pack's mods | Ours, in their own space |
| In the world | Banded by grade and distance | Generated like structures, rarer by rank |
| Death | Real: corpse stays, three tries, gear always recoverable | Spectator; a wipe rewinds everyone |
| Failure costs | The corpse run | Gate lost, tier ban, tally |
| Reward | Mob drops and chests | Gate-only spoils (not decided) |
| Repeats | Refreshes two real days after a clear | Gone once cleared or failed |

## Shared by both
- Ranks E to S. Rank and the raid's details are always shown before entering. No raid lies about its rank.
- Anyone may enter anything; the entrance panel warns when a raid is above the hunter's rank. No licence or key. *(Claude)*
- **Party summon:** when a party member opens a raid, the others get a System prompt and may teleport to it; opting out is always allowed. Hunters already there walk in. Nothing teleports a hunter into or out of the Hollow Crown this way. *(Claude: the Hollow Crown limit)* After a found dungeon is cleared, hunters who were summoned in are sent back to where they stood when they accepted (locked 2026-12-17).
- **No one-shots:** monsters and bosses are scaled by the Solo Leveling System, and a scaled hit must never kill a hunter outright: no single hit takes more than 60% of maximum health, except boss attacks with a clear wind-up, which can kill (locked 2026-12-17).
- **A crash must not hurt the player.** *(Claude: reconnecting within about five minutes puts the hunter back with nothing lost)*
- One look for every screen: pages of the System window (entrance panel, tracker, results, dungeon log).
- Xaero's minimap and world map are the map. Personal waypoints are Xaero's own. Raids, gates and camps are to be marked on it; what Xaero's lets another mod add on 1.21.1 is unchecked, and its licence does not allow changing it. Waypoint teleporting must stay off for players.

## Found dungeons

### Which structures are raids
Every structure in the pack is put in one of three classes. Anything not listed is scenery, so a newly added mod can never give a village a rank by accident.

| Class | What it is | What the System does |
|---|---|---|
| Raid | A dungeon worth ranking | Rank, entrance panel, tracker, banded by distance |
| Site | Danger or loot, but not a dungeon: small ruins, camps, outposts | No rank; still banded by distance |
| Scenery | Villages, taverns, houses, decoration | Left alone, generates everywhere |

How they are sorted: a pass over the mods' jars scores each structure (footprint and height, number and depth of pieces, spawners and the monsters they name, a boss, loot, villagers and workstations, where it may generate). The unclear ones are decided by hand. Each structure is judged on its own, not by its mod. The result is a plain data file, one line per structure.

### Grades and where they generate
The owner's point: Cataclysm's boss arenas must not be at spawn, and "dinky" dungeons must not be what a level 80 hunter finds near the wasteland. A vanilla dungeon is nearly a write-off but is still part of early progression.

| Grade | Meaning | Where *(Claude)* |
|---|---|---|
| 1 | A room or two (the vanilla dungeon) | Everywhere outside the fog, thinning inward |
| 2 | Small site, a few minutes | Outer and middle |
| 3 | A proper dungeon | Middle |
| 4 | Large and layered | Middle to inner |
| 5 | A boss seat | Inner only |

- Bands overlap so the change is gradual. Rank comes from grade and distance.
- The game has no "only this far from the centre" setting. Hollow Crown's structure hook (`ChunkGeneratorMixin`, which already refuses structures inside the region) can refuse any structure outside its band from a data file, without touching another mod's files.
- Not decided: bosses and arenas in the Nether and the End, where distance from the overworld's centre means nothing (a hunter-level requirement, or access as a System reward).
- To check: structures progression depends on (the stronghold) stay findable; locator items and explorer maps may point at places a structure can no longer be; spacing per grade once bands are set. Banding only affects newly generated land.

### Rules of a raid
**Entering**
- The party enters together or by the summon prompt. Difficulty is fixed per dungeon by its rank and the System's scaling; party size does not change it. Tuning waits for the harmony stage.

**Spawners and monsters**
- Spawners can be mined. They pause while nobody is inside. They stop for good when the boss dies; the leftover monsters are cleaned up by hand.
- At most 50 monsters alive at once in a raid, for frame rate and fairness. Digging is free: blocks in a raid are not protected, so tunnelling to the boss is allowed (both locked 2026-12-17).

**Dying and returning**
- A corpse stays where the hunter fell. Another party can never loot it.
- On a hunter's third death in the same raid, that hunter's corpses are moved to the entrance. The count then starts again.
- No lockout and no ban. The party may return at any time and resume: the dungeon is as they left it, the boss's health included.
- When one member is back at the entrance, the whole party sees the prompt and may teleport in, so everyone can regear and go again together.
- If nobody reattempts within a real day, all corpses are moved to the entrance. Gear is never lost to a dungeon.

**Other players**
- Another party may join a raid in progress and may clear it (which lets the first party walk in for their gear). They and late-joining friends get XP for what they do themselves and nothing else.

**Logging out inside**
- The hunter returns at the entrance with the loot they picked up, without the XP and skill progress gained in that raid. A crash is not a logout (see "Shared by both").

**Clearing and loot**
- There is no clear reward: the payoff is what the monsters and the boss drop, and the chests.
- Chests give every player their own loot. The pack has no mod for that yet (no Lootr); adding one needs the owner's yes.
- The dungeon mods' loot tables are to be trimmed so players are not buried in junk; keep each mod's signature items.
- A cleared dungeon refreshes two real days after the last hunter leaves it: monsters, boss, spawners, chests (locked 2026-12-17).

**Attrition (locked 2026-12-17):** the boss keeps its damage while the party keeps coming back, but if nobody re-attempts within a real day it heals fully.

### What has to exist for this to work
**2026-12-17: a first slice of points 1, 3, 4 and 6 is built (`RaidRegistry`); see HANDOFF, "Raid registry, first slice", for what it does and what it leaves out. The same day its gaps were closed (corpses, the one-day rule, the refresh, paused spawners, banding, the cleared line, summoned bosses, the logout penalty); see HANDOFF, "Raids: gaps closed". Map markers are still open.**

1. A registry of every raid (place, bounds, rank, state), saved with the world. A raid's state lives here, not in its monsters, because the land unloads when nobody is near: boss alive or not and its health, stopped spawners, deaths per hunter, corpses.
2. The boundary of each dungeon, including chained pieces and dungeons under ordinary buildings. The hardest part.
3. Rank from grade and distance when the structure generates.
4. Monsters inside set to the raid's rank (`Mobs` scales by place and hunter today).
5. Boss detection per mod: each places or summons its boss differently; some are not there until an altar or a room triggers them.
6. Summon prompt, entrance panel, tracker (Hunts has one), results screen, dungeon log, map markers.
7. Cost: only raids with someone inside are tracked; monsters are counted by spawn and death events, not by scanning; a hunter's raid is looked up by map area about once a second.

A first slice to judge the idea: one small bossless dungeon (YUNG's), one large build (When Dungeons Arise), one boss seat (Cataclysm or a Threateningly Mobs palace).

## Gates
Today's Gates (a timed rift near the hunter every 30 minutes, 2.6.0) are replaced by this: the timed rift is removed once found gates exist (locked 2026-12-17).

**Finding and entering**
- Gates generate with the world, the way structures do, rarer the higher the rank. Exact rarity is set in play. Scarcity is what makes losing a gate hurt.
- The finder opens it; the party gets the prompt and a ready countdown; those who accept are teleported in; those who opt out miss this gate.
- The gate seals until the boss is dead or everyone has fallen.
- One party per gate; solo allowed; no entry cost. Blocked inside: ender chests, linked backpacks, teleport items, breaking and placing blocks (a rewind must not be a way to duplicate loot). Jobs+ and Puffish Skills gains paused inside. Mounts and pets wait outside. (Locked 2026-12-17; shades were cut the same day.)

**Inside**
- A hunter who dies becomes a spectator until the raid ends.
- A hunter who disconnects counts as fallen. If the last living hunter disconnects, the raid has failed.

**On a clear**
- Spectators are revived with all the XP and skill progress of the raid, and everyone loots together.
- Nobody leaves until every hunter has agreed to the System's prompt; then all return to where they stood when they accepted. *(Claude: a disconnected hunter counts as agreed, and a long timer covers an idle one)*
- XP is split between the participants, for now. Loot is up for grabs.
- Everything is kept. Items left in the gate stay in the gate.

**On a wipe**
- Everyone returns to where they accepted, with inventory, XP and skills exactly as they were at entry.
- The gate is lost, and its top-tier spoils with it, until another is found.
- Every participant is banned from that tier of gate until they have cleared two gates of the tier below. Hunters who opted out are not banned. (Locked 2026-12-17.)
- A permanent tally of failures on the hunter's record.

**Variety** (agreed as "good enough"; to be worked out when gates are built)
Each gate rolls its content when it generates, and the entrance panel shows it:

| Roll | Examples *(Claude)* |
|---|---|
| Environment: rooms, light, monster pool from the pack's mob mods | Barrow, hive, sunken hall, forge deep, frozen reach, wild court |
| Clear condition | Purge (clear the rooms, then the Lord), hunt (the Lord stalks the party), hold (defend against waves), descent, hoard |
| Twist, from rank D | Darkness, no natural healing, monsters burst on death, double elites, a time limit |
| Gate Lord | One or more per environment; higher ranks add phases, not only health |

Rank limits the roll (E is always a purge with no twist); pairs that make no sense are excluded; purge stays the most common. Environments and Lords are the expensive handmade part. **The first set is four (locked 2026-12-17): Barrow, Forge deep, Frozen reach and Hive** (names are placeholders); sunken hall and wild court come later. The owner wants this original: no names, places or lore taken from any series.

**Not decided:** the spoils (waiting for the final mod list), rarity by rank.

## Bosses and the pack's mods
Agreed in principle:
- **Territory:** each mod's dungeons and bosses belong to a stretch of the journey, so walking inward keeps showing new things. Rough idea: small dungeons and undead elites far out; large builds and mid bosses in the middle; boss seats near the fog; inside the Hollow Crown, ours only.
- **Three kinds of boss:** dungeon bosses (rank of their raid), world bosses (Hunts and calamities, which do not use the pack's big bosses yet), summoned bosses (the System can hand out the summoning item as a reward).
- **Payoff ideas:** a boss ladder page listing every boss until beaten; hunter rank trials that require a named boss; one signature material per boss for Silent Gear (with the spoils, later); a boss's shade as a rare reward; first-kill announcements.
- **Glue mods:** small, single-purpose custom mods holding the raid list, bands and boss table as data, with Solo Leveling supplying ranks, tracker and scaling. Tell the owner when one is started. More mods will be added in this stage too, with performance watched (a spark profile before and after each batch).

*(Claude)* Alex's Caves' caverns are cave biomes, not structures: the catalogue will not see them and structure banding cannot place them. Idea: treat each cavern type as a ranked zone and put its boss on the ladder.

Risks: System levels on other mods' bosses (deep health already; scripted phases; see `Mobs.BOSS_HEALTH_PER_LEVEL`); overlap between mods; only Threateningly Mobs (MIT) may be changed itself, the others are steered from outside by data and events.

## The pack's dungeon and boss mods (seen in `Hunter-Pack-1.21.1/mods` on 2026-12-16)
Cataclysm 3.33, When Dungeons Arise 2.1.68, YUNG's Better Dungeons 5.1.4, Integrated Dungeons and Structures 1.14.0, Dungeon Crawl 2.3.17, Dungeons Plus 1.10.1, Dungeons and Taverns 4.4.4 with its stronghold, ancient city and swamp hut overhauls, Epic Structures Dungeons 1.2.9, Lio's Seafaring Dungeons 0.0.8, Deadly Deadly Dungeon 1.0.4, Legendary Monsters 2.2.4, Threateningly Mobs 1.1.1, Mowzie's Mobs 1.8.2, Bosses of Mass Destruction 1.3.3, Born in Chaos 1.7.6, Rotten Creatures 1.1.2, Grimoire of Gaia 6.0.0 alpha 9, Species 4.1, Alex's Mobs, Alex's Caves 1.1.3. That is a lot of overlap; the catalogue should show which to cut.

Read from the jars (names only, not played):
- **Threateningly Mobs** (MIT; a port of the Forge 1.20.1 release): Flame, Forest, Ice and Saint palaces, a Distortion Dungeon, nests (Castylosaurus, Dracoscorpius, Forest Drake, Worm, Sea Cucumber), a Titan summon altar, an underwater altar, a zombie warrior outpost. The owner's "big really cool dungeons with dinosaur things".
- **Legendary Monsters:** 13 boss structures, among them the Skeletosaurus Nest and the underground Collapsed Kingdom; it ships a locator item for each.
- **Deadly Deadly Dungeon** (a datapack mod): major and minor dungeons in desert, frozen and plains forms, a monolithic tower, a spider lair, four loot levels.

## Open questions
- Gate spoils; rarity by rank.
- Grade bands (distances).
- Bosses in the Nether and the End.
- Whether a joining outsider may open the per-player chests.
- Settled on 2026-12-17: damage cap, live-monster cap, block protection, attrition, the refresh clock, returning after a summon, the first gate environments, the tier ban, what is blocked in a gate, the old timed rift.
