package com.huntercampaign.places;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One house of Threescore: stone below, timber and daub above, slate on top, a stack at the gable. What differs: size, storeys, which
 * way the ridge runs, an upper floor that leans out, a wing, a lean-to, dormers, a porch, colours, and how long it has stood empty.
 */
final class TownHouse {
   /** Lived in; shut up when its people left; let go, with holes in the roof; fallen in. */
   enum State {
      LIVED, SHUT, FAILING, RUIN
   }

   enum Extra {
      JETTY, WING, LEAN, DORMERS, PORCH, STEEP, HIP, ALONG, STONE, BACKLEAN
   }

   /** Middle, where the door looks, half width and half depth, storeys, colours (0 to 5), state, what is made there, and its shape. */
   record Plan(int n, int x, int z, Direction front, int w, int d, int floors, int look, State state, String trade, java.util.Set<Extra> extras) {
      boolean has(Extra e) {
         return this.extras.contains(e);
      }

      Plan as(State s) {
         return new Plan(this.n, this.x, this.z, this.front, this.w, this.d, this.floors, this.look, s, this.trade, this.extras);
      }
   }

   static final TownKit.Stuff RUBBLE = TownKit.mix(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.MOSSY_COBBLESTONE);
   static final TownKit.Stuff MOSSY = TownKit.mix(Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE, Blocks.MOSSY_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE);
   static final int STOREY = 4;

   private final TownKit k;
   private final TownTurn t;
   private final Plan p;
   private final int w, d;
   /** The floor's block. */
   final int f;
   private final Block post, beam;
   private final TownKit.Stuff stone, daub, boards;
   private final boolean jetty, along, empty, ruin;
   private int doorAt;

   TownHouse(TownKit k, Plan p) {
      this.k = k;
      this.p = p;
      this.t = new TownTurn(k, p.x, p.z, p.front);
      this.w = p.w;
      this.d = p.d;
      this.empty = p.state != State.LIVED;
      this.ruin = p.state == State.RUIN;
      this.jetty = p.has(Extra.JETTY) && p.floors > 1;
      this.along = p.has(Extra.ALONG);
      this.doorAt = this.w >= 4 ? (p.n % 2 == 0 ? -1 : 1) * (this.w >= 5 ? 2 : 1) : p.n % 3 - 1;
      int top = -999;
      for (int u = -this.w; u <= this.w; u++) {
         for (int v = -this.d; v <= this.d; v++) {
            top = Math.max(top, this.t.g(u, v));
         }
      }
      // not more than one step above the street before the door
      this.f = Math.min(top, this.t.g(this.doorAt, this.d + 2) + 2);
      boolean dark = p.look % 2 == 0;
      this.post = dark ? Blocks.DARK_OAK_LOG : Blocks.SPRUCE_LOG;
      this.beam = dark ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.STRIPPED_SPRUCE_LOG;
      this.stone = this.empty ? MOSSY : switch (p.look % 3) {
         case 0 -> RUBBLE;
         case 1 -> TownKit.mix(Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);
         default -> TownKit.mix(Blocks.TUFF_BRICKS, Blocks.COBBLESTONE, Blocks.TUFF, Blocks.ANDESITE);
      };
      TownKit.Stuff plaster = switch (p.look) {
         case 0 -> TownKit.mix(Blocks.MUSHROOM_STEM, Blocks.CALCITE, Blocks.MUSHROOM_STEM);
         case 1 -> TownKit.mix(Blocks.WHITE_TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.SMOOTH_SANDSTONE);
         case 2 -> TownKit.mix(Blocks.PACKED_MUD, Blocks.PACKED_MUD, Blocks.MUD_BRICKS);
         case 3 -> TownKit.mix(Blocks.CALCITE, Blocks.DIORITE, Blocks.CALCITE);
         case 4 -> TownKit.mix(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_WOOD);
         default -> TownKit.mix(Blocks.SMOOTH_SANDSTONE, Blocks.WHITE_TERRACOTTA, Blocks.MUSHROOM_STEM);
      };
      // where nobody mends it the daub falls off the laths
      this.daub = this.empty ? (x, y, z) -> TownKit.noise(x, y, z, 2.7) < 0.36 ? (TownKit.chance(x, y, z) < 0.5 ? Blocks.PACKED_MUD : Blocks.MUD_BRICKS).defaultBlockState() : plaster.at(x, y, z) : plaster;
      this.boards = dark ? TownKit.mix(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS) : TownKit.mix(Blocks.SPRUCE_PLANKS, Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS);
   }

   private TownRoof.Slate slate() {
      return switch (this.p.n * 7 % 5) {
         case 0, 3 -> TownRoof.DARK;
         case 1, 4 -> TownRoof.GREY;
         default -> TownRoof.PALE;
      };
   }

   /** The height of the beam under the roof. */
   private int eaves() {
      return this.f + STOREY * this.p.floors;
   }

   private int front(int storey) {
      return this.d + (this.jetty && storey > 0 ? 1 : 0);
   }

   /** Studs stand here along a wall of this half length. */
   private static boolean stud(int a, int half) {
      int i = a + half, n = half * 2;
      if (i == 0 || i == n) {
         return true;
      }
      return switch (half) {
         case 2 -> false;
         case 3 -> i == 2 || i == 4;
         case 4 -> i == 3 || i == 5;
         case 5 -> i == 3 || i == 7;
         default -> i % 3 == 0 && n - i > 1;
      };
   }

   /** The middle of a bay: a window belongs here. */
   private static int[] bays(int half) {
      return switch (half) {
         case 2 -> new int[]{0};
         case 3 -> new int[]{0};
         case 4 -> new int[]{-3, 0, 3};
         case 5 -> new int[]{-3, 0, 3};
         default -> new int[]{-half + 2, 0, half - 2};
      };
   }

   // ---------------------------------------------------------------- building

   void build() {
      for (int u = -this.w - 1; u <= this.w + 1; u++) {
         for (int v = -this.d - 1; v <= this.d + 1; v++) {
            this.k.clear(this.t.x(u, v), this.t.z(u, v), this.f + 1);
            this.t.keep(u, v);
         }
      }
      TownRoof roof = new TownRoof(this.t, this.slate());
      this.roofs(roof);
      this.body(roof);
      if (this.p.has(Extra.WING)) {
         this.wing(roof);
      }
      if (this.p.has(Extra.LEAN)) {
         this.lean(roof, 1);
      }
      if (this.p.has(Extra.BACKLEAN)) {
         this.back(roof);
      }
      roof.build(switch (this.p.state) {
         case LIVED -> 0.0;
         case SHUT -> this.p.n % 3 == 0 ? 0.24 : 0.12;
         case FAILING -> 0.44;
         case RUIN -> 0.68;
      }, this.p.state == State.LIVED ? 0.22 : 0.18);
      if (this.p.has(Extra.DORMERS)) {
         this.dormers();
      }
      this.windows();
      this.entrance();
      if (this.p.trade.equals("school") && !this.empty) {
         this.school();
      }
      this.chimney(roof);
      if (this.empty) {
         this.decay(roof);
      } else {
         new TownRooms(this.t, this.p, this.f, this.w, this.d, this.doorAt).furnish();
      }
   }

   private void roofs(TownRoof roof) {
      int e = this.eaves(), rise = this.p.has(Extra.STEEP) ? 2 : 1, out = this.jetty ? 1 : 0;
      if (this.p.has(Extra.HIP)) {
         roof.hip(-this.w - 1, this.w + 1, -this.d - 1, this.d + 1 + out, e);
      } else if (this.along) {
         roof.gable(-this.w - 1, this.w + 1, -this.d - 1, this.d + 1 + out, true, e, rise);
      } else {
         roof.gable(-this.w - 1, this.w + 1, -this.d - 1, this.d + 1 + out, false, e, rise);
      }
   }

   private void body(TownRoof roof) {
      int high = this.eaves();
      for (int u = -this.w; u <= this.w; u++) {
         for (int v = -this.d; v <= this.d; v++) {
            boolean edge = Math.abs(u) == this.w || Math.abs(v) == this.d;
            this.t.foot(u, v, this.f - 1, this.stone);
            this.t.set(u, this.f, v, edge ? this.stone : this.empty ? TownKit.mix(Blocks.SPRUCE_PLANKS, Blocks.COARSE_DIRT, Blocks.SPRUCE_PLANKS, Blocks.PACKED_MUD) : this.p.look % 3 == 1 ? TownKit.mix(Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.SMOOTH_STONE) : this.boards);
            for (int y = this.f + 1; y <= high; y++) {
               this.t.set(u, y, v, TownKit.AIR);
            }
         }
      }
      for (int s = 0; s < this.p.floors; s++) {
         int base = this.f + STOREY * s, far = this.front(s);
         for (int u = -this.w; u <= this.w; u++) {
            for (int v = -this.d; v <= far; v++) {
               boolean side = Math.abs(u) == this.w, end = v == -this.d || v == far;
               if (s > 0 && !side && !end) {
                  this.t.set(u, base, v, this.boards);
               }
               if (!side && !end) {
                  continue;
               }
               boolean corner = side && end, studs = corner || (end ? stud(u, this.w) : stud(v, this.d));
               boolean stoneHere = this.p.has(Extra.STONE) || s == 0 && (this.p.floors > 1 || this.p.look % 2 == 1);
               for (int y = base + 1; y < base + STOREY; y++) {
                  if (stoneHere) {
                     this.t.set(u, y, v, corner && this.p.look % 3 == 0 ? TownKit.mix(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.ANDESITE) : this.stone);
                  } else if (s == 0 && y == base + 1) {
                     this.t.set(u, y, v, this.stone); // a sill course keeps the damp from the wood
                  } else {
                     this.t.set(u, y, v, studs ? TownKit.log(this.post, Direction.Axis.Y) : this.daub.at(this.t.x(u, v), y, this.t.z(u, v)));
                  }
               }
               this.t.set(u, base + STOREY, v, corner ? TownKit.log(this.post, Direction.Axis.Y) : this.t.log(this.beam, end));
            }
         }
      }
      if (this.jetty) {
         // the floor that leans out rests on brackets
         for (int u = -this.w; u <= this.w; u++) {
            this.t.set(u, this.f + STOREY, this.d + 1, this.t.log(this.beam, true));
            if (stud(u, this.w)) {
               this.t.set(u, this.f + STOREY - 1, this.d + 1, TownKit.under(this.slate().board(), this.t.to(0, -1)));
            }
         }
      }
      // gables: daub between studs up to the slate, a beam across now and then
      int far = this.front(this.p.floors - 1);
      for (int u = -this.w; u <= this.w; u++) {
         for (int v = -this.d; v <= far; v++) {
            if (Math.abs(u) != this.w && v != -this.d && v != far) {
               continue;
            }
            Integer top = roof.top(u, v);
            for (int y = high + 1; top != null && y < top; y++) {
               int a = this.along ? v : u, half = this.along ? this.d : this.w;
               boolean timber = a == 0 && !this.p.has(Extra.STONE) && top - high > 3 && y > high + 3 || (y - high) % 4 == 0;
               this.t.set(u, y, v, this.p.has(Extra.STONE) ? this.stone.at(this.t.x(u, v), y, this.t.z(u, v)) : timber ? (y - high) % 4 == 0 ? this.t.log(this.beam, !this.along) : TownKit.log(this.post, Direction.Axis.Y)
                  : half > 3 && Math.abs(a) == 2 ? TownKit.log(this.post, Direction.Axis.Y) : (this.p.look % 3 == 2 ? this.boards : this.daub).at(this.t.x(u, v), y, this.t.z(u, v)));
            }
         }
      }
      // beams across under the open roof
      if (!this.ruin) {
         for (int a = -(this.along ? this.w : this.d) + 2; a < (this.along ? this.w : this.d); a += 3) {
            for (int b = -(this.along ? this.d : this.w) + 1; b < (this.along ? far : this.w); b++) {
               this.t.set(this.along ? a : b, high, this.along ? b : a, this.t.log(this.beam, !this.along));
            }
         }
      }
   }

   /** A wing to the right, set back from the street, one storey, its own ridge running into the main one. */
   private void wing(TownRoof roof) {
      int u0 = this.w, u1 = this.w + 5, v0 = -this.d, v1 = this.d - 2, mid = (v0 + v1) / 2;
      if ((v1 - v0) % 2 != 0) {
         v1--;
      }
      int high = this.f + STOREY;
      roof.gable(-this.w + 1, u1 + 1, v0 - 1, v1 + 1, true, high, 1);
      for (int u = u0 + 1; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            boolean side = u == u1, end = v == v0 || v == v1;
            this.k.clear(this.t.x(u, v), this.t.z(u, v), this.f + 1);
            this.t.keep(u, v);
            this.t.foot(u, v, this.f - 1, this.stone);
            this.t.set(u, this.f, v, side || end ? this.stone : this.empty ? TownKit.mix(Blocks.SPRUCE_PLANKS, Blocks.COARSE_DIRT, Blocks.PACKED_MUD) : this.boards);
            Integer top = roof.top(u, v);
            for (int y = this.f + 1; y < (top == null ? high : top); y++) {
               boolean wall = side || end && y <= high;
               this.t.set(u, y, v, !wall ? TownKit.AIR : y == high ? this.t.log(this.beam, !side) : (side && end || side && y > high && v == mid) ? TownKit.log(this.post, Direction.Axis.Y) : (y <= this.f + 1 ? this.stone : this.daub).at(this.t.x(u, v), y, this.t.z(u, v)));
            }
         }
      }
      for (int y = this.f + 1; y <= this.f + 2; y++) {
         this.t.set(u0, y, mid, TownKit.AIR); // the way through
      }
      this.window(u0 + 3, this.f + 2, v1, 0, 1, true);
      this.window(u1, this.f + 2, mid, 1, 0, true);
   }

   /** A lean-to of boards along one side: wood, tools, a goat. */
   private void lean(TownRoof roof, int side) {
      int u0 = this.w + 1, u1 = this.w + 3, v0 = -this.d + 1, v1 = this.d - 2;
      int at = -side; // on the other side from a wing
      int low = this.f + 2;
      if (at < 0) {
         roof.lean(-u1 - 1, -u0, v0 - 1, v1 + 1, 1, 0, low);
      } else {
         roof.lean(u0, u1 + 1, v0 - 1, v1 + 1, -1, 0, low);
      }
      for (int a = u0; a <= u1; a++) {
         for (int v = v0; v <= v1; v++) {
            int u = a * at, g = this.t.g(u, v);
            this.k.clear(this.t.x(u, v), this.t.z(u, v), g + 1);
            this.t.keep(u, v);
            this.t.foot(u, v, g - 1, this.stone);
            this.t.set(u, g, v, TownKit.mix(Blocks.COARSE_DIRT, Blocks.PACKED_MUD, Blocks.GRAVEL));
            if (a == u1 && (v == v0 || v == v1 || v == (v0 + v1) / 2)) {
               for (int y = g + 1; y < low; y++) {
                  this.t.set(u, y, v, this.post == Blocks.DARK_OAK_LOG ? Blocks.DARK_OAK_FENCE : Blocks.SPRUCE_FENCE);
               }
               this.t.set(u, low, v, this.t.log(this.beam, false));
            } else if (a == u1) {
               this.t.set(u, low, v, this.t.log(this.beam, false));
            } else if (v == v0) {
               for (int y = g + 1; y <= low; y++) {
                  this.t.set(u, y, v, this.boards);
               }
            }
         }
      }
      int g = this.t.g(at * u0, v0 + 1);
      // firewood against the wall
      for (int v = v0 + 1; v <= v1 - 1; v++) {
         for (int y = this.t.g(at * u0, v) + 1; y <= this.t.g(at * u0, v) + (this.empty ? 1 : 2); y++) {
            if (TownKit.chance(v, y, this.p.n) < (this.empty ? 0.5 : 0.85)) {
               this.t.set(at * u0, y, v, this.t.log(v % 2 == 0 ? Blocks.SPRUCE_LOG : Blocks.OAK_LOG, true));
            }
         }
      }
      this.t.set(at * (u0 + 1), this.t.g(at * (u0 + 1), v0 + 1) + 1, v0 + 1, this.empty ? Blocks.COBWEB : Blocks.BARREL);
   }

   /** The roof runs on down behind the house, over a low scullery. */
   private void back(TownRoof roof) {
      int v0 = -this.d - 3, high = this.f + 2;
      roof.lean(-this.w, this.w, v0 - 1, -this.d - 1, 0, 1, high);
      for (int u = -this.w + 1; u < this.w; u++) {
         for (int v = v0; v < -this.d; v++) {
            boolean wall = u == -this.w + 1 || u == this.w - 1 || v == v0;
            this.k.clear(this.t.x(u, v), this.t.z(u, v), this.f + 1);
            this.t.keep(u, v);
            this.t.foot(u, v, this.f - 1, this.stone);
            this.t.set(u, this.f, v, this.stone);
            Integer top = roof.top(u, v);
            for (int y = this.f + 1; y < (top == null ? high : top); y++) {
               this.t.set(u, y, v, wall ? this.stone : (x, yy, z) -> TownKit.AIR);
            }
         }
      }
      this.t.set(0, this.f + 1, -this.d, TownKit.AIR);
      this.t.set(0, this.f + 2, -this.d, TownKit.AIR);
   }

   /** Two little gables in the roof on the street's side, only where the ridge runs along the street. */
   private void dormers() {
      if (!this.along || this.p.has(Extra.HIP)) {
         return;
      }
      int e = this.eaves(), far = this.front(this.p.floors - 1);
      int[] where = this.w >= 5 ? new int[]{-3, 3} : this.w == 4 ? new int[]{-2, 2} : new int[]{0};
      for (int at : where) {
         double left = this.p.state == State.FAILING ? this.t.chance(at, 3, 1) : 1.0;
         if (this.ruin || left < 0.5) {
            continue;
         }
         TownRoof small = new TownRoof(this.t, this.slate());
         int back = Math.max(-0, far - 4);
         small.gable(at - 2, at + 2, back, far, false, e + 2, 1);
         for (int v = back; v < far; v++) {
            for (int u = at - 1; u <= at + 1; u++) {
               int main = e + far + 1 - v;
               for (int y = Math.max(e + 1, main - 1); y <= e + 2 + (u == at ? 1 : 0); y++) {
                  this.t.set(u, y, v, u == at ? TownKit.AIR : v == far - 1 ? TownKit.log(this.post, Direction.Axis.Y) : this.boards.at(this.t.x(u, v), y, this.t.z(u, v)));
               }
            }
         }
         this.t.set(at, e + 2, far - 1, this.empty ? TownKit.slab(this.slate().boardSlab(), true) : Blocks.GLASS_PANE.defaultBlockState());
         this.t.set(at, e + 3, far - 1, this.slate().planks());
         small.build(0.0, 0.0);
         // the verge must not hang before the main roof's foot
         this.t.set(at, e + 1, far - 1, this.slate().planks());
      }
   }

   // ---------------------------------------------------------------- openings

   private void windows() {
      for (int s = 0; s < this.p.floors; s++) {
         int y = this.f + STOREY * s + 2, far = this.front(s);
         for (int a : bays(this.w)) {
            if (s > 0 || Math.abs(a - this.doorAt) > 1) {
               this.window(a, y, far, 0, 1, true);
            }
            if (!(this.p.has(Extra.BACKLEAN) && s == 0) && !(a == 0 && !this.along)) {
               this.window(a, y, -this.d, 0, -1, a != this.w - 2);
            }
         }
         for (int b : bays(this.d)) {
            for (int side = -1; side <= 1; side += 2) {
               boolean covered = s == 0 && (side > 0 && this.p.has(Extra.WING) || side < 0 && this.p.has(Extra.LEAN));
               if (!covered && !(this.along && b == 0 && side == this.stack())) {
                  this.window(side * this.w, y, b, side, 0, b == 0);
               }
            }
         }
      }
      // one in each gable
      int y = this.eaves() + 1;
      if (!this.p.has(Extra.HIP) && (this.along ? this.d : this.w) > 2) {
         for (int end = -1; end <= 1; end += 2) {
            if (this.along && end != this.stack()) {
               this.window(end * this.w, y, 0, end, 0, false);
            } else if (!this.along && end > 0) {
               this.window(0, y, this.front(this.p.floors - 1), 0, 1, false);
            }
         }
      }
   }

   /** Two high, with a sill, shutters that lie against the wall, and what the years have left of it. */
   private void window(int u, int y, int v, int du, int dv, boolean shutters) {
      Direction out = this.t.to(du, dv);
      double left = this.t.chance(u, y, v);
      Block flap = switch (this.p.look) {
         case 0 -> Blocks.SPRUCE_TRAPDOOR;
         case 1 -> Blocks.DARK_OAK_TRAPDOOR;
         case 2 -> Blocks.WARPED_TRAPDOOR;
         case 3 -> Blocks.SPRUCE_TRAPDOOR;
         case 4 -> Blocks.MANGROVE_TRAPDOOR;
         default -> Blocks.DARK_OAK_TRAPDOOR;
      };
      boolean boarded = this.p.state == State.SHUT && left < 0.55 || this.p.state == State.FAILING && left < 0.25;
      for (int h = 0; h < 2; h++) {
         BlockState pane = !this.empty ? Blocks.GLASS_PANE.defaultBlockState() : this.ruin || left + h * 0.1 > 0.75 ? TownKit.AIR : Blocks.LIGHT_GRAY_STAINED_GLASS_PANE.defaultBlockState();
         this.t.set(u, y + h, v, pane);
         if (boarded) {
            this.t.soft(u + du, y + h, v + dv, TownKit.flap(Blocks.SPRUCE_TRAPDOOR, out));
         } else if (shutters) {
            for (int a = -1; a <= 1; a += 2) {
               int su = u + du + (dv != 0 ? a : 0), sv = v + dv + (du != 0 ? a : 0);
               if (!this.empty || this.t.chance(su, y, sv) < 0.6) {
                  this.t.soft(su, y + h, sv, TownKit.flap(flap, out));
               }
            }
         }
      }
      if (!boarded && !this.ruin) {
         // a box for flowers under the lower windows, a plain sill under the others
         boolean flowers = !this.empty && left < 0.5 && dv > 0;
         if (flowers) {
            this.t.soft(u + du, y - 1, v + dv, TownKit.under(Blocks.SPRUCE_STAIRS, out.getOpposite()));
            Block[] pots = {Blocks.POTTED_RED_TULIP, Blocks.POTTED_ALLIUM, Blocks.POTTED_CORNFLOWER, Blocks.POTTED_OXEYE_DAISY, Blocks.POTTED_POPPY, Blocks.POTTED_FERN};
            this.t.soft(u + du, y, v + dv, pots[(int) (left * 2 * pots.length)].defaultBlockState());
         } else {
            this.t.soft(u + du, y - 1, v + dv, TownKit.lid(Blocks.SPRUCE_TRAPDOOR, out, true));
         }
      }
   }

   private void entrance() {
      int u = this.doorAt, v = this.d, y = this.f;
      Direction in = this.t.to(0, -1);
      Block door = switch (this.p.look) {
         case 0, 3 -> Blocks.SPRUCE_DOOR;
         case 1, 5 -> Blocks.DARK_OAK_DOOR;
         case 2 -> Blocks.WARPED_DOOR;
         default -> Blocks.MANGROVE_DOOR;
      };
      this.t.set(u, y + 1, v, TownKit.AIR);
      this.t.set(u, y + 2, v, TownKit.AIR);
      this.t.set(u, y + 3, v, this.t.log(this.beam, true));
      for (int a = -1; a <= 1; a += 2) {
         for (int h = 1; h <= 3; h++) {
            this.t.set(u + a, y + h, v, TownKit.log(this.post, Direction.Axis.Y));
         }
      }
      if (this.p.state == State.LIVED) {
         this.t.door(door, u, y + 1, v, in, false, this.p.n % 2 == 0);
      } else if (this.p.state == State.SHUT) {
         this.t.door(door, u, y + 1, v, in, false, this.p.n % 2 == 0);
         this.t.set(u, y + 2, v + 1, TownKit.flap(Blocks.SPRUCE_TRAPDOOR, this.p.front));
         if (this.p.n % 2 == 0) {
            this.t.set(u, y + 1, v + 1, TownKit.flap(Blocks.OAK_TRAPDOOR, this.p.front));
         }
      } else if (this.t.chance(0, 4, 0) < 0.5) {
         this.t.door(door, u, y + 1, v, in, true, this.p.n % 2 == 0);
      }
      // down to the street by steps
      for (int a = -1; a <= 1; a++) {
         int out = 1, h = y;
         while (out < 6) {
            int g = this.t.g(u + a, v + out);
            this.t.keep(u + a, v + out);
            if (g >= h) {
               this.k.clear(this.t.x(u + a, v + out), this.t.z(u + a, v + out), Math.max(g, h) + 1);
               if (out == 1) {
                  this.t.foot(u + a, v + out, g, this.stone);
               }
               break;
            }
            this.k.clear(this.t.x(u + a, v + out), this.t.z(u + a, v + out), h + 1);
            if (out == 1) {
               this.t.foot(u + a, v + out, h, this.stone);
            } else {
               this.t.foot(u + a, v + out, h - 1, this.stone);
               this.t.set(u + a, h, v + out, TownKit.stair(this.empty ? Blocks.MOSSY_COBBLESTONE_STAIRS : Blocks.COBBLESTONE_STAIRS, in));
               h--;
            }
            out++;
         }
      }
      boolean lit = !this.empty;
      if (this.p.has(Extra.PORCH) && !this.jetty) {
         // posts, a little roof of its own, a bench beside the door
         TownRoof small = new TownRoof(this.t, this.slate());
         small.gable(u - 2, u + 2, v + 1, v + 3, false, y + 3, 1);
         for (int a = -2; a <= 2; a += 4) {
            int g = Math.min(this.t.g(u + a, v + 3), y);
            this.t.foot(u + a, v + 3, g, this.stone);
            this.t.keep(u + a, v + 3);
            for (int h = g + 1; h <= y + 2; h++) {
               this.t.set(u + a, h, v + 3, h == g + 1 ? Blocks.COBBLESTONE_WALL : this.post == Blocks.DARK_OAK_LOG ? Blocks.DARK_OAK_FENCE : Blocks.SPRUCE_FENCE);
            }
         }
         for (int a = -1; a <= 1; a++) {
            this.t.set(u + a, y + 3, v + 1, TownKit.AIR);
            this.t.set(u + a, y + 3, v + 2, TownKit.AIR);
         }
         small.build(this.p.state == State.FAILING ? 0.3 : 0.0, 0.2);
         if (lit) {
            this.t.set(u, y + 4, v + 2, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         }
      } else if (!this.jetty) {
         for (int a = -1; a <= 1; a++) {
            if (!this.empty || this.t.chance(a, 8, 2) < 0.6) {
               this.t.soft(u + a, y + 3, v + 1, TownKit.stair(this.slate().stairs()[this.p.n % 4], in));
            }
         }
         if (lit) {
            this.t.set(u + (this.p.n % 2 == 0 ? 2 : -2), y + 3, v + 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
            this.t.set(u + (this.p.n % 2 == 0 ? 2 : -2), y + 2, v + 1, TownKit.under(Blocks.SPRUCE_STAIRS, in));
         }
      } else if (lit) {
         this.t.set(u + 1, y + 3, v + 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
   }

   /** A board beside the door, and a bench before the wall for whoever is early. */
   private void school() {
      int side = this.doorAt > 0 ? -1 : 1, v = this.d + 1;
      for (int y = this.f + 2; y <= this.f + 3; y++) {
         for (int a = 2; a <= 2; a++) {
            this.t.set(this.doorAt + side * a, y, this.d, this.t.log(this.beam, true));
         }
      }
      BlockState board = Blocks.DARK_OAK_WALL_SIGN.defaultBlockState().setValue(net.minecraft.world.level.block.WallSignBlock.FACING, this.t.to(0, 1));
      this.k.sign(this.t.x(this.doorAt + side * 2, v), this.f + 2, this.t.z(this.doorAt + side * 2, v), board, "", "SCHOOL", "from eight", "");
      for (int a = 3; a <= 4; a++) {
         int u = this.doorAt + side * a, g = this.t.g(u, v);
         if (Math.abs(u) <= this.w && this.t.free(u, g + 1, v)) {
            this.t.set(u, g + 1, v, TownKit.stair(Blocks.SPRUCE_STAIRS, this.t.to(0, -1)));
         }
      }
      Town.spot(this.k, "town.school", this.t.x(this.doorAt + side * 2, this.d + 3), this.t.z(this.doorAt + side * 2, this.d + 3), this.p.front.toYRot());
      Town.spot(this.k, "town.schoolyard", this.t.x(this.doorAt + side * 4, this.d + 4), this.t.z(this.doorAt + side * 4, this.d + 4), this.p.front.toYRot());
   }

   /** Which end the stack stands at when the ridge runs along the street: 1 right, -1 left. */
   private int stack() {
      return this.p.has(Extra.WING) ? -1 : this.p.has(Extra.LEAN) ? 1 : this.p.n % 2 == 0 ? 1 : -1;
   }

   /** Where the stack comes out, for the hearth and for the smoke. */
   private int[] stackAt() {
      return this.along ? new int[]{this.stack() * (this.w + 1), 0} : new int[]{0, -this.d - 1};
   }

   private void chimney(TownRoof roof) {
      if (this.p.has(Extra.BACKLEAN) && !this.along) {
         return;
      }
      int[] at = this.stackAt();
      int du = Integer.signum(this.along ? at[0] : 0), dv = this.along ? 0 : -1;
      TownKit.Stuff brick = this.p.look % 2 == 0 ? RUBBLE : TownKit.mix(Blocks.BRICKS, Blocks.BRICKS, Blocks.GRANITE, Blocks.BRICKS);
      Block cap = this.p.look % 2 == 0 ? Blocks.COBBLESTONE_STAIRS : Blocks.BRICK_STAIRS;
      int shoulder = this.f + STOREY;
      for (int a = -1; a <= 1; a++) {
         int u = at[0] + (this.along ? 0 : a), v = at[1] + (this.along ? a : 0);
         this.t.keep(u, v);
         this.t.foot(u, v, shoulder - 1, brick);
         this.t.set(u, shoulder, v, a == 0 ? brick.at(this.t.x(u, v), shoulder, this.t.z(u, v)) : TownKit.stair(cap, this.along ? this.t.to(0, -a) : this.t.to(-a, 0)));
      }
      // the ridge's height, then clear of it
      int top = 0;
      for (int a = -Math.max(this.w, this.d); a <= Math.max(this.w, this.d); a++) {
         Integer r = roof.top(this.along ? 0 : a, this.along ? a : 0);
         top = Math.max(top, r == null ? 0 : r);
      }
      top += this.empty ? 1 - this.p.n % 2 : 1;
      if (this.ruin) {
         top = shoulder + 2 + this.p.n % 3;
      }
      for (int y = shoulder; y <= top; y++) {
         this.t.set(at[0], y, at[1], brick);
      }
      if (!this.empty) {
         smoke(this.t, at[0], top + 1, at[1]);
      } else if (!this.ruin && this.p.n % 3 != 0) {
         // a collar of slabs, or the stump of one
         for (int[] q : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            if (this.t.chance(q[0], 61, q[1]) < 0.7) {
               this.t.soft(at[0] + q[0], top, at[1] + q[1], TownKit.slab(this.p.look % 2 == 0 ? Blocks.COBBLESTONE_SLAB : Blocks.BRICK_SLAB, true));
            }
         }
      }
      // the hearth is in the wall before it
      int hu = at[0] - du, hv = at[1] - dv;
      for (int a = -1; a <= 1; a++) {
         int u = hu + (this.along ? 0 : a), v = hv + (this.along ? a : 0);
         for (int y = this.f + 1; y <= this.f + 3; y++) {
            this.t.set(u, y, v, brick);
         }
      }
      this.t.set(hu, this.f, hv, Blocks.BRICKS);
      this.t.set(hu, this.f + 1, hv, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, !this.empty).setValue(CampfireBlock.FACING, this.t.to(this.along ? -du : 0, this.along ? 0 : 1)));
      this.t.set(hu, this.f + 2, hv, TownKit.AIR);
   }

   /** A clay pot two high with a fire in it: the smoke that is counted from the hill. */
   static void smoke(TownTurn t, int u, int y, int v) {
      t.set(u, y, v, Blocks.HAY_BLOCK);
      t.set(u, y + 1, v, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true).setValue(CampfireBlock.SIGNAL_FIRE, true));
      for (int[] q : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
         t.set(u + q[0], y, v + q[1], TownKit.flap(Blocks.WAXED_EXPOSED_COPPER_TRAPDOOR, t.to(q[0], q[1])));
         t.set(u + q[0], y + 1, v + q[1], TownKit.flap(Blocks.WAXED_EXPOSED_COPPER_TRAPDOOR, t.to(q[0], q[1])));
      }
      t.k().smoke.add(new net.minecraft.core.BlockPos(t.x(u, v), y + 1, t.z(u, v)));
   }

   // ---------------------------------------------------------------- what the years did

   private void decay(TownRoof roof) {
      double bad = this.p.state == State.SHUT ? 0.0 : this.p.state == State.FAILING ? 0.3 : 0.62;
      int high = this.eaves(), far = this.front(this.p.floors - 1);
      for (int u = -this.w; u <= this.w; u++) {
         for (int v = -this.d; v <= far; v++) {
            boolean edge = Math.abs(u) == this.w || v == -this.d || v >= this.d;
            Integer top = roof.top(u, v);
            if (edge && bad > 0) {
               // walls come down from the top
               for (int y = this.f + 2; y <= (top == null ? high : Math.max(top, high)); y++) {
                  double weak = this.t.noise(u, y / 2, v, 3.6) * 0.75 + this.t.chance(u, y, v) * 0.1;
                  double to = bad * (0.25 + 0.95 * (y - this.f) / (double) (high - this.f + 2));
                  BlockState s = this.t.get(u, y, v);
                  if (weak < to && s != null && !s.isAir() && (this.ruin || s.getBlock() != this.post)) {
                     this.t.set(u, y, v, TownKit.AIR);
                  }
               }
            }
            if (edge) {
               continue;
            }
            // floors upstairs give way under the holes
            for (int s = 1; s < this.p.floors; s++) {
               if (this.t.noise(u, s * 9, v, 3.0) < bad * 1.1) {
                  this.t.set(u, this.f + STOREY * s, v, TownKit.AIR);
               }
            }
            boolean sky = this.t.noise(u * 2, (top == null ? high : top), v * 2, 5.0) < bad + 0.1;
            double c = this.t.chance(u, 77, v);
            if (!this.t.free(u, this.f + 1, v)) {
               continue;
            }
            if (bad > 0 && sky && c < 0.5) {
               // what fell in lies where it fell, and things grow on it
               this.t.set(u, this.f + 1, v, c < 0.12 ? TownKit.slab(Blocks.DEEPSLATE_TILE_SLAB, false) : c < 0.2 ? TownKit.stair(Blocks.COBBLED_DEEPSLATE_STAIRS, this.t.to(c < 0.16 ? 1 : -1, 0))
                  : c < 0.25 ? this.t.log(this.beam, c < 0.23) : c < 0.3 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
               if (c >= 0.3) {
                  this.t.set(u, this.f, v, Blocks.GRASS_BLOCK);
                  this.t.set(u, this.f + 1, v, c < 0.4 ? Blocks.SHORT_GRASS : c < 0.46 ? Blocks.FERN : Blocks.AZALEA);
               }
            } else if (c > 0.93) {
               this.t.set(u, this.f + 1, v, c > 0.97 ? Blocks.BARREL : Blocks.CRAFTING_TABLE);
            } else if (c > 0.88) {
               this.t.soft(u, this.f + 3, v, Blocks.COBWEB.defaultBlockState());
            } else if (c > 0.83 && this.p.state == State.SHUT) {
               this.t.set(u, this.f + 1, v, TownKit.stair(Blocks.SPRUCE_STAIRS, this.t.to(c > 0.85 ? 1 : -1, 0)));
            }
         }
      }
      // ivy on the walls
      for (int u = -this.w - 1; u <= this.w + 1; u++) {
         for (int v = -this.d - 1; v <= this.d + 1; v++) {
            boolean su = Math.abs(u) == this.w + 1, sv = Math.abs(v) == this.d + 1;
            if (su == sv || this.t.noise(u, 3, v, 3.5) < 0.52) {
               continue;
            }
            int du = su ? -Integer.signum(u) : 0, dv = sv ? -Integer.signum(v) : 0;
            int from = this.f + 2 + (int) (this.t.chance(u, 5, v) * (high - this.f));
            for (int y = from; y > this.t.g(u, v); y--) {
               BlockState wall = this.t.get(u + du, y, v + dv);
               if (!this.t.free(u, y, v) || wall == null || !wall.canOcclude()) {
                  break;
               }
               this.t.set(u, y, v, Blocks.VINE.defaultBlockState().setValue(net.minecraft.world.level.block.VineBlock.getPropertyForFace(this.t.to(du, dv)), true));
            }
         }
      }
   }

   /** From the last step to the street, trodden. */
   void path() {
      for (int out = 2; out < 12; out++) {
         boolean there = true;
         for (int a = 0; a <= 1; a++) {
            int u = this.doorAt - a * (this.doorAt > 0 ? 1 : -1), v = this.d + out, x = this.t.x(u, v), z = this.t.z(u, v);
            if (Town.street(x, z, 0)) {
               continue;
            }
            there = false;
            this.t.keep(u, v);
            int g = this.t.g(u, v);
            BlockState s = this.t.get(u, g, v);
            if (s != null && s.is(Blocks.GRASS_BLOCK) && this.t.free(u, g + 1, v) && this.t.chance(u, 12, v) < (this.empty ? 0.45 : 0.9)) {
               this.t.set(u, g, v, this.t.chance(u, 13, v) < 0.3 ? Blocks.COARSE_DIRT : this.t.chance(u, 14, v) < 0.2 ? Blocks.GRAVEL : Blocks.DIRT_PATH);
            }
         }
         if (there) {
            return;
         }
      }
   }

   /** Somebody can stand at the door, outside. */
   void door(String spot) {
      int v = this.d + 2;
      this.t.spot(spot, this.doorAt, this.stand(this.doorAt, v), v, this.p.front);
   }

   /** Before the door, or a step beside it where a lamp post or a wall stands in the way; null when there is no room at all. Asked when everything is drawn. */
   private Spots.Spot step() {
      for (int v = this.d + 2; v <= this.d + 3; v++) {
         for (int a : new int[]{0, 1, -1}) {
            int u = this.doorAt + a, x = this.t.x(u, v), z = this.t.z(u, v);
            double y = Town.stand(this.k, x, z);
            if (!Double.isNaN(y) && Math.abs(y - this.f - 1) < 2.1) {
               return new Spots.Spot(new net.minecraft.world.phys.Vec3(x + 0.5, y, z + 0.5), this.p.front.toYRot());
            }
         }
      }
      return null;
   }

   boolean doorFree() {
      return this.step() != null;
   }

   void step(String spot) {
      Spots.Spot at = this.step();
      if (at != null) {
         this.k.spot(spot, at.at().x, at.at().y, at.at().z, at.yaw());
      }
   }

   /** Where feet are on this column outside. */
   double stand(int u, int v) {
      for (int y = this.f + 2; y > this.f - 6; y--) {
         BlockState s = this.t.get(u, y, v);
         if (s != null && !s.isAir() && !s.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO).isEmpty()) {
            return y + s.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO).max(Direction.Axis.Y);
         }
      }
      return this.t.g(u, v) + 1;
   }
}
