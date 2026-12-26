package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * Floor 9 of the descent, the Root Chapel (docs/floors/09-root-chapel.md): a wooden chapel a tree has grown through. The
 * place is {@link Floor09Tree}, what is carved {@link Floor09Shapes} and {@link Floor09Hall}, its creatures
 * {@link Floor09Mobs}; here is the fight.
 */
public final class Floor09 extends FloorPlan {
   private static final Map<FloorStage, Fight> FIGHTS = new WeakHashMap<>();
   /** Where the white lamp's light falls once all is done: places left empty by the plan. */
   private static final int[][] WHITE = {{0, 7, -43}, {-3, 6, -39}, {3, 6, -39}, {0, 6, -35}, {0, 3, -27}, {0, 3, -20}, {0, 3, -12}};

   public Floor09() {
      super(9);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-Floor09Tree.X, Floor09Tree.LOW, -Floor09Tree.Z, Floor09Tree.X, Floor09Tree.HIGH, Floor09Tree.Z);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 64);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 4, -38);
   }

   @Override
   public int fallBelow() {
      return -17;
   }

   /** Verdant Mending is reshaped here: what is made of root mends only by drinking the green ({@link Floor09Mobs.Root}). */
   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public double reach(String shape) {
      // the light runs out along every bough
      return shape.equals("glow") ? 100.0 : super.reach(shape);
   }

   // ---------------------------------------------------------------- blocks

   @Override
   protected void build(FloorCanvas c) {
      Floor09Tree t = Floor09Tree.get();
      for (int x = -Floor09Tree.X; x <= Floor09Tree.X; x++) {
         for (int y = Floor09Tree.LOW; y <= Floor09Tree.HIGH; y++) {
            for (int z = -Floor09Tree.Z; z <= Floor09Tree.Z; z++) {
               byte m = t.get(x, y, z);
               if (m == Floor09Tree.WALL) {
                  c.set(x, y, z, Sculpt.WALL);
               } else if (m >= Floor09Tree.LIGHT) {
                  c.set(x, y, z, light(m - Floor09Tree.LIGHT));
               } else if (m != Floor09Tree.NONE) {
                  c.set(x, y, z, block(m, x, y, z));
               }
            }
         }
      }
   }

   private static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static BlockState log(Block block, Direction.Axis along) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along);
   }

   private static BlockState block(byte m, int x, int y, int z) {
      double p = Sculpt.hash(x, y * 7 + 3, z);
      return switch (m) {
         // boards run north: one plank is four blocks long
         case Floor09Tree.BOARDS -> (Sculpt.hash(x, 1, Math.floorDiv(z + (x & 1) * 2, 4)) < .13 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS).defaultBlockState();
         case Floor09Tree.RUNNER -> Blocks.RED_WOOL.defaultBlockState();
         case Floor09Tree.LATTICE -> Blocks.MANGROVE_ROOTS.defaultBlockState();
         case Floor09Tree.CHANCEL -> {
            double near = Math.hypot(x, z - Floor09Tree.TZ), soil = Sculpt.blob(x + 90, z + 120, 21);
            yield (near < 17 ? p < .45 ? Blocks.ROOTED_DIRT : p < .8 ? Blocks.PACKED_MUD : Blocks.MUDDY_MANGROVE_ROOTS : soil > .56 ? p < .7 ? Blocks.PACKED_MUD : Blocks.ROOTED_DIRT : Sculpt.hash(x, 1, Math.floorDiv(z, 4)) < .13 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS).defaultBlockState();
         }
         case Floor09Tree.PORCH -> (Math.abs(x) == 4 || p < .1 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES).defaultBlockState();
         case Floor09Tree.PORCHWALL -> (p < .1 ? Blocks.CRACKED_DEEPSLATE_BRICKS : y == 0 || y == 6 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
         case Floor09Tree.STAVE -> ((x + z & 1) == 0 ? Blocks.DARK_OAK_PLANKS : Sculpt.hash(x, 4, z) < .25 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS).defaultBlockState();
         case Floor09Tree.FOOT -> Blocks.POLISHED_DEEPSLATE.defaultBlockState();
         case Floor09Tree.ROOF -> (Sculpt.hash(Math.floorDiv(x, 2), y, z) < .18 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS).defaultBlockState();
         case Floor09Tree.RIB -> Blocks.DARK_OAK_WOOD.defaultBlockState();
         case Floor09Tree.POST -> log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y);
         case Floor09Tree.TIE -> log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X);
         case Floor09Tree.PURLIN -> log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z);
         case Floor09Tree.COPPER -> Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState();
         case Floor09Tree.CAVE -> {
            double rock = Sculpt.blob(x + 3 * y + 300, z + 2 * y + 300, 33);
            yield (rock > .62 ? p < .7 ? Blocks.TUFF : Blocks.DEEPSLATE : p < .3 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE).defaultBlockState();
         }
         case Floor09Tree.MUD -> (p < .22 ? Blocks.PACKED_MUD : Blocks.MUD_BRICKS).defaultBlockState();
         case Floor09Tree.CRYPT -> (p < .1 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES).defaultBlockState();
         case Floor09Tree.BARK -> Blocks.MANGROVE_WOOD.defaultBlockState();
         case Floor09Tree.FOLD -> Blocks.DARK_OAK_WOOD.defaultBlockState();
         case Floor09Tree.STRIPPED -> Blocks.STRIPPED_MANGROVE_WOOD.defaultBlockState();
         case Floor09Tree.SLAB -> (y < 0 ? Blocks.DEEPSLATE_TILE_SLAB : Blocks.DARK_OAK_SLAB).defaultBlockState();
         case Floor09Tree.SOUTH -> Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
         case Floor09Tree.EAST -> Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST);
         case Floor09Tree.FENCE -> Blocks.DARK_OAK_FENCE.defaultBlockState();
         case Floor09Tree.HANGING -> Blocks.HANGING_ROOTS.defaultBlockState();
         default -> Blocks.DEEPSLATE.defaultBlockState();
      };
   }

   // ---------------------------------------------------------------- shapes, pictures, creatures

   @Override
   public List<String> shapes() {
      return List.of("hall", "altar", "glow", "burl", "knot", "drop", "splash", "fence", "spike", "coal", "pew", "kneeler", "censer", "verger", "graft");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor09Shapes.draw(name, s);
   }

   @Override
   public List<View> views() {
      List<View> all = new ArrayList<>(List.of(new View("lift", 0, .5, 61, 180, -4), new View("nave", 0, .5, 28, 180, -12), new View("tree", 0, .5, -16, 180, -26), new View("crown", -14, .5, -14, 200, -55), new View("altar", 0, 4.5, -35, 180, -4),
         new View("sewn", 13, 4.5, -72, 50, -8), new View("under", 0, -11.5, 14, 180, -6), new View("coats", -6, .5, 47, 90, 0), new View("gable", 0, 12, 2, 0, 0), new View("high", -20, 20, 34, 212, 16), new View("burl", -24, .5, 11, 180, 12)));
      // the moment and the end are played by the hall and the altar themselves: look at them as they go
      all.add(new View("moment", -8, .5, -20, 185, -20, 130, "kneeler", Floor09Mobs.SHOW_MOMENT));
      all.add(new View("end", 3, 4.5, -36, 175, 0, 160, "kneeler", Floor09Mobs.SHOW_END));
      String[] who = {"kneeler", "kneeler", "censer", "censer", "verger", "verger", "verger", "graft", "graft", "graft", "kneeler", "kneeler", "censer", "verger", "graft"};
      int[] act = {Floor09Mobs.Kneeler.HANDS, Floor09Mobs.Kneeler.BOW, Floor09Mobs.Censer.SWING, Floor09Mobs.Censer.SMOKE, Floor09Mobs.Verger.ROD, Floor09Mobs.Verger.RAIL, Floor09Mobs.Verger.THRUST, Floor09Mobs.Graft.PALE, Floor09Mobs.Graft.BLACK, Floor09Mobs.Graft.RED,
         Floor09Mobs.Kneeler.LIFT, Floor09Mobs.Kneeler.SLIDE, Floor09Mobs.Censer.WHEEL, Floor09Mobs.Verger.PEW, Floor09Mobs.Graft.GRASP};
      int[] after = {13, 26, 16, 24, 20, 44, 18, 14, 28, 26, 16, 18, 18, 22, 21};
      for (int i = 0; i < who.length; i++) {
         all.add(new View(who[i] + "-" + act[i], 0, .5, -10, 180, -6, after[i], who[i], act[i]));
      }
      return all;
   }

   @Override
   protected void register() {
      Floor09Mobs.register();
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      Floor09Mobs.attributes(event);
   }

   @Override
   public int enemies() {
      return 15;
   }

   // ---------------------------------------------------------------- the fight

   static Fight fight(FloorStage stage) {
      return stage == null ? null : FIGHTS.get(stage);
   }

   @Override
   protected void begin(FloorStage stage) {
      Fight fight = new Fight(stage);
      FIGHTS.put(stage, fight);
      fight.begin();
   }

   @Override
   protected void tick(FloorStage stage) {
      Fight fight = fight(stage);
      if (fight != null) {
         fight.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      Fight fight = fight(stage);
      if (fight != null) {
         fight.over();
      }
   }

   /** Green on the floor: it burns hunters and mends what is made of root. */
   static final class Pool {
      final double x, y, z, r;
      /** Ticks left, or below 0 for one that a burl feeds. */
      int left;

      Pool(double x, double y, double z, double r, int left) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.r = r;
         this.left = left;
      }
   }

   /** What one fight on this floor remembers. */
   static final class Fight {
      final FloorStage stage;
      final List<Pool> pools = new ArrayList<>();
      private final Pool[] fed = new Pool[4];
      private final FloorProp[] burls = new FloorProp[5];
      private final int[] blows = new int[5];
      private final Set<Integer> woken = new HashSet<>();
      FloorProp hall, altar;
      boolean drunk;
      private boolean raining;
      private int quiet, last = -1;

      Fight(FloorStage stage) {
         this.stage = stage;
      }

      void begin() {
         FloorStage s = this.stage;
         // the place may have been fought in before
         for (int[] w : WHITE) {
            this.lay(w[0], w[1], w[2], Floor09Tree.get().open(w[0], w[1], w[2]) ? Blocks.AIR.defaultBlockState() : null);
         }
         this.hall = s.prop("hall", 0, 0, 0, 0, 0);
         this.altar = s.prop("altar", 0, 4, -45, 0, 0);
         for (int i = 0; i < 4; i++) {
            double[] b = Floor09Tree.BURLS[i];
            int n = i;
            this.lay((int)b[0], (int)b[1] + 1, (int)b[2], Blocks.BARRIER.defaultBlockState());
            this.pools.add(this.fed[i] = new Pool(b[0], b[1], b[2], 3.9, -1));
            this.burls[i] = s.prop("burl", b[0], b[1], b[2], 0, 0, 2.5F, 2.3F, (burl, hunter) -> this.struck(n));
         }
         this.burls[4] = s.prop("knot", Floor09Tree.KNOT[0], Floor09Tree.KNOT[1], Floor09Tree.KNOT[2], 0, 0, 2.6F, 2.6F, (burl, hunter) -> this.struck(4));
         s.add(1, Floor09Mobs.kneeler.get(), -2.9, 0, 26, 0);
         s.add(1, Floor09Mobs.kneeler.get(), 2.9, 0, 20, 0);
         for (int i = -1; i <= 1; i++) {
            s.add(2, Floor09Mobs.censer.get(), i * 6, 0, i == 0 ? 3 : 4, 0);
         }
         s.add(3, Floor09Mobs.verger.get(), -27, 0, -20, -90);
         s.add(3, Floor09Mobs.kneeler.get(), -22, 0, -23, -60);
         s.add(4, Floor09Mobs.kneeler.get(), 27, 0, -20, 90);
         s.add(4, Floor09Mobs.kneeler.get(), 18, 0, -26, 60);
         s.add(4, Floor09Mobs.kneeler.get(), 20, 0, -14, 90);
         s.add(4, Floor09Mobs.censer.get(), 10, 0, -22, 60);
         s.add(4, Floor09Mobs.censer.get(), 24, 0, -24, 60);
         s.add(5, Floor09Mobs.verger.get(), -28, 4, -41, -60);
         s.add(5, Floor09Mobs.kneeler.get(), -22, 4, -38, -40);
         if (s.hunters().size() >= 3) {
            s.add(3, Floor09Mobs.kneeler.get(), -30, 0, -15, -90);
            s.add(5, Floor09Mobs.kneeler.get(), -31, 4, -47, -60);
         }
         s.add(6, Floor09Mobs.graft.get(), 5, 4, -70, 180);
      }

      private void lay(int x, int y, int z, BlockState state) {
         if (state != null) {
            this.stage.level.setBlock(this.stage.middle.offset(x, y, z), state, 2);
         }
      }

      // ------------------------------------------------------------- burls and pools

      private void struck(int n) {
         FloorProp burl = this.burls[n];
         if (this.blows[n] >= 4 || burl.state() > 0 && burl.since(0) < 6) {
            return;
         }
         double[] b = n == 4 ? Floor09Tree.KNOT : Floor09Tree.BURLS[n];
         Vec3 at = this.stage.world(b[0], b[1] + 1.2, b[2]);
         if (++this.blows[n] < 4) {
            burl.state(this.blows[n]);
            this.stage.sound(SoundEvents.HONEY_BLOCK_BREAK, b[0], b[1] + 1, b[2], 1.2F, .5F + .1F * this.blows[n]);
            this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_WOOD.defaultBlockState()), at.x, at.y, at.z, 14, .6, .5, .6, .1);
            Fx.shards(this.stage.level, at.x, at.y, at.z, 10, .7, .3, 0x40D08C);
            return;
         }
         this.burst(n, b);
         if (n == 4) {
            this.stage.say("knot");
            for (int i = 2; i < 4; i++) {
               int k = i;
               if (this.blows[k] < 4) {
                  this.blows[k] = 4;
                  this.stage.after(10 + 8 * (i - 2), () -> this.burst(k, Floor09Tree.BURLS[k]));
               }
            }
         }
      }

      private void burst(int n, double[] b) {
         this.burls[n].state(4);
         this.stage.sound(SoundEvents.SLIME_BLOCK_BREAK, b[0], b[1] + 1, b[2], 2, .5F);
         this.stage.sound(SoundEvents.MANGROVE_ROOTS_BREAK, b[0], b[1] + 1, b[2], 1.6F, .6F);
         Vec3 at = this.stage.world(b[0], b[1] + 1.2, b[2]);
         Fx.shards(this.stage.level, at.x, at.y, at.z, 50, 1.4, .6, 0x40D08C);
         this.stage.level.sendParticles(ParticleTypes.ITEM_SLIME, at.x, at.y, at.z, 30, 1, .6, 1, .2);
         if (n < 4) {
            this.lay((int)b[0], (int)b[1] + 1, (int)b[2], Blocks.AIR.defaultBlockState());
            this.fed[n].left = 40;
         }
      }

      /** The pool that a creature here would go to, or null. */
      Pool nearest(double x, double y, double z, double reach) {
         return this.pools.stream().filter(p -> p.left < 0 || p.left > 60).filter(p -> Math.hypot(p.x - x, p.z - z) < reach && Math.abs(p.y - y) < 6).min(Comparator.comparingDouble(p -> Math.hypot(p.x - x, p.z - z))).orElse(null);
      }

      private void green() {
         this.pools.removeIf(p -> p.left > 0 && --p.left == 0);
         if (this.stage.age % 5 == 0) {
            for (Pool p : this.pools) {
               Vec3 at = this.stage.world(p.x, p.y, p.z);
               this.stage.level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y + .3, at.z, p.r > 2 ? 2 : 1, p.r * .45, .1, p.r * .45, 0);
            }
         }
         if (this.stage.won || this.stage.age % 20 != 0) {
            return;
         }
         for (ServerPlayer hunter : this.stage.hunters()) {
            double x = this.stage.x(hunter.getX()), y = this.stage.y(hunter.getY()), z = this.stage.z(hunter.getZ());
            if (hunter.getHealth() > hunter.getMaxHealth() * .13F && this.pools.stream().anyMatch(p -> Math.hypot(p.x - x, p.z - z) < p.r && Math.abs(p.y - y) < 1.4)) {
               this.stage.hurt(hunter, .03F);
            }
         }
      }

      // ------------------------------------------------------------- who comes when

      private void wake(int group) {
         if (this.woken.add(group)) {
            this.stage.wake(group);
         }
      }

      private int up(int group) {
         return this.stage.group(group).size();
      }

      void tick() {
         FloorStage s = this.stage;
         this.green();
         this.air();
         if (s.won) {
            return;
         }
         // a sleeper that was struck has woken its own group
         for (int g = 1; g <= 6; g++) {
            if (!this.woken.contains(g) && s.group(g).stream().anyMatch(m -> !m.asleep())) {
               this.woken.add(g);
            }
         }
         if (s.past(34)) {
            this.wake(1);
         }
         if (s.past(18)) {
            this.wake(2);
         }
         if (s.past(-2) && this.up(2) <= 1 && this.up(1) == 0) {
            this.wake(3);
         }
         boolean three = s.down(1) && s.down(2) && s.down(3);
         if (three && s.past(-8)) {
            this.moment();
         }
         if (this.woken.contains(4) && (this.up(4) <= 1 || s.everyone().stream().anyMatch(p -> s.y(p.getY()) > 3.4 && s.z(p.getZ()) < -34) && this.up(4) <= 3)) {
            this.wake(5);
         }
         if (this.woken.contains(5) && s.down(4) && s.down(5)) {
            this.wake(6);
         }
         // nothing is left over: what still sleeps comes by itself
         boolean busy = false;
         for (int g = 0; g <= 6; g++) {
            busy |= s.group(g).stream().anyMatch(m -> !m.asleep());
         }
         this.quiet = busy || this.drunk && !this.woken.contains(4) || !s.past(38) ? 0 : this.quiet + 1;
         if (this.quiet > 500) {
            this.quiet = 0;
            for (int g = 1; g <= 6; g++) {
               if (!s.down(g)) {
                  if (g == 4) {
                     this.moment();
                  } else {
                     this.wake(g);
                  }
                  break;
               }
            }
         }
         if (this.raining && s.age % 120 == 0) {
            this.rain();
         }
      }

      /** Creaks from a new side each time, a breath, and the pipes' beat for who is below. */
      private void air() {
         FloorStage s = this.stage;
         if (s.age % 150 == 40 || s.age % 390 == 200) {
            double a = Sculpt.hash(s.age, 1, 1) * Math.PI * 2, x = Math.cos(a) * 24, z = -10 + Math.sin(a) * 34;
            s.sound(s.age % 300 == 40 ? SoundEvents.WOOD_STEP : SoundEvents.BAMBOO_WOOD_HIT, x, 14, z, 2.4F, .4F + (float)Sculpt.hash(s.age, 2, 1) * .15F);
         }
         if (s.age % 160 == 0 && !this.altarLit()) {
            s.sound(SoundEvents.BREEZE_INHALE, 0, 12, -46, 1.6F, .5F);
         }
         if (s.age % 40 == 0) {
            for (ServerPlayer player : s.everyone()) {
               if (s.y(player.getY()) < -3) {
                  s.level.playSound(null, player.getX(), player.getY() + 5, player.getZ(), SoundEvents.WOOL_FALL, net.minecraft.sounds.SoundSource.AMBIENT, .7F, .5F);
               }
            }
         }
      }

      private boolean altarLit() {
         return this.altar != null && this.altar.state() >= 2;
      }

      // ------------------------------------------------------------- the green rain

      private void rain() {
         FloorStage s = this.stage;
         int many = s.hunters().size() >= 3 ? 2 : 1;
         List<Integer> near = new ArrayList<>();
         for (int i = 0; i < Floor09Tree.DRIPS.length; i++) {
            if (i != this.last) {
               near.add(i);
            }
         }
         near.sort(Comparator.comparingDouble(i -> s.hunters().stream().mapToDouble(h -> Math.hypot(s.x(h.getX()) - Floor09Tree.DRIPS[i][0], s.z(h.getZ()) - Floor09Tree.DRIPS[i][2])).min().orElse(999)));
         for (int k = 0; k < many; k++) {
            int n = near.get(k);
            this.last = n;
            this.drip(Floor09Tree.DRIPS[n][0], Floor09Tree.DRIPS[n][1], Floor09Tree.DRIPS[n][2], true);
         }
      }

      private void drip(double x, double y, double z, boolean harm) {
         FloorStage s = this.stage;
         s.prop("drop", x, y, z, 0, harm ? 0 : 1).passing(32);
         s.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA, x, y + 6, z, 2, .8F);
         s.after(28, () -> {
            s.sound(SoundEvents.SLIME_BLOCK_FALL, x, y, z, 1.6F, .7F);
            Vec3 at = s.world(x, y + .3, z);
            Fx.shards(s.level, at.x, at.y, at.z, 24, .8, .4, 0x40D08C);
            s.prop("splash", x, y, z, 0, 0).passing(124);
            if (harm && !s.won) {
               this.pools.add(new Pool(x, y, z, 1.5, 120));
               for (ServerPlayer hunter : s.hunters()) {
                  if (Math.hypot(s.x(hunter.getX()) - x, s.z(hunter.getZ()) - z) < 1.7 && Math.abs(s.y(hunter.getY()) - y) < 2.5) {
                     s.hurt(hunter, .15F);
                  }
               }
            }
         });
      }

      // ------------------------------------------------------------- the tree drinks

      void moment() {
         if (this.drunk) {
            return;
         }
         this.drunk = true;
         FloorStage s = this.stage;
         this.hall.state(1);
         this.altar.state(this.altar.state() == 0 ? 5 : this.altar.state());
         s.prop("glow", 0, 0, Floor09Tree.TZ, 0, 0).passing(190);
         s.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 6, 10, 4, .5F);
         for (int i = 0; i < 3; i++) {
            int n = i;
            s.after(24 + i * 11, () -> s.sound(SoundEvents.BEACON_POWER_SELECT, 0, -4, 28 - n * 26, 3, .5F + n * .17F));
         }
         s.after(60, () -> {
            s.sound(SoundEvents.HONEY_BLOCK_SLIDE, 0, 2, -40, 5, .4F);
            s.sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 0, 2, -40, 4, .4F);
         });
         for (int i = 0; i < 6; i++) {
            int n = i;
            s.after(62 + i * 4, () -> {
               double z = -26 + n * 12;
               s.sound(SoundEvents.WOOD_BREAK, n % 2 == 0 ? 9 : -9, 0, z, 1.6F, .5F);
               for (int q = -1; q <= 1; q += 2) {
                  Vec3 at = s.world(q * 15, .8, z);
                  s.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_PLANKS.defaultBlockState()), at.x, at.y, at.z, 20, 1.4, .3, 3, .1);
               }
            });
         }
         s.after(72, () -> s.sound(SoundEvents.BEACON_ACTIVATE, 0, 14, -44, 6, .5F));
         s.after(98, () -> {
            for (int i = 0; i < 5; i++) {
               s.sound(SoundEvents.BREEZE_INHALE, (i - 2) * 5, 6 + i * 3, -42, 2.4F, .55F + i * .07F);
            }
         });
         s.after(148, () -> s.sound(SoundEvents.BEACON_DEACTIVATE, 0, 20, -44, 5, .5F));
         s.after(150, () -> {
            for (int i = 0; i < 6; i++) {
               double[] d = Floor09Tree.DRIPS[i];
               s.after(1 + i * 5, () -> s.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, d[0], 9, d[2], 2.4F, .7F));
            }
         });
         s.after(140, () -> {
            ServerPlayer hunter = s.hunters().stream().min(Comparator.comparingDouble(p -> s.z(p.getZ()))).orElse(null);
            double x = hunter == null ? 0 : Math.clamp(s.x(hunter.getX()), -6, 6), z = hunter == null ? -22 : Math.clamp(s.z(hunter.getZ()) - 6, -25, 6);
            this.drip(x, 0, z, false);
         });
         s.after(180, () -> {
            this.raining = true;
            if (this.hall.state() == 1) {
               this.hall.state(2);
            }
            if (this.altar.state() == 5) {
               this.altar.state(0);
            }
            this.wake(4);
         });
      }

      // ------------------------------------------------------------- the end

      /** The Graft has let go of everything: rain and pools dry up. */
      void dry() {
         this.raining = false;
         for (int i = 0; i < 4; i++) {
            if (this.blows[i] < 4) {
               this.blows[i] = 4;
               this.burls[i].state(5);
               this.fed[i].left = 40;
            }
         }
         for (Pool p : this.pools) {
            p.left = Math.min(p.left < 0 ? 40 : p.left, 40);
         }
      }

      /** It stands at the altar: the cloth slides off. */
      void bare() {
         if (this.altar.state() != 1) {
            this.altar.state(1);
            this.stage.sound(SoundEvents.WOOL_BREAK, 0, 5, -45, 2, .6F);
            this.stage.sound(SoundEvents.WOOL_STEP, 0, 5, -44, 2, .5F);
         }
      }

      /** What lies there now is a thing, not a creature. */
      void laid() {
         FloorStage s = this.stage;
         this.altar.state(2);
         s.sound(SoundEvents.CHAIN_PLACE, 0, 9, -45, 3, .6F);
         s.after(20, () -> s.sound(SoundEvents.CHAIN_FALL, 0, 9, -45, 3, .6F));
         s.after(44, () -> {
            s.sound(SoundEvents.LEVER_CLICK, 0, 7, -45, 4, .5F);
            s.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0, 7, -45, 3, .6F);
            for (int[] w : WHITE) {
               this.lay(w[0], w[1], w[2], Floor09Tree.get().open(w[0], w[1], w[2]) ? light(15) : null);
            }
         });
         s.after(80, () -> s.sound(SoundEvents.TRIDENT_HIT_GROUND, 0, -6, -48, 1.2F, 1.5F));
      }

      void over() {
         this.dry();
         this.bare();
         if (this.altar.state() < 2) {
            this.laid();
         }
         this.stage.after(104, () -> this.hall.state(3));
      }
   }
}
