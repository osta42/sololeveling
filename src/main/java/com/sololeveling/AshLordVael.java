package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Vael, the Ash Ray (docs/overhaul/WASTELAND.md, 5.1): it swims in ash and not in rock. While only its fin is out, the ash
 * takes most of a blow; every heavy attack brings it up and leaves it there for two seconds. A breach that lands on rock
 * leaves it stranded: the great opening. From half its health on it glides, and throws the cloth it has held till then.
 */
public final class AshLordVael extends AshPlan {
   /** The tail's lash: whoever is nearer than NEAR stands inside it, FAR is its end. */
   static final double NEAR = 3.4, FAR = 9.0;
   private static DeferredHolder<EntityType<?>, EntityType<Lord>> lord;

   public AshLordVael() {
      super("Vael");
   }

   @Override
   protected void register() {
      lord = AshLord.lord(this, Lord::new, 4.6F, 2.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(lord.get(), GateLord.lord(Rank.A, 1.6, 0.3).build());
   }

   @Override
   protected ItemStack keepsake() {
      return this.keepsake(Items.BLACK_BANNER);
   }

   @Override
   public double reach(String shape) {
      return 28.0;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      AshLordVaelShapes.shape(name, s);
   }

   /** Vael itself. Attack numbers and the ticks at which things happen in them; its art reads the same ones. */
   public static final class Lord extends AshLord {
      public static final int FIN = FIRST, BREACH = FIRST + 1, LASH = FIRST + 2, UNDERTOW = FIRST + 3, SPIT = FIRST + 4, STRANDED = FIRST + 5, JARRED = FIRST + 6, CLOAK = FIRST + 7, SKIM = FIRST + 8;
      /** Flags: the cloth is off it. */
      public static final int BARE = 0;
      public static final float FIN_GOES = 22, FIN_STOPS = 44, FIN_ENDS = 88;
      public static final float SINKS = 12, LOCKS = 28, LEAPS = 38, LANDS = 58, BREACH_ENDS = 102;
      public static final float LASH_1 = 24, LASH_2 = 42, LASH_ENDS = 88;
      public static final float PULLS = 20, BITES = 80, UNDERTOW_ENDS = 122;
      public static final float SPIT_1 = 18, SPIT_EACH = 12, SPIT_ENDS = 76;
      public static final float STRANDED_ENDS = 80, JARRED_ENDS = 50;
      public static final float DROPS = 20, FALLS = 40, CLOAK_ENDS = 60;
      public static final float PASS = 40, PASS_GOES = 22, PASSES = 3, SKIM_ENDS = 166;
      private static final float OUT = 18.0F;
      private static final double CIRCLE = 9.5, RING = 4.6, VEIL = 3.2;
      /** This far from a rock its wings are free. */
      private static final double CLEAR = 2.6, OUT_OF_ROCK = 0.5;
      private static final int WARN = 0xFF8A3C, DUST = 0xB9B7AF;

      /** A slow cloud of ash on its way. */
      private static final class Puff {
         FloorProp body;
         double x, z, dx, dz;
         int left;
      }

      private final List<Puff> puffs = new ArrayList<>();
      private final Set<UUID> struck = new HashSet<>();
      private final Map<UUID, Vec3> held = new HashMap<>();
      private FloorProp cloth, ring;
      private int clothFor, loose, blows, needs;
      private float[] clear;
      /** For every column the nearest one in open ash, -1 if there is none. */
      private int[] open;
      private int looked, shut;
      private int cx, cz, half;
      private double side = 1.0, high;
      private int last, since, casts, pulls, drops;
      private Vec3 aim = Vec3.ZERO, from = Vec3.ZERO;
      private boolean firm, foiled;

      public Lord(EntityType<? extends Lord> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
         this.noPhysics = true;
         this.setNoGravity(true);
      }

      @Override
      public String shape() {
         return "ray";
      }

      @Override
      public float scale() {
         return 2.0F;
      }

      @Override
      protected boolean kicks() {
         return false; // its tail does that
      }

      @Override
      protected int turns() {
         return 72;
      }

      @Override
      protected int waking() {
         return 60;
      }

      @Override
      protected int dying() {
         return 100;
      }

      @Override
      protected SoundEvent getAmbientSound() {
         return null;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.TURTLE_HURT;
      }

      @Override
      protected SoundEvent getDeathSound() {
         return null;
      }

      @Override
      protected float getSoundVolume() {
         return 2.0F;
      }

      @Override
      public float getVoicePitch() {
         return 0.5F + this.random.nextFloat() * 0.1F;
      }

      // ---------------------------------------------------------------- the ash and the rock

      /** Rock, timber, anything it cannot swim in: all but what lies loose. */
      static boolean firm(Level level, double x, double z) {
         int bx = Mth.floor(x), bz = Mth.floor(z);
         BlockPos at = new BlockPos(bx, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1, bz);
         BlockState state = level.getBlockState(at);
         SoundType sound = state.getSoundType();
         // the land's own crust under the ash is no rock of the shoal: only what stands out of it is
         return sound != SoundType.SAND && sound != SoundType.GRAVEL && sound != SoundType.GRASS && sound != SoundType.SNOW && sound != SoundType.WOOL && sound != SoundType.SOUL_SAND
            && sound != SoundType.SOUL_SOIL && sound != SoundType.ROOTED_DIRT && sound != SoundType.POWDER_SNOW && !state.isAir();
      }

      /** Rock of the shoal. The crust of the land beyond it does not count: nobody strands it from the rim. */
      boolean rock(double x, double z) {
         return this.off(x, z) <= this.shoal() + 4 && firm(this.level(), x, z);
      }

      /** How far it is to the nearest rock, for every column it can come to. */
      private void survey() {
         this.half = Math.min(56, this.reach() + 8);
         this.cx = this.home.getX();
         this.cz = this.home.getZ();
         int n = this.half * 2 + 1;
         this.clear = new float[n * n];
         for (int x = 0; x < n; x++) {
            for (int z = 0; z < n; z++) {
               this.clear[x * n + z] = this.rock(this.cx - this.half + x + 0.5, this.cz - this.half + z + 0.5) ? 0 : 99;
            }
         }
         for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < n * n; i++) {
               int k = pass == 0 ? i : n * n - 1 - i, x = k / n, z = k % n, s = pass == 0 ? -1 : 1;
               float best = this.clear[k];
               for (int[] d : new int[][] {{s, 0}, {0, s}, {s, s}, {s, -s}}) {
                  int ax = x + d[0], az = z + d[1];
                  if (ax >= 0 && az >= 0 && ax < n && az < n) {
                     best = Math.min(best, this.clear[ax * n + az] + (d[0] != 0 && d[1] != 0 ? 1.41F : 1.0F));
                  }
               }
               this.clear[k] = best;
            }
         }
         this.ways(n);
         this.looked = this.tickCount;
      }

      /** From open ash inwards: so that it knows its way out of the middle of the widest rock. */
      private void ways(int n) {
         this.open = new int[n * n];
         java.util.Arrays.fill(this.open, -1);
         int[] queue = new int[n * n];
         int from = 0, to = 0;
         for (int k = 0; k < n * n; k++) {
            if (this.clear[k] >= CLEAR && Math.hypot(k / n - this.half, k % n - this.half) <= this.shoal() + 4) {
               this.open[k] = k;
               queue[to++] = k;
            }
         }
         while (from < to) {
            int k = queue[from++], x = k / n, z = k % n;
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
               int ax = x + d[0], az = z + d[1];
               if (ax >= 0 && az >= 0 && ax < n && az < n && this.open[ax * n + az] < 0) {
                  this.open[ax * n + az] = this.open[k];
                  queue[to++] = ax * n + az;
               }
            }
         }
      }

      /** The map is made while it sleeps, and then not all of its ground need be loaded; and hunters build and dig. So it looks again. */
      private void look() {
         int since = this.tickCount - this.looked;
         if (since < 0 || since >= 100 || since >= 10 && !this.glides() && this.room(this.getX(), this.getZ()) >= 1 && this.rock(this.getX(), this.getZ())) {
            this.survey();
         }
      }

      /** In a rock, as far as it knows. */
      private boolean inside(double x, double z) {
         return this.room(x, z) < 1;
      }

      /** Tests: takes every rock off its map, as if its ground had not been there when it looked. */
      void forget() {
         java.util.Arrays.fill(this.clear, 99);
         this.ways(this.half * 2 + 1);
         this.looked = this.tickCount;
      }

      /** Tests: how many columns within so many blocks are rock and not so on its map, or the other way round. */
      int mistaken(int reach) {
         int wrong = 0;
         for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
               double at = this.home.getX() + x + 0.5, to = this.home.getZ() + z + 0.5;
               wrong += this.rock(at, to) != this.inside(at, to) ? 1 : 0;
            }
         }
         return wrong;
      }

      private double room(double x, double z) {
         int n = this.half * 2 + 1, ax = Mth.floor(x) - this.cx + this.half, az = Mth.floor(z) - this.cz + this.half;
         return this.clear == null || ax < 0 || az < 0 || ax >= n || az >= n ? 99 : this.clear[ax * n + az];
      }

      /** Away from the nearest rock. */
      private Vec3 away(double x, double z) {
         if (this.room(x, z) < 1.5 && this.open != null) {
            int n = this.half * 2 + 1, to = this.open[(Mth.floor(x) - this.cx + this.half) * n + Mth.floor(z) - this.cz + this.half];
            double ox = to / n - this.half + this.cx + 0.5 - x, oz = to % n - this.half + this.cz + 0.5 - z, far = Math.hypot(ox, oz);
            if (to >= 0 && far > 0.01) {
               return new Vec3(ox / far, 0, oz / far);
            }
         }
         double gx = Math.min(12, this.room(x + 1.5, z)) - Math.min(12, this.room(x - 1.5, z)), gz = Math.min(12, this.room(x, z + 1.5)) - Math.min(12, this.room(x, z - 1.5)), l = Math.hypot(gx, gz);
         return l < 0.01 ? Vec3.ZERO : new Vec3(gx / l, 0, gz / l);
      }

      /** Where it swims: a breach may go farther out, and it comes back from there. */
      private double shoal() {
         return this.reach() * 0.7;
      }

      private double off(double x, double z) {
         return Math.hypot(x - this.home.getX() - 0.5, z - this.home.getZ() - 0.5);
      }

      private double level(double x, double z) {
         double sum = this.floorAt(x, z) * 2;
         for (int[] d : new int[][] {{2, 0}, {-2, 0}, {0, 2}, {0, -2}}) {
            sum += this.floorAt(x + d[0], z + d[1]);
         }
         return sum / 6;
      }

      private boolean glides() {
         return this.form() > 1;
      }

      /** Only its fin is out. */
      public boolean under() {
         return !this.glides() && (this.act() == REST || this.act() == SLEEP || this.act() == FIN && this.acting(0) < FIN_STOPS || this.act() == BREACH && this.acting(0) < LEAPS);
      }

      /** Puts it here, this high over the ground. */
      private void put(double x, double z, double up) {
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
         this.setPos(x, this.level(x, z) + up, z);
      }

      /** Swims towards a place, round the rocks, turning no faster than it can. */
      private void swim(double tx, double tz, double speed, float turn) {
         double x = this.getX(), z = this.getZ(), dx = tx - x, dz = tz - z, l = Math.max(0.01, Math.hypot(dx, dz));
         if (!this.glides() && this.inside(x, z)) {
            // however it came here: out of it first, by the shortest way
            Vec3 out = this.away(x, z);
            this.face(x + out.x * 8, z + out.z * 8, 24.0F);
            this.move(x + out.x * Math.max(speed, OUT_OF_ROCK), z + out.z * Math.max(speed, OUT_OF_ROCK));
            return;
         }
         dx /= l;
         dz /= l;
         if (!this.glides()) {
            double ahead = Math.min(this.room(x + dx * 3, z + dz * 3), this.room(x, z));
            if (ahead < 4.2) {
               Vec3 out = this.away(x, z);
               double k = (4.2 - ahead) / 2.0;
               dx += out.x * k;
               dz += out.z * k;
            }
         }
         double far = this.off(x, z);
         if (far > this.shoal()) {
            double k = Math.min(3, (far - this.shoal()) * 0.4);
            dx += (this.home.getX() + 0.5 - x) / far * k;
            dz += (this.home.getZ() + 0.5 - z) / far * k;
         }
         this.face(x + dx * 8, z + dz * 8, turn);
         Vec3 step = this.ahead(speed).subtract(this.position());
         double nx = x + step.x, nz = z + step.z;
         if (!this.glides() && this.room(nx, nz) < 2.4) {
            Vec3 out = this.away(nx, nz);
            nx += out.x * speed * 0.9;
            nz += out.z * speed * 0.9;
         }
         this.glide(nx, nz);
      }

      /** As {@link #move}, but under the ash it slips along a rock and not into it. */
      private void glide(double x, double z) {
         double x0 = this.getX(), z0 = this.getZ();
         if (!this.glides() && this.inside(x, z) && !this.inside(x0, z0)) {
            if (!this.inside(x, z0)) {
               z = z0;
            } else if (!this.inside(x0, z)) {
               x = x0;
            } else {
               x = x0;
               z = z0;
            }
         }
         this.move(x, z);
      }

      private void move(double x, double z) {
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0.0F;
         double want = this.level(x, z) + this.high;
         this.setPos(x, this.getY() + Mth.clamp(want - this.getY(), -0.45, 0.45), z);
      }

      // ---------------------------------------------------------------- what it is made of

      @Override
      protected void settles(ServerLevel level) {
         this.survey();
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
            amount *= this.share();
         }
         return super.hurt(source, amount);
      }

      /** What a blow is worth now: the ash takes half of it while it swims, and stranded it has nothing to hide behind. */
      float share() {
         return this.act() == STRANDED ? 1.35F : this.act() == JARRED || this.flag(BARE) ? 1.15F : this.under() ? 0.55F : 1.0F;
      }

      @Override
      protected boolean canReel() {
         // in the air it goes on: it would hang there
         return super.canReel() && !(this.act() == BREACH && this.age >= LEAPS && this.age <= LANDS);
      }

      @Override
      protected void parried(ServerPlayer player) {
         this.foiled = true;
      }

      @Override
      protected void act(int act) {
         this.foiled = false;
         this.struck.clear();
         if (this.ring != null) {
            this.ring.discard();
            this.ring = null;
         }
         super.act(act);
      }

      private static int in(float ticks) {
         return (int)ticks;
      }

      private boolean at(float tick) {
         return this.age == (int)tick;
      }

      // ---------------------------------------------------------------- every tick

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.clear == null) {
            return;
         }
         this.look();
         int act = this.act();
         if (this.asleep()) {
            // a fin that cuts slowly round
            double a = Math.atan2(this.getZ() - this.home.getZ() - 0.5, this.getX() - this.home.getX() - 0.5) + 0.35, r = this.shoal() * 0.38;
            this.high = 0;
            this.swim(this.home.getX() + 0.5 + Math.cos(a) * r, this.home.getZ() + 0.5 + Math.sin(a) * r, 0.11, 4.0F);
            this.wake(level, 0.5);
            return;
         }
         if (act == REEL || act == WAKE || act == STRANDED || act == JARRED) {
            this.high = 0;
            this.move(this.getX(), this.getZ());
         } else if (act == TURN) {
            this.high = Math.min(1.0, this.age / 40.0);
            this.move(this.getX(), this.getZ());
         } else if (act == REST) {
            this.high = this.glides() ? 1.0 : 0.0;
         }
         if (act == WAKE) {
            this.rises(level);
         }
         this.drift(level);
         this.holds(level);
      }

      /** The ash it throws up where it goes. */
      private void wake(ServerLevel level, double much) {
         if (this.tickCount % 2 == 0) {
            Vec3 at = this.ahead(1.5);
            level.sendParticles(ash(), at.x, this.getY() + 0.25, at.z, Math.max(1, (int)(7 * much)), 0.7, 0.12, 0.7, 0.06);
         }
         if (this.tickCount % 6 == 0) {
            Vec3 at = this.ahead(-1.5);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, this.getY() + 0.5, at.z, 0, 0.0, 0.35, 0.0, 0.05 + 0.05 * much);
         }
         if (this.tickCount % 14 == 0) {
            this.sound(SoundEvents.SAND_BREAK, 0.7F + (float)much * 0.6F, 0.5F);
         }
      }

      private static BlockParticleOption ash() {
         return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.LIGHT_GRAY_CONCRETE_POWDER.defaultBlockState());
      }

      /** A burst of ash: `wide` blocks, thrown `up`. */
      private void spray(ServerLevel level, double x, double z, double wide, int count, double up) {
         double y = this.floorAt(x, z);
         level.sendParticles(ash(), x, y + 0.3, z, count, wide * 0.5, 0.2 + up * 0.5, wide * 0.5, 0.25 + up * 0.1);
         level.sendParticles(ParticleTypes.CLOUD, x, y + 0.4, z, count / 6, wide * 0.4, 0.2, wide * 0.4, 0.05);
         for (int i = 0; i < count / 4; i++) {
            double a = this.random.nextDouble() * Math.PI * 2;
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + Math.cos(a) * wide * 0.7, y + 0.3, z + Math.sin(a) * wide * 0.7, 0, Math.cos(a) * 0.6, 0.5 + up * 0.4, Math.sin(a) * 0.6, 0.12);
         }
      }

      private void rises(ServerLevel level) {
         if (this.at(2)) {
            this.sound(SoundEvents.WARDEN_DIG, 1.6F, 0.7F);
         }
         if (this.at(20)) {
            this.sound(SoundEvents.WARDEN_EMERGE, 2.0F, 1.3F);
            this.sound(SoundEvents.ELDER_GUARDIAN_CURSE, 1.2F, 0.6F);
            this.spray(level, this.getX(), this.getZ(), 5, 150, 2.5);
         }
         if (this.at(42)) {
            this.sound(SoundEvents.WARDEN_DIG, 1.8F, 0.9F);
            this.spray(level, this.getX(), this.getZ(), 5, 90, 0.8);
         }
      }

      // ---------------------------------------------------------------- choosing

      private ServerPlayer free(ServerPlayer hunter) {
         if (hunter != null && !this.held.containsKey(hunter.getUUID())) {
            return hunter;
         }
         ServerPlayer best = null;
         for (ServerPlayer one : this.hunters(80.0)) {
            if (!this.held.containsKey(one.getUUID()) && (best == null || one.distanceToSqr(this) < best.distanceToSqr(this))) {
               best = one;
            }
         }
         return best;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         ServerPlayer goal = this.free(hunter);
         if (goal != hunter) {
            if (goal == null) {
               // all of them lie under the cloth: it goes round them and waits
               this.round(level, hunter, 0.34);
               return;
            }
            this.prey(goal);
            hunter = goal;
            distance = flat(this.getX(), this.getZ(), hunter);
         }
         this.round(level, hunter, this.gap > 0 ? 0.36 : 0.44);
         // most of what it does it does standing still: not in a rock, unless there is no way out of it within three seconds
         boolean in = !this.glides() && (this.inside(this.getX(), this.getZ()) || this.rock(this.getX(), this.getZ()));
         this.shut = in ? this.shut + 1 : 0;
         if (this.gap <= 0 && (!in || this.shut > 60)) {
            this.act(this.next(hunter, distance));
         }
      }

      private void round(ServerLevel level, ServerPlayer hunter, double speed) {
         if (this.tickCount % 90 == 0 && this.random.nextInt(3) == 0) {
            this.side = -this.side;
         }
         double x = this.getX() - hunter.getX(), z = this.getZ() - hunter.getZ(), d = Math.max(0.1, Math.hypot(x, z)), a = Math.atan2(z, x) + this.side * 0.6;
         double r = this.glides() ? CIRCLE + 1.5 : CIRCLE;
         this.swim(hunter.getX() + Math.cos(a) * r, hunter.getZ() + Math.sin(a) * r, d > 22 ? speed * 1.5 : speed, 7.0F);
         if (!this.glides()) {
            this.wake(level, 1.0);
         } else if (this.tickCount % 26 == 0) {
            this.sound(SoundEvents.PHANTOM_FLAP, 1.6F, 0.5F);
         }
      }

      /** Never the same twice running; the breach, which can be used against it, at least every third time. */
      private int next(ServerPlayer hunter, double distance) {
         int next;
         boolean close = distance < 7.5, out = this.off(hunter.getX(), hunter.getZ()) > this.shoal() + 4;
         this.casts++;
         if (this.glides() && this.drops <= 0 && !this.flag(BARE) && distance < 24) {
            this.drops = 4;
            next = CLOAK;
         } else if (this.since >= 2 || out && this.last != BREACH) {
            next = BREACH;
         } else if (out) {
            next = SPIT;
         } else if (close && this.last != LASH) {
            next = LASH;
         } else if (!this.glides() && this.pulls <= 0 && this.casts > 2 && distance < 20) {
            this.pulls = 5;
            next = UNDERTOW;
         } else {
            int[] all = this.glides() ? new int[] {SKIM, SKIM, SPIT, BREACH} : new int[] {FIN, FIN, SPIT, BREACH};
            next = all[this.random.nextInt(all.length)];
            if (next == this.last) {
               next = next == SPIT ? BREACH : SPIT;
            }
         }
         this.pulls--;
         this.drops--;
         this.since = next == BREACH ? 0 : this.since + 1;
         this.last = next;
         return next;
      }

      // ---------------------------------------------------------------- striking

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.free(this.nearest());
         switch (act) {
            case FIN -> this.finPass(level, hunter);
            case BREACH -> this.breach(level, hunter);
            case LASH -> this.lash(level, hunter);
            case UNDERTOW -> this.undertow(level);
            case SPIT -> this.spit(level, hunter);
            case STRANDED -> this.stranded(level);
            case JARRED -> this.jarred(level);
            case CLOAK -> this.cloak(level, hunter);
            case SKIM -> this.skim(level, hunter);
            default -> this.done(20);
         }
      }

      /** The floor with the loose ash that lies on it. */
      private double ash(double x, double z) {
         double y = this.floorAt(x, z);
         BlockState on = this.level().getBlockState(BlockPos.containing(x, y + 0.01, z));
         return on.hasProperty(BlockStateProperties.LAYERS) ? y + on.getValue(BlockStateProperties.LAYERS) / 8.0 : y;
      }

      /** Just over the highest ripple it lies across: a warning that the ash hides is none. */
      private double over(String shape, double x, double z, float yaw, double size, int state) {
         double low = this.level(x, z), top = this.ash(x, z);
         if (shape.equals("lane") || shape.equals("high")) {
            double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
            for (int i = 0; i <= state; i++) {
               for (int s = -1; s <= 1; s++) {
                  double at = this.ash(x + dx * i - dz * s * size, z + dz * i + dx * s * size);
                  top = at < low + 0.8 ? Math.max(top, at) : top;
               }
            }
         } else {
            double r = shape.equals("fan") ? FAR : size;
            for (int i = 0; i < 24; i++) {
               double a = i * Math.PI / 12, at = this.ash(x + Math.cos(a) * r, z + Math.sin(a) * r);
               top = at < low + 0.8 ? Math.max(top, at) : top;
            }
         }
         return top + 0.06;
      }

      private FloorProp sign(String shape, double x, double z, float yaw, float size, int state, int ticks) {
         return FloorProp.place((ServerLevel)this.level(), this.plan().code() + "/" + shape, x, this.over(shape, x, z, yaw, size, state), z, yaw, size, state).passing(ticks);
      }

      /** Whoever is beside the way it has just come, each once. */
      private void rams(double x0, double z0, double wide, int height, float power) {
         double dx = this.getX() - x0, dz = this.getZ() - z0, l = Math.max(0.001, dx * dx + dz * dz);
         for (ServerPlayer one : this.hunters(30.0)) {
            double along = ((one.getX() - x0) * dx + (one.getZ() - z0) * dz) / l, step = Math.sqrt(l), t = Mth.clamp(along, 0, 1), far = Math.hypot(one.getX() - x0 - dx * t, one.getZ() - z0 - dz * t);
            double over = one.getY() - this.floorAt(one.getX(), one.getZ());
            // its front, not all its length: a leap clears it as it passes
            if (far > wide || (along - t) * step > 1.2 || (t - along) * step > 1.2 || height == 0 && over > 0.62 || height == 1 && over < 0.5 || Math.abs(one.getY() - this.getY()) > 4 || this.held.containsKey(one.getUUID()) || !this.struck.add(one.getUUID())) {
               continue;
            }
            if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(one, this.getX() - dx * 2, this.getZ() - dz * 2, this.throwing() * 0.8, 0.4);
            }
         }
      }

      private void finPass(ServerLevel level, ServerPlayer hunter) {
         if (this.at(1)) {
            this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4F, 0.5F);
            this.sound(SoundEvents.WARDEN_DIG, 1.2F, 1.2F);
         }
         if (this.age < FIN_GOES - 10 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 16.0F);
            this.aim = this.ahead(1.0).subtract(this.position());
         }
         if (this.at(FIN_GOES - 10)) {
            this.aim = this.ahead(1.0).subtract(this.position());
            // the lane ends where a rock does
            int far = 2;
            while (far < 23 && this.room(this.getX() + this.aim.x * far, this.getZ() + this.aim.z * far) > 1.2) {
               far++;
            }
            this.sign("lane", this.getX(), this.getZ(), this.getYRot(), 1.7F, far, 30);
            this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, 0.6F);
         }
         if (this.age < FIN_GOES) {
            this.wake(level, 2.2);
            return;
         }
         if (this.age < FIN_STOPS) {
            if (this.at(FIN_GOES)) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
               this.sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 1.4F, 0.7F);
            }
            double x0 = this.getX(), z0 = this.getZ(), x = x0 + this.aim.x, z = z0 + this.aim.z;
            if (this.room(x, z) < 1.3) {
               this.act(JARRED);
               this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.5F);
               this.spray(level, x, z, 2.5, 70, 1.0);
               return;
            }
            if (this.off(x, z) < this.shoal() + 6) {
               this.move(x, z);
            }
            this.wake(level, 3.0);
            this.spray(level, this.getX(), this.getZ(), 2.0, 14, 0.6);
            this.rams(x0, z0, 1.9, 2, 1.0F);
            if (this.foiled) {
               this.act(JARRED);
               return;
            }
         }
         if (this.at(FIN_STOPS)) {
            this.sound(SoundEvents.TURTLE_AMBIENT_LAND, 2.0F, 0.5F);
            this.spray(level, this.getX(), this.getZ(), 5, 60, 0.6);
         }
         if (this.age >= FIN_ENDS) {
            this.done(16);
         }
      }

      private void breach(ServerLevel level, ServerPlayer hunter) {
         if (this.at(1)) {
            this.sound(SoundEvents.WARDEN_DIG, 2.0F, 0.6F);
            if (hunter != null) {
               this.aim = hunter.position();
               this.ring = this.sign("ring", this.aim.x, this.aim.z, 0, (float)RING, in(LANDS), in(LANDS));
            } else {
               this.done(20);
               return;
            }
         }
         boolean up = this.glides();
         if (this.age < LOCKS && hunter != null) {
            this.aim = hunter.position();
         }
         if (this.ring != null && this.age <= LOCKS) {
            this.ring.setPos(this.aim.x, this.over("ring", this.aim.x, this.aim.z, 0, RING, 0), this.aim.z);
         }
         if (this.age <= LANDS && this.age % 8 == 0) {
            this.sound(SoundEvents.SAND_BREAK, 2.0F, 0.4F + this.age * 0.008F);
            level.sendParticles(ash(), this.aim.x, this.floorAt(this.aim.x, this.aim.z) + 0.2, this.aim.z, 14, RING * 0.4, 0.1, RING * 0.4, 0.05);
         }
         if (this.age < LEAPS) {
            // it takes its run from nine blocks off, on whatever side it is
            double dx = this.getX() - this.aim.x, dz = this.getZ() - this.aim.z, d = Math.max(0.1, Math.hypot(dx, dz));
            double tx = this.aim.x + dx / d * 10, tz = this.aim.z + dz / d * 10, l = Math.hypot(tx - this.getX(), tz - this.getZ()), v = Math.min(l, 0.75);
            this.high = up ? Math.min(6.0, 1.0 + this.age * 0.17) : 0;
            if (l > 0.05) {
               this.glide(this.getX() + (tx - this.getX()) / l * v, this.getZ() + (tz - this.getZ()) / l * v);
            }
            this.face(this.aim.x, this.aim.z, 14.0F);
            this.from = this.position();
            if (!up && this.age % 3 == 0) {
               level.sendParticles(ash(), this.getX(), this.getY() + 0.1, this.getZ(), 5, 0.8, 0.1, 0.8, 0.05);
            }
            return;
         }
         if (this.at(LEAPS)) {
            this.sound(up ? SoundEvents.PHANTOM_SWOOP : SoundEvents.WARDEN_EMERGE, 2.4F, up ? 0.5F : 1.5F);
            if (!up) {
               this.spray(level, this.getX(), this.getZ(), 5, 160, 2.6);
            }
         }
         if (this.age <= LANDS) {
            double t = (this.age - LEAPS) / (LANDS - LEAPS), y1 = this.level(this.aim.x, this.aim.z);
            double top = up ? 2.5 * Math.sin(Math.PI * Math.min(1, t * 1.5)) * (1 - t) : 7.5 * 4 * t * (1 - t);
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(Mth.lerp(t, this.from.x, this.aim.x), Mth.lerp(up ? t * t : t, this.from.y, y1) + top, Mth.lerp(t, this.from.z, this.aim.z));
         }
         if (this.at(LANDS)) {
            this.high = 0;
            this.firm = this.rock(this.aim.x, this.aim.z);
            this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.4F, 0.5F);
            this.sound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0F, 0.6F);
            this.spray(level, this.aim.x, this.aim.z, RING, 200, 1.4);
            Fight.burst(this, this.aim.x, this.floorAt(this.aim.x, this.aim.z), this.aim.z, RING, this.power(1.3F), this.throwing());
            if (this.firm) {
               this.act(STRANDED);
               return;
            }
         }
         if (this.age >= BREACH_ENDS) {
            this.done(14);
         }
      }

      private void stranded(ServerLevel level) {
         if (this.at(2)) {
            this.sound(SoundEvents.TURTLE_HURT, 2.4F, 0.4F);
         }
         if (this.age % 16 == 8 && this.age < STRANDED_ENDS - 14) {
            this.sound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.6F);
            this.sound(SoundEvents.TURTLE_HURT_BABY, 1.8F, 0.4F);
            level.sendParticles(ash(), this.getX(), this.getY() + 0.4, this.getZ(), 24, 2.4, 0.1, 2.4, 0.1);
         }
         if (this.age > STRANDED_ENDS - 14) {
            // it drags itself over the edge
            Vec3 out = this.away(this.getX(), this.getZ());
            if (out == Vec3.ZERO) {
               out = this.ahead(1.0).subtract(this.position());
            }
            this.face(this.getX() + out.x * 5, this.getZ() + out.z * 5, 12.0F);
            this.move(this.getX() + out.x * 0.42, this.getZ() + out.z * 0.42);
         }
         if (this.age >= STRANDED_ENDS) {
            this.spray(level, this.getX(), this.getZ(), 4, 60, 0.6);
            this.leaveRock();
            this.done(16);
         }
      }

      /** Never with its middle in a rock when it swims again. */
      private void leaveRock() {
         for (int i = 0; i < 40 && this.room(this.getX(), this.getZ()) < CLEAR; i++) {
            Vec3 out = this.away(this.getX(), this.getZ());
            if (out == Vec3.ZERO) {
               out = new Vec3(this.home.getX() - this.getX(), 0, this.home.getZ() - this.getZ()).normalize();
            }
            this.put(this.getX() + out.x * 0.5, this.getZ() + out.z * 0.5, this.high);
         }
      }

      private void jarred(ServerLevel level) {
         if (this.at(1)) {
            this.sound(SoundEvents.TURTLE_HURT, 2.2F, 0.45F);
         }
         if (this.age >= JARRED_ENDS) {
            this.leaveRock();
            this.done(14);
         }
      }

      private void lash(ServerLevel level, ServerPlayer hunter) {
         if (this.at(1)) {
            this.sound(SoundEvents.SKELETON_AMBIENT, 2.2F, 0.5F);
         }
         // it turns its back on whom it means
         if (this.age < LASH_1 - 14 && hunter != null) {
            this.face(this.getX() * 2 - hunter.getX(), this.getZ() * 2 - hunter.getZ(), 26.0F);
         }
         if (this.at(LASH_1 - 14)) {
            this.sign("fan", this.getX(), this.getZ(), this.getYRot(), 1.0F, 0, in(LASH_2 - LASH_1 + 16));
         }
         this.high = this.glides() ? 0.3 : 0;
         this.move(this.getX(), this.getZ());
         if (this.at(LASH_1 - 4) || this.at(LASH_2 - 5)) {
            this.sound(SoundEvents.SKELETON_STEP, 2.4F, 0.4F);
         }
         if (this.at(LASH_1) || this.at(LASH_2)) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.4F);
            this.sound(SoundEvents.SKELETON_HURT, 2.0F, 0.5F);
            Vec3 back = this.ahead(-6.0);
            level.sendParticles(ash(), back.x, this.getY() + 0.3, back.z, 70, 3.5, 0.2, 3.5, 0.15);
            for (ServerPlayer one : this.hunters(FAR + 4)) {
               double d = flat(this.getX(), this.getZ(), one);
               if (d > NEAR && d < FAR + 0.4 && this.off(one) > 88.0F && Math.abs(one.getY() - this.getY()) < 3.5 && Fight.hurt(one, this.damageSources().mobAttack(this), this.power(0.6F))) {
                  Fight.throwBack(one, this.getX(), this.getZ(), this.throwing() * 0.7, 0.35);
               }
            }
         }
         if (this.age >= LASH_ENDS) {
            this.done(14);
         }
      }

      private void undertow(ServerLevel level) {
         this.high = 0;
         this.move(this.getX(), this.getZ());
         if (this.at(1)) {
            this.sound(SoundEvents.ELDER_GUARDIAN_AMBIENT_LAND, 2.4F, 0.5F);
         }
         if (this.at(PULLS)) {
            this.sound(SoundEvents.WARDEN_DIG, 2.4F, 0.5F);
            this.ring = this.sign("ring", this.getX(), this.getZ(), 0, 5.2F, in(BITES - PULLS), in(BITES - PULLS));
         }
         if (this.age > PULLS && this.age < BITES) {
            if (this.age % 10 == 0) {
               this.sound(SoundEvents.SAND_FALL, 2.6F, 0.4F);
               this.sound(SoundEvents.BREEZE_INHALE, 1.6F, 0.5F);
            }
            // the ash runs inwards, in turning arms
            for (int i = 0; i < 10; i++) {
               double arm = i % 5 * Math.PI * 0.4, u = this.random.nextDouble(), r = 3 + 19 * u, a = arm + r * 0.13 - this.age * 0.05, x = this.getX() + Math.cos(a) * r, z = this.getZ() + Math.sin(a) * r;
               if (this.room(x, z) > 0.5) {
                  level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, this.floorAt(x, z) + 0.2, z, 0, -Math.cos(a) * 0.8 + Math.sin(a) * 0.3, 0.02, -Math.sin(a) * 0.8 - Math.cos(a) * 0.3, 0.3);
                  level.sendParticles(ash(), x, this.floorAt(x, z) + 0.15, z, 2, 0.4, 0.05, 0.4, 0.02);
               }
            }
            for (ServerPlayer one : this.hunters(24.0)) {
               double dx = this.getX() - one.getX(), dz = this.getZ() - one.getZ(), d = Math.hypot(dx, dz);
               if (d > 1.0 && !this.held.containsKey(one.getUUID()) && !this.rock(one.getX(), one.getZ()) && one.getY() - this.floorAt(one.getX(), one.getZ()) < 0.6) {
                  slide(one, new Vec3(dx / d * 0.066, 0, dz / d * 0.066));
               }
            }
         }
         if (this.at(BITES)) {
            this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 2.4F, 0.5F);
            this.sound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0F, 0.5F);
            this.spray(level, this.getX(), this.getZ(), 5, 160, 1.6);
            Fight.burst(this, this.getX(), this.floorAt(this.getX(), this.getZ()), this.getZ(), 5.2, this.power(1.3F), this.throwing());
         }
         if (this.age >= UNDERTOW_ENDS) {
            this.done(14);
         }
      }

      /** Adds to a hunter's own speed on their own machine: the game has only this one message that does so. */
      private static void slide(ServerPlayer player, Vec3 push) {
         if (player.connection != null) {
            player.connection.send(new ClientboundExplodePacket(player.getX(), player.getY() + 0.1, player.getZ(), 0.1F, List.of(), push, Explosion.BlockInteraction.KEEP, ParticleTypes.WHITE_ASH,
               ParticleTypes.WHITE_ASH, net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EMPTY)));
         }
      }

      private void spit(ServerLevel level, ServerPlayer hunter) {
         this.high = this.glides() ? 1.0 : 0;
         this.move(this.getX(), this.getZ());
         if (this.at(1)) {
            this.sound(SoundEvents.CAMEL_AMBIENT, 2.2F, 0.4F);
         }
         if (hunter != null && this.age < SPIT_1 + SPIT_EACH * 2) {
            this.face(hunter.getX(), hunter.getZ(), 10.0F);
         }
         for (int i = 0; i < 3; i++) {
            if (this.at(SPIT_1 + SPIT_EACH * i)) {
               this.sound(SoundEvents.LLAMA_SPIT, 2.6F, 0.4F);
               this.sound(SoundEvents.BREEZE_SHOOT, 1.6F, 0.5F);
               Vec3 at = this.ahead(4.4);
               // one at them, one to either side: walking on is enough, turning back is not
               double a = Math.toRadians(this.getYRot() + (i - 1) * 24.0);
               Puff puff = new Puff();
               puff.x = at.x;
               puff.z = at.z;
               puff.dx = -Math.sin(a) * 0.34;
               puff.dz = Math.cos(a) * 0.34;
               puff.left = 80;
               puff.body = FloorProp.place(level, this.plan().code() + "/cloud", at.x, this.level(at.x, at.z), at.z, this.getYRot(), 1.5F, 0);
               this.puffs.add(puff);
            }
         }
         if (this.age >= SPIT_ENDS) {
            this.done(16);
         }
      }

      private void drift(ServerLevel level) {
         for (Iterator<Puff> it = this.puffs.iterator(); it.hasNext();) {
            Puff p = it.next();
            ServerPlayer near = null;
            for (ServerPlayer one : this.hunters(80.0)) {
               if (near == null || Math.hypot(one.getX() - p.x, one.getZ() - p.z) < Math.hypot(near.getX() - p.x, near.getZ() - p.z)) {
                  near = one;
               }
            }
            if (near != null) {
               // it leans after them a little, never enough to turn round
               double dx = near.getX() - p.x, dz = near.getZ() - p.z, d = Math.max(0.1, Math.hypot(dx, dz)), v = Math.hypot(p.dx, p.dz);
               p.dx += dx / d * 0.008;
               p.dz += dz / d * 0.008;
               double n = Math.max(0.01, Math.hypot(p.dx, p.dz));
               p.dx *= v / n;
               p.dz *= v / n;
            }
            p.x += p.dx;
            p.z += p.dz;
            double y = this.level(p.x, p.z);
            p.body.setPos(p.x, y, p.z);
            if (p.left % 2 == 0) {
               level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x, y + 1.3, p.z, 1, 0.7, 0.6, 0.7, 0.005);
               level.sendParticles(ash(), p.x, y + 0.5, p.z, 3, 0.8, 0.5, 0.8, 0.02);
            }
            boolean hit = false;
            for (ServerPlayer one : this.hunters(80.0)) {
               if (Math.hypot(one.getX() - p.x, one.getZ() - p.z) < 1.9 && one.getY() - y < 2.8 && one.getY() - y > -2 && !this.held.containsKey(one.getUUID())) {
                  hit = true;
                  if (this.burnt(one, 0.5F)) {
                     one.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0, false, false));
                  }
               }
            }
            if (hit || --p.left <= 0 || !this.onGround(p.x, p.z)) {
               this.level().playSound(null, p.x, y, p.z, SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
               level.sendParticles(ash(), p.x, y + 1.2, p.z, 50, 0.9, 0.9, 0.9, 0.12);
               level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x, y + 1.2, p.z, 10, 0.9, 0.8, 0.9, 0.02);
               p.body.discard();
               it.remove();
            }
         }
      }

      // ---------------------------------------------------------------- the cloth

      /** Between two who stand close, else over one. */
      private Vec3 under(ServerPlayer hunter) {
         ServerPlayer pair = null;
         double best = 5.0;
         for (ServerPlayer other : this.hunters(80.0)) {
            double d = Math.hypot(other.getX() - hunter.getX(), other.getZ() - hunter.getZ());
            if (other != hunter && d < best) {
               best = d;
               pair = other;
            }
         }
         return pair == null ? hunter.position() : hunter.position().lerp(pair.position(), 0.5);
      }

      private void cloak(ServerLevel level, ServerPlayer hunter) {
         if (hunter == null && this.age < DROPS) {
            this.done(10);
            return;
         }
         if (this.at(1)) {
            this.sound(SoundEvents.PHANTOM_SWOOP, 2.4F, 0.5F);
            this.aim = this.under(hunter);
            this.ring = this.sign("veil", this.aim.x, this.aim.z, 0, (float)VEIL, in(FALLS), in(FALLS));
         }
         if (this.age <= DROPS) {
            if (this.age < DROPS - 2) {
               this.aim = this.under(hunter);
            }
            if (this.ring != null) {
               this.ring.setPos(this.aim.x, this.over("veil", this.aim.x, this.aim.z, 0, VEIL, 0), this.aim.z);
            }
            this.high = 1.0 + 4.0 * this.age / DROPS;
         } else {
            this.high = Math.max(1.0, this.high - 0.15);
         }
         // over them and on
         double dx = this.aim.x - this.getX(), dz = this.aim.z - this.getZ(), d = Math.hypot(dx, dz);
         if (this.age <= DROPS && d > 0.6) {
            double v = Math.min(d, d / Math.max(1, DROPS - this.age + 1) + 0.05);
            this.face(this.aim.x, this.aim.z, 14.0F);
            this.move(this.getX() + dx / d * v, this.getZ() + dz / d * v);
         } else {
            Vec3 on = this.ahead(0.5);
            this.move(on.x, on.z);
         }
         if (this.at(DROPS)) {
            this.flag(BARE, true);
            this.loose = 0;
            this.sound(SoundEvents.WOOL_BREAK, 2.4F, 0.4F);
            this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 0.7F);
            this.cloth = FloorProp.place(level, this.plan().code() + "/pall", this.aim.x, this.floorAt(this.aim.x, this.aim.z), this.aim.z, this.getYRot(), 1.0F, 0);
         }
         if (this.at(FALLS) && this.cloth != null) {
            this.takes(level);
         }
         if (this.age >= CLOAK_ENDS) {
            this.done(this.held.isEmpty() ? 10 : 34);
         }
      }

      private void takes(ServerLevel level) {
         this.sound(SoundEvents.WOOL_FALL, 2.6F, 0.4F);
         level.sendParticles(ash(), this.aim.x, this.floorAt(this.aim.x, this.aim.z) + 0.3, this.aim.z, 40, 1.8, 0.1, 1.8, 0.08);
         for (ServerPlayer one : this.hunters(80.0)) {
            if (Math.hypot(one.getX() - this.aim.x, one.getZ() - this.aim.z) > VEIL || Math.abs(one.getY() - this.floorAt(this.aim.x, this.aim.z)) > 2.6) {
               continue;
            }
            if (!MobRules.grabs()) {
               this.burnt(one, 0.7F);
            } else {
               this.held.put(one.getUUID(), one.position());
               one.displayClientMessage(net.minecraft.network.chat.Component.translatable("ashvael.held"), true);
            }
         }
         this.blows = 0;
         this.needs = 3 * Math.max(1, this.held.size());
         this.clothFor = 120;
         if (this.held.isEmpty()) {
            this.sheds();
            return;
         }
         this.cloth.state(1);
         this.cloth.touchable(4.4F, 2.5F, (prop, by) -> this.struckCloth(level, by));
      }

      /** Another's blow opens it at once; those under it need three each. */
      void struckCloth(ServerLevel level, ServerPlayer by) {
         if (this.held.isEmpty() || this.cloth == null) {
            return;
         }
         this.blows += this.held.containsKey(by.getUUID()) ? 1 : this.needs;
         this.level().playSound(null, this.cloth.getX(), this.cloth.getY() + 1, this.cloth.getZ(), SoundEvents.WOOL_HIT, net.minecraft.sounds.SoundSource.PLAYERS, 2.0F, 0.6F);
         level.sendParticles(ParticleTypes.CRIT, this.cloth.getX(), this.cloth.getY() + 1.6, this.cloth.getZ(), 10, 0.9, 0.6, 0.9, 0.2);
         this.cloth.state(2);
         if (this.blows >= this.needs) {
            this.sheds();
         }
      }

      /** It lets go of them, and goes back to its ray. */
      private void sheds() {
         this.held.clear();
         if (this.cloth != null) {
            this.cloth.touchable(0.0F, 0.0F, null);
            this.cloth.state(3);
            this.loose = 24;
            this.level().playSound(null, this.cloth.getX(), this.cloth.getY() + 1, this.cloth.getZ(), SoundEvents.WOOL_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.7F);
         }
      }

      private void holds(ServerLevel level) {
         if (this.cloth != null && this.loose > 0) {
            this.loose--;
            Vec3 to = this.ahead(2.0).add(0, 1.2, 0), way = to.subtract(this.cloth.position());
            if (this.loose < 18) {
               this.cloth.setPos(this.cloth.position().add(way.scale(1.0 / (this.loose + 1))));
            }
            if (this.loose == 0) {
               this.cloth.discard();
               this.cloth = null;
               this.flag(BARE, false);
               this.sound(SoundEvents.WOOL_PLACE, 1.6F, 0.6F);
            }
            return;
         }
         if (this.cloth == null && this.flag(BARE) && this.act() != CLOAK) {
            this.flag(BARE, false); // whatever became of it
         }
         if (this.held.isEmpty()) {
            if (this.cloth != null && this.act() != CLOAK) {
               this.sheds();
            }
            return;
         }
         for (Iterator<Map.Entry<UUID, Vec3>> it = this.held.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Vec3> one = it.next();
            ServerPlayer who = (ServerPlayer)level.getPlayerByUUID(one.getKey());
            if (who == null || !Fight.fair(who) || who.position().distanceToSqr(one.getValue()) > 36) {
               it.remove(); // dead, gone, or carried off by a skill
               continue;
            }
            Vec3 way = one.getValue().subtract(who.position());
            who.setDeltaMovement(way.x * 0.5, Math.min(0, way.y * 0.4), way.z * 0.5);
            who.hurtMarked = true;
         }
         if (this.held.isEmpty()) {
            this.sheds();
            return;
         }
         if (--this.clothFor == 30) {
            this.level().playSound(null, this.cloth.getX(), this.cloth.getY(), this.cloth.getZ(), SoundEvents.WARDEN_TENDRIL_CLICKS, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F);
         }
         if (this.clothFor <= 0) {
            // it draws tight
            for (UUID id : Set.copyOf(this.held.keySet())) {
               if (level.getPlayerByUUID(id) instanceof ServerPlayer who) {
                  this.burnt(who, 0.8F);
               }
            }
            this.sheds();
         }
      }

      /** For its art and the tests: how many lie under the cloth. */
      int held() {
         return this.held.size();
      }

      boolean holds(ServerPlayer who) {
         return this.held.containsKey(who.getUUID());
      }

      /** Where its blow is meant for. */
      Vec3 aim() {
         return this.aim;
      }

      private void skim(ServerLevel level, ServerPlayer hunter) {
         int pass = this.age / (int)PASS, t = this.age % (int)PASS;
         if (pass >= PASSES) {
            this.high = 0;
            this.move(this.getX(), this.getZ());
            if (this.age == (int)(PASS * PASSES) + 6) {
               this.sound(SoundEvents.TURTLE_AMBIENT_LAND, 2.2F, 0.5F);
               this.spray(level, this.getX(), this.getZ(), 5, 60, 0.5);
            }
            if (this.age >= SKIM_ENDS) {
               this.done(14);
            }
            return;
         }
         // low, high, low
         int height = pass % 2;
         if (t == 1) {
            this.struck.clear();
            this.foiled = false;
            this.sound(SoundEvents.PHANTOM_AMBIENT, 2.4F, height == 0 ? 0.5F : 0.8F);
            if (hunter != null) {
               double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (pass == 0 ? 0 : this.side * 1.15);
               this.from = new Vec3(hunter.getX() + Math.cos(a) * 12, 0, hunter.getZ() + Math.sin(a) * 12);
            }
         }
         if (t < PASS_GOES) {
            this.high = height == 0 ? 0.0 : 2.7;
            double dx = this.from.x - this.getX(), dz = this.from.z - this.getZ(), d = Math.hypot(dx, dz);
            if (t < 11 && d > 0.3 && hunter != null) {
               double v = Math.min(d, 1.3);
               this.move(this.getX() + dx / d * v, this.getZ() + dz / d * v);
            } else {
               this.move(this.getX(), this.getZ());
            }
            if (hunter != null && t < 12) {
               this.face(hunter.getX(), hunter.getZ(), 32.0F);
            }
            if (t == 12) {
               this.aim = this.ahead(1.0).subtract(this.position());
               this.sign(height == 0 ? "lane" : "high", this.getX(), this.getZ(), this.getYRot(), 4.0F, 24, 26);
               this.sound(height == 0 ? SoundEvents.NOTE_BLOCK_BASEDRUM.value() : SoundEvents.NOTE_BLOCK_FLUTE.value(), 2.4F, height == 0 ? 0.6F : 1.2F);
            }
            return;
         }
         if (t == (int)PASS_GOES) {
            this.sound(SoundEvents.PHANTOM_SWOOP, 2.6F, height == 0 ? 0.5F : 0.8F);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
         }
         double x0 = this.getX(), z0 = this.getZ();
         this.move(x0 + this.aim.x * 1.4, z0 + this.aim.z * 1.4);
         if (height == 0) {
            this.spray(level, this.getX(), this.getZ(), 5, 16, 0.4);
         }
         this.rams(x0, z0, 4.2, height, 0.8F);
         if (this.foiled) {
            this.act(JARRED);
         }
      }

      // ---------------------------------------------------------------- the turn, the end

      @Override
      protected void turning(ServerLevel level, int phase) {
         if (this.at(1)) {
            this.clearFloor();
            this.leaveRock();
            this.sound(SoundEvents.WARDEN_DIG, 2.4F, 0.6F);
         }
         if (this.at(14)) {
            this.sound(SoundEvents.WARDEN_EMERGE, 2.6F, 1.0F);
            this.spray(level, this.getX(), this.getZ(), 6, 240, 3.0);
         }
         if (this.at(34)) {
            this.sound(SoundEvents.ELDER_GUARDIAN_CURSE, 1.6F, 0.5F);
            this.sound(SoundEvents.WOOL_BREAK, 2.6F, 0.4F);
            this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.0F, 0.5F);
            this.spray(level, this.getX(), this.getZ(), 8, 120, 1.0);
            for (ServerPlayer one : this.hunters(10.0)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 6.0, 0.4);
            }
            this.drops = this.since = 0;
         }
      }

      private void lets() {
         this.puffs.forEach(p -> p.body.discard());
         this.puffs.clear();
         this.held.clear();
         if (this.cloth != null) {
            this.cloth.discard();
            this.cloth = null;
         }
         if (this.ring != null) {
            this.ring.discard();
            this.ring = null;
         }
      }

      @Override
      public void die(DamageSource source) {
         boolean before = this.dead;
         super.die(source);
         if (!before && this.dead && !this.level().isClientSide) {
            this.lets();
            this.flag(BARE, false);
            this.sound(SoundEvents.ELDER_GUARDIAN_DEATH_LAND, 2.4F, 0.4F);
         }
      }

      /** It comes down on the ash, lies still, and goes under with what it holds. */
      @Override
      protected void tickDeath() {
         this.deathTime++;
         if (!(this.level() instanceof ServerLevel level)) {
            return;
         }
         this.high = 0;
         if (this.home != null) {
            this.move(this.getX(), this.getZ());
         }
         if (this.deathTime == 14) {
            this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.8F, 0.5F);
            this.spray(level, this.getX(), this.getZ(), 5, 90, 0.7);
         }
         if (this.deathTime > 64 && this.deathTime % 4 == 0) {
            this.sound(SoundEvents.SAND_FALL, 1.8F, 0.5F);
            level.sendParticles(ash(), this.getX(), this.getY() + 0.3, this.getZ(), 40, 3.0, 0.1, 3.0, 0.05);
         }
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }

      @Override
      public void onRemovedFromLevel() {
         super.onRemovedFromLevel();
         if (!this.level().isClientSide) {
            this.lets();
         }
      }
   }
}
