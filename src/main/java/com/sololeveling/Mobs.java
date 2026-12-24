package com.sololeveling;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Enemy levels (phase 5). Every hostile creature gets a level when it first enters the world: rolled at random around
 * the level of the nearest hunter, higher far from the world spawn and in the other dimensions. The level
 * scales its health a lot, its damage somewhat, and the XP it pays; its rank letter is the hunter rank of that level.
 */
public final class Mobs {
   /** Health gained per level: a level 30 monster has about 4.5 times its normal health, a level 100 one about 13 times. */
   public static final double HEALTH_PER_LEVEL = 0.12;
   /**
    * Bosses grow at the same rate as other monsters (owner's balance quiz, 2026-12-20; was 5%), so a same-level boss
    * keeps its fight length at every level now that a hunter's damage grows with their level.
    */
   public static final double BOSS_HEALTH_PER_LEVEL = 0.12;
   public static final double DAMAGE_PER_LEVEL = 0.03;
   /** Past level 100 a level adds this much damage instead, so the highest levels are not one-hit kills. */
   public static final double DAMAGE_PER_LEVEL_HIGH = 0.01;
   /** Creatures can far outlevel hunters, who stop at {@link Sys#MAX_LEVEL}. */
   public static final int MAX_LEVEL = 999;
   /** A rolled level lands between these shares of the level its place calls for. */
   public static final float ROLL_LOW = 0.8F;
   public static final float ROLL_HIGH = 1.4F;
   /** The chance a creature rolls as a far stronger one than its place calls for. */
   public static final float SURGE_CHANCE = 0.06F;
   /**
    * A hunter's damage against creatures grows this much for each level past {@link #HUNTER_DAMAGE_FROM}, so a same-level
    * monster takes 3 to 5 good hits at every level (owner's balance quiz, 2026-12-20; measured by BalanceSim).
    */
   public static final double HUNTER_DAMAGE_PER_LEVEL = 0.032;
   public static final int HUNTER_DAMAGE_FROM = 10;
   /** A creature above the hunter's level hits this much harder for each level above, up to {@link #GAP_DAMAGE_MAX} times. */
   public static final double GAP_DAMAGE_PER_LEVEL = 0.05;
   public static final double GAP_DAMAGE_MAX = 2.0;
   private static final ResourceLocation MODIFIER = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "mob_level");

   /** 0 = no level. Saved with the creature and sent to every client that sees it. */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> LEVEL = SoloLeveling.ATTACHMENTS.register("mob_level",
      () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).sync(ByteBufCodecs.VAR_INT).build());
   /** Posture in percent, 0 to 100; {@link Combat#STAGGERED} while staggered. Not saved. */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> POSTURE = SoloLeveling.ATTACHMENTS.register("posture",
      () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());

   private Mobs() {
   }

   static void init() {
      // loads the class so the attachments register
   }

   public static int level(Entity entity) {
      return entity.hasData(LEVEL) ? entity.getData(LEVEL) : 0;
   }

   /**
    * The level a creature spawning here gets, before the random spread. The land has a level of its own, set by how far
    * it is from the centre (see Rings); the nearest hunter's level can raise it but never lower it. A negative distance
    * means the land has no level (the End, or the rings switched off).
    */
   static int levelFor(int nearestPlayerLevel, double distanceFromCentre, boolean nether, boolean end, Events.Category category) {
      int land = end || distanceFromCentre < 0.0 ? 0 : Rings.zoneLevel(distanceFromCentre);
      int zone = end ? 15 : nether ? 8 : 0;
      int bonus = category == Events.Category.BOSS ? 8 : category == Events.Category.ELITE ? 3 : 0;
      return Math.clamp(Math.max(nearestPlayerLevel, land) + zone + bonus, 1, MAX_LEVEL);
   }

   /** Gives the creature its level and the health and damage that go with it. */
   public static void setLevel(Mob mob, int level) {
      level = Math.clamp(level, 1, MAX_LEVEL);
      mob.setData(LEVEL, level);
      scale(mob, Attributes.MAX_HEALTH, healthPerLevel(mob) * (level - 1));
      scale(mob, Attributes.ATTACK_DAMAGE, damageBonus(level));
      mob.setHealth(mob.getMaxHealth());
   }

   /** The share of its own damage a level adds: 3% a level to 100, 1% a level after. */
   public static double damageBonus(int level) {
      return DAMAGE_PER_LEVEL * (Math.min(level, 100) - 1) + DAMAGE_PER_LEVEL_HIGH * Math.max(0, level - 100);
   }

   static double healthPerLevel(Mob mob) {
      return Events.category(mob) == Events.Category.BOSS ? BOSS_HEALTH_PER_LEVEL : HEALTH_PER_LEVEL;
   }

   /**
    * The random part of a level: anywhere from 80% to 140% of what the place calls for, and now and then a surge well
    * above it. {@code roll} and {@code surge} are two random numbers from 0 to 1.
    */
   static int rollLevel(int base, float roll, float surge) {
      float level = base * (ROLL_LOW + (ROLL_HIGH - ROLL_LOW) * roll);
      if (surge < SURGE_CHANCE) {
         level = level * 1.5F + 5.0F;
      }
      return Math.clamp(Math.round(level), 1, MAX_LEVEL);
   }

   private static void scale(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double amount) {
      AttributeInstance instance = mob.getAttribute(attribute);
      if (instance != null) {
         instance.removeModifier(MODIFIER);
         if (amount > 0.0) {
            instance.addPermanentModifier(new AttributeModifier(MODIFIER, amount, Operation.ADD_MULTIPLIED_TOTAL));
         }
      }
   }

   /** What a hunter of this level multiplies their damage against creatures by. */
   public static double hunterDamage(int hunterLevel) {
      return 1.0 + HUNTER_DAMAGE_PER_LEVEL * Math.max(0, hunterLevel - HUNTER_DAMAGE_FROM);
   }

   /** What a creature of this level multiplies its blows against a hunter of that level by. */
   public static double gapDamage(int mobLevel, int hunterLevel) {
      return mobLevel <= 0 ? 1.0 : Math.min(GAP_DAMAGE_MAX, 1.0 + GAP_DAMAGE_PER_LEVEL * Math.max(0, mobLevel - hunterLevel));
   }

   /**
    * Levels in a fight: a hunter's blows, bows and skills grow with their level against any creature, and a creature
    * above the hunter's level hits harder. Players against players are left alone.
    */
   @SubscribeEvent
   public static void onLevelledDamage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      Entity source = event.getSource().getEntity();
      if (source instanceof ServerPlayer hunter && !(victim instanceof Player)) {
         event.setAmount((float)(event.getAmount() * hunterDamage(Sys.data(hunter).level)));
      } else if (victim instanceof ServerPlayer hunter && source instanceof Mob mob) {
         event.setAmount((float)(event.getAmount() * gapDamage(level(mob), Sys.data(hunter).level)));
      }
   }

   /** What a kill's XP is multiplied by: more for a stronger enemy, less for a weaker one. */
   public static float xpFactor(int mobLevel, int playerLevel) {
      return mobLevel <= 0 ? 1.0F : Math.clamp(1.0F + 0.04F * (mobLevel - playerLevel), 0.4F, 2.0F);
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob) || level(mob) > 0) {
         return;
      }
      if (CitadelSpoils.level(mob, level.getNearestPlayer(mob, 128.0))) {
         return;
      }
      Events.Category category = Events.category(mob);
      if (category == Events.Category.NONE) {
         return;
      }
      Player near = level.getNearestPlayer(mob, 128.0);
      int playerLevel = near instanceof ServerPlayer player ? Sys.data(player).level : 1;
      double distance = Rings.ENABLED ? Rings.distance(level, mob.getX(), mob.getZ()) : -1.0;
      int base = levelFor(playerLevel, distance, level.dimension() == Level.NETHER, level.dimension() == Level.END, category);
      setLevel(mob, rollLevel(base, mob.getRandom().nextFloat(), mob.getRandom().nextFloat()));
   }

   /** The level to show for anything alive: a creature's own, or a hunter's. */
   public static int shownLevel(LivingEntity entity) {
      return entity instanceof Player player ? Sys.data(player).level : level(entity);
   }
}
