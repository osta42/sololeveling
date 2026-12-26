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
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Croupier: he makes the rules, and stands at the same table (docs/gates/b7-long-odds.md, 8). */
public final class GateB7Croupier extends GateLord {
   public static final int RAKE = FIRST, CARDS = 11, CHIPS = 12, HOOK = 13, COLLECT = 14, LADY = 15, DEALS = 16, OWES = 17, BROKE = 18, DRAGS = 19, OPEN = 40;
   /** When each lands. */
   public static final int RAKES = 20, THROWS = 16, FALLS = 26, HOOKS = 20, COLLECTS = 50, CROSSES = 42, SHOWS = 12, HOLDS = 30, FOLDED = GateB7Table.SHUFFLED + 6, WAITS = 120;
   static final double REACH = 5.6, FAR = 15, TOWER = 1.7, HOOKED = 12.5;
   static final float BOW = 200;
   /** Its flags for the art: not under the dome, so the card hangs lower; he holds the coin; from these bits on, three each, the cards over his head. */
   public static final int LOW = 2, HOT = 3, FIRST_CARD = 4, SECOND_CARD = 7;
   private static final int VIOLET = GateB7Table.VIOLET;
   private int open, hooks = 60, ladies = 300, last, struck, far, gaps, seed;
   private boolean parried;
   private float line;
   private ServerPlayer caught;
   private FloorProp wave;
   private final List<FloorProp> cups = new ArrayList<>();
   private final Set<UUID> hit = new HashSet<>();

   GateB7Croupier(EntityType<? extends GateB7Croupier> type, Level level) {
      super(type, level, BossEvent.BossBarColor.GREEN);
   }

   @Override
   public String shape() {
      return "croupier";
   }

   private GateB7Table table() {
      return GateB7Table.of(this.stage);
   }

   ServerPlayer hunted() {
      return this.nearest();
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB7Croupier.this.yBodyRot = GateB7Croupier.this.getYRot();
            GateB7Croupier.this.yHeadRot = GateB7Croupier.this.getYRot();
         }
      };
   }

   @Override
   protected int turns() {
      return 60;
   }

   // ---------------------------------------------------------------- what he shows

   private void bits(int from, int value) {
      for (int i = 0; i < 3; i++) {
         this.flag(from + i, (value >> i & 1) != 0);
      }
   }

   void shows(int first, int second) {
      this.bits(FIRST_CARD, first + 1);
      this.bits(SECOND_CARD, second + 1);
   }

   /** For the art: the first or second card over his head, 1 to 4, or 0. */
   public int card(boolean second) {
      int from = second ? SECOND_CARD : FIRST_CARD, n = 0;
      for (int i = 0; i < 3; i++) {
         n |= this.flag(from + i) ? 1 << i : 0;
      }
      return n;
   }

   void coin(boolean his) {
      this.flag(HOT, his);
   }

   private boolean inHall() {
      return this.stage != null && GateB7Place.hall(this.stage.x(this.getX()), this.stage.z(this.getZ()));
   }

   // ---------------------------------------------------------------- his own keeping

   @Override
   protected void act(int act) {
      if (act != this.act() && !this.level().isClientSide) {
         if (act != DRAGS) {
            Holds.drop(this);
         }
         if (act != COLLECT && this.wave != null) {
            this.wave.discard();
            this.wave = null;
         }
         if (this.act() == LADY && act != LADY) {
            this.cups.forEach(FloorProp::discard);
            this.cups.clear();
            this.setNoGravity(false);
         }
      }
      super.act(act);
   }

   private void opened(int ticks) {
      this.open = ticks;
      this.act(OPEN);
   }

   private boolean busy() {
      return this.act() == TURN || this.act() == WAKE || this.act() == LADY || this.act() == COLLECT || this.act() == BROKE || !this.isAlive();
   }

   /** The rule has caught him: he stands and counts it out. */
   void owes() {
      if (!this.busy()) {
         this.clearFloor();
         this.act(OWES);
      }
   }

   void broke() {
      if (this.act() != TURN && this.act() != WAKE && this.isAlive()) {
         if (this.act() == LADY) {
            this.done(0);
         }
         this.clearFloor();
         this.act(BROKE);
      }
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == LADY || super.untouched(source);
   }

   @Override
   protected boolean canReel() {
      return this.act() != LADY && this.act() != COLLECT && super.canReel();
   }

   @Override
   protected boolean kicks() {
      return this.act() != LADY && this.act() != OWES && this.act() != BROKE;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean server = !this.level().isClientSide, open = this.act() == OWES || this.act() == BROKE;
      boolean hurt = super.hurt(source, server && open ? amount * 1.333F : amount);
      GateB7Table t = this.table();
      if (!hurt || !server || t == null || !this.isAlive() || !(source.getEntity() instanceof ServerPlayer hunter)) {
         return hurt;
      }
      t.struck(hunter);
      if (this.act() == DRAGS && ++this.struck >= 3) {
         this.opened(34);
      }
      Vec3 from = source.getSourcePosition();
      if (t.plays(GateB7Table.EYE) && from != null) {
         float to = (float)Math.toDegrees(Mth.atan2(from.z - this.getZ(), from.x - this.getX())) - 90;
         if (Math.abs(Mth.wrapDegrees(to - this.getYRot())) > 110) {
            t.hePays(false);
         }
      }
      return hurt;
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
      GateB7Table t = this.table();
      if (t != null) {
         t.parried = true;
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (!this.isAlive()) {
         return;
      }
      this.hooks = Math.max(0, this.hooks - 1);
      this.ladies = Math.max(0, this.ladies - 1);
      if (this.tickCount % 10 == 0) {
         this.flag(LOW, !this.inHall());
      }
      if (this.act() == WAKE) {
         if (this.age == 6) {
            this.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 3.0F, 0.8F);
         } else if (this.age == 20) {
            this.sound(SoundEvents.CHAIN_PLACE, 3.0F, 0.5F);
            this.sound(SoundEvents.BOOK_PAGE_TURN, 3.0F, 0.6F);
         }
      }
      if (this.flag(HOT) && this.tickCount % 3 == 0) {
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, this.getX(), this.getY() + 6.7, this.getZ(), 1, 0.15, 0.1, 0.15, 0.01);
      }
   }

   // ---------------------------------------------------------------- going about

   private void stay() {
      this.getNavigation().stop();
      this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
   }

   private void glide(double x, double z, double speed) {
      double l = Math.hypot(x, z);
      if (l > 0.01) {
         this.setDeltaMovement(x / l * speed, this.getDeltaMovement().y, z / l * speed);
         this.hasImpulse = true;
      }
   }

   /** He glides without rest. True if he has run into one of his own towers. */
   private boolean go(ServerPlayer hunter, double distance, GateB7Table t) {
      double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ(), speed = t.hot() ? 0.30 : 0.23;
      if (!this.inHall() || !GateB7Place.hall(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()))) {
         this.stalk(hunter, 3.4, 1.0);
         return false;
      }
      this.getNavigation().stop();
      double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()) - GateB7Place.CZ, r = Math.hypot(x, z);
      Vec3 way;
      if (t.litAt(this.getX(), this.getZ())) {
         // off the lit colour, by the nearer side
         if (GateB7Place.colour(x, z + GateB7Place.CZ) < 0) {
            double to = r < 8 ? 1 : -1;
            way = r < 0.3 ? new Vec3(1, 0, 0.3) : new Vec3(x * to, 0, z * to);
         } else {
            double wide = 360.0 / GateB7Place.SECTORS, a = (Math.toDegrees(Math.atan2(x, -z)) + 360) % wide;
            double s = a > wide / 2 ? 1 : -1;
            way = new Vec3(-z * s, 0, x * s);
         }
         speed = 0.27;
      } else if (distance > 4.4) {
         way = new Vec3(dx, 0, dz);
      } else {
         // round them, never quite still
         double s = (this.tickCount / 90 & 1) == 0 ? 1 : -1, in = distance < 2.6 ? -0.7 : 0.1;
         way = new Vec3(-dz * s + dx * in, 0, dx * s + dz * in);
         speed *= 0.55;
      }
      if (r > 14.6 && way.x * x + way.z * z > 0) {
         way = new Vec3(-x, 0, -z);
      }
      GateB7Table.Tower tower = t.tower(this.position(), way, 2.3);
      if (tower != null) {
         t.topple(tower);
         this.sound(SoundEvents.PLAYER_BIG_FALL, 2.0F, 0.6F);
         this.stay();
         if (!t.plays(GateB7Table.BOOT) || !t.hePays(false)) {
            this.opened(24);
         }
         return true;
      }
      this.glide(way.x, way.z, speed);
      return false;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateB7Table t = this.table();
      if (t == null) {
         this.stalk(hunter, 3.4, 1.0);
         return;
      }
      this.face(hunter.getX(), hunter.getZ(), 6.0F);
      if (this.go(hunter, distance, t)) {
         return;
      }
      this.far = distance > 9 ? this.far + 1 : 0;
      if (t.hot()) {
         this.gap = Math.max(0, this.gap - 1);
      }
      if (this.gap > 0) {
         return;
      }
      boolean hall = this.inHall(), sees = this.getSensing().hasLineOfSight(hunter);
      if (t.due()) {
         this.act(DEALS);
         return;
      }
      if (t.collect && hall) {
         this.act(COLLECT);
         return;
      }
      if (this.phase() >= 2 && this.ladies == 0 && hall) {
         this.ladies = 700;
         this.act(LADY);
         return;
      }
      if (!sees || Math.abs(hunter.getY() - this.getY()) > 3) {
         return;
      }
      if (distance <= REACH - 0.4) {
         this.next(this.last == RAKE && this.random.nextInt(5) < 2 ? CHIPS : this.random.nextInt(4) > 0 ? RAKE : this.random.nextBoolean() ? CARDS : CHIPS);
      } else if (this.far > 120) {
         // too long out of reach: he comes, and fast
         this.glide(hunter.getX() - this.getX(), hunter.getZ() - this.getZ(), 0.42);
         if (this.hooks == 0 && distance <= HOOKED) {
            this.next(HOOK);
         }
      } else if (distance <= FAR && this.random.nextInt(12) == 0) {
         int roll = this.random.nextInt(3);
         this.next(roll == 0 && this.hooks == 0 && distance <= HOOKED && Holds.can(hunter) ? HOOK : roll == 1 && this.last != CARDS ? CARDS : this.last != CHIPS ? CHIPS : CARDS);
      }
   }

   private void next(int act) {
      this.last = act;
      this.act(act);
   }

   // ---------------------------------------------------------------- his attacks

   @Override
   protected void strike(ServerLevel level, int act) {
      GateB7Table t = this.table();
      ServerPlayer hunter = this.nearest();
      if (t == null) {
         this.done(20);
         return;
      }
      if (act != LADY) {
         this.stay();
      }
      if (this.age == 1) {
         this.parried = false;
         this.hit.clear();
      }
      switch (act) {
         case RAKE -> this.rake(level, t, hunter);
         case CARDS -> this.cards(level, t, hunter);
         case CHIPS -> this.chips(level, t, hunter);
         case HOOK -> this.hook(level, t, hunter);
         case DRAGS -> this.drag(level, t);
         case COLLECT -> this.collect(level, t);
         case LADY -> this.lady(level, t);
         case DEALS -> {
            this.turn(hunter, 8);
            if (this.age == 2) {
               this.sound(SoundEvents.BOOK_PAGE_TURN, 2.4F, 1.2F);
            }
            if (this.age == SHOWS) {
               t.deal(this.phase() >= 2, this.inHall());
            }
            if (this.age >= 36) {
               this.done(10);
            }
         }
         case OWES -> {
            if (this.age % 8 == 2) {
               this.sound(SoundEvents.CHAIN_HIT, 1.4F, 1.3F);
            }
            if (this.age >= 40) {
               this.done(12);
            }
         }
         case BROKE -> {
            if (this.age == 10) {
               this.sound(SoundEvents.PLAYER_BIG_FALL, 2.4F, 0.6F);
            }
            if (this.age > 20 && this.age < 60 && this.age % 7 == 0) {
               this.sound(SoundEvents.CHAIN_FALL, 1.4F, 1.4F);
               Fx.shards(level, this.getX(), this.getY() + 1.6, this.getZ(), 6, 0.6, 0.2, GateB7Table.GOLD);
            }
            if (this.age >= 110) {
               this.done(20);
            }
         }
         default -> {
            if (this.age >= this.open) {
               this.done(t.hot() ? 4 : 12);
            }
         }
      }
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   private void rake(ServerLevel level, GateB7Table t, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4F, 0.6F);
      }
      if (this.age <= 11) {
         this.turn(hunter, 7);
      }
      if (this.age < RAKES && this.age % 3 == 1) {
         GateB7Folk.fan(level, this.position(), this.getYRot(), BOW, REACH);
      }
      if (this.age == RAKES) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.5F);
         for (ServerPlayer player : this.hunters(REACH + 4)) {
            if (flat(this.getX(), this.getZ(), player) <= REACH + 0.3 && this.off(player) <= BOW / 2 && Math.abs(player.getY() - this.getY()) < 3) {
               t.blow(this, player, 1.3F, this.position(), true, this.throwing());
            }
         }
      }
      if (this.age >= RAKES + 6) {
         if (this.parried && t.plays(GateB7Table.BOOT) && t.hePays(false)) {
            return; // stopped in the middle of it: he stood still
         }
         this.opened(this.parried ? 50 : 30);
      }
   }

   private void cards(ServerLevel level, GateB7Table t, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.BOOK_PAGE_TURN, 2.4F, 0.7F);
      }
      if (this.age <= 9) {
         this.turn(hunter, 10);
      }
      if (this.age < THROWS && this.age % 3 == 1) {
         for (int i = -2; i <= 2; i++) {
            GateB7Folk.lane(level, this.position(), this.getYRot() + i * 17, 1.2, FAR, 0);
         }
      }
      if (this.age == THROWS) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 1.5F);
         for (int i = -2; i <= 2; i++) {
            t.throwCard(this, this.position().add(0, 1.15, 0), this.getYRot() + i * 17, 0, FAR, 0.6F, true);
         }
      }
      if (this.age >= THROWS + 6) {
         this.opened(20);
      }
   }

   private void chips(ServerLevel level, GateB7Table t, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 2.4F, 0.6F);
         List<Vec3> at = new ArrayList<>();
         for (ServerPlayer player : this.hunters(24)) {
            if (at.size() < 3 && at.stream().noneMatch(p -> p.distanceTo(player.position()) < 3.4)) {
               at.add(player.position());
            }
         }
         for (int i = 0; i < 40 && at.size() < 3; i++) {
            // the others between him and the hunter, or beside
            Vec3 mid = hunter == null ? this.position() : this.position().lerp(hunter.position(), 0.55);
            double a = this.random.nextDouble() * Math.PI * 2, r = 2.5 + this.random.nextDouble() * 5;
            Vec3 p = new Vec3(mid.x + Math.cos(a) * r, this.getY(), mid.z + Math.sin(a) * r);
            double x = this.stage.x(p.x), z = this.stage.z(p.z);
            boolean free = p.distanceTo(this.position()) > 3 && t.place.fits(x, this.stage.y(p.y), z, 1.2);
            for (Vec3 o : at) {
               free &= Math.hypot(o.x - p.x, o.z - p.z) > 3.6;
            }
            if (free) {
               at.add(p);
            }
         }
         for (Vec3 p : at) {
            double y = Math.min(p.y, this.getY() + 1.2);
            FloorProp prop = t.falling(p.x, this.getY(), p.z);
            // a tower stands only where there is room for it: elsewhere it breaks as it lands
            boolean room = t.place.fits(this.stage.x(p.x), this.stage.y(this.getY()), this.stage.z(p.z), 0.9);
            this.markExactly(p.x, y, p.z, TOWER, FALLS, 1.1F, VIOLET, () -> {
               if (room && this.isAlive()) {
                  t.raise(prop);
               } else {
                  prop.state(2);
                  prop.passing(34);
               }
            });
            prop.passing(FALLS + GateB7Table.STANDS + 60);
         }
      }
      this.turn(hunter, 5);
      if (this.age >= FALLS + 4) {
         this.opened(16);
      }
   }

   private void hook(ServerLevel level, GateB7Table t, ServerPlayer hunter) {
      this.hooks = 260;
      if (this.age == 1) {
         this.sound(SoundEvents.FISHING_BOBBER_THROW, 2.4F, 0.6F);
      }
      if (this.age <= 14) {
         this.turn(hunter, 14);
         this.line = this.getYRot();
      }
      if (this.age < HOOKS && this.age % 2 == 1) {
         GateB7Folk.lane(level, this.position(), this.line, 1.2, HOOKED, 0.5);
      }
      if (this.age == HOOKS) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.7F);
         double a = Math.toRadians(this.line), sx = -Math.sin(a), sz = Math.cos(a);
         ServerPlayer best = null;
         for (ServerPlayer player : this.hunters(HOOKED + 1)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * sx + z * sz, side = Math.abs(x * sz - z * sx);
            if (along > 0 && along <= HOOKED && side <= 0.9 && Math.abs(player.getY() - this.getY()) < 3 && this.getSensing().hasLineOfSight(player) && (best == null || player.distanceToSqr(this) < best.distanceToSqr(this))) {
               best = player;
            }
         }
         if (best != null && t.blow(this, best, 0.3F, this.position(), true, 0) && !this.parried && Holds.can(best)) {
            this.caught = best;
            this.struck = 0;
            this.act(DRAGS);
            return;
         }
      }
      if (this.age >= HOOKS + 6) {
         this.opened(this.parried ? 50 : 34);
      }
   }

   private void drag(ServerLevel level, GateB7Table t) {
      ServerPlayer who = this.caught;
      if (who == null || !Fight.fair(who) || who.level() != level) {
         this.opened(24);
         return;
      }
      if (Holds.of(this) != who) {
         if (this.age > 20) {
            this.opened(34);
            return;
         }
         Vec3 way = this.ahead(2.2).add(0, 1.0, 0).subtract(who.position());
         if (way.length() < 3.6) {
            boolean held = Holds.seize(this, who, HOLDS, 2.2, 1.0, p -> {
               this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.0F, 0.6F);
               Holds.toss(this, p, 8, this.power(0.6F));
               t.blow(this, p, 0.6F, this.position(), false, 0);
               this.opened(34);
            });
            if (!held) {
               this.opened(34);
            } else {
               this.age = 21;
            }
            return;
         }
         who.setDeltaMovement(way.normalize().scale(0.8));
         who.hurtMarked = true;
         who.fallDistance = 0;
      }
      if (this.age % 5 == 0) {
         this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.8F);
      }
      if (this.age > 21 + HOLDS + 6) {
         this.opened(34);
      }
   }

   // ---------------------------------------------------------------- the house collects

   /** How far the wall of chips has come, so many ticks after it set out: a place along z. For the art too. */
   public static double wall(double t) {
      return GateB7Place.CZ - 17.5 + 35.0 * t / CROSSES;
   }

   private void collect(ServerLevel level, GateB7Table t) {
      if (this.age == 1) {
         t.clear();
         this.gaps = 5 + this.random.nextInt(8);
         int other = 18 + this.random.nextInt(8);
         this.wave = this.stage.prop("wave", 0, 0, GateB7Place.CZ, 0, 1 + this.gaps * 40 + other);
         this.gaps = this.gaps * 40 + other;
         this.stage.say("collects");
         this.sound(SoundEvents.BELL_BLOCK, 5.0F, 0.6F);
      }
      this.face(this.getX(), this.getZ() + 5, 8);
      int[] g = {this.gaps / 40, this.gaps % 40};
      if (this.age < COLLECTS && this.age % 4 == 1) {
         // where the gaps will be, in white over the whole floor
         for (int gap : g) {
            Vec3 a = this.stage.world(gap - 17 + 2.5, 0, GateB7Place.CZ - 15);
            var dust = new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(0xF6F2EA).toVector3f(), 1.6F);
            for (int i = 0; i < 31; i += 2) {
               for (int k = -1; k <= 1; k += 2) {
                  if (GateB7Place.hall(gap - 14.5 + k * 2.5, GateB7Place.CZ - 15 + i)) {
                     level.sendParticles(dust, a.x + k * 2.5, a.y + 0.15, a.z + i, 1, 0, 0, 0, 0);
                  }
               }
            }
         }
      }
      if (this.age < COLLECTS && this.age % 10 == 0) {
         this.sound(SoundEvents.CHAIN_STEP, 3.0F, 0.6F + this.age * 0.01F);
      }
      int on = this.age - COLLECTS;
      if (on >= 0 && on <= CROSSES) {
         double z = wall(on);
         if (on % 3 == 0) {
            this.stage.sound(SoundEvents.CHAIN_FALL, 0, 1, z, 4.0F, 0.6F);
            this.stage.sound(SoundEvents.DEEPSLATE_BREAK, 0, 1, z, 3.0F, 0.6F);
         }
         for (ServerPlayer player : this.stage.hunters()) {
            double x = this.stage.x(player.getX()), pz = this.stage.z(player.getZ());
            boolean safe = false;
            for (int gap : g) {
               safe |= x > gap - 17 - 0.1 && x < gap - 12 + 0.1;
            }
            if (!safe && GateB7Place.hall(x, pz) && Math.abs(pz - z) < 1.1 && this.stage.y(player.getY()) < 2.6 && this.hit.add(player.getUUID())) {
               t.blow(this, player, 1.4F, this.stage.world(x, 0, pz - 2), false, 5);
            }
         }
      }
      if (this.age >= COLLECTS + CROSSES + 4) {
         t.collected();
         this.opened(40);
      }
   }

   // ---------------------------------------------------------------- find the lady

   private void lady(ServerLevel level, GateB7Table t) {
      this.setDeltaMovement(Vec3.ZERO);
      GateStage s = (GateStage)this.stage;
      if (this.age == 1) {
         t.clear();
         this.seed = this.random.nextInt(81);
         this.stage.say("lady");
         this.sound(SoundEvents.BOOK_PAGE_TURN, 4.0F, 0.5F);
         this.cups.add(this.stage.prop("cups", 0, 0, GateB7Place.CZ, 0, this.seed + 1 + 100 * this.random.nextInt(3)));
      }
      int which = this.cups.isEmpty() ? 0 : (this.cups.get(0).state() - 1) / 100;
      if (this.age == 10) {
         // up under the dome, out of the way, until somebody has chosen
         this.setNoGravity(true);
         s.move(this, 0, 13, GateB7Place.CZ);
      }
      for (int i = 0; i < GateB7Table.SWAPS; i++) {
         if (this.age == GateB7Table.FOLDS + i * (GateB7Table.SWAP + GateB7Table.PAUSE)) {
            this.stage.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0, 1, GateB7Place.CZ, 1.6F, 1.2F);
            this.stage.sound(SoundEvents.BOOK_PAGE_TURN, 0, 1, GateB7Place.CZ, 2.4F, 0.9F);
         }
      }
      if (this.age == FOLDED && !this.cups.isEmpty()) {
         int seed = (this.cups.get(0).state() - 1) % 100;
         this.cups.get(0).discard();
         this.cups.clear();
         for (int i = 0; i < 3; i++) {
            boolean right = i == which;
            double[] at = GateB7Table.cup(seed, i, 999);
            this.cups.add(this.stage.prop("cup", at[0], 0, GateB7Place.CZ + at[1], 0, 0, 2.6F, 3.6F, (prop, hunter) -> this.choose(t, prop, hunter, right)));
         }
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 4.0F, 1.0F);
      }
      if (this.age > FOLDED && (this.age - FOLDED) % 20 == 0) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0, 1, GateB7Place.CZ, 3.0F, 1.0F);
      }
      if (this.age >= FOLDED + WAITS) {
         this.behind(this.nearest());
      }
   }

   private void choose(GateB7Table t, FloorProp prop, ServerPlayer hunter, boolean right) {
      if (this.act() != LADY || !this.cups.contains(prop) || !Fight.fair(hunter)) {
         return;
      }
      Vec3 at = prop.position();
      ServerLevel level = (ServerLevel)this.level();
      if (right) {
         ((GateStage)this.stage).move(this, this.stage.x(at.x), 0, this.stage.z(at.z));
         this.turn(hunter, 360);
         this.stage.say("found");
         this.done(0);
         t.hePays(true);
         return;
      }
      Fx.shards(level, at.x, at.y + 1.6, at.z, 40, 0.9, 0.6, VIOLET);
      this.stage.sound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, this.stage.x(at.x), 1, this.stage.z(at.z), 2.4F, 0.8F);
      Fight.burst(this, at.x, at.y, at.z, 3.0, this.power(0.6F), 4);
      this.behind(hunter);
   }

   /** He stands behind them, and the rake is already back: a whole warning long. */
   private void behind(ServerPlayer hunter) {
      GateStage s = (GateStage)this.stage;
      double x = 0, z = GateB7Place.CZ + 4;
      if (hunter != null && GateB7Place.hall(s.x(hunter.getX()), s.z(hunter.getZ()))) {
         double a = Math.toRadians(hunter.getYRot());
         x = s.x(hunter.getX()) + Math.sin(a) * 3.2;
         z = s.z(hunter.getZ()) - Math.cos(a) * 3.2;
         double out = GateB7Place.out(x, z);
         if (out > 14.5) {
            x *= 14.5 / out;
            z = GateB7Place.CZ + (z - GateB7Place.CZ) * 14.5 / out;
         }
      }
      this.done(0);
      s.move(this, x, 0, z);
      this.turn(hunter, 360);
      this.sound(SoundEvents.BOOK_PAGE_TURN, 3.0F, 0.6F);
      this.next(RAKE);
   }

   // ---------------------------------------------------------------- double down

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateB7Table t = this.table();
      if (t == null) {
         return;
      }
      if (this.age == 1) {
         this.clearFloor();
         t.clear();
         t.lift();
         this.stay();
         this.setNoGravity(false);
         this.sound(SoundEvents.CHAIN_BREAK, 4.0F, 0.5F);
         for (ServerPlayer player : this.hunters(6)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 4, 0.35);
         }
      }
      if (this.age == 8) {
         this.stage.say(phase == 2 ? "double" : "everything");
      }
      if (this.age == 44) {
         // after this the art of a hunt has him back at his table
         t.deal(true, this.inHall());
         this.sound(SoundEvents.BELL_BLOCK, 4.0F, 0.7F);
         this.ladies = 260;
      }
   }

   // ---------------------------------------------------------------- the end of him

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (!(this.level() instanceof ServerLevel level)) {
         return;
      }
      if (this.deathTime == 1) {
         this.setNoGravity(false);
         Holds.drop(this);
         this.cups.forEach(FloorProp::discard);
         if (this.wave != null) {
            this.wave.discard();
         }
         this.clearFloor();
      }
      if (this.deathTime == 30) {
         this.sound(SoundEvents.WOOD_PLACE, 2.4F, 0.6F);
      }
      if (this.deathTime > 36 && this.deathTime % 6 == 0) {
         Fx.motes(level, this.getX(), this.getY() + 1.4, this.getZ(), 6, 0.8, 0.03, GateB7Table.GOLD);
      }
      if (this.deathTime >= this.dying()) {
         this.remove(RemovalReason.KILLED);
      }
   }
}
