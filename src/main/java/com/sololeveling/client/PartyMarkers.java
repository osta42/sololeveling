package com.sololeveling.client;

import com.sololeveling.Net;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Where the other party members are: a small diamond in the member's rank colour over their head, with their name and
 * the distance, drawn on the HUD so that walls and distance do not hide it. A member close by has no marker (they can
 * be seen), a fallen one is marked red, and one in another world or off the edge of the view has none.
 *
 * <p>A member the client can see is followed exactly; one further away than the game shows players is placed where the
 * server last said they stand (once a second).
 */
final class PartyMarkers {
   /** Nearer than this the marker is gone, and it fades in over the next few blocks. */
   static final double HIDE = 6.0;
   static final double FULL = 12.0;
   /** How far above a hunter's feet the marker floats when only their place is known. */
   private static final double ABOVE = 2.75;

   /** One marker: where on the screen (0 to 1 across and down), who, how far and how strongly drawn. */
   record Mark(float sx, float sy, Net.PartyState.Member member, int blocks, float alpha) {
   }

   private static final List<Mark> MARKS = new ArrayList<>();
   private static final Matrix4f VIEW = new Matrix4f();
   private static final Matrix4f PROJECTION = new Matrix4f();

   private PartyMarkers() {
   }

   /** After the world is drawn its camera is known: every member's place is turned into a place on the screen. */
   static void onStage(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
         return;
      }
      MARKS.clear();
      Minecraft mc = Minecraft.getInstance();
      Net.PartyState state = PartyClient.state;
      if (state.id() == 0 || mc.player == null || mc.level == null) {
         return;
      }
      VIEW.set(event.getModelViewMatrix());
      PROJECTION.set(event.getProjectionMatrix());
      Vec3 camera = event.getCamera().getPosition();
      float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
      Vec3 self = mc.player.getPosition(partial);
      for (Net.PartyState.Member member : state.members()) {
         if (member.id().equals(mc.player.getUUID()) || !member.is(Net.PartyState.ONLINE) || !member.is(Net.PartyState.SAME_WORLD)) {
            continue;
         }
         Player seen = mc.level.getPlayerByUUID(member.id());
         Vec3 feet = seen != null ? seen.getPosition(partial) : new Vec3(member.x() + 0.5, member.y(), member.z() + 0.5);
         double blocks = feet.distanceTo(self);
         if (blocks < HIDE) {
            continue;
         }
         Mark mark = project(camera, feet.add(0.0, seen != null ? seen.getBbHeight() + 0.95 : ABOVE, 0.0), member, blocks);
         if (mark != null) {
            MARKS.add(mark);
         }
      }
   }

   /** The place on the screen of a point in the world, or null when it is behind the camera or outside the view. */
   static Mark project(Vec3 camera, Vec3 point, Net.PartyState.Member member, double blocks) {
      Vector4f v = new Vector4f((float)(point.x - camera.x), (float)(point.y - camera.y), (float)(point.z - camera.z), 1.0F);
      VIEW.transform(v);
      PROJECTION.transform(v);
      if (v.w <= 0.05F) {
         return null;
      }
      float sx = v.x / v.w * 0.5F + 0.5F;
      float sy = 0.5F - v.y / v.w * 0.5F;
      if (sx < 0.02F || sx > 0.98F || sy < 0.03F || sy > 0.97F) {
         return null;
      }
      float alpha = (float)Math.clamp((blocks - HIDE) / (FULL - HIDE), 0.0, 1.0);
      return new Mark(sx, sy, member, (int)Math.round(blocks), alpha);
   }

   /** Draws the markers worked out for this frame. Nothing while a screen is open or the HUD is hidden. */
   static void render(GuiGraphics g, Minecraft mc) {
      if (MARKS.isEmpty() || mc.screen != null || mc.options.hideGui) {
         return;
      }
      if (PartyClient.state.id() == 0) {
         MARKS.clear();
         return;
      }
      Font font = mc.font;
      for (Mark mark : MARKS) {
         draw(g, font, Math.round(mark.sx() * g.guiWidth()), Math.round(mark.sy() * g.guiHeight()), mark);
      }
      // text is drawn late unless told otherwise: without this a marker's name shows through the boxes drawn after it
      g.flush();
   }

   static void draw(GuiGraphics g, Font font, int x, int y, Mark mark) {
      Net.PartyState.Member member = mark.member();
      boolean down = member.is(Net.PartyState.DOWN);
      int a = Math.round(0xE0 * mark.alpha());
      if (a < 0x10) {
         return;
      }
      int color = Ui.alpha(down ? PartyClient.RED : PartyClient.rank(member.rank()).color, a);
      int dark = Ui.alpha(0xFF030A16, a);
      // a diamond, 9 wide, with a dark rim so it reads against sky and stone alike
      for (int i = 0; i <= 5; i++) {
         int half = i <= 2 ? i + 2 : 7 - i;
         g.fill(x - half, y - 5 + i * 2, x + half + 1, y - 3 + i * 2, dark);
      }
      for (int i = 0; i < 5; i++) {
         int half = i <= 2 ? i : 4 - i;
         g.fill(x - half, y - 3 + i * 2 - 1, x + half + 1, y - 3 + i * 2 + 1, color);
      }
      g.fill(x, y - 1, x + 1, y + 1, Ui.alpha(0xFFFFFFFF, a));
      Component line = down ? Component.translatable("gui.solo_leveling.party.fallen") : Component.translatable("hud.solo_leveling.hunt.distance", mark.blocks());
      String name = member.name();
      if (font.width(name) > 80) {
         name = font.plainSubstrByWidth(name, 80 - font.width("..")) + "..";
      }
      int text = Ui.alpha(Ui.TEXT, a);
      g.drawString(font, name, x - font.width(name) / 2, y + 9, text, true);
      g.drawString(font, line, x - font.width(line) / 2, y + 19, down ? color : Ui.alpha(Ui.DIM, a), true);
   }
}
