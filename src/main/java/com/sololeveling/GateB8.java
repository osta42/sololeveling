package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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
 * Gate b8, the Obsidian Flower (docs/gates/b8-obsidian-flower.md): an eruption that stopped as it opened, and the people who took it for
 * a flower. Its Lord is the pack's Basalt Wyvern; its heart, its petals and its garden are the gate's.
 */
public final class GateB8 extends GatePlan {
   /** Moods: it stands open; its heart is awake; over. */
   public static final int NIGHT = 0, AWAKE = 1, MORNING = 2;
   /** Ticks into the ending: the heart goes out, the petals let go, one after another; the hill is green. */
   public static final int DIES = 10, FALLS = 50, EACH = 11, LEANS = 46;
   static final String WYVERN = "threateningly_mobs:basalt_wyvern";
   private static DeferredHolder<EntityType<?>, EntityType<GateB8Folk.Pruner>> pruner;
   private static DeferredHolder<EntityType<?>, EntityType<GateB8Folk.Waterer>> waterer;
   private static DeferredHolder<EntityType<?>, EntityType<GateB8Folk.Bulb>> bulb;
   private static DeferredHolder<EntityType<?>, EntityType<GateB8Folk.Gardener>> gardener;
   private static DeferredHolder<EntityType<?>, EntityType<GateB8Bee>> bee;

   public GateB8() {
      super("b8", 0xFF6A2A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:obsidian", 24, 48), GateSpoils.e("minecraft:magma_block", 32, 48));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-62, -36, -62, 62, 44, 69);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, GateB8Place.LOW, 65);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 0);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, 5);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateB8Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.OBSIDIAN, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.GILDED_BLACKSTONE);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.ASH;
   }

   /** Ash out of its ring; and now and then, wrongly, a petal of a cherry tree. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      level.sendParticles(ParticleTypes.ASH, at.x, at.y, at.z, 6, ring * 0.4, ring * 0.4, ring * 0.4, 0);
      if (now % 60 < 5) {
         level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x, at.y + ring * 0.3, at.z, 2, ring * 0.3, 0.2, ring * 0.3, 0);
      }
   }

   @Override
   public int fallBelow() {
      return -26;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateB8Place.of(stage.arrangement).safe(x, y, z);
   }

   /** The cup, the road and the cellar's roof are not dug away. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return Math.hypot(at.getX(), at.getZ()) > 51 && at.getY() >= GateB8Place.LOW - 1;
   }

   @Override
   public double lordReach() {
      return 20.0;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateB8Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateB8Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return shape.startsWith("leaf") ? 200.0 : shape.equals("core") || shape.equals("petal") || shape.equals("bud") ? 90.0 : 40.0;
   }

   @Override
   public List<View> views() {
      return List.of(new View("arrive", 0, -19.5, 65, 180, -24), new View("road", 14, -18, 49, 285, -6), new View("garden", 33, -13.5, 33, 250, 2), new View("shed", 44, -13.5, 18, 170, 0), new View("slope", 44, -10.5, -10, 160, -6), new View("terrace", 20, -3.5, -40, 80, 0),
         new View("glass", 9, -3.5, -36, 150, -4), new View("inside", 7, -3.5, -46, 90, 0), new View("bud", 5, -3.5, -40, 28, -14), new View("heart", 0, 0.5, -23, 0, -8), new View("up", 8, 0.5, 8, 135, -40), new View("cellar", 6, -13.5, -3, 60, -4), new View("tunnel", 30, -13.5, 11, 110, 0),
         new View("high", 50, 34, 56, 138, 30), new View("over", 1, 44, 34, 180, 52),
         new View("snip", 0, 0.5, 8, 180, 0, 12, "pruner", GateB8Folk.Pruner.SNIP), new View("lop", 0, 0.5, 8, 180, 0, 13, "pruner", GateB8Folk.Pruner.LOP), new View("pour", 0, 0.5, 8, 180, 0, 13, "waterer", GateB8Folk.Waterer.POUR), new View("spray", 0, 0.5, 8, 180, 0, 18, "waterer", GateB8Folk.Waterer.SPRAY),
         new View("roll", 0, 0.5, 8, 180, 0, 26, "bulb", GateB8Folk.Bulb.ROLL), new View("spit", 0, 0.5, 8, 180, 0, 17, "bulb", GateB8Folk.Bulb.SPIT), new View("rake", 0, 0.5, 9, 180, -6, 16, "gardener", GateB8Folk.Gardener.RAKE), new View("dibble", 0, 0.5, 9, 180, -6, 16, "gardener", GateB8Folk.Gardener.DIBBLE), new View("harrow", 0, 0.5, 9, 180, -6, 28, "gardener", GateB8Folk.Gardener.HARROW),
         new View("sting", 0, 0.5, 11, 180, -10, 20, "bee", GateB8Bee.STING), new View("swipe", 0, 0.5, 11, 180, -10, 14, "bee", GateB8Bee.SWIPE), new View("drop", 0, 0.5, 11, 180, -10, 14, "bee", GateB8Bee.DROP), new View("fan", 0, 0.5, 11, 180, -10, 34, "bee", GateB8Bee.FAN),
         new View("pollen", 0, 0.5, 11, 180, -10, 11, "bee", GateB8Bee.POLLEN), new View("charge", 0, 0.5, 11, 180, -10, 30, "bee", GateB8Bee.CHARGE));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      pruner = FloorMob.type("gb8", "pruner", GateB8Folk.Pruner::new, 0.75F, 2.2F);
      waterer = FloorMob.type("gb8", "waterer", GateB8Folk.Waterer::new, 0.85F, 1.95F);
      bulb = FloorMob.type("gb8", "bulb", GateB8Folk.Bulb::new, 1.1F, 1.3F);
      gardener = FloorMob.type("gb8", "gardener", GateB8Folk.Gardener::new, 1.3F, 3.3F);
      bee = FloorMob.type("gb8", "bee", GateB8Bee::new, 2.4F, 5.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(pruner.get(), FloorMob.stats(1.0, 1.0, 0.30).build());
      event.put(waterer.get(), FloorMob.stats(1.1, 1.0, 0.24).build());
      event.put(bulb.get(), FloorMob.stats(1.1, 1.0, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
      event.put(gardener.get(), FloorMob.stats(6.5, 1.35, 0.26).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).build());
      event.put(bee.get(), GateLord.lord(Rank.B, 1.6, 0.27).build());
   }

   @Override
   public int enemies() {
      return 18;
   }

   @Override
   public int sight() {
      return 11;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateB8Bloom f = new GateB8Bloom(stage);
      GateB8Place place = f.place;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      f.core = stage.prop("core", 0, 0, 0, 0, GateB8Bloom.RESTS);
      f.grow();
      // eight great petals on the cup, each a little different; none over the way in
      for (int i = 0; i < 8; i++) {
         double turn = 22.5 + i * 45;
         double[] at = place.at(turn, 29.2);
         f.outer.add(stage.prop("leaf" + i % 2, at[0], 4, at[1], GateB8Bloom.yaw(at[0], at[1]), 0));
      }
      f.bud = stage.prop("bud", 0, -2, -31, 180, 0);
      for (int i = 0; i < 9; i++) {
         double[] at = place.at(52 + i * 4.9 + (i > 3 ? 3 : 0), i % 2 == 0 ? 39.4 : 51);
         f.flowers.add(stage.prop("flower", at[0], GateB8Place.GARDEN, at[1], i * 77, 0));
      }
      double[] d = place.daisy();
      f.daisy = stage.prop("daisy", d[0], d[1], d[2], GateB8Bloom.yaw(-d[0], -d[2]), 0, 1.4F, 1.4F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.BONE_MEAL_USE, d[0], d[1] + 1, d[2], 1.6F, 1.0F);
            stage.say("daisy");
            stage.find(hunter);
         }
      });
      if (hold) {
         f.open();
         f.tree = stage.prop("tree", 0, 0, 5, 0, 20);
         return;
      }
      if (hunt) {
         f.open();
      } else {
         f.shut();
      }
      int[] k = {0};
      this.garden(stage, f, pruner.get(), stage.count(hunt ? 2 : 3), k);
      this.garden(stage, f, bulb.get(), stage.count(hunt ? 1 : 2), k);
      this.garden(stage, f, waterer.get(), stage.count(hunt ? 1 : 2), k);
      k[0] = 0;
      this.terrace(stage, pruner.get(), stage.count(hunt ? 1 : 3), k);
      this.terrace(stage, waterer.get(), stage.count(hunt ? 1 : 2), k);
      this.terrace(stage, bulb.get(), stage.count(hunt ? 1 : 3), k);
      if (!hunt) {
         for (int i = 0; i < stage.elites(1); i++) {
            stage.add(2, gardener.get(), i == 0 ? 0 : 14 * place.side, GateB8Place.HOUSE, -39, 90 * place.side);
         }
      }
   }

   private void garden(GateStage stage, GateB8Bloom f, EntityType<? extends FloorMob> type, int count, int[] k) {
      for (int i = 0; i < count; i++, k[0]++) {
         double[] at = f.place.at(56 + k[0] * 9.7 % 32, 43.4 + k[0] * 2.3 % 4);
         stage.add(1, type, at[0], GateB8Place.GARDEN, at[1], GateB8Bloom.yaw(-at[0], 53 - at[1]));
      }
   }

   private void terrace(GateStage stage, EntityType<? extends FloorMob> type, int count, int[] k) {
      double[][] spots = {{-6, -39}, {7, -38.5}, {-11, -39.5}, {13, -40}, {3, -40}, {-3, -38}, {-15, -41}, {16, -42}, {10, -39}, {-8, -40}, {5, -38}, {-13, -43}, {13, -44}, {-18, -39}};
      for (int i = 0; i < count; i++, k[0]++) {
         double[] at = spots[k[0] % spots.length];
         stage.add(2, type, at[0] * GateB8Place.of(stage.arrangement).side, GateB8Place.HOUSE, at[1], 90 * GateB8Place.of(stage.arrangement).side);
      }
   }

   /** Two bulbs come up out of the floor of the heart. */
   static void seeds(GateStage stage, int many) {
      for (int i = 0; i < many; i++) {
         double a = i * 2.4 + stage.age, x = 19 * Math.sin(a), z = 19 * Math.cos(a);
         stage.after(1 + i * 10, () -> {
            if (!stage.won) {
               FloorMob one = stage.add(8, bulb.get(), x, 0, z, GateB8Bloom.yaw(-x, -z));
               if (one != null) {
                  GateStage.worthless(one);
                  one.rouse();
               }
               Vec3 at = stage.world(x, 0.4, z);
               Fx.shards(stage.level, at.x, at.y, at.z, 24, 1, 0.4, 0x3A3046);
               stage.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, x, 0, z, 2.0F, 0.6F);
            }
         });
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateB8Bloom f = GateB8Bloom.of(stage);
      if (f == null) {
         return;
      }
      int two = stage.elites(1) > 1 ? 1 : 0;
      int[] n = switch (wave) {
         case 1 -> new int[] {3, 0, 0, 0};
         case 2 -> new int[] {2, 1, 1, 0};
         case 3 -> new int[] {1, 0, 3, 0};
         case 4 -> new int[] {2, 2, 0, 0};
         case 5 -> new int[] {2, 1, 2, 0};
         default -> new int[] {2, 0, 0, 1 + two};
      };
      int put = 0;
      for (int kind = 0; kind < 4; kind++) {
         EntityType<? extends FloorMob> type = kind == 0 ? pruner.get() : kind == 1 ? waterer.get() : kind == 2 ? bulb.get() : gardener.get();
         int count = kind == 3 ? n[kind] : stage.count(n[kind]);
         for (int i = 0; i < count; i++, put++) {
            // in through the cup from the terrace
            FloorMob mob = stage.add(stage.waveGroup(), type, (put % 3 - 1) * 5, 0, -20 - put / 3 * 2.1, 0);
            if (mob != null) {
               mob.rouse();
            }
         }
      }
      stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 3, -28, 5.0F, 0.5F + wave * 0.05F);
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateB8Bloom f = GateB8Bloom.of(stage);
      if (f == null) {
         return;
      }
      f.open();
      double z = stage.clear == GateRoll.Clear.HOLD ? -8 : 7;
      float yaw = stage.clear == GateRoll.Clear.HOLD ? 0 : 180;
      if (stage.lord(WYVERN, 0, 0, z, yaw) == null) {
         stage.lord(bee.get(), 0, 0, z, yaw);
      }
      stage.mood(AWAKE);
      stage.sound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 0, 1, 0, 6.0F, 0.4F);
      for (int i = 0; i < 6; i++) {
         double r = 3 + i * 4;
         stage.after(1 + i * 5, () -> {
            Vec3 at = stage.world(0, 0.2, 0);
            DeepBoss.circle(stage.level, at.x, at.y, at.z, r, GateB8Bloom.EMBER, (int)(r * 8));
         });
      }
   }

   @Override
   protected void opened(GateStage stage) {
      GateB8Bloom f = GateB8Bloom.of(stage);
      if (f != null) {
         f.open();
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateB8Bloom f = GateB8Bloom.of(stage);
      if (f != null) {
         f.phase(phase);
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateB8Bloom f = GateB8Bloom.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0 && stage.clear != GateRoll.Clear.HOLD) {
         f.call(1, f.place.garden(), 19);
         f.call(2, f.place.terrace(), 21);
      }
      if (f.tree != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.tree.state() != left) {
            f.tree.state(left);
         }
      }
      if (stage.age % 9 == 0) {
         double a = stage.level.random.nextDouble() * Math.PI * 2, r = 55 * Math.sqrt(stage.level.random.nextDouble());
         Vec3 at = stage.world(Math.sin(a) * r, 4 + 12 * stage.level.random.nextDouble(), Math.cos(a) * r);
         stage.level.sendParticles(stage.age % 27 == 0 ? ParticleTypes.LAVA : ParticleTypes.ASH, at.x, at.y, at.z, stage.age % 27 == 0 ? 2 : 16, 6, 4, 6, 0);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 270;
   }

   /** Its heart goes out. The petals fall outward one by one, the crust lets go, and it was only a hill. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateB8Bloom f = GateB8Bloom.of(stage);
      if (f == null) {
         return;
      }
      if (t == 0) {
         f.open();
      }
      if (t == DIES) {
         f.core.state(GateB8Bloom.OUT);
         stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, 1, 0, 5.0F, 0.5F);
      }
      if (t >= FALLS && (t - FALLS) % EACH == 0 && (t - FALLS) / EACH < 8) {
         // from the side of the way in, by turns to both sides
         int k = (t - FALLS) / EACH;
         FloorProp leaf = f.outer.get(k % 2 == 0 ? (4 + k / 2) % 8 : 3 - k / 2);
         leaf.state(1);
         stage.sound(SoundEvents.GRINDSTONE_USE, stage.x(leaf.getX()), 8, stage.z(leaf.getZ()), 5.0F, 0.4F);
         stage.after(LEANS, () -> stage.sound(SoundEvents.GLASS_BREAK, stage.x(leaf.getX()) * 1.4, 0, stage.z(leaf.getZ()) * 1.4, 7.0F, 0.4F + 0.05F * k));
      }
      if (t == FALLS) {
         stage.mood(MORNING);
         for (GateB8Bloom.Petal petal : f.petals) {
            petal.prop.state(GateB8Bloom.SHATTERED);
         }
         stage.sound(SoundEvents.GLASS_BREAK, 0, 2, 0, 5.0F, 0.6F);
         f.bud.state(2);
      }
      if (t > FALLS + 30 && t <= FALLS + 190) {
         // the green runs out from the middle, down the hill
         int k = t - FALLS - 31;
         double from = k * 62 / 160.0, to = (k + 1) * 62 / 160.0;
         int e = (int)Math.ceil(to);
         for (int x = -e; x <= e; x++) {
            for (int z = -e; z <= e; z++) {
               double r = Math.hypot(x, z);
               if (r >= from && r < to) {
                  f.place.green(x, z, (at, block) -> stage.level.setBlock(stage.middle.offset(at), block.defaultBlockState(), 2));
               }
            }
         }
         if (t % 14 == 0) {
            Vec3 at = stage.world(0, 1, 0);
            stage.sound(SoundEvents.MOSS_PLACE, 0, 1, 0, 5.0F, 0.7F);
            stage.level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x, at.y + 9, at.z, 26, 14, 3, 14, 0);
         }
      }
      if (t == FALLS + 110) {
         // somebody has been waiting for this
         for (FloorProp flower : f.flowers) {
            flower.state(1);
         }
         stage.sound(SoundEvents.BEE_LOOP, 0, 2, 0, 4.0F, 1.0F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateB8Bloom.forget(stage);
   }
}
