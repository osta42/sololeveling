package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.people.Look;
import com.huntercampaign.people.Posed;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Draws everybody of {@link Look#ALL}, each with their own body and picture. A fighter with one of these bodies registers it too. */
public final class PeopleRender<T extends Mob & Posed> extends MobRenderer<T, PeopleModel<T>> {
   private final Map<String, PeopleModel<T>> bodies = new HashMap<>();
   private final Map<String, ResourceLocation> skins = new HashMap<>();

   public PeopleRender(EntityRendererProvider.Context context) {
      super(context, new PeopleModel<>(Look.of("folk1"), context.bakeLayer(PeopleModel.layer("folk1"))), 0.45F);
      Look.ALL.forEach((who, look) -> {
         this.bodies.put(who, new PeopleModel<>(look, context.bakeLayer(PeopleModel.layer(who))));
         this.skins.put(who, Campaign.id("textures/entity/folk/" + who + ".png"));
      });
      this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
   }

   @Override
   public void render(T one, float yaw, float partial, PoseStack stack, MultiBufferSource buffer, int light) {
      if (one.gone()) {
         return;
      }
      Look look = Look.of(one.who());
      this.model = this.bodies.get(look.who);
      this.shadowRadius = 0.45F * (float)look.tall;
      super.render(one, yaw, partial, stack, buffer, light);
   }

   @Override
   protected float getShadowRadius(T one) {
      return one.gone() ? 0.0F : super.getShadowRadius(one);
   }

   @Override
   public ResourceLocation getTextureLocation(T one) {
      return this.skins.get(Look.of(one.who()).who);
   }

   @Override
   protected void scale(T one, PoseStack stack, float partial) {
      float tall = 0.9375F * (float)Look.of(one.who()).tall;
      stack.scale(tall, tall, tall);
   }
}
