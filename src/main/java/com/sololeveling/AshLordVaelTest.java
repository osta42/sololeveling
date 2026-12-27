package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

/** The rules of Vael alone, a tick before the self-test ({@link AshLordTest} proves what all Lords share). "Vael" in the self-test's lines. */
@EventBusSubscriber(modid = SoloLeveling.MODID)
final class AshLordVaelTest {
   private static final Logger LOG = LogUtils.getLogger();
   private static boolean done = !Boolean.getBoolean("sololeveling.selftest");
   private static int passed, failed;

   private AshLordVaelTest() {
   }

   private static void check(String what, boolean ok) {
      if (ok) {
         passed++;
      } else {
         failed++;
         LOG.error("[sololeveling selftest] FAIL: Vael: {}", what);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void tick(ServerTickEvent.Post event) {
      if (done || event.getServer().getTickCount() < 2) {
         return;
      }
      done = true;
      try {
         run(event.getServer().overworld());
      } catch (Throwable t) {
         failed++;
         LOG.error("[sololeveling selftest] FAIL: Vael: crashed", t);
      }
      LOG.info("[sololeveling selftest] Vael {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
   }

   private static AshLordVael.Lord make(ServerLevel level, double x, double y, double z) {
      var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "ava_lord"));
      AshLordVael.Lord lord = (AshLordVael.Lord)type.create(level);
      lord.moveTo(x, y, z, 0.0F, 0.0F);
      CompoundTag ground = new CompoundTag();
      ground.putInt("x", lord.getBlockX());
      ground.putInt("y", lord.getBlockY());
      ground.putInt("z", lord.getBlockZ());
      ground.putInt("reach", 24);
      lord.getPersistentData().put(AshLord.GROUND, ground);
      level.addFreshEntity(lord);
      return lord;
   }

   private static void step(AshLordVael.Lord lord, int ticks) {
      for (int i = 0; i < ticks && !lord.isRemoved(); i++) {
         lord.tickCount++;
         lord.customServerAiStep();
      }
   }

   private static FakePlayer hunter(ServerLevel level, String name, double x, double z) {
      FakePlayer hunter = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(UUID.nameUUIDFromBytes(("vael-" + name).getBytes()), name));
      hunter.setPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(x), (int)Math.floor(z)), z);
      hunter.setHealth(hunter.getMaxHealth());
      return hunter;
   }

   private static void stand(ServerLevel level, FakePlayer who, double x, double z) {
      who.setPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(x), (int)Math.floor(z)), z);
      who.setHealth(who.getMaxHealth());
   }

   private static int props(ServerLevel level, Entity at) {
      return level.getEntitiesOfClass(FloorProp.class, at.getBoundingBox().inflate(48)).size();
   }

   private static void run(ServerLevel level) {
      // a shoal of its own: loose ash, one rock in it and one beyond where it swims
      Map<BlockPos, BlockState> was = new HashMap<>();
      int y = 0;
      for (int x = -26; x <= 26; x += 2) {
         for (int z = -26; z <= 26; z += 2) {
            y = Math.max(y, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
         }
      }
      for (int x = -26; x <= 26; x++) {
         for (int z = -26; z <= 26; z++) {
            boolean rock = Math.abs(x - 10) <= 4 && Math.abs(z) <= 4 || x <= -22 && Math.abs(z) <= 2;
            for (int up = 0; up <= 1; up++) {
               BlockPos pos = new BlockPos(x, y + up, z);
               was.put(pos, level.getBlockState(pos));
               level.setBlock(pos, up == 0 ? Blocks.STONE.defaultBlockState() : rock ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : Blocks.GRAVEL.defaultBlockState(), 2);
            }
         }
      }
      FakePlayer one = hunter(level, "VaelOne", -6.5, 0.5), two = hunter(level, "VaelTwo", -6.5, 2.0);
      AshLordVael.Lord lord = make(level, 0.5, y + 2, 0.5);
      level.players().add(one);
      level.players().add(two);
      try {
         rules(level, lord, one, two);
      } finally {
         level.players().remove(one);
         level.players().remove(two);
         lord.discard();
         was.forEach((pos, state) -> level.setBlock(pos, state, 2));
      }
   }

   private static void rules(ServerLevel level, AshLordVael.Lord lord, FakePlayer one, FakePlayer two) {
      var blow = level.damageSources().playerAttack(one);
      step(lord, 3);
      check("asleep it swims under the ash (" + lord.act() + ")", lord.asleep() && lord.under());
      stand(level, one, 22.5, 14.5);
      stand(level, two, 22.5, 15.5);
      double x = lord.getX(), z = lord.getZ();
      step(lord, 60);
      check("asleep it goes slowly round (" + Math.hypot(lord.getX() - x, lord.getZ() - z) + ", " + lord.act() + ")", Math.hypot(lord.getX() - x, lord.getZ() - z) > 1.0);
      stand(level, one, -6.5, 0.5);
      stand(level, two, -6.5, 1.5);
      lord.hurt(blow, 1.0F);
      step(lord, 90);
      check("it is awake (" + lord.act() + ")", !lord.asleep() && lord.act() != GateLord.WAKE);
      check("the rock in the shoal counts, the one on the rim does not", lord.rock(10.5, 0.5) && !lord.rock(-6.5, 0.5) && !lord.rock(-24.5, 0.5));

      // never through a rock, whatever it does in a minute
      int wrong = lord.mistaken(20);
      check("its map of the rocks is right (" + wrong + " columns wrong)", wrong == 0);
      int inRock = 0;
      String first = "";
      for (int i = 0; i < 1200; i++) {
         one.setHealth(one.getMaxHealth());
         two.setHealth(two.getMaxHealth());
         step(lord, 1);
         if (lord.act() == GateLord.REST && lord.rock(lord.getX(), lord.getZ()) && inRock++ == 0) {
            first = ", first at tick " + i + " at " + lord.position() + " looking " + lord.getYRot() + ", phase " + lord.phase() + ", map wrong in " + lord.mistaken(20);
         }
      }
      check("it swims round the rock (" + inRock + " of 1200 ticks in it" + first + ")", inRock == 0);

      // the breach
      for (boolean rock : new boolean[] {true, false}) {
         stand(level, one, rock ? 10.5 : -6.5, 0.5);
         stand(level, two, rock ? 10.5 : -6.5, 1.5);
         lord.act(AshLordVael.Lord.BREACH);
         boolean stranded = false;
         float best = 0;
         for (int i = 0; i < 200 && (i == 0 || lord.act() == AshLordVael.Lord.BREACH || lord.act() == AshLordVael.Lord.STRANDED); i++) {
            stand(level, one, rock ? 10.5 : -6.5, 0.5);
            step(lord, 1);
            stranded |= lord.act() == AshLordVael.Lord.STRANDED;
            best = Math.max(best, lord.share());
         }
         check("a breach over " + (rock ? "rock strands it" : "ash does not strand it") + " (" + best + ")", stranded == rock && (rock ? best == 1.35F : best <= 1.0F));
         check("after it, it is in the ash again", !lord.rock(lord.getX(), lord.getZ()));
      }
      // however it came into the rock, it is out of it in a second
      for (double[] at : new double[][] {{10.5, 0.5}, {13.5, 3.5}, {8.5, -2.5}, {14.4, 0.5}}) {
         for (int gap : new int[] {0, 30}) {
            // 0: it is just about to begin an attack, and must not do so in there
            lord.act(GateLord.REST);
            lord.gap = gap;
            lord.setPos(at[0], lord.getY(), at[1]);
            int ticks = 0;
            while (ticks < 200 && lord.rock(lord.getX(), lord.getZ())) {
               stand(level, one, -6.5, 0.5);
               stand(level, two, -6.5, 1.5);
               step(lord, 1);
               ticks++;
            }
            check("out of the rock from " + at[0] + " " + at[1] + ", " + gap + " before its next attack (" + ticks + " ticks)", ticks <= 20);
         }
      }
      // a rock that was not there when it went to sleep: it sees it, and swims round it from then on
      List<BlockPos> built = new java.util.ArrayList<>();
      int floor = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0) - 1;
      for (int bx = -2; bx <= 2; bx++) {
         for (int bz = 6; bz <= 10; bz++) {
            built.add(new BlockPos(bx, floor, bz));
         }
      }
      lord.act(GateLord.REST);
      lord.setPos(0.5, lord.getY(), 8.5);
      built.forEach(pos -> level.setBlock(pos, Blocks.SMOOTH_SANDSTONE.defaultBlockState(), 2));
      int within = 0, late = 0;
      for (int i = 0; i < 600; i++) {
         one.setHealth(one.getMaxHealth());
         two.setHealth(two.getMaxHealth());
         step(lord, 1);
         boolean in = lord.act() == GateLord.REST && lord.rock(lord.getX(), lord.getZ());
         within += in ? 1 : 0;
         late += in && i >= 40 ? 1 : 0;
      }
      built.forEach(pos -> level.setBlock(pos, Blocks.GRAVEL.defaultBlockState(), 2));
      step(lord, 120);
      check("a rock built over it: out within two seconds, and never in it again (" + within + ", " + late + " late)", within <= 40 && late == 0);

      fights(level, lord, one, two, false);
      fights(level, lord, one, two, true);

      // what a blow is worth
      lord.act(GateLord.REST);
      float under = lord.share();
      lord.act(AshLordVael.Lord.JARRED);
      float jarred = lord.share();
      check("under the ash a blow is worth half, jarred more than a whole one (" + under + ", " + jarred + ")", under == 0.55F && jarred == 1.15F);
      lord.act(GateLord.REST);
      lord.setHealth(lord.getMaxHealth());
      lord.invulnerableTime = 0;
      CitadelSpoils.PACES.remove(lord);
      float before = lord.getHealth();
      lord.hurt(blow, 10.0F);
      float swimming = before - lord.getHealth();
      lord.act(AshLordVael.Lord.STRANDED);
      lord.invulnerableTime = 0;
      CitadelSpoils.PACES.remove(lord);
      before = lord.getHealth();
      lord.hurt(blow, 10.0F);
      float stranded = before - lord.getHealth();
      check("the same blow does two and a half times as much on the rock (" + swimming + ", " + stranded + ")", swimming > 0 && Math.abs(stranded / swimming - 1.35F / 0.55F) < 0.15F);

      // the second phase and the cloth
      lord.act(GateLord.REST);
      for (int i = 0; i < 40 && lord.phase() == 1; i++) {
         lord.invulnerableTime = 0;
         lord.hurt(blow, 1.0E7F);
         Combat.POSTURE.remove(lord.getUUID());
         CitadelSpoils.PACES.remove(lord);
         step(lord, 10);
      }
      step(lord, 100);
      check("in the second phase it swims no more (" + lord.phase() + ", " + lord.act() + ")", lord.phase() == 2 && !lord.under());
      cloth(level, lord, one, two, 0.0);
      check("the cloth takes two who stand close (" + lord.held() + ")", lord.held() == 2 || !MobRules.grabs());
      if (MobRules.grabs()) {
         for (int i = 0; i < 5; i++) {
            lord.struckCloth(level, one);
         }
         boolean still = lord.held() == 2;
         lord.struckCloth(level, two);
         check("two under it need three blows each (" + lord.held() + ")", still && lord.held() == 0);
         step(lord, 40);
         check("then it has its cloth back (" + lord.share() + ")", !lord.flag(AshLordVael.Lord.BARE));
         cloth(level, lord, one, two, 9.0);
         int alone = lord.held();
         lord.struckCloth(level, lord.holds(one) ? two : one); // it takes the nearer of the two
         check("it takes one alone, and another's blow frees him at once (" + alone + ", " + lord.held() + ")", alone == 1 && lord.held() == 0);
         step(lord, 40);
         cloth(level, lord, one, two, 9.0);
         int ticks = 0;
         while (lord.held() > 0 && ticks < 300) {
            one.setHealth(one.getMaxHealth());
            step(lord, 1);
            ticks++;
         }
         check("nobody is held longer than six seconds (" + ticks + ")", ticks > 60 && ticks <= 121);
         step(lord, 40);
         // the signs of a minute ago are still there: the world does not tick in this test
         level.getEntitiesOfClass(FloorProp.class, lord.getBoundingBox().inflate(60)).forEach(Entity::discard);
         cloth(level, lord, one, two, 0.0);
      }
      int props = props(level, lord);
      check("its cloth and signs are there in the fight (" + props + ")", props > 0);
      lord.setHealth(1.0F);
      lord.invulnerableTime = 0;
      CitadelSpoils.PACES.remove(lord);
      lord.hurt(blow, 1.0E7F);
      check("when it falls nobody is held and nothing of it stays (" + lord.held() + ", " + props(level, lord) + ")", !lord.isAlive() && lord.held() == 0 && props(level, lord) == 0);
      List<AshChest> chests = level.getEntitiesOfClass(AshChest.class, lord.getBoundingBox().inflate(20.0));
      check("one chest for all (" + chests.size() + ")", chests.size() == 1);
      chests.forEach(Entity::discard);
      Sys.data(one).extra.remove("ash.won.Vael");
      Sys.data(two).extra.remove("ash.won.Vael");
   }

   /**
    * Whole minutes with him and a third hunter who stands anywhere, with his map right or with the rock missing from it. Five of
    * each; more with {@code -Dsololeveling.vaelfights=60}, which is how the fault of 27 December 2026 was provoked.
    */
   private static void fights(ServerLevel level, AshLordVael.Lord lord, FakePlayer one, FakePlayer two, boolean forgets) {
      int fights = Integer.getInteger("sololeveling.vaelfights", 5), swam = 0, stayed = 0, both = 0, longest = 0, most = 0;
      FakePlayer three = hunter(level, "VaelThree", 0.5, 5.5);
      level.players().add(three);
      try {
         for (int f = 0; f < fights; f++) {
            double x3 = level.random.nextInt(14) - 4.5, z3 = level.random.nextInt(15) - 4.5;
            lord.act(GateLord.REST);
            lord.setPos(0.5, lord.getY(), 0.5);
            if (forgets) {
               lord.forget();
            }
            int in = 0, spell = 0;
            for (int i = 0; i < 1200; i++) {
               stand(level, one, -6.5, 0.5);
               stand(level, two, -6.5, 1.5);
               stand(level, three, x3, z3);
               step(lord, 1);
               boolean now = lord.act() == GateLord.REST && lord.rock(lord.getX(), lord.getZ());
               in += now ? 1 : 0;
               spell = now ? spell + 1 : 0;
               longest = Math.max(longest, spell);
            }
            if (forgets) {
               lord.forget();
            }
            boolean after = false;
            for (double at : new double[] {10.5, -6.5}) {
               lord.act(AshLordVael.Lord.BREACH);
               for (int i = 0; i < 200 && (i == 0 || lord.act() == AshLordVael.Lord.BREACH || lord.act() == AshLordVael.Lord.STRANDED); i++) {
                  stand(level, one, at, 0.5);
                  stand(level, two, at, 1.5);
                  stand(level, three, x3, z3);
                  step(lord, 1);
               }
               after |= lord.rock(lord.getX(), lord.getZ());
            }
            swam += in > 0 ? 1 : 0;
            stayed += after ? 1 : 0;
            both += in > 0 && after ? 1 : 0;
            most = Math.max(most, in);
            level.getEntitiesOfClass(FloorProp.class, lord.getBoundingBox().inflate(60)).forEach(Entity::discard);
         }
      } finally {
         level.players().remove(three);
      }
      LOG.info("[sololeveling selftest] Vael, {} fights, {}: in the rock in {} (most {} ticks of 1200, longest {} on end), in it after a breach in {}, both in {}", fights,
         forgets ? "the rock missing from his map" : "his map right", swam, most, longest, stayed, both);
      check((forgets ? "the rock missing from his map" : "his map right") + ": never longer than a second in it, and out of it after a breach (" + longest + ", " + stayed + ")", longest <= 20 && stayed == 0);
   }

   /** Lets the cloth fall over the first; the second stands this far from him. */
   private static void cloth(ServerLevel level, AshLordVael.Lord lord, FakePlayer one, FakePlayer two, double apart) {
      lord.act(AshLordVael.Lord.CLOAK);
      for (int i = 0; i <= AshLordVael.Lord.FALLS; i++) {
         stand(level, one, -6.5, 0.5);
         stand(level, two, -6.5, 2.0 + apart);
         step(lord, 1);
      }
   }
}
