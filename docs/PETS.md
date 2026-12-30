# Pets and mounts: safe from their hunter, in the party list, and the HUD while riding

Owner, 2026-12-29: "make any pets or mounts immune to any damage from you wether its amgic or sword or bow, and then show then as a party member and if anyone joins with pets they also have the pet as a party member, then move the boss bar as you mount so it doesnt overlap with the healkth bars and stuff". Solo Leveling 2.92.0 (2.91.0 joined with the calm rings, which had taken the same number), installed 2026-12-29 23:18, branch `claude/pets-in-party`, from the installed `claude/dragon-pets` (2.89.0). No new world. **The server and every client need the same jar** (a new message goes between them).

## 1. No harm from their own hunter
`FriendlyFire.java`, the rule that keeps party members from hurting each other (`docs/PARTY-FRIENDLY-FIRE.md`), now also knows pets and mounts. On the server, for every blow, whoever made it: swords, sweeps, Better Combat's swings, arrows, spells, staffs, the System's skills, potions, clouds, explosions, called lightning, and what one's other pets and one's own dragon do. No push, no poison, no fire after the blow either: burning that came with a refused blow is put out in the same tick.

What is safe:
- **Whatever the hunter has tamed**: wolves, cats, horses, dragons, and summons that name an owner. Also while the owner is out of the game. A dragon's head, neck and tail count as the dragon. A dragon no longer dodges or wakes from its own hunter's blows (`DragonHurtMixin`).
- **Whatever a hunter rides and steers**, tame or not (a saddled pig, a strider), as long as they sit on it. A monster that grabs a hunter and carries them off is no mount: they can still strike it.

The System's own skills also no longer pick a pet as their target, so none is wasted on one.

Choices (defaults, the owner may change any):
- **Party members' pets are safe from the whole party too**, from joining until leaving. The pets of hunters outside the party are not.
- Everything else still hurts them: monsters, other hunters, falls, lava, drowning.
- Helpful things still reach them: heals, food, good effects.
- An arrow still stops at a pet and drops. It does not fly through.
- **There is no way left to kill an animal of one's own by hand.** Whoever has too many wolves needs something else to do it.
- Not covered, as the game does not keep who did it: lava or fire somebody placed, falling blocks, cactus; and mods that set health directly without a blow.

## 2. In the party list
On the left of the screen, each pet has a small frame with a paw, its name, its level and its health. One's own stand at the top, also without a party. Every other member's stand under that member. The paw is gold while somebody rides it. The Party page of the System's window names the pets after each member.

A pet is **never a member**: it takes no place of the four, no share of XP or loot, no vote in a ready check, and bosses and floors do not count it.

Choices:
- **What counts:** tamed animals and mounts, dragons too, and an untamed mount while it is ridden. Summons that fight for a short time are safe but not listed.
- **How many:** three of one's own, two of each other member. Those somebody rides first, then those that follow, then those told to sit; among equals the one with the most health. On a low screen the members keep their place and the last pets are left out.
- **Far away:** a pet is in the list within 128 blocks of its owner in the same world. One left behind, unloaded or in another dimension leaves the list and comes back by itself.
- **Fallen:** shown as "Fallen" for ten seconds, then gone.
- Looked at twice a second, sent only when something changed.

## 3. The dragon's bar while riding
**What was wrong:** Saint's Dragons draws the ridden dragon's own large health bar, and for some a breath gauge under it, where the game's hearts are, and hides the hearts. The System's bars (defence, health, food) stand in that very place and stay, so the two lay on each other.

**Now** the dragon's bar, breath gauge and fireball charge stand just above the System's bars, however many rows those have; the held item's name and other texts go above them in turn. Off the dragon everything is where it was. `client/DragonHud.java`, `mixin/DragonHudMixin.java`. The dragon mod's key that hides its bars still works.

Choices:
- With the dragon's large bar on screen, the System's small MOUNT bar goes away and food has its place again, since both said the same.
- The frame of the creature one looks at no longer shows one's own mount.
- Horses have no large bar: their small MOUNT bar in the place of food is as before. The nulljaw has no bar in its mod.

## Tests (2026-12-29)
- **Server, all passed** for this work (`SelfTestPets.java`, part of the server self-test; run with `-PwithDragons`, and with `-PwithDragons -PwithSpells`): thirteen kinds of blow on one's own wolf and horse, a stranger's, a party member's, one whose owner has left the party, a pig ridden and not ridden, and all eight dragons with their parts. What a stranger's pet does not feel fails the test too. Also: a monster, a fall, lava and fire still hurt; Spell Engine's own question about real targets; joining, leaving, limits, far away, unloaded, fallen; four hunters still fit in a party beside their pets, and a kill is split as before. The game's own sweep is not tried on strangers' pets where Better Combat is loaded, as that replaces it.
- **Two older checks fail, on 2.89.0 without this work too:** food heals the Atroxiia by nothing in the test, and a tamed dragon's nameless fire burst does more than the test expects of it (it seems to pass over a creature's level defence). They belong to `docs/DRAGONS.md`.
- **Pictures** (`-PwithDragons :runSelftestClient -Ponly=pets`): seven dragons as it was and as it is, a horse, on foot, the list and the Party page, at 1600x900 with GUI scale 2 and 3. `docs/shots/pets/`.
- **Not tested:** two real players connected; the whole pack and the owner's 1920x1080 window; Better Combat's real swings, a real cast of a staff and the Silent Gear arts on a pet (the rule they all pass through is tested, not each of them); an Ignivorus charging its fireball, whose gauge has room by the numbers only.
