package com.hollowcrown;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Checks {@link KneelChange} in a real server. Only with -Dhollowcrown.kneelcheck=true:
 * JAVA_TOOL_OPTIONS=-Dhollowcrown.kneelcheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none
 * and once more with -Pkeep on the same world: what a real restart leaves.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class KneelCheck {
   private static final boolean ON = Boolean.getBoolean("hollowcrown.kneelcheck");
   private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   private static volatile boolean done;
   private static ServerPlayer hunter;
   private static int step, t, failed;
   private static WasteSitePaleKneel.Swap glass, dug, wanted;
   private static BlockPos gold;

   private KneelCheck() {
   }

   @EventBusSubscriber(modid = HollowCrown.MODID, bus = EventBusSubscriber.Bus.MOD)
   static final class Register {
      private Register() {
      }

      @SubscribeEvent
      static void onRegister(RegisterGameTestsEvent event) {
         if (ON) {
            event.register(KneelCheck.class);
         }
      }
   }

   @SuppressWarnings("removal")
   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 2000000)
   @PrefixGameTestTemplate(false)
   public static void kneelCheck(GameTestHelper helper) {
      helper.getLevel().getServer().getPlayerList().setViewDistance(4);
      helper.getLevel().getServer().getPlayerList().setSimulationDistance(4);
      hunter = helper.makeMockServerPlayerInLevel();
      hunter.setGameMode(GameType.CREATIVE);
      helper.succeedWhen(() -> {
         if (!done) {
            throw new GameTestAssertException("the kneel check has not finished");
         }
      });
   }

   private static void check(boolean ok, String what) {
      failed += ok ? 0 : 1;
      HollowCrown.LOG.info("[kneel check] {} {}", ok ? "PASS" : "FAIL", what);
   }

   private static List<WasteSitePaleKneel.Swap> swaps() {
      return ((WasteSitePaleKneel) Places.of("pale-kneel")).swaps();
   }

   private static boolean allThere(ServerLevel level) {
      return KneelChange.parts().keySet().stream().allMatch(c -> KneelChange.there(level, c));
   }

   private static void force(ServerLevel level, boolean on) {
      KneelChange.parts().keySet().forEach(c -> level.setChunkForced(ChunkPos.getX(c), ChunkPos.getZ(c), on));
   }

   private static void stand(ServerLevel level, double off) {
      WasteSite s = Places.of("pale-kneel");
      hunter.teleportTo(level, s.x + off, Terrain.height((int) (s.x + off), s.z) + 1.1, s.z + 0.5, 0, 0);
      level.getChunkSource().move(hunter);
   }

   /** How many blocks are as they were built, and how many as they should be afterwards. */
   private static int[] count(ServerLevel level) {
      int before = 0, after = 0;
      for (WasteSitePaleKneel.Swap s : swaps()) {
         BlockState now = level.getBlockState(s.at());
         before += now.equals(s.from()) || s.from() == null && now.isAir() ? 1 : 0;
         after += now.equals(s.to()) ? 1 : 0;
      }
      return new int[] {before, after};
   }

   private static long items(ServerLevel level) {
      return level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(swaps().get(0).at()).inflate(60)).size();
   }

   private static void next() {
      step++;
      t = -1;
   }

   @SubscribeEvent
   static void onTick(ServerTickEvent.Post event) {
      if (!ON || done || hunter == null) {
         return;
      }
      try {
         run(event.getServer().overworld());
      } catch (Throwable e) {
         HollowCrown.LOG.error("[kneel check] FAIL crashed in step " + step, e);
         failed++;
         done = true;
      }
      if (++t > 200000) {
         check(false, "step " + step + " never came to an end");
         done = true;
      }
      if (done) {
         HollowCrown.LOG.info("[kneel check] ended, {}", failed == 0 ? "all passed" : "failed: " + failed);
      }
   }

   private static void run(ServerLevel level) {
      Clears clears = Clears.of(level);
      KneelChange now = KneelChange.of(level);
      int all = swaps().size();
      switch (step) {
         case 0 -> {
            if (t == 0 && now.changed) {
               step = 20; // the second run on the same world
               t = -1;
            } else if (t == 0) {
               clears.rest = false;
               force(level, true);
               stand(level, 20);
            } else if (t > 40 && allThere(level)) {
               next();
            }
         }
         case 1 -> {
            int[] c = count(level);
            int top = swaps().stream().filter(s -> s.to().isAir()).mapToInt(s -> s.at().getY()).max().orElse(0) - Terrain.height(1200, -2150);
            check(c[0] == all && Explored.kneelDesk(level) == null && !now.changed, "before: " + c[0] + " of " + all + " blocks as built, " + top + " high, no desk");
            wanted = swaps().stream().filter(s -> s.to().is(Blocks.LECTERN)).findFirst().orElseThrow();
            List<WasteSitePaleKneel.Swap> hers = swaps().stream().filter(s -> s.from() != null && s.from().is(Blocks.WHITE_WOOL) && s.to().isAir()).toList();
            glass = hers.get(hers.size() / 3);
            dug = hers.get(hers.size() / 2);
            gold = new BlockPos(1200, Terrain.height(1200, -2150) + 25, -2150);
            level.setBlock(wanted.at(), Blocks.STONE.defaultBlockState(), QUIET);
            level.setBlock(glass.at(), Blocks.GLASS.defaultBlockState(), QUIET);
            level.setBlock(dug.at(), Blocks.AIR.defaultBlockState(), QUIET);
            level.setBlock(gold, Blocks.GOLD_BLOCK.defaultBlockState(), QUIET);
            clears.rest = true;
            clears.setDirty();
            next();
         }
         case 2 -> {
            if (t == 60) {
               check(!now.changed && count(level)[0] == all - 3, "the king at rest, a hunter 20 blocks off: nothing changes");
               stand(level, 190);
            } else if (t == 120) {
               check(!now.changed && count(level)[0] == all - 3 && allThere(level), "a hunter 190 blocks off: nothing changes");
               stand(level, 260);
            } else if (t == 140) {
               int[] c = count(level);
               check(now.changed && c[1] >= all - 2, "nobody within " + (int) KneelChange.sight(level) + ": " + c[1] + " of " + all + " changed");
               check(level.getBlockState(glass.at()).is(Blocks.GLASS) && level.getBlockState(gold).is(Blocks.GOLD_BLOCK) && level.getBlockState(wanted.at()).is(Blocks.STONE) && level.getBlockState(dug.at()).isAir(),
                     "what a player has built and dug is left alone");
               BlockPos desk = Explored.kneelDesk(level);
               check(desk != null && !desk.equals(wanted.at()) && level.getBlockState(desk).is(Blocks.LECTERN), "the desk's spot was taken, so it stands beside it: " + desk + " instead of " + wanted.at());
               check(items(level) == 0, items(level) + " things dropped");
               check(swaps().stream().filter(s -> level.getBlockState(s.at()).is(Blocks.LILY_OF_THE_VALLEY)).count() >= 5, "the flowers are there");
               level.setBlock(dug.at(), dug.from(), QUIET);
               KneelChange.again(level);
            } else if (t == 200) {
               check(now.changed && level.getBlockState(dug.at()).equals(dug.from()), "once only, also when the notes are written and read again: what is built there later stays");
               // back to the beginning, for the other way it can happen
               swaps().forEach(s -> level.setBlock(s.at(), s.from() == null ? Blocks.AIR.defaultBlockState() : s.from(), QUIET));
               level.setBlock(gold, Blocks.AIR.defaultBlockState(), QUIET);
               clears.rest = false;
               now.changed = false;
               now.done.clear();
               now.desk = null;
               now.setDirty();
               force(level, false);
               stand(level, 700);
               next();
            }
         }
         case 3 -> {
            if (KneelChange.parts().keySet().stream().noneMatch(c -> KneelChange.there(level, c))) {
               clears.rest = true;
               clears.setDirty();
               next();
            }
         }
         case 4 -> {
            if (t == 5) {
               check(now.changed && now.done.isEmpty() && now.desk == null, "nobody there and nothing loaded: it is settled, and waits for its chunks");
               KneelChange.again(level); // the server stops in between
               stand(level, 20);
            } else if (t > 5 && allThere(level)) {
               int[] c = count(level);
               check(c[1] == all && items(level) == 0, "a hunter comes: when the chunks are there they are changed, " + c[1] + " of " + all);
               check(wanted.at().equals(Explored.kneelDesk(level)) && level.getBlockState(wanted.at()).is(Blocks.LECTERN), "the desk is in its place, " + wanted.at() + ", " + wanted.at().subtract(new BlockPos(1200, Terrain.height(1200, -2150), -2150)) + " from the place");
               next();
            }
         }
         case 5 -> {
            if (t == 0) {
               var mob = EntityType.ZOMBIE.create(level);
               mob.moveTo(1215, Terrain.height(1215, -2150) + 1, -2150);
               mob.addTag(WasteHostiles.LIFE_TAG);
               level.addFreshEntity(mob);
            } else if (t == 400) {
               check(level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, hunter.getBoundingBox().inflate(80)).isEmpty(), "what strays in does not stay");
               var player = net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class;
               hunter.teleportTo(level, 1200, Terrain.height(1200, -2150) + 16, -2150, 0, 0);
               KneelChange.onLogin(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(hunter));
               check(hunter.hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING), "whoever left the world up there comes down gently (" + player.getSimpleName() + ")");
               level.setBlock(dug.at(), dug.from(), QUIET); // for the second run
               done = true;
            }
         }
         case 20 -> {
            if (t == 0) {
               stand(level, 20);
            } else if (t > 60 && allThere(level)) {
               int[] c = count(level);
               wanted = swaps().stream().filter(s -> s.to().is(Blocks.LECTERN)).findFirst().orElseThrow();
               check(clears.rest && c[1] == swaps().size() - 1 && c[0] == 1, "after a real restart the king is at rest: " + clears.rest + "; " + c[1] + " of " + all + " as they were left, and " + c[0] + " block built there since");
               check(wanted.at().equals(Explored.kneelDesk(level)) && level.getBlockState(wanted.at()).is(Blocks.LECTERN), "after a real restart the desk is known and stands");
               done = true;
            }
         }
         default -> done = true;
      }
   }
}
