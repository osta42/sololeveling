package com.huntercampaign.chapters;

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
         .then(Commands.literal("fight").executes(c -> {
            ServerPlayer hunter = c.getSource().getPlayerOrException();
            Chapter2Lodger.make(hunter, before(hunter, 8.0), Chapter2Lodger.WAITING).begin(hunter);
            return 1;
         }))));
   }

   private static Vec3 before(ServerPlayer hunter, double far) {
      return Chapter2Scenes.ground(hunter.serverLevel(), hunter.position().add(Vec3.directionFromRotation(0.0F, hunter.getYRot()).scale(far)));
   }
}
