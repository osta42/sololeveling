# Citadel overhaul: session briefs (started 2026-12-23; `docs/OVERHAUL-RULES.md` outranks this page)

Written 2026-12-23. The spec is `docs/CITADEL_INTERIOR_BRIEF.md` (the owner's words). This file says who builds what and where the spec bends to the pack. Items marked **(proposed)** are Claude's and wait for the owner's word. No session starts until the owner says so.

## Rules for every session
1. Read `HANDOFF.md`, `docs/PAUSED-WORK.md` item 1, the spec, then your own section here.
2. Fixed: floor plan, outer walls, floor heights, stairs, main doors, the lift stone, the six boss places and their code (`CitadelFights`, `Lift`).
3. Edit only the files your section names. Need a change elsewhere? Ask the lead. Own worktree, own branch, commit files by name, push. Only the lead merges.
4. First deliverable: a list of your rooms (place, size, doors, purpose, identity, light, loot, quiet or guarded). Then one finished room with pictures for the owner. Then the rest.
5. Every room differs in layout, ceiling, light and focus, not only in furniture. Quiet rooms are allowed and wanted.
6. Light: warm where people lived, cool and neutral in the medical rooms, purple only in the alchemy and research rooms, another colour for the chapel and vault. No glowing floors.
7. Damage only where the room explains it.
8. Every door stays open; only small optional side rooms may be locked.
9. Leave room for the monsters: they are the pack's biggest. In a guarded room keep a clear floor of about 7 by 7 and 4 high, and no narrow partitions. Curtained and divided rooms are quiet rooms.
10. Blocks: vanilla first. Pack blocks only through a lookup with a vanilla fallback, so a missing mod never leaves a hole. Few block entities.
11. Generation stays one column at a time and depends only on position, so chunk edges always match.
12. One test game at a time across all sessions: second monitor, muted, never minimised. Never install into the owner's pack.
13. Say what was tested and what was not.

## Where the spec bends to the pack
| Spec | Pack | What to do |
|---|---|---|
| Patrols, small groups, archers on balconies | Owner, 2026-12-22: the pack's biggest monsters, "fewer and much harder per room"; roster approved | Keep the roster; fewer rooms with enemies, each one matters **(proposed)** |
| Encounters by room | Cleared rooms are saved in one 64-bit number; 33 of 64 places are used | At most 64 encounters, or change how it is saved. Ids must be settled before the first install |
| Loot all through the castle | Solo Leveling can add a System find (Reward Box) to any structure chest, 20% to 50% each | About 40 loot containers in all **(proposed)**; the rest is scenery without loot |
| Exceptional loot in the vault | The vault opens from the ground floor at once | Its best chest needs Maledictus beaten (agreed) |
| A monumental dais in the vault | Solo Leveling lays the dais (`SpireDesign.SANCTUM`); the vault is about 21 wide | Build round the dais; do not move the marker |
| Nine rooms on each quarters floor | Stair turrets fill nearly all of the four corner rooms | Split the four side rooms in two; with the middle that is nine (agreed) |
| Operating theatre with raised viewing | Surgery rooms are 9 wide | Join two of the three (agreed) |
| Bosses unchanged | The owner wants the boss content recoded afterwards | Not touched now; a second job after the interior |
| Nothing about the System | The pack is "a hunter with a System" | System-style messages for a wing cleared, a secret found, the vault unsealed **(proposed)** |

## Landmark rooms (Claude's ranking, the owner left it to Claude)
Grand hall, library, chapel, throne room, observation room, vault; infirmary ward, surgery, kitchen and dining hall; alchemy laboratory, creature containment, archives; gatehouse guard hall, courtyard, glass garden. These get the most work. Every other room gets a solid identity, or is left quiet on purpose.

## Sessions

### 0. Lead: foundation and keep (branch `citadel-interiors`, this session)
- **First, before any wing starts:** split `CitadelRooms.java` by area with no change in looks, checked block by block; move the courtyard's code out of `Citadel.java`; a shared kit (arches, vaults, alcoves, chandeliers, shelves, damage).
- **Then:** grand hall and throne room, pictures to the owner. These set the style.
- **Then:** library, both quarters floors, chapel, bell chamber, observation room, vault, stair hall and side arms.
- **Files:** `CitadelRooms`, `RoomKit`, `RoomShells`, `KeepRooms`, `Citadel.java`. Merges, HANDOFF, final checks.

### 1. West wing, healing (branch `citadel-west`)
- **Rooms:** 34. A: 12 rooms on 4 storeys. B: 18 on 3. C: 4 on 2. Their corridors and the west bay.
- **Mood:** an ordinary hospital at the bottom, more disturbing and emptier going up and south.
- **Files:** `HealingRooms`.
- **Starts when:** the split is merged and the owner has approved the grand hall and throne room.

### 2. East wing, research (branch `citadel-east`)
- **Rooms:** 34. D: 12 rooms on 4 storeys. E: 18 on 3. F: 4 on 2. Their corridors and the east bay.
- **Mood:** orderly offices at the bottom, forbidden work at the top. The only place with purple light.
- **Files:** `ResearchRooms`.
- **Starts when:** as for the west wing.

### 3. Gatehouse, south range, rear rooms, stair-top rooms, courtyard, glass garden (branch `citadel-grounds`)
- **Rooms:** gatehouse 3 storeys, south range 2, north-west 5, north-east 4, nine stair-top rooms, the courtyard, the garden.
- **Keep clear:** the courtyard boss's ground round 0, 58 and the road through the gate.
- **Also build from:** `docs/CITADEL_EXTERIOR_BRIEF.md` section 12, the owner's exterior wishes for the courtyard. The glass garden's outer shell belongs to the exterior job.
- **Files:** `GateRooms`, `RearRooms`, `TowerRooms`, `GardenRooms`, `CourtyardRooms`.
- **Starts when:** as for the west wing.

### 4. Enemies, then loot (the existing "Hunter Pack quality check and polish" session, branch `castle-1`)
- **Now:** finish the room enemies: test the last fix, confirm the treatment rooms, surgery and storage.
- **After the rooms are built:** follow each session's quiet or guarded list; loot tables by kind of room (medical, research, military, common, rare) in place of the single shared one.
- **Files:** `CitadelHostiles`, the `citadel/` loot tables. `CitadelFights` only for the later boss job.
- **Starts when:** the owner says so; it needs nothing from the others.

## Finish line
All 68 wing rooms listed and built; every stair, door and the lift walked; six bosses seen to appear in the new rooms; frame rate compared with today's; the spec's ten sets of pictures; then a version for the owner to approve before any install. It needs a new world or ungenerated chunks.
