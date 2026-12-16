package com.sololeveling;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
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
 * Enemy levels (phase 5). Every hostile creature gets a level when it first enters the world: a little under the level
 * of the nearest hunter, higher far from the world spawn and in the other dimensions. The level scales its health and
 * damage and the XP it pays; its rank letter is the hunter rank of that level.
 */
public final class Mobs {
   public static final double HEALTH_PER_LEVEL = 0.025;
   public static final double DAMAGE_PER_LEVEL = 0.012;
   private static final Identifier MODIFIER = Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "mob_level");

   /** 0 = no level. Saved with the creature and sent to every client that sees it. */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> LEVEL = SoloLeveling.ATTACHMENTS.register("mob_level",
      () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("level")).sync(ByteBufCodecs.VAR_INT).build());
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

   /** The level a creature spawning here gets, before the random spread. */
   static int levelFor(int nearestPlayerLevel, double distanceFromSpawn, boolean nether, boolean end, Events.Category category) {
      int zone = end ? 15 : nether ? 8 : (int)Math.min(15.0, distanceFromSpawn / 400.0);
      int bonus = category == Events.Category.BOSS ? 8 : category == Events.Category.ELITE ? 3 : 0;
      return Math.clamp(Math.round(nearestPlayerLevel * 0.8F) + zone + bonus, 1, Sys.MAX_LEVEL);
   }

   /** Gives the creature its level and the health and damage that go with it. */
   public static void setLevel(Mob mob, int level) {
      level = Math.clamp(level, 1, Sys.MAX_LEVEL);
      mob.setData(LEVEL, level);
      scale(mob, Attributes.MAX_HEALTH, HEALTH_PER_LEVEL * (level - 1));
      scale(mob, Attributes.ATTACK_DAMAGE, DAMAGE_PER_LEVEL * (level - 1));
      mob.setHealth(mob.getMaxHealth());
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

   /** What a kill's XP is multiplied by: more for a stronger enemy, less for a weaker one. */
   public static float xpFactor(int mobLevel, int playerLevel) {
      return mobLevel <= 0 ? 1.0F : Math.clamp(1.0F + 0.04F * (mobLevel - playerLevel), 0.4F, 2.0F);
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob) || level(mob) > 0 || Shades.isShade(mob)) {
         return;
      }
      Events.Category category = Events.category(mob);
      if (category == Events.Category.NONE) {
         return;
      }
      Player near = level.getNearestPlayer(mob, 128.0);
      int playerLevel = near instanceof ServerPlayer player ? Sys.data(player).level : 1;
      BlockPos spawn = level.getRespawnData().globalPos().pos();
      double distance = Math.sqrt(mob.distanceToSqr(spawn.getX(), mob.getY(), spawn.getZ()));
      int base = levelFor(playerLevel, distance, level.dimension() == Level.NETHER, level.dimension() == Level.END, category);
      setLevel(mob, base + mob.getRandom().nextInt(5) - 2);
   }

   /** The level to show for anything alive: a creature's own, or a hunter's. */
   public static int shownLevel(LivingEntity entity) {
      return entity instanceof Player player ? Sys.data(player).level : level(entity);
   }
}
