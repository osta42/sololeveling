package com.huntercampaign.client;

import com.huntercampaign.Steps;
import com.huntercampaign.scenes.Props;
import com.huntercampaign.scenes.Scenes;
import com.huntercampaign.Campaign;
import com.sololeveling.client.Ui;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

/**
 * What scenes show on the screen (docs/campaign/SCENES.md): the small lines under the goal with their boxes, a quiet mark over
 * the place the goal means, black for a cut, and the key that goes on. While a scene is bare nothing else is on the screen.
 */
final class ScenesClient {
   static final KeyMapping SKIP = new KeyMapping("key.hunter_campaign.skip", GLFW.GLFW_KEY_BACKSPACE, "key.categories.hunter_campaign");
   /** What stays on the screen while a scene is bare. */
   private static final Set<String> STAYS = Set.of("talk", "goal", "fell", "scenes", "scene_dark");
   private static Scenes.Hud hud = Scenes.Hud.NONE;
   private static Scenes.Way way = new Scenes.Way(List.of(), List.of());
   /** The step's own goal as it was last sent, kept while a scene says another. */
   private static Steps.Goal own = GoalHud.goal;
   private static final long[] TICKED = new long[32];
   private static int darkIn, darkHold, darkOut;
   private static long darkAt = -1L, skipSeen = -100000L, greeted = -100000L;
   private static final Matrix4f VIEW = new Matrix4f(), PROJECTION = new Matrix4f();
   private static Vec3 camera;

   private ScenesClient() {
   }

   static void init(IEventBus bus) {
      bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
         event.registerEntityRenderer(Props.THING.get(), SceneThingRender::new);
         event.registerEntityRenderer(Props.WAGON.get(), SceneWagonRender::new);
      });
      bus.addListener((RegisterKeyMappingsEvent event) -> event.register(SKIP));
      bus.addListener((RegisterGuiLayersEvent event) -> {
         event.registerAboveAll(Campaign.id("scenes"), ScenesClient::draw);
         event.registerAboveAll(Campaign.id("scene_dark"), ScenesClient::black);
      });
      Scenes.hud = ScenesClient::take;
      Scenes.greet = () -> {
         greeted = Util.getMillis();
         Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, 0.7F, 1.0F));
      };
      Scenes.way = next -> way = next;
      Scenes.dark = next -> {
         darkIn = next.in();
         darkHold = next.hold();
         darkOut = next.out();
         darkAt = Util.getMillis();
      };
      // the constructor that calls this sets the goal's own consumer after us: ours goes round it once the game runs
      NeoForge.EVENT_BUS.addListener(ScenesClient::onTick);
      NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent event) -> {
         if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            VIEW.set(event.getModelViewMatrix());
            PROJECTION.set(event.getProjectionMatrix());
            camera = event.getCamera().getPosition();
         }
      });
      NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Pre event) -> {
         if (hud.bare() && !stays(event.getName())) {
            event.setCanceled(true);
         }
      });
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderHandEvent event) -> {
         if (hud.bare()) {
            event.setCanceled(true);
         }
      });
      NeoForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Pre event) -> {
         if (event.getScreen() instanceof TalkScreen && SKIP.isActiveAndMatches(InputConstants.getKey(event.getKeyCode(), event.getScanCode()))) {
            skip();
            event.setCanceled(true);
         }
      });
      NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
         hud = Scenes.Hud.NONE;
         way = new Scenes.Way(List.of(), List.of());
         darkAt = -1L;
         // the consumers stay as they are
      });
      if (System.getProperty("huntercampaign.views", "").equals("scenesland")) {
         NeoForge.EVENT_BUS.register(new SceneLand());
      }
      if (System.getProperty("huntercampaign.views", "").matches("scenes|all")) {
         NeoForge.EVENT_BUS.register(new SceneShots());
      }
   }

   private static boolean stays(ResourceLocation layer) {
      return layer.getNamespace().equals(Campaign.MODID) && STAYS.contains(layer.getPath());
   }

   private static boolean wrapped, armless;
   private static long carded = -100000L;

   private static void onTick(ClientTickEvent.Post event) {
      if (!wrapped) {
         wrapped = true;
         own = GoalHud.goal;
         Steps.goal = next -> {
            own = next;
            aim();
         };
         var card = Steps.card;
         Steps.card = next -> {
            carded = Util.getMillis();
            card.accept(next);
         };
      }
      if (hud.bare() != armless) { // some mods draw the arm themselves and never ask RenderHandEvent
         armless = hud.bare();
         Minecraft.getInstance().gameRenderer.setRenderHand(!armless);
      }
      while (SKIP.consumeClick()) {
         skip();
      }
   }

   private static void skip() {
      if (hud.skip()) {
         PacketDistributor.sendToServer(new Scenes.Skip());
         skipSeen = Util.getMillis() - 5000L;
      }
   }

   private static void take(Scenes.Hud next) {
      if (next.skip() && !hud.skip()) {
         skipSeen = Util.getMillis();
      }
      for (int i = 0; i < 32; i++) {
         boolean is = (next.ticked() & 1 << i) != 0, was = (hud.ticked() & 1 << i) != 0;
         if (is != was) {
            TICKED[i] = is ? Util.getMillis() : 0L;
         }
      }
      hud = next;
      aim();
   }

   /** The goal line: what the scene wants now, or the step's own. */
   private static void aim() {
      String goal = hud.bare() ? "" : hud.aim().isEmpty() ? own.goal() : hud.aim();
      if (!goal.equals(GoalHud.goal.goal()) || GoalHud.goal.journal() != own.journal()) {
         GoalHud.take(new Steps.Goal(own.chapter(), goal, hud.bare() ? "" : own.lasting(), own.journal(), true));
      }
   }

   // ---------------------------------------------------------------- drawing

   private static void draw(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen() || mc.screen instanceof JournalScreen) {
         return;
      }
      if (!hud.bare()) {
         lines(g, mc.font);
         if (mc.screen == null || mc.screen instanceof ChatScreen) {
            marks(g, mc, delta.getGameTimeDeltaPartialTick(true));
         }
      }
      hint(g, mc);
      greeting(g, mc);
   }

   /** Under the goal, in its column: a box and a few words for each part of it, then what runs beside the road, dimmer. */
   private static void lines(GuiGraphics g, Font font) {
      int x = 10, y = g.guiHeight() / 3 + font.split(Component.literal(GoalHud.goal.goal()), 130).size() * 10 + (GoalHud.goal.lasting().isEmpty() ? 0 : 11) + 8;
      long now = Util.getMillis();
      for (int i = 0; i < hud.lines().size(); i++) {
         boolean done = (hud.ticked() & 1 << i) != 0;
         float fresh = done ? Math.clamp(1.0F - (now - TICKED[i]) / 1600.0F, 0.0F, 1.0F) : 0.0F;
         List<FormattedCharSequence> rows = font.split(Component.literal(hud.lines().get(i)), 126);
         int wide = rows.stream().mapToInt(font::width).max().orElse(0);
         g.fill(x - 5, y - 2, x + 13 + wide, y + rows.size() * 10, Ui.alpha(0xFF030A16, 100));
         int edge = done ? Ui.GOLD : Ui.alpha(Ui.CYAN, 190);
         g.renderOutline(x - 1, y, 8, 8, edge);
         if (done) {
            g.fill(x + 1, y + 2, x + 5, y + 6, Ui.GOLD);
            if (fresh > 0.0F) {
               int out = Math.round((1.0F - fresh) * 6.0F);
               g.renderOutline(x - 1 - out, y - out, 8 + 2 * out, 8 + 2 * out, Ui.alpha(Ui.GOLD, (int)(220 * fresh)));
            }
         }
         for (FormattedCharSequence row : rows) {
            g.drawString(font, row, x + 11, y, done ? Ui.FAINT : Ui.TEXT, true);
            y += 10;
         }
         y += 3;
      }
      if (!way.sides().isEmpty()) {
         y += 4;
         for (String side : way.sides()) {
            diamond(g, x + 2.5F, y + 4.0F, 2.5F, Ui.alpha(Ui.GOLD, 170));
            g.drawString(font, side, x + 9, y, Ui.alpha(Ui.DIM, 200), true);
            y += 11;
         }
      }
   }

   private static void diamond(GuiGraphics g, float x, float y, float r, int color) {
      g.pose().pushPose();
      g.pose().translate(x, y, 0.0F);
      g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(45.0F));
      g.pose().scale(r / 4.0F, r / 4.0F, 1.0F);
      g.fill(-3, -3, 3, 3, color);
      g.pose().popPose();
   }

   private static void marks(GuiGraphics g, Minecraft mc, float partial) {
      if (camera == null) {
         return;
      }
      int w = g.guiWidth(), h = g.guiHeight();
      for (Scenes.Mark mark : way.marks()) {
         Entity on = mark.on() < 0 ? null : mc.level.getEntity(mark.on());
         Vec3 at = on != null ? on.getPosition(partial).add(0.0, on.getBbHeight() + 0.65, 0.0) : new Vec3(mark.x(), mark.y(), mark.z());
         boolean side = mark.kind() == Scenes.Mark.SIDE;
         double far = at.distanceTo(mc.player.getPosition(partial));
         if (side && far > 220.0) {
            continue;
         }
         // quiet: it steps back when one is there, and it is never large
         float alpha = Math.clamp((float)(far - 2.0) / 4.0F, 0.0F, 1.0F) * (side ? 0.75F : 0.95F);
         if (on != null) {
            alpha = side ? 0.8F : 0.95F;
         }
         if (alpha < 0.05F) {
            continue;
         }
         int color = side ? Ui.GOLD : Ui.CYAN;
         Vector4f v = PROJECTION.transform(VIEW.transform(new Vector4f((float)(at.x - camera.x), (float)(at.y - camera.y), (float)(at.z - camera.z), 1.0F)));
         boolean front = v.w > 0.05F;
         float sx = (v.x / Math.abs(v.w) * 0.5F + 0.5F) * w, sy = (0.5F - v.y / Math.abs(v.w) * 0.5F) * h;
         boolean inside = front && sx > 14 && sx < w - 14 && sy > 14 && sy < h - 40;
         if (!inside) {
            if (side) {
               continue; // only the goal calls from the edge
            }
            float dx = front ? sx - w / 2.0F : w / 2.0F - sx, dy = front ? sy - h / 2.0F : Math.abs(sy - h / 2.0F) + 1.0F;
            if (!front) {
               dx = (v.x < 0 ? -1 : 1) * Math.max(Math.abs(dx), 1.0F);
            }
            float scale = Math.min((w / 2.0F - 16.0F) / Math.max(1.0E-3F, Math.abs(dx)), (h / 2.0F - 44.0F) / Math.max(1.0E-3F, Math.abs(dy)));
            sx = w / 2.0F + dx * scale;
            sy = h / 2.0F + dy * scale;
         }
         float beat = 0.5F + 0.5F * Mth.sin((Util.getMillis() % 2400L) / 2400.0F * Mth.TWO_PI);
         float r = side ? 3.2F : 4.2F;
         diamond(g, sx, sy, r + 2.2F + beat * 1.2F, Ui.alpha(color, (int)(60 * alpha)));
         diamond(g, sx, sy, r + 1.0F, Ui.alpha(0xFF030A16, (int)(190 * alpha)));
         diamond(g, sx, sy, r, Ui.alpha(color, (int)(235 * alpha)));
         if (!side) {
            diamond(g, sx, sy, r * 0.4F, Ui.alpha(0xFFFFFFFF, (int)(220 * alpha)));
         }
         if (inside && far > 9.0 && on == null) {
            String blocks = Math.round(far) + " m";
            g.pose().pushPose();
            g.pose().translate(sx, sy + r + 5.0F, 0.0F);
            g.pose().scale(0.75F, 0.75F, 1.0F);
            g.drawString(mc.font, blocks, -mc.font.width(blocks) / 2, 0, Ui.alpha(Ui.TEXT, (int)(200 * alpha)), true);
            g.pose().popPose();
         }
      }
   }

   /** The first window there ever was: it opens from a line, and writes itself. */
   private static void greeting(GuiGraphics g, Minecraft mc) {
      long since = Util.getMillis() - greeted;
      if (since > 6500L) {
         return;
      }
      float open = Math.clamp(since / 420.0F, 0.0F, 1.0F), shut = Math.clamp((6500L - since) / 300.0F, 0.0F, 1.0F);
      open = Math.min(1.0F - (1.0F - open) * (1.0F - open), shut);
      int wide = 216, tall = Math.max(2, Math.round(78 * open)), x = (g.guiWidth() - wide) / 2, mid = g.guiHeight() / 3;
      Ui.panel(g, x, mid - tall / 2, wide, tall);
      if (open < 1.0F) {
         return;
      }
      String[] rows = {"Welcome, hunter.", "Level 1  -  Rank E", "Nobody else can see this window."};
      int y = mid - 30;
      Ui.textScaled(g, mc.font, Component.literal("SYSTEM"), g.guiWidth() / 2.0F, y, 1.0F, Ui.CYAN);
      Ui.divider(g, x + 14, x + wide - 14, y + 13);
      int letters = (int)((since - 420L) * 32L / 1000L);
      y += 20;
      for (int i = 0; i < rows.length && letters > 0; i++) {
         String part = rows[i].substring(0, Math.min(letters, rows[i].length()));
         letters -= rows[i].length() + 8;
         g.drawString(mc.font, part, g.guiWidth() / 2 - mc.font.width(rows[i]) / 2, y, i == 0 ? Ui.GOLD : i == 1 ? Ui.TEXT : Ui.DIM, false);
         y += 13;
      }
   }

   /** Which key goes on: small, low on the right, for a few seconds whenever it can be used anew. */
   private static void hint(GuiGraphics g, Minecraft mc) {
      long since = Util.getMillis() - skipSeen;
      if (!hud.skip() || !hud.bare() || since > 9000L || since < 2500L) {
         return;
      }
      int alpha = (int)(150 * Math.clamp(Math.min((since - 2500L) / 600.0F, (9000L - since) / 900.0F), 0.0F, 1.0F));
      if (alpha > 8) {
         Component text = Component.literal(SKIP.getTranslatedKeyMessage().getString() + ": go on");
         g.drawString(mc.font, text, g.guiWidth() - mc.font.width(text) - 10, g.guiHeight() - 16, Ui.alpha(Ui.TEXT, alpha), true);
      }
   }

   /** How black it is now, 0 to 1. */
   private static float dark() {
      if (darkAt < 0L) {
         return 0.0F;
      }
      float ticks = (Util.getMillis() - darkAt) / 50.0F;
      if (ticks < darkIn) {
         return ticks / darkIn;
      }
      ticks -= darkIn + darkHold;
      if (ticks <= 0.0F) {
         return 1.0F;
      }
      if (ticks >= darkOut) {
         darkAt = -1L;
         return 0.0F;
      }
      float left = 1.0F - ticks / darkOut;
      return left * left * (3.0F - 2.0F * left);
   }

   private static void black(GuiGraphics g, DeltaTracker delta) {
      int alpha = (int)(255 * dark());
      if (alpha > 2) {
         g.pose().pushPose();
         GoalHud.above(g, 50.0F);
         g.fill(0, 0, g.guiWidth(), g.guiHeight(), alpha << 24);
         g.pose().popPose();
      }
   }

   /** Since the last card came, for pictures. */
   static long sinceCard() {
      return Util.getMillis() - carded;
   }

   /** The mark stands over somebody: the last picture of chapter 1. */
   static boolean greets() {
      return !way.marks().isEmpty() && way.marks().getFirst().on() >= 0 && way.marks().getFirst().kind() == Scenes.Mark.GOAL;
   }

   static Scenes.Hud hud() {
      return hud;
   }
}
