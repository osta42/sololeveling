package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.GateS5Orbit;
import com.sololeveling.GateS5Worlds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;

/**
 * Draws the worlds of gate s5 as they travel: the game's own block models, worked out once, then moved by the same number the
 * hunter's feet are moved by ({@link GateS5Orbit}). Every side of a block is lit by where the sun is from its world just now.
 */
final class GateS5Sail {
   /** x, y, z, u, v for each corner; then what each corner keeps of the light. */
   private static final int CORNER = 6, QUAD = 4 * CORNER + 5;

   private static final class Mesh {
      /** For each quad: its corners, its colour (3), which way it looks (0 to 5, 6 for plants, 7 for what shines), and how far along that way it lies. */
      float[] quads;
      int count;
   }

   private static final Mesh[] MADE = new Mesh[5];
   private static Object models;

   private GateS5Sail() {
   }

   private static BlockState state(String name) {
      try {
         return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), name, false).blockState();
      } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
         return Blocks.STONE.defaultBlockState();
      }
   }

   private static Mesh make(int which) {
      GateS5Worlds.World world = GateS5Worlds.of(which);
      Minecraft mc = Minecraft.getInstance();
      List<float[]> all = new ArrayList<>();
      java.util.Map<String, BlockState> states = new java.util.HashMap<>();
      java.util.function.Function<String, BlockState> of = n -> n == null ? Blocks.AIR.defaultBlockState() : states.computeIfAbsent(n, GateS5Sail::state);
      RandomSource random = RandomSource.create();
      world.each((x, y, z, name) -> {
         BlockState state = of.apply(name);
         var model = mc.getBlockRenderer().getBlockModel(state);
         BlockPos pos = new BlockPos(x, y, z);
         boolean shines = state.getLightEmission(EmptyBlockGetter.INSTANCE, pos) > 5, whole = state.isSolidRender(EmptyBlockGetter.INSTANCE, pos);
         for (int d = 0; d < 7; d++) {
            Direction dir = d < 6 ? Direction.from3DDataValue(d) : null;
            if (dir != null) {
               BlockState next = of.apply(world.get(x + dir.getStepX(), y + dir.getStepY(), z + dir.getStepZ()));
               if (next.isSolidRender(EmptyBlockGetter.INSTANCE, pos) || !whole && next.is(state.getBlock())) {
                  continue;
               }
            }
            random.setSeed(state.getSeed(pos));
            for (BakedQuad quad : model.getQuads(state, dir, random, ModelData.EMPTY, null)) {
               all.add(quad(world, of, state, quad, x, y, z, whole, shines));
            }
         }
      });
      Mesh mesh = new Mesh();
      mesh.count = all.size();
      mesh.quads = new float[all.size() * QUAD];
      for (int i = 0; i < all.size(); i++) {
         System.arraycopy(all.get(i), 0, mesh.quads, i * QUAD, QUAD);
      }
      return mesh;
   }

   private static float[] quad(GateS5Worlds.World world, java.util.function.Function<String, BlockState> of, BlockState state, BakedQuad quad, int x, int y, int z, boolean whole, boolean shines) {
      float[] f = new float[QUAD];
      int[] v = quad.getVertices();
      int stride = v.length / 4;
      Direction dir = quad.getDirection();
      boolean plant = !quad.isShade() || !state.getFluidState().isEmpty();
      for (int k = 0; k < 4; k++) {
         float px = Float.intBitsToFloat(v[k * stride]), py = Float.intBitsToFloat(v[k * stride + 1]), pz = Float.intBitsToFloat(v[k * stride + 2]);
         int at = k * CORNER;
         f[at] = x - 0.5F + px;
         f[at + 1] = y + py;
         f[at + 2] = z - 0.5F + pz;
         f[at + 3] = Float.intBitsToFloat(v[k * stride + 4]);
         f[at + 4] = Float.intBitsToFloat(v[k * stride + 5]);
         f[at + 5] = shines ? 1.0F : whole ? corner(world, of, dir, x, y, z, px, py, pz) : 0.93F;
      }
      int tint = quad.isTinted() ? Minecraft.getInstance().getBlockColors().getColor(state, null, null, quad.getTintIndex()) : -1;
      int c = 4 * CORNER;
      f[c] = (tint >> 16 & 255) / 255.0F;
      f[c + 1] = (tint >> 8 & 255) / 255.0F;
      f[c + 2] = (tint & 255) / 255.0F;
      f[c + 3] = shines ? 7 : plant ? 6 : dir.get3DDataValue();
      f[c + 4] = dir.getAxis() == Direction.Axis.X ? f[0] : dir.getAxis() == Direction.Axis.Y ? f[1] : f[2];
      return f;
   }

   /** The dark in a corner: how many of the three blocks round it stand. */
   private static float corner(GateS5Worlds.World world, java.util.function.Function<String, BlockState> of, Direction dir, int x, int y, int z, float px, float py, float pz) {
      int[] n = {dir.getStepX(), dir.getStepY(), dir.getStepZ()}, s = {px > 0.5F ? 1 : -1, py > 0.5F ? 1 : -1, pz > 0.5F ? 1 : -1};
      int a = dir.getAxis().ordinal(), b = (a + 1) % 3, c = (a + 2) % 3;
      boolean[] there = new boolean[3];
      for (int i = 0; i < 3; i++) {
         int[] o = n.clone();
         if (i != 1) {
            o[b] = s[b];
         }
         if (i != 0) {
            o[c] = s[c];
         }
         there[i] = of.apply(world.get(x + o[0], y + o[1], z + o[2])).isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
      }
      // 0 and 1 lie beside it, 2 across
      int dark = there[0] && there[1] ? 3 : (there[0] ? 1 : 0) + (there[1] ? 1 : 0) + (there[2] ? 1 : 0);
      return new float[]{1.0F, 0.82F, 0.66F, 0.5F}[dark];
   }

   /** One world, its middle {@code at} counted from the place's middle, where the stack stands. */
   static void draw(int which, Vec3 at, Vec3 middle, PoseStack stack, float glow) {
      if (DeepBake.shadowPass()) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (models != mc.getModelManager().getBlockModelShaper()) {
         models = mc.getModelManager().getBlockModelShaper();
         java.util.Arrays.fill(MADE, null);
      }
      if (MADE[which] == null) {
         MADE[which] = make(which);
      }
      Mesh mesh = MADE[which];
      var camera = mc.gameRenderer.getMainCamera();
      // the eye, in the world's own blocks
      Vec3 eye = camera.getPosition().subtract(middle).subtract(at);
      var look = camera.getLookVector();
      int r = GateS5Worlds.of(which).r;
      if (-eye.x * look.x() - eye.y * look.y() - eye.z * look.z() < -r - 10.0) {
         return;
      }
      boolean pack = DeepBake.shaders();
      float[][] lit = lit(at, glow, pack);
      stack.pushPose();
      stack.translate(at.x, at.y, at.z);
      Matrix4f m = stack.last().pose();
      VertexConsumer out = mc.renderBuffers().bufferSource().getBuffer(RenderType.cutoutMipped());
      int light = pack ? LightTexture.pack(11, 4) : LightTexture.pack(15, 0), bright = LightTexture.FULL_BRIGHT;
      float[] f = mesh.quads;
      float[] see = {(float)eye.x, (float)eye.y, (float)eye.z};
      for (int i = 0; i < mesh.count; i++) {
         int q = i * QUAD, c = q + 4 * CORNER, way = (int)f[c + 3];
         float nx = 0, ny = 1, nz = 0;
         if (way < 6) {
            // 0 down, 1 up, 2 north, 3 south, 4 west, 5 east
            int axis = way < 2 ? 1 : way < 4 ? 2 : 0;
            float side = (way & 1) == 1 ? 1 : -1;
            if ((see[axis] - f[c + 4]) * side <= 0) {
               continue;
            }
            nx = axis == 0 ? side : 0;
            ny = axis == 1 ? side : 0;
            nz = axis == 2 ? side : 0;
         }
         float[] l = lit[way];
         int packed = way == 7 ? bright : light;
         for (int k = 0; k < 4; k++) {
            int p = q + k * CORNER;
            float x = f[p], y = f[p + 1], z = f[p + 2], s = f[p + 5];
            int colour = 0xFF000000 | (int)(255 * Math.min(1, f[c] * l[0] * s)) << 16 | (int)(255 * Math.min(1, f[c + 1] * l[1] * s)) << 8 | (int)(255 * Math.min(1, f[c + 2] * l[2] * s));
            out.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), m.m02() * x + m.m12() * y + m.m22() * z + m.m32(), colour, f[p + 3], f[p + 4],
               OverlayTexture.NO_OVERLAY, packed, nx, ny, nz);
         }
      }
      stack.popPose();
   }

   /** What each way a side can look gets of the sun, from this world: warm where it looks at it, green and dim where not. */
   private static float[][] lit(Vec3 at, float glow, boolean pack) {
      double y = 34.0 - at.y, far = Math.sqrt(at.x * at.x + y * y + at.z * at.z);
      float[] to = {(float)(-at.x / far), (float)(y / far), (float)(-at.z / far)};
      float near = (float)Mth.clamp(1.12 - far / 420.0, 0.8, 1.1) * glow;
      float[][] all = new float[8][];
      for (int way = 0; way < 6; way++) {
         int axis = way < 2 ? 1 : way < 4 ? 2 : 0;
         float dot = Math.max(0.0F, to[axis] * ((way & 1) == 1 ? 1 : -1)), base = way == 1 ? 0.58F : way == 0 ? 0.26F : 0.40F;
         if (pack) {
            base = base * 0.5F + 0.45F;
            dot *= 0.5F;
         }
         all[way] = new float[]{base * 0.88F + 0.66F * dot * near, base + 0.58F * dot * near, base * 0.95F + 0.42F * dot * near};
      }
      all[6] = new float[]{0.90F, 0.92F, 0.80F};
      all[7] = new float[]{1.0F, 1.0F, 1.0F};
      return all;
   }
}
