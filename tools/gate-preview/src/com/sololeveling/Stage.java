package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** One gate, laid and begun: its blocks, and the things and creatures its own code put down. */
public final class Stage {
   public final GatePlan plan;
   public final GateRoll.Roll roll;
   public final StageLevel level;
   public final GateStage stage;
   public final List<Mob> mobs = new ArrayList<>();
   /** What went wrong while it was set up, in words. */
   public final List<String> faults = new ArrayList<>();
   private static final java.util.Map<String, Halls.Plan> LAID = new java.util.HashMap<>();

   public Stage(GatePlan plan, GateRoll.Clear clear, GateRoll.Twist twist, int arrangement, boolean red) {
      this.plan = plan;
      this.roll = new GateRoll.Roll(GateRoll.Environment.BARROW, clear, twist, red, plan.index, arrangement);
      this.level = StageLevel.of(LAID.computeIfAbsent(plan.id + arrangement, k -> GateLaying.draw(plan, arrangement)));
      this.stage = new GateStage(this.level, plan, BlockPos.ZERO, this.mobs, List::of, List::of, this.roll, 1, this.level::addFreshEntity);
      this.guard("begin", () -> plan.begin(this.stage));
   }

   /** Runs a piece of the gate's own code; what it throws is noted, not fatal. */
   public boolean guard(String what, Runnable run) {
      try {
         run.run();
         return true;
      } catch (RuntimeException | LinkageError | StackOverflowError e) {
         StackTraceElement at = null;
         for (StackTraceElement one : e.getStackTrace()) {
            if (one.getClassName().startsWith("com.sololeveling.Gate") || one.getClassName().startsWith("com.sololeveling.client.Gate")) {
               at = one;
               break;
            }
         }
         String line = what + " stopped: " + e + (at == null ? "" : " at " + at);
         if (!this.faults.contains(line)) {
            this.faults.add(line);
         }
         if (Boolean.getBoolean("preview.trace")) {
            e.printStackTrace(System.out);
         }
         return false;
      }
   }

   /** So many ticks of the gate's own clock (nobody is in it, and creatures do not think). */
   public void run(int ticks) {
      for (int i = 0; i < ticks; i++) {
         this.level.time++;
         if (!this.guard("tick", this.stage::tick)) {
            break;
         }
      }
      this.level.entities.removeIf(net.minecraft.world.entity.Entity::isRemoved);
   }

   /** As if every group had been beaten: the way to the Lord opens, and has ten seconds to do it. */
   public void open() {
      this.mobs.forEach(Mob::discard);
      this.mobs.clear();
      for (int group = 1; group <= this.plan.areas(); group++) {
         int one = group;
         this.guard("cleared " + group, () -> this.plan.cleared(this.stage, one));
      }
      this.guard("opened", () -> this.plan.opened(this.stage));
      this.run(200);
   }

   public int waves() {
      return 3 + (this.plan.rank.ordinal() + 1) / 2;
   }

   public void wave(int wave) {
      this.guard("wave " + wave, () -> {
         this.stage.wave(wave);
         this.plan.wave(this.stage, wave, this.waves());
      });
   }

   /** The Lord, raised by the gate itself if it has not risen. */
   public FloorMob lord() {
      if (this.stage.lord() == null) {
         this.guard("lord", () -> this.plan.lord(this.stage));
      }
      return this.stage.lord() instanceof FloorMob one ? one : null;
   }

   /** Every kind of creature of this gate, by its short name. */
   @SuppressWarnings("unchecked")
   public static java.util.Map<String, EntityType<? extends FloorMob>> kinds(FloorPlan plan) {
      java.util.Map<String, EntityType<? extends FloorMob>> all = new java.util.LinkedHashMap<>();
      for (var held : Deep.CREATURES) {
         String path = BuiltInRegistries.ENTITY_TYPE.getKey(held.get()).getPath();
         if (path.startsWith(plan.code() + "_")) {
            all.put(path.substring(plan.code().length() + 1), (EntityType<? extends FloorMob>)held.get());
         }
      }
      return all;
   }

   /** A Lord of the ash shown instead of the gate's own creatures (id ash-<name>), or null. */
   public static AshPlan ash;

   public static AshPlan ash(String name) {
      return AshPlan.lords().stream().filter(p -> p.row.name().equalsIgnoreCase(name)).findFirst().orElse(null);
   }

   /** One creature, on its own, of this stage. */
   public FloorMob make(EntityType<? extends FloorMob> type) {
      FloorMob mob = type.create(this.level);
      mob.join(this.stage, 0);
      if (mob instanceof GateLord lord) {
         lord.phases(this.plan.phases(false));
      }
      mob.setHealth(mob.getMaxHealth());
      return mob;
   }

   public static void form(FloorMob mob, int form) {
      mob.form(form);
   }

   public static void flag(FloorMob mob, int bit, boolean on) {
      mob.flag(bit, on);
   }

   public FloorProp thing(String shape, double x, double y, double z, int state) {
      return FloorProp.place(this.level, (ash == null ? this.plan : ash).full(shape), x, y, z, 0.0F, 1.0F, state);
   }

   /** The project's own check of this arrangement (FloorCheck), in its words. */
   public List<String> check() {
      List<String> all = new ArrayList<>();
      this.guard("FloorCheck", () -> {
         FloorCheck check = new FloorCheck(this.plan, this.stage.arrangement);
         check.creatures(this.stage, this.mobs.stream().filter(m -> m != this.stage.lord() && !m.isNoGravity()).toList());
         all.addAll(check.faults);
      });
      return all;
   }

   public static SculptProps shape(GatePlan plan, String name) {
      return FloorPlan.make(plan.full(name));
   }

   public static int most(GatePlan plan) {
      return FloorCheck.GATE_BLOCKS[plan.rank.ordinal()];
   }

   public static int boxes(SculptProps shape) {
      return shape.bones.stream().mapToInt(b -> b.boxes.size()).sum();
   }

   public static final int MOST_BOXES = FloorCheck.MOST_BOXES;
}
