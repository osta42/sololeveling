package com.sololeveling;

import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate e7, The Blank Page (docs/gates/e7-blank-page.md): a picture nobody finished, and the drop of ink that has gone over
 * it ever since. Wet ink is black and shines and can be cut; dry ink is a finished drawing and cannot.
 */
public final class GateE7 extends GatePlan {
   /** Warnings: a teacher's pencil. Nothing else here is red. */
   static final int RED = 0xE02424;
   /** Beasts the Blot has drawn itself. */
   static final int DRAWN = 60;
   /** Moods, for the sky and the light: paper, ink all over it, and colour. */
   public static final int PAPER = 0, NIGHT = 1, DAY = 2;
   /** Ticks of the ending until the last colour has run in. */
   public static final int COLOURED = 190;

   private static DeferredHolder<EntityType<?>, EntityType<GateE7Beast.Scrawl>> scrawl;
   private static DeferredHolder<EntityType<?>, EntityType<GateE7Beast.Crosshatch>> crosshatch;
   private static DeferredHolder<EntityType<?>, EntityType<GateE7Beast.Nib>> nib;
   private static DeferredHolder<EntityType<?>, EntityType<GateE7Blot>> blot;
   private static final Map<GateStage, GateE7Ink> INKS = new StageMap<>();

   public GateE7() {
      super("e7", 0xE8E6E0);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:ink_sac", 8, 16), GateSpoils.e("minecraft:book", 4, 8), GateSpoils.e("supplementaries:antique_ink", 1, 2));
   }

   static EntityType<GateE7Beast.Scrawl> scrawl() {
      return scrawl.get();
   }

   /** The tick of the ending at which colour reaches this place: from the edges to the middle, and the castle by itself. */
   public static int when(double x, double z) {
      if (z < -31.0) {
         return 96 + (int)((x + 31.0) / 62.0 * 44.0);
      }
      double far = Math.max(Math.abs(x) / 31.0, z > GateE7Place.MIDDLE ? (z - GateE7Place.MIDDLE) / 45.0 : (GateE7Place.MIDDLE - z) / 17.0);
      return 20 + (int)((1.0 - Math.min(1.0, far)) * 160.0);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-31, -12, -42, 31, 40, 30);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 25);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateE7Place.TOP, GateE7Place.MIDDLE);
   }

   @Override
   public double lordReach() {
      return 12.0;
   }

   @Override
   public int fallBelow() {
      return -8;
   }

   /** There is nowhere to fall to here. */
   @Override
   public float fallCost() {
      return 0.0F;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return GateE7Place.inside(x, z);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE7Place.build(canvas, arrangement, false);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.SMOOTH_QUARTZ, Blocks.WHITE_CONCRETE, Blocks.BLACK_CONCRETE);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.SQUID_INK;
   }

   @Override
   public List<String> shapes() {
      return GateE7Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateE7Shapes.make(name, s);
   }

   @Override
   public double reach(String shape) {
      return shape.equals("spill") || shape.equals("blot") ? 30.0 : 20.0;
   }

   @Override
   public List<View> views() {
      double top = GateE7Place.TOP;
      return List.of(new View("entry", 0, 0, 25, 180, -6), new View("meadow", 4, 0, 15, 200, -6), new View("bridge", 0, 0, 12, 180, -6), new View("cottage", -5, 0, 20.5, 112, -4), new View("rise", 6, 1, 1, 170, -8),
         new View("castle", 0, top, -22, 180, -22), new View("bottle", 4, top, -10, 230, -6), new View("arena", 0, top, -4, 180, -6), new View("look-back", 0, top, -16, 0, 2), new View("west", 12, top, -14, 95, -6),
         new View("child", 16.5, 0, 25, 272, 0), new View("sky", 0, 0, 10, 215, -34), new View("above", 0, 26, 24, 180, 42),
         new View("scrawl", 0, top, -6, 180, 4, 6, "scrawl", FloorMob.REST), new View("crosshatch", 0, top, -6, 180, 4, 6, "crosshatch", FloorMob.REST), new View("nib", 0, top, -6, 180, 0, 6, "nib", FloorMob.REST),
         new View("blot", 0, top, -5, 180, -8, 8, "blot", FloorMob.REST), new View("blot-stroke", 0, top, -5, 180, -8, 14, "blot", GateE7Blot.STROKE), new View("blot-line", 0, top, -5, 180, -8, 30, "blot", GateE7Blot.LINE),
         new View("blot-spill", 0, top, -5, 180, -8, 30, "blot", GateE7Blot.SPILL), new View("blot-hollow", 0, top, -5, 180, -8, 40, "blot", GateE7Blot.HOLLOW));
   }

   // ---------------------------------------------------------------- who is here

   @Override
   protected void register() {
      scrawl = FloorMob.type("ge7", "scrawl", GateE7Beast.Scrawl::new, 0.9F, 1.4F);
      crosshatch = FloorMob.type("ge7", "crosshatch", GateE7Beast.Crosshatch::new, 1.3F, 1.5F);
      nib = FloorMob.type("ge7", "nib", GateE7Beast.Nib::new, 0.8F, 2.2F);
      blot = FloorMob.type("ge7", "blot", GateE7Blot::new, 1.4F, 3.7F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(scrawl.get(), FloorMob.stats(0.8, 0.8, 0.31).build());
      event.put(crosshatch.get(), FloorMob.stats(1.6, 1.1, 0.23).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
      event.put(nib.get(), FloorMob.stats(0.7, 0.8, 0.29).build());
      event.put(blot.get(), GateLord.lord(Rank.E, 1.5, 0.24).build());
   }

   @Override
   public int enemies() {
      return 8;
   }

   @Override
   public int areas() {
      return 3;
   }

   static GateE7Ink ink(GateStage stage) {
      return INKS.computeIfAbsent(stage, GateE7Ink::new);
   }

   @Override
   protected void ended(GateStage stage) {
      GateE7Ink ink = INKS.remove(stage);
      if (ink != null) {
         ink.forget();
      }
   }

   // ---------------------------------------------------------------- one visit

   @Override
   protected void begin(GateStage stage) {
      this.ended(stage);
      GateE7Ink ink = ink(stage);
      ink.hall = stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      double x = GateE7Place.CHILD_X, z = GateE7Place.CHILD_Z;
      ink.child = stage.prop("child", x, 0, z, 135, 0, 1.0F, 1.7F, (child, hunter) -> {
         if (child.state() == 0) {
            child.state(1);
            stage.sound(SoundEvents.PUFFER_FISH_BLOW_UP, x, 1, z, 0.8F, 1.6F);
            stage.sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), x, 1, z, 1.2F, 1.6F);
            stage.after(16, () -> stage.find(hunter));
         }
      });
      if (stage.clear != GateRoll.Clear.HOLD) {
         this.beasts(stage);
      }
   }

   /** 0 Scrawl, 1 Crosshatch, 2 Nib: who lies in each group. A larger party finds the same in turn. */
   private static final int[][] LIE = {{0, 0, 2}, {1, 0}, {1, 2, 0}};
   private static final int[] UPTO = {0, 3, 5, 8};

   private void beasts(GateStage stage) {
      int n = stage.count(8);
      for (int g = 0; g < 3; g++) {
         int many = Math.round(n * UPTO[g + 1] / 8.0F) - Math.round(n * UPTO[g] / 8.0F);
         double[] lair = GateE7Place.LAIRS[stage.arrangement][g];
         int spot = 0;
         for (int i = 0; i < many; i++) {
            double x = lair[0], z = lair[1];
            for (; spot < 90; spot++) {
               double a = spot * 2.39996 + 0.5 + g, r = 1.6 + 0.62 * Math.sqrt(spot * 5.0);
               x = lair[0] + Math.cos(a) * r;
               z = lair[1] + Math.sin(a) * r;
               if (GateE7Place.free(x, z, stage.arrangement) && z < 19.5 && GateE7Place.pool(x, z, stage.arrangement) < -0.9) {
                  spot++;
                  break;
               }
            }
            this.put(stage, g + 1, LIE[g][i % LIE[g].length], x, z, (float)(Math.toDegrees(Math.atan2(25.0 - z, -x)) - 90.0 + 70.0 * (Sculpt.hash(i, 3, 77 + g) - 0.5)));
         }
      }
   }

   private GateE7Beast put(GateStage stage, int group, int kind, double x, double z, float yaw) {
      double y = GateE7Place.stands(x, z, 1.3);
      return switch (kind) {
         case 1 -> stage.add(group, crosshatch.get(), x, y, z, yaw);
         case 2 -> stage.add(group, nib.get(), x, y, z, yaw);
         default -> stage.add(group, scrawl.get(), x, y, z, yaw);
      };
   }

   @Override
   protected void opened(GateStage stage) {
      stage.say("quiet");
   }

   @Override
   protected void lord(GateStage stage) {
      stage.lord(blot.get(), 0, GateE7Place.TOP, GateE7Place.MIDDLE, 0);
      stage.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 0, GateE7Place.TOP, GateE7Place.MIDDLE, 2.5F, 0.5F);
      stage.sound(SoundEvents.SLIME_SQUISH, 0, GateE7Place.TOP, GateE7Place.MIDDLE, 2.5F, 0.5F);
      ink(stage).mix();
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(NIGHT);
   }

   /** Rank E never rolls a hold; a trial may ask for one all the same. They peel themselves off the page round the pool. */
   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int n = Math.min(stage.count(2 + wave), stage.most());
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2.0 * i / n + wave;
         for (int k = 0; k < 14; k++, a += 0.4) {
            double x = Math.cos(a) * 9.0, z = GateE7Place.MIDDLE + Math.sin(a) * 9.0;
            if (GateE7Place.free(x, z, stage.arrangement)) {
               GateE7Beast one = this.put(stage, stage.waveGroup(), i % 3, x, z, 0.0F);
               if (one != null) {
                  one.rouse();
               }
               break;
            }
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      GateE7Ink ink = ink(stage);
      if (ink.hall == null || stage.won) {
         return;
      }
      ink.tick(stage.mood() == NIGHT);
      if (stage.age % 70 == 30) {
         double[] p = GateE7Place.POOLS[stage.arrangement][stage.age / 70 % 4];
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, p[0], 1, p[1], 0.8F, 0.6F);
      }
      if (stage.clear == GateRoll.Clear.HOLD || stage.age % 10 != 0) {
         return;
      }
      for (int g = 1; g <= 3; g++) {
         double[] lair = GateE7Place.LAIRS[stage.arrangement][g - 1];
         List<FloorMob> group = stage.group(g);
         if (!ink.woken[g] && (stage.near(lair[0], lair[1], g == 1 ? 8.5 : 10.0) || group.stream().anyMatch(m -> !m.asleep()))) {
            ink.woken[g] = true;
         }
         if (ink.woken[g]) {
            for (FloorMob one : group) {
               if (one.asleep() && stage.awake() < stage.most()) {
                  one.rouse();
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the end

   @Override
   public int endingTicks() {
      return 300;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateE7Ink ink = ink(stage);
      if (ink.hall == null) {
         return;
      }
      if (t == 0) {
         ink.dropAll();
         stage.mood(DAY);
         ink.hall.state(stage.arrangement | 2);
         if (stage.lord() != null) {
            // its pen falls out of its hand, and what is left of it stays: one full stop
            Vec3 at = stage.lord().position();
            stage.prop("stop", stage.x(at.x), GateE7Place.TOP, stage.z(at.z), stage.lord().getYRot(), 0).passing(COLOURED + 20);
         }
      }
      ink.run(t);
      if (t < COLOURED && t % 14 == 6) {
         double a = t * 0.9;
         stage.sound(SoundEvents.BRUSH_GENERIC, 14 * Math.cos(a), 1, 14 * Math.sin(a), 2.0F, 0.6F + 0.2F * (float)Sculpt.hash(t, 1, 7));
      }
      if (t < 60 && t % 9 == 4) {
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0, GateE7Place.TOP, GateE7Place.MIDDLE, 1.6F, 0.6F + t * 0.01F);
      }
      if (t == 96) {
         stage.sound(SoundEvents.BOOK_PAGE_TURN, 6, 10, GateE7Place.CASTLE, 6.0F, 0.5F);
      }
      if (t > 110 && t % 50 == 0) {
         int[] at = GateE7Place.BRIDGE[stage.arrangement];
         stage.sound(SoundEvents.WATER_AMBIENT, at[0], 0, at[1], 0.9F, 1.0F);
      }
      if (t == 170 && ink.child != null && ink.child.state() == 1) {
         ink.child.state(2);
      }
      // a bird
      if (t >= 190 && t < 286 && t % 3 == 0 && Sculpt.hash(t / 24, t % 24, 91) > 0.55) {
         stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), -12, GateE7Place.TOP + 10, -8, 0.8F, 1.5F + 0.5F * (float)Sculpt.hash(t, 5, 91));
      }
   }
}
