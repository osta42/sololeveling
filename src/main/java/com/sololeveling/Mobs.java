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
 * the level of the land it enters on (see Rings), higher in the other dimensions. The level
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
   /**
    * Every creature with a level has this many times the health (owner, 2026-12-26: "honestly just double the health of EVERYTHING").
    * The numbers written out in {@link CitadelSpoils} hold it already. It changes neither what a kill pays nor how hard anything hits.
    */
   public static final double TOUGHER = 2.0;
   public static final double DAMAGE_PER_LEVEL = 0.03;
   /** Past level 100 a level adds this much damage instead, so the highest levels are not one-hit kills. */
   public static final double DAMAGE_PER_LEVEL_HIGH = 0.01;
   /**
    * The hard part of the climb (owner, 2026-12-23: with endgame gear "most mobs that are not bosses get eviscerated";
    * "make all mobs above 50 scale more and then every 25 levels after is a huge jump"). Past this level a monster has
    * {@link #HARD_HEALTH} more health and {@link #HARD_DAMAGE} more damage a level, and at 75, 100, 125 and so on it
    * jumps by {@link #JUMP_HEALTH} and {@link #JUMP_DAMAGE} at once: 2.05 times the health at 75, 3.1 at 100, 7.3 at 200.
    * Bosses too since 2.52.0 (owner, 2026-12-24: "Make all bosses scale like mobs too").
    */
   public static final int HARD_FROM = 50, JUMP_EVERY = 25;
   public static final double HARD_HEALTH = 0.01, JUMP_HEALTH = 0.8, HARD_DAMAGE = 0.002, JUMP_DAMAGE = 0.07;
   /**
    * Defence (owner, 2026-12-23): everything with a level, bosses too, takes this share less from blows, starting at
    * level 50: a tenth there, a fifth at 100, two fifths from 200 on. Guardbreaker on the weapon ignores part of it.
    */
   public static final double DEFENCE_AT_50 = 0.10, DEFENCE_PER_LEVEL = 0.002, DEFENCE_MAX = 0.40;
   /**
    * The share of a creature's defence each level of Guardbreaker ignores: 60% at V. Mods that lift the enchantment limit
    * can take it further (owner, 2026-12-23): each level past V ignores 12% of what is left, so every level still counts
    * (79% at X, 94% at XX) and defence never quite reaches nothing.
    */
   public static final double GUARDBREAKER = 0.12;
   public static final int GUARDBREAKER_FULL = 5;
   public static final net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> GUARDBREAKER_KEY =
      net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "guardbreaker"));
   /** Creatures can far outlevel hunters, who stop at {@link Sys#MAX_LEVEL}. */
   public static final int MAX_LEVEL = 999;
   /** The End's level, whatever the hunter's (owner, 2026-12-24), so that a farm there stays quick for strong hunters. */
   public static final int END_LEVEL = 50;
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
   /** What creatures from level {@link #HARD_FROM} on hit harder by in the open world, camps, dungeons and gates (owner, 2026-12-25). */
   public static final double LAND_DAMAGE = 1.35;
   /**
    * On top of all that, every creature with a level hits a hunter this much harder, everywhere (owner, 2026-12-26: "Upgrade the
    * damage more it's still too low, 20 percent increase across all"). Worked out once, when the blow arrives, so it holds for
    * blows, arrows, areas, thrown things and wounds alike. The one number to change for all of them.
    */
   public static final double HARDER = 1.2;
   static final ResourceLocation MODIFIER = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "mob_level");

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
    * it is from the centre (see Rings), and the hunter's level changes nothing (owner, 2026-12-24: "Let's make monsters
    * scale but coordinate regions"). The End is level END_LEVEL everywhere. A negative distance means
    * the land has no level (the rings switched off): only there it is the nearest hunter's.
    */
   static int levelFor(int nearestPlayerLevel, double distanceFromCentre, boolean nether, boolean end, Events.Category category) {
      int land = end ? END_LEVEL : distanceFromCentre < 0.0 ? 0 : Rings.zoneLevel(distanceFromCentre);
      int zone = nether && !end ? 8 : 0;
      int bonus = category == Events.Category.BOSS ? 8 : category == Events.Category.ELITE ? 3 : 0;
      return Math.clamp((land > 0 ? land : nearestPlayerLevel) + zone + bonus, 1, MAX_LEVEL);
   }

   /** Saint's Dragons stay out of the mob overhaul (owner, 2026-12-26: "nah ignore saitns dragons"). */
   static boolean spared(Entity entity) {
      return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals("saintsdragons");
   }

   /** How many times the health this creature has through {@link #TOUGHER}. */
   static double tougher(Entity entity) {
      return level(entity) > 0 && !spared(entity) ? TOUGHER : 1.0;
   }

   /** Gives the creature its level and the health and damage that go with it. */
   public static void setLevel(Mob mob, int level) {
      level = Math.clamp(level, 1, MAX_LEVEL);
      mob.setData(LEVEL, level);
      boolean boss = Events.category(mob) == Events.Category.BOSS;
      scale(mob, Attributes.MAX_HEALTH, healthFactor(level, boss) / TOUGHER * tougher(mob) - 1.0);
      scale(mob, Attributes.ATTACK_DAMAGE, monsterDamage(level));
      mob.setHealth(mob.getMaxHealth());
   }

   /** The share of its own damage a level adds: 3% a level to 100, 1% a level after. */
   public static double damageBonus(int level) {
      return DAMAGE_PER_LEVEL * (Math.min(level, 100) - 1) + DAMAGE_PER_LEVEL_HIGH * Math.max(0, level - 100);
   }

   /** What a creature's own health is multiplied by at this level. */
   public static double healthFactor(int level, boolean boss) {
      return TOUGHER * (1.0 + (boss ? BOSS_HEALTH_PER_LEVEL : HEALTH_PER_LEVEL) * (level - 1)) * hard(level, HARD_HEALTH, JUMP_HEALTH);
   }

   /** The share of its own damage a creature gains by this level. */
   public static double monsterDamage(int level) {
      return (1.0 + damageBonus(level)) * hard(level, HARD_DAMAGE, JUMP_DAMAGE) - 1.0;
   }

   private static double hard(int level, double each, double jump) {
      int past = Math.max(0, level - HARD_FROM);
      return 1.0 + each * past + jump * (past / JUMP_EVERY);
   }

   /** The share of a blow a creature of this level shrugs off, before any Guardbreaker. */
   public static double defence(int level) {
      return level < HARD_FROM ? 0.0 : Math.min(DEFENCE_MAX, DEFENCE_AT_50 + DEFENCE_PER_LEVEL * (level - HARD_FROM));
   }

   /** What is left of that defence against a weapon with this level of Guardbreaker. */
   public static double defence(int level, int guardbreaker) {
      return defence(level) * (1.0 - guardbreakerShare(guardbreaker));
   }

   /** The share of a defence this level of Guardbreaker ignores, at any level. */
   public static double guardbreakerShare(int level) {
      double left = 1.0 - GUARDBREAKER * Math.clamp(level, 0, GUARDBREAKER_FULL);
      return 1.0 - left * Math.pow(1.0 - GUARDBREAKER, Math.max(0, level - GUARDBREAKER_FULL));
   }

   /** The Guardbreaker on the weapon behind a blow: the one that struck or fired, else what the attacker holds. */
   static int guardbreaker(net.minecraft.world.damagesource.DamageSource source) {
      net.minecraft.world.item.ItemStack weapon = source.getWeaponItem();
      if ((weapon == null || weapon.isEmpty()) && source.getEntity() instanceof LivingEntity attacker) {
         weapon = attacker.getMainHandItem();
      }
      if (weapon == null || weapon.isEmpty() || source.getEntity() == null) {
         return 0;
      }
      return guardbreaker(weapon, source.getEntity().registryAccess());
   }

   /** The level of Guardbreaker on a weapon, 0 without it. Never on a staff (the owner, 2026-12-27), also one that has it from before. */
   public static int guardbreaker(net.minecraft.world.item.ItemStack held, net.minecraft.core.HolderLookup.Provider registries) {
      if (Mastery.of(held) == Mastery.Weapon.STAFF) {
         return 0;
      }
      return registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(GUARDBREAKER_KEY)
         .map(enchantment -> net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(enchantment, held)).orElse(0);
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

   /** What a hunter of this level who has spent every stat point multiplies their damage against creatures by. */
   public static double hunterDamage(int hunterLevel) {
      return 1.0 + HUNTER_DAMAGE_PER_LEVEL * Math.max(0, hunterLevel - HUNTER_DAMAGE_FROM);
   }

   /**
    * The same for this hunter: the levels count only as far as their stat points are spent (owner, 2026-12-24: "make sure
    * the damage of un specced player is default even at level 111"). Nothing spent is the weapon's own damage; everything
    * spent, or every stat full, is the whole growth, so a built hunter's fights stay as they were balanced.
    */
   public static double hunterDamage(PlayerData data) {
      int full = 0;
      for (int rank = 0; rank < Stat.MAX_RANK; rank++) {
         full += Stat.cost(rank);
      }
      int points = Math.min(Sys.pointsAt(data.level), full * Stat.values().length);
      double spent = points <= 0 ? 0.0 : Math.min(1.0, Sys.spent(data) / (double)points);
      return 1.0 + (hunterDamage(data.level) - 1.0) * spent;
   }

   /** What a creature of this level multiplies its blows against a hunter of that level by. */
   public static double gapDamage(int mobLevel, int hunterLevel) {
      return mobLevel <= 0 ? 1.0 : Math.min(GAP_DAMAGE_MAX, 1.0 + GAP_DAMAGE_PER_LEVEL * Math.max(0, mobLevel - hunterLevel));
   }

   /** What this creature's blows on a hunter are multiplied by, whatever the hunter's level. {@link #LAND_DAMAGE} not in the Citadel and the descent, which have numbers of their own. */
   static double harder(Mob mob) {
      if (level(mob) <= 0 || spared(mob)) {
         return 1.0;
      }
      return level(mob) >= HARD_FROM && !CitadelSpoils.ours(mob) ? HARDER * LAND_DAMAGE : HARDER * CitadelSpoils.descentDamage(mob);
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
         event.setAmount((float)(event.getAmount() * hunterDamage(Sys.data(hunter))));
      } else if (victim instanceof ServerPlayer hunter && source instanceof Mob mob) {
         float blow = Wounds.ticking ? event.getAmount() : CitadelSpoils.blow(mob, event.getSource(), event.getAmount());
         event.setAmount((float)(blow * harder(mob) * gapDamage(level(mob), Sys.data(hunter).level)));
      }
      // a tamed dragon's damage is worked out to meet the defence (Dragons.damage), so its blows that name nobody meet it too
      boolean struck = source != null || Dragons.tamed(Dragons.striker(victim.level())) != null;
      if (struck && !(victim instanceof Player) && level(victim) >= HARD_FROM
         && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         event.setAmount((float)(event.getAmount() * (1.0 - defence(level(victim), guardbreaker(event.getSource())))));
      }
   }

   /** What a kill's XP is multiplied by: more for a stronger enemy, less for a weaker one. */
   public static float xpFactor(int mobLevel, int playerLevel) {
      return mobLevel <= 0 ? 1.0F : Math.clamp(1.0F + 0.04F * (mobLevel - playerLevel), 0.4F, 2.0F);
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob)) {
         return;
      }
      if (level(mob) > 0) {
         if (event.loadedFromDisk() && CalmRings.settle(mob)) {
            event.setCanceled(true);
         }
         return;
      }
      if (mob instanceof AshLord lord) {
         lord.measure(level.getNearestPlayer(mob, 220.0) instanceof ServerPlayer player ? Sys.data(player).level : 1);
         return;
      }
      if (CitadelSpoils.level(mob, level.getNearestPlayer(mob, 128.0))) {
         return;
      }
      Events.Category category = Events.category(mob);
      boolean guard = category == Events.Category.NONE && Guards.is(mob);
      if (category == Events.Category.NONE && !guard) {
         return;
      }
      Player near = level.getNearestPlayer(mob, 128.0);
      int playerLevel = near instanceof ServerPlayer player ? Sys.data(player).level : 1;
      double distance = Rings.ENABLED ? Rings.distance(level, mob.getX(), mob.getZ()) : -1.0;
      int base = levelFor(playerLevel, distance, level.dimension() == Level.NETHER, level.dimension() == Level.END, category);
      // a guard has just the land's level: nobody builds a golem to have it roll badly
      int rolled = guard ? base : rollLevel(base, mob.getRandom().nextFloat(), mob.getRandom().nextFloat());
      // the two outer rings hold their creatures to the land; a boss there is a structure's or a hunter's own summons and stays itself
      setLevel(mob, guard || category == Events.Category.BOSS ? rolled : CalmRings.level(mob, rolled));
   }

   /** The level to show for anything alive: a creature's own, or a hunter's. */
   public static int shownLevel(LivingEntity entity) {
      return entity instanceof Player player ? Sys.data(player).level : level(entity);
   }
}
