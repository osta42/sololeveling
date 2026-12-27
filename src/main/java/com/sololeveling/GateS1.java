package com.sololeveling;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate s1, The Giant's Anvil (docs/gates/s1-giants-anvil.md): the smithy of beings a hundred blocks high. Six pieces of
 * it hang over a lake of melt; on the anvil waits a smith of iron who was never finished, and over him the great hammer
 * that never came down.
 */
public final class GateS1 extends GatePlan {
   /** What the light, the sky and the sounds follow. */
   public static final int WAITS = 0, OPEN = 1, CALLS = 2, LAST_HEAT = 3, SILENT = 4, RINGS = 5, QUENCHES = 6, DAY = 7;
   /** Ticks his death takes; then the ending of the plan begins at its 0. */
   static final int DIES = 80;
   /** State of the smith as a thing: lying unlit, kneeling at the end. Bits 2 and 3 of the latter: his dents. */
   public static final int LIES = 0, KNEELS = 1;
   private static final int SIDE = 9;

   private static DeferredHolder<EntityType<?>, EntityType<GateS1Clinker>> clinker;
   private static DeferredHolder<EntityType<?>, EntityType<GateS1Nipper>> nipper;
   private static DeferredHolder<EntityType<?>, EntityType<GateS1Riveter>> riveter;
   private static DeferredHolder<EntityType<?>, EntityType<GateS1Wheeze>> wheeze;
   private static DeferredHolder<EntityType<?>, EntityType<GateS1Striker>> striker;
   private static DeferredHolder<EntityType<?>, EntityType<GateS1Chainhand>> chainhand;
   private static DeferredHolder<EntityType<?>, EntityType<GateS1Brazhal>> brazhal;

   /** What a running gate has standing about that only this class touches. */
   private static final class Fittings {
      FloorProp work, plank, nail, blade, side;
      boolean hornGone, water;
      int drum, quiet;
   }

   private static final Map<GateStage, Fittings> FITTINGS = new StageMap<>();

   private static Fittings of(GateStage stage) {
      return FITTINGS.computeIfAbsent(stage, s -> new Fittings());
   }

   public GateS1() {
      super("s1", 0xFF8A2A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:iron_block", 12, 16), GateSpoils.e("minecraft:anvil", 2, 4), GateSpoils.e("minecraft:magma_block", 48, 64));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-118, -56, -106, 118, 112, 108);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 16, 90);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -30);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 4, 42);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, 0, -14);
   }

   @Override
   public double lordReach() {
      return 24.0;
   }

   @Override
   public int sight() {
      return 16;
   }

   @Override
   public int fallBelow() {
      return -14;
   }

   @Override
   protected int fallBelow(GateStage stage) {
      return stage.mood() == LAST_HEAT ? -11 : this.fallBelow();
   }

   @Override
   public float fallCost() {
      return 0.10F;
   }

   @Override
   public boolean safe(double x, double y, double z) {
      GateS1Place.Piece on = GateS1Place.piece(x, z);
      return on != null && on.holds(x, z, 1.5) && Math.abs(y - on.y()) < 1.5 && !GateS1Place.hole(x, z);
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return this.safe(x, y, z) && (stage.mood() != LAST_HEAT || GateS1Place.ANVIL.holds(x, z, 1.5)) && !(GateS1Hammer.of(stage).busy() && GateS1Hammer.of(stage).under(x, z, 0.5));
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return stage.mood() == LAST_HEAT ? new BlockPos(0, 0, -14) : this.entry();
   }

   /** The anvil is not to be dug, nor any way to it. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return !(at.getX() >= -34 && at.getX() <= 53 && at.getZ() >= -52 && at.getZ() <= -8 && at.getY() < 8) && GateS1Place.piece(at.getX(), at.getZ()) != null;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.POLISHED_BASALT, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.WAXED_EXPOSED_CUT_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.SMALL_FLAME;
   }

   @Override
   protected void build(FloorCanvas c, int arrangement) {
      GateS1Place.build(c, arrangement);
   }

   @Override
   public List<String> shapes() {
      return GateS1Shapes.ALL;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateS1Shapes.make(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "hall", "lake", "hammer", "horn", "chain", "water", "cracks", "vicechain" -> 400.0;
         case "brazhal", "whole", "shadow", "blade", "plank0", "plank1", "coldnail" -> 200.0;
         default -> super.reach(shape);
      };
   }

   @Override
   public List<View> views() {
      List<View> out = new ArrayList<>(List.of(new View("doorstep", 0, 17, 88, 180, 6), new View("swage", 0, 16, 78, 180, 22), new View("horn", 50, 1, -30, 90, -4), new View("overhead", 0, 1, -30, 0, -88),
         new View("trough", 80, 6, -18, 180, 60), new View("bench", -58, 14, 74, 110, 8), new View("forge", 0, 6, 30, 180, 2), new View("asleep", 0, 3, -14, 180, 12)));
      String[] names = {"clinker", "nipper", "riveter", "wheeze", "striker", "chainhand"};
      int[] acts = {2, 4, 2, 2, 4, 3};
      for (int i = 0; i < names.length; i++) {
         for (int a = 0; a < acts[i]; a++) {
            out.add(new View(names[i] + a, 0, 6, 50, 180, 6, i == 0 ? 10 : 14, names[i], FloorMob.FIRST + a));
         }
      }
      for (int a = 0; a <= 15; a++) {
         out.add(new View("smith" + a, 0, 3, -10, 180, -6, 20, "brazhal", FloorMob.FIRST + a));
      }
      return out;
   }

   @Override
   protected void register() {
      clinker = FloorMob.type("gs1", "clinker", GateS1Clinker::new, 1.0F, 0.8F);
      nipper = FloorMob.type("gs1", "nipper", GateS1Nipper::new, 1.1F, 2.6F);
      riveter = FloorMob.type("gs1", "riveter", GateS1Riveter::new, 1.2F, 1.9F);
      wheeze = FloorMob.type("gs1", "wheeze", GateS1Wheeze::new, 1.5F, 2.2F);
      striker = FloorMob.type("gs1", "striker", GateS1Striker::new, 1.8F, 4.2F);
      chainhand = FloorMob.type("gs1", "chainhand", GateS1Chainhand::new, 1.6F, 3.4F);
      brazhal = FloorMob.type("gs1", "brazhal", GateS1Brazhal::new, 3.8F, 10.0F);
      NeoForge.EVENT_BUS.addListener(GateS1Brazhal::slide);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(clinker.get(), FloorMob.stats(0.5, 1.0, 0.30).build());
      event.put(nipper.get(), FloorMob.stats(1.0, 1.0, 0.27).build());
      event.put(riveter.get(), FloorMob.stats(1.0, 1.0, 0.24).build());
      event.put(wheeze.get(), FloorMob.stats(1.5, 1.0, 0.20).build());
      event.put(striker.get(), FloorMob.stats(6.0, 1.0, 0.22).build());
      event.put(chainhand.get(), FloorMob.stats(7.0, 1.0, 0.30).build());
      event.put(brazhal.get(), GateLord.lord(Rank.S, 1.6, 0.27).build());
   }

   @Override
   public int enemies() {
      return 31;
   }

   @Override
   public int areas() {
      return 4;
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   @Override
   public int endingTicks() {
      return DIES + 400;
   }

   // ---------------------------------------------------------------- who stands where

   /** Kind and places: C Clinker, N Nipper, R Riveter, W Wheeze, S Striker, H Chainhand. The elites first: a hunt keeps the first three. */
   private record Pack(char kind, double[]... at) {
   }

   private static double[] p(double x, double z) {
      return new double[] {x, z};
   }

   private static final Map<Integer, List<Pack>> FIRST = Map.of(
      1, List.of(new Pack('N', p(-78, 56), p(-74, 50)), new Pack('C', p(-60, 66), p(-64, 60), p(-70, 72))),
      2, List.of(new Pack('W', p(16, 28)), new Pack('R', p(12, 42), p(4, 32)), new Pack('N', p(-4, 50), p(0, 38)), new Pack('C', p(-16, 40), p(14, 56))),
      3, List.of(new Pack('H', p(70, 72)), new Pack('R', p(82, 48)), new Pack('C', p(62, 66), p(66, 72), p(78, 72), p(80, 56), p(60, 50))),
      4, List.of(new Pack('S', p(78, -16)), new Pack('W', p(78, -33), p(91, 12)), new Pack('R', p(91, -10), p(91, -30)), new Pack('N', p(65, 4), p(65, -10))),
      SIDE, List.of(new Pack('S', p(-78, -10)), new Pack('N', p(-70, 0)), new Pack('W', p(-88, -20)), new Pack('R', p(-68, -24))));
   private static final Map<Integer, List<Pack>> SECOND = Map.of(
      1, List.of(new Pack('R', p(82, 48)), new Pack('C', p(62, 66), p(66, 72), p(78, 72), p(80, 56), p(60, 50))),
      2, List.of(new Pack('H', p(78, 13)), new Pack('N', p(65, 4), p(91, 2)), new Pack('W', p(91, -20)), new Pack('R', p(78, -33)), new Pack('C', p(65, -8))),
      3, List.of(new Pack('S', p(0, 42)), new Pack('W', p(-16, 42)), new Pack('R', p(-15, 27), p(15, 40)), new Pack('C', p(3, 55), p(16, 56)), new Pack('N', p(2, 29))),
      4, List.of(new Pack('W', p(-90, 6), p(-82, -26)), new Pack('N', p(-70, 2), p(-80, 4), p(-76, -10)), new Pack('R', p(-88, -24), p(-68, -26))),
      SIDE, List.of(new Pack('S', p(-76, 60)), new Pack('C', p(-62, 66), p(-66, 50), p(-82, 70))));

   private static EntityType<? extends GateS1Thing> kind(char kind) {
      return switch (kind) {
         case 'C' -> clinker.get();
         case 'N' -> nipper.get();
         case 'R' -> riveter.get();
         case 'W' -> wheeze.get();
         case 'S' -> striker.get();
         default -> chainhand.get();
      };
   }

   private static boolean elite(char kind) {
      return kind == 'S' || kind == 'H';
   }

   /** Room for a body, on something, on a piece and not over a hole. */
   private static double[] room(GateStage stage, double x, double z, double wide) {
      double[] off = {0, 0, 2.5, 0, -2.5, 0, 0, 2.5, 0, -2.5, 4, 3, -4, 3, 4, -3, -4, -3, 6, 0, -6, 0, 0, 6, 0, -6};
      for (int i = 0; i < off.length; i += 2) {
         double px = x + off[i], pz = z + off[i + 1];
         GateS1Place.Piece on = GateS1Place.piece(px, pz);
         if (on == null || !on.holds(px, pz, 1.2)) {
            continue;
         }
         Vec3 at = stage.world(px, on.y(), pz);
         var box = new net.minecraft.world.phys.AABB(at.x - wide / 2, at.y + 0.02, at.z - wide / 2, at.x + wide / 2, at.y + 2.4, at.z + wide / 2);
         if (stage.level.noCollision(box) && !stage.level.noCollision(box.move(0, -1.2, 0)) && stage.level.getFluidState(BlockPos.containing(at)).isEmpty()) {
            return new double[] {px, on.y(), pz};
         }
      }
      GateS1Place.Piece on = GateS1Place.piece(x, z);
      return new double[] {x, on == null ? 4 : on.y(), z};
   }

   private GateS1Thing put(GateStage stage, int group, char kind, double x, double z) {
      EntityType<? extends GateS1Thing> type = kind(kind);
      double[] at = room(stage, x, z, type.getWidth());
      return stage.add(group, type, at[0], at[1], at[2], x > 30 ? 90 : x < -30 ? -90 : 0);
   }

   private void people(GateStage stage) {
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      Map<Integer, List<Pack>> all = stage.arrangement == 0 ? FIRST : SECOND;
      for (int group : new int[] {1, 2, 3, 4, SIDE}) {
         int left = !hunt ? 99 : group == SIDE ? 2 : 3;
         for (Pack pack : all.get(group)) {
            int many = elite(pack.kind) ? stage.elites(1) : pack.kind == 'W' ? pack.at.length : stage.count(pack.at.length);
            if (hunt) {
               many = Math.min(many, elite(pack.kind) ? many : Math.min(left, pack.at.length));
            }
            for (int i = 0; i < many; i++) {
               double[] at = pack.at[i % pack.at.length];
               double x = at[0], z = at[1];
               if (i >= pack.at.length) {
                  if (pack.kind == 'S') {
                     x += 6;
                  } else if (pack.kind == 'H') {
                     z += z > 40 ? -24 : 0;
                     x += z > 40 ? 0 : 10;
                  } else {
                     x += i % 2 == 0 ? 3 : -3;
                     z += 2.5;
                  }
               }
               if (group == SIDE && pack.kind == 'S' && i == 0 && stage.red) {
                  this.guest(stage, x, z);
               } else {
                  this.put(stage, group, pack.kind, x, z);
               }
            }
            left -= Math.min(left, many);
            if (left <= 0) {
               break;
            }
         }
      }
   }

   /** In a red gate a guest stands among the giants' things as one more piece of ironwork; without that mod, the First Striker. */
   private void guest(GateStage stage, double x, double z) {
      double[] at = room(stage, x, z, 1.8);
      Mob other = stage.pack("mowziesmobs:ferrous_wroughtnaut", at[0], at[1], at[2], -90);
      if (other == null && this.put(stage, SIDE, 'S', x, z) instanceof GateS1Striker one) {
         one.first();
      }
   }

   // ---------------------------------------------------------------- it seals

   @Override
   protected void begin(GateStage stage) {
      GateS1Hammer hammer = GateS1Hammer.of(stage);
      Fittings f = of(stage);
      int arr = stage.arrangement;
      // as this clear needs it, whatever happened here before
      lay(stage, GateS1Place.horn(), true);
      boolean stands = stage.clear == GateRoll.Clear.PURGE;
      lay(stage, planked(arr), !stands);
      lay(stage, GateS1Place.greatBlade(), false);
      lay(stage, GateS1Place.ladle(), stage.clear == GateRoll.Clear.HOLD);
      for (int side = -1; side <= 1; side += 2) {
         fence(stage, side, false);
      }
      daylight(stage, 0);
      hammer.raise();
      f.plank = null;
      if (stands) {
         f.plank = arr == 0 ? stage.prop("plank0", 46, 0, -30, 0, 0) : stage.prop("plank1", -33, 0, -26, 180, 0);
      }
      if (stage.clear == GateRoll.Clear.PURGE) {
         f.work = stage.prop("brazhal", 0, 0, -32, 0, LIES).size(2.1F);
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         f.nail = stage.prop("coldnail", 0, 4, 42, 0, 0);
         f.blade = stage.prop("blade", 0, 4, 25, 0, 0);
      } else {
         this.people(stage);
         // what the side way can take from him: a rivet that begins to glow once nobody guards it
         f.side = arr == 0 ? stage.prop("rivet", -70, 6.2, -25.4, 0, 2, 2.4F, 2.6F, (prop, hunter) -> this.valve(stage, prop))
            : stage.prop("rivet", -79.2, 13.6, 60, -90, 2, 2.4F, 2.6F, (prop, hunter) -> this.vice(stage, prop));
         f.side.size(2.2F);
      }
      // the one tool here that fits a hunter's hand
      stage.prop("little", 80, -3, -24, 25, 0, 1.2F, 1.0F, (prop, hunter) -> {
         stage.find(hunter);
         stage.memory.put("little", 1);
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 80, -2, -24, 2.0F, 1.2F);
         prop.discard();
      });
      // once, far away; then never again until he fights
      stage.after(30, () -> stage.sound(SoundEvents.ANVIL_LAND, 0, 2, -30, 9.0F, 1.6F));
   }

   private void valve(GateStage stage, FloorProp prop) {
      if (this.guarded(stage, prop)) {
         return;
      }
      GateS1Hammer.of(stage).valve = true;
      GateS1Hammer.of(stage).hall.state(1);
      prop.discard();
      stage.sound(SoundEvents.BREEZE_IDLE_AIR, -78, 8, -8, 5.0F, 0.5F);
      stage.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, -70, 6, -26, 2.0F, 0.5F);
      stage.say("valve");
   }

   private void vice(GateStage stage, FloorProp prop) {
      if (this.guarded(stage, prop)) {
         return;
      }
      GateS1Hammer.of(stage).vice = true;
      GateS1Hammer.of(stage).hall.state(2);
      prop.discard();
      stage.prop("vicechain", -84, 18, 60, 0, 0);
      stage.sound(SoundEvents.GRINDSTONE_USE, -84, 14, 60, 3.0F, 0.5F);
      stage.sound(SoundEvents.CHAIN_FALL, -80, 18, 60, 5.0F, 0.5F);
      stage.say("vice");
   }

   private boolean guarded(GateStage stage, FloorProp prop) {
      return stage.won || prop.state() != 3;
   }

   /** The plank without what of it lies on the horn, which goes when the horn goes. */
   private static Map<BlockPos, BlockState> planked(int arrangement) {
      return GateS1Place.plank(arrangement);
   }

   /** Lays these blocks, or takes them away again; what is something else stays. */
   private static void lay(GateStage stage, Map<BlockPos, BlockState> blocks, boolean there) {
      Map<BlockPos, BlockState> horn = there ? Map.of() : GateS1Place.horn();
      blocks.forEach((at, state) -> {
         BlockPos pos = stage.middle.offset(at);
         BlockState now = stage.level.getBlockState(pos);
         if (there ? now.isAir() || now.canBeReplaced() : now.is(state.getBlock()) && (blocks.size() == horn.size() || !horn.containsKey(at) || !horn.get(at).is(now.getBlock()))) {
            stage.level.setBlock(pos, there ? state : Blocks.AIR.defaultBlockState(), 2 | 16);
         }
      });
   }

   private static void daylight(GateStage stage, int level) {
      for (BlockPos at : GateS1Place.daylight()) {
         BlockPos pos = stage.middle.offset(at);
         BlockState now = stage.level.getBlockState(pos);
         if (level == 0 ? now.is(Blocks.LIGHT) && now.getValue(LightBlock.LEVEL) == 15 : now.isAir() || now.is(Blocks.LIGHT)) {
            stage.level.setBlock(pos, level == 0 ? Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 7) : Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level), 2);
         }
      }
   }

   /** So that nobody walks through the great hammer once it has been laid down. */
   private static void fence(GateStage stage, int side, boolean there) {
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
      for (int x = -9; x <= 9; x++) {
         for (int z = -16; z <= 16; z++) {
            if (Math.abs(x) < 9 && Math.abs(z) < 16) {
               continue;
            }
            for (int y = 0; y < 14; y++) {
               at.set(stage.middle.getX() + side * 17 + x, stage.middle.getY() + y, stage.middle.getZ() - 30 + z);
               BlockState now = stage.level.getBlockState(at);
               if (there ? now.isAir() || now.is(Blocks.LIGHT) : now.is(Blocks.BARRIER)) {
                  stage.level.setBlock(at, there ? Blocks.BARRIER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the way to him

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group == this.areas()) {
         stage.sound(SoundEvents.CHAIN_STEP, 0, 20, 0, 4.0F, 0.5F);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      stage.mood(OPEN);
      Fittings f = of(stage);
      int arr = stage.arrangement;
      double x = arr == 0 ? 54 : -47;
      // the first sound the hammer has made
      stage.sound(SoundEvents.WARDEN_HEARTBEAT, 8, 40, -38, 8.0F, 0.5F);
      stage.sound(SoundEvents.CHAIN_FALL, 8, 40, -38, 8.0F, 0.5F);
      if (f.plank == null) {
         return;
      }
      f.plank.state(1);
      stage.sound(SoundEvents.CHAIN_BREAK, x, 20, -28, 5.0F, 0.5F);
      stage.after(24, () -> {
         lay(stage, planked(arr), true);
         f.plank.discard();
         f.plank = null;
         stage.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, x, 2, -28, 5.0F, 0.6F);
         Vec3 at = stage.world(x, 2, -28);
         stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 40, 6, 0.4, 3, 0.05);
      });
   }

   @Override
   protected void lord(GateStage stage) {
      Fittings f = of(stage);
      if (f.work != null) {
         f.work.discard();
         f.work = null;
      }
      GateS1Brazhal lord = stage.lord(brazhal.get(), 0, 0, -32, 0);
      if (lord == null) {
         return;
      }
      stage.sound(SoundEvents.FIRECHARGE_USE, 0, 4, -30, 5.0F, 0.5F);
      if (stage.mood() < OPEN) {
         stage.mood(OPEN);
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         lord.fetchNail();
      }
   }

   /** He has pulled it out of its block. */
   void nailTaken(GateStage stage) {
      Fittings f = of(stage);
      if (f.nail != null) {
         f.nail.discard();
         f.nail = null;
      }
   }

   /** He is back with it, and the great blade comes down for whoever would follow. */
   void nailSet(GateStage stage) {
      Fittings f = of(stage);
      f.nail = stage.prop("coldnail", 24.5, 0, -47.5, 0, 1);
      stage.sound(SoundEvents.ANVIL_LAND, 24, 1, -47, 3.0F, 1.2F);
      if (f.blade != null) {
         f.blade.state(1);
         stage.sound(SoundEvents.CHAIN_BREAK, 0, 20, 8, 5.0F, 0.5F);
         stage.after(24, () -> {
            lay(stage, GateS1Place.greatBlade(), true);
            f.blade.state(2);
            stage.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 0, 2, -8, 5.0F, 0.6F);
         });
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      if (phase == 2) {
         stage.mood(CALLS);
         return;
      }
      stage.mood(LAST_HEAT);
      GateS1Hammer hammer = GateS1Hammer.of(stage);
      Fittings f = of(stage);
      hammer.rise(GateS1Place.LAKE_HIGH, 600);
      f.hornGone = false;
      for (int i = 0; i < 2; i++) {
         int n = i, x = GateS1Place.SHACKLES[i][0], z = GateS1Place.SHACKLES[i][1];
         stage.after(40 + i * 20, () -> {
            hammer.chains[n].state(1);
            stage.sound(SoundEvents.CHAIN_BREAK, x, 8, z, 6.0F, 0.5F);
            stage.sound(SoundEvents.CHAIN_FALL, x, 20, z, 6.0F, 0.5F);
         });
      }
      // the joint lights up, and a second and a half later it is gone
      stage.after(60, () -> {
         if (!stage.won) {
            hammer.hornShape = stage.prop("horn", 0, 0, -30, 0, 0);
            stage.sound(SoundEvents.LAVA_AMBIENT, 34, 0, -30, 5.0F, 0.5F);
         }
      });
      stage.after(120, () -> {
         if (hammer.hornShape == null || f.hornGone || stage.won) {
            return;
         }
         f.hornGone = true;
         if (stage.arrangement == 0) {
            Map<BlockPos, BlockState> lying = new LinkedHashMap<>(planked(0));
            lying.keySet().removeIf(at -> at.getX() > 53);
            lay(stage, lying, false);
         }
         lay(stage, GateS1Place.horn(), false);
         hammer.hornShape.state(1);
         stage.sound(SoundEvents.SHIELD_BREAK, 40, 0, -30, 7.0F, 0.5F);
         stage.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 40, 0, -30, 6.0F, 0.5F);
         stage.after(90, () -> hammer.hornShape.discard());
      });
   }

   // ---------------------------------------------------------------- a hold

   private static final String[] WAVES = {"CCCCN", "NNRR", "CCCCCW", "HNN", "RRRWWCC", "SNNWR"};

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      double[][] ends = stage.arrangement == 0 ? new double[][] {{-58, 55}, {58, 55}} : new double[][] {{-66, 6}, {66, 8}};
      if (wave > WAVES.length) {
         // a red gate's last: the First Striker
         if (this.come(stage, 'S', ends[0], 0) instanceof GateS1Striker one) {
            one.first();
         }
         for (int i = 0; i < 3; i++) {
            this.come(stage, 'C', ends[1], i);
         }
         return;
      }
      Map<Character, Integer> many = new LinkedHashMap<>();
      for (char kind : WAVES[Math.max(1, wave) - 1].toCharArray()) {
         many.merge(kind, 1, Integer::sum);
      }
      int n = 0;
      for (Map.Entry<Character, Integer> one : many.entrySet()) {
         int count = elite(one.getKey()) ? stage.elites(1) : one.getKey() == 'W' ? one.getValue() : stage.count(one.getValue());
         for (int i = 0; i < count; i++) {
            // the first wave shows one bridge, then the other; the later ones both at once
            this.come(stage, one.getKey(), ends[(n + wave) % 2], n / 2);
            n++;
         }
      }
   }

   private GateS1Thing come(GateStage stage, char kind, double[] end, int n) {
      double out = Math.signum(end[0]);
      GateS1Thing one = this.put(stage, stage.waveGroup(), kind, end[0] + out * (n / 3) * 3.0, end[1] + (n % 3 - 1) * 3.0);
      if (one != null) {
         one.rouse();
      }
      return one;
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateS1Hammer hammer = GateS1Hammer.of(stage);
      Fittings f = of(stage);
      hammer.tick();
      if (f.side != null && f.side.state() == 2 && stage.age % 20 == 0 && stage.age > 40 && stage.down(SIDE)) {
         f.side.state(3);
         stage.sound(SoundEvents.FIRECHARGE_USE, f.side.getX() - stage.middle.getX(), 8, f.side.getZ() - stage.middle.getZ(), 1.5F, 1.2F);
      }
      if (stage.won) {
         if (stage.mood() == DAY) {
            this.rain(stage);
         }
         return;
      }
      if (stage.clear == GateRoll.Clear.PURGE && stage.mood() == WAITS && stage.age % 20 == 0) {
         // nobody has to look for the last of them: after 25 quiet seconds the nearest group comes
         f.quiet = stage.awake() == 0 && stage.past(74) ? f.quiet + 1 : 0;
         if (f.quiet >= 25) {
            f.quiet = 0;
            this.nearestComes(stage);
         }
      }
      if (stage.age % 97 == 0) {
         stage.sound(SoundEvents.LAVA_AMBIENT, stage.level.random.nextInt(120) - 60, hammer.lakeY() + 20, stage.level.random.nextInt(120) - 60, 6.0F, 0.5F);
      }
      if (stage.age % 200 == 0) {
         // the furnace breathes: five in, five out
         stage.sound(SoundEvents.BREEZE_IDLE_AIR, 0, 30, -80, 9.0F, 0.5F);
      }
      if (stage.age % 100 == 50 && stage.near(80, -24, 40)) {
         Vec3 at = stage.world(80.5, 3.1, -23.5);
         stage.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 2, 0.2, 0.0, 0.2, 0.005);
      }
      if (stage.age % 6 == 0) {
         for (ServerPlayer player : stage.hunters()) {
            GateS1Place.Piece on = GateS1Place.piece(stage.x(player.getX()), stage.z(player.getZ()));
            if (on == null) {
               continue;
            }
            // sparks that rise past the edge nearest to them
            double x = stage.level.random.nextBoolean() ? on.x0() - 1 : on.x1() + 2, z = on.z0() + stage.level.random.nextInt(on.z1() - on.z0());
            Vec3 at = stage.world(x, on.y() - 3, z);
            stage.level.sendParticles(player, ParticleTypes.LAVA, true, at.x, at.y, at.z, 1, 0.3, 0.2, 0.3, 0.0);
            if (on == GateS1Place.DOORSTEP) {
               stage.level.sendParticles(player, ParticleTypes.WHITE_ASH, true, at.x + (x < 0 ? 16 : -16), at.y + 8, at.z, 6, 9, 4, 6, 0.0);
            } else if (on == GateS1Place.TROUGH) {
               Vec3 over = stage.world(78, 14, -10);
               stage.level.sendParticles(player, ParticleTypes.DRIPPING_WATER, true, over.x, over.y, over.z, 2, 8, 0.5, 16, 0.0);
            }
         }
      }
      if (stage.mood() == LAST_HEAT && stage.lord() != null && stage.lord().isAlive()) {
         // a low drum, in the time of the taps
         int beat = f.drum++ % 64;
         if (beat == 0 || beat == 28 || beat == 42) {
            for (ServerPlayer player : stage.hunters()) {
               player.playNotifySound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, 0.8F, 0.5F);
            }
         }
      }
   }

   private void nearestComes(GateStage stage) {
      FloorMob nearest = null;
      double least = Double.MAX_VALUE;
      for (int group = 1; group <= this.areas(); group++) {
         for (FloorMob mob : stage.group(group)) {
            for (ServerPlayer player : stage.hunters()) {
               double far = mob.distanceToSqr(player);
               if (mob.isAlive() && far < least) {
                  least = far;
                  nearest = mob;
               }
            }
         }
      }
      if (nearest != null) {
         nearest.rouse();
      }
   }

   private void rain(GateStage stage) {
      if (stage.age % 2 == 0) {
         for (ServerPlayer player : stage.watchers()) {
            stage.level.sendParticles(player, ParticleTypes.FALLING_WATER, true, player.getX(), player.getY() + 9, player.getZ(), 7, 9, 1, 9, 0.0);
         }
      }
      if (stage.age % 60 == 0) {
         for (ServerPlayer player : stage.watchers()) {
            player.playNotifySound(SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.35F, 0.9F);
         }
      }
   }

   // ---------------------------------------------------------------- the end of it

   private static double kept(GateStage stage, String key, int otherwise) {
      return stage.memory.getOrDefault(key, otherwise) / 100.0;
   }

   @Override
   protected void ending(GateStage stage, int tick) {
      GateS1Hammer hammer = GateS1Hammer.of(stage);
      Fittings f = of(stage);
      double x = kept(stage, "x", 400), z = kept(stage, "z", -3400);
      int away = x >= 0 ? -1 : 1;
      if (tick == 0) {
         stage.mood(SILENT);
         hammer.still();
         hammer.clean();
      }
      int t = tick - DIES;
      if (t < 0) {
         return;
      }
      if (t < 104) {
         this.aside(stage, x, z, 11.0);
      }
      switch (t) {
         case 0 -> f.work = stage.prop("brazhal", x, 0, z, 0, KNEELS | stage.memory.getOrDefault("dents", 0) << 2).size(2.1F);
         case 30 -> stage.sound(SoundEvents.ANVIL_LAND, x, 0, z, 6.0F, 1.6F);
         case 50 -> {
            hammer.end(x, z, away > 0 ? 0 : 180, GateS1Hammer.STRAIGHT);
            stage.sound(SoundEvents.CHAIN_FALL, x, 30, z, 7.0F, 0.5F);
            stage.sound(SoundEvents.WARDEN_HEARTBEAT, x, 30, z, 7.0F, 0.6F);
         }
         case 70 -> stage.sound(SoundEvents.CHAIN_FALL, x, 30, z, 7.0F, 0.8F);
         case 104 - GateS1Hammer.FALLS -> hammer.end(x, z, away > 0 ? 0 : 180, GateS1Hammer.LAST);
         case 104 -> this.finished(stage, f, x, z);
         case 116 -> {
            // his place under the hammer, where nobody sees it
            f.work.discard();
            f.work = stage.prop("whole", x, 0, z, 0, stage.memory.getOrDefault("little", 0)).size(2.1F);
         }
         case 150 -> {
            hammer.end(x, z, away > 0 ? 0 : 180, GateS1Hammer.ASIDE);
            stage.sound(SoundEvents.CHAIN_FALL, x, 12, z, 5.0F, 0.6F);
         }
         case 190 -> {
            this.aside(stage, away * 17, -30, 0);
            hammer.end(away * 17, -30, away > 0 ? 0 : 180, GateS1Hammer.LAID);
            stage.sound(SoundEvents.ANVIL_LAND, away * 17, 1, -30, 3.0F, 0.5F);
         }
         case 200 -> stage.sound(SoundEvents.CHAIN_PLACE, x, 12, z, 4.0F, 0.6F);
         case 215 -> {
            stage.mood(QUENCHES);
            stage.prop("water", 0, 0, -97, 0, 0);
            stage.sound(SoundEvents.CHAIN_FALL, 0, 60, -90, 9.0F, 0.5F);
         }
         case 330 -> {
            stage.mood(DAY);
            daylight(stage, 15);
         }
         case 372 -> stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, x, 2, z, 2.0F, 0.5F);
         default -> {
         }
      }
      if (t > 150 && t < 190) {
         double k = (t - 150) / 40.0;
         k = k * k * (3 - 2 * k);
         hammer.carry(x + (away * 17 - x) * k, z + (-30 - z) * k);
         this.aside(stage, hammer.x(), hammer.z(), 10.5);
      }
      if (t >= 184 && t < 196) {
         this.square(stage, away * 17);
      }
      if (t == 196) {
         fence(stage, away, true);
      }
      if (t >= 215 && t < 330 && t % 5 == 0) {
         this.hiss(stage, t);
      }
   }

   /** Hunters are moved gently out from under what is coming. */
   private void aside(GateStage stage, double x, double z, double reach) {
      for (ServerPlayer player : stage.watchers()) {
         double dx = stage.x(player.getX()) - x, dz = stage.z(player.getZ()) - z, d = Math.hypot(dx, dz);
         if (d < reach && Math.abs(stage.y(player.getY())) < 4) {
            // never toward an edge that is near
            double tx = Math.abs(stage.x(player.getX())) > 27 ? -Math.signum(stage.x(player.getX())) : dx / Math.max(0.1, d), tz = stage.z(player.getZ()) > -14 ? -0.6 : stage.z(player.getZ()) < -46 ? 0.6 : dz / Math.max(0.1, d);
            player.setDeltaMovement(tx * 0.24, player.getDeltaMovement().y, tz * 0.24);
            player.hurtMarked = true;
         }
      }
   }

   /** Out of the square where the hammer is laid, toward the middle of the anvil. */
   private void square(GateStage stage, double x) {
      for (ServerPlayer player : stage.watchers()) {
         double px = stage.x(player.getX()), pz = stage.z(player.getZ());
         if (Math.abs(px - x) < 11 && Math.abs(pz + 30) < 18 && Math.abs(stage.y(player.getY())) < 16) {
            Vec3 at = stage.world(x > 0 ? 4.5 : -4.5, 0, -15.5);
            player.teleportTo(stage.level, at.x, at.y, at.z, player.getYRot(), player.getXRot());
         }
      }
   }

   /** One great clean note. Every blow before was cracked: this is what it should have been. */
   private void finished(GateStage stage, Fittings f, double x, double z) {
      stage.mood(RINGS);
      for (ServerPlayer player : stage.watchers()) {
         player.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.AMBIENT, 1.6F, 0.5F);
         player.playNotifySound(SoundEvents.ANVIL_LAND, SoundSource.AMBIENT, 1.2F, 0.8F);
         player.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 2.0F, 0.5F);
      }
      for (int again = 1; again <= 5; again++) {
         float left = 1.4F - again * 0.24F;
         stage.after(again * 28, () -> stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, x, 4, z, left * 4.0F, 0.5F));
      }
      for (int ring = 0; ring < 13; ring++) {
         double r = 10 + ring * 2.2;
         stage.after(ring * 2, () -> {
            for (int i = 0; i < 40; i++) {
               double a = i * Math.PI / 20;
               Vec3 at = stage.world(x + Math.cos(a) * r, 0.4, z + Math.sin(a) * r);
               stage.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 0, Math.cos(a) * 0.2, 0.12, Math.sin(a) * 0.2, 1.0);
            }
         });
      }
   }

   /** The black goes over the lake from north to south, with steam over it. */
   private void hiss(GateStage stage, int t) {
      double z = -100 + (t - 215) / 105.0 * 200, y = GateS1Hammer.of(stage).lakeY();
      if (t % 10 == 0) {
         stage.sound(SoundEvents.LAVA_EXTINGUISH, stage.level.random.nextInt(100) - 50, y + 4, z, 9.0F, 0.6F - (t - 215) * 0.0008F);
      }
      for (int i = 0; i < 14; i++) {
         Vec3 at = stage.world(stage.level.random.nextInt(200) - 100, y + 2 + stage.level.random.nextInt(9), z + stage.level.random.nextInt(24) - 12);
         for (ServerPlayer player : stage.watchers()) {
            if (player.getEyePosition().distanceToSqr(at) > 6 * 6) {
               stage.level.sendParticles(player, ParticleTypes.CAMPFIRE_COSY_SMOKE, true, at.x, at.y, at.z, 2, 3, 1, 3, 0.02);
            }
         }
      }
   }

   // ---------------------------------------------------------------- its stone in the world

   /** An anvil at either foot, an arm of beams over each, and a chain with a lantern that hangs from it. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int high = (int)Math.ceil(ring * 2.0) - 1, out = (int)Math.ceil(ring) + 1;
      BlockState post = Blocks.POLISHED_BASALT.defaultBlockState(), beam = post.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
      for (int side = -1; side <= 1; side += 2) {
         for (int dz = 2; dz <= out + 1; dz++) {
            set(level, foot.offset(1, high + 1, side * dz), beam);
         }
         for (int dy = 0; dy < 3 + side; dy++) {
            set(level, foot.offset(1, high - dy, side * (out + 1)), Blocks.CHAIN.defaultBlockState());
         }
         set(level, foot.offset(1, high - 3 - side, side * (out + 1)), Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
         set(level, foot.offset(-2, 0, side * 3), Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST));
      }
      // the giants' hammer, small, over the crown
      for (int dx = 0; dx <= 2; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (int dy = 0; dy <= 1; dy++) {
               set(level, foot.offset(dx, high + 4 + dy, dz), (dy == 0 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState());
            }
         }
      }
   }

   private static void set(ServerLevel level, BlockPos at, BlockState state) {
      if (level.getBlockState(at).canBeReplaced()) {
         level.setBlock(at, state, 2);
      }
   }

   /** Sparks that fall out of the ring, and very far inside it, now and then, a tap. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      level.sendParticles(ParticleTypes.LAVA, at.x, at.y - ring * 0.4, at.z, 1, 0.3, 0.3, ring * 0.4, 0.0);
      long beat = Math.floorMod(now, 200L);
      // the caller comes every few ticks: one of these windows is met once
      if (beat < 5 || beat >= 28 && beat < 33 || beat >= 42 && beat < 47) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.16F, 1.6F);
      }
   }
}
