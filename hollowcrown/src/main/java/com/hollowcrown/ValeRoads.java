package com.hollowcrown;

import com.hollowcrown.ValeRules.Fight;
import com.hollowcrown.ValeRules.Foe;
import com.hollowcrown.ValeRules.Kind;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The thirty-two road fights (docs/overhaul/VALLEY-JOURNEY.md, 4.2): eight at fixed places on each road, six kinds, for
 * the whole world. One that is won is back after a day of play, never with a hunter near. Who was in at least half of a
 * road's eight within a day is paid for it. Numbers, places and companies are in {@link ValeRules}; {@link ValeHostiles}
 * calls {@link #second} and keeps what is saved. Looked at once a second, and only the fights somebody is near.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
final class ValeRoads {
   static final String TAG = Vale.TAGS + "road_", BACK = Vale.TAGS + "back";
   /** Roads a hunter has ever cleared, a bit for each: for the quest book. */
   static final String CLEARED = "hc_vale_roads";
   private static final ResourceLocation STANDS = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "vale_stands");
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

   /** One creature of a fight that stands: where it belongs, and in a quarrel on whose side it is. */
   static final class One {
      final Mob mob;
      final Foe foe;
      final Vec3 post;
      final int side;
      boolean fallen;
      int backFor;

      One(Mob mob, Foe foe, int side) {
         this.mob = mob;
         this.foe = foe;
         this.post = mob.position();
         this.side = side;
      }
   }

   /** A fight that stands. */
   static final class Up {
      final Fight fight;
      final List<One> ones = new ArrayList<>();
      final Set<UUID> in = new HashSet<>();
      /** The last of a den is out; a quarrel has turned on the hunters. */
      boolean out, turned;
      /** A patrol's way: which of its points is next, and which way round. */
      int step = 5, way = 1;

      Up(Fight fight) {
         this.fight = fight;
      }

      boolean whole() {
         return this.ones.stream().noneMatch(o -> o.fallen);
      }
   }

   static final Map<Integer, Up> UP = new HashMap<>();
   /** Until when a fight that found no room, or an ambush that has given its warning, holds its peace. */
   private static final Map<Integer, Long> LATER = new HashMap<>(), WARNED = new HashMap<>();
   private static final Vec3[] AT = new Vec3[ValeRules.FIGHTS.size()];

   private ValeRoads() {
   }

   static void forget() {
      UP.clear();
      LATER.clear();
      WARNED.clear();
   }

   // ---- where

   /** A point on a road so far from the centre and so far to its side (to the right as one walks inwards), with the height feet have there. */
   static Vec3 on(int road, double r, double side) {
      double a = Terrain.routeAngle(road, r), b = Terrain.routeAngle(road, r - 2);
      double x = r * Math.cos(a), z = r * Math.sin(a), dx = (r - 2) * Math.cos(b) - x, dz = (r - 2) * Math.sin(b) - z, n = Math.hypot(dx, dz);
      x -= side * dz / n;
      z += side * dx / n;
      return new Vec3(x, Terrain.height((int) Math.floor(x), (int) Math.floor(z)) + 1, z);
   }

   /** So many blocks of road further out than a fight (or further in, below 0), and to its side. The roads wind: a block nearer the centre may be three on foot. */
   static Vec3 along(Fight f, double blocks, double side) {
      double r = f.r(), left = Math.abs(blocks);
      while (left > 0.01) {
         double out = Math.signum(blocks), here = Math.min(left, 2), each = flat(on(f.road(), r, 0), on(f.road(), r + out * 0.5, 0)) * 2;
         r += out * here / Math.max(1, each);
         left -= here;
      }
      return on(f.road(), r, side);
   }

   static double flat(Vec3 a, Vec3 b) {
      return Math.hypot(a.x - b.x, a.z - b.z);
   }

   static Vec3 at(Fight f) {
      return AT[f.id()] != null ? AT[f.id()] : (AT[f.id()] = on(f.road(), f.r(), 0));
   }

   /** How far something is from a fight's own ground: its place, or the nearest point of a patrol's way. */
   static double from(Fight f, Entity e) {
      double best = ValeHostiles.flat(e, at(f).x, at(f).z);
      if (f.kind() == Kind.PATROL) {
         for (int i = 0; i <= 10; i++) {
            Vec3 p = point(f, i);
            best = Math.min(best, ValeHostiles.flat(e, p.x, p.z));
         }
      }
      return best;
   }

   /** A patrol's points, 0 outermost to 10. Near a camp its way begins further in, and goes on further in instead. */
   static Vec3 point(Fight f, int i) {
      return along(f, outermost(f) - i * ValeRules.PATROL / 5.0, 0);
   }

   private static final Map<Integer, Double> OUTERMOST = new HashMap<>();

   private static double outermost(Fight f) {
      return OUTERMOST.computeIfAbsent(f.id(), id -> {
         double r = ValeRules.PATROL;
         for (Vec3 p = along(f, r, 0); r > 0 && ValeHostiles.toCamp(p.x, p.z) < ValeRules.QUIET_CAMP + 6; p = along(f, r, 0)) {
            r -= 2;
         }
         return r;
      });
   }

   static int about(double x, double z) {
      int n = 0;
      for (Up up : UP.values()) {
         for (One o : up.ones) {
            n += o.mob.isAlive() && ValeHostiles.flat(o.mob, x, z) < ValeRules.MOST_REACH ? 1 : 0;
         }
      }
      return n;
   }

   // ---- standing them up

   /** Columns round a point, nearest first. */
   private static final List<int[]> ROUND = new ArrayList<>();

   static {
      for (int dx = -9; dx <= 9; dx++) {
         for (int dz = -9; dz <= 9; dz++) {
            ROUND.add(new int[] {dx, dz});
         }
      }
      ROUND.sort(Comparator.comparingInt(d -> d[0] * d[0] + d[1] * d[1]));
   }

   /** Puts one of a fight on standable ground as near to a point as it fits, facing along `look`; null where there is no room. */
   private static One place(ServerLevel level, Up up, Foe foe, Vec3 want, Vec3 look, int side) {
      if (!(WasteHostiles.create(level, foe.who()) instanceof Mob mob)) {
         return null;
      }
      List<Entity> others = new ArrayList<>(up.ones.stream().map(o -> (Entity) o.mob).toList());
      others.addAll(level.players());
      for (int[] d : ROUND) {
         int x = (int) Math.floor(want.x) + d[0], z = (int) Math.floor(want.z) + d[1], y = ValeHostiles.ground(level, x, z);
         if (y == Integer.MIN_VALUE || !WasteHostiles.fits(level, mob, x + 0.5, z + 0.5, y, others)) {
            continue;
         }
         float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
         mob.moveTo(mob.getX(), mob.getY(), mob.getZ(), yaw, 0);
         mob.setYHeadRot(yaw);
         mob.setYBodyRot(yaw);
         if (!ValeHostiles.enter(level, mob, foe, TAG + up.fight.id(), true)) {
            return null;
         }
         if (foe.archer() && mob instanceof RangedAttackMob) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            mob.setDropChance(EquipmentSlot.MAINHAND, 0);
         }
         One one = new One(mob, foe, side);
         up.ones.add(one);
         return one;
      }
      return null;
   }

   /** Puts a fight in its place; how many of it found one. An ambush only when somebody is in it, a den without its last. */
   static int rouse(ServerLevel level, Fight f) {
      Up up = new Up(f);
      Vec3 at = at(f), out = along(f, 6, 0).subtract(at).multiply(1, 0, 1).normalize();
      List<Foe> bows = f.foes().stream().filter(Foe::archer).toList(), blades = f.foes().stream().filter(foe -> !foe.archer()).toList();
      int road = f.road(), r = f.r(), n = f.foes().size();
      switch (f.kind()) {
         case BLOCK -> {
            for (int i = 0; i < blades.size(); i++) {
               place(level, up, blades.get(i), on(road, r, (i - (blades.size() - 1) / 2.0) * 3.2), out, 0);
            }
            for (int i = 0; i < bows.size(); i++) {
               place(level, up, bows.get(i), along(f, -7, (i - (bows.size() - 1) / 2.0) * 4), out, 0);
            }
         }
         case AMBUSH -> {
            for (int i = 0; i < n; i++) {
               int side = i % 2 == 0 ? 1 : -1;
               double by = (i / 2 - (n / 2 - 1) / 2.0) * 5, off = ValeRules.AMBUSH_SIDE;
               Vec3 from = along(f, by, side * off);
               while (off > 5 && Math.abs(from.y - at.y) > ValeRules.AMBUSH_HIGH) {
                  from = along(f, by, side * --off);
               }
               One one = place(level, up, f.foes().get(i), from, at.subtract(from), 0);
               if (one != null) {
                  ValeHostiles.rustle(level, one.mob);
               }
            }
            up.turned = true;
         }
         case PATROL -> {
            for (int i = 0; i < n; i++) {
               place(level, up, f.foes().get(i), along(f, -(i / 2) * 3, i % 2 == 0 ? 1.2 : -1.2), out, 0);
            }
         }
         case WATCHERS -> {
            List<Vec3> ledges = ledges(level, f);
            for (int i = 0; i < bows.size(); i++) {
               Vec3 ledge = i < ledges.size() ? ledges.get(i) : on(road, r, 9 + 3 * i);
               One one = place(level, up, bows.get(i), ledge, at.subtract(ledge), 0);
               if (one != null) {
                  // it keeps its ledge: whoever wants it must climb, or shoot
                  one.mob.getAttribute(Attributes.MOVEMENT_SPEED).addOrReplacePermanentModifier(new AttributeModifier(STANDS, -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
               }
            }
            for (int i = 0; i < blades.size(); i++) {
               place(level, up, blades.get(i), along(f, (i / 2) * 3, i % 2 == 0 ? 2.5 : -2.5), out, 0);
            }
         }
         case QUARREL -> {
            // the first half against the second (ValeRules names them so)
            int half = n / 2;
            for (int i = 0; i < n; i++) {
               int side = i < half ? 0 : 1, row = i < half ? i : i - half;
               Vec3 from = along(f, side == 0 ? 4 : -4, (row - 1) * 3.0);
               place(level, up, f.foes().get(i), from, at.subtract(from), side);
            }
         }
         case DEN -> {
            for (int i = 0; i < n - 1; i++) {
               place(level, up, f.foes().get(i), along(f, (i - (n - 2) / 2.0) * 3, 4 + i % 2 * 2), out, 0);
            }
         }
      }
      int wanted = f.kind() == Kind.DEN ? n - 1 : n;
      if (up.ones.isEmpty()) {
         LATER.put(f.id(), level.getGameTime() + 400);
      } else {
         UP.put(f.id(), up);
      }
      LOG.info("Road fight {} ({} {}, {}): {} of {} placed at {}", f.id(), ValeRules.ROADS[road], r, f.kind(), up.ones.size(), wanted, BlockPos.containing(at).toShortString());
      return up.ones.size();
   }

   /** The best places for archers beside a fight: high over the road, near it, with a clear shot at it, and apart. */
   private static List<Vec3> ledges(ServerLevel level, Fight f) {
      Vec3 at = at(f);
      List<Vec3> all = new ArrayList<>();
      for (int along = -10; along <= 10; along += 2) {
         for (int side = 7; side <= 22; side++) {
            all.add(along(f, along, side));
            all.add(along(f, along, -side));
         }
      }
      all.sort(Comparator.comparingDouble(p -> -(Math.min(p.y - at.y, 9) - 0.12 * Math.hypot(p.x - at.x, p.z - at.z))));
      List<Vec3> best = new ArrayList<>();
      for (Vec3 p : all.subList(0, Math.min(all.size(), 160))) {
         if (best.stream().noneMatch(q -> q.distanceTo(p) < 4) && ValeHostiles.ground(level, (int) Math.floor(p.x), (int) Math.floor(p.z)) != Integer.MIN_VALUE
               && level.clip(new ClipContext(p.add(0, 1.6, 0), at.add(0, 1.2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == HitResult.Type.MISS) {
            best.add(p);
         }
      }
      return best;
   }

   /** The last of a den comes out: from the side of it no hunter stands on, out of cover if there is any. */
   private static void comesOut(ServerLevel level, Up up, List<ServerPlayer> hunters) {
      up.out = true;
      Fight f = up.fight;
      Vec3 from = null;
      double best = -1e9;
      for (int i = 0; i < 16; i++) {
         Vec3 p = along(f, i / 2 * 3 - 12, i % 2 == 0 ? 12 : -12);
         double near = hunters.stream().mapToDouble(h -> ValeHostiles.flat(h, p.x, p.z)).min().orElse(20);
         double worth = Math.min(near, 14) + (ValeHostiles.hidden(level, p.x, p.y, p.z) ? 8 : 0);
         if (worth > best) {
            best = worth;
            from = p;
         }
      }
      One one = place(level, up, f.foes().getLast(), from, at(f).subtract(from), 0);
      if (one != null) {
         ValeHostiles.rustle(level, one.mob);
         level.playSound(null, one.mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5F, 0.9F);
      }
   }

   /** Birds go up and a branch cracks, on both sides of the road. */
   private static void warn(ServerLevel level, Fight f) {
      for (int side = -1; side <= 1; side += 2) {
         Vec3 p = on(f.road(), f.r(), side * 11);
         level.playSound(null, BlockPos.containing(p), SoundEvents.PARROT_FLY, SoundSource.AMBIENT, 2.4F, 0.8F + 0.1F * side);
         level.playSound(null, BlockPos.containing(p), side < 0 ? SoundEvents.WOOD_BREAK : SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.AMBIENT, 2.2F, 0.6F);
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_LEAVES.defaultBlockState()), p.x, p.y + 4, p.z, 60, 2.5, 1.5, 2.5, 0.1);
         level.sendParticles(ParticleTypes.WHITE_ASH, p.x, p.y + 6, p.z, 40, 2.5, 2, 2.5, 0.05);
      }
   }

   // ---- once a second

   static void second(ServerLevel level, List<ServerPlayer> hunters) {
      if (hunters.isEmpty() && UP.isEmpty()) {
         return;
      }
      long now = level.getGameTime();
      ValeHostiles.State state = ValeHostiles.State.of(level);
      for (Fight f : ValeRules.FIGHTS) {
         Vec3 at = at(f);
         double near = 1e9;
         for (ServerPlayer p : hunters) {
            near = Math.min(near, ValeHostiles.flat(p, at.x, at.z));
         }
         Up up = UP.get(f.id());
         if (up != null) {
            if (near > ValeRules.GONE || lost(up)) {
               send(up);
            } else if (fallen(up)) {
               won(level, up, hunters);
            } else {
               mind(level, up, hunters);
            }
            continue;
         }
         if (state.down[f.id()] != 0) {
            if (now - state.down[f.id()] >= ValeRules.DAY && near > ValeRules.BACK_AWAY) {
               state.down[f.id()] = 0;
               state.setDirty();
            }
            continue;
         }
         if (near > ValeRules.WAKE || level.getDifficulty() == Difficulty.PEACEFUL || LATER.getOrDefault(f.id(), 0L) > now || !level.isPositionEntityTicking(BlockPos.containing(at))) {
            continue;
         }
         if (f.kind() == Kind.AMBUSH) {
            if (near <= ValeRules.SPRING) {
               rouse(level, f);
               WARNED.remove(f.id());
            } else if (near <= ValeRules.WARN && WARNED.getOrDefault(f.id(), 0L) < now) {
               warn(level, f);
               WARNED.put(f.id(), now + 1200);
            }
         } else if (near >= ValeRules.CLOSE && awake(level, f)) {
            rouse(level, f);
         }
      }
      pay(level, hunters, state);
   }

   /** The whole of a fight's ground is awake. */
   private static boolean awake(ServerLevel level, Fight f) {
      Vec3 at = at(f);
      for (int dx = -20; dx <= 20; dx += 20) {
         for (int dz = -20; dz <= 20; dz += 20) {
            if (!level.isPositionEntityTicking(BlockPos.containing(at.x + dx, 64, at.z + dz))) {
               return false;
            }
         }
      }
      return true;
   }

   /** One of them was put away with its chunk: all go, and come back whole. */
   private static boolean lost(Up up) {
      return up.ones.stream().anyMatch(o -> !o.fallen && o.mob.isRemoved() && !o.mob.getRemovalReason().shouldDestroy());
   }

   private static boolean fallen(Up up) {
      for (One o : up.ones) {
         o.fallen |= o.mob.isRemoved() || o.mob.isDeadOrDying();
      }
      return (up.out || up.fight.kind() != Kind.DEN) && up.ones.stream().allMatch(o -> o.fallen);
   }

   static void send(Up up) {
      up.ones.stream().filter(o -> !o.mob.isRemoved()).forEach(o -> o.mob.discard());
      UP.remove(up.fight.id());
   }

   private static ServerPlayer prey(Up up, Mob mob, List<ServerPlayer> hunters, double reach) {
      ServerPlayer best = null;
      double d = reach;
      for (ServerPlayer p : hunters) {
         if (ValeHostiles.fair(p) && Math.abs(p.getY() - mob.getY()) < 24 && ValeHostiles.flat(p, mob.getX(), mob.getZ()) < d && from(up.fight, p) <= ValeRules.GIVE_UP) {
            best = p;
            d = ValeHostiles.flat(p, mob.getX(), mob.getZ());
         }
      }
      return best;
   }

   /** What each of a fight that stands does next. */
   private static void mind(ServerLevel level, Up up, List<ServerPlayer> hunters) {
      Fight f = up.fight;
      if (f.kind() == Kind.DEN && !up.out && !up.whole()) {
         comesOut(level, up, hunters);
      }
      boolean seen = hunters.stream().anyMatch(p -> from(f, p) < ValeRules.QUARREL_SEEN);
      if (f.kind() == Kind.QUARREL && !up.turned) {
         boolean over = up.ones.stream().filter(o -> !o.fallen).map(o -> o.side).distinct().count() < 2;
         boolean near = up.ones.stream().anyMatch(o -> !o.fallen && hunters.stream().anyMatch(p -> ValeHostiles.fair(p) && ValeHostiles.flat(p, o.mob.getX(), o.mob.getZ()) < ValeRules.QUARREL_NEAR));
         if (over || near) {
            turn(up);
         }
      }
      boolean roused = up.turned || up.ones.stream().anyMatch(o -> !o.fallen && o.mob.getTarget() instanceof Player);
      double notice = roused ? ValeRules.GIVE_UP : f.kind() == Kind.BLOCK || f.kind() == Kind.WATCHERS ? 26 : 18;
      List<One> idle = new ArrayList<>();
      for (One o : up.ones) {
         if (o.fallen) {
            continue;
         }
         Mob m = o.mob;
         LivingEntity target = m.getTarget();
         if (m.getTags().contains(BACK)) {
            goesBack(o, hunters);
         } else if (from(f, m) > ValeRules.GIVE_UP || target instanceof Player && (from(f, target) > ValeRules.GIVE_UP || !ValeHostiles.fair((Player) target))) {
            m.setTarget(null);
            m.getNavigation().stop();
            m.addTag(BACK);
            o.backFor = 0;
         } else if (target == null || !target.isAlive()) {
            ServerPlayer prey = f.kind() == Kind.QUARREL && !up.turned ? null : prey(up, m, hunters, notice);
            if (prey != null) {
               m.setTarget(prey);
            } else if (f.kind() == Kind.QUARREL && !up.turned && seen) {
               up.ones.stream().filter(e -> !e.fallen && e.side != o.side).min(Comparator.comparingDouble(e -> e.mob.distanceToSqr(m))).ifPresent(e -> m.setTarget(e.mob));
            } else {
               idle.add(o);
            }
         }
      }
      if (f.kind() == Kind.PATROL) {
         walk(up, idle);
      } else {
         for (One o : idle) {
            if (o.mob.position().distanceTo(o.post) > 2.5 && o.mob.getNavigation().isDone()) {
               o.mob.getNavigation().moveTo(o.post.x, o.post.y, o.post.z, 0.9);
            }
         }
      }
   }

   /** The quarrel is over, or has been disturbed: they turn on the hunters. */
   private static void turn(Up up) {
      up.turned = true;
      for (One o : up.ones) {
         if (!o.fallen && !(o.mob.getTarget() instanceof Player)) {
            o.mob.setTarget(null);
         }
      }
   }

   /** One that has given up walks home, whole again once there; if it cannot get there, it is there once nobody looks. */
   private static void goesBack(One o, List<ServerPlayer> hunters) {
      Mob m = o.mob;
      if (ValeHostiles.flat(m, o.post.x, o.post.z) < 6) {
         m.removeTag(BACK);
         m.setHealth(m.getMaxHealth());
      } else if (++o.backFor > 25 && hunters.stream().allMatch(p -> ValeHostiles.flat(p, m.getX(), m.getZ()) > 24 && ValeHostiles.flat(p, o.post.x, o.post.z) > 24)) {
         m.moveTo(o.post.x, o.post.y, o.post.z);
      } else if (m.getNavigation().isDone()) {
         m.getNavigation().moveTo(o.post.x, o.post.y, o.post.z, 1.15);
      }
   }

   /** Up and down the road, together: on to the next point once the first of them is near this one. */
   private static void walk(Up up, List<One> idle) {
      if (idle.isEmpty()) {
         return;
      }
      Vec3 to = point(up.fight, up.step);
      if (idle.stream().anyMatch(o -> ValeHostiles.flat(o.mob, to.x, to.z) < 4)) {
         if (up.step + up.way < 0 || up.step + up.way > 10) {
            up.way = -up.way;
         }
         up.step += up.way;
      }
      Vec3 next = point(up.fight, up.step);
      for (int i = 0; i < idle.size(); i++) {
         Mob m = idle.get(i).mob;
         if (ValeHostiles.flat(m, next.x, next.z) > 3) {
            Vec3 p = along(up.fight, outermost(up.fight) - up.step * ValeRules.PATROL / 5.0 + up.way * (i / 2) * 2.5, i % 2 == 0 ? 1.2 : -1.2);
            m.getNavigation().moveTo(p.x, p.y, p.z, 0.8);
         }
      }
   }

   // ---- won, and a road cleared

   private static void won(ServerLevel level, Up up, List<ServerPlayer> hunters) {
      Fight f = up.fight;
      UP.remove(f.id());
      for (ServerPlayer p : hunters) {
         if (from(f, p) <= ValeRules.WITNESS) {
            up.in.add(p.getUUID());
         }
      }
      won(level, f, up.in);
      int road = f.road(), n = 0;
      ValeHostiles.State state = ValeHostiles.State.of(level);
      for (int i = road * 8; i < road * 8 + 8; i++) {
         n += counts(state, i, level.getGameTime()) ? 1 : 0;
      }
      if (n > 0) { // 0: it was the last of the eight, and the road has paid
         for (ServerPlayer p : hunters) {
            if (up.in.contains(p.getUUID())) {
               p.displayClientMessage(Component.translatable("road.hollow_crown.won", name(road), n), true);
            }
         }
      }
   }

   static Component name(int road) {
      return Component.translatable("road.hollow_crown." + ValeRules.ROADS[road]);
   }

   /** Whether a fight counts towards its road being cleared: won within the day, and after the road last paid. */
   private static boolean counts(ValeHostiles.State state, int id, long now) {
      return state.won[id] != 0 && now - state.won[id] < ValeRules.DAY && state.won[id] > state.paid[id / 8];
   }

   /** Notes a fight won by these hunters; with the last of a road's eight within the day, who was in enough of them is owed for it. */
   static void won(ServerLevel level, Fight f, Set<UUID> by) {
      ValeHostiles.State state = ValeHostiles.State.of(level);
      long now = level.getGameTime();
      state.down[f.id()] = state.won[f.id()] = now;
      state.by.set(f.id(), new HashSet<>(by));
      state.setDirty();
      int first = f.road() * 8;
      Map<UUID, Integer> times = new HashMap<>();
      for (int i = first; i < first + 8; i++) {
         if (!counts(state, i, now)) {
            return;
         }
         state.by.get(i).forEach(id -> times.merge(id, 1, Integer::sum));
      }
      if (state.paid[f.road()] != 0 && now - state.paid[f.road()] < ValeRules.DAY) {
         return;
      }
      state.paid[f.road()] = now;
      times.forEach((id, n) -> {
         if (n >= ValeRules.ENOUGH) {
            state.owed.merge(id, 1 << f.road(), (a, b) -> a | b);
         }
      });
   }

   /** Pays whoever is owed and here. */
   private static void pay(ServerLevel level, List<ServerPlayer> hunters, ValeHostiles.State state) {
      if (state.owed.isEmpty()) {
         return;
      }
      for (ServerPlayer p : level.players()) {
         Integer roads = p.isAlive() ? state.owed.remove(p.getUUID()) : null;
         if (roads == null) {
            continue;
         }
         state.setDirty();
         CompoundTag saved = CitadelHostiles.saved(p);
         saved.putInt(CLEARED, saved.getInt(CLEARED) | roads);
         for (int road = 0; road < ValeRules.ROADS.length; road++) {
            if ((roads >> road & 1) != 0) {
               if (Vale.roadCleared != null) {
                  Vale.roadCleared.accept(p, road);
               } else {
                  p.displayClientMessage(Component.translatable("road.hollow_crown.cleared", name(road)), false);
               }
            }
         }
      }
   }

   // ---- what happens to them

   private static Up of(Entity e) {
      if (e != null && !UP.isEmpty() && !e.getTags().isEmpty()) {
         for (String tag : e.getTags()) {
            if (tag.startsWith(TAG)) {
               return UP.get(Integer.parseInt(tag.substring(TAG.length())));
            }
         }
      }
      return null;
   }

   private static int side(Up up, Entity e) {
      return up.ones.stream().filter(o -> o.mob == e).mapToInt(o -> o.side).findFirst().orElse(0);
   }

   /** Nobody of a fight goes after a hunter on its way home, nor out of its quarrel before that has turned. */
   @SubscribeEvent
   static void onTarget(LivingChangeTargetEvent event) {
      if (event.getNewAboutToBeSetTarget() == null) {
         return;
      }
      Up up = of(event.getEntity());
      if (up != null && (event.getEntity().getTags().contains(BACK) || event.getNewAboutToBeSetTarget() instanceof Player && up.fight.kind() == Kind.QUARREL && !up.turned || of(event.getNewAboutToBeSetTarget()) == up && (up.turned || side(up, event.getEntity()) == side(up, event.getNewAboutToBeSetTarget())))) {
         event.setCanceled(true);
      }
   }

   /** Who strikes or is struck is in the fight. A stray arrow of their own does them nothing. */
   @SubscribeEvent
   static void onHurt(LivingIncomingDamageEvent event) {
      if (UP.isEmpty() || event.getSource().getEntity() == null) {
         return;
      }
      Up struck = of(event.getEntity()), by = of(event.getSource().getEntity());
      if (struck != null && struck == by && (struck.turned || side(struck, event.getEntity()) == side(struck, event.getSource().getEntity()))) {
         event.setCanceled(true);
      } else if (struck != null && struck == by) {
         event.setAmount(event.getEntity().getMaxHealth() * ValeRules.QUARREL_BLOW);
      } else if (struck != null && event.getSource().getEntity() instanceof Player p) {
         struck.in.add(p.getUUID());
         if (struck.fight.kind() == Kind.QUARREL && !struck.turned) {
            turn(struck);
         }
      } else if (by != null && event.getEntity() instanceof Player p) {
         by.in.add(p.getUUID());
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   static void onDeath(LivingDeathEvent event) {
      Up up = of(event.getEntity());
      if (up != null) {
         up.ones.stream().filter(o -> o.mob == event.getEntity()).forEach(o -> o.fallen = true);
      }
   }
}
