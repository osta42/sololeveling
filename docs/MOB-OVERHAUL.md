# Mob overhaul: harder, more varied, and fair to the whole party

**Status: built as 2.76.0, not installed.**

The owner's words (2026-12-25): "more dps variety for mobs", "better movement variety for mobs", "filter attack varitey by how the mobs functions, so you will have to go thru each mob", "add picking and throwing functions to more mobs where it can make sense". Then: "the mobs and bosses dont do enough with a noitch apple and no armor the first boss did 30dmg, we should not be mopping all the way to floor 10 skyforged gear no refineing with shapr ten and prot ten", "the mobs dont knock back far enough and splash damage and AOE seemed off and underwhelming and the boss hyper focused one player".

## 1. What is wrong today

Read from the code, the save and the log of 2026-12-25. Nothing here was measured in a fight.

| What you saw | Why |
|---|---|
| Hits feel like nothing | You both have about 350 to 380 health. The blows were set for hunters with 50 to 170. A floor 1 soldier's blow is 60, and ungraded Skyforged with Protection 10 stops 70% of it: 18 lands, about 5% of your health. |
| The boss did 30 with no armour | The Head Surgeon's knife should do about 130 without armour, 105 with a notch apple. His burning floor does about 40. Minecraft also ignores most of a second hit within half a second of the first, so a small burn can swallow most of a big blow. That is the likeliest cause of a 30; the log does not record single hits. |
| The boss stuck to one player | Every floor creature and both descent bosses always go for the **nearest** hunter, on every step. Whoever stands back is never chosen. |
| Nobody flies back | Vitality and graded gear cancel 52% and 59% of all knockback on the two of you. |
| Area attacks feel off | The push grows with distance from the middle, so a direct hit in the centre pushes you nowhere. The circles are small, and there is no splash outside them. |
| Floor 10 took 42 seconds | The boss has about 36,000 health and may lose 1,250 a second. It has no more health for two hunters than for one. |

Also in the log: all four Skyforged pieces **broke** on floors 6 to 8, so part of the "no armour" run was broken armour.

## 2. The new numbers

Measured against about 370 health and ungraded Skyforged with Protection 10. "Lands" is what you lose from one blow.

| Creature | Floor 1 today | Floor 1 new | Floor 10 new | Floor 10 new, no armour |
|---|---|---|---|---|
| Small | 17 | **21** (6%) | 34 (9%) | 96 |
| Soldier | 18 | **33** (9%) | 53 (14%) | 152 |
| Heavy | 24 | **60** (16%) | 95 (26%) | 272 |
| Floor leader | 26 | **74** (20%) | 118 (32%) | 336 |
| Boss, usual blow | - | - | **105** (28%) | 300 |
| Boss, heaviest blow | - | - | **175** (47%) | 500, kills |

- **Armour in the Citadel and the descent** stops at most 65% (ungraded to B), 72% (A) and 80% (S). Today it is 70, 80 and 90. Refined gear stays clearly better: the boss's heaviest blow takes 100 from a full S set.
- **Citadel bosses** get the same boss numbers as floor 10. **Citadel room monsters** get floor 1's.
- **Everything hits another 20% harder** (owner, 2026-12-26: "Upgrade the damage more it's still too low, 20 percent increase across all"). `Mobs.HARDER`: every creature with a level, from level 1 on, everywhere, on every blow, arrow, area, thrown thing and wound. The table above and the lines below are without it: a floor 1 soldier lands about 40, a floor 10 boss 126 and 210. Not Saint's Dragons.
- **Open world, camps, dungeons and gates:** a blow does 35% more from level 50 on. Below level 50 nothing changes, so new hunters are not crushed.
- **More hunters, more health:** 60% more for bosses and 40% more for other descent and Citadel creatures, for each hunter after the first.
- **Everything has twice the health** (owner, 2026-12-26: "honestly just double the health of EVERYTHING", which replaced "Yes, add 50%" of the same hour). `Mobs.TOUGHER`, for every creature with a level, from level 1 on, and in the written-out numbers of `CitadelSpoils`: floor 1 small 4,100, soldier 6,600, heavy 19,800, leader 26,400; Citadel bosses 42,000 to 50,000; Head Surgeon about 72,000, First Patient about 100,000; an ordinary level 1 zombie 40. The party's share comes on top. A kill pays the XP it paid before (builder's choice: more health should not mean faster levels), and no blow changes. **Saint's Dragons** stay out of the whole overhaul, health and all (owner, same day: "nah ignore saitns dragons"), and so do peaceful animals, which have no level.
- **The most a descent boss can lose in a second:** 3,500 since 2026-12-26 (owner; see `docs/GEAR.md`). Before that, and in the times that follow: 600 instead of 1,250. With the doubled health floor 10 lasts at least 2 minutes alone and about 3 for two; floor 20 about 2.8 and 4.5.
- A hunter who put nothing into Vitality (20 to 60 health) dies to one or two blows down there, as today.

## 3. Rules every creature follows

**Who it attacks.** It picks again for every attack instead of taking the nearest:
- Most often whoever hurt it most lately, but never the same hunter more than twice in a row when another is in reach.
- A hunter who has not been attacked for 8 seconds goes to the front of the queue, wherever they stand.
- Groups split up: at most half of a group (rounded up) goes for one hunter.
- Whoever hits a heavy or a boss from behind for 2 seconds gets a turning blow or a kick back.
- Bosses use a far attack on whoever stands back while they fight someone close.

**Being thrown back.** Small 2 blocks, soldier 3, heavy 5, boss 7. A hunter's knockback resistance counts for half at most. Hitting a wall costs a little extra.

**Area attacks.** Circles are a third wider. The inner half does the full blow, the rest 60%, and a splash ring 1.5 blocks beyond does 25%. Everyone is thrown *away from the middle*, hardest in the centre. The ring on the floor shows exactly what will be hit.

**Hits that count.** Small ticks no longer protect you from a big blow. Two different creatures can both hit you; no more than three blows land in half a second.

**Damage over time**, up to 3 stacks. Each stack does about 60% of a small blow over its time:

| Kind | Who | What it does |
|---|---|---|
| Bleed | Blades, claws, teeth | 4 s; twice as fast while you sprint |
| Rot | Undead | 5 s; healing on you is halved |
| Venom | Spiders, snakes, plants | 6 s, weak but long |
| Burn | Flame | 3 s, strong; water ends it |
| Frost | Ice | Little damage; 3 stacks root you for 1 s |
| Unmoored | Void | 3 s; your next dodge costs double |
| Dent | Stone and metal | No damage; your armour stops 10% less for 5 s |

**Everything stays readable.** Each new attack has a warning you can see and hear. Grabs can be broken by a parry before they close, or by a party member's hit while you are held. Nobody can be grabbed twice within 6 seconds.

## 4. The descent, creature by creature

These are our own creatures, so they get real new attacks with their own animation. They keep everything they have.

| Floor | Creature | Its job | New attack | New movement |
|---|---|---|---|---|
| 1 | The Waiting | Pack | Two hold your arms, a third strikes | Circles wide, comes from three sides |
| 1 | Clerk | Shooter | Stamps a page that bleeds you if you stand still | Backs off behind the desks |
| 1 | Porter | Heavy | **Picks you up and throws you onto his trolley's path** | Turns the trolley mid-run once |
| 2 | Bedridden | Ambusher | Bites while it drags: Rot | Crawls under beds and along walls |
| 2 | Snuffer | Reach | Sweeps low; you must jump | Steps back after each thrust |
| 2 | Turner | Heavy | **Throws a Bedridden at whoever stands back** | Shoves beds aside to cut you off |
| 2 | Night Sister | Support | Lamp oil splash that burns | Swaps places with her own shadow |
| 3 | Caliper | Skirmisher | Scissor cut: Bleed | Springs sideways after every prick |
| 3 | Journeyman | Smith | **Picks up a glowing casting and throws it** | Keeps a belt between you and it |
| 3 | Walking Press | Heavy | Clamps you, then stamps | Short hop that shakes the floor |
| 4 | Shorn | Pack | Bleeding bites that stack with the pack | Splits: half in front, half behind |
| 4 | Hark | Alarm | Shriek that shakes your aim | Climbs the cages, drops elsewhere |
| 4 | Yoked | Heavy | **Hooks you and tosses you over its back** | Charges, wheels round, charges again |
| 5 | Traybearer | Soldier | **Throws its tray flat, like a disc** | Blocks from the front with the tray |
| 5 | Drawn | Ambusher | Rake now causes Rot | Climbs back up after two attacks |
| 5 | Vigil | Support | Wax hardens: 3 hits root you | Backs away, always near another |
| 5 | The Mortician (elite) | Elite | **Lifts you with the pole and throws you at a drawer** | Changes sides through the drawers |
| 6 | Spigot | Turret | Steam jet that sweeps sideways: Burn | Scuttles to a new pipe after 3 shots |
| 6 | Turncock | Soldier | **Tears off a valve wheel and throws it** | Moves on the pump's beat |
| 6 | Bellows | Heavy | Breathes you in, then blasts you out | Leaps on its own blast |
| 6 | Governor | Leader | Rods spin outward and come back | Speeds up as its health falls |
| 7 | Coacher | Striker | Back kick now throws 6 blocks | Dives and comes up behind you |
| 7 | Halter | Grabber | Ties two hunters together | Swims rings round you |
| 7 | Stilt | Shooter | Spreads the burning oil with its leg | Strides over you to the far side |
| 7 | Wheeler | Heavy | **Catches you on its pole and flings you out of the water** | Runs along walls in its bow wave |
| 8 | Cutting | Small | Thorns: Venom | Rolls in curves; hides in the beds |
| 8 | Espalier | Reach | Grows a short wall behind you | Pulls itself along the trellis |
| 8 | Heliotrope | Support | Beam that follows for 2 s: Burn | Moves to stay in the light |
| 8 | Cloche | Heavy | **Traps you under its glass; a friend can break it** | Rolls on its rim |
| 9 | Kneeler | Soldier | Rises with an uppercut that lifts you | Slides forward on its knees |
| 9 | Censer | Small | Burning coals fall where it swings: Burn | Swings from the ceiling in a full circle |
| 9 | Verger | Heavy | **Picks up a pew and throws it** | Walks round behind its own rail |
| 9 | The Graft | Leader | Red arm grabs, black arm throws | Vaults on its pale arm |
| 10 | **Head Surgeon** | Boss | **Hook one hunter, throw them at another.** Bone saw rolled across the floor. Bleed on the scalpel | Changes target each attack; crosses the room on the ceiling rail; kicks whoever is behind |
| 11 | Standee | Soldier | Icicle stab: Frost | Freezes still as a statue, then rushes |
| 11 | Fanwing | Flyer | **Drops ice blocks from above** | Never dives from the same side twice |
| 11 | Slump | Heavy | **Scoops slush and throws it** | Slides downhill on its belly |
| 11 | The Understudy | Leader | Copies the last attack that hit you | Slips behind a rack, comes out elsewhere |
| 12 | Skimmer | Small | Spray of ice as it turns: Frost | Glides in a figure of eight |
| 12 | Pendant | Ambusher | Shatters into shards all round | Climbs back up, swings to a new place |
| 12 | Burden | Heavy | **Picks you up with its tongs and drops you through thin ice** | Slides its load ahead as a shield |
| 12 | The Tender | Leader | Throws a slab of ice | Swims under the sheet to the far hunter |
| 13 | Gnawer | Small | While latched: Bleed | Runs along the walls |
| 13 | Hewer | Soldier | **Breaks off rock and throws it** | Digs under and comes up beside you |
| 13 | Hauler | Heavy | **Throws whatever lies on its sled** | Swings round, using the sled as a wall |
| 13 | The Glut | Leader | Swallows you for 2 s, spits you at a friend | Rolls down onto its belly |
| 14 | Clinker | Small | Bursts when it dies near you: Burn | Bounces off walls |
| 14 | Raker | Reach | **Rakes up embers and throws them wide** | Keeps the fire lane between you |
| 14 | Pall | Support | Wraps one hunter: Rot, a friend can cut them out | Drifts to whoever is alone |
| 14 | The Tally | Leader | Names one hunter; they take 20% more for 6 s | Steps through its own smoke |
| 15 | Eyas | Small | Three together pull you down | Hops up on ledges and back |
| 15 | Tapped | Soldier | Leaking blood that burns the floor | Swings round on its line |
| 15 | Beater | Heavy | **Grabs you in its claws, drops you from 8 blocks** | Short flights over your head |
| 15 | The Broodmother (elite) | Elite | Tail sweep at whoever is behind her | Turns to the hunter she ignored longest |
| 16 | Dross | Small | Leaves a molten trail | Splits round you in two streams |
| 16 | Sprue | Soldier | **Throws its own broken arm, then grows it back** | Parries and steps in |
| 16 | The Mould | Heavy | Closes on you and casts a Sprue in your shape | Falls forward to close the gap |
| 16 | The Refused | Leader | **Throws anvils** | Its stack comes apart and gathers elsewhere |
| 17 | Page | Thief | Steals a buff from you and gives it to an heir | Weaves between the pillars |
| 17 | Cadet | Duellist | Three-hit combination, last one delayed | Circles; salutes, then lunges |
| 17 | Pretender | Heavy | **Takes you by the hand, spins you, lets go** | Dances sideways, never straight |
| 17 | The Ninth | Leader | Throws his crown; it comes back | Orders the heirs to split up |
| 18 | Passer-by | Small | Trips you: you fall *up* | Walks on walls and ceilings |
| 18 | Vane | Flyer | Gust that pushes a whole line of hunters | Turns with the wind |
| 18 | Gable | Heavy | **Throws chimneys** | Drops from roof to roof |
| 18 | The Night Watch | Leader | **Crook round one hunter, swung into the others** | Steps from lamp to lamp |
| 19 | Visitor | Duellist | Delayed cane thrust: Bleed | Gives ground, then comes through |
| 19 | Feeder | Shooter | Drip that slows and drains | Backs off with its stand |
| 19 | Bearer | Heavy | **Picks you up and carries you away from your party** | Charges with whoever it carries |
| 19 | The Shade | Leader | Cuts from two sides at once | Appears behind whoever stands back |
| 20 | **First Patient** | Boss | **Throws pieces of the room; grabs two hunters and knocks them together.** Unmoored on every violet circle | Changes target each attack; leaps to the far hunter |

## 5. The Citadel

These come from other mods. Their own animations cannot be changed, so new moves are lunges, throws and effects added around what they already do.

| Creature | Gets |
|---|---|
| Mutant Zombie | **Grabs and throws hunters**; throws rubble at whoever climbs out of reach |
| Mutant Skeleton | Backs off and fires a fan of bones; Bleed |
| Mutant Enderman | **Throws blocks and hunters**; appears behind whoever stands back |
| Mutant Creeper | Leaps in; blast throws 7 blocks with a splash ring |
| Haunted Guard | Shield charge that throws 5 blocks; protects the one behind it |
| Beheaded Knight | Circles, long lunge, Bleed; **throws its head** |
| Haunted Knight | Pairs up: one in front, one behind |
| Resurrected Knight | Leaping slam with splash; Rot |
| Guard, Knight's Armour | Hold the line together, step back after a combination; Dent |
| Wandering Eye | Keeps far away; beam goes to whoever stands still |
| Fractured | Flanks and dodges; Bleed |
| Draugr, Elite, Royal | Draugr flank, Elites **throw axes**, Royals call the others onto one hunter for 5 s |
| Amethyst Crab | **Pincer grab and throw**; crystals burst from the ground |
| The six bosses | Section 2 numbers, target rule, throw-back, wider areas, attack on whoever is behind |

## 6. Everywhere else: the open world, Outer Lands, camps, dungeons and gates

Every hostile creature in the pack has exactly one job below (checked by script: 406 creatures, of which 77 are bosses). Its family adds the damage over time from section 3: undead Rot, beasts Bleed (spiders and snakes Venom), flame Burn, frost Frost, forest Venom, void Unmoored, constructs Dent.

Moves start at level 25, so the first hours stay gentle. At most a third of a group uses its special move at once.

**Grabbers.** Seize a hunter, hold for a second, and **throw them** 6 to 8 blocks, at another hunter if one is in line.

*alexscaves*: brainiac, gum worm, nucleeper; *alexsmobs*: sea bear; *bloxysstructures*: cowlin brute; *born_in_chaos_v1*: krampus henchman, pumpkin bruiser, zombie bruiser, zombie fisherman; *cataclysm*: coral golem, deepling brute; *friendsandfoes*: barnacle, mauler; *grimoireofgaia*: cyclops, minotaur, minotaurus, oni, orc; *illagerinvasion*: basher, marauder; *legendary_monsters*: endersent, haunted guard; *minecraft*: piglin brute, ravager; *mowziesmobs*: foliaath; *threateningly_mobs*: beast horsehoe crab, executioner

**Throwers.** **Pick up** a block, bone, barrel or small ally and throw it when you are far away or out of reach. Blocks are copies: your builds are never damaged.

*alexscaves*: boundroid, caniac, deep one, gingerbread man, gumbeeper, magnetron, teletor; *bloxysstructures*: cowlin; *born_in_chaos_v1*: barrel zombie, decaying zombie, pumpkin dunce, skeleton demoman, zombie clown, zombie lumberjack; *cataclysm*: koboleton; *enderzoology*: infested zombie; *grimoireofgaia*: cobble golem, cobblestone golem, creep, dwarf, goblin, goblin feral, kobold, mandragora; *illagerinvasion*: surrendered; *legendary_monsters*: bomber, dune sentinel; *minecraft*: enderman, husk, zombie, zombie villager; *mowziesmobs*: bluff; *rottencreatures*: burned, frostbitten, swampy, undead miner; *supplementaries*: plunderer; *threateningly_mobs*: cannon crab, dungeon guardian, guardian statue, mtr 1, re rock snail, snow servent, tall mouse; *undergroundworlds*: frozen zombie, jungle zombie

**Flankers.** Circle, split up and come in from behind. Quick double hit, then away.

*alexscaves*: underzealot, vallumraptor; *alexsmobs*: froststalker, komodo dragon, straddler, tiger; *bloxysstructures*: void walkers; *born_in_chaos_v1*: baby skeleton, bone imp, dread hound, skeleton thrasher; *cataclysm*: deepling, ignited berserker; *enderzoology*: dire wolf, fallen knight, wither cat; *graveyard*: corrupted vindicator, ghoul, revenant; *grimoireofgaia*: anubis, hunter, mummy, nine tails, werecat; *legendary_monsters*: flameborn warrior, fractured; *minecraft*: piglin, vindicator, wither skeleton, zombified piglin; *mowziesmobs*: elokosa howler, umvuthana, umvuthana raptor; *quark*: foxhound; *rottencreatures*: mummy, skeleton lackey, zombie lackey; *species*: bewereager, droul, ghoul, wraptor; *threateningly_mobs*: cave hunter, elite zombie warrior, hydra cub, nibbler, skeleton predator; *undergroundworlds*: wrapped

**Shooters.** Keep their distance, sidestep, change place after a few shots. Every fourth shot is a spread of three.

*born_in_chaos_v1*: decrepit skeleton, siamese skeletons; *cataclysm*: deepling angler, drowned host; *graveyard*: corrupted pillager; *grimoireofgaia*: cecaelia, deathword, mermaid, satyress, sporeling; *minecraft*: blaze, bogged, breeze, drowned, guardian, pillager, shulker, skeleton, stray; *mowziesmobs*: umvuthana crane; *rottencreatures*: glacial hunter; *species*: leaf hanger; *threateningly_mobs*: baby horsehoe crab, flower of dragon, ice fairy guardian

**Leapers and climbers.** Climb walls, drop on you, leap across gaps. The landing splashes.

*alexscaves*: caramel cube, ferrouslime; *alexsmobs*: centipede head, dropbear, mimicube, skreecher; *born_in_chaos_v1*: baby spider, diamond termite, maggot, swarmer; *cataclysm*: symbiocto, urchinkin; *enderzoology*: enderminy; *graveyard*: falling corpse; *grimoireofgaia*: arachne, gelatinous slime, mimic, sludge girl, toad; *legendary_monsters*: ambusher, chorusling; *minecraft*: cave spider, endermite, magma cube, silverfish, slime, spider; *rottencreatures*: scarab; *threateningly_mobs*: frostbite, mega aphid, shadow spider; *undergroundworlds*: black recluse, spider hatchling

**Chargers.** Back up, scrape the ground, run straight through. Hits everyone in the line; stunned for 2 s if they hit a wall.

*alexscaves*: tremorsaurus; *alexsmobs*: crocodile, guster, rocky roller, tusklin; *born_in_chaos_v1*: felsteed, lords felsteed; *enderzoology*: fallen mount; *grimoireofgaia*: ant, ant salvager, centaur, wither cow; *legendary_monsters*: stratling; *minecraft*: hoglin, zoglin; *species*: quake; *threateningly_mobs*: dracoscorpius, fire lizard, flamelarva, forest drake, ore drill, riptooth, solscarab maximus, steelboar, titan rabbit re

**Burrowers.** Go under and come up below the hunter who was left alone longest. Cannot stay under more than 8 s.

*alexscaves*: corrodent; *alexsmobs*: bone serpent; *legendary_monsters*: spiky bug; *threateningly_mobs*: devourer, ferox death worm, ferox iceworm, sandworm

**Flyers.** Dive from changing sides, climb away, never hover in reach.

*alexscaves*: vesper; *alexsmobs*: crimson mosquito, enderiophage, soul vulture; *born_in_chaos_v1*: bloody gadfly, corpse fly, dark vortex, firelight, restless spirit, seared spirit, spiritof chaos; *cataclysm*: endermaptera; *graveyard*: nightmare, wraith; *grimoireofgaia*: bee, behender, ender eye, gryphon, harpy, wizard harpy; *legendary_monsters*: flame drifter, hovering hurricane; *minecraft*: ghast, phantom, vex; *mowziesmobs*: naga; *quark*: wraith; *species*: cliff hanger, spectre; *threateningly_mobs*: basalt wyvern, plague bird; *undergroundworlds*: jungle bee

**Swimmers.** Circle, ram, and drag you down for 2 s. On land they fight as soldiers.

*alexscaves*: deep one knight; *alexsmobs*: frilled shark, orca, skelewag; *born_in_chaos_v1*: corpse fish, glutton fish; *cataclysm*: hippocamtus, lionfish; *grimoireofgaia*: naga, sharko, siren; *threateningly_mobs*: abyss fang, tide specter

**Guards.** Slow, block from the front, and protect whoever stands behind them. Long sweeps that throw you back.

*alexscaves*: mine guardian; *bloxysstructures*: quantum guardian; *born_in_chaos_v1*: door knight; *cataclysm*: draugr, elite draugr, royal draugr, the watcher; *grimoireofgaia*: bone knight, dullahan, ender dragon girl, spriggan, valkyrie; *legendary_monsters*: flameborn guard, haunted knight; *quark*: forgotten; *threateningly_mobs*: armor desert, corrupted heroicsoul, hypocritical saint, scorch golem, undead paladin

**Casters.** Stay behind the others. Areas on the ground, help for allies, a short blink when you reach them.

*alexscaves*: deep one mage, licowitch, watcher; *alexsmobs*: farseer, murmur; *bloxysstructures*: quantum mage; *born_in_chaos_v1*: bonescaller, missioner, mr pumpkin, mrs pumpkin, pumpkinhead, scarlet persecutor, senor pumpkin, spirit guide; *cataclysm*: deepling priest, deepling warlock; *enderzoology*: wither witch; *friendsandfoes*: iceologer, illusioner; *graveyard*: acolyte, corrupted evoker, reaper; *grimoireofgaia*: banshee, dryad, flesh lich, matango, shaman, sphinx, succubus, witch, yuki onna; *illagerinvasion*: alchemist, archivist, firecaller, inquisitor, necromancer, provoker, sorcerer; *legendary_monsters*: wandering eye, warped fungussus; *minecraft*: evoker, illusioner, witch; *rottencreatures*: zap; *species*: wicked; *threateningly_mobs*: ice brood mother, ice weaver, moon priest; *undergroundworlds*: ashan

**Exploders.** Come from behind or above, or two at a time. Bigger throw and a splash ring.

*born_in_chaos_v1*: phantom creeper; *enderzoology*: concussion creeper; *graveyard*: skeleton creeper; *minecraft*: creeper; *undergroundworlds*: icy creeper

**Bosses.** Keep their own fights. They get the numbers, the target rule, the throw-back and an answer to hunters behind them.

*alexscaves*: forsaken, hullbreaker, luxtructosaurus, tremorzilla; *alexsmobs*: void worm, warped mosco; *bloxysstructures*: bloxy, inferno hydra, mushroom king, prince of darkness; *born_in_chaos_v1*: dire hound leader, fallen chaos knight, krampus, lifestealer, lord pumpkinhead, mother spider, nightmare stalker, sir pumpkinhead, supreme bonescaller; *bosses_of_mass_destruction*: gauntlet, lich, obsidilith, void blossom; *cataclysm*: amethyst crab, ancient remnant, aptrgangr, cindaria, clawdian, coralssus, ender golem, ender guardian, ignis, ignited revenant, kobolediator, maledictus, netherite monstrosity, scylla, the harbinger, the leviathan, the prowler, wadjet; *friendsandfoes*: wildfire; *graveyard*: lich; *illagerinvasion*: invoker; *legendary_monsters*: ancient guardian, annihilation pursuer, beheaded knight, cloud golem, fractured apostle, frostbitten golem, lava eater, overgrown colossus, posessed paladin, resurrected knight, shulker mimic, skeletosaurus, the obliterator, withered abomination; *minecraft*: elder guardian, ender dragon, warden, wither; *mowziesmobs*: ferrous wroughtnaut, frostmaw, umvuthi; *mutantmonsters*: mutant creeper, mutant enderman, mutant skeleton, mutant zombie; *rottencreatures*: dead beard, immortal; *threateningly_mobs*: hydra, lich re, terra dragon re, the earthloong, the inferno, the regalhart

## 7. How it would be built

Each step is one version you can play before the next.

1. **Numbers, targets, throw-back and areas** (sections 2 and 3), for the descent, the Citadel and the open world. The biggest difference for the least work.
2. **Floors 1 to 10**, with the Head Surgeon.
3. **Jobs for the pack's creatures** (sections 5 and 6), written once for each job.
4. **Floors 11 to 20**, with the First Patient.

Each part can be switched off on its own in the config if it plays badly.
