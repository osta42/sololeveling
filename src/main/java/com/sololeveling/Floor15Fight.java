package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** One fight in the Bleeding Pens: who wakes when, the gates, the taps, the chains, the sky (docs/floors/15-bleeding-pens.md, 7 and 8). */
final class Floor15Fight {
   private static final Map<FloorStage, Floor15Fight> ALL = new WeakHashMap<>();
   /** What a chain is told, on top of its number times {@link #CHAINS}: its glass is dark; it has come off its drum. */
   static final int DRY = 1, OFF = 2, CHAINS = 4;
   /** What a bollard is told. */
   static final int JUMPS = 1, HOT = 2, FAILED = 3;

   final FloorStage stage;
   final List<FloorProp> young = new ArrayList<>();
   private final List<FloorProp> hung = new ArrayList<>(), posts = new ArrayList<>();
   private final List<Floor15Mobs.Grown> tied = new ArrayList<>();
   private final FloorProp[] bollards = new FloorProp[4], chains = new FloorProp[4], taps = new FloorProp[4], gates = new FloorProp[2];
   private final boolean[] shut = new boolean[4], off = new boolean[4];
   private final int[] hot = new int[4];
   private final Set<UUID> came = new HashSet<>();
   private FloorProp south, cradles;
   private Floor15Mother mother;
   boolean opened;
   private boolean looked, rocked;
   private int quiet, wonFor = -1, breaking = -1;
   private List<int[]> hole;

   private Floor15Fight(FloorStage stage) {
      this.stage = stage;
   }

   static Floor15Fight of(FloorStage stage) {
      return ALL.get(stage);
   }

   static void begin(FloorStage stage) {
      Floor15Fight fight = new Floor15Fight(stage);
      ALL.put(stage, fight);
      fight.lay();
   }

   // ---------------------------------------------------------------- setting it up

   private void block(int x, int y, int z, BlockState state) {
      BlockPos at = this.stage.middle.offset(x, y, z);
      if (this.stage.level.getBlockState(at) != state) {
         // told to clients, and nothing else: no neighbour is asked, nothing falls
         this.stage.level.setBlock(at, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
      }
   }

   private static List<int[]> hole() {
      List<int[]> all = new ArrayList<>();
      for (int x = -9; x <= 9; x++) {
         for (int z = Floor15Hall.M - 9; z <= Floor15Hall.M + 9; z++) {
            if (Floor15Hall.breaks(x, z)) {
               all.add(new int[] {x, Floor15Hall.top(x, z), z});
            }
         }
      }
      all.sort(java.util.Comparator.comparingDouble(p -> Math.hypot(p[0], p[2] - Floor15Hall.M)));
      return all;
   }

   private void cove(boolean broken) {
      for (int i = -28; i <= 28; i += 4) {
         for (int side = -1; side <= 1; side += 2) {
            if (Math.hypot(44, i) < 45.8) {
               this.lamp(side * 44, Floor15Hall.M + i, broken);
               this.lamp(i, Floor15Hall.M + side * 44, broken);
            }
         }
      }
      BlockState light = Floor15Hall.light(broken ? 9 : 11);
      for (int x = -42; x <= 42; x += 7) {
         for (int z = Floor15Hall.M - 42; z <= Floor15Hall.M + 42; z += 7) {
            if (Floor15Hall.area(x, 5, z) == 1 && Math.hypot(x, z - Floor15Hall.M) < 48) {
               this.block(x, 5, z, light);
            }
         }
      }
   }

   private void lamp(int x, int z, boolean broken) {
      this.block(x, 26, z, (broken && Floor15Hall.goesOut(x, z) ? Blocks.DARK_PRISMARINE : Blocks.SEA_LANTERN).defaultBlockState());
   }

   private void bars(boolean north, boolean shut) {
      BlockState state = (shut ? Blocks.BARRIER : Blocks.AIR).defaultBlockState();
      if (north) {
         for (int x = 27; x <= 37; x++) {
            for (int y = 0; y <= 10; y++) {
               this.block(x, y, -56, state);
               this.block(-x, y, -56, state);
            }
         }
      } else {
         for (int x = -5; x <= 5; x++) {
            for (int y = 0; y <= 5; y++) {
               this.block(x, y, 34, !shut && x == 0 && y == 3 ? Floor15Hall.light(8) : state);
            }
         }
      }
   }

   private static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
   }

   private void lay() {
      FloorStage s = this.stage;
      this.hole = hole();
      for (int[] p : this.hole) {
         this.block(p[0], p[1], p[2], Floor15Hall.painted(p[0], p[2]));
      }
      this.cove(false);
      this.bars(true, true);
      this.bars(false, true);
      s.prop("hall", 0, 0, 0, 0, 0);
      this.gates[0] = s.prop("north", -32, 0, -56, 0, 0);
      this.gates[1] = s.prop("north", 32, 0, -56, 0, 0);
      this.south = s.prop("south", 0, 0, 34, 0, 0);
      this.cradles = s.prop("cradles", 0, 0, -54, 0, 0);
      s.prop("canvas", -27, 0, -67, 0, 0);
      s.prop("bench", 46.2, 0, 22.5, -90, 0);
      for (int i = 0; i < 4; i++) {
         int k = i, bx = Floor15Hall.BOLLARDS[i][0], bz = Floor15Hall.BOLLARDS[i][1];
         float in = yaw(-bx, Floor15Hall.M - bz);
         this.bollards[i] = s.prop(i < 2 ? "bollard0" : "bollard1", bx, 0, bz, in, 0);
         this.chains[i] = s.prop("chain", bx, 0, bz, 0, i * CHAINS);
         this.taps[i] = s.prop("tap", bx + Math.signum(bx) * 2.1, 0, bz + Math.signum(bz - Floor15Hall.M) * 2.1, in + 180, 0, 1.3F, 1.9F, (tap, hunter) -> this.touch(k));
      }
      for (int side = 0; side < 2; side++) {
         for (int i = 0; i < 5; i++) {
            if (Floor15Hall.HUNG[side][i]) {
               this.hung.add(s.prop("hung", side == 0 ? -65 : 65, 0, Floor15Hall.PENS[i], side == 0 ? -90 : 90, this.hung.size() % 3));
            }
         }
      }
      this.eyas(1, -20, 42, -90, 7);
      this.eyas(1, -17, 43.5, -60, 8);
      // three together, since three pull a hunter down
      this.eyas(1, -22, 44.5, -110, 9);
      this.grown(2, Floor15.tapped.get(), -51, 8, 0, -55, 8, 90);
      this.grown(3, Floor15.beater.get(), 0, -65, 90, 0, -71, 0);
      this.grown(3, Floor15.tapped.get(), 12, -67, 90, 14, -71, 0);
      this.grown(4, Floor15.tapped.get(), 51, -10, 0, 55, -10, -90);
      this.eyas(4, 50, -15, 0, 10);
      this.mother = s.add(5, Floor15.mother.get(), 0, 0, -13, 180);
   }

   private void eyas(int group, double x, double z, float yaw, int number) {
      Floor15Mobs.Eyas one = this.stage.add(group, Floor15.eyas.get(), x, 0, z, yaw);
      if (one != null) {
         one.number(number);
      }
   }

   private <T extends Floor15Mobs.Grown> void grown(int group, net.minecraft.world.entity.EntityType<T> type, double x, double z, float yaw, double px, double pz, float turned) {
      T one = this.stage.add(group, type, x, 0, z, yaw);
      if (one == null) {
         return;
      }
      FloorProp post = this.stage.prop("post", px, 0, pz, turned, 0, 1.2F, 2.0F, (tap, hunter) -> {
         if (one.tied() && one.isAlive()) {
            this.stage.level.playSound(null, tap.getX(), tap.getY() + 1, tap.getZ(), SoundEvents.COPPER_TRAPDOOR_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 1.4F, 0.7F);
            one.shut();
         }
      });
      one.tie(post);
      this.posts.add(post);
      this.tied.add(one);
   }

   // ---------------------------------------------------------------- the taps and the chains

   private void touch(int i) {
      if (this.shut[i] || this.stage.won || !this.opened) {
         return;
      }
      this.shut[i] = true;
      Vec3 at = this.taps[i].position();
      this.stage.level.playSound(null, at.x, at.y + 1, at.z, SoundEvents.COPPER_TRAPDOOR_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 1.6F, 0.6F);
      this.taps[i].state(1);
      this.chain(i);
      if (!this.off[i] && this.mother != null && this.mother.isAlive()) {
         this.mother.tapShut();
      }
   }

   private void chain(int i) {
      this.chains[i].state(i * CHAINS + (this.shut[i] ? DRY : 0) + (this.off[i] ? OFF : 0));
   }

   /** This chain parts; true if its glass was still full. */
   boolean breaks(int i) {
      boolean open = !this.shut[i];
      this.off[i] = true;
      this.chain(i);
      this.bollards[i].state(JUMPS);
      return open;
   }

   /** Her fire has broken on this drum. */
   void heat(int i) {
      if (this.hot[i] <= 0) {
         this.bollards[i].state(HOT);
         Vec3 at = this.bollards[i].position();
         this.stage.level.playSound(null, at.x, at.y + 2, at.z, SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.BLOCKS, 1.6F, 0.6F);
      }
      this.hot[i] = 200;
   }

   // ---------------------------------------------------------------- what she sets going

   /** The first blow on a young one: she hears it, wherever she is. */
   void youngStruck() {
      if (this.mother != null) {
         this.mother.hears();
      }
   }

   void motherWakes() {
      for (int i = 0; i < 4; i++) {
         this.bollards[i].state(JUMPS);
      }
   }

   void momentBegins() {
      this.cradles.state(1);
      for (int i = 0; i < 4; i++) {
         this.hot[i] = 0;
      }
   }

   void skyBreaks() {
      this.breaking = 0;
      FloorStage s = this.stage;
      s.prop("slabs", 0, 0, Floor15Hall.M, 0, 1);
      s.prop("crack", 0, 0, Floor15Hall.M, 0, 1);
      s.after(12, () -> {
         this.cove(true);
         s.sound(SoundEvents.GLASS_BREAK, 30, 24, -30, 3.0F, 0.5F);
         s.sound(SoundEvents.GLASS_BREAK, 0, 24, -50, 3.0F, 0.7F);
      });
      for (int i = 0; i < 9; i++) {
         int k = i;
         s.after(26 + i * 9, () -> s.sound(SoundEvents.DECORATED_POT_SHATTER, 12 * Math.sin(k * 2.1), 1, Floor15Hall.M + 12 * Math.cos(k * 2.1), 1.6F - k * 0.13F, 0.6F + k * 0.05F));
      }
   }

   void eggAnswers() {
      this.cradles.state(2);
      this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, -2, 2, -54, 1.6F, 0.6F);
   }

   /** The garrison is down: the bars go up. */
   void open() {
      if (this.opened) {
         return;
      }
      this.opened = true;
      for (FloorProp gate : this.gates) {
         gate.state(1);
      }
      this.stage.sound(SoundEvents.IRON_DOOR_OPEN, -32, 3, -56, 3.0F, 0.5F);
      this.stage.sound(SoundEvents.IRON_DOOR_OPEN, 32, 3, -56, 3.0F, 0.5F);
      this.stage.sound(SoundEvents.CHAIN_PLACE, 0, 3, -60, 3.0F, 0.5F);
      this.stage.say("gates");
      this.stage.after(24, () -> this.bars(true, false));
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      FloorStage s = this.stage;
      if (this.breaking >= 0) {
         this.sky();
      }
      if (this.wonFor >= 0) {
         this.after(this.wonFor++);
         return;
      }
      this.air();
      for (int i = 0; i < 4; i++) {
         if (this.hot[i] > 0) {
            if (--this.hot[i] == 0) {
               this.bollards[i].state(0);
            } else if (this.hot[i] % 20 == 0 && this.mother != null && this.mother.isAlive()) {
               for (ServerPlayer player : s.hunters()) {
                  if (Math.hypot(player.getX() - this.bollards[i].getX(), player.getZ() - this.bollards[i].getZ()) < 3.0) {
                     this.mother.burnt(player, 0.15F);
                  }
               }
            }
         }
      }
      if (!this.looked && s.everyone().stream().anyMatch(p -> s.z(p.getZ()) < 40 && s.y(p.getY()) > 7)) {
         this.looked = true;
         if (this.mother != null) {
            this.mother.looks();
         }
      }
      this.garrison();
      if (this.opened && this.mother != null && this.mother.isAlive() && !this.mother.asleep()) {
         this.keepIn();
      }
   }

   private int awake() {
      int n = 0;
      for (int g = 1; g <= 4; g++) {
         for (FloorMob mob : this.stage.group(g)) {
            n += mob.asleep() ? 0 : 1;
         }
      }
      return n;
   }

   private boolean sleeps(int group) {
      return this.stage.group(group).stream().anyMatch(FloorMob::asleep);
   }

   private void garrison() {
      FloorStage s = this.stage;
      if (s.age % 5 != 0) {
         return;
      }
      if (s.down(1) && s.down(2) && s.down(3) && s.down(4)) {
         this.open();
         return;
      }
      int awake = this.awake();
      if (this.sleeps(1) && this.on(-20, 42, 12)) {
         s.wake(1);
      }
      if (this.sleeps(2) && this.on(-51, 8, 14)) {
         s.wake(2);
      }
      if (this.sleeps(4) && this.on(51, -10, 14)) {
         s.wake(4);
      }
      if (this.sleeps(3) && s.hunters().stream().anyMatch(p -> s.z(p.getZ()) < -57) && (awake <= 2 || this.on(0, -65, 11))) {
         s.wake(3);
      }
      // the last of the brood room's calls whoever still sleeps in the mews
      if (s.group(3).size() <= 1 && !this.sleeps(3) && awake <= 2) {
         if (this.sleeps(4)) {
            this.comes(4);
         } else if (this.sleeps(2)) {
            this.comes(2);
         }
      }
      if (awake > 0 || !s.past(47) || s.hunters().isEmpty()) {
         this.quiet = 0;
      } else if ((this.quiet += 5) >= 500) {
         this.quiet = 0;
         for (int g = 1; g <= 4; g++) {
            if (this.sleeps(g)) {
               this.comes(g);
               break;
            }
         }
      }
   }

   /** A hunter on the ground floor stands this near. */
   private boolean on(double x, double z, double reach) {
      for (ServerPlayer player : this.stage.hunters()) {
         if (this.stage.y(player.getY()) < 5 && Math.hypot(this.stage.x(player.getX()) - x, this.stage.z(player.getZ()) - z) < reach) {
            return true;
         }
      }
      return false;
   }

   /** A group goes to the hunters: the grown ones tear their lines first. */
   private void comes(int group) {
      this.stage.wake(group);
      for (FloorMob mob : this.stage.group(group)) {
         if (mob instanceof Floor15Mobs.Grown one) {
            one.tearLoose();
         }
      }
   }

   /** While she fights, the gates let hunters in and not out. */
   private void keepIn() {
      FloorStage s = this.stage;
      for (ServerPlayer player : s.hunters()) {
         double x = s.x(player.getX()), z = s.z(player.getZ());
         int area = Floor15Hall.area((int)Math.round(x), Math.clamp((int)s.y(player.getY()), 0, 9), (int)Math.round(z));
         if (area == 1) {
            this.came.add(player.getUUID());
         } else if (area == 7 && this.came.contains(player.getUUID())) {
            player.setDeltaMovement(-Math.signum(x) * 0.12, Math.min(0, player.getDeltaMovement().y), 0.5);
            player.hurtMarked = true;
         } else if (area != 7) {
            this.came.remove(player.getUUID());
         }
      }
   }

   private void sky() {
      int from = this.breaking * 40, to = Math.min(this.hole.size(), from + 40);
      for (int i = from; i < to; i++) {
         int[] p = this.hole.get(i);
         this.block(p[0], p[1], p[2], Blocks.AIR.defaultBlockState());
      }
      this.breaking++;
      if (this.breaking < 70 && this.breaking % 2 == 0) {
         Vec3 at = this.stage.world(0, 60 - this.breaking * 0.9, Floor15Hall.M);
         BlockState bit = (this.breaking % 4 == 0 ? Blocks.LIGHT_BLUE_WOOL : Blocks.CALCITE).defaultBlockState();
         for (ServerPlayer player : this.stage.everyone()) {
            this.stage.level.sendParticles(player, new BlockParticleOption(ParticleTypes.FALLING_DUST, bit), true, at.x, at.y, at.z, 26, 7, 4, 7, 0.1);
         }
      }
      if (this.breaking > 70 && this.breaking < 1200 && this.breaking % 8 == 0) {
         // plaster dust for a minute, thinner and thinner
         Vec3 at = this.stage.world(0, 20, Floor15Hall.M);
         this.stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, Math.max(1, 26 - this.breaking / 46), 16, 12, 16, 0);
      }
      if (this.breaking >= 1200) {
         this.breaking = -1;
      }
   }

   /** Slow breath from the slings, straw, a hoist, glass that ticks. */
   private void air() {
      FloorStage s = this.stage;
      if (s.age % 40 == 7) {
         int side = s.age % 80 < 40 ? -1 : 1;
         s.sound(SoundEvents.GLASS_HIT, side * 47, 1, (s.age * 7) % 80 - 50, 0.5F, 1.8F);
      }
      if (s.age % 64 == 0 && !this.hung.isEmpty()) {
         FloorProp one = this.hung.get(s.age / 64 % this.hung.size());
         s.level.playSound(null, one.getX(), one.getY() + 3, one.getZ(), SoundEvents.HORSE_BREATHE, net.minecraft.sounds.SoundSource.AMBIENT, 1.0F, 0.5F);
      }
      if (s.age % 220 == 90) {
         FloorProp one = this.hung.get(s.age / 220 % this.hung.size());
         s.level.playSound(null, one.getX(), one.getY() + 9, one.getZ(), SoundEvents.CHAIN_STEP, net.minecraft.sounds.SoundSource.AMBIENT, 0.8F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- after her

   void won() {
      this.wonFor = 0;
      this.bars(false, false);
      this.bars(true, false);
      this.south.state(1);
      for (FloorProp gate : this.gates) {
         if (gate.state() == 0) {
            gate.state(1);
         }
      }
      this.stage.sound(SoundEvents.IRON_DOOR_OPEN, 0, 3, 34, 3.0F, 0.5F);
   }

   private void after(int t) {
      FloorStage s = this.stage;
      if (t >= Floor15Rig.END && t < Floor15Rig.END + 160) {
         int n = t - Floor15Rig.END;
         // tap after tap, sling after sling
         if (n % 20 == 0 && n / 20 < 4) {
            int i = n / 20;
            this.shut[i] = true;
            this.taps[i].state(1);
            this.chain(i);
            this.close(this.taps[i]);
         }
         if (n % 20 == 10 && n / 20 < this.posts.size()) {
            FloorProp post = this.posts.get(n / 20);
            if (post.state() % 4 == 0) {
               post.state(post.state() + 1);
            }
            this.close(post);
         }
         if (n % 24 == 16 && n / 24 < this.hung.size()) {
            FloorProp one = this.hung.get(n / 24);
            one.state(one.state() + 4);
            s.level.playSound(null, one.getX(), one.getY() + 8, one.getZ(), SoundEvents.CHAIN_PLACE, net.minecraft.sounds.SoundSource.AMBIENT, 2.0F, 0.6F);
         }
         if (n == 150) {
            for (FloorProp one : this.young) {
               one.state(one.state() + 16);
               s.level.playSound(null, one.getX(), one.getY(), one.getZ(), SoundEvents.FOX_SNIFF, net.minecraft.sounds.SoundSource.AMBIENT, 1.2F, 1.1F);
            }
         }
      }
      if (!this.rocked && t > 60 && s.everyone().stream().anyMatch(p -> Math.abs(s.x(p.getX())) < 6 && s.z(p.getZ()) > 31 && s.z(p.getZ()) < 37 && s.y(p.getY()) < 5)) {
         this.rocked = true;
         this.cradles.state(3);
         s.sound(SoundEvents.TURTLE_EGG_CRACK, 2, 2, -54, 3.0F, 0.6F);
      }
   }

   private void close(FloorProp tap) {
      this.stage.level.playSound(null, tap.getX(), tap.getY() + 1, tap.getZ(), SoundEvents.COPPER_TRAPDOOR_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 2.0F, 0.6F);
   }
}
