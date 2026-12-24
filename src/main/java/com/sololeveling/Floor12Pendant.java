package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** One of the icicles. It falls once, on a hunter, stands stuck by its point, and then walks on three thin legs. */
public final class Floor12Pendant extends Floor12Mob {
   public static final int FALL = FIRST, STUCK = FIRST + 1, LANCE = FIRST + 2, SHED = FIRST + 3;
   public static final int DROPS = 26;
   private double fromY, toX, toZ, hangX, hangZ;
   private int pane = -1, sheds = 60;

   public Floor12Pendant(EntityType<? extends Floor12Pendant> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "pendant";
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
      this.mark(this.toX, ground, this.toZ, 1.8, DROPS, 1.6F, ORANGE, null);
      this.level().playSound(null, this.toX, ground + 6, this.toZ, SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
   }

   @Override
   protected boolean aloft() {
      return this.act() == FALL;
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != FALL;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || this.act() == FALL;
   }

   @Override
   protected float open() {
      return this.act() == STUCK ? 1.25F : 1.0F;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.sheds > 0) {
         this.sheds--;
      }
      boolean there = this.tread(hunter, 3.0, 0.175, 14, Floor12Ice.ANY);
      if (there) {
         this.face(hunter.getX(), hunter.getZ(), 14);
      }
      if (this.gap > 0) {
         return;
      }
      if (distance < 6.5 && this.sheds <= 0) {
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
                     this.blow(one, 1.1F, 1.2);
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
         default -> this.done(10);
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
         double a = this.random.nextDouble() * Math.PI * 2, r = 2 + this.random.nextDouble() * 4, x = this.getX() + Math.cos(a) * r, z = this.getZ() + Math.sin(a) * r;
         boolean free = Floor12Ice.kind(this.stage.x(x), this.stage.z(z)) != Floor12Ice.SOLID;
         for (int i = 0; i < n; i++) {
            free &= Math.hypot(at[i][0] - x, at[i][1] - z) > 3.0;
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
      if (!this.level().isClientSide) {
         this.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.6F, 0.6F);
      }
   }
}
