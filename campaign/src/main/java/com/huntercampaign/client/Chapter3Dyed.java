package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.chapters.Chapter3;
import com.huntercampaign.people.Folk;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Madder's people wear their colours again once the town has them. Only in a world of one's own: on a server that stands elsewhere
 * they stay as they were. The town's renderer keeps its pictures to itself, so they are changed there from outside.
 */
final class Chapter3Dyed {
   private static final List<String> DYED = List.of("orla", "bastian", "corwen", "madder1", "madder2", "madder3", "pia", "pia_red");
   private static Object worn;
   private static boolean bright;

   private Chapter3Dyed() {
   }

   @SuppressWarnings("unchecked")
   static void tick(ClientTickEvent.Post event) {
      Minecraft game = Minecraft.getInstance();
      if (game.level == null || game.player == null || game.player.tickCount % 10 != 0) {
         return;
      }
      boolean now = game.getSingleplayerServer() != null && Chapter3.coloured;
      for (Entity one : game.level.entitiesForRendering()) {
         if (one instanceof Folk && game.getEntityRenderDispatcher().getRenderer(one) instanceof PeopleRender<?> render) {
            if (worn == render && bright == now) {
               return;
            }
            try {
               var field = PeopleRender.class.getDeclaredField("skins");
               field.setAccessible(true);
               Map<String, ResourceLocation> skins = (Map<String, ResourceLocation>)field.get(render);
               for (String who : DYED) {
                  skins.put(who, Campaign.id(now ? "textures/entity/c3/" + who + "_dyed.png" : "textures/entity/folk/" + who + ".png"));
               }
            } catch (ReflectiveOperationException e) {
               Campaign.LOG.warn("[campaign] Madder's people stay white", e);
            }
            worn = render;
            bright = now;
            return;
         }
      }
   }
}
