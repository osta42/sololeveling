package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The two dead armies of gate a1, red and slate, whom nobody told to stop. Asleep they fence with each other, the same three
 * blows for ever. Awake they fight the hunters together and take no care of each other: a blow that passes through a soldier
 * of the other army hurts him.
 */
public abstract class GateA1Soldier extends FloorMob {
   /** Bits seen by the art: whose side he is on; that he fences in his sleep, and is the second of the two; that he rose again. */
   public static final int SLATE = 0, PAIR = 1, SECOND = 2, RISEN = 3;
   /** Struck down under his standard, and about to get up again. */
   public static final int DOWN = 90;
   /** How long the three blows of the fencers take before they begin again. */
   public static final int LOOP = 72;
   /** Everyone hit by the blow going on. */
   protected final Set<UUID> hit = GateA1Blows.none();
   /** The blow going on was parried. */
   protected boolean turned;
   private GateA1Run.Standard under;
   private final int[] ready = new int[8];

   protected GateA1Soldier(EntityType<? extends GateA1Soldier> type, Level level) {
      super(type, level);
   }

   protected GateA1Soldier(EntityType<? extends GateA1Soldier> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   // ---------------------------------------------------------------- whose he is

   public boolean slate() {
      return this.flag(SLATE);
   }

   GateA1Soldier side(boolean slate) {
      this.flag(SLATE, slate);
      return this;
   }

   GateA1Soldier fencing(boolean second) {
      this.flag(PAIR, true);
      this.flag(SECOND, second);
      return this;
   }

   public boolean elite() {
      return false;
   }

   protected String army(String name) {
      return name + (this.slate() ? "_slate" : "_red");
   }

   GateA1Run run() {
      return this.stage instanceof GateStage gate ? GateA1Run.of(gate) : null;
   }

   /** His fellows who are up, himself among them. */
   protected <T extends GateA1Soldier> List<T> fellows(Class<T> kind, boolean sameArmy, double reach) {
      List<T> all = this.level().getEntitiesOfClass(kind, this.getBoundingBox().inflate(reach, 6.0, reach), m -> m.isAlive() && !m.asleep() && (!sameArmy || m.slate() == this.slate()));
      all.sort(Comparator.comparingInt(net.minecraft.world.entity.Entity::getId));
      return all;
   }

   // ---------------------------------------------------------------- the fight's order

   /** At most two strike one hunter in the same twelve ticks. */
   protected boolean turn(ServerPlayer hunter) {
      if (this.stage == null) {
         return true;
      }
      String key = "turn" + hunter.getId();
      int window = this.stage.age / 12, was = this.stage.memory.getOrDefault(key, 0), count = was / 8 == window ? was % 8 : 0;
      if (count >= 2) {
         return false;
      }
      this.stage.memory.put(key, window * 8 + count + 1);
      return true;
   }

   /** This attack has rested long enough. */
   protected boolean ready(int act) {
      return this.tickCount >= this.ready[act - FIRST];
   }

   protected void rest(int act, int ticks) {
      this.ready[act - FIRST] = this.tickCount + ticks;
   }

   @Override
   protected void act(int act) {
      super.act(act);
      this.hit.clear();
      this.turned = false;
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.turned = true;
   }

   /** The hunter farthest back, for those who look for them. */
   protected ServerPlayer rearmost() {
      ServerPlayer best = null;
      for (ServerPlayer player : this.hunters(30.0)) {
         if (best == null || player.distanceToSqr(this) > best.distanceToSqr(this)) {
            best = player;
         }
      }
      return best;
   }

   /** Under the twist that makes them burst, that hurts the other army too. */
   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.stage instanceof GateStage gate && gate.twist == GateRoll.Twist.BURST_ON_DEATH) {
         double x = this.getX(), y = this.getY(), z = this.getZ();
         boolean slate = this.slate();
         gate.after(20, () -> {
            for (GateA1Soldier other : gate.level.getEntitiesOfClass(GateA1Soldier.class, new net.minecraft.world.phys.AABB(x - 3.5, y - 2, z - 3.5, x + 3.5, y + 3, z + 3.5))) {
               if (other.isAlive() && other.slate() != slate && !other.asleep()) {
                  gate.hurt(other, 0.35F);
               }
            }
         });
      }
   }

   // ---------------------------------------------------------------- asleep, waking, down

   @Override
   protected int waking() {
      return 32;
   }

   @Override
   protected void always(ServerLevel level) {
      if (this.asleep()) {
         if (this.flag(PAIR) && !this.flag(SECOND)) {
            int t = (int)(level.getGameTime() % LOOP);
            if (t == 12 || t == 30 || t == 48) {
               this.sound(SoundEvents.ANVIL_PLACE, 0.28F, t == 48 ? 1.55F : 1.9F);
            }
         }
      } else if (this.act() == WAKE) {
         // ten ticks of nothing; then the heads turn, then the bodies
         ServerPlayer hunter = this.closest();
         if (hunter != null && this.age > 18) {
            this.face(hunter.getX(), hunter.getZ(), 11.0F);
         }
      }
   }

   @Override
   protected float floorHealth() {
      GateA1Run run = this.act() == DOWN || this.asleep() ? null : this.run();
      return run != null && run.covering(this) != null ? 1.0F : 0.0F;
   }

   @Override
   protected void spent(ServerLevel level) {
      GateA1Run run = this.run();
      this.under = run == null ? null : run.covering(this);
      if (this.under != null) {
         this.under.left--;
         this.act(DOWN);
         this.sound(SoundEvents.SKELETON_DEATH, 0.8F, 0.7F);
      }
   }

   @Override
   protected boolean canReel() {
      return this.act() != DOWN && super.canReel();
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.act() == DOWN || super.untouched(source);
   }

   @Override
   protected final void attack(ServerLevel level, int act) {
      if (act != DOWN) {
         this.blow(level, act);
         return;
      }
      GateA1Blows.stand(this);
      if (this.under == null || !this.under.stands()) {
         // the colours went down first: so does he
         this.kill();
      } else if (this.age == 24) {
         this.sound(SoundEvents.SKELETON_AMBIENT, 1.0F, 0.6F);
         Fx.shards(level, this.getX(), this.getY() + 0.3, this.getZ(), 14, 0.5, 0.2, 0xFFF3B8);
      } else if (this.age >= 40) {
         this.under = null;
         this.flag(RISEN, true);
         this.setHealth(this.getMaxHealth() * 0.5F);
         this.done(20);
      }
   }

   /** One tick of an attack of his own. */
   protected abstract void blow(ServerLevel level, int act);

   /** Pushes a hunter away with whatever he has in his hands. */
   protected void shove(double reach, float power, double thrown) {
      GateA1Blows.sweep(this, reach, 110.0F, 0.0F, power, thrown, 2.5, null);
   }

   // ---------------------------------------------------------------- Standfast

   /** The shield and the pike: do not come at him from the front. */
   public static final class Standfast extends GateA1Soldier {
      public static final int THRUST = FIRST, SHOVE = FIRST + 1, KNEEL = FIRST + 2;
      private int stung;

      public Standfast(EntityType<? extends Standfast> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return this.army("standfast");
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         ServerPlayer near = this.closest();
         if (near != null) {
            hunter = near;
            distance = flat(this.getX(), this.getZ(), hunter);
         }
         this.hold(hunter, distance);
         if (this.gap > 0) {
            return;
         }
         float off = this.off(hunter);
         boolean whirls = this.fellows(Unhorser.class, false, 12.0).stream().anyMatch(u -> u.act() == Unhorser.DRAG && u.age < 20);
         if (this.ready(KNEEL) && off < 25.0F && (whirls && distance < 9.0 || distance > 3.4 && distance < 6.5 && this.random.nextInt(24) == 0) && this.turn(hunter)) {
            this.act(KNEEL);
         } else if (distance < 2.4 && off < 50.0F && this.ready(SHOVE) && this.turn(hunter)) {
            this.act(SHOVE);
         } else if (distance < 4.2 && off < 18.0F && this.turn(hunter)) {
            this.act(THRUST);
         }
      }

      /** Shoulder to shoulder with the others of his army, between the hunter and whoever shoots from behind. */
      private void hold(ServerPlayer hunter, double distance) {
         List<Standfast> line = this.fellows(Standfast.class, true, 9.0);
         Standfast first = line.isEmpty() ? this : line.getFirst();
         double x = hunter.getX(), z = hunter.getZ(), stop = 3.4;
         if (first != this) {
            int place = line.indexOf(this);
            double side = (place + 1) / 2 * (place % 2 == 0 ? -1.15 : 1.15), a = Math.toRadians(first.getYRot());
            x = first.getX() - Math.cos(a) * side;
            z = first.getZ() - Math.sin(a) * side;
            stop = 0.35;
         } else if (distance > 5.0) {
            List<Fletcher> bows = this.fellows(Fletcher.class, true, 20.0);
            if (!bows.isEmpty()) {
               Vec3 bow = bows.getFirst().position(), way = hunter.position().subtract(bow).multiply(1.0, 0.0, 1.0);
               if (way.length() > 7.0) {
                  way = way.normalize().scale(Math.max(5.0, way.length() - 4.5));
                  x = bow.x + way.x;
                  z = bow.z + way.z;
                  stop = 0.6;
               }
            }
         }
         double far = Math.hypot(x - this.getX(), z - this.getZ());
         if (far <= stop) {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 4.0F);
         } else if (distance > 7.0 || Math.abs(hunter.getY() - this.getY()) > 1.0 || !this.hasLineOfSight(hunter)) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(x, hunter.getY(), z, 1.0);
            }
         } else {
            // near them he keeps his shield towards them, whichever way his feet go
            this.face(hunter.getX(), hunter.getZ(), 4.0F);
            double v = Math.min(0.1, far);
            this.getNavigation().stop();
            this.setDeltaMovement((x - this.getX()) / far * v, this.getDeltaMovement().y, (z - this.getZ()) / far * v);
         }
         if (this.tickCount % 14 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
            this.sound(SoundEvents.WOOD_STEP, 0.7F, 0.7F);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == THRUST) {
            if (this.age < 8 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 4.0F);
            }
            if (this.age == 12) {
               this.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 0.7F);
               GateA1Blows.sweep(this, 4.2, 30.0F, 0.0F, 0.8F, 2.0, 2.5, null);
               GateA1Blows.cut(this, this.slate(), 0.35F, 0.1F, null, e -> e.distanceTo(this) < 4.4 && GateA1Blows.within(this, e, 30.0F, 0.0F));
            }
            if (this.age >= 26) {
               this.done(40);
            }
         } else if (act == SHOVE) {
            if (this.age == 1) {
               this.sound(SoundEvents.RAVAGER_AMBIENT, 0.6F, 1.5F);
            }
            if (this.age == 14) {
               this.sound(SoundEvents.SHIELD_BLOCK, 1.2F, 0.8F);
               this.lunge(0.35, 0.0);
               this.shove(2.4, 0.5F, 6.0);
            }
            if (this.age >= 28) {
               this.rest(SHOVE, 60);
               this.done(24);
            }
         } else if (act == KNEEL) {
            if (this.age == 1) {
               this.sound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.6F);
               this.stung = 0;
            }
            if (this.age % 4 == 0 && this.age < 76) {
               Vec3 to = this.ahead(1.0).subtract(this.position());
               GateA1Blows.lane(level, this.getX(), this.getY(), this.getZ(), to.x, to.z, 5.2, 0.6, this.age < 16 ? GateA1Blows.STRAW : 0xE0B060);
            }
            if (this.age >= 16 && this.age < 76 && this.age >= this.stung) {
               Vec3 to = this.ahead(1.0).subtract(this.position());
               int before = this.hit.size();
               this.hit.clear();
               if (GateA1Blows.run(this, this.getX() + to.x * 1.7, this.getZ() + to.z * 1.7, to.x, to.z, 3.5, 0.5, 0.9F, 3.0, false, Wounds.Kind.BLEED, this.hit) > 0 || this.hit.size() > before) {
                  this.stung = this.age + 20;
                  this.sound(SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.7F);
               }
               if (this.age % 20 == 16) {
                  GateA1Blows.cut(this, this.slate(), 0.35F, 0.1F, null, e -> GateA1Blows.in(e, this.getX(), this.getZ(), to.x, to.z, 5.2, 0.6) && e.getDeltaMovement().horizontalDistanceSqr() > 0.01);
               }
            }
            if (this.age >= 90) {
               this.rest(KNEEL, 200);
               this.done(90);
            }
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter && !Combat.staggered(this) && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            float off = this.off(hunter);
            boolean guard = this.act() == REST || this.act() == KNEEL;
            if (guard && off <= 40.0F) {
               this.sound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.8F + this.random.nextFloat() * 0.2F);
               boolean landed = super.hurt(source, amount * 0.3F);
               if (landed) {
                  // what the shield takes goes into his arms
                  Combat.addPosture(this, amount * 0.7F, hunter);
               }
               return landed;
            }
            if (this.act() == KNEEL && off > 115.0F) {
               amount *= 1.3F;
            }
         }
         return super.hurt(source, amount);
      }
   }

   // ---------------------------------------------------------------- Unhorser

   /** The hook and the rope: he wants you off your feet. */
   public static final class Unhorser extends GateA1Soldier {
      public static final int HOOK = FIRST, VAULT = FIRST + 1, DRAG = FIRST + 2;
      private Vec3 to = Vec3.ZERO;
      private double dx, dz;

      public Unhorser(EntityType<? extends Unhorser> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return this.army("unhorser");
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         ServerPlayer back = this.rearmost();
         if (back != null && this.gap == 1) {
            this.prey(back);
            hunter = back;
            distance = flat(this.getX(), this.getZ(), hunter);
         }
         List<Unhorser> all = this.fellows(Unhorser.class, false, 24.0);
         double a = this.tickCount * 0.018 + Math.PI * 2 * Math.max(0, all.indexOf(this)) / Math.max(1, all.size());
         boolean in = this.gap <= 0;
         if (distance > 9.0 || Math.abs(hunter.getY() - this.getY()) > 2.0) {
            this.stalk(hunter, 5.0, 1.1);
         } else if (this.tickCount % 6 == 0) {
            double r = in ? 3.4 : 5.5;
            this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * r, hunter.getY(), hunter.getZ() + Math.sin(a) * r, in ? 1.2 : 1.0);
         }
         if (this.getNavigation().isDone()) {
            this.face(hunter.getX(), hunter.getZ(), 16.0F);
         }
         if (!in || Math.abs(hunter.getY() - this.getY()) > 3.0 && !this.ready(VAULT)) {
            return;
         }
         if (distance > 3.5 && distance < 6.3 && this.ready(DRAG) && Holds.can(hunter) && this.hasLineOfSight(hunter) && this.turn(hunter)) {
            this.act(DRAG);
         } else if (distance > 2.5 && distance < 8.0 && this.ready(VAULT) && this.hasLineOfSight(hunter) && this.turn(hunter)) {
            this.act(VAULT);
         } else if (distance < 4.2 && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.turn(hunter)) {
            this.act(HOOK);
         }
      }

      private void aim(ServerPlayer hunter, float speed) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
         Vec3 way = this.ahead(1.0).subtract(this.position());
         this.dx = way.x;
         this.dz = way.z;
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == HOOK) {
            if (this.age <= 9) {
               this.aim(hunter, 16.0F);
            }
            if (this.age == 2 || this.age == 8) {
               this.sound(SoundEvents.CHAIN_STEP, 1.0F, 0.6F);
            }
            if (this.age % 3 == 1 && this.age < 14) {
               GateA1Blows.lane(level, this.getX(), this.getY(), this.getZ(), this.dx, this.dz, 4.4, 0.7, GateA1Blows.STRAW);
            }
            if (this.age == 14) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
               for (ServerPlayer p : this.hunters(8.0)) {
                  // along the ground: whoever is in the air when it comes has leapt over it
                  if (GateA1Blows.in(p, this.getX(), this.getZ(), this.dx, this.dz, 4.4, 0.7) && p.getY() - this.getY() < 0.55 && p.getY() - this.getY() > -1.5
                     && Fight.hurt(p, this.damageSources().mobAttack(this), this.power(0.6F))) {
                     Fight.throwBack(p, p.getX() * 2 - this.getX(), p.getZ() * 2 - this.getZ(), 3.0, 0.24);
                  }
               }
               GateA1Blows.cut(this, this.slate(), 0.35F, 0.1F, null, e -> GateA1Blows.in(e, this.getX(), this.getZ(), this.dx, this.dz, 4.4, 0.7));
            }
            if (this.age >= 28) {
               this.done(50);
            }
         } else if (act == VAULT) {
            if (this.age == 1 && hunter != null) {
               Vec3 way = hunter.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
               this.to = hunter.position().add(way.scale(1.9));
               if (!level.noBlockCollision(this, this.getBoundingBox().move(this.to.subtract(this.position())).move(0.0, 0.3, 0.0))) {
                  this.to = hunter.position();
               }
               this.sound(SoundEvents.CHAIN_STEP, 1.0F, 1.2F);
               this.markExactly(this.to.x, this.to.y, this.to.z, 1.6, 28, 0.7F, GateA1Blows.STRAW, null);
            }
            if (hunter != null && this.age < 16) {
               this.face(this.to.x, this.to.z, 18.0F);
            }
            if (this.age == 16) {
               this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.6F, 1.5F);
               Vec3 way = this.to.subtract(this.position());
               Fight.fling(this, this.to, Math.max(0.3, way.horizontalDistance() / 12.0));
            }
            if (this.age == 30 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 180.0F);
            }
            if (this.age >= 42) {
               this.rest(VAULT, 150);
               this.done(40);
            }
         } else if (act == DRAG) {
            if (this.age <= 11) {
               this.aim(hunter, 14.0F);
            }
            if (this.age < 18) {
               if (this.age % 5 == 1) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.1F, 0.8F + this.age * 0.04F);
               }
               if (this.age % 3 == 1) {
                  GateA1Blows.lane(level, this.getX(), this.getY(), this.getZ(), this.dx, this.dz, 6.5, 0.8, GateA1Blows.STRAW);
               }
            } else if (this.age == 18) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.3F);
               ServerPlayer first = null;
               for (ServerPlayer p : this.hunters(10.0)) {
                  if (GateA1Blows.in(p, this.getX(), this.getZ(), this.dx, this.dz, 6.5, 0.8) && Math.abs(p.getY() - this.getY()) < 2.0 && (first == null || p.distanceToSqr(this) < first.distanceToSqr(this))) {
                     first = p;
                  }
               }
               if (first != null && Fight.hurt(first, this.damageSources().mobAttack(this), this.power(0.4F))) {
                  Wounds.add(first, Wounds.Kind.BLEED, this, 1);
                  Vec3 near = first.position().subtract(this.position());
                  if (near.horizontalDistance() > 3.2) {
                     // the rope comes in before he runs with it
                     Fight.throwBack(first, first.getX() * 2 - this.getX(), first.getZ() * 2 - this.getZ(), near.horizontalDistance() - 2.0, 0.2);
                  }
                  Holds.seize(this, first, 20, 2.0, 0.1, p -> Holds.toss(this, p, 5.0, this.power(0.4F)));
               }
            } else if (Holds.of(this) != null && this.age < 40) {
               // backwards, towards the nearest pike of his own
               List<Standfast> pikes = this.fellows(Standfast.class, false, 16.0);
               if (!pikes.isEmpty()) {
                  Standfast pike = pikes.getFirst();
                  this.face(this.getX() * 2 - pike.getX(), this.getZ() * 2 - pike.getZ(), 9.0F);
               }
               GateA1Blows.go(this, GateA1Blows.free(this, -1.0, 0.0F) ? -0.3 : 0.0);
            }
            if (this.age >= 46) {
               this.rest(DRAG, 220);
               this.done(60);
            }
         }
      }

      @Override
      protected int dying() {
         return 20;
      }
   }

   // ---------------------------------------------------------------- Fletcher

   /** The bow: mind the arrows that missed. They stay in the ground, and he can call them back. */
   public static final class Fletcher extends GateA1Soldier {
      public static final int LOOSE = FIRST, RAIN = FIRST + 1, CALL = FIRST + 2;
      private static final double FLIES = 1.8;

      private static final class Shot {
         Vec3 from, way;
         double length;
         int age;
         float power;
         boolean back, over;
         FloorProp prop;
      }

      private final List<Shot> shots = new ArrayList<>();
      /** Those that hit nobody, where they stand. */
      private final List<FloorProp> stuck = new ArrayList<>();
      private Vec3 aim = Vec3.ZERO;
      private int empty, fell;

      public Fletcher(EntityType<? extends Fletcher> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return this.army("fletcher");
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         ServerPlayer back = this.rearmost();
         if (back != null && this.gap == 1 && this.hasLineOfSight(back)) {
            this.prey(back);
            hunter = back;
            distance = flat(this.getX(), this.getZ(), hunter);
         }
         boolean sees = this.hasLineOfSight(hunter);
         if (distance < 5.0 && this.tickCount > this.fell + 80) {
            this.fell = this.tickCount;
            Vec3 way = this.position().subtract(hunter.position()).multiply(1.0, 0.0, 1.0).normalize().scale(6.0);
            this.getNavigation().moveTo(this.getX() + way.x, this.getY(), this.getZ() + way.z, 1.35);
         } else if (this.tickCount > this.fell + 26) {
            if (distance > 18.0 || !sees) {
               if (this.tickCount % 10 == 0) {
                  this.getNavigation().moveTo(hunter, 1.0);
               }
            } else {
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
         }
         if (this.gap > 0 || !sees || this.tickCount < this.empty || this.tickCount < this.fell + 14) {
            return;
         }
         ServerPlayer mark = hunter;
         if (this.stuck.size() >= 4 && this.ready(CALL) && this.crossed() && this.turn(mark)) {
            this.act(CALL);
         } else if (distance > 7.0 && this.ready(RAIN) && this.turn(mark)) {
            this.act(RAIN);
         } else if (distance < 24.0 && this.turn(mark)) {
            this.act(LOOSE);
         }
      }

      /** Somebody stands between him and one of his arrows. */
      private boolean crossed() {
         for (FloorProp arrow : this.stuck) {
            for (ServerPlayer p : this.hunters(26.0)) {
               if (GateA1Field.segment(p.getX(), p.getZ(), arrow.getX(), arrow.getZ(), this.getX(), this.getZ()) < 1.6) {
                  return true;
               }
            }
         }
         return false;
      }

      private Vec3 hand() {
         return this.position().add(0.0, 1.55, 0.0);
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == LOOSE) {
            if (this.age <= 9 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
               this.aim = hunter.position().add(0.0, 1.0, 0.0);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 0.9F, 0.6F);
            }
            if (this.age % 2 == 1 && this.age < 14) {
               Vec3 from = this.hand(), way = this.aim.subtract(from).normalize();
               GateA1Blows.line(level, from.add(way), from.add(way.scale(Math.min(26.0, this.aim.distanceTo(from) + 4.0))), this.age > 9 ? 0xFFFFFF : GateA1Blows.STRAW, 1.1);
            }
            if (this.age == 14) {
               this.sound(SoundEvents.ARROW_SHOOT, 1.2F, 0.8F);
               Vec3 from = this.hand();
               this.shoot(level, from, this.aim.subtract(from).normalize(), 26.0, 0.7F, false);
            }
            if (this.age >= 24) {
               this.done(40);
            }
         } else if (act == RAIN) {
            if (this.age == 1 && hunter != null) {
               this.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 0.9F, 0.5F);
               // across the way they are going, not on top of them
               Vec3 goes = hunter.getDeltaMovement().multiply(1.0, 0.0, 1.0);
               Vec3 way = goes.lengthSqr() > 0.004 ? goes.normalize() : hunter.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
               Vec3 mid = hunter.position().add(way.scale(2.8));
               for (int i = -1; i <= 1; i++) {
                  double x = mid.x - way.z * i * 2.7, z = mid.z + way.x * i * 2.7, y = hunter.getY();
                  this.markExactly(x, y, z, 1.3, 38, 0.6F, GateA1Blows.STRAW, () -> {
                     this.stick(new Vec3(x, y + 0.35, z), this.random.nextFloat() * 360.0F, 70.0F);
                     GateA1Blows.cut(this, this.slate(), 0.35F, 0.1F, null, e -> Math.hypot(e.getX() - x, e.getZ() - z) < 1.4);
                  });
               }
            }
            if (this.age == 24) {
               this.sound(SoundEvents.ARROW_SHOOT, 1.2F, 0.6F);
               for (int i = -1; i <= 1; i++) {
                  FloorProp up = this.prop(this.hand().add(0.0, 0.8, 0.0), this.getYRot() + i * 9.0F, 200);
                  if (up != null) {
                     up.passing(16);
                  }
               }
            }
            if (this.age >= 40) {
               this.rest(RAIN, 140);
               this.done(60);
            }
         } else if (act == CALL) {
            GateA1Blows.stand(this);
            if (this.age == 1) {
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 0.7F);
               this.stuck.removeIf(FloorProp::isRemoved);
               this.stuck.forEach(a -> a.state(a.state() - 1000));
            }
            if (this.age < 20 && this.age % 3 == 1) {
               for (FloorProp arrow : this.stuck) {
                  GateA1Blows.line(level, arrow.position(), this.hand(), GateA1Blows.STRAW, 0.9);
               }
            }
            if (this.age == 20) {
               this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2F, 0.6F);
               for (FloorProp arrow : this.stuck) {
                  Vec3 from = arrow.position(), way = this.hand().subtract(from);
                  if (way.length() < 24.0) {
                     this.shoot(level, from, way.normalize(), way.length(), 0.35F, true);
                  }
                  arrow.discard();
               }
               this.stuck.clear();
            }
            if (this.age >= 34) {
               this.empty = this.tickCount + 40;
               this.rest(CALL, 180);
               this.done(40);
            }
         }
      }

      private FloorProp prop(Vec3 at, float yaw, int state) {
         if (this.stage == null) {
            return null;
         }
         return this.stage.prop("arrow", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), yaw, state);
      }

      private void shoot(ServerLevel level, Vec3 from, Vec3 way, double most, float power, boolean back) {
         HitResult wall = back ? null : level.clip(new ClipContext(from, from.add(way.scale(most)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         Shot shot = new Shot();
         shot.from = from;
         shot.way = way;
         shot.length = wall == null ? most : wall.getLocation().distanceTo(from);
         shot.power = power;
         shot.back = back;
         float yaw = (float)Math.toDegrees(Math.atan2(-way.x, way.z)), pitch = (float)Math.toDegrees(Math.asin(-way.y));
         // the art lets it fly: 1000, its fall in degrees, and for how many ticks
         shot.prop = this.prop(from, yaw, 1000 + (Math.round(pitch) + 90) * 100 + Math.clamp((int)Math.ceil(shot.length / FLIES), 1, 99));
         this.shots.add(shot);
      }

      private void stick(Vec3 at, float yaw, float pitch) {
         this.stuck.removeIf(FloorProp::isRemoved);
         if (!this.isAlive()) {
            return;
         }
         while (this.stuck.size() >= 9) {
            this.stuck.removeFirst().discard();
         }
         FloorProp one = this.prop(at, yaw, -90 - Math.round(pitch));
         if (one != null) {
            this.stuck.add(one);
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         for (Iterator<Shot> it = this.shots.iterator(); it.hasNext();) {
            Shot shot = it.next();
            double a = shot.age * FLIES, b = Math.min(shot.length, a + FLIES);
            shot.age++;
            for (ServerPlayer p : this.hunters(40.0)) {
               Vec3 mid = p.position().add(0.0, p.getBbHeight() * 0.5, 0.0), rel = mid.subtract(shot.from);
               double t = Math.clamp(rel.dot(shot.way), a, b);
               Vec3 at = shot.from.add(shot.way.scale(t));
               if (!shot.over && Math.hypot(at.x - mid.x, at.z - mid.z) < 0.65 && Math.abs(at.y - mid.y) < 1.15 && (!shot.back || this.hit(p))) {
                  if (Fight.hurt(p, this.damageSources().mobAttack(this), this.power(shot.power)) && shot.back) {
                     Wounds.add(p, Wounds.Kind.BLEED, this, 1);
                  }
                  shot.over = true;
               }
            }
            GateA1Blows.cut(this, this.slate(), 0.35F, 0.1F, null, e -> {
               Vec3 rel = e.position().add(0.0, 1.0, 0.0).subtract(shot.from);
               double t = rel.dot(shot.way);
               if (shot.over || t < a || t >= b || rel.subtract(shot.way.scale(t)).length() > 0.9) {
                  return false;
               }
               shot.over = true;
               return true;
            });
            if (shot.over || b >= shot.length) {
               it.remove();
               if (shot.prop != null) {
                  shot.prop.discard();
               }
               if (!shot.over && !shot.back) {
                  this.stick(shot.from.add(shot.way.scale(shot.length - 0.3)), (float)Math.toDegrees(Math.atan2(-shot.way.x, shot.way.z)), (float)Math.toDegrees(Math.asin(-shot.way.y)));
                  level.playSound(null, shot.from.x + shot.way.x * shot.length, shot.from.y, shot.from.z + shot.way.z * shot.length, SoundEvents.ARROW_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.8F);
               }
            }
         }
      }

      private int calls, callsFrom;

      /** Two of the arrows that come back hurt one hunter, no more. */
      private boolean hit(ServerPlayer p) {
         if (this.tickCount - this.callsFrom > 30) {
            this.callsFrom = this.tickCount;
            this.calls = 0;
         }
         return this.calls++ < 2 * Math.max(1, this.hunters(30.0).size());
      }

      @Override
      public void remove(RemovalReason reason) {
         if (!this.level().isClientSide) {
            for (Shot shot : this.shots) {
               if (shot.prop != null) {
                  shot.prop.discard();
               }
            }
            this.shots.clear();
            for (FloorProp arrow : this.stuck) {
               // they fall over with him
               arrow.state((arrow.state() <= -1000 ? arrow.state() + 1000 : arrow.state()) - 2000);
               arrow.passing(24);
            }
            this.stuck.clear();
         }
         super.remove(reason);
      }

      @Override
      protected int dying() {
         return 20;
      }
   }

   // ---------------------------------------------------------------- Lancer

   /** The Marshal's own cavalry: let him come, then be elsewhere. One creature, never two. */
   public static final class Lancer extends GateA1Soldier {
      public static final int CHARGE = FIRST, CUT = FIRST + 1, STAMP = FIRST + 2, DAZED = FIRST + 3, THROWN = FIRST + 4;
      private double x, z, dx, dz, length;

      public Lancer(EntityType<? extends Lancer> type, Level level) {
         super(type, level, BossEvent.BossBarColor.RED);
      }

      @Override
      public String shape() {
         return "lancer";
      }

      @Override
      public boolean elite() {
         return true;
      }

      @Override
      protected double throwing() {
         return 4.0;
      }

      /** The one with the most hunters in one line behind them. */
      private ServerPlayer best(ServerPlayer hunter) {
         ServerPlayer best = hunter;
         int most = 0;
         for (ServerPlayer p : this.hunters(28.0)) {
            Vec3 way = p.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
            int n = (int)this.hunters(30.0).stream().filter(o -> GateA1Blows.in(o, this.getX(), this.getZ(), way.x, way.z, 28.0, 1.5)).count();
            if (n > most) {
               most = n;
               best = p;
            }
         }
         return best;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance > 20.0 || Math.abs(hunter.getY() - this.getY()) > 2.5 || !this.hasLineOfSight(hunter)) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(hunter, 1.0);
            }
         } else {
            // a curve round them, always clockwise; two of them ride opposite each other
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.34, r = 11.0;
            GateA1Blows.ride(this, hunter.getX() + Math.cos(a) * r, hunter.getZ() + Math.sin(a) * r, 0.27, 7.0F);
         }
         if (this.tickCount % 9 == 0) {
            this.sound(SoundEvents.SKELETON_HORSE_GALLOP_WATER, 0.7F, 0.8F);
         }
         if (this.gap > 0) {
            return;
         }
         if (distance < 3.0 && this.ready(STAMP) && this.turn(hunter)) {
            this.act(STAMP);
         } else if (distance < 3.6 && this.ready(CUT) && this.turn(hunter)) {
            this.act(CUT);
         } else if (distance > 6.0 && distance < 20.0 && this.ready(CHARGE) && Math.abs(hunter.getY() - this.getY()) < 1.5 && this.hasLineOfSight(hunter) && this.turn(hunter)) {
            this.prey(this.best(hunter));
            this.act(CHARGE);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case CHARGE -> this.charge(level, hunter);
            case CUT -> {
               if (hunter != null && this.age < 9) {
                  // he turns so that they come to be on his left, where the sabre is
                  this.face(hunter.getX() + (hunter.getZ() - this.getZ()) * 0.8, hunter.getZ() - (hunter.getX() - this.getX()) * 0.8, 9.0F);
               }
               GateA1Blows.go(this, this.age < 18 && GateA1Blows.free(this, 1.5, 0.0F) ? 0.16 : 0.0);
               if (this.age == 14) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.8F);
                  GateA1Blows.sweep(this, 3.4, 120.0F, -60.0F, 0.7F, 4.0, 3.0, null);
                  GateA1Blows.cut(this, false, 0.35F, 0.1F, null, e -> e.distanceTo(this) < 3.6 && GateA1Blows.within(this, e, 120.0F, -60.0F));
               }
               if (this.age >= 26) {
                  this.rest(CUT, 45);
                  this.done(20);
               }
            }
            case STAMP -> {
               GateA1Blows.stand(this);
               if (this.age == 1) {
                  this.sound(SoundEvents.SKELETON_HORSE_AMBIENT, 1.4F, 0.6F);
                  Vec3 at = this.ahead(1.4);
                  this.markExactly(at.x, this.getY(), at.z, 2.6, 22, 1.2F, GateA1Blows.STRAW, () -> this.sound(SoundEvents.MUD_BREAK, 1.6F, 0.6F));
               }
               if (this.age >= 47) {
                  this.rest(STAMP, 110);
                  this.done(30);
               }
            }
            case DAZED, THROWN -> {
               GateA1Blows.stand(this);
               if (this.age >= (act == DAZED ? 40 : 45)) {
                  this.done(40);
               }
            }
            default -> this.done(20);
         }
      }

      private void charge(ServerLevel level, ServerPlayer hunter) {
         if (this.age <= 16) {
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
               this.length = Math.min(28.0, flat(this.getX(), this.getZ(), hunter) + 8.0);
            }
            Vec3 way = this.ahead(1.0).subtract(this.position());
            this.dx = way.x;
            this.dz = way.z;
            GateA1Blows.go(this, this.age < 13 && GateA1Blows.free(this, -1.5, 0.0F) ? -0.11 : 0.0);
         } else if (this.age < 26) {
            GateA1Blows.stand(this);
         }
         if (this.age == 1) {
            this.sound(SoundEvents.SKELETON_HORSE_AMBIENT, 1.4F, 0.6F);
         }
         if (this.age == 12 || this.age == 20) {
            this.sound(SoundEvents.MUD_STEP, 1.4F, 0.6F);
         }
         if (this.age < 26) {
            this.x = this.getX();
            this.z = this.getZ();
            if (this.age % 3 == 1) {
               GateA1Blows.lane(level, this.x, this.getY(), this.z, this.dx, this.dz, this.length, 1.5, this.age > 16 ? 0xFFFFFF : GateA1Blows.STRAW);
            }
            return;
         }
         GateA1Blows.go(this, 0.9);
         if (this.age % 5 == 0) {
            this.sound(SoundEvents.SKELETON_HORSE_GALLOP_WATER, 1.3F, 0.8F);
         }
         double gone = (this.getX() - this.x) * this.dx + (this.getZ() - this.z) * this.dz, px = this.getX() - this.dx, pz = this.getZ() - this.dz;
         GateA1Blows.run(this, px, pz, this.dx, this.dz, 4.4, 1.5, 1.4F, 5.0, true, Wounds.Kind.DENT, this.hit);
         GateA1Blows.cut(this, false, 0.35F, 0.1F, this.hit, e -> GateA1Blows.in(e, px, pz, this.dx, this.dz, 4.4, 1.5));
         if (this.turned) {
            // the lance was turned: he goes over the horse's head
            this.rest(CHARGE, 110);
            this.sound(SoundEvents.SHIELD_BREAK, 1.2F, 0.7F);
            this.act(THROWN);
         } else if (this.age > 30 && (this.horizontalCollision || !GateA1Blows.free(this, 0.7, 0.0F))) {
            this.rest(CHARGE, 110);
            this.sound(SoundEvents.RAVAGER_STUNNED, 1.2F, 0.7F);
            Fx.shards(level, this.getX() + this.dx * 1.5, this.getY() + 1.2, this.getZ() + this.dz * 1.5, 20, 0.6, 0.35, 0x7A6A54);
            this.act(DAZED);
         } else if (gone >= this.length || this.age > 26 + this.length / 0.9 + 8) {
            this.rest(CHARGE, 110);
            this.done(46);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.act() == THROWN && source.getEntity() instanceof ServerPlayer ? amount * 1.3F : amount);
      }

      @Override
      protected int dying() {
         return 40;
      }
   }

   // ---------------------------------------------------------------- Colour-Bearer

   /** The standard: cut down the colours, not the men. Whoever of his army falls beneath them gets up once more. */
   public static final class Bearer extends GateA1Soldier {
      public static final int STAND_TO = FIRST, SWEEP = FIRST + 1, FERRULE = FIRST + 2, FIST = FIRST + 3;
      /** The standard is not in his hands. */
      public static final int PLANTED = 4;
      private GateA1Run.Standard mine;

      public Bearer(EntityType<? extends Bearer> type, Level level) {
         super(type, level, BossEvent.BossBarColor.BLUE);
      }

      @Override
      public String shape() {
         return this.army("bearer");
      }

      @Override
      public boolean elite() {
         return true;
      }

      @Override
      protected double throwing() {
         return 4.0;
      }

      @Override
      protected float floorHealth() {
         return 0.0F;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.mine != null && !this.mine.stands()) {
            boolean cut = this.mine.cut;
            this.mine = null;
            this.flag(PLANTED, false);
            if (cut && this.isAlive() && !this.asleep()) {
               // it was his whole life
               Combat.addPosture(this, Combat.maxPosture(this) * 2.0F, null);
            }
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 2.6, 1.0);
         if (this.gap > 0) {
            return;
         }
         boolean planted = this.flag(PLANTED);
         if (!planted && this.ready(STAND_TO) && distance < 14.0 && this.stage != null && (this.fellows(GateA1Soldier.class, true, 9.0).size() > 1 || distance < 5.0)) {
            this.act(STAND_TO);
         } else if (planted) {
            if (distance < 2.8 && this.turn(hunter)) {
               this.act(FIST);
            }
         } else if (distance > 2.2 && distance < 5.0 && this.ready(FERRULE) && this.turn(hunter)) {
            this.act(FERRULE);
         } else if (distance < 4.0 && this.turn(hunter)) {
            this.act(SWEEP);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         GateA1Blows.stand(this);
         if (act == STAND_TO) {
            if (this.age == 1) {
               this.sound(SoundEvents.RAID_HORN.value(), 1.2F, 0.6F);
            }
            if (this.age % 4 == 1 && this.age < 24) {
               Vec3 at = this.ahead(1.6);
               circle(level, at.x, this.getY() + 0.15, at.z, 8.0, GateA1Blows.STRAW, 48);
            }
            if (this.age == 24) {
               this.sound(SoundEvents.MUD_BREAK, 1.6F, 0.5F);
               this.sound(SoundEvents.WOOD_PLACE, 1.6F, 0.5F);
               Vec3 at = this.ahead(1.6);
               GateA1Run run = this.run();
               if (run != null) {
                  this.mine = run.plant(this, at, this.slate(), 8.0, 3, 200, 3);
                  this.flag(PLANTED, true);
               }
            }
            if (this.age >= 36) {
               this.rest(STAND_TO, 320);
               this.done(20);
            }
         } else if (act == SWEEP) {
            if (hunter != null && this.age < 14) {
               this.face(hunter.getX(), hunter.getZ(), 6.0F);
            }
            if (this.age == 20) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
               for (ServerPlayer p : this.hunters(8.0)) {
                  double d = flat(this.getX(), this.getZ(), p);
                  // inside his arms the pole passes over
                  if (d > 1.5 && d <= 4.4 && this.off(p) <= 80.0F && Math.abs(p.getY() - this.getY()) < 2.5 && Fight.hurt(p, this.damageSources().mobAttack(this), this.power(1.0F))) {
                     Fight.throwBack(p, this.getX(), this.getZ(), 5.0, 0.34);
                  }
               }
               GateA1Blows.cut(this, this.slate(), 0.35F, 0.1F, null, e -> e.distanceTo(this) < 4.4 && GateA1Blows.within(this, e, 160.0F, 0.0F));
            }
            if (this.age >= 36) {
               this.done(60);
            }
         } else if (act == FERRULE) {
            if (this.age == 1 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 40.0F);
               this.sound(SoundEvents.RAVAGER_AMBIENT, 1.0F, 0.6F);
               double x = hunter.getX(), y = hunter.getY(), z = hunter.getZ();
               this.markExactly(x, y, z, 2.6, 22, 1.3F, GateA1Blows.STRAW, () -> {
                  this.sound(SoundEvents.MUD_BREAK, 1.6F, 0.6F);
                  for (ServerPlayer p : this.hunters(12.0)) {
                     if (flat(x, z, p) <= 2.6 && Math.abs(p.getY() - y) < 1.5) {
                        Wounds.add(p, Wounds.Kind.DENT, this, 1);
                     }
                  }
               });
            }
            if (this.age >= 40) {
               this.rest(FERRULE, 120);
               this.done(60);
            }
         } else {
            if (this.age == 14) {
               this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2F, 0.7F);
               this.shove(2.6, 0.6F, 6.0);
            }
            if (this.age >= 28) {
               this.done(44);
            }
         }
      }

      @Override
      protected int dying() {
         return 40;
      }
   }

   /** Fewer or more than usual, for one who is called up rather than met. */
   void weak(double share) {
      var health = this.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.setBaseValue(health.getBaseValue() * share);
         this.setHealth(this.getMaxHealth());
      }
   }
}
