package com.hollowcrown;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Which of the Citadel's six bosses have fallen, for the whole world (owner, 2026-12-23: "the citadel is cleared for the
 * whoel server, its like the end where when one person/ party completes it its completed for evryone"), and whether the
 * basement stands in this world.
 */
final class Clears extends SavedData {
   static final int ALL = (1 << CitadelFights.SPOTS.length) - 1;
   private static final SavedData.Factory<Clears> TYPE = new SavedData.Factory<>(Clears::new, (tag, registries) -> {
      Clears clears = new Clears();
      clears.bits = tag.getInt("cleared") & ALL;
      clears.basement = tag.getInt("basement");
      clears.chests = java.util.BitSet.valueOf(tag.getLongArray("chests"));
      return clears;
   });

   int bits, basement;
   /** Which of CitadelLoot.ADDED this world has been given. */
   java.util.BitSet chests = new java.util.BitSet();

   static Clears of(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE, "hollow_crown_citadel");
   }

   int left() {
      return CitadelFights.SPOTS.length - Integer.bitCount(this.bits);
   }

   @Override
   public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
      tag.putInt("cleared", this.bits);
      tag.putInt("basement", this.basement);
      tag.putLongArray("chests", this.chests.toLongArray());
      return tag;
   }
}
