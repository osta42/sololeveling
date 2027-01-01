package com.huntercampaign.chapters;

import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** For building: /campaign chapter2 forget, guests (everybody at the table), clear, pose N (the Lodger before you), straw WEAR HOW, fight. */
final class Chapter2Commands {
   private Chapter2Commands() {
   }

   static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("campaign").then(Commands.literal("chapter2").requires(source -> source.hasPermission(2))
         .then(Commands.literal("forget").executes(c -> {
            Chapter2Scenes.forget(c.getSource().getPlayerOrException());
            return 1;
         }))
         .then(Commands.literal("guests").executes(c -> {
            Chapter2Scenes.guests(c.getSource().getLevel(), true);
            return 1;
         }))
         .then(Commands.literal("clear").executes(c -> {
            ServerLevel level = c.getSource().getLevel();
            Chapter2Scenes.guests(level, false);
            level.getEntities(Chapter2.LODGER.get(), one -> true).forEach(net.minecraft.world.entity.Entity::discard);
            Chapter2Straw.clear(level, "pose");
            return 1;
         }))
         .then(Commands.literal("pose").then(Commands.argument("act", IntegerArgumentType.integer(0, 12)).executes(c -> {
            ServerPlayer hunter = c.getSource().getPlayerOrException();
            c.getSource().getLevel().getEntities(Chapter2.LODGER.get(), one -> true).forEach(net.minecraft.world.entity.Entity::discard);
            Chapter2Lodger.make(hunter, before(hunter, 4.0), Chapter2Lodger.WAITING).pose(IntegerArgumentType.getInteger(c, "act"));
            return 1;
         })))
         .then(Commands.literal("straw").then(Commands.argument("wear", IntegerArgumentType.integer(0, 5)).then(Commands.argument("how", IntegerArgumentType.integer(0, 4)).executes(c -> {
            ServerPlayer hunter = c.getSource().getPlayerOrException();
            Chapter2Straw.make(hunter.serverLevel(), new Spots.Spot(before(hunter, 3.5), hunter.getYRot() + 180.0F), IntegerArgumentType.getInteger(c, "wear"), IntegerArgumentType.getInteger(c, "how"), "pose");
            return 1;
         }))))
         .then(Commands.literal("map").then(Commands.argument("step", IntegerArgumentType.integer(4, 64)).executes(c -> {
            map(c.getSource().getLevel(), IntegerArgumentType.getInteger(c, "step"));
            return 1;
         })))
         .then(Commands.literal("check").executes(c -> {
            ServerLevel level = c.getSource().getLevel();
            Spots.under(level, "c2.").forEach((name, spot) -> {
               var p = net.minecraft.core.BlockPos.containing(spot.at());
               boolean free = level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && level.getFluidState(p).isEmpty() && level.getFluidState(p.above()).isEmpty();
               boolean floor = !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() || !level.getBlockState(p).getCollisionShape(level, p).isEmpty();
               if (!floor || !free && !name.contains("seat")) {
                  com.huntercampaign.Campaign.LOG.info("[chapter2 check] BAD {} at {}: {} on {}", name, p.toShortString(), level.getBlockState(p), level.getBlockState(p.below()));
               }
            });
            com.huntercampaign.Campaign.LOG.info("[chapter2 check] done");
            return 1;
         }))
         .then(Commands.literal("show").then(Commands.argument("what", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
            show(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "what"));
            return 1;
         })))
         .then(Commands.literal("fight").executes(c -> {
            ServerPlayer hunter = c.getSource().getPlayerOrException();
            Chapter2Lodger.make(hunter, before(hunter, 8.0), Chapter2Lodger.WAITING).begin(hunter);
            return 1;
         }))));
   }

   /** The land round Emptyfold as the generator has it, for the log: ~ water, else the height over 62 in letters (a is 63). */
   private static void map(ServerLevel level, int step) {
      var generator = level.getChunkSource().getGenerator();
      var random = level.getChunkSource().randomState();
      var mid = Chapter2Emptyfold.MIDDLE;
      for (int z = -420; z <= 420; z += step) {
         StringBuilder line = new StringBuilder();
         for (int x = -520; x <= 420; x += step) {
            int floor = generator.getBaseHeight(mid.getX() + x, mid.getZ() + z, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, random) - 1;
            line.append(floor < 62 ? '~' : floor > 87 ? 'Z' : (char)('a' + floor - 62));
         }
         com.huntercampaign.Campaign.LOG.info("[chapter2 map] {} {}", String.format("%5d", z), line);
      }
   }

   /** People put where a scene has them, for a picture. */
   private static void show(ServerPlayer hunter, String what) {
      ServerLevel level = hunter.serverLevel();
      switch (what) {
         case "camp" -> {
            put(level, "greer", "c2.camp.1", Stance.STAND);
            put(level, "plough", "c2.camp.2", Stance.SIT);
            put(level, "lace", "c2.camp.3", Stance.SIT);
         }
         case "loft" -> put(level, "wat", "c2.wat", Stance.STAND);
         case "supper" -> {
            Chapter2Scenes.guests(level, false);
            Chapter2Scenes.candles(level, 7);
            put(level, "wat", "c2.seat.3", Stance.SIT);
            put(level, "greer", new Spots.Spot(Spots.get(level, "c2.seat.3").at().add(2.0, 0.0, -2.4), 30.0F), Stance.STAND);
            Chapter2Straw.clear(level, "last");
            Chapter2Straw.make(level, Spots.get(level, "c2.seat.42"), 4, Chapter2Straw.SIT, "last").scarf(true);
         }
         case "stroke" -> {
            Vec3 at = Spots.get(level, "c2.green").at().add(6.0, 0.0, 0.0);
            level.getEntities(Chapter2.LODGER.get(), one -> true).forEach(net.minecraft.world.entity.Entity::discard);
            put(level, "greer", new Spots.Spot(at.add(-1.7, 0.0, 0.3), -90.0F), Stance.LUNGE);
            Chapter2Lodger.make(hunter, at, Chapter2Lodger.WAITING).fling(new Vec3(1.0, 0.0, -0.4));
         }
         case "bar" -> put(level, "doorman", "c2.bar.man", Stance.STAND);
         default -> {
         }
      }
   }

   private static void put(ServerLevel level, String who, String spot, Stance stance) {
      put(level, who, Spots.get(level, spot), stance);
   }

   private static void put(ServerLevel level, String who, Spots.Spot spot, Stance stance) {
      People.make(level, who, spot).hold(stance);
   }

   private static Vec3 before(ServerPlayer hunter, double far) {
      return Chapter2Scenes.ground(hunter.serverLevel(), hunter.position().add(Vec3.directionFromRotation(0.0F, hunter.getYRot()).scale(far)));
   }
}
