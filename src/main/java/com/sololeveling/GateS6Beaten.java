package com.sololeveling;

import com.sololeveling.GateS6Forms.Form;
import com.sololeveling.GateS6Forms.Hit;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Those Thole beat (docs/gates/s6-thousand-swords.md, section 6). Each still practises the stroke that lost them their duel,
 * and after it stands open: hits do half as much again then. No more than two attack one hunter at once.
 */
abstract class GateS6Beaten extends FloorMob {
   /** Flags its art sees: the old wound is open; it kneels in its sleep instead of practising. */
   public static final int OPEN = 0, KNEELS = 1;
   private static final float WOUND = 1.5F;
   private boolean struck;
   private int side = 1;
   /** The blade is turned in the middle of an attack by whoever it is for. */
   ServerPlayer mark;

   GateS6Beaten(EntityType<? extends GateS6Beaten> type, Level level) {
      super(type, level);
   }

   GateS6Beaten(EntityType<? extends GateS6Beaten> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   final void kneels(boolean kneels) {
      this.flag(KNEELS, kneels);
   }

   /** What it does next, a hunter this far off: one of its attacks, or 0 to come nearer. */
   abstract int choose(ServerPlayer hunter, double distance);

   /** Whether this attack is the one that lost the duel. */
   abstract boolean loses(int act);

   /** How near it comes before it begins. */
   double near() {
      return 2.8;
   }

   SoundEvent voice() {
      return SoundEvents.PLAYER_ATTACK_SWEEP;
   }

   float pitch() {
      return 1.1F;
   }

   @Override
   protected double senses() {
      return this.stage instanceof GateStage gate && gate.clear == GateRoll.Clear.HUNT ? 0.0 : 11.0;
   }

   GateS6Run run() {
      return this.stage instanceof GateStage gate ? GateS6Run.of(gate) : null;
   }

   /** Six awake for one hunter, and no more: the others go on practising until there is room. */
   @Override
   public void rouse() {
      if (this.asleep() && !this.struck && this.stage instanceof GateStage gate && this.group() < 100 && gate.awake() >= gate.most()) {
         return;
      }
      super.rouse();
   }

   @Override
   protected void woken(ServerLevel level) {
      this.side = this.getRandom().nextBoolean() ? 1 : -1;
      this.sound(SoundEvents.TRIDENT_RETURN, 0.7F, 1.5F);
   }

   @Override
   protected int waking() {
      return 26;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      int act = this.act();
      if (act < FIRST && this.flag(OPEN)) {
         this.flag(OPEN, false);
      }
      if (act == WAKE && this.age > 10) {
         ServerPlayer hunter = this.closest();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.tickCount % 60 == 0 && this.getRandom().nextInt(3) == 0) {
         this.side = -this.side;
      }
      boolean may = this.gap <= 0 && this.room(level, hunter);
      if (may) {
         int next = this.choose(hunter, distance);
         if (next != 0) {
            this.mark = hunter;
            this.act(next);
            return;
         }
         this.stalk(hunter, Math.max(1.6, this.near() - 0.5), 1.0);
         return;
      }
      double wait = this.near() + 2.2;
      if (distance > wait + 2.5 || Math.abs(hunter.getY() - this.getY()) > 2.0) {
         this.stalk(hunter, wait, 1.0);
      } else {
         GateS6Run.circle(this, hunter, this.side, 0.085, distance < wait - 0.6 ? -0.08 : distance > wait + 0.8 ? 0.06 : 0.0);
      }
   }

   /** Manners: two at a time at one hunter. */
   private boolean room(ServerLevel level, ServerPlayer hunter) {
      int now = 0;
      for (GateS6Beaten other : level.getEntitiesOfClass(GateS6Beaten.class, this.getBoundingBox().inflate(22.0, 8.0, 22.0))) {
         if (other != this && other.isAlive() && other.act() >= FIRST && other.mark == hunter && !other.flag(OPEN)) {
            now++;
         }
      }
      return now < 2;
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      Form form = GateS6Forms.of(this.shape(), act);
      if (form == null) {
         return;
      }
      if (GateS6Run.play(this, form, this.mark, 9.0F, 1.0F, this.voice(), this.pitch(), 0xF3E9CC)) {
         this.last(level, act);
      }
      this.pause(level, form, act);
   }

   /** Its last blow has just landed. */
   void last(ServerLevel level, int act) {
   }

   /** After the last blow: open, if this was the stroke it never learned to end; then done. */
   final void pause(ServerLevel level, Form form, int act) {
      if (this.age == form.open && this.loses(act)) {
         this.flag(OPEN, true);
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.9F, 1.3F);
         Fx.motes(level, this.getX(), this.getY() + this.getBbHeight() * 0.65, this.getZ(), 6, 0.25, 0.02, GateS6Run.GOLD);
      }
      if (this.age >= form.end - 6 && this.flag(OPEN)) {
         this.flag(OPEN, false);
      }
      if (this.age >= form.end) {
         this.done(this.rests());
      }
   }

   int rests() {
      return 14 + this.getRandom().nextInt(16);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      this.struck = true;
      if (!this.level().isClientSide && this.flag(OPEN) && source.getEntity() instanceof ServerPlayer) {
         amount *= WOUND;
         Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + this.getBbHeight() * 0.65, this.getZ(), 6, 0.2, 0.25, GateS6Run.GOLD);
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void parried(ServerPlayer player) {
      GateS6Run run = this.run();
      if (run != null) {
         run.turned = player;
      }
   }

   /** From the hand it throws with. */
   Vec3 hand() {
      double a = Math.toRadians(this.getYRot());
      return this.position().add(-Math.sin(a) * 0.7 - Math.cos(a) * 0.4, this.getBbHeight() * 0.8, Math.cos(a) * 0.7 - Math.sin(a) * 0.4);
   }

   @Override
   protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.WOOL_HIT;
   }

   @Override
   protected net.minecraft.sounds.SoundEvent getDeathSound() {
      return SoundEvents.ARMOR_EQUIP_LEATHER.value();
   }

   // ---------------------------------------------------------------- the six

   /** "Count to three." */
   static final class Novice extends GateS6Beaten {
      static final int ONE = FIRST, TWO = FIRST + 1;
      /** They never learned another beat. */
      private static final int BEAT = 24;

      Novice(EntityType<? extends Novice> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "novice";
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.6 || this.level().getGameTime() % BEAT != 0L) {
            return 0;
         }
         return this.getRandom().nextInt(5) < 2 ? ONE : TWO;
      }

      @Override
      boolean loses(int act) {
         return act == TWO;
      }
   }

   /** "The last one is late." */
   static final class Magpie extends GateS6Beaten {
      static final int FLURRY = FIRST, VAULT = FIRST + 1;
      private Vec3 to, from;
      private int vaulted;

      Magpie(EntityType<? extends Magpie> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "magpie";
      }

      @Override
      float pitch() {
         return 1.5F;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 3.0 && distance < 6.5 && this.tickCount - this.vaulted > 160 && Math.abs(hunter.getY() - this.getY()) < 1.2) {
            this.vaulted = this.tickCount;
            return VAULT;
         }
         return distance < 3.2 ? FLURRY : 0;
      }

      @Override
      boolean loses(int act) {
         return act == FLURRY;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (act != VAULT) {
            super.attack(level, act);
            return;
         }
         if (this.age == 1) {
            this.sound(SoundEvents.ENDER_DRAGON_FLAP, 0.7F, 1.8F);
         }
         if (this.age == 6 && this.mark != null) {
            // over their head, and down behind them
            Vec3 way = this.mark.position().subtract(this.position()).multiply(1, 0, 1);
            Vec3 over = this.mark.position().add(way.normalize().scale(2.1));
            this.from = this.position();
            this.to = this.level().noBlockCollision(this, this.getBoundingBox().move(over.subtract(this.position())).move(0, 0.3, 0)) ? over : this.position();
         }
         if (this.age > 6 && this.age <= 18 && this.to != null) {
            double t = (this.age - 6) / 12.0;
            Vec3 at = this.from.lerp(this.to, t).add(0, Math.sin(t * Math.PI) * 2.7, 0);
            this.getNavigation().stop();
            this.fallDistance = 0;
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(at);
            this.hasImpulse = true;
         }
         if (this.age >= 13 && this.age < 20 && this.mark != null) {
            this.face(this.mark.getX(), this.mark.getZ(), 40.0F);
         }
         Form form = GateS6Forms.VAULT;
         if (this.age == form.last().at()) {
            GateS6Run.blow(this, form.last(), 1.0F, this.voice(), this.pitch(), 0xF3E9CC);
         }
         if (this.age > 20) {
            GateS6Run.stand(this);
         }
         this.pause(level, form, act);
      }
   }

   /** "Send it back." */
   static final class Lender extends GateS6Beaten {
      static final int LOAN = FIRST, LOANS = FIRST + 1, CUT = FIRST + 2;
      private int fanned;

      Lender(EntityType<? extends Lender> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "lender";
      }

      @Override
      double near() {
         return 9.0;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance < 3.0) {
            return CUT;
         }
         if (distance > 15.0 || !this.hasLineOfSight(hunter)) {
            return 0;
         }
         if (distance < 11.0 && this.tickCount - this.fanned > 220) {
            this.fanned = this.tickCount;
            return LOANS;
         }
         return LOAN;
      }

      @Override
      boolean loses(int act) {
         return act == LOANS;
      }

      @Override
      int rests() {
         return 30 + this.getRandom().nextInt(26);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.age == 3) {
            // it comes up out of the hill
            this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.4F, 1.9F);
            Fx.shards(level, this.getX(), this.getY() + 0.2, this.getZ(), 5, 0.2, 0.2, 0xC8B484);
         }
         super.attack(level, act);
      }

      @Override
      void last(ServerLevel level, int act) {
         GateS6Run run = this.run();
         if (act == CUT || run == null || this.mark == null) {
            return;
         }
         Hit hit = GateS6Forms.of("lender", act).last();
         Vec3 from = this.hand(), to = this.mark.position().add(0, 1.05, 0), way = to.subtract(from);
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.2F);
         for (int i = act == LOANS ? -1 : 0; i <= (act == LOANS ? 1 : 0); i++) {
            run.fling(this, from, from.add(way.yRot((float)Math.toRadians(i * 14))), 0.9, hit.reach(), (float)hit.power(), 0.25, () -> {
               if (this.isAlive() && !this.asleep()) {
                  this.act(REEL);
               }
            });
         }
      }
   }

   /** "Do not strike first." */
   static final class Answerer extends GateS6Beaten {
      static final int GUARD = FIRST, ANSWER = FIRST + 1, STEP = FIRST + 2, BASH = FIRST + 3;

      Answerer(EntityType<? extends Answerer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "answerer";
      }

      @Override
      float pitch() {
         return 1.0F;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance < 2.2 && this.getRandom().nextInt(3) == 0) {
            return BASH;
         }
         return distance < 5.5 ? GUARD : 0;
      }

      @Override
      boolean loses(int act) {
         return act == STEP;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (act != GUARD) {
            super.attack(level, act);
            return;
         }
         if (this.mark == null || !this.mark.isAlive()) {
            this.done(10);
            return;
         }
         this.face(this.mark.getX(), this.mark.getZ(), 9.0F);
         double far = flat(this.getX(), this.getZ(), this.mark);
         if (far > 2.6) {
            GateS6Run.circle(this, this.mark, 1, 0.02, 0.1);
         } else {
            GateS6Run.stand(this);
         }
         if (this.age >= 40) {
            this.act(STEP);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && this.act() == GUARD && source.getEntity() instanceof ServerPlayer hunter && this.off(hunter) < 70.0F) {
            this.sound(SoundEvents.SHIELD_BLOCK, 1.0F, 1.1F);
            boolean done = super.hurt(source, amount * 0.25F);
            if (this.isAlive() && this.age > 4) {
               this.mark = hunter;
               this.act(ANSWER);
            }
            return done;
         }
         return super.hurt(source, amount);
      }
   }

   /** "Let it stick." */
   static final class Sunderer extends GateS6Beaten {
      static final int HEW = FIRST, SWEEP = FIRST + 1, DRAG = FIRST + 2;
      private int ran;

      Sunderer(EntityType<? extends Sunderer> type, Level level) {
         super(type, level, BossEvent.BossBarColor.PURPLE);
      }

      @Override
      public String shape() {
         return "sunderer";
      }

      @Override
      double near() {
         return 4.4;
      }

      @Override
      float pitch() {
         return 0.6F;
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance > 5.5 && distance < 13.0 && this.tickCount - this.ran > 180 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            this.ran = this.tickCount;
            return DRAG;
         }
         return distance > 4.6 ? 0 : this.getRandom().nextInt(5) < 3 ? HEW : SWEEP;
      }

      @Override
      boolean loses(int act) {
         return act == HEW;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (act == DRAG && this.age > 8 && this.age < GateS6Forms.DRAG.last().at() - 1 && this.mark != null) {
            this.face(this.mark.getX(), this.mark.getZ(), 5.0F);
            if (flat(this.getX(), this.getZ(), this.mark) > 2.6) {
               GateS6Run.go(this, 0.36);
            }
            if (this.age % 3 == 0) {
               Vec3 back = this.ahead(-1.6);
               Fx.shards(level, back.x, back.y + 0.1, back.z, 3, 0.1, 0.15, 0xFFD890);
               this.sound(SoundEvents.GRINDSTONE_USE, 0.35F, 0.6F);
            }
            return;
         }
         super.attack(level, act);
      }

      @Override
      void last(ServerLevel level, int act) {
         if (act == HEW) {
            Vec3 at = this.ahead(3.4);
            Fx.shards(level, at.x, at.y + 0.2, at.z, 14, 0.4, 0.3, 0xC8B484);
            this.sound(SoundEvents.MACE_SMASH_GROUND, 1.2F, 0.7F);
         }
      }

      @Override
      int rests() {
         return 20 + this.getRandom().nextInt(16);
      }
   }

   /** "Watch the hand." */
   static final class Quick extends GateS6Beaten {
      static final int DRAW = FIRST, TWICE = FIRST + 1, RAIN = FIRST + 2;
      private Set<UUID> hit = new HashSet<>();

      Quick(EntityType<? extends Quick> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "quick";
      }

      @Override
      double near() {
         return 5.0;
      }

      @Override
      float pitch() {
         return 1.7F;
      }

      /** Alone before the stair: it waits until the others are down, or until it is struck. */
      @Override
      protected double senses() {
         return this.stage != null && this.group() < 100 && this.stage.group(this.group()).size() > 1 ? 0.0 : super.senses();
      }

      @Override
      public void rouse() {
         if (this.asleep() && this.group() < 100 && this.senses() == 0.0 && this.getHealth() >= this.getMaxHealth() && this.stage.group(this.group()).size() > 1 && !this.hit()) {
            return;
         }
         super.rouse();
      }

      private boolean blow;

      private boolean hit() {
         return this.blow;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         this.blow = true;
         return super.hurt(source, amount);
      }

      @Override
      int choose(ServerPlayer hunter, double distance) {
         if (distance < 2.8 && this.getRandom().nextInt(2) == 0) {
            return RAIN;
         }
         return distance > 6.4 ? 0 : this.getRandom().nextInt(5) < 2 ? TWICE : DRAW;
      }

      @Override
      boolean loses(int act) {
         return act == TWICE;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (act == RAIN) {
            super.attack(level, act);
            return;
         }
         Form form = GateS6Forms.of("quick", act);
         boolean still = true;
         for (Hit blow : form.hits) {
            int left = blow.at() - this.age;
            if (left > 10 && left < 26 && this.mark != null) {
               this.face(this.mark.getX(), this.mark.getZ(), 22.0F);
            }
            if (left == 10) {
               this.sound(SoundEvents.TRIPWIRE_CLICK_ON, 1.0F, 1.6F);
            }
            if (left <= 10 && left > 1 && left % 2 == 0) {
               GateS6Run.line(this, blow.step() + 0.8, GateS6Run.CRIMSON);
            }
            if (left == 2) {
               this.hit.clear();
            }
            if (left <= 1 && left >= -1) {
               still = false;
               GateS6Run.cross(this, blow.step() / 3.0, 0.7, (float)blow.power(), this.hit);
            }
            if (left == 1) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.8F);
            }
         }
         if (still) {
            GateS6Run.stand(this);
         }
         this.pause(level, form, act);
      }

      @Override
      int rests() {
         return 22 + this.getRandom().nextInt(18);
      }
   }
}
