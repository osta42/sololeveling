package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Story;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Scenes;
import com.sololeveling.Fx;
import com.sololeveling.Mobs;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Lodger, who keeps the tables laid. It only moves while its hunter does not look: look away, hear the spoons, turn round as it
 * strikes, and it stands open. In part two it hides among straw people and one wears a blue scarf; in part three it makes the hunter
 * blink. It does not die: it goes to its chair.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Chapter2Lodger extends Monster {
   public static final int PLATE = 0, WAVE = 1, SWEEP = 2, COME = 3, RAISE = 4, STRIKE = 5, OPEN = 6, THROW = 7, BOW = 8, HIDE = 9, BREAK = 10, WALK = 11, FLY = 12;
   static final int STALK = 1, WAITING = 2, FIGHT = 3, BEATEN = 4;
   /** Ticks from the lifted arm to the blow: unseen in parts one and two, and before one's eyes in the last. */
   static final int SIGN = 22, DARK_SIGN = 23, CAUGHT = 52, STARED = 90;
   static final float BLOW_SHARE = 0.3F, PINCH_SHARE = 0.08F, GUEST_SHARE = 0.2F, PLATE_SHARE = 0.15F;
   private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Chapter2Lodger.class, EntityDataSerializers.INT);
   private static float share;
   private final ServerBossEvent bar = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
   private final List<Chapter2Straw> guests = new ArrayList<>();
   private int mode = WAITING, actStart, part, stared, lost, thrown, blinks, falls, alone, warned, steps, open;
   private UUID hunter;
   private Vec3 home = Vec3.ZERO, chair, push = Vec3.ZERO;
   private String lastBlow = "";
   private boolean seated;

   public Chapter2Lodger(EntityType<? extends Chapter2Lodger> type, Level level) {
      super(type, level);
      this.xpReward = 0;
      this.setPersistenceRequired();
   }

   static AttributeSupplier.Builder attributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 110.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.FOLLOW_RANGE, 48.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.6);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACT, PLATE);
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

   void act(int act) {
      this.entityData.set(ACT, act, true);
      this.actStart = this.tickCount;
   }

   /** For pictures only. */
   void pose(int act) {
      this.setNoAi(true);
      this.act(act);
   }

   int part() {
      return this.mode == FIGHT || this.mode == BEATEN ? this.part : 0;
   }

   int mode() {
      return this.mode;
   }

   boolean beaten() {
      return this.mode == BEATEN;
   }

   /** It sits in its chair, and is only straw. */
   boolean seated() {
      return this.seated;
   }

   List<Chapter2Straw> guests() {
      return this.guests;
   }

   int falls() {
      return this.falls;
   }

   // ---------------------------------------------------------------- where it comes from

   static Chapter2Lodger make(ServerPlayer hunter, Vec3 at, int mode) {
      Chapter2Lodger one = new Chapter2Lodger(Chapter2.LODGER.get(), hunter.serverLevel());
      one.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
      one.hunter = hunter.getUUID();
      one.mode = mode;
      one.home = at;
      one.falls = Story.of(hunter).number("foes.falls");
      hunter.serverLevel().addFreshEntity(one);
      Mobs.setLevel(one, 18);
      one.part = Math.min(3, com.huntercampaign.Ease.reached(hunter)); // left in the middle of it: on from there
      if (one.part > 1) {
         one.setHealth(one.getMaxHealth() * (one.part == 2 ? 0.66F : 0.33F));
      }
      one.face(hunter.position());
      return one;
   }

   private ServerPlayer hunter() {
      return this.hunter != null && this.level().getPlayerByUUID(this.hunter) instanceof ServerPlayer one && one.isAlive() && !one.isSpectator() ? one : null;
   }

   void begin(ServerPlayer one) {
      if (this.mode == FIGHT) {
         return;
      }
      this.mode = FIGHT;
      this.part = Math.max(1, this.part);
      this.stared = this.thrown = this.blinks = 0;
      this.falls = Story.of(one).number("foes.falls");
      this.bar.addPlayer(one);
      this.act(BOW);
   }

   /** After a fall: at its place, as whole as it was when the part began, and the fight goes on once the hunter is back on the green. */
   private void again() {
      this.leaveGuests();
      this.bar.removeAllPlayers();
      this.mode = WAITING;
      this.setHealth(this.getMaxHealth() * (this.part <= 1 ? 1.0F : this.part == 2 ? 0.66F : 0.33F)); // the part that was reached stays reached
      this.put(this.home);
      this.act(PLATE);
   }

   // ---------------------------------------------------------------- seen, or not

   /** Does this hunter have it in their picture? What is behind a wall is not seen. */
   static boolean seen(ServerPlayer one, LivingEntity what) {
      Vec3 eye = one.getEyePosition(), to = what.position().add(0.0, what.getBbHeight() * 0.6, 0.0).subtract(eye);
      if (to.lengthSqr() > 0.04 && to.normalize().dot(one.getViewVector(1.0F)) < 0.6) {
         return false;
      }
      for (double high : new double[]{0.6, 0.95, 0.2}) {
         Vec3 at = what.position().add(0.0, what.getBbHeight() * high, 0.0);
         if (one.level().clip(new ClipContext(eye, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, one)).getType() == HitResult.Type.MISS) {
            return true;
         }
      }
      return false;
   }

   private void face(Vec3 to) {
      float yaw = (float)Math.toDegrees(Math.atan2(to.z - this.getZ(), to.x - this.getX())) - 90.0F;
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   private void sound(SoundEvent what, float loud, float pitch) {
      this.level().playSound(null, this.getX(), this.getY() + 1.5, this.getZ(), what, SoundSource.HOSTILE, loud, pitch);
   }

   private void clink(float loud) {
      this.sound(SoundEvents.CHAIN_HIT, loud, 1.75F + this.random.nextFloat() * 0.2F);
   }

   private void put(Vec3 at) {
      this.setDeltaMovement(Vec3.ZERO);
      this.teleportTo(at.x, at.y, at.z);
   }

   private double far(ServerPlayer one) {
      return one.position().subtract(this.position()).horizontalDistance();
   }

   /** Towards there, in this tick. The nearer it is, the faster the spoons. */
   private void go(Vec3 to, double pace, double far) {
      Vec3 by = to.subtract(this.position()).multiply(1.0, 0.0, 1.0);
      if (by.lengthSqr() > 0.01) {
         by = by.normalize().scale(Math.min(pace, by.length()));
         this.setDeltaMovement(by.x, this.getDeltaMovement().y, by.z);
      }
      this.face(to);
      if (--this.steps <= 0) {
         this.steps = (int)Mth.clamp(far * 0.9, 2.0, 11.0);
         this.clink(1.3F);
         this.sound(SoundEvents.GRASS_STEP, 0.8F, 0.7F);
      }
   }

   /** Somewhere on the green about so far from the hunter, out of their sight; side: how far from straight behind them, in degrees. */
   private Vec3 place(ServerPlayer one, double far, float side) {
      for (int i = 0; i < 14; i++) {
         float yaw = one.getYRot() + 180.0F + side + (i % 2 == 0 ? 1 : -1) * i * 11.0F;
         Vec3 at = this.ground(one.position().add(Vec3.directionFromRotation(0.0F, yaw).scale(far)));
         if (at != null) {
            return at;
         }
      }
      return this.home;
   }

   /** Free ground at this place, kept to the green; null where it cannot stand. */
   private Vec3 ground(Vec3 at) {
      Vec3 on = new Vec3(Mth.clamp(at.x, this.home.x - 27.0, this.home.x + 27.0), this.home.y, Mth.clamp(at.z, this.home.z - 3.0, this.home.z + 21.0));
      for (int up = 0; up < 3; up++) {
         if (this.level().noCollision(this.getType().getDimensions().makeBoundingBox(on.add(0.0, up + 0.05, 0.0)).inflate(-0.05, 0.0, -0.05))) {
            return on.add(0.0, up, 0.0);
         }
      }
      return null;
   }

   /** Gone from here in a puff of chaff, and somewhere behind them. */
   private void slip(ServerPlayer one) {
      Chapter2Straw.burst((ServerLevel)this.level(), this.position().add(0.0, 1.4, 0.0), 40);
      this.put(this.place(one, 10.5, (this.random.nextFloat() - 0.5F) * 60.0F));
      this.stared = 0;
      this.act(COME);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      ServerPlayer one = this.hunter();
      if (one == null || one.distanceToSqr(this) > 70.0 * 70.0) {
         if (++this.alone > 100 && this.mode == FIGHT) {
            this.again();
         } else if (this.alone > 1200) {
            this.leaveGuests();
            this.discard();
         }
         return;
      }
      this.alone = 0;
      if (this.mode == FIGHT && Story.of(one).number("foes.falls") > this.falls) {
         this.falls = Story.of(one).number("foes.falls");
         int n = Story.of(one).number("c2.falls") + 1;
         Story.of(one).set("c2.falls", String.valueOf(n));
         wakes(one, n + 1);
         if (!this.lastBlow.isEmpty()) {
            Ruddock.say(one, "Tess", "c2_tess", "by." + this.lastBlow, 140);
         }
         this.again();
         return;
      }
      switch (this.mode) {
         case STALK -> this.stalk(one);
         case FIGHT -> this.fight(one);
         case BEATEN -> this.end();
         default -> {
            if (!seen(one, this)) {
               this.face(one.position());
            }
         }
      }
   }

   /** From now on, falling is waking in the barn; the line is the one for this fall. */
   static void wakes(ServerPlayer one, int fall) {
      Spots.Spot at = Spots.get(one.serverLevel(), "c2.wake");
      Foes.wake(one, "lodger", at == null ? one.position() : at.at(), "c2_tess", fall <= 4 ? "fell" + fall : "fell");
   }

   /** Scene 5: nearer whenever nobody looks, and never near enough to touch. */
   private void stalk(ServerPlayer one) {
      if (this.act() == FLY) {
         this.setDeltaMovement(this.push.x, Math.max(-0.3, 0.42 - this.since(0.0F) * 0.05), this.push.z);
         if (this.since(0.0F) > 17) {
            Chapter2Straw.burst((ServerLevel)this.level(), this.position().add(0.0, 1.0, 0.0), 90);
            this.sound(SoundEvents.CHAIN_BREAK, 1.2F, 1.5F);
            this.discard();
         }
         return;
      }
      if (this.act() == RAISE) {
         return;
      }
      double far = this.far(one);
      if (seen(one, this)) {
         this.freeze();
      } else if (far > 4.2) {
         if (this.act() != COME) {
            this.act(COME);
         }
         this.go(one.position(), 0.27, far);
      }
   }

   private void freeze() {
      int act = this.act();
      if (act == COME) {
         this.act(this.random.nextInt(3)); // a plate, a wave, a broom: it was always doing that
         this.setDeltaMovement(Vec3.ZERO);
      }
   }

   /** Greer's one stroke. */
   void fling(Vec3 way) {
      this.push = way.multiply(1.0, 0.0, 1.0).normalize().scale(0.95);
      this.act(FLY);
      Fx.slash((ServerLevel)this.level(), this.getX(), this.getY() + 1.5, this.getZ(), 12, 0.7, 0xE8EEF2);
      this.sound(SoundEvents.PLAYER_ATTACK_CRIT, 1.3F, 0.6F);
      this.sound(SoundEvents.DECORATED_POT_HIT, 1.3F, 0.8F);
   }

   private void fight(ServerPlayer one) {
      this.bar.setProgress(this.getHealth() / this.getMaxHealth());
      int since = this.tickCount - this.actStart, act = this.act();
      float left = this.getHealth() / this.getMaxHealth();
      int now = left > 0.66F ? 1 : left > 0.33F ? 2 : 3;
      if (now > this.part && act != STRIKE) {
         this.part = now;
         com.huntercampaign.Ease.reach(one, now);
         this.blinks = 0;

         this.leaveGuests();
         this.act(BOW);
         Ruddock.say(one, "Wat", "c2_wat", now == 2 ? "scarf" : "dark", 20);
         return;
      }
      if (act == BOW) {
         if (since == 2) {
            this.face(one.position());
            this.sound(SoundEvents.DECORATED_POT_HIT, 1.0F, 1.2F);
         }
         if (since > (this.part == 1 ? 50 : 34)) {
            if (this.part == 2) {
               this.hide(one);
            } else if (this.part == 1) {
               this.act(WAVE);
            } else {
               this.act(PLATE);
            }
         }
         return;
      }
      if (act == OPEN) {
         if (since > this.open) {
            if (this.part == 2) {
               this.hide(one);
            } else {
               this.slip(one);
               this.blinks = 0;
            }
         }
         return;
      }
      if (act == STRIKE) {
         if (since > 12) {
            if (this.part == 2) {
               this.hide(one);
            } else {
               this.slip(one);
               this.blinks = 0;
            }
         }
         return;
      }
      switch (this.part) {
         case 1 -> this.host(one, since, act);
         case 2 -> this.among(one);
         default -> this.lights(one, since, act);
      }
   }

   // ---- part one: the good host

   private void host(ServerPlayer one, int since, int act) {
      boolean seen = seen(one, this);
      double far = this.far(one);
      if (act == RAISE) {
         if (seen && since > 1) {
            this.caught(one, "turned");
         } else if (since >= SIGN) {
            this.blow(one, far);
         } else {
            this.face(one.position());
            if (since % 3 == 0) {
               this.clink(1.6F);
            }
         }
         return;
      }
      if (act == THROW) {
         this.face(one.position());
         if (since == 8) {
            this.sound(SoundEvents.DECORATED_POT_HIT, 1.2F, 1.6F);
            Vec3 hand = this.position().add(0.0, 2.3, 0.0);
            Fx.slash((ServerLevel)this.level(), hand.x, hand.y, hand.z, 3, 0.15, 0xFFFFFF);
         }
         if (since == 16) {
            Chapter2Plate.fly(this, one);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.4F);
         }
         if (since > 30) {
            this.stared = 0;
            this.act(PLATE);
         }
         return;
      }
      if (seen) {
         this.lost = 0;
         this.freeze();
         if (++this.stared > STARED) {
            this.stared = 0;
            if (++this.thrown == 2) {
               Ruddock.say(one, "Tess", "c2_tess", "stare", 20);
            }
            this.act(THROW);
         }
         return;
      }
      this.stared = Math.max(0, this.stared - 2);
      if (act != COME) {
         this.act(COME);
      }
      if (far < 2.3 && Math.abs(this.getY() - one.getY()) < 2.0) {
         this.setDeltaMovement(Vec3.ZERO);
         this.act(RAISE);
         if (this.warned++ < 3) {
            Ruddock.say(one, "Tess", "c2_tess", "behind", 1);
         }
         return;
      }
      Vec3 before = this.position();
      this.go(one.position(), 0.33, far);
      this.lost = this.horizontalCollision || before.distanceToSqr(this.xo, this.yo, this.zo) < 0.002 ? this.lost + 1 : 0;
      if (this.lost > 40) {
         this.lost = 0;
         this.slip(one);
      }
   }

   private void blow(ServerPlayer one, double far) {
      this.act(STRIKE);
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.1F, 0.7F);
      if (far < 3.3 && Math.abs(this.getY() - one.getY()) < 2.5) {
         if (this.strike(one, BLOW_SHARE, this.part == 3 ? "dark" : "back")) {
            return;
         }
      }
      if (this.act() == STRIKE) {
         this.opened(34); // stepped aside: it has overreached
      }
   }

   /** One blow, one try. True if it landed. */
   boolean strike(ServerPlayer one, float much, String what) {
      String before = this.lastBlow;
      this.lastBlow = what;
      boolean ready = Sys.data(one).time("parry.until") >= this.level().getGameTime();
      share = much;
      one.invulnerableTime = 0;
      boolean took = one.hurt(this.damageSources().mobAttack(this), 6.0F);
      share = 0.0F;
      if (took) {
         return true;
      }
      this.lastBlow = before;
      if (ready && Sys.data(one).time("parry.until") == 0L && !what.equals("plate")) {
         this.caught(one, "parried");
      }
      return false;
   }

   /** With its arm up, and somebody looks at it. */
   void caught(ServerPlayer one, String how) {
      if (this.mode != FIGHT || this.part == 2 && this.act() == HIDE) {
         return;
      }
      this.opened(how.equals("plate") ? CAUGHT - 14 : CAUGHT);
      if (Story.of(one).get("c2.caught").isEmpty()) {
         Story.of(one).set("c2.caught", "yes");
         Ruddock.say(one, "Tess", "c2_tess", "caught", 4);
      }
   }

   private void opened(int ticks) {
      this.open = ticks;
      this.setDeltaMovement(Vec3.ZERO);
      this.act(OPEN);
      this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.6F, 0.9F);
      this.sound(SoundEvents.DECORATED_POT_HIT, 1.4F, 0.7F);
      Vec3 at = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(0.5)).add(0.0, 2.2, 0.0);
      Fx.slash((ServerLevel)this.level(), at.x, at.y, at.z, 6, 0.3, 0xBFD8FF);
   }

   // ---- part two: everybody sit down

   private void hide(ServerPlayer one) {
      this.leaveGuests();
      ServerLevel level = (ServerLevel)this.level();
      Chapter2Straw.burst(level, this.position().add(0.0, 1.4, 0.0), 50);
      int real = this.random.nextInt(7);
      float turn = this.random.nextFloat() * 51.0F;
      for (int i = 0; i < 7; i++) {
         Vec3 at = this.ground(one.position().add(Vec3.directionFromRotation(0.0F, turn + i * 51.4F).scale(7.0 + this.random.nextDouble() * 2.0)));
         if (at == null) {
            at = this.home.add(i * 2.0 - 6.0, 0.0, 0.0);
         }
         Chapter2Straw guest = Chapter2Straw.make(level, new Spots.Spot(at, 0.0F), i, Chapter2Straw.PLATE, "fight");
         guest.host = this;
         guest.wait = 50;
         guest.scarf(i == real);
         guest.face(one.position());
         this.guests.add(guest);
      }
      this.sound(SoundEvents.DECORATED_POT_HIT, 1.0F, 1.5F);
      this.act(HIDE);
      this.put(this.home);
   }

   private void leaveGuests() {
      for (Chapter2Straw guest : List.copyOf(this.guests)) {
         if (!guest.isRemoved()) {
            guest.burst();
         }
      }
      this.guests.clear();
   }

   private void among(ServerPlayer one) {
      if (this.act() != HIDE) {
         this.hide(one);
         return;
      }
      this.guests.removeIf(net.minecraft.world.entity.Entity::isRemoved);
      if (this.guests.stream().noneMatch(Chapter2Straw::scarf)) {
         this.hide(one);
         return;
      }
      for (Chapter2Straw guest : List.copyOf(this.guests)) {
         if (--guest.wait > 0 || seen(one, guest)) {
            continue;
         }
         double far = guest.position().subtract(one.position()).horizontalDistance();
         if (far > 1.7) {
            guest.creep(one.position(), guest.scarf() ? 0.2 : 0.15);
            if (this.tickCount % (guest.scarf() ? 7 : 13) == 0) {
               this.level().playSound(null, guest.getX(), guest.getY(), guest.getZ(), guest.scarf() ? SoundEvents.CHAIN_HIT : SoundEvents.GRASS_STEP, SoundSource.HOSTILE, 1.0F, guest.scarf() ? 1.85F : 0.8F);
            }
         } else if (Math.abs(guest.getY() - one.getY()) < 2.0) {
            guest.wait = 45;
            this.strike(one, guest.scarf() ? GUEST_SHARE : PINCH_SHARE, guest.scarf() ? "back" : "pinch");
            if (this.act() != HIDE) {
               return; // parried out of its hiding place
            }
            Vec3 to = this.place(one, 8.0, (this.random.nextFloat() - 0.5F) * 160.0F);
            guest.teleportTo(to.x, to.y, to.z);
            guest.face(one.position());
         }
      }
   }

   /** The hunter has struck one of them. */
   void hit(Chapter2Straw guest, ServerPlayer one) {
      if (this.mode != FIGHT || this.act() != HIDE) {
         return;
      }
      if (!guest.scarf()) {
         guest.burst();
         this.sound(SoundEvents.CHAIN_HIT, 1.6F, 2.0F);
         this.level().playSound(null, one.getX(), one.getY(), one.getZ(), SoundEvents.WITCH_CELEBRATE, SoundSource.HOSTILE, 0.5F, 0.6F);
         for (Chapter2Straw other : this.guests) { // and the others were quicker than one thought
            other.wait = Math.min(other.wait, 4);
         }
         if (Story.of(one).get("c2.wrong").isEmpty()) {
            Story.of(one).set("c2.wrong", "yes");
            Ruddock.say(one, "Wat", "c2_wat", "wrong", 8);
         }
         return;
      }
      Vec3 at = guest.position();
      guest.discard();
      this.guests.remove(guest);
      this.put(at);
      this.face(one.position());
      this.opened(64);
      this.leaveGuests();
   }

   // ---- part three: lights out

   private void lights(ServerPlayer one, int since, int act) {
      if (act == RAISE) {
         this.setDeltaMovement(Vec3.ZERO);
         if (since > 8 && since % 3 == 0) {
            this.clink(1.6F);
         }
         if (since >= DARK_SIGN) {
            this.blow(one, this.far(one));
         } else if (since < DARK_SIGN - 5) {
            this.face(one.position());
         }
         return;
      }
      if (act == COME) {
         this.act(PLATE);
         return;
      }
      int beat = since % 40;
      if (beat == 30) {
         PacketDistributor.sendToPlayer(one, new Scenes.Dark(4, 4, 6));
         this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.6F);
      } else if (beat == 35) {
         this.blinks++;
         Vec3 look = Vec3.directionFromRotation(0.0F, one.getYRot() + (this.random.nextFloat() - 0.5F) * 50.0F);
         Vec3 at = this.ground(one.position().add(look.scale(this.blinks == 1 ? 9.0 : this.blinks == 2 ? 5.0 : 2.1)));
         this.put(at == null ? this.place(one, this.blinks >= 3 ? 2.1 : 5.0, 180.0F) : at);
         this.face(one.position());
         this.clink(1.6F);
         if (this.blinks >= 3) {
            this.blinks = 0;
            this.act(RAISE);
         } else {
            this.act(this.blinks == 1 ? WAVE : SWEEP);
         }
      }
   }

   // ---- the end

   private void fallen(ServerPlayer one) {
      this.mode = BEATEN;
      this.bar.removeAllPlayers();
      this.leaveGuests();
      this.setDeltaMovement(Vec3.ZERO);
      this.act(BREAK);
      Foes.noWake(one, "lodger");
      Spots.Spot seat = Spots.get((ServerLevel)this.level(), "c2.seat.42");
      this.chair = seat == null ? this.position() : seat.at();
      ServerLevel level = (ServerLevel)this.level();
      Vec3 at = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(0.4)).add(0.0, 2.3, 0.0);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.QUARTZ_BLOCK.defaultBlockState()), at.x, at.y, at.z, 50, 0.2, 0.25, 0.2, 0.12);
      this.sound(SoundEvents.DECORATED_POT_SHATTER, 1.8F, 0.8F);
      this.sound(SoundEvents.GLASS_BREAK, 1.0F, 0.8F);
   }

   private void end() {
      int since = this.tickCount - this.actStart;
      if (this.act() == BREAK) {
         if (since > 60) {
            this.act(WALK);
         }
         return;
      }
      if (this.seated) {
         return;
      }
      double far = this.chair.subtract(this.position()).horizontalDistance();
      if (far > 0.9 && since < 500) {
         this.go(this.chair, 0.115, 8.0);
         return;
      }
      this.seated = true;
      ServerLevel level = (ServerLevel)this.level();
      Spots.Spot seat = Spots.get(level, "c2.seat.42");
      Chapter2Straw.make(level, seat == null ? new Spots.Spot(this.position(), this.getYRot()) : seat, 4, Chapter2Straw.SIT, "last").scarf(true);
      Chapter2Straw.burst(level, this.position().add(0.0, 1.4, 0.0), 60);
      this.clink(1.0F);
      this.discard();
   }

   // ---------------------------------------------------------------- what reaches it

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      if (this.mode != FIGHT || source.getEntity() == null || this.act() == HIDE || this.act() == BOW) {
         return false;
      }
      if (this.act() == RAISE && source.getEntity() instanceof ServerPlayer one) {
         this.caught(one, "struck");
      }
      if (this.act() != OPEN) {
         this.sound(SoundEvents.GRASS_BREAK, 1.0F, 0.8F);
      }
      return super.hurt(source, this.act() == OPEN ? amount * 1.5F : amount * 0.25F);
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDamage(LivingDamageEvent.Pre event) {
      if (share > 0.0F && event.getEntity() instanceof ServerPlayer one) {
         event.setNewDamage(com.huntercampaign.Ease.blow(one, share));
      }
      if (event.getEntity() instanceof Chapter2Lodger it && it.mode == FIGHT && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         float most = Math.min(event.getNewDamage(), it.getMaxHealth() * (it.act() == OPEN ? 0.12F : 0.03F));
         ServerPlayer one = it.hunter();
         if (it.getHealth() - most <= 1.0F && one != null) {
            most = Math.max(0.0F, it.getHealth() - 1.0F);
            it.fallen(one);
         }
         event.setNewDamage(most);
      }
   }

   @Override
   public boolean isPickable() {
      return super.isPickable() && this.act() != HIDE;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   protected void pushEntities() {
   }

   @Override
   public boolean causeFallDamage(float far, float much, DamageSource source) {
      return false;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.GRASS_HIT;
   }

   @Override
   protected void playStepSound(net.minecraft.core.BlockPos at, net.minecraft.world.level.block.state.BlockState on) {
   }

   @Override
   public boolean removeWhenFarAway(double distance) {
      return false;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   /** Made by its scene, and made again by it: never kept with the world. */
   @Override
   public boolean shouldBeSaved() {
      return false;
   }

   @Override
   public void remove(RemovalReason reason) {
      this.bar.removeAllPlayers();
      super.remove(reason);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
   }
}
