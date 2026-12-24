package com.hollowcrown;

import java.io.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compares the straight parts of the castle and the glass garden with a saved castle (render-citadel.sh save):
 * rooms unchanged, window glass in place, ways through open, nothing standing out more than two blocks.
 *   bash hollowcrown/tools/wings-check.sh <saved castle>
 */
public final class WingsCheck {
   static BlockState[] old;
   static int shown;

   static BlockState was(int x, int h, int z) {
      return old[RenderCitadel.at(x, Citadel.F + h, z)];
   }

   static BlockState is(int x, int h, int z) {
      return RenderCitadel.vox[RenderCitadel.at(x, Citadel.F + h, z)];
   }

   static boolean glass(BlockState s) {
      return s.getBlock() instanceof StainedGlassBlock;
   }

   /** Air, a plant, a lantern, a door: what a player passes. */
   static boolean clear(BlockState s) {
      return s.isAir() || !s.blocksMotion() || s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock;
   }

   static int say(String what, int x, int h, int z) {
      if (shown++ < 40) {
         System.err.println("  " + what + " at " + x + " " + h + " " + z + ": " + was(x, h, z) + " -> " + is(x, h, z));
      }
      return 1;
   }

   public static void main(String[] a) throws Exception {
      net.neoforged.fml.loading.LoadingModList.of(java.util.List.of(), java.util.List.of(), java.util.List.of(), java.util.List.of(), java.util.Map.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      if (Block.getId(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()) <= 0) {
         net.minecraft.core.registries.BuiltInRegistries.BLOCK.forEach(b -> b.getStateDefinition().getPossibleStates().forEach(Block.BLOCK_STATE_REGISTRY::add));
      }
      RenderCitadel.build();
      old = new BlockState[RenderCitadel.vox.length];
      try (DataInputStream i = new DataInputStream(new BufferedInputStream(new java.util.zip.GZIPInputStream(new FileInputStream(a[0]))))) {
         for (int n = 0; n < old.length; n++) {
            old[n] = Block.stateById(i.readInt());
         }
      }
      int rooms = 0, glass = 0, colour = 0, ways = 0, blocked = 0, out = 0, cells = 0, panes = 0, inner = 0;
      for (int x = -90; x <= 90; x++) {
         for (int z = -50; z <= 126; z++) {
            Citadel.Block b = Citadel.towerAt(x, z) == null && Citadel.rho(x, z) > 27 && Citadel.rho(x, z + 34) > 14 ? Citadel.blockAt(x, z) : null;
            double garden = Citadel.rho(x - 70, z - 104);
            if (b != null) {
               boolean room = b.inside(x, z), edge = x == b.x1() || x == b.x2() || z == b.z1() || z == b.z2();
               for (int h = 0; h <= b.eave(); h++) {
                  BlockState o = was(x, h, z), n = is(x, h, z);
                  if (room) {
                     cells++;
                     rooms += o != n ? say("room", x, h, z) : 0;
                  } else if (glass(o) || glass(n)) {
                     panes++;
                     glass += glass(o) != glass(n) ? say("glass", x, h, z) : 0;
                     colour += o != n ? 1 : 0;
                  } else if (!edge && o != n) {
                     inner += say("inner wall", x, h, z);
                  }
                  if (!room && h > 0 && CitadelWings.open(b, x, z, h)) {
                     ways++;
                     boolean bars = n.getBlock() instanceof IronBarsBlock;
                     blocked += !clear(n) && clear(o) && !(bars && h >= 5) ? say("way", x, h, z) : 0;
                     // two blocks before a way out: as clear as it was, up to the door's own height
                     for (int d = 1; edge && d <= 2; d++) {
                        int px = x + (x == b.x1() ? -d : x == b.x2() ? d : 0), pz = z + (x == b.x1() || x == b.x2() ? 0 : z == b.z1() ? -d : d);
                        blocked += clear(was(px, h, pz)) && !clear(is(px, h, pz)) && Citadel.blockAt(px, pz) == null && !(h > 7 && b.id() == Citadel.NARTHEX) ? say("before a way", px, h, pz) : 0;
                     }
                  }
               }
            } else if (garden <= 11 && garden >= 0) {
               for (int h = 0; h <= 14; h++) {
                  cells++;
                  rooms += was(x, h, z) != is(x, h, z) ? say("garden", x, h, z) : 0;
               }
            } else if (Citadel.towerAt(x, z) == null && !Citadel.built(x, z)) {
               boolean near = garden <= 14;
               for (Citadel.Block c : Citadel.BLOCKS) {
                  near |= x >= c.x1() - 2 && x <= c.x2() + 2 && z >= c.z1() - 2 && z <= c.z2() + 2;
               }
               for (int h = 3; h <= 90 && !near; h++) {
                  out += !is(x, h, z).isAir() && was(x, h, z).isAir() && Citadel.rho(x, z) > 30 ? say("stands out", x, h, z) : 0;
               }
            }
         }
      }
      System.err.println("room blocks changed " + rooms + " of " + cells + "; inner wall blocks changed " + inner + "; window glass moved " + glass + " of " + panes + " (recoloured " + colour
            + "); ways blocked " + blocked + " of " + ways + " cells; new blocks more than 2 out " + out);
      System.exit(0);
   }
}
