# Party ping, friend markers, head bar (point 5)

Testing PC, 27 December, 03:50. Branch `claude/party-ping`, **75f6a81a**, from 9a1b89e1 (2.79.2; it has no version number of its own yet). As built: end of `docs/PARTY-PING.md` there.

**Finished and passed. Not installed; it waits for the owner's yes.** Not run in the whole pack or with shaders yet: that comes with everything together on `claude/tonight`.

- **Server self-test: 1,072 passed, 0 failed** (aeb515af, gates: c3 only). Without a list of gates it ran out of memory building all 48 at once: the test's size, not the ping. Only the place of an arrow on the screen changed after it.
- **Client self-test: 458 passed, 0 failed** (75f6a81a), 32 more than before.
- **Two real clients: 18 of 18** (75f6a81a): head bar close by, marker behind a wall, ping on both screens through the wall, danger on a creature and gone with its death, a fallen friend, everything gone at once on leaving the party, and alone nobody else sees a ping.
- **On Xaero's minimap the ping shows by itself.**
- **Pictures looked at,** by day, in the dark, small and large interface: clear and readable. One fault found and mended: the arrow to a fallen friend behind you lay under the health bar.
- Left as it is: at the largest interface size a mark in the lower left can lie under the chat.

**Files of the story's builder that it touches:** `Net` (new packets) and `StatusScreen` (a SETTINGS page on the Hunter Board).

**For the owner to choose**
1. The key is **Insert**, as every letter is taken in the pack. A spare mouse button would work too.
2. The pack has Xaero's `tracked_players_in_world` on. With the Party Map add-on Xaero may then draw friends' heads in the world beside these markers. Proposal: switch that one off.

# For 10:30: what will not merge by itself
Tried without changing anything, at 03:45 (`git merge-tree`):

| Together | Conflicts |
|---|---|
| ping + story | `SelfTest`, `SoloLevelingClient`, `StatusScreen` |
| ping + scroll spells | `build.gradle` |
| wasteland + story | version files, both `build.gradle`, `HANDOFF`, `PROGRESS-LOG` |
| valley V1 + ping, story or wasteland | none so far |

The testing PC does the merge, as the note says.
