package com.sololeveling;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The ground of floor 7, cell by cell (docs/floors/07-drowned-stables.md, "How the water is laid"): one flat grid says what
 * is rock, water and dry stone. The blocks are laid by it and the beasts find their way over it, under water and on foot,
 * so the two can never disagree. It also keeps what the water does to hunters.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class Floor07Water {
   static final int X = 60, Z = 70, WIDE = X * 2 + 1, LONG = Z * 2 + 1;
   /** What a cell is. UNDER is water with something over it: beasts swim through, nobody walks there. */
   static final byte ROCK = 0, WATER = 1, LAMP = 2, DRY = 3, UNDER = 4, POST = 5;
   static final byte[] KIND = new byte[WIDE * LONG];
   /** Cells a body three wide can stand in the middle of. */
   private static final boolean[] ROOM = new boolean[WIDE * LONG];
   /** The mounting stones in the circle. */
   static final int[][] STONES = {{14, -26}, {-14, -26}, {17, -46}, {-17, -46}};

   /** The lamps that burn under the water. */
   static final int[][] LAMPS = lamps();
   static final double CIRCLE = -38;

   static {
      paint();
      for (int z = -Z + 1; z < Z; z++) {
         for (int x = -X + 1; x < X; x++) {
            boolean free = true;
            for (int i = 0; i < 9 && free; i++) {
               free = walks(x + i % 3 - 1, z + i / 3 - 1);
            }
            ROOM[at(x, z)] = free;
         }
      }
   }

   private Floor07Water() {
   }

   static int at(int x, int z) {
      return (z + Z) * WIDE + x + X;
   }

   static byte kind(int x, int z) {
      return Math.abs(x) > X || Math.abs(z) > Z ? ROCK : KIND[at(x, z)];
   }

   /** Water to be under in. */
   static boolean wet(int x, int z) {
      byte k = kind(x, z);
      return k == WATER || k == LAMP || k == UNDER;
   }

   /** Open: water or stone one can stand in. */
   static boolean walks(int x, int z) {
      byte k = kind(x, z);
      return k == WATER || k == LAMP || k == DRY;
   }

   static boolean room(int x, int z) {
      return Math.abs(x) < X && Math.abs(z) < Z && ROOM[at(x, z)];
   }

   private static void fill(int x0, int x1, int z0, int z1, byte kind) {
      for (int z = z0; z <= z1; z++) {
         for (int x = x0; x <= x1; x++) {
            KIND[at(x, z)] = kind;
         }
      }
   }

   private static void both(int x0, int x1, int z0, int z1, byte kind) {
      fill(x0, x1, z0, z1, kind);
      fill(-x1, -x0, z0, z1, kind);
   }

   private static void paint() {
      // the waters
      fill(-57, 57, 42, 49, WATER);
      fill(-10, 10, -8, 41, WATER);
      both(12, 32, -8, 41, WATER);
      both(36, 57, -8, 41, WATER);
      fill(-57, 57, 14, 19, WATER);
      fill(-57, 57, -14, -9, WATER);
      // the partitions of the stalls
      for (int i = 0; i < 8; i++) {
         int z = 41 - 7 * i;
         both(12, 18, z, z, POST);
         both(26, 32, z, z, POST);
      }
      // the yard and the two rooms, their doors
      fill(-14, 14, 51, 68, DRY);
      fill(-7, 7, 50, 50, DRY);
      both(29, 57, -56, -20, DRY);
      both(40, 46, -19, -15, DRY);
      both(22, 28, -41, -35, DRY);
      // the turning circle
      for (int z = -62; z <= -14; z++) {
         for (int x = -24; x <= 24; x++) {
            if (Math.hypot(x, z - CIRCLE) <= 24.2) {
               KIND[at(x, z)] = WATER;
            }
         }
      }
      fill(-9, 9, -17, -13, WATER);
      // dry ground
      fill(50, 57, -14, 49, DRY);
      for (int z : new int[] {28, 0}) {
         both(12, 18, z, z + 5, DRY);
         both(26, 32, z, z + 5, DRY);
      }
      fill(-4, 4, 31, 37, DRY);
      fill(-5, 5, 15, 18, DRY);
      fill(-3, 3, 16, 17, POST);
      both(22, 25, 1, 7, DRY);
      fill(-53, -42, 29, 34, DRY);
      fill(-51, -44, 31, 32, POST);
      fill(-49, -40, 2, 7, DRY);
      fill(-47, -42, 4, 5, POST);
      for (int[] s : STONES) {
         for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
               if (Math.hypot(x, z) <= 2.6) {
                  KIND[at(s[0] + x, s[1] + z)] = DRY;
               }
            }
         }
      }
      fill(-9, 9, -57, -35, DRY);
      fill(-3, 3, -53, -39, POST);
      // the pile: beasts pass under it
      fill(-10, 10, -6, 4, UNDER);
      for (int[] l : LAMPS) {
         if (KIND[at(l[0], l[1])] == WATER) {
            KIND[at(l[0], l[1])] = LAMP;
         }
      }
   }

   private static int[][] lamps() {
      int[][] some = {{0, 44}, {-14, 45}, {14, 45}, {-28, 45}, {28, 45}, {-42, 45}, {42, 45}, {-54, 45}, {-7, 39}, {7, 39}, {-7, 26}, {7, 26}, {-8, 11}, {8, 11}, {-22, 37}, {22, 37},
         {-20, 27}, {20, 27}, {-22, 11}, {22, 11}, {-20, -4}, {20, -4}, {-54, 24}, {-40, 17}, {-54, 11}, {-52, -3}, {40, 17}, {43, 30}, {43, 4}, {-28, -11}, {28, -11}, {-50, -11},
         {14, -11}, {-14, -11}};
      int[][] all = Arrays.copyOf(some, 46);
      for (int i = 0; i < 12; i++) {
         double a = i * Math.PI / 6 + 0.26;
         all[34 + i] = new int[] {(int)Math.round(21 * Math.sin(a)), (int)Math.round(CIRCLE + 21 * Math.cos(a))};
      }
      return all;
   }

   /** The height of dry ground in half blocks over the floor: the dais has three steps. */
   static int steps(int x, int z) {
      return Math.clamp(Math.min(9 - Math.abs(x), Math.min(z + 57, -35 - z)), 0, 3);
   }

   // ---------------------------------------------------------------- finding the way

   /** How far every cell is from one hunter, for swimmers and for walkers. Worked out again when they have moved. */
   static final class Field {
      private int x = 999, z = 999;
      private long when;
      final short[] swim = new short[WIDE * LONG], walk = new short[WIDE * LONG];
   }

   private static final Map<UUID, Field> FIELDS = new HashMap<>();
   private static final int[] QUEUE = new int[WIDE * LONG];
   private static final int[] SIDES = {1, -1, WIDE, -WIDE, WIDE + 1, WIDE - 1, -WIDE + 1, -WIDE - 1};

   /** {@code x} and {@code z} are the hunter's own, in the floor's places. */
   static Field field(ServerPlayer hunter, double x, double z) {
      Field f = FIELDS.computeIfAbsent(hunter.getUUID(), k -> new Field());
      long now = hunter.level().getGameTime();
      int cx = (int)Math.round(x), cz = (int)Math.round(z);
      if (f.when > now || f.x == 999 || now - f.when >= 10 && (cx != f.x || cz != f.z)) {
         f.x = cx;
         f.z = cz;
         f.when = now;
         spread(f.swim, cx, cz, true);
         spread(f.walk, cx, cz, false);
      }
      return f;
   }

   private static boolean may(int at, boolean swim) {
      return swim ? KIND[at] == WATER || KIND[at] == LAMP || KIND[at] == UNDER : ROOM[at];
   }

   private static void spread(short[] far, int cx, int cz, boolean swim) {
      Arrays.fill(far, Short.MAX_VALUE);
      int head = 0, tail = 0;
      // from the nearest cells that will do: the hunter may stand on an island, or against a wall
      for (int r = 0; r <= 14 && tail == 0; r++) {
         for (int z = cz - r; z <= cz + r; z++) {
            for (int x = cx - r; x <= cx + r; x++) {
               if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) == r && Math.abs(x) <= X && Math.abs(z) <= Z && may(at(x, z), swim)) {
                  far[at(x, z)] = (short)r;
                  QUEUE[tail++] = at(x, z);
               }
            }
         }
      }
      while (head < tail) {
         int c = QUEUE[head++];
         for (int i = 0; i < 8; i++) {
            int n = c + SIDES[i];
            if (n < 0 || n >= far.length || far[n] != Short.MAX_VALUE || !may(n, swim)) {
               continue;
            }
            if (i > 3 && !(may(c + (SIDES[i] > 0 ? WIDE : -WIDE), swim) && may(c + SIDES[i] - (SIDES[i] > 0 ? WIDE : -WIDE), swim))) {
               continue; // not round a corner
            }
            far[n] = (short)(far[c] + 1);
            QUEUE[tail++] = n;
         }
      }
   }

   /** The next place to make for from here: a few cells down the field, as far as the way there is straight. Null if there is none. */
   static double[] next(short[] far, double x, double z, boolean swim) {
      int cx = (int)Math.round(x), cz = (int)Math.round(z);
      if (Math.abs(cx) >= X || Math.abs(cz) >= Z) {
         return null;
      }
      int c = at(cx, cz);
      if (far[c] == Short.MAX_VALUE) {
         int[] near = nearest(cx, cz, 6, swim);
         return near == null ? null : new double[] {near[0], near[1]};
      }
      int best = c;
      for (int step = 0; step < 4; step++) {
         int from = best;
         for (int side : SIDES) {
            int n = from + side;
            if (n >= 0 && n < far.length && far[n] < far[best]) {
               best = n;
            }
         }
         if (best == from) {
            break;
         }
         if (step > 0 && !straight(x, z, best % WIDE - X, best / WIDE - Z, swim)) {
            best = from;
            break;
         }
      }
      return new double[] {best % WIDE - X, best / WIDE - Z};
   }

   static boolean straight(double x, double z, double tx, double tz, boolean swim) {
      double d = Math.hypot(tx - x, tz - z);
      for (double t = 0.4; t < d; t += 0.4) {
         int px = (int)Math.round(x + (tx - x) * t / d), pz = (int)Math.round(z + (tz - z) * t / d);
         if (Math.abs(px) >= X || Math.abs(pz) >= Z || !may(at(px, pz), swim)) {
            return false;
         }
      }
      return true;
   }

   /** The nearest cell to be under in, or to stand in. */
   static int[] nearest(int cx, int cz, int reach, boolean swim) {
      int[] best = null;
      double least = 1e9;
      for (int z = Math.max(1 - Z, cz - reach); z <= Math.min(Z - 1, cz + reach); z++) {
         for (int x = Math.max(1 - X, cx - reach); x <= Math.min(X - 1, cx + reach); x++) {
            double d = Math.hypot(x - cx, z - cz);
            if (d < least && may(at(x, z), swim)) {
               least = d;
               best = new int[] {x, z};
            }
         }
      }
      return best;
   }

   /** The nearest place in water with room to come up in. */
   static int[] rising(double fx, double fz, int reach) {
      int cx = (int)Math.round(fx), cz = (int)Math.round(fz);
      int[] best = null;
      double least = 1e9;
      for (int z = cz - reach; z <= cz + reach; z++) {
         for (int x = cx - reach; x <= cx + reach; x++) {
            double d = Math.hypot(x - fx, z - fz);
            if (d < least && room(x, z) && wet(x, z)) {
               least = d;
               best = new int[] {x, z};
            }
         }
      }
      return best;
   }

   /** How much of a ring lies in water, from 0 to 1. */
   static double ringed(double x, double z, double radius) {
      int in = 0;
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * i / 24;
         in += wet((int)Math.round(x + Math.cos(a) * radius), (int)Math.round(z + Math.sin(a) * radius)) ? 1 : 0;
      }
      return in / 24.0;
   }

   // ---------------------------------------------------------------- burning oil

   /** Oil that burns on the water, in the world's places. */
   private record Fire(double x, double z, double radius, long until) {
   }

   private static final List<Fire> FIRES = new ArrayList<>();

   static void fire(double x, double z, double radius, long until) {
      FIRES.add(new Fire(x, z, radius, until));
   }

   static boolean burning(double x, double z, long now) {
      FIRES.removeIf(f -> f.until < now || f.until > now + 1000);
      return FIRES.stream().anyMatch(f -> Math.hypot(f.x - x, f.z - z) < f.radius);
   }

   static void forget() {
      FIRES.clear();
      FIELDS.clear();
      Floor07Beast.FALLS.clear();
      Floor07Halter.TIES.clear();
   }

   // ---------------------------------------------------------------- hunters in the water

   private static final ResourceLocation WADE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "floor07_wade"), STRIDE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "floor07_stride");
   private static final AttributeModifier WADING = new AttributeModifier(WADE, 1.0, AttributeModifier.Operation.ADD_VALUE),
      STRIDING = new AttributeModifier(STRIDE, 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

   /** Nobody is slowed here: hunters move in it as on land, and a little faster than they walk, since no one can sprint in it. */
   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         boolean here = Floors.floor(player) == 7;
         set(player.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY), WADING, here);
         set(player.getAttribute(Attributes.MOVEMENT_SPEED), STRIDING, here && player.isInWater() && !player.isSprinting());
      }
   }

   private static void set(AttributeInstance attribute, AttributeModifier modifier, boolean on) {
      if (attribute != null && attribute.hasModifier(modifier.id()) != on) {
         if (on) {
            attribute.addTransientModifier(modifier);
         } else {
            attribute.removeModifier(modifier.id());
         }
      }
   }

   private static boolean pail(Player player, net.minecraft.world.item.ItemStack held) {
      return held.getItem() instanceof BucketItem && !player.isCreative() && player instanceof ServerPlayer hunter && Floors.floor(hunter) == 7;
   }

   /** The water is not to be carried off, and none poured in. */
   @SubscribeEvent
   public static void onPail(PlayerInteractEvent.RightClickItem event) {
      if (pail(event.getEntity(), event.getItemStack())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onPail(PlayerInteractEvent.RightClickBlock event) {
      if (pail(event.getEntity(), event.getItemStack())) {
         event.setCanceled(true);
      }
   }

}
