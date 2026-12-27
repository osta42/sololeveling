package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What is drawn on one stage: the lines of the Blot, wet and then dry, and at the end the colour. */
final class GateE7Ink {
   /** What a piece of a line does, as its art sees it. */
   static final int WET = 0, DRY = 1, FALLS = 2, FLAKES = 3;
   /** Ticks a line is wet, and stands dry after that; how many may stand; how wide a piece is. */
   static final int DRIES = 100, STANDS = 440, MOST = 3;
   static final double PIECE = 1.02;

   static final class Line {
      final List<FloorProp> parts = new ArrayList<>();
      final List<BlockPos> cells = new ArrayList<>();
      final List<BlockPos> laid = new ArrayList<>();
      int age, blows;
      boolean dry;
   }

   private record Change(int at, BlockPos pos, BlockState state) {
   }

   final GateStage stage;
   final List<Line> lines = new ArrayList<>();
   FloorProp hall, child;
   final boolean[] woken = new boolean[4];
   private boolean told;
   private CompletableFuture<List<Change>> colour;
   private int next;

   GateE7Ink(GateStage stage) {
      this.stage = stage;
   }

   // ---------------------------------------------------------------- sounds and splashes of ink

   void splash(double x, double y, double z, int count, double spread) {
      this.stage.level.sendParticles(ParticleTypes.SQUID_INK, x, y, z, count, spread, spread * 0.6, spread, 0.04);
   }

   /** A blow on dry ink: a tick, a scratch of white, and the first time a word about it. */
   void clink(double x, double y, double z) {
      this.stage.level.playSound(null, x, y, z, SoundEvents.CALCITE_HIT, SoundSource.HOSTILE, 1.4F, 1.7F);
      this.stage.level.playSound(null, x, y, z, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.HOSTILE, 0.5F, 1.8F);
      this.stage.level.sendParticles(ParticleTypes.WHITE_ASH, x, y, z, 14, 0.3, 0.3, 0.3, 0.0);
      if (!this.told) {
         this.told = true;
         this.stage.say("dry");
      }
   }

   // ---------------------------------------------------------------- pools

   /** The pool nearest to this place of the stage's own. */
   double[] pool(double x, double z) {
      double[] best = null;
      for (double[] p : GateE7Place.POOLS[this.stage.arrangement]) {
         if (best == null || Math.hypot(x - p[0], z - p[1]) < Math.hypot(x - best[0], z - best[1])) {
            best = p;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- lines

   /** Draws a line: pieces of a round about this middle, the one in the middle at this angle. Places are the stage's own. */
   boolean draw(double cx, double cz, double angle, double radius, int pieces) {
      while (this.lines.size() >= MOST) {
         this.drop(this.lines.get(0));
      }
      Line line = new Line();
      double step = PIECE / radius;
      for (int i = 0; i < pieces; i++) {
         double a = angle + (i - (pieces - 1) / 2.0) * step, x = cx + Math.cos(a) * radius, z = cz + Math.sin(a) * radius;
         if (Math.hypot(x, z - GateE7Place.MIDDLE) > GateE7Place.GROUND + 0.4 || !GateE7Place.free(x, z, this.stage.arrangement)) {
            continue;
         }
         // it is drawn along the round: its flat side looks at the middle
         line.parts.add(this.stage.prop("line", x, GateE7Place.TOP, z, (float)Math.toDegrees(a) - 90.0F, WET, 1.7F, 2.5F, (part, hunter) -> this.struck(line, part)));
         for (double t = -0.5; t <= 0.51; t += 0.5) {
            BlockPos cell = this.stage.middle.offset((int)Math.floor(cx + Math.cos(a + t * step) * radius + 0.5), GateE7Place.TOP, (int)Math.floor(cz + Math.sin(a + t * step) * radius + 0.5));
            if (!line.cells.contains(cell)) {
               line.cells.add(cell);
            }
         }
      }
      if (line.parts.isEmpty()) {
         return false;
      }
      this.lines.add(line);
      this.stage.sound(SoundEvents.INK_SAC_USE, cx, GateE7Place.TOP, cz, 2.0F, 0.6F);
      this.stage.sound(SoundEvents.SLIME_BLOCK_PLACE, cx, GateE7Place.TOP, cz, 2.0F, 0.6F);
      return true;
   }

   private void struck(Line line, FloorProp part) {
      if (!this.lines.contains(line)) {
         return;
      }
      if (line.dry) {
         this.clink(part.getX(), part.getY() + 1.3, part.getZ());
         return;
      }
      this.stage.level.playSound(null, part.getX(), part.getY() + 1, part.getZ(), SoundEvents.SLIME_BLOCK_BREAK, SoundSource.HOSTILE, 1.4F, 0.8F);
      this.splash(part.getX(), part.getY() + 1.3, part.getZ(), 14, 0.35);
      if (++line.blows >= 2) {
         this.wash(line);
      }
   }

   private void end(Line line, int state, int lasts) {
      this.lines.remove(line);
      this.open(line);
      for (FloorProp part : line.parts) {
         part.state(state);
         part.touchable(0.0F, 0.0F, null);
         part.passing(lasts);
      }
   }

   private void open(Line line) {
      for (BlockPos pos : line.laid) {
         if (this.stage.level.getBlockState(pos).is(Blocks.BARRIER)) {
            this.stage.level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
         }
      }
      line.laid.clear();
   }

   /** Cut, or washed away: it falls as ink. */
   void wash(Line line) {
      for (FloorProp part : line.parts) {
         this.splash(part.getX(), part.getY() + 0.8, part.getZ(), 10, 0.4);
      }
      Vec3 at = line.parts.get(line.parts.size() / 2).position();
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH, SoundSource.HOSTILE, 1.4F, 0.7F);
      this.end(line, FALLS, 26);
   }

   /** Old and dry: it flakes off. */
   void drop(Line line) {
      if (!line.dry) {
         this.wash(line);
         return;
      }
      Vec3 at = line.parts.get(line.parts.size() / 2).position();
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.CALCITE_BREAK, SoundSource.HOSTILE, 1.6F, 0.8F);
      this.end(line, FLAKES, 34);
   }

   void dropAll() {
      for (Line line : List.copyOf(this.lines)) {
         this.drop(line);
      }
   }

   boolean anyDry() {
      return this.lines.stream().anyMatch(l -> l.dry);
   }

   /** The line with a piece this near to a place in the world, or null. */
   Line near(double x, double z, double reach) {
      for (Line line : this.lines) {
         for (FloorProp part : line.parts) {
            if (Math.hypot(part.getX() - x, part.getZ() - z) < reach) {
               return line;
            }
         }
      }
      return null;
   }

   /** Whether a dry line stands between two places in the world. */
   boolean shields(double ax, double az, double bx, double bz) {
      double dx = bx - ax, dz = bz - az, far = Math.max(0.01, Math.hypot(dx, dz));
      for (Line line : this.lines) {
         if (!line.dry) {
            continue;
         }
         for (FloorProp part : line.parts) {
            double px = part.getX() - ax, pz = part.getZ() - az, along = (px * dx + pz * dz) / far, off = Math.abs(px * dz - pz * dx) / far;
            if (along > 0.3 && along < far && off < 0.8) {
               return true;
            }
         }
      }
      return false;
   }

   void tick(boolean quick) {
      int dries = quick ? 60 : DRIES;
      for (Line line : List.copyOf(this.lines)) {
         line.age++;
         if (line.age >= 6 && line.age % 4 == 0) {
            this.lay(line);
         }
         if (!line.dry && line.age >= dries) {
            line.dry = true;
            for (FloorProp part : line.parts) {
               part.state(DRY);
            }
            Vec3 at = line.parts.get(line.parts.size() / 2).position();
            this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.CALCITE_PLACE, SoundSource.HOSTILE, 2.0F, 0.7F);
         } else if (line.age >= dries + STANDS) {
            this.drop(line);
         }
      }
   }

   /** Makes it a wall, piece by piece: never where somebody stands. */
   private void lay(Line line) {
      for (BlockPos cell : line.cells) {
         if (line.laid.contains(cell) || !this.stage.level.getEntitiesOfClass(LivingEntity.class, new AABB(cell).expandTowards(0.0, 2.0, 0.0)).isEmpty()) {
            continue;
         }
         for (int y = 0; y < 3; y++) {
            BlockPos pos = cell.above(y);
            if (this.stage.level.getBlockState(pos).isAir()) {
               this.stage.level.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 2);
               line.laid.add(pos);
            }
         }
      }
   }

   void forget() {
      for (Line line : this.lines) {
         this.open(line);
      }
      this.lines.clear();
   }

   // ---------------------------------------------------------------- the colour

   /** Works out what changes, on another thread, long before it is wanted. */
   void mix() {
      if (this.colour == null) {
         int arrangement = this.stage.arrangement;
         this.colour = CompletableFuture.supplyAsync(() -> changes(arrangement));
      }
   }

   private static List<Change> changes(int arrangement) {
      FloorCanvas paper = new FloorCanvas(), done = new FloorCanvas();
      GateE7Place.build(paper, arrangement, false);
      GateE7Place.build(done, arrangement, true);
      java.util.Set<Long> all = new java.util.HashSet<>(paper.blocks.keySet());
      all.addAll(done.blocks.keySet());
      List<Change> changes = new ArrayList<>();
      for (long key : all) {
         int x = BlockPos.getX(key), y = BlockPos.getY(key), z = BlockPos.getZ(key);
         BlockState was = paper.exact(x, y, z), now = done.exact(x, y, z);
         if (was == now || paper.blocks.get(key) == Sculpt.WALL) {
            continue;
         }
         changes.add(new Change(GateE7.when(x, z) + (int)(9 * Sculpt.hash(x, 3, z)), new BlockPos(x, y, z), now == null ? Blocks.AIR.defaultBlockState() : now));
      }
      changes.sort(java.util.Comparator.comparingInt(Change::at).thenComparingInt(c -> c.pos().getY()));
      return changes;
   }

   /** One tick of the colour running in. */
   void run(int t) {
      this.mix();
      if (!this.colour.isDone() && t < GateE7.COLOURED) {
         return;
      }
      List<Change> all = this.colour.join();
      for (int i = 0; i < 1600 && this.next < all.size() && all.get(this.next).at() <= t; i++, this.next++) {
         Change one = all.get(this.next);
         this.stage.level.setBlock(this.stage.middle.offset(one.pos()), one.state(), 2 | 16);
      }
   }

   /** Everyone who stands on the floor where a wave passes, from this place in the world, between these two distances. */
   List<ServerPlayer> caught(double x, double z, double from, double to) {
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer player : this.stage.hunters()) {
         double far = Math.hypot(player.getX() - x, player.getZ() - z), up = this.stage.y(player.getY()) - GateE7Place.TOP;
         if (far > from && far <= to && up < 0.75 && up > -1.6 && !this.shields(x, z, player.getX(), player.getZ())) {
            all.add(player);
         }
      }
      return all;
   }
}
