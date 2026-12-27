// Only names and signatures, written by hand for the compiler: none of it is Xaero's code, and none of it goes into our jar (build.gradle).
package xaero.hud.minimap.element.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import xaero.common.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;

public abstract class MinimapElementRenderer<E, RC> implements Comparable<MinimapElementRenderer<?, ?>> {
   public MinimapElementRenderer(MinimapElementReader<E, RC> reader, MinimapElementRenderProvider<E, RC> provider, RC context) {
   }

   public int getOrder() {
      throw new AssertionError();
   }

   @Override
   public int compareTo(MinimapElementRenderer<?, ?> other) {
      throw new AssertionError();
   }

   public abstract boolean renderElement(E element, boolean highlighted, boolean outOfBounds, double depth, float scale, double partialX, double partialY,
      MinimapElementRenderInfo info, GuiGraphics g, MultiBufferSource.BufferSource buffers);

   public abstract void preRender(MinimapElementRenderInfo info, MultiBufferSource.BufferSource buffers, MultiTextureRenderTypeRendererProvider textures);

   public abstract void postRender(MinimapElementRenderInfo info, MultiBufferSource.BufferSource buffers, MultiTextureRenderTypeRendererProvider textures);

   public abstract boolean shouldRender(MinimapElementRenderLocation location);
}
