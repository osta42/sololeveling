# The made map's seed: 3220

Picked by Claude on 2027-01-01 (owner: "just find the best fit and continue the project"). The owner can change it until the first place is built on it.

24,000 seeds were looked through with the pack's terrain mods as they are; 10 had everything `NEEDS.md` section 4 asks for. The best four were to be looked at in real land; two were, and the choice was clear. The four places of 3220 were then photographed again with Streams Reflowing on: none is flooded, and Emptyfold gains a winding stream.

| Place | Where (x, z), ground | What is there |
|---|---|---|
| **Threescore** | -30141, -3165, y 65 | A wide green meadow by a lake, a wood on its north side, snowy high ground to the east |
| **Toll Pit** | -30274, -3488, y 84 | A steep stony rise 350 blocks from the town |
| **Emptyfold** | -25048, 1314, y 67 | A strip of dry grass with bare brown trees, water on both sides |
| **Madder** | -19275, -1500, y 66 | Thick wood under a cliff, water near; trees have to go for the town |
| **Casting Yard** | -13310, 850, y 112 | White and grey rock round orange and teal mineral pools, like a cold foundry; conifers about |
| **Camp at the wall** | -3108, -52, y 66 | Dry, level bushland where the King's Road meets the fog. Moved there from -3360, -420 and looked at by the builder of chapter 5 |

**The road** is about 35,000 blocks with every bend; the longest water on it is 96 blocks (near -26978, 576), the steepest bit is near -27746, -128, and it passes more than 60 kinds of land.

**Second best: 9260** (85.5 points of 100, against 85.8): a meadow of flowers by the sea for Madder, but Threescore in dull scrub and the Casting Yard up in snow and cloud.

## How it was found
`bash hollowcrown/tools/seed-finder.sh` (`SeedFinder*.java`): reads land and biomes of a seed without making its world, about 2,000 seeds a minute. Against really generated land it was right at every point looked at (192 heights and biomes in 12 chunks, seed 1). It was also right for 3220 itself (192 columns and 200 points, none wrong). It does not know the water that Streams Reflowing adds.

To look at a seed: `bash hollowcrown/tools/seed-finder.sh -PworldSeed=3220 -Pseeds=3220`, and for pictures `runShotsClient -Pseed=3220 -Pviews=... -Pland` (it waits until the land has come).
