package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Barnacle King (docs/gates/d7-low-tide-court.md, section 8): shut he can hardly be hurt, and he opens only when he strikes. */
public final class GateD7King extends GateLord {
   public static final int SCEPTRE = FIRST, ANCHOR = FIRST + 1, FEAST = FIRST + 2, SPAT = FIRST + 3, WAVE = FIRST + 4, GAPE = FIRST + 5, CALL = FIRST + 6, RISE = FIRST + 7;
   /** Ticks to each blow, and how long each lasts. */
   public static final int SWINGS = 22, SCEPTRE_ENDS = 72, THROWS = 18, LANDS = 30, ANCHOR_ENDS = 110, RAKES = 24, EACH = 20, SNAPS = 84, FEAST_ENDS = 96, SPITS = 24, SPAT_ENDS = 74, SENDS = 40, WAVE_ENDS = 134, GAPES = 90, CALLS = 50, RISES = 70;
   public static final double REACH = 5.4, FAR = 15.0, FALLS = 2.8, CONE = 11.0, CLAPS = 3.2;
   /** What is left of a blow on the shut shell. */
   static final float SHUT = 0.125F;
   private Vec3 under;
   private int waves = 60, shutFor, told, feasts, last;
   private boolean half;

   public GateD7King(EntityType<? extends GateD7King> type, Level level) {
      super(type, level, BossEvent.BossBarColor.PINK);
   }

   @Override
   public String shape() {
      return "king";
   }

   @Override
   protected int waking() {
      return RISES;
   }

   @Override
   protected int turns() {
      return CALLS;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   // ---------------------------------------------------------------- the shell

   /** How far open his shell is, 0 to 1, so many ticks into this: asked by the server for every blow and by the art for his plates. */
   public static double open(int act, double t) {
      double from, to;
      switch (act) {
         case SCEPTRE -> { from = 2; to = 68; }
         case ANCHOR -> { from = 4; to = 105; }
         case FEAST -> { from = 0; to = SNAPS; }
         case SPAT -> { from = 2; to = 70; }
         case WAVE -> { from = 0; to = 130; }
         case GAPE -> { from = -9; to = GAPES - 4; }
         // he shows himself once before it matters
         case WAKE, RISE -> { from = 30; to = 60; }
         case REEL -> { from = -9; to = 14; }
         default -> {
            return 0.0;
         }
      }
      return Math.min(GateD7Tide.smooth((t - from) / 6.0), 1.0 - GateD7Tide.smooth((t - to) / 4.0));
   }

   public boolean open() {
      return open(this.act(), this.age) > 0.45;
   }

   /** Longest of all: hauling at his anchor, or gaping after a parry. */
   private boolean helpless() {
      return this.act() == GAPE || this.act() == ANCHOR && this.age > LANDS;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level() instanceof ServerLevel level && source.getEntity() != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !this.untouched(source)) {
         if (!this.open()) {
            amount *= SHUT;
            if (this.invulnerableTime <= 10) {
               level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 2.6, this.getZ(), 10, 0.7, 0.9, 0.7, 0.15);
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), this.getX(), this.getY() + 2.4, this.getZ(), 6, 0.7, 0.8, 0.7, 0.1);
               this.sound(SoundEvents.SHIELD_BLOCK, 1.2F, 0.6F);
               if (this.told < 3 && source.getEntity() instanceof ServerPlayer player) {
                  this.told++;
                  player.displayClientMessage(Component.translatable("gated7.shut"), true);
               }
            }
         } else if (this.helpless()) {
            amount *= 1.2F;
         }
      }
      return super.hurt(source, amount);
   }

   @Override
   protected boolean canReel() {
      // the shut shell feels nothing; and while the anchor is out of his hand he has to get it back
      return super.canReel() && this.open() && this.act() != ANCHOR && this.act() != WAVE && this.act() != CALL && this.act() != RISE;
   }

   private GateD7Fight fight() {
      return this.stage instanceof GateStage gate ? GateD7Fight.of(gate) : null;
   }

   private boolean lower() {
      return this.half || this.phase() > 1;
   }

   private boolean red() {
      return this.phase() > 1;
   }

   @Override
   protected void act(int act) {
      super.act(act);
      if (act >= FIRST && act != GAPE && act != TURN) {
         this.sound(SoundEvents.TURTLE_EGG_CRACK, 2.0F, 0.5F);
         this.sound(SoundEvents.HONEY_BLOCK_BREAK, 1.6F, 0.5F);
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.waves--;
      this.shutFor = this.act() == REST ? this.shutFor + 1 : 0;
      if (!this.half && this.phases() == 1 && this.act() == REST && this.getHealth() < this.getMaxHealth() * 0.5F) {
         this.half = true;
         if (this.stage instanceof GateStage gate) {
            gate.gate.turned(gate, 2);
         }
         this.act(CALL);
      }
      if (this.tickCount % 26 == 0 && this.act() == REST) {
         this.sound(SoundEvents.TURTLE_SHAMBLE, 1.2F, 0.5F);
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.DRIPSTONE_BLOCK_BREAK, 2.0F, 0.5F);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      boolean hunt = this.stage instanceof GateStage gate && gate.clear == GateRoll.Clear.HUNT;
      this.stalk(hunter, 3.4, distance > 14.0 ? hunt ? 1.6 : 1.3 : 1.0);
      if (this.gap > 0) {
         return;
      }
      if (this.lower() && this.waves <= 0 && distance < 40.0) {
         this.begin(WAVE);
      } else if (distance < 4.6) {
         int pick = this.random.nextInt(10);
         this.begin(this.feasts >= 3 || pick < 3 && this.last != FEAST ? FEAST : pick < 8 || this.last == ANCHOR ? SCEPTRE : ANCHOR);
      } else if (distance < 10.0 && (this.shutFor > 24 || this.random.nextInt(10) == 0)) {
         int pick = this.random.nextInt(10);
         this.begin(pick < 4 && this.last != FEAST ? FEAST : pick < 8 && this.last != ANCHOR ? ANCHOR : SPAT);
      } else if (distance < FAR && this.shutFor > 40) {
         this.begin(this.last == ANCHOR ? SPAT : ANCHOR);
      } else if (distance < 34.0 && this.shutFor > 60) {
         this.begin(SPAT);
      }
   }

   private void begin(int act) {
      this.feasts = act == FEAST ? 0 : this.feasts + 1;
      this.last = act;
      this.act(act);
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == SCEPTRE) {
         this.act(GAPE);
         this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.7F);
         this.sound(SoundEvents.TURTLE_HURT, 2.0F, 0.4F);
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SCEPTRE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.5F);
            }
            if (this.age < 13 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == SWINGS) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.4F);
               this.sound(SoundEvents.CHAIN_HIT, 1.8F, 0.5F);
               this.swing(REACH, 160.0F, 1.0F);
            }
            // a parry may have ended it
            if (this.act() == SCEPTRE && this.age >= SCEPTRE_ENDS) {
               this.done(14);
            }
         }
         case ANCHOR -> this.anchor(level, hunter);
         case FEAST -> this.feast(level, hunter);
         case SPAT -> this.spat(level, hunter);
         case WAVE -> this.wave(level);
         case CALL -> {
            this.beats(level);
            if (this.age >= CALLS) {
               this.waves = 0;
               this.begin(WAVE);
            }
         }
         case GAPE -> {
            if (this.age % 22 == 4) {
               this.sound(SoundEvents.TURTLE_AMBIENT_LAND, 1.8F, 0.5F);
            }
            if (this.age >= GAPES) {
               this.done(16);
            }
         }
         default -> {
            if (this.age >= 60) {
               this.done(16);
            }
         }
      }
   }

   private void anchor(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.under = null;
      }
      if (this.age < THROWS && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 12.0F);
         if (this.age % 6 == 1) {
            this.sound(SoundEvents.CHAIN_FALL, 2.0F, 0.6F + this.age * 0.02F);
         }
      }
      if (this.age == 8) {
         Vec3 to = hunter == null ? this.ahead(6.0) : hunter.position();
         double x = to.x - this.getX(), z = to.z - this.getZ(), d = Math.max(0.1, Math.hypot(x, z)), reach = Math.clamp(d, 3.4, FAR);
         this.under = new Vec3(this.getX() + x / d * reach, this.stage.middle.getY(), this.getZ() + z / d * reach);
         // the thing itself is there from now on; its art flies it and draws the chain back to his hand
         float yaw = (float)Math.toDegrees(Math.atan2(x, -z));
         FloorProp thrown = this.stage.prop("anchor", this.stage.x(this.under.x), 0, this.stage.z(this.under.z), yaw, (int)Math.round(reach * 16));
         thrown.passing(ANCHOR_ENDS - 8 - 6);
         if (this.fight() != null) {
            this.fight().anchor = thrown;
         }
      }
      if (this.under == null) {
         return;
      }
      if (this.age > 8 && this.age < LANDS) {
         this.face(this.under.x, this.under.z, 20.0F);
      }
      if (this.age == THROWS) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.4F);
      }
      if (this.age == LANDS) {
         for (ServerPlayer player : this.hunters(FAR + 8.0)) {
            if (flat(this.under.x, this.under.z, player) <= FALLS && Math.abs(player.getY() - this.under.y) < 2.5) {
               Wounds.add(player, Wounds.Kind.DENT, this, 1);
            }
         }
         Fight.burst(this, this.under.x, this.under.y, this.under.z, FALLS, this.power(1.4F), this.throwing());
         Fx.ring(level, this.under.x, this.under.y + 0.2, this.under.z, GateD7Tide.WARNS);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()), this.under.x, this.under.y + 0.3, this.under.z, 70, 1.4, 0.3, 1.4, 0.25);
         level.playSound(null, this.under.x, this.under.y, this.under.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F);
         level.playSound(null, this.under.x, this.under.y, this.under.z, SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.4F);
      }
      // it has stuck, and he hauls at it
      if (this.age > LANDS && this.age < 100 && (this.age - LANDS) % 18 == 0) {
         this.sound(SoundEvents.CHAIN_STEP, 2.4F, 0.4F);
         this.sound(SoundEvents.TURTLE_AMBIENT_LAND, 1.4F, 0.4F);
      }
      if (this.age == 102) {
         this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.6F);
      }
      if (this.age >= ANCHOR_ENDS) {
         this.done(18);
      }
   }

   private void feast(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.AMBIENT_UNDERWATER_EXIT, 2.0F, 0.6F);
      }
      if (this.age < 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
      }
      for (int i = 0; i < 3; i++) {
         if (this.age == RAKES + i * EACH) {
            this.sound(SoundEvents.FISHING_BOBBER_RETRIEVE, 2.0F, 0.4F);
            this.sound(SoundEvents.PLAYER_SPLASH, 1.4F, 0.6F);
            for (ServerPlayer player : this.hunters(CONE + 3.0)) {
               double d = flat(this.getX(), this.getZ(), player);
               if (d <= CONE + 0.3 && this.off(player) <= 38.0F && Math.abs(player.getY() - this.getY()) < 3.0 && this.burnt(player, 0.4F) && d > 2.4) {
                  // towards him: thrown away from a point behind them
                  Vec3 behind = player.position().add(player.position().subtract(this.position()).normalize());
                  Fight.throwBack(player, behind.x, behind.z, Math.min(4.0, d - 1.8), 0.28);
               }
            }
            Vec3 at = this.ahead(6.0);
            level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.4, at.z, 40, 2.4, 0.3, 2.4, 0.1);
         }
      }
      if (this.age == SNAPS - 14) {
         this.sound(SoundEvents.TURTLE_EGG_CRACK, 2.4F, 0.4F);
      }
      if (this.age == SNAPS) {
         this.sound(SoundEvents.TURTLE_EGG_BREAK, 2.4F, 0.4F);
         this.sound(SoundEvents.SHIELD_BLOCK, 1.6F, 0.4F);
         for (ServerPlayer player : this.hunters(CLAPS + 4.0)) {
            if (flat(this.getX(), this.getZ(), player) <= CLAPS + 0.2 && this.off(player) <= 60.0F && Math.abs(player.getY() - this.getY()) < 3.0 && this.burnt(player, 1.1F)) {
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
               Fight.throwBack(player, this.getX(), this.getZ(), 5.0, 0.4);
            }
         }
      }
      if (this.age >= FEAST_ENDS) {
         this.done(18);
      }
   }

   private void spat(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.LLAMA_ANGRY, 1.6F, 0.4F);
      }
      if (this.age < SPITS && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age == SPITS) {
         this.sound(SoundEvents.LLAMA_SPIT, 2.4F, 0.5F);
         Vec3 from = this.position().add(0.0, 4.6, 0.0);
         java.util.List<ServerPlayer> near = this.hunters(36.0);
         int all = this.red() ? 8 : 5;
         for (int i = 0; i < all; i++) {
            Vec3 to;
            if (i < near.size()) {
               to = near.get(i).position();
            } else {
               Vec3 round = near.isEmpty() ? this.ahead(7.0) : near.get(i % near.size()).position();
               double a = i * 2.39996 + this.tickCount, r = 2.6 + this.random.nextDouble() * 2.6;
               to = round.add(Math.cos(a) * r, 0.0, Math.sin(a) * r);
            }
            to = new Vec3(to.x, this.stage.middle.getY(), to.z);
            Hurled thing = Fight.hurl(this, from, to, Blocks.CALCITE.defaultBlockState(), 0.6F, this.power(0.5F), 1.2);
            thing.landed = at -> {
               GateD7Fight fight = this.fight();
               if (fight != null && this.isAlive()) {
                  fight.cone(this, this.stage.x(at.x), this.stage.z(at.z));
               }
            };
         }
      }
      if (this.age >= SPAT_ENDS) {
         this.done(14);
      }
   }

   private void wave(ServerLevel level) {
      GateD7Fight fight = this.fight();
      if (this.age == 1) {
         this.stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(6).value(), -3, 8, -28, 4.0F, 0.5F);
         if (fight != null) {
            fight.send(false, SENDS);
            if (this.red()) {
               fight.send(true, SENDS + 50);
            }
         }
      }
      // into the wind, both hands on the anchor
      this.face(this.getX(), this.getZ() - 10.0, 8.0F);
      if (this.age == 6 || this.age == 16) {
         this.sound(SoundEvents.ANVIL_LAND, 0.9F, 0.4F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SANDSTONE.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), 30, 1.0, 0.1, 1.0, 0.2);
      }
      if (this.age == 20) {
         this.stage.sound(SoundEvents.AMBIENT_UNDERWATER_ENTER, 0, 0, -36, 4.0F, 0.5F);
      }
      if (this.age >= WAVE_ENDS) {
         this.waves = this.red() ? 420 : 500;
         this.done(16);
      }
   }

   /** Three blows of the anchor on the sand. */
   private void beats(ServerLevel level) {
      if (this.age == 10 || this.age == 24 || this.age == 38) {
         this.sound(SoundEvents.ANVIL_LAND, 1.2F, 0.4F);
         this.sound(SoundEvents.SAND_BREAK, 2.4F, 0.4F);
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.2, this.getZ(), 60, 2.4, 0.1, 2.4, 0.2);
      }
      if (this.age == 38) {
         for (ServerPlayer one : this.hunters(5.0)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
         }
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.beats(level);
      if (this.age == CALLS - 1) {
         this.waves = 0;
      }
   }
}
