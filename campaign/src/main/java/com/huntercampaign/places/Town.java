package com.huntercampaign.places;

import com.huntercampaign.places.TownHouse.Extra;
import com.huntercampaign.places.TownHouse.Plan;
import com.huntercampaign.places.TownHouse.State;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Threescore, in docs/campaign/TOWN.md: built for sixty families, nine are left. Drawn whole by {@link TownKit} and put into the land
 * at once. It grows with the story: {@link #grow} adds a part and changes only the blocks that differ.
 */
public final class Town {
   /** Three more houses lived in: twelve chimneys. */
   public static final String HOMES = "homes";
   /** The long table in the square. */
   public static final String TABLE = "table";
   /** A fire in the smithy. */
   public static final String SMITHY = "smithy";
   public static final List<String> PARTS = List.of(HOMES, TABLE, SMITHY);

   /** The middle of the square in the land of seed 3220 (docs/campaign/SEED.md); a test sets its own before it builds. Only x and z count. */
   public static BlockPos origin = new BlockPos(-30141, 65, -3165);

   private Town() {
   }

   static void init() {
      Places.ALL.put("town", Town::build);
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Town::smoke);
   }

   // ---------------------------------------------------------------- for others

   /** Adds a part of {@link #PARTS}. Nothing the player has built is touched unless it stands where the new part does. */
   public static void grow(ServerLevel level, String... parts) {
      Set<String> now = new TreeSet<>(TownGround.of(level).parts);
      now.addAll(List.of(parts));
      become(level, now);
   }

   public static boolean has(ServerLevel level, String part) {
      return TownGround.of(level).parts.contains(part);
   }

   /** By number: 0 as the hunter finds it, nine chimneys; 1 the last evening of chapter 1, twelve and the long table; 2 the smithy works, the table is gone. */
   public static void stage(ServerLevel level, int stage) {
      become(level, stage <= 0 ? Set.of() : stage == 1 ? Set.of(HOMES, TABLE) : Set.of(HOMES, SMITHY));
   }

   /** How many chimneys smoke. */
   public static int chimneys(ServerLevel level) {
      return 9 + (has(level, HOMES) ? 3 : 0) + (has(level, SMITHY) ? 1 : 0);
   }

   /** The long table in the square, and everything else as it stands. */
   public static void table(ServerLevel level) {
      TownGround land = TownGround.of(level);
      if (land != null) {
         Set<String> with = new java.util.HashSet<>(land.parts);
         with.add(TABLE);
         become(level, with);
      }
   }

   static void become(ServerLevel level, Set<String> parts) {
      TownGround land = TownGround.of(level);
      if (land.middle == Long.MIN_VALUE || land.parts.equals(parts)) {
         return;
      }
      TownKit before = draw(level, land.parts), after = draw(level, parts);
      after.change(before, TownWorks::posthouse);
      after.kindle();
      land.parts.clear();
      land.parts.addAll(parts);
      land.setDirty();
   }

   /** From afar the fires' own smoke is a thread; to hunters out there each chimney gives some more, so that it can be counted from the hill. */
   private static void smoke(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD || level.getGameTime() % 5 != 0 || level.players().isEmpty()) {
         return;
      }
      for (long at : TownGround.of(level).smoke) {
         BlockPos p = BlockPos.of(at);
         for (net.minecraft.server.level.ServerPlayer hunter : level.players()) {
            double far = Math.hypot(hunter.getX() - p.getX(), hunter.getZ() - p.getZ());
            if (far > 45 && far < 300 && level.isLoaded(p) && level.getBlockState(p).is(Blocks.CAMPFIRE)) {
               level.sendParticles(hunter, net.minecraft.core.particles.ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 0, 0.0, 0.07, 0.0, 1.0);
               level.sendParticles(hunter, net.minecraft.core.particles.ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 1, 0.25, 0.3, 0.25, 0.004);
            }
         }
      }
   }

   static BlockPos middle(ServerLevel level) {
      TownGround land = TownGround.of(level);
      if (land.middle == Long.MIN_VALUE) {
         land.middle = new BlockPos(origin.getX(), land.height(level, origin.getX(), origin.getZ()), origin.getZ()).asLong();
         land.setDirty();
      }
      return BlockPos.of(land.middle);
   }

   private static TownKit looker;

   /** The top block's height after building, in the world's numbers. */
   static int ground(ServerLevel level, int x, int z) {
      BlockPos o = middle(level);
      if (looker == null || looker.level != level) {
         looker = new TownKit(level, o);
      }
      return o.getY() + looker.g(x - o.getX(), z - o.getZ());
   }

   // ---------------------------------------------------------------- building

   static void build(ServerLevel level) {
      middle(level);
      TownGround land = TownGround.of(level);
      TownKit kit = draw(level, land.parts);
      kit.place("town", land.posthouse ? TownWorks::posthouse : null);
      kit.kindle();
      land.posthouse = true;
      land.setDirty();
   }

   static TownKit draw(ServerLevel level, Set<String> parts) {
      TownKit k = new TownKit(level, middle(level));
      k.bounds = (x, z) -> !Road.mine(x, z);
      Town town = new Town(k, parts);
      town.ground();
      town.streets();
      town.houses();
      new TownWorks(k, parts).build();
      new TownSquare(k, parts).build();
      new TownGreen(k, town.all).build();
      town.walks();
      k.roofs = town.all.size() + 3;
      return k;
   }

   private TownKit k;
   private Set<String> parts;
   private final List<Plan> all = new ArrayList<>();

   private Town(TownKit k, Set<String> parts) {
      this.k = k;
      this.parts = parts;
   }

   // ---------------------------------------------------------------- the plan of the town

   /** A street: how wide, how it is laid (0 cobbles, 1 gravel, 2 trodden), and where it goes. */
   record Street(String name, double half, int kind, double... line) {
      double far(double x, double z) {
         return TownKit.far(x, z, this.line);
      }
   }

   static final Street SOUTH = new Street("south", 2.3, 0, 4, 8, 8, 17, 15, 28, 18, 42, 25, 54, 29, 64, 32, 72);
   static final Street NORTH = new Street("north", 2.3, 0, 4, -8, 3, -20, 4, -32, -4, -45, -13, -57, -26, -70, -31, -80);
   static final Street EAST = new Street("east", 2.1, 0, 10, -2, 24, -6, 36, -7, 47, -3, 60, -8);
   static final Street WEST = new Street("west", 2.1, 1, -10, 2, -24, 7, -40, 6, -54, 10, -68, 9, -78, 13);
   static final Street NORTHWEST = new Street("northwest", 1.4, 2, -40, 6, -42, -8, -37, -22, -24, -34, -8, -38, 0, -38);
   static final Street SOUTHWEST = new Street("southwest", 1.4, 2, 12, 24, -3, 27, -18, 25, -32, 29, -48, 24, -54, 10);
   static final Street SOUTHEAST = new Street("southeast", 1.4, 2, 18, 42, 31, 36, 41, 24, 42, 10, 47, -3);
   static final Street NORTHEAST = new Street("northeast", 1.4, 2, 36, -7, 37, -21, 28, -34, 15, -38, 4, -32);
   static final List<Street> STREETS = List.of(SOUTH, NORTH, EAST, WEST, NORTHWEST, SOUTHWEST, SOUTHEAST, NORTHEAST);

   /** 1 at the square's edge. */
   static double square(double x, double z) {
      return Math.hypot(x / 15.0, z / 11.5) + 0.16 * (TownKit.noise(x, 3, z, 6) - 0.5);
   }

   static boolean street(double x, double z, double more) {
      if (square(x, z) < 1 + more * 0.08) {
         return true;
      }
      for (Street s : STREETS) {
         if (s.far(x, z) < s.half + more) {
            return true;
         }
      }
      return false;
   }

   /** 1 at the town's outer edge. */
   static double edge(double x, double z) {
      return Math.hypot((x + 8) / 76.0, (z + 2) / 74.0);
   }

   /** The land the town lays anew; what lies beyond is the road's. */
   static boolean mine(double x, double z) {
      return edge(x, z) < 1 || z <= 60 && TownKit.lift(x, z) > 0.2 || z < 72 && SOUTH.far(x, z) < 5 || z > -80 && NORTH.far(x, z) < 5;
   }

   private void ground() {
      for (int x = -92; x <= 110; x++) {
         for (int z = -84; z <= 76; z++) {
            if (mine(x, z)) {
               ground(this.k, x, z);
            }
         }
      }
   }

   /** One column laid anew: grass on earth, whatever stood on it gone. Water stays water. */
   static void ground(TownKit k, int x, int z) {
      if (k.water(x, z) != null) {
         return;
      }
      int g = k.g(x, z), raw = k.raw(x, z);
      if (raw > g + 6) {
         return; // a steep bank of its own: leave it
      }
      for (int y = Math.min(raw, g - 3); y < g; y++) {
         k.set(x, y, z, y < g - 3 ? Blocks.STONE : Blocks.DIRT);
      }
      k.set(x, g, z, Blocks.GRASS_BLOCK);
      k.clear(x, z, g + 1);
   }

   private void streets() {
      for (int x = -82; x <= 66; x++) {
         for (int z = -84; z <= 74; z++) {
            double q = square(x, z);
            int kind = q < 1 ? 0 : -1;
            double in = q < 1 ? (1 - q) * 11 : -9;
            for (Street s : STREETS) {
               double far = s.half + 0.5 * (TownKit.noise(x, 5, z, 5) - 0.5) - s.far(x, z);
               if (far > 0 && (kind < 0 || s.kind < kind)) {
                  kind = s.kind;
               }
               in = Math.max(in, far);
            }
            if (kind >= 0 && this.k.water(x, z) == null) {
               pave(this.k, x, z, kind, in);
            }
         }
      }
   }

   private static final TownKit.Stuff COBBLES = TownKit.mix(Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.GRAVEL, Blocks.MOSSY_COBBLESTONE);
   /** A carted road: stones left in the earth, in patches. */
   private static final TownKit.Stuff GRAVEL = (x, y, z) -> {
      double c = TownKit.noise(x, 8, z, 4) * 0.75 + TownKit.chance(x, 8, z) * 0.25;
      return (c < 0.4 ? Blocks.COBBLESTONE : c < 0.58 ? Blocks.GRAVEL : c < 0.66 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH).defaultBlockState();
   };
   /** Trodden earth in patches, not block by block. */
   private static final TownKit.Stuff TRODDEN = (x, y, z) -> {
      double c = TownKit.noise(x, 7, z, 4) * 0.8 + TownKit.chance(x, 7, z) * 0.2;
      return (c < 0.56 ? Blocks.DIRT_PATH : c < 0.7 ? Blocks.COARSE_DIRT : Blocks.GRAVEL).defaultBlockState();
   };

   /** A street's column, with half steps where it climbs. in: how far from its edge. */
   static void pave(TownKit k, int x, int z, int kind, double in) {
      int h = k.halves(x, z), g = Math.floorDiv(h, 2);
      k.keep(x, z);
      if (in < 0.55 && TownKit.chance(x, 1, z) < 0.3) {
         return; // the grass comes in from the edges
      }
      boolean half = false;
      for (int a = -1; a <= 1 && Math.floorMod(h, 2) == 1; a++) {
         half |= k.g(x + a, z) > g || k.g(x, z + a) > g || k.g(x + 2 * a, z) > g || k.g(x, z + 2 * a) > g;
      }
      BlockState s = (kind == 0 ? COBBLES : kind == 1 ? GRAVEL : TRODDEN).at(x, g, z);
      if (half) {
         // a path does not bear a slab
         k.set(x, g, z, s.is(Blocks.DIRT_PATH) ? Blocks.COARSE_DIRT.defaultBlockState() : s);
         double c = TownKit.noise(x, 2, z, 3) * 0.6 + TownKit.chance(x, 2, z) * 0.4;
         k.set(x, g + 1, z, TownKit.slab(kind == 2 ? Blocks.MUD_BRICK_SLAB : c < 0.5 ? Blocks.COBBLESTONE_SLAB : c < 0.62 ? Blocks.ANDESITE_SLAB : kind == 1 ? Blocks.MUD_BRICK_SLAB : Blocks.STONE_BRICK_SLAB, false));
      } else {
         k.set(x, g, z, s);
      }
   }

   // ---------------------------------------------------------------- the houses

   private record Shape(int w, int d, int floors, Extra... extras) {
   }

   private static final Shape[] SHAPES = {
         new Shape(4, 3, 1, Extra.ALONG, Extra.PORCH), new Shape(3, 4, 2, Extra.JETTY), new Shape(5, 3, 1, Extra.ALONG, Extra.WING), new Shape(3, 3, 2, Extra.STEEP),
         new Shape(4, 4, 2, Extra.ALONG, Extra.DORMERS), new Shape(3, 3, 1, Extra.STEEP, Extra.STONE), new Shape(4, 3, 1, Extra.ALONG, Extra.BACKLEAN), new Shape(3, 4, 3, Extra.JETTY),
         new Shape(5, 3, 2, Extra.ALONG, Extra.HIP, Extra.STONE), new Shape(4, 3, 1, Extra.LEAN, Extra.PORCH), new Shape(5, 4, 1, Extra.ALONG, Extra.DORMERS, Extra.LEAN), new Shape(3, 4, 2, Extra.LEAN),
         new Shape(4, 3, 2, Extra.ALONG, Extra.JETTY), new Shape(4, 3, 1, Extra.ALONG, Extra.STONE, Extra.LEAN), new Shape(3, 5, 2, Extra.STEEP, Extra.JETTY)};

   /** Who lives there: the trade decides what stands inside. */
   private static final String[] TRADES = {"widow", "weaver", "maps", "baker", "ringer", "farmer", "fisher", "carpenter", "weaver", "farmer", "baker"};

   private final Set<Long> taken = new java.util.HashSet<>();

   private void houses() {
      TownWorks.PLOTS.forEach(r -> this.take(r[0], r[1], r[2], r[3]));
      List<Plan> found = new ArrayList<>();
      int n = 0;
      for (Street s : STREETS) {
         for (int i = 0; i + 3 < s.line.length; i += 2) {
            double ax = s.line[i], az = s.line[i + 1], dx = s.line[i + 2] - ax, dz = s.line[i + 3] - az, len = Math.hypot(dx, dz);
            for (double at = 0; at < len; at += 1) {
               for (int side = -1; side <= 1; side += 2) {
                  double nx = -dz / len * side, nz = dx / len * side;
                  Direction out = Math.abs(nx) > Math.abs(nz) ? nx > 0 ? Direction.EAST : Direction.WEST : nz > 0 ? Direction.SOUTH : Direction.NORTH;
                  double slant = Math.max(Math.abs(nx), Math.abs(nz));
                  for (int back = 0; back < 2 * 6 && n < 40; back++) {
                     Shape shape = SHAPES[Math.floorMod(n * 4 + 1 + back / 2 * 4, SHAPES.length)];
                     if (az + dz * at / len > 34 && (shape.floors > 1 || has(shape, Extra.STEEP))) {
                        continue; // low roofs on the side of the hill, or they would hide the town
                     }
                     double off = (s.half + shape.d + 1.8 + back % 2 * 2 + (shape.w * Math.sqrt(1 - slant * slant)) * 0.9 + (has(shape, Extra.PORCH) ? 1.5 : 0)) / slant;
                     int x = (int) Math.round(ax + dx * at / len + (out.getStepX() != 0 ? Math.signum(nx) * off : 0)), z = (int) Math.round(az + dz * at / len + (out.getStepZ() != 0 ? Math.signum(nz) * off : 0));
                     Plan p = new Plan(n, x, z, out.getOpposite(), shape.w, shape.d, shape.floors, Math.floorMod(n * 5 + n / 6, 6), State.SHUT, "", EnumSet.of(shape.extras[0], shape.extras));
                     if (this.fits(p)) {
                        found.add(p);
                        n++;
                        break;
                     }
                  }
               }
            }
         }
      }
      this.settle(found);
   }

   private static boolean has(Shape s, Extra e) {
      return List.of(s.extras).contains(e);
   }

   private void take(int x0, int z0, int x1, int z1) {
      for (int x = x0; x <= x1; x++) {
         for (int z = z0; z <= z1; z++) {
            this.taken.add(TownKit.key(x, 0, z));
         }
      }
   }

   /** The ground it needs with its eaves, its additions, and a way round it. */
   private boolean fits(Plan p) {
      TownTurn t = new TownTurn(this.k, p.x(), p.z(), p.front());
      int u0 = -p.w() - (p.has(Extra.LEAN) ? 4 : p.has(Extra.ALONG) ? 2 : 1), u1 = p.w() + (p.has(Extra.WING) ? 6 : p.has(Extra.ALONG) ? 2 : 1), v0 = -p.d() - (p.has(Extra.BACKLEAN) ? 4 : p.has(Extra.ALONG) ? 1 : 2), v1 = p.d() + (p.has(Extra.PORCH) ? 4 : 2);
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            int x = t.x(u, v), z = t.z(u, v);
            if (this.taken.contains(TownKit.key(x, 0, z)) || edge(x, z) > 0.94 || x < -70 || street(x, z, v > p.d() + 1 ? -0.5 : 0.4)) {
               return false;
            }
         }
      }
      this.take(Math.min(t.x(u0, v0), t.x(u1, v1)), Math.min(t.z(u0, v0), t.z(u1, v1)), Math.max(t.x(u0, v0), t.x(u1, v1)), Math.max(t.z(u0, v0), t.z(u1, v1)));
      return true;
   }

   /** Who is still there: eight houses well apart, so that their smoke can be counted (the ninth is the inn's); three more come later. */
   private void settle(List<Plan> found) {
      List<Plan> lived = new ArrayList<>();
      List<double[]> smoke = new ArrayList<>();
      smoke.add(new double[]{TownWorks.INN_X, TownWorks.INN_Z});
      while (lived.size() < 11) {
         Plan best = null;
         double most = -1;
         for (Plan p : found) {
            if (lived.contains(p) || p.has(Extra.BACKLEAN) && !p.has(Extra.ALONG) || Math.hypot(p.x(), p.z()) > 50) {
               continue;
            }
            // seen from the hill it is the angle that keeps two columns of smoke apart
            double a = Math.atan2(p.x() - TownKit.HILL_X, TownKit.HILL_Z - p.z()), near = 1e9;
            for (double[] q : smoke) {
               near = Math.min(near, Math.abs(a - Math.atan2(q[0] - TownKit.HILL_X, TownKit.HILL_Z - q[1])) * 110 + 0.12 * Math.hypot(p.x() - q[0], p.z() - q[1]));
            }
            near -= 0.03 * Math.hypot(p.x(), p.z());
            if (near > most) {
               most = near;
               best = p;
            }
         }
         if (best == null) {
            break;
         }
         lived.add(best);
         smoke.add(new double[]{best.x(), best.z()});
      }
      for (Plan p : found) {
         int home = lived.indexOf(p);
         boolean now = home >= 0 && (home < 8 || this.parts.contains(HOMES));
         double e = edge(p.x(), p.z()), c = TownKit.chance(p.x(), 50, p.z());
         State state = now ? State.LIVED : home >= 0 ? State.SHUT : e + c * 0.5 > 1.12 ? State.RUIN : e + c * 0.6 > 0.72 ? State.FAILING : State.SHUT;
         Plan q = new Plan(p.n(), p.x(), p.z(), p.front(), p.w(), p.d(), p.floors(), p.look(), state, home >= 0 ? TRADES[home] : "", p.extras());
         TownHouse house = new TownHouse(this.k, q);
         house.build();
         house.path();
         if (home >= 0) {
            house.door("town.home." + (home + 1));
         }
         this.all.add(q);
      }
   }

   /** Places to stand by day, in the streets, some eight to twelve steps apart. */
   private void walks() {
      int n = 0;
      List<int[]> had = new ArrayList<>();
      for (Street s : STREETS) {
         for (int i = 0; i + 3 < s.line.length; i += 2) {
            double ax = s.line[i], az = s.line[i + 1], dx = s.line[i + 2] - ax, dz = s.line[i + 3] - az, len = Math.hypot(dx, dz);
            for (double at = 3; at < len; at += 5) {
               int x = (int) Math.floor(ax + dx * at / len), z = (int) Math.floor(az + dz * at / len);
               if (x < -74 || had.stream().anyMatch(h -> Math.hypot(h[0] - x, h[1] - z) < 10)) {
                  continue;
               }
               double y = stand(this.k, x, z);
               if (!Double.isNaN(y)) {
                  had.add(new int[]{x, z});
                  this.k.spot("town.walk." + ++n, x + 0.5, y, z + 0.5, (float) Math.toDegrees(Math.atan2(-dx, dz)));
               }
            }
         }
      }
      this.named("town.gate", 28, 61, 180 - 20);
      this.named("town.square", 2, 9, 180);
      this.named("town.streetend", 58, -7, 90);
      this.named("town.toll", 3, -33, 0);
   }

   private void named(String name, int x, int z, float yaw) {
      spot(this.k, name, x, z, yaw);
   }

   /** On this column or the nearest one where somebody can stand. */
   static void spot(TownKit k, String name, int x, int z, float yaw) {
      for (int r = 0; r < 6; r++) {
         for (int a = -r; a <= r; a++) {
            for (int b = -r; b <= r; b++) {
               double y = Math.max(Math.abs(a), Math.abs(b)) == r ? stand(k, x + a, z + b) : Double.NaN;
               if (!Double.isNaN(y)) {
                  k.spot(name, x + a + 0.5, y, z + b + 0.5, yaw);
                  return;
               }
            }
         }
      }
      throw new IllegalStateException("no room for " + name);
   }

   /** Where feet are on this column of the drawing, or not a number when it is not free for somebody two high. */
   static double stand(TownKit k, int x, int z) {
      for (int y = k.g(x, z) + 2; y > k.g(x, z) - 3; y--) {
         BlockState s = k.get(x, y, z);
         if (s == null || s.isAir()) {
            continue;
         }
         var shape = s.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
         if (shape.isEmpty()) {
            continue;
         }
         double top = shape.max(Direction.Axis.Y);
         for (int up = 1; up <= 3; up++) {
            BlockState over = k.get(x, y + up, z);
            if (over != null && !over.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty() && (up < 3 || top > 0.9 && top < 1.0)) {
               return Double.NaN;
            }
         }
         return top > 1.0 || !s.getFluidState().isEmpty() ? Double.NaN : y + top;
      }
      return Double.NaN;
   }
}
