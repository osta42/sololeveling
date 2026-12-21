package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Combat;
import com.sololeveling.Fx;
import com.sololeveling.Mobs;
import com.sololeveling.Net;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Combat feedback in the world (look and feel 2, owner's quiz 2026-12-20): System damage numbers over enemies, a gold
 * glyph halo round a staggered enemy's head, and a small camera shake on a parry, a stagger and a boss's heavy blow
 * (scaled by Minecraft's Screen Effect Scale; off at 0).
 */
public final class CombatFx {
   static final int MAX_NUMBERS = 64;
   static final int OUTLINE = 0x02060C;
   static final int WHITE = 0xE8F6FF;
   private static final List<Number> NUMBERS = new ArrayList<>();
   private static final RandomSource RANDOM = RandomSource.create();
   private static float shake;
   private static long shakeAt;
   static int shown;

   private CombatFx() {
   }

   /** One floating number: where it started, which way it drifts, when, and how it looks. */
   record Number(int entity, Vec3 at, double drift, long born, String text, int colour, float size, float alpha, long life) {
   }

   static void onHit(Net.Hit hit) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return;
      }
      Entity entity = mc.level.getEntity(hit.entity());
      if (entity == null) {
         return;
      }
      boolean party = (hit.kind() & Net.Hit.PARTY) != 0;
      int kind = hit.kind() & 7;
      int colour = switch (kind) {
         case Net.Hit.CRIT -> Combat.STAGGER_GOLD;
         case Net.Hit.SKILL -> hit.color() == 0 ? Combat.PARRY_CYAN : hit.color();
         case Net.Hit.STAGGERED -> Combat.PARRY_CYAN;
         default -> WHITE;
      };
      float size = switch (kind) {
         case Net.Hit.CRIT -> 1.3F;
         case Net.Hit.SKILL -> 1.15F;
         case Net.Hit.STAGGERED -> 1.6F;
         default -> 1.0F;
      };
      Vec3 at = new Vec3(entity.getX() + (RANDOM.nextDouble() - 0.5) * entity.getBbWidth(), entity.getY() + entity.getBbHeight() * 0.5 + RANDOM.nextDouble() * 0.25, // chest height: from the head up they ran into the nameplate
         entity.getZ() + (RANDOM.nextDouble() - 0.5) * entity.getBbWidth());
      // a number that lands while others from the same creature are still fresh stacks above them
      long now = System.currentTimeMillis();
      int fresh = 0;
      for (Number n : NUMBERS) {
         if (n.entity == hit.entity() && now - n.born < 350L) {
            fresh++;
         }
      }
      at = at.add(0.0, Math.min(fresh, 4) * 0.32, 0.0);
      if (NUMBERS.size() >= MAX_NUMBERS) {
         NUMBERS.removeFirst();
      }
      NUMBERS.add(new Number(hit.entity(), at, (NUMBERS.size() % 2 == 0 ? 1.0 : -1.0) * (0.35 + RANDOM.nextDouble() * 0.45), now, format(hit.amount()), colour, party ? size * 0.8F : size,
         party ? 0.6F : 1.0F, kind == Net.Hit.NORMAL ? 900L : 1150L));
      shown++;
   }

   /** Whole numbers from 10 up, one decimal below, thousands as 1.2k. */
   static String format(float amount) {
      if (amount >= 10000.0F) {
         return String.format(Locale.ROOT, "%.1fk", amount / 1000.0F);
      }
      if (amount >= 10.0F) {
         return Integer.toString(Math.round(amount));
      }
      String s = String.format(Locale.ROOT, "%.1f", amount);
      return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
   }

   static void render(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || NUMBERS.isEmpty()) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      Font font = mc.font;
      Camera camera = event.getCamera();
      Vec3 cam = camera.getPosition();
      PoseStack pose = event.getPoseStack();
      MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
      long now = System.currentTimeMillis();
      for (Iterator<Number> it = NUMBERS.iterator(); it.hasNext();) {
         Number n = it.next();
         float t = (now - n.born) / (float)n.life;
         if (t >= 1.0F) {
            it.remove();
            continue;
         }
         // rises fast then settles; pops in large and shrinks to size; fades over the last 40%
         float rise = 1.0F - (1.0F - t) * (1.0F - t);
         float pop = t < 0.12F ? 1.6F - 0.6F * (t / 0.12F) : 1.0F;
         float alpha = n.alpha * Math.min(1.0F, (1.0F - t) / 0.4F);
         int a = Math.max(8, Math.round(alpha * 255.0F));
         pose.pushPose();
         // drawn a little toward the camera, so the creature's own body doesn't hide its number
         Vec3 toward = cam.subtract(n.at);
         Vec3 near = toward.lengthSqr() > 1.0 ? toward.normalize().scale(0.6) : Vec3.ZERO;
         // fans out to the side as the camera sees it (the drift used to run along the world x axis, so from the east or
         // west every number rose in one column over the nameplate) and rises less far
         org.joml.Vector3f left = camera.getLeftVector();
         double side = n.drift * (0.5 + rise);
         pose.translate(n.at.x - cam.x + near.x + left.x() * side, n.at.y - cam.y + near.y + rise * 0.45, n.at.z - cam.z + near.z + left.z() * side);
         pose.mulPose(camera.rotation());
         float scale = 0.04F * n.size * pop;
         pose.scale(scale, -scale, scale);
         var text = Component.literal(n.text).getVisualOrderText();
         font.drawInBatch8xOutline(text, -font.width(n.text) / 2.0F, 0.0F, (a << 24) | n.colour, (a << 24) | OUTLINE, pose.last().pose(), buffers, 0xF000F0);
         pose.popPose();
      }
      buffers.endBatch();
   }

   /** Every other tick: a turning ring of gold glyphs round the head of each staggered creature close by. */
   static void tick(Minecraft mc) {
      if (mc.level == null || mc.player == null || mc.isPaused()) {
         return;
      }
      long time = mc.level.getGameTime();
      if (time % 2L != 0L) {
         return;
      }
      for (Entity entity : mc.level.entitiesForRendering()) {
         if (!(entity instanceof LivingEntity living) || entity.distanceToSqr(mc.player) > 32.0 * 32.0 || !living.hasData(Mobs.POSTURE)
            || living.getData(Mobs.POSTURE) < Combat.STAGGERED) {
            continue;
         }
         double radius = entity.getBbWidth() * 0.5 + 0.35;
         double y = entity.getY() + entity.getBbHeight() + 0.25;
         for (int k = 0; k < 3; k++) {
            double angle = time * 0.25 + k * Mth.TWO_PI / 3.0;
            mc.level.addParticle(Fx.of(Fx.GLYPH, Combat.STAGGER_GOLD), entity.getX() + Math.cos(angle) * radius, y, entity.getZ() + Math.sin(angle) * radius,
               0.0, -0.02, 0.0);
         }
      }
   }

   /** A small camera shake: strength 1 is a stagger. */
   static void shake(float strength) {
      shake = Math.max(strength, shake * decay(System.currentTimeMillis() - shakeAt));
      shakeAt = System.currentTimeMillis();
   }

   private static float decay(long ms) {
      return Math.max(0.0F, 1.0F - ms / 260.0F);
   }

   static void onCamera(ViewportEvent.ComputeCameraAngles event) {
      long ms = System.currentTimeMillis() - shakeAt;
      float left = shake * decay(ms);
      if (left <= 0.0F) {
         return;
      }
      float scale = Minecraft.getInstance().options.screenEffectScale().get().floatValue();
      if (scale <= 0.0F) {
         return;
      }
      float amount = left * left * scale * 1.1F;
      event.setPitch(event.getPitch() + (float)Math.sin(ms * 0.11) * amount);
      event.setYaw(event.getYaw() + (float)Math.sin(ms * 0.083 + 1.3) * amount * 0.7F);
      event.setRoll(event.getRoll() + (float)Math.sin(ms * 0.07 + 2.1) * amount * 0.5F);
   }
}
