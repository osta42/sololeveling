package com.sololeveling;

import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Sets the scene for the Mage's picture run (client/MageShots): the hunter, a staff with spells, creatures. Test runs only. */
public final class MageStage {
   private MageStage() {
   }

   /** A level 100 Mage with a staff of this metal holding these spells, full of mana, and an empty field. */
   public static void hunter(ServerPlayer player, String metal, String... spells) {
      ServerLevel level = player.serverLevel();
      Mage.reset();
      level.getEntities((Entity)null, player.getBoundingBox().inflate(48.0), e -> !(e instanceof Player)).forEach(Entity::discard);
      PlayerData data = Sys.data(player);
      data.extra = new CompoundTag();
      Sys.setLevel(player, 100);
      data.stats[Stat.INTELLIGENCE.ordinal()] = 100;
      // a level only counts for the points spent
      for (Stat stat : new Stat[]{Stat.VITALITY, Stat.STRENGTH, Stat.AGILITY, Stat.PERCEPTION}) {
         while (Sys.spent(data) < Sys.pointsAt(100) && data.stats[stat.ordinal()] < Stat.MAX_RANK) {
            data.stats[stat.ordinal()]++;
         }
      }
      data.points = 0;
      Jobs.grant(player, Jobs.Job.MAGE);
      Sys.applyAttributes(player);
      ItemStack rod = GearBalance.craft(level, "a rod", GearBalance.item("silentgear:rod_blueprint"), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_INGOT));
      ItemStack staff = GearBalance.craft(level, "a staff", GearBalance.item("sgexpansion:staff_blueprint"), GearBalance.item(metal), GearBalance.item(metal), rod);
      try {
         Class<?> magic = Class.forName("com.sgexpansion.StaffMagic");
         Method learn = magic.getDeclaredMethod("learn", Player.class, ResourceLocation.class);
         learn.setAccessible(true);
         Method write = Class.forName("com.sgexpansion.SpellEngineLink").getDeclaredMethod("write", ItemStack.class, List.class, int.class);
         write.setAccessible(true);
         List<ResourceLocation> ids = java.util.Arrays.stream(spells).map(ResourceLocation::parse).toList();
         for (ResourceLocation id : ids) {
            learn.invoke(null, player, id);
         }
         write.invoke(null, staff, ids.subList(0, Math.min(3, ids.size())), 3);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      player.getInventory().selected = 0;
      player.setItemInHand(InteractionHand.MAIN_HAND, staff);
      mana(player, 1.0F);
      player.setHealth(player.getMaxHealth());
   }

   /** Onto the support's path, half hurt. */
   public static void support(ServerPlayer player) {
      Support.reset();
      Support.choose(player, 1);
      player.setHealth(player.getMaxHealth() * 0.5F);
   }

   /** Two weapons in hand, for the pictures of pairs. */
   public static void pair(ServerPlayer player, String main, String off) {
      hunter(player, "sgexpansion:skyforged_alloy_ingot", "wizards:arcane_bolt");
      player.setItemInHand(InteractionHand.MAIN_HAND, weapon(player, main));
      player.getInventory().offhand.set(0, weapon(player, off));
   }

   /** A weapon in hand and these skills learned, for the pictures of the skill screen (Silent Gear Expansion 2.9.0). */
   public static void skills(ServerPlayer player, String weapon, String... skills) {
      hunter(player, "sgexpansion:skyforged_alloy_ingot", skills);
      player.getInventory().clearContent();
      player.setItemInHand(InteractionHand.MAIN_HAND, weapon(player, weapon));
   }

   /** A weapon in hand with its move and, unless null, this skill on it. */
   public static void armed(ServerPlayer player, String weapon, String skill) {
      skills(player, weapon, skill == null ? new String[0] : new String[] {skill});
      if (skill != null) {
         try {
            Method write = Class.forName("com.sgexpansion.SpellEngineLink").getDeclaredMethod("write", ItemStack.class, List.class, int.class);
            write.setAccessible(true);
            write.invoke(null, player.getMainHandItem(), List.of(ResourceLocation.parse(skill)), 1);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
      }
   }

   /** An item by id; "silentgear:katana=silentgear:katana_blueprint" is crafted, with as many ingots and rods as it takes. */
   private static ItemStack weapon(ServerPlayer player, String id) {
      if (id.isEmpty() || !id.contains("=")) {
         return id.isEmpty() ? ItemStack.EMPTY : GearBalance.item(id);
      }
      ServerLevel level = player.serverLevel();
      ItemStack iron = new ItemStack(Items.IRON_INGOT);
      ItemStack rod = GearBalance.craft(level, "a rod", GearBalance.item("silentgear:rod_blueprint"), iron, iron);
      for (int ingots = 1; ingots <= 6; ingots++) {
         for (int rods = 1; rods <= 2; rods++) {
            java.util.List<ItemStack> grid = new java.util.ArrayList<>(java.util.List.of(GearBalance.item(id.split("=")[1])));
            grid.addAll(java.util.Collections.nCopies(ingots, iron));
            grid.addAll(java.util.Collections.nCopies(rods, rod));
            try {
               ItemStack made = GearBalance.craft(level, "a weapon", grid.toArray(new ItemStack[0]));
               if (GearBalance.item(id.split("=")[0]).is(made.getItem())) {
                  return made;
               }
            } catch (RuntimeException e) {
               // not this many
            }
         }
      }
      throw new IllegalStateException("could not craft " + id);
   }

   public static void mana(ServerPlayer player, float share) {
      PlayerData data = Sys.data(player);
      data.mana = Sys.maxMana(data) * share;
      player.syncData(SoloLeveling.DATA);
   }

   /** A creature that stands still and outlasts anything. {@code mark} is an element's name, or null. */
   public static void creature(ServerPlayer player, double dx, double dz, String mark) {
      ServerLevel level = player.serverLevel();
      Zombie z = EntityType.HUSK.create(level);
      z.moveTo(player.getX() + dx, player.getY(), player.getZ() + dz, 180.0F, 0.0F);
      z.setYHeadRot(180.0F);
      z.setBaby(false);
      z.setNoAi(true);
      level.addFreshEntity(z);
      Mobs.setLevel(z, 100);
      z.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(
         ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "balance_tank"), 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      z.setHealth(z.getMaxHealth());
      if (mark != null) {
         Mage.mark(z, Spells.Element.valueOf(mark));
      }
   }

   public static void skill(ServerPlayer player, Skills.Skill skill) {
      Sys.data(player).time("cd." + skill.id(), 0L);
      Skills.cast(player, skill);
      player.syncData(SoloLeveling.DATA);
   }

   /** A scroll of a spell in the hand. */
   public static void scroll(ServerPlayer player, String spell) {
      try {
         @SuppressWarnings("unchecked")
         ResourceKey<Registry<Object>> key = (ResourceKey<Registry<Object>>)Class.forName("net.spell_engine.api.spell.registry.SpellRegistry").getField("KEY").get(null);
         Holder<?> holder = player.level().registryAccess().registryOrThrow(key).getHolder(ResourceLocation.parse(spell)).orElseThrow();
         for (Method m : Class.forName("com.sgexpansion.SpellEngineLink").getDeclaredMethods()) {
            if (m.getName().equals("scrollOf")) {
               m.setAccessible(true);
               player.setItemInHand(InteractionHand.MAIN_HAND, (ItemStack)m.invoke(null, player.level(), holder));
            }
         }
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }
}
