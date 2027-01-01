package com.huntercampaign.chapters;

import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The three tents of the grey coats, kin to the shelters of chapter 5: pale cloth of stairs and slabs over a ridge that sags,
 * flaps of grey banner, thin leaning poles, ropes and pegs. d goes in from the open end, s to the right as one looks out, u up.
 */
final class Chapter2Tents {
   private static final Block FULL = Blocks.SMOOTH_QUARTZ, STAIR = Blocks.SMOOTH_QUARTZ_STAIRS, SLAB = Blocks.SMOOTH_QUARTZ_SLAB;
   private static final String TAG = "c2.tent";

   private record Pole(Vector3f from, Vector3f to, float thick, Block of) {
   }

   /** Null: only the poles are wanted. */
   private final Chapter2Kit k;
   private final List<Pole> poles;
   private final int x, z;
   private final Direction front, right;

   private Chapter2Tents(Chapter2Kit k, List<Pole> poles, int x, int z, Direction front) {
      this.k = k;
      this.poles = poles;
      this.x = x;
      this.z = z;
      this.front = front;
      this.right = front.getClockWise();
   }

   /** All three round the fire at cx, cz, on ground of height 0. */
   static void draw(Chapter2Kit k, int cx, int cz) {
      all(k, new ArrayList<>(), cx, cz);
   }

   private static List<Pole> all(Chapter2Kit k, List<Pole> poles, int cx, int cz) {
      new Chapter2Tents(k, poles, cx - 5, cz + 4, Direction.EAST).ridge();
      new Chapter2Tents(k, poles, cx, cz + 6, Direction.NORTH).bell();
      new Chapter2Tents(k, poles, cx + 6, cz + 4, Direction.WEST).wing();
      return poles;
   }

   // ---------------------------------------------------------------- its own directions

   private void put(int d, int u, int s, BlockState b) {
      if (this.k != null) {
         int px = this.x - this.front.getStepX() * d + this.right.getStepX() * s, pz = this.z - this.front.getStepZ() * d + this.right.getStepZ() * s;
         this.k.set(px, u, pz, b);
         this.k.keep(px, pz);
      }
   }

   private void put(int d, int u, int s, Block b) {
      this.put(d, u, s, b.defaultBlockState());
   }

   private Direction out(int s) {
      return s > 0 ? this.right : this.right.getOpposite();
   }

   private Vector3f at(double d, double v, double s) {
      return new Vector3f((float)(this.x + 0.5 - this.front.getStepX() * d + this.right.getStepX() * s), (float)(1.0 + v), (float)(this.z + 0.5 - this.front.getStepZ() * d + this.right.getStepZ() * s));
   }

   private void pole(double d, double v, double s, double d2, double v2, double s2) {
      this.poles.add(new Pole(this.at(d, v, s), this.at(d2, v2, s2), 0.14F, Blocks.STRIPPED_SPRUCE_LOG));
   }

   /** From its peg up to the cloth. */
   private void rope(double d, double v, double s, double d2, double s2) {
      this.poles.add(new Pole(this.at(d2, 0.02, s2), this.at(d, v, s), 0.045F, Blocks.BROWN_WOOL));
      this.poles.add(new Pole(this.at(d2, -0.1, s2), this.at(d2 + (d2 - d) * 0.1, 0.32, s2 + (s2 - s) * 0.1), 0.1F, Blocks.STRIPPED_OAK_LOG));
   }

   private void flap(int d, int u, int s, Direction to) {
      this.put(d, u, s, Blocks.LIGHT_GRAY_WALL_BANNER.defaultBlockState().setValue(WallBannerBlock.FACING, to));
   }

   private void bed(int d, int s, Block b) {
      BlockState bed = b.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, this.front.getOpposite());
      this.put(d, 1, s, bed.setValue(BedBlock.PART, BedPart.FOOT));
      this.put(d + 1, 1, s, bed.setValue(BedBlock.PART, BedPart.HEAD));
   }

   private void floor(int from, int to, int half) {
      for (int d = from; d <= to; d++) {
         for (int s = -half; s <= half; s++) {
            this.put(d, 0, s, Blocks.COARSE_DIRT);
            if (Chapter2Kit.chance(this.x + d, 40, this.z + s) < 0.8) {
               this.put(d, 1, s, Math.floorMod(d + s, 3) == 0 ? Blocks.LIGHT_GRAY_CARPET : Blocks.GRAY_CARPET);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the three

   /** Two walls of cloth; one flap let down, one side rolled up for air. */
   private void ridge() {
      int h = 3, deep = 6;
      for (int d = 0; d < deep; d++) {
         for (int s = -h; s <= h; s++) {
            int m = Math.abs(s);
            if (m == 0) {
               boolean held = d == 0 || d == deep - 1;
               this.put(d, held ? h + 1 : h, 0, Chapter2Kit.slab(SLAB, !held));
            } else if (s != h || d < 1 || d > deep - 3) {
               this.put(d, h + 1 - m, s, Chapter2Kit.stair(STAIR, this.out(s).getOpposite()));
            }
            if (d == deep - 1) {
               for (int u = 1; u < h + 1 - m; u++) {
                  this.put(d, u, s, FULL);
               }
            }
         }
      }
      this.flap(-1, 3, -1, this.front);
      this.flap(-1, 2, -2, this.front);
      this.flap(-1, 2, 2, this.front);
      this.floor(0, deep - 2, 1);
      this.bed(deep - 3, -1, Blocks.GRAY_BED);
      this.bed(deep - 3, 1, Blocks.LIGHT_GRAY_BED);
      this.put(deep - 2, 1, 0, Blocks.BARREL);
      this.put(0, 3, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      for (double d : new double[]{-0.8, deep - 0.35}) {
         this.pole(d, -0.1, h + 0.75, d, h + 1.35, -0.55);
         this.pole(d, -0.1, -h - 0.75, d, h + 1.35, 0.55);
      }
      this.pole(-1.15, h + 0.68, 0, deep + 0.05, h + 0.6, 0);
      for (int side : new int[]{-1, 1}) {
         this.rope(0.2, 1.6, side * (h - 1.0), -0.3, side * (h + 1.5));
         this.rope(deep - 1.2, 1.6, side * (h - 1.0), deep - 0.7, side * (h + 1.5));
      }
   }

   /** Round, on one pole: Greer's own, with a grey pennant. */
   private void bell() {
      for (int a = -3; a <= 3; a++) {
         for (int s = -3; s <= 3; s++) {
            int m = Math.abs(a), n = Math.abs(s), r = Math.max(Math.max(m, n), m + n - 1), d = a + 3;
            if (r > 3) {
               continue;
            }
            if (r == 0) {
               this.put(d, 5, 0, Chapter2Kit.slab(SLAB, false));
               continue;
            }
            boolean door = a == -3 && n <= 1;
            if (!door || n == 1) {
               this.put(d, 5 - r, s, Chapter2Kit.stair(STAIR, m >= n ? a < 0 ? this.front.getOpposite() : this.front : this.out(s).getOpposite()));
            }
            if (r == 3 && !door) {
               this.put(d, 1, s, FULL);
            }
         }
      }
      this.flap(-1, 2, 1, this.front);
      this.flap(-1, 2, -1, this.front);
      this.floor(0, 5, 1);
      for (int u = 1; u <= 4; u++) {
         this.put(3, u, 0, Blocks.SPRUCE_FENCE);
      }
      this.bed(3, -2, Blocks.GRAY_BED);
      this.put(4, 1, 2, Blocks.BARREL);
      this.put(4, 2, 2, Blocks.LANTERN);
      this.put(3, 1, 2, Blocks.CRAFTING_TABLE);
      this.pole(3, 4.4, 0, 3, 6.3, 0);
      this.poles.add(new Pole(this.at(3, 6.05, 0.05), this.at(3, 5.95, 1.1), 0.3F, Blocks.GRAY_TERRACOTTA));
      for (int n = 1; n < 8; n++) { // not before the door
         double w = Math.PI * 2 * n / 8 + Math.PI;
         this.rope(3 + Math.cos(w) * 3.1, 2.0, Math.sin(w) * 3.1, 3 + Math.cos(w) * 4.9, Math.sin(w) * 4.9);
      }
   }

   /** One cloth between poles, its back pegged to the ground. */
   private void wing() {
      for (int d = 0; d < 6; d++) {
         for (int s = -2; s <= 2; s++) {
            int v = Math.max(0, 6 - d - (s == 0 ? 1 : 0));
            this.put(d, v / 2 + 1, s, Chapter2Kit.slab(SLAB, v % 2 == 1));
         }
      }
      this.floor(0, 2, 1);
      this.bed(1, -2, Blocks.LIGHT_GRAY_BED);
      this.put(2, 1, 2, Blocks.BARREL);
      this.put(1, 1, 2, Blocks.HAY_BLOCK);
      this.pole(-0.4, -0.1, 2.35, -0.4, 3.75, 2.2);
      this.pole(-0.4, -0.1, -2.35, -0.4, 3.75, -2.2);
      this.rope(-0.4, 3.45, 2.2, -2.1, 3.5);
      this.rope(-0.4, 3.45, -2.2, -2.1, -3.5);
      for (int s : new int[]{-2, 2}) {
         this.rope(5.3, 0.5, s, 6.3, s * 1.2);
      }
   }

   // ---------------------------------------------------------------- poles and ropes into the world

   /** Puts them up if they are not there; only where the land is awake, for in sleeping land they would be lost. */
   static void stand(ServerLevel level, BlockPos o, int cx, int cz) {
      BlockPos mid = o.offset(cx, 1, cz);
      for (int[] by : new int[][]{{-14, -14}, {14, -14}, {-14, 14}, {14, 14}, {0, 0}}) {
         if (!level.isPositionEntityTicking(mid.offset(by[0], 0, by[1]))) {
            return;
         }
      }
      List<Pole> want = all(null, new ArrayList<>(), cx, cz);
      List<Entity> there = level.getEntitiesOfClass(Entity.class, new AABB(mid).inflate(18.0), one -> one.getTags().contains(TAG));
      if (there.size() == want.size()) {
         return;
      }
      there.forEach(Entity::discard);
      for (Pole p : want) {
         Vector3f way = new Vector3f(p.to).sub(p.from);
         float tall = way.length(), wide = p.thick, thin = p.thick > 0.2F ? 0.05F : p.thick;
         Quaternionf turn = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(way).normalize());
         // it stands a block higher than it is drawn: light is read where it stands, and in the ground there is none
         Vector3f off = turn.transform(new Vector3f(-thin / 2.0F, 0.0F, -wide / 2.0F)).sub(0.0F, 1.0F, 0.0F);
         CompoundTag tag = new CompoundTag();
         tag.putString("id", EntityType.getKey(EntityType.BLOCK_DISPLAY).toString());
         tag.put("block_state", NbtUtils.writeBlockState(p.of.defaultBlockState()));
         tag.put("transformation", Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE, new Transformation(off, turn, new Vector3f(thin, tall, wide), new Quaternionf())).getOrThrow());
         tag.putFloat("view_range", p.thick < 0.06F ? 0.5F : 1.2F);
         ListTag tags = new ListTag();
         tags.add(StringTag.valueOf(TAG));
         tag.put("Tags", tags);
         Entity e = EntityType.loadEntityRecursive(tag, level, made -> {
            made.moveTo(o.getX() + p.from.x, o.getY() + p.from.y + 1.0F, o.getZ() + p.from.z, 0.0F, 0.0F);
            return made;
         });
         if (e != null) {
            level.addFreshEntity(e);
         }
      }
   }
}
