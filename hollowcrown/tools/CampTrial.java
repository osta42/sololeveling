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
 * Takes the camps for real, Solo Leveling and Hollow Crown together: comes near the first one, answers yes to
 * the System's question, checks that a walker gets from the road to the waygate, that the garrison is whole and stands at the
 * places the camp names for it (CampBuild.spots), kills it, sees the camp
 * secured, travels by the camp map's own rule to the next held camp inward, goes on foot to the next route, and when all
 * are secured travels to every one of them. Then it opens the ten wayside chests. What is wrong is noted and the round goes on, so one run shows everything. Not part of the
 * mod. hollowcrown/tools/camp-trial.sh copies it in, runs it in a light test game and takes it out again.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class CampTrial {
   /** The camps in the order they are taken: the environment's TRIAL_CAMPS ("all" for the twenty, each road inward and then the edge camps between), or the valley's northern, eastern and southern ones. */
   private static final String[] ROUND = round(System.getenv("TRIAL_CAMPS"));
   /** Where ValleyWayside sets its chests. */
   private static final int[][] CHESTS = {{-275, 307}, {-298, -390}, {-396, -672}, {-580, -488}, {210, -628}, {314, -629}, {597, 153}, {457, 367}, {145, 688}, {-472, 612}};
   private static final List<String> WRONG = new ArrayList<>();
   private static int t, step, at, chest;
   private static int camp;

   private static String[] round(String asked) {
      if (asked == null) {
         return "frost-mouth,frost-gate,ember-mouth,ember-gate,verdant-mouth,verdant-gate".split(",");
      }
      if (!asked.equals("all")) {
         return asked.split(",");
      }
      // by road, the ones without a road last; along a road from the fog inward
      return Camps.ALL.stream().sorted(java.util.Comparator.comparingInt((Camps.Camp c) -> c.route() < 0 ? 9 : c.route()).thenComparingDouble(c -> -Math.hypot(c.x(), c.z()))).map(Camps.Camp::name).toArray(String[]::new);
   }

   private static void log(String s, Object... a) {
      HollowCrown.LOG.info("[camp trial] " + String.format(s, a));
   }

   private static void wrong(String s, Object... a) {
      WRONG.add(String.format(s, a));
      log("WRONG: " + s, a);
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
      if (event.getLevel() instanceof ServerLevel && step == 2 && t < 60 && event.getEntity() instanceof net.minecraft.world.entity.Mob mob) {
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
               if (ROUND[0].equals("none")) { // the chests alone
                  step = 4;
               } else {
                  camp = index(ROUND[0]);
               }
               next();
            }
         }
         case 1 -> {
            Integer inside = ((Map<UUID, Integer>) field("INSIDE")).get(player.getUUID());
            if ((inside == null || inside != camp) && t % 60 == 1) {
               // the last steps up the road, in under the radius
               int[] f = CampBuild.front(camp);
               int x = c.x() + f[0] * 40, z = c.z() + f[1] * 40;
               player.teleportTo(level, x + 0.5, ground(level, x, z), z + 0.5, 0, 0);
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
         case 2 -> {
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
            if (t == 1 && fight != null) {
               standing(level, c, mobs(fight), "as they rise");
               places(level, c, here, mobs(fight));
            }
            if (t == 40) {
               if (fight == null) {
                  throw new IllegalStateException("no fight began");
               }
               standing(level, c, mobs(fight), "two seconds on");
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
               if (!level.getBlockState(new BlockPos(c.x(), c.y() + 7, c.z())).is(Blocks.SEA_LANTERN)) {
                  wrong("%s: waygate not lit", c.name());
               }
               if (!safe) {
                  throw new IllegalStateException("not secured");
               }
               next();
            } else if (t > 1500) {
               throw new IllegalStateException("the fight did not end");
            }
         }
         case 3 -> {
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
         case 4 -> {
            if (t == 1 || t % 20 == 0) {
               at++;
               String to = ROUND[at % ROUND.length];
               if (at >= ROUND.length) { // all are secured: to every one in turn
                  travel(player, to, false);
                  step = at < ROUND.length * 2 - 1 ? 4 : 5;
                  t = step == 4 ? 1 : 0;
               } else if (next(level, here) == index(to)) { // the map opens a held camp only to the next one inward
                  travel(player, to, true);
                  step = 1;
               } else {
                  camp = index(to);
                  Camps.Camp n = Camps.ALL.get(camp);
                  int[] f = CampBuild.front(camp);
                  int x = n.x() + f[0] * 44, z = n.z() + f[1] * 44;
                  player.teleportTo(level, x + 0.5, ground(level, x, z), z + 0.5, 0, 0);
                  step = 1;
                  t = 1;
               }
            }
         }
         case 5 -> chests(level, player);
         case 6 -> {
            log(WRONG.isEmpty() ? "PASSED: %d camps entered, fought, secured and travelled between, %d chests opened" : "FAILED: %d camps, %d chests, wrong: " + String.join("; ", WRONG).replace("%", "%%"), ROUND[0].equals("none") ? 0 : ROUND.length, CHESTS.length);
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

   /** The held camp the map opens from here, as Solo Leveling reckons it, or -1. */
   private static int next(ServerLevel level, Object from) throws Exception {
      Object store = call("store", new Class<?>[] {ServerLevel.class}, level);
      Object to = call("nextHeld", new Class<?>[] {store.getClass(), from.getClass()}, store, from);
      return to == null ? -1 : (int) to.getClass().getMethod("index").invoke(to);
   }

   /** The garrison has its full number, and stands where the camp says. A monster too big for its place goes to the rings, which is no fault. */
   private static void places(ServerLevel level, Camps.Camp c, Object site, List<UUID> mobs) throws Exception {
      int due = (int) call("garrison", new Class<?>[] {String.class}, c.name()) + 1;
      if (mobs.size() != due) {
         wrong("%s: %d monsters rose, not %d", c.name(), mobs.size(), due);
      }
      double[][] spots = CampBuild.spots(camp), read = (double[][]) call("places", new Class<?>[] {site.getClass()}, site);
      if (spots == null) {
         log("%s: names no places, its garrison stands in rings", c.name());
         return;
      }
      if (!java.util.Arrays.deepEquals(spots, read)) {
         wrong("%s: Solo Leveling did not take the camp's places", c.name());
      }
      int there = 0, all = Math.min(spots.length, mobs.size());
      StringBuilder off = new StringBuilder();
      for (int i = 0; i < all; i++) {
         Entity e = level.getEntity(mobs.get(i));
         if (e != null && Math.hypot(e.getX() - spots[i][0], e.getZ() - spots[i][1]) < 1.5) {
            there++;
         } else {
            off.append(String.format(" %d (%s)", i, e == null ? "gone" : e.getType().toShortString()));
         }
      }
      log("%s: %d of %d at their own places%s", c.name(), there, all, off.isEmpty() ? "" : ", not:" + off);
      if (there * 2 < all) {
         wrong("%s: only %d of %d at their own places", c.name(), there, all);
      }
   }

   private static void standing(ServerLevel level, Camps.Camp c, List<UUID> mobs, String when) {
      int stuck = 0, wet = 0, found = 0;
      for (UUID id : mobs) {
         Entity e = level.getEntity(id);
         if (e != null) {
            found++;
            stuck += e.isInWall() ? 1 : 0;
            wet += e.isInWater() || !level.getFluidState(e.blockPosition()).isEmpty() ? 1 : 0;
         }
      }
      log("%s: %s, %d monsters, %d found, %d in a wall, %d in water", c.name(), when, mobs.size(), found, stuck, wet);
      if (stuck + wet > 0 || found < mobs.size() || found < 5) {
         wrong("%s: %s, %d of %d found, %d in a wall, %d in water", c.name(), when, found, mobs.size(), stuck, wet);
      }
   }

   /** Goes to each wayside chest, sees whose loot it holds, opens it as a hunter does and counts what is inside. */
   private static void chests(ServerLevel level, ServerPlayer player) {
      if (chest == CHESTS.length) {
         rolls(level, player);
         next();
         return;
      }
      int x = CHESTS[chest][0], z = CHESTS[chest][1];
      if (t == 1) {
         // on the side it opens to, looking at it
         int hx = x, hz = z, hy = ground(level, x, z);
         level.getChunk(x >> 4, z >> 4);
         BlockPos at = find(level, x, z);
         if (at != null) {
            var open = level.getBlockState(at).getValue(net.minecraft.world.level.block.ChestBlock.FACING);
            hx += 2 * open.getStepX();
   hz += 2 * open.getStepZ();
   // level with the chest, not on a branch over it: the highest free place from one above it to three below
   level.getChunk(hx >> 4, hz >> 4);
   hy = at.getY() + 1;
   while (hy > at.getY() - 3 && level.getBlockState(new BlockPos(hx, hy - 1, hz)).getCollisionShape(level, new BlockPos(hx, hy - 1, hz)).isEmpty()) {
      hy--;
   }
}
player.teleportTo(level, hx + 0.5, hy, hz + 0.5, (float) Math.toDegrees(Math.atan2(hx - x, z - hz)), 40);
      }
      if (t == 45) {
         shoot("chest-" + (chest + 1));
      }
      if (t < 50) {
         return;
      }
      BlockPos pos = find(level, x, z);
      if (pos == null || !(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity box)) {
         wrong("chest %d at %d, %d: %s", chest + 1, x, z, pos == null ? "no chest" : "a chest without its contents");
      } else {
         String table = box.getLootTable() == null ? "none" : box.getLootTable().location().toString();
         // a right click: nothing opens when something sits on the lid, and it closes again when the hunter is too far off
         double far = Math.sqrt(player.distanceToSqr(pos.getCenter()));
// nothing solid between the hunter's eyes and the chest, and the hunter not inside a block
var seen = level.clip(new net.minecraft.world.level.ClipContext(player.getEyePosition(), pos.getCenter(), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player));
boolean reach = seen.getBlockPos().equals(pos) && !player.isInWall();
level.getBlockState(pos).useWithoutItem(level, player, new net.minecraft.world.phys.BlockHitResult(pos.getCenter(), net.minecraft.core.Direction.UP, pos, false));
         boolean opened = player.containerMenu instanceof net.minecraft.world.inventory.ChestMenu && player.containerMenu.stillValid(player);
         StringBuilder in = new StringBuilder();
         int stacks = 0;
         for (int i = 0; i < box.getContainerSize(); i++) {
            var item = box.getItem(i);
            if (!item.isEmpty()) {
               stacks++;
               in.append(stacks > 1 ? ", " : "").append(item);
            }
         }
         player.closeContainer();
         log("chest %d at %s, hunter %.1f away, in clear reach %s: loot %s, opened %s, %d stacks: %s", chest + 1, pos.toShortString(), far, reach, table, opened, stacks, in);
         if (!table.equals("hollow_crown:valley/cache") || !opened || !reach || stacks == 0) {
            wrong("chest %d at %s: in clear reach %s, loot %s, opened %s, %d stacks", chest + 1, pos.toShortString(), reach, table, opened, stacks);
         }
      }
      chest++;
      t = 0;
   }

   /** The first free height at a column, the land made first if need be. */
   private static int ground(ServerLevel level, int x, int z) {
      level.getChunk(x >> 4, z >> 4);
      return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
   }

   private static BlockPos find(ServerLevel level, int x, int z) {
      int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
      for (int y = top + 1; y > top - 40; y--) {
         if (level.getBlockState(new BlockPos(x, y, z)).is(Blocks.CHEST)) {
            return new BlockPos(x, y, z);
         }
      }
      return null;
   }

   /** The chests' loot rolled five thousand times: the poorest it ever gives. */
   private static void rolls(ServerLevel level, ServerPlayer player) {
      var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
            net.minecraft.resources.ResourceLocation.parse("hollow_crown:valley/cache")));
      var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, player.position())
            .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
      int least = 99, most = 0;
      for (int i = 0; i < 5000; i++) {
         int n = (int) table.getRandomItems(params).stream().filter(item -> !item.isEmpty()).count();
         least = Math.min(least, n);
         most = Math.max(most, n);
      }
      log("valley/cache rolled 5000 times: %d to %d stacks", least, most);
      if (least == 0) {
         wrong("valley/cache can come up empty");
      }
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
      int out = c.size().reach + 7; // past the build: 24 at an edge camp, 30 at a foot camp, 27 in the valley
      int x = c.x() + f[0] * out, z = c.z() + f[1] * out;
      BlockPos start = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
      Zombie zombie = new Zombie(EntityType.ZOMBIE, level);
      zombie.moveTo(start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 0, 0);
      zombie.setOnGround(true);
      zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(64);
      BlockPos goal = new BlockPos(c.x() + f[0] * 3, c.y() + 1, c.z() + f[1] * 3);
      Path path = zombie.getNavigation().createPath(goal, 1);
      log("%s: on foot from %s to the waygate: %s", c.name(), start.toShortString(), path == null ? "no path" : (path.canReach() ? "reached" : "stops at " + path.getEndNode()) + " in " + path.getNodeCount() + " steps");
      if (path == null || !path.canReach()) {
         wrong("%s: a walker does not find the way in", c.name());
      }
      zombie.discard();
   }
}
