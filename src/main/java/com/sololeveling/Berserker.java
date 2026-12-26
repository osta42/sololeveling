package com.sololeveling;

import com.sololeveling.Skills.Skill;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/** The Berserker: nearer to death, harder to stop. Fury (see {@link ClassKit}), Warpath, Red Harvest and Unbowed. */
public final class Berserker {
   static final class Charge {
      final ServerPlayer owner;
      final Vec3 dir, from;
      final long began;
      final int level, ticks;
      final List<LivingEntity> carried = new ArrayList<>();
      Vec3 last;
      int stuck;

      Charge(ServerPlayer owner, Vec3 dir, long began, int level) {
         this.owner = owner;
         this.dir = dir;
         this.from = owner.position();
         this.last = this.from;
         this.began = began;
         this.level = level;
         this.ticks = (int)Math.ceil(ClassNumbers.warpathLength(level) / ClassNumbers.WARPATH_SPEED) + 2;
      }
   }

   record Harvest(ServerPlayer owner, long began, int level) {
   }

   /** Creatures are drawn about this many ticks late: the carried are held so far ahead, so that they are seen in front. */
   private static final double CARRY_LEAD = 6.0;
   /** How far ahead of the hunter a creature is taken along, in blocks. */
   private static final double CARRY_GRAB = 3.0;
   /** How much faster or slower than the hunter the carried may move, in blocks a tick. */
   private static final double CARRY_PULL = 1.4;

   static final Map<UUID, Charge> CHARGES = new HashMap<>();
   static final Map<UUID, Harvest> HARVESTS = new HashMap<>();
   /** Hunters no blow can fell: the tick it ends. */
   private static final Map<UUID, Long> UNBOWED = new HashMap<>();
   private static final Map<UUID, ServerPlayer> STANDING = new HashMap<>();

   private Berserker() {
   }

   // ---------------------------------------------------------------- Warpath

   static boolean warpath(ServerPlayer player, int level) {
      if (player.isPassenger()) {
         return false;
      }
      CHARGES.put(player.getUUID(), new Charge(player, Skills.flatLook(player), player.level().getGameTime(), level));
      ServerLevel world = ClassKit.world(player);
      world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(player.blockPosition().below())), player.getX(), player.getY() + 0.1, player.getZ(), 24, 0.4, 0.05, 0.4, 0.2);
      Fx.ring(world, player.getX(), player.getY() + 0.3, player.getZ(), Skill.WARPATH.color);
      Skills.sound(player, SoundEvents.RAVAGER_ROAR, 0.8F, 1.1F);
      Skills.sound(player, SoundEvents.GOAT_LONG_JUMP, 1.0F, 0.7F);
      return true;
   }

   /** One tick of the charge. True when it is over. */
   static boolean rush(Charge charge, long now) {
      ServerPlayer player = charge.owner;
      ServerLevel world = ClassKit.world(player);
      long age = now - charge.began;
      Vec3 at = player.position();
      charge.stuck = age > 3 && at.subtract(charge.last).horizontalDistance() < 0.15 ? charge.stuck + 1 : 0;
      charge.last = at;
      if (age >= charge.ticks || charge.stuck >= 3 || at.subtract(charge.from).horizontalDistance() >= ClassNumbers.warpathLength(charge.level)) {
         return true;
      }
      Skills.launch(player, new Vec3(charge.dir.x * ClassNumbers.WARPATH_SPEED, Math.min(0.0, player.getDeltaMovement().y), charge.dir.z * ClassNumbers.WARPATH_SPEED));
      Vec3 front = at.add(charge.dir.scale(1.3));
      // where the hunter will be when the creature's place is drawn, but never past the end of the charge, where it is slammed down
      double reach = Math.min(at.subtract(charge.from).horizontalDistance() + CARRY_LEAD * ClassNumbers.WARPATH_SPEED, ClassNumbers.warpathLength(charge.level)) + 1.3;
      Vec3 ahead = charge.from.add(charge.dir.scale(reach));
      // taken a little before they are touched, for the same lateness as below; never past the end of the charge
      double grab = Math.clamp(ClassNumbers.warpathLength(charge.level) - at.subtract(charge.from).horizontalDistance(), 0.0, CARRY_GRAB);
      for (LivingEntity target : MoreSkills.foes(player, player.getBoundingBox().move(charge.dir.scale(1.0)).expandTowards(charge.dir.scale(grab)).inflate(0.8, 0.5, 0.8))) {
         if (!charge.carried.contains(target)) {
            charge.carried.add(target);
            ClassKit.feed(player, ClassNumbers.WARPATH_FURY);
            Fx.ring(world, target.getX(), target.getY() + 1.0, target.getZ(), Skill.WARPATH.color);
            ClassKit.play(world, target.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.7F);
         }
      }
      for (LivingEntity target : charge.carried) {
         if (target.isAlive() && !ClassKit.boss(target)) {
            Vec3 pull = ahead.subtract(target.position()).multiply(1.0, 0.0, 1.0).scale(0.5);
            pull = pull.length() > CARRY_PULL ? pull.normalize().scale(CARRY_PULL) : pull;
            target.setDeltaMovement(charge.dir.x * ClassNumbers.WARPATH_SPEED + pull.x, 0.08, charge.dir.z * ClassNumbers.WARPATH_SPEED + pull.z);
            target.hurtMarked = true;
         }
      }
      world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(player.blockPosition().below())), at.x, at.y + 0.1, at.z, 8, 0.3, 0.05, 0.3, 0.1);
      Fx.motes(world, at.x, at.y + 1.0, at.z, 5, 0.35, 0.0, Skill.WARPATH.color);
      Fx.shards(world, front.x, front.y + 0.9, front.z, 3, 0.4, 0.08, Skill.WARPATH.color);
      return false;
   }

   /** The end of it: what was carried, and what stands in front, goes into the ground. Returns how many. */
   static int slam(Charge charge) {
      ServerPlayer player = charge.owner;
      ServerLevel world = ClassKit.world(player);
      Vec3 at = player.position().add(charge.dir.scale(1.5));
      List<LivingEntity> struck = new ArrayList<>(charge.carried);
      for (LivingEntity target : ClassKit.around(player, at, 2.5)) {
         if (!struck.contains(target)) {
            struck.add(target);
         }
      }
      // whatever was torn loose on the way still took the charge
      struck.removeIf(e -> !e.isAlive() || e.level() != world || e.distanceTo(player) > ClassNumbers.warpathLength(charge.level) + 4.0);
      float damage = Jobs.power(player) * ClassNumbers.warpath(charge.level);
      for (LivingEntity target : struck) {
         ClassKit.strike(player, target, damage, Skill.WARPATH);
         Combat.addPosture(target, Combat.maxPosture(target) * (ClassKit.boss(target) ? 0.1F : 0.3F), player);
         if (!ClassKit.boss(target)) {
            target.setDeltaMovement(charge.dir.x * 0.3, 0.4, charge.dir.z * 0.3);
            target.hurtMarked = true;
         }
      }
      player.setDeltaMovement(Vec3.ZERO);
      player.hurtMarked = true;
      Fx.slash(world, at.x, at.y + 0.6, at.z, 5, 0.9, Skill.WARPATH.color);
      Fx.motes(world, at.x, at.y + 0.5, at.z, 24, 1.1, 0.05, Skill.WARPATH.color);
      world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(net.minecraft.core.BlockPos.containing(at).below())), at.x, at.y + 0.1, at.z, 50, 1.2, 0.1, 1.2, 0.25);
      Fx.ring(world, at.x, at.y + 0.4, at.z, Skill.WARPATH.color);
      Fx.shards(world, at.x, at.y + 0.4, at.z, 34, 0.7, 0.45, Skill.WARPATH.color);
      ClassKit.play(world, at, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.1F, 0.7F);
      return struck.size();
   }

   // ---------------------------------------------------------------- Red Harvest

   static boolean redHarvest(ServerPlayer player, int level) {
      Harvest harvest = new Harvest(player, player.level().getGameTime(), level);
      HARVESTS.put(player.getUUID(), harvest);
      sweep(harvest, 0);
      return true;
   }

   /** One of the three sweeps, each wider. Returns how many it struck. */
   static int sweep(Harvest harvest, int number) {
      ServerPlayer player = harvest.owner;
      ServerLevel world = ClassKit.world(player);
      double radius = ClassNumbers.HARVEST[number];
      float damage = Jobs.power(player) * ClassNumbers.harvest(harvest.level);
      List<LivingEntity> foes = ClassKit.around(player, player.position(), radius);
      for (LivingEntity foe : foes) {
         ClassKit.strike(player, foe, damage, Skill.RED_HARVEST);
         Combat.addPosture(foe, damage * 0.5F, player);
         Vec3 at = ClassKit.middle(foe);
         Fx.shards(world, at.x, at.y, at.z, 8, 0.25, 0.3, Skill.RED_HARVEST.color);
         // what the blade takes runs back to the Berserker
         Vec3 to = ClassKit.middle(player);
         for (double t = 0.15; t < 1.0; t += 0.17) {
            Vec3 p = at.lerp(to, t);
            Fx.motes(world, p.x, p.y + Math.sin(t * Math.PI) * 0.4, p.z, 1, 0.03, 0.0, Skill.BLOOD_OATH.color);
         }
      }
      if (!foes.isEmpty()) {
         player.heal(player.getMaxHealth() * Math.min(ClassNumbers.HARVEST_MOST, ClassNumbers.HARVEST_HEAL * foes.size()));
      }
      int points = (int)(radius * 5.0);
      for (int i = 0; i < points; i++) {
         double angle = Math.PI * 2.0 * i / points + number * 0.4;
         Fx.slash(world, player.getX() + Math.cos(angle) * radius * 0.85, player.getY() + 0.9 + number * 0.15, player.getZ() + Math.sin(angle) * radius * 0.85, 1, 0.0,
            Skill.RED_HARVEST.color);
      }
      ClassKit.circle(world, player.position(), radius, points * 2, 0.0, Skill.RED_HARVEST.color);
      player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
      Skills.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F - number * 0.15F);
      if (number == ClassNumbers.HARVEST.length - 1) {
         Fx.ring(world, player.getX(), player.getY() + 0.8, player.getZ(), Skill.RED_HARVEST.color);
         Skills.sound(player, SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.6F);
      }
      return foes.size();
   }

   // ---------------------------------------------------------------- Unbowed

   static boolean unbowed(ServerPlayer player, int level) {
      int ticks = ClassNumbers.unbowedTicks(level);
      UNBOWED.put(player.getUUID(), player.level().getGameTime() + ticks);
      STANDING.put(player.getUUID(), player);
      ClassKit.busy(player, ticks);
      ClassKit.feed(player, 100.0F);
      ServerLevel world = ClassKit.world(player);
      world.sendParticles(Fx.of(Fx.GRAND_PILLAR, Skill.UNBOWED.color & 0xFFFFFF), player.getX(), player.getY(), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      Fx.shards(world, player.getX(), player.getY() + 1.0, player.getZ(), 60, 0.5, 0.5, Skill.UNBOWED.color);
      Fx.ring(world, player.getX(), player.getY() + 1.0, player.getZ(), Skill.UNBOWED.color);
      Skills.sound(player, SoundEvents.RAVAGER_ROAR, 1.2F, 0.7F);
      Skills.sound(player, SoundEvents.WARDEN_HEARTBEAT, 1.4F, 0.8F);
      return true;
   }

   public static boolean unbowed(Player player) {
      Long until = UNBOWED.get(player.getUUID());
      return until != null && player.level().getGameTime() < until;
   }

   /** Last of all, after armour, shields and friends: a blow leaves one point of health. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onWound(LivingDamageEvent.Pre event) {
      if (event.getEntity() instanceof ServerPlayer player && unbowed(player) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
         && event.getNewDamage() > player.getHealth() - 1.0F) {
         event.setNewDamage(Math.max(0.0F, player.getHealth() - 1.0F));
         ServerLevel world = ClassKit.world(player);
         Fx.shards(world, player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.3, 0.3, Skill.UNBOWED.color);
         Skills.sound(player, SoundEvents.SHIELD_BLOCK, 0.8F, 0.5F);
      }
   }

   /** Nothing turns a charge aside. */
   @SubscribeEvent
   public static void onKnockback(LivingKnockBackEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && (CHARGES.containsKey(player.getUUID()) || unbowed(player))) {
         event.setCanceled(true);
      }
   }

   private static void rest(ServerPlayer player) {
      if (player.isAlive() && !player.isRemoved()) {
         player.heal(player.getMaxHealth() * ClassNumbers.UNBOWED_HEAL);
         Fx.motes(ClassKit.world(player), player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.05, Skill.UNBOWED.color);
         Skills.sound(player, SoundEvents.WARDEN_HEARTBEAT, 1.0F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- over time

   static void advance(long now) {
      for (Charge charge : List.copyOf(CHARGES.values())) {
         if (!charge.owner.isAlive() || charge.owner.isRemoved()) {
            CHARGES.remove(charge.owner.getUUID());
         } else if (rush(charge, now)) {
            CHARGES.remove(charge.owner.getUUID());
            slam(charge);
         }
      }
      for (Harvest harvest : List.copyOf(HARVESTS.values())) {
         long age = now - harvest.began;
         int number = (int)(age / ClassNumbers.HARVEST_EVERY);
         if (number >= ClassNumbers.HARVEST.length || !harvest.owner.isAlive() || harvest.owner.isRemoved()) {
            HARVESTS.remove(harvest.owner.getUUID());
         } else if (age > 0 && age % ClassNumbers.HARVEST_EVERY == 0) {
            sweep(harvest, number);
         }
      }
      for (ServerPlayer player : List.copyOf(STANDING.values())) {
         if (!player.isAlive() || player.isRemoved() || now >= UNBOWED.getOrDefault(player.getUUID(), 0L)) {
            forgetStand(player.getUUID());
            rest(player);
            continue;
         }
         ClassKit.feed(player, 100.0F);
         if (now % 3 == 0) {
            ServerLevel world = ClassKit.world(player);
            Fx.motes(world, player.getX(), player.getY() + 0.9, player.getZ(), 3, 0.4, 0.03, Skill.UNBOWED.color);
            if (now % 15 == 0) {
               ClassKit.circle(world, player.position(), 1.6, 16, now * 0.1, Skill.UNBOWED.color);
               Skills.sound(player, SoundEvents.WARDEN_HEARTBEAT, 0.7F, 1.2F);
            }
         }
      }
   }

   private static void forgetStand(UUID id) {
      UNBOWED.remove(id);
      STANDING.remove(id);
   }

   static void forget(UUID id) {
      CHARGES.remove(id);
      HARVESTS.remove(id);
      forgetStand(id);
   }
}
