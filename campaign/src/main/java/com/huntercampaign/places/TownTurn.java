package com.huntercampaign.places;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Draws with u along the street and v towards it, whichever way the house looks. */
record TownTurn(TownKit k, int cx, int cz, Direction front) {
   Direction side() {
      return this.front.getClockWise();
   }

   int x(int u, int v) {
      return this.cx + this.side().getStepX() * u + this.front.getStepX() * v;
   }

   int z(int u, int v) {
      return this.cz + this.side().getStepZ() * u + this.front.getStepZ() * v;
   }

   void set(int u, int y, int v, BlockState s) {
      this.k.set(this.x(u, v), y, this.z(u, v), s);
   }

   void set(int u, int y, int v, Block b) {
      this.set(u, y, v, b.defaultBlockState());
   }

   void set(int u, int y, int v, TownKit.Stuff s) {
      this.k.set(this.x(u, v), y, this.z(u, v), s);
   }

   void soft(int u, int y, int v, BlockState s) {
      this.k.soft(this.x(u, v), y, this.z(u, v), s);
   }

   BlockState get(int u, int y, int v) {
      return this.k.get(this.x(u, v), y, this.z(u, v));
   }

   boolean free(int u, int y, int v) {
      return this.k.free(this.x(u, v), y, this.z(u, v));
   }

   void foot(int u, int v, int top, TownKit.Stuff s) {
      this.k.foot(this.x(u, v), this.z(u, v), top, s);
   }

   int g(int u, int v) {
      return this.k.g(this.x(u, v), this.z(u, v));
   }

   void keep(int u, int v) {
      this.k.keep(this.x(u, v), this.z(u, v));
   }

   double chance(int u, int y, int v) {
      return TownKit.chance(this.x(u, v), y, this.z(u, v));
   }

   double noise(int u, int y, int v, double size) {
      return TownKit.noise(this.x(u, v), y, this.z(u, v), size);
   }

   /** The way along the street (positive u) or towards it (positive v). */
   Direction to(int du, int dv) {
      return dv > 0 ? this.front : dv < 0 ? this.front.getOpposite() : du > 0 ? this.side() : this.side().getOpposite();
   }

   BlockState log(Block b, boolean along) {
      return TownKit.log(b, (along ? this.side() : this.front).getAxis());
   }

   /** Head lies further in the given way. */
   void bed(Block b, int u, int y, int v, int du, int dv) {
      BlockState s = b.defaultBlockState().setValue(BedBlock.FACING, this.to(du, dv));
      this.set(u, y, v, s.setValue(BedBlock.PART, BedPart.FOOT));
      this.set(u + du, y, v + dv, s.setValue(BedBlock.PART, BedPart.HEAD));
   }

   void door(Block b, int u, int y, int v, Direction in, boolean open, boolean right) {
      BlockState s = b.defaultBlockState().setValue(DoorBlock.FACING, in).setValue(DoorBlock.OPEN, open).setValue(DoorBlock.HINGE, right ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
      this.set(u, y, v, s.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
      this.set(u, y + 1, v, s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
   }

   /** Feet in the middle of this cell, looking this way. */
   void spot(String name, int u, double y, int v, Direction look) {
      this.k.spot(name, this.x(u, v) + 0.5, y, this.z(u, v) + 0.5, look.toYRot());
   }
}
