package com.sololeveling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Sets the scene for the close fighters' picture run (client/ClassShots): a level 100 hunter of the job, sword, armour, gauge. Test runs only. */
public final class ClassStage {
   private ClassStage() {
   }

   /** A level 100 hunter of this job with the gauge at this value, full of mana, and an empty field. */
   public static void hunter(ServerPlayer player, Jobs.Job job, float gauge) {
      ServerLevel level = player.serverLevel();
      level.getEntities((Entity)null, player.getBoundingBox().inflate(48.0), e -> !(e instanceof Player)).forEach(Entity::discard);
      PlayerData data = Sys.data(player);
      data.extra = new CompoundTag();
      Sys.setLevel(player, 100);
      for (Stat stat : new Stat[]{Stat.STRENGTH, Stat.VITALITY, Stat.AGILITY, Stat.PERCEPTION, Stat.INTELLIGENCE}) {
         while (Sys.spent(data) < Sys.pointsAt(100) && data.stats[stat.ordinal()] < Stat.MAX_RANK) {
            data.stats[stat.ordinal()]++;
         }
      }
      data.points = 0;
      Jobs.grant(player, job);
      Sys.applyAttributes(player);
      player.getInventory().selected = 0;
      player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(job == Jobs.Job.BERSERKER ? Items.NETHERITE_AXE : Items.NETHERITE_SWORD));
      player.setItemInHand(InteractionHand.OFF_HAND, job == Jobs.Job.GUARDIAN ? new ItemStack(Items.SHIELD) : ItemStack.EMPTY);
      player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
      player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
      player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
      ClassKit.set(player, gauge);
      MageStage.mana(player, 1.0F);
      player.setHealth(player.getMaxHealth());
   }

   /** Bound to the first four keys, so the bar shows them. */
   public static void bind(ServerPlayer player, Skills.Skill... skills) {
      PlayerData data = Sys.data(player);
      for (int i = 0; i < skills.length; i++) {
         data.num("slot." + i, skills[i].ordinal() + 1);
      }
      player.syncData(SoloLeveling.DATA);
   }

   /** The gauge drains when nothing feeds it: set again just before a picture. */
   public static void gauge(ServerPlayer player, float value) {
      ClassKit.set(player, value);
      player.syncData(SoloLeveling.DATA);
   }

   /** The creatures on the field stand still but can be thrown and carried, which one without any AI cannot. */
   public static void loose(ServerPlayer player) {
      for (net.minecraft.world.entity.Mob mob : player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(24.0))) {
         mob.goalSelector.removeAllGoals(g -> true);
         mob.targetSelector.removeAllGoals(g -> true);
         mob.setNoAi(false);
      }
   }

   /** What the creatures on the field have lost and how many are gone, for the log of a run in the whole pack. */
   public static String toll(ServerPlayer player, int stood) {
      float lost = 0.0F;
      int left = 0;
      for (net.minecraft.world.entity.Mob mob : player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(40.0))) {
         lost += mob.getMaxHealth() - mob.getHealth();
         left++;
      }
      return String.format(java.util.Locale.ROOT, "%d of %d creatures left, they lost %.0f", left, stood, lost);
   }

   /** The health of the descent's two bosses at their floors' levels, with whatever other mods do to it. */
   public static String deepBosses(ServerPlayer player) {
      StringBuilder s = new StringBuilder();
      for (int floor : new int[]{10, 20}) {
         net.minecraft.world.entity.Mob boss = (floor == 10 ? Deep.SURGEON : Deep.PATIENT).get().create(player.serverLevel());
         Mobs.setLevel(boss, Floors.mobLevel(floor));
         s.append(String.format(java.util.Locale.ROOT, "floor %d: %.0f health; ", floor, boss.getMaxHealth()));
      }
      return s.toString();
   }

   public static void dodge(ServerPlayer player) {
      Combat.dodge(player, 0);
   }
}
