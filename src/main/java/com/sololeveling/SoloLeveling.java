package com.sololeveling;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(SoloLeveling.MODID)
public class SoloLeveling {
   public static final String MODID = "solo_leveling";

   public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerData>> DATA = ATTACHMENTS.register(
      "player",
      () -> AttachmentType.builder(PlayerData::new)
         .serialize(PlayerData.CODEC.codec())
         .copyOnDeath()
         .sync((holder, to) -> holder == to, PlayerData.STREAM_CODEC)
         .build()
   );

   public SoloLeveling(IEventBus modBus, net.neoforged.fml.ModContainer container) {
      // names the pack shows on screen, over other mods' own language files (owner, 2026-12-19: distinct boss names)
      modBus.addListener((net.neoforged.neoforge.event.AddPackFindersEvent event) -> {
         if (event.getPackType() == net.minecraft.server.packs.PackType.CLIENT_RESOURCES) {
            event.addPackFinders(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MODID, "resourcepacks/names"), net.minecraft.server.packs.PackType.CLIENT_RESOURCES,
                  net.minecraft.network.chat.Component.literal("Solo Leveling: pack names"), net.minecraft.server.packs.repository.PackSource.BUILT_IN, true,
                  net.minecraft.server.packs.repository.Pack.Position.TOP);
         }
         // one progression (owner, 2026-12-20): Skill Tree's trees earn no experience of their own; points come from System levels
         if (event.getPackType() == net.minecraft.server.packs.PackType.SERVER_DATA) {
            if (Boolean.getBoolean("sololeveling.selftest") || Boolean.getBoolean("sololeveling.clienttest")) {
               // stand-ins for Skill Tree's two trees and one other tree, so the self-test can check the link against Puffish itself;
               // added first so they sit below the filter, as Skill Tree's own files do
               event.addPackFinders(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MODID, "datapacks/selftest_trees"), net.minecraft.server.packs.PackType.SERVER_DATA,
                     net.minecraft.network.chat.Component.literal("Solo Leveling: self-test trees"), net.minecraft.server.packs.repository.PackSource.BUILT_IN, true,
                     net.minecraft.server.packs.repository.Pack.Position.TOP);
            }
            event.addPackFinders(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MODID, "datapacks/one_progression"), net.minecraft.server.packs.PackType.SERVER_DATA,
                  net.minecraft.network.chat.Component.literal("Solo Leveling: one progression"), net.minecraft.server.packs.repository.PackSource.BUILT_IN, true,
                  net.minecraft.server.packs.repository.Pack.Position.TOP);
            // speed-ups for three data pack mods whose every-tick functions wrote the whole player out (QC 2026-12-21): each
            // override is a changed copy of one function of one exact version, so it is only added beside that version
            speedPack(event, "mr_deeper_dark", "3.1.0", "speed_deeper_dark");
            speedPack(event, "mr_immersive_sound", "0.2", "speed_immersive_sound");
            speedPack(event, "spawnanimations", "1.11.7+bump+mod", "speed_spawn_animations");
         }
      });
      container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, Realms.SPEC);
      container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, MobRules.SPEC, "solo_leveling-mobs.toml");
      container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, OldGear.SPEC, "solo_leveling-old-gear.toml");
      NeoForge.EVENT_BUS.register(Realms.class);
      ATTACHMENTS.register(modBus);
      Deep.init(modBus);
      Fx.PARTICLES.register(modBus);
      modBus.addListener(Net::register);
      NeoForge.EVENT_BUS.register(new Events());
      NeoForge.EVENT_BUS.register(Mastery.class);
      NeoForge.EVENT_BUS.register(Skills.class);
      NeoForge.EVENT_BUS.register(MoreSkills.class);
      NeoForge.EVENT_BUS.register(Mage.class);
      NeoForge.EVENT_BUS.register(ClassKit.class);
      NeoForge.EVENT_BUS.register(Guardian.class);
      NeoForge.EVENT_BUS.register(Berserker.class);
      NeoForge.EVENT_BUS.register(BladeDancer.class);
      NeoForge.EVENT_BUS.register(Spells.class);
      NeoForge.EVENT_BUS.register(Passives.class);
      NeoForge.EVENT_BUS.register(ModItems.class);
      NeoForge.EVENT_BUS.register(Quests.class);
      NeoForge.EVENT_BUS.register(Jobs.class);
      NeoForge.EVENT_BUS.register(Mobs.class);
      NeoForge.EVENT_BUS.register(Dragons.class);
      NeoForge.EVENT_BUS.register(SpawnWatch.class);
      NeoForge.EVENT_BUS.register(Combat.class);
      NeoForge.EVENT_BUS.register(GearGrades.class);
      NeoForge.EVENT_BUS.register(Milestones.class);
      NeoForge.EVENT_BUS.register(Feedback.class);
      NeoForge.EVENT_BUS.register(Fx.class);
      NeoForge.EVENT_BUS.register(Trials.class);
      NeoForge.EVENT_BUS.register(Work.class);
      NeoForge.EVENT_BUS.register(Ores.class);
      NeoForge.EVENT_BUS.register(Home.class);
      NeoForge.EVENT_BUS.register(Vigour.class);
      NeoForge.EVENT_BUS.register(JobsPlus.class);
      NeoForge.EVENT_BUS.register(Hunts.class);
      NeoForge.EVENT_BUS.register(Affixes.class);
      NeoForge.EVENT_BUS.register(Arrivals.class);
      NeoForge.EVENT_BUS.register(GearBalance.class);
      NeoForge.EVENT_BUS.register(Meals.class);
      NeoForge.EVENT_BUS.register(Gates.class);
      NeoForge.EVENT_BUS.register(SealedGates.class);
      NeoForge.EVENT_BUS.register(Rings.class);
      NeoForge.EVENT_BUS.register(Spire.class);
      NeoForge.EVENT_BUS.register(CitadelSpoils.class);
      NeoForge.EVENT_BUS.register(Floors.class);
      NeoForge.EVENT_BUS.register(Ride.class);
      NeoForge.EVENT_BUS.register(KingsBell.class);
      NeoForge.EVENT_BUS.register(SpireTwists.class);
      NeoForge.EVENT_BUS.register(Dungeons.class);
      NeoForge.EVENT_BUS.register(SpawnRise.class);
      NeoForge.EVENT_BUS.register(Mistward.class);
      NeoForge.EVENT_BUS.register(Guide.class);
      NeoForge.EVENT_BUS.register(Party.class);
      NeoForge.EVENT_BUS.register(PartyMarks.class);
      NeoForge.EVENT_BUS.register(FriendlyFire.class);
      NeoForge.EVENT_BUS.register(PartyPets.class);
      NeoForge.EVENT_BUS.register(RaidRegistry.class);
      NeoForge.EVENT_BUS.register(Bosses.class);
      NeoForge.EVENT_BUS.register(Camps.class);
      NeoForge.EVENT_BUS.register(ValleyRoads.class);
      NeoForge.EVENT_BUS.register(Wards.class);
      NeoForge.EVENT_BUS.register(OldGear.class);
      NeoForge.EVENT_BUS.register(Lore.class);
      NeoForge.EVENT_BUS.register(LoreEnd.class); // before LoreKeep: a named thing on the king's stone
      NeoForge.EVENT_BUS.register(LoreKeep.class);
      NeoForge.EVENT_BUS.register(Mounts.class);
      Dragons.init();
      Mobs.init();
      Ores.init();
      Hunts.init();
      Affixes.init();
      FloorBlocks.load();
      Refinery.BLOCKS.register(modBus);
      ModItems.ITEMS.register(modBus);
      SystemLoot.init(modBus);
      Retired.init(modBus);
      OldGear.init(modBus);
      modBus.addListener(ModItems::creativeTab);
      NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, SoloLeveling::commands);
      NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, Party::commands);
      NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, Mounts::commands);
      NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, Lore::commands);
      NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, Camps::commands);
      NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, SealedGates::commands);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.AddReloadListenerEvent.class, Families::onReload);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.AddReloadListenerEvent.class, RaidRegistry::onReload);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.AddReloadListenerEvent.class, BossCombat::onReload);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.AddReloadListenerEvent.class, Spells::onReload);
      if (Boolean.getBoolean("sololeveling.selftest")) {
         NeoForge.EVENT_BUS.register(new SelfTest());
         modBus.addListener(net.neoforged.neoforge.event.RegisterGameTestsEvent.class, event -> {
            try {
               event.register(SelfTest.class.getMethod("waitForSelfTest", net.minecraft.gametest.framework.GameTestHelper.class));
            } catch (NoSuchMethodException e) {
               throw new IllegalStateException(e);
            }
         });
      }
   }

   private static int gate(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, boolean red)
      throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = EntityArgument.getPlayer(c, "target");
      boolean opened = Gates.open(player, red);
      c.getSource().sendSuccess(() -> Component.translatable(opened ? "command.solo_leveling.gate" : "command.solo_leveling.gate.none", player.getDisplayName()), true);
      return opened ? 1 : 0;
   }

   private static int hunt(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, int tier)
      throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = EntityArgument.getPlayer(c, "target");
      boolean opened = Hunts.start(player, tier) != null;
      c.getSource().sendSuccess(() -> Component.translatable(opened ? "command.solo_leveling.hunt" : "command.solo_leveling.hunt.none", player.getDisplayName()), true);
      return opened ? 1 : 0;
   }

   /** /system raid: drives the raid screens by hand until the raid registry exists. */
   private static int raid(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, boolean done) {
      c.getSource().sendSuccess(() -> Component.translatable(done ? "command.solo_leveling.raid" : "command.solo_leveling.raid.none"), true);
      return done ? 1 : 0;
   }

   /** /system level|xp|job|moblevel|hunt|respec, for operators. */
   private static void commands(RegisterCommandsEvent event) {
      event.getDispatcher().register(
         Commands.literal("system")
            .requires(s -> s.hasPermission(2))
            .then(Commands.literal("level").then(Commands.argument("target", EntityArgument.player())
               .then(Commands.argument("level", IntegerArgumentType.integer(1, Sys.MAX_LEVEL)).executes(c -> {
                  ServerPlayer player = EntityArgument.getPlayer(c, "target");
                  Sys.setLevel(player, IntegerArgumentType.getInteger(c, "level"));
                  c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.level", player.getDisplayName(), Sys.data(player).level), true);
                  return 1;
               }))))
            .then(Commands.literal("xp").then(Commands.argument("target", EntityArgument.player())
               .then(Commands.argument("amount", IntegerArgumentType.integer(1)).executes(c -> {
                  ServerPlayer player = EntityArgument.getPlayer(c, "target");
                  int amount = IntegerArgumentType.getInteger(c, "amount");
                  Sys.addXp(player, amount, false); // flat: what the quest book says is what it pays
                  c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.xp", amount, player.getDisplayName()), true);
                  return 1;
               }))))
            // the quest book's rewards: a share of the level the hunter is on, so a page is worth the same early and late
            // one stroke of the king's bell, for hearing it: loudness in percent
            .then(Commands.literal("bell").then(Commands.argument("percent", IntegerArgumentType.integer(1, 100)).executes(c -> {
               KingsBell.toll(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "percent") / 100.0F);
               return 1;
            })))
            .then(Commands.literal("reward").then(Commands.argument("target", EntityArgument.player())
               .then(Commands.argument("percent", IntegerArgumentType.integer(1, 100)).executes(c -> {
                  ServerPlayer player = EntityArgument.getPlayer(c, "target");
                  int xp = (int)Math.clamp(Sys.rewardBasis(Sys.data(player).level) * IntegerArgumentType.getInteger(c, "percent") / 100L, 1L, Integer.MAX_VALUE);
                  Sys.addXp(player, xp, false);
                  c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.reward", player.getDisplayName(), xp), true);
                  return 1;
               }))))
            .then(Commands.literal("job").then(Commands.argument("target", EntityArgument.player())
               .then(Commands.argument("job", IntegerArgumentType.integer(0, Jobs.Job.values().length - 1)).executes(c -> {
                  ServerPlayer player = EntityArgument.getPlayer(c, "target");
                  Jobs.Job job = Jobs.Job.values()[IntegerArgumentType.getInteger(c, "job")];
                  Jobs.grant(player, job);
                  c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.job", player.getDisplayName(), Component.translatable(job.key())), true);
                  return 1;
               }))))
            .then(Commands.literal("moblevel").then(Commands.argument("targets", EntityArgument.entities())
               .then(Commands.argument("level", IntegerArgumentType.integer(1, Mobs.MAX_LEVEL)).executes(c -> {
                  int level = IntegerArgumentType.getInteger(c, "level");
                  int changed = 0;
                  for (net.minecraft.world.entity.Entity entity : EntityArgument.getEntities(c, "targets")) {
                     if (entity instanceof net.minecraft.world.entity.Mob mob) {
                        Mobs.setLevel(mob, level);
                        changed++;
                     }
                  }
                  int count = changed;
                  c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.moblevel", count, level), true);
                  return changed;
               }))))
            .then(Commands.literal("hunt").then(Commands.argument("target", EntityArgument.player()).executes(c -> hunt(c, Hunts.MARKED))
               .then(Commands.literal("calamity").executes(c -> hunt(c, Hunts.CALAMITY)))))
            .then(Commands.literal("gate").then(Commands.argument("target", EntityArgument.player()).executes(c -> gate(c, false))
               .then(Commands.literal("red").executes(c -> gate(c, true)))))
            // measuring: /system balance gear fights with the pack's real Silent Gear, plain and graded (GearBalance)
            .then(Commands.literal("balance").then(Commands.literal("gear").executes(c -> {
               var at = c.getSource().getPosition();
               return GearBalance.run(c.getSource().getLevel(), at.x, at.y, at.z);
            })))
            // testing: /system spire enter <player> <floor> starts a floor from anywhere, /system spire leave <player> ends it
            .then(Commands.literal("spire").then(Commands.literal("enter").then(Commands.argument("target", EntityArgument.player())
               .then(Commands.argument("floor", IntegerArgumentType.integer(1, Floors.FLOORS)).executes(c -> {
                  boolean ok = Floors.start(EntityArgument.getPlayer(c, "target"), IntegerArgumentType.getInteger(c, "floor"));
                  c.getSource().sendSuccess(() -> Component.literal(ok ? "Floor started" : "The floor is not open"), true);
                  return ok ? 1 : 0;
               })))).then(Commands.literal("leave").then(Commands.argument("target", EntityArgument.player()).executes(c -> {
                  boolean ok = Floors.withdraw(EntityArgument.getPlayer(c, "target"));
                  c.getSource().sendSuccess(() -> Component.literal(ok ? "Left the floor" : "Not on a floor"), true);
                  return ok ? 1 : 0;
               }))))
            // play tests: /system spire stats lists what holds the floor the caller stands on
            .then(Commands.literal("spire").then(Commands.literal("stats").executes(c -> {
               java.util.List<String> lines = Floors.stats(c.getSource().getPlayerOrException());
               if (lines.isEmpty()) {
                  c.getSource().sendFailure(Component.literal("Nothing is left alive on this floor, or you are not on one"));
               }
               lines.forEach(line -> c.getSource().sendSuccess(() -> Component.literal(line), false));
               return lines.size();
            })))
            .then(Commands.literal("spire").then(Commands.literal("floor").then(Commands.argument("target", EntityArgument.player())
               .then(Commands.argument("cleared", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, Floors.FLOORS)).executes(c -> {
                  ServerPlayer player = EntityArgument.getPlayer(c, "target");
                  int cleared = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "cleared");
                  Floors.setCleared(c.getSource().getServer(), cleared);
                  c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.spire.floor", player.getDisplayName(), cleared), true);
                  return 1;
               })))).executes(c -> {
               boolean raised = Spire.raise(c.getSource().getServer().overworld());
               c.getSource().sendSuccess(() -> Component.translatable(raised ? "command.solo_leveling.spire" : "command.solo_leveling.spire.stands"), true);
               return raised ? 1 : 0;
            }))
            .then(Commands.literal("raid").then(Commands.argument("target", EntityArgument.player())
               .then(Commands.literal("entrance").then(Commands.argument("structure", net.minecraft.commands.arguments.ResourceLocationArgument.id())
                  .then(Commands.argument("rank", IntegerArgumentType.integer(0, Rank.values().length - 1))
                     .then(Commands.argument("grade", IntegerArgumentType.integer(1, Raids.MAX_GRADE))
                        .then(Commands.argument("family", IntegerArgumentType.integer(0, Families.Family.values().length))
                           .then(Commands.argument("boss", com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(c -> raid(c, Raids.offer(EntityArgument.getPlayer(c, "target"),
                              new Raids.Info(net.minecraft.commands.arguments.ResourceLocationArgument.getId(c, "structure").toString(), IntegerArgumentType.getInteger(c, "rank"),
                                 IntegerArgumentType.getInteger(c, "grade"), IntegerArgumentType.getInteger(c, "family"), com.mojang.brigadier.arguments.BoolArgumentType.getBool(c, "boss")))))))))))
               // testing: find takes the hunter into the nearest structure of that kind (a real found dungeon); status logs where the raid stands
               .then(Commands.literal("find").then(Commands.argument("structure", net.minecraft.commands.arguments.ResourceLocationArgument.id())
                  .executes(c -> raid(c, RaidRegistry.travel(EntityArgument.getPlayer(c, "target"), net.minecraft.commands.arguments.ResourceLocationArgument.getId(c, "structure"))))))
               .then(Commands.literal("near").executes(c -> raid(c, RaidRegistry.travelNear(EntityArgument.getPlayer(c, "target")))))
               .then(Commands.literal("status").executes(c -> raid(c, RaidRegistry.status(EntityArgument.getPlayer(c, "target")))))
               .then(Commands.literal("enter").executes(c -> raid(c, Raids.enter(EntityArgument.getPlayer(c, "target")))))
               .then(Commands.literal("progress").then(Commands.argument("monsters", IntegerArgumentType.integer(0))
                  .then(Commands.argument("boss", IntegerArgumentType.integer(0, 100)).executes(c -> {
                     Raids.progress(EntityArgument.getPlayer(c, "target"), IntegerArgumentType.getInteger(c, "monsters"), IntegerArgumentType.getInteger(c, "boss"));
                     return raid(c, true);
                  }))))
               .then(Commands.literal("clear").executes(c -> raid(c, Raids.finish(EntityArgument.getPlayer(c, "target"), true) != null)))
               .then(Commands.literal("leave").executes(c -> {
                  ServerPlayer player = EntityArgument.getPlayer(c, "target");
                  boolean inside = Raids.finish(player, false) != null;
                  Raids.withdraw(player);
                  return raid(c, inside);
               }))))
            .then(Commands.literal("respec").then(Commands.argument("target", EntityArgument.player()).executes(c -> {
               ServerPlayer player = EntityArgument.getPlayer(c, "target");
               Sys.refund(player);
               c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.respec", player.getDisplayName()), true);
               return 1;
            })))
      );
   }

   /** Adds one of the speed-up data packs when the mod it rewrites is present in the exact version it was made from. */
   private static void speedPack(net.neoforged.neoforge.event.AddPackFindersEvent event, String mod, String version, String pack) {
      String found = net.neoforged.fml.ModList.get().getModContainerById(mod).map(c -> c.getModInfo().getVersion().toString()).orElse(null);
      if (found == null) {
         return;
      }
      if (!found.equals(version)) {
         org.slf4j.LoggerFactory.getLogger(SoloLeveling.class).warn("[solo_leveling] {} is version {}, not {}: its speed-up data pack ({}) is left out until it is redone for that version", mod, found, version, pack);
         return;
      }
      event.addPackFinders(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MODID, "datapacks/" + pack), net.minecraft.server.packs.PackType.SERVER_DATA,
            net.minecraft.network.chat.Component.literal("Solo Leveling: " + pack.replace('_', ' ')), net.minecraft.server.packs.repository.PackSource.BUILT_IN, true,
            net.minecraft.server.packs.repository.Pack.Position.TOP);
   }
}
