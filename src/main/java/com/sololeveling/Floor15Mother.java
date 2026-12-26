package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The Broodmother (docs/floors/15-bleeding-pens.md, 6 to 8). Four chains say where she can stand, and break one by one;
 * at half health the last goes, and she believes the sky. She is moved by hand: the arena is empty but for four drums.
 */
public final class Floor15Mother extends FloorMob {
   public static final int RAKE = 10, BITE = 11, TAIL = 12, CHAINS = 13, GUTTER = 14, FIRE = 15, STOOP = 16, GALE = 17, HEAVE = 18, GAZE = 19, MOMENT = 20, FALL = 21, LASH = 22, WHIRL = 23;
   /** Only for pictures: 101 to 105 show her at rest with so many chains broken, 106 in her last quarter. */
   private static final int STILL = 100;
   /** Flags: furious; her last quarter; asleep with her head up, or one eye open; her bite was turned aside; three hunters or more; whom she whips round to is on her left. */
   public static final int FURY = 0, LAST = 1, HEAD = 2, EYE = 3, PARRIED = 4, MANY = 5, LEFT = 6;
   private static final float[] BREAKS = {0.88F, 0.76F, 0.64F, 0.5F};
   /** How far the middle of her can be from a bollard that holds her. */
   public static final double CHAIN = 40.0;
   /** Where a leaping blow lands, how wide its ring is. */
   static final double STOOP_RING = 6.0 * WIDER;

   private final int[] again = new int[24];
   private final Set<UUID> struck = new HashSet<>();
   private final List<Floor15Part> parts = new ArrayList<>();
   private final List<double[]> embers = new ArrayList<>();
   private int heaves, fury, fallen, inArena;
   private boolean gaze;
   private double fromX, fromY, fromZ, goalX, goalZ;
   private float fromYaw;
   private long struckAt;
   private Entity struckBy, struckOn;
   private float turned;

   public Floor15Mother(EntityType<? extends Floor15Mother> type, Level level) {
      super(type, level, BossEvent.BossBarColor.PURPLE);
      this.setNoGravity(true);
   }

   @Override
   public String shape() {
      return "mother";
   }

   private Floor15Fight fight() {
      return this.stage == null ? null : Floor15Fight.of(this.stage);
   }

   // ---------------------------------------------------------------- she is too heavy to be moved by anyone

   @Override
   public void travel(Vec3 input) {
      // what she does with her feet is in glide(); this only tells the client how fast that was
      this.calculateEntityAnimation(false);
   }

   @Override
   public void setDeltaMovement(Vec3 motion) {
      super.setDeltaMovement(Vec3.ZERO);
   }

   @Override
   public void knockback(double strength, double x, double z) {
   }

   @Override
   protected boolean small() {
      return false;
   }

   @Override
   public void push(double x, double y, double z) {
   }

   @Override
   public boolean isInWall() {
      return false;
   }

   @Override
   public AABB getBoundingBoxForCulling() {
      return this.getBoundingBox().inflate(48.0, 24.0, 48.0);
   }

   @Override
   protected int waking() {
      return 60;
   }

   // ---------------------------------------------------------------- her phases

   int broken() {
      return Math.max(0, this.form() - 1);
   }

   boolean loose() {
      return this.form() >= 5;
   }

   @Override
   protected float floorHealth() {
      return this.heaves >= 4 ? 0.0F : this.getMaxHealth() * BREAKS[this.heaves];
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act != HEAVE && act != MOMENT && act != GAZE && act != STOOP && act != FALL && this.home != null;
   }

   @Override
   protected void spent(ServerLevel level) {
      if (this.stage == null) {
         return;
      }
      this.heaves++;
      this.struck.clear();
      this.embers.clear();
      this.act(this.heaves >= 4 ? MOMENT : HEAVE);
   }

   @Override
   protected float power(float share) {
      // even furious, no single blow above the heaviest
      return super.power(this.flag(FURY) ? Math.min(1.6F, share * 1.25F) : share);
   }

   @Override
   protected void done(int gap) {
      super.done(this.flag(LAST) ? gap * 3 / 4 : gap);
   }

   /** Her tap was shut while its chain holds: she looks at whoever did it. */
   void tapShut() {
      this.gaze = true;
   }

   /** One of the young was struck: she lifts her head. */
   void hears() {
      if (this.asleep() && this.level() instanceof ServerLevel) {
         this.flag(HEAD, true);
         this.listening = 60;
         this.sound(SoundEvents.CHAIN_PLACE, 2.5F, 0.5F);
         this.sound(SoundEvents.SNIFFER_IDLE, 2.5F, 0.5F);
      }
   }

   /** Someone stands at the rail: one eye opens, and shuts. */
   void looks() {
      if (this.asleep()) {
         this.flag(EYE, true);
         this.listening = Math.max(this.listening, 40);
      }
   }

   private int listening;

   // ---------------------------------------------------------------- being struck

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || this.act() == MOMENT || this.act() == FALL;
   }

   /** A blow on one of her parts. */
   boolean struck(Floor15Part part, DamageSource source, float amount) {
      this.struckOn = part;
      try {
         return this.hurt(source, amount);
      } finally {
         this.struckOn = null;
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide) {
         return super.hurt(source, amount);
      }
      Entity by = source.getEntity(), on = this.struckOn == null ? this : this.struckOn;
      long now = this.level().getGameTime();
      if (by != null && by == this.struckBy && now == this.struckAt && on != this.lastOn) {
         // one sweep that finds her head and her neck is one blow
         return false;
      }
      if (by instanceof ServerPlayer hunter && this.stage != null) {
         if (this.asleep()) {
            Floor15Fight fight = this.fight();
            if (fight != null) {
               fight.open();
            }
         }
         if (!this.inside(hunter) || Math.hypot(hunter.getX() - this.getX(), hunter.getZ() - this.getZ()) > 30.0) {
            amount *= 0.25F;
         }
      }
      int act = this.act();
      if (act == HEAVE || act == STOOP && this.age > 86) {
         amount *= 1.25F;
      }
      boolean hurt = super.hurt(source, amount);
      if (hurt && by != null) {
         this.struckBy = by;
         this.struckAt = now;
         this.lastOn = on;
      }
      return hurt;
   }

   private Entity lastOn;

   /** A hunter stands in the arena, not in a gate and not behind the glass. */
   private boolean inside(ServerPlayer player) {
      return this.stage == null
         || Floor15Hall.area((int)Math.round(this.stage.x(player.getX())), Math.clamp((int)this.stage.y(player.getY()), 0, 20), (int)Math.round(this.stage.z(player.getZ()))) == 1;
   }

   /** For how long she has paid each hunter no heed, and how long someone has stayed behind her. */
   private final Map<UUID, Integer> ignored = new HashMap<>();
   private int behind;
   /** Whom she has just struck with {@link #cut}. */
   private final List<ServerPlayer> hit = new ArrayList<>();

   /** Her tail answers whoever stays behind her, not a kick. */
   @Override
   protected boolean kicks() {
      return false;
   }

   @Override
   protected double reaches() {
      return 70.0;
   }

   /** Whom she fights now: the one chosen for this attack if they are in the arena, else the nearest there. */
   private ServerPlayer target() {
      ServerPlayer chosen = this.nearest(), best = null;
      if (chosen != null && this.inside(chosen)) {
         return chosen;
      }
      for (ServerPlayer player : this.prey()) {
         if (best == null || player.distanceToSqr(this) < best.distanceToSqr(this)) {
            best = player;
         }
      }
      return best;
   }

   private boolean at(ServerPlayer player, double reach) {
      return Math.hypot(player.getX() - this.getX(), player.getZ() - this.getZ()) < reach;
   }

   private boolean behind(ServerPlayer player) {
      return this.off(player) > 112 && this.at(player, 16) && player.getY() - this.getY() < 6;
   }

   private void heeds(ServerPlayer player) {
      this.ignored.put(player.getUUID(), 0);
   }

   /** Counts who stands behind her, and who is left alone. */
   private void watch() {
      List<ServerPlayer> all = this.prey();
      this.behind = Math.clamp(this.behind + (all.stream().anyMatch(this::behind) ? 1 : -2), 0, 60);
      this.ignored.keySet().removeIf(id -> all.stream().noneMatch(p -> p.getUUID().equals(id)));
      for (ServerPlayer player : all) {
         this.ignored.merge(player.getUUID(), 1, Integer::sum);
      }
   }

   private ServerPlayer longestIgnored() {
      ServerPlayer best = null;
      for (ServerPlayer player : this.prey()) {
         if (best == null || this.ignored.getOrDefault(player.getUUID(), 0) > this.ignored.getOrDefault(best.getUUID(), 0)) {
            best = player;
         }
      }
      return best;
   }

   private boolean whirl(ServerPlayer to) {
      this.prey(to);
      this.begin(WHIRL, 160, false);
      double way = Math.toDegrees(Mth.atan2(to.getZ() - this.getZ(), to.getX() - this.getX())) - 90.0;
      this.flag(LEFT, Mth.wrapDegrees((float)way - this.getYRot()) < 0);
      this.heeds(to);
      return true;
   }

   private List<ServerPlayer> prey() {
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer player : this.hunters(110.0)) {
         if (this.inside(player)) {
            all.add(player);
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- where she can stand

   private double x() {
      return this.stage.x(this.getX());
   }

   private double z() {
      return this.stage.z(this.getZ()) - Floor15Hall.M;
   }

   /** The nearest place to this one where she can stand, counted from the arena's middle. */
   private double[] allowed(double x, double z, float yaw) {
      double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a);
      boolean last = this.flag(LAST);
      for (int turn = 0; turn < 7; turn++) {
         // nose and tail stay inside the walls
         for (double end : new double[] {15.5, -14}) {
            double ex = x + fx * end, ez = z + fz * end;
            x -= Math.signum(ex) * Math.max(0, Math.abs(ex) - 40);
            z -= Math.signum(ez) * Math.max(0, Math.abs(ez) - 40);
            double over = (Math.abs(ex) + Math.abs(ez) - 69) / 2;
            if (over > 0) {
               x -= Math.signum(ex) * over;
               z -= Math.signum(ez) * over;
            }
         }
         x = Math.clamp(x, -34, 34);
         z = Math.clamp(z, -34, 34);
         for (int i = 0; i < 4; i++) {
            double bx = Floor15Hall.BOLLARDS[i][0], bz = Floor15Hall.BOLLARDS[i][1] - Floor15Hall.M, dx = x - bx, dz = z - bz, far = Math.hypot(dx, dz);
            if (far < 6.2) {
               double by = far < 0.01 ? 1 : 6.2 / far;
               x = bx + dx * by;
               z = bz + dz * by;
            } else if (i >= this.broken() && far > CHAIN) {
               x = bx + dx * CHAIN / far;
               z = bz + dz * CHAIN / far;
            }
         }
         if (last) {
            double far = Math.hypot(x, z + 34);
            if (far > 16) {
               x *= 16 / far;
               z = -34 + (z + 34) * 16 / far;
            }
         }
      }
      return new double[] {x, z};
   }

   /** Turns, and walks as far as she faces where she is going. */
   private void glide(double tx, double tz, double lookX, double lookZ, double speed, float turning) {
      double x = this.x(), z = this.z(), dx = tx - x, dz = tz - z, far = Math.hypot(dx, dz);
      this.turnTo(lookX, lookZ, turning);
      double step = Math.min(speed, far);
      double nx = x, nz = z;
      if (far > 0.05) {
         // round a drum, not against it
         for (int[] b : Floor15Hall.BOLLARDS) {
            double bx = b[0] - x, bz = b[1] - Floor15Hall.M - z, near = Math.hypot(bx, bz);
            if (near < 8.5 && bx * dx + bz * dz > 0) {
               double side = Math.signum(dx * bz - dz * bx);
               dx += -side * -bz / near * far * 0.9;
               dz += -side * bx / near * far * 0.9;
            }
         }
         double l = Math.hypot(dx, dz);
         nx += dx / l * step;
         nz += dz / l * step;
      }
      this.stand(nx, nz);
   }

   private void turnTo(double x, double z, float speed) {
      Vec3 at = this.stage.world(x, 0, z + Floor15Hall.M);
      float was = this.getYRot();
      this.face(at.x, at.z, speed);
      this.turned = Mth.wrapDegrees(this.getYRot() - was);
   }

   private void yaw(float yaw, float speed) {
      float to = Mth.approachDegrees(this.getYRot(), yaw, speed);
      this.turned = Mth.wrapDegrees(to - this.getYRot());
      this.setYRot(to);
      this.yBodyRot = to;
      this.setYHeadRot(to);
   }

   private void stand(double x, double z) {
      double[] to = this.allowed(x, z, this.getYRot());
      // never a jump: what the walls ask for is given step by step
      double dx = to[0] - this.x(), dz = to[1] - this.z(), far = Math.hypot(dx, dz), most = 0.45;
      double by = far > most ? most / far : 1;
      this.put(this.x() + dx * by, 0, this.z() + dz * by);
   }

   private void put(double x, double y, double z) {
      Vec3 at = this.stage.world(x, y, z + Floor15Hall.M);
      this.setPos(at.x, at.y, at.z);
      this.setOnGround(y <= 0.01);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.turned = 0;
      if (this.stage == null) {
         return;
      }
      for (int i = 0; i < this.again.length; i++) {
         this.again[i]--;
      }
      if (this.listening > 0 && --this.listening == 0) {
         this.flag(HEAD, false);
         this.flag(EYE, false);
      }
      if (this.fury > 0 && --this.fury == 0) {
         this.flag(FURY, false);
      }
      this.flag(MANY, this.prey().size() >= 3);
      if (!this.asleep()) {
         this.watch();
      }
      if (this.asleep()) {
         this.sleeping(level);
      } else if (this.loose() && !this.flag(LAST) && this.getHealth() < this.getMaxHealth() * 0.25F && this.act() == REST) {
         this.flag(LAST, true);
         this.sound(SoundEvents.SNIFFER_IDLE, 2.4F, 0.4F);
      }
      this.burning(level);
      this.pieces(level);
   }

   private void sleeping(ServerLevel level) {
      if (this.tickCount % 70 == 0) {
         this.sound(SoundEvents.HORSE_BREATHE, 2.2F, 0.4F);
      }
      Floor15Fight fight = this.fight();
      if (fight == null || !fight.opened) {
         return;
      }
      for (ServerPlayer player : this.prey()) {
         this.inArena++;
         if (Math.hypot(player.getX() - this.getX(), player.getZ() - this.getZ()) < 24.0 || this.inArena > 200) {
            this.rouse();
            return;
         }
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.flag(HEAD, false);
      this.flag(EYE, false);
      this.sound(SoundEvents.SNIFFER_SCENTING, 2.5F, 0.4F);
      this.sound(SoundEvents.CHAIN_PLACE, 2.5F, 0.5F);
      Floor15Fight fight = this.fight();
      if (fight != null) {
         fight.motherWakes();
      }
   }

   // ---------------------------------------------------------------- her pieces: struck where she looks to be

   /** Which bone each hangs on, where in her as she is made, and how thick. */
   private static final Object[][] PIECES = {{"head", 0.0, 13.0, 15.2, 2.6F}, {"n3", 0.0, 12.6, 12.0, 2.2F}, {"n1", 0.0, 9.5, 9.1, 2.6F}, {"body", 0.0, 6.4, 5.6, 4.2F}, {"body", 0.0, 6.0, -4.6, 3.8F},
      {"t1", 0.0, 5.0, -10.8, 2.6F}, {"t3", 0.0, 2.7, -16.0, 2.2F}, {"t4", 0.0, 1.9, -19.0, 2.0F}, {"fl3", 3.5, 1.2, 5.4, 2.0F}, {"fr3", -3.5, 1.2, 5.4, 2.0F}, {"wl2", 9.0, 8.8, 1.0, 3.0F}, {"wr2", -9.0, 8.8, 1.0, 3.0F}};

   private void pieces(ServerLevel level) {
      if (this.parts.isEmpty()) {
         for (Object[] piece : PIECES) {
            Floor15Part part = Floor15.PART.get().create(level);
            if (part == null) {
               return;
            }
            part.of(this, (Float)piece[4]);
            part.setPos(this.position());
            level.addFreshEntity(part);
            this.parts.add(part);
         }
      }
      int flags = 0;
      for (int i = 0; i <= LEFT; i++) {
         flags |= this.flag(i) ? 1 << i : 0;
      }
      float t = this.acting(0), walk = Math.min(1, this.walkAnimation.speed());
      Floor15Rig.Fk fk = new Floor15Rig.Fk(Floor15Rig.MOTHER);
      Floor15Rig.emit(Floor15Rig.MOTHER, Floor15Rig.mother(this.act(), t, this.form(), this.tickCount, walk, this.walkAnimation.position() * 0.62F, -this.turned, flags), fk);
      double a = Math.toRadians(this.getYRot()), cos = Math.cos(a), sin = Math.sin(a);
      for (int i = 0; i < PIECES.length; i++) {
         Object[] piece = PIECES[i];
         Vector3f p = fk.at((String)piece[0], (Double)piece[1], (Double)piece[2], (Double)piece[3]);
         this.parts.get(i).middle(new Vec3(this.getX() + p.x * cos - p.z * sin, this.getY() + p.y, this.getZ() + p.x * sin + p.z * cos));
      }
   }

   // ---------------------------------------------------------------- choosing

   private ServerPlayer farthest(double reach) {
      ServerPlayer best = null;
      for (ServerPlayer player : this.prey()) {
         double far = Math.hypot(player.getX() - this.getX(), player.getZ() - this.getZ());
         if (far < reach && (best == null || far > best.distanceTo(this))) {
            best = player;
         }
      }
      return best;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer nearest, double ignored) {
      if (this.stage == null) {
         return;
      }
      if (this.gaze) {
         this.gaze = false;
         this.act(GAZE);
         return;
      }
      ServerPlayer hunter = this.target();
      if (hunter == null) {
         // nobody here: she goes back to the glass, as near as she can
         this.glide(0, -24, 0, -60, 0.12, 1.5F);
         return;
      }
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()) - Floor15Hall.M, x = this.x(), z = this.z(), far = Math.hypot(hx - x, hz - z);
      float off = this.off(hunter);
      boolean eggs = Math.abs(hx) < 21 && hz < -30, last = this.flag(LAST);
      if (this.behind >= 34 && this.ready(LASH)) {
         // two seconds behind her: she does not wait for her next turn
         this.behind = 0;
         for (ServerPlayer player : this.prey()) {
            if (this.behind(player)) {
               this.heeds(player);
            }
         }
         this.begin(LASH, 120, eggs);
         return;
      }
      if (this.gap <= 6 && this.ready(WHIRL)) {
         ServerPlayer lonely = this.longestIgnored();
         if (lonely != null && lonely != hunter && this.ignored.getOrDefault(lonely.getUUID(), 0) > 200 && this.off(lonely) > 60 && this.at(lonely, 60)) {
            this.whirl(lonely);
            return;
         }
         // who is close behind her gets the tail first
         if (off > 100 && !(this.behind(hunter) && (this.ready(TAIL) || this.ready(LASH)))) {
            this.whirl(hunter);
            return;
         }
      }
      if (this.gap <= 0 && this.choose(hunter, far, off, eggs, last)) {
         this.heeds(this.target() == null ? hunter : this.target());
         return;
      }
      // near enough to rake, and no nearer
      double keep = 9.5, tx = hx + (x - hx) / Math.max(0.1, far) * keep, tz = hz + (z - hz) / Math.max(0.1, far) * keep;
      if (far < keep - 1.5) {
         tx = x + (x - hx) / Math.max(0.1, far) * 1.5;
         tz = z + (z - hz) / Math.max(0.1, far) * 1.5;
      }
      if (this.loose() && Math.hypot(hx, hz + 34) > 44 && !last) {
         // too far from the eggs to follow: she watches from the glass
         tx = 0;
         tz = -24;
      }
      double speed = off > 60 ? 0.05 : 0.17;
      this.glide(tx, tz, hx, hz, speed, off > 60 ? 3.4F : 2.2F);
      if (this.tickCount % 22 == 0 && this.walkAnimation.speed() > 0.2F) {
         this.sound(SoundEvents.RAVAGER_STEP, 1.8F, 0.5F);
         this.sound(SoundEvents.CHAIN_STEP, 1.2F, 0.5F);
      }
   }

   private boolean ready(int act) {
      return this.again[act] <= 0;
   }

   private boolean begin(int act, int rest, boolean eggs) {
      this.again[act] = (int)(rest * (eggs ? 0.67F : 1.0F) * (this.flag(LAST) ? 0.75F : 1.0F)) + 40;
      this.struck.clear();
      this.act(act);
      return true;
   }

   private boolean choose(ServerPlayer hunter, double far, float off, boolean eggs, boolean last) {
      int broken = this.broken();
      if (this.ready(TAIL) && this.prey().stream().anyMatch(p -> this.behind(p) && this.at(p, 15))) {
         return this.begin(TAIL, 90, eggs);
      }
      if (this.loose() && !eggs) {
         ServerPlayer away = this.farthest(110);
         if (!last && this.ready(STOOP) && away != null && !this.at(away, 9) && !this.byEggs(away)) {
            // down on whoever stands back
            this.prey(away);
            this.heeds(away);
            return this.begin(STOOP, 260, false);
         }
         if (this.ready(FIRE) && off < 20 && far > 13 && far < (last ? 30 : 42) && this.spares(this.getYRot())) {
            return this.begin(FIRE, 220, false);
         }
         if (!last && this.ready(GALE) && off < 30 && far < 18 && this.spares(this.getYRot()) && this.random.nextInt(3) == 0) {
            return this.begin(GALE, 240, false);
         }
      }
      if (broken > 0 && this.ready(CHAINS) && far < 21 && off < 70) {
         return this.begin(CHAINS, 130, eggs);
      }
      if (!this.loose() && this.ready(GUTTER) && off < 25 && far > 12 && far < 34) {
         return this.begin(GUTTER, 260, eggs);
      }
      if (far < 11 && off < 55 && this.ready(RAKE)) {
         return this.begin(RAKE, 50, eggs);
      }
      ServerPlayer at = this.flag(MANY) ? this.farthest(20.5) : hunter;
      if (at != null && this.ready(BITE)) {
         double reach = Math.hypot(at.getX() - this.getX(), at.getZ() - this.getZ());
         if (reach < 20.5 && reach > 7 && this.off(at) < 14) {
            this.prey(at);
            this.heeds(at);
            return this.begin(BITE, 80, eggs);
         }
      }
      return false;
   }

   private boolean byEggs(ServerPlayer player) {
      return Math.abs(this.stage.x(player.getX())) < 21 && this.stage.z(player.getZ()) - Floor15Hall.M < -30;
   }

   /** Fire and wind sent this way, and turned as far as they turn, go nowhere near the glass. */
   private boolean spares(float yaw) {
      for (int turn = -82; turn <= 82; turn += 8) {
         double a = Math.toRadians(yaw + turn), fx = -Math.sin(a), fz = Math.cos(a);
         for (double r = 6; r <= 42; r += 3) {
            if (Math.abs(this.x() + fx * r) < 22 && this.z() + fz * r < -40) {
               return Math.abs(turn) > 30 && r > 30;
            }
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- her blows

   /** Everyone in a part of a ring about a point before her: {@code from} blocks ahead, turned from where she looks. */
   private int cut(double from, double reach, float turned, float arc, float power, boolean parry) {
      this.hit.clear();
      double a = Math.toRadians(this.getYRot()), px = this.getX() - Math.sin(a) * from, pz = this.getZ() + Math.cos(a) * from;
      for (ServerPlayer player : this.prey()) {
         double dx = player.getX() - px, dz = player.getZ() - pz;
         float to = (float)Math.toDegrees(Mth.atan2(dz, dx)) - 90.0F;
         if (Math.hypot(dx, dz) > reach + 0.4 || player.getY() - this.getY() > 6 || Math.abs(Mth.wrapDegrees(to - this.getYRot() - turned)) > arc / 2) {
            continue;
         }
         if (parry ? Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power)) : this.burnt(player, power)) {
            Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * Math.clamp(power, 0.6, 1.2), 0.38);
            this.hit.add(player);
         }
      }
      return this.hit.size();
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == BITE) {
         this.flag(PARRIED, true);
         this.sound(SoundEvents.ENDER_DRAGON_HURT, 1.6F, 0.6F);
      }
   }

   private void voice(SoundEvent sound, float pitch) {
      this.level().playSound(null, this.getX(), this.getY() + 9, this.getZ(), sound, SoundSource.HOSTILE, 3.0F, pitch);
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      if (this.stage == null) {
         this.stillLife(act);
         return;
      }
      ServerPlayer near = this.target();
      double hx = near == null ? this.stage.x(this.ahead(20).x) : this.stage.x(near.getX()), hz = near == null ? this.stage.z(this.ahead(20).z) - Floor15Hall.M : this.stage.z(near.getZ()) - Floor15Hall.M;
      int t = this.age;
      switch (act) {
         case RAKE -> {
            if (t == 1) {
               this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.4F);
            }
            if (t < 12 || t > 19 && t < 27) {
               this.glide(this.x(), this.z(), hx, hz, 0, 2.0F);
            }
            if (t == 18 || t == 32) {
               this.cut(0, 11, 0, 120, t == 18 ? 0.7F : 0.8F, true);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
               this.sound(SoundEvents.RAVAGER_ATTACK, 1.4F, 0.6F);
               this.scrape(level, 8, 5);
            }
            if (t >= 46) {
               this.done(16);
            }
         }
         case BITE -> {
            if (t == 1) {
               this.flag(PARRIED, false);
               this.voice(SoundEvents.WARDEN_TENDRIL_CLICKS, 0.5F);
            }
            if (t < 14) {
               ServerPlayer at = near;
               if (at != null) {
                  this.turnTo(this.stage.x(at.getX()), this.stage.z(at.getZ()) - Floor15Hall.M, 2.0F);
               }
            }
            if (t == 23) {
               this.cut(4, 16, 0, 30, 1.1F, true);
               for (ServerPlayer player : this.hit) {
                  Wounds.add(player, Wounds.Kind.BLEED, this, 1);
               }
               this.voice(SoundEvents.PHANTOM_BITE, 0.4F);
               this.sound(SoundEvents.RAVAGER_ATTACK, 1.8F, 0.5F);
               this.scrape(level, 15, 3);
            }
            if (t >= (this.flag(PARRIED) ? 84 : 64)) {
               this.done(16);
            }
         }
         case TAIL -> {
            if (t == 1) {
               this.sound(SoundEvents.BONE_BLOCK_HIT, 2.0F, 0.5F);
            }
            if (t < 20 && t % 4 == 0) {
               this.sound(SoundEvents.BONE_BLOCK_STEP, 1.6F, 0.7F + t * 0.02F);
            }
            if (t == 21) {
               this.cut(0, 15, 180, 130, 0.7F, true);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.2F, 0.3F);
               this.scrape(level, -12, 6);
            }
            if (t >= 44) {
               this.done(16);
            }
         }
         case LASH -> {
            // low along the stone to her left, and all the way back
            if (t == 1) {
               this.sound(SoundEvents.BONE_BLOCK_HIT, 2.4F, 0.4F);
               this.voice(SoundEvents.SNIFFER_IDLE, 0.4F);
            }
            if (t < 24 && t % 4 == 0 || t > 30 && t < 42 && t % 4 == 0) {
               this.sound(SoundEvents.BONE_BLOCK_STEP, 1.8F, 0.6F + (t < 24 ? t : t - 18) * 0.02F);
            }
            if (t == 25 || t == 43) {
               this.cut(0, 17, 180, 170, t == 25 ? 0.8F : 0.9F, true);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.3F);
               this.sound(SoundEvents.GRINDSTONE_USE, 1.2F, 0.4F);
               this.scrape(level, -9, 9);
               this.scrape(level, -14, 9);
            }
            if (t >= 64) {
               this.done(16);
            }
         }
         case WHIRL -> {
            if (t == 1) {
               this.voice(SoundEvents.SNIFFER_SCENTING, 0.5F);
            }
            if (t == 14) {
               this.voice(SoundEvents.RAVAGER_ATTACK, 0.5F);
               this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.5F);
            }
            if (t > 14 && t <= 36) {
               this.glide(this.x(), this.z(), hx, hz, 0, 9.0F);
               if (t % 7 == 0) {
                  this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.5F);
                  this.scrape(level, 4, 6);
               }
            }
            if (t >= 42) {
               // and now it is this one's turn
               this.done(2);
               if (near != null) {
                  this.prey(near);
               }
            }
         }
         case CHAINS -> this.looseChains(level, t, hx, hz);
         case GUTTER -> {
            if (t == 1) {
               this.voice(SoundEvents.WARDEN_SONIC_CHARGE, 0.6F);
            }
            if (t < 34) {
               this.turnTo(hx, hz, 1.6F);
            }
            if (t == 41) {
               this.voice(SoundEvents.FIRE_EXTINGUISH, 0.4F);
            }
            if (t > 41 && t % 12 == 0) {
               this.voice(SoundEvents.CAMEL_AMBIENT, 0.4F);
            }
            if (t > 40 && t < 90 && t % 3 == 0) {
               Vec3 at = this.mouth();
               level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 3, 0.5, 0.3, 0.5, 0.02);
            }
            if (t >= 92) {
               this.done(12);
            }
         }
         case FIRE -> this.fire(level, t, near, hx, hz);
         case STOOP -> this.stoop(level, t, near);
         case GALE -> {
            if (t == 1) {
               this.voice(SoundEvents.BREEZE_INHALE, 0.4F);
            }
            if (t < 20) {
               this.turnTo(hx, hz, 1.5F);
            }
            if (t < 30 && t % 2 == 0) {
               Floor15Mobs.gather(level, this, 16, 90);
            }
            if (t >= 30 && t < 70) {
               if (t % 7 == 3) {
                  this.voice(SoundEvents.ENDER_DRAGON_FLAP, 0.6F);
               }
               for (ServerPlayer player : this.prey()) {
                  double far = Math.hypot(player.getX() - this.getX(), player.getZ() - this.getZ());
                  if (far < 20 && far > 6 && this.off(player) < 45 && this.shelter(this.x(), this.z(), player) < 0) {
                     Floor15Mobs.blow(this, player, 0.3, 0.4F, this.struck);
                  }
               }
               Floor15Mobs.gust(level, this, 18, 90);
               Floor15Mobs.gust(level, this, 18, 90);
            }
            if (t >= 84) {
               this.done(20);
            }
         }
         case HEAVE -> this.heave(level, t);
         case GAZE -> {
            if (t == 1) {
               this.voice(SoundEvents.SNIFFER_IDLE, 0.5F);
            }
            this.turnTo(hx, hz, 3.0F);
            if (t == 40) {
               this.voice(SoundEvents.HORSE_BREATHE, 0.4F);
            }
            if (t >= 80) {
               this.done(16);
            }
         }
         case MOMENT -> this.moment(level, t, near);
         case FALL -> {
            // only for a picture: when she really falls it is tickDeath that counts
            if (t >= 260) {
               this.done(20);
            }
         }
         default -> this.done(20);
      }
   }

   private void scrape(ServerLevel level, double ahead, double wide) {
      Vec3 at = this.ahead(ahead);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.POLISHED_TUFF.defaultBlockState()), at.x, at.y + 0.1, at.z, 40, wide * 0.5, 0.1, wide * 0.5, 0.1);
   }

   private Vec3 mouth() {
      Floor15Part head = this.parts.isEmpty() ? null : this.parts.get(0);
      return head == null ? this.ahead(14).add(0, 5, 0) : head.position().add(0, 0.8, 0).add(this.ahead(1).subtract(this.position()).scale(2.5));
   }

   /** How many strips her loose chains make, and which way each lies: the art asks too. */
   public static int strips(int form, boolean many) {
      return Math.min(5, Math.max(1, form - 1 + (many ? 1 : 0)));
   }

   public static float strip(int i, int count) {
      return (i - (count - 1) / 2.0F) * 35.0F;
   }

   private void looseChains(ServerLevel level, int t, double hx, double hz) {
      if (t < 10) {
         this.turnTo(hx, hz, 2.0F);
      }
      if (t % 5 == 1 && t < 26) {
         this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.5F + t * 0.02F);
      }
      if (t == 26) {
         int count = strips(this.form(), this.flag(MANY));
         this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 1.2F, 0.5F);
         for (int i = 0; i < count; i++) {
            // the art's own turn goes the other way round
            double a = Math.toRadians(this.getYRot() - strip(i, count)), fx = -Math.sin(a), fz = Math.cos(a);
            for (ServerPlayer player : this.prey()) {
               double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz, aside = Math.abs(dx * fz - dz * fx);
               if (along > 3.5 && along < 22.3 && aside < 1.5 && player.getY() - this.getY() < 2.2 && this.struck.add(player.getUUID()) && this.burnt(player, 1.0F)) {
                  Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 0.7, 0.4);
               }
            }
            for (int k = 5; k < 22; k += 3) {
               level.sendParticles(ParticleTypes.CRIT, this.getX() + fx * k, this.getY() + 0.3, this.getZ() + fz * k, 5, 0.5, 0.2, 0.5, 0.15);
            }
         }
      }
      if (t >= 46) {
         this.done(18);
      }
   }

   /** Which drum stands between a place (from the arena's middle) and a hunter, or -1. */
   private int shelter(double x, double z, ServerPlayer player) {
      double px = this.stage.x(player.getX()), pz = this.stage.z(player.getZ()) - Floor15Hall.M, dx = px - x, dz = pz - z, l2 = dx * dx + dz * dz;
      for (int i = 0; i < 4; i++) {
         double bx = Floor15Hall.BOLLARDS[i][0] - x, bz = Floor15Hall.BOLLARDS[i][1] - Floor15Hall.M - z, u = (bx * dx + bz * dz) / Math.max(0.01, l2);
         if (u > 0 && u < 1 && Math.hypot(bx - dx * u, bz - dz * u) < 2.1 && player.getY() - this.stage.middle.getY() < 3.4) {
            return i;
         }
      }
      return -1;
   }

   private void fire(ServerLevel level, int t, ServerPlayer near, double hx, double hz) {
      boolean last = this.flag(LAST);
      double reach = last ? 14 : 26;
      if (t == 1) {
         this.voice(SoundEvents.WARDEN_SONIC_CHARGE, 0.5F);
      }
      if (t == 20) {
         this.voice(SoundEvents.BEACON_POWER_SELECT, 0.5F);
      }
      if (t < 30) {
         this.turnTo(hx, hz, 1.8F);
      } else if (t >= 40 && t < 80) {
         float was = this.getYRot();
         this.turnTo(hx, hz, 1.5F);
         if (!this.spares(this.getYRot())) {
            this.yaw(was, 180);
            this.turned = 0;
         }
      }
      if (t == 40) {
         this.voice(SoundEvents.BLAZE_SHOOT, 0.4F);
         this.voice(SoundEvents.ENDER_DRAGON_GROWL, 0.8F);
      }
      if (t >= 40 && t < 80) {
         if (t % 6 == 0) {
            this.voice(SoundEvents.BLAZE_BURN, 0.5F);
         }
         double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a), mx = this.x() + fx * 14, mz = this.z() + fz * 14;
         for (ServerPlayer player : this.prey()) {
            double dx = this.stage.x(player.getX()) - mx, dz = this.stage.z(player.getZ()) - Floor15Hall.M - mz, far = Math.hypot(dx, dz);
            if (far > reach * Math.min(1, (t - 38) / 6.0) || player.getY() - this.getY() > 6 || dx * fx + dz * fz < far * Math.cos(Math.toRadians(22))) {
               continue;
            }
            int drum = this.shelter(mx, mz, player);
            Floor15Fight fight = this.fight();
            if (drum >= 0) {
               if (fight != null) {
                  fight.heat(drum);
               }
            } else if (this.struck.add(player.getUUID()) && this.burnt(player, 1.5F)) {
               Wounds.add(player, Wounds.Kind.BURN, this, 1);
            }
         }
         if (t % 5 == 0) {
            // the ground it has gone over burns
            double b = a + Math.toRadians((this.random.nextFloat() - 0.5F) * 38), r = reach * (0.3 + 0.62 * this.random.nextDouble());
            double ex = mx - Math.sin(b) * r, ez = mz + Math.cos(b) * r;
            if (Floor15Hall.area((int)Math.round(ex), 0, (int)Math.round(ez) + Floor15Hall.M) == 1) {
               this.embers.add(new double[] {ex, ez, 80});
               this.stage.prop("ember", ex, 0, ez + Floor15Hall.M, this.random.nextInt(360), 0).passing(80);
            }
         }
      }
      if (t >= 96) {
         this.done(20);
      }
   }

   private void burning(ServerLevel level) {
      if (this.embers.isEmpty()) {
         return;
      }
      this.embers.removeIf(e -> --e[2] <= 0);
      if (this.tickCount % 12 == 0 && this.act() != MOMENT) {
         for (ServerPlayer player : this.prey()) {
            double x = this.stage.x(player.getX()), z = this.stage.z(player.getZ()) - Floor15Hall.M;
            for (double[] e : this.embers) {
               if (Math.hypot(e[0] - x, e[1] - z) < 1.8 && player.getY() - this.stage.middle.getY() < 1.4) {
                  this.burnt(player, 0.15F);
                  break;
               }
            }
         }
      }
      if (this.tickCount % 4 == 0) {
         for (double[] e : this.embers) {
            Vec3 at = this.stage.world(e[0], 0.4, e[1] + Floor15Hall.M);
            level.sendParticles(new DustParticleOptions(new Vector3f(0.66F, 0.35F, 1.0F), 1.4F), at.x, at.y, at.z, 1, 0.8, 0.3, 0.8, 0);
         }
      }
   }

   // ---------------------------------------------------------------- up, and down on them

   private void stoop(ServerLevel level, int t, ServerPlayer near) {
      if (t == 1) {
         this.fromX = this.goalX = this.x();
         this.fromZ = this.goalZ = this.z();
         this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.4F);
      }
      if (t == 14 || t > 14 && t < 80 && (t - 14) % 17 == 0) {
         this.voice(SoundEvents.ENDER_DRAGON_FLAP, 0.6F);
      }
      if (t == 16) {
         this.dust(level, 6);
      }
      if (t >= 14 && t < 64 && near != null) {
         // over a hunter, a little slower than one who runs
         double tx = this.stage.x(near.getX()), tz = this.stage.z(near.getZ()) - Floor15Hall.M, dx = tx - this.goalX, dz = tz - this.goalZ, far = Math.hypot(dx, dz), speed = t < 24 ? 0.8 : t < 40 ? 0.6 : 0.24;
         if (far > 0.1) {
            double by = Math.min(speed, far) / far;
            this.goalX += dx * by;
            this.goalZ += dz * by;
         }
         double[] to = this.allowed(this.goalX, Math.max(-24, this.goalZ), this.getYRot());
         this.goalX = to[0];
         this.goalZ = to[1];
         this.turnTo(tx, tz, 1.2F);
      }
      if (t == 64) {
         this.voice(SoundEvents.PHANTOM_SWOOP, 0.4F);
         if (this.flag(MANY)) {
            // another shadow, without a head
            for (ServerPlayer player : this.prey()) {
               if (player != near) {
                  this.stage.prop("shade", this.stage.x(player.getX()), 0, this.stage.z(player.getZ()), this.getYRot(), 1).passing(24);
                  break;
               }
            }
         }
      }
      if (t >= 14) {
         float up = Floor15Rig.ramp(t, 14, 34) * (1 - Floor15Rig.ramp(t, 74, 88));
         this.put(this.goalX, 27 * up, this.goalZ);
      }
      if (t == 88) {
         this.put(this.goalX, 0, this.goalZ);
         Fight.burst(this, this.getX(), this.stage.middle.getY(), this.getZ(), STOOP_RING, this.power(1.6F), Fight.blocks(this));
         this.voice(SoundEvents.GENERIC_EXPLODE.value(), 0.5F);
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.4F, 0.5F);
         this.dust(level, 8);
      }
      if (t >= 88 && t < 134) {
         this.ease();
      }
      if (t >= 152) {
         this.done(24);
      }
   }

   /** Whoever is under her as she lies is pushed out sideways, never up. */
   private void ease() {
      double a = Math.toRadians(this.getYRot()), fx = -Math.sin(a), fz = Math.cos(a);
      for (ServerPlayer player : this.prey()) {
         double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz, aside = dx * fz - dz * fx;
         if (Math.abs(along) < 7.5 && Math.abs(aside) < 3.2 && player.getY() - this.getY() < 5) {
            double side = aside < 0 ? -1 : 1;
            player.setDeltaMovement(fz * side * 0.42, 0, -fx * side * 0.42);
            player.hurtMarked = true;
         }
      }
   }

   private void dust(ServerLevel level, double wide) {
      for (int i = 0; i < 40; i++) {
         double a = Math.PI * 2 * i / 40;
         level.sendParticles(ParticleTypes.CLOUD, this.getX() + Math.cos(a) * wide * 0.4, this.stage.middle.getY() + 0.3, this.getZ() + Math.sin(a) * wide * 0.4, 0, Math.cos(a), 0.06, Math.sin(a), 0.7);
      }
   }

   // ---------------------------------------------------------------- her chains

   private void heave(ServerLevel level, int t) {
      int chain = this.heaves - 1;
      Floor15Fight fight = this.fight();
      double bx = Floor15Hall.BOLLARDS[chain][0], bz = Floor15Hall.BOLLARDS[chain][1] - Floor15Hall.M;
      if (t < 14) {
         // away from the bollard that will let go
         this.turnTo(2 * this.x() - bx, 2 * this.z() - bz, 9.0F);
      }
      if (t == 14 || t == 34 || t == 54) {
         float pitch = t == 14 ? 0.5F : t == 34 ? 0.8F : 1.2F;
         this.sound(SoundEvents.CHAIN_PLACE, 3.0F, pitch);
         this.stage.sound(SoundEvents.CHAIN_HIT, bx, 2, bz + Floor15Hall.M, 3.0F, pitch);
         this.voice(SoundEvents.RAVAGER_ATTACK, 0.4F);
         Vec3 b = this.stage.world(bx, 1.6, bz + Floor15Hall.M);
         level.sendParticles(ParticleTypes.CLOUD, b.x, b.y, b.z, 14, 1.4, 1.2, 1.4, 0.03);
      }
      if (t == 58) {
         if (fight != null && fight.breaks(chain)) {
            this.fury = 160;
            this.flag(FURY, true);
         }
         this.form(chain + 2);
         this.stage.sound(SoundEvents.ANVIL_LAND, bx * 0.6, 2, bz * 0.6 + Floor15Hall.M, 3.0F, 0.5F);
         this.stage.sound(SoundEvents.CHAIN_BREAK, bx * 0.6, 2, bz * 0.6 + Floor15Hall.M, 3.0F, 0.5F);
         double dx = this.x() - bx, dz = this.z() - bz, l = Math.hypot(dx, dz);
         for (ServerPlayer player : this.prey()) {
            double px = this.stage.x(player.getX()) - bx, pz = this.stage.z(player.getZ()) - Floor15Hall.M - bz, along = (px * dx + pz * dz) / l, aside = Math.abs(px * dz - pz * dx) / l;
            if (along > 0 && along < l - 2 && aside < 1.8 && player.getY() - this.stage.middle.getY() < 4 && this.burnt(player, 1.0F)) {
               // aside, off the line it whips along
               double way = px * dz - pz * dx < 0 ? -1 : 1;
               Fight.throwBack(player, player.getX() - way * dz / l, player.getZ() + way * dx / l, 4.0, 0.4);
            }
         }
      }
      if (t >= 78) {
         this.done(22);
      }
   }

   // ---------------------------------------------------------------- the moment

   private void moment(ServerLevel level, int t, ServerPlayer near) {
      Floor15Fight fight = this.fight();
      if (t == 1) {
         this.embers.clear();
         this.fury = 0;
         this.flag(FURY, false);
         if (fight != null) {
            fight.momentBegins();
         }
      }
      if (t < 34) {
         this.yaw(180, 6);
         if (t % 5 == 0) {
            this.sound(SoundEvents.CHAIN_PLACE, 3.0F, 0.6F + t * 0.03F);
         }
      }
      if (t == 34) {
         this.voice(SoundEvents.HORSE_BREATHE, 0.4F);
      }
      if (t == 55) {
         this.form(5);
         if (fight != null) {
            fight.breaks(3);
         }
         this.voice(SoundEvents.PHANTOM_BITE, 0.4F);
         this.sound(SoundEvents.CHAIN_BREAK, 3.0F, 0.8F);
         this.sound(SoundEvents.GLASS_BREAK, 2.6F, 0.6F);
         Vec3 at = this.ahead(-6);
         Fx.shards(level, at.x, at.y + 2, at.z, 60, 1.6, 0.8, 0xA764FF);
      }
      if (t == 64) {
         this.voice(SoundEvents.BREEZE_INHALE, 0.3F);
         this.voice(SoundEvents.WARDEN_SONIC_CHARGE, 0.5F);
      }
      if (t == 84) {
         this.fromX = this.x();
         this.fromZ = this.z();
         this.fromYaw = this.getYRot();
         this.voice(SoundEvents.ENDER_DRAGON_FLAP, 0.4F);
         this.dust(level, 10);
      }
      if (t == 98) {
         this.voice(SoundEvents.ENDER_DRAGON_FLAP, 0.4F);
      }
      if (t >= 84 && t <= 112) {
         double u = (t - 84) / 28.0, over = Floor15Rig.ramp(t, 84, 108);
         this.put(this.fromX * (1 - over), 38 * Math.pow(u, 1.5), this.fromZ * (1 - over));
      }
      if (t == 112 && fight != null) {
         this.voice(SoundEvents.DECORATED_POT_SHATTER, 0.5F);
         this.voice(SoundEvents.GENERIC_EXPLODE.value(), 0.5F);
         fight.skyBreaks();
      }
      if (t > 112 && t <= 140) {
         double u = (t - 112) / 28.0;
         this.put(0, 38 * (1 - u * u), -28 * Floor15Rig.ramp(t, 112, 140));
         this.yaw(-90, 7);
      }
      if (t == 140) {
         this.put(0, 0, -28);
         this.voice(SoundEvents.GENERIC_EXPLODE.value(), 0.6F);
         this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 3.0F, 0.4F);
         this.dust(level, 10);
      }
      if (t > 140 && t < 176) {
         this.ease();
      }
      if (t == 164 || t == 172) {
         this.voice(SoundEvents.SNIFFER_IDLE, 0.45F);
         if (t == 172 && fight != null) {
            fight.eggAnswers();
         }
      }
      if (t > 186 && near != null) {
         this.turnTo(this.stage.x(near.getX()), this.stage.z(near.getZ()) - Floor15Hall.M, 3.5F);
      }
      if (t == 200) {
         this.voice(SoundEvents.RAVAGER_ROAR, 0.5F);
         this.voice(SoundEvents.ENDER_DRAGON_GROWL, 0.6F);
      }
      if (t >= 228) {
         this.form(5);
         this.again[STOOP] = 160;
         this.again[FIRE] = 30;
         this.done(16);
      }
   }

   // ---------------------------------------------------------------- the end

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide && this.isDeadOrDying() && this.stage != null) {
         this.act(FALL);
         this.clearFloor();
         this.embers.clear();
         this.fromX = this.x();
         this.fromY = this.stage.y(this.getY());
         this.fromZ = this.z();
         this.fromYaw = this.getYRot();
         this.voice(SoundEvents.BEACON_DEACTIVATE, 0.5F);
         this.voice(SoundEvents.SNIFFER_DEATH, 0.4F);
      }
   }

   @Override
   protected int dying() {
      return Floor15Rig.END;
   }

   /** Where she lies at the end, from the arena's middle, and which way she faces: the glass on her left. */
   static final double LIES = -29.5;
   static final float LIES_YAW = -90;

   @Override
   protected void tickDeath() {
      if (this.level().isClientSide) {
         return;
      }
      if (this.stage == null) {
         this.remove(RemovalReason.KILLED);
         return;
      }
      int t = ++this.fallen;
      if (t < Floor15Rig.CRAWL) {
         this.put(this.fromX, this.fromY * (1 - Floor15Rig.ramp(t, 0, 12)), this.fromZ);
      } else {
         float go = Floor15Rig.ramp(t, Floor15Rig.CRAWL, Floor15Rig.THERE);
         double x = this.fromX * (1 - go), z = this.fromZ + (LIES - this.fromZ) * go;
         if (t < 92 && Math.hypot(this.fromX, this.fromZ - LIES) > 8) {
            float to = (float)Math.toDegrees(Mth.atan2(LIES - this.fromZ, -this.fromX)) - 90.0F;
            this.yaw(to, 5);
         } else {
            this.yaw(LIES_YAW, 4.5F);
         }
         this.put(x, 0, z);
         if (t < Floor15Rig.THERE && t % 24 == 0) {
            this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.4F);
            this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.4F);
         }
      }
      if (t == 150) {
         this.voice(SoundEvents.HORSE_BREATHE, 0.4F);
      }
      if (t >= this.dying()) {
         this.stage.prop("mother", this.x(), 0, this.z() + Floor15Hall.M, this.getYRot(), 1);
         this.remove(RemovalReason.KILLED);
      }
   }

   // ---------------------------------------------------------------- pictures

   @Override
   public void show(int act) {
      // she is far too large to be shown six blocks from the eye
      Vec3 back = this.ahead(-24);
      int ground = this.home == null ? Mth.floor(this.getY()) : this.home.getY();
      this.setPos(back.x, ground, back.z);
      this.setYRot(this.getYRot() + 32);
      this.yBodyRot = this.yBodyRotO = this.yRotO = this.getYRot();
      this.setYHeadRot(this.getYRot());
      if (act > STILL && act <= STILL + 6) {
         this.form(Math.min(5, act - STILL));
         this.flag(LAST, act == STILL + 6);
         this.heaves = this.broken();
         super.show(REST);
         return;
      }
      this.form(act == CHAINS || act == HEAVE ? 3 : act == FIRE || act == STOOP || act == GALE || act >= MOMENT ? 5 : 2);
      this.heaves = this.broken();
      super.show(act);
   }

   /** Shown without a fight round her: she only plays it through. */
   private void stillLife(int act) {
      if (this.age > 240) {
         this.done(20);
      }
   }
}
