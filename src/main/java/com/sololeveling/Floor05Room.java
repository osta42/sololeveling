package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * What the Mortuary itself does during one fight: long drawers that run out and go home, the drawers hunters are shut
 * in, tags that fly and tags that hang, the cabinet, the gate across the walk, falls, and the dead who are called back.
 * It is asked every tick, whether the Mortician lives or not, so that nothing it began is ever left undone.
 */
final class Floor05Room {
   /** What a long drawer does: its state is this, plus ten times how far it runs out in blocks. */
   static final int WARN = 1, OUT = 2, RATTLE = 3, HOME = 4, SHUT = 5, BURST = 6, BED = 7;
   /** What the drawer wall does ({@code hall}); {@link #GATE} is added while the walk is shut. */
   static final int STILL = 0, SPIRAL = 1, AJAR = 2, CLOSING = 3, GATE = 8;
   /** Ticks a long drawer warns, runs, stands, rattles and goes home. */
   static final int WARNS = 24, RUNS = 8, STANDS = 100, RATTLES = 14, SHUTS = 10;
   static final double EDGE = Floor05Tower.FRONT - 0.25;
   static final int FILED = 100, TAGGED = 240;
   private static final Map<FloorStage, Floor05Room> ROOMS = new StageMap<>();

   /** A drawer on its way across the floor. */
   private final class Lane {
      double x, z, dx, dz, length;
      int age;
      boolean harmless;
      FloorProp prop;
      final Set<UUID> struck = new HashSet<>();
      final List<BlockPos> body = new ArrayList<>();
   }

   private static final class Fallen {
      EntityType<? extends Floor05Dead> type;
      double x, y, z;
      float yaw;
      int left = 120;
      FloorProp linen;
   }

   private static final class Shut {
      ServerPlayer hunter;
      int hour, left = FILED, inside = 6, outside = 2;
      FloorProp lid, front;
   }

   private static final class Tag {
      ServerPlayer hunter;
      int left = TAGGED;
      FloorProp prop;
   }

   private static final class Flying {
      Vec3 at, by;
      int left = 18, number;
      boolean back;
      FloorProp prop;
   }

   /** Where a hunter was last on their feet, for falls; and how long they have stood about. */
   private static final class Steps {
      Vec3 ground, last, anchor;
      int above, still, gone = -1;
      boolean below;
   }

   final FloorStage stage;
   private final ServerLevel level;
   private FloorProp hall, cabinet, ladder;
   private int rolled = -1;
   Floor05Mortician keeper;
   private final List<Lane> lanes = new ArrayList<>();
   private final List<Fallen> fallen = new ArrayList<>();
   private final Map<UUID, Shut> shut = new HashMap<>();
   private final Map<UUID, Tag> tags = new HashMap<>();
   private final List<Flying> flying = new ArrayList<>();
   private final Map<UUID, Steps> steps = new HashMap<>();
   private final List<BlockPos> cabinetBody = new ArrayList<>();
   private final List<Floor05Dead> called = new ArrayList<>();
   private int cabinetLeft = 6, next = 48113, calledInAll, setFoot = -1;
   private boolean fighting, over, moved, gateOpen;

   private Floor05Room(FloorStage stage) {
      this.stage = stage;
      this.level = stage.level;
   }

   static Floor05Room open(FloorStage stage) {
      // those whose things are gone are over
      ROOMS.values().removeIf(room -> room.hall == null || room.hall.isRemoved());
      Floor05Room room = new Floor05Room(stage);
      ROOMS.put(stage, room);
      return room;
   }

   static Floor05Room of(FloorStage stage) {
      return stage == null ? null : ROOMS.get(stage);
   }

   /** The fight this player is in, or the one that keeps them shut in. */
   static Floor05Room with(ServerPlayer player) {
      for (Floor05Room room : ROOMS.values()) {
         if (room.shut.containsKey(player.getUUID())) {
            return room;
         }
      }
      return Floors.floor(player) == 5 ? of(Floors.fightOn(5)) : null;
   }

   // ---------------------------------------------------------------- before the fight

   void furnish() {
      FloorStage s = this.stage;
      this.sweep();
      this.hall = s.prop("hall", 0, 0, 0, 0, STILL);
      this.ladder = this.onWall("ladder", 30, 38.7, Floor05Tower.walk(30), 0);
      s.add(1, Floor05.traybearer.get(), wx(62, 37.4), Floor05Tower.walk(62) + 0.6, wz(62, 37.4), 330);
      this.hanging(1, 66);
      s.add(2, Floor05.traybearer.get(), wx(130, 37.4), Floor05Tower.walk(130) + 0.6, wz(130, 37.4), 40);
      s.add(2, Floor05.vigil.get(), wx(140, 37.6), Floor05Tower.walk(140) + 0.6, wz(140, 37.6), 50);
      this.hanging(3, 202);
      this.hanging(3, 212);
      s.add(4, Floor05.traybearer.get(), wx(310, 26), 0, wz(310, 26), 100);
      s.add(4, Floor05.vigil.get(), wx(318, 31), 0, wz(318, 31), 110);
      this.keeper = s.add(5, Floor05.mortician.get(), 0, 0, -2.9, 180);
   }

   private static double wx(double t, double r) {
      return Floor05Tower.x(t, r);
   }

   private static double wz(double t, double r) {
      return Floor05Tower.z(t, r);
   }

   private void hanging(int group, double t) {
      Floor05Dead.Drawn drawn = this.stage.add(group, Floor05.drawn.get(), wx(t, Floor05Dead.Drawn.HANGS), Floor05Tower.walk(t) + 3.0, wz(t, Floor05Dead.Drawn.HANGS), Floor05Tower.inward(t));
      if (drawn != null) {
         drawn.hang(true);
      }
   }

   private FloorProp onWall(String shape, double t, double r, double y, int state) {
      return this.stage.prop(shape, wx(t, r), y, wz(t, r), Floor05Tower.inward(t), state);
   }

   /** Unseen walls a fight that broke off may have left. */
   private void sweep() {
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
      BlockPos m = this.stage.middle;
      for (int x = -39; x <= 39; x++) {
         for (int z = -39; z <= 39; z++) {
            double r = Math.hypot(x, z);
            for (int y = 0; r < 39 && y < 4; y++) {
               this.unwall(at.set(m.getX() + x, m.getY() + y, m.getZ() + z));
            }
         }
      }
      for (BlockPos pos : this.gate()) {
         this.unwall(pos);
      }
   }

   private void unwall(BlockPos pos) {
      if (this.level.getBlockState(pos).is(Blocks.BARRIER)) {
         this.level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
      }
   }

   private boolean wall(BlockPos pos, List<BlockPos> into, boolean force) {
      if (!this.level.getBlockState(pos).isAir() || !force && !this.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(pos).deflate(0.02)).isEmpty()) {
         return false;
      }
      this.level.setBlock(pos.immutable(), Blocks.BARRIER.defaultBlockState(), 2);
      if (into != null) {
         into.add(pos.immutable());
      }
      return true;
   }

   private List<BlockPos> gate() {
      List<BlockPos> all = new ArrayList<>();
      int foot = (int)Math.floor(Floor05Tower.walk(Floor05Tower.GATE));
      for (int x = 28; x <= 41; x++) {
         for (int z = -22; z <= -5; z++) {
            double r = Math.hypot(x, z), t = Floor05Tower.angle(x, z);
            if (r >= 34.6 && r < 40.6 && Math.toRadians(Floor05Tower.apart(t, Floor05Tower.GATE)) * r < 0.8) {
               for (int y = foot; y < foot + 4; y++) {
                  all.add(this.stage.middle.offset(x, y, z));
               }
            }
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      int age = this.stage.age;
      if (!this.over && !this.fighting) {
         this.waiting(age);
      }
      for (ServerPlayer player : this.stage.everyone()) {
         this.steps(player);
      }
      this.steps.keySet().removeIf(id -> this.stage.everyone().stream().noneMatch(p -> p.getUUID().equals(id)));
      this.lanes();
      this.shutIn();
      this.tags();
      this.flying();
      this.callBack();
      this.air(age);
      this.roll();
      if (this.gateOpen) {
         for (ServerPlayer player : this.stage.everyone()) {
            double x = this.stage.x(player.getX()), y = this.stage.y(player.getY()), z = this.stage.z(player.getZ());
            if (Math.abs(x) < 3.6 && z > 38.3 && z < 45 && y < 4) {
               this.put(player, 0, Floor05Tower.LAND, 38, 0);
               this.stage.sound(SoundEvents.CHAIN_PLACE, 0, 25, 40, 1.6F, 0.5F);
            }
         }
      }
   }

   /** A ladder starts by itself as the first hunter comes, and leads the eye twelve blocks on. */
   private void roll() {
      if (this.rolled < 0) {
         if (this.stage.hunters().stream().anyMatch(p -> { double t = Floor05Tower.angle(this.stage.x(p.getX()), this.stage.z(p.getZ())); return t > 17 && t < 60 && this.stage.y(p.getY()) > 15; })) {
            this.rolled = 0;
         }
         return;
      }
      if (this.rolled < 70) {
         float f = ++this.rolled / 70.0F;
         f = f * f * (3 - 2 * f);
         double t = 30 + 18 * f;
         Vec3 at = this.stage.world(wx(t, 38.7), Floor05Tower.walk(t), wz(t, 38.7));
         this.ladder.moveTo(at.x, at.y, at.z, Floor05Tower.inward(t), 0);
         this.ladder.hasImpulse = true;
         if (this.rolled % 6 == 0) {
            this.stage.sound(SoundEvents.GRINDSTONE_USE, wx(t, 38.7), Floor05Tower.walk(t), wz(t, 38.7), 0.5F, 1.4F);
         }
         if (this.rolled == 70) {
            this.stage.sound(SoundEvents.CHAIN_PLACE, wx(t, 38.7), Floor05Tower.walk(t) + 1, wz(t, 38.7), 1.2F, 0.8F);
         }
      }
   }

   /** The garrison: who has gone where, and when the Mortician has to look up. */
   private void waiting(int age) {
      boolean floor = false;
      for (ServerPlayer player : this.stage.hunters()) {
         double x = this.stage.x(player.getX()), y = this.stage.y(player.getY()), z = this.stage.z(player.getZ()), r = Math.hypot(x, z), t = Floor05Tower.angle(x, z);
         if (y < 2.5 && r < 41 || t > 280 && t < 331 && y < 3) {
            this.stage.wake(4);
            floor |= y < 1.0 && r < 40;
         }
         if (!this.moved && r > 42.4 && y < 21 && y > 1 && t > 194 && t < 346) {
            this.intoPassage();
         }
      }
      if (floor && this.setFoot < 0) {
         this.setFoot = age;
      }
      if (this.setFoot >= 0 && age == this.setFoot + 400) {
         this.comeDown();
      }
      if (floor && this.fallen.isEmpty() && this.keeper != null && this.keeper.isAlive() && this.keeper.asleep()) {
         for (int group = 1; group <= 4; group++) {
            if (!this.stage.down(group)) {
               return;
            }
         }
         this.keeper.begin();
      }
   }

   /** Hunters took the porters' way: the two over the walk wait in it instead. */
   private void intoPassage() {
      this.moved = true;
      double t = 268;
      for (FloorMob mob : this.stage.group(3)) {
         if (mob instanceof Floor05Dead.Drawn drawn && drawn.asleep()) {
            drawn.hang(false);
            Vec3 at = this.stage.world(wx(t, 44.8), Floor05Tower.passage(t) + 0.55, wz(t, 44.8));
            drawn.moveTo(at.x, at.y, at.z, (float)(t + 90) % 360, 0);
            this.stage.sound(SoundEvents.BARREL_OPEN, wx(t, 44.8), Floor05Tower.passage(t), wz(t, 44.8), 1.2F, 0.6F);
            t -= 14;
         }
      }
   }

   /** Those left behind on the walk come out of drawers at the head of the ramp. */
   private void comeDown() {
      double t = 262;
      for (int group = 1; group <= 3; group++) {
         for (FloorMob mob : this.stage.group(group)) {
            if (this.stage.y(mob.getY()) < 7.0) {
               continue;
            }
            if (mob instanceof Floor05Dead.Drawn drawn) {
               drawn.hang(false);
            }
            Vec3 at = this.stage.world(wx(t, 37.6), Floor05Tower.walk(t) + 0.6, wz(t, 37.6));
            this.burst(t, 4, Floor05Tower.walk(t));
            mob.moveTo(at.x, at.y, at.z, Floor05Tower.inward(t), 0);
            mob.getNavigation().stop();
            mob.rouse();
            t += 7;
         }
      }
   }

   private void steps(ServerPlayer player) {
      Steps s = this.steps.computeIfAbsent(player.getUUID(), id -> new Steps());
      Vec3 now = player.position();
      double x = this.stage.x(now.x), y = this.stage.y(now.y), z = this.stage.z(now.z), r = Math.hypot(x, z), t = Floor05Tower.angle(x, z);
      boolean mortal = !player.isCreative() && !player.isSpectator() && player.isAlive();
      if (this.filed(player) || !mortal || s.last != null && s.last.distanceToSqr(now) > 49.0) {
         // put somewhere else: nothing has been fallen
         s.ground = null;
      }
      s.last = now;
      if (!mortal) {
         return;
      }
      if (player.onGround()) {
         if (s.ground != null && s.ground.y - now.y > 4.5) {
            this.fallen(player, s);
            if (player.position().distanceToSqr(now) > 1.0) {
               s.last = player.position();
               return;
            }
         }
         s.ground = now;
      }
      if (y < 2.0 && r < 40.0) {
         s.below = true;
      }
      if (!this.fighting) {
         return;
      }
      boolean passage = r > 42.2 && t > 184 && t < 354;
      if (passage && s.below) {
         // its door lets out, not in
         this.put(player, 6, 0, -35, 0);
         this.stage.sound(SoundEvents.BARREL_CLOSE, 6, 1, -39, 1.4F, 0.6F);
         return;
      }
      if (y > 6.5 && !passage && r > 29) {
         this.shovedOff(player, s, t, y, r);
      } else {
         s.above = 0;
      }
      this.shoved(player, s, x, y, z, r, t);
   }

   /** The last half heart is never taken by a fall. */
   private void fallen(ServerPlayer player, Steps s) {
      if (this.over) {
         return;
      }
      player.setHealth(Math.max(1.0F, player.getHealth() - player.getMaxHealth() * 0.15F));
      this.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_BIG_FALL, SoundSource.PLAYERS, 1.0F, 0.8F);
      if (!this.fighting) {
         // a jump is no short cut
         Vec3 back = s.ground;
         player.teleportTo(this.level, back.x, back.y + 0.05, back.z, player.getYRot(), player.getXRot());
         player.setDeltaMovement(Vec3.ZERO);
         player.fallDistance = 0.0F;
         this.level.playSound(null, back.x, back.y, back.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 0.6F);
      }
   }

   /** Nobody looks on from above: the drawers behind them see to it. */
   private void shovedOff(ServerPlayer player, Steps s, double t, double y, double r) {
      boolean landing = Math.abs(y - Floor05Tower.LAND) < 1.5 && (t < 13 || t > 347);
      int allowed = landing ? 200 : 100;
      if (++s.above >= allowed - 40 && s.above < allowed && s.above % 8 == 0) {
         this.stage.sound(SoundEvents.CHAIN_STEP, wx(t, 39), y + 1, wz(t, 39), 1.6F, 0.7F);
         this.level.sendParticles(player, new DustParticleOptions(Vec3.fromRGB24(Floor05.WARNING).toVector3f(), 1.6F), true, player.getX(), player.getY() + 0.2, player.getZ(), 10, 0.6, 0.1, 0.6, 0.0);
      }
      if (s.above == allowed) {
         this.onWall("shove", t, Floor05Tower.FRONT, Math.floor(y) + 0.1, 2).passing(40);
         this.stage.sound(SoundEvents.PISTON_EXTEND, wx(t, 39), y + 1, wz(t, 39), 1.8F, 0.6F);
         Vec3 to = new Vec3(-this.stage.x(player.getX()) / r, 0, -this.stage.z(player.getZ()) / r);
         Floor05Dead.push(player, to.x * 1.15, 0.85, to.z * 1.15);
      }
      if (s.above > allowed + 45) {
         s.above = 0;
         s.ground = null;
         player.setHealth(Math.max(1.0F, player.getHealth() - player.getMaxHealth() * 0.15F));
         this.put(player, wx(322, 33), 0, wz(322, 33), 140);
      }
   }

   /** On the ramp nobody stands still for four seconds. */
   private void shoved(ServerPlayer player, Steps s, double x, double y, double z, double r, double t) {
      if (this.over || t < Floor05Tower.GATE || t > Floor05Tower.FOOT || r < 34.5 || r > 41 || y < 0.4 || y > 7) {
         s.anchor = null;
         s.still = 0;
         return;
      }
      if (s.anchor == null || s.anchor.distanceToSqr(player.position()) > 4.0) {
         s.anchor = player.position();
         s.still = 0;
      }
      if (++s.still == 80) {
         double foot = Floor05Tower.walk(t);
         FloorProp prop = this.onWall("shove", t, Floor05Tower.FRONT, foot + 0.4, 1).passing(60);
         this.stage.sound(SoundEvents.CHAIN_STEP, wx(t, 39), y + 1, wz(t, 39), 1.8F, 0.7F);
         for (int i = 0; i < 6; i++) {
            this.stage.after(1 + i * 3, () -> Floor05Dead.lane(this.level, prop.getX(), this.stage.world(0, foot, 0).y, prop.getZ(), -wx(t, 1), -wz(t, 1), 4.2, 5.0, Floor05.WARNING));
         }
         this.stage.after(20, () -> {
            prop.state(2);
            this.stage.sound(SoundEvents.PISTON_EXTEND, wx(t, 39), foot + 1, wz(t, 39), 2.0F, 0.6F);
            for (ServerPlayer one : this.stage.hunters()) {
               double ox = this.stage.x(one.getX()), oz = this.stage.z(one.getZ()), or = Math.hypot(ox, oz);
               if (or > 34.5 && or < 41 && Floor05Tower.apart(t, Floor05Tower.angle(ox, oz)) < 8.5 && Math.abs(this.stage.y(one.getY()) - foot) < 2.6 && this.keeper != null && this.keeper.isAlive()) {
                  this.keeper.burnt(one, 0.5F);
                  // off the ramp, over its edge
                  Fight.throwBack(one, one.getX() + ox / or, one.getZ() + oz / or, 6.5, 0.42);
               }
            }
         });
         s.still = -60;
      }
   }

   /** The base has set this one back after a fall and taken its price: it is not taken twice. */
   void setBack(ServerPlayer player) {
      Steps s = this.steps.get(player.getUUID());
      if (s != null) {
         s.ground = null;
         s.last = player.position();
      }
   }

   private void put(ServerPlayer player, double x, double y, double z, float yaw) {
      Vec3 at = this.stage.world(x, y, z);
      player.teleportTo(this.level, at.x, at.y, at.z, yaw, player.getXRot());
      player.setDeltaMovement(Vec3.ZERO);
      player.fallDistance = 0.0F;
      Steps s = this.steps.get(player.getUUID());
      if (s != null) {
         s.ground = null;
         s.last = at;
      }
   }

   private void air(int age) {
      if (age % 10 == 0 && !this.over) {
         // cold mist, outside the drain ring only
         for (int i = 0; i < 3; i++) {
            double t = this.level.random.nextDouble() * 300, r = 28 + this.level.random.nextDouble() * 6;
            Vec3 at = this.stage.world(wx(t, r), 0.35, wz(t, r));
            this.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 1, 1.2, 0.05, 1.2, 0.004);
         }
      }
      if (age % 37 == 0) {
         double t = this.level.random.nextDouble() * 360;
         this.stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, wx(t, 24), 0, wz(t, 24), 1.4F, 0.7F);
      }
      if (age % 230 == 90 && !this.fighting) {
         double t = this.level.random.nextDouble() * 360, y = 8 + this.level.random.nextDouble() * 36;
         this.stage.sound(SoundEvents.BARREL_CLOSE, wx(t, 38), y, wz(t, 38), 1.6F, 0.5F);
         Vec3 at = this.stage.world(wx(t, 38.8), y, wz(t, 38.8));
         this.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 16, 0.6, 0.2, 0.6, 0.0);
      }
   }

   // ---------------------------------------------------------------- the garrison's dead

   /** One of the garrison has fallen. If a Vigil's flame can see it, it will not stay down. */
   void fell(Floor05Dead who) {
      this.called.remove(who);
      if (who.called || who.risen || who instanceof Floor05Dead.Vigil || this.over || this.flame(who.position()) == null) {
         return;
      }
      Fallen f = new Fallen();
      f.type = who instanceof Floor05Dead.Drawn ? Floor05.drawn.get() : Floor05.traybearer.get();
      Vec3 at = who.position();
      f.x = this.stage.x(at.x);
      f.z = this.stage.z(at.z);
      f.y = this.stage.y(at.y);
      double r = Math.hypot(f.x, f.z);
      if (r > 34 && r < 41.5 && f.y > 0.5) {
         // whoever fell from the drawers lies on the walk
         f.y = Math.min(f.y, Floor05Tower.walk(Floor05Tower.angle(f.x, f.z)) + 0.55);
         f.x *= 37.4 / r;
         f.z *= 37.4 / r;
      }
      f.yaw = who.getYRot();
      this.fallen.add(f);
      this.stage.owe(1);
   }

   private Floor05Dead.Vigil flame(Vec3 at) {
      for (int group = 0; group <= 4; group++) {
         for (FloorMob mob : this.stage.group(group)) {
            if (mob instanceof Floor05Dead.Vigil vigil && vigil.distanceToSqr(at) < 14.0 * 14.0) {
               return vigil;
            }
         }
      }
      return null;
   }

   private void callBack() {
      for (Iterator<Fallen> it = this.fallen.iterator(); it.hasNext();) {
         Fallen f = it.next();
         Vec3 at = this.stage.world(f.x, f.y, f.z);
         Floor05Dead.Vigil vigil = this.over ? null : this.flame(at);
         if (vigil == null) {
            it.remove();
            this.stage.paid();
            if (f.linen != null) {
               f.linen.passing(60);
            }
            continue;
         }
         f.left--;
         if (f.left == 80) {
            f.linen = this.stage.prop("fallen", f.x, f.y, f.z, f.yaw, 0);
         }
         if (f.left % 4 == 0) {
            Vec3 from = vigil.position().add(0, 3.4, 0);
            double d = from.distanceTo(at);
            DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(Floor05.TURQUOISE).toVector3f(), 0.9F);
            for (double k = (f.left / 4 % 3) * 0.2; k < d; k += 0.6) {
               Vec3 p = from.lerp(at.add(0, 0.3, 0), k / d);
               this.level.sendParticles(dust, p.x, p.y - Math.sin(Math.PI * k / d) * 0.6, p.z, 1, 0.02, 0.02, 0.02, 0.0);
            }
         }
         if (f.left <= 0) {
            it.remove();
            Floor05Dead back = this.stage.add(0, f.type, f.x, f.y, f.z, f.yaw);
            this.stage.paid();
            if (back != null) {
               back.risen = true;
               back.setHealth(back.getMaxHealth() * 0.4F);
            }
            if (f.linen != null) {
               f.linen.discard();
            }
            this.level.sendParticles(ParticleTypes.SOUL, at.x, at.y + 0.6, at.z, 16, 0.4, 0.5, 0.4, 0.02);
            this.stage.sound(SoundEvents.SOUL_ESCAPE.value(), f.x, f.y, f.z, 2.0F, 0.6F);
         }
      }
   }

   /** Grave Hush holds while a flame burns or the cabinet has not been broken. */
   boolean hushed() {
      if (this.over) {
         return false;
      }
      return this.cabinetLeft > 0;
   }

   // ---------------------------------------------------------------- the Mortician's fight

   /** They have turned round. */
   void fight() {
      if (this.fighting || this.over) {
         return;
      }
      this.fighting = true;
      this.hall.state(STILL + GATE);
      for (BlockPos pos : this.gate()) {
         this.wall(pos, null, true);
      }
      this.stage.sound(SoundEvents.PISTON_EXTEND, wx(250, 37), 7, wz(250, 37), 3.0F, 0.5F);
      this.stage.sound(SoundEvents.ANVIL_LAND, wx(250, 37), 7, wz(250, 37), 2.0F, 0.5F);
   }

   void hall(int state) {
      this.hall.state(state);
   }

   /** Whom the drawers go for: a tagged hunter, else the nearest. */
   ServerPlayer wanted(ServerPlayer nearest) {
      for (Tag tag : this.tags.values()) {
         if (tag.hunter.isAlive() && !this.filed(tag.hunter) && this.stage.hunters().contains(tag.hunter)) {
            return tag.hunter;
         }
      }
      return nearest;
   }

   boolean tagged(ServerPlayer player) {
      return this.tags.containsKey(player.getUUID());
   }

   int tagged() {
      return this.tags.size();
   }

   int out() {
      return (int)this.lanes.stream().filter(l -> l.age < WARNS + RUNS + STANDS).count();
   }

   /** A place on the wall a drawer can come from: {angle, dx, dz, distance to the target}, or null. */
   private double[] runner(double x, double z, double apartFrom) {
      List<double[]> good = new ArrayList<>();
      for (int hour : Floor05Tower.HOURS) {
         for (int side = -1; side <= 1; side += 2) {
            if (hour == 180 && side > 0) {
               continue;
            }
            double t = hour + side * 7, fx = wx(t, EDGE), fz = wz(t, EDGE), d = Math.hypot(x - fx, z - fz);
            if (d < 2 || d > 25 || apartFrom >= 0 && Floor05Tower.apart(t, apartFrom) < 40 || this.lanes.stream().anyMatch(l -> Math.hypot(l.x - fx, l.z - fz) < 4)) {
               continue;
            }
            double to = Floor05Tower.angle(fx - x, fz - z), off = Floor05Tower.apart(to, t);
            // not through the slab
            boolean slab = false;
            for (double k = 0; k < 24; k += 1) {
               double px = fx + (x - fx) / d * k, pz = fz + (z - fz) / d * k;
               slab |= Math.abs(px) < 3.2 && pz > -12.2 && pz < -2.8;
            }
            if (off < 20 && !slab) {
               good.add(new double[] {t, (x - fx) / d, (z - fz) / d, d});
            }
         }
      }
      return good.isEmpty() ? null : good.get(this.level.random.nextInt(good.size()));
   }

   /** Calls a drawer out across the floor at someone. Returns the angle it comes from, or -1 when none reaches. */
   double drawer(ServerPlayer at, double apartFrom) {
      double[] from = this.runner(this.stage.x(at.getX()), this.stage.z(at.getZ()), apartFrom);
      if (from == null) {
         return -1;
      }
      Lane lane = new Lane();
      lane.x = wx(from[0], EDGE);
      lane.z = wz(from[0], EDGE);
      lane.dx = from[1];
      lane.dz = from[2];
      lane.length = 24;
      lane.prop = this.stage.prop("long", lane.x, 0, lane.z, (float)Math.toDegrees(Math.atan2(-lane.dx, lane.dz)), WARN + 240);
      this.lanes.add(lane);
      this.stage.sound(SoundEvents.CHAIN_STEP, lane.x, 1, lane.z, 2.4F, 0.6F);
      return from[0];
   }

   private void lanes() {
      for (Iterator<Lane> it = this.lanes.iterator(); it.hasNext();) {
         Lane l = it.next();
         l.age++;
         int run = l.age - WARNS, still = run - RUNS, rattle = still - STANDS, home = rattle - RATTLES;
         Vec3 foot = this.stage.world(l.x, 0, l.z);
         if (run < 0) {
            if (l.age % 3 == 1) {
               Floor05Dead.lane(this.level, foot.x, foot.y, foot.z, l.dx, l.dz, l.length, 1.6, Floor05.WARNING);
            }
            if (l.age % 6 == 0) {
               this.stage.sound(SoundEvents.CHAIN_STEP, l.x, 1, l.z, 2.4F, 0.6F + l.age * 0.02F);
            }
         } else if (still < 0) {
            if (run == 0) {
               l.prop.state(OUT + 240);
               this.stage.sound(SoundEvents.BARREL_OPEN, l.x, 1, l.z, 3.0F, 0.5F);
               this.stage.sound(SoundEvents.PISTON_EXTEND, l.x, 1, l.z, 3.0F, 0.5F);
            }
            double tip = l.length * (run + 1) / RUNS;
            for (ServerPlayer player : this.stage.hunters()) {
               double f = this.forward(l, player), side = this.aside(l, player);
               if (f > tip - 4.5 && f < tip + 0.7 && Math.abs(side) < 1.8 && this.stage.y(player.getY()) < 1.4 && !this.filed(player) && l.struck.add(player.getUUID()) && !l.harmless && this.keeper != null) {
                  if (this.keeper.burnt(player, 1.0F)) {
                     // carried along before it, and a little out of its way
                     double out = Math.signum(side) * 0.24;
                     Fight.throwBack(player, player.getX() - (l.dx - l.dz * out), player.getZ() - (l.dz + l.dx * out), 8.0, 0.35);
                  }
               }
            }
         } else if (still == 0) {
            this.stage.sound(SoundEvents.ANVIL_LAND, l.x + l.dx * 24, 1, l.z + l.dz * 24, 1.6F, 0.5F);
            for (double d = 1.5; d < l.length; d += 0.4) {
               for (double s = -0.9; s <= 0.9; s += 0.45) {
                  BlockPos pos = BlockPos.containing(this.stage.world(l.x + l.dx * d - l.dz * s, 0.1, l.z + l.dz * d + l.dx * s));
                  if (Math.hypot(pos.getX() - this.stage.middle.getX(), pos.getZ() - this.stage.middle.getZ()) < 38.9) {
                     this.wall(pos, l.body, false);
                  }
               }
            }
         } else if (rattle >= 0 && home < 0) {
            if (rattle == 0) {
               l.prop.state(RATTLE + 240);
            }
            if (rattle % 4 == 0) {
               this.stage.sound(SoundEvents.CHAIN_STEP, l.x + l.dx * 12, 1, l.z + l.dz * 12, 2.0F, 0.9F);
               Floor05Dead.lane(this.level, foot.x, foot.y, foot.z, l.dx, l.dz, l.length, 1.6, Floor05.WARNING);
            }
         } else if (home == 0) {
            l.prop.state(HOME + 240);
            l.prop.passing(SHUTS + 6);
            this.clear(l.body);
            this.stage.sound(SoundEvents.PISTON_CONTRACT, l.x, 1, l.z, 3.0F, 0.6F);
            for (ServerPlayer player : this.stage.hunters()) {
               double f = this.forward(l, player);
               if (f > 0 && f < l.length + 0.4 && Math.abs(this.aside(l, player)) < 1.7 && this.stage.y(player.getY()) < 2.3 && !this.filed(player) && !l.harmless && this.keeper != null && this.keeper.burnt(player, 0.3F)) {
                  Floor05Dead.push(player, -l.dx * 1.4, 0.3, -l.dz * 1.4);
               }
            }
         } else if (home >= SHUTS) {
            this.stage.sound(SoundEvents.BARREL_CLOSE, l.x, 1, l.z, 3.0F, 0.5F);
            it.remove();
         }
      }
   }

   private double forward(Lane l, ServerPlayer p) {
      return (this.stage.x(p.getX()) - l.x) * l.dx + (this.stage.z(p.getZ()) - l.z) * l.dz;
   }

   private double aside(Lane l, ServerPlayer p) {
      return -(this.stage.x(p.getX()) - l.x) * l.dz + (this.stage.z(p.getZ()) - l.z) * l.dx;
   }

   private void clear(List<BlockPos> body) {
      for (BlockPos pos : body) {
         this.unwall(pos);
      }
      body.clear();
   }

   /** Everything that is out goes home now, and hurts nobody. */
   void drawersHome() {
      for (Lane l : this.lanes) {
         l.harmless = true;
         if (l.age < WARNS) {
            l.age = WARNS + RUNS + STANDS + RATTLES + SHUTS;
            l.prop.discard();
         } else if (l.age < WARNS + RUNS + STANDS) {
            l.age = WARNS + RUNS + STANDS - 1;
         }
      }
   }

   /** The front of a drawer lights up at this angle. */
   FloorProp glow(double t, double dx, double dz, int length) {
      double x = wx(t, EDGE), z = wz(t, EDGE);
      return this.stage.prop("long", x, 0, z, (float)Math.toDegrees(Math.atan2(-dx, dz)), WARN + length * 10);
   }

   /** A drawer flies open here and shuts again. */
   void burst(double t, int length, double y) {
      this.stage.prop("long", wx(t, EDGE), y, wz(t, EDGE), Floor05Tower.inward(t), BURST + length * 10).passing(40);
      this.stage.sound(SoundEvents.BARREL_OPEN, wx(t, 39), y + 1, wz(t, 39), 2.4F, 0.6F);
   }

   // ---------------------------------------------------------------- what is emptied from above

   /** A high drawer opens and drops what is in it on a place on the floor. */
   void pour(double x, double z, boolean living, int ticks) {
      double t = Floor05Tower.angle(x, z), r = Math.hypot(x, z);
      int row = 26;
      while (row > 8 && Floor05Tower.taken(t, row - 0.5, row + 2.5)) {
         row -= 2;
      }
      this.onWall("shove", t, Floor05Tower.FRONT, row, 1).passing(80).state(3);
      int far = (int)Math.round(Math.max(0, Floor05Tower.FRONT - r) * 4);
      FloorProp body = this.stage.prop("drop", x, 0, z, (float)((t + 180) % 360), (living ? 1 : 0) + 2 * far + 1000 * row).passing(living ? ticks : ticks + 50);
      this.stage.sound(SoundEvents.BARREL_OPEN, wx(t, 38), row, wz(t, 38), 3.0F, 0.6F);
      if (this.cabinet != null) {
         this.cabinet.state(this.cabinet.state());
      }
      if (living) {
         this.stage.after(ticks, () -> {
            this.called.removeIf(one -> !one.isAlive());
            if (this.over || this.keeper == null || !this.keeper.isAlive() || this.called.size() >= 2 || this.calledInAll >= 4) {
               return;
            }
            Floor05Dead.Drawn one = this.stage.add(0, Floor05.drawn.get(), x, 0.1, z, body.getYRot());
            if (one != null) {
               one.called = true;
               one.setHealth(one.getMaxHealth() * 0.5F);
               this.called.add(one);
               this.calledInAll++;
            }
         });
      }
   }

   boolean mayCall() {
      this.called.removeIf(one -> !one.isAlive());
      return this.called.size() < 2 && this.calledInAll < 4;
   }

   // ---------------------------------------------------------------- the cabinet

   void setCabinet(double x, double z, float yaw) {
      this.cabinet = this.stage.prop("cabinet", x, 0, z, yaw, 0, 4.6F, 4.2F, (prop, hunter) -> {
         if (this.cabinetLeft <= 0 || this.over) {
            return;
         }
         this.cabinetLeft--;
         this.stage.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, x, 1.5, z, 1.6F, 0.7F);
         this.level.sendParticles(ParticleTypes.WHITE_ASH, prop.getX(), prop.getY() + 2, prop.getZ(), 30, 1.2, 1.0, 1.2, 0.0);
         if (this.cabinetLeft > 0) {
            prop.state(6 - this.cabinetLeft);
         } else {
            this.breakCabinet();
         }
      });
      double a = Math.toRadians(yaw), ax = Math.cos(a), az = Math.sin(a);
      for (double k = -1.3; k <= 1.31; k += 0.4) {
         BlockPos pos = BlockPos.containing(this.stage.world(x + ax * k, 0.1, z + az * k));
         for (int y = 0; y < 3; y++) {
            this.wall(pos.above(y), this.cabinetBody, false);
         }
      }
      this.stage.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, x, 1, z, 2.0F, 0.5F);
   }

   private void breakCabinet() {
      this.cabinetLeft = 0;
      if (!this.over) {
         this.stage.say("lifted");
      }
      if (this.cabinet == null) {
         return;
      }
      this.cabinet.state(10);
      this.cabinet.passing(70);
      this.clear(this.cabinetBody);
      double x = this.stage.x(this.cabinet.getX()), z = this.stage.z(this.cabinet.getZ());
      this.stage.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, x, 1, z, 2.4F, 0.6F);
      this.stage.sound(SoundEvents.BEACON_DEACTIVATE, x, 1, z, 2.0F, 1.2F);
      Fx.shards(this.level, this.cabinet.getX(), this.cabinet.getY() + 1.8, this.cabinet.getZ(), 40, 1.2, 0.5, Floor05.TURQUOISE);
      this.cabinet = null;
   }

   boolean cabinetStands() {
      return this.cabinet != null && this.cabinetLeft > 0;
   }

   // ---------------------------------------------------------------- tags

   /** A tag leaves the Mortician's hand. */
   void fling(Vec3 from, ServerPlayer at) {
      Flying f = new Flying();
      f.at = from;
      f.by = at.position().add(0, at.getBbHeight() * 0.6, 0).subtract(from).normalize().scale(1.2);
      f.number = this.next;
      this.fly(f);
      this.stage.sound(SoundEvents.CHAIN_PLACE, this.stage.x(from.x), this.stage.y(from.y), this.stage.z(from.z), 1.6F, 1.7F);
   }

   /** Its picture flies by itself: the state tells how steeply. */
   private void fly(Flying f) {
      if (f.prop != null) {
         f.prop.discard();
      }
      double flat = Math.max(0.05, Math.hypot(f.by.x, f.by.z));
      f.prop = this.stage.prop("tag_" + f.number + "_0", this.stage.x(f.at.x), this.stage.y(f.at.y), this.stage.z(f.at.z), (float)Math.toDegrees(Math.atan2(-f.by.x, f.by.z)), (f.back ? 11000 : 1000) + (int)Math.round(f.by.y / flat * 100));
      f.prop.passing(40);
      this.flying.add(f);
   }

   private void flying() {
      for (Flying f : List.copyOf(this.flying)) {
         Vec3 to = f.at.add(f.by);
         HitResult wall = this.keeper == null ? null : this.level.clip(new ClipContext(f.at, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.keeper));
         boolean stop = --f.left <= 0 || wall != null && wall.getType() != HitResult.Type.MISS || this.over;
         if (f.back) {
            if (this.keeper != null && this.keeper.getBoundingBox().inflate(0.8).clip(f.at, to).isPresent() || this.keeper != null && this.keeper.getBoundingBox().inflate(0.8).contains(to)) {
               this.keeper.stunned();
               stop = true;
            }
         } else {
            for (ServerPlayer player : this.stage.hunters()) {
               AABB body = player.getBoundingBox().inflate(0.4);
               if (this.filed(player) || !body.contains(f.at) && body.clip(f.at, to).isEmpty()) {
                  continue;
               }
               stop = true;
               boolean parried = Floor05Dead.guarding(player);
               boolean hurt = this.keeper != null && Fight.hurt(player, this.level.damageSources().mobAttack(this.keeper), this.keeper.power(0.25F));
               if (parried && !hurt && this.keeper != null) {
                  Flying back = new Flying();
                  back.at = player.getEyePosition();
                  back.by = this.keeper.position().add(0, 2.6, 0).subtract(back.at).normalize().scale(1.6);
                  back.number = f.number;
                  back.back = true;
                  this.fly(back);
               } else if (hurt) {
                  this.hang(player);
               }
               break;
            }
         }
         f.at = to;
         if (stop) {
            f.prop.discard();
            this.flying.remove(f);
         }
      }
   }

   private void hang(ServerPlayer player) {
      Tag tag = this.tags.get(player.getUUID());
      if (tag != null) {
         tag.left = TAGGED;
         return;
      }
      tag = new Tag();
      tag.hunter = player;
      // the hunters' own numbers have five digits however long this goes on
      tag.prop = this.stage.prop("tag_" + this.next + "_0", this.stage.x(player.getX()), this.stage.y(player.getY()) + 2.3, this.stage.z(player.getZ()), 0, 0);
      this.next = Math.min(99999, this.next + 1);
      this.tags.put(player.getUUID(), tag);
      this.stage.sound(SoundEvents.ANVIL_USE, this.stage.x(player.getX()), this.stage.y(player.getY()), this.stage.z(player.getZ()), 0.8F, 1.6F);
   }

   private void tags() {
      for (Iterator<Tag> it = this.tags.values().iterator(); it.hasNext();) {
         Tag tag = it.next();
         ServerPlayer p = tag.hunter;
         if (--tag.left <= 0 || this.over || !p.isAlive() || p.isRemoved() || !this.stage.everyone().contains(p)) {
            tag.prop.discard();
            it.remove();
            continue;
         }
         tag.prop.moveTo(p.getX(), p.getY() + p.getBbHeight() + 0.45, p.getZ(), 0, 0);
         tag.prop.hasImpulse = true;
      }
   }

   // ---------------------------------------------------------------- being filed

   boolean filed(ServerPlayer player) {
      return this.shut.containsKey(player.getUUID());
   }

   /** Shuts a hunter in the nearest drawer. It opens by itself, whatever happens. */
   int file(ServerPlayer player) {
      int best = Floor05Tower.HOURS[0];
      double t = Floor05Tower.angle(this.stage.x(player.getX()), this.stage.z(player.getZ()));
      for (int hour : Floor05Tower.HOURS) {
         int h = hour;
         if (Floor05Tower.apart(hour, t) < Floor05Tower.apart(best, t) && this.shut.values().stream().noneMatch(s -> s.hour == h)) {
            best = hour;
         }
      }
      Shut s = new Shut();
      s.hunter = player;
      s.hour = best;
      int[] cell = Floor05Tower.cell(best);
      double out = best == 180 ? 174 : best;
      // the slit faces the floor, square to the drawer
      float yaw = Math.round(Floor05Tower.inward(out) / 90.0F) * 90.0F % 360;
      s.lid = this.stage.prop("lid", cell[0], 0, cell[1], yaw, 0, 0.98F, 0.98F, (prop, hunter) -> {
         if (hunter == s.hunter && --s.inside > 0) {
            this.knock(s, prop, 6 - s.inside);
         }
      });
      s.front = this.stage.prop("long", wx(out, EDGE), 0, wz(out, EDGE), Floor05Tower.inward(out), SHUT, 3.2F, 2.0F, (prop, hunter) -> {
         if (hunter != s.hunter && --s.outside > 0) {
            this.knock(s, prop, SHUT);
         }
      });
      this.shut.put(player.getUUID(), s);
      player.stopRiding();
      this.put(player, cell[0], 0, cell[1], yaw);
      player.setPose(net.minecraft.world.entity.Pose.SWIMMING);
      this.stage.sound(SoundEvents.BARREL_CLOSE, wx(out, 40), 0.5, wz(out, 40), 2.4F, 0.5F);
      this.stage.sound(SoundEvents.ANVIL_LAND, wx(out, 40), 0.5, wz(out, 40), 1.0F, 0.5F);
      return best;
   }

   private void knock(Shut s, FloorProp prop, int state) {
      prop.state(state);
      this.level.playSound(null, prop.getX(), prop.getY(), prop.getZ(), SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.PLAYERS, 0.8F, 0.8F);
   }

   private void shutIn() {
      for (Shut s : List.copyOf(this.shut.values())) {
         boolean gone = s.hunter.isRemoved() || !s.hunter.isAlive() || !this.stage.everyone().contains(s.hunter);
         int[] cell = Floor05Tower.cell(s.hour);
         boolean away = s.hunter.position().distanceToSqr(this.stage.world(cell[0], 0, cell[1])) > 4.0;
         if (--s.left <= 0 || s.inside <= 0 || s.outside <= 0 || gone || away || this.over || this.keeper == null || !this.keeper.isAlive()) {
            this.open(s, !gone && !away);
         }
      }
   }

   private void open(Shut s, boolean bring) {
      this.shut.remove(s.hunter.getUUID());
      s.lid.discard();
      s.front.state(BURST + 30);
      s.front.passing(40);
      double t = s.hour == 180 ? 174 : s.hour;
      this.stage.sound(SoundEvents.BARREL_OPEN, wx(t, 39), 0.5, wz(t, 39), 2.4F, 0.7F);
      if (bring) {
         double r = free(this.level, s.hunter, this.stage.middle, t);
         this.put(s.hunter, wx(t, r), 0, wz(t, r), Floor05Tower.inward(t));
      }
   }

   /** How far from the middle there is room to stand before this drawer. */
   private static double free(ServerLevel level, ServerPlayer player, BlockPos middle, double t) {
      for (double r = 36; r > 26; r -= 1.5) {
         Vec3 at = new Vec3(middle.getX() + 0.5 + wx(t, r), middle.getY(), middle.getZ() + 0.5 + wz(t, r));
         if (level.noBlockCollision(player, new AABB(at.x - 0.3, at.y + 0.01, at.z - 0.3, at.x + 0.3, at.y + 1.8, at.z + 0.3))) {
            return r;
         }
      }
      return 36;
   }

   /** Someone is leaving the game: not from inside a drawer. */
   void leaves(ServerPlayer player) {
      Shut s = this.shut.get(player.getUUID());
      if (s != null) {
         this.open(s, false);
         double t = s.hour == 180 ? 174 : s.hour, r = free(this.level, player, this.stage.middle, t);
         Vec3 at = this.stage.world(wx(t, r), 0, wz(t, r));
         player.setPos(at.x, at.y, at.z);
      }
   }

   /** Lets a hunter out who lies in a drawer without any fight knowing of it. */
   static void letOut(ServerPlayer player) {
      Floor05Room room = with(player);
      if (room != null && room.filed(player)) {
         return;
      }
      BlockPos m = Halls.middle(player.serverLevel(), Halls.of(5));
      double x = player.getX() - m.getX() - 0.5, y = player.getY() - m.getY(), z = player.getZ() - m.getZ() - 0.5;
      if (y < -0.5 || y > 1.0) {
         return;
      }
      for (int hour : Floor05Tower.HOURS) {
         int[] cell = Floor05Tower.cell(hour);
         if (Math.abs(x - cell[0]) < 0.8 && Math.abs(z - cell[1]) < 0.8) {
            double t = hour == 180 ? 174 : hour, r = free(player.serverLevel(), player, m, t);
            player.teleportTo(player.serverLevel(), m.getX() + 0.5 + wx(t, r), m.getY(), m.getZ() + 0.5 + wz(t, r), Floor05Tower.inward(t), 0);
         }
      }
   }

   /** The hour whose drawer is shut on someone, or -1. */
   int busy() {
      return this.shut.isEmpty() ? -1 : this.shut.values().iterator().next().hour;
   }

   // ---------------------------------------------------------------- the end

   /** The Mortician is beaten: all they had set going comes to rest. */
   void keeperFell() {
      this.over = true;
      this.drawersHome();
      this.breakCabinet();
      this.shutIn();
      this.tags();
      for (Flying f : this.flying) {
         f.prop.discard();
      }
      this.flying.clear();
      for (Floor05Dead one : List.copyOf(this.called)) {
         Fx.shards(this.level, one.getX(), one.getY() + 0.5, one.getZ(), 14, 0.5, 0.2, 0xC4BDA9);
         one.discard();
      }
      this.called.clear();
   }

   /** The bed they lie down in runs out here. */
   FloorProp bed(double t) {
      this.stage.sound(SoundEvents.BARREL_OPEN, wx(t, 39), 1, wz(t, 39), 2.0F, 0.4F);
      return this.onWall("long", t, EDGE, 0, BED + 70);
   }

   /** The drawer has shut: their card, their tag, and then every other drawer in the tower. */
   void filedThemself(double t) {
      this.onWall("tag_2_0", t, EDGE - 0.35, 0.35, 1);
      this.stage.sound(SoundEvents.CHAIN_PLACE, wx(t, 39), 1, wz(t, 39), 1.6F, 1.6F);
      this.closeAll();
   }

   private void closeAll() {
      if (this.gateOpen || this.memory("closing")) {
         return;
      }
      this.hall.state(CLOSING);
      for (BlockPos pos : this.gate()) {
         this.unwall(pos);
      }
      for (int i = 0; i < 13; i++) {
         int row = i;
         this.stage.after(1 + i * 5, () -> {
            double t = row * 137.5 % 360;
            this.stage.sound(SoundEvents.BARREL_CLOSE, wx(t, 36), row * 4, wz(t, 36), 3.0F, 0.5F + row * 0.03F);
         });
      }
      this.stage.after(72, () -> this.stage.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0, Floor05Tower.KING, -38, 5.0F, 0.5F));
      this.stage.after(90, () -> {
         this.stage.sound(SoundEvents.CHAIN_PLACE, 0, 2, 39, 2.4F, 0.4F);
         this.stage.sound(SoundEvents.PISTON_CONTRACT, 0, 2, 39, 2.0F, 0.5F);
      });
      this.stage.after(130, () -> {
         for (int x = -3; x <= 3; x++) {
            for (int y = 0; y < 5; y++) {
               this.unwall(this.stage.middle.offset(x, y, 41));
               this.unwall(this.stage.middle.offset(x, y, 40));
            }
         }
         this.gateOpen = true;
      });
   }

   private boolean memory(String key) {
      return this.stage.memory.put(key, 1) != null;
   }

   void won() {
      this.over = true;
      // should the scene of their end not play, the tower still shuts and the gate still opens
      this.stage.after(170, this::closeAll);
   }
}
