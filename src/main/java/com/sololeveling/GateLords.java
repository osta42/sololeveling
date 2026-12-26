package com.sololeveling;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Gate Lords: one per environment, original to this pack (owner's quiz 2026-12-18: vanilla bodies made large,
 * armoured and named, with their own scripted attacks per phase). Higher ranks add phases, not only health: E and D
 * one, C and B two, A and S three; a red gate one more (at most three).
 *
 * <p>Every attack with a wind-up shows its warning on the ground first (particles and a sound) and may kill; every
 * other hit a Lord or its creatures land is held to 60% of a hunter's health (RAIDS.md, "No one-shots").
 * <ul>
 * <li>Oskarn, the Mound King (Barrow): raises the dead; from phase II a toll of soul fire round him; in phase III
 * chains that drag hunters to him.</li>
 * <li>Brazhal, Tyrant of the Deep Forge (Forge deep): hurls slag; from phase II slag falls where hunters stand; in
 * phase III a bellows blast that throws them back and calls blazes.</li>
 * <li>Ysveld, the Rime Warden (Frozen reach): frost volleys; from phase II a whiteout that freezes; in phase III ice
 * spires that burst up round a hunter and throw them.</li>
 * <li>Quessith, the Brood Queen (Hive): her brood hatches round her; from phase II venom pools; in phase III a web
 * snare and a pounce.</li>
 * </ul>
 */
public final class GateLords {
   static final ResourceLocation HEALTH = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_lord_health");
   static final ResourceLocation SCALE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_lord_scale");
   static final String TAG = "sl_gate_lord";
   /** Health over the body's own, before levels: five times, and two more for each phase after the first. */
   static final double HEALTH_BASE = 5.0;
   static final double HEALTH_PER_PHASE = 2.0;
   /** Ticks a Lord cannot be hurt while it turns to its next phase. */
   static final int TURN_TICKS = 40;

   public enum Lord {
      MOUND_KING("mound_king", EntityType.WITHER_SKELETON, 1.45, 0xFF9FE0C8),
      FORGE_TYRANT("forge_tyrant", EntityType.PIGLIN_BRUTE, 1.75, 0xFFFF8A3A),
      RIME_WARDEN("rime_warden", EntityType.STRAY, 1.7, 0xFF9AD8FF),
      BROOD_QUEEN("brood_queen", EntityType.SPIDER, 2.3, 0xFFE8C050);

      public final String key;
      public final EntityType<? extends Mob> body;
      public final double scale;
      public final int color;

      Lord(String key, EntityType<? extends Mob> body, double scale, int color) {
         this.key = key;
         this.body = body;
         this.scale = scale;
         this.color = color;
      }

      public Component title() {
         return Component.translatable("gate.solo_leveling.lord." + this.key);
      }

      public static Lord of(GateRoll.Environment env) {
         return values()[env.ordinal()];
      }
   }

   private static final ResourceLocation LIMIT = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_limit");
   /**
    * The most health and attack anything in a gate has for one hunter, as shares of the Citadel's weakest boss, the Gate Warden,
    * by rank E to S (owner, 2026-12-26: "don't outclass the citadel in loot power or difficulty"). Level growth alone gave the
    * Lords of rank S 58,000 to 103,000 health, twice what Maledictus has. A party adds to it, as it does in the Citadel.
    */
   static final double[] MOST = {0.2, 0.3, 0.4, 0.55, 0.7, 0.9};

   static double mostHealth(Rank rank) {
      return CitadelSpoils.BOSS_HEALTH[0] * MOST[rank.ordinal()];
   }

   static double mostAttack(Rank rank) {
      return CitadelSpoils.BOSS_BLOW[0] * MOST[rank.ordinal()];
   }

   /** Holds a creature that has its level to what a gate of this rank may have. */
   static void limit(Mob mob, Rank rank) {
      limit(mob, Attributes.MAX_HEALTH, mostHealth(rank));
      // a borrowed creature hits a third harder outside the Citadel (Mobs.LAND_DAMAGE): counted in, so it stays under the limit too
      limit(mob, Attributes.ATTACK_DAMAGE, mostAttack(rank) / Math.max(1.0, Mobs.harder(mob) / Mobs.HARDER));
      mob.setHealth(mob.getMaxHealth());
   }

   private static void limit(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double most) {
      AttributeInstance instance = mob.getAttribute(attribute);
      if (instance != null) {
         instance.removeModifier(LIMIT);
         if (instance.getValue() > most) {
            instance.addPermanentModifier(new AttributeModifier(LIMIT, most / instance.getValue() - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         }
      }
   }

   private GateLords() {
   }

   public static int phases(Rank rank, boolean red) {
      int base = rank.ordinal() <= Rank.D.ordinal() ? 1 : rank.ordinal() <= Rank.B.ordinal() ? 2 : 3;
      return Math.min(3, base + (red ? 1 : 0));
   }

   /** The health share at which phase {@code phase} (from 1) begins, of this many. */
   public static float threshold(int phase, int phases) {
      return 1.0F - (phase - 1) / (float)phases;
   }

   /** A wind-up attack, warning on the ground until it lands. */
   private record Windup(int at, Runnable warn, Runnable land) {
   }

   /** A temporary block a Lord set down (ice, webs), to be taken back. */
   private record Temp(BlockPos pos, long until) {
   }

   /** One Lord in a fight: its body, how far into its phases it is, what it is winding up. */
   public static final class Brain {
      public final Mob mob;
      public final Lord lord;
      public final int phases;
      public final int level;
      public int phase = 1;
      int tick;
      int turnUntil;
      final int[] next = new int[3];
      final List<Windup> windups = new ArrayList<>();
      final List<Temp> temps = new ArrayList<>();

      Brain(Mob mob, Lord lord, int phases, int level) {
         this.mob = mob;
         this.lord = lord;
         this.phases = phases;
         this.level = level;
         this.next[0] = 100;
         this.next[1] = 160;
         this.next[2] = 220;
      }

      /** Health left, 0 to 1. */
      public float progress() {
         return Mth.clamp(this.mob.getHealth() / Math.max(1.0F, this.mob.getMaxHealth()), 0.0F, 1.0F);
      }
   }

   /** Raises a Lord here at this level, dressed, named and scaled. Null if its body could not be made. */
   public static Brain spawn(ServerLevel level, Lord lord, BlockPos at, int mobLevel, Rank rank, boolean red, String tag) {
      if (!(lord.body.create(level) instanceof Mob mob)) {
         return null;
      }
      mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 270.0F, 0.0F);
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
      dress(mob, lord);
      mob.getPersistentData().putBoolean(tag, true);
      mob.getPersistentData().putBoolean(TAG, true);
      mob.setPersistenceRequired();
      if (mob instanceof AbstractPiglin piglin) {
         piglin.setImmuneToZombification(true);
      }
      mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
      level.addFreshEntity(mob);
      Mobs.setLevel(mob, mobLevel);
      int phases = phases(rank, red);
      AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.removeModifier(HEALTH);
         health.addPermanentModifier(new AttributeModifier(HEALTH, HEALTH_BASE + HEALTH_PER_PHASE * (phases - 1) - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
      AttributeInstance scale = mob.getAttribute(Attributes.SCALE);
      if (scale != null) {
         scale.removeModifier(SCALE);
         scale.addPermanentModifier(new AttributeModifier(SCALE, lord.scale - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
      AttributeInstance follow = mob.getAttribute(Attributes.FOLLOW_RANGE);
      if (follow != null) {
         follow.setBaseValue(Math.max(follow.getBaseValue(), 64.0));
      }
      AttributeInstance knock = mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
      if (knock != null) {
         knock.setBaseValue(Math.max(knock.getBaseValue(), 0.8));
      }
      limit(mob, rank);
      if (red) {
         Affixes.apply(mob, Affixes.pick(1, level.getRandom()));
      }
      mob.setCustomName(lord.title().copy().withColor((red ? 0xFFFF4040 : lord.color) & 0xFFFFFF));
      mob.setCustomNameVisible(true);
      level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, 80, 1.2, 1.5, 1.2, 0.05);
      level.playSound(null, at, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.2F, lord == Lord.BROOD_QUEEN ? 1.4F : 0.8F);
      return new Brain(mob, lord, phases, mobLevel);
   }

   /** The Lord's look: a crown, an axe and plate, a helm of ice; nothing drops. */
   static void dress(Mob mob, Lord lord) {
      switch (lord) {
         case MOUND_KING -> {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
         }
         case FORGE_TYRANT -> {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_AXE));
         }
         case RIME_WARDEN -> {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.PACKED_ICE));
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
         }
         case BROOD_QUEEN -> {
         }
      }
      for (EquipmentSlot slot : EquipmentSlot.values()) {
         mob.setDropChance(slot, 0.0F);
      }
   }

   // ---------------------------------------------------------------- the fight

   /**
    * One tick of a Lord's fight. {@code hunters} are those it may strike; {@code raise} takes creatures it calls up,
    * already levelled. Returns true on the tick it turns to a new phase.
    */
   public static boolean tick(Brain brain, List<ServerPlayer> hunters, Consumer<Mob> raise) {
      Mob mob = brain.mob;
      if (!(mob.level() instanceof ServerLevel level) || !mob.isAlive()) {
         clearTemps(brain, mob.level() instanceof ServerLevel l ? l : null, true);
         return false;
      }
      brain.tick++;
      clearTemps(brain, level, false);
      for (Iterator<Windup> it = brain.windups.iterator(); it.hasNext();) {
         Windup w = it.next();
         if (brain.tick >= w.at()) {
            it.remove();
            w.land().run();
         } else if (brain.tick % 3 == 0) {
            w.warn().run();
         }
      }
      boolean turned = false;
      if (brain.phase < brain.phases && brain.progress() < threshold(brain.phase + 1, brain.phases)) {
         brain.phase++;
         turned = true;
         turn(brain, level, hunters);
      }
      if (brain.tick < brain.turnUntil) {
         return turned;
      }
      if (mob.isInvulnerable()) {
         mob.setInvulnerable(false);
      }
      if (hunters.isEmpty()) {
         return turned;
      }
      ServerPlayer target = nearest(mob, hunters);
      if (mob.getTarget() == null || !mob.getTarget().isAlive() || mob.getTarget() instanceof ServerPlayer p && p.isSpectator()) {
         mob.setTarget(target);
      }
      for (int slot = 0; slot < brain.phase && slot < 3; slot++) {
         if (brain.tick >= brain.next[slot] && brain.windups.isEmpty()) {
            brain.next[slot] = brain.tick + use(brain, level, slot, target, hunters, raise);
         }
      }
      return turned;
   }

   private static ServerPlayer nearest(Mob mob, List<ServerPlayer> hunters) {
      ServerPlayer best = null;
      for (ServerPlayer p : hunters) {
         if (best == null || p.distanceToSqr(mob) < best.distanceToSqr(mob)) {
            best = p;
         }
      }
      return best;
   }

   /** The Lord turns to its next phase: a moment it cannot be hurt, a roar, and the hunters near it thrown back. */
   private static void turn(Brain brain, ServerLevel level, List<ServerPlayer> hunters) {
      Mob mob = brain.mob;
      mob.setInvulnerable(true);
      brain.turnUntil = brain.tick + TURN_TICKS;
      brain.windups.clear();
      level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0F, 0.6F);
      level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, mob.getX(), mob.getY() + 1.0, mob.getZ(), 1, 0, 0, 0, 0);
      level.sendParticles(dust(brain.lord.color, 2.0F), mob.getX(), mob.getY() + 1.5, mob.getZ(), 120, 2.0, 1.5, 2.0, 0.1);
      for (ServerPlayer p : hunters) {
         if (p.distanceToSqr(mob) < 64.0) {
            push(p, mob.position(), 1.4, 0.5);
         }
         Sys.overlay(p, Component.translatable("gate.solo_leveling.lord.phase", brain.lord.title(), roman(brain.phase)).withColor(brain.lord.color & 0xFFFFFF));
      }
      // its next attacks come a little sooner
      for (int i = 0; i < 3; i++) {
         brain.next[i] = Math.max(brain.next[i], brain.tick + TURN_TICKS + 20 * (i + 1));
      }
   }

   static String roman(int n) {
      return n <= 1 ? "I" : n == 2 ? "II" : "III";
   }

   /** Uses the attack in this slot. Returns the ticks until it may be used again. */
   private static int use(Brain brain, ServerLevel level, int slot, ServerPlayer target, List<ServerPlayer> hunters, Consumer<Mob> raise) {
      return switch (brain.lord) {
         case MOUND_KING -> slot == 0 ? graveCall(brain, level, raise) : slot == 1 ? soulToll(brain, level, hunters) : chains(brain, level, hunters);
         case FORGE_TYRANT -> slot == 0 ? slag(brain, level, target) : slot == 1 ? forgeFall(brain, level, hunters) : bellows(brain, level, hunters, raise);
         case RIME_WARDEN -> slot == 0 ? volley(brain, level, target) : slot == 1 ? whiteout(brain, level, hunters) : rimeSpires(brain, level, hunters);
         case BROOD_QUEEN -> slot == 0 ? brood(brain, level, raise) : slot == 1 ? venom(brain, level, target) : snare(brain, level, target, hunters);
      };
   }

   // ---------------------------------------------------------------- strikes

   /** A wind-up attack's hit on one hunter: it may kill (it was warned). */
   static void strike(Brain brain, ServerPlayer player, float base) {
      float amount = (float)(base * (1.0 + Mobs.monsterDamage(brain.level)));
      SealedGates.windup(true);
      try {
         player.hurt(brain.mob.damageSources().mobAttack(brain.mob), amount);
      } finally {
         SealedGates.windup(false);
      }
   }

   private static void push(ServerPlayer p, Vec3 from, double strength, double up) {
      Vec3 away = p.position().subtract(from).multiply(1, 0, 1);
      if (away.lengthSqr() < 1.0E-4) {
         away = new Vec3(1, 0, 0);
      }
      away = away.normalize().scale(strength);
      p.setDeltaMovement(away.x, up, away.z);
      p.hurtMarked = true;
   }

   static DustParticleOptions dust(int color, float size) {
      return new DustParticleOptions(Vec3.fromRGB24(color & 0xFFFFFF).toVector3f(), size);
   }

   /** A ring of particles on the ground, the warning of what lands there. */
   private static void ring(ServerLevel level, Vec3 at, double radius, net.minecraft.core.particles.ParticleOptions particle) {
      int points = Math.max(12, (int)(radius * 7));
      for (int i = 0; i < points; i++) {
         double a = Math.PI * 2.0 * i / points;
         level.sendParticles(particle, at.x + Math.cos(a) * radius, at.y + 0.15, at.z + Math.sin(a) * radius, 1, 0, 0.02, 0, 0);
      }
   }

   private static void windup(Brain brain, int ticks, Runnable warn, Runnable land) {
      brain.windups.add(new Windup(brain.tick + ticks, warn, land));
   }

   /** Creatures called up by a Lord, a few blocks round it. */
   private static void call(Brain brain, ServerLevel level, EntityType<? extends Mob> type, int count, Consumer<Mob> raise) {
      Mob lord = brain.mob;
      RandomSource random = level.getRandom();
      for (int i = 0; i < count; i++) {
         double a = Math.PI * 2.0 * i / count + random.nextDouble();
         BlockPos at = BlockPos.containing(lord.getX() + Math.cos(a) * 4.0, lord.getY(), lord.getZ() + Math.sin(a) * 4.0);
         if (!(type.create(level) instanceof Mob mob)) {
            continue;
         }
         mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
         if (!level.noCollision(mob)) {
            mob.moveTo(lord.getX(), lord.getY(), lord.getZ());
         }
         mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null);
         for (EquipmentSlot slot : EquipmentSlot.values()) {
            mob.setDropChance(slot, 0.0F);
         }
         raise.accept(mob);
         level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + 0.5, mob.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
      }
   }

   // ---- Oskarn, the Mound King

   private static int graveCall(Brain brain, ServerLevel level, Consumer<Mob> raise) {
      Mob lord = brain.mob;
      windup(brain, 30, () -> level.sendParticles(ParticleTypes.SCULK_SOUL, lord.getX(), lord.getY() + 0.2, lord.getZ(), 10, 3.0, 0.1, 3.0, 0.02),
         () -> {
            level.playSound(null, lord.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
            call(brain, level, brain.phase >= 2 ? EntityType.WITHER_SKELETON : EntityType.SKELETON, 1 + brain.phase, raise);
         });
      return 20 * 16;
   }

   private static int soulToll(Brain brain, ServerLevel level, List<ServerPlayer> hunters) {
      Mob lord = brain.mob;
      Vec3 at = lord.position();
      level.playSound(null, lord.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2.0F, 0.5F);
      windup(brain, 40, () -> {
         ring(level, at, 7.0, ParticleTypes.SOUL_FIRE_FLAME);
         ring(level, at, 3.5, ParticleTypes.SOUL);
      }, () -> {
         level.playSound(null, lord.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2.0F, 0.6F);
         for (int i = 0; i < 4; i++) {
            ring(level, at, 1.5 + i * 1.6, ParticleTypes.SOUL_FIRE_FLAME);
         }
         for (ServerPlayer p : hunters) {
            if (p.position().distanceToSqr(at) < 49.0) {
               strike(brain, p, 10.0F);
               p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
            }
         }
      });
      return 20 * 12;
   }

   private static int chains(Brain brain, ServerLevel level, List<ServerPlayer> hunters) {
      Mob lord = brain.mob;
      windup(brain, 20, () -> {
         for (ServerPlayer p : hunters) {
            level.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY() + 1.0, p.getZ(), 4, 0.3, 0.6, 0.3, 0.01);
         }
      }, () -> {
         level.playSound(null, lord.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
         for (ServerPlayer p : hunters) {
            if (p.distanceToSqr(lord) < 18.0 * 18.0) {
               Vec3 toward = lord.position().subtract(p.position()).multiply(1, 0, 1);
               if (toward.lengthSqr() > 1.0) {
                  toward = toward.normalize().scale(Math.min(2.2, toward.length() * 0.22));
                  p.setDeltaMovement(toward.x, 0.35, toward.z);
                  p.hurtMarked = true;
               }
               p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
         }
      });
      return 20 * 14;
   }

   // ---- Brazhal, Tyrant of the Deep Forge

   private static int slag(Brain brain, ServerLevel level, ServerPlayer target) {
      Mob lord = brain.mob;
      if (target == null) {
         return 40;
      }
      level.playSound(null, lord.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.5F, 0.6F);
      for (int i = -1; i <= 1; i++) {
         Vec3 aim = target.position().add(0, 1.0, 0).subtract(lord.getEyePosition()).normalize();
         Vec3 spread = aim.yRot(i * 0.18F);
         SmallFireball ball = new SmallFireball(level, lord, spread.scale(1.2));
         ball.setPos(lord.getX() + spread.x, lord.getEyeY() - 0.3, lord.getZ() + spread.z);
         level.addFreshEntity(ball);
      }
      return 20 * 7;
   }

   private static int forgeFall(Brain brain, ServerLevel level, List<ServerPlayer> hunters) {
      List<Vec3> marks = new ArrayList<>();
      for (ServerPlayer p : hunters) {
         marks.add(p.position());
      }
      level.playSound(null, brain.mob.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 1.5F, 0.5F);
      windup(brain, 32, () -> {
         for (Vec3 m : marks) {
            ring(level, m, 2.5, ParticleTypes.FLAME);
            level.sendParticles(ParticleTypes.FALLING_LAVA, m.x, m.y + 6.0, m.z, 3, 0.8, 0.2, 0.8, 0);
         }
      }, () -> {
         for (Vec3 m : marks) {
            level.sendParticles(ParticleTypes.LAVA, m.x, m.y + 0.2, m.z, 30, 1.2, 0.3, 1.2, 0.1);
            level.sendParticles(ParticleTypes.EXPLOSION, m.x, m.y + 0.5, m.z, 2, 0.5, 0.2, 0.5, 0);
            level.playSound(null, BlockPos.containing(m), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.6F);
            for (ServerPlayer p : hunters) {
               if (p.position().distanceToSqr(m) < 6.25) {
                  strike(brain, p, 12.0F);
                  p.igniteForSeconds(4.0F);
               }
            }
         }
      });
      return 20 * 11;
   }

   private static int bellows(Brain brain, ServerLevel level, List<ServerPlayer> hunters, Consumer<Mob> raise) {
      Mob lord = brain.mob;
      level.playSound(null, lord.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.0F, 0.5F);
      windup(brain, 24, () -> level.sendParticles(ParticleTypes.LARGE_SMOKE, lord.getX(), lord.getY() + 1.5, lord.getZ(), 8, 1.0, 0.8, 1.0, 0.02), () -> {
         ring(level, lord.position(), 4.0, ParticleTypes.FLAME);
         ring(level, lord.position(), 7.0, ParticleTypes.FLAME);
         level.playSound(null, lord.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 2.0F, 0.5F);
         for (ServerPlayer p : hunters) {
            if (p.distanceToSqr(lord) < 100.0) {
               push(p, lord.position(), 2.2, 0.7);
               strike(brain, p, 6.0F);
            }
         }
         call(brain, level, EntityType.BLAZE, 2, raise);
      });
      return 20 * 15;
   }

   // ---- Ysveld, the Rime Warden

   private static int volley(Brain brain, ServerLevel level, ServerPlayer target) {
      Mob lord = brain.mob;
      if (target == null) {
         return 40;
      }
      level.playSound(null, lord.blockPosition(), SoundEvents.SKELETON_SHOOT, SoundSource.HOSTILE, 1.5F, 0.5F);
      Vec3 aim = target.getEyePosition().subtract(lord.getEyePosition());
      for (int i = -2; i <= 2; i++) {
         Arrow arrow = new Arrow(level, lord, new ItemStack(Items.ARROW), lord.getMainHandItem().isEmpty() ? null : lord.getMainHandItem());
         Vec3 dir = aim.yRot(i * 0.12F);
         arrow.setPos(lord.getX(), lord.getEyeY() - 0.2, lord.getZ());
         arrow.shoot(dir.x, dir.y + dir.horizontalDistance() * 0.12, dir.z, 1.7F, 1.5F);
         arrow.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
         arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
         level.addFreshEntity(arrow);
      }
      return 20 * 6;
   }

   private static int whiteout(Brain brain, ServerLevel level, List<ServerPlayer> hunters) {
      Mob lord = brain.mob;
      Vec3 at = lord.position();
      level.playSound(null, lord.blockPosition(), SoundEvents.POWDER_SNOW_STEP, SoundSource.HOSTILE, 2.0F, 0.5F);
      windup(brain, 40, () -> {
         level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 1.5, at.z, 40, 5.0, 1.5, 5.0, 0.05);
         ring(level, at, 10.0, ParticleTypes.SNOWFLAKE);
      }, () -> {
         level.playSound(null, lord.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.HOSTILE, 2.0F, 0.6F);
         level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 1.5, at.z, 200, 8.0, 2.0, 8.0, 0.1);
         for (ServerPlayer p : hunters) {
            if (p.position().distanceToSqr(at) < 100.0) {
               strike(brain, p, 8.0F);
               p.setTicksFrozen(Math.max(p.getTicksFrozen(), p.getTicksRequiredToFreeze() + 120));
               p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            }
         }
      });
      return 20 * 13;
   }

   private static int rimeSpires(Brain brain, ServerLevel level, List<ServerPlayer> hunters) {
      List<BlockPos> marks = new ArrayList<>();
      for (ServerPlayer p : hunters) {
         marks.add(p.blockPosition());
      }
      windup(brain, 28, () -> {
         for (BlockPos m : marks) {
            ring(level, Vec3.atBottomCenterOf(m), 1.8, ParticleTypes.SNOWFLAKE);
         }
      }, () -> {
         for (BlockPos m : marks) {
            level.playSound(null, m, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.5F, 0.5F);
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
               BlockPos foot = m.relative(d);
               for (int dy = 0; dy < 3; dy++) {
                  temp(brain, level, foot.above(dy), Blocks.PACKED_ICE.defaultBlockState(), 80);
               }
            }
            for (ServerPlayer p : hunters) {
               if (p.blockPosition().distSqr(m) <= 2.0) {
                  strike(brain, p, 12.0F);
                  p.setDeltaMovement(p.getDeltaMovement().x, 1.0, p.getDeltaMovement().z);
                  p.hurtMarked = true;
               }
            }
         }
      });
      return 20 * 12;
   }

   // ---- Quessith, the Brood Queen

   private static int brood(Brain brain, ServerLevel level, Consumer<Mob> raise) {
      Mob lord = brain.mob;
      windup(brain, 20, () -> level.sendParticles(ParticleTypes.ITEM_SLIME, lord.getX(), lord.getY() + 0.5, lord.getZ(), 10, 2.0, 0.2, 2.0, 0.05), () -> {
         level.playSound(null, lord.blockPosition(), SoundEvents.TURTLE_EGG_HATCH, SoundSource.HOSTILE, 2.0F, 0.6F);
         call(brain, level, EntityType.CAVE_SPIDER, 2 + brain.phase, raise);
      });
      return 20 * 14;
   }

   private static int venom(Brain brain, ServerLevel level, ServerPlayer target) {
      if (target == null) {
         return 40;
      }
      Vec3 at = target.position();
      level.playSound(null, brain.mob.blockPosition(), SoundEvents.LLAMA_SPIT, SoundSource.HOSTILE, 2.0F, 0.5F);
      windup(brain, 20, () -> ring(level, at, 3.0, ParticleTypes.ITEM_SLIME), () -> {
         AreaEffectCloud cloud = new AreaEffectCloud(level, at.x, at.y, at.z);
         cloud.setOwner(brain.mob);
         cloud.setRadius(3.0F);
         cloud.setDuration(120);
         cloud.setParticle(ParticleTypes.ITEM_SLIME);
         cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
         level.addFreshEntity(cloud);
      });
      return 20 * 9;
   }

   private static int snare(Brain brain, ServerLevel level, ServerPlayer target, List<ServerPlayer> hunters) {
      if (target == null) {
         return 40;
      }
      Mob lord = brain.mob;
      BlockPos foot = target.blockPosition();
      if (level.getBlockState(foot).isAir()) {
         temp(brain, level, foot, Blocks.COBWEB.defaultBlockState(), 100);
      }
      level.playSound(null, lord.blockPosition(), SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);
      windup(brain, 16, () -> ring(level, Vec3.atBottomCenterOf(foot), 3.0, ParticleTypes.CRIT), () -> {
         Vec3 leap = Vec3.atBottomCenterOf(foot).subtract(lord.position());
         lord.setDeltaMovement(leap.x * 0.18, 0.7, leap.z * 0.18);
         lord.hurtMarked = true;
         windup(brain, 14, () -> ring(level, Vec3.atBottomCenterOf(foot), 3.0, ParticleTypes.CRIT), () -> {
            level.sendParticles(ParticleTypes.EXPLOSION, foot.getX() + 0.5, foot.getY() + 0.3, foot.getZ() + 0.5, 3, 1.0, 0.2, 1.0, 0);
            level.playSound(null, foot, SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 2.0F, 0.6F);
            for (ServerPlayer p : hunters) {
               if (p.blockPosition().distSqr(foot) < 9.0) {
                  strike(brain, p, 13.0F);
               }
            }
         });
      });
      return 20 * 13;
   }

   // ---------------------------------------------------------------- temporary blocks

   private static void temp(Brain brain, ServerLevel level, BlockPos pos, BlockState state, int ticks) {
      if (!level.getBlockState(pos).isAir() || !level.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, new net.minecraft.world.phys.AABB(pos)).isEmpty()) {
         return;
      }
      level.setBlock(pos, state, 3);
      brain.temps.add(new Temp(pos.immutable(), level.getGameTime() + ticks));
   }

   /** Takes back the blocks whose time is up (all of them when {@code all}). */
   static void clearTemps(Brain brain, ServerLevel level, boolean all) {
      if (level == null || brain.temps.isEmpty()) {
         return;
      }
      long now = level.getGameTime();
      for (Iterator<Temp> it = brain.temps.iterator(); it.hasNext();) {
         Temp t = it.next();
         if (all || now >= t.until()) {
            BlockState there = level.getBlockState(t.pos());
            if (there.is(Blocks.PACKED_ICE) || there.is(Blocks.COBWEB)) {
               level.setBlock(t.pos(), Blocks.AIR.defaultBlockState(), 3);
               level.sendParticles(ParticleTypes.POOF, t.pos().getX() + 0.5, t.pos().getY() + 0.5, t.pos().getZ() + 0.5, 2, 0.2, 0.2, 0.2, 0);
            }
            it.remove();
         }
      }
   }
}
