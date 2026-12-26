package com.sololeveling;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Weapon mastery (phase 2). Dealing damage with a kind of weapon trains it; each of its ten levels adds 2% damage with
 * that kind and lets a combo run longer. Hits landed within three seconds of each other build the combo, 3% a step.
 * Holding a weapon in each hand trains Dual Wield as well, which speeds up attacks.
 */
public final class Mastery {
   public static final int MAX_LEVEL = 10;
   public static final float DAMAGE_PER_LEVEL = 0.02F;
   public static final float DAMAGE_PER_COMBO = 0.03F;
   public static final double DUAL_SPEED_PER_LEVEL = 0.015;
   /** Twinblades are made as a pair: attack speed for holding them, before any Dual Wield level. */
   public static final double TWINBLADES_SPEED = 0.15;
   public static final int COMBO_TICKS = 60;
   /** The most mastery XP one hit can give, so one huge hit doesn't skip levels. */
   static final float XP_PER_HIT_CAP = 40.0F;
   private static final ResourceLocation DUAL_SPEED = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "mastery/dual_wield");

   public enum Weapon {
      SWORD, AXE, POLEARM, BLUNT, DAGGER, BOW, CROSSBOW, DUAL,
      /** Staves, wands and the like: trained by the spells cast from them. Saved and sent by its place, so it stands at the end. */
      STAFF;

      public String key() {
         return "mastery.solo_leveling." + this.name().toLowerCase(Locale.ROOT);
      }

      String dataKey() {
         return "mastery." + this.name().toLowerCase(Locale.ROOT);
      }

      public boolean melee() {
         return this != BOW && this != CROSSBOW && this != DUAL && this != STAFF;
      }
   }

   /** Per player: {hits in the combo, game tick it runs out}. Not saved. */
   private static final Map<UUID, long[]> COMBOS = new HashMap<>();
   /** Set while a skill deals its damage, so skills neither train weapons nor build combos. */
   static boolean skillDamage;

   private Mastery() {
   }

   /** Mastery XP needed in all to reach {@code level}. */
   public static int xpFor(int level) {
      return 100 * level * level;
   }

   public static int xp(PlayerData data, Weapon weapon) {
      return data.num(weapon.dataKey());
   }

   public static int level(PlayerData data, Weapon weapon) {
      return Math.min(MAX_LEVEL, (int)Math.sqrt(xp(data, weapon) / 100.0));
   }

   /** How far the player is into the current level, 0 to 1. */
   public static float progress(PlayerData data, Weapon weapon) {
      int level = level(data, weapon);
      if (level >= MAX_LEVEL) {
         return 1.0F;
      }
      return (float)(xp(data, weapon) - xpFor(level)) / (xpFor(level + 1) - xpFor(level));
   }

   /** Hits a combo can reach with this weapon: 3, and one more for every two mastery levels. */
   public static int comboCap(PlayerData data, Weapon weapon) {
      return 3 + level(data, weapon) / 2 + Jobs.comboBonus(data);
   }

   private static final java.util.regex.Pattern STAVES = java.util.regex.Pattern.compile("(^|_)(staff|wand|scepter|sceptre|crozier)(_|$)");

   /** The kind of weapon an item is, or null. Modded weapons are recognised by their id, so no mod has to be present. */
   public static Weapon of(ItemStack stack) {
      if (stack.isEmpty()) {
         return null;
      }
      String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
      if (STAVES.matcher(path).find()) {
         return Weapon.STAFF;
      } else if (stack.getItem() instanceof CrossbowItem || path.contains("crossbow")) {
         return Weapon.CROSSBOW;
      } else if (stack.getItem() instanceof BowItem || path.endsWith("bow") || path.contains("slingshot")) {
         return Weapon.BOW;
      } else if (path.contains("twinblade")) {
         return Weapon.DUAL;
      } else if (has(path, "dagger", "knife", "sickle", "kunai", "claw")) {
         return Weapon.DAGGER;
      } else if (stack.getItem() instanceof TridentItem || has(path, "spear", "trident", "halberd", "lance", "glaive", "pike", "scythe", "harpoon")) {
         return Weapon.POLEARM;
      } else if (stack.getItem() instanceof MaceItem || has(path, "hammer", "mace", "club", "maul", "flail")) {
         return Weapon.BLUNT;
      } else if (stack.is(ItemTags.SWORDS) || has(path, "sword", "katana", "saber", "sabre", "rapier", "machete", "claymore", "cutlass", "blade")) {
         return Weapon.SWORD;
      } else if (!path.contains("pickaxe") && (stack.is(ItemTags.AXES) || path.endsWith("axe"))) {
         return Weapon.AXE;
      }
      // a weapon with an odd name: Better Combat's category, when it gives one
      return BetterCombatLink.weapon(stack);
   }

   private static boolean has(String path, String... words) {
      for (String word : words) {
         if (path.contains(word)) {
            return true;
         }
      }
      return false;
   }

   private static boolean meleeWeapon(ItemStack stack) {
      Weapon weapon = of(stack);
      return weapon != null && (weapon.melee() || weapon == Weapon.DUAL);
   }

   /** A melee weapon in each hand, or twinblades in the main hand. */
   public static boolean dualWielding(Player player) {
      return of(player.getMainHandItem()) == Weapon.DUAL || meleeWeapon(player.getMainHandItem()) && meleeWeapon(player.getOffhandItem());
   }

   /** The combo the player has running, 0 when it has lapsed. */
   public static int combo(Player player) {
      long[] combo = COMBOS.get(player.getUUID());
      return combo == null || player.level().getGameTime() > combo[1] ? 0 : (int)combo[0];
   }

   /** Adds mastery XP and announces a new level. */
   public static void train(ServerPlayer player, Weapon weapon, float amount) {
      PlayerData data = Sys.data(player);
      int before = level(data, weapon);
      if (before >= MAX_LEVEL || amount <= 0.0F) {
         return;
      }
      data.add(weapon.dataKey(), Math.max(1, Math.round(Math.min(amount, XP_PER_HIT_CAP))));
      int after = level(data, weapon);
      if (after > before) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.MASTERY_UP, weapon.ordinal(), after));
      }
   }

   /** The player's own hits: mastery and combo raise the damage, and the hit trains the weapon. */
   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onHit(LivingIncomingDamageEvent event) {
      if (skillDamage || !(event.getSource().getEntity() instanceof ServerPlayer player) || event.getEntity() == player || event.getAmount() <= 0.0F) {
         return;
      }
      Weapon held = of(player.getMainHandItem());
      Spells.Strike spell = Spells.now();
      if (spell != null && (held == Weapon.STAFF || Mage.is(player)) || held == Weapon.STAFF && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)) {
         if (held == Weapon.STAFF) {
            onSpell(event, player, spell);
         }
         return;
      }
      if (held == Weapon.STAFF && event.getSource().getDirectEntity() == player) {
         // a knock with the wood teaches no magic
         return;
      }
      boolean melee = event.getSource().getDirectEntity() == player;
      Weapon weapon;
      if (melee) {
         weapon = of(player.getMainHandItem());
      } else if (event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
         weapon = of(player.getMainHandItem());
         if (weapon == null || weapon.melee()) {
            weapon = of(player.getOffhandItem());
         }
         if (weapon != Weapon.BOW && weapon != Weapon.CROSSBOW) {
            // a thrown trident or spear
            weapon = of(player.getMainHandItem()) == Weapon.POLEARM ? Weapon.POLEARM : null;
         }
      } else {
         return;
      }
      if (weapon == null) {
         return;
      }
      PlayerData data = Sys.data(player);
      boolean dual = melee && dualWielding(player);
      float multiplier = 1.0F + DAMAGE_PER_LEVEL * level(data, weapon);
      boolean shot = !melee && (weapon == Weapon.BOW || weapon == Weapon.CROSSBOW);
      // the arrows of a Fanfire land together, so they use the combo but do not build it
      boolean fan = shot && event.getSource().getDirectEntity() != null && event.getSource().getDirectEntity().getTags().contains(MoreSkills.FAN);
      if (fan) {
         multiplier *= 1.0F + DAMAGE_PER_COMBO * Math.max(0, combo(player) - 1);
      } else if (melee || shot) {
         long now = player.level().getGameTime();
         long[] combo = COMBOS.computeIfAbsent(player.getUUID(), id -> new long[2]);
         if (now > combo[1]) {
            combo[0] = 0L;
         }
         // one step for a shot, however many it strikes at once
         if (melee || combo[1] != now + COMBO_TICKS) {
            combo[0] = Math.min(comboCap(data, weapon), combo[0] + 1L);
         }
         combo[1] = now + COMBO_TICKS;
         multiplier *= 1.0F + DAMAGE_PER_COMBO * (combo[0] - 1L);
         if (combo[0] >= 2L) {
            PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.COMBO, (int)combo[0], COMBO_TICKS));
         }
      }
      float amount = event.getAmount();
      train(player, weapon, amount);
      if (dual && weapon != Weapon.DUAL) {
         train(player, Weapon.DUAL, amount * 0.5F);
      }
      event.setAmount(amount * multiplier);
      player.syncData(SoloLeveling.DATA);
   }

   /**
    * A spell cast from a staff (or, without a spell, the staff's own bolt). One cast is one step of the combo and one lesson,
    * however often it lands; what a passive throws in uses the combo and builds none.
    */
   private static void onSpell(LivingIncomingDamageEvent event, ServerPlayer player, Spells.Strike strike) {
      PlayerData data = Sys.data(player);
      long now = player.level().getGameTime();
      long[] combo = COMBOS.computeIfAbsent(player.getUUID(), id -> new long[2]);
      boolean cast = strike == null || strike.spell() != null && strike.spell().active();
      boolean fresh = cast && (strike == null || !strike.cast().counted);
      if (now > combo[1]) {
         combo[0] = 0L;
      }
      float multiplier = 1.0F + DAMAGE_PER_LEVEL * level(data, Weapon.STAFF);
      if (fresh) {
         combo[0] = Math.min(comboCap(data, Weapon.STAFF), combo[0] + 1L);
         if (strike != null) {
            strike.cast().counted = true;
         }
         train(player, Weapon.STAFF, event.getAmount());
      }
      if (cast) {
         // a held spell keeps the combo alive while it lands
         combo[1] = now + COMBO_TICKS;
      }
      if (fresh && combo[0] >= 2L) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.COMBO, (int)combo[0], COMBO_TICKS));
      }
      event.setAmount(event.getAmount() * multiplier * (1.0F + DAMAGE_PER_COMBO * Math.max(0L, combo[0] - 1L)));
      if (fresh) {
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** The attack speed bonus for what is in the hands now: Dual Wield levels, plus the Twinblades' own. */
   public static double dualSpeed(Player player) {
      if (!dualWielding(player)) {
         return 0.0;
      }
      return level(Sys.data(player), Weapon.DUAL) * DUAL_SPEED_PER_LEVEL + (of(player.getMainHandItem()) == Weapon.DUAL ? TWINBLADES_SPEED : 0.0);
   }

   /** Dual Wield's attack speed is on only while a weapon is in each hand. */
   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 10 == 0) {
         AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
         if (speed == null) {
            return;
         }
         double wanted = dualSpeed(player);
         AttributeModifier current = speed.getModifier(DUAL_SPEED);
         if (wanted == 0.0 && current != null) {
            speed.removeModifier(DUAL_SPEED);
         } else if (wanted > 0.0 && (current == null || current.amount() != wanted)) {
            speed.addOrReplacePermanentModifier(new AttributeModifier(DUAL_SPEED, wanted, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      COMBOS.remove(event.getEntity().getUUID());
   }
}
