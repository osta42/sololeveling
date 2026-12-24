package com.hollowcrown.client;

import com.hollowcrown.CampBuild;
import com.hollowcrown.Camps;
import com.hollowcrown.HollowCrown;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Takes two camps for real, Solo Leveling and Hollow Crown together: comes near the western mouth camp, answers yes to
 * the System's question, checks that a walker gets from the road to the waygate, kills the garrison, sees the camp
 * secured, travels by the camp map's own rule to the held inner camp, takes that too and travels back. Not part of the
 * mod. hollowcrown/tools/camp-trial.sh copies it in, runs it in a light test game and takes it out again.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class CampTrial {
   private static int t, step;
   private static int camp;
   private static double[] from;

   private static void log(String s, Object... a) {
      HollowCrown.LOG.info("[camp trial] " + String.format(s, a));
   }

   private static Object call(String name, Class<?>[] types, Object... args) throws Exception {
      Method m = Class.forName("com.sololeveling.Camps").getDeclaredMethod(name, types);
      m.setAccessible(true);
      return m.invoke(null, args);
   }

   private static Object field(String name) throws Exception {
      var f = Class.forName("com.sololeveling.Camps").getDeclaredField(name);
      f.setAccessible(true);
      return f.get(null);
   }

   private static int index(String name) {
      for (int i = 0; i < Camps.ALL.size(); i++) {
         if (Camps.ALL.get(i).name().equals(name)) {
            return i;
         }
      }
      throw new IllegalStateException(name);
   }

   private static void shoot(String name) {
      Minecraft mc = Minecraft.getInstance();
      mc.execute(() -> Screenshot.grab(mc.gameDirectory, "trial-" + name + ".png", mc.getMainRenderTarget(), msg -> {
      }));
   }

   /** True once every chunk under the camp is far enough loaded for its creatures to be found by the server. */
   private static boolean loaded(ServerLevel level, Camps.Camp c) {
      for (int dx = -16; dx <= 16; dx += 16) {
         for (int dz = -16; dz <= 16; dz += 16) {
            if (!level.isPositionEntityTicking(new BlockPos(c.x() + dx, c.y(), c.z() + dz))) {
               return false;
            }
         }
      }
      return true;
   }

   /** Why a garrison monster goes, if it goes. */
   @SubscribeEvent
   public static void left(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event) {
      if (event.getLevel() instanceof ServerLevel && (step == 2 || step == 6) && t < 60 && event.getEntity() instanceof net.minecraft.world.entity.Mob mob) {
         log("tick %d: %s left at %s, reason %s, health %.0f", t, mob.getType().toShortString(), mob.blockPosition().toShortString(), mob.getRemovalReason(), mob.getHealth());
      }
   }

   private static void next() {
      step++;
      t = 0;
   }

   @SubscribeEvent
   public static void tick(ServerTickEvent.Post event) {
      if (event.getServer().getPlayerList().getPlayers().isEmpty()) {
         return;
      }
      try {
         run(event.getServer().getPlayerList().getPlayers().getFirst());
      } catch (Throwable e) {
         HollowCrown.LOG.error("[camp trial] FAILED at step " + step, e);
         step = 99;
      }
   }

   private static void run(ServerPlayer player) throws Exception {
      ServerLevel level = player.serverLevel();
      Class<?> site = Class.forName("com.sololeveling.Camps$Site");
      t++;
      Camps.Camp c = Camps.ALL.get(camp);
      Object here = call("site", new Class<?>[] {int.class}, camp);
      switch (step) {
         case 0 -> {
            if (t > 240) { // the picture run has made its world and put the hunter by the camp
               // the picture world is peaceful, where every monster is taken away in the tick it appears
               log("the world was on %s", level.getDifficulty());
               level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
               camp = index("pass-mouth");
               next();
            }
         }
         case 1, 5 -> {
            Integer inside = ((Map<UUID, Integer>) field("INSIDE")).get(player.getUUID());
            if (inside == null && t % 60 == 1) {
               // the last steps up the road, in under the radius
               int[] f = CampBuild.front(camp);
               int x = c.x() + f[0] * 40, z = c.z() + f[1] * 40;
               player.teleportTo(level, x + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1, z + 0.5, 0, 0);
            }
            boolean loaded = loaded(level, c);
            if (inside != null && inside == camp && t == 141) {
               log("%s: seven seconds after coming, all its chunks hold monsters: %s", c.name(), loaded);
            }
            if (inside != null && inside == camp && t > 140 && loaded) {
               log("%s: asked after %d ticks", c.name(), t);
               log("%s: near it, asked; held, secured=%s", c.name(), call("secured", new Class<?>[] {ServerLevel.class, site}, level, here));
               walk(level, c);
               shoot(c.name() + "-held");
               call("accept", new Class<?>[] {ServerLevel.class, ServerPlayer.class, site}, level, player, here);
               next();
            }
         }
         case 2, 6 -> {
            Object fight = ((Map<Integer, Object>) field("FIGHTS")).get(camp);
            if (t == 1) {
               int[] f = CampBuild.front(camp);
               player.teleportTo(level, c.x() + f[0] * 9 + 0.5, c.y() + 14, c.z() + f[1] * 9 + 0.5, 0, 60);
            }
            if (t <= 25 && fight != null && t % 5 == 1) {
               int found = 0;
               for (UUID id : mobs(fight)) {
                  found += level.getEntity(id) != null ? 1 : 0;
               }
               log("%s: tick %d, %d monsters listed, %d found", c.name(), t, mobs(fight).size(), found);
            }
            if (t == 40) {
               if (fight == null) {
                  throw new IllegalStateException("no fight began");
               }
               int stuck = 0, wet = 0;
               List<UUID> mobs = mobs(fight);
               for (UUID id : mobs) {
                  Entity e = level.getEntity(id);
                  if (e != null) {
                     stuck += e.isInWall() ? 1 : 0;
                     wet += e.isInWater() ? 1 : 0;
                  }
               }
               log("%s: fight on, %d monsters, %d in a wall, %d in water", c.name(), mobs.size(), stuck, wet);
               shoot(c.name() + "-fight");
            }
            if (t > 60 && t % 4 == 0 && fight != null) {
               for (UUID id : mobs(fight)) {
                  if (level.getEntity(id) instanceof LivingEntity e && e.isAlive()) {
                     e.invulnerableTime = 0;
                     e.hurt(level.damageSources().playerAttack(player), 1.0e6F);
                     break;
                  }
               }
            }
            if (t > 60 && fight == null) {
               boolean safe = (boolean) call("secured", new Class<?>[] {ServerLevel.class, site}, level, here);
               log("%s: all dead after %d ticks, secured=%s, keystone lit=%s", c.name(), t, safe, level.getBlockState(new BlockPos(c.x(), c.y() + 7, c.z())).is(Blocks.SEA_LANTERN));
               if (!safe) {
                  throw new IllegalStateException("not secured");
               }
               next();
            } else if (t > 1500) {
               throw new IllegalStateException("the fight did not end");
            }
         }
         case 3, 7 -> {
            if (t == 30) {
               shoot(c.name() + "-secured");
            }
            if (t == 60) {
               player.teleportTo(level, c.x() + 2.5, c.y() + 2, c.z() + 2.5, 0, 0);
            }
            if (t == 90) {
               next();
            }
         }
         case 4 -> travel(player, "pass-gate", true);
         case 8 -> travel(player, "pass-mouth", false);
         case 9 -> {
            log("PASSED: two camps entered, fought, secured and travelled between");
            step = 99;
         }
         default -> {
         }
      }
   }

   private static void travel(ServerPlayer player, String name, boolean held) throws Exception {
      int to = index(name);
      Camps.Camp c = Camps.ALL.get(to);
      boolean ok = (boolean) call("travel", new Class<?>[] {ServerPlayer.class, int.class}, player, to);
      double d = Math.hypot(player.getX() - c.x() - 0.5, player.getZ() - c.z() - 0.5);
      log("travel from %s to %s (%s): %s, arrived %.1f from its waygate at y %.1f, camp ground %d", Camps.ALL.get(camp).name(), name, held ? "held" : "secured", ok, d, player.getY(), c.y());
      if (!ok || d > 60) {
         throw new IllegalStateException("travel refused");
      }
      camp = to;
      next();
   }

   @SuppressWarnings("unchecked")
   private static List<UUID> mobs(Object fight) throws Exception {
      var f = fight.getClass().getDeclaredField("mobs");
      f.setAccessible(true);
      return new ArrayList<>((List<UUID>) f.get(fight));
   }

   /** A zombie looks for a way on foot from outside the entrance to the hearth, and from the hearth to the back of the camp. */
   private static void walk(ServerLevel level, Camps.Camp c) {
      int[] f = CampBuild.front(camp);
      int x = c.x() + f[0] * 27, z = c.z() + f[1] * 27;
      BlockPos start = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
      Zombie zombie = new Zombie(EntityType.ZOMBIE, level);
      zombie.moveTo(start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 0, 0);
      zombie.setOnGround(true);
      zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(64);
      BlockPos goal = new BlockPos(c.x() + f[0] * 3, c.y() + 1, c.z() + f[1] * 3);
      Path path = zombie.getNavigation().createPath(goal, 1);
      log("%s: on foot from %s to the waygate: %s", c.name(), start.toShortString(), path == null ? "no path" : (path.canReach() ? "reached" : "stops at " + path.getEndNode()) + " in " + path.getNodeCount() + " steps");
      zombie.discard();
   }
}
