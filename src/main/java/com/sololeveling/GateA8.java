package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate a8, The Sun's Tomb (docs/gates/a8-suns-tomb.md): a temple that keeps the sun from setting, handing it on from one stone palm
 * to the next. What stands in its light burns, and the shadows move. Its Lord is the pack's Ancient Remnant.
 */
public final class GateA8 extends GatePlan {
   /** Moods: the long noon; its last minutes; the light about to break; the sun let go; night at last. */
   public static final int NOON = 0, LATE = 1, FLARE = 2, SETTING = 3, NIGHT = 4;
   /** Ticks of the ending: the hands open, it goes, it is gone. */
   static final int OPENS = 24, GOES = 50, GONE = 262;
   static final String REMNANT = "cataclysm:ancient_remnant", GUEST = "cataclysm:coralssus";
   private static DeferredHolder<EntityType<?>, EntityType<GateA8Mobs.Mourner>> mourner;
   private static DeferredHolder<EntityType<?>, EntityType<GateA8Mobs.Mirrorman>> mirrorman;
   private static DeferredHolder<EntityType<?>, EntityType<GateA8Mobs.Scarab>> scarab;
   private static DeferredHolder<EntityType<?>, EntityType<GateA8Mobs.Canopist>> canopist;
   private static DeferredHolder<EntityType<?>, EntityType<GateA8Undertaker>> undertaker;

   public GateA8() {
      super("a8", 0xFFC24A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:gold_block", 4, 6), GateSpoils.e("minecraft:ochre_froglight", 16, 32), GateSpoils.e("silentgems:heliodor", 5, 8));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(GateA8Ground.X0, -26, GateA8Ground.Z0, GateA8Ground.X1, 72, GateA8Ground.Z1);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 68);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateA8Ground.HZ);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, 38);
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear) {
      return clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, 47) : this.heart();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateA8Place.build(canvas, arrangement);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.WAXED_CUT_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WAX_ON;
   }

   /** Hot sand runs out of its ring, and light comes with it. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()), at.x, at.y + ring * 0.6, at.z, 3, ring * 0.4, 0.2, ring * 0.1, 0);
      if (now % 500 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.BELL_RESONATE, SoundSource.AMBIENT, 0.6F, 0.5F);
      }
   }

   @Override
   public int fallBelow() {
      return -6;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateA8Ground.paved((int)Math.round(x), (int)Math.round(z), stage.arrangement);
   }

   /** Only loose sand is dug here: every stone is somebody's shade. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return GateA8Ground.sand(stage.arrangement, at.getX(), at.getY(), at.getZ());
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   /** The Remnant is wider than most of what an ambush would put it into. */
   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateA8Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateA8Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "sun" -> 260.0;
         case "hand", "fallen" -> 90.0;
         case "door", "ember", "bier" -> 50.0;
         default -> 30.0;
      };
   }

   @Override
   public List<View> views() {
      int z = GateA8Ground.HZ;
      return List.of(new View("avenue", 0, 0.5, 68, 180, -14), new View("forecourt", -16, 0.5, 49, 214, -10), new View("bier", 12, 13, 48, 155, 14), new View("hall", 44, 0.5, 20, 90, -8), new View("hallw", -44, 0.5, 20, 270, -8),
         new View("hours", 20, 0.5, -7, 60, -8), new View("wing", 32, 0.5, 20, 200, -6), new View("wingw", -32, 0.5, 20, 160, -6), new View("door", 0, 0.5, 4, 180, -12), new View("court", 0, 0.5, -19, 180, -22), new View("courtback", 6, 0.5, -63, 14, -12),
         new View("under", 0, 0.5, -46, 215, -48), new View("high", 58, 58, 60, 142, 34), new View("above", 0, 66, -14, 180, 62), new View("fallen", 4, 0.5, 70, 122, -4),
         new View("reap", 0, 0.5, z + 8, 180, 0, 13, "mourner", GateA8Mobs.Mourner.REAP), new View("cross", 0, 0.5, z + 8, 180, 0, 16, "mourner", GateA8Mobs.Mourner.CROSS),
         new View("gleam", 0, 0.5, z + 8, 180, 0, 20, "mirrorman", GateA8Mobs.Mirrorman.GLEAM), new View("bash", 0, 0.5, z + 8, 180, 0, 13, "mirrorman", GateA8Mobs.Mirrorman.BASH),
         new View("roll", 0, 0.5, z + 8, 180, 2, 16, "scarab", GateA8Mobs.Scarab.ROLL), new View("pinch", 0, 0.5, z + 8, 180, 4, 10, "scarab", GateA8Mobs.Scarab.PINCH),
         new View("sweep", 0, 0.5, z + 9, 180, -8, 17, "canopist", GateA8Mobs.Canopist.SWEEP), new View("drive", 0, 0.5, z + 9, 180, -8, 20, "canopist", GateA8Mobs.Canopist.DRIVE),
         new View("charge", 0, 0.5, z + 12, 180, -14, 22, "undertaker", GateA8Undertaker.CHARGE), new View("cleave", 0, 0.5, z + 12, 180, -14, 20, "undertaker", GateA8Undertaker.CLEAVE),
         new View("shovel", 0, 0.5, z + 12, 180, -14, 22, "undertaker", GateA8Undertaker.SHOVEL), new View("heap", 0, 0.5, z + 12, 180, -14, 24, "undertaker", GateA8Undertaker.HEAP));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      mourner = FloorMob.type("ga8", "mourner", GateA8Mobs.Mourner::new, 0.8F, 2.2F);
      mirrorman = FloorMob.type("ga8", "mirrorman", GateA8Mobs.Mirrorman::new, 0.95F, 2.2F);
      scarab = FloorMob.type("ga8", "scarab", GateA8Mobs.Scarab::new, 1.2F, 1.0F);
      canopist = FloorMob.type("ga8", "canopist", GateA8Mobs.Canopist::new, 1.3F, 3.2F);
      undertaker = FloorMob.type("ga8", "undertaker", GateA8Undertaker::new, 3.6F, 7.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(mourner.get(), FloorMob.stats(1.1, 1.0, 0.28).build());
      event.put(mirrorman.get(), FloorMob.stats(1.5, 1.1, 0.23).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).build());
      event.put(scarab.get(), FloorMob.stats(1.0, 0.9, 0.30).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).build());
      event.put(canopist.get(), FloorMob.stats(6.0, 1.3, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).build());
      event.put(undertaker.get(), GateLord.lord(Rank.A, 1.6, 0.25).build());
   }

   @Override
   public int enemies() {
      return 24;
   }

   @Override
   public int sight() {
      return 12;
   }

   @Override
   public int areas() {
      return 3;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateA8Fight f = new GateA8Fight(stage);
      int side = GateA8Ground.side(stage.arrangement);
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      f.raise(stage.arrangement == 0 ? 1 : 7);
      stage.prop("fallen", -14, 0, 67, 270, 0);
      stage.prop("bier", 0, 4, 20, 0, 0);
      stage.prop("dial", 0, 0, -1, 0, 0);
      f.lamp = stage.prop("lamp", -side * 31, 0, 13, 0, 0, 1.4F, 1.4F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.FLINTANDSTEEL_USE, -side * 31, 1, 13, 1.2F, 0.7F);
            stage.say("lamp");
            stage.find(hunter);
         }
      });
      f.door = stage.prop("door", 0, 0, GateA8Fight.DOOR, 0, 0);
      if (hold) {
         f.open();
         BlockPos at = this.anchor(stage.arrangement);
         f.jar = stage.prop("jar", at.getX(), at.getY(), at.getZ(), 0, 20);
         return;
      }
      if (hunt) {
         f.open();
      } else {
         f.shut();
      }
      int[] k = {1};
      this.put(stage, f, 1, new int[] {hunt ? 2 : 3, hunt ? 1 : 2, 1, 0}, 14 * -side, 42, 12, k, 0);
      this.put(stage, f, 2, new int[] {hunt ? 0 : 2, 0, hunt ? 3 : 4, hunt ? 0 : stage.elites(1)}, 31 * side, 20, 9, k, 90 * side);
      if (!hunt) {
         this.put(stage, f, 3, new int[] {3, 2, 1, stage.elites(1)}, 0, 1, 8, k, 0);
      }
      // the side way: whoever keeps the lamp from being lit
      Mob guest = stage.red ? stage.pack(GUEST, -side * 24, 0, 16, 0) : null;
      if (guest == null) {
         this.put(stage, f, 4, new int[] {0, 0, 2, stage.red ? 1 : 0}, -side * 24, 17, 7, k, 180);
      }
   }

   /** Mourners, mirrormen, scarabs and canopists about a middle. */
   private void put(GateStage stage, GateA8Fight f, int group, int[] many, double x, double z, double r, int[] k, float yaw) {
      for (int kind = 0; kind < 4; kind++) {
         int count = kind == 3 ? many[kind] : stage.count(many[kind]);
         for (int i = 0; i < count; i++) {
            double[] at = f.spot(x, z, r, k);
            FloorMob mob = stage.add(group, kind(kind), at[0], at[1], at[2], yaw);
            if (mob != null && group > 100) {
               mob.rouse();
            }
         }
      }
   }

   private static EntityType<? extends FloorMob> kind(int kind) {
      return switch (kind) {
         case 0 -> mourner.get();
         case 1 -> mirrorman.get();
         case 2 -> scarab.get();
         default -> canopist.get();
      };
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateA8Fight f = GateA8Fight.of(stage);
      if (f == null) {
         return;
      }
      int elite = stage.elites(1);
      int[] n = switch (wave) {
         case 1 -> new int[] {2, 0, 1, 0};
         case 2 -> new int[] {2, 0, 1, 0};
         case 3 -> new int[] {1, 1, 1, 0};
         case 4 -> new int[] {1, 0, 1, elite};
         case 5 -> new int[] {1, 1, 2, 0};
         default -> new int[] {2, 0, 1, elite};
      };
      int[] k = {wave * 3}, half = {n[0] / 2, n[1] / 2, n[2] / 2, 0};
      this.put(stage, f, stage.waveGroup(), half, -21, 40, 7, k, -90);
      this.put(stage, f, stage.waveGroup(), new int[] {n[0] - half[0], n[1] - half[1], n[2] - half[2], n[3]}, 21, 40, 7, k, 90);
      stage.sound(SoundEvents.BELL_RESONATE, 0, 8, 30, 5.0F, 0.6F + wave * 0.05F);
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateA8Fight f = GateA8Fight.of(stage);
      if (f == null) {
         return;
      }
      f.open();
      double z = switch (stage.clear) {
         case HOLD -> 37;
         case HUNT -> -1;
         default -> GateA8Ground.HZ - 13;
      }, x = stage.clear == GateRoll.Clear.HOLD ? 23 * GateA8Ground.side(stage.arrangement) : 0;
      float yaw = stage.clear == GateRoll.Clear.HOLD ? 90 * GateA8Ground.side(stage.arrangement) : 0;
      Mob he = stage.lord(REMNANT, x, 0, z, yaw);
      if (he == null) {
         he = stage.lord(undertaker.get(), x, 0, z, yaw);
      }
      stage.sound(SoundEvents.BELL_BLOCK, 0, 20, z, 8.0F, 0.5F);
      // sand falls from what has not moved since the sun was brought here
      for (int i = 0; i < 10; i++) {
         int t = i;
         stage.after(1 + i * 5, () -> {
            Vec3 at = stage.world(x, 7 - t * 0.6, z);
            stage.level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), at.x, at.y, at.z, 70, 1.6, 0.8, 1.6, 0.05);
            stage.sound(SoundEvents.SAND_BREAK, x, 2, z, 2.0F, 0.6F);
         });
      }
   }

   @Override
   protected void opened(GateStage stage) {
      GateA8Fight f = GateA8Fight.of(stage);
      if (f != null) {
         f.open();
      }
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      stage.sound(SoundEvents.BELL_BLOCK, 0, 20, 0, 6.0F, 0.7F);
      GateA8Fight f = GateA8Fight.of(stage);
      if (f != null && group <= 3) {
         // each court that falls silent, it is handed on
         f.pass();
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateA8Fight f = GateA8Fight.of(stage);
      if (f == null) {
         return;
      }
      f.phase(phase);
      stage.sound(SoundEvents.BELL_BLOCK, 0, 20, -20, 8.0F, 0.5F);
      Mob lord = stage.lord();
      if (lord == null) {
         return;
      }
      if (stage.clear == GateRoll.Clear.HUNT && phase == 2) {
         // out of the court of hours, into its own
         stage.after(40, () -> {
            if (!stage.won && lord.isAlive()) {
               Fx.shards(stage.level, lord.getX(), lord.getY() + 2, lord.getZ(), 60, 1.6, 0.3, 0xE8C880);
               stage.move(lord, 0, 0, GateA8Ground.HZ - 13);
            }
         });
      }
      if (!(lord instanceof GateLord)) {
         Fx.ring(stage.level, lord.getX(), lord.getY() + 0.4, lord.getZ(), GateA8Fight.VIOLET);
         stage.level.sendParticles(ParticleTypes.FLAME, lord.getX(), lord.getY() + 2.5, lord.getZ(), 80, 1.4, 1.6, 1.4, 0.08);
         for (var hunter : stage.hunters()) {
            if (hunter.distanceToSqr(lord) < 64) {
               Fight.throwBack(hunter, lord.getX(), lord.getZ(), 5, 0.4);
            }
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateA8Fight f = GateA8Fight.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      int side = GateA8Ground.side(stage.arrangement);
      if (stage.age % 10 == 0) {
         if (stage.clear != GateRoll.Clear.HOLD) {
            f.call(1, 0, 43, 19);
            f.call(2, 31 * side, 20, 17);
            f.call(3, 0, 0, 14);
         }
         f.call(4, -side * 24, 18, 12);
         if (f.jar != null) {
            int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
            if (f.jar.state() != left) {
               f.jar.state(left);
            }
         }
      }
      if (stage.age % 160 == 0) {
         double[] sun = f.sun();
         stage.sound(SoundEvents.FIRE_AMBIENT, sun[0], 20, sun[2], 6.0F, 0.5F);
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.mood() == NOON) {
         stage.mood(LATE);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 330;
   }

   /** The hands open, and it sets. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateA8Fight f = GateA8Fight.of(stage);
      if (f == null) {
         return;
      }
      if (t == 0) {
         f.open();
         stage.sound(SoundEvents.BELL_RESONATE, 0, 20, -40, 8.0F, 0.6F);
      }
      if (t == OPENS) {
         f.letGo();
         stage.sound(SoundEvents.GRINDSTONE_USE, 0, 30, -40, 6.0F, 0.4F);
      }
      if (t == GOES) {
         f.sets();
         stage.mood(SETTING);
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 20, -40, 7.0F, 0.5F);
      }
      if (t == GONE) {
         stage.mood(NIGHT);
         f.night();
         stage.sound(SoundEvents.AMBIENT_CAVE.value(), 0, 10, -40, 1.0F, 1.6F);
      }
      if (t == GONE + 14) {
         // somebody had hoped for evening
         f.lamp.state(1);
         stage.sound(SoundEvents.CANDLE_AMBIENT, stage.x(f.lamp.getX()), 1, 13, 2.0F, 1.0F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateA8Fight.forget(stage);
   }
}
