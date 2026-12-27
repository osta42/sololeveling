# Party ping 2.80.0, on 2.79.3, in the whole pack

Testing PC, 27 December, 05:05. `NEXT-FOR-THE-TESTING-PC.md` read as of 6d9b516c. Branch `claude/party-ping`, **d2c3c102**: `claude/gates-next` 9e2e0abf (which holds `claude/scroll-buff`) merged in, no conflict, version 2.80.0 in both places.

**Passed. Ready to install on the owner's yes, with one setting to change beside it (below).** It needs no other new jar; Party Map stays 1.0.0.

- **Server self-test: 1,076 passed, 0 failed. Client self-test: 458 passed, 0 failed** (e4e05c0a; after it only the whole-pack test was changed).
- **Two real clients with Xaero's Minimap, Party Map 1.0.0 and the pack's minimap settings: 18 of 18** (e4e05c0a).
- **The whole pack, alone on the PC, shaders on, Party Map 1.0.0 in it, a copy of a saved world:**
  - The ping key (Insert) pressed: the mark is on the ground, and on Xaero's minimap, and gone after its time. 7 of 7 on d2c3c102.
  - Head bar over a made-up friend close by, marker for one far off, both their pings: drawn, pictures looked at, clear.
  - On e4e05c0a also two gates won (one the world made itself, rank A, and d1), chests full, hunter home; all 16 bosses of other mods had their turn, no block changed.
  - No crash and no new error of ours in the log, against the runs of 26 and 27 December. The owner's world was only copied and is unchanged.
- The first try of the key found nothing to mark: the test's hunter looked over the treetops, and the game said so. The test now looks at the ground.

## Friends are shown twice: yes
Xaero's `tracked_players_in_world` draws the friend's head in the world, right where our marker and often the ping stand; the head covers part of the ping. Seen in the two-client pictures.
**Proposal: `tracked_players_in_world = false`** in `config/xaero/minimap/profiles/default.cfg` when 2.80.0 is installed. The heads on the minimap and the world map are other settings and stay. Not changed by me, and not tried with it off.

## Not looked at
Two real players in the whole pack (here the friends were made up; the two real clients ran in the light game).

