package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Mother Strings, Lord of the Puppet Cart: four arms, a needle, and four strings of her own that can be cut. */
public final class GateE5Mother extends GateLord {
   public static final int NEEDLE = FIRST, CRADLE = FIRST + 1, CATCH = FIRST + 2, ENCORE = FIRST + 3, PENDULUM = FIRST + 4;
   /** What is done to her: a weight on her back, a cord whipped out of her hands, all her strings gone, and threading herself anew. */
   public static final int PINNED = FIRST + 5, STUMBLE = FIRST + 6, FALLEN = FIRST + 7, THREADS = FIRST + 8;
   /** Flags 0 to 3: her strings that are cut. 4: she hangs low. 5: her needle is stuck. 6: she holds somebody. */
   public static final int LOW = 4, STUCK = 5, HOLDS = 6;
   private static final int STRINGS = 4;

   /** One cord of the Cradle: where its middle is, how it lies, and how long it has been there. */
   private static final class Cord {
      double x, z, yaw;
      FloorProp line, bead;
      int age;
      boolean taut;
   }

   private final List<Cord> cords = new ArrayList<>();
   private int lastCut = -100, lastSnap = -100, sinceCradle = 60, sinceCatch = 100, sinceEncore = 300, sinceSwing = 100, side = 1, last;
   private FloorProp noose, leash;
   private Vec3 aim;
   private ServerPlayer pulled;
   private Vec3 from;
   private final Set<UUID> hit = new HashSet<>();

   public GateE5Mother(EntityType<? extends GateE5Mother> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "mother";
   }

   @Override
   public float scale() {
      return 0.9F;
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   private GateE5.Show show() {
      return this.stage instanceof GateStage gate ? GateE5.show(gate) : null;
   }

   // ---------------------------------------------------------------- her strings

   public int cuts() {
      int n = 0;
      for (int i = 0; i < STRINGS; i++) {
         n += this.flag(i) ? 1 : 0;
      }
      return n;
   }

   /** Over this height it is string: lower while she hangs low. */
   private double head() {
      return this.flag(LOW) ? 2.9 : 3.7;
   }

   private boolean helpless() {
      return this.act() == FALLEN || this.act() == PINNED;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level() instanceof ServerLevel level && this.isAlive() && !this.asleep() && this.act() != WAKE && this.act() != TURN && this.act() != FALLEN && this.act() != THREADS
         && this.act() != PINNED && this.tickCount - this.lastCut >= 10 && GateE5Hung.atString(this, source, this.head(), 1.5)) {
         this.lastCut = this.tickCount;
         int next = this.cuts();
         // first her hands, then her back: the arm that falls is on the side she was struck from, as far as there is one left
         int[] order = {0, 1, 2, 3};
         if (source.getEntity() instanceof ServerPlayer hunter) {
            double yaw = Math.toRadians(this.getYRot()), right = -(hunter.getX() - this.getX()) * Math.cos(yaw) - (hunter.getZ() - this.getZ()) * Math.sin(yaw);
            order = right < 0.0 ? new int[]{1, 0, 3, 2} : order;
         }
         for (int i : order) {
            if (!this.flag(i)) {
               this.flag(i, true);
               break;
            }
         }
         GateE5Hung.snap(level, this.getX(), this.getY() + this.head() + 0.6, this.getZ());
         this.sound(SoundEvents.VILLAGER_HURT, 1.2F, 0.6F);
         if (next + 1 >= STRINGS) {
            this.let();
            this.act(FALLEN);
            this.sound(SoundEvents.BAMBOO_WOOD_BREAK, 1.8F, 0.5F);
            this.sound(SoundEvents.SCAFFOLDING_BREAK, 1.8F, 0.5F);
         }
         return super.hurt(source, amount * 1.3F);
      }
      return super.hurt(source, this.act() == FALLEN ? amount * 1.5F : this.act() == PINNED ? amount * 1.35F : amount);
   }

   /** A weight has come down on her. */
   void crushed() {
      if (!this.isAlive() || this.act() == TURN || this.act() == WAKE) {
         return;
      }
      this.stage.hurt(this, 0.08F);
      if (this.isAlive() && this.act() != TURN && this.act() != FALLEN) {
         this.let();
         this.act(PINNED);
         this.sound(SoundEvents.VILLAGER_HURT, 1.4F, 0.5F);
      }
   }

   /** One of her cords was cut: it whips back into her hands. */
   private void whipped() {
      if (this.tickCount - this.lastSnap < 80 || !this.canReel() || this.act() >= PINNED) {
         return;
      }
      this.lastSnap = this.tickCount;
      this.let();
      this.act(STUMBLE);
      this.sound(SoundEvents.VILLAGER_HURT, 1.2F, 0.7F);
   }

   /** Lets go of whatever she holds or is about to. */
   private void let() {
      Holds.drop(this);
      this.pulled = null;
      if (this.noose != null) {
         this.noose.discard();
         this.noose = null;
      }
      if (this.leash != null) {
         this.leash.discard();
         this.leash = null;
      }
      this.flag(HOLDS, false);
      this.flag(STUCK, false);
      for (Cord cord : List.copyOf(this.cords)) {
         if (!cord.taut) {
            this.drop(cord);
         }
      }
   }

   private void drop(Cord cord) {
      this.cords.remove(cord);
      if (cord.bead != null) {
         cord.bead.discard();
      }
      cord.line.state(2);
      cord.line.passing(14);
   }

   /** The gate has been won: nothing of hers stays. */
   void quiet() {
      this.let();
      for (Cord cord : List.copyOf(this.cords)) {
         this.drop(cord);
      }
   }

   // ---------------------------------------------------------------- her part

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.sinceCradle++;
      this.sinceCatch++;
      this.sinceEncore++;
      this.sinceSwing++;
      for (Cord cord : List.copyOf(this.cords)) {
         this.lies(cord);
      }
      int act = this.act();
      if (act == REEL || act == TURN) {
         this.let();
      }
      this.flag(LOW, act == PINNED || act == FALLEN || act == REEL || act == STUMBLE || act == NEEDLE && this.age > 24 || act == CRADLE && this.age > 30 || act == CATCH && this.noose == null && this.age > 26 && this.pulled == null && !this.flag(HOLDS)
         || act == PENDULUM && this.age > 44);
      // she never leaves the ring
      if (this.stage != null && act != PENDULUM && this.tickCount % 5 == 0) {
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()) - GateE5Place.RING_Z, far = Math.hypot(x, z);
         if (far > GateE5Place.RING + 1.5) {
            this.setDeltaMovement(-x / far * 0.3, this.getDeltaMovement().y, -z / far * 0.3);
         }
      }
      if (this.tickCount % 26 == 0 && act == REST) {
         this.sound(SoundEvents.BAMBOO_WOOD_HIT, 0.5F, 0.7F + 0.3F * this.getRandom().nextFloat());
      }
   }

   private double pace() {
      return 1.0 - 0.1 * this.cuts();
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         if (this.phase() >= 2 && this.sinceEncore > 400 && this.stage != null && this.stage.group(GateE5.ENCORE_GROUP).size() < 2) {
            this.act(ENCORE);
            return;
         }
         if (this.phase() >= 2 && this.sinceSwing > 220 && distance > 4.5) {
            this.act(PENDULUM);
            return;
         }
         if (this.cuts() < STRINGS && this.sinceCradle > 230 && this.cords.isEmpty()) {
            this.act(CRADLE);
            return;
         }
         if (distance > 4.6 && this.sinceCatch > 170 && Holds.can(hunter) && this.last != CATCH) {
            this.act(CATCH);
            return;
         }
         if (distance < 4.2) {
            this.act(NEEDLE);
            return;
         }
         this.stalk(hunter, 3.4, 1.15 * this.pace());
         return;
      }
      if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
         double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int tries = 0; tries < 2; tries++) {
            double x = hunter.getX() + Math.cos(a + this.side * 0.6) * 5.5, z = hunter.getZ() + Math.sin(a + this.side * 0.6) * 5.5;
            if (this.stage == null || Math.hypot(this.stage.x(x), this.stage.z(z) - GateE5Place.RING_Z) < GateE5Place.RING - 0.5) {
               this.getNavigation().moveTo(x, this.getY(), z, this.pace());
               break;
            }
            this.side = -this.side;
         }
      }
      this.getLookControl().setLookAt(hunter, 30.0F, 30.0F);
   }

   private void over(int act, int gap) {
      this.last = act;
      this.flag(STUCK, false);
      this.done(this.phase() >= 2 ? Math.max(10, gap - 10) : gap);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      switch (act) {
         case NEEDLE -> this.needle(level);
         case CRADLE -> this.cradle(level);
         case CATCH -> this.snare(level);
         case ENCORE -> this.encore();
         case PENDULUM -> this.pendulum(level);
         case PINNED -> {
            if (this.age >= 80) {
               this.over(act, 14);
            }
         }
         case STUMBLE -> {
            if (this.age >= 50) {
               this.over(act, 14);
            }
         }
         case FALLEN -> {
            if (this.age >= 100) {
               this.act(THREADS);
            }
         }
         case THREADS -> {
            if (this.age == 1) {
               this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6F, 0.7F);
            }
            if (this.age % 8 == 0 && this.age <= 32) {
               this.flag(this.age / 8 - 1, false);
               this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, 0.6F + this.age * 0.02F);
               Fx.shards(level, this.getX(), this.getY() + 4.0, this.getZ(), 10, 0.5, 0.2, GateE5.GOLD);
            }
            if (this.age >= 40) {
               this.over(act, 10);
            }
         }
         default -> this.done(10);
      }
   }

   // ---------------------------------------------------------------- the needle

   private void needle(ServerLevel level) {
      ServerPlayer hunter = this.nearest();
      if (this.age == 1) {
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.7F, 1.6F);
         this.sound(SoundEvents.VILLAGER_AMBIENT, 1.0F, 0.6F);
      }
      if (this.age == 14) {
         this.sound(SoundEvents.GRINDSTONE_USE, 0.7F, 1.9F);
      }
      if (hunter != null && this.age < 15) {
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
      }
      if (this.age == 19) {
         this.lunge(0.45, 0.0);
      }
      if (this.age == 20) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.7F);
         Vec3 at = this.ahead(2.4);
         Fx.slash(level, at.x, this.getY() + 1.2, at.z, 5, 1.2, 0xE8F0FF);
         for (ServerPlayer player : this.hunters(9.0)) {
            if (flat(this.getX(), this.getZ(), player) <= 4.6 && this.off(player) <= 65.0F && Math.abs(player.getY() - this.getY()) < 4.0
               && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.1F))) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.36);
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
            }
         }
      }
      if (this.age >= (this.flag(STUCK) ? 84 : 52)) {
         this.over(NEEDLE, 26);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == NEEDLE) {
         this.flag(STUCK, true);
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 1.6F, 0.8F);
      }
   }

   // ---------------------------------------------------------------- the Cat's Cradle

   private void cradle(ServerLevel level) {
      if (this.stage == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sinceCradle = 0;
         this.sound(SoundEvents.NOTE_BLOCK_HARP.value(), 1.6F, 0.7F);
         List<ServerPlayer> hunters = this.hunters(26.0);
         int n = STRINGS - this.cuts();
         double turn = this.getRandom().nextDouble() * 180.0;
         for (int i = 0; i < n; i++) {
            double x = 0.0, z = GateE5Place.RING_Z;
            if (i < hunters.size() || i == 0 && !hunters.isEmpty()) {
               x = this.stage.x(hunters.get(i).getX());
               z = this.stage.z(hunters.get(i).getZ());
            } else {
               double a = this.getRandom().nextDouble() * Math.PI * 2.0, r = 2.0 + 4.5 * this.getRandom().nextDouble();
               x = Math.cos(a) * r;
               z += Math.sin(a) * r;
            }
            this.cords.add(this.cord(x, z, turn + i * 180.0 / Math.max(1, n) + 12.0 * this.getRandom().nextDouble()));
         }
      }
      if (this.age == 8 || this.age == 14 || this.age == 20) {
         this.sound(SoundEvents.NOTE_BLOCK_HARP.value(), 1.6F, 0.8F + this.age * 0.03F);
      }
      if (this.age >= 54) {
         this.over(CRADLE, 26);
      }
   }

   /** A cord through this place, as far as the ring goes: its middle is where the ring's middle is nearest. */
   private Cord cord(double x, double z, double yaw) {
      Cord cord = new Cord();
      double a = Math.toRadians(yaw), dx = Math.cos(a), dz = Math.sin(a), t = -(x * dx + (z - GateE5Place.RING_Z) * dz);
      cord.x = x + dx * t;
      cord.z = z + dz * t;
      cord.yaw = yaw;
      cord.line = this.stage.prop("cord", cord.x, GateE5Place.LOW, cord.z, (float)yaw, 0);
      return cord;
   }

   private double off(Cord cord, ServerPlayer player) {
      double a = Math.toRadians(cord.yaw), x = this.stage.x(player.getX()) - cord.x, z = this.stage.z(player.getZ()) - cord.z;
      return Math.abs(x * Math.cos(a) + z * Math.sin(a)) > 12.2 ? 99.0 : Math.abs(-x * Math.sin(a) + z * Math.cos(a));
   }

   private void lies(Cord cord) {
      cord.age++;
      if (cord.age == 25) {
         cord.taut = true;
         cord.line.state(1);
         cord.bead = this.stage.prop("bead", cord.x, GateE5Place.LOW, cord.z, 0, 0, 1.2F, 1.4F, (bead, hunter) -> {
            if (this.cords.contains(cord)) {
               GateE5Hung.snap((ServerLevel)this.level(), bead.getX(), bead.getY() + 0.6, bead.getZ());
               this.drop(cord);
               this.whipped();
            }
         });
         this.sound(SoundEvents.CROSSBOW_SHOOT, 1.4F, 0.8F);
         this.sound(SoundEvents.TRIPWIRE_CLICK_ON, 1.4F, 0.6F);
      }
      boolean snaps = cord.age == 25;
      if (snaps || cord.taut && cord.age % 10 == 0) {
         for (ServerPlayer player : this.hunters(40.0)) {
            double high = this.stage.y(player.getY()) - GateE5Place.LOW;
            if (this.off(cord, player) < (snaps ? 0.85 : 0.5) && high < (snaps ? 1.4 : 0.6) && high > -1.5) {
               if (this.burnt(player, snaps ? 0.9F : 0.18F) && snaps) {
                  double a = Math.toRadians(cord.yaw);
                  double way = -(this.stage.x(player.getX()) - cord.x) * Math.sin(a) + (this.stage.z(player.getZ()) - cord.z) * Math.cos(a) >= 0 ? 1 : -1;
                  Fight.throwBack(player, player.getX() + Math.sin(a) * way, player.getZ() - Math.cos(a) * way, 2.5, 0.35);
               }
            }
         }
      }
      if (cord.age > 165) {
         this.drop(cord);
      }
   }

   // ---------------------------------------------------------------- Up You Go

   private void snare(ServerLevel level) {
      if (this.stage == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sinceCatch = 0;
         ServerPlayer hunter = this.nearest();
         if (hunter == null) {
            this.done(10);
            return;
         }
         this.pulled = null;
         this.aim = hunter.position();
         this.noose = this.stage.prop("noose", this.stage.x(this.aim.x), this.stage.y(this.aim.y), this.stage.z(this.aim.z), 0, 0);
         this.sound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, 0.6F);
         this.sound(SoundEvents.NOTE_BLOCK_GUITAR.value(), 1.6F, 0.6F);
      }
      if (this.noose != null) {
         ServerPlayer hunter = this.nearest();
         if (this.age <= 10 && hunter != null) {
            // it follows, a little slower than one who runs
            Vec3 way = hunter.position().subtract(this.aim);
            double far = way.length();
            this.aim = far < 0.24 ? hunter.position() : this.aim.add(way.scale(0.24 / far));
            this.noose.setPos(this.aim);
            this.face(this.aim.x, this.aim.z, 12.0F);
         }
         if (this.age % 3 == 0) {
            circle(level, this.aim.x, this.aim.y + 0.15, this.aim.z, 1.4, GateE5.CORAL, 14);
         }
         if (this.age == 12 || this.age == 17) {
            this.sound(SoundEvents.NOTE_BLOCK_GUITAR.value(), 1.6F, this.age == 12 ? 0.8F : 1.1F);
         }
         if (this.age >= 22) {
            this.noose.state(1);
            this.noose.passing(12);
            this.noose = null;
            this.sound(SoundEvents.CROSSBOW_SHOOT, 1.4F, 0.7F);
            for (ServerPlayer player : this.hunters(30.0)) {
               if (flat(this.aim.x, this.aim.z, player) <= 1.45 && Math.abs(player.getY() - this.aim.y) < 1.6 && Holds.can(player) && this.burnt(player, 0.3F)) {
                  this.pulled = player;
                  break;
               }
            }
         }
         return;
      }
      if (this.pulled != null) {
         // drawn through the air to her, then held
         if (!Fight.fair(this.pulled) || this.age > 46) {
            this.pulled = null;
            return;
         }
         Vec3 at = this.ahead(2.4).add(0.0, 1.5, 0.0), way = at.subtract(this.pulled.position());
         this.face(this.pulled.getX(), this.pulled.getZ(), 10.0F);
         if (way.length() > 3.5) {
            this.pulled.setDeltaMovement(way.normalize().scale(Math.min(1.1, way.length() * 0.3)));
            this.pulled.hurtMarked = true;
            this.pulled.fallDistance = 0.0F;
            return;
         }
         ServerPlayer caught = this.pulled;
         this.pulled = null;
         if (Holds.seize(this, caught, 40, 2.4, 1.5, p -> {
            this.unleash();
            this.age = 34;
            this.aim = null;
            Holds.toss(this, p, 7.0, this.power(0.9F));
            this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.7F);
         })) {
            this.flag(HOLDS, true);
            this.leash = this.stage.prop("leash", this.stage.x(at.x), this.stage.y(at.y) + 1.9, this.stage.z(at.z), this.getYRot(), 0, 1.5F, 1.5F, (cut, hunter) -> {
               if (this.leash == cut) {
                  GateE5Hung.snap(level, cut.getX(), cut.getY() + 0.6, cut.getZ());
                  this.let();
                  this.whipped();
               }
            });
            for (ServerPlayer player : this.stage.everyone()) {
               player.displayClientMessage(net.minecraft.network.chat.Component.translatable(player == caught ? "gatee5.caught" : "gatee5.friend"), true);
            }
         }
         return;
      }
      if (this.flag(HOLDS)) {
         if (Holds.of(this) != null) {
            if (this.age % 8 == 0) {
               this.sound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 1.2F, 0.7F + 0.2F * (this.age / 8 % 4));
            }
            return;
         }
         // somebody freed them, or they have just been thrown
         this.unleash();
         this.age = 34;
         this.aim = null;
      }
      if (this.age >= (this.aim == null ? 54 : 50)) {
         this.over(CATCH, 26);
      }
   }

   private void unleash() {
      if (this.leash != null) {
         this.leash.state(1);
         this.leash.passing(10);
         this.leash = null;
      }
      this.flag(HOLDS, false);
   }

   // ---------------------------------------------------------------- a red gate

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.quiet();
         for (int i = 0; i < STRINGS; i++) {
            this.flag(i, false);
         }
         this.sound(SoundEvents.VILLAGER_NO, 1.6F, 0.5F);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2.0F, 0.6F);
         for (ServerPlayer player : this.hunters(6.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 5.0, 0.4);
         }
         Fx.shards(level, this.getX(), this.getY() + 2.0, this.getZ(), 60, 1.6, 0.6, GateE5.GOLD);
      }
   }

   private void encore() {
      if (this.stage == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sinceEncore = 0;
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.6F, 0.8F);
      }
      if (this.age == 24 || this.age == 34) {
         double a = this.getRandom().nextDouble() * Math.PI * 2.0;
         GateE5Hung.Caper one = this.stage.add(GateE5.ENCORE_GROUP, GateE5.caper(), Math.cos(a) * 7.0, GateE5Place.LOW, GateE5Place.RING_Z + Math.sin(a) * 7.0, (float)Math.toDegrees(a) + 90.0F);
         if (one != null) {
            GateStage.worthless(one);
            one.rouse();
         }
      }
      if (this.age >= 50) {
         this.over(ENCORE, 24);
      }
   }

   private void pendulum(ServerLevel level) {
      if (this.stage == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sinceSwing = 0;
         this.hit.clear();
         ServerPlayer hunter = this.nearest();
         if (hunter == null) {
            this.done(10);
            return;
         }
         this.from = this.position();
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()) - GateE5Place.RING_Z, dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ(), l = Math.max(0.1, Math.hypot(dx, dz));
         dx /= l;
         dz /= l;
         // as far as the ring goes that way
         double b = x * dx + z * dz, r = GateE5Place.RING - 1.0, root = Math.max(0.0, b * b - (x * x + z * z) + r * r), far = Math.max(6.0, -b + Math.sqrt(root));
         this.aim = this.from.add(dx * far, 0.0, dz * far);
         this.sound(SoundEvents.TRIDENT_RIPTIDE_2.value(), 0.8F, 0.6F);
      }
      if (this.age < 26) {
         this.face(this.aim.x, this.aim.z, 14.0F);
         if (this.age % 3 == 1) {
            for (int i = 1; i <= 6; i++) {
               Vec3 at = this.from.lerp(this.aim, i / 6.0);
               circle(level, at.x, at.y + 0.15, at.z, 1.5, GateE5.CORAL, 9);
            }
         }
      } else if (this.age <= 44) {
         if (this.age == 26) {
            this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.7F);
         }
         double u = (this.age - 25) / 19.0, w = u * u * (3.0 - 2.0 * u);
         Vec3 at = this.from.lerp(this.aim, w);
         this.setDeltaMovement(at.x - this.getX(), this.getDeltaMovement().y, at.z - this.getZ());
         this.hasImpulse = true;
         for (ServerPlayer player : this.hunters(4.0)) {
            if (flat(this.getX(), this.getZ(), player) < 1.9 && Math.abs(player.getY() - this.getY()) < 3.0 && this.hit.add(player.getUUID()) && this.burnt(player, 1.3F)) {
               Fight.throwBack(player, this.getX(), this.getZ(), 5.0, 0.42);
            }
         }
      }
      if (this.age >= 86) {
         this.over(PENDULUM, 24);
      }
   }
}
