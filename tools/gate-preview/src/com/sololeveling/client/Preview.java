package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorPlan;
import com.sololeveling.FloorProp;
import com.sololeveling.GateLord;
import com.sololeveling.GatePlan;
import com.sololeveling.GateRoll;
import com.sololeveling.Headless;
import com.sololeveling.SculptProps;
import com.sololeveling.SculptSkin;
import com.sololeveling.Stage;
import com.sololeveling.Walk;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** tools/gate-preview/run.sh: a gate in pictures and checked, without the game (README.md). */
public final class Preview {
   private static final int W = 1280, H = 720;
   private static final Set<String> KINDS = Set.of("all", "check", "views", "things", "creatures", "props");
   private static GatePlan plan;
   private static FloorArt art;
   private static Path out;
   private static Say say;
   private static Set<String> what;
   private static net.minecraft.client.Camera camera;
   private static final StringBuilder REPORT = new StringBuilder();

   private static void tell(String line) {
      System.out.println(line);
      REPORT.append(line).append('\n');
   }

   /** Asked for: everything, this kind, or this one by name. */
   private static boolean asked(String kind, String name) {
      return what.contains("all") || what.contains(kind) || (kind.equals("creatures") || kind.equals("props")) && what.contains("things") || name != null && what.contains(name);
   }

   private static boolean any(String kind, java.util.Collection<String> names) {
      return asked(kind, null) || names.stream().anyMatch(what::contains);
   }

   public static void main(String[] args) throws Exception {
      long began = System.nanoTime();
      Path root = Path.of(args[0]), here = Path.of(args[1]);
      String id = args[2].toLowerCase(java.util.Locale.ROOT);
      what = new TreeSet<>(Arrays.asList((args.length > 3 ? args[3] : "all").split(",")));
      Headless.start();
      plan = GatePlan.of(id.startsWith("ash-") ? "a7" : id); // a Lord of the ash stands on a gate's stage, which is not drawn
      if (id.startsWith("ash-")) {
         com.sololeveling.Stage.ash = com.sololeveling.Stage.ash(id.substring(4));
         if (com.sololeveling.Stage.ash == null) {
            System.out.println("No Lord " + id.substring(4));
            System.exit(2);
         }
      }
      if (plan == null) {
         System.out.println("No gate " + id + ": built are " + GatePlan.gates().stream().map(p -> p.id).toList());
         System.exit(2);
      }
      out = root.resolve("build/gate-preview/" + id);
      Files.createDirectories(out);
      say = Say.read(args.length > 4 ? Path.of(args[4]) : here.resolve("gates/" + id + ".txt"));
      client();
      FloorPlan own = Stage.ash == null ? plan : Stage.ash;
      art = FloorArt.of(own);
      Map<String, EntityType<? extends FloorMob>> kinds = Stage.kinds(own);
      if (Stage.ash != null) {
         creatures(kinds);
         props(kinds);
         Skins.LACKS.forEach((shape, bones) -> tell("  the art turns, the shape has not: " + shape + ": " + String.join(", ", bones)));
         System.out.println("done: " + out);
         System.exit(0);
      }
      List<FloorPlan.View> views = new ArrayList<>(plan.views());
      views.addAll(say.views);
      for (String one : what) {
         if (!KINDS.contains(one) && !kinds.containsKey(one) && !plan.shapes().contains(one) && views.stream().noneMatch(v -> v.name().equals(one))) {
            System.out.println("No view, creature or shape \"" + one + "\": views " + views.stream().map(FloorPlan.View::name).toList() + ", creatures " + kinds.keySet() + ", shapes " + plan.shapes());
         }
      }
      if (asked("check", null)) {
         check(kinds);
      }
      if (any("views", views.stream().map(FloorPlan.View::name).toList())) {
         views(views, kinds);
      }
      if (any("creatures", kinds.keySet())) {
         creatures(kinds);
      }
      if (any("props", plan.shapes())) {
         props(kinds);
      }
      if (!Skins.LACKS.isEmpty()) {
         tell("bones the art turns that a shape does not have:");
         Skins.LACKS.forEach((shape, bones) -> tell("  " + shape + ": " + String.join(", ", bones)));
      }
      if (!BlockMesh.missing().isEmpty()) {
         tell("not found: " + BlockMesh.missing());
      }
      if (what.contains("all") || what.contains("check")) {
         Files.writeString(out.resolve("report.txt"), REPORT.toString());
      }
      System.out.println("done in " + (System.nanoTime() - began) / 1000000000L + " s: " + out);
      System.exit(0);
   }

   /** Just enough of a game window for the art to ask where the camera is. Nobody is playing, as in the picture run. */
   private static void client() {
      Minecraft mc = Headless.bare(Minecraft.class);
      Headless.set(Minecraft.class, null, "instance", mc);
      var renderer = Headless.bare(net.minecraft.client.renderer.GameRenderer.class);
      camera = new net.minecraft.client.Camera();
      Headless.set(net.minecraft.client.renderer.GameRenderer.class, renderer, "mainCamera", camera);
      Headless.set(Minecraft.class, mc, "gameRenderer", renderer);
      Headless.set(Minecraft.class, mc, "timer", new net.minecraft.client.DeltaTracker.Timer(20.0F, 0L, f -> f));
      FloorArt.shown = plan;
   }

   private static void eye(double x, double y, double z, float yaw, float pitch) {
      Class<?> c = net.minecraft.client.Camera.class;
      Headless.set(c, camera, "position", new net.minecraft.world.phys.Vec3(x, y, z));
      Headless.set(c, camera, "xRot", pitch);
      Headless.set(c, camera, "yRot", yaw);
   }

   // ---------------------------------------------------------------- the check

   private static String place(double x, double y, double z) {
      return "(" + Math.round(x) + ", " + Math.round(y) + ", " + Math.round(z) + ")";
   }

   private static void check(Map<String, EntityType<? extends FloorMob>> kinds) {
      tell("GATE " + plan.id + ", rank " + plan.rank);
      int boxes = 0;
      List<String> each = new ArrayList<>();
      for (String name : plan.shapes()) {
         int n = Stage.boxes(Stage.shape(plan, name));
         boxes += n;
         each.add(name + " " + n);
      }
      tell("boxes: " + boxes + " of " + Stage.MOST_BOXES + (boxes > Stage.MOST_BOXES ? "  TOO MANY" : "") + "  (" + String.join(", ", each) + ")");
      for (int a = 0; a < 2; a++) {
         for (GateRoll.Clear clear : GateRoll.clears(plan.rank)) {
            Stage s = new Stage(plan, clear, GateRoll.Twist.DOUBLE_ELITES, a, false);
            List<Mob> stood = new ArrayList<>(s.mobs);
            if (clear == GateRoll.Clear.HOLD) {
               for (int w = 1; w <= s.waves(); w++) {
                  s.wave(w);
               }
            }
            List<Mob> waves = new ArrayList<>(s.mobs);
            waves.removeAll(stood);
            FloorMob lord = s.lord();
            tell("");
            tell("arrangement " + a + ", " + clear + ": " + s.level.count() + " blocks of " + Stage.most(plan) + (s.level.count() > Stage.most(plan) ? "  TOO MANY" : "") + ", "
               + s.level.entities.stream().filter(e -> e instanceof FloorProp).count() + " things, " + stood.size() + " creatures" + (waves.isEmpty() ? "" : ", " + waves.size() + " in waves"));
            BlockPos entry = plan.entry();
            Walk foot = new Walk(s.level, 0.6), jump = new Walk(s.level, 1.25);
            if (!foot.from(entry.getX() + 0.5, entry.getY(), entry.getZ() + 0.5)) {
               tell("  FAULT: hunters arrive in a wall or over a hole at " + entry.toShortString());
            }
            jump.from(entry.getX() + 0.5, entry.getY(), entry.getZ() + 0.5);
            tell("  on foot from the entry: " + foot.size + " blocks of floor, with jumps " + jump.size);
            reach(foot, jump, "heart", plan.heart(), 3);
            if (clear == GateRoll.Clear.HOLD) {
               reach(foot, jump, "anchor", plan.anchor(a), 3);
            }
            reach(foot, jump, "chest", plan.chest(clear, a), 3);
            if (clear == GateRoll.Clear.PURGE && !foot.reached(plan.heart().getX() + 0.5, plan.heart().getY(), plan.heart().getZ() + 0.5, 3)) {
               Stage open = new Stage(plan, clear, GateRoll.Twist.NONE, a, false);
               open.open();
               Walk then = new Walk(open.level, 0.6), leap = new Walk(open.level, 1.25);
               then.from(entry.getX() + 0.5, entry.getY(), entry.getZ() + 0.5);
               leap.from(entry.getX() + 0.5, entry.getY(), entry.getZ() + 0.5);
               tell("  with all groups down and the way open:");
               reach(then, leap, "  heart", plan.heart(), 3);
               reach(then, leap, "  chest", plan.chest(clear, a), 3);
               open.faults.stream().filter(f -> !s.faults.contains(f)).forEach(f -> tell("    could not be run here: " + f));
            }
            Map<Integer, List<Mob>> groups = new java.util.TreeMap<>();
            for (Mob mob : s.mobs) {
               if (mob != lord) {
                  groups.computeIfAbsent(mob instanceof FloorMob one ? one.group() : -1, k -> new ArrayList<>()).add(mob);
               }
            }
            groups.forEach((group, mobs) -> {
               List<String> bad = new ArrayList<>();
               int good = 0;
               for (Mob mob : mobs) {
                  boolean on = foot.reached(mob.getX(), mob.getY(), mob.getZ(), 3);
                  if (on || mob.isNoGravity()) {
                     good++;
                  } else {
                     bad.add(name(mob) + " " + place(mob.getX() - 0.5, mob.getY(), mob.getZ() - 0.5) + (jump.reached(mob.getX(), mob.getY(), mob.getZ(), 3) ? " only with a jump" : " not at all"));
                  }
               }
               tell("  group " + group + ": " + good + " of " + mobs.size() + " can be walked to" + (bad.isEmpty() ? "" : "; " + String.join(", ", bad)));
            });
            large(s, lord);
            for (String fault : s.check()) {
               tell("  FAULT (FloorCheck): " + fault);
            }
            for (String fault : s.faults) {
               tell("  could not be run here: " + fault);
            }
         }
      }
      tell("");
   }

   private static void reach(Walk foot, Walk jump, String name, BlockPos to, int near) {
      double x = to.getX() + 0.5, y = to.getY(), z = to.getZ() + 0.5;
      tell("  " + name + " " + to.toShortString() + ": " + (foot.reached(x, y, z, near) ? "reached on foot" : jump.reached(x, y, z, near) ? "ONLY WITH A JUMP, on foot as near as " + foot.closest(to) : "NOT REACHED, as near as " + jump.closest(to)));
   }

   /** Whoever is wider than a door: free where it stands, and able to come to the heart. */
   private static void large(Stage s, FloorMob lord) {
      Set<String> seen = new TreeSet<>();
      for (Mob mob : s.mobs) {
         if (mob.getBbWidth() <= 1.2F && mob.getBbHeight() <= 2.6F || mob.isNoGravity() || !seen.add(name(mob))) {
            continue;
         }
         Walk walk = new Walk(s.level, mob.getBbWidth(), mob.getBbHeight(), Math.max(0.6, mob.maxUpStep()));
         boolean free = walk.from(mob.getX(), mob.getY(), mob.getZ());
         BlockPos heart = plan.heart(), entry = plan.entry();
         int near = 4 + (int)Math.ceil(mob.getBbWidth());
         tell(String.format("  large: %s, %.1f wide, %.1f high, from %s: %s", name(mob), mob.getBbWidth(), mob.getBbHeight(), place(mob.getX() - 0.5, mob.getY(), mob.getZ() - 0.5),
            !free ? "DOES NOT FIT THERE" : "goes over " + walk.size + " places; heart " + yes(walk, heart, near) + ", entry " + yes(walk, entry, near)));
      }
   }

   private static String yes(Walk walk, BlockPos to, int near) {
      return walk.reached(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, near) ? "yes" : "no, as near as " + walk.closest(to);
   }

   private static String name(Mob mob) {
      return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath().replaceFirst("^" + plan.code() + "_", "");
   }

   // ---------------------------------------------------------------- light and sky

   /** The lightmap's row for a place without sky, as DeepMood and the game's own gamma (at its usual half) make it. */
   private static float[][] lights() {
      float[][] all = new float[16][];
      for (int i = 0; i < 16; i++) {
         float b = i / 15.0F;
         Vector3f c = new Vector3f();
         art.light(b * b * 0.45F + b * 0.55F, 0.0F, c);
         float[] rgb = {c.x, c.y, c.z};
         for (int k = 0; k < 3; k++) {
            float v = Math.clamp(rgb[k], 0.0F, 1.0F), up = 1 - (1 - v) * (1 - v) * (1 - v) * (1 - v);
            rgb[k] = Math.clamp((v + (up - v) * 0.5F) * 0.96F + 0.75F * 0.04F, 0.0F, 1.0F);
         }
         all[i] = rgb;
      }
      return all;
   }

   /** Catches what the art's sky draws, corner by corner. */
   private static final class SkyCatch extends com.mojang.blaze3d.vertex.BufferBuilder {
      private List<float[]> points;
      private List<Integer> colours;

      private SkyCatch() {
         super(null, null, null);
      }

      @Override
      public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) {
         this.points.add(new float[] {x, y, z});
         return this;
      }

      @Override
      public com.mojang.blaze3d.vertex.VertexConsumer setColor(int argb) {
         this.colours.add(argb);
         return this;
      }

      @Override
      public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) {
         return this.setColor(a << 24 | r << 16 | g << 8 | b);
      }
   }

   private static List<Object[]> sky(float time) {
      GateSky sky = Headless.bare(GateSky.class);
      SkyCatch caught = Headless.bare(SkyCatch.class);
      caught.points = new ArrayList<>();
      caught.colours = new ArrayList<>();
      List<Object[]> all = new ArrayList<>();
      Headless.set(GateSky.class, sky, "view", new Matrix4f());
      Headless.set(GateSky.class, sky, "time", time);
      Headless.set(GateSky.class, sky, "out", caught);
      try {
         art.sky(sky);
      } catch (RuntimeException | LinkageError e) {
         once("the sky stopped: " + e);
      }
      for (int i = 0; i + 3 < caught.points.size() && i + 3 < caught.colours.size(); i += 4) {
         float[] p = new float[12];
         int[] c = new int[4];
         for (int k = 0; k < 4; k++) {
            System.arraycopy(caught.points.get(i + k), 0, p, k * 3, 3);
            c[k] = caught.colours.get(i + k);
         }
         all.add(new Object[] {p, c});
      }
      return all;
   }

   private static final Set<String> SAID = new TreeSet<>();

   private static void once(String line) {
      if (SAID.add(line)) {
         tell(line);
      }
   }

   /** Drawing goes on beside the working out, four at a time: other sessions share this PC. */
   private static final ExecutorService POOL = Executors.newFixedThreadPool(4);
   private static final ThreadLocal<Raster> SCREENS = ThreadLocal.withInitial(() -> new Raster(W, H)), CELLS = ThreadLocal.withInitial(() -> new Raster(Preview.CELL - 2, Preview.CELL - 2));

   // ---------------------------------------------------------------- views

   private static void views(List<FloorPlan.View> views, Map<String, EntityType<? extends FloorMob>> kinds) throws Exception {
      List<Future<BufferedImage>> small = new ArrayList<>();
      List<String> names = new ArrayList<>();
      for (int a = 0; a < 2; a++) {
         Stage s = null;
         BlockMesh mesh = null;
         int mood = Integer.MIN_VALUE;
         for (FloorPlan.View view : views) {
            boolean creature = view.act() >= 0 && view.creature() != null;
            // the creatures look the same in both arrangements: once is enough
            if (!asked("views", view.name()) || a == 1 && creature) {
               continue;
            }
            if (s == null) {
               s = new Stage(plan, GateRoll.Clear.PURGE, GateRoll.Twist.NONE, a, false);
               s.run(60);
            }
            FloorArt.shownMood = say.moods.getOrDefault(view.name(), 0);
            float[][] lit = lights();
            if (mesh == null || mood != FloorArt.shownMood) {
               mesh = new BlockMesh(s.level, lit);
               mood = FloorArt.shownMood;
            }
            Mob stood = creature ? stand(s, view, kinds) : null;
            Integer hall = say.halls.get(view.name());
            List<Entity> all = new ArrayList<>(s.level.entities);
            Integer was = null;
            for (Entity one : all) {
               if (hall != null && one instanceof FloorProp prop && prop.hall()) {
                  was = prop.state();
                  prop.state(hall);
                  s.level.time += 100;
               }
            }
            // the game's picture is taken from eyes this high over the place the view names
            double x = view.x() + 0.5, y = view.y() + 1.62, z = view.z() + 0.5;
            if (!s.level.getBlockState(BlockPos.containing(x, y, z)).getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) {
               tell("view " + view.name() + " of arrangement " + a + ": its camera is inside a block at " + BlockPos.containing(x, y, z).toShortString());
            }
            eye(x, y, z, view.yaw(), view.pitch());
            blind(s, view, a, x, y, z);
            int fog = art.fog();
            float near = art.fogNear(), far = art.fogFar();
            List<Object[]> sky = sky(s.level.time);
            List<Raster.Face> blocks = mesh.faces, others = new ArrayList<>();
            for (Entity one : all) {
               others.addAll(faces(s, one, mesh, lit));
            }
            String name = a + "-" + view.name();
            small.add(POOL.submit(() -> {
               Raster raster = SCREENS.get();
               raster.fog = fog;
               raster.near = near;
               raster.far = far;
               raster.clear(0xFF000000 | fog);
               raster.camera(x, y, z, view.yaw(), view.pitch(), 70);
               sky.forEach(one -> raster.sky((float[])one[0], (int[])one[1]));
               blocks.forEach(f -> raster.face(f, true));
               others.forEach(f -> raster.face(f, false));
               BufferedImage image = raster.finish();
               javax.imageio.ImageIO.write(image, "png", out.resolve("view-" + name + ".png").toFile());
               return image;
            }));
            names.add(name);
            if (stood != null) {
               s.level.entities.remove(stood);
               if (s.stage.lord() == stood) {
                  s = null;
                  mesh = null;
               }
            }
            if (was != null) {
               for (Entity one : all) {
                  if (one instanceof FloorProp prop && prop.hall()) {
                     prop.state(was);
                     s.level.time += 100;
                  }
               }
            }
         }
         if (s != null) {
            for (String fault : s.faults) {
               tell("arrangement " + a + ", could not be run here: " + fault);
            }
         }
      }
      List<BufferedImage> drawn = new ArrayList<>();
      for (var one : small) {
         drawn.add(one.get());
      }
      sheets("views", drawn, names, 480, 4);
      System.out.println(small.size() + " views drawn");
   }

   /** Says so when a thing stands right before the camera and fills the middle of the picture. */
   private static void blind(Stage s, FloorPlan.View view, int a, double x, double y, double z) {
      float[][] any = new float[16][3];
      var from = new net.minecraft.world.phys.Vec3(x, y, z);
      var look = net.minecraft.world.phys.Vec3.directionFromRotation(view.pitch(), view.yaw());
      for (Entity one : s.level.entities) {
         if (!(one instanceof FloorProp prop) || prop.shape().length() < 5) {
            continue;
         }
         for (Raster.Face f : faces(s, prop, null, any)) {
            if (hits(f.p(), from, look, 4)) {
               tell("view " + view.name() + " of arrangement " + a + ": " + prop.shape() + " stands right before its camera");
               return;
            }
         }
      }
   }

   private static boolean hits(float[] p, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 look, double most) {
      Vector3f o = from.toVector3f(), d = look.toVector3f();
      for (int i = 1; i < 3; i++) {
         float t = org.joml.Intersectionf.intersectRayTriangle(o, d, new Vector3f(p[0], p[1], p[2]), new Vector3f(p[i * 3], p[i * 3 + 1], p[i * 3 + 2]), new Vector3f(p[i * 3 + 3], p[i * 3 + 4], p[i * 3 + 5]), 1.0E-6F);
         if (t >= 0 && t < most) {
            return true;
         }
      }
      return false;
   }

   /** As the picture run stands it: some blocks before the camera, looking back, so many ticks into its act. */
   private static Mob stand(Stage s, FloorPlan.View view, Map<String, EntityType<? extends FloorMob>> kinds) {
      EntityType<? extends FloorMob> type = kinds.get(view.creature().replaceFirst("^" + plan.code() + "_", ""));
      if (type == null) {
         tell("view " + view.name() + ": no creature " + view.creature());
         return null;
      }
      FloorMob[] made = new FloorMob[1];
      s.guard("creature " + view.creature(), () -> made[0] = s.make(type));
      FloorMob mob = made[0];
      if (mob instanceof GateLord) {
         mob = s.lord() != null ? s.lord() : mob;
      }
      if (mob == null) {
         return null;
      }
      double a = Math.toRadians(view.yaw()), far = Math.max(6.0, mob.getBbWidth() + mob.getBbHeight() * 1.1);
      mob.moveTo(view.x() + 0.5 - Math.sin(a) * far, view.y(), view.z() + 0.5 + Math.cos(a) * far, view.yaw() + 180.0F, 0.0F);
      mob.yBodyRot = mob.yBodyRotO = view.yaw() + 180.0F;
      mob.show(view.act());
      s.level.time += view.after();
      mob.tickCount = 200 + view.after();
      s.level.addFreshEntity(mob);
      return mob;
   }

   private static List<Raster.Face> faces(Stage s, Entity one, BlockMesh mesh, float[][] lit) {
      if (one instanceof FloorProp prop && prop.shape().length() > 4) {
         SculptSkin skin = Skins.skin(prop.shape());
         DeepArt.Pose p = new DeepArt.Pose(skin);
         PoseStack stack = new PoseStack();
         stack.translate(prop.getX(), prop.getY(), prop.getZ());
         stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-prop.getYRot()));
         stack.scale(prop.size(), prop.size(), prop.size());
         s.guard("art of " + prop.shape(), () -> art.pose(prop, prop.shape().substring(4), p, stack, 0, 200 + s.level.time % 1000, prop.state(), prop.since(0)));
         int here = mesh == null ? 0 : Math.max(5, Math.max(mesh.light(prop.getBlockX(), prop.getBlockY(), prop.getBlockZ()), mesh.light(prop.getBlockX(), (int)Math.floor(prop.getY() + 1.2), prop.getBlockZ())));
         return Skins.faces(skin, p, stack.last().pose(), (x, y, z) -> lit[mesh != null && prop.hall() ? Math.max(6, mesh.light((int)Math.floor(x), (int)Math.floor(y), (int)Math.floor(z))) : here], lit[15], lit[9],
            prop.hall());
      }
      if (one instanceof FloorMob mob && !mob.isInvisible()) {
         SculptSkin skin = Skins.skin(mob.fullShape());
         DeepArt.Pose p = new DeepArt.Pose(skin);
         PoseStack stack = new PoseStack();
         stack.translate(mob.getX(), mob.getY(), mob.getZ());
         pose(s, mob, p, stack, mob.tickCount + 200, mob.act(), mob.acting(0), 0, 0, 0);
         int here = Math.max(6, mesh.light(mob.getBlockX(), (int)Math.floor(mob.getEyeY()), mob.getBlockZ()));
         return Skins.faces(skin, p, stack.last().pose(), (x, y, z) -> lit[here], lit[15], lit[9], false);
      }
      return List.of();
   }

   private static boolean pose(Stage s, FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-mob.yBodyRot));
      stack.scale(mob.scale(), mob.scale(), mob.scale());
      return s.guard("art of " + mob.fullShape() + ", act " + act, () -> art.pose(mob, mob.shape(), p, stack, 0, age, act, t, walk, step, dying));
   }

   private static void sheets(String name, List<BufferedImage> all, List<String> names, int wide, int across) throws Exception {
      if (all.size() < 2) {
         return;
      }
      int high = wide * H / W + 18, page = 0;
      for (int from = 0; from < all.size(); from += across * 5) {
         int n = Math.min(all.size() - from, across * 5), rows = (n + across - 1) / across;
         BufferedImage sheet = new BufferedImage(wide * Math.min(n, across), high * rows, BufferedImage.TYPE_INT_RGB);
         Graphics2D g = pen(sheet);
         for (int i = 0; i < n; i++) {
            int x = i % across * wide, y = i / across * high;
            g.drawImage(all.get(from + i), x, y + 18, wide - 2, high - 20, null);
            g.setColor(Color.WHITE);
            g.drawString(names.get(from + i), x + 4, y + 14);
         }
         javax.imageio.ImageIO.write(sheet, "png", out.resolve(name + "-sheet" + (page++ == 0 ? "" : page) + ".png").toFile());
      }
   }

   private static Graphics2D pen(BufferedImage image) {
      Graphics2D g = image.createGraphics();
      g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
      return g;
   }

   // ---------------------------------------------------------------- strips

   /** One small picture of a strip: what it says, and its faces. */
   private record Cell(String words, List<Raster.Face> faces, float yaw, float pitch, boolean failed) {
   }

   /** The creature being drawn, at rest: what its other pages are measured by. */
   private static float[] body0;
   private static final int CELL = 240, LEFT = 110;
   private static final float[] FULL = {0.94F, 0.94F, 0.94F}, LAMP = {1, 1, 1};

   /** Acts of a kind of creature: every whole number of at least ten its own class and those above it give a name. */
   private static Map<Integer, String> acts(Class<?> kind) {
      Map<Integer, String> all = new java.util.TreeMap<>();
      for (Class<?> c = kind; c != null && c != FloorMob.class && c != GateLord.class; c = c.getSuperclass()) {
         for (var f : c.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Modifier.isFinal(f.getModifiers()) && f.getType() == int.class) {
               try {
                  f.setAccessible(true);
                  int n = f.getInt(null);
                  if (n >= FloorMob.FIRST && n < GateLord.TURN) {
                     all.merge(n, f.getName(), (x, y) -> x + "/" + y);
                  }
               } catch (ReflectiveOperationException e) {
                  // left out
               }
            }
         }
      }
      return all;
   }

   private static void creatures(Map<String, EntityType<? extends FloorMob>> kinds) throws Exception {
      Stage s = new Stage(plan, GateRoll.Clear.PURGE, GateRoll.Twist.NONE, 0, false);
      FloorArt.shownMood = 0;
      for (var e : kinds.entrySet()) {
         if (!asked("creatures", e.getKey())) {
            continue;
         }
         FloorMob[] made = new FloorMob[1];
         if (!s.guard("creature " + e.getKey(), () -> made[0] = s.make(e.getValue()))) {
            continue;
         }
         FloorMob mob = made[0];
         mob.moveTo(0.5, 0, 0.5, 0, 0);
         mob.yBodyRot = mob.yBodyRotO = 0;
         List<String> titles = new ArrayList<>();
         List<List<Cell>> rows = new ArrayList<>();
         titles.add("rest");
         rows.add(List.of(cell(s, mob, "front", 0, 0, 0, 0, 0, 180, 4), cell(s, mob, "side", 0, 0, 0, 0, 0, 90, 4), cell(s, mob, "back", 0, 0, 0, 0, 0, 0, 4), cell(s, mob, "from above", 0, 0, 0, 0, 0, 150, 55),
            cell(s, mob, "20 later", 0, 20, 0, 0, 0, 150, 8)));
         titles.add("walking");
         List<Cell> walk = new ArrayList<>();
         for (int i = 0; i < 6; i++) {
            walk.add(cell(s, mob, "step " + i + "/6", 0, i * 4, 0.8F, (float)(i * Math.PI / 3), 0, 120, 6));
         }
         rows.add(walk);
         titles.add("waking");
         List<Cell> wake = new ArrayList<>(List.of(cell(s, mob, "asleep", FloorMob.SLEEP, 40, 0, 0, 0, 150, 8)));
         wake.addAll(strip(s, mob, FloorMob.WAKE, mob instanceof GateLord ? new int[] {0, 10, 20, 30, 40, 49} : new int[] {0, 4, 8, 12, 16, 19}));
         rows.add(wake);
         titles.add("reeling");
         rows.add(strip(s, mob, FloorMob.REEL, new int[] {0, 3, 6, 10, 15, 20}));
         if (mob instanceof GateLord) {
            for (int phase = 2; phase <= plan.phases(false); phase++) {
               Stage.form(mob, phase);
               titles.add("to phase " + phase);
               rows.add(strip(s, mob, GateLord.TURN, new int[] {0, 10, 20, 30, 40, 49}));
            }
            Stage.form(mob, 1);
         }
         Map<Integer, String> named = acts(mob.getClass());
         List<Say.Act> told = say.acts.get(e.getKey());
         if (told != null) {
            for (Say.Act one : told) {
               Integer n = one.name().matches("\\d+") ? Integer.valueOf(one.name())
                  : named.entrySet().stream().filter(k -> Arrays.asList(k.getValue().split("/")).contains(one.name())).map(Map.Entry::getKey).findFirst().orElse(null);
               if (n == null) {
                  tell(e.getKey() + ": no act " + one.name() + " among " + named.values());
                  continue;
               }
               one.flags().keySet().forEach(bit -> Stage.flag(mob, bit, true));
               int form = mob.form();
               if (one.form() > 0) {
                  Stage.form(mob, one.form());
               }
               titles.add(named.getOrDefault(n, "act") + " " + n + (one.form() > 0 ? " form " + one.form() : "") + (one.flags().isEmpty() ? "" : " flag " + one.flags().keySet()));
               rows.add(strip(s, mob, n, one.ticks().length > 0 ? one.ticks() : usual(e.getKey(), n)));
               Stage.form(mob, form);
               one.flags().keySet().forEach(bit -> Stage.flag(mob, bit, false));
            }
         } else {
            for (FloorPlan.View view : plan.views()) {
               if (view.act() >= FloorMob.FIRST && e.getKey().equals(view.creature())) {
                  named.putIfAbsent(view.act(), view.name());
               }
            }
            for (var act : named.entrySet()) {
               titles.add(act.getValue() + " " + act.getKey());
               rows.add(strip(s, mob, act.getKey(), usual(e.getKey(), act.getKey())));
            }
         }
         titles.add("dying");
         List<Cell> dying = new ArrayList<>();
         for (float d : new float[] {0.05F, 0.2F, 0.4F, 0.6F, 0.8F, 0.98F}) {
            mob.deathTime = Math.max(1, Math.round(d * mob.deathLasts()));
            dying.add(cell(s, mob, Math.round(d * 100) + "%", 0, d * mob.deathLasts(), 0, 0, d, 150, 8));
         }
         mob.deathTime = 0;
         rows.add(dying);
         body0 = bounds(rows.get(0).get(0).faces);
         for (int from = 0, page = 1; from < rows.size(); from += 7, page++) {
            int to = Math.min(rows.size(), from + 7);
            draw("creature-" + e.getKey() + (page == 1 ? "" : "-" + page), e.getKey() + "   (" + mob.getBbWidth() + " wide, " + mob.getBbHeight() + " high, drawn at " + mob.scale() + ")", titles.subList(from, to), rows.subList(from, to));
         }
         body0 = null;
         mob.discard();
      }
      s.faults.forEach(f -> tell("could not be run here: " + f));
   }

   /** Ticks to look at an act: the one the gate's own view picked is always among them. */
   private static int[] usual(String creature, int act) {
      Set<Integer> all = new TreeSet<>(List.of(4, 10, 16, 24, 36, 56));
      for (FloorPlan.View view : plan.views()) {
         if (view.act() == act && creature.equals(view.creature())) {
            all.add(view.after());
         }
      }
      return all.stream().mapToInt(i -> i).toArray();
   }

   private static List<Cell> strip(Stage s, FloorMob mob, int act, int[] ticks) {
      List<Cell> all = new ArrayList<>();
      for (int t : ticks) {
         all.add(cell(s, mob, "tick " + t, act, t, 0, 0, 0, 150, 8));
      }
      return all;
   }

   private static Cell cell(Stage s, FloorMob mob, String words, int act, float t, float walk, float step, float dying, float yaw, float pitch) {
      s.guard("act", () -> mob.show(act));
      s.level.time += (long)t;
      mob.tickCount = 100 + (int)t;
      SculptSkin skin = Skins.skin(mob.fullShape());
      DeepArt.Pose p = new DeepArt.Pose(skin);
      PoseStack stack = new PoseStack();
      eye(6, 4, 14, 150, 8);
      boolean good = pose(s, mob, p, stack, 100 + t, act, t, walk, step, dying);
      return new Cell(words, Skins.faces(skin, p, stack.last().pose(), (x, y, z) -> FULL, LAMP, FULL, false), yaw, pitch, !good);
   }

   private static void props(Map<String, EntityType<? extends FloorMob>> kinds) throws Exception {
      Stage s = new Stage(plan, GateRoll.Clear.PURGE, GateRoll.Twist.NONE, 0, false);
      Set<String> bodies = new TreeSet<>();
      for (var type : kinds.values()) {
         s.guard("creature", () -> {
            FloorMob mob = s.make(type);
            bodies.add(mob.shape());
         });
      }
      Map<String, Set<Integer>> used = new LinkedHashMap<>();
      for (Entity one : s.level.entities) {
         if (one instanceof FloorProp prop && prop.shape().length() > 4) {
            used.computeIfAbsent(prop.shape().substring(4), k -> new TreeSet<>()).add(prop.state());
         }
      }
      List<String> titles = new ArrayList<>();
      List<List<Cell>> rows = new ArrayList<>();
      int page = 0;
      List<String> names = (Stage.ash == null ? plan.shapes() : new ArrayList<>(say.props.keySet())).stream().filter(n -> asked("props", n) && (what.contains(n) || !n.equals("hall") && (!bodies.contains(n) || used.containsKey(n) || say.props.containsKey(n)))).toList();
      for (String name : names) {
         Say.Prop told = say.props.get(name);
         Set<Integer> states = new TreeSet<>();
         if (told != null) {
            Arrays.stream(told.states()).forEach(states::add);
         } else {
            states.addAll(List.of(0, 1, 2));
            used.getOrDefault(name, Set.of()).stream().limit(4).forEach(states::add);
         }
         int[] ticks = told != null && told.ticks().length > 0 ? told.ticks() : new int[] {2, 12, 200};
         List<Cell> row = new ArrayList<>();
         for (int state : states) {
            for (int t : ticks) {
               s.level.time += 1000;
               FloorProp prop = s.thing(name, 0, 0, 0, state);
               s.level.time += t;
               prop.tickCount = 100 + t;
               SculptSkin skin = Skins.skin(prop.shape());
               DeepArt.Pose p = new DeepArt.Pose(skin);
               PoseStack stack = new PoseStack();
               eye(6, 4, 14, 150, 8);
               boolean good = s.guard("art of " + prop.shape() + ", state " + state, () -> art.pose(prop, name, p, stack, 0, 100 + t, state, t));
               row.add(new Cell("state " + state + ", tick " + t, Skins.faces(skin, p, stack.last().pose(), (x, y, z) -> FULL, LAMP, FULL, false), 150, 14, !good));
               s.level.entities.remove(prop);
            }
         }
         for (int from = 0; from < row.size(); from += 9) {
            titles.add(name);
            rows.add(row.subList(from, Math.min(row.size(), from + 9)));
         }
         if (rows.size() >= 8 || name.equals(names.getLast())) {
            draw("props" + (++page), "things of " + plan.id, titles, rows);
            titles.clear();
            rows.clear();
         }
      }
      s.faults.forEach(f -> tell("could not be run here: " + f));
   }

   /** Lowest and highest corner of what is seen, leaving out the few faces farthest out (sparks, a thrown chain). */
   private static float[] bounds(List<Raster.Face> faces) {
      float[] b = {1.0E6F, 1.0E6F, 1.0E6F, -1.0E6F, -1.0E6F, -1.0E6F};
      for (Raster.Face f : faces) {
         float dx = f.p()[0] - f.p()[6], dy = f.p()[1] - f.p()[7], dz = f.p()[2] - f.p()[8];
         if (dx * dx + dy * dy + dz * dz < 1.0E-6F) {
            continue;
         }
         for (int i = 0; i < 12; i++) {
            b[i % 3] = Math.min(b[i % 3], f.p()[i]);
            b[3 + i % 3] = Math.max(b[3 + i % 3], f.p()[i]);
         }
      }
      return b[0] > b[3] ? new float[] {-1, 0, -1, 1, 2, 1} : b;
   }

   /** Rows of small pictures; in a row all are seen from equally far, so growth and leaps show. */
   private static void draw(String file, String head, List<String> titles, List<List<Cell>> rows) throws Exception {
      int most = rows.stream().mapToInt(List::size).max().orElse(1);
      BufferedImage sheet = new BufferedImage(LEFT + most * CELL, 26 + rows.size() * CELL, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = pen(sheet);
      g.setColor(new Color(0x20242B));
      g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
      g.setColor(Color.WHITE);
      g.drawString(head, 6, 18);
      float[] rest = body0 == null ? bounds(rows.get(0).get(0).faces) : body0;
      double usual = Math.max(rest[4] - rest[1], Math.max(rest[3] - rest[0], rest[5] - rest[2]));
      List<Runnable> put = new ArrayList<>();
      for (int r = 0; r < rows.size(); r++) {
         g.setColor(Color.WHITE);
         int line = 0;
         for (String word : titles.get(r).split("(?<=/)| ")) {
            g.drawString(word, 6, 26 + r * CELL + 20 + 16 * line++);
         }
         float[] all = {1.0E6F, 1.0E6F, 1.0E6F, -1.0E6F, -1.0E6F, -1.0E6F};
         for (Cell c : rows.get(r)) {
            float[] b = bounds(c.faces);
            for (int i = 0; i < 3; i++) {
               all[i] = Math.min(all[i], b[i]);
               all[3 + i] = Math.max(all[3 + i], b[3 + i]);
            }
         }
         boolean body = file.startsWith("creature");
         if (body) {
            // what has sunk into the ground is not seen, as in the game
            all[1] = Math.max(all[1], -0.1F * (float)usual);
            all[4] = Math.max(all[4], all[1] + 0.5F * (float)usual);
         }
         float floor = body ? -0.02F : Math.min(0, all[1]) - 0.02F;
         double cx = (all[0] + all[3]) / 2, cy = (all[1] + all[4]) / 2, cz = (all[2] + all[5]) / 2, size = Math.max(all[4] - all[1], Math.hypot(all[3] - all[0], all[5] - all[2]) * 0.8);
         if (body) {
            // a blow that reaches across the room must not make its striker a speck
            double limit = usual * 2.6;
            if (size > limit) {
               size = limit;
               cx = (rest[0] + rest[3]) / 2;
               cy = Math.clamp(cy, rest[1], rest[4] + usual * 0.4);
               cz = (rest[2] + rest[5]) / 2;
            }
         }
         for (int i = 0; i < rows.get(r).size(); i++) {
            Cell c = rows.get(r).get(i);
            double away = size * 0.62 / Math.tan(Math.toRadians(15)), a = Math.toRadians(c.yaw), e = Math.toRadians(c.pitch);
            double mx = cx, my = cy, mz = cz, wide = size;
            Future<BufferedImage> image = POOL.submit(() -> {
               Raster raster = CELLS.get();
               raster.clear(0xFF4A525E);
               raster.camera(mx + Math.sin(a) * Math.cos(e) * away, my + Math.sin(e) * away, mz - Math.cos(a) * Math.cos(e) * away, c.yaw, c.pitch,  30);
               ground(raster, mx, mz, wide, floor);
               c.faces.forEach(f -> raster.face(f, false));
               return raster.finish();
            });
            int x = LEFT + i * CELL, y = 26 + r * CELL;
            put.add(() -> {
               try {
                  g.drawImage(image.get(), x, y, null);
               } catch (InterruptedException | java.util.concurrent.ExecutionException oops) {
                  throw new IllegalStateException(oops);
               }
               g.setColor(c.failed ? new Color(0xFF6060) : Color.WHITE);
            g.drawString(c.words + (c.failed ? " (art stopped)" : ""), x + 5, y + 15);
            });
         }
      }
      put.forEach(Runnable::run);
      javax.imageio.ImageIO.write(sheet, "png", out.resolve(file + ".png").toFile());
      System.out.println(file + ".png");
   }

   private static final Raster.Tex PLAIN = new Raster.Tex(1, 1, new int[] {0xFFFFFFFF}, false);

   /** Squares of a block (of more, for what is huge) at the height of its feet. */
   private static void ground(Raster raster, double cx, double cz, double size, float y) {
      int tile = (int)Math.max(1, Math.ceil(size / 14)), reach = (int)Math.ceil(size * 2.6 / tile);
      int bx = (int)Math.floor(cx / tile), bz = (int)Math.floor(cz / tile);
      for (int x = bx - reach; x <= bx + reach; x++) {
         for (int z = bz - reach; z <= bz + reach; z++) {
            float k = (x + z & 1) == 0 ? 0.36F : 0.42F;
            float[] rgb = new float[12];
            Arrays.fill(rgb, k);
            raster.face(new Raster.Face(BlockMesh.corners(net.minecraft.core.Direction.UP, x * tile, y, z * tile, (x + 1) * tile, y, (z + 1) * tile), new float[8], rgb, PLAIN, false), false);
         }
      }
   }
}
