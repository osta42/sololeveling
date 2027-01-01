package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Stage;
import com.huntercampaign.scenes.Thing;
import com.huntercampaign.scenes.Wagon;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Doors into what is not ours and not open: Hollow Crown, which the campaign does not compile against. */
final class EndingBridge {
   private static final Set<String> SHUT = new HashSet<>();

   private EndingBridge() {
   }

   /** Null if it cannot be had; said once. */
   static Object call(String where, String what, Object on, Class<?>[] takes, Object... with) {
      try {
         Method one = Class.forName(where).getDeclaredMethod(what, takes);
         one.setAccessible(true);
         return one.invoke(on, with);
      } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
         if (SHUT.add(where + "." + what)) {
            Campaign.LOG.warn("[campaign ending] {}.{} cannot be asked: {}", where, what, e.toString());
         }
         return null;
      }
   }

   static Object field(String where, String what, Object on) {
      try {
         Field one = Class.forName(where).getDeclaredField(what);
         one.setAccessible(true);
         return one.get(on);
      } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
         if (SHUT.add(where + "." + what)) {
            Campaign.LOG.warn("[campaign ending] {}.{} cannot be read: {}", where, what, e.toString());
         }
         return null;
      }
   }

   static boolean crown() {
      return net.neoforged.fml.ModList.get().isLoaded("hollow_crown");
   }

   /** The bosses of the Citadel that have fallen, one bit each. */
   static int fallen(ServerLevel level) {
      return crown() && call("com.hollowcrown.CitadelState", "fallen", null, new Class<?>[] {ServerLevel.class}, level) instanceof Integer bits ? bits : 0;
   }

   /** A camp or a place of Hollow Crown, x and z. */
   static int[] place(String name) {
      if (!crown()) {
         return null;
      }
      try {
         return (int[])Class.forName("com.hollowcrown.CitadelState").getMethod("place", String.class).invoke(null, name);
      } catch (ReflectiveOperationException | RuntimeException e) {
         if (SHUT.add(name)) {
            Campaign.LOG.warn("[campaign ending] Hollow Crown knows no place {}", name);
         }
         return null;
      }
   }

   static int height(int x, int z) {
      return crown() && call("com.hollowcrown.Terrain", "height", null, new Class<?>[] {int.class, int.class}, x, z) instanceof Integer y ? y : 64;
   }

   // ---------------------------------------------------------------- the stage's own

   static Entity thing(Level level, String what, ItemStack item, String label, int how) {
      return Thing.of(level, what, item, label, how);
   }

   /** Tess's cart, standing: using it is "use cart". */
   static Entity cart(Level level) {
      Entity cart = Wagon.of(level, Wagon.CART, 1);
      if (cart != null) {
         cart.getPersistentData().putString("campaign.who", "cart");
      }
      return cart;
   }

   static void dark(Play p, int in, int hold, int out) {
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p.hunter, new com.huntercampaign.scenes.Scenes.Dark(in, hold, out));
   }

   /** The town's musicians, one tick. */
   static void tune(Play p) {
      com.huntercampaign.scenes.Tune.play(p);
   }

   /** The long table in the square, and everything else as it stands. */
   static void table(ServerLevel level) {
      com.huntercampaign.places.Town.table(level);
   }

   /** Done when this scene is over, or left. */
   @SuppressWarnings("unchecked")
   static void after(Play p, Runnable what) {
      if (field(Play.class.getName(), "closing", p) instanceof java.util.List<?> closing) {
         ((java.util.List<Runnable>)closing).add(what);
      }
   }

   /** For the test: this hunter is no player, and is played for all the same. */
   static Set<java.util.UUID> tested() {
      return Stage.TESTED;
   }
}
