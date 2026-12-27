package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate c4, the Thunder Herd (docs/gates/c4-thunder-herd.md): a gold steppe in a ring of storm, and the storm is a herd that somebody will not
 * let go. It runs on its roads only, the road says so first, and it does not ask whose side anybody is on.
 */
public final class GateC4 extends GatePlan {
   /** Moods, for sky and light: the storm that cannot pass; the time runs out; the ring opens; the evening behind it. */
   public static final int STORM = 0, LATE = 1, OPENS = 2, EVENING = 3;
   /** Blocks a tick the herd runs. */
   public static final double SPEED = 1.6;
   /** Ticks into the ending. */
   static final int PRINTS = 56, HERD = 92, CALF = 158, CLEAR = 176, GREEN = 200;
   private static final ResourceKey<Biome> GOLD = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_c4")),
      RAIN = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_c4_rain"));
   private static final int TILES = 16;
   private static DeferredHolder<EntityType<?>, EntityType<GateC4Folk.Heeler>> heeler;
   private static DeferredHolder<EntityType<?>, EntityType<GateC4Folk.Rodbearer>> rodbearer;
   private static DeferredHolder<EntityType<?>, EntityType<GateC4Folk.Thunderhead>> thunderhead;
   private static DeferredHolder<EntityType<?>, EntityType<GateC4Drover>> drover;

   public GateC4() {
      super("c4", 0xF0C060);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:leather", 16, 32), GateSpoils.e("minecraft:lightning_rod", 6, 12), GateSpoils.e("runes:lightning_stone", 8, 16));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-58, -6, -60, 58, 18, 56);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 42);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -20);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      GateC4Place p = GateC4Place.of(arrangement);
      return new BlockPos((int)p.first.x(), 0, (int)p.first.z());
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear, int arrangement) {
      return clear == GateRoll.Clear.HOLD ? this.anchor(arrangement).offset(0, 0, 4) : new BlockPos(4, 0, -14);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC4Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.PACKED_MUD, Blocks.COARSE_DIRT, Blocks.ANDESITE);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.ELECTRIC_SPARK;
   }

   /** Cloud runs round in its ring, always the same way, and never comes out. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      for (int i = 0; i < 3; i++) {
         double a = -now * 0.11 - i * 2.094, r = ring * 0.82;
         level.sendParticles(ParticleTypes.CLOUD, at.x + Math.cos(a) * r, at.y + Math.sin(a) * r, at.z, 1, 0.12, 0.12, 0.2, 0.004);
      }
      if (now % 23 == 0) {
         double a = now * 0.7;
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x + Math.cos(a) * ring * 0.7, at.y + Math.sin(a) * ring * 0.7, at.z, 14, 0.3, 0.3, 0.2, 0.2);
      }
   }

   @Override
   protected int fallBelow(GateStage stage) {
      return -5;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateC4Place.of(stage.arrangement).safe(x, y, z);
   }

   /** What stands may be taken apart. The ground and the roads stay as they are. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return at.getY() >= 0 && GateC4Place.far(at.getX(), at.getZ()) < GateC4Place.FLAT - 3;
   }

   // ---------------------------------------------------------------- the colour of the grass

   /** The grass has its biome's colour: gold while the gate stands, green after the rain, and the void comes back when it is gone. */
   private static boolean tile(GateStage stage, ResourceKey<Biome> key, int i) {
      Holder<Biome> biome = stage.level.registryAccess().registry(Registries.BIOME).flatMap(all -> all.getHolder(key)).orElse(null);
      if (biome == null) {
         return true;
      }
      BlockPos from = stage.middle.offset(-64 + i % 4 * 32, -4, -64 + i / 4 * 32);
      return FillBiomeCommand.fill(stage.level, from, from.offset(28, 14, 28), biome).left().isPresent();
   }

   private static boolean colour(GateStage stage, ResourceKey<Biome> key) {
      boolean all = true;
      for (int i = 0; i < TILES; i++) {
         all &= tile(stage, key, i);
      }
      return all;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateC4Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateC4Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "herd", "prints", "prints_gold", "calf" -> 150.0;
         case "drover", "rider", "bolt" -> 90.0;
         case "lead", "bell" -> 70.0;
         default -> 48.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("arrive", 0, 0, 42, 180, -4), new View("road", 9, 0, 40, 200, 4), new View("camp", -13, 0, 21, 130, 4), new View("camptwo", -13, 0, 13, 100, 4), new View("stones", 15, 0, 16, 235, 2), new View("stonestwo", 15, 0, 30, 235, 2),
         new View("ground", 0, 0, 0, 180, 0), new View("east", 0, 0, -14, 270, 0), new View("wagon", -28, 0, -26, 95, 8), new View("wagontwo", 28, 0, -26, 265, 8), new View("bell", -3.5, 0, -11.5, 142, 2), new View("back", 0, 0, -38, 0, 0), new View("tent", -28, 0, 5, 95, 6), new View("high", 0, 62, 56, 180, 50),
         new View("nip", 0, 0, -11, 180, 12, 12, "heeler", GateC4Folk.Heeler.NIP), new View("drive", 0, 0, -10, 180, 10, 13, "heeler", GateC4Folk.Heeler.DRIVE), new View("plant", 0, 0, -10, 180, 4, 11, "rodbearer", GateC4Folk.Rodbearer.PLANT), new View("goad", 0, 0, -11, 180, 4, 16, "rodbearer", GateC4Folk.Rodbearer.GOAD),
         new View("charge", 0, 0, -9, 180, 4, 20, "thunderhead", GateC4Folk.Thunderhead.CHARGE), new View("rear", 0, 0, -10, 180, 2, 20, "thunderhead", GateC4Folk.Thunderhead.REAR),
         new View("lash", 0, 0, -8, 180, -2, 17, "drover", GateC4Drover.LASH), new View("noose", 0, 0, -8, 180, -2, 21, "drover", GateC4Drover.NOOSE), new View("call", 0, 0, -8, 180, -4, 18, "drover", GateC4Drover.CALL), new View("strikes", 0, 0, -8, 180, -2, 12, "drover", GateC4Drover.STRIKES),
         new View("down", 0, 0, -9, 180, 4, 30, "drover", GateC4Drover.DOWN));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      heeler = FloorMob.type("gc4", "heeler", GateC4Folk.Heeler::new, 0.9F, 1.1F);
      rodbearer = FloorMob.type("gc4", "rodbearer", GateC4Folk.Rodbearer::new, 0.9F, 2.4F);
      thunderhead = FloorMob.type("gc4", "thunderhead", GateC4Folk.Thunderhead::new, 1.7F, 2.8F);
      drover = FloorMob.type("gc4", "drover", GateC4Drover::new, 1.8F, 5.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(heeler.get(), FloorMob.stats(0.5, 0.8, 0.36).build());
      event.put(rodbearer.get(), FloorMob.stats(1.1, 1.0, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.3).build());
      event.put(thunderhead.get(), FloorMob.stats(2.6, 1.3, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(drover.get(), GateLord.lord(Rank.C, 1.6, 0.25).build());
   }

   @Override
   public int enemies() {
      return 15;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateC4Fight f = new GateC4Fight(stage);
      GateC4Place p = f.place;
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      if (!colour(stage, GOLD)) {
         stage.after(60, () -> colour(stage, GOLD));
      }
      stage.prop("hall", 0, 0, 0, 0, 0);
      f.bells();
      for (double[] w : p.wagons) {
         stage.prop("wagon", w[0] + 0.5, 0, w[1] + 0.5, (float)-w[2], 0);
      }
      stage.prop("wagon", p.tipped[0] + 0.5, 0, p.tipped[1] + 0.5, -90, 1);
      this.stray(stage, f);
      if (stage.clear == GateRoll.Clear.HOLD) {
         BlockPos at = this.anchor(stage.arrangement);
         f.lead = stage.prop("lead", at.getX(), at.getY(), at.getZ(), 0, 20);
         return;
      }
      int[] k = {1}, l = {4};
      int one = stage.elites(1), two = stage.elites(hunt ? 1 : 2);
      this.put(stage, f, 1, thunderhead.get(), p.first, k, hunt ? 0 : one);
      this.put(stage, f, 1, rodbearer.get(), p.first, k, stage.count(hunt ? 1 : 2));
      this.put(stage, f, 1, heeler.get(), p.first, k, Math.max(1, stage.count(hunt ? 1 : 4) - (hunt ? 0 : one - 1)));
      this.put(stage, f, 2, thunderhead.get(), p.second, l, two);
      this.put(stage, f, 2, rodbearer.get(), p.second, l, stage.count(hunt ? 1 : 3));
      this.put(stage, f, 2, heeler.get(), p.second, l, Math.max(1, stage.count(hunt ? 1 : 3) - (hunt ? 0 : Math.max(0, two - 2))));
   }

   /** The one that did not keep up. */
   private void stray(GateStage stage, GateC4Fight f) {
      double x = f.place.tipped[0] + 0.5, z = f.place.tipped[1] + 2.3;
      f.calf = stage.prop("calf", x, 0, z, f.place.arrangement == 1 ? 60 : -60, 0, 1.3F, 1.2F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            Vec3 at = stage.world(x, 1, z);
            Fx.motes(stage.level, at.x, at.y, at.z, 18, 0.4, 0.05, GateC4Fight.SPARK);
            stage.sound(SoundEvents.GOAT_AMBIENT, x, 1, z, 1.4F, 1.6F);
            stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, x, 1, z, 0.4F, 2.0F);
            stage.say("stray");
            stage.find(hunter);
         }
      });
   }

   private void put(GateStage stage, GateC4Fight f, int group, EntityType<? extends GateC4Creature> type, GateC4Place.Area area, int[] k, int count) {
      for (int i = 0; i < count; i++) {
         double[] at = f.spot(area, k, 0.15, type == thunderhead.get() ? 2 : 1);
         stage.add(group, type, at[0], 0, at[1], GateC4Fight.yaw(area.x() - at[0], area.z() - at[1]) + (k[0] * 47) % 120 - 60);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateC4Fight f = GateC4Fight.of(stage);
      if (f == null) {
         return;
      }
      int more = stage.elites(1) > 1 ? 1 : 0;
      // heelers, rodbearers, bulls
      int[] n = switch (wave) {
         case 1 -> new int[] {3, 1, 0};
         case 2 -> new int[] {2, 2, 0};
         case 3 -> new int[] {3, 0, 1 + more};
         case 4 -> new int[] {3, 2, 0};
         case 5 -> new int[] {2, 1, 1 + more};
         default -> new int[] {2, 2, 1};
      };
      BlockPos lead = this.anchor(stage.arrangement);
      int[] k = {5 + wave * 3};
      for (int kind = 2; kind >= 0; kind--) {
         int count = kind == 2 ? n[kind] : stage.count(n[kind]);
         EntityType<? extends GateC4Creature> type = kind == 0 ? heeler.get() : kind == 1 ? rodbearer.get() : thunderhead.get();
         for (int i = 0; i < count; i++) {
            double[] at = f.away(k, kind == 2 ? 2 : 1);
            GateC4Creature mob = stage.add(stage.waveGroup(), type, at[0], 0, at[1], GateC4Fight.yaw(lead.getX() - at[0], lead.getZ() - at[1]));
            if (mob != null) {
               mob.rouse();
               f.bolt(mob.getX(), mob.getY(), mob.getZ());
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateC4Fight f = GateC4Fight.of(stage);
      if (f == null) {
         return;
      }
      double x = 0, z = -14;
      float yaw = 0;
      if (stage.clear == GateRoll.Clear.HOLD) {
         // beside the wagon. Nobody goes for its bell any more: he comes for the hunters
         double[] at = f.spot(f.place.first, new int[] {9}, 0.55, 2);
         x = at[0];
         z = at[1];
         yaw = GateC4Fight.yaw(f.place.first.x() - x, f.place.first.z() - z);
         stage.drawn = false;
      } else if (stage.clear == GateRoll.Clear.HUNT) {
         x = 0;
         z = 15;
         yaw = 0;
      }
      stage.lord(drover.get(), x, 0, z, yaw);
      Vec3 at = stage.world(x, 0, z);
      f.bolt(at.x, at.y, at.z);
      stage.sound(SoundEvents.RAID_HORN.value(), x, 4, z, 12.0F, 0.6F);
      stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, x, 4, z, 5.0F, 0.6F);
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group <= 2) {
         stage.sound(SoundEvents.BELL_BLOCK, 0, 4, -20, 8.0F, 0.8F - group * 0.15F);
      }
   }

   /** Nothing bars the way. The herd goes by once more, over the middle of his ground, and when it is past he stands there. */
   @Override
   protected void opened(GateStage stage) {
      GateC4Fight f = GateC4Fight.of(stage);
      if (f != null) {
         f.run(1, 1, 24, true);
         stage.sound(SoundEvents.BELL_RESONATE, 0, 3, -20, 6.0F, 0.6F);
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      if (stage.clear == GateRoll.Clear.HUNT && phase == 2) {
         // off with the herd, and to his own ground
         stage.after(46, () -> {
            GateC4Fight f = GateC4Fight.of(stage);
            if (!stage.won && f != null && stage.lord() != null && stage.lord().isAlive()) {
               f.bolt(stage.lord().getX(), stage.lord().getY(), stage.lord().getZ());
               stage.move(stage.lord(), 0, 0, -14);
               f.bolt(stage.lord().getX(), stage.lord().getY(), stage.lord().getZ());
               stage.sound(SoundEvents.RAID_HORN.value(), 0, 4, -14, 12.0F, 0.7F);
            }
         });
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateC4Fight f = GateC4Fight.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0 && stage.clear != GateRoll.Clear.HOLD) {
         f.call(1, f.place.first, 15);
         f.call(2, f.place.second, 15);
      }
      if (f.lead != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.lead.state() != left) {
            f.lead.state(left);
         }
      }
      var random = stage.level.random;
      if (stage.age % 113 == 0) {
         // somewhere in the ring
         double a = random.nextDouble() * Math.PI * 2;
         stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, Math.sin(a) * 40, 8, Math.cos(a) * 40, 2.4F, 0.5F + 0.2F * random.nextFloat());
      }
      if (stage.age % 47 == 0) {
         double a = random.nextDouble() * Math.PI * 2;
         stage.sound(SoundEvents.RAVAGER_STEP, Math.sin(a) * 42, 1, Math.cos(a) * 42, 1.6F, 0.5F);
      }
      if (stage.age % 12 == 0) {
         // chaff on the wind, always from the west
         Vec3 at = stage.world((random.nextDouble() - 0.5) * 70, 0.8, -46 + random.nextDouble() * 88);
         stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 8, 4, 0.6, 4, 0.02);
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.mood() == STORM) {
         stage.mood(LATE);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 290;
   }

   /** The herd runs on, over the horizon. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateC4Fight f = GateC4Fight.of(stage);
      if (f == null) {
         return;
      }
      if (t == PRINTS) {
         for (int road = 3; road <= 4; road++) {
            double[] from = f.along(road, -1, 0);
            stage.prop("prints_gold", from[0], 0.02, from[1], f.heading(road, -1), 40).passing(150);
         }
         stage.sound(SoundEvents.BELL_RESONATE, 0, 3, -14, 6.0F, 1.2F);
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 3, -14, 5.0F, 0.8F);
      }
      if (t == HERD - 12) {
         stage.mood(OPENS);
         stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, 10, -44, 8.0F, 0.6F);
      }
      if (t >= HERD && t < HERD + 48 && t % 12 == HERD % 12) {
         for (int road = 3; road <= 4; road++) {
            double[] from = f.along(road, -1, 0);
            stage.prop("herd", from[0], 0, from[1], f.heading(road, -1), 2).passing(118);
         }
      }
      if (t >= HERD && t < HERD + 110 && t % 4 == 0) {
         double z = 50 - (t - HERD) * GateC4Fight.SPEED * 0.8;
         for (int side = -1; side <= 1; side += 2) {
            stage.sound(SoundEvents.HORSE_GALLOP, side * 12, 1, Math.max(-46, z), 3.0F, 0.6F);
            stage.sound(SoundEvents.RAVAGER_STEP, side * 12, 1, Math.max(-46, z), 2.4F, 0.6F);
         }
      }
      if (t == CALF && f.calf != null) {
         f.calf.discard();
         f.calf = stage.prop("calf", 0, 0, 0, 0, f.place.arrangement == 1 ? 3 : 2);
         f.calf.passing(endingTicks() - CALF);
         stage.sound(SoundEvents.GOAT_AMBIENT, f.place.tipped[0], 1, f.place.tipped[1], 3.0F, 1.6F);
      }
      if (t == CALF + 62) {
         stage.sound(SoundEvents.GOAT_AMBIENT, 0, 4, -44, 4.0F, 1.5F);
      }
      if (t == CLEAR) {
         stage.mood(EVENING);
         stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, 20, -50, 5.0F, 0.5F);
      }
      if (t >= GREEN && t < GREEN + TILES * 3 && (t - GREEN) % 3 == 0) {
         // the rain has been here, from the north down
         tile(stage, RAIN, (t - GREEN) / 3);
      }
      if (t > CLEAR + 20 && t % 23 == 0) {
         stage.sound(SoundEvents.PARROT_AMBIENT, stage.level.random.nextInt(60) - 30, 8, stage.level.random.nextInt(60) - 30, 1.8F, 1.6F);
      }
   }

   /**
    * Where the calf is, so many ticks after it got up to follow: x, y, z, the way it looks (yaw) and how fast it runs (0 to 1). It runs from
    * its wagon to the last hill in the north, stops, looks back, and goes after the others into the sky. {@code side} -1 west, 1 east.
    */
   public static double[] calf(double t, int side) {
      double[] a = {36 * side, 0, -24}, b = {12 * side, 0, -49};
      double yaw = GateC4Fight.yaw(b[0] - a[0], b[2] - a[2]);
      if (t < 46) {
         double k = t / 46;
         return new double[] {a[0] + (b[0] - a[0]) * k, 0, a[2] + (b[2] - a[2]) * k, yaw, 1};
      }
      if (t < 86) {
         double k = Math.min(1, (t - 46) / 6) * Math.min(1, (86 - t) / 6);
         return new double[] {b[0], 0, b[2], 180 + k * 150 * side, 0};
      }
      double k = t - 86;
      return new double[] {b[0], 0.014 * k * k, b[2] - 0.9 * k, 180, 1};
   }

   @Override
   protected void ended(GateStage stage) {
      colour(stage, Biomes.THE_VOID);
      GateC4Fight.forget(stage);
   }
}
