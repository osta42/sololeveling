# The rock, the waterfall and the causeway (ext-rock, 2026-12-23)

Exterior brief, sections 10 and 11. Only `Crag.java` changed. Pictures: `docs/shots/hollow-crown/citadel-rock/`.

## What was built
- **Cliff.** Jointed rock instead of a drum: the ground outside the flat top is cut into cells about 7 across, each with a level top on one of a few shared heights. Spurs and bays follow each other all the way round, sheer in one place and a broken slope in the next. Soft beds are worn back a block, hard beds stand out over them. Fallen blocks at the foot.
- **Colour.** Goes by height, in beds that dip together: blackstone and deepslate low, tuff in the middle, stone and andesite above, cobbled where fractured, moss on the ledges. No earth shows down the face any more.
- **Top edge.** In places the rock comes up in front of the rim wall or through its foot, and shows through the lawn behind it. The wall has an outer parapet, a step behind it and a pier every 16 blocks. Its height is unchanged, except the two lantern piers where the causeway comes in (2 higher).
- **Ledge pines.** Small, bent outward, only on broad ledges 6 or more up; none at the foot.
- **Waterfall.** Same place. It comes down a cleft between two shoulders into a basin 8 above the meadow, then over that into the pool. The pool is closed all round, so it needs no brook. The path on top crosses the stream on slabs.
- **Causeway.** Same route, width, length and deck height. **The old arches were never open:** the old code filled them, so the causeway was a solid wall. They are now real pointed arches with a pale stone ring, buttressed piers, a corbelled course, a parapet with coping, lantern posts and a lamp in the tall arches. Where the ramp drops, the edge is now a stair, so it is walked and not jumped. End posts stand at the south end.

## Choices the owner can change
- Two-stage waterfall instead of one drop.
- Arches opened, which can be seen through and walked under.
- Parapet one half block higher, so a hunter is not knocked off so easily.
- Limits: rock over 5 high reaches 9.8 out (the brief says about 8 "in places", measured here from the old rim); low fallen rock reaches 12.0. Causeway details stand out 2 at most.

## Needed from others
- `ext-keep`: `Citadel.covers` from `rim <= 10` to `rim <= 13`, or explosions can break the foot of the rock. Asked, no answer seen yet.
- `valley-land`: told about the new foot, the closed pool and that `Crag.rock` is now dark at meadow level, which makes the meadow's boulders nearly black. The brook is theirs to remove.

## Tested
- **Castle unchanged:** old and new compared block for block over the whole Citadel. Nothing changed on any building. Beside the walls 33 lawn blocks swapped grass and moss. The rim wall, lawns and paths on top did change, as meant.
- **Way in:** every deck column from the gate to the road is solid at its old height with 5 clear above it, so nothing stands where the Gate Warden fights.
- **Rock:** no hole under the castle's ground, nothing hanging loose but one pine leaf.
- **Pictures:** 35 views in the light run, before and after.
- **Speed:** a chunk at the cliff takes about 1.9 ms of processor time to build, against 1.4 before; other chunks are the same.
- **Seeds:** the checksums of all 20 sites inside the region match on seeds 1 and 2.
- **Falls check:** 1203 of 1203 water columns wet, 68 of 68 drops whole, on both seeds.
- **Whole pack with shaders:** 10 views. The pack adds foam where the water lands in the basin and the pool. The pale blobs in three pictures are Bliss clouds, known from before.

## Not tested
- The Gate Warden fought on the new deck, and the ramp walked by a player (only checked block by block).
- Together with the other sessions' branches.
