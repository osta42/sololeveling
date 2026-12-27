package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * One of the 48 sealed gates (docs/gates/README.md): eight for each rank, {@code e1} to {@code s8}. A gate is made the way
 * a floor of the descent is ({@link FloorPlan}) and lives in its own files: a class {@code com.sololeveling.GateB1} extends
 * this one, {@code com.sololeveling.client.GateB1Art} says how its shapes move and what its air and sky look like, and its
 * words and sounds are in {@code assets/gateb1}. All are found by the gate's id. A gate without a class is never rolled.
 *
 * <p>Places are counted from the middle: x east, z south, y 0 where hunters' feet are. Hunters come in at {@link #entry},
 * at the south end, and look north.
 */
public abstract class GatePlan extends FloorPlan {
   /** How many gates a rank has. */
   public static final int EACH = 8;
   /** A gate's place in the numbering of plans: this and its index, so that no floor has the same. */
   static final int NUMBERS = 100;
   private static final GatePlan[] PLANS = new GatePlan[Rank.values().length * EACH + 1];

   static {
      for (int index = 1; index < PLANS.length; index++) {
         String id = id(index);
         try {
            PLANS[index] = (GatePlan)Class.forName("com.sololeveling.Gate" + id.toUpperCase(java.util.Locale.ROOT)).getDeclaredConstructor().newInstance();
         } catch (ClassNotFoundException none) {
            if (index == 1 && Boolean.getBoolean("sololeveling.samplefloor")) {
               PLANS[index] = new GateSample();
            }
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Gate " + id + " cannot be made", e);
         }
      }
   }

   /** {@code b1}. */
   public final String id;
   /** From 1 (e1) to 48 (s8): what is saved of it. */
   public final int index;
   public final Rank rank;
   /** The colour of its name and its rift. */
   public final int color;

   protected GatePlan(String id, int color) {
      super(NUMBERS + index(id));
      this.id = id;
      this.index = index(id);
      this.rank = Rank.values()[(this.index - 1) / EACH];
      this.color = 0xFF000000 | color;
   }

   private static String id(int index) {
      return Rank.values()[(index - 1) / EACH].name().toLowerCase(java.util.Locale.ROOT) + ((index - 1) % EACH + 1);
   }

   private static int index(String id) {
      for (int index = 1; index <= Rank.values().length * EACH; index++) {
         if (id(index).equals(id)) {
            return index;
         }
      }
      throw new IllegalArgumentException("No gate is called " + id);
   }

   /** The gate with this id, or null if it is not built. */
   public static GatePlan of(String id) {
      for (GatePlan plan : PLANS) {
         if (plan != null && plan.id.equals(id)) {
            return plan;
         }
      }
      return null;
   }

   /** The gate with this index, or null if there is none or it is not built. */
   public static GatePlan at(int index) {
      return index < 1 || index >= PLANS.length ? null : PLANS[index];
   }

   /** Every gate that is built. (The floors' own {@code all()} are the floors.) */
   public static List<GatePlan> gates() {
      List<GatePlan> all = new ArrayList<>();
      for (GatePlan plan : PLANS) {
         if (plan != null) {
            all.add(plan);
         }
      }
      return Collections.unmodifiableList(all);
   }

   /** The gates of a rank that are built. */
   public static List<GatePlan> of(Rank rank) {
      return gates().stream().filter(p -> p.rank == rank).toList();
   }

   @Override
   public final String code() {
      return "g" + this.id;
   }

   @Override
   public final String words() {
      return "gate" + this.id;
   }

   /** Its name: {@code gateb1.name}. */
   public Component title() {
      return Component.translatable(this.words() + ".name");
   }

   /** Its Lord's name: {@code gateb1.lord}. */
   public Component lordTitle() {
      return Component.translatable(this.words() + ".lord");
   }

   // ---------------------------------------------------------------- the place

   /** Every block, for arrangement 0 or 1. Runs on another thread; the same call must always give the same blocks. */
   protected abstract void build(FloorCanvas canvas, int arrangement);

   @Override
   protected final void build(FloorCanvas canvas) {
      this.build(canvas, 0);
   }

   /** What a hold is about: the block hunters defend, where a creature within three blocks does harm. Only from rank C. */
   public BlockPos anchor(int arrangement) {
      return this.heart();
   }

   /** Where the chest rises after the ending. It needs a floor that is still there by then. */
   public BlockPos chest() {
      return this.heart();
   }

   /** The same for one way of clearing it: a hold is won at its anchor, which may be far from the heart. */
   public BlockPos chest(GateRoll.Clear clear) {
      return this.chest();
   }

   /** The same for one arrangement too. */
   public BlockPos chest(GateRoll.Clear clear, int arrangement) {
      return this.chest(clear);
   }

   /** The fight is over, won or lost, and the place is about to be wiped: forget what was kept about this stage. */
   protected void ended(GateStage stage) {
   }

   /** Lower than this and a hunter has fallen, as the fight now stands. */
   protected int fallBelow(GateStage stage) {
      return this.fallBelow();
   }

   /** False for ground a hunter who fell should not be set back on, as the fight now stands (cut away, flooded). */
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return this.safe(x, y, z);
   }

   /** Where a hunter is put who has got out of the room, as the fight now stands. */
   protected BlockPos back(GateStage stage) {
      return this.entry();
   }

   /** False for a block hunters may not dig: what the fight hangs on. */
   protected boolean digs(GateStage stage, BlockPos place) {
      return true;
   }

   /** The stone stands: hang things on it, in blocks. {@code foot} is the ring's middle at the ground; it stands along z, {@code ring} is its radius. */
   protected void dress(net.minecraft.server.level.ServerLevel level, BlockPos foot, double ring) {
   }

   /** Four or five times a second while hunters are near an open stone: more than {@link #leak} can do. {@code at} is the middle of the ring. */
   protected void drift(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 at, double ring, long now) {
   }

   /** How near the heart hunters must come, once the way is open, for the Lord to rise. */
   public double lordReach() {
      return 18.0;
   }

   /** What its stone in the world is built of: the most used first, then two for wear and ornament. */
   public List<Block> stone() {
      return List.of(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.CHISELED_POLISHED_BLACKSTONE);
   }

   /** What drifts out of its ring (sand, petals, snow), or null. */
   public ParticleOptions leak() {
      return null;
   }

   /**
    * What belongs to this place, two or three things for the Lord's chest (docs/gates/LOOT.md), so that two gates of one rank do not
    * pay the same. At least two are the game's own; one of the pack is left out where its mod is missing.
    */
   GateSpoils.Entry[] own() {
      return new GateSpoils.Entry[0];
   }

   // ---------------------------------------------------------------- the fight

   /** How many groups stand before the Lord: groups 1 to this. In a purge the way opens when all of them are down. */
   public abstract int areas();

   /** The Lord's phases. */
   public int phases(boolean red) {
      return GateLords.phases(this.rank, red);
   }

   /** The gate has sealed: put its things and its creatures in their places. In a hold only the things: see {@link #wave}. */
   protected abstract void begin(GateStage stage);

   /** Raise the Lord: {@link GateStage#lord}. In a hunt this is called right after {@link #begin}. */
   protected abstract void lord(GateStage stage);

   /** One wave of a hold, from 1: put its creatures down with {@code stage.add(stage.waveGroup(), ...)}. */
   protected void wave(GateStage stage, int wave, int waves) {
   }

   /** This group is down. */
   protected void cleared(GateStage stage, int group) {
   }

   /** All groups are down (a purge): open the way to the Lord. */
   protected void opened(GateStage stage) {
   }

   /** The Lord begins this phase, from 2. */
   protected void turned(GateStage stage, int phase) {
   }

   /** Every tick, also during and after the ending ({@link GateStage#won}). */
   protected void tick(GateStage stage) {
   }

   /** The Lord has fallen and the place is allowed to end: tick {@code t}, from 0. Nothing can hurt a hunter now. */
   protected abstract void ending(GateStage stage, int t);

   /** How long the ending plays before the chest rises. */
   public int endingTicks() {
      return 200;
   }

   /** The same as this fight stands: asked every tick of the ending, so it may differ by phase or twist. */
   public int endingTicks(GateStage stage) {
      return this.endingTicks();
   }

   /** In a hunt, whether a Lord that has lost its prey may come out of the dark beside a hunter. False if it finds its own way. */
   public boolean ambushes() {
      return true;
   }

   @Override
   protected final void begin(FloorStage stage) {
      this.begin((GateStage)stage);
   }

   @Override
   protected final void tick(FloorStage stage) {
      this.tick((GateStage)stage);
   }
}
