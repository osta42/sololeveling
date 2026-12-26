package com.sololeveling.client;

import com.sololeveling.CapTrial;
import com.sololeveling.Skills;
import com.sololeveling.SupportPack;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** TRIAL ONLY: the screen's half of {@link SupportPack}. Opens the copied old world, plays the steps, takes the pictures, quits. */
@EventBusSubscriber(modid = "solo_leveling", value = Dist.CLIENT)
public final class SupportPackClient {
   private static final String WORLD = "sl-support-old";
   private static final double SPOT = 20000.5;

   private record Step(String name, Consumer<ServerPlayer> begin, IntConsumer play, int length, int[] shots, Consumer<ServerPlayer> end) {
   }

   private static final List<Step> STEPS = new ArrayList<>();
   private static int title, wait, at, t, stuck;
   private static boolean opened, over, fight;
   private static volatile boolean won;

   private SupportPackClient() {
   }

   private static void add(String name, Consumer<ServerPlayer> begin, IntConsumer play, int length, int[] shots, Consumer<ServerPlayer> end) {
      STEPS.add(new Step(name, begin, play, length, shots, end));
   }

   private static void home(ServerPlayer p) {
      p.setGameMode(GameType.SURVIVAL);
      p.server.overworld().setDayTime(6000);
      p.server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, p.server);
      p.server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
      p.teleportTo(p.server.overworld(), SPOT, -60.0, 0.5, java.util.Set.of(), 0.0F, 6.0F);
   }

   private static void steps() {
      Minecraft mc = Minecraft.getInstance();
      if (System.getProperty("sololeveling.supportpack.part", "main").equals("caps")) {
         caps();
         return;
      }
      add("old", SupportPack::old, null, 20, new int[0], null);
      for (int path : new int[] {1, 0}) {
         add("path-" + path, SupportPackClient::home, i -> {
            if (i == 5) {
               mc.setScreen(new StatusScreen(StatusScreen.Page.JOB));
            }
            if (i == 30 && mc.screen != null) {
               double x = mc.getWindow().getGuiScaledWidth() / 2.0 + (path == 1 ? 74.0 : -74.0), y = mc.getWindow().getGuiScaledHeight() / 2.0 + 40.0;
               mc.screen.mouseClicked(x, y, 0);
            }
            if (i == 60) {
               mc.setScreen(null);
            }
         }, 70, new int[] {25, 50}, p -> SupportPack.walks(p, path));
      }
      int[][] shots = {{3, 9}, {3, 9, 30}, {3, 14}, {3, 9}, {3, 9}, {4, 12, 40}};
      Skills.Skill[] skills = {Skills.Skill.MENDING_LIGHT, Skills.Skill.WARDING_SHELL, Skills.Skill.BATTLE_HYMN, Skills.Skill.CLEAR_WATERS, Skills.Skill.AUREOLE,
         Skills.Skill.NONE_SHALL_FALL};
      for (int k = 0; k < skills.length; k++) {
         Skills.Skill skill = skills[k];
         int[] when = shots[k].clone();
         for (int j = 0; j < when.length; j++) {
            when[j] += 60;
         }
         add(skill.name().toLowerCase(), p -> {
            home(p);
            SupportPack.scene(p);
         }, i -> {
            if (i == 60) {
               server(p -> SupportPack.cast(p, skill));
            }
         }, when[when.length - 1] + 8, when, p -> SupportPack.seen(p, skill));
      }
      add("shell", p -> {
         home(p);
         SupportPack.shellScene(p);
      }, i -> {
         mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
         if (i == 60) {
            server(SupportPack::strikeHost);
         }
         if (i == 70) {
            server(SupportPack::many);
         }
      }, 80, new int[] {62, 65}, null);
      spell("support heal", 1, "paladins:heal", 0, false);
      spell("attacker heal", 0, "paladins:heal", 0, false);
      spell("support heal, holy rune", 1, "paladins:heal", 1, false);
      spell("support heal, five holy runes", 1, "paladins:heal", 2, false);
      spell("attacker dart", 0, "sgexpansion:static_dart", 0, true);
      spell("support dart", 1, "sgexpansion:static_dart", 0, true);
      add("compare", p -> SupportPack.compare(), null, 5, new int[0], null);
      add("boss-go", p -> {
         home(p);
         SupportPack.bossScene(p);
      }, null, 240, new int[0], null);
      add("boss", SupportPack::bossFriend, null, 0, new int[0], null);
      add("away", SupportPack::leave, null, 60, new int[0], null);
      add("kit", p -> {
         home(p);
         SupportPack.kit(p);
      }, i -> {
         if (i == 10) {
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
         }
         if (i == 32) {
            mc.setScreen(null);
            server(SupportPack::lay);
         }
         if (i >= 45 && i < 95 && (i - 45) % 10 < 5) {
            mc.player.getInventory().selected = 1 + (i - 45) / 10;
            if ((i - 45) % 10 == 4) {
               mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            }
         }
         if (i == 100) {
            mc.player.getInventory().selected = 0;
         }
         if (i == 135) {
            server(SupportPack::read);
         }
         int slot = (i - 160) / 70, into = (i - 160) % 70;
         if (i >= 160 && slot < 5) {
            if (into == 0) {
               server(SupportPack::press);
            }
            press(slot, into >= 5 && into < 45);
            server(SupportPack::lowest);
            if (into == 60) {
               server(p -> SupportPack.pressed(p, slot));
            }
         }
      }, 512, new int[] {28, 140, 185, 255, 325}, null);
      if (System.getProperty("sololeveling.supportpack.part", "main").equals("rest")) {
         STEPS.removeIf(s -> !s.name.equals("kit"));
         for (String boss : new String[] {"legendary_monsters:posessed_paladin", "legendary_monsters:cloud_golem", "legendary_monsters:the_obliterator", "cataclysm:the_leviathan"}) {
            add("cap-turns-" + boss.replaceAll("[^a-z0-9]", "_"), p -> {
               home(p);
               SupportPack.turns(p, boss);
            }, null, 0, new int[0], null);
            add("away", SupportPack::leave, null, 20, new int[0], null);
         }
         add("go", p -> {
            home(p);
            p.teleportTo(p.server.overworld(), SPOT + 200.0, -60.0, 0.5, java.util.Set.of(), 0.0F, 6.0F);
            CapTrial.go(p, 0);
         }, null, 60, new int[0], null);
         add("cap-solo-maledictus", p -> CapTrial.begin(p, "cataclysm:maledictus", false), null, 0, new int[0], null);
      }
      if (System.getProperty("sololeveling.supportpack.part", "main").equals("all")) {
         caps();
      }
   }

   /** The limit on the bosses: who it holds, then whole fights. */
   private static void caps() {
      add("who", p -> {
         home(p);
         SupportPack.caps(p);
      }, null, 10, new int[0], null);
      for (boolean burst : new boolean[] {true, false}) {
         for (String boss : new String[] {"floor 10", "floor 20", "cataclysm:maledictus", "legendary_monsters:posessed_paladin", "legendary_monsters:cloud_golem",
            "legendary_monsters:the_obliterator", "cataclysm:scylla", "cataclysm:the_leviathan"}) {
            int floor = boss.startsWith("floor") ? Integer.parseInt(boss.substring(6)) : 0;
            if (!burst && floor == 0 && !boss.contains("maledictus")) {
               continue;
            }
            add("go", p -> {
               home(p);
               CapTrial.go(p, floor);
            }, null, floor > 0 ? 240 : 40, new int[0], null);
            add("cap-" + (burst ? "burst-" : "solo-") + boss.replaceAll("[^a-z0-9]", "_"), p -> CapTrial.begin(p, boss, burst), null, 0, new int[0], null);
            add("away", SupportPack::leave, null, 40, new int[0], null);
         }
      }
   }

   private static void spell(String name, int path, String id, int runes, boolean attack) {
      add(name.replace(", ", "-").replace(' ', '-'), p -> {
         home(p);
         SupportPack.spellScene(p, path, id, runes, attack);
      }, i -> key(i >= 60 && i < 100), 130, new int[] {80, 98}, p -> SupportPack.got(p, name, attack));
   }

   private static void key(boolean down) {
      press(0, down);
   }

   private static void press(int slot, boolean down) {
      try {
         Method m = MageShots.class.getDeclaredMethod("key", int.class, boolean.class);
         m.setAccessible(true);
         m.invoke(null, slot, down);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   /** On the server, now: the screen waits for it. */
   private static void server(Consumer<ServerPlayer> what) {
      var server = Minecraft.getInstance().getSingleplayerServer();
      server.submit(() -> {
         try {
            what.accept(server.getPlayerList().getPlayers().getFirst());
         } catch (RuntimeException e) {
            SupportPack.check(false, "%s broke off: %s", at < STEPS.size() ? STEPS.get(at).name : "the end", e);
            com.mojang.logging.LogUtils.getLogger().error(SupportPack.P + "broke off", e);
            won = true;
         }
      }).join();
   }

   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, "support-" + name + ".png", mc.getMainRenderTarget(), msg -> {
      });
   }

   private static void quit(Minecraft mc) {
      over = true;
      SupportPack.result();
      mc.stop();
   }

   @SubscribeEvent
   public static void onTick(ClientTickEvent.Pre event) {
      if (!SupportPack.ON || over) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (!opened) {
         if (mc.getOverlay() == null && mc.level == null && ++title == 60) {
            opened = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            try {
               SupportPack.remember(Path.of(mc.gameDirectory.getPath(), "saves", WORLD));
            } catch (java.io.IOException e) {
               SupportPack.check(false, "the old save cannot be read: %s", e);
               quit(mc);
               return;
            }
            steps();
            mc.createWorldOpenFlows().openWorld(WORLD, () -> mc.setScreen(new TitleScreen()));
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         if (++stuck % 200 == 0) {
            SupportPack.log("waits at %s", mc.screen == null ? "no screen" : mc.screen.getClass().getSimpleName());
            // a question before the world opens: its first button goes on
            if (mc.level == null && mc.screen != null && mc.getSingleplayerServer() == null) {
               mc.screen.children().stream().filter(Button.class::isInstance).map(Button.class::cast).findFirst().ifPresent(Button::onPress);
            }
         }
         if (stuck > 20 * 420) {
            SupportPack.check(false, "the world did not open");
            quit(mc);
         }
         return;
      }
      if (++wait < 200) {
         mc.options.renderDistance().set(8);
         mc.options.guiScale().set(3);
         return;
      }
      if (at >= STEPS.size()) {
         quit(mc);
         return;
      }
      Step step = STEPS.get(at);
      if (mc.player.isDeadOrDying()) {
         SupportPack.check(false, "the player died in %s", step.name);
         quit(mc);
         return;
      }
      if (t == 0) {
         mc.setScreen(null);
         mc.gui.getChat().clearMessages(true);
         mc.getToasts().clear();
         mc.options.setCameraType(CameraType.FIRST_PERSON);
         mc.resizeDisplay();
         won = false;
         fight = step.name.equals("boss") || step.name.startsWith("cap-");
         SupportPack.log("---- %s", step.name);
         server(step.begin);
      }
      t++;
      if (fight) {
         boolean cap = step.name.startsWith("cap-");
         Vec3 to = (cap ? CapTrial.aim() : SupportPack.aim()).subtract(mc.player.getEyePosition());
         mc.player.setYRot((float)Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0F);
         mc.player.setXRot((float)-Math.toDegrees(Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z))));
         boolean turns = step.name.startsWith("cap-turns");
         server(p -> won = won || (turns ? CapTrial.turns(p) : cap ? CapTrial.step(p) : SupportPack.fight(p)));
         key(!cap && SupportPack.heal);
         if (t % 160 == 0) {
            shoot(mc, String.format("%s-%02d", step.name, t / 160));
         }
         if (won) {
            key(false);
            at++;
            t = 0;
         }
         return;
      }
      if (step.play != null) {
         step.play.accept(t);
      }
      for (int i = 0; i < step.shots.length; i++) {
         if (step.shots[i] == t) {
            shoot(mc, step.name + "-" + (i + 1));
         }
      }
      if (t > step.length) {
         key(false);
         if (step.end != null) {
            server(step.end);
         }
         at++;
         t = 0;
      }
   }
}
