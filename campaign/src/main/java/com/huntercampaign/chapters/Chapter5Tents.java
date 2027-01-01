package com.huntercampaign.chapters;

import static com.huntercampaign.chapters.Chapter5Kit.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The nineteen shelters. Cloth is smooth stone's stairs and slabs (the smoothest pale surfaces the game has), flaps are banners,
 * poles and ropes are thin leaning blocks. Every shelter is drawn in its own directions: d goes in from the open end, s to the
 * right as one looks out of it, u up from the ground (1 stands on it).
 */
final class Chapter5Tents {
   enum Kind { RIDGE, SMALL, BELL, LEAN, WING }

   /** Solid, stair, slab, and the flap's banner. */
   private record Cloth(Block full, Block stair, Block slab, Block flap) {
   }

   private static final Cloth SAND = new Cloth(Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.WHITE_WALL_BANNER);
   private static final Cloth PALE = new Cloth(Blocks.SMOOTH_QUARTZ, Blocks.SMOOTH_QUARTZ_STAIRS, Blocks.SMOOTH_QUARTZ_SLAB, Blocks.WHITE_WALL_BANNER);
   private static final Cloth ROSE = new Cloth(Blocks.POLISHED_GRANITE, Blocks.POLISHED_GRANITE_STAIRS, Blocks.POLISHED_GRANITE_SLAB, Blocks.BROWN_WALL_BANNER);
   private static final Cloth GREY = new Cloth(Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE_STAIRS, Blocks.POLISHED_ANDESITE_SLAB, Blocks.LIGHT_GRAY_WALL_BANNER);
   private static final Cloth GREEN = new Cloth(Blocks.WAXED_WEATHERED_CUT_COPPER, Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB, Blocks.GREEN_WALL_BANNER);
   private static final Cloth[] CLOTH = {SAND, PALE, ROSE, SAND, GREY, SAND, GREEN, PALE};
   private static final Block[] BEDS = {Blocks.BROWN_BED, Blocks.GREEN_BED, Blocks.LIGHT_GRAY_BED, Blocks.RED_BED, Blocks.BLUE_BED};
   private static final Block[] RUGS = {Blocks.BROWN_CARPET, Blocks.LIGHT_GRAY_CARPET, Blocks.GREEN_CARPET, Blocks.RED_CARPET};

   /** A thin leaning thing: from, to, how thick, of what; in the place's own numbers. */
   record Pole(Vector3f from, Vector3f to, float thick, Block of) {
   }

   private static final List<Pole> POLES = new ArrayList<>();

   private final Chapter5Kit k;
   private final int i, x, z, y;
   private final Direction front, right;
   private final Cloth cloth;

   /** x, z: the block in the middle of the open end; y: the ground's top block. */
   private Chapter5Tents(Chapter5Kit k, int i, int x, int y, int z, Direction front) {
      this.k = k;
      this.i = i;
      this.x = x;
      this.y = y;
      this.z = z;
      this.front = front;
      this.right = front.getClockWise();
      this.cloth = CLOTH[i % CLOTH.length];
   }

   static void clear() {
      POLES.clear();
   }

   static int deep(Kind kind) {
      return kind == Kind.SMALL ? 5 : kind == Kind.BELL ? 7 : 6;
   }

   static int half(Kind kind) {
      return kind == Kind.RIDGE || kind == Kind.BELL ? 3 : 2;
   }

   static void draw(Chapter5Kit k, int i, Kind kind, int x, int y, int z, Direction front) {
      Chapter5Tents t = new Chapter5Tents(k, i, x, y, z, front);
      switch (kind) {
         case RIDGE -> t.ridge(3, 6);
         case SMALL -> t.ridge(2, 5);
         case BELL -> t.bell();
         case LEAN -> t.lean();
         case WING -> t.wing();
      }
      t.theirs(half(kind), i < 2 ? -1 : 1);
   }

   // ---------------------------------------------------------------- its own directions

   private void put(int d, int u, int s, BlockState b) {
      this.k.set(this.x - this.front.getStepX() * d + this.right.getStepX() * s, this.y + u, this.z - this.front.getStepZ() * d + this.right.getStepZ() * s, b);
   }

   private void put(int d, int u, int s, Block b) {
      this.put(d, u, s, b.defaultBlockState());
   }

   private Direction out(int s) {
      return s > 0 ? this.right : this.right.getOpposite();
   }

   /** v: height over the ground. */
   private Vector3f at(double d, double v, double s) {
      return new Vector3f((float)(this.x + 0.5 - this.front.getStepX() * d + this.right.getStepX() * s), (float)(this.y + 1 + v), (float)(this.z + 0.5 - this.front.getStepZ() * d + this.right.getStepZ() * s));
   }

   private void pole(double d, double v, double s, double d2, double v2, double s2) {
      POLES.add(new Pole(this.at(d, v, s), this.at(d2, v2, s2), 0.14F, Blocks.STRIPPED_SPRUCE_LOG));
   }

   /** From its peg up to the cloth. */
   private void rope(double d, double v, double s, double d2, double s2) {
      POLES.add(new Pole(this.at(d2, 0.02, s2), this.at(d, v, s), 0.045F, Blocks.BROWN_WOOL));
      POLES.add(new Pole(this.at(d2, -0.1, s2), this.at(d2 + (d2 - d) * 0.1, 0.32, s2 + (s2 - s) * 0.1), 0.1F, Blocks.STRIPPED_OAK_LOG));
   }

   /** Now and then another cloth was sewn in. */
   private Cloth sewn(int d, int s) {
      double c = chance(this.i * 31 + Math.floorDiv(d, 2), this.i, Math.floorDiv(s, 2));
      return c > 0.1 ? this.cloth : this.cloth == GREY || this.cloth == ROSE ? SAND : c < 0.05 ? ROSE : GREY;
   }

   private void banner(int d, int u, int s, Direction to) {
      this.put(d, u, s, faced(this.cloth.flap, to));
   }

   private void bed(int d, int s) {
      Direction back = this.front.getOpposite();
      BlockState b = faced(BEDS[(this.i * 3 + s + 5) % BEDS.length], back);
      this.put(d, 1, s, b.setValue(BedBlock.PART, BedPart.FOOT));
      this.put(d + 1, 1, s, b.setValue(BedBlock.PART, BedPart.HEAD));
   }

   private void rugs(int from, int to, int half) {
      for (int d = from; d <= to; d++) {
         for (int s = -half; s <= half; s++) {
            if (chance(this.i, d + 40, s) < 0.8) {
               this.put(d, 1, s, RUGS[(this.i + (Math.floorMod(d + s, 3) == 0 ? 1 : 0)) % RUGS.length]);
            }
         }
      }
   }

   private void box(int d, int s, boolean light) {
      this.put(d, 1, s, this.i % 3 == 0 ? faced(Blocks.CHEST, this.front) : this.i % 3 == 1 ? Blocks.BARREL.defaultBlockState() : Blocks.CRAFTING_TABLE.defaultBlockState());
      if (light) {
         this.put(d, 2, s, Blocks.LANTERN);
      }
   }

   // ---------------------------------------------------------------- the kinds

   /** Two walls of cloth over a ridge that sags between its poles; one flap let down, one tied back, a side rolled up for air. */
   private void ridge(int h, int deep) {
      int roll = this.i % 2 == 0 ? h : -h;
      for (int d = 0; d < deep; d++) {
         for (int s = -h; s <= h; s++) {
            int m = Math.abs(s);
            Cloth c = this.sewn(d, s);
            if (m == 0) {
               boolean held = d == 0 || d == deep - 1;
               this.put(d, held ? h + 1 : h, 0, slab(c.slab, !held));
            } else if (s != roll || d < 1 || d > deep - 3) {
               this.put(d, h + 1 - m, s, stair(c.stair, this.out(s).getOpposite()));
            }
            if (d == deep - 1) {
               for (int u = 1; u < h + 1 - m; u++) {
                  this.put(d, u, s, this.sewn(u + 20, s).full);
               }
            }
         }
      }
      int shut = this.i % 2 == 0 ? -1 : 1;
      for (int m = 1; m < h; m++) {
         this.banner(-1, h + 1 - m, shut * m, this.front);
      }
      if (h == 3) {
         this.banner(-1, 2, -shut * 2, this.front);
      }
      this.rugs(0, deep - 2, 1);
      this.bed(deep - 3, -1);
      if (h == 3) {
         this.bed(deep - 3, 1);
         this.box(deep - 2, 0, true);
         this.put(1, 1, shut * 2, this.i % 4 == 0 ? Blocks.HAY_BLOCK : Blocks.COMPOSTER);
         this.put(0, 3, 0, hanging(Blocks.LANTERN));
      } else {
         this.box(deep - 2, 1, true);
      }
      for (double d : new double[] {-0.8, deep - 0.35}) {
         this.pole(d, -0.1, h + 0.75, d, h + 1.35, -0.55);
         this.pole(d, -0.1, -h - 0.75, d, h + 1.35, 0.55);
      }
      this.pole(-1.15, h + 0.68, 0, deep + 0.05, h + 0.6, 0);
      for (int side : new int[] {-1, 1}) {
         this.rope(0.2, 1.6, side * (h - 1.0), -0.3, side * (h + 1.5));
         this.rope(deep - 1.2, 1.6, side * (h - 1.0), deep - 0.7, side * (h + 1.5));
      }
   }

   /** Round, on one pole. */
   private void bell() {
      for (int a = -3; a <= 3; a++) {
         for (int s = -3; s <= 3; s++) {
            int m = Math.abs(a), n = Math.abs(s), r = Math.max(Math.max(m, n), m + n - 1), d = a + 3;
            if (r > 3) {
               continue;
            }
            Cloth c = this.sewn(d, s);
            if (r == 0) {
               for (int u = 1; u <= 4; u++) {
                  this.put(d, u, 0, Blocks.SPRUCE_FENCE);
               }
               this.put(d, 5, 0, slab(c.slab, false));
               continue;
            }
            Direction in = m >= n ? a < 0 ? this.front.getOpposite() : this.front : this.out(s).getOpposite();
            boolean door = a == -3 && n <= 1;
            if (!door || n == 1) {
               this.put(d, 5 - r, s, stair(c.stair, in));
            }
            if (r == 3 && !door) {
               this.put(d, 1, s, c.full);
            }
         }
      }
      this.banner(-1, 2, 1, this.front);
      this.banner(-1, 2, -1, this.front);
      this.rugs(0, 5, 1);
      for (int u = 1; u <= 4; u++) {
         this.put(3, u, 0, Blocks.SPRUCE_FENCE);
      }
      this.bed(3, -2);
      this.bed(3, 2);
      this.box(5, 0, true);
      this.put(1, 1, 2, AIR);
      this.pole(3, 4.4, 0, 3, 6.3, 0);
      POLES.add(new Pole(this.at(3, 6.05, 0.05), this.at(3, 5.95, 1.1), 0.3F, this.i % 2 == 0 ? Blocks.RED_TERRACOTTA : Blocks.LIGHT_BLUE_TERRACOTTA));
      for (int n = 1; n < 8; n++) { // not before the door
         double w = Math.PI * 2 * n / 8 + Math.PI;
         this.rope(3 + Math.cos(w) * 3.1, 2.0, Math.sin(w) * 3.1, 3 + Math.cos(w) * 4.9, Math.sin(w) * 4.9);
      }
   }

   /** The cart that did not go any farther, and a cloth from its rail to two poles. */
   private void lean() {
      int[] half = {5, 4, 4, 5, 6}; // the cloth's height, in half blocks: it hangs through
      for (int d = 0; d < 5; d++) {
         for (int s = -2; s <= 2; s++) {
            int v = half[d] - (d == 0 && s == 0 ? 1 : 0);
            this.put(d, v / 2 + 1, s, slab(this.sewn(d, s).slab, v % 2 == 1));
         }
      }
      int wind = this.i % 2 == 0 ? -3 : 3;
      for (int d = 0; d < 3; d++) {
         this.banner(d, 3, wind, this.out(wind));
      }
      for (int s = -2; s <= 2; s++) { // the cart
         this.put(4, 1, s, slab(Blocks.SPRUCE_SLAB, true));
         this.put(5, 1, s, slab(Blocks.SPRUCE_SLAB, true));
         this.put(6, 1, s, flap(Blocks.SPRUCE_TRAPDOOR, this.front.getOpposite()));
         this.put(6, 2, s, flap(Blocks.DARK_OAK_TRAPDOOR, this.front.getOpposite()));
      }
      for (int s : new int[] {-3, 3}) {
         this.put(5, 1, s, flap(Blocks.DARK_OAK_TRAPDOOR, this.out(s)));
      }
      this.put(5, 2, -2, Blocks.BARREL);
      this.put(5, 2, -1, Blocks.HAY_BLOCK);
      this.put(5, 2, 1, log(Blocks.BIRCH_LOG, this.right.getAxis()));
      this.put(5, 2, 2, Blocks.COMPOSTER);
      this.put(4, 2, 1, Blocks.LANTERN);
      this.rugs(0, 3, 1);
      this.bed(2, wind > 0 ? 2 : -2);
      this.box(3, wind > 0 ? -2 : 2, false);
      this.pole(-0.4, -0.1, 2.35, -0.4, 3.25, 2.25);
      this.pole(-0.4, -0.1, -2.35, -0.4, 3.35, -2.25);
      this.pole(5, 0.75, 2.4, 5, 0.1, 4.6); // its shafts, let down
      this.pole(4.2, 0.75, 2.4, 4.2, 0.1, 4.6);
      this.rope(-0.4, 2.95, 2.25, -1.9, 3.4);
      this.rope(-0.4, 2.95, -2.25, -1.9, -3.4);
   }

   /** One cloth between poles, its back pegged to the ground. */
   private void wing() {
      for (int d = 0; d < 6; d++) {
         for (int s = -2; s <= 2; s++) {
            int v = Math.max(0, 6 - d - (s == 0 ? 1 : 0));
            this.put(d, v / 2 + 1, s, slab(this.sewn(d, s).slab, v % 2 == 1));
         }
      }
      this.rugs(0, 2, 1);
      this.bed(1, this.i % 2 == 0 ? -2 : 2);
      this.box(2, this.i % 2 == 0 ? 2 : -2, false);
      this.put(0, 1, this.i % 2 == 0 ? 2 : -2, Blocks.LANTERN);
      this.put(3, 1, 0, Blocks.HAY_BLOCK);
      this.pole(-0.4, -0.1, 2.5, -0.35, 3.9, 2.3);
      this.pole(-0.4, -0.1, -2.5, -0.35, 3.8, -2.3);
      this.pole(2.5, -0.1, 2.75, 2.5, 2.6, 2.55);
      this.pole(2.5, -0.1, -2.75, 2.5, 2.6, -2.55);
      for (int side : new int[] {-1, 1}) {
         this.rope(-0.35, 3.5, side * 2.3, -2.2, side * 3.3);
         this.rope(5.4, 0.9, side * 2.0, 6.4, side * 2.7);
      }
   }

   // ---------------------------------------------------------------- something of their own before the door

   private void theirs(int half, int side) {
      int s = half * side;
      Direction back = this.front.getOpposite();
      switch (this.i % 9) {
         case 0 -> {
            this.put(-2, 1, s, stair(Blocks.OAK_STAIRS, back));
            this.put(-2, 1, s - side, Blocks.POTTED_DANDELION);
         }
         case 1 -> { // a line with washing
            this.pole(-2, 0, s + 0.9, -2, 2.1, s + 0.9);
            this.pole(-2, 0, s - 2.1, -2, 2.1, s - 2.1);
            POLES.add(new Pole(this.at(-2, 1.95, s + 0.9), this.at(-2, 1.95, s - 2.1), 0.04F, Blocks.BROWN_WOOL));
            for (int n = 0; n < 4; n++) {
               POLES.add(new Pole(this.at(-2, 1.95 - 0.55 - 0.1 * (n % 2), s + 0.45 - n * 0.7), this.at(-2, 1.97, s + 0.45 - n * 0.7), n % 2 == 0 ? 0.4F : 0.3F, new Block[] {Blocks.WHITE_WOOL, Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.PINK_TERRACOTTA}[n]));
            }
         }
         case 2 -> this.put(-2, 1, s, faced(Blocks.LOOM, this.front));
         case 3 -> {
            this.put(-2, 1, s, Blocks.BARREL);
            this.put(-2, 2, s, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.CANDLES, 3).setValue(BlockStateProperties.LIT, true));
         }
         case 4 -> {
            this.put(-2, 1, s, stair(Blocks.BIRCH_STAIRS, back));
            this.put(-2, 1, s - side, slab(Blocks.BIRCH_SLAB, false));
         }
         case 5 -> this.put(-2, 1, s, faced(Blocks.BEE_NEST, this.front));
         case 6 -> {
            this.put(-2, 1, s, Blocks.POTTED_CORNFLOWER);
            this.put(-2, 1, s - side, Blocks.POTTED_POPPY);
         }
         case 7 -> this.put(-2, 1, s, Blocks.SMITHING_TABLE);
         default -> {
            this.put(-2, 1, s, log(Blocks.BIRCH_LOG, this.right.getAxis()));
            this.put(-2, 1, s - side, log(Blocks.BIRCH_LOG, this.right.getAxis()));
         }
      }
   }

   // ---------------------------------------------------------------- poles and ropes into the world

   /** After the blocks are there. What was there before goes by its tag (Chapter5Place.things). */
   static int poles(ServerLevel level, BlockPos o) {
      for (Pole p : POLES) {
         Vector3f way = new Vector3f(p.to).sub(p.from);
         float long_ = way.length();
         boolean flat = p.thick > 0.2F; // cloth on a line or a pole: wide, and thin as cloth
         Quaternionf turn = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(way).normalize());
         float wide = p.thick, thin = flat ? 0.05F : p.thick;
         Vector3f off = turn.transform(new Vector3f(-thin / 2.0F, 0.0F, -wide / 2.0F));
         CompoundTag tag = new CompoundTag();
         tag.putString("id", EntityType.getKey(EntityType.BLOCK_DISPLAY).toString());
         tag.put("block_state", NbtUtils.writeBlockState(p.of.defaultBlockState()));
         CompoundTag form = new CompoundTag();
         form.put("left_rotation", floats(turn.x, turn.y, turn.z, turn.w));
         form.put("right_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
         form.put("scale", floats(thin, long_, wide));
         form.put("translation", floats(off.x, off.y, off.z));
         tag.put("transformation", form);
         tag.putFloat("view_range", p.thick < 0.06F ? 0.5F : 1.2F);
         ListTag tags = new ListTag();
         tags.add(StringTag.valueOf("c5.thing"));
         tag.put("Tags", tags);
         Entity e = EntityType.loadEntityRecursive(tag, level, made -> {
            made.moveTo(o.getX() + p.from.x, o.getY() + p.from.y, o.getZ() + p.from.z, 0.0F, 0.0F);
            return made;
         });
         if (e != null) {
            level.addFreshEntity(e);
         }
      }
      return POLES.size();
   }

   private static ListTag floats(float... all) {
      ListTag list = new ListTag();
      for (float one : all) {
         list.add(FloatTag.valueOf(one));
      }
      return list;
   }
}
