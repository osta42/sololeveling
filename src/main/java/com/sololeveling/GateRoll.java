package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * What a sealed gate is made of, rolled when the gate generates (RAIDS.md, "Gates", locked 2026-12-17; owner's quiz
 * 2026-12-18): an environment with its own creatures and Gate Lord, a clear condition and, from rank D, a twist.
 * Rank limits the roll: E is always a purge with no twist; purge stays the most common; hold never carries the time
 * limit (it has its own clock). The names are placeholders the owner may rename.
 */
public final class GateRoll {
   /** Chance of a twist, by rank (E none, A and S always). */
   static final float[] TWIST_CHANCE = {0.0F, 1.0F / 3.0F, 0.5F, 2.0F / 3.0F, 1.0F, 1.0F};
   /** Chance that a gate is red: its Lord carries an affix and its chest is one tier richer. */
   public static final float RED_CHANCE = 0.05F;

   private GateRoll() {
   }

   /** The four first environments (locked 2026-12-17). Each has its own creatures and its own Lord. */
   public enum Environment {
      BARROW("barrow", 0xFF9FB5A0, List.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.HUSK), List.of(EntityType.WITHER_SKELETON, EntityType.BOGGED)),
      FORGE_DEEP("forge_deep", 0xFFFF7A2E, List.of(EntityType.BLAZE, EntityType.MAGMA_CUBE, EntityType.ZOMBIFIED_PIGLIN), List.of(EntityType.WITHER_SKELETON, EntityType.PIGLIN_BRUTE)),
      FROZEN_REACH("frozen_reach", 0xFF8FD8FF, List.of(EntityType.STRAY, EntityType.SKELETON, EntityType.ZOMBIE), List.of(EntityType.STRAY, EntityType.VINDICATOR)),
      HIVE("hive", 0xFFE0B040, List.of(EntityType.SPIDER, EntityType.CAVE_SPIDER, EntityType.SILVERFISH), List.of(EntityType.SPIDER, EntityType.CAVE_SPIDER));

      public final String key;
      public final int color;
      /** The creatures of its rooms. */
      public final List<EntityType<? extends Mob>> pool;
      /** What its elites are made of. */
      public final List<EntityType<? extends Mob>> elites;

      Environment(String key, int color, List<EntityType<? extends Mob>> pool, List<EntityType<? extends Mob>> elites) {
         this.key = key;
         this.color = color;
         this.pool = pool;
         this.elites = elites;
      }

      public static Environment at(int ordinal) {
         Environment[] all = values();
         return all[Math.floorMod(ordinal, all.length)];
      }
   }

   /** How a gate is cleared (owner's quiz 2026-12-18: purge, hunt and hold first; descent and hoard later). */
   public enum Clear {
      /** Clear the rooms; the seal on the Lord's hall breaks; kill the Lord. */
      PURGE,
      /** The Lord is loose from the start and stalks the party; kill it. */
      HUNT,
      /** Defend the rift anchor against waves; then the Lord comes for it. */
      HOLD;

      public static Clear at(int ordinal) {
         Clear[] all = values();
         return all[Math.floorMod(ordinal, all.length)];
      }
   }

   /** Twists, from rank D. Each rank adds to what the one below can roll. */
   public enum Twist {
      NONE(0), DARKNESS(1), DOUBLE_ELITES(1), NO_NATURAL_HEALING(2), TIME_LIMIT(2), BURST_ON_DEATH(3);

      /** The lowest rank (ordinal) that can roll it. */
      public final int from;

      Twist(int from) {
         this.from = from;
      }

      public static Twist at(int ordinal) {
         Twist[] all = values();
         return all[Math.floorMod(ordinal, all.length)];
      }
   }

   /**
    * A gate's roll. {@code world} is one of the 48 places ({@link GatePlan#index}), or 0 for the four first environments:
    * all gates found before 2026-12-26. The environment stays as what stands in if that place is not in the game.
    */
   public record Roll(Environment environment, Clear clear, Twist twist, boolean red, int world, int arrangement) {
      /** The bits {@link #pack} uses. */
      public static final int BITS = 18;

      public Roll(Environment environment, Clear clear, Twist twist, boolean red) {
         this(environment, clear, twist, red, 0, 0);
      }

      /** The same roll in one of the 48 places. */
      public Roll in(int world, int arrangement) {
         return new Roll(this.environment, this.clear, this.twist, this.red, world, arrangement);
      }

      /** Its place, or null for one of the four environments. */
      public GatePlan plan() {
         return GatePlan.at(this.world);
      }

      public net.minecraft.network.chat.Component place() {
         GatePlan plan = this.plan();
         return plan != null ? plan.title() : net.minecraft.network.chat.Component.translatable("sgate.solo_leveling.env." + this.environment.key);
      }

      public net.minecraft.network.chat.Component lord() {
         GatePlan plan = this.plan();
         return plan != null ? plan.lordTitle() : GateLords.Lord.of(this.environment).title();
      }

      public int lordColor() {
         GatePlan plan = this.plan();
         return plan != null ? plan.color : GateLords.Lord.of(this.environment).color;
      }

      public int phases(Rank rank) {
         GatePlan plan = this.plan();
         return plan != null ? plan.phases(this.red) : GateLords.phases(rank, this.red);
      }

      /** The roll in one int, for saving and for the entrance panel. */
      public int pack() {
         return this.environment.ordinal() | this.clear.ordinal() << 3 | this.twist.ordinal() << 6 | (this.red ? 1 : 0) << 10 | (this.world & 63) << 11
            | (this.arrangement & 1) << 17;
      }

      public static Roll unpack(int packed) {
         return new Roll(Environment.at(packed & 7), Clear.at(packed >> 3 & 7), Twist.at(packed >> 6 & 15), (packed >> 10 & 1) == 1, packed >> 11 & 63, packed >> 17 & 1);
      }
   }

   /** With fewer places than this of its own, a rank still rolls the four environments too. */
   static final int ENOUGH = 4;

   /**
    * One of the 48 places for a new gate of this rank, or 0 for an environment. {@code near} are the places of the gates of
    * its rank, nearest first: none of the nearest seven is taken again while another is free.
    */
   static int world(Rank rank, List<Integer> near, RandomSource random) {
      List<Integer> free = new ArrayList<>(GatePlan.of(rank).stream().map(p -> p.index).toList());
      if (free.isEmpty() || free.size() < ENOUGH && random.nextInt(ENOUGH) >= free.size()) {
         return 0;
      }
      for (int other : near.subList(0, Math.min(GatePlan.EACH - 1, near.size()))) {
         if (free.size() == 1) {
            break;
         }
         free.remove((Integer)other);
      }
      return free.get(random.nextInt(free.size()));
   }

   /** The clear conditions a gate of this rank can have. */
   public static List<Clear> clears(Rank rank) {
      return switch (rank) {
         case E -> List.of(Clear.PURGE);
         case D -> List.of(Clear.PURGE, Clear.HUNT);
         default -> List.of(Clear.PURGE, Clear.HUNT, Clear.HOLD);
      };
   }

   /** The twists a gate of this rank and clear can have (NONE not included). */
   public static List<Twist> twists(Rank rank, Clear clear) {
      List<Twist> out = new ArrayList<>();
      for (Twist twist : Twist.values()) {
         if (twist != Twist.NONE && twist.from <= rank.ordinal() && !(clear == Clear.HOLD && twist == Twist.TIME_LIMIT)) {
            out.add(twist);
         }
      }
      return out;
   }

   /** Rolls a gate's content for its rank. Purge weighs three, hunt and hold one each. */
   public static Roll roll(Rank rank, RandomSource random) {
      Environment environment = Environment.values()[random.nextInt(Environment.values().length)];
      List<Clear> clears = clears(rank);
      int weight = 3 + clears.size() - 1;
      int pick = random.nextInt(weight);
      Clear clear = pick < 3 ? Clear.PURGE : clears.get(pick - 2);
      Twist twist = Twist.NONE;
      List<Twist> twists = twists(rank, clear);
      if (!twists.isEmpty() && random.nextFloat() < TWIST_CHANCE[rank.ordinal()]) {
         twist = twists.get(random.nextInt(twists.size()));
      }
      boolean red = rank != Rank.E && random.nextFloat() < RED_CHANCE;
      return new Roll(environment, clear, twist, red);
   }
}
