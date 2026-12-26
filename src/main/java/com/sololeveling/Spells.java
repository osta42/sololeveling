package com.sololeveling;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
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
         return this == ARCANE || this == FIRE || this == FROST;
      }
   }

   /**
    * One spell. {@code cast} and {@code cooldown} are in seconds; {@code landed} is how many times the caster's power one
    * whole cast does to one target; {@code hits} in how many blows.
    */
   public record Spell(String id, Element element, boolean active, boolean channel, float cast, float cooldown, float landed, int hits, int ticks) {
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
   /** A summoned caster's kind, and the spell that summons it. */
   private static Map<String, String> summoners = Map.of();
   private static final Map<UUID, Map<String, Cast>> CASTS = new HashMap<>();
   private static Strike now;

   private Spells() {
   }

   public static Spell get(ResourceLocation id) {
      return table.get(id.toString());
   }

   static Strike now() {
      return now;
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
      Cast last = mine.get(spell.id);
      if (last != null && spell.channel && time - last.at <= SAME_CAST) {
         last.at = time;
      } else {
         mine.put(spell.id, new Cast(time));
      }
   }

   /** A spell's blow: while it lands, {@link #now} is that spell. */
   public static boolean strike(Entity target, DamageSource source, float amount, Operation<Boolean> hurt, LivingEntity caster, Holder<?> holder) {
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
      Strike outer = now;
      Spell spell = table.get(id);
      Cast cast = CASTS.getOrDefault(hunter.getUUID(), Map.of()).get(id);
      now = new Strike(spell, cast == null ? new Cast(hunter.level().getGameTime()) : cast);
      try {
         return hurt.call(target, source, amount);
      } finally {
         now = outer;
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
      files.forEach((id, file) -> {
         try {
            spells.put(id, read(id, file));
            for (JsonElement impact : list(file, "impacts")) {
               JsonObject summon = child(child(impact.getAsJsonObject(), "action"), "summon");
               if (summon.has("entity_type_id")) {
                  summons.put(GsonHelper.getAsString(summon, "entity_type_id"), id);
               }
            }
         } catch (RuntimeException e) {
            LOG.warn("The spell {} is not understood", id, e);
         }
      });
      table = Map.copyOf(spells);
      summoners = Map.copyOf(summons);
   }

   private static JsonObject child(JsonObject from, String name) {
      return from.has(name) && from.get(name).isJsonObject() ? from.getAsJsonObject(name) : new JsonObject();
   }

   private static JsonArray list(JsonObject from, String name) {
      return from.has(name) && from.get(name).isJsonArray() ? from.getAsJsonArray(name) : new JsonArray();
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
      return new Spell(id, Element.of(GsonHelper.getAsString(file, "school", "")), active, channel, seconds, cooldown, landed, blows * ticks, ticks);
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      CASTS.remove(event.getEntity().getUUID());
   }
}
