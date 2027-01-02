package com.huntercampaign.people;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.huntercampaign.Campaign;
import com.huntercampaign.Fields;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import com.mojang.authlib.GameProfile;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The people: making, obeying, days, saving, no doubles. :campaign:runFieldServer -Pfield=people, "[field people]" in the log.
 * Everybody is there once in a world, so this field lies in the End: there it takes nobody away from the tests of the scenes.
 */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_people")
public final class PeopleTest {
   private static final boolean ON = Fields.on("people");
   private static final String PLACE = "ptest.";
   private static final int X = Fields.origin("people").getX(), Y = 120, Z = Fields.origin("people").getZ(), FAR = 380;

   private interface Step {
      boolean tick(int age);
   }

   private static final List<Step> STEPS = new ArrayList<>();
   private static ServerLevel level;
   private static ServerPlayer hunter;
   private static int at, age, passed, failed;
   private static boolean started, finished;
   private static Folk one;
   private static Vec3 was;
   private static final Map<String, String> BEFORE = new HashMap<>();

   private PeopleTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 100000)
   @PrefixGameTestTemplate(false)
   public static void people(GameTestHelper helper) {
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
      Campaign.LOG.info("[field people] {} {}", good ? "ok  " : "FAIL", what);
   }

   private static void once(Runnable what) {
      STEPS.add(age -> {
         what.run();
         return true;
      });
   }

   private static void within(int ticks, String what, BooleanSupplier good, Supplier<String> how) {
      STEPS.add(age -> {
         boolean is = good.getAsBoolean();
         if (is || age >= ticks) {
            check(what + " (" + age + " ticks" + (is ? "" : "; " + how.get()) + ")", is);
            return true;
         }
         return false;
      });
   }

   private static void pause(int ticks) {
      STEPS.add(age -> age >= ticks);
   }

   private static Spots.Spot spot(double x, double z, float yaw) {
      return new Spots.Spot(new Vec3(X + x + 0.5, Y, Z + z + 0.5), yaw);
   }

   private static void set(String name, double x, double z, float yaw) {
      Spots.set(level, PLACE + name, spot(x, z, yaw).at(), yaw);
   }

   private static Folk folk(String who) {
      return People.get(level, who);
   }

   private static String where() {
      return one == null ? "nobody" : one.who() + " at " + one.position().subtract(X, Y, Z) + " " + one.stance() + " " + one.day.at();
   }

   private static long count(String who) {
      int n = 0;
      for (var e : level.getAllEntities()) {
         if (e instanceof Folk f && f.who().equals(who) && !f.isRemoved()) {
            n++;
         }
      }
      return n;
   }

   private static void hour(int hour) {
      People.loaded(level).forEach(f -> f.day.shift = Math.floorMod(hour - level.getDayTime(), 24000));
   }

   private static String late(java.util.function.Predicate<Folk> ready) {
      return People.loaded(level).stream().filter(f -> !f.told() && !ready.test(f)).map(f -> f.who() + "@" + f.day.at() + f.position().subtract(X, Y, Z)).toList().toString();
   }

   private static boolean dry(Folk f) {
      return !People.life(f.who()).minds() || f.gone() || f.day.arrived() && f.day.at().contains("inn");
   }

   private static JsonObject talk(String id) {
      try (var in = new InputStreamReader(PeopleTest.class.getResourceAsStream("/data/hunter_campaign/talk/" + id + ".json"), StandardCharsets.UTF_8)) {
         return JsonParser.parseReader(in).getAsJsonObject().getAsJsonObject("passing");
      } catch (java.io.IOException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void plan() {
      once(() -> {
         List<String> faults = Talk.faults().stream().filter(f -> f.startsWith("folk_")).toList();
         faults.forEach(f -> Campaign.LOG.info("[field people] talk: {}", f));
         check("the talks are whole", faults.isEmpty());
         List<String> dumb = new ArrayList<>();
         for (String who : People.residents()) {
            JsonObject lines = talk(who.startsWith("folk") ? "folk_town" : "folk_" + who);
            for (String mood : List.of("ditch", "bell", "people")) {
               String key = who.startsWith("folk") ? who + "." + mood : mood;
               if (!lines.has(key) || lines.getAsJsonArray(key).asList().stream().anyMatch(l -> l.getAsString().length() > 160)) {
                  dumb.add(who + " " + mood);
               }
            }
         }
         check("everybody has lines for each part of the chapter " + dumb, dumb.isEmpty());
         for (BlockPos p : BlockPos.betweenClosed(X - 40, Y - 1, Z - 40, X + 40, Y + 10, Z + 40)) {
            level.setBlock(p, (p.getY() < Y ? Blocks.SMOOTH_STONE : Blocks.AIR).defaultBlockState(), 2);
         }
         for (BlockPos p : BlockPos.betweenClosed(X - 3, Y - 1, Z + FAR - 3, X + 3, Y - 1, Z + FAR + 3)) {
            level.setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
         }
         hunter.moveTo(X + 0.5, Y, Z - 30.5, 180.0F, 0.0F);
         level.addNewPlayer(hunter);
         hunter.setGameMode(GameType.SURVIVAL);
      });
      // ---- making
      once(() -> {
         int i = 0;
         for (String who : People.residents()) {
            People.make(level, who, spot(-28 + i++ * 2, 10, 180.0F));
         }
         check("everybody can be made (" + People.loaded(level).size() + " of " + People.residents().size() + ")", People.loaded(level).size() == People.residents().size());
         Folk first = folk("osbert");
         check("made again it is the same one, moved", People.make(level, "osbert", spot(0, 5, 0.0F)) == first && first.position().distanceTo(spot(0, 5, 0).at()) < 0.01 && count("osbert") == 1);
         check("children are small, and the names are theirs", folk("posy").getBbHeight() < 1.4F && folk("osbert").getBbHeight() > 1.8F && folk("cook").getName().getString().equals("The cook"));
         was = folk("folk7").position();
      });
      pause(100);
      once(() -> check("who is made waits there", folk("folk7").position().distanceTo(was) < 0.05 && folk("folk7").told()));
      // ---- nobody hurts or moves them
      once(() -> {
         one = folk("folk5");
         was = one.position();
         one.hurt(level.damageSources().playerAttack(hunter), 100.0F);
         one.hurt(level.damageSources().lava(), 100.0F);
         one.knockback(3.0, 1.0, 0.0);
         one.push(1.0, 1.0, 1.0);
         level.explode(null, was.x + 1.0, was.y + 0.5, was.z, 3.0F, Level.ExplosionInteraction.NONE);
         hunter.attack(one);
      });
      pause(20);
      once(() -> check("blows, lava, a push and powder leave them where and as they are", one.getHealth() == one.getMaxHealth() && one.position().distanceTo(was) < 0.05));
      // ---- obeying
      once(() -> {
         one = folk("osbert");
         one.walk(spot(12, 5, 90.0F)).hold(Stance.PALM);
         check("sent off he is not there yet", !one.there());
      });
      within(300, "he walks there", () -> one.there(), PeopleTest::where);
      pause(20);
      once(() -> check("and stands as told: " + where() + " yaw " + one.getYRot(), one.position().distanceTo(spot(12, 5, 0).at()) < 0.05 && one.stance() == Stance.PALM && Math.abs(Mth.wrapDegrees(one.getYRot() - 90.0F)) < 1.0F));
      once(() -> {
         for (BlockPos p : BlockPos.betweenClosed(X + 20, Y, Z + 2, X + 24, Y + 3, Z + 6)) {
            if (p.getX() == X + 20 || p.getX() == X + 24 || p.getZ() == Z + 2 || p.getZ() == Z + 6 || p.getY() == Y + 3) {
               level.setBlock(p.immutable(), Blocks.STONE.defaultBlockState(), 2);
            }
         }
         one.walk(spot(22, 4, 0.0F));
      });
      within(400, "walled in, the place is reached all the same", () -> one.there() && one.position().distanceTo(spot(22, 4, 0).at()) < 0.05, PeopleTest::where);
      once(() -> {
         one.place(spot(5, 5, 0.0F)).face(hunter);
      });
      pause(40);
      once(() -> {
         float to = Folk.yaw(one.position(), hunter.position());
         check("faces somebody (" + one.getYRot() + " for " + to + ")", Math.abs(Mth.wrapDegrees(one.getYRot() - to)) < 3.0F);
         one.hide(true);
         check("hidden nobody can touch him", one.gone() && !one.isPickable());
         one.hide(false);
         one.hold(Stance.KNEEL);
         check("kneels", one.stance() == Stance.KNEEL && !one.gone());
         one.hold(Stance.SIT);
         check("sits on the ground where there is no chair", one.stance() == Stance.GROUND);
         level.setBlock(new BlockPos(X + 8, Y, Z + 5), Blocks.OAK_STAIRS.defaultBlockState(), 2);
         one.walk(spot(8, 5, 180.0F)).hold(Stance.SIT);
      });
      within(200, "sits on a stair", () -> one.there() && one.stance() == Stance.SIT && Math.abs(one.getY() - Y - 0.5) < 0.01, PeopleTest::where);
      pause(30);
      once(() -> {
         check("and does not slide off it", one.position().distanceTo(new Vec3(X + 8.5, Y + 0.5, Z + 5.5)) < 0.05);
         one.walk(spot(0, 8, 0.0F));
      });
      within(200, "gets up from it", () -> one.there() && Math.abs(one.getY() - Y) < 0.01, PeopleTest::where);
      // an occasion
      once(() -> {
         for (int i = 1; i <= 14; i++) {
            int x = i % 2 == 0 ? -2 : 2, z = 18 + i;
            level.setBlock(new BlockPos(X + x, Y, Z + z), Blocks.OAK_STAIRS.defaultBlockState(), 2);
            set("table." + i, x, z, i % 2 == 0 ? -90.0F : 90.0F);
         }
         List<String> who = new ArrayList<>(People.residents());
         check("fourteen places at the table", People.gather(level, PLACE + "table.", Stance.EAT, who.subList(3, 20)).size() == 14);
      });
      within(700, "and they all sit down to eat", () -> People.residents().stream().toList().subList(3, 17).stream().allMatch(w -> folk(w).there() && folk(w).stance() == Stance.EAT),
         () -> People.residents().stream().toList().subList(3, 17).stream().filter(w -> !folk(w).there()).map(w -> w + folk(w).position().subtract(X, Y, Z)).toList().toString());
      // ---- a talk
      once(() -> {
         one = folk("osbert").place(spot(0, -27, 180.0F)).stay();
         hunter.moveTo(X + 0.5, Y, Z - 30.5, 0.0F, 0.0F);
         one.quiet(true);
         one.interact(hunter, InteractionHand.MAIN_HAND);
         check("told to be quiet he is", !Talk.talking(hunter));
         one.quiet(false);
         one.interact(hunter, InteractionHand.MAIN_HAND);
         check("spoken to he talks", Talk.talking(hunter) && Talk.node(hunter).equals("start"));
         Talk.pick(hunter, Talk.serial(hunter), 0);
         check("and answers", Talk.node(hunter).equals("hook") && Story.of(hunter).get("people.osbert").equals("yes"));
         Talk.close(hunter);
         People.TALKS.put("osbert", h -> Story.of(h).get("people.test").isEmpty() ? null : "folk_cook");
         Story.of(hunter).set("people.test", "yes");
         one.interact(hunter, InteractionHand.MAIN_HAND);
         check("a side story can give another talk", Talk.talking(hunter));
         Talk.close(hunter);
         People.TALKS.remove("osbert");
         for (String word : List.of("", "bell", "people")) {
            Story.of(hunter).set("where", word);
            People.loaded(level).forEach(f -> People.says(hunter, f, ""));
         }
         Story.of(hunter).set("where", "");
         hunter.moveTo(X + 0.5, Y, Z - 36.5, 180.0F, 0.0F);
      });
      // ---- days
      once(() -> {
         for (BlockPos p : BlockPos.betweenClosed(X + 20, Y, Z + 2, X + 24, Y + 3, Z + 6)) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
         }
         for (int i = 1; i <= 12; i++) {
            set("home." + i, -36 + i * 5, -20, 0.0F);
         }
         for (int i = 1; i <= 24; i++) {
            set("walk." + i, -33 + (i - 1) % 8 * 9, -12 + (i - 1) / 8 * 8, i * 40.0F);
         }
         set("bellpost", 12, 30, 0.0F);
         set("smithy", 20, 30, 0.0F);
         set("founders", -12, 30, 0.0F);
         set("gate", -30, 30, 0.0F);
         set("square", 0, 12, 0.0F);
         set("inn", -22, 32, 0.0F);
         for (BlockPos p : BlockPos.betweenClosed(X - 28, Y + 4, Z + 26, X - 16, Y + 4, Z + 38)) {
            level.setBlock(p, Blocks.OAK_PLANKS.defaultBlockState(), 2); // the inn's roof
         }
         People.leaves(level, "greer");
         check("who leaves is gone", folk("greer") == null && count("greer") == 0);
         People.loaded(level).forEach(f -> {
            f.day.place = PLACE;
            f.free();
         });
         hour(4000);
         check("the town is whole already: nobody is made twice", People.town(level, true, PLACE).size() == People.residents().size() - 1 && People.loaded(level).size() == People.residents().size() - 1);
      });
      within(900, "by day everybody gets where they belong", () -> People.loaded(level).stream().allMatch(f -> f.day.arrived()), () -> late(f -> f.day.arrived()));
      pause(20);
      once(() -> {
         check("Osbert polishes his hook, Marrit hammers, the cook stirs", folk("osbert").stance() == Stance.POLISH && folk("marrit").stance() == Stance.HAMMER && folk("cook").stance() == Stance.STIR);
         List<String> walks = People.loaded(level).stream().map(f -> f.day.at()).filter(n -> n.contains("walk.")).toList();
         check("no two stand on one spot (" + walks.size() + " about)", walks.size() == new HashSet<>(walks).size() && walks.size() > 10);
         People.loaded(level).forEach(f -> BEFORE.put(f.who(), f.day.at()));
         hour(7200);
      });
      pause(400);
      once(() -> {
         long moved = People.loaded(level).stream().filter(f -> !f.day.at().equals(BEFORE.get(f.who()))).count();
         check("later in the day many are somewhere else (" + moved + ")", moved > 8);
         People.loaded(level).forEach(f -> f.day.rain = true);
      });
      within(900, "rain sends in those who mind it, and not Osbert", () -> People.loaded(level).stream().allMatch(PeopleTest::dry) && !folk("osbert").gone(),
         () -> late(PeopleTest::dry));
      once(() -> {
   People.loaded(level).forEach(f -> f.day.rain = false);
   for (BlockPos p : BlockPos.betweenClosed(X - 26, Y, Z + 28, X - 18, Y + 1, Z + 31)) {
      level.setBlock(p, Blocks.OAK_PLANKS.defaultBlockState(), 2); // the inn's wall: half the ring is no place to stand
   }
   hour(10810);
});
within(1200, "in the evening everybody is at the inn", () -> People.loaded(level).stream().allMatch(f -> f.gone() || f.day.arrived() || f.day.at().contains("home.")), () -> late(f -> f.gone() || f.day.arrived() || f.day.at().contains("home.")));
once(() -> {
   List<Folk> out = People.loaded(level).stream().filter(f -> !f.told() && !f.gone() && f.day.at().endsWith("inn")).toList();
   List<String> close = new ArrayList<>();
   for (Folk one : out) {
      for (Folk two : out) {
         if (one.getId() < two.getId() && one.position().distanceTo(two.position()) < 0.7) {
            close.add(one.who() + one.position().subtract(X, Y, Z) + " for " + one.day.goal().subtract(X, Y, Z) + " + " + two.who() + two.position().subtract(X, Y, Z) + " for " + two.day.goal().subtract(X, Y, Z));
         }
      }
   }
   check("and nobody stands in somebody else (" + out.size() + " there) " + close, out.size() > 10 && close.isEmpty());
   hour(18000);
      });
      within(1600, "at night all are at home and out of sight", () -> People.loaded(level).stream().allMatch(Folk::gone), () -> late(Folk::gone));
      once(() -> hour(3000));
      within(60, "in the morning they come out", () -> People.loaded(level).stream().noneMatch(Folk::gone), () -> late(f -> !f.gone()));
      // ---- saving, and never two
      once(() -> {
         level.setChunkForced(X >> 4, Z + FAR >> 4, true);
         one = People.make(level, "folk9", spot(0, FAR, 45.0F)).hold(Stance.ARMS_FOLDED);
      });
      pause(40);
      once(() -> level.setChunkForced(X >> 4, Z + FAR >> 4, false));
      within(1200, "far away he is put to sleep with his land", () -> folk("folk9") == null, PeopleTest::where);
      once(() -> level.setChunkForced(X >> 4, Z + FAR >> 4, true));
      within(300, "and wakes with it, as he was told", () -> folk("folk9") != null && folk("folk9").told() && folk("folk9").stance() == Stance.ARMS_FOLDED && folk("folk9") != one && count("folk9") == 1, PeopleTest::where);
      pause(5);
      once(() -> level.setChunkForced(X >> 4, Z + FAR >> 4, false));
      within(1200, "asleep again", () -> folk("folk9") == null, PeopleTest::where);
      once(() -> {
         one = People.make(level, "folk9", spot(3, 0, 0.0F));
         level.setChunkForced(X >> 4, Z + FAR >> 4, true);
      });
      pause(100);
      once(() -> {
         check("made anew meanwhile, the old one does not come back (" + count("folk9") + ")", level.isLoaded(new BlockPos(X, Y, Z + FAR)) && count("folk9") == 1 && folk("folk9") == one);
         var tag = new net.minecraft.nbt.CompoundTag();
         one.save(tag);
         tag.remove("UUID");
         var copy = net.minecraft.world.entity.EntityType.loadEntityRecursive(tag, level, e -> e);
         check("and a copy is not let in", copy != null && !level.addFreshEntity(copy) && count("folk9") == 1);
         var saved = Roll();
         check("who is who is saved", saved.ids.equals(People.Roll.of(level).ids) && saved.serials.equals(People.Roll.of(level).serials) && saved.away.contains("greer"));
         People.home(level, "greer");
         level.setChunkForced(X >> 4, Z + FAR >> 4, false);
         new ArrayList<>(People.loaded(level)).forEach(Folk::discard);
         check("sent away they are all gone", People.loaded(level).isEmpty());
      });
   }

   private static People.Roll Roll() {
      return People.Roll.load(People.Roll.of(level).save(new net.minecraft.nbt.CompoundTag(), level.registryAccess()), level.registryAccess());
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished) {
         return;
      }
      if (!started) {
         if (event.getServer().getTickCount() < 40) {
            return;
         }
         started = true;
         level = event.getServer().getLevel(Level.END);
         for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
               level.setChunkForced((X >> 4) + x, (Z >> 4) + z, true);
            }
         }
         hunter = new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes("people-test".getBytes()), "PeopleHunter"));
         plan();
         return;
      }
      if (at < STEPS.size()) {
         try {
            if (STEPS.get(at).tick(age++)) {
               at++;
               age = 0;
            }
         } catch (RuntimeException e) {
            Campaign.LOG.error("[field people] FAIL step {} broke", at, e);
            failed++;
            at++;
            age = 0;
         }
      } else {
         Campaign.LOG.info("[field people] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
      }
   }
}
