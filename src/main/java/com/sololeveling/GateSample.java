package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The smallest whole gate there can be, for gate sessions to read and for the self-test to prove the base with. Never in a
 * real game: it stands in for e1 only with -Dsololeveling.samplefloor=true, and only until e1 has its own class.
 */
public final class GateSample extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<Keeper>> keeper;
   private static DeferredHolder<EntityType<?>, EntityType<Warden>> warden;

   public GateSample() {
      super("e1", 0xFFC860);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-16, -8, -26, 16, 16, 26);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 20);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -14);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, 6);
   }

   @Override
   public double lordReach() {
      return 14.0;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.TUFF_BRICKS, Blocks.TUFF, Blocks.CHISELED_TUFF_BRICKS);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WHITE_ASH;
   }

   @Override
   protected void build(FloorCanvas c, int arrangement) {
      c.fill(-16, -1, -26, 16, -1, 26, Sculpt.TUFF);
      c.fill(-2, -1, -26, 2, -1, 26, Sculpt.PALE);
      // the other arrangement stands its pillars on the other side
      int side = arrangement == 0 ? -1 : 1;
      for (int z = -20; z <= 12; z += 8) {
         c.fill(side * 8, 0, z, side * 9, 6, z + 1, Sculpt.DEEP);
         c.set(-side * 12, 4, z, Sculpt.CANDLE);
         c.set(-side * 12, 0, z, Blocks.TUFF_BRICK_WALL);
      }
   }

   @Override
   public List<String> shapes() {
      return List.of("keeper", "bell");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      switch (name) {
         case "keeper" -> {
            // units of 1/16 block, its feet at 0 and its face to the south
            s.bone("body", "root", Sculpt.v(0, 14, 0));
            s.box(-5, 14, -3, 5, 28, 3, Sculpt.COAT);
            s.bone("head", "body", Sculpt.v(0, 28, 0));
            s.box(-4, 28, -4, 4, 36, 4, Sculpt.BONE);
            for (int side = -1; side <= 1; side += 2) {
               s.bone(side < 0 ? "legL" : "legR", "root", Sculpt.v(side * 2.5, 14, 0));
               s.limb(Sculpt.v(side * 2.5, 14, 0), Sculpt.v(side * 2.5, 0, 0), 4, Sculpt.COAT);
               s.bone(side < 0 ? "armL" : "armR", "body", Sculpt.v(side * 7, 27, 0));
               s.limb(Sculpt.v(side * 7, 27, 0), Sculpt.v(side * 7, 13, 1), 3.4, Sculpt.BONE);
            }
         }
         case "bell" -> {
            s.bone("bell", "root", Sculpt.v(0, 20, 0));
            s.disc(Sculpt.v(0, 10, 0), Sculpt.v(0, 1, 0), 8, 2, 6, Sculpt.BRASS);
            s.disc(Sculpt.v(0, 14, 0), Sculpt.v(0, 1, 0), 6, 8, 6, Sculpt.BRASS);
         }
         default -> {
         }
      }
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.5, 20, 180, -4), new View("slap", 0, 0.5, 10, 180, -4, 14, "keeper", Keeper.SLAP));
   }

   @Override
   protected void register() {
      keeper = FloorMob.type("ge1", "keeper", Keeper::new, 0.8F, 2.3F);
      warden = FloorMob.type("ge1", "warden", Warden::new, 1.4F, 4.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(keeper.get(), FloorMob.stats(1.0, 1.0, 0.26).build());
      event.put(warden.get(), GateLord.lord(Rank.E, 1.6, 0.27).build());
   }

   @Override
   public int enemies() {
      return 4;
   }

   @Override
   public int areas() {
      return 1;
   }

   @Override
   protected void begin(GateStage stage) {
      // struck or used, it is the hidden thing
      stage.prop("bell", 12, 0, 16, 0, 0, 1.2F, 1.6F, (bell, hunter) -> {
         bell.state(bell.state() + 1);
         stage.sound(SoundEvents.BELL_BLOCK, 12, 1, 16, 2.0F, 0.8F);
         stage.find(hunter);
      });
      if (stage.clear != GateRoll.Clear.HOLD) {
         for (int i = 0; i < stage.count(4); i++) {
            stage.add(1, keeper.get(), -5 + i % 4 * 3, 0, 4 - i / 4 * 3, 0);
         }
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      for (int i = 0; i < stage.count(2 + wave); i++) {
         FloorMob one = stage.add(stage.waveGroup(), keeper.get(), -6 + i % 5 * 3, 0, -22 + i / 5 * 3, 0);
         if (one != null) {
            one.rouse();
         }
      }
   }

   @Override
   protected void lord(GateStage stage) {
      stage.lord(warden.get(), 0, 0, -20, 0);
   }

   @Override
   protected void ending(GateStage stage, int t) {
      if (t % 20 == 0) {
         stage.sound(SoundEvents.BELL_BLOCK, 0, 4, -14, 3.0F, 1.2F - t / 400.0F);
      }
   }

   public static final class Keeper extends FloorMob {
      static final int SLAP = FIRST;

      public Keeper(EntityType<? extends Keeper> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "keeper";
      }

      @Override
      protected double senses() {
         return 9.0;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 2.2, 1.0);
         if (this.gap <= 0 && distance < 2.8) {
            this.act(SLAP);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.age == 1) {
            this.sound(SoundEvents.VEX_CHARGE, 1.0F, 0.6F);
         }
         if (this.age == 13) {
            this.swing(2.8, 100.0F, 1.0F);
         }
         if (this.age >= 24) {
            this.done(16);
         }
      }
   }

   /** The smallest Lord: one blow that can be parried, one ring that cannot. */
   public static final class Warden extends GateLord {
      static final int BLOW = FIRST, RING = FIRST + 1;

      public Warden(EntityType<? extends Warden> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "keeper";
      }

      @Override
      public float scale() {
         return 1.8F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.2, 1.0);
         if (this.gap <= 0) {
            if (distance < 4.0) {
               this.act(BLOW);
            } else if (distance > 6.0) {
               this.act(RING);
            }
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         if (this.age == 1) {
            this.sound(SoundEvents.RAVAGER_ROAR, 1.2F, act == BLOW ? 1.2F : 0.7F);
            if (act == RING) {
               ServerPlayer hunter = this.nearest();
               if (hunter != null) {
                  this.mark(hunter.getX(), hunter.getY(), hunter.getZ(), 2.5, 20, 1.3F, 0xFFC860, null);
               }
            }
         }
         if (act == BLOW && this.age == 18) {
            this.swing(4.4, 120.0F, 1.0F);
         }
         if (this.age >= 40) {
            this.done(24);
         }
      }
   }
}
