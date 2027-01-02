package com.huntercampaign.chapters;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Cloth, poles and ropes of the Casting Yard: the game's own wool and wood, but thin, and hung the way cloth hangs. Each piece is a
 * block display. Points count from the yard's zero block, as the drawing board does: the middle of column u is u + 0.5, and
 * who stands on the floor has their feet at height 1.
 */
final class Chapter4Cloth {
   private static final String TAG = "c4.cloth";

   private record Piece(Vec3 at, Quaternionf turn, Vector3f size, BlockState of, float range) {
   }

   private final List<Piece> all = new ArrayList<>();

   int size() {
      return this.all.size();
   }

   /** A box of a block, turned: its own three directions, right-handed, with their lengths. */
   private void box(Vec3 middle, Vec3 x, Vec3 y, Vec3 z, double a, double b, double c, BlockState of, float range) {
      Matrix3f m = new Matrix3f(x.toVector3f(), y.toVector3f(), z.toVector3f());
      this.all.add(new Piece(middle, new Quaternionf().setFromNormalized(m), new Vector3f((float)a, (float)b, (float)c), of, range));
   }

   /** One flat sheet: from a corner, so wide, so long. */
   void sheet(Vec3 corner, Vec3 wide, Vec3 down, Block of) {
      if (wide.length() < 0.02 || down.length() < 0.02) {
         return;
      }
      Vec3 x = wide.normalize(), y = down.normalize().cross(x).normalize(), z = x.cross(y);
      this.box(corner.add(wide.scale(0.5)).add(down.scale(0.5)), x, y, z, wide.length() + 0.01, 0.045, down.length() + 0.03, of.defaultBlockState(), 2.5F);
   }

   /** Striped cloth over a line of points, the stripes side by side along "all the way along". */
   void cloth(Vec3[] line, Vec3 along, int stripes, double sag, Block... of) {
      Vec3 one = along.scale(1.0 / stripes);
      for (int k = 0; k < stripes; k++) {
         double low = sag * Math.sin(Math.PI * (k + 0.5) / stripes);
         for (int i = 0; i + 1 < line.length; i++) {
            double a = low * hang(line, i), b = low * hang(line, i + 1);
            Vec3 from = line[i].add(one.scale(k)).subtract(0.0, a, 0.0), to = line[i + 1].add(one.scale(k)).subtract(0.0, b, 0.0);
            this.sheet(from, one, to.subtract(from), of[k % of.length]);
         }
      }
   }

   /** What lies on the ground or is pegged there does not sag; the rest does, the higher the more. */
   private static double hang(Vec3[] line, int i) {
      double top = 0.0, foot = 1.0E9;
      for (Vec3 p : line) {
         top = Math.max(top, p.y);
         foot = Math.min(foot, p.y);
      }
      return top - foot < 0.3 ? 1.0 : Math.clamp((line[i].y - foot) / (top - foot), 0.0, 1.0);
   }

   void pole(Vec3 from, Vec3 to, double thick, Block of) {
      Vec3 y = to.subtract(from), up = y.normalize(), x = (Math.abs(up.y) > 0.95 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0)).cross(up).normalize();
      this.box(from.add(to).scale(0.5), x, up, x.cross(up), thick, y.length(), thick, of.defaultBlockState(), thick < 0.08 ? 1.0F : 2.5F);
   }

   void pole(Vec3 from, Vec3 to) {
      this.pole(from, to, 0.15, Blocks.STRIPPED_SPRUCE_LOG);
   }

   /** A rope, straight or hanging through. */
   void rope(Vec3 from, Vec3 to, double sag) {
      int n = sag < 0.05 ? 1 : 6;
      for (int i = 0; i < n; i++) {
         this.pole(on(from, to, sag, i / (double)n), on(from, to, sag, (i + 1) / (double)n), 0.045, Blocks.BROWN_WOOL);
      }
   }

   /** From the cloth down to a peg in the ground. */
   void stay(Vec3 from, Vec3 peg) {
      this.rope(from, peg, 0.0);
      this.pole(peg.add(0.0, -0.12, 0.0), peg.add(peg.subtract(from).multiply(0.08, 0.0, 0.08)).add(0.0, 0.3, 0.0), 0.1, Blocks.STRIPPED_OAK_LOG);
   }

   static Vec3 on(Vec3 from, Vec3 to, double sag, double t) {
      return from.add(to.subtract(from).scale(t)).subtract(0.0, sag * 4.0 * t * (1.0 - t), 0.0);
   }

   /** A rope with small cloths on it. */
   void bunting(Vec3 from, Vec3 to, double sag, Block... of) {
      this.rope(from, to, sag);
      int n = (int)(from.distanceTo(to) / 0.6);
      Vec3 wide = to.subtract(from).multiply(1.0, 0.0, 1.0).normalize().scale(0.27);
      for (int i = 1; i < n; i++) {
         this.sheet(on(from, to, sag, i / (double)n).subtract(wide.scale(0.5)), wide, new Vec3(0.0, i % 2 == 0 ? -0.34 : -0.27, 0.0), of[i % of.length]);
      }
   }

   /** Washing: wider cloths, of different lengths. */
   void washing(Vec3 from, Vec3 to, Block... of) {
      this.rope(from, to, 0.12);
      Vec3 way = to.subtract(from);
      double at = 0.35;
      for (int i = 0; at < way.length() - 0.9; i++) {
         double wide = 0.5 + 0.28 * (i * 7 % 3) / 2.0;
         Vec3 p = on(from, to, 0.12, at / way.length());
         this.sheet(p, way.normalize().scale(wide), new Vec3(0.0, -0.65 - 0.25 * (i * 5 % 4), 0.0), of[i % of.length]);
         at += wide + 0.14;
      }
   }

   /** A thing on a rope: a pan, a lid, a kettle. */
   void hung(Vec3 from, double far, BlockState what, double size, double turn) {
      Vec3 end = from.subtract(0.0, far, 0.0);
      this.pole(end, from, 0.04, Blocks.BROWN_WOOL);
      Vec3 x = new Vec3(Math.cos(turn), 0.0, Math.sin(turn)), y = new Vec3(0.0, 1.0, 0.0);
      this.box(end.subtract(0.0, size / 2.0, 0.0), x, y, x.cross(y), size, size, size, what, 2.0F);
   }

   /** A thing that stands there, as large as one likes: a kettle, a folded blanket, a log for the fire. */
   void thing(Vec3 foot, BlockState what, double wide, double high, double deep, double turn) {
      Vec3 x = new Vec3(Math.cos(turn), 0.0, Math.sin(turn)), y = new Vec3(0.0, 1.0, 0.0);
      this.box(foot.add(0.0, high / 2.0, 0.0), x, y, x.cross(y), wide, high, deep, what, 1.5F);
   }

   // ---------------------------------------------------------------- into the world

   static int write(ServerLevel level, BlockPos zero, Chapter4Cloth cloth) {
      return write(level, zero, cloth, "yard", new AABB(zero).inflate(92.0, 60.0, 92.0));
   }

   /** What hung there goes; what hangs there now is hung. Each piece has a name of its own, so that one that was not loaded yet cannot come back beside it. */
   static int write(ServerLevel level, BlockPos zero, Chapter4Cloth cloth, String name, AABB in) {
      String tag = TAG + "." + name;
      level.getEntitiesOfClass(Display.BlockDisplay.class, in, e -> e.getTags().contains(tag)).forEach(Entity::discard);
      int i = 0;
      for (Piece p : cloth.all) {
         CompoundTag nbt = new CompoundTag();
         nbt.putString("id", EntityType.getKey(EntityType.BLOCK_DISPLAY).toString());
         nbt.put("block_state", NbtUtils.writeBlockState(p.of));
         CompoundTag form = new CompoundTag();
         Vector3f off = p.turn.transform(new Vector3f(p.size).mul(-0.5F));
         form.put("left_rotation", floats(p.turn.x, p.turn.y, p.turn.z, p.turn.w));
         form.put("right_rotation", floats(0.0F, 0.0F, 0.0F, 1.0F));
         form.put("scale", floats(p.size.x, p.size.y, p.size.z));
         form.put("translation", floats(off.x, off.y, off.z));
         nbt.put("transformation", form);
         nbt.putFloat("view_range", p.range);
         BlockPos middle = BlockPos.containing(p.at.add(Vec3.atLowerCornerOf(zero)));
         if (level.getBlockState(middle).isSolidRender(level, middle)) { // bound about a post: its middle lies in the dark of the wood
            int sky = 0, block = 0;
            for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
               sky = Math.max(sky, level.getBrightness(net.minecraft.world.level.LightLayer.SKY, middle.relative(side)));
               block = Math.max(block, level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, middle.relative(side)));
            }
            CompoundTag light = new CompoundTag();
            light.putInt("sky", level.canSeeSky(middle.above()) || level.canSeeSky(middle.north()) || level.canSeeSky(middle.south()) ? 15 : sky);
            light.putInt("block", block);
            nbt.put("brightness", light);
         }
         ListTag tags = new ListTag();
         tags.add(StringTag.valueOf(tag));
         nbt.put("Tags", tags);
         nbt.putUUID("UUID", UUID.nameUUIDFromBytes((tag + zero.toShortString() + i++).getBytes(StandardCharsets.UTF_8)));
         Entity e = EntityType.loadEntityRecursive(nbt, level, made -> {
            made.moveTo(zero.getX() + p.at.x, zero.getY() + p.at.y, zero.getZ() + p.at.z, 0.0F, 0.0F);
            return made;
         });
         if (e != null) {
            level.addFreshEntity(e);
         }
      }
      return i;
   }

   private static ListTag floats(float... all) {
      ListTag list = new ListTag();
      for (float one : all) {
         list.add(FloatTag.valueOf(one));
      }
      return list;
   }
}
