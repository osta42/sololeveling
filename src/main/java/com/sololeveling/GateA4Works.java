package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What the tower itself does in one fight in gate a4: every piece that goes or comes, every block that changes, the
 * gusts that clear a piece before it goes, the wind, and the land at the end. Section 4 of docs/gates/a4-long-fall.md.
 *
 * <p>A piece never moves as blocks. Its body, one entity that draws the very same blocks, appears over them; then the
 * blocks go, at most {@link #RATE} a tick; then the body sails off. The other way round when one comes.
 */
final class GateA4Works {
   static final int BLUE = 0x6FD0FF, ORANGE = 0xFF7A2A, WHITE = 0xF4F8FF;
   /** What the entity "piece" does; its state is this times 100 and the number of the piece. */
   static final int OVER = 0, GOES = 1, COMES = 2, DROPS = 3;
   /** What the entity "lines" shows; its state is this times 100 and the number of the piece. */
   static final int HATCH = 0, OUTLINE = 1;
   private static final int RATE = 130, HURRY = 230, SAIL = 50;
   private static final int SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final Map<GateStage, GateA4Works> ALL = new WeakHashMap<>();

   private record Change(int x, int y, int z, BlockState to, Runnable then) {
   }

   /** A column that stands on the floor. */
   static final class Column {
      final int x, z;
      boolean stands, gone;

      Column(int x, int z) {
         this.x = x;
         this.z = z;
      }
   }

   private final ArrayDeque<Change> queue = new ArrayDeque<>();
   /** What lies in the place of each sector: a kind of {@link GateA4Pieces}, or -1 for nothing. */
   final int[] kind = new int[6];
   /** This sector is on its way, out or in, until this tick. */
   private final int[] busy = new int[6];
   /** Until this tick nobody may stand on this sector. */
   private final int[] swept = new int[6];
   /** Goes up with every new phase: what was planned before it does not happen after it. */
   int era;
   private boolean hurry;
   final List<Column> columns = new ArrayList<>();
   final List<FloorProp> bodies = new ArrayList<>();
   FloorProp hall;
   private boolean flightsIn = true;
   private int landing = -1;
   private List<BlockPos> meadow;

   static GateA4Works of(GateStage stage) {
      return ALL.computeIfAbsent(stage, s -> new GateA4Works());
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   // ---------------------------------------------------------------- the clock

   void begin(GateStage stage) {
      this.hall = stage.prop("hall", 0, 0, 0, 0, 255);
      stage.mood(GateA4Air.MORNING);
   }

   void tick(GateStage stage) {
      int left = this.hurry ? HURRY : RATE;
      while (left > 0 && !this.queue.isEmpty()) {
         Change c = this.queue.poll();
         if (c.then != null) {
            c.then.run();
         } else if (this.change(stage, c.x, c.y, c.z, c.to)) {
            left--;
         }
      }
      if (this.queue.isEmpty()) {
         this.hurry = false;
      }
      this.bodies.removeIf(FloorProp::isRemoved);
      if (!stage.won) {
         this.sweeps(stage);
      } else if (this.landing >= 0) {
         this.lay(stage);
      }
      this.wind(stage);
   }

   private boolean change(GateStage stage, int x, int y, int z, BlockState to) {
      BlockPos pos = stage.middle.offset(x, y, z);
      BlockState is = stage.level.getBlockState(pos);
      if (is == to || to.isAir() && (is.isAir() || is.is(Blocks.LIGHT))) {
         return false;
      }
      stage.level.setBlock(pos, to, SET);
      return true;
   }

   /** The wind of the fall: always there, low, so that its end is heard. And one is a little lighter in it. */
   private void wind(GateStage stage) {
      if (stage.won) {
         return;
      }
      if (stage.age % 40 == 1) {
         for (ServerPlayer hunter : stage.everyone()) {
            hunter.addEffect(new MobEffectInstance(MobEffects.JUMP, 70, 0, true, false, false));
         }
      }
      if (stage.age % 180 == 1) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.ELYTRA_FLYING, SoundSource.AMBIENT, stage.mood() == GateA4Air.STORM ? 0.17F : 0.10F, 0.6F);
         }
      }
      float bank = GateA4Air.bank(stage.mood(), stage.level.getGameTime() % 1100L);
      if (bank == 0) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.BREEZE_IDLE_AIR, SoundSource.AMBIENT, 0.7F, 0.5F);
         }
      }
      if (stage.mood() == GateA4Air.STORM && stage.level.random.nextInt(170) == 0) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.AMBIENT, 0.8F, 0.6F + stage.level.random.nextFloat() * 0.3F);
         }
      }
   }

   // ---------------------------------------------------------------- what stands where

   /** Whether this sector lies still, in whatever kind. */
   boolean still(int sector) {
      return this.kind[sector] >= 0 && this.busy[sector] == 0;
   }

   boolean empty(int sector) {
      return this.kind[sector] < 0 && this.busy[sector] == 0;
   }

   int lying() {
      return (int)java.util.stream.IntStream.range(0, 6).filter(this::still).count();
   }

   /** Something is still being moved. */
   boolean busy() {
      return !this.queue.isEmpty();
   }

   /** Where feet stand here now, or -99 over a gap. */
   double feet(double x, double z) {
      return Math.hypot(x, z) <= GateA4Pieces.CORE ? 0 : GateA4Pieces.feet(this.kind[GateA4Pieces.sector(x, z)], Math.round(x), Math.round(z));
   }

   private static boolean on(GateStage stage, int sector, LivingEntity who) {
      double x = stage.x(who.getX()), z = stage.z(who.getZ()), r = Math.hypot(x, z), y = stage.y(who.getY());
      return r > GateA4Pieces.CORE - .3 && r < GateA4Pieces.RIM + 1.2 && y > -14 && y < 14 && GateA4Pieces.sector(x, z) == sector;
   }

   /** Everyone, hunter or creature, on this sector. */
   private static List<LivingEntity> all(GateStage stage, int sector) {
      Vec3 low = stage.world(-29, -14, -29), high = stage.world(29, 14, 29);
      return stage.level.getEntitiesOfClass(LivingEntity.class, new AABB(low, high), e -> e.isAlive() && !(e instanceof GateLord) && (e instanceof Mob || e instanceof ServerPlayer p && !p.isSpectator())
         && on(stage, sector, e));
   }

   // ---------------------------------------------------------------- the gust

   /** Throws them back to the core, no harm in it. */
   static void gust(GateStage stage, LivingEntity who, double r) {
      double x = stage.x(who.getX()), z = stage.z(who.getZ()), a = Math.atan2(z, x);
      Fight.fling(who, stage.world(Math.cos(a) * r, 0, Math.sin(a) * r), 0.85);
      stage.level.sendParticles(ParticleTypes.CLOUD, who.getX(), who.getY(), who.getZ(), 10, 0.4, 0.1, 0.4, 0.08);
   }

   /** Sets them down on the core at once. */
   static void carry(GateStage stage, LivingEntity who, double r) {
      double x = stage.x(who.getX()), z = stage.z(who.getZ()), a = Math.atan2(z, x);
      Vec3 at = stage.world(Math.cos(a) * r, 0.05, Math.sin(a) * r);
      if (who instanceof ServerPlayer player) {
         player.teleportTo(stage.level, at.x, at.y, at.z, player.getYRot(), player.getXRot());
      } else {
         who.teleportTo(at.x, at.y, at.z);
      }
      who.setDeltaMovement(Vec3.ZERO);
      who.fallDistance = 0;
   }

   private void sweeps(GateStage stage) {
      for (int s = 0; s < 6; s++) {
         if (this.swept[s] == 0) {
            continue;
         }
         int left = this.swept[s] - stage.age;
         if (left < 0) {
            this.swept[s] = 0;
            continue;
         }
         if (left % 4 == 0) {
            for (LivingEntity who : all(stage, s)) {
               if (left <= 6) {
                  carry(stage, who, 9);
               } else if (who.onGround() || who.getDeltaMovement().horizontalDistanceSqr() < .02) {
                  gust(stage, who, 8.5);
               }
            }
         }
         if (left % 2 == 0) {
            double[] at = GateA4Pieces.middle(s, 14 + stage.level.random.nextDouble() * 12);
            Vec3 p = stage.world(at[0], 0.2, at[1]);
            stage.level.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 5, 3, 0.1, 3, 0.02);
         }
      }
   }

   // ---------------------------------------------------------------- pieces that go

   private FloorProp body(GateStage stage, int piece, int does, double x, double z) {
      FloorProp body = stage.prop("piece", x, 0, z, 0, does * 100 + piece);
      this.bodies.add(body);
      return body;
   }

   private void takeSector(GateStage stage, int sector) {
      List<int[]> found = new ArrayList<>();
      for (int x = -28; x <= 28; x++) {
         for (int z = -28; z <= 28; z++) {
            double r = Math.hypot(x, z);
            if (r > GateA4Pieces.CORE && r <= GateA4Pieces.RIM && GateA4Pieces.sector(x + .001, z + .001) == sector) {
               for (int y = -13; y <= 13; y++) {
                  if (!stage.level.getBlockState(stage.middle.offset(x, y, z)).isAir()) {
                     found.add(new int[]{x, y, z});
                  }
               }
            }
         }
      }
      found.sort((a, b) -> Double.compare(Math.hypot(b[0], b[2]), Math.hypot(a[0], a[2])));
      for (int[] at : found) {
         this.queue.add(new Change(at[0], at[1], at[2], AIR, null));
      }
      this.columns.removeIf(c -> Math.hypot(c.x, c.z) > GateA4Pieces.CORE && GateA4Pieces.sector(c.x, c.z) == sector);
   }

   /** He strikes a sector out: hatched in blue, a gust after {@code warn} ticks, then it goes. {@code back} is the kind that comes for it after {@code rest} ticks, or -1. */
   void strikeOut(GateStage stage, int sector, int warn, int back, int rest) {
      if (!this.still(sector)) {
         return;
      }
      int now = this.era, was = this.kind[sector];
      this.busy[sector] = 1;
      stage.prop("lines", 0, 0, 0, 0, HATCH * 100 + was * 6 + sector).passing(warn + 26);
      double[] m = GateA4Pieces.middle(sector, 20);
      for (int k = 0; k < warn; k += 9) {
         float pitch = 1.3F + (k % 27) * .02F;
         stage.after(1 + k, () -> stage.sound(SoundEvents.CALCITE_PLACE, m[0], 0, m[1], 1.4F, pitch));
      }
      stage.after(warn, () -> {
         if (now != this.era || stage.won) {
            return;
         }
         this.swept[sector] = stage.age + 30;
         stage.sound(SoundEvents.BREEZE_JUMP, m[0], 0, m[1], 2.4F, 0.6F);
      });
      stage.after(warn + 31, () -> {
         if (now != this.era || stage.won) {
            return;
         }
         for (LivingEntity who : all(stage, sector)) {
            carry(stage, who, 9);
         }
         this.kind[sector] = -1;
         FloorProp body = this.body(stage, was * 6 + sector, OVER, 0, 0);
         stage.after(4, () -> {
            if (now != this.era) {
               return;
            }
            this.takeSector(stage, sector);
            this.queue.add(new Change(0, 0, 0, null, () -> {
               this.busy[sector] = 0;
               if (!body.isRemoved()) {
                  body.state(GOES * 100 + was * 6 + sector);
                  body.passing(SAIL + 20);
               }
               stage.sound(SoundEvents.GRINDSTONE_USE, m[0], 0, m[1], 2.0F, 0.5F);
            }));
         });
      });
      if (back >= 0) {
         stage.after(warn + 60 + rest, () -> {
            if (now == this.era && !stage.won) {
               this.dock(stage, sector, back);
            }
         });
      }
   }

   /** A sector of this kind sails in and locks. */
   void dock(GateStage stage, int sector, int as) {
      if (!this.empty(sector)) {
         return;
      }
      int now = this.era, piece = as * 6 + sector;
      this.busy[sector] = 2;
      stage.prop("lines", 0, 0, 0, 0, OUTLINE * 100 + piece).passing(40 + SAIL);
      double[] m = GateA4Pieces.middle(sector, 20);
      stage.sound(SoundEvents.CALCITE_PLACE, m[0], 0, m[1], 1.6F, 0.8F);
      stage.after(40, () -> {
         if (now != this.era || stage.won) {
            return;
         }
         FloorProp body = this.body(stage, piece, COMES, 0, 0);
         stage.sound(SoundEvents.BREEZE_INHALE, m[0], 0, m[1], 2.0F, 0.5F);
         stage.after(SAIL, () -> {
            if (now != this.era) {
               body.discard();
               return;
            }
            stage.sound(SoundEvents.MACE_SMASH_GROUND, m[0], 0, m[1], 2.0F, 0.6F);
            for (LivingEntity who : all(stage, sector)) {
               carry(stage, who, 10);
            }
            this.laySector(piece);
            this.queue.add(new Change(0, 0, 0, null, () -> {
               this.kind[sector] = as;
               this.busy[sector] = 0;
               // nobody is left inside it
               for (LivingEntity who : all(stage, sector)) {
                  double feet = this.feet(stage.x(who.getX()), stage.z(who.getZ()));
                  if (stage.y(who.getY()) < feet - .1) {
                     carry(stage, who, 10);
                  }
               }
               stage.after(12, body::discard);
            }));
         });
      });
   }

   private void laySector(int piece) {
      List<GateA4Pieces.Cell> cells = new ArrayList<>(GateA4Pieces.cells(piece));
      cells.sort((a, b) -> Double.compare(Math.hypot(a.x(), a.z()), Math.hypot(b.x(), b.z())));
      for (GateA4Pieces.Cell c : cells) {
         this.queue.add(new Change(c.x(), c.y(), c.z(), c.state(), null));
      }
   }

   /** Behind the white of a turn: every sector becomes this kind, or nothing (-1), without a body. Forgets all that was under way. */
   void swap(GateStage stage, int... kinds) {
      this.era++;
      for (FloorProp body : this.bodies) {
         body.discard();
      }
      this.bodies.clear();
      this.finish(stage);
      this.hurry = true;
      Arrays.fill(this.swept, 0);
      for (int s = 0; s < 6; s++) {
         int sector = s, to = kinds[s];
         this.busy[s] = 0;
         if (this.kind[s] == to) {
            continue;
         }
         this.busy[s] = 3;
         this.kind[s] = -1;
         this.takeSector(stage, s);
         if (to >= 0) {
            this.laySector(to * 6 + s);
         }
         this.queue.add(new Change(0, 0, 0, null, () -> {
            this.kind[sector] = to;
            this.busy[sector] = 0;
         }));
      }
      this.columns.clear();
      this.clearCore(stage);
   }

   /** Whatever was half done is done at once: only little is ever left, since one piece moves at a time. */
   private void finish(GateStage stage) {
      for (Change c = this.queue.poll(); c != null; c = this.queue.poll()) {
         if (c.then != null) {
            c.then.run();
         } else {
            this.change(stage, c.x, c.y, c.z, c.to);
         }
      }
      for (FloorProp body : this.bodies) {
         body.discard();
      }
   }

   /** Columns and what hunters built on the core go. */
   private void clearCore(GateStage stage) {
      for (int x = -13; x <= 13; x++) {
         for (int z = -13; z <= 13; z++) {
            if (Math.hypot(x, z) <= GateA4Pieces.CORE) {
               for (int y = 0; y <= 9; y++) {
                  BlockState is = stage.level.getBlockState(stage.middle.offset(x, y, z));
                  if (!is.isAir() && (stage.clear != GateRoll.Clear.HOLD || !stone(x, y, z))) {
                     this.queue.add(new Change(x, y, z, AIR, null));
                  }
               }
            }
         }
      }
   }

   static boolean stone(int x, int y, int z) {
      return Math.abs(x) <= 1 && Math.abs(z - GateA4.STONE.getZ()) <= 1 && y <= 2;
   }

   // ---------------------------------------------------------------- the Last Flight

   /** The three flights let go, the nearest to the floor last. */
   void flightsGo(GateStage stage) {
      if (!this.flightsIn) {
         return;
      }
      this.flightsIn = false;
      for (int k = 0; k < 3; k++) {
         int piece = GateA4Pieces.FLIGHT + k;
         stage.after(6 + k * 16, () -> {
            FloorProp body = this.body(stage, piece, OVER, 0, 0);
            stage.after(4, () -> {
               for (GateA4Pieces.Cell c : GateA4Pieces.cells(piece)) {
                  this.queue.add(new Change(c.x(), c.y(), c.z(), AIR, null));
               }
               this.queue.add(new Change(0, 0, 0, null, () -> {
                  body.state(GOES * 100 + piece);
                  body.passing(SAIL + 40);
                  stage.sound(SoundEvents.GRINDSTONE_USE, 0, 0, -45 + (piece - GateA4Pieces.FLIGHT) * 7, 3.0F, 0.5F);
               }));
            });
         });
      }
   }

   /** The way is won: they sail in, one after the other, and lock. */
   void flightsCome(GateStage stage) {
      if (this.flightsIn) {
         return;
      }
      this.flightsIn = true;
      for (int k = 0; k < 3; k++) {
         int piece = GateA4Pieces.FLIGHT + k, z = -45 + k * 7;
         stage.after(1 + k * 25, () -> stage.prop("lines", 0, 0, 0, 0, OUTLINE * 100 + piece).passing(74));
         stage.after(24 + k * 25, () -> {
            FloorProp body = this.body(stage, piece, COMES, 0, 0);
            stage.after(SAIL, () -> {
               for (GateA4Pieces.Cell c : GateA4Pieces.cells(piece)) {
                  this.queue.add(new Change(c.x(), c.y(), c.z(), c.state(), null));
               }
               stage.sound(SoundEvents.MACE_SMASH_GROUND, 0, 0, z, 3.0F, 0.7F);
               this.queue.add(new Change(0, 0, 0, null, () -> stage.after(12, body::discard)));
            });
         });
      }
   }

   boolean flightsLie() {
      return this.flightsIn;
   }

   // ---------------------------------------------------------------- columns

   /** Whether a column could stand here: whole floor under it and nothing near. */
   boolean clear(int x, int z) {
      if (Math.hypot(x, z) > 24) {
         return false;
      }
      for (int[] d : new int[][]{{0, 0}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}}) {
         if (this.feet(x + d[0], z + d[1]) != 0) {
            return false;
         }
         double r = Math.hypot(x + d[0], z + d[1]);
         if (r > GateA4Pieces.CORE && !this.still(GateA4Pieces.sector(x + d[0], z + d[1]))) {
            return false;
         }
      }
      return this.columns.stream().noneMatch(c -> Math.hypot(c.x - x, c.z - z) < 5);
   }

   /** A column falls on this mark after {@code warn} ticks and stands for so long. */
   Column column(GateStage stage, int x, int z, int warn, int stands) {
      Column c = new Column(x, z);
      this.columns.add(c);
      FloorProp body = this.body(stage, GateA4Pieces.COLUMN, DROPS, x, z);
      int now = this.era;
      stage.after(warn, () -> {
         if (now != this.era || c.gone || !this.columns.contains(c)) {
            body.discard();
            return;
         }
         // a hunter under it has been thrown clear by the blow; whoever is still there stands beside it
         for (ServerPlayer hunter : stage.everyone()) {
            double dx = stage.x(hunter.getX()) - x, dz = stage.z(hunter.getZ()) - z;
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2 && Math.abs(stage.y(hunter.getY())) < 7) {
               double l = Math.max(.2, Math.hypot(dx, dz));
               Vec3 to = stage.world(x + dx / l * 2.6, 0.05, z + dz / l * 2.6);
               hunter.teleportTo(stage.level, to.x, to.y, to.z, hunter.getYRot(), hunter.getXRot());
            }
         }
         for (GateA4Pieces.Cell cell : GateA4Pieces.cells(GateA4Pieces.COLUMN)) {
            this.change(stage, x + cell.x(), cell.y(), z + cell.z(), cell.state());
         }
         c.stands = true;
         stage.after(6, body::discard);
      });
      stage.after(warn + stands, () -> {
         if (now == this.era && this.columns.contains(c)) {
            this.fell(stage, c, false);
         }
      });
      return c;
   }

   /** A column goes: up and away, or broken to its stump by a blow. */
   void fell(GateStage stage, Column c, boolean broken) {
      if (c.gone) {
         return;
      }
      c.gone = true;
      this.columns.remove(c);
      int now = this.era;
      if (c.stands) {
         if (!broken) {
            FloorProp body = this.body(stage, GateA4Pieces.COLUMN, OVER, c.x, c.z);
            stage.after(4, () -> {
               body.state(GOES * 100 + GateA4Pieces.COLUMN);
               body.passing(SAIL);
            });
         } else {
            stage.sound(SoundEvents.STONE_BREAK, c.x, 2, c.z, 2.4F, 0.6F);
            Vec3 at = stage.world(c.x, 3, c.z);
            Fx.shards(stage.level, at.x, at.y, at.z, 30, 1.2, .5, WHITE);
         }
         stage.after(broken ? 1 : 4, () -> {
            if (now != this.era) {
               // the piece it stood on has been changed meanwhile, and the column with it
               return;
            }
            for (GateA4Pieces.Cell cell : GateA4Pieces.cells(GateA4Pieces.COLUMN)) {
               this.queue.addFirst(new Change(c.x + cell.x(), cell.y(), c.z + cell.z(), AIR, null));
            }
         });
      }
   }

   /** The column between these two places, or null: cover. */
   Column between(double x0, double z0, double x1, double z1) {
      double dx = x1 - x0, dz = z1 - z0, l = Math.max(.01, dx * dx + dz * dz);
      for (Column c : this.columns) {
         if (c.stands) {
            double t = Math.clamp(((c.x - x0) * dx + (c.z - z0) * dz) / l, 0, 1);
            if (t > .1 && t < .97 && Math.hypot(x0 + dx * t - c.x, z0 + dz * t - c.z) < 1.35) {
               return c;
            }
         }
      }
      return null;
   }

   // ---------------------------------------------------------------- the ground at last

   /** Behind the last white the meadow is laid, from the middle outward. */
   void land(GateStage stage) {
      this.era++;
      this.finish(stage);
      this.bodies.clear();
      this.meadow = GateA4Place.meadow();
      this.landing = 0;
   }

   private void lay(GateStage stage) {
      int left = 190, look = 700;
      while (left > 0 && look-- > 0 && this.landing < this.meadow.size()) {
         BlockPos at = this.meadow.get(this.landing++);
         int x = at.getX(), z = at.getZ(), y = GateA4Place.land(stage.arrangement, x, z), low = y;
         low = Math.min(low, Math.min(Math.min(GateA4Place.land(stage.arrangement, x + 1, z), GateA4Place.land(stage.arrangement, x - 1, z)), Math.min(GateA4Place.land(stage.arrangement, x, z + 1),
            GateA4Place.land(stage.arrangement, x, z - 1))) + 1);
         BlockPos top = stage.middle.offset(x, y, z);
         if (!stage.level.getBlockState(top).isAir()) {
            continue;
         }
         boolean open = stage.level.getBlockState(top.above()).isAir();
         stage.level.setBlock(top, open ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState(), SET);
         left--;
         for (int d = y - 1; d >= Math.max(low, y - 5); d--) {
            if (this.change(stage, x, d, z, Blocks.DIRT.defaultBlockState())) {
               left--;
            }
         }
         double h = Sculpt.hash(x, 91, z);
         if (open && h < .3) {
            Block grows = h < .17 ? Blocks.SHORT_GRASS : h < .2 ? Blocks.FERN : h < .225 ? Blocks.OXEYE_DAISY : h < .25 ? Blocks.CORNFLOWER : h < .27 ? Blocks.POPPY : h < .285 ? Blocks.AZURE_BLUET : Blocks.DANDELION;
            stage.level.setBlock(top.above(), grows.defaultBlockState(), SET);
            left--;
         }
      }
      if (this.landing >= this.meadow.size()) {
         this.landing = -1;
      }
   }

   /** The last of the grass, should the ending be shorter than thought. */
   boolean landed() {
      return this.landing < 0;
   }

   // ---------------------------------------------------------------- the ground far below

   private int shown = -1;

   /** How much of the last fall is left, 1 to 0: the land under the clouds comes nearer with it. */
   void land(float left) {
      int is = Math.round(255 * Math.clamp(left, 0.0F, 1.0F));
      if (is != this.shown && this.hall != null) {
         this.shown = is;
         this.hall.state(is);
      }
   }
}
