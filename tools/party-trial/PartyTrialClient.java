package com.sololeveling.client;

import com.sololeveling.Net;
import com.sololeveling.PartyTrial;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * TRIAL ONLY (tools/party-trial.sh copies it in for the run). One of two connected games: writes what its player really
 * sees to a file, and does with the real keys what the director (PartyTrial) asks.
 */
@EventBusSubscriber(modid = "solo_leveling", value = Dist.CLIENT)
public final class PartyTrialClient {
   private static final String WHO = System.getProperty("sololeveling.partytrial", "");
   private static final Path BUS = Path.of(System.getProperty("sololeveling.partytrial.bus", "."));
   private static final Deque<String> CHAT = new ArrayDeque<>();
   private static int title, next = 1, ticks;
   private static boolean started, asked;

   private PartyTrialClient() {
   }

   @SubscribeEvent
   public static void onChat(ClientChatReceivedEvent event) {
      if (!WHO.isEmpty()) {
         CHAT.addLast(event.getMessage().getString().replace('\n', ' '));
         while (CHAT.size() > 12) {
            CHAT.removeFirst();
         }
      }
   }

   private static void join(Minecraft mc) {
      String at = "localhost:" + PartyTrial.PORT;
      ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(at), new ServerData("trial", at, ServerData.Type.OTHER), false, null);
   }

   @SubscribeEvent
   public static void onTick(ClientTickEvent.Post event) {
      if (WHO.isEmpty()) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      ticks++;
      if (asked && mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen ask) {
         // "I know what I'm doing": the second of its buttons
         ((net.minecraft.client.gui.components.Button)ask.children().stream().filter(c -> c instanceof net.minecraft.client.gui.components.Button).toList().get(1)).onPress();
         started = true;
         return;
      }
      if (asked && mc.level != null) {
         started = true;
      }
      if (!started) {
         if (mc.getOverlay() == null && mc.level == null && ++title > 60 && !asked && (WHO.equals("host") || Files.exists(BUS.resolve("open")))) {
            started = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(6);
            mc.options.framerateLimit().set(30);
            mc.options.guiScale().set(2);
            mc.getWindow().setWindowed(1280, 720);
            mc.resizeDisplay();
            if (WHO.equals("host") && PartyTrial.AGAIN) {
               try (var saves = Files.list(mc.gameDirectory.toPath().resolve("saves"))) {
                  mc.createWorldOpenFlows().openWorld(saves.map(p -> p.getFileName().toString()).filter(n -> n.startsWith("party-")).sorted().toList().getLast(), () -> {});
               } catch (java.io.IOException e) {
                  throw new RuntimeException(e);
               }
               started = false; // "make a backup first?" comes a moment later
               asked = true;
               title = 0;
            } else if (WHO.equals("host")) {
               LevelSettings settings = new LevelSettings("party", GameType.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
               mc.createWorldOpenFlows().createFreshLevel("party-" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
                  r -> r.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(PartyTrial.CROWN ? WorldPresets.NORMAL : WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
            } else {
               join(mc);
            }
         }
         return;
      }
      if (ticks % 4 == 0) {
         tell(mc);
      }
      Path cmd = BUS.resolve(WHO + ".cmd." + next);
      if (Files.exists(cmd)) {
         try {
            String line = Files.readString(cmd);
            next++;
            act(mc, line.trim().split(" "));
         } catch (Exception e) {
            CHAT.addLast("TRIAL ERROR " + e);
            com.mojang.logging.LogUtils.getLogger().error("[party trial] " + WHO + " cannot do it", e);
         }
         tell(mc);
      }
   }

   private static void act(Minecraft mc, String[] a) throws ReflectiveOperationException {
      switch (a[0]) {
         case "yes" -> KeyMapping.click(SoloLevelingClient.ACCEPT.getKey());
         case "no" -> KeyMapping.click(SoloLevelingClient.DECLINE.getKey());
         case "act" -> PacketDistributor.sendToServer(new Net.Action(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3])));
         case "press" -> {
            if (mc.screen != null) {
               mc.screen.keyPressed(Integer.parseInt(a[1]), 0, 0);
            }
         }
         case "close" -> {
            if (mc.screen != null) {
               mc.screen.onClose();
            }
         }
         case "look" -> LoreHud.look();
         // a real click on a block, with what is in the hand
         case "use" -> {
            var at = new net.minecraft.core.BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
            mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at), net.minecraft.core.Direction.WEST, at, false));
         }
         // a real click on the nearest dial of a lift
         case "dial" -> {
            for (var car : mc.level.getEntitiesOfClass(com.sololeveling.HallProp.class, mc.player.getBoundingBox().inflate(5.0))) {
               if (car.kind() == com.sololeveling.HallProp.CAR) {
                  mc.gameMode.interact(mc.player, car, net.minecraft.world.InteractionHand.MAIN_HAND);
               }
            }
         }
         case "hold" -> {
            mc.player.getInventory().selected = Integer.parseInt(a[1]);
         }
         case "records" -> mc.setScreen(new StatusScreen(StatusScreen.Page.RECORDS));
         case "claim" -> claim(a[1]);
         case "party" -> mc.setScreen(new StatusScreen(StatusScreen.Page.PARTY));
         case "shot" -> Screenshot.grab(mc.gameDirectory, "party-" + a[1] + "-" + WHO + ".png", mc.getMainRenderTarget(), msg -> {
         });
         case "respawn" -> {
            mc.player.respawn();
            mc.setScreen(null);
         }
         case "ping" -> KeyMapping.click(SoloLevelingClient.PING.getKey());
         case "marks" -> {
            switch (a[1]) {
               case "bar" -> MarkSettings.set(MarkSettings.HEAD_BAR, a[2].equals("on"));
               case "scale" -> {
                  mc.options.guiScale().set(Integer.parseInt(a[2]));
                  mc.resizeDisplay();
               }
               default -> CHAT.addLast("TRIAL ERROR unknown " + a[1]);
            }
         }
         case "leave" -> {
            mc.level.disconnect();
            mc.disconnect(new TitleScreen());
         }
         case "join" -> join(mc);
         case "clear" -> {
            CHAT.clear();
            mc.gui.getChat().clearMessages(true);
         }
         case "quit" -> mc.stop();
         default -> CHAT.addLast("TRIAL ERROR unknown " + a[0]);
      }
   }

   /** The ids the quest book is written with (tools/GenQuests.java). */
   static long book(String name) {
      long h = 1125899906842597L;
      for (char ch : ("sololeveling/" + name).toCharArray()) {
         h = 31 * h + ch;
      }
      h ^= h >>> 29;
      h *= 0xBF58476D1CE4E5B9L;
      h ^= h >>> 32;
      return h & Long.MAX_VALUE;
   }

   /** Clicks a page's first reward, as the book's own button does. */
   private static void claim(String page) throws ReflectiveOperationException {
      Object message = Class.forName("dev.ftb.mods.ftbquests.net.ClaimRewardMessage").getConstructor(long.class, boolean.class).newInstance(book("reward/" + page + "/0"), true);
      Class.forName("dev.architectury.networking.NetworkManager").getMethod("sendToServer", net.minecraft.network.protocol.common.custom.CustomPacketPayload.class).invoke(null, message);
   }

   /** The pages this player's own book shows as done. */
   private static String quests() {
      if (!net.neoforged.fml.ModList.get().isLoaded("ftbquests")) {
         return "none";
      }
      try {
         Class<?> file = Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile");
         Object own = file.getMethod("getInstance").invoke(null), team = own == null ? null : file.getField("selfTeamData").get(own);
         if (team == null) {
            return "";
         }
         StringBuilder done = new StringBuilder();
         for (String page : List.of("re_first", "ga_gate", "ga_gates10", "lo_crake", "lo_start", "qu_4", "lo_seventh", "st_kneel", "fw_open")) {
            Object quest = file.getMethod("getQuest", long.class).invoke(own, book("quest/" + page));
            if (quest != null && (Boolean)team.getClass().getMethod("isCompleted", Class.forName("dev.ftb.mods.ftbquests.quest.QuestObject")).invoke(team, quest)) {
               done.append(page).append(' ');
            }
         }
         return done.toString().trim();
      } catch (ReflectiveOperationException e) {
         return "TRIAL ERROR " + e;
      }
   }

   private static Object lift(String field) {
      try {
         var f = LiftView.class.getDeclaredField(field);
         f.setAccessible(true);
         return f.get(null);
      } catch (ReflectiveOperationException e) {
         return "?";
      }
   }

   /** The newest line of the chat window that is one of our pings: those are written by this game itself, not sent. */
   private static String lastLine(Minecraft mc) {
      try {
         for (var f : net.minecraft.client.gui.components.ChatComponent.class.getDeclaredFields()) {
            if (f.getName().equals("allMessages")) {
               f.setAccessible(true);
               for (Object line : (List<?>)f.get(mc.gui.getChat())) {
                  Component text = ((net.minecraft.client.GuiMessage)line).content();
                  if (text.toString().contains("mark.solo_leveling.ping.")) {
                     return "ping " + text.getString().replace('\n', ' ');
                  }
               }
            }
         }
      } catch (ReflectiveOperationException e) {
         return "?";
      }
      return "";
   }

   /** Only what this player's own game knows: nothing is read from the server. */
   private static void tell(Minecraft mc) {
      Map<String, String> s = new LinkedHashMap<>();
      s.put("done", "" + (next - 1));
      s.put("in", "" + (mc.level != null && mc.player != null));
      s.put("screen", mc.screen == null ? "" : mc.screen.getClass().getSimpleName());
      if (mc.level != null && mc.player != null) {
         s.put("dim", mc.level.dimension().location().getPath());
         s.put("x", "" + mc.player.getX());
         s.put("y", "" + mc.player.getY());
         s.put("z", "" + mc.player.getZ());
         s.put("sees", "" + mc.level.players().size());
         Net.Prompt p = PartyClient.asked();
         s.put("prompt", p == null ? "0" : "" + p.kind());
         s.put("purpose", p == null ? "" : "" + p.purpose());
         s.put("a", p == null ? "" : "" + p.a());
         s.put("who", p == null ? "" : p.who().replace('\n', '|'));
         s.put("party", "" + PartyClient.state.id());
         s.put("size", "" + PartyClient.state.members().size());
         s.put("checking", "" + ((PartyClient.state.flags() & Net.PartyState.CHECKING) != 0));
         s.put("leader", PartyClient.state.members().stream().filter(m -> m.is(Net.PartyState.LEADER)).map(Net.PartyState.Member::name).collect(Collectors.joining(",")));
         s.put("online", "" + PartyClient.state.members().stream().filter(m -> m.is(Net.PartyState.ONLINE)).count());
         s.put("near", PartyClient.near.isEmpty() ? "0" : "" + PartyClient.near.getFirst().id());
         s.put("floor", mc.screen instanceof SpireScreen menu ? "" + menu.selected : "0");
         s.put("lift", "" + lift("phase"));
         s.put("rider", "" + lift("rider"));
         s.put("raid", "" + com.sololeveling.Raids.state(com.sololeveling.Sys.data(mc.player)));
         s.put("gate", "" + com.sololeveling.Sys.data(mc.player).num("sgate.state"));
         com.sololeveling.PlayerData own = com.sololeveling.Sys.data(mc.player);
         s.put("marks", MarkHud.last.stream().map(d -> d.what() + ":" + d.name() + (d.spot().edge() ? "@edge" : "")).collect(Collectors.joining(";")));
         s.put("bars", MobBars.last.stream().filter(d -> d.alpha() > 0.5F).map(d -> d.entity().getId() + ":" + (d.full() ? "full " : "small ") + Math.round(d.entity().getHealth()) + "/" + Math.round(d.entity().getMaxHealth())).collect(Collectors.joining(";")));
         s.put("kinds", MarkHud.marks().pings().stream().map(m -> "" + m.kind()).collect(Collectors.joining(" ")));
         s.put("minimap", MinimapPing.state());
         s.put("mapdrawn", "" + (System.currentTimeMillis() - MinimapPing.drawnAt < 1000L));
         s.put("log", lastLine(mc));
         // things with words of their own: a Lord's keepsake is one
         s.put("bag", java.util.stream.IntStream.range(0, mc.player.getInventory().getContainerSize()).mapToObj(i -> mc.player.getInventory().getItem(i)).filter(i -> !i.isEmpty()).map(i -> i.getHoverName().getString()).collect(Collectors.joining(";")));
         s.put("health", "" + mc.player.getHealth());
         s.put("page", mc.screen instanceof LoreScreen page ? page.piece.id() : "");
         s.put("text", mc.screen instanceof LoreScreen page ? page.words(2).replace('\n', '|') : "");
         s.put("held.count", "" + mc.player.getMainHandItem().getCount());
         s.put("lilies", "" + net.minecraft.core.BlockPos.betweenClosedStream(mc.player.blockPosition().offset(-8, -4, -8), mc.player.blockPosition().offset(8, 4, 8)).filter(at -> mc.level.getBlockState(at).is(net.minecraft.world.level.block.Blocks.LILY_OF_THE_VALLEY)).count());
         Net.LoreHeld held = LoreHud.held();
         s.put("held", held == null ? "" : held.who() + " " + com.sololeveling.Lore.byNumber(held.piece()).id());
         s.put("letters", LoreHud.LETTERS.keySet().stream().sorted().map(String::valueOf).collect(Collectors.joining(" ")));
         s.put("opened", "" + own.num("lore.opened"));
         s.put("quests", quests());
         s.put("absorb", "" + mc.player.getAbsorptionAmount());
         s.put("path", "" + own.num("mage.path"));
         s.put("hymns", "" + own.num("hymn.on"));
         s.put("unbroken", "" + com.sololeveling.Support.unbrokenLeft(own, mc.level.getGameTime()));
         s.put("slots", java.util.stream.IntStream.range(0, com.sololeveling.Skills.SLOTS).mapToObj(i -> "" + com.sololeveling.Skills.slot(own, i)).collect(Collectors.joining(" ")));
      }
      s.put("chat", String.join(" // ", List.copyOf(CHAT)));
      try {
         Path tmp = BUS.resolve(WHO + ".tmp");
         Files.writeString(tmp, s.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining("\n")));
         Files.move(tmp, BUS.resolve(WHO + ".state"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
      } catch (Exception e) {
         // the director is reading it: again in a moment
      }
   }
}
