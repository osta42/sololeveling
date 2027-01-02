package com.huntercampaign.places;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

/**
 * Where things are, by name ("town.square"): the places set them when they are built, scenes, people and foes only ask for the
 * name. Kept with the world. The names are agreed in docs/campaign/NIGHT.md. A test sets its own on a bare field.
 */
public final class Spots extends SavedData {
   public record Spot(Vec3 at, float yaw) {
   }

   private static final Factory<Spots> FACTORY = new Factory<>(Spots::new, Spots::load);
   private final Map<String, Spot> all = new HashMap<>();

   private static Spots of(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "hunter_campaign_spots");
   }

   public static void set(ServerLevel level, String name, Vec3 at, float yaw) {
      Spots spots = of(level);
      spots.all.put(name, new Spot(at, yaw));
      spots.setDirty();
   }

   static void drop(ServerLevel level, String name) {
      Spots spots = of(level);
      if (spots.all.remove(name) != null) {
         spots.setDirty();
      }
   }

   /** Null when nothing of that name has been built. */
   public static Spot get(ServerLevel level, String name) {
      return of(level).all.get(name);
   }

   /** Where anything of the story is; only to be read. */
   static java.util.Collection<Spot> all(ServerLevel level) {
      return of(level).all.values();
   }

   /** Every spot whose name begins so, by name: "pit.guard." */
   public static Map<String, Spot> under(ServerLevel level, String begin) {
      Map<String, Spot> found = new java.util.TreeMap<>();
      of(level).all.forEach((name, spot) -> {
         if (name.startsWith(begin)) {
            found.put(name, spot);
         }
      });
      return found;
   }

   private static Spots load(CompoundTag tag, HolderLookup.Provider lookup) {
      Spots spots = new Spots();
      for (String name : tag.getAllKeys()) {
         CompoundTag one = tag.getCompound(name);
         spots.all.put(name, new Spot(new Vec3(one.getDouble("x"), one.getDouble("y"), one.getDouble("z")), one.getFloat("yaw")));
      }
      return spots;
   }

   @Override
   public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
      this.all.forEach((name, spot) -> {
         CompoundTag one = new CompoundTag();
         one.putDouble("x", spot.at.x);
         one.putDouble("y", spot.at.y);
         one.putDouble("z", spot.at.z);
         one.putFloat("yaw", spot.yaw);
         tag.put(name, one);
      });
      return tag;
   }
}
