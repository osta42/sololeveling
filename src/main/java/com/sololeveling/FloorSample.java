package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The smallest whole floor there can be, for floor sessions to read and for the self-test to prove the base with. Never in
 * a real game: it stands on floor 19 only with -Dsololeveling.samplefloor=true, and only until floor 19 has its own class.
 */
public final class FloorSample extends FloorPlan {
   private static DeferredHolder<EntityType<?>, EntityType<Watcher>> watcher;

   public FloorSample() {
      super(19);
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
      return new BlockPos(0, 0, -10);
   }

   @Override
   protected void build(FloorCanvas c) {
      c.fill(-16, -1, -26, 16, -1, 26, Sculpt.DTILE);
      c.fill(-2, -1, -26, 2, -1, 26, Sculpt.RED);
      for (int y = 0; y < 15; y++) {
         c.fill(-16, y, -26, -16, y, 26, Sculpt.TUFF);
         c.fill(16, y, -26, 16, y, 26, Sculpt.TUFF);
         c.fill(-16, y, -26, 16, y, -26, Sculpt.DEEP);
         c.fill(-16, y, 26, 16, y, 26, Sculpt.DEEP);
      }
      c.fill(-16, 15, -26, 16, 15, 26, Sculpt.DEEP);
      for (int z = -20; z <= 20; z += 8) {
         c.set(-12, 0, z, Blocks.IRON_BARS);
         c.set(-12, 0, z + 1, Blocks.IRON_BARS);
         c.set(-15, 5, z, Sculpt.CANDLE);
         c.set(15, 5, z, Sculpt.CANDLE);
      }
   }

   @Override
   public List<String> shapes() {
      return List.of("watcher", "bell");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      switch (name) {
         case "watcher" -> {
            // units of 1/16 block, its feet at 0 and its face to the south
            s.bone("body", "root", Sculpt.v(0, 14, 0));
            s.box(-5, 14, -3, 5, 28, 3, Sculpt.COAT);
            s.bone("head", "body", Sculpt.v(0, 28, 0));
            s.box(-4, 28, -4, 4, 36, 4, Sculpt.BONE);
            s.box(-3, 31, 4, -1, 33, 4.4, Sculpt.EYE);
            s.box(1, 31, 4, 3, 33, 4.4, Sculpt.EYE);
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
      return List.of(new View("lift", 0, 0.5, 20, 180, -4), new View("slap", 0, 0.5, 10, 180, -4, 14, "sample", Watcher.SLAP), new View("bell", 6, 0.5, 4, 180, 12));
   }

   @Override
   protected void register() {
      watcher = FloorMob.type(19, "sample", Watcher::new, 0.8F, 2.3F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(watcher.get(), FloorMob.stats(1.0, 1.0, 0.26).build());
   }

   @Override
   public int enemies() {
      return 4;
   }

   @Override
   protected void begin(FloorStage stage) {
      // struck or used, it rings and wakes the second group
      stage.prop("bell", 6, 0, 0, 0, 0, 1.2F, 1.6F, (bell, hunter) -> {
         bell.state(bell.state() + 1);
         stage.sound(SoundEvents.BELL_BLOCK, 6, 1, 0, 2.0F, 0.8F);
         stage.wake(2);
      });
      stage.add(1, watcher.get(), -4, 0, 4, 0);
      stage.add(1, watcher.get(), 4, 0, 2, 0);
      stage.add(2, watcher.get(), 0, 0, -12, 0);
      // one more comes when the first two are down
      stage.owe(1);
   }

   @Override
   protected void tick(FloorStage stage) {
      if (stage.memory.get("more") == null && stage.down(1)) {
         stage.memory.put("more", 1);
         stage.after(10, () -> {
            stage.add(0, watcher.get(), 0, 0, -20, 0);
            stage.paid();
         });
      }
   }

   public static final class Watcher extends FloorMob {
      private static final int SLAP = FIRST;

      public Watcher(EntityType<? extends Watcher> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "watcher";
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
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1.2, this.getZ(), 1, 0, 0, 0, 0);
         }
         if (this.age >= 24) {
            this.done(16);
         }
      }
   }
}
