package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/** What every creature's blows share (docs/MOB-OVERHAUL.md, section 3): being thrown back, areas with a splash, hits that count, thrown things. */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class Fight {
   /** The level creatures of other mods begin to fight harder at. */
   public static final int FROM = 25;
   /** The splash round an area: this much wider, for this share of the blow. */
   public static final double SPLASH = 1.5;
   public static final float SPLASH_SHARE = 0.25F, EDGE_SHARE = 0.6F;
   private static final ResourceLocation COMPANY = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "company");
   /** While set, a hit pushes nobody by itself: what struck does that. */
   private static boolean still;

   private static final class Taken {
      long at;
      int count;
      int by;
      long byAt;
      float amount;
      long pushed;
      int pusher;
   }

   private static final Map<UUID, Taken> TAKEN = new HashMap<>();

   private Fight() {
   }

   private static Taken taken(ServerPlayer player) {
      return TAKEN.computeIfAbsent(player.getUUID(), id -> new Taken());
   }

   /** One of the Citadel's or the descent's. */
   public static boolean ours(Mob mob) {
      return CitadelSpoils.ours(mob);
   }

   // ---------------------------------------------------------------- blows

   /** Hurts without any push of the game's own. A source with no body cannot be parried. */
   public static boolean hurt(ServerPlayer player, DamageSource source, float amount) {
      boolean before = still;
      still = true;
      try {
         return player.hurt(source, amount);
      } finally {
         still = before;
      }
   }

   /** A creature's hurt that no weapon turns aside. */
   public static DamageSource area(Mob mob) {
      return new DamageSource(mob.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), null, mob);
   }

   /** How many blocks this creature's blow throws a hunter: small 2, soldier 3, heavy 5, boss 7. */
   public static double blocks(Mob mob) {
      if (mob instanceof HeadSurgeon || mob instanceof FirstPatient || mob instanceof AshLord || CitadelSpoils.boss(mob)) {
         return 7.0;
      }
      if (mob instanceof FloorMob) {
         CitadelSpoils.FloorRank rank = CitadelSpoils.FloorRank.of(mob.getAttributeBaseValue(Attributes.MAX_HEALTH) / 20.0);
         return rank == null ? 7.0 : rank == CitadelSpoils.FloorRank.SMALL ? 2.0 : rank == CitadelSpoils.FloorRank.SOLDIER ? 3.0 : 5.0;
      }
      return Events.category(mob) == Events.Category.BOSS ? 6.0 : mob.getBbWidth() > 1.3F ? 4.5 : mob.getBbHeight() < 1.2F ? 2.0 : 3.0;
   }

   private static double resist(ServerPlayer player) {
      return Math.clamp(player.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0);
   }

   /** Throws a hunter this many blocks away from a point. Their resistance counts for half. */
   public static void throwBack(ServerPlayer player, double fromX, double fromZ, double blocks, double up) {
      if (MoreSkills.bulwark(player)) {
         return;
      }
      double x = player.getX() - fromX, z = player.getZ() - fromZ, l = Math.hypot(x, z);
      if (l < 0.05) {
         double a = player.getRandom().nextDouble() * Math.PI * 2;
         x = Math.cos(a);
         z = Math.sin(a);
         l = 1.0;
      }
      double v = blocks * 0.15 * (1.0 - resist(player) * 0.5);
      player.setDeltaMovement(x / l * v, up, z / l * v);
      THROWN.put(player.getUUID(), player.tickCount + 12);
      player.hasImpulse = true;
      player.hurtMarked = true;
   }

   /** Hunters in the air after a blow, until this tick of their life. */
   private static final Map<UUID, Integer> THROWN = new HashMap<>();

   /** Thrown against a wall: a little extra. */
   @SubscribeEvent
   public static void onThrown(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Integer until = THROWN.get(player.getUUID());
         if (until == null) {
            return;
         }
         int left = until - player.tickCount;
         if (left <= 0 || left > 12 || !player.isAlive()) {
            THROWN.remove(player.getUUID());
         } else if (left < 11 && player.horizontalCollision && player.getLastHurtByMob() instanceof Mob mob) {
            THROWN.remove(player.getUUID());
            int before = player.invulnerableTime;
            player.invulnerableTime = 0;
            Wounds.ticking = true;
            try {
               hurt(player, area(mob), (float)(ours(mob) ? CitadelSpoils.FloorRank.SMALL.attack : 6.0) * 0.4F);
            } finally {
               Wounds.ticking = false;
               player.invulnerableTime = Math.min(before, 10);
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), net.minecraft.sounds.SoundEvents.PLAYER_BIG_FALL, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.8F);
         }
      }
   }

   /** Something lands: the full blow in the inner half, three fifths to the edge, a quarter in the splash. Everyone is thrown out from the middle. Returns how many were hit. */
   public static int burst(Mob mob, double x, double y, double z, double radius, float amount, double blocks) {
      int hit = 0;
      for (ServerPlayer player : java.util.List.copyOf(((ServerLevel)mob.level()).players())) {
         double d = Math.hypot(player.getX() - x, player.getZ() - z);
         if (!fair(player) || d > radius + SPLASH || player.getY() < y - 1.5 || player.getY() > y + 3.5) {
            continue;
         }
         float share = d <= radius * 0.5 ? 1.0F : d <= radius + 0.3 ? EDGE_SHARE : SPLASH_SHARE;
         if (hurt(player, area(mob), amount * share)) {
            throwBack(player, x, z, blocks * (share == 1.0F ? 1.0 : share == EDGE_SHARE ? 0.7 : 0.35), 0.3 + 0.2 * share);
            hit++;
         }
      }
      return hit;
   }

   /** On their feet and able to be hurt. */
   public static boolean fair(ServerPlayer player) {
      return player.isAlive() && !player.isSpectator() && !player.isCreative();
   }

   /** A small hit no longer swallows a big one: another creature's blow always counts, up to three in half a second. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onIncoming(LivingIncomingDamageEvent event) {
      if (Wounds.ticking || !(event.getEntity() instanceof ServerPlayer player) || !(event.getSource().getEntity() instanceof Mob mob) || !MobRules.hitsCount() || Mobs.spared(mob) || !ours(mob) && Mobs.level(mob) < FROM) {
         return;
      }
      Taken t = taken(player);
      long now = player.level().getGameTime();
      boolean other = t.by != mob.getId() || now - t.byAt >= 10L, bigger = now - t.byAt >= 4L && event.getAmount() > t.amount * 2.0F;
      if (now - t.at >= 10L) {
         t.at = now;
         t.count = 0;
      }
      if ((other || bigger) && t.count < 3) {
         t.count++;
         player.invulnerableTime = 0;
      }
      if (other || bigger) {
         t.by = mob.getId();
         t.byAt = now;
         t.amount = event.getAmount();
      }
   }

   /** The game's own push after a creature's blow, made as far as it should be. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onKnockBack(LivingKnockBackEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      if (still) {
         event.setCanceled(true);
         return;
      }
      if (!MobRules.throwBack() || !(player.getLastHurtByMob() instanceof Mob mob) || player.tickCount - player.getLastHurtByMobTimestamp() > 1 || Mobs.spared(mob) || !ours(mob) && Mobs.level(mob) < FROM) {
         return;
      }
      double resist = Math.min(resist(player), 0.95), least = blocks(mob) * 0.15 * (ours(mob) ? 1.0 : 0.8);
      Taken t = taken(player);
      long now = player.level().getGameTime();
      double strength = Math.max(least, event.getStrength());
      if (t.pushed == now && t.pusher == mob.getId()) {
         // the second push of one blow: the game keeps half of the first
         strength -= least * 0.5;
      }
      t.pushed = now;
      t.pusher = mob.getId();
      event.setStrength((float)(strength * (1.0 - resist * 0.5) / (1.0 - resist)));
   }

   // ---------------------------------------------------------------- throwing

   /** Throws a copy of a block at a place where a hunter stands: it flies in an arc, can be parried, and splashes where it lands. The world loses nothing. */
   public static Hurled hurl(Mob mob, Vec3 from, Vec3 to, BlockState what, float size, float amount, double radius) {
      return hurl(mob, from, to, what, size, amount, radius, null);
   }

   public static Hurled hurl(Mob mob, Vec3 from, Vec3 to, BlockState what, float size, float amount, double radius, Wounds.Kind wound) {
      Hurled thing = new Hurled(mob, what, size, amount, radius, wound);
      thing.setPos(from);
      // the air takes a hundredth of its speed each tick
      Vec3 way = to.subtract(from);
      double ticks = Math.ceil(Math.max(6.0, way.horizontalDistance() / 1.1)), sum = (1.0 - Math.pow(0.99, ticks)) / 0.01;
      thing.setDeltaMovement(way.x / sum, (way.y + Hurled.GRAVITY * (ticks - sum) / 0.01) / sum, way.z / sum);
      mob.level().addFreshEntity(thing);
      return thing;
   }

   /** The speed that carries something from here to there under this pull, at about this many blocks a tick. */
   public static Vec3 arc(Vec3 from, Vec3 to, double speed, double gravity) {
      Vec3 way = to.subtract(from);
      double ticks = Math.max(6.0, way.horizontalDistance() / speed);
      return new Vec3(way.x / ticks, way.y / ticks + gravity * ticks * 0.5, way.z / ticks);
   }

   /** Throws a living thing (a small ally, a hunter let go of) so that it comes down about there. */
   public static void fling(LivingEntity who, Vec3 to, double speed) {
      // the game takes about a tenth of the way out of anything alive each tick
      Vec3 v = arc(who.position(), to, speed, 0.08);
      double ticks = Math.max(6.0, to.subtract(who.position()).horizontalDistance() / speed), lost = ticks * 0.09 / (1.0 - Math.pow(0.91, ticks));
      who.setDeltaMovement(v.x * lost, Math.min(v.y, 1.2), v.z * lost);
      who.hasImpulse = true;
      who.hurtMarked = true;
      who.fallDistance = 0.0F;
   }

   // ---------------------------------------------------------------- a whole party

   /** Gives a creature the health for this many hunters: three fifths more for a boss, two fifths for others, for each past the first. It never shrinks again. */
   public static void company(Mob mob, int hunters) {
      AttributeInstance max = mob.getAttribute(Attributes.MAX_HEALTH);
      if (max == null || hunters < 2 || !mob.isAlive()) {
         return;
      }
      boolean boss = mob instanceof HeadSurgeon || mob instanceof FirstPatient || CitadelSpoils.boss(mob);
      double more = (boss ? 0.6 : 0.4) * (Math.min(hunters, 8) - 1);
      AttributeModifier now = max.getModifier(COMPANY);
      if (now != null && now.amount() >= more - 1.0E-6) {
         return;
      }
      float share = mob.getHealth() / mob.getMaxHealth();
      max.addOrReplacePermanentModifier(new AttributeModifier(COMPANY, more, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      mob.setHealth(mob.getMaxHealth() * share);
   }

   /** The Citadel's creatures count the hunters round them while they fight. */
   @SubscribeEvent
   public static void onTick(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
      if (event.getEntity() instanceof Mob mob && mob.tickCount % 20 == 0 && !(mob instanceof DeepBoss) && mob.level() instanceof ServerLevel level && mob.getTarget() instanceof ServerPlayer && ours(mob)) {
         company(mob, (int)level.players().stream().filter(p -> fair(p) && p.distanceToSqr(mob) < 40.0 * 40.0).count());
      }
   }

   @SubscribeEvent
   public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
      TAKEN.remove(event.getEntity().getUUID());
      THROWN.remove(event.getEntity().getUUID());
   }
}
