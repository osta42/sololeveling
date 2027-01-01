package com.huntercampaign.client;

import com.huntercampaign.scenes.Wagon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * The cart, put together from the game's own blocks made small: a bed of spruce boards between rails, four spoked wheels that
 * turn as far as it goes, hoops with a wool cover over the load, a bench, a shaft, and the one lantern on its iron arm.
 */
final class SceneWagonRender extends EntityRenderer<Wagon> {
   private static final BlockState BOARDS = Blocks.SPRUCE_PLANKS.defaultBlockState(), DARK = Blocks.DARK_OAK_PLANKS.defaultBlockState(), LOG = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X),
      OAK = Blocks.STRIPPED_OAK_WOOD.defaultBlockState(), IRON = Blocks.POLISHED_DEEPSLATE.defaultBlockState(), CLOTH = Blocks.WHITE_WOOL.defaultBlockState(), WORN = Blocks.LIGHT_GRAY_WOOL.defaultBlockState(), TIE = Blocks.BROWN_WOOL.defaultBlockState();
   private final BlockRenderDispatcher blocks;

   SceneWagonRender(EntityRendererProvider.Context context) {
      super(context);
      this.blocks = context.getBlockRenderDispatcher();
      this.shadowRadius = 1.1F;
   }

   @Override
   public ResourceLocation getTextureLocation(Wagon wagon) {
      return TextureAtlas.LOCATION_BLOCKS;
   }

   @Override
   public boolean shouldRender(Wagon wagon, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
      return true; // one sits in it: its box alone says too little
   }

   /** A beam of this block: middle and size in blocks; x to the left, z forward. */
   private void beam(PoseStack pose, MultiBufferSource buffers, int light, BlockState of, double x, double y, double z, double wide, double tall, double deep) {
      beam(this.blocks, pose, buffers, light, of, x, y, z, wide, tall, deep);
   }

   private static void beam(BlockRenderDispatcher blocks, PoseStack pose, MultiBufferSource buffers, int light, BlockState of, double x, double y, double z, double wide, double tall, double deep) {
      pose.pushPose();
      pose.translate(x - wide / 2.0, y - tall / 2.0, z - deep / 2.0);
      pose.scale((float)wide, (float)tall, (float)deep);
      blocks.renderSingleBlock(of, pose, buffers, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
      pose.popPose();
   }

   private void wheel(PoseStack pose, MultiBufferSource buffers, int light, double x, double z, double r, float rolled) {
      pose.pushPose();
      pose.translate(x, r, z);
      pose.mulPose(Axis.XP.rotation((float)(rolled / r)));
      int parts = 12;
      for (int i = 0; i < parts; i++) {
         pose.pushPose();
         pose.mulPose(Axis.XP.rotationDegrees(i * 360.0F / parts));
         double side = 2.0 * r * Math.tan(Math.PI / parts) * 1.04;
         this.beam(pose, buffers, light, i % 2 == 0 ? OAK : LOG, 0.0, r - 0.055, 0.0, 0.1, 0.1, side);
         this.beam(pose, buffers, light, IRON, 0.0, r - 0.004, 0.0, 0.085, 0.022, side);
         if (i % 2 == 0) {
            this.beam(pose, buffers, light, OAK, 0.0, r * 0.5, 0.0, 0.055, r - 0.1, 0.055);
         }
         pose.popPose();
      }
      this.beam(pose, buffers, light, DARK, 0.0, 0.0, 0.0, 0.2, 0.18, 0.18);
      this.beam(pose, buffers, light, IRON, 0.0, 0.0, 0.0, 0.24, 0.08, 0.08);
      pose.popPose();
   }

   private void sack(PoseStack pose, MultiBufferSource buffers, int light, double x, double y, double z, float turn, float lies) {
      sack(this.blocks, pose, buffers, light, x, y, z, turn, lies);
   }

   /** A flour sack, standing on its foot. */
   static void sack(BlockRenderDispatcher blocks, PoseStack pose, MultiBufferSource buffers, int light, double x, double y, double z, float turn, float lies) {
      pose.pushPose();
      pose.translate(x, y, z);
      pose.mulPose(Axis.YP.rotationDegrees(turn));
      pose.mulPose(Axis.ZP.rotationDegrees(lies));
      beam(blocks, pose, buffers, light, CLOTH, 0.0, 0.22, 0.0, 0.36, 0.44, 0.3);
      beam(blocks, pose, buffers, light, CLOTH, 0.0, 0.2, 0.0, 0.42, 0.3, 0.36);
      beam(blocks, pose, buffers, light, TIE, 0.0, 0.46, 0.0, 0.17, 0.04, 0.17);
      beam(blocks, pose, buffers, light, CLOTH, 0.0, 0.51, 0.0, 0.22, 0.08, 0.2);
      pose.popPose();
   }

   @Override
   public void render(Wagon wagon, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
      float rolled = Mth.lerp(partial, wagon.rolledO, wagon.rolled), tip = Mth.lerp(partial, wagon.tipO, wagon.tip), age = wagon.tickCount + partial;
      pose.pushPose();
      pose.mulPose(Axis.YP.rotationDegrees(-yaw));
      pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partial, wagon.xRotO, wagon.getXRot())));
      if (tip > 0.0F) { // over on its left wheels
         pose.translate(0.1 * tip / 90.0, -0.24 * tip / 90.0, 0.0);
         pose.mulPose(Axis.ZP.rotationDegrees(-tip));
         pose.translate(-0.9 * tip / 90.0, 0.0, 0.0);
      }
      if (wagon.kind() == Wagon.HAND) {
         this.hand(wagon, pose, buffers, light, rolled);
      } else {
         this.cart(wagon, pose, buffers, light, rolled, partial, age, tip);
      }
      pose.popPose();
      super.render(wagon, yaw, partial, pose, buffers, light);
   }

   private void hand(Wagon wagon, PoseStack pose, MultiBufferSource buffers, int light, float rolled) {
      this.wheel(pose, buffers, light, 0.58, 0.1, 0.4, rolled);
      this.wheel(pose, buffers, light, -0.58, 0.1, 0.4, rolled);
      this.beam(pose, buffers, light, DARK, 0.0, 0.4, 0.1, 1.1, 0.07, 0.07);
      for (int i = 0; i < 4; i++) {
         this.beam(pose, buffers, light, i % 2 == 0 ? BOARDS : LOG, -0.36 + i * 0.24, 0.5, 0.1, 0.23, 0.07, 1.5);
      }
      for (int s = -1; s <= 1; s += 2) {
         this.beam(pose, buffers, light, BOARDS, s * 0.5, 0.64, 0.1, 0.06, 0.2, 1.5);
         this.beam(pose, buffers, light, OAK, s * 0.42, 0.55, -1.0, 0.07, 0.07, 0.9);
         this.beam(pose, buffers, light, DARK, s * 0.42, 0.22, -0.55, 0.06, 0.44, 0.06);
      }
      this.beam(pose, buffers, light, OAK, 0.0, 0.55, -1.42, 0.9, 0.06, 0.06);
      this.beam(pose, buffers, light, BOARDS, 0.0, 0.64, 0.84, 1.0, 0.2, 0.06);
      for (int i = 0; i < wagon.load(); i++) {
         this.sack(pose, buffers, light, (i % 2 - 0.5) * 0.46, 0.53 + i / 4 * 0.36, (i / 2 % 2 - 0.3) * 0.5, i * 37.0F, i % 3 == 0 ? 6.0F : -5.0F);
      }
   }

   private void cart(Wagon wagon, PoseStack pose, MultiBufferSource buffers, int light, float rolled, float partial, float age, float tip) {
      boolean broken = tip > 1.0F;
      // wheels and axles; the one that broke lies by itself
      this.wheel(pose, buffers, light, 0.95, -1.0, 0.58, rolled);
      this.wheel(pose, buffers, light, -0.95, -1.0, 0.58, rolled);
      this.wheel(pose, buffers, light, -0.95, 0.95, 0.48, rolled);
      if (!broken) {
         this.wheel(pose, buffers, light, 0.95, 0.95, 0.48, rolled);
      }
      this.beam(pose, buffers, light, DARK, 0.0, 0.56, -1.0, 1.9, 0.1, 0.1);
      this.beam(pose, buffers, light, DARK, 0.0, 0.48, 0.95, 1.9, 0.1, 0.1);
      this.beam(pose, buffers, light, DARK, 0.0, 0.62, -0.1, 0.14, 0.12, 2.9);
      // the bed: seven boards, no two quite alike
      for (int i = 0; i < 7; i++) {
         this.beam(pose, buffers, light, i % 3 == 1 ? LOG : BOARDS, -0.66 + i * 0.22, 0.72 + (i % 2) * 0.006, -0.2, 0.21, 0.07, 3.1 - (i % 3) * 0.05);
      }
      for (int s = -1; s <= 1; s += 2) {
         this.beam(pose, buffers, light, BOARDS, s * 0.79, 0.88, -0.55, 0.06, 0.24, 2.4);
         this.beam(pose, buffers, light, LOG, s * 0.79, 1.12, -0.55, 0.06, 0.16, 2.4);
         for (int i = 0; i < 4; i++) {
            this.beam(pose, buffers, light, DARK, s * 0.83, 0.94, -1.68 + i * 0.76, 0.06, 0.56, 0.08);
         }
      }
      this.beam(pose, buffers, light, BOARDS, 0.0, 0.96, -1.74, 1.56, 0.4, 0.06);
      // the bench with its foot board, and the shaft
      this.beam(pose, buffers, light, BOARDS, 0.0, 1.24, 0.5, 1.5, 0.08, 0.44);
      this.beam(pose, buffers, light, DARK, 0.0, 1.5, 0.3, 1.5, 0.14, 0.05);
      for (int s = -1; s <= 1; s += 2) {
         this.beam(pose, buffers, light, DARK, s * 0.68, 1.02, 0.5, 0.07, 0.44, 0.38);
         this.beam(pose, buffers, light, DARK, s * 0.68, 1.38, 0.3, 0.06, 0.3, 0.05);
      }
      pose.pushPose();
      pose.translate(0.0, 0.84, 1.34);
      pose.mulPose(Axis.XP.rotationDegrees(28.0F));
      this.beam(pose, buffers, light, BOARDS, 0.0, 0.1, 0.0, 1.5, 0.34, 0.06);
      pose.popPose();
      this.beam(pose, buffers, light, OAK, 0.0, 0.58, broken ? 1.75 : 2.7, 0.1, 0.1, broken ? 1.5 : 3.2);
      if (!broken) {
         this.beam(pose, buffers, light, OAK, 0.0, 0.62, 2.2, 1.9, 0.08, 0.1);
      }
      // the load
      for (int i = 0; i < wagon.load(); i++) {
         this.sack(pose, buffers, light, (i % 2 - 0.5) * 0.7, 0.76 + i / 4 * 0.4, -0.45 - i / 2 % 2 * 0.62, 20.0F + i * 41.0F, i % 2 == 0 ? 7.0F : -9.0F);
      }
      this.cover(pose, buffers, light, age, broken);
      this.lantern(wagon, pose, buffers, light, partial, age, broken);
   }

   /** Five hoops and the cloth over them, in strips, with one patch and a hem that stirs. */
   private void cover(PoseStack pose, MultiBufferSource buffers, int light, float age, boolean broken) {
      int strips = 9;
      double from = -1.78, to = -0.02, rx = 0.84, ry = 0.95, foot = 1.2;
      for (int i = 0; i < strips; i++) {
         double a0 = Math.PI * i / strips, a1 = Math.PI * (i + 1) / strips, am = (a0 + a1) / 2.0;
         double x0 = Math.cos(a0) * rx, y0 = Math.sin(a0) * ry, x1 = Math.cos(a1) * rx, y1 = Math.sin(a1) * ry;
         double long1 = Math.hypot(x1 - x0, y1 - y0) + 0.03;
         float turn = (float)Math.toDegrees(Math.atan2(y1 - y0, x1 - x0));
         pose.pushPose();
         pose.translate((x0 + x1) / 2.0, foot + (y0 + y1) / 2.0 + Math.sin(age * 0.11 + i) * 0.006, 0.0);
         pose.mulPose(Axis.ZP.rotationDegrees(turn));
         boolean hole = broken && (i == 2 || i == 3);
         for (int j = 0; j < 3; j++) {
            if (hole && j == 1) {
               continue;
            }
            double part = (to - from) / 3.0;
            this.beam(pose, buffers, light, i == 6 && j == 1 || (i * 5 + j * 3) % 7 == 0 ? WORN : CLOTH, 0.0, 0.0, from + part * (j + 0.5), long1, 0.035 + (i + j) % 2 * 0.004, part + 0.004);
         }
         pose.popPose();
         for (int j = 0; j < 4; j++) { // the hoops, seen from inside
            pose.pushPose();
            pose.translate(Math.cos(am) * (rx - 0.05), foot + Math.sin(am) * (ry - 0.05), from + 0.05 + j * (to - from - 0.1) / 3.0);
            pose.mulPose(Axis.ZP.rotationDegrees(turn));
            this.beam(pose, buffers, light, OAK, 0.0, 0.0, 0.0, long1, 0.04, 0.05);
            pose.popPose();
         }
      }
   }

   private void lantern(Wagon wagon, PoseStack pose, MultiBufferSource buffers, int light, float partial, float age, boolean broken) {
      // a post beside the bench with an arm in front of both: the one light, and both can see it
      this.beam(pose, buffers, light, DARK, -0.84, 1.95, 1.1, 0.07, 1.9, 0.07);
      this.beam(pose, buffers, light, DARK, -0.52, 2.86, 1.1, 0.7, 0.06, 0.06);
      this.beam(pose, buffers, light, IRON, -0.2, 2.8, 1.1, 0.05, 0.1, 0.05);
      if (broken) {
         return;
      }
      float since = wagon.sinceLean(partial), lean = since < 0.0F || since > 90.0F ? 0.0F : (float)(Math.sin(Math.min(1.0F, since / 14.0F) * Math.PI / 2.0) * Math.clamp((90.0F - since) / 50.0F, 0.0F, 1.0F));
      pose.pushPose();
      pose.translate(-0.2, 2.78, 1.1);
      float speed = (float)Math.min(1.0, (wagon.rolled - wagon.rolledO) * 9.0);
      pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(age * 0.16F) * (1.5F + 7.0F * speed)));
      pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * 0.11F + 1.0F) * (1.0F + 5.0F * speed) + lean * 32.0F));
      pose.translate(-0.3, -0.62, -0.3);
      pose.scale(0.6F, 0.6F, 0.6F);
      this.blocks.renderSingleBlock(Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), pose, buffers, 0xF000F0, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
      pose.popPose();
   }
}
