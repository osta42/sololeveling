package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate c8, The Night Train: a night express that has never arrived, because its Conductor hooks off whatever is behind him.
 * The train stands still in blocks and the night is pushed past it. (docs/gates/c8-night-train.md)
 */
public final class GateC8 extends GatePlan {
   /** What goes by outside. */
   public static final int WOODS = 0, VIADUCT = 1, PASS = 2, TUNNEL = 3, HEIGHTS = 4, MORNING = 5, ARRIVED = 6;
   /** What the train does, as the state of its track: it runs; somebody pulled the cord; the last braking; it stands; it is made to go faster. */
   public static final int RUNS = 0, BRAKES = 1, SLOWS = 2, STANDS = 3, FAST = 4;
   /** Blocks a tick, and the ticks of the ending between which it comes to a stand. */
   public static final double SPEED = 1.6, FASTER = 2.4;
   public static final int SLOWFROM = 40, STOPS = 290;
   /** Ticks a gauge takes to where it was sent. */
   public static final int GAUGE = 60;
   /** Bits of the hall's state: these carriages are gone, the saloon has lost its roof, this is the way over the roofs. */
   public static final int TORN = 8, OVER = 16;

   static DeferredHolder<EntityType<?>, EntityType<GateC8Folk.Clipper>> CLIPPER;
   static DeferredHolder<EntityType<?>, EntityType<GateC8Folk.Porter>> PORTER;
   static DeferredHolder<EntityType<?>, EntityType<GateC8Folk.Signalman>> SIGNALMAN;
   static DeferredHolder<EntityType<?>, EntityType<GateC8Conductor>> CONDUCTOR;

   private static final Map<GateStage, Journey> JOURNEYS = new StageMap<>();
   private static final double WAKES = 14;
   /** The first block of the van, the first and the second carriage, and of the gangway before each. */
   private static final int[] CUTS = {GateC8Place.VAN0 - 2, GateC8Place.FIRST0 - 2, GateC8Place.SECOND0 - 2}, ENDS = {GateC8Place.VAN1, GateC8Place.FIRST1, GateC8Place.SECOND1};

   public GateC8() {
      super("c8", 0xFFBE5C);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:powered_rail", 16, 32), GateSpoils.e("minecraft:coal_block", 8, 16));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-30, -14, -100, 30, 40, 112);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, GateC8Place.ROOF, 97);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 4);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, GateC8Place.LAMPZ);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC8Place.build(canvas, arrangement);
   }

   @Override
   public int fallBelow() {
      return -6;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return y > -1.5 && Math.abs(x) < 6.6;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      Journey j = of(stage);
      // a roof is only ground where the way goes over it
      return this.safe(x, y, z) && (stage.won || z < j.south()) && (y < 7.5 || z > 79 || stage.arrangement == 1 && z > 48);
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return of(stage).back();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return !GateC8Place.kept(place.getX(), place.getY(), place.getZ());
   }

   // ---------------------------------------------------------------- its shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateC8Shapes.carve(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "track", "woods", "bridge", "pass", "heights", "fields", "tunnel", "station", "gauge", "smoke", "flakes", "lost", "third", "diners", "walkers", "cord", "taillamp", "case", "caps", "dog", "wreck", "lordsits", "clipper", "porter",
         "signalman", "conductor");
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "track", "woods", "bridge", "pass", "heights", "fields", "tunnel", "station", "smoke", "flakes" -> 260;
         case "lost", "gauge", "wreck", "third", "diners", "walkers" -> 180;
         default -> 24;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("deck", 0, 9, 97, 180, -4), new View("deckedge", -5, 9, 90, 150, 4), new View("third", 0, 0, 76, 180, 2), new View("dining", 0, 0.1, 40, 180, 2), new View("saloon", 0, 0, 19, 180, 2), new View("saloonback", 0, 0, -12, 0, 2),
         new View("tender", 0, 0, -18, 180, 0), new View("cab", 0, 0, -39, 180, -6), new View("guard", 0, 0, 91, 20, 4), new View("side", -13, 5, 62, 205, -2), new View("engine", -14, 4, -96, 325, -4), new View("above", 22, 26, 100, 160, 22),
         new View("nip", 0, 0, 12, 180, 4, 10, "clipper", GateC8Folk.Clipper.CLIP), new View("barge", 0, 0, 12, 180, 0, 18, "porter", GateC8Folk.Porter.BARGE), new View("stop", 0, 0, 12, 180, 0, 34, "signalman", GateC8Folk.Signalman.STOP),
         new View("shunt", 0, 0, 14, 180, -4, 20, "conductor", GateC8Conductor.SHUNT), new View("tickets", 0, 0, 14, 180, -4, 16, "conductor", GateC8Conductor.SWEEP), new View("rightaway", 0, 0, 14, 180, -4, 26, "conductor", GateC8Conductor.RUN));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      CLIPPER = FloorMob.type("gc8", "clipper", GateC8Folk.Clipper::new, 0.8F, 1.0F);
      PORTER = FloorMob.type("gc8", "porter", GateC8Folk.Porter::new, 1.6F, 2.6F);
      SIGNALMAN = FloorMob.type("gc8", "signalman", GateC8Folk.Signalman::new, 0.9F, 3.1F);
      CONDUCTOR = FloorMob.type("gc8", "conductor", GateC8Conductor::new, 1.9F, 5.1F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(CLIPPER.get(), FloorMob.stats(0.6, 0.8, 0.33).build());
      event.put(PORTER.get(), FloorMob.stats(2.1, 1.25, 0.22).build());
      event.put(SIGNALMAN.get(), FloorMob.stats(1.2, 1.0, 0.24).build());
      event.put(CONDUCTOR.get(), GateLord.lord(Rank.C, 1.5, 0.25).build());
   }

   @Override
   public int enemies() {
      return 15;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- helpers

   static Journey of(GateStage stage) {
      return JOURNEYS.computeIfAbsent(stage, Journey::new);
   }

   /** Stars over whoever stands open. */
   static void stars(ServerLevel level, LivingEntity mob) {
      double y = mob.getY() + mob.getBbHeight() * (mob instanceof GateC8Conductor lord && lord.flag(GateC8Conductor.FALLEN) ? 0.3 : 1) + 0.35, r = 0.35 + mob.getBbWidth() * 0.35, from = mob.tickCount * 0.3;
      for (int i = 0; i < 4; i++) {
         double a = from + i * Math.PI / 2;
         level.sendParticles(ParticleTypes.WAX_ON, mob.getX() + Math.cos(a) * r, y, mob.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
      }
   }

   private static final class Cord {
      FloorProp prop;
      int x, z, pulled = -10000;
   }

   // ---------------------------------------------------------------- one journey

   /** What is kept about one fight: which carriages are still there, the cords, who shows red. */
   static final class Journey {
      private static final int DULL = 600, WAITS = 400, BELL = 120;
      final GateStage stage;
      private final List<Cord> cords = new ArrayList<>();
      private final Set<Integer> roused = new HashSet<>();
      private final FloorProp[] asleep = new FloorProp[2];
      private FloorProp hall, track, station, lamp, dog;
      private int gone, idle, late, braked = -10000, beat;
      private boolean torn, found;
      /** Until when nobody may move, and until when all is clear; and who says so. */
      int redFrom = -1000, redTo = -1000, greenTo = -1000;
      GateC8Folk.Signalman shows;

      Journey(GateStage stage) {
         this.stage = stage;
      }

      /** South of this nothing is left. */
      double south() {
         return this.gone >= 3 ? GateC8Place.SALOON1 + 0.5 : this.gone == 0 ? 200 : CUTS[this.gone - 1] - 0.5;
      }

      BlockPos back() {
         return this.ahead(this.gone);
      }

      /** Where somebody is set down in the vehicle that is the last after so many are gone. */
      private BlockPos ahead(int gone) {
         boolean over = this.stage.arrangement == 1;
         return switch (gone) {
            case 0 -> new BlockPos(0, GateC8Place.ROOF, 97);
            case 1 -> new BlockPos(over ? 1 : 0, over ? GateC8Place.ROOF : 0, 74);
            case 2 -> new BlockPos(0, 0, 39);
            default -> new BlockPos(0, 0, 17);
         };
      }

      private void show() {
         int now = (1 << this.gone) - 1 | (this.torn ? TORN : 0) | (this.stage.arrangement == 1 ? OVER : 0);
         if (this.hall.state() != now) {
            this.hall.state(now);
         }
      }

      GateC8Conductor lord() {
         return this.stage.lord() instanceof GateC8Conductor lord && lord.isAlive() ? lord : null;
      }

      boolean torn() {
         return this.torn;
      }

      private void block(int x, int y, int z, BlockState state) {
         this.stage.level.setBlock(this.stage.middle.offset(x, y, z), state, 2);
      }

      private BlockState block(int x, int y, int z) {
         return this.stage.level.getBlockState(this.stage.middle.offset(x, y, z));
      }

      // ------------------------------------------------------- doors

      /** The saloon's two doors: shut with boards and copper, or open. */
      void door(int z, boolean shut) {
         for (int x = -2; x <= 2; x++) {
            for (int y = 0; y < 6; y++) {
               boolean ours = this.block(x, y, z).is(Blocks.DARK_OAK_PLANKS) || this.block(x, y, z).is(Blocks.WAXED_CUT_COPPER) || this.block(x, y, z).is(Blocks.STRIPPED_MANGROVE_WOOD);
               if (shut && this.block(x, y, z).isAir()) {
                  this.block(x, y, z, (y == 2 ? Blocks.WAXED_CUT_COPPER : Math.abs(x) == 2 || y == 5 ? Blocks.STRIPPED_MANGROVE_WOOD : Blocks.DARK_OAK_PLANKS).defaultBlockState());
               } else if (!shut && ours) {
                  this.block(x, y, z, Blocks.AIR.defaultBlockState());
               }
            }
         }
         this.stage.sound(shut ? SoundEvents.WOODEN_DOOR_CLOSE : SoundEvents.WOODEN_DOOR_OPEN, 0, 2, z, 2.0F, 0.6F);
      }

      // ------------------------------------------------------- the red cord

      private void cord(int x, int z) {
         Cord one = new Cord();
         one.x = x;
         one.z = z;
         one.prop = this.stage.prop("cord", x, 0, z, x < 0 ? -90 : 90, 0, 1.5F, 4.0F, (prop, hunter) -> this.pull(one));
         this.cords.add(one);
      }

      private void pull(Cord one) {
         GateStage s = this.stage;
         if (one.prop.state() != 0 || s.age - this.braked < 100 || s.won) {
            s.sound(SoundEvents.CHAIN_HIT, one.x, 2, one.z, 0.8F, 0.7F);
            return;
         }
         one.pulled = s.age;
         one.prop.state(1);
         this.braked = s.age;
         this.track.state(BRAKES);
         s.sound(SoundEvents.CHAIN_PLACE, one.x, 2, one.z, 2.0F, 1.6F);
         s.sound(SoundEvents.NOTE_BLOCK_BELL.value(), one.x, 3, one.z, 3.0F, 1.4F);
         for (int z = -40; z <= 60; z += 50) {
            s.sound(SoundEvents.GRINDSTONE_USE, 0, -3, z, 4.0F, 0.5F);
            s.sound(SoundEvents.FIRE_EXTINGUISH, 0, -3, z, 2.5F, 0.6F);
         }
         for (int d = -1; d <= 1; d += 2) {
            for (int z = -10; z <= 18; z += 7) {
               Vec3 at = s.world(d * 5, -4.6, z);
               s.level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 3, 0.3, 0.1, 1.5, 0);
            }
         }
         for (GateC8Folk mob : s.level.getEntitiesOfClass(GateC8Folk.class, new AABB(s.middle).inflate(100), m -> m.isAlive() && !m.asleep())) {
            mob.lurched();
         }
         GateC8Conductor lord = this.lord();
         if (lord != null) {
            lord.braked();
         }
      }

      private void dulls() {
         for (Cord one : this.cords) {
            int since = this.stage.age - one.pulled;
            if (one.prop.state() == 1 && since >= 60) {
               one.prop.state(2);
            } else if (one.prop.state() == 2 && since >= DULL) {
               one.prop.state(0);
               this.stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), one.x, 3, one.z, 1.6F, 1.8F);
            }
         }
         if (this.track.state() == BRAKES && this.stage.age - this.braked >= 100) {
            this.track.state(RUNS);
         }
      }

      // ------------------------------------------------------- red and green

      boolean red() {
         return this.stage.age >= this.redFrom && this.stage.age < this.redTo;
      }

      boolean green() {
         return this.stage.age < this.greenTo;
      }

      // ------------------------------------------------------- what is behind is hooked off

      private int vehicle(double z) {
         for (int k = 0; k < 3; k++) {
            if (z >= CUTS[k] - 0.6) {
               return k;
            }
         }
         return 3;
      }

      private boolean clear(int k) {
         if (k >= 1 && !this.stage.down(1) || k >= 2 && !this.stage.down(2)) {
            return false;
         }
         for (FloorMob mob : this.stage.level.getEntitiesOfClass(FloorMob.class, new AABB(this.stage.middle).inflate(120), m -> m.isAlive())) {
            if (this.vehicle(this.stage.z(mob.getZ())) <= k) {
               return false;
            }
         }
         return true;
      }

      private void uncouples() {
         GateStage s = this.stage;
         GateC8Conductor lord = this.lord();
         // the second carriage goes only when he lets it go himself
         if (this.gone >= 2 || s.age % 5 != 0 || lord != null && lord.act() == GateLord.TURN) {
            return;
         }
         int k = this.gone, ahead = 0, behind = 0;
         for (ServerPlayer one : s.everyone()) {
            if (this.vehicle(s.z(one.getZ())) > k) {
               ahead++;
            } else {
               behind++;
            }
         }
         if (ahead == 0 || !this.clear(k)) {
            this.late = 0;
            return;
         }
         if (behind == 0) {
            this.late = 0;
            this.leave(k);
            return;
         }
         this.late += 5;
         if (this.late == WAITS) {
            s.say("uncoupling");
            for (int i = 0; i < 3; i++) {
               s.after(1 + i * 40, () -> s.sound(SoundEvents.BELL_BLOCK, 0, 3, CUTS[k] - 2, 4.0F, 1.2F));
            }
         }
         if (this.late >= WAITS + BELL) {
            this.late = 0;
            this.leave(k);
         }
      }

      /** Nobody is ever in a carriage that goes: whoever still is, on their feet or not, is set down in the next. */
      private void setForward(int k) {
         BlockPos to = this.ahead(k + 1);
         int i = 0;
         for (ServerPlayer one : this.stage.watchers()) {
            if (this.vehicle(this.stage.z(one.getZ())) <= k) {
               this.set(one, to.getX() + (i % 3 - 1) * 1.2, to.getY(), to.getZ() - i / 3 * 1.2);
               i++;
            }
         }
      }

      private void set(ServerPlayer one, double x, double y, double z) {
         Vec3 at = this.stage.world(x, y, z);
         one.stopRiding();
         one.setDeltaMovement(Vec3.ZERO);
         one.fallDistance = 0;
         one.teleportTo(this.stage.level, at.x, at.y + 0.05, at.z, one.getYRot(), one.getXRot());
         this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
      }

      /** This carriage is hooked off: whistle and clank, then a carved one stands in its place and rolls away. */
      void leave(int k) {
         GateStage s = this.stage;
         if (this.gone > k) {
            return;
         }
         this.setForward(k);
         this.whistle(0.7F);
         this.gone = k + 1;
         // whoever falls out comes back to where it last was put: that must not be in here
         BlockPos next = this.ahead(k + 1);
         for (FloorMob mob : s.level.getEntitiesOfClass(FloorMob.class, new AABB(s.middle).inflate(120), m -> m.isAlive() && m != s.lord())) {
            double y = s.y(mob.getY());
            if (y < -1) {
               s.move(mob, next.getX(), next.getY(), next.getZ());
            } else {
               s.move(mob, s.x(mob.getX()), y, s.z(mob.getZ()));
            }
         }
         int kind = k == 0 ? 0 : s.arrangement == 0 ? k == 1 ? 1 : 3 : k == 1 ? 2 : 4;
         s.prop("lost", 0, 0, (CUTS[k] + 2 + ENDS[k]) / 2.0, 0, kind).passing(200);
         this.show();
         FloorProp sleepers = k == 0 ? null : this.asleep[k - 1];
         if (sleepers != null) {
            sleepers.discard();
         }
         if (k == 0 && this.dog != null) {
            this.dog.discard();
         }
         for (Cord one : List.copyOf(this.cords)) {
            if (one.z >= CUTS[k]) {
               one.prop.discard();
               this.cords.remove(one);
            }
         }
         s.sound(SoundEvents.ANVIL_LAND, 0, -1, CUTS[k], 4.0F, 0.5F);
         s.sound(SoundEvents.CHAIN_BREAK, 0, 0, CUTS[k], 4.0F, 0.6F);
         s.sound(SoundEvents.FIRE_EXTINGUISH, 0, 0, CUTS[k], 3.0F, 0.6F);
         Vec3 at = s.world(0, 0, CUTS[k]);
         s.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 60, 4, 1.5, 0.6, 0.06);
         int span = (ENDS[k] - CUTS[k]) / 4 + 1;
         for (int part = 0; part < 4; part++) {
            int from = CUTS[k] + part * span, to = Math.min(ENDS[k], from + span - 1);
            s.after(1 + part, () -> this.take(from, to));
         }
         // the open end gets a chain across it
         int end = CUTS[k] - 1;
         s.after(6, () -> {
            boolean roof = k == 0 && s.arrangement == 1;
            for (int x = roof ? -6 : -2; x <= (roof ? 6 : 2); x++) {
               int y = roof ? GateC8Place.ROOF : 0;
               if (this.block(x, y, end).isAir()) {
                  this.block(x, y, end, Blocks.DARK_OAK_FENCE.defaultBlockState());
               }
            }
         });
      }

      private void take(int from, int to) {
         for (int z = from; z <= to; z++) {
            for (int x = -8; x <= 8; x++) {
               for (int y = -4; y <= 13; y++) {
                  if (!this.block(x, y, z).isAir()) {
                     this.block(x, y, z, Blocks.AIR.defaultBlockState());
                  }
               }
            }
         }
         // nothing that lay in there may stay in the air
         AABB there = AABB.encapsulatingFullBlocks(this.stage.middle.offset(-9, -5, from), this.stage.middle.offset(9, 14, to));
         this.stage.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, there).forEach(item -> {
            Vec3 at = this.stage.world(0, this.back().getY() + 0.5, this.back().getZ());
            item.teleportTo(at.x, at.y, at.z);
         });
      }

      // ------------------------------------------------------- light in the saloon

      /** The saloon's lamps between two places go blue and small, or come back. */
      void lamps(int from, int to, boolean out) {
         if (this.torn) {
            return;
         }
         for (int z = from; z <= to; z++) {
            for (int x = -6; x <= 6; x++) {
               for (int y = 2; y < 8; y++) {
                  BlockState at = this.block(x, y, z);
                  if (out && at.is(Blocks.LANTERN)) {
                     this.block(x, y, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
                  } else if (!out && at.is(Blocks.SOUL_LANTERN)) {
                     this.block(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
                  } else if (at.is(Blocks.LIGHT)) {
                     this.block(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, out ? 3 : 12));
                  }
               }
            }
         }
      }

      // ------------------------------------------------------- all change

      /** He has begun to turn: everybody is brought into the saloon, and he too. */
      void turns() {
         GateStage s = this.stage;
         int i = 0;
         for (ServerPlayer one : s.watchers()) {
            double z = s.z(one.getZ());
            if (z > GateC8Place.SALOON1 - 1 || z < GateC8Place.SALOON0 + 1) {
               this.set(one, (i % 3 - 1) * 1.4, 0, 2 - i / 3 * 1.4);
               i++;
            }
         }
         for (FloorMob mob : s.level.getEntitiesOfClass(FloorMob.class, new AABB(s.middle).inflate(120), m -> m.isAlive() && m != s.lord())) {
            GateStage.worthless(mob);
            s.level.sendParticles(ParticleTypes.CLOUD, mob.getX(), mob.getY() + 1, mob.getZ(), 12, 0.4, 0.6, 0.4, 0.03);
            mob.discard();
         }
         this.door(GateC8Place.SALOON0, true);
         this.track.state(FAST);
         this.whistle(1.0F);
      }

      /** One tick of it, with the time he has been at it. */
      void allChange(int t) {
         GateStage s = this.stage;
         if (t == 10) {
            s.prop("tunnel", 0, 0, 0, 0, 0).passing(120);
         }
         if (t == 28) {
            for (int k = this.gone; k < 3; k++) {
               this.leave(k);
            }
         }
         if (t == 44) {
            s.mood(TUNNEL);
            this.lamps(GateC8Place.SALOON0, GateC8Place.SALOON1, true);
            s.sound(SoundEvents.ENDER_DRAGON_FLAP, 0, 6, -10, 5.0F, 0.5F);
         }
         if (t == 50) {
            this.torn = true;
            this.show();
            s.prop("wreck", 0, 0, 0, 0, 0).passing(60);
            s.sound(SoundEvents.DRAGON_FIREBALL_EXPLODE, 0, 7, -8, 5.0F, 0.6F);
            s.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0, 7, 0, 5.0F, 0.5F);
            s.sound(SoundEvents.GLASS_BREAK, 0, 5, 4, 5.0F, 0.6F);
            s.sound(SoundEvents.ANVIL_LAND, 0, 7, 10, 4.0F, 0.5F);
         }
         if (t >= 50 && t < 56) {
            int from = GateC8Place.SALOON0 + (t - 50) * 6;
            this.tear(from, Math.min(GateC8Place.SALOON1, from + 5), false);
         }
         if (t == 74) {
            s.mood(HEIGHTS);
         }
         if (t == 100) {
            this.track.state(RUNS);
         }
      }

      /** The curve that takes two stretches of each side with it (a red gate). */
      void breach() {
         this.tear(GateC8Place.SALOON0, GateC8Place.SALOON1, true);
         this.stage.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0, 1, 2, 5.0F, 0.5F);
         this.stage.sound(SoundEvents.ANVIL_LAND, 0, 1, 2, 3.0F, 0.6F);
      }

      private void tear(int from, int to, boolean breach) {
         for (int z = from; z <= to; z++) {
            for (int x = -7; x <= 7; x++) {
               for (int y = 0; y <= 13; y++) {
                  if ((breach ? GateC8Place.breach(x, y, z) : GateC8Place.torn(x, y, z)) && !this.block(x, y, z).isAir()) {
                     this.block(x, y, z, Blocks.AIR.defaultBlockState());
                  }
               }
            }
            if (!breach && z % 5 == 0) {
               for (int x = -4; x <= 4; x += 8) {
                  if (this.block(x, 3, z).isAir()) {
                     this.block(x, 3, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 10));
                  }
               }
            }
         }
         // no door where there is no wall
         if (!breach && to >= GateC8Place.SALOON1) {
            for (int x = -2; x <= 2; x++) {
               if (this.block(x, 0, GateC8Place.SALOON1).isAir()) {
                  this.block(x, 0, GateC8Place.SALOON1, Blocks.DARK_OAK_FENCE.defaultBlockState());
               }
            }
         }
      }

      // ------------------------------------------------------- a beam over the line

      /** Sends a gauge down the line: its beam's under edge is this high, and in {@link GateC8#GAUGE} ticks it is at z 0. */
      void gauge(double high) {
         this.stage.prop("gauge", 0, high, 0, 0, high > 5 ? 1 : 0).passing(150);
         for (int i = 0; i < 4; i++) {
            this.stage.after(1 + i * 11, () -> this.stage.sound(SoundEvents.BELL_BLOCK, 0, high, high > 5 ? 55 : -12, 3.5F, 1.5F));
         }
      }

      private final List<int[]> bars = new ArrayList<>();

      /** Over the roofs a beam comes every thirteen seconds while there is a fight up there. */
      private void bridges() {
         GateStage s = this.stage;
         if (s.arrangement == 1 && this.gone < 2 && !s.down(1) && s.everyone().stream().anyMatch(p -> s.y(p.getY()) > 7 && s.z(p.getZ()) < 79) && s.age % 260 == 0) {
            this.gauge(GateC8Place.ROOF + 1.6);
            this.bars.add(new int[] {s.age});
         }
         for (int[] bar : List.copyOf(this.bars)) {
            double z = (s.age - bar[0] - GAUGE) * SPEED;
            if (z > 112) {
               this.bars.remove(bar);
               continue;
            }
            for (ServerPlayer one : s.hunters()) {
               double at = s.z(one.getZ()), feet = s.y(one.getY());
               if (z > 40 && at >= z - 0.9 && at < z + 0.9 && feet > 8 && feet < 11.1 && feet + one.getBbHeight() > GateC8Place.ROOF + 1.62 && Math.abs(s.x(one.getX())) < 6.6) {
                  s.hurt(one, 0.12F);
                  Fight.throwBack(one, one.getX(), one.getZ() - 1, 5, 0.3);
                  s.level.playSound(null, one.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.4F, 0.8F);
               }
            }
         }
      }

      // ------------------------------------------------------- sound of a train

      void whistle(float volume) {
         GateStage s = this.stage;
         for (int i = 0; i < 2; i++) {
            float pitch = i == 0 ? 0.75F : 0.95F;
            s.after(1 + i, () -> s.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0, 14, -30, 8 * volume, pitch));
         }
         s.after(2, () -> s.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), 0, 14, -50, 6 * volume, 1.6F));
         s.after(1, () -> s.sound(SoundEvents.FIRE_EXTINGUISH, 0, 14, -50, 5 * volume, 1.2F));
      }

      private void rolls(double speed) {
         // two pairs of wheels over a joint, again and again
         this.beat += (int)Math.round(speed * 10);
         if (this.beat < 420) {
            return;
         }
         this.beat -= 420;
         float loud = (float)(0.12 + 0.16 * speed);
         for (int i : new int[] {1, 4, 11, 14}) {
            int gap = (int)Math.max(1, i * SPEED / Math.max(0.4, speed));
            this.stage.after(gap, () -> {
               for (ServerPlayer one : this.stage.everyone()) {
                  one.playNotifySound(SoundEvents.NETHERITE_BLOCK_STEP, SoundSource.AMBIENT, loud, 0.5F);
                  one.playNotifySound(SoundEvents.CHAIN_STEP, SoundSource.AMBIENT, loud * 0.7F, 0.5F);
               }
            });
         }
      }

      // ------------------------------------------------------- waking

      /** Never more awake than the party is meant for: the rest of a roused group come as places fall free. */
      private void wakes() {
         GateStage s = this.stage;
         if (s.age % 5 != 0) {
            return;
         }
         for (int group = 1; group <= 2; group++) {
            if (!this.roused.contains(group) && s.group(group).stream().anyMatch(m -> !m.asleep() || s.everyone().stream().anyMatch(p -> p.distanceToSqr(m) < WAKES * WAKES && Math.abs(p.getY() - m.getY()) < 5))) {
               this.roused.add(group);
            }
         }
         // if nobody comes to them for long, they come
         this.idle = s.awake() == 0 && s.age > 400 && s.past(79) ? this.idle + 5 : 0;
         if (this.idle > 700) {
            this.idle = 0;
            for (int group = 1; group <= 2; group++) {
               if (!this.roused.contains(group) && !s.down(group)) {
                  this.roused.add(group);
                  break;
               }
            }
         }
         int free = s.most() - s.awake();
         for (int group : this.roused) {
            for (FloorMob one : s.group(group)) {
               if (one.asleep() && free > 0) {
                  one.rouse();
                  free--;
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the fight

   /** On whatever stands in this column: a bench, a trunk, a heap. */
   private static double top(GateStage stage, int x, int z, int from) {
      for (int y = from; y >= -1; y--) {
         BlockPos at = stage.middle.offset(x, y, z);
         BlockState state = stage.level.getBlockState(at);
         var body = state.getCollisionShape(stage.level, at);
         if (!body.isEmpty()) {
            return y + body.max(Direction.Axis.Y);
         }
      }
      return 0;
   }

   /** Clippers on their perches; those that come for a bigger party stand in the aisle. */
   private static void clippers(GateStage stage, int group, int from, int... xz) {
      int spots = xz.length / 2;
      for (int i = 0, n = stage.count(spots); i < n; i++) {
         int x = xz[i % spots * 2], z = xz[i % spots * 2 + 1];
         if (i >= spots) {
            x = i % 3 - 1;
         }
         stage.add(group, CLIPPER.get(), x, top(stage, x, z, from) + 0.02, z, x > 0 ? 45 : x < 0 ? -45 : 0);
      }
   }

   private static void porters(GateStage stage, int group, int from, int... xz) {
      int spots = xz.length / 2, n = Math.max(spots, stage.elites(spots) == spots ? stage.count(spots) : stage.elites(spots));
      for (int i = 0; i < n; i++) {
         int x = i >= spots ? 0 : xz[i % spots * 2], z = xz[i % spots * 2 + 1] - (i >= spots ? 3 : 0);
         stage.add(group, PORTER.get(), x, top(stage, x, z, from) + 0.02, z, 0);
      }
   }

   private static void signalmen(GateStage stage, int group, int from, int... xz) {
      int spots = xz.length / 2;
      for (int i = 0, n = stage.count(spots); i < n; i++) {
         int x = xz[i % spots * 2] + (i >= spots ? 1 : 0), z = xz[i % spots * 2 + 1] + (i >= spots ? 2 : 0);
         stage.add(group, SIGNALMAN.get(), x, top(stage, x, z, from) + 0.02, z, 0);
      }
   }

   @Override
   protected void begin(GateStage stage) {
      Journey j = of(stage);
      boolean over = stage.arrangement == 1, hunt = stage.clear == GateRoll.Clear.HUNT, hold = stage.clear == GateRoll.Clear.HOLD;
      j.hall = stage.prop("hall", 0, 0, 0, 0, over ? OVER : 0);
      j.track = stage.prop("track", 0, 0, 0, 0, RUNS);
      for (String land : new String[] {"woods", "bridge", "pass", "heights", "fields", "smoke", "flakes"}) {
         stage.prop(land, 0, land.equals("smoke") ? 20 : 0, 0, 0, 0);
      }
      if (!over) {
         j.asleep[0] = stage.prop("third", 0, 0, 0, 0, 0);
         j.asleep[1] = stage.prop("diners", 0, 0, 0, 0, 0);
      }
      for (int[] at : GateC8Place.CORDS) {
         j.cord(at[0], at[1]);
      }
      j.dog = stage.prop("dog", -4, 0, 103, 140, 0, 1.6F, 1.0F, (prop, hunter) -> {
         if (prop.state() == 0) {
            prop.state(1);
            j.found = true;
            stage.sound(SoundEvents.WOLF_WHINE, -4, 0, 103, 1.0F, 1.3F);
            stage.after(20, () -> stage.sound(SoundEvents.WOLF_PANT, -4, 0, 103, 1.0F, 1.1F));
            stage.find(hunter);
         }
      });
      if (hold) {
         j.lamp = stage.prop("taillamp", 0, 0, GateC8Place.LAMPZ, 0, 0);
         return;
      }
      if (!hunt) {
         j.door(GateC8Place.SALOON1, true);
         j.door(GateC8Place.SALOON0, true);
      }
      if (over) {
         clippers(stage, 1, 13, hunt ? new int[] {5, 56, -5, 72, 5, 64} : new int[] {5, 56, -5, 72, 5, 64, -5, 56});
         signalmen(stage, 1, 12, 0, 54);
         clippers(stage, 2, 7, hunt ? new int[] {5, 27, -5, 36, 5, 34} : new int[] {5, 27, -5, 36, 5, 34, -5, 42});
         if (hunt) {
            porters(stage, 2, 4, 0, 33);
            signalmen(stage, 2, 4, 0, 26);
         } else {
            porters(stage, 1, 12, 0, 60, 1, 67);
            porters(stage, 2, 4, 0, 37, 1, 31);
            signalmen(stage, 2, 4, -1, 28, 1, 26);
         }
      } else {
         clippers(stage, 1, 4, hunt ? new int[] {-5, 61, 5, 67, 5, 55} : new int[] {-5, 61, 5, 67, 5, 55, -5, 67});
         signalmen(stage, 1, 4, 0, 54);
         clippers(stage, 2, 4, hunt ? new int[] {5, 45, -5, 39, 5, 33} : new int[] {5, 45, -5, 39, 5, 33, -5, 27});
         if (hunt) {
            porters(stage, 2, 4, 0, 36);
            signalmen(stage, 2, 4, 0, 27);
         } else {
            porters(stage, 1, 4, 0, 59, 1, 66);
            porters(stage, 2, 4, 0, 41, 0, 34);
            signalmen(stage, 2, 4, -1, 29, 1, 26);
         }
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      Journey j = of(stage);
      int g = stage.waveGroup(), s = 37, n = -22;
      stage.drawn = true;
      switch (wave) {
         case 1 -> clippers(stage, g, 4, 0, s, 1, s - 3, -1, s - 3, 0, s - 6);
         case 2 -> {
            porters(stage, g, 3, 0, n);
            clippers(stage, g, 3, 1, n - 3, -1, n - 3);
         }
         case 3 -> {
            clippers(stage, g, 4, 0, s, 1, s - 3, -1, s - 3);
            signalmen(stage, g, 4, 0, s - 7);
         }
         case 4 -> {
            porters(stage, g, 4, 0, s - 4);
            clippers(stage, g, 3, 1, n, -1, n - 2, 0, n - 4);
         }
         default -> {
            clippers(stage, g, 4, 0, s, 1, s - 3);
            signalmen(stage, g, 4, 0, s - 7);
            porters(stage, g, 3, 0, n);
            clippers(stage, g, 3, 1, n - 3);
         }
      }
      j.roused.add(g);
      j.whistle(0.4F);
      stage.sound(SoundEvents.CHAIN_FALL, 0, 1, wave % 2 == 0 ? n : s, 3.0F, 0.7F);
   }

   /** Group 1 is down: out over the lake. */
   @Override
   protected void cleared(GateStage stage, int group) {
      if (group == 1 && stage.mood() == WOODS) {
         stage.mood(VIADUCT);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      Journey j = of(stage);
      stage.after(20, () -> j.door(GateC8Place.SALOON1, false));
      stage.after(24, () -> j.whistle(0.5F));
   }

   @Override
   protected void lord(GateStage stage) {
      Journey j = of(stage);
      stage.mood(PASS);
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      j.door(GateC8Place.SALOON1, false);
      if (stage.clear == GateRoll.Clear.HOLD) {
         stage.drawn = false;
      }
      GateC8Conductor lord = stage.lord(CONDUCTOR.get(), 0, 0, hunt ? -8 : -25, 0);
      if (lord != null && !hunt) {
         lord.comes();
      }
      if (hunt) {
         return;
      }
      stage.after(1, () -> j.door(GateC8Place.SALOON0, true));
      // one lamp after another goes out, from behind them to the front
      for (int i = 0; i < 4; i++) {
         int z = 14 - i * 9;
         stage.after(6 + i * 9, () -> {
            j.lamps(Math.max(GateC8Place.SALOON0 + 1, z), z + 8, true);
            stage.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 6, z + 4, 3.0F, 0.7F);
            stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 0, 3, z + 4, 2.0F, 0.6F);
         });
      }
      stage.after(46, () -> j.door(GateC8Place.SALOON0, false));
      stage.after(116, () -> {
         j.lamps(GateC8Place.SALOON0, GateC8Place.SALOON1, false);
         if (!stage.won) {
            j.door(GateC8Place.SALOON0, true);
         }
      });
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      Journey j = of(stage);
      if (phase == 2) {
         j.turns();
         bring(stage);
      }
   }

   /** He is where the saloon is, wherever the hunt had taken him. */
   private static void bring(GateStage stage) {
      if (stage.lord() != null) {
         double z = stage.z(stage.lord().getZ());
         if (z > GateC8Place.SALOON1 - 1 || z < GateC8Place.SALOON0 + 1) {
            stage.move(stage.lord(), 0, 0, 8);
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      Journey j = of(stage);
      double speed = speed(j.track == null ? RUNS : j.track.state(), j.track == null ? 0 : j.track.since(0));
      if (speed > 0.05) {
         j.rolls(speed);
      }
      this.air(stage, speed);
      if (stage.won) {
         return;
      }
      j.wakes();
      j.dulls();
      j.uncouples();
      j.bridges();
      if (j.lamp != null && stage.age % 10 == 0) {
         int now = stage.anchor() > 60 ? 0 : stage.anchor() > 25 ? 1 : stage.anchor() > 0 ? 2 : 3;
         if (j.lamp.state() != now) {
            j.lamp.state(now);
         }
      }
   }

   /** How fast it goes, by what its track is told and for how long: the same on both sides. */
   public static double speed(int state, double since) {
      return switch (state) {
         case BRAKES -> SPEED * (since < 12 ? 1 - 0.72 * since / 12 : since < 50 ? 0.28 : Math.min(1, 0.28 + 0.72 * (since - 50) / 45));
         case SLOWS -> SPEED * Math.clamp(1 - (since - SLOWFROM) / (STOPS - SLOWFROM), 0, 1);
         case STANDS -> 0;
         case FAST -> SPEED + (FASTER - SPEED) * Math.min(1, since / 10);
         default -> SPEED;
      };
   }

   /** Steam that goes by, wind on the roofs, a whistle now and then. */
   private void air(GateStage stage, double speed) {
      Journey j = of(stage);
      var random = stage.level.random;
      for (ServerPlayer player : stage.everyone()) {
         boolean out = stage.y(player.getY()) > 7.5 || j.torn && !stage.won;
         if (out && speed > 0.4 && stage.age % 3 == 0) {
            stage.level.sendParticles(player, ParticleTypes.POOF, false, player.getX() + (random.nextDouble() - 0.5) * 12, player.getY() + 0.4 + random.nextDouble() * 3, player.getZ() - 9, 0, 0.02, 0.01, 1, 0.5);
         }
         if (out && speed > 0.4 && (stage.age + player.getId()) % 60 == 0) {
            player.playNotifySound(SoundEvents.BREEZE_IDLE_AIR, SoundSource.AMBIENT, 0.6F, 0.6F);
         }
      }
      if (!stage.won && random.nextInt(900) == 0) {
         j.whistle(0.6F);
      }
      if (speed > 0.2 && stage.age % 4 == 0) {
         Vec3 at = stage.world(random.nextBoolean() ? 7 : -7, -3, -78 + random.nextInt(20));
         stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 0, 0, 0.1, 1, 0.4);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 440;
   }

   /** The brakes go on by themselves. It grows light; the Night Train pulls into a station. */
   @Override
   protected void ending(GateStage stage, int t) {
      Journey j = of(stage);
      if (t == 0) {
         double x = stage.lord() == null ? 0 : stage.x(stage.lord().getX()), z = stage.lord() == null ? 0 : stage.z(stage.lord().getZ());
         for (FloorMob one : List.copyOf(stage.level.getEntitiesOfClass(FloorMob.class, new AABB(stage.middle).inflate(120), m -> m.isAlive() && m != stage.lord()))) {
            stage.level.sendParticles(ParticleTypes.CLOUD, one.getX(), one.getY() + 1, one.getZ(), 12, 0.4, 0.6, 0.4, 0.03);
            one.discard();
         }
         // everybody rides the last stretch together
         for (int k = j.gone; k < 3; k++) {
            j.leave(k);
         }
         j.track.state(SLOWS);
         j.station = stage.prop("station", 0, 0, 0, 0, 0);
         // the nearest chair to where he fell
         int best = 0;
         int[] chairs = {-11, -9, -2, 0, 7, 9, 16, 18};
         for (int i = 1; i < chairs.length; i++) {
            if (Math.abs(chairs[i] - z) < Math.abs(chairs[best] - z)) {
               best = i;
            }
         }
         stage.memory.put("chair", chairs[best]);
         stage.memory.put("side", x < 0 ? -1 : 1);
         stage.mood(MORNING);
         stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), x, 2, z, 2.0F, 1.6F);
      }
      if (t < 60 && t % 10 == 0) {
         stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0, 2, 2, 1.6F, t % 20 == 0 ? 1.8F : 1.5F);
      }
      if (t == 60) {
         int side = stage.memory.getOrDefault("side", 1), z = stage.memory.getOrDefault("chair", 0);
         stage.prop("lordsits", side * 5.3, 0, z, side > 0 ? 90 : -90, 0);
         Vec3 at = stage.world(side * 5.3, 1.4, z);
         stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 40, 0.7, 1, 0.7, 0.02);
      }
      if (t == SLOWFROM || t == 110 || t == 180 || t == 236) {
         for (int z = -60; z <= 20; z += 40) {
            stage.sound(SoundEvents.GRINDSTONE_USE, 0, -3, z, 2.6F, 0.5F);
            stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, -3, z, 1.6F, 0.5F);
         }
      }
      if (t == 120 || t == 146 || t == 172) {
         stage.sound(SoundEvents.BELL_BLOCK, 24, 14, -40, 6.0F, 0.7F);
      }
      if (t == STOPS) {
         j.track.state(STANDS);
         j.station.state(1);
         stage.mood(ARRIVED);
         stage.sound(SoundEvents.ANVIL_LAND, 0, -2, 0, 2.0F, 0.5F);
         for (int z = -70; z <= 20; z += 30) {
            stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, -2, z, 4.0F, 0.4F);
         }
         for (int z = -20; z <= 20; z += 2) {
            Vec3 at = stage.world(9, -0.4, z);
            stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 10, 0.8, 0.5, 1, 0.05);
         }
         this.platform(stage, j);
      }
      if (t == 306 || t == 322 || t == 338) {
         int k = 2 - (t - 306) / 16, kind = k == 0 ? 0 : stage.arrangement == 0 ? k == 1 ? 1 : 3 : k == 1 ? 2 : 4;
         stage.prop("lost", 0, 0, (CUTS[k] + 2 + ENDS[k]) / 2.0, 0, 10 + kind);
         stage.after(44, () -> {
            stage.sound(SoundEvents.ANVIL_LAND, 0, -1, CUTS[k], 2.0F, 0.7F);
            stage.sound(SoundEvents.CHAIN_PLACE, 0, -1, CUTS[k], 3.0F, 0.6F);
         });
      }
      if (t == 344) {
         stage.prop("walkers", 0, 0, 0, 0, 0);
         stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 8, 1, 30, 3.0F, 0.8F);
         stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 8, 1, 60, 3.0F, 0.7F);
      }
      if (t == 330 && j.found) {
         stage.prop("dog", 13, 0, 2, 90, 2);
         stage.sound(SoundEvents.WOLF_AMBIENT, 13, 1, 2, 2.0F, 1.2F);
      }
      if (t > 344 && t < 440 && t % 7 == 0) {
         stage.sound(SoundEvents.STONE_STEP, 13, 0, 20 + stage.level.random.nextInt(40), 1.2F, 0.9F + 0.3F * stage.level.random.nextFloat());
      }
      if (t == 400 || t == 408 || t == 413) {
         stage.sound(SoundEvents.PARROT_AMBIENT, 18, 16, 10, 2.0F, 1.7F + (t - 400) * 0.01F);
      }
   }

   /** Real ground where the carved platform came to a stand, a way out of the saloon, and walls nobody sees. */
   private void platform(GateStage stage, Journey j) {
      for (int z = -20; z <= 109; z++) {
         for (int x = 9; x <= 21; x++) {
            j.block(x, -1, z, GateC8Place.platform(x, z));
         }
         for (int y = 0; y < 5; y++) {
            j.block(22, y, z, Blocks.BARRIER.defaultBlockState());
            if (z > GateC8Place.SALOON1 || z < GateC8Place.SALOON0) {
               j.block(8, y, z, Blocks.BARRIER.defaultBlockState());
            }
            if (z % 8 == 0 && y == 4) {
               j.block(18, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14));
               j.block(12, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14));
            }
         }
      }
      for (int x = 9; x <= 21; x++) {
         for (int y = 0; y < 5; y++) {
            j.block(x, y, -20, Blocks.BARRIER.defaultBlockState());
            j.block(x, y, 109, Blocks.BARRIER.defaultBlockState());
         }
      }
      // two doors of the saloon: free of chairs, pillars and wall, with a step across
      for (int from : new int[] {-7, 11}) {
         for (int z = from; z < from + 3; z++) {
            j.block(8, -1, z, Blocks.WAXED_CUT_COPPER.defaultBlockState());
            for (int y = 0; y < 5; y++) {
               for (int x = 6; x <= 8; x++) {
                  if (!j.block(x, y, z).isAir()) {
                     j.block(x, y, z, Blocks.AIR.defaultBlockState());
                  }
               }
            }
         }
      }
      stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 7, 1, 2, 2.0F, 0.7F);
   }

   @Override
   protected void ended(GateStage stage) {
      JOURNEYS.remove(stage);
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return GateC8Place.stone();
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CLOUD;
   }

   /** A rail comes out of it and stops; two lamps, one of them red. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int high = (int)Math.ceil(ring * 2.0), out = (int)Math.ceil(ring) + 1;
      for (int x = 1; x <= 4; x++) {
         for (int z = -1; z <= 1; z++) {
            set(level, foot.offset(x, -1, z), Blocks.GRAVEL.defaultBlockState());
         }
         if (x < 4) {
            set(level, foot.offset(x, 0, 0), Blocks.RAIL.defaultBlockState().setValue(net.minecraft.world.level.block.RailBlock.SHAPE, net.minecraft.world.level.block.state.properties.RailShape.EAST_WEST));
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         set(level, foot.offset(0, 0, side * out), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
         for (int y = 1; y <= 3; y++) {
            set(level, foot.offset(0, y, side * out), Blocks.DARK_OAK_FENCE.defaultBlockState());
         }
         set(level, foot.offset(0, 4, side * out), side > 0 ? Blocks.LANTERN.defaultBlockState() : Blocks.REDSTONE_LAMP.defaultBlockState().setValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT, true));
      }
      set(level, foot.offset(0, high + 1, 0), Blocks.WAXED_CUT_COPPER.defaultBlockState());
      set(level, foot.offset(0, high + 2, 0), Blocks.BELL.defaultBlockState());
   }

   private static void set(ServerLevel level, BlockPos at, BlockState state) {
      if (level.getBlockState(at).canBeReplaced() || state.is(Blocks.GRAVEL) && level.getBlockState(at).is(net.minecraft.tags.BlockTags.DIRT)) {
         level.setBlock(at, state, 2);
      }
   }

   /** Steam and a spark; every half minute somebody whistles, a long way off. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      if (Math.floorMod(now, 600L) < 5) {
         SoundEvent horn = SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value();
         level.playSound(null, at.x, at.y, at.z, horn, SoundSource.HOSTILE, 0.8F, 1.6F);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.HOSTILE, 1.6F, 0.75F);
      }
      level.sendParticles(ParticleTypes.CLOUD, at.x, at.y - ring * 0.6, at.z, 2, 0.3, ring * 0.2, ring * 0.4, 0.02);
      if (level.random.nextInt(4) == 0) {
         level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 1, 0.1, ring * 0.3, ring * 0.3, 0);
      }
   }
}
