package com.hollowcrown;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Old Kings' Barrow on a server with both mods, in the log as "[barrow check]": who reaches the third chamber, what wakes its
 * guards and what does not. bash hollowcrown/tools/test-game.sh runAshServer -Pbarrow, and then once more with -Pkeep for the
 * same world and the same hunters after a restart. Never in a real game.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class BarrowCheck {
   private static final boolean ON = Boolean.getBoolean("hollowcrown.barrowcheck"), AGAIN = Boolean.getBoolean("hollowcrown.westgatecheck.again");
   /** From the forecourt down to the lectern, round every thing and every bed and out to the chest: dx, height of the feet over the middle's ground, dz. */
   private static final double[][] WALK = {{0, 1, -24}, {0, 1, -19}, {0, -3, -14}, {3, -3, -11}, {-3, -3, -11}, {0, -3, -8}, {0, -6, -4}, {3, -6, -1}, {-3, -6, -1}, {0, -6, 2}, {0, -8, 5}};
   private static final double[][] ROUND = {{0, -9, 7}, {5, -9, 9}, {6, -9, 11}, {5, -9, 15}, {5, -9, 20}, {2, -9, 21}, {-4, -9, 21}, {-5, -9, 15}, {-6, -9, 12}, {-7, -9, 11}, {0, -9, 9}, {0, -9, 14}, {0, -9, 18}};
   private static final List<String> HEARD = new ArrayList<>();
   private static volatile boolean done;
   private static ServerPlayer one, two, three, four;
   private static ServerLevel level;
   private static ValeSiteKingsBarrow site;
   private static WasteHostiles.Company company;
   private static int step, t, failed, most;
   private static long began;

   private BarrowCheck() {
   }

   @EventBusSubscriber(modid = HollowCrown.MODID, bus = EventBusSubscriber.Bus.MOD)
   static final class Register {
      private Register() {
      }

      @SubscribeEvent
      static void onRegister(RegisterGameTestsEvent event) {
         if (ON) {
            event.register(BarrowCheck.class);
         }
      }
   }

   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 2000000)
   @PrefixGameTestTemplate(false)
   public static void barrowCheck(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (!done) {
            throw new GameTestAssertException("the Barrow's check has not finished");
         }
      });
   }

   private static void say(String line) {
      HollowCrown.LOG.info("[barrow check] {}", line);
   }

   private static void check(boolean ok, String what) {
      failed += ok ? 0 : 1;
      say((ok ? "PASS " : "FAIL ") + what);
   }

   private static ServerPlayer hunter(String name) {
      ServerPlayer p = FakePlayerFactory.get(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      p.setGameMode(GameType.SURVIVAL);
      p.setInvulnerable(true);
      return p;
   }

   private static void put(ServerPlayer p, double[] at) {
      p.moveTo(site.x + at[0] + 0.5, Terrain.height(site.x, site.z) + at[1], site.z + at[2] + 0.5, 0, 0);
      p.setDeltaMovement(0, 0, 0);
   }

   private static BlockPos at(int dx, int up, int dz) {
      return new BlockPos(site.x + dx, Terrain.height(site.x, site.z) + up, site.z + dz);
   }

   /** Along a line of points, twenty ticks from one to the next. False when its end has been reached. */
   private static boolean walk(ServerPlayer p, double[][] line) {
      int i = t / 20;
      if (i >= line.length - 1) {
         put(p, line[line.length - 1]);
         return false;
      }
      double k = t % 20 / 20.0;
      double[] a = line[i], b = line[i + 1];
      put(p, new double[] {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k});
      return true;
   }

   private static int up() {
      return (int)WasteHostiles.standing(level, company).stream().filter(Entity::isAlive).count();
   }

   /** A real right click with an empty hand, as the game takes it from a hunter. */
   private static void click(ServerPlayer p, BlockPos pos) {
      p.gameMode.useItemOn(p, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
      p.closeContainer();
   }

   private static PlayerDataStorage files() throws ReflectiveOperationException {
      for (var field : MinecraftServer.class.getDeclaredFields()) {
         if (field.getType() == PlayerDataStorage.class) {
            field.setAccessible(true);
            return (PlayerDataStorage)field.get(level.getServer());
         }
      }
      throw new NoSuchFieldException("where the hunters are saved");
   }

   private static void go() {
      step++;
      t = -1;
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
         HollowCrown.LOG.error("[barrow check] FAIL crashed in step " + step, e);
         failed++;
         done = true;
      }
      if (done) {
         say(failed == 0 ? "ended, all passed" : "ended, failed: " + failed);
      }
   }

   private static void start(ServerLevel world) {
      level = world;
      site = (ValeSiteKingsBarrow)Places.of("kings-barrow");
      company = WasteHostiles.COMPANIES.stream().filter(c -> c.site().equals(site.name)).findFirst().orElseThrow();
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
      for (int cx = -4; cx <= 4; cx++) {
         for (int cz = -4; cz <= 4; cz++) {
            level.setChunkForced((site.x >> 4) + cx, (site.z >> 4) + cz, true);
         }
      }
      one = hunter("BarrowOne");
      two = hunter("BarrowTwo");
      three = hunter("BarrowThree");
      four = hunter("BarrowFour");
      Explored.listen((p, what) -> HEARD.add(p.getGameProfile().getName() + " " + what));
      began = System.currentTimeMillis();
      step = AGAIN ? 100 : 0;
   }

   private static boolean ready() {
      for (int dx = -32; dx <= 32; dx += 16) {
         for (int dz = -32; dz <= 32; dz += 16) {
            if (!level.isPositionEntityTicking(new BlockPos(site.x + dx, 100, site.z + dz))) {
               if (System.currentTimeMillis() - began > 180000) {
                  check(false, "the land did not come awake in three minutes");
                  done = true;
               }
               return false;
            }
         }
      }
      return true;
   }

   private static String sign(int dx, int up, int dz) {
      return level.getBlockEntity(at(dx, up, dz)) instanceof SignBlockEntity s
            ? java.util.Arrays.stream(s.getFrontText().getMessages(false)).map(c -> c.getString()).filter(x -> !x.isEmpty()).collect(java.util.stream.Collectors.joining(" / ")) + (s.isWaxed() ? "" : " NOT WAXED") : "none";
   }

   private static void run() throws ReflectiveOperationException {
      // hunters of this check do not tick by themselves: the places are told of them as in the game, once a second
      if (step > 0 && t % 20 == 0) {
         for (ServerPlayer p : List.of(one, two, three, four)) {
            if (level.players().contains(p)) {
               WasteHostiles.visit(level, p);
            }
         }
      }
      most = Math.max(most, step > 0 ? up() : 0);
      switch (step) {
         case 0 -> {
            if (!ready()) {
               return;
            }
            String[] is = {sign(4, -2, -11), sign(-4, -2, -11), sign(4, -5, -1), sign(-4, -5, -1), sign(3, -8, 9), sign(-3, -8, 9), sign(3, -8, 14), sign(-3, -8, 14)};
            String[] want = {"OSWIN / THE FIRST. / DIED OLD.", "BRANNOC. / DIED AT SEA. / BROUGHT HOME.", "QUEEN EDRITH. / DIED LAUGHING.", "CORVAN. / DIED OF A COLD.", "MERRIT. / DIED YOUNG. / MUCH MISSED.", "QUEEN ISOLDRA. / DIED ASLEEP.",
                  "THEODRIC. / ASKED TO GO. / WENT.", "none"};
            for (int i = 0; i < 8; i++) {
               check(is[i].equals(want[i]), "stone " + (i + 1) + ": " + is[i]);
            }
            check(level.getBlockState(at(BarrowBuild.LECTERN[0], BarrowBuild.LECTERN[1], BarrowBuild.LECTERN[2])).is(Blocks.LECTERN), "the lectern stands in the third chamber, at " + at(BarrowBuild.LECTERN[0], BarrowBuild.LECTERN[1], BarrowBuild.LECTERN[2]).toShortString());
            level.players().add(one);
            level.players().add(two);
            put(one, WALK[0]);
            put(two, WALK[0]);
            go();
         }
         case 1 -> { // both at the door
            if (t == 100) {
               check(Explored.seen(one, site.name) && Explored.seen(two, site.name), "at the door both have seen the place");
               check(!Explored.reached(one, site.name) && !Explored.reached(two, site.name), "and neither has reached the third chamber");
               go();
            }
         }
         case 2 -> { // one goes down
            if (!walk(one, WALK) && t % 20 == 19) {
               check(!Explored.reached(one, site.name), "through two chambers and on the last stair: not yet");
               go();
            }
         }
         case 3 -> { // round the third chamber, looking at everything
            if (!walk(one, ROUND)) {
               check(Explored.reached(one, site.name), "in the third chamber: reached");
               check(!Explored.reached(two, site.name), "not for the one who waited at the door");
               for (int[] p : new int[][] {{BarrowBuild.LECTERN[0], BarrowBuild.LECTERN[1], BarrowBuild.LECTERN[2]}, {3, -8, 9}, {-3, -8, 9}, {3, -8, 14}, {-3, -8, 15}, {7, -9, 8}, {-6, -9, 22}, {0, -8, 23}, {8, -8, 15}}) {
                  click(one, at(p[0], p[1], p[2]));
               }
               go();
            }
         }
         case 4 -> {
            if (t == 600) {
               check(most == 0, "walking, looking and using lectern, stones, beds and the seven things for half a minute wakes nobody");
               put(three, new double[] {0, 7, 15});
               level.players().add(three);
            } else if (t == 660) {
               check(!Explored.reached(three, site.name) && Explored.seen(three, site.name), "on the mound right above the chamber: seen, not reached");
               level.players().remove(three);
               put(two, ROUND[0]);
            } else if (t == 700) {
               check(Explored.reached(two, site.name), "the second hunter, later: reached");
               check(HEARD.stream().filter(s -> s.endsWith("reached/kings-barrow")).toList().equals(List.of("BarrowOne reached/kings-barrow", "BarrowTwo reached/kings-barrow")), "told once for each: " + HEARD);
               put(two, new double[] {0, -9, 8});
               put(one, new double[] {0, -9, 18});
               most = 0;
               click(one, site.chest());
            } else if (t == 702) {
               check(up() == 4, "the chest is opened: " + up() + " guards rise");
               for (Entity e : WasteHostiles.standing(level, company)) {
                  check(BarrowBuild.out(e.getX() - site.x - 0.5, e.getZ() - site.z - 0.5) < BarrowBuild.WIDE + 0.5 && Math.abs(e.getY() - Terrain.height(site.x, site.z) - BarrowBuild.FLOOR3 - 1) < 1.1, "   " + e.getType().toShortString() + " in the chamber at " + e.blockPosition().toShortString());
               }
               click(one, site.chest());
               click(two, site.chest());
            } else if (t == 710) {
               check(up() == 4, "opening it again brings no more: " + up());
               WasteHostiles.standing(level, company).forEach(e -> ((LivingEntity)e).hurt(level.damageSources().playerAttack(one), 1e6F));
            } else if (t == 780) {
               check(up() == 0 && WasteHostiles.cleared(one, company) && WasteHostiles.cleared(two, company), "fallen, and it counts for both who were there");
               click(one, site.chest());
            } else if (t == 800) {
               check(up() == 0, "whoever has beaten them opens the chest in peace");
               level.players().add(three);
               put(three, new double[] {0, -9, 18});
            } else if (t == 900) {
               check(up() == 0 && Explored.reached(three, site.name), "a third hunter comes: nobody rises for that, and it is reached");
               click(three, site.chest());
            } else if (t == 902) {
               check(up() == 4, "until they open the chest: " + up());
               WasteHostiles.standing(level, company).forEach(Entity::discard);
               level.players().remove(three);
               level.players().add(four);
               put(four, new double[] {0, -9, 18});
            } else if (t == 960) {
               check(up() == 0, "gone again");
               four.gameMode.destroyBlock(site.chest());
            } else if (t == 962) {
               check(!level.getBlockState(site.chest()).is(Blocks.CHEST) && up() == 4, "breaking the chest is taking as well: " + up());
               WasteHostiles.standing(level, company).forEach(Entity::discard);
               put(three, WALK[0]);
               CitadelHostiles.saved(three).remove(site.area.known); // as somebody who has only been at the door
               level.players().remove(four);
               level.players().add(three);
            } else if (t == 1000) {
               check(Explored.seen(three, site.name) && !Explored.reached(three, site.name), "somebody only at the door, before the restart");
               for (ServerPlayer p : List.of(one, two, three)) {
                  files().save(p);
               }
               level.getServer().saveEverything(true, true, true);
               done = true;
            }
         }
         case 100 -> { // after the restart
            if (!ready()) {
               return;
            }
            check(!Explored.reached(one, site.name), "before their files are read nothing is known of them");
            for (ServerPlayer p : List.of(one, two, three)) {
               files().load(p);
            }
            check(Explored.reached(one, site.name) && Explored.reached(two, site.name) && Explored.seen(one, site.name), "after a restart it is kept for each of the two");
            check(Explored.seen(three, site.name) && !Explored.reached(three, site.name), "and the one at the door has still not reached it");
            check(WasteHostiles.cleared(one, company), "the guards stay beaten");
            three.setGameMode(GameType.SURVIVAL);
            level.players().add(three);
            put(three, ROUND[0]);
            go();
         }
         case 101 -> {
            if (t == 60) {
               check(Explored.reached(three, site.name) && up() == 0, "who comes down only now has reached it too, and nobody rose");
               done = true;
            }
         }
         default -> done = true;
      }
   }
}
