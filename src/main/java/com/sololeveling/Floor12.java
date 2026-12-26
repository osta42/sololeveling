package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 12, the Frozen Reservoir (docs/floors/12-frozen-reservoir.md): a black lake under icicles, a lit hospital ward
 * below the ice, and the nurse who still keeps it. White ice holds, black ice breaks ({@link Floor12Ice}).
 */
public final class Floor12 extends FloorPlan {
   private static DeferredHolder<EntityType<?>, EntityType<Floor12Skimmer>> skimmer;
   private static DeferredHolder<EntityType<?>, EntityType<Floor12Pendant>> pendant;
   private static DeferredHolder<EntityType<?>, EntityType<Floor12Burden>> burden;
   private static DeferredHolder<EntityType<?>, EntityType<Floor12Tender>> tender;
   private static final Map<FloorStage, Fight> FIGHTS = Collections.synchronizedMap(new WeakHashMap<>());
   /** Pictures are being taken: the first fight then has one of each creature standing by, since some come only later. */
   private static boolean posing = Boolean.getBoolean("sololeveling.deepshots") && System.getProperty("sololeveling.deepshots.only", "").matches(".*f12(-views)?(,.*)?$");

   /** The states of a ward lamp. */
   public static final int LIT = 0, SPARK = 1, TURNED_UP = 2, NIGHT = 3;
   /** "below" as a thing: from this state on she sinks to where the thing stands; the rest of it is where from. */
   public static final int SINKS = 1_000_000;

   public Floor12() {
      super(12);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-78, -18, -79, 78, 52, 79);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 1, 70);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -12);
   }

   @Override
   protected void build(FloorCanvas canvas) {
      Floor12Room.build(canvas);
   }

   @Override
   public int fallBelow() {
      return -7;
   }

   @Override
   public float fallCost() {
      return 0.10F;
   }

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      byte k = Floor12Ice.kind(x, z);
      return y > -0.2 && y < 3 && k != Floor12Ice.BLACK && k != Floor12Ice.SOLID && k != Floor12Ice.ROCK;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "below" -> 70;
         case "curtains", "afloat" -> 60;
         case "line", "hung" -> 14;
         default -> 24;
      };
   }

   // ---------------------------------------------------------------- shapes and creatures

   @Override
   public List<String> shapes() {
      return List.of("hall", "lamp", "curtains", "afloat", "sheet", "pane", "line", "skimmer", "pendant", "hung", "drop", "burden", "tender", "below", "hand", "print");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor12Shapes.make(name, s);
   }

   @Override
   protected void register() {
      skimmer = FloorMob.type(12, "skimmer", Floor12Skimmer::new, 1.4F, 1.1F);
      pendant = FloorMob.type(12, "pendant", Floor12Pendant::new, 1.3F, 3.2F);
      burden = FloorMob.type(12, "burden", Floor12Burden::new, 2.6F, 3.8F);
      tender = FloorMob.type(12, "tender", Floor12Tender::new, 2.6F, 4.8F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(skimmer.get(), FloorMob.stats(0.5, 1.0, 0.25).build());
      event.put(pendant.get(), FloorMob.stats(1.0, 1.0, 0.25).build());
      event.put(burden.get(), FloorMob.stats(2.5, 1.0, 0.2).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
      event.put(tender.get(), FloorMob.stats(3.0, 1.0, 0.2).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
   }

   /** Its far end was missing at 8 chunks (test T10, 2026-12-24). */
   @Override
   public int sight() {
      return 10;
   }

   @Override
   public int enemies() {
      return 12;
   }

   @Override
   public List<View> views() {
      return List.of(new View("lift", 0, 1.5, 70, 180, -4), new View("fall", 0, 1, -30, 180, -24), new View("ward", 0, 0.5, 24, 180, 88, 80, null, -1), new View("aisle", 0, 0.5, 14, 180, 42),
         new View("quay", 60, 1.5, 30, 118, 6), new View("high", 34, 34, 46, 145, 38), new View("stair", -25, 0.5, 18, 100, 2), new View("barge", 27, 1, 30, 232, 8), new View("under", 4, -6, 34, 175, 18),
         new View("panes", 13, 3.2, 34, 180, 34, 90, null, -1),
         new View("glide", 0, 0.5, 6, 180, 14, 24, "skimmer", Floor12Skimmer.GLIDE), new View("nick", 0, 0.5, 6, 180, 14, 11, "skimmer", Floor12Skimmer.NICK), new View("flipped", 0, 0.5, 6, 180, 14, 20, "skimmer", Floor12Skimmer.FLIPPED), new View("spray", 0, 0.5, 6, 180, 14, 13, "skimmer", Floor12Skimmer.SPRAY),
         new View("eight", 0, 0.5, 6, 180, 14, 44, "skimmer", Floor12Skimmer.EIGHT),
         new View("drop", -20, 0.5, 8, 180, -12, 23, "pendant", Floor12Pendant.FALL), new View("stuck", -20, 0.5, 8, 180, 4, 14, "pendant", Floor12Pendant.STUCK), new View("lance", -20, 0.5, 8, 180, 4, 15, "pendant", Floor12Pendant.LANCE),
         new View("shed", -20, 0.5, 8, 180, 0, 18, "pendant", Floor12Pendant.SHED), new View("shatter", -20, 0.5, 8, 180, 4, 32, "pendant", Floor12Pendant.SHATTER), new View("climb", -20, 0.5, 8, 180, -14, 42, "pendant", Floor12Pendant.CLIMB),
         new View("setdown", 20, 0.5, 14, 180, -4, 22, "burden", Floor12Burden.SET), new View("set", 20, 0.5, 14, 180, 0, 32, "burden", Floor12Burden.SET), new View("tongs", 20, 0.5, 14, 180, 0, 16, "burden", Floor12Burden.TONGS),
         new View("shove", 20, 0.5, 16, 180, 6, 19, "burden", Floor12Burden.SHOVE), new View("grab", 20, 0.5, 14, 180, 0, 17, "burden", Floor12Burden.GRAB), new View("shield", 20, 0.5, 16, 180, 6, 24, "burden", Floor12Burden.SHIELD), new View("hangs", 20, 1.5, 14, 180, 22, 30, "burden", Floor12Mob.DUNK),
         new View("swims", -8, 1, -4, 215, 50, 30, "tender", Floor12Tender.SWIM), new View("knock", 0, 1.5, -8, 180, 40, 40, "tender", Floor12Tender.KNOCK), new View("rise", 0, 0.5, -6, 180, -8, 12, "tender", Floor12Tender.RISE),
         new View("reach", 0, 0.5, -6, 180, -10, 17, "tender", Floor12Tender.HAND), new View("smooth", 0, 0.5, -6, 180, -6, 20, "tender", Floor12Tender.SMOOTH), new View("slab", 0, 0.5, -6, 180, -12, 23, "tender", Floor12Tender.SLAB), new View("take", 0, 0.5, -6, 180, -4, 17, "tender", Floor12Tender.TAKE),
         new View("held", 0, 0.5, -6, 180, -8, 20, "tender", Floor12Tender.HELD), new View("folds", 0, 0.5, -6, 180, -2, 9, "tender", Floor12Tender.FOLD));
   }

   // ---------------------------------------------------------------- one fight

   static Fight fight(FloorStage stage) {
      return FIGHTS.computeIfAbsent(stage, Fight::new);
   }

   private static final class Line {
      double ax, az, bx, bz;
      int born;
      Floor12Skimmer by;
      FloorProp drawn;
   }

   /** All that one fight remembers. Made anew with the stage. */
   static final class Fight {
      final FloorStage stage;
      final Floor12Ice ice;
      final RandomSource random = RandomSource.create();
      private final List<Line> lines = new ArrayList<>();
      private final FloorProp[] lamps = new FloorProp[7];
      private final FloorProp[] hung = new FloorProp[2];
      private FloorProp sheet;
      private Floor12Tender nurse;
      private final Set<UUID> sinking = new HashSet<>();
      private final Map<UUID, Integer> chilled = new HashMap<>();
      private final Map<UUID, Vec3> steps = new HashMap<>();
      private int moment = -1, quiet, speaks = 200, dims = -1;
      private boolean lesson, thirds, twoThirds, second;

      private Fight(FloorStage stage) {
         this.stage = stage;
         this.ice = new Floor12Ice(stage);
      }

      // ---------------------------------------------------------------- the ward's lamps

      void lamp(int i, int state) {
         this.lamps[i].state(state);
         for (int[] l : Floor12Room.LAMPLIGHT) {
            int level = state == SPARK ? 4 : state == NIGHT ? l[3] * 2 / 3 : l[3];
            BlockPos pos = this.stage.middle.offset(l[0], l[1], Floor12Room.bay(i) + l[2]);
            BlockState light = Floor12Room.light(level);
            if (this.stage.level.getBlockState(pos) != light) {
               this.stage.level.setBlock(pos, light, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
         }
      }

      /** The bed under this place has its sheet turned back. No other has. */
      void turnDown(double x, double z) {
         double[] best = null;
         for (int i = 0; i < 28; i++) {
            double[] b = Floor12Shapes.bed(i);
            if (best == null || Math.hypot(b[0] - x, b[1] - z) < Math.hypot(best[0] - x, best[1] - z)) {
               best = b;
            }
         }
         if (this.sheet != null) {
            this.sheet.discard();
         }
         this.sheet = this.stage.prop("sheet", best[0], Floor12Room.WARD, best[1], best[0] < 0 ? -90 : 90, 1);
         this.stage.sound(SoundEvents.WOOL_PLACE, best[0], -8, best[1], 1.4F, 0.6F);
      }

      // ---------------------------------------------------------------- lines cut in the ice

      /** A glide begins: its line is drawn as it goes. */
      void scratch(Floor12Skimmer by, double ax, double az, double bx, double bz) {
         while (this.lines.size() >= 8) {
            Line old = this.lines.removeFirst();
            old.drawn.discard();
         }
         Line line = new Line();
         line.ax = ax;
         line.az = az;
         line.bx = bx;
         line.bz = bz;
         line.born = this.stage.age;
         line.by = by;
         double length = Math.hypot(bx - ax, bz - az);
         line.drawn = this.stage.prop("line", ax, Floor12Ice.ground(ax, az), az, (float)Math.toDegrees(Math.atan2(-(bx - ax), bz - az)), (int)Math.round(length * 10)).passing(240);
         this.lines.add(line);
      }

      /** The glide is over, this far along: where its line crosses another on black ice, the pane goes. */
      void crossed(Floor12Skimmer by, double gone) {
         Line line = null;
         for (Line one : this.lines) {
            if (one.by == by) {
               line = one;
            }
         }
         if (line == null) {
            return;
         }
         double rx = line.bx - line.ax, rz = line.bz - line.az, length = Math.hypot(rx, rz);
         if (length < 0.5) {
            return;
         }
         if (gone < length - 0.4) {
            rx *= gone / length;
            rz *= gone / length;
            length = gone;
            line.bx = line.ax + rx;
            line.bz = line.az + rz;
            line.drawn.state((int)Math.round(Math.max(1, gone) * 10));
         }
         for (Line other : List.copyOf(this.lines)) {
            if (other == line) {
               continue;
            }
            double sx = other.bx - other.ax, sz = other.bz - other.az, cross = rx * sz - rz * sx;
            if (Math.abs(cross) < 1e-4) {
               continue;
            }
            double qx = other.ax - line.ax, qz = other.az - line.az, t = (qx * sz - qz * sx) / cross, u = (qx * rz - qz * rx) / cross;
            if (t * length > 0.9 && t <= 1 && u >= 0 && u <= 1) {
               int pane = Floor12Ice.pane(line.ax + rx * t, line.az + rz * t);
               if (pane < 0) {
                  continue;
               }
               if (!this.lesson && by.group() == 1) {
                  // the first is only to be seen
                  this.lesson = true;
                  boolean someone = this.stage.everyone().stream().anyMatch(p -> Floor12Ice.pane(this.stage.x(p.getX()), this.stage.z(p.getZ())) == pane);
                  if (someone) {
                     this.ice.crack(pane);
                  } else {
                     this.ice.go(pane, false);
                  }
                  this.stage.say("white");
               } else {
                  this.ice.go(pane, false);
               }
            }
         }
      }

      // ---------------------------------------------------------------- who comes when

      private ServerPlayer hunter(double x, double z, double reach) {
         ServerPlayer best = null;
         double least = reach;
         for (ServerPlayer one : this.stage.hunters()) {
            double d = Math.hypot(this.stage.x(one.getX()) - x, this.stage.z(one.getZ()) - z);
            if (d < least) {
               least = d;
               best = one;
            }
         }
         return best;
      }

      private void pendant(int group, double hangX, double hangZ) {
         ServerPlayer at = this.hunter(hangX, hangZ, 10);
         double x = at == null ? hangX : this.stage.x(at.getX()), z = at == null ? hangZ : this.stage.z(at.getZ());
         double[] to = this.ice.nearest(x, z, 14, Floor12Ice.ANY);
         if (to != null && !this.ice.may(x, z, Floor12Ice.ANY)) {
            x = to[0];
            z = to[1];
         }
         Floor12Pendant one = this.stage.add(group, pendant.get(), hangX, hang(hangX, hangZ), hangZ, this.random.nextInt(360));
         this.stage.paid();
         if (one != null) {
            one.drop(x, z);
         }
      }

      static double hang(double x, double z) {
         return Math.max(12, Floor12Hall.under(x, z) - 8.6);
      }

      private boolean asleep(int group) {
         return this.stage.group(group).stream().anyMatch(FloorMob::asleep);
      }

      private void waking() {
         FloorStage s = this.stage;
         boolean awake = this.moment >= 0 && !this.over();
         for (int g = 0; g <= 5 && !awake; g++) {
            awake = s.group(g).stream().anyMatch(m -> !m.asleep());
         }
         this.quiet = awake ? 0 : this.quiet + 5;
         // nothing has happened for long: what is next comes by itself
         boolean late = this.quiet > 900;
         if (this.asleep(1)) {
            if (late || s.everyone().stream().anyMatch(p -> s.z(p.getZ()) < 50 && Floor12Ice.lake(s.x(p.getX()), s.z(p.getZ())))) {
               s.wake(1);
               this.quiet = 0;
            }
            late = false;
         }
         if (!this.second) {
            if (s.down(1) && (late || s.near(-18, 10, 16)) || s.near(-18, 10, 9)) {
               this.second = true;
               this.quiet = 0;
               s.sound(SoundEvents.GLASS_BREAK, -18, 20, 10, 2.0F, 0.5F);
               for (int i = 0; i < 2; i++) {
                  double[] p = Floor12Hall.PERCHES[i];
                  this.hung[i].discard();
                  if (i == 0) {
                     this.pendant(2, p[0], p[1]);
                  } else {
                     s.after(30, () -> this.pendant(2, p[0], p[1]));
                  }
               }
               this.passes(1);
            }
            late = false;
         }
         if (this.asleep(3)) {
            if (late || s.near(26, -15, 24) || s.everyone().stream().anyMatch(p -> s.x(p.getX()) > 0 && s.z(p.getZ()) < -4)) {
               s.wake(3);
               this.quiet = 0;
            }
            late = false;
         }
         if (this.asleep(4)) {
            if (late || s.down(3) && s.near(-36, -26, 26)) {
               s.wake(4);
               this.quiet = 0;
               this.passes(2);
            }
            late = false;
         }
         if (this.moment < 0 && this.second && s.age > 100 && s.down(1) && s.down(2) && s.down(3) && s.down(4) && this.hung[1].isRemoved() && s.owed() <= 4) {
            if (late || s.everyone().stream().anyMatch(p -> Floor12Ice.lake(s.x(p.getX()), s.z(p.getZ())) && Math.hypot(s.x(p.getX()), s.z(p.getZ()) + 12) < 15)) {
               this.moment = 0;
            }
         }
      }

      private boolean over() {
         return this.nurse != null && !this.nurse.isAlive();
      }

      /** Something very long crosses a lamp, far off. */
      private void passes(int way) {
         this.stage.prop("below", 0, 0, 0, 0, way).passing(200);
         this.stage.after(60, () -> this.stage.sound(SoundEvents.ELDER_GUARDIAN_AMBIENT_LAND, 0, -10, -30, 2.4F, 0.5F));
      }

      // ---------------------------------------------------------------- she knocks

      private void moment() {
         int t = this.moment++;
         FloorStage s = this.stage;
         if (t == 0) {
            this.ice.hush();
            for (int i = 0; i < 7; i++) {
               this.lamp(i, SPARK);
            }
         }
         if (t == 44) {
            this.nurse = s.add(5, tender.get(), 0, Floor12Tender.DEPTH - 1.6, 50, 180);
            s.paid();
            if (this.nurse != null) {
               this.nurse.comes();
            }
         }
         if (t < 44 || this.nurse == null) {
            return;
         }
         if (!this.nurse.isAlive()) {
            this.thirds();
            this.twoThirds();
            return;
         }
         if (this.nurse.act() == Floor12Tender.COMES) {
            for (int i = 6; i >= 0; i--) {
               if (this.lamps[i].state() == SPARK && s.z(this.nurse.getZ()) < Floor12Room.bay(i) + 3) {
                  this.lamp(i, TURNED_UP);
                  s.sound(SoundEvents.COPPER_BULB_TURN_ON, 0, -9, Floor12Room.bay(i), 2.0F, 1.7F);
                  s.sound(SoundEvents.LEVER_CLICK, 0, -9, Floor12Room.bay(i), 1.6F, 1.9F);
                  // three notes, hummed, over and over
                  s.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0, -12, Floor12Room.bay(i), 1.5F, new float[] {0.53F, 0.63F, 0.56F}[i % 3]);
               }
            }
            if (t == 44 + 138) {
               this.turnDown(s.x(this.nurse.getX()), s.z(this.nurse.getZ()));
            }
         } else if (this.lamps[0].state() == SPARK || this.lamps[0].state() == TURNED_UP) {
            for (int i = 0; i < 7; i++) {
               this.lamp(i, LIT);
            }
         }
         float health = this.nurse.getHealth() / this.nurse.getMaxHealth();
         if (health < 0.667F) {
            this.thirds();
         }
         if (health < 0.334F) {
            this.twoThirds();
         }
      }

      /** Two Skimmers down the north ridge. */
      private void thirds() {
         if (!this.thirds) {
            this.thirds = true;
            for (int i = 0; i < 2; i++) {
               double[] at = this.ice.nearest(-1.5 + i * 0.4, -44 - i * 4, 12, Floor12Ice.SURE);
               this.stage.add(0, skimmer.get(), at == null ? 0 : at[0], 0, at == null ? -32 : at[1], 0);
               this.stage.paid();
            }
            this.stage.sound(SoundEvents.BREEZE_SLIDE, -2, 1, -44, 2.0F, 1.6F);
         }
      }

      private void twoThirds() {
         if (!this.twoThirds) {
            this.twoThirds = true;
            ServerPlayer at = this.hunter(0, -12, 60);
            double x = at == null ? 0 : this.stage.x(at.getX()), z = at == null ? -6 : this.stage.z(at.getZ());
            double[] to = this.ice.nearest(x, z, 20, Floor12Ice.ANY);
            this.pendant(0, to == null ? -2 : to[0], to == null ? 2 : to[1]);
         }
      }

      /** Her last blow: she lets go, the hole clears, and she sinks to the runner. */
      void tenderDown(int pane, double x, double z) {
         double lies = Math.clamp(z - 13, -36, 10);
         this.stage.after(46, () -> {
            this.stage.prop("below", 0, Floor12Room.WARD, lies, 0, SINKS + (int)Math.round(x + 80) * 1000 + (int)Math.round(z - lies + 80));
            this.ice.closeClear(pane);
            this.stage.sound(SoundEvents.AMBIENT_UNDERWATER_EXIT, x, -2, z, 1.6F, 0.5F);
         });
      }

      // ---------------------------------------------------------------- who falls in

      private void falling() {
         FloorStage s = this.stage;
         for (ServerPlayer p : s.everyone()) {
            UUID id = p.getUUID();
            double x = s.x(p.getX()), y = s.y(p.getY()), z = s.z(p.getZ());
            if (y < -1.2 && y > -8 && Floor12Ice.lake(x, z) && !p.isSpectator() && !p.getAbilities().flying) {
               if (this.sinking.add(id)) {
                  Vec3 v = p.getDeltaMovement();
                  p.setDeltaMovement(v.x * 0.3, -0.16, v.z * 0.3);
                  p.hurtMarked = true;
                  p.fallDistance = 0;
                  p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false));
                  p.playNotifySound(SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.AMBIENT, 1.0F, 0.8F);
                  s.after(6, () -> p.playNotifySound(SoundEvents.AMBIENT_UNDERWATER_LOOP, SoundSource.AMBIENT, 0.8F, 0.7F));
                  s.sound(SoundEvents.GENERIC_SPLASH, x, 0, z, 1.2F, 0.7F);
                  this.turnDown(x, z);
               }
               s.level.sendParticles(p, ParticleTypes.BUBBLE_POP, true, p.getX(), p.getY() + 1.6, p.getZ(), 2, 0.3, 0.3, 0.3, 0.01);
            } else if (y > -0.2 && this.sinking.remove(id)) {
               // out again by their own means
               p.removeEffect(MobEffects.SLOW_FALLING);
            }
            Integer cold = this.chilled.get(id);
            if (cold != null) {
               // rime at the edge of the eye, thawing
               p.setTicksFrozen(Math.min(138, cold * 2));
               if (cold <= 1) {
                  this.chilled.remove(id);
               } else {
                  this.chilled.put(id, cold - 1);
               }
            }
         }
      }

      void fell(ServerPlayer p) {
         this.sinking.remove(p.getUUID());
         p.removeEffect(MobEffects.SLOW_FALLING);
         p.playNotifySound(SoundEvents.AMBIENT_UNDERWATER_EXIT, SoundSource.AMBIENT, 1.0F, 0.9F);
         if (!this.stage.won && !p.isCreative()) {
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 4, false, false));
            this.chilled.put(p.getUUID(), 100);
         }
      }

      // ---------------------------------------------------------------- its air

      private void air() {
         FloorStage s = this.stage;
         boolean hushed = this.moment >= 0 && this.moment < 310;
         if (--this.speaks <= 0) {
            this.speaks = 400 + this.random.nextInt(600);
            if (!hushed) {
               double a = this.random.nextDouble() * Math.PI * 2, x = Math.cos(a) * 50, z = Math.sin(a) * 44;
               s.sound(this.random.nextBoolean() ? SoundEvents.BEACON_DEACTIVATE : SoundEvents.ELDER_GUARDIAN_AMBIENT_LAND, x, 0, z, 4.0F, 0.5F);
               for (int i = 0; i < 7; i++) {
                  int k = i;
                  s.after(4 + i * i / 2 + i, () -> s.sound(SoundEvents.GLASS_HIT, x * (1 - k * 0.09), 0, z * (1 - k * 0.09), 2.6F, 0.5F + k * 0.13F));
               }
            }
         }
         for (ServerPlayer p : s.everyone()) {
            double x = s.x(p.getX()), z = s.z(p.getZ());
            Vec3 last = this.steps.get(p.getUUID());
            if (last == null || last.distanceToSqr(p.position()) > 5.3) {
               this.steps.put(p.getUUID(), p.position());
               if (last != null && p.onGround() && !hushed) {
                  // one's own step, a second time, from the far wall
                  Vec3 far = p.position().add(p.getLookAngle().multiply(-9, 0, -9));
                  boolean glass = Floor12Ice.pane(x, z) >= 0;
                  s.after(12, () -> s.level.playSound(null, far.x, far.y, far.z, glass ? SoundEvents.GLASS_STEP : SoundEvents.DEEPSLATE_STEP, SoundSource.AMBIENT, 0.12F, 0.6F));
               }
            }
            if (s.age % 6 == 0) {
               s.level.sendParticles(p, ParticleTypes.SNOWFLAKE, false, p.getX(), p.getY() + 9, p.getZ(), 2, 9, 3, 9, 0.0);
            }
            if (s.age % 50 == 0) {
               Vec3 mouth = p.getEyePosition().add(p.getLookAngle().scale(0.6));
               s.level.sendParticles(ParticleTypes.CLOUD, mouth.x, mouth.y - 0.15, mouth.z, 1, 0.03, 0.02, 0.03, 0.005);
            }
            if (s.age % 10 == 0 && Math.abs(x) < 34) {
               Vec3 at = s.world((this.random.nextDouble() - 0.5) * 26, -6 - this.random.nextDouble() * 8, Math.clamp(z + (this.random.nextDouble() - 0.5) * 30, -41, 41));
               s.level.sendParticles(p, new DustParticleOptions(Vec3.fromRGB24(0xFFD98A).toVector3f(), 0.7F), true, at.x, at.y, at.z, 1, 0.4, 0.4, 0.4, 0.0);
            }
         }
         // the drain of the floor above drips into the old cuts
         if (s.age % 34 == 0) {
            Vec3 tip = s.world(40.2, Floor12Hall.under(40, -27) - 14.2, -27);
            s.level.sendParticles(ParticleTypes.FALLING_WATER, tip.x, tip.y, tip.z, 1, 0, 0, 0, 0);
            s.after(30, () -> {
               s.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 40, 0, -27, 1.6F, 0.8F);
               Vec3 at = s.world(40.2, 0.05, -27);
               s.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 5, 0.12, 0, 0.12, 0.02);
            });
         }
      }

      void tick() {
         FloorStage s = this.stage;
         this.ice.tick();
         this.falling();
         this.air();
         this.lines.removeIf(line -> s.age - line.born > 240);
         if (posing()) {
            this.pose();
         }
         if (s.won) {
            // the night lights: turned down one by one, and none goes out
            if (++this.dims % 16 == 0 && this.dims >= 80 && this.dims < 80 + 7 * 16) {
               int i = 6 - (this.dims - 80) / 16;
               this.lamp(i, NIGHT);
               s.sound(SoundEvents.LEVER_CLICK, 0, -9, Floor12Room.bay(i), 1.6F, 1.5F);
            }
            return;
         }
         if (s.age % 5 == 0) {
            this.waking();
         }
         if (this.moment >= 0) {
            this.moment();
         }
      }

      // ---------------------------------------------------------------- for pictures

      private boolean shown;

      private boolean posing() {
         return this.shown;
      }

      private void pose() {
         if (this.stage.age % 200 == 1) {
            this.ice.crack(Floor12Ice.nearestPane(10, 27));
            int p = Floor12Ice.nearestPane(17, 25);
            if (this.ice.go(p, true)) {
               this.ice.keep(p, true);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the base's calls

   @Override
   protected void begin(FloorStage stage) {
      FIGHTS.remove(stage);
      Fight f = fight(stage);
      stage.prop("hall", 0, 0, 0, 0, 0);
      stage.prop("curtains", 0, Floor12Room.WARD, 0, 0, 0);
      stage.prop("afloat", 0, 0, 0, 0, 0);
      for (int i = 0; i < 7; i++) {
         f.lamps[i] = stage.prop("lamp", 0, -8.4, Floor12Room.bay(i), 0, LIT);
         f.lamp(i, LIT);
      }
      for (int i = 0; i < 2; i++) {
         double[] p = Floor12Hall.PERCHES[i];
         f.hung[i] = stage.prop("hung", p[0], Fight.hang(p[0], p[1]), p[1], 0, 0);
      }
      // the lesson: two asleep on the ice, whose first lines will cross between them
      int pane = Floor12Ice.nearestPane(0, 36);
      double cx = Floor12Ice.MID_X[pane], cz = Floor12Ice.MID_Z[pane], a = 0;
      for (int i = 0; i < 16; i++) {
         double t = Math.PI * i / 16, x = Math.cos(t) * 4.8, z = Math.sin(t) * 4.8;
         if (f.ice.straight(cx + x, cz + z, cx - x, cz - z, Floor12Ice.ANY) && f.ice.straight(cx - z, cz + x, cx + z, cz - x, Floor12Ice.ANY) && f.ice.may(cx + x, cz + z, Floor12Ice.ANY) && f.ice.may(cx - z, cz + x, Floor12Ice.ANY)) {
            a = t;
            break;
         }
      }
      for (int i = 0; i < 2; i++) {
         double t = a + i * Math.PI / 2;
         Floor12Skimmer one = stage.add(1, skimmer.get(), cx + Math.cos(t) * 4.8, 0, cz + Math.sin(t) * 4.8, 0);
         if (one != null) {
            one.lesson(cx, cz, 1 + i * 12);
         }
      }
      stage.add(3, burden.get(), 24, 0, -8, 0);
      stage.add(3, skimmer.get(), 23, 0, -16, 0);
      stage.add(4, burden.get(), -35, 0, -25, 40);
      stage.add(4, skimmer.get(), -29, 0, -30, 20);
      stage.owe(6);
      if (posing) {
         posing = false;
         f.shown = true;
         stage.add(9, pendant.get(), -40, 0, 6, 0);
         Floor12Tender one = stage.add(9, tender.get(), 0, Floor12Tender.DEPTH, -14, 180);
         if (one != null) {
            one.form(Floor12Tender.BELOW);
         }
      }
   }

   @Override
   protected void tick(FloorStage stage) {
      fight(stage).tick();
   }

   @Override
   protected void fell(FloorStage stage, ServerPlayer player) {
      fight(stage).fell(player);
   }

   @Override
   protected void won(FloorStage stage) {
      stage.after(70, () -> {
         fight(stage).ice.clearAll();
         stage.sound(SoundEvents.BEACON_DEACTIVATE, 0, 0, -12, 3.0F, 0.6F);
      });
   }
}
