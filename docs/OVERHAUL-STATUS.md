# Hollow Crown overhaul: status sheet

Written 2026-12-22. One page for the owner: what is finished, what is half done, and the stages still to come.
Tick or change the "Owner's choice" lines and tell the session; every choice is copied into `docs/HOLLOW_CROWN.md`.

"Seen in game" means Claude looked at it in a test client. "In the pack" means it ran with all 226 mods.
"Installed" means it is in the Modrinth folder you play from.

## 1. Finished

| Part | Version | Where it is | Seen in game | In the pack | Installed |
|---|---|---|---|---|---|
| Downscale to size C, winding routes, paths by zone | Hollow Crown 0.7.0 | `mc-1.21.1` | yes | yes | no |
| Green dense meadow with streams | 0.7.0 | `mc-1.21.1` | yes | yes | no |
| Alpine mountains, ledges, streams, overhangs, boulder fields | 0.8.0 | `mc-1.21.1` | yes | yes | no |
| Castle stage one: dark curtain wall 44 high, taller towers and gatehouses | on 0.8.0 | branch `castle-1` | yes, no shaders | no | no |
| Spire and everything inside the wall recoloured to the castle's dark stone | Solo Leveling 2.34.10 | branch `castle-1` | yes, no shaders | no | no |
| Keep, first pass: plinth, four ranges, 44 rooms on three storeys, corridors, stairs, corner towers, gatehouses; Spire shrunk to 150 and set in its court; amethyst accents | Solo Leveling 2.35.0 | branch `castle-1` | yes, no shaders | no | no |

The Modrinth folder still holds Hollow Crown 0.5.2 and Solo Leveling 2.34.9. Nothing of the overhaul is installed.
Installing needs your yes and a new world.

## 2. Built by the other session, not yet merged

| Part | Version | Where it is |
|---|---|---|
| Camp overhaul: 20 camps fitted to riverbank, hilltop, cliff, old walls or open ground | 0.9.0 | branch `claude/crown-mountains-meadow-6a6a63` |
| Meadow ruins: watchtowers, farmsteads with wells, shrines, statues, broken bridges | 0.9.0 | same branch |
| Ruins reworked with four landmarks; wayside (fingerposts, lamps, milestones, braziers, lookouts, side trails); inns | 0.10.0 | same branch |

This session has not looked at these in game. They get merged and run in the whole pack as one step (stage E below).

## 3. Decided, not built

Your picks so far for the castle:
- Three boss fights. Each is fought once per hunter.
- Bosses come from mods in the pack. Gate wardens: Frostmaw (Frost), Void Blossom (Pass, Ember, Verdant).
  Changed 2026-12-27, owner: "remove him and ignis from the cirtadel jsut do the plant for the river": the Wroughtnaut and Ignis are out. Inner ward: Possessed Paladin. Lord of the keep: Maledictus.
- The old palace is replaced entirely.
- Newest, 2026-12-22: a huge multi-room castle in the same dark style stands where the Spire is. The Spire is
  removed or made much smaller.
- Newest, 2026-12-22: the Spire's accents change (no longer gold bands and blue windows). Colour not picked yet.

## 4. Next steps, in order

Each stage ends the same way: pictures, self-tests, a commit, a line in this sheet. One stage at a time.

### Stage A, restarted: the Citadel (owner 2026-12-22)
The owner replaced the square keep with their own design: a Gothic medical castle on a crag (brief, concept sheets and the approved schematic in
`docs/shots/hollow-crown/citadel-brief/`; choices and what is built in `docs/HOLLOW_CROWN.md`, "The Citadel"). The curtain wall and the square keep are
switched off, their files kept. The list below (A1 to A5) is the square keep and is history.
- C1. **Built, seen in the plain test client:** crag, causeway, eight-sided stepped keep with spire, two wings, gatehouse, towers, conservatory, courtyard.
- C2. **Built, seen in the plain test client:** floors, stairs, about 70 rooms furnished and lit; the System dais in the grand hall (no Spire tower any more).
- C3. Not done: doors and gates, loot chests (owner: after the build), real beds and bells, the three fights.
- C4. Not done: the meadow round the crag (owner will direct an upgrade once the castle is complete).
- C5. Not done: seen with shaders, in the whole pack, merged or installed.

### Stage A: the keep (the big castle in the middle)
Replaces the terraced hill and the old halls.
- A1. **Done.** Shell: outer walls, corner towers, roofs, the great door, a central court.
- A2. **Done, except** stairs inside the corner towers and gatehouses, and an undercroft (not built). Floors and rooms: three storeys of rooms off corridors, stairs between them.
- A3. Great rooms: entrance hall, throne hall (the lord's arena), chapel, library, armoury, dining hall, kitchens, cells.
- A4. Furnishing and light, so no room is an empty box.
- A5. **Done** as the small tower in the court. The Spire's entry (the dais that opens the floor menu) moved into the keep. This is the only thing the Spire
  does in play, so it has to live somewhere.

Owner's choices for stage A (answered 2026-12-22):
- Spire: **small dark tower** rising from the keep's court (owner). Built 150 blocks tall; it was 280.
- Accents: **amethyst purple** trim and purple window light (owner said "your choice"; Claude's pick, change it any time).
- State: **whole and abandoned** (owner).

### Stage B: the wards (the ground between the wall and the keep)
- B1. Outer ward: uneven ground, a ruined town and barracks, in place of the gardens and ring of columns.
- B2. Second wall with its own gate, and the inner ward behind it.
- B3. The road from each of the four gates to the keep's door.

### Stage C: the three fights
- C1. Arena at each outer gate for that route's warden.
- C2. Arena in the inner ward for the Possessed Paladin.
- C3. The throne hall for Maledictus.
- C4. Rules: once per hunter, doors that open on a kill, what a hunter gets. Reward amounts are your call when we get there.

### Stage D: the castle in the whole pack
- D1. Merge `castle-1` into `mc-1.21.1`.
- D2. Run with all mods and with the Complementary shaders. Fix what shows up.
- D3. Client and server self-tests.

### Stage E: the other session's work
- E1. Merge camps, ruins and wayside (0.9.0 and 0.10.0) into `mc-1.21.1`.
- E2. Run in the whole pack; check the four gate camps against the new dark wall.

### Stage F: install
- F1. Your yes. Back up, then install Hollow Crown and Solo Leveling.
- F2. A new world (the overhaul changes the land, so an old world will not match).

## 5. Known problems, still open

- The pack has not been confirmed to launch since the Java setting was changed in the Modrinth app.
- Camp views `camps-ember-verdant-edge` (only sky) and `camps-ember-mid` (dark pit) looked wrong in the 0.8.0 pack
  run; the other session's camp overhaul may have fixed them, not rechecked.
- The test client ends with an error code on close, after the world has saved. Cause not found.
- Streams Reflowing stalls the game for 40 to 125 seconds on new land. Keep, tune or remove is your call.
- The four gate camps still use pale stone against the dark wall.
- Solo Leveling 2.35.0: server self-test 636 passed, 0 failed (four checks were updated for the smaller, purple Spire); the client self-test has not been run on it.
