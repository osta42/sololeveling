package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** One fight on a floor ({@link FloorPlan}): who is on it, what stands in it, and what is still to come. Places are the floor's own. */
public class FloorStage {
   public final ServerLevel level;
   public final FloorPlan plan;
   /** The block the floor's places are counted from. */
   public final BlockPos middle;
   /** Ticks since the fight began. */
   public int age;
   /** The floor has been won: the machines may run down, nothing more may come. */
   public boolean won;
   /** Whatever the floor wants to remember, by name. */
   public final Map<String, Integer> memory = new HashMap<>();
   private final List<Mob> mobs;
   private final Supplier<List<ServerPlayer>> players;
   private final List<FloorProp> props = new ArrayList<>();
   private final List<Later> later = new ArrayList<>();
   private final Map<UUID, Vec3> ground = new HashMap<>();
   private int owed;
   private int put;

   private static final class Later {
      int left;
      Runnable then;
   }

   FloorStage(ServerLevel level, FloorPlan plan, BlockPos middle, List<Mob> mobs, Supplier<List<ServerPlayer>> players) {
      StageMap.sweep(level);
      this.level = level;
      this.plan = plan;
      this.middle = middle;
      this.mobs = mobs;
      this.players = players;
   }

   // ---------------------------------------------------------------- creatures

   /**
    * Puts one of the floor's creatures in its place, asleep in a group. It counts from now on. Group 0 is awake at once.
    * Null only if the game refuses it.
    */
   public <T extends FloorMob> T add(int group, EntityType<T> type, double x, double y, double z, float yaw) {
      T mob = type.create(this.level);
      if (mob == null) {
         return null;
      }
      mob.join(this, group);
      mob.moveTo(this.middle.getX() + 0.5 + x, this.middle.getY() + y, this.middle.getZ() + 0.5 + z, yaw, 0.0F);
      mob.yBodyRot = mob.yHeadRot = yaw;
      this.settle(mob);
      this.mobs.add(mob);
      this.put++;
      if (group == 0) {
         mob.rouse();
      }
      return mob;
   }

   /** Puts a creature into the world at the level it is to have here. */
   void settle(Mob mob) {
      Floors.settle(this.level, mob, this.plan.floor);
   }

   /** Something here matters more to this creature now than the hunter it could fight, and it has been sent there. */
   boolean draws(FloorMob mob, ServerPlayer hunter) {
      return false;
   }

   /** Everyone of a group still standing. */
   public List<FloorMob> group(int group) {
      List<FloorMob> all = new ArrayList<>();
      for (Mob mob : this.mobs) {
         if (mob instanceof FloorMob one && one.group() == group && one.isAlive()) {
            all.add(one);
         }
      }
      return all;
   }

   public void wake(int group) {
      for (FloorMob mob : this.group(group)) {
         mob.rouse();
      }
   }

   public boolean down(int group) {
      return this.group(group).isEmpty();
   }

   /** How many are left standing. */
   public int standing() {
      return (int)this.mobs.stream().filter(Mob::isAlive).count();
   }

   /** From 0 to 1: how much of what has been put on the floor is down. */
   public float progress() {
      return this.put + this.owed == 0 ? 0.0F : 1.0F - (this.standing() + this.owed) / (float)(this.put + this.owed);
   }

   /** This many more will come: the floor is not won before {@link #paid} is called as often. */
   public void owe(int count) {
      this.owed += count;
   }

   public void paid() {
      this.owed = Math.max(0, this.owed - 1);
   }

   int owed() {
      return this.owed;
   }

   // ---------------------------------------------------------------- things

   /** Puts one of the floor's shapes somewhere: turned, at its own size, doing {@code state}. It goes when the floor does. */
   public FloorProp prop(String shape, double x, double y, double z, float yaw, int state) {
      FloorProp prop = FloorProp.place(this.level, this.plan.full(shape), this.middle.getX() + 0.5 + x, this.middle.getY() + y, this.middle.getZ() + 0.5 + z, yaw, 1.0F, state);
      this.props.add(prop);
      return prop;
   }

   /** As {@link #prop}, but it can be used: with a right click, or by striking it. The stage is asked what then. */
   public FloorProp prop(String shape, double x, double y, double z, float yaw, int state, float wide, float high, BiConsumer<FloorProp, ServerPlayer> touched) {
      FloorProp prop = this.prop(shape, x, y, z, yaw, state);
      prop.touchable(wide, high, touched);
      return prop;
   }

   // ---------------------------------------------------------------- hunters

   /** Hunters on their feet who can be hurt. */
   public List<ServerPlayer> hunters() {
      return this.players.get().stream().filter(p -> p.isAlive() && !p.isSpectator() && !p.isCreative()).toList();
   }

   /** Everyone here, those looking round in creative too. */
   public List<ServerPlayer> everyone() {
      return this.players.get();
   }

   /** Someone stands within this distance of a place, height left out. */
   public boolean near(double x, double z, double reach) {
      for (ServerPlayer player : this.everyone()) {
         if (Math.hypot(this.x(player.getX()) - x, this.z(player.getZ()) - z) <= reach) {
            return true;
         }
      }
      return false;
   }

   /** Someone stands north of this line. */
   public boolean past(double z) {
      return this.everyone().stream().anyMatch(p -> this.z(p.getZ()) < z);
   }

   /** A place in the world as one of the floor's own. */
   public double x(double world) {
      return world - this.middle.getX() - 0.5;
   }

   public double y(double world) {
      return world - this.middle.getY();
   }

   public double z(double world) {
      return world - this.middle.getZ() - 0.5;
   }

   public Vec3 world(double x, double y, double z) {
      return new Vec3(this.middle.getX() + 0.5 + x, this.middle.getY() + y, this.middle.getZ() + 0.5 + z);
   }

   /**
    * The room itself hurts someone (a press, steam, a flood): nothing turns it aside. {@code share} is of a hunter's full
    * health, so it means the same at any level.
    */
   public void hurt(ServerPlayer player, float share) {
      player.hurt(this.level.damageSources().magic(), player.getMaxHealth() * share);
   }

   /** The room hurts a creature: a share of its full health. */
   public void hurt(FloorMob mob, float share) {
      mob.roomHurt(mob.getMaxHealth() * share);
   }

   // ---------------------------------------------------------------- time, sound, words

   /** Does something after this many ticks, unless the floor is over by then. */
   public void after(int ticks, Runnable then) {
      Later one = new Later();
      one.left = ticks;
      one.then = then;
      this.later.add(one);
   }

   public void sound(SoundEvent sound, double x, double y, double z, float volume, float pitch) {
      Vec3 at = this.world(x, y, z);
      this.level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, volume, pitch);
   }

   /** A line in the middle of everyone's screen: {@code floorNN.key} in {@code assets/floorNN/lang}. */
   public void say(String key) {
      for (ServerPlayer player : this.everyone()) {
         player.displayClientMessage(Component.translatable(this.plan.words() + "." + key), true);
      }
   }

   void tick() {
      this.age++;
      for (Later one : List.copyOf(this.later)) {
         if (--one.left <= 0) {
            this.later.remove(one);
            one.then.run();
         }
      }
      for (Iterator<FloorProp> it = this.props.iterator(); it.hasNext();) {
         if (it.next().isRemoved()) {
            it.remove();
         }
      }
      for (ServerPlayer player : this.everyone()) {
         double y = this.y(player.getY());
         if (y < this.bottom()) {
            this.lift(player);
         } else if (this.age % 5 == 0 && player.onGround() && this.safe(this.x(player.getX()), y, this.z(player.getZ()))) {
            this.ground.put(player.getUUID(), player.position());
         }
      }
      this.plan.tick(this);
   }

   int bottom() {
      return this.plan.fallBelow();
   }

   boolean safe(double x, double y, double z) {
      return this.plan.safe(x, y, z);
   }

   /** Where one who fell is set down if the ground they last stood on is no more. */
   BlockPos back() {
      return this.plan.entry();
   }

   /** One who fell is set back where they last stood. */
   private void lift(ServerPlayer player) {
      BlockPos back = this.back();
      Vec3 at = this.ground.get(player.getUUID());
      if (at == null || !this.safe(this.x(at.x), this.y(at.y), this.z(at.z))) {
         at = this.world(back.getX(), back.getY(), back.getZ());
      }
      player.fallDistance = 0.0F;
      player.setDeltaMovement(Vec3.ZERO);
      player.teleportTo(this.level, at.x, at.y, at.z, player.getYRot(), player.getXRot());
      player.fallDistance = 0.0F;
      if (!player.isCreative() && !player.isSpectator() && !this.won) {
         // it never kills
         player.setHealth(Math.max(1.0F, player.getHealth() - player.getMaxHealth() * this.plan.fallCost()));
      }
      this.level.playSound(null, player.getX(), player.getY(), player.getZ(), net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 0.6F);
      this.plan.fell(this, player);
   }

   boolean hasHall() {
      return this.props.stream().anyMatch(FloorProp::hall);
   }

   /** The floor is over: its things go. */
   void end() {
      StageMap.over(this);
      this.later.clear();
      for (FloorProp prop : this.props) {
         prop.discard();
      }
      this.props.clear();
   }
}
