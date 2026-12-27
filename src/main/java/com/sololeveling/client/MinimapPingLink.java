package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.Net;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import xaero.common.HudMod;
import xaero.common.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import xaero.hud.minimap.element.render.MinimapElementReader;
import xaero.hud.minimap.element.render.MinimapElementRenderInfo;
import xaero.hud.minimap.element.render.MinimapElementRenderLocation;
import xaero.hud.minimap.element.render.MinimapElementRenderProvider;
import xaero.hud.minimap.element.render.MinimapElementRenderer;

/**
 * Loaded only when Xaero's Minimap is there ({@link MinimapPing}). Xaero works out where on the map a ping lies, and keeps
 * one that is farther off at the map's edge; we draw a small diamond there. Read from Xaero's Minimap 26.6.0 for 1.21.1.
 */
final class MinimapPingLink extends MinimapElementRenderer<Net.Marks.Ping, Object> {
   private MinimapPingLink() {
      super(new Reader(), new Provider(), new Object());
   }

   /** False while Xaero is still starting. */
   static boolean add() {
      HudMod mod = HudMod.INSTANCE;
      if (mod == null || mod.getMinimap() == null || mod.getMinimap().getOverMapRendererHandler() == null) {
         return false;
      }
      mod.getMinimap().getOverMapRendererHandler().add(new MinimapPingLink());
      return true;
   }

   /** After Xaero's own marks (100), so a ping lies on top. */
   @Override
   public int getOrder() {
      return 200;
   }

   @Override
   public boolean shouldRender(MinimapElementRenderLocation location) {
      return location == MinimapElementRenderLocation.OVER_MINIMAP && MarkSettings.on(MarkSettings.PINGS);
   }

   @Override
   public void preRender(MinimapElementRenderInfo info, MultiBufferSource.BufferSource buffers, MultiTextureRenderTypeRendererProvider textures) {
   }

   @Override
   public void postRender(MinimapElementRenderInfo info, MultiBufferSource.BufferSource buffers, MultiTextureRenderTypeRendererProvider textures) {
      buffers.endBatch(RenderType.guiOverlay());
   }

   @Override
   public boolean renderElement(Net.Marks.Ping ping, boolean highlighted, boolean outOfBounds, double depth, float scale, double partialX, double partialY,
      MinimapElementRenderInfo info, GuiGraphics g, MultiBufferSource.BufferSource buffers) {
      PoseStack pose = g.pose();
      pose.pushPose();
      pose.translate(partialX, partialY, depth);
      // the map has a scale of its own: the diamond keeps the HUD's
      float unit = Math.abs(pose.last().pose().m00());
      unit = unit < 1.0E-3F ? 1.0F : 1.0F / unit;
      int color = MarkHud.color(ping.kind());
      VertexConsumer to = buffers.getBuffer(RenderType.guiOverlay());
      Matrix4f at = pose.last().pose();
      diamond(to, at, 5.5F * unit, 0xFF040C18);
      diamond(to, at, 4.5F * unit, color);
      diamond(to, at, 2.5F * unit, 0xFF040C18);
      diamond(to, at, 1.5F * unit, color);
      pose.popPose();
      MinimapPing.drawnAt = System.currentTimeMillis();
      return true;
   }

   private static void diamond(VertexConsumer to, Matrix4f at, float r, int color) {
      to.addVertex(at, 0.0F, -r, 0.0F).setColor(color);
      to.addVertex(at, -r, 0.0F, 0.0F).setColor(color);
      to.addVertex(at, 0.0F, r, 0.0F).setColor(color);
      to.addVertex(at, r, 0.0F, 0.0F).setColor(color);
   }

   private static final class Provider extends MinimapElementRenderProvider<Net.Marks.Ping, Object> {
      private Iterator<Net.Marks.Ping> pings = List.<Net.Marks.Ping>of().iterator();

      @Override
      public void begin(MinimapElementRenderLocation location, Object context) {
         this.pings = MarkHud.marks().pings().iterator();
      }

      @Override
      public boolean hasNext(MinimapElementRenderLocation location, Object context) {
         return this.pings.hasNext();
      }

      @Override
      public Net.Marks.Ping getNext(MinimapElementRenderLocation location, Object context) {
         return this.pings.next();
      }

      @Override
      public void end(MinimapElementRenderLocation location, Object context) {
      }
   }

   private static final class Reader extends MinimapElementReader<Net.Marks.Ping, Object> {
      private static Vec3 at(Net.Marks.Ping ping, float partial) {
         return MarkHud.where(Minecraft.getInstance(), ping, partial);
      }

      @Override
      public boolean isHidden(Net.Marks.Ping ping, Object context) {
         return false;
      }

      @Override
      public double getRenderX(Net.Marks.Ping ping, Object context, float partial) {
         return at(ping, partial).x;
      }

      @Override
      public double getRenderY(Net.Marks.Ping ping, Object context, float partial) {
         return at(ping, partial).y;
      }

      @Override
      public double getRenderZ(Net.Marks.Ping ping, Object context, float partial) {
         return at(ping, partial).z;
      }

      @Override
      public int getInteractionBoxLeft(Net.Marks.Ping ping, Object context, float partial) {
         return -6;
      }

      @Override
      public int getInteractionBoxRight(Net.Marks.Ping ping, Object context, float partial) {
         return 6;
      }

      @Override
      public int getInteractionBoxTop(Net.Marks.Ping ping, Object context, float partial) {
         return -6;
      }

      @Override
      public int getInteractionBoxBottom(Net.Marks.Ping ping, Object context, float partial) {
         return 6;
      }

      @Override
      public int getRenderBoxLeft(Net.Marks.Ping ping, Object context, float partial) {
         return -6;
      }

      @Override
      public int getRenderBoxRight(Net.Marks.Ping ping, Object context, float partial) {
         return 6;
      }

      @Override
      public int getRenderBoxTop(Net.Marks.Ping ping, Object context, float partial) {
         return -6;
      }

      @Override
      public int getRenderBoxBottom(Net.Marks.Ping ping, Object context, float partial) {
         return 6;
      }

      @Override
      public int getLeftSideLength(Net.Marks.Ping ping, Minecraft mc) {
         return 9;
      }

      @Override
      public String getMenuName(Net.Marks.Ping ping) {
         return ping.name();
      }

      @Override
      public String getFilterName(Net.Marks.Ping ping) {
         return ping.name();
      }

      @Override
      public int getMenuTextFillLeftPadding(Net.Marks.Ping ping) {
         return 0;
      }

      @Override
      public int getRightClickTitleBackgroundColor(Net.Marks.Ping ping) {
         return MarkHud.color(ping.kind());
      }

      @Override
      public boolean shouldScaleBoxWithOptionalScale() {
         return true;
      }
   }
}
