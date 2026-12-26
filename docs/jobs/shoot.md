# Shooters (`JobShoot`)

Written 2026-12-25 for the mob overhaul. Compiled, not tested in the game. 25 creatures, listed in `mob_jobs.json`.

## What they do
- **Keep away.** Come nearer than 6 blocks (slow ones 4) and they fall back 5 (slow: 3), then not again for about 4 s (slow: 6 s), so whoever follows gets their blows in.
- **Step aside** right after a shot, at most every 2 s (slow: 4 s). Never while drawing or loading. Skeletons, strays and bogged with a bow strafe by themselves and are left alone. The blaze does not either: it would never finish its burst.
- **Every fourth shot is three**, 11 degrees apart. After the third shot there is a click, a ring and light at its eyes that stays until the spread comes. In rapid fire the spread waits until the warning has been there for 12 ticks.
- **Another place** after the spread: 8 to 13 blocks from the hunter, a good way round.
- **Volley** for those that have fired no shot we can copy for 10 s: three rings on the ground side by side, following you until 12 ticks before the throw, then three thrown things. Under water, three jets instead. 20 ticks warning, 0.7 of the usual blow; slow ones 28 ticks and 0.9. They change place afterwards.

**Slow:** decrepit skeleton, siamese skeletons, drowned host, sporeling, bogged, drowned, shulker, leaf hanger, baby horseshoe crab, flower of dragon, and anything over 2 blocks wide.
**Never moved:** shulker, leaf hanger, flower of dragon (rooted), breeze (leaps by itself).

## What they throw in a volley
Prismarine: guardian, drowned, drowned host, deepling angler. Tube coral: mermaid, cecaelia. Bookshelf: deathword. Moss: satyress. Mushroom: sporeling. Purpur: shulker. Magma: blaze. Tuff: breeze. Ochre froglight: umvuthana crane. Oak leaves: leaf hanger. Flowering azalea: flower of dragon. Mud: baby horseshoe crab. Packed ice: ice fairy guardian, stray. Blue ice: glacial hunter. Cobblestone: both pillagers. Mangrove roots: bogged. Bone: the other undead.

## How it works
`JobShootSpread` sees a shooter's own projectile enter the world, counts it, and at the end of the tick copies every fourth with everything it carries (damage, potion, enchantments). Copied arrows cannot be picked up. Only arrows, thrown things and fireballs are copied; seeking ones (shulker bullets) are not, as all three would fly the same way. A kind that fails to copy once is logged and stays single from then on.

## Not certain
- Which other mods' creatures use shots we can copy. Those that do not get the volley, so every one of them has a spread either way.
- Whether leaf hanger and flower of dragon really never move: taken from their names.
