package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The square of Rope City as one party finds it (docs/gates/c5-rope-city.md, section 3): a middle that never falls and
 * eight leaves that can. A leaf is announced, falls, hangs, is hauled up and is whole again. The leaf the bridge comes to
 * is never cut, and never more at once than {@link #most} allow.
 */
public final class GateC5Square {
   /** What a leaf does; its art sees the same numbers. */
   public static final int WHOLE = 0, SAWN = 1, FRAYED = 2, DOWN = 3, HAULED = 4;
   /** Ticks: a frayed leaf holds, one that fell hangs, the hauling up; and how long a leaf swings down, for the art. */
   public static final int FRAYS = 110, LIES = 360, HAULS = 60, SWINGS = 24;
   /** The skipping rope: laid out for so long, each of its two turns, and how high its harm reaches. */
   public static final int LAID = 24, ROUND = 60, ROUNDS = 2;
   private static final double SHIN = 0.45;
   static final int VIOLET = 0xC83CFF, HEMP = 0xCFB283;
   private static final int SETTLED = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

   private record Was(BlockPos at, BlockState state) {
   }

   private final GateStage stage;
   private final int[] state = new int[8], left = new int[8];
   private final FloorProp[] props = new FloorProp[8];
   private final List<List<Was>> gone = new ArrayList<>();
   private final FloorProp windlass;
   private final Map<UUID, Integer> tripped = new HashMap<>();
   /** Where round the square each hunter was a tick ago. */
   private final Map<UUID, Double> stood = new HashMap<>();
   private GateC5Ropewalker sweeper;
   private int skip = -1;

   GateC5Square(GateStage stage) {
      this.stage = stage;
      for (int i = 0; i < 8; i++) {
         int leaf = i;
         double a = Math.toRadians(i * 45);
         this.gone.add(new ArrayList<>());
         this.props[i] = stage.prop("leaf", GateC5Town.SX + Math.cos(a) * GateC5Shapes.PIN, 0, GateC5Town.SZ + Math.sin(a) * GateC5Shapes.PIN, i * 45 - 90, WHOLE, 1.1F, 1.8F, (prop, hunter) -> this.pin(leaf, hunter));
      }
      this.windlass = stage.prop("windlass", GateC5Town.SX, 0, GateC5Town.SZ, 0, 0);
   }

   // ---------------------------------------------------------------- places

   /** How far a place is from the middle of the square. */
   double out(double worldX, double worldZ) {
      return Math.hypot(this.stage.x(worldX) - GateC5Town.SX, this.stage.z(worldZ) - GateC5Town.SZ);
   }

   /** A place on the square, by its angle from the east toward the south, in degrees. */
   Vec3 place(double degrees, double out, double y) {
      double a = Math.toRadians(degrees);
      return this.stage.world(GateC5Town.SX + Math.cos(a) * out, y, GateC5Town.SZ + Math.sin(a) * out);
   }

   double round(double worldX, double worldZ) {
      return Math.toDegrees(Math.atan2(this.stage.z(worldZ) - GateC5Town.SZ, this.stage.x(worldX) - GateC5Town.SX));
   }

   /** The leaf here, -1 for the middle, -2 for no part of the square. */
   int leaf(double worldX, double worldZ) {
      return GateC5Town.leaf(this.stage.x(worldX), this.stage.z(worldZ));
   }

   int state(int leaf) {
      return this.state[leaf];
   }

   /** Ground that is there and will still be there in a moment. */
   boolean safe(double x, double z) {
      int leaf = GateC5Town.leaf(x, z);
      return leaf < 0 || this.state[leaf] == WHOLE;
   }

   /** Every leaf is whole. */
   boolean whole() {
      for (int s : this.state) {
         if (s != WHOLE) {
            return false;
         }
      }
      return true;
   }

   /** The leaf the bridge comes to. */
   private int way() {
      return this.stage.arrangement == 0 ? 4 : 2;
   }

   // ---------------------------------------------------------------- cutting

   /** How many leaves may be down or condemned at once. */
   private int most() {
      return this.stage.lord() instanceof GateLord lord ? Math.min(4, 1 + Math.max(1, lord.phase())) : 2;
   }

   /** How many more may go now. */
   int room() {
      return this.most() - this.busy();
   }

   private int busy() {
      int n = 0;
      for (int s : this.state) {
         n += s == WHOLE ? 0 : 1;
      }
      return n;
   }

   boolean may(int leaf) {
      return leaf >= 0 && leaf != this.way() && this.state[leaf] == WHOLE && this.busy() < this.most();
   }

   /** The leaf to cut under somebody: theirs, or the nearest that may be. -1 for none. */
   int under(ServerPlayer hunter) {
      double at = this.round(hunter.getX(), hunter.getZ());
      int best = -1;
      double near = 1.0E9;
      for (int i = 0; i < 8; i++) {
         double d = Math.abs(net.minecraft.util.Mth.wrapDegrees(at - i * 45));
         if (this.may(i) && d < near) {
            near = d;
            best = i;
         }
      }
      return best;
   }

   private void set(int leaf, int to, int ticks) {
      this.state[leaf] = to;
      this.left[leaf] = ticks;
      this.props[leaf].state(to);
   }

   /** He saws at this leaf's stay. */
   void saw(int leaf) {
      if (this.state[leaf] == WHOLE) {
         this.set(leaf, SAWN, 0);
      }
   }

   /** He was stopped: it holds. */
   void spare(int leaf) {
      if (leaf >= 0 && this.state[leaf] == SAWN) {
         this.set(leaf, WHOLE, 0);
      }
   }

   /** Half through: it will go by itself. */
   void fray(int leaf) {
      if (this.state[leaf] == SAWN) {
         this.set(leaf, FRAYED, FRAYS);
      }
   }

   void fall(int leaf) {
      if (this.state[leaf] == DOWN || this.state[leaf] == HAULED || this.stage.won) {
         return;
      }
      List<Was> were = this.gone.get(leaf);
      were.clear();
      for (GateC5Town.Cell cell : GateC5Town.leafCells(leaf, this.stage.arrangement)) {
         BlockPos at = this.stage.middle.offset(cell.x(), cell.y(), cell.z());
         BlockState now = this.stage.level.getBlockState(at);
         if (now.is(cell.state().getBlock())) {
            were.add(new Was(at, now));
            this.stage.level.setBlock(at, Blocks.AIR.defaultBlockState(), SETTLED);
         }
      }
      for (GateC5Town.Cell cell : GateC5Town.leafCells(leaf, this.stage.arrangement)) {
         // what somebody has built on it goes with it
         for (int y = 0; cell.y() == -1 && y < 5; y++) {
            this.clear(this.stage.middle.offset(cell.x(), y - 1, cell.z()));
         }
      }
      this.set(leaf, DOWN, LIES);
      Vec3 at = this.place(leaf * 45, 11.0, 0), ring = this.place(leaf * 45, 10.0, GateC5Shapes.STAY_Y);
      Fx.shards(this.stage.level, ring.x, ring.y, ring.z, 26, 0.3, 0.5, HEMP);
      Fx.shards(this.stage.level, at.x, at.y, at.z, 40, 3.0, 0.3, 0xA87848);
      this.stage.level.playSound(null, ring.x, ring.y, ring.z, SoundEvents.CROSSBOW_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.5F);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.LADDER_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.5F);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.WOODEN_TRAPDOOR_OPEN, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.5F);
   }

   private void clear(BlockPos at) {
      BlockState now = this.stage.level.getBlockState(at);
      if (!now.isAir() && !now.is(Blocks.LIGHT)) {
         this.stage.level.destroyBlock(at, true);
      }
   }

   private void back(int leaf) {
      for (Was was : this.gone.get(leaf)) {
         this.clear(was.at);
         if (this.stage.level.getBlockState(was.at).isAir()) {
            this.stage.level.setBlock(was.at, was.state, SETTLED);
         }
      }
      this.gone.get(leaf).clear();
      this.set(leaf, WHOLE, 0);
      Vec3 at = this.place(leaf * 45, 11.0, 0);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.WOODEN_TRAPDOOR_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 2.0F, 0.5F);
   }

   /** The fight is over: whatever is down comes up, and nothing falls any more. */
   void mend() {
      this.sweeper = null;
      this.skip = -1;
      this.windlass.state(0);
      for (int i = 0; i < 8; i++) {
         if (this.state[i] == DOWN) {
            this.set(i, HAULED, HAULS);
         } else if (this.state[i] == SAWN || this.state[i] == FRAYED) {
            this.set(i, WHOLE, 0);
         }
      }
   }

   private void pin(int leaf, ServerPlayer hunter) {
      Vec3 at = this.place(leaf * 45, GateC5Shapes.PIN, 1.2);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOD_HIT, net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 0.7F);
      if (this.stage.lord() instanceof GateC5Ropewalker lord && lord.pinned(leaf)) {
         Fx.ring(this.stage.level, at.x, at.y - 0.6, at.z, VIOLET);
         Fx.shards(this.stage.level, at.x, at.y, at.z, 24, 0.3, 0.4, HEMP);
         this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.CROSSBOW_SHOOT, net.minecraft.sounds.SoundSource.PLAYERS, 2.0F, 0.6F);
      }
   }

   // ---------------------------------------------------------------- the skipping rope

   /** Where the skipping rope lies, in degrees from the east toward the south, {@code since} ticks after it was laid out. */
   public static double rope(int state, double since) {
      int way = (state & 2) == 0 ? 1 : -1;
      double t = Math.clamp(since - LAID, 0.0, ROUND * ROUNDS);
      // it is slow at first, so that one sees which way it comes
      double turned = t < 20 ? t * t / 40.0 : t - 10.0;
      return (state >> 2) * 5 + way * turned * 360.0 * ROUNDS / (ROUND * ROUNDS - 10.0);
   }

   /** He lays it out, away from those it is for. */
   void skip(GateC5Ropewalker lord, double from) {
      this.sweeper = lord;
      this.skip = 0;
      this.tripped.clear();
      this.stood.clear();
      this.windlass.state(1 | (this.stage.level.random.nextBoolean() ? 2 : 0) | (int)Math.floorMod(Math.round(from / 5.0), 72L) << 2);
   }

   boolean skipping() {
      return this.skip >= 0;
   }

   void still() {
      if (this.skip >= 0) {
         this.skip = -1;
         this.sweeper = null;
         this.windlass.state(0);
      }
   }

   private void sweep() {
      int state = this.windlass.state();
      double was = rope(state, this.skip), now = rope(state, ++this.skip);
      if (this.skip > LAID && (this.skip - LAID) % 15 == 0) {
         Vec3 at = this.place(now, 9.0, 0.5);
         this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.5F);
      }
      if (now != was && this.sweeper != null) {
         for (ServerPlayer hunter : this.stage.hunters()) {
            double r = this.out(hunter.getX(), hunter.getZ()), y = this.stage.y(hunter.getY()), at = this.round(hunter.getX(), hunter.getZ());
            Double stood = this.stood.put(hunter.getUUID(), at);
            double before = net.minecraft.util.Mth.wrapDegrees((stood == null ? at : stood) - was), after = net.minecraft.util.Mth.wrapDegrees(at - now);
            boolean crossed = Math.abs(before) < 60.0 && Math.abs(after) < 60.0 && (now > was ? before >= 0.0 && after < 0.0 : before <= 0.0 && after > 0.0);
            if (crossed && r > 1.9 && r < 16.8 && y > -0.6 && y < SHIN && this.skip - this.tripped.getOrDefault(hunter.getUUID(), -99) > 25) {
               this.tripped.put(hunter.getUUID(), this.skip);
               this.sweeper.trips(hunter);
            }
         }
      }
      if (this.skip >= LAID + ROUND * ROUNDS) {
         this.still();
      }
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      if (this.skip >= 0) {
         this.sweep();
      }
      for (int i = 0; i < 8; i++) {
         switch (this.state[i]) {
            case SAWN -> this.dust(i, 6);
            case FRAYED -> {
               this.dust(i, 4);
               if (--this.left[i] <= 0) {
                  this.fall(i);
               }
            }
            case DOWN -> {
               if (--this.left[i] <= 0) {
                  this.set(i, HAULED, HAULS);
               }
            }
            case HAULED -> {
               if (this.left[i] % 12 == 0) {
                  Vec3 at = this.place(i * 45, 8.0, 0);
                  this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.LADDER_STEP, net.minecraft.sounds.SoundSource.BLOCKS, 2.0F, 0.5F);
               }
               if (--this.left[i] <= 0) {
                  this.back(i);
               }
            }
            default -> {
            }
         }
      }
   }

   /** Splinters from under the boards, and a rope that sings higher the longer it is sawn. */
   private void dust(int leaf, int every) {
      int t = (int)this.props[leaf].since(0.0F);
      if (t % every == 0) {
         Vec3 at = this.place(leaf * 45 + this.stage.level.random.nextInt(37) - 18, 7.5 + this.stage.level.random.nextDouble() * 8.0, 0.1);
         Fx.shards(this.stage.level, at.x, at.y, at.z, 5, 0.3, 0.1, 0xA87848);
      }
      if (t % 10 == 0) {
         Vec3 at = this.place(leaf * 45, 10.0, 3.0);
         this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_GUITAR.value(), net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, Math.min(2.0F, 0.7F + t * 0.012F));
      }
   }
}
