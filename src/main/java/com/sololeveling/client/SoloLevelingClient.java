package com.sololeveling.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.sololeveling.Net;
import com.sololeveling.SoloLeveling;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;

/** Client entry point: the status key (K), the HUD layer and the System message handler. */
@Mod(value = SoloLeveling.MODID, dist = Dist.CLIENT)
public class SoloLevelingClient {
   public static final String CATEGORY = "key.category.solo_leveling.system";
   public static final KeyMapping STATUS = new KeyMapping(
      "key.solo_leveling.status", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_K, CATEGORY
   );

   // Defaults stay off V, B and G: Punchy and Punchy Moves use those for the camera and the weapon inspect.
   public static final KeyMapping[] SKILLS = {skillKey(1, InputConstants.KEY_Z), skillKey(2, InputConstants.KEY_X), skillKey(3, InputConstants.KEY_C),
      skillKey(4, InputConstants.KEY_GRAVE)};

   /** Swaps the four skill keys to the other set of four. Default: the mouse side button next to Parry's. The letters near
    * the left hand are all taken in the pack, and Caps Lock would leave chat typing in capitals after a swap. */
   public static final KeyMapping SKILL_SET = new KeyMapping(
      "key.solo_leveling.skill_set", KeyConflictContext.IN_GAME, InputConstants.Type.MOUSE, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_5, CATEGORY
   );

   private static KeyMapping skillKey(int number, int key) {
      return new KeyMapping("key.solo_leveling.skill_" + number, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, key, CATEGORY);
   }

   // The two answers to a System question (a ready check, a party summon).
   public static final KeyMapping BOARD = new KeyMapping("key.solo_leveling.board", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_H, CATEGORY);
   public static final KeyMapping ACCEPT = new KeyMapping("key.solo_leveling.accept", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_Y, CATEGORY);
   public static final KeyMapping DECLINE = new KeyMapping("key.solo_leveling.decline", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_N, CATEGORY);

   /** Party ping. Every letter is taken in the pack; Insert is used by nothing (docs/KEYS.md). */
   public static final KeyMapping PING = new KeyMapping("key.solo_leveling.ping", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_INSERT, CATEGORY);

   public static final KeyMapping DODGE = new KeyMapping("key.solo_leveling.dodge", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_LALT, CATEGORY);
   public static final KeyMapping PARRY = new KeyMapping("key.solo_leveling.parry", KeyConflictContext.IN_GAME, InputConstants.Type.MOUSE, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_4, CATEGORY);

   /** Which way to dodge, in degrees clockwise from the facing: where the movement keys point, or backwards. */
   static int dodgeAngle(boolean forward, boolean back, boolean left, boolean right) {
      int f = (forward ? 1 : 0) - (back ? 1 : 0);
      int r = (right ? 1 : 0) - (left ? 1 : 0);
      if (f == 0 && r == 0) {
         return 180;
      }
      return Math.floorMod((int)Math.round(Math.toDegrees(Math.atan2(r, f))), 360);
   }

   private static boolean jumpWas;
   private static boolean sneakWas;
   private static boolean groundWas = true;

   /**
    * Jump pressed again in mid-air is an air step; sneak pressed in mid-air is a plunge. The server checks both again.
    * The jump that leaves the ground is not an air step, and neither is anything a flier or a glider presses.
    */
   private static void airMoves(Minecraft mc) {
      boolean jump = mc.options.keyJump.isDown();
      boolean sneak = mc.options.keyShift.isDown();
      var player = mc.player;
      if (player != null && mc.screen == null) {
         boolean free = !player.onGround() && !groundWas && !player.getAbilities().mayfly && !player.isFallFlying() && !player.isInWater() && !player.onClimbable()
            && !player.isPassenger() && !player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).canElytraFly(player);
         if (free && jump && !jumpWas) {
            boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown() || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
            int angle = moving ? dodgeAngle(mc.options.keyUp.isDown(), mc.options.keyDown.isDown(), mc.options.keyLeft.isDown(), mc.options.keyRight.isDown()) : 360;
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new Net.Action(com.sololeveling.Actions.AIR_STEP, angle, 0));
         }
         if (free && sneak && !sneakWas) {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new Net.Action(com.sololeveling.Actions.PLUNGE, 0, 0));
         }
         groundWas = player.onGround();
      }
      jumpWas = jump;
      sneakWas = sneak;
   }

   /** Keys that only ask the server for something. */
   private static void actionKey(Minecraft mc, KeyMapping key, int op) {
      while (key.consumeClick()) {
         if (mc.player != null && mc.screen == null) {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new Net.Action(op, 0, 0));
         }
      }
   }

   public SoloLevelingClient(IEventBus modBus, net.neoforged.fml.ModContainer container) {
      container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, MarkSettings.SPEC, "solo_leveling-marks.toml");
      container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, Reading.SPEC, "solo_leveling-reading.toml");
      Net.clientLorePage = LoreHud::onPage;
      Net.clientLoreNote = LoreHud::onNote;
      Net.clientLoreHeld = LoreHud::onHeld;
      Net.clientLoreLetter = LoreHud::onLetter;
      modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
         event.register(STATUS);
         event.register(BOARD);
         event.register(ACCEPT);
         event.register(DECLINE);
         event.register(DODGE);
         event.register(PARRY);
         event.register(PING);
         for (KeyMapping key : SKILLS) {
            event.register(key);
         }
         event.register(SKILL_SET);
      });
      modBus.addListener(RegisterGuiLayersEvent.class,
         event -> event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "system"), SystemHud::render));
      modBus.addListener(RegisterGuiLayersEvent.class, Vitals::register);
      // under everything else on the HUD
      modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerBelowAll(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "marks"), MarkHud::render));
      // drawn after the party's marks, whose places it keeps free, and still under everything else
      modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "marks"),
         ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "enemy_bars"), MobBars::render));
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderLevelStageEvent.class, MarkHud::onStage);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderNameTagEvent.class, MarkHud::onNameTag);
      // before the level plates, which give way to it
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderNameTagEvent.class, MobBars::onNameTag);
      NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
         MarkHud.tick(Minecraft.getInstance());
         MobBars.tick(Minecraft.getInstance());
         MinimapPing.tick();
      });
      Net.clientMarks = MarkHud::onMarks;
      modBus.addListener(net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent.class, SystemParticle::register);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderNameTagEvent.class, Nameplates::render);
      Net.client = SystemHud::onMessage;
      Net.clientPrompt = PartyClient::onPrompt;
      Net.clientParty = PartyClient::onState;
      Net.clientPets = PartyClient::onPets;
      Net.clientBosses = BossLadder::onList;
      Net.clientCampMap = CampHud::onMap;
      Net.clientMark = RaidMarks::onMark;
      Net.clientHit = CombatFx::onHit;
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Init.Post.class, WindowFx::onInit);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Closing.class, WindowFx::onClosing);
      NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, false, net.neoforged.neoforge.client.event.ScreenEvent.Render.Pre.class, WindowFx::onRenderPre);
      NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, false, net.neoforged.neoforge.client.event.ScreenEvent.Render.Post.class, WindowFx::onRenderPost);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderLevelStageEvent.class, CombatFx::render);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles.class, CombatFx::onCamera);
      NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> CombatFx.tick(Minecraft.getInstance()));
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Opening.class, CampHud::onOpening);
      Net.clientLift = LiftView::ride;
      Net.clientToll = BellSound::toll;
      modBus.addListener(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers.class, DeepRender::register);
      modBus.addListener(net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent.class, event -> event.register(DeepMood.ID, new DeepMood()));
      NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> DeepMood.tick(Minecraft.getInstance()));
      NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> FarSight.tick(Minecraft.getInstance()));
      NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, event -> PackKeys.tick(Minecraft.getInstance().options));
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor.class, DeepMood::onFogColour);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ViewportEvent.RenderFog.class, DeepMood::onFog);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderLevelStageEvent.class, LiftView::render);
      Net.clientMenu = menu -> {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && (mc.screen == null || mc.screen instanceof SpireScreen)) {
            mc.setScreen(new SpireScreen(menu));
         } else if (mc.player != null && !menu.mates().isEmpty()) {
            // whatever is on screen stays: the server says it in chat instead
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new Net.Action(com.sololeveling.Actions.SPIRE_BUSY, 0, 0));
         }
      };
      Net.clientLook = look -> {
         Minecraft mc = Minecraft.getInstance();
         if (mc.screen instanceof SpireScreen screen) {
            if (look.floor() <= 0) {
               mc.setScreen(null);
            } else {
               screen.follow(look.floor());
            }
         }
      };
      NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
         Minecraft mc = Minecraft.getInstance();
         while (STATUS.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
               mc.setScreen(new StatusScreen());
            }
         }
         while (BOARD.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
               mc.setScreen(StatusScreen.board());
            }
         }
         airMoves(mc);
         SkillHands.tick(mc);
         while (ACCEPT.consumeClick()) {
            if (!PartyClient.answer(true)) {
               LoreHud.look();
            }
         }
         while (DECLINE.consumeClick()) {
            PartyClient.answer(false);
         }
         while (PING.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
               net.neoforged.neoforge.network.PacketDistributor.sendToServer(new Net.Action(com.sololeveling.Actions.PING, Float.floatToIntBits(mc.player.getYRot()), Float.floatToIntBits(mc.player.getXRot())));
            }
         }
         actionKey(mc, PARRY, com.sololeveling.Actions.PARRY);
         while (DODGE.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
               int angle = dodgeAngle(mc.options.keyUp.isDown(), mc.options.keyDown.isDown(), mc.options.keyLeft.isDown(), mc.options.keyRight.isDown());
               net.neoforged.neoforge.network.PacketDistributor.sendToServer(new Net.Action(com.sololeveling.Actions.DODGE, angle, 0));
            }
         }
         while (SKILL_SET.consumeClick()) {
            if (mc.player != null && mc.level != null && mc.screen == null) {
               SkillBar.swap(mc);
            }
         }
         for (int i = 0; i < SKILLS.length; i++) {
            while (SKILLS[i].consumeClick()) {
               if (mc.player != null && mc.level != null && mc.screen == null) {
                  SkillBar.press(mc, i);
               }
            }
         }
      });
      // messages from one world must not play in the next
      // every boss bar in the System's look, claimed before the boss mods draw their own
      NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress.class,
         BossBars::onBar);
      // pop-ups in the System's look: advancements as System boxes, recipe and tutorial pop-ups hidden
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ToastAddEvent.class, SystemToasts::onAdd);
      // container titles print light while a container screen draws (SystemRecolour)
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Render.Pre.class,
         e -> SystemRecolour.inContainer = e.getScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>
            || e.getScreen() instanceof net.minecraft.client.gui.screens.advancements.AdvancementsScreen
            || e.getScreen().getClass().getName().startsWith("net.puffish."));
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post.class, e -> SystemRecolour.inContainer = false);
      // the title and loading screens in the System's look
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.ScreenEvent.Opening.class, SystemTitleScreen::onOpening);
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre.class,
         event -> SystemLoadingOverlay.swap(net.minecraft.client.Minecraft.getInstance()));
      NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> {
         SystemHud.clear();
         PartyClient.clear();
         MarkHud.clear();
         MobBars.clear();
         LoreHud.clear();
         RecordsPage.clear();
         CampHud.clear();
         BossBars.clear();
         LiftView.clear();
      });
      if (Boolean.getBoolean("sololeveling.deepshots")) {
         NeoForge.EVENT_BUS.register(new DeepShots());
      }
      if (Boolean.getBoolean("sololeveling.spireshots")) {
         NeoForge.EVENT_BUS.register(new SpireShots());
      }
      if (Boolean.getBoolean("sololeveling.terrainshots")) {
         NeoForge.EVENT_BUS.register(new TerrainShots());
      }
      if (Boolean.getBoolean("sololeveling.questshots")) {
         NeoForge.EVENT_BUS.register(new QuestShots());
      }
      if (Boolean.getBoolean("sololeveling.gateworlds")) {
         NeoForge.EVENT_BUS.register(new GateWorldShots());
      }
      if (Boolean.getBoolean("sololeveling.mageshots")) {
         NeoForge.EVENT_BUS.register(new MageShots());
      }
      if (Boolean.getBoolean("sololeveling.loreshots")) {
         NeoForge.EVENT_BUS.register(new LoreShots());
      }
      if (Boolean.getBoolean("sololeveling.classshots")) {
         NeoForge.EVENT_BUS.register(new ClassShots());
      }
      if (Boolean.getBoolean("sololeveling.gateshots")) {
         NeoForge.EVENT_BUS.register(new GateShots());
      }
      if (Boolean.getBoolean("sololeveling.clienttest")) {
         NeoForge.EVENT_BUS.register(new ClientSelfTest());
      }
   }
}
