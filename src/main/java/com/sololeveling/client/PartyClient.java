package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Net;
import com.sololeveling.Party;
import com.sololeveling.Rank;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The party as this client knows it: the other members' frames on the left of the HUD, and the System's yes or no
 * question (a ready check, a summon) with the two keys that answer it.
 */
final class PartyClient {
   static final int FRAME_W = 104;
   static final int FRAME_H = 24;
   static final int PROMPT_W = 196;
   static final int PROMPT_H = 56;
   static final int GREEN = 0xFF6BE59A;
   static final int RED = 0xFFFF6B6B;
   /** A pet's frame: narrower and lower than a member's, set in under the hunter it stands with. */
   static final int PET_W = 96, PET_H = 20;
   /** What the frames leave free at the bottom of the screen. */
   private static final int FOOT = 44;
   private static final Net.PartyState NONE = new Net.PartyState(0, List.of(), List.of(), 0);

   static Net.PartyState state = NONE;
   /** This hunter's pets, then the other members'. */
   static List<Net.PetList.Pet> pets = List.of();
   /** Parties near enough to join, as of the last time the Party page asked. */
   static List<Net.PartyState.Near> near = List.of();
   static Net.Prompt prompt;
   private static long promptAt;
   private static long promptUntil;

   private PartyClient() {
   }

   /** The client self-test shows a made-up party: nothing the server says replaces it while this is set. */
   static boolean hold;

   static void onState(Net.PartyState next) {
      if (hold) {
         return;
      }
      state = next;
      if (next.id() != 0) {
         near = List.of();
      } else if ((next.flags() & Net.PartyState.WITH_NEAR) != 0) {
         near = next.near();
      }
   }

   static void onPets(Net.PetList next) {
      if (!hold) {
         pets = next.pets();
      }
   }

   static void onPrompt(Net.Prompt next) {
      if (next.kind() == Party.PROMPT_CLOSE) {
         if (prompt != null && prompt.id() == next.id()) {
            prompt = null;
         }
         return;
      }
      if (next.kind() == Party.PROMPT_WAIT && asked() != null && prompt.kind() != Party.PROMPT_WAIT) {
         return; // a question that needs this hunter's own answer comes first
      }
      prompt = next;
      promptAt = System.currentTimeMillis();
      promptUntil = promptAt + next.ticks() * 50L;
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, 1.3F));
   }

   static void clear() {
      state = NONE;
      pets = List.of();
      near = List.of();
      prompt = null;
   }

   /** The question on screen, or null once it has run out. */
   static Net.Prompt asked() {
      if (prompt != null && System.currentTimeMillis() > promptUntil) {
         prompt = null;
      }
      return prompt;
   }

   /** Answers the question on screen. Returns false when there is none. */
   static boolean answer(boolean yes) {
      Net.Prompt open = asked();
      if (open == null || open.kind() == Party.PROMPT_WAIT) {
         return false;
      }
      PacketDistributor.sendToServer(new Net.Action(Actions.PROMPT_ANSWER, open.id(), yes ? 1 : 0));
      Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, yes ? 1.5F : 0.9F));
      prompt = null;
      return true;
   }

   static Rank rank(int ordinal) {
      return Rank.values()[Math.clamp(ordinal, 0, Rank.values().length - 1)];
   }

   /** What a member is doing when there is no health to show, or null when the bar is right. */
   static Component away(Net.PartyState.Member member) {
      if (!member.is(Net.PartyState.ONLINE)) {
         return Component.translatable("gui.solo_leveling.party.away");
      }
      if (member.is(Net.PartyState.DOWN)) {
         return Component.translatable("gui.solo_leveling.party.fallen");
      }
      return member.is(Net.PartyState.SAME_WORLD) ? null : Component.translatable("gui.solo_leveling.party.elsewhere");
   }

   // ---------------------------------------------------------------- HUD

   /**
    * Draws this hunter's pets, then a frame for every other member with theirs under it, from y down. Returns where the next box
    * may start. Where the screen is too low for all, the members come first and the last pets are left out.
    */
   static int frames(GuiGraphics g, Minecraft mc, int y) {
      if (state.id() == 0 && pets.isEmpty() || mc.player == null || mc.gui.getDebugOverlay().showDebugScreen()) {
         return y;
      }
      UUID self = mc.player.getUUID();
      boolean checking = (state.flags() & Net.PartyState.CHECKING) != 0;
      int others = (int)state.members().stream().filter(member -> !member.id().equals(self)).count();
      int room = petRoom(g.guiHeight(), y, others);
      for (Net.PetList.Pet pet : pets) {
         if (pet.owner().equals(self) && room > 0) {
            pet(g, mc.font, pet, 6, y, Ui.CYAN);
            y += PET_H + 2;
            room--;
         }
      }
      for (Net.PartyState.Member member : state.members()) {
         if (member.id().equals(self)) {
            continue;
         }
         frame(g, mc.font, member, 6, y, checking);
         y += FRAME_H + 3;
         for (Net.PetList.Pet pet : pets) {
            if (pet.owner().equals(member.id()) && member.is(Net.PartyState.ONLINE) && room > 0) {
               pet(g, mc.font, pet, 6 + FRAME_W - PET_W, y - 1, rank(member.rank()).color);
               y += PET_H + 2;
               room--;
            }
         }
      }
      return y;
   }

   /** How many pets there is room for under y beside so many members. */
   static int petRoom(int height, int y, int others) {
      return Math.max(0, (height - FOOT - y - others * (FRAME_H + 3)) / (PET_H + 2));
   }

   /** One pet: a paw, gold while somebody rides it, its name and level, and its health in the colour of a mount's. */
   private static void pet(GuiGraphics g, Font font, Net.PetList.Pet pet, int x, int y, int accent) {
      boolean down = pet.is(Net.PetList.DOWN);
      g.fillGradient(x, y, x + PET_W, y + PET_H, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, PET_W, PET_H, Ui.alpha(accent, 0x70));
      g.fill(x, y, x + 2, y + PET_H, down ? Ui.FAINT : accent);
      paw(g, x + 5, y + 4, down ? Ui.FAINT : pet.is(Net.PetList.RIDDEN) ? Ui.GOLD : Vitals.MOUNT[0]);
      Component level = pet.level() > 0 && !down ? Component.translatable("hud.solo_leveling.level", pet.level()) : Component.empty();
      int right = x + PET_W - 5, nx = x + 15;
      g.drawString(font, level, right - font.width(level), y + 3, Ui.DIM, true);
      int room = right - nx - (pet.level() > 0 && !down ? font.width(level) + 4 : 0);
      String name = pet.name().getString();
      if (font.width(name) > room) {
         name = font.plainSubstrByWidth(name, room - font.width("..")) + "..";
      }
      g.drawString(font, name, nx, y + 3, down ? Ui.DIM : Ui.TEXT, true);
      if (down) {
         // the bar's place says it, small
         g.pose().pushPose();
         g.pose().translate(nx, y + 12.5F, 0.0F);
         g.pose().scale(0.75F, 0.75F, 1.0F);
         g.drawString(font, Component.translatable("gui.solo_leveling.party.fallen"), 0, 0, RED, true);
         g.pose().popPose();
      } else {
         Ui.bar(g, x + 5, y + 13, PET_W - 10, 4, pet.health(), Vitals.MOUNT[0], Vitals.MOUNT[1]);
      }
   }

   /** A paw print, 7 by 7: four toes and a pad. */
   static void paw(GuiGraphics g, int x, int y, int color) {
      g.fill(x, y + 2, x + 1, y + 4, color);
      g.fill(x + 2, y, x + 3, y + 2, color);
      g.fill(x + 4, y, x + 5, y + 2, color);
      g.fill(x + 6, y + 2, x + 7, y + 4, color);
      g.fill(x + 2, y + 3, x + 5, y + 5, color);
      g.fill(x + 1, y + 5, x + 6, y + 7, color);
   }

   private static void frame(GuiGraphics g, Font font, Net.PartyState.Member member, int x, int y, boolean checking) {
      boolean online = member.is(Net.PartyState.ONLINE);
      int color = online ? rank(member.rank()).color : Ui.FAINT;
      g.fillGradient(x, y, x + FRAME_W, y + FRAME_H, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, FRAME_W, FRAME_H, Ui.alpha(color, 0xA0));
      g.fill(x, y, x + 2, y + FRAME_H, color);
      int nx = x + 7;
      if (member.is(Net.PartyState.LEADER)) {
         leaderMark(g, nx, y + 4);
         nx += 8;
      }
      Component level = online ? Component.translatable("hud.solo_leveling.level", member.level()) : Component.empty();
      int levelW = font.width(level);
      int room = x + FRAME_W - 6 - levelW - 4 - nx;
      String name = member.name();
      if (font.width(name) > room) {
         name = font.plainSubstrByWidth(name, room - font.width("..")) + "..";
      }
      g.drawString(font, name, nx, y + 4, online ? Ui.TEXT : Ui.DIM, true);
      g.drawString(font, level, x + FRAME_W - 6 - levelW, y + 4, color, true);
      int barW = FRAME_W - 14 - (checking ? 13 : 0);
      Component away = away(member);
      if (away != null) {
         g.drawString(font, away, x + 7, y + 14, member.is(Net.PartyState.DOWN) ? RED : Ui.FAINT, true);
      } else {
         Ui.bar(g, x + 7, y + 15, barW, 5, member.health(), 0xFFFF6B6B, 0xFFA02030);
      }
      if (checking) {
         mark(g, x + FRAME_W - 15, y + 13, member.ready());
      }
   }

   /** A small gold diamond: the party's leader. */
   static void leaderMark(GuiGraphics g, int x, int y) {
      g.fill(x + 2, y, x + 3, y + 7, Ui.GOLD);
      g.fill(x + 1, y + 1, x + 4, y + 6, Ui.GOLD);
      g.fill(x, y + 2, x + 5, y + 5, Ui.GOLD);
      g.fill(x + 2, y + 2, x + 3, y + 5, 0xFFFFF4C0);
   }

   /** A member's answer in a ready check, in a 9 by 9 square: waiting, yes or no. */
   static void mark(GuiGraphics g, int x, int y, int answer) {
      int color = answer == Party.YES ? GREEN : answer == Party.NO ? RED : Ui.DIM;
      g.fill(x, y, x + 9, y + 9, Ui.alpha(color, 0x30));
      g.renderOutline(x, y, 9, 9, Ui.alpha(color, 0xD0));
      if (answer == Party.YES) {
         g.fill(x + 2, y + 4, x + 3, y + 6, color);
         g.fill(x + 3, y + 5, x + 4, y + 7, color);
         g.fill(x + 4, y + 4, x + 5, y + 6, color);
         g.fill(x + 5, y + 3, x + 6, y + 5, color);
         g.fill(x + 6, y + 2, x + 7, y + 4, color);
      } else if (answer == Party.NO) {
         for (int i = 2; i <= 6; i++) {
            g.fill(x + i, y + i, x + i + 1, y + i + 1, color);
            g.fill(x + 8 - i, y + i, x + 9 - i, y + i + 1, color);
         }
      } else {
         long beat = System.currentTimeMillis() / 300L % 3L;
         for (int i = 0; i < 3; i++) {
            g.fill(x + 2 + i * 2, y + 4, x + 3 + i * 2, y + 5, i == beat ? Ui.TEXT : Ui.DIM);
         }
      }
   }

   /** The System's question, at the right edge of the screen: who asks, what for, the time left and the two keys. */
   static void renderPrompt(GuiGraphics g, Minecraft mc) {
      Net.Prompt open = asked();
      // the camp screens sit where the box is and let the HUD show through: the question waits until they close
      if (open == null || mc.screen instanceof CampScreen || mc.screen instanceof CampRespawnScreen) {
         return;
      }
      if (open.kind() == com.sololeveling.Camps.PROMPT_CAMP) {
         CampHud.quest(g, mc, open, promptAt, promptUntil);
         return;
      }
      if (open.kind() == com.sololeveling.SealedGates.PROMPT_GATE) {
         GateHud.prompt(g, mc, open, promptAt, promptUntil);
         return;
      }
      Font font = mc.font;
      long now = System.currentTimeMillis();
      boolean summon = open.kind() == Party.PROMPT_SUMMON;
      if (open.kind() == Party.PROMPT_APPROVE || open.kind() == Party.PROMPT_JOIN) {
         approve(g, mc.font, open);
         return;
      }
      boolean wait = open.kind() == Party.PROMPT_WAIT;
      boolean floor = open.kind() == Party.PROMPT_FLOOR || wait;
      int color = summon || floor ? Ui.GOLD : Ui.CYAN;
      // slides in from the edge
      float in = Math.clamp((now - promptAt) / 180.0F, 0.0F, 1.0F);
      in = 1.0F - (1.0F - in) * (1.0F - in);
      int purpose = Math.clamp(open.purpose(), 0, 4);
      Component question = floor ? Component.translatable("prompt.solo_leveling.floor.question", open.a())
         : Component.translatable((summon ? "prompt.solo_leveling.summon." : "prompt.solo_leveling.ready.") + purpose, open.who());
      // wide enough for the longest hunter name
      int w = Math.max(PROMPT_W, font.width(question) + 18);
      int x = g.guiWidth() - Math.round((w + 8) * in);
      int y = g.guiHeight() / 2 - PROMPT_H - 16;
      Ui.panel(g, x, y, w, PROMPT_H);
      g.fill(x, y, x + 2, y + PROMPT_H, color);
      long seconds = Math.max(0L, (promptUntil - now + 999L) / 1000L);
      Ui.text(g, font, Component.translatable(floor ? "prompt.solo_leveling.floor" : summon ? "prompt.solo_leveling.summon" : "prompt.solo_leveling.ready"), x + 9, y + 6, color);
      Ui.textRight(g, font, Component.translatable("prompt.solo_leveling.seconds", seconds), x + w - 8, y + 6, seconds <= 5L ? RED : Ui.DIM);
      Ui.text(g, font, question, x + 9, y + 19, Ui.TEXT);
      float left = Math.clamp((promptUntil - now) / (float)Math.max(1L, promptUntil - promptAt), 0.0F, 1.0F);
      g.fill(x + 9, y + 31, x + w - 8, y + 32, 0xFF12304A);
      g.fill(x + 9, y + 31, x + 9 + Math.round((w - 17) * left), y + 32, color);
      if (wait) {
         // nothing to press: who is being asked
         leaderMark(g, x + 9, y + 40);
         Component line = Component.translatable("prompt.solo_leveling.floor.wait", font.plainSubstrByWidth(open.who(), w - 26 - font.width(Component.translatable("prompt.solo_leveling.floor.wait", ""))));
         Ui.text(g, font, line, x + 18, y + 40, Ui.TEXT);
         return;
      }
      int kx = keycap(g, font, x + 9, y + 38, SoloLevelingClient.ACCEPT.getTranslatedKeyMessage(),
         Component.translatable(floor ? "prompt.solo_leveling.floor.yes" : summon ? "prompt.solo_leveling.go" : "prompt.solo_leveling.yes"), GREEN);
      keycap(g, font, kx + 12, y + 38, SoloLevelingClient.DECLINE.getTranslatedKeyMessage(),
         Component.translatable(floor ? "prompt.solo_leveling.floor.no" : summon ? "prompt.solo_leveling.stay" : "prompt.solo_leveling.no"), RED);
   }

   /** Someone asks this hunter, who leads the party, to start something or to be let in: who, what and its rank, yes or no. */
   private static void approve(GuiGraphics g, Font font, Net.Prompt open) {
      long now = System.currentTimeMillis();
      float in = Math.clamp((now - promptAt) / 180.0F, 0.0F, 1.0F);
      in = 1.0F - (1.0F - in) * (1.0F - in);
      String[] parts = open.who().split("\n", 2);
      boolean join = open.kind() == Party.PROMPT_JOIN;
      String key = join ? "join" : open.purpose() == Party.RAID ? "raid" : open.purpose() == Party.CAMP ? "camp" : open.purpose() == Party.FLOOR ? "floor" : "gate";
      Component question = Component.translatable("prompt.solo_leveling.approve." + key, parts[0]);
      String id = parts.length > 1 ? parts[1] : "";
      Rank rank = rank(join ? open.b() : open.a());
      int tint = key.equals("camp") || key.equals("floor") ? Ui.CYAN : rank.color;
      Component what = switch (key) {
         case "join" -> Component.translatable("prompt.solo_leveling.approve.hunter", open.a(), rank.name());
         case "raid" -> Component.translatable("prompt.solo_leveling.approve.what", com.sololeveling.Raids.title(id), rank.name());
         case "camp" -> Component.translatable("prompt.solo_leveling.approve.land", com.sololeveling.Camps.title(id), open.a());
         case "floor" -> Component.translatable("prompt.solo_leveling.approve.next", open.a());
         default -> Component.translatable("prompt.solo_leveling.approve.rank", rank.name());
      };
      int h = PROMPT_H + 11, w = Math.max(PROMPT_W, Math.max(font.width(question), font.width(what)) + 18);
      int x = g.guiWidth() - Math.round((w + 8) * in), y = g.guiHeight() / 2 - PROMPT_H - 16;
      Ui.panel(g, x, y, w, h);
      g.fill(x, y, x + 2, y + h, Ui.GOLD);
      leaderMark(g, x + 9, y + 6);
      Ui.text(g, font, Component.translatable("prompt.solo_leveling.approve"), x + 18, y + 6, Ui.GOLD);
      long seconds = Math.max(0L, (promptUntil - now + 999L) / 1000L);
      Ui.textRight(g, font, Component.translatable("prompt.solo_leveling.seconds", seconds), x + w - 8, y + 6, seconds <= 5L ? RED : Ui.DIM);
      Ui.text(g, font, question, x + 9, y + 19, Ui.TEXT);
      Ui.text(g, font, what, x + 9, y + 30, tint);
      float left = Math.clamp((promptUntil - now) / (float)Math.max(1L, promptUntil - promptAt), 0.0F, 1.0F);
      g.fill(x + 9, y + 42, x + w - 8, y + 43, 0xFF12304A);
      g.fill(x + 9, y + 42, x + 9 + Math.round((w - 17) * left), y + 43, Ui.GOLD);
      int kx = keycap(g, font, x + 9, y + 49, SoloLevelingClient.ACCEPT.getTranslatedKeyMessage(), Component.translatable("prompt.solo_leveling.approve.yes"), GREEN);
      keycap(g, font, kx + 12, y + 49, SoloLevelingClient.DECLINE.getTranslatedKeyMessage(), Component.translatable("prompt.solo_leveling.approve.no"), RED);
   }

   /** A key's name in a small framed cap with what it does after it. Returns where the next one may start. */
   static int keycap(GuiGraphics g, Font font, int x, int y, Component key, Component label, int color) {
      int w = Math.max(11, font.width(key) + 6);
      g.fill(x, y, x + w, y + 11, Ui.alpha(color, 0x38));
      g.renderOutline(x, y, w, 11, color);
      Ui.textCentered(g, font, key, x + w / 2 + 1, y + 2, Ui.TEXT);
      Ui.text(g, font, label, x + w + 4, y + 2, Ui.TEXT);
      return x + w + 4 + font.width(label);
   }
}
