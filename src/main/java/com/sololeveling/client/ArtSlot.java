package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

/**
 * The Weapon Art slot on the skill bar: the Art of the weapon in hand (Silent Gear Expansion's Arts), shown left of the
 * skill sets with the weapon as its icon, the cooldown sweeping down over it and the Art key's name under it. The Art
 * still fires from the expansion's own key; this only shows it.
 * <p>
 * The expansion is optional: its {@code com.sgexpansion.api.SkillBarArt} is read by reflection, and without it (or if
 * its API ever changes) the slot simply never shows.
 */
final class ArtSlot {
   private static final Logger LOG = LogUtils.getLogger();
   /** How long the Art's name shows above the slot after the Art in hand changes. */
   private static final long NAME_MS = 2200L;
   private static final long READY_MS = 350L;

   private static boolean looked;
   private static Method nameKey;
   private static Method item;
   private static Method cooldown;
   private static Method ticksLeft;
   private static Method color;
   private static Method key;

   private static String shownArt;
   private static long artChangedAt;
   private static boolean wasCooling;
   private static long readyAt;

   /** What the slot shows: the Art's name key, the gear it is used with, cooldown left (0 to 1 and in ticks), colour, key. */
   record View(String nameKey, ItemStack item, float cooldown, int ticksLeft, int color, Component key) {
   }

   private ArtSlot() {
   }

   /** Whether Silent Gear Expansion's skill bar view is there to read. */
   static boolean available() {
      if (!looked) {
         looked = true;
         if (ModList.get() != null && ModList.get().isLoaded("sgexpansion")) {
            try {
               Class<?> api = Class.forName("com.sgexpansion.api.SkillBarArt");
               nameKey = api.getMethod("nameKey", Player.class);
               item = api.getMethod("item", Player.class);
               cooldown = api.getMethod("cooldown", Player.class);
               ticksLeft = api.getMethod("cooldownTicksLeft", Player.class);
               color = api.getMethod("color", Player.class);
               key = api.getMethod("key");
            } catch (ReflectiveOperationException | LinkageError e) {
               nameKey = null;
               LOG.warn("Silent Gear Expansion is loaded but has no skill bar view; the Art slot stays hidden", e);
            }
         }
      }
      return nameKey != null;
   }

   /** The Art the player can use right now, or null (no expansion, no Art in hand, or a failed read). */
   static @Nullable View view(Player player) {
      if (!available()) {
         return null;
      }
      try {
         String name = (String)nameKey.invoke(null, player);
         if (name == null) {
            return null;
         }
         return new View(name, (ItemStack)item.invoke(null, player), (Float)cooldown.invoke(null, player), (Integer)ticksLeft.invoke(null, player),
            (Integer)color.invoke(null, player), (Component)key.invoke(null));
      } catch (ReflectiveOperationException | RuntimeException e) {
         LOG.warn("Reading the Weapon Art for the skill bar failed; the Art slot stays hidden", e);
         nameKey = null;
         return null;
      }
   }

   /**
    * Draws the slot with its top-left corner at x, y (the skill slots' size) and returns whether anything was drawn. The
    * Art's name rises above it for a moment whenever the Art in hand changes, and the frame flashes when it comes ready.
    */
   static boolean render(GuiGraphics g, Minecraft mc, int x, int y) {
      View art = view(mc.player);
      long now = System.currentTimeMillis();
      if (art == null) {
         shownArt = null;
         return false;
      }
      if (!art.nameKey().equals(shownArt)) {
         shownArt = art.nameKey();
         artChangedAt = now;
         wasCooling = art.cooldown() > 0.0F;
      }
      boolean cooling = art.cooldown() > 0.0F;
      if (wasCooling && !cooling) {
         readyAt = now;
      }
      wasCooling = cooling;

      int size = SkillBar.SLOT;
      int rgb = 0xFF000000 | art.color();
      Font font = mc.font;
      g.fillGradient(x, y, x + size, y + size, 0xC00A1C36, 0xC0030A16);
      g.fill(x + 1, y + 1, x + size - 1, y + size - 1, Ui.alpha(rgb, cooling ? 0x10 : 0x2C));
      g.renderItem(art.item(), x + (size - 16) / 2, y + (size - 16) / 2);
      if (cooling) {
         int cover = Math.round((size - 2) * Math.min(1.0F, art.cooldown()));
         g.pose().pushPose();
         // over the item, which renders a little out of the screen
         g.pose().translate(0.0F, 0.0F, 200.0F);
         g.fill(x + 1, y + 1, x + size - 1, y + 1 + cover, 0xB0040A14);
         String seconds = Integer.toString((art.ticksLeft() + 19) / 20);
         g.drawString(font, seconds, x + (size - font.width(seconds)) / 2 + 1, y + 7, Ui.TEXT, true);
         g.pose().popPose();
      }
      float flash = 1.0F - Math.clamp((now - readyAt) / (float)READY_MS, 0.0F, 1.0F);
      g.pose().pushPose();
      g.pose().translate(0.0F, 0.0F, 200.0F);
      if (flash > 0.0F) {
         g.fill(x + 1, y + 1, x + size - 1, y + size - 1, Ui.alpha(Ui.BRIGHT, Math.round(0x60 * flash)));
      }
      g.renderOutline(x, y, size, size, cooling ? Ui.alpha(rgb, 0x80) : rgb);
      // cut corners in the Art's colour mark this slot as the weapon's, not a skill
      int c = cooling ? Ui.alpha(rgb, 0x80) : Ui.BRIGHT;
      g.fill(x - 1, y - 1, x + 3, y, c);
      g.fill(x - 1, y - 1, x, y + 3, c);
      g.fill(x + size - 3, y + size, x + size + 1, y + size + 1, c);
      g.fill(x + size, y + size - 3, x + size + 1, y + size + 1, c);
      g.pose().popPose();

      String label = SkillBar.shortKey(art.key().getString().toUpperCase(java.util.Locale.ROOT));
      g.drawString(font, label, x + (size - font.width(label)) / 2 + 1, y + size + 2, Ui.DIM, true);

      long shown = now - artChangedAt;
      if (shown < NAME_MS) {
         int alpha = (int)Math.clamp((NAME_MS - shown) * 255L / 500L, 0L, 255L);
         if (alpha > 8) {
            Component name = Component.translatable(art.nameKey());
            int rise = (int)Math.min(4L, shown / 40L);
            g.drawString(font, name, x + size - font.width(name), y - 8 - rise, Ui.alpha(rgb, alpha), true);
         }
      }
      return true;
   }
}
