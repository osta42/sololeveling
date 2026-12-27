package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.AshPlan;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GatePlan;
import com.sololeveling.GateRoll;
import com.sololeveling.SculptSkin;
import com.sololeveling.AshStage;
import com.sololeveling.Headless;
import com.sololeveling.Stage;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * A Lord of the ash in pictures without the game (tools/ash-preview.sh): one sheet for every line of its text file,
 * {@code ash/<name>.txt}. {@code act FIN 4 12 form=2 yaw=150 pitch=8 size=14 flag=1} or {@code prop pall 1 at 4 20}.
 */
public final class AshPreview {
   private static final int CELL = 420;

   public static void main(String[] args) throws Exception {
      Path root = Path.of(args[0]), here = Path.of(args[1]);
      Headless.start();
      AshPlan plan = AshPlan.lords().stream().filter(p -> p.row.name().equalsIgnoreCase(args[2])).findFirst().orElseThrow();
      AshStage.start(plan);
      Path out = root.resolve("build/gate-preview/ash-" + args[2].toLowerCase());
      Files.createDirectories(out);
      Minecraft mc = Headless.bare(Minecraft.class);
      Headless.set(Minecraft.class, null, "instance", mc);
      var renderer = Headless.bare(net.minecraft.client.renderer.GameRenderer.class);
      Headless.set(net.minecraft.client.renderer.GameRenderer.class, renderer, "mainCamera", new net.minecraft.client.Camera());
      Headless.set(Minecraft.class, mc, "gameRenderer", renderer);
      Headless.set(Minecraft.class, mc, "timer", new net.minecraft.client.DeltaTracker.Timer(20.0F, 0L, f -> f));
      FloorArt art = FloorArt.of(plan);
      GatePlan any = GatePlan.of("d4");
      Stage s = new Stage(any, GateRoll.Clear.PURGE, GateRoll.Twist.NONE, 0, false);
      FloorMob mob = AshStage.lord(s, plan);
      int n = 0;
      for (String line : Files.readAllLines(here.resolve("ash/" + args[2].toLowerCase() + ".txt"))) {
         line = line.replaceAll("#.*", "").trim();
         if (line.isEmpty() || args.length > 3 && !line.contains(args[3])) {
            continue;
         }
         String[] w = line.split("\\s+");
         float yaw = 150, pitch = 12, size = 13;
         int form = 1, flags = 0;
         List<Float> ticks = new ArrayList<>();
         List<Integer> turns = new ArrayList<>();
         float dying = -1;
         for (int i = 2; i < w.length; i++) {
            String[] kv = w[i].split("=");
            switch (kv[0]) {
               case "yaw" -> yaw = Float.parseFloat(kv[1]);
               case "pitch" -> pitch = Float.parseFloat(kv[1]);
               case "size" -> size = Float.parseFloat(kv[1]);
               case "form" -> form = Integer.parseInt(kv[1]);
               case "flag" -> flags = 1;
               case "dying" -> dying = 0;
               case "round" -> turns.addAll(List.of(180, 90, 0, 150, 30, -60));
               case "at" -> {
               }
               default -> ticks.add(Float.parseFloat(kv[0]));
            }
         }
         int cells = Math.max(ticks.size(), turns.size());
         BufferedImage sheet = new BufferedImage(CELL * Math.min(cells, 4), CELL * ((cells + 3) / 4), BufferedImage.TYPE_INT_RGB);
         Graphics2D g = sheet.createGraphics();
         for (int i = 0; i < cells; i++) {
            float t = ticks.get(Math.min(i, ticks.size() - 1)), look = turns.isEmpty() ? yaw : turns.get(i);
            PoseStack stack = new PoseStack();
            List<Raster.Face> faces;
            float[] full = {0.94F, 0.94F, 0.94F}, lamp = {1, 1, 1};
            if (w[0].equals("prop")) {
               int state = ticks.get(0).intValue();
               if (i == 0) {
                  continue;
               }
               FloorProp prop = AshStage.thing(s, plan, w[1], state, w[1].equals("ring") || w[1].equals("veil") ? 4 : 1);
               SculptSkin skin = Skins.skin(prop.shape());
               DeepArt.Pose p = new DeepArt.Pose(skin);
               stack.scale(prop.size(), prop.size(), prop.size());
               art.pose(prop, w[1], p, stack, 0, 100 + t, state, t);
               faces = Skins.faces(skin, p, stack.last().pose(), (x, y, z) -> full, lamp, full, false);
            } else {
               Stage.form(mob, form);
               Stage.flag(mob, 0, flags == 1);
               int act = AshStage.act(mob, w[1]);
               SculptSkin skin = Skins.skin(mob.fullShape());
               DeepArt.Pose p = new DeepArt.Pose(skin);
               stack.scale(mob.scale(), mob.scale(), mob.scale());
               art.pose(mob, mob.shape(), p, stack, 0, 100 + t, act, dying < 0 ? t : 20, 0, 0, dying < 0 ? 0 : t / 100);
               faces = Skins.faces(skin, p, stack.last().pose(), (x, y, z) -> full, lamp, full, false);
            }
            Raster raster = new Raster(CELL - 2, CELL - 2);
            raster.clear(0xFF9AA0A6);
            double away = size * 0.62 / Math.tan(Math.toRadians(15)), a = Math.toRadians(look), e = Math.toRadians(pitch), my = size * 0.12;
            raster.camera(Math.sin(a) * Math.cos(e) * away, my + Math.sin(e) * away, -Math.cos(a) * Math.cos(e) * away, look, pitch, 30);
            for (int x = -12; x <= 12; x++) {
               for (int z = -12; z <= 12; z++) {
                  float k = (x + z & 1) == 0 ? 0.56F : 0.6F;
                  float[] rgb = new float[12];
                  Arrays.fill(rgb, k);
                  raster.face(new Raster.Face(BlockMesh.corners(net.minecraft.core.Direction.UP, x * 2, 0, z * 2, x * 2 + 2, 0, z * 2 + 2), new float[8], rgb, new Raster.Tex(1, 1, new int[] {0xFFFFFFFF}, false), false), false);
               }
            }
            faces.forEach(f -> raster.face(f, false));
            int x = i % 4 * CELL, y = i / 4 * CELL;
            g.drawImage(raster.finish(), x, y, null);
            g.setColor(Color.BLACK);
            g.drawString(w[1] + " " + (turns.isEmpty() ? "tick " + t : "from " + look) + " form " + form, x + 8, y + 16);
         }
         String file = String.format("%02d-%s.png", ++n, w[1] + (form > 1 ? "-2" : ""));
         javax.imageio.ImageIO.write(sheet, "png", out.resolve(file).toFile());
         System.out.println(file);
      }
      if (!Skins.LACKS.isEmpty()) {
         System.out.println("bones the shape does not have: " + Skins.LACKS);
      }
      System.exit(0);
   }
}
