package com.sololeveling;

import com.sololeveling.Skills.Skill;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The skills added on 2026-12-17 for the rough playable draft: six general skills from level 40 to 100, two for each job,
 * and four that are learned only from a Skill Scroll a raid boss or a Spire guardian drops. {@link Skills} keeps the list,
 * the slots, mana, cooldowns and training; this class is what each new skill does. Every number here is a first guess
 * for the owner to tune: the table is docs/SKILLS.md.
 */
public final class MoreSkills {
   private MoreSkills() {
   }

   // ---------------------------------------------------------------- numbers (public so the self-test and the docs agree)

   public static double riftRange(int level) {
      return 10.0 + level;
   }

   public static double sunderLength(int level) {
      return 8.0 + 0.5 * level;
   }

   public static float sunderDamage(float attack, int level) {
      return 3.0F + attack * 3.7F + 0.5F * level;
   }

   /** Share of maximum health Second Wind gives back at once. */
   public static float windHeal(int level) {
      return 0.25F + 0.02F * level;
   }

   public static double wellRadius(int level) {
      return 6.0 + 0.2 * level;
   }

   public static final int WELL_TICKS = 60;

   public static float wellDamage(int intelligence, int level, float staff) {
      return 4.0F + 3.5F * intelligence + level + 2.5F * staff;
   }

   public static final int SEVER_TICKS = 80;

   /** Share of the damage taken under the mark that comes again when it closes. */
   public static float severShare(int level) {
      return 0.4F + 0.03F * level;
   }

   public static int zenithTicks(int level) {
      return 300 + 10 * level;
   }

   public static final float ZENITH_DEALT = 1.3F;
   public static final float ZENITH_TAKEN = 0.7F;
   public static final float ZENITH_COOLDOWN = 0.5F;

   public static double ribbonLength(int level) {
      return 6.0 + 0.3 * level;
   }

   /** Ribbon Cut's share of the main hand's attack damage. */
   public static float ribbonShare(int level) {
      return 2.5F + 0.15F * level;
   }

   public static int mirrorTicks(int level) {
      return 40 + 2 * level;
   }

   public static float mirrorShare(int level) {
      return 3.0F + 0.2F * level;
   }

   /** Share of current health Blood Oath costs. */
   public static final float OATH_PRICE = 0.2F;
   /** Share of damage dealt that heals under the oath. */
   public static final float OATH_LEECH = 0.15F;

   public static int oathTicks(int level) {
      return 200 + 10 * level;
   }

   public static float oathBonus(int level) {
      return 0.25F + 0.01F * level;
   }

   /** Ruinous Blow: heavier by the share of health the hunter is missing. */
   public static float ruinDamage(float attack, int level, float missing) {
      return attack * (5.0F + 0.3F * level) * (1.0F + Math.clamp(missing, 0.0F, 1.0F));
   }

   public static final double LANCE_RANGE = 20.0;

   public static double rimeRadius(int level) {
      return 5.0 + 0.2 * level;
   }

   public static int rimeTicks(int level) {
      return 60 + 5 * level;
   }

   public static int fanArrows(int level) {
      return 5 + (level - 1) / 3;
   }

   /** Each arrow's base damage, before its speed: grows with the bow in hand and so with Perception. */
   public static float fanDamage(int level, float bow) {
      return 1.0F + 0.1F * level + 0.16F * bow;
   }

   public static int markTicks(int level) {
      return 300 + 20 * level;
   }

   public static float markBonus(int level) {
      return 0.3F + 0.02F * level;
   }

   public static int bulwarkTicks(int level) {
      return 100 + 5 * level;
   }

   public static final float BULWARK_TAKEN = 0.6F;
   public static final double BULWARK_RADIUS = 12.0;

   public static int aegisTicks(int level) {
      return 200 + 10 * level;
   }

   /** Aegis: a shield of 10% and 1.5% a level of the caster's full health, as an Absorption amplifier (4 health a step). */
   public static int aegisAmplifier(int level, float health) {
      return Math.max(0, Math.round(health * (0.10F + 0.015F * level) / 4.0F) - 1);
   }

   public static double roarRange(int level) {
      return 8.0 + 0.3 * level;
   }

   public static float roarDamage(float attack, int level) {
      return 4.5F + attack * 3.5F + 1.5F * level;
   }

   public static int echoTicks(int level) {
      return 200 + 10 * level;
   }

   public static float echoShare(int level) {
      return 0.4F + 0.03F * level;
   }

   public static final int ECHO_DELAY = 10;

   public static int emberTicks(int level) {
      return 600 + 30 * level;
   }

   /** Share of maximum health the ember leaves the hunter with. */
   public static float emberHealth(int level) {
      return 0.2F + 0.01F * level;
   }

   public static final int CINDER_DELAY = 30;

   public static double cinderRadius(int level) {
      return 4.0 + 0.15 * level;
   }

   public static float cinderDamage(float attack, int level) {
      return 8.0F + attack * 7.3F + 1.2F * level;
   }

   /** Chance a raid boss drops a Skill Scroll, and a Spire guardian. */
   public static final float RAID_SCROLL_CHANCE = 0.35F;
   public static final float SPIRE_SCROLL_CHANCE = 0.25F;

   // ---------------------------------------------------------------- state (not saved: a restart ends what is under way)

   /** Per player: {game tick it ends, skill level}. */
   private static final Map<UUID, long[]> ZENITH = new HashMap<>();
   private static final Map<UUID, long[]> MIRROR = new HashMap<>();
   private static final Map<UUID, long[]> OATH = new HashMap<>();
   private static final Map<UUID, long[]> BULWARKS = new HashMap<>();
   private static final Map<UUID, long[]> ECHO = new HashMap<>();
   private static final Map<UUID, long[]> EMBER = new HashMap<>();
   /** Per marked creature: {game tick it ends, skill level}. */
   private static final Map<UUID, long[]> QUARRY = new HashMap<>();
   /** Per creature under Severance. */
   private static final Map<UUID, Sever> SEVERED = new HashMap<>();
   static final List<Well> WELLS = new ArrayList<>();
   static final List<Star> STARS = new ArrayList<>();
   static final List<Echo> ECHOES = new ArrayList<>();

   static final class Sever {
      final ServerPlayer owner;
      final LivingEntity target;
      final long until;
      final int level;
      float taken;

      Sever(ServerPlayer owner, LivingEntity target, long until, int level) {
         this.owner = owner;
         this.target = target;
         this.until = until;
         this.level = level;
      }
   }

   record Well(ServerPlayer owner, Vec3 at, long ends, int level) {
   }

   record Star(ServerPlayer owner, Vec3 at, long lands, int level) {
   }

   record Echo(ServerPlayer owner, LivingEntity target, float amount, long due) {
   }

   private static boolean active(Map<UUID, long[]> map, LivingEntity entity) {
      long[] entry = map.get(entity.getUUID());
      return entry != null && entity.level().getGameTime() < entry[0];
   }

   private static int levelOf(Map<UUID, long[]> map, LivingEntity entity) {
      long[] entry = map.get(entity.getUUID());
      return entry == null ? 0 : (int)entry[1];
   }

   private static void start(Map<UUID, long[]> map, LivingEntity entity, int ticks, int level) {
      map.put(entity.getUUID(), new long[]{entity.level().getGameTime() + ticks, level});
   }

   public static boolean zenith(Player player) {
      return active(ZENITH, player);
   }

   public static boolean mirror(Player player) {
      return active(MIRROR, player);
   }

   public static boolean oath(Player player) {
      return active(OATH, player);
   }

   public static boolean bulwark(Player player) {
      return active(BULWARKS, player);
   }

   public static boolean echoing(Player player) {
      return active(ECHO, player);
   }

   public static boolean ember(Player player) {
      return active(EMBER, player);
   }

   public static boolean marked(LivingEntity entity) {
      return active(QUARRY, entity);
   }

   public static boolean severed(LivingEntity entity) {
      Sever sever = SEVERED.get(entity.getUUID());
      return sever != null && entity.level().getGameTime() < sever.until;
   }

   // ---------------------------------------------------------------- helpers

   /** Creatures a skill may strike: alive, not a player, not a pet or mount of the hunter or their party. */
   static List<LivingEntity> foes(ServerPlayer player, AABB box) {
      return player.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive() && !e.isSpectator() && !(e instanceof Player)
         && !FriendlyFire.pet(player, e));
   }

   /** The creature in the crosshair within range and in sight, or null. */
   static LivingEntity crosshair(ServerPlayer player, double range) {
      Vec3 eye = player.getEyePosition();
      Vec3 look = player.getLookAngle();
      AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.5);
      EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, eye.add(look.scale(range)), box,
         e -> e instanceof LivingEntity l && l.isAlive() && !e.isSpectator() && !(e instanceof Player) && !FriendlyFire.pet(player, e), range * range);
      return hit != null && hit.getEntity() instanceof LivingEntity target && player.hasLineOfSight(target) ? target : null;
   }

   /** Where the look first meets a block within range, or null when it meets none. */
   static Vec3 blockInSight(ServerPlayer player, double range) {
      Vec3 eye = player.getEyePosition();
      BlockHitResult hit = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
      return hit.getType() == HitResult.Type.MISS ? null : hit.getLocation();
   }

   /** How far along the look a body can travel before a block stops it. */
   private static double clearAhead(ServerPlayer player, Vec3 from, Vec3 dir, double range) {
      BlockHitResult hit = player.level().clip(new ClipContext(from, from.add(dir.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
      return hit.getType() == HitResult.Type.MISS ? range : Math.max(0.0, hit.getLocation().distanceTo(from) - 0.6);
   }

   /** Whether the hunter's body fits with the feet at {@code feet}. */
   private static boolean fits(ServerPlayer player, Vec3 feet) {
      return player.level().noCollision(player, player.getBoundingBox().move(feet.subtract(player.position())));
   }

   /** Moves the hunter at once, on the server and on their screen. */
   static void place(ServerPlayer player, Vec3 feet, float yaw) {
      player.moveTo(feet.x, feet.y, feet.z, yaw, player.getXRot());
      player.setYHeadRot(yaw);
      player.connection.teleport(feet.x, feet.y, feet.z, yaw, player.getXRot());
      player.setDeltaMovement(Vec3.ZERO);
      player.fallDistance = 0.0F;
   }

   /** Distance from a point to the segment a-b. */
   static double toSegment(Vec3 p, Vec3 a, Vec3 b) {
      Vec3 ab = b.subtract(a);
      double length = ab.lengthSqr();
      double t = length < 1.0E-6 ? 0.0 : Math.clamp(p.subtract(a).dot(ab) / length, 0.0, 1.0);
      return p.distanceTo(a.add(ab.scale(t)));
   }

   private static Vec3 middle(LivingEntity entity) {
      return entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
   }

   private static boolean boss(LivingEntity entity) {
      return Events.category(entity) == Events.Category.BOSS;
   }

   private static int intelligence(ServerPlayer player) {
      return (int)Stat.counted(Sys.data(player).rank(Stat.INTELLIGENCE));
   }

   /** What a skill of blows grows with: the weapon of the hunter's own style, see {@link Jobs#power}. */
   private static float attack(ServerPlayer player) {
      return Jobs.power(player);
   }

   /** A share of damage already dealt, given again: level, stats and marks are in it and must not count twice. */
   private static float settled = -1.0F;
   private static LivingEntity settledOn;

   private static void hurtSettled(ServerPlayer player, LivingEntity target, float amount, Skill skill) {
      settled = amount;
      settledOn = target;
      try {
         Skills.hurt(player, target, amount, skill);
      } finally {
         settled = -1.0F;
         settledOn = null;
      }
   }

   /** The same in a colour of its own, for what is no skill (an element mark set off). */
   static void settle(ServerPlayer player, LivingEntity target, float amount, int colour) {
      settled = amount;
      settledOn = target;
      Mastery.skillDamage = true;
      Feedback.skillColour = colour & 0xFFFFFF;
      try {
         target.hurt(player.damageSources().playerAttack(player), amount);
      } finally {
         settled = -1.0F;
         settledOn = null;
         Mastery.skillDamage = false;
         Feedback.skillColour = 0;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onSettled(LivingIncomingDamageEvent event) {
      if (settled >= 0.0F && event.getEntity() == settledOn) {
         event.setAmount(settled);
      }
   }

   private static ServerLevel world(ServerPlayer player) {
      return (ServerLevel)player.level();
   }

   // ---------------------------------------------------------------- casting

   static boolean cast(ServerPlayer player, PlayerData data, Skill skill, int level) {
      return switch (skill) {
         case RIFTSTEP -> riftstep(player, level);
         case SUNDER -> sunder(player, level);
         case SECOND_WIND -> secondWind(player, level);
         case GRAVEWELL -> gravewell(player, level);
         case SEVERANCE -> severance(player, level);
         case ZENITH -> zenithCast(player, level);
         case RIBBON_CUT -> ribbonCut(player, level);
         case MIRRORSTEP -> mirrorstep(player, level);
         case BLOOD_OATH -> bloodOath(player, level);
         case RUIN -> ruin(player, level);
         case ARCANE_LANCE -> lance(player, level);
         case RIMEBIND -> rimebind(player, level);
         case FANFIRE -> fanfire(player, level);
         case QUARRY_MARK -> quarryMark(player, level);
         case BULWARK -> bulwarkCast(player, level);
         case AEGIS -> aegis(player, level);
         case BREAKING_ROAR -> roar(player, level);
         case ECHO_EDGE -> echoCast(player, level);
         case UNDYING_EMBER -> emberCast(player, level);
         case CINDERFALL -> cinderfall(player, level);
         case OVERCHANNEL -> Mage.overchannel(player, level);
         case EMBER_FIELD -> Mage.emberField(player, level);
         case LAST_WORD -> Mage.lastWord(player, level);
         case MENDING_LIGHT, WARDING_SHELL, BATTLE_HYMN, CLEAR_WATERS, AUREOLE, NONE_SHALL_FALL -> Support.cast(player, data, skill, level);
         case GATEBREAKER, SANCTUM, OATHWALL, WARPATH, RED_HARVEST, UNBOWED, SLIPSTREAM, RAZOR_WALTZ, LAST_DANCE -> ClassKit.cast(player, skill, level);
         default -> false;
      };
   }

   // ---- general

   /** To the point in sight, or as near it as the body fits; never through a wall. Fails if there is no room 2 blocks out. */
   private static boolean riftstep(ServerPlayer player, int level) {
      Vec3 eye = player.getEyePosition();
      Vec3 look = player.getLookAngle();
      double reach = clearAhead(player, eye, look, riftRange(level));
      Vec3 from = player.position();
      for (double d = reach; d >= 2.0; d -= 0.5) {
         Vec3 at = eye.add(look.scale(d)).subtract(0.0, player.getEyeHeight(), 0.0);
         for (double up : new double[]{0.0, 0.6, 1.2}) {
            Vec3 feet = at.add(0.0, up, 0.0);
            if (fits(player, feet)) {
               ServerLevel world = world(player);
               Fx.motes(world, from.x, from.y + 1.0, from.z, 24, 0.35, 0.03, Skill.RIFTSTEP.color);
               Fx.glyphs(world, from.x, from.y + 0.6, from.z, 5, 0.4, 0.01, Skill.RIFTSTEP.color);
               place(player, feet, player.getYRot());
               Skills.IFRAMES.put(player.getUUID(), player.level().getGameTime() + 6L);
               Fx.ring(world, feet.x, feet.y + 1.0, feet.z, Skill.RIFTSTEP.color);
               Fx.shards(world, feet.x, feet.y + 1.0, feet.z, 22, 0.35, 0.2, Skill.RIFTSTEP.color);
               world.playSound(null, from.x, from.y, from.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7F, 1.5F);
               Skills.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.6F);
               return true;
            }
         }
      }
      return false;
   }

   /** A crack runs along the ground in the facing direction; everything on its line is thrown up. Returns how many it hit. */
   static int sunder(ServerPlayer player, int level, boolean effects) {
      ServerLevel world = world(player);
      Vec3 dir = Skills.flatLook(player);
      Vec3 a = player.position();
      Vec3 b = a.add(dir.scale(sunderLength(level)));
      float damage = sunderDamage(attack(player), level);
      int hit = 0;
      for (LivingEntity target : foes(player, new AABB(a, b).inflate(1.5, 2.5, 1.5))) {
         Vec3 p = target.position();
         if (Math.abs(p.y - a.y) > 2.5 || toSegment(new Vec3(p.x, a.y, p.z), a, b) > 1.4 + target.getBbWidth() * 0.5) {
            continue;
         }
         target.invulnerableTime = 0;
         Skills.hurt(player, target, damage, Skill.SUNDER);
         if (!boss(target)) {
            target.push(0.0, 0.45, 0.0);
            target.hurtMarked = true;
         }
         Combat.addPosture(target, damage * 1.2F, player);
         hit++;
      }
      if (effects) {
         for (double d = 1.0; d <= sunderLength(level); d += 1.0) {
            Vec3 p = a.add(dir.scale(d));
            BlockPos below = BlockPos.containing(p.x, p.y - 0.5, p.z);
            world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(below)), p.x, p.y + 0.1, p.z, 10, 0.3, 0.1, 0.3, 0.15);
            Fx.shards(world, p.x, p.y + 0.3, p.z, 3, 0.2, 0.12, Skill.SUNDER.color);
         }
         Fx.ring(world, b.x, b.y + 0.5, b.z, Skill.SUNDER.color);
         Skills.sound(player, SoundEvents.MACE_SMASH_GROUND, 1.0F, 0.7F);
      }
      return hit;
   }

   private static boolean sunder(ServerPlayer player, int level) {
      sunder(player, level, true);
      return true;
   }

   private static boolean secondWind(ServerPlayer player, int level) {
      player.heal(player.getMaxHealth() * windHeal(level));
      for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
         if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
            player.removeEffect(effect.getEffect());
         }
      }
      player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, false, true));
      player.clearFire();
      Fx.motes(world(player), player.getX(), player.getY() + 1.0, player.getZ(), 28, 0.45, 0.04, Skill.SECOND_WIND.color);
      Fx.ring(world(player), player.getX(), player.getY() + 1.0, player.getZ(), Skill.SECOND_WIND.color);
      Fx.glyphs(world(player), player.getX(), player.getY() + 0.3, player.getZ(), 8, 0.6, 0.02, Skill.SECOND_WIND.color);
      Skills.sound(player, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 0.8F, 1.3F);
      return true;
   }

   /** The well opens where the look meets a block within 20, or 10 blocks ahead in the air. */
   private static boolean gravewell(ServerPlayer player, int level) {
      Vec3 at = blockInSight(player, 20.0);
      if (at == null) {
         at = player.getEyePosition().add(player.getLookAngle().scale(10.0));
      } else {
         at = at.add(0.0, 0.5, 0.0);
      }
      WELLS.add(new Well(player, at, player.level().getGameTime() + WELL_TICKS, level));
      world(player).playSound(null, at.x, at.y, at.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 0.5F);
      return true;
   }

   /** One tick of a well: everything near but bosses is dragged a little closer. */
   static void pull(Well well) {
      ServerLevel world = world(well.owner);
      double radius = wellRadius(well.level);
      for (LivingEntity target : foes(well.owner, new AABB(well.at, well.at).inflate(radius))) {
         Vec3 to = well.at.subtract(target.position());
         double distance = to.length();
         if (distance > radius || distance < 0.6 || boss(target)) {
            continue;
         }
         Vec3 v = to.normalize().scale(Math.min(0.5, 0.12 + distance * 0.05));
         target.setDeltaMovement(v.x, Math.max(-0.1, v.y * 0.5) + 0.04, v.z);
         target.hurtMarked = true;
      }
      if (world.getGameTime() % 2 == 0) {
         world.sendParticles(ParticleTypes.REVERSE_PORTAL, well.at.x, well.at.y, well.at.z, 12, radius * 0.35, 0.3, radius * 0.35, 0.02);
         Fx.motes(world, well.at.x, well.at.y, well.at.z, 3, 0.2, 0.0, Skill.GRAVEWELL.color);
      }
   }

   /** The well closes: everything in it is hurt. Returns how many. */
   static int burst(Well well) {
      ServerLevel world = world(well.owner);
      double radius = wellRadius(well.level);
      float damage = wellDamage(intelligence(well.owner), well.level, StaffPower.of(well.owner));
      int hit = 0;
      for (LivingEntity target : foes(well.owner, new AABB(well.at, well.at).inflate(radius))) {
         if (target.position().distanceTo(well.at) <= radius) {
            target.invulnerableTime = 0;
            Skills.hurt(well.owner, target, damage, Skill.GRAVEWELL);
            hit++;
         }
      }
      Fx.ring(world, well.at.x, well.at.y, well.at.z, Skill.GRAVEWELL.color);
      Fx.shards(world, well.at.x, well.at.y, well.at.z, 40, radius * 0.3, 0.35, Skill.GRAVEWELL.color);
      Fx.glyphs(world, well.at.x, well.at.y, well.at.z, 14, radius * 0.3, 0.04, Skill.GRAVEWELL.color);
      world.playSound(null, well.at.x, well.at.y, well.at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8F, 1.4F);
      return hit;
   }

   private static boolean severance(ServerPlayer player, int level) {
      LivingEntity target = crosshair(player, 20.0);
      if (target == null) {
         return false;
      }
      SEVERED.put(target.getUUID(), new Sever(player, target, player.level().getGameTime() + SEVER_TICKS, level));
      Fx.glyphs(world(player), target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 10, 0.35, 0.02, Skill.SEVERANCE.color);
      Fx.shards(world(player), target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 14, 0.3, 0.2, Skill.SEVERANCE.color);
      Skills.sound(player, SoundEvents.TRIDENT_RETURN, 1.0F, 1.6F);
      return true;
   }

   /** The mark closes: what the marker dealt under it comes again, in part. Returns the damage. */
   static float closeSever(Sever sever) {
      SEVERED.remove(sever.target.getUUID());
      if (!sever.target.isAlive()) {
         return 0.0F;
      }
      float damage = 2.0F + sever.taken * severShare(sever.level);
      sever.target.invulnerableTime = 0;
      hurtSettled(sever.owner, sever.target, damage, Skill.SEVERANCE);
      ServerLevel world = world(sever.owner);
      Fx.slash(world, sever.target.getX(), sever.target.getY() + sever.target.getBbHeight() * 0.5, sever.target.getZ(), 3, 0.35, Skill.SEVERANCE.color);
      Fx.ring(world, sever.target.getX(), sever.target.getY() + sever.target.getBbHeight() * 0.5, sever.target.getZ(), Skill.SEVERANCE.color);
      world.playSound(null, sever.target.getX(), sever.target.getY(), sever.target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.6F);
      return damage;
   }

   private static boolean zenithCast(ServerPlayer player, int level) {
      start(ZENITH, player, zenithTicks(level), level);
      Fx.shards(world(player), player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.5, 0.3, Skill.ZENITH.color);
      Fx.motes(world(player), player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.7, 0.06, Skill.ZENITH.color);
      Fx.ring(world(player), player.getX(), player.getY() + 1.0, player.getZ(), Skill.ZENITH.color);
      Skills.sound(player, SoundEvents.BEACON_POWER_SELECT, 1.0F, 1.2F);
      return true;
   }

   // ---- Blade Dancer

   /** A flash along the flat look: the hunter is at the far end at once, and everything between was cut. Returns hits, or -1 if there was no room. */
   static int ribbonCut(ServerPlayer player, int level, boolean effects) {
      Vec3 dir = Skills.flatLook(player);
      Vec3 a = player.position();
      double length = clearAhead(player, a.add(0.0, 0.9, 0.0), dir, ribbonLength(level));
      Vec3 end = null;
      for (double d = length; d >= 1.5; d -= 0.5) {
         if (fits(player, a.add(dir.scale(d)))) {
            end = a.add(dir.scale(d));
            break;
         }
      }
      if (end == null) {
         return -1;
      }
      float damage = Skills.handDamage(player, InteractionHand.MAIN_HAND) * ribbonShare(level);
      int hit = 0;
      for (LivingEntity target : foes(player, new AABB(a, end).inflate(1.5, 1.5, 1.5))) {
         if (toSegment(middle(target), a.add(0.0, 0.9, 0.0), end.add(0.0, 0.9, 0.0)) <= 1.3 + target.getBbWidth() * 0.5) {
            target.invulnerableTime = 0;
            Skills.hurt(player, target, damage, Skill.RIBBON_CUT);
            Combat.addPosture(target, damage, player);
            hit++;
         }
      }
      ServerLevel world = world(player);
      if (effects) {
         for (double d = 0.0; d <= a.distanceTo(end); d += 0.8) {
            Vec3 p = a.add(dir.scale(d));
            Fx.slash(world, p.x, p.y + 1.0, p.z, 1, 0.1, Skill.RIBBON_CUT.color);
            Fx.motes(world, p.x, p.y + 1.0, p.z, 2, 0.15, 0.01, Skill.RIBBON_CUT.color);
         }
      }
      place(player, end, player.getYRot());
      Skills.IFRAMES.put(player.getUUID(), player.level().getGameTime() + 8L);
      if (effects) {
         Skills.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.6F);
         Skills.sound(player, SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.6F, 1.8F);
      }
      return hit;
   }

   private static boolean ribbonCut(ServerPlayer player, int level) {
      return ribbonCut(player, level, true) >= 0;
   }

   private static boolean mirrorstep(ServerPlayer player, int level) {
      start(MIRROR, player, mirrorTicks(level), level);
      Fx.shards(world(player), player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.5, 0.05, Skill.MIRRORSTEP.color);
      Skills.sound(player, SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.0F, 1.4F);
      return true;
   }

   /** The blow is slipped: the hunter stands behind the attacker and answers. */
   static void answer(ServerPlayer player, LivingEntity attacker, int level) {
      MIRROR.remove(player.getUUID());
      BladeDancer.slipped(player);
      Vec3 back = Vec3.directionFromRotation(0.0F, attacker.getYRot()).scale(-(attacker.getBbWidth() * 0.5 + 1.0));
      Vec3 behind = attacker.position().add(back);
      ServerLevel world = world(player);
      Fx.motes(world, player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.3, 0.02, Skill.MIRRORSTEP.color);
      if (fits(player, behind)) {
         Vec3 to = attacker.position().subtract(behind);
         place(player, behind, (float)(Math.toDegrees(Math.atan2(-to.x, to.z))));
      }
      Skills.IFRAMES.put(player.getUUID(), player.level().getGameTime() + 6L);
      float damage = Skills.handDamage(player, InteractionHand.MAIN_HAND) * mirrorShare(level);
      attacker.invulnerableTime = 0;
      Skills.hurt(player, attacker, damage, Skill.MIRRORSTEP);
      Combat.addPosture(attacker, damage * 1.5F, player);
      Fx.slash(world, attacker.getX(), attacker.getEyeY() - 0.3, attacker.getZ(), 1, 0.1, Skill.MIRRORSTEP.color);
      Fx.shards(world, attacker.getX(), attacker.getEyeY(), attacker.getZ(), 14, 0.3, 0.25, Skill.MIRRORSTEP.color);
      Skills.sound(player, SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 1.3F);
   }

   // ---- Berserker

   private static boolean bloodOath(ServerPlayer player, int level) {
      float health = player.getHealth();
      if (health <= 4.0F) {
         Sys.overlay(player, Component.translatable("skill.solo_leveling.blood_oath.need"));
         return false;
      }
      player.setHealth(health - health * OATH_PRICE);
      start(OATH, player, oathTicks(level), level);
      world(player).sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.4, 0.5, 0.4, 0.1);
      Fx.motes(world(player), player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.03, Skill.BLOOD_OATH.color);
      Fx.ring(world(player), player.getX(), player.getY() + 1.0, player.getZ(), Skill.BLOOD_OATH.color);
      Skills.sound(player, SoundEvents.RAVAGER_ROAR, 0.6F, 1.4F);
      return true;
   }

   /** The creature in the crosshair within 4.5 blocks, or else the nearest one in front within 3.5. */
   private static boolean ruin(ServerPlayer player, int level) {
      LivingEntity target = crosshair(player, 4.5);
      if (target == null) {
         Vec3 dir = Skills.flatLook(player);
         double best = Double.MAX_VALUE;
         for (LivingEntity e : foes(player, player.getBoundingBox().inflate(3.5, 1.5, 3.5))) {
            Vec3 to = e.position().subtract(player.position());
            Vec3 flat = new Vec3(to.x, 0.0, to.z);
            if (flat.length() <= 3.5 && (flat.lengthSqr() < 0.25 || flat.normalize().dot(dir) > 0.5) && flat.length() < best) {
               best = flat.length();
               target = e;
            }
         }
      }
      if (target == null) {
         return false;
      }
      float missing = 1.0F - player.getHealth() / player.getMaxHealth();
      float damage = ruinDamage(attack(player), level, missing);
      target.invulnerableTime = 0;
      Skills.hurt(player, target, damage, Skill.RUIN);
      Combat.addPosture(target, Combat.maxPosture(target) * 0.6F, player);
      Vec3 away = target.position().subtract(player.position());
      target.knockback(1.2, -away.x, -away.z);
      ServerLevel world = world(player);
      Fx.ring(world, target.getX(), target.getY() + 0.6, target.getZ(), Skill.RUIN.color);
      Fx.shards(world, target.getX(), target.getY() + 0.5, target.getZ(), 24, 0.4, 0.3, Skill.RUIN.color);
      world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(target.blockPosition().below())), target.getX(), target.getY() + 0.1,
         target.getZ(), 30, 0.6, 0.1, 0.6, 0.2);
      Skills.sound(player, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.0F, 0.7F);
      return true;
   }

   // ---- Mage

   /** Everything on the line ahead, to the first block, is struck. Returns how many. */
   static int lance(ServerPlayer player, int level, boolean effects) {
      Vec3 eye = player.getEyePosition();
      Vec3 look = player.getLookAngle();
      Vec3 end = eye.add(look.scale(clearAhead(player, eye, look, LANCE_RANGE)));
      float damage = MageNumbers.lance(intelligence(player), level, StaffPower.of(player));
      Spells.Cast cast = new Spells.Cast(player.level().getGameTime());
      int hit = 0;
      for (LivingEntity target : foes(player, new AABB(eye, end).inflate(1.5))) {
         if (toSegment(middle(target), eye, end) <= 0.8 + target.getBbWidth() * 0.5 && player.hasLineOfSight(target)) {
            Mage.lance(player, target, damage, cast);
            hit++;
         }
      }
      if (effects) {
         ServerLevel world = world(player);
         double length = eye.distanceTo(end);
         for (double d = 1.0; d <= length; d += 0.5) {
            Vec3 p = eye.add(look.scale(d)).add(0.0, -0.2, 0.0);
            Fx.shards(world, p.x, p.y, p.z, 1, 0.02, 0.0, Skill.ARCANE_LANCE.color);
            if (d % 2.0 < 0.5) {
               Fx.motes(world, p.x, p.y, p.z, 2, 0.1, 0.0, Skill.ARCANE_LANCE.color);
            }
         }
         Skills.sound(player, SoundEvents.ILLUSIONER_CAST_SPELL, 1.0F, 1.6F);
         Skills.sound(player, SoundEvents.TRIDENT_THUNDER.value(), 0.25F, 2.0F);
      }
      return hit;
   }

   private static boolean lance(ServerPlayer player, int level) {
      lance(player, level, true);
      return true;
   }

   private static boolean rimebind(ServerPlayer player, int level) {
      ServerLevel world = world(player);
      double radius = rimeRadius(level);
      int ticks = rimeTicks(level);
      float damage = MageNumbers.rime(intelligence(player), level, StaffPower.of(player));
      Spells.Cast cast = new Spells.Cast(player.level().getGameTime());
      for (LivingEntity target : foes(player, player.getBoundingBox().inflate(radius, 2.0, radius))) {
         if (target.distanceTo(player) > radius) {
            continue;
         }
         int hold = boss(target) ? ticks / 2 : ticks;
         target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, hold, boss(target) ? 2 : 6), player);
         target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, hold, 1), player);
         target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + 2 * hold));
         Mage.rime(player, target, damage, cast);
         world.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
         Fx.shards(world, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 10, 0.3, 0.1, Skill.RIMEBIND.color);
      }
      world.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 0.3, player.getZ(), 80, radius * 0.4, 0.2, radius * 0.4, 0.05);
      Fx.ring(world, player.getX(), player.getY() + 0.6, player.getZ(), Skill.RIMEBIND.color);
      Skills.sound(player, SoundEvents.PLAYER_HURT_FREEZE, 1.0F, 0.6F);
      Skills.sound(player, SoundEvents.GLASS_BREAK, 0.7F, 1.6F);
      return true;
   }

   // ---- Ranger

   /** Marks a Fanfire arrow: the arrows land together, and the pause between hits must not swallow them. */
   static final String FAN = "solo_leveling.fan";

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onFanArrow(net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent event) {
      if (event.getSource().getDirectEntity() instanceof Arrow arrow && arrow.getTags().contains(FAN)) {
         event.getEntity().invulnerableTime = 0;
      }
   }

   /** Looses the fan. Returns the arrows. */
   static List<Arrow> fanfire(ServerPlayer player, int level, boolean effects) {
      int count = fanArrows(level);
      float spread = 40.0F;
      List<Arrow> arrows = new ArrayList<>();
      for (int i = 0; i < count; i++) {
         float offset = -spread / 2.0F + spread * i / (count - 1);
         Arrow arrow = new Arrow(player.level(), player, new ItemStack(Items.ARROW), null);
         arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
         arrow.addTag(FAN);
         arrow.setBaseDamage(fanDamage(level, Jobs.bowPower(player)));
         arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + offset, 0.0F, 2.8F, 1.0F);
         player.level().addFreshEntity(arrow);
         arrows.add(arrow);
      }
      if (effects) {
         Skills.sound(player, SoundEvents.ARROW_SHOOT, 1.0F, 1.1F);
         Skills.sound(player, SoundEvents.CROSSBOW_SHOOT, 0.8F, 1.4F);
      }
      return arrows;
   }

   private static boolean fanfire(ServerPlayer player, int level) {
      fanfire(player, level, true);
      return true;
   }

   private static boolean quarryMark(ServerPlayer player, int level) {
      LivingEntity target = crosshair(player, 32.0);
      if (target == null) {
         return false;
      }
      start(QUARRY, target, markTicks(level), level);
      target.addEffect(new MobEffectInstance(MobEffects.GLOWING, markTicks(level), 0, false, false), player);
      Fx.glyphs(world(player), target.getX(), target.getEyeY() + 0.6, target.getZ(), 6, 0.25, 0.0, Skill.QUARRY_MARK.color);
      Fx.ring(world(player), target.getX(), target.getEyeY() + 0.2, target.getZ(), Skill.QUARRY_MARK.color);
      Skills.sound(player, SoundEvents.CROSSBOW_LOADING_END.value(), 1.0F, 1.5F);
      return true;
   }

   // ---- Guardian

   private static boolean bulwarkCast(ServerPlayer player, int level) {
      start(BULWARKS, player, bulwarkTicks(level), level);
      for (LivingEntity target : foes(player, player.getBoundingBox().inflate(BULWARK_RADIUS, 4.0, BULWARK_RADIUS))) {
         if (target instanceof Mob mob && (mob instanceof Enemy || mob.getTarget() != null) && mob.distanceTo(player) <= BULWARK_RADIUS) {
            mob.setTarget(player);
         }
      }
      ServerLevel world = world(player);
      Fx.ring(world, player.getX(), player.getY() + 1.0, player.getZ(), Skill.BULWARK.color);
      Fx.shards(world, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.6, 0.12, Skill.BULWARK.color);
      Skills.sound(player, SoundEvents.RAVAGER_ROAR, 0.9F, 0.8F);
      Skills.sound(player, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 1.0F, 0.8F);
      return true;
   }

   /** The hunter and every party member within 12 blocks; creatures close by are pushed off. Returns how many were shielded. */
   static int aegis(ServerPlayer player, int level, boolean effects) {
      List<ServerPlayer> shielded = new ArrayList<>();
      shielded.add(player);
      Party.Group group = Party.of(player);
      if (group != null) {
         for (UUID id : group.members) {
            ServerPlayer member = id.equals(player.getUUID()) ? null : Party.lookup.apply(id);
            if (member != null && member.isAlive() && member.level() == player.level() && member.distanceTo(player) <= 12.0F) {
               shielded.add(member);
            }
         }
      }
      float health = player.getMaxHealth() * Guardian.spend(player);
      for (ServerPlayer member : shielded) {
         member.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, aegisTicks(level), aegisAmplifier(level, health), false, false, true), player);
         if (effects) {
            Fx.motes(world(player), member.getX(), member.getY() + 1.0, member.getZ(), 20, 0.4, 0.04, Skill.AEGIS.color);
            Fx.ring(world(player), member.getX(), member.getY() + 1.0, member.getZ(), Skill.AEGIS.color);
         }
      }
      for (LivingEntity target : foes(player, player.getBoundingBox().inflate(4.0, 2.0, 4.0))) {
         if (!boss(target)) {
            Vec3 away = target.position().subtract(player.position());
            target.knockback(1.0, -away.x, -away.z);
         }
      }
      if (effects) {
         Skills.sound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 0.8F);
         Skills.sound(player, SoundEvents.BEACON_ACTIVATE, 0.6F, 1.6F);
      }
      return shielded.size();
   }

   private static boolean aegis(ServerPlayer player, int level) {
      aegis(player, level, true);
      return true;
   }

   // ---- boss skills

   /** Everything in a 60-degree cone ahead loses its footing: posture filled (bosses half), a little damage. Returns how many. */
   static int roar(ServerPlayer player, int level, boolean effects) {
      Vec3 dir = Skills.flatLook(player);
      double range = roarRange(level);
      int hit = 0;
      for (LivingEntity target : foes(player, player.getBoundingBox().inflate(range, 3.0, range))) {
         Vec3 to = target.position().subtract(player.position());
         Vec3 flat = new Vec3(to.x, 0.0, to.z);
         if (flat.length() > range || flat.lengthSqr() > 0.25 && flat.normalize().dot(dir) < 0.5) {
            continue;
         }
         target.invulnerableTime = 0;
         Skills.hurt(player, target, roarDamage(attack(player), level), Skill.BREAKING_ROAR);
         Combat.addPosture(target, Combat.maxPosture(target) * (boss(target) ? 0.5F : 1.0F) + 1.0F, player);
         target.knockback(0.6, -to.x, -to.z);
         hit++;
      }
      if (effects) {
         ServerLevel world = world(player);
         for (double d = 1.5; d <= range; d += 1.5) {
            Vec3 p = player.position().add(dir.scale(d));
            Fx.ring(world, p.x, p.y + 1.2, p.z, Skill.BREAKING_ROAR.color);
         }
         Skills.sound(player, SoundEvents.ENDER_DRAGON_GROWL, 0.7F, 1.3F);
      }
      return hit;
   }

   private static boolean roar(ServerPlayer player, int level) {
      roar(player, level, true);
      return true;
   }

   private static boolean echoCast(ServerPlayer player, int level) {
      start(ECHO, player, echoTicks(level), level);
      Fx.glyphs(world(player), player.getX(), player.getY() + 1.4, player.getZ(), 8, 0.5, 0.03, Skill.ECHO_EDGE.color);
      Skills.sound(player, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.0F, 0.7F);
      return true;
   }

   /** An echo lands: a share of the blow, again. */
   static void ring(Echo echo) {
      if (!echo.target.isAlive() || !echo.owner.isAlive() || echo.target.level() != echo.owner.level()) {
         return;
      }
      echo.target.invulnerableTime = 0;
      hurtSettled(echo.owner, echo.target, echo.amount, Skill.ECHO_EDGE);
      ServerLevel world = world(echo.owner);
      Fx.slash(world, echo.target.getX(), echo.target.getY() + echo.target.getBbHeight() * 0.5, echo.target.getZ(), 1, 0.1, Skill.ECHO_EDGE.color);
      world.playSound(null, echo.target.getX(), echo.target.getY(), echo.target.getZ(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 1.0F, 1.5F);
   }

   private static boolean emberCast(ServerPlayer player, int level) {
      start(EMBER, player, emberTicks(level), level);
      world(player).sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.4, 0.7, 0.4, 0.02);
      Fx.motes(world(player), player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.45, 0.04, Skill.UNDYING_EMBER.color);
      Skills.sound(player, SoundEvents.FIRECHARGE_USE, 1.0F, 0.8F);
      return true;
   }

   /** The star falls on the creature in the crosshair, or where the look meets the ground, within 24 blocks. */
   private static boolean cinderfall(ServerPlayer player, int level) {
      LivingEntity target = crosshair(player, 24.0);
      Vec3 at = target != null ? target.position() : blockInSight(player, 24.0);
      if (at == null) {
         return false;
      }
      STARS.add(new Star(player, at, player.level().getGameTime() + CINDER_DELAY, level));
      Skills.sound(player, SoundEvents.BLAZE_SHOOT, 1.0F, 0.6F);
      return true;
   }

   /** While the star falls: a ring on the ground and the star coming down. */
   private static void falling(Star star, long now) {
      ServerLevel world = world(star.owner);
      double radius = cinderRadius(star.level);
      for (int i = 0; i < 12; i++) {
         double angle = Math.PI * 2.0 * i / 12.0 + now * 0.1;
         world.sendParticles(ParticleTypes.FLAME, star.at.x + Math.cos(angle) * radius, star.at.y + 0.1, star.at.z + Math.sin(angle) * radius, 1, 0.0, 0.0, 0.0, 0.0);
      }
      double height = (star.lands - now) * 0.8;
      world.sendParticles(ParticleTypes.LAVA, star.at.x, star.at.y + height, star.at.z, 2, 0.2, 0.2, 0.2, 0.0);
      world.sendParticles(ParticleTypes.FLAME, star.at.x, star.at.y + height, star.at.z, 8, 0.3, 0.3, 0.3, 0.02);
   }

   /** The star lands. Returns how many it hit. */
   static int land(Star star) {
      ServerLevel world = world(star.owner);
      double radius = cinderRadius(star.level);
      float damage = cinderDamage(attack(star.owner), star.level);
      int hit = 0;
      for (LivingEntity target : foes(star.owner, new AABB(star.at, star.at).inflate(radius, 3.0, radius))) {
         Vec3 to = target.position().subtract(star.at);
         if (to.horizontalDistance() > radius) {
            continue;
         }
         target.invulnerableTime = 0;
         Skills.hurt(star.owner, target, damage, Skill.CINDERFALL);
         target.igniteForSeconds(5.0F);
         target.knockback(0.8, -to.x, -to.z);
         hit++;
      }
      world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, star.at.x, star.at.y + 0.5, star.at.z, 1, 0.0, 0.0, 0.0, 0.0);
      Fx.ring(world, star.at.x, star.at.y + 0.8, star.at.z, Skill.CINDERFALL.color);
      Fx.shards(world, star.at.x, star.at.y + 0.5, star.at.z, 30, radius * 0.3, 0.4, Skill.CINDERFALL.color);
      world.sendParticles(ParticleTypes.FLAME, star.at.x, star.at.y + 0.5, star.at.z, 80, radius * 0.4, 0.4, radius * 0.4, 0.15);
      world.sendParticles(ParticleTypes.LARGE_SMOKE, star.at.x, star.at.y + 0.5, star.at.z, 30, radius * 0.3, 0.6, radius * 0.3, 0.05);
      world.playSound(null, star.at.x, star.at.y, star.at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F, 0.7F);
      return hit;
   }

   // ---------------------------------------------------------------- what runs over time

   /** Wells pull and burst, stars fall and land, echoes ring, marks close. {@code now} is the overworld's game time. */
   static void advance(long now) {
      for (Iterator<Well> it = WELLS.iterator(); it.hasNext();) {
         Well well = it.next();
         if (!well.owner.isAlive() || well.owner.isRemoved()) {
            it.remove();
         } else if (now >= well.ends) {
            it.remove();
            burst(well);
         } else {
            pull(well);
         }
      }
      for (Iterator<Star> it = STARS.iterator(); it.hasNext();) {
         Star star = it.next();
         if (star.owner.isRemoved()) {
            it.remove();
         } else if (now >= star.lands) {
            it.remove();
            land(star);
         } else {
            falling(star, now);
         }
      }
      for (Echo echo : List.copyOf(ECHOES)) {
         if (now >= echo.due) {
            ECHOES.remove(echo);
            ring(echo);
         }
      }
      for (Sever sever : List.copyOf(SEVERED.values())) {
         if (now >= sever.until || !sever.target.isAlive() || sever.owner.isRemoved()) {
            closeSever(sever);
         }
      }
      if (now % 200 == 0) {
         QUARRY.values().removeIf(entry -> now >= entry[0] + 200);
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (!WELLS.isEmpty() || !STARS.isEmpty() || !ECHOES.isEmpty() || !SEVERED.isEmpty() || !QUARRY.isEmpty()) {
         advance(event.getServer().overworld().getGameTime());
      }
   }

   // ---------------------------------------------------------------- damage rules

   /** Runs after the Quickstep and dodge rule (HIGHEST in {@link Skills}), so a blow that never lands is not answered. */
   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onIncoming(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      boolean bypass = event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY);
      // Mirrorstep: the next melee blow is slipped and answered
      if (victim instanceof ServerPlayer player && mirror(player) && !bypass && event.getSource().getEntity() instanceof LivingEntity attacker
         && attacker != player && event.getSource().getDirectEntity() == attacker) {
         event.setCanceled(true);
         answer(player, attacker, levelOf(MIRROR, player));
         return;
      }
      float factor = 1.0F;
      // the hunter's own blows
      if (event.getSource().getEntity() instanceof ServerPlayer attacker && victim != attacker) {
         if (zenith(attacker)) {
            factor *= ZENITH_DEALT;
         }
         if (oath(attacker) && event.getSource().getDirectEntity() == attacker && !Mastery.skillDamage) {
            factor *= 1.0F + oathBonus(levelOf(OATH, attacker));
         }
      }
      // prey takes more from every hunter
      if (event.getSource().getEntity() instanceof Player && marked(victim)) {
         factor *= 1.0F + markBonus(levelOf(QUARRY, victim));
      }
      // blows the hunter takes
      if (victim instanceof ServerPlayer player && !bypass) {
         if (zenith(player)) {
            factor *= ZENITH_TAKEN;
         }
         if (bulwark(player) && event.getSource().getEntity() != null) {
            factor *= BULWARK_TAKEN;
         }
      }
      if (factor != 1.0F) {
         event.setAmount(event.getAmount() * factor);
      }
   }

   /** What was dealt: the oath heals, echoes are queued, and Severance keeps count. */
   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getEntity() == player || event.getNewDamage() <= 0.0F) {
         return;
      }
      LivingEntity target = event.getEntity();
      boolean melee = event.getSource().getDirectEntity() == player && !Mastery.skillDamage;
      if (melee && oath(player)) {
         player.heal(event.getNewDamage() * OATH_LEECH);
      }
      if (melee && echoing(player)) {
         ECHOES.add(new Echo(player, target, event.getNewDamage() * echoShare(levelOf(ECHO, player)), player.level().getGameTime() + ECHO_DELAY));
      }
      Sever sever = SEVERED.get(target.getUUID());
      if (sever != null && sever.owner == player) {
         sever.taken += event.getNewDamage();
      }
   }

   /** Undying Ember: the blow that would kill leaves the hunter standing instead. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer held && Support.unbroken(held) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         event.setCanceled(true);
         Support.stand(held);
         return;
      }
      if (event.getEntity() instanceof ServerPlayer player && ember(player) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         int level = levelOf(EMBER, player);
         EMBER.remove(player.getUUID());
         event.setCanceled(true);
         player.setHealth(Math.max(1.0F, player.getMaxHealth() * emberHealth(level)));
         Skills.IFRAMES.put(player.getUUID(), player.level().getGameTime() + 60L);
         player.clearFire();
         world(player).sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.4, 0.9, 0.4, 0.12);
         world(player).sendParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.4, 0.6, 0.4, 0.0);
         Fx.ring(world(player), player.getX(), player.getY() + 1.0, player.getZ(), Skill.UNDYING_EMBER.color);
         Fx.glyphs(world(player), player.getX(), player.getY() + 0.5, player.getZ(), 10, 0.6, 0.03, Skill.UNDYING_EMBER.color);
         Skills.sound(player, SoundEvents.BLAZE_DEATH, 0.8F, 1.4F);
         Sys.overlay(player, Component.translatable("skill.solo_leveling.undying_ember.saved"));
      }
   }

   @SubscribeEvent
   public static void onKnockback(LivingKnockBackEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && bulwark(player)) {
         event.setCanceled(true);
      }
   }

   // ---------------------------------------------------------------- boss scrolls

   /** Raid bosses teach the roar and the echo; Spire guardians the ember and the falling star. */
   public static List<Skill> scrollPool(boolean raidBoss, boolean spireBoss) {
      return raidBoss ? List.of(Skill.BREAKING_ROAR, Skill.ECHO_EDGE) : spireBoss ? List.of(Skill.UNDYING_EMBER, Skill.CINDERFALL) : List.of();
   }

   /** The scroll a boss would drop for this hunter: one they do not know yet, if any is left. Null for other creatures. */
   public static Skill scrollFor(boolean raidBoss, boolean spireBoss, PlayerData data, RandomSource random) {
      List<Skill> pool = scrollPool(raidBoss, spireBoss);
      if (pool.isEmpty()) {
         return null;
      }
      List<Skill> unknown = pool.stream().filter(s -> !Skills.learned(data, s)).toList();
      List<Skill> from = unknown.isEmpty() ? pool : unknown;
      return from.get(random.nextInt(from.size()));
   }

   /** A raid's boss (its own raid has a boss seat and this is a boss), or a Spire guardian (the named creature of a guardian floor). */
   static boolean raidBoss(LivingEntity dead) {
      if (Events.category(dead) != Events.Category.BOSS) {
         return false;
      }
      RaidRegistry.Instance instance = RaidRegistry.at(dead);
      return instance != null && instance.def.boss();
   }

   static boolean spireBoss(LivingEntity dead) {
      return dead.getPersistentData().getBoolean("sl_spire") && dead.hasCustomName();
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      LivingEntity dead = event.getEntity();
      if (!(event.getSource().getEntity() instanceof ServerPlayer killer) || dead instanceof Player) {
         return;
      }
      boolean raid = raidBoss(dead);
      if (raid && dead.getRandom().nextFloat() < SpellLoot.RAID_BOSS.chance()) {
         net.minecraft.world.item.ItemStack spell = SpellLoot.scroll((ServerLevel)dead.level(), SpellLoot.RAID_BOSS, dead.getRandom());
         if (!spell.isEmpty()) {
            event.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getY() + 0.5, dead.getZ(), spell));
         }
      }
      boolean spire = !raid && spireBoss(dead);
      if (!raid && !spire || dead.getRandom().nextFloat() >= (raid ? RAID_SCROLL_CHANCE : SPIRE_SCROLL_CHANCE)) {
         return;
      }
      Skill skill = scrollFor(raid, spire, Sys.data(killer), dead.getRandom());
      if (skill != null) {
         event.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getY() + 0.5, dead.getZ(), ModItems.SkillScroll.of(skill)));
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      UUID id = event.getEntity().getUUID();
      for (Map<UUID, long[]> map : List.of(ZENITH, MIRROR, OATH, BULWARKS, ECHO, EMBER)) {
         map.remove(id);
      }
      WELLS.removeIf(w -> w.owner.getUUID().equals(id));
      STARS.removeIf(s -> s.owner.getUUID().equals(id));
      ECHOES.removeIf(e -> e.owner.getUUID().equals(id));
      SEVERED.values().removeIf(s -> s.owner.getUUID().equals(id));
   }

   /** Clears every running effect (the self-test, between checks). */
   static void reset() {
      for (Map<UUID, long[]> map : List.of(ZENITH, MIRROR, OATH, BULWARKS, ECHO, EMBER, QUARRY)) {
         map.clear();
      }
      SEVERED.clear();
      WELLS.clear();
      STARS.clear();
      ECHOES.clear();
   }
}
