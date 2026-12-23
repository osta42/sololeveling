# Overhaul queue

The owner is lining up several overhauls, each from its own prompt. **Nothing here starts until the owner says so.** On their word a job is branched into its sessions.

| No. | Job | Prompt | State |
|---|---|---|---|
| 1 | Citadel interior | `docs/CITADEL_INTERIOR_BRIEF.md`, sessions in `docs/CITADEL_SESSIONS.md` | Ready |
| 2 | Citadel exterior | `docs/CITADEL_EXTERIOR_BRIEF.md` (original: `docs/CITADEL_EXTERIOR_ORIGINAL.md`) | Ready; starts after number 1's code split is merged |
| 3 | Meadow | Not written yet; material below | Waiting for its prompt |

**Where they touch**
- 1 and 2 both edit `Citadel.java`: number 1's split goes first. The interior job's Grounds session builds the courtyard and the glass garden's inside; number 2 builds the garden's outer shell.
- 2 and 3 meet at the foot of the rock and the causeway's south end. The meadow's code is in `Citadel.java` too (`outside`).
- All need a new world, so install them together.

## Material for number 3, the meadow
**From the owner's exterior prompt, section 12, word for word:**

> The castle must feel like it belongs in the surrounding landscape. Preserve the existing meadow setting, terrain character, and general road arrangement. Improve:
> - Natural rock outcrops.
> - Terrain transitions.
> - Boulders.
> - Vegetation around the platform.
> - Small elevation changes.
> - Moss and grass distribution.
> - Existing spruce groves.
> - Environmental transitions near the causeway.
>
> Avoid turning the meadow into an entirely different biome. Do not overcrowd the area with trees or decorations. The castle should remain the dominant visual feature.

**Already decided or built**
- The circular road round the castle goes (`docs/PAUSED-WORK.md`, item 4). The quote above says to keep the general road arrangement, so settle which one holds when the meadow prompt is written.
- That paused session's scope leaves out ruins, the Greywaste and the Citadel.
- No trees round the base of the rock.
- The foliage pass is built on `claude/crown-mountains-meadow-996490`, not merged. The meadow prompt should build on it, not repeat it.

**Weak points seen:** gold castle meadow against green valley (the foliage pass is meant to fix it); bare dirt steps on slopes; four straight roads; plain bridges and paths; steep bare stream banks; four inner camps designed against a wall that is gone.
