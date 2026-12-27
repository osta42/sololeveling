package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
 * Gate b3, the Mirror Lake (docs/gates/b3-mirror-lake.md): a lake at dawn, so still that another world hangs under it, and two herons with
 * one life, one above the water and one below. The one below hears only the rings that hunters make.
 */
public final class GateB3 extends GatePlan {
   /** Moods, for fog and light: the dawn that does not go on; the time runs out; the first ripple; morning. */
   public static final int STILL = 0, LATE = 1, RIPPLE = 2, MORNING = 3;
   /** Ticks into the ending: the drop, the ring at the far shore, the sun rises. */
   static final int DROP = 12, FAR = 160, SUN = 150;
   /** How far the first ripple goes. */
   static final double SHORE = 92;
   private static final ResourceKey<Biome> WATER = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_b3"));
   private static DeferredHolder<EntityType<?>, EntityType<GateB3Folk.Slip>> slip;
   private static DeferredHolder<EntityType<?>, EntityType<GateB3Folk.Fisher>> fisher;
   private static DeferredHolder<EntityType<?>, EntityType<GateB3Folk.Darter>> darter;
   private static DeferredHolder<EntityType<?>, EntityType<GateB3Folk.Two>> two;
   private static DeferredHolder<EntityType<?>, EntityType<GateB3Heron>> heron;
   private static DeferredHolder<EntityType<?>, EntityType<GateB3Below>> below;

   public GateB3() {
      super("b3", 0xBFE6D8);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:sea_lantern", 12, 24), GateSpoils.e("minecraft:nautilus_shell", 4, 6), GateSpoils.e("silentgems:aquamarine", 4, 6));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-63, -59, -62, 63, 57, 61);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 1, 50);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -23);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      GateB3Place p = GateB3Place.of(arrangement);
      return new BlockPos((int)p.first.x(), 0, (int)p.first.z());
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear, int arrangement) {
      return clear == GateRoll.Clear.HOLD ? this.anchor(arrangement).offset(0, 0, 4) : this.heart();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateB3Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.STONE_BRICKS, Blocks.CALCITE, Blocks.MOSS_BLOCK);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.FALLING_WATER;
   }

   /** Mist lies in its ring, and now and then a drop falls on nothing and makes a circle there. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double a = now * 0.41, r = ring * (0.2 + 0.7 * Math.abs(Math.sin(now * 0.13)));
      level.sendParticles(ParticleTypes.CLOUD, at.x + Math.cos(a) * r, at.y - Math.abs(Math.sin(a)) * r * 0.8, at.z, 1, 0.1, 0.1, 0.4, 0.004);
      if (now % 5 == 0) {
         double wide = ring * 0.25 * (1 + now / 5 % 3);
         for (int i = 0; i < 18; i++) {
            double q = Math.PI * i / 9;
            level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(GateB3Fight.FOAM).toVector3f(), 0.8F), at.x + Math.cos(q) * wide, at.y + Math.sin(q) * wide, at.z, 1, 0, 0, 0, 0);
         }
      }
   }

   /** Under the water stands only what belongs there: the one below has its feet at the water and its head at -7. */
   @Override
   protected int fallBelow(GateStage stage) {
      return -6;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateB3Place.of(stage.arrangement).safe(x, y, z);
   }

   /** The lake holds because nobody digs in it. The houses and the reeds' banks may be taken apart. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return at.getY() > GateB3Place.WATER && GateB3Place.shore(at.getX(), at.getZ()) < 0 && at.getZ() > -10;
   }

   // ---------------------------------------------------------------- the colour of the water

   /** The water's colour is its biome's: ours lies on the lake while the gate stands, and the void comes back after it. True if it took. */
   private static boolean colour(GateStage stage, ResourceKey<Biome> key) {
      Holder<Biome> biome = stage.level.registryAccess().registry(Registries.BIOME).flatMap(all -> all.getHolder(key)).orElse(null);
      if (biome == null) {
         return true;
      }
      boolean all = true;
      for (int x = -64; x < 64; x += 32) {
         for (int z = -64; z < 64; z += 32) {
            BlockPos from = stage.middle.offset(x, GateB3Place.WATER - 1, z);
            all &= FillBiomeCommand.fill(stage.level, from, from.offset(28, 1, 28), biome).left().isPresent();
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateB3Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateB3Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "ripple" -> 140.0;
         case "heron_pale", "heron_dark", "reeds", "lamp" -> 90.0;
         case "hook" -> 60.0;
         default -> 48.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("landing", 0, 1, 50, 180, 2), new View("out", 0, 0, 30, 180, 10), new View("down", 0, 0, 10, 180, 40), new View("bridge", 0, 0, -14, 180, -4), new View("first", -15, 0, 27, 125, 6), new View("second", 14, 0, 6, 250, 4), new View("firsteast", 14, 0, 26, 245, 4),
         new View("secondeast", -14, 0, 6, 112, 6), new View("islet", -24, 0, -8, 125, 4), new View("isleteast", 24, 0, -8, 235, 4), new View("walk", 24, 4, 0, 330, 4), new View("back", 0, 0, -30, 0, 0), new View("high", 0, 60, 58, 180, 48),
         new View("snap", 0, 0, -12, 180, 14, 13, "slip", GateB3Folk.Slip.SNAP), new View("rise", 0, 0, -12, 180, 14, 20, "slip", GateB3Folk.Slip.RISE), new View("cast", 0, 0, -10, 180, 4, 21, "fisher", GateB3Folk.Fisher.CAST), new View("pole", 0, 0, -12, 180, 4, 14, "fisher", GateB3Folk.Fisher.POLE),
         new View("dart", 0, 0, -12, 180, 4, 13, "darter", GateB3Folk.Darter.DART), new View("reap", 0, 0, -11, 180, 0, 16, "double", GateB3Folk.Two.REAP), new View("over", 0, 0, -9, 180, 0, 22, "double", GateB3Folk.Two.OVER),
         new View("stitch", 0, 0, -8, 180, -4, 14, "heron", GateB3Heron.STITCH), new View("fan", 0, 0, -8, 180, -4, 21, "heron", GateB3Heron.FAN), new View("stoop", 0, 0, -6, 180, -6, 36, "heron", GateB3Heron.STOOP), new View("changes", 0, 0, -8, 180, -4, 10, "heron", GateB3Heron.CHANGE),
         new View("pierced", 0, 0, -8, 180, -4, 24, "heron", GateB3Heron.DOWN));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      slip = FloorMob.type("gb3", "slip", GateB3Folk.Slip::new, 0.8F, 0.9F);
      fisher = FloorMob.type("gb3", "fisher", GateB3Folk.Fisher::new, 0.9F, 2.4F);
      darter = FloorMob.type("gb3", "darter", GateB3Folk.Darter::new, 1.0F, 0.9F);
      two = FloorMob.type("gb3", "double", GateB3Folk.Two::new, 1.2F, 3.2F);
      heron = FloorMob.type("gb3", "heron", GateB3Heron::new, 1.8F, 6.0F);
      below = FloorMob.type("gb3", "below", GateB3Below::new, 1.8F, 6.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(slip.get(), FloorMob.stats(0.6, 0.9, 0.33).build());
      event.put(fisher.get(), FloorMob.stats(1.2, 1.0, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.3).build());
      event.put(darter.get(), FloorMob.stats(0.45, 0.9, 0.25).build());
      event.put(two.get(), FloorMob.stats(7.0, 1.5, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(heron.get(), GateLord.lord(Rank.B, 1.6, 0.27).build());
      event.put(below.get(), GateLord.lord(Rank.B, 1.6, 0.27).build());
   }

   @Override
   public int enemies() {
      return 19;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateB3Fight f = new GateB3Fight(stage);
      GateB3Place p = f.place;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      if (!colour(stage, WATER)) {
         stage.after(60, () -> colour(stage, WATER));
      }
      for (int i = 0; i < p.beds.length; i++) {
         stage.prop("reeds", p.beds[i][0], 0, p.beds[i][1], i * 53, 0);
      }
      stage.prop("boat", p.reeds.x() + 5, 0, p.reeds.z() - 3, 62, 0);
      stage.prop("boat", p.reeds.x() - 5, 0, p.reeds.z() + 6, 200, 0);
      stage.prop("boat", 6, 0, 41, 14, 0);
      double[] h = p.hook();
      FloorProp hook = stage.prop("hook", h[0], h[1], h[2], 0, 0);
      stage.prop("splash", h[0], h[1] - 2.2, h[2], 0, 9, 1.4F, 2.4F, (prop, hunter) -> {
         if (hook.state() == 0 && !stage.won) {
            hook.state(1);
            Vec3 at = stage.world(h[0], h[1] - 1.4, h[2]);
            Fx.motes(stage.level, at.x, at.y, at.z, 18, 0.3, 0.05, 0xFFE2B0);
            stage.sound(SoundEvents.LANTERN_PLACE, h[0], h[1] - 1, h[2], 1.6F, 0.8F);
            stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, h[0], h[1] - 1, h[2], 1.4F, 0.7F);
            stage.say("hook");
            stage.find(hunter);
            prop.discard();
         }
      });
      if (hold) {
         BlockPos at = this.anchor(stage.arrangement);
         f.lamp = stage.prop("lamp", at.getX(), at.getY(), at.getZ(), 20 * p.side, 20);
         this.islet(stage, f, false);
         return;
      }
      int[] k = {1}, l = {4}, m = {2};
      this.put(stage, f, 1, fisher.get(), p.first, k, stage.count(hunt ? 1 : 2));
      this.put(stage, f, 1, slip.get(), p.first, k, stage.count(hunt ? 1 : 3));
      this.put(stage, f, 1, darter.get(), p.first, k, stage.count(hunt ? 1 : 2));
      int elites = stage.elites(1);
      this.put(stage, f, 2, two.get(), p.second, l, elites);
      this.put(stage, f, 2, fisher.get(), p.second, l, Math.max(0, stage.count(hunt ? 1 : 2) - (elites - 1)));
      this.put(stage, f, 2, slip.get(), p.second, l, stage.count(hunt ? 1 : 2));
      this.put(stage, f, 2, darter.get(), p.second, l, Math.max(1, stage.count(hunt ? 1 : 3) - (elites - 1)));
      this.islet(stage, f, !hunt);
   }

   /** Off the way: two of each, or in a red gate somebody from elsewhere. */
   private void islet(GateStage stage, GateB3Fight f, boolean folk) {
      GateB3Place.Area a = new GateB3Place.Area(f.place.islet.x(), f.place.islet.z(), 11);
      int[] m = {2};
      if (stage.red) {
         double x = a.x() + 7.5 * f.place.side, z = a.z() + 3;
         float yaw = GateB3Fight.yaw(f.place.side, 0.6);
         Mob guest = stage.pack("cataclysm:coralssus", x, 0, z, yaw);
         if (guest == null) {
            stage.add(3, two.get(), x, 0, z, yaw);
         }
      } else if (folk) {
         this.put(stage, f, 3, fisher.get(), a, m, stage.count(2));
         this.put(stage, f, 3, slip.get(), a, m, stage.count(2));
      }
   }

   private void put(GateStage stage, GateB3Fight f, int group, EntityType<? extends GateB3Creature> type, GateB3Place.Area area, int[] k, int count) {
      for (int i = 0; i < count; i++) {
         double[] at = f.spot(area, k, group == 3 ? 0.66 : 0.2);
         stage.add(group, type, at[0], type == darter.get() ? 1.4 : 0, at[2], GateB3Fight.yaw(area.x() - at[0], area.z() - at[2]) + (k[0] * 47) % 120 - 60);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateB3Fight f = GateB3Fight.of(stage);
      if (f == null) {
         return;
      }
      int more = stage.elites(1) > 1 ? 1 : 0;
      // slips, fishers, darters, the Double
      int[] n = switch (wave) {
         case 1 -> new int[] {2, 1, 0, 0};
         case 2 -> new int[] {2, 1, 1, 0};
         case 3 -> new int[] {2, 1, 0, 0};
         case 4 -> new int[] {1, 0, 0, 1 + more};
         case 5 -> new int[] {2, 1, 1, 0};
         default -> new int[] {2, 1, 1, 0};
      };
      BlockPos lamp = this.anchor(stage.arrangement);
      int[] k = {5 + wave * 3};
      for (int kind = 0; kind < 4; kind++) {
         int count = kind == 3 ? n[kind] : stage.count(n[kind]);
         EntityType<? extends GateB3Creature> type = kind == 0 ? slip.get() : kind == 1 ? fisher.get() : kind == 2 ? darter.get() : two.get();
         for (int i = 0; i < count; i++) {
            double[] at = f.spot(f.place.first, k, 0.72);
            GateB3Creature mob = stage.add(stage.waveGroup(), type, at[0], kind == 2 ? 1.4 : 0, at[2], GateB3Fight.yaw(lamp.getX() - at[0], lamp.getZ() - at[2]));
            if (mob != null) {
               mob.rouse();
               f.splash(mob.getX(), mob.getZ(), 1.0F);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateB3Fight f = GateB3Fight.of(stage);
      if (f == null) {
         return;
      }
      GateB3Place p = f.place;
      double x = 2, z = -26;
      float yaw = 0;
      if (stage.clear == GateRoll.Clear.HOLD) {
         // over the open water beside the lamp. Nobody goes for the lamp any more: they come for the hunters
         x = p.first.x() + 15.5 * p.side;
         z = p.first.z() - 1;
         yaw = GateB3Fight.yaw(-p.side, 0);
         stage.drawn = false;
      } else if (stage.clear == GateRoll.Clear.HUNT) {
         x = p.second.x() - 17 * p.side;
         z = p.second.z() + 3;
      }
      stage.lord(heron.get(), x, 0, z, yaw);
      GateB3Below other = stage.add(9, below.get(), x - 3, GateB3Place.WATER - 6, z + 2, yaw);
      if (other != null) {
         GateStage.worthless(other);
         other.flag(GateB3Below.DARK, true);
         other.rouse();
         f.below = other;
      }
      stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, x, 2, z, 4.0F, 0.6F);
      stage.sound(SoundEvents.PARROT_IMITATE_PHANTOM, x, 4, z, 4.0F, 0.4F);
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group <= 2) {
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0, 4, -24, 6.0F, 0.8F - group * 0.15F);
      }
   }

   /** Nothing bars the way. Only two rings open on the empty water, one over the other. */
   @Override
   protected void opened(GateStage stage) {
      GateB3Fight f = GateB3Fight.of(stage);
      if (f == null) {
         return;
      }
      for (int i = 0; i < 6; i++) {
         double r = 1 + i * 1.5;
         stage.after(i * 7, () -> {
            Vec3 at = stage.world(1, 0, -24);
            f.ring(at.x, at.z, r, GateB3Fight.FOAM);
            f.ring(at.x + 3, at.z + 2, r, GateB3Fight.DARK);
         });
      }
      stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, 0, 1, -24, 5.0F, 0.6F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      if (stage.clear == GateRoll.Clear.HUNT && stage.lord() != null) {
         // back to the bridge
         stage.after(30, () -> {
            GateB3Fight f = GateB3Fight.of(stage);
            if (!stage.won && f != null && stage.lord() != null && stage.lord().isAlive()) {
               f.splash(stage.lord().getX(), stage.lord().getZ(), 1.8F);
               stage.move(stage.lord(), 2, 0, -24);
               if (f.below != null) {
                  stage.move(f.below, -2, GateB3Place.WATER - 6, -22);
               }
               Vec3 at = stage.world(2, 0, -24);
               f.splash(at.x, at.z, 1.8F);
            }
         });
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateB3Fight f = GateB3Fight.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0) {
         if (stage.clear != GateRoll.Clear.HOLD) {
            f.call(1, f.place.first, 15);
            f.call(2, f.place.second, 15);
         }
         f.call(3, f.place.islet, 11);
      }
      if (f.lamp != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.lamp.state() != left) {
            f.lamp.state(left);
         }
      }
      if (stage.age % 97 == 0) {
         // a drop, somewhere: the only sound there is
         double x = (stage.level.random.nextDouble() - 0.5) * 60, z = -36 + stage.level.random.nextDouble() * 70;
         if (f.water(x, z)) {
            Vec3 at = stage.world(x, 0, z);
            f.ring(at.x, at.z, 0.6, GateB3Fight.FOAM);
            stage.after(6, () -> f.ring(at.x, at.z, 1.3, GateB3Fight.FOAM));
            stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, x, 1, z, 1.6F, 0.7F + 0.3F * stage.level.random.nextFloat());
         }
      }
      if (stage.age % 40 == 0) {
         // mist on the water
         Vec3 at = stage.world((stage.level.random.nextDouble() - 0.5) * 70, 0.4, -40 + stage.level.random.nextDouble() * 78);
         stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 6, 4, 0.1, 4, 0.002);
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180) {
         if (stage.mood() == STILL) {
            stage.mood(LATE);
         }
         if (stage.age % 60 == 0) {
            stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0, 4, -20, 5.0F, 0.6F);
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 260;
   }

   /** A first ripple. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateB3Fight f = GateB3Fight.of(stage);
      if (f == null) {
         return;
      }
      if (t == 0 && stage.lord() != null) {
         stage.memory.put("x", (int)Math.clamp(stage.x(stage.lord().getX()), -40, 40));
         stage.memory.put("z", (int)Math.clamp(stage.z(stage.lord().getZ()), -40, 40));
      }
      int cx = stage.memory.getOrDefault("x", 0), cz = stage.memory.getOrDefault("z", -23);
      // the Lord takes three seconds to go: the drop falls when both are gone
      int from = DROP + 60;
      if (t == from) {
         stage.mood(RIPPLE);
         stage.prop("ripple", cx, 0, cz, 0, 1);
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, cx, 1, cz, 6.0F, 0.8F);
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, cx, 1, cz, 5.0F, 1.0F);
      }
      if (t > from && t <= from + 110) {
         double a = reach(t - 1 - from), b = t == from + 110 ? 200 : reach(t - from);
         GateB3Place.bed(stage, cx, cz, a, b);
         if (t % 10 == 0) {
            stage.sound(SoundEvents.WATER_AMBIENT, cx, 1, cz, 3.0F, 1.0F);
         }
      }
      if (t == SUN) {
         stage.mood(MORNING);
      }
      if (t > from + 40 && t % 26 == 0) {
         stage.sound(SoundEvents.PARROT_AMBIENT, stage.level.random.nextInt(60) - 30, 10, stage.level.random.nextInt(60) - 30, 2.4F, 1.5F + 0.4F * stage.level.random.nextFloat());
      }
      if (t == from + 60 || t == from + 120) {
         stage.sound(SoundEvents.ELYTRA_FLYING, 0, 6, 0, 0.5F, 0.6F);
      }
   }

   /** How far the first ripple has gone, so many ticks after the drop. */
   public static double reach(double t) {
      return SHORE * Math.clamp(t / 110, 0.0, 1.0);
   }

   @Override
   protected void ended(GateStage stage) {
      colour(stage, Biomes.THE_VOID);
      GateB3Fight.forget(stage);
   }
}
