package com.sololeveling;

import com.sololeveling.Skills.Skill;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Support Mage (owner, 2026-12-26: "let's have an attack mage and support mage that can give buffs and shield and
 * healing"). A Mage walks one of two paths, chosen on the Job page and changed any time outside a fight. This class holds the
 * path, the support's six skills, what its healing spells do, shields and hymns. Every number is in {@link MageNumbers}.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class Support {
   private static final String PATH = "mage.path", HYMN = "mage.hymn", REFUSED = "mage.path.refused";
   /** For the client: which hymns are on a hunter (bit 1 might, 2 guard, 4 haste), and until when no blow can fell them. */
   private static final String HYMNS_ON = "hymn.on", UNBROKEN_UNTIL = "unbroken.until";
   private static final ResourceLocation SHIELD_ID = id("support_shield"), HASTE_ID = id("hymn_haste");
   private static final List<String> HASTES = List.of("minecraft:generic.attack_speed", "spell_power:haste", "ranged_weapon:haste");

   /** What a hymn gives. One a support at a time; two of the same kind do not add up. */
   public enum Hymn {
      MIGHT(0xFFFF9A5A), GUARD(0xFF7FC4FF), HASTE(0xFFFFE066);

      public final int color;

      Hymn(int color) {
         this.color = color;
      }

      public String key() {
         return "hymn.solo_leveling." + this.name().toLowerCase(java.util.Locale.ROOT);
      }
   }

   /** A shield of ours on a hunter. {@code total} is all the absorption they had when it came: a blow eats ours first. */
   private static final class Shield {
      final ServerPlayer on;
      float size, total;
      long until;

      Shield(ServerPlayer on) {
         this.on = on;
      }

      float left() {
         return Math.clamp(this.size - Math.max(0.0F, this.total - this.on.getAbsorptionAmount()), 0.0F, this.size);
      }
   }

   private static final Map<UUID, Shield> SHIELDS = new HashMap<>();
   /** How strong each hymn is on a hunter now, by its place in {@link Hymn}. */
   private static final Map<UUID, float[]> BLESSED = new HashMap<>();
   private static final Map<UUID, Long> UNBROKEN = new HashMap<>();
   /** When each hunter last struck or was struck. */
   private static final Map<UUID, Long> FOUGHT = new HashMap<>();
   private static final Map<UUID, Long> TAUGHT = new HashMap<>();

   private Support() {
   }

   private static ResourceLocation id(String name) {
      return ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, name);
   }

   private static ServerLevel world(ServerPlayer player) {
      return (ServerLevel)player.level();
   }

   // ---------------------------------------------------------------- the path

   /** Whether this hunter is a Mage on the support's path. */
   public static boolean is(PlayerData data) {
      return Jobs.of(data) == Jobs.Job.MAGE && data.num(PATH) == 1;
   }

   /** The path a Mage's skill belongs to: 0 the attacker's, 1 the support's, -1 both or not a Mage's own. */
   public static int pathOf(Skill skill) {
      return switch (skill) {
         case OVERCHANNEL, EMBER_FIELD, LAST_WORD -> 0;
         case MENDING_LIGHT, WARDING_SHELL, BATTLE_HYMN, CLEAR_WATERS, AUREOLE, NONE_SHALL_FALL -> 1;
         default -> -1;
      };
   }

   /** Whether the hunter's path lets them use this skill. */
   static boolean open(PlayerData data, Skill skill) {
      int path = pathOf(skill);
      return path < 0 || path == (is(data) ? 1 : 0);
   }

   static boolean fighting(ServerPlayer player) {
      Long last = FOUGHT.get(player.getUUID());
      return last != null && player.level().getGameTime() - last < MageNumbers.PATH_CALM;
   }

   static void fought(ServerPlayer player) {
      FOUGHT.put(player.getUUID(), player.level().getGameTime());
   }

   /** Whether a change of path was refused in the last seconds because of a fight (the Job page says so). */
   public static boolean refused(PlayerData data, long time) {
      return data.extra.contains(REFUSED) && time - data.time(REFUSED) < 60L;
   }

   /** Changes a Mage's path. Each path keeps its own skill slots. False during a fight, or if it is theirs already. */
   public static boolean choose(ServerPlayer player, int path) {
      PlayerData data = Sys.data(player);
      int old = data.num(PATH);
      if (Jobs.of(data) != Jobs.Job.MAGE || path < 0 || path > 1 || path == old) {
         return false;
      }
      if (fighting(player)) {
         data.time(REFUSED, player.level().getGameTime());
         player.syncData(SoloLeveling.DATA);
         Skills.sound(player, SoundEvents.NOTE_BLOCK_BASS.value(), 0.7F, 0.6F);
         return false;
      }
      Mage.endOverchannel(player);
      Skill[] all = Skill.values();
      int[] now = new int[Skills.SLOTS];
      for (int i = 0; i < Skills.SLOTS; i++) {
         now[i] = data.num("slot." + i);
         data.num(PATH + old + ".slot." + i, now[i]);
      }
      data.num(PATH + old + ".kept", 1);
      data.num(PATH, path);
      data.extra.remove(REFUSED);
      if (data.num(PATH + path + ".kept") == 1) {
         Set<Integer> placed = new HashSet<>();
         for (int i = 0; i < Skills.SLOTS; i++) {
            int kept = data.num(PATH + path + ".slot." + i);
            boolean good = kept > 0 && kept <= all.length && Skills.unlocked(data, all[kept - 1]) && placed.add(kept);
            data.num("slot." + i, good ? kept : 0);
         }
         // what was learned or placed since goes where there is room
         for (int skill : now) {
            if (skill > 0 && skill <= all.length && Skills.unlocked(data, all[skill - 1]) && !placed.contains(skill)) {
               for (int i = 0; i < Skills.SLOTS; i++) {
                  if (data.num("slot." + i) == 0) {
                     data.num("slot." + i, skill);
                     placed.add(skill);
                     break;
                  }
               }
            }
         }
      }
      Skills.fillSlots(player, data.level, true);
      player.syncData(SoloLeveling.DATA);
      Fx.ascend(player, (path == 1 ? Skill.MENDING_LIGHT.color : Jobs.Job.MAGE.color) & 0xFFFFFF, Fx.Rise.LEVEL);
      Sys.overlay(player, Component.translatable("path.solo_leveling.now", Component.translatable(pathKey(path))));
      return true;
   }

   public static String pathKey(int path) {
      return "path.solo_leveling." + (path == 1 ? "support" : "attack");
   }

   // ---------------------------------------------------------------- who is helped

   /** The hunter and every member of the party close by. The hunter comes last, so a friend is picked first when all are well. */
   static List<ServerPlayer> party(ServerPlayer player, double range) {
      List<ServerPlayer> all = new ArrayList<>();
      Party.Group group = Party.of(player);
      if (group != null) {
         for (UUID id : group.members) {
            ServerPlayer member = id.equals(player.getUUID()) ? null : Party.lookup.apply(id);
            if (member != null && member.isAlive() && !member.isSpectator() && member.level() == player.level() && member.distanceTo(player) <= range) {
               all.add(member);
            }
         }
      }
      all.add(player);
      return all;
   }

   /** Who a skill for one hunter goes to: themselves when sneaking, else whom they look at, else the most hurt of the party in sight. */
   static ServerPlayer whom(ServerPlayer player) {
      if (player.isShiftKeyDown()) {
         return player;
      }
      List<ServerPlayer> party = party(player, MageNumbers.HELP_RANGE);
      Set<ServerPlayer> seen = new java.util.LinkedHashSet<>(party);
      for (ServerPlayer other : java.util.List.copyOf(world(player).players())) {
         if (other.isAlive() && !other.isSpectator() && other.distanceTo(player) <= MageNumbers.HELP_RANGE) {
            seen.add(other);
         }
      }
      seen.removeIf(other -> other != player && !player.hasLineOfSight(other));
      Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
      ServerPlayer aimed = null;
      double best = MageNumbers.HELP_AIM;
      for (ServerPlayer other : seen) {
         // from the feet to the face: close by, looking somebody in the eye is far from their middle
         for (int part = 0; other != player && part <= 4; part++) {
            Vec3 to = other.position().add(0.0, other.getBbHeight() * (0.1 + 0.2 * part), 0.0).subtract(eye);
            double close = to.lengthSqr() < 0.25 ? 1.0 : to.normalize().dot(look);
            if (close > best) {
               best = close;
               aimed = other;
            }
         }
      }
      if (aimed != null) {
         return aimed;
      }
      ServerPlayer worst = player;
      float least = Float.MAX_VALUE;
      for (ServerPlayer member : party) {
         float share = member.getHealth() / member.getMaxHealth();
         if (seen.contains(member) && share < least) {
            least = share;
            worst = member;
         }
      }
      return worst;
   }

   // ---------------------------------------------------------------- healing

   /** What the healer's staff, runes and Intelligence make of a heal: 1 at {@link MageNumbers#HEAL_POWER}. */
   static float strength(float power) {
      return Math.clamp(0.5F + 0.5F * power / MageNumbers.HEAL_POWER, 0.5F, MageNumbers.HEAL_MOST);
   }

   /** What a spell that heals gives this hunter from this Mage; {@code amount} is what the spell itself says. */
   static float spellHeal(ServerPlayer healer, ServerPlayer target, String spell, float amount, float coefficient) {
      if (!is(Sys.data(healer))) {
         return amount * MageNumbers.ATTACK_HEALS;
      }
      float share = MageNumbers.HEAL_SHARE.getOrDefault(spell, Math.clamp(coefficient * 0.3F, 0.03F, 0.35F));
      float healed = Math.max(amount, target.getMaxHealth() * share * strength(coefficient <= 0.0F ? 0.0F : amount / coefficient));
      return target == healer ? healed * MageNumbers.HEAL_SELF : healed;
   }

   /** Heals, and turns part of what was too much into a small shield. Returns the health given back. */
   static float mend(ServerPlayer healer, ServerPlayer target, float amount, Consumer<Float> heal) {
      float before = target.getHealth();
      float missing = target.getMaxHealth() - before;
      heal.accept(amount);
      float healed = Math.max(0.0F, target.getHealth() - before);
      float over = (amount - missing) * MageNumbers.OVERHEAL;
      if (over >= 1.0F) {
         shield(target, Math.min(over, target.getMaxHealth() * MageNumbers.OVERHEAL_MOST), MageNumbers.OVERHEAL_TICKS);
      }
      if (healed > 0.0F) {
         learn(healer, healed);
      }
      return healed;
   }

   /** Healing and shielding teach the staff as a spell's blow does, once a tick however many it reaches. The level's XP comes with the party's kills. */
   private static void learn(ServerPlayer healer, float worth) {
      long now = healer.level().getGameTime();
      Long last = TAUGHT.put(healer.getUUID(), now);
      if ((last == null || last != now) && Mastery.of(healer.getMainHandItem()) == Mastery.Weapon.STAFF) {
         Mastery.train(healer, Mastery.Weapon.STAFF, worth * MageNumbers.HEAL_TEACHES);
         healer.syncData(SoloLeveling.DATA);
      }
   }

   private static float own(ServerPlayer player, ServerPlayer target, float share) {
      return target.getMaxHealth() * share * strength(StaffPower.of(player)) * (target == player ? MageNumbers.HEAL_SELF : 1.0F);
   }

   // ---------------------------------------------------------------- shields

   /** What is left of our shield on a hunter. */
   static float shielded(ServerPlayer player) {
      Shield shield = SHIELDS.get(player.getUUID());
      return shield == null ? 0.0F : shield.left();
   }

   /** A shield over the hunter's health. Shields do not add up: the bigger one stands. */
   static boolean shield(ServerPlayer target, float amount, int ticks) {
      Shield shield = SHIELDS.computeIfAbsent(target.getUUID(), u -> new Shield(target));
      float left = shield.left();
      if (amount < left) {
         return false;
      }
      AttributeInstance room = target.getAttribute(Attributes.MAX_ABSORPTION);
      if (room == null) {
         return false;
      }
      float others = target.getAbsorptionAmount() - left;
      room.addOrUpdateTransientModifier(new AttributeModifier(SHIELD_ID, amount, AttributeModifier.Operation.ADD_VALUE));
      target.setAbsorptionAmount(others + amount);
      shield.size = amount;
      shield.total = target.getAbsorptionAmount();
      shield.until = target.level().getGameTime() + ticks;
      return true;
   }

   private static void unshield(ServerPlayer player) {
      Shield shield = SHIELDS.remove(player.getUUID());
      if (shield == null) {
         return;
      }
      float others = Math.max(0.0F, player.getAbsorptionAmount() - shield.left());
      AttributeInstance room = player.getAttribute(Attributes.MAX_ABSORPTION);
      if (room != null) {
         room.removeModifier(SHIELD_ID);
      }
      player.setAbsorptionAmount(others);
   }

   // ---------------------------------------------------------------- the skills

   static boolean cast(ServerPlayer player, PlayerData data, Skill skill, int level) {
      return switch (skill) {
         case MENDING_LIGHT -> mending(player, level);
         case WARDING_SHELL -> warding(player, level);
         case BATTLE_HYMN -> hymn(player, data);
         case CLEAR_WATERS -> clear(player, level);
         case AUREOLE -> aureole(player, level);
         case NONE_SHALL_FALL -> unbroken(player, level);
         default -> false;
      };
   }

   private static void reach(ServerPlayer from, ServerPlayer to, int colour) {
      if (from != to) {
         Mage.thread(world(from), from.position().add(0.0, 1.2, 0.0), to.position().add(0.0, 1.0, 0.0), colour, 0.3);
      }
   }

   /** Light that climbs round a hunter in two turning threads. */
   private static void climb(ServerPlayer on, int colour) {
      for (int i = 0; i < 28; i++) {
         double angle = i * 0.45 + (i % 2) * Math.PI;
         Fx.motes(world(on), on.getX() + Math.cos(angle) * 0.65, on.getY() + i * 0.08, on.getZ() + Math.sin(angle) * 0.65, 1, 0.0, 0.0, colour);
      }
      Fx.ring(world(on), on.getX(), on.getY() + 0.2, on.getZ(), colour);
      Fx.glyphs(world(on), on.getX(), on.getY() + 0.6, on.getZ(), 6, 0.45, 0.03, colour);
   }

   /** A globe of light closes round a hunter. */
   private static void globe(ServerPlayer on, int colour) {
      double middle = on.getY() + on.getBbHeight() * 0.5;
      for (int i = 0; i < 60; i++) {
         double y = 1.0 - 2.0 * (i + 0.5) / 60.0, r = Math.sqrt(1.0 - y * y), angle = i * 2.399963;
         Fx.motes(world(on), on.getX() + Math.cos(angle) * r * 1.1, middle + y * 1.25, on.getZ() + Math.sin(angle) * r * 1.1, 1, 0.0, 0.0, colour);
      }
      Fx.ring(world(on), on.getX(), middle, on.getZ(), colour);
   }

   private static boolean mending(ServerPlayer player, int level) {
      ServerPlayer target = whom(player);
      float healed = mend(player, target, own(player, target, MageNumbers.mending(level)), target::heal);
      reach(player, target, Skill.MENDING_LIGHT.color);
      climb(target, Skill.MENDING_LIGHT.color);
      Skills.sound(target, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 1.3F);
      Skills.sound(target, SoundEvents.BEACON_POWER_SELECT, 0.4F, 1.9F);
      Sys.overlay(player, Component.translatable("skill.solo_leveling.mending_light.done", target.getDisplayName(), Math.round(healed)));
      return true;
   }

   private static boolean warding(ServerPlayer player, int level) {
      ServerPlayer target = whom(player);
      float amount = own(player, target, MageNumbers.warding(level));
      if (!shield(target, amount, MageNumbers.WARDING_TICKS)) {
         Sys.overlay(player, Component.translatable("skill.solo_leveling.warding_shell.stronger", target.getDisplayName()));
         return false;
      }
      learn(player, amount);
      reach(player, target, Skill.WARDING_SHELL.color);
      globe(target, Skill.WARDING_SHELL.color);
      Fx.shards(world(target), target.getX(), target.getY() + 1.0, target.getZ(), 14, 0.5, 0.05, Skill.WARDING_SHELL.color);
      Skills.sound(target, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2F, 0.9F);
      Skills.sound(target, SoundEvents.SHIELD_BLOCK, 0.5F, 1.6F);
      Sys.overlay(player, Component.translatable("skill.solo_leveling.warding_shell.done", target.getDisplayName(), Math.round(amount)));
      return true;
   }

   /** The hymn a support sings, or null before the first. */
   public static Hymn hymn(PlayerData data) {
      int sung = data.num(HYMN);
      return is(data) && sung > 0 && sung <= Hymn.values().length ? Hymn.values()[sung - 1] : null;
   }

   /** Each cast goes on to the next of the three; the last one sung holds until another is. */
   private static boolean hymn(ServerPlayer player, PlayerData data) {
      Hymn[] all = Hymn.values();
      Hymn next = all[data.num(HYMN) % all.length];
      data.num(HYMN, next.ordinal() + 1);
      ServerLevel world = world(player);
      for (int ring = 1; ring <= 3; ring++) {
         int points = 14 * ring;
         for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0 * i / points;
            Fx.motes(world, player.getX() + Math.cos(angle) * ring * 1.6, player.getY() + 0.15 + ring * 0.12, player.getZ() + Math.sin(angle) * ring * 1.6, 1, 0.02, 0.01, next.color);
         }
      }
      world.sendParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 2.2, player.getZ(), 5, 0.6, 0.2, 0.6, 0.5);
      Skills.sound(player, SoundEvents.NOTE_BLOCK_BELL.value(), 1.0F, 0.8F + 0.25F * next.ordinal());
      Skills.sound(player, SoundEvents.NOTE_BLOCK_HARP.value(), 1.0F, 1.2F + 0.2F * next.ordinal());
      Sys.overlay(player, Component.translatable("hymn.solo_leveling.sung", Component.translatable(next.key())).withColor(next.color & 0xFFFFFF));
      return true;
   }

   private static boolean clear(ServerPlayer player, int level) {
      for (ServerPlayer member : party(player, MageNumbers.PARTY_RANGE)) {
         cleanse(member);
         mend(player, member, own(player, member, MageNumbers.clear(level)), member::heal);
         climb(member, Skill.CLEAR_WATERS.color);
         world(member).sendParticles(ParticleTypes.SPLASH, member.getX(), member.getY() + 1.2, member.getZ(), 30, 0.4, 0.6, 0.4, 0.1);
      }
      Skills.sound(player, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.6F, 1.6F);
      Skills.sound(player, SoundEvents.AMETHYST_CLUSTER_HIT, 1.0F, 1.5F);
      return true;
   }

   /** Off with every wound, harmful effect and flame, and the feet are free. */
   static void cleanse(ServerPlayer player) {
      Wounds.heal(player);
      Wounds.free(player);
      for (MobEffectInstance effect : List.copyOf(player.getActiveEffects())) {
         if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
            player.removeEffect(effect.getEffect());
         }
      }
      player.clearFire();
      player.setTicksFrozen(0);
   }

   private static boolean aureole(ServerPlayer player, int level) {
      for (ServerPlayer member : party(player, MageNumbers.PARTY_RANGE)) {
         float amount = own(player, member, MageNumbers.aureole(level));
         if (shield(member, amount, MageNumbers.AUREOLE_TICKS)) {
            learn(player, amount);
         }
         globe(member, Skill.AUREOLE.color);
      }
      ServerLevel world = world(player);
      for (int i = 0; i < 48; i++) {
         double angle = Math.PI * 2.0 * i / 48.0;
         Fx.motes(world, player.getX() + Math.cos(angle) * 4.0, player.getY() + 0.2, player.getZ() + Math.sin(angle) * 4.0, 1, 0.02, 0.02, Skill.AUREOLE.color);
      }
      Skills.sound(player, SoundEvents.BEACON_ACTIVATE, 0.8F, 1.5F);
      Skills.sound(player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 1.2F);
      return true;
   }

   private static boolean unbroken(ServerPlayer player, int level) {
      long until = player.level().getGameTime() + MageNumbers.unbrokenTicks(level);
      int colour = Skill.NONE_SHALL_FALL.color & 0xFFFFFF;
      for (ServerPlayer member : party(player, MageNumbers.HELP_RANGE)) {
         UNBROKEN.put(member.getUUID(), until);
         Sys.data(member).time(UNBROKEN_UNTIL, until);
         member.syncData(SoloLeveling.DATA);
         mend(player, member, own(player, member, MageNumbers.unbrokenHeal(level)), member::heal);
         world(member).sendParticles(Fx.of(Fx.GRAND_PILLAR, colour), member.getX(), member.getY(), member.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
         climb(member, colour);
         Sys.overlay(member, Component.translatable("skill.solo_leveling.none_shall_fall.on").withColor(colour));
      }
      Fx.shards(world(player), player.getX(), player.getY() + 1.2, player.getZ(), 50, 0.6, 0.45, colour);
      Skills.sound(player, SoundEvents.BELL_RESONATE, 1.4F, 1.1F);
      Skills.sound(player, SoundEvents.TOTEM_USE, 0.5F, 1.4F);
      return true;
   }

   static boolean unbroken(ServerPlayer player) {
      Long until = UNBROKEN.get(player.getUUID());
      return until != null && player.level().getGameTime() < until;
   }

   /** The blow that would have killed: the hunter stands with one health left. */
   static void stand(ServerPlayer player) {
      player.setHealth(1.0F);
      Fx.ring(world(player), player.getX(), player.getY() + 1.0, player.getZ(), Skill.NONE_SHALL_FALL.color);
      Skills.sound(player, SoundEvents.BELL_BLOCK, 0.8F, 1.6F);
   }

   // ---------------------------------------------------------------- what a hymn does

   static float hymnBonus(int level) {
      return MageNumbers.hymn(level);
   }

   static float blessed(ServerPlayer player, Hymn hymn) {
      float[] on = BLESSED.get(player.getUUID());
      return on == null ? 0.0F : on[hymn.ordinal()];
   }

   /** Works out who stands in whose hymn. The strongest of a kind counts. */
   static void sing(Collection<ServerPlayer> hunters) {
      Map<UUID, float[]> next = new HashMap<>();
      for (ServerPlayer singer : hunters) {
         PlayerData data = Sys.data(singer);
         Hymn hymn = hymn(data);
         if (hymn == null || !singer.isAlive() || singer.isSpectator()) {
            continue;
         }
         float bonus = hymnBonus(Skills.level(data, Skill.BATTLE_HYMN));
         for (ServerPlayer member : party(singer, MageNumbers.HELP_RANGE)) {
            float[] on = next.computeIfAbsent(member.getUUID(), u -> new float[Hymn.values().length]);
            on[hymn.ordinal()] = Math.max(on[hymn.ordinal()], bonus);
         }
      }
      for (ServerPlayer hunter : hunters) {
         float[] on = next.get(hunter.getUUID());
         if (on == null) {
            BLESSED.remove(hunter.getUUID());
         } else {
            BLESSED.put(hunter.getUUID(), on);
         }
         haste(hunter, on == null ? 0.0F : on[Hymn.HASTE.ordinal()]);
         int mask = 0;
         for (Hymn hymn : Hymn.values()) {
            mask |= on != null && on[hymn.ordinal()] > 0.0F ? 1 << hymn.ordinal() : 0;
         }
         tell(hunter, mask);
      }
   }

   private static void haste(ServerPlayer player, float bonus) {
      for (String name : HASTES) {
         AttributeInstance speed = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(name)).map(player::getAttribute).orElse(null);
         if (speed == null) {
            continue;
         }
         AttributeModifier now = speed.getModifier(HASTE_ID);
         if (bonus <= 0.0F) {
            speed.removeModifier(HASTE_ID);
         } else if (now == null || Math.abs(now.amount() - bonus) > 1.0E-4) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(HASTE_ID, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         }
      }
   }

   private static void tell(ServerPlayer player, int mask) {
      PlayerData data = Sys.data(player);
      if (data.num(HYMNS_ON) != mask) {
         if (mask == 0) {
            data.extra.remove(HYMNS_ON);
         } else {
            data.num(HYMNS_ON, mask);
         }
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** On either side: whether this hymn is on the hunter. */
   public static boolean hears(PlayerData data, Hymn hymn) {
      return (data.num(HYMNS_ON) & 1 << hymn.ordinal()) != 0;
   }

   /** On either side: ticks for which no blow can fell the hunter. */
   public static long unbrokenLeft(PlayerData data, long time) {
      return Math.max(0L, data.time(UNBROKEN_UNTIL) - time);
   }

   @SubscribeEvent
   public static void onIncoming(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      if (event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != victim) {
         float might = blessed(attacker, Hymn.MIGHT);
         if (might > 0.0F) {
            event.setAmount(event.getAmount() * (1.0F + might));
         }
      }
      if (victim instanceof ServerPlayer player && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         float guard = blessed(player, Hymn.GUARD);
         if (guard > 0.0F) {
            event.setAmount(event.getAmount() * (1.0F - guard));
         }
      }
   }

   /** While none shall fall, a blow stops at one health; a totem in the hand is not spent on it. {@link MoreSkills#onDeath} is the net below. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onBlow(LivingDamageEvent.Pre event) {
      if (event.getEntity() instanceof ServerPlayer player && unbroken(player) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         float most = Math.max(0.0F, player.getHealth() - 1.0F) + player.getAbsorptionAmount();
         if (event.getNewDamage() > most) {
            event.setNewDamage(most);
            Fx.ring(world(player), player.getX(), player.getY() + 1.0, player.getZ(), Skill.NONE_SHALL_FALL.color);
            Skills.sound(player, SoundEvents.BELL_BLOCK, 0.8F, 1.6F);
         }
      }
   }

   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (event.getNewDamage() <= 0.0F || event.getSource().getEntity() == event.getEntity()) {
         return;
      }
      if (event.getEntity() instanceof ServerPlayer player && event.getSource().getEntity() != null) {
         fought(player);
      }
      if (event.getSource().getEntity() instanceof ServerPlayer player) {
         fought(player);
      }
   }

   // ---------------------------------------------------------------- what runs over time

   static void advance(long now, Collection<ServerPlayer> hunters) {
      for (Shield shield : List.copyOf(SHIELDS.values())) {
         ServerPlayer on = shield.on;
         if (on.isRemoved() || !on.isAlive() || now >= shield.until || shield.left() <= 0.0F) {
            unshield(on);
         } else if (now % 5 == 0) {
            double angle = now * 0.16;
            for (int i = 0; i < 3; i++) {
               double a = angle + i * Math.PI * 2.0 / 3.0;
               Fx.motes(world(on), on.getX() + Math.cos(a) * 0.8, on.getY() + 1.0 + Math.sin(now * 0.1 + i) * 0.4, on.getZ() + Math.sin(a) * 0.8, 1, 0.0, 0.0, Skill.WARDING_SHELL.color);
            }
         }
      }
      UNBROKEN.values().removeIf(until -> now >= until);
      if (now % 10 == 0) {
         sing(hunters);
      }
      for (ServerPlayer hunter : hunters) {
         if (now % 4 == 0 && unbroken(hunter)) {
            double angle = now * 0.3;
            for (int i = 0; i < 2; i++) {
               double a = angle + i * Math.PI;
               Fx.motes(world(hunter), hunter.getX() + Math.cos(a) * 0.7, hunter.getY() + 0.2 + (now % 24) / 14.0, hunter.getZ() + Math.sin(a) * 0.7, 1, 0.0, 0.0,
                  Skill.NONE_SHALL_FALL.color);
            }
         }
         // the hymn shows now and then at the feet, never in the eyes
         float[] on = now % 40 == 0 ? BLESSED.get(hunter.getUUID()) : null;
         for (Hymn hymn : Hymn.values()) {
            if (on != null && on[hymn.ordinal()] > 0.0F) {
               Fx.motes(world(hunter), hunter.getX(), hunter.getY() + 0.15, hunter.getZ(), 4, 0.35, 0.01, hymn.color);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      List<ServerPlayer> hunters = event.getServer().getPlayerList().getPlayers();
      if (!hunters.isEmpty() || !SHIELDS.isEmpty()) {
         advance(event.getServer().overworld().getGameTime(), hunters);
      }
   }

   private static void forget(ServerPlayer player) {
      unshield(player);
      BLESSED.remove(player.getUUID());
      UNBROKEN.remove(player.getUUID());
      haste(player, 0.0F);
      PlayerData data = Sys.data(player);
      data.extra.remove(HYMNS_ON);
      data.extra.remove(UNBROKEN_UNTIL);
      data.extra.remove(REFUSED);
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         forget(player);
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** Before the hunter is saved: a shield does not outlast the visit. */
   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         forget(player);
         FOUGHT.remove(player.getUUID());
         TAUGHT.remove(player.getUUID());
      }
   }

   /** Clears everything that runs (tests). */
   static void reset() {
      for (Shield shield : List.copyOf(SHIELDS.values())) {
         unshield(shield.on);
      }
      BLESSED.clear();
      UNBROKEN.clear();
      FOUGHT.clear();
      TAUGHT.clear();
   }
}
