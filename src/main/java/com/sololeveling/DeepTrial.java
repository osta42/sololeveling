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
   private static DeepBoss foe;
   private static int hits, act, form, flags, ticks, taken;
   private static float health;

   private DeepTrial() {
   }

   public static void enter(ServerPlayer player, int floor) {
      if (Floors.floor(player) != 0) {
         Floors.eject(player, "hall");
      }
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

   // ---------------------------------------------------------------- a whole fight

   public static void fight(ServerPlayer player, int floor) {
      enter(player, floor);
      player.setGameMode(GameType.SURVIVAL);
      foe = boss(player);
      SEEN.clear();
      ticks = hits = act = form = flags = taken = 0;
      health = foe == null ? 0 : foe.getHealth();
      LOG.info(P + "fight on floor {} against {} with {} health", floor, foe, health);
   }

   /** One tick of the fight. True when it is over. */
   public static boolean step(ServerPlayer player) {
      if (foe == null || foe.isRemoved() || ++ticks > 20 * 240) {
         LOG.info(P + "RESULT {} after {} ticks: {} blows struck, {} taken; seen {}; cleared {}", foe != null && foe.isRemoved() && ticks <= 20 * 240 ? "WON" : "NOT FINISHED",
            ticks, hits, taken, new java.util.TreeMap<>(SEEN), Floors.cleared(player));
         foe = null;
         return true;
      }
      ServerLevel level = player.serverLevel();
      if (player.getHealth() < player.getMaxHealth()) {
         taken++;
      }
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
      if (foe.hurt(level.damageSources().playerAttack(player), foe.getMaxHealth() * (risen ? 0.02F : 0.012F))) {
         hits++;
      }
      return false;
   }

   private static void stand(ServerPlayer player, Vec3 at, Vec3 look) {
      float yaw = (float)Math.toDegrees(Math.atan2(look.z - at.z, look.x - at.x)) - 90.0F;
      player.teleportTo(player.serverLevel(), at.x, at.y + 0.1, at.z, yaw, -12.0F);
   }
}
