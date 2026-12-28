package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Where XP comes from, and the upkeep that keeps a player's stats applied. */
public final class Events {
   public static final TagKey<EntityType<?>> BOSSES = tag("bosses");
   public static final TagKey<EntityType<?>> ELITES = tag("elites");
   public static final TagKey<EntityType<?>> MONSTERS = tag("monsters");

   /** Kills in one chunk before it stops paying, and how long the count lasts. */
   static final int FARM_LIMIT = 15;
   static final long FARM_WINDOW_TICKS = 20L * 300L;
   static final double SHARE_DISTANCE = 64.0;

   /** Per player: chunk -> {kills, tick the window opened}. Not saved; a restart clears it. */
   private final Map<UUID, Map<Long, long[]>> farming = new HashMap<>();

   private static TagKey<EntityType<?>> tag(String name) {
      return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, name));
   }

   public enum Category {
      NONE, MONSTER, ELITE, BOSS
   }

   public static Category category(LivingEntity entity) {
      EntityType<?> type = entity.getType();
      if (CitadelSpoils.boss(entity) || entity instanceof AshLord) {
         // the Citadel makes bosses of creatures their own mods count as monsters
         return Category.BOSS;
      }
      if (type.builtInRegistryHolder().is(BOSSES)) {
         return Category.BOSS;
      } else if (type.builtInRegistryHolder().is(ELITES)) {
         return Category.ELITE;
      } else if (type.builtInRegistryHolder().is(MONSTERS) || entity instanceof Enemy) {
         // any hostile mob counts, so a mod nobody listed never pays zero
         return Category.MONSTER;
      }
      return Category.NONE;
   }

   /** XP for a kill, before anti-farming. Elites and bosses also pay a share of what the killer's level needs. */
   public static long killXp(Category category, float maxHealth, int killerLevel) {
      long needed = Sys.rewardBasis(killerLevel);
      return switch (category) {
         case BOSS -> Math.max(Math.round(Math.clamp(maxHealth * 2.0, 500.0, 5000.0)), Math.round(needed * 0.15));
         case ELITE -> Math.max(Math.round(Math.clamp(maxHealth * 1.5, 75.0, 400.0)), Math.round(needed * 0.02));
         case MONSTER -> Math.round(Math.min(maxHealth, 100.0F));
         case NONE -> 0L;
      };
   }

   @SubscribeEvent
   public void onDeath(LivingDeathEvent event) {
      LivingEntity dead = event.getEntity();
      if (dead instanceof Player || !(dead.level() instanceof net.minecraft.server.level.ServerLevel world)) {
         return;
      }
      if (!(event.getSource().getEntity() instanceof ServerPlayer killer) || dead.getTags().contains(GateStage.WORTHLESS)) {
         return;
      }
      Category category = category(dead);
      if (category == Category.NONE) {
         return;
      }
      Quests.onKill(killer);
      Jobs.onKill(killer, category);
      if (category != Category.BOSS && this.farmed(killer, dead)) {
         RaidRegistry.onKill(killer, dead, 0L);
         return;
      }
      long xp = killXp(category, (float)(dead.getMaxHealth() / Mobs.tougher(dead) / CitadelSpoils.descentHealth(dead)), Sys.data(killer).level);
      xp = Math.max(1L, Math.round(xp * Mobs.xpFactor(Mobs.level(dead), Sys.data(killer).level)));
      // even inside a party, by damage dealt between parties; alone, the killer has it all
      Map<UUID, Long> shares = Party.shareKill(killer, dead, xp);
      Bosses.onKill(killer, dead, shares.keySet());
      RaidRegistry.onKill(killer, dead, xp);
   }

   /** Counts the kill and says whether this chunk has stopped paying for this player. */
   private boolean farmed(ServerPlayer killer, LivingEntity dead) {
      long now = killer.level().getGameTime();
      long chunk = ChunkPos.asLong(dead.blockPosition());
      long[] entry = this.farming.computeIfAbsent(killer.getUUID(), id -> new HashMap<>()).computeIfAbsent(chunk, c -> new long[]{0L, now});
      if (now - entry[1] > FARM_WINDOW_TICKS) {
         entry[0] = 0L;
         entry[1] = now;
      }
      return ++entry[0] > FARM_LIMIT;
   }

   @SubscribeEvent
   public void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (paysXp(event.getAdvancement().value())) {
            Sys.addXp(player, advancementXp(event.getAdvancement().value().display().get().getType()));
         }
      }
   }

   /**
    * Whether an advancement is worth hunter XP: it has a display the player sees (a toast or a chat line) and is not a
    * tab's root. Most mods grant their root the moment a hunter joins, which put a new hunter at level 5 within a minute
    * (owner, 2026-12-21).
    */
   public static boolean paysXp(net.minecraft.advancements.Advancement advancement) {
      return advancement.parent().isPresent() && advancement.display().filter(d -> d.shouldShowToast() || d.shouldAnnounceChat()).isPresent();
   }

   public static long advancementXp(AdvancementType type) {
      return switch (type) {
         case TASK -> 40L;
         case GOAL -> 100L;
         case CHALLENGE -> 300L;
      };
   }

   @SubscribeEvent
   public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Sys.migrate(player);
         Sys.repriceStats(player);
         Sys.applyAttributes(player);
         PuffishLink.sync(player);
         player.syncData(SoloLeveling.DATA);
      }
   }

   @SubscribeEvent
   public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Sys.applyAttributes(player);
         player.setHealth(player.getMaxHealth());
         player.syncData(SoloLeveling.DATA);
      }
   }

   @SubscribeEvent
   public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      this.farming.remove(event.getEntity().getUUID());
   }

   /** Mana comes back at 2% of the maximum a second. */
   @SubscribeEvent
   public void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0) {
         PlayerData data = Sys.data(player);
         float max = Sys.maxMana(data);
         if (data.mana < max) {
            data.mana = Math.min(max, data.mana + max * 0.02F * Jobs.manaRegenFactor(data) * GearGrades.manaFactor(player));
            player.syncData(SoloLeveling.DATA);
         }
      }
   }
}
