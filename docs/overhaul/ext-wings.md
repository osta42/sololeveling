# ext-wings: gatehouse, entrance hall, wings, south range, rear blocks, garden shell

Code: `CitadelWings.java`, `GlassHouse.java`, and one line in `Crag.grounds` after `Courtyard.column(...)`: `CitadelWings.courtFace(chunk, x, z);` (told to ext-rock). It lays masonry over the cloister roof, only into air.

## How a front is laid out
One function, `front(...)`, answers for both the wall's face and what stands out from it. Bays of six: a pier two wide on columns 0 and 1, the window on 3 and 4 (where it always was), jambs on 2 and 5. Every second pier is a great one: two out in its lower storeys, a small gabled head over the eaves. `side(...)` tells an open column which wall it stands beside; `turn(...)` mitres courses and eaves round a corner.

## Choices (all changeable)
- **Gatehouse:** pointed porch arch in two orders, pale stone only there; portcullis raised, with teeth; a battlement on the porch; a corbelled fighting gallery with loops, now running from tower to tower (it was 11 wide); two lamps.
- **Entrance hall:** keeps its coloured glass. Tall windows in two tiers with a carved transom, shafts and hoods; stepped piers; a steep gabled portal over the cloister roof. The gable hides the lowest rows of the two middle windows from outside; their glass is still there.
- **Wings:** one course at every floor, so the storeys can be counted. The second storey is the noble one, with shafts and hoods; the others are framed in the face only. Carved stones under the sills in the west wing, sunk panels in the east.
- **Side arms of the keep:** dressed as the great towers. Their tall windows keep the colours, because they light the keep's own hall.
- **South range, rear blocks:** same layout, weathered frames, no hoods.
- **Glass:** plain grey, without the kit's paler row, which looked like a shutter. In the game the lit rooms show through it.
- **Roofs:** coursed tiles, a crested ridge, coped gables with a mullioned light between two blind ones, small gables on the dormers. Purple is left on the gate and the entrance hall only.
- **Garden:** stone arcade with two broad pointed lights a side, corner buttresses, cornice and parapet, ribbed dome of light grey glass.

## Old faults mended
- The garden's wall ended three blocks under its dome, with open air between. Closed.
- The south range's upper floor had an opening in its east wall onto a ten-block drop (x 26 and 27, z 103 and 104). Walled up. The way on to the east wing beside it is as it was.
- The same doorway below was half blocked by the old plinth. Clear now.

## Tools
- `bash hollowcrown/tools/wings-look.sh <name> <columns> <views>`: as `look.sh`, with the cameras in `wings-views.txt`.
- `bash hollowcrown/tools/wings-check.sh <saved castle>`: rooms, window glass, ways through, how far details stand out.

## Tested
- **Against the castle of `citadel-interiors` at fc8dc19, block by block:** 0 of 291,016 room blocks changed, 0 of 3,758 window blocks moved (2,842 recoloured to grey), 0 of 3,086 blocks of doorway and passage closed, nothing new more than 2 out. Six inner wall blocks changed: the walled-up opening above.
- **Walking check of the whole castle, before and after:** the same rooms can be reached on every floor. Fewer squares outside, where piers now stand, and the four of the walled-up opening.
- **Checksums:** seeds 1 and 2 agree on all five Citadel sites.
- **Speed:** the whole castle builds in 250 ms, before 203 ms (best of twelve): about 50 ms over the entire castle.
- **Pictures in the game** (light run, no shaders), looked at from near and far, weak parts redone: `docs/shots/hollow-crown/citadel-wings`. Picture 0 is the old castle, drawn by the tool.


## Not tested, or left
- No pictures of my own with the whole pack and its shaders: my run was withdrawn from the queue on 2026-12-23, before it started, at the lead's request. The lead judges the shader look in the joint run on the joined castle (`hollowcrown/tools/joint-views.txt`: j04 gate, j08 and j09 wings, j10 garden, j11 courtyard, j27 garden inside). That run was still queued when this was written.
- Boss fights and the lift were not played. The code of both is untouched.
- The towers beside these parts still had their old walls when the pictures were taken.
- The gate's upper windows stand half a block off the arch's middle, as they always did: moving a window is not allowed.
