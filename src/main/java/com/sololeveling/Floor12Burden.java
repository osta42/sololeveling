package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Something bent flat under a block of lake ice with a ward lamp still lit in it. It knows the black ice will not bear it. */
public final class Floor12Burden extends Floor12Mob {
   public static final int SET = FIRST, TONGS = FIRST + 1, SHOVE = FIRST + 2, STUN = FIRST + 3, GRAB = FIRST + 4, CARRY = FIRST + 5, LET = FIRST + 6, SHIELD = FIRST + 7, LIFT = FIRST + 8;
   /** Flag for its art: the block lies on the ice before it already. */
   public static final int LOW = 0;
   /** The tongs close at; it carries whoever is in them for. */
   public static final int CLOSES = 20, CARRIES = 40;
   /** How far before it the tongs hold someone, and how high. */
   private static final double AHEAD = 3.0, ALOFT = 2.3;
   public static final int SHOVES = 22;
   private int sets = 30, shoves = 60, pane = -1, stood, grabs = 80, shields = 40;
   private double dx, dz;
   /** Where it takes whom it holds: to stand here, looking there, over this thin pane (or -1). */
   private double goX, goZ, lookX, lookZ;
   private int thin = -1;

   public Floor12Burden(EntityType<? extends Floor12Burden> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "burden";
   }

   @Override
   protected double senses() {
      return 14.0;
   }

   @Override
   protected int waking() {
      return 34;
   }

   @Override
   protected int wet() {
      return 100;
   }

   @Override
   protected double sunk() {
      return -2.6;
   }

   @Override
   protected float open() {
      return this.act() == DUNK ? 1.3F : 1.0F;
   }

   /** Behind its load it can hardly be hurt from the front. */
   @Override
   protected float open(DamageSource source) {
      if (this.act() == SHIELD && this.age > 10 && source.getEntity() instanceof ServerPlayer hunter && this.off(hunter) < 55) {
         this.sound(SoundEvents.GLASS_HIT, 1.4F, 0.6F);
         return 0.25F;
      }
      return this.open();
   }

   @Override
   protected boolean kicks() {
      return super.kicks() && this.act() != GRAB && this.act() != CARRY;
   }

   @Override
   protected void act(int act) {
      if (act != CARRY) {
         Holds.drop(this);
      }
      if (act != SHOVE) {
         this.flag(LOW, false);
      }
      super.act(act);
   }

   private double pace() {
      return this.form() > 1 ? 0.168 : 0.14;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.stage == null || this.asleep() || !this.isAlive()) {
         return;
      }
      if (this.form() == 1 && this.getHealth() < this.getMaxHealth() * 0.5F) {
         this.form(2);
         this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, FloorBlocks.PALE_ICE.get().defaultBlockState()), this.getX(), this.getY() + 3, this.getZ(), 40, 0.9, 0.6, 0.9, 0.2);
      }
      // its weight on the black ice
      if (this.act() != DUNK && this.onGround()) {
         int p = Floor12Ice.pane(this.fx(), this.fz());
         if (p != this.pane) {
            this.pane = p;
            this.stood = 0;
            if (p >= 0) {
               this.ice().strike(p);
            }
         } else if (p >= 0 && ++this.stood == 50) {
            this.ice().strike(p);
         }
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.sets--;
      this.shoves--;
      this.grabs--;
      this.shields--;
      int how = distance < 7 ? Floor12Ice.DEAF : Floor12Ice.SURE;
      if (this.tread(hunter, 2.7, this.pace(), 7, how)) {
         this.face(hunter.getX(), hunter.getZ(), 7);
      }
      if (this.tickCount % 14 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.004) {
         this.sound(SoundEvents.WOOL_STEP, 1.4F, 0.6F);
         if (Floor12Ice.kind(this.fx(), this.fz()) != Floor12Ice.QUAY) {
            this.sound(SoundEvents.GLASS_STEP, 1.4F, 0.5F);
         }
      }
      if (this.gap > 0) {
         return;
      }
      float off = this.off(hunter);
      if (distance < 4.0 && this.grabs <= 0 && off < 30 && Math.abs(hunter.getY() - this.getY()) < 1.2 && Holds.can(hunter)) {
         this.act(GRAB);
      } else if (distance < 5.6 && this.sets <= 0 && off < 35) {
         this.act(SET);
      } else if (distance < 4.2 && off < 60) {
         this.act(TONGS);
      } else if (distance > 4 && distance < 11 && this.shoves <= 0 && off < 14 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
         this.act(SHOVE);
      } else if (distance > 6.5 && distance < 18 && this.shields <= 0 && off < 40 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
         this.act(SHIELD);
      }
   }

   @Override
   protected void play(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (act != SHOVE && act != SHIELD && act != CARRY) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.4, 1, 0.4));
      }
      switch (act) {
         case SET -> {
            if (this.age == 1) {
               this.sets = 140;
               this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.5F);
               Vec3 at = this.ahead(3.0);
               this.mark(at.x, this.groundAt(at.x, at.z), at.z, 3.4, 26, 1.6F, ORANGE, () -> this.landed(level, at));
            }
            if (this.age >= 54) {
               this.done(24);
            }
         }
         case TONGS -> {
            if (this.age == 2) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.6F);
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.2F, 0.7F);
            }
            if (this.age < 12 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 5);
            }
            if (this.age == 18) {
               this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.6F, 0.6F);
               // right under the block they close over the hunter's head
               this.arc(1.75, 4.0, 140, 1.2F, Fight.blocks(this) * 0.8);
            }
            if (this.age >= 36) {
               this.done(44);
            }
         }
         case SHOVE -> this.shoving(level, hunter);
         case GRAB -> this.grabbing(level, hunter);
         case CARRY -> this.carrying();
         case LET -> {
            if (this.age >= 24) {
               this.done(46);
            }
         }
         case SHIELD -> this.shielding(level, hunter);
         case LIFT -> {
            if (this.age == 1) {
               this.sound(SoundEvents.WOOL_STEP, 1.6F, 0.5F);
            }
            if (this.age >= 18) {
               this.done(14);
            }
         }
         case STUN -> {
            if (this.age >= 60) {
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   // ---------------------------------------------------------------- the tongs take hold

   /** Both tongs low and wide open, straight before it; then they close on whoever is still there. */
   private void grabbing(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.grabs = 230;
         this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.8F);
      }
      if (this.age == 5 || this.age == 11) {
         this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.6F, this.age == 5 ? 0.6F : 0.8F);
      }
      if (this.age < 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 6);
      }
      if (this.age < CLOSES && this.age % 3 == 1) {
         Vec3 at = this.ahead(2.8);
         circle(level, at.x, this.groundAt(at.x, at.z) + 0.15, at.z, 1.4, ORANGE, 12);
      }
      if (this.age == CLOSES) {
         this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 2.0F, 0.5F);
         ServerPlayer near = null;
         for (ServerPlayer one : this.hunters(8)) {
            Vec3 at = this.before(one);
            if (at.x > 0.8 && at.x < 4.3 && Math.abs(at.z) < 1.4 && Math.abs(at.y) < 1.8 && (near == null || flat(this.getX(), this.getZ(), one) < flat(this.getX(), this.getZ(), near))) {
               near = one;
            }
         }
         if (near != null && this.blow(near, 0.5F, 0) == 1 && near.isAlive()) {
            ServerPlayer one = near;
            if (Holds.seize(this, one, CARRIES, AHEAD, ALOFT, this::drops)) {
               this.plan();
               this.act(CARRY);
            } else {
               Fight.throwBack(one, this.getX(), this.getZ(), Fight.blocks(this) * 0.6, 0.35);
            }
            return;
         }
      }
      if (this.age >= 42) {
         this.done(44);
      }
   }

   /** Looks for black ice it can hold them over without standing on the same pane: a turn and a few steps at most. */
   private void plan() {
      this.thin = -1;
      this.goX = this.fx();
      this.goZ = this.fz();
      Vec3 on = this.ahead(8);
      this.lookX = on.x;
      this.lookZ = on.z;
      double best = 1e9, x = this.fx(), z = this.fz();
      for (int i = 0; i < 24; i++) {
         double yaw = i * 15, ax = -Math.sin(Math.toRadians(yaw)), az = Math.cos(Math.toRadians(yaw)), turn = Math.abs(net.minecraft.util.Mth.wrapDegrees(yaw - this.getYRot()));
         for (double w = 0; w <= 3; w += 0.5) {
            double sx = x + ax * w, sz = z + az * w;
            if (w > 0 && !this.ice().may(sx, sz, Floor12Ice.DEAF)) {
               break;
            }
            double tx = sx + ax * AHEAD, tz = sz + az * AHEAD, score = turn * 0.03 + w;
            int p = Floor12Ice.pane(tx, tz);
            if (score < best && p >= 0 && p != Floor12Ice.pane(sx, sz) && p != Floor12Ice.pane(sx + ax * 1.2, sz + az * 1.2) && p == Floor12Ice.pane(tx + ax, tz + az) && this.ice().canGo(p, false)) {
               best = score;
               this.thin = p;
               this.goX = sx;
               this.goZ = sz;
               this.lookX = this.wx(sx + ax * 30);
               this.lookZ = this.wz(sz + az * 30);
            }
         }
      }
   }

   /** It walks them out over the thin ice, whose edge burns orange for all to see. Any friend's blow makes it let go. */
   private void carrying() {
      if (Holds.of(this) == null) {
         this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.8F);
         this.act(LET);
         return;
      }
      this.face(this.lookX, this.lookZ, 9);
      double x = this.wx(this.goX), z = this.wz(this.goZ);
      if (this.age > 6 && Math.hypot(x - this.getX(), z - this.getZ()) > 0.2) {
         this.go(x, z, 0.16);
      } else {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.4, 1, 0.4));
      }
      if (this.age == 5 && this.thin >= 0 && !this.ice().go(this.thin, false)) {
         this.thin = -1;
      }
      if (this.age % 12 == 4) {
         this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.6F);
      }
   }

   /** It opens the tongs: into the hole, or hard onto the ice where none would open. */
   private void drops(ServerPlayer one) {
      if (this.act() != CARRY || this.stage == null) {
         return;
      }
      this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.8F, 0.6F);
      double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ());
      int p = Floor12Ice.pane(x, z);
      if (p >= 0 && this.ice().step(p) == Floor12Ice.OPEN) {
         Fight.hurt(one, Fight.area(this), this.power(0.5F));
         one.setDeltaMovement((Floor12Ice.MID_X[p] - x) * 0.1, -0.7, (Floor12Ice.MID_Z[p] - z) * 0.1);
         one.hurtMarked = true;
      } else {
         Fight.hurt(one, Fight.area(this), this.power(1.0F));
         one.setDeltaMovement(0, -0.8, 0);
         one.hurtMarked = true;
         this.sound(SoundEvents.PLAYER_BIG_FALL, 1.6F, 0.7F);
         if (p >= 0) {
            this.ice().strike(p);
         }
      }
      this.act(LET);
   }

   // ---------------------------------------------------------------- the load as a shield

   /** The block goes down on the ice and it comes on behind it, slowly. From the front hardly anything gets through; it turns slowly too. */
   private void shielding(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.shields = 300;
         this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.4F);
      }
      if (hunter == null) {
         this.act(LIFT);
         return;
      }
      if (this.age < 16) {
         this.face(hunter.getX(), hunter.getZ(), 5);
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.4, 1, 0.4));
         return;
      }
      double distance = flat(this.getX(), this.getZ(), hunter);
      // its weight leans on after them: the shove needs no letting down
      if (this.age > 24 && distance < 8 && this.off(hunter) < 14 && this.shoves <= 0) {
         this.act(SHOVE);
         this.flag(LOW, true);
         return;
      }
      Vec3 on = this.ahead(3.4);
      byte before = Floor12Ice.kind(this.stage.x(on.x), this.stage.z(on.z));
      boolean blocked = before == Floor12Ice.SOLID || before == Floor12Ice.ROCK || before == Floor12Ice.DECK || before == Floor12Ice.STEP;
      if (this.age > 120 || distance < 4.2 || blocked || this.tread(hunter, 4.2, 0.12, 3.5F, distance < 7 ? Floor12Ice.DEAF : Floor12Ice.SURE)) {
         this.act(LIFT);
         return;
      }
      this.shoves--;
      if (this.age % 10 == 0) {
         this.sound(SoundEvents.GRINDSTONE_USE, 0.8F, 0.5F);
      }
      if (this.age % 3 == 0) {
         Vec3 at = this.ahead(2.6);
         level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, this.getY() + 0.1, at.z, 4, 1.2, 0.05, 1.2, 0.03);
      }
   }

   private void landed(ServerLevel level, Vec3 at) {
      this.sound(SoundEvents.HEAVY_CORE_PLACE, 2.4F, 0.5F);
      this.sound(SoundEvents.GLASS_BREAK, 1.4F, 0.5F);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), at.x, at.y + 0.2, at.z, 50, 1.6, 0.1, 1.6, 0.2);
      double x = this.stage.x(at.x), z = this.stage.z(at.z);
      java.util.Set<Integer> hit = new java.util.TreeSet<>();
      for (int i = -3; i <= 3; i++) {
         for (int j = -3; j <= 3; j++) {
            if (Math.hypot(i, j) <= 2.8 && Floor12Ice.pane(x + i, z + j) >= 0) {
               hit.add(Floor12Ice.pane(x + i, z + j));
            }
         }
      }
      for (int p : hit) {
         this.ice().strike(p);
      }
   }

   private void shoving(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.shoves = 160;
         this.sound(SoundEvents.GRINDSTONE_USE, 1.4F, 0.5F);
      }
      if (this.age < 12 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 5);
      }
      if (this.age < SHOVES) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         return;
      }
      if (this.age == SHOVES) {
         double a = Math.toRadians(this.getYRot());
         this.dx = -Math.sin(a);
         this.dz = Math.cos(a);
         this.sound(SoundEvents.BREEZE_SLIDE, 1.4F, 0.5F);
      }
      if (this.age <= SHOVES + 14) {
         for (ServerPlayer one : this.hunters(8)) {
            Vec3 at = this.before(one);
            if (at.x > 0 && at.x < 3.4 && Math.abs(at.z) < 1.8 && Math.abs(at.y) < 2.5) {
               this.blow(one, 1.5F, Fight.blocks(this));
            }
         }
         // what lies in its way stops it: a heap, the barge, the stair
         for (double t = 1.6; t <= 2.6; t += 0.5) {
            byte k = Floor12Ice.kind(this.fx() + this.dx * t, this.fz() + this.dz * t);
            if (k == Floor12Ice.SOLID || k == Floor12Ice.DECK || k == Floor12Ice.ROCK) {
               this.setDeltaMovement(Vec3.ZERO);
               this.sound(SoundEvents.HEAVY_CORE_PLACE, 2.0F, 0.6F);
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), this.getX() + this.dx * 2.4, this.getY() + 0.8, this.getZ() + this.dz * 2.4, 40, 0.8, 0.5, 0.8, 0.2);
               this.act(STUN);
               return;
            }
            if (k == Floor12Ice.STEP || k == Floor12Ice.QUAY && Floor12Ice.kind(this.fx(), this.fz()) != Floor12Ice.QUAY || k == Floor12Ice.LAND) {
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               this.done(40);
               return;
            }
         }
         this.setDeltaMovement(this.dx * 0.56, this.getDeltaMovement().y, this.dz * 0.56);
         level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX() + this.dx * 2, this.getY() + 0.2, this.getZ() + this.dz * 2, 4, 0.9, 0.1, 0.9, 0.05);
         return;
      }
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 1, 0.5));
      if (this.age >= SHOVES + 30) {
         this.done(40);
      }
   }

   @Override
   protected int dying() {
      return 60;
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide) {
         this.clearFloor();
         this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
      }
   }

   /** It sets the block down with care and lies down beside it. The lamp burns on. */
   @Override
   protected void tickDeath() {
      if (!this.level().isClientSide && this.deathTime == this.dying() - 1 && this.stage != null && this.stage.y(this.getY()) > -0.4) {
         this.stage.prop("burden", this.fx(), this.stage.y(this.getY()), this.fz(), this.getYRot(), this.form());
      }
      super.tickDeath();
   }
}
