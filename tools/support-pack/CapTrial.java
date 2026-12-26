package com.sololeveling;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * TRIAL ONLY (tools/support-pack.sh, part caps). The limit of 3,500 a second on the strongest bosses, which a Mage's magic is
 * free of: who is held and who is not on all 15, whole fights with blows of a quarter of a boss's health, and how long a boss
 * lasts against one Attack Mage with their best spells and the mana there is.
 */
public final class CapTrial {
   private CapTrial() {
   }

   private static DamageSource spell(ServerPlayer by) {
      ResourceKey<net.minecraft.world.damagesource.DamageType> frost = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse("spell_power:frost"));
      return new DamageSource(by.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(frost), by);
   }

   private static float strike(Mob boss, DamageSource source) {
      float was = boss.getHealth();
      boss.invulnerableTime = 0;
      boss.hurt(source, 20000.0F);
      return was - boss.getHealth();
   }

   /** Every blow in one tick: 20,000 before armour and the hunter's own factors, on a boss with health enough for all. */
   private static float[] strikes(ServerPlayer host, EntityType<?> type, DamageSource... sources) {
      Mob boss = (Mob)type.create(host.serverLevel());
      boss.moveTo(host.getX(), host.getY(), host.getZ() + 14.0, 180.0F, 0.0F);
      boss.setNoAi(true);
      host.serverLevel().addFreshEntity(boss);
      boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(900000.0);
      boss.setHealth(boss.getMaxHealth());
      float[] took = new float[sources.length];
      for (int i = 0; i < took.length; i++) {
         took[i] = strike(boss, sources[i]);
      }
      boss.discard();
      return took;
   }

   /** The first blow and all four; held if four take less than three of the first. */
   private static String four(ServerPlayer host, EntityType<?> type, DamageSource source, boolean free, String who) {
      float[] took = strikes(host, type, source, source, source, source);
      float all = took[0] + took[1] + took[2] + took[3];
      // nothing at all: a boss that shrugs that kind of blow off, or cannot be hurt outside its own fight
      boolean ok = took[0] == 0.0F ? all == 0.0F : free ? all > 3.9F * took[0] : all < 3.0F * took[0];
      return (ok ? "" : "WRONG ") + String.format(java.util.Locale.ROOT, "%s %.0f/%.0f", who, took[0], all);
   }

   public static void who(ServerPlayer host, ServerPlayer friend) {
      ServerLevel level = host.serverLevel();
      Jobs.grant(friend, Jobs.Job.BLADE_DANCER);
      var types = new java.util.ArrayList<EntityType<?>>(CitadelSpoils.PACED.stream().map(id -> (EntityType<?>)BuiltInRegistries.ENTITY_TYPE.get(id)).toList());
      types.add(Deep.SURGEON.get());
      types.add(Deep.PATIENT.get());
      Arrow arrow = new Arrow(level, friend, new ItemStack(Items.ARROW), new ItemStack(Items.BOW));
      ThrownTrident trident = new ThrownTrident(level, friend, new ItemStack(Items.TRIDENT));
      Mob wolf = EntityType.WOLF.create(level);
      var sources = level.damageSources();
      for (EntityType<?> type : types) {
         String all = String.join(", ", four(host, type, spell(host), true, "Mage's spell"), four(host, type, sources.playerAttack(host), false, "Mage's plain blow"),
            four(host, type, sources.playerAttack(friend), false, "sword"), four(host, type, sources.arrow(arrow, friend), false, "bow"),
            four(host, type, sources.trident(trident, friend), false, "trident"), four(host, type, sources.mobAttack(wolf), false, "summon"),
            four(host, type, spell(friend), false, "another job's spell"));
         // the two at once: the Mage first, then the friend; then the friend's limit used up, and the Mage still whole
         float[] both = strikes(host, type, spell(host), spell(host), sources.playerAttack(friend), sources.playerAttack(friend), sources.playerAttack(friend), sources.playerAttack(friend), spell(host));
         String kind = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
         if (both[0] == 0.0F || kind.contains("cloud_golem") || kind.contains("posessed") || kind.contains("obliterator")) {
            // these count a blow only while they live on from tick to tick: their whole fight tells
            SupportPack.log("%s: only its fight can tell (%s)", kind, all);
            continue;
         }
         float alone = strikes(host, type, sources.playerAttack(friend))[0];
         // critical blows and combos make a blow up to 1.8 times as heavy, so whole or nothing is what counts
         boolean party = both[2] > alone * 0.5F && both[5] == 0.0F && both[6] > both[0] * 0.5F;
         SupportPack.check(!all.contains("WRONG") && party, "%s: first blow/four: %s; together: after two spells the sword's first %.0f (alone %.0f), its fourth %.0f, then a spell %.0f (first %.0f)",
            BuiltInRegistries.ENTITY_TYPE.getKey(type), all, both[2], alone, both[5], both[6], both[0]);
      }
   }

   // ---------------------------------------------------------------- whole fights

   // ---------------------------------------------------------------- blows in turn on a boss that lives and moves

   private static ServerPlayer mate;
   private static float spells, swords, mark;

   public static void beginTurns(ServerPlayer host, String id, ServerPlayer friend) {
      name = id;
      floor = 0;
      ticks = 0;
      mate = friend;
      spells = swords = 0.0F;
      Jobs.grant(friend, Jobs.Job.BLADE_DANCER);
      ServerLevel level = host.serverLevel();
      boolean sea = id.contains("leviathan");
      if (sea) {
         // he cannot be hurt out of the water: his own mod's rule
         for (var pos : net.minecraft.core.BlockPos.betweenClosed(host.blockPosition().offset(-9, 0, 8), host.blockPosition().offset(9, 14, 32))) {
            boolean wall = Math.abs(pos.getX() - host.getBlockX()) == 9 || pos.getZ() - host.getBlockZ() == 8 || pos.getZ() - host.getBlockZ() == 32;
            level.setBlock(pos, (wall ? net.minecraft.world.level.block.Blocks.GLASS : net.minecraft.world.level.block.Blocks.WATER).defaultBlockState(), 2);
         }
      }
      boss = (Mob)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).create(level);
      boss.moveTo(host.getX(), host.getY() + (sea ? 4.0 : 0.0), host.getZ() + (sea ? 20.0 : 12.0), 180.0F, 0.0F);
      level.addFreshEntity(boss);
   }

   /** Ten spells of a Mage half a second apart, ten seconds of rest, ten blows of a sword. */
   public static boolean turns(ServerPlayer host) {
      if (boss == null) {
         return true;
      }
      ticks++;
      host.setHealth(host.getMaxHealth());
      if (ticks == 40) {
         boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400000.0);
         boss.setHealth(boss.getMaxHealth());
      }
      if (ticks < 60 || ticks % 10 != 0) {
         return false;
      }
      if (ticks == 60) {
         mark = boss.getHealth();
      }
      if (ticks == 170) {
         spells = mark - boss.getHealth();
      }
      if (ticks == 370) {
         mark = boss.getHealth();
      }
      boolean magic = ticks < 160;
      if (magic || ticks >= 370 && ticks < 470) {
         boss.invulnerableTime = 0;
         boss.hurt(magic ? spell(host) : host.damageSources().playerAttack(mate), 4000.0F);
      }
      if (ticks < 480) {
         return false;
      }
      swords = mark - boss.getHealth();
      // five seconds at the limit are some 17,500, and the first blows whole
      SupportPack.check(spells > 60000.0F && swords > 3000.0F && swords < 40000.0F, "%s: ten blows in five seconds: a Mage's spells take %.0f, a sword %.0f", name, spells, swords);
      boss.discard();
      boss = null;
      return true;
   }

   private static final String[] SPELLS = {"wizards:frost_blizzard", "wizards:frost_nova", "wizards:frost_spikes", "wizards:frost_lance", "wizards:frost_shard"};
   private static final Skills.Skill[] SKILLS = {Skills.Skill.LAST_WORD, Skills.Skill.ARCANE_LANCE, Skills.Skill.RIMEBIND, Skills.Skill.EMBER_FIELD};
   private static final Map<String, Integer> READY = new HashMap<>();
   private static final Map<String, Integer> USED = new TreeMap<>();
   private static final Map<String, Integer> SEEN = new TreeMap<>();
   private static Mob boss;
   private static String name;
   private static int floor, ticks, first, busy, casts, deadly;
   private static float heaviest, last;
   private static boolean burst;
   private static Spells.Spell held;
   private static float max;

   /** To the boss: {@code floor} 10 or 20, or 0 for one called by its name in the open. */
   public static void go(ServerPlayer host, int onFloor) {
      floor = onFloor;
      MageStage.hunter(host, "sgexpansion:leviathan_scale", SPELLS);
      if (floor > 0) {
         if (!Spire.state(host.server.overworld()).complete()) {
            Spire.test(host.server.overworld());
         }
         Floors.setCleared(host.server, floor - 1);
         SupportPack.check(Floors.start(host, floor), "onto floor %d", floor);
      }
   }

   public static void begin(ServerPlayer host, String id, boolean bursts) {
      name = id;
      burst = bursts;
      READY.clear();
      USED.clear();
      SEEN.clear();
      ticks = busy = casts = deadly = 0;
      heaviest = 0.0F;
      first = -1;
      held = null;
      hold(host);
      MageStage.mana(host, 1.0F);
      if (floor > 0) {
         boss = Floors.mobs(host).stream().filter(DeepBoss.class::isInstance).findFirst().orElse(null);
      } else {
         boss = (Mob)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).create(host.serverLevel());
         boss.moveTo(host.getX(), host.getY(), host.getZ() + 12.0, 180.0F, 0.0F);
         net.neoforged.neoforge.event.EventHooks.finalizeMobSpawn(boss, host.serverLevel(), host.serverLevel().getCurrentDifficultyAt(boss.blockPosition()), MobSpawnType.COMMAND, null);
         host.serverLevel().addFreshEntity(boss);
         if (id.contains("maledictus")) {
            // what he has in the castle for a hunter of level 100
            boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(boss.getAttributeBaseValue(Attributes.MAX_HEALTH) * CitadelSpoils.BOSS_HEALTH[5] / boss.getMaxHealth());
            boss.setHealth(boss.getMaxHealth());
         }
      }
      SupportPack.check(boss != null, "%s stands", id);
   }

   /** While a fight is on, nobody dies in it: what would have killed the Mage, who wears no armour, is counted. */
   public static boolean spares() {
      return boss != null;
   }

   public static void deadly() {
      deadly++;
   }

   public static Vec3 aim() {
      return boss == null ? Vec3.ZERO : boss.getBoundingBox().getCenter();
   }

   /** One tick; true when it is over. */
   public static boolean step(ServerPlayer host) {
      if (boss == null) {
         return true;
      }
      ticks++;
      host.setHealth(host.getMaxHealth());
      boolean done = floor > 0 ? Floors.cleared(host.server) >= floor : boss.isDeadOrDying() || boss.isRemoved();
      if (done || ticks > 20 * (burst ? 90 : 300)) {
         float seconds = (ticks - Math.max(0, first)) / 20.0F;
         SupportPack.check(done, "%s with %s: %s in %.1f s from the first blow (%.0f health, %.0f a second; %.0f left); heaviest loss in a tick %.0f; casts %s; phases seen %s; blows that would have killed the Mage: %d", name, burst ? "blows of a quarter of its health" : "one Attack Mage",
            done ? "falls" : "DOES NOT FALL", seconds, max, (max - Math.max(0.0F, boss.getHealth())) / Math.max(0.05F, seconds), boss.getHealth(), heaviest, USED, SEEN, deadly);
         if (floor == 0 && !boss.isRemoved()) {
            boss.discard();
         }
         boss = null;
         return true;
      }
      heaviest = ticks == 1 ? 0.0F : Math.max(heaviest, last - boss.getHealth());
      last = boss.getHealth();
      max = Math.max(max * (ticks == 1 ? 0.0F : 1.0F), boss.getMaxHealth());
      boolean patient = boss instanceof FirstPatient, risen = patient && ((DeepBoss)boss).form() == FirstPatient.RISEN;
      if (boss instanceof DeepBoss deep) {
         SEEN.merge("form " + deep.form(), 1, (a, b) -> a);
      }
      HallProp tube = null;
      for (HallProp prop : host.serverLevel().getEntitiesOfClass(HallProp.class, boss.getBoundingBox().inflate(80.0))) {
         tube = prop.isAttackable() ? prop : tube;
      }
      if (ticks % 10 == 0) {
         Vec3 to = tube != null ? tube.position() : boss.position();
         double far = tube != null ? 2.0 : risen ? 7.0 : 6.0;
         Vec3 at = new Vec3(to.x, to.y + 0.1, to.z + far);
         host.teleportTo(host.serverLevel(), at.x, at.y, at.z, 180.0F, 0.0F);
      }
      if (ticks < 60 || boss.deathTime > 0) {
         return false;
      }
      if (tube != null) {
         if (ticks % 21 == 0) {
            tube.hurt(host.damageSources().playerAttack(host), 10.0F);
         }
         return false;
      }
      if (risen && ((DeepBoss)boss).act() != FirstPatient.OPEN && held == null) {
         return false;
      }
      float was = boss.getHealth();
      if (burst) {
         if (ticks % 40 == 0) {
            boss.invulnerableTime = 0;
            boss.hurt(spell(host), max * 0.25F);
            USED.merge("blows", 1, Integer::sum);
         }
      } else {
         turn(host);
      }
      if (boss.getHealth() < was && first < 0) {
         first = ticks;
      }
      return false;
   }

   /** The best that is ready and that the mana pays for; nothing else while a spell is being cast. */
   private static void turn(ServerPlayer host) {
      PlayerData data = Sys.data(host);
      if (held != null) {
         busy++;
         int length = Math.max(1, Math.round(held.cast() * 20.0F));
         ResourceLocation id = ResourceLocation.parse(held.id());
         if (held.channel()) {
            int every = Math.max(1, length / held.ticks());
            if (busy % every == 0 && busy / every <= held.ticks()) {
               perform(host, id, "CHANNEL", busy / every / (float)held.ticks());
            }
         }
         if (busy >= length) {
            perform(host, id, "RELEASE", 1.0F);
            READY.put(held.id(), ticks + Math.round(held.cooldown() * 20.0F));
            held = null;
         }
         return;
      }
      host.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, boss.getBoundingBox().getCenter());
      host.setYHeadRot(host.getYRot());
      long now = host.level().getGameTime();
      for (Skills.Skill skill : SKILLS) {
         if ((skill != Skills.Skill.LAST_WORD || data.mana > Sys.maxMana(data) * 0.95F) && Skills.cooldownLeft(data, skill, now) <= 0L && Skills.affords(data, skill) && Skills.cast(host, skill)) {
            USED.merge(skill.id(), 1, Integer::sum);
            return;
         }
      }
      for (String id : SPELLS) {
         Spells.Spell spell = Spells.get(ResourceLocation.parse(id));
         if (spell != null && READY.getOrDefault(id, 0) <= ticks && Spells.mana(data, spell) <= data.mana) {
            held = spell;
            busy = 0;
            USED.merge(id, 1, Integer::sum);
            return;
         }
      }
   }

   private static void hold(ServerPlayer host) {
      try {
         Method write = Class.forName("com.sgexpansion.SpellEngineLink").getDeclaredMethod("write", ItemStack.class, List.class, int.class);
         write.setAccessible(true);
         write.invoke(null, host.getMainHandItem(), java.util.Arrays.stream(SPELLS).map(ResourceLocation::parse).toList(), 8);
         Class<?> source = Class.forName("net.spell_engine.internals.container.SpellContainerSource");
         Field hand = source.getField("MAIN_HAND");
         for (Method m : source.getMethods()) {
            if (m.getName().equals("setDirty") && m.getParameterCount() == 2 && m.getParameterTypes()[1].isInstance(hand.get(null))) {
               m.invoke(null, host, hand.get(null));
            }
         }
         source.getMethod("update", net.minecraft.world.entity.player.Player.class).invoke(null, host);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void perform(ServerPlayer host, ResourceLocation id, String action, float progress) {
      try {
         Object cooldowns = Class.forName("net.spell_engine.internals.casting.SpellCaster$Player").getMethod("getCooldownManager").invoke(host);
         Field entries = cooldowns.getClass().getDeclaredField("entries");
         entries.setAccessible(true);
         ((Map<?, ?>)entries.get(cooldowns)).clear();
         @SuppressWarnings("unchecked")
         ResourceKey<net.minecraft.core.Registry<Object>> key = (ResourceKey<net.minecraft.core.Registry<Object>>)Class.forName("net.spell_engine.api.spell.registry.SpellRegistry").getField("KEY").get(null);
         Object holder = host.registryAccess().registryOrThrow(key).getHolder(id).orElseThrow();
         Object at = Class.forName("net.spell_engine.internals.target.SpellTarget$SearchResult").getConstructor(List.class, Vec3.class).newInstance(List.of(boss), boss.position());
         for (Method m : Class.forName("net.spell_engine.internals.SpellExecution").getMethods()) {
            if (m.getName().equals("performSpell")) {
               m.invoke(null, host.level(), host, holder, at, Class.forName("net.spell_engine.internals.casting.SpellCast$Action").getField(action).get(null), progress);
               return;
            }
         }
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(id + " " + action, e);
      }
   }
}
