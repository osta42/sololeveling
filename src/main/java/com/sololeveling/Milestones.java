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
 * ({@code done}) each, and are only ever awarded from here ({@link #award} for deeds that leave no trace in the progress).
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

   /** The Lords of the ash by the names they are remembered by; not the Cortege, which comes after them all, nor the valley's captains. */
   static final List<String> LORDS = List.of("crake", "vael", "morrow", "cairn", "ignace", "veda");

   /** The captains of the valley's four roads, by the names they are remembered by; the other two come with their places. */
   static final List<String> CAPTAINS = List.of("gate-sergeant", "choirmaster");

   public static final List<Milestone> ALL = List.of(
      level(5), level(10), level(20), level(30), level(40), level(50), level(60), level(80), level(85), level(100), level(120), level(150),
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
      spire(1), spire(2), spire(3), spire(4), spire(5), spire(6), spire(7), spire(8), spire(9), spire(10),
      spire(11), spire(12), spire(13), spire(14), spire(15), spire(16), spire(17), spire(18), spire(19), spire(20),
      // the story and the optional trials (docs/STORY.md, 2.67.0)
      new Milestone("awake", p -> true),
      citadel(0, "warden"), citadel(1, "paladin"), citadel(2, "aptrgangr"), citadel(3, "apostle"), citadel(4, "abomination"), citadel(5, "maledictus"),
      new Milestone("citadel_cleared", p -> citadel(p) == 63),
      count("floor_solo", "floor.solo", 1), count("floor_swift", "floor.swift", 1), count("floor_together", "floor.together", 1),
      count("solo_surgeon", "floor.solo.10", 1), count("solo_patient", "floor.solo.20", 1),
      job(Jobs.Job.BLADE_DANCER), job(Jobs.Job.BERSERKER), job(Jobs.Job.MAGE), job(Jobs.Job.RANGER), job(Jobs.Job.GUARDIAN),
      count("grade_a", "grade.best", Rank.A.ordinal()), count("grade_s", "grade.best", Rank.S.ordinal()),
      count("streak_7", "quest.streak", 7), count("hunts_10", "hunt.count", 10), count("gates_10", "gate.cleared", 10), count("sealed_5", "sgate.cleared", 5),
      kinds(8), kinds(24), kinds(48), new Milestone("gate_s", p -> GateRecord.kinds(d(p), Rank.S) > 0), count("gate_found", "sgate.found", 1),
      count("raids_10", "raid.cleared", 10), count("raids_50", "raid.cleared", 50),
      new Milestone("stat_100", p -> d(p).rank(Stat.STRENGTH) >= 100 || d(p).rank(Stat.VITALITY) >= 100 || d(p).rank(Stat.AGILITY) >= 100
         || d(p).rank(Stat.INTELLIGENCE) >= 100 || d(p).rank(Stat.PERCEPTION) >= 100),
      new Milestone("skill_10", p -> java.util.Arrays.stream(Skills.Skill.values()).anyMatch(s -> Skills.level(d(p), s) >= Skills.MAX_LEVEL)),
      new Milestone("boss_skill", p -> java.util.Arrays.stream(Skills.Skill.values()).anyMatch(s -> s.source == Skills.Source.BOSS && Skills.unlocked(d(p), s))),
      trade(Work.Trade.MINING), trade(Work.Trade.LOGGING), trade(Work.Trade.FARMING), trade(Work.Trade.FISHING), trade(Work.Trade.COOKING), trade(Work.Trade.SMITHING), trade(Work.Trade.TAMING),
      // magic under Silent Gear (docs/MAGIC.md): a job rune in hand or in a piece, a spell learned from a scroll
      new Milestone("job_rune", OldGear::hasJobRune),
      new Milestone("spell_learned", OldGear::hasLearnedSpell),
      new Milestone("graded_material", p -> d(p).num("grade.got") > 0),
      new Milestone("refined", p -> d(p).num("refinery.used") > 0),
      camps(3), camps(10), camps(20),
      raid(Families.Family.UNDEAD), raid(Families.Family.BEASTS), raid(Families.Family.CONSTRUCTS), raid(Families.Family.DRAKES),
      raid(Families.Family.FROST), raid(Families.Family.FLAME), raid(Families.Family.FOREST), raid(Families.Family.VOID),
      // docs/story/QUESTBOOK.md, section 7: what a hunter has read
      lore(1),
      new Milestone("lore_floors_10", p -> Lore.floors(d(p), 1, 10)), new Milestone("lore_floors_11", p -> Lore.floors(d(p), 11, 20)),
      new Milestone("lore_floors_20", p -> Lore.all(d(p), 'f')),
      new Milestone("lore_fires", p -> Lore.all(d(p), 'c')), new Milestone("lore_ash_15", p -> Lore.reads(d(p), 'v') >= 15),
      lore(2), lore(50), new Milestone("lore_all", p -> Lore.all(d(p), (char)0)), new Milestone("lore_leaves", p -> Lore.all(d(p), 'l')),
      house(3), house(13), new Milestone("lore_house", p -> Lore.all(d(p), 'h')),
      question(1), question(2), question(3), question(4), question(5), question(6), question(7), question(8), question(9), question(10), question(11),
      // the valley's fights (docs/overhaul/VALLEY-JOURNEY.md) tell ValleyRoads when a road is quiet, which remembers it for each hunter
      new Milestone("vale_road", p -> d(p).num(ValleyRoads.QUIET) != 0), new Milestone("vale_roads", p -> d(p).num(ValleyRoads.QUIET) == 15),
      new Milestone("vale_first", p -> Explored.allSeen(p).stream().anyMatch(Explored.places("valley")::contains)),
      // the ash (docs/story/QUESTBOOK.md, Act III): what Hollow Crown remembers for each hunter; everybody who was there when a Lord fell has beaten it
      new Milestone("places_1", p -> Explored.allSeen(p).stream().anyMatch(Explored.places("ash")::contains)),
      new Milestone("beacon_1", p -> Explored.allLamps(p).stream().anyMatch(Explored.places("ash")::contains)),
      new Milestone("lord_any", p -> LORDS.stream().anyMatch(lord -> Explored.beaten(p, lord))), lord("crake"), lord("vael"),
      // the valley's captains: add each one's name to CAPTAINS and its own line here
      new Milestone("vale_westgate", p -> Explored.seen(p, "westgate")), new Milestone("vale_captain", p -> CAPTAINS.stream().anyMatch(one -> Explored.beaten(p, one))),
      new Milestone("vale_captain_westgate", p -> Explored.beaten(p, "gate-sergeant")), new Milestone("vale_captain_choir_steps", p -> Explored.beaten(p, "choirmaster")),
      // not by seeing the mound: its third chamber
      new Milestone("vale_kings_barrow", p -> Explored.reached(p, "kings-barrow")),
      new Milestone("terraces_and_bed", AshRest::both),
      new Milestone("beacons_after", Explored::fire),
      new Milestone("places_10", p -> Explored.allSeen(p).stream().filter(Explored.places("ash")::contains).count() >= 10),
      place("broken-arch"), place("sunken-tower"), place("petrified-giants"), place("fallen-bastion"), place("waiting-town"), place("unfinished-king"), place("windmill-row"), place("cistern-deep"), place("headstone-quarry"),
      new Milestone("king_named", p -> Lore.has(d(p), Lore.PIECES.get("z3"))), new Milestone("veda_after", p -> Lore.read(d(p), Lore.PIECES.get("z2"))));

   /** This hunter has seen the place of that name. */
   static Milestone place(String name) {
      return new Milestone("place_" + name.replace('-', '_'), p -> Explored.seen(p, name));
   }

   static Milestone lord(String name) {
      return new Milestone("lord_" + name, p -> Explored.beaten(p, name));
   }

   /** So many pieces read, of whatever set. */
   static Milestone lore(int n) {
      return new Milestone("lore_" + n, p -> Lore.reads(d(p), (char)0) >= n);
   }

   static Milestone house(int n) {
      return new Milestone("lore_house_" + n, p -> Lore.reads(d(p), 'h') >= n);
   }

   /** The hunter has read all that a question needs; never true while one of its pieces lies nowhere. */
   static Milestone question(int n) {
      return new Milestone("lore_q" + n, p -> Lore.solved(d(p), Lore.question(n)));
   }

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

   /** The hunter has fought this floor or a deeper one, and it is cleared: nobody is credited for floors they never saw. */
   static Milestone spire(int floor) {
      return new Milestone("spire_" + floor, p -> {
         if (Floors.cleared(p) < floor) {
            return false;
         }
         for (int f = floor; f <= Floors.FLOORS; f++) {
            if (Floors.claimed(d(p), f)) {
               return true;
            }
         }
         return false;
      });
   }

   /** So many different sealed gates. */
   static Milestone kinds(int n) {
      return new Milestone("gate_kinds_" + n, p -> GateRecord.kinds(d(p)) >= n);
   }

   static Milestone count(String id, String key, int n) {
      return new Milestone(id, p -> d(p).num(key) >= n);
   }

   static Milestone job(Jobs.Job job) {
      return new Milestone("job_" + job.id(), p -> Jobs.of(d(p)) == job);
   }

   /** A trade at level 5. */
   static Milestone trade(Work.Trade t) {
      return new Milestone("work_" + t.id(), p -> Work.level(d(p), t) >= 5);
   }

   /** A boss of the Citadel has fallen, for the whole world. */
   static Milestone citadel(int bit, String id) {
      return new Milestone("citadel_" + id, p -> (citadel(p) >> bit & 1) != 0);
   }

   private static java.lang.reflect.Method fallen;
   private static boolean noCitadel;

   /** The Citadel's fallen bosses as bits; 0 without the mod that holds the Citadel. */
   static int citadel(ServerPlayer player) {
      return citadel(player.server);
   }

   static int citadel(net.minecraft.server.MinecraftServer server) {
      if (noCitadel) {
         return 0;
      }
      try {
         if (fallen == null) {
            fallen = Class.forName("com.hollowcrown.CitadelState").getMethod("fallen", net.minecraft.server.level.ServerLevel.class);
         }
         return (Integer)fallen.invoke(null, server.overworld());
      } catch (ReflectiveOperationException | LinkageError e) {
         noCitadel = true;
         return 0;
      }
   }

   /** One that no saved progress shows: whoever sees it happen calls {@link #award}. */
   static Milestone told(String id) {
      return new Milestone(id, p -> false);
   }

   /**
    * Awards a milestone by its name ("vale_road"), for whoever sees the deed happen. A name that has no advancement does
    * nothing at all, so a fight may be built before its page. True if it was new to this hunter.
    */
   public static boolean award(ServerPlayer player, String id) {
      ResourceLocation name = ResourceLocation.tryBuild(SoloLeveling.MODID, "milestone/" + id);
      AdvancementHolder holder = name == null ? null : player.server.getAdvancements().get(name);
      return holder != null && player.getAdvancements().award(holder, "done");
   }

   /** Operators: a milestone that is to be reached anew. */
   static void revoke(ServerPlayer player, String id) {
      AdvancementHolder holder = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "milestone/" + id));
      if (holder != null) {
         player.getAdvancements().revoke(holder, "done");
      }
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
            if (holder != null && m.id().startsWith("lore_q")) {
               Lore.keep(player, Integer.parseInt(m.id().substring(6)));
            }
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
