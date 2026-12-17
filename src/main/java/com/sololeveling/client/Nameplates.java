package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.Mobs;
import com.sololeveling.Rank;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Enemy level nameplates: a small System plate above every levelled creature, "Lv. 43" and its rank letter in the
 * rank's colour (the same colours as the target frame). Drawn after the entities, for any renderer, so modded and
 * animated mobs get one too. It hides behind walls, for invisible creatures, with the GUI hidden and past
 * {@link #RANGE} blocks, and sits above the vanilla name tag when one is shown.
 */
final class Nameplates {
   /** Plates fade out from {@link #FADE} blocks and are gone at {@link #RANGE}. */
   static final double FADE = 18.0;
   static final double RANGE = 24.0;
   private static final float BASE_SCALE = 0.025F;
   private static final int LIGHT = LightTexture.FULL_BRIGHT;

   private Nameplates() {
   }

   static void render(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || mc.player == null || mc.options.hideGui) {
         return;
      }
      Camera camera = event.getCamera();
      Vec3 eye = camera.getPosition();
      float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
      PoseStack pose = new PoseStack();
      boolean drew = false;
      for (Entity entity : mc.level.entitiesForRendering()) {
         if (!(entity instanceof Mob mob) || entity == camera.getEntity()) {
            continue;
         }
         int level = Mobs.level(mob);
         float alpha = alpha(level, mob.isAlive() && !mob.isDeadOrDying(), mob.isInvisibleTo(mc.player), Math.sqrt(mob.distanceToSqr(eye)));
         if (alpha <= 0.0F || !event.getFrustum().isVisible(mob.getBoundingBoxForCulling())) {
            continue;
         }
         Vec3 tag = mob.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, mob.getViewYRot(partial));
         if (tag == null) {
            continue;
         }
         double x = Mth.lerp(partial, mob.xOld, mob.getX()) - eye.x;
         double y = Mth.lerp(partial, mob.yOld, mob.getY()) - eye.y;
         double z = Mth.lerp(partial, mob.zOld, mob.getZ()) - eye.z;
         // above the vanilla name when the game draws one
         boolean named = mob.hasCustomName() && (mob.isCustomNameVisible() || mob == mc.crosshairPickEntity);
         pose.pushPose();
         pose.translate(x + tag.x, y + tag.y + 0.5 + (named ? 0.3 : 0.0), z + tag.z);
         pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
         float scale = BASE_SCALE * scale(Math.sqrt(mob.distanceToSqr(eye)));
         pose.scale(scale, -scale, scale);
         plate(pose.last().pose(), buffers, mc.font, level, alpha);
         pose.popPose();
         drew = true;
      }
      if (drew) {
         buffers.endBatch(RenderType.textBackground());
         buffers.endBatch();
      }
   }

   /** How opaque the plate is: 0 when it is not drawn at all. */
   static float alpha(int level, boolean alive, boolean invisible, double distance) {
      if (level <= 0 || !alive || invisible || distance > RANGE) {
         return 0.0F;
      }
      return distance <= FADE ? 1.0F : (float)((RANGE - distance) / (RANGE - FADE));
   }

   /** A little larger further off, so it stays readable at fighting distance without crowding up close. */
   static float scale(double distance) {
      return 1.0F + 0.5F * (float)Math.clamp((distance - 6.0) / 18.0, 0.0, 1.0);
   }

   /** The plate, centred on the origin, its bottom edge at y = 0 (y runs down). */
   private static void plate(Matrix4f m, MultiBufferSource buffers, Font font, int level, float alpha) {
      Rank rank = Rank.of(level);
      Component lv = Component.translatable("hud.solo_leveling.level", level);
      String letter = rank.name();
      int lvW = font.width(lv);
      int badgeW = font.width(letter) + 5;
      int w = 2 + 4 + lvW + 4 + badgeW + 2;
      int h = 12;
      float x0 = -w / 2.0F;
      float y0 = -h;
      VertexConsumer quads = buffers.getBuffer(RenderType.textBackground());
      int a = Math.round(alpha * 255.0F);
      // outer glow, frame, body (back to front)
      quad(quads, m, x0 - 1, y0 - 1, x0 + w + 1, y0 + h + 1, 0.04F, Ui.alpha(Ui.CYAN, a * 0x30 / 255));
      quad(quads, m, x0, y0, x0 + w, y0 + h, 0.03F, Ui.alpha(Ui.FRAME, a * 0xC0 / 255));
      quad(quads, m, x0 + 1, y0 + 1, x0 + w - 1, y0 + h - 1, 0.02F, Ui.alpha(0x081830, a * 0xE0 / 255));
      // the sheen under the top edge and the rank stripe on the left
      quad(quads, m, x0 + 1, y0 + 1, x0 + w - 1, y0 + 3, 0.015F, Ui.alpha(Ui.CYAN, a * 0x40 / 255));
      quad(quads, m, x0 + 1, y0 + 1, x0 + 3, y0 + h - 1, 0.01F, Ui.alpha(rank.color, a));
      // the rank badge
      float bx = x0 + w - 2 - badgeW;
      quad(quads, m, bx, y0 + 1, bx + badgeW, y0 + h - 1, 0.01F, Ui.alpha(rank.color, a * 0x48 / 255));
      quad(quads, m, bx, y0 + 1, bx + 1, y0 + h - 1, 0.005F, Ui.alpha(rank.color, a * 0xD0 / 255));
      int ta = Math.max(8, a);
      font.drawInBatch(lv, x0 + 6, y0 + 2, Ui.alpha(Ui.TEXT, ta), false, m, buffers, Font.DisplayMode.NORMAL, 0, LIGHT);
      font.drawInBatch(letter, bx + 3, y0 + 2, Ui.alpha(rank.color, ta), false, m, buffers, Font.DisplayMode.NORMAL, 0, LIGHT);
   }

   private static void quad(VertexConsumer v, Matrix4f m, float x0, float y0, float x1, float y1, float z, int argb) {
      v.addVertex(m, x0, y0, z).setColor(argb).setLight(LIGHT);
      v.addVertex(m, x0, y1, z).setColor(argb).setLight(LIGHT);
      v.addVertex(m, x1, y1, z).setColor(argb).setLight(LIGHT);
      v.addVertex(m, x1, y0, z).setColor(argb).setLight(LIGHT);
   }
}
