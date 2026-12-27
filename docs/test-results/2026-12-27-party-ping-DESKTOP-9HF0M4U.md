# Party ping, friend markers, head bar (point 5)

Testing PC, 27 December. Branch `claude/party-ping`, aeb515af, from 9a1b89e1 (2.79.2). As built: end of `docs/PARTY-PING.md` there.

**State 03:15: built; client self-test 458 passed, 0 failed (32 more than before). Still to come: server self-test, and two real clients.**
- The full server self-test ran out of memory while building all 48 gates at once, after 15 minutes. That is the test's size, not the ping: gate tests always run in portions. It is repeated that way.
- **Pictures looked at** (day, dark, large and small interface): marks, friends, head bar and edge arrows are clear; ten pings on one spot spread out with thin lines. At the largest interface size a mark for something behind you can lie under the chat.
- **Minimap:** the ping should show on Xaero's minimap by itself; not seen yet.
- **It touches two files of the story's builder:** `Net` (the new packets) and `StatusScreen` (a SETTINGS page on the Hunter Board). Look there first when merging.

**For the owner to choose:** the key is **Insert**, as every letter is taken in the pack.
