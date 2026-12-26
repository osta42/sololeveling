package com.sololeveling.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sololeveling.StageLevel;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** A gate's blocks as the game shows them: the real models and pictures, block light spread from what shines, soft corners. */
final class BlockMesh {
   /** One face of a model, in its block. */
   private record Quad(float[] p, float[] uv, Direction cull, Direction dir, int tint, boolean shade, Raster.Tex tex, boolean blend) {
   }

   private static final Map<String, JsonObject> JSON = new HashMap<>();
   private static final Map<String, Raster.Tex> TEX = new HashMap<>();
   private static final Map<BlockState, List<List<Quad>>> MODELS = new IdentityHashMap<>();
   private static final java.util.Set<String> MISSING = new java.util.TreeSet<>();
   private static net.minecraft.client.color.block.BlockColors colours;

   private final StageLevel level;
   private final Map<Long, Byte> lamps = new HashMap<>();
   private final int x0, y0, z0, wide, high, deep;
   private final byte[] light;
   private final boolean[] solid;
   final List<Raster.Face> faces = new ArrayList<>();
   /** Light for each of the 16 strengths, as the gate's art has it. */
   private final float[][] lit;

   BlockMesh(StageLevel level, float[][] lit) {
      this.level = level;
      this.lit = lit;
      int ax = 1000, ay = 1000, az = 1000, bx = -1000, by = -1000, bz = -1000;
      for (var e : level.laid()) {
         int x = BlockPos.getX(e.getLongKey()), y = BlockPos.getY(e.getLongKey()), z = BlockPos.getZ(e.getLongKey());
         ax = Math.min(ax, x);
         ay = Math.min(ay, y);
         az = Math.min(az, z);
         bx = Math.max(bx, x);
         by = Math.max(by, y);
         bz = Math.max(bz, z);
      }
      this.x0 = ax - 16;
      this.y0 = ay - 16;
      this.z0 = az - 16;
      this.wide = bx - ax + 33;
      this.high = by - ay + 33;
      this.deep = bz - az + 33;
      this.light = new byte[this.wide * this.high * this.deep];
      this.solid = new boolean[this.light.length];
      this.spread();
      for (var e : level.laid()) {
         this.block(BlockPos.of(e.getLongKey()), e.getValue());
      }
   }

   static java.util.Set<String> missing() {
      return MISSING;
   }

   // ---------------------------------------------------------------- light

   private int at(int x, int y, int z) {
      x -= this.x0;
      y -= this.y0;
      z -= this.z0;
      return x < 0 || y < 0 || z < 0 || x >= this.wide || y >= this.high || z >= this.deep ? -1 : (y * this.deep + z) * this.wide + x;
   }

   private void spread() {
      byte[] stops = new byte[this.light.length];
      ArrayDeque<int[]> next = new ArrayDeque<>();
      for (var e : this.level.laid()) {
         BlockPos pos = BlockPos.of(e.getLongKey());
         BlockState state = e.getValue();
         int i = this.at(pos.getX(), pos.getY(), pos.getZ());
         stops[i] = (byte)state.getLightBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         this.solid[i] = state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) && state.canOcclude();
         int shine = state.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         if (shine > 0) {
            this.light[i] = (byte)shine;
            next.add(new int[] {pos.getX(), pos.getY(), pos.getZ()});
         }
      }
      while (!next.isEmpty()) {
         int[] p = next.poll();
         int now = this.light[this.at(p[0], p[1], p[2])];
         for (Direction d : Direction.values()) {
            int x = p[0] + d.getStepX(), y = p[1] + d.getStepY(), z = p[2] + d.getStepZ(), i = this.at(x, y, z);
            if (i < 0) {
               continue;
            }
            int to = now - Math.max(1, stops[i]);
            if (to > this.light[i]) {
               this.light[i] = (byte)to;
               next.add(new int[] {x, y, z});
            }
         }
      }
   }

   int light(int x, int y, int z) {
      int i = this.at(x, y, z);
      return i < 0 ? 0 : this.light[i];
   }

   // ---------------------------------------------------------------- blocks

   private void block(BlockPos pos, BlockState state) {
      if (!state.getFluidState().isEmpty()) {
         this.fluid(pos, state);
      }
      if (state.getRenderShape() == RenderShape.INVISIBLE || state.getBlock() instanceof LiquidBlock) {
         return;
      }
      List<List<Quad>> ways = MODELS.computeIfAbsent(state, BlockMesh::model);
      if (ways.isEmpty()) {
         return;
      }
      List<Quad> quads = ways.get(Math.floorMod((int)(state.getSeed(pos) >> 16), ways.size()));
      int own = state.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
      net.minecraft.world.phys.Vec3 shift = state.getOffset(this.level, pos);
      for (Quad q : quads) {
         if (q.cull != null && !Block.shouldRenderFace(state, this.level, pos, q.cull, pos.relative(q.cull))) {
            continue;
         }
         float[] p = new float[12], rgb = new float[12];
         for (int i = 0; i < 12; i++) {
            p[i] = q.p[i] + (i % 3 == 0 ? pos.getX() + (float)shift.x : i % 3 == 1 ? pos.getY() + (float)shift.y : pos.getZ() + (float)shift.z);
         }
         int tint = q.tint < 0 ? -1 : tint(state, this.level, pos, q.tint);
         float side = !q.shade ? 1.0F : q.dir == Direction.UP ? 1.0F : q.dir == Direction.DOWN ? 0.5F : q.dir.getAxis() == Direction.Axis.Z ? 0.8F : 0.6F;
         for (int i = 0; i < 4; i++) {
            float[] l = this.corner(pos, q, i, own);
            for (int k = 0; k < 3; k++) {
               rgb[i * 3 + k] = l[k] * side * (tint == -1 ? 1.0F : (tint >> 16 - 8 * k & 255) / 255.0F);
            }
         }
         this.faces.add(new Raster.Face(p, q.uv, rgb, q.tex, q.blend));
      }
   }

   /** Light and shadow at a face's corner: from the four places before it, as the game's smooth light. */
   private float[] corner(BlockPos pos, Quad q, int i, int own) {
      Direction d = q.dir;
      boolean out = q.cull != null;
      int bx = pos.getX() + (out ? d.getStepX() : 0), by = pos.getY() + (out ? d.getStepY() : 0), bz = pos.getZ() + (out ? d.getStepZ() : 0);
      if (!out && this.solidAt(bx, by, bz)) {
         bx += d.getStepX();
         by += d.getStepY();
         bz += d.getStepZ();
      }
      int sx = q.p[i * 3] > 0.5F ? 1 : -1, sy = q.p[i * 3 + 1] > 0.5F ? 1 : -1, sz = q.p[i * 3 + 2] > 0.5F ? 1 : -1;
      int[] a = d.getAxis() == Direction.Axis.X ? new int[] {0, sy, 0} : new int[] {sx, 0, 0}, b = d.getAxis() == Direction.Axis.Z ? new int[] {0, sy, 0} : new int[] {0, 0, sz};
      boolean s1 = this.solidAt(bx + a[0], by + a[1], bz + a[2]), s2 = this.solidAt(bx + b[0], by + b[1], bz + b[2]);
      boolean s3 = s1 && s2 || this.solidAt(bx + a[0] + b[0], by + a[1] + b[1], bz + a[2] + b[2]);
      int here = Math.max(own, this.light(bx, by, bz)), n = 1;
      float sum = here;
      if (!s1) {
         sum += Math.max(own, this.light(bx + a[0], by + a[1], bz + a[2]));
         n++;
      }
      if (!s2) {
         sum += Math.max(own, this.light(bx + b[0], by + b[1], bz + b[2]));
         n++;
      }
      if (!s3) {
         sum += Math.max(own, this.light(bx + a[0] + b[0], by + a[1] + b[1], bz + a[2] + b[2]));
         n++;
      }
      float level = Math.clamp(sum / n, 0, 15), shadow = own > 0 ? 1.0F : 1.0F - 0.2F * ((s1 ? 1 : 0) + (s2 ? 1 : 0) + (s3 ? 1 : 0));
      int low = (int)level, up = Math.min(15, low + 1);
      float t = level - low;
      float[] c = new float[3];
      for (int k = 0; k < 3; k++) {
         c[k] = (this.lit[low][k] + (this.lit[up][k] - this.lit[low][k]) * t) * shadow;
      }
      return c;
   }

   private boolean solidAt(int x, int y, int z) {
      int i = this.at(x, y, z);
      return i >= 0 && this.solid[i];
   }

   private void fluid(BlockPos pos, BlockState state) {
      var fluid = state.getFluidState();
      boolean lava = fluid.is(net.minecraft.tags.FluidTags.LAVA) || fluid.getType().isSame(net.minecraft.world.level.material.Fluids.LAVA);
      Raster.Tex tex = texture(lava ? "minecraft:block/lava_still" : "minecraft:block/water_still");
      boolean same = this.level.getFluidState(pos.above()).getType().isSame(fluid.getType());
      float top = same ? 1.0F : fluid.getOwnHeight();
      for (Direction d : Direction.values()) {
         BlockPos by = pos.relative(d);
         BlockState next = this.level.getBlockState(by);
         if (next.getFluidState().getType().isSame(fluid.getType()) || d != Direction.UP && this.solidAt(by.getX(), by.getY(), by.getZ())) {
            continue;
         }
         float[] p = corners(d, 0, 0, 0, 1, top, 1), uv = {0, 0, 0, 1, 1, 1, 1, 0}, rgb = new float[12];
         float side = d == Direction.UP ? 1.0F : d == Direction.DOWN ? 0.5F : d.getAxis() == Direction.Axis.Z ? 0.8F : 0.6F;
         float[] l = this.lit[lava ? 15 : Math.max(this.light(pos.getX(), pos.getY(), pos.getZ()), this.light(by.getX(), by.getY(), by.getZ()))];
         int tint = lava ? 0xFFFFFF : 0x3F76E4;
         for (int i = 0; i < 12; i++) {
            p[i] += i % 3 == 0 ? pos.getX() : i % 3 == 1 ? pos.getY() : pos.getZ();
            rgb[i] = l[i % 3] * side * (tint >> 16 - 8 * (i % 3) & 255) / 255.0F;
         }
         this.faces.add(new Raster.Face(p, uv, rgb, tex, !lava));
      }
   }

   private static void green(int colour, String... blocks) {
      for (String block : blocks) {
         colours.register((state, level, pos, index) -> colour, net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(block)));
      }
   }

   private static int tint(BlockState state, StageLevel level, BlockPos pos, int index) {
      if (colours == null) {
         try {
            colours = net.minecraft.client.color.block.BlockColors.createDefault();
         } catch (RuntimeException | LinkageError e) {
            // the event for other mods' colours cannot be sent here, and the game's own are lost with it: green things by hand
            colours = new net.minecraft.client.color.block.BlockColors();
            green(0x8EB971, "grass_block", "short_grass", "fern", "potted_fern", "tall_grass", "large_fern", "sugar_cane");
            green(0x71A74D, "oak_leaves", "jungle_leaves", "acacia_leaves", "dark_oak_leaves", "mangrove_leaves", "vine");
            green(0x619961, "spruce_leaves");
            green(0x80A755, "birch_leaves");
            green(0x208030, "lily_pad");
         }
      }
      try {
         return colours.getColor(state, level, pos, index);
      } catch (RuntimeException e) {
         return -1;
      }
   }

   // ---------------------------------------------------------------- models

   private static InputStream open(ResourceLocation id, String kind, String end) {
      return BlockMesh.class.getResourceAsStream("/assets/" + id.getNamespace() + "/" + kind + "/" + id.getPath() + end);
   }

   private static JsonObject json(String id, String kind) {
      return JSON.computeIfAbsent(kind + "|" + id, k -> {
         try (InputStream in = open(ResourceLocation.parse(id), kind, ".json")) {
            return in == null ? new JsonObject() : JsonParser.parseReader(new InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
         } catch (java.io.IOException e) {
            return new JsonObject();
         }
      });
   }

   static Raster.Tex texture(String id) {
      return TEX.computeIfAbsent(id, k -> {
         ResourceLocation at = ResourceLocation.parse(id);
         try (InputStream in = open(at, "textures", ".png"); InputStream moves = open(at, "textures", ".png.mcmeta")) {
            if (in != null) {
               BufferedImage image = javax.imageio.ImageIO.read(in);
               int w = image.getWidth(), h = moves != null && image.getHeight() > w ? w : image.getHeight();
               int[] px = new int[w * h];
               for (int y = 0; y < h; y++) {
                  for (int x = 0; x < w; x++) {
                     px[y * w + x] = pixel(image, x, y);
                  }
               }
               Raster.Tex tex = new Raster.Tex(w, h, px, true);
               for (int c : px) {
                  tex.clear |= c >>> 24 > 25 && c >>> 24 < 250;
               }
               return tex;
            }
         } catch (java.io.IOException e) {
            // as if there were none
         }
         MISSING.add("picture " + id);
         return new Raster.Tex(2, 2, new int[] {0xFFFF00FF, 0xFF000000, 0xFF000000, 0xFFFF00FF}, false);
      });
   }

   /** Grey pictures are not brightened, as Java would. */
   private static int pixel(BufferedImage image, int x, int y) {
      if (image.getRaster().getNumBands() <= 2 && !(image.getColorModel() instanceof java.awt.image.IndexColorModel)) {
         int bits = image.getColorModel().getComponentSize(0), v = image.getRaster().getSample(x, y, 0);
         v = bits == 8 ? v : bits > 8 ? v >> bits - 8 : v * 255 / ((1 << bits) - 1);
         int a = image.getRaster().getNumBands() == 2 ? image.getRaster().getSample(x, y, 1) : 255;
         return a << 24 | v * 0x10101;
      }
      return image.getRGB(x, y);
   }

   private static List<List<Quad>> model(BlockState state) {
      ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
      JsonObject def = json(id.toString(), "blockstates");
      Map<String, String> have = new HashMap<>();
      state.getValues().forEach((k, v) -> have.put(k.getName(), name(k, v)));
      List<List<Quad>> all = new ArrayList<>();
      if (def.has("variants")) {
         for (var e : def.getAsJsonObject("variants").entrySet()) {
            if (fits(e.getKey(), have)) {
               JsonArray ways = e.getValue().isJsonArray() ? e.getValue().getAsJsonArray() : null;
               if (ways == null) {
                  all.add(bake(e.getValue().getAsJsonObject()));
               } else {
                  for (JsonElement way : ways) {
                     List<Quad> one = bake(way.getAsJsonObject());
                     for (int n = way.getAsJsonObject().has("weight") ? Math.min(20, way.getAsJsonObject().get("weight").getAsInt()) : 1; n > 0; n--) {
                        all.add(one);
                     }
                  }
               }
               break;
            }
         }
      } else if (def.has("multipart")) {
         List<Quad> one = new ArrayList<>();
         for (JsonElement e : def.getAsJsonArray("multipart")) {
            JsonObject part = e.getAsJsonObject();
            if (!part.has("when") || when(part.getAsJsonObject("when"), have)) {
               JsonElement apply = part.get("apply");
               one.addAll(bake(apply.isJsonArray() ? apply.getAsJsonArray().get(0).getAsJsonObject() : apply.getAsJsonObject()));
            }
         }
         all.add(one);
      }
      if (all.isEmpty()) {
         MISSING.add("model of " + id);
      }
      if (all.stream().allMatch(List::isEmpty)) {
         // chests, banners, skulls: drawn by code in the game; here their outline in the colour of their breaking
         all.clear();
         all.add(outline(state, id));
      }
      return all;
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static String name(net.minecraft.world.level.block.state.properties.Property k, Comparable v) {
      return k.getName(v);
   }

   private static boolean fits(String key, Map<String, String> have) {
      if (!key.isEmpty()) {
         for (String one : key.split(",")) {
            String[] kv = one.split("=");
            if (kv.length == 2 && !kv[1].equals(have.get(kv[0]))) {
               return false;
            }
         }
      }
      return true;
   }

   private static boolean when(JsonObject when, Map<String, String> have) {
      if (when.has("OR")) {
         for (JsonElement e : when.getAsJsonArray("OR")) {
            if (when(e.getAsJsonObject(), have)) {
               return true;
            }
         }
         return false;
      }
      if (when.has("AND")) {
         for (JsonElement e : when.getAsJsonArray("AND")) {
            if (!when(e.getAsJsonObject(), have)) {
               return false;
            }
         }
         return true;
      }
      for (var e : when.entrySet()) {
         if (!List.of(e.getValue().getAsString().split("\\|")).contains(have.get(e.getKey()))) {
            return false;
         }
      }
      return true;
   }

   private static List<Quad> outline(BlockState state, ResourceLocation id) {
      Map<String, String> tex = new HashMap<>();
      JsonObject model = json(id.getNamespace() + ":block/" + id.getPath(), "models");
      if (model.has("textures")) {
         model.getAsJsonObject("textures").entrySet().forEach(e -> tex.put(e.getKey(), e.getValue().getAsString()));
      }
      Raster.Tex paint = texture(tex.getOrDefault("particle", "minecraft:block/oak_planks"));
      List<Quad> out = new ArrayList<>();
      for (AABB b : state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
         for (Direction d : Direction.values()) {
            float[] p = corners(d, (float)b.minX, (float)b.minY, (float)b.minZ, (float)b.maxX, (float)b.maxY, (float)b.maxZ);
            out.add(new Quad(p, locked(d, p), null, d, -1, true, paint, false));
         }
      }
      return out;
   }

   private static List<Quad> bake(JsonObject variant) {
      String id = ResourceLocation.parse(variant.get("model").getAsString()).toString();
      int turnX = variant.has("x") ? variant.get("x").getAsInt() : 0, turnY = variant.has("y") ? variant.get("y").getAsInt() : 0;
      boolean lock = variant.has("uvlock") && variant.get("uvlock").getAsBoolean();
      Map<String, String> tex = new HashMap<>();
      JsonArray elements = null;
      boolean blend = false;
      for (String at = id; at != null;) {
         JsonObject m = json(at, "models");
         if (m.has("textures")) {
            m.getAsJsonObject("textures").entrySet().forEach(e -> tex.putIfAbsent(e.getKey(), e.getValue().getAsString()));
         }
         if (elements == null && m.has("elements")) {
            elements = m.getAsJsonArray("elements");
         }
         blend |= m.has("render_type") && m.get("render_type").getAsString().contains("translucent");
         at = m.has("parent") ? ResourceLocation.parse(m.get("parent").getAsString()).toString() : null;
      }
      List<Quad> out = new ArrayList<>();
      if (elements == null) {
         return out;
      }
      Matrix4f turn = new Matrix4f().translate(0.5F, 0.5F, 0.5F).rotateY((float)Math.toRadians(-turnY)).rotateX((float)Math.toRadians(-turnX)).translate(-0.5F, -0.5F, -0.5F);
      for (JsonElement el : elements) {
         JsonObject e = el.getAsJsonObject();
         float[] a = three(e.getAsJsonArray("from")), b = three(e.getAsJsonArray("to"));
         Matrix4f own = new Matrix4f();
         if (e.has("rotation")) {
            JsonObject r = e.getAsJsonObject("rotation");
            float[] o = three(r.getAsJsonArray("origin"));
            float angle = (float)Math.toRadians(r.get("angle").getAsFloat()), s = r.has("rescale") && r.get("rescale").getAsBoolean() ? 1 / (float)Math.cos(angle) : 1;
            own.translate(o[0] / 16, o[1] / 16, o[2] / 16);
            switch (r.get("axis").getAsString()) {
               case "x" -> own.rotateX(angle).scale(1, s, s);
               case "y" -> own.rotateY(angle).scale(s, 1, s);
               default -> own.rotateZ(angle).scale(s, s, 1);
            }
            own.translate(-o[0] / 16, -o[1] / 16, -o[2] / 16);
         }
         Matrix4f whole = new Matrix4f(turn).mul(own);
         boolean shade = !e.has("shade") || e.get("shade").getAsBoolean();
         for (var f : e.getAsJsonObject("faces").entrySet()) {
            Direction d = Direction.byName(f.getKey());
            JsonObject face = f.getValue().getAsJsonObject();
            float[] p = corners(d, a[0] / 16, a[1] / 16, a[2] / 16, b[0] / 16, b[1] / 16, b[2] / 16);
            float[] w = face.has("uv") ? four(face.getAsJsonArray("uv")) : usual(d, a, b);
            int shift = face.has("rotation") ? face.get("rotation").getAsInt() / 90 : 0;
            float[] uv = new float[8];
            for (int i = 0; i < 4; i++) {
               int j = (i + shift) % 4;
               uv[i * 2] = (j == 0 || j == 1 ? w[0] : w[2]) / 16;
               uv[i * 2 + 1] = (j == 0 || j == 3 ? w[1] : w[3]) / 16;
            }
            for (int i = 0; i < 4; i++) {
               Vector3f v = whole.transformPosition(new Vector3f(p[i * 3], p[i * 3 + 1], p[i * 3 + 2]));
               p[i * 3] = v.x;
               p[i * 3 + 1] = v.y;
               p[i * 3 + 2] = v.z;
            }
            Direction to = Direction.rotate(turn, d);
            if (lock) {
               uv = locked(to, p);
            }
            Raster.Tex paint = texture(name(tex, face.get("texture").getAsString()));
            out.add(new Quad(p, uv, face.has("cullface") ? Direction.rotate(turn, Direction.byName(face.get("cullface").getAsString())) : null, to,
               face.has("tintindex") ? face.get("tintindex").getAsInt() : -1, shade, paint, blend || paint.clear));
         }
      }
      return out;
   }

   private static String name(Map<String, String> tex, String ref) {
      for (int i = 0; i < 12 && ref.startsWith("#"); i++) {
         ref = tex.getOrDefault(ref.substring(1), "minecraft:missingno");
      }
      return ResourceLocation.parse(ref).toString();
   }

   private static float[] three(JsonArray a) {
      return new float[] {a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
   }

   private static float[] four(JsonArray a) {
      return new float[] {a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat(), a.get(3).getAsFloat()};
   }

   private static float[] usual(Direction d, float[] a, float[] b) {
      return switch (d) {
         case DOWN -> new float[] {a[0], 16 - b[2], b[0], 16 - a[2]};
         case UP -> new float[] {a[0], a[2], b[0], b[2]};
         case NORTH -> new float[] {16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]};
         case SOUTH -> new float[] {a[0], 16 - b[1], b[0], 16 - a[1]};
         case WEST -> new float[] {a[2], 16 - b[1], b[2], 16 - a[1]};
         case EAST -> new float[] {16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]};
      };
   }

   /** The picture laid straight on the world whatever way the model is turned. */
   private static float[] locked(Direction d, float[] p) {
      float[] uv = new float[8];
      for (int i = 0; i < 4; i++) {
         float x = p[i * 3], y = p[i * 3 + 1], z = p[i * 3 + 2];
         uv[i * 2] = switch (d) {
            case UP, DOWN, SOUTH -> x;
            case NORTH -> 1 - x;
            case WEST -> z;
            case EAST -> 1 - z;
         };
         uv[i * 2 + 1] = d == Direction.UP ? z : d == Direction.DOWN ? 1 - z : 1 - y;
      }
      return uv;
   }

   /** The four corners of a box's side, in the order the game has them. */
   static float[] corners(Direction d, float a, float b, float c, float x, float y, float z) {
      return switch (d) {
         case DOWN -> new float[] {a, b, z, a, b, c, x, b, c, x, b, z};
         case UP -> new float[] {a, y, c, a, y, z, x, y, z, x, y, c};
         case NORTH -> new float[] {x, y, c, x, b, c, a, b, c, a, y, c};
         case SOUTH -> new float[] {a, y, z, a, b, z, x, b, z, x, y, z};
         case WEST -> new float[] {a, y, c, a, b, c, a, b, z, a, y, z};
         case EAST -> new float[] {x, y, z, x, b, z, x, b, c, x, y, c};
      };
   }
}
