package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.client.Chapter3Parts;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** What client/Chapter3Shots photographs, and who stands there. Coordinates are Madder's own: x inwards, y 1 the square's ground. */
public final class Chapter3Pictures {
   public record View(String name, double x, double y, double z, double tx, double ty, double tz, long time, int still, Consumer<ServerLevel> set) {
   }

   public static final List<View> VIEWS = new ArrayList<>();
   public static volatile boolean ready;

   private Chapter3Pictures() {
   }

   /** Seen from close by, wherever that is. */
   private static final java.util.Map<String, String> FINDS = new java.util.HashMap<>();

   private static void finds(ServerLevel level) {
      int[] kinds = {Chapter3Thing.TIN, Chapter3Thing.PEGS, Chapter3Thing.ELL};
      for (int n = 1; n <= 3; n++) {
         Chapter3Thing.make(level, kinds[n - 1], 0, "", "", spot(level, "loft." + n + ".find").at(), spot(level, "loft." + n + ".find").yaw());
      }
   }

   private static void view(String name, double x, double y, double z, double tx, double ty, double tz, long time, int still, Consumer<ServerLevel> set) {
      VIEWS.add(new View(name, x, y, z, tx, ty, tz, time, still, set));
   }

   public static void prepare(ServerPlayer one) {
      ServerLevel level = one.serverLevel();
      boolean land = net.neoforged.fml.ModList.get().isLoaded("tectonic");
      if (!land) {
         lay(level, new BlockPos(3000, 100, 3000));
      }
      long began = System.nanoTime();
      Chapter3Place.build(level);
      Campaign.LOG.info("[madder shots] built in {} ms, {} blocks, middle {}", (System.nanoTime() - began) / 1000000, Chapter3Place.draw(level).plan.size(), Chapter3Place.middle(level));
      one.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
      views();
      ready = true;
   }

   /** A flat world has no ground deep enough for a cellar: this is some, 30 thick where it must be. */
   static void lay(ServerLevel level, BlockPos o) {
      Chapter3Place.origin = o;
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int x = -128; x <= 100; x++) {
         for (int z = -68; z <= 68; z++) {
            boolean deep = x > 8 && x < 92 && Math.abs(z) < 20;
            for (int y = deep ? -30 : -6; y <= 0; y++) {
               level.setBlock(p.set(o.getX() + x, o.getY() + y, o.getZ() + z), (y == 0 ? net.minecraft.world.level.block.Blocks.GRASS_BLOCK : y > -4 ? net.minecraft.world.level.block.Blocks.DIRT : net.minecraft.world.level.block.Blocks.STONE).defaultBlockState(), 2 | 16);
            }
         }
      }
   }

   private static Spots.Spot spot(ServerLevel level, String name) {
      return Spots.get(level, "madder." + name);
   }

   private static Folk folk(ServerLevel level, String who, String spot, Stance stance) {
      Folk one = Chapter3People.make(level, who, spot(level, spot));
      one.hold(stance);
      return one;
   }

   private static void clear(ServerLevel level) {
      List<Entity> all = new ArrayList<>();
      level.getAllEntities().forEach(all::add);
      all.stream().filter(one -> one instanceof Mob || one instanceof Chapter3Thing).forEach(Entity::discard);
   }

   private static Chapter3Moth moth(ServerLevel level, boolean big, double x, double y, double z, int act, float yaw) {
      BlockPos o = Chapter3Place.middle(level);
      Chapter3Moth one = Chapter3Moth.make(level, big, new Vec3(o.getX() + x, o.getY() + y, o.getZ() + z), Chapter3Moth.SIT);
      one.pose(act, 0);
      turn(one, yaw);
      return one;
   }

   private static void turn(Mob one, float yaw) {
      one.setYRot(yaw);
      one.setYBodyRot(yaw);
      one.setYHeadRot(yaw);
   }

   private static void motley(ServerLevel level, double x, double y, double z, int act, int hue, float yaw) {
      BlockPos o = Chapter3Place.middle(level);
      Chapter3Motley one = new Chapter3Motley(Chapter3.MOTLEY.get(), level);
      one.moveTo(o.getX() + x, o.getY() + y, o.getZ() + z, yaw, 0.0F);
      level.addFreshEntity(one);
      one.pose(act, hue);
      turn(one, yaw);
   }

   private static void people(ServerLevel level) {
      folk(level, "orla", "vats.by", Stance.STIR);
      folk(level, "pia", "pia", Stance.LOOK_UP);
      folk(level, "bastian", "bastian", Stance.CARRY);
      folk(level, "hesper", "pump.hesper", Stance.READ);
      folk(level, "corwen", "phial.orla", Stance.HEAD_DOWN);
      folk(level, "madder1", "phial.tess", Stance.STAND);
   }

   private static void jars(ServerLevel level) {
      int[] c = {Chapter3Thing.RED, Chapter3Thing.BLUE, Chapter3Thing.YELLOW};
      for (int i = 1; i <= 8; i++) {
         if (spot(level, "cellar.jar." + i) != null) {
            Chapter3Thing.make(level, Chapter3Thing.JAR, c[i % 3], "jar." + i, "", spot(level, "cellar.jar." + i).at(), 0.0F);
         }
      }
   }

   private static void views() {
      int f = Chapter3Place.CF + 1;
      view("line", -101, 4.2, 5, -84, 2, -1, 7000, 60, level -> {
      });
      view("line-near", -94, 3.4, -4, -89.5, 2, 2.5, 7000, 30, level -> {
      });
      view("gate", -60, 7, 2, -20, 5, 0, 7500, 60, level -> people(level));
      view("air", -62, 44, 60, 4, 0, 0, 7500, 100, level -> {
      });
      view("square", -15.5, 5, 0.5, 2, 1, 0, 7500, 60, level -> {
      });
      view("people", -12.5, 2.7, 2.5, -6, 1.6, -2.5, 7500, 30, level -> {
      });
      view("lanes", 12, 2.8, 15, 26, 5, 0, 8500, 40, level -> {
      });
      view("sickhouse", 2, 4, -7, 0, 4, -22, 13200, 50, level -> {
         clear(level);
         folk(level, "hesper", "sick.door", Stance.READ);
      });
      view("sick-in", 6.5, 3.4, -25.2, -5, 1.6, -29, 16000, 40, level -> {
         clear(level);
         folk(level, "hesper", "sick.hesper", Stance.READ);
         for (int i = 1; i <= 8; i++) {
            Spots.Spot bed = spot(level, "bed." + i);
            Vec3 head = Vec3.directionFromRotation(0.0F, bed.yaw());
            Vec3 at = bed.at().add(head.scale(1.5)).add(0.0, 0.5625, 0.0);
            Chapter3Thing.make(level, Chapter3Thing.SLEEPER, 0, "", "", at, bed.yaw() + 180.0F);
         }
         Chapter3Thing.make(level, Chapter3Thing.BOOK, 0, "", "", spot(level, "sick.book").at(), spot(level, "sick.book").yaw());
      });
      view("lamps", 4.5, 3, -9.5, -1.5, 4.2, -19, 17000, 50, level -> {
         clear(level);
         folk(level, "hesper", "sick.door", Stance.POINT);
         moth(level, false, -4, 3.4, -15, Chapter3Parts.FLY, 200);
         moth(level, false, 2, 4.6, -16, Chapter3Parts.SWOOP, 320);
         moth(level, true, -2, 5.5, -13.5, Chapter3Parts.FLY, 250);
         moth(level, false, 4.4, 5, -18, Chapter3Parts.FLY, 30);
      });
      view("loft", -12, 8, -11, -20, 7.5, -29, 9000, 50, level -> {
         clear(level);
         finds(level);
         for (int i = 1; i <= 7; i++) {
            Chapter3Moth.make(level, false, spot(level, "loft.1.moth." + i).at(), Chapter3Moth.SIT).setNoAi(true);
         }
      });
      view("loft-lamps", -24.5, 8.3, -26.6, -16, 7.2, -29.5, 13500, 50, level -> {
         Chapter3Moth one = Chapter3Moth.make(level, false, spot(level, "loft.1.lamp.5").at().add(0.0, 0.75, 0.0), Chapter3Moth.SIT);
         one.pose(Chapter3Parts.DRINK, 0);
         turn(one, 70);
         Chapter3Moth two = Chapter3Moth.make(level, false, spot(level, "loft.1.lamp.7").at().add(-1.4, 0.2, 1.0), Chapter3Moth.SIT);
         two.pose(Chapter3Parts.FLY, Chapter3Moth.FED);
         turn(two, 100);
      });
      view("loft-two", -5, 8, 13, -13, 7.5, 29, 9000, 50, level -> {
         clear(level);
         finds(level);
         for (int i = 1; i <= 6; i++) {
            Chapter3Thing.make(level, Chapter3Thing.JAR, Chapter3Thing.ASH, "", "", spot(level, "loft.2.ash." + i).at(), 20.0F * i);
         }
      });
      view("loft-sheets", -7.2, 8, 31.8, -17, 7.2, 27.6, 9000, 50, level -> {
         Chapter3Moth one = Chapter3Moth.make(level, false, spot(level, "loft.2.up").at().add(-1.0, -4.2, 0.0), Chapter3Moth.SIT);
         one.pose(Chapter3Parts.FLY, Chapter3Moth.SHEET);
         turn(one, -70);
         Chapter3Moth two = Chapter3Moth.make(level, false, spot(level, "loft.2.up").at().add(2.6, -3.9, 1.0), Chapter3Moth.SIT);
         two.pose(Chapter3Parts.FLY, Chapter3Moth.ASHEN);
         turn(two, -50);
      });
      view("loft-three", 27, 7, 13, 18, 7, 30, 9000, 50, level -> {
         clear(level);
         finds(level);
      });
      for (int n = 1; n <= 3; n++) {
         int hue = n;
         view("loft-bolts" + n, 23.3, 13.4, 28.4, 15, 12.1, 31.6, 9000, 40, level -> {
            clear(level);
            finds(level);
            Chapter3Moth one = Chapter3Moth.make(level, true, spot(level, "loft.3.up").at().add(0.2, 1.3, 0.0), Chapter3Moth.SIT);
            one.pose(hue == 3 ? Chapter3Parts.SHAKE : Chapter3Parts.FLY, hue);
            turn(one, -115);
         });
      }
      for (int n = 1; n <= 3; n++) {
         int which = n;
         view("find" + n, 0, 0, 0, 0, 0, 0, 9000, 40, level -> {
            clear(level);
            finds(level);
         });
         FINDS.put("find" + which, "loft." + which + ".find");
      }
      view("stair", 19, -8, 4.5, 30, -18, 4.5, 9000, 40, level -> {
      });
      view("cellar", 34.2, f + 3.4, 1.5, 66, f + 4.2, 0, 9000, 60, level -> {
         clear(level);
         jars(level);
         motley(level, 69.35, Chapter3Place.CF + 4.2, 0.5, Chapter3Parts.CLOTH, 0, -90);
      });
      view("cellar-hang", 60, f + 2, 3, 70, f + 3.5, 0, 9000, 40, level -> {
      });
      view("motley-drinks", 49, f + 3, 2.5, 42, f + 3, -6, 9000, 40, level -> {
         clear(level);
         motley(level, 42.5, f + 1.9, -5.5, Chapter3Parts.DRINK, 0, -60);
      });
      view("motley-red", 47.5, f + 1.8, 2.6, 54, f + 2.6, 0, 9000, 40, level -> {
         clear(level);
         jars(level);
         motley(level, 54, f + 1.6, 0, Chapter3Parts.BEAT, 1, 70);
         Chapter3Colour.cellar(level, 0, true, Vec3.ZERO, 0.0);
      });
      view("cellar-white", 35, f + 2.4, 2, 66, f + 2.4, -1, 9000, 60, level -> {
         clear(level);
         jars(level);
         motley(level, 50, f + 2, 2, Chapter3Parts.FLY, 4, 80);
         Chapter3Colour.cellar(level, -1, true, Vec3.ZERO, 0.0);
      });
      view("motley-splashed", 47.5, f + 1.8, 3, 54, f + 2.2, 0, 9000, 40, level -> {
         clear(level);
         jars(level);
         motley(level, 54, f + 1.5, 0, Chapter3Parts.FLY, 3, 65);
      });
      view("drain", 62.5, f + 3.4, 4.2, 67.5, f - 1.5, -0.6, 9000, 50, level -> {
         clear(level);
         Chapter3Colour.cellar(level, -1, false, Vec3.ZERO, 0.0);
         Chapter3Place.drain(level, 1);
         folk(level, "hesper", "cellar.drain.hesper", Stance.READ);
         folk(level, "orla", "cellar.drain.orla", Stance.STAND);
         Chapter3Thing.make(level, Chapter3Thing.PLUG, 0, "", "", spot(level, "cellar.plug").at(), 90.0F);
      });
      view("one-red-thing", -3.2, 2.5, 1.6, 1.2, 1.5, 4.6, 12200, 50, level -> {
         clear(level);
         folk(level, "hesper", "pump.hesper", Stance.STAND);
         folk(level, "orla", "phial.orla", Stance.STAND);
         folk(level, "pia_red", "phial.pia", Stance.CHEER);
      });
      view("coloured-square", -15.5, 5, 0.5, 2, 1, 0, 11000, 80, level -> {
         clear(level);
         people(level);
         Chapter3Colour.town(level, Vec3.ZERO, 0.0);
      });
      view("coloured-air", -62, 44, 60, 4, 0, 0, 9500, 100, level -> {
      });
      view("coloured-lanes", 12, 2.8, 15, 26, 5, 0, 8500, 40, level -> {
      });
      String only = "";
      try { // madder-only.txt in the game folder: only these
         only = java.nio.file.Files.readString(java.nio.file.Path.of("madder-only.txt")).trim();
      } catch (java.io.IOException e) {
         only = "";
      }
      String these = only;
      ALL.addAll(VIEWS);
      if (!these.isEmpty()) {
         VIEWS.removeIf(v -> !v.name.matches(these));
      }
   }

   private static final List<View> ALL = new ArrayList<>();

   /** The number of a view by its name, for {@link #stand}; also of one that is not photographed this time. */
   public static int find(String name) {
      for (int i = 0; i < ALL.size(); i++) {
         if (ALL.get(i).name.equals(name)) {
            return 1000 + i;
         }
      }
      return 1000;
   }

   public static void stand(ServerPlayer one, int n) {
      View v = n >= 1000 ? ALL.get(n - 1000) : VIEWS.get(n);
      ServerLevel level = one.serverLevel();
      BlockPos o = Chapter3Place.middle(level);
      v.set.accept(level);
      level.setDayTime(v.time);
      Vec3 eye = new Vec3(o.getX() + v.x, o.getY() + v.y, o.getZ() + v.z), at = new Vec3(o.getX() + v.tx, o.getY() + v.ty, o.getZ() + v.tz);
      if (FINDS.containsKey(v.name)) {
         Spots.Spot find = spot(level, FINDS.get(v.name));
         at = find.at().add(0.0, v.name.equals("find1") ? 0.15 : 0.8, 0.0);
         eye = find.at().add(Vec3.directionFromRotation(0.0F, find.yaw()).scale(1.7)).add(0.3, 1.2, 0.0);
      }
      Vec3 to = at.subtract(eye);
      float yaw = (float)Math.toDegrees(Math.atan2(-to.x, to.z)), pitch = (float)-Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
      one.teleportTo(level, eye.x, eye.y - one.getEyeHeight(), eye.z, yaw, pitch);
   }
}
