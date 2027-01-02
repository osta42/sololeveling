package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Fields;
import com.huntercampaign.FightsHand;
import com.huntercampaign.FightsHand.Sight;
import com.huntercampaign.FightsHand.Skill;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.foes.FightsFoes;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.huntercampaign.scenes.Stage;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Is a fight fair for somebody who meets it for the first time? Every fight of chapters 1 to 5, fought several times by a hunter who
 * plays like a clumsy, an ordinary and a good person ({@link FightsHand}). bash campaign/tools/fights.sh 1 (a chapter, or 1ruddock: one
 * fight); "[field fights]" in the log; what came of it: docs/campaign/FIGHTS.md.
 */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_fights")
public final class FightsTest {
   private static final String FIELD = System.getProperty("huntercampaign.field", "");
   private static final boolean ON = FIELD.startsWith("fights");
   private static final String WHAT = ON ? FIELD.substring(6) : "";
   private static final int RUNS = number("FIGHTS_RUNS", 5);
   private static final String WEAPON = System.getenv().getOrDefault("FIGHTS_WEAPON", "sword");
   /** plain: an iron sword and no more; full: what a hunter is likely to own by then ({@link FightsHand#outfit}). */
   private static final String KIT = System.getenv().getOrDefault("FIGHTS_KIT", "plain");
   /** Nobody is made to go on for ever: this many falls or ticks of fighting, and it counts as not got through. */
   private static final int MOST_FALLS = 15, MOST_TICKS = 20 * 60 * 25;

   private static int number(String name, int otherwise) {
      try {
         return Integer.parseInt(System.getenv().getOrDefault(name, String.valueOf(otherwise)).trim());
      } catch (NumberFormatException e) {
         return otherwise;
      }
   }

   abstract static class Bout {
      final String name;
      final int chapter, strong;
      final boolean boss;
      final int sharp;

      Bout(int chapter, String name, int strong, boolean boss, int sharp) {
         this.chapter = chapter;
         this.name = name;
         this.strong = strong;
         this.boss = boss;
         this.sharp = sharp;
      }

      abstract void begin();

      /** What there is to see; without a foe and without somewhere to go the hunter only walks on with the scene. */
      abstract Sight see();

      abstract boolean won();

      void end() {
      }

      /** The hunter has come down. */
      void fell() {
      }

      /** Whether the clock of the fight runs. */
      boolean runs(Sight s) {
         return s.foe != null;
      }
   }

   /** What one hunter's try at a fight came to. */
   private record Came(boolean won, int falls, int whole, int last, double lost, Map<String, Double> by, List<String> felled, int eaten, Map<String, int[]> answers) {
   }

   static final List<Bout> BOUTS = new ArrayList<>();
   private static final Map<String, List<Came>> ALL = new LinkedHashMap<>();
   static ServerLevel level;
   static FightsHand hunter;
   private static Random chance;
   private static int bout, skill, run, ticks, whole, since, talked, idle;
   private static boolean started, laid, finished;
   private static String step = "";
   private static int passed, failed;

   private FightsTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 40000000)
   @PrefixGameTestTemplate(false)
   public static void fights(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (ON && !finished) {
            throw new GameTestAssertException("the test has not finished");
         }
      });
   }

   private static void check(String what, boolean good) {
      if (good) {
         passed++;
      } else {
         failed++;
      }
      Campaign.LOG.info("[field fights] {} {}", good ? "ok  " : "FAIL", what);
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished || event.getServer().getTickCount() < 40) {
         return;
      }
      level = event.getServer().overworld();
      if (!started) {
         started = true;
         level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
         bouts();
         boolean just = BOUTS.stream().anyMatch(one -> WHAT.equals(one.chapter + one.name));
         BOUTS.removeIf(one -> just && !WHAT.equals(one.chapter + one.name) || !WHAT
.isEmpty() && !(one.chapter + one.name).startsWith(WHAT) && !WHAT.equals(String.valueOf(one.chapter)) && !WHAT.equals(one.chapter + one.name));
         BOUTS.removeIf(one -> WHAT.isEmpty() && one.chapter > 5); // those need the pack's creatures: campaign/tools/fights.sh 6, 7, 8
         for (String field : List.of("fights", "chapter2", "chapter3", "chapter4", "chapter5")) {
            if (BOUTS.stream().anyMatch(one -> field.equals(one.chapter == 1 || one.chapter > 5 ? "fights" : "chapter" + one.chapter))) {
               BlockPos o = Fields.origin(field);
               for (int x = -208; x <= 208; x += 16) {
                  for (int z = field.equals("chapter2") ? -256 : -112; z <= 112; z += 16) {
                     level.setChunkForced(o.getX() + x >> 4, o.getZ() + z >> 4, true);
                  }
               }
            }
         }
         return;
      }
      if (event.getServer().getTickCount() < 140) {
         return;
      }
      try {
         if (!laid) {
            laid = true;
            lay();
         } else if (hunter == null) {
            next();
         } else {
            one();
         }
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field fights] broke at {}", BOUTS.get(bout).name, e);
         check("nothing breaks (" + BOUTS.get(bout).name + ")", false);
         leave(false);
      }
   }

   // ---------------------------------------------------------------- the places

   static Vec3 at(double x, double z) {

      BlockPos o = Fields.origin("fights");
      return new Vec3(o.getX() + x, o.getY(), o.getZ() + z);
   }

   private static void lay() {
      if (BOUTS.stream().anyMatch(one -> one.chapter > 5)) {
         FightsLate.lay();
      }
      for (int chapter = 1; chapter <= 5; chapter++) {
         int n = chapter;
         if (BOUTS.stream().noneMatch(one -> one.chapter == n)) {
            continue;
         }
         switch (chapter) {
            case 1 -> {
               BlockPos o = Fields.origin("fights");
               for (BlockPos p : BlockPos.betweenClosed(o.offset(-60, -1, -40), o.offset(60, 8, 40))) {
                  level.setBlock(p, (p.getY() < o.getY() ? Blocks.SMOOTH_STONE : Blocks.AIR).defaultBlockState(), 2);
               }
               for (int i = 1; i <= 3; i++) {
                  Spots.set(level, "road.tollmen." + i, at(8 + i * 2, i - 2), 90.0F);
               }
            }
            case 2 -> Places.ALL.get("emptyfold").build(level);
            case 3 -> {
               Chapter3Pictures.lay(level, Fields.origin("chapter3"));
               Chapter3Place.build(level);
            }
            case 4 -> Chapter4Yard.build(level, Fields.origin("chapter4"), true);
            default -> Places.ALL.get("camp").build(level);
         }
      }
      Campaign.LOG.info("[field fights] {} fights, {} runs for each of three hands, weapon {}, kit {}", BOUTS.size(), RUNS, WEAPON, KIT);

   }

   private static AABB ground() {
      int chapter = BOUTS.get(bout).chapter;
      return new AABB(Fields.origin(chapter == 1 || chapter > 5 ? "fights" : "chapter" + chapter)).inflate(260.0, 120.0, 260.0);
   }

   // ---------------------------------------------------------------- the fights

   static Object secret(Object of, Class<?> in, String name) {
      return FightsHand.peek(of, in, name);
   }

   /** A fight that a scene of the story makes, from its step until the story goes on. */
   private abstract static class Told extends Bout {
      final String step;

      Told(int chapter, String name, int strong, boolean boss, String step) {
         super(chapter, name, strong, boss, 3);
         this.step = step;
      }

      @Override
      void begin() {
         hunter.setPos(from());
         if (!Steps.jump(hunter, this.step)) {
            throw new IllegalStateException("no step " + this.step);
         }
      }

      Vec3 from() {
         return Spots.get(level, BOUTS.get(bout).chapter == 2 ? "c2.barn" : this.chapter == 3 ? this.step.equals("motley") ? "madder.cellar.in" : "madder.sick.in" : this.chapter == 4 ? "yard.way.start" : "c5.start").at();
      }

      @Override
      boolean won() {
         return !Steps.now(hunter).equals(this.step);
      }
   }

   private static void foes(String name, int lvl, boolean boss, int sharp, String group, java.util.function.Consumer<Vec3> set) {
      BOUTS.add(new Bout(1, name, lvl, boss, sharp) {
         @Override
         void begin() {
            hunter.setPos(at(-10, 0));
            if (sharp > 0) {
               Company.join(hunter);
            }
            Steps.jump(hunter, name.equals("road") ? "tollmen" : "pit"); // falls are counted by the step
            set.accept(at(6, 0));
         }

         @Override
         Sight see() {
            return FightsFoes.see(hunter, group);
         }

         @Override
         boolean won() {
            return since > 20 && FightsFoes.left(hunter, group).isEmpty();
         }

         @Override
         void end() {
            FightsFoes.clear(hunter);
         }
      });
   }

   private static void bouts() {
      FightsLate.bouts();
      foes("road", 1, false, 0, "road", to -> Foes.road(hunter, at(-10, 0)));
      foes("cold", 4, false, 0, "cold", to -> Foes.cold(hunter, new Spots.Spot(to, 90.0F)));
      foes("guards", 5, false, 0, "pair", to -> FightsFoes.pair(hunter, to, "toll_sword", "toll_shield"));
      foes("overseer", 5, false, 0, "pair", to -> FightsFoes.pair(hunter, to, "toll_overseer", "toll_waiter"));
      foes("weigher", 6, true, 3, "weigher", to -> Foes.weigher(hunter, new Spots.Spot(to, 90.0F)));
      BOUTS.add(new Bout(1, "ruddock", 8, true, 3) {
         private Ruddock he;

         @Override
         void begin() {
            Steps.jump(hunter, "ruddock");
            hunter.setPos(at(-20, 0));
            Company.join(hunter);
            this.he = Ruddock.pit(hunter, at(0, 0));
         }

         @Override
         Sight see() {
            return FightsHand.ruddock(this.he, hunter);
         }

         @Override
         boolean won() {
            return !Steps.now(hunter).equals("ruddock");
         }

         @Override
         void end() {
            this.he.discard();
         }
      });
      BOUTS.add(new Told(2, "lodger", 15, true, "c2_lodger") {
         @Override
         Sight see() {
            List<? extends Chapter2Lodger> all = level.getEntities(Chapter2.LODGER.get(), one -> !one.isRemoved());
            return all.isEmpty() || all.get(0).beaten() ? null : FightsReads.lodger(all.get(0), hunter, chance);
         }

         @Override
         boolean runs(Sight s) {
            return s.go == null;
         }

         @Override
         boolean won() {
            return super.won() || level.getEntities(Chapter2.LODGER.get(), one -> one.beaten()).size() > 0;
         }
      });
      BOUTS.add(new Told(3, "lamps", 31, false, "lamps") {
         @Override
         Sight see() {
            List<Chapter3Moth> all = moths();
            if (all.isEmpty()) {
               return null;
            }
            // they want the lamps, not the hunter: who knows what they do stands at the door and strikes what comes
            Sight s = FightsReads.moths(all, hunter, 60.0);
            if (s.foe != null && s.foe.distanceTo(hunter) > 5.0F) {
               s.go = Spots.get(level, "madder.sick.door").at().add(0.0, 0.0, 1.5);
            }
            Play p = Stage.of(hunter);
            int out = p == null ? 0 : (int)p.notes.getOrDefault("out", 0);
            if (out > this.out) {
               this.lost += out - this.out;
               Campaign.LOG.info("[field fights] lamps {}: {} lamps lost by now", hunter.skill.name(), this.lost);
            }
            this.out = out;
            return s;
         }

         private int out, lost;

         @Override
         void end() {
            this.out = this.lost = 0;
         }
      });
      BOUTS.add(new Told(3, "lofts", 40, false, "trade") {
         private boolean third;

         @Override
         void begin() {
            this.third = false;
            super.begin();
            Story.of(hunter).set("c3.asked", "yes");
            Story.of(hunter).set("c3.trade", "later");
         }

         @Override
         Sight see() {
            List<Chapter3Moth> all = beat().startsWith("loft") ? moths() : List.of();
            if (all.isEmpty()) {
               return null;
            }
            Sight s = FightsReads.moths(all, hunter, 9.0);
            // up and down the storeys one climbs: that is not fought, only gone
            if (s.signs.isEmpty() && (s.foe == null || Math.abs(s.foe.getY() - hunter.getY()) > 3.2)) {
               Chapter3Moth next = all.stream().min(java.util.Comparator.comparingDouble(one -> one.distanceTo(hunter))).orElseThrow();
               hunter.glide(next.position(), 0.2);
               s.foe = null;
               s.poke = false;
               walked = true;
            }
            return s;
         }

         @Override
         boolean runs(Sight s) {
            return true;
         }

         @Override
         boolean won() {
            this.third |= beat().equals("loft 3");
            return super.won() || this.third && !beat().startsWith("loft");
         }
      });
      BOUTS.add(new Told(3, "motley", 42, true, "motley") {
         @Override
         Sight see() {
            List<? extends Chapter3Motley> all = level.getEntities(Chapter3.MOTLEY.get(), one -> !one.isRemoved());
            if (all.isEmpty()) {
               return null;
            }
            return FightsReads.motley(all.get(0), hunter, chance);
         }

         @Override
         boolean runs(Sight s) {
            return s.foe != null;
         }

         @Override
         boolean won() {
            return super.won() || Story.of(hunter).get("c3.motley").equals("dead");
         }
      });
      slag("clinkers", 44, false, "c4_clinkers");
      slag("tips", 52, false, "c4_tips");
      slag("slagback", 55, true, "c4_cold");
      BOUTS.add(new Told(4, "greer", 60, true, "c4_greer") {
         @Override
         Sight see() {
            Chapter4Greer she = Chapter4Greer.of(hunter);
            return she == null || she.mode() != Chapter4Greer.DUEL && she.mode() != Chapter4Greer.WAITS ? null : FightsReads.greer(she, hunter);
         }

         @Override
         Vec3 from() {
            return Spots.get(level, "yard.edge").at();
         }

         @Override
         boolean won() {
            return super.won() || Story.of(hunter).holds("c4.beaten=yes");
         }

         @Override
         void end() {
            slagEnd();
         }
      });
      BOUTS.add(new Told(5, "bird", 76, true, "c5_boss") {
         @Override
         void begin() {
            hunter.setPos(Spots.get(level, "c5.wake").at());
            Chapter5.from(hunter, "c5_boss", "");
         }

         @Override
         Sight see() {
            Chapter5Bird he = Chapter5Bird.of(hunter);
            return he == null ? null : FightsReads.bird(he, hunter);
         }

         @Override
         boolean runs(Sight s) {
            Chapter5Bird he = Chapter5Bird.of(hunter);
            return he != null && he.mode() == Chapter5Bird.FIGHT;
         }

         @Override
         boolean won() {
            return super.won() || Story.of(hunter).holds("c5.beaten");
         }

         @Override
         void end() {
            Chapter5Bird he = Chapter5Bird.of(hunter);
            if (he != null) {
               he.discard();
            }
            Chapter5Camp.forget();
         }
      });
   }

   private static void slagEnd() {
      Chapter4Greer.away(hunter);
      Chapter4Slag.clear(hunter, "");
      Chapter4Crew.clear();
   }

   private static void slag(String name, int lvl, boolean boss, String step) {
      BOUTS.add(new Told(4, name, lvl, boss, step) {
         @Override
         Sight see() {
            Chapter4Crew.tick(hunter);
            Sight s = FightsReads.slag(hunter, step);
            return s.foe == null ? null : s;
         }

         @Override
         Vec3 from() {
            return Spots.get(level, step.equals("c4_clinkers") ? "yard.way.start" : "yard.foot").at();
         }

         @Override
         boolean won() {
            return super.won() || step.equals("c4_cold") && Story.of(hunter).get("c4.beast").equals("dead");
         }

         @Override
         void end() {
            slagEnd();
         }
      });
   }

   private static List<Chapter3Moth> moths() {
      return level.getEntitiesOfClass(Chapter3Moth.class, hunter.getBoundingBox().inflate(70.0), one -> one.isAlive() && !(one instanceof Chapter3Motley) && one.mode() != Chapter3Moth.AWAY);
   }

   // ---------------------------------------------------------------- one after the other

   static boolean walked;

   private static void next() {
      Bout b = BOUTS.get(bout);
      Skill how = FightsHand.SKILLS.get(skill);
      long seed = 7919L * (bout + 1) + 104729L * run + 31L * skill + b.name.hashCode();
      chance = new Random(seed ^ 0x5DEECE66DL);
      hunter = new FightsHand(level, "F" + (b.chapter + b.name + how.name()).hashCode() % 100000 + "r" + run, how, seed);
      hunter.setPos(ground().getCenter());
      level.addNewPlayer(hunter);
      hunter.setGameMode(GameType.SURVIVAL);
      hunter.equip(b.strong, WEAPON, b.sharp, how.name().equals("clumsy") ? 0.6 : how.name().equals("ordinary") ? 0.85 : 1.0);
      if (b.strong < 2) {
         hunter.bread = 0;
      }
      hunter.outfit(KIT, b.strong, b.sharp, run);
      hunter.draws = b.chapter > 5;
      @SuppressWarnings("unchecked")
      Collection<UUID> tested = (Collection<UUID>)secret(null, Stage.class, "TESTED");
      tested.add(hunter.getUUID());
      ticks = whole = since = talked = idle = 0;
      b.begin();
      step = Steps.now(hunter);
   }

   private static String beat() {
      Play p = Stage.of(hunter);
      if (p == null) {
         return "";
      }
      List<?> beats = (List<?>)secret(p.scene, Scene.class, "beats");
      int i = (int)secret(p, Play.class, "at");
      return i >= beats.size() ? "the end" : (String)secret(beats.get(i), beats.get(i).getClass(), "name");
   }

   private static void one() {
      Bout b = BOUTS.get(bout);
      since++;
      hunter.live();
      if (b.won()) {
         leave(true);
         return;
      }
      if (hunter.falls >= MOST_FALLS || whole > MOST_TICKS || ++idle > 20 * 60 * 6) {
         if (idle > 20 * 60 * 6) {
            check(b.name + ": the fight comes about (" + beat() + ", hunter at " + hunter.position().subtract(ground().getCenter()) + ", talks " + Talk.talking(hunter) + ")", false);
         }
         leave(false);
         return;
      }
      walked = false;
      if (hunter.justFell) {
         hunter.justFell = false;
         b.fell();
         ticks = 0;
      }
      Sight s = Talk.talking(hunter) && b.chapter > 1 ? null : b.see();
      if (s == null) {
         along();
         return;
      }
      if (b.runs(s)) {
         idle = 0;
         ticks++;
         whole++;
      } else if (b.chapter > 1 && s.go != null) {
         hunter.glide(s.go, 0.3); // back to where it is fought
         return;
      }
      if (walked) {
         return;
      }
      if (b.chapter > 1 && ticks % 3600 == 3599) { // nobody fights that long: where is everybody?
         Campaign.LOG.info("[field fights] STUCK? {} {} {}: hunter {} from the middle of it, in {}, foe {} ({} of {} health), open {}, poke {}, tries {}", b.name, hunter.skill.name(), run, hunter.position().subtract(s.middle == null ? Vec3.ZERO : s.middle),
            hunter.level().dimension().location(), s.foe == null ? null : s.foe.getType().builtInRegistryHolder().key().location().getPath() + " " + s.foe.position().subtract(hunter.position()), s.foe == null ? 0 : (int)s.foe.getHealth(), s.foe == null ? 0 : (int)s.foe.getMaxHealth(), s.open, s.poke, hunter.falls);
      }
      hunter.play(s);
   }

   /** Through what is no fight: answers talks, and goes where the scene wants somebody to go. */
   private static void along() {
      hunter.setDeltaMovement(Vec3.ZERO);
      if (hunter.getHealth() < hunter.getMaxHealth() && hunter.tickCount % 20 == 0 && whole == 0) {
         hunter.setHealth(hunter.getMaxHealth());
      }
      if (Talk.talking(hunter)) {
         if (++talked % 8 == 0) {
            Talk.pick(hunter, Talk.serial(hunter), 0);
         }
         return;
      }
      Play p = Stage.of(hunter);
      if (p == null) {
         return;
      }
      String beat = beat();
      String to = beat.startsWith("near ") ? beat.substring(5) : beat.startsWith("lead greer ") ? beat.substring(11) : switch (beat) {
         case "out on the green" -> "c2.green";
         case "the yard" -> "madder.sick.yard";
         case "the slagback" -> "yard.cold.middle";
         default -> "";
      };
      @SuppressWarnings("unchecked")
      List<String> way = (List<String>)secret(p, Play.class, "way");
      if (to.isEmpty() && !way.isEmpty()) {
         to = way.get(0);
      }
      Chapter4Greer she = BOUTS.get(bout).chapter == 4 ? Chapter4Greer.of(hunter) : null;
      if (beat.startsWith("lead greer ") && she != null && she.distanceTo(hunter) < 4.0F && she.position().distanceTo(Spots.get(level, to).at()) > 7.0) {
         hunter.glide(she.position().add(1.5, 0.0, 0.0), 0.3);
         return;
      }
      if (beat.startsWith("talk ") && she != null && since % 40 == 0) {
         Chapter4Use.used(hunter, "greer");
      }
      if (to.startsWith("@")) {
         Mob who = p.actor(to.substring(1));
         if (who != null) {
            hunter.glide(who.position().add(1.2, 0.0, 0.0), 0.3);
         }
      } else if (Spots.get(level, to) != null) {
         hunter.glide(Spots.get(level, to).at(), 0.3);
      }
   }

   private static void leave(boolean won) {
      Bout b = BOUTS.get(bout);
      Came came = new Came(won, hunter.falls, whole, ticks, hunter.lost, hunter.by, hunter.felled, hunter.eaten, hunter.answers);
      ALL.computeIfAbsent(b.name + " " + hunter.skill.name(), k -> new ArrayList<>()).add(came);
      Campaign.LOG.info("[field fights] {} {} {}: {}, {} falls {}, {} s in all, {} s the last try, lost {} of a life, {} bread, {} of {} blows landed, health {}, by {}", b.name, hunter.skill.name(), run, won ? "won" : "NOT WON", hunter.falls, hunter.felled,
         whole / 20, ticks / 20, String.format(Locale.ROOT, "%.2f", hunter.lost), hunter.eaten, hunter.landed, hunter.struck, (int)hunter.getMaxHealth(), by(hunter.by, 1));
      try {
         b.end();
         var left = Stage.class.getDeclaredMethod("leftGame", ServerPlayer.class);
         left.setAccessible(true);
         left.invoke(null, hunter);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      } catch (RuntimeException e) {
         Campaign.LOG.warn("[field fights] cannot leave", e);
      }
      if (b.chapter == 3) {
         Chapter3.guard(hunter, null, "", "");
         Chapter3Hesper.gone(hunter.getUUID());
      }
      var tess = Company.tess(hunter);
      if (tess != null) {
         tess.discard();
      }
      level.getServer().tickRateManager().setFrozen(false);
      level.getEntitiesOfClass(Entity.class, ground(), one -> !(one instanceof ServerPlayer) && (one instanceof Mob && !(one instanceof Chapter2Straw) || one instanceof Chapter3Thing || one instanceof net.minecraft.world.entity.projectile.Projectile)).forEach(Entity::discard);
      hunter.discard();
      hunter.serverLevel().removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);

      hunter = null;
      FightsReads.forget();
      if (++run >= RUNS) {
         run = 0;
         told(b, FightsHand.SKILLS.get(skill));
         if (++skill >= FightsHand.SKILLS.size()) {
            skill = 0;
            if (++bout >= BOUTS.size()) {
               bout--;
               over();
            }
         }
      }
   }

   private static String by(Map<String, Double> by, int of) {
      Map<String, String> all = new TreeMap<>();
      by.forEach((what, much) -> all.put(what, Math.round(much * 100.0 / of) + "%"));
      return all.toString();
   }

   /** One row of the table: the middle of the runs, and the worst. */
   private static void told(Bout b, Skill how) {
      List<Came> all = ALL.get(b.name + " " + how.name());
      int[] falls = all.stream().mapToInt(Came::falls).sorted().toArray(), last = all.stream().filter(Came::won).mapToInt(Came::last).sorted().toArray(), sum = all.stream().mapToInt(Came::whole).sorted().toArray();
      long first = all.stream().filter(one -> one.won && one.falls == 0).count(), three = all.stream().filter(one -> one.won && one.falls <= 2).count(), won = all.stream().filter(Came::won).count();
      Map<String, Double> lost = new TreeMap<>();
      Map<String, Integer> felled = new TreeMap<>();
      Map<String, int[]> answers = new TreeMap<>();
      for (Came one : all) {
         one.by.forEach((what, much) -> lost.merge(what, much, Double::sum));
         one.felled.forEach(what -> felled.merge(what, 1, Integer::sum));
         one.answers.forEach((what, n) -> {
            int[] to = answers.computeIfAbsent(what, k -> new int[2]);
            to[0] += n[0];
            to[1] += n[1];
         });
      }
      StringBuilder signs = new StringBuilder();
      answers.forEach((what, n) -> signs.append(what).append(' ').append(n[1]).append('/').append(n[0]).append(' '));
      Campaign.LOG.info("[field fights] ROW | {} | {} | {}/{} | {}/{} | {}/{} | {} ({}) | {} | {} | {} | {} |", b.name, how.name(), first, all.size(), three, all.size(), won, all.size(), falls[falls.length / 2], falls[falls.length - 1], last.length == 0 ? "-" : clock(last[last.length / 2]), clock(sum[sum.length / 2]),
         String.format(Locale.ROOT, "%.2f", all.stream().mapToDouble(Came::lost).average().orElse(0.0)), felled);
      Campaign.LOG.info("[field fights] MORE {} {}: lost a run by {}; signs seen {}", b.name, how.name(), by(lost, all.size()), signs);
      // the aim, as the lead chose it
      if (how.name().equals("clumsy")) {
         check(b.name + ": a clumsy hand gets through in the end (" + won + " of " + all.size() + ")", won == all.size());
      } else if (how.name().equals("ordinary")) {
         check(b.name + ": an ordinary hand " + (b.boss ? "wins within three tries" : "wins at the first try nearly always") + " (" + (b.boss ? three : first) + " of " + all.size() + ")", (b.boss ? three : first) >= Math.ceil(all.size() * 0.8));
      } else {
         check(b.name + ": a good hand wins at the first try mostly (" + first + " of " + all.size() + ")", first * 2 > all.size());
      }
   }

   private static String clock(int ticks) {
      return ticks / 1200 + ":" + String.format(Locale.ROOT, "%02d", ticks / 20 % 60);
   }

   private static void over() {
      Campaign.LOG.info("[field fights] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
      finished = true;
   }
}
