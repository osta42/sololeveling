# Party members cannot hurt each other

Owner, 2026-12-27, from play: party members damage each other, fix it. Which attacks did it was not said. Built on `claude/party-no-friendly-fire`, joined with the installed 2.82.5, as Solo Leveling 2.83.1 (2.82.6 and 2.83.0 are taken by other branches). Works in worlds that exist.

## Why it happened
**There was no protection at all.** The party shared XP, floors and gates, but nothing asked about it when one player hit another. The game only knows its own scoreboard teams, which the party does not use. What did it:
- A blow with a weapon, or an arrow, hurts any player. Better Combat's swings hit a player whenever the crosshair is on them (its setting for players is NEUTRAL).
- The game's own sword sweep hits every player beside the target. It pushes them before it hurts them, and puts Fire Aspect on them after, whether or not the hurt counted. (Better Combat has it switched off in the pack today, `allow_vanilla_sweeping`; it is covered in case that changes.)
- Spell Engine lets a spell aimed straight at a player harm them (its setting for players is FRIENDLY, which only spares them from area damage).
- Potions, explosions, pets and summons never asked either.
- The System's own skills already left out all players. Nothing changes for them.

## How it works
`FriendlyFire.java`, on the server only. One question for every blow, before anything else is worked out: **which hunter is really behind it, and is the target another member of their party?** The hunter is found through the rider of a mount, the owner of a pet or summon (also when they are out of the game), and whoever shot, threw, lit or called the thing. A blow refused there has no knockback, fire or enchantment.

What a blow's damage does not cover has a check of its own, with the same question:
| What | Where |
|---|---|
| Harmful effects (poison, wither, slowness), as their damage later names nobody | when the effect is given |
| The push of an explosion | the push is set to nothing |
| The push of a weapon that does not ask whether its blow landed | refused in the tick a member's blow was refused, until another blow lands |
| The sweep's push | `SweepMixin`: the party is left out like a team |
| Fire Aspect and other effects after a hit | `PostAttackMixin` |
| Lightning called by a member | refused as a whole |
| Staff spells, whose fire names nobody | `SpellRelationsMixin`: harmful spells pass over the party, helpful ones do not |
| Pets and summons choosing a target | they do not take a member of the party |

## Choices (defaults, the owner may change any)
- **Always on, no setting.** Hunters who want to duel leave the party first.
- It holds for **the party of the System only**, not for FTB teams, and starts and ends the moment somebody joins or leaves.
- **Helpful things still work** on friends: heals, shields, good effects. Effects that are neither good nor bad (Glowing) pass too.
- **Hurting yourself** (your own explosion or potion) is as before, and so are monsters and players outside the party.
- An explosion or wind charge of a friend **does not push** a member either. A wind charge still lifts whoever threw it.
- **Arrows still stop at a friend** and drop, without harm. They do not fly through.
- **Pets and mounts are safe too** since 2.92.0 (2026-12-29): one's own, and those of the party. `docs/PETS.md`
- Not covered, as the game does not keep who did it: lava or fire somebody placed, falling blocks, cactus, and lightning that an enchantment calls without a name.

## Tests
`SelfTestFriendly.java`, part of the server self-test: ten real attacks between two hunters who can be hurt, each tried without a party, with one of them in a party, in one party, after leaving, and in two parties. A route that harms nobody without a party fails as well, so the test cannot pass by accident. Results: `docs/PROGRESS-LOG.md`.

**Not tested:** two real players (Better Combat's swings and the crosshair, a held beam, how a refused hit looks and sounds to each of them); the whole pack with this version; bosses' weapons of other mods that set health directly or push without the game's knockback, which no check can see; a summon of Spell Engine or a ridden dragon in the game itself (the wolf stands for them, the rule is the same).
