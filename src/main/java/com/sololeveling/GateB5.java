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
 * Gate b5, the Foundling Moon (docs/gates/b5-foundling-moon.md): a piece of the moon, tied down in a crater by people who loved it.
 * Everything near it is as light as down. Its Lord is the pack's Moon Priest; the moon over him is the gate's.
 */
public final class GateB5 extends GatePlan {
   /** Moods: the night; the dust shines; brighter, from the second phase; clouds, near the end of a time limit; it is quiet; it goes; it has come home. */
   public static final int NIGHT = 0, FULL = 1, BRIGHT = 2, LATE = 3, HELD = 4, GOES = 5, HOME = 6;
   /** Ticks into the ending: the first rope, between two ropes, the flash, when it is home. */
   public static final int LETS_GO = 20, APART = 10, FREE = 120, ARRIVES = 250;
   static final String PRIEST = "threateningly_mobs:moon_priest", GUEST = "threateningly_mobs:the_regalhart";
   private static final ResourceKey<Biome> MEADOW = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_b5"));
   private static DeferredHolder<EntityType<?>, EntityType<GateB5Nursery.Woolgather>> woolgather;
   private static DeferredHolder<EntityType<?>, EntityType<GateB5Nursery.Leadfoot>> leadfoot;
   private static DeferredHolder<EntityType<?>, EntityType<GateB5Nursery.Hushabye>> hushabye;
   private static DeferredHolder<EntityType<?>, EntityType<GateB5Nurse>> nurse, matron;

   public GateB5() {
      super("b5", GateB5Hour.SILVER);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:end_stone", 48, 64), GateSpoils.e("minecraft:glowstone", 16, 32), GateSpoils.e("silentgems:opal", 4, 6));
   }

   static EntityType<GateB5Nursery.Woolgather> woolgather() {
      return woolgather.get();
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-67, -22, -81, 67, 48, 53);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 45);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateB5Place.FLOOR, (int)GateB5Place.MID);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      GateB5Place.Area at = GateB5Place.of(arrangement).first;
      return new BlockPos((int)at.x(), at.level(), (int)at.z());
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear, int arrangement) {
      return clear == GateRoll.Clear.HOLD ? this.anchor(arrangement).offset(0, 0, -4) : this.heart();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateB5Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.CALCITE, Blocks.POLISHED_DIORITE, Blocks.PEARLESCENT_FROGLIGHT);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WHITE_ASH;
   }

   /** Dust goes up out of its ring, not down, and somewhere behind it a lullaby is played on chimes. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double a = now * 0.7, r = ring * Math.sqrt(level.random.nextDouble());
      level.sendParticles(ParticleTypes.END_ROD, at.x + Math.cos(a) * r, at.y - ring * 0.5, at.z, 0, 0, 0.06, 0, 1);
      if (now % 60 < 5) {
         float[] tune = {1.0F, 1.26F, 1.5F, 1.26F, 1.12F, 0.94F, 0.84F, 0.75F};
         level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_CHIME.value(), net.minecraft.sounds.SoundSource.AMBIENT, 0.5F, tune[(int)(now / 60 % tune.length)]);
      }
   }

   @Override
   public int fallBelow() {
      return -17;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateB5Place.of(stage.arrangement).safe(x, y, z);
   }

   /** The moon is not to be taken home in pockets, nor what holds it. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      double far = GateB5Place.far(at.getX(), at.getZ());
      return !GateB5Place.moon(at.getX(), at.getY(), at.getZ()) && far > GateB5Place.CRIB + 2 && Math.abs(far - GateB5Place.POSTED) > 2.5 && at.getY() > GateB5Place.TERRACE - 1;
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   /** The grass's colour is its biome's: ours lies here while the gate stands, and the void comes back after it. True if it took. */
   private static boolean colour(GateStage stage, ResourceKey<Biome> key) {
      Holder<Biome> biome = stage.level.registryAccess().registry(Registries.BIOME).flatMap(all -> all.getHolder(key)).orElse(null);
      if (biome == null) {
         return true;
      }
      boolean all = true;
      for (int x = -68; x < 68; x += 28) {
         for (int z = -82; z < 54; z += 28) {
            BlockPos from = stage.middle.offset(x, -8, z);
            all &= FillBiomeCommand.fill(stage.level, from, from.offset(27, 31, 27), biome).left().isPresent();
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateB5Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateB5Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "foundling" -> 600.0;
         case "ropes", "adrift", "shaft", "stone" -> 90.0;
         case "full", "flung" -> 50.0;
         default -> 24.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("rim", 0, 0.5, 45, 180, -2), new View("edge", 0, 0.5, 30, 180, 8), new View("first", -31, 0.5, 29, 130, 4), new View("firstdown", 12, -5.5, 12, 235, 4), new View("terrace", -36, -5.5, -22, 222, 0), new View("second", -4, -5.5, -48, 65, 2),
         new View("seconddown", -30, -5.5, 14, 170, 0), new View("ward", 38, 0.5, -10, 220, 4), new View("wardwest", -32, 0.5, -28, 135, 4), new View("crib", 0, -11.5, 7, 180, -18), new View("under", 19, -11.5, -14, 90, -34), new View("ropesview", 27, -5.5, -14, 90, -16),
         new View("back", 9, 27, -4, 135, 28), new View("adriftview", 14, 2, -24, 214, -6), new View("high", 46, 40, 40, 138, 34),
         new View("bound", 0, -11.5, 2, 180, 4, 12, "woolgather", GateB5Nursery.Woolgather.BOUND), new View("butt", 0, -11.5, 2, 180, 4, 16, "woolgather", GateB5Nursery.Woolgather.BUTT),
         new View("stomp", 0, -11.5, 2, 180, 0, 18, "leadfoot", GateB5Nursery.Leadfoot.STOMP), new View("line", 0, -11.5, 2, 180, 0, 20, "leadfoot", GateB5Nursery.Leadfoot.LINE),
         new View("stars", 0, -11.5, 2, 180, -10, 16, "hushabye", GateB5Nursery.Hushabye.STARS), new View("drop", 0, -11.5, 2, 180, -10, 30, "hushabye", GateB5Nursery.Hushabye.DROP),
         new View("snuff", 0, -11.5, 4, 180, -8, 22, "nurse", GateB5Nurse.SNUFF), new View("rock", 0, -11.5, 4, 180, -8, 16, "nurse", GateB5Nurse.ROCK), new View("quilt", 0, -11.5, 4, 180, -8, 28, "nurse", GateB5Nurse.QUILT),
         new View("drift", 0, -11.5, 4, 180, -8, 16, "matron", GateB5Nurse.DRIFT), new View("count", 0, -11.5, 4, 180, -12, 30, "matron", GateB5Nurse.COUNT));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      woolgather = FloorMob.type("gb5", "woolgather", GateB5Nursery.Woolgather::new, 1.1F, 1.4F);
      leadfoot = FloorMob.type("gb5", "leadfoot", GateB5Nursery.Leadfoot::new, 1.15F, 2.4F);
      hushabye = FloorMob.type("gb5", "hushabye", GateB5Nursery.Hushabye::new, 1.3F, 1.9F);
      nurse = FloorMob.type("gb5", "nurse", GateB5Nurse::new, 1.5F, 3.7F);
      matron = FloorMob.type("gb5", "matron", GateB5Nurse::new, 2.2F, 5.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(woolgather.get(), FloorMob.stats(0.6, 0.9, 0.27).add(Attributes.GRAVITY, GateB5Nursery.PULL).build());
      event.put(leadfoot.get(), FloorMob.stats(2.4, 1.3, 0.19).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(hushabye.get(), FloorMob.stats(1.0, 1.0, 0.25).add(Attributes.GRAVITY, GateB5Nursery.PULL).build());
      event.put(nurse.get(), FloorMob.stats(7, 1.5, 0.23).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.GRAVITY, GateB5Nursery.PULL).build());
      event.put(matron.get(), GateLord.lord(Rank.B, 1.6, 0.24).add(Attributes.GRAVITY, GateB5Nursery.PULL).build());
   }

   @Override
   public int enemies() {
      return 19;
   }

   @Override
   public int sight() {
      return 12;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateB5Hour f = new GateB5Hour(stage);
      GateB5Place p = f.place;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      if (!colour(stage, MEADOW)) {
         stage.after(60, () -> colour(stage, MEADOW));
      }
      f.ropes = stage.prop("ropes", 0, 0, 0, 0, 0);
      f.adrift = stage.prop("adrift", 0, 0, 0, 0, 0);
      stage.prop("jar", p.jar[0], p.jar[1], p.jar[2], 30, 0, 1.4F, 1.2F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.FIRE_AMBIENT, p.jar[0], p.jar[1], p.jar[2], 1.0F, 1.6F);
            stage.say("light");
            stage.find(hunter);
         }
      });
      int[] k = {2};
      this.ward(stage, f);
      if (hold) {
         BlockPos at = this.anchor(stage.arrangement);
         f.little = stage.prop("little", at.getX(), at.getY(), at.getZ(), 0, 20);
         return;
      }
      this.group(stage, f, 1, woolgather.get(), stage.count(hunt ? 2 : 4), p.first, k);
      this.group(stage, f, 1, leadfoot.get(), stage.count(hunt ? 0 : 2), p.first, k);
      this.group(stage, f, 1, hushabye.get(), stage.count(1), p.first, k);
      k[0] = 1;
      this.group(stage, f, 2, hushabye.get(), stage.count(hunt ? 1 : 2), p.second, k);
      this.group(stage, f, 2, leadfoot.get(), stage.count(hunt ? 1 : 2), p.second, k);
      this.group(stage, f, 2, woolgather.get(), stage.count(hunt ? 1 : 4), p.second, k);
   }

   /** The side way: she sleeps among the little beds. In a red gate somebody else has come in, if they are to be had. */
   private void ward(GateStage stage, GateB5Hour f) {
      GateB5Place.Area at = f.place.ward;
      if (stage.red && stage.pack(GUEST, at.x(), at.level(), at.z(), GateB5Hour.yaw(-at.x(), GateB5Place.MID - at.z())) != null) {
         return;
      }
      for (int i = 0, many = stage.elites(1); i < many; i++) {
         stage.add(3, nurse.get(), at.x() + (many > 1 ? 5 * i - 2.5 : 0), at.level(), at.z() + (many > 1 ? 0 : 0.5), GateB5Hour.yaw(-at.x(), GateB5Place.MID - at.z()));
      }
      int[] k = {4};
      if (stage.clear == GateRoll.Clear.PURGE) {
         this.group(stage, f, 3, woolgather.get(), stage.count(2), at, k);
      }
   }

   private void group(GateStage stage, GateB5Hour f, int group, EntityType<? extends FloorMob> type, int count, GateB5Place.Area at, int[] k) {
      boolean flies = type == hushabye.get();
      for (int i = 0; i < count; i++) {
         double[] p = f.spot(at.x(), at.z(), at.level(), at.r() + 1, 1, flies ? 6 : 3, k);
         stage.add(group, type, p[0], p[1] + (flies ? 3 : 0), p[2], GateB5Hour.yaw(-p[0], 47 - p[2]));
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateB5Hour f = GateB5Hour.of(stage);
      if (f == null) {
         return;
      }
      int two = stage.elites(1) > 1 ? 1 : 0;
      int[] n = switch (wave) {
         case 1 -> new int[] {3, 0, 0};
         case 2 -> new int[] {3, 1, 0};
         case 3 -> new int[] {2, 0, 2};
         case 4 -> new int[] {3, 1 + two, 1};
         case 5 -> new int[] {2, 2, 1};
         default -> new int[] {3, 1 + two, 2};
      };
      BlockPos at = this.anchor(stage.arrangement);
      double[][] from = f.place.wavesFrom();
      int[] k = {wave * 3};
      for (int kind = 0, put = 0; kind < 3; kind++) {
         EntityType<? extends FloorMob> type = kind == 0 ? woolgather.get() : kind == 1 ? leadfoot.get() : hushabye.get();
         int count = stage.count(n[kind]);
         for (int i = 0; i < count; i++, put++) {
            double[] c = from[(put + wave) % from.length], p = f.spot(c[0], c[1], at.getY(), 5, 1, 3, k);
            FloorMob mob = stage.add(stage.waveGroup(), type, p[0], p[1] + (kind == 2 ? 4 : 0), p[2], GateB5Hour.yaw(at.getX() - p[0], at.getZ() - p[2]));
            if (mob != null) {
               mob.rouse();
            }
         }
      }
      stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), at.getX(), at.getY() + 3, at.getZ(), 4.0F, 0.6F + wave * 0.06F);
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateB5Hour f = GateB5Hour.of(stage);
      if (f == null) {
         return;
      }
      // a hunt: he walks the terrace; a hold: he comes for the little one; else he is where the moon looks
      double[] at = {0, GateB5Place.FLOOR, GateB5Place.MID};
      if (stage.clear == GateRoll.Clear.HUNT) {
         at = f.spot(f.place.second.x(), f.place.second.z(), f.place.second.level(), 8, 1, 7, new int[] {0});
      } else if (stage.clear == GateRoll.Clear.HOLD) {
         double[] c = f.place.wavesFrom()[0];
         at = f.spot(c[0], c[1], this.anchor(stage.arrangement).getY(), 7, 1, 7, new int[] {0});
      }
      double x = at[0], y = at[1], z = at[2];
      float yaw = stage.clear == GateRoll.Clear.HOLD ? GateB5Hour.yaw(f.place.first.x() - x, f.place.first.z() - z) : 0;
      Mob he = stage.lord(PRIEST, x, y, z, yaw);
      if (he == null) {
         stage.lord(matron.get(), x, y, z, yaw);
      }
      // light stands on the floor, and somebody is in it
      stage.prop("shaft", x, y, z, 0, 2).passing(90);
      stage.sound(SoundEvents.BEACON_POWER_SELECT, x, y + 2, z, 5.0F, 0.6F);
      stage.sound(SoundEvents.BELL_RESONATE, x, y + 2, z, 5.0F, 0.6F);
      Vec3 w = stage.world(x, y + 0.2, z);
      for (int t = 0; t < 50; t += 2) {
         int i = t;
         stage.after(1 + t, () -> {
            // the dust runs together
            for (int s = 0; s < 8; s++) {
               double a = Math.PI * s / 4 + i * 0.12, r = 9 * (1 - i / 50.0);
               stage.level.sendParticles(ParticleTypes.END_ROD, w.x + Math.cos(a) * r, w.y + i * 0.05, w.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
         });
      }
   }

   @Override
   protected void opened(GateStage stage) {
      Vec3 mid = stage.world(0, GateB5Place.FLOOR + 0.3, GateB5Place.MID);
      stage.sound(SoundEvents.BEACON_ACTIVATE, 0, GateB5Place.FLOOR, GateB5Place.MID, 8.0F, 0.6F);
      stage.level.sendParticles(ParticleTypes.END_ROD, mid.x, mid.y, mid.z, 160, 9, 0.2, 9, 0.04);
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      stage.sound(SoundEvents.BELL_BLOCK, 0, GateB5Place.MOONY, GateB5Place.MID, 6.0F, 1.2F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateB5Hour f = GateB5Hour.of(stage);
      if (f == null) {
         return;
      }
      f.phase(phase);
      stage.sound(SoundEvents.BEACON_POWER_SELECT, 0, GateB5Place.MOONY, GateB5Place.MID, 8.0F, 0.5F);
      Mob lord = stage.lord();
      if (lord == null) {
         return;
      }
      if (stage.clear == GateRoll.Clear.HUNT && GateB5Place.far(stage.x(lord.getX()), stage.z(lord.getZ())) > GateB5Place.CRIB) {
         // down to it, where there is more of him
         stage.after(30, () -> {
            if (!stage.won && lord.isAlive()) {
               stage.level.sendParticles(ParticleTypes.END_ROD, lord.getX(), lord.getY() + 2, lord.getZ(), 60, 0.8, 1.6, 0.8, 0.1);
               stage.move(lord, 0, GateB5Place.FLOOR, GateB5Place.MID);
               stage.prop("shaft", 0, GateB5Place.FLOOR, GateB5Place.MID, 0, 2).passing(90);
            }
         });
      }
      if (!(lord instanceof GateLord)) {
         // his own body has no turn to show: the moon shows it for him
         Fx.ring(stage.level, lord.getX(), lord.getY() + 0.4, lord.getZ(), GateB5Hour.SILVER);
         stage.level.sendParticles(ParticleTypes.END_ROD, lord.getX(), lord.getY() + 3, lord.getZ(), 70, 0.6, 1.6, 0.6, 0.1);
         for (var hunter : stage.hunters()) {
            if (hunter.distanceToSqr(lord) < 36) {
               Fight.throwBack(hunter, lord.getX(), lord.getZ(), 4, 0.3);
            }
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateB5Hour f = GateB5Hour.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0) {
         if (stage.clear != GateRoll.Clear.HOLD) {
            f.call(1, f.place.first, 17);
            f.call(2, f.place.second, 17);
         }
         f.call(3, f.place.ward, 12);
      }
      if (f.little != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.little.state() != left) {
            f.little.state(left);
         }
      }
      if (stage.age % 3 == 0) {
         // dust that rises, all over the crib
         var random = stage.level.random;
         double a = random.nextDouble() * Math.PI * 2, d = GateB5Place.CRIB * Math.sqrt(random.nextDouble());
         Vec3 at = stage.world(Math.cos(a) * d, GateB5Place.FLOOR + 0.2, GateB5Place.MID + Math.sin(a) * d);
         stage.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 0, 0, 0.05 + 0.05 * random.nextDouble(), 0, 1);
      }
      if (stage.age % 90 == 0) {
         // it pulls
         int i = stage.age / 90 * 3 % GateB5Place.POSTS;
         double a = GateB5Place.angle(i);
         stage.sound(SoundEvents.LEASH_KNOT_PLACE, Math.sin(a) * GateB5Place.POSTED, 0, GateB5Place.MID + Math.cos(a) * GateB5Place.POSTED, 3.0F, 0.4F);
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.mood() == NIGHT) {
         stage.mood(LATE);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 300;
   }

   /** How far on its way home it is at this tick of the ending, 0 to 1: its art asks too. */
   public static double way(double t) {
      double k = Math.clamp((t - FREE - 14) / (ARRIVES - FREE - 14), 0.0, 1.0);
      return k * k * (1.6 - 0.6 * k);
   }

   /** It goes home. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateB5Hour f = GateB5Hour.of(stage);
      if (f == null) {
         return;
      }
      double moony = GateB5Place.MOONY, mid = GateB5Place.MID;
      if (t == 0) {
         f.still();
         stage.mood(HELD);
         stage.sound(SoundEvents.BEACON_AMBIENT, 0, moony, mid, 8.0F, 0.5F);
      }
      int rope = (t - LETS_GO) / APART;
      if (t >= LETS_GO && (t - LETS_GO) % APART == 0 && rope < GateB5Place.POSTS) {
         if (rope == 0) {
            f.ropes.state(1);
         }
         double a = GateB5Place.angle(rope);
         stage.sound(SoundEvents.LEASH_KNOT_BREAK, Math.sin(a) * 26, 2, mid + Math.cos(a) * 26, 6.0F, 0.5F);
         stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0, moony, mid, 6.0F, (float)Math.pow(2, new int[] {-5, -3, -1, 0, 2, 4, 5, 7}[rope] / 12.0));
      }
      if (t == FREE - 24) {
         // the same moon, carved, a hair larger: behind it the blocks go
         f.foundling = stage.prop("foundling", 0, 0, 0, 0, 0);
      }
      if (t >= FREE - 18 && t < FREE - 2) {
         List<BlockPos> all = GateB5Place.moon();
         int from = all.size() * (t - FREE + 18) / 16, to = all.size() * (t - FREE + 19) / 16;
         for (int i = from; i < to; i++) {
            stage.level.setBlock(stage.middle.offset(all.get(i)), Blocks.AIR.defaultBlockState(), 2);
         }
      }
      if (t == FREE) {
         stage.mood(GOES);
         f.foundling.state(1);
         f.adrift.state(1);
         stage.sound(SoundEvents.BEACON_POWER_SELECT, 0, moony, mid, 10.0F, 1.2F);
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, moony, mid, 10.0F, 0.6F);
         Vec3 at = stage.world(0, moony, mid);
         stage.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 260, 7, 7, 7, 0.12);
      }
      if (t > FREE + 20 && t <= ARRIVES) {
         // weight comes back, gently
         double k = (t - FREE - 20) / (double)(ARRIVES - FREE - 20);
         f.less = GateB5Weight.DOWN * (1 - Math.floor(k * 12) / 12);
      }
      if (t > FREE && t < ARRIVES && t % 26 == 0) {
         stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0, moony + (t - FREE) * 0.4, mid - (t - FREE) * 0.4, 6.0F, 0.75F + (t - FREE) * 0.007F);
      }
      if (t == ARRIVES) {
         stage.mood(HOME);
         f.foundling.discard();
         stage.sound(SoundEvents.BELL_RESONATE, 0, 20, -60, 10.0F, 1.6F);
         stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, 10, 0, 8.0F, 1.0F);
      }
      if (t > ARRIVES && t % 11 == 0) {
         // crickets
         double a = t * 0.9;
         stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), Math.sin(a) * 40, 1, mid + Math.cos(a) * 40, 1.2F, 2.0F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      colour(stage, Biomes.THE_VOID);
      GateB5Hour.forget(stage);
   }
}
