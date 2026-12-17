package com.sololeveling;

import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * What a gate is made of when it generates (RAIDS.md, "Gates", locked 2026-12-17): an environment with its own creatures
 * and Gate Lord, a clear condition, and from rank D a twist. Rank limits the roll: E is always a purge with no twist.
 *
 * <p>Built now: the four first environments (placeholder names), purge as the only clear condition, and the twist roll
 * as data. Not built: the other clear conditions (hunt, hold, descent, hoard) and what each twist does in play. The
 * names here are placeholders; the owner has not chosen final ones.
 */
public final class GateRoll {
   /** Chance that a gate from rank D up carries a twist. */
   public static final float TWIST_CHANCE = 1.0F / 3.0F;

   private GateRoll() {
   }

   /** The four first environments. Each has a Gate Lord and its own creatures. */
   public enum Environment {
      BARROW("barrow", EntityType.HUSK, List.of(EntityType.ZOMBIE, EntityType.HUSK, EntityType.SKELETON)),
      FORGE_DEEP("forge_deep", EntityType.BLAZE, List.of(EntityType.BLAZE, EntityType.WITHER_SKELETON, EntityType.PIGLIN_BRUTE)),
      FROZEN_REACH("frozen_reach", EntityType.STRAY, List.of(EntityType.STRAY, EntityType.ZOMBIE, EntityType.SKELETON)),
      HIVE("hive", EntityType.SPIDER, List.of(EntityType.CAVE_SPIDER, EntityType.SPIDER, EntityType.ENDERMITE));

      public final String key;
      public final EntityType<?> lord;
      public final List<EntityType<? extends Mob>> pool;

      Environment(String key, EntityType<?> lord, List<EntityType<? extends Mob>> pool) {
         this.key = key;
         this.lord = lord;
         this.pool = pool;
      }
   }

   /** How a gate is cleared. Only purge is built: clear the rooms, then the Lord. */
   public enum Clear {
      PURGE
   }

   /** Twists from rank D. Listed so the roll and the panel can name them; their effects are not built yet. */
   public enum Twist {
      NONE, DARKNESS, NO_NATURAL_HEALING, BURST_ON_DEATH, DOUBLE_ELITES, TIME_LIMIT
   }

   public record Roll(Environment environment, Clear clear, Twist twist) {
   }

   /** Rolls a gate's content for its rank. E is always a purge with no twist. */
   public static Roll roll(Rank rank, RandomSource random) {
      Environment environment = Environment.values()[random.nextInt(Environment.values().length)];
      Twist twist = Twist.NONE;
      if (rank.ordinal() >= Rank.D.ordinal() && random.nextFloat() < TWIST_CHANCE) {
         Twist[] twists = Twist.values();
         twist = twists[1 + random.nextInt(twists.length - 1)];
      }
      return new Roll(environment, Clear.PURGE, twist);
   }
}
