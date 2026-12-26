package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * One of the icicles. It falls on a hunter, stands stuck by its point, and then walks on three thin legs. It bursts into
 * shards when it is crowded, and it does not stay down: it goes up a thread of ice again, swings over, and falls anew.
 */
public final class Floor12Pendant extends Floor12Mob {
   public static final int FALL = FIRST, STUCK = FIRST + 1, LANCE = FIRST + 2, SHED = FIRST + 3, SHATTER = FIRST + 4, CLIMB = FIRST + 5;
   public static final int DROPS = 26;
   /** It bursts at, and is whole again at; up the thread from, at its top, over the new place at. */
   public static final int BURSTS = 24, WHOLE = 66, LEAPS = 14, TOP = 30, OVER = 54;
   /** How high it hangs over the ice: low enough to be seen all the while. */
   public static final double HIGH = 8.5;
   private double fromY, toX, toZ, hangX, hangZ;
   private int pane = -1, sheds = 60, shatters = 100, climbs = 200 + this.random.nextInt(100), side = 1;

   public Floor12Pendant(EntityType<? extends Floor12Pendant> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "pendant";
   }

   /** Whatever broke it off: it falls, and stops at what is solid. */
   @Override
   protected void act(int act) {
      if (act != FALL && act != CLIMB) {
         this.setNoGravity(false);
         this.noPhysics = false;
      }
      super.act(act);
   }

   /** Lets go of the roof. It comes down on this place of the floor. */
   void drop(double x, double z) {
      this.hangX = this.getX();
      this.hangZ = this.getZ();
      this.fromY = this.getY();
      this.toX = this.wx(x);
      this.toZ = this.wz(z);
      this.setNoGravity(true);
      this.noPhysics = true;
      this.act(FALL);
      double ground = this.groundAt(this.toX, this.toZ);
      this.mark(this.toX, ground, this.toZ, 1.8, DROPS, 1.5F, ORANGE, null);
      this.level().playSound(null, this.toX, ground + 6, this.toZ, SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
   }

   @Override
   protected boolean aloft() {
      return this.act() == FALL || this.up();
   }

   /** Off the ice, on its thread. */
   private boolean up() {
      return this.act() == CLIMB && this.age >= LEAPS;
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != FALL && !this.up();
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || this.act() == FALL;
   }

   @Override
   protected float open() {
      return this.act() == STUCK || this.act() == SHATTER && this.age > BURSTS && this.age < WHOLE ? 1.25F : 1.0F;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.sheds--;
      this.shatters--;
      this.climbs--;
      if (this.gap > 0 && distance < 7) {
         // between its blows it keeps out of reach and goes round
         if (!this.circleRound(hunter, 5.6, 0.16, this.side, 14, Floor12Ice.ANY)) {
            this.side = -this.side;
            this.face(hunter.getX(), hunter.getZ(), 14);
         }
         return;
      }
      boolean there = this.tread(hunter, 3.0, 0.175, 14, Floor12Ice.ANY);
      if (there) {
         this.face(hunter.getX(), hunter.getZ(), 14);
      }
      if (this.gap > 0) {
         return;
      }
      if (this.climbs <= 0 && distance < 18 && this.openAbove(this.fx(), this.fz(), this.fx(), this.fz())) {
         this.act(CLIMB);
      } else if (distance < 3.6 && this.shatters <= 0) {
         this.act(SHATTER);
      } else if (distance < 6.5 && this.sheds <= 0) {
         this.act(SHED);
      } else if (distance < 4.6 && this.off(hunter) < 30) {
         this.act(LANCE);
      }
   }

   @Override
   protected void play(ServerLevel level, int act) {
      switch (act) {
         case FALL -> {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.fromY == 0) {
               // shown for a picture
               this.fromY = this.getY() + 12;
               this.hangX = this.toX = this.getX();
               this.hangZ = this.toZ = this.getZ();
               this.setNoGravity(true);
               this.noPhysics = true;
            }
            double ground = this.groundAt(this.toX, this.toZ), t = Math.clamp((this.age - 17) / (DROPS - 17.0), 0, 1), down = t * t;
            this.setPos(this.hangX + (this.toX - this.hangX) * t, this.fromY + (ground - this.fromY) * down, this.hangZ + (this.toZ - this.hangZ) * t);
            if (this.age % 4 == 0 && this.age < 20) {
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, FloorBlocks.PALE_ICE.get().defaultBlockState()), this.toX, ground + 8, this.toZ, 6, 0.4, 2, 0.4, 0.02);
            }
            if (this.age >= DROPS) {
               this.noPhysics = false;
               this.setNoGravity(false);
               this.setPos(this.toX, ground, this.toZ);
               this.fallDistance = 0;
               this.sound(SoundEvents.ANVIL_LAND, 0.8F, 1.4F);
               this.sound(SoundEvents.GLASS_BREAK, 1.4F, 0.7F);
               this.pane = Floor12Ice.pane(this.fx(), this.fz());
               this.ice().crack(this.pane);
               this.act(STUCK);
            }
         }
         case STUCK -> {
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            if (this.age >= 40) {
               // it pulls itself free, and that is too much for the pane
               this.ice().go(this.pane, false);
               this.pane = -1;
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 0.7F);
               this.done(24);
            }
         }
         case LANCE -> {
            ServerPlayer hunter = this.nearest();
            if (this.age == 1) {
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.7F);
            }
            if (this.age < 11 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 10);
            }
            if (this.age == 16) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, 1.3F);
               for (ServerPlayer one : this.hunters(9)) {
                  Vec3 at = this.before(one);
                  if (at.x > -0.4 && at.x <= 4.8 && Math.abs(at.z) < 0.85 && Math.abs(at.y) < 2.5) {
                     this.blow(one, 1.1F, Fight.blocks(this));
                  }
               }
            }
            if (this.age >= 30) {
               this.done(60);
            }
         }
         case SHED -> {
            if (this.age == 1) {
               this.sheds = 140;
               this.shed();
            }
            if (this.age % 5 == 1 && this.age < 24) {
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 0.7F + this.age * 0.04F);
            }
            if (this.age == 24) {
               this.sound(SoundEvents.GLASS_BREAK, 1.2F, 1.4F);
            }
            if (this.age >= 40) {
               this.done(40);
            }
         }
         case SHATTER -> this.shattering(level);
         case CLIMB -> this.climbing(level);
         default -> this.done(10);
      }
   }

   /** It draws itself together, rings higher and higher, and bursts. What is left is a thin core, until the shards creep home. */
   private void shattering(ServerLevel level) {
      this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      if (this.age == 1) {
         this.shatters = 260;
         double x = this.getX(), y = this.getY(), z = this.getZ(), radius = 3.0 * WIDER;
         this.markExactly(x, y, z, radius, BURSTS - 1, 0, ORANGE, () -> this.frostBurst(x, y, z, radius, 1.2F));
      }
      if (this.age < BURSTS && this.age % 4 == 1) {
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, 0.6F + this.age * 0.05F);
      }
      if (this.age == BURSTS) {
         this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.7F);
         this.sound(SoundEvents.GLASS_BREAK, 1.6F, 1.3F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, FloorBlocks.PALE_ICE.get().defaultBlockState()), this.getX(), this.getY() + 1.6, this.getZ(), 70, 1.2, 0.8, 1.2, 0.35);
         this.ice().crack(Floor12Ice.pane(this.fx(), this.fz()));
      }
      if (this.age > 48 && this.age < WHOLE && this.age % 5 == 0) {
         this.sound(SoundEvents.AMETHYST_CLUSTER_STEP, 1.2F, 0.7F + (this.age - 48) * 0.03F);
      }
      if (this.age >= WHOLE + 6) {
         this.done(40);
      }
   }

   /** Nothing that stands higher than the ice lies between these two places of the floor. */
   private boolean openAbove(double ax, double az, double bx, double bz) {
      double d = Math.hypot(bx - ax, bz - az);
      for (double t = 0; t <= d + 0.5; t += 0.5) {
         double s = d < 0.1 ? 0 : Math.min(1, t / d);
         for (int i = 0; i < 9; i++) {
            byte k = Floor12Ice.kind(ax + (bx - ax) * s + i % 3 - 1, az + (bz - az) * s + i / 3 - 1);
            if (k == Floor12Ice.SOLID || k == Floor12Ice.ROCK || k == Floor12Ice.DECK || k == Floor12Ice.LAND) {
               return false;
            }
         }
      }
      return true;
   }

   /** Up a thread of its own ice, over in one long swing, and down again: the fall gives its own warning. */
   private void climbing(ServerLevel level) {
      if (this.age == 1) {
         this.climbs = 340 + this.random.nextInt(120);
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 0.7F);
      }
      if (this.age < LEAPS) {
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
         return;
      }
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0;
      if (this.age == LEAPS) {
         this.hangX = this.toX = this.getX();
         this.hangZ = this.toZ = this.getZ();
         this.fromY = this.getY();
         this.setNoGravity(true);
         this.noPhysics = true;
         this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 1.6F);
         this.sound(SoundEvents.TRIDENT_THROW.value(), 0.8F, 1.6F);
         return;
      }
      double top = this.wy(HIGH);
      if (this.age <= TOP) {
         double t = (this.age - LEAPS) / (double)(TOP - LEAPS);
         this.setPos(this.hangX, Mth.lerp(t * t * (3 - 2 * t), this.fromY, top), this.hangZ);
         if (this.age == TOP) {
            ServerPlayer hunter = this.nearest();
            if (hunter != null) {
               double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
               double[] to = this.ice().may(x, z, Floor12Ice.ANY) ? new double[] {x, z} : this.ice().nearest(x, z, 10, Floor12Ice.ANY);
               if (to != null && Math.hypot(to[0] - this.fx(), to[1] - this.fz()) < 22 && this.openAbove(this.fx(), this.fz(), to[0], to[1])) {
                  this.toX = this.wx(to[0]);
                  this.toZ = this.wz(to[1]);
               }
            }
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.6F);
         }
         return;
      }
      double t = Math.min(1, (this.age - TOP) / (double)(OVER - TOP)), on = t * t * (3 - 2 * t), far = Math.hypot(this.toX - this.hangX, this.toZ - this.hangZ);
      this.setPos(Mth.lerp(on, this.hangX, this.toX), top - Math.min(2.4, far * 0.25) * Math.sin(Math.PI * on), Mth.lerp(on, this.hangZ, this.toZ));
      if (far > 0.5) {
         this.face(this.toX + (this.toX - this.hangX), this.toZ + (this.toZ - this.hangZ), 12);
      }
      if (this.age == TOP + 10) {
         this.sound(SoundEvents.BREEZE_SLIDE, 0.8F, 1.7F);
      }
      if (this.age >= OVER) {
         double x = this.fx(), z = this.fz();
         if (!this.ice().may(x, z, Floor12Ice.ANY)) {
            // the ice has gone under it meanwhile
            double[] to = this.ice().nearest(x, z, 14, Floor12Ice.ANY);
            if (to != null) {
               x = to[0];
               z = to[1];
            }
         }
         this.drop(x, z);
      }
   }

   /** Five of its small ones, one where the hunter stands, the rest about it with room to stand between them. */
   private void shed() {
      ServerPlayer hunter = this.nearest();
      double[][] at = new double[5][];
      int n = 0;
      if (hunter != null && flat(this.getX(), this.getZ(), hunter) < 6.5) {
         at[n++] = new double[] {hunter.getX(), hunter.getZ()};
      }
      for (int tries = 0; tries < 60 && n < 5; tries++) {
         double a = this.random.nextDouble() * Math.PI * 2, r = 2.4 + this.random.nextDouble() * 4, x = this.getX() + Math.cos(a) * r, z = this.getZ() + Math.sin(a) * r;
         boolean free = Floor12Ice.kind(this.stage.x(x), this.stage.z(z)) != Floor12Ice.SOLID;
         for (int i = 0; i < n; i++) {
            free &= Math.hypot(at[i][0] - x, at[i][1] - z) > 3.7;
         }
         if (free) {
            at[n++] = new double[] {x, z};
         }
      }
      for (int i = 0; i < n; i++) {
         double x = at[i][0], z = at[i][1], fx = this.stage.x(x), fz = this.stage.z(z);
         this.mark(x, this.groundAt(x, z), z, 1.0, 24, 0.7F, ORANGE, () -> this.ice().crack(Floor12Ice.pane(fx, fz)));
         this.stage.prop("drop", fx, Floor12Ice.ground(fx, fz), fz, i * 70, i).passing(44);
      }
   }

   @Override
   protected int dying() {
      return 44;
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      this.setNoGravity(false);
      this.noPhysics = false;
      if (!this.level().isClientSide) {
         this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.6F, 0.6F);
      }
   }
}
