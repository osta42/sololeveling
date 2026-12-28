package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.Mobs;
import com.sololeveling.Rank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import org.joml.Matrix4f;

/**
 * Enemy level nameplates: a small System plate above every levelled creature, "Lv. 43" and its rank letter in the
 * rank's colour (the same colours as the target frame). Drawn from {@code RenderNameTagEvent}, which every entity renderer
 * fires (GeckoLib's too), so modded mobs get one. It hides behind walls, for invisible creatures, with the GUI hidden and past
 * {@link #RANGE} blocks, and sits above the vanilla name tag when one is shown. A creature with a health bar
 * ({@link MobBars}) has its level there instead.
 */
final class Nameplates {
   /** Plates fade out from {@link #FADE} blocks and are gone at {@link #RANGE}. */
   static final double FADE = 18.0;
   static final double RANGE = 24.0;
   private static final float BASE_SCALE = 0.025F;
   private static final int LIGHT = LightTexture.FULL_BRIGHT;

   private Nameplates() {
   }

   static void render(RenderNameTagEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (!(event.getEntity() instanceof Mob mob) || mc.player == null || mc.options.hideGui || mob == mc.getCameraEntity() || MobBars.shown(mob)) {
         return;
      }
      int level = Mobs.level(mob);
      double distance = Math.sqrt(mc.getEntityRenderDispatcher().distanceToSqr(mob));
      float alpha = alpha(level, mob.isAlive() && !mob.isDeadOrDying(), mob.isInvisibleTo(mc.player), distance);
      if (alpha <= 0.0F) {
         return;
      }
      Vec3 tag = mob.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, mob.getViewYRot(event.getPartialTick()));
      if (tag == null) {
         return;
      }
      // above the vanilla name when the game draws one
      boolean named = event.canRender().isTrue() || event.canRender().isDefault() && mob.shouldShowName();
      PoseStack pose = event.getPoseStack();
      pose.pushPose();
      pose.translate(tag.x, tag.y + 0.5 + (named ? 0.3 : 0.0), tag.z);
      pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
      float scale = BASE_SCALE * scale(distance);
      pose.scale(scale, -scale, scale);
      plate(pose.last().pose(), event.getMultiBufferSource(), mc.font, level, alpha);
      pose.popPose();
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
      return 1.0F + (float)Math.clamp((distance - 6.0) / 18.0, 0.0, 1.0);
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
      // Pieces that never overlap, each a solid colour: the game sorts translucent quads by distance, so stacked layers
      // would come out in the wrong order. Only the fade with range makes them see-through.
      float x1 = x0 + w;
      float y1 = y0 + h;
      float bx = x1 - 1 - badgeW;
      int body = 0x081830;
      int frame = Ui.FRAME & 0xFFFFFF;
      // the glow just outside the frame, then the frame
      strips(quads, m, x0 - 1, y0 - 1, x1 + 1, y1 + 1, Ui.alpha(Ui.CYAN, a * 0x38 / 255));
      strips(quads, m, x0, y0, x1, y1, Ui.alpha(frame, a));
      // the rank stripe, the sheen row, the body, the badge divider and the badge
      quad(quads, m, x0 + 1, y0 + 1, x0 + 3, y1 - 1, -0.01F, Ui.alpha(rank.color, a));
      quad(quads, m, x0 + 3, y0 + 1, bx, y0 + 2, -0.01F, Ui.alpha(mix(body, Ui.CYAN, 0.35F), a));
      quad(quads, m, x0 + 3, y0 + 2, bx, y1 - 1, -0.01F, Ui.alpha(body, a));
      quad(quads, m, bx, y0 + 1, bx + 1, y1 - 1, -0.01F, Ui.alpha(mix(body, rank.color, 0.8F), a));
      quad(quads, m, bx + 1, y0 + 1, x1 - 1, y1 - 1, -0.01F, Ui.alpha(mix(body, rank.color, 0.28F), a));
      int ta = Math.max(8, a);
      font.drawInBatch(lv, x0 + 6, y0 + 2, Ui.alpha(Ui.TEXT, ta), false, m, buffers, Font.DisplayMode.NORMAL, 0, LIGHT);
      font.drawInBatch(letter, bx + 3, y0 + 2, Ui.alpha(mix(rank.color, 0xFFFFFF, 0.25F), ta), false, m, buffers, Font.DisplayMode.NORMAL, 0, LIGHT);
   }

   /** A one-unit frame along the inside of the rectangle, as four pieces. */
   private static void strips(VertexConsumer v, Matrix4f m, float x0, float y0, float x1, float y1, int argb) {
      quad(v, m, x0, y0, x1, y0 + 1, -0.01F, argb);
      quad(v, m, x0, y1 - 1, x1, y1, -0.01F, argb);
      quad(v, m, x0, y0 + 1, x0 + 1, y1 - 1, -0.01F, argb);
      quad(v, m, x1 - 1, y0 + 1, x1, y1 - 1, -0.01F, argb);
   }

   /** {@code a} moved {@code t} of the way to {@code b}, as an RGB colour. */
   static int mix(int a, int b, float t) {
      int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
      int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
      int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
      return r << 16 | g << 8 | bl;
   }

   private static void quad(VertexConsumer v, Matrix4f m, float x0, float y0, float x1, float y1, float z, int argb) {
      v.addVertex(m, x0, y0, z).setColor(argb).setLight(LIGHT);
      v.addVertex(m, x0, y1, z).setColor(argb).setLight(LIGHT);
      v.addVertex(m, x1, y1, z).setColor(argb).setLight(LIGHT);
      v.addVertex(m, x1, y0, z).setColor(argb).setLight(LIGHT);
   }
}
