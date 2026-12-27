package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate s6, The Thousand Swords (docs/gates/s6-thousand-swords.md): a bare hill where nothing moves, a sword on it for
 * everyone he beat, and the one who waits at the top to be the thousandth. The ground is in {@link GateS6Hill}, what is carved
 * in {@link GateS6Shapes}, every sword form in {@link GateS6Forms}, what happens during one fight in {@link GateS6Run}.
 */
public final class GateS6 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateS6Beaten.Novice>> novice;
   private static DeferredHolder<EntityType<?>, EntityType<GateS6Beaten.Magpie>> magpie;
   private static DeferredHolder<EntityType<?>, EntityType<GateS6Beaten.Lender>> lender;
   private static DeferredHolder<EntityType<?>, EntityType<GateS6Beaten.Answerer>> answerer;
   private static DeferredHolder<EntityType<?>, EntityType<GateS6Beaten.Sunderer>> sunderer;
   private static DeferredHolder<EntityType<?>, EntityType<GateS6Beaten.Quick>> quick;
   private static DeferredHolder<EntityType<?>, EntityType<GateS6Thole>> thole;
   /** The ending, in ticks from his last blow. The art counts from the same moment. */
   public static final int BOW = 20, COME = 34, GOES = 90, LIGHTS = 140, SINKS = 200, LAST = 246;
   /** How far the lights go outwards in a tick. */
   public static final double SPREADS = 1.05;
   /** The practice beat of those who sleep. */
   public static final int BEAT = 60;

   public GateS6() {
      super("s6", 0xE9E2CF);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:diamond", 12, 16), GateSpoils.e("minecraft:grindstone", 2, 4));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-97, -57, -97, 97, 72, 97);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, GateS6Hill.FOOT, 86);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 0);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return arrangement == 0 ? new BlockPos(0, GateS6Hill.YARD, 60) : new BlockPos(50, GateS6Hill.LOW, 46);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, 0, -4);
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear, int arrangement) {
      if (clear != GateRoll.Clear.HOLD) {
         return this.chest();
      }
      double[] at = GateS6Spots.chest(arrangement);
      return BlockPos.containing(at[0], at[1], at[2]);
   }

   @Override
   public double lordReach() {
      return 19.0;
   }

   @Override
   public int fallBelow() {
      return -50;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateS6Hill.build(canvas, arrangement);
   }

   /** Nobody digs a way of their own up to him, nor the stones from under the slot. */
   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      double far = Math.hypot(place.getX(), place.getZ());
      BlockPos anchor = this.anchor(stage.arrangement);
      return (far < 18.0 || far > 34.0) && Math.hypot(place.getX(), place.getZ() - GateS6Hill.EMPTY_Z) > 3.0 && Math.hypot(place.getX() - anchor.getX(), place.getZ() - anchor.getZ()) > 3.0;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.POLISHED_ANDESITE);
   }

   @Override
   public ParticleOptions leak() {
      return new DustParticleOptions(Vec3.fromRGB24(0xE6D6A4).toVector3f(), 0.9F);
   }

   // ---------------------------------------------------------------- shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateS6Shapes.make(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "near", "giants", "stand_long", "stand_twin", "stand_great", "stand_needle", "flung", "pale", "hedge", "company", "own", "candles", "first", "vigil", "thole", "novice", "magpie", "lender",
         "answerer", "sunderer", "quick");
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "near", "giants" -> 200.0;
         case "company" -> 60.0;
         case "flung" -> 48.0;
         default -> 32.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("foot", 0, GateS6Hill.FOOT + 0.5, 86, 180, -8), new View("yard", 9, GateS6Hill.YARD + 0.5, 71, 150, 2), new View("mere", -38, GateS6Hill.LOW + 0.5, 53, 120, 4),
         new View("school", -50, GateS6Hill.HIGH + 0.5, 13, 140, -2), new View("shoulder", 8, GateS6Hill.SHOULDER + 0.5, 38, 170, -8), new View("round", 0, 0.5, 15, 180, 2), new View("back", 0, 0.5, -14, 0, 0),
         new View("high", 46, 34, 62, 142, 26), new View("novice", 0, 0.5, 4, 180, 0, 28, "novice", GateS6Beaten.Novice.TWO), new View("magpie", 0, 0.5, 4, 180, 0, 30, "magpie", GateS6Beaten.Magpie.FLURRY),
         new View("lender", 0, 0.5, 4, 180, 0, 16, "lender", GateS6Beaten.Lender.LOAN), new View("answerer", 0, 0.5, 4, 180, 0, 20, "answerer", GateS6Beaten.Answerer.GUARD),
         new View("sunderer", 0, 0.5, 4, 180, -4, 24, "sunderer", GateS6Beaten.Sunderer.HEW), new View("quick", 0, 0.5, 4, 180, 0, 20, "quick", GateS6Beaten.Quick.DRAW),
         new View("thole", 0, 0.5, 4, 180, -4, 40, "thole", GateS6Thole.LONG_A), new View("lesson", 0, 0.5, 4, 180, -4, 108, "thole", GateS6Thole.LESSON));
   }

   // ---------------------------------------------------------------- what its art asks

   /** How much larger or smaller than the plain figure this one is carved. */
   public static double scale(String shape) {
      return switch (shape) {
         case "novice" -> GateS6Shapes.NOVICE;
         case "magpie" -> GateS6Shapes.MAGPIE;
         case "lender" -> GateS6Shapes.LENDER;
         case "answerer" -> GateS6Shapes.ANSWERER;
         case "sunderer" -> GateS6Shapes.SUNDERER;
         case "quick" -> GateS6Shapes.QUICK;
         default -> GateS6Shapes.THOLE;
      };
   }

   /** How many swords stand round the Round, each a bone of its own. */
   public static int swordsNear() {
      return GateS6Hill.NEAR;
   }

   /** Where a sword stands: x, foot, z. */
   public static double[] sword(int i) {
      return GateS6Hill.swords()[i];
   }

   private static float[] lies;

   /** How far over a sword near the Round falls when it falls outwards, in degrees: until it lies on the hill as that rises or drops there. */
   public static float lies(int i) {
      if (lies == null) {
         float[] all = new float[GateS6Hill.NEAR];
         for (int k = 0; k < all.length; k++) {
            double[] w = sword(k);
            double far = Math.hypot(w[0], w[2]), x = w[0] / far, z = w[2] / far, up = -9;
            for (double d = 0.8; d <= 2.8; d += 0.5) {
               up = Math.max(up, Math.toDegrees(Math.atan2(GateS6Hill.foot(w[0] + x * d, w[2] + z * d) + 0.12 - w[1], d)));
            }
            all[k] = (float)Math.clamp(90.0 - up, 24.0, 100.0);
         }
         lies = all;
      }
      return lies[i];
   }

   public static int companySize() {
      return GateS6Shapes.COMPANY;
   }

   /** Where one of the beaten stands to bow: x, foot, z. */
   public static double[] company(int i) {
      return GateS6Shapes.company()[i];
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      novice = FloorMob.type("gs6", "novice", GateS6Beaten.Novice::new, 0.7F, 1.95F);
      magpie = FloorMob.type("gs6", "magpie", GateS6Beaten.Magpie::new, 0.7F, 1.85F);
      lender = FloorMob.type("gs6", "lender", GateS6Beaten.Lender::new, 0.7F, 2.0F);
      answerer = FloorMob.type("gs6", "answerer", GateS6Beaten.Answerer::new, 0.75F, 2.05F);
      sunderer = FloorMob.type("gs6", "sunderer", GateS6Beaten.Sunderer::new, 1.2F, 2.9F);
      quick = FloorMob.type("gs6", "quick", GateS6Beaten.Quick::new, 0.85F, 2.4F);
      thole = FloorMob.type("gs6", "thole", GateS6Thole::new, 0.9F, 2.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(novice.get(), FloorMob.stats(0.7, 0.8, 0.27).build());
      event.put(magpie.get(), FloorMob.stats(0.8, 0.7, 0.34).build());
      event.put(lender.get(), FloorMob.stats(0.9, 0.9, 0.24).build());
      event.put(answerer.get(), FloorMob.stats(1.3, 1.0, 0.25).build());
      event.put(sunderer.get(), FloorMob.stats(4.0, 1.4, 0.23).build());
      event.put(quick.get(), FloorMob.stats(3.4, 1.2, 0.30).build());
      event.put(thole.get(), GateLord.lord(Rank.S, 1.5, 0.29).build());
   }

   private static EntityType<? extends GateS6Beaten> type(char kind) {
      return switch (kind) {
         case GateS6Spots.MAGPIE -> magpie.get();
         case GateS6Spots.LENDER -> lender.get();
         case GateS6Spots.ANSWERER -> answerer.get();
         case GateS6Spots.SUNDERER -> sunderer.get();
         case GateS6Spots.QUICK -> quick.get();
         default -> novice.get();
      };
   }

   @Override
   public int enemies() {
      return 30;
   }

   @Override
   public int areas() {
      return 4;
   }

   // ---------------------------------------------------------------- the beginning

   @Override
   protected void begin(GateStage stage) {
      GateS6Run run = GateS6Run.of(stage);
      boolean purge = stage.clear == GateRoll.Clear.PURGE;
      run.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      run.near = stage.prop("near", 0, 0, 0, 0, 0);
      run.giants = stage.prop("giants", 0, 0, 0, 0, 0);
      stage.mood(stage.red ? 1 : 0);
      this.first(stage, run);
      switch (stage.clear) {
         case PURGE -> {
            for (int group = 1; group <= 4; group++) {
               this.group(stage, group);
            }
            run.raise();
            run.vigil = stage.prop("vigil", 0, 0, GateS6Hill.EMPTY_Z + 1.7, 180, 0);
            run.hedge = stage.prop("hedge", 0, GateS6Hill.SHOULDER, 29, 0, 0);
            this.stair(run, true);
         }
         case HUNT -> {
            // they stand and watch, and only a blow wakes them: his duel is his own
            this.group(stage, 1);
            this.group(stage, 4);
         }
         case HOLD -> {
            BlockPos at = this.anchor(stage.arrangement);
            run.candles = stage.prop("candles", at.getX(), at.getY(), at.getZ(), 0, 100);
         }
      }
      if (stage.red) {
         this.guest(stage, purge);
      }
   }

   /** The way up: the crossed swords at the foot of the stair, and the wall of swords round the Round, which nobody climbs through before that. */
   private void stair(GateS6Run run, boolean shut) {
      for (int[] at : GateS6Spots.wall()) {
         run.barrier(at[0], -2, at[1], at[0], 6, at[1], shut);
      }
      run.barrier(-6, GateS6Hill.SHOULDER, 29, 6, GateS6Hill.SHOULDER + 4, 29, shut);
   }

   private void put(GateStage stage, int group, char kind, double x, double z, double yaw) {
      GateS6Beaten mob = stage.add(group, type(kind), x, GateS6Hill.foot(x, z), z, (float)yaw);
      if (mob != null) {
         mob.kneels(kind != GateS6Spots.NOVICE && (group > 100 || Math.floorMod((int)(x * 3 + z * 5), 3) != 0));
      }
   }

   private void group(GateStage stage, int group) {
      for (GateS6Spots.Spot spot : GateS6Spots.of(group, stage.arrangement)) {
         boolean elite = spot.kind() == GateS6Spots.SUNDERER || spot.kind() == GateS6Spots.QUICK;
         int many = Math.min(spot.at().length, elite ? stage.elites(spot.usual()) : stage.count(spot.usual()));
         for (int i = 0; i < many; i++) {
            this.put(stage, group, spot.kind(), spot.at()[i][0], spot.at()[i][1], spot.at()[i][2]);
         }
      }
   }

   /** A red gate has a guest, where the way does not lead through. */
   private void guest(GateStage stage, boolean purge) {
      double s = stage.arrangement == 0 ? 1 : -1;
      Mob guest = purge ? stage.pack("cataclysm:kobolediator", s * 57, GateS6Hill.HIGH, 5, 0) : null;
      if (guest == null && purge) {
         this.put(stage, GateS6Spots.GUEST, GateS6Spots.SUNDERER, s * 57, 5, 0);
         this.put(stage, GateS6Spots.GUEST, GateS6Spots.QUICK, s * 57, 1, 0);
      }
   }

   /** A child's wooden sword, two cups, no knot. */
   private void first(GateStage stage, GateS6Run run) {
      double[] at = GateS6Hill.hidden(stage.arrangement);
      stage.prop("first", at[0], at[1], at[2], (float)at[3], 0, 1.4F, 1.4F, (sword, hunter) -> {
         if (sword.state() != 0) {
            return;
         }
         sword.state(1);
         run.finder = hunter.getUUID();
         stage.sound(SoundEvents.WOOD_PLACE, at[0], at[1] + 0.6, at[2], 0.8F, 1.6F);
         stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), at[0], at[1] + 1, at[2], 0.8F, 0.8F);
         stage.find(hunter);
      });
   }

   // ---------------------------------------------------------------- a hold

   private static final String[] WAVES = {"nnnn", "mml", "aal", "snn", "mmla", "qam", "sq"};

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      double[][] at = GateS6Spots.waves(stage.arrangement);
      String who = WAVES[Math.min(wave, WAVES.length) - 1];
      List<Character> come = new ArrayList<>();
      for (char kind : new char[] {'s', 'q', 'n', 'a', 'm', 'l'}) {
         int usual = (int)who.chars().filter(c -> c == kind).count();
         int many = usual == 0 ? 0 : kind == 's' || kind == 'q' ? stage.elites(usual) : stage.count(usual);
         for (int i = 0; i < many; i++) {
            come.add(kind);
         }
      }
      BlockPos anchor = this.anchor(stage.arrangement);
      for (int i = 0; i < come.size(); i++) {
         double[] p = at[(i + wave * 5) % at.length];
         double x = p[0] + (i >= at.length ? 1.2 : 0.0), z = p[1], y = GateS6Hill.foot(x, z);
         this.put(stage, stage.waveGroup(), come.get(i), x, z, Math.toDegrees(Math.atan2(anchor.getZ() - z, anchor.getX() - x)) - 90.0);
         // their sword comes down out of the sky beside them
         FloorProp sword = stage.prop("flung", x + 0.7, y + 19, z, 0, GateS6Run.state(1.0, -90.0, false));
         sword.passing(20);
         stage.after(20 + i % 3, () -> stage.sound(SoundEvents.TRIDENT_HIT_GROUND, x, y + 0.5, z, 1.2F, 0.8F));
      }
   }

   // ---------------------------------------------------------------- the way opens, and he rises

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group < 4) {
         // up there somebody has heard it
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 10, 0, 5.0F, 0.5F);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      GateS6Run run = GateS6Run.of(stage);
      if (run.hedge != null) {
         run.hedge.state(1);
         stage.sound(SoundEvents.CHAIN_BREAK, 0, GateS6Hill.SHOULDER + 1, 29, 4.0F, 0.6F);
         stage.sound(SoundEvents.ANVIL_LAND, 0, GateS6Hill.SHOULDER + 1, 29, 1.6F, 1.8F);
         stage.after(16, () -> this.stair(run, false));
      }
      stage.after(50, () -> stage.sound(SoundEvents.BELL_RESONATE, 0, 6, 0, 6.0F, 1.5F));
   }

   @Override
   protected void lord(GateStage stage) {
      GateS6Run run = GateS6Run.of(stage);
      if (run.vigil != null) {
         run.vigil.discard();
         run.vigil = null;
      }
      switch (stage.clear) {
         case PURGE -> stage.lord(thole.get(), 0, 0, GateS6Hill.EMPTY_Z + 1.7, 180);
         case HUNT -> {
            double[] at = GateS6Hill.through(stage.arrangement)[4];
            stage.lord(thole.get(), at[0], at[1], at[2], at[0] < 0 ? -90 : 90);
         }
         case HOLD -> {
            if (stage.arrangement == 0) {
               stage.lord(thole.get(), -12, GateS6Hill.YARD, 64, -90);
            } else {
               stage.lord(thole.get(), 61, GateS6Hill.LOW, 46, 90);
            }
         }
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      if (phase < 3) {
         return;
      }
      GateS6Run run = GateS6Run.of(stage);
      stage.after(28, () -> {
         stage.mood(2);
         run.near.state(1);
         run.stands.forEach(stand -> stand.prop.discard());
         run.stands.clear();
         this.everyone(stage, SoundEvents.ELYTRA_FLYING, 0.14F, 0.6F);
      });
      for (int i = 0; i < 6; i++) {
         double a = i * 1.05;
         stage.after(34 + i * 6, () -> {
            stage.sound(SoundEvents.CHAIN_FALL, Math.sin(a) * 23, 1, Math.cos(a) * 23, 2.0F, 0.6F);
            stage.sound(SoundEvents.ANVIL_PLACE, Math.sin(a + 2) * 25, 1, Math.cos(a + 2) * 25, 0.8F, 1.8F);
         });
      }
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateS6Run run = GateS6Run.of(stage);
      run.tick();
      if (stage.won) {
         return;
      }
      if (stage.clear == GateRoll.Clear.HOLD && stage.age % 10 == 0) {
         // they get up while there is room for them
         for (FloorMob mob : stage.group(stage.waveGroup())) {
            if (mob.asleep() && mob.tickCount > 24 && stage.awake() < stage.most()) {
               mob.rouse();
            }
         }
         int left = stage.anchor();
         if (run.candles != null && run.candles.state() != left && (Math.abs(left - run.candles.state()) >= 3 || left < 4)) {
            run.candles.state(left);
         }
      }
      if (stage.lord() instanceof GateS6Thole he && he.isAlive()) {
         if (stage.clear == GateRoll.Clear.HUNT && he.lonely()) {
            this.meets(stage, he);
         }
         if (he.phase() >= 3) {
            this.wind(stage, run);
         }
      } else if (stage.level.getGameTime() % BEAT == 18 && stage.group(1).stream().anyMatch(FloorMob::asleep)) {
         // the one sound of the place: the novices, all at once
         stage.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0, GateS6Hill.YARD + 1, 62, 1.2F, 0.7F);
         stage.sound(SoundEvents.WOOL_FALL, 0, GateS6Hill.YARD, 62, 1.6F, 0.6F);
      }
   }

   /** Nobody comes to him, so he stands at the next place of the way, before them. */
   private void meets(GateStage stage, GateS6Thole he) {
      double[] best = null;
      double most = 1e9;
      for (double[] p : GateS6Hill.through(stage.arrangement)) {
         for (ServerPlayer hunter : stage.hunters()) {
            double off = Math.abs(Math.hypot(stage.x(hunter.getX()) - p[0], stage.z(hunter.getZ()) - p[2]) - 14.0);
            if (off < most) {
               most = off;
               best = p;
            }
         }
      }
      if (best != null) {
         stage.move(he, best[0], GateS6Hill.foot(best[0], best[2]) + 0.05, best[2]);
         he.appears();
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, best[0], best[1] + 1, best[2], 3.0F, 0.6F);
      }
   }

   /** Nothing has moved here for a hundred years. Now the straw goes by, to the east. */
   private void wind(GateStage stage, GateS6Run run) {
      if (stage.age % 2 != 0) {
         return;
      }
      RandomSource r = stage.level.getRandom();
      ParticleOptions straw = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState());
      for (ServerPlayer p : stage.watchers()) {
         for (int i = 0; i < 2; i++) {
            stage.level.sendParticles(p, r.nextInt(3) == 0 ? ParticleTypes.WHITE_ASH : straw, false, p.getX() - 6 + r.nextGaussian() * 8, p.getY() + 0.6 + r.nextDouble() * 4, p.getZ() + r.nextGaussian() * 9, 0, 1.0, 0.08, 0.1, 0.45);
         }
         if (stage.age % 160 == 0) {
            p.playNotifySound(SoundEvents.ELYTRA_FLYING, SoundSource.AMBIENT, 0.09F, 0.6F);
         }
      }
   }

   private void everyone(GateStage stage, SoundEvent sound, float volume, float pitch) {
      for (ServerPlayer p : stage.watchers()) {
         p.playNotifySound(sound, SoundSource.AMBIENT, volume, pitch);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 272;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateS6Run run = GateS6Run.of(stage);
      switch (t) {
         case 0 -> this.stop(stage, run);
         case BOW -> stage.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), run.endX, run.endY + 1, run.endZ, 1.6F, 0.7F);
         case COME -> {
            run.company = stage.prop("company", 0, 0, 0, 0, 0);
            stage.sound(SoundEvents.WOOL_STEP, 0, 1, 24, 3.0F, 0.5F);
         }
         case GOES -> stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, run.endX, run.endY + 1, run.endZ, 3.0F, 0.6F);
         case LIGHTS - 6 -> {
            if (run.fallen != null) {
               run.fallen.discard();
            }
            BlockPos slot = this.slot(stage);
            run.own = stage.prop("own", slot.getX(), stage.clear == GateRoll.Clear.HOLD ? slot.getY() + 0.5 : slot.getY(), slot.getZ(), 0, 0);
            stage.sound(SoundEvents.TRIDENT_HIT_GROUND, slot.getX(), slot.getY() + 1, slot.getZ(), 2.0F, 0.6F);
            this.everyone(stage, SoundEvents.BELL_RESONATE, 0.8F, 0.6F);
         }
         case LIGHTS -> {
            run.near.state(run.near.state() == 1 ? 3 : 2);
            run.hall.state(1);
         }
         case SINKS -> {
            run.giants.state(1);
            this.everyone(stage, SoundEvents.WARDEN_DIG, 0.25F, 0.5F);
         }
         case LAST -> {
            run.own.state(1);
            this.everyone(stage, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.9F, 1.6F);
         }
         default -> {
         }
      }
      if (t > GOES && t < LIGHTS - 6 && run.fallen != null) {
         // from the feet up
         double up = (t - GOES) / (double)(LIGHTS - 6 - GOES) * 2.6;
         Vec3 at = stage.world(run.endX, run.endY + up, run.endZ);
         stage.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 3, 0.25, 0.08, 0.25, 0.015);
         Fx.motes(stage.level, at.x, at.y, at.z, 5, 0.3, 0.03, GateS6Run.GOLD);
      }
      if (t >= LIGHTS && t < LIGHTS + 100) {
         this.lights(stage, run, t);
      }
      if (t >= LAST) {
         BlockPos slot = this.slot(stage);
         Vec3 at = stage.world(slot.getX(), slot.getY() + 1.6 + (t - LAST) * 0.9, slot.getZ());
         for (ServerPlayer p : stage.watchers()) {
            stage.level.sendParticles(p, ParticleTypes.END_ROD, true, at.x, at.y, at.z, 4, 0.05, 0.3, 0.05, 0.0);
         }
      }
   }

   private BlockPos slot(GateStage stage) {
      return stage.clear == GateRoll.Clear.HOLD ? this.anchor(stage.arrangement) : BlockPos.containing(0, 0, GateS6Hill.EMPTY_Z);
   }

   /** From each sword a point of light rises: the nearest first, then ring after ring. */
   private void lights(GateStage stage, GateS6Run run, int t) {
      double from = (t - LIGHTS) * SPREADS, to = from + SPREADS;
      for (double[] sword : GateS6Hill.swords()) {
         double far = Math.hypot(sword[0], sword[2]);
         if (far < from || far >= to) {
            continue;
         }
         Vec3 at = stage.world(sword[0], sword[1] + 1.4, sword[2]);
         for (ServerPlayer p : stage.watchers()) {
            if (p.distanceToSqr(at) < 110 * 110) {
               stage.level.sendParticles(p, ParticleTypes.END_ROD, true, at.x, at.y, at.z, 0, 0.0, 1.0, 0.0, 0.55);
            }
         }
      }
      if (t % 9 == 0) {
         this.everyone(stage, SoundEvents.NOTE_BLOCK_CHIME.value(), 0.35F, 0.6F + (t - LIGHTS) * 0.012F);
      }
   }

   /** He does not fall. */
   private void stop(GateStage stage, GateS6Run run) {
      run.clear();
      stage.mood(3);
      Mob lord = stage.lord();
      double x = lord == null ? 0 : stage.x(lord.getX()), y = lord == null ? 0 : stage.y(lord.getY()), z = lord == null ? -2 : stage.z(lord.getZ());
      BlockPos chest = this.chest(stage.clear, stage.arrangement);
      if (Math.hypot(x - chest.getX(), z - chest.getZ()) < 2.2) {
         x = chest.getX() + 2.4;
      }
      // to whoever is nearest: the last blow was theirs, more likely than not
      float yaw = lord == null ? 0 : lord.getYRot();
      ServerPlayer near = null;
      for (ServerPlayer p : stage.watchers()) {
         if (lord != null && (near == null || p.distanceToSqr(lord) < near.distanceToSqr(lord))) {
            near = p;
         }
      }
      if (near != null) {
         yaw = (float)Math.toDegrees(Math.atan2(stage.z(near.getZ()) - z, stage.x(near.getX()) - x)) - 90.0F;
      }
      run.endX = x;
      run.endY = y;
      run.endZ = z;
      run.fallen = stage.prop("vigil", x, y, z, yaw, 1);
      run.stands.forEach(stand -> stand.prop.discard());
      run.stands.clear();
      stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, x, y + 1, z, 2.0F, 0.5F);
   }

   @Override
   protected void ended(GateStage stage) {
      GateS6Run.forget(stage);
   }
}
