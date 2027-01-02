package com.huntercampaign;

import com.sololeveling.Combat;
import com.sololeveling.Fx;
import com.sololeveling.Mobs;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Ruddock, who takes the toll. Twice in chapter 1: in the square he puts the hunter down with one blow, whatever they do; in
 * the pit that same step-and-cut can be read, dodged and parried. He never dies here: beaten, he goes down on his knees.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Ruddock extends Monster {
   // what he is at; the model reads it with the ticks since it began
   public static final int STAND = 0, WIND = 1, DASH = 2, REST = 3, CUT = 4, BACKCUT = 5, ROPE = 6, OPEN = 7, REEL = 8, KNEEL = 9, READ = 10, BLOW = 11;
   static final int TOLL = 1, WAITING = 2, FIGHT = 3, BEATEN = 4;
   /** Ticks from the first sign of the dash to the dash, in the first two parts of the fight and in the last. */
   static final int SIGN = 17, WILD_SIGN = 12;
   public static final int CUT_AT = 14;
   static final int SLATE_TICKS = 38, BREATH = 24;
   /** What his blows take of a hunter's whole health, before armour. */
   static final float DASH_SHARE = 0.32F, CUT_SHARE = 0.15F, SLATE_SHARE = 0.36F;
   /** What a blow on him counts while he stands open, and while he does not: he is beaten by reading him. */
   static final float OPEN_COUNTS = 1.4F, CLOSED_COUNTS = 0.4F;
   private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Ruddock.class, EntityDataSerializers.INT);
   private static final Map<UUID, Ruddock> FIGHTS = new HashMap<>();
   private static final Map<UUID, Long> LYING = new HashMap<>();
   private static final List<Later> LATER = new ArrayList<>();
   private static float share;
   private static int thaw = -1;

   private record Later(int tick, UUID hunter, String who, String talk, String occasion) {
   }

   private record Slate(Vec3 at, int lands) {
   }

   private final ServerBossEvent bar = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
   private final List<Slate> slates = new ArrayList<>();
   private int mode, actStart, part, dashes, sinceRope, alone;
   private boolean struck, talked, opened;
   private UUID hunter;
   private Vec3 aim = Vec3.ZERO, home, back;
   private String lastBlow = "";

   public Ruddock(EntityType<? extends Ruddock> type, Level level) {
      super(type, level);
      this.setPersistenceRequired();
      this.xpReward = 0;
   }

   public static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 80.0).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.FOLLOW_RANGE, 48.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.STEP_HEIGHT, 1.1);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACT, STAND);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (ACT.equals(key) && this.level().isClientSide) {
         this.actStart = this.tickCount;
      }
   }

   public int act() {
      return this.entityData.get(ACT);
   }

   public float since(float partial) {
      return this.tickCount - this.actStart + partial;
   }

   private void act(int act) {
      // the same one twice running must reach the client as a new one
      this.entityData.set(ACT, act, true);
      this.actStart = this.tickCount;
      this.struck = false;
   }

   /** For pictures only. */
   public void pose(int act) {
      this.setNoAi(true);
      this.act(act);
   }

   public boolean fights() {
      return this.mode == FIGHT;
   }

   int part() {
      return this.part;
   }

   int mode() {
      return this.mode;
   }

   // ---------------------------------------------------------------- the two scenes

   private static Ruddock make(ServerPlayer hunter, Vec3 at, int mode) {
      Ruddock one = new Ruddock(Campaign.RUDDOCK.get(), hunter.serverLevel());
      one.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
      one.face(hunter.position());
      one.mode = mode;
      one.hunter = hunter.getUUID();
      one.home = at;
      hunter.serverLevel().addFreshEntity(one);
      Mobs.setLevel(one, 14);
      return one;
   }

   /** Scene 4: he comes up to the hunter, asks, and strikes once. Ends the step "toll" by himself. */
   public static Ruddock toll(ServerPlayer hunter, Vec3 from) {
      return make(hunter, from, TOLL);
   }

   /** Scene 9: he waits here until the hunter comes near. Where the hunter stands now they wake again after a fall. */
   public static Ruddock pit(ServerPlayer hunter, Vec3 at) {
      Ruddock one = make(hunter, at, WAITING);
      one.back = hunter.position();
      one.part = Math.min(3, Ease.reached(hunter)); // left in the middle of it: on from there
      if (one.part > 1) {
         one.setHealth(one.getMaxHealth() * (one.part == 2 ? 0.66F : 0.33F));
      }
      return one;
   }

   private ServerPlayer hunter() {
      ServerPlayer one = this.hunter == null ? null : this.level().getServer().getPlayerList().getPlayer(this.hunter);
      if (one == null && this.hunter != null && this.level().getPlayerByUUID(this.hunter) instanceof ServerPlayer here) {
         one = here;
      }
      return one != null && one.level() == this.level() && one.isAlive() && !one.isSpectator() ? one : null;
   }

   private void face(Vec3 to) {
      float yaw = (float)Math.toDegrees(Math.atan2(to.z - this.getZ(), to.x - this.getX())) - 90.0F;
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   private void turn(Vec3 to) {
      float yaw = (float)Math.toDegrees(Math.atan2(to.z - this.getZ(), to.x - this.getX())) - 90.0F;
      yaw = Mth.approachDegrees(this.getYRot(), yaw, 24.0F);
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   private void sound(SoundEvent what, float loud, float pitch) {
      this.level().playSound(null, this.getX(), this.getY(), this.getZ(), what, SoundSource.HOSTILE, loud, pitch);
   }

   public static void say(ServerPlayer hunter, String who, String talk, String occasion, int in) {
      LATER.add(new Later(hunter.server.getTickCount() + in, hunter.getUUID(), who, talk, occasion));
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      ServerPlayer one = this.hunter();
      if (one == null || one.distanceToSqr(this) > 64.0 * 64.0) {
         if (++this.alone > 100) {
            this.alone = 0;
            if (this.mode == TOLL) {
               this.discard(); // the scene begins again when the hunter is back
            } else if (this.mode == FIGHT) {
               this.again();
            }
         }
         return;
      }
      this.alone = 0;
      switch (this.mode) {
         case TOLL -> this.tollTick(one);
         case WAITING -> {
            this.turn(one.position());
            if (this.tickCount - this.actStart > 40 && one.distanceToSqr(this) < 81.0) {
               this.begin(one);
            }
         }
         case FIGHT -> this.fightTick(one);
         default -> this.getNavigation().stop();
      }
   }

   private void tollTick(ServerPlayer one) {
      int since = this.tickCount - this.actStart;
      switch (this.act()) {
         case STAND -> {
            this.turn(one.position());
            if (this.talked) {
               // whatever was answered, or nothing at all
               if (!Talk.talking(one) && since > 12) {
                  this.blow(one);
               }
            } else if (this.distanceToSqr(one) < 12.0) {
               this.getNavigation().stop();
               this.talked = true;
               this.act(STAND);
               Talk.open(one, this, "toll");
            } else {
               this.getNavigation().moveTo(one, 0.75);
            }
         }
         case BLOW -> {
            if (since == 5) {
               Vec3 from = this.position(), to = one.position().subtract(from).multiply(1.0, 0.0, 1.0);
               Vec3 by = to.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : to.normalize();
               Vec3 at = one.position().subtract(by.scale(1.3));
               if (this.level().noCollision(this, this.getBoundingBox().move(at.subtract(from)))) {
                  this.teleportTo(at.x, at.y, at.z);
               }
               this.felled(one, by);
            } else if (since == 46) {
               this.act(READ);
               say(one, "Ruddock", "ruddock", "too", 34);
               say(one, "Ruddock", "ruddock", "come", 120);
               say(one, "Tess", "tess", "toll", 250);
            }
         }
         case READ -> {
            if (since > 30) {
               this.turn(one.position()); // he reads it first, then looks at you
            }
            if (since > 200) {
               this.home = this.position().add(this.position().subtract(one.position()).multiply(1.0, 0.0, 1.0).normalize().scale(30.0));
               this.act(REST);
               Steps.done(one, "toll");
            }
         }
         default -> {
            this.getNavigation().moveTo(this.home.x, this.home.y, this.home.z, 0.8);
            if (since > 200 || this.distanceToSqr(one) > 24.0 * 24.0) {
               this.discard();
            }
         }
      }
   }

   private void blow(ServerPlayer one) {
      Talk.close(one);
      this.getNavigation().stop();
      this.face(one.position());
      this.act(BLOW);
   }

   /** The one blow: no dodge, no parry, no armour; half a heart is left, and nothing else may take it. */
   private void felled(ServerPlayer one, Vec3 by) {
      ServerLevel level = (ServerLevel)this.level();
      one.setHealth(Math.min(one.getHealth(), 1.0F));
      one.connection.send(new ClientboundHurtAnimationPacket(one));
      one.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 4, false, false, false));
      one.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 9, false, false, false));
      one.push(by.x * 0.7, 0.25, by.z * 0.7);
      one.hurtMarked = true;
      one.setForcedPose(Pose.SWIMMING);
      LYING.put(one.getUUID(), level.getGameTime() + 90);
      Steps.fell(one, 90);
      Fx.slash(level, one.getX(), one.getY() + 1.1, one.getZ(), 10, 0.5, 0xE8EEF2);
      this.sound(SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.6F);
      this.sound(SoundEvents.ANVIL_LAND, 0.35F, 0.5F);
   }

   // ---------------------------------------------------------------- the fight

   private void begin(ServerPlayer one) {
      this.mode = FIGHT;
      this.part = Math.max(1, this.part);
      this.dashes = 0;
      this.sinceRope = 0;
      this.opened = false;
      FIGHTS.put(one.getUUID(), this);
      this.bar.addPlayer(one);
      if (Story.of(one).get("ruddock.met").isEmpty()) {
         Story.of(one).set("ruddock.met", "yes");
         Steps.card(one, "WHO HEARD IT FIRST", "RUDDOCK");
         say(one, "Ruddock", "ruddock", "came", 90);
         say(one, "Ruddock", "ruddock", "mine", 170);
         this.act(REST);
         this.actStart += 230; // he talks first; a blow cuts him short
      } else {
         this.act(REST);
      }
   }

   /** Back to where he stood until the hunter comes; the part that was reached stays reached. */
   private void again() {
      if (this.hunter != null) {
         FIGHTS.remove(this.hunter);
      }
      this.bar.removeAllPlayers();
      this.slates.clear();
      this.mode = WAITING;
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      if (this.home != null) {
         this.teleportTo(this.home.x, this.home.y, this.home.z);
      }
      this.setHealth(this.getMaxHealth() * (this.part <= 1 ? 1.0F : this.part == 2 ? 0.66F : 0.33F));
      this.act(STAND);
   }

   private void fightTick(ServerPlayer one) {
      int since = this.tickCount - this.actStart, act = this.act();
      this.bar.setProgress(this.getHealth() / this.getMaxHealth());
      this.sinceRope++;
      for (Slate slate : List.copyOf(this.slates)) { // a copy: one that brings the hunter down ends the fight, and clears them all
         if (this.slateTick(slate, one)) {
            this.slates.remove(slate);
         }
      }
      if (this.mode != FIGHT) {
         return;
      }
      float left = this.getHealth() / this.getMaxHealth();
      int now = left > 0.66F ? 1 : left > 0.33F ? 2 : 3;
      if (now > this.part && act != DASH) {
         this.part = now;
         Ease.reach(one, now);
         this.sinceRope = 200;

         this.dashes = 0;
         this.act(now == 2 ? ROPE : READ);
         say(one, "Ruddock", "ruddock", now == 2 ? "ropes" : "window", 5);
         return;
      }
      if (Combat.staggered(this) && act != REEL && act != OPEN) {
         this.act(REEL);
         return;
      }
      double far = this.distanceTo(one);
      boolean wild = this.part == 3;
      switch (act) {
         case STAND -> {
            this.turn(one.position());
            if (!this.opened && far < 10.5 && since > 6) {
               this.opened = true; // the step from the square comes first: it must be seen before anything else
               this.wind();
            } else if (since > 2 && far < 2.9 && this.opened) {
               this.getNavigation().stop();
               this.act(CUT);
            } else if (far > 4.5 && far < 10.5 && since > (wild ? 2 : 16) && this.getSensing().hasLineOfSight(one)) {
               this.wind();
            } else if (this.part == 2 && this.sinceRope > 130) {
               this.act(ROPE);
            } else if (far > 4.5 && far < 10.5 && since <= 50) {
               this.getNavigation().stop(); // stands and measures
            } else if (since > 50 && far < 10.5) {
               this.wind();
            } else {
               this.getNavigation().moveTo(one, far > 10.0 ? 1.5 : 1.05);
            }
         }
         case WIND -> {
            int sign = wild ? WILD_SIGN : SIGN;
            this.getNavigation().stop();
            if (since < sign - 4) {
               this.turn(one.position());
               this.aim = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            }
            if (since == sign - 6) {
               // the last sign before he comes: a glint and a scrape
               Vec3 hand = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot() + 60.0F).scale(0.5)).add(0.0, 0.9, 0.0);
               Fx.slash((ServerLevel)this.level(), hand.x, hand.y, hand.z, 3, 0.15, 0xFFFFFF);
               this.sound(SoundEvents.TRIDENT_RETURN, 0.9F, 1.7F);
            }
            if (since >= sign) {
               this.aim = this.aim.lengthSqr() < 0.01 ? this.getLookAngle() : this.aim;
               this.act(DASH);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
            }
         }
         case DASH -> {
            Vec3 by = this.aim.normalize();
            this.setDeltaMovement(by.x * 1.25, this.getDeltaMovement().y, by.z * 1.25);
            ((ServerLevel)this.level()).sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.8, this.getZ(), 6, 0.2, 0.5, 0.2, 0.0);
            if (!this.struck && one.getBoundingBox().inflate(0.75, 0.3, 0.75).intersects(this.getBoundingBox())) {
               this.strike(one, DASH_SHARE, "dash");
               this.setDeltaMovement(by.x * 0.2, 0.0, by.z * 0.2);
            }
            if (since >= 7 && this.act() == DASH) {
               this.dashes++;
               if (wild && this.dashes >= 3) {
                  this.dashes = 0;
                  this.act(OPEN);
                  say(one, "Ruddock", "ruddock", "open", 4);
               } else {
                  this.act(REST);
               }
            }
         }
         case REST -> {
            if (since > (wild ? 7 : 22)) {
               this.act(STAND);
            }
         }
         case CUT, BACKCUT -> {
            if (since < CUT_AT - 3) {
               this.turn(one.position());
            }
            if (since == CUT_AT && !this.struck) {
               Vec3 to = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, act == CUT ? 1.0F : 1.15F);
               if (far < 3.0 && (to.lengthSqr() < 0.3 || to.normalize().dot(Vec3.directionFromRotation(0.0F, this.getYRot())) > 0.35)) {
                  this.strike(one, CUT_SHARE, "cut");
               }
            }
            if (this.act() == act && since >= CUT_AT + 6) {
               this.act(act == CUT && far < 4.0 ? BACKCUT : REST);
            }
         }
         case ROPE -> {
            this.getNavigation().stop();
            this.turn(one.position());
            if (since == 14) {
               this.sinceRope = 0;
               this.sound(SoundEvents.SHEEP_SHEAR, 1.2F, 0.6F);
               this.drop(one.position().add(one.getDeltaMovement().multiply(8.0, 0.0, 8.0)));
               if (Company.tess(one) != null) {
                  Company.says(one, "slate");
               }
            }
            if (since > 22) {
               this.act(STAND);
            }
         }
         case READ -> {
            if (since > 34) {
               this.act(STAND);
            }
         }
         case OPEN -> {
            if (since > 55) {
               this.act(STAND);
            }
         }
         case REEL -> {
            if (since > 45 && !Combat.staggered(this)) {
               this.act(STAND);
            }
         }
         default -> this.act(STAND);
      }
   }

   private void wind() {
      this.getNavigation().stop();
      this.act(WIND);
   }

   /** One blow, one try: dodged, parried or taken. */
   private void strike(ServerPlayer one, float much, String what) {
      this.struck = true;
      String before = this.lastBlow;
      this.lastBlow = what;
      boolean ready = Sys.data(one).time("parry.until") >= this.level().getGameTime();
      share = much;
      one.invulnerableTime = 0;
      boolean took = one.hurt(this.damageSources().mobAttack(this), 6.0F);
      share = 0.0F;
      if (took) {
         return;
      }
      this.lastBlow = before;
      if (ready && Sys.data(one).time("parry.until") == 0L) {
         this.parried(one, what);
      }
   }

   private void parried(ServerPlayer one, String what) {
      if (what.equals("dash")) {
         this.dashes = 0;
         this.act(REEL);
         if (Story.of(one).get("ruddock.parried").isEmpty()) {
            // the blow from the square, stopped: everything holds its breath
            Story.of(one).set("ruddock.parried", "yes");
            one.server.tickRateManager().setFrozen(true);
            thaw = one.server.getTickCount() + BREATH;
            this.sound(SoundEvents.BELL_RESONATE, 1.0F, 0.7F);
            say(one, "Ruddock", "ruddock", "parried", BREATH + 6);
         }
      } else {
         this.act(REST);
      }
   }

   // ---------------------------------------------------------------- the slate

   private static final BlockState[] LOAD = {Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState()};

   void drop(Vec3 over) {
      // onto the ground under it
      BlockPos p = BlockPos.containing(over.x, this.getY() + 2.0, over.z);
      for (int i = 0; i < 6 && this.level().getBlockState(p.below()).getCollisionShape(this.level(), p.below()).isEmpty(); i++) {
         p = p.below();
      }
      this.slates.add(new Slate(new Vec3(over.x, p.getY(), over.z), this.tickCount + SLATE_TICKS));
   }

   /** True once it has come down. */
   private boolean slateTick(Slate slate, ServerPlayer one) {
      ServerLevel level = (ServerLevel)this.level();
      Vec3 at = slate.at;
      int left = slate.lands - this.tickCount;
      if (left > 0) {
         if (left % 6 == 0) {
            Fx.ring(level, at.x, at.y + 0.1, at.z, left > 14 ? 0xC9A25A : 0xE0502E);
            level.playSound(null, at.x, at.y + 6.0, at.z, SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 0.8F, 0.7F);
         }
         if (left == 19) {
            for (int i = 0; i < 9; i++) {
               BlockPos p = BlockPos.containing(at.x + i % 3 - 1, at.y + 7.0 + (i * 7 % 3) * 0.5, at.z + i / 3 - 1);
               if (level.getBlockState(p).isAir()) {
                  FallingBlockEntity.fall(level, p, LOAD[i % LOAD.length]).disableDrop();
               }
            }
         }
         return false;
      }
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE_TILES.defaultBlockState()), at.x, at.y + 0.3, at.z, 90, 1.1, 0.3, 1.1, 0.15);
      level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.2, at.z, 14, 1.0, 0.1, 1.0, 0.02);
      level.playSound(null, at.x, at.y, at.z, SoundEvents.DEEPSLATE_TILES_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
      level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.5F, 0.5F);
      if (under(one.position(), at)) {
         this.lastBlow = "slate";
         share = SLATE_SHARE;
         one.invulnerableTime = 0;
         one.hurt(this.damageSources().fallingBlock(null), 6.0F);
         share = 0.0F;
      }
      if (under(this.position(), at) && this.mode == FIGHT) {
         this.setHealth(Math.max(1.0F, this.getHealth() - this.getMaxHealth() * 0.1F));
         this.act(REEL);
         say(one, "Ruddock", "ruddock", "under", 2);
      }
      return true;
   }

   private static boolean under(Vec3 who, Vec3 at) {
      return who.subtract(at).horizontalDistanceSqr() < 4.4 && Math.abs(who.y - at.y) < 2.5;
   }

   // ---------------------------------------------------------------- what reaches him

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      if (this.mode == TOLL && this.act() == STAND && source.getEntity() instanceof ServerPlayer one && one.getUUID().equals(this.hunter)) {
         this.talked = true;
         this.blow(one); // it makes no difference
         return false;
      }
      if (this.mode == WAITING && source.getEntity() instanceof ServerPlayer one && one.getUUID().equals(this.hunter)) {
         this.begin(one);
      }
      if (this.mode != FIGHT || source.getEntity() == null) {
         return false;
      }
      if (this.act() == REST && this.actStart > this.tickCount) {
         this.act(STAND);
      }
      return super.hurt(source, amount * (this.act() == OPEN || this.act() == REEL ? OPEN_COUNTS : CLOSED_COUNTS));
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   private void beaten(ServerPlayer one) {
      this.mode = BEATEN;
      FIGHTS.remove(one.getUUID());
      this.bar.removeAllPlayers();
      this.slates.clear();
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.act(KNEEL);
      Steps.done(one, "ruddock");
      say(one, "", "ruddock", "", 50); // the talk of the beaten, once the dust is down
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDamage(LivingDamageEvent.Pre event) {
      if (share > 0.0F && event.getEntity() instanceof ServerPlayer one) {
         event.setNewDamage(Ease.blow(one, share));
      }
      if (event.getEntity() instanceof Ruddock he && he.mode == FIGHT && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         float most = Math.min(event.getNewDamage(), he.getMaxHealth() * 0.15F);
         ServerPlayer one = he.hunter();
         if (he.getHealth() - most <= 1.0F && one != null) {
            most = Math.max(0.0F, he.getHealth() - 1.0F);
            he.beaten(one);
         }
         event.setNewDamage(most);
      }
   }

   /** Nobody dies at Ruddock's: the hunter wakes where they came down, and he stands there again. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer one) || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      Ruddock he = FIGHTS.get(one.getUUID());
      if (he == null || he.isRemoved() || he.level() != one.level() || he.back == null) {
         return;
      }
      event.setCanceled(true);
      one.setHealth(one.getMaxHealth());
      one.removeAllEffects();
      one.clearFire();
      one.fallDistance = 0.0F;
      one.setDeltaMovement(Vec3.ZERO);
      one.teleportTo(he.back.x, he.back.y, he.back.z);
      Story story = Story.of(one);
      int falls = story.number("ruddock.falls") + 1;
      story.set("ruddock.falls", String.valueOf(falls));
      String by = he.lastBlow;
      he.again();
      Steps.fell(one, 30);
      say(one, "Tess", "tess", falls <= 5 ? "fell" + falls : "fell", 40);
      if (!by.isEmpty()) {
         say(one, "Tess", "tess", "by." + by, 130);
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      MinecraftServer server = event.getServer();
      int now = server.getTickCount();
      if (thaw >= 0 && now >= thaw) {
         thaw = -1;
         server.tickRateManager().setFrozen(false);
      }
      for (Later later : List.copyOf(LATER)) {
         if (now < later.tick) {
            continue;
         }
         LATER.remove(later);
         ServerPlayer one = player(server, later.hunter);
         if (one == null) {
            continue;
         }
         if (later.occasion.isEmpty()) {
            Talk.open(one, one.serverLevel().getEntitiesOfClass(Ruddock.class, one.getBoundingBox().inflate(32.0)).stream().findFirst().orElse(null), later.talk);
         } else {
            Talk.passing(one, later.who, later.talk, later.occasion);
         }
      }
      LYING.entrySet().removeIf(lying -> {
         ServerPlayer one = player(server, lying.getKey());
         if (one != null && one.level().getGameTime() < lying.getValue()) {
            return false;
         }
         if (one != null) {
            one.setForcedPose(null);
         }
         return true;
      });
   }

   private static ServerPlayer player(MinecraftServer server, UUID id) {
      ServerPlayer one = server.getPlayerList().getPlayer(id);
      return one != null ? one : server.overworld().getPlayerByUUID(id) instanceof ServerPlayer here ? here : null;
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      UUID id = event.getEntity().getUUID();
      LATER.removeIf(later -> later.hunter.equals(id));
      LYING.remove(id);
      Ruddock he = FIGHTS.remove(id);
      if (he != null) {
         he.again();
      }
      if (thaw >= 0 && event.getEntity().getServer() != null) {
         thaw = -1;
         event.getEntity().getServer().tickRateManager().setFrozen(false);
      }
   }

   @Override
   public void remove(RemovalReason reason) {
      this.bar.removeAllPlayers();
      super.remove(reason);
   }

   // ---------------------------------------------------------------- kept

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Mode", this.mode == FIGHT ? WAITING : this.mode); // a fight left halfway begins again
      if (this.hunter != null) {
         tag.putUUID("Hunter", this.hunter);
      }
      for (Map.Entry<String, Vec3> e : Map.of("Home", this.home == null ? Vec3.ZERO : this.home, "Back", this.back == null ? Vec3.ZERO : this.back).entrySet()) {
         tag.putDouble(e.getKey() + "X", e.getValue().x);
         tag.putDouble(e.getKey() + "Y", e.getValue().y);
         tag.putDouble(e.getKey() + "Z", e.getValue().z);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.mode = tag.getInt("Mode");
      this.hunter = tag.hasUUID("Hunter") ? tag.getUUID("Hunter") : null;
      Vec3 home = new Vec3(tag.getDouble("HomeX"), tag.getDouble("HomeY"), tag.getDouble("HomeZ")), back = new Vec3(tag.getDouble("BackX"), tag.getDouble("BackY"), tag.getDouble("BackZ"));
      this.home = home.equals(Vec3.ZERO) ? null : home;
      this.back = back.equals(Vec3.ZERO) ? null : back;
      if (this.mode == WAITING) {
         this.setHealth(this.getMaxHealth());
      }
      this.act(this.mode == BEATEN ? KNEEL : STAND);
   }
}
