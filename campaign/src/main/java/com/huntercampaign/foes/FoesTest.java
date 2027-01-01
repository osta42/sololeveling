package com.huntercampaign.foes;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Fields;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.Tess;
import com.huntercampaign.places.Spots;
import com.mojang.authlib.GameProfile;
import com.sololeveling.Combat;
import com.sololeveling.Mobs;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** What each of Ruddock's people teaches, with a hunter moved by hand: :campaign:runFieldServer -Pfield=foes, "[field foes]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_foes")
public final class FoesTest {
   private static final boolean ON = Fields.on("foes");
   private static final BlockPos O = Fields.origin("foes");

   private interface Step {
      boolean tick(int age);
   }

   private static final class Hunter extends FakePlayer {
      Hunter(ServerLevel level) {
         super(level, new GameProfile(UUID.nameUUIDFromBytes("foes-test".getBytes()), "FoesHunter"));
      }

      @Override
      public void teleportTo(double x, double y, double z) {
         this.setPos(x, y, z);
      }

      @Override
      public void die(DamageSource source) {
         net.neoforged.neoforge.common.CommonHooks.onLivingDeath(this, source);
      }

      @Override
      public boolean isInvulnerableTo(DamageSource source) {
         return false;
      }
   }

   private static final List<Step> STEPS = new ArrayList<>();
   private static ServerLevel level;
   private static Hunter hunter;
   private static List<Mob> men = List.of();
   private static TollMan man;
   private static Weigher big;
   private static Cold cold;
   private static Tess tess;
   private static int at, age, passed, failed, count;
   private static boolean started, finished, seen;
   private static float before;
   private static Vec3 was;

   private FoesTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 100000)
   @PrefixGameTestTemplate(false)
   public static void foes(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (ON && !finished) {
            throw new GameTestAssertException("the test has not finished");
         }
      });
   }

   private static void check(String what, boolean good) {
      if (good) {
         passed++;
      } else {
         failed++;
      }
      Campaign.LOG.info("[field foes] {} {}", good ? "ok  " : "FAIL", what);
   }

   private static void once(Runnable what) {
      STEPS.add(age -> {
         what.run();
         return true;
      });
   }

   private static String how(Foe one) {
      return one == null ? "" : "; act " + one.act() + ", mode " + one.mode() + ", health " + one.getHealth() + "/" + one.getMaxHealth();
   }

   private static void within(int ticks, String what, BooleanSupplier good) {
      STEPS.add(age -> {
         boolean is = good.getAsBoolean();
         if (is || age >= ticks) {
            check(what + " (" + age + " ticks" + how(man) + "; the hunter has " + hunter.getHealth() + ")", is);
            return true;
         }
         return false;
      });
   }

   private static void pause(int ticks) {
      STEPS.add(age -> age >= ticks);
   }

   private static Vec3 at(double x, double z) {
      return new Vec3(O.getX() + x, O.getY(), O.getZ() + z);
   }

   private static void stand(Vec3 to) {
      hunter.moveTo(to.x, to.y, to.z, hunter.getYRot(), 0.0F);
      hunter.setOnGround(true);
      hunter.setDeltaMovement(Vec3.ZERO);
   }

   /** So far before the foe's own face. */
   private static Vec3 ahead(Foe one, double far) {
      return one.position().add(Vec3.directionFromRotation(0.0F, one.yBodyRot).scale(far));
   }

   private static void whole() {
      hunter.setHealth(hunter.getMaxHealth());
   }

   private static boolean unhurt() {
      return hunter.getHealth() == hunter.getMaxHealth();
   }

   private static boolean hit(Foe one, float much) {
      float had = one.getHealth();
      one.invulnerableTime = 0;
      one.hurt(level.damageSources().playerAttack(hunter), much);
      return one.getHealth() < had || one.beaten();
   }

   private static void crouch(boolean down) {
      hunter.setShiftKeyDown(down);
      hunter.setPose(down ? Pose.CROUCHING : Pose.STANDING);
   }

   private static void parryNow() {
      Sys.data(hunter).time("parry.cd", 0L);
      if (Sys.data(hunter).time("parry.until") < level.getGameTime()) {
         Combat.parry(hunter);
      }
   }

   /** Waits until he has shown this, keeping the hunter before him. */
   private static void until(int ticks, double far, int act, int since) {
      STEPS.add(age -> {
         if (man.act() == Foe.READY || man.act() == Foe.STAND) {
            stand(ahead(man, far));
         }
         if (man.act() == act && man.since() >= since) {
            return true;
         }
         if (age > ticks) {
            check("he never came to " + act + how(man), false);
            return true;
         }
         return false;
      });
   }

   private static void finish(java.util.function.Supplier<Foe> who, int ticks) {
      STEPS.add(age -> {
         Foe one = who.get();
         whole();
         if (!one.beaten() && one.act() != Foe.READY) {
            hit(one, one.getMaxHealth());
         } else if (one instanceof TollMan toll && toll.kind == TollMan.WAITER && one.act() == Foe.READY) {
            hit(one, 1.0F);
         } else if (!one.beaten() && !(one instanceof TollMan toll && toll.kind == TollMan.SHIELD && age % 7 != 0)) {
            hit(one, one.getMaxHealth());
         }
         if (one.beaten() || age > ticks) {
            check("beaten (" + age + " ticks)" + how(one), one.beaten() && one.isAlive());
            return true;
         }
         return false;
      });
   }

   private static void plan() {
      once(() -> {
         List<String> faults = Talk.faults();
         faults.forEach(fault -> Campaign.LOG.info("[field foes] talk: {}", fault));
         check("the talks are whole", faults.isEmpty());
         for (BlockPos p : BlockPos.betweenClosed(O.offset(-60, -1, -30), O.offset(60, 8, 30))) {
            level.setBlock(p, (p.getY() < O.getY() ? Blocks.SMOOTH_STONE : Blocks.AIR).defaultBlockState(), 2);
         }
         stand(at(0, 0));
         level.addNewPlayer(hunter);
         hunter.setGameMode(GameType.SURVIVAL);
         Sys.applyAttributes(hunter);
         whole();
         Steps.jump(hunter, "tollmen");
         // ---- the road
         for (int i = 1; i <= 3; i++) {
            Spots.set(level, "road.tollmen." + i, at(8 + i * 2, i - 2), 90.0F);
         }
         was = at(-10, 0);
         men = Foes.road(hunter, was);
         man = (TollMan)men.get(0);
         check("three toll men, level " + Mobs.level(man) + " with " + man.getMaxHealth() + " health", men.size() == 3 && Mobs.level(man) == 2);
      });
      within(60, "the first comes", () -> man.fights());
      once(() -> check("the others wait their turn", ((Foe)men.get(1)).mode() == Foe.TURN && ((Foe)men.get(2)).mode() == Foe.TURN));
      // the sword: taken, then stepped aside
      until(200, 2.4, Foe.WIND, 1);
      within(40, "who stands still is struck", () -> hunter.getHealth() < hunter.getMaxHealth() * 0.85F && hunter.getHealth() > hunter.getMaxHealth() * 0.6F);
      once(FoesTest::whole);
      until(200, 2.4, Foe.WIND, TollMan.CHOP_AT - 4);
      once(() -> stand(hunter.position().add(Vec3.directionFromRotation(0.0F, man.yBodyRot + 90.0F).scale(1.6))));
      within(20, "a step aside after the glint, and his blade is in the ground", () -> man.act() == Foe.STUCK && man.since() > 2);
      once(() -> {
         check("and the hunter is unhurt", unhurt());
         float had = man.getHealth();
         hit(man, 2.0F);
         float open = had - man.getHealth();
         check("open he takes half as much again (" + open + " of 2)", open > 2.9F && open < 3.3F);
      });
      // Tess
      once(() -> {
         tess = Company.join(hunter);
         for (int i = 0; i < 60; i++) {
            man.invulnerableTime = 0;
            man.hurt(level.damageSources().mobAttack(tess), 50.0F);
         }
         check("Tess wears him down and leaves the last blow" + how(man), man.getHealth() == 1.0F && !man.beaten());
      });
      finish(() -> (Foe)men.get(0), 60);
      once(() -> check("that pays 30 (" + Story.of(hunter).get("foes.xp") + ")", Story.of(hunter).number("foes.xp") == 30));
      // the shield
      once(() -> man = (TollMan)men.get(1));
      within(80, "beaten, the next one comes", () -> man.fights());
      STEPS.add(age -> {
         stand(ahead(man, 2.3));
         whole();
         if (age == 0) {
            count = 0;
            before = man.getHealth();
         }
         if (man.act() == Foe.READY && age % 10 == 0) {
            hit(man, 5.0F);
            count++;
         }
         if (man.act() == Foe.REEL || age > 200) {
            check("his guard breaks after four blows or so (" + count + "), none of which hurt him", man.act() == Foe.REEL && count >= 4 && count <= 5 && man.getHealth() == before);
            return true;
         }
         return false;
      });
      once(() -> check("then he is open", hit(man, 2.0F)));
      within(90, "and the door comes up again", () -> man.act() == Foe.READY);
      once(() -> {
         stand(ahead(man, -2.0));
         check("from behind a blow lands", hit(man, 2.0F));
      });
      until(200, 2.3, Foe.BASH_WIND, 1);
      within(30, "he strikes with the door", () -> !unhurt());
      finish(() -> man, 200);
      // the one who waits
      once(() -> man = (TollMan)men.get(2));
      within(80, "the third comes", () -> man.fights());
      until(100, 3.0, Foe.READY, 3);
      once(() -> {
         whole();
         before = man.getHealth();
         check("he slips a blow", !hit(man, 8.0F) && man.act() == Foe.SLIP);
      });
      within(40, "and answers it", () -> !unhurt());
      once(FoesTest::whole);
      until(200, 3.0, Foe.READY, 3);
      once(() -> hit(man, 8.0F));
      STEPS.add(age -> {
         if (man.act() == Foe.DRAW && man.since() >= TollMan.THRUST_AT - 3 || man.act() == Foe.THRUST) {
            parryNow();
         }
         if (man.act() == Foe.REEL || age > 60) {
            check("the answer parried, he stands open (" + age + " ticks)", man.act() == Foe.REEL && unhurt());
            return true;
         }
         return false;
      });
      pause(3);
      once(() -> check("and a blow lands", hit(man, 3.0F)));
      // a fall
      once(() -> before = man.getHealth());
      STEPS.add(age -> {
         if (Story.of(hunter).number("foes.falls") == 0 && age < 400) {
            hunter.setHealth(1.0F);
            if (man.act() == Foe.READY) {
               stand(ahead(man, 3.0));
               hit(man, 1.0F);
            }
            return false;
         }
         check("nobody dies: awake behind the wheel, whole", hunter.isAlive() && unhurt() && hunter.position().distanceTo(was) < 0.1);
         check("the same man is still there, with his wounds" + how(man), man.mode() == Foe.TURN && man.getHealth() <= before && !man.isRemoved());
         check("and the two before him stay beaten", ((Foe)men.get(0)).beaten() && ((Foe)men.get(1)).beaten());
         return true;
      });
      within(80, "he comes again", () -> man.fights());
      finish(() -> man, 300);
      once(() -> {
         if (Story.of(hunter).get("scene.road").equals("won")) {
            Steps.done(hunter, "tollmen"); // in play the scene ends the step once the fight is won; here no scene runs
         }
         check("the step is over, 90 paid (" + Story.of(hunter).get("foes.xp") + "), the hunter is level " + Sys.data(hunter).level, Steps.now(hunter).equals("town") && Story.of(hunter).number("foes.xp") == 90 && Sys.data(hunter).level == 2);
         check("and dying is dying again", Story.of(hunter).get("foes.wake").isEmpty());
         stand(at(0, 0));
      });
      within(400, "they run and are gone", () -> men.stream().allMatch(Mob::isRemoved));
      // ---- Solo Leveling's wounds hurt by a fixed number: the story's own leave none
      once(() -> {
         Mob strong = Foes.make(level, "toll_sword", new Spots.Spot(at(0, 6), 0.0F), 40);
         com.sololeveling.Wounds.add(hunter, com.sololeveling.Wounds.Kind.BLEED, strong, 1);
         boolean can = Foes.wounded(hunter);
         com.sololeveling.Wounds.heal(hunter);
         int struck = 0, hurt = 0;
         for (int i = 0; i < 60; i++) { // three in ten would leave one
            hunter.setHealth(hunter.getMaxHealth());
            hunter.invulnerableTime = 0;
            struck += hunter.hurt(level.damageSources().mobAttack(strong), 1.0F) ? 1 : 0;
            hurt += Foes.wounded(hunter) ? 1 : 0;
         }
         check("this hunter can be wounded (" + can + "), but not by sixty blows of the story's own (" + struck + " landed, " + hurt + " wounds)", can && struck >= 50 && hurt == 0);
         strong.discard();
         hunter.setHealth(hunter.getMaxHealth());
         hunter.invulnerableTime = 0;
      });
      // ---- the man with the cold
      for (String way : List.of("friend", "soup", "sneaked", "beaten")) {
         once(() -> {
            Story.of(hunter).set("foes.cold", "");
            hunter.getInventory().clearContent();
            if (way.equals("soup")) {
               hunter.getInventory().add(new ItemStack(Items.MUSHROOM_STEW));
            }
            whole();
            crouch(way.equals("sneaked"));
            stand(at(-20, 0));
            cold = (Cold)Foes.cold(hunter, new Spots.Spot(at(0, 0), 90.0F));
            man = cold;
         });
         pause(5);
         if (way.equals("friend") || way.equals("soup")) {
            once(() -> stand(at(-5, 0)));
            within(60, "he speaks first", () -> Talk.talking(hunter) && Talk.node(hunter).equals("halt"));
            once(() -> {
               Talk.pick(hunter, Talk.serial(hunter), 0); // soup, if there is any, else "you sound dreadful"
               if (way.equals("friend")) {
                  Talk.pick(hunter, Talk.serial(hunter), 0);
                  Talk.pick(hunter, Talk.serial(hunter), 0);
               }
               check(way + ": he is a friend now and has told of the drain", Story.of(hunter).holds("foes.cold=friend,foes.drain"));
               check("the soup is gone if there was one", Foes.soup(hunter) < 0 && hunter.getInventory().contains(new ItemStack(Items.BOWL)) == way.equals("soup"));
               Talk.close(hunter);
               check("and nobody can strike him any more", !hit(cold, 5.0F));
            });
         } else if (way.equals("sneaked")) {
            STEPS.add(age -> {
               if (age == 0) {
                  seen = false;
               }
               // crouched at eight blocks until he sneezes, then past him
               stand(at(-8, 2.5));
               seen |= Talk.talking(hunter);
               if (cold.blind()) {
                  check("crouched at eight blocks he sees nobody (" + age + " ticks)", !seen);
                  before = 0.0F;
                  return true;
               }
               return age > Cold.EVERY + 60;
            });
            STEPS.add(age -> {
               stand(at(-8 + age * 0.22, 2.5)); // a walk, no faster
               return age * 0.22 > 11.0;
            });
            pause(3);
            once(() -> {
               check("past him while he sneezes: sneaked", Story.of(hunter).get("foes.cold").equals("sneaked") && !Talk.talking(hunter));
               check("his keys and his coat", Foes.hasKeys(hunter) && hunter.getInventory().contains(one -> one.is(Items.LEATHER_CHESTPLATE)));
               crouch(false);
            });
            // seen, and walked past to his face
            once(() -> {
               Story.of(hunter).set("foes.cold", "");
               stand(at(-5, 0));
               cold = (Cold)Foes.cold(hunter, new Spots.Spot(at(0, 0), 90.0F));
               man = cold;
            });
            within(60, "seen, he talks", () -> Talk.talking(hunter));
            once(() -> {
               Talk.close(hunter);
               stand(at(5, 0));
            });
            within(10, "walked past to his face, he has to fight", () -> cold.fights());
         } else {
            once(() -> stand(at(-5, 0)));
            within(60, "he speaks first", () -> Talk.talking(hunter));
            once(() -> Talk.pick(hunter, Talk.serial(hunter), 1));
            within(5, "asked for it, he fights", () -> cold.fights());
            until(600, 2.4, Foe.SNEEZE, 2);
            once(() -> check("and has to sneeze in the middle of it", cold.act() == Foe.SNEEZE));
            finish(() -> cold, 300);
            once(() -> check("beaten, and his keys", Story.of(hunter).get("foes.cold").equals("beaten") && Foes.hasKeys(hunter)));
         }
         once(() -> cold.discard());
      }
      // ---- the Weigher
      once(() -> {
         Story.of(hunter).set("foes.xp", "140");
         hunter.getInventory().clearContent();
         whole();
         stand(at(-20, 0));
         big = (Weigher)Foes.weigher(hunter, new Spots.Spot(at(0, 0), 90.0F));
         man = null;
         check("the Weigher is level " + Mobs.level(big) + " with " + big.getMaxHealth(), Mobs.level(big) == 9 && big.getMaxHealth() > 200.0F);
      });
      pause(45);
      once(() -> {
         check("he waits", big.mode() == Foe.IDLE);
         stand(at(-8, 0));
      });
      within(60, "near, he begins", () -> big.fights());
      STEPS.add(age -> {
         if (big.act() == Foe.READY || big.act() == Foe.HEAVE && big.since() < 5) {
            stand(ahead(big, 7.0));
         }
         if (!unhurt() || age > 300) {
            check("who stands in the ring is struck (" + hunter.getHealth() + ", " + age + " ticks)", !unhurt() && hunter.getHealth() > hunter.getMaxHealth() * 0.7F && big.rings.stream().anyMatch(r -> r.spent));
            whole();
            return true;
         }
         return false;
      });
      STEPS.add(age -> {
         if (age == 0) {
            count = 0;
            seen = false;
            big.rings.clear();
         }
         // a jump as the game jumps: twelve ticks, off the ground when the ring is a good block away
         if (count == 0 && big.act() != Foe.SLAM) {
            stand(ahead(big, 7.0));
         }
         if (count == 0 && !big.rings.isEmpty()) {
            Weigher.Ring ring = big.rings.getFirst();
            double far = Math.sqrt(hunter.position().subtract(ring.at).horizontalDistanceSqr());
            if (ring.radius() > far - 1.6) {
               count = 1;
               was = hunter.position();
            }
         } else if (count > 0) {
            double t = count++;
            double up = 0.42 * t - 0.04 * t * (t - 1); // about the height of a jump
            hunter.setPos(was.x, was.y + Math.max(0.0, up), was.z);
            if (up <= 0.0 && count > 4) {
               check("who jumps is not (" + count + " ticks in the air)", unhurt());
               return true;
            }
         }
         if (age > 400) {
            check("no ring came" + how(big), false);
            return true;
         }
         return false;
      });
      STEPS.add(age -> {
         whole();
         if (big.act() == Foe.READY) {
            stand(ahead(big, 7.0));
         }
         if (big.act() == Foe.LEAN || age > 600) {
            check("after the third he leans on it and breathes (" + age + " ticks)", big.act() == Foe.LEAN);
            float had = big.getHealth();
            hit(big, 5.0F);
            check("and takes more (" + (had - big.getHealth()) + " of 5)", had - big.getHealth() > 7.5F);
            return true;
         }
         return false;
      });
      STEPS.add(age -> {
         whole();
         if (big.act() == Foe.READY) {
            stand(ahead(big, 2.6));
         }
         if (big.act() == Foe.SWING && big.since() >= Weigher.SWING_AT - 2) {
            parryNow();
         }
         if (big.act() == Foe.REEL || age > 900) {
            check("his sweep can be parried (" + age + " ticks)", big.act() == Foe.REEL);
            return true;
         }
         return false;
      });
      STEPS.add(age -> {
         if (age == 0) {
            before = big.getHealth();
            hit(big, 5000.0F);
            check("no blow takes more than an eighth of him", before - big.getHealth() <= big.getMaxHealth() * 0.121F);
         }
         hit(big, 10.0F);
         return big.getHealth() < big.getMaxHealth() * 0.45F || age > 200;
      });
      STEPS.add(age -> {
         whole();
         if (big.act() == Foe.READY) {
            stand(ahead(big, 7.5));
         }
         if (big.rings.size() >= 2 || age > 400) {
            check("below half, two rings at once (" + age + " ticks)", big.rings.size() >= 2);
            return true;
         }
         return false;
      });
      STEPS.add(age -> {
         if (Story.of(hunter).number("foes.falls") < 2 && age < 500) {
            hunter.setHealth(1.0F);
            if (big.act() == Foe.READY) {
               stand(ahead(big, 5.0));
            }
            return false;
         }
         check("a fall: awake, and he is back at his half" + how(big), unhurt() && hunter.position().distanceTo(at(-20, 0)) < 0.1 && Math.abs(big.getHealth() - big.getMaxHealth() * 0.5F) < 1.0F && big.mode() == Foe.IDLE);
         return true;
      });
      pause(45);
      once(() -> stand(at(-7, 0)));
      within(60, "and begins again", () -> big.fights());
      finish(() -> big, 200);
      once(() -> check("beaten: 250 and eleven people more (" + Story.of(hunter).get("pit.freed") + ", " + Story.of(hunter).get("foes.xp") + ")", Story.of(hunter).number("pit.freed") == 11 && Story.of(hunter).number("foes.xp") == 500));
      once(() -> big.discard());
      // ---- the watch
      once(() -> {
         Steps.jump(hunter, "pit");
         // eight posts along the long side, all looking south; a wall before the seventh
         for (int i = 0; i < 8; i++) {
            Spots.set(level, "pit.guard." + (i + 1), at(-42 + i / 2 * 24 + i % 2 * 3, -20), 0.0F);
         }
         Spots.set(level, "pit.overseer", at(50, 20), 0.0F);
         Spots.set(level, "pit.wake", at(-55, 25), 0.0F);
         Spots.set(level, "pit.gate", at(0, -25), 0.0F);
         Spots.set(level, "pit.shed", at(-30, 20), 0.0F);
         Spots.set(level, "pit.drain", at(-45, 20), 0.0F);
         stand(at(-55, 25));
         check("the watch begins", Watch.begin(hunter));
         men = new ArrayList<>(Foes.of(hunter, "pit"));
         check("two pairs and the overseer (" + men.size() + ")", men.size() == 5);
         man = guard(0);
      });
      pause(10);
      // sight: each is asked as he stands at the first post
      once(() -> {
         man.face(0.0F);
         stand(at(-42, -10));
         float open = Watch.sight(man, hunter);
         crouch(true);
         float low = Watch.sight(man, hunter);
         stand(at(-42, -13));
         float near = Watch.sight(man, hunter);
         stand(at(-42, -23));
         float behind = Watch.sight(man, hunter);
         crouch(false);
         stand(at(-42, -13));
         for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(at(-44, -16)), BlockPos.containing(at(-40, -16)).above(2))) {
            level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
         }
         float wall = Watch.sight(man, hunter);
         for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(at(-44, -16)), BlockPos.containing(at(-40, -16)).above(2))) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
         }
         stand(at(-42, -6));
         float far = Watch.sight(man, hunter);
         hunter.setItemSlot(EquipmentSlot.CHEST, Foes.coat());
         float coat = Watch.sight(man, hunter);
         hunter.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
         check("he sees ahead (" + open + "), not one who crouches ten off (" + low + "), but seven off (" + near + ")", open > 0 && low == 0 && near > 0);
         check("not behind him (" + behind + "), not through a wall (" + wall + ")", behind == 0 && wall == 0);
         check("fourteen off he sees (" + far + "), but not a toll man's coat (" + coat + ")", far > 0 && coat == 0);
         stand(at(-55, 25));
      });
      // the whistle, unseen
      once(() -> Watch.of(hunter).clock = Watch.EVERY - 2);
      pause(4);
      once(() -> {
         check("at the whistle they change places", man.post == 2 && Foes.of(hunter, "pit").size() == 5);
         check("and the next is a good minute off (" + Watch.until(hunter) + ")", Watch.until(hunter) > 1200);
      });
      within(300, "and walk there", () -> man.position().distanceTo(at(-18, -20)) < 2.0);
      // struck down from behind, unseen
      once(() -> {
         man.face(0.0F);
         crouch(true);
         stand(at(-18, -22));
         man.notice(0);
         hit(man, man.getMaxHealth() * 0.4F);
         check("one blow from behind is enough, and nobody has seen it" + how(man), man.beaten() && man.act() == Foe.OUT && !Watch.of(hunter).seen);
         crouch(false);
         stand(at(-55, 25));
         Watch.of(hunter).clock = Watch.EVERY - 2;
      });
      pause(4);
      once(() -> check("unseen, one comes for him (" + Foes.of(hunter, "pit").size() + ")", Foes.of(hunter, "pit").size() == 6));
      // seen
      STEPS.add(age -> {
         man = guard(1);
         if (age == 0) {
            count = 0;
         }
         stand(ahead(man, 9.0));
         if (man.fights() || age > 200) {
            check("before his eyes it takes him a moment (" + age + " ticks) and he shouts", man.fights() && age > 10 && age < 80 && Watch.of(hunter).seen);
            return true;
         }
         return false;
      });
      STEPS.add(age -> {
         if (Story.of(hunter).number("foes.falls") < 3 && age < 600) {
            hunter.setHealth(1.0F);
            stand(ahead(man, 2.3));
            return false;
         }
         check("a fall in the Pit: awake at pit.wake", unhurt() && hunter.position().distanceTo(at(-55, 25)) < 0.1);
         check("the guards are at their posts again, and the one beaten stays beaten", man.mode() == Foe.DUTY && Foes.of(hunter, "pit").stream().filter(Foe::beaten).count() == 1);
         Watch.of(hunter).clock = Watch.EVERY - 2;
         count = Foes.of(hunter, "pit").size();
         return true;
      });
      pause(4);
      once(() -> check("seen, three come with the next whistle (" + (Foes.of(hunter, "pit").size() - count) + ")", Foes.of(hunter, "pit").size() - count == 3 && !Watch.of(hunter).seen));
      // ---- the shed
      once(() -> {
         Foes.of(hunter, "pit").forEach(one -> {
            if (one instanceof TollMan toll && toll.sent != null) {
               one.discard();
            }
         });
         check("ten on the chain", Shed.fill(hunter).size() == Shed.PEOPLE);
         stand(at(-30, 22));
      });
      STEPS.add(age -> {
         if (age % 4 == 0) {
            Shed.use(hunter, Shed.of(hunter).getFirst());
         }
         if (Talk.talking(hunter) || age > 200) {
            check("without keys the chain takes three seconds (" + age + " ticks)", age >= 50 && age <= 75 && Talk.node(hunter).equals("where"));
            return true;
         }
         return false;
      });
      once(() -> {
         Talk.pick(hunter, Talk.serial(hunter), 1);
         Talk.close(hunter);
         check("they wait", Story.of(hunter).get("foes.shed").equals("wait") && !Watch.of(hunter).seen);
         stand(at(-55, 25));
         Watch.of(hunter).clock = Watch.EVERY - 2;
      });
      within(700, "at the whistle one looks in, and they are on the chain again", () -> Story.of(hunter).get("foes.shed").equals("chained"));
      once(() -> {
         check("nobody is lost by it", Shed.of(hunter).size() == 10 && Story.of(hunter).number("pit.freed") == 11);
         hunter.getInventory().add(Foes.keys());
         stand(at(-30, 22));
      });
      STEPS.add(age -> {
         if (age % 4 == 0) {
            Shed.use(hunter, Shed.of(hunter).getFirst());
         }
         if (Talk.talking(hunter) || age > 200) {
            check("with the keys it is off at once (" + age + " ticks)", age <= 8);
            return true;
         }
         return false;
      });
      once(() -> {
         Talk.pick(hunter, Talk.serial(hunter), 0);
         Talk.close(hunter);
         check("ten pair of feet are heard", Watch.of(hunter).seen);
      });
      STEPS.add(age -> {
         whole();
         if (Story.of(hunter).number("pit.freed") == 21 || age > 1000) {
            check("they go up the drain one by one and are counted (" + Story.of(hunter).get("pit.freed") + ", " + age + " ticks)", Story.of(hunter).number("pit.freed") == 21 && Shed.of(hunter).isEmpty() && age > 40);
            return true;
         }
         return false;
      });
      pause(3);
      // ---- the overseer, and the end
      once(() -> {
         TollMan over = (TollMan)Foes.of(hunter, "pit").stream().filter(one -> ((TollMan)one).kind == TollMan.OVERSEER).findFirst().orElseThrow();
         over.notice(0);
         over.mode = Foe.DUTY;
         hit(over, over.getMaxHealth());
         check("the overseer down, no more whistle", over.beaten() && Watch.until(hunter) == -1);
         Foes.freed(hunter, 5);
         check("never more than twenty-two", Story.of(hunter).number("pit.freed") == 22);
         Steps.done(hunter, "pit");
      });
      STEPS.add(age -> {
         if (Story.of(hunter).get("foes.settled").isEmpty() && age < 30) {
            return false;
         }
         check("the Pit done, all of it has paid " + Story.of(hunter).get("foes.xp"), Story.of(hunter).number("foes.xp") == Foes.ALL_XP);
         check("and dying is dying again", Story.of(hunter).get("foes.wake").isEmpty() && Story.of(hunter).get("foes.watch").isEmpty());
         return true;
      });
      within(400, "the guards run", () -> Foes.of(hunter, "pit").stream().allMatch(Foe::beaten));
      once(() -> {
         Foes.clear(hunter, "pit");
         if (tess != null) {
            tess.discard();
         }
         Company.join(hunter).discard();
         hunter.discard();
      });
   }

   private static TollMan guard(int n) {
      return (TollMan)Foes.of(hunter, "pit").stream().filter(one -> ((TollMan)one).post >= 0 && !one.beaten()).sorted(java.util.Comparator.comparingInt(one -> one.getId())).skip(n).findFirst().orElseThrow();
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished) {
         return;
      }
      if (!started) {
         if (event.getServer().getTickCount() < 40) {
            return;
         }
         started = true;
         level = event.getServer().overworld();
         level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
         for (int x = -5; x <= 5; x++) {
            for (int z = -3; z <= 3; z++) {
               level.setChunkForced((O.getX() >> 4) + x, (O.getZ() >> 4) + z, true);
            }
         }
         hunter = new Hunter(level);
         try {
            var spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
            spare.setAccessible(true);
            spare.setInt(hunter, 0);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
         plan();
         return;
      }
      if (at < STEPS.size()) {
         if (hunter.isAddedToLevel()) {
            Foes.each(hunter); // a real one has its own tick
         }
         try {
            if (STEPS.get(at).tick(age++)) {
               at++;
               age = 0;
            }
         } catch (RuntimeException e) {
            Campaign.LOG.error("[field foes] step {} broke", at, e);
            failed++;
            at++;
            age = 0;
         }
      } else {
         Campaign.LOG.info("[field foes] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
      }
   }
}
