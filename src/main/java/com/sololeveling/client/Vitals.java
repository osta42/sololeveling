package com.sololeveling.client;

import com.sololeveling.SoloLeveling;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The System skin for the health, armour, food and mount readouts (owner's "full System skin", 2026-12-17): each is one
 * framed bar in the vanilla place, a coloured fill with a gleam, a label and the numbers. The vanilla layers are
 * cancelled before they draw (so mods that paint on top of them, such as AppleSkin, have nothing to paint on) and these
 * layers sit right after them, taking the same room through {@code Gui.leftHeight} and {@code rightHeight} so the air
 * bubbles and other mods' rows stack above as before. One bar holds any amount of health, so extra hearts from other
 * mods only change the numbers.
 */
final class Vitals {
   static final int W = 81;
   static final int H = 9;
   private static final Set<ResourceLocation> REPLACED = Set.of(VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL, VanillaGuiLayers.FOOD_LEVEL,
      VanillaGuiLayers.VEHICLE_HEALTH);

   /** Fill colours, light then dark. */
   static final int[] RED = {0xFFFF6A6A, 0xFF9E1B2A};
   static final int[] POISON = {0xFFA8E05A, 0xFF3E7A1E};
   static final int[] WITHER = {0xFFA49CAC, 0xFF2A2430};
   static final int[] FROZEN = {0xFFCFF2FF, 0xFF5E9CC4};
   static final int[] ARMOR = {0xFFCFE6FA, 0xFF4F7396};
   static final int[] FOOD = {0xFFFFC870, 0xFFB0601C};
   static final int[] HUNGER = {0xFFB8C858, 0xFF5A6A22};
   static final int[] MOUNT = {0xFFFFA888, 0xFFA44A3A};
   static final int ABSORB = 0xFFFFD866;

   /** The health shown by the trailing white part after a hit, and when it was last level with the real value. */
   private static float trail = -1.0F;
   private static long trailHeld;
   private static float lastHealth = -1.0F;
   private static long hitAt;

   private Vitals() {
   }

   static void register(RegisterGuiLayersEvent event) {
      event.registerAbove(VanillaGuiLayers.PLAYER_HEALTH, id("health"), Vitals::health);
      event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, id("armor"), Vitals::armor);
      event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, id("food"), Vitals::food);
      event.registerAbove(VanillaGuiLayers.VEHICLE_HEALTH, id("mount"), Vitals::mount);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RenderGuiLayerEvent.Pre.class, e -> {
         if (REPLACED.contains(e.getName())) {
            e.setCanceled(true);
         }
      });
      // a third row of bars (DEF, a mount) reaches the bottom chat line at GUI scale 3: chat steps up clear of the stack
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.Chat.class, e -> {
         Minecraft mc = Minecraft.getInstance();
         int stack = Math.max(mc.gui.leftHeight, mc.gui.rightHeight);
         int top = mc.getWindow().getGuiScaledHeight() - stack - 4;
         if (stack > 49 && shown(mc) != null && e.getPosY() > top) {
            e.setPosY(top);
         }
      });
   }

   private static ResourceLocation id(String name) {
      return ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "vitals_" + name);
   }

   /** The player the vanilla bars would show, when they would show them. */
   private static Player shown(Minecraft mc) {
      if (mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) {
         return null;
      }
      return mc.getCameraEntity() instanceof Player player ? player : null;
   }

   /** The mount whose health takes the place of food; a dragon with its own bar on screen ({@link DragonHud}) leaves food there. */
   private static LivingEntity mountWithHealth(Player player) {
      if (DragonHud.ridden(Minecraft.getInstance()) != null) {
         return null;
      }
      return player.getVehicle() instanceof LivingEntity living && living.showVehicleHealth() ? living : null;
   }

   private static void health(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      Player player = shown(mc);
      if (player == null) {
         return;
      }
      int x = g.guiWidth() / 2 - 91;
      int y = g.guiHeight() - mc.gui.leftHeight;
      mc.gui.leftHeight += 10;
      float health = player.getHealth();
      float max = Math.max((float)player.getMaxHealth(), health);
      float absorb = player.getAbsorptionAmount();
      long now = System.currentTimeMillis();
      // the white trail after a hit: held a moment, then it slides down to the real value
      if (lastHealth >= 0.0F && health < lastHealth) {
         hitAt = now;
         if (trail < lastHealth) {
            trail = lastHealth;
         }
         trailHeld = now + 450L;
      }
      lastHealth = health;
      if (trail < health) {
         trail = health;
      } else if (now > trailHeld) {
         trail = Math.max(health, trail - max * 0.012F);
      }
      int[] fill = player.isFullyFrozen() ? FROZEN : player.hasEffect(MobEffects.WITHER) ? WITHER : player.hasEffect(MobEffects.POISON) ? POISON : RED;
      boolean low = health <= max * 0.25F;
      int border = now - hitAt < 250L ? 0xFFFFFFFF : low ? pulse(0xFFFF4A4A, now, 160.0) : 0xFF2FA8E0;
      Component numbers = Component.literal(CombatHud.amount(health) + "/" + CombatHud.amount(max));
      Component extra = absorb > 0.0F ? Component.literal(" +" + CombatHud.amount(absorb)).withColor(0xFFFFFF) : null; // white: gold on the gold absorption strip could not be read
      bar(g, mc.font, x, y, health / max, trail / max, absorb / max, fill, border, player.hasEffect(MobEffects.REGENERATION),
         Component.translatable("hud.solo_leveling.bar.health"), numbers, extra, now);
   }

   private static void armor(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      Player player = shown(mc);
      if (player == null || player.getArmorValue() <= 0) {
         return;
      }
      int x = g.guiWidth() / 2 - 91;
      int y = g.guiHeight() - mc.gui.leftHeight;
      mc.gui.leftHeight += 10;
      int armor = player.getArmorValue();
      bar(g, mc.font, x, y, armor / 20.0F, 0.0F, 0.0F, ARMOR, 0xFF2FA8E0, false, Component.translatable("hud.solo_leveling.bar.armor"), Component.literal(Integer.toString(armor)),
         null, System.currentTimeMillis());
   }

   private static void food(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      Player player = shown(mc);
      if (player == null || mountWithHealth(player) != null) {
         return;
      }
      int x = g.guiWidth() / 2 + 91 - W;
      int y = g.guiHeight() - mc.gui.rightHeight;
      mc.gui.rightHeight += 10;
      var food = player.getFoodData();
      long now = System.currentTimeMillis();
      boolean hungry = player.hasEffect(MobEffects.HUNGER);
      boolean low = food.getFoodLevel() <= 6;
      int border = low ? pulse(0xFFFFA040, now, 220.0) : 0xFF2FA8E0;
      int fx = bar(g, mc.font, x, y, food.getFoodLevel() / 20.0F, 0.0F, 0.0F, hungry ? HUNGER : FOOD, border, false, Component.translatable("hud.solo_leveling.bar.food"),
         Component.literal(food.getFoodLevel() + "/20"), null, now);
      // saturation: a thin bright line along the bottom of the fill
      float saturation = Math.min(food.getSaturationLevel(), food.getFoodLevel());
      if (saturation > 0.0F) {
         int sw = Math.max(1, Math.round((x + W - 1 - fx) * Math.min(1.0F, saturation / 20.0F)));
         g.fill(fx, y + H - 2, fx + sw, y + H - 1, 0xFFFFF2C0);
      }
   }

   private static void mount(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      LivingEntity mount = !mc.options.hideGui && mc.getCameraEntity() instanceof Player player ? mountWithHealth(player) : null;
      if (mount == null) {
         DragonHud.room(mc);
         return;
      }
      int x = g.guiWidth() / 2 + 91 - W;
      int y = g.guiHeight() - mc.gui.rightHeight;
      mc.gui.rightHeight += 10;
      float max = Math.max(1.0F, mount.getMaxHealth());
      bar(g, mc.font, x, y, mount.getHealth() / max, 0.0F, 0.0F, MOUNT, 0xFF2FA8E0, false, Component.translatable("hud.solo_leveling.bar.mount"),
         Component.literal(CombatHud.amount(mount.getHealth()) + "/" + CombatHud.amount(max)), null, System.currentTimeMillis());
      DragonHud.room(mc);
   }

   /** A colour whose brightness swings with time. */
   private static int pulse(int color, long now, double period) {
      int a = 0xB0 + (int)(Math.sin(now / period) * 0x4F);
      return Ui.alpha(color, a);
   }

   /**
    * One System bar: a dark frame; on the left a dark chip with the label in the bar's colour; then the fill from light to
    * dark with a bright top line and a gleam that sweeps across now and then; the numbers on the fill's right. A trail
    * (white, after a hit) and an extra amount (gold, absorption) run on past the fill. Returns the fill's left edge.
    */
   static int bar(GuiGraphics g, Font font, int x, int y, float fraction, float trail, float extraFraction, int[] fill, int border, boolean fast, Component label,
      Component numbers, Component extra, long now) {
      fraction = Mth.clamp(fraction, 0.0F, 1.0F);
      int chip = font.width(label) + 5;
      int fx = x + chip + 1;
      int inner = x + W - 1 - fx;
      int filled = Math.round(inner * fraction);
      if (fraction > 0.0F && filled == 0) {
         filled = 1;
      }
      // a soft shadow round it, the body, the chip
      g.fill(x - 1, y - 1, x + W + 1, y + H + 1, 0x40030A16);
      g.fillGradient(x, y, x + W, y + H, 0xF00A1C36, 0xF0030A16);
      g.fill(x + 1, y + 1, x + chip, y + H - 1, 0xFF061226);
      g.fill(x + chip, y + 1, x + chip + 1, y + H - 1, Ui.alpha(border, 0x90));
      int trailW = Math.round(inner * Mth.clamp(trail, 0.0F, 1.0F));
      if (trailW > filled) {
         g.fill(fx + filled, y + 1, fx + trailW, y + H - 1, 0xB0FFFFFF);
      }
      if (filled > 0) {
         g.fillGradient(fx, y + 1, fx + filled, y + H - 1, fill[0], fill[1]);
         g.fill(fx, y + 1, fx + filled, y + 2, 0x70FFFFFF);
         // the gleam: a bright band crossing the fill every few seconds (faster while healing)
         long period = fast ? 1100L : 3600L;
         float t = (now % period) / (float)period;
         int band = 10;
         int gx = Math.round(-band + (inner + band * 2) * t * (fast ? 1.0F : 2.2F));
         for (int i = 0; i < band; i++) {
            int px = gx + i;
            if (px >= 0 && px < filled) {
               int a = 0x60 - Math.abs(i - band / 2) * 0x60 / (band / 2 + 1);
               g.fill(fx + px, y + 1, fx + px + 1, y + H - 1, Ui.alpha(0xFFFFFF, a));
            }
         }
      }
      int extraW = Math.min(inner - filled, Math.round(inner * Mth.clamp(extraFraction, 0.0F, 1.0F)));
      if (extraW > 0) {
         g.fillGradient(fx + filled, y + 1, fx + filled + extraW, y + H - 1, 0xFFC8961E, 0xFF6A4C0E);
         g.fill(fx + filled, y + 1, fx + filled + extraW, y + 2, 0x80FFFFFF);
      }
      g.renderOutline(x, y, W, H, border);
      g.drawString(font, label, x + 3, y + 1, fill[0], false);
      int right = x + W - 3;
      if (extra != null) {
         right -= font.width(extra);
         g.drawString(font, extra, right, y + 1, ABSORB, true);
      }
      g.drawString(font, numbers, right - font.width(numbers), y + 1, 0xFFFFFFFF, true);
      return fx;
   }
}
