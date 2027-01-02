package com.sololeveling;

import com.mojang.math.Transformation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** What the Citadel creatures' own moves are made of (docs/jobs/citadel.md). */
final class CitadelMoveKit {
   private CitadelMoveKit() {
   }

   // ---------------------------------------------------------------- choosing

   private static final Map<Class<?>, Method[]> OWN = new HashMap<>();
   private static final Map<Mob, int[]> BEHIND = new WeakHashMap<>();
   private static final Map<Mob, Integer> LAST = new WeakHashMap<>();

   private static Method method(Class<?> type, String name) {
      try {
         Method method = type.getMethod(name);
         method.setAccessible(true);
         return method;
      } catch (ReflectiveOperationException | RuntimeException e) {
         return null;
      }
   }

   /** Whether it is in an attack of its own mod's making, or not awake yet: a move would cut that off. Their mods all tell, each by its own word. */
   static boolean occupied(Mob mob) {
      Method[] ask = OWN.computeIfAbsent(mob.getClass(), type -> new Method[] {method(type, "getAttackState"), method(type, "getAnimationTick"), method(type, "isJumpAttacking"),
         method(type, "isCharging"), method(type, "getActive"), method(type, "isActive")});
      try {
         for (int i = 0; i < ask.length; i++) {
            Object said = ask[i] == null ? null : ask[i].invoke(mob);
            if (said instanceof Integer number && number != 0 || said instanceof Boolean yes && yes != i >= 4) {
               return true;
            }
         }
      } catch (ReflectiveOperationException e) {
         return false;
      }
      return mob.isPassenger() || mob.isNoAi();
   }

   /** Every half second: counts how long somebody has stood behind it. */
   static void watchBack(Mob mob, ServerLevel level) {
      int[] count = BEHIND.computeIfAbsent(mob, m -> new int[1]);
      count[0] = behind(mob, level) != null ? count[0] + 1 : 0;
   }

   /** It has answered whoever stood there. */
   static void answered(Mob mob) {
      BEHIND.remove(mob);
   }

   /** Two seconds of somebody behind it. */
   static boolean pestered(Mob mob) {
      int[] count = BEHIND.get(mob);
      return count != null && count[0] >= 4;
   }

   static ServerPlayer behind(Mob mob, ServerLevel level) {
      Vec3 look = Vec3.directionFromRotation(0.0F, mob.yBodyRot);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         Vec3 way = player.position().subtract(mob.position());
         if (Fight.fair(player) && way.horizontalDistance() < mob.getBbWidth() * 0.5 + 3.5 && Math.abs(way.y) < 3.0 && way.multiply(1.0, 0.0, 1.0).normalize().dot(look) < -0.3) {
            return player;
         }
      }
      return null;
   }

   /** Tries these in a changing order, the one it did last at the very end. */
   @SafeVarargs
   static MobJobs.Act pick(Mob mob, Supplier<MobJobs.Act>... all) {
      List<Integer> order = new ArrayList<>();
      for (int i = 0; i < all.length; i++) {
         order.add(mob.getRandom().nextInt(order.size() + 1), i);
      }
      Integer last = LAST.get(mob);
      if (last != null && order.remove(last)) {
         order.add(last);
      }
      for (int i : order) {
         MobJobs.Act act = all[i].get();
         if (act != null) {
            LAST.put(mob, i);
            return act;
         }
      }
      return null;
   }

   static double flat(Mob mob, ServerPlayer player) {
      return player.position().subtract(mob.position()).horizontalDistance();
   }

   /** Everyone it can see within reach. */
   static List<ServerPlayer> hunters(Mob mob, double reach) {
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer player : java.util.List.copyOf(((ServerLevel)mob.level()).players())) {
         if (Fight.fair(player) && player.distanceToSqr(mob) < reach * reach && mob.hasLineOfSight(player)) {
            all.add(player);
         }
      }
      return all;
   }

   /** Whoever stands back the farthest, at least this far off; null if nobody does. */
   static ServerPlayer far(Mob mob, double least) {
      ServerPlayer best = null;
      double most = least;
      for (ServerPlayer player : hunters(mob, 26.0)) {
         double d = flat(mob, player);
         if (d >= most) {
            most = d;
            best = player;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- places

   /** The floor under a place, or null where there is none near. */
   static Vec3 floor(Mob mob, double x, double y, double z) {
      BlockHitResult hit = mob.level().clip(new ClipContext(new Vec3(x, y + 1.2, z), new Vec3(x, y - 2.5, z), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, mob));
      return hit.getType() == HitResult.Type.MISS || hit.isInside() || !mob.level().getFluidState(hit.getBlockPos()).isEmpty() ? null : hit.getLocation();
   }

   /** The floor there if the creature fits and may be there, else null. */
   static Vec3 stands(Mob mob, double x, double y, double z) {
      if (!CitadelMoveRooms.allows(mob, x, z)) {
         return null;
      }
      Vec3 at = floor(mob, x, y, z);
      if (at == null) {
         return null;
      }
      AABB body = mob.getBoundingBox().move(at.subtract(mob.position()));
      return mob.level().noCollision(mob, new AABB(body.minX + 0.05, body.minY + 0.15, body.minZ + 0.05, body.maxX - 0.05, body.maxY, body.maxZ - 0.05)) ? at : null;
   }

   /** Whether nothing solid is between its place and this one, for its whole width; {@code lift} for what it passes over. */
   private static boolean way(Mob mob, Vec3 to, double lift) {
      Vec3 way = to.subtract(mob.position());
      int steps = Math.max(1, (int)Math.ceil(way.horizontalDistance() / 0.7));
      AABB body = mob.getBoundingBox();
      AABB raised = new AABB(body.minX + 0.05, body.minY + lift, body.minZ + 0.05, body.maxX - 0.05, Math.max(body.maxY, body.minY + lift + 0.5), body.maxZ - 0.05);
      for (int i = 1; i < steps; i++) {
         if (!mob.level().noCollision(mob, raised.move(way.scale((double)i / steps)))) {
            return false;
         }
      }
      return true;
   }

   /** As far towards there as it can get with a clear way, or null if that is less than {@code least}. */
   static Vec3 toward(Mob mob, Vec3 there, double lift, double least) {
      Vec3 way = there.subtract(mob.position());
      for (double part : new double[] {1.0, 0.85, 0.7, 0.55, 0.4}) {
         Vec3 want = mob.position().add(way.scale(part));
         if (want.subtract(mob.position()).horizontalDistance() < least) {
            return null;
         }
         Vec3 at = stands(mob, want.x, want.y, want.z);
         if (at != null && way(mob, at, lift)) {
            return at;
         }
      }
      return null;
   }

   /** Walks there between moves, if it could stand there. */
   static boolean walk(Mob mob, double x, double z, double speed) {
      Vec3 at = stands(mob, x, mob.getY(), z);
      return at != null && mob.getNavigation().moveTo(at.x, at.y, at.z, speed);
   }

   /** Walks round a hunter at this distance; which way changes now and then. */
   static void circle(Mob mob, ServerPlayer target, double away, double speed) {
      double side = (mob.tickCount / 90 + mob.getId()) % 2 == 0 ? 1.0 : -1.0;
      for (double turn : new double[] {side * 0.7, side * -0.7}) {
         Vec3 at = round(mob, target, away, turn);
         if (walk(mob, at.x, at.z, speed)) {
            return;
         }
      }
   }

   /** The place at this distance from a hunter, turned by an angle from where the creature stands now. */
   static Vec3 round(Mob mob, ServerPlayer target, double away, double turn) {
      Vec3 from = mob.position().subtract(target.position());
      double a = Math.atan2(from.z, from.x) + turn;
      return target.position().add(Math.cos(a) * away, 0.0, Math.sin(a) * away);
   }

   /** Out of a hunter's reach, by the straight way or slanting. */
   static void backOff(Mob mob, ServerPlayer target, double away, double speed) {
      for (double turn : new double[] {0.0, 0.8, -0.8}) {
         Vec3 at = round(mob, target, away, turn);
         if (walk(mob, at.x, at.z, speed)) {
            return;
         }
      }
   }

   // ---------------------------------------------------------------- things shown

   private static CompoundTag shape(boolean block, float size) {
      CompoundTag tag = new CompoundTag();
      float half = block ? -size * 0.5F : 0.0F;
      // an item is turned on edge, so that it tumbles the way it flies
      Transformation shape = new Transformation(new Vector3f(half, half, half), block ? new Quaternionf() : new Quaternionf().rotationY(Mth.HALF_PI), new Vector3f(size, size, size), new Quaternionf());
      Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE, shape).result().ifPresent(done -> tag.put("transformation", done));
      tag.putInt("teleport_duration", 1);
      return tag;
   }

   /** A block shown in the air: never saved, and gone by itself soon after nobody moves it any more. */
   private static final class ShownBlock extends Display.BlockDisplay {
      ShownBlock(ServerLevel level, BlockState what, float size) {
         super(EntityType.BLOCK_DISPLAY, level);
         CompoundTag tag = shape(true, size);
         tag.put("block_state", NbtUtils.writeBlockState(what));
         this.readAdditionalSaveData(tag);
      }

      @Override
      public void tick() {
         super.tick();
         if (this.tickCount > 100) {
            this.discard();
         }
      }

      @Override
      public boolean shouldBeSaved() {
         return false;
      }
   }

   private static final class ShownItem extends Display.ItemDisplay {
      ShownItem(ServerLevel level, ItemStack what, float size) {
         super(EntityType.ITEM_DISPLAY, level);
         CompoundTag tag = shape(false, size);
         tag.put("item", what.save(level.registryAccess()));
         this.readAdditionalSaveData(tag);
      }

      @Override
      public void tick() {
         super.tick();
         if (this.tickCount > 100) {
            this.discard();
         }
      }

      @Override
      public boolean shouldBeSaved() {
         return false;
      }
   }

   // ---------------------------------------------------------------- a move

   /** A place on the floor where something is about to land. */
   private static final class Spot {
      Vec3 at;
      double radius, inner, blocks;
      int left, total;
      float share;
      int colour;
      Wounds.Kind wound;
      Consumer<Vec3> then;
   }

   /** A thing in flight that is no block: an axe, bones, a head. */
   private static final class Flyer {
      Display shown;
      Vec3 at, speed;
      double gravity, blocks;
      int left;
      float share, spin, turned;
      Wounds.Kind wound;
      Set<UUID> hit;
      boolean returns, home;
   }

   /** One move: rests the creature's own mind while it lasts and gives it back whatever happens. */
   abstract static class Move implements MobJobs.Act {
      final Mob mob;
      final ServerLevel level;
      ServerPlayer prey;
      final Set<UUID> struck = new HashSet<>();
      private final List<Spot> spots = new ArrayList<>();
      private final List<Flyer> flyers = new ArrayList<>();
      private final List<Display> shown = new ArrayList<>();
      private boolean over;

      Move(Mob mob, ServerPlayer prey) {
         this.mob = mob;
         this.level = (ServerLevel)mob.level();
         this.prey = prey;
      }

      /** One tick of it; false when the creature is done. What it left in the air or on the floor still lands. */
      abstract boolean step(int age);

      @Override
      public final boolean tick(int age) {
         if (age > 240) {
            return false;
         }
         if (!this.over) {
            this.quiet();
            if (this.prey != null && (!Fight.fair(this.prey) || this.prey.level() != this.level || this.prey.distanceToSqr(this.mob) > 40.0 * 40.0)
               || !this.step(age)) {
               this.over = true;
               this.release();
            }
         }
         this.land();
         this.fly();
         return !this.over || !this.spots.isEmpty() || !this.flyers.isEmpty();
      }

      @Override
      public final void stop() {
         this.over = true;
         this.release();
         this.spots.clear();
         this.flyers.clear();
         this.shown.forEach(Display::discard);
         this.shown.clear();
      }

      private void quiet() {
         this.mob.getNavigation().stop();
         this.mob.goalSelector.disableControlFlag(Goal.Flag.MOVE);
         this.mob.goalSelector.disableControlFlag(Goal.Flag.LOOK);
         this.mob.goalSelector.disableControlFlag(Goal.Flag.JUMP);
         this.mob.fallDistance = 0.0F;
      }

      private void release() {
         this.mob.goalSelector.enableControlFlag(Goal.Flag.MOVE);
         this.mob.goalSelector.enableControlFlag(Goal.Flag.LOOK);
         this.mob.goalSelector.enableControlFlag(Goal.Flag.JUMP);
         Holds.drop(this.mob);
      }

      // ---- the body

      void face(Vec3 at, float most) {
         Vec3 way = at.subtract(this.mob.position());
         if (way.horizontalDistanceSqr() > 0.01) {
            this.turn((float)Math.toDegrees(Math.atan2(-way.x, way.z)), most);
         }
         this.mob.getLookControl().setLookAt(at.x, at.y + 1.4, at.z);
      }

      void turn(float yaw, float most) {
         float now = Mth.approachDegrees(this.mob.getYRot(), yaw, most);
         this.mob.setYRot(now);
         this.mob.yBodyRot = now;
         this.mob.setYHeadRot(now);
      }

      /** Flat, one long. */
      Vec3 to(Vec3 at) {
         Vec3 way = at.subtract(this.mob.position()).multiply(1.0, 0.0, 1.0);
         return way.lengthSqr() < 1.0E-4 ? this.ahead() : way.normalize();
      }

      Vec3 ahead() {
         return Vec3.directionFromRotation(0.0F, this.mob.getYRot());
      }

      double half() {
         return this.mob.getBbWidth() * 0.5;
      }

      /** Moves this way this tick unless that leads out of the room, off an edge or into a wall. */
      boolean push(Vec3 way, double speed) {
         Vec3 next = this.mob.position().add(way.scale(speed + this.half() * 0.6));
         if (this.mob.horizontalCollision && this.mob.onGround() && speed > 0.3 || !CitadelMoveRooms.allows(this.mob, next.x, next.z) || floor(this.mob, next.x, next.y, next.z) == null) {
            this.halt();
            return false;
         }
         this.mob.setDeltaMovement(way.x * speed, this.mob.getDeltaMovement().y, way.z * speed);
         this.mob.hasImpulse = true;
         return true;
      }

      void halt() {
         this.mob.setDeltaMovement(0.0, this.mob.getDeltaMovement().y, 0.0);
         this.mob.hasImpulse = true;
      }

      /** Where a thing in its hands or over its head is, clear of the ceiling. */
      Vec3 hands(double up) {
         Vec3 eye = this.mob.getEyePosition(), want = this.mob.position().add(this.ahead().scale(this.half() * 0.5)).add(0.0, this.mob.getBbHeight() + up, 0.0);
         BlockHitResult hit = this.level.clip(new ClipContext(eye, want, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.mob));
         return hit.getType() == HitResult.Type.MISS ? want : hit.getLocation().add(eye.subtract(want).normalize().scale(0.5));
      }

      // ---- seen and heard

      void sound(SoundEvent sound, float volume, float pitch) {
         this.level.playSound(null, this.mob.getX(), this.mob.getY() + 1.0, this.mob.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
      }

      void sound(Vec3 at, SoundEvent sound, float volume, float pitch) {
         this.level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, volume, pitch);
      }

      void puff(ParticleOptions what, Vec3 at, int count, double spread, double speed) {
         this.level.sendParticles(what, at.x, at.y, at.z, count, spread, spread * 0.6, spread, speed);
      }

      void dust(BlockState what, Vec3 at, int count, double spread) {
         this.puff(new BlockParticleOption(ParticleTypes.BLOCK, what), at, count, spread, 0.1);
      }

      BlockState ground() {
         BlockState state = this.mob.getBlockStateOn();
         return state.isAir() || state.getRenderShape() != RenderShape.MODEL ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : state;
      }

      /** The two edges of a way on the floor, from here so far. */
      void lane(Vec3 from, Vec3 way, double length, double wide, int colour) {
         ParticleOptions dot = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.4F);
         Vec3 side = new Vec3(-way.z, 0.0, way.x).scale(wide);
         for (double d = 0.4; d <= length; d += 0.7) {
            Vec3 at = from.add(way.scale(d)).add(0.0, 0.15, 0.0);
            this.level.sendParticles(dot, at.x + side.x, at.y, at.z + side.z, 1, 0.0, 0.0, 0.0, 0.0);
            this.level.sendParticles(dot, at.x - side.x, at.y, at.z - side.z, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }

      /** The rim of what a swing will reach, before it or all round it. */
      void fan(float yaw, double reach, double arc, int colour) {
         ParticleOptions dot = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.4F);
         int points = Math.max(4, (int)(reach * arc / 40.0));
         for (int i = 0; i <= points; i++) {
            Vec3 way = Vec3.directionFromRotation(0.0F, (float)(yaw - arc * 0.5 + arc * i / points));
            this.level.sendParticles(dot, this.mob.getX() + way.x * reach, this.mob.getY() + 0.15, this.mob.getZ() + way.z * reach, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }

      /** The blade's or claw's path as it swings. */
      void sweep(double reach, double arc, int colour) {
         for (double a = -arc * 0.4; a <= arc * 0.4; a += 28.0) {
            Vec3 at = this.mob.position().add(Vec3.directionFromRotation(0.0F, (float)(this.mob.getYRot() + a)).scale(reach * 0.7)).add(0.0, Math.min(1.3, this.mob.getBbHeight() * 0.5), 0.0);
            Fx.slash(this.level, at.x, at.y, at.z, 1, 0.1, colour);
            this.puff(ParticleTypes.SWEEP_ATTACK, at, 1, 0.0, 0.0);
         }
      }

      Display show(BlockState what, float size, Vec3 at) {
         return this.show(new ShownBlock(this.level, what, size), at);
      }

      Display show(ItemStack what, float size, Vec3 at) {
         return this.show(new ShownItem(this.level, what, size), at);
      }

      private Display show(Display thing, Vec3 at) {
         thing.setPos(at);
         thing.setYRot(this.mob.getYRot());
         this.level.addFreshEntity(thing);
         this.shown.add(thing);
         return thing;
      }

      void hide(Display thing) {
         if (thing != null) {
            thing.discard();
            this.shown.remove(thing);
         }
      }

      // ---- blows

      float power(float share) {
         return MobJobs.power(this.mob, share);
      }

      /** Whether a blow from there reaches this hunter: not through a wall. */
      boolean open(Vec3 from, ServerPlayer player) {
         Vec3 to = player.position().add(0.0, player.getBbHeight() * 0.6, 0.0);
         return this.level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.mob)).getType() == HitResult.Type.MISS;
      }

      /** A blow with its own body: a parry stops it. True if it landed. */
      boolean strike(ServerPlayer player, float share, double blocks, Wounds.Kind wound) {
         if (!Fight.hurt(player, this.level.damageSources().mobAttack(this.mob), this.power(share))) {
            return false;
         }
         if (blocks > 0.0) {
            Fight.throwBack(player, this.mob.getX(), this.mob.getZ(), blocks, 0.35);
         }
         if (wound != null) {
            Wounds.add(player, wound, this.mob, 1);
         }
         return true;
      }

      /** Everyone before it, or all round it, is struck once. */
      int swing(double reach, double arc, float share, double blocks, Wounds.Kind wound) {
         this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
         Vec3 look = this.ahead();
         double least = Math.cos(Math.toRadians(Math.min(arc, 360.0) * 0.5));
         int hits = 0;
         for (ServerPlayer player : hunters(this.mob, reach + 3.0)) {
            Vec3 way = player.position().subtract(this.mob.position());
            boolean near = way.horizontalDistance() <= reach + 0.3 && way.y > -1.8 && way.y < this.mob.getBbHeight() + 0.6;
            if (near && (arc >= 360.0 || way.horizontalDistance() < this.half() || way.multiply(1.0, 0.0, 1.0).normalize().dot(look) >= least) && this.struck.add(player.getUUID())
               && this.strike(player, share, blocks, wound)) {
               hits++;
            }
         }
         return hits;
      }

      /** An area: the full blow in the inner half, three fifths to the edge, a quarter in the splash; nobody behind a wall. */
      void burst(Vec3 at, double inner, double radius, float share, double blocks, Wounds.Kind wound) {
         if (share <= 0.0F) {
            return;
         }
         float whole = this.power(share), plain = this.power(1.0F);
         // a small part of a blow from Legendary Monsters' bosses is taken for one of their fixed numbers and raised far above a full one: never less than half
         boolean fixed = CitadelSpoils.boss(this.mob) && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.mob.getType()).getNamespace().equals("legendary_monsters");
         for (ServerPlayer player : List.copyOf(this.level.players())) {
            double d = Math.hypot(player.getX() - at.x, player.getZ() - at.z);
            if (!Fight.fair(player) || d > radius + Fight.SPLASH || d < inner - 0.3 || player.getY() < at.y - 1.5 || player.getY() > at.y + (inner > 0.0 ? 0.6 : 3.5) || !this.open(at.add(0.0, 1.0, 0.0), player)) {
               continue;
            }
            boolean splash = d > radius + 0.3;
            float part = splash ? Fight.SPLASH_SHARE : inner > 0.0 || d <= radius * 0.5 ? 1.0F : Fight.EDGE_SHARE;
            float amount = whole * part;
            if (Fight.hurt(player, Fight.area(this.mob), fixed ? Math.max(amount, plain * 0.51F) : amount)) {
               Fight.throwBack(player, at.x, at.z, blocks * (splash ? 0.35 : part == 1.0F ? 1.0 : 0.7), 0.3 + 0.2 * part);
               if (wound != null && !splash) {
                  Wounds.add(player, wound, this.mob, 1);
               }
            }
         }
      }

      // ---- on the floor

      /** Warns of something that lands here after so many ticks. The radius is what will be hit. */
      void mark(Vec3 at, double radius, int ticks, float share, double blocks, int colour, Wounds.Kind wound, Consumer<Vec3> then) {
         this.ring(at, 0.0, radius, ticks, share, blocks, colour, wound, then);
      }

      /** The same with a safe middle: whoever is in the air when it passes is spared too. */
      void ring(Vec3 at, double inner, double radius, int ticks, float share, double blocks, int colour, Wounds.Kind wound, Consumer<Vec3> then) {
         Spot spot = new Spot();
         spot.at = at;
         spot.inner = inner;
         spot.radius = radius;
         spot.left = spot.total = Math.max(1, ticks);
         spot.share = share;
         spot.blocks = blocks;
         spot.colour = colour;
         spot.wound = wound;
         spot.then = then;
         this.spots.add(spot);
      }

      private void land() {
         for (Spot spot : List.copyOf(this.spots)) {
            if (spot.left % 3 == 0) {
               DeepBoss.circle(this.level, spot.at.x, spot.at.y + 0.15, spot.at.z, spot.radius, spot.colour, (int)(spot.radius * 7.0) + 4);
               // a second ring closes in as the time runs out
               double closing = Math.max(spot.inner, spot.radius * spot.left / spot.total);
               if (closing > 0.3) {
                  DeepBoss.circle(this.level, spot.at.x, spot.at.y + 0.15, spot.at.z, closing, spot.colour, (int)(closing * 4.0) + 3);
               }
            }
            if (--spot.left > 0) {
               continue;
            }
            this.spots.remove(spot);
            Fx.ring(this.level, spot.at.x, spot.at.y + 0.2, spot.at.z, spot.colour);
            Fx.shards(this.level, spot.at.x, spot.at.y + 0.5, spot.at.z, 10 + (int)(spot.radius * 5.0), spot.radius * 0.4, 0.35, spot.colour);
            if (spot.then != null) {
               spot.then.accept(spot.at);
            }
            this.burst(spot.at, spot.inner, spot.radius, spot.share, spot.blocks, spot.wound);
         }
      }

      // ---- in the air

      /** Throws a thing that is no block. Whoever is in {@code hit} already is spared, so a volley strikes each hunter once. */
      void loose(ItemStack what, float size, Vec3 from, Vec3 speed, double gravity, int ticks, float share, double blocks, float spin, boolean returns, Wounds.Kind wound, Set<UUID> hit) {
         Flyer flyer = new Flyer();
         flyer.shown = this.show(what, size, from);
         flyer.at = from;
         flyer.speed = speed;
         flyer.gravity = gravity;
         flyer.left = ticks;
         flyer.share = share;
         flyer.blocks = blocks;
         flyer.spin = spin;
         flyer.returns = returns;
         flyer.wound = wound;
         flyer.hit = hit;
         this.flyers.add(flyer);
      }

      private void fly() {
         for (Flyer flyer : List.copyOf(this.flyers)) {
            if (flyer.home) {
               Vec3 back = this.mob.getEyePosition().subtract(flyer.at);
               if (back.length() < 1.6 || --flyer.left < -60) {
                  this.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.0F, 0.7F);
                  this.end(flyer);
                  continue;
               }
               flyer.speed = back.normalize().scale(0.85);
            } else {
               flyer.speed = flyer.speed.add(0.0, -flyer.gravity, 0.0);
            }
            Vec3 next = flyer.at.add(flyer.speed);
            BlockHitResult wall = this.level.clip(new ClipContext(flyer.at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.mob));
            // on its way back to the hand no wall holds it
            boolean stopped = !flyer.home && wall.getType() != HitResult.Type.MISS;
            if (stopped) {
               next = wall.getLocation();
            }
            for (ServerPlayer player : List.copyOf(this.level.players())) {
               AABB body = player.getBoundingBox().inflate(0.35);
               if (Fight.fair(player) && !flyer.hit.contains(player.getUUID()) && (body.contains(flyer.at) || body.clip(flyer.at, next).isPresent())) {
                  flyer.hit.add(player.getUUID());
                  if (this.strike(player, flyer.share, 0.0, flyer.wound)) {
                     Vec3 from = player.position().subtract(flyer.speed.multiply(4.0, 0.0, 4.0));
                     Fight.throwBack(player, from.x, from.z, flyer.blocks, 0.3);
                  }
                  stopped = true;
               }
            }
            flyer.at = next;
            flyer.turned = Mth.wrapDegrees(flyer.turned + flyer.spin);
            flyer.shown.setPos(next);
            flyer.shown.setYRot((float)Math.toDegrees(Math.atan2(-flyer.speed.x, flyer.speed.z)));
            flyer.shown.setXRot(flyer.turned);
            if (this.mob.tickCount % 2 == 0) {
               this.puff(ParticleTypes.CRIT, next, 1, 0.05, 0.0);
            }
            if (!flyer.home && (stopped || --flyer.left <= 0)) {
               this.puff(ParticleTypes.CRIT, next, 8, 0.2, 0.2);
               this.sound(next, SoundEvents.TRIDENT_HIT_GROUND, 1.0F, 0.8F);
               if (flyer.returns) {
                  // on its way back it may strike again
                  flyer.home = true;
                  flyer.left = 0;
                  flyer.hit = new HashSet<>();
               } else {
                  this.end(flyer);
               }
            }
         }
      }

      private void end(Flyer flyer) {
         this.flyers.remove(flyer);
         this.hide(flyer.shown);
      }

      /** How far a hunter may be thrown the way {@link #lane} gave. */
      double free;

      /** Which way to throw somebody: at another hunter, else where the most room is; never out of the room or over an edge. */
      float lane(double blocks) {
         for (ServerPlayer other : hunters(this.mob, blocks + 6.0)) {
            if (other != Holds.of(this.mob) && flat(this.mob, other) > 2.0) {
               Vec3 way = this.to(other.position());
               this.free = blocks;
               return (float)Math.toDegrees(Math.atan2(-way.x, way.z));
            }
         }
         float best = this.mob.getYRot();
         double most = -1.0;
         for (int i = 0; i < 12; i++) {
            float yaw = this.mob.getYRot() + (i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * 30.0F;
            Vec3 way = Vec3.directionFromRotation(0.0F, yaw);
            double free = 0.0;
            for (double d = 1.0; d <= blocks; d += 1.0) {
               Vec3 at = this.mob.position().add(way.scale(d));
               BlockPos feet = BlockPos.containing(at.x, at.y + 1.1, at.z);
               if (!CitadelMoveRooms.allows(this.mob, at.x, at.z) || floor(this.mob, at.x, at.y, at.z) == null || !this.level.getBlockState(feet).getCollisionShape(this.level, feet).isEmpty()) {
                  break;
               }
               free = d;
            }
            if (free > most + 0.5) {
               this.free = Math.max(2.0, free);
               most = free;
               best = yaw;
            }
         }
         return best;
      }
   }
}
