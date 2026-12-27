package com.sololeveling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate a7, The Sky Whalers: black ships on a sea of cloud, at night, and four whales on chains between them that hold the
 * light of the sky in their song. Nobody can hurt one; hunters can let them go. Lord: Thole, the Harpooner. The plan is
 * docs/gates/a7-sky-whalers.md.
 */
public final class GateA7 extends GatePlan {
   /** What a hold defends: the Capstan the Mother's chain runs out through. */
   static final BlockPos CAPSTAN = new BlockPos(0, 0, 6);
   /** How the place looks: quiet, drawn in, singing, the end. */
   static final int QUIET = 0, TIGHT = 1, SINGS = 2, END = 3;
   private static final int SIDE = 7, OVER = 9;

   private static DeferredHolder<EntityType<?>, EntityType<GateA7Creatures.Slicker>> slicker;
   private static DeferredHolder<EntityType<?>, EntityType<GateA7Creatures.Lampwing>> lampwing;
   private static DeferredHolder<EntityType<?>, EntityType<GateA7Creatures.Bight>> bight;
   private static DeferredHolder<EntityType<?>, EntityType<GateA7Elites.Cooper>> cooper;
   private static DeferredHolder<EntityType<?>, EntityType<GateA7Elites.Figurehead>> figurehead;
   private static DeferredHolder<EntityType<?>, EntityType<GateA7Thole>> thole;

   /** What is remembered of one fight. */
   private static final class Run {
      final FloorMob[][] elites = new FloorMob[2][2];
      final Map<UUID, Float> health = new HashMap<>();
      FloorProp anchor;
      Mob guest;
      Vec3 guestAt;
      int quiet;
      boolean opened, coat;
   }

   private static final Map<GateStage, Run> RUNS = new StageMap<>();

   public GateA7() {
      super("a7", 0x46F0A4);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:bone_block", 32, 64), GateSpoils.e("minecraft:sea_lantern", 24, 48), GateSpoils.e("alexsmobs:ambergris", 1, 2));
   }

   private static Run run(GateStage stage) {
      return RUNS.computeIfAbsent(stage, s -> new Run());
   }

   @Override
   protected void ended(GateStage stage) {
      RUNS.remove(stage);
      GateA7Whales.forget(stage);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-82, -30, -82, 82, 62, 82);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, -2, 71);
   }

   @Override
   public BlockPos heart() {
      return BlockPos.ZERO;
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return CAPSTAN;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateA7Place.build(canvas, arrangement);
      // the way to the Lord is open as long as nobody has shut it
      for (int row = 0; row < GateA7Place.ROWS; row++) {
         for (GateA7Place.Row block : GateA7Place.row(row)) {
            canvas.set(block.at().getX(), block.at().getY(), block.at().getZ(), block.state());
         }
      }
   }

   @Override
   public int fallBelow() {
      return -11;
   }

   @Override
   public float fallCost() {
      return .10F;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      // not on the Last Boards, which come and go
      return y > -8 && !(Math.abs(x) < 4.5 && z < -35.5 && z > -54.5);
   }

   @Override
   protected BlockPos back(GateStage stage) {
      Mob lord = stage.lord();
      boolean here = lord != null && !(lord instanceof GateA7Thole one && one.hunts());
      return stage.won || here || stage.clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, 9) : this.entry();
   }

   /** From a ship whose whale is free, or the next, nobody falls for long: she brings them up, and it costs them nothing. */
   @Override
   protected void fell(FloorStage stage, ServerPlayer player) {
      if (!(stage instanceof GateStage gate)) {
         return;
      }
      GateA7Whales whales = GateA7Whales.of(gate);
      if (whales.freed() == 0 || !kept(gate, whales, gate.x(player.getX()), gate.z(player.getZ()))) {
         return;
      }
      Float before = run(gate).health.get(player.getUUID());
      if (before != null && before > player.getHealth()) {
         player.setHealth(Math.min(player.getMaxHealth(), before));
      }
      gate.level.sendParticles(ParticleTypes.GLOW, player.getX(), player.getY() + 1, player.getZ(), 26, .6, .9, .6, .05);
      gate.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.NEUTRAL, 1.4F, .5F);
   }

   private static boolean kept(GateStage stage, GateA7Whales whales, double x, double z) {
      if (stage.clear == GateRoll.Clear.HOLD) {
         return true;
      }
      for (int w = 0; w < 3; w++) {
         int[] s = GateA7Place.SLOTS[w];
         double r = Math.hypot(GateA7Whales.side(stage, x) - s[0], z - s[2]);
         // her ship, the boards that lead on from it, and what lies at their end
         boolean next = w < 2 ? Math.hypot(GateA7Whales.side(stage, x) - GateA7Place.SLOTS[w + 1][0], z - GateA7Place.SLOTS[w + 1][2]) < 27 : Math.abs(x) < 16 && z < 38 && z > -56;
         if (whales.free[w] && (r < 33 || next)) {
            return true;
         }
      }
      return false;
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return false;
   }

   @Override
   public double lordReach() {
      return 26;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.BLACK_TERRACOTTA, Blocks.DARK_OAK_PLANKS, Blocks.VERDANT_FROGLIGHT);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.GLOW;
   }

   /** Threads of green and violet that rise along the ring like a curtain; and now and then, very soft, a call. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      for (int i = 0; i < 5; i++) {
         double z = (level.random.nextDouble() * 2 - 1) * ring * .85, share = Math.sqrt(Math.max(0, 1 - z * z / (ring * ring)));
         double y = at.y - ring * share + level.random.nextDouble() * ring * share * 1.7;
         boolean high = y > at.y + ring * .2;
         level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(high ? 0x9A6CFF : 0x46F0A4).toVector3f(), high ? 1.5F : 1.1F), at.x + .3 * Math.sin(z * 1.6 + now * .03), y, at.z + z, 2, .05, .35, .05, 0);
      }
      if (now % 240 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.CONDUIT_AMBIENT, SoundSource.HOSTILE, .4F, .6F);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.DOLPHIN_AMBIENT_WATER, SoundSource.HOSTILE, .25F, .5F);
      }
   }

   /** A chain from its top to the ground, and a lantern beside its foot. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int z = (int)Math.ceil(ring * .55), high = (int)Math.round(ring + Math.sqrt(Math.max(0, ring * ring - z * z)));
      for (int y = 0; y < high; y++) {
         BlockPos pos = foot.offset(1, y, z);
         if (level.getBlockState(pos).isAir()) {
            level.setBlock(pos, Blocks.CHAIN.defaultBlockState(), 2);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         BlockPos pos = foot.offset(2 * side, 0, -z);
         if (level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
            level.setBlock(pos, Blocks.LANTERN.defaultBlockState(), 2);
         }
      }
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return List.of("hall", "mother", "kin", "chain", "pin", "brow", "iron", "cask", "anchor", "bottle", "coat", "slicker", "lampwing", "bight", "cooper", "figurehead", "thole");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateA7Shapes.shape(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "mother", "kin" -> 400;
         case "chain" -> 90;
         case "iron", "cask" -> 60;
         default -> 24;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("tender", 2, -1.5, 75, 172, -8), new View("first", -46, 3, 50, 150, -2), new View("pin", -53, 3, 41, 158, 6), new View("second", -46, 1, -6, 165, -4), new View("third", 20, 1, -58, 75, -4),
         new View("quiet", 50, 4, 38, 180, 2), new View("boats", 53, -3, 6, 195, -10), new View("last", 0, 1, -56, 0, -6), new View("deck", 0, 1.5, 24, 180, -10), new View("mother", -6, 1, 10, 235, -24),
         new View("over", 66, 58, 82, 142, 32), new View("under", -20, -6, 48, 215, -14),
         new View("slicker", 0, .5, 10, 180, -8, 13, "slicker", GateA7Creatures.Slicker.GAFF), new View("lampwing", 0, .5, 10, 180, -14, 12, "lampwing", GateA7Creatures.Lampwing.SWOOP), new View("bight", 0, .5, 10, 180, -2, 11, "bight", GateA7Creatures.Bight.LASH),
         new View("cooper", 0, .5, 11, 180, -10, 20, "cooper", GateA7Elites.Cooper.HOOP), new View("figurehead", 0, .5, 11, 180, -10, 24, "figurehead", GateA7Elites.Figurehead.SONG),
         new View("gaff", 0, .5, 11, 180, -12, 14, "thole", GateA7Thole.GAFF), new View("iron", 0, .5, 11, 180, -12, 26, "thole", GateA7Thole.IRON), new View("rain", 0, .5, 11, 180, -14, 20, "thole", GateA7Thole.RAIN),
         new View("chain", 0, .5, 11, 180, -12, 48, "thole", GateA7Thole.CHAIN), new View("head", 0, .5, 11, 180, -12, 60, "thole", GateA7Thole.HEAD), new View("hand", 0, .5, 11, 180, -12, 30, "thole", GateA7Thole.HAND),
         new View("tow", 0, .5, 11, 180, -12, 18, "thole", GateA7Thole.TOW), new View("star", 0, .5, 11, 180, -12, 33, "thole", GateA7Thole.STAR));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      slicker = FloorMob.type("ga7", "slicker", GateA7Creatures.Slicker::new, .8F, 2.0F);
      lampwing = FloorMob.type("ga7", "lampwing", GateA7Creatures.Lampwing::new, .8F, .8F);
      bight = FloorMob.type("ga7", "bight", GateA7Creatures.Bight::new, 1.2F, 1.5F);
      cooper = FloorMob.type("ga7", "cooper", GateA7Elites.Cooper::new, 2.4F, 4.6F);
      figurehead = FloorMob.type("ga7", "figurehead", GateA7Elites.Figurehead::new, 1.6F, 4.2F);
      thole = FloorMob.type("ga7", "thole", GateA7Thole::new, 2.0F, 7.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(slicker.get(), FloorMob.stats(1.0, 1.0, .25).build());
      event.put(lampwing.get(), FloorMob.stats(.55, 1.0, .30).build());
      event.put(bight.get(), FloorMob.stats(1.1, 1.0, .22).build());
      event.put(cooper.get(), FloorMob.stats(6.0, 1.3, .21).build());
      event.put(figurehead.get(), FloorMob.stats(5.0, 1.1, .27).build());
      event.put(thole.get(), GateLord.lord(Rank.A, 1.6, .25).build());
   }

   @Override
   public int enemies() {
      return 24;
   }

   @Override
   public int areas() {
      return 6;
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- the fight begins

   /** Middles of the groups in a ship's own numbers: slot, x, z. The seventh is on the Quiet One. */
   private static final double[][] SPOTS = {{0, 1, 11}, {0, 0, -11}, {1, 1, 10}, {1, 0, -11}, {2, 1, 11}, {2, 0, -12}, {3, -1, 0}};

   private static double[] spot(GateStage stage, int group) {
      double[] s = SPOTS[group - 1];
      int[] place = s[0] == 3 ? GateA7Place.QUIET[stage.arrangement] : GateA7Place.SLOTS[(int)s[0]];
      return GateA7Place.out(place, stage.arrangement, s[1], 0, s[2]);
   }

   @Override
   protected void begin(GateStage stage) {
      Run run = run(stage);
      GateA7Whales.of(stage).begin(stage);
      this.hidden(stage);
      if (stage.red) {
         this.guest(stage, run);
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         this.capstan(stage, run);
         return;
      }
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      this.group(stage, 1, 13, stage.count(3), 2, 0);
      if (!hunt) {
         this.group(stage, 2, 9, 1, 1, 2);
      }
      this.group(stage, 3, 13, stage.count(2), 2, 1);
      if (!hunt) {
         run.elites[0][0] = this.put(stage, 4, cooper.get(), 0, 0, 10);
         if (stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
            run.elites[0][1] = this.put(stage, 4, cooper.get(), 0, -5, 0);
         }
      }
      this.group(stage, 5, 13, 1, 2, stage.count(2));
      run.elites[1][0] = this.put(stage, 6, figurehead.get(), 0, -2, 10);
      this.put(stage, 6, slicker.get(), -4, 2, 10);
      this.put(stage, 6, slicker.get(), 4, 2, 10);
      this.put(stage, 6, bight.get(), 0, 5, 10);
      if (stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
         run.elites[1][1] = this.put(stage, 6, figurehead.get(), 3, 7, 0);
      }
      if (!stage.red) {
         this.group(stage, SIDE, 11, 2, 1, 2);
      }
      if (stage.clear == GateRoll.Clear.PURGE) {
         this.takeUp(stage);
      }
   }

   private void group(GateStage stage, int group, double sense, int slickers, int lampwings, int bights) {
      int all = slickers + lampwings + bights;
      for (int k = 0; k < all; k++) {
         double a = Math.PI * 2 * k / all + group, r = k < slickers ? 4.8 : 5.6;
         EntityType<? extends GateA7Creature> type = k < slickers ? slicker.get() : k < slickers + lampwings ? lampwing.get() : bight.get();
         this.put(stage, group, type, Math.cos(a) * r, Math.sin(a) * r, sense);
      }
   }

   /** Puts one down asleep at the free place nearest to this one, counted from its group's middle; a Lampwing on a rope above it. */
   private <T extends GateA7Creature> T put(GateStage stage, int group, EntityType<T> type, double dx, double dz, double sense) {
      double[] mid = spot(stage, group);
      for (int k = 0; k < 260; k++) {
         double a = k * 2.39996, r = .6 * Math.sqrt(k);
         double x = Math.round(mid[0] + dx + Math.cos(a) * r) + .5, z = Math.round(mid[2] + dz + Math.sin(a) * r) + .5;
         Vec3 at = stage.world(x, mid[1], z);
         double y = GateA7Creature.ground(stage.level, at.x, at.y, at.z, 1);
         if (Double.isNaN(y) || Math.abs(y - at.y) > .3) {
            continue;
         }
         double w = type.getWidth() * .5;
         boolean floor = true;
         for (int i = 0; i < 4 && floor; i++) {
            double gy = GateA7Creature.ground(stage.level, at.x + (i < 2 ? w : -w), y, at.z + (i % 2 == 0 ? w : -w), 1);
            floor = !Double.isNaN(gy) && Math.abs(gy - y) < .3;
         }
         var box = type.getDimensions().makeBoundingBox(at.x, y + .02, at.z);
         if (!floor || !stage.level.noCollision(box) || stage.level.getEntitiesOfClass(FloorMob.class, box.inflate(.7)).stream().anyMatch(Mob::isAlive)) {
            continue;
         }
         float yaw = (float)Math.toDegrees(Math.atan2(70 - z, -x)) - 90;
         T one = stage.add(group, type, x, stage.y(y), z, yaw);
         if (one != null) {
            one.sensing(sense);
         }
         return one;
      }
      return null;
   }

   /** A red gate: one of the pack's own on the Quiet One, or a second great one of ours if its mod is not there. */
   private void guest(GateStage stage, Run run) {
      double[] mid = spot(stage, SIDE);
      Mob guest = stage.pack(stage.arrangement == 0 ? "mowziesmobs:frostmaw" : "cataclysm:coralssus", mid[0], mid[1], mid[2], 180);
      if (guest != null) {
         run.guest = guest;
         run.guestAt = guest.position();
         return;
      }
      EntityType<? extends GateA7Creature> own = stage.arrangement == 0 ? figurehead.get() : cooper.get();
      this.put(stage, SIDE, own, 0, 0, 10);
   }

   private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

   /** The Capstan: a drum of real wood, its bars and its rope drawn. */
   private void capstan(GateStage stage, Run run) {
      BlockPos at = stage.middle.offset(CAPSTAN);
      stage.level.setBlock(at, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), FLAGS);
      stage.level.setBlock(at.above(), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), FLAGS);
      run.anchor = stage.prop("anchor", CAPSTAN.getX(), 0, CAPSTAN.getZ(), 0, 0);
   }

   /** One small bottle without a label, on a shelf in the Quiet One's cabin. */
   private void hidden(GateStage stage) {
      double[] at = GateA7Place.out(GateA7Place.QUIET[stage.arrangement], stage.arrangement, 4, 1, 2);
      stage.prop("bottle", at[0], at[1], at[2], 25, 0, .8F, .8F, (bottle, hunter) -> {
         if (bottle.state() != 0) {
            return;
         }
         bottle.state(1);
         stage.level.playSound(null, bottle.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1, 1.4F);
         stage.level.playSound(null, bottle.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2F, 1.6F);
         // the only time a whale answers something that is not a whale
         stage.after(40, () -> GateA7Song.call(stage, 2, GateA7Whales.of(stage).where(stage, 2), 1.2F));
         stage.after(60, () -> stage.find(hunter));
         bottle.passing(600);
      });
   }

   // ---------------------------------------------------------------- the Last Boards

   /** Before the fight they lie on the deck of the last ship, and only two beams go across. */
   private void takeUp(GateStage stage) {
      for (int row = 0; row < GateA7Place.ROWS; row++) {
         for (GateA7Place.Row block : GateA7Place.row(row)) {
            stage.level.setBlock(stage.middle.offset(block.at()), Blocks.AIR.defaultBlockState(), FLAGS);
         }
      }
      // a rope across, so that nobody walks on by mistake
      for (int x = -2; x <= 2; x++) {
         stage.level.setBlock(stage.middle.offset(x, 0, GateA7Place.FIRST_ROW - 1), Blocks.DARK_OAK_FENCE.defaultBlockState().setValue(net.minecraft.world.level.block.FenceBlock.EAST, true).setValue(net.minecraft.world.level.block.FenceBlock.WEST, true), FLAGS);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      run(stage).opened = true;
      if (stage.clear != GateRoll.Clear.PURGE) {
         return;
      }
      for (int x = -2; x <= 2; x++) {
         stage.level.setBlock(stage.middle.offset(x, 0, GateA7Place.FIRST_ROW - 1), Blocks.AIR.defaultBlockState(), FLAGS);
      }
      for (int row = 0; row < GateA7Place.ROWS; row++) {
         int now = row;
         stage.after(10 + row * 3, () -> {
            for (GateA7Place.Row block : GateA7Place.row(now)) {
               stage.level.setBlock(stage.middle.offset(block.at()), block.state(), FLAGS);
            }
            stage.sound(SoundEvents.WOOD_PLACE, 0, 1, GateA7Place.FIRST_ROW + now, 2, .8F + now * .01F);
         });
      }
   }

   @Override
   protected void lord(GateStage stage) {
      run(stage).opened = true;
      GateA7Whales whales = GateA7Whales.of(stage);
      double m = stage.arrangement == 1 ? -1 : 1;
      if (stage.clear == GateRoll.Clear.HUNT) {
         GateA7Thole one = stage.lord(thole.get(), 0, 0, 4, 180);
         if (one != null) {
            one.setOut();
         }
         return;
      }
      // he has had his back to them the whole time
      stage.lord(thole.get(), 5 * m, 0, stage.clear == GateRoll.Clear.HOLD ? -4 : 4, 0);
      whales.fast(stage);
   }

   /** Two coats and a lantern come over the rail at the turn to the second phase, once; nobody is paid for them. */
   static void over(GateStage stage) {
      for (int k = 0; k < 3; k++) {
         double x = k == 2 ? 0 : k == 0 ? -12 : 12, z = k == 2 ? 22 : 9;
         EntityType<? extends GateA7Creature> type = k == 2 ? lampwing.get() : slicker.get();
         GateA7Creature one = stage.add(OVER, type, x, 0, z, k == 0 ? -90 : 90);
         if (one != null) {
            one.sensing(0);
            GateStage.worthless(one);
            stage.after(20, one::rouse);
         }
      }
      stage.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0, 1, 9, 3, .6F);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int group = stage.waveGroup(), sides = wave < 3 ? 2 : 4;
      // Slickers, Lampwings, Bights, the Cooper, the Figurehead
      int[] n = switch (wave) {
         case 1 -> new int[]{3, 1, 0, 0, 0};
         case 2 -> new int[]{0, 2, 2, 0, 0};
         case 3 -> new int[]{2, 2, 1, 0, 0};
         case 4 -> new int[]{2, 2, 2, 0, 0};
         case 5 -> new int[]{0, 2, 1, stage.elites(1), 0};
         default -> new int[]{2, 0, 0, 0, stage.elites(1)};
      };
      List<EntityType<? extends GateA7Creature>> types = List.of(slicker.get(), lampwing.get(), bight.get(), cooper.get(), figurehead.get());
      int k = 0;
      for (int kind = 0; kind < 5; kind++) {
         int many = kind < 3 ? n[kind] == 0 ? 0 : stage.count(n[kind]) : n[kind];
         for (int i = 0; i < many; i++, k++) {
            // over the bulwark: first at both sides, then from bow and stern too
            int side = k % sides;
            double along = (k / sides - 1) * 4 + 6 + (kind >= 3 ? 1 : 0), x = side == 0 ? -11 : side == 1 ? 11 : along - 6, z = side < 2 ? along + (side == (stage.arrangement == 1 ? 0 : 1) && Math.abs(along) < 5.5 ? 6 : 0) : side == 2 ? -20 : 25;
            Vec3 at = stage.world(x, 0, z);
            for (int t = 0; t < 30; t += 4) {
               stage.after(1 + t, () -> stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + .3, at.z, 5, .6, .1, .6, .04));
            }
            GateA7Creature one = stage.add(group, types.get(kind), x, 0, z, (float)Math.toDegrees(Math.atan2(CAPSTAN.getZ() - z, -x)) - 90);
            if (one != null) {
               one.sensing(0);
               stage.after(30, one::rouse);
            }
         }
      }
      stage.sound(SoundEvents.BELL_BLOCK, 0, 4, -30, 3, .5F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(phase == 2 ? TIGHT : SINGS);
      GateA7Whales.of(stage).turned(stage, phase);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Run run = run(stage);
      GateA7Whales whales = GateA7Whales.of(stage);
      if (whales.hall == null) {
         return;
      }
      whales.tick(stage);
      if (stage.won) {
         return;
      }
      for (ServerPlayer hunter : stage.everyone()) {
         // what they had before they went over the edge
         if (stage.y(hunter.getY()) > -7) {
            run.health.put(hunter.getUUID(), hunter.getHealth());
         }
      }
      if (stage.age % 10 == 0) {
         if (run.anchor != null && run.anchor.state() != 100 - stage.anchor()) {
            run.anchor.state(100 - stage.anchor());
         }
         if (stage.timeLeft() >= 0) {
            // the curtains go out one after another as the time does
            int left = Math.clamp((long)(stage.timeLeft() * 255.0 / (20 * 60 * 19)), 0, 255);
            int state = stage.arrangement * 2000 + 1000 + left;
            if (whales.hall.state() != state) {
               whales.hall.state(state);
            }
         }
      }
      if (run.guest != null && stage.age % 20 == 3) {
         if (!run.guest.isAlive()) {
            run.guest = null;
         } else if (run.guest.position().distanceTo(run.guestAt) > 14 || run.guest.getY() < run.guestAt.y - 4) {
            run.guest.teleportTo(run.guestAt.x, run.guestAt.y, run.guestAt.z);
         }
      }
      if (stage.clear != GateRoll.Clear.HOLD && stage.age % 5 == 0) {
         this.wakes(stage, run);
      }
   }

   /** Groups wake whole; the second of two great ones when the first is down; and nobody is left over. */
   private void wakes(GateStage stage, Run run) {
      for (FloorMob[] pair : run.elites) {
         if (pair[1] != null && pair[1].asleep() && pair[0] != null && !pair[0].isAlive()) {
            pair[1].rouse();
         }
      }
      boolean any = false;
      for (int group = 1; group <= SIDE; group++) {
         List<FloorMob> all = stage.group(group);
         boolean awake = all.stream().anyMatch(m -> !m.asleep());
         any |= awake && group != SIDE;
         if (awake) {
            for (FloorMob one : all) {
               if (one.asleep() && one != run.elites[0][1] && one != run.elites[1][1] && stage.awake() < stage.most() + 1) {
                  one.rouse();
               }
            }
         }
      }
      for (int first = 1; first <= 5; first += 2) {
         if (stage.group(first).size() <= 1) {
            this.call(stage, run, first + 1);
         }
      }
      boolean out = stage.hunters().stream().anyMatch(p -> stage.z(p.getZ()) < 58);
      run.quiet = any || !out || run.opened && stage.clear == GateRoll.Clear.PURGE ? 0 : run.quiet + 5;
      if (run.quiet > 500) {
         run.quiet = 0;
         FloorMob next = null;
         double near = 1e9;
         for (int group = 1; group <= this.areas(); group++) {
            for (FloorMob one : stage.group(group)) {
               for (ServerPlayer hunter : stage.hunters()) {
                  if (one.asleep() && one.distanceToSqr(hunter) < near) {
                     near = one.distanceToSqr(hunter);
                     next = one;
                  }
               }
            }
         }
         if (next != null) {
            stage.wake(next.group());
         }
      }
   }

   /** Wakes a group if a hunter is on that ship already. */
   private void call(GateStage stage, Run run, int group) {
      for (FloorMob one : stage.group(group)) {
         if (one.asleep() && one != run.elites[0][1] && one != run.elites[1][1] && stage.near(stage.x(one.getX()), stage.z(one.getZ()), 27) && stage.awake() < stage.most()) {
            one.rouse();
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return GateA7Paths.MORNING;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Run run = run(stage);
      GateA7Whales whales = GateA7Whales.of(stage);
      if (t == 0) {
         stage.mood(END);
         whales.end(stage);
         stage.sound(SoundEvents.LEASH_KNOT_BREAK, 0, 2, 0, 3, .5F);
         stage.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 0, 2, 0, 3, .5F);
      }
      if (t == 84 && !run.coat) {
         // then there is a coat, and a hat
         run.coat = true;
         Mob lord = stage.lord();
         double x = lord == null ? 0 : Math.clamp(stage.x(lord.getX()), -11, 11), z = lord == null ? 4 : Math.clamp(stage.z(lord.getZ()), -20, 24);
         if (Math.hypot(x, z) < 2.5) {
            z += 3;
         }
         stage.prop("coat", x, 0, z, lord == null ? 0 : lord.getYRot(), 0);
         stage.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), x, 1, z, 2, .5F);
      }
      if (t == 60 || t == 92 || t == 124) {
         // three breaths, close by
         for (int w = 0; w < 4; w++) {
            Vec3 at = whales.place(stage, w);
            stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.NEUTRAL, 2.4F, .5F);
            stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 5, at.z, 16, 1, 1.6, 1, .03);
         }
      }
      if (t >= GateA7Paths.SING && t < GateA7Paths.SING + 60) {
         // the bottles on the racks: their songs are out
         dark(stage, (t - GateA7Paths.SING) * 1.8, Blocks.VERDANT_FROGLIGHT, Blocks.PEARLESCENT_FROGLIGHT);
      }
      if (t >= GateA7Paths.DARK && t < GateA7Paths.DARK + 60) {
         // and the lamps of the ships, from the far ones to the near
         dark(stage, 106 - (t - GateA7Paths.DARK) * 1.8, Blocks.LANTERN, Blocks.SHROOMLIGHT);
      }
      int sung = t - GateA7Paths.SING;
      if (sung >= 0 && sung % 7 == 0 && sung / 7 < 24) {
         GateA7Song.end(stage, whales, sung / 7);
      }
      if (t > GateA7Paths.DARK + 10 && t % 36 == 0) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.WATER_AMBIENT, SoundSource.AMBIENT, .22F, 1.5F);
         }
      }
   }

   /** Puts out what shines in a ring round the heart, two blocks wide. */
   private static void dark(GateStage stage, double r, Block one, Block other) {
      int most = (int)Math.min(82, r + 2);
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int x = -most; x <= most; x++) {
         for (int z = -most; z <= most; z++) {
            double d = Math.hypot(x, z);
            if (d < r || d >= r + 1.8) {
               continue;
            }
            for (int y = -9; y <= 14; y++) {
               pos.setWithOffset(stage.middle, x, y, z);
               Block block = stage.level.getBlockState(pos).getBlock();
               if (block == one || block == other) {
                  stage.level.setBlock(pos, (block == Blocks.LANTERN ? Blocks.CHAIN : block == Blocks.SHROOMLIGHT ? Blocks.POLISHED_BLACKSTONE : Blocks.TINTED_GLASS).defaultBlockState(), FLAGS);
               }
            }
         }
      }
   }
}
