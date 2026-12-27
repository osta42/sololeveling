package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate b6, the Walking Hill (docs/gates/b6-walking-hill.md): the back of a giant that has walked for an age, and the Goad who
 * drives it, grown into its neck. The giant is no enemy. Its hunters pull the spurs out of it, it helps them with its own
 * hand, and when he is gone it sits down at last.
 */
public final class GateB6 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateB6Crowd.Burr>> burr;
   private static DeferredHolder<EntityType<?>, EntityType<GateB6Crowd.Gadfly>> gadfly;
   private static DeferredHolder<EntityType<?>, EntityType<GateB6Crowd.Hobbler>> hobbler;
   private static DeferredHolder<EntityType<?>, EntityType<GateB6Crowd.Farrier>> farrier;
   private static DeferredHolder<EntityType<?>, EntityType<GateB6Goad>> goad;

   static final int VIOLET = 0xC83CFF;
   /** Moods the art knows: a morning on the way, and the evening it rests. */
   public static final int MORNING = 0, EVENING = 1;
   /** Bits of the hall's state: the other arrangement, the ending, no more reins; then which hand is up, and where it closes. */
   public static final int OTHER = 1, ENDING = 2, FREE = 4;
   private static final int END = 360, SETTLED = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

   static int hand(int side, double x, double z) {
      return side << 3 | (int)Math.clamp(Math.round(x) + 32, 0, 63) << 5 | (int)Math.clamp(Math.round(z) + 64, 0, 127) << 11;
   }

   /** 0 none, 1 the hand on the east side, 2 on the west. */
   public static int side(int state) {
      return state >> 3 & 3;
   }

   public static int handX(int state) {
      return (state >> 5 & 63) - 32;
   }

   public static int handZ(int state) {
      return (state >> 11 & 127) - 64;
   }

   /** What one party's morning remembers. */
   private static final class Morning {
      GateB6Harness harness;
      FloorProp hall, buckle, splinter;
      boolean barred;
      final boolean[] awake = new boolean[4];
      int silent, beat, pulls;
      Vec3 lord;
      float lordYaw;
   }

   private final Map<GateStage, Morning> mornings = new StageMap<>();

   public GateB6() {
      super("b6", 0x8FBF5A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:moss_block", 48, 64), GateSpoils.e("minecraft:bone_block", 16, 32));
   }

   private Morning morning(GateStage stage) {
      synchronized (this.mornings) {
         return this.mornings.computeIfAbsent(stage, k -> new Morning());
      }
   }

   GateB6Harness harness(GateStage stage) {
      return this.morning(stage).harness;
   }

   /** Something one can stand on is not far under this place. */
   static boolean solid(Level level, double x, double y, double z) {
      BlockPos at = BlockPos.containing(x, y - 0.2, z);
      for (int i = 0; i < 3; i++) {
         if (!level.getBlockState(at.below(i)).getCollisionShape(level, at.below(i)).isEmpty()) {
            return true;
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-64, -58, -70, 64, 60, 64);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 5, 52);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -24);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      // before the hawthorn
      return new BlockPos(-5, 0, -27);
   }

   @Override
   public BlockPos chest() {
      return this.heart();
   }

   @Override
   public double lordReach() {
      return 13.0;
   }

   @Override
   public int fallBelow() {
      return -8;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return y > -1.6;
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return stage.lord() != null && stage.clear != GateRoll.Clear.HUNT ? this.heart() : this.entry();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      // the turf, but not the harness, nor the shoulders, nor the rims one would fall from
      double x = place.getX() - stage.middle.getX(), z = place.getZ() - stage.middle.getZ();
      return z > -7 && Math.abs(x) < 34;
   }

   @Override
   public int sight() {
      return 10;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "lord" -> 46.0;
         case "stone" -> 40.0;
         case "spur" -> 30.0;
         default -> 14.0;
      };
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateB6Place.build(canvas, arrangement);
   }

   @Override
   public List<String> shapes() {
      return GateB6Shapes.ALL;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateB6Shapes.make(name, s);
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 5.1, 52, 180, -2), new View("crofts", -14, 0.1, 31, 165, 2), new View("orchard", 16, 0.1, 29, -165, 2), new View("gap", 13, 0.1, 14.5, 90, 0), new View("flank", 12, 0.1, 6, -130, 6),
         new View("rim", 42.5, 2.1, -14, -100, 14), new View("sideway", 30, 0.1, 12, -90, 2), new View("pannier", 41, 0.1, 18, -145, 6), new View("girth", 6, 0.1, 5, 162, -4), new View("shoulders", 0, 0.1, -11, 180, -12),
         new View("tree", 6, 0.1, -16, 135, -4), new View("nape", 7, 0.1, -36, 165, -30), new View("back", 0, 0.1, -40, 0, -4), new View("head", 14, 0.1, -36, 170, -18), new View("high", 34, 30, 34, 142, 30), new View("legs", 62, -8, 10, 110, 14),
         new View("roll", 0, 0.1, -16, 180, 2, 12, "burr", GateB6Crowd.Burr.ROLL), new View("stab", 0, 0.1, -16, 180, 0, 14, "gadfly", GateB6Crowd.Gadfly.STAB), new View("hobble", 0, 0.1, -16, 180, 0, 16, "hobbler", GateB6Crowd.Hobbler.HOBBLE),
         new View("nails", 0, 0.1, -16, 180, 0, 18, "farrier", GateB6Crowd.Farrier.NAILS), new View("prick", 4, 0.1, -16, 170, -8, 14, "goad", GateB6Goad.PRICK), new View("lash", 4, 0.1, -16, 170, -8, 15, "goad", GateB6Goad.LASH),
         new View("flinch", 4, 0.1, -14, 170, -4, 22, "goad", GateB6Goad.FLINCH), new View("haul", 4, 0.1, -14, 170, -8, 30, "goad", GateB6Goad.HAUL), new View("rein", 4, 0.1, -16, 170, -8, 17, "goad", GateB6Goad.REIN),
         new View("charge", 4, 0.1, -14, 170, -4, 20, "goad", GateB6Goad.CHARGE), new View("spent", 4, 0.1, -16, 170, -8, 20, "goad", GateB6Goad.SPENT));
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return List.of(Blocks.MOSSY_COBBLESTONE, Blocks.MOSS_BLOCK, Blocks.STRIPPED_DARK_OAK_LOG);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CHERRY_LEAVES;
   }

   @Override
   protected void drift(net.minecraft.server.level.ServerLevel level, Vec3 at, double ring, long now) {
      // very far off, something very heavy sets down a foot
      if (now % (GateB6Shapes.STEP * 2L) < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_STEP, SoundSource.BLOCKS, 0.7F, 0.4F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState()), at.x, at.y + ring, at.z, 6, ring * 0.4, 0.1, 0.1, 0.02);
      }
   }

   // ---------------------------------------------------------------- who is here

   @Override
   protected void register() {
      burr = FloorMob.type("gb6", "burr", GateB6Crowd.Burr::new, 1.0F, 1.1F);
      gadfly = FloorMob.type("gb6", "gadfly", GateB6Crowd.Gadfly::new, 0.9F, 0.9F);
      hobbler = FloorMob.type("gb6", "hobbler", GateB6Crowd.Hobbler::new, 1.0F, 3.0F);
      farrier = FloorMob.type("gb6", "farrier", GateB6Crowd.Farrier::new, 1.6F, 3.9F);
      goad = FloorMob.type("gb6", "goad", GateB6Goad::new, 1.7F, 5.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(burr.get(), FloorMob.stats(0.6, 0.9, 0.29).build());
      event.put(gadfly.get(), FloorMob.stats(0.7, 0.9, 0.27).build());
      event.put(hobbler.get(), FloorMob.stats(2.2, 1.1, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).build());
      event.put(farrier.get(), FloorMob.stats(5.0, 1.3, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
      event.put(goad.get(), GateLord.lord(Rank.B, 1.5, 0.27).build());
   }

   @Override
   public int enemies() {
      return 18;
   }

   @Override
   public int areas() {
      return 2;
   }

   @Override
   public int endingTicks() {
      return END;
   }

   /** Where somebody waits: B a Burr, G a Gadfly, H a Hobbler, F the Farrier; x, height, z and the way it looks. In arrangement 0; the other is its mirror. */
   record Spot(char kind, double x, double y, double z, float yaw) {
   }

   private static List<Spot> spots(int group) {
      return switch (group) {
         case 1 -> List.of(new Spot('B', -15, 0, 27, 0), new Spot('B', -18.5, 0, 25, 20), new Spot('B', -12.6, 0, 19.5, 0), new Spot('G', -20, 0, 16, 0), new Spot('G', -15.4, 0, 21.4, 0), new Spot('H', -16.4, 0, 16, 0));
         case 2 -> List.of(new Spot('B', 10, 0, 6, 60), new Spot('B', 15.6, 0, 7, 40), new Spot('G', 18, 0, 2, 60), new Spot('G', 9, 0, 0, 40), new Spot('H', 13, 0, 3, 40), new Spot('H', 12, 0, -3, 20));
         default -> List.of(new Spot('F', 45, 0, 12, 90), new Spot('H', 43, 0, 16.4, 90), new Spot('B', 41, 0, 9, 90), new Spot('B', 41.4, 0, 14.4, 90), new Spot('G', 45, 0, 7.4, 90), new Spot('G', 47, 0, 16, 90));
      };
   }

   /** Where those stand who come only with a second, third or fourth hunter. */
   private static List<Spot> more(int group) {
      return switch (group) {
         case 1 -> List.of(new Spot('B', -14, 0, 24, 0), new Spot('B', -17, 0, 30, 0), new Spot('B', -13, 0, 30, 0), new Spot('G', -18.6, 0, 20.4, 0), new Spot('G', -11, 0, 16, 0), new Spot('H', -19.4, 0, 28.4, 0));
         case 2 -> List.of(new Spot('B', 7, 0, 4, 60), new Spot('B', 20, 0, 5, 40), new Spot('G', 15, 0, -1, 40), new Spot('G', 6, 0, -3, 40), new Spot('H', 18, 0, -4, 40), new Spot('H', 9.4, 0, 3.4, 60));
         default -> List.of(new Spot('H', 43, 0, 7.6, 90), new Spot('B', 46.6, 0, 9.6, 90), new Spot('B', 40.4, 0, 12, 90), new Spot('G', 42, 0, 18, 90), new Spot('G', 41, 0, 6.4, 90));
      };
   }

   /** A group for a party of this size. Beyond four hunters the places are used again: they push each other apart as they wake. */
   static List<Spot> all(int arrangement, int group, java.util.function.IntUnaryOperator count) {
      List<Spot> out = new ArrayList<>();
      double s = arrangement == 0 ? 1 : -1;
      for (char kind : new char[] {'F', 'H', 'G', 'B'}) {
         List<Spot> mine = new ArrayList<>(spots(group));
         mine.removeIf(one -> one.kind() != kind);
         int n = mine.isEmpty() ? 0 : kind == 'F' ? 1 : count.applyAsInt(mine.size());
         more(group).stream().filter(one -> one.kind() == kind).forEach(mine::add);
         for (int i = 0; i < n; i++) {
            Spot one = mine.get(i % mine.size());
            out.add(new Spot(kind, one.x() * s, one.y(), one.z(), (float)(one.yaw() * s)));
         }
      }
      return out;
   }

   private static EntityType<? extends GateB6Crowd.Hillfolk> kind(char kind) {
      return kind == 'B' ? burr.get() : kind == 'G' ? gadfly.get() : kind == 'H' ? hobbler.get() : farrier.get();
   }

   private void place(GateStage stage, int group) {
      boolean elite = group == 2 && stage.elites(1) > 1;
      for (Spot s : all(stage.arrangement, group, stage::count)) {
         // with the twist of double elites a second Farrier has come out of its basket
         EntityType<? extends GateB6Crowd.Hillfolk> who = kind(elite && s.kind() == 'H' ? 'F' : s.kind());
         stage.add(group, who, s.x(), s.y(), s.z(), s.yaw());
         elite &= s.kind() != 'H';
      }
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      Morning m = this.morning(stage);
      int arr = stage.arrangement, s = arr == 0 ? 1 : -1;
      boolean purge = stage.clear == GateRoll.Clear.PURGE, hold = stage.clear == GateRoll.Clear.HOLD;
      m.hall = stage.prop("hall", 0, 0, 0, 0, arr == 0 ? 0 : OTHER);
      m.harness = new GateB6Harness(stage, m.hall);
      m.buckle = stage.prop("buckle", 0, 0, GateB6Place.GIRTH, 0, purge ? 0 : 1);
      m.splinter = stage.prop("splinter", -s * 25, 0, 2, 0, 0, 1.4F, 1.8F, (prop, hunter) -> this.pull(stage, prop, hunter));
      if (purge) {
         m.barred = true;
         for (GateB6Place.Cell cell : GateB6Place.bar()) {
            BlockPos at = stage.middle.offset(cell.x(), cell.y(), cell.z());
            if (stage.level.getBlockState(at).isAir()) {
               stage.level.setBlock(at, cell.state(), Block.UPDATE_CLIENTS);
            }
         }
         for (GateB6Place.Cell cell : GateB6Place.bar()) {
            BlockPos at = stage.middle.offset(cell.x(), cell.y(), cell.z());
            stage.level.setBlock(at, Block.updateFromNeighbourShapes(stage.level.getBlockState(at), stage.level, at), Block.UPDATE_CLIENTS);
         }
      }
      if (!hold) {
         this.place(stage, 1);
         this.place(stage, 2);
      }
      // the side way: in a red gate one of the pack's own, if its mod is here
      Mob guest = stage.red ? stage.pack("cataclysm:kobolediator", s * 45, 0, 12, s * 90) : null;
      if (guest == null && !hold) {
         this.place(stage, 3);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      Morning m = this.morning(stage);
      if (!m.barred) {
         return;
      }
      m.barred = false;
      m.buckle.state(1);
      stage.sound(SoundEvents.CHAIN_BREAK, 0, 3, GateB6Place.GIRTH, 4.0F, 0.5F);
      stage.sound(SoundEvents.LEASH_KNOT_BREAK, 0, 3, GateB6Place.GIRTH, 4.0F, 0.4F);
      // it draws a deep breath, for the first time in a long while
      stage.after(16, () -> stage.sound(SoundEvents.RAVAGER_AMBIENT, 0, 6, -70, 6.0F, 0.4F));
      List<GateB6Place.Cell> bar = GateB6Place.bar();
      for (int i = 0; i < bar.size(); i++) {
         GateB6Place.Cell cell = bar.get(i);
         stage.after(6 + (5 - cell.y()) * 4, () -> {
            BlockPos at = stage.middle.offset(cell.x(), cell.y(), cell.z());
            if (stage.level.getBlockState(at).is(cell.state().getBlock())) {
               stage.level.setBlock(at, Blocks.AIR.defaultBlockState(), SETTLED);
            }
         });
      }
   }

   // ---------------------------------------------------------------- a small kindness

   private void pull(GateStage stage, FloorProp prop, ServerPlayer hunter) {
      Morning m = this.morning(stage);
      if (m.pulls >= 3) {
         return;
      }
      m.pulls++;
      prop.state(m.pulls);
      double x = stage.x(prop.getX()), z = stage.z(prop.getZ());
      stage.sound(SoundEvents.WOOD_HIT, x, 1, z, 1.4F, 0.6F + m.pulls * 0.15F);
      if (m.pulls < 3) {
         stage.say("splinter");
         return;
      }
      stage.sound(SoundEvents.WOOD_BREAK, x, 1, z, 1.4F, 0.7F);
      // and the whole hill sighs
      stage.after(14, () -> {
         for (ServerPlayer player : stage.watchers()) {
            player.playNotifySound(SoundEvents.CAMEL_SIT, SoundSource.AMBIENT, 1.0F, 0.4F);
            player.playNotifySound(SoundEvents.HORSE_BREATHE, SoundSource.AMBIENT, 1.0F, 0.4F);
         }
      });
      stage.after(34, () -> stage.find(hunter));
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      Morning m = this.morning(stage);
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      GateB6Goad lord = stage.lord(goad.get(), 0, 0, hunt ? -34 : GateB6Shapes.SEAT, 0);
      if (lord == null) {
         return;
      }
      m.silent = 60;
      if (hunt) {
         lord.tear();
      }
      for (int k = 0; k < 5; k++) {
         int step = k;
         stage.after(2 + k * 8, () -> {
            stage.sound(SoundEvents.ROOTED_DIRT_BREAK, 0, 1, GateB6Shapes.SEAT, 3.0F, 0.5F + step * 0.05F);
            stage.sound(SoundEvents.CHAIN_PLACE, step % 2 == 0 ? 8 : -8, 1, -32, 2.4F, 0.5F);
         });
      }
      stage.after(40, () -> {
         stage.sound(SoundEvents.BELL_BLOCK, 0, 6, GateB6Shapes.SEAT, 3.0F, 0.5F);
         stage.sound(SoundEvents.RAVAGER_HURT, 0, 8, -74, 6.0F, 0.4F);
      });
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      Morning m = this.morning(stage);
      m.silent = 50;
      if (stage.clear == GateRoll.Clear.HUNT && stage.lord() != null && !GateB6Harness.ground(stage.x(stage.lord().getX()), stage.z(stage.lord().getZ()))) {
         Vec3 at = stage.lord().position();
         Fx.shards(stage.level, at.x, at.y + 2.0, at.z, 40, 0.8, 0.5, 0x6A4A30);
         stage.move(stage.lord(), 0, 0, -34);
      }
   }

   // ---------------------------------------------------------------- the waves of a hold

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      String who = switch (wave) {
         case 1 -> "BBB";
         case 2 -> "GGB";
         case 3 -> "HBB";
         case 4 -> "GGBB";
         case 5 -> "HGGB";
         default -> "HHGBB";
      };
      boolean elite = stage.elites(0) > 0 && (wave == 3 || wave == 5);
      int put = 0, turn = wave * 70 + 25;
      for (char kind : new char[] {'H', 'G', 'B'}) {
         int usual = (int)who.chars().filter(c -> c == kind).count(), n = usual == 0 ? 0 : stage.count(usual);
         for (int i = 0; i < n; i++, put++) {
            // from all round, but not out of the tree or the Lord's seat
            double at = Math.toRadians(turn + put * 135 + put / 8 * 20), r = kind == 'H' ? 11.5 : 15.5, x = Math.cos(at) * r, z = GateB6Place.GZ + Math.sin(at) * r;
            if (Math.hypot(x - GateB6Place.TREE_X, z - GateB6Place.TREE_Z) < 3.5) {
               x -= 6;
            }
            EntityType<? extends GateB6Crowd.Hillfolk> which = kind(elite && kind == 'H' ? 'F' : kind);
            GateB6Crowd.Hillfolk one = stage.add(stage.waveGroup(), which, x, kind == 'G' ? 3 : 0, z, (float)Math.toDegrees(at) + 90.0F);
            elite &= kind != 'H';
            if (one != null) {
               one.rouse();
            }
         }
      }
      stage.sound(SoundEvents.RAVAGER_AMBIENT, 0, 6, -70, 5.0F, 0.4F);
      stage.sound(SoundEvents.CHAIN_PLACE, 0, 2, -28, 3.0F, 0.5F);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Morning m = this.morning(stage);
      if (m.harness == null) {
         return;
      }
      m.harness.tick();
      for (ServerPlayer hunter : stage.hunters()) {
         if (stage.y(hunter.getY()) < -2.5) {
            hunter.fallDistance = 0.0F;
            if (hunter.onGround() && stage.y(hunter.getY()) < -3.5) {
               // on the round of its side, with no way up: they fell, and the base sets them back as after any fall
               hunter.teleportTo(hunter.getX(), stage.world(0, this.fallBelow() - 1.5, 0).y, hunter.getZ());
            }
         }
      }
      if (stage.lord() != null && !stage.lord().isRemoved()) {
         m.lord = stage.lord().position();
         m.lordYaw = stage.lord().yBodyRot;
      }
      this.wakes(stage, m);
      this.steps(stage, m);
      this.music(stage, m);
      this.air(stage);
   }

   private void wakes(GateStage stage, Morning m) {
      if (stage.won || stage.age % 5 != 0 || stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      double s = stage.arrangement == 0 ? 1 : -1;
      double[][] area = {{}, {-16 * s, 23, 11}, {12.5 * s, 2.5, 11}, {43 * s, 12, 9}};
      for (int group = 1; group <= 3; group++) {
         List<FloorMob> all = stage.group(group);
         if (m.awake[group] || all.isEmpty()) {
            continue;
         }
         if (!all.getFirst().asleep()) {
            // struck awake: then all of them are
            m.awake[group] = true;
            stage.wake(group);
         } else if (stage.near(area[group][0], area[group][1], area[group][2]) && (stage.awake() == 0 || stage.awake() + all.size() <= stage.most())) {
            m.awake[group] = true;
            stage.wake(group);
         }
      }
   }

   /** Ticks the giant has walked, as the art counts them. */
   private double walked(GateStage stage, Morning m) {
      long now = stage.level.getGameTime() % GateB6Gait.CLOCK;
      return GateB6Gait.walked(now, stage.won && stage.memory.containsKey("fell"), stage.age - stage.memory.getOrDefault("fell", stage.age));
   }

   /** Every two seconds a foot comes down, and everybody hears where. Nobody is moved by it. */
   private void steps(GateStage stage, Morning m) {
      int at = (int)(this.walked(stage, m) / GateB6Shapes.STEP), last = stage.memory.getOrDefault("step", at);
      stage.memory.put("step", at);
      if (at == last || stage.won && stage.age - stage.memory.getOrDefault("fell", stage.age) > GateB6Gait.SLOWS + 4) {
         return;
      }
      double[] limb = GateB6Shapes.LIMBS[GateB6Gait.limb((long)at * GateB6Shapes.STEP)];
      var random = stage.level.random;
      for (ServerPlayer player : stage.watchers()) {
         Vec3 from = player.position().add(new Vec3(limb[0] - stage.x(player.getX()), 0, limb[2] - stage.z(player.getZ())).normalize().scale(12.0));
         stage.level.playSound(null, from.x, from.y - 4.0, from.z, SoundEvents.WARDEN_STEP, SoundSource.AMBIENT, 1.6F, 0.4F);
         stage.level.playSound(null, from.x, from.y - 4.0, from.z, SoundEvents.RAVAGER_STEP, SoundSource.AMBIENT, 1.2F, 0.4F);
         for (int i = 0; i < 5; i++) {
            Vec3 by = player.position().add((random.nextDouble() - 0.5) * 16, 0, (random.nextDouble() - 0.5) * 16);
            stage.level.sendParticles(player, ParticleTypes.CHERRY_LEAVES, false, by.x, by.y + 4.0 + random.nextDouble() * 3.0, by.z, 1, 0.3, 0.2, 0.3, 0.0);
            stage.level.sendParticles(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRASS_BLOCK.defaultBlockState()), false, by.x, by.y + 0.1, by.z, 2, 0.2, 0.0, 0.2, 0.05);
         }
      }
      // the bells on its harness
      stage.after(4, () -> stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, 4, GateB6Place.GIRTH, 0.35F, 0.8F + (at % 4) * 0.06F));
   }

   private void air(GateStage stage) {
      var random = stage.level.random;
      if (stage.age % 90 == 5) {
         for (ServerPlayer player : stage.watchers()) {
            player.playNotifySound(SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, stage.won ? 0.012F : 0.03F, 0.6F);
         }
      }
      if (stage.age % 150 == 60) {
         stage.sound(SoundEvents.PARROT_AMBIENT, (random.nextDouble() - 0.5) * 60, 10, (random.nextDouble() - 0.5) * 60, 1.2F, 1.5F);
      }
      if (stage.age % 400 == 220 && !stage.won && stage.lord() == null) {
         // a long breath
         stage.sound(SoundEvents.HORSE_BREATHE, 0, 6, -70, 6.0F, 0.4F);
      }
   }

   // ---------------------------------------------------------------- the tune: one bar to a step

   /** Our own, sixteen bars of eight. Notes as a note block counts them, -1 for a rest. */
   private static final int[] TUNE = {
      13, -1, 13, 15, 17, -1, 20, -1, 18, -1, 17, 15, 13, -1, -1, -1, 15, -1, 15, 17, 18, -1, 22, -1, 20, -1, 17, -1, 15, -1, -1, -1,
      13, -1, 13, 15, 17, -1, 20, -1, 22, -1, 20, 18, 17, -1, -1, -1, 18, -1, 17, 15, 13, -1, 10, -1, 12, -1, 8, -1, 13, -1, -1, -1,
      20, -1, 22, 20, 17, -1, 13, -1, 18, -1, 20, 18, 15, -1, -1, -1, 17, -1, 18, 17, 15, -1, 13, -1, 12, -1, 15, -1, 8, -1, -1, -1,
      13, -1, 13, 15, 17, -1, 20, -1, 22, 24, 22, 20, 18, -1, 17, -1, 15, -1, 18, -1, 12, -1, 15, -1, 13, -1, -1, -1, -1, -1, -1, -1};
   private static final int[] ROOTS = {1, 6, 3, 8, 1, 6, 6, 1, 1, 6, 3, 8, 1, 6, 8, 1};

   private static float pitch(double note) {
      return (float)Math.pow(2.0, (note - 12.0) / 12.0);
   }

   private static void note(GateStage stage, SoundEvent sound, double note, float volume) {
      for (ServerPlayer player : stage.watchers()) {
         // it is in the walking, not in a place: the same for all who are carried
         player.playNotifySound(sound, SoundSource.RECORDS, volume, pitch(note));
      }
   }

   private void music(GateStage stage, Morning m) {
      if (m.silent > 0) {
         m.silent--;
         return;
      }
      int beat;
      if (stage.won) {
         int t = stage.age - stage.memory.getOrDefault("fell", stage.age) - 270;
         if (t < 0 || t % 9 != 0 || t / 9 >= 8) {
            return;
         }
         // the last two bars, very slowly
         beat = 14 * 8 + t / 9 * 2;
      } else {
         long now = stage.level.getGameTime() % GateB6Gait.CLOCK;
         if (now % 5 != 0) {
            return;
         }
         beat = (int)(now / 5 % TUNE.length);
      }
      boolean fights = stage.lord() != null && !stage.won, late = fights && stage.lord() instanceof GateLord lord && lord.phase() > 1;
      int bar = beat / 8, at = beat % 8, root = ROOTS[bar];
      if (at == 0 || at == 4) {
         note(stage, SoundEvents.NOTE_BLOCK_BASS.value(), root + (at == 4 ? 7 : 0) + 6, fights ? 0.55F : 0.35F);
      }
      if (fights && (at == 0 || at == 4 || late && at % 2 == 0)) {
         note(stage, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), at == 0 ? 4 : 8, 0.5F);
      }
      if (late && at % 2 == 1) {
         note(stage, SoundEvents.NOTE_BLOCK_HAT.value(), 10, 0.2F);
      }
      if (at % 2 == 0 && !stage.won) {
         note(stage, SoundEvents.NOTE_BLOCK_BANJO.value(), root + (at == 2 || at == 6 ? 12 : 7), 0.14F);
      }
      if (TUNE[beat] >= 0) {
         note(stage, SoundEvents.NOTE_BLOCK_FLUTE.value(), TUNE[beat], fights ? 0.4F : 0.3F);
      }
   }

   // ---------------------------------------------------------------- it sits down

   @Override
   protected void ending(GateStage stage, int t) {
      Morning m = this.morning(stage);
      if (t == 0) {
         stage.memory.put("fell", stage.age);
         m.silent = 0;
         m.harness.end();
         this.opened(stage);
         stage.sound(SoundEvents.CHAIN_BREAK, 0, 3, GateB6Shapes.SEAT, 5.0F, 0.4F);
      }
      if (t == 60) {
         stage.mood(EVENING);
      }
      if (m.lord != null && !stage.memory.containsKey("left") && (stage.lord() == null || stage.lord().isRemoved())) {
         stage.memory.put("left", 1);
         double x = stage.x(m.lord.x), z = stage.z(m.lord.z);
         boolean there = Math.abs(stage.y(m.lord.y)) < 1.0 && Math.hypot(x, z + 24) > 3.5 && solid(stage.level, m.lord.x, m.lord.y, m.lord.z);
         stage.prop("goad", there ? x : 0, 0, there ? z : -40, m.lordYaw, 0);
      }
      if (t == 84 || t == 230) {
         // it looks at them; and later it is content
         for (ServerPlayer player : stage.watchers()) {
            player.playNotifySound(SoundEvents.HORSE_BREATHE, SoundSource.AMBIENT, 1.0F, 0.4F);
         }
      }
      if (t >= GateB6Gait.SITS && t <= GateB6Gait.SAT && t % 10 == 0) {
         stage.sound(SoundEvents.GRAVEL_FALL, 0, -8, -20, 5.0F, 0.4F);
         stage.sound(SoundEvents.CAMEL_SIT, 0, 2, -40, 5.0F, 0.4F);
      }
      if (t == GateB6Gait.SAT - 8) {
         for (ServerPlayer player : stage.watchers()) {
            player.playNotifySound(SoundEvents.WARDEN_STEP, SoundSource.AMBIENT, 1.4F, 0.4F);
            player.playNotifySound(SoundEvents.GRASS_PLACE, SoundSource.AMBIENT, 1.0F, 0.4F);
         }
      }
      if (t >= 60 && t % 6 == 0) {
         var random = stage.level.random;
         for (ServerPlayer player : stage.watchers()) {
            stage.level.sendParticles(player, ParticleTypes.CHERRY_LEAVES, false, player.getX() + (random.nextDouble() - 0.5) * 18, player.getY() + 5, player.getZ() + (random.nextDouble() - 0.5) * 18, 2, 0.6, 0.4, 0.6, 0.0);
         }
      }
   }

   @Override
   protected void ended(GateStage stage) {
      synchronized (this.mornings) {
         this.mornings.remove(stage);
      }
   }
}
