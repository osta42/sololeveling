package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.foes.Captive;
import com.huntercampaign.foes.Foe;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.places.Spots;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Pictures of Ruddock's people, several poses side by side (:campaign:runViewsClient -Pviews=foes): run/views/screenshots/foes-*.png. */
final class FoeShots {
   private static final String WORLD = "campaign-foes";

   /** One of them in a picture: who, doing what, so many ticks after it began, and how sure he is of having seen somebody. */
   private record Figure(String kind, int act, int when, int sure) {
   }

   private record View(String name, float turn, double far, double up, double apart, List<Figure> figures) {
   }

   private static Figure f(String kind, int act, int when) {
      return new Figure(kind, act, when, 0);
   }

   private static List<Figure> all() {
      return List.of(f("toll_sword", Foe.STAND, 5), f("toll_shield", Foe.STAND, 5), f("toll_waiter", Foe.STAND, 5), f("toll_cold", Foe.STAND, 5), f("toll_overseer", Foe.STAND, 5));
   }

   private static final List<View> VIEWS = List.of(
      new View("01-all-front", 15, 5.0, 0.1, 1.7, all()), new View("02-all-back", 195, 5.0, 0.1, 1.7, all()), new View("03-all-side", 100, 5.0, 0.1, 1.7, all()),
      new View("04-faces-a", 8, 1.9, 0.15, 1.0, List.of(f("toll_sword", Foe.STAND, 5), f("toll_waiter", Foe.STAND, 5))),
      new View("05-faces-b", 8, 1.9, 0.15, 1.0, List.of(f("toll_cold", Foe.STAND, 5), f("toll_overseer", Foe.STAND, 5))),
      new View("06-sword", 35, 4.2, 0.1, 2.1, List.of(f("toll_sword", Foe.READY, 5), f("toll_sword", Foe.WIND, 22), f("toll_sword", Foe.STUCK, 6), f("toll_sword", Foe.REEL, 12))),
      new View("07-shield", 30, 4.2, 0.1, 2.0, List.of(f("toll_shield", Foe.READY, 5), f("toll_shield", Foe.BASH_WIND, 13), f("toll_shield", Foe.BASH, 4), f("toll_shield", Foe.RAISE, 12))),
      new View("08-shield-broken", 30, 3.6, 0.0, 2.2, List.of(f("toll_shield", Foe.REEL, 12), f("toll_shield", Foe.DOWN, 20), f("toll_sword", Foe.DOWN, 20))),
      new View("09-waiter", 35, 4.4, 0.1, 2.0, List.of(f("toll_waiter", Foe.READY, 5), f("toll_waiter", Foe.SLIP, 4), f("toll_waiter", Foe.DRAW, 14), f("toll_waiter", Foe.THRUST, 3), f("toll_waiter", Foe.SPENT, 7))),
      new View("10-cold", 20, 4.2, 0.1, 1.9, List.of(f("toll_cold", Foe.STAND, 5), f("toll_cold", Foe.SNEEZE, 17), f("toll_cold", Foe.SNEEZE, 21), f("toll_cold", Foe.SNEEZE, 42))),
      new View("11-cold-fights", 30, 4.2, 0.1, 2.1, List.of(f("toll_cold", Foe.READY, 5), f("toll_cold", Foe.WIND, 22), f("toll_cold", Foe.STUCK, 6), f("toll_cold", Foe.DOWN, 20))),
      new View("12-guards", 25, 4.4, 0.3, 2.0, List.of(new Figure("toll_overseer", Foe.WHISTLE, 10, 0), new Figure("toll_sword", Foe.LOOK, 12, 50), new Figure("toll_waiter", Foe.READY, 5, 100), f("toll_sword", Foe.FLEE, 10))),
      new View("13-out", 40, 3.6, 1.6, 2.4, List.of(f("toll_sword", Foe.OUT, 20), f("toll_waiter", Foe.OUT, 20))),
      new View("14-weigher-front", 20, 5.2, 0.4, 3.4, List.of(f("weigher", Foe.STAND, 5), f("toll_sword", Foe.STAND, 5))), new View("15-weigher-back", 200, 5.2, 0.4, 3.4, List.of(f("weigher", Foe.STAND, 5), f("toll_sword", Foe.STAND, 5))),
      new View("16-weigher-face", 10, 2.6, 1.0, 1.0, List.of(f("weigher", Foe.STAND, 5))),
      new View("17-weigher-a", 40, 7.0, 0.5, 4.4, List.of(f("weigher", Foe.READY, 5), f("weigher", Foe.HEAVE, 24), f("weigher", Foe.SLAM, 5))),
      new View("18-weigher-b", 35, 7.0, 0.5, 4.4, List.of(f("weigher", Foe.SWING, 15), f("weigher", Foe.SWEEP, 5), f("weigher", Foe.LEAN, 25))),
      new View("19-weigher-c", 35, 6.0, 0.5, 4.0, List.of(f("weigher", Foe.REEL, 12), f("weigher", Foe.DOWN, 20))),
      new View("20-people", 15, 4.0, 0.1, 1.3, List.of(new Figure("captive", 0, 0, 0), new Figure("captive", 1, 0, 0), new Figure("captive", 2, 0, 0), new Figure("captive", 3, 0, 0))),
      new View("21-ring", 0, 10.0, 6.0, 0, List.of()));
   private int titled, in, t;
   private boolean begun, done;
   private double x, y, z;
   private final List<Mob> here = new ArrayList<>();

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (this.done) {
         return;
      }
      if (!this.begun) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titled == 60) {
            this.begun = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            this.world(mc);
         }
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || ++this.in < 80) {
         return;
      }
      int i = this.t / 60, phase = this.t++ % 60;
      boolean ring = i >= VIEWS.size() - 1;
      if (ring) {
         i = VIEWS.size() - 1;
         phase = this.t - 1 - i * 60;
      }
      if (ring && phase > 190) {
         this.done = true;
         Campaign.LOG.info("[foes shots] done");
         mc.stop();
         return;
      }
      View view = VIEWS.get(i);
      var server = mc.getSingleplayerServer();
      mc.mouseHandler.releaseMouse();
      int now = phase;
      float pitch = view.name.contains("out") ? 28.0F : ring ? 35.0F : 6.0F;
      if (phase == 0) {
         mc.setScreen(null);
         mc.options.hideGui = true;
         server.execute(() -> this.place(server.getPlayerList().getPlayers().getFirst(), view, ring));
      }
      if (phase > 0 && mc.screen == null) {
         mc.player.setYRot(0.0F);
         mc.player.yRotO = 0.0F;
         mc.player.setXRot(pitch);
         mc.player.xRotO = pitch;
      }
      if (!ring) {
         server.execute(() -> {
            for (int n = 0; n < this.here.size(); n++) {
               Figure figure = view.figures.get(n);
               if (now == 54 - figure.when && this.here.get(n) instanceof Foe foe) {
                  foe.pose(figure.act, figure.sure);
               }
            }
         });
      }
      if (!ring && phase == 55 || ring && phase > 120 && phase % 6 == 0) {
         String name = "foes-" + view.name + (ring ? "-" + phase : "") + ".png";
         Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), said -> Campaign.LOG.info("[foes shots] {}", name));
      }
   }

   private void place(ServerPlayer hunter, View view, boolean ring) {
      ServerLevel level = hunter.serverLevel();
      level.setDayTime(3500);
      level.setWeatherParameters(100000, 0, false, false);
      if (this.y == 0.0) {
         this.x = hunter.getX();
         this.y = hunter.getY();
         this.z = hunter.getZ();
      }
      this.here.forEach(Mob::discard);
      this.here.clear();
      float yaw = 180.0F + view.turn;
      int many = view.figures.size();
      for (int n = 0; n < many; n++) {
         Figure figure = view.figures.get(n);
         // the camera looks south: what stands first is on its left, which is east
         Vec3 at = new Vec3(this.x - (n - (many - 1) / 2.0) * view.apart, this.y, this.z);
         Mob one;
         if (figure.kind.equals("captive")) {
            Captive plain = Foes.CAPTIVE.get().create(level);
            plain.look(figure.act);
            plain.moveTo(at.x, at.y, at.z, yaw, 0.0F);
            level.addFreshEntity(plain);
            one = plain;
         } else {
            one = Foes.make(level, figure.kind, new Spots.Spot(at, yaw));
         }
         one.setNoAi(true);
         one.setYBodyRot(yaw);
         one.setYHeadRot(yaw);
         this.here.add(one);
      }
      if (ring) {
         Mob big = Foes.make(level, "weigher", new Spots.Spot(new Vec3(this.x, this.y, this.z), 180.0F));
         this.here.add(big);
         ((Foe)big).begin(hunter);
      }
      hunter.getAbilities().flying = true;
      hunter.onUpdateAbilities();
      hunter.teleportTo(level, this.x, this.y + view.up, this.z - view.far, Set.of(), 0.0F, 6.0F);
   }

   private void world(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (java.io.IOException e) {
            Campaign.LOG.warn("[foes shots] could not clear the old world", e);
         }
      }
      GameRules rules = new GameRules();
      rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
      rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(1L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
