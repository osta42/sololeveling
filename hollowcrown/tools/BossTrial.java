package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Citadel's boss fights (all four Gate Wardens) and the lift, for real, in the whole pack: comes near, watches the
 * boss for some twelve seconds, leaves it alone wounded and comes back, kills it, opens its chest; then rides the lift,
 * opens the vault's chests and steps on the dais. Not part of the mod: hollowcrown/tools/boss-trial.sh copies it in,
 * runs it and takes it out again. The hunter is in survival and cannot be hurt; every blow is counted instead.
 */
@EventBusSubscriber(modid = HollowCrown.MODID, value = Dist.CLIENT)
public final class BossTrial {
   /** A fight to try: the spot, the route for the Gate Warden (or -1), how the boss is left alone (0 not, 1 close by, 2 far away), and whether an earlier chest stays. */
   private record Case(int spot, int route, int leave, boolean keepChest) {
   }

   /** A short run (the views file has "short" in its name): only a boss off its ground, and Peaceful. */
   private static final boolean SHORT = System.getProperty("hollowcrown.shots.views", "").contains("short"), DEEP = System.getProperty("hollowcrown.shots.views", "").contains("deep"), TIME = System.getProperty("hollowcrown.shots.views", "").contains("time"), LIFT = DEEP || System.getProperty("hollowcrown.shots.views", "").contains("lift");
   /** The bells of the fallen, the ending's flowers and the king's bell (docs/STORY.md). */
   private static final boolean RITE = System.getProperty("hollowcrown.shots.views", "").contains("rite");
   /** Only the causeway's guard, come upon from the west. */
   private static final boolean WEST = System.getProperty("hollowcrown.shots.views", "").contains("west");
   private static volatile int tolls;
   private static BlockPos bell;
   private static int slow;
   /** Timed fights: how hard a blow is. The damage limits are the pack's own (config/cataclysm-common.toml). */
   private static final boolean AGAIN = System.getProperty("hollowcrown.shots.views", "").contains("again"); // Ignis only
   private static final float[] SIZES = AGAIN ? new float[] {150, 60, 150, 400} : new float[] {20, 60, 150, 400};
   private static final java.util.Map<String, Float> HEALS = new java.util.TreeMap<>();
   private static final int EVERY = 13, LONGEST = 20 * 240;
   private static float lost, healed;
   private static int counted, far, lastLoss;
   private static final Case[] CASES = WEST ? new Case[] {new Case(0, 0, 0, false)} : AGAIN ? new Case[] {new Case(0, 2, 0, false), new Case(0, 2, 0, false), new Case(0, 2, 0, false)} : TIME ? new Case[] {new Case(0, 2, 0, false), new Case(0, 2, 0, false), new Case(0, 2, 0, false), new Case(0, 2, 0, false), new Case(5, -1, 0, false), new Case(5, -1, 0, false), new Case(5, -1, 0, false), new Case(5, -1, 0, false)} : LIFT || RITE ? new Case[0] : SHORT ? new Case[] {new Case(0, 2, 0, false), new Case(5, -1, 0, false)} : new Case[] {new Case(0, 0, 1, false), new Case(0, 1, 2, true), new Case(0, 2, 0, false), new Case(0, 3, 0, true),
         new Case(1, -1, 1, false), new Case(2, -1, 2, false), new Case(3, -1, 1, false), new Case(4, -1, 2, false), new Case(5, -1, 1, false)};
   private static int at = -1, step, t, wait, failures, hits, y;
   private static String name = "start";
   private static Entity boss;
   private static net.minecraft.world.entity.EntityType<?> kind; // what stood there first: a return by another road brings another warden
   private static Vec3 approach, bossFrom;
   private static double moved;
   private static BlockPos place;
   private static Object before; // the chest of the fight before
   private static float dealt, last;
   private static int blows;
   private static final Set<String> HITS = new java.util.TreeSet<>();
   // for the client thread
   private static volatile Vec3 look;
   private static volatile boolean crouch;
   private static volatile BlockPos click;
   private static volatile String screen = "";

   private static void log(String s, Object... a) {
      HollowCrown.LOG.info("[boss trial] " + name + ": " + String.format(s, a));
   }

   private static void check(boolean ok, String s, Object... a) {
      failures += ok ? 0 : 1;
      log((ok ? "ok   " : "FAIL ") + s, a);
   }

   private static void shoot(String what) {
      Minecraft mc = Minecraft.getInstance();
      String file = "boss-" + name + "-" + what + ".png";
      mc.execute(() -> Screenshot.grab(mc.gameDirectory, file, mc.getMainRenderTarget(), msg -> {
      }));
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void seen(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.screen != null) {
         screen = mc.screen.getClass().getSimpleName(); // the picture run closes it after this
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void client(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || at < 0) {
         return;
      }
      Vec3 to = look;
      if (to != null) {
         Vec3 d = to.subtract(mc.player.getEyePosition());
         mc.player.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
         mc.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
         mc.player.yRotO = mc.player.getYRot();
         mc.player.xRotO = mc.player.getXRot();
      }
      mc.options.keyShift.setDown(crouch);
      BlockPos chest = click;
      if (chest != null) {
         click = null;
         Direction side = Direction.getNearest(mc.player.getEyePosition().subtract(chest.getCenter()));
         mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(chest.getCenter().relative(side, 0.43), side, chest, false));
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void healed(net.neoforged.neoforge.event.entity.living.LivingHealEvent event) {
      if (at >= 0 && event.getEntity() == boss) {
         String by = StackWalker.getInstance().walk(s -> s.map(f -> f.getClassName().replaceAll(".*[.]", "") + "." + f.getMethodName()).filter(n -> !n.matches("(BossTrial|EventBus|EventHooks|CommonHooks|.*Listener|.*Handler|__).*")).limit(4).collect(java.util.stream.Collectors.joining(" < ")));
         HEALS.merge(by, event.getAmount(), Float::sum);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void hurt(LivingIncomingDamageEvent event) {
      if (at >= 0 && event.getEntity() instanceof ServerPlayer) {
         Entity by = event.getSource().getEntity() != null ? event.getSource().getEntity() : event.getSource().getDirectEntity();
         if (by != null) {
            hits++;
            HITS.add(by.getType().toShortString() + "/" + event.getSource().getMsgId());
         } else {
            HITS.add("nobody/" + event.getSource().getMsgId());
         }
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void tick(ServerTickEvent.Post event) {
      if (event.getServer().getPlayerList().getPlayers().isEmpty() || !Boolean.getBoolean("hollowcrown.shots")) {
         return;
      }
      ServerPlayer player = event.getServer().getPlayerList().getPlayers().getFirst();
      t++;
      try {
         if (at < 0) {
            if (t > 400) { // the picture run has made its world and put the hunter by the castle
               event.getServer().setDifficulty(Difficulty.NORMAL, true);
               name = "world";
               log("difficulty %s, %s", event.getServer().overworld().getDifficulty(), player.position());
               nextCase();
            }
         } else if (at < CASES.length) {
            fight(player, CASES[at]);
         } else if (RITE) {
            rite(player);
         } else if (TIME || WEST) {
            end();
         } else {
            if (SHORT) {
               peaceful(player);
            } else {
               if (DEEP) {
                  deep(player);
               } else {
                  lift(player);
               }
            }
         }
      } catch (Throwable e) {
         failures++;
         HollowCrown.LOG.error("[boss trial] " + name + ": FAIL at step " + step, e);
         if (at < CASES.length) {
            nextCase();
         } else {
            end();
         }
      }
   }

   private static void nextCase() {
      at++;
      step = 0;
      t = 0;
      wait = 0;
      boss = null;
      crouch = false;
      look = null;
      if (at < CASES.length) {
         Case c = CASES[at];
         name = c.route >= 0 ? "warden" + c.route : "spot" + c.spot;
      } else {
         name = "lift";
      }
   }

   private static void go(int to) {
      step = to;
      t = 0;
   }

   private static void put(ServerPlayer player, double x, double y, double z) {
      player.teleportTo(player.server.overworld(), x, y, z, Set.of(), player.getYRot(), player.getXRot());
      player.fallDistance = 0;
   }

   private static CompoundTag saved(Player player) {
      CompoundTag root = player.getPersistentData();
      if (!root.contains(Player.PERSISTED_NBT_TAG)) {
         root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
      }
      return root.getCompound(Player.PERSISTED_NBT_TAG);
   }

   private static List<Entity> bosses(ServerLevel level, int id) {
      List<Entity> all = new ArrayList<>();
      for (Entity e : level.getAllEntities()) {
         if (e.getTags().contains("hc_citadel_boss_" + id) && !e.isRemoved()) {
            all.add(e);
         }
      }
      return all;
   }

   private static boolean near(ServerLevel level, double x, double y, double z) {
      for (int dx = -16; dx <= 16; dx += 16) {
         for (int dz = -16; dz <= 16; dz += 16) {
            if (!level.isPositionEntityTicking(BlockPos.containing(x + dx, y, z + dz))) {
               return false;
            }
         }
      }
      return true;
   }

   private static void fight(ServerPlayer player, Case c) throws Exception {
      ServerLevel level = player.server.overworld();
      CitadelFights.Spot spot = CitadelFights.SPOTS[c.spot];
      if (boss != null) {
         look = boss.position().add(0, boss.getBbHeight() * 0.5, 0);
      }
      switch (step) {
         case 0 -> { // the way here: a warden goes by the route the hunter came
            if (t == 1) {
               CitadelFights.reset(level); // one warden down counts for all four, and for everyone
               hits = 0;
               HITS.clear();
               moved = 0;
               saved(player).putInt("hc_citadel_cleared", saved(player).getInt("hc_citadel_cleared") & ~(1 << c.spot));
               if (c.route >= 0) {
                  player.setGameMode(GameType.CREATIVE);
                  player.getAbilities().flying = true;
                  player.onUpdateAbilities();
                  int[][] from = {{-460, 0}, {0, -460}, {460, 0}, {0, 460}};
                  put(player, from[c.route][0] + 0.5, 420, from[c.route][1] + 0.5);
               }
            }
            if (c.route < 0 || t == 50) {
               if (c.route >= 0) {
                  check(saved(player).getInt("hc_citadel_route") == c.route, "route saved %d, came by %d", saved(player).getInt("hc_citadel_route"), c.route);
               }
               player.setGameMode(GameType.SPECTATOR); // a spectator wakes nothing
               put(player, spot.x(), spot.up() == CitadelFights.SURFACE ? 200 : Citadel.F + spot.up() + 4, spot.z());
               go(1);
            }
         }
         case 1 -> {
            if (t > 100 && near(level, spot.x(), 200, spot.z())) {
               var ground = CitadelFights.class.getDeclaredMethod("y", ServerLevel.class, CitadelFights.Spot.class);
               ground.setAccessible(true);
               y = (int) ground.invoke(null, level, spot);
               place = BlockPos.containing(spot.x(), y, spot.z());
               check(bosses(level, c.spot).isEmpty(), "nobody stands there for a spectator");
               if (!c.keepChest && level.getBlockState(place).getBlock() instanceof ChestBlock) {
                  level.removeBlock(place, false);
               }
               log("ground y %d, on %s, in %s", y, level.getBlockState(place.below()).getBlock().getName().getString(), level.getBlockState(place).getBlock().getName().getString());
               room(level, spot);
               before = c.keepChest ? level.getBlockEntity(place) : null;
               approach = approach(level, spot);
               put(player, approach.x, approach.y, approach.z);
               go(2);
            } else if (t > 2400) {
               throw new IllegalStateException("the land did not load");
            }
         }
         case 2 -> {
            if (t == 10) {
               player.setGameMode(GameType.SURVIVAL);
               player.getAbilities().flying = false;
               player.onUpdateAbilities();
            }
            List<Entity> all = bosses(level, c.spot);
            if (t > 10 && !all.isEmpty()) {
               boss = all.getFirst();
               bossFrom = boss.position();
               kind = boss.getType();
               HEALS.clear();
               AABB body = boss.getBoundingBox();
               check(true, "%s came %d ticks after the hunter, at %s, %.1f wide %.1f high, health %.0f", boss.getType().toShortString(), t - 10, at(boss.position()), body.getXsize(), body.getYsize(), ((LivingEntity) boss).getMaxHealth());
               check(level.noCollision(boss, body.deflate(0.05)) && !boss.isInWall(), "clear of walls (inWall %s)", boss.isInWall());
               check(!boss.isInWater() && !level.containsAnyLiquid(body), "dry");
               go(TIME ? 9 : 3);
            } else if (t > 200) {
               throw new IllegalStateException("no boss appeared; hunter at " + at(player.position()) + ", " + player.gameMode.getGameModeForPlayer());
            }
         }
         case 3 -> { // twelve seconds of it
            if (boss.isRemoved()) {
               throw new IllegalStateException("the boss went during the fight: " + boss.getRemovalReason());
            }
            moved = Math.max(moved, boss.position().distanceTo(bossFrom));
            if (t % 40 == 0) {
               Mob mob = (Mob) boss;
               log("t %d at %s, %.1f from the hunter, target %s, hits %d, inWall %s, wet %s, health %.0f", t, at(boss.position()), boss.distanceTo(player), mob.getTarget() == null ? "none" : mob.getTarget().getType().toShortString(), hits, boss.isInWall(), boss.isInWater(), mob.getHealth());
            }
            if (t == 20 || t == 120) {
               Mob mob = (Mob) boss;
               Path path = mob.getNavigation().createPath(player, 0);
               log("path to the hunter: %s", path == null ? "none" : (path.canReach() ? "reaches" : "stops at " + path.getEndNode().asBlockPos().toShortString()) + " in " + path.getNodeCount() + " steps");
            }
            if (t == 60) {
               shoot("a");
            }
            if (t > 240) { // real blows with a sword, from where a hunter stands
               if (t == 241) {
                  player.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD));
                  blows = 0;
                  dealt = 0;
               }
               if (t % 14 == 0 && boss.distanceTo(player) < boss.getBbWidth() / 2 + 4) {
                  last = ((LivingEntity) boss).getHealth();
                  player.attack(boss);
                  blows++;
                  dealt += last - ((LivingEntity) boss).getHealth();
               }
            }
            if (t == 140 && hits == 0) { // a slow or sleeping one: go up to it
               Vec3 to = boss.position().add(approach.subtract(boss.position()).multiply(1, 0, 1).normalize().scale(boss.getBbWidth() / 2 + 2.5));
               put(player, to.x, y + 0.2, to.z);
               log("the hunter steps up to it");
            }
            if (t == 200) {
               shoot("b");
            }
            if (t == (c.route >= 0 ? 600 : 440)) {
               log("%d blows with a netherite sword took %.1f of its %.0f health", blows, dealt, ((LivingEntity) boss).getMaxHealth());
               log("healed by: %s", HEALS);
               check(HEALS.keySet().stream().noneMatch(k -> k.contains("Affix")), "no affix of the System heals it");
               player.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
               check(moved > 1 || hits > 0, "moved %.1f blocks, %d hits on the hunter %s", moved, hits, HITS);
               go(c.route == 2 || c.spot == 5 ? 8 : c.leave == 0 ? 6 : 4);
            }
         }
         case 4 -> { // left alone, wounded
            if (t == 1) {
               ((LivingEntity) boss).setHealth(((LivingEntity) boss).getMaxHealth() * 0.4F);
               player.setGameMode(GameType.CREATIVE);
               player.getAbilities().flying = true;
               player.onUpdateAbilities();
               int[][] road = {{-1800, 0}, {0, -1800}, {1800, 0}, {0, 1800}}; // out by the road the hunter came, or another warden answers
               put(player, c.leave == 1 ? -105 : c.route < 0 ? -1800 : road[c.route][0], 330, c.leave == 1 || c.route < 0 ? spot.z() : road[c.route][1]);
            }
            if (t == 240) {
               log("left %s: removed %s (%s), %d standing", c.leave == 1 ? "for 110 blocks away" : "for 1800 blocks away", boss.isRemoved(), boss.getRemovalReason(), bosses(level, c.spot).size());
               check(boss.isRemoved() && bosses(level, c.spot).isEmpty(), "the boss left alone is gone after 12 seconds");
               boss = null;
               player.setGameMode(GameType.SPECTATOR);
               put(player, spot.x(), y + 3, spot.z());
               go(5);
            }
         }
         case 5 -> {
            if (t > 100 && near(level, spot.x(), 200, spot.z()) && player.isSpectator()) {
               put(player, approach.x, approach.y, approach.z);
               player.setGameMode(GameType.SURVIVAL);
               wait = t;
            }
            if (wait > 0 && t > wait + 60) {
               wait = 0;
               List<Entity> all = bosses(level, c.spot);
               check(all.size() == 1, "%d came back", all.size());
               boss = all.getFirst();
               check(boss.getType() == kind, "the same one came back: %s", boss.getType().toShortString());
               LivingEntity l = (LivingEntity) boss;
               check(l.getHealth() >= l.getMaxHealth() * 0.99F, "it is whole: %.0f of %.0f", l.getHealth(), l.getMaxHealth());
               go(6);
            } else if (t > 2400) {
               throw new IllegalStateException("the land did not load again");
            }
         }
         case 6 -> { // its death
            boolean cleared = CitadelFights.cleared(player, c.spot);
            LivingEntity l = (LivingEntity) boss;
            if (!cleared && t % 4 == 0) {
               l.invulnerableTime = 0;
               if (t == 4) {
                  l.setHealth(l.getMaxHealth() * 0.02F); // the end of a long fight
               }
               if (t < 300) {
                  l.hurt(level.damageSources().playerAttack(player), 60);
               } else {
                  if (t == 300) {
                     log("blows of 60 do not end it (health %.0f): the game's own kill", l.getHealth());
                  }
                  l.hurt(level.damageSources().genericKill(), l.getHealth() * 4 + 10);
               }
            }
            if (cleared && wait == 0) {
               wait = t;
               check(true, "dead after %d ticks, the hunter has cleared it", t);
            }
            if (wait > 0 && boss.isRemoved() && bossFrom != null) {
               log("its body went %d ticks after its death", t - wait);
               bossFrom = null;
            }
            if (wait > 0 && t == wait + 20) {
               shoot("dead");
            }
            if (wait > 0 && t >= wait + 200 && (boss.isRemoved() || t > wait + 700)) {
               check(boss.isRemoved(), "its body is gone");
               wait = 0;
               go(7);
            } else if (wait == 0 && t > 900) {
               throw new IllegalStateException("it does not die: health " + l.getHealth() + ", removed " + l.isRemoved());
            }
         }
         case 7 -> { // its chest, and nobody comes back
            if (t == 25) {
               boss = null;
               int chests = 0;
               for (int dy = -1; dy <= 3; dy++) {
                  chests += level.getBlockState(place.above(dy)).getBlock() instanceof ChestBlock ? 1 : 0;
               }
               check(level.getBlockState(place).getBlock() instanceof ChestBlock && chests == 1, "%d chest where it stood: %s", chests, level.getBlockState(place).getBlock());
               if (before != null && c.leave != 2) { // a chunk let go of makes it anew
                  check(level.getBlockEntity(place) == before, "the chest of the fight before is still the same one");
               }
               Vec3 d = approach.subtract(place.getBottomCenter()).multiply(1, 0, 1).normalize().scale(2);
               put(player, place.getX() + 0.5 + d.x, y + 0.1, place.getZ() + 0.5 + d.z);
               look = place.getCenter();
            }
            if ((t == 55 || t == 85 || t == 115) && player.containerMenu == player.inventoryMenu) {
               click = place;
               log("click %d from %s", (t - 25) / 30, at(player.position()));
            }
            if (t == 140) {
               shoot("chest");
               opened(player, 1);
            }
            if (t == 180) {
               check(bosses(level, c.spot).isEmpty(), "it does not return to a hunter who has cleared it");
               log("damage tried on the hunter: %s", HITS);
               nextCase();
            }
         }
         case 8 -> { // off its ground: once down, once away
            if (t == 1) {
               boss.teleportTo(spot.x() + 12, y - 11, spot.z());
               log("put down at %s", at(boss.position()));
            }
            if (t == 30 || t == 75) {
               double off = Math.hypot(boss.getX() - spot.x(), boss.getZ() - spot.z());
               check(!boss.isRemoved() && off < 25 && boss.getY() > y - 7, "back on its ground, at %s", at(boss.position()));
            }
            if (t == 45) {
               boss.teleportTo(spot.x(), y + 1, spot.z() - 47);
               log("put away at %s", at(boss.position()));
            }
            if (t == 80) {
               go(c.leave == 0 ? 6 : 4);
            }
         }
         case 9 -> timed(player, c);
         default -> {
         }
      }
   }

   /** A steady hunter: a blow every 13 ticks, always within reach, from full health to the end. */
   private static void timed(ServerPlayer player, Case c) throws Exception {
      LivingEntity l = (LivingEntity) boss;
      float size = SIZES[at % 4];
      if (t == 1) {
         Class<?> limits = Class.forName("com.github.L_Ender.cataclysm.config.CMCommonConfig$" + (c.spot == 5 ? "Maledictus" : "Ignis"));
         log("limits as the pack's settings give them: %s a blow, %s a second", limits.getField("damageCap").get(null), limits.getField("dpsCap").get(null));
         lost = healed = 0;
         HEALS.clear();
         blows = counted = far = lastLoss = 0;
         last = l.getHealth();
         player.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD));
         log("timed: blows of %.0f every %d ticks, health %.0f, armour %d", size, EVERY, last, l.getArmorValue());
      }
      float now = l.isRemoved() ? 0 : l.getHealth();
      if (now < last) {
         lost += last - now;
         counted++;
         lastLoss = t;
      } else {
         healed += now - last;
      }
      last = now;
      boolean dead = l.isDeadOrDying() || l.isRemoved() || CitadelFights.cleared(player, c.spot);
      if (dead || t > LONGEST) {
         log("TIMED %s, blows of %.0f: %s after %.0f s; %d blows struck, health went down %d times, lost %.0f, healed %.0f, %.0f left", l.getType().toShortString(), size, dead ? "dead" : "NOT dead", t / 20.0, blows, counted, lost, healed, now);
         log("healed by: %s", HEALS);
         if (!l.isRemoved()) {
            l.discard();
         }
         go(10);
         nextCase();
         return;
      }
      if (t % 200 == 0) {
         log("t %d health %.0f, %d struck, %d counted, last loss at %d, healed %.0f, target %s, %.1f from the hunter", t, now, blows, counted, lastLoss, healed, ((net.minecraft.world.entity.Mob) l).getTarget() == null ? "none" : "the hunter", l.distanceTo(player));
      }
      if (t > 40 && t % EVERY == 0) {
         Vec3 to = player.position().subtract(l.position()).multiply(1, 0, 1);
         to = (to.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : to.normalize()).scale(l.getBbWidth() / 2 + 1.8);
         if (l.distanceTo(player) > l.getBbWidth() / 2 + 3.5 || Math.abs(l.getY() - player.getY()) > 2) {
            put(player, l.getX() + to.x, l.getY() + 0.1, l.getZ() + to.z);
            far++;
         }
         l.hurt(player.serverLevel().damageSources().playerAttack(player), size);
         blows++;
      }
   }

   @SubscribeEvent
   public static void sound(net.neoforged.neoforge.client.event.sound.PlaySoundEvent event) {
      if (event.getOriginalSound() != null && event.getOriginalSound().getLocation().getPath().equals("kings_bell")) {
         tolls++;
         HollowCrown.LOG.info("[boss trial] the king's bell, volume {}", event.getOriginalSound().getLocation());
      }
   }

   private static int white(ServerLevel level, int x0, int z0, int reach) {
      int count = 0;
      for (int x = x0 - reach; x <= x0 + reach; x++) {
         for (int z = z0 - reach; z <= z0 + reach; z++) {
            var state = level.getBlockState(new BlockPos(x, Terrain.height(x, z) + 1, z));
            if (state.is(net.minecraft.world.level.block.Blocks.WHITE_TULIP) || state.is(net.minecraft.world.level.block.Blocks.LILY_OF_THE_VALLEY)
                  || state.is(net.minecraft.world.level.block.Blocks.OXEYE_DAISY) || state.is(net.minecraft.world.level.block.Blocks.AZURE_BLUET)) {
               count++;
            }
         }
      }
      return count;
   }

   private static void rite(ServerPlayer player) throws Exception {
      ServerLevel level = player.server.overworld();
      CitadelFights.Spot spot = CitadelFights.SPOTS[1];
      int y = Citadel.F + 1, vx = -300, vz = 330, vy = Terrain.height(vx, vz) + 1;
      name = "rite";
      if (boss != null) {
         look = boss.position().add(0, boss.getBbHeight() * 0.5, 0);
      }
      switch (step) {
         case 0 -> {
            if (t == 1) {
               CitadelFights.clear(level, Clears.ALL);
               player.setGameMode(GameType.SPECTATOR);
               put(player, spot.x(), y + 3, spot.z() + 6);
            }
            if (t > 200 && near(level, spot.x(), 200, spot.z())) {
               player.setGameMode(GameType.SURVIVAL);
               put(player, spot.x(), y, spot.z() + 6);
               go(1);
            }
         }
         case 1 -> {
            if (t == 100) {
               for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(spot.x() - 5, y - 2, spot.z() - 5), BlockPos.containing(spot.x() + 5, y + 2, spot.z() + 5))) {
                  if (level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.BELL)) {
                     bell = pos.immutable();
                  }
               }
               check(bell != null, "a bell stands by the Paladin's place: %s", bell);
               check(bosses(level, 1).isEmpty(), "nobody comes unasked");
               look = bell.getCenter();
               put(player, bell.getX() + 0.5, bell.getY(), bell.getZ() + 2.5);
            }
            if (t == 130) {
               shoot("bell");
               click = bell;
            }
            if (t > 130 && !bosses(level, 1).isEmpty()) {
               boss = bosses(level, 1).getFirst();
               check(boss.getTags().contains(CitadelFights.AGAIN), "it answered after %d ticks", t - 130);
               check(((LivingEntity) boss).getMaxHealth() > 15000 || net.neoforged.fml.ModList.get().getModContainerById("solo_leveling").isEmpty(), "health %.0f", ((LivingEntity) boss).getMaxHealth());
               go(2);
            } else if (t > 400) {
               throw new IllegalStateException("nobody answered the bell");
            }
         }
         case 2 -> {
            if (t == 60) {
               shoot("again");
            }
            if (t > 80 && t % 10 == 0 && boss.isAlive()) {
               boss.kill();
            }
            if (!boss.isAlive() && boss.isRemoved()) {
               check(Clears.of(level).bits == Clears.ALL, "the Citadel is still cleared");
               check(Clears.of(level).again[1] > level.getGameTime() + 23000, "it rests for a day");
               boss = null;
               look = bell.getCenter();
               put(player, bell.getX() + 0.5, bell.getY(), bell.getZ() + 2.5);
               go(3);
            } else if (t > 1200) {
               throw new IllegalStateException("it did not die");
            }
         }
         case 3 -> {
            if (t == 40) {
               click = bell;
            }
            if (t == 240) {
               check(bosses(level, 1).isEmpty(), "beaten again it does not answer");
               player.setGameMode(GameType.CREATIVE);
               player.getAbilities().flying = true;
               player.onUpdateAbilities();
               put(player, vx + 0.5, vy + 14, vz + 0.5);
               look = new Vec3(vx * 0.7, vy, vz * 0.7);
               go(4);
            }
         }
         case 4 -> {
            if (t > 400 && near(level, vx, 200, vz)) {
               wait = white(level, vx, vz, 32);
               shoot("valley-before");
               go(5);
            } else if (t > 2400) {
               throw new IllegalStateException("the valley did not load");
            }
         }
         case 5 -> {
            if (t == 20) {
               CitadelState.rest(level);
            }
            if (t == 700) {
               int now = white(level, vx, vz, 32);
               check(now > wait + 500, "white flowers on 65 by 65 blocks: %d before, %d after; %d chunks have bloomed", wait, now, Clears.of(level).bloomed.size());
               shoot("valley-after");
               player.server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4), "system bell 60");
            }
            if (t == 760) {
               check(tolls > 0, "the king's bell was heard %d times", tolls);
               put(player, vx + 0.5, vy + 1.2, vz + 0.5);
            }
            if (t == 800) {
               shoot("valley-near");
            }
            if (t == 840) {
               end();
            }
         }
         default -> {
         }
      }
   }

   private static void peaceful(ServerPlayer player) {
      ServerLevel level = player.server.overworld();
      name = "peaceful";
      if (t == 1) {
         player.server.setDifficulty(Difficulty.PEACEFUL, true);
         saved(player).putInt("hc_citadel_cleared", 0);
         put(player, 0.5, Citadel.F + 1, 4.5); // by the Aptrgangr's place
      }
      if (t > 1 && t <= 200 && !bosses(level, 2).isEmpty()) {
         throw new IllegalStateException("a boss on Peaceful");
      }
      if (t == 200) {
         check(true, "nobody appears");
         player.server.setDifficulty(Difficulty.NORMAL, true);
      }
      if (t == 260) {
         check(bosses(level, 2).size() == 1, "back on Normal %d appears", bosses(level, 2).size());
         end();
      }
   }

   private static String at(Vec3 p) {
      return String.format("%.1f %.1f %.1f", p.x, p.y, p.z);
   }

   private static void opened(ServerPlayer player, int least) {
      int items = 0;
      StringBuilder what = new StringBuilder();
      if (player.containerMenu != player.inventoryMenu) {
         for (Slot s : player.containerMenu.slots) {
            if (s.container != player.getInventory() && s.hasItem()) {
               items++;
               what.append(s.getItem().getCount()).append(' ').append(s.getItem().getItem()).append(", ");
            }
         }
      }
      check(items >= least, "opened (%s), %d stacks: %s", player.containerMenu == player.inventoryMenu ? "no menu" : player.containerMenu.getClass().getSimpleName(), items, what);
      player.closeContainer();
   }

   /** How much room there is: free height over the place, and how much of the floor round it a body three high can stand on. */
   private static void room(ServerLevel level, CitadelFights.Spot spot) {
      int high = 0;
      while (high < 60 && level.getBlockState(place.above(high)).getCollisionShape(level, place.above(high)).isEmpty()) {
         high++;
      }
      int free = 0, all = 0, wet = 0;
      for (int dx = -8; dx <= 8; dx++) {
         for (int dz = -8; dz <= 8; dz++) {
            if (dx * dx + dz * dz > 64) {
               continue;
            }
            all++;
            boolean ok = !level.getBlockState(place.offset(dx, -1, dz)).getCollisionShape(level, place.offset(dx, -1, dz)).isEmpty();
            for (int h = 0; h < 3 && ok; h++) {
               var shape = level.getBlockState(place.offset(dx, h, dz)).getCollisionShape(level, place.offset(dx, h, dz));
               ok = shape.isEmpty() || h == 0 && shape.max(Direction.Axis.Y) < 0.2;
               wet += level.getFluidState(place.offset(dx, h, dz)).isEmpty() ? 0 : 1;
            }
            free += ok ? 1 : 0;
         }
      }
      log("room: %d blocks high over it, %d of %d places within 8 blocks free, %d wet", high, free, all, wet);
   }

   /** Where a hunter comes from: level ground some way off, in sight of the boss, the farthest that still wakes it. */
   private static Vec3 approach(ServerLevel level, CitadelFights.Spot spot) {
      Vec3 best = null;
      double far = 0;
      int r = (int) spot.near() - 1;
      boolean deck = spot.up() == CitadelFights.SURFACE; // up the causeway, on its paving
      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            double d = Math.hypot(dx, dz);
            for (int dy = deck ? -5 : -1; dy <= 1 && d >= 5 && d <= (deck ? 13 : r); dy++) {
               BlockPos p = place.offset(dx, dy, dz);
               if (d <= far || deck && (Math.abs(dx) > 2 || dz < 0) || !level.getBlockState(p.below()).isCollisionShapeFullBlock(level, p.below()) || !level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir()) {
                  continue;
               }
               Vec3 eye = p.getBottomCenter().add(0, 1.6, 0);
               if (level.clip(new ClipContext(eye, place.getCenter().add(0, 1, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                  best = p.getBottomCenter();
                  far = d;
               }
            }
         }
      }
      if (best == null) {
         throw new IllegalStateException("no clear ground in sight of the place");
      }
      log("the hunter stands at %s, %.1f away", at(best), far);
      return best;
   }

   private static void lift(ServerPlayer player) throws Exception {
      ServerLevel level = player.server.overworld();
      int hall = Citadel.F + 1, vault = Lift.VAULT_FLOOR + 1;
      switch (step) {
         case 0 -> {
            if (t == 1) {
               player.setGameMode(GameType.SURVIVAL);
               put(player, 0.5, hall, Lift.HALL_Z + 0.5);
               look = new Vec3(0.5, hall + 1.6, 0);
            }
            if (t == 60) {
               log("standing on %s at %s", level.getBlockState(player.blockPosition().below()).getBlock(), at(player.position()));
               check(Math.abs(player.getY() - hall) < 0.6 && player.onGround(), "standing on the hall's stone, not crouching: stays");
               shoot("hall");
               crouch = true;
            }
            if (t == 75) {
               crouch = false;
            }
            if (t == 130) {
               landed(level, player, vault, Lift.VAULT_Z, "down to the vault");
               shoot("vault");
               crouch = true;
            }
            if (t == 145) {
               crouch = false;
            }
            if (t == 200) {
               landed(level, player, hall, Lift.HALL_Z, "back up to the hall");
               crouch = true;
            }
            if (t == 215) {
               crouch = false;
            }
            if (t == 270) {
               landed(level, player, vault, Lift.VAULT_Z, "down again");
               for (int[] to : new int[][] {{7, 0}, {-7, 0}, {0, 0}}) {
                  Zombie z = new Zombie(EntityType.ZOMBIE, level);
                  z.moveTo(0.5, vault, Lift.VAULT_Z + 0.5, 0, 0);
                  z.setOnGround(true);
                  Path path = z.getNavigation().createPath(new BlockPos(to[0], vault, to[1]), 0);
                  check(path != null && path.canReach(), "on foot from the lift to %d, %d", to[0], to[1]);
                  z.discard();
               }
               go(1);
            }
         }
         case 1 -> { // both chests, from the floor (Maledictus is beaten by now)
            if (LIFT && t == 1) {
               CitadelFights.clear(level, Clears.ALL); // Maledictus holds the second chest shut
            }
            int side = t < 100 ? -1 : 1, s = t % 100;
            if (s == 1) {
               put(player, side * 5.5 + 0.5, vault, 0.5);
               look = new BlockPos(side * 8, vault, 0).getCenter();
            }
            if (s == 40) {
               log("chest at %d: %s", side * 8, level.getBlockState(new BlockPos(side * 8, vault, 0)).getBlock());
               shoot("chest" + side);
               click = new BlockPos(side * 8, vault, 0);
            }
            if (s == 70) {
               log("maledictus cleared %s", CitadelFights.cleared(player, 5));
               opened(player, 1);
            }
            if (t == 199) {
               go(2);
            }
         }
         case 2 -> { // the middle of the vault: shut while a boss stands, then down to the basement and into the car
            if (t == 1) {
               CitadelFights.reset(level);
               CitadelFights.clear(level, Clears.ALL - 1);
               put(player, 0.5, vault, 0.5);
               crouch = true;
            }
            if (t == 15) {
               crouch = false;
            }
            if (t == 40) {
               check(Math.abs(player.getY() - vault) < 0.6, "one boss still stands: the way down stays shut (at %s)", at(player.position()));
               CitadelFights.clear(level, 1);
            }
            if (t == 60) {
               shoot("vault-awake");
               crouch = true;
            }
            if (t == 75) {
               crouch = false;
            }
            if (t == 130) {
               landed(level, player, Basement.B + 1, Basement.STONE_Z, "down to the basement");
               Class<?> spire = Class.forName("com.sololeveling.Spire");
               Object state = spire.getMethod("state", ServerLevel.class).invoke(null, level);
               var base = state.getClass().getDeclaredField("base");
               base.setAccessible(true);
               check(base.getInt(state) == Basement.B, "Solo Leveling takes the car for its hall: y %d, the basement's floor is %d", base.getInt(state), Basement.B);
               look = new Vec3(0.5, Basement.B + 4, 0.5);
            }
            if (t == 150) {
               shoot("basement");
               Zombie z = new Zombie(EntityType.ZOMBIE, level);
               z.moveTo(player.getX(), player.getY(), player.getZ(), 0, 0);
               z.setOnGround(true);
               Path path = z.getNavigation().createPath(new BlockPos(0, Basement.B + 1, 0), 0);
               check(path != null && path.canReach(), "on foot over the bridge into the car");
               z.discard();
            }
            if (t == 180) {
               put(player, 0.5, Basement.B + 1, 0.5);
               look = new Vec3(0.5, Basement.B + 1.8, -2.5);
               screen = "";
            }
            if (t == 240) {
               check(screen.isEmpty(), "standing in the car opens nothing (screen: %s)", screen);
               shoot("car");
               click = new BlockPos(0, Basement.B + 1, -3);
            }
            if (t == 280) {
               check(screen.contains("Spire"), "the dial opens the floor menu (screen: %s)", screen);
               Class.forName("com.sololeveling.Floors").getMethod("enter", ServerPlayer.class, int.class).invoke(null, player, 1);
            }
            if (t == 325) {
               look = new Vec3(0.5, Basement.B + 2.4, 6); // the gate, from inside
            }
            if (t == 334 || t == 340) {
               shoot("gate-" + t);
            }
            if (t == 360) {
               check(!level.getBlockState(new BlockPos(0, Basement.B + 1, 4)).isAir(), "the gate has shut");
               look = new Vec3(8, Basement.B + 2, 5);
            }
            if (t == 400 || t == 460 || t == 540) {
               shoot("ride-" + t);
            }
            if (t == 480) {
               look = new Vec3(0.5, Basement.B + 12, -1.5); // the wheels and chains overhead
            }
            if (t == 500) {
               shoot("ride-up");
               look = new Vec3(8, Basement.B + 2, 5);
            }
            if (t == 700) {
               check(player.level().dimension() != net.minecraft.world.level.Level.OVERWORLD, "the car arrives on the floor (in %s)", player.level().dimension().location());
               check(level.getBlockState(new BlockPos(0, Basement.B + 1, 4)).isAir(), "the gate stands open again");
               check(car(player) != null, "the hunter stands in the floor's car");
               shoot("floor");
               go(3);
            }
         }
         case 3 -> { // the floor is won, the car goes on to floor 11, and from there back up
            if (t == 1) {
               player.setGameMode(GameType.CREATIVE);
            }
            if (t == 5 || t == 505) {
               Entity c = car(player);
               look = new Vec3(c.getX(), c.getY() + 2, c.getZ() - 12);
            }
            if (t == 40) {
               shoot("floor-out");
            }
            // the floor's creatures are any of a family: some shrug off a blow, rise again or take long to die
            if (t >= 40 && t < 100 && slow < 900 && floors("cleared", player) < 1) {
               if (t % 20 == 0) {
                  for (Mob mob : player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(200))) {
                     if (slow > 0) {
                        HollowCrown.LOG.info("[boss trial] lift: after {} ticks still there: {} health {} of {}, alive {}, invulnerable {}, at {}", slow, mob.getType(), mob.getHealth(),
                           mob.getMaxHealth(), mob.isAlive(), mob.isInvulnerable(), mob.blockPosition());
                     }
                     if (slow > 100) {
                        mob.setHealth(1); // some creatures of the pack let no blow count for more than a little
                     }
                     mob.hurt(player.damageSources().genericKill(), 1.0E9F);
                  }
               }
               slow++;
               if (t == 99) {
                  t = 79;
               }
            }
            if (t == 100) {
               check(floors("cleared", player) >= 1, "floor 1 is won (%d)", floors("cleared", player));
               shoot("floor-won");
               // the car only goes to a floor that is open: floor 11 is once the first ten are won
               Class.forName("com.sololeveling.Floors").getMethod("setCleared", net.minecraft.server.MinecraftServer.class, int.class).invoke(null, player.getServer(), 10);
               var ride = Class.forName("com.sololeveling.Ride").getDeclaredMethod("deeper", List.class, int.class, BlockPos.class);
               ride.setAccessible(true);
               check((boolean) ride.invoke(null, List.of(player), 11, null), "the car takes them on, to floor 11");
            }
            if (t == 160) {
               shoot("deeper");
            }
            if (t == 480) {
               check(floors("floor", player) == 11 && car(player) != null, "on floor 11 (%d), in its car", floors("floor", player));
               shoot("floor11");
            }
            if (t == 510) {
               Entity c = car(player);
               var up = Class.forName("com.sololeveling.Ride").getDeclaredMethod("up", ServerPlayer.class, c.getClass());
               up.setAccessible(true);
               up.invoke(null, player, c);
            }
            if (t == 550 || t == 590) {
               shoot("up-" + t);
            }
            if (t == 680) {
               check(player.level().dimension() == net.minecraft.world.level.Level.OVERWORLD && Math.abs(player.getY() - Basement.B - 1) < 0.6 && Math.hypot(player.getX() - 0.5, player.getZ() - 0.5) < 4.5,
                     "back in the basement's car (%s)", at(player.position()));
               check(level.getBlockState(new BlockPos(0, Basement.B + 1, 4)).isAir(), "its gate is open");
               shoot("home");
            }
            if (t == 690) {
               put(player, 0.5, Basement.B + 1, 12.5);
               look = new Vec3(0.5, Basement.B + 8, -22);
            }
            if (t == 730) {
               shoot("dial");
            }
            if (t == 740) {
               player.getAbilities().flying = true;
               player.onUpdateAbilities();
               put(player, 0.5, Basement.B + 8, -13);
            }
            if (t == 780) {
               shoot("dial-near");
               end();
            }
         }
         default -> {
         }
      }
   }

   private static final Object[][] VIEWS = {{10, 1, 0.0, 3.0, 19.0, 180F, -14F, "theatre"}, {10, 1, 5.0, 2.0, 9.0, 151F, -8F, "surgeon"}, {10, 1, 26.0, 26.0, 26.0, 135F, 24F, "theatre-high"},
         {20, 2, 0.0, 3.0, 36.0, 180F, -10F, "nave"}, {20, 2, 0.0, 16.0, -38.0, 180F, -2F, "bed"}, {20, 2, 6.0, 3.0, 0.0, 149F, -2F, "statues"}, {20, 3, 0.0, 3.0, 24.0, 180F, -14F, "void"}, {20, 3, 24.0, 14.0, 30.0, 141F, 10F, "void-high"}};

   /** The two boss floors in the whole pack, shaders and all: pictures of the halls, then both fights to their end. */
   private static void deep(ServerPlayer player) throws Exception {
      name = "deep";
      Class<?> trial = Class.forName("com.sololeveling.DeepTrial");
      if (step < VIEWS.length) {
         Object[] v = VIEWS[step];
         if (t == 1 && (step == 0 || !VIEWS[step - 1][0].equals(v[0]))) {
            trial.getMethod("leave", ServerPlayer.class).invoke(null, player);
            trial.getMethod("enter", ServerPlayer.class, int.class).invoke(null, player, v[0]);
         }
         int late = v[7].equals("void") ? 200 : 0; // the cathedral has to come apart first
         if (t == 1 && late > 0) {
            trial.getMethod("pose", ServerPlayer.class, int.class, double.class, double.class, double.class, float.class, int.class, int.class).invoke(null, player, 2, 0.0, 0.0, -10.0, 0F, 2, 25);
         }
         if (t == 100 + late) {
            trial.getMethod("look", ServerPlayer.class, int.class, double.class, double.class, double.class, float.class, float.class).invoke(null, player, v[1], v[2], v[3], v[4], v[5], v[6]);
         }
         if (t == 160 + late) {
            trial.getMethod("look", ServerPlayer.class, int.class, double.class, double.class, double.class, float.class, float.class).invoke(null, player, v[1], v[2], v[3], v[4], v[5], v[6]);
         }
         if (t == 260 + late) {
            shoot((String) v[7]);
            go(step + 1);
         }
         return;
      }
      int floor = step == VIEWS.length ? 10 : 20;
      if (step > VIEWS.length + 1) {
         end();
         return;
      }
      if (t == 1) {
         trial.getMethod("leave", ServerPlayer.class).invoke(null, player);
      }
      if (t == 60) {
         player.getAbilities().flying = false;
         player.onUpdateAbilities();
         trial.getMethod("fight", ServerPlayer.class, int.class).invoke(null, player, floor);
      }
      if (t > 60) {
         if (t % 150 == 0) {
            shoot("fight" + floor + "-" + t / 150);
         }
         if ((boolean) trial.getMethod("step", ServerPlayer.class).invoke(null, player)) {
            check(floors("cleared", player) >= floor, "floor %d is won (%d)", floor, floors("cleared", player));
            go(step + 1);
         }
      }
   }

   /** The car round the hunter on a floor, or null. */
   private static Entity car(ServerPlayer player) {
      for (Entity e : player.serverLevel().getEntities(player, player.getBoundingBox().inflate(6))) {
         if (e.getClass().getSimpleName().equals("HallProp")) {
            return e;
         }
      }
      return null;
   }

   private static int floors(String what, ServerPlayer player) throws ReflectiveOperationException {
      return (int) Class.forName("com.sololeveling.Floors").getMethod(what, ServerPlayer.class).invoke(null, player);
   }

   private static void landed(ServerLevel level, ServerPlayer player, int y, int z, String what) {
      check(player.getBlockX() == 0 && player.getBlockZ() == z && Math.abs(player.getY() - y) < 0.6 && player.onGround() && !player.isInWall()
            && level.noCollision(player), "%s: at %s, on the ground %s, in a wall %s", what, at(player.position()), player.onGround(), player.isInWall());
   }

   private static void end() {
      at = CASES.length;
      step = 99;
      name = "end";
      log("%s, %d failures", failures == 0 ? "PASSED" : "FAILED", failures);
      Minecraft mc = Minecraft.getInstance();
      mc.execute(mc::stop);
   }
}
