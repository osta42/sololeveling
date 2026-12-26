package com.sololeveling;

import com.sololeveling.CitadelMoveShared.Back;
import com.sololeveling.CitadelMoveShared.Blink;
import com.sololeveling.CitadelMoveShared.Boulder;
import com.sololeveling.CitadelMoveShared.Grab;
import com.sololeveling.CitadelMoveShared.Leap;
import com.sololeveling.CitadelMoveShared.Lunge;
import com.sololeveling.CitadelMoveShared.Rain;
import com.sololeveling.CitadelMoveShared.Rings;
import com.sololeveling.CitadelMoveShared.Style;
import com.sololeveling.CitadelMoveShared.Volley;
import com.sololeveling.CitadelMoveShared.Wave;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The six fights of the Citadel (nine creatures: the Gate Warden is one of four, by the road the hunter came). Each has, besides
 * its own mod's attacks, something for whoever stands back, an answer to whoever stays behind it, and a wide blow with rings.
 */
final class CitadelBossMoves {
   private static final Style WROUGHT = new Style(0xC8CCD4, Wounds.Kind.DENT, SoundEvents.ANVIL_USE, SoundEvents.ANVIL_LAND, ParticleTypes.ELECTRIC_SPARK, Blocks.IRON_BLOCK.defaultBlockState());
   private static final Style FROST = new Style(0x90D8FF, Wounds.Kind.FROST, SoundEvents.RAVAGER_ROAR, SoundEvents.GLASS_BREAK, ParticleTypes.SNOWFLAKE, Blocks.PACKED_ICE.defaultBlockState());
   private static final Style FIRE = new Style(0xFF7020, Wounds.Kind.BURN, SoundEvents.BLAZE_AMBIENT, SoundEvents.FIRECHARGE_USE, ParticleTypes.FLAME, Blocks.MAGMA_BLOCK.defaultBlockState());
   private static final Style THORN = new Style(0x40B030, Wounds.Kind.VENOM, SoundEvents.CHORUS_FLOWER_GROW, SoundEvents.AZALEA_LEAVES_BREAK, ParticleTypes.CHERRY_LEAVES, Blocks.POINTED_DRIPSTONE.defaultBlockState());
   private static final Style PALADIN = new Style(0x70C8D8, Wounds.Kind.ROT, SoundEvents.VEX_CHARGE, SoundEvents.MACE_SMASH_GROUND_HEAVY, ParticleTypes.SOUL_FIRE_FLAME, Blocks.SOUL_SOIL.defaultBlockState());
   private static final Style GRAVE = new Style(0x7A8A30, Wounds.Kind.ROT, SoundEvents.RAVAGER_ROAR, SoundEvents.MACE_SMASH_GROUND_HEAVY, ParticleTypes.SCULK_SOUL, Blocks.COBBLED_DEEPSLATE.defaultBlockState());
   private static final Style SHARDS = new Style(0xB060E8, Wounds.Kind.BLEED, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundEvents.AMETHYST_CLUSTER_BREAK, ParticleTypes.WITCH, Blocks.AMETHYST_CLUSTER.defaultBlockState());
   private static final Style WITHERED = new Style(0x705080, Wounds.Kind.ROT, SoundEvents.WITHER_AMBIENT, SoundEvents.WITHER_BREAK_BLOCK, ParticleTypes.LARGE_SMOKE, Blocks.BLACKSTONE.defaultBlockState());
   private static final Style CURSED = new Style(0x40E0B0, Wounds.Kind.ROT, SoundEvents.EVOKER_PREPARE_ATTACK, SoundEvents.TRIDENT_HIT_GROUND, ParticleTypes.SOUL_FIRE_FLAME, Blocks.SOUL_SAND.defaultBlockState());

   private CitadelBossMoves() {
   }

   private abstract static class Boss implements MobJobs.Job {
      private final Style style;

      Boss(Style style) {
         this.style = style;
      }

      /** For whoever stands back, at least eight blocks off. */
      abstract MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away);

      abstract MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away);

      @Override
      public final MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
         if (CitadelMoveKit.occupied(mob)) {
            return null;
         }
         ServerPlayer pest = CitadelMoveKit.pestered(mob) ? CitadelMoveKit.behind(mob, level) : null;
         if (pest != null) {
            return new Back(mob, pest, this.style);
         }
         ServerPlayer back = CitadelMoveKit.far(mob, 8.0);
         MobJobs.Act act = back != null && mob.getRandom().nextFloat() < 0.65F ? this.far(mob, back, level, CitadelMoveKit.flat(mob, back)) : null;
         if (act == null && mob.hasLineOfSight(target)) {
            double away = CitadelMoveKit.flat(mob, target);
            act = away < 9.0 ? this.near(mob, target, level, away) : this.far(mob, target, level, away);
         }
         return act;
      }

      @Override
      public final void roam(Mob mob, ServerPlayer target, ServerLevel level) {
         CitadelMoveKit.watchBack(mob, level);
      }

      @Override
      public final int rest(Mob mob) {
         return 60 + mob.getRandom().nextInt(50);
      }
   }

   private static boolean close(Mob mob, double away) {
      return away < mob.getBbWidth() * 0.5 + 4.0;
   }

   /** Slow and rooted in his armour: the floor does his walking for him. */
   static final MobJobs.Job WROUGHTNAUT = new Boss(WROUGHT) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return new Wave(mob, prey, WROUGHT, 1.0F, 9, true);
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return new Rings(mob, prey, WROUGHT, 4.2, 2, 1.3F);
      }
   };

   static final MobJobs.Job FROSTMAW = new Boss(FROST) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return new Boulder(mob, prey, FROST, Blocks.PACKED_ICE.defaultBlockState(), 1.7F, 1.1F, 2.6, 3);
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> close(mob, away) && Holds.can(prey) ? new Grab(mob, prey, FROST, 9.0) : null, () -> new Rings(mob, prey, FROST, 4.8, 2, 1.2F));
      }
   };

   static final MobJobs.Job IGNIS = new Boss(FIRE) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> new Rain(mob, prey, FIRE, null, 4, 12, 2.2, 1.0F),
            () -> mob.onGround() && away < 15.0 ? new Leap(mob, prey, FIRE, 22, 4.0, 1.3F, 7.0, at -> level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.4, at.z, 30, 2.0, 0.2, 2.0, 0.0)) : null);
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return new Rings(mob, prey, FIRE, 4.2, 3, 1.2F);
      }
   };

   /** It cannot walk, so nothing here moves it. */
   static final MobJobs.Job VOID_BLOSSOM = new Boss(THORN) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> new Rain(mob, prey, THORN, null, 5, 11, 1.9, 0.9F), () -> new Wave(mob, prey, THORN, 1.0F, 8, true));
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return new Rings(mob, prey, THORN, 4.6, 3, 1.1F);
      }
   };

   static final MobJobs.Job PALADIN_JOB = new Boss(PALADIN) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> new Rain(mob, prey, PALADIN, new ItemStack(Items.IRON_SWORD), 4, 12, 2.1, 1.0F),
            () -> new Lunge(mob, prey, PALADIN, 20, 15.0, 0.95, 1.15F, 7.0));
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return new Rings(mob, prey, PALADIN, 4.2, 2, 1.3F);
      }
   };

   static final MobJobs.Job APTRGANGR = new Boss(GRAVE) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> new Boulder(mob, prey, GRAVE, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 1.9F, 1.3F, 3.0, 2), () -> new Wave(mob, prey, GRAVE, 1.0F, 8, false));
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> close(mob, away) && Holds.can(prey) ? new Grab(mob, prey, GRAVE, 9.0) : null, () -> new Rings(mob, prey, GRAVE, 4.6, 2, 1.3F));
      }
   };

   static final MobJobs.Job APOSTLE = new Boss(SHARDS) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> new Volley(mob, prey, SHARDS, new ItemStack(Items.AMETHYST_SHARD), 1.2F, 7, 9.0, 1.0, 0.01, 40.0F, 20, 2), () -> {
            Vec3 there = Blink.place(mob, prey);
            return there == null ? null : new Blink(mob, prey, SHARDS, there);
         });
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return new Rings(mob, prey, SHARDS, 3.8, 2, 1.2F);
      }
   };

   static final MobJobs.Job ABOMINATION = new Boss(WITHERED) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> new Boulder(mob, prey, WITHERED, Blocks.BLACKSTONE.defaultBlockState(), 1.6F, 1.1F, 2.6, 2),
            () -> mob.onGround() && away < 15.0 ? new Leap(mob, prey, WITHERED, 24, 4.0, 1.3F, 8.0, null) : null);
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return new Rings(mob, prey, WITHERED, 4.6, 3, 1.3F);
      }
   };

   static final MobJobs.Job MALEDICTUS = new Boss(CURSED) {
      @Override
      MobJobs.Act far(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> new Rain(mob, prey, CURSED, new ItemStack(Items.TRIDENT), 5, 10, 2.1, 1.0F),
            () -> mob.onGround() && away < 15.0 ? new Leap(mob, prey, CURSED, 18, 3.8, 1.3F, 7.0, null) : null, () -> new Wave(mob, prey, CURSED, 1.0F, 8, true));
      }

      @Override
      MobJobs.Act near(Mob mob, ServerPlayer prey, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> close(mob, away) && Holds.can(prey) ? new Grab(mob, prey, CURSED, 9.0) : null, () -> new Rings(mob, prey, CURSED, 4.2, 3, 1.3F));
      }
   };
}
