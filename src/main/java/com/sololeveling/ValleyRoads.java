package com.sololeveling;

import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What the System pays for a road to the castle all of whose eight fights were won within a day (docs/overhaul/VALLEY-JOURNEY.md,
 * 4.2). Which road, who was in enough of the fights and how often it may be paid is Hollow Crown's affair, which calls
 * {@link #cleared}; neither mod needs the other to compile.
 */
public final class ValleyRoads {
   /** The kind of {@link Net.SystemMessage}: a = the road, 0 to 3. Its number is shared with the constants there. */
   public static final int MESSAGE = 140;
   /** Reward Boxes for each hunter who was in at least half of the road's fights. */
   static final int BOXES = 1;
   /** The roads this hunter has made quiet, ever: one bit each. For the quest book. */
   static final String QUIET = "vale.roads";
   /** Hollow Crown's names of the four roads, for road.hollow_crown.<name>. */
   private static final String[] ROADS = {"kings", "bearers", "physic", "mourners"};

   private ValleyRoads() {
   }

   public static String key(int road) {
      return "road.hollow_crown." + ROADS[Math.clamp(road, 0, ROADS.length - 1)];
   }

   static void cleared(ServerPlayer player, int road) {
      PlayerData data = Sys.data(player);
      data.num(QUIET, data.num(QUIET) | 1 << Math.clamp(road, 0, ROADS.length - 1));
      Milestones.check(player);
      player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.REWARD_BOX.get(), BOXES));
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(MESSAGE, road, 0));
   }

   @SubscribeEvent
   public static void onStart(ServerAboutToStartEvent event) {
      try {
         Class.forName("com.hollowcrown.Vale").getField("roadCleared").set(null, (BiConsumer<ServerPlayer, Integer>)ValleyRoads::cleared);
      } catch (ReflectiveOperationException | LinkageError e) {
         // no Hollow Crown, or one from before the road fights: nothing to pay for
      }
   }
}
