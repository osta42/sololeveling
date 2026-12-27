package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Gate d7, The Low-Tide Court (docs/gates/d7-low-tide-court.md): a beach the sea is not let back to. Its King's shell opens only when he strikes. */
public final class GateD7 extends GatePlan {
   static DeferredHolder<EntityType<?>, EntityType<GateD7Bell>> bell, herald;
   static DeferredHolder<EntityType<?>, EntityType<GateD7Razor>> razor;
   static DeferredHolder<EntityType<?>, EntityType<GateD7King>> king;
   /** Where the creatures lie, for each arrangement; more than one hunter needs. */
   static final double[][][] BELLS = {{{-6, 21}, {13, 14.5}, {-14, 3}, {12, 3}, {0, 3}, {-22, 17}, {24, 0}, {2, -4}}, {{24, 13}, {8, 18}, {-12, 13}, {9.5, 5.5}, {1, 3}, {-19, 5}, {20, 1}, {2, -5}}},
      RAZORS = {{{5, 20}, {-12, 18.5}, {17, 18}, {-6, 0.5}, {6, -0.5}, {20, 0.5}, {-20, 1}, {1, 13}, {-19, 19}, {21, 14}, {-3, 23}, {10, 4}, {-6, -6}, {8, -7}, {-9, -11}}, {{4, 14}, {-2, 20}, {17, 20}, {13.5, 7}, {23, 5}, {-2, 7}, {-20, 12}, {3, 1}, {23, 17}, {-5, 1}, {17, 13.6}, {-18, 0}, {-6, -6}, {8, -7}, {9, -13}}};
   /** Where he sits until he is called. */
   static final double SITS = -31.6;

   public GateD7() {
      super("d7", 0xFF9C7E);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:nautilus_shell", 2, 4), GateSpoils.e("minecraft:prismarine", 16, 32), GateSpoils.e("silentgems:pearl", 2, 4));
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-62, -12, -66, 62, 40, 62);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 27);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -14);
   }

   @Override
   public BlockPos chest() {
      // on the dais, which the tide leaves dry
      return new BlockPos(0, 2, -26);
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   @Override
   public int fallBelow() {
      return -3;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return y > -1.5 && y < 3.5 && GateD7Tide.inside(x, z) > 1.5;
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      // the chest keeps its floor, and the bar its bottom
      return at.getY() > -3 && !(at.getY() < 2 && Math.hypot(at.getX(), at.getZ() + 26) < 2.5);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateD7Place.build(canvas, arrangement);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.SMOOTH_SANDSTONE, Blocks.STRIPPED_SPRUCE_WOOD, Blocks.CALCITE);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.FALLING_WATER;
   }

   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      // a post of a groyne on each side, with a shell at its foot
      int out = (int)Math.ceil(ring) + 1;
      for (int s = -1; s <= 1; s += 2) {
         BlockPos at = foot.offset(0, 0, s * out);
         if (level.getBlockState(at).canBeReplaced() && !level.getBlockState(at.below()).canBeReplaced()) {
            level.setBlockAndUpdate(at, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
            level.setBlockAndUpdate(at.above(), s < 0 ? Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState() : Blocks.SPRUCE_FENCE.defaultBlockState());
            BlockPos by = at.offset(1, 0, 0);
            if (level.getBlockState(by).canBeReplaced() && !level.getBlockState(by.below()).canBeReplaced()) {
               level.setBlockAndUpdate(by, Blocks.BONE_BLOCK.defaultBlockState());
            }
         }
      }
   }

   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      // a tide of its own, eight seconds long: foam runs out over the ground and back
      double out = (0.5 - 0.5 * Math.cos(now % 160 / 160.0 * Math.PI * 2)) * (1.5 + ring * 0.7);
      for (int s = -1; s <= 1; s += 2) {
         for (int i = 0; i < 5; i++) {
            double z = at.z + (i - 2 + level.random.nextDouble() - 0.5) * ring * 0.45;
            level.sendParticles(i % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, at.x + s * (0.4 + out), at.y - ring + 0.25, z, 1, 0.08, 0.0, 0.1, 0.0);
         }
      }
   }

   // ---------------------------------------------------------------- shapes and pictures

   @Override
   protected void shape(String name, SculptProps s) {
      GateD7Shapes.shape(name, s);
   }

   @Override
   public List<String> shapes() {
      return GateD7Shapes.NAMES;
   }

   @Override
   public double reach(String shape) {
      return shape.equals("wave") ? 90.0 : shape.equals("anchor") ? 30.0 : 24.0;
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.2, 29.5, 180, -8), new View("anchorage", 14, 0.5, 24, 140, 4), new View("over", 27, 17, 24, 135, 26), new View("court", -9, 0.5, -1, 200, -6),
         new View("throne", 3, 0.5, -16, 172, -14), new View("seats", 2, 0.5, -20, 60, 0), new View("sea", 30, 0.8, -16, 250, 0), new View("shore", -8, 1.5, -10, 10, 0),
         new View("claw", 3, 0.5, -2, 180, 8, 14, "bell", GateD7Bell.CLAW), new View("toll", 3, 0.5, -2, 180, 8, 22, "bell", GateD7Bell.TOLL),
         new View("razor", 3, 0.5, -2, 180, 6, 30, "razor", GateD7Razor.UP), new View("spurt", 3, 0.5, -2, 180, 6, 26, "razor", GateD7Razor.SPURT),
         new View("shut", 0, 0.5, -5, 180, -8, 10, "king", FloorMob.REST), new View("sceptre", 0, 0.5, -5, 180, -8, 18, "king", GateD7King.SCEPTRE),
         new View("feast", 0, 0.5, -5, 180, -8, 42, "king", GateD7King.FEAST), new View("anchor", 0, 0.5, -5, 180, -8, 60, "king", GateD7King.ANCHOR),
         new View("wave", 0, 0.5, -5, 180, -8, 50, "king", GateD7King.WAVE), new View("gape", 0, 0.5, -5, 180, -8, 40, "king", GateD7King.GAPE));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      bell = FloorMob.type("gd7", "bell", GateD7Bell::new, 1.5F, 1.6F);
      herald = FloorMob.type("gd7", "herald", GateD7Bell::new, 2.1F, 2.3F);
      razor = FloorMob.type("gd7", "razor", GateD7Razor::new, 0.8F, 2.2F);
      king = FloorMob.type("gd7", "king", GateD7King::new, 2.2F, 5.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(bell.get(), FloorMob.stats(1.1, 1.0, 0.25).build());
      event.put(herald.get(), FloorMob.stats(2.2, 1.2, 0.25).build());
      event.put(razor.get(), FloorMob.stats(0.6, 0.9, 0.27).build());
      event.put(king.get(), GateLord.lord(Rank.D, 1.6, 0.2).build());
   }

   @Override
   public int enemies() {
      return 11;
   }

   @Override
   public int areas() {
      return 1;
   }

   @Override
   protected void begin(GateStage stage) {
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      for (double[] seat : GateD7Tide.seats(stage.arrangement)) {
         stage.prop("seat" + (int)seat[0], Math.round(seat[1]), 0, Math.round(seat[2]), GateD7Place.yaw(seat[1], seat[2]), 0);
      }
      double[] small = GateD7Place.CASTLE[stage.arrangement];
      stage.prop("castle", small[0], 0, small[1], stage.arrangement == 0 ? 40 : -40, 0, 1.4F, 1.4F, (castle, hunter) -> {
         if (castle.state() == 0) {
            castle.state(1);
            stage.sound(SoundEvents.TURTLE_AMBIENT_LAND, small[0], 0, small[1], 1.0F, 1.8F);
            stage.sound(SoundEvents.NOTE_BLOCK_BIT.value(), small[0], 0, small[1], 0.8F, 1.6F);
            stage.find(hunter);
         }
      });
      if (stage.clear != GateRoll.Clear.HUNT) {
         FloorProp seated = stage.prop("king", 0, 2, SITS, 0, 0, 2.2F, 5.0F, (prop, hunter) -> {
            Vec3 at = stage.world(0, 4.5, SITS + 1.2);
            stage.level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.6, 0.8, 0.3, 0.1);
            stage.sound(SoundEvents.SHIELD_BLOCK, 0, 4, SITS, 1.0F, 0.6F);
         });
         stage.memory.put("seated", seated.getId());
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      int bells = stage.count(4), razors = stage.count(7), heralds = stage.elites(0);
      for (int i = 0; i < bells; i++) {
         double[] at = this.spot(BELLS[stage.arrangement], i);
         stage.add(1, i < heralds ? herald.get() : bell.get(), at[0], 0, at[1], (float)(Sculpt.hash(i, 5, 7) * 360));
      }
      for (int i = 0; i < razors; i++) {
         double[] at = this.spot(RAZORS[stage.arrangement], i);
         stage.add(1, razor.get(), at[0], 0, at[1], (float)(Sculpt.hash(i, 6, 7) * 360));
      }
   }

   /** The i-th place; past the end of the list beside one that is taken. */
   private double[] spot(double[][] all, int i) {
      double[] at = all[i % all.length];
      return i < all.length ? at : new double[]{at[0] + 1.6, at[1] - 1.4};
   }

   @Override
   protected void opened(GateStage stage) {
      stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(6).value(), 0, 8, -28, 4.0F, 0.5F);
      if (stage.level.getEntity(stage.memory.getOrDefault("seated", -1)) instanceof FloorProp seated) {
         seated.state(1);
      }
   }

   @Override
   protected void lord(GateStage stage) {
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      if (stage.level.getEntity(stage.memory.getOrDefault("seated", -1)) instanceof FloorProp seated) {
         seated.discard();
      }
      stage.mood(GateD7Tide.LORD);
      stage.lord(king.get(), 0, hunt ? 0 : 2, hunt ? -12 : -28.5, 0);
      stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(1).value(), 0, 8, -28, 4.0F, 0.5F);
   }

   @Override
   public boolean ambushes() {
      // he walks, and faster when nobody is near
      return false;
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(stage.red ? GateD7Tide.RED : GateD7Tide.HALF);
      stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(6).value(), 0, 8, -28, 4.0F, 0.45F);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      // never rolled at rank D; the trial can ask for it
      int all = stage.count(2 + wave);
      for (int i = 0; i < all; i++) {
         double[] at = this.spot(i % 3 == 0 ? BELLS[stage.arrangement] : RAZORS[stage.arrangement], i + wave * 2);
         FloorMob one = i % 3 == 0 ? stage.add(stage.waveGroup(), bell.get(), at[0], 0, at[1], 180) : stage.add(stage.waveGroup(), razor.get(), at[0], 0, at[1], 180);
         if (one != null) {
            one.rouse();
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      GateD7Fight.of(stage).tick();
      if (stage.age % 10 == 0) {
         this.undertow(stage);
      }
      if (stage.won) {
         return;
      }
      if (stage.age % 100 == 30) {
         stage.sound(SoundEvents.PARROT_IMITATE_PHANTOM, stage.level.random.nextInt(60) - 30, 14, stage.level.random.nextInt(60) - 40, 0.5F, 1.8F);
      }
      if (stage.age % 130 == 60) {
         stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0, -1, -44, 1.4F, 0.4F);
      }
      if (stage.clear != GateRoll.Clear.HOLD && stage.age % 5 == 0) {
         this.rouse(stage);
      }
   }

   /** Who has got over the gully is brought back to the edge of the bar. */
   private void undertow(GateStage stage) {
      for (ServerPlayer player : stage.everyone()) {
         double x = stage.x(player.getX()), z = stage.z(player.getZ());
         if (GateD7Tide.inside(x, z) < GateD7Place.GULLY - 0.6 && !player.isCreative() && !player.isSpectator()) {
            double r = GateD7Tide.shore(x, z) - 3.0, d = Math.hypot(x, z - GateD7Place.MZ);
            Vec3 to = stage.world(x / d * r, 0.6, GateD7Place.MZ + (z - GateD7Place.MZ) / d * r);
            player.fallDistance = 0.0F;
            player.setDeltaMovement(Vec3.ZERO);
            player.teleportTo(stage.level, to.x, to.y, to.z, player.getYRot(), player.getXRot());
            stage.level.sendParticles(ParticleTypes.SPLASH, to.x, to.y, to.z, 40, 0.5, 0.4, 0.5, 0.1);
            stage.level.playSound(null, to.x, to.y, to.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.8F);
         }
      }
   }

   /** Who wakes, and when: whoever is nearest to a hunter, never more at once than the plan says. */
   private void rouse(GateStage stage) {
      List<FloorMob> left = stage.group(1), asleep = left.stream().filter(FloorMob::asleep).toList();
      int all = stage.count(4) + stage.count(7), down = all - left.size();
      if (stage.mood() == GateD7Tide.OUT && down * 2 >= all) {
         stage.mood(GateD7Tide.STIRS);
      }
      if (asleep.isEmpty()) {
         return;
      }
      if (!stage.memory.containsKey("begun")) {
         BlockPos in = this.entry();
         boolean moved = stage.hunters().stream().anyMatch(p -> Math.hypot(stage.x(p.getX()) - in.getX(), stage.z(p.getZ()) - in.getZ()) > 4.5);
         if (stage.age < 60 || !moved && stage.age < 200) {
            return;
         }
         stage.memory.put("begun", stage.age);
      }
      int awake = left.size() - asleep.size(), more = 2 * (stage.party - 1);
      int most = 3 + (down >= 2 ? 1 : 0) + (down >= 5 ? 1 : 0) + more;
      if (stage.clear == GateRoll.Clear.HUNT) {
         // he is there as well; the second half waits until he is below half
         most = 2 + more;
         boolean hurt = stage.lord() != null && stage.lord().getHealth() < stage.lord().getMaxHealth() * 0.5F || stage.lord() == null;
         if (!hurt && down + awake >= (all + 1) / 2) {
            return;
         }
      }
      if (awake >= most || stage.age < stage.memory.getOrDefault("next", 0)) {
         return;
      }
      long bells = left.stream().filter(m -> m instanceof GateD7Bell && !m.asleep()).count();
      FloorMob next = null;
      double best = 1e9;
      for (FloorMob one : asleep) {
         if (one instanceof GateD7Bell && bells >= 1 + stage.party) {
            continue;
         }
         for (ServerPlayer hunter : stage.hunters()) {
            double d = one.distanceTo(hunter);
            if (d < best) {
               best = d;
               next = one;
            }
         }
      }
      if (next != null) {
         next.rouse();
         stage.memory.put("next", stage.age + (awake < 3 && down == 0 ? 20 : 45));
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 280;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      if (t == 0) {
         stage.mood(GateD7Tide.IN);
         if (stage.lord() != null) {
            stage.memory.put("crownX", (int)Math.round(stage.x(stage.lord().getX()) * 16));
            stage.memory.put("crownZ", (int)Math.round(stage.z(stage.lord().getZ()) * 16));
            stage.memory.put("crownY", (int)Math.round(Math.max(0.0, stage.y(stage.lord().getY())) * 16));
            stage.memory.put("crownYaw", (int)stage.lord().getYRot());
         }
         stage.sound(SoundEvents.TURTLE_DEATH, 0, 2, -14, 3.0F, 0.4F);
      }
      if (t == 24) {
         stage.sound(SoundEvents.AMBIENT_UNDERWATER_ENTER, 0, 0, -44, 5.0F, 0.4F);
      }
      if (t == 56 && stage.memory.containsKey("crownX")) {
         stage.prop("crown", stage.memory.get("crownX") / 16.0, stage.memory.get("crownY") / 16.0, stage.memory.get("crownZ") / 16.0, stage.memory.get("crownYaw"), 0);
         stage.sound(SoundEvents.TURTLE_EGG_BREAK, stage.memory.get("crownX") / 16.0, 0, stage.memory.get("crownZ") / 16.0, 2.0F, 0.4F);
      }
      if (t >= 60 && t <= 150 && t % 10 == 0) {
         double z = -44 + (t - 60) * 0.8;
         stage.sound(SoundEvents.PLAYER_SPLASH, 0, 0, z, 1.6F, 0.4F + t * 0.001F);
      }
      if (t > 60 && t < 170 && t % 2 == 0) {
         double z = GateD7Tide.comes(t);
         for (int i = 0; i < 7; i++) {
            double x = -34 + 68 * stage.level.random.nextDouble();
            if (GateD7Tide.inside(x, z) > 0) {
               Vec3 at = stage.world(x, 0.25, z);
               stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 4, 0.8, 0.05, 0.3, 0.05);
            }
         }
      }
      if (t == 120 || t == 150 || t == 196) {
         // bells, under water
         double[] at = BELLS[stage.arrangement][t / 30 % 4];
         stage.sound(SoundEvents.BELL_BLOCK, at[0], -1, at[1], 1.6F, 0.4F);
      }
      if (t == 164) {
         stage.sound(SoundEvents.BELL_BLOCK, 20, 4, -40, 3.0F, 1.0F);
         stage.sound(SoundEvents.PARROT_IMITATE_PHANTOM, 10, 12, -10, 1.2F, 1.8F);
      }
      if (t == 188 || t == 230) {
         stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(t == 188 ? 2 : 0).value(), t == 188 ? 40 : -40, 2, -50, 4.0F, 0.7F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateD7Fight.forget(stage);
   }
}
