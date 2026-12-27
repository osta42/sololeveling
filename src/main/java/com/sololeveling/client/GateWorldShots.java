package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.FloorPlan;
import com.sololeveling.GatePlan;
import com.sololeveling.GateRoll;
import com.sololeveling.GateTrial;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

/**
 * The 48 gates in pictures and fought to the end: gradle --offline runGateWorldsClient -Ponly=b1. All of a gate, or
 * b1-views, b1-purge, b1-hunt, b1-hold, b1-red, b1-strong, b1-limit, b1-plain (a hold with an ordinary hunter of the rank) for a part; several with commas. Saves
 * run/gateworlds-b1/screenshots/gate-*.png, writes a RESULT line for each fight, and quits.
 */
public final class GateWorldShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final List<String> ONLY = Arrays.asList(System.getProperty("sololeveling.gateworlds.only", "").split(","));
   /** A saved world to open instead of a fresh flat one: then an old gate is entered, and one the world makes itself is found and won. */
   private static final String WORLD = System.getProperty("sololeveling.gateworlds.world", "");
   private static final int SETTLE = 160, OPENING = 20 * 120;

   private enum Kind { DO, OPEN, VIEW, FIGHT, GUEST, MAGE, MARKS }

   private record Step(Kind kind, String name, int after, Consumer<ServerPlayer> act, Predicate<ServerPlayer> ready) {
      Step(Kind kind, String name, int after, Consumer<ServerPlayer> act) {
         this(kind, name, after, act, GateTrial::in);
      }
   }

   private final List<Step> steps = new ArrayList<>();
   private boolean started, done;
   private int waited, title, ticks, i, t, last, low;
   private volatile boolean in, over, ending;

   public GateWorldShots() {
      if (ONLY.contains("mage")) {
         // the Mage's spells in the whole pack
         this.steps.add(new Step(Kind.DO, "leave", 40, GateTrial::leave));
         this.steps.add(new Step(Kind.MAGE, "mage", 0, com.sololeveling.MageSim::pack));
      }
      if (!WORLD.isEmpty() && !ONLY.contains("mage") && !ONLY.contains("short")) {
         this.steps.add(new Step(Kind.DO, "revive", 100, GateTrial::revive));
         this.steps.add(new Step(Kind.DO, "leave", 40, GateTrial::leave));
         if (ONLY.contains("marks") || ONLY.contains("marks-only")) {
            this.steps.add(new Step(Kind.DO, "settle", SETTLE, player -> player.serverLevel().setDayTime(6000L)));
            this.steps.add(new Step(Kind.MARKS, "marks", 0, player -> {
            }));
         }
         this.steps.add(new Step(Kind.OPEN, "old-stones", SETTLE, GateTrial::toOld, GateTrial::built));
         this.steps.add(new Step(Kind.OPEN, "old", SETTLE, GateTrial::enter, GateTrial::stands));
         this.steps.add(new Step(Kind.OPEN, "old-further", 60, GateTrial::walk, GateTrial::met));
         this.steps.add(new Step(Kind.DO, "leave", 40, GateTrial::leave));
         this.steps.add(new Step(Kind.OPEN, "new-stones", SETTLE, GateTrial::toNew, GateTrial::built));
         this.steps.add(new Step(Kind.OPEN, "new", SETTLE, GateTrial::enter, GateTrial::stands));
         this.steps.add(new Step(Kind.FIGHT, "new", 0, GateTrial::fight));
         // the other mods' bosses, one after another on a bare hill
         for (GatePlan plan : GatePlan.gates()) {
            if (plan.id.equals("s6")) {
               this.open(plan, "guests", GateRoll.Clear.PURGE, 0, false);
            }
         }
         for (String id : com.sololeveling.GuestTrial.ALL) {
            this.steps.add(new Step(Kind.GUEST, "guest-" + id.substring(id.indexOf(':') + 1), 0, player -> com.sololeveling.GuestTrial.start(player, id)));
         }
      }
      for (GatePlan plan : GatePlan.gates()) {
         List<GateRoll.Clear> clears = GateRoll.clears(plan.rank);
         for (int a = 0; a < 2; a++) {
            if (this.asked(plan, "views")) {
               this.open(plan, "views-" + a, GateRoll.Clear.PURGE, a, false);
               for (FloorPlan.View view : plan.views()) {
                  // the creatures look the same in both arrangements: once is enough
                  if (a == 0 || view.act() < 0) {
                     this.steps.add(new Step(Kind.VIEW, plan.id + "-" + a + "-" + view.name(), view.after(), player -> GateTrial.view(player, plan, view)));
                  }
               }
            }
         }
         this.fight(plan, "purge", clears, GateRoll.Clear.PURGE, 0, false);
         this.fight(plan, "hunt", clears, GateRoll.Clear.HUNT, 1, false);
         this.fight(plan, "hold", clears, GateRoll.Clear.HOLD, 0, false);
         this.fight(plan, "red", clears, GateRoll.Clear.PURGE, 1, true);
         if (clears.contains(GateRoll.Clear.HOLD) && this.asked(plan, "plain") && !ONLY.contains(plan.id)) {
            this.open(plan, "plain", GateRoll.Clear.HOLD, 0, false);
            this.steps.add(new Step(Kind.FIGHT, plan.id + "-plain", 0, player -> GateTrial.plain(player, plan)));
         }
         for (String kind : new String[]{"mage", "magelance"}) {
            if (ONLY.contains(plan.id + "-" + kind)) {
               this.open(plan, kind, GateRoll.Clear.PURGE, 0, false);
               this.steps.add(new Step(Kind.FIGHT, plan.id + "-" + kind, 0, player -> GateTrial.mage(player, kind.equals("magelance"))));
            }
         }
         // how long the Lord lasts: 800 a swing, and as much as the limit of a second lets through
         this.timed(plan, "strong", 0, 800.0F, 7);
         this.timed(plan, "limit", 1, 2000.0F, 5);
      }
      this.steps.add(new Step(Kind.DO, "leave", 40, GateTrial::leave));
   }

   private boolean asked(GatePlan plan, String part) {
      return ONLY.contains(plan.id) || ONLY.contains(plan.id + "-" + part);
   }

   private void open(GatePlan plan, String name, GateRoll.Clear clear, int arrangement, boolean red) {
      this.steps.add(new Step(Kind.DO, "leave", 40, GateTrial::leave));
      this.steps.add(new Step(Kind.OPEN, plan.id + "-" + name, SETTLE, player -> GateTrial.open(player, plan, clear, GateRoll.Twist.NONE, arrangement, red)));
   }

   private void fight(GatePlan plan, String name, List<GateRoll.Clear> clears, GateRoll.Clear clear, int arrangement, boolean red) {
      if (clears.contains(clear) && this.asked(plan, name)) {
         this.open(plan, name, clear, arrangement, red);
         this.steps.add(new Step(Kind.FIGHT, plan.id + "-" + name, 0, GateTrial::fight));
      }
   }

   private void timed(GatePlan plan, String name, int arrangement, float damage, int each) {
      if (this.asked(plan, name)) {
         this.open(plan, name, GateRoll.Clear.PURGE, arrangement, false);
         this.steps.add(new Step(Kind.FIGHT, plan.id + "-" + name, 0, player -> GateTrial.fight(player, damage, each)));
      }
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.started) {
         if (mc.getOverlay() == null && mc.level == null && ++this.title == 60) {
            this.started = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            if (!WORLD.isEmpty()) {
               mc.createWorldOpenFlows().openWorld(WORLD, () -> mc.setScreen(new TitleScreen()));
               return;
            }
            LevelSettings settings = new LevelSettings("sl-gateworlds", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel("sl-gateworlds-" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
               registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
         }
         return;
      }
      if (this.done || mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         // a question before a saved world opens: its first button goes on
         if (!this.done && !WORLD.isEmpty() && ++this.waited % 200 == 0 && mc.level == null && mc.screen != null && mc.getSingleplayerServer() == null) {
            LOG.info(GateTrial.P + "waits at {}", mc.screen.getClass().getSimpleName());
            mc.screen.children().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance)
               .map(net.minecraft.client.gui.components.Button.class::cast).findFirst().ifPresent(net.minecraft.client.gui.components.Button::onPress);
         }
         return;
      }
      if (++this.ticks < 100) {
         mc.options.renderDistance().set(WORLD.isEmpty() ? 16 : 8);
         return;
      }
      if (this.i >= this.steps.size()) {
         this.done = true;
         LOG.info(GateTrial.P + "done");
         mc.stop();
         return;
      }
      Step step = this.steps.get(this.i);
      if (this.t++ == 0) {
         mc.setScreen(null);
         mc.options.hideGui = step.kind != Kind.FIGHT && step.kind != Kind.GUEST;
         this.in = this.over = this.ending = false;
         this.last = 0;
         this.low = Integer.MAX_VALUE;
         this.server(mc, step.act);
         return;
      }
      switch (step.kind) {
         case DO -> {
            if (this.t > step.after) {
               this.next();
            }
         }
         case OPEN -> {
            if (this.last == 0) {
               this.server(mc, player -> this.in = this.in || step.ready.test(player));
               if (this.in) {
                  this.last = this.t;
                  LOG.info(GateTrial.P + "{} stands after {} ticks", step.name, this.t);
               } else if (this.t > (step.name.equals("new-stones") ? OPENING * 3 : OPENING)) {
                  LOG.error(GateTrial.P + "{} did not open", step.name);
                  this.next();
               }
            } else if (this.t > this.last + step.after) {
               mc.setScreen(null);
               this.shoot(mc, step.name + "-in");
               this.next();
            }
         }
         case VIEW -> {
            if (this.t > step.after) {
               this.shoot(mc, step.name);
               this.next();
            }
         }
         case MAGE -> {
            this.server(mc, player -> this.over = com.sololeveling.MageSim.packOver(player));
            if (this.over) {
               this.next();
            }
         }
         case MARKS -> {
            if (MarkPackShots.step(mc, this.t, name -> this.shoot(mc, name))) {
               this.next();
               this.i = ONLY.contains("marks-only") ? this.steps.size() : this.i;
            }
         }
         case GUEST -> {
            this.server(mc, player -> this.over = this.over || com.sololeveling.GuestTrial.step(player));
            if (this.t == 60 || this.t == 200 || this.t == 360) {
               this.shoot(mc, step.name + "-" + this.t);
            }
            if (this.over) {
               this.next();
            }
         }
         case FIGHT -> {
            this.low = this.t > 60 ? Math.min(this.low, mc.getFps()) : this.low;
            this.server(mc, player -> {
               if (!this.over && GateTrial.step(player)) {
                  this.over = true;
               }
               this.ending = GateTrial.ending(player);
            });
            // the ending is what the gate is for: a picture every second and a half of it
            if (this.t % (this.ending ? 30 : 240) == 0) {
               this.shoot(mc, step.name + (this.ending ? "-ending-" : "-") + this.t);
               if (this.ending && mc.player != null) {
                  LOG.info("[solo_leveling gateworlds] {}-ending-{}: the client's hunter at {}, looking {} {}", step.name, this.t, mc.player.position(), mc.player.getYRot(), mc.player.getXRot());
               }
            }
            if (this.over) {
               LOG.info(GateTrial.P + "{} lowest {} fps", step.name, this.low);
               this.next();
            }
         }
      }
   }

   private void server(Minecraft mc, Consumer<ServerPlayer> act) {
      var server = mc.getSingleplayerServer();
      server.execute(() -> {
         try {
            act.accept(server.getPlayerList().getPlayers().getFirst());
         } catch (RuntimeException e) {
            LOG.error(GateTrial.P + "failed at step " + this.i, e);
            this.over = true;
         }
      });
   }

   private void next() {
      this.i++;
      this.t = 0;
   }

   private void shoot(Minecraft mc, String name) {
      LOG.info(GateTrial.P + "{} at {} fps", name, mc.getFps());
      Screenshot.grab(mc.gameDirectory, "gate-" + name + ".png", mc.getMainRenderTarget(), msg -> {
      });
   }
}
