package com.sololeveling;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

/**
 * The spells of Spell Engine's mods (Wizards, Paladins, the gear mod's own...), as the System knows them. Each spell's
 * file is read when the world's data loads: its school, its cooldown and how often it lands. From that comes how strong a
 * Mage's is ({@link Spell#factor}), by {@link MageNumbers}. While a spell strikes, {@link #now} says which one and which
 * cast of it, so that a beam of 25 ticks is one cast to the combo, to posture and to the element marks.
 *
 * <p>Nothing here needs Spell Engine: the two mixins that report to this class do nothing without it.
 */
public final class Spells {
   private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
   /** Held spells cast tick after tick; a pause longer than this begins another cast. */
   private static final long SAME_CAST = 20L;

   public enum Element {
      ARCANE(0xB48CFF), FIRE(0xFF8A3C), FROST(0x9FE6FF), LIGHTNING(0xFFF07A), HOLY(0xFFE9A8), OTHER(0xD0D8E8);

      public final int color;

      Element(int color) {
         this.color = color;
      }

      static Element of(String school) {
         return switch (school.substring(school.indexOf(':') + 1)) {
            case "arcane" -> ARCANE;
            case "fire" -> FIRE;
            case "frost" -> FROST;
            case "lightning" -> LIGHTNING;
            case "healing" -> HOLY;
            default -> OTHER;
         };
      }

      /** Whether it leaves a mark and sets others off. */
      boolean marks() {
         return this == ARCANE || this == FIRE || this == FROST || this == LIGHTNING;
      }
   }

   /**
    * One spell. {@code cast} and {@code cooldown} are in seconds; {@code landed} is how many times the caster's power one
    * whole cast does to one target; {@code hits} in how many blows; {@code pays} whether it costs mana.
    * {@code skill}: a move of a melee weapon (right-click), which costs like the System's own skills, not like magic.
    */
   public record Spell(String id, Element element, boolean active, boolean channel, float cast, float cooldown, float landed, int hits, int ticks, boolean pays, boolean skill) {
      /** Cooldown, and the seconds of a held spell. */
      public float wait_() {
         return this.cooldown + (this.channel ? this.cast : 0.0F);
      }

      public boolean quick() {
         return this.wait_() <= 0.0F;
      }

      /** What a whole cast is meant to do on the bench. */
      public float aim() {
         float wait = this.wait_();
         if (wait <= 0.0F) {
            return lerp(this.cast, 1.0F, 1.5F, MageNumbers.QUICK, MageNumbers.QUICK_SLOW);
         }
         return wait < MageNumbers.SHORT_FROM ? lerp(wait, 0.0F, MageNumbers.SHORT_FROM, MageNumbers.QUICK_SLOW, MageNumbers.SHORT)
            : lerp(wait, MageNumbers.SHORT_TO, MageNumbers.LONG_FROM, MageNumbers.SHORT, MageNumbers.LONG);
      }

      /** What a Mage's blow with it is multiplied by, on top of {@link Jobs#SPELL}. */
      public float factor() {
         return !this.active || this.landed <= 0.0F ? MageNumbers.FLOOR
            : Math.max(MageNumbers.FLOOR, this.aim() / (MageNumbers.BENCH * this.landed));
      }

      /** Its mana before the job's discount and Overchannel. */
      public int mana() {
         if (this.skill) {
            return Math.round(lerp(this.cooldown, MageNumbers.SKILL_FROM, MageNumbers.SKILL_TO, MageNumbers.SKILL_MANA, MageNumbers.SKILL_MANA_LONG) / 5.0F) * 5;
         }
         float wait = this.wait_();
         return !this.pays ? 0 : Math.round(wait <= 0.0F ? MageNumbers.MANA_QUICK : wait < MageNumbers.SHORT_FROM
            ? lerp(wait, 0.0F, MageNumbers.SHORT_FROM, MageNumbers.MANA_QUICK, MageNumbers.MANA_SHORT)
            : lerp(wait, MageNumbers.SHORT_TO, MageNumbers.LONG_FROM, MageNumbers.MANA_SHORT, MageNumbers.MANA_LONG));
      }

      private static float lerp(float at, float from, float to, float low, float high) {
         return low + (high - low) * Math.clamp((at - from) / (to - from), 0.0F, 1.0F);
      }
   }

   /** One cast by a hunter: who it has struck, how much posture it took from each, whose mark it set off, whether it is in the combo. */
   static final class Cast {
      long at;
      boolean counted;
      final Map<UUID, Float> posture = new HashMap<>();
      final Map<UUID, Long> marks = new HashMap<>();

      Cast(long at) {
         this.at = at;
      }
   }

   /** The spell striking right now. {@code spell} is null for one the table does not know. */
   record Strike(Spell spell, Cast cast) {
   }

   private static Map<String, Spell> table = Map.of();
   /** Spells that go off without a target: those around their caster, and the moves of melee weapons. */
   private static java.util.Set<String> areas = java.util.Set.of();
   /** A summoned caster's kind, and the spell that summons it. */
   private static Map<String, String> summoners = Map.of();
   /** What a summon that cannot be hurt casts, and the spells that summon such a one. */
   private static Map<String, List<String>> bolts = Map.of();
   private static final Map<UUID, Map<String, Cast>> CASTS = new HashMap<>();
   /** When each hunter last cast anything. */
   private static final Map<UUID, Long> LAST = new HashMap<>();
   private static Strike now;
   /** What a spell that heals makes of its caster's power, once. */
   private static Map<String, Float> heals = Map.of();
   /** What each spell costs, sent by the server: a client does not read the spells' files. */
   private static Map<String, Integer> costs = Map.of();
   private static long toldAt;

   private Spells() {
   }

   public static Spell get(ResourceLocation id) {
      return table.get(id.toString());
   }

   static java.util.Collection<Spell> all() {
      return table.values().stream().sorted(java.util.Comparator.comparing(Spell::id)).toList();
   }

   static Strike now() {
      return now;
   }

   /** While {@code blow} lands, {@link #now} is this spell and cast. */
   static void during(Spell spell, Cast cast, Runnable blow) {
      Strike outer = now;
      now = new Strike(spell, cast);
      try {
         blow.run();
      } finally {
         now = outer;
      }
   }

   /** What a Mage's spell that strikes now is multiplied by. */
   static float mageFactor() {
      return now == null || now.spell == null ? MageNumbers.FLOOR : now.spell.factor();
   }

   // ---------------------------------------------------------------- from the mixins

   /** A hunter casts a spell, or a held one ticks. */
   public static void cast(ServerPlayer player, Holder<?> holder) {
      holder.unwrapKey().ifPresent(key -> cast(player, key.location()));
   }

   static void cast(ServerPlayer player, ResourceLocation id) {
      Spell spell = get(id);
      if (spell == null || !spell.active) {
         return;
      }
      long time = player.level().getGameTime();
      Map<String, Cast> mine = CASTS.computeIfAbsent(player.getUUID(), u -> new HashMap<>());
      LAST.put(player.getUUID(), time);
      Cast last = mine.get(spell.id);
      if (last != null && spell.channel && time - last.at <= SAME_CAST) {
         last.at = time;
      } else {
         mine.put(spell.id, new Cast(time));
      }
   }

   /** A spell's blow: while it lands, {@link #now} is that spell. */
   public static boolean strike(Entity target, DamageSource source, float amount, Operation<Boolean> hurt, LivingEntity caster, Holder<?> holder, boolean lent) {
      String id = holder.unwrapKey().map(key -> key.location().toString()).orElse("");
      ServerPlayer hunter = caster instanceof ServerPlayer player ? player : null;
      if (hunter == null && caster instanceof OwnableEntity summon && summon.getOwner() instanceof ServerPlayer owner) {
         hunter = owner;
         // a summon casts its spell's bolts: they are that spell's
         id = summoners.getOrDefault(BuiltInRegistries.ENTITY_TYPE.getKey(caster.getType()).toString(), id);
         // the Frost Elemental strikes in its own name, with none of its Mage's strength
         if (source.getEntity() == caster && target != owner && Jobs.of(Sys.data(owner)) == Jobs.Job.MAGE) {
            source = new DamageSource(source.typeHolder(), caster, owner);
         }
      }
      if (hunter == null) {
         return hurt.call(target, source, amount);
      }
      Map<String, Cast> casts = CASTS.getOrDefault(hunter.getUUID(), Map.of());
      if (lent) {
         id = summoned(id, casts);
      }
      Strike outer = now;
      Spell spell = table.get(id);
      Cast cast = casts.get(id);
      now = new Strike(spell, cast == null ? new Cast(hunter.level().getGameTime()) : cast);
      try {
         return hurt.call(target, source, amount);
      } finally {
         now = outer;
      }
   }

   /**
    * A summon that cannot be hurt (the Hydra, the emitters of the Barrage) casts its bolts in its owner's own name, so they looked
    * like quick spells of the hunter's: each with that spell's far larger factor and a step of the combo. They are the summoning
    * spell's, the one cast last if several summon with the same bolt.
    */
   static String summoned(String bolt, Map<String, Cast> casts) {
      String best = bolt;
      long at = Long.MIN_VALUE;
      for (String id : bolts.getOrDefault(bolt, List.of())) {
         Cast cast = casts.get(id);
         if (cast != null && cast.at > at || at == Long.MIN_VALUE && best.equals(bolt)) {
            best = id;
            at = cast == null ? Long.MIN_VALUE : cast.at;
         }
      }
      return best;
   }

   /** A summon's own blow, not one of its spells: in a Mage's service it is of the summoning spell and its school, as its bolts are. */
   public static boolean fist(net.minecraft.world.entity.Mob summon, Entity target, DamageSource source, float amount, Operation<Boolean> hurt) {
      String id = summoners.isEmpty() ? null : summoners.get(BuiltInRegistries.ENTITY_TYPE.getKey(summon.getType()).toString());
      Spell spell = id == null ? null : table.get(id);
      if (spell == null || !(summon instanceof OwnableEntity owned) || !(owned.getOwner() instanceof ServerPlayer owner) || target == owner || Jobs.of(Sys.data(owner)) != Jobs.Job.MAGE) {
         return hurt.call(target, source, amount);
      }
      var type = summon.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
         .getHolder(ResourceLocation.fromNamespaceAndPath("spell_power", spell.element.name().toLowerCase(java.util.Locale.ROOT)));
      DamageSource magic = type.isEmpty() ? source : new DamageSource(type.get(), summon, owner);
      Cast cast = CASTS.getOrDefault(owner.getUUID(), Map.of()).get(id);
      Strike outer = now;
      now = new Strike(spell, cast == null ? new Cast(owner.level().getGameTime()) : cast);
      try {
         return hurt.call(target, magic, amount);
      } finally {
         now = outer;
      }
   }

   /** A spell heals: a Support Mage's by a share of the target's health, an Attack Mage's by half of what it did. */
   public static void heal(LivingEntity target, float amount, Operation<Void> heal, LivingEntity caster, Holder<?> holder) {
      ServerPlayer healer = caster instanceof ServerPlayer player ? player : caster instanceof OwnableEntity summon && summon.getOwner() instanceof ServerPlayer owner ? owner : null;
      if (healer == null || !(target instanceof ServerPlayer friend) || Jobs.of(Sys.data(healer)) != Jobs.Job.MAGE) {
         heal.call(target, amount);
         return;
      }
      String id = holder.unwrapKey().map(key -> key.location().toString()).orElse("");
      float given = Support.spellHeal(healer, friend, id, amount, heals.getOrDefault(id, 0.0F));
      if (Support.is(Sys.data(healer))) {
         Support.mend(healer, friend, given, x -> heal.call(target, x));
      } else {
         heal.call(target, given);
      }
   }

   // ---------------------------------------------------------------- the table

   static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimplePreparableReloadListener<Map<String, JsonObject>>() {
         @Override
         protected Map<String, JsonObject> prepare(ResourceManager manager, ProfilerFiller profiler) {
            Map<String, JsonObject> files = new HashMap<>();
            for (Map.Entry<ResourceLocation, Resource> file : manager.listResources("spell", path -> path.getPath().endsWith(".json")).entrySet()) {
               String path = file.getKey().getPath();
               try (Reader reader = file.getValue().openAsReader()) {
                  files.put(file.getKey().getNamespace() + ":" + path.substring("spell/".length(), path.length() - ".json".length()), GsonHelper.parse(reader));
               } catch (Exception e) {
                  LOG.warn("Could not read the spell {}", file.getKey(), e);
               }
            }
            return files;
         }

         @Override
         protected void apply(Map<String, JsonObject> files, ResourceManager manager, ProfilerFiller profiler) {
            load(files);
            LOG.info("Spells: {} in the table, {} of them cast by hand", table.size(), table.values().stream().filter(Spell::active).count());
         }
      });
   }

   static void load(Map<String, JsonObject> files) {
      Map<String, Spell> spells = new HashMap<>();
      Map<String, String> summons = new HashMap<>();
      Map<String, Float> healing = new HashMap<>();
      Map<String, List<String>> lent = new HashMap<>();
      java.util.Set<String> around = new java.util.HashSet<>();
      files.forEach((id, file) -> {
         try {
            spells.put(id, read(id, file));
            if (GsonHelper.getAsString(child(file, "target"), "type", "").equals("AREA") || melee(id, file) && !GsonHelper.getAsBoolean(child(child(file, "target"), "aim"), "required", false)) {
               around.add(id);
            }
            for (JsonElement impact : list(file, "impacts")) {
               JsonObject action = child(impact.getAsJsonObject(), "action");
               if (GsonHelper.getAsString(action, "type", "").equals("HEAL")) {
                  healing.merge(id, GsonHelper.getAsFloat(child(action, "heal"), "spell_power_coefficient", 1.0F), Float::sum);
               }
               JsonObject summon = child(child(impact.getAsJsonObject(), "action"), "summon");
               if (summon.has("entity_type_id")) {
                  summons.put(GsonHelper.getAsString(summon, "entity_type_id"), id);
                  JsonObject behaviour = child(summon, "behaviour");
                  if (!GsonHelper.getAsBoolean(behaviour, "is_attackable", true)) {
                     for (JsonElement deed : list(behaviour, "actions")) {
                        String bolt = GsonHelper.getAsString(child(deed.getAsJsonObject(), "spell_cast"), "spell_id", "");
                        if (!bolt.isEmpty()) {
                           lent.computeIfAbsent(bolt, b -> new java.util.ArrayList<>()).add(id);
                        }
                     }
                  }
               }
            }
         } catch (RuntimeException e) {
            LOG.warn("The spell {} is not understood", id, e);
         }
      });
      table = Map.copyOf(spells);
      areas = java.util.Set.copyOf(around);
      summoners = Map.copyOf(summons);
      bolts = Map.copyOf(lent);
      heals = Map.copyOf(healing);
   }

   private static JsonObject child(JsonObject from, String name) {
      return from.has(name) && from.get(name).isJsonObject() ? from.getAsJsonObject(name) : new JsonObject();
   }

   private static JsonArray list(JsonObject from, String name) {
      return from.has(name) && from.get(name).isJsonArray() ? from.getAsJsonArray(name) : new JsonArray();
   }

   /** The moves of melee weapons (Swift Strikes, Flurry, ...) and the rogue and warrior skills. */
   private static boolean melee(String id, JsonObject file) {
      return id.startsWith("rogues:") || GsonHelper.getAsString(file, "school", "").startsWith("spell_power:physical_melee");
   }

   /** Reads one spell's file. What it does to one target: its coefficients, times the seconds of a beam, the ticks of a cloud or its missiles. */
   static Spell read(String id, JsonObject file) {
      boolean active = file.has("active") && GsonHelper.getAsString(file, "type", "ACTIVE").equals("ACTIVE");
      JsonObject cast = child(child(file, "active"), "cast");
      float seconds = GsonHelper.getAsFloat(cast, "duration", 0.0F);
      boolean channel = GsonHelper.getAsString(cast, "type", "").equals("CHANNEL");
      int ticks = channel ? Math.max(1, GsonHelper.getAsInt(child(cast, "channel"), "ticks", 1)) : 1;
      float cooldown = GsonHelper.getAsFloat(child(child(file, "cost"), "cooldown"), "duration", 0.0F);
      float once = 0.0F;
      for (JsonElement impact : list(file, "impacts")) {
         JsonObject action = child(impact.getAsJsonObject(), "action");
         if (GsonHelper.getAsString(action, "type", "").equals("DAMAGE")) {
            once += GsonHelper.getAsFloat(child(action, "damage"), "spell_power_coefficient", 1.0F);
         }
      }
      JsonObject deliver = child(file, "deliver");
      int blows = 1;
      switch (GsonHelper.getAsString(deliver, "type", "")) {
         case "CLOUD" -> {
            JsonObject cloud = list(deliver, "clouds").isEmpty() ? child(deliver, "cloud") : list(deliver, "clouds").get(0).getAsJsonObject();
            blows = (int)(GsonHelper.getAsFloat(cloud, "time_to_live_seconds", 0.0F) * 20.0F / Math.max(1, GsonHelper.getAsInt(cloud, "impact_tick_interval", 5)));
         }
         case "PROJECTILE" -> blows = 1 + GsonHelper.getAsInt(child(child(deliver, "projectile"), "launch_properties"), "extra_launch_count", 0);
         case "METEOR" -> blows = 1 + GsonHelper.getAsInt(child(child(deliver, "meteor"), "launch_properties"), "extra_launch_count", 0);
         default -> {
         }
      }
      blows = Math.max(1, blows);
      // a held spell's coefficient is a second's worth
      float landed = MageNumbers.LANDED.getOrDefault(id, once * blows * (channel ? seconds : 1.0F));
      Element element = Element.of(GsonHelper.getAsString(file, "school", ""));
      // every spell of magic, and any other that asked for a rune
      boolean pays = active && (element != Element.OTHER || rune(GsonHelper.getAsString(child(child(file, "cost"), "item"), "id", "")));
      return new Spell(id, element, active, channel, seconds, cooldown, landed, blows * ticks, ticks, pays, active && !pays && melee(id, file));
   }

   // ---------------------------------------------------------------- mana

   /** A rune stone: what the spell mods ask for a spell, and mana stands for here. Arrows and the like stay. */
   public static boolean rune(String item) {
      return item.contains("rune");
   }

   /** What a spell costs this hunter now. */
   static int mana(PlayerData data, Spell spell) {
      return cost(data, spell.mana());
   }

   private static int cost(PlayerData data, int base) {
      float full = base;
      if (base > MageNumbers.MANA_QUICK && Jobs.of(data) == Jobs.Job.MAGE && !Support.is(data)) {
         full = MageNumbers.MANA_QUICK + (base - MageNumbers.MANA_QUICK) * Math.max(1.0F, Sys.maxMana(data) / MageNumbers.MANA_POOL);
      }
      return Math.round(full * Jobs.manaCostFactor(data)) * (Mage.overchannelled(data) ? MageNumbers.OVERCHANNEL_MANA : 1);
   }

   /** The same by its id, on either side; 0 for a spell that costs none. */
   public static int mana(Player player, ResourceLocation id) {
      Spell spell = player instanceof ServerPlayer ? get(id) : null;
      return cost(Sys.data(player), player instanceof ServerPlayer ? spell == null ? 0 : spell.mana() : costs.getOrDefault(id.toString(), 0));
   }

   static Map<String, Integer> costTable() {
      Map<String, Integer> all = new HashMap<>();
      table.values().stream().filter(s -> s.mana() > 0).forEach(s -> all.put(s.id, s.mana()));
      return all;
   }

   /** On the client: the server's list. */
   static void costTable(Map<String, Integer> all) {
      costs = Map.copyOf(all);
   }

   /**
    * Whether a cast is refused for want of mana. Asked on both sides when it begins, and on the server again on every tick of
    * a held spell, which pays as it goes: one that has run dry is let go of, as if the hunter had.
    */
   public static boolean refused(Player player, ResourceLocation id) {
      int cost = player.getAbilities().instabuild || ending ? 0 : mana(player, id);
      if (cost <= 0) {
         return false;
      }
      PlayerData data = Sys.data(player);
      if (!(player instanceof ServerPlayer hunter)) {
         if (data.mana >= cost) {
            return false;
         }
         long time = System.currentTimeMillis();
         if (time - toldAt > 600L) {
            toldAt = time;
            Sys.overlay(player, Component.translatable("spell.solo_leveling.no_mana", Component.translatable(nameKey(id)), cost, (int)data.mana).withColor(0xFF8C9C));
            player.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6F, 0.6F);
         }
         return true;
      }
      long time = player.level().getGameTime();
      Spell spell = get(id);
      Cast last = CASTS.getOrDefault(player.getUUID(), Map.of()).get(spell.id);
      if (spell.channel && last != null && time - last.at <= SAME_CAST) {
         if (data.mana >= share(data, spell)) {
            return false;
         }
         Sys.overlay(player, Component.translatable("spell.solo_leveling.dry").withColor(0xFF8C9C));
         letGo(hunter, id);
         return true;
      }
      // everything comes at once under Overchannel: not a dozen in one breath
      return data.mana < cost || Mage.overchannelled(data) && !spell.channel && time - LAST.getOrDefault(player.getUUID(), -100L) < MageNumbers.OVERCHANNEL_GAP;
   }

   private static float share(PlayerData data, Spell spell) {
      return spell.channel ? mana(data, spell) / (float)spell.ticks : mana(data, spell);
   }

   /**
    * A spell has gone off (or a held one ticked): pay for it. {@code done} is false for one that found nothing to aim at; but
    * Spell Engine says so of every spell around the caster too, and those always go off.
    */
   public static void pay(ServerPlayer player, Holder<?> holder, boolean done) {
      Spell spell = holder.unwrapKey().map(key -> get(key.location())).orElse(null);
      if (spell == null || !done && !areas.contains(spell.id) || player.getAbilities().instabuild) {
         return;
      }
      PlayerData data = Sys.data(player);
      float cost = share(data, spell);
      if (cost > 0.0F) {
         data.mana = Math.max(0.0F, data.mana - cost);
         player.syncData(SoloLeveling.DATA);
      }
   }

   public static String nameKey(ResourceLocation id) {
      return "spell." + id.getNamespace() + "." + id.getPath() + ".name";
   }

   private static boolean ending;

   /** Ends a held spell the way letting go of the key does, so that its cooldown begins. */
   private static void letGo(ServerPlayer player, ResourceLocation id) {
      ending = true;
      try {
         Object interactor = player.getClass().getMethod("getInteractor").invoke(player);
         Object aimed = interactor.getClass().getMethod("latestSnapshot", ResourceLocation.class).invoke(interactor, id);
         if (aimed == null) {
            interactor.getClass().getMethod("requestClear").invoke(interactor);
         } else {
            interactor.getClass().getMethod("requestEnd", ResourceLocation.class, aimed.getClass()).invoke(interactor, id, aimed);
         }
      } catch (ReflectiveOperationException | LinkageError e) {
         LOG.warn("Could not end the held spell {}", id, e);
      } finally {
         ending = false;
      }
   }

   /** The skill this client was last allowed to cast: Charge and Shadow Step, say, share the body's animation (SkillHands). */
   public static String lastTried = "";

   private static Object none;

   /** Spell Engine's "no cast", which says nothing to the hunter: we have. */
   public static Object noCast() {
      if (none == null) {
         try {
            none = Class.forName("net.spell_engine.internals.casting.SpellCast$Attempt").getMethod("none").invoke(null);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Spell Engine has no empty attempt", e);
         }
      }
      return none;
   }

   // ---------------------------------------------------------------- posture

   /** The part of a blow's posture this cast may still take from the target: a fifth of it in all, a tenth for a quick spell. */
   static float posture(LivingEntity target, float amount) {
      Strike strike = now;
      boolean quick = strike.spell == null || strike.spell.quick();
      float most = Combat.maxPosture(target) * (quick ? MageNumbers.POSTURE_QUICK : MageNumbers.POSTURE);
      float before = strike.cast.posture.getOrDefault(target.getUUID(), 0.0F);
      float now = Math.clamp(amount, 0.0F, Math.max(0.0F, most - before));
      strike.cast.posture.put(target.getUUID(), before + now);
      return now;
   }

   @SubscribeEvent
   public static void onDatapack(OnDatapackSyncEvent event) {
      Net.SpellCosts all = new Net.SpellCosts(costTable());
      event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, all));
   }

   private static java.lang.reflect.Method known;
   private static boolean lookedForKnown;

   /** How many staff spells a hunter knows, kept as {@code spell.learned} for quests; the gear mod holds the list itself. */
   @SubscribeEvent
   public static void onTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) {
         return;
      }
      if (!lookedForKnown) {
         lookedForKnown = true;
         try {
            known = Class.forName("com.sgexpansion.StaffMagic").getMethod("known", Player.class);
         } catch (ReflectiveOperationException | LinkageError e) {
            known = null;
         }
      }
      if (known == null) {
         return;
      }
      try {
         int count = ((java.util.List<?>)known.invoke(null, player)).size();
         if (Sys.data(player).num("spell.learned") != count) {
            Sys.data(player).num("spell.learned", count);
            player.syncData(SoloLeveling.DATA);
         }
      } catch (ReflectiveOperationException e) {
         known = null;
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      CASTS.remove(event.getEntity().getUUID());
      LAST.remove(event.getEntity().getUUID());
   }
}
