package com.sololeveling.client;

import com.sololeveling.Floors;
import com.sololeveling.Net;
import com.sololeveling.Party;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

/**
 * The client test's Spire floor menu views, on made-up menus (no tower needed): a party mid-climb at GUI scale 3, the
 * same with a family twist in the language and a ready check running, a hunter alone at scale 2, and the finished
 * climb. Saved as run/client/screenshots/sl-spire-menu-*.png.
 */
final class SpireMenuShots {
   private static final String[] KEYS = {"gui.solo_leveling.spire.first", "gui.solo_leveling.spire.first.waiting", "gui.solo_leveling.spire.first.taken",
      "gui.solo_leveling.spire.family", "gui.solo_leveling.spire.twist", "gui.solo_leveling.spire.key.guardian", "gui.solo_leveling.spire.key.elite",
      "gui.solo_leveling.spire.key.waiting", "gui.solo_leveling.spire.mine", "gui.solo_leveling.spire.party",
      "gui.solo_leveling.spire.party.going", "gui.solo_leveling.spire.party.checking", "gui.solo_leveling.spire.party.hall",
      "gui.solo_leveling.spire.party.away", "gui.solo_leveling.spire.party.offline", "gui.solo_leveling.spire.party.solo",
      "gui.solo_leveling.spire.party.solo.hint", "gui.solo_leveling.spire.enter.party", "gui.solo_leveling.spire.asking",
      "gui.solo_leveling.spire.asking.hint", "gui.solo_leveling.spire.level.value",
      "gui.solo_leveling.spire.choosing", "gui.solo_leveling.spire.choosing.hint", "gui.solo_leveling.spire.hint.watch", "prompt.solo_leveling.floor.wait",
      "spire.solo_leveling.menu.open", "spire.solo_leveling.menu.choose", "spire.solo_leveling.menu.leader", "spire.solo_leveling.menu.wanted",
      "prompt.solo_leveling.approve", "prompt.solo_leveling.approve.raid", "prompt.solo_leveling.approve.gate", "prompt.solo_leveling.approve.what",
      "prompt.solo_leveling.approve.rank", "prompt.solo_leveling.approve.yes", "prompt.solo_leveling.approve.no", "party.solo_leveling.request.asked",
      "party.solo_leveling.request.busy", "party.solo_leveling.request.no", "party.solo_leveling.request.gone",
      "prompt.solo_leveling.approve.camp", "prompt.solo_leveling.approve.floor", "prompt.solo_leveling.approve.join", "prompt.solo_leveling.approve.land",
      "prompt.solo_leveling.approve.next", "prompt.solo_leveling.approve.hunter", "gui.solo_leveling.party.asked", "party.solo_leveling.result.asked",
      "party.solo_leveling.result.refused", "party.solo_leveling.result.nobody", "party.solo_leveling.join.asked", "party.solo_leveling.join.no",
      "party.solo_leveling.join.late", "party.solo_leveling.join.failed"};
   private static final UUID RHEA = UUID.fromString("0b6a3f0e-0000-4000-8000-000000000002");
   private static final UUID TAMSIN = UUID.fromString("0b6a3f0e-0000-4000-8000-000000000003");
   private static final UUID ODO = UUID.fromString("0b6a3f0e-0000-4000-8000-000000000004");
   private static Language before;

   private SpireMenuShots() {
   }

   /** The floors 1 to n as a first-clear mask. */
   private static long upTo(int n) {
      return n >= 64 ? -1L : (1L << n) - 1L;
   }

   private static Net.SpireMenu party(Minecraft mc, int cleared, long mine) {
      UUID self = mc.player.getUUID();
      return new Net.SpireMenu(cleared, mine, List.of(
         new Net.SpireMenu.Mate(self, mc.player.getGameProfile().getName(), Net.SpireMenu.LEADER | Net.SpireMenu.ONLINE | Net.SpireMenu.HALL | Net.SpireMenu.SELF),
         new Net.SpireMenu.Mate(RHEA, "Rhea", Net.SpireMenu.ONLINE | Net.SpireMenu.HALL),
         new Net.SpireMenu.Mate(TAMSIN, "Tamsin_Vale", Net.SpireMenu.ONLINE),
         new Net.SpireMenu.Mate(ODO, "Odo", 0)));
   }

   /** The party as the party packet would tell it, with a ready check running when {@code checking}. */
   private static Net.PartyState state(Minecraft mc, boolean checking) {
      int shift = Net.PartyState.READY_SHIFT;
      return new Net.PartyState(7, List.of(
         new Net.PartyState.Member(mc.player.getUUID(), mc.player.getGameProfile().getName(), 120, 3, 1.0F,
            Net.PartyState.LEADER | Net.PartyState.ONLINE | (checking ? Party.YES << shift : 0), 0, 0),
         new Net.PartyState.Member(RHEA, "Rhea", 118, 3, 1.0F, Net.PartyState.ONLINE | (checking ? Party.YES << shift : 0), 0, 0),
         new Net.PartyState.Member(TAMSIN, "Tamsin_Vale", 121, 3, 1.0F, Net.PartyState.ONLINE | (checking ? Party.WAITING << shift : 0), 40, 60),
         new Net.PartyState.Member(ODO, "Odo", 0, 0, 0.0F, 0, 0, 0)), List.of(), checking ? Net.PartyState.CHECKING : 0);
   }

   private static void scale(Minecraft mc, int scale) {
      mc.options.guiScale().set(scale);
      mc.resizeDisplay();
   }

   private static void open(Minecraft mc, Net.SpireMenu menu, int floor) {
      SpireScreen screen = new SpireScreen(menu);
      if (floor > 0) {
         screen.selected = floor;
      }
      mc.setScreen(screen);
   }

   /** A language that knows one family's twist besides everything else, to see where a twist's lines go. */
   private static Language withTwist(Language under) {
      return new Language() {
         @Override
         public String getOrDefault(String key, String fallback) {
            return switch (key) {
               case "spire.solo_leveling.twist.beasts" -> "Blood Scent (test)";
               case "spire.solo_leveling.twist.beasts.desc" -> "Test text: the pack runs faster at any hunter under half health.";
               default -> under.getOrDefault(key, fallback);
            };
         }

         @Override
         public boolean has(String key) {
            return key.startsWith("spire.solo_leveling.twist.beasts") || under.has(key);
         }

         @Override
         public boolean isDefaultRightToLeft() {
            return under.isDefaultRightToLeft();
         }

         @Override
         public FormattedCharSequence getVisualOrder(FormattedText text) {
            return under.getVisualOrder(text);
         }
      };
   }

   /** One tick of the run, counted from its start. True when it is over. */
   static boolean step(Minecraft mc, int t, BiConsumer<String, Boolean> check) {
      switch (t) {
         case 1 -> {
            for (String key : KEYS) {
               check.accept("lang has " + key, Language.getInstance().has(key));
            }
            mc.options.hideGui = false;
            scale(mc, 3);
            check.accept("the floor menu fits the window at GUI scale 3", mc.getWindow().getGuiScaledWidth() >= SpireScreen.W + 8
               && mc.getWindow().getGuiScaledHeight() >= SpireScreen.H + 8);
            PartyClient.state = state(mc, false);
            // the world has climbed 14, this hunter has had their own first clear of 1 to 12 only
            open(mc, party(mc, 14, upTo(12)), 0);
            check.accept("the menu opens on the next floor, 15", mc.screen instanceof SpireScreen s && s.selected == 15);
         }
         case 20 -> shoot(mc, "sl-spire-menu-scale3.png");
         case 22 -> {
            before = Language.getInstance();
            Language.inject(withTwist(before));
            PartyClient.state = state(mc, true);
            open(mc, party(mc, 14, upTo(12)), 7);
         }
         case 42 -> shoot(mc, "sl-spire-menu-twist-scale3.png");
         case 44 -> {
            Language.inject(before);
            PartyClient.clear();
            scale(mc, 2);
            // alone, the world at 12; this hunter has had 1 to 10: a boss floor already taken
            open(mc, new Net.SpireMenu(12, upTo(10), List.of()), 10);
         }
         case 64 -> shoot(mc, "sl-spire-menu-scale2.png");
         case 66 -> open(mc, new Net.SpireMenu(Floors.FLOORS, upTo(Floors.FLOORS - 1), List.of()), Floors.FLOORS);
         case 86 -> shoot(mc, "sl-spire-menu-done-scale2.png");
         case 88 -> {
            // the party's leader chooses, this hunter looks on
            scale(mc, 3);
            PartyClient.state = state(mc, false);
            Net.SpireMenu menu = party(mc, 14, upTo(12));
            open(mc, new Net.SpireMenu(menu.cleared(), menu.mine(), menu.mates(), "Tamsin_Vale", true, 15), 0);
         }
         case 90 -> {
            if (mc.screen instanceof SpireScreen s) {
               s.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT, 0, 0);
               boolean still = s.selected == 15;
               Net.clientLook.accept(new Net.SpireLook(9));
               check.accept("the read-only menu ignores this hunter's keys and follows the leader's pick", still && s.selected == 9);
            } else {
               check.accept("the read-only menu is open", false);
            }
         }
         case 108 -> shoot(mc, "sl-spire-menu-watch-scale3.png");
         case 110 -> {
            Net.clientLook.accept(new Net.SpireLook(0));
            check.accept("it closes when the choice is made", mc.screen == null);
            PartyClient.onPrompt(new Net.Prompt(9100, Party.PROMPT_WAIT, Party.FLOOR, 15, 0, 1200, "Tamsin_Vale"));
            check.accept("the waiting box takes no answer", !PartyClient.answer(true) && PartyClient.asked() != null);
         }
         case 128 -> shoot(mc, "sl-spire-wait-scale3.png");
         case 130 -> {
            PartyClient.clear();
            PartyClient.onPrompt(new Net.Prompt(9101, Party.PROMPT_APPROVE, Party.RAID, com.sololeveling.Rank.S.ordinal(), 0, 600, "Tamsin_Vale\ncataclysm:burning_arena"));
         }
         case 148 -> shoot(mc, "sl-party-request-scale3.png");
         case 150 -> {
            PartyClient.clear();
            PartyClient.onPrompt(new Net.Prompt(9102, Party.PROMPT_JOIN, Party.GENERAL, 118, com.sololeveling.Rank.S.ordinal(), 600, "Tamsin_Vale"));
         }
         case 168 -> shoot(mc, "sl-party-join-scale3.png");
         case 170 -> {
            PartyClient.clear();
            PartyClient.onPrompt(new Net.Prompt(9103, Party.PROMPT_APPROVE, Party.CAMP, 84, 0, 600, "Tamsin_Vale\nember-frost-edge"));
         }
         case 188 -> shoot(mc, "sl-party-camp-scale3.png");
         case 192 -> {
            PartyClient.clear();
            mc.setScreen(null);
            return true;
         }
         default -> {
         }
      }
      return false;
   }

   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> {
      });
   }
}
