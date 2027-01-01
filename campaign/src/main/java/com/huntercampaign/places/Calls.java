package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.huntercampaign.Talk;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Stage;
import com.sololeveling.PlayerData;
import com.sololeveling.Sys;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The System calls a hunter to a hunt or a gate whenever its clock runs out, in the middle of a scene too (docs/campaign/PACK.md).
 * While the story goes on it holds its calls back where the story is: near any of its places, in a talk, and while the screen is
 * bare. The call is put off, not lost: it comes ten seconds or so after the hunter is out in the open land again. What is already
 * open stays open. After the last step everything is as in the ordinary game.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Calls {
   private static final double NEAR = 72.0;
   private static final int LATER = 200;
   private static final String[] CLOCKS = {"hunt.next", "gate.next"};

   private Calls() {
   }

   /** Hunts look at their clock when the hunter's ticks are at 0 of 100, gates at 50: this is before both. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer hunter && hunter.tickCount % 50 == 0 && waits(hunter)) {
         later(hunter);
      }
   }

   public static boolean waits(ServerPlayer hunter) {
      String step = Steps.now(hunter);
      if (step.isEmpty() || step.equals("end")) {
         return false;
      }
      Play play = Stage.of(hunter);
      return Talk.talking(hunter) || play != null && play.bare() || near(hunter);
   }

   private static boolean near(ServerPlayer hunter) {
      if (!(hunter.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
         return false;
      }
      for (Spots.Spot spot : Spots.all(level)) {
         double dx = spot.at().x - hunter.getX(), dz = spot.at().z - hunter.getZ();
         if (dx * dx + dz * dz < NEAR * NEAR) {
            return true;
         }
      }
      return false;
   }

   private static void later(ServerPlayer hunter) {
      PlayerData data = Sys.data(hunter);
      long soon = hunter.serverLevel().getGameTime() + LATER;
      for (String clock : CLOCKS) {
         long next = data.time(clock);
         if (next != 0L && next < soon) { // 0: it has not begun to run
            data.time(clock, soon);
         }
      }
   }
}
