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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** The Guardian: the wall the party stands behind. Resolve, the cover it gives, Gatebreaker, Sanctum and Oathwall. */
public final class Guardian {
   static final class Sanctum {
      final ServerPlayer owner;
      final Vec3 at;
      final long began;
      final int level;
      final net.minecraft.world.level.Level world;

      Sanctum(ServerPlayer owner, Vec3 at, long began, int level) {
         this.owner = owner;
         this.world = owner.level();
         this.at = at;
         this.began = began;
         this.level = level;
      }
   }

   static final class Wall {
      final ServerPlayer owner;
      final long ends;
      final int level;
      /** What it has held off so far, and what of it the Guardian still has to bear. */
      float held, owed;

      Wall(ServerPlayer owner, long ends, int level) {
         this.owner = owner;
         this.ends = ends;
         this.level = level;
      }
   }

   private record Answer(ServerPlayer owner, LivingEntity target) {
   }

   static final Map<UUID, Sanctum> SANCTUMS = new HashMap<>();
   static final Map<UUID, Wall> WALLS = new HashMap<>();
   /** Blows Bulwark Cry gives back, a tick later: a blow inside a blow confuses the game's own damage. */
   private static final List<Answer> ANSWERS = new ArrayList<>();
   private static final Map<UUID, Long> ANSWERED = new HashMap<>();

   private Guardian() {
   }

   private static boolean is(ServerPlayer player) {
      return Jobs.of(Sys.data(player)) == Jobs.Job.GUARDIAN;
   }

   // ---------------------------------------------------------------- always on

   /** A creature that was after a friend turns on the Guardian who struck it. */
   static void turn(ServerPlayer player, LivingEntity struck) {
      if (struck instanceof Mob mob && mob.isAlive() && mob.getTarget() instanceof ServerPlayer friend && friend != player && ClassKit.together(player, friend)) {
         mob.setTarget(player);
      }
   }

   /** Full Resolve makes the next Aegis or Gatebreaker stronger and is spent on it. */
   static float spend(ServerPlayer player) {
      if (ClassKit.gauge(Sys.data(player)) < 99.9F) {
         return 1.0F;
      }
      ClassKit.set(player, 0.0F);
      Fx.glyphs(ClassKit.world(player), player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.6, 0.04, Jobs.Job.GUARDIAN.color);
      Skills.sound(player, SoundEvents.BELL_BLOCK, 0.8F, 1.2F);
      return ClassNumbers.RESOLVE_SPENT;
   }

   /** What a creature's blow still does, after armour: Resolve, the cover of a Guardian close by, and the Oathwall. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onWound(LivingDamageEvent.Pre event) {
      if (event.getEntity() instanceof ServerPlayer victim && event.getSource().getEntity() instanceof Mob && event.getNewDamage() > 0.0F
         && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         event.setNewDamage(taken(victim, event.getNewDamage()));
      }
   }

   static float taken(ServerPlayer victim, float blow) {
      float left = blow;
      Wall own = WALLS.get(victim.getUUID());
      if (is(victim)) {
         left *= 1.0F - ClassNumbers.RESOLVE_GUARD * ClassKit.share(Sys.data(victim));
      }
      if (own != null) {
         own.held += left * (1.0F - ClassNumbers.WALL_SELF);
         left *= ClassNumbers.WALL_SELF;
         return left;
      }
      Party.Group group = Party.of(victim);
      if (group == null) {
         return left;
      }
      boolean covered = false;
      Wall best = null;
      for (UUID id : group.members) {
         ServerPlayer friend = id.equals(victim.getUUID()) ? null : Party.lookup.apply(id);
         if (friend == null || !friend.isAlive() || friend.level() != victim.level() || !is(friend)) {
            continue;
         }
         double distance = friend.distanceTo(victim);
         covered |= distance <= ClassNumbers.COVER_RADIUS;
         if (distance <= ClassNumbers.WALL_RADIUS && WALLS.containsKey(id)) {
            best = WALLS.get(id);
         }
      }
      // two Guardians cover no better than one
      if (covered) {
         left *= 1.0F - ClassNumbers.COVER;
      }
      if (best != null) {
         float held = left * ClassNumbers.WALL_HOLDS;
         best.held += held;
         best.owed += held * ClassNumbers.WALL_SHARE * ClassNumbers.WALL_SELF;
         left -= held;
         thread(best.owner, victim);
      }
      return left;
   }

   /** Bulwark Cry: who strikes the Guardian at arm's length is struck back. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onStruck(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && MoreSkills.bulwark(player) && event.getSource().getEntity() instanceof Mob mob
         && event.getSource().getDirectEntity() == mob) {
         long now = player.level().getGameTime();
         Long last = ANSWERED.get(mob.getUUID());
         if (last == null || now - last >= ClassNumbers.BULWARK_GAP) {
            ANSWERED.put(mob.getUUID(), now);
            ANSWERS.add(new Answer(player, mob));
         }
      }
   }

   private static void thread(ServerPlayer from, ServerPlayer to) {
      ServerLevel world = ClassKit.world(from);
      Vec3 a = ClassKit.middle(from), b = ClassKit.middle(to);
      double length = a.distanceTo(b);
      for (double d = 0.0; d <= length; d += 0.5) {
         Vec3 p = a.lerp(b, length < 0.01 ? 0.0 : d / length);
         Fx.motes(world, p.x, p.y, p.z, 1, 0.02, 0.0, Skill.OATHWALL.color);
      }
      Fx.ring(world, b.x, b.y, b.z, Skill.OATHWALL.color);
      ClassKit.play(world, b, SoundEvents.SHIELD_BLOCK, 0.6F, 0.7F);
   }

   // ---------------------------------------------------------------- Gatebreaker

   static boolean gatebreaker(ServerPlayer player, int level) {
      Vec3 dir = Skills.flatLook(player);
      List<LivingEntity> struck = new ArrayList<>();
      for (LivingEntity target : MoreSkills.foes(player, player.getBoundingBox().inflate(ClassNumbers.GATE_RANGE, 2.5, ClassNumbers.GATE_RANGE))) {
         Vec3 to = target.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
         if (to.length() <= ClassNumbers.GATE_RANGE + target.getBbWidth() * 0.5 && (to.lengthSqr() < 0.25 || to.normalize().dot(dir) > 0.5)) {
            struck.add(target);
         }
      }
      if (struck.isEmpty()) {
         // nothing in the way: nothing spent
         return false;
      }
      float damage = Jobs.power(player) * ClassNumbers.gate(level) * spend(player);
      ServerLevel world = ClassKit.world(player);
      for (LivingEntity target : struck) {
         boolean boss = ClassKit.boss(target);
         ClassKit.strike(player, target, damage, Skill.GATEBREAKER);
         Combat.addPosture(target, Combat.maxPosture(target) * (boss ? ClassNumbers.GATE_POSTURE_BOSS : ClassNumbers.GATE_POSTURE), player);
         if (!boss) {
            target.push(dir.x * 1.1, 0.35, dir.z * 1.1);
            target.hurtMarked = true;
         }
         Vec3 at = ClassKit.middle(target);
         Fx.shards(world, at.x, at.y, at.z, 16, 0.3, 0.35, Skill.GATEBREAKER.color);
      }
      Skills.launch(player, new Vec3(dir.x * 0.9, 0.12, dir.z * 0.9));
      // the gate: a tall face of light thrown forward, three times
      Vec3 side = new Vec3(-dir.z, 0.0, dir.x);
      for (int wave = 1; wave <= 3; wave++) {
         Vec3 front = player.position().add(dir.scale(wave * 1.5));
         for (double across = -1.6; across <= 1.6; across += 0.4) {
            for (double up = 0.2; up <= 2.4; up += 0.55) {
               Fx.motes(world, front.x + side.x * across, front.y + up, front.z + side.z * across, 1, 0.0, 0.0, Skill.GATEBREAKER.color);
            }
         }
         Fx.ring(world, front.x, front.y + 1.1, front.z, Skill.GATEBREAKER.color);
      }
      world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(player.blockPosition().below())), player.getX() + dir.x * 2.0, player.getY() + 0.1,
         player.getZ() + dir.z * 2.0, 30, 1.0, 0.1, 1.0, 0.2);
      Skills.sound(player, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.0F, 0.8F);
      Skills.sound(player, SoundEvents.SHIELD_BLOCK, 1.0F, 0.6F);
      return true;
   }

   // ---------------------------------------------------------------- Sanctum

   static boolean sanctum(ServerPlayer player, int level) {
      SANCTUMS.put(player.getUUID(), new Sanctum(player, player.position(), player.level().getGameTime(), level));
      ClassKit.busy(player, ClassNumbers.SANCTUM_TICKS);
      ServerLevel world = ClassKit.world(player);
      world.sendParticles(Fx.of(Fx.GRAND_PILLAR, Skill.SANCTUM.color & 0xFFFFFF), player.getX(), player.getY(), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      Fx.motes(world, player.getX(), player.getY() + 0.5, player.getZ(), 50, ClassNumbers.SANCTUM_RADIUS * 0.4, 0.05, Skill.SANCTUM.color);
      Skills.sound(player, SoundEvents.BEACON_ACTIVATE, 1.0F, 1.3F);
      Skills.sound(player, SoundEvents.BELL_RESONATE, 1.0F, 1.1F);
      return true;
   }

   /** One second on hallowed ground. Returns how many foes it burned. */
   static int hallow(Sanctum ground) {
      ServerLevel world = ClassKit.world(ground.owner);
      for (ServerPlayer friend : ClassKit.friends(ground.owner, ground.at, ClassNumbers.SANCTUM_RADIUS)) {
         friend.heal(friend.getMaxHealth() * ClassNumbers.sanctumHeal(ground.level));
         Fx.motes(world, friend.getX(), friend.getY() + 1.0, friend.getZ(), 8, 0.35, 0.03, Skill.SECOND_WIND.color);
      }
      float damage = Jobs.power(ground.owner) * ClassNumbers.sanctum(ground.level);
      List<LivingEntity> foes = ClassKit.around(ground.owner, ground.at, ClassNumbers.SANCTUM_RADIUS);
      for (LivingEntity foe : foes) {
         ClassKit.strike(ground.owner, foe, damage, Skill.SANCTUM);
         if (!ClassKit.boss(foe)) {
            foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1), ground.owner);
         }
         Fx.shards(world, foe.getX(), foe.getY() + 0.3, foe.getZ(), 6, 0.2, 0.2, Skill.SANCTUM.color);
      }
      world.sendParticles(Fx.of(Fx.GRAND_RUNE, Skill.SANCTUM.color & 0xFFFFFF), ground.at.x, ground.at.y + 0.07, ground.at.z, 1, 0.0, 0.0, 0.0, 0.0);
      return foes.size();
   }

   // ---------------------------------------------------------------- Oathwall

   static boolean oathwall(ServerPlayer player, int level) {
      int ticks = ClassNumbers.wallTicks(level);
      WALLS.put(player.getUUID(), new Wall(player, player.level().getGameTime() + ticks, level));
      ClassKit.busy(player, ticks);
      ServerLevel world = ClassKit.world(player);
      for (ServerPlayer friend : ClassKit.friends(player, player.position(), ClassNumbers.WALL_RADIUS)) {
         Fx.ring(world, friend.getX(), friend.getY() + 1.0, friend.getZ(), Skill.OATHWALL.color);
         world.sendParticles(Fx.of(Fx.PILLAR, Skill.OATHWALL.color & 0xFFFFFF), friend.getX(), friend.getY(), friend.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      }
      Skills.sound(player, SoundEvents.TRIDENT_THUNDER.value(), 0.5F, 0.7F);
      Skills.sound(player, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 1.0F, 0.6F);
      return true;
   }

   static float burstShare(float held, float health) {
      return 1.0F + (ClassNumbers.WALL_MOST - 1.0F) * Math.clamp(held / Math.max(1.0F, health), 0.0F, 1.0F);
   }

   /** The wall comes down: all it held goes back. Returns how many it struck. */
   static int burst(Wall wall) {
      ServerPlayer owner = wall.owner;
      ServerLevel world = ClassKit.world(owner);
      float damage = Jobs.power(owner) * ClassNumbers.wallBurst(wall.level) * burstShare(wall.held, owner.getMaxHealth());
      List<LivingEntity> foes = ClassKit.around(owner, owner.position(), ClassNumbers.WALL_BURST);
      for (LivingEntity foe : foes) {
         ClassKit.strike(owner, foe, damage, Skill.OATHWALL);
         if (!ClassKit.boss(foe)) {
            Vec3 away = foe.position().subtract(owner.position());
            foe.knockback(1.4, -away.x, -away.z);
         }
      }
      world.sendParticles(Fx.of(Fx.GRAND_PILLAR, Skill.OATHWALL.color & 0xFFFFFF), owner.getX(), owner.getY(), owner.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      for (double r = 2.0; r <= ClassNumbers.WALL_BURST; r += 2.0) {
         ClassKit.circle(world, owner.position(), r, (int)(r * 7.0), 0.0, Skill.OATHWALL.color);
      }
      Fx.shards(world, owner.getX(), owner.getY() + 1.0, owner.getZ(), 70, 1.0, 0.7, Skill.OATHWALL.color);
      Fx.glyphs(world, owner.getX(), owner.getY() + 1.0, owner.getZ(), 24, 2.0, 0.05, Skill.OATHWALL.color);
      ClassKit.play(world, owner.position(), SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.8F);
      ClassKit.play(world, owner.position(), SoundEvents.BELL_BLOCK, 1.2F, 0.6F);
      return foes.size();
   }

   /** What the friends were spared reaches the Guardian: the shield first, then health, and never the last of it. */
   private static void bear(Wall wall) {
      ServerPlayer owner = wall.owner;
      float due = wall.owed;
      wall.owed = 0.0F;
      if (due <= 0.0F) {
         return;
      }
      float shield = Math.min(owner.getAbsorptionAmount(), due);
      owner.setAbsorptionAmount(owner.getAbsorptionAmount() - shield);
      float wound = Math.min(due - shield, Math.max(0.0F, owner.getHealth() - 1.0F));
      owner.setHealth(owner.getHealth() - wound);
      ClassKit.feed(owner, wound / owner.getMaxHealth() * ClassNumbers.RESOLVE_HURT);
   }

   // ---------------------------------------------------------------- over time

   static void advance(long now) {
      if (!ANSWERS.isEmpty()) {
         for (Answer answer : List.copyOf(ANSWERS)) {
            if (answer.target.isAlive() && answer.owner.isAlive() && answer.target.level() == answer.owner.level()) {
               ClassKit.strike(answer.owner, answer.target, Jobs.power(answer.owner) * ClassNumbers.BULWARK_ANSWER, Skill.BULWARK);
               Vec3 at = ClassKit.middle(answer.target);
               Fx.slash(ClassKit.world(answer.owner), at.x, at.y, at.z, 1, 0.1, Skill.BULWARK.color);
               Fx.shards(ClassKit.world(answer.owner), at.x, at.y, at.z, 8, 0.2, 0.3, Skill.BULWARK.color);
            }
         }
         ANSWERS.clear();
      }
      if (now % 200 == 0) {
         ANSWERED.values().removeIf(then -> now - then > 200L);
      }
      for (Sanctum ground : List.copyOf(SANCTUMS.values())) {
         long age = now - ground.began;
         if (age > ClassNumbers.SANCTUM_TICKS || !ground.owner.isAlive() || ground.owner.isRemoved() || ground.owner.level() != ground.world) {
            SANCTUMS.remove(ground.owner.getUUID());
            continue;
         }
         if (age > 0 && age % ClassNumbers.SANCTUM_EVERY == 0) {
            hallow(ground);
         }
         if (age % 4 == 0) {
            ServerLevel world = ClassKit.world(ground.owner);
            ClassKit.circle(world, ground.at, ClassNumbers.SANCTUM_RADIUS, 28, age * 0.02, Skill.SANCTUM.color);
            ClassKit.circle(world, ground.at, ClassNumbers.SANCTUM_RADIUS * 0.55, 12, -age * 0.03, Skill.SANCTUM.color);
            Fx.glyphs(world, ground.at.x, ground.at.y + 0.2, ground.at.z, 2, ClassNumbers.SANCTUM_RADIUS * 0.4, 0.02, Skill.SANCTUM.color);
         }
      }
      for (Wall wall : List.copyOf(WALLS.values())) {
         if (!wall.owner.isAlive() || wall.owner.isRemoved()) {
            WALLS.remove(wall.owner.getUUID());
            continue;
         }
         if (now % 10 == 0 || now >= wall.ends) {
            bear(wall);
         }
         if (now >= wall.ends) {
            WALLS.remove(wall.owner.getUUID());
            burst(wall);
         } else if (now % 3 == 0) {
            ServerLevel world = ClassKit.world(wall.owner);
            // five shields of light turning round the Guardian, brighter the more they hold
            float full = (burstShare(wall.held, wall.owner.getMaxHealth()) - 1.0F) / (ClassNumbers.WALL_MOST - 1.0F);
            for (int i = 0; i < 5; i++) {
               double angle = now * 0.08 + i * Math.PI * 2.0 / 5.0;
               for (double up = 0.4; up <= 1.9; up += 0.5) {
                  Fx.motes(world, wall.owner.getX() + Math.cos(angle) * 1.5, wall.owner.getY() + up, wall.owner.getZ() + Math.sin(angle) * 1.5, 1 + Math.round(full * 2.0F), 0.05, 0.0,
                     Skill.OATHWALL.color);
               }
            }
            if (now % 12 == 0) {
               ClassKit.circle(world, wall.owner.position(), 3.0, 18, now * 0.05, Skill.OATHWALL.color);
            }
         }
      }
   }

   static void forget(UUID id) {
      SANCTUMS.remove(id);
      WALLS.remove(id);
      ANSWERS.removeIf(a -> a.owner.getUUID().equals(id));
   }
}
