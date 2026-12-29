package net.bettercombat.api;

import java.util.List;
import net.bettercombat.api.fx.ConditionalTrailAppearance;
import net.bettercombat.api.fx.ParticlePlacement;

/** Names and signatures only, to compile against; never in our jar. */
public final class WeaponAttributes {
   public WeaponAttributes(double attackRange, double rangeBonus, String pose, String offHandPose, Boolean twoHanded, String category, Attack[] attacks,
         ConditionalTrailAppearance trail) {
      throw new AssertionError();
   }

   public native double attackRange();

   public native double rangeBonus();

   public native String pose();

   public native String offHandPose();

   public native String category();

   public native boolean isTwoHanded();

   public native Attack[] attacks();

   public native ConditionalTrailAppearance trailAppearance();

   public enum Condition {
   }

   public enum HitBoxShape {
      FORWARD_BOX, VERTICAL_PLANE, HORIZONTAL_PLANE
   }

   public static final class Sound {
   }

   public static final class Attack {
      public Attack(Condition[] conditions, HitBoxShape hitbox, double damage, float movementSpeed, float range, double angle, double upswing, String animation,
            Sound swing, Sound impact, List<ParticlePlacement> trail) {
         throw new AssertionError();
      }

      public native Condition[] conditions();

      public native HitBoxShape hitbox();

      public native double damageMultiplier();

      public native float movementSpeedMultiplier();

      public native float rangeMultiplier();

      public native double angle();

      public native double upswing();

      public native String animation();

      public native Sound swingSound();

      public native Sound impactSound();

      public native List<ParticlePlacement> trailParticles();
   }
}
