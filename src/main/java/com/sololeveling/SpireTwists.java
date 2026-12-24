package com.sololeveling;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Spire's twists: each family's landscape changes the fight on its floors in one way, for as long as a hunter is
 * on one. Boss floors have none. The floor menu shows a twist's name ({@link Twist#nameKey}) and its one line
 * ({@link Twist#descKey}).
 */
public final class SpireTwists {
   /** Seconds between two fire bursts near the same hunter on a flame floor. */
   static final int BURN_EVERY = 6;
   /** Ticks the ground glows before it bursts. */
   static final int BURN_WARNING = 30;
   static final double BURN_RADIUS = 1.8;
   static final float BURN_DAMAGE = 4.0F;
   /** Healing on an undead floor is multiplied by this. */
   static final float HEAL_FACTOR = 0.5F;
   /** Share of its health a monster on a forest floor heals each second. */
   static final float MEND = 0.01F;
   /** Ticks an effect lasts; it is refreshed every second while the hunter (or monster) stays on the floor. */
   private static final int HOLD = 50;

   public enum Twist {
      GRAVE_HUSH(Families.Family.UNDEAD),
      HUNTING_GROUND(Families.Family.BEASTS),
      IRON_HIDE(Families.Family.CONSTRUCTS),
      HOARD_FURY(Families.Family.DRAKES),
      BITTER_COLD(Families.Family.FROST),
      BURNING_GROUND(Families.Family.FLAME),
      VERDANT_MENDING(Families.Family.FOREST),
      WEIGHTLESS(Families.Family.VOID);

      public final Families.Family family;

      Twist(Families.Family family) {
         this.family = family;
      }

      public String nameKey() {
         return "spire.solo_leveling.twist." + this.family.id();
      }

      public String descKey() {
         return this.nameKey() + ".desc";
      }
   }

   private SpireTwists() {
   }

   /** The family's twist. */
   public static Twist of(Families.Family family) {
      if (family == null) {
         return null;
      }
      for (Twist twist : Twist.values()) {
         if (twist.family == family) {
            return twist;
         }
      }
      return null;
   }

   /** The twist on a floor, or null for a boss floor. */
   public static Twist forFloor(int floor) {
      return of(Floors.family(floor));
   }

   /** The twist the player is fighting under right now, or null. */
   public static Twist on(ServerPlayer player) {
      int floor = Floors.floor(player);
      FloorPlan plan = FloorPlan.of(floor);
      return floor == 0 || plan != null && plan.ownTwist() ? null : forFloor(floor);
   }

   // ---------------------------------------------------------------- burning ground

   /** A patch of ground about to burst: where, on which level, and the tick it goes off. */
   record Burn(ServerLevel level, BlockPos pos, long at) {
   }

   static final List<Burn> burns = new ArrayList<>();

   /** The patches glowing right now (tests). */
   static List<Burn> burns() {
      return List.copyOf(SpireTwists.burns);
   }

   static void reset() {
      burns.clear();
   }

   /** Marks a patch near the hunter that will burst after the warning. */
   static Burn kindle(ServerPlayer player) {
      ServerLevel level = player.serverLevel();
      double angle = level.getRandom().nextDouble() * Math.PI * 2;
      double reach = 1.5 + level.getRandom().nextDouble() * 3.0;
      BlockPos pos = BlockPos.containing(player.getX() + Math.cos(angle) * reach, player.getY(), player.getZ() + Math.sin(angle) * reach);
      Burn burn = new Burn(level, pos, level.getGameTime() + BURN_WARNING);
      burns.add(burn);
      level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.5F, 0.6F);
      return burn;
   }

   static void burnStep() {
      Iterator<Burn> it = burns.iterator();
      while (it.hasNext()) {
         Burn burn = it.next();
         ServerLevel level = burn.level();
         long now = level.getGameTime();
         double x = burn.pos().getX() + 0.5;
         double y = burn.pos().getY() + 0.1;
         double z = burn.pos().getZ() + 0.5;
         if (now < burn.at()) {
            if (now % 4 == 0) {
               for (int i = 0; i < 10; i++) {
                  double a = Math.PI * 2 * i / 10;
                  level.sendParticles(ParticleTypes.SMALL_FLAME, x + Math.cos(a) * BURN_RADIUS, y, z + Math.sin(a) * BURN_RADIUS, 1, 0, 0.02, 0, 0.0);
               }
               level.sendParticles(ParticleTypes.LAVA, x, y, z, 1, 0.4, 0, 0.4, 0.0);
            }
            continue;
         }
         it.remove();
         level.sendParticles(ParticleTypes.FLAME, x, y + 0.3, z, 40, BURN_RADIUS * 0.5, 0.4, BURN_RADIUS * 0.5, 0.05);
         level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.5, z, 10, 0.6, 0.4, 0.6, 0.02);
         level.playSound(null, burn.pos(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 0.9F, 0.7F);
         AABB area = new AABB(x - BURN_RADIUS, y - 1, z - BURN_RADIUS, x + BURN_RADIUS, y + 2.5, z + BURN_RADIUS);
         for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, area)) {
            if (!caught(burn, player)) {
               continue;
            }
            player.hurt(level.damageSources().inFire(), BURN_DAMAGE);
            player.igniteForSeconds(3.0F);
         }
      }
   }

   /** True for a hunter standing in the burst. */
   static boolean caught(Burn burn, ServerPlayer player) {
      double x = burn.pos().getX() + 0.5;
      double z = burn.pos().getZ() + 0.5;
      return !player.isSpectator() && !player.isCreative() && Math.abs(player.getY() - burn.pos().getY()) < 2.5
         && player.distanceToSqr(x, player.getY(), z) <= BURN_RADIUS * BURN_RADIUS;
   }

   // ---------------------------------------------------------------- applying

   private static void effect(net.minecraft.world.entity.LivingEntity entity, Holder<MobEffect> effect, int amplifier, boolean icon) {
      MobEffectInstance had = entity.getEffect(effect);
      if (had == null || had.getAmplifier() <= amplifier && had.getDuration() < HOLD - 10) {
         entity.addEffect(new MobEffectInstance(effect, HOLD, amplifier, true, false, icon));
      }
   }

   /** One second of twists for one hunter on a floor. */
   static void apply(ServerPlayer player, Twist twist) {
      switch (twist) {
         case BITTER_COLD -> {
            effect(player, MobEffects.MOVEMENT_SLOWDOWN, 0, true);
            if (player.tickCount % 40 < 20) {
               player.serverLevel().sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.2, player.getZ(), 4, 0.5, 0.5, 0.5, 0.01);
            }
         }
         case WEIGHTLESS -> {
            effect(player, MobEffects.SLOW_FALLING, 0, true);
            effect(player, MobEffects.JUMP, 1, true);
         }
         case BURNING_GROUND -> {
            long time = player.serverLevel().getGameTime();
            if (!player.isCreative() && (time / 20 + player.getId()) % BURN_EVERY == 0) {
               kindle(player);
            }
         }
         default -> {
         }
      }
   }

   /** One second of a twist for a floor's monsters. */
   static void applyMobs(List<Mob> mobs, Twist twist) {
      for (Mob mob : mobs) {
         if (!mob.isAlive()) {
            continue;
         }
         switch (twist) {
            case HUNTING_GROUND -> effect(mob, MobEffects.MOVEMENT_SPEED, 0, false);
            case IRON_HIDE -> effect(mob, MobEffects.DAMAGE_RESISTANCE, 0, false);
            case HOARD_FURY -> effect(mob, MobEffects.DAMAGE_BOOST, 0, false);
            case VERDANT_MENDING -> {
               // healed directly: undead monsters shrug off regeneration
               if (mob.getHealth() < mob.getMaxHealth()) {
                  mob.heal(mob.getMaxHealth() * MEND);
               }
            }
            default -> {
            }
         }
      }
   }

   /** One second of twists for everyone on a floor. */
   static void second(MinecraftServer server) {
      java.util.Set<Integer> floors = new java.util.HashSet<>();
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         Twist twist = on(player);
         if (twist != null && player.isAlive() && !player.isSpectator()) {
            apply(player, twist);
            // a floor's monsters get their twist once a second, however many hunters stand on it
            if (floors.add(Floors.floor(player))) {
               applyMobs(Floors.mobs(player), twist);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      MinecraftServer server = event.getServer();
      if (server.getTickCount() % 20 == 7) {
         second(server);
      }
      if (!burns.isEmpty()) {
         burnStep();
      }
   }

   @SubscribeEvent
   public static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
      reset();
   }

   /** Grave Hush: healing is halved for hunters on an undead floor. */
   @SubscribeEvent
   public static void onHeal(LivingHealEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && on(player) == Twist.GRAVE_HUSH) {
         event.setAmount(event.getAmount() * HEAL_FACTOR);
      }
   }
}
