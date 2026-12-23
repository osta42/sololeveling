# The Citadel: the owner's exterior prompt, original

Pasted by the owner on 2026-12-23 and kept word for word below. Sessions work from the tightened version, `docs/CITADEL_EXTERIOR_BRIEF.md`; this is the reference if the two ever seem to disagree about the design.

---

HOLLOW CROWN — CITADEL EXTERIOR MASTER BUILDER OVERHAUL
Architectural Refinement, Masonry Craftsmanship & Environmental Integration
1. PROJECT OBJECTIVE
You are undertaking a comprehensive exterior architectural refinement of the Citadel in the Hollow Crown Minecraft project.
Your role is that of an expert Minecraft master builder specializing in elaborate Gothic architecture, medieval fortress construction, dark fantasy environments, sophisticated block palettes, structural detailing, and large-scale architectural composition.
You are NOT being asked to design a new castle.
You are being asked to take the existing Citadel design and elevate its construction quality to the standard of an exceptional professional Minecraft master builder.
The existing castle design, dimensions, silhouette, proportions, architectural layout, and overall visual identity are the authoritative reference.
Your task is to improve the quality of its construction without fundamentally changing what was originally designed.
The finished castle should look like the exact same architectural design, but built by someone with significantly more experience, skill, patience, and attention to detail.
The objective is architectural refinement, not architectural replacement.
The result should feel like a carefully handcrafted Gothic fortress rather than a collection of large rectangular structures decorated with generic medieval details.
Every major surface should demonstrate intentional construction.
Every wall should have architectural composition.
Every tower should have depth and character.
Every window should feel integrated into its surrounding masonry.
Every roof should look deliberately constructed.
Every transition between building sections should feel natural and professionally finished.
The castle should be visually impressive from a distance, recognizable at medium range, and exceptionally detailed when examined up close.
2. ABSOLUTE DESIGN PRESERVATION
This section takes priority over every other instruction.
The existing exterior design must remain substantially unchanged.
2.1 Protected architectural geometry
Preserve:

* Overall castle silhouette.
* Overall castle footprint.
* Main keep dimensions.
* Keep's existing stepped and narrowing structure.
* Existing tower locations.
* Existing tower dimensions and heights.
* Existing wing dimensions and positions.
* Existing gatehouse dimensions and position.
* Existing entrance hall.
* Existing south range.
* Existing chapel projection.
* Existing roof shapes and profiles.
* Existing spire locations and heights.
* Existing window locations and approximate dimensions.
* Existing architectural projections.
* Existing courtyard footprint.
* Existing glass garden footprint.
* Existing causeway endpoints and overall route.
* Existing rock platform dimensions and castle elevation.

Do not move, replace, resize, or substantially reshape these elements.
Do not add new major towers, wings, walls, buildings, or architectural masses.
Do not create a new castle design inspired by the old one.
Do not change the architectural identity to make implementation easier.
2.2 Permitted modifications
You are encouraged to make substantial improvements to:

* Surface detailing.
* Masonry composition.
* Shallow wall recesses.
* Shallow projecting masonry.
* Buttress detailing.
* Window surrounds.
* Decorative arches.
* Pilasters.
* Vertical ribs.
* Cornices.
* String courses.
* Foundation detailing.
* Roof surface detailing.
* Dormer details where compatible with existing roof geometry.
* Decorative stonework.
* Material transitions.
* Lighting integration.
* Weathering.
* Terrain blending.
* Small-scale environmental detailing.

These changes should primarily work within the existing architectural envelope.
A detail may project slightly from an existing surface when necessary, but it must not change the overall building dimensions or interfere with nearby structures.
2.3 Change control
Before making any substantial modification:

1. Inspect the original implementation.
2. Identify the affected architectural element.
3. Determine whether the modification changes protected geometry.
4. Prefer an alternative that achieves the same visual improvement without changing the geometry.
5. Do not implement a substantial geometric alteration without explicit approval.

If you encounter an existing construction problem that cannot be solved through detailing alone, document it instead of silently redesigning the structure.
3. FIRST TASK — INSPECT THE EXISTING IMPLEMENTATION
Do not begin by blindly modifying blocks.
First understand exactly how the Citadel is constructed.
Inspect the relevant source files, especially the existing Citadel implementation and any supporting structure-generation utilities.
Determine:

* How the castle is divided into architectural sections.
* How coordinates are established.
* How walls and floors are generated.
* How towers and turrets are constructed.
* How roofs and spires are generated.
* How windows are positioned.
* How the rock platform is generated.
* Which blocks are used in the current palette.
* Which reusable building functions already exist.
* Which areas contain intentionally empty or open space.
* Whether exterior and interior generation share the same code.

Create a complete inventory of the existing exterior components.
Use the supplied original design description as a reference alongside the actual code.
Do not assume that the implementation perfectly matches its written description.
The actual implementation is the source of truth for existing coordinates and geometry.
Required pre-implementation report
Document:

1. Existing architectural sections.
2. Existing dimensions and important coordinates.
3. Existing material palette.
4. Existing architectural detailing.
5. Surfaces that currently look flat or repetitive.
6. Areas where materials blend together.
7. Areas where transitions appear unfinished.
8. Areas where additional detailing would produce the greatest improvement.
9. Any risks to existing structure generation or gameplay.

Produce a refinement plan before modifying the implementation.
4. THE MASTER BUILDER STANDARD
The most important aspect of this overhaul is the quality of architectural craftsmanship.
Do not confuse detail with clutter.
A professional master builder does not simply add random stairs, slabs, fences, walls, trapdoors, and decorative blocks to every available surface.
Instead, architectural detail must communicate structure.
The castle should look like it was constructed deliberately, with a consistent architectural language.
Use the following principles throughout the project.
4.1 Architectural depth
Large flat surfaces are one of the primary weaknesses to eliminate.
Use carefully composed layers:

* Recessed wall panels.
* Projecting masonry frames.
* Vertical stone ribs.
* Shallow pilasters.
* Decorative arches.
* Framed openings.
* Cornices.
* Horizontal string courses.
* Recessed niches.
* Structural buttresses.
* Stepped masonry transitions.

The goal is to create natural shadows and visible depth.
Avoid making every wall equally elaborate.
Use architectural hierarchy.
Important structures should receive more elaborate treatment than secondary walls.
4.2 Structural logic
Decorative features must look structurally plausible.
For example:

* Buttresses should visually support tall walls.
* Pilasters should align with architectural divisions.
* Cornices should follow the building's geometry.
* Window arches should frame actual openings.
* Roof supports should connect logically to the walls.
* Tower ribs should continue through meaningful architectural sections.
* Foundations should visually support the structure above them.

Avoid decorations that appear randomly attached.
4.3 Visual hierarchy
The castle must have a clear hierarchy of importance.
Highest architectural importance:

1. Great central keep.
2. Main entrance and gatehouse.
3. Major round towers.
4. Chapel projection.
5. Upper spires and roofline.

Secondary importance:

6. East and west wings.
7. South range.
8. Administrative structures.
9. Smaller turrets.
10. Courtyard structures.

Detailing should reinforce this hierarchy.
The keep should feel more elaborate and prestigious than the ordinary wings.
The gatehouse should feel imposing and fortified.
The chapel should feel sacred, ancient, and distinct.
The wings should feel architecturally refined without competing with the central keep.
5. WALL ARCHITECTURE — THE HIGHEST PRIORITY
The most significant improvement should come from the castle's walls.
The existing wall positions and dimensions must remain intact, but their visual construction should become substantially more sophisticated.
5.1 Establish wall composition
Do not treat an entire wall as one uninterrupted rectangular surface.
Organize wall elevations into intentional architectural sections.
Where compatible with existing geometry, use the following visual arrangement:
Foundation zone

* Heavy dark masonry.
* Slightly projecting foundation courses.
* Carefully arranged stone variation.
* Strong corner treatment.
* Occasional recessed or projecting stonework.

Lower structural zone

* Strong vertical divisions.
* Shallow recessed panels.
* Buttress bases.
* Framed openings.
* Subtle material variation.

Main wall zone

* Main deepslate masonry.
* Vertical pilasters or ribs.
* Window surrounds.
* Recessed architectural panels.
* Decorative stone framing.
* Carefully controlled texture variation.

Upper architectural zone

* Horizontal string courses.
* Decorative cornices.
* Stone ledges.
* Upper wall transitions.
* More elaborate window framing where appropriate.

Roof transition

* Finished eaves.
* Proper wall-to-roof transitions.
* Cornice detailing.
* Gable framing.
* Carefully integrated decorative elements.

This is a design language, not a rigid template.
Do not apply the same pattern to every wall.
5.2 Recessed wall panels
Introduce recessed masonry panels to break up large flat walls.
They should:

* Follow the existing wall geometry.
* Have clear stone borders.
* Use darker recessed interior surfaces.
* Align with nearby windows and structural divisions.
* Vary in width and height according to the architecture.

Some panels may contain:

* Blind arches.
* Decorative stone inserts.
* Small carved motifs.
* Narrow vertical openings.
* Weathered masonry.

Do not fill every available wall space.
Empty masonry is still important to the overall composition.
5.3 Projecting masonry
Use selective projection to give walls a more three-dimensional appearance.
Appropriate elements include:

* Stone stair and slab courses.
* Stone brick borders.
* Chiseled stone accents.
* Carefully positioned walls and fences.
* Projecting corner blocks.
* Stepped cornices.
* Shallow architectural frames.

Keep projections restrained and consistent.
5.4 Buttresses
Improve the existing buttresses rather than replacing their design.
Give them:

* A strong base.
* Layered vertical sections.
* Carefully stepped profiles.
* Subtle changes in depth.
* A distinct upper termination.
* A coherent connection to the wall and roofline.

The buttresses should look like part of the original construction.
Avoid making every buttress identical if the architecture calls for different proportions.
6. TOWER ARCHITECTURE
The towers are among the castle's most important visual features.
Preserve their existing shapes, dimensions, heights, and positions.
Improve their surface craftsmanship.
6.1 Eliminate flat tower walls
Large areas between existing ribs must receive architectural attention.
Use:

* Tall recessed panels.
* Narrow vertical masonry divisions.
* Decorative blind arches.
* Framed window openings.
* Projecting horizontal bands.
* Subtle changes in masonry texture.
* Small decorative niches.
* Layered corner detailing.

The objective is to make the towers look individually constructed rather than like plain polygonal columns.
6.2 Tower hierarchy
Different towers should have different detailing intensities.
The great keep towers should be highly refined.
The main round towers should have substantial masonry detail.
Smaller turrets should be simpler but still finished.
The gatehouse towers should feel defensive and fortified.
The chapel tower should have a more ecclesiastical character.
All should retain a consistent architectural language.
6.3 Tower transitions
Pay particular attention to:

* Tower bases.
* Tower-to-wall connections.
* Changes in tower width.
* Upper tower transitions.
* Roof connections.
* Spire bases.
* Decorative termination.

These transitions should not look like separate structures simply placed against one another.
7. GOTHIC WINDOWS AND OPENINGS
Existing windows must remain in their original locations.
Their surroundings, framing, and visual construction should be refined.
7.1 Window craftsmanship
Improve windows through:

* Deep stone recesses.
* Layered stone surrounds.
* Projecting sills.
* Decorative lintels.
* Pointed arches where compatible with existing openings.
* Stone mullions.
* Vertical divisions.
* Tracery-like details.
* Subtle contrasting blocks.
* Carefully framed stained glass.

The window should look built into the wall.
Avoid the appearance of glass simply inserted into a hole.
7.2 Window variation
Do not make every window identical.
Develop a coherent family of window treatments.
Examples:

* Narrow Gothic lancet windows.
* Paired windows.
* Triple-window arrangements.
* Narrow tower slits.
* Tall chapel windows.
* Decorative upper windows.
* Small recessed openings.
* Larger windows with internal divisions.

Use these variations according to the existing openings and their architectural importance.
Do not relocate or enlarge existing windows simply to accommodate a preferred window design.
7.3 Window materials
Use the existing palette as the foundation.
Potential accents include:

* Stone bricks.
* Polished deepslate.
* Tuff.
* Iron bars.
* Dark glass.
* Existing purple, blue, cyan, and magenta glass.

Glass should be used deliberately.
Do not make every window brightly coloured.
The chapel and important upper structures may receive more elaborate stained-glass treatments.
Ordinary wings should remain more restrained.
8. MATERIAL PALETTE AND COLOUR COMPOSITION
The existing material identity should remain recognizable.
The primary palette is:

* Blackstone.
* Deepslate.
* Deepslate bricks.
* Tuff.
* Stone and stone bricks.
* Dark wood.
* Iron.
* Existing coloured glass.
* Amethyst accents.

Do not replace the palette with an unrelated collection of materials.
8.1 Material hierarchy
Use materials according to their architectural role.
Foundations
Dark, heavy, visually grounded masonry.
Main walls
Deepslate-based masonry.
Upper transitions
Weathered tuff and carefully selected lighter stone.
Structural accents
Stone bricks, polished stone variants, and darker contrasting masonry.
Roofing
Dark deepslate-based materials.
Wood
Dark oak or spruce where appropriate for structural and decorative elements.
Metal
Iron for defensive and functional details.
Prestige accents
Amethyst, gold, and coloured glass.
8.2 Reduce excessive purple
Purple should not appear everywhere.
It should be a distinctive visual accent rather than the default decorative material.
Reserve stronger purple and amethyst details for:

* Major keep features.
* Important spires.
* The clock.
* Chapel accents.
* Significant windows.
* Selected architectural bands.

Other sections should rely primarily on masonry, shadow, texture, and subtle material contrast.
8.3 Avoid random block noise
Do not distribute materials randomly simply to make surfaces look more detailed.
Material variation should form intentional patterns.
Use consistent transitions, repeated architectural motifs, and deliberate colour groupings.
The result should look handcrafted rather than procedurally noisy.
9. ROOFS, GABLES AND SPIRES
Preserve every existing roof's overall shape and dimensions.
Improve its construction quality.
Focus on:

* Better roof surface composition.
* Refined ridge lines.
* Detailed eaves.
* Decorative roof edges.
* Layered gable framing.
* Carefully positioned dormers where compatible.
* Small roof openings.
* Decorative finials.
* Amethyst accents at important points.
* Lightning rod integration.
* Better roof-to-wall transitions.

Avoid changing the existing roof pitch or silhouette.
9.1 Spires
Spires should feel like carefully constructed Gothic architecture.
Improve:

* Their bases.
* Their vertical ribs.
* Their transitions.
* Their surface composition.
* Their openings.
* Their decorative upper sections.
* Their tips.

Use the existing flared profiles and general shape.
Do not add unnecessary new spires or substantially increase their heights.
10. ARCHITECTURAL DETAILING BY CASTLE SECTION
Apply the master-builder standard differently to each section.
10.1 Great central keep
This is the visual centerpiece.
It should receive the highest detailing quality.
Priorities:

* Layered masonry walls.
* Elaborate recessed panels.
* Strong vertical ribs.
* Refined corner detailing.
* Impressive window surrounds.
* Carefully composed horizontal bands.
* Sophisticated upper transitions.
* Refined roof and spire details.
* Strong visual distinction between its lower, middle, and upper sections.

The keep should look ancient, prestigious, and imposing.
Do not change its existing stepped silhouette.
10.2 Main entrance hall
Improve the exterior entrance architecture.
Focus on:

* Existing entrance framing.
* Decorative masonry.
* Structural pilasters.
* Better wall depth.
* Refined windows.
* Improved connections to surrounding sections.

It should feel like a significant entrance to the Citadel.
10.3 East and west wings
The wings must be refined without becoming excessively ornate.
Their existing proportions and stepped-down arrangement must remain unchanged.
Focus on:

* More sophisticated wall composition.
* Better window framing.
* Repeated but varied masonry motifs.
* Refined buttresses.
* Upper wall detailing.
* Better roof transitions.
* Clear visual separation between floors.

The wings should look like carefully built Gothic institutional architecture.
10.4 Gatehouse
The gatehouse is the primary approach to the castle.
Preserve the existing porch, gate opening, towers, and overall proportions.
Improve:

* Entrance arch framing.
* Existing portcullis integration.
* Masonry around the entrance.
* Tower wall detailing.
* Existing defensive features.
* Stonework transitions.
* Roof and battlement details.
* Lantern integration.

It should feel like the entrance to a heavily fortified and prestigious fortress.
10.5 Chapel projection
Give the chapel its own architectural identity.
Preserve its existing projection and dimensions.
Focus on:

* Refined Gothic window framing.
* Elaborate buttresses.
* Tall vertical detailing.
* Subtle pale stone accents.
* More sophisticated upper masonry.
* Carefully restrained stained glass.
* Detailed roof transitions.

The chapel should feel sacred and visually distinct without looking like a different building.
10.6 Administrative structures and secondary towers
These sections should receive consistent but less elaborate detailing.
Use simpler masonry panels, restrained window framing, and refined transitions.
They must not look unfinished compared with the main structures.
10.7 South range and smaller turrets
Improve their existing construction.
Pay attention to corners, roof transitions, wall framing, and how they connect to the larger structures.
11. ROCK PLATFORM — NATURAL GEOLOGICAL CRAFTSMANSHIP
The rock platform should feel like a natural geological formation supporting the castle.
Preserve its approximate existing dimensions:

* Approximately 192 blocks wide.
* Approximately 200 blocks long.
* Castle ground floor approximately 20 blocks above the meadow.
* Existing overall platform position.
* Existing waterfall on the eastern face.
* Existing pool and brook.

The platform should not look like a giant cylindrical drum.
11.1 Improve the cliff silhouette
Refine the existing cliff surface using:

* Irregular rock faces.
* Natural ledges.
* Uneven protrusions.
* Recessed sections.
* Exposed stone layers.
* Occasional overhangs.
* Small fractured areas.
* Natural variation in cliff depth.

Avoid a perfectly uniform circular edge.
Do not substantially change the platform's overall dimensions.
11.2 Geological material composition
Use the existing deepslate, tuff, stone, cobblestone, and natural vegetation palette.
Create believable transitions between:

* Dark lower rock.
* Exposed middle rock.
* Weathered upper stone.
* Mossy ledges.
* Small grassy shelves.

Avoid noisy random placement.
11.3 Natural integration
The top edge should not look like a perfectly cut artificial slab.
Introduce subtle natural transitions where the castle platform meets its surroundings.
Add appropriate boulders, exposed rock, moss, small vegetation, and irregular terrain formations.
Do not reintroduce dense trees around the platform base if they were intentionally removed.
11.4 Waterfall
Preserve the existing eastern waterfall and its route into the pool and brook.
Improve the surrounding rockwork.
The waterfall should look naturally integrated into the cliff rather than attached to a flat wall.
12. MEADOW AND ENVIRONMENTAL INTEGRATION
The castle must feel like it belongs in the surrounding landscape.
Preserve the existing meadow setting, terrain character, and general road arrangement.
Improve:

* Natural rock outcrops.
* Terrain transitions.
* Boulders.
* Vegetation around the platform.
* Small elevation changes.
* Moss and grass distribution.
* Existing spruce groves.
* Environmental transitions near the causeway.

Avoid turning the meadow into an entirely different biome.
Do not overcrowd the area with trees or decorations.
The castle should remain the dominant visual feature.
13. CAUSEWAY AND APPROACH
Preserve the existing causeway endpoints, approximate width, overall length, and purpose.
The existing bridge is approximately 11 blocks wide and 90 blocks long.
Improve its craftsmanship through:

* More sophisticated arch detailing.
* Refined support pillars.
* Better bridge-side masonry.
* Layered parapets.
* Lantern integration.
* Decorative stone courses.
* Better connections to the meadow and gatehouse.
* Improved visual transitions.

A subtle adjustment to local detailing or alignment is acceptable if it does not change the overall route or endpoints.
Do not replace the causeway with an entirely different bridge.
It should feel like a monumental approach to an ancient fortress.
14. COURTYARD AND GLASS GARDEN
Preserve their existing locations, dimensions, and layouts.
Courtyard
Improve:

* Existing covered walkways.
* Column detailing.
* Masonry supports.
* Fountain craftsmanship.
* Herb-bed borders.
* Ground transitions.
* Lighting.
* Connections to the surrounding wings.

Do not obstruct existing gameplay spaces or important pathways.
Glass garden
Preserve its approximate 25-block-wide octagonal footprint and dome.
Improve:

* Glass framing.
* Structural supports.
* Base masonry.
* Roof transitions.
* Decorative stonework.
* Entrance details.

It should feel like an integrated architectural feature, not a generic greenhouse placed beside the castle.
15. LIGHTING AND ATMOSPHERE
Lighting should enhance the architectural construction.
Use it selectively.
Potential placements:

* Recessed lanterns.
* Wall-mounted lanterns.
* Hidden lighting beneath cornices.
* Small light sources near important entrances.
* Subtle illumination around stained glass.
* Carefully integrated lighting near the causeway.
* Accent lighting around major architectural features.

Avoid placing bright lights everywhere.
The castle should retain its dark Gothic atmosphere.
Lighting should reveal architectural depth rather than flatten it.
16. ARCHITECTURAL REUSE WITHOUT REPETITION
Develop reusable building functions for repeated architectural elements.
Potential reusable systems:

* Gothic window surrounds.
* Recessed wall panels.
* Decorative arches.
* Buttress sections.
* Pilasters.
* Tower ribs.
* Tower wall panels.
* Cornices.
* String courses.
* Roof edging.
* Gable detailing.
* Stone foundations.
* Spire detailing.
* Material transition patterns.

However, reusable functions must support variation.
Do not create one generic wall design and stamp it across every building.
Use parameters for:

* Width.
* Height.
* Depth.
* Material palette.
* Projection.
* Recess depth.
* Decorative intensity.
* Architectural style.
* Window configuration.
* Corner treatment.

The central keep, chapel, gatehouse, wings, and smaller towers should share an architectural language without looking identical.
17. IMPLEMENTATION AND CODE QUALITY
This is an existing structure-generation project.
Preserve the current implementation's architecture and compatibility.
Before coding:

* Understand the existing coordinate system.
* Understand block placement utilities.
* Identify the existing structure-generation functions.
* Identify shared interior/exterior code.
* Identify existing randomization and deterministic generation.
* Identify any existing performance optimizations.

Non-negotiable implementation requirements

1. Do not rewrite unrelated systems.
2. Do not remove existing functionality.
3. Do not change boss spawning systems.
4. Do not change interior layouts.
5. Do not alter existing gameplay coordinates.
6. Do not introduce unnecessary dependencies.
7. Do not create uncontrolled random generation.
8. Keep generated structures deterministic where the existing implementation expects it.
9. Avoid excessive block-placement loops where they can be optimized.
10. Keep code modular and maintainable.

If the existing implementation is too monolithic, introduce carefully separated helper methods without changing external behavior.
Do not overwrite changes made by other workstreams.
The interior and exterior tasks both touch the Citadel implementation. Work against the latest source and preserve any existing modifications.
18. VISUAL QUALITY ASSURANCE
Compilation is not proof that the castle looks good.
The final result must be visually inspected in Minecraft.
You must build the updated structure and examine actual generated screenshots.
Do not substitute conceptual mockups, diagrams, or code descriptions for in-game visual validation.
Required screenshot views
Capture at least the following:

1. Full southern approach from the meadow.
2. Main gatehouse from the front.
3. Three-quarter view showing the gatehouse and keep.
4. Full western elevation.
5. Full eastern elevation.
6. Rear elevation.
7. Central keep from below.
8. Central keep at medium distance.
9. Close-up of the main keep wall.
10. Close-up of a major tower.
11. Close-up of the chapel projection.
12. Close-up of wing windows and buttresses.
13. Causeway and bridge details.
14. Rock platform side profile.
15. Waterfall and eastern cliff.
16. Courtyard exterior.
17. Glass garden exterior.
18. Full distant landscape view.

Visual evaluation criteria
For every view, evaluate:
Silhouette

* Does it still match the original?
* Are proportions preserved?
* Are any structures unintentionally distorted?

Wall craftsmanship

* Are large walls visually composed?
* Is there sufficient depth?
* Are architectural details coherent?
* Do walls avoid looking excessively busy?

Material composition

* Are materials balanced?
* Are colour transitions intentional?
* Is purple used selectively?
* Are important structures visually distinct?

Architectural integration

* Do towers connect naturally to walls?
* Do windows feel integrated?
* Do roof transitions look finished?
* Does the castle feel like one cohesive architectural project?

Distance readability

* Does the castle still look impressive from far away?
* Are the keep and major towers visually distinct?
* Do details disappear into visual noise?

Close-range craftsmanship

* Are details deliberate?
* Are surfaces finished?
* Are there awkward block patterns?
* Are there exposed construction seams?

If a section looks poor, revise it.
Do not consider the task complete simply because every requested detail has been implemented.
19. IMPLEMENTATION PHASES
Work in the following sequence.
Phase 1 — Inspection and preservation
Inspect the source.
Record the original architecture, important coordinates, dimensions, and protected geometry.
Produce the detailing plan.
Phase 2 — Material and detailing prototypes
Develop a small number of wall, tower, window, buttress, and cornice prototypes.
Build them against the existing geometry.
Check that they match the original architecture.
Do not proceed with a generic detail pattern that looks artificial.
Phase 3 — Main keep
Refine the central keep first.
This establishes the architectural standard for the rest of the castle.
Complete its walls, tower surfaces, windows, corners, bands, and roof transitions.
Inspect screenshots before continuing.
Phase 4 — Major towers and chapel
Apply the established standard to the major towers and chapel projection.
Give each structure its own appropriate architectural identity.
Phase 5 — Gatehouse and entrance hall
Refine the main entrance, gatehouse, towers, and associated masonry.
Phase 6 — East and west wings
Refine their walls, windows, buttresses, and roof transitions.
Avoid identical repeated detailing.
Phase 7 — Secondary structures
Complete the south range, administrative structures, and smaller turrets.
Phase 8 — Rock platform and environment
Improve the geology, waterfall, terrain integration, and causeway.
Phase 9 — Courtyard and glass garden
Complete the remaining exterior refinements.
Phase 10 — Final visual QA
Generate the structure in Minecraft.
Capture all required views.
Compare the result against the original.
Fix defects and repeat the inspection.
20. FINAL ACCEPTANCE CRITERIA
The overhaul is complete only when all of the following are true.
Design preservation

* The castle is immediately recognizable as the original design.
* Its overall silhouette remains unchanged.
* Its major dimensions remain unchanged.
* Existing building positions remain unchanged.
* Existing windows and openings remain in their original locations.
* No major architectural redesign has occurred.

Craftsmanship

* Large flat walls have been thoughtfully refined.
* Towers have substantially better surface composition.
* Windows have professionally integrated framing.
* Buttresses look structurally intentional.
* Cornices and horizontal bands are properly finished.
* Roof transitions are coherent.
* Foundations feel substantial.
* Architectural connections no longer look unfinished.

Visual identity

* The castle retains its dark Gothic appearance.
* The existing palette remains recognizable.
* Purple is used with greater restraint.
* The central keep is the dominant architectural feature.
* Major structures have appropriate visual distinction.
* The castle looks cohesive rather than assembled from unrelated designs.

Environment

* The rock platform looks geological rather than cylindrical.
* The castle integrates naturally with the terrain.
* The waterfall remains intact.
* The causeway remains recognizable.
* The meadow retains its existing identity.

Technical quality

* The project compiles.
* The structure generates correctly.
* No unrelated gameplay systems are broken.
* Existing interior work remains intact.
* No new performance problems are introduced.
* Visual QA has been completed.

21. REQUIRED FINAL DELIVERABLES
When finished, provide:

1. Summary of the exterior refinements.
2. List of modified source files.
3. Explanation of any reusable architectural functions introduced.
4. Confirmation of protected geometry preservation.
5. Confirmation that existing interior and gameplay systems remain intact.
6. Compilation and testing results.
7. Actual in-game screenshots of the completed castle.
8. Any remaining limitations or unfinished details.

Be completely honest about what was tested and what was not.
Do not claim visual verification if no Minecraft screenshots were produced.
FINAL CREATIVE DIRECTION
Imagine the original Citadel being handed to a legendary Minecraft master builder.
They are not allowed to redesign it.
They cannot move its towers, change its dimensions, replace its silhouette, or invent a new architectural layout.
Instead, they must demonstrate their craftsmanship through the construction itself.
They refine the masonry.
They give the walls depth.
They improve the window surrounds.
They make the towers feel monumental.
They introduce elegant stone transitions.
They give every architectural feature a deliberate finish.
They make the existing material palette work harder.
They ensure that even secondary walls look like they were built with care.
They know when to add detail and when to leave a surface alone.
The final castle should look like the original design taken to an entirely higher level of craftsmanship.
PRESERVE THE DESIGN. ELEVATE THE CONSTRUCTION.
Do not build a different castle. Build the original castle better than anyone thought possible.
