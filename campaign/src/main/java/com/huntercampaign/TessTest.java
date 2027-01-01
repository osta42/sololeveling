package com.huntercampaign;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Tess on a bare field with a hunter moved by hand: :campaign:runTessServer, "[tess test]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder(Campaign.MODID)
public final class TessTest {
   private static final boolean ON = Boolean.getBoolean("huntercampaign.test");
   private static final int Y = 250; // above what Solo Leveling builds round the centre

   private interface Step {
      /** True once it is over. */
      boolean tick(int age);
   }

   private static final List<Step> STEPS = new ArrayList<>();
   private static ServerLevel level;
   private static FakePlayer hunter;
   private static int at, age, passed, failed;
   private static boolean started, finished;

   private TessTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 100000)
   @PrefixGameTestTemplate(false)
   public static void tess(GameTestHelper helper) {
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
      Campaign.LOG.info("[tess test] {} {}", good ? "ok  " : "FAIL", what);
   }

   private static void once(Runnable what) {
      STEPS.add(age -> {
         what.run();
         return true;
      });
   }

   /** Waits for it, this many ticks at most, and notes how long it took. */
   private static void within(int ticks, String what, BooleanSupplier good) {
      STEPS.add(age -> {
         boolean is = good.getAsBoolean();
         if (is || age >= ticks) {
            check(what + " (" + age + " ticks)", is);
            return true;
         }
         return false;
      });
   }

   private static void pause(int ticks) {
      STEPS.add(age -> age >= ticks);
   }

   private static Tess tess() {
      return Company.tess(hunter);
   }

   private static void stand(double x, double y, double z) {
      hunter.moveTo(x, y, z, hunter.getYRot(), 0.0F);
      hunter.setOnGround(true);
      hunter.setDeltaMovement(Vec3.ZERO);
   }

   private static Mob foe(double x, double z) {
      Mob foe = EntityType.HUSK.create(level);
      foe.moveTo(x, Y, z, 0.0F, 0.0F);
      foe.finalizeSpawn(level, level.getCurrentDifficultyAt(foe.blockPosition()), MobSpawnType.COMMAND, null);
      foe.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.item.ItemStack.EMPTY);
      level.addFreshEntity(foe);
      foe.setTarget(hunter);
      return foe;
   }

   private static void floor(int x0, int z0, int x1, int z1) {
      for (BlockPos p : BlockPos.betweenClosed(x0, Y - 1, z0, x1, Y - 1, z1)) {
         level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
      }
   }

   private static Mob foe;
   private static float before;
   private static Tess first;

   private static void plan() {
      once(() -> {
         List<String> faults = Talk.faults();
         faults.forEach(fault -> Campaign.LOG.info("[tess test] talk: {}", fault));
         check("the talks are whole (" + Talk.scripts.size() + " read)", faults.isEmpty() && Talk.scripts.size() >= 2);
         for (BlockPos p : BlockPos.betweenClosed(-60, Y - 1, -24, 92, Y + 10, 24)) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2); // the Spire stands here
         }
         floor(-50, -20, 90, 20);
         stand(0.5, Y, 0.5);
         level.addNewPlayer(hunter);
         Company.join(hunter);
         check("Tess is there", tess() != null);
         first = tess();
      });
      // following
      once(() -> stand(20.5, Y, 0.5));
      within(140, "she comes along over 20 blocks", () -> tess().distanceTo(hunter) < 6.5);
      pause(40);
      once(() -> check("she keeps a little off (" + tess().distanceTo(hunter) + ")", tess().distanceTo(hunter) > 1.5));
      once(() -> {
         stand(20.5, Y, 0.5);
         Vec3 was = tess().position();
         tess().push(hunter);
         check("she is not pushed and does not push", !tess().isPushable() && tess().position().equals(was));
      });
      once(() -> {
         StringBuilder found = new StringBuilder();
         for (BlockPos p : BlockPos.betweenClosed(-60, Y - 1, -4, 60, Y + 2, 4)) {
            var state = level.getBlockState(p);
            if (p.getY() >= Y ? !state.isAir() : !state.is(Blocks.SMOOTH_STONE) && p.getX() >= -50) {
               found.append(p.toShortString()).append(" ").append(state.getBlock()).append("; ");
            }
         }
         check("the field is bare: " + found, found.isEmpty());
      });
      // running away from her at a sprint
      STEPS.add(age -> {
         hunter.setSprinting(true);
         stand(20.5 - age * 0.28, Y, 0.5);
         return age >= 200;
      });
      once(() -> {
         check("she keeps up with a sprint over 56 blocks (" + tess().distanceTo(hunter) + " behind)", tess().distanceTo(hunter) < 12.0);
         hunter.setSprinting(false);
      });
      // a wall with a gap
      once(() -> {
         stand(-20.5, Y, 0.5);
      });
      within(140, "she is with us before the wall", () -> tess().distanceTo(hunter) < 6.5);
      once(() -> {
         for (int z = -20; z <= 20; z++) {
            if (z != 9) {
               for (int y = 0; y < 3; y++) {
                  level.setBlock(new BlockPos(-10, Y + y, z), Blocks.STONE.defaultBlockState(), 2);
               }
            }
         }
         stand(0.5, Y, 0.5);
      });
      within(260, "she finds the gap in a wall", () -> tess().getX() > -9 && tess().distanceTo(hunter) < 7.0);
      // a ladder up, and down again
      once(() -> {
         for (BlockPos p : BlockPos.betweenClosed(12, Y, -3, 18, Y + 5, 3)) {
            level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
         }
         for (int y = 0; y < 6; y++) {
            level.setBlock(new BlockPos(11, Y + y, 0), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST), 2);
         }
         stand(15.5, Y + 6, 0.5);
      });
      STEPS.add(age -> {
         if (age == 0) {
            climbed = false;
         }
         climbed |= tess().onClimbable();
         boolean up = tess().getY() > Y + 5.5;
         if (up || age >= 400) {
            check("she climbs six blocks of ladder (" + age + " ticks)", up && climbed);
            return true;
         }
         return false;
      });
      pause(20);
      once(() -> stand(4.5, Y, 0.5));
      within(300, "she comes down again", () -> tess().getY() < Y + 0.6 && tess().distanceTo(hunter) < 7.5);
      // water
      once(() -> {
         for (BlockPos p : BlockPos.betweenClosed(29, Y - 4, -21, 45, Y - 1, 21)) {
            level.setBlock(p, p.getY() == Y - 4 || p.getX() == 29 || p.getX() == 45 || Math.abs(p.getZ()) == 21 ? Blocks.STONE.defaultBlockState() : Blocks.WATER.defaultBlockState(), 2);
         }
         stand(26.5, Y, 8.5);
      });
      within(260, "she is at the water", () -> tess().distanceTo(hunter) < 6.5);
      once(() -> stand(48.5, Y, 8.5));
      within(400, "she swims 15 blocks", () -> tess().getX() > 44.5 && tess().distanceTo(hunter) < 7.5);
      // lost
      once(() -> {
         hunter.setYRot(0.0F);
         hunter.setYHeadRot(0.0F);
         stand(-40.5, Y, 0.5);
      });
      within(40, "left 90 blocks behind, she is fetched", () -> tess().distanceTo(hunter) < 14.0);
      once(() -> {
         Vec3 to = tess().position().subtract(hunter.position()).normalize();
         check("and comes from behind her hunter's back", to.dot(Vec3.directionFromRotation(0.0F, 0.0F)) < 0.25);
         check("it is the same Tess", tess() == first);
      });
      // waiting
      once(() -> {
         Company.waits(hunter, tess(), true);
         stand(-15.5, Y, 0.5);
      });
      pause(100);
      once(() -> {
         check("told to wait she stays (" + tess().distanceTo(hunter) + ")", tess().distanceTo(hunter) > 15.0);
         Company.waits(hunter, tess(), false);
      });
      STEPS.add(age -> {
         if (age % 20 == 0) {
            var way = tess().getNavigation().createPath(hunter, 0);
            Campaign.LOG.info("[tess test]   coming: {} at {} ground {} hunter {} way {} goals {}", age, tess().position(), tess().onGround(), hunter.position(), way == null ? "none" : way.getNodeCount() + " to " + way.getEndNode().asBlockPos().toShortString() + " reaches " + way.canReach(), tess().running());
         }
         return age >= 100 || tess().distanceTo(hunter) < 7.0;
      });
      within(160, "called, she comes", () -> tess().distanceTo(hunter) < 7.0);
      // shut out: no way to her hunter, and not far
      once(() -> {
         stand(-40.5, Y, 14.5);
      });
      within(200, "she is with us in the corner", () -> tess().distanceTo(hunter) < 7.0);
      once(() -> {
         for (int z = -20; z <= 20; z++) {
            for (int y = 0; y < 3; y++) {
               level.setBlock(new BlockPos(-30, Y + y, z), Blocks.STONE.defaultBlockState(), 2);
            }
         }
         stand(-18.5, Y, 14.5);
      });
      within(260, "shut out, she turns up on our side", () -> tess().getX() > -29.5 && tess().distanceTo(hunter) < 14.0);
      once(() -> {
         for (BlockPos p : BlockPos.betweenClosed(-30, Y, -20, -30, Y + 2, 20)) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
         }
      });
      // in a pit three deep
      once(() -> {
         for (BlockPos p : BlockPos.betweenClosed(-37, Y - 5, -12, -33, Y - 1, -8)) {
            boolean in = p.getX() > -37 && p.getX() < -33 && p.getZ() > -12 && p.getZ() < -8 && p.getY() > Y - 5;
            level.setBlock(p, in ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2);
         }
         stand(-25.5, Y, -9.5);
         tess().teleportTo(-34.5, Y - 4, -9.5);
      });
      within(260, "fallen into a pit, she is out again", () -> tess().getY() > Y - 0.5 && tess().distanceTo(hunter) < 14.0);
      // the story's road
      once(() -> {
         List<String> faults = Steps.faults();
         faults.forEach(fault -> Campaign.LOG.info("[tess test] steps: {}", fault));
         check("the road is whole (" + Steps.road.size() + " steps, " + Steps.road.stream().mapToInt(Steps.Step::xp).sum() + " XP)", faults.isEmpty() && Steps.road.stream().filter(s -> s.chapter().equals("Chapter One")).count() == 11);
         Steps.begin(hunter);
         check("the story begins with the cart", Steps.now(hunter).equals("cart"));
         check("a step out of turn does nothing", !Steps.done(hunter, "pit") && Steps.now(hunter).equals("cart"));
         long had = com.sololeveling.Sys.data(hunter).xp;
         int level = com.sololeveling.Sys.data(hunter).level;
         Steps.done(hunter, "cart");
         Steps.done(hunter, "tollmen");
         check("a step pays its XP (level " + com.sololeveling.Sys.data(hunter).level + ")", com.sololeveling.Sys.data(hunter).level > level || com.sololeveling.Sys.data(hunter).xp > had);
         level = com.sololeveling.Sys.data(hunter).level;
         had = com.sololeveling.Sys.data(hunter).xp;
         check("and pays it once", !Steps.done(hunter, "tollmen") && com.sololeveling.Sys.data(hunter).level == level && com.sololeveling.Sys.data(hunter).xp == had);
         check("no lasting goal before the bell", Steps.state(hunter, false).lasting().isEmpty() && Steps.state(hunter, false).journal().size() == 2);
         for (String id : new String[] {"town", "toll", "roof", "post"}) {
            Steps.done(hunter, id);
         }
         check("after it, Find Ivo stays", Steps.state(hunter, false).lasting().equals("Find Ivo") && Story.of(hunter).get("where").equals("bell"));
         for (String id : new String[] {"way", "pit", "ruddock", "scales", "home"}) {
            Steps.done(hunter, id);
         }
         check("the chapter ends, with eleven entries", !Steps.now(hunter).equals("home") && Steps.state(hunter, false).journal().size() == 11);
      });
      // talking
      once(() -> {
         Talk.open(hunter, tess(), "cart");
         check("the talk begins", Talk.node(hunter).equals("snore"));
         int old = Talk.serial(hunter);
         Talk.pick(hunter, old, 1);
         check("an answer leads on", Talk.node(hunter).equals("before"));
         Talk.pick(hunter, old, 0);
         check("an answer to the last window does nothing", Talk.node(hunter).equals("before"));
         Talk.pick(hunter, Talk.serial(hunter), 2);
         check("what was said is remembered", Story.of(hunter).get("past").equals("mender") && Talk.node(hunter).equals("answer"));
         Talk.pick(hunter, Talk.serial(hunter), 0);
         check("the talk ends", !Talk.talking(hunter));
         var saved = Story.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, Story.of(hunter)).getOrThrow();
         check("the story survives saving", Story.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, saved).getOrThrow().holds("past=mender,tess=along,!ruddock"));
      });
      // fighting: a foe of plain health, and one with a level's worth
      for (double health : new double[] {20.0, 2000.0}) {
         String who = "a foe of " + (int) health + " health";
         once(() -> {
            stand(-25.5, Y, 0.5);
         });
         within(200, "she is ready for " + who, () -> tess().distanceTo(hunter) < 7.0);
         once(() -> {
            foe = foe(-37.5, 0.5);
            foe.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
            foe.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
            foe.setHealth(foe.getMaxHealth());
            before = foe.getHealth();
         });
         within(200, "she hits " + who, () -> foe.getHealth() < before);
         once(() -> {
            float blow = (before - foe.getHealth()) / foe.getMaxHealth();
            check("her blow is a sixteenth of it (" + blow + ")", Math.abs(blow - Company.SHARE) < 0.011F);
            foe.setHealth(foe.getMaxHealth() * 0.1F + 1.0F);
         });
         within(600, "she wears it down", () -> foe.getHealth() <= 2.0F);
         pause(200); // and now she holds back
         once(() -> {
            check("she leaves the last blow to her hunter (" + foe.getHealth() + " left)", foe.isAlive() && foe.getHealth() >= 1.0F && foe.getHealth() <= 2.0F);
            foe.discard();
         });
      }
      // what she leaves alone
      once(() -> {
         foe = EntityType.COW.create(level);
         foe.moveTo(-20.5, Y, 4.5, 0.0F, 0.0F);
         level.addFreshEntity(foe);
         hunter.setLastHurtMob(foe);
      });
      pause(100);
      once(() -> {
         check("she does not shoot a cow her hunter struck", foe.getHealth() == foe.getMaxHealth() && !tess().fights());
         foe.discard();
         before = tess().getHealth();
         tess().hurt(level.damageSources().playerAttack(hunter), 50.0F);
         check("her hunter cannot hurt her", tess().getHealth() == before);
      });
      // going down
      once(() -> {
         foe = foe(-22.5, -6.5);
         foe.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
         foe.setTarget(tess());
         for (int i = 0; i < 4; i++) {
            tess().invulnerableTime = 0;
            tess().hurt(level.damageSources().mobAttack(foe), 1000.0F);
         }
         check("four blows of 1000 do not put her down (" + tess().getHealth() + " left)", !tess().down() && tess().isAlive());
         for (int i = 0; i < 2; i++) {
            tess().invulnerableTime = 0;
            tess().hurt(level.damageSources().mobAttack(foe), 1000.0F);
         }
         check("more do, and she lives", tess().down() && tess().isAlive());
         check("her foe lets go of her", foe.getTarget() != tess());
         foe.setTarget(tess());
         check("and cannot take her again", foe.getTarget() != tess());
         foe.discard();
      });
      STEPS.add(age -> {
         if (age % 4 == 0 && age > 0) {
            tess().mobInteract(hunter, InteractionHand.MAIN_HAND);
         }
         if (!tess().down() || age > 80) {
            check("holding use helps her up (" + age + " ticks)", !tess().down() && age >= 24);
            return true;
         }
         return false;
      });
      once(() -> {
         tess().mobInteract(hunter, InteractionHand.MAIN_HAND);
         check("the hand still held opens no talk", !Talk.talking(hunter));
      });
      pause(70);
      once(() -> tess().goDown());
      within(Tess.DOWN_TICKS + 20, "alone she gets up by herself", () -> !tess().down());
      // gone with her chunk: another takes her place, and the old one may not come back
      once(() -> {
         first = tess();
         first.discard();
      });
      STEPS.add(age -> {
         if (age % 20 == 0) {
            Company.look(hunter); // the hand-moved hunter has no tick of its own
         }
         if (tess() != null || age > 200) {
            check("lost for good, she is there again (" + age + " ticks)", tess() != null && tess().distanceTo(hunter) < 14.0);
            return true;
         }
         return false;
      });
      once(() -> check("there is one Tess", level.getEntities(Campaign.TESS.get(), t -> t.isAlive()).size() == 1));
   }

   private static boolean climbed;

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
         for (int x = -4; x <= 6; x++) {
            for (int z = -2; z <= 2; z++) {
               level.setChunkForced(x, z, true);
            }
         }
         hunter = new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes("campaign-test".getBytes()), "Hunter"));
         plan();
         return;
      }
      if (at < STEPS.size()) {
         try {
            if (STEPS.get(at).tick(age++)) {
               at++;
               age = 0;
            }
         } catch (RuntimeException e) {
            Campaign.LOG.error("[tess test] step {} broke", at, e);
            failed++;
            at++;
            age = 0;
         }
      } else {
         Campaign.LOG.info("[tess test] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
      }
   }
}
