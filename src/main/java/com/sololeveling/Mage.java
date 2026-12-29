package com.sololeveling;

import com.sololeveling.Skills.Skill;
import com.sololeveling.Spells.Cast;
import com.sololeveling.Spells.Element;
import com.sololeveling.Spells.Spell;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * What only a Mage has: element marks, the Mana Shell, Overchannel, Ember Field and Last Word. The numbers are in
 * {@link MageNumbers}, which spell strikes is known from {@link Spells}.
 *
 * <p>Marks: a spell leaves its element on a creature; a spell of another element sets it off, and the pair decides what
 * happens. What a mark does is dealt a tick later and leaves no mark itself, so nothing chains.
 */
public final class Mage {
   /** The synced flag of a running Overchannel, and the game tick it ends. */
   private static final String OVER = "overchannel", OVER_UNTIL = "overchannel.until";

   // the Mage's own skills, as spells: what they are to marks and posture
   private static final Spell LANCE = own("arcane_lance", Element.ARCANE, 1);
   private static final Spell RIME = own("rimebind", Element.FROST, 1);
   private static final Spell EMBER = own("ember_field", Element.FIRE, MageNumbers.MARK_HITS);
   private static final Spell WORD = own("last_word", Element.OTHER, 1);
   /** What a mark deals when it is set off: no spell to the combo, and leaves no mark. */
   private static final Spell REACTION = new Spell("solo_leveling:mark", Element.OTHER, false, false, 0.0F, 0.0F, 0.0F, 1, 1, false, false);

   /** What two elements make of each other. */
   public enum Pair {
      /** Fire and frost: steam bursts over everything round the target. */
      BURST(0xFFC8A0),
      /** Frost and arcane: the frozen target cracks. */
      SHATTER(0xA8C8FF),
      /** Arcane and fire: the mark leaps to what is near. */
      WILDFIRE(0xFF7AD8),
      /** Lightning and frost: the charge runs on from one creature to the next. */
      CONDUCT(0xB8F4FF),
      /** Lightning and fire: the target is blown off its feet. */
      OVERLOAD(0xFFC24A),
      /** Lightning and arcane: part of the mana comes back. */
      SIPHON(0xC8B0FF);

      public final int color;

      Pair(int color) {
         this.color = color;
      }

      public String key() {
         return "mark.solo_leveling." + this.name().toLowerCase(java.util.Locale.ROOT);
      }

      /** What the two make, whichever came first; null for the same element twice or one that leaves no mark. */
      public static Pair of(Element a, Element b) {
         if (a == b || !a.marks() || !b.marks()) {
            return null;
         }
         boolean fire = a == Element.FIRE || b == Element.FIRE, frost = a == Element.FROST || b == Element.FROST;
         if (a == Element.LIGHTNING || b == Element.LIGHTNING) {
            return fire ? OVERLOAD : frost ? CONDUCT : SIPHON;
         }
         return fire && frost ? BURST : frost ? SHATTER : WILDFIRE;
      }
   }

   private record Mark(LivingEntity target, Element element, long until) {
   }

   /** A mark set off, dealt on the next tick: a blow inside a blow confuses the game's own damage. */
   private record Reaction(ServerPlayer owner, LivingEntity target, Vec3 at, Element mark, Pair pair, float amount, int mana) {
   }

   static final class Ember {
      final ServerPlayer owner;
      final Vec3 at;
      final long ends;
      final int level;
      final Cast cast;
      /** When it last set each creature's mark off. */
      final Map<UUID, Long> marks = new HashMap<>();

      Ember(ServerPlayer owner, Vec3 at, long ends, int level, Cast cast) {
         this.owner = owner;
         this.at = at;
         this.ends = ends;
         this.level = level;
         this.cast = cast;
      }
   }

   private record Word(ServerPlayer owner, LivingEntity target, float share, long lands, int level) {
   }

   private static final Map<UUID, Mark> MARKS = new HashMap<>();
   private static final List<Reaction> REACTIONS = new ArrayList<>();
   static final List<Ember> EMBERS = new ArrayList<>();
   private static final List<Word> WORDS = new ArrayList<>();
   private static final Map<UUID, Long> SHELL_SHOWN = new HashMap<>();

   private Mage() {
   }

   private static Spell own(String id, Element element, int hits) {
      return new Spell("solo_leveling:" + id, element, true, false, 0.0F, 20.0F, 0.0F, hits, 1, false, false);
   }

   static boolean is(Player player) {
      return Jobs.of(Sys.data(player)) == Jobs.Job.MAGE;
   }

   private static ServerLevel world(ServerPlayer player) {
      return (ServerLevel)player.level();
   }

   private static void play(ServerLevel world, Vec3 at, SoundEvent sound, float volume, float pitch) {
      world.playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
   }

   private static Vec3 middle(LivingEntity entity) {
      return entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
   }

   /** One of the Mage's skills strikes, as the spell it is. */
   private static void strike(ServerPlayer player, LivingEntity target, float amount, Skill skill, Spell spell, Cast cast) {
      target.invulnerableTime = 0;
      Spells.during(spell, cast, () -> Skills.hurt(player, target, amount, skill));
   }

   static void lance(ServerPlayer player, LivingEntity target, float amount, Cast cast) {
      strike(player, target, amount, Skill.ARCANE_LANCE, LANCE, cast);
   }

   static void rime(ServerPlayer player, LivingEntity target, float amount, Cast cast) {
      strike(player, target, amount, Skill.RIMEBIND, RIME, cast);
   }

   // ---------------------------------------------------------------- Overchannel

   /** Whether spells come at once now, half as strong again and at twice the mana. Known to the hunter's own client too. */
   public static boolean overchannelled(PlayerData data) {
      return data.num(OVER) == 1;
   }

   public static boolean overchannelled(LivingEntity caster) {
      return caster instanceof Player player && overchannelled(Sys.data(player));
   }

   /** The skills it makes stronger and dearer; Last Word is not one of them. */
   static boolean overchannels(Skill skill) {
      return skill == Skill.ARCANE_LANCE || skill == Skill.RIMEBIND || skill == Skill.EMBER_FIELD;
   }

   static boolean overchannel(ServerPlayer player, int level) {
      PlayerData data = Sys.data(player);
      data.num(OVER, 1);
      data.time(OVER_UNTIL, player.level().getGameTime() + MageNumbers.overchannelTicks(level));
      ServerLevel world = world(player);
      Fx.ring(world, player.getX(), player.getY() + 1.0, player.getZ(), Skill.OVERCHANNEL.color);
      Fx.shards(world, player.getX(), player.getY() + 1.0, player.getZ(), 34, 0.4, 0.28, Skill.OVERCHANNEL.color);
      Fx.motes(world, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.05, Skill.OVERCHANNEL.color);
      Skills.sound(player, SoundEvents.BEACON_POWER_SELECT, 1.0F, 1.5F);
      Skills.sound(player, SoundEvents.EVOKER_PREPARE_ATTACK, 0.8F, 1.4F);
      return true;
   }

   static void endOverchannel(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (overchannelled(data)) {
         data.num(OVER, 0);
         player.syncData(SoloLeveling.DATA);
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || !overchannelled(Sys.data(player))) {
         return;
      }
      long now = player.level().getGameTime();
      if (now >= Sys.data(player).time(OVER_UNTIL) || !is(player) || Support.is(Sys.data(player)) || !player.isAlive()) {
         endOverchannel(player);
         Skills.sound(player, SoundEvents.BEACON_DEACTIVATE, 0.7F, 1.6F);
      } else if (now % 3 == 0) {
         // two threads of light turning round the caster
         for (int i = 0; i < 2; i++) {
            double angle = now * 0.35 + i * Math.PI;
            Fx.motes(world(player), player.getX() + Math.cos(angle) * 0.8, player.getY() + 0.3 + (now % 30) / 18.0, player.getZ() + Math.sin(angle) * 0.8, 1, 0.0, 0.0,
               Skill.OVERCHANNEL.color);
         }
         if (now % 12 == 0) {
            Fx.glyphs(world(player), player.getX(), player.getY() + 0.4, player.getZ(), 2, 0.5, 0.02, Skill.OVERCHANNEL.color);
         }
      }
   }

   // ---------------------------------------------------------------- Mana Shell

   public static boolean shell(PlayerData data) {
      return Jobs.of(data) == Jobs.Job.MAGE && data.level >= MageNumbers.SHELL_LEVEL;
   }

   /** How much of a blow this much mana takes. */
   static float shellTakes(float blow, float mana) {
      return Math.min(blow * MageNumbers.SHELL_SHARE, Math.max(0.0F, mana) / MageNumbers.SHELL_MANA);
   }

   /** After armour and everything else, so mana pays for what would have been health. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onBlow(LivingDamageEvent.Pre event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      PlayerData data = Sys.data(player);
      float taken = shell(data) ? shellTakes(event.getNewDamage(), data.mana) : 0.0F;
      if (taken <= 0.0F) {
         return;
      }
      event.setNewDamage(event.getNewDamage() - taken);
      data.mana = Math.max(0.0F, data.mana - taken * MageNumbers.SHELL_MANA);
      player.syncData(SoloLeveling.DATA);
      long now = player.level().getGameTime();
      if (now - SHELL_SHOWN.getOrDefault(player.getUUID(), -100L) >= 10L) {
         SHELL_SHOWN.put(player.getUUID(), now);
         Vec3 at = middle(player);
         if (event.getSource().getSourcePosition() instanceof Vec3 from && from.distanceToSqr(at) > 0.01) {
            at = at.add(from.subtract(at).normalize().scale(0.7));
         }
         Fx.ring(world(player), at.x, at.y, at.z, SHELL_COLOR);
         Fx.shards(world(player), at.x, at.y, at.z, 10, 0.25, 0.12, SHELL_COLOR);
         Skills.sound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.7F, 1.5F);
      }
   }

   public static final int SHELL_COLOR = 0x7FA8FF;

   // ---------------------------------------------------------------- marks

   /** The element a creature is marked with, or null. */
   static Element marked(LivingEntity target) {
      Mark mark = MARKS.get(target.getUUID());
      return mark == null || target.level().getGameTime() >= mark.until ? null : mark.element;
   }

   static void mark(LivingEntity target, Element element) {
      MARKS.put(target.getUUID(), new Mark(target, element, target.level().getGameTime() + MageNumbers.MARK_TICKS));
   }

   /** A Mage's spell has landed: it sets another element's mark off, or leaves its own. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onLanded(LivingDamageEvent.Post event) {
      Spells.Strike strike = Spells.now();
      LivingEntity target = event.getEntity();
      if (strike == null || strike.spell() == null || !strike.spell().active() || !strike.spell().element().marks() || event.getNewDamage() <= 0.0F
         || target instanceof Player || !(event.getSource().getEntity() instanceof ServerPlayer player) || !is(player) || Support.is(Sys.data(player))) {
         return;
      }
      landed(player, target, strike.spell(), strike.cast(), event.getNewDamage());
   }

   static void landed(ServerPlayer player, LivingEntity target, Spell spell, Cast cast, float damage) {
      long now = target.level().getGameTime();
      Long last = cast.marks.get(target.getUUID());
      // Ember Field burns on and may set off a mark now and then; any other spell one mark on a creature a cast
      boolean ember = spell == EMBER;
      if (last != null && (!ember || now - last < MageNumbers.EMBER_MARK_GAP)) {
         return;
      }
      Pair pair = marked(target) == null ? null : Pair.of(marked(target), spell.element());
      if (pair != null) {
         Element old = marked(target);
         MARKS.remove(target.getUUID());
         cast.marks.put(target.getUUID(), now);
         REACTIONS.add(new Reaction(player, target, middle(target), old, pair, damage * Math.clamp(spell.hits(), 1, MageNumbers.MARK_HITS),
            Spells.mana(Sys.data(player), spell)));
      } else if (!ember && target.isAlive()) {
         mark(target, spell.element());
      }
   }

   private static void deal(ServerPlayer owner, LivingEntity target, float amount, int colour) {
      if (target.isAlive() && amount > 0.0F) {
         target.invulnerableTime = 0;
         Spells.during(REACTION, new Cast(target.level().getGameTime()), () -> MoreSkills.settle(owner, target, amount, colour));
      }
   }

   private static List<LivingEntity> near(ServerPlayer owner, Vec3 at, double radius, LivingEntity but) {
      List<LivingEntity> found = MoreSkills.foes(owner, new AABB(at, at).inflate(radius));
      found.removeIf(e -> e == but || middle(e).distanceTo(at) > radius + e.getBbWidth() * 0.5 || !hostile(owner, e));
      found.sort(java.util.Comparator.comparingDouble(e -> middle(e).distanceToSqr(at)));
      return found;
   }

   /** What a mark may reach without being aimed at: monsters, and whatever has picked a fight. Not a villager or a cow standing by. */
   private static boolean hostile(ServerPlayer owner, LivingEntity entity) {
      return entity instanceof net.minecraft.world.entity.monster.Enemy
         || entity instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == owner || Events.category(entity) == Events.Category.BOSS;
   }

   private static void react(Reaction r) {
      ServerLevel world = world(r.owner);
      if (r.target.level() != world) {
         return;
      }
      Vec3 at = r.at;
      int colour = r.pair.color;
      Fx.ring(world, at.x, at.y, at.z, colour);
      switch (r.pair) {
         case BURST -> {
            deal(r.owner, r.target, r.amount * MageNumbers.BURST_SHARE, colour);
            for (LivingEntity other : near(r.owner, at, MageNumbers.BURST_RADIUS, r.target)) {
               deal(r.owner, other, r.amount * MageNumbers.BURST_SHARE, colour);
            }
            double spread = MageNumbers.BURST_RADIUS * 0.35;
            world.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 36, spread, 0.5, spread, 0.06);
            world.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 24, spread, 0.6, spread, 0.08);
            Fx.shards(world, at.x, at.y, at.z, 26, 0.5, 0.42, Element.FIRE.color);
            play(world, at, SoundEvents.FIRE_EXTINGUISH, 0.9F, 0.8F);
            play(world, at, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 0.9F, 0.9F);
         }
         case SHATTER -> {
            deal(r.owner, r.target, r.amount * MageNumbers.SHATTER_SHARE, colour);
            Fx.shards(world, at.x, at.y, at.z, 44, 0.3, 0.5, Element.FROST.color);
            Fx.shards(world, at.x, at.y, at.z, 16, 0.2, 0.3, Element.ARCANE.color);
            play(world, at, SoundEvents.GLASS_BREAK, 1.0F, 0.7F);
            play(world, at, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.0F, 0.8F);
         }
         case WILDFIRE -> {
            deal(r.owner, r.target, r.amount * MageNumbers.SPREAD_SHARE, colour);
            List<LivingEntity> around = near(r.owner, at, MageNumbers.SPREAD_RADIUS, r.target);
            for (LivingEntity other : around.subList(0, Math.min(around.size(), MageNumbers.SPREAD_MOST))) {
               mark(other, r.mark);
               thread(world, at, middle(other), r.mark.color, 0.35);
               Fx.ring(world, middle(other).x, middle(other).y, middle(other).z, r.mark.color);
            }
            Fx.motes(world, at.x, at.y, at.z, 26, 0.4, 0.12, colour);
            play(world, at, SoundEvents.FIRECHARGE_USE, 0.8F, 1.3F);
         }
         case CONDUCT -> {
            deal(r.owner, r.target, r.amount * MageNumbers.CONDUCT_SHARE, colour);
            List<LivingEntity> struck = new ArrayList<>(List.of(r.target));
            Vec3 from = at;
            for (int i = 0; i < MageNumbers.CONDUCT_LEAPS; i++) {
               LivingEntity next = near(r.owner, from, MageNumbers.CONDUCT_RADIUS, r.target).stream().filter(e -> !struck.contains(e)).findFirst().orElse(null);
               if (next == null) {
                  break;
               }
               struck.add(next);
               bolt(world, from, middle(next));
               from = middle(next);
               deal(r.owner, next, r.amount * MageNumbers.CONDUCT_SHARE, colour);
            }
            world.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 20, 0.3, 0.5, 0.3, 0.4);
            play(world, at, SoundEvents.TRIDENT_THUNDER.value(), 0.35F, 1.8F);
         }
         case OVERLOAD -> {
            deal(r.owner, r.target, r.amount * MageNumbers.OVERLOAD_SHARE, colour);
            if (r.target.isAlive() && Events.category(r.target) != Events.Category.BOSS) {
               Vec3 away = r.target.position().subtract(r.owner.position()).multiply(1.0, 0.0, 1.0);
               away = away.lengthSqr() < 1.0E-4 ? Vec3.ZERO : away.normalize();
               r.target.push(away.x * 0.7, 0.55, away.z * 0.7);
               r.target.hurtMarked = true;
            }
            world.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 2, 0.2, 0.2, 0.2, 0.0);
            world.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 24, 0.2, 0.2, 0.2, 0.6);
            Fx.shards(world, at.x, at.y, at.z, 28, 0.25, 0.5, colour);
            play(world, at, SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 1.5F);
         }
         case SIPHON -> {
            deal(r.owner, r.target, r.amount * MageNumbers.SIPHON_SHARE, colour);
            PlayerData data = Sys.data(r.owner);
            data.mana = Math.min(Sys.maxMana(data), data.mana + r.mana * MageNumbers.SIPHON_MANA);
            r.owner.syncData(SoloLeveling.DATA);
            thread(world, at, middle(r.owner), colour, 0.3);
            Fx.motes(world, r.owner.getX(), r.owner.getY() + 1.0, r.owner.getZ(), 14, 0.4, 0.05, colour);
            play(world, at, SoundEvents.ILLUSIONER_CAST_SPELL, 0.8F, 1.7F);
         }
      }
   }

   /** A line of light from one point to another. */
   static void thread(ServerLevel world, Vec3 from, Vec3 to, int colour, double step) {
      double length = from.distanceTo(to);
      for (double d = 0.0; d <= length; d += step) {
         Vec3 p = from.lerp(to, length < 0.01 ? 0.0 : d / length);
         Fx.motes(world, p.x, p.y + Math.sin(d / Math.max(0.01, length) * Math.PI) * 0.5, p.z, 1, 0.02, 0.0, colour);
      }
   }

   /** A jagged leap of lightning. */
   private static void bolt(ServerLevel world, Vec3 from, Vec3 to) {
      int joints = Math.max(2, (int)(from.distanceTo(to) / 0.9));
      Vec3 last = from;
      for (int i = 1; i <= joints; i++) {
         Vec3 next = from.lerp(to, i / (double)joints);
         if (i < joints) {
            next = next.add((world.random.nextDouble() - 0.5) * 0.7, (world.random.nextDouble() - 0.5) * 0.7, (world.random.nextDouble() - 0.5) * 0.7);
         }
         for (double t = 0.0; t < 1.0; t += 0.2) {
            Vec3 p = last.lerp(next, t);
            Fx.shards(world, p.x, p.y, p.z, 1, 0.0, 0.0, Element.LIGHTNING.color);
         }
         world.sendParticles(ParticleTypes.ELECTRIC_SPARK, next.x, next.y, next.z, 2, 0.05, 0.05, 0.05, 0.1);
         last = next;
      }
   }

   // ---------------------------------------------------------------- Ember Field

   /** Under the creature in the crosshair, or where the look meets the ground. */
   static boolean emberField(ServerPlayer player, int level) {
      LivingEntity target = MoreSkills.crosshair(player, MageNumbers.EMBER_RANGE);
      Vec3 at = target != null ? target.position() : MoreSkills.blockInSight(player, MageNumbers.EMBER_RANGE);
      if (at == null) {
         return false;
      }
      long now = player.level().getGameTime();
      EMBERS.add(new Ember(player, at, now + MageNumbers.EMBER_TICKS, level, new Cast(now)));
      ServerLevel world = world(player);
      world.sendParticles(Fx.of(Fx.GRAND_RUNE, Skill.EMBER_FIELD.color & 0xFFFFFF), at.x, at.y + 0.08, at.z, 1, 0.0, 0.0, 0.0, 0.0);
      Fx.ring(world, at.x, at.y + 0.4, at.z, Skill.EMBER_FIELD.color);
      Fx.shards(world, at.x, at.y + 0.3, at.z, 30, MageNumbers.EMBER_RADIUS * 0.3, 0.3, Skill.EMBER_FIELD.color);
      play(world, at, SoundEvents.BLAZE_SHOOT, 1.0F, 0.6F);
      play(world, at, SoundEvents.FIRECHARGE_USE, 1.0F, 0.7F);
      return true;
   }

   /** The ground bites once. Returns how many it hit. */
   static int burn(Ember ember) {
      float damage = MageNumbers.ember(intelligence(ember.owner), ember.level, StaffPower.of(ember.owner));
      double radius = MageNumbers.EMBER_RADIUS;
      int hit = 0;
      for (LivingEntity target : MoreSkills.foes(ember.owner, new AABB(ember.at, ember.at).inflate(radius, 2.0, radius))) {
         if (target.position().subtract(ember.at).horizontalDistance() <= radius + target.getBbWidth() * 0.5) {
            strike(ember.owner, target, damage, Skill.EMBER_FIELD, EMBER, ember.cast);
            target.igniteForSeconds(2.0F);
            hit++;
         }
      }
      return hit;
   }

   private static void glow(Ember ember, long now) {
      ServerLevel world = world(ember.owner);
      double radius = MageNumbers.EMBER_RADIUS;
      for (int i = 0; i < 10; i++) {
         double angle = Math.PI * 2.0 * i / 10.0 + now * 0.05;
         world.sendParticles(ParticleTypes.FLAME, ember.at.x + Math.cos(angle) * radius, ember.at.y + 0.1, ember.at.z + Math.sin(angle) * radius, 1, 0.05, 0.02, 0.05, 0.005);
      }
      for (int i = 0; i < 5; i++) {
         double angle = world.random.nextDouble() * Math.PI * 2.0, d = Math.sqrt(world.random.nextDouble()) * radius;
         double x = ember.at.x + Math.cos(angle) * d, z = ember.at.z + Math.sin(angle) * d;
         world.sendParticles(ParticleTypes.FLAME, x, ember.at.y + 0.1, z, 0, 0.0, 1.0, 0.0, 0.05 + world.random.nextDouble() * 0.06);
         Fx.motes(world, x, ember.at.y + 0.2, z, 1, 0.1, 0.02, Skill.EMBER_FIELD.color);
      }
      if (now % 20 == 0) {
         world.sendParticles(ParticleTypes.LAVA, ember.at.x, ember.at.y + 0.2, ember.at.z, 3, radius * 0.4, 0.0, radius * 0.4, 0.0);
         world.sendParticles(Fx.of(Fx.RUNE, Skill.EMBER_FIELD.color & 0xFFFFFF), ember.at.x, ember.at.y + 0.07, ember.at.z, 1, 0.0, 0.0, 0.0, 0.0);
         play(world, ember.at, SoundEvents.CAMPFIRE_CRACKLE, 1.2F, 0.8F);
      }
   }

   // ---------------------------------------------------------------- Last Word

   private static int intelligence(ServerPlayer player) {
      return (int)Stat.counted(Sys.data(player).rank(Stat.INTELLIGENCE));
   }

   /** Whether there is mana enough for it to be worth a word. */
   public static boolean canSpeak(PlayerData data) {
      return data.mana >= Sys.maxMana(data) * MageNumbers.WORD_LEAST;
   }

   /** All the mana there is, on the creature in the crosshair. */
   static boolean lastWord(ServerPlayer player, int level) {
      PlayerData data = Sys.data(player);
      LivingEntity target = MoreSkills.crosshair(player, MageNumbers.WORD_RANGE);
      if (target == null || !canSpeak(data)) {
         Sys.overlay(player, Component.translatable(target == null ? "skill.solo_leveling.last_word.need" : "skill.solo_leveling.last_word.mana"));
         return false;
      }
      float share = Math.clamp(data.mana / Sys.maxMana(data), 0.0F, 1.0F);
      data.mana = 0.0F;
      WORDS.add(new Word(player, target, share, player.level().getGameTime() + MageNumbers.WORD_DELAY, level));
      ServerLevel world = world(player);
      thread(world, middle(player), middle(target), Skill.LAST_WORD.color, 0.35);
      world.sendParticles(Fx.of(Fx.GRAND_RUNE, Skill.LAST_WORD.color & 0xFFFFFF), target.getX(), target.getY() + 0.06, target.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      Skills.sound(player, SoundEvents.WARDEN_SONIC_CHARGE, 1.0F, 1.5F);
      play(world, target.position(), SoundEvents.BELL_RESONATE, 1.2F, 0.6F);
      return true;
   }

   /** Light gathers on the target while the word is spoken. */
   private static void gather(Word word, long now) {
      ServerLevel world = world(word.owner);
      Vec3 at = middle(word.target);
      double radius = 0.4 + (word.lands - now) * 0.16;
      for (int i = 0; i < 8; i++) {
         double angle = Math.PI * 2.0 * i / 8.0 + now * 0.3;
         Fx.motes(world, at.x + Math.cos(angle) * radius, at.y + Math.sin(now * 0.5 + i) * 0.4, at.z + Math.sin(angle) * radius, 1, 0.0, 0.0, Skill.LAST_WORD.color);
      }
      Fx.glyphs(world, at.x, at.y + word.target.getBbHeight() * 0.5 + 0.3, at.z, 1, 0.3, 0.0, Skill.LAST_WORD.color);
   }

   private static void speak(Word word) {
      if (!word.target.isAlive() || word.target.level() != word.owner.level() || word.owner.isRemoved()) {
         return;
      }
      ServerLevel world = world(word.owner);
      Vec3 at = middle(word.target);
      strike(word.owner, word.target, wordDamage(word.owner, word.level) * word.share, Skill.LAST_WORD, WORD, new Cast(world.getGameTime()));
      int colour = Skill.LAST_WORD.color & 0xFFFFFF;
      world.sendParticles(Fx.of(Fx.GRAND_PILLAR, colour), at.x, word.target.getY(), at.z, 1, 0.0, 0.0, 0.0, 0.0);
      world.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
      for (double y = 0.2; y < 2.4; y += 0.8) {
         Fx.ring(world, at.x, word.target.getY() + y, at.z, colour);
      }
      Fx.shards(world, at.x, at.y, at.z, 60, 0.5, 0.6, colour);
      Fx.glyphs(world, at.x, at.y, at.z, 24, 0.9, 0.05, colour);
      play(world, at, SoundEvents.WARDEN_SONIC_BOOM, 1.2F, 1.2F);
      play(world, at, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0F, 0.7F);
   }

   static float wordDamage(ServerPlayer player, int level) {
      return MageNumbers.lastWord(intelligence(player), level, StaffPower.of(player));
   }

   // ---------------------------------------------------------------- what runs over time

   static void advance(long now) {
      for (Reaction reaction : List.copyOf(REACTIONS)) {
         react(reaction);
      }
      REACTIONS.clear();
      for (Iterator<Ember> it = EMBERS.iterator(); it.hasNext();) {
         Ember ember = it.next();
         long left = ember.ends - now;
         if (left < 0L || !ember.owner.isAlive() || ember.owner.isRemoved()) {
            it.remove();
            continue;
         }
         // 16 bites in 8 seconds: the first half a second in, the last as it dies
         if (left % MageNumbers.EMBER_EVERY == 0L && left < MageNumbers.EMBER_TICKS) {
            burn(ember);
         }
         if (now % 2 == 0) {
            glow(ember, now);
         }
      }
      for (Word word : List.copyOf(WORDS)) {
         if (now >= word.lands) {
            WORDS.remove(word);
            speak(word);
         } else {
            gather(word, now);
         }
      }
      for (Iterator<Mark> it = MARKS.values().iterator(); it.hasNext();) {
         Mark mark = it.next();
         LivingEntity target = mark.target;
         if (!target.isAlive() || target.isRemoved() || !(target.level() instanceof ServerLevel world) || world.getGameTime() >= mark.until) {
            it.remove();
         } else if (now % 4 == 0) {
            // the mark turns over the creature's head, in its element's colour
            double angle = now * 0.18, r = 0.28 + target.getBbWidth() * 0.25, y = target.getY() + target.getBbHeight() + 0.35;
            for (int i = 0; i < 3; i++) {
               double a = angle + i * Math.PI * 2.0 / 3.0;
               Fx.motes(world, target.getX() + Math.cos(a) * r, y, target.getZ() + Math.sin(a) * r, 1, 0.0, 0.0, mark.element.color);
            }
            if (now % 20 == 0) {
               Fx.glyphs(world, target.getX(), y, target.getZ(), 1, 0.0, 0.0, mark.element.color);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (!REACTIONS.isEmpty() || !EMBERS.isEmpty() || !WORDS.isEmpty() || !MARKS.isEmpty()) {
         advance(event.getServer().overworld().getGameTime());
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      UUID id = event.getEntity().getUUID();
      SHELL_SHOWN.remove(id);
      REACTIONS.removeIf(r -> r.owner.getUUID().equals(id));
      EMBERS.removeIf(e -> e.owner.getUUID().equals(id));
      WORDS.removeIf(w -> w.owner.getUUID().equals(id));
   }

   /** Clears every mark and field (tests). */
   static void reset() {
      MARKS.clear();
      REACTIONS.clear();
      EMBERS.clear();
      WORDS.clear();
   }
}
