package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.GateA4Pieces;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Draws a list of real blocks as one body, with their own models and textures and the light and shade the world gives them,
 * so that nothing changes its look when blocks become a body and a body blocks. Faces between two blocks are left out.
 */
final class GateA4Blocks {
   private record Face(BakedQuad quad, float x, float y, float z, float shade, int tint) {
   }

   private static final Map<Integer, Face[]> KEPT = new HashMap<>();
   private static BakedModel made;

   private GateA4Blocks() {
   }

   private static Face[] faces(int piece) {
      Minecraft mc = Minecraft.getInstance();
      BakedModel now = mc.getModelManager().getMissingModel();
      if (now != made) {
         // the textures were loaded anew
         KEPT.clear();
         made = now;
      }
      return KEPT.computeIfAbsent(piece, GateA4Blocks::make);
   }

   private static float shade(Direction side) {
      return switch (side) {
         case UP -> 1.0F;
         case DOWN -> 0.5F;
         case NORTH, SOUTH -> 0.8F;
         default -> 0.6F;
      };
   }

   private static Face[] make(int piece) {
      Minecraft mc = Minecraft.getInstance();
      List<GateA4Pieces.Cell> cells = GateA4Pieces.cells(piece);
      Set<Long> whole = new HashSet<>();
      for (GateA4Pieces.Cell c : cells) {
         if (c.state().isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
            whole.add(BlockPos.asLong(c.x(), c.y(), c.z()));
         }
      }
      List<Face> all = new ArrayList<>();
      RandomSource random = RandomSource.create();
      for (GateA4Pieces.Cell c : cells) {
         if (c.state().getRenderShape() != RenderShape.MODEL) {
            continue;
         }
         BakedModel model = mc.getBlockRenderer().getBlockModel(c.state());
         long seed = c.state().getSeed(new BlockPos(c.x(), c.y(), c.z()));
         for (int k = 0; k <= 6; k++) {
            Direction side = k == 6 ? null : Direction.values()[k];
            if (side != null && whole.contains(BlockPos.asLong(c.x() + side.getStepX(), c.y() + side.getStepY(), c.z() + side.getStepZ()))) {
               continue;
            }
            random.setSeed(seed);
            for (BakedQuad quad : model.getQuads(c.state(), side, random, ModelData.EMPTY, null)) {
               int tint = quad.isTinted() ? mc.getBlockColors().getColor(c.state(), null, null, quad.getTintIndex()) : -1;
               all.add(new Face(quad, c.x() - .5F, c.y(), c.z() - .5F, quad.isShade() ? shade(quad.getDirection()) : 1, tint));
            }
         }
      }
      return all.toArray(new Face[0]);
   }

   /** Draws a piece where the stack stands. */
   static void draw(int piece, PoseStack stack, int light) {
      if (DeepBake.shadowPass()) {
         return;
      }
      VertexConsumer out = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderType.cutoutMipped());
      float x = 0, y = 0, z = 0;
      stack.pushPose();
      for (Face f : faces(piece)) {
         if (f.x != x || f.y != y || f.z != z) {
            stack.translate(f.x - x, f.y - y, f.z - z);
            x = f.x;
            y = f.y;
            z = f.z;
         }
         float r = f.shade * (f.tint >> 16 & 255) / 255, g = f.shade * (f.tint >> 8 & 255) / 255, b = f.shade * (f.tint & 255) / 255;
         out.putBulkData(stack.last(), f.quad, r, g, b, 1.0F, light, OverlayTexture.NO_OVERLAY);
      }
      stack.popPose();
   }
}
