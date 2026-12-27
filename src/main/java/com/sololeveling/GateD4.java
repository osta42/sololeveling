package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Gate d4, The Glass Dunes (docs/gates/d4-glass-dunes.md): a desert one storm struck to glass, and what lives under it. */
public final class GateD4 extends GatePlan {
   /** What the storm made of the sand: green, clear, in plates. Drawn by tools/GateD4Pictures. Laid by this gate only: no item, no recipe. */
   static DeferredBlock<TransparentBlock> glass;
   static DeferredHolder<EntityType<?>, EntityType<GateD4Fox>> fox;
   static DeferredHolder<EntityType<?>, EntityType<GateD4Skate>> skate;
   static DeferredHolder<EntityType<?>, EntityType<GateD4Oryx>> oryx;
   static DeferredHolder<EntityType<?>, EntityType<GateD4Vorrum>> vorrum;
   /** Where they stand, group by group, for arrangement 0: the other is the same from the other side. More than one hunter needs. */
   private static final double[][][] FOXES = {{{-3, 21}, {9, 23}, {1, 16}, {8, 17}, {11, 28}, {-5, 26}}, {{-8, 1}, {8, 0}, {-2, -4}, {3, -30}}},
      SKATES = {{{4, 11}, {2, 20}}, {{-11, -14}, {14, -9}, {5, -20}, {-16, -20}}}, ORYXES = {{{4, 14}}, {{1, -11}, {-5, -22}, {12, -24}, {-17, -9}}};

   public GateD4() {
      super("d4", 0x8CE0B4);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:green_stained_glass", 16, 32), GateSpoils.e("minecraft:chiseled_sandstone", 16, 32));
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-GateD4Place.SIDE, GateD4Place.LOW, GateD4Place.NORTH, GateD4Place.SIDE, GateD4Place.HIGH, GateD4Place.SOUTH);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 34);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, (int)GateD4Pan.MZ);
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   @Override
   public int fallBelow() {
      return -4;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return y > -0.5 && y < 3 && GateD4Pan.out(stage.arrangement, x, z) < 2.0;
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      // there is a hollow under it, and the glass is what the fight is about
      return false;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateD4Place.build(canvas, arrangement);
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return List.of(Blocks.SMOOTH_SANDSTONE, Blocks.WAXED_OXIDIZED_CUT_COPPER, glass.get());
   }

   @Override
   public ParticleOptions leak() {
      return new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
   }

   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      // a stem of sand turned to stone on each side, one tall and one broken
      int out = (int)Math.ceil(ring) + 1;
      for (int s = -1; s <= 1; s += 2) {
         BlockPos at = foot.offset(0, 0, s * out);
         for (int y = 0; y < (s < 0 ? 4 : 2); y++) {
            BlockPos one = at.above(y);
            if (!level.getBlockState(one).canBeReplaced() || y == 0 && level.getBlockState(at.below()).canBeReplaced()) {
               break;
            }
            level.setBlockAndUpdate(one, y == 0 ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : y == 3 ? Blocks.END_ROD.defaultBlockState() : Blocks.SANDSTONE_WALL.defaultBlockState());
         }
      }
   }

   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      // now and then a spark finds the way up its stem
      if (now % 70 < 5) {
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y - ring + (now % 70) * ring * 0.4, at.z - Math.ceil(ring) - 1, 6, 0.15, 0.2, 0.15, 0.05);
      }
   }

   // ---------------------------------------------------------------- shapes and pictures

   @Override
   protected void shape(String name, SculptProps s) {
      GateD4Shapes.carve(name, s);
   }

   @Override
   public List<String> shapes() {
      return GateD4Shapes.NAMES;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "hall" -> 250.0;
         case "strike" -> 90.0;
         default -> 40.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.2, 37, 180, -10), new View("pan", 2, 0.5, 11, 180, -12), new View("over", 24, 20, 26, 150, 24), new View("dark", -5, 0.5, 3, 145, 14), new View("back", 4, 0.5, -33, 8, -8),
         new View("kit", 10, 0.5, 27, 270, 2), new View("floor", 0, 0.5, -4, 200, 40), new View("bolt", 6, 0.5, -20, 160, -28),
         new View("pounce", 3, 0.5, 0, 180, 8, 10, "fox", GateD4Fox.POUNCE), new View("chime", 3, 0.5, 0, 180, 8, 14, "fox", GateD4Fox.CHIME), new View("skate", 3, 0.5, 0, 180, 8, 28, "skate", GateD4Skate.LEAP),
         new View("charge", 3, 0.5, 0, 180, 6, 16, "oryx", GateD4Oryx.CHARGE), new View("call", 3, 0.5, 0, 180, 0, 20, "oryx", GateD4Oryx.CALL),
         new View("vorrum", 0, 0.5, 2, 180, -4, 10, "vorrum", FloorMob.REST), new View("spade", 0, 0.5, 2, 180, 2, 16, "vorrum", GateD4Vorrum.SPADE), new View("beam", 0, 0.5, 2, 180, 0, 28, "vorrum", GateD4Vorrum.BEAM),
         new View("under", 0, 0.5, 2, 180, 14, 30, "vorrum", GateD4Vorrum.UNDER), new View("burst", 0, 0.5, 2, 180, -4, 26, "vorrum", GateD4Vorrum.BURST), new View("stuck", 0, 0.5, 2, 180, 4, 40, "vorrum", GateD4Vorrum.STUCK),
         new View("clap", 0, 0.5, 2, 180, 4, 36, "vorrum", GateD4Vorrum.CLAP));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      glass = Refinery.BLOCKS.register("gd4_glass", () -> new TransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.EMERALD).strength(0.6F).sound(SoundType.GLASS).noOcclusion().noLootTable()
         .isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)) {
      });
      fox = FloorMob.type("gd4", "fox", GateD4Fox::new, 0.9F, 1.4F);
      skate = FloorMob.type("gd4", "skate", GateD4Skate::new, 1.8F, 0.9F);
      oryx = FloorMob.type("gd4", "oryx", GateD4Oryx::new, 1.3F, 2.8F);
      vorrum = FloorMob.type("gd4", "vorrum", GateD4Vorrum::new, 3.0F, 3.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(fox.get(), FloorMob.stats(0.6, 0.9, 0.31).build());
      event.put(skate.get(), FloorMob.stats(1.0, 1.0, 0.24).build());
      event.put(oryx.get(), FloorMob.stats(2.0, 1.1, 0.27).build());
      event.put(vorrum.get(), GateLord.lord(Rank.D, 1.6, 0.21).build());
   }

   @Override
   public int enemies() {
      return 11;
   }

   @Override
   public int areas() {
      return 2;
   }

   @Override
   protected void begin(GateStage stage) {
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      int side = GateD4Pan.side(stage.arrangement);
      double kx = side * GateD4Place.KIT[0], kz = GateD4Place.KIT[1];
      stage.prop("kit", kx, 0, kz, side * 90, 0, 0.9F, 1.0F, (kit, hunter) -> {
         if (kit.state() == 0) {
            kit.state(1);
            stage.sound(SoundEvents.FOX_SNIFF, kx, 0, kz, 1.4F, 1.7F);
            stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, kx, 0, kz, 1.4F, 1.6F);
            stage.find(hunter);
         }
      });
      if (stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      int foxes = stage.count(6), skates = stage.count(3), oryxes = stage.elites(2), extra = Math.max(0, stage.count(2) - 2);
      for (int i = 0; i < foxes; i++) {
         int group = i % 3 < 2 ? 0 : 1;
         this.put(stage, group + 1, fox.get(), FOXES[group], group == 0 ? i / 3 * 2 + i % 3 : i / 3, i);
      }
      for (int i = 0; i < skates; i++) {
         int group = i == 0 ? 0 : 1;
         this.put(stage, group + 1, skate.get(), SKATES[group], group == 0 ? 0 : i - 1, i + 20);
      }
      for (int i = 0; i < oryxes + extra; i++) {
         this.put(stage, 2, oryx.get(), ORYXES[1], i, i + 40);
      }
   }

   private FloorMob put(GateStage stage, int group, EntityType<? extends FloorMob> type, double[][] all, int i, int seed) {
      double[] at = all[i % all.length];
      double more = i / all.length * 1.7;
      return stage.add(group, type, (at[0] + more) * GateD4Pan.side(stage.arrangement), 0, at[1] - more, (float)(Sculpt.hash(seed, 5, 4) * 100 - 50));
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group == 1) {
         stage.wake(2);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      // what has been going round down there stops
      stage.sound(SoundEvents.WARDEN_AGITATED, 0, -1, GateD4Pan.MZ, 4.0F, 0.6F);
      stage.sound(SoundEvents.GLASS_HIT, 0, 0, GateD4Pan.MZ, 4.0F, 0.4F);
   }

   @Override
   protected void lord(GateStage stage) {
      stage.mood(GateD4Pan.LORD);
      stage.lord(vorrum.get(), 0, 0, GateD4Pan.MZ, 0);
   }

   @Override
   public boolean ambushes() {
      // it comes by its own way
      return false;
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(GateD4Pan.STORM);
      stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, 30, -40, 5.0F, 0.6F);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      // never rolled at rank D; the trial can ask for it
      int all = stage.count(2 + wave);
      for (int i = 0; i < all; i++) {
         FloorMob one = this.put(stage, stage.waveGroup(), i % 4 == 0 ? skate.get() : fox.get(), i % 4 == 0 ? SKATES[1] : FOXES[1], i, i + wave * 9);
         if (one != null) {
            one.rouse();
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      if (stage.won) {
         return;
      }
      this.rouse(stage);
      if (stage.age % 90 == 40) {
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, stage.level.random.nextInt(40) - 20, 3, stage.level.random.nextInt(40) - 30, 1.2F, 0.5F);
      }
      if (stage.mood() == 0 && stage.age % 60 == 10) {
         stage.sound(SoundEvents.WARDEN_DIG, 0, -1, GateD4Pan.MZ, 1.6F, 0.6F);
      }
      if (stage.age % (stage.mood() == GateD4Pan.STORM ? 130 : 420) == 100) {
         stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, stage.level.random.nextInt(80) - 40, 40, -70, 3.0F, 0.5F);
      }
      if (!stage.memory.containsKey("woke") && stage.age > 40 && stage.group(1).size() <= 1) {
         stage.memory.put("woke", 1);
         stage.wake(2);
      }
   }

   /** Who wakes, and when: nobody until a hunter has moved, then whoever is nearest, one after the other. */
   private void rouse(GateStage stage) {
      if (stage.clear == GateRoll.Clear.HOLD || stage.age % 5 != 0 || stage.age < 60) {
         return;
      }
      BlockPos in = this.entry();
      if (stage.age < 200 && stage.hunters().stream().noneMatch(p -> Math.hypot(stage.x(p.getX()) - in.getX(), stage.z(p.getZ()) - in.getZ()) > 4.5)) {
         return;
      }
      FloorMob next = null;
      double near = 1.0E9;
      for (FloorMob mob : stage.group(1)) {
         if (mob.asleep()) {
            for (ServerPlayer hunter : stage.hunters()) {
               double far = mob.distanceTo(hunter);
               if (far < near) {
                  near = far;
                  next = mob;
               }
            }
         }
      }
      if (next != null && (near < 9 || stage.age >= stage.memory.getOrDefault("next", 0))) {
         next.rouse();
         stage.memory.put("next", stage.age + 60);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return GateD4Pan.ENDING;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      if (t == 0) {
         stage.mood(GateD4Pan.CLEARS);
         if (stage.lord() != null) {
            stage.memory.put("lx", (int)Math.round(stage.x(stage.lord().getX()) * 16));
            stage.memory.put("lz", (int)Math.round(stage.z(stage.lord().getZ()) * 16));
         }
         stage.sound(SoundEvents.WARDEN_DEATH, 0, 1, GateD4Pan.MZ, 3.0F, 0.6F);
      }
      if (t == GateD4Pan.HOME) {
         // the lightning goes back where it came from
         double x = stage.memory.getOrDefault("lx", 0) / 16.0, z = stage.memory.getOrDefault("lz", (int)(GateD4Pan.MZ * 16)) / 16.0;
         stage.prop("strike", x, 0, z, 30, 1).passing(12);
         stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, x, 10, z, 5.0F, 0.9F);
         stage.sound(SoundEvents.TRIDENT_THUNDER.value(), x, 2, z, 3.0F, 1.2F);
      }
      if (t >= GateD4Pan.FLOWS - 10 && t < GateD4Pan.COVERS && t % 7 == 0) {
         stage.sound(SoundEvents.SAND_FALL, stage.level.random.nextInt(40) - 20, 1, stage.level.random.nextInt(50) - 36, 2.4F, 0.5F);
         stage.sound(SoundEvents.BRUSH_SAND, 0, 1, GateD4Pan.MZ, 2.0F, 0.5F);
      }
      if (t >= GateD4Pan.FLOWS && t <= GateD4Pan.COVERS && t % 4 == 0) {
         double each = 38.0 * 4 / (GateD4Pan.COVERS - GateD4Pan.FLOWS), from = (t - GateD4Pan.FLOWS) / 4 * each;
         GateD4Floor.covers(stage, from, t + 4 > GateD4Pan.COVERS ? 200 : from + each);
         for (ServerPlayer one : stage.watchers()) {
            // nobody is buried
            if (stage.y(one.getY()) < -0.05 && stage.y(one.getY()) > -3) {
               one.teleportTo(one.getX(), stage.world(0, 0.05, 0).y, one.getZ());
               one.fallDistance = 0.0F;
            }
         }
         for (int i = 0; i < 26; i++) {
            double a = stage.level.random.nextDouble() * Math.PI * 2, r = Math.max(0.0, GateD4Pan.BIG - Math.max(0.0, from - 10)) + 1.5 * stage.level.random.nextDouble();
            Vec3 at = stage.world(Math.sin(a) * r, 0.4, GateD4Pan.MZ + Math.cos(a) * r);
            stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), at.x, at.y, at.z, 6, 0.8, 0.2, 0.8, 0.05);
         }
      }
      if (t == GateD4Pan.COVERS + 14) {
         stage.sound(SoundEvents.FOX_AMBIENT, GateD4Pan.side(stage.arrangement) * 14, 1, 20, 2.0F, 1.3F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateD4Floor.forget(stage);
   }
}
