package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The First Patient, floor 20: the king the Citadel was built to keep alive. One: frail, in the bed that was his throne,
 * fed by four tubes that guard him while they hold. Two: a knight of crystal whose armour is chipped away. Three: in the
 * Void, winged and too large to reach but for his heart, which lies open after each great attack.
 *
 * <p>Since 2026-12-27 (owner: "make the final boss ALOT stronger") he rests less, the knight strings blows together until one
 * is parried, the tubes on the island mend him while they stand, and in his last half he strikes twice before his heart is bare.
 */
public final class FirstPatient extends DeepBoss {
   public static final int BED = 1, KNIGHT = 2, RISEN = 3;
   public static final int BURSTS = 10, CROSS = 11, SHELL = 12, HEAVE = 13;
   public static final int CLEAVE = 20, SWEEP = 21, LUNGE = 22, QUAKE = 23, BEDS = 24, TEAR = 25, HURL = 26, GRASP = 27, LEAP = 28;
   public static final int ARISE = 30, VOLLEY = 31, HANDS = 32, CROWN = 33, OPEN = 34, ROCKS = 35, CLAP = 36;
   /** What the client is told: he has one hunter in hand, or two. */
   public static final int ONE = 9, TWO = 10;
   /** Violet unmoors whoever it strikes, pink takes hold, amber is something heavy coming down. */
   private static final int VIOLET = 0xB070FF, PINK = 0xFF80C0, AMBER = 0xFFB060;
   private static final BlockState[] MASONRY = {Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.TUFF_BRICKS.defaultBlockState(), Blocks.AMETHYST_BLOCK.defaultBlockState()};
   /** The island's edge as it stands, and what it has been worn down to at each step. */
   private static final double[] EDGE = {60.0, 28.0, 22.5, 17.5};
   /** How much of his health each form ends at. */
   private static final float FIRST_END = 0.74F, SECOND_END = 0.40F;
   private final List<HallProp> feeds = new ArrayList<>();
   private final Deque<int[]> crumbling = new ArrayDeque<>();
   private int last, step, warn;
   private double ring;
   private boolean dark;
   private Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
   private final List<Grip> grips = new ArrayList<>();
   private final Map<UUID, Long> freed = new HashMap<>();
   private final List<Vec3> spots = new ArrayList<>();
   /** Hunters this grab closed on; blows of theirs since; near attacks since the last far one; the side he steps to. */
   private int caught, struggle, nears, side = 1;
   private long graspAt, leapAt;
   /** How much of his usual rest each form takes between attacks; the knight's sinks to the second as he is worn down. */
   private static final float REST_BED = 0.7F, REST_KNIGHT = 0.8F, REST_KNIGHT_LAST = 0.5F, REST_RISEN = 0.6F;
   /** The share of his health one tube on the island gives back each second. */
   private static final float FED = 0.0005F;
   /** Blows the knight may still string onto this one; whether a new string may begin; whether the risen king has struck once already. */
   private int more;
   private boolean fresh = true, once, mending;

   /** A hunter in one of his hands. Two at once are more than {@link Holds} knows. */
   private static final class Grip {
      final ServerPlayer who;
      final Vec3 spot;

      Grip(ServerPlayer who, Vec3 spot) {
         this.who = who;
         this.spot = spot;
      }
   }

   public FirstPatient(EntityType<? extends FirstPatient> type, Level level) {
      super(type, level, BossEvent.BossBarColor.PURPLE);
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return switch (this.form()) {
         case RISEN -> EntityDimensions.fixed(6.0F, 6.0F).withEyeHeight(3.0F);
         case KNIGHT -> EntityDimensions.fixed(2.0F, 5.0F).withEyeHeight(4.3F);
         default -> EntityDimensions.fixed(3.0F, 4.6F).withEyeHeight(3.6F);
      };
   }

   /** A place beside him: to his model's right, up, and before him. */
   private Vec3 by(double side, double up, double front) {
      double a = Math.toRadians(this.getYRot());
      return new Vec3(this.getX() + Math.cos(a) * side - Math.sin(a) * front, this.getY() + up, this.getZ() + Math.sin(a) * side + Math.cos(a) * front);
   }

   private Vec3 at(double x, double y, double z) {
      return new Vec3(this.home.getX() + 0.5 + x, this.home.getY() + y, this.home.getZ() + 0.5 + z);
   }

   /** Whether he is fought where he belongs, and not where someone summoned him. */
   private boolean inHall() {
      return Pocket.is(this.level()) && this.home.getY() == Halls.Y && Halls.of(Pocket.floorAt((ServerLevel)this.level(), this.home.getX())) == Halls.CATHEDRAL;
   }

   @Override
   protected float floorHealth() {
      return this.form() == BED ? this.getMaxHealth() * FIRST_END : this.form() == KNIGHT ? this.getMaxHealth() * SECOND_END : 0.0F;
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act != SHELL && act != TEAR && act != ARISE && this.form() == KNIGHT || this.form() == BED && act != SLEEP && act != WAKE && act != SHELL;
   }

   @Override
   protected boolean kicks() {
      int act = this.act();
      return super.kicks() && act != SHELL && act != TEAR && act != ARISE && act != LEAP;
   }

   /** How far through this form he is: 1 at its start, 0 at its end. */
   private float left() {
      float top = this.form() == BED ? 1.0F : this.form() == KNIGHT ? FIRST_END : SECOND_END, end = this.form() == BED ? FIRST_END : this.form() == KNIGHT ? SECOND_END : 0.0F;
      return Mth.clamp((this.getHealth() / this.getMaxHealth() - end) / (top - end), 0.0F, 1.0F);
   }

   @Override
   protected void done(int gap) {
      float rest = this.form() == BED ? REST_BED : this.form() == RISEN ? REST_RISEN : Mth.lerp(this.left(), REST_KNIGHT_LAST, REST_KNIGHT);
      super.done(Math.round(gap * rest));
   }

   /**
    * The knight's blow is over: another follows at once, with its whole warning, while the string lasts. One follow-up, two in his
    * last half. A parry ends the string, and after a string he rests longer: that is the time to strike.
    */
   private void follow(ServerLevel level, int gap) {
      ServerPlayer target = this.nearest();
      if (this.fresh) {
         this.fresh = false;
         this.more = this.left() < 0.5F ? 2 : this.random.nextFloat() < 0.6F ? 1 : 0;
      }
      if (this.more > 0 && target != null) {
         double d = flat(this.getX(), this.getZ(), target);
         int next = d < 6.0 ? this.act() == SWEEP ? CLEAVE : SWEEP : d < 14.0 && this.act() != LUNGE ? LUNGE : QUAKE;
         this.more--;
         this.last = next;
         this.side = -this.side;
         this.act(next);
         return;
      }
      this.done(this.left() < 0.5F ? gap + 22 : gap + 8);
   }

   /** A great attack of the risen king is over: his heart is bare, but in his last half only after a second one. */
   private void tire() {
      if (!this.once && this.left() < 0.5F) {
         this.once = true;
         this.act(this.pick(new ArrayList<>(List.of(VOLLEY, CROWN, ROCKS))));
         return;
      }
      this.once = false;
      this.act(OPEN);
   }

   /** While tubes stand on the island they mend him, never past where this form began. */
   private void mend(ServerLevel level) {
      float top = this.getMaxHealth() * SECOND_END;
      if (this.feeds.isEmpty() || this.act() == ARISE || !this.isAlive() || this.tickCount % 20 != 0 || this.getHealth() >= top) {
         return;
      }
      if (!this.mending) {
         this.mending = true;
         this.say("boss.solo_leveling.patient.mending");
      }
      this.setHealth(Math.min(top, this.getHealth() + this.getMaxHealth() * FED * this.feeds.size()));
      for (HallProp tube : this.feeds) {
         Fx.motes(level, tube.getX(), tube.getY() + 1.5, tube.getZ(), 10, 0.5, 0.05, PINK);
      }
      Fx.motes(level, this.getX(), this.getY() + 3.0, this.getZ(), 12, 1.6, 0.04, PINK);
   }

   /** In his last half lances also fall where the hunters stand while he does something else, marked as always. */
   private void lances(ServerLevel level, int t, int until) {
      if (this.left() >= 0.5F || t < 30 || t > until || t % 40 != 30) {
         return;
      }
      double y = this.home.getY();
      for (ServerPlayer player : this.hunters(120.0)) {
         double x = player.getX(), z = player.getZ();
         this.violet(level, x, y, z, 1.8, 28, 0.6F, 0xD0A8FF, () -> {
            HallProp.passing(level, HallProp.SPIKE, x, y, z, 4, 26);
            level.playSound(null, x, y, z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.5F, 0.8F);
         });
      }
   }

   /** Turned aside, a lunge is over: it does not strike again on the next step. And no blow follows one that was parried. */
   @Override
   protected void parried(ServerPlayer player) {
      this.more = 0;
      this.fresh = false;
      if (this.act() == LUNGE && this.age < 27) {
         this.age = 27;
      }
   }

   @Override
   protected void spent(ServerLevel level) {
      this.clearFloor();
      if (this.form() == BED) {
         this.act(SHELL);
         this.say("boss.solo_leveling.patient.shell");
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 4.0F, 0.5F);
      } else {
         this.act(TEAR);
         this.say("boss.solo_leveling.patient.tear");
         this.sound(SoundEvents.WARDEN_ROAR, 5.0F, 0.5F);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.act() == SHELL || this.act() == TEAR || this.act() == ARISE) {
         return super.hurt(source, source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) ? amount : 0.0F);
      }
      if (!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (this.form() == BED) {
            // every tube that still holds feeds him back a fifth of the blow
            amount *= 1.0F - 0.2F * this.feeds.size();
         } else if (this.form() == KNIGHT) {
            for (int i = 0; i < 4; i++) {
               amount *= this.flag(i) ? 1.08F : 1.0F;
            }
         } else {
            amount *= this.act() == OPEN ? 1.0F + 0.12F * (4 - this.feeds.size()) : 0.2F;
         }
      }
      boolean hurt = super.hurt(source, amount);
      if (hurt && !this.grips.isEmpty() && source.getEntity() instanceof ServerPlayer hunter && (this.grips.stream().noneMatch(grip -> grip.who == hunter) || ++this.struggle >= 4)) {
         // a friend's blow opens his hands; so do four of those he holds
         this.letGo();
      }
      if (hurt && this.form() == KNIGHT && this.level() instanceof ServerLevel level) {
         // a plate goes at every fifth of the way
         float way = (this.getMaxHealth() * FIRST_END - this.getHealth()) / (this.getMaxHealth() * (FIRST_END - SECOND_END));
         for (int i = 0; i < 4; i++) {
            if (!this.flag(i) && way > 0.2F * (i + 1)) {
               this.flag(i, true);
               Fx.shards(level, this.getX(), this.getY() + 3.4, this.getZ(), 70, 0.7, 0.6, VIOLET);
               this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 4.0F, 0.5F);
               this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.5F);
            }
         }
      }
      return hurt;
   }

   private void feed(ServerLevel level, int kind, double x, double y, double z, int index) {
      Vec3 p = this.at(x, y, z);
      this.feeds.add(HallProp.place(level, kind, p.x, p.y, p.z, index));
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void always(ServerLevel level) {
      if (this.act() != GRASP && this.act() != CLAP) {
         this.letGo();
      }
      if (this.act() == SLEEP) {
         if (this.age == 1 && this.inHall()) {
            Vec3 bed = this.at(0, 14, -49);
            this.moveTo(bed.x, bed.y, bed.z, 0.0F, 0.0F);
         }
         if (this.age == 2) {
            double y = this.getY() - this.home.getY(), z = this.getZ() - this.home.getZ() - 0.5;
            this.feed(level, HallProp.FEED, -6, y, z + 1, 0);
            this.feed(level, HallProp.FEED, 6, y, z + 1, 1);
            this.feed(level, HallProp.FEED, -9, y, z - 4, 2);
            this.feed(level, HallProp.FEED, 9, y, z - 4, 3);
         }
         ServerPlayer near = this.nearest();
         if (this.age > 10 && near != null && near.distanceToSqr(this) < 52.0 * 52.0) {
            this.act(WAKE);
            this.say("boss.solo_leveling.patient.wake");
            this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 5.0F, 0.4F);
         }
         return;
      }
      if (this.form() == KNIGHT && this.tickCount % 20 == 0 && this.inHall()) {
         // the island must be there when he tears free
         Floors.hold(level, Halls.middle(level, Halls.VOID));
      }
      int fed = this.feeds.size();
      this.feeds.removeIf(HallProp::isRemoved);
      if (this.feeds.size() < fed && this.form() != KNIGHT) {
         this.say(this.feeds.isEmpty() ? "boss.solo_leveling.patient.unfed" : "boss.solo_leveling.patient.cut");
         this.sound(SoundEvents.WARDEN_HURT, 3.0F, 0.5F);
      }
      if (this.form() != RISEN) {
         this.setNoGravity(this.form() == BED);
         if (this.form() == BED) {
            this.setDeltaMovement(Vec3.ZERO);
         }
         return;
      }
      this.setNoGravity(true);
      this.setDeltaMovement(Vec3.ZERO);
      if (this.feeds.isEmpty() && !this.dark && this.act() != ARISE) {
         // the last tube is cut: the Citadel overhead goes dark
         this.dark = true;
         this.flag(8, true);
         HallProp hall = HallProp.near(level, HallProp.VOID, this.home, 6.0);
         if (hall != null) {
            hall.state(hall.state() | 1);
         }
         this.say("boss.solo_leveling.patient.dark");
         level.playSound(null, this.home, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 8.0F, 0.4F);
      }
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         // off the edge is no death: he lets go of nobody
         if (player.isAlive() && player.getY() < this.home.getY() - 14 && player.getY() > this.home.getY() - 90 && Math.hypot(player.getX() - this.home.getX(), player.getZ() - this.home.getZ()) < 120) {
            Vec3 back = this.at(0, 0.2, 5);
            player.teleportTo(level, back.x, back.y, back.z, player.getYRot(), player.getXRot());
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0.0F;
            if (!player.isSpectator() && !player.isCreative()) {
               this.burnt(player, 0.6F);
            }
         }
      }
      this.mend(level);
      this.edge(level);
   }

   /** The island wears away in three steps, each shown first. */
   private void edge(ServerLevel level) {
      if (!this.inHall()) {
         return;
      }
      float share = this.getHealth() / (this.getMaxHealth() * SECOND_END);
      if (this.warn == 0 && this.step < 3 && share < 0.78F - 0.25F * this.step && this.act() != ARISE) {
         this.warn = 90;
         this.say("boss.solo_leveling.patient.edge");
         level.playSound(null, this.home, SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 6.0F, 0.4F);
      }
      if (this.warn > 0) {
         double r = EDGE[this.step + 1];
         if (this.warn % 4 == 0) {
            circle(level, this.home.getX() + 0.5, this.home.getY() + 0.2, this.home.getZ() + 0.5, r, 0xFF4060, (int)(r * 4));
         }
         if (--this.warn == 0) {
            this.step++;
            List<int[]> out = new ArrayList<>();
            for (int x = -46; x <= 46; x++) {
               for (int z = -46; z <= 46; z++) {
                  double d = Math.hypot(x, z);
                  if (d > r && d <= EDGE[this.step - 1]) {
                     out.add(new int[] {x, z, (int)(d * 100)});
                  }
               }
            }
            out.sort((a, b) -> b[2] - a[2]);
            this.crumbling.addAll(out);
            level.playSound(null, this.home, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 6.0F, 0.4F);
         }
      }
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      BlockState air = Blocks.AIR.defaultBlockState();
      for (int i = 0; i < 50 && !this.crumbling.isEmpty(); i++) {
         int[] c = this.crumbling.poll();
         for (int y = -50; y < 44; y++) {
            pos.set(this.home.getX() + c[0], this.home.getY() + y, this.home.getZ() + c[1]);
            BlockState was = level.getBlockState(pos);
            if (!was.isAir()) {
               if (y == -1 && i % 9 == 0) {
                  level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, was), pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.6, 0.4, 0.6, 0.1);
               }
               level.setBlock(pos, air, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
         }
      }
   }

   // ---------------------------------------------------------------- choosing

   private int pick(List<Integer> can) {
      if (can.size() > 1) {
         can.remove(Integer.valueOf(this.last));
      }
      return this.last = can.get(this.random.nextInt(can.size()));
   }

   @Override
   protected void idle(ServerLevel level) {
      ServerPlayer target = this.nearest();
      if (target == null) {
         return;
      }
      if (this.form() == BED) {
         if (this.gap <= 0) {
            this.act(this.pick(new ArrayList<>(List.of(BURSTS, CROSS, HEAVE))));
         }
         return;
      }
      if (this.form() == RISEN) {
         this.hover(0.12);
         if (this.gap <= 0) {
            List<Integer> can = new ArrayList<>(List.of(VOLLEY, HANDS, CROWN, ROCKS));
            if (this.hunters(120.0).stream().anyMatch(this::canSeize)) {
               can.add(CLAP);
            }
            this.act(this.pick(can));
         }
         return;
      }
      if (this.gap <= 0) {
         ServerPlayer near = this.closest();
         List<ServerPlayer> back = this.back(9.0, null);
         if (near != null && !back.isEmpty() && near.distanceTo(this) < 7.5 && this.nears >= 1 && flat(this.getX(), this.getZ(), target) < 9.0) {
            // one keeps him busy while another stands back: every second attack goes to that one
            target = back.get(0);
            this.prey(target);
         }
      }
      this.face(target.getX(), target.getZ(), 10.0F);
      double d = flat(this.getX(), this.getZ(), target);
      if (this.gap <= 0) {
         long now = level.getGameTime();
         List<Integer> can = new ArrayList<>();
         if (d < 6.0) {
            can.add(CLEAVE);
            can.add(SWEEP);
         }
         if (d < 6.5 && now > this.graspAt && this.canSeize(target)) {
            can.add(GRASP);
            if (this.hunters(9.0).size() > 1) {
               can.add(GRASP);
            }
         }
         if (d > 5.0 && d < 16.0) {
            can.add(LUNGE);
         }
         if (d > 4.0) {
            can.add(QUAKE);
         }
         if (d > 8.0 && d < 60.0) {
            can.add(HURL);
         }
         if (d > 9.0 && d < 45.0 && now > this.leapAt && this.room(level, target)) {
            can.add(LEAP);
            can.add(LEAP);
         }
         if (this.inHall() && this.flag(0)) {
            can.add(BEDS);
         }
         if (!can.isEmpty()) {
            this.nears = d < 9.0 ? this.nears + 1 : 0;
            this.side = this.random.nextBoolean() ? 1 : -1;
            this.fresh = true;
            this.more = 0;
            this.act(this.pick(can));
            return;
         }
      }
      if (this.gap > 0 && d < 7.5) {
         this.stalk(level, target, d);
      } else if (d > 3.6) {
         this.getNavigation().moveTo(target, 1.0);
      } else {
         this.getNavigation().stop();
      }
   }

   /** Between blows he goes round whoever he fights, blade to them, and gives a little ground. */
   private void stalk(ServerLevel level, ServerPlayer target, double d) {
      this.getNavigation().stop();
      double x = (target.getX() - this.getX()) / Math.max(d, 0.1), z = (target.getZ() - this.getZ()) / Math.max(d, 0.1), on = d < 4.4 ? -0.1 : d > 6.0 ? 0.07 : 0.0;
      Vec3 step = new Vec3(-z * this.side * 0.13 + x * on, 0.0, x * this.side * 0.13 + z * on), next = this.position().add(step.normalize().scale(1.8));
      if (Math.abs(this.ground(level, next.x, next.z, this.getY()) - this.getY()) > 1.2) {
         this.side = -this.side;
         return;
      }
      this.move(net.minecraft.world.entity.MoverType.SELF, step);
      if (this.horizontalCollision) {
         this.side = -this.side;
      }
   }

   /** Hunters farther off than this, the farthest first, without the one named. */
   private List<ServerPlayer> back(double from, ServerPlayer but) {
      List<ServerPlayer> all = this.hunters(60.0);
      all.removeIf(player -> player == but || flat(this.getX(), this.getZ(), player) < from);
      all.sort((a, b) -> Double.compare(b.distanceToSqr(this), a.distanceToSqr(this)));
      return all;
   }

   /** The hunters in turn, his chosen one first: the n-th of them, beginning again after the last. */
   private ServerPlayer turn(double reach, int n) {
      List<ServerPlayer> all = this.hunters(reach);
      if (all.isEmpty()) {
         return null;
      }
      return all.get((Math.max(0, all.indexOf(this.nearest())) + n) % all.size());
   }

   /** Drifts towards the place he hangs at, outside the island's north rim, a little to the side of whoever he means. */
   private void hover(double speed) {
      ServerPlayer target = this.act() == REST || this.act() == VOLLEY || this.act() == HANDS ? this.nearest() : null;
      double x = target == null ? 0.0 : Mth.clamp((target.getX() - this.home.getX()) * 0.4, -9.0, 9.0);
      this.go(this.at(x, 10.0 + Math.sin(this.tickCount * 0.05) * 0.8, -40), speed);
      this.face(this.home.getX() + 0.5, this.home.getZ() + 0.5, 20.0F);
   }

   private void go(Vec3 to, double speed) {
      Vec3 way = to.subtract(this.position());
      this.setPos(this.position().add(way.scale(speed)));
   }

   /** A violet circle: as {@link #mark}, and whoever it truly hurts is unmoored. */
   private void violet(ServerLevel level, double x, double y, double z, double radius, int ticks, float share, int colour, Runnable then) {
      double wide = radius * WIDER;
      this.markExactly(x, y, z, wide, ticks, 0.0F, colour, () -> {
         then.run();
         Map<ServerPlayer, Float> before = new HashMap<>();
         for (ServerPlayer player : this.hunters(160.0)) {
            if (flat(x, z, player) <= wide + 0.3) {
               before.put(player, player.getHealth() + player.getAbsorptionAmount());
            }
         }
         Fight.burst(this, x, y, z, wide, this.power(share), Fight.blocks(this));
         before.forEach((player, had) -> {
            if (player.isAlive() && player.getHealth() + player.getAbsorptionAmount() < had) {
               Wounds.add(player, Wounds.Kind.UNMOORED, this, 1);
            }
         });
      });
   }

   private void spike(ServerLevel level, double x, double y, double z, double radius, int ticks, float share) {
      this.violet(level, x, y, z, radius, ticks, share, VIOLET, () -> {
         HallProp.passing(level, HallProp.SPIKE, x, y, z, this.random.nextInt(4), 34);
         level.playSound(null, x, y, z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
      });
   }

   /** Throws a piece of the room at where a hunter stands now, and shows where it comes down. A great one grows crystal there. */
   private void heave(ServerLevel level, Vec3 out, ServerPlayer at, int kind, float size, float share, double radius, boolean grows) {
      Vec3 there = new Vec3(at.getX(), this.ground(level, at.getX(), at.getZ(), at.getY()), at.getZ());
      // as long as Fight.hurl lets it fly
      int ticks = (int)Math.ceil(Math.max(6.0, there.subtract(out).horizontalDistance() / 1.1));
      this.markExactly(there.x, there.y, there.z, radius, ticks, 0.0F, AMBER, null);
      BlockState what = MASONRY[Math.floorMod(kind, MASONRY.length)];
      Hurled thing = Fight.hurl(this, out, there, what, size, this.power(share), radius, Wounds.Kind.DENT);
      if (grows) {
         thing.landed = spot -> {
            if (this.isAlive() && !this.isRemoved()) {
               this.spike(level, spot.x, this.ground(level, spot.x, spot.z, spot.y), spot.z, 1.8, 18, 0.5F);
            }
         };
      }
      level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, what), out.x, out.y, out.z, 24, 0.6, 0.6, 0.6, 0.1);
      level.playSound(null, out.x, out.y, out.z, SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 3.0F, 0.5F);
   }

   // ---------------------------------------------------------------- his hands

   private boolean canSeize(ServerPlayer player) {
      return Holds.can(player) && this.freed.getOrDefault(player.getUUID(), 0L) <= this.level().getGameTime();
   }

   private void letGo() {
      for (Grip grip : this.grips) {
         this.freed.put(grip.who.getUUID(), this.level().getGameTime() + 120L);
      }
      this.grips.clear();
      if (this.flag(ONE) || this.flag(TWO)) {
         this.flag(ONE, false);
         this.flag(TWO, false);
      }
   }

   /** Strikes at whoever stands in this circle, and takes hold of the first {@code hands} it lands on; the rest are thrown out. */
   private void seize(Vec3 at, double radius, int hands, float share) {
      List<ServerPlayer> in = this.hunters(160.0);
      in.removeIf(player -> flat(at.x, at.z, player) > radius + 0.3 || Math.abs(player.getY() - at.y) > 3.0 || this.grips.stream().anyMatch(grip -> grip.who == player));
      in.sort((a, b) -> Double.compare(flat(at.x, at.z, a), flat(at.x, at.z, b)));
      for (ServerPlayer player : in) {
         boolean can = this.canSeize(player);
         if (!Fight.hurt(player, this.damageSources().mobAttack(this), this.power(share)) || !player.isAlive()) {
            continue;
         }
         if (can && hands > 0) {
            hands--;
            this.grips.add(new Grip(player, at));
         } else {
            Fight.throwBack(player, at.x, at.z, Fight.blocks(this) * 0.7, 0.36);
         }
      }
   }

   private void inHand() {
      this.caught = this.grips.size();
      this.struggle = 0;
      this.flag(ONE, this.caught == 1);
      this.flag(TWO, this.caught > 1);
   }

   /** Draws a held hunter to a place. False, and they are free, once they are gone or were taken out of his hand. */
   private boolean pull(Grip grip, Vec3 to, double pace) {
      ServerPlayer player = grip.who;
      Vec3 way = to.subtract(player.position());
      if (!Fight.fair(player) || player.hasDisconnected() || player.level() != this.level() || way.lengthSqr() > 9.0 * 9.0) {
         this.freed.put(player.getUUID(), this.level().getGameTime() + 120L);
         return false;
      }
      player.setDeltaMovement(way.scale(pace));
      player.hurtMarked = true;
      player.fallDistance = 0.0F;
      return true;
   }

   private void grasp(ServerLevel level, int t) {
      if (t == 4) {
         this.graspAt = level.getGameTime() + 220L;
         this.sound(SoundEvents.WARDEN_AMBIENT, 3.0F, 0.6F);
      }
      ServerPlayer target = this.nearest();
      if (t > 3 && t < 10 && target != null && flat(this.getX(), this.getZ(), target) > 3.0) {
         Vec3 on = this.ahead(0.38);
         this.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(on.x - this.getX(), 0.0, on.z - this.getZ()));
      }
      Vec3 at = this.ahead(2.8);
      if (t >= 4 && t < 22 && t % 3 == 1) {
         circle(level, at.x, at.y + 0.15, at.z, 3.5, PINK, 28);
      }
      if (t == 22) {
         this.sound(SoundEvents.RAVAGER_ATTACK, 3.0F, 0.6F);
         this.caught = 0;
         this.seize(at, 3.5, 2, 0.5F);
         this.inHand();
      }
      if (t > 22 && t < 46 && this.caught > 0) {
         int n = this.grips.size();
         double shut = Mth.clamp((t - 40) / 5.0, 0.0, 1.0);
         for (int i = n - 1; i >= 0; i--) {
            double out = this.caught == 1 ? 0.9 : (i == 0 ? 1 : -1) * (2.5 - 2.1 * shut);
            if (!this.pull(this.grips.get(i), this.by(out, this.caught == 1 ? 2.7 : 2.3, this.caught == 1 ? 2.2 : 1.7 + 0.6 * shut), 0.5)) {
               this.grips.remove(i);
            }
         }
         if (this.grips.size() < this.caught) {
            // torn open: he reels, and drops whoever is left
            this.letGo();
            this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 3.0F, 0.6F);
            this.gap = 18;
            this.act(REEL);
            return;
         }
         if (this.caught == 1) {
            ServerPlayer held = this.grips.get(0).who;
            this.hunters(18.0).stream().filter(player -> player != held).max((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this))).ifPresent(other -> this.face(other.getX(), other.getZ(), 9.0F));
         }
      }
      if (t == 46 && !this.grips.isEmpty()) {
         List<Grip> had = List.copyOf(this.grips);
         this.letGo();
         Vec3 mid = this.by(0.0, 2.8, 2.3);
         if (had.size() > 1) {
            // the two of them, together
            for (int i = 0; i < 2; i++) {
               ServerPlayer player = had.get(i).who;
               this.burnt(player, 1.4F);
               Vec3 from = this.by(i == 0 ? -3.0 : 3.0, 0.0, 1.4);
               Fight.throwBack(player, from.x, from.z, Fight.blocks(this), 0.4);
            }
            Fx.ring(level, mid.x, mid.y, mid.z, PINK);
            Fx.shards(level, mid.x, mid.y, mid.z, 60, 0.7, 0.6, PINK);
            this.sound(SoundEvents.ANVIL_LAND, 2.5F, 0.6F);
         } else {
            ServerPlayer held = had.get(0).who;
            boolean other = this.hunters(18.0).stream().anyMatch(player -> player != held && this.off(player) < 60.0F && this.hasLineOfSight(player));
            this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3.0F, 0.5F);
            if (other) {
               Holds.toss(this, held, 14.0, this.power(1.0F));
            } else {
               // nobody to throw them at: into the floor
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
               this.burnt(held, 1.2F);
               Fight.throwBack(held, this.getX(), this.getZ(), Fight.blocks(this), 0.3);
               Fx.shards(level, mid.x, this.getY() + 0.4, mid.z, 40, 0.9, 0.5, PINK);
            }
         }
      }
      if (t >= 64) {
         this.done(18);
      }
   }

   /** Two hands out of the island close on two hunters, wherever they stand, and bring them together. */
   private void clap(ServerLevel level, int t) {
      double y = this.home.getY();
      if (t == 2) {
         this.caught = 0;
         this.spots.clear();
         this.sound(SoundEvents.WARDEN_LISTENING_ANGRY, 6.0F, 0.5F);
      }
      if (t == 10) {
         ServerPlayer first = this.turn(120.0, 0);
         if (first == null) {
            this.done(10);
            return;
         }
         this.spots.add(new Vec3(first.getX(), y, first.getZ()));
         this.hunters(120.0).stream().filter(player -> player != first && player.distanceToSqr(first) < 36.0 * 36.0).min((a, b) -> Double.compare(a.distanceToSqr(first), b.distanceToSqr(first)))
            .ifPresent(player -> this.spots.add(new Vec3(player.getX(), y, player.getZ())));
         for (Vec3 spot : this.spots) {
            HallProp.passing(level, HallProp.HAND, spot.x, y, spot.z, 26, 60);
            this.markExactly(spot.x, y, spot.z, 2.0 * WIDER, 26, 0.0F, PINK, null);
            level.playSound(null, spot.x, y, spot.z, SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 3.0F, 0.6F);
         }
      }
      if (t == 36) {
         this.sound(SoundEvents.RAVAGER_ATTACK, 5.0F, 0.5F);
         for (Vec3 spot : this.spots) {
            this.seize(spot, 2.0 * WIDER, 1, 0.5F);
         }
         this.inHand();
         if (this.caught > 1) {
            this.to = this.grips.get(0).spot.add(this.grips.get(1).spot).scale(0.5);
         } else if (this.caught == 1) {
            // one alone is thrown down on another hunter, or back towards the middle
            Vec3 spot = this.grips.get(0).spot, in = this.at(0, 0, 0).subtract(spot).multiply(1, 0, 1);
            ServerPlayer held = this.grips.get(0).who;
            this.to = this.hunters(120.0).stream().filter(player -> player != held && flat(spot.x, spot.z, player) < 34.0).min((a, b) -> Double.compare(flat(spot.x, spot.z, a), flat(spot.x, spot.z, b)))
               .map(player -> new Vec3(player.getX(), y, player.getZ())).orElse(spot.add(in.lengthSqr() < 1.0 ? new Vec3(0.0, 0.0, 9.0) : in.normalize().scale(9.0)));
         }
      }
      if (this.caught > 0 && t > 36 && t < 68) {
         if (t % 3 == 0) {
            circle(level, this.to.x, y + 0.2, this.to.z, 3.5, AMBER, 28);
         }
         double way = Mth.clamp((t - 54) / 11.0, 0.0, 1.0);
         for (int i = this.grips.size() - 1; i >= 0; i--) {
            Grip grip = this.grips.get(i);
            Vec3 at = grip.spot.lerp(this.to, way).add(0.0, 1.4 + (this.caught > 1 ? 1.4 * way : 5.0 * way * (1.0 - way) - 1.0 * way), 0.0);
            Fx.motes(level, grip.who.getX(), grip.who.getY() + 1.0, grip.who.getZ(), 3, 0.3, 0.02, PINK);
            if (!this.pull(grip, at, 0.7)) {
               this.grips.remove(i);
            }
         }
         if (t == 54) {
            this.sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 5.0F, 0.5F);
         }
         if (this.grips.size() < this.caught) {
            // broken: the strain bares his heart at once
            this.letGo();
            this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 5.0F, 0.5F);
            this.act(OPEN);
            return;
         }
      }
      if (t == 68 && !this.grips.isEmpty()) {
         List<Grip> had = List.copyOf(this.grips);
         this.letGo();
         if (had.size() > 1) {
            for (Grip grip : had) {
               this.burnt(grip.who, 1.4F);
               // back the way each came
               Vec3 from = this.to.scale(2.0).subtract(grip.spot);
               Fight.throwBack(grip.who, from.x, from.z, Fight.blocks(this), 0.4);
            }
         }
         Fight.burst(this, this.to.x, y, this.to.z, 3.5, this.power(had.size() > 1 ? 0.9F : 1.2F), Fight.blocks(this));
         Fx.ring(level, this.to.x, y + 1.6, this.to.z, PINK);
         Fx.shards(level, this.to.x, y + 1.6, this.to.z, 80, 1.0, 0.7, PINK);
         level.playSound(null, this.to.x, y, this.to.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 4.0F, 0.5F);
      }
      if (t >= (this.caught > 0 ? 92 : 80)) {
         this.tire();
      }
   }

   // ---------------------------------------------------------------- the leap

   /** Whether he can come down beside this hunter; if so, {@link #to} is the place. */
   private boolean room(ServerLevel level, ServerPlayer target) {
      Vec3 way = target.position().subtract(this.position()).multiply(1, 0, 1), at = target.position().subtract(way.normalize().scale(1.6));
      at = new Vec3(at.x, this.ground(level, at.x, at.z, target.getY()), at.z);
      if (Math.abs(at.y - this.getY()) > 14.0 || !level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(at.x, at.y + 0.1, at.z))) {
         return false;
      }
      this.to = at;
      return true;
   }

   private void leap(ServerLevel level, int t) {
      final int off = 16, down = 36;
      ServerPlayer target = this.nearest();
      if (t == 2) {
         this.leapAt = level.getGameTime() + 260L;
         this.sound(SoundEvents.WARDEN_ANGRY, 4.0F, 0.6F);
      }
      if (t < 12 && target != null) {
         this.room(level, target);
      }
      if (t >= 4 && t < down && t % 3 == 0) {
         circle(level, this.to.x, this.to.y + 0.15, this.to.z, 4.4, AMBER, 34);
      }
      if (t == off) {
         this.from = this.position();
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 4.0F, 0.5F);
         Fx.shards(level, this.getX(), this.getY() + 0.4, this.getZ(), 40, 1.0, 0.5, VIOLET);
      }
      if (t >= off && t < down) {
         double k = (t - off + 1) / (double)(down - off), high = 4.0 + this.from.distanceTo(this.to) * 0.16;
         Vec3 next = this.from.lerp(this.to, k).add(0.0, 4.0 * high * k * (1.0 - k), 0.0);
         this.setDeltaMovement(Vec3.ZERO);
         this.move(net.minecraft.world.entity.MoverType.SELF, next.subtract(this.position()));
         this.fallDistance = 0.0F;
         Fx.motes(level, this.getX(), this.getY() + 1.0, this.getZ(), 5, 0.7, 0.02, VIOLET);
      }
      if (t == down) {
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.6F);
         this.sound(SoundEvents.ANVIL_LAND, 2.5F, 0.4F);
         if (this.position().distanceTo(this.to) < 4.0) {
            // only where the ring was: caught on something on the way, he lands on nobody
            Fight.burst(this, this.to.x, this.to.y, this.to.z, 4.4, this.power(1.6F), Fight.blocks(this));
            Fx.ring(level, this.to.x, this.to.y + 0.2, this.to.z, AMBER);
            Fx.shards(level, this.to.x, this.to.y + 0.5, this.to.z, 80, 1.8, 0.6, VIOLET);
         }
      }
      if (t >= 58) {
         this.follow(level, 16);
      }
   }

   /** The height of the floor under a point: the stair counts. */
   private double ground(ServerLevel level, double x, double z, double from) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int y = Mth.floor(from) + 2; y > Mth.floor(from) - 18; y--) {
         if (level.getBlockState(pos.set(Mth.floor(x), y, Mth.floor(z))).blocksMotion()) {
            return y + 1.0;
         }
      }
      return from;
   }

   // ---------------------------------------------------------------- what he does

   @Override
   protected void playing(ServerLevel level, int act) {
      int t = this.age;
      ServerPlayer target = this.nearest();
      if (target != null && (act == CLEAVE && t < 20 || act == SWEEP && t < 15 || act == LUNGE && t < 17 || act == QUAKE && t < 18 || act == GRASP && t < 12)) {
         this.face(target.getX(), target.getZ(), 5.0F);
      } else if (target != null && (act == HURL && t < 48 || act == LEAP && t < 12)) {
         this.face(target.getX(), target.getZ(), 14.0F);
      }
      switch (act) {
         case WAKE -> {
            if (t >= 50) {
               this.done(20);
            }
         }
         case BURSTS -> {
            if (t == 6 || t == 24 || t == 42) {
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 4.0F, 0.5F);
               for (ServerPlayer player : this.hunters(110.0)) {
                  this.spike(level, player.getX(), this.ground(level, player.getX(), player.getZ(), player.getY()), player.getZ(), 2.3, 22, 1.0F);
                  for (int i = 0; i < 3; i++) {
                     double a = this.random.nextDouble() * 6.283, r = 4.0 + this.random.nextDouble() * 5.0, x = player.getX() + Math.cos(a) * r, z = player.getZ() + Math.sin(a) * r;
                     this.spike(level, x, this.ground(level, x, z, player.getY()), z, 2.0, 26, 0.6F);
                  }
               }
            }
            if (t >= 70) {
               this.done(26 + 6 * (4 - this.feeds.size()));
            }
         }
         case CROSS -> {
            // a line of crystal runs at each hunter from his bed, and one across their path
            if (t == 8) {
               for (ServerPlayer player : this.hunters(110.0)) {
                  Vec3 way = player.position().subtract(this.position()).multiply(1, 0, 1), dir = way.normalize();
                  double far = way.length() + 8.0;
                  for (double s = 5.0; s < far; s += 3.4) {
                     double x = this.getX() + dir.x * s, z = this.getZ() + dir.z * s;
                     this.spike(level, x, this.ground(level, x, z, Math.max(this.getY(), player.getY())), z, 1.9, 18 + (int)(s * 0.8), 0.8F);
                  }
                  for (int i = -2; i <= 2; i++) {
                     double x = player.getX() - dir.z * i * 3.4, z = player.getZ() + dir.x * i * 3.4;
                     this.spike(level, x, this.ground(level, x, z, player.getY()), z, 1.8, 62, 0.8F);
                  }
               }
            }
            if (t >= 84) {
               this.done(24 + 6 * (4 - this.feeds.size()));
            }
         }
         case HEAVE -> {
            // four pieces of the ward come up beside the bed, and go to the hunters in turn
            if (t == 2 || t == 14) {
               this.sound(SoundEvents.WARDEN_DIG, 5.0F, 0.6F);
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 4.0F, 0.7F);
            }
            for (int i = 0; i < 4; i++) {
               Vec3 piece = this.by((i % 2 == 0 ? -1 : 1) * (i < 2 ? 4.3 : 6.0), i < 2 ? 6.6 : 8.4, i < 2 ? -2.6 : -3.8);
               if (t < 30 + i * 8 && t > 6 && t % 5 == i) {
                  Fx.motes(level, piece.x, piece.y - 1.0, piece.z, 8, 0.7, 0.03, VIOLET);
               }
               ServerPlayer at = t == 30 + i * 8 ? this.turn(95.0, i) : null;
               if (at != null) {
                  this.heave(level, piece, at, i, 1.9F, 0.9F, 2.6, false);
               }
            }
            if (t >= 76) {
               this.done(24 + 6 * (4 - this.feeds.size()));
            }
         }
         case SHELL -> this.shell(level, t);
         case CLEAVE -> {
            if (t == 4) {
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3.0F, 0.6F);
            }
            if (t == 24) {
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
               this.swing(6.6, 80.0F, 1.5F);
               Vec3 at = this.ahead(4.5);
               Fx.ring(level, at.x, at.y + 0.2, at.z, VIOLET);
               Fx.shards(level, at.x, at.y + 0.5, at.z, 40, 0.9, 0.5, VIOLET);
               // the cut runs on through the floor
               for (int i = 0; i < 3; i++) {
                  Vec3 on = this.ahead(8.0 + i * 3.6);
                  this.spike(level, on.x, this.ground(level, on.x, on.z, this.getY()), on.z, 1.7, 14 + i * 4, 0.6F);
               }
            }
            if (t >= 46) {
               this.follow(level, 18);
            }
         }
         case SWEEP -> {
            if (t == 18) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.5F);
               this.swing(6.2, 230.0F, 1.0F);
               for (int i = -3; i <= 3; i++) {
                  double a = Math.toRadians(this.getYRot() + i * 32);
                  Fx.slash(level, this.getX() - Math.sin(a) * 4.8, this.getY() + 1.6, this.getZ() + Math.cos(a) * 4.8, 2, 0.3, 0xD0A0FF);
               }
            }
            if (t >= 36) {
               this.follow(level, 14);
            }
         }
         case LUNGE -> {
            if (t == 20) {
               this.sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 2.0F, 0.6F);
            }
            if (t >= 20 && t < 27) {
               Vec3 to = this.ahead(1.7);
               this.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(to.x - this.getX(), 0.0, to.z - this.getZ()));
               Fx.motes(level, this.getX(), this.getY() + 1.5, this.getZ(), 6, 0.6, 0.02, VIOLET);
               if (this.swing(3.4, 110.0F, 1.1F) > 0) {
                  this.age = 27;
               }
            }
            if (t >= 40) {
               this.follow(level, 16);
            }
         }
         case QUAKE -> {
            if (t == 22) {
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.4F);
               // a line at every hunter, and one to either side of whoever he looks at
               for (int i = -1; i <= 1; i += 2) {
                  double a = Math.toRadians(this.getYRot() + i * 24);
                  this.line(level, -Math.sin(a), Math.cos(a), 7);
               }
               for (ServerPlayer player : this.hunters(45.0)) {
                  Vec3 way = player.position().subtract(this.position()).multiply(1, 0, 1);
                  if (way.lengthSqr() > 0.01) {
                     Vec3 dir = way.normalize();
                     this.line(level, dir.x, dir.z, Math.max(6, (int)Math.ceil(way.length() / 3.0) + 1));
                  }
               }
            }
            if (t >= 48) {
               this.done(18);
            }
         }
         case BEDS -> {
            if (t == 10) {
               this.dropBeds(level);
            }
            if (t >= 56) {
               this.done(16);
            }
         }
         case HURL -> {
            // twice he digs a slab out of the floor: one for whoever he chose, one for the next that stands back
            if (t == 9 || t == 35) {
               this.sound(SoundEvents.WARDEN_DIG, 4.0F, 0.6F);
               Vec3 dug = this.by(1.4, 0.3, 1.6);
               level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, MASONRY[0]), dug.x, dug.y, dug.z, 40, 0.7, 0.2, 0.7, 0.15);
            }
            if (t == 27) {
               List<ServerPlayer> back = this.back(5.0, target);
               if (!back.isEmpty()) {
                  this.prey(back.get(0));
               }
            }
            if ((t == 24 || t == 50) && target != null) {
               this.heave(level, this.by(0.9, 6.0, 1.4), target, t == 24 ? 0 : 1, 1.8F, 1.3F, 3.0, true);
               int n = 0;
               for (ServerPlayer other : this.back(6.0, target)) {
                  if (n++ < 3) {
                     // splinters of it for the others
                     this.heave(level, this.by(0.9, 6.0, 1.4), other, n + 1, 0.9F, 0.6F, 1.8, false);
                  }
               }
            }
            if (t >= 68) {
               this.done(16);
            }
         }
         case GRASP -> this.grasp(level, t);
         case LEAP -> this.leap(level, t);
         case TEAR -> this.tear(level, t);
         case ARISE -> {
            this.hover(0.05);
            if (t >= 80) {
               this.act(this.pick(new ArrayList<>(List.of(VOLLEY, HANDS, ROCKS))));
            }
         }
         case VOLLEY -> {
            this.hover(0.12);
            if (t == 14 || t == 34 || t == 54) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.6F);
               List<Vec3> spots = new ArrayList<>();
               this.hunters(120.0).forEach(player -> spots.add(player.position()));
               for (int i = 0; i < 9; i++) {
                  double a = this.random.nextDouble() * 6.283, r = Math.sqrt(this.random.nextDouble()) * Math.min(30.0, EDGE[this.step]);
                  spots.add(this.at(Math.cos(a) * r, 0, Math.sin(a) * r));
               }
               int aimed = spots.size() - 9;
               for (int i = 0; i < spots.size(); i++) {
                  Vec3 spot = spots.get(i);
                  double y = this.home.getY();
                  this.violet(level, spot.x, y, spot.z, 2.2, 24, i < aimed ? 1.0F : 0.7F, 0xD0A8FF, () -> {
                     HallProp.passing(level, HallProp.SPIKE, spot.x, y, spot.z, 4, 26);
                     level.playSound(null, spot.x, y, spot.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.5F, 0.8F);
                  });
               }
            }
            if (t >= 84) {
               this.tire();
            }
         }
         case HANDS -> {
            this.hover(0.12);
            if (t % 16 == 8 && t < 72) {
               for (ServerPlayer player : this.hunters(120.0)) {
                  Vec3 spot = player.position();
                  double y = this.home.getY();
                  HallProp.passing(level, HallProp.HAND, spot.x, y, spot.z, 26, 60);
                  this.mark(spot.x, y, spot.z, 2.0, 26, 0.6F, PINK, () -> {
                     this.sound(SoundEvents.RAVAGER_ATTACK, 3.0F, 0.5F);
                     for (ServerPlayer caught : this.hunters(160.0)) {
                        if (flat(spot.x, spot.z, caught) < 2.0 * WIDER && caught.getY() < y + 3.0) {
                           caught.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 26, 3, false, false));
                           caught.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 70, 0, false, false));
                        }
                     }
                  });
               }
            }
            if (t >= 108) {
               this.tire();
            }
         }
         case CROWN -> {
            this.hover(0.12);
            if (t == 2) {
               this.sound(SoundEvents.BEACON_POWER_SELECT, 5.0F, 0.5F);
               this.say("boss.solo_leveling.patient.crown");
            }
            // three rings of light close over the island from his side: jump them
            int in = t - 26;
            if (in >= 0 && in < 135) {
               int wave = in / 45, w = in % 45;
               this.ring = 6.0 + w * 1.55;
               double x = this.home.getX() + 0.5, z = this.home.getZ() + 0.5 - 34;
               if (w == 0) {
                  this.sound(SoundEvents.TRIDENT_THUNDER.value(), 3.0F, 0.7F + wave * 0.1F);
               }
               if (w % 2 == 0) {
                  this.wave(level, x, z);
               }
               for (ServerPlayer player : this.hunters(140.0)) {
                  if (Math.abs(flat(x, z, player) - this.ring) < 0.95 && player.getY() < this.home.getY() + 0.7 && player.getY() > this.home.getY() - 2) {
                     if (this.burnt(player, 0.9F)) {
                        Fight.throwBack(player, x, z, 4.0, 0.36);
                     }
                  }
               }
            }
            this.lances(level, t, 130);
            if (t >= 164) {
               this.tire();
            }
         }
         case ROCKS -> {
            // a piece of the broken hall in each of his four hands
            this.hover(0.12);
            if (t == 4 || t == 18) {
               this.sound(SoundEvents.WARDEN_DIG, 6.0F, 0.4F);
            }
            for (int i = 0; i < 4; i++) {
               ServerPlayer at = t == 34 + i * 10 ? this.turn(120.0, i) : null;
               if (at != null) {
                  this.heave(level, this.by((i % 2 == 0 ? -1 : 1) * (i < 2 ? 6.5 : 4.5), i < 2 ? 11.0 : 6.0, 5.0), at, i, 2.8F, 1.2F, 3.6, true);
               }
            }
            this.lances(level, t, 80);
            if (t >= 92) {
               this.tire();
            }
         }
         case CLAP -> {
            this.hover(0.12);
            this.clap(level, t);
         }
         case OPEN -> {
            // spent, he falls across the rim with his heart bare
            if (t < 90 + 14 * (4 - this.feeds.size())) {
               this.go(this.at(0, 0.2, -Math.min(29.0, EDGE[this.step] + 1.0)), 0.16);
               if (t == 12) {
                  this.sound(SoundEvents.WARDEN_HEARTBEAT, 6.0F, 0.5F);
                  this.say("boss.solo_leveling.patient.open");
               }
               if (t % 20 == 0) {
                  this.sound(SoundEvents.WARDEN_HEARTBEAT, 5.0F, 0.6F);
                  Fx.motes(level, this.getX(), this.getY() + 3.0, this.getZ(), 20, 1.4, 0.05, 0xE0B8FF);
               }
            } else {
               this.sound(SoundEvents.WARDEN_ROAR, 4.0F, 0.6F);
               this.done(26);
            }
         }
         default -> this.done(10);
      }
   }

   /** Crystal running along the floor from him. */
   private void line(ServerLevel level, double dx, double dz, int steps) {
      for (int s = 0; s < steps; s++) {
         double x = this.getX() + dx * (3.5 + s * 3.0), z = this.getZ() + dz * (3.5 + s * 3.0);
         this.spike(level, x, this.ground(level, x, z, this.getY()), z, 1.7, 12 + s * 4, 0.8F);
      }
   }

   private void wave(ServerLevel level, double x, double z) {
      var dust = new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(0xF0D080).toVector3f(), 2.4F);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         // only the stretch near each hunter: the ring is a hundred blocks round
         double a = Math.atan2(player.getZ() - z, player.getX() - x);
         for (int i = -26; i <= 26; i++) {
            double b = a + i * 0.9 / this.ring;
            level.sendParticles(player, dust, true, x + Math.cos(b) * this.ring, this.home.getY() + 0.35, z + Math.sin(b) * this.ring, 1, 0.0, 0.1, 0.0, 0.0);
         }
      }
   }

   /** Out of the bed and into the crystal. */
   private void shell(ServerLevel level, int t) {
      if (t % 4 == 0) {
         Fx.shards(level, this.getX(), this.getY() + 2.5, this.getZ(), 20, 1.6, 0.2, VIOLET);
      }
      if (t == 1 && this.inHall()) {
         // the island is laid out of sight while the knight is fought
         Halls.begin(level, Halls.VOID);
      }
      if (t == 46) {
         this.sound(SoundEvents.GLASS_BREAK, 5.0F, 0.4F);
         this.sound(SoundEvents.WARDEN_ROAR, 4.0F, 0.7F);
         this.feeds.forEach(HallProp::discard);
         this.feeds.clear();
         this.form(KNIGHT);
         this.setNoGravity(false);
         if (this.inHall()) {
            Vec3 at = this.at(0, 0, -26);
            this.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
            HallProp hall = HallProp.near(level, HallProp.CATHEDRAL, this.home, 6.0);
            if (hall != null) {
               hall.state(hall.state() | 1 << 24);
            }
         }
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), VIOLET);
         Fx.shards(level, this.getX(), this.getY() + 2.5, this.getZ(), 90, 1.0, 0.6, VIOLET);
      }
      if (t >= 80) {
         this.done(10);
      }
   }

   /** The three hung beds nearest each hunter let go. */
   private void dropBeds(ServerLevel level) {
      HallProp hall = HallProp.near(level, HallProp.CATHEDRAL, this.home, 6.0);
      if (hall == null) {
         return;
      }
      int fallen = hall.state();
      this.say("boss.solo_leveling.patient.beds");
      for (ServerPlayer player : this.hunters(90.0)) {
         for (int n = 0; n < 3; n++) {
            int best = -1;
            double near = 26.0;
            for (int i = 0; i < 22; i++) {
               Vec3 bed = this.at(-0.5 - 13 + 26 * Sculpt.hash(i, 1, 21), 0, -0.5 + 36 - 62 * (i + Sculpt.hash(i, 2, 21)) / 22);
               double d = flat(bed.x, bed.z, player);
               if ((fallen & 1 << i) == 0 && d < near) {
                  near = d;
                  best = i;
               }
            }
            if (best < 0) {
               break;
            }
            fallen |= 1 << best;
            int bed = best;
            Vec3 at = this.at(-0.5 - 13 + 26 * Sculpt.hash(bed, 1, 21), 0, -0.5 + 36 - 62 * (bed + Sculpt.hash(bed, 2, 21)) / 22);
            this.mark(at.x, at.y, at.z, 2.6, 26 + n * 8, 1.2F, 0xC02030, () -> {
               level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.5F);
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, at.x, at.y + 0.5, at.z, 20, 1.0, 0.3, 1.0, 0.05);
            });
         }
      }
      hall.state(fallen);
   }

   /** The window breaks, the roof lifts, the floor tears free. */
   private void tear(ServerLevel level, int t) {
      this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
      boolean hall = this.inHall();
      if (hall && t % 3 == 0) {
         Halls.broken = true;
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         for (int i = 0; i < 34; i++) {
            // out of the round window first, then the vault over the nave
            boolean window = t < 70;
            int x = this.random.nextInt(32) - 16, y = window ? 26 + this.random.nextInt(31) : 46 + this.random.nextInt(20), z = window ? -64 : 40 - this.random.nextInt(90);
            pos.set(this.home.getX() + x, this.home.getY() + y, this.home.getZ() + z);
            BlockState was = level.getBlockState(pos);
            if (!was.isAir()) {
               level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
               level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, was), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 14, 0.5, 0.5, 0.5, 0.1);
            }
         }
      }
      if (t % 20 == 1) {
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 5.0F, 0.4F);
         this.sound(SoundEvents.GLASS_BREAK, 5.0F, 0.4F);
      }
      if (t < 130) {
         return;
      }
      this.form(RISEN);
      this.clearFloor();
      if (hall) {
         Halls.finish(level, Halls.VOID);
         BlockPos cathedral = this.home;
         this.home = Halls.middle(level, Halls.VOID);
         HallProp.place(level, HallProp.VOID, this.home.getX(), this.home.getY(), this.home.getZ(), 0);
         int n = 0;
         for (ServerPlayer player : List.copyOf(level.players())) {
            if (Math.abs(player.getX() - cathedral.getX()) < 60 && Math.abs(player.getZ() - cathedral.getZ()) < 90) {
               Vec3 to = this.at(-4 + n++ % 5 * 2, 0.1, 8);
               player.teleportTo(level, to.x, to.y, to.z, 180.0F, -10.0F);
               player.fallDistance = 0.0F;
            }
         }
         // the lift comes down behind the hunters, well inside what is left when the edge has worn away (17.5), clear of the chests
         Floors.deepen(20, this.home.offset(0, 0, 8), this.home.offset(0, 0, 3), this.home.offset(0, 0, 13));
      }
      Vec3 from = this.at(0, -26, -44);
      this.moveTo(from.x, from.y, from.z, 0.0F, 0.0F);
      double r = 19.0;
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (0.12 + 0.76 * i / 3.0);
         this.feed(level, HallProp.ANCHOR, Math.cos(a) * r * 0.82, 0, Math.sin(a) * r * 0.82, i);
      }
      this.act(ARISE);
      this.say("boss.solo_leveling.patient.risen");
      this.sound(SoundEvents.ENDER_DRAGON_GROWL, 8.0F, 0.4F);
   }

   @Override
   public void remove(RemovalReason reason) {
      if (!this.level().isClientSide) {
         this.feeds.forEach(HallProp::discard);
      }
      super.remove(reason);
   }
}
