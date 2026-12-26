package com.sololeveling;

import com.mojang.authlib.GameProfile;
import com.sololeveling.Skills.Skill;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

/**
 * TRIAL ONLY (tools/support-pack.sh puts it in a jar of its own). The Support Mage in the whole pack: a hunter saved by the
 * version before it, a friend one can see, the healing spells and holy runes on both paths, and a fight on floor 10 whose
 * damage and healing are written down. The pictures and the keys are client.SupportPackClient's.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class SupportPack {
   public static final boolean ON = Boolean.getBoolean("sololeveling.supportpack");
   public static final String P = "[support pack] ";
   private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final String SKY = "sgexpansion:skyforged_alloy_ingot", HOLY = "sgexpansion:equilibrium_alloy_ingot";
   private static int failures, passed;

   private SupportPack() {
   }

   /** A second hunter in the world who is a real player to the server and to the screen, without a game of their own. */
   private static final class Friend extends ServerPlayer {
      /** Nobody reads at the other end: emptied every tick. */
      private final io.netty.channel.embedded.EmbeddedChannel wire;

      Friend(ServerLevel level) {
         super(level.getServer(), level, new GameProfile(UUID.nameUUIDFromBytes("sl-support-friend".getBytes()), "Tamsin"), ClientInformation.createDefault());
         net.minecraft.network.Connection line = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
         this.wire = new io.netty.channel.embedded.EmbeddedChannel(line);
         net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(line);
         new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(), line, this, net.minecraft.server.network.CommonListenerCookie.createInitial(this.getGameProfile(), false));
      }

      @Override
      public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
         return this.isRemoved();
      }
   }

   private static Friend friend;

   public static void log(String s, Object... a) {
      LOG.info(P + String.format(Locale.ROOT, s, a));
   }

   public static void check(boolean ok, String s, Object... a) {
      if (ok) {
         passed++;
      } else {
         failures++;
      }
      log((ok ? "ok   " : "FAIL ") + s, a);
   }

   public static void result() {
      log("RESULT %s: %d passed, %d went wrong", failures == 0 ? "PASSED" : "NOT PASSED", passed, failures);
   }

   // ---------------------------------------------------------------- the friend

   /** The server's own list: the one it hands out cannot be changed. */
   @SuppressWarnings("unchecked")
   private static List<ServerPlayer> all(PlayerList list) {
      try {
         var f = PlayerList.class.getDeclaredField("players");
         f.setAccessible(true);
         return (List<ServerPlayer>)f.get(list);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   @SuppressWarnings("unchecked")
   private static Map<UUID, ServerPlayer> byId(PlayerList list) {
      try {
         var f = PlayerList.class.getDeclaredField("playersByUUID");
         f.setAccessible(true);
         return (Map<UUID, ServerPlayer>)f.get(list);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void part() {
      if (friend == null) {
         return;
      }
      Party.leave(friend);
      all(friend.server.getPlayerList()).remove(friend);
      byId(friend.server.getPlayerList()).remove(friend.getUUID());
      friend.serverLevel().removePlayerImmediately(friend, Entity.RemovalReason.DISCARDED);
      friend = null;
   }

   /** Beside the host in this world, level 100, in their party. */
   private static void meet(ServerPlayer host, double dx, double dz) {
      part();
      ServerLevel level = host.serverLevel();
      Friend f = new Friend(level);
      f.setGameMode(GameType.SURVIVAL);
      f.moveTo(host.getX() + dx, host.getY(), host.getZ() + dz, host.getYRot() + 180.0F, 0.0F);
      f.setYHeadRot(f.getYRot());
      MinecraftServer server = host.server;
      all(server.getPlayerList()).add(f);
      byId(server.getPlayerList()).put(f.getUUID(), f);
      host.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(f)));
      level.addNewPlayer(f);
      friend = f;
      Sys.setLevel(f, 100);
      PlayerData data = Sys.data(f);
      for (Stat stat : new Stat[] {Stat.VITALITY, Stat.STRENGTH, Stat.AGILITY, Stat.PERCEPTION}) {
         while (Sys.spent(data) < Sys.pointsAt(100) && data.stats[stat.ordinal()] < Stat.MAX_RANK) {
            data.stats[stat.ordinal()]++;
         }
      }
      data.points = 0;
      Sys.applyAttributes(f);
      f.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
      f.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
      f.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
      f.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));
      f.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
      f.setHealth(f.getMaxHealth());
      Party.leave(host);
      Party.create(host);
      Party.join(f, Party.of(host));
      check(Party.sameParty(host, f), "the friend is in the party");
   }

   // ---------------------------------------------------------------- 1. the hunter from the version before

   private static CompoundTag saved;

   /** What the old world holds of the hunter, before this version has touched it. */
   public static void remember(java.nio.file.Path world) throws java.io.IOException {
      saved = NbtIo.readCompressed(world.resolve("level.dat"), NbtAccounter.unlimitedHeap()).getCompound("Data").getCompound("Player").getCompound("neoforge:attachments")
         .getCompound(SoloLeveling.MODID + ":player");
      log("the old save holds: %s", saved.toString().length() > 900 ? saved.toString().substring(0, 900) : saved);
   }

   public static void old(ServerPlayer host) {
      PlayerData data = Sys.data(host);
      CompoundTag was = saved.getCompound("extra");
      check(!was.isEmpty() && !was.contains("mage.path"), "the save is from before the paths");
      check(data.level == saved.getInt("level") && data.level > 1, "the level is as it was (%d)", data.level);
      check(Jobs.of(data) == Jobs.Job.MAGE && !Support.is(data), "a Mage still, on the attacker's path");
      StringBuilder slots = new StringBuilder();
      boolean same = true;
      for (int i = 0; i < Skills.SLOTS; i++) {
         same &= was.getInt("slot." + i) == data.num("slot." + i) && was.getInt("slot." + i) > 0;
         slots.append(Skills.slot(data, i)).append(' ');
      }
      check(same, "every slot is as it was: %s", slots);
      boolean known = true;
      for (Skill skill : Skill.values()) {
         String key = "skill." + skill.id() + ".lvl";
         known &= was.getInt(key) == data.num(key);
         if (skill.source == Skills.Source.JOB && skill.job == Jobs.Job.MAGE && Support.pathOf(skill) < 1) {
            known &= Skills.unlocked(data, skill);
         }
      }
      check(known, "every skill of theirs is known, at its level");
      oldSlots = slots.toString();
   }

   private static String oldSlots;

   public static void walks(ServerPlayer host, int path) {
      PlayerData data = Sys.data(host);
      StringBuilder slots = new StringBuilder();
      for (int i = 0; i < Skills.SLOTS; i++) {
         slots.append(Skills.slot(data, i)).append(' ');
      }
      check(Support.is(data) == (path == 1), "a click on the card of the %s path takes it (slots: %s)", path == 1 ? "support's" : "attacker's", slots);
      if (path == 0) {
         check(slots.toString().equals(oldSlots), "and the old slots are there again");
      }
   }

   // ---------------------------------------------------------------- 2. the skills on a friend

   private static float before, shieldBefore;

   public static void scene(ServerPlayer host) {
      host.server.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, host.server);
      MageStage.hunter(host, HOLY, "paladins:heal", "paladins:flash_heal", "paladins:circle_of_healing");
      Support.reset();
      Support.choose(host, 1);
      if (friend == null || friend.isRemoved() || friend.level() != host.level()) {
         meet(host, 0.0, 4.5);
      }
      put(friend, host.getX(), host.getY(), host.getZ() + 4.5, 180.0F);
      friend.removeAllEffects();
      friend.clearFire();
      friend.setHealth(friend.getMaxHealth() * 0.5F);
      host.setHealth(host.getMaxHealth() * 0.9F);
      before = friend.getHealth();
      shieldBefore = friend.getAbsorptionAmount();
   }

   public static void cast(ServerPlayer host, Skill skill) {
      if (skill == Skill.CLEAR_WATERS) {
         friend.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400));
         friend.setRemainingFireTicks(200);
      }
      MageStage.skill(host, skill);
   }

   public static void seen(ServerPlayer host, Skill skill) {
      float healed = friend.getHealth() - before, shield = friend.getAbsorptionAmount() - shieldBefore;
      boolean ok = switch (skill) {
         case MENDING_LIGHT -> healed > 0.0F;
         case WARDING_SHELL, AUREOLE -> shield > 0.0F;
         case BATTLE_HYMN -> Support.blessed(friend, Support.Hymn.MIGHT) > 0.0F;
         case CLEAR_WATERS -> healed > 0.0F && !friend.hasEffect(MobEffects.WEAKNESS) && !friend.isOnFire();
         case NONE_SHALL_FALL -> healed > 0.0F && Support.unbroken(friend);
         default -> false;
      };
      check(ok, "%s reaches the friend (health +%.1f, shield +%.1f of %.0f)", skill, healed, shield, friend.getMaxHealth());
   }

   private static float manaWas;
   private static boolean watched;

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
   public static void incoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
      if (watching) {
         came++;
         stopped += event.isCanceled() ? 1 : 0;
      }
      if (watched) {
         log("the blow comes in: %.1f, called off %s", event.getAmount(), event.isCanceled());
      }
   }

   public static void shellScene(ServerPlayer host) {
      scene(host);
      put(friend, host.getX() + 12.0, host.getY(), host.getZ(), 90.0F);
      host.setHealth(host.getMaxHealth());
   }

   private static int came, stopped;

   /** Two hundred blows, half from a creature: whatever does not land is counted and named. */
   public static void many(ServerPlayer host) {
      Mob mob = net.minecraft.world.entity.EntityType.HUSK.create(host.serverLevel());
      mob.setPos(host.getX(), host.getY(), host.getZ() + 1.5);
      int landed = 0, paid = 0;
      came = stopped = 0;
      StringBuilder chances = new StringBuilder();
      BuiltInRegistries.ATTRIBUTE.holders().filter(a -> a.key().location().getPath().matches(".*(evasion|dodge|miss|block_chance|immun).*") && host.getAttribute(a) != null)
         .forEach(a -> chances.append(a.key().location()).append('=').append(host.getAttributeValue(a)).append(' '));
      for (int i = 0; i < 200; i++) {
         host.setHealth(host.getMaxHealth());
         MageStage.mana(host, 1.0F);
         host.invulnerableTime = 0;
         float mana = Sys.data(host).mana;
         watching = true;
         boolean hit = host.hurt(i % 2 == 0 ? host.damageSources().generic() : host.damageSources().mobAttack(mob), 40.0F);
         watching = false;
         landed += hit ? 1 : 0;
         paid += Sys.data(host).mana < mana ? 1 : 0;
      }
      host.setHealth(host.getMaxHealth());
      check(paid >= landed && landed > 0, "of 200 blows %d land and the Mana Shell pays for %d; %d reached the damage event, %d were called off there; chances: %s", landed, paid, came, stopped, chances);
   }

   private static boolean watching;

   public static void strikeHost(ServerPlayer host) {
      host.invulnerableTime = 0;
      manaWas = Sys.data(host).mana;
      watched = true;
      log("before the blow: mode %s, invulnerable %s, to this %s, changing world %s, difficulty %s", host.gameMode.getGameModeForPlayer(), host.getAbilities().invulnerable, host.isInvulnerableTo(host.damageSources().generic()), host.isChangingDimension(), host.level().getDifficulty());
      boolean landed = host.hurt(host.damageSources().generic(), 40.0F);
      watched = false;
      float paid = manaWas - Sys.data(host).mana;
      check(landed && paid > 0.0F, "the Mana Shell takes its part of a blow (%.1f mana, health %.1f of %.1f)", paid, host.getHealth(), host.getMaxHealth());
   }

   // ---------------------------------------------------------------- 3. spells, staffs and holy runes on both paths

   private static final Map<String, Float> GOT = new LinkedHashMap<>();
   private static float first, struck;
   private static Mob foe;

   private static ItemStack rune(ItemStack gear, String version, ServerPlayer host) {
      try {
         ItemStack rune = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("sgexpansion", version + "_rune_3")));
         for (Method m : Class.forName("com.sgexpansion.EndgameEvents").getDeclaredMethods()) {
            if (m.getName().equals("anvil") && m.getParameterCount() == 3) {
               m.setAccessible(true);
               ItemStack out = (ItemStack)m.invoke(null, gear, rune, host);
               check(out != null && !out.isEmpty(), "a %s rune goes into %s", version, gear.getHoverName().getString());
               return out == null ? gear : out;
            }
         }
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      throw new IllegalStateException("no anvil");
   }

   /** {@code runes}: 0 none, 1 in the staff, 2 in the staff and on four pieces of diamond armour. */
   public static void spellScene(ServerPlayer host, int path, String spell, int runes, boolean attack) {
      for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         host.setItemSlot(slot, ItemStack.EMPTY);
      }
      scene(host);
      MageStage.hunter(host, attack ? SKY : HOLY, spell);
      if (path == 1) {
         Support.choose(host, 1);
      }
      BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("spell_power:critical_chance")).map(host::getAttribute).ifPresent(a -> a.setBaseValue(0.0));
      if (runes > 0) {
         host.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, rune(host.getMainHandItem(), "holy_circle", host));
      }
      if (runes > 1) {
         EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
         for (int i = 0; i < 4; i++) {
            ItemStack plate = plate(host.serverLevel(), slots[i]);
            host.setItemSlot(slots[i], rune(plate, "holy_circle", host));
         }
      }
      first = struck = 0.0F;
      put(friend, host.getX() + (attack ? 9.0 : 0.0), host.getY(), host.getZ() + 4.5, 180.0F);
      friend.setHealth(friend.getMaxHealth() * 0.3F);
      if (attack) {
         MageStage.creature(host, 0.0, 6.0, null);
         foe = host.serverLevel().getEntitiesOfClass(Mob.class, host.getBoundingBox().inflate(12.0)).getFirst();
      }
   }

   private static ItemStack plate(ServerLevel level, EquipmentSlot slot) {
      try {
         ItemStack piece = (ItemStack)Class.forName("com.sgexpansion.BossGear").getMethod("armor", ServerLevel.class, EquipmentSlot.class, net.minecraft.world.item.Item.class).invoke(null, level, slot, Items.DIAMOND);
         piece.remove(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS);
         return piece;
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   public static void got(ServerPlayer host, String name, boolean attack) {
      float what = attack ? struck : first;
      GOT.put(name, what);
      check(what > 0.0F, "%s: %.1f%s", name, what, attack ? " damage" : String.format(Locale.ROOT, " health, %.1f%% of the friend's", 100.0F * what / friend.getMaxHealth()));
      if (foe != null) {
         foe.discard();
         foe = null;
      }
   }

   public static void compare() {
      float heal = GOT.getOrDefault("support heal", 0.0F), half = GOT.getOrDefault("attacker heal", 0.0F), staff = GOT.getOrDefault("support heal, holy rune", 0.0F),
         all = GOT.getOrDefault("support heal, five holy runes", 0.0F), dart = GOT.getOrDefault("attacker dart", 0.0F), weak = GOT.getOrDefault("support dart", 0.0F);
      check(heal > half * 1.5F, "a support's Heal is far more than an attacker's (%.1f and %.1f)", heal, half);
      check(staff >= heal - 0.5F && all > heal + 0.5F, "holy runes make it more (%.1f, in the staff %.1f, on the armour too %.1f)", heal, staff, all);
      check(weak > 0.0F && Math.abs(weak / dart - 0.5F) < 0.1F, "a support's damage spell does half (%.1f and %.1f)", weak, dart);
   }

   // ---------------------------------------------------------------- 4. a boss

   private static boolean fighting;
   private static int ticks, falls, blows, swings;
   private static float dealt, eaten, hostDealt, heaviest, least;
   private static DeepBoss boss;
   private static float bossMax;
   private static final Map<String, float[]> GAVE = new TreeMap<>();
   private static boolean casting;
   /** For the client: hold the key of the healing spell. */
   public static volatile boolean heal;
   private static double fx, fy, fz;

   public static void bossScene(ServerPlayer host) {
      part();
      host.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
      MageStage.hunter(host, HOLY, "paladins:heal", "paladins:flash_heal", "paladins:circle_of_healing");
      Support.reset();
      Support.choose(host, 1);
      check(Support.is(Sys.data(host)), "a Support Mage goes to the boss");
      if (!Spire.state(host.server.overworld()).complete()) {
         Spire.test(host.server.overworld());
      }
      Floors.setCleared(host.server, 9);
      check(Floors.start(host, 10), "onto floor 10");
   }

   public static void bossFriend(ServerPlayer host) {
      meet(host, 2.0, 0.0);
      try {
         var all = Floors.class.getDeclaredField("INSTANCES");
         all.setAccessible(true);
         Object instance = ((Map<?, ?>)all.get(null)).get(10);
         Method admit = Floors.class.getDeclaredMethod("admit", instance.getClass(), ServerPlayer.class);
         admit.setAccessible(true);
         admit.invoke(null, instance, friend);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      boss = Floors.mobs(host).stream().filter(DeepBoss.class::isInstance).map(DeepBoss.class::cast).findFirst().orElse(null);
      check(boss != null, "the boss of floor 10 stands");
      if (boss == null) {
         return;
      }
      Fight.company(boss, 2);
      boss.setHealth(boss.getMaxHealth());
      bossMax = boss.getMaxHealth();
      log("the boss: %s, %.0f health, %.0f attack; the friend: level 100, %.0f health, %d armour (netherite), stands in its reach and dodges nothing; the Mage: %.0f health, %.0f mana, staff power %.0f",
         boss.getType().getDescriptionId(), bossMax, boss.getAttributeValue(Attributes.ATTACK_DAMAGE), friend.getMaxHealth(), friend.getArmorValue(), host.getMaxHealth(), Sys.data(host).mana, StaffPower.of(host));
      friend.setHealth(friend.getMaxHealth());
      host.setHealth(host.getMaxHealth());
      host.setGameMode(GameType.SURVIVAL);
      GAVE.clear();
      ticks = falls = blows = swings = 0;
      dealt = eaten = hostDealt = heaviest = 0.0F;
      least = 1.0F;
      fighting = true;
      // the second hymn, less damage taken
      use(host, Skill.BATTLE_HYMN);
      Sys.data(host).time("cd." + Skill.BATTLE_HYMN.id(), 0L);
      use(host, Skill.BATTLE_HYMN);
   }

   private static boolean use(ServerPlayer host, Skill skill) {
      if (Skills.cooldownLeft(Sys.data(host), skill, host.level().getGameTime()) > 0L || !Skills.affords(Sys.data(host), skill)) {
         return false;
      }
      float health = friend.getHealth(), shield = friend.getAbsorptionAmount(), own = host.getHealth() + host.getAbsorptionAmount();
      casting = true;
      boolean done = Skills.cast(host, skill);
      casting = false;
      if (done) {
         float[] gave = GAVE.computeIfAbsent(skill.name(), k -> new float[4]);
         gave[0]++;
         gave[1] += friend.getHealth() - health;
         gave[2] += Math.max(0.0F, friend.getAbsorptionAmount() - shield);
         gave[3] += host.getHealth() + host.getAbsorptionAmount() - own;
      }
      return done;
   }

   private static void put(ServerPlayer who, double x, double y, double z, float yaw) {
      if (who == friend) {
         who.moveTo(x, y, z, yaw, 0.0F);
         who.setYHeadRot(yaw);
         who.serverLevel().getChunkSource().move(who);
         fx = x;
         fy = y;
         fz = z;
      } else {
         who.teleportTo(who.serverLevel(), x, y, z, yaw, 0.0F);
      }
   }

   private static float turn(Vec3 from, Vec3 to) {
      return (float)Math.toDegrees(Math.atan2(to.z - from.z, to.x - from.x)) - 90.0F;
   }

   /** One tick of the fight; true when it is over. The friend strikes as DeepTrial's hunter does, some 800 a swing. */
   public static boolean fight(ServerPlayer host) {
      if (!fighting) {
         return true;
      }
      ticks++;
      boolean won = Floors.cleared(host.server) >= 10;
      if (won || boss.isRemoved() || ticks > 20 * 420) {
         fighting = false;
         heal = false;
         float seconds = ticks / 20.0F, back = 0.0F;
         log("the fight: %s after %.0f s, %d swings of the friend", won ? "WON" : "NOT WON", seconds, swings);
         log("the boss dealt the friend %.0f in %d blows (%.1f a second, the heaviest %.0f); shields ate %.0f; the Mage took %.0f", dealt, blows, dealt / seconds, heaviest, eaten, hostDealt);
         for (Map.Entry<String, float[]> one : GAVE.entrySet()) {
            float[] g = one.getValue();
            log("gave %s: %.0f times, %.0f health and %.0f shield to the friend, %.0f to the Mage", one.getKey(), g[0], g[1], g[2], g[3]);
            back += g[1] + g[2];
         }
         log("in all %.0f given to the friend (%.1f a second), %.0f%% of what the boss dealt them; lowest %.0f%% of health; without mercy of the test they would have fallen %d times", back,
            back / seconds, 100.0F * back / Math.max(1.0F, dealt), 100.0F * least, falls);
         check(won, "the boss of floor 10 falls with a support in the party");
         return true;
      }
      ServerLevel level = host.serverLevel();
      least = Math.min(least, friend.getHealth() / friend.getMaxHealth());
      // the friend goes round it and strikes
      HallProp tube = null;
      for (HallProp prop : level.getEntitiesOfClass(HallProp.class, boss.getBoundingBox().inflate(80.0))) {
         tube = prop.isAttackable() ? prop : tube;
      }
      boolean risen = boss instanceof FirstPatient && boss.form() == FirstPatient.RISEN;
      double a = ticks * 0.02, r = 3.4;
      Vec3 at = tube != null ? new Vec3(tube.getX(), tube.getY() + 0.1, tube.getZ() + 2.0)
         : risen ? new Vec3(boss.getX() + Math.sin(a) * 2, boss.getY() + 0.1, boss.getZ() + 5.5) : new Vec3(boss.getX() + Math.sin(a) * r, boss.getY() + 0.1, boss.getZ() + Math.cos(a) * r);
      put(friend, at.x, at.y, at.z, turn(at, tube != null ? tube.position() : boss.position()));
      if (ticks >= 60 && ticks % 7 == 0 && boss.deathTime == 0) {
         if (tube != null) {
            if (ticks % 21 == 0) {
               tube.hurt(level.damageSources().playerAttack(friend), 10.0F);
            }
         } else if (!risen || boss.act() == FirstPatient.OPEN) {
            boss.invulnerableTime = 0;
            friend.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            swings += boss.hurt(level.damageSources().playerAttack(friend), bossMax * (risen ? 0.012F : 0.007F)) ? 1 : 0;
         }
      }
      // the Mage keeps some seven blocks behind the friend, away from the boss
      double apart = host.distanceTo(friend);
      if (ticks % 20 == 1 && (apart > 14.0 || apart < 4.0 || !host.hasLineOfSight(friend))) {
         Vec3 away = at.subtract(boss.position()).multiply(1.0, 0.0, 1.0);
         away = away.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : away.normalize();
         for (double far : new double[] {7.0, 5.0, 3.5}) {
            Vec3 stand = at.add(away.scale(far));
            if (level.noCollision(host, host.getDimensions(host.getPose()).makeBoundingBox(stand))) {
               put(host, stand.x, stand.y, stand.z, turn(stand, at));
               break;
            }
         }
      }
      // and helps as a player would, with the mana there is
      float share = friend.getHealth() / friend.getMaxHealth();
      if (ticks == 20) {
         log("the friend in the fight: %.0f health, %d armour", friend.getMaxHealth(), friend.getArmorValue());
      }
      heal = share < 0.9F;
      if (ticks % 5 == 0) {
         if (share < 0.3F && use(host, Skill.NONE_SHALL_FALL) || share < 0.8F && use(host, Skill.MENDING_LIGHT)) {
            return false;
         }
         if (Support.shielded(friend) <= 0.0F && (use(host, Skill.WARDING_SHELL) || use(host, Skill.AUREOLE))) {
            return false;
         }
         if (friend.getActiveEffects().stream().anyMatch(e -> e.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) || friend.isOnFire()) {
            use(host, Skill.CLEAR_WATERS);
         }
      }
      return false;
   }

   /** Where the friend is, for the client's eye. */
   public static Vec3 aim() {
      return new Vec3(fx, fy + 1.0, fz);
   }

   public static void leave(ServerPlayer host) {
      part();
      if (Floors.floor(host) != 0) {
         Floors.eject(host, "hall");
      }
   }

   // ---------------------------------------------------------------- 5. no limit a second for a Mage's magic

   public static void caps(ServerPlayer host) {
      meet(host, 3.0, 0.0);
      CapTrial.who(host, friend);
      part();
   }

   // ---------------------------------------------------------------- 6. the expansion's starter kit

   public static void turns(ServerPlayer host, String id) {
      MageStage.hunter(host, SKY, "sgexpansion:static_dart");
      meet(host, 4.0, 0.0);
      CapTrial.beginTurns(host, id, friend);
   }

   public static void lowest(ServerPlayer host) {
      manaLow = Math.min(manaLow, Sys.data(host).mana);
   }

   private static float manaLow;
   private static float manaThen;

   private static Object magic(String method, Class<?>[] types, Object... with) {
      try {
         Method m = Class.forName("com.sgexpansion.StaffMagic").getMethod(method, types);
         return m.invoke(null, with);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static void kit(ServerPlayer host) {
      MageStage.hunter(host, SKY, "sgexpansion:static_dart");
      host.getInventory().clearContent();
      try {
         var known = (java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType>)Class.forName("com.sgexpansion.StaffMagic").getField("KNOWN").get(null);
         host.setData((net.neoforged.neoforge.attachment.AttachmentType<List<String>>)known.get(), List.<String>of());
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      host.server.getCommands().performPrefixedCommand(host.createCommandSourceStack().withPermission(2), "sgexpansion kit");
      List<ItemStack> got = host.getInventory().items.stream().filter(s -> !s.isEmpty()).toList();
      StringBuilder names = new StringBuilder();
      int sharp = 0, plates = 0, staffs = 0, scrolls = 0;
      for (ItemStack stack : got) {
         Map<String, Integer> has = new TreeMap<>();
         stack.getEnchantments().entrySet().forEach(e -> has.put(e.getKey().unwrapKey().map(k -> k.location().getPath()).orElse("?"), e.getIntValue()));
         ResourceLocation spell = (ResourceLocation)magic("onScroll", new Class<?>[] {net.minecraft.world.level.Level.class, ItemStack.class}, host.level(), stack);
         names.append(stack.getHoverName().getString()).append(' ').append(has.isEmpty() ? "" : has).append(spell == null ? "" : spell).append("; ");
         sharp += has.getOrDefault("sharpness", 0) == 10 ? 1 : 0;
         plates += has.getOrDefault("protection", 0) == 10 && has.getOrDefault("unbreaking", 0) == 10 ? 1 : 0;
         staffs += (Boolean)magic("isStaff", new Class<?>[] {ItemStack.class}, stack) ? 1 : 0;
         scrolls += spell != null ? 1 : 0;
      }
      check(got.size() == 11 && sharp == 1 && plates == 4 && staffs == 1 && scrolls == 5, "/sgexpansion kit gives %d stacks: %s", got.size(), names);
   }

   /** The staff in the first place of the hotbar, the scrolls after it. */
   public static void lay(ServerPlayer host) {
      List<ItemStack> all = new ArrayList<>(host.getInventory().items.stream().filter(s -> !s.isEmpty()).toList());
      all.sort(java.util.Comparator.comparingInt(s -> (Boolean)magic("isStaff", new Class<?>[] {ItemStack.class}, s) ? 0
         : magic("onScroll", new Class<?>[] {net.minecraft.world.level.Level.class, ItemStack.class}, host.level(), s) != null ? 1 : 2));
      host.getInventory().clearContent();
      for (int i = 0; i < all.size(); i++) {
         host.getInventory().setItem(i, all.get(i));
      }
      host.inventoryMenu.broadcastChanges();
   }

   public static void read(ServerPlayer host) {
      var known = (List<?>)magic("known", new Class<?>[] {net.minecraft.world.entity.player.Player.class}, host);
      var held = (List<?>)magic("spells", new Class<?>[] {ItemStack.class}, host.getInventory().getItem(0));
      long left = host.getInventory().items.stream().filter(s -> !s.isEmpty()).count();
      check(known.size() == 5 && left <= 7, "five right clicks learn five spells and use up the scrolls: %s, %d stacks left", known, left);
      check(!held.isEmpty(), "the staff has taken up %s", held);
      MageStage.creature(host, 0.0, 6.0, null);
   }

   public static void press(ServerPlayer host) {
      MageStage.mana(host, 1.0F);
      manaThen = Sys.data(host).mana;
      manaLow = manaThen;
   }

   public static void pressed(ServerPlayer host, int slot) {
      var held = (List<?>)magic("spells", new Class<?>[] {ItemStack.class}, host.getInventory().getItem(0));
      if (slot < held.size()) {
         check(manaLow < manaThen - 5.0F, "the staff casts %s from its key (mana %.0f, down to %.0f)", held.get(slot), manaThen, manaLow);
      }
   }

   // ---------------------------------------------------------------- what is written down

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (ON && friend != null && !friend.isRemoved()) {
         // what a player's own connection does each tick
         friend.doTick();
         friend.wire.runPendingTasks();
         friend.wire.releaseOutbound();
      }
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void dealt(LivingDamageEvent.Pre event) {
      if (!ON || !fighting) {
         return;
      }
      if (event.getEntity() == friend) {
         dealt += event.getNewDamage();
         heaviest = Math.max(heaviest, event.getNewDamage());
         blows++;
      } else if (event.getEntity() instanceof ServerPlayer) {
         hostDealt += event.getNewDamage();
      }
   }

   /** Nobody falls in the trial: it is counted instead. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void spare(LivingDamageEvent.Pre event) {
      if (ON && (fighting || CapTrial.spares()) && event.getEntity() instanceof ServerPlayer p) {
         float most = Math.max(0.0F, p.getHealth() - 1.0F) + p.getAbsorptionAmount();
         if (event.getNewDamage() > most) {
            if (!fighting) {
               CapTrial.deadly();
            }
            falls += p == friend && !Support.unbroken(p) ? 1 : 0;
            event.setNewDamage(most);
         }
      }
   }

   @SubscribeEvent
   public static void hurt(LivingDamageEvent.Post event) {
      if (!ON) {
         return;
      }
      if (event.getEntity() == friend && fighting) {
         eaten += event.getReduction(DamageContainer.Reduction.ABSORPTION);
      }
      if (event.getEntity() == foe && event.getSource().getEntity() instanceof ServerPlayer) {
         log("the creature takes %.1f of %s", event.getNewDamage(), event.getSource().getMsgId());
         struck = Math.max(struck, event.getNewDamage());
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void healed(LivingHealEvent event) {
      if (!ON || casting || friend == null || event.getEntity() != friend) {
         return;
      }
      first = first == 0.0F ? event.getAmount() : first;
      if (fighting) {
         float[] gave = GAVE.computeIfAbsent("the staff's Heal", k -> new float[4]);
         gave[0]++;
         gave[1] += Math.min(event.getAmount(), friend.getMaxHealth() - friend.getHealth());
      }
   }
}
