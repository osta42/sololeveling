package com.huntercampaign.client;

import com.huntercampaign.chapters.Chapter3Thing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.client.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Jars, the book, the phial, the plug and who lies under a blanket, put together from the game's own blocks made small. */
final class Chapter3ThingRender extends EntityRenderer<Chapter3Thing> {
   private static final ItemStack PHIAL = new ItemStack(Items.POTION);

   static {
      PHIAL.set(DataComponents.POTION_CONTENTS, new PotionContents(java.util.Optional.empty(), java.util.Optional.of(0xD8324A), java.util.List.of()));
   }

   private final net.minecraft.client.model.geom.ModelPart head, hair;

   Chapter3ThingRender(EntityRendererProvider.Context context) {
      super(context);
      net.minecraft.client.model.geom.ModelPart all = context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER);
      this.head = all.getChild("head");
      this.hair = all.getChild("hat");
   }

   @Override
   public ResourceLocation getTextureLocation(Chapter3Thing thing) {
      return TextureAtlas.LOCATION_BLOCKS;
   }

   private static void block(PoseStack pose, MultiBufferSource buffers, int light, BlockState state, double x, double y, double z, double w, double h, double d) {
      pose.pushPose();
      pose.translate(x - w / 2, y, z - d / 2);
      pose.scale((float)w, (float)h, (float)d);
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
      pose.popPose();
   }

   @Override
   public void render(Chapter3Thing thing, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
      if (thing.spent()) {
         return;
      }
      boolean aimed = Minecraft.getInstance().crosshairPickEntity == thing;
      int lit = aimed ? 0xF000F0 : light;
      float age = thing.tickCount + partial;
      pose.pushPose();
      pose.mulPose(Axis.YP.rotationDegrees(-thing.getYRot()));
      switch (thing.kind()) {
         case Chapter3Thing.JAR -> {
            Block dye = thing.color() == Chapter3Thing.RED ? Blocks.RED_CONCRETE : thing.color() == Chapter3Thing.BLUE ? Blocks.BLUE_CONCRETE : thing.color() == Chapter3Thing.GREEN ? Blocks.GREEN_CONCRETE : thing.color() == Chapter3Thing.ASH ? Blocks.GRAY_CONCRETE_POWDER : thing.color() == Chapter3Thing.YELLOW ? Blocks.YELLOW_CONCRETE : Blocks.LIGHT_GRAY_CONCRETE;
            block(pose, buffers, lit, dye.defaultBlockState(), 0, 0.03, 0, 0.3, 0.3, 0.3);
            block(pose, buffers, lit, Blocks.TERRACOTTA.defaultBlockState(), 0, 0, 0, 0.34, 0.1, 0.34);
            block(pose, buffers, lit, Blocks.TERRACOTTA.defaultBlockState(), 0, 0.3, 0, 0.34, 0.05, 0.34);
            block(pose, buffers, lit, Blocks.BIRCH_PLANKS.defaultBlockState(), 0, 0.35, 0, 0.2, 0.1, 0.2);
         }
         case Chapter3Thing.BOOK -> {
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            pose.scale(0.75F, 0.75F, 0.75F);
            Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(Items.WRITABLE_BOOK), ItemDisplayContext.FIXED, lit, OverlayTexture.NO_OVERLAY, pose, buffers, thing.level(), thing.getId());
         }
         case Chapter3Thing.PHIAL -> {
            pose.translate(0.0F, 0.32F + 0.03F * (float)Math.sin(age * 0.08F), 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees(age * 1.4F));
            pose.scale(0.65F, 0.65F, 0.65F);
            Minecraft.getInstance().getItemRenderer().renderStatic(PHIAL, ItemDisplayContext.FIXED, 0xF000F0, OverlayTexture.NO_OVERLAY, pose, buffers, thing.level(), thing.getId());
         }
         case Chapter3Thing.PLUG -> {
            block(pose, buffers, lit, Blocks.STRIPPED_OAK_LOG.defaultBlockState(), 0, 0, 0, 0.84, 0.8, 0.84);
            block(pose, buffers, lit, Blocks.IRON_BLOCK.defaultBlockState(), 0, 0.16, 0, 0.88, 0.07, 0.88);
            block(pose, buffers, lit, Blocks.IRON_BLOCK.defaultBlockState(), 0, 0.58, 0, 0.88, 0.07, 0.88);
            block(pose, buffers, lit, Blocks.CHAIN.defaultBlockState(), 0, 0.8, 0, 0.8, 0.5, 0.8);
         }
         case Chapter3Thing.TIN -> {
            BlockState tin = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), dark = Blocks.GRAY_CONCRETE.defaultBlockState();
            block(pose, buffers, lit, tin, 0, 0, 0, 0.46, 0.16, 0.3);
            block(pose, buffers, lit, dark, 0, 0.155, 0, 0.4, 0.01, 0.24);
            block(pose, buffers, lit, Blocks.BONE_BLOCK.defaultBlockState(), -0.08, 0.16, 0.02, 0.14, 0.05, 0.12); // a heel of bread, four years old
            pose.pushPose(); // the lid, and what is scratched into it
            pose.translate(0.0F, 0.16F, -0.15F);
            pose.mulPose(Axis.XP.rotationDegrees(-18.0F));
            block(pose, buffers, lit, tin, 0, 0, 0, 0.46, 0.28, 0.03);
            for (int i = 0; i < 4; i++) {
               block(pose, buffers, lit, dark, -0.02 + 0.03 * (i % 2), 0.21 - i * 0.05, 0.016, 0.3 - 0.05 * (i % 3), 0.014, 0.004);
            }
            pose.popPose();
         }
         case Chapter3Thing.PEGS -> {
            BlockState wood = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), ink = Blocks.BLACK_CONCRETE.defaultBlockState();
            for (int s = -1; s <= 1; s += 2) {
               block(pose, buffers, lit, Blocks.BONE_BLOCK.defaultBlockState(), s * 0.62, 0, 0, 0.07, 1.05, 0.07);
            }
            for (int i = -4; i <= 4; i++) {
               double x = i * 0.135, y = 0.84 + 0.008 * i * i, swing = 0.02 * Math.sin(age * 0.06 + i);
               block(pose, buffers, lit, Blocks.WHITE_WOOL.defaultBlockState(), x, y + 0.11, 0, 0.14, 0.018, 0.018);
               block(pose, buffers, lit, wood, x, y - 0.1, swing, 0.065, 0.24, 0.05);
               block(pose, buffers, lit, ink, x - 0.016, y + 0.06, swing + 0.026, 0.011, 0.014, 0.004);
               block(pose, buffers, lit, ink, x + 0.016, y + 0.06, swing + 0.026, 0.011, 0.014, 0.004);
               if (i == 1) { // the crossest of them: two brows and a flat mouth
                  block(pose, buffers, lit, ink, x, y + 0.083, swing + 0.026, 0.05, 0.01, 0.004);
               }
               block(pose, buffers, lit, ink, x, y + 0.03, swing + 0.026, i == 1 ? 0.045 : 0.026, 0.009, 0.004);
            }
         }
         case Chapter3Thing.ELL -> {
            pose.mulPose(Axis.ZP.rotationDegrees(7.0F));
            block(pose, buffers, lit, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), 0, 0, 0, 0.11, 1.75, 0.06);
            for (int i = 1; i < 14; i++) {
               block(pose, buffers, lit, Blocks.BLACK_CONCRETE.defaultBlockState(), i % 4 == 0 ? 0.02 : 0.035, i * 0.12, 0.03, i % 4 == 0 ? 0.07 : 0.04, 0.012, 0.004);
            }
            for (double y : new double[] {0.74, 0.9, 1.03}) { // one, two, three years old
               block(pose, buffers, lit, Blocks.WHITE_CONCRETE.defaultBlockState(), 0, y, 0, 0.116, 0.022, 0.066);
            }
         }
         default -> {
            // somebody small under a blanket, breathing
            double breath = 0.012 * Math.sin(age * 0.05 + thing.getId());
            BlockState sheet = Blocks.WHITE_WOOL.defaultBlockState();
            int who = Math.floorMod(thing.blockPosition().hashCode(), 3) + 1;
            block(pose, buffers, light, sheet, 0, 0, -0.62, 0.62, 0.09, 0.42);
            pose.pushPose();
            pose.translate(0.0F, 0.29F, -0.38F);
            pose.mulPose(Axis.XP.rotationDegrees(84.0F));
            pose.mulPose(Axis.YP.rotationDegrees((thing.blockPosition().getX() & 1) == 0 ? 18.0F : -14.0F));
            pose.scale(0.86F, 0.86F, 0.86F);
            var skin = buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(com.huntercampaign.Campaign.id("textures/entity/folk/madder" + who + ".png")));
            this.head.render(pose, skin, light, OverlayTexture.NO_OVERLAY);
            this.hair.render(pose, skin, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
            block(pose, buffers, light, sheet, 0, 0, 0.2, 0.78, 0.05, 1.24);
            block(pose, buffers, light, sheet, 0, 0, -0.08, 0.6, 0.23 + breath, 0.56);
            block(pose, buffers, light, sheet, 0, 0.1, -0.06, 0.42, 0.17 + breath * 2, 0.44);
            block(pose, buffers, light, sheet, 0, 0, 0.36, 0.5, 0.2, 0.5);
            block(pose, buffers, light, sheet, -0.1, 0.1, 0.34, 0.17, 0.14, 0.5);
            block(pose, buffers, light, sheet, 0.1, 0.1, 0.38, 0.17, 0.12, 0.5);
            block(pose, buffers, light, sheet, 0, 0, 0.68, 0.4, 0.26, 0.17);
            block(pose, buffers, light, Blocks.SNOW_BLOCK.defaultBlockState(), 0, 0.02, -0.34, 0.64, 0.23 + breath, 0.07);
         }
      }
      pose.popPose();
      if (aimed && !thing.label().isEmpty() && Minecraft.getInstance().screen == null) {
         pose.pushPose();
         pose.translate(0.0F, 0.95F, 0.0F);
         pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
         pose.scale(0.02F, -0.02F, 0.02F);
         Component name = Component.literal(thing.label());
         this.getFont().drawInBatch(name, -this.getFont().width(name) / 2.0F, 0.0F, Ui.TEXT, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0xB0061226, 0xF000F0);
         pose.popPose();
      }
   }
}
