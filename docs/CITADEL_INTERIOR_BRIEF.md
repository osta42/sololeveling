# The Citadel: the owner's interior brief

Pasted by the owner on 2026-12-23 and kept word for word below. What was agreed on top of it (order of work, room ranking, small exceptions) is in `docs/PAUSED-WORK.md`, item 1; where the two differ, that file wins.

---

HOLLOW CROWN — THE CITADEL
MASTER INTERIOR REDESIGN & GAMEPLAY OVERHAUL
PROJECT OBJECTIVE
Transform the existing Citadel into an extraordinarily detailed, immersive, dark-fantasy dungeon experience.
The objective is to overhaul the interior architecture, room identities, environmental storytelling, exploration, combat encounters, loot distribution, atmosphere and visual variety while preserving the existing Citadel's fundamental architecture and all systems that depend on it.
The Citadel should feel like an enormous abandoned royal-medical-research complex that has been corrupted, occupied, abandoned and partially reclaimed by nature.
Players should feel as though they are exploring a place that once had an actual purpose, housed hundreds of people, conducted forbidden experiments, treated the wounded, protected royalty and concealed something ancient beneath its foundations.
This is not a generic dungeon.
It is a major Hollow Crown landmark and should be one of the most memorable exploration and combat experiences in the entire modpack.
THE CORE DESIGN PRINCIPLE: PRESERVE THE STRUCTURE. REINVENT THE INTERIOR. EXPAND THE EXPERIENCE.
PHASE 0 — INSPECT THE EXISTING IMPLEMENTATION
Before changing anything, thoroughly inspect the existing project.
Do not begin implementation based solely on this document.
Identify:

* The Citadel's structure-generation files.
* All existing room templates, palettes and room-placement systems.
* Existing coordinates, bounding boxes and dimensions.
* Boss spawning and encounter initialization code.
* Mob spawning and placement logic.
* Loot tables and container placement.
* Doorways, staircases, corridors and floor transitions.
* Existing structure connections and world-generation dependencies.
* Any special blocks, triggers, hidden mechanisms or interactable objects.
* Existing lighting, decoration and environmental effects.
* Any existing progression or access restrictions.

Create an inventory of the existing implementation before editing.
For each room, record:

1. Its location and floor.
2. Its current purpose.
3. Its dimensions.
4. Its entrances and exits.
5. Its existing functional blocks or interactions.
6. Whether it contains any gameplay-critical elements.
7. What can be changed safely.

Identify all existing boss spawn positions and the exact code responsible for spawning and initializing them.
Do not assume that visual coordinates and gameplay coordinates are interchangeable. Verify the implementation.
Produce a proposed change plan before making structural changes.
PHASE 1 — NON-NEGOTIABLE STRUCTURAL PRESERVATION
The current Citadel floor plan is the foundation of this entire project.
The following elements must remain fixed unless explicit approval is obtained:

* Overall Citadel footprint.
* Main building silhouette.
* Central octagonal keep.
* Two south-running wings.
* Courtyard between the wings.
* Southern gatehouse.
* South range connecting the wings and gatehouse.
* Existing tower locations and shapes.
* Existing floor elevations.
* Existing room positions and structural boundaries.
* Existing main doors and entrance locations.
* Existing major staircases.
* Existing stair connections and movement routes.
* Existing vault entrance mechanism.
* Existing glass garden location.
* Existing causeway.
* Existing boss encounter locations and their required arena space.

Do not rebuild the Citadel from scratch.
Do not replace the existing floor plan with a new linear dungeon.
Do not move the wings, towers, gatehouse, keep or courtyard.
Do not relocate existing bosses.
Do not change boss spawning conditions, spawn coordinates, encounter identifiers, initialization logic or associated gameplay triggers.
Do not alter the lift stone or its hidden-vault activation mechanism.
Do not break existing structure-generation integrations.
What can be redesigned
The following are explicitly available for substantial redesign:

* Internal room layouts.
* Room decoration and furniture.
* Interior wall detailing and depth.
* Ceilings and ceiling ornamentation, provided floor heights remain unchanged.
* Pillars, arches and structural detailing.
* Lighting and atmosphere.
* Alcoves and recesses.
* Internal balconies and galleries.
* Shelving, storage and display systems.
* Ruined and damaged interior sections.
* Overgrown vegetation.
* Room-specific environmental storytelling.
* Internal encounter spaces that do not interfere with reserved boss arenas.
* Non-critical internal partitions.
* Hidden passages and secret rooms where they fit existing geometry.
* Loot placements and container locations.
* Non-disruptive enemy placements.

If an existing room is too small for its intended new purpose, redesign its internal arrangement rather than moving its exterior walls.
Any proposed change that affects a protected element must be documented and presented for approval before implementation.
PHASE 2 — ARCHITECTURAL IDENTITY
Overall atmosphere
The Citadel should communicate three overlapping identities:

1. A once-grand royal stronghold.
2. An enormous medical and research institution.
3. A forbidden place that has suffered a catastrophic supernatural corruption.

The building must still look like one coherent architectural complex.
Use a consistent architectural language across the entire structure:

* Gothic arches.
* Tall stone pillars.
* Recessed windows.
* Heavy wooden doors.
* Ornate stone frames.
* Carved decorative supports.
* Dark timber ceilings.
* Elaborate floor patterns.
* Damaged stained glass.
* Ancient banners.
* Gold and metal ornamentation.
* Stonework with visible age and weathering.

Suggested material language
Use existing modpack blocks where appropriate.
Primary materials:

* Deepslate bricks.
* Stone bricks.
* Cracked stone bricks.
* Blackstone.
* Tuff and polished tuff.
* Dark oak.
* Spruce.
* Dark prismarine.
* Iron bars.
* Chains.
* Lanterns.
* Candles.
* Copper details.
* Gold ornamentation.
* Appropriate stained glass.

Use lighter stone, marble-like materials and gold sparingly in historically prestigious areas.
Use darker stone, iron, chains and damaged materials in abandoned and corrupted areas.
Do not make every room uniformly dark.
The visual experience should contain contrast: beautiful historical architecture, warm inhabited spaces, cold abandoned corridors, unnatural research chambers and deeply corrupted locations.
PHASE 3 — ELIMINATE REPETITIVE ROOMS
This is the most important interior design objective.
The existing wing system contains 68 rooms, but only a small number of room designs are reused repeatedly.
That must change.
Every room should have a distinct identity, even when several rooms serve the same general purpose.
Do not simply rotate the same template or replace its floor material.
Meaningful variation must include differences in:

* Room composition.
* Furniture placement.
* Ceiling design.
* Wall decoration.
* Lighting.
* Architectural features.
* Damage patterns.
* Environmental storytelling.
* Loot placement.
* Enemy composition.
* Exploration opportunities.

Create a room-specific design for every room where practical.
For rooms that are too small to justify completely different architecture, introduce several meaningful variants and assign them according to the room's position and purpose.
Room design rules
Every room must have:

1. A recognizable visual identity.
2. A clear architectural purpose.
3. A deliberate lighting arrangement.
4. Environmental details that communicate its history.
5. A reason to explore it.
6. A loot or gameplay purpose where appropriate.

Avoid empty rooms containing only a few randomly placed decorations.
Avoid filling every room with mobs and containers.
Negative space is important. Some rooms should be quiet, beautiful and unsettling.
PHASE 4 — WEST WING: THE HEALING QUARTER
The west wing should represent the medical history of the Citadel.
It was once responsible for treating soldiers, nobles, civilians and victims of supernatural incidents.
It should gradually transition from relatively ordinary medical facilities into increasingly disturbing and abandoned treatment spaces as players explore deeper into the wing.
Storey 1 — Public medical facilities
Healing A: Infirmary Ward
Create a large institutional infirmary.
Features:

* Multiple individual patient beds.
* Curtains and privacy partitions.
* Medical supply cabinets.
* Wooden bedside tables.
* Medical instruments.
* Washbasins.
* Lanterns and wall lighting.
* Old medical records.
* Abandoned patient belongings.

Gameplay:

* Basic enemy patrols.
* Small amounts of medical and general loot.
* Several environmental storytelling details.

Healing B: Examination Rooms
This should contain several smaller examination spaces.
Features:

* Individual examination tables.
* Instrument cabinets.
* Diagnostic equipment.
* Medical charts.
* Small storage spaces.
* Dividing walls.
* Different examination-room arrangements.

Make each examination room visually distinct.
Healing C: Kitchen and Dining
Create an abandoned institutional kitchen and dining facility.
Features:

* Large cooking stations.
* Furnaces and food preparation counters.
* Storage cupboards.
* Shelves.
* Dining tables.
* Hanging cookware.
* Pantry storage.
* A small service area.

Gameplay:

* Food supplies.
* Kitchen-related loot.
* Possible environmental clues about the final days of the Citadel.

Storey 2 — Treatment and recovery
Healing A: Treatment Facilities
A more specialized treatment area.
Features:

* Individual treatment stations.
* Medical storage.
* More advanced instruments.
* Private treatment partitions.
* Supply cabinets.

Healing B: Recovery Suites
Create private recovery rooms.
Each suite should feel individually occupied.
Include:

* Different furniture arrangements.
* Personal belongings.
* Patient notes.
* Small storage chests.
* Decorative details.
* Different levels of decay.

Healing C: Guest Rooms
These rooms were designed for visiting nobles, physicians and important guests.
Use richer furniture, better materials, private storage and more elaborate decoration.
Storey 3 — Advanced medical facilities
Healing A: Surgery
This should be one of the most visually distinctive rooms in the west wing.
Create:

* A central operating theatre.
* Elevated observation positions.
* Medical equipment.
* Instrument tables.
* Storage cabinets.
* Preparation stations.
* Evidence of abandoned procedures.

The room should feel unsettling without relying entirely on gore.
Healing B: Upper Recovery Suites
These were reserved for high-ranking patients.
Create more elaborate private rooms, some carefully preserved and others heavily damaged.
Introduce environmental storytelling suggesting that certain patients were never expected to recover.
Storey 4 — Upper ward
Healing A: Upper Ward
This should feel isolated from the rest of the hospital.
Features:

* Larger individual patient spaces.
* Observation areas.
* Long windows.
* More personal belongings.
* Damaged partitions.
* Abandoned records.

This area should feel quiet, abandoned and unnerving.
PHASE 5 — EAST WING: THE RESEARCH QUARTER
The east wing should communicate the intellectual and scientific ambition of the Citadel.
This was where physicians, alchemists, scholars and researchers worked.
Its atmosphere should gradually shift from organized research to forbidden experimentation.
Storey 1 — Administration and supplies
Research D: Reception
Create a formal research reception area.
Features:

* Registration desks.
* Waiting seats.
* Document storage.
* Notice boards.
* Researcher records.
* Administrative counters.

Research E: Storage
Do not make this a generic room full of identical chests.
Divide it into distinct storage functions:

* Ingredient storage.
* Equipment storage.
* Laboratory supplies.
* Crates and barrels.
* Restricted supply cabinets.
* Broken storage areas.

Research F: Apothecary
Create a visually rich medicinal and ingredient preparation room.
Features:

* Ingredient shelves.
* Brewing stations.
* Herb storage.
* Potion ingredients.
* Hanging plants.
* Workbenches.
* Bottles and containers.
* Preparation counters.

Storey 2 — Main research facilities
Research D: Alchemy Laboratory
This should be a major visual highlight.
Features:

* Multiple alchemy stations.
* Brewing equipment.
* Ingredient cabinets.
* Potion displays.
* Experimental workstations.
* Colored glass.
* Distinct lighting.
* Signs of failed experiments.

Use controlled color accents rather than making the entire room glow.
Research E: Research Laboratories
Create several distinct research spaces.
Possible specializations:

* Magical energy research.
* Creature research.
* Mineral and material analysis.
* Artifact examination.
* Enchantment research.

Each section should have its own workstation arrangement and visual identity.
Research F: Archives
Create an archive that feels genuinely old and valuable.
Features:

* Tall bookshelves.
* Filing cabinets.
* Document tables.
* Rolling ladders where possible.
* Restricted shelves.
* Hidden storage.
* Research records.

Introduce secret discoveries and valuable lore.
Storey 3 — Restricted research
Research D: Upper Laboratory
This should feel more advanced and dangerous than the lower laboratory.
Features:

* Larger experimental devices.
* Containment areas.
* Unusual materials.
* Abandoned machinery.
* Damaged workstations.
* Evidence of containment failure.

Research E: Restricted Rooms
Create a collection of dangerous research chambers.
Possible chambers:

* Creature containment.
* Forbidden artifact storage.
* Experimental treatment.
* Failed magical experiments.
* Sealed research archives.

Each should have its own identity.
Some should reward exploration rather than simply placing enemies in every chamber.
Storey 4 — Research study
Research D: Study
Create an isolated upper research study.
Features:

* A large writing desk.
* Bookshelves.
* Research notes.
* Personal belongings.
* Artifact displays.
* Windows overlooking the surrounding landscape.

This should feel like the private workplace of an important researcher.
PHASE 6 — THE CENTRAL KEEP
The keep is the architectural heart of the Citadel.
Its rooms should be significantly more elaborate than the wings.
Its architecture should communicate authority, wealth, history and supernatural significance.
Grand Hall — Ground Floor
This is one of the most important spaces in the entire build.
It must remain the existing boss arena.
Preserve:

* Its existing footprint.
* Its floor elevation.
* Its boss spawn location.
* Its reserved combat space.
* Its access routes.

Redesign its appearance around the existing arena.
Features:

* Monumental gothic pillars.
* A towering vaulted ceiling.
* Grand staircases.
* Royal banners.
* Large chandeliers.
* Elaborate floor patterns.
* Damaged stained glass.
* Ancient statues.
* Decorative balconies.
* Evidence of the Citadel's former grandeur.

The room should feel enormous.
Do not clutter the central combat area with furniture or decoration.
Place decoration along the walls, pillars, balconies and perimeter.
The player should immediately understand that this is the central chamber of the entire building.
Library — Floor 2
Preserve the existing boss arena and spawn implementation.
Transform the library into a monumental royal archive.
Features:

* Tall bookshelves.
* Multiple gallery levels.
* Reading tables.
* Writing desks.
* Book ladders.
* Decorative railings.
* Suspended lighting.
* Restricted sections.
* Hidden passages.
* Collapsed shelving.
* Ancient records.

Use the existing galleries at elevations 32 and 40 as major architectural features.
Create a sense of vertical exploration.
The room should feel like a place that could contain centuries of knowledge.
Physician's Quarters — Floor 3
There are nine rooms.
Do not treat these as nine copies of a bedroom.
Create a collection of private spaces belonging to important members of the Citadel.
Possible identities:

* Chief physician.
* Senior researcher.
* Royal surgeon.
* Alchemist.
* Visiting physician.
* Medical administrator.
* Research assistant.
* Personal study.
* Private recovery room.

Each should communicate its occupant through furniture, books, belongings and decoration.
Upper Quarters — Floor 4
There are nine rooms.
These should represent more prestigious private quarters.
Possible identities:

* Royal attendants.
* Senior officials.
* Noble guests.
* High-ranking researchers.
* Private studies.
* Guard officers.
* Special guest chambers.

Use better materials and more elaborate furniture than in the lower quarters.
Chapel — Floor 5
The chapel is a major architectural landmark.
Preserve its northern altar projection and its existing boss encounter.
Make it one of the most beautiful and unsettling spaces in the Citadel.
Features:

* Tall gothic arches.
* Large stained-glass windows.
* A central aisle.
* An elaborate altar.
* Candles.
* Decorative pillars.
* Religious or ceremonial symbols appropriate to the world.
* Damaged pews.
* Broken statues.
* Collapsed architectural sections.
* Unnatural lighting accents.

The chapel should feel sacred but corrupted.
Keep the boss arena open and readable.
Do not obstruct the boss spawn position.
Throne Room — Floor 6
This is the Citadel's royal centerpiece.
Preserve its existing dimensions, floor elevation and boss encounter.
Features:

* A monumental throne.
* Raised royal platform.
* Elaborate stonework.
* Tall pillars.
* Royal banners.
* Gold detailing.
* Large chandeliers.
* Decorative wall recesses.
* Statues.
* A dramatic approach to the throne.

The throne should be the visual focal point.
The room must communicate that this was once the seat of immense authority.
The player should feel that reaching it is a major achievement.
Bell Chamber — Floor 7
Create an atmospheric bell chamber.
Features:

* Large suspended bells where available.
* Structural supports.
* Hanging chains.
* Wooden beams.
* Narrow maintenance walkways.
* Sound-related architectural details.
* Views into the tower.

Keep navigation safe and functional.
Observation Room — Floor 8
Create an observatory with an emphasis on verticality and panoramic views.
Features:

* Telescope or observation equipment.
* Maps.
* Astronomical instruments.
* Bookshelves.
* Research desks.
* Large windows.
* Celestial decoration.
* A distinctive ceiling.

This should feel like a private and highly specialized location.
PHASE 7 — NORTHWEST AND NORTHEAST ROOMS
These spaces should reinforce the administrative and historical identity of the Citadel.
They should not simply become additional generic offices.
Use their existing five-storey and four-storey arrangements.
Possible room identities:

* Royal administration.
* Medical administration.
* Senior researcher offices.
* Historical archives.
* Restricted document storage.
* Strategic planning.
* Personnel records.
* Royal correspondence.
* Private meetings.
* Historical artifact storage.

Make these spaces feel occupied in the past.
Use desks, documents, maps, shelves, cabinets, seating and individual decoration.
Include secrets, hidden documents and optional loot.
PHASE 8 — GATEHOUSE AND SOUTH RANGE
The gatehouse is the player's first major architectural introduction to the Citadel.
It should feel defensive, imposing and militarily important.
Preserve its three-storey structure, existing stair towers and entrances.
Lower levels

* Guard rooms.
* Weapon racks.
* Armour storage.
* Supply areas.
* Defensive equipment.
* Patrol positions.
* Gate mechanisms.

Upper level

* Barracks.
* Individual sleeping spaces.
* Officer quarters.
* Storage.
* Equipment maintenance.
* Personal belongings.

South range
Use the south range to create coherent connections between the gatehouse and wings.
Include:

* Defensive passages.
* Guard posts.
* Storage.
* Administrative rooms.
* Small service rooms.
* Architectural transition spaces.

Do not let these become filler corridors.
PHASE 9 — COURTYARD AND GLASS GARDEN
Courtyard
The courtyard should be a visually memorable outdoor space.
Preserve:

* Its footprint.
* The covered walk.
* Herb beds.
* Fountain.
* Existing boss spawn location and arena.

Enhance it with:

* Overgrown vegetation.
* Climbing vines.
* Mature trees where space permits.
* Damaged statues.
* Broken planters.
* Weathered stone.
* Abandoned seating.
* Fallen leaves.
* Flowers growing through cracks.
* Small environmental details.

The courtyard should communicate that nature has gradually reclaimed the Citadel.
However, do not turn it into an impenetrable forest.
Keep the boss combat area readable and unobstructed.
Glass Garden
Preserve its eight-sided conservatory footprint and location.
Make it an abandoned royal botanical conservatory.
Features:

* Tall glass panels.
* Overgrown plants.
* Hanging vines.
* Broken glass.
* Herb beds.
* Decorative planting stations.
* Water features.
* Rare botanical specimens.
* Abandoned gardening tools.
* Natural light.

This should be a peaceful but mysterious contrast to the research laboratories.
Potentially include rare botanical loot and optional discoveries.
PHASE 10 — THE HIDDEN VAULT
The hidden vault is one of the most important secrets in the Citadel.
Preserve the existing vault location, elevation and activation mechanism.
The player must still reach it by crouching on the carved stone at the back of the Grand Hall.
Do not alter this interaction.
The vault contains the Spire's dais.
Treat it as an ancient chamber that predates much of the visible Citadel.
It should feel architecturally different from the rest of the building.
Features:

* Ancient stone construction.
* Monumental central dais.
* Unusual carved patterns.
* Rare materials.
* Ancient symbols.
* Subtle supernatural lighting.
* Architectural symmetry.
* Deep shadows.
* Evidence of a forgotten purpose.

This chamber should feel like the true reason the Citadel was constructed.
The vault should contain exceptional rewards appropriate to its importance.
Do not casually expose its contents from the normal exploration route.
PHASE 11 — ROOM-TO-ROOM EXPLORATION
The Citadel should be designed as an exploration experience rather than a collection of disconnected rooms.
Preserve the existing major circulation system:
Causeway → Gatehouse → Courtyard → Stair Hall → Grand Hall → Keep.
The wings remain optional side routes.
The wings only connect to the keep on the ground floor. Do not create new upper-floor connections between the wings and keep that contradict the existing layout.
Introduce additional exploration opportunities without changing the main circulation system.
Examples:

* Hidden wall recesses.
* Secret storage compartments.
* Bookshelves concealing small passages.
* Damaged walls revealing old rooms.
* Locked interior doors.
* Optional side chambers.
* Small balcony routes.
* Discoverable caches.
* Hidden documents.
* Rare decorative objects concealing rewards.

Do not add secrets merely for the sake of quantity.
Every secret should have a deliberate placement and reward.
Navigation
Players should be able to understand the building's overall structure.
Use consistent architectural landmarks, floor decoration and lighting to help players orient themselves.
Avoid making every corridor look identical.
Use distinct visual cues for the west wing, east wing, keep, administrative spaces and underground areas.
PHASE 12 — COMBAT AND ENEMY PLACEMENT
The Citadel should have a deliberate combat rhythm.
Do not populate every room with enemies.
The experience should alternate between:

* Exploration.
* Environmental storytelling.
* Small encounters.
* Elite encounters.
* Quiet rooms.
* Loot discoveries.
* Ambushes.
* Major boss encounters.

Enemy placement must respect the existing progression and mob systems.
Use mobs already available in the modpack wherever possible.
Do not introduce random unrelated enemies simply to increase population.
Encounter categories
Patrol encounters
Small groups occupying corridors, rooms and defensive positions.
Guarded rooms
Enemies protecting valuable supplies, archives or equipment.
Ambush encounters
Enemies appearing from side chambers, broken walls or concealed areas.
Elite encounters
Stronger enemies guarding important locations and high-value rewards.
Environmental encounters
Enemies positioned in ways that interact with the room's layout.
Examples:

* Archers on elevated balconies.
* Melee enemies occupying narrow passages.
* Enemies guarding a laboratory containment chamber.
* Enemies protecting a vault or archive.

Boss preservation
Existing bosses are located at:

* Causeway.
* Courtyard.
* Grand Hall.
* Library.
* Chapel.
* Throne Room.

These six encounter locations must remain intact.
Do not change their existing spawn code, coordinates, identifiers, conditions, timing or arena requirements.
You may improve their surrounding architecture and visual presentation, but the actual boss arena must remain functional.
Any new miniboss encounters must be optional additions and must not interfere with these existing bosses.
PHASE 13 — LOOT AND REWARD DESIGN
Loot should reward exploration rather than simply clearing rooms.
Create a deliberate distribution of rewards across the Citadel.
Loot categories
Common supplies

* Food.
* Basic crafting materials.
* Arrows and ammunition where applicable.
* Common equipment.
* Basic ingredients.

Medical supplies

* Healing-related ingredients.
* Potions.
* Herbs.
* Medical resources.
* Consumable supplies.

Research materials

* Alchemical ingredients.
* Rare minerals.
* Magical materials.
* Experimental components.
* Enchantment-related resources.

Military supplies

* Weapons.
* Armour.
* Combat consumables.
* Smithing materials.
* Defensive equipment.

Rare discoveries

* Unique crafting materials.
* Rare equipment.
* Valuable artifacts.
* Special progression resources.
* Hidden collectibles.

Exceptional rewards
Reserve the best rewards for:

* Dangerous optional areas.
* Hidden chambers.
* Elite encounters.
* Boss-related locations.
* The hidden vault.

Loot placement rules

* Avoid placing identical chests in identical positions.
* Use believable storage locations.
* Use shelves, cabinets, barrels and containers where appropriate.
* Place high-value loot in locations that make contextual sense.
* Use the existing modpack progression and item systems.
* Do not introduce unsupported items.
* Do not make every room equally rewarding.
* Preserve balance and progression.

The player should feel rewarded for thorough exploration.
PHASE 14 — VISUAL DETAIL AND ENVIRONMENTAL STORYTELLING
Every room should communicate what happened there.
Examples:

* An infirmary bed left prepared for a patient who never arrived.
* A researcher who barricaded their own laboratory.
* A dining table abandoned halfway through a meal.
* A library section collapsed over an important archive.
* An examination room with damaged instruments.
* A chapel with broken ceremonial objects.
* A royal chamber preserved better than the surrounding rooms.
* A storage room whose contents were hastily abandoned.
* A laboratory with evidence of a containment failure.

Use physical environmental details rather than relying entirely on written lore.
The player should be able to understand the history of the Citadel by looking around.
Damage and decay
Damage should be contextual.
Do not randomly destroy every room.
Some rooms should remain remarkably preserved.
Others should show:

* Collapsed ceilings.
* Broken furniture.
* Cracked floors.
* Damaged walls.
* Fallen banners.
* Debris.
* Water damage.
* Overgrowth.
* Broken glass.
* Rusted equipment.

The amount of damage should reflect the room's history and importance.
PHASE 15 — LIGHTING AND ATMOSPHERE
Lighting should be deliberately designed for every room.
Use:

* Lanterns.
* Candles.
* Wall sconces.
* Chandeliers.
* Hidden light sources.
* Colored glass.
* Subtle supernatural light.
* Firelight.

Avoid:

* Uniform lighting across every room.
* Excessive glowing blocks.
* Randomly scattered light sources.
* Rooms that become completely unreadable.
* Lighting that exposes the entire dungeon from a distance.

Use warmer lighting in historical residential areas.
Use neutral or cool lighting in medical and administrative areas.
Use controlled magical accents in research facilities.
Use dramatic lighting in the chapel, throne room and vault.
Darkness should create atmosphere without making navigation frustrating.
PHASE 16 — IMPLEMENTATION REQUIREMENTS
The implementation must be compatible with the existing project architecture.
Before editing:

1. Identify the existing generation system.
2. Identify reusable room components.
3. Identify existing boss-related code.
4. Identify the safest way to replace or extend room templates.
5. Identify all coordinate-sensitive logic.

Use modular room definitions where appropriate.
Avoid unnecessarily duplicating code.
Keep room-specific decoration data separate from critical generation and gameplay logic.
Where possible, use reusable decoration systems with room-specific configuration.
However, do not let code reuse produce visually repetitive rooms.
The goal is reusable implementation with unique visual results.
Performance

* Avoid excessive block-entity placement.
* Avoid unnecessary entity spawning.
* Avoid expensive procedural decoration loops.
* Avoid excessive structure overlap.
* Avoid unnecessary chunk-generation operations.
* Keep generation deterministic where required.
* Ensure room placement works across chunk boundaries.
* Ensure all generated rooms remain inside their intended boundaries.

Compatibility
Preserve:

* Existing boss systems.
* Existing progression systems.
* Existing loot integrations.
* Existing mob integrations.
* Existing structure generation.
* Existing special interactions.
* Existing world-generation behavior.

Do not silently remove existing functionality.
PHASE 17 — VALIDATION AND TESTING
After implementation, perform a comprehensive validation.
Structural validation

* Main building footprint unchanged.
* Central keep unchanged.
* Both wings unchanged.
* Gatehouse unchanged.
* South range unchanged.
* Courtyard unchanged.
* Tower positions unchanged.
* Floor heights unchanged.
* Staircases remain functional.
* Main doors remain accessible.
* Existing room connections remain intact.
* Hidden vault mechanism remains functional.

Boss validation
Verify all six existing boss encounters individually.
Check:

* Causeway.
* Courtyard.
* Grand Hall.
* Library.
* Chapel.
* Throne Room.

Confirm that:

* Boss spawning still works.
* Spawn coordinates are unchanged.
* Encounter conditions are unchanged.
* Boss arenas remain clear.
* No decoration obstructs spawning.
* No new block placement interferes with boss navigation.
* No new enemies trigger unwanted interactions.

Interior validation

* All 68 wing rooms accounted for.
* Every room has an assigned design.
* Repeated room templates have been eliminated or meaningfully diversified.
* No room has accidental empty space.
* No rooms contain inaccessible containers.
* No decoration blocks essential paths.
* No stairs or doorways have been obstructed.
* Secrets are reachable.
* Loot placement is balanced.
* Enemy placement is intentional.

Visual validation
Generate or inspect screenshots of:

* Entrance and gatehouse.
* Courtyard.
* Grand Hall.
* Library.
* Medical wing.
* Research wing.
* Chapel.
* Throne Room.
* Glass Garden.
* Hidden Vault.

Compare them against the original Citadel design.
The result should clearly be the same building, but with dramatically richer interiors.
PHASE 18 — REQUIRED DELIVERABLES
At completion, provide:

1. A complete list of modified files.
2. A room-by-room redesign inventory.
3. A before-and-after summary of every redesigned area.
4. A list of preserved gameplay systems.
5. Confirmation of all six boss encounter validations.
6. Confirmation that all 68 wing rooms have been accounted for.
7. Screenshots of major redesigned interiors.
8. Any known implementation limitations.
9. A list of any proposed changes that were deliberately not implemented because they risked breaking protected systems.

If the project supports it, provide a compiled build or complete updated project artifact.
Do not claim a test passed unless it was actually performed.
FINAL DESIGN STANDARD
The finished Citadel should feel like a place that could have existed for centuries.
It should have:

* Architectural grandeur.
* Distinct rooms.
* Memorable landmarks.
* A believable history.
* Rich environmental storytelling.
* Meaningful exploration.
* Rewarding secrets.
* Dangerous encounters.
* Beautiful spaces.
* Disturbing spaces.
* A coherent progression of atmosphere.

Players should want to explore every room because they genuinely do not know what they might find.
The west wing should feel like an abandoned medical institution.
The east wing should feel like a forbidden research complex.
The central keep should feel like the heart of an ancient royal power.
The underground vault should feel like something that should never have been discovered.
MOST IMPORTANTLY: DO NOT SACRIFICE THE EXISTING CITADEL TO ACHIEVE THIS. THE EXISTING ARCHITECTURE IS THE FOUNDATION OF THE REDESIGN, NOT AN OBSTACLE TO IT.
