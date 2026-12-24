# Play-test list

Everything that has to be checked by a person in the real pack. The self-tests cover the code; this covers what only play can show. Tick a line when it has been played, and write anything off under "Notes" with the date. Admin commands are under `/system` (tab-complete shows them).

## Confirmed in play
- [x] Fresh world generates without floating land or stacked grass (2026-12-19, New World (8), after Infinity Cave was removed)
- [x] Spire draws whole, no dirt ring (2026-12-19)
- [x] New hunters and the world spawn start 15,000 to 15,200 blocks out (2026-12-19)
- [x] Owner: "all the core functions work" (2026-12-19)

## Spawn and world
- [ ] No levitation or hovering on first spawn (seen twice before 2026-12-19, cause unknown). If it happens: `/data get entity @s active_effects` while it lasts
- [ ] Server keeps up at spawn (it ran 10 to 20 s behind before). If it stutters: `/spark profiler`
- [ ] Hollow Crown fog wall and Mistward at the fog edge
- [ ] Distance banding: structures appear by ring; `/locate` and explorer maps don't point at ones that no longer generate
- [ ] Nether locked below level 30, End below 60

## System core
- [ ] Levelling, stat points, the status window (K), System messages
- [ ] Mana, the two skill sets (Z X C `, swap with mouse 5), every skill cast at least once (none of the 20 new ones has been seen cast)
- [ ] Weapon Art slot left of the skill bar with a Silent Gear Expansion weapon (never seen in a client)
- [ ] Daily quests, the quest guide line (six quests pointing inward)
- [ ] Rank trial chip on the Status page (it touches the level box)
- [ ] Meal bonus label isn't hidden under a System box

## Combat
- [ ] Dodge (Left Alt), slide (sprint + dodge), air step, plunge, parry (mouse 4), launcher (sneak + hit)
- [ ] Level nameplates and the target frame on monsters
- [ ] Better Combat: combos feel right next to our dodge and parry; the last hit of a combo fills posture faster (2.13.0)
- [ ] A modded weapon with an odd name still shows a mastery (Better Combat category, 2.13.0)
- [ ] Spell power rises with Intelligence (about +0.8% per rank of what gear gives, 2.13.0)
- [ ] Fight feel: same-level monsters fair and quick, surges and bosses dangerous
- [ ] Title screen and loading screen (2.14.0): every menu row works; the startup load finishes into the title screen
- [ ] System loot in chests (2.15.0): open a few structure chests; some hold a Reward Box, sometimes a Mana Vial or Skill Rune. Drink a vial with low mana; at full mana it refuses
- [ ] One progression (2.16.0): killing no longer fills the skill trees; levels 7 and 15 bring a SKILL POINT box; the trees show points from the System only
- [ ] Pop-ups (2.17.0): an advancement shows as a System box; no recipe or tutorial pop-ups; other mods' pop-ups (Lootr, Jobs+) are readable in the System frame
- [ ] Tooltips (2.18.0): every item's tooltip is a dark System panel; the frame colour matches the name (gold for uncommon, cyan for rare, violet for epic)
- [ ] JEI (2.19.0): the recipe window, tabs, buttons, slots and search bar are in the System's dark blue and cyan; modded recipe types (Silent Gear, Farmer's Delight) still read well on it
- [ ] Menus (2.20.0): pause, options, world list, create world, server list and mod config screens use System buttons, sliders and text boxes; text reads well on them; the menu background is dark navy with a faint grid
- [ ] Containers (2.21.0): inventory, chests, furnace, creative tabs, backpacks, cooking pot and other modded containers are navy with blue slots; titles read light; hovered slot glows cyan; no icon or item art inside a container came out blue by mistake
- [ ] HUD (2.22.0): hotbar, selection frame, offhand box, XP bar, horse jump bar and effect boxes in System navy and cyan; items read clearly in the hotbar; XP number cyan
- [ ] Mod screens (2.23.0): skill trees (class, weapon) show the System void background, cyan frames and lines, real icons; advancements screen frames and tabs in System colours; Quark crate, feeding trough, Supplementaries pulley, IPN sort buttons, Curios buttons, Sophisticated Storage barrel screens look right and nothing in them turned blue by mistake
- [ ] Skill casts (2.24.0): every cast leaves a rune circle in the skill's colour (grand for Zenith, Severance, Gravewell and boss skills); each skill's shards, glyphs, rings and slashes look good in daylight and at night, not too busy in a party fight; Particles: Minimal still shows the circles
- [ ] Combat feedback (2.25.0): damage numbers readable, not too busy in a crowd; crit gold, skill colours, big cyan on staggered; parry ring and edge glow; stagger halo and shattering posture bar; camera shake feels small (and is gone at Screen Effect Scale 0); party members' numbers dimmer
- [ ] Level-up moment (2.26.0): pillar and circle on a level-up look good by day and night; several levels count up in the box; a rank trial passed and a job taken play the ceremony (dim, stamped letter or name, diamond) and it doesn't hide anything for too long; other players see your pillar
- [ ] System feel (2.27.0): the System's sounds feel cold and clean and not too loud or frequent; boxes type out readably and hold long enough; Status, Spire menu, camp map and camp respawn unfold and fold without flicker; Well Fed label never under a box
- [ ] Balance (2.28.0): same-level monsters die in 3 to 5 good hits at any level; surges and Spire floors above your level hit noticeably harder; same-level bosses take 1 to 3 minutes; skills feel worth their mana; leveling past 100 by quests and bosses feels steady. Note the pack gear you use (Silent Gear etc.), since the simulation used vanilla netherite
- [ ] Loose ends (2.29.0 / Hollow Crown 0.3.1): Legendary Monsters' big creatures (Overgrown Colossus, Withered Abomination...) show as elites; /locate village from near the region points outside it; if levitation on spawn happens, search logs/latest.log for spawn-watch and send the lines
- [ ] Boss bars in System style (2.13.2): each boss mod's bar shows level, rank and posture, and its old bar is gone
- [ ] Each boss mod's bosses (Cataclysm, Legendary Monsters, Mowzie's, BOMD): does a stagger break their attacks or make them easy? Tune in `data/solo_leveling/boss_combat.json` and set `tested: true`

## Jobs and work
- [ ] The five jobs, the job trial at 40
- [ ] Work page, Jobs+ and Puffish links, hunts, Smithing, Taming, trading XP, Rested
- [ ] Camps (28), the camp travel map, camp respawn screen, region protection

## Raids and gates
- [ ] Hunter Board (H): RAIDS, PARTY, BOSSES pages with real mobs (seen only with stand-ins)
- [ ] Raid found, clickable Xaero's waypoint, entrance prompt (Y / N), level fits the land
- [ ] Clearing a raid, "cleared, back in N h", the one-day rule, the real refresh, paused spawners
- [ ] Lootr chests on a refreshed raid (never seen)
- [ ] Corpse hand-off on the third death (never seen)
- [ ] Logout mid-raid penalty
- [ ] Summoned bosses (altars) clear their raid
- [ ] Sealed gates: Barrow, Forge deep, Frozen reach, Hive, each Lord
- [ ] Timed rifts still open beside the sealed gates
- [ ] Party: join, ready check, summon, XP split, 4 max

## Spire
- [ ] Floor menu, detail panel, party ready state
- [ ] A floor of each of the eight landscapes and its twist
- [ ] Cataclysm bosses on Spire floors (never seen)
- [ ] Boss chests: pack items, scrolls, the boss's Silent Gear material
- [ ] Shared progress and personal first-clear rewards

## Notes
(date, what happened, where)

## The descent, floor by floor (needs cheats on)

**All 18 floors between the two bosses are new (2026-12-24). Every monster's level, health, attack and defence: `docs/FLOOR-STATS.md`.**

1. Make a **new world** in Creative with cheats on. The lift and basement are part of the Citadel, and only new land has them.
2. `/system level @s 200`: below a monster's level you take 5% more for each level, up to double.
3. `/system spire`, then `/system spire floor @s 19`: every floor is open.
4. `/system spire enter @s 1` goes to a floor from anywhere; `/system spire leave @s` brings you back.
5. `/system spire stats` names what holds the floor, with its numbers.
6. `/gamemode survival` for the fight.

- With god gear the numbers of a fight mean little: use it to walk the floors and see the monsters, and one ordinary set at the floor's level to judge the difficulty.
