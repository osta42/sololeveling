package com.huntercampaign;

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
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Ruddock's two scenes with a hunter moved by hand: :campaign:runRuddockServer, "[ruddock test]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_ruddock")
public final class RuddockTest {
   private static final boolean ON = Boolean.getBoolean("huntercampaign.ruddock");
   private static final int Y = 250;

   private interface Step {
      boolean tick(int age);
   }

   private static final class Hunter extends FakePlayer {
      Hunter(ServerLevel level) {
         super(level, new GameProfile(UUID.nameUUIDFromBytes("ruddock-test".getBytes()), "Hunter"));
      }

      @Override
      public void teleportTo(double x, double y, double z) {
         this.setPos(x, y, z); // the real one is moved through its connection, which this has not
      }

      @Override
      public void die(DamageSource source) {
         // a FakePlayer does nothing here; a real one asks first, as this does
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
   private static Ruddock he;
   private static int at, age, passed, failed;
   private static boolean started, finished, seen;
   private static float before;

   private RuddockTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 100000)
   @PrefixGameTestTemplate(false)
   public static void ruddock(GameTestHelper helper) {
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
      Campaign.LOG.info("[ruddock test] {} {}", good ? "ok  " : "FAIL", what);
   }

   private static void once(Runnable what) {
      STEPS.add(age -> {
         what.run();
         return true;
      });
   }

   private static void within(int ticks, String what, BooleanSupplier good) {
      STEPS.add(age -> {
         boolean is = good.getAsBoolean();
         if (is || age >= ticks) {
            check(what + " (" + age + " ticks; he is at " + he.act() + ", part " + he.part() + ", " + he.getHealth() + "; the hunter has " + hunter.getHealth() + ")", is);
            return true;
         }
         return false;
      });
   }

   private static void pause(int ticks) {
      STEPS.add(age -> age >= ticks);
   }

   private static void stand(double x, double z) {
      hunter.moveTo(x, Y, z, -90.0F, 0.0F);
      hunter.setOnGround(true);
      hunter.setDeltaMovement(Vec3.ZERO);
   }

   private static void hit(float much) {
      he.invulnerableTime = 0;
      he.hurt(level.damageSources().playerAttack(hunter), much);
   }

   /** Down to this share of his health, in blows no larger than he takes. */
   private static void wear(float to) {
      STEPS.add(age -> {
         if (he.getHealth() / he.getMaxHealth() <= to || !he.fights()) {
            return true;
         }
         hit(he.getMaxHealth() * 0.04F);
         return age > 400;
      });
   }

   private static void plan() {
      once(() -> {
         List<String> faults = Talk.faults();
         faults.forEach(fault -> Campaign.LOG.info("[ruddock test] talk: {}", fault));
         check("the talks are whole (" + Talk.scripts.size() + ")", faults.isEmpty() && Talk.scripts.size() >= 4);
         for (BlockPos p : BlockPos.betweenClosed(-40, Y - 1, -20, 40, Y + 12, 20)) {
            level.setBlock(p, (p.getY() < Y ? Blocks.SMOOTH_STONE : Blocks.AIR).defaultBlockState(), 2);
         }
         stand(0.5, 0.5);
         level.addNewPlayer(hunter);
         hunter.setGameMode(GameType.SURVIVAL);
         Sys.applyAttributes(hunter);
         hunter.setHealth(hunter.getMaxHealth());
         Steps.jump(hunter, "toll");
         he = Ruddock.toll(hunter, new Vec3(12.5, Y, 0.5));
         check("he is level 14 (" + Mobs.level(he) + ") with " + he.getMaxHealth() + " health", Mobs.level(he) == 14);
      });
      // the square
      within(200, "he comes up and speaks", () -> Talk.talking(hunter) && he.distanceTo(hunter) < 4.0);
      once(() -> {
         Talk.pick(hunter, Talk.serial(hunter), 0);
         check("the answer is heard", Talk.node(hunter).equals("me"));
         Talk.pick(hunter, Talk.serial(hunter), -1);
         Combat.parry(hunter); // it makes no difference
      });
      within(60, "one blow leaves half a heart, parry or not", () -> hunter.getHealth() == 1.0F);
      within(30, "the hunter lies on the ground", () -> hunter.getForcedPose() == net.minecraft.world.entity.Pose.SWIMMING);
      within(140, "and gets up again", () -> hunter.getForcedPose() == null);
      within(300, "the step is over", () -> Steps.now(hunter).equals("roof"));
      once(() -> check("nobody died of it", hunter.isAlive() && hunter.getHealth() >= 1.0F));
      within(260, "he walks off and is gone", () -> he.isRemoved());
      // struck first in the square: the same
      once(() -> {
         hunter.removeAllEffects();
         hunter.setHealth(hunter.getMaxHealth());
         stand(0.5, 0.5);
         he = Ruddock.toll(hunter, new Vec3(8.5, Y, 0.5));
      });
      pause(3);
      once(() -> {
         float had = he.getHealth();
         hit(50.0F);
         check("a first blow does nothing to him", he.getHealth() == had);
      });
      within(20, "and is answered the same", () -> hunter.getHealth() == 1.0F);
      once(() -> he.discard());
      // the pit
      once(() -> {
         hunter.removeAllEffects();
         hunter.setForcedPose(null);
         hunter.setHealth(hunter.getMaxHealth());
         Steps.jump(hunter, "ruddock");
         stand(-20.5, 0.5);
         he = Ruddock.pit(hunter, new Vec3(0.5, Y, 0.5));
      });
      pause(60);
      once(() -> {
         check("he waits", he.mode() == Ruddock.WAITING);
         stand(-6.5, 0.5);
      });
      within(20, "near, it begins", () -> he.fights());
      once(() -> hit(5.0F)); // cuts his talk short
      within(160, "he draws back for the dash", () -> he.act() == Ruddock.WIND);
      within(40, "the dash takes a good part, not all", () -> hunter.getHealth() < hunter.getMaxHealth() * 0.85F && hunter.getHealth() > hunter.getMaxHealth() * 0.5F);
      // parried
      once(() -> {
         stand(he.getX() - 7.0, 0.5);
         hunter.setHealth(hunter.getMaxHealth());
      });
      STEPS.add(age -> {
         if (he.act() == Ruddock.STAND && he.distanceTo(hunter) < 5.5) {
            stand(he.getX() - 7.0, 0.5);
         }
         if (he.act() == Ruddock.DASH || he.act() == Ruddock.WIND && he.since(0.0F) >= Ruddock.SIGN - 1) {
            Sys.data(hunter).time("parry.cd", 0L);
            if (Sys.data(hunter).time("parry.until") < level.getGameTime()) {
               Combat.parry(hunter);
            }
         }
         seen |= level.tickRateManager().isFrozen();
         if (seen || age > 400) {
            check("the dash parried, everything stops (" + age + " ticks)", seen && hunter.getHealth() == hunter.getMaxHealth());
            return true;
         }
         return false;
      });
      within(Ruddock.BREATH + 10, "for a breath only", () -> !level.tickRateManager().isFrozen());
      once(() -> check("it throws him back", he.act() == Ruddock.REEL));
      // dodged
      STEPS.add(age -> {
         if (age == 0) {
            seen = false;
            hunter.setHealth(hunter.getMaxHealth());
         }
         if (he.act() == Ruddock.STAND && he.distanceTo(hunter) < 5.5) {
            stand(he.getX() - 7.0, 0.5);
         }
         if (he.act() == Ruddock.WIND && he.since(0.0F) >= Ruddock.SIGN - 2) {
            hunter.moveTo(hunter.getX(), Y, 4.5); // a step aside once he has chosen his line
            seen = true;
         }
         if (seen && he.act() == Ruddock.REST || age > 400) {
            check("a step aside at the glint and the dash misses", seen && hunter.getHealth() == hunter.getMaxHealth());
            stand(hunter.getX(), 0.5);
            return true;
         }
         return false;
      });
      // the slate
      wear(0.6F);
      within(30, "hurt, he goes for the ropes", () -> he.part() == 2 && he.act() == Ruddock.ROPE);
      STEPS.add(age -> {
         // the hunter is beyond his reach, and he walks in under it
         if (age == 0) {
            before = he.getHealth();
            he.drop(he.position());
            hunter.setHealth(hunter.getMaxHealth());
            stand(he.getX() - 9.0, 6.5);
         }
         he.setDeltaMovement(Vec3.ZERO);
         he.getNavigation().stop();
         if (he.getHealth() < before || age > 60) {
            check("slate on his head hurts and stops him (" + age + " ticks)", he.getHealth() < before && he.act() == Ruddock.REEL);
            return true;
         }
         return false;
      });
      STEPS.add(age -> {
         if (age == 0) {
            hunter.setHealth(hunter.getMaxHealth());
            stand(-30.5, 12.5);
            he.drop(hunter.position());
         }
         if (hunter.getHealth() < hunter.getMaxHealth() || age > 60) {
            check("and on the hunter's it hurts too, without killing", hunter.getHealth() < hunter.getMaxHealth() && hunter.getHealth() > hunter.getMaxHealth() * 0.4F);
            return true;
         }
         return false;
      });
      once(() -> check("no slate stays lying about", BlockPos.betweenClosedStream(-40, Y, -20, 40, Y + 3, 20).allMatch(p -> level.getBlockState(p).isAir())));
      // a fall
      STEPS.add(age -> {
         if (age == 0) {
            stand(he.getX() - 6.0, 0.5);
         }
         if (Story.of(hunter).number("ruddock.falls") == 0) {
            hunter.setHealth(Math.min(hunter.getHealth(), 1.0F));
            return age > 400;
         }
         check("nobody dies there: awake at the start, whole (" + hunter.position() + ")", hunter.isAlive() && hunter.getHealth() == hunter.getMaxHealth() && hunter.position().distanceTo(new Vec3(-20.5, Y, 0.5)) < 0.1);
         check("he waits again, in the part that was reached", he.getHealth() == he.getMaxHealth() * 0.66F && he.part() == 2 && he.mode() == Ruddock.WAITING);
         he.discard();
         he = Ruddock.pit(hunter, new Vec3(0.5, Y, 0.5)); // as when the game was left in the middle of it
         check("and whoever leaves the game comes back to that part too", he.getHealth() == he.getMaxHealth() * 0.66F && he.part() == 2);
         return true;

      });
      pause(60);
      once(() -> stand(-6.5, 0.5));
      within(30, "it begins again", () -> he.fights());
      // the empty window
      wear(0.3F);
      within(60, "nearly beaten, he looks for the window", () -> he.part() == 3);
      STEPS.add(age -> {
         hunter.setHealth(hunter.getMaxHealth());
         if (he.act() == Ruddock.STAND && he.distanceTo(hunter) < 5.5) {
            stand(he.getX() > 0 ? he.getX() - 7.0 : he.getX() + 7.0, 0.5);
         }
         if (he.act() == Ruddock.OPEN || age > 600) {
            check("three dashes, and his guard is open (" + age + " ticks)", he.act() == Ruddock.OPEN);
            return true;
         }
         return false;
      });
      wear(0.0F);
      once(() -> {
         check("beaten he kneels and lives (" + he.getHealth() + ")", he.isAlive() && he.act() == Ruddock.KNEEL && he.getHealth() >= 1.0F);
         check("the step is done", Steps.now(hunter).equals("scales"));
      });
      within(70, "and he speaks", () -> Talk.talking(hunter) && Talk.node(hunter).equals("knees"));
      once(() -> {
         float had = he.getHealth();
         hit(50.0F);
         check("nobody can strike him on his knees", he.getHealth() == had);
      });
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
         for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 2; z++) {
               level.setChunkForced(x, z, true);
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
         try {
            if (STEPS.get(at).tick(age++)) {
               at++;
               age = 0;
            }
         } catch (RuntimeException e) {
            Campaign.LOG.error("[ruddock test] step {} broke", at, e);
            failed++;
            at++;
            age = 0;
         }
      } else {
         Campaign.LOG.info("[ruddock test] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
      }
   }
}
