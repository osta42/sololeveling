# Grabbers (`JobGrab`)

Built 2026-12-25, compiled, never played. 27 creatures: the `grab` list in `mob_jobs.json`.

**The move.** It roars and draws back; two red lines on the ground show the strip it will cross (15 ticks, heavy ones 22). For the last
4 ticks it no longer turns, so a sidestep works. Then it lunges up to 6 blocks. Its blow (half its usual) comes first: parry or dodge it and
there is no grab. If it lands, the hunter is held about a second and thrown 6 blocks (over 0.8 wide: 7; heavy: 8). It throws at another hunter within reach,
else the open way that asks for the smallest turn, never into lava or over a drop of more than 5 blocks if any other way is open.
A red line shows the throw 8 ticks before it. A miss, a parry, a broken grip or the throw itself leaves it standing for 14 ticks: that is the moment to hit it.

A friend's blow or a stagger breaks the grip (shared rule in `Holds`). It does not start on a hunter who was held in the last 6 seconds.

| Way | Who | What is different |
|---|---|---|
| Hurl | orc, basher, piglin brute, deepling brute, haunted guard, brainiac | Held in front, turned, thrown |
| Lift | cyclops, executioner, endersent, nucleeper, krampus henchman, pumpkin bruiser, zombie bruiser | Held over its head (in front if the ceiling is low) |
| Whirl | minotaur, minotaurus, oni, coral golem, horseshoe crab beast, marauder, cowlin brute | Swung round once and let go; very wide ones turn less far |
| Shake | sea bear, mauler, ravager | Shaken from side to side, small bites, then tossed |
| Reel | zombie fisherman, barnacle | From 4 to 13 blocks: throws a line (warned 18 ticks), pulls the hunter in; a friend's blow cuts it. Closer: a lunge |
| Snap | foliaath, gum worm | Never moves from its place; snaps up who is within 3 blocks, chews, spits out |

**Wound**, one, when it takes hold, by family: undead Rot, frost Frost, flame Burn, forest Venom, void Unmoored, constructs Dent. Beasts Bleed only
when they shake: a fist does not cut.

**Numbers.** Blow 0.5, line 0.3, bites 0.12 to 0.15, hitting a friend 0.8 for both, a wall half of that. Rest 7 to 11 seconds.

**Switches.** With `mobs.grabs` off they still lunge and strike, and throw the hunter back instead of holding them.

**Not checked.** Creatures that steer themselves in their own code (gum worm, foliaath, barnacle) may fight the turning; the holding heights are
worked out from body size, not from their models, so a hunter may hang a little beside the hands.
