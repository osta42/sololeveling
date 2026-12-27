# Party ping and friend markers

Asked for by the owner on 2026-12-26: "there is a player bar and ping that shows on maps and thru walls right" (the bars were there, the ping was not), then "Yes add both". Built on the testing PC, on a branch of its own `claude/party-ping` from `claude/gates-next`, **after** the tests of `docs/gates/TESTS-NEXT.md`. The choices below were made by the lead session; the owner may change any of them. Not installed without a new yes.

## Ping
- **A key** ("Ping for the party", in the System's key group). Take one no mod of the pack uses (the owner's `options.txt`, `docs/KEYS.md`), and write it down there. It works on what the crosshair meets, up to 150 blocks away.
- **What was met decides the kind:** the ground: *here* (System blue); a creature that can be fought: *danger* (red, the mark follows it and ends with it); a chest, dropped item or gate stone: *look* (gold).
- **Everybody in the party in the same world** sees it for 8 seconds, **up to 150 blocks away and through everything** (owner: "visible for 150 blocks thru everything"): a small System diamond on the spot, with the sender's name and the distance in blocks. It keeps a readable size at any distance and fades at the edge of the crosshair, so it never hides what one aims at. Off the screen a small arrow at the edge points to it.
- **A soft chime** and one System line for the others; the line carries the coordinates and, with Xaero's Minimap, its [MARK ON MAP] click (`RaidMarks` has all of it). **A mark that shows on Xaero's minimap by itself is what the owner asked for** ("on the screen and minimap", earlier the same day, passed on by the coordinating session); the click is only the fallback. Xaero's licence forbids changing it, so look first, before building the rest, whether it offers other mods a way. Report early and plainly which one is possible.
- **One ping for each hunter at a time,** at most one every second and five in ten seconds. Alone, without a party, the hunter sees their own.
- The server checks everything: party, world, distance, speed. A ping never shows what the sender cannot see: no ping through a wall, none on an invisible creature.

## Friends on the map: ESSENTIAL
**Being tried first, apart from the rest, as an add-on mod with a jar of its own** (2026-12-26, passed on by the coordinating session: "Try the mal thing seperately and then we can merge it", "Make it as an add on"): branch `claude/party-map` from the installed 4f112985, report `docs/test-results/<date>-party-map.md`. **INSTALLED 2026-12-26 22:18** (owner: "Install it now"): `solo-leveling-party-map-1.21.1-neoforge-1.0.0.jar`, built on eddiespc from 74bbfa66, sha256 ac0b6c94adff..., beside Solo Leveling 2.78.0; backup `backups/before-party-map-1.0.0-20261226-2217` in the pack, worlds unchanged since the backup of 19:45. Not tried in the whole pack or with real players yet; to take it out, delete the one jar (it adds nothing to a world). Not merged into any other branch. Do not build it a second time here; the ping, the friend markers and the head bar below stay part of `claude/party-ping`.

Owner: "friend markers on the map are essential". **The feature is not finished without them,** on the minimap and on the world map, at any distance in the same world, party members only. Build and prove this first.

Seen in the pack's own jars (Xaero's Minimap 26.6.0, World Map 1.47.0; class names and signatures only, not tried): both have a place for other mods' party systems, used for FTB Teams, Argonauts and Open Parties and Claims.
- **On the server:** `xaero.common.server.radar.tracker.ISyncedPlayerTrackerSystem` (`getTrackingLevel(player, player)`, `isPartySystem()`), registered with `SyncedPlayerTrackerSystemManager`. Xaero then sends and draws the players itself; the world map reads the minimap's list (`MinimapSyncedPlayerTrackerSystem`). It asks only "are these two in one party?": try this one first.
- **On the client:** `IRenderedPlayerTracker` / `IPlayerTrackerSystem` with an `ITrackedPlayerReader` (id, x, y, z, dimension), registered with each map's own tracker manager; fed from our packets.
Xaero stays optional: everything touching it in a class of its own that loads only when the mod is there. Read its licence and its page for mod authors before compiling against it, and change nothing of its own. Prove it with two real clients (`tools/party-trial`): a friend 400 blocks away on both maps; gone at once after leaving the party. These trackers carry players, not places, so a ping on the minimap needs a way of its own (a short-lived waypoint, if that is offered).

## Head bar
Also asked for: "and a headbar with the stats". First look at what the bar over a party member shows today, up close, in a picture. Default, which the owner may change: name, level and rank, class, health with its number, and mana; party members only, in the System's look, small enough not to hide a fight, seen within about 12 blocks. Farther away or behind a wall the thin friend marker takes its place, never both. Its own setting, as below.

## Friend markers
- Over each party member in the same world, beyond 12 blocks or behind a wall, **up to 150 blocks and through everything** (owner), after that on the map only: name, distance, and a thin health line in the party frame's colours. Nearer and in plain sight the head bar is enough.
- A fallen friend: red, with "down", within the same 150 blocks, and it pulses.
- Places come from the server four times a second for members the client does not have loaded (up to 150 blocks for the screen), smoothed between.
- **Never** for anyone outside the party. A setting for each (ping, friend markers) and one for size, in the System's settings.
- In gates, on floors and in raids the markers show only members in the same run.

## Look
The System's own: thin lines, dark glass, rank colours, as `Ui` and the party frames draw. No vanilla beacon or glowing outline. Pictures at GUI scale 2 and 3, by day, in the dark and before a bright sky.

## Tests
- Server self-test: only the party gets a ping; another world, a wall, too far and too often are refused; a dead creature ends its mark; leaving the party takes all marks away at once.
- Client self-test: a mark in view, at the edge, behind the hunter; ten markers at once do not lie on top of each other.
- `tools/party-trial`: two real clients, one pings, the other's picture shows it through a wall; one falls, the other sees it.

## As built (2026-12-27, branch `claude/party-ping`)
Everything above except "Friends on the map", which is the add-on. What was run and seen is in the test session's report, not here. All of these are choices the owner may change.

**The key: Insert** ("Ping for the party", in the System's keys). Every letter is taken in the pack, and Home, End and Right Ctrl are dragon keys. If Insert is too far from the hand: Caps Lock is free but leaves chat in capitals; a mouse button works for whoever has a third one to spare. `docs/KEYS.md`.

**On the minimap: by itself.** Xaero's Minimap 26.6.0 lets other mods add something of their own to draw over the map. `client/MinimapPingLink` uses that: a small diamond in the ping's colour on the map, at its edge when the place is farther off. It is loaded only when Xaero's Minimap is there; nothing of Xaero's is changed, copied or shipped (`src/xaero` holds names and signatures written by hand, for the compiler only), and nothing is saved among the player's waypoints. Should a later Xaero look different, the diamond stays away, the log says so once, and the [MARK ON MAP] click in the chat line still works. The click also stays beside it: it is how a ping becomes a waypoint that lasts. Not on the big world map.

**Ping**
- Red for anything that fights: every monster, and a peaceful creature while it is angry. A quiet animal or villager is gold ("look") and the mark follows it too.
- Hunters cannot be pinged; the look passes over them. Glass and grass hide nothing, as for the eye. A creature far off gets a little room beside the crosshair, but only if it can be seen itself.
- A look into the empty sky says "Nothing to mark within 150 blocks" and counts towards the one a second and five in ten seconds.
- The mark is placed where the hunter's own eye looks. With a shoulder camera (third person) that is a little beside the crosshair.
- Any block of a gate stone marks the whole gate.

**Friends and the head bar**
- Head bar: up to 12 blocks and in plain sight. Name (gold diamond for the leader), level, rank, class, health with its number, mana. It takes the place of the game's own name tag, which was the only thing over a party member before; the marker does so as well.
- Out of view only a fallen friend gets an arrow at the edge; the others are in the party frames. A ping always gets one.
- Someone who fell in a gate or on a floor and now watches on stays marked where they fell. A living spectator is not marked.
- When marks would lie on each other they move apart, up or down, with a thin line back to their place.

**Settings:** a new page on the Hunter Board (H), "SETTINGS": pings, friend markers and head bar each on or off, one size (small, normal, large) for all three. Pings off also means no chime, no chat line and nothing on the minimap. Kept in `config/solo_leveling-marks.toml`, for each player.

**One thing to know:** the pack has Xaero's setting `tracked_players_in_world` on. With the Party Map add-on Xaero then also draws friends' heads in the world, beside our markers. Proposal: switch that one off in Xaero's settings; the heads on the maps stay.

**Tests:** `SelfTest.partyMarks`, `client/MarkShots` (pictures `sl-marks-*.png`), part `marks` of `tools/party-trial.sh` (pictures `party-11-*.png`; `11-close-without-ours` shows what stands over a friend without the head bar). For the minimap, copy the pack's `xaerominimap-*.jar` into `libs/`.
