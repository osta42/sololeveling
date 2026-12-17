package com.sololeveling;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The boss ladder: every boss the families file lists that exists in this game, and which of them a hunter has beaten.
 * A kill counts for the hunter who struck the last blow and for everyone who was paid a share of it. The list is sent
 * to each client when it joins and whenever the data is reloaded; the kills live in the hunter's own data.
 */
public final class Bosses {
   /** One boss on the ladder: its id and the health it has before any level is added. */
   public record Entry(String id, int health) {
   }

   private Bosses() {
   }

   /** The installed bosses, weakest first. */
   public static List<Entry> list() {
      List<Entry> list = new ArrayList<>();
      for (ResourceLocation id : Families.bossIds()) {
         if (BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            list.add(new Entry(id.toString(), health(BuiltInRegistries.ENTITY_TYPE.get(id))));
         }
      }
      list.sort(Comparator.comparingInt(Entry::health).thenComparing(Entry::id));
      return list;
   }

   @SuppressWarnings("unchecked")
   static int health(EntityType<?> type) {
      try {
         EntityType<? extends LivingEntity> living = (EntityType<? extends LivingEntity>)type;
         if (DefaultAttributes.hasSupplier(living) && DefaultAttributes.getSupplier(living).hasAttribute(Attributes.MAX_HEALTH)) {
            return (int)Math.round(DefaultAttributes.getSupplier(living).getBaseValue(Attributes.MAX_HEALTH));
         }
      } catch (RuntimeException e) {
         // not a living thing, or a mod's attributes are not there: listed without a number
      }
      return 0;
   }

   public static boolean listed(EntityType<?> type) {
      return Families.boss(type);
   }

   /** How often the hunter has beaten this boss. */
   public static int kills(PlayerData data, String id) {
      return data.extra.getCompound("bosses").getInt(id);
   }

   /** How many different bosses the hunter has beaten. */
   public static int beaten(PlayerData data) {
      return data.extra.getCompound("bosses").size();
   }

   private static void record(ServerPlayer player, String id) {
      PlayerData data = Sys.data(player);
      CompoundTag bosses = data.extra.getCompound("bosses").copy();
      bosses.putInt(id, bosses.getInt(id) + 1);
      data.extra.put("bosses", bosses);
      player.syncData(SoloLeveling.DATA);
   }

   /** A listed boss has died: the killer and everyone paid a share of it have beaten it. */
   static void onKill(ServerPlayer killer, LivingEntity dead, Collection<UUID> shared) {
      if (!listed(dead.getType())) {
         return;
      }
      String id = BuiltInRegistries.ENTITY_TYPE.getKey(dead.getType()).toString();
      record(killer, id);
      for (UUID other : shared) {
         ServerPlayer player = other.equals(killer.getUUID()) ? null : Party.lookup.apply(other);
         if (player != null) {
            record(player, id);
         }
      }
   }

   @SubscribeEvent
   public static void onSync(OnDatapackSyncEvent event) {
      Net.BossList list = new Net.BossList(list());
      event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, list));
   }
}
