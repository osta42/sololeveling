package com.sololeveling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate a3, The Unspent Hour (docs/gates/a3-unspent-hour.md): an hourglass as big as a hill, standing in one afternoon that
 * does not pass, and Meridian, who turns it over whenever the sand below is too much. The place is {@link GateA3Glass},
 * what it does {@link GateA3Sand}, its shapes {@link GateA3Shapes}.
 */
public final class GateA3 extends GatePlan {
   /** On a boss of the pack that stands in the side way of a red gate. */
   static final String GUEST = "sololeveling.ga3guest";
   private static final int SIDE = 7;

   static DeferredHolder<EntityType<?>, EntityType<GateA3Creatures.Minute>> minute;
   static DeferredHolder<EntityType<?>, EntityType<GateA3Creatures.Drift>> drift;
   static DeferredHolder<EntityType<?>, EntityType<GateA3Creatures.Gnomon>> gnomon;
   static DeferredHolder<EntityType<?>, EntityType<GateA3Creatures.OldPendulum>> pendulum;
   static DeferredHolder<EntityType<?>, EntityType<GateA3Creatures.Unwinder>> unwinder;
   static DeferredHolder<EntityType<?>, EntityType<GateA3Meridian>> meridian;

   /** What one fight remembers beside its sand. */
   private static final class Run {
      FloorProp anchor, timer;
      int found = -1, quiet, wonAt = -1, shift, climbed;
      boolean opened;
      Mob guest;
      Vec3 guestAt;
      final Map<Integer, Integer> size = new HashMap<>();
      final FloorMob[][] elites = new FloorMob[2][2];
   }

   private static final Map<GateStage, Run> RUNS = new StageMap<>();

   public GateA3() {
      super("a3", 0xFFDC98);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:clock", 4, 8), GateSpoils.e("minecraft:smooth_sandstone", 48, 64), GateSpoils.e("supplementaries:hourglass", 1, 2));
   }

   private static Run run(GateStage stage) {
      return RUNS.computeIfAbsent(stage, s -> new Run());
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-82, -20, -82, 82, 190, 90);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 6, 78);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 34);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, 44);
   }

   @Override
   protected void build(FloorCanvas c, int arrangement) {
      GateA3Glass.build(c, arrangement);
   }

   @Override
   public int fallBelow() {
      return -18;
   }

   @Override
   protected int fallBelow(GateStage stage) {
      // in the upper bulb the neck has swallowed whoever is under it
      return stage.mood() == GateA3Sand.OVER ? 101 : this.fallBelow();
   }

   @Override
   public float fallCost() {
      return 0.10F;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      double r = Math.hypot(x, z);
      return switch (stage.mood()) {
         case GateA3Sand.OVER -> y > 112 && r > GateA3Glass.EDGES[GateA3Sand.of(stage).edge] + 2 && r < 46;
         case GateA3Sand.OVER_GOES, GateA3Sand.BACK_GOES -> false;
         default -> y > -16 && y < 60;
      };
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return switch (stage.mood()) {
         case GateA3Sand.OVER -> new BlockPos(0, GateA3Glass.BOWL, 41);
         case GateA3Sand.BARE, GateA3Sand.SPIN, GateA3Sand.ENDS -> new BlockPos(0, 0, 38);
         default -> this.entry();
      };
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      // the Sill, and nothing else: a hole dug in the way in could shut the party out
      return place.getZ() < 66 || place.getY() > 40;
   }

   @Override
   public double lordReach() {
      return 18.0;
   }

   @Override
   public int sight() {
      return 12;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.WAXED_CUT_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return GateA3Sand.dust();
   }

   /** Twice a minute, for a second, what leaks out of the stone falls up. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      if (now % 600 < 24) {
         for (int i = 0; i < 26; i++) {
            double z = (level.random.nextDouble() * 2 - 1) * ring * .7;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), at.x, at.y - ring + level.random.nextDouble() * ring, at.z + z, 0, 0, 1, 0, .6);
         }
         if (now % 600 < 5) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.SAND_FALL, SoundSource.HOSTILE, 1.0F, 1.6F);
         }
      }
   }

   /** Sand has run out over the pavement at its foot, on both sides. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int reach = (int)Math.ceil(ring);
      for (int dx = -3; dx <= 4; dx++) {
         for (int dz = -reach; dz <= reach; dz++) {
            double h = 1.7 - Math.hypot((dx - .5) / 1.5, dz * 1.6 / ring) + .5 * GateA3Glass.noise(dx + 40, dz, 3, 5);
            BlockPos pos = foot.offset(dx, 0, dz);
            if (h > .35 && level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isSolid()) {
               level.setBlock(pos, (h > 1.2 ? GateA3Glass.sand.get() : GateA3Glass.sandSlab.get()).defaultBlockState(), 2);
            }
         }
      }
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return List.of("hall", "cover", "chute", "fall", "slip", "noon", "timer", "anchor", "minutehand", "pillar", "wedge", "mask", "stick", "minute", "drift", "gnomon", "pendulum", "unwinder",
         "meridian");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateA3Shapes.shape(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "fall" -> 100;
         case "pillar" -> 80;
         case "cover", "wedge" -> 40;
         default -> 24;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("sill", 0, 6.5, 78, 180, -4), new View("court", 0, 3.5, 58, 180, -14), new View("colonnade", -52, 3.5, 32, 170, -4), new View("terraces", -30, 5.5, -46, 215, -4),
         new View("clock", 56, 3.5, 24, 160, -8), new View("movement", -12, -13.5, 8, 235, 6), new View("hand", 48, 5.5, -34, 55, -10),
         new View("minute", 0, 3.5, 58, 180, 0, 14, "minute", GateA3Creatures.Minute.PRICK), new View("drift", 0, 3.5, 58, 180, 0, 14, "drift", GateA3Creatures.Drift.WRAP),
         new View("gnomon", 0, 3.5, 58, 180, 0, 30, "gnomon", GateA3Creatures.Gnomon.POINT), new View("pendulum", 0, 3.5, 58, 180, -6, 26, "pendulum", GateA3Creatures.OldPendulum.SWING),
         new View("unwinder", 0, 3.5, 58, 180, 0, 20, "unwinder", GateA3Creatures.Unwinder.LETGO), new View("quarter", 0, 3.5, 58, 180, -6, 12, "meridian", GateA3Meridian.QUARTER),
         new View("strike", 0, 3.5, 58, 180, -6, 20, "meridian", GateA3Meridian.STRIKE), new View("crown", 0, 3.5, 58, 180, -6, 50, "meridian", GateA3Meridian.CROWN),
         new View("bowl", 0, 122, 42, 180, 4));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      minute = FloorMob.type("ga3", "minute", GateA3Creatures.Minute::new, .7F, 1.8F);
      drift = FloorMob.type("ga3", "drift", GateA3Creatures.Drift::new, 1.0F, 2.3F);
      gnomon = FloorMob.type("ga3", "gnomon", GateA3Creatures.Gnomon::new, 1.0F, 3.0F);
      pendulum = FloorMob.type("ga3", "pendulum", GateA3Creatures.OldPendulum::new, 2.2F, 6.0F);
      unwinder = FloorMob.type("ga3", "unwinder", GateA3Creatures.Unwinder::new, 1.2F, 4.2F);
      meridian = FloorMob.type("ga3", "meridian", GateA3Meridian::new, 2.4F, 6.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(minute.get(), FloorMob.stats(.5, 1.0, .28).build());
      event.put(drift.get(), FloorMob.stats(1.0, 1.0, .30).build());
      event.put(gnomon.get(), FloorMob.stats(1.0, 1.0, .16).build());
      event.put(pendulum.get(), FloorMob.stats(6.0, 1.3, .20).build());
      event.put(unwinder.get(), FloorMob.stats(5.0, 1.0, .22).build());
      event.put(meridian.get(), GateLord.lord(Rank.A, 1.6, .24).build());
   }

   @Override
   public int enemies() {
      return 24;
   }

   @Override
   public int areas() {
      return 6;
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- the fight begins

   @Override
   protected void begin(GateStage stage) {
      Run run = run(stage);
      GateA3Sand sand = GateA3Sand.of(stage);
      sand.begin(stage);
      stage.drawn = false; // its creatures find their own way to the anchor, on the tick
      this.timer(stage, run, stage.arrangement == 0 ? new double[]{43, 1, -8} : new double[]{0, 23, -3});
      if (stage.red) {
         this.guest(stage, run);
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         BlockPos at = this.anchor(stage.arrangement);
         run.anchor = stage.prop("anchor", at.getX(), at.getY(), at.getZ(), 0, 0);
         return;
      }
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      this.group(stage, run, 1, -47, 25, 12, stage.count(3), 0, 1);
      if (!hunt) {
         this.group(stage, run, 2, -55, -3, 8, 0, 2, 0);
      }
      this.group(stage, run, 3, -19, -49, 11, 0, stage.count(2), 0);
      for (int k = 0; k < 2; k++) {
         this.put(stage, 3, gnomon.get(), -5 + k * 11, -63, 14);
      }
      if (!hunt) {
         run.elites[0][0] = this.put(stage, 4, pendulum.get(), 10, -54, 9);
         this.put(stage, 4, minute.get(), 15, -51, 9);
         if (stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
            run.elites[0][1] = this.put(stage, 4, pendulum.get(), -10, -46, 0);
         }
      }
      this.group(stage, run, 5, 50, -9, 12, stage.count(3), 1, 1);
      run.elites[1][0] = this.put(stage, 6, unwinder.get(), 54, 17, 10);
      this.put(stage, 6, minute.get(), 50, 20, 10);
      this.put(stage, 6, minute.get(), 57, 21, 10);
      if (stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
         run.elites[1][1] = this.put(stage, 6, unwinder.get(), 46, 24, 0);
      }
      if (!hunt && !stage.red) {
         this.side(stage);
      }
   }

   /** Group 7, on the side way: down among the gears, or up on the crown of the hill. */
   private void side(GateStage stage) {
      double[][] at = stage.arrangement == 0 ? new double[][]{{-10, -14, 8}, {11, -14, 5}, {3, -14, -10}, {-9, -14, -9}} : new double[][]{{-5, 20, 2}, {5, 20, 3}, {1, 21, 5}, {-3, 21, -4}};
      for (int k = 0; k < 4; k++) {
         EntityType<? extends GateA3Creature> type = k < 2 ? gnomon.get() : k == 2 ? minute.get() : drift.get();
         double y = height(stage, at[k][0], at[k][1], at[k][2], stage.arrangement == 0 ? 1 : 6);
         if (!Double.isNaN(y)) {
            GateA3Creature one = stage.add(SIDE, type, at[k][0], y, at[k][2], (float)(k * 90));
            if (one != null) {
               one.sensing(10);
            }
         }
      }
   }

   /** Where feet stand near a height in this column, NaN if nowhere. */
   private static double height(GateStage stage, double x, double y, double z, int down) {
      Vec3 at = stage.world(x, y, z);
      return stage.y(GateA3Creature.ground(stage.level, at.x, at.y, at.z, down));
   }

   private void group(GateStage stage, Run run, int group, double x, double z, double sense, int minutes, int drifts, int gnomons) {
      int all = minutes + drifts + gnomons;
      for (int k = 0; k < all; k++) {
         double a = Math.PI * 2 * k / all + group, r = all < 2 ? 0 : 3.2;
         EntityType<? extends GateA3Creature> type = k < minutes ? minute.get() : k < minutes + drifts ? drift.get() : gnomon.get();
         this.put(stage, group, type, x + Math.cos(a) * r, z + Math.sin(a) * r, sense);
      }
   }

   /** Puts one down asleep at the free place nearest to this one; places are given for arrangement 0 and mirrored in the other. */
   private <T extends GateA3Creature> T put(GateStage stage, int group, EntityType<T> type, double x, double z, double sense) {
      double mx = stage.arrangement == 0 ? x : -x;
      for (int k = 0; k < 160; k++) {
         double a = k * 2.39996, r = .55 * Math.sqrt(k) * 1.1;
         int bx = (int)Math.round(mx + Math.cos(a) * r), bz = (int)Math.round(z + Math.sin(a) * r);
         double about = GateA3Glass.ground(bx, bz, stage.arrangement);
         double y = height(stage, bx, Math.floor(about), bz, 2);
         if (Double.isNaN(y) || Math.abs(y - about) > 1.1) {
            continue;
         }
         Vec3 at = stage.world(bx, y, bz);
         var box = type.getDimensions().makeBoundingBox(at.x, at.y + .02, at.z);
         if (!stage.level.noCollision(box) || stage.level.getEntitiesOfClass(FloorMob.class, box.inflate(.6)).stream().anyMatch(Mob::isAlive)) {
            continue;
         }
         float yaw = (float)Math.toDegrees(Math.atan2(bx, -bz)) + 90;
         T one = stage.add(group, type, bx, y, bz, yaw);
         if (one != null) {
            one.sensing(sense);
         }
         return one;
      }
      return null;
   }

   /** A red gate: one of the pack's own in the side way, or a second great one of ours if its mod is not there. */
   private void guest(GateStage stage, Run run) {
      boolean first = stage.arrangement == 0;
      double x = first ? -9 : -6, z = first ? 8 : 0, y = height(stage, x, first ? -14 : 20, z, first ? 1 : 6);
      if (Double.isNaN(y)) {
         return;
      }
      Mob guest = stage.pack(first ? "mowziesmobs:ferrous_wroughtnaut" : "cataclysm:kobolediator", x, y, z, 180);
      if (guest != null) {
         guest.getPersistentData().putBoolean(GUEST, true);
         run.guest = guest;
         run.guestAt = guest.position();
         return;
      }
      GateA3Creature ours = first ? stage.add(SIDE, pendulum.get(), x, y, z, 180) : stage.add(SIDE, unwinder.get(), x, y, z, 180);
      if (ours != null) {
         var health = ours.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
         if (health != null) {
            health.setBaseValue(health.getBaseValue() * 1.5);
         }
         ours.setHealth(ours.getMaxHealth());
         ours.sensing(10);
      }
   }

   // ---------------------------------------------------------------- the hidden thing

   private void timer(GateStage stage, Run run, double[] at) {
      if (run.timer != null) {
         run.timer.discard();
      }
      run.timer = stage.prop("timer", at[0], at[1], at[2], 30, 0, .9F, .9F, (timer, hunter) -> {
         if (timer.state() != 0) {
            return;
         }
         timer.state(1);
         stage.level.playSound(null, timer.blockPosition(), SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, .8F, 1.4F);
         run.found = stage.age;
         // eight seconds: the only time in this place that was ever spent
         stage.after(160, () -> {
            stage.level.playSound(null, timer.blockPosition(), SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), SoundSource.PLAYERS, 1.4F, 1.2F);
            stage.find(hunter);
         });
      });
   }

   // ---------------------------------------------------------------- the way

   @Override
   protected void opened(GateStage stage) {
      run(stage).opened = true;
      GateA3Sand.of(stage).open(stage);
   }

   @Override
   protected void lord(GateStage stage) {
      run(stage).opened = true;
      if (stage.clear == GateRoll.Clear.HOLD) {
         stage.lord(meridian.get(), 0, 0, 27, 0);
      } else {
         stage.lord(meridian.get(), 0, 0, 40, 0);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int group = stage.waveGroup(), sides = wave < 3 ? 2 : 4;
      int[] n = switch (wave) {
         case 1 -> new int[]{4, 0, 0, 0, 0};
         case 2 -> new int[]{2, 2, 0, 0, 0};
         case 3 -> new int[]{1, 1, 2, 0, 0};
         case 4 -> new int[]{3, 2, 1, 0, 0};
         case 5 -> new int[]{2, 1, 0, stage.elites(1), 0};
         default -> new int[]{3, 0, 0, 0, stage.elites(1)};
      };
      List<EntityType<? extends GateA3Creature>> types = List.of(minute.get(), drift.get(), gnomon.get(), pendulum.get(), unwinder.get());
      int k = 0;
      for (int kind = 0; kind < 5; kind++) {
         int many = kind < 3 ? n[kind] == 0 ? 0 : stage.count(n[kind]) : n[kind];
         for (int i = 0; i < many; i++, k++) {
            double a = Math.PI * 2 * (k % sides) / sides + wave * .8 + (k / sides) * .16, r = kind == 2 ? 17 : 16;
            double x = Math.cos(a) * r, z = 40 + Math.sin(a) * r;
            GateA3Creature one = stage.add(group, types.get(kind), x, 0, z, (float)Math.toDegrees(a) + 90);
            if (one != null) {
               one.hide();
               GateA3Sand.of(stage).fall(stage, x, 0, z, 44);
               stage.after(30, one::rouse);
            }
         }
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      Run run = run(stage);
      run.climbed = 0;
      if (run.timer != null && run.found < 0) {
         if (phase == 3 && stage.arrangement == 1) {
            // it has come down with the hill, and lies on the grate
            this.timer(stage, run, new double[]{3, 0, 4});
         } else if (phase == 2 && stage.arrangement == 0) {
            this.timer(stage, run, new double[]{43, 0, -8});
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Run run = run(stage);
      GateA3Sand sand = GateA3Sand.of(stage);
      if (sand.hall == null) {
         return;
      }
      sand.tick(stage);
      if (stage.won) {
         if (run.wonAt < 0) {
            run.wonAt = stage.age;
            run.shift = sand.state == GateA3Sand.OVER || sand.state == GateA3Sand.OVER_GOES || sand.state == GateA3Sand.BACK_GOES ? GateA3Sand.LANDS + 4 : 0;
         }
         this.ends(stage, sand, run, stage.age - run.wonAt);
         return;
      }
      if (run.anchor != null && stage.age % 10 == 0 && run.anchor.state() != 100 - stage.anchor()) {
         run.anchor.state(100 - stage.anchor());
      }
      if (run.guest != null && stage.age % 20 == 3) {
         if (!run.guest.isAlive()) {
            run.guest = null;
         } else if (run.guest.position().distanceTo(run.guestAt) > 15 || run.guest.getY() < run.guestAt.y - 5) {
            run.guest.teleportTo(run.guestAt.x, run.guestAt.y, run.guestAt.z);
         }
      }
      if (sand.state == GateA3Sand.UPRIGHT && stage.clear != GateRoll.Clear.HOLD && stage.age % 5 == 0) {
         this.wakes(stage, run);
      }
      // a large party: two Minutes climb down the thread when half of the second phase is gone
      if (sand.state == GateA3Sand.OVER && stage.party >= 3 && run.climbed == 0 && stage.lord() instanceof GateA3Meridian lord && lord.getHealth() < lord.getMaxHealth() * .5F) {
         run.climbed = 1;
         for (int k = 0; k < 2; k++) {
            double x = k == 0 ? 39 : -39, y = height(stage, x, GateA3Glass.BOWL, 0, 3);
            GateA3Creatures.Minute one = Double.isNaN(y) ? null : stage.add(0, minute.get(), x, y, 0, 0);
            if (one != null) {
               one.again = true;
               one.rouse();
            }
         }
      }
   }

   /** Groups wake whole; the second of two great ones when the first is down; and nobody is left over. */
   private void wakes(GateStage stage, Run run) {
      for (FloorMob[] pair : run.elites) {
         if (pair[1] != null && pair[1].asleep() && pair[0] != null && !pair[0].isAlive()) {
            pair[1].rouse();
         }
      }
      boolean any = false;
      for (int group = 1; group <= SIDE; group++) {
         List<FloorMob> all = stage.group(group);
         boolean awake = all.stream().anyMatch(m -> !m.asleep());
         any |= awake && group != SIDE;
         if (awake) {
            for (FloorMob one : all) {
               if (one.asleep() && one != run.elites[0][1] && one != run.elites[1][1] && stage.awake() < stage.most() + 1) {
                  one.rouse();
               }
            }
         }
      }
      if (stage.group(1).size() <= 1) {
         this.call(stage, 2, 30);
      }
      if (stage.down(3)) {
         this.call(stage, 4, 34);
      }
      if (stage.group(5).size() <= 1) {
         this.call(stage, 6, 30);
      }
      boolean out = stage.hunters().stream().anyMatch(p -> stage.z(p.getZ()) < 64);
      run.quiet = any || !out || run.opened ? 0 : run.quiet + 5;
      if (run.quiet > 500) {
         run.quiet = 0;
         FloorMob next = null;
         double near = 1e9;
         for (int group = 1; group <= this.areas(); group++) {
            for (FloorMob one : stage.group(group)) {
               for (ServerPlayer hunter : stage.hunters()) {
                  if (one.asleep() && one.distanceToSqr(hunter) < near) {
                     near = one.distanceToSqr(hunter);
                     next = one;
                  }
               }
            }
         }
         if (next != null) {
            stage.wake(next.group());
         }
      }
   }

   /** Wakes a group if a hunter is about there already. */
   private void call(GateStage stage, int group, double reach) {
      for (FloorMob one : stage.group(group)) {
         if (one.asleep() && stage.near(stage.x(one.getX()), stage.z(one.getZ()), reach) && stage.awake() < stage.most()) {
            one.rouse();
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   protected void ending(GateStage stage, int t) {
      // all of it is told from tick(), which goes on after the chest has risen
   }

   @Override
   public int endingTicks() {
      return 260;
   }

   private void ends(GateStage stage, GateA3Sand sand, Run run, int since) {
      if (run.shift > 0 && since > 0 && since <= GateA3Sand.LANDS && sand.state != GateA3Sand.BARE) {
         // he fell in the upper bulb: the glass goes back by itself
         sand.turn(stage, null, since, false);
         return;
      }
      int t = since - run.shift;
      if (t < 0) {
         return;
      }
      if (t == 0) {
         sand.silent = false;
         sand.era++;
         sand.splitAll(stage);
         sand.state(stage, sand.state >= GateA3Sand.BARE ? GateA3Sand.ENDS : GateA3Sand.ENDS_LOW);
         run.guest = null;
      }
      boolean low = sand.state == GateA3Sand.ENDS_LOW;
      double ground = low ? 23 : 0;
      if (t < 130 && t % 20 == 0) {
         sand.tock(stage);
      }
      if (t < 78 && t % 7 == 0) {
         stage.sound(SoundEvents.SAND_FALL, 0, ground, 0, 2.4F * (1 - t / 78.0F), .6F);
      }
      if (t == 30 || t == 40) {
         stage.sound(SoundEvents.BELL_BLOCK, 0, 3, 10, 3.0F, t == 30 ? .7F : .53F);
      }
      if (t == 38 && stage.lord() != null) {
         Mob lord = stage.lord();
         double x = stage.x(lord.getX()), z = stage.z(lord.getZ()), y = Math.max(0, stage.y(lord.getY()));
         if (y < 60) {
            stage.prop("stick", x, y, z, lord.getYRot(), 0);
            Vec3 way = GateA3Creature.way(lord.getYRot());
            stage.prop("mask", x + way.x * 2.2, y, z + way.z * 2.2, lord.getYRot(), 2);
         }
         stage.sound(SoundEvents.SAND_BREAK, x, y + 1, z, 2.4F, .5F);
      }
      if (t == 130) {
         stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0, ground, 0, 4.0F, 1.2F);
      }
      if (t == 150) {
         stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_OFF, low ? 34 : 60, 12, 2, 4.0F, .5F);
      }
      if (t == 160 || t > 220 && t % 160 == 0) {
         stage.watchers().forEach(p -> p.playNotifySound(SoundEvents.ELYTRA_FLYING, SoundSource.AMBIENT, .12F, .6F));
      }
      if (t >= 220 && t < 280 && t % 5 == 0) {
         int hour = (t - 220) / 5;
         stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), GateA3Sand.hourX(hour, 32), 1, GateA3Sand.hourZ(hour, 32), 1.4F, .5F + hour * .03F);
      }
      if (t > 300 && t % 70 == 0) {
         stage.watchers().forEach(p -> p.playNotifySound(SoundEvents.SILVERFISH_AMBIENT, SoundSource.AMBIENT, .05F, 1.9F));
      }
   }
}
