package com.sololeveling;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** What runs over the bar beside the creatures: the waves, and what grows from the King's spat (docs/gates/d7-low-tide-court.md, section 8). */
final class GateD7Fight {
   private static final Map<GateStage, GateD7Fight> ALL = new WeakHashMap<>();
   static final int GROWS = 240, MOST = 14;
   static final double SHARP = 1.05;

   private static final class Wave {
      boolean west;
      int wait, age;
   }

   private static final class Cone {
      FloorProp prop;
      double x, z;
      int left = GROWS;
   }

   private final java.lang.ref.WeakReference<GateStage> stage;
   private final List<Wave> waves = new ArrayList<>();
   private final List<Cone> cones = new ArrayList<>();

   /** The King's anchor while it is out of his hand. */
   FloorProp anchor;

   private GateD7Fight(GateStage stage) {
      this.stage = new java.lang.ref.WeakReference<>(stage);
   }

   static GateD7Fight of(GateStage stage) {
      return ALL.computeIfAbsent(stage, GateD7Fight::new);
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   /** A wave runs over the bar after this many ticks, from the north or from the west. */
   void send(boolean west, int wait) {
      Wave wave = new Wave();
      wave.west = west;
      wave.wait = wait;
      this.waves.add(wave);
   }

   /** Something sharp grows here, unless it is too close to another or off the bar. */
   void cone(GateD7King king, double x, double z) {
      GateStage stage = this.stage.get();
      if (stage == null || stage.won || GateD7Tide.inside(x, z) < 1.5 || this.cones.size() >= MOST) {
         return;
      }
      for (Cone one : this.cones) {
         if (Math.hypot(one.x - x, one.z - z) < 1.4) {
            return;
         }
      }
      Cone cone = new Cone();
      cone.x = x;
      cone.z = z;
      cone.prop = stage.prop("cone", x, 0, z, (float)(x * 97 % 360), 0, 1.3F, 1.0F, (prop, hunter) -> this.broken(cone));
      this.cones.add(cone);
      stage.sound(SoundEvents.POINTED_DRIPSTONE_LAND, x, 0, z, 1.0F, 0.7F);
   }

   private void broken(Cone cone) {
      GateStage stage = this.stage.get();
      if (stage == null || cone.left <= 6) {
         return;
      }
      cone.left = 6;
      cone.prop.state(1);
      stage.sound(SoundEvents.TURTLE_EGG_BREAK, cone.x, 0, cone.z, 1.4F, 0.6F);
      Vec3 at = stage.world(cone.x, 0.4, cone.z);
      stage.level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 14, 0.3, 0.3, 0.3, 0.2);
   }

   private GateD7King king(GateStage stage) {
      return stage.lord() instanceof GateD7King king && king.isAlive() ? king : null;
   }

   void tick() {
      GateStage stage = this.stage.get();
      if (stage == null) {
         return;
      }
      GateD7King king = this.king(stage);
      if (king == null || stage.won) {
         this.waves.clear();
         if (this.anchor != null) {
            this.anchor.discard();
            this.anchor = null;
         }
         for (Cone cone : this.cones) {
            cone.prop.discard();
         }
         this.cones.clear();
         return;
      }
      for (Iterator<Wave> it = this.waves.iterator(); it.hasNext();) {
         Wave wave = it.next();
         if (wave.wait > 0) {
            if (--wave.wait == 0) {
               stage.prop("wave", 0, 0, 0, 0, stage.arrangement | (wave.west ? 2 : 0)).passing(GateD7Tide.CROSSES + 4);
               stage.sound(SoundEvents.ELYTRA_FLYING, wave.west ? -30 : 0, 1, wave.west ? -4 : -34, 1.0F, 0.6F);
            }
            continue;
         }
         this.run(stage, king, wave);
         if (++wave.age > GateD7Tide.CROSSES) {
            it.remove();
         }
      }
      for (Iterator<Cone> it = this.cones.iterator(); it.hasNext();) {
         Cone cone = it.next();
         if (--cone.left <= 0) {
            cone.prop.discard();
            it.remove();
         } else if (cone.left == 10) {
            cone.prop.state(1);
         } else if (cone.left > 10 && cone.left % 12 == 0) {
            for (ServerPlayer hunter : stage.hunters()) {
               if (Math.hypot(stage.x(hunter.getX()) - cone.x, stage.z(hunter.getZ()) - cone.z) < SHARP && stage.y(hunter.getY()) < 1.2 && king.burnt(hunter, 0.2F) && cone.left % 24 == 0) {
                  Wounds.add(hunter, Wounds.Kind.BLEED, king, 1);
               }
            }
         }
      }
   }

   private void run(GateStage stage, GateD7King king, Wave wave) {
      double was = GateD7Tide.front(wave.age), now = GateD7Tide.front(wave.age + 1);
      if (wave.age % 12 == 0) {
         stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, wave.west ? now : 0, 0, wave.west ? -8 : now, 1.6F, 0.5F);
      }
      if (wave.age % 2 == 0) {
         for (int i = 0; i < 5; i++) {
            double across = -30 + 60 * stage.level.random.nextDouble(), x = wave.west ? now : across, z = wave.west ? across - 6 : now;
            if (GateD7Tide.inside(x, z) > 0) {
               Vec3 at = stage.world(x, 0.9, z);
               stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 4, 0.5, 0.2, 0.3, 0.1);
            }
         }
      }
      double kx = stage.x(king.getX()), kz = stage.z(king.getZ());
      for (ServerPlayer hunter : stage.hunters()) {
         double x = stage.x(hunter.getX()), z = stage.z(hunter.getZ()), on = wave.west ? x : z;
         if (on < was - 0.35 || on >= now + 0.35 || hunter.invulnerableTime > 10 || stage.y(hunter.getY()) > GateD7Tide.TALL || GateD7Tide.lee(stage.arrangement, x, z, wave.west, kx, kz)) {
            continue;
         }
         if (king.burnt(hunter, 0.9F)) {
            Fight.throwBack(hunter, hunter.getX() - (wave.west ? 4.0 : 0.0), hunter.getZ() - (wave.west ? 0.0 : 4.0), 6.0, 0.42);
         }
      }
   }
}
