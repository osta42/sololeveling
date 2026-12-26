package com.sololeveling;

import com.sololeveling.Floor18City.House;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 18, the Sleeping City (docs/floors/18-sleeping-city.md). A city at night as one sees it from a window: fronts and
 * roofs, hats and coats. Its people sleep in the air over their chimneys. The same city hangs overhead, and there a small
 * lamp goes its round. In the square something stands under a cloth.
 */
public final class Floor18 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor18Passer>> passer;
   static DeferredHolder<EntityType<?>, EntityType<Floor18Vane>> vane;
   static DeferredHolder<EntityType<?>, EntityType<Floor18Gable>> gable;
   static DeferredHolder<EntityType<?>, EntityType<Floor18Watch>> watch;
   /** What the hall's lights do: bits 0 to 5 a street's windows, then these. */
   public static final int ALL_LIT = 1 << 6, ENDING = 1 << 7, BEAM = 1 << 8;
   /** The far figure's doings; below these, the corner he is at. */
   public static final int LOOKS = 10, FALLS = 11, SITS = 20, FLOATS = 21;
   /** One that hangs in the air with nothing to hold on to. */
   public static final int ADRIFT = Floor18Sleeper.ADRIFT;
   public static final int SQUARE_Z = Floor18City.SQUARE_Z;
   /** One block of the city in the lens. */
   public static final float LENS = (float)Floor18Shapes.LENS_SCALE;
   private static final int CZ = Floor18City.SQUARE_Z;
   /** Ticks into the moment, and into the end, when something happens. */
   private static final int LANDS = 380;
   private final Map<UUID, int[]> roofs = new HashMap<>();
   private final Map<UUID, Integer> yards = new HashMap<>();
   private final Map<FloorStage, City> cities = new WeakHashMap<>();

   /** What one fight remembers. */
   private static final class City {
      FloorProp hall, sleepers, cloth, dome, citadel, round, sitting;
      int lights, down, moment = -1, end = -1, waited, quiet;
      boolean sent;
      Floor18Watch watch;
   }

   public Floor18() {
      super(18);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-93, -20, -93, 93, 68, 93);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 6, 76);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(-9, 0, -24);
   }

   @Override
   protected void build(FloorCanvas canvas) {
      new Floor18Build(canvas).all();
   }

   @Override
   public int fallBelow() {
      return -14;
   }

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public boolean openVoid() {
      return true;
   }

   /** No roof and no awning is ground to be set back on. */
   @Override
   protected boolean safe(double x, double y, double z) {
      int bx = (int)Math.round(x), bz = (int)Math.round(z);
      if (z > 57 && Math.abs(x) < 12) {
         return y < 7.5;
      }
      return Floor18City.get().ground(bx, bz) && !Floor18City.get().shut(bx, bz) && y < Floor18City.level(bx, bz) + 1.0;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "sleepers", "cover" -> 200.0;
         case "watch" -> 120.0;
         case "cloth", "dome", "citadel", "washing", "window" -> 70.0;
         default -> 24.0;
      };
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      List<String> all = new ArrayList<>(List.of("hall", "sleepers", "washing", "window", "cloth", "dome", "citadel", "watch", "vane", "gable", "cover", "ring", "slate", "tether"));
      for (int i = 0; i < 6; i++) {
         all.add("passer" + i);
         all.add("hat" + i);
      }
      for (int i = 0; i < 3; i++) {
         all.add("drifter" + i);
      }
      return all;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      int n = Character.isDigit(name.charAt(name.length() - 1)) ? name.charAt(name.length() - 1) - '0' : 0;
      switch (name.replaceAll("\\d", "")) {
         case "hall" -> Floor18Shapes.hall(s);
         case "sleepers" -> Floor18Shapes.sleepers(s);
         case "washing" -> Floor18Shapes.washing(s);
         case "window" -> Floor18Shapes.window(s);
         case "cloth" -> Floor18Shapes.cloth(s);
         case "dome" -> Floor18Shapes.dome(s);
         case "citadel" -> Floor18Shapes.citadel(s);
         case "cover" -> Floor18Shapes.cover(s);
         case "ring" -> Floor18Shapes.ring(s);
         case "slate" -> Floor18Shapes.slate(s);
         case "tether" -> Floor18Shapes.tether(s);
         case "drifter" -> Floor18Shapes.drifter(s, n);
         case "hat" -> {
            s.bone("hat", "root", Sculpt.v(0, 33, 0));
            Floor18Bodies.hat(s, n);
         }
         case "passer" -> Floor18Bodies.passer(s, n);
         case "vane" -> Floor18Bodies.vane(s);
         case "gable" -> Floor18Bodies.gable(s);
         case "watch" -> Floor18Bodies.watch(s);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- pictures

   private static final double[] MOMENT_AT = {1.5, 0.3, -14}, LENS_AT = {0.8, 0.2, -27.4}, END_AT = {4, 9, -80};

   @Override
   public List<View> views() {
      List<View> all = new ArrayList<>(List.of(new View("lift", 0, 6.3, 74, 180, -2), new View("sill", 0, 6.3, 65.5, 180, 4), new View("above", 0, 0.3, -13.5, 180, -62), new View("long-street", 0, 0.3, 54, 170, -6),
         new View("canal", -23.4, 1.2, 19, -78, 14), new View("court", -41, 0.3, 9, 160, -10), new View("crooked", -47, 0.3, -22, 160, -10), new View("lamp-street", 47, 0.3, 4, 180, -6),
         new View("narrow", 22, 0.3, 7.5, 90, -8), new View("square", 0.5, 0.3, -13, 176, -14), new View("last-street", 0, 8.3, -73, 180, -6), new View("roofs", 3, 20, 12, 180, 6), new View("hanging", 4, 34, 30, 180, -12),
         new View("yard", -60, 0.3, -30, -90, -8), new View("high", 78, 48, 70, 135, 24)));
      // the house that is the wrong way up, in its row, before it is asked to move
      all.add(new View("gable-asleep", -46.5, 0.3, -31, 118, -12));
      double x = -44, z = -6;
      String[] p = {"greet", "thrust", "after-you", "adrift", "trip"}, v = {"point", "wheel", "low", "spun", "caught", "gust"}, g = {"shutters", "slates", "sit", "open", "tipped", "chimney"}, w = {"crook", "lamp", "well", "rounds", "slack", "guard", "hook"};
      int[] pa = {Floor18Passer.GREET, Floor18Passer.THRUST, Floor18Passer.AFTER_YOU, Floor18Sleeper.ADRIFT, Floor18Passer.TRIP}, pt = {16, 12, 17, 20, 15}, vt = {5, 15, 30, 12, 10, 26}, gt = {18, 14, 9, 12, 25, 18}, wt = {21, 20, 22, 20, 20, 16, 24};
      for (int i = 0; i < p.length; i++) {
         all.add(new View("passer-" + p[i], x, 0.3, z, 90, 0, pt[i], "passer", pa[i]));
      }
      for (int i = 0; i < v.length; i++) {
         all.add(new View("vane-" + v[i], x, 1.0, z, 90, 0, vt[i], "vane", Floor18Vane.POINT + i));
      }
      for (int i = 0; i < g.length; i++) {
         all.add(new View("gable-" + g[i], x, 0.3, z, 90, -8, gt[i], "gable", Floor18Gable.SHUTTERS + i));
      }
      // the moment, second by second: standing here begins it
      all.add(new View("moment-cloth", MOMENT_AT[0], MOMENT_AT[1], MOMENT_AT[2], 180, -14, 95, null, -1));
      all.add(new View("moment-citadel", 5, 0.3, -20, 164, -16, 80, null, -1));
      all.add(new View("moment-lens", LENS_AT[0], LENS_AT[1], LENS_AT[2], 180, 12, 70, null, -1));
      all.add(new View("moment-lamp", 4, 0.3, -13, 140, -58, 50, null, -1));
      all.add(new View("moment-falls", 4, 0.3, -13, 130, -36, 30, null, -1));
      all.add(new View("moment-landed", 2, 0.3, -14, 135, -12, 90, null, -1));
      for (int i = 0; i < w.length; i++) {
         all.add(new View("watch-" + w[i], x, 0.3, z, 90, -14, wt[i], "watch", Floor18Watch.CROOK + i));
      }
      // and here, the end
      all.add(new View("end-dark", END_AT[0], END_AT[1], END_AT[2], 0, 2, 190, null, -1));
      all.add(new View("end-cloth", 3, 20, 12, 180, 2, 130, null, -1));
      return all;
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      passer = FloorMob.type(18, "passer", Floor18Passer::new, 0.8F, 2.2F);
      vane = FloorMob.type(18, "vane", Floor18Vane::new, 1.4F, 1.2F);
      gable = FloorMob.type(18, "gable", Floor18Gable::new, 2.6F, 4.8F);
      watch = FloorMob.type(18, "watch", Floor18Watch::new, 1.4F, 5.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(passer.get(), FloorMob.stats(0.5, 1.0, 0.25).build());
      event.put(vane.get(), FloorMob.stats(1.0, 1.0, 0.25).build());
      event.put(gable.get(), FloorMob.stats(2.5, 1.0, 0.18).build());
      event.put(watch.get(), FloorMob.stats(3.0, 1.0, 0.24).build());
   }

   @Override
   public int enemies() {
      return 12;
   }

   private static float yaw(int face) {
      return switch (face) {
         case Floor18City.S -> 0;
         case Floor18City.W -> 90;
         case Floor18City.N -> 180;
         default -> -90;
      };
   }

   @Override
   protected void begin(FloorStage stage) {
      Floor18City town = Floor18City.get();
      town.survey();
      this.roofs.clear();
      this.yards.clear();
      City city = new City();
      this.cities.put(stage, city);
      city.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      city.sleepers = stage.prop("sleepers", 0, 0, 0, 0, 0);
      stage.prop("washing", 0, 0, 0, 0, 0);
      stage.prop("window", 0, 0, 0, 0, 0);
      city.dome = stage.prop("dome", 0, 0, CZ, 0, 0);
      city.citadel = stage.prop("citadel", 0, 3, CZ, 0, 0);
      city.cloth = stage.prop("cloth", 0, 0, CZ, 0, 0);
      city.round = stage.prop("watch", 0, 0, 0, 0, 0);

      int party = Math.max(1, stage.everyone().size());
      // 1: at a shop window, their backs to the street
      House shop = town.hatter;
      double middle = shop.door() < shop.wide / 2 ? shop.door() + 3 : shop.door() - 3;
      for (int i = 0; i < (party >= 3 ? 3 : 2); i++) {
         double u = middle + (i == 0 ? -0.8 : i == 1 ? 0.8 : 0), v = i == 2 ? -3.4 : -2.0;
         stage.add(1, passer.get(), shop.px(u, v), 0, shop.pz(u, v), yaw((shop.face + 2) % 4) + (i == 0 ? -8 : 6)).dressed(i);
      }
      // 2: in the court
      stage.add(2, vane.get(), -54, 3, -12, -60);
      stage.add(2, vane.get(), -34, 3, 5, 110);
      stage.add(2, passer.get(), -33, 0, -12, 70).dressed(3);
      // 3: in Crooked Row
      stage.add(3, gable.get(), Floor18City.PLOTS[0][0], 0, Floor18City.PLOTS[0][1], -90);
      stage.add(3, passer.get(), -47, 0, -39, 150).dressed(4);
      // 4: in Lamp Street
      stage.add(4, gable.get(), Floor18City.PLOTS[1][0], 0, Floor18City.PLOTS[1][1], 0);
      stage.add(4, vane.get(), 62, 3, -17, 40);
      if (party >= 3) {
         stage.add(4, vane.get(), 57, 0, -20, -120);
      }
      // the Night Watch, and two who come to him
      stage.owe(3);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(FloorStage stage) {
      City city = this.cities.get(stage);
      if (city == null) {
         return;
      }
      this.pictures(stage, city);
      this.weight(stage);
      this.air(stage, city);
      if (stage.age % 5 == 0) {
         this.shut(stage);
      }
      if (city.end >= 0) {
         this.ending(stage, city, city.end++);
         return;
      }
      if (stage.won) {
         return;
      }
      int down = 0;
      for (int g = 1; g <= 4; g++) {
         if (stage.down(g)) {
            down++;
            int bit = 1 << new int[] {Floor18City.LONG, Floor18City.COURT, Floor18City.CROOKED, Floor18City.LAMP}[g - 1];
            if ((city.lights & bit) == 0) {
               // the whole street wakes, and there is nobody in it
               this.lights(city, city.lights | bit);
               double[] at = new double[][] {{-14, 34}, {-44, -4}, {-48, -32}, {50, -16}}[g - 1];
               for (int i = 0; i < 5; i++) {
                  float pitch = 1.3F + 0.15F * i;
                  stage.after(1 + i, () -> stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, at[0], 5, at[1], 2.5F, pitch));
               }
            }
         }
      }
      if (city.moment < 0) {
         if (down > city.down) {
            city.down = down;
            city.round.state(down);
         }
         if (stage.down(3) && !stage.down(4)) {
            stage.wake(4);
         }
         this.idle(stage, city);
         if (down == 4) {
            city.waited++;
            if (city.waited == 100 && !stage.near(0, CZ, 20)) {
               stage.say("square");
            }
            // nobody has to come: after a minute it happens all the same
            if (stage.near(0, CZ, 20) || city.waited > 1200) {
               city.moment = 0;
            }
         }
      }
      if (city.moment >= 0 && city.moment <= LANDS) {
         this.moment(stage, city, city.moment++);
      }
      if (city.watch != null && !city.sent && (!city.watch.isAlive() || city.watch.held() <= 4)) {
         city.sent = true;
         for (int i = 0; i < 2; i++) {
            Floor18Passer late = stage.add(5, passer.get(), i * 4 - 2, 8, -74, 0);
            if (late != null) {
               late.dressed(1 + i * 4).arrives();
               late.rouse();
            }
            stage.paid();
         }
         stage.sound(SoundEvents.ENDER_DRAGON_FLAP, 0, 9, -74, 1.4F, 1.8F);
      }
      if (stage.age % 5 == 0) {
         this.shrug(stage);
      }
   }

   private void lights(City city, int lights) {
      city.lights = lights;
      city.hall.state(lights);
   }

   /** Weight is taken from everyone here, as on every floor of the void, and given back when the floor is won. */
   private void weight(FloorStage stage) {
      for (ServerPlayer player : stage.everyone()) {
         player.fallDistance = 0.0F;
         if (stage.age % 20 == 0 && !stage.won && !player.isSpectator()) {
            SpireTwists.apply(player, SpireTwists.Twist.WEIGHTLESS);
         }
      }
   }

   /** One slow breath under everything; the rattle, far overhead; motes that rise. */
   private void air(FloorStage stage, City city) {
      long time = stage.level.getGameTime();
      boolean still = city.moment >= 0 && city.moment < LANDS - 5;
      int turn = city.end > 40 ? 80 : city.moment >= LANDS ? 40 : 60;
      if (!still && time % turn == 0) {
         boolean in = time / turn % 2 == 0;
         for (ServerPlayer player : stage.everyone()) {
            player.playNotifySound(SoundEvents.BREEZE_IDLE_AIR, SoundSource.AMBIENT, 0.22F, in ? 0.6F : 0.5F);
            player.playNotifySound(SoundEvents.WOOL_STEP, SoundSource.AMBIENT, 0.3F, 0.5F);
         }
      }
      if (city.moment < 0 && stage.age % 480 == 200) {
         double[] at = Floor18City.round(city.down);
         Vec3 v = stage.world(at[0], 58, at[1]);
         Floor18Watch.rattle(stage, v.x, v.y, v.z, 4.0F);
      }
      if (stage.age % 4 == 0) {
         for (ServerPlayer player : stage.everyone()) {
            double x = player.getX() + (player.getRandom().nextDouble() - 0.5) * 16, z = player.getZ() + (player.getRandom().nextDouble() - 0.5) * 16;
            stage.level.sendParticles(player, ParticleTypes.WHITE_SMOKE, false, x, player.getY() + 0.1, z, 0, 0, 1, 0, 0.05);
            if (stage.age % 60 == 0) {
               // a feather out of a quilt, falling up
               stage.level.sendParticles(player, new DustParticleOptions(Vec3.fromRGB24(0xE3DCCB).toVector3f(), 0.9F), false, x, player.getY() + 6, z, 0, 0.1, 1, 0.1, 0.08);
            }
            double cx = stage.x(player.getX()) + (player.getRandom().nextDouble() - 0.5) * 40;
            if (stage.age % 12 == 0) {
               for (double cz = -10; cz < 28; cz += 3) {
                  if (Floor18City.canal(cx, cz) < -2) {
                     Vec3 at = stage.world(cx, -4, cz);
                     stage.level.sendParticles(player, ParticleTypes.END_ROD, false, at.x, at.y, at.z, 0, 0.2, 1, 0, 0.03);
                     break;
                  }
               }
            }
         }
      }
   }

   /** Nobody is left over: when all is quiet for too long, the nearest group comes. */
   private void idle(FloorStage stage, City city) {
      List<ServerPlayer> out = stage.hunters().stream().filter(p -> stage.z(p.getZ()) < 57).toList();
      double best = 1e9;
      int group = 0;
      for (int g = 1; g <= 4; g++) {
         for (FloorMob mob : stage.group(g)) {
            if (!mob.asleep()) {
               city.quiet = 0;
               return;
            }
            for (ServerPlayer player : out) {
               if (player.distanceToSqr(mob) < best) {
                  best = player.distanceToSqr(mob);
                  group = g;
               }
            }
         }
      }
      if (out.isEmpty()) {
         return;
      }
      if (group > 0 && ++city.quiet >= 500) {
         city.quiet = 0;
         stage.wake(group);
      }
   }

   /** A yard with no way out of it: nobody is left standing in one. */
   private void shut(FloorStage stage) {
      Floor18City town = Floor18City.get();
      for (ServerPlayer player : stage.everyone()) {
         int x = (int)Math.round(stage.x(player.getX())), z = (int)Math.round(stage.z(player.getZ()));
         if (player.isCreative() || player.isSpectator() || !player.onGround() || stage.y(player.getY()) > 2 || !town.shut(x, z)) {
            this.yards.remove(player.getUUID());
         } else if (this.yards.merge(player.getUUID(), 5, Integer::sum) >= 50) {
            this.yards.remove(player.getUUID());
            double[] to = town.out(x, z);
            Vec3 at = stage.world(to[0], Floor18City.level((int)to[0], (int)to[1]) + 0.1, to[1]);
            player.teleportTo(stage.level, at.x, at.y, at.z, player.getYRot(), player.getXRot());
            player.setDeltaMovement(Vec3.ZERO);
            stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.HOSTILE, 1.0F, 0.6F);
         }
      }
   }

   /** A house turns over in its sleep: whoever stays on one roof in a fight is set down in the street, gently. */
   private void shrug(FloorStage stage) {
      Floor18City town = Floor18City.get();
      boolean fight = false;
      for (int g = 1; g <= 5; g++) {
         fight |= stage.group(g).stream().anyMatch(m -> !m.asleep());
      }
      for (ServerPlayer player : stage.hunters()) {
         int x = (int)Math.round(stage.x(player.getX())), z = (int)Math.round(stage.z(player.getZ()));
         House house = town.house(x, z);
         int[] had = this.roofs.computeIfAbsent(player.getUUID(), k -> new int[2]);
         if (!fight || house == null || stage.y(player.getY()) < 5) {
            had[1] = 0;
            continue;
         }
         if (had[0] != house.id) {
            had[0] = house.id;
            had[1] = 0;
         }
         had[1] += player.onGround() || had[1] >= 160 ? 5 : 0;
         if (had[1] >= 160) {
            // the ridge shivers and glows
            for (int u = 0; u < house.wide; u++) {
               Vec3 at = stage.world(house.px(u, 2), 0, house.pz(u, 2));
               stage.level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(Floor18Sleeper.ORANGE).toVector3f(), 1.4F), at.x, player.getY() + 0.3, at.z, 2, 0.3, 0.1, 0.3, 0);
            }
            if (had[1] == 160 || had[1] == 175) {
               stage.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CHEST_OPEN, SoundSource.HOSTILE, 1.2F, 0.5F);
            }
         }
         if (had[1] >= 190) {
            had[1] = 100;
            player.setDeltaMovement(Floor18City.DX[house.face] * 0.85, 0.55, Floor18City.DZ[house.face] * 0.85);
            player.hurtMarked = true;
            stage.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.DECORATED_POT_HIT, SoundSource.HOSTILE, 1.4F, 0.6F);
         }
      }
   }

   /** Where the far lamp is on its round: x, z, which way he looks, and how long he has been at his corner. */
   public static double[] round(int down, double went) {
      return Floor18City.round(down, went);
   }

   // ---------------------------------------------------------------- the moment

   private void everywhere(FloorStage stage, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
      for (ServerPlayer player : stage.everyone()) {
         player.playNotifySound(sound, SoundSource.HOSTILE, volume, pitch);
      }
   }

   private void moment(FloorStage stage, City city, int t) {
      switch (t) {
         case 0 -> city.sleepers.state(1);
         case 30 -> {
            this.lights(city, city.lights | BEAM);
            stage.sound(SoundEvents.PISTON_EXTEND, 0, 30, CZ, 4.0F, 0.5F);
            stage.sound(SoundEvents.BEACON_ACTIVATE, 0, 26, CZ, 3.0F, 0.6F);
         }
         case 60 -> {
            city.dome.state(1);
            city.citadel.state(1);
            city.cloth.state(1);
            stage.sound(SoundEvents.WOOL_PLACE, 0, 5, CZ, 3.0F, 0.5F);
         }
         case 72, 90 -> stage.sound(SoundEvents.ENDER_DRAGON_FLAP, 0, 12, CZ, 1.6F, 0.5F);
         case 130 -> city.citadel.state(2);
         case 190 -> {
            city.dome.state(2);
            city.cloth.discard();
         }
         case 240 -> stage.sound(SoundEvents.IRON_DOOR_CLOSE, 0, 1, CZ + 9, 0.8F, 2.0F);
         case 280 -> {
            this.lights(city, city.lights | ALL_LIT);
            for (int i = 0; i < 4; i++) {
               float pitch = 0.8F + 0.2F * i;
               stage.after(1 + i, () -> this.everywhere(stage, SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.0F, pitch));
            }
         }
         case 310 -> {
            city.round.state(LOOKS);
            Vec3 at = stage.world(-9, 58, -24);
            Floor18Watch.rattle(stage, at.x, at.y, at.z, 4.0F);
         }
         case 330 -> {
            city.round.state(FALLS);
            stage.sound(SoundEvents.ENDER_DRAGON_FLAP, -9, 40, -24, 3.0F, 0.5F);
         }
         case LANDS -> {
            city.round.discard();
            city.sleepers.state(2);
            city.watch = stage.add(5, watch.get(), -9, 0.05, -24, 180);
            stage.paid();
            if (city.watch != null) {
               city.watch.rouse();
            }
            int[] tune = {0, 4, 7, 12, 9, 7, 4};
            for (int i = 0; i < 7; i++) {
               float pitch = (float)Math.pow(2, tune[i] / 12.0 - 0.5);
               stage.after(20 + i * 6, () -> stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0, 4, CZ, 3.0F, pitch));
            }
         }
         default -> {
            if (t > 130 && t < 182 && t % 2 == 0) {
               stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 0, 5 + (t - 130) * 0.15, CZ, 0.7F, 2.0F);
            }
            if (t >= 200 && t < 240 && (t - 200) * 17 / 40 != (t - 201) * 17 / 40) {
               stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0, 3 - (t - 200) * 0.06, CZ + 8, 1.2F, 2.0F);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the end

   @Override
   protected void won(FloorStage stage) {
      City city = this.cities.get(stage);
      if (city != null && city.end < 0) {
         city.end = 0;
      }
   }

   /** The Night Watch is done: he sits down where he is, and draws his hat over where his eyes would be. */
   void sits(FloorStage stage, double x, double y, double z, float yaw) {
      City city = this.cities.get(stage);
      if (city != null && city.sitting == null) {
         city.sitting = stage.prop("watch", x, Math.max(0, y), z, yaw, SITS);
      }
   }

   private void ending(FloorStage stage, City city, int t) {
      if (t == 0) {
         this.everywhere(stage, SoundEvents.BREEZE_IDLE_AIR, 0.6F, 0.5F);
         city.sleepers.state(3);
      }
      if (t == 70 && city.sitting != null) {
         // asleep, he rises, and a ribbon to the nearest street lamp holds him
         city.sitting.state(FLOATS);
         double x = stage.x(city.sitting.getX()), y = stage.y(city.sitting.getY()), z = stage.z(city.sitting.getZ());
         double[] lamp = null;
         for (double[] l : Floor18Shapes.lamps()) {
            if (lamp == null || Math.hypot(l[0] - x, l[2] - z) < Math.hypot(lamp[0] - x, lamp[2] - z)) {
               lamp = l;
            }
         }
         double dx = x - lamp[0], dz = z - lamp[2], dy = y + 7.0 - lamp[1] - 4.6, flat = Math.hypot(dx, dz), len = Math.sqrt(flat * flat + dy * dy);
         int pitch = (int)Math.round(Math.toDegrees(Math.atan2(dy, flat))) + 90;
         stage.prop("tether", lamp[0], lamp[1] + 4.6, lamp[2], (float)Math.toDegrees(Math.atan2(-dx, dz)), (int)Math.round(len * 10) * 1000 + pitch);
      }
      if (t == 80) {
         this.lights(city, city.lights | ALL_LIT | ENDING);
      }
      if (t >= 80 && t < 160 && t % 3 == 0) {
         this.everywhere(stage, SoundEvents.WOODEN_BUTTON_CLICK_OFF, 0.15F + (t - 80) * 0.006F, 1.2F + 0.1F * (t % 5));
      }
      if (t == 160) {
         city.citadel.state(4);
      }
      if (t == 190) {
         city.dome.state(3);
         stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0, 1, CZ + 8, 2.0F, 2.0F);
      }
      if (t == 200) {
         stage.prop("cover", 0, 0, 0, 0, 0);
      }
      if (t >= 200 && t < 350 && t % 30 == 0) {
         this.everywhere(stage, SoundEvents.WOOL_PLACE, 1.0F, 0.5F);
         this.everywhere(stage, SoundEvents.ENDER_DRAGON_FLAP, 0.25F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- only for the lead's pictures

   private void pictures(FloorStage stage, City city) {
      if (!Boolean.getBoolean("sololeveling.deepshots")) {
         return;
      }
      if (city.moment < 0 && this.stands(stage, MOMENT_AT)) {
         city.moment = 0;
      }
      if (city.end < 0 && this.stands(stage, END_AT)) {
         if (city.watch != null) {
            this.sits(stage, -9, 0, -24, 180);
            city.watch.discard();
         }
         city.end = 0;
      }
      if (city.moment >= 0 && city.moment <= LANDS && city.end < 0 && stage.won) {
         this.moment(stage, city, city.moment++);
      }
   }

   private boolean stands(FloorStage stage, double[] at) {
      return stage.everyone().stream().anyMatch(p -> p.isCreative() && Math.hypot(stage.x(p.getX()) - at[0], stage.z(p.getZ()) - at[2]) < 1.1 && Math.abs(stage.y(p.getY()) - at[1]) < 2.5);
   }
}
