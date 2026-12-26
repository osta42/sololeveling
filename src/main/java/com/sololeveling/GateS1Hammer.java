package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * The works of one Giant's Anvil in play, by its own clock whatever happens to the smith: the great hammer nobody holds and
 * its shadow, the cracks in the face, the lake, and the rivets that fly and lie about.
 */
final class GateS1Hammer {
   /** What the great hammer does; its art knows by these how high it hangs (client.GateS1Art). */
   static final int HANG = 0, LOW = 1, FOLLOW = 2, TAPPED = 3, TWICE = 4, HELD = 5, FALL = 6, LIFT = 7, STRAIGHT = 8, LAST = 9, ASIDE = 10, LAID = 11, QUICK = 12;
   /** Ticks from the start of a fall to the blow. */
   static final int FALLS = 8;
   /** Half of what it strikes. */
   static final double HALF = 10.0;
   static final int MOST_DENTS = 6, MOST_RIVETS = 12;
   private static final Map<GateStage, GateS1Hammer> ALL = new WeakHashMap<>();

   private static final class Shot {
      GateS1Riveter by;
      Vec3 at, way;
      float power;
      FloorProp prop;
      int left = 19;
   }

   private static final class Stuck {
      FloorProp prop;
      Vec3 at;
      int left = 100;
   }

   final GateStage stage;
   /** The side way has given something: the furnace burns lower, the hammer hangs heavier. */
   boolean valve, vice;
   FloorProp hall, lake, hammer, shadow, cracks, hornShape;
   final FloorProp[] chains = new FloorProp[4];
   private final List<FloorProp> dents = new ArrayList<>();
   private final List<Shot> shots = new ArrayList<>();
   private final List<Stuck> stuck = new ArrayList<>();
   private double x = 8, z = -38;
   private UUID prey;
   private int held = -1, lies = -1, burns = -1;
   private double[] row;
   private int rowAt = -1, rowTick;
   private final List<FloorProp> rowShadows = new ArrayList<>();
   private double waveX, waveZ, wave = -1;
   private final Set<UUID> waved = new HashSet<>();
   private double lakeY = GateS1Place.LAKE, lakeTo = GateS1Place.LAKE, lakeStep;
   private int limit;

   private GateS1Hammer(GateStage stage) {
      this.stage = stage;
   }

   static GateS1Hammer of(GateStage stage) {
      return ALL.computeIfAbsent(stage, GateS1Hammer::new);
   }

   /** Puts all of it up as it is when the gate seals. */
   void raise() {
      GateStage s = this.stage;
      this.hall = s.prop("hall", 0, 0, 0, 0, 0);
      this.lakeY = this.lakeTo = s.red ? GateS1Place.LAKE_RED : GateS1Place.LAKE;
      this.lake = s.prop("lake", 0, this.lakeY, 0, 0, 0);
      this.hammer = s.prop("hammer", this.x, 0, this.z, 0, HANG);
      this.cracks = s.prop("cracks", 0, 0.02, 0, 0, 0);
      int i = 0;
      for (int[] h : GateS1Place.SHACKLES) {
         this.chains[i++] = s.prop("chain", h[0] + 1.5, 6.0, h[1] + 1.5, h[0] < 0 ? 180 : 0, 0);
      }
   }

   private GateS1Brazhal lord() {
      return this.stage.lord() instanceof GateS1Brazhal lord && lord.isAlive() ? lord : null;
   }

   // ---------------------------------------------------------------- the great hammer

   /** It is on its way down, or lies there: nobody should begin anything under it. */
   boolean busy() {
      return this.held >= 0 || this.rowAt >= 0 || this.lies >= 0;
   }

   double x() {
      return this.x;
   }

   double z() {
      return this.z;
   }

   boolean under(double px, double pz, double more) {
      return Math.abs(px - this.x) <= HALF + more && Math.abs(pz - this.z) <= HALF + more;
   }

   private void state(int state) {
      this.hammer.state(state);
   }

   /** For the first time in an age it stirs: dust falls, iron groans, and it hangs lower. */
   void stir() {
      GateStage s = this.stage;
      s.sound(SoundEvents.WARDEN_HEARTBEAT, this.x, 40, this.z, 5.0F, 0.5F);
      s.sound(SoundEvents.CHAIN_FALL, this.x, 40, this.z, 5.0F, 0.5F);
      Vec3 at = s.world(this.x, 40, this.z);
      s.level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.TUFF.defaultBlockState()), at.x, at.y, at.z, 60, 7, 2, 7, 0);
      this.state(LOW);
   }

   /** The Call: from now on it hangs over this hunter, and its shadow goes with them. */
   void follow(ServerPlayer hunter) {
      this.prey = hunter.getUUID();
      double[] to = spot(this.stage, hunter);
      this.x = to[0];
      this.z = to[1];
      if (this.shadow != null) {
         this.shadow.discard();
      }
      this.shadow = this.stage.prop("shadow", this.x, 0.02, this.z, 0, FOLLOW);
      this.state(FOLLOW);
      this.stage.sound(SoundEvents.CHAIN_FALL, this.x, 30, this.z, 4.0F, 0.5F);
      if (this.vice) {
         this.stage.sound(SoundEvents.CHAIN_PLACE, this.x, 10, this.z, 4.0F, 0.6F);
      }
   }

   /** Never nearer to the edge than leaves a way out. */
   private static double[] spot(GateStage stage, ServerPlayer hunter) {
      return new double[] {Math.clamp(stage.x(hunter.getX()), -22.0, 22.0), Math.clamp(stage.z(hunter.getZ()), -40.0, -20.0)};
   }

   void tapped(int count) {
      int to = count == 1 ? TAPPED : TWICE;
      this.state(to);
      if (this.shadow != null) {
         this.shadow.state(to);
      }
      this.stage.sound(SoundEvents.WARDEN_HEARTBEAT, this.x, 24, this.z, 4.0F, 0.5F);
   }

   /** The third tap: here it will fall. */
   void hold() {
      this.prey = null;
      this.held = this.vice ? 54 : 40;
      this.state(HELD);
      if (this.shadow != null) {
         this.shadow.state(HELD);
      }
      this.stage.sound(SoundEvents.CHAIN_FALL, this.x, 20, this.z, 4.0F, 0.6F);
   }

   /** The call was broken off before the third tap: it draws back up. */
   void release() {
      if (this.prey != null) {
         this.prey = null;
         this.state(LOW);
         this.unshade();
      }
   }

   private void unshade() {
      if (this.shadow != null) {
         this.shadow.discard();
         this.shadow = null;
      }
   }

   /** He has his shoulder under it: up it goes. */
   void lift() {
      if (this.lies >= 0) {
         this.lies = -1;
         this.state(LIFT);
         this.stage.sound(SoundEvents.CHAIN_FALL, this.x, 10, this.z, 4.0F, 0.6F);
      }
   }

   /** Three blows along the anvil, from this side to the other. */
   void row(boolean fromWest) {
      this.release();
      int d = fromWest ? 1 : -1;
      this.row = new double[] {-22.0 * d, 0, 22.0 * d};
      this.rowAt = 0;
      this.rowTick = 0;
      this.x = this.row[0];
      this.z = -30;
      this.state(FOLLOW);
      for (double at : this.row) {
         FloorProp one = this.stage.prop("shadow", at, 0.02, -30, 0, HELD);
         this.rowShadows.add(one);
      }
      this.stage.sound(SoundEvents.CHAIN_FALL, 0, 30, -30, 5.0F, 0.5F);
   }

   /** Everything warned of is taken back: a phase turns, or all is over. */
   void still() {
      if (this.busy() || this.prey != null) {
         this.state(this.lies >= 0 ? LIFT : LOW);
      }
      this.held = this.lies = this.rowAt = this.burns = -1;
      this.wave = -1;
      this.prey = null;
      this.unshade();
      this.rowShadows.forEach(FloorProp::discard);
      this.rowShadows.clear();
      this.cracks.state(0);
      for (Shot shot : this.shots) {
         shot.prop.discard();
      }
      this.shots.clear();
   }

   private void swing() {
      if (this.prey != null) {
         ServerPlayer hunter = null;
         for (ServerPlayer one : this.stage.hunters()) {
            if (one.getUUID().equals(this.prey)) {
               hunter = one;
            }
         }
         if (hunter != null) {
            double[] to = spot(this.stage, hunter);
            double dx = to[0] - this.x, dz = to[1] - this.z, l = Math.hypot(dx, dz), step = Math.min(l, 0.42);
            if (l > 0.01) {
               this.x += dx / l * step;
               this.z += dz / l * step;
            }
         }
         put(this.stage, this.shadow, this.x, 0.02, this.z);
      }
      if (this.held >= 0) {
         if (this.held == FALLS) {
            this.state(FALL);
            this.stage.sound(SoundEvents.BREEZE_IDLE_AIR, this.x, 10, this.z, 4.0F, 0.5F);
         }
         if (this.held-- == 0) {
            // it lies before it strikes: if it is he who is under it, it is lifted off him at once
            this.lies = 0;
            this.strike(1.6F, true);
            this.unshade();
         }
      } else if (this.lies >= 0 && ++this.lies > 60) {
         this.lift();
      }
      if (this.lies >= 0) {
         // nobody stands inside it
         for (ServerPlayer player : this.stage.hunters()) {
            double px = this.stage.x(player.getX()) - this.x, pz = this.stage.z(player.getZ()) - this.z, py = this.stage.y(player.getY());
            if (Math.abs(px) < 9.6 && Math.abs(pz) < 9.6 && py > -1 && py < 30) {
               boolean wide = Math.abs(px) > Math.abs(pz);
               player.setDeltaMovement(wide ? Math.signum(px + 0.01) * 0.5 : 0, 0.05, wide ? 0 : Math.signum(pz + 0.01) * 0.5);
               player.hurtMarked = true;
            }
         }
      }
      if (this.rowAt >= 0) {
         int first = 34 + this.rowAt * 24;
         if (this.rowTick == first - FALLS) {
            this.state(FALL);
         }
         if (this.rowTick == first) {
            this.strike(1.4F, false);
            if (!this.rowShadows.isEmpty()) {
               this.rowShadows.removeFirst().discard();
            }
            if (++this.rowAt >= 3) {
               this.rowAt = -1;
               this.lies = 40;
            }
         } else if (this.rowAt > 0 && this.rowTick == first - 22) {
            this.x = this.row[this.rowAt];
            this.state(QUICK);
         }
         this.rowTick++;
      }
      put(this.stage, this.hammer, this.x, 0, this.z);
   }

   private static void put(GateStage stage, FloorProp prop, double x, double y, double z) {
      if (prop != null) {
         Vec3 at = stage.world(x, y, z);
         if (prop.distanceToSqr(at) > 1.0E-5) {
            prop.setPos(at.x, at.y, at.z);
            // else it is told of only once a second
            prop.hasImpulse = true;
         }
      }
   }

   /** The blow: whole in the whole square, on whoever and whatever is there. */
   private void strike(float power, boolean rings) {
      GateStage s = this.stage;
      ServerLevel level = s.level;
      GateS1Brazhal lord = this.lord();
      Vec3 mid = s.world(this.x, 0, this.z);
      s.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, this.x, 1, this.z, 6.0F, 0.5F);
      s.sound(SoundEvents.ANVIL_LAND, this.x, 1, this.z, 6.0F, 0.5F);
      level.sendParticles(ParticleTypes.EXPLOSION, mid.x, mid.y + 0.6, mid.z, 14, 7, 0.4, 7, 0);
      level.sendParticles(ParticleTypes.LAVA, mid.x, mid.y + 0.4, mid.z, 40, 8, 0.3, 8, 0.1);
      this.clearSquare(level);
      if (lord != null) {
         for (ServerPlayer player : s.hunters()) {
            double y = s.y(player.getY());
            if (this.under(s.x(player.getX()), s.z(player.getZ()), 0.3) && y > -2 && y < 24 && lord.burnt(player, power)) {
               Fight.throwBack(player, mid.x, mid.z, 9.0, 0.5);
               Wounds.add(player, Wounds.Kind.DENT, lord, 1);
            }
         }
         if (rings && lord.standsOnFace() && this.under(s.x(lord.getX()), s.z(lord.getZ()), 0.0)) {
            lord.underIt();
         }
      }
      this.dents.add(s.prop("dent", this.x, 0.01, this.z, s.level.random.nextInt(4) * 90, 0));
      if (this.dents.size() > MOST_DENTS) {
         this.dents.removeFirst().discard();
      }
      if (rings) {
         this.wave = 0;
         this.waveX = this.x;
         this.waveZ = this.z;
         this.waved.clear();
      }
   }

   /** Towers hunters have built on his ground do not stand under it. */
   private void clearSquare(ServerLevel level) {
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
      for (int bx = (int)Math.ceil(this.x - HALF); bx <= this.x + HALF; bx++) {
         for (int bz = (int)Math.ceil(this.z - HALF); bz <= this.z + HALF; bz++) {
            for (int by = 0; by <= 24; by++) {
               at.set(this.stage.middle.getX() + bx, this.stage.middle.getY() + by, this.stage.middle.getZ() + bz);
               BlockState state = level.getBlockState(at);
               if (!state.isAir() && !state.is(Blocks.LIGHT) && !GateS1Place.own(bx, by, bz)) {
                  level.destroyBlock(at, true);
               }
            }
         }
      }
   }

   /** The ring of the blow runs out over the iron from the square's four sides. */
   private void ring() {
      if (this.wave < 0) {
         return;
      }
      this.wave += 0.6;
      GateS1Brazhal lord = this.lord();
      if (this.wave > 18 || lord == null) {
         this.wave = -1;
         return;
      }
      double r = HALF + this.wave;
      if ((int)(this.wave / 0.6) % 2 == 0) {
         for (double t = -r; t < r; t += 2.2) {
            for (double[] p : new double[][] {{t, -r}, {r, t}, {-t, r}, {-r, -t}}) {
               double px = this.waveX + p[0], pz = this.waveZ + p[1];
               if (GateS1Place.ANVIL.holds(px, pz, 0)) {
                  Vec3 at = this.stage.world(px, 0.25, pz);
                  GateS1Thing.dot(this.stage.level, at.x, at.y, at.z, GateS1Thing.PALE);
                  GateS1Thing.dot(this.stage.level, at.x, at.y + 0.5, at.z, GateS1Thing.PALE);
               }
            }
         }
      }
      for (ServerPlayer player : this.stage.hunters()) {
         double px = this.stage.x(player.getX()), pz = this.stage.z(player.getZ()), far = Math.max(Math.abs(px - this.waveX), Math.abs(pz - this.waveZ)), py = this.stage.y(player.getY());
         if (Math.abs(far - r) < 0.8 && py > -0.5 && py < 0.8 && !this.waved.contains(player.getUUID()) && !GateS1Place.sheltered(this.waveX, this.waveZ, px, pz)) {
            this.waved.add(player.getUUID());
            if (lord.burnt(player, 0.5F)) {
               Vec3 from = this.stage.world(this.waveX, 0, this.waveZ);
               Fight.throwBack(player, from.x, from.z, 2.5, 0.4);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the cracks

   static final int CRACK_WARN = 28;

   /** All nine go white, and burn; and once more, unless the furnace has been turned down. */
   void burn() {
      this.burns = 0;
      this.cracks.state(1);
      this.stage.sound(SoundEvents.LAVA_AMBIENT, 0, 0, -30, 4.0F, 0.5F);
   }

   private void cracks() {
      if (this.burns < 0) {
         return;
      }
      this.burns++;
      boolean again = !this.valve && this.burns == CRACK_WARN + 20;
      if (this.burns == CRACK_WARN || again) {
         this.cracks.state(2);
         this.stage.sound(SoundEvents.FIRECHARGE_USE, 0, 0, -30, 4.0F, 0.6F);
         GateS1Brazhal lord = this.lord();
         for (int[] c : GateS1Place.CRACKS) {
            Vec3 at = this.stage.world(c[0] + 5, 0.4, c[1]);
            this.stage.level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 26, 2.8, 0.2, 0.5, 0.05);
         }
         if (lord != null) {
            for (ServerPlayer player : this.stage.hunters()) {
               double py = this.stage.y(player.getY());
               if (py > -0.5 && py < 1.4 && GateS1Place.toCrack(this.stage.x(player.getX()), this.stage.z(player.getZ())) < 1.35 && lord.burnt(player, 0.8F)) {
                  Wounds.add(player, Wounds.Kind.BURN, lord, 1);
               }
            }
         }
      }
      if (!this.valve && this.burns == CRACK_WARN + 10) {
         this.cracks.state(1);
      }
      if (this.burns >= CRACK_WARN + (this.valve ? 14 : 34)) {
         this.burns = -1;
         this.cracks.state(0);
      }
   }

   // ---------------------------------------------------------------- the lake

   /** The lake comes up to this height within so many ticks. */
   void rise(double to, int ticks) {
      this.lakeTo = to;
      this.lakeStep = Math.abs(to - this.lakeY) / Math.max(1, ticks);
   }

   double lakeY() {
      return this.lakeY;
   }

   private void flow() {
      if (this.stage.twist == GateRoll.Twist.TIME_LIMIT && this.stage.timeLeft() >= 0 && this.lakeTo < GateS1Place.LAKE_HIGH) {
         // it shows the time that is left
         this.limit = Math.max(this.limit, this.stage.timeLeft());
         double from = this.stage.red ? GateS1Place.LAKE_RED : GateS1Place.LAKE;
         this.rise(from + (-14.0 - from) * (1.0 - this.stage.timeLeft() / (double)Math.max(1, this.limit)), 40);
      }
      if (Math.abs(this.lakeTo - this.lakeY) > 0.002) {
         this.lakeY += Math.clamp(this.lakeTo - this.lakeY, -this.lakeStep, this.lakeStep);
         put(this.stage, this.lake, 0, this.lakeY, 0);
      }
   }

   // ---------------------------------------------------------------- rivets

   void shoot(GateS1Riveter by, Vec3 from, Vec3 way, float power) {
      Shot shot = new Shot();
      shot.by = by;
      shot.at = from;
      shot.way = way;
      shot.power = power;
      GateStage s = this.stage;
      shot.prop = s.prop("rivet", s.x(from.x), s.y(from.y), s.z(from.z), (float)Math.toDegrees(Math.atan2(-way.x, way.z)), 0);
      this.shots.add(shot);
   }

   private void fly() {
      for (Shot shot : List.copyOf(this.shots)) {
         Vec3 to = shot.at.add(shot.way);
         boolean over = --shot.left <= 0 || !shot.by.isAlive();
         BlockHitResult wall = this.stage.level.clip(new ClipContext(shot.at, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext.empty()));
         ServerPlayer struck = null;
         for (ServerPlayer player : this.stage.hunters()) {
            for (int k = 0; k <= 2 && struck == null; k++) {
               Vec3 p = shot.at.lerp(to, k / 2.0);
               if (Math.hypot(player.getX() - p.x, player.getZ() - p.z) < 0.75 && p.y > player.getY() - 0.3 && p.y < player.getY() + 2.1) {
                  struck = player;
               }
            }
         }
         if (struck != null && !over) {
            if (Fight.hurt(struck, shot.by.damageSources().mobAttack(shot.by), shot.by.power(shot.power))) {
               Fight.throwBack(struck, shot.at.x - shot.way.x, shot.at.z - shot.way.z, 1.5, 0.2);
               shot.by.wound(struck, null);
            }
            Fx.shards(this.stage.level, to.x, to.y, to.z, 8, 0.2, 0.3, 0xFFB050);
            over = true;
         } else if (wall.getType() != HitResult.Type.MISS) {
            over = true;
            if (wall.getDirection() == Direction.UP && this.stage.level.getFluidState(wall.getBlockPos()).isEmpty()) {
               this.stick(wall.getLocation(), shot.prop.getYRot());
            } else {
               Fx.shards(this.stage.level, wall.getLocation().x, wall.getLocation().y, wall.getLocation().z, 6, 0.1, 0.3, 0xFFB050);
            }
         }
         if (over) {
            shot.prop.discard();
            this.shots.remove(shot);
         } else {
            shot.at = to;
            shot.prop.setPos(to.x, to.y, to.z);
            shot.prop.hasImpulse = true;
         }
      }
      for (Iterator<Stuck> it = this.stuck.iterator(); it.hasNext();) {
         Stuck one = it.next();
         if (--one.left <= 0 || one.prop.isRemoved()) {
            one.prop.discard();
            it.remove();
         }
      }
   }

   private void stick(Vec3 at, float yaw) {
      GateStage s = this.stage;
      while (this.stuck.size() >= MOST_RIVETS) {
         this.stuck.removeFirst().prop.discard();
      }
      Stuck one = new Stuck();
      one.at = at;
      one.prop = s.prop("rivet", s.x(at.x), s.y(at.y) + 0.24, s.z(at.z), yaw, 1, 0.9F, 0.8F, this::flick);
      this.stuck.add(one);
      s.sound(SoundEvents.ANVIL_PLACE, s.x(at.x), s.y(at.y), s.z(at.z), 0.5F, 1.8F);
   }

   /** Struck by a hunter it flies at whatever stands before them, twelve blocks off at most. */
   private void flick(FloorProp prop, ServerPlayer hunter) {
      Vec3 look = hunter.getLookAngle().multiply(1, 0, 1).normalize();
      GateS1Thing best = null;
      for (GateS1Thing one : this.stage.level.getEntitiesOfClass(GateS1Thing.class, hunter.getBoundingBox().inflate(12, 3, 12), m -> m.isAlive())) {
         Vec3 way = one.position().subtract(hunter.position()).multiply(1, 0, 1);
         if (way.length() < 12.5 && way.normalize().dot(look) > 0.9 && (best == null || one.distanceToSqr(hunter) < best.distanceToSqr(hunter))) {
            best = one;
         }
      }
      Vec3 from = prop.position(), to = best == null ? from.add(look.scale(10)) : best.position().add(0, best.getBbHeight() * 0.5, 0);
      for (int i = 0; i <= 14; i++) {
         Vec3 p = from.lerp(to, i / 14.0);
         this.stage.level.sendParticles(ParticleTypes.SMALL_FLAME, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0);
      }
      this.stage.level.playSound(null, from.x, from.y, from.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.9F);
      if (best != null) {
         best.rouse();
         best.pay(best.elite() ? 0.03F : best instanceof GateS1Clinker ? 0.4F : 0.2F);
      }
      prop.discard();
   }

   /** A Clinker runs over one that still glows, and eats it. */
   boolean eat(GateS1Clinker one) {
      for (Iterator<Stuck> it = this.stuck.iterator(); it.hasNext();) {
         Stuck rivet = it.next();
         if (rivet.at.distanceToSqr(one.position()) < 1.2) {
            rivet.prop.discard();
            it.remove();
            return true;
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- its clock

   void tick() {
      if (this.hammer == null) {
         return;
      }
      this.flow();
      if (this.stage.won) {
         return;
      }
      this.swing();
      this.ring();
      this.cracks();
      this.fly();
   }

   // ---------------------------------------------------------------- the end

   /** Now the ending has the hammer: where, and what it does. */
   void end(double x, double z, float yaw, int state) {
      this.x = x;
      this.z = z;
      this.hammer.setYRot(yaw);
      this.hammer.hasImpulse = true;
      put(this.stage, this.hammer, x, 0, z);
      this.state(state);
   }

   void carry(double x, double z) {
      this.x = x;
      this.z = z;
      put(this.stage, this.hammer, x, 0, z);
   }

   void clean() {
      this.dents.forEach(FloorProp::discard);
      this.dents.clear();
      this.stuck.forEach(one -> one.prop.discard());
      this.stuck.clear();
   }
}
