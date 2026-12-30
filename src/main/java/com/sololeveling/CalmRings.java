package com.sololeveling;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

/**
 * The two outer rings stay calm whoever walks them (owner, 2026-12-29: "once im at home in the halemark its supposed to
 * be chill without anything being a threat, big mob or not"; "we just have to make the first ring and second a bit more
 * accomodating"; from the Palereach inwards "basically no limiters"). See docs/CALM-RINGS.md.
 *
 * <p>The Halemark is home: wild creatures are level 1 with no affixes, and no hunt, calamity or rift opens or goes on
 * there. In the Fallows nothing wild, hunted or out of a rift is above the land's level, and there are no calamities or
 * Red Gates. In neither do big creatures spawn in the open. Everything further in, and every other dimension, is as before.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class CalmRings {
   public enum Calm {
      /** The Halemark. */
      HOME,
      /** The Fallows. */
      MILD,
      /** Everywhere else: no limits. */
      NONE
   }

   /** A hostile creature with more health or a harder blow than this, before levels, is a big one. A ravager has 100 and 12, an enderman 40 and 7. */
   static final double BIG_HEALTH = 50.0, BIG_DAMAGE = 10.0;
   /** The most a mark may be to go on in the Fallows: the land's level at their inner edge. */
   static final int MILD_TOP = Rings.zoneLevel(Rings.Ring.HOLLOW_REACH.outer);
   /** Tests only: every place in the overworld is this far from the centre. Negative: off. */
   static double forced = -1.0;

   private CalmRings() {
   }

   public static Calm at(double distance) {
      return switch (Rings.ringAt(distance)) {
         case GREENMARCH -> Calm.HOME;
         case ASHFIELDS -> Calm.MILD;
         default -> Calm.NONE;
      };
   }

   private static double distance(Level level, double x, double z) {
      return forced >= 0.0 ? forced : Rings.distance(level, x, z);
   }

   /** How calm this place is. Only the overworld has calm rings: the Nether below them keeps its own danger. */
   public static Calm at(Level level, double x, double z) {
      return level.dimension() != Level.OVERWORLD || !Rings.ENABLED && forced < 0.0 ? Calm.NONE : at(distance(level, x, z));
   }

   public static Calm at(Entity entity) {
      return at(entity.level(), entity.getX(), entity.getZ());
   }

   /** The highest level a hunt or rift may have here; no limit outside the calm rings. */
   public static int cap(Level level, double x, double z) {
      return at(level, x, z) == Calm.NONE ? Mobs.MAX_LEVEL : Rings.zoneLevel(distance(level, x, z));
   }

   /** The level of a wild creature here: what it rolled, held to the land's own level in the calm rings. */
   static int level(Mob mob, int rolled) {
      return Math.min(rolled, cap(mob.level(), mob.getX(), mob.getZ()));
   }

   /** Whether a hunt of this kind and level may go on here. */
   static boolean huntFits(Calm calm, int tier, int markLevel) {
      return calm == Calm.NONE || calm == Calm.MILD && tier != Hunts.CALAMITY && markLevel <= MILD_TOP;
   }

   /** Came by itself, not from a spawner, a structure, an egg, a command or a player. */
   static boolean wild(MobSpawnType reason) {
      return reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION || reason == MobSpawnType.PATROL || reason == MobSpawnType.REINFORCEMENT;
   }

   /** Saint's Dragons are there to be tamed, and Alex's Caves' creatures live only in caves of their own: both stay. */
   private static boolean kept(Mob mob) {
      return Mobs.spared(mob) || BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals("alexscaves");
   }

   /** An elite, a boss, or any hostile creature far stronger than the ordinary ones. */
   static boolean big(Mob mob) {
      Events.Category category = Events.category(mob);
      if (category == Events.Category.BOSS || category == Events.Category.ELITE) {
         return true;
      }
      return mob instanceof Enemy && (mob.getAttributes().hasAttribute(Attributes.MAX_HEALTH) && mob.getAttributeBaseValue(Attributes.MAX_HEALTH) > BIG_HEALTH
         || mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) && mob.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) > BIG_DAMAGE);
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onSpawn(FinalizeSpawnEvent event) {
      Mob mob = event.getEntity();
      if (wild(event.getSpawnType()) && !kept(mob) && at(event.getLevel().getLevel(), event.getX(), event.getZ()) != Calm.NONE && big(mob)) {
         event.setSpawnCancelled(true);
      }
   }

   /**
    * A wild creature saved in the calm rings before they were calm (or that followed someone home). True if it should go;
    * otherwise it is brought down to the land. Named ones, pets and a raid's or camp's own are left alone.
    */
   static boolean settle(Mob mob) {
      if (at(mob) == Calm.NONE || mob.getSpawnType() == null || !wild(mob.getSpawnType()) || mob.hasCustomName() || mob.isLeashed() || mob.isVehicle()
         || mob instanceof TamableAnimal pet && pet.isTame() || RaidRegistry.owns(mob) || mob.getPersistentData().contains(Camps.TAG) || Hunts.tier(mob) > 0) {
         return false;
      }
      if (big(mob) && !kept(mob)) {
         return true;
      }
      int level = level(mob, Mobs.level(mob));
      if (level < Mobs.level(mob)) {
         Mobs.setLevel(mob, level);
      }
      if (at(mob) == Calm.HOME && Affixes.mask(mob) != 0) {
         Affixes.apply(mob, 0);
      }
      return false;
   }
}
