package com.huntercampaign.chapters;

import static com.huntercampaign.chapters.Chapter5Acts.*;

import com.huntercampaign.Campaign;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.places.Spots;
import com.sololeveling.Fx;
import com.sololeveling.Mobs;
import com.sololeveling.Sys;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * What answers in the fog (docs/campaign/CHAPTER-5.md, scene 7). Blind and very tall, it says back what it has heard and waits for
 * somebody to come nearer. Each of its blows has a sound of its own, and every sound is also sent as a sign that can be seen
 * ({@link Chapter5Net}). It does not walk as the game's monsters do: it goes where the fight wants it, through the water.
 */
public final class Chapter5Bird extends Monster {
   public static final int LEVEL = 84;
   public static final float SCALE = 1.25F;
   /** From its legs to where the beak meets the ground, in blocks. */
   public static final double REACH = 3.9;
   static final float KICK_SHARE = 0.22F, BEAK_SHARE = 0.30F, RUN_SHARE = 0.36F, STAMP_SHARE = 0.36F;
   /** The most one blow takes of it: as it stands, and while it is open; and all blows of one opening together. */
   static final float MOST = 0.008F, OPEN_MOST = 0.038F, OPENING = 0.19F;
   static final int WAITING = 0, FIGHT = 1, OVER = 2;
   static final int SPEAKS = 46, CALLS = 46, FOLLOWS = 46;
   /** From when it has chosen its spot (7, and 5) there is time for a step: the foot, and the beak drawn back. */
   static final int KICK_AT = 20, DRAWS = 17;
   private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Chapter5Bird.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> BELLED = SynchedEntityData.defineId(Chapter5Bird.class, EntityDataSerializers.BOOLEAN);
   /** Counts the strokes of iron that show it; and whether its throat is lit. */
   private static final EntityDataAccessor<Integer> STRUCK = SynchedEntityData.defineId(Chapter5Bird.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> LIT = SynchedEntityData.defineId(Chapter5Bird.class, EntityDataSerializers.BOOLEAN);
   public static DeferredHolder<EntityType<?>, EntityType<Chapter5Bird>> TYPE;
   private static final Map<UUID, Chapter5Bird> FIGHTS = new HashMap<>();
   private static float share;
   /** What it does in each part, one after the other. */
   private static final int[][] TURNS = {{CIRCLE, SPEAK, CIRCLE, SPEAK}, {CALL, SPEAK, ABOVE, CIRCLE, SPEAK, CALL}, {ABOVE, SPEAK, CALL, SPEAK, ABOVE, CALL}};

   private final ServerBossEvent bar = new ServerBossEvent(Component.literal("What Answers"), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_6);
   private int mode, actStart, part = 1, turn, gap, alone, ashore, way = 1, ironAt, litAt = -1000, voice;
   private boolean hit, spoke, missed;
   private float taken;
   private UUID hunter;
   private Vec3 head, aim = Vec3.ZERO;
   private String lastBlow = "";
   /** Client: when it was last shown by iron, and when its throat was lit. */
   public int shownAt = -1000, litSince = -1000;

   public Chapter5Bird(EntityType<? extends Chapter5Bird> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setPersistenceRequired();
      this.xpReward = 0;
   }

   static void init(IEventBus bus) {
      TYPE = Campaign.TYPES.register("c5_answers", () -> EntityType.Builder.of(Chapter5Bird::new, MobCategory.MISC).sized(3.0F, 6.6F).eyeHeight(6.0F).clientTrackingRange(10).updateInterval(1).fireImmune().build("c5_answers"));
      bus.addListener((EntityAttributeCreationEvent event) -> event.put(TYPE.get(), attributes().build()));
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Chapter5Bird::onDamage);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, Chapter5Bird::onDeath);
      NeoForge.EVENT_BUS.addListener(Chapter5Bird::onLogout);
   }

   private static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 260.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACT, WADE).define(BELLED, true).define(STRUCK, 0).define(LIT, false);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (this.level() == null || !this.level().isClientSide) {
         return;
      }
      if (ACT.equals(key)) {
         this.actStart = this.tickCount;
         this.setPos(this.position());
      } else if (STRUCK.equals(key)) {
         this.shownAt = this.tickCount;
      } else if (LIT.equals(key)) {
         this.litSince = this.tickCount;
      }
   }

   public int act() {
      return this.entityData.get(ACT);
   }

   public boolean belled() {
      return this.entityData.get(BELLED);
   }

   public boolean lit() {
      return this.entityData.get(LIT);
   }

   public float since(float partial) {
      return this.tickCount - this.actStart + partial;
   }

   private void act(int act) {
      this.entityData.set(ACT, act, true);
      this.actStart = this.tickCount;
      this.hit = false;
      this.spoke = false;
      this.taken = 0.0F;
      if (act != SPEAK && act != DRAW && act != LAST) {
         this.light(false);
      }
      this.setPos(this.position());
   }

   /** For pictures: stands so and does nothing. */
   public void pose(int act, boolean lit, boolean belled) {
      this.setNoAi(true);
      this.entityData.set(BELLED, belled);
      this.act(act);
      this.entityData.set(LIT, lit);
   }

   private void light(boolean lit) {
      if (this.lit() != lit) {
         this.entityData.set(LIT, lit);
      }
   }

   int part() {
      return this.part;
   }

   int mode() {
      return this.mode;
   }

   boolean open() {
      return switch (this.act()) {
         case STUCK, STAND, HURT -> true;
         default -> false;
      };
   }

   // ---------------------------------------------------------------- its body

   private Vec3 ahead() {
      return Vec3.directionFromRotation(0.0F, this.getYRot());
   }

   /** With the beak in the stone it is the head that can be reached. */
   @Override
   protected AABB makeBoundingBox() {
      if (this.entityData != null && (this.act() == STUCK || this.act() == STAB)) {
         Vec3 at = this.position().add(this.ahead().scale(REACH - 0.5));
         return new AABB(at.x - 1.7, at.y + 0.8, at.z - 1.7, at.x + 1.7, at.y + 4.6, at.z + 1.7);
      }
      return super.makeBoundingBox();
   }

   @Override
   public AABB getBoundingBoxForCulling() {
      return super.getBoundingBoxForCulling().inflate(7.0);
   }

   @Override
   public void travel(Vec3 by) {
      // it goes only where the fight puts it
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level().isClientSide) {
         this.calculateEntityAnimation(false);
      }
   }

   @Override
   protected void registerGoals() {
   }

   /** Nothing makes it whole but the fog ({@link #again}). */
   @Override
   public void heal(float much) {
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected void doPush(Entity other) {
   }

   @Override
   public boolean isPushedByFluid(net.neoforged.neoforge.fluids.FluidType type) {
      return false;
   }

   @Override
   protected int decreaseAirSupply(int air) {
      return air;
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
   public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
      return false; // nothing roots it, nothing makes it fly
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.PARROT_HURT;
   }

   @Override
   public float getVoicePitch() {
      return 0.45F;
   }

   // ---------------------------------------------------------------- how it comes about

   /** It waits in the fog over the causeway until this hunter is on it. Where the causeway begins: c5.cause.in. */
   public static Chapter5Bird make(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      Spots.Spot in = Spots.get(level, "c5.cause.in");
      Chapter5Bird one = new Chapter5Bird(TYPE.get(), level);
      one.head = in != null ? in.at() : hunter.position();
      one.hunter = hunter.getUUID();
      Vec3 at = one.head.add(50.0, -2.6, 12.0);
      one.moveTo(at.x, at.y, at.z, 90.0F, 0.0F);
      com.sololeveling.Affixes.apply(one, 0); // none by chance: one that regenerates could not be beaten
      level.addFreshEntity(one);
      Mobs.setLevel(one, LEVEL);
      one.part = Math.clamp(com.huntercampaign.Ease.reached(hunter), 1, 3); // left in the middle of it: on from there
      one.setHealth(one.getMaxHealth() * (one.part == 1 ? 1.0F : one.part == 2 ? 0.66F : 0.33F));
      FIGHTS.put(hunter.getUUID(), one);

      return one;
   }

   static Chapter5Bird of(ServerPlayer hunter) {
      Chapter5Bird one = FIGHTS.get(hunter.getUUID());
      return one == null || one.isRemoved() ? null : one;
   }

   private ServerPlayer hunter() {
      ServerPlayer one = this.hunter == null ? null : this.level().getServer().getPlayerList().getPlayer(this.hunter);
      if (one == null && this.hunter != null && this.level().getPlayerByUUID(this.hunter) instanceof ServerPlayer here) {
         one = here;
      }
      return one != null && one.level() == this.level() && one.isAlive() && !one.isSpectator() ? one : null;
   }

   /** How far along the causeway, and how far to the side of its middle. */
   private double along(Vec3 at) {
      return at.x - this.head.x;
   }

   private double aside(Vec3 at) {
      return at.z - this.head.z;
   }

   private double deck() {
      return this.head.y;
   }

   private void sound(SoundEvent what, float loud, float pitch) {
      this.level().playSound(null, this.getX(), this.getY() + 4.0, this.getZ(), what, SoundSource.HOSTILE, loud, pitch);
   }

   private void say(ServerPlayer one, String who, String occasion, int in) {
      Ruddock.say(one, who, "c5_fight", occasion, in);
   }

   private Vec3 mouth() {
      return this.position().add(0.0, 6.0, 0.0).add(this.ahead().scale(1.6));
   }

   // ---------------------------------------------------------------- each tick

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.head == null) {
         this.discard();
         return;
      }
      ServerPlayer one = this.hunter();
      if (one == null || one.distanceToSqr(this.head) > 150.0 * 150.0) {
         if (++this.alone > 200) {
            this.again();
            this.alone = 0;
         }
         return;
      }
      this.alone = 0;
      switch (this.mode) {
         case WAITING -> this.wait(one);
         case FIGHT -> this.fight(one);
         default -> this.last(one);
      }
   }

   private void wait(ServerPlayer one) {
      double x = this.along(one.position());
      if (x > 12.0 && Math.abs(this.aside(one.position())) < 12.0) {
         this.begin(one);
      }
   }

   private void begin(ServerPlayer one) {
      this.mode = FIGHT;
      this.turn = 0;
      this.gap = 30;
      this.bar.addPlayer(one);
      this.entityData.set(BELLED, this.part < 3);
      if (Story.of(one).get("c5.met").isEmpty()) {
         Story.of(one).set("c5.met", "yes");
         Steps.card(one, "FOR TWO YEARS IT HAS SAID HELLO BACK", "WHAT ANSWERS");
         this.gap = 110;
      }
      this.act(WADE);
   }

   /** Back into the fog until the hunter comes again; the part that was reached stays reached. */
   void again() {
      this.mode = WAITING;
      this.bar.removeAllPlayers();
      this.act(WADE);
      this.setHealth(this.getMaxHealth() * (this.part == 1 ? 1.0F : this.part == 2 ? 0.66F : 0.33F));
      if (this.head != null) {
         this.setPos(this.head.x + 50.0, this.deck() - 2.6, this.head.z + 12.0);
      }
   }

   private void turnTo(Vec3 to, float most) {
      float yaw = (float)Math.toDegrees(Math.atan2(to.z - this.getZ(), to.x - this.getX())) - 90.0F;
      yaw = Mth.approachDegrees(this.getYRot(), yaw, most);
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   /** One step towards there. Beside the causeway it stands in the water, on it on the stone. */
   private boolean go(Vec3 to, double speed) {
      Vec3 by = new Vec3(to.x - this.getX(), 0.0, to.z - this.getZ());
      double far = by.length();
      Vec3 at = far <= speed ? new Vec3(to.x, this.getY(), to.z) : this.position().add(by.scale(speed / far));
      this.level(at);
      return far <= speed;
   }

   private void level(Vec3 at) {
      boolean high = this.act() == RUN || this.act() == ABOVE || this.act() == STAMP || this.act() == STAND || this.act() == CALL;
      double want = high ? this.deck() : this.act() == DRAW || this.act() == STAB || this.act() == STUCK ? this.deck() - 1.0 : this.deck() - 2.6;
      this.setPos(at.x, this.getY() + Mth.clamp(want - this.getY(), -0.4, 0.4), at.z);
   }

   private void rings() {
      if (this.tickCount % 7 == 0) {
         ServerLevel level = (ServerLevel)this.level();
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.deck() - 0.8, this.getZ(), 16, 0.8, 0.05, 0.8, 0.05);
         level.sendParticles(ParticleTypes.FISHING, this.getX(), this.deck() - 0.85, this.getZ(), 10, 1.4, 0.0, 1.4, 0.03);
      }
   }

   private void fight(ServerPlayer one) {
      int t = this.tickCount - this.actStart, act = this.act();
      Vec3 him = one.position();
      double far = him.subtract(this.position()).horizontalDistance();
      this.bar.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));
      if (this.tickCount % 20 == 0) {
         Chapter5Net.air(one, 1.0, 60, act == ABOVE || act == STAMP && t < 3);
         this.ashore = this.along(him) < -4.0 ? this.ashore + 1 : 0;
         if (this.ashore > 6) { // for as many seconds
            this.ashore = 0;
            Chapter5Net.air(one, 0.0, 1, false);
            this.again();
            return;
         }
      }
      this.parts(one);
      if (this.part == 3 && this.tickCount >= this.ironAt) {
         this.iron(one);
      }
      if (act != this.act()) {
         return; // a new part has begun
      }
      switch (act) {
         case WADE -> {
            // off into the grey, and round to where the next thing begins
            this.turnTo(him, 6.0F);
            Vec3 off = this.position().subtract(him).multiply(1.0, 0.0, 1.0);
            off = off.lengthSqr() < 0.1 ? new Vec3(0, 0, 1) : off.normalize();
            if (far < 15.0) {
               this.go(this.position().add(off.scale(3.0)), 0.42);
            }
            this.rings();
            if (t >= this.gap) {
               this.next(one);
            }
         }
         case CIRCLE -> this.circle(one, t);
         case KICK -> this.kick(one, t);
         case SPEAK -> this.speak(one, t);
         case DRAW -> {
            if (t <= 5) {
               this.aim = him.add(one.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            }
            this.turnTo(this.aim, 30.0F);
            Vec3 from = this.position().subtract(this.aim).multiply(1.0, 0.0, 1.0);
            this.go(this.aim.add((from.lengthSqr() < 0.1 ? new Vec3(0, 0, 1) : from.normalize()).scale(REACH)), 0.9);
            if (t >= DRAWS) {
               this.act(STAB);
            }
         }
         case STAB -> {
            this.level(this.position());
            if (t == 4) {
               Vec3 at = this.position().add(this.ahead().scale(REACH));
               this.strikes(at, 14, SoundEvents.TRIDENT_HIT_GROUND);
               if (!this.hit && him.subtract(at).horizontalDistance() < 1.55 && Math.abs(him.y - this.deck()) < 3.5) {
                  this.strike(one, BEAK_SHARE, "beak");
               }
               if (this.act() == STAB) {
                  this.missed = !this.hit;
                  this.act(this.hit ? WADE : STUCK);
                  this.gap = this.hit ? 30 : 0;
               }
            }
         }
         case STUCK -> {
            this.level(this.position());
            if (t % 9 == 4) {
               this.sound(SoundEvents.STONE_HIT, 1.0F, 0.6F);
            }
            this.shuts(t, 68);
         }
         case CALL -> this.call(one, t);
         case RUN -> this.run(one, t);
         case ABOVE -> this.above(one, t);
         case STAMP -> {
            this.level(this.position());
            if (t == 3) {
               this.strikes(this.position().add(0.0, this.deck() - this.getY(), 0.0), 30, SoundEvents.GENERIC_EXPLODE.value());
               Chapter5Net.air(one, 1.0, 60, false);
               if (him.subtract(this.position()).horizontalDistance() < 2.4 && Math.abs(him.y - this.deck()) < 2.5) {
                  this.strike(one, STAMP_SHARE, "stamp");
               }
            }
            if (t >= 6 && this.act() == STAMP) {
               this.act(STAND);
            }
         }
         case STAND -> {
            this.level(this.position());
            this.shuts(t, 58);
         }
         case HURT -> {
            this.level(this.position());
            this.shuts(t, 52);
         }
         default -> this.act(WADE);
      }
   }

   /** An opening ends by time, or when enough has been taken. */
   private void shuts(int t, int longest) {
      if (t >= longest || this.taken >= OPENING) {
         this.sound(SoundEvents.PHANTOM_FLAP, 1.2F, 0.5F);
         this.act(WADE);
         this.gap = this.part == 3 ? 22 : 34;
      }
   }

   private void next(ServerPlayer one) {
      int[] turns = TURNS[this.part - 1];
      int what = turns[this.turn++ % turns.length];
      this.way = this.random.nextBoolean() ? 1 : -1;
      Vec3 him = one.position();
      switch (what) {
         case CALL -> {
            // to the end that is farther off, where nobody sees it go
            double x = this.along(him) > 36.0 ? 3.0 : 70.0;
            this.setPos(this.head.x + x, this.deck(), this.head.z);
            this.turnTo(him, 360.0F);
         }
         case SPEAK -> {
            // beside the causeway, a little before or behind
            double z = this.aside(him) > 2.0 ? 1 : this.aside(him) < -2.0 ? -1 : this.way;
            Vec3 at = new Vec3(him.x + this.random.nextInt(9) - 4, this.deck() - 2.6, this.head.z + z * 12.0);
            if (this.position().subtract(him).horizontalDistance() > 11.0) {
               this.setPos(at);
            }
            this.aim = new Vec3(at.x, 0.0, this.head.z + z * 9.5);
         }
         case ABOVE -> {
            Chapter5Net.air(one, 1.0, 80, true);
            Chapter5Net.sign(one, Chapter5Net.HUSH, this.position(), 64);
         }
         default -> {
         }
      }
      this.act(what);
   }

   // ---------------------------------------------------------------- bells

   private void circle(ServerPlayer one, int t) {
      int walks = 56 + (this.turn * 13) % 27;
      Vec3 him = one.position();
      double a = Math.atan2(this.getZ() - him.z, this.getX() - him.x);
      if (t < walks) {
         a += this.way * 0.075;
         Vec3 to = him.add(Math.cos(a) * 11.0, 0.0, Math.sin(a) * 11.0);
         this.go(to, 0.95);
         this.turnTo(him, 20.0F);
         this.rings();
         if (t % 6 == 0) {
            this.level().playSound(null, this.getX(), this.getY() + 4.0, this.getZ(), SoundEvents.NOTE_BLOCK_COW_BELL.value(), SoundSource.HOSTILE, 2.4F, 0.55F + 0.12F * (t / 6 % 3));
            Chapter5Net.sign(one, Chapter5Net.BELLS, this.position(), 12);
         }
      } else if (t >= walks + 15) {
         this.act(KICK);
      }
   }

   private void kick(ServerPlayer one, int t) {
      Vec3 him = one.position();
      if (t <= 7) {
         this.aim = him;
      }
      this.turnTo(this.aim, 30.0F);
      if (t < KICK_AT - 2) {
         Vec3 from = this.position().subtract(this.aim).multiply(1.0, 0.0, 1.0);
         this.go(this.aim.add((from.lengthSqr() < 0.1 ? new Vec3(1, 0, 0) : from.normalize()).scale(2.9)), 0.95);
         this.setPos(this.getX(), this.getY() + Mth.clamp(this.deck() - 1.2 - this.getY(), -0.3, 0.3), this.getZ());
      }
      if (t == 4) {
         this.sound(SoundEvents.PHANTOM_SWOOP, 1.5F, 0.5F);
      }
      if (t == KICK_AT) {
         Vec3 at = this.position().add(this.ahead().scale(2.9));
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
         Fx.slash((ServerLevel)this.level(), at.x, this.deck() + 1.0, at.z, 8, 0.8, 0xC9D2C4);
         if (him.subtract(at).horizontalDistance() < 2.1 && Math.abs(him.y - this.deck()) < 3.5) {
            this.strike(one, KICK_SHARE, "kick");
         }
         this.missed = !this.hit;
      }
      if (t > KICK_AT + 6 && this.act() == KICK) {
         if (this.missed) {
            this.act(STAND); // a foot too far forward
            this.actStart -= 26;
         } else {
            this.act(WADE);
            this.gap = 34;
         }
      }
   }

   // ---------------------------------------------------------------- the voice

   private void speak(ServerPlayer one, int t) {
      this.turnTo(one.position(), 12.0F);
      this.go(this.aim, 0.3);
      this.rings();
      if (t == 14) {
         this.light(true);
         this.voice++;
         Chapter5Net.sign(one, Chapter5Net.VOICE, this.mouth(), SPEAKS);
         boolean camp = this.part > 1 && this.voice % 2 == 0;
         com.huntercampaign.Talk.passing(one, camp ? "A voice" : "Tess's voice", "c5_fight", camp ? "voice.camp" : "voice.tess");
         this.sound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 2.0F, 0.6F);
      }
      if (t > 14 && t % 8 == 0) {
         this.sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1.6F, 0.8F);
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.GLOW, this.mouth().x, this.mouth().y - 1.0, this.mouth().z, 5, 0.4, 0.4, 0.4, 0.01);
      }
      if (t >= 14 + SPEAKS) {
         this.act(DRAW);
         this.sound(SoundEvents.PHANTOM_SWOOP, 1.6F, 0.7F);
      }
   }

   // ---------------------------------------------------------------- the horn

   private void call(ServerPlayer one, int t) {
      this.turnTo(one.position(), 20.0F);
      this.level(this.position());
      if (t == 8) {
         this.level().playSound(null, one.getX() + Mth.clamp(this.getX() - one.getX(), -14.0, 14.0), this.getY() + 5.0, this.getZ(), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(1).value(), SoundSource.HOSTILE, 3.0F, 0.75F);
         Chapter5Net.sign(one, Chapter5Net.HORN, this.position().add(0.0, 3.0, 0.0), CALLS + 30);
      }
      if (t > 8 && t % 2 == 0) {
         // the lamps lean away from it
         Spots.under((ServerLevel)this.level(), "c5.lamp.").values().forEach(lamp -> ((ServerLevel)this.level()).sendParticles(ParticleTypes.SMALL_FLAME, lamp.at().x, lamp.at().y + 0.35, lamp.at().z, 0,
            Math.signum(lamp.at().x - this.getX()), 0.15, 0.0, 0.09));
      }
      if (t >= 8 + CALLS) {
         this.aim = new Vec3(this.along(one.position()) > this.along(this.position()) ? 1 : -1, 0, 0);
         this.act(RUN);
      }
   }

   private void run(ServerPlayer one, int t) {
      Vec3 him = one.position();
      this.turnTo(this.position().add(this.aim.scale(5.0)), 90.0F);
      this.go(new Vec3(this.getX() + this.aim.x * 4.0, 0.0, this.head.z), 1.45);
      if (t % 4 == 0) {
         this.strikes(new Vec3(this.getX(), this.deck(), this.getZ()), 5, SoundEvents.RAVAGER_STEP);
      }
      if (!this.hit && Math.abs(him.x - this.getX()) < 1.9 && Math.abs(this.aside(him)) < 2.7 && him.y > this.deck() - 1.0 && him.y < this.deck() + 3.0) {
         this.strike(one, RUN_SHARE, "run");
      }
      double past = (this.getX() - him.x) * this.aim.x;
      if (this.act() == RUN && (past > 8.0 || this.along(this.position()) > 76.0 && this.aim.x > 0 || this.along(this.position()) < 1.0 && this.aim.x < 0)) {
         if (this.hit) {
            this.act(WADE);
            this.gap = 40;
         } else {
            this.sound(SoundEvents.CHAIN_BREAK, 1.5F, 0.6F);
            this.act(STAND);
         }
      }
   }

   // ---------------------------------------------------------------- the silence

   private void above(ServerPlayer one, int t) {
      Vec3 him = one.position();
      if (t < 12 && this.position().subtract(him).horizontalDistance() > 4.0) {
         this.go(him, 1.3);
      } else if (t < FOLLOWS) {
         this.go(him, 0.23);
      } else {
         this.level(this.position());
      }
      this.turnTo(him, 8.0F);
      if (t % 5 == 0) {
         // where its foot will come down; the only thing that moves
         int rgb = t < FOLLOWS ? 0x59625A : 0xE0502E;
         Fx.ring((ServerLevel)this.level(), this.getX(), this.deck() + 0.12, this.getZ(), rgb);
      }
      if (t >= FOLLOWS + 13) {
         this.act(STAMP);
      }
   }

   private void strikes(Vec3 at, int much, SoundEvent what) {
      ServerLevel level = (ServerLevel)this.level();
      level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS.defaultBlockState()), at.x, this.deck() + 0.2, at.z, much * 2, 0.5, 0.15, 0.5, 0.12);
      level.playSound(null, at.x, this.deck(), at.z, what, SoundSource.HOSTILE, 1.3F, 0.7F);
   }

   // ---------------------------------------------------------------- iron from the shore

   private void iron(ServerPlayer one) {
      this.ironAt = this.tickCount + 120;
      this.entityData.set(STRUCK, this.entityData.get(STRUCK) + 1);
      Spots.Spot at = Spots.get((ServerLevel)this.level(), "c5.iron");
      Vec3 from = at == null ? this.head : at.at();
      this.level().playSound(null, Mth.clamp(from.x, one.getX() - 14.0, one.getX() + 14.0), from.y, from.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 1.6F, 1.5F);
      Chapter5Net.sign(one, Chapter5Net.IRON, this.position().add(0.0, 4.0, 0.0), 26);
   }

   private void parts(ServerPlayer one) {
      float left = this.getHealth() / this.getMaxHealth();
      if (this.part == 1 && left <= 0.66F || this.part == 2 && left <= 0.33F) {
         com.huntercampaign.Ease.reach(one, ++this.part);
         this.turn = 0;
         this.act(HURT);
         this.sound(SoundEvents.PARROT_IMITATE_PHANTOM, 2.5F, 0.4F);
         if (this.part == 2) {
            this.say(one, "Tess", "two", 30);
         } else {
            this.entityData.set(BELLED, false);
            for (int i = 0; i < 3; i++) {
               this.level().playSound(null, this.getX(), this.deck(), this.getZ(), SoundEvents.NOTE_BLOCK_COW_BELL.value(), SoundSource.HOSTILE, 2.0F, 0.8F + i * 0.3F);
            }
            Fx.shards((ServerLevel)this.level(), this.getX(), this.deck() + 5.0, this.getZ(), 30, 0.8, 0.2, 0xC39A46);
            this.ironAt = this.tickCount + 70;
            this.say(one, "Ivo", "three", 44);
         }
      }
   }

   // ---------------------------------------------------------------- blows

   private void strike(ServerPlayer one, float much, String what) {
      String before = this.lastBlow;
      this.hit = true;
      this.lastBlow = what;
      boolean ready = Sys.data(one).time("parry.until") >= this.level().getGameTime();
      share = much;
      one.invulnerableTime = 0;
      boolean took = one.hurt(this.damageSources().mobAttack(this), 6.0F);
      share = 0.0F;
      if (took) {
         Vec3 by = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
         by = by.lengthSqr() < 0.01 ? this.ahead() : by.normalize();
         if (what.equals("run")) {
            by = new Vec3(this.aim.x * 0.5, 0.0, this.aside(one.position()) < 0 ? -0.8 : 0.8);
         }
         one.push(by.x * 0.8, 0.32, by.z * 0.8);
         one.hurtMarked = true;
         return;
      }
      this.hit = false;
      this.lastBlow = before;
      if (ready && Sys.data(one).time("parry.until") == 0L) {
         this.act(what.equals("beak") ? STUCK : HURT);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      return this.mode == FIGHT && source.getEntity() != null && super.hurt(source, amount);
   }

   private static void onDamage(LivingDamageEvent.Pre event) {
      if (share > 0.0F && event.getEntity() instanceof ServerPlayer one) {
         event.setNewDamage(com.huntercampaign.Ease.blow(one, share));
      }
      if (event.getEntity() instanceof Chapter5Bird he && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         float all = he.getMaxHealth(), most = Math.min(event.getNewDamage(), all * (he.open() ? Math.clamp(OPENING - he.taken, 0.002F, OPEN_MOST) : MOST)); // one opening is worth so much, however fast one strikes
         // a part is not jumped over
         float floor = he.part == 1 ? all * 0.655F : he.part == 2 ? all * 0.325F : 1.0F;
         most = Math.max(0.0F, Math.min(most, he.getHealth() - floor));
         he.taken += most / all;
         ServerPlayer one = he.hunter();
         if (he.part == 3 && he.mode == FIGHT && he.getHealth() - most <= 1.01F && one != null) {
            he.beaten(one);
         }
         event.setNewDamage(most);
      }
   }

   /** Nobody dies here: Tess has pulled them out, and it has gone back into the fog. */
   private static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer one) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      Chapter5Bird he = of(one);
      if (he == null || he.mode != FIGHT || he.level() != one.level()) {
         return;
      }
      event.setCanceled(true);
      one.setHealth(one.getMaxHealth());
      one.removeAllEffects();
      one.clearFire();
      one.fallDistance = 0.0F;
      one.setDeltaMovement(Vec3.ZERO);
      Spots.Spot wake = Spots.get(one.serverLevel(), "c5.wake");
      Vec3 at = wake == null ? he.head : wake.at();
      one.teleportTo(at.x, at.y, at.z);
      Story story = Story.of(one);
      int falls = story.number("c5.falls") + 1;
      story.set("c5.falls", String.valueOf(falls));
      String by = he.lastBlow;
      he.again();
      Chapter5Net.air(one, 0.0, 1, false);
      Steps.fell(one, 40);
      he.say(one, "Tess", falls <= 4 ? "fell" + falls : "fell", 44);
      if (!by.isEmpty()) {
         he.say(one, "Tess", "by." + by, 140);
      }
   }

   private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      Chapter5Bird he = FIGHTS.remove(event.getEntity().getUUID());
      if (he != null) {
         he.discard(); // the scene brings it back
      }
   }

   // ---------------------------------------------------------------- the end

   private void beaten(ServerPlayer one) {
      this.mode = OVER;
      this.bar.removeAllPlayers();
      Story.of(one).set("c5.beaten", "yes");
      this.act(LAST);
      Chapter5Net.air(one, 0.75, 300, false);
   }

   private static final List<String> POCKETS = List.of("last.1", "last.2", "last.3", "last.4");

   /** It says back everything it has, one voice after the other, and goes. */
   private void last(ServerPlayer one) {
      int t = this.tickCount - this.actStart;
      if (t < 330) {
         this.level(this.position());
         this.turnTo(one.position(), 4.0F);
         int at = (t - 40) / 62;
         if (t >= 40 && (t - 40) % 62 == 0 && at < POCKETS.size()) {
            this.light(true);
            com.huntercampaign.Talk.passing(one, "A voice", "c5_fight", POCKETS.get(at));
            this.sound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 1.4F, 0.6F + at * 0.07F);
            Chapter5Net.sign(one, Chapter5Net.VOICE, this.mouth(), 30);
         } else if (t >= 40 && (t - 40) % 62 == 40) {
            this.light(false);
         }
         if (t % 60 == 0) {
            Chapter5Net.air(one, 0.75 - t / 700.0, 90, false);
         }
         return;
      }
      if (this.act() != WADE) {
         int start = this.actStart;
         this.act(WADE);
         this.actStart = start;
         this.aim = new Vec3(this.getX(), 0.0, this.head.z + (this.aside(this.position()) < 0 ? -60.0 : 60.0));
      }
      this.turnTo(this.aim, 5.0F);
      this.go(this.aim, 0.22);
      this.rings();
      if (t == 400) {
         Chapter5Net.air(one, 0.0, 1, false);
      }
      if (t > 560 || Math.abs(this.aside(this.position())) > 40.0) {
         this.discard();
      }
   }

   @Override
   public void remove(RemovalReason reason) {
      this.bar.removeAllPlayers();
      super.remove(reason);
   }

   /** The scene makes it anew: nothing of a fight is saved. */
   @Override
   public boolean shouldBeSaved() {
      return false;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
   }

   // ---------------------------------------------------------------- for the test

   /** To this attack at once. */
   void now(ServerPlayer one, int what, int part) {
      this.part = part;
      this.entityData.set(BELLED, part < 3);
      this.setHealth(this.getMaxHealth() * (part == 1 ? 1.0F : part == 2 ? 0.66F : 0.33F) - 0.5F);
      if (part > 1) {
         this.setHealth(this.getMaxHealth() * (part == 2 ? 0.655F : 0.325F));
      }
      if (this.mode != FIGHT) {
         this.begin(one);
      }
      this.turn = List.of(java.util.Arrays.stream(TURNS[part - 1]).boxed().toArray(Integer[]::new)).indexOf(what);
      this.next(one);
   }

   String lastBlow() {
      return this.lastBlow;
   }
}
