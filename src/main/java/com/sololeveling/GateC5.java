package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.IntUnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate c5, Rope City (docs/gates/c5-rope-city.md): homes in the walls of a canyon and more of them on ropes between, washing
 * on every line and nobody there. The Ropewalker would not let the city down. He cuts the square away from under those who
 * come for him; when he is gone the ropes run out, and the houses go down, slowly, to the grass.
 */
public final class GateC5 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateC5Crowd.Washing>> washing;
   private static DeferredHolder<EntityType<?>, EntityType<GateC5Crowd.Rigger>> rigger;
   private static DeferredHolder<EntityType<?>, EntityType<GateC5Crowd.Ballast>> ballast;
   private static DeferredHolder<EntityType<?>, EntityType<GateC5Crowd.Foreman>> foreman;
   private static DeferredHolder<EntityType<?>, EntityType<GateC5Ropewalker>> ropewalker;

   /** Moods the art knows: a bright afternoon, and the evening after. */
   public static final int DAY = 0, EVENING = 1;
   /** Bits of the hall's state: the other arrangement, the ending. */
   public static final int OTHER = 1, ENDING = 2;
   /** The last bridge: it hangs, it is being hauled up, it is there; and how long the hauling takes. */
   public static final int HANGS = 0, RISES = 1, STANDS = 2, LIFT = 60;
   /** In the ending: how long a house is on its way down, and when the lamps are lit. */
   public static final int SINKS = 92, LAMPS = 205;
   private static final int END = 330, SETTLED = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

   private record Was(BlockPos at, BlockState state) {
   }

   /** What one party's afternoon remembers. */
   private static final class Afternoon {
      GateC5Square square;
      FloorProp hall, span;
      final FloorProp[] tins = new FloorProp[2];
      final List<Was> bridge = new ArrayList<>(), rail = new ArrayList<>();
      final boolean[] awake = new boolean[4];
      final List<Set<UUID>> heard = List.of(new HashSet<>(), new HashSet<>());
      int beat, wait, silent;
      Vec3 lord;
      float lordYaw;
   }

   private final Map<GateStage, Afternoon> afternoons = new StageMap<>();

   public GateC5() {
      super("c5", 0xEBA22C);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:lead", 4, 8), GateSpoils.e("minecraft:scaffolding", 32, 64), GateSpoils.e("supplementaries:rope", 32, 64));
   }

   private Afternoon afternoon(GateStage stage) {
      synchronized (this.afternoons) {
         return this.afternoons.computeIfAbsent(stage, k -> new Afternoon());
      }
   }

   GateC5Square square(GateStage stage) {
      return this.afternoon(stage).square;
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-50, -46, -50, 50, 40, 50);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 41);
   }

   @Override
   public BlockPos heart() {
      // on the middle of the square, which never falls, and between two pins
      return new BlockPos(2, 0, -15);
   }

   @Override
   public BlockPos chest() {
      return this.heart();
   }

   @Override
   public BlockPos anchor(int arrangement) {
      // before the Windlass
      return new BlockPos(0, 0, -17);
   }

   @Override
   public double lordReach() {
      return 13.0;
   }

   @Override
   public int fallBelow() {
      return -14;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      GateC5Square square = this.square(stage);
      return y > -3.0 && (square == null || square.safe(x, z));
   }

   @Override
   protected BlockPos back(GateStage stage) {
      // whoever has lost the ground they last stood on lost it on the square
      GateC5Square square = this.square(stage);
      return stage.lord() != null || square != null && !square.whole() ? this.heart() : this.entry();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      // all of it hangs on something
      return false;
   }

   @Override
   public int sight() {
      return 10;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "leaf", "windlass" -> 34.0;
         case "ropewalker" -> 30.0;
         case "tin", "hat" -> 6.0;
         default -> 16.0;
      };
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC5Town.build(canvas, arrangement);
   }

   @Override
   public List<String> shapes() {
      return GateC5Shapes.ALL;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateC5Shapes.make(name, s);
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.1, 41, 180, -4), new View("court", 9, 0.1, 23, 130, -4), new View("west", -35, 0.1, 20, 180, -6), new View("east", 35, 0.1, 36, 180, -6), new View("across", -32.6, 0.1, -13, -120, -4),
         new View("square", 3.2, 0.1, -11, 172, -10), new View("knot", 0, 0.1, -8, 180, -52), new View("down", 10.6, 0.1, -8.4, -52, 40), new View("north", 0, 0.1, -31, 180, -4), new View("back", 0, 0.1, -30, 0, -6), new View("high", 26, 27, 30, 142, 26),
         new View("slap", 0, 0.1, -8, 180, 0, 12, "wash0", GateC5Crowd.Washing.SLAP), new View("wrap", 0, 0.1, -8, 180, 0, 16, "wash1", GateC5Crowd.Washing.WRAP), new View("grapnel", 0, 0.1, -8, 180, 0, 16, "rigger", GateC5Crowd.Rigger.GRAPNEL),
         new View("weight", 0, 0.1, -8, 180, 0, 15, "ballast", GateC5Crowd.Ballast.WEIGHT), new View("toll", 0, 0.1, -8, 180, 0, 24, "foreman", GateC5Crowd.Ballast.TOLL), new View("sweep", 6, 0.1, -6, 155, -8, 14, "ropewalker", GateC5Ropewalker.SWEEP),
         new View("chop", 6, 0.1, -6, 155, -8, 30, "ropewalker", GateC5Ropewalker.SWEEP), new View("vault", 6, 0.1, -6, 155, -8, 12, "ropewalker", GateC5Ropewalker.VAULT), new View("noose", 6, 0.1, -6, 155, -8, 19, "ropewalker", GateC5Ropewalker.NOOSE),
         new View("cut", 0, 0.1, -8, 180, -8, 60, "ropewalker", GateC5Ropewalker.CUT), new View("spent", 6, 0.1, -6, 155, -8, 20, "ropewalker", GateC5Ropewalker.SPENT));
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return List.of(Blocks.ORANGE_TERRACOTTA, Blocks.STRIPPED_SPRUCE_LOG, Blocks.BAMBOO_MOSAIC);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WAX_ON;
   }

   @Override
   protected void drift(net.minecraft.server.level.ServerLevel level, Vec3 at, double ring, long now) {
      // now and then two bars of the tune, as if from a porch far off
      long t = now % 640;
      if (t < 60 && t % 10 < 4 && now % 10 == t % 10) {
         int note = TUNE[(int)(t / 10)];
         if (note >= 0 && t % 10 == 0) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_GUITAR.value(), SoundSource.BLOCKS, 0.6F, pitch(note));
         }
      }
      if (now % 230 == 0) {
         level.playSound(null, at.x, at.y + 3.0, at.z, SoundEvents.PARROT_AMBIENT, SoundSource.BLOCKS, 0.3F, 2.0F);
      }
   }

   // ---------------------------------------------------------------- who is here

   @Override
   protected void register() {
      washing = FloorMob.type("gc5", "washing", GateC5Crowd.Washing::new, 0.9F, 2.0F);
      rigger = FloorMob.type("gc5", "rigger", GateC5Crowd.Rigger::new, 0.8F, 2.6F);
      ballast = FloorMob.type("gc5", "ballast", GateC5Crowd.Ballast::new, 1.5F, 2.6F);
      foreman = FloorMob.type("gc5", "foreman", GateC5Crowd.Foreman::new, 1.9F, 3.5F);
      ropewalker = FloorMob.type("gc5", "ropewalker", GateC5Ropewalker::new, 1.2F, 4.9F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(washing.get(), FloorMob.stats(0.8, 0.9, 0.27).build());
      event.put(rigger.get(), FloorMob.stats(0.9, 1.0, 0.27).build());
      event.put(ballast.get(), FloorMob.stats(2.6, 1.2, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(foreman.get(), FloorMob.stats(4.5, 1.3, 0.21).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
      event.put(ropewalker.get(), GateLord.lord(Rank.C, 1.5, 0.27).build());
   }

   @Override
   public int enemies() {
      return 15;
   }

   @Override
   public int areas() {
      return 3;
   }

   @Override
   public boolean ambushes() {
      // he comes down on a rope beside them, his own way
      return false;
   }

   @Override
   public int endingTicks() {
      return END;
   }

   /** Where somebody stands or hangs: W washing, R a Rigger, B a Ballast; x, height, z and the way it looks. */
   record Spot(char kind, double x, double y, double z, float yaw) {
   }

   static List<Spot> spots(int arrangement, int group) {
      if (arrangement == 0) {
         return switch (group) {
            case 1 -> List.of(new Spot('W', -6, 0.75, 15.5, 0), new Spot('W', -2, 0.75, 15.2, 0), new Spot('W', 4, 0.75, 20.5, 0), new Spot('R', -9.5, 0, 17.6, -40), new Spot('R', 8.5, 0, 17.2, 40));
            case 2 -> List.of(new Spot('W', -35, 1.5, 9, 0), new Spot('W', -35, 1.5, 1, 0), new Spot('R', -37, 0, 12.4, -20), new Spot('R', -33.4, 0, 5, 0), new Spot('B', -36, 0, -2, 0));
            default -> List.of(new Spot('W', -35, 1.5, -10, 0), new Spot('W', -35, 1.5, -16, 0), new Spot('R', -37.4, 0, -17.4, 0), new Spot('B', -36, 0, -7, 0), new Spot('B', -33.6, 0, -13, 0));
         };
      }
      return switch (group) {
         case 1 -> List.of(new Spot('W', 35, 1.5, 22, 0), new Spot('W', 35, 1.5, 30, 0), new Spot('W', 35, 1.5, 12, 0), new Spot('R', 33.4, 0, 26, 0), new Spot('R', 37, 0, 32.6, 0));
         case 2 -> List.of(new Spot('W', 3, 0.75, 20.6, -90), new Spot('W', 7.6, 0.75, 20.3, -90), new Spot('R', 9.5, 0, 18, -90), new Spot('R', 9.4, 0, 22.8, -110), new Spot('B', 6, 0, 17.4, -90));
         default -> List.of(new Spot('W', -6, 0.75, 15.5, -90), new Spot('W', -8.4, 0.75, 11.3, -90), new Spot('R', -4.6, 0, 13.4, -70), new Spot('B', -1.4, 0, 13.4, -70), new Spot('B', 0.2, 0, 17.6, -80));
      };
   }

   /** Where a group's middle is, and how near a hunter wakes it. */
   static double[] area(int arrangement, int group) {
      if (arrangement == 0) {
         return switch (group) {
            case 1 -> new double[] {0, 18, 10};
            case 2 -> new double[] {-35, 6, 11};
            default -> new double[] {-35, -12, 9};
         };
      }
      return switch (group) {
         case 1 -> new double[] {35, 25, 11};
         case 2 -> new double[] {8, 18, 8};
         default -> new double[] {-3, 14, 8};
      };
   }

   /** Where those stand who come only with a second, third or fourth hunter. */
   private static List<Spot> more(int arrangement, int group) {
      if (arrangement == 0) {
         return switch (group) {
            case 1 -> List.of(new Spot('W', -9, 0.75, 11.2, 0), new Spot('W', 0, 0.75, 11.9, 0), new Spot('W', 8, 0.75, 20.2, 0), new Spot('R', -3.4, 0, 23.4, 0), new Spot('R', 9.4, 0, 22.8, 60));
            case 2 -> List.of(new Spot('W', -37.4, 1.5, 9, 0), new Spot('W', -37.4, 1.5, 1, 0), new Spot('R', -33.4, 0, 12, 0), new Spot('R', -38, 0, 5, 0), new Spot('B', -33.4, 0, -3.4, 0));
            default -> List.of(new Spot('W', -37.4, 1.5, -10.4, 0), new Spot('W', -37.4, 1.5, -15.4, 0), new Spot('R', -33.4, 0, -16.6, 0), new Spot('B', -33.4, 0, -7.6, 0), new Spot('B', -36.4, 0, -12.8, 0));
         };
      }
      return switch (group) {
         case 1 -> List.of(new Spot('W', 37.4, 1.5, 22, 0), new Spot('W', 37.4, 1.5, 30, 0), new Spot('W', 37.4, 1.5, 12.4, 0), new Spot('R', 37, 0, 26, 0), new Spot('R', 33.4, 0, 33.4, 0));
         case 2 -> List.of(new Spot('W', 0.4, 0.75, 20.8, -90), new Spot('W', 10, 0.75, 20.1, -90), new Spot('R', 11.4, 0, 16.6, -90), new Spot('R', 7.6, 0, 23.4, -110), new Spot('B', 3.4, 0, 17.8, -90));
         default -> List.of(new Spot('W', -3.4, 0.75, 15.4, -90), new Spot('W', -4.6, 0.75, 11.5, -90), new Spot('R', -9, 0, 17.8, -90), new Spot('B', -4.4, 0, 18, -80), new Spot('B', -6.8, 0, 18.2, -80));
      };
   }

   /** A group for a party of this size. Beyond four hunters the places are used again: they push each other apart as they wake. */
   static List<Spot> all(int arrangement, int group, IntUnaryOperator count) {
      List<Spot> out = new ArrayList<>();
      for (char kind : new char[] {'B', 'R', 'W'}) {
         List<Spot> mine = new ArrayList<>(spots(arrangement, group));
         mine.removeIf(s -> s.kind() != kind);
         int n = mine.isEmpty() ? 0 : count.applyAsInt(mine.size());
         more(arrangement, group).stream().filter(s -> s.kind() == kind).forEach(mine::add);
         for (int i = 0; i < n; i++) {
            out.add(mine.get(i % mine.size()));
         }
      }
      return out;
   }

   private void place(GateStage stage, int group) {
      boolean elite = group > 1 && stage.elites(0) > 0;
      for (Spot s : all(stage.arrangement, group, stage::count)) {
         stage.add(group, kind(s.kind(), elite), s.x(), s.y(), s.z(), s.yaw());
         elite &= s.kind() != 'B';
      }
   }

   private static EntityType<? extends GateC5Crowd.Townsfolk> kind(char kind, boolean elite) {
      return elite && kind == 'B' ? foreman.get() : kind == 'W' ? washing.get() : kind == 'R' ? rigger.get() : ballast.get();
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      Afternoon a = this.afternoon(stage);
      int arr = stage.arrangement;
      boolean purge = stage.clear == GateRoll.Clear.PURGE;
      a.hall = stage.prop("hall", 0, 0, 0, 0, arr);
      a.square = new GateC5Square(stage);
      a.span = arr == 0 ? stage.prop("span0", -16.5, 0, GateC5Town.SZ, 90, purge ? HANGS : STANDS) : stage.prop("span1", 0, 0, -2.5, 0, purge ? HANGS : STANDS);
      for (int i = 0; i < 2; i++) {
         int which = i;
         double[] at = GateC5Town.TINS[arr][i], other = GateC5Town.TINS[arr][1 - i];
         a.tins[i] = stage.prop("tin", at[0], at[1], at[2], (float)Math.toDegrees(Math.atan2(at[0] - other[0], other[2] - at[2])) + 180.0F, 0, 0.8F, 1.9F, (prop, hunter) -> this.listen(stage, which, hunter));
      }
      if (purge) {
         this.unhook(stage, a);
      }
      if (stage.clear != GateRoll.Clear.HOLD) {
         for (int group = 1; group <= 3; group++) {
            this.place(stage, group);
         }
      }
   }

   /** The last bridge hangs from the square's rim, and there is a rail where one would step on to it. */
   private void unhook(GateStage stage, Afternoon a) {
      for (GateC5Town.Cell cell : GateC5Town.last(stage.arrangement)) {
         BlockPos at = stage.middle.offset(cell.x(), cell.y(), cell.z());
         BlockState now = stage.level.getBlockState(at);
         if (now.is(cell.state().getBlock())) {
            a.bridge.add(new Was(at, now));
            stage.level.setBlock(at, Blocks.AIR.defaultBlockState(), SETTLED);
         }
      }
      for (int i = -2; i <= 2; i++) {
         BlockPos at = stage.arrangement == 0 ? stage.middle.offset(-31, 0, GateC5Town.SZ + i) : stage.middle.offset(i, 0, 9);
         BlockState now = stage.level.getBlockState(at);
         if (now.isAir()) {
            a.rail.add(new Was(at, now));
         }
      }
      for (Was one : a.rail) {
         stage.level.setBlock(one.at, Block.updateFromNeighbourShapes(Blocks.SPRUCE_FENCE.defaultBlockState(), stage.level, one.at), Block.UPDATE_ALL);
      }
   }

   private void hook(GateStage stage, Afternoon a) {
      for (Was one : a.bridge) {
         if (stage.level.getBlockState(one.at).isAir()) {
            stage.level.setBlock(one.at, one.state, SETTLED);
         }
      }
      for (Was one : a.rail) {
         if (stage.level.getBlockState(one.at).is(Blocks.SPRUCE_FENCE)) {
            stage.level.setBlock(one.at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
         }
      }
      a.bridge.clear();
      a.rail.clear();
      a.span.state(STANDS);
   }

   @Override
   protected void opened(GateStage stage) {
      Afternoon a = this.afternoon(stage);
      if (a.span.state() != HANGS) {
         return;
      }
      a.span.state(RISES);
      double x = stage.arrangement == 0 ? -24 : 0, z = stage.arrangement == 0 ? GateC5Town.SZ : 3;
      for (int k = 0; k < 6; k++) {
         stage.after(k * 10, () -> stage.sound(SoundEvents.LADDER_STEP, x, 0, z, 3.0F, 0.6F));
      }
      stage.after(LIFT, () -> {
         this.hook(stage, a);
         stage.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, x, 0, z, 3.0F, 0.5F);
      });
   }

   // ---------------------------------------------------------------- the children's telephone

   private void listen(GateStage stage, int which, ServerPlayer hunter) {
      Afternoon a = this.afternoon(stage);
      double[] at = GateC5Town.TINS[stage.arrangement][which];
      a.tins[which].state(1);
      a.heard.get(which).add(hunter.getUUID());
      boolean both = a.heard.get(1 - which).contains(hunter.getUUID());
      for (int k = 0; k < (both ? 6 : 3); k++) {
         int note = TUNE[k];
         stage.after(1 + k * 7, () -> stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), at[0], 1.5, at[2], 0.5F, pitch(note)));
      }
      stage.after(60, () -> a.tins[which].state(0));
      if (both) {
         stage.after(46, () -> stage.find(hunter));
      } else {
         stage.say("tin");
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      Afternoon a = this.afternoon(stage);
      GateC5Ropewalker lord = stage.lord(ropewalker.get(), 0, 0, -29, 0);
      if (lord == null) {
         return;
      }
      a.silent = 60;
      for (int k = 0; k < 6; k++) {
         int step = k;
         stage.after(2 + k * 7, () -> stage.sound(SoundEvents.LEASH_KNOT_PLACE, 0, 4 - step * 0.6, -46 + step * 3, 2.4F, 0.5F));
      }
      // he sets a foot on it, and the whole of it creaks
      stage.after(44, () -> {
         stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, 1, GateC5Town.SZ, 3.0F, 0.5F);
         stage.sound(SoundEvents.LADDER_BREAK, 0, 1, GateC5Town.SZ, 2.0F, 0.4F);
      });
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      Afternoon a = this.afternoon(stage);
      a.silent = 40;
      if (stage.clear == GateRoll.Clear.HUNT && stage.lord() != null && a.square.out(stage.lord().getX(), stage.lord().getZ()) > 15.0) {
         Vec3 at = stage.lord().position();
         Fx.shards(stage.level, at.x, at.y + 2.0, at.z, 40, 0.8, 0.5, GateC5Square.HEMP);
         stage.move(stage.lord(), 3.5, 0, GateC5Town.SZ);
      }
   }

   // ---------------------------------------------------------------- the waves of a hold

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      String who = switch (wave) {
         case 1 -> "WWW";
         case 2 -> "RRW";
         case 3 -> "BWW";
         case 4 -> "RRWW";
         case 5 -> "BRRW";
         default -> "BBRWW";
      };
      boolean elite = wave == 3 && stage.elites(0) > 0 || wave == 5 && stage.elites(0) > 0;
      int put = 0, turn = wave * 90 + 22;
      for (char kind : new char[] {'B', 'R', 'W'}) {
         int usual = (int)who.chars().filter(c -> c == kind).count(), n = usual == 0 ? 0 : stage.count(usual);
         for (int i = 0; i < n; i++, put++) {
            // from all round: clothes on the wind, the others down a rope, each to a leaf of its own
            double at = Math.toRadians(turn + put * 135 + put / 8 * 20), r = kind == 'W' ? 21 : 11.5;
            double x = GateC5Town.SX + Math.cos(at) * r, z = GateC5Town.SZ + Math.sin(at) * r;
            GateC5Crowd.Townsfolk one = stage.add(stage.waveGroup(), kind(kind, elite), x, kind == 'W' ? 5 : 0, z, (float)Math.toDegrees(at) + 90.0F);
            elite &= kind != 'B';
            if (one != null) {
               if (kind == 'W') {
                  one.rouse();
               } else {
                  one.lowered();
               }
            }
         }
      }
      stage.sound(SoundEvents.CROSSBOW_LOADING_START.value(), 0, 8, GateC5Town.SZ, 3.0F, 0.5F);
      stage.sound(SoundEvents.LEASH_KNOT_PLACE, 0, 6, GateC5Town.SZ, 3.0F, 0.6F);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Afternoon a = this.afternoon(stage);
      if (a.square == null) {
         return;
      }
      a.square.tick();
      for (ServerPlayer hunter : stage.hunters()) {
         double y = stage.y(hunter.getY());
         if (y < -2.5) {
            hunter.fallDistance = 0.0F;
            if (hunter.onGround() && y < -3.5) {
               // on a roof or a ledge that nobody can walk away from: they fell, and the base sets them back as after any fall
               hunter.teleportTo(hunter.getX(), stage.world(0, this.fallBelow() - 1.5, 0).y, hunter.getZ());
            }
         }
      }
      if (stage.lord() != null && !stage.lord().isRemoved()) {
         a.lord = stage.lord().position();
         a.lordYaw = stage.lord().yBodyRot;
         if (stage.lord() instanceof GateC5Ropewalker lord && lord.act() == GateC5Ropewalker.CUT && !stage.memory.containsKey("told")) {
            stage.memory.put("told", 1);
            stage.say("pin");
         }
      }
      this.wakes(stage, a);
      this.music(stage, a);
      this.air(stage);
   }

   private void wakes(GateStage stage, Afternoon a) {
      if (stage.won || stage.age % 5 != 0 || stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      for (int group = 1; group <= 3; group++) {
         if (a.awake[group]) {
            continue;
         }
         List<FloorMob> all = stage.group(group);
         if (all.isEmpty() || !all.getFirst().asleep()) {
            // struck awake: then all of them are
            a.awake[group] = true;
            stage.wake(group);
            continue;
         }
         double[] area = area(stage.arrangement, group);
         if (stage.near(area[0], area[1], area[2]) && (stage.awake() == 0 || stage.awake() + all.size() <= stage.most())) {
            a.awake[group] = true;
            stage.wake(group);
         }
      }
   }

   /** Swifts over the houses, rope that works, wind. */
   private void air(GateStage stage) {
      var random = stage.level.random;
      if (stage.age % 70 == 11) {
         stage.sound(SoundEvents.PARROT_AMBIENT, (random.nextDouble() - 0.5) * 50, 12, -10 - random.nextDouble() * 30, 1.4F, 1.9F);
      }
      if (stage.age % 130 == 40 && !stage.won) {
         stage.sound(SoundEvents.WOODEN_DOOR_OPEN, (random.nextDouble() - 0.5) * 50, 8, -30 + random.nextDouble() * 50, 0.8F, 0.5F);
      }
      if (stage.age % 90 == 5) {
         for (ServerPlayer player : stage.watchers()) {
            player.playNotifySound(SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, 0.025F, 0.6F);
         }
      }
   }

   // ---------------------------------------------------------------- the tune

   /** Our own, sixteen bars of three. Notes as a note block counts them, -1 for a rest. */
   private static final int[] TUNE = {12, 15, 20, 19, 15, -1, 17, 20, 17, 15, 12, -1, 13, 17, 20, 12, 15, 12, 10, 13, 17, 15, -1, -1, 20, 24, 22, 19, 22, 19, 17, 20, 24, 22, 20, 17, 15, 20, 15, 13, 10, 13, 12, 10, 7, 8, -1, -1};
   /** The root of each bar, and whether its third is a great one. */
   private static final int[] ROOTS = {8, 3, 5, 0, 1, 8, 10, 3, 8, 3, 5, 1, 8, 10, 3, 8};
   private static final boolean[] MAJOR = {true, true, false, false, true, true, false, true, true, true, false, true, true, false, true, true};

   private static float pitch(double note) {
      return (float)Math.pow(2.0, (note - 12.0) / 12.0);
   }

   private void note(GateStage stage, SoundEvent sound, double note, float volume) {
      stage.sound(sound, 0, 6, GateC5Town.SZ, volume, pitch(note));
   }

   private void music(GateStage stage, Afternoon a) {
      if (a.silent > 0) {
         a.silent--;
         return;
      }
      if (--a.wait > 0) {
         return;
      }
      boolean fights = stage.lord() != null && !stage.won;
      if (stage.won) {
         int t = stage.age - stage.memory.getOrDefault("fell", stage.age);
         if (t < 150 || t > 300) {
            return;
         }
         if (!stage.memory.containsKey("again")) {
            stage.memory.put("again", 1);
            a.beat = 24;
         }
      }
      a.wait = stage.won ? 9 : fights ? stage.lord() instanceof GateLord lord && lord.phase() > 1 ? 5 : 6 : 8;
      int at = a.beat++ % TUNE.length, bar = at / 3, root = ROOTS[bar];
      if (at % 3 == 0) {
         this.note(stage, SoundEvents.NOTE_BLOCK_BASS.value(), root + (root < 6 ? 12 : 0), fights ? 2.4F : 1.6F);
         if (fights) {
            this.note(stage, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 6, 2.0F);
         }
      } else if (!stage.won) {
         this.note(stage, SoundEvents.NOTE_BLOCK_GUITAR.value(), root + (at % 3 == 1 ? MAJOR[bar] ? 4 : 3 : 7), 0.8F);
      }
      if (TUNE[at] >= 0) {
         this.note(stage, SoundEvents.NOTE_BLOCK_GUITAR.value(), TUNE[at], fights ? 2.6F : 2.0F);
         if (fights || stage.won) {
            this.note(stage, SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), TUNE[at], 0.6F);
         }
      }
   }

   // ---------------------------------------------------------------- the ropes are let down, slowly

   /** Ticks into the ending at which this house begins to go down: two and two, as the bridges join them. */
   public static int sinks(int house) {
      return 40 + house / 2 * 27;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Afternoon a = this.afternoon(stage);
      if (t == 0) {
         stage.memory.put("fell", stage.age);
         a.silent = 0;
         a.square.mend();
         a.hall.state(stage.arrangement | ENDING);
         if (a.span.state() != STANDS) {
            this.hook(stage, a);
         }
      }
      if (t == 30) {
         stage.mood(EVENING);
      }
      if (a.lord != null && !stage.memory.containsKey("hat") && (stage.lord() == null || stage.lord().isRemoved())) {
         // his hat stays, on whatever is still there
         stage.memory.put("hat", 1);
         double x = stage.x(a.lord.x), z = stage.z(a.lord.z);
         boolean there = Math.abs(stage.y(a.lord.y)) < 0.6 && GateC5Crowd.ground(stage.level, a.lord.x, a.lord.y, a.lord.z);
         stage.prop("hat", there ? x : -3.4, 0, there ? z : GateC5Town.SZ, a.lordYaw, 0);
      }
      for (int i = 0; i < GateC5Shapes.HOUSES.length; i++) {
         double[] h = GateC5Shapes.HOUSES[i];
         int gone = t - sinks(i);
         if (gone == 0 && i % 2 == 0) {
            stage.sound(SoundEvents.CROSSBOW_LOADING_START.value(), h[0], h[1] + 10, Math.max(-44, h[2]), 4.0F, 0.5F);
         }
         if (gone >= 0 && gone < SINKS && gone % 12 == i % 12) {
            // a long soft whirr
            stage.sound(SoundEvents.WOOL_STEP, h[0], h[1], Math.max(-44, h[2]), 2.0F, 0.5F + gone * 0.004F);
         }
         if (gone == SINKS) {
            stage.sound(SoundEvents.GRASS_PLACE, h[0], -20, Math.max(-44, h[2]), 4.0F, 0.5F);
         }
         if (t > sinks(i) + SINKS + 10 && t % 9 == i % 9) {
            Vec3 at = stage.world(h[0], GateC5Shapes.VALLEY + 6, h[2]);
            for (ServerPlayer player : stage.watchers()) {
               stage.level.sendParticles(player, ParticleTypes.CAMPFIRE_COSY_SMOKE, true, at.x, at.y, at.z, 1, 0.2, 0.1, 0.2, 0.01);
            }
         }
      }
   }

   @Override
   protected void ended(GateStage stage) {
      synchronized (this.afternoons) {
         this.afternoons.remove(stage);
      }
   }
}
