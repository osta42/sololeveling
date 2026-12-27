package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.Deep;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;

/** Draws what lives and stands on the descent's floors; {@link FloorArt} says how it moves. */
final class FloorRender {
   private FloorRender() {
   }

   @SuppressWarnings("unchecked")
   static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer(Deep.THING.get(), Things::new);
      event.registerEntityRenderer(Deep.HURLED.get(), HurledRender::new);
      event.registerEntityRenderer(Deep.ASH_CHEST.get(), AshChestRender::new);
      for (var type : Deep.CREATURES) {
         event.registerEntityRenderer((net.minecraft.world.entity.EntityType<FloorMob>)type.get(), Creatures::new);
      }
   }

   private static final class Creatures extends EntityRenderer<FloorMob> {
      Creatures(EntityRendererProvider.Context context) {
         super(context);
      }

      @Override
      public ResourceLocation getTextureLocation(FloorMob mob) {
         return InventoryMenu.BLOCK_ATLAS;
      }

      @Override
      protected float getShadowRadius(FloorMob mob) {
         return mob.getBbWidth() * 0.6F;
      }

      @Override
      public void render(FloorMob mob, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
         String name = mob.fullShape();
         DeepArt.Shape shape = DeepArt.shape(name);
         FloorArt art = FloorArt.of(com.sololeveling.FloorPlan.byCode(name.substring(0, 3)));
         if (shape != null && art != null) {
            stack.pushPose();
            stack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot)));
            float s = mob.scale();
            stack.scale(s, s, s);
            DeepArt.Pose p = new DeepArt.Pose(shape.skin);
            float dying = mob.deathTime == 0 ? 0.0F : Math.clamp((mob.deathTime + partial) / mob.deathLasts(), 0.0F, 1.0F);
            art.pose(mob, name.substring(4), p, stack, partial, mob.tickCount + partial, mob.act(), mob.acting(partial), Math.min(1.0F, mob.walkAnimation.speed(partial)),
               mob.walkAnimation.position(partial) * 0.62F, dying);
            int seen = LightTexture.pack(Math.max(LightTexture.block(light), 6), LightTexture.sky(light));
            DeepArt.drawKept(shape, p, stack, buffers, seen, LivingEntityRenderer.getOverlayCoords(mob, 0.0F));
            stack.popPose();
         }
         super.render(mob, yaw, partial, stack, buffers, light);
      }
   }

   private static final class Things extends EntityRenderer<FloorProp> {
      private static final class Seen {
         int[] light;
         long looked;
      }

      /** For each floor's hall: the light at its parts, looked up again now and then. */
      private final Map<Integer, Seen> halls = new HashMap<>();

      Things(EntityRendererProvider.Context context) {
         super(context);
      }

      @Override
      public ResourceLocation getTextureLocation(FloorProp prop) {
         return InventoryMenu.BLOCK_ATLAS;
      }

      @Override
      public boolean shouldRender(FloorProp prop, Frustum frustum, double x, double y, double z) {
         return prop.hall() || super.shouldRender(prop, frustum, x, y, z);
      }

      @Override
      public void render(FloorProp prop, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
         String name = prop.shape();
         FloorArt art = name.isEmpty() ? null : FloorArt.of(prop.plan());
         DeepArt.Shape shape = art == null ? null : DeepArt.shape(name);
         if (shape == null) {
            return;
         }
         stack.pushPose();
         if (prop.getYRot() != 0.0F) {
            stack.mulPose(Axis.YP.rotationDegrees(-prop.getYRot()));
         }
         float s = prop.size();
         stack.scale(s, s, s);
         DeepArt.Pose p = new DeepArt.Pose(shape.skin);
         art.pose(prop, name.substring(4), p, stack, partial, prop.tickCount + partial, prop.state(), prop.since(partial));
         if (prop.hall()) {
            DeepArt.draw(shape, p, stack, buffers, this.lights(prop, shape), OverlayTexture.NO_OVERLAY, true);
         } else {
            // the light of the air above its foot: a thing set into the floor is not black
            BlockPos at = BlockPos.containing(prop.getX(), prop.getY() + 1.2, prop.getZ());
            int over = LevelRenderer.getLightColor(prop.level(), at);
            int seen = LightTexture.pack(Math.max(5, Math.max(LightTexture.block(light), LightTexture.block(over))), Math.max(LightTexture.sky(light), LightTexture.sky(over)));
            DeepArt.drawKept(shape, p, stack, buffers, seen, OverlayTexture.NO_OVERLAY);
         }
         stack.popPose();
      }

      private DeepArt.Light lights(FloorProp prop, DeepArt.Shape shape) {
         Seen seen = this.halls.computeIfAbsent(prop.plan().floor, k -> new Seen());
         int n = shape.skin.parts.size();
         long now = prop.level().getGameTime();
         if (seen.light == null || seen.light.length != n || now - seen.looked > 40 || now < seen.looked) {
            seen.looked = now;
            seen.light = new int[n];
            java.util.Arrays.fill(seen.light, -1);
         }
         int[] known = seen.light;
         return (x, y, z, part) -> {
            if (known[part] < 0) {
               int l = LevelRenderer.getLightColor(prop.level(), BlockPos.containing(prop.getX() + x, prop.getY() + y, prop.getZ() + z));
               known[part] = LightTexture.pack(Math.max(6, LightTexture.block(l)), LightTexture.sky(l));
            }
            return known[part];
         };
      }
   }
}
