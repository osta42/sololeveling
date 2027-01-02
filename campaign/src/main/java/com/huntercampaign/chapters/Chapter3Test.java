package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Fields;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.huntercampaign.scenes.Stage;
import com.mojang.authlib.GameProfile;
import com.sololeveling.Jobs;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Chapter 3 played through by a hunter of straw, twice: once to Greer with the trial, once to the town without one.
 * bash campaign/tools/tests.sh chapter3
 */
@GameTestHolder(Campaign.MODID)
@EventBusSubscriber(modid = Campaign.MODID)
public final class Chapter3Test {
   private static final boolean ON = Fields.on("chapter3"), ALONE = "chapter3".equals(System.getProperty("huntercampaign.field"));
   private static final List<String> STEPS = List.of("line", "washing", "round", "book", "lamps", "trade", "cellar", "motley", "drain", "phial", "red");

   private static final class Hunter extends FakePlayer {
      Hunter(ServerLevel level, String name) {
         super(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      }

      @Override
      public void teleportTo(double x, double y, double z) {
         this.setPos(x, y, z);
      }

      @Override
      public void die(DamageSource source) {
         net.neoforged.neoforge.common.CommonHooks.onLivingDeath(this, source);
      }

      @Override
      public boolean isInvulnerableTo(DamageSource source) {
         return false;
      }
   }

   private static ServerLevel level;
   private static Hunter hunter;
   private static int run = -1, passed, failed, inStep, inBeat, talked, laid, hits;
   private static String step = "", beat = "";
   private static boolean finished, fellLamps, fellMotley;
   private static final Set<String> SEEN = new HashSet<>();
   private static final StringBuilder TIMES = new StringBuilder();
   private static int most, kills;

   private Chapter3Test() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 400000)
   @PrefixGameTestTemplate(false)
   public static void chapter3(GameTestHelper helper) {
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
      Campaign.LOG.info("[field chapter3] {} run {}: {}", good ? "ok  " : "FAIL", run, what);
   }

   private static Object secret(Object of, Class<?> in, String name) {
      try {
         var field = in.getDeclaredField(name);
         field.setAccessible(true);
         return field.get(of);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!ON || finished || event.getServer().getTickCount() < 60) {
         return;
      }
      level = event.getServer().overworld();
      try {
         if (laid < 3) {
            lay();
         } else if (hunter == null) {
            next();
         } else {
            one();
         }
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field chapter3] broke at {} / {}", step, beat, e);
         check("nothing breaks (" + step + " / " + beat + ")", false);
         end();
      }
   }

   // ---------------------------------------------------------------- the ground

   private static void lay() {
      BlockPos o = Fields.origin("chapter3");
      switch (laid++) {
         case 0 -> {
            level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            for (int x = o.getX() - 144 >> 4; x <= o.getX() + 112 >> 4; x++) {
               for (int z = o.getZ() - 80 >> 4; z <= o.getZ() + 80 >> 4; z++) {
                  level.setChunkForced(x, z, true);
                  level.getChunk(x, z);
               }
            }
            Chapter3Pictures.lay(level, o);
         }
         case 1 -> {
            long began = System.nanoTime();
            Chapter3Place.build(level);
            long first = System.nanoTime() - began;
            check("Madder is built (" + Chapter3Place.draw(level).plan.size() + " blocks, " + first / 1000000 + " ms)", Chapter3Place.draw(level).plan.size() > 20000);
            int off = off();
            check("every block stands as drawn (" + off + " others)", off < 40);
            Chapter3Place.build(level);
            check("built again it is the same (" + off() + ")", off() == off);
         }
         default -> {
            spots();
            List<String> faults = new ArrayList<>(Talk.faults());
            faults.removeIf(f -> !f.contains("c3_") && !f.contains("folk_"));
            faults.forEach(f -> Campaign.LOG.info("[field chapter3] talk: {}", f));
            check("the talks are whole", faults.isEmpty());
            try {
               var steps = Steps.class.getDeclaredMethod("faults");
               steps.setAccessible(true);
               check("the steps are whole " + steps.invoke(null), ((List<?>)steps.invoke(null)).isEmpty());
            } catch (ReflectiveOperationException e) {
               throw new IllegalStateException(e);
            }
            for (String s : STEPS) {
               Scene scene = ((Map<String, Scene>)secret(null, Scene.class, "ALL")).get(s);
               check("a scene for " + s, scene != null);
            }
         }
      }
   }

   private static int off() {
      Chapter3Kit plan = Chapter3Place.draw(level);
      int[] off = {0};
      plan.plan.forEach((key, s) -> {
         BlockPos p = BlockPos.of(key).offset(plan.o);
         if (level.getBlockState(p).getBlock() != s.getBlock() && !(p.getY() - plan.o.getY() < -20)) {
            if (off[0]++ < 12) {
               Campaign.LOG.info("[field chapter3] drawn {} at {}, there is {}", s.getBlock(), BlockPos.of(key).toShortString(), level.getBlockState(p).getBlock());
            }
         }
      });
      return off[0];
   }

   private static void spots() {
      List<String> bad = new ArrayList<>();
      Map<String, Spots.Spot> all = Spots.under(level, "madder.");
      all.forEach((name, spot) -> {
         if (name.contains(".moth.") || name.contains(".big") || name.contains(".sky.") || name.contains("lamp.") || name.contains("jar.") || name.contains(".ash.") || name.contains(".find") || name.contains("vat.") || name.contains(".hang") || name.contains("sick.book") || name.contains(".bed.") || name.contains("corwen")) {
            return;
         }
         AABB box = new AABB(spot.at().x - 0.3, spot.at().y + 0.02, spot.at().z - 0.3, spot.at().x + 0.3, spot.at().y + 1.8, spot.at().z + 0.3);
         boolean floor = !level.noCollision(box.move(0.0, -0.3, 0.0));
         if (!level.noCollision(box) || !floor) {
            bad.add(name + (floor ? " is stuck" : " hangs in the air"));
         }
      });
      bad.forEach(b -> Campaign.LOG.info("[field chapter3] spot: {}", b));
      check("one can stand at every spot (" + all.size() + ", " + bad.size() + " bad)", bad.isEmpty());
      // the scenes' people find their ways on foot
      String[][] ways = {{"gate", "square"}, {"bastian.from", "bastian"}, {"sick.yard", "sick.in"}, {"sick.door", "door.corwen"}, {"door.corwen", "in.corwen"}, {"door.corwen", "door.orla"}, {"door.orla", "in.orla"}, {"door.orla", "nobody"}, {"nobody", "nobody.in"}, {"nobody", "sick.door"}, {"square", "loft.1"}, {"square", "loft.2"}, {"square", "loft.3"}, {"loft.1", "loft.1.up"}, {"loft.2", "loft.2.up"}, {"loft.3", "loft.3.up"}, {"dye.door", "dye.in"},
         {"dye.in", "cellar.stair"}, {"cellar.stair", "cellar.door"}, {"cellar.door", "cellar.in"}, {"cellar.in", "cellar.drain"}, {"cellar.in", "cellar.orla"}};
      Folk foot = Chapter3People.make(level, "madder1", Spots.get(level, "madder.square"));
      for (String[] way : ways) {
         Spots.Spot from = Spots.get(level, "madder." + way[0]), to = Spots.get(level, "madder." + way[1]);
         foot.place(from);
         foot.setPos(from.at());
         foot.setOnGround(true);
         var path = foot.getNavigation().createPath(BlockPos.containing(to.at()), 1);
         check("a way from " + way[0] + " to " + way[1] + (path == null ? " (none)" : " (ends " + String.format("%.1f", path.getDistToTarget()) + " off)"), path != null && path.canReach());
      }
      foot.discard();
   }

   // ---------------------------------------------------------------- a run

   private static void next() {
      if (++run >= 2) {
         Campaign.LOG.info("[field chapter3] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         finished = true;
         return;
      }
      Chapter3Ground land = Chapter3Ground.of(level);
      land.coloured = land.scarf = land.cloths = false;
      Chapter3Place.build(level);
      hunter = new Hunter(level, "Madder" + run);
      try {
         var spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
         spare.setAccessible(true);
         spare.setInt(hunter, 0);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      Vec3 at = Spots.get(level, "madder.line.start").at();
      hunter.setPos(at.add(6.0, 0.0, 0.0));
      level.addNewPlayer(hunter);
      hunter.setGameMode(GameType.SURVIVAL);
      Sys.data(hunter).level = run == 0 ? 31 : 22;
      Sys.applyAttributes(hunter);
      hunter.setHealth(hunter.getMaxHealth());
      if (ALONE) {
         // as much of Threescore as the way home asks for
         BlockPos o = Fields.origin("chapter3");
         Spots.set(level, "town.square", new Vec3(o.getX() - 110.5, o.getY() + 1, o.getZ() + 40.5), 0.0F);
         Spots.set(level, "road.hill", new Vec3(o.getX() - 80.5, o.getY() + 1, o.getZ() + 50.5), 0.0F);
         Spots.set(level, "town.posthouse.bed", new Vec3(o.getX() - 100.5, o.getY() + 1, o.getZ() + 58.5), 0.0F);
      }
      ((Collection<UUID>)secret(null, Stage.class, "TESTED")).add(hunter.getUUID());
      step = beat = "";
      SEEN.clear();
      TIMES.setLength(0);
      inStep = inBeat = talked = 0;
      fellLamps = fellMotley = false;
      Company.join(hunter);
      Steps.jump(hunter, "line");
   }

   private static void end() {
      if (hunter != null) {
         try {
            var left = Stage.class.getDeclaredMethod("leftGame", ServerPlayer.class);
            left.setAccessible(true);
            left.invoke(null, hunter);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
         Chapter3.guard(hunter, null, "", "");
         Chapter3Hesper.gone(hunter.getUUID());
         Campaign.LOG.info("[field chapter3] run {} by beats: {}", run, TIMES);
         level.getEntitiesOfClass(Entity.class, new AABB(Fields.origin("chapter3")).inflate(300.0, 60.0, 300.0), one -> one instanceof Mob || one instanceof Chapter3Thing).forEach(Entity::discard);
         hunter.discard();
         level.removePlayerImmediately(hunter, Entity.RemovalReason.DISCARDED);
         hunter = null;
      }
   }

   private static String now(Play p) {
      List<?> beats = (List<?>)secret(p.scene, Scene.class, "beats");
      int at = (int)secret(p, Play.class, "at");
      return at >= beats.size() ? "the end" : at + " " + secret(beats.get(at), beats.get(at).getClass(), "name");
   }

   private static void one() {
      String was = step;
      step = Steps.now(hunter);
      if (!step.equals(was)) {
         if (!was.isEmpty()) {
            check(was + " is done in " + inStep / 20 + " s (level " + Sys.data(hunter).level + ")", true);
            after(was);
         }
         TIMES.append("\n   ").append(step).append(": ");
         inStep = 0;
      }
      if (!STEPS.contains(step)) {
         if (inStep == 0) {
            sides = 0;
         }
         inStep++;
         if (sides()) {
            over();
            end();
         }
         return;
      }
      inStep++;
      if (inStep > 20 * 60 * 9) {
         Play p = Stage.of(hunter);
         check(step + " comes to its end (it stands at " + (p == null ? "nothing" : now(p)) + ", the hunter at " + hunter.blockPosition().subtract(Fields.origin("chapter3")).toShortString() + ")", false);
         end();
         return;
      }
      Play p = Stage.of(hunter);
      if (p == null) {
         if (inStep == 200) {
            check(step + " plays", false);
            end();
         }
         return;
      }
      String at = now(p);
      if (!at.equals(beat)) {
         if (inBeat > 120) {
            TIMES.append(beat).append(" ").append(inBeat / 20).append("s, ");
         }
         beat = at;
         inBeat = 0;
      }
      inBeat++;
      if (Talk.talking(hunter)) {
         if (++talked % 12 == 0) {
            String node = Talk.node(hunter);
            int pick = run == 0 ? 0 : switch (node) {
               case "red" -> step.equals("washing") ? 1 : 0;
               case "ask", "morning", "who", "water", "book", "hunter" -> step.equals("trade") && node.equals("morning") ? 2 : step.equals("phial") || step.equals("drain") ? 1 : 0;
               default -> 0;
            };
            SEEN.add(node);
            Talk.pick(hunter, Talk.serial(hunter), pick);
         }
         return;
      }
      talked = 0;
      if (hunter.getHealth() < hunter.getMaxHealth() * 0.3F) {
         hunter.setHealth(hunter.getMaxHealth()); // it is the road that is tested, not its skill
      }
      act(p);
   }

   private static void glide(Vec3 to, double pace) {
      Vec3 by = to.subtract(hunter.position());
      double far = by.length();
      if (far > 0.05) {
         Vec3 at = hunter.position().add(by.scale(Math.min(1.0, pace / far)));
         hunter.setPos(at.x, at.y, at.z);
      }
      hunter.setOnGround(true);
   }

   private static int found;

   private static void act(Play p) {
      for (Chapter3Thing find : level.getEntitiesOfClass(Chapter3Thing.class, hunter.getBoundingBox().inflate(30.0), one -> one.getPersistentData().getString("campaign.who").startsWith("find.") && Story.of(hunter).get("c3." + one.getPersistentData().getString("campaign.who")).isEmpty())) {
         Vec3 was = hunter.position();
         hunter.setPos(find.position());
         hunter.interactOn(find, InteractionHand.MAIN_HAND);
         hunter.setPos(was);
         found += Story.of(hunter).get("c3." + find.getPersistentData().getString("campaign.who")).equals("yes") ? 1 : 0;
      }
      Chapter3Motley motley = Chapter3Motley.FIGHTS.get(hunter.getUUID());
      if (motley != null) {
         fight(motley);
         return;
      }
      List<Chapter3Moth> moths = level.getEntitiesOfClass(Chapter3Moth.class, hunter.getBoundingBox().inflate(70.0), one -> one.isAlive() && !(one instanceof Chapter3Motley) && one.mode() != Chapter3Moth.AWAY);
      if (!moths.isEmpty()) {
         if (step.equals("lamps") && !fellLamps) {
            fellLamps = true;
            hunter.invulnerableTime = 0;
            hunter.hurt(level.damageSources().mobAttack(moths.get(0)), 1.0E7F);
            check("who falls at the lamps wakes in the sick house", hunter.isAlive() && hunter.getHealth() > 1.0F && hunter.position().distanceTo(Spots.get(level, "madder.sick.in").at()) < 2.0);
            return;
         }
         Chapter3Moth next = moths.stream().min(java.util.Comparator.comparingDouble(one -> one.distanceTo(hunter))).orElseThrow();
         if (beat.contains("loft 2") && next.hue() == Chapter3Moth.SHEET && next.mode() == Chapter3Moth.HUNT && inStep % 30 == 0) {
            Vec3 by = next.position().add(0.0, 0.4, 0.0).subtract(hunter.getEyePosition());
            hunter.setYRot((float)Math.toDegrees(Math.atan2(-by.x, by.z)));
            hunter.setXRot((float)-Math.toDegrees(Math.atan2(by.y, by.horizontalDistance())));
            level.getEntitiesOfClass(Chapter3Thing.class, hunter.getBoundingBox().inflate(40.0), one -> one.color() == Chapter3Thing.ASH && !one.spent()).stream().findFirst().ifPresent(one -> hunter.interactOn(one, InteractionHand.MAIN_HAND));
         }
         if (next.distanceTo(hunter) > 2.0F) {
            glide(next.position(), 0.35);
         } else if (inStep % 12 == 0) {
            next.invulnerableTime = 0;
            next.hurt(level.damageSources().playerAttack(hunter), 9.0F);
            hits++;
         }
         return;
      }
      if (beat.contains("use hesper") && run == 0 && Jobs.trial(Sys.data(hunter)) == Jobs.Job.NONE) {
         check("the help brings the hunter to level 40 (" + Sys.data(hunter).level + ")", Sys.data(hunter).level == Jobs.JOB_LEVEL);
         check("the trial begins", Jobs.beginTrial(hunter, Jobs.Job.BERSERKER));
         return;
      }
      List<String> way = (List<String>)secret(p, Play.class, "way");
      if (way.isEmpty()) {
         return;
      }
      String to = way.get(0);
      Vec3 at = to.startsWith("@") ? p.actor(to.substring(1)).position().add(1.2, 0.0, 0.0) : p.has(to) ? p.spot(to).at() : null;
      if (at == null) {
         return;
      }
      // beside whoever leads, not ahead of them
      glide(at, 0.24);
      if (beat.contains("use ") && inBeat % 20 == 0) {
         String who = beat.substring(beat.indexOf("use ") + 4);
         level.getEntitiesOfClass(Entity.class, hunter.getBoundingBox().inflate(4.0), one -> one.getPersistentData().getString("campaign.who").equals(who)).stream().findFirst().ifPresent(one -> hunter.interactOn(one, InteractionHand.MAIN_HAND));
      }
   }

   private static void fight(Chapter3Motley motley) {
      most = Math.max(most, motley.stage());
      if (!fellMotley && motley.stage() == 1) {
         fellMotley = true;
         hunter.invulnerableTime = 0;
         hunter.hurt(level.damageSources().mobAttack(motley), 1.0E7F);
         check("who falls to Motley wakes at the blue door", hunter.isAlive() && hunter.position().distanceTo(Spots.get(level, "madder.cellar.in").at()) < 2.0);
         check("and Motley hangs on its wall again, as far as it was (" + motley.getHealth() / motley.getMaxHealth() + ")", motley.mode() == Chapter3Motley.WAITING && motley.stage() == 1 && motley.getHealth() >= motley.getMaxHealth() * 0.75F);
         BEFORE[0] = motley.drinks;
         BEFORE[1] = motley.chokes;
         BEFORE[2] = motley.splashes;
         Chapter3Motley again = Chapter3Motley.hang(hunter); // as when the game was left in the middle of it
         check("whoever leaves the game comes back to that vat too", motley.isRemoved() && again.stage() == 1 && Math.abs(again.getHealth() / again.getMaxHealth() - 0.76F) < 0.01F);

         return;
      }
      boolean dyeWanted = motley.stage() == 3 && motley.hue() == Chapter3Motley.CLEAR;
      if (dyeWanted && inStep % 25 == 0) {
         Vec3 to = motley.position().add(0.0, 0.8, 0.0).subtract(hunter.getEyePosition());
         hunter.setYRot((float)Math.toDegrees(Math.atan2(-to.x, to.z)));
         hunter.setXRot((float)-Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
         level.getEntitiesOfClass(Chapter3Thing.class, hunter.getBoundingBox().inflate(60.0), one -> one.kind() == Chapter3Thing.JAR && !one.spent()).stream().findFirst().ifPresent(one -> hunter.interactOn(one, InteractionHand.MAIN_HAND));
      }
      Vec3 by = motley.position().subtract(hunter.position());
      if (by.length() > 3.0) {
         glide(new Vec3(motley.getX(), Spots.get(level, "madder.cellar.middle").at().y, motley.getZ()).add(by.multiply(1.0, 0.0, 1.0).normalize().scale(-1.5)), 0.28);
      }
      if (inStep % 12 == 0 && by.length() < 5.0 && !dyeWanted) {
         // in the first go it lets it drink, in the second it strikes as hard as it can
         motley.invulnerableTime = 0;
         motley.hurt(level.damageSources().playerAttack(hunter), motley.act() == 3 ? (run == 0 ? 0.5F : 40.0F) : 12.0F);
      }
      kills = motley.chokes;
      LAST[0] = BEFORE[0] + motley.drinks;
      LAST[1] = BEFORE[1] + motley.chokes;
      LAST[2] = BEFORE[2] + motley.splashes;
   }

   private static final int[] LAST = new int[3], BEFORE = new int[3];


   /** How many of Madder's cloths hang there, and how many of them are white. */
   private static int[] cloths() {
      List<Chapter3Cloth> all = level.getEntitiesOfClass(Chapter3Cloth.class, new AABB(Chapter3Place.middle(level)).inflate(140.0, 90.0, 120.0), one -> one.mine() && one.isAlive());
      return new int[] {all.size(), (int)all.stream().filter(one -> one.color() == Chapter3Cloth.PALE).count()};
   }

   private static void after(String done) {
      Story story = Story.of(hunter);
      switch (done) {
         case "line" -> check("Madder's line is behind the hunter, and the bell sounded like something", !story.get("c3.bell").isEmpty());
         case "washing" -> check("everybody of Madder is there", List.of("orla", "bastian", "corwen", "madder1", "madder2", "madder3", "pia", "hesper").stream().allMatch(one -> People.get(level, one) != null));
         case "trade" -> {
            check("the first loft: " + Chapter3Moth.sips + " lamps were drunk, " + Chapter3Moth.chokes + " moths choked on one", Chapter3Moth.sips + Chapter3Moth.chokes > 0);
            check("the second loft: ashes stuck to " + Chapter3Moth.ashes, Chapter3Moth.ashes > 0);
            check("the third loft: the Bolt-Eater had " + Chapter3Moth.bolts + " bolts of 3", Chapter3Moth.bolts == 3);
            Chapter3Moth.sips = Chapter3Moth.chokes = Chapter3Moth.ashes = Chapter3Moth.bolts = 0;
            check("something of whoever worked there lies in the lofts", found == 3);
            found = 0;
            if (run == 0) {
               check("the trial is won (" + Jobs.trialKills(Sys.data(hunter)) + " foes, " + Jobs.trialElites(Sys.data(hunter)) + " strong): " + Jobs.of(Sys.data(hunter)), Jobs.of(Sys.data(hunter)) == Jobs.Job.BERSERKER);
            } else {
               check("without a trial nobody is held up", Jobs.of(Sys.data(hunter)) == Jobs.Job.NONE);
            }
         }
         case "motley" -> {
            check("Motley is dead", story.get("c3.motley").equals("dead"));
            check("it drank " + LAST[0] + " times, choked " + LAST[1] + " times, was splashed " + LAST[2] + " times", LAST[0] >= (run == 0 ? 3 : 1) && LAST[2] >= 1 && (run == 0 || LAST[1] >= 1));
            int white = 0;
            BlockPos o = Chapter3Place.middle(level);
            white += level.getBlockState(o.offset(Chapter3Place.RED[0], Chapter3Place.CF, Chapter3Place.RED[1])).is(Blocks.RED_CONCRETE) ? 0 : 1;
            white += level.getBlockState(o.offset(Chapter3Place.BLUE[0], Chapter3Place.CF, Chapter3Place.BLUE[1])).is(Blocks.BLUE_CONCRETE) ? 0 : 1;
            white += level.getBlockState(o.offset(Chapter3Place.YELLOW[0], Chapter3Place.CF, Chapter3Place.YELLOW[1])).is(Blocks.YELLOW_CONCRETE) ? 0 : 1;
            check("the three vats have their colours back (" + white + " white)", white == 0);
         }
         case "cellar" -> {
            int[] all = cloths();
            check("every cloth hangs there once (" + all[0] + " of " + Chapter3Place.draw(level).cloths.size() + ", " + all[1] + " white)", all[0] == Chapter3Place.draw(level).cloths.size() && all[1] > 50);
         }
         case "drain" -> check("the drain is plugged, the book is " + story.get("c3.book"), Chapter3Ground.of(level).drain == 2 && story.get("c3.book").equals(run == 0 ? "burnt" : "kept"));
         case "phial" -> {
            check("the phial went to " + story.get("c3.phial"), story.get("c3.phial").equals(run == 0 ? "greer" : "town"));
            int[] all = cloths();
            check("the town's cloths " + (run == 0 ? "are white still" : "have their colours") + " (" + all[1] + " white)", run == 0 ? all[1] > 50 : all[1] == 0);
            check("one red thing, or all the colours", run == 0 ? People.get(level, "pia_red") != null && People.get(level, "pia") == null && !Chapter3Ground.of(level).coloured : Chapter3Ground.of(level).coloured && !Chapter3Colour.busy());
         }
         default -> {
         }
      }
   }

   private static int sides;

   private static long jarMarks() {
      return Chapter3Sides.marks(hunter).stream().filter(one -> level.getEntity(one.on()) instanceof Chapter3Thing).count();
   }

   private static void give(Item what) {
      hunter.getInventory().add(new ItemStack(what));
      Chapter3Sides.act(hunter, "c3.red.show");
   }

   /** After the last scene: the three side stories, as somebody would do them who goes back. */
   private static boolean sides() {
      Story story = Story.of(hunter);
      if (++sides < 60) {
         return false;
      }
      if (run == 1) {
         return true;
      }
      if (sides == 60) {
         Chapter3Sides.act(hunter, "c3.red.show");
         check("with nothing red in the bag Pia says so", story.get("c3.side.red").isEmpty());
         give(Items.POPPY);
         give(Items.TORCH);
         check("two red things are not three", !story.get("c3.side.red").equals("done"));
         check("a dim line counts Pia's red things: " + Chapter3Sides.lines(hunter), Chapter3Sides.lines(hunter).contains("Red things for Pia: 2 of 3"));
         give(Items.SWEET_BERRIES);
         check("the first side story: what red is", story.get("c3.side.red").equals("done"));
         story.set("c3.side.jars", "open");
         hunter.setPos(Chapter3Sides.jar(level, 2).add(0.0, 0.0, 1.0));
      } else if (sides == 100) {
         check("a mark stands over each jar (" + jarMarks() + ")", jarMarks() == 4);
         for (int n = 1; n <= 4; n++) {
            String who = "smell." + n;
            level.getEntitiesOfClass(Chapter3Thing.class, hunter.getBoundingBox().inflate(12.0), one -> one.getPersistentData().getString("campaign.who").equals(who)).forEach(one -> hunter.interactOn(one, InteractionHand.MAIN_HAND));
         }
         check("the four jars stand there and can be smelt", List.of("1", "2", "3", "4").stream().allMatch(n -> story.get("c3.smelt." + n).equals("yes")));
         check("no mark over a jar that was smelt, and Bastian is next: " + Chapter3Sides.lines(hunter), jarMarks() == 0 && Chapter3Sides.lines(hunter).contains("Tell Bastian which jar is blue"));
         Chapter3Sides.act(hunter, "c3.jars.right");
         check("the second side story: forty years a dyer", story.get("c3.side.jars").equals("done"));
         story.set("c3.side.chair", "open");
      } else if (sides > 100) {
         var corwen = People.get(level, "corwen");
         if (corwen != null) {
            hunter.setPos(corwen.position().add(0.0, 0.0, 1.5));
         }
         if (story.get("c3.side.chair").equals("done") || sides > 1600) {
            check("the third side story: Corwen's chair (" + (sides - 100) / 20 + " s)", story.get("c3.side.chair").equals("done"));
            check("nothing is left to mark", Chapter3Sides.marks(hunter).isEmpty() && Chapter3Sides.lines(hunter).isEmpty());
            return true;
         }
      }
      return false;
   }

   private static void over() {
      check("the chapter plays to its end: " + Steps.now(hunter) + ", level " + Sys.data(hunter).level, true);
      check("Hesper comes along", Story.of(hunter).get("hesper.with").equals("yes") && Chapter3Hesper.of(hunter) != null);
      if (ALONE) {
         check("six cloths hang in Threescore", Chapter3Ground.of(level).cloths);
      }
      Set<String> missing = new HashSet<>((Collection<String>)secret(null, Stage.class, "MISSING"));
      missing.removeIf(one -> one.startsWith("town.") || one.startsWith("road."));
      check("nothing was missing " + missing, missing.isEmpty());
      try {
         Campaign.LOG.info("[field chapter3] set down instead of walking: {}", secret(null, Class.forName("com.huntercampaign.scenes.Cast"), "SET_DOWN"));
      } catch (ClassNotFoundException e) {
         throw new IllegalStateException(e);
      }
   }
}
