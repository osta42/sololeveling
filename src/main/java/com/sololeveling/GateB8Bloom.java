package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The flower in one fight: its heart flares, its inner petals shelter, crack, shatter and grow again. */
public final class GateB8Bloom {
   /** Warnings are pale blue: everything that burns here is orange. Shelter is drawn in the green of the hill below. */
   static final int BLUE = 0x5FE0FF, LEAF = 0x9BE86A, WHITE = 0xFFFFFF, EMBER = 0xFF7A2A;
   /** The heart: at rest, drawing in, flaring, out for good. */
   public static final int RESTS = 0, DRAWS = 1, FLARES = 2, OUT = 3;
   /** An inner petal: whole, cracked, in pieces, growing. */
   public static final int WHOLE = 0, CRACKED = 1, SHATTERED = 2, GROWS = 3;
   public static final int DRAW = 56, FLARE = 26, GONE = 420, GROW = 50;
   /** How near its Lord must be to a petal that breaks. */
   static final double SHARDS = 6.5;
   static final double RING = 13.5;
   private static final Map<GateStage, GateB8Bloom> ALL = new StageMap<>();

   final GateStage stage;
   final GateB8Place place;
   FloorProp core, bud, tree, daisy;
   final List<Petal> petals = new ArrayList<>();
   final List<FloorProp> outer = new ArrayList<>(), flowers = new ArrayList<>();
   private int called, lastBlow = -100, phase = 1, next, flare = -1, seeds;
   private double held;

   static final class Petal {
      double x, z;
      FloorProp prop;
      int at, struck = -100;
      boolean used;
   }

   GateB8Bloom(GateStage stage) {
      this.stage = stage;
      this.place = GateB8Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateB8Bloom of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- manners and waking

   boolean turn() {
      if (this.stage.age - this.lastBlow < Math.max(5, 20 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   void call(int group, double[] at, double r) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         boolean near = this.stage.everyone().stream().anyMatch(p -> Math.hypot(this.stage.x(p.getX()) - at[0], this.stage.z(p.getZ()) - at[2]) < r && Math.abs(this.stage.y(p.getY()) - at[1]) < 3.5);
         if (!near && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
         this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, at[0], at[1] + 2, at[2], 3.0F, 0.6F);
      }
      int room = Math.max(this.stage.most() - this.stage.awake(), this.stage.awake() == 0 ? 1 : 0);
      for (FloorMob one : all) {
         if (room > 0 && one.isAlive() && one.asleep()) {
            one.rouse();
            room--;
         }
      }
   }

   // ---------------------------------------------------------------- the bud in the cup

   void shut() {
      this.blocks(Blocks.AIR, Blocks.BARRIER);
   }

   void open() {
      if (this.bud != null && this.bud.state() == 0) {
         this.bud.state(1);
         this.blocks(Blocks.BARRIER, Blocks.AIR);
         this.stage.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 0, 2, -30, 5.0F, 0.5F);
         this.stage.sound(SoundEvents.GRINDSTONE_USE, 0, 2, -30, 4.0F, 0.5F);
      }
   }

   private void blocks(Block from, Block to) {
      for (BlockPos one : GateB8Place.door()) {
         BlockPos at = this.stage.middle.offset(one);
         if (this.stage.level.getBlockState(at).is(from)) {
            this.stage.level.setBlock(at, to.defaultBlockState(), 2);
         }
      }
   }

   // ---------------------------------------------------------------- inner petals

   /** Six of them stand round the heart. */
   void grow() {
      for (int i = 0; i < 6; i++) {
         double a = Math.toRadians(30 + i * 60);
         Petal petal = new Petal();
         petal.x = RING * Math.sin(a);
         petal.z = RING * Math.cos(a);
         petal.prop = this.stage.prop("petal", petal.x, 0, petal.z, yaw(-petal.x, -petal.z), WHOLE, 3.0F, 4.6F, (prop, hunter) -> this.strike(petal, hunter));
         this.petals.add(petal);
      }
   }

   private void strike(Petal petal, ServerPlayer hunter) {
      if (this.stage.won || this.stage.age - petal.struck < 16) {
         return;
      }
      petal.struck = this.stage.age;
      if (petal.prop.state() == WHOLE) {
         this.crack(petal);
      } else if (petal.prop.state() == CRACKED) {
         this.shatter(petal, hunter);
      }
   }

   private void crack(Petal petal) {
      petal.prop.state(CRACKED);
      this.stage.sound(SoundEvents.GLASS_BREAK, petal.x, 2, petal.z, 2.4F, 0.6F);
      Vec3 at = this.stage.world(petal.x, 2, petal.z);
      Fx.shards(this.stage.level, at.x, at.y, at.z, 14, 0.9, 0.2, 0x2A2432);
      DeepBoss.circle(this.stage.level, at.x, at.y - 1.85, at.z, SHARDS, LEAF, 46);
   }

   /** It flies to pieces. Hunters it has sheltered it does not touch; its Lord it does. */
   private void shatter(Petal petal, ServerPlayer by) {
      petal.prop.state(SHATTERED);
      petal.at = 0;
      this.stage.sound(SoundEvents.GLASS_BREAK, petal.x, 2, petal.z, 4.0F, 0.4F);
      this.stage.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, petal.x, 2, petal.z, 4.0F, 0.5F);
      Vec3 at = this.stage.world(petal.x, 1.6, petal.z);
      Fx.shards(this.stage.level, at.x, at.y, at.z, 60, 2.2, 0.6, 0x3A3046);
      Fx.shards(this.stage.level, at.x, at.y, at.z, 20, 1.4, 0.5, EMBER);
      Mob lord = this.stage.lord();
      if (lord != null && lord.isAlive() && Math.hypot(lord.getX() - at.x, lord.getZ() - at.z) < SHARDS + lord.getBbWidth() * 0.5) {
         if (lord instanceof GateB8Bee ours) {
            ours.cut(0.045F);
         } else {
            var source = by != null ? this.stage.level.damageSources().indirectMagic(by, by) : this.stage.level.damageSources().magic();
            lord.invulnerableTime = 0;
            lord.hurt(source, lord.getMaxHealth() * 0.045F);
            lord.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            if (by != null) {
               Combat.addPosture(lord, Combat.maxPosture(lord) * 0.45F, by);
            }
         }
      }
      for (Mob one : this.stage.level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(at, at).inflate(SHARDS), m -> m.isAlive() && m instanceof FloorMob && !(m instanceof GateLord))) {
         this.stage.hurt((FloorMob)one, 0.6F);
      }
   }

   /** Whether an inner petal stands between this place and the heart. */
   Petal shelter(double x, double z) {
      double far = Math.hypot(x, z);
      for (Petal petal : this.petals) {
         if (petal.prop.state() > CRACKED) {
            continue;
         }
         double l = Math.hypot(petal.x, petal.z), along = (x * petal.x + z * petal.z) / l, across = Math.abs(x * petal.z - z * petal.x) / l;
         if (across < 2.0 && along > l - 0.3 && far < l + 9) {
            return petal;
         }
      }
      return null;
   }

   private void flare() {
      if (this.flare < 0) {
         return;
      }
      int t = this.flare++;
      ServerLevel level = this.stage.level;
      if (t == 0) {
         // there is always somewhere to stand
         int left = (int)this.petals.stream().filter(p -> p.prop.state() <= CRACKED).count();
         for (Petal petal : this.petals) {
            petal.used = false;
            if (petal.prop.state() == SHATTERED && left < 3) {
               petal.prop.state(GROWS);
               petal.at = GONE;
               left++;
            }
         }
         this.core.state(DRAWS);
         this.stage.sound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 0, 1, 0, 5.0F, 0.5F);
      }
      if (t < DRAW + FLARE && t % 5 == 0) {
         for (Petal petal : this.petals) {
            if (petal.prop.state() == SHATTERED) {
               continue;
            }
            double l = Math.hypot(petal.x, petal.z), dx = petal.x / l, dz = petal.z / l;
            for (double s = 0.8; s < 8.4; s += 0.8) {
               for (int k = -1; k <= 1; k += 2) {
                  Vec3 at = this.stage.world(petal.x + dx * s - dz * 1.8 * k, 0.15, petal.z + dz * s + dx * 1.8 * k);
                  dust(level, at.x, at.y, at.z, LEAF, 1.5F);
               }
            }
         }
         Vec3 at = this.stage.world(0, 0.15, 0);
         DeepBoss.circle(level, at.x, at.y, at.z, 25, BLUE, 90);
         if (t < DRAW) {
            DeepBoss.circle(level, at.x, at.y, at.z, 3 + 22.0 * t / DRAW, BLUE, 40);
            for (int i = 0; i < 12; i++) {
               double a = level.random.nextDouble() * Math.PI * 2, r = 5 + 14 * level.random.nextDouble();
               Vec3 from = this.stage.world(Math.sin(a) * r, 0.5 + 2 * level.random.nextDouble(), Math.cos(a) * r);
               level.sendParticles(ParticleTypes.FLAME, from.x, from.y, from.z, 0, (at.x - from.x) * 0.05, 0.02, (at.z - from.z) * 0.05, 1);
            }
         }
      }
      if (t == DRAW) {
         this.core.state(FLARES);
         this.stage.sound(SoundEvents.GENERIC_EXPLODE.value(), 0, 1, 0, 5.0F, 0.5F);
         this.stage.sound(SoundEvents.BLAZE_SHOOT, 0, 1, 0, 5.0F, 0.4F);
      }
      if (t >= DRAW && t < DRAW + FLARE) {
         int k = t - DRAW;
         for (int i = 0; i < 26; i++) {
            double a = level.random.nextDouble() * Math.PI * 2;
            Vec3 at = this.stage.world(Math.sin(a) * 2, 0.4 + 2.4 * level.random.nextDouble(), Math.cos(a) * 2);
            level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 0, Math.sin(a), 0.02, Math.cos(a), 1.1);
         }
         for (ServerPlayer hunter : this.stage.hunters()) {
            double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
            if (Math.hypot(x, z) > GateB8Place.HEART || this.stage.y(hunter.getY()) < -2) {
               continue;
            }
            Petal over = this.shelter(x, z);
            if (over != null) {
               over.used = true;
            } else if (k % 9 == 0) {
               this.stage.hurt(hunter, 0.075F);
               hunter.igniteForTicks(30);
            }
         }
      }
      if (t == DRAW + FLARE) {
         this.core.state(RESTS);
         for (Petal petal : this.petals) {
            if (petal.used) {
               // what sheltered somebody has paid for it
               if (petal.prop.state() == WHOLE) {
                  this.crack(petal);
               } else if (petal.prop.state() == CRACKED) {
                  this.shatter(petal, null);
               }
            }
         }
         this.flare = -1;
      }
   }

   // ---------------------------------------------------------------- its part in the fight

   void phase(int phase) {
      this.phase = phase;
      this.next = this.stage.age + 110;
      this.seeds = 0;
   }

   /** The Lord calls for it. */
   void hurry() {
      if (this.flare < 0) {
         this.next = Math.min(this.next, this.stage.age + 12);
      }
   }

   private void joins() {
      Mob lord = this.stage.lord();
      if (lord == null || !lord.isAlive()) {
         return;
      }
      int now = this.stage.age;
      if (this.next == 0) {
         this.next = now + 170;
      }
      boolean in = this.stage.hunters().stream().anyMatch(p -> this.stage.y(p.getY()) > -2 && Math.hypot(this.stage.x(p.getX()), this.stage.z(p.getZ())) < 25);
      if (in && now >= this.next && this.flare < 0) {
         this.flare = 0;
         this.next = now + (this.phase >= 2 ? 330 : 430);
      }
      if (this.phase >= 2 && this.seeds == 0 && this.flare < 0) {
         // once: two bulbs come up
         this.seeds = 1;
         GateB8.seeds(this.stage, this.stage.count(2));
      }
   }

   /** The pack's wyvern counts its bite from 1 to 11 under {@code ActionTick}: the ring is drawn from its first tick, and the count held a moment. */
   private void guest() {
      Mob lord = this.stage.lord();
      if (lord == null || lord instanceof GateLord || !lord.isAlive()) {
         return;
      }
      var data = lord.getPersistentData();
      double now = data.contains("ActionTick") ? data.getDouble("ActionTick") : 0;
      if (now <= 0 || now > 11) {
         this.held = 0;
         return;
      }
      if ((int)now % 3 == 1) {
         double a = Math.toRadians(lord.getYRot()), ahead = lord.getBbWidth() * 1.1;
         DeepBoss.circle(this.stage.level, lord.getX() - Math.sin(a) * ahead, lord.getY() + 0.15, lord.getZ() + Math.cos(a) * ahead, 3.4, BLUE, 30);
      }
      if (now >= 4 && this.held < 8) {
         this.held++;
         data.putDouble("ActionTick", 4);
      }
   }

   // ---------------------------------------------------------------- light on the ground

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.4; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, side == 0 ? WHITE : BLUE, side == 0 ? 0.8F : 1.5F);
         }
      }
   }

   void tick() {
      if (this.stage.won) {
         return;
      }
      for (Petal petal : this.petals) {
         int state = petal.prop.state();
         if (state >= SHATTERED) {
            petal.at++;
            if (state == SHATTERED && petal.at >= GONE) {
               petal.prop.state(GROWS);
               this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, petal.x, 1, petal.z, 2.0F, 0.5F);
            } else if (state == GROWS && petal.at >= GONE + GROW) {
               petal.prop.state(WHOLE);
               petal.at = 0;
            }
         }
      }
      this.flare();
      this.guest();
      this.joins();
   }
}
