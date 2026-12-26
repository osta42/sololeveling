package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The hedges of one fight in gate a6: which stand, which sink and which rise. A hedge rises only where every cell can
 * still be reached without that way, never on anybody, and never so that a hunter is left with a single way out. Section
 * 4 of docs/gates/a6-red-thread.md.
 */
final class GateA6Hedges {
   static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
   /** Ticks between two shifts, from what sinks to what rises, that a rise is announced, and for each layer. */
   private static final int EVERY = 720, LATER = 60, WARN = 40, LAYER = 3;
   private static final Map<GateStage, GateA6Hedges> ALL = new WeakHashMap<>();

   /** One hedge on its way up or down. */
   private static final class Move {
      int[] ground;
      /** The hedge's number in the maze, or -1 - its number in the heart. */
      int edge;
      boolean up;
      int t, layer;
   }

   final GateA6Maze maze;
   /** Something about the ways has changed: the thread is laid anew. */
   boolean changed = true;
   /** Which of the heart's four stand. */
   final boolean[] wings = new boolean[4];
   private final GateStage stage;
   private final Random random;
   private final List<Move> moves = new ArrayList<>();
   private final Map<UUID, Integer> high = new HashMap<>();
   private int next = 400;

   private GateA6Hedges(GateStage stage) {
      this.stage = stage;
      this.maze = new GateA6Maze(stage.arrangement);
      this.random = new Random(stage.level.getRandom().nextLong());
   }

   static GateA6Hedges of(GateStage stage) {
      return ALL.computeIfAbsent(stage, GateA6Hedges::new);
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   // ---------------------------------------------------------------- setting them

   /** At once, before anybody is there. */
   void now(int edge, boolean stands) {
      this.maze.open(edge, !stands);
      for (int y = 0; y <= GateA6Place.HIGH; y++) {
         this.layer(GateA6Maze.ground(edge), y, stands);
      }
      this.changed = true;
   }

   private void layer(int[] ground, int y, boolean stands) {
      GateA6Place.layer(ground, y, (at, state) -> this.stage.level.setBlock(this.stage.middle.offset(at), stands ? state : Blocks.AIR.defaultBlockState(), FLAGS));
   }

   private boolean moving(int edge) {
      return this.moves.stream().anyMatch(m -> m.edge == edge);
   }

   /** Lets a hedge of the maze sink. */
   void sink(int edge) {
      if (!this.maze.open(edge) && !this.moving(edge)) {
         this.begin(GateA6Maze.ground(edge), edge, false);
      }
   }

   private void rise(int edge) {
      // from the moment it is announced nobody is sent through it any more
      this.maze.open(edge, false);
      this.changed = true;
      this.begin(GateA6Maze.ground(edge), edge, true);
   }

   /** One of the heart's hedges: up after its warning, or down. */
   void wing(int wing, boolean up) {
      if (this.wings[wing] == up || this.moving(-1 - wing)) {
         return;
      }
      this.wings[wing] = up;
      this.begin(GateA6Place.WINGS[wing], -1 - wing, up);
   }

   private void begin(int[] ground, int edge, boolean up) {
      Move m = new Move();
      m.ground = ground;
      m.edge = edge;
      m.up = up;
      m.layer = up ? 0 : GateA6Place.HIGH;
      this.moves.add(m);
      this.rustle(ground, 1.2F);
   }

   /** The Bull runs through what stands in the heart: it makes way for him at once. */
   boolean parts(double x, double z, double wide) {
      boolean any = false;
      for (int w = 0; w < 4; w++) {
         int[] s = GateA6Place.WINGS[w];
         if (this.wings[w] && x > s[0] - wide && x < s[2] + 1 + wide && z > s[1] - wide && z < s[3] + 1 + wide) {
            int gone = -1 - w;
            this.moves.removeIf(m -> m.edge == gone);
            this.wings[w] = false;
            for (int y = 0; y <= GateA6Place.HIGH; y++) {
               this.layer(s, y, false);
            }
            Vec3 at = this.stage.world((s[0] + s[2]) / 2.0, 3, (s[1] + s[3]) / 2.0);
            this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_LEAVES.defaultBlockState()), at.x, at.y, at.z, 160, (s[2] - s[0]) * .3, 2, (s[3] - s[1]) * .3, .3);
            this.rustle(s, 2);
            any = true;
         }
      }
      return any;
   }

   private void rustle(int[] s, float loud) {
      double x = (s[0] + s[2]) / 2.0, z = (s[1] + s[3]) / 2.0;
      this.stage.sound(SoundEvents.AZALEA_LEAVES_PLACE, x, 2, z, loud * 1.6F, .6F);
      this.stage.sound(SoundEvents.ROOTED_DIRT_BREAK, x, 0, z, loud * 1.4F, .5F);
   }

   private AABB box(int[] s, double wider) {
      Vec3 a = this.stage.world(s[0] - .5 - wider, -1, s[1] - .5 - wider), b = this.stage.world(s[2] + .5 + wider, 9, s[3] + .5 + wider);
      return new AABB(a, b);
   }

   private boolean anybody(int[] ground, double wider) {
      return !this.stage.level.getEntitiesOfClass(LivingEntity.class, this.box(ground, wider), LivingEntity::isAlive).isEmpty();
   }

   // ---------------------------------------------------------------- every tick

   void tick(boolean shifts) {
      GateStage stage = this.stage;
      for (Iterator<Move> it = this.moves.iterator(); it.hasNext();) {
         Move m = it.next();
         if (this.step(m)) {
            it.remove();
         }
      }
      if (shifts && --this.next <= 0) {
         this.next = EVERY;
         this.shift();
      }
      if (stage.age % 4 == 0) {
         this.twigs();
      }
   }

   private boolean step(Move m) {
      m.t++;
      int[] s = m.ground;
      if (!m.up) {
         if (m.t % LAYER == 0) {
            this.layer(s, m.layer, false);
            this.dust(s, 6);
            if (--m.layer < 0) {
               if (m.edge >= 0) {
                  this.maze.open(m.edge, true);
                  this.changed = true;
               }
               return true;
            }
         }
         return false;
      }
      if (m.t <= WARN) {
         if (m.t % 5 == 1) {
            this.edges(s);
         }
         if (m.t % 13 == 0) {
            this.rustle(s, .8F);
         }
         return false;
      }
      if (m.layer == 0 && this.anybody(s, 1.5)) {
         // it waits; but not for ever
         if (m.t % 10 == 0) {
            this.edges(s);
         }
         if (m.t > WARN + 200) {
            this.givenUp(m);
            return true;
         }
         return false;
      }
      if (m.t % LAYER == 0) {
         if (m.layer > 0 && this.anybody(s, .4)) {
            // somebody has stepped in: down with it again
            for (int y = m.layer; y >= 0; y--) {
               this.layer(s, y, false);
            }
            this.givenUp(m);
            return true;
         }
         this.layer(s, m.layer, true);
         this.dust(s, 8);
         return ++m.layer > GateA6Place.HIGH;
      }
      return false;
   }

   private void givenUp(Move m) {
      if (m.edge >= 0) {
         this.maze.open(m.edge, true);
         this.changed = true;
      } else {
         this.wings[-1 - m.edge] = false;
      }
   }

   private void dust(int[] s, int many) {
      Vec3 at = this.stage.world((s[0] + s[2]) / 2.0, .4, (s[1] + s[3]) / 2.0);
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_LEAVES.defaultBlockState()), at.x, at.y, at.z, many * 3, (s[2] - s[0]) * .35 + .3, .3, (s[3] - s[1]) * .35 + .3, .1);
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), at.x, at.y, at.z, many, (s[2] - s[0]) * .35 + .3, .1, (s[3] - s[1]) * .35 + .3, .1);
   }

   /** The yellow line round where one will stand. */
   private void edges(int[] s) {
      double[][] c = {{s[0] - .5, s[1] - .5}, {s[2] + .5, s[1] - .5}, {s[2] + .5, s[3] + .5}, {s[0] - .5, s[3] + .5}};
      for (int i = 0; i < 4; i++) {
         double[] a = c[i], b = c[(i + 1) % 4];
         GateA6Creature.line(this.stage.level, this.stage.world(a[0], .15, a[1]), this.stage.world(b[0], .15, b[1]), GateA6Creature.YELLOW, 1.4F, .7);
      }
   }

   // ---------------------------------------------------------------- a shift

   private double nearest(int edge) {
      int[] s = GateA6Maze.ground(edge);
      double x = (s[0] + s[2]) / 2.0, z = (s[1] + s[3]) / 2.0, best = 999;
      for (ServerPlayer hunter : this.stage.everyone()) {
         best = Math.min(best, Math.hypot(this.stage.x(hunter.getX()) - x, this.stage.z(hunter.getZ()) - z));
      }
      return best;
   }

   private int cell(ServerPlayer hunter) {
      return GateA6Maze.at(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()));
   }

   /** Four or five sink, and later as many rise. Public to the check of the maze's rules. */
   void shift() {
      List<Integer> all = new ArrayList<>();
      for (int e = 0; e < GateA6Maze.CELLS * 2; e++) {
         if (this.maze.moves(e) && !this.moving(e)) {
            all.add(e);
         }
      }
      Collections.shuffle(all, this.random);
      List<Integer> sunk = new ArrayList<>();
      // one that can be seen, the others wherever
      all.stream().filter(e -> !this.maze.open(e)).filter(e -> this.nearest(e) < 24).findFirst().ifPresent(sunk::add);
      for (int e : all) {
         if (sunk.size() < 5 && !this.maze.open(e) && !sunk.contains(e)) {
            sunk.add(e);
         }
      }
      sunk.forEach(this::sink);
      for (ServerPlayer hunter : this.stage.everyone()) {
         hunter.playNotifySound(SoundEvents.AZALEA_LEAVES_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, .8F, .5F);
      }
      this.stage.after(LATER, () -> this.rises(all, sunk));
   }

   private void rises(List<Integer> all, List<Integer> sunk) {
      if (this.stage.won) {
         return;
      }
      int risen = 0;
      for (int e : all) {
         if (risen >= sunk.size()) {
            return;
         }
         if (this.mayRise(e) && !sunk.contains(e) && this.nearest(e) > 6) {
            this.rise(e);
            risen++;
         }
      }
   }

   /** The rules. A hedge that is still sinking counts as shut, one that is announced as well. */
   boolean mayRise(int edge) {
      if (!this.maze.moves(edge) || !this.maze.open(edge) || this.moving(edge) || !this.maze.spare(edge)) {
         return false;
      }
      int a = GateA6Maze.first(edge), b = GateA6Maze.other(edge);
      for (ServerPlayer hunter : this.stage.everyone()) {
         int c = this.cell(hunter);
         if ((c == a || c == b) && this.maze.ways(c) <= 2) {
            return false;
         }
      }
      return true;
   }

   /** Nobody stays on top of a hedge: the twigs give way, and set them down in the lane. */
   private void twigs() {
      for (ServerPlayer hunter : this.stage.everyone()) {
         double x = this.stage.x(hunter.getX()), y = this.stage.y(hunter.getY()), z = this.stage.z(hunter.getZ());
         boolean on = y > 5 && y < 16 && z < 56.8 && hunter.onGround();
         int since = on ? this.high.merge(hunter.getUUID(), 4, Integer::sum) : 0;
         if (!on) {
            this.high.remove(hunter.getUUID());
         } else if (since >= 24) {
            this.high.remove(hunter.getUUID());
            this.setDown(hunter, x, z);
         }
      }
   }

   void setDown(ServerPlayer hunter, double x, double z) {
      int c = GateA6Maze.at(x, z);
      boolean heart = this.maze.part(c) == GateA6Maze.HEART, open = this.maze.open(this.maze.gate()) || this.stage.lord() != null;
      double tx = GateA6Maze.x(c), tz = GateA6Maze.z(c);
      if (heart && open) {
         double r = Math.max(.1, Math.hypot(x, z));
         tx = x / r * 17;
         tz = z / r * 17;
         if (Math.min(Math.abs(tx), Math.abs(tz)) < 3) {
            tx += 4;
            tz += 4;
         }
      } else if (heart) {
         int out = this.maze.arrangement == 0 ? GateA6Maze.first(this.maze.gate()) : GateA6Maze.first(this.maze.gate());
         tx = GateA6Maze.x(out);
         tz = GateA6Maze.z(out);
      }
      Vec3 at = this.stage.world(tx, .1, tz);
      hunter.fallDistance = 0;
      hunter.setDeltaMovement(Vec3.ZERO);
      hunter.teleportTo(this.stage.level, at.x, at.y, at.z, hunter.getYRot(), hunter.getXRot());
      hunter.fallDistance = 0;
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.AZALEA_LEAVES.defaultBlockState()), at.x, at.y + 2, at.z, 60, .6, 1.4, .6, .2);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.AZALEA_LEAVES_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 1.4F, .7F);
   }

   // ---------------------------------------------------------------- seeing and going

   /** Whether something so wide can go straight from one place to another at breast height. */
   boolean clear(double x0, double z0, double x1, double z1, double wide) {
      double dx = x1 - x0, dz = z1 - z0, l = Math.hypot(dx, dz);
      if (l < .1) {
         return true;
      }
      dx /= l;
      dz /= l;
      for (double t = 0; t <= l; t += .7) {
         for (int side = -1; side <= 1; side++) {
            if (this.solid(x0 + dx * t - dz * wide * side, z0 + dz * t + dx * wide * side)) {
               return false;
            }
            if (wide <= 0) {
               break;
            }
         }
      }
      return true;
   }

   boolean solid(double x, double z) {
      BlockPos at = this.stage.middle.offset((int)Math.round(x), 2, (int)Math.round(z));
      return GateA6Place.isHedge(this.stage.level.getBlockState(at).getBlock());
   }

   /** Where one stands in the middle of a cell. The heart has eight sides: its corner cells are half hedge, and their free part is nearer in. */
   static double[] mid(int cell) {
      double x = GateA6Maze.x(cell), z = GateA6Maze.z(cell);
      return GateA6Maze.corner(cell) ? new double[]{x * .7, z * .7} : new double[]{x, z};
   }

   /** Where to go now to get from one place to another: straight there if one can, else to the next cell of the way. */
   double[] towards(double x, double z, double tx, double tz, double wide) {
      if (this.clear(x, z, tx, tz, wide)) {
         return new double[]{tx, tz};
      }
      List<Integer> way = this.maze.way(GateA6Maze.at(x, z), GateA6Maze.at(tx, tz));
      if (way.isEmpty()) {
         return mid(GateA6Maze.at(x, z));
      }
      // the farthest of the next ones that is in plain sight; its own cell's middle always is
      for (int k = Math.min(3, way.size() - 1); k > 0; k--) {
         double cx = mid(way.get(k))[0], cz = mid(way.get(k))[1];
         if (this.clear(x, z, cx, cz, wide)) {
            return new double[]{cx, cz};
         }
      }
      double cx = mid(way.get(0))[0], cz = mid(way.get(0))[1];
      if (Math.hypot(cx - x, cz - z) < .8 && way.size() > 1) {
         return mid(way.get(1));
      }
      return new double[]{cx, cz};
   }

   // ---------------------------------------------------------------- the end of it

   /** How far out the hedges have begun to sink, so many ticks into the ending. */
   static double sunk(int t) {
      return t < 60 ? -20 : (t - 60) * .52;
   }

   static final int LAST = 330;

   void ending(int t) {
      this.moves.clear();
      if (t < 60 || t > LAST) {
         return;
      }
      GateStage stage = this.stage;
      double now = sunk(t), was = sunk(t - 1);
      int far = (int)Math.min(94, now + 2);
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int x = Math.max(-66, -far); x <= Math.min(66, far); x++) {
         for (int z = Math.max(-66, -far); z <= Math.min(56, far); z++) {
            double d = Math.hypot(x, z) + 1.6 * HallMath.hash(x, z, 71);
            // the crown first, the foot fifteen blocks later
            for (int y = 13; y >= 0; y--) {
               double at = d + (13 - y) * 1.2;
               if (at > now || at <= was) {
                  continue;
               }
               pos.setWithOffset(stage.middle, x, y, z);
               Block block = stage.level.getBlockState(pos).getBlock();
               if (GateA6Place.isHedge(block) || block == Blocks.SPRUCE_LOG || block == Blocks.BARRIER) {
                  stage.level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
                  if (y == 2 && stage.level.random.nextInt(5) == 0) {
                     stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_LEAVES.defaultBlockState()), pos.getX() + .5, pos.getY(), pos.getZ() + .5, 5, .5, .5, .5, .05);
                  }
               }
               if (y == 0) {
                  // and it was a meadow all along
                  pos.setWithOffset(stage.middle, x, -1, z);
                  stage.level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), FLAGS);
                  pos.setWithOffset(stage.middle, x, 0, z);
                  double h = HallMath.hash(x, z, 73);
                  if (h > .62 && Math.hypot(x, z - 8) > 2 && stage.level.getBlockState(pos).isAir()) {
                     Block grown = h > .975 ? Blocks.CORNFLOWER : h > .945 ? Blocks.OXEYE_DAISY : h > .925 ? Blocks.AZURE_BLUET : Blocks.SHORT_GRASS;
                     stage.level.setBlock(pos, grown.defaultBlockState(), FLAGS);
                  }
               }
            }
         }
      }
      if (t % 14 == 0) {
         double a = this.random.nextDouble() * Math.PI * 2, r = Math.min(60, now);
         stage.sound(SoundEvents.AZALEA_LEAVES_BREAK, Math.cos(a) * r, 1, Math.sin(a) * r, 2.4F, .5F);
         stage.sound(SoundEvents.ROOTED_DIRT_BREAK, -Math.cos(a) * r, 0, -Math.sin(a) * r, 2, .5F);
      }
   }
}
