package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import com.huntercampaign.Fields;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The town and the road on a field: -Pfield=town, "[field town]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_town")
public final class TownTest {
   private static int step, wait, passed, failed;
   private static boolean finished;

   private TownTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 100000)
   @PrefixGameTestTemplate(false)
   public static void town(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (Fields.on("town") && !finished) {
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
      Campaign.LOG.info("[field town] {} {}", good ? "ok  " : "FAIL", what);
   }

   /** Everything as it was at the first look, or else a line for each block that is not. */
   private static void same(ServerLevel level, String what) {
      List<String> out = TownCheck.differ(level);
      out.stream().limit(25).forEach(line -> Campaign.LOG.info("[field town]      {}", line));
      check(what + " (" + out.size() + " blocks differ)", out.isEmpty());
   }

   private static void spots(ServerLevel level, String when) {
      List<String> faults = TownCheck.run(level);
      faults.forEach(fault -> Campaign.LOG.info("[field town]      {}", fault));
      spilled(level, when);
      check("every spot is set, free and can be walked to, " + when + " (" + (Spots.under(level, "town.").size() + Spots.under(level, "road.").size()) + " spots, " + faults.size() + " faults)", faults.isEmpty());
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (finished || !Fields.on("town") || ++wait < 20) {
         return;
      }
      ServerLevel level = event.getServer().overworld();
      long began = System.nanoTime();
      try {
         switch (step++) {
            case 0 -> {
               BlockPos o = Fields.origin("town");
               Town.origin = o;
               BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
               for (int x = -122; x <= 194; x++) {
                  for (int z = -270; z <= 194; z++) {
                     if (Town.edge(x, z) < 1.25 || Road.far(x, z) < 22 || TownKit.lift(x, z) > 0) {
                        for (int y = 246; y <= 249; y++) {
                           level.setBlock(p.set(o.getX() + x, y, o.getZ() + z), (y == 249 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                        }
                     }
                  }
               }
            }
            case 1 -> Places.ALL.get("town").build(level);
            case 2 -> Places.ALL.get("road").build(level);
            case 3 -> {
               spots(level, "as it is found");
               int smoke = TownCheck.smoke(level), roofs = Town.draw(level, java.util.Set.of()).roofs;
               TownGround land = TownGround.of(level);
               for (long at : land.smoke) {
                  BlockPos fire = BlockPos.of(at);
                  if (!level.getBlockState(fire).is(Blocks.CAMPFIRE) || !level.canSeeSky(fire.above())) {
                     Campaign.LOG.info("[field town]      no smoke from {}: {} under {}", fire.subtract(Town.middle(level)), level.getBlockState(fire), level.getBlockState(fire.above()));
                  }
               }
               check("nine chimneys smoke (" + smoke + ")", smoke == 9 && Town.chimneys(level) == 9);
               check("some forty roofs (" + roofs + ")", roofs >= 37 && roofs <= 46);
               TownCheck.sum(level);
            }
            case 4 -> {
               Places.ALL.get("town").build(level);
               Places.ALL.get("road").build(level);
               same(level, "built again it is the same");
            }
            case 5 -> {
               // what the player does to the house stays
               Spots.Spot bed = Spots.get(level, "town.posthouse.bed");
               BlockPos mine = BlockPos.containing(bed.at()).above(4);
               level.setBlock(mine, Blocks.OAK_PLANKS.defaultBlockState(), 2);
               Town.stage(level, 1);
               int smoke = TownCheck.smoke(level);
               check("twelve chimneys on the last evening (" + smoke + ")", smoke == 12 && Town.chimneys(level) == 12);
               spots(level, "with the long table");
               Places.ALL.get("town").build(level);
               check("what is built in the post house stays", level.getBlockState(mine).is(Blocks.OAK_PLANKS));
               level.setBlock(mine, Blocks.AIR.defaultBlockState(), 2);
               Town.stage(level, 0);
               same(level, "and back again it is as before");
            }
            case 6 -> {
               Road.cart(level, false);
               Road.wreck(level, false);
               check("the carts can be taken away", !TownCheck.differ(level).isEmpty());
               Road.cart(level, true);
               Road.wreck(level, true);
               same(level, "and come back the same");
            }
            default -> {
               finished = true;
               Campaign.LOG.info("[field town] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
               return;
            }
         }
         Campaign.LOG.info("[field town] step {} took {} ms", step - 1, (System.nanoTime() - began) / 1000000);
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field town] FAIL step " + (step - 1), e);
         failed++;
      }
   }

   /** What lies spilled by the cart can be seen from the road and is not one heap: a sack once lay behind the hedge. */
   private static void spilled(ServerLevel level, String when) {
      Spots.Spot load = Spots.get(level, "road.load");
      for (double[] row : new double[][] {{-2.5, 1.25, 5}, {-2.6, 2.6, 3}}) {
         java.util.List<net.minecraft.world.phys.Vec3> all = new java.util.ArrayList<>();
         for (int i = 0; i < row[2]; i++) {
            all.add(com.huntercampaign.scenes.Chapter1.load(level, load, row[0] + i * row[1], row[2] == 5 ? i % 2 * 0.5 : i == 1 ? 0.8 : 0.2));
         }
         double nearest = 99.0;
         for (int i = 0; i < all.size(); i++) {
            for (int j = 0; j < i; j++) {
               nearest = Math.min(nearest, all.get(i).distanceTo(all.get(j)));
            }
         }
         check((int)row[2] + " things by the cart are all in sight, " + when + " " + all, all.stream().allMatch(at -> com.huntercampaign.scenes.Chapter1.seen(level, load, at)));
         check((int)row[2] + " things by the cart lie apart, " + when + " (" + nearest + ")", nearest > 0.95);
      }
   }
}
