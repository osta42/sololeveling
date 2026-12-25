# Solo Leveling System 2.0: design

A full System and combat overhaul for the owner's pack (NeoForge 26.2, Modrinth folder `New instance (1)`). It replaces the data-only 1.0.2 mod (a 300-node Pufferfish's Skills tree) with a coded mod. Mod id stays `solo_leveling`.

All jobs, skills and characters are our own originals in the "hunter with a System" style. Don't copy the series' named characters, skills or art.

## Why 2.0 (problems found in 1.0.2)
- XP came only from three mob lists. Saint's Dragons, Alex's Caves, Illager Invasion, Friends and Foes, Naturalist and Sea Life gave zero XP.
- Bosses were capped at 600 XP, elites at 200, monsters at 100. Level 60 needed about 9,400 XP: 16 bosses or 470 zombies.
- Level 100 took about 810,000 XP (roughly 40,000 zombies).
- The tree was 300 identical nodes, with no level-up feedback and nothing that felt like a System.
- Intelligence skipped the lightning and soul spell schools.

## Phases
Each phase ends playable. Mark a phase Done here when its tests pass.

| Phase | What | Status |
|---|---|---|
| 1 | System core: player data, XP, stats, mana, ranks, status window, System messages, migration from 1.0.2 | Done, installed 2026-12-15 |
| 2 | Dual wield, Twinblades in both hands (in sgexpansion), weapon mastery | Done here (mastery, combos, Dual Wield); the Twinblades visuals are done in sgexpansion 2.1.1 |
| 3 | Active skills: 4-slot skill bar, mana costs, Silent Gear Arts tie-in | Done here (six skills to level 30, skill bar, passives, Skill Runes). 2026-12-17: twenty more for the rough draft: six general skills from level 40 to 100, two per job after its trial, four boss skills from Skill Scrolls; listed with every number in docs/SKILLS.md for the owner to review. Showing the expansion's Arts on the bar and weapon skills by Silent Gear type are not started |
| 4 | Daily quests, job change, shade army | Done here (daily quest with Reward Box, six jobs with a trial at level 40, Summoner shade army). 2026-12-17: the owner cut shades and Summoner (see O15) |
| 5 | Mob ranks and levels, stagger, dodge and parry | Done here (enemy levels, target frame, posture and stagger, dodge, parry, rank trials) |

Related work in the `sgexpansion` repo (see its DESIGN.md "Pillar 10" and "Pillar 11"): Material Reactions and the weapon art overhaul. Suggested order: phase 1, Reactions, phase 2 with the weapon art, then phases 3 to 5.

## Phase 1: System core

### Player data
One attachment on the player, kept through death: level (1–100), XP into the level, unspent points, ranks in each of the five stats, current mana, and a `migrated` flag. The server owns it and syncs it to the owning client.

### Levels and XP
- Stat points: 5 a level at first, one more every fourth level (11 at level 24, 30 at 100): 53 by level 9, 1,725 by 100, 2,250 by 117 (`Sys.pointsAt`).
- Stat points besides levels (2.58.0, owner, 2026-12-24: "Yes, scale daily quests and trials like that"): a daily quest gives a third of a level's points, 3 up to level 23 and 10 at 100; a rank trial a whole level's, 7 at level 10 and 25 at 80 (they were 3 and 5).
- **No cap past 100 (2.59.0, owner, 2026-12-24: "should we just uncap it like the anime does it", "Add to list").** Past 100 a rank gives half as much: +2.5% damage or spell power, +2 health, +4 mana. The price keeps rising by 1 every 25 ranks (7 from 101 to 125). Speed, dodging, crits, toughness and the other small bonuses stop at 100, so Agility, which has nothing else, stays capped there. `/system respec` now gives back points from quests and trials too; before it kept only the levels'.
- XP to finish level L: `100 + 20 * min(L, 50)^1.5 + 60 * max(L - 50, 0)`. About 580,000 XP to level 100, and the per-level cost stops exploding after 50.
- **Kills.** Category by entity tag: `solo_leveling:bosses`, `solo_leveling:elites`, `solo_leveling:monsters`. Any hostile mob (`Enemy`) that is in no tag still counts as a monster, so new mods never give zero.
  - Monster: `min(maxHealth, 100)`.
  - Elite: `clamp(maxHealth * 1.5, 75, 400)`, and at least 2% of the XP the killer's level needs.
  - Boss: `clamp(maxHealth * 2, 500, 5000)`, and at least 15% of the XP the killer's level needs.
- **Anti-farming:** after 15 kills in one chunk within 5 minutes, kills there give nothing (bosses are exempt).
- **Team sharing:** teammates within 64 blocks get half.
- **Advancements:** each newly earned advancement the player sees (a toast or a chat line) gives XP (task 40, goal 100, challenge 300). This covers taming, smithing and exploring without per-mod work. A tab's root pays nothing (2.34.0, 2026-12-21): about 14 mods grant theirs on join, which put a new hunter at level 5 within a minute.

### Ranks
E (level 1), D (10), C (25), B (40), A (60), S (80). Phase 1 grants them by level; the rank-up trial fight comes with phase 5.

### Stats
Five stats, 100 ranks each. Ranks 1–25 cost 3 points, 26–50 cost 4, 51–75 cost 5, 76–100 cost 6 (450 points to max one, 2,250 for all five, which levels alone give by 117). **Changed in 2.52.0 (2026-12-24)**, the owner: "make the stats scale beyond the 60 and push to 100 and make it possible to have all maxed stats by 120 player level". Every rank keeps its worth past 60: +500% melee, spell or ranged damage at 100, Vitality 310 health, Agility +60% attack speed and 25 evasion. Hunters get their spent points back once, with the points their levels now give. Before that: **Changed in 2.34.0 (2026-12-21)** from 1/2/3/4 (150 to max) after the owner filled half a stat by level 9; now level 9 fills a quarter. Ranks bought at the old prices are refunded once on login, with a System line. Per rank:

| Stat | Effect per rank |
|---|---|
| Strength | +5% melee damage (1.2% for a rank from gear), +0.75% crit damage (`critical_strike:damage`) |
| Vitality | +1 max health for ranks 1 to 15, then +2, +3, and +4 from rank 46 on (310 in all; +1 a rank from gear), +0.05 armour toughness, +0.4% knockback resistance; with any rank, fed and 8 s after the last hit, 2% of health healed a second |
| Agility | +0.6% attack speed, +0.25 evasion (`spell_engine:evasion_chance`) |
| Intelligence | +5% (1.2% from gear) arcane, fire, frost, healing, lightning and soul spell power, +0.45% spell haste, +8 max mana |
| Perception | +5% ranged damage (1.2% from gear), +0.45% draw speed, +0.5 projectile velocity, +0.25% crit chance |

Raised in 2.49.0 (2026-12-24), about half as strong again and Vitality far more. The owner: "improve the effectiveness of the stat upgrades so players can get tons of HP too", "upscale the other stats too". The numbers are the builder's. In 2.50.0, the owner: "60 ranks should give 300 percent at max" (the three damage stats, for bought ranks) and "lets remove the player swiftness" (Agility had +0.25% movement speed a rank).

Attributes from other mods are looked up by id and skipped when the mod is absent.

### Mana
Max mana = 100 + 2 per level + 5 per Intelligence rank. It regenerates 2% of max a second. Nothing spends it until phase 3; it shows in the status window only.

### Status window
Key K. A dark blue translucent panel with a cyan frame: name, level, rank, job, title, HP, MP, XP bar, the five stats with a + button each (shift-click spends up to 5 ranks), and unspent points. No pause.

### System messages
A blue System box slides in at the top of the screen for level-ups and rank-ups, with a sound. Messages queue.

### HUD
A small "Lv. N [rank]" label with a thin XP bar in the top-left corner.

### Commands (operators)
`/system level <player> <n>`, `/system xp <player> <n>`, `/system respec <player>`.

### Migration from 1.0.2
1.0.2 kept each player's level in the scoreboard objective `sl.level`. On first login, 2.0 reads it, sets the level and grants 5 points per level to spend in the new window. The old Pufferfish category disappears with the old jar.

## Phase 2: dual wield (outline)
- True dual wield for any two one-handed Silent Gear weapons (Better Combat already alternates hands; check each hand uses its own weapon's damage and traits).
- Twinblades: one blade drawn in each hand in first and third person, real alternating strikes, dual-wield animations. Lives in `sgexpansion`.
- Weapon mastery: proficiency per weapon type from use, unlocking longer combos.

## Phase 3: active skills (outline)
- Four skill slots on keybinds, mana costs and cooldowns: dash, stealth, fear aura, leap strike, force pull.
- Skills level with use; skill runes drop from bosses.
- Passive skills earned from behaviour (survive poison, sprint a lot).
- Weapon skills key off the Silent Gear gear type and scale from the gear's stats and traits. The expansion's Arts appear on the same bar. Material Reactions can power up matching skills.

## Phase 4: quests, jobs, shades (outline)
- Daily quests (kill, run, survive) paying stat points, a full heal or a reward box. Optional penalty for skipping.
- Job change quest around level 40: blade dancer, berserker, mage, ranger, guardian, summoner.
- Shade army (summoner): raise a slain elite or boss as a permanent ally, kept in a roster, scaled by Intelligence.

## Phase 5: enemies and defence (outline)
- Mobs show a rank and level; XP depends on their level against the player's.
- Rank-up trial fights.
- Stagger: a posture bar on enemies. Dodge roll on stamina (Agility) and a timed parry.

## Not verified
- Evasion, projectile velocity and crit chance scales depend on how Spell Engine, Ranged Weapon API and Critical Strike define those attributes. Check the tooltips in game.
- Whether Pufferfish's Skills removes the old category's attribute bonuses once the 1.0.2 jar is gone.

## Pack overhaul (owner's brief, 2026-12-16)
The owner answered a quiz and then said: adjust anything in the instance to make the best experience, "with solo levelling skill grind as the key". Their words on the rest: "i like getting exp for doing menial tasks in the world and getting perks because of it", "i also want the mobs to almost never feel like a cakewalk until i have insane gear", "make the combat more diverse with movement and stuff", and "you can also design your own custom mods based off other mods to create the fantasy grind experience" (original content only, as always).

Quiz answers: hunter power climb; difficulty 5 of 10; steady progression; items stay in a corpse on death; wants boss fights, dungeons, exploring, gear crafting, level grinding, dragons, farming and cooking; the System leads and other levelling mods feed it; no tech mods; more spells and classes; solo now, friends later; remove mods that clash. Floating islands were "a miss"; wants fantasy world generation with bosses that spawn so they can grind; smoother performance.

| Step | What | Status |
|---|---|---|
| O1 | Clean-up: sky-island mods and the second mob scaler disabled | done 2026-12-16 |
| O2 | Work: mining, logging, farming, fishing and cooking pay System XP and level trades with perks (`Work`) | done in 2.2.0, no screen yet |
| O3 | Enemies keep pace: spawn at the hunter's level (was 80%), rolled 80% to 140% | done in 2.2.0; retune after play |
| O4 | A Work page in the System window (seventh tab; tabs QUESTS and SHADES shortened to QUEST and ARMY to fit). 2026-12-17: seven trades (Smithing, Taming added), rows 22 high, and a "Side XP today" line | done in 2.2.1; seven rows 2026-12-17 |
| O5 | Jobs+ feeds the System: progress in any Jobs+ job pays System XP (`JobsPlus`, read by reflection once a second; no mixin, no compile dependency) | done in 2.2.2 |
| O6 | Puffish Skills: one skill point in every tree per 5 System levels (`PuffishLink`, reflection, set not added). Intelligence already raised spell power (`Stat.INTELLIGENCE`) | done in 2.4.0; Puffish part never run against the real mod |
| O7 | Hunts: marked targets every 20 minutes, calamities every fourth, tracker on the HUD. The pack's big bosses (World Bosses, BOMD) are not hunt targets yet | done in 2.3.0 and 2.4.0; not seen in play |
| O8 | Combat movement: air step, plunge, slide (sprinting dodge forwards), launcher (hit while sneaking; thrown creatures take +25% in the air). A charged heavy was left out: Better Combat owns the attack input | done in 2.4.0 and 2.5.0; not played |
| O9 | Affixes: Swift, Armored, Vampiric, Regenerating, Volatile, Chilling; rolled by 8% of monsters, 45% of elites, 50% of bosses, every mark | done in 2.4.0 |
| O10 | Meals: food worth 6+ hunger gives +10% System XP, 10+ gives +20%, 30 s per hunger point, 10 min at most | done in 2.4.0 |
| O11 | Performance: profile with Spark during play before cutting anything | needs the owner playing |
| O12 | World generation: Biomes O' Plenty removed, Terralith 2.6.4 added, sky islands off, Tectonic made a little bolder (2026-12-16). Not seen in game yet; tune after the owner looks at a fresh world | done, unverified |
| O13 | Gates: a rift near the hunter every 30 minutes from level 10; step in for 4 waves and a Gate Lord (6 if red), ranked E to S; unentered gates break | done in 2.6.0; HUD box and rift particles not seen |
| O15 | Shades and the Summoner job cut (owner, 2026-12-17): five jobs remain; holders of Summoner choose again | done 2026-12-17 (72f1f26) |
| O16 | Raids from docs/RAIDS.md: found dungeons first, then gates (owner, 2026-12-17) | in progress, own session |
| O17 | Shared foundations for raids, camps and gates (owner, 2026-12-17): party system, monster families, structure catalogue, raid screens | built 2026-12-17, screens seen and fixed in the client test; families draft and 55 unclear structures wait for the owner (HANDOFF, "Overnight build") |
| O18 | Raid registry, first slice (owner's quiz, 2026-12-17): prompt on arrival, the structure's own monsters scaled to the raid's rank | built 2026-12-17: list of 298 raids, finding, level and rank, scaling and counting, clear rules, refresh, saving. Gaps closed the same day (branch `claude/raid-gaps-fbf368`): third-death corpse and gear to the entrance, the one-day rule and boss heal, the refresh rebuilds the structure (monsters, boss, spawners, chests, Lootr's included), spawners paused while cleared, distance banding through Hollow Crown's hook, "cleared, back in N hours", the summoned-boss table, the logout penalty. Map markers not built (Xaero's has no usable hook). Self-test only, never played (HANDOFF, "Raids: gaps closed") |
| O19 | System window split in two and the boss ladder (owner's quiz, 2026-12-17) | built 2026-12-17: K is the System window (7 personal pages), J the Hunter Board (Party, Raids, Bosses); the ladder lists every installed boss from families.json. Camps wait for the Hollow Crown. Rank trials C to S need a cleared boss raid of the rank or higher (for C any boss raid): built 2026-12-17 |
| O14 | The Spire: see "The Spire" below. On `mc-1.21.1` the tower is the new white and gold one (280 blocks) with a floor menu at the dais; see HANDOFF.md, "Hollow Crown: the new Spire". The 40 floors are built on branch `claude/spire-floors-e270dc` (HANDOFF, "The Spire's floors, 40-floor design") | in progress |

## The Spire (owner's vision, form answered 2026-12-16)
The owner's words: "a massive dungeon in the center of the world at zero zero that contains all kinda of insane bosses loot and stuff with amplified stats but its extremely hard to clear due to the level of the mobs, and then make it so that we spawn 30k blocks out from that point so as we get stronger we get closer and closer to the thing to eventually clear it ... similar to sword art online but in a modpack but also have other side element so fighting isnt the only choice". Also: "create a quest guide for progression", "create a no fly zone 1000 blocks to the ring so only foot and horse. i want horses to be useful", and they think keep inventory will be needed.

Form answers: a tower climbed floor by floor; 100 floors; mob level rises smoothly with every block closer; distance sets a floor and the hunter's level can raise it; dying in the dungeon throws you out and the floor resets; travel by dragons and flying mounts, otherwise on foot (Waystones, Elytra and Nether shortcuts were not picked); side paths that should be real: farming and cooking, smithing, mining, trading, base building, fishing and taming; side paths level you but the dungeon still needs fighting; quest guide as a world map of rings showing what is cleared; soft gating (skipping possible but punishing); loot: unique gear, rare Silent Gear materials and blueprints, new System skills and jobs; clearing it is the ending (credits); with friends, each player starts at a random point on the outer ring; final boss level 200.

Decisions made from that (mine, change if the owner objects): land level is 1 at 30,000 blocks and 100 at the Spire's foot; the Spire's floors run 101 to 200. The tower cannot be 100 rooms tall inside a 384-block world, so it is 10 physical tiers of 10 floors each. Death inside the Spire will not be a real death: the System throws the hunter out alive with everything they carry and resets the floor, which gives keep-inventory where it matters without touching the Corpse mod elsewhere. Waystones stay installed for now (returning to places already reached).

| Step | What | Status |
|---|---|---|
| S1 | Rings: `Rings.zoneLevel`, seven named rings, a System line on entering one; `Mobs.levelFor` takes max(land, hunter). **Land level changed 2026-12-17 (owner's form):** 1 at 15,000 blocks and everywhere beyond, rising evenly to 85 at the fog wall (3,000), then to 100 at the tower. Hunters still start at 30,000. Rings re-fitted: Spire Grounds 0-1,000 (100-95), Crownlands 1,000-3,000 (95-85), Dreadmere 3,000-6,000 (85-64), Stormbelt 6,000-9,000 (64-43), Hollow Reach 9,000-12,000 (43-22), Ashfields 12,000-15,000 (22-1), Greenmarch past 15,000 (1) | done in 2.7.0; re-fitted 2026-12-17 (branch `claude/noncombat-land-1d4793`) |
| S2 | New hunters are placed at a random point on the outer ring and respawn there; no flying within 1,000 blocks of 0,0 (elytra stopped, flying mounts dismounted after 2 s in the air); a ridden horse is 30% faster and takes half damage | done in 2.7.0; not played |
| S3 | The Spire itself: `Spire` raises a tower at 0,0 by code when the world is first opened (2.9.1; or `/system spire`). 10 tiers of 20 blocks, radius 26 down to 13, a 40-block crown; paved plaza radius 34; gate in the south face. Protected from breaking, placing, explosions and natural spawns. Position kept in saved data `solo_leveling:spire` | done in 2.8.0; seen in the test window on a flat world only |
| S4 | Floors: redesigned 2026-12-17 from the owner's quizzes. 40 floors in the pocket dimension `solo_leveling:spire` (`Floors`, `Pocket`), teleport only from the dais menu; bosses on 10, 20, 30, 40 (Ender Guardian, Maledictus, Ignis, Ignis again until the Sovereign) in their Cataclysm arenas, optional; elites on the fifth of each ten; eight landscape slots for 36 floors; progress shared by the world, first-clear rewards personal; a chest per hunter after each boss; a System box after floor 40 | built, self-test and menu seen; the eight landscapes are placeholder boxes and Cataclysm is untested (HANDOFF, "The Spire's floors, 40-floor design") |
| S5 | Loot: unique weapons and armour, Silent Gear materials and blueprints, new skills and jobs as floor rewards | planned |
| S6 | Ring map page and quest guide | dropped by the owner 2026-12-17 |
| S7 | Side paths: ores by ring, trading, base bonuses, taming; their XP capped so the Spire still needs a fighter | built 2026-12-17 (branch `claude/noncombat-land-1d4793`): Smithing and Taming trades (`Work`), ore yields by land level (`Ores`), villager trading XP (`Work.onTrade`), the base bed and Rested (`Home`), the side-path cap (half a level's XP a Minecraft day, nothing from level 100). Gap fixes: a new bed takes over as the base only after 3 full nights in it (`Home.MOVE_NIGHTS`), so a carried bed gives no Rested; placed logs are tracked like placed ores and pay no Logging. All numbers first guesses; see HANDOFF, "Non-combat and the land level". Self-test only, never played |
| S8 | The ending | credits dropped; a plain System box after floor 40, built 2026-12-17 |

## Move to NeoForge 1.21.1 (owner's decision, 2026-12-16)
The whole pack moves to NeoForge 1.21.1 so the big dungeon, boss and mob mods can be used as official releases. See the top of the dated notes in HANDOFF.md ("THE PACK IS MOVING TO NEOFORGE 1.21.1"). Order: new instance (imported 2026-12-16), then backport Solo Leveling (done 2026-12-16 on branch `mc-1.21.1`, not installed), then Silent Gear Expansion, then Arcane Glow. After that the Spire plan (S5 loot onward) continues on 1.21.1, and the new mods' bosses and dungeons are to be tied into the rings and the Spire (not designed yet).

## The centre region (owner's answers, 2026-12-16; design not final, nothing built)
A separate mod is to fix the centre of every world, whatever the seed; Solo Leveling keeps the floors, levels and rings. Today's Spire is the placeholder.
- Layout, from outside in, about 3,000 blocks edge to tower: a flat, barren wasteland of one fixed look that blends smoothly into the seed's terrain (easy, some encounters); a mountain ring in four regions with four passes, signs and marked paths; a lush valley filling the inside of the ring (forests, lakes, rivers, abandoned camps and small settlements, beautiful but deadly); paths leading to a palace wall with four gates; the palace grounds and the Tower.
- Empty and abandoned: no people. Tower in white imperial marble and gold. Only the Tower and landmarks are protected; the rest can be built on.
- The Tower is seen only when close (or with Distant Horizons). It must be tall enough for 100 floors, and the centre mountains must stand well above the normal world's; normal terrain keeps its usual height limits so the rest of the world costs no more.
- Claude builds placeholder landmarks first; the owner replaces them later. First version: shaped terrain, wasteland, rivers and lakes.
- Second form, answered 2026-12-16. Zones by distance from 0,0: wasteland 3,000 to 1,500; mountain ring 1,500 to 800; valley 800 to 0, with the palace wall and Tower at its heart. No-fly starts at the wasteland edge (3,000; `Rings` has 1,000 today).
- Wasteland: grey ash and dead trees, flat; small ruins with loot, gate rifts, a wandering boss, dust storms, road signs and waymarkers.
- Mountains: four regions, four different themes (details later). The four passes are the intended way ("you should" use them) but nothing forbids crossing elsewhere; it is only a worse experience. So: no unclimbable walls and no barrier rule.
- Valley: golden autumn; very high level monsters everywhere and named elite patrols on the paths.
- Palace gates open at a minimum hunter level (level not chosen; Claude's suggestion is 100, the land level at the Tower's foot). Palace details later.
- Teleport menu in the Tower's ground-floor hall listing all 100 floors (Claude's suggestion, not confirmed: cleared floors plus the next one).
- Distant Horizons optional: work with it, do not require it.
- Heights (owner: "your settings are great"): normal world unchanged, ceiling y 320; ring peaks about y 450 to 500; valley floor about y 70; Tower about 600 tall, top about y 670; build height raised to about y 704, terrain height left alone.
- Owner's order of work: terrain formation first with placeholder structures; mob details, region themes and the palace are discussed after that exists.
- First version (proposed, awaiting the owner's go-ahead): the new mod jar; seed-independent terrain for all three zones with the blend into the seed's world; four untheme'd passes; rivers and lakes in the valley; ash and autumn surfaces; placeholders for the palace wall with four gate gaps and pass signposts; today's Spire stays as the tower placeholder; other mods' structures kept out of the region; a two-seed test and a chunk-time measurement at the raised build height.
- Decided 2026-12-16: the Tower is a shell about 600 blocks tall (build height to about y 700, to keep the world-height cost low), and the 100 floors are arenas in their own space, reached by a floor teleporter inside the Tower. Floors can therefore be any size and shape.
- Third form (open issues), answered 2026-12-16. Wasteland: barren, broken trees, signposts leading in; normal mob spawning and the usual level rule apply there (about level 90 to 95), no special easing. Death inside the region: come back at the last pass or camp reached. Shortcuts: Waystones work; beds, Nether portals, ender pearls and river boats were not picked (the owner ticked "Waystones" and "None of these" together; read as Waystones only). Mountains tall and steep: climbing over is hard but possible. Passes: each one different. Palace gates open at hunter level 100. Teleport menu: cleared floors plus the next one. Multiplayer floors: decide later. Story: Claude proposes, owner approves.
- Still open: what is seen from far away without Distant Horizons (question skipped); multiplayer floors.
- Story and names PROPOSED by Claude, not approved: the region is the Hollow Crown. The empire of Ilvaren ruled from the Gilded Vale. Its last emperor climbed the Spire to take the System's power for himself and never came down; he is the Sovereign on floor 100, and the ten guardians are the wardens of his court who followed him. The day he reached the top, everyone in the vale vanished and the season stopped: it has been autumn there ever since. The Greywaste is the land the Spire drained to feed him. The mountains are the Crownwall, held once by four Marches, each with a fortress at its pass: Frost (north), Ember (south), Verdant (east), Stone (west). The palace gates open only to a hunter the System ranks at 100. The Tower keeps the name "the Spire".
- Transport and checkpoints (owner, 2026-12-16; replaces "Waystones work" above): outside the wasteland ring all transport works as normal. Inside it, nothing teleports you in from outside. Abandoned camps generated in the region are checkpoints: once a hunter has reached and secured one, they can travel between their secured camps, and after dying they can go to an outer camp and jump to the secured camp nearest their corpse. Claude's reading, not confirmed: "secured" means clearing the monsters that hold the camp; leaving the region by teleport is allowed; camps sit at fixed places (wasteland edge, each pass, the valley, the palace gates).
- Keep inventory: Claude recommended leaving it off (the Corpse mod keeps the items; Spire floors already return the hunter alive with everything). The owner has not answered.
- The owner confirmed again that this is a separate mod added to the pack.
- Quests and visibility (owner, 2026-12-16): a quest line tells players to work their way inward and leads them to the region; reaching and unlocking it starts a new quest line for the region itself. Because the quests guide players in, the Tower and mountains do NOT need to be drawn from far away: no far rendering by our mod. Distant Horizons or Voxy, if a player has one, is only a bonus. This closes the "seen from far away" question and brings back the quest guide that S6 shelved (how it is built is not decided).
- Owner, 2026-12-16: Distant Horizons only (no Voxy support). The quest lines are a later project, after the world design is fleshed out and every mod is added and ported; the work now is only the world gen foundation.
- Fog idea (owner, 2026-12-16, not detailed yet): the wasteland is very foggy until the hunter reaches a set level. A quest tells the player to reach that level, where a "secrets of the world" discovery lifts the fog; the story then runs on to the end of the Tower. Open: the level, and whether the fog only hides or also keeps players out. To check when built: shader packs (Iris) and Distant Horizons can both ignore or see through game fog.
- Fog rule (owner, 2026-12-16; settles "hide or keep out"): the fog is very dense and can be walked through, but it deals rapid damage to a hunter under the level minimum who ignores the System's warning. Completing the quest gives a free System skill that makes the hunter immune; the fog lifts for them and the final quest line unlocks. Open: the level. Claude's suggestions, not confirmed: damage as a share of max health so nobody can tank it; a warning and a few seconds' grace at the edge; a corpse left in the fog is moved to its edge so the items are not lost.
- Shaders (owner, 2026-12-16): the pack will probably have one mandatory shader, likely Bliss, tuned to our needs; the fog can be made for that one shader. Later the same day: instead of one mandatory shader, perhaps support a couple of shader options; the fog is endgame, so this is not urgent. To check first: Bliss's licence (may a tuned copy be shipped with the pack?), how a shader can be told the fog is up, and the frame cost with the full pack.
- Final decisions form, answered 2026-12-16. Mod name: Hollow Crown. Tower base about 140 blocks across. Palace wall 300 blocks from the Tower. Rivers end in several separate lakes. Underground solid rock for now. No other mods' structures anywhere in the region. Camps: about 20, secured by clearing the monsters holding them; a ridden horse travels with you between camps. Levels keep the smooth rise. Keep inventory off (the corpse holds the items). Tower floors with friends: the player's choice per run; the pack must be clearable solo, and a party should be more fun but not much easier. Story and names parked: placeholder names for now.
- Oceans: the wasteland is always land. Where the seed has ocean, the sea is cleared there and for a margin beyond the region, so the join is always ground biome to ground biome.
- Fog, as the owner now wants it: a wall at the wasteland's OUTER edge only (not the whole wasteland), lifted at hunter level 85. A warning first; thick enough that no movement speed gets a hunter through; "maybe 5 blocks wide" for performance, with barrier blocks suggested for security. Damage is a share of max health; a corpse left in it moves to its edge. Claude's note, to raise with the owner: real barrier blocks cannot be per player and a 3,000-block ring of them is millions of blocks; pushing under-level hunters back does the same job per player, and fog thickness costs no performance.
- Teleporting: from far away only the edge camps (at the wasteland's outer edge) can be reached; from an edge camp, travel on by foot, horse or camp-to-camp. The owner feels 30,000 blocks to the foot of the mountains in one jump is wrong and is open to a better method.
- Mountains: the owner's write-up replaces the four-pass ring. An irregular horseshoe between 800 and 1,500 blocks: Frost in the north (sharp alpine peaks, glaciers), Ember in the east (broad broken ridges, plateaus, ravines; volcanic later), Verdant in the south (layered rounded ridges, terraces, waterfalls and river routes), and in the west the Royal Pass, a broad winding opening framed by two great shoulders, descending into the valley and meant for roads, fortresses and boss arenas. Inner slopes irregular, not a bowl; outer slopes blend into the Greywaste; peaks about y 450 to 500; distinct silhouettes before any decoration; reserve sites for later structures but build none. Royal Pass is combat-focused; the three regions get environmental challenges later. A form asking how this fits (routes through the three regions, pass width, gates, names) was shown and is NOT answered.
- Underground, to be built only after everything above ground is finished: entrances in the wasteland near the camps, explained by a quest that points to a book found in a camp; tunnels lead to a cavern under the valley with a lot of endgame gear and mobs that drop endgame crafting materials. For the foundation this means leaving room under the valley floor.
- Not ticked on the form, so unknown: teleporting out of the region, beds setting respawn inside, Nether portals inside, and whether to start building.
- Mountain form, answered 2026-12-16 (the write-up was "mostly right"). Four entrances: the Royal Pass (west, the main road, 120 blocks wide at its narrowest, winding so the valley is hidden until the last bend) and a hard trail through each of Frost (north), Ember (east) and Verdant (south). A hunter arriving between entrances chooses: a long safe detour or a short hard crossing; the quest book tells them about the four entrances, and the owner wants some fast travel to spare the 6,000-block walk. Each entrance has a built-in route that leads to one of the palace's four gates. Names all placeholder. River sources: Claude decides.
- Shapes PROPOSED by Claude at the owner's request ("i dont really know"), not confirmed. Frost: the tallest and sharpest, knife ridges and horn peaks to about y 500, a glacier in a high basin; its trail is short, steep switchbacks over a col near y 300. Ember: the heaviest, flat-topped plateaus about y 380 to 450 split by deep slot ravines; its trail runs along the ravine floors. Verdant: the lowest and most layered, rounded ridges about y 300 to 400 in overlapping rows with terraces and stepped waterfalls; its trail is the longest, winding up a river valley over a wooded saddle near y 200. Royal Pass: two shoulders above y 450, a floor falling from about y 110 to the valley in S-bends, side plateaus kept for fortresses. Rivers: the main one from Verdant's falls, a meltwater stream from Frost, none from Ember. Fast travel: the four edge camps, one per entrance, link to each other once the fog skill is earned.
- Defaults Claude will use unless the owner objects: the fog wall pushes under-level hunters back (no barrier blocks) and is about 40 blocks thick; teleporting out works only from a camp; beds do not set respawn inside the region; Nether portals do not work inside it.
- Coherence form, answered 2026-12-16. Fog wall pushes under-level hunters back with damage as a backup; Claude chooses the cheapest way to do it. Monsters at the region's outer edge are lowered to level 85 to match the fog level (so land level runs 1 at 30,000 to 85 at 3,000, then 85 to 100 at the Tower; `Rings.zoneLevel` is a straight line to 100 today). Edge camps sit just inside the fog and must be cleared like the others; all four link at once (how that fits with clearing them is asked in the next form). Teleporting out only from a camp. Off inside the region: beds setting respawn, Nether portals, ender pearls through the fog wall, players' own Waystones. Protected from players: only the Tower, palace and camps; building elsewhere is wanted ("set up camps and places to fight" as you journey). Mountain rock cannot be broken (no tunnelling). Rock under the valley cannot be broken: a bedrock roof over the future cavern. A secured camp is open to everyone. Region shapes approved as proposed (Frost sharp and tallest, Ember plateaus and ravines, Verdant low layered ridges). Camps are only structure locations for now; the owner has ideas for clearing them.
- The cavern is a future project, but the space under the valley must be reserved while the design proceeds.
- Review: screenshots and an overview map first, then install. Start building: NOT YET (owner's answer); one more form was asked for.
- Last form, answered 2026-12-16: the owner asked for both a concept map and a design document before building. Both now exist: **docs/HOLLOW_CROWN.md is the consolidated design and replaces this list of bullets** (which is kept as the history of how it was decided); the map is docs/hollow-crown-map.svg, drawn by `java tools/GenMap.java docs/hollow-crown-map.svg`. Not yet approved by the owner. Still no go-ahead to build.
- 2026-12-16: the owner confirmed docs/HOLLOW_CROWN.md and the map ("everything looks correct"). Order Claude proposed next: the owner launches the 1.21.1 pack once (never started; its config folder was empty); Claude proves the terrain takeover (same centre under two seeds, build limit raised beside Tectonic); then the foundation; then mods and configs are harmonised against the real region. No go-ahead to build yet.

## Raids: found dungeons and gates (owner and Claude, 2026-12-16; draft, nothing built)
Ranked raids E to S in two kinds: the pack's existing dungeons graded, banded by distance and run through the System; and rare sealed gates of our own. **The design is docs/RAIDS.md.** It is a draft the owner called open to improvement. It belongs to the harmony stage, after the Hollow Crown's terrain and structures; found dungeons first, gates later. It replaces today's timed Gates (O13) when built.

## Work pays like fighting (2026-12-24, Solo Leveling 2.55.0)
The owner: "once the citadel is cleared I need to be able farm exp and mine for gear without feeling like a slog fest", then "Make the other things progress the same as combat exp and then make a level per 100 ores". This replaces S7's cap (half a level a day, nothing from level 100).

- Work pays a share of the level the hunter is on, at any level. What makes one level, since 2.56.0 (owner: "In think the work needs balancing it seems difficult for smithing"): 100 ores; 10 of the best pieces of gear crafted or repaired, 40 iron swords (by durability); 10 animals tamed or 30 bred; 40 catches; 200 crops; 250 logs; 400 smelted or cooked items; a villager's trade 0.1% for each XP the villager gets and one more.
- Limits a Minecraft day (20 minutes): **mining none** (every ore pays once, a placed one never); **farming two levels** (owner: "Farming needs a limit of 2 per day cuz that's OP but it's fun"); **smelting and cooking one level of their own** (owner: "smelting can be capped"); all other work together one level. The Work page shows how much of each is used.
- Ancient debris counts as an ore now, and so gets the bonus drops of the inner rings too.

## Monsters follow the map, hunters start 30,000 out (2026-12-24, Solo Leveling 2.60.0)
The owner: "Let's make monsters scale but coordinate regions and the players start 30k out remove the damage limit but keep a damage per second limit". This replaces S1's start at 15,000 (2026-12-19), level 1 from 15,000 out (2026-12-17) and max(land, hunter).

| Region | Blocks from the centre | Level of the land |
|---|---|---|
| Greenmarch, the start | 30,000 and beyond | 1 |
| Ashfields | 30,000 to 23,250 | 1 to 22 |
| Hollow Reach | 23,250 to 16,500 | 22 to 43 |
| Stormbelt | 16,500 to 9,750 | 43 to 64 |
| Dreadmere | 9,750 to 3,000 | 64 to 85 |
| Crownlands, inside the fog | 3,000 to 1,000 | 85 to 95 |
| Spire Grounds | 1,000 to 0 | 95 to 100 |

- An ordinary monster's level comes from the land alone, still rolled from 80% to 140% of it with a rare surge; the Nether counts blocks eightfold and adds 8. The End is level 50 everywhere (2.62.0, below).
- Found dungeons and sealed gates already followed the land and move with it. **Still following the hunter:** timed gates and hunts, which come to the hunter (otherwise a high level would have nothing to fight at home), and the Citadel and the descent past their own levels (locked by the owner the same day).
- Monsters already in a world keep their level. It needs a new world to start 30,000 out.

## The End is level 50, and an enderman farm works (2026-12-24, Solo Leveling 2.62.0)
The owner: "make sure no other modded mobs are spawning there", "like smaller mobs, some things like the dragon from saints dragons and those won't affect the farm", "just need to ensure if an enderman farm is built nothing is affected".
- Monsters in the End are level 50 (rolled 40 to 70, bosses 58 before the roll), whatever the hunter's level; it was the hunter's plus 15. The door to the End still opens at level 60.
- `EndSpawns`: small creatures of other mods do not spawn in the open there (Behender, Ender Dragon Girl, Chorusling in today's pack); anything 1.5 wide or 3.5 tall and all of Saint's Dragons still do. Structures, spawners and summons are left alone.
- In the game's own End biomes endermen are the only small ones: Stellarity's zombies are out of the barrens, and its limit on endermen standing close together is lifted. Stellarity's own biomes keep their creatures.
- A fall takes the same share of an enderman's health at any level, so the usual drop still leaves one blow's worth.
- Left as they are: Stellarity's drops (in the End pearls are rarer than in the plain game, with eyes, flesh and chorus things beside them), and the System's XP, which pays 15 kills in a chunk every five minutes. Green XP has no limit.
