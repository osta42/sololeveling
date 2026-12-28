package com.hollowcrown;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Who bars the causeway, with the pack's own creatures on a server without the rest of the pack, in the log as "[warden check]".
 * hollowcrown/run/wardens/mods needs copies of the pack's jars: BOMD, CerbonsAPI, cloth-config, geckolib, mowziesmobs.
 * bash hollowcrown/tools/test-game.sh :hollowcrown:runWardenServer (begins a new world), then once more
 * with -Pkeep: the same world, in which the old warden was saved standing there. Never in a real game.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class WardenCheck {
   private static final boolean ON = Boolean.getBoolean("hollowcrown.wardencheck"), AGAIN = Boolean.getBoolean("hollowcrown.wardencheck.again");
   private static final String BLOSSOM = "bosses_of_mass_destruction:void_blossom", FROSTMAW = "mowziesmobs:frostmaw", OLD = "mowziesmobs:ferrous_wroughtnaut";
   private static final String[] FROM = {"west", "north", "east", "south"};
   private static final int[][] FAR = {{-460, 0}, {0, -460}, {460, 0}, {0, 460}};
   private static final CitadelFights.Spot SPOT = CitadelFights.SPOTS[0];
   private static volatile boolean done;
   private static ServerLevel level;
   private static ServerPlayer hunter;
   private static LivingEntity boss;
   private static int step, t, road, failed, y;
   private static long began;

   private WardenCheck() {
   }

   @EventBusSubscriber(modid = HollowCrown.MODID, bus = EventBusSubscriber.Bus.MOD)
   static final class Register {
      private Register() {
      }

      @SubscribeEvent
      static void onRegister(RegisterGameTestsEvent event) {
         if (ON) {
            event.register(WardenCheck.class);
         }
      }
   }

   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 2000000)
   @PrefixGameTestTemplate(false)
   public static void wardenCheck(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (!done) {
            throw new GameTestAssertException("the wardens' check has not finished");
         }
      });
   }

   private static void say(String line) {
      HollowCrown.LOG.info("[warden check] {}", line);
   }

   private static void check(boolean ok, String what) {
      failed += ok ? 0 : 1;
      say((ok ? "PASS " : "FAIL ") + what);
   }

   private static void go(int next) {
      step = next;
      t = -1;
   }

   private static String kind(Entity e) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
   }

   private static List<Entity> standing() {
      return level.getEntities((Entity)null, new AABB(-80, 0, 88, 81, 250, 249), e -> e.isAlive() && (e.getTags().contains("hc_citadel_boss_0") || kind(e).equals(OLD)));
   }

   private static void put(double x, double up, double z) {
      hunter.moveTo(x, up, z, 180, 0);
      hunter.setDeltaMovement(0, 0, 0);
      hunter.tickCount = 20; // a stand-in has no ticks of its own
      CitadelFights.onPlayerTick(new PlayerTickEvent.Post(hunter));
   }

   /** Ten blocks out on the causeway: within the warden's waking distance. */
   private static void near() {
      double z = SPOT.z() + 10;
      put(SPOT.x(), level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(SPOT.x()), (int)Math.floor(z)), z);
   }

   private static void away() {
      put(FAR[road][0], 200, FAR[road][1]);
   }

   @SubscribeEvent
   static void onTick(ServerTickEvent.Post event) {
      if (!ON || done) {
         return;
      }
      try {
         if (level == null) {
            start(event.getServer().overworld());
         }
         run();
         t++;
      } catch (Throwable e) {
         HollowCrown.LOG.error("[warden check] FAIL crashed in step " + step, e);
         failed++;
         done = true;
      }
      if (done) {
         say(failed == 0 ? "ended, all passed" : "ended, failed: " + failed);
      }
   }

   @SuppressWarnings("unchecked")
   private static void start(ServerLevel world) throws ReflectiveOperationException {
      level = world;
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
      for (int cx = -6; cx <= 6; cx++) {
         for (int cz = 4; cz <= 16; cz++) {
            level.setChunkForced(cx, cz, true);
         }
      }
      UUID id = UUID.nameUUIDFromBytes("WardenHunter".getBytes());
      hunter = FakePlayerFactory.get(level, new GameProfile(id, "WardenHunter"));
      hunter.setGameMode(GameType.SURVIVAL);
      hunter.setInvulnerable(true);
      level.players().add(hunter);
      // the bell asks the server who rang it
      var known = net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");
      known.setAccessible(true);
      ((Map<UUID, ServerPlayer>)known.get(level.getServer().getPlayerList())).put(id, hunter);
      began = System.currentTimeMillis();
      step = AGAIN ? 100 : 0;
      for (String name : new String[] {BLOSSOM, FROSTMAW, OLD}) {
         check(BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(name)), name + " is there");
      }
   }

   private static boolean ready() {
      for (int x = -64; x <= 64; x += 16) {
         for (int z = 104; z <= 232; z += 16) {
            if (!level.isPositionEntityTicking(new BlockPos(x, 100, z))) {
               if (System.currentTimeMillis() - began > 240000) {
                  check(false, "the land did not come awake in four minutes");
                  done = true;
               }
               return false;
            }
         }
      }
      y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 168);
      return true;
   }

   private static void look(String how) {
      List<Entity> all = standing();
      String want = road == 1 ? FROSTMAW : BLOSSOM;
      check(all.size() == 1 && kind(all.getFirst()).equals(want), how + " from the " + FROM[road] + ": " + all.stream().map(WardenCheck::kind).toList());
      boss = all.isEmpty() ? null : (LivingEntity)all.getFirst();
      if (boss != null) {
         check(boss.getHealth() == boss.getMaxHealth() && Math.hypot(boss.getX() - SPOT.x(), boss.getZ() - SPOT.z()) < 4 && Math.abs(boss.getY() - y) < 2, String.format(
               "whole and in its place: %.0f of %.0f health, at %.1f %.1f %.1f, the causeway at %d", boss.getHealth(), boss.getMaxHealth(), boss.getX(), boss.getY(), boss.getZ(), y));
         check(level.noCollision(boss, boss.getBoundingBox().deflate(0.05)) && !level.containsAnyLiquid(boss.getBoundingBox()), "clear of walls and water");
      }
   }

   private static BlockPos bell() {
      for (BlockPos pos : BlockPos.betweenClosed(-6, y - 4, 160, 6, y + 4, 176)) {
         if (level.getBlockState(pos).is(Blocks.BELL)) {
            return pos.immutable();
         }
      }
      return null;
   }

   private static void run() {
      switch (step) {
         case 0 -> {
            if (ready()) {
               CitadelFights.reset(level);
               go(1);
            }
         }
         case 1 -> { // every road in turn, the west last: that one is fought
            road = new int[] {1, 2, 3, 0}[Math.min(3, turn)];
            if (t == 0) {
               away();
            } else if (t == 30) {
               check(standing().isEmpty(), "nobody stands there before a hunter comes");
               near();
            } else if (t == 40) {
               look("arriving");
               if (turn == 3) {
                  go(2);
               } else {
                  turn++;
                  away();
               }
            } else if (t == 90) {
               go(1);
            }
         }
         case 2 -> {
            if (t == 20) {
               float before = boss.getHealth();
               boss.invulnerableTime = 0;
               boss.hurt(level.damageSources().playerAttack(hunter), 20);
               check(boss.getHealth() < before, String.format("a blow of 20 takes %.1f", before - boss.getHealth()));
               boss.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
               check(!boss.isAlive() && CitadelFights.cleared(hunter, 0), "it falls, and the causeway is cleared");
            } else if (t > 20 && t % 20 == 0) {
               near();
               boolean chest = level.getBlockState(new BlockPos(0, y, 168)).is(Blocks.CHEST);
               if (chest && bell() != null) {
                  check(level.getBlockEntity(new BlockPos(0, y, 168)).saveWithoutMetadata(level.registryAccess()).getString("LootTable").equals("hollow_crown:citadel/chests/boss"),
                        "its chest stands in its place after " + t + " ticks, with a boss's loot");
                  check(true, "and a bell at " + bell().toShortString());
                  go(3);
               } else if (t >= 800) {
                  check(false, "chest " + chest + ", bell " + bell() + " after 40 seconds");
                  done = true;
               }
            }
         }
         case 3 -> {
            if (t == 20) {
               check(standing().isEmpty(), "nobody stands there until it is rung for");
               BlockPos at = bell();
               CitadelFights.onBell(new PlayerInteractEvent.RightClickBlock(hunter, InteractionHand.MAIN_HAND, at, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
            } else if (t == 120) {
               List<Entity> all = standing();
               check(all.size() == 1 && kind(all.getFirst()).equals(BLOSSOM) && all.getFirst().getTags().contains(CitadelFights.AGAIN), "the bell calls it back: " + all.stream().map(WardenCheck::kind).toList());
               check(level.getBlockState(new BlockPos(0, y, 168)).is(Blocks.CHEST), "and its chest still stands");
               away();
            } else if (t == 180) {
               check(standing().isEmpty(), "it goes when nobody is left");
               // an older world, saved with the warden of the time before
               CitadelFights.reset(level);
               level.removeBlock(new BlockPos(0, y, 168), false);
               Entity old = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(OLD)).create(level);
               old.moveTo(0.5, y, 168.5, 0, 0);
               old.addTag("hc_citadel_boss_0");
               ((net.minecraft.world.entity.Mob)old).setPersistenceRequired();
               level.addFreshEntity(old);
            } else if (t == 200) {
               check(standing().size() == 1 && kind(standing().getFirst()).equals(OLD), "an old warden is left standing for the second run");
               level.getServer().saveEverything(true, true, true);
               done = true;
            }
         }
         case 100 -> {
            if (ready()) {
               go(101);
            }
         }
         case 101 -> {
            road = 0;
            if (t == 0) {
               away();
            } else if (t == 60) {
               check(standing().isEmpty(), "the old world's warden does not come back: " + standing().stream().map(WardenCheck::kind).toList());
               near();
            } else if (t == 80) {
               look("in an older world, arriving");
               done = true;
            }
         }
         default -> done = true;
      }
   }

   private static int turn;
}
