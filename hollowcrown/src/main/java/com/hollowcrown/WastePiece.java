package com.hollowcrown;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * One of the Greywaste's places (Waste.SITES) as its builder draws it: blocks at dx, dz from the site's middle. Built
 * once, then every chunk takes the part that lies in it. Builders must not read the world, only Terrain and Waste.
 */
final class WastePiece {
   static final BlockState AIR = Blocks.AIR.defaultBlockState();

   private record Spot(int x, int y, int z, BlockState state, CompoundTag tag) {
   }

   private static final Map<String, WastePiece> BUILT = new ConcurrentHashMap<>();

   final Waste.Site site;
   /** The ground at the middle. */
   final int y0;
   private final Map<Long, Spot> blocks = new HashMap<>();
   private Map<Long, List<Spot>> byChunk;
   /** Where its guards stand: x, y, z in the world (y is the block their feet are in) and the number of their company here. */
   List<int[]> guards = List.of();

   private WastePiece(Waste.Site site) {
      this.site = site;
      this.y0 = Terrain.height(site.x(), site.z());
   }

   static void place(ChunkAccess chunk) {
      int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
      place(chunk, x0, z0, Waste.SITES);
      place(chunk, x0, z0, Places.sites(Places.Area.VALLEY));
   }

   private static void place(ChunkAccess chunk, int x0, int z0, List<Waste.Site> sites) {
      for (Waste.Site s : sites) {
         if (s.x() + s.reach() >= x0 && s.x() - s.reach() <= x0 + 15 && s.z() + s.reach() >= z0 && s.z() - s.reach() <= z0 + 15) {
            of(s).write(chunk);
         }
      }
   }

   static WastePiece of(Waste.Site site) {
      return BUILT.computeIfAbsent(site.name(), n -> {
         WastePiece p = new WastePiece(site);
         WasteSite own = Places.of(n);
         if (own != null) {
            WasteKit k = new WasteKit(p);
            own.build(k);
            k.join();
            p.guards = List.copyOf(k.guards);
         } else {
            old(p);
         }
         p.byChunk = p.blocks.values().stream().collect(java.util.stream.Collectors.groupingBy(b -> key(b.x >> 4, b.z >> 4)));
         return p;
      });
   }

   private static void old(WastePiece p) {
      switch (p.site.name()) {
         case "broken-arch" -> WasteArch.build(p);
         case "sunken-tower" -> WasteTower.build(p);
         case "petrified-giants" -> WasteGiants.build(p);
         case "fallen-bastion" -> WasteBastion.build(p);
         case "west-watchtower", "east-watchtower", "ash-shrine", "old-crossroads", "channel-bridge" -> WasteMediumA.build(p);
         case "mining-works", "crater-hold", "singing-stones", "roofless-hall", "wanderers-ring" -> WasteMediumB.build(p);
         default -> {
            if (p.site.rank() == Waste.Rank.RIFT) {
               WasteRifts.build(p);
            } else {
               WasteUnder.build(p);
            }
         }
      }
   }

   private static long key(int cx, int cz) {
      return (long) cx << 32 | cz & 0xFFFFFFFFL;
   }

   private void write(ChunkAccess chunk) {
      for (Spot b : this.byChunk.getOrDefault(key(chunk.getPos().x, chunk.getPos().z), List.of())) {
         Marks.put(chunk, b.x, b.y, b.z, b.state);
         if (b.tag != null) {
            chunk.setBlockEntityNbt(b.tag.copy());
         } else if (b.state.getBlock() instanceof net.minecraft.world.level.block.EntityBlock) {
            // the game makes the block's own entity when the chunk is ready: beds, pots and skulls cannot be seen without it
            CompoundTag own = new CompoundTag();
            own.putString("id", "DUMMY");
            own.putInt("x", b.x);
            own.putInt("y", b.y);
            own.putInt("z", b.z);
            chunk.setBlockEntityNbt(own);
         }
      }
   }

   /** The land's height (its highest solid block) at dx, dz. */
   int ground(int dx, int dz) {
      return Terrain.height(this.site.x() + dx, this.site.z() + dz);
   }

   /** Sets a block, y in the world. Beyond the site's reach it is an error: its chunk would never ask for it. */
   void set(int dx, int y, int dz, BlockState state) {
      this.set(dx, y, dz, state, null);
   }

   void set(int dx, int y, int dz, BlockState state, CompoundTag tag) {
      int reach = this.site.reach();
      if (Math.abs(dx) > reach || Math.abs(dz) > reach) {
         throw new IllegalStateException(this.site.name() + " builds beyond its reach: " + dx + " " + dz);
      }
      int x = this.site.x() + dx, z = this.site.z() + dz;
      if (tag != null) {
         tag.putInt("x", x);
         tag.putInt("y", y);
         tag.putInt("z", z);
      }
      this.blocks.put(BlockPos.asLong(x, y, z), new Spot(x, y, z, state, tag));
   }

   void set(int dx, int y, int dz, Block block) {
      this.set(dx, y, dz, block.defaultBlockState());
   }

   /** What this piece has put there, or null for the land's own. */
   BlockState get(int dx, int y, int dz) {
      Spot b = this.blocks.get(BlockPos.asLong(this.site.x() + dx, y, this.site.z() + dz));
      return b == null ? null : b.state;
   }

   /** A chest with one of the tables hollow_crown:waste/chests/{cache,ruin,hall,vault,rift}, from the least to the best, the rift's own last. */
   void chest(int dx, int y, int dz, BlockState chest, String table) {
      CompoundTag tag = new CompoundTag();
      tag.putString("id", "minecraft:chest");
      tag.putString("LootTable", HollowCrown.MODID + ":waste/chests/" + table);
      this.set(dx, y, dz, chest, tag);
   }

   /** A steady number for a block of this piece, for its small variations. */
   int hash(int dx, int y, int dz) {
      return Terrain.hash(this.site.x() + dx, this.site.z() + dz, 7000 + y);
   }
}
