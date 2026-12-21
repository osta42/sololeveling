package com.sololeveling;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Hunter milestones as hidden advancements, for the quest book (FTB Quests; owner's quiz, 2026-12-21, docs/QUESTS.md)
 * to watch with advancement tasks. Every few seconds each hunter's saved progress is read and any milestone now true is
 * awarded. They have no display, so the game shows no toast, chat line or advancement-screen entry: the book is where
 * they show. Advancements live in {@code data/solo_leveling/advancement/milestone/<id>.json}, one impossible criterion
 * ({@code done}) each, and are only ever awarded from here.
 */
public final class Milestones {
   private Milestones() {
   }

   public record Milestone(String id, Predicate<ServerPlayer> reached) {
   }

   static PlayerData d(ServerPlayer player) {
      return Sys.data(player);
   }

   static int land(ServerPlayer player) {
      return Ores.landLevel(player.level(), player.blockPosition());
   }

   public static final List<Milestone> ALL = List.of(
      level(5), level(10), level(20), level(30), level(40), level(60), level(85), level(100),
      new Milestone("stats_spent", p -> Sys.spent(d(p)) > 0),
      new Milestone("skill_learned", p -> {
         for (Skills.Skill skill : Skills.Skill.values()) {
            // any skill the hunter can use: general skills unlock by level and never set "learned" (boss scrolls only), so
            // the Awakening chapter stopped here until a raid boss dropped a scroll (QC 2026-12-21)
            if (Skills.unlocked(d(p), skill)) {
               return true;
            }
         }
         return false;
      }),
      new Milestone("job_chosen", p -> Jobs.of(d(p)) != Jobs.Job.NONE),
      rank(Rank.D), rank(Rank.C), rank(Rank.B), rank(Rank.A), rank(Rank.S),
      new Milestone("daily_quest", p -> d(p).num("quest.claimed") == 1),
      new Milestone("party_joined", p -> Party.of(p) != null),
      new Milestone("hunt_done", p -> d(p).num("hunt.count") > 0),
      new Milestone("gate_cleared", p -> d(p).num("gate.cleared") > 0),
      new Milestone("raid_cleared", p -> d(p).num("raid.cleared") > 0),
      new Milestone("sealed_gate_cleared", p -> d(p).num("sgate.cleared") > 0),
      land(10), land(30), land(60), land(85), land(100),
      new Milestone("mistward", p -> d(p).num("mistward") > 0),
      // also by standing inside the wall: the guide only reaches its fog step after a raid and level 85, and the book's
      // "Through the Fog" should tick for a hunter who simply walks in (not under the self-tests, whose world sits on the centre)
      new Milestone("fog_passed", p -> d(p).num("guide.step") > Guide.Step.FOG.ordinal()
         || Guide.enabled && !p.isSpectator() && p.level().dimension() == net.minecraft.world.level.Level.OVERWORLD
            && Rings.distance(p.serverLevel(), p.getX(), p.getZ()) <= Guide.PAST_FOG),
      new Milestone("camp_secured", p -> d(p).num("guide.camps") > 0 || d(p).num("guide.step") > Guide.Step.CAMP.ordinal()),
      new Milestone("spire_entered", p -> Guide.inSpire.test(p) || d(p).num("guide.step") >= Guide.DONE),
      spire(10), spire(20), spire(30), spire(40),
      new Milestone("graded_material", p -> d(p).num("grade.got") > 0),
      new Milestone("refined", p -> d(p).num("refinery.used") > 0),
      camps(3), camps(10), camps(28),
      raid(Families.Family.UNDEAD), raid(Families.Family.BEASTS), raid(Families.Family.CONSTRUCTS), raid(Families.Family.DRAKES),
      raid(Families.Family.FROST), raid(Families.Family.FLAME), raid(Families.Family.FOREST), raid(Families.Family.VOID));

   static Milestone camps(int n) {
      // camps.secured is the lifetime count (Guide.campSecured, since 2.34.2); guide.camps covers camps secured before that
      return new Milestone("camps_" + n, p -> Math.max(d(p).num("camps.secured"), d(p).num("guide.camps")) >= n);
   }

   static Milestone raid(Families.Family f) {
      return new Milestone("raid_" + f.id(), p -> d(p).num("raid.cleared." + f.id()) > 0);
   }

   static Milestone level(int n) {
      return new Milestone("level_" + n, p -> d(p).level >= n);
   }

   static Milestone rank(Rank r) {
      return new Milestone("rank_" + r.name().toLowerCase(java.util.Locale.ROOT), p -> Sys.rank(d(p)).ordinal() >= r.ordinal());
   }

   static Milestone land(int n) {
      return new Milestone("land_" + n, p -> land(p) >= n);
   }

   static Milestone spire(int floor) {
      return new Milestone("spire_" + floor, p -> Floors.cleared(p) >= floor);
   }

   public static ResourceLocation id(Milestone m) {
      return ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "milestone/" + m.id());
   }

   /** Awards every milestone this hunter has reached; returns how many were new. */
   public static int check(ServerPlayer player) {
      int awarded = 0;
      for (Milestone m : ALL) {
         AdvancementHolder holder = player.server.getAdvancements().get(id(m));
         if (holder == null || player.getAdvancements().getOrStartProgress(holder).isDone()) {
            continue;
         }
         boolean reached;
         try {
            reached = m.reached().test(player);
         } catch (RuntimeException e) {
            reached = false;
         }
         if (reached && player.getAdvancements().award(holder, "done")) {
            awarded++;
         }
      }
      return awarded;
   }

   @SubscribeEvent
   static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 100 == 37) {
         check(player);
      }
   }

   /**
    * The quest book on first join (owner's quiz, 2026-12-21, docs/QUESTS.md): FTB Quests' book, once per hunter, when
    * FTB Quests is installed. Saved as {@code questbook.given}.
    */
   @SubscribeEvent
   static void onJoin(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || Sys.data(player).num("questbook.given") > 0) {
         return;
      }
      var book = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("ftbquests", "book"));
      if (book.isPresent()) {
         Sys.data(player).num("questbook.given", 1);
         net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(book.get());
         if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
         }
      }
   }
}
