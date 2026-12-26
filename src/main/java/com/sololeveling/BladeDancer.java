package com.sololeveling;

import com.sololeveling.Skills.Skill;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** The Blade Dancer: never where the blow lands. Flow (see {@link ClassKit}), Slipstream, Razor Waltz and Last Dance. */
public final class BladeDancer {
   /** A slipped blow counts once in this many ticks: a crowd's blows all miss at the same moment. */
   private static final int SLIP_GAP = 10;

   record Waltz(ServerPlayer owner, long began, int level) {
   }

   static final class Dance {
      final ServerPlayer owner;
      final long began;
      final int level;
      /** What the Flow spent on it makes of it. */
      final float share;
      LivingEntity target;

      Dance(ServerPlayer owner, LivingEntity target, long began, int level, float share) {
         this.owner = owner;
         this.target = target;
         this.began = began;
         this.level = level;
         this.share = share;
      }
   }

   private static final Map<UUID, Long> SLIPPED = new HashMap<>();
   /** Slipstreams: {the tick it ends, skill level}. */
   private static final Map<UUID, long[]> STREAMS = new HashMap<>();
   static final Map<UUID, Waltz> WALTZES = new HashMap<>();
   static final Map<UUID, Dance> DANCES = new HashMap<>();

   private BladeDancer() {
   }

   private static boolean is(ServerPlayer player) {
      return Jobs.of(Sys.data(player)) == Jobs.Job.BLADE_DANCER;
   }

   // ---------------------------------------------------------------- Flow

   /** A creature's blow went through where the dancer was: Flow, and the dancer's skills come back sooner. */
   static void slipped(ServerPlayer player) {
      if (!is(player) || DANCES.containsKey(player.getUUID())) {
         return;
      }
      long now = player.level().getGameTime();
      Long last = SLIPPED.get(player.getUUID());
      if (last != null && now - last < SLIP_GAP) {
         return;
      }
      SLIPPED.put(player.getUUID(), now);
      ClassKit.feed(player, ClassNumbers.FLOW_SLIP);
      PlayerData data = Sys.data(player);
      for (Skill skill : Skill.values()) {
         if (skill.job == Jobs.Job.BLADE_DANCER && Skills.cooldownLeft(data, skill, now) > 0L) {
            data.time("cd." + skill.id(), data.time("cd." + skill.id()) - ClassNumbers.SLIP_TICKS);
         }
      }
      Fx.motes(ClassKit.world(player), player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.4, 0.03, Jobs.Job.BLADE_DANCER.color);
      Skills.sound(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.9F, 1.5F + 0.4F * ClassKit.share(data));
   }

   /** At full Flow a creature's blow in five finds nobody there. */
   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onIncoming(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && is(player) && event.getSource().getEntity() instanceof Mob
         && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && ClassKit.gauge(Sys.data(player)) >= 99.9F
         && player.getRandom().nextFloat() < ClassNumbers.FLOW_MISS) {
         event.setCanceled(true);
         Fx.shards(ClassKit.world(player), player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.35, 0.1, Skill.MIRRORSTEP.color);
         Skills.sound(player, SoundEvents.PLAYER_ATTACK_WEAK, 0.7F, 1.8F);
      }
   }

   // ---------------------------------------------------------------- Slipstream

   static boolean slipstream(ServerPlayer player, int level) {
      int ticks = ClassNumbers.slipstreamTicks(level);
      STREAMS.put(player.getUUID(), new long[]{player.level().getGameTime() + ticks, level});
      ClassKit.busy(player, ticks);
      ServerLevel world = ClassKit.world(player);
      Fx.ring(world, player.getX(), player.getY() + 0.9, player.getZ(), Skill.SLIPSTREAM.color);
      for (int i = 0; i < 24; i++) {
         double angle = i * 0.55;
         Fx.motes(world, player.getX() + Math.cos(angle) * 0.9, player.getY() + i / 11.0, player.getZ() + Math.sin(angle) * 0.9, 1, 0.0, 0.0, Skill.SLIPSTREAM.color);
      }
      Skills.sound(player, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 0.9F, 1.5F);
      return true;
   }

   public static boolean streaming(net.minecraft.world.entity.player.Player player) {
      long[] stream = STREAMS.get(player.getUUID());
      return stream != null && player.level().getGameTime() < stream[0];
   }

   /** A dodge begins, from {@link Combat}. In the Slipstream it cuts what stands along its way. Returns how many. */
   static int dodged(ServerPlayer player, double yaw) {
      if (!streaming(player)) {
         return 0;
      }
      Vec3 dir = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
      Vec3 a = player.position().add(0.0, 0.9, 0.0), b = a.add(dir.scale(ClassNumbers.SLIPSTREAM_LENGTH));
      float damage = Jobs.power(player) * ClassNumbers.slipstream((int)STREAMS.get(player.getUUID())[1]);
      int hit = 0;
      for (LivingEntity target : MoreSkills.foes(player, new AABB(a, b).inflate(1.5, 1.5, 1.5))) {
         if (ClassKit.hostile(player, target) && MoreSkills.toSegment(ClassKit.middle(target), a, b) <= 1.4 + target.getBbWidth() * 0.5) {
            ClassKit.strike(player, target, damage, Skill.SLIPSTREAM);
            Combat.addPosture(target, damage * 0.5F, player);
            hit++;
         }
      }
      ServerLevel world = ClassKit.world(player);
      for (double d = 0.0; d <= ClassNumbers.SLIPSTREAM_LENGTH; d += 0.6) {
         Vec3 p = a.add(dir.scale(d));
         Fx.motes(world, p.x, p.y, p.z, 2, 0.2, 0.0, Skill.SLIPSTREAM.color);
         if (hit > 0 && d % 1.2 < 0.6) {
            Fx.slash(world, p.x, p.y, p.z, 1, 0.15, Skill.SLIPSTREAM.color);
         }
      }
      if (hit > 0) {
         Skills.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.7F);
      }
      return hit;
   }

   // ---------------------------------------------------------------- Razor Waltz

   static boolean razorWaltz(ServerPlayer player, int level) {
      WALTZES.put(player.getUUID(), new Waltz(player, player.level().getGameTime(), level));
      ClassKit.busy(player, ClassNumbers.WALTZ_CUTS * ClassNumbers.WALTZ_EVERY);
      Fx.shards(ClassKit.world(player), player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.6, 0.35, Skill.RAZOR_WALTZ.color);
      Skills.sound(player, SoundEvents.TRIDENT_RIPTIDE_2.value(), 0.8F, 1.5F);
      return true;
   }

   /** One cut of the blades round the dancer. Returns how many it struck. */
   static int whirl(Waltz waltz) {
      ServerPlayer player = waltz.owner;
      float damage = Jobs.power(player) * ClassNumbers.waltz(waltz.level);
      List<LivingEntity> foes = ClassKit.around(player, player.position(), ClassNumbers.WALTZ_RADIUS);
      for (LivingEntity foe : foes) {
         ClassKit.strike(player, foe, damage, Skill.RAZOR_WALTZ);
         Combat.addPosture(foe, damage * 0.4F, player);
         Vec3 at = ClassKit.middle(foe);
         Fx.slash(ClassKit.world(player), at.x, at.y, at.z, 1, 0.2, Skill.RAZOR_WALTZ.color);
      }
      Skills.sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F, foes.isEmpty() ? 1.9F : 1.5F);
      return foes.size();
   }

   private static void blades(Waltz waltz, long now) {
      ServerPlayer player = waltz.owner;
      ServerLevel world = ClassKit.world(player);
      // six blades of light on two rings turning against each other
      for (int i = 0; i < 6; i++) {
         boolean outer = i % 2 == 0;
         double angle = (outer ? 0.45 : -0.6) * now + i * Math.PI / 3.0, r = outer ? ClassNumbers.WALTZ_RADIUS - 0.6 : 2.2;
         double x = player.getX() + Math.cos(angle) * r, y = player.getY() + (outer ? 0.8 : 1.3), z = player.getZ() + Math.sin(angle) * r;
         Fx.slash(world, x, y, z, 1, 0.0, outer ? Skill.RAZOR_WALTZ.color : Skill.RIBBON_CUT.color);
         Fx.shards(world, x, y, z, 1, 0.05, 0.02, Skill.RAZOR_WALTZ.color);
      }
   }

   // ---------------------------------------------------------------- Last Dance

   static boolean lastDance(ServerPlayer player, int level) {
      LivingEntity target = MoreSkills.crosshair(player, ClassNumbers.DANCE_RANGE);
      if (target == null) {
         target = nearest(player);
      }
      if (target == null) {
         Sys.overlay(player, Component.translatable("skill.solo_leveling.last_dance.need"));
         return false;
      }
      float share = danceShare(ClassKit.share(Sys.data(player)));
      ClassKit.set(player, 0.0F);
      long now = player.level().getGameTime();
      int ticks = (ClassNumbers.DANCE_CUTS + 2) * ClassNumbers.DANCE_EVERY;
      DANCES.put(player.getUUID(), new Dance(player, target, now, level, share));
      Skills.IFRAMES.put(player.getUUID(), now + ticks + 4L);
      ClassKit.busy(player, ticks);
      ServerLevel world = ClassKit.world(player);
      world.sendParticles(Fx.of(Fx.GRAND_RUNE, Skill.LAST_DANCE.color & 0xFFFFFF), target.getX(), target.getY() + 0.06, target.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      Skills.sound(player, SoundEvents.TRIDENT_RIPTIDE_3.value(), 0.9F, 1.4F);
      Skills.sound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 1.6F);
      return true;
   }

   static float danceShare(float flow) {
      return ClassNumbers.DANCE_LEAST + (1.0F - ClassNumbers.DANCE_LEAST) * flow;
   }

   private static LivingEntity nearest(ServerPlayer player) {
      return ClassKit.around(player, player.position(), ClassNumbers.DANCE_RANGE).stream().filter(player::hasLineOfSight)
         .min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
   }

   /** One cut, from wherever the last one did not come from; the thirteenth ends it. */
   static void step(Dance dance, int number) {
      ServerPlayer player = dance.owner;
      if (!dance.target.isAlive() || dance.target.level() != player.level()) {
         LivingEntity next = nearest(player);
         if (next == null) {
            return;
         }
         dance.target = next;
      }
      LivingEntity target = dance.target;
      ServerLevel world = ClassKit.world(player);
      boolean last = number >= ClassNumbers.DANCE_CUTS;
      float damage = Jobs.power(player) * dance.share * (last ? ClassNumbers.danceLast(dance.level) : ClassNumbers.dance(dance.level));
      Vec3 at = ClassKit.middle(target);
      ClassKit.strike(player, target, damage, Skill.LAST_DANCE);
      Combat.addPosture(target, Combat.maxPosture(target) * (last ? 0.2F : 0.01F), player);
      if (last) {
         world.sendParticles(Fx.of(Fx.GRAND_PILLAR, Skill.LAST_DANCE.color & 0xFFFFFF), at.x, target.getY(), at.z, 1, 0.0, 0.0, 0.0, 0.0);
         Fx.slash(world, at.x, at.y, at.z, 6, 0.6, Skill.LAST_DANCE.color);
         Fx.ring(world, at.x, at.y, at.z, Skill.LAST_DANCE.color);
         Fx.shards(world, at.x, at.y, at.z, 70, 0.4, 0.65, Skill.LAST_DANCE.color);
         Fx.glyphs(world, at.x, at.y, at.z, 18, 0.8, 0.05, Skill.LAST_DANCE.color);
         ClassKit.play(world, at, SoundEvents.PLAYER_ATTACK_CRIT, 1.2F, 0.6F);
         ClassKit.play(world, at, SoundEvents.GLASS_BREAK, 1.0F, 0.8F);
         return;
      }
      // an afterimage crosses the target from a new side with every cut
      double angle = number * 2.4;
      Vec3 across = new Vec3(Math.cos(angle), 0.25 * Math.sin(number * 1.7), Math.sin(angle)).scale(1.4 + target.getBbWidth());
      for (double t = -1.0; t <= 1.0; t += 0.2) {
         Vec3 p = at.add(across.scale(t));
         Fx.motes(world, p.x, p.y, p.z, 1, 0.02, 0.0, Skill.LAST_DANCE.color);
      }
      Fx.slash(world, at.x, at.y, at.z, 2, 0.35, number % 2 == 0 ? Skill.LAST_DANCE.color : Skill.RIBBON_CUT.color);
      player.swing(number % 2 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, true);
      ClassKit.play(world, at, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 1.2F + number * 0.06F);
   }

   // ---------------------------------------------------------------- over time

   static void advance(long now) {
      for (Waltz waltz : List.copyOf(WALTZES.values())) {
         long age = now - waltz.began;
         if (age > (long)ClassNumbers.WALTZ_CUTS * ClassNumbers.WALTZ_EVERY || !waltz.owner.isAlive() || waltz.owner.isRemoved()) {
            WALTZES.remove(waltz.owner.getUUID());
            continue;
         }
         if (age > 0 && age % ClassNumbers.WALTZ_EVERY == 0) {
            whirl(waltz);
         }
         if (now % 2 == 0) {
            blades(waltz, now);
         }
      }
      for (Dance dance : List.copyOf(DANCES.values())) {
         long age = now - dance.began;
         // a breath before the last cut
         int end = (ClassNumbers.DANCE_CUTS + 1) * ClassNumbers.DANCE_EVERY;
         if (!dance.owner.isAlive() || dance.owner.isRemoved() || age > end) {
            DANCES.remove(dance.owner.getUUID());
         } else if (age == end) {
            DANCES.remove(dance.owner.getUUID());
            step(dance, ClassNumbers.DANCE_CUTS);
         } else if (age > 0 && age % ClassNumbers.DANCE_EVERY == 0 && age / ClassNumbers.DANCE_EVERY <= ClassNumbers.DANCE_CUTS) {
            step(dance, (int)(age / ClassNumbers.DANCE_EVERY) - 1);
         }
      }
      for (Map.Entry<UUID, long[]> stream : List.copyOf(STREAMS.entrySet())) {
         ServerPlayer player = Party.lookup.apply(stream.getKey());
         if (now >= stream.getValue()[0]) {
            STREAMS.remove(stream.getKey());
         } else if (player != null && now % 2 == 0) {
            Fx.motes(ClassKit.world(player), player.getX(), player.getY() + 0.7, player.getZ(), 1, 0.25, 0.0, Skill.SLIPSTREAM.color);
         }
      }
   }

   static void forget(UUID id) {
      SLIPPED.remove(id);
      STREAMS.remove(id);
      WALTZES.remove(id);
      DANCES.remove(id);
   }
}
