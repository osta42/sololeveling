package com.sololeveling;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Level-gated dimensions (owner's pack quiz, 2026-12-17): the Nether opens at hunter level 30 and the End at 60. A hunter
 * below the level is turned back at the portal by a System box naming the level; creative and spectator players pass.
 * Operators change the numbers in the server config ({@code solo_leveling-server.toml}) or with
 * {@code /system realm nether|end <level>}; 0 opens the realm to everyone. Leaving the Nether or the End is never blocked.
 */
public final class Realms {
   public static final int NETHER_DEFAULT = 30;
   public static final int END_DEFAULT = 60;
   /** Deeper Dark's dimension under the Ancient Cities: Warden country, sealed like the End (checklist C1, 2026-12-21). */
   public static final int DEEP_DEFAULT = 60;
   public static final ResourceKey<Level> DEEP = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
      net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("deeper_dark", "deeper_dark"));
   /** A refused hunter standing in the portal hears it again at most this often. */
   private static final long TELL_EVERY_MS = 5000L;

   public static final ModConfigSpec SPEC;
   private static final ModConfigSpec.IntValue NETHER;
   private static final ModConfigSpec.IntValue END;
   private static final ModConfigSpec.IntValue DEEP_LEVEL;

   static {
      ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
      builder.comment("Hunter level needed to enter a dimension (0 = open to everyone). Creative and spectator players always pass.").push("realms");
      NETHER = builder.defineInRange("netherLevel", NETHER_DEFAULT, 0, Sys.MAX_LEVEL);
      END = builder.defineInRange("endLevel", END_DEFAULT, 0, Sys.MAX_LEVEL);
      DEEP_LEVEL = builder.comment("The Deeper Dark (deeper_dark:deeper_dark), when that mod is in the pack")
         .defineInRange("deeperDarkLevel", DEEP_DEFAULT, 0, Sys.MAX_LEVEL);
      builder.pop();
      SPEC = builder.build();
   }

   private static final Map<UUID, Long> TOLD = new ConcurrentHashMap<>();

   private Realms() {
   }

   private static int read(ModConfigSpec.IntValue value, int fallback) {
      return SPEC.isLoaded() ? value.get() : fallback;
   }

   public static int netherLevel() {
      return read(NETHER, NETHER_DEFAULT);
   }

   public static int endLevel() {
      return read(END, END_DEFAULT);
   }

   public static int deepLevel() {
      return read(DEEP_LEVEL, DEEP_DEFAULT);
   }

   /** 0 for the Nether, 1 for the End, -1 for anything else. */
   static int realm(ResourceKey<Level> dimension) {
      return dimension == Level.NETHER ? 0 : dimension == Level.END ? 1 : dimension.equals(DEEP) ? 2 : -1;
   }

   /** The level a realm asks for; 0 if it asks for none. */
   public static int needed(int realm) {
      return realm == 0 ? netherLevel() : realm == 1 ? endLevel() : realm == 2 ? deepLevel() : 0;
   }

   /** The level this hunter still lacks to enter {@code to}: 0 if they may go. */
   public static int refusal(ServerPlayer player, ResourceKey<Level> to) {
      int need = needed(realm(to));
      return player.level().dimension() == to ? 0 : refusal(Sys.data(player).level, need, player.isCreative() || player.isSpectator());
   }

   /** The rule itself: the level still lacked, 0 if the hunter may go. Creative and spectator players always may. */
   static int refusal(int hunterLevel, int need, boolean exempt) {
      return need <= 0 || exempt || hunterLevel >= need ? 0 : need;
   }

   /** Sends the System box, unless it was sent a moment ago. Returns true if it was sent. */
   static boolean tell(ServerPlayer player, int realm, int need) {
      long now = System.currentTimeMillis();
      Long last = TOLD.get(player.getUUID());
      if (last != null && now - last < TELL_EVERY_MS) {
         return false;
      }
      TOLD.put(player.getUUID(), now);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.REALM_SEALED, realm, need));
      return true;
   }

   /**
    * Stands between the portal and its timer, before the game looks for (or builds) the portal on the far side. Only
    * the two vanilla portals that lead into a realm are caught here; anything else is caught on arrival below.
    */
   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Pre event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.portalProcess == null) {
         return;
      }
      ResourceKey<Level> here = player.level().dimension();
      ResourceKey<Level> to = player.portalProcess.isSamePortal((Portal) Blocks.NETHER_PORTAL) && here != Level.NETHER ? Level.NETHER
         : player.portalProcess.isSamePortal((Portal) Blocks.END_PORTAL) && here != Level.END ? Level.END : null;
      if (to == null) {
         return;
      }
      int need = refusal(player, to);
      if (need > 0) {
         player.portalProcess = null;
         tell(player, realm(to), need);
      }
   }

   /** The backstop: any other way into the Nether or the End (other mods' portals, teleports). */
   @SubscribeEvent
   public static void onTravel(EntityTravelToDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         int need = refusal(player, event.getDimension());
         if (need > 0) {
            event.setCanceled(true);
            tell(player, realm(event.getDimension()), need);
         }
      }
   }

   @SubscribeEvent
   public static void commands(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("system").requires(s -> s.hasPermission(2)).then(Commands.literal("realm")
         .executes(c -> {
            c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.realm.show", netherLevel(), endLevel()), false);
            return 1;
         })
         .then(Commands.literal("nether").then(Commands.argument("level", IntegerArgumentType.integer(0, Sys.MAX_LEVEL)).executes(c -> set(c, 0))))
         .then(Commands.literal("end").then(Commands.argument("level", IntegerArgumentType.integer(0, Sys.MAX_LEVEL)).executes(c -> set(c, 1))))));
   }

   private static int set(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, int realm) {
      int level = IntegerArgumentType.getInteger(c, "level");
      if (!setLevel(realm, level)) {
         c.getSource().sendFailure(Component.translatable("command.solo_leveling.realm.unloaded"));
         return 0;
      }
      c.getSource().sendSuccess(() -> Component.translatable("command.solo_leveling.realm." + (realm == 0 ? "nether" : "end"), level), true);
      return 1;
   }

   /** The server self-test's checks for this class. */
   static void selfTest(ServerPlayer player, java.util.function.BiConsumer<String, Boolean> check) {
      PlayerData data = Sys.data(player);
      int before = data.level;
      check.accept("realms: the config is loaded with the Nether at 30 and the End at 60", SPEC.isLoaded() && netherLevel() == 30 && endLevel() == 60);
      data.level = 29;
      check.accept("realms: level 29 is turned back from the Nether, told it needs 30", refusal(player, Level.NETHER) == 30 && refusal(player, Level.OVERWORLD) == 0);
      data.level = 30;
      check.accept("realms: level 30 enters the Nether but not the End", refusal(player, Level.NETHER) == 0 && refusal(player, Level.END) == 60);
      data.level = 60;
      check.accept("realms: level 60 enters the End", refusal(player, Level.END) == 0);
      data.level = 1;
      check.accept("realms: creative and spectator pass at level 1", refusal(1, 60, true) == 0 && refusal(1, 60, false) == 60 && refusal(player, Level.END) == 60);
      // the portal: its timer is taken away below the level and kept at it
      TOLD.clear();
      player.portalProcess = new net.minecraft.world.entity.PortalProcessor((Portal) Blocks.NETHER_PORTAL, player.blockPosition());
      onTick(new PlayerTickEvent.Pre(player));
      boolean stopped = player.portalProcess == null;
      data.level = 30;
      player.portalProcess = new net.minecraft.world.entity.PortalProcessor((Portal) Blocks.NETHER_PORTAL, player.blockPosition());
      onTick(new PlayerTickEvent.Pre(player));
      check.accept("realms: the Nether portal stops a level 1 hunter and lets a level 30 one through", stopped && player.portalProcess != null);
      player.portalProcess = new net.minecraft.world.entity.PortalProcessor((Portal) Blocks.END_PORTAL, player.blockPosition());
      onTick(new PlayerTickEvent.Pre(player));
      check.accept("realms: the End portal stops a level 30 hunter", player.portalProcess == null);
      boolean travel = net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new EntityTravelToDimensionEvent(player, Level.END)).isCanceled()
         && !net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new EntityTravelToDimensionEvent(player, Level.NETHER)).isCanceled();
      check.accept("realms: any other way into the End is refused too", travel);
      check.accept("realms: the Deeper Dark is sealed below 60 like the End", refusal(player, DEEP) == 60);
      TOLD.clear();
      check.accept("realms: the System box is sent once, not every tick", tell(player, 1, 60) && !tell(player, 1, 60));
      check.accept("realms: operators can move the levels", setLevel(0, 45) && netherLevel() == 45 && refusal(player, Level.NETHER) == 45
         && setLevel(0, 0) && refusal(player, Level.NETHER) == 0 && setLevel(0, NETHER_DEFAULT) && netherLevel() == NETHER_DEFAULT);
      TOLD.clear();
      data.level = before;
   }

   /** Changes a realm's level and saves the config file. False while the server config is not loaded. */
   public static boolean setLevel(int realm, int level) {
      if (!SPEC.isLoaded()) {
         return false;
      }
      ModConfigSpec.IntValue value = realm == 0 ? NETHER : END;
      value.set(Math.clamp(level, 0, Sys.MAX_LEVEL));
      value.save();
      return true;
   }
}
