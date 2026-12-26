package com.sololeveling;

import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * A creature of one of the descent's floors. It fights as the bosses do ({@link DeepBoss}): one attack at a time, begun
 * with {@link #act}, played tick by tick in {@link #attack}, drawn from the same number on every client, and always
 * announced. Unlike them it is of common size: it can be pushed, staggered and set back.
 *
 * <p>It waits asleep until its group is woken, a hunter comes within {@link #senses}, or it is struck.
 */
public abstract class FloorMob extends DeepBoss {
   /** The first number free for a creature's own attacks. */
   public static final int FIRST = 10;
   protected FloorStage stage;
   private int group;
   private boolean byRoom;

   protected FloorMob(EntityType<? extends FloorMob> type, Level level) {
      super(type, level, null);
   }

   /** An elite: it has a bar at the top of the screen. */
   protected FloorMob(EntityType<? extends FloorMob> type, Level level, net.minecraft.world.BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   // ---------------------------------------------------------------- making one

   /** Registers a creature of a floor: {@code fNN_name}, its body in blocks. Its name for players: {@code entity.solo_leveling.fNN_name}. */
   protected static <T extends FloorMob> DeferredHolder<EntityType<?>, EntityType<T>> type(int floor, String name, EntityType.EntityFactory<T> make, float wide, float high) {
      return type("f" + FloorPlan.two(floor), name, make, wide, high);
   }

   /** As above, for a gate: its three letters, {@code gb1}. */
   protected static <T extends FloorMob> DeferredHolder<EntityType<?>, EntityType<T>> type(String code, String name, EntityType.EntityFactory<T> make, float wide, float high) {
      String id = code + "_" + name;
      Supplier<EntityType<T>> built = () -> EntityType.Builder.of(make, MobCategory.MONSTER).sized(wide, high).eyeHeight(high * 0.85F).clientTrackingRange(12).updateInterval(1).fireImmune().build(id);
      DeferredHolder<EntityType<?>, EntityType<T>> holder = Deep.TYPES.register(id, built);
      Deep.CREATURES.add(holder);
      return holder;
   }

   /**
    * Its numbers as multiples of an ordinary monster (20 health, 3 damage before its level counts): 0.5 is weak, 1 a
    * soldier, 2.5 heavy, 6 to 8 an elite. A walking speed of 0.25 keeps up with a hunter who walks, 0.33 with one who runs.
    */
   protected static AttributeSupplier.Builder stats(double health, double damage, double speed) {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20.0 * health).add(Attributes.ATTACK_DAMAGE, 3.0 * damage).add(Attributes.MOVEMENT_SPEED, speed)
         .add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.STEP_HEIGHT, 1.1);
   }

   // ---------------------------------------------------------------- what it is

   /** The name alone of the shape it is drawn as. It may change with {@link #form}. */
   public abstract String shape();

   /** The full name of that shape. */
   public final String fullShape() {
      return this.getType().builtInRegistryHolder().key().location().getPath().substring(0, 3) + "/" + this.shape();
   }

   /** The size it is drawn at. */
   public float scale() {
      return 1.0F;
   }

   /** How near a hunter must come to wake it, 0 for never. */
   protected double senses() {
      return 0.0;
   }

   /** Ticks it takes to wake: {@link #WAKE} plays meanwhile and it cannot be staggered out of it. */
   protected int waking() {
      return 20;
   }

   /** One tick of an attack: {@link #age} is how far it has come. End it with {@link #done}. */
   protected abstract void attack(ServerLevel level, int act);

   /** How many attacks broke off by a mistake in them since the server started; the self-test wants none. */
   static int faults;

   /** Awake, nothing going on, and a hunter to fight: walk ({@link #stalk}) or, once {@link #gap} is 0, begin something. */
   protected abstract void fight(ServerLevel level, ServerPlayer hunter, double distance);

   /** It has just been woken. */
   protected void woken(ServerLevel level) {
   }

   // ---------------------------------------------------------------- being one

   void join(FloorStage stage, int group) {
      this.stage = stage;
      this.group = group;
      this.home = stage.middle;
   }

   public int group() {
      return this.group;
   }

   public boolean asleep() {
      return this.act() == SLEEP;
   }

   /** Wakes it, if it sleeps. */
   public void rouse() {
      if (this.asleep() && this.level() instanceof ServerLevel level) {
         this.act(WAKE);
         this.woken(level);
      }
   }

   @Override
   protected void always(ServerLevel level) {
      if (this.asleep() && this.senses() > 0.0 && this.tickCount % 5 == 0) {
         ServerPlayer hunter = this.nearest();
         if (hunter != null && hunter.distanceToSqr(this) < this.senses() * this.senses()) {
            this.rouse();
         }
      }
   }

   @Override
   protected final void playing(ServerLevel level, int act) {
      if (act == WAKE) {
         if (this.age >= this.waking()) {
            this.done(5);
         }
      } else {
         try {
            this.attack(level, act);
         } catch (RuntimeException fault) {
            // one creature's mistake must not take the hunters' world down with it: its attack ends here, and the tests count it
            faults++;
            org.slf4j.LoggerFactory.getLogger(FloorMob.class).error("[solo_leveling] FAULT {} act {} age {}", this.getType().builtInRegistryHolder().key().location(), act, this.age, fault);
            this.done(20);
         }
      }
   }

   @Override
   protected final void idle(ServerLevel level) {
      ServerPlayer hunter = this.nearest();
      if (hunter == null) {
         this.getNavigation().stop();
         return;
      }
      if (this.stage != null && this.stage.draws(this, hunter)) {
         return;
      }
      this.fight(level, hunter, flat(this.getX(), this.getZ(), hunter));
   }

   /** Comes on until it is this near, then turns to face them. {@code speed} multiplies its own. */
   protected void stalk(ServerPlayer hunter, double near, double speed) {
      if (flat(this.getX(), this.getZ(), hunter) > near || Math.abs(hunter.getY() - this.getY()) > 2.5) {
         if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(hunter, speed);
         }
      } else {
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }
   }

   /** Throws itself forward: blocks a tick, along where it looks. */
   protected void lunge(double speed, double up) {
      Vec3 to = this.ahead(1.0).subtract(this.position());
      this.setDeltaMovement(to.x * speed, up, to.z * speed);
      this.hasImpulse = true;
   }

   @Override
   protected float floorHealth() {
      return 0.0F;
   }

   @Override
   protected void spent(ServerLevel level) {
   }

   @Override
   protected boolean small() {
      return true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.asleep()) {
         if (this.stage != null && this.group != 0) {
            this.stage.wake(this.group);
         }
         this.rouse();
      }
      return super.hurt(source, amount);
   }

   /** Struck by the floor itself: this is no hunter's blow, and it can be the last. */
   void roomHurt(float amount) {
      this.byRoom = true;
      try {
         this.invulnerableTime = 0;
         this.hurt(this.damageSources().generic(), amount);
      } finally {
         this.byRoom = false;
      }
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return !this.byRoom && source.getEntity() == null;
   }

   /** Ticks its death is played for. */
   @Override
   protected int dying() {
      return 24;
   }

   /** For its art: how long {@link #dying} is. */
   public final int deathLasts() {
      return Math.max(1, this.dying());
   }

   @Override
   public boolean shouldBeSaved() {
      // a floor is filled anew when it is next entered
      return false;
   }
}
