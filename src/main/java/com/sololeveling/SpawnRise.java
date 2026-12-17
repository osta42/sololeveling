package com.sololeveling;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Monsters from other mods claw their way up out of the ground when they spawn: for a second they rise through the
 * block they stand on in a spray of its dust, and cannot act or be hurt until they are out. Vanilla monsters are left
 * to the Spawn Animations mod, which does its own thing for them.
 */
public final class SpawnRise {
   public static final int TICKS = 20;
   private static final String TAG = "sl_rising";

   private static final class Rising {
      final Mob mob;
      final double x;
      final double y;
      final double z;
      final boolean hadAi;
      final boolean hadGravity;
      final boolean wasSilent;
      int ticks;

      Rising(Mob mob) {
         this.mob = mob;
         this.x = mob.getX();
         this.y = mob.getY();
         this.z = mob.getZ();
         this.hadAi = !mob.isNoAi();
         this.hadGravity = !mob.isNoGravity();
         this.wasSilent = mob.isSilent();
      }
   }

   private static final List<Rising> RISING = new ArrayList<>();

   private SpawnRise() {
   }

   /** Monsters that walk, of a size that fits through the ground, from a mod other than the game itself. */
   public static boolean rises(Mob mob) {
      return mob instanceof Enemy && mob.getNavigation() instanceof GroundPathNavigation && mob.getBbHeight() <= 3.5F && mob.getBbWidth() <= 2.5F
         && !"minecraft".equals(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace());
   }

   /** How far under its place a creature is after this many ticks of rising. */
   public static double sunk(float height, int ticks) {
      return height * (1.0 - Math.clamp(ticks / (double)TICKS, 0.0, 1.0));
   }

   /** Starts the creature rising from under where it stands. False if the ground there is not solid. */
   public static boolean begin(Mob mob) {
      if (!(mob.level() instanceof ServerLevel level)) {
         return false;
      }
      BlockPos below = BlockPos.containing(mob.getX(), mob.getY() - 0.2, mob.getZ());
      BlockState ground = level.getBlockState(below);
      if (!ground.blocksMotion() || !ground.getFluidState().isEmpty()) {
         return false;
      }
      Rising rising = new Rising(mob);
      mob.getPersistentData().putDouble(TAG, rising.y);
      mob.setNoAi(true);
      mob.setNoGravity(true);
      mob.setSilent(true);
      mob.setInvulnerable(true);
      mob.noPhysics = true;
      mob.setPos(rising.x, rising.y - sunk(mob.getBbHeight(), 0), rising.z);
      RISING.add(rising);
      level.playSound(null, rising.x, rising.y, rising.z, ground.getSoundType(level, below, mob).getBreakSound(), SoundSource.HOSTILE, 0.8F, 0.7F);
      return true;
   }

   private static void finish(Rising rising) {
      Mob mob = rising.mob;
      mob.getPersistentData().remove(TAG);
      mob.setNoAi(!rising.hadAi);
      mob.setNoGravity(!rising.hadGravity);
      mob.setSilent(rising.wasSilent);
      mob.setInvulnerable(false);
      mob.noPhysics = false;
      mob.setPos(rising.x, rising.y, rising.z);
      mob.setDeltaMovement(0.0, 0.0, 0.0);
   }

   /** One tick of every rise under way. */
   static void tick() {
      for (Iterator<Rising> it = RISING.iterator(); it.hasNext();) {
         Rising rising = it.next();
         Mob mob = rising.mob;
         if (mob.isRemoved() || !mob.isAlive() || !(mob.level() instanceof ServerLevel level)) {
            it.remove();
            continue;
         }
         if (++rising.ticks >= TICKS) {
            finish(rising);
            it.remove();
            continue;
         }
         mob.noPhysics = true;
         mob.setDeltaMovement(0.0, 0.0, 0.0);
         mob.setPos(rising.x, rising.y - sunk(mob.getBbHeight(), rising.ticks), rising.z);
         if (rising.ticks % 2 == 0) {
            BlockPos below = BlockPos.containing(rising.x, rising.y - 0.2, rising.z);
            BlockState ground = level.getBlockState(below);
            if (!ground.isAir()) {
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), rising.x, rising.y + 0.1, rising.z, 6, mob.getBbWidth() * 0.4, 0.1,
                  mob.getBbWidth() * 0.4, 0.05);
            }
         }
      }
   }

   static boolean rising(Mob mob) {
      return mob.getPersistentData().contains(TAG);
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onSpawn(FinalizeSpawnEvent event) {
      MobSpawnType reason = event.getSpawnType();
      if (event.isSpawnCancelled() || reason != MobSpawnType.NATURAL && reason != MobSpawnType.SPAWNER && reason != MobSpawnType.REINFORCEMENT) {
         return;
      }
      if (rises(event.getEntity())) {
         begin(event.getEntity());
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (!RISING.isEmpty()) {
         tick();
      }
   }

   /** A creature saved halfway out of the ground is set on its feet when it is next loaded. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.loadedFromDisk() && event.getEntity() instanceof Mob mob && rising(mob)) {
         double y = mob.getPersistentData().contains(TAG) ? mob.getPersistentData().getDouble(TAG) : mob.getY();
         mob.getPersistentData().remove(TAG);
         mob.setNoAi(false);
         mob.setNoGravity(false);
         mob.setSilent(false);
         mob.setInvulnerable(false);
         mob.noPhysics = false;
         mob.setPos(mob.getX(), y, mob.getZ());
      }
   }
}
