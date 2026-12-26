package com.sololeveling;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Special moves for creatures of other mods, by their job (docs/MOB-OVERHAUL.md, sections 5 and 6), added round what they do of
 * their own. Which creature has which job stands in {@code data/solo_leveling/mob_jobs.json}. Each job is one class, {@code Job*}.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class MobJobs {
   /** One move going on. */
   public interface Act {
      /** One tick; {@code age} begins at 0. False ends it. */
      boolean tick(int age);

      /** It is over, by itself or broken off (stagger, death, no target): put everything back. */
      default void stop() {
      }
   }

   public interface Job {
      /** Begins a move against this hunter now, or null if this is not the moment. Asked at most every half second. */
      Act begin(Mob mob, ServerPlayer target, ServerLevel level);

      /** Between moves, every half second: how it walks. Leave the game's own way alone if there is nothing to add. */
      default void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      }

      /** Ticks until it may begin again. */
      default int rest(Mob mob) {
         return 120 + mob.getRandom().nextInt(80);
      }
   }

   public enum Kind {
      GRAB(new JobGrab()), PICK(new JobPick()), FLANK(new JobFlank()), SHOOT(new JobShoot()), LEAP(new JobLeap()), CHARGE(new JobCharge()), BURROW(new JobBurrow()), FLY(new JobFly()),
      SWIM(new JobSwim()), GUARD(new JobGuard()), CAST(new JobCast()), BURST(new JobBurst()), BOSS(new JobBoss());

      final Job job;

      Kind(Job job) {
         this.job = job;
      }
   }

   private static final class Doing {
      Act act;
      Job job;
      int age;
      long next;
   }

   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "mob_jobs.json");
   private static Map<ResourceLocation, Kind> kinds = Map.of();
   private static final Map<Mob, Doing> DOING = new WeakHashMap<>();

   private MobJobs() {
   }

   public static Kind of(Mob mob) {
      return kinds.get(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()));
   }

   /** Whether it is in the middle of a move. */
   public static boolean busy(Mob mob) {
      Doing doing = DOING.get(mob);
      return doing != null && doing.act != null;
   }

   /** This creature's plain blow before armour, times a share: what a move should do. The Citadel's have their rank's. */
   public static float power(Mob mob, float share) {
      if (CitadelSpoils.ours(mob) && !CitadelSpoils.boss(mob)) {
         return (float)CitadelSpoils.roomBlow(mob) * share;
      }
      var attack = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
      // some mods' creatures have no attack of their own: an ordinary monster's at that level
      return (float)Math.max(attack == null ? 0.0 : attack.getValue(), 3.0 * (1.0 + Mobs.monsterDamage(Math.max(1, Mobs.level(mob))))) * share;
   }

   private static void end(Mob mob, Doing doing) {
      if (doing.act != null) {
         Act act = doing.act;
         doing.act = null;
         doing.next = mob.level().getGameTime() + doing.job.rest(mob);
         act.stop();
      }
   }

   @SubscribeEvent
   public static void onTick(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof Mob mob) || mob instanceof DeepBoss || !(mob.level() instanceof ServerLevel level)) {
         return;
      }
      try {
         tick(mob, level);
      } catch (RuntimeException e) {
         // one creature's mistake must not stop the world: it fights on as its own mod made it
         LOG.error("The move of {} failed: it gets no more", BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()), e);
         Doing doing = DOING.computeIfAbsent(mob, m -> new Doing());
         doing.act = null;
         doing.next = Long.MAX_VALUE;
      }
   }

   private static void tick(Mob mob, ServerLevel level) {
      Doing doing = DOING.get(mob);
      if (doing != null && doing.act != null) {
         if (!mob.isAlive() || Combat.staggered(mob) || !(mob.getTarget() instanceof ServerPlayer)) {
            end(mob, doing);
         } else if (!doing.act.tick(doing.age++)) {
            end(mob, doing);
         }
         return;
      }
      if ((mob.tickCount + mob.getId()) % 10 != 0 || !mob.isAlive() || mob.isNoAi() || !(mob.getTarget() instanceof ServerPlayer target) || !Fight.fair(target) || Combat.staggered(mob)) {
         return;
      }
      Job own = MobRules.citadel() && CitadelSpoils.ours(mob) ? CitadelMoves.of(mob) : null;
      Kind kind = own != null ? null : of(mob);
      if (own == null && (kind == null || !MobRules.jobs() || Mobs.level(mob) < Fight.FROM)) {
         return;
      }
      Job job = own != null ? own : kind.job;
      if (doing == null) {
         doing = new Doing();
         // not all at once the moment they see somebody
         doing.next = level.getGameTime() + 30 + mob.getRandom().nextInt(60);
         DOING.put(mob, doing);
      }
      job.roam(mob, target, level);
      if (level.getGameTime() < doing.next) {
         return;
      }
      int group = 1, busy = 0;
      for (Mob other : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(20.0, 8.0, 20.0), other -> other != mob && other.isAlive() && other.getTarget() instanceof ServerPlayer)) {
         group++;
         busy += busy(other) ? 1 : 0;
      }
      if (busy >= (group + 2) / 3) {
         return;
      }
      Act act = job.begin(mob, target, level);
      if (act != null) {
         doing.act = act;
         doing.job = job;
         doing.age = 0;
      }
   }

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimplePreparableReloadListener<JsonObject>() {
         @Override
         protected JsonObject prepare(ResourceManager manager, ProfilerFiller profiler) {
            try (Reader reader = manager.openAsReader(FILE)) {
               return GsonHelper.parse(reader);
            } catch (Exception e) {
               LOG.error("Could not read {}: no creature has a job", FILE, e);
               return new JsonObject();
            }
         }

         @Override
         protected void apply(JsonObject file, ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, Kind> next = new HashMap<>();
            for (Kind kind : Kind.values()) {
               if (file.has(kind.name().toLowerCase(Locale.ROOT))) {
                  for (JsonElement one : file.getAsJsonArray(kind.name().toLowerCase(Locale.ROOT))) {
                     ResourceLocation id = ResourceLocation.tryParse(one.getAsString());
                     if (id != null) {
                        next.put(id, kind);
                     }
                  }
               }
            }
            kinds = next;
         }
      });
   }
}
