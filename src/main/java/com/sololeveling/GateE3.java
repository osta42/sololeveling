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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Gate e3, The Tollbridge (docs/gates/e3-tollbridge.md): one long bridge over a gorge, and its keeper, who has grown into it. Everything here pushes. */
public final class GateE3 extends GatePlan {
   static DeferredHolder<EntityType<?>, EntityType<GateE3Sett>> sett;
   static DeferredHolder<EntityType<?>, EntityType<GateE3Gutterling>> gutterling;
   static DeferredHolder<EntityType<?>, EntityType<GateE3Toll>> toll;
   /** Where the creatures wait, for each arrangement; more than one hunter needs. Gutterlings sit on posts. */
   static final double[][][] SETTS = {{{-2, 17.5}, {3, 11}, {-3, 5}, {2.5, 0}, {-1, -7}, {3, -10}, {-3.6, 12}, {3.5, 6}, {-3.5, -3}, {0, -10.5}}, {{2, 18}, {-2.5, 13}, {3.6, 4}, {-1, -1.5}, {2, -10}, {-3, -8}, {3.6, 9}, {3, 0}, {-3.6, 17}, {0, -5}}},
      GUTTERS = {{{6, 10}, {-6, -4}, {6, -9}, {-6, 16}, {-6, 6}, {6, 2}}, {{6, 2}, {-6, 10}, {-6, -4}, {6, 16}, {-6, -9}, {6, 10}}};
   /** Where he leans on his bar until it is quiet. */
   static final double LEANS = -16.3;
   private static final int BAR = -14;

   public GateE3() {
      super("e3", 0x9CC8A8);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:mossy_stone_bricks", 24, 48), GateSpoils.e("minecraft:iron_nugget", 24, 48));
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-46, -52, -63, 46, 46, 49);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 34);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -24);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, 0, -30);
   }

   @Override
   public double lordReach() {
      // on the square, not before
      return 9.0;
   }

   @Override
   public int fallBelow() {
      // into the mist
      return -14;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return y > -0.6 && y < 1.2 && GateE3Bridge.inside(x, z) > 1.3;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      if (stage.won && z > GateE3Bridge.SOUTH - 1.0) {
         return false;
      }
      int bx = (int)Math.round(x), bz = (int)Math.round(z);
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (GateE3Bridge.hole(stage.arrangement, bx + dx, bz + dz)) {
               return false;
            }
         }
      }
      return this.safe(x, y, z);
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return stage.won ? new BlockPos(0, 0, -20) : this.entry();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      // the bridge, the square and the tower are what the fight stands on
      return Math.abs(at.getX()) > 13 || at.getZ() > 30 || at.getZ() < -43;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE3Place.build(canvas, arrangement);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CLOUD;
   }

   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      // a post on each side with a lamp, and a red and white bar that nobody has let down
      int out = (int)Math.ceil(ring) + 1;
      for (int s = -1; s <= 1; s += 2) {
         BlockPos at = foot.offset(0, 0, s * out);
         if (level.getBlockState(at).canBeReplaced() && !level.getBlockState(at.below()).canBeReplaced()) {
            level.setBlockAndUpdate(at, Blocks.STONE_BRICKS.defaultBlockState());
            level.setBlockAndUpdate(at.above(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            for (int i = 0; i < 3 && s < 0; i++) {
               level.setBlockAndUpdate(at.above(2 + i), (i % 2 == 0 ? Blocks.MANGROVE_FENCE : Blocks.BIRCH_FENCE).defaultBlockState());
            }
            if (s > 0) {
               level.setBlockAndUpdate(at.above(2), Blocks.LANTERN.defaultBlockState());
            }
         }
      }
   }

   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      // mist runs out over the ground and goes down wherever it can
      for (int s = -1; s <= 1; s += 2) {
         for (int i = 0; i < 3; i++) {
            double z = at.z + (level.random.nextDouble() * 2 - 1) * ring * 0.8;
            level.sendParticles(ParticleTypes.CLOUD, at.x + s * 0.4, at.y - ring + 0.3, z, 0, s * 0.6, -0.02, (level.random.nextDouble() - 0.5) * 0.4, 0.16);
         }
      }
   }

   // ---------------------------------------------------------------- shapes and pictures

   @Override
   protected void shape(String name, SculptProps s) {
      GateE3Shapes.shape(name, s);
   }

   @Override
   public List<String> shapes() {
      return GateE3Shapes.NAMES;
   }

   @Override
   public double reach(String shape) {
      return shape.equals("arch") ? 40.0 : 20.0;
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.2, 35, 180, -2), new View("bridge", 0, 0.2, 18, 180, -6), new View("side", 40, 4, 8, 118, 8), new View("over", 30, 26, 24, 140, 30), new View("bar", 1.5, 0.2, -7, 176, -2),
         new View("square", 4.5, 0.2, -16, 160, -14), new View("back", 0, 0.2, -30, 0, 0), new View("gorge", 4.5, 0.9, 8, 262, 6), new View("room", -3.4, -5, -1, 270, 6), new View("stair", 0, 1.5, 3, 125, 26),
         new View("bowl", 3, 0.5, -2, 180, 8, 12, "sett", GateE3Sett.BOWL), new View("buffet", 3, 0.5, -2, 180, 6, 14, "gutterling", GateE3Gutterling.BUFFET),
         new View("shove", 0, 0.5, -19, 180, 0, 18, "toll", GateE3Toll.SHOVE), new View("owed", 0, 0.5, -19, 180, 0, 22, "toll", GateE3Toll.OWED), new View("under", 0, 0.5, -19, 180, 6, 16, "toll", GateE3Toll.UNDER),
         new View("stuck", 0, 0.5, -19, 180, 0, 50, "toll", GateE3Toll.RISE));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      sett = FloorMob.type("ge3", "sett", GateE3Sett::new, 0.95F, 0.9F);
      gutterling = FloorMob.type("ge3", "gutterling", GateE3Gutterling::new, 0.8F, 1.5F);
      toll = FloorMob.type("ge3", "toll", GateE3Toll::new, 2.4F, 3.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(sett.get(), FloorMob.stats(0.9, 0.9, 0.26).build());
      event.put(gutterling.get(), FloorMob.stats(0.6, 0.8, 0.26).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).build());
      event.put(toll.get(), GateLord.lord(Rank.E, 1.5, 0.2).build());
   }

   @Override
   public int enemies() {
      return 8;
   }

   @Override
   public int areas() {
      return 1;
   }

   private FloorProp thing(GateStage stage, String name) {
      return stage.level.getEntity(stage.memory.getOrDefault(name, -1)) instanceof FloorProp prop ? prop : null;
   }

   @Override
   protected void begin(GateStage stage) {
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      int side = GateE3Bridge.stair(stage.arrangement);
      stage.memory.put("horse", stage.prop("horse", side * 0.1, -4.5, GateE3Bridge.PIERS[1] - 1, side * 24, 0, 0.8F, 0.9F, (horse, hunter) -> {
         if (horse.state() == 0) {
            horse.state(1);
            stage.sound(SoundEvents.WOOD_HIT, 0, -4.5, -2, 0.8F, 1.6F);
            stage.sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 0, -4.5, -2, 0.8F, 1.3F);
            stage.find(hunter);
         }
      }).getId());
      stage.memory.put("bar", stage.prop("bar", 6, 0, BAR + 0.75, 0, 0).getId());
      stage.memory.put("leans", stage.prop("toll", 0, 0, LEANS, 0, 0, 2.6F, 3.4F, (prop, hunter) -> {
         stage.sound(SoundEvents.SHIELD_BLOCK, 0, 2, LEANS, 1.0F, 0.6F);
      }).getId());
      this.shut(stage, true);
      if (stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      int setts = stage.count(5), gutters = stage.count(3);
      for (int i = 0; i < setts; i++) {
         double[] at = SETTS[stage.arrangement][i % 10];
         stage.add(1, sett.get(), at[0], 0, at[1], (float)(Sculpt.hash(i, 5, 7) * 360));
      }
      for (int i = 0; i < gutters; i++) {
         double[] at = GUTTERS[stage.arrangement][i % 6];
         stage.add(1, gutterling.get(), at[0], 2, at[1], at[0] > 0 ? 90 : -90);
      }
   }

   /** Nobody goes past the bar while it is down. */
   private void shut(GateStage stage, boolean shut) {
      for (int x = -5; x <= 5; x++) {
         for (int y = 0; y <= 3; y++) {
            stage.level.setBlock(stage.middle.offset(x, y, BAR), (shut ? Blocks.BARRIER : Blocks.AIR).defaultBlockState(), 3);
         }
      }
   }

   @Override
   protected void opened(GateStage stage) {
      stage.sound(SoundEvents.RAVAGER_AMBIENT, 0, 2, LEANS, 2.4F, 0.4F);
      FloorProp leans = this.thing(stage, "leans"), bar = this.thing(stage, "bar");
      if (leans != null) {
         // he takes his arms away, the bar goes up, and he goes down
         leans.state(1);
         leans.passing(110);
      }
      stage.after(24, () -> {
         if (bar != null) {
            bar.state(1);
         }
         stage.sound(SoundEvents.CHAIN_FALL, 5, 1, BAR, 2.0F, 0.7F);
         stage.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 5, 1, BAR, 2.0F, 0.5F);
      });
      stage.after(50, () -> this.shut(stage, false));
      stage.after(74, () -> stage.sound(SoundEvents.DEEPSLATE_BREAK, 0, 0, LEANS, 2.4F, 0.4F));
   }

   @Override
   protected void lord(GateStage stage) {
      FloorProp leans = this.thing(stage, "leans"), bar = this.thing(stage, "bar");
      if (leans != null) {
         leans.discard();
      }
      if (bar != null && bar.state() == 0) {
         bar.state(1);
      }
      this.shut(stage, false);
      stage.mood(GateE3Bridge.LORD);
      stage.lord(toll.get(), 0, 0, -25, 0);
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.sound(SoundEvents.RAVAGER_ROAR, 0, 3, -24, 2.4F, 0.4F);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      // never rolled at rank E; the trial can ask for it
      int all = stage.count(2 + wave / 2);
      for (int i = 0; i < all; i++) {
         FloorMob one;
         if (i % 3 == 2) {
            double[] at = GUTTERS[stage.arrangement][(i / 3 + wave) % 6];
            one = stage.add(stage.waveGroup(), gutterling.get(), at[0], 2, at[1], 180);
         } else {
            double[] at = SETTS[stage.arrangement][(i + wave * 2) % 10];
            one = stage.add(stage.waveGroup(), sett.get(), at[0], 0, at[1], 180);
         }
         if (one != null) {
            one.rouse();
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      GateE3Fight.of(stage).tick();
      this.ledges(stage);
      if (stage.won) {
         // for as long as the gate stays open nobody is left where there is no more way
         int gone = stage.memory.getOrDefault("gone", 0);
         if (gone > 0) {
            GateE3Fight.carry(stage, gone >= 3 ? GateE3Bridge.SOUTH - 0.2 : GateE3Bridge.GOES[gone - 1][1] - 1.0);
         }
         return;
      }
      if (stage.age % 110 == 20) {
         stage.sound(SoundEvents.WATER_AMBIENT, stage.level.random.nextInt(20) - 10, -20, 0, 1.6F, 0.6F);
      }
      if (stage.age % 170 == 90) {
         stage.sound(SoundEvents.ELYTRA_FLYING, stage.level.random.nextInt(60) - 30, 2, -4, 0.10F, 0.5F);
      }
      if (stage.age % 8 == 0) {
         // drops from the underside of the road
         int[] a = GateE3Bridge.ARCHES[stage.level.random.nextInt(3)];
         Vec3 at = stage.world(stage.level.random.nextInt(13) - 6, -3.6, a[1] + stage.level.random.nextInt(a[0] - a[1] + 1));
         stage.level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
      }
      if (stage.clear != GateRoll.Clear.HOLD && stage.age % 5 == 0) {
         this.rouse(stage);
      }
   }

   /** Whoever comes down on a ledge of the cliffs or on a pier's foot could not get up again: the mist takes them, and gives them back. */
   private void ledges(GateStage stage) {
      for (ServerPlayer hunter : stage.hunters()) {
         double x = stage.x(hunter.getX()), y = stage.y(hunter.getY()), z = stage.z(hunter.getZ());
         boolean keepers = y > -5.6 && Math.abs(z - GateE3Bridge.PIERS[1]) < 1.9 && Math.abs(x) < 8.2;
         if (y < -1.6 && y > this.fallBelow() && !keepers && hunter.onGround() && !hunter.isCreative()) {
            hunter.teleportTo(hunter.getX(), stage.world(0, this.fallBelow() - 1.5, 0).y, hunter.getZ());
         }
      }
   }

   /** Who wakes, and when: whoever is nearest to a hunter, never more at once than the plan says. */
   private void rouse(GateStage stage) {
      List<FloorMob> left = stage.group(1), asleep = left.stream().filter(FloorMob::asleep).toList();
      if (asleep.isEmpty()) {
         return;
      }
      if (!stage.memory.containsKey("begun")) {
         if (stage.hunters().stream().noneMatch(p -> stage.z(p.getZ()) < 25.0)) {
            return;
         }
         stage.memory.put("begun", stage.age);
      }
      int down = stage.count(5) + stage.count(3) - left.size(), awake = left.size() - asleep.size();
      int most = (down < 2 ? 2 : down < 5 ? 3 : 4) + 2 * (stage.party - 1);
      if (awake >= most || stage.age < stage.memory.getOrDefault("next", 0)) {
         return;
      }
      long above = left.stream().filter(m -> m instanceof GateE3Gutterling && !m.asleep()).count();
      FloorMob next = null;
      double best = 1.0E9;
      for (FloorMob one : asleep) {
         boolean flies = one instanceof GateE3Gutterling;
         if (flies && (above >= stage.party || awake == 0 && down == 0)) {
            continue;
         }
         for (ServerPlayer hunter : stage.hunters()) {
            double d = one.distanceTo(hunter) - (flies && above == 0 ? 8.0 : 0.0);
            if (d < best) {
               best = d;
               next = one;
            }
         }
      }
      if (next != null) {
         next.rouse();
         stage.memory.put("next", stage.age + (down == 0 ? 70 : 45));
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return GateE3Bridge.ENDING;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      if (t == 0) {
         stage.mood(GateE3Bridge.OPENS);
         stage.memory.put("gone", 0);
         double x = 0, z = -24, yaw = 0;
         if (stage.lord() != null) {
            x = Math.clamp(stage.x(stage.lord().getX()), -8.0, 8.0);
            z = Math.clamp(stage.z(stage.lord().getZ()), -28.0, -16.5);
            yaw = stage.lord().getYRot();
         }
         stage.prop("coins", x, 0, z, (float)yaw, 0);
         stage.sound(SoundEvents.DEEPSLATE_BREAK, x, 1, z, 3.0F, 0.4F);
      }
      if (t == 26 || t == 44 || t == 58) {
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0, 0, -22, 2.0F, 1.2F + t * 0.006F);
      }
      if (t % 5 == 0 && t < 40) {
         // the grating goes up
         BlockState air = Blocks.AIR.defaultBlockState();
         for (int x = -3; x <= 3; x++) {
            stage.level.setBlock(stage.middle.offset(x, t / 5, -37), stage.level.getBlockState(stage.middle.offset(x, t / 5, -37)).is(Blocks.IRON_BARS) ? air : stage.level.getBlockState(stage.middle.offset(x, t / 5, -37)), 3);
         }
         stage.sound(SoundEvents.CHAIN_STEP, 0, 3, -37, 2.0F, 0.6F);
      }
      for (int i = 0; i < 3; i++) {
         int goes = GateE3Bridge.LETS_GO[i], from = GateE3Bridge.GOES[i][0], to = GateE3Bridge.GOES[i][1];
         double mid = (from + to) / 2.0;
         if (t == goes - GateE3Bridge.GROANS) {
            // whoever is still south of its far end is taken up first
            stage.memory.put("gone", i + 1);
            stage.sound(SoundEvents.WARDEN_AGITATED, 0, -4, mid, 3.0F, 0.4F);
            stage.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 0, -2, mid, 3.0F, 0.4F);
         }
         if (t > goes - GateE3Bridge.GROANS && t < goes && t % 3 == 0) {
            Vec3 at = stage.world(0, 0.1, mid);
            stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBBLESTONE.defaultBlockState()), at.x, at.y, at.z, 24, 3.4, 0.1, (from - to) * 0.28, 0.03);
         }
         if (t == goes) {
            FloorProp arch = stage.prop("arch", 0, 0, mid, 0, from - to + 1);
            arch.passing(70);
            stage.sound(SoundEvents.GENERIC_EXPLODE.value(), 0, -4, mid, 3.0F, 0.5F);
         }
         // the lumps are drawn before the blocks go
         if (t == goes + 1) {
            GateE3Fight.letGo(stage, from, to);
            // what stood on it goes with it; the cart and the shelf are the art's business
            FloorProp stood = i == 0 ? null : this.thing(stage, i == 1 ? "horse" : "bar");
            if (stood != null) {
               stood.discard();
            }
         }
         if (t > goes && t < goes + 16 && t % 2 == 0) {
            Vec3 at = stage.world(0, -4 - (t - goes) * 0.4, mid);
            stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 10, 4.0, 1.5, (from - to) * 0.3, 0.01);
         }
         if (t == goes + 34) {
            stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0, -20, mid, 3.0F, 0.4F);
         }
      }
      if (t == 200 || t == 236) {
         stage.sound(SoundEvents.PARROT_AMBIENT, t == 200 ? 16 : -14, -2, -4, 1.4F, 1.5F);
      }
      if (t == 210) {
         stage.sound(SoundEvents.WATER_AMBIENT, 0, -8, -10, 2.4F, 0.9F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateE3Fight.forget(stage);
   }
}
