# Calm rings: the Halemark and the Fallows

**Status: Solo Leveling 2.91.0, branch `claude/calm-rings` (from the installed `claude/dragon-pets`, 2.89.0). Server self-test 1,287 passed, 0 failed (without the sweep of the 48 gates, which this does not touch). Installed 2026-12-29 23:11 on the owner's yes, not yet played in the whole pack; the server still needs the jar. No new world needed.** Code: `CalmRings.java`.

The owner, 2026-12-29: "the starter ring is supposed to be super weak, even tho i am level 61 i cant have my weaker friends fight my hunts or calamities"; "once im at home in the halemark its supposed to be chill without anything being a threat, big mob or not"; "we just have to make the first ring and second a bit more accomodation"; from the Palereach inwards "basically no limiters". It also keeps a calm place for after the ending and for less skilled players.

**Before:** ordinary creatures already had the land's level, but hunts, calamities and rifts used only the hunter's: 73, 87 and 62 to 71 for a level 61 hunter standing on level 1 land.

| | Halemark (30,000 out and beyond) | Fallows (23,250 to 30,000) | Palereach and further in |
|---|---|---|---|
| Land level | 1 | 1 to 22 | 22 to 100 |
| Wild creatures | level 1, no affixes | never above the land's level (no surges) | as before |
| Big creatures in the open | none | none | as before |
| Hunts | none | the usual level for the hunter, at most the land's | as before |
| Calamities | none | none, an ordinary hunt instead | as before |
| Rifts | none | hunter's or land's rank, whichever is lower; never red, never a rank above; no creature above the land | as before |

- **Coming home:** an open hunt or rift ends within seconds, with a message and no break. A calamity, or a mark above level 22, also ends when it or its hunter enters the Fallows.
- **Pay:** a hunt or rift held down to the land pays by that level, so a strong hunter gains little from weak ones.
- **Already in the world:** a wild creature saved in these rings comes down to the land's level when its chunk loads; a big wild one goes. Not touched: named ones, tamed ones, leashed or ridden ones, a raid's or a camp's own.

**Choices of mine, easy to change (`CalmRings.java`):**
- "Big" is every elite and boss of the System's lists, and any hostile creature with more than 50 health or 10 damage before levels.
- Only creatures that come by themselves are stopped. Spawners, structures, summons and eggs work as before.
- Kept in both rings, at the land's level: Saint's Dragons (they are there to be tamed) and Alex's Caves' creatures (they live only in caves of their own).
- Dungeons, camps and the fixed gates are as before; some dungeons in the Halemark are level 10.
- The Nether under these rings is as before (level 9 below the Halemark).
