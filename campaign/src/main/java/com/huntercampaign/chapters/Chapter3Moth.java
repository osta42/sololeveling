package com.huntercampaign.chapters;

import com.huntercampaign.client.Chapter3Parts;
import com.sololeveling.Fx;
import com.sololeveling.Mobs;
import com.sololeveling.Sys;
import com.huntercampaign.Ruddock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A moth of Madder: as big as a dog, or (the Bolt-Eater) as a pony. It has no mind for blood. It sits among the cloths till
 * somebody comes, or flies to a lamp to drink its yellow; and it goes for whoever wears a colour: it stops in the air, lays its
 * wings back, and comes straight at them. That stop is the time to step aside or strike.
 */
public class Chapter3Moth extends Monster {
   public static final int SIT = 0, HUNT = 1, LAMP = 2, AWAY = 3, SIP = 4;
   /** Wings of the lofts: fed on a lamp; hardly there among the sheets; ashes on them; and what a Bolt-Eater had last. */
   public static final int PLAIN = 0, FED = 1, ASHEN = 5, STRIPES = 1, RINGS = 2, WAVES = 3, SHEET = 4;
   /** How long one drinks, and how many things of the lofts have happened, for the test. */
   static final int SIPS = 46;
   /** So long a moth goes round a lamp before it puts it out: the time to strike it down. */
   static final int DANCES = 60;
   static int sips, chokes, ashes, bolts;
   /** What a moth's blow takes of a hunter's whole health, before armour. */
   static final float SMALL = 0.08F, BIG = 0.15F, WAVE = 0.1F;
   protected static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Chapter3Moth.class, EntityDataSerializers.INT);
   protected static final EntityDataAccessor<Integer> HUE = SynchedEntityData.defineId(Chapter3Moth.class, EntityDataSerializers.INT);
   /** Set while a blow lands: the share of the hunter's health it takes. */
   static float share;
   protected int actStart;
   private int mode = SIT, next = 40;
   private boolean struck;
   private Vec3 goal, line = Vec3.ZERO;
   private Consumer<Chapter3Moth> there;
   private double turn;
   private Runnable drunk;
   private final List<Chapter3Cloth> meals = new ArrayList<>();
   private double storey;
   private int waited, pass, dance;
   private Vec3 ring;
   private int bursts;
   private final List<Ripple> ripples = new ArrayList<>();

   private record Ripple(Vec3 from, int began) {
   }

   public Chapter3Moth(EntityType<? extends Chapter3Moth> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
      this.setPersistenceRequired();
      this.xpReward = 0;
      this.turn = this.random.nextDouble() * 6.28;
   }

   public static AttributeSupplier.Builder attributes(double health) {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(ACT, Chapter3Parts.PERCH).define(HUE, 0);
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

   public int hue() {
      return this.entityData.get(HUE);
   }

   public boolean big() {
      return this.getType() != Chapter3.VAT_MOTH.get();
   }

   protected void act(int act) {
      this.entityData.set(ACT, act, true);
      this.actStart = this.tickCount;
      this.struck = false;
   }

   /** For pictures only. */
   public void pose(int act, int hue) {
      this.setNoAi(true);
      this.entityData.set(HUE, hue);
      this.act(act);
   }

   @Override
   protected Component getTypeName() {
      return Component.literal(this.big() ? "Bolt-Eater" : "Vat Moth");
   }

   // ---------------------------------------------------------------- made for a scene

   static Chapter3Moth make(ServerLevel level, boolean big, Vec3 at, int mode) {
      Chapter3Moth one = new Chapter3Moth(big ? Chapter3.BOLT_EATER.get() : Chapter3.VAT_MOTH.get(), level);
      one.moveTo(at.x, at.y, at.z, one.random.nextFloat() * 360.0F, 0.0F);
      one.mode = mode;
      one.act(mode == SIT ? Chapter3Parts.PERCH : Chapter3Parts.FLY);
      level.addFreshEntity(one);
      Mobs.setLevel(one, big ? 38 : 31 + one.random.nextInt(5));
      return one;
   }

   /** Flies there first, whoever is about; near is told when it has arrived. */
   Chapter3Moth to(Vec3 goal, Consumer<Chapter3Moth> there) {
      this.mode = LAMP;
      this.goal = goal;
      this.there = there;
      return this;
   }

   /** First loft: to a lamp on its own storey, and its tongue into it. then: when the lamp is empty. */
   void sip(Vec3 lamp, Runnable then) {
      this.mode = SIP;
      this.goal = lamp;
      this.drunk = then;
      this.next = 170;
      this.act(Chapter3Parts.FLY);
   }

   /** Is that the lamp it is after? */
   boolean at(Vec3 lamp) {
      return this.goal != null && this.goal.distanceToSqr(lamp) < 0.5;
   }

   boolean sipping() {
      return this.mode == SIP && this.act() == Chapter3Parts.DRINK;
   }

   /** Second loft: white among white sheets. */
   Chapter3Moth sheet() {
      this.entityData.set(HUE, SHEET);
      return this;
   }

   /** Ashes have burst beside it, and they stick. */
   boolean ashes() {
      if (this.hue() != SHEET) {
         return false;
      }
      ashes++;
      this.entityData.set(HUE, ASHEN);
      this.choke();
      return true;
   }

   /** Third loft: these it eats, one after another, on this storey. */
   Chapter3Moth eats(List<Chapter3Cloth> meals, double storey) {
      this.meals.addAll(meals);
      this.storey = storey;
      return this;
   }

   private int pattern() {
      return this.big() && this.storey != 0.0 ? this.hue() : 0;
   }

   /** It has had enough: up, and off towards the middle. */
   void away() {
      this.mode = AWAY;
      this.next = 120;
      this.act(Chapter3Parts.FLY);
   }

   int mode() {
      return this.mode;
   }

   /** It has noticed. */
   void rouse() {
      if (this.mode == SIT) {
         this.wake();
      }
   }

   /** Powder in its wings: it drops for a moment. */
   void choke() {
      if (this.mode == SIT) {
         this.wake();
      }
      if (this.mode == SIP) {
         this.mode = HUNT;
      }
      this.act(Chapter3Parts.FALLEN);
   }

   // ---------------------------------------------------------------- what it does

   protected void sound(SoundEvent what, float loud, float pitch) {
      this.level().playSound(null, this.getX(), this.getY(), this.getZ(), what, SoundSource.HOSTILE, loud, pitch);
   }

   protected void face(Vec3 to, float most) {
      float yaw = (float)Math.toDegrees(Math.atan2(to.z - this.getZ(), to.x - this.getX())) - 90.0F;
      yaw = Mth.approachDegrees(this.getYRot(), yaw, most);
      this.setYRot(yaw);
      this.setYBodyRot(yaw);
      this.setYHeadRot(yaw);
   }

   /** Towards there, as fast as this in blocks a tick, gently. */
   protected void steer(Vec3 to, double pace, double grip) {
      Vec3 by = to.subtract(this.position());
      double far = by.length();
      Vec3 want = far < 0.05 ? Vec3.ZERO : by.scale(Math.min(pace, far * 0.35) / far);
      this.setDeltaMovement(this.getDeltaMovement().lerp(want, grip));
   }

   private ServerPlayer near(double far) {
      ServerPlayer best = null;
      for (var one : this.level().players()) {
         if (one instanceof ServerPlayer hunter && hunter.isAlive() && !hunter.isSpectator() && !hunter.isCreative() && hunter.distanceToSqr(this) < far * far && (best == null || hunter.distanceToSqr(this) < best.distanceToSqr(this))) {
            best = hunter;
         }
      }
      return best;
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      int since = this.tickCount - this.actStart;
      if (this.tickCount % 8 == 0 && this.act() != Chapter3Parts.PERCH) {
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY(), this.getZ(), 3, 0.3, 0.1, 0.3, 0.0);
         this.sound(SoundEvents.PHANTOM_FLAP, this.big() ? 0.35F : 0.16F, this.big() ? 1.0F : 1.9F);
      }
      switch (this.mode) {
         case SIT -> {
            this.setDeltaMovement(Vec3.ZERO);
            ServerPlayer one = this.near(this.big() ? 11.0 : 7.5);
            if (one != null && Math.abs(one.getY() - this.getY()) < 5.0 && this.hasLineOfSight(one)) {
               this.wake();
            }
         }
         case LAMP -> {
            ServerPlayer one = this.near(3.2);
            this.face(this.goal, 14.0F);
            double a = this.tickCount * 0.22 + this.getId(), wide = this.dance > 0 ? 0.9 : 0.0;
            this.steer(this.goal.add(Math.cos(a) * wide, Math.sin(this.tickCount * 0.2) * 0.4, Math.sin(a) * wide), this.big() ? 0.17 : 0.2, 0.15);
            if (this.dance > 0 || this.position().distanceToSqr(this.goal) < 2.3) {
               // round the lamp first, as moths do, low enough for a blade

               if (++this.dance == 1) {
                  this.sound(SoundEvents.PHANTOM_FLAP, 1.2F, 1.7F);
               }
               if (this.dance > DANCES) {
                  this.there.accept(this);
                  this.away();
               }
            } else if (one != null && since > 30 && this.big()) {
               this.mode = HUNT;
            }
         }
         case AWAY -> {
            Vec3 to = this.position().add(8.0, 4.0, 0.0);
            this.face(to, 12.0F);
            this.steer(to, 0.45, 0.1);
            if (--this.next <= 0) {
               this.discard();
            }
         }
         case SIP -> this.sipping(since);
         default -> this.hunt(since);
      }
      if (this.hue() == SHEET && this.mode != SIT && this.tickCount % 3 == 0) {
         this.trace();
      }
      this.hazards();
   }

   /** Nobody sees it; but dust falls from it, and it has a shadow. */
   private void trace() {
      ServerLevel level = (ServerLevel)this.level();
      level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY(), this.getZ(), 4, 0.3, 0.1, 0.3, 0.0);
      BlockPos.MutableBlockPos p = this.blockPosition().mutable();
      for (int i = 0; i < 5 && level.getBlockState(p).getCollisionShape(level, p).isEmpty(); i++) {
         p.move(0, -1, 0);
      }
      level.sendParticles(Chapter3Colour.dust(0x77747A, this.big() ? 1.5F : 1.0F), this.getX(), p.getY() + 1.06, this.getZ(), this.big() ? 4 : 2, this.big() ? 0.5 : 0.25, 0.0, this.big() ? 0.5 : 0.25, 0.0);
   }

   private void sipping(int since) {
      ServerLevel level = (ServerLevel)this.level();
      if (this.act() != Chapter3Parts.DRINK) {
         this.face(this.goal, 16.0F);
         this.steer(this.goal.add(0.0, 0.35, 0.0), 0.32, 0.2);
         if (this.position().distanceToSqr(this.goal) < 1.1) {
            this.act(Chapter3Parts.DRINK);
            this.sound(SoundEvents.HONEY_DRINK, 1.4F, 0.9F);
         } else if (--this.next <= 0) {
            this.mode = HUNT; // it cannot get there
            this.next = 20;
         }
         return;
      }
      this.steer(this.goal.add(0.0, 0.35, 0.0), 0.1, 0.3);
      if (since % 4 == 0) {
         level.sendParticles(Chapter3Colour.dust(0xF6C452, 1.1F), this.goal.x, this.goal.y, this.goal.z, 5, 0.25, 0.25, 0.25, 0.0);
         this.sound(SoundEvents.GENERIC_DRINK, 0.7F, 1.2F);
      }
      if (since >= SIPS) {
         sips++;
         this.entityData.set(HUE, FED);
         this.drunk.run();
         this.mode = HUNT;
         this.next = 16;
         this.act(Chapter3Parts.FLY);
         this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 1.9F);
      }
   }

   /** Struck with its tongue in the lamp: it is done for, and the dust of it brings down whoever flies near. */
   private void spilt() {
      chokes++;
      Chapter3Colour.burst((ServerLevel)this.level(), this.position(), 0xF6C452, 50, 1.0);
      this.sound(SoundEvents.GLASS_BREAK, 0.7F, 1.4F);
      for (Chapter3Moth one : this.level().getEntitiesOfClass(Chapter3Moth.class, this.getBoundingBox().inflate(5.0, 3.0, 5.0), one -> one != this && one.isAlive() && one.getClass() == Chapter3Moth.class)) {
         one.choke();
      }
   }

   private void wake() {
      this.mode = HUNT;
      this.next = 12 + this.random.nextInt(20);
      this.act(Chapter3Parts.FLY);
      this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 1.5F);
      ((ServerLevel)this.level()).sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY(), this.getZ(), 20, 0.5, 0.4, 0.5, 0.02);
   }

   private void hunt(int since) {
      ServerPlayer one = this.near(40.0);
      if (one == null) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
         return;
      }
      this.setTarget(one);
      boolean big = this.big();
      int wind = big ? 18 : 13;
      if (this.act() == Chapter3Parts.DRINK) {
         this.eat(since, one);
         return;
      }
      if (this.act() == Chapter3Parts.SHAKE) {
         this.shake(since, one);
         return;
      }
      if (this.act() == Chapter3Parts.DROP) {
         this.slam(since);
         return;
      }
      if (this.act() == Chapter3Parts.SWOOP) {
         if (since < wind) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
            this.face(one.position(), 30.0F);
            this.line = one.position().add(0.0, 0.9, 0.0).subtract(this.position()).normalize();
            if (since == wind - 6) {
               Fx.slash((ServerLevel)this.level(), this.getX(), this.getY() + 0.3, this.getZ(), 2, 0.1, 0xFFFFFF);
               this.sound(SoundEvents.TRIDENT_RETURN, 0.5F, 1.8F);
            }
            return;
         }
         this.setDeltaMovement(this.line.scale(big ? 0.95 : 0.8));
         if (!this.struck && one.getBoundingBox().inflate(big ? 0.7 : 0.45, 0.3, big ? 0.7 : 0.45).intersects(this.getBoundingBox())) {
            this.struck = true;
            int how = strike(this, one, big ? BIG : SMALL);
            if (how == PARRIED) {
               this.setDeltaMovement(this.line.scale(-0.5).add(0.0, 0.2, 0.0));
               this.act(Chapter3Parts.FALLEN);
               return;
            }
         }
         if (since > wind + 13 || this.horizontalCollision) {
            // stripes come twice, and so does one that has fed
            boolean again = ++this.pass == 1 && (big ? this.pattern() == STRIPES : this.hue() == FED);
            this.act(Chapter3Parts.FLY);
            this.pass = again ? 1 : 0;
            this.next = again ? 7 : (big ? 30 : 45) + this.random.nextInt(35);
         }
         return;
      }
      if (this.act() == Chapter3Parts.FALLEN) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, 1.0, 0.7).add(0.0, this.onGround() ? 0.0 : -0.06, 0.0));
         if (since > 36) {
            this.act(Chapter3Parts.FLY);
            this.next = 30;
         }
         return;
      }
      if (this.hungry()) {
         Chapter3Cloth bolt = this.meals.get(0);
         Vec3 to = bolt.position().add(0.0, 0.9, 0.0);
         this.face(to, 14.0F);
         this.steer(to, 0.4, 0.2);
         if (this.position().distanceToSqr(to) < 1.3 || ++this.waited > 140) {
            this.waited = 0;
            this.act(Chapter3Parts.DRINK);
         }
         return;
      }
      // round and round, in reach of a blade now and then
      this.turn += big ? 0.035 : 0.055;
      double wide = (big ? 4.2 : 3.2) + Math.sin(this.tickCount * 0.07) * 1.1, high = (big ? 1.5 : 1.2) + Math.sin(this.tickCount * 0.11 + this.turn) * 0.7;
      Vec3 to = one.position().add(Math.cos(this.turn) * wide, high, Math.sin(this.turn) * wide);
      this.steer(to, big ? 0.26 : 0.3, 0.16);
      this.face(one.position(), 16.0F);
      if (--this.next <= 0 && this.distanceToSqr(one) < 64.0 && this.hasLineOfSight(one)) {
         int pattern = Math.abs(one.getY() - this.storey) < 1.6 ? this.pattern() : 0;
         this.act(pattern == RINGS ? Chapter3Parts.SHAKE : pattern == WAVES ? Chapter3Parts.DROP : Chapter3Parts.SWOOP);
      }
   }

   // ---------------------------------------------------------------- the Bolt-Eater of the third loft: what it ate is what it does

   /** At once, and again with a third and with two thirds of it gone. */
   private boolean hungry() {
      return !this.meals.isEmpty() && this.getHealth() <= this.getMaxHealth() * this.meals.size() / 3.0F + 0.01F;
   }

   /** What a blow may take: no bolt is skipped, so each pattern is seen once. */
   float spares(float damage) {
      return this.meals.isEmpty() ? damage : Math.max(0.0F, Math.min(damage, this.getHealth() - this.getMaxHealth() * ((this.meals.size() - 1) / 3.0F + (this.meals.size() == 1 ? 0.1F : -0.03F))));
   }

   private void eat(int since, ServerPlayer one) {
      this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
      if (since % 6 == 1) {
         ((ServerLevel)this.level()).sendParticles(Chapter3Colour.dust(0x8A868C, 1.2F), this.getX(), this.getY() - 0.4, this.getZ(), 10, 0.6, 0.2, 0.6, 0.0);
         this.sound(SoundEvents.WOOL_BREAK, 1.2F, 0.7F);
      }
      if (since >= 34) {
         Chapter3Cloth bolt = this.meals.remove(0);
         int pattern = Math.round(bolt.drop());
         bolts++;
         bolt.eaten(true);
         this.entityData.set(HUE, pattern);
         this.sound(SoundEvents.PHANTOM_AMBIENT, 1.6F, 0.8F);
         Ruddock.say(one, "Tess", "c3_scenes", pattern == STRIPES ? "ate.stripes" : pattern == RINGS ? "ate.rings" : "ate.waves", 4);
         this.act(Chapter3Parts.FLY);
         this.next = 14;
      }
   }

   /** Rings: one lies where the hunter stands, fills, and bursts. */
   private void shake(int since, ServerPlayer one) {
      this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
      this.face(one.position(), 10.0F);
      if (since == 8) {
         this.ring = new Vec3(one.getX(), this.storey, one.getZ());
         this.bursts = this.tickCount + 28;
         this.sound(SoundEvents.SAND_FALL, 1.4F, 0.7F);
      }
      if (since > 40) {
         this.act(Chapter3Parts.FLY);
         this.next = 26;
      }
   }

   /** Waves: up, down, and one runs out along the boards. */
   private void slam(int since) {
      if (since < 15) {
         this.setDeltaMovement(0.0, this.getY() < this.storey + 2.6 ? 0.14 : 0.0, 0.0);
      } else if (since < 22) {
         this.setDeltaMovement(0.0, -0.8, 0.0);
      } else {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
      }
      if (since == 19) {
         this.ripples.add(new Ripple(new Vec3(this.getX(), this.storey, this.getZ()), this.tickCount));
         this.sound(SoundEvents.WOOD_BREAK, 1.4F, 0.5F);
      }
      if (since > 40) {
         this.act(Chapter3Parts.FLY);
         this.next = 26;
      }
   }

   private void hazards() {
      if (this.ring == null && this.ripples.isEmpty()) {
         return;
      }
      ServerLevel level = (ServerLevel)this.level();
      ServerPlayer one = this.near(30.0);
      if (this.ring != null) {
         int left = this.bursts - this.tickCount;
         Vec3 at = this.ring;
         if (left > 0 && left % 3 == 0) {
            for (int i = 0; i < 16; i++) {
               double a = i * 0.3927;
               level.sendParticles(Chapter3Colour.dust(0x57535A, 1.0F), at.x + Math.cos(a) * 2.4, at.y + 0.15, at.z + Math.sin(a) * 2.4, 1, 0.0, 0.0, 0.0, 0.0);
            }
            double wide = 1.1 * (1.0 - left / 28.0);
            level.sendParticles(Chapter3Colour.dust(0xB5B1B6, 1.1F), at.x, at.y + 0.15, at.z, 6, wide, 0.04, wide, 0.0);
         } else if (left <= 0) {
            this.ring = null;
            level.sendParticles(Chapter3Colour.dust(0xCFCBCF, 2.0F), at.x, at.y + 0.8, at.z, 60, 1.1, 0.7, 1.1, 0.0);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 1.0F, 0.9F);
            if (one != null && one.position().subtract(at).horizontalDistance() < 2.5 && Math.abs(one.getY() - at.y) < 2.5) {
               strike(this, one, BIG);
            }
         }
      }
      this.ripples.removeIf(wave -> {
         double wide = (this.tickCount - wave.began) * 0.34;
         int many = 8 + (int)(wide * 5);
         for (int i = 0; i < many; i++) {
            double a = i * 6.2832 / many;
            level.sendParticles(Chapter3Colour.dust(i % 3 == 0 ? 0xF4F2F4 : 0x6E6A72, 1.3F), wave.from.x + Math.cos(a) * wide, wave.from.y + 0.22, wave.from.z + Math.sin(a) * wide, 1, 0.04, 0.08, 0.04, 0.0);
         }
         if (one != null && Math.abs(one.position().subtract(wave.from).horizontalDistance() - wide) < 0.4 && Math.abs(one.getY() - wave.from.y) < 0.4 && one.onGround()) {
            strike(this, one, WAVE);
         }
         return wide > 8.5;
      });
   }

   static final int TOOK = 0, MISSED = 1, PARRIED = 2;

   /** One blow of this share of the hunter's health: taken, missed (dodged, blocked), or parried. */
   static int strike(Monster by, ServerPlayer one, float much) {
      boolean ready = Sys.data(one).time("parry.until") >= by.level().getGameTime();
      share = much;
      one.invulnerableTime = 0;
      boolean took = one.hurt(by.damageSources().mobAttack(by), 6.0F);
      share = 0.0F;
      return took ? TOOK : ready && Sys.data(one).time("parry.until") == 0L ? PARRIED : MISSED;
   }

   // ---------------------------------------------------------------- a body in the air

   @Override
   public void travel(Vec3 input) {
      if (this.isControlledByLocalInstance()) {
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.92));
      }
      this.calculateEntityAnimation(false);
   }

   @Override
   protected void checkFallDamage(double y, boolean ground, BlockState state, BlockPos pos) {
   }

   /** They go through a web as if it were theirs. */
   @Override
   public void makeStuckInBlock(BlockState state, Vec3 slow) {
   }

   @Override
   public boolean onClimbable() {
      return false;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean sipped = !this.level().isClientSide && this.sipping(), hit = super.hurt(source, amount);
      if (hit && sipped) {
         this.spilt();
      }
      if (hit && !this.level().isClientSide && this.mode == SIT && this.isAlive() && this.getClass() == Chapter3Moth.class) {
         this.wake();
      }
      if (hit && !this.level().isClientSide) {
         ((ServerLevel)this.level()).sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.3, this.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
      }
      return hit;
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
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.PHANTOM_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.WOOL_BREAK;
   }

   @Override
   public float getVoicePitch() {
      return this.big() ? 1.1F : 1.7F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("Mode", this.mode == LAMP || this.mode == SIP ? HUNT : this.mode);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.mode = tag.getInt("Mode");
      this.act(this.mode == SIT ? Chapter3Parts.PERCH : Chapter3Parts.FLY);
   }
}
