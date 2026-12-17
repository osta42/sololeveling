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
   static final int[] WITHER = {0xFF6E6A72, 0xFF1A161E};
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

   private static LivingEntity mountWithHealth(Player player) {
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
      Component extra = absorb > 0.0F ? Component.literal(" +" + CombatHud.amount(absorb)).withColor(ABSORB & 0xFFFFFF) : null;
      bar(g, mc.font, x, y, health / max, trail / max, fill, border, player.hasEffect(MobEffects.REGENERATION), Component.translatable("hud.solo_leveling.bar.health"),
         numbers, extra, now);
      // absorption: a gold strip along the top edge, as far as it reaches
      if (absorb > 0.0F) {
         int aw = Math.max(1, Math.round((W - 2) * Math.min(1.0F, absorb / max)));
         g.fill(x + 1, y + 1, x + 1 + aw, y + 3, ABSORB);
         g.fill(x + 1, y + 3, x + 1 + aw, y + 4, Ui.alpha(ABSORB, 0x60));
      }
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
      bar(g, mc.font, x, y, armor / 20.0F, 0.0F, ARMOR, 0xFF2FA8E0, false, Component.translatable("hud.solo_leveling.bar.armor"), Component.literal(Integer.toString(armor)),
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
      bar(g, mc.font, x, y, food.getFoodLevel() / 20.0F, 0.0F, hungry ? HUNGER : FOOD, border, false, Component.translatable("hud.solo_leveling.bar.food"),
         Component.literal(food.getFoodLevel() + "/20"), null, now);
      // saturation: a thin bright line along the bottom of the fill
      float saturation = Math.min(food.getSaturationLevel(), food.getFoodLevel());
      if (saturation > 0.0F) {
         int sw = Math.max(1, Math.round((W - 2) * Math.min(1.0F, saturation / 20.0F)));
         g.fill(x + 1, y + H - 2, x + 1 + sw, y + H - 1, 0xFFFFF2C0);
      }
   }

   private static void mount(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.options.hideGui || !(mc.getCameraEntity() instanceof Player player)) {
         return;
      }
      LivingEntity mount = mountWithHealth(player);
      if (mount == null) {
         return;
      }
      int x = g.guiWidth() / 2 + 91 - W;
      int y = g.guiHeight() - mc.gui.rightHeight;
      mc.gui.rightHeight += 10;
      float max = Math.max(1.0F, mount.getMaxHealth());
      bar(g, mc.font, x, y, mount.getHealth() / max, 0.0F, MOUNT, 0xFF2FA8E0, false, Component.translatable("hud.solo_leveling.bar.mount"),
         Component.literal(CombatHud.amount(mount.getHealth()) + "/" + CombatHud.amount(max)), null, System.currentTimeMillis());
   }

   /** A colour whose brightness swings with time. */
   private static int pulse(int color, long now, double period) {
      int a = 0xB0 + (int)(Math.sin(now / period) * 0x4F);
      return Ui.alpha(color, a);
   }

   /**
    * One System bar: a dark frame, the fill from light to dark with a bright top line, a gleam that sweeps across now and
    * then, the label on the left and the numbers on the right.
    */
   static void bar(GuiGraphics g, Font font, int x, int y, float fraction, float trail, int[] fill, int border, boolean fast, Component label, Component numbers,
      Component extra, long now) {
      fraction = Mth.clamp(fraction, 0.0F, 1.0F);
      int inner = W - 2;
      int filled = Math.round(inner * fraction);
      if (fraction > 0.0F && filled == 0) {
         filled = 1;
      }
      // the soft glow round it and the dark body
      g.fill(x - 1, y - 1, x + W + 1, y + H + 1, 0x30030A16);
      g.fillGradient(x, y, x + W, y + H, 0xF00A1C36, 0xF0030A16);
      int trailW = Math.round(inner * Mth.clamp(trail, 0.0F, 1.0F));
      if (trailW > filled) {
         g.fill(x + 1 + filled, y + 1, x + 1 + trailW, y + H - 1, 0xC0FFFFFF);
      }
      if (filled > 0) {
         g.fillGradient(x + 1, y + 1, x + 1 + filled, y + H - 1, fill[0], fill[1]);
         g.fill(x + 1, y + 1, x + 1 + filled, y + 2, 0x70FFFFFF);
         // the gleam: a bright band crossing the fill every few seconds (faster while healing)
         long period = fast ? 1100L : 3600L;
         float t = (now % period) / (float)period;
         int band = 10;
         int gx = Math.round(-band + (inner + band * 2) * t * (fast ? 1.0F : 2.2F));
         for (int i = 0; i < band; i++) {
            int px = gx + i;
            if (px >= 0 && px < filled) {
               int a = 0x60 - Math.abs(i - band / 2) * 0x60 / (band / 2 + 1);
               g.fill(x + 1 + px, y + 1, x + 2 + px, y + H - 1, Ui.alpha(0xFFFFFF, a));
            }
         }
         // the leading edge
         if (filled < inner) {
            g.fill(x + filled, y + 1, x + 1 + filled, y + H - 1, Ui.alpha(fill[0], 0xFF));
         }
      }
      g.renderOutline(x, y, W, H, border);
      // tick marks every tenth, faint, as a nod to the hearts they replace
      for (int i = 1; i < 10; i++) {
         int tx = x + 1 + inner * i / 10;
         g.fill(tx, y + H - 3, tx + 1, y + H - 1, 0x40000000);
      }
      g.drawString(font, label, x + 3, y + 1, Ui.BRIGHT, true);
      int right = x + W - 3;
      if (extra != null) {
         right -= font.width(extra);
         g.drawString(font, extra, right, y + 1, ABSORB, true);
      }
      g.drawString(font, numbers, right - font.width(numbers), y + 1, 0xFFFFFFFF, true);
   }
}
