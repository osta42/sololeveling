package com.sololeveling;

import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate e8, The Fox Wedding (docs/gates/e8-fox-wedding.md): rain in the sunshine, foxes in wedding clothes, and a Groom whose
 * shadow is a man's.
 */
public final class GateE8 extends GatePlan {
   /** Warnings: vermilion. Nothing else here is. */
   static final int RED = 0xFF4A2A;
   /** The Groom's likenesses. */
   static final int OTHERS = 60;
   /** Moods: rain in the sun, the Second Cup, and after the rain. */
   public static final int SHOWER = 0, AMBER = 1, CLEAR = 2;
   /** The ending: when the rain begins to slow, when it hangs, when the drops go out; when the two shadows leave. */
   public static final int SLOWS = 50, HANGS = 104, GONE = 160, LEAVE = 96, CLEARS = 140;

   private static DeferredHolder<EntityType<?>, EntityType<GateE8Guest.Linkboy>> linkboy;
   private static DeferredHolder<EntityType<?>, EntityType<GateE8Guest.Rainkeeper>> rainkeeper;
   private static DeferredHolder<EntityType<?>, EntityType<GateE8Guest.Dowry>> dowry;
   private static DeferredHolder<EntityType<?>, EntityType<GateE8Groom>> groom;
   private static DeferredHolder<EntityType<?>, EntityType<GateE8Double>> other;

   /** What is kept of one visit. */
   private static final class Feast {
      FloorProp hall, litter, stone;
      final boolean[] woken = new boolean[4];
      Vec3 fell;
   }

   private static final Map<GateStage, Feast> FEASTS = new StageMap<>();

   public GateE8() {
      super("e8", 0xF0C468);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:sweet_berries", 16, 32), GateSpoils.e("minecraft:red_candle", 4, 8), GateSpoils.e("minecraft:cake", 1, 1));
   }

   static EntityType<GateE8Double> other() {
      return other.get();
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-31, -22, -42, 31, 54, 31);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 25);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateE8Place.TOP, GateE8Place.MIDDLE);
   }

   @Override
   public double lordReach() {
      return 11.0;
   }

   @Override
   public int fallBelow() {
      return -9;
   }

   /** There is nowhere to fall to here. */
   @Override
   public float fallCost() {
      return 0.0F;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return GateE8Place.inside(x, z);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE8Place.build(canvas, arrangement);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.STRIPPED_SPRUCE_WOOD, Blocks.MOSSY_COBBLESTONE, Blocks.HAY_BLOCK);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.FALLING_WATER;
   }

   @Override
   public List<String> shapes() {
      return GateE8Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateE8Shapes.make(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "groom", "pair", "guest", "him" -> 40.0;
         case "gust", "hop" -> 24.0;
         default -> 20.0;
      };
   }

   @Override
   public List<View> views() {
      double top = GateE8Place.TOP;
      return List.of(new View("entry", 0, 0, 25, 180, -6), new View("rope", 2.6, 0, 20, 185, -10), new View("bridge", -4, 0, 13, 205, 2), new View("rise", 6, top, -2.6, 165, -6), new View("arena", 0, top, -4, 180, -4),
         new View("arena-above", 4.5, top + 6, -2.5, 172, 20), new View("litter", -1.4, top, -19.5, 160, -4), new View("tree", 0, top, -15, 194, -16), new View("open", 6, top, -14, 270, -2), new View("sun", 5, top, -13, 119, -16), new View("look-back", 0, top, -21.5, 0, 0),
         new View("brook", -12, 0, 10.5, 250, 6), new View("odd", -12, 0, 17.5, 128, 8), new View("bow", 6, top, -17, 300, -12), new View("above", 0, 30, 30, 180, 40),
         new View("linkboy", 0, top, -6, 180, 4, 6, "linkboy", FloorMob.REST), new View("rainkeeper", 0, top, -6, 180, 4, 6, "rainkeeper", FloorMob.REST), new View("dowry", 0, top, -6, 180, 4, 6, "dowry", FloorMob.REST),
         new View("groom", 0, top, -5, 180, 0, 8, "groom", FloorMob.REST), new View("groom-turns", 0, top, -5, 180, 0, 13, "groom", GateE8Groom.TURNS), new View("groom-gust", 0, top, -5, 180, 0, 22, "groom", GateE8Groom.GUST),
         new View("groom-three", 0, top, -5, 180, 6, 30, "groom", GateE8Groom.THREE), new View("groom-caught", 0, top, -5, 180, 6, 30, "groom", GateE8Groom.CAUGHT));
   }

   // ---------------------------------------------------------------- who is here

   @Override
   protected void register() {
      linkboy = FloorMob.type("ge8", "linkboy", GateE8Guest.Linkboy::new, 0.8F, 1.8F);
      rainkeeper = FloorMob.type("ge8", "rainkeeper", GateE8Guest.Rainkeeper::new, 0.9F, 2.1F);
      dowry = FloorMob.type("ge8", "dowry", GateE8Guest.Dowry::new, 1.5F, 1.9F);
      groom = FloorMob.type("ge8", "groom", GateE8Groom::new, 1.3F, 3.6F);
      other = FloorMob.type("ge8", "other", GateE8Double::new, 1.3F, 3.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(linkboy.get(), FloorMob.stats(0.8, 0.8, 0.30).build());
      event.put(rainkeeper.get(), FloorMob.stats(1.0, 0.9, 0.25).build());
      event.put(dowry.get(), FloorMob.stats(1.7, 1.1, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).build());
      event.put(groom.get(), GateLord.lord(Rank.E, 1.5, 0.25).build());
      event.put(other.get(), FloorMob.stats(1.0, 1.1, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
   }

   @Override
   public int enemies() {
      return 8;
   }

   @Override
   public int areas() {
      return 3;
   }

   private static Feast feast(GateStage stage) {
      return FEASTS.computeIfAbsent(stage, s -> new Feast());
   }

   @Override
   protected void ended(GateStage stage) {
      FEASTS.remove(stage);
   }

   // ---------------------------------------------------------------- one visit

   @Override
   protected void begin(GateStage stage) {
      this.ended(stage);
      Feast feast = feast(stage);
      feast.hall = stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      feast.litter = stage.prop("litter", GateE8Place.LITTER_X, GateE8Place.TOP, GateE8Place.LITTER_Z, 0, 0);
      double[] at = GateE8Place.STONES[stage.arrangement][0];
      double y = GateE8Place.feet(at[0], at[1], stage.arrangement);
      feast.stone = stage.prop("stone", at[0], y, at[1], (float)at[2], 0, 1.2F, 2.6F, (stone, hunter) -> {
         if (stone.state() == 0) {
            stone.state(1);
            stage.sound(SoundEvents.SOUL_ESCAPE.value(), at[0], y + 1, at[1], 1.6F, 1.2F);
            stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), at[0], y + 1, at[1], 1.2F, 0.8F);
            stage.after(16, () -> stage.find(hunter));
         }
      });
      if (stage.clear != GateRoll.Clear.HOLD) {
         this.guests(stage);
      }
   }

   /** 0 Linkboy, 1 Rainkeeper, 2 Dowry: who stands in each file, from its head. A larger party finds the same in turn. */
   private static final int[][] WHO = {{0, 0, 1}, {1, 2}, {0, 1, 0}};
   private static final int[] UPTO = {0, 3, 5, 8};

   private void guests(GateStage stage) {
      int n = stage.count(8);
      for (int g = 0; g < 3; g++) {
         int many = Math.round(n * UPTO[g + 1] / 8.0F) - Math.round(n * UPTO[g] / 8.0F);
         double[] file = GateE8Place.FILES[stage.arrangement][g];
         double a = Math.toRadians(file[2]), ax = -Math.sin(a), az = Math.cos(a);
         int spot = 0;
         for (int i = 0; i < many; i++) {
            double x = file[0], z = file[1];
            for (; spot < 40; spot++) {
               // two and two, the pairs one behind another
               double back = (spot / 2) * -2.6 + 1.3, off = (spot % 2 * 2 - 1) * (spot >= 12 ? 3.4 : 1.3);
               x = file[0] + ax * back - az * off;
               z = file[1] + az * back + ax * off;
               if (GateE8Place.free(x, z, stage.arrangement) && z < 19.0 && Math.abs(z - GateE8Place.brook(x)) > 2.4) {
                  spot++;
                  break;
               }
            }
            this.put(stage, g + 1, WHO[g][i % WHO[g].length], x, z, (float)file[2]);
         }
      }
   }

   private GateE8Guest put(GateStage stage, int group, int kind, double x, double z, float yaw) {
      return switch (kind) {
         case 1 -> stage.add(group, rainkeeper.get(), x, GateE8Place.stands(x, z, 0.9, stage.arrangement), z, yaw);
         case 2 -> stage.add(group, dowry.get(), x, GateE8Place.stands(x, z, 1.5, stage.arrangement), z, yaw);
         default -> stage.add(group, linkboy.get(), x, GateE8Place.stands(x, z, 0.8, stage.arrangement), z, yaw);
      };
   }

   @Override
   protected void opened(GateStage stage) {
      stage.say("quiet");
   }

   @Override
   protected void lord(GateStage stage) {
      stage.lord(groom.get(), 0, GateE8Place.TOP, GateE8Place.MIDDLE, 0);
      stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 0, GateE8Place.TOP, GateE8Place.MIDDLE, 3.0F, 0.5F);
      stage.after(20, () -> stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 0, GateE8Place.TOP, GateE8Place.MIDDLE, 3.0F, 0.5F));
      stage.after(38, () -> stage.sound(SoundEvents.WOOD_BREAK, 0, GateE8Place.TOP + 3, GateE8Place.MIDDLE, 2.5F, 1.4F));
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(AMBER);
   }

   /** Rank E never rolls a hold; a trial may ask for one all the same. Guests come out between the trees. */
   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int n = Math.min(stage.count(2 + wave), stage.most());
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2.0 * i / n + wave;
         for (int k = 0; k < 14; k++, a += 0.4) {
            double x = Math.cos(a) * 11.0, z = GateE8Place.MIDDLE + Math.sin(a) * 11.0;
            if (GateE8Place.free(x, z, stage.arrangement)) {
               GateE8Guest one = this.put(stage, stage.waveGroup(), i % 5 == 4 ? 2 : i % 2, x, z, (float)Math.toDegrees(a) + 90.0F);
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
      Feast feast = feast(stage);
      if (feast.hall == null) {
         return;
      }
      if (!stage.won) {
         this.rains(stage, stage.age, 1.0F);
         if (stage.age % 60 == 20) {
            stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), GateE8Place.LITTER_X, GateE8Place.TOP, GateE8Place.LITTER_Z, 1.2F, 0.5F);
         }
      }
      if (stage.won || stage.clear == GateRoll.Clear.HOLD || stage.age % 10 != 0) {
         return;
      }
      for (int g = 1; g <= 3; g++) {
         double[] file = GateE8Place.FILES[stage.arrangement][g - 1];
         List<FloorMob> group = stage.group(g);
         if (!feast.woken[g] && (stage.near(file[0], file[1], 7.5) || group.stream().anyMatch(m -> !m.asleep()))) {
            feast.woken[g] = true;
         }
         if (feast.woken[g]) {
            for (FloorMob one : group) {
               if (one.asleep() && stage.awake() < stage.most()) {
                  one.rouse();
               }
            }
         }
      }
   }

   /** Rain heard, and seen to splash round each hunter. */
   private void rains(GateStage stage, int t, float loud) {
      if (t % 3 == 0) {
         for (ServerPlayer player : stage.everyone()) {
            for (int i = 0; i < 4; i++) {
               double x = stage.x(player.getX()) + (stage.level.random.nextDouble() - 0.5) * 16, z = stage.z(player.getZ()) + (stage.level.random.nextDouble() - 0.5) * 16;
               Vec3 at = stage.world(x, GateE8Place.stands(x, z, 0.1, stage.arrangement) + 0.05, z);
               stage.level.sendParticles(player, ParticleTypes.RAIN, false, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }
      if (t % 24 == 0) {
         for (ServerPlayer player : stage.everyone()) {
            stage.sound(SoundEvents.WEATHER_RAIN, stage.x(player.getX()), stage.y(player.getY()) + 6, stage.z(player.getZ()), 0.35F * loud, 1.1F);
         }
      }
   }

   // ---------------------------------------------------------------- the end

   @Override
   public int endingTicks() {
      return 260;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Feast feast = feast(stage);
      if (feast.hall == null) {
         return;
      }
      double lx = GateE8Place.LITTER_X + 1.2, lz = GateE8Place.LITTER_Z + 3.4, top = GateE8Place.TOP;
      if (t == 0) {
         feast.hall.state(stage.arrangement | 2);
         Vec3 at = stage.lord() == null ? stage.world(0, top, GateE8Place.MIDDLE) : stage.lord().position();
         double x = stage.x(at.x), z = stage.z(at.z);
         // his shadow is still there. It goes to the litter: how far, in tenths of a block
         stage.prop("him", x, top, z, (float)Math.toDegrees(Math.atan2(lz - z, lx - x)) - 90.0F, (int)Math.round(Math.hypot(lx - x, lz - z) * 10)).passing(LEAVE + 1);
      }
      if (t < SLOWS) {
         this.rains(stage, t, 1.0F);
      } else if (t < HANGS - 14 && t % 24 == 0) {
         this.rains(stage, t, 0.5F);
      }
      if (t == 8 || t == 40) {
         stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 0, top, GateE8Place.MIDDLE, 2.0F, 0.5F);
      }
      if (t == 76) {
         feast.litter.state(1);
         stage.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN, GateE8Place.LITTER_X, top + 1, GateE8Place.LITTER_Z, 1.6F, 0.7F);
      }
      if (t == LEAVE) {
         stage.prop("pair", lx, top, lz, 0, 0).passing(150);
      }
      if (t == HANGS) {
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, top + 4, GateE8Place.MIDDLE, 3.0F, 1.2F);
      }
      if (t == CLEARS) {
         stage.mood(CLEAR);
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0, top + 4, GateE8Place.MIDDLE, 3.0F, 0.7F);
      }
      if (t >= 160 && t <= 200 && t % 8 == 0) {
         // the guests, as they are
         int i = (t - 160) / 8;
         double x = -10 + 2.6 * i, z = i % 2 == 0 ? -6.5 : -20.5 + i;
         stage.prop("guest", x, GateE8Place.feet(x, z, stage.arrangement), z, (float)-GateE8Place.AWAY + (i - 2.5F) * 3, i).passing(90);
         if (i % 2 == 0) {
            stage.sound(SoundEvents.FOX_AMBIENT, x, top, z, 1.4F, 1.1F);
         }
      }
      if (t >= 150 && t % 4 == 0 && Sculpt.hash(t / 20, t % 20, 91) > 0.6) {
         stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 10, top + 12, -20, 0.7F, 1.5F + 0.5F * (float)Sculpt.hash(t, 5, 91));
      }
   }
}
