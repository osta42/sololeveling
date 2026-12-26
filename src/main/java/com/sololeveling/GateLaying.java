package com.sololeveling;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** One of the 48 gates being laid, block by block, while the party is asked: worked out on another thread, once for each arrangement. */
final class GateLaying extends GateSpace.Work {
   private static final int SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   /** Time a tick may take for it, in nanoseconds: the server has twenty others a second to keep. */
   private static final long TIME = 12_000_000L;
   private static final Map<Integer, CompletableFuture<Halls.Plan>> PLANS = new ConcurrentHashMap<>();
   final GatePlan plan;
   final BlockPos middle;
   private final CompletableFuture<Halls.Plan> drawn;
   private int next;

   GateLaying(ServerLevel level, GatePlan plan, BlockPos middle, GateRoll.Roll roll) {
      super(level, layout(plan, middle, roll), null, 0L, false);
      this.plan = plan;
      this.middle = middle;
      this.drawn = PLANS.computeIfAbsent(plan.index * 2 + roll.arrangement(), k -> CompletableFuture.supplyAsync(() -> draw(plan, roll.arrangement()), net.minecraft.Util.backgroundExecutor()));
   }

   static Halls.Plan draw(GatePlan plan, int arrangement) {
      FloorCanvas canvas = new FloorCanvas();
      plan.build(canvas, arrangement);
      return Halls.turn(canvas);
   }

   private static GateSpace.Layout layout(GatePlan plan, BlockPos middle, GateRoll.Roll roll) {
      GateSpace.Layout layout = new GateSpace.Layout(roll.environment());
      BoundingBox room = plan.room();
      layout.box = room.moved(middle.getX(), middle.getY(), middle.getZ());
      layout.entry = middle.offset(plan.entry());
      layout.rift = layout.entry;
      layout.lordSpot = middle.offset(plan.heart());
      layout.chest = middle.offset(plan.chest(roll.clear(), roll.arrangement()));
      layout.anchor = roll.clear() == GateRoll.Clear.HOLD ? middle.offset(plan.anchor(roll.arrangement())) : null;
      return layout;
   }

   @Override
   public boolean step(int budget) {
      if (this.done) {
         return true;
      }
      boolean whole = budget == Integer.MAX_VALUE;
      if (!whole && !this.drawn.isDone()) {
         return false;
      }
      Halls.Plan plan = this.drawn.join();
      long until = System.nanoTime() + TIME;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      while (this.next < plan.at().length) {
         long at = plan.at()[this.next];
         pos.set(this.middle.getX() + BlockPos.getX(at), this.middle.getY() + BlockPos.getY(at), this.middle.getZ() + BlockPos.getZ(at));
         this.level.setBlock(pos, plan.states()[this.next], SET);
         if (++this.next % 256 == 0 && !whole && System.nanoTime() > until) {
            return false;
         }
      }
      this.done = true;
      return true;
   }

   /** The server has stopped. */
   static void reset() {
      PLANS.clear();
   }
}
