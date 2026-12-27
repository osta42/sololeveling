package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Lore;
import com.sololeveling.Net;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What reading shows outside the page: the small note at the edge of the screen when something is new in the Records, and the line when a party
 * member holds up a page. Never a chat line, never a page that opens by itself.
 */
final class LoreHud {
   static final long NOTE_MS = 3200L, HELD_MS = 10000L;
   private static final int GAP = 7;
   private static Net.LoreNote note;
   private static long noteAt, noteLeft, noteSeen;
   private static Net.LoreHeld held;
   private static long heldAt;
   /** What the porter has written to this hunter, by question: hints under n, answers under n + 100. Gone when the world is left. */
   static final Map<Integer, String> LETTERS = new HashMap<>();

   private LoreHud() {
   }

   static void onPage(Net.LorePage page) {
      Minecraft mc = Minecraft.getInstance();
      Lore.Piece piece = Lore.byNumber(page.piece());
      boolean window = mc.screen instanceof StatusScreen;
      if (piece == null || mc.player == null || !(mc.screen == null || window || mc.screen instanceof LoreScreen)) {
         return;
      }
      sound(1.0F);
      mc.setScreen(new LoreScreen(piece, window ? mc.screen : null));
   }

   static void onNote(Net.LoreNote next) {
      if (!Reading.notes()) {
         return;
      }
      note = next;
      noteAt = 0L;
      noteLeft = NOTE_MS;
      if (Minecraft.getInstance().screen == null) {
         sound(1.15F);
      }
   }

   static void onHeld(Net.LoreHeld next) {
      held = next;
      heldAt = System.currentTimeMillis();
      sound(0.9F);
   }

   static void onLetter(Net.LoreLetter letter) {
      LETTERS.put(letter.question() + (letter.answer() ? 100 : 0), letter.text());
      if (letter.question() > 0) {
         sound(letter.answer() ? 0.8F : 1.0F);
      }
   }

   private static void sound(float pitch) {
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, pitch));
   }

   static void clear() {
      note = null;
      held = null;
      LETTERS.clear();
   }

   static Net.LoreHeld held() {
      if (held != null && System.currentTimeMillis() - heldAt > HELD_MS) {
         held = null;
      }
      return held;
   }

   /** The hunter takes the page that is held up; false if there is none. */
   static boolean look() {
      if (held() == null) {
         return false;
      }
      held = null;
      PacketDistributor.sendToServer(new Net.Action(Actions.LORE_LOOK, 0, 0));
      return true;
   }

   private static float eased(float t) {
      t = Math.clamp(t, 0.0F, 1.0F);
      return 1.0F - (1.0F - t) * (1.0F - t);
   }

   static void render(GuiGraphics g, Minecraft mc) {
      long now = System.currentTimeMillis();
      int y = g.guiHeight() / 2 + 6;
      if (note != null) {
         // the time runs only while it can be seen: a page read first covers the screen
         if (noteAt == 0L) {
            noteAt = now;
         } else {
            noteLeft -= Math.min(100L, now - noteSeen);
         }
         noteSeen = now;
         if (noteLeft <= 0L) {
            note = null;
         } else {
            y = note(g, mc.font, y, Math.min(eased((now - noteAt) / 200.0F), eased(noteLeft / 250.0F))) + 6;
         }
      }
      if (held() != null) {
         held(g, mc.font, y, now);
      }
   }

   private static int note(GuiGraphics g, Font font, int y, float in) {
      Lore.Piece piece = Lore.byNumber(note.piece());
      if (piece == null) {
         return y;
      }
      Component title = piece.title(), tally = Component.translatable("lore.solo_leveling.records", note.have(), note.all());
      int w = Math.max(font.width(title), font.width(tally)) + 32, h = 27, x = g.guiWidth() - Math.round((w + 4) * in);
      plate(g, x, y, w, h, Ui.CYAN);
      leaf(g, x + 8, y + 7);
      Ui.text(g, font, title, x + 25, y + 5, Ui.TEXT);
      Ui.text(g, font, tally, x + 25, y + 16, Ui.DIM);
      return y + h;
   }

   private static void held(GuiGraphics g, Font font, int y, long now) {
      Lore.Piece piece = Lore.byNumber(held.piece());
      if (piece == null) {
         return;
      }
      Component who = Component.translatable("lore.solo_leveling.held", held.who()), title = piece.title().copy().withStyle(s -> s.withItalic(true));
      Component far = held.far() ? Component.translatable("lore.solo_leveling.held.far", from(piece)) : null;
      int w = Math.max(150, Math.max(font.width(who), Math.max(font.width(title), far == null ? 0 : font.width(far))) + 18), h = far == null ? 48 : 59;
      int x = g.guiWidth() - Math.round((w + 4) * eased((now - heldAt) / 200.0F));
      plate(g, x, y, w, h, Ui.GOLD);
      Ui.text(g, font, who, x + 9, y + 5, Ui.DIM);
      Ui.text(g, font, title, x + 9, y + 16, Ui.TEXT);
      int ky = y + 31;
      if (far != null) {
         // said before anything else can be pressed
         Ui.text(g, font, far, x + 9, y + 27, Ui.GOLD);
         ky += 11;
      }
      float left = 1.0F - Math.clamp((now - heldAt) / (float)HELD_MS, 0.0F, 1.0F);
      g.fill(x + 9, ky - 4, x + w - 8, ky - 3, 0xFF12304A);
      g.fill(x + 9, ky - 4, x + 9 + Math.round((w - 17) * left), ky - 3, Ui.GOLD);
      PartyClient.keycap(g, font, x + 9, ky, SoloLevelingClient.ACCEPT.getTranslatedKeyMessage(), Component.translatable("lore.solo_leveling.held.look"), Ui.GOLD);
   }

   /** Where a piece comes from, in words: a floor, a land, the Citadel. */
   static Component from(Lore.Piece piece) {
      return piece.floor() > 0 ? Component.translatable("lore.solo_leveling.from.floor", piece.floor())
         : Component.translatable("lore.solo_leveling.from." + (piece.ring().isEmpty() ? piece.at() : piece.ring()));
   }

   private static void plate(GuiGraphics g, int x, int y, int w, int h, int color) {
      g.fillGradient(x, y, x + w + GAP, y + h, 0xD80A1C36, 0xD8030A16);
      g.fill(x, y, x + w + GAP, y + 1, Ui.alpha(color, 0x70));
      g.fill(x, y + h - 1, x + w + GAP, y + h, Ui.alpha(color, 0x40));
      g.fill(x, y, x + 2, y + h, color);
   }

   /** A small written leaf with a turned corner. */
   static void leaf(GuiGraphics g, int x, int y) {
      g.fill(x, y, x + 8, y + 13, 0xFFE9DDBE);
      g.fill(x + 8, y + 3, x + 11, y + 13, 0xFFE9DDBE);
      for (int i = 0; i < 3; i++) {
         g.fill(x + 8, y + i, x + 9 + i, y + i + 1, 0xFFB9995F);
      }
      for (int i = 0; i < 4; i++) {
         g.fill(x + 2, y + 3 + i * 2 + (i > 0 ? 1 : 0), x + (i == 0 ? 6 : i == 3 ? 7 : 9), y + 4 + i * 2 + (i > 0 ? 1 : 0), 0xFF7A6242);
      }
   }
}
