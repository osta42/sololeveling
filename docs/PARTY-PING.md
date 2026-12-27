# Party ping and friend markers

Asked for by the owner on 2026-12-26: "there is a player bar and ping that shows on maps and thru walls right" (the bars were there, the ping was not), then "Yes add both". Built on the testing PC, on a branch of its own `claude/party-ping` from `claude/gates-next`, **after** the tests of `docs/gates/TESTS-NEXT.md`. The choices below were made by the lead session; the owner may change any of them. Not installed without a new yes.

## Ping
- **A key** ("Ping for the party", in the System's key group). Take one no mod of the pack uses (the owner's `options.txt`, `docs/KEYS.md`), and write it down there. It works on what the crosshair meets, up to 160 blocks away.
- **What was met decides the kind:** the ground: *here* (System blue); a creature that can be fought: *danger* (red, the mark follows it and ends with it); a chest, dropped item or gate stone: *look* (gold).
- **Everybody in the party in the same world** sees it for 8 seconds, through walls: a small System diamond on the spot, with the sender's name and the distance in blocks. It keeps a readable size at any distance and fades at the edge of the crosshair, so it never hides what one aims at. Off the screen a small arrow at the edge points to it.
- **A soft chime** and one System line for the others; the line carries the coordinates and, with Xaero's Minimap, its [MARK ON MAP] click (`RaidMarks` has all of it). **A mark that shows on Xaero's minimap by itself is what the owner asked for** ("on the screen and minimap", earlier the same day, passed on by the coordinating session); the click is only the fallback. Xaero's licence forbids changing it, so look first, before building the rest, whether it offers other mods a way. Report early and plainly which one is possible.
- **One ping for each hunter at a time,** at most one every second and five in ten seconds. Alone, without a party, the hunter sees their own.
- The server checks everything: party, world, distance, speed. A ping never shows what the sender cannot see: no ping through a wall, none on an invisible creature.

## Head bar
Also asked for: "and a headbar with the stats". First look at what the bar over a party member shows today, up close, in a picture. Default, which the owner may change: name, level and rank, class, health with its number, and mana; party members only, in the System's look, small enough not to hide a fight, seen within about 12 blocks. Farther away or behind a wall the thin friend marker takes its place, never both. Its own setting, as below.

## Friend markers
- Over each party member in the same world, beyond 12 blocks or behind a wall: name, distance, and a thin health line in the party frame's colours. Nearer and in plain sight the head bar is enough.
- A fallen friend: red, with "down", at any distance, and it pulses.
- Places come from the server four times a second for members the client does not have loaded (up to 512 blocks), smoothed between.
- **Never** for anyone outside the party. A setting for each (ping, friend markers) and one for size, in the System's settings.
- In gates, on floors and in raids the markers show only members in the same run.

## Look
The System's own: thin lines, dark glass, rank colours, as `Ui` and the party frames draw. No vanilla beacon or glowing outline. Pictures at GUI scale 2 and 3, by day, in the dark and before a bright sky.

## Tests
- Server self-test: only the party gets a ping; another world, a wall, too far and too often are refused; a dead creature ends its mark; leaving the party takes all marks away at once.
- Client self-test: a mark in view, at the edge, behind the hunter; ten markers at once do not lie on top of each other.
- `tools/party-trial`: two real clients, one pings, the other's picture shows it through a wall; one falls, the other sees it.
