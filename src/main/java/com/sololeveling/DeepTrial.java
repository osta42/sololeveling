package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * The server's half of the descent's screenshot and fight run (client.DeepShots, runDeepClient): takes the hunter to a
 * boss floor, sets the boss to an attack for a picture, and fights a boss to its end with plain blows, writing down what
 * it did.
 */
public final class DeepTrial {
   private static final Logger LOG = LogUtils.getLogger();
   public static final String P = "[solo_leveling deep] ";
   private static final Map<String, Integer> SEEN = new HashMap<>();
   /** Creatures left for later because no blow counted, by how often; and the tick of the last blow that did. */
   private static final Map<Integer, Integer> LEFT = new HashMap<>();
   private static int struck;
   private static DeepBoss foe;
   /** The floor is held by many, one after the other, not by one boss. */
   private static boolean crowd;
   private static int hits, act, form, flags, ticks, taken;
   private static float health, heaviest;
   private static int floor;
   private static boolean listening;

   private DeepTrial() {
   }

   /** Off the floor they are on, some time before the next: two worlds in one tick leaves land half made. */
   public static void leave(ServerPlayer player) {
      if (Floors.floor(player) != 0) {
         Floors.eject(player, "hall");
      }
   }

   /** Straight from one floor to another, back and forth: the way land is wanted again while it is being put away. */
   public static void jump(ServerPlayer player, int floor) {
      leave(player);
      enter(player, floor);
   }

   /** Writes down land that never finished being made: the game cannot save and quit while there is any. */
   public static void stuck(net.minecraft.server.MinecraftServer server, String when) {
      try {
         for (ServerLevel level : server.getAllLevels()) {
            var field = net.minecraft.server.level.ChunkMap.class.getDeclaredField("updatingChunkMap");
            field.setAccessible(true);
            var pending = net.minecraft.server.level.ChunkMap.class.getDeclaredField("pendingUnloads");
            pending.setAccessible(true);
            int n = 0;
            StringBuilder some = new StringBuilder();
            for (Object map : new Object[] {field.get(level.getChunkSource().chunkMap), pending.get(level.getChunkSource().chunkMap)}) {
               for (var holder : ((it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap<net.minecraft.server.level.ChunkHolder>)map).values()) {
                  if (holder.getGenerationRefCount() != 0) {
                     if (n++ < 6) {
                        some.append(holder.getPos()).append(' ').append(holder.getPersistedStatus()).append(' ').append(holder.getTicketLevel()).append("; ");
                     }
                  }
               }
            }
            LOG.info(P + "{}: {} has {} chunks still being made {}", when, level.dimension().location(), n, some);
         }
      } catch (ReflectiveOperationException e) {
         LOG.error(P + "could not look", e);
      }
   }

   public static void enter(ServerPlayer player, int floor) {
      Sys.setLevel(player, 160);
      Floors.setCleared(player.getServer(), floor - 1);
      long from = System.nanoTime();
      boolean went = Floors.start(player, floor);
      LOG.info(P + "floor {}: entered {} in {} ms", floor, went, (System.nanoTime() - from) / 1000000);
   }

   public static DeepBoss boss(ServerPlayer player) {
      List<DeepBoss> all = player.serverLevel().getEntitiesOfClass(DeepBoss.class, player.getBoundingBox().inflate(400.0));
      return all.isEmpty() ? null : all.getFirst();
   }

   /** Where the camera stands: from the middle of the hall being fought in. */
   public static void look(ServerPlayer player, int hall, double x, double y, double z, float yaw, float pitch) {
      player.setGameMode(GameType.CREATIVE);
      player.getAbilities().flying = true;
      player.onUpdateAbilities();
      BlockPos m = Halls.middle(player.serverLevel(), hall);
      player.teleportTo(player.serverLevel(), m.getX() + 0.5 + x, m.getY() + y, m.getZ() + 0.5 + z, java.util.Set.of(), yaw, pitch);
   }

   /** Stands the boss somewhere, facing this way, and begins an attack. */
   public static void pose(ServerPlayer player, int hall, double x, double y, double z, float yaw, int form, int act) {
      DeepBoss boss = boss(player);
      if (boss == null) {
         LOG.error(P + "no boss");
         return;
      }
      BlockPos m = Halls.middle(player.serverLevel(), hall);
      if (boss.form() != form) {
         boss.form(form);
      }
      boss.moveTo(m.getX() + 0.5 + x, m.getY() + y, m.getZ() + 0.5 + z, yaw, 0.0F);
      boss.yBodyRot = yaw;
      boss.setYHeadRot(yaw);
      if (act >= 0) {
         boss.show(act);
      }
   }

   /** The risen patient nearly beaten, so that all three steps of his island's edge wear away one after the other. */
   public static void thin(ServerPlayer player) {
      if (boss(player) instanceof FirstPatient boss && boss.form() == FirstPatient.RISEN) {
         boss.setHealth(boss.getMaxHealth() * 0.02F);
      } else {
         LOG.error(P + "he has not risen");
      }
   }

   /** The test's flat world has a tower and no lift: here it has one. */
   public static void lift(ServerPlayer player) {
      Ride.lift = world -> true;
      leave(player);
   }

   /** The boss falls now. */
   public static void fell(ServerPlayer player) {
      DeepBoss boss = boss(player);
      if (boss == null) {
         LOG.error(P + "no boss");
         return;
      }
      boss.invulnerableTime = 0;
      boss.hurt(boss.damageSources().genericKill(), 1.0E9F);
      LOG.info(P + "felled: {}", !boss.isAlive());
   }

   /** One of a floor's own views ({@link FloorPlan#views}). */
   public static void view(ServerPlayer player, FloorPlan plan, FloorPlan.View view) {
      look(player, Halls.FLOORS + plan.floor, view.x(), view.y(), view.z(), view.yaw(), view.pitch());
      if (view.act() < 0) {
         return;
      }
      // a wall close in front: turn until nine blocks ahead are clear
      float yaw = view.yaw();
      net.minecraft.world.phys.Vec3 eye = player.getEyePosition();
      for (int turn : new int[] {0, 45, -45, 90, -90, 135, -135, 180}) {
         double way = Math.toRadians(view.yaw() + turn);
         if (player.serverLevel().clip(new net.minecraft.world.level.ClipContext(eye, eye.add(-Math.sin(way) * 9.0, 0, Math.cos(way) * 9.0),
            net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
            yaw = view.yaw() + turn;
            break;
         }
      }
      if (yaw != view.yaw()) {
         look(player, Halls.FLOORS + plan.floor, view.x(), view.y(), view.z(), yaw, view.pitch());
         LOG.info(P + "{} on floor {}: turned from a wall, {} to {}", view.name(), plan.floor, view.yaw(), yaw);
      }
      double a = Math.toRadians(yaw);
      for (net.minecraft.world.entity.Mob mob : Floors.mobs(player)) {
         // nobody else stands in the picture: the others wait behind the camera
         mob.setInvulnerable(true);
         mob.setNoAi(true); // or they walk back into it
         mob.moveTo(player.getX() + Math.sin(a) * 14.0, player.getY(), player.getZ() - Math.cos(a) * 14.0, yaw + 180.0F, 0.0F);
      }
      for (net.minecraft.world.entity.Mob mob : Floors.mobs(player)) {
         if (mob instanceof FloorMob one && one.getType().builtInRegistryHolder().key().location().getPath().endsWith("_" + view.creature().replaceFirst("^f\\d+_", ""))) {
            one.setNoAi(false);
            one.moveTo(player.getX() - Math.sin(a) * 6.0, player.getY(), player.getZ() + Math.cos(a) * 6.0, yaw + 180.0F, 0.0F);
            one.yBodyRot = yaw + 180.0F;
            one.setYHeadRot(yaw + 180.0F);
            one.show(view.act());
            return;
         }
      }
      LOG.error(P + "no {} on floor {}", view.creature(), plan.floor);
   }

   // ---------------------------------------------------------------- a whole fight

   /** The hunter of the trial cannot fall: their blows are written down instead. */
   private static void blow(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
      if (foe != null && event.getEntity() instanceof ServerPlayer player) {
         taken++;
         heaviest = Math.max(heaviest, event.getNewDamage());
         SEEN.merge("hit by " + foe.form() + ":" + foe.act() + " for " + Math.round(event.getNewDamage()), 1, Integer::sum);
         event.setNewDamage(Math.min(event.getNewDamage(), player.getHealth() * 0.5F));
      }
   }

   public static void fight(ServerPlayer player, int floor) {
      if (!listening) {
         listening = true;
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, DeepTrial::blow);
      }
      DeepTrial.floor = floor;
      heaviest = 0;
      enter(player, floor);
      player.setGameMode(GameType.SURVIVAL);
      crowd = FloorPlan.of(floor) != null;
      for (net.minecraft.world.entity.Mob mob : Floors.mobs(player)) {
         if (mob.isNoAi()) { // held still for the pictures
            mob.setNoAi(false);
            mob.setInvulnerable(false);
         }
      }
      foe = Floors.mobs(player).stream().filter(DeepBoss.class::isInstance).map(DeepBoss.class::cast).findFirst().orElse(null);
      SEEN.clear();
      LEFT.clear();
      struck = 0;
      ticks = hits = act = form = flags = taken = 0;
      health = foe == null ? 0 : foe.getHealth();
      LOG.info(P + "fight on floor {} against {} with {} health", floor, foe, health);
   }

   /** One tick of the fight. True when it is over. */
   public static boolean step(ServerPlayer player) {
      if (crowd && Floors.cleared(player) < floor && (foe == null || !foe.isAlive())) {
         // the next nearest; none for a moment while more are on their way
         DeepBoss next = Floors.mobs(player).stream().filter(m -> m instanceof DeepBoss && m.isAlive()).map(DeepBoss.class::cast)
            .min(java.util.Comparator.<DeepBoss>comparingInt(m -> LEFT.getOrDefault(m.getId(), 0)).thenComparingDouble(player::distanceToSqr)).orElse(null);
         if (next == null) {
            if (++ticks < 20 * 600) {
               return false;
            }
         } else {
            foe = next;
            health = foe.getHealth();
            struck = ticks;
            LOG.info(P + "t{} turns to {} with {} health, {} left", ticks, foe.getType().getDescriptionId(), health, Floors.mobs(player).size());
         }
      }
      if (foe == null || !crowd && foe.isRemoved() || ++ticks > 20 * (crowd ? 600 : 420) || crowd && Floors.cleared(player) >= floor) {
         LOG.info(P + "RESULT {} after {} ticks: {} blows struck, {} taken; seen {}; cleared {}", Floors.cleared(player) >= floor ? "WON" : "NOT WON",
            ticks, hits, taken + " (the heaviest " + heaviest + ")", new java.util.TreeMap<>(SEEN), Floors.cleared(player));
         foe = null;
         return true;
      }
      ServerLevel level = player.serverLevel();
      player.setHealth(player.getMaxHealth());
      player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 40, 0, false, false));
      if (foe.act() != act || foe.form() != form) {
         act = foe.act();
         form = foe.form();
         SEEN.merge(form + ":" + act, 1, Integer::sum);
         LOG.info(P + "t{} form {} act {} health {} at {} hunter {}", ticks, form, act, foe.getHealth(), foe.blockPosition(), player.blockPosition());
      }
      int now = 0;
      for (int i = 0; i < 9; i++) {
         now |= foe.flag(i) ? 1 << i : 0;
      }
      if (now != flags) {
         LOG.info(P + "t{} flags {} -> {}", ticks, Integer.toBinaryString(flags), Integer.toBinaryString(now));
         flags = now;
      }
      if (foe.getHealth() < health) {
         struck = ticks;
      } else if (crowd && ticks - struck > 160) {
         // no blow counts yet: some sleep until the others are down
         LOG.info(P + "t{} leaves {} for now, in act {}", ticks, foe.getType().getDescriptionId(), foe.act());
         LEFT.merge(foe.getId(), 1, Integer::sum);
         foe = null;
         return false;
      }
      if (foe.getHealth() > health + 0.5F) {
         LOG.info(P + "t{} healed {} -> {}", ticks, health, foe.getHealth());
      }
      health = foe.getHealth();
      if (ticks < 60 || ticks % 7 != 0 || foe.deathTime > 0) {
         return false;
      }
      HallProp tube = null;
      for (HallProp prop : level.getEntitiesOfClass(HallProp.class, foe.getBoundingBox().inflate(80.0))) {
         if (prop.isAttackable()) {
            tube = prop;
         }
      }
      if (tube != null && ticks % 21 == 0) {
         stand(player, new Vec3(tube.getX(), tube.getY(), tube.getZ() + 2.0), tube.position());
         tube.hurt(level.damageSources().playerAttack(player), 10.0F);
         return false;
      }
      boolean risen = foe.form() == FirstPatient.RISEN && foe instanceof FirstPatient;
      if (risen && foe.act() != FirstPatient.OPEN) {
         return false;
      }
      double a = ticks * 0.02, r = risen ? 5.5 : 3.4;
      stand(player, risen ? new Vec3(foe.getX() + Math.sin(a) * 2, foe.getY(), foe.getZ() + r) : new Vec3(foe.getX() + Math.sin(a) * r, foe.getY(), foe.getZ() + Math.cos(a) * r), foe.position());
      foe.invulnerableTime = 0;
      if (foe.hurt(level.damageSources().playerAttack(player), foe.getMaxHealth() * (crowd ? 0.08F : risen ? 0.006F : 0.012F))) {
         hits++;
      }
      return false;
   }

   private static void stand(ServerPlayer player, Vec3 at, Vec3 look) {
      float yaw = (float)Math.toDegrees(Math.atan2(look.z - at.z, look.x - at.x)) - 90.0F;
      player.teleportTo(player.serverLevel(), at.x, at.y + 0.1, at.z, yaw, -12.0F);
   }
}
