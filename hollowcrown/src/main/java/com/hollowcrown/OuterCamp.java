package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The frame of the twelve camps outside the valley: eight by the fog, four at the forest's foot (OUTER_LANDS_SPEC.md,
 * part III). No pad is levelled for them, only a gentle natural slope (Camps.level), so a piece asks {@link #lie}
 * how high the land lies under it and is drawn through {@link #on}. u to the right, v towards the entrance.
 */
abstract class OuterCamp extends CampBuild.Builder {
   /** Added to every dy while a piece is drawn. */
   private int lift;
   private final List<int[]> guards = new ArrayList<>();

   OuterCamp(Camps.Camp camp) {
      super(camp);
   }

   /** Draws the whole camp. It must call waygate() (always at 0, 0) and hearth(v). */
   abstract void draw();

   @Override
   final CampBuild.Plan build() {
      this.draw();
      return this.plan();
   }

   @Override
   net.minecraft.core.BlockPos at(int u, int dy, int v) {
      return super.at(u, dy + this.lift, v);
   }

   /** The land's height at (u, v) against the camp's own. */
   final int lie(int u, int v) {
      net.minecraft.core.BlockPos p = super.at(u, 0, v);
      return Terrain.height(p.getX(), p.getZ()) - this.camp.y();
   }

   /** Draws a piece standing on the land at (u, v). */
   final void on(int u, int v, Runnable piece) {
      int old = this.lift;
      this.lift = this.lie(u, v);
      piece.run();
      this.lift = old;
   }

   /** Changes the land's top block at (u, v) and sweeps off the loose ash above it. */
   final void floor(int u, int v, BlockState state) {
      this.on(u, v, () -> {
         this.set(u, 0, v, state);
         if (this.get(u, 1, v) == null) {
            this.set(u, 1, v, CampBuild.AIR);
         }
      });
   }

   /** A place for one of the garrison, within 12 blocks of the middle: the first is the elite's. */
   final void guard(int u, int v) {
      if (u * u + v * v > 144) {
         throw new IllegalStateException(this.camp.name() + ": a guard stands more than 12 blocks out");
      }
      this.guards.add(new int[] {u, v});
   }

   /** The garrison's places in the world: x, z. */
   final double[][] spots() {
      return this.guards.stream().map(g -> super.at(g[0], 0, g[1])).map(p -> new double[] {p.getX() + 0.5, p.getZ() + 0.5}).toArray(double[][]::new);
   }

   static OuterCamp of(Camps.Camp camp) {
      return switch (camp.name()) {
         case "pass-edge", "frost-edge", "ember-edge", "verdant-edge" -> new EdgeRuins(camp);
         case "pass-foot" -> new FootCaravan(camp);
         case "frost-foot" -> new FootMine(camp);
         case "ember-foot" -> new FootAltar(camp);
         case "verdant-foot" -> new FootPit(camp);
         default -> camp.edge() ? new EdgeCamps(camp) : null;
      };
   }
}
