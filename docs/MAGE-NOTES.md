# Mage: notes for whoever takes it over (2026-12-26)

**Built since (2026-12-26): see docs/SKILLS.md, "The Mage". Kept for what it says about how Spell Engine works.** Written by the session that began the Mage overhaul, before anything was built or seen in a game. "Read" means read from the jars or this repo, "assumed" is marked.

**Since 2.79.3 the aims of cooldown spells are double what stands here,** and what Barrage, Hydra, Fire Wall and the Elemental land was measured: see `MageNumbers`.

## Targets
- Owner, 2026-12-26: mages may do "insane damage such as 5=10k"; then "nah just leave the numbers ra for now ill tune them later dont worry about that".
- So: 2,000 to 2,500 for a quick spell and 5,000 to 10,000 for one with a cooldown, **without** robes or runes, which add on top. Keep the numbers in one place for the owner to tune.
- Bench: level 100 Mage, all points spent, Intelligence 100, Skyforged staff, level 100 creature, no critical hit, no combo.

## What is in the code
- `MageNumbers.java`: every number in one place. The Mage's skill formulas, marks, Mana Shell, Overchannel, posture shares. **Nothing uses it yet but `Spells`.**
- `Spells.java`: reads every spell's file when the world's data loads and works out school, cooldown, landed coefficient and the factor for a Mage; keeps casts apart; `strike(...)` is meant to wrap a spell's blow. **Not registered and no mixin calls it, so it changes nothing in the game.**

## Not built
The three mixins, the change in `Jobs.onHit`, staff mastery and combo, posture by cast, element marks, staff bolts x2.5, new Lance and Rimebind numbers, Mana Shell, Overchannel, Ember Field, Last Word, icons, language, Skills page, self-test checks, mana for spells, docs/SKILLS.md, checklist O22, progress log.

## Damage today (read; the sums are mine)
- Bare school power of a Skyforged staff (`magic_damage` 9.5) in lightning and arcane: (1 + 9.5) x 6 (Intelligence) x 1.1 (Mage) = **69.3**. In fire and frost it has half, 38.3, so 55% of the numbers below. The fire and frost rows assume a staff of that element as strong as Skyforged; Emberheart's and Leviathan's own numbers were not looked up.
- Spell Engine: power x coefficient. Ours on top: x2 (`Jobs.SPELL`), x1.75 (`Jobs.MAGE_SPELL`), x3.88 (`Mobs.hunterDamage` at 100), x0.8 (defence). So today = 753 x coefficient; without the 1.75, **430.2 x coefficient** (`MageNumbers.BENCH`).
- A full matching robe set makes power 173.25, x2.5 (+35% a piece, +10% for two pieces of Astral, Scarlet, Glacier or Avatar; the other sets x2.4).

## Every spell
"Lands" is the coefficient times what hits one target in a whole cast. "Factor" is what would replace the 1.75, from `Spells.factor()`, never under 1.75. The time counted for a held spell is cooldown plus the seconds held (my choice).

| Spell | Coefficient | Cast | Cooldown | Hits on one target | Lands | Today | Aim | Factor |
|---|---|---|---|---|---|---|---|---|
| Arcane Bolt | 0.7 | 1.0 s | 0 | 1 | 0.7 | 527 | 2,000 | 6.64 |
| Arcane Blast | 0.8 (its charge adds 15% a stack, 3 stacks) | 1.5 s | 0 | 1 | 0.8 | 602 | 2,500 | 7.26 |
| Fire Scorch | 0.6 | 1.2 s | 0 | 1 | 0.6 | 452 | 2,200 | 8.52 |
| Fireball | 0.8 | 1.5 s | 0 | 1 | 0.8 | 602 | 2,500 | 7.26 |
| Fire Blast | 1.0, area 2.5 | 1.5 s | 0 | 1 | 1.0 | 753 | 2,500 | 5.81 |
| Frost Shard | 0.6 | 1.0 s | 0 | 1 | 0.6 | 452 | 2,000 | 7.75 |
| Frostbolt | 0.8 | 1.1 s | 0 | 1 | 0.8 | 602 | 2,100 | 6.10 |
| Holy Shock | 0.8 | 1.5 s | 3 s | 1 | 0.8 | 602 | 3,437 | 9.99 |
| Arcane Missile | 0.8 a second | held 4 s | 2 s | 12 | 3.2 | 2,409 | 4,375 | 3.18 |
| Frost Lance | 1.0 at full charge | charge | 8 s | 1 | 1.0 | 753 | 5,000 | 11.62 |
| Fire Slash | 0.75 at full charge | charge 1.0 s | 8 s | 1 | 0.75 | 565 | 5,000 | 15.50 |
| Frost Spikes | 0.5 a spike | none | 8 s | 1, maybe 2 (assumed 1) | 0.5 | 376 | 5,000 | 23.24 |
| Arcane Explosion | 0.9 | none | 10 s | 1 | 0.9 | 678 | 5,000 | 12.91 |
| Frost Nova | 0.2 | none | 10 s | 1 | 0.2 | 151 | 5,000 | 58.11 |
| Fire Meteor | 1.0 a star | 1.0 s | 10 s | 1 on target, 2 beside it at 0.556 | 2.1 | 1,581 | 5,000 | 5.53 |
| Arcane Beam | 1.0 a second | held 5 s | 10 s | 25 | 5.0 | 3,765 | 7,500 | 3.49 |
| Fire Breath | 0.9 a second, less with distance | held 5 s | 10 s | 25 | 4.5 up close | 3,388 | 7,500 | 3.87 |
| Holy Beam | 0.8 a second | held 5 s | 10 s | 25 | 4.0 | 3,012 | 7,500 | 4.36 |
| Penance | 0.55 a second | held 1.5 s | 12 s | 3 | 0.83 | 621 | 6,750 | 19.02 |
| Immolation | 1.2, part of it from melee damage | none | 12 s | 1 | 0.8 (assumed) | 602 | 6,000 | 17.43 |
| Blessed Strikes | 0.5 on 5 melee hits, part melee | held 2.5 s | 12 s | 5 | 2.5 | 1,882 | 7,250 | 6.74 |
| Frost Blizzard | 0.7 a shard | held 8 s | 16 s | 12 ticks of 4 shards | 5.6 to 7, taken as 6.3 (assumed) | 4,743 | 10,000 | 3.69 |
| Fire Storm | 0.8 a second | held 5 s | 20 s | 8 | 4.0 | 3,012 | 10,000 | 5.81 |
| Arcane Barrage | Arcane Bolt from 3 emitters, 12 s | none | 24 s | about 27 | 5.4 (assumed) | 4,066 | 10,000 | 4.30 |
| Fire Wall | 0.8 every 8 ticks for 8 s | none | 24 s | 20 if it stands in it throughout | 16 | 12,046 | 10,000 | 1.75 (12,046) |
| Fire Hydra | Fireball from 3 heads, 30 s | none | 30 s | about 57 | 16.6 (assumed) | 12,498 | 10,000 | 1.75 (12,498) |
| Frost Elemental | Frost Shard, Nova and blows, 30 s | none | 30 s | about 27 shards | 7.5 (assumed) | about 416, see below | 10,000 | 3.10 |

- Wall and Hydra pass 10,000 already when all of it lands; the 1.75 floor leaves them there instead of making them weaker.
- Judgement (15 s) has the school `physical_melee`, which is not in the `spell_power:all` tag, so our code does not see it as a spell.
- No damage: Arcane Blink, Arcane Evocation, Frost Shield, Barrier, Battle Banner, Circle of Healing, the heals, Levitate, Lightwell, Divine Protection.
- Arsenal's and Relics' procs are `"type": "PASSIVE"` (chain_reaction_spell 0.5, flame_cloud_spell 0.25 a tick, shockwave_area_spell 0.25): the plan was to leave them at 1.75, with no combo and no mark.
- The skill trees' and robe sets' own changes to spells are not in the table.
- How coefficients work (read): a held spell's coefficient is per second, so haste makes it quicker and not stronger; a meteor's extra stars land `launch_radius` away and lose damage by the square of the distance; a cloud hits every `impact_tick_interval` ticks (5 if not given); a summon's power is its base plus a share of its owner's.

## Which spell is dealt
- The damage source does **not** say. It is `new DamageSource(the school's type, caster)`, so it gives the school only, and the direct entity is the player: to our code a spell looks like a melee blow (`Mastery.onHit`, `Combat.onDamaged`, the Veil strike, Blood Oath, Echo Edge). Sneaking while a spell lands can also set off the launcher.
- All spell damage goes through the private static `net.spell_engine.internals.impact.SpellImpacts.performImpact(Level, LivingEntity caster, Entity target, Holder<Spell>, Spell$Impact, SpellExecution$ImpactContext, Collection)`, which has one call to `Entity.hurt(DamageSource, float)`. A `@Pseudo` mixin with `@WrapOperation` on that call and `@Local(argsOnly = true)` for the caster and the holder gives the spell. `Spells.strike` is written for it.
- **Summons:** the caster there is the summon and the spell its child spell (Arcane Bolt, Fireball, Frost Shard). `net.spell_engine.entity.SummonedEntity` is an `OwnableEntity`; `Spells` finds the parent spell by the summon's kind (`impacts[].action.summon.entity_type_id`). The emitters and the hydra credit their owner. The **Frost Elemental does not**: it strikes in its own name, so it gets no level, no x2 and no Mage factor. `strike` gives it a source with the owner as the cause.
- **One cast:** `SpellExecution.performSpell(Level, Player, Holder<Spell>, SearchResult, SpellCast$Action, float)` runs for each tick of a held spell (CHANNEL) and at the end (RELEASE); TRIGGER is for procs. The call to `Ammo.ammoForSpell` inside it is reached only when the cast is allowed: a good place for `Spells.cast`.

## Overchannel
- `SpellParameters.isInstantCast(Holder, LivingEntity)` is asked on both sides. Its call to `InstantCast.instantify` is reached only for spells that are not held: changing that result makes them instant. The end of the effect must then be in the synced player data.
- Held spells cannot be instant. `getCastTimeDetails` divides their time by `SpellPower.getHaste`; doubling that halves the time for the same damage.

## Mana instead of runes
- `SpellCasting.attempt(Player, ItemStack, ResourceLocation, boolean)` asks `SpellEvents.CASTING_ATTEMPT` before (`PRE`) and after (`POST`) its own checks; a listener's `SpellCast$Attempt` ends it. It runs when a cast begins and **again inside `performSpell`, on every tick of a held spell**, so a check for the full cost there would cut a beam short once part of it is paid.
- The answers it knows are SUCCESS, MISSING_ITEM, ON_COOLDOWN and NONE. There is none for mana: refuse with NONE and show our own message.
- `SpellCost.consume` runs once, after a delivery that succeeded, and raises `SpellEvents.COST_CONSUME` at its end. By the code this is on RELEASE and for passive procs, not on a held spell's ticks (which value reaches its flag was read in part only).
- A held spell that is dropped by changing the item in hand is cleared without RELEASE, so it would cost nothing. Plan: a spell that is not held pays in `consume`; a held one pays its share on each tick in `performSpell` and nothing at the end.
- `spell_cost_item_allowed` in `config/spell_engine/server.json5` turns rune costs off. There is no `pack/config/spell_engine` in this repo yet. Not tried.
- Plan for the cost: about 40 quick, 100 to 150 by size with a cooldown, after the Mage's 20% discount. Unknown spells by their cooldown, as `Spells` does.

## What Spell Engine does not allow
- No refusal of its own for lack of mana (above).
- No instant held spells.
- No public way seen to ask which spell a blow came from: it takes the mixin.
- `Spells` reads the spell files itself, so it needs none of Spell Engine's classes. A spell that another mod adds in code and not in a file would be missed (assumed that none does).

## Pitfalls in our own code
- Skills are saved by enum ordinal: new ones go at the end of `Skill`. The same for `Mastery.Weapon`, whose ordinals go over the network.
- `Skills.unlocked` ignores the level of a job skill; skills at 55, 70 and 100 need it.
- The self-test expects two or three skills a job; the client test expects as many SKILL rows as there are skills and descriptions no wider than 288 pixels.
- A ninth weapon does not fit the mastery page at the present 22 pixels a row; 19 does (sum only).
- An item recognised as a staff changes `Jobs.style`, which treats "no known weapon" with a projectile as a bow shot.
- Lance and Rimebind numbers for the bench without robes are in `MageNumbers`: 8,000 and 5,000 at skill level 10, Ember Field 6,000 in all, Last Word 15,000. They assume `StaffPower` gives 69.3; with robes they grow too.
