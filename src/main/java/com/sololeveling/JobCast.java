package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Casters (docs/MOB-OVERHAUL.md, section 6; docs/jobs/cast.md): behind the others, marked areas in their family's colour and wound,
 * a heal or a short shield for an ally that a hit on the caster stops, and a blink away from whoever reaches them.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
final class JobCast implements MobJobs.Job {
   /** From the first sight of a mark to its blow. */
   private static final int WARN = 22;
   private static final int CHANT = 34, TELL = 14;
   /** What of a blow lands on a shielded ally, how long the shield lasts, and the share of the ally's health it can stop. */
   private static final float WARD_LANDS = 0.5F, WARD_BEARS = 0.1F, HEAL = 0.12F;
   private static final int WARD_TICKS = 100;

   /** When each kind of move may come again, and the last pattern. */
   private static final class Mind {
      long blink, help, area;
      int last = -1;
   }

   private static final class Ward {
      Mob by;
      long until;
      float left;
      int colour;
   }

   private static final Map<Mob, Mind> MINDS = new WeakHashMap<>();
   /** Who is helping whom right now. */
   private static final Map<Mob, Help> HELPING = new WeakHashMap<>();
   private static final Map<Mob, Ward> WARDS = new HashMap<>();
   /** The ally whose shield cut the blow on its way. */
   private static Mob cutFor;

   private static Mind mind(Mob mob) {
      return MINDS.computeIfAbsent(mob, m -> new Mind());
   }

   /** Whether an ally's shield is on it. */
   static boolean warded(Mob mob) {
      return WARDS.containsKey(mob);
   }

   // ---------------------------------------------------------------- colours

   /** Its family's wound. People and witches have no family: theirs goes by what they are. */
   private static Wounds.Kind wound(Mob mob) {
      if (Families.of(mob) != null) {
         return Wounds.of(mob);
      }
      String name = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
      return switch (name) {
         case "firecaller" -> Wounds.Kind.BURN;
         case "iceologer" -> Wounds.Kind.FROST;
         case "witch", "alchemist", "licowitch", "shaman" -> Wounds.Kind.VENOM;
         case "necromancer", "acolyte", "wither_witch" -> Wounds.Kind.ROT;
         case "illusioner", "archivist", "sorcerer", "evoker" -> Wounds.Kind.UNMOORED;
         default -> Wounds.of(mob);
      };
   }

   private static ParticleOptions spark(Wounds.Kind kind) {
      return switch (kind) {
         case BLEED, DENT -> ParticleTypes.CRIT;
         case ROT -> ParticleTypes.SOUL;
         case VENOM -> ParticleTypes.ITEM_SLIME;
         case BURN -> ParticleTypes.FLAME;
         case FROST -> ParticleTypes.SNOWFLAKE;
         case UNMOORED -> ParticleTypes.REVERSE_PORTAL;
      };
   }

   private static SoundEvent blow(Wounds.Kind kind) {
      return switch (kind) {
         case BLEED -> SoundEvents.EVOKER_FANGS_ATTACK;
         case ROT -> SoundEvents.WITHER_SHOOT;
         case VENOM -> SoundEvents.SLIME_BLOCK_BREAK;
         case BURN -> SoundEvents.FIRECHARGE_USE;
         case FROST -> SoundEvents.GLASS_BREAK;
         case UNMOORED -> SoundEvents.ILLUSIONER_MIRROR_MOVE;
         case DENT -> SoundEvents.ANVIL_LAND;
      };
   }

   private static void sound(ServerLevel level, Vec3 at, SoundEvent what, float loud, float pitch) {
      level.playSound(null, at.x, at.y, at.z, what, SoundSource.HOSTILE, loud, pitch);
   }

   private static void line(ServerLevel level, Vec3 from, Vec3 to, int colour, float size) {
      Vec3 way = to.subtract(from);
      int steps = Mth.clamp((int)(way.length() * 2.5), 1, 60);
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size);
      for (int i = 0; i <= steps; i++) {
         Vec3 at = from.add(way.scale((double)i / steps));
         level.sendParticles(dust, at.x, at.y, at.z, 1, 0.03, 0.03, 0.03, 0.0);
      }
   }

   private static Vec3 middle(Entity entity) {
      return entity.position().add(0.0, entity.getBbHeight() * 0.6, 0.0);
   }

   // ---------------------------------------------------------------- places

   private static boolean clear(ServerLevel level, Vec3 from, Vec3 to, Entity who) {
      return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, who)).getType() == HitResult.Type.MISS;
   }

   private static Vec3 flat(Vec3 v) {
      Vec3 f = new Vec3(v.x, 0.0, v.z);
      return f.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : f.normalize();
   }

   private static Vec3 turned(Vec3 v, double degrees) {
      return v.yRot((float)Math.toRadians(degrees));
   }

   /** The floor at this place for a mark, seen from there; null in a wall, over a drop or behind a corner. */
   private static Vec3 floor(ServerLevel level, Vec3 eye, double x, double y, double z, Entity who) {
      for (int d = 1; d >= -5; d--) {
         BlockPos pos = BlockPos.containing(x, y + d + 0.01, z);
         if (!level.isLoaded(pos)) {
            return null;
         }
         double h = level.getBlockFloorHeight(pos);
         if (Double.isInfinite(h)) {
            continue;
         }
         Vec3 at = new Vec3(x, pos.getY() + h, z);
         return at.y <= y + 1.3 && level.noCollision(new AABB(x - 0.2, at.y + 0.05, z - 0.2, x + 0.2, at.y + 1.0, z + 0.2)) && clear(level, eye, at.add(0.0, 0.9, 0.0), who) ? at : null;
      }
      return null;
   }

   /** A place this creature fits at and can see from where it is, on firm ground if it walks and in water if it swims. Null if there is none. */
   private static Vec3 stand(Mob mob, ServerLevel level, double x, double z) {
      boolean swims = mob.isInWater(), floats = swims || mob.isNoGravity();
      for (int d : new int[] {0, -1, 1, -2, 2, -3}) {
         BlockPos pos = BlockPos.containing(x, mob.getY() + d + 0.01, z);
         if (!level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
            return null;
         }
         double y = mob.getY() + d;
         if (!floats) {
            double h = level.getBlockFloorHeight(pos);
            if (Double.isInfinite(h)) {
               continue;
            }
            y = pos.getY() + h;
         }
         Vec3 at = new Vec3(x, y, z);
         if (level.getFluidState(BlockPos.containing(at)).is(FluidTags.WATER) != swims || level.getFluidState(BlockPos.containing(at)).is(FluidTags.LAVA)
            || !floats && mob.getPathfindingMalus(WalkNodeEvaluator.getPathTypeStatic(mob, BlockPos.containing(x, y + 0.01, z))) < 0.0F
            || !level.noCollision(mob, mob.getBoundingBox().move(at.subtract(mob.position())).deflate(0.01)) || !floats && !firm(mob, level, at)) {
            continue;
         }
         // both its feet's way and its eyes' way are free: not through a wall, a window or a floor
         if (clear(level, mob.getEyePosition(), at.add(0.0, mob.getEyeHeight(), 0.0), mob) && clear(level, mob.position().add(0.0, 0.6, 0.0), at.add(0.0, 0.6, 0.0), mob)) {
            return at;
         }
      }
      return null;
   }

   /** Ground under all four corners. */
   private static boolean firm(Mob mob, ServerLevel level, Vec3 at) {
      double half = mob.getBbWidth() * 0.4;
      for (int i = 0; i < 4; i++) {
         double x = at.x + (i < 2 ? half : -half), z = at.z + (i % 2 == 0 ? half : -half);
         if (level.noCollision(new AABB(x - 0.05, at.y - 1.1, z - 0.05, x + 0.05, at.y - 0.01, z + 0.05))) {
            return false;
         }
      }
      return true;
   }

   private static ServerPlayer nearest(Mob mob, ServerLevel level) {
      ServerPlayer best = null;
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (Fight.fair(player) && (best == null || player.distanceToSqr(mob) < best.distanceToSqr(mob))) {
            best = player;
         }
      }
      return best;
   }

   private static List<Mob> allies(Mob mob, ServerLevel level, double reach) {
      return level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(reach, 6.0, reach), other -> other != mob && other.isAlive() && other.getTarget() instanceof ServerPlayer);
   }

   private static boolean spelling(Mob mob) {
      return mob instanceof SpellcasterIllager one && one.isCastingSpell();
   }

   private static boolean walks(Mob mob) {
      return mob.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.01 && !mob.isPassenger() && !mob.isVehicle() && !mob.isLeashed();
   }

   // ---------------------------------------------------------------- walking

   /** Behind the others as seen from the hunter. Alone it only gives ground now and then. */
   @Override
   public void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      if (spelling(mob) || !walks(mob)) {
         return;
      }
      Vec3 middle = Vec3.ZERO;
      int count = 0;
      for (Mob ally : allies(mob, level, 16.0)) {
         if (MobJobs.of(ally) != MobJobs.Kind.CAST) {
            middle = middle.add(ally.position());
            count++;
         }
      }
      double far = mob.distanceTo(target);
      if (count == 0 && (far > 6.0 || mob.getRandom().nextBoolean())) {
         return;
      }
      Vec3 way = flat((count == 0 ? mob.position() : middle.scale(1.0 / count)).subtract(target.position()));
      double keep = count == 0 ? 9.0 : Mth.clamp(middle.scale(1.0 / count).subtract(target.position()).horizontalDistance() + 5.0, 9.0, 14.0);
      for (int turn : new int[] {0, 35, -35, 70, -70}) {
         Vec3 to = target.position().add(turned(way, turn).scale(keep));
         if (mob.position().subtract(to).horizontalDistance() < 3.0) {
            return;
         }
         Vec3 at = stand(mob, level, to.x, to.z);
         if (at != null) {
            mob.getNavigation().moveTo(at.x, at.y, at.z, 1.1);
            return;
         }
      }
   }

   // ---------------------------------------------------------------- choosing

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      if (mob.isInvulnerable() || spelling(mob)) {
         return null;
      }
      Mind mind = mind(mob);
      long now = level.getGameTime();
      ServerPlayer close = nearest(mob, level);
      if (now >= mind.blink && close != null && close.distanceTo(mob) < 3.6 + mob.getBbWidth() * 0.5 && mob.hasLineOfSight(close)) {
         mind.blink = now + 200L + mob.getRandom().nextInt(60);
         Vec3 to = away(mob, level, close);
         return to != null ? new Blink(mob, level, close, to) : new Areas(mob, close, level, Areas.ROUND);
      }
      if (now >= mind.help) {
         Help help = help(mob, target, level);
         if (help != null) {
            mind.help = now + 260L + mob.getRandom().nextInt(80);
            return help;
         }
      }
      double far = mob.distanceTo(target);
      if (now >= mind.area && far > 2.5 && far < 20.0 && mob.hasLineOfSight(target)) {
         mind.area = now + 150L + mob.getRandom().nextInt(60);
         int pattern = mob.getRandom().nextInt(3);
         if (pattern == mind.last) {
            pattern = (pattern + 1) % 3;
         }
         mind.last = pattern;
         return new Areas(mob, target, level, pattern);
      }
      return null;
   }

   /** Short: each kind of move has its own time to wait, and a blink must be ready when somebody comes. */
   @Override
   public int rest(Mob mob) {
      return 40;
   }

   // ---------------------------------------------------------------- areas

   private static final class Mark {
      final Vec3 at;
      final double radius;
      final float power;
      /** The age it shows from; it lands {@link #WARN} later. */
      final int from;

      Mark(Vec3 at, double radius, float power, int from) {
         this.at = at;
         this.radius = radius;
         this.power = power;
         this.from = from;
      }
   }

   /** Marks on the floor. They go out if the caster is staggered or dies. */
   private static class Areas implements MobJobs.Act {
      /** Under the hunters, again and again; a row that runs at one; a ring round one, then its middle; round the caster itself. */
      static final int FALL = 0, ROW = 1, RING = 2, ROUND = 3;
      final Mob mob;
      final ServerPlayer target;
      final ServerLevel level;
      final Wounds.Kind kind;
      final int pattern;
      final double radius;
      final List<Mark> marks = new ArrayList<>();
      /** When each hunter was last hit: marks side by side are one blow. */
      final Map<UUID, Integer> hit = new HashMap<>();

      Areas(Mob mob, ServerPlayer target, ServerLevel level, int pattern) {
         this.mob = mob;
         this.target = target;
         this.level = level;
         this.pattern = pattern;
         this.kind = wound(mob);
         this.radius = 1.9 + Math.min(mob.getBbWidth(), 3.0F) * 0.35;
      }

      private void put(Vec3 at, double radius, float power, int from) {
         if (at != null) {
            this.marks.add(new Mark(at, radius, power, from));
         }
      }

      private Vec3 under(ServerPlayer player) {
         return this.spot(player.getEyePosition(), player.getX(), player.getZ(), player, player);
      }

      /** The floor at that place at this hunter's height; in water the place itself, for the floor may be far below. */
      private Vec3 spot(Vec3 eye, double x, double z, ServerPlayer near, Entity who) {
         if (near.isInWater()) {
            Vec3 at = new Vec3(x, near.getY(), z);
            return clear(this.level, eye, at.add(0.0, 0.9, 0.0), who) ? at : null;
         }
         return floor(this.level, eye, x, near.getY(), z, who);
      }

      private void fall(int age) {
         int count = 0;
         for (ServerPlayer player : java.util.List.copyOf(this.level.players())) {
            if (count < 4 && Fight.fair(player) && player.distanceToSqr(this.mob) < 20.0 * 20.0 && this.mob.hasLineOfSight(player)) {
               this.put(this.under(player), this.radius, 0.9F, age);
               count++;
            }
         }
      }

      private void open() {
         Vec3 eye = this.mob.getEyePosition();
         if (this.pattern == ROW) {
            Vec3 way = flat(this.target.position().subtract(this.mob.position()));
            double step = this.radius * 1.5, far = Math.min(this.mob.position().subtract(this.target.position()).horizontalDistance() + 3.0, 21.0);
            int i = 0;
            for (double d = this.mob.getBbWidth() * 0.5 + this.radius; d <= far; d += step) {
               Vec3 at = this.spot(eye, this.mob.getX() + way.x * d, this.mob.getZ() + way.z * d, this.target, this.mob);
               this.put(at, this.radius, 0.9F, 3 * i++);
            }
         } else if (this.pattern == RING) {
            double wide = this.radius * 0.75, out = wide * 2.3;
            for (int i = 0; i < 6; i++) {
               Vec3 to = turned(new Vec3(out, 0.0, 0.0), 60.0 * i);
               this.put(this.spot(this.target.getEyePosition(), this.target.getX() + to.x, this.target.getZ() + to.z, this.target, this.target), wide, 0.8F, 0);
            }
            this.put(this.under(this.target), this.radius, 1.0F, 16);
         } else if (this.pattern == ROUND) {
            Vec3 at = floor(this.level, eye, this.mob.getX(), this.mob.getY(), this.mob.getZ(), this.mob);
            this.put(at == null ? this.mob.position() : at, this.mob.getBbWidth() * 0.5 + 2.6, 0.9F, 0);
         }
      }

      @Override
      public boolean tick(int age) {
         if (age == 0) {
            this.mob.swing(InteractionHand.MAIN_HAND, true);
            sound(this.level, this.mob.position(), SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, this.mob.getBbWidth() > 1.3F ? 0.8F : 1.15F);
            this.level.sendParticles(Fx.of(Fx.RUNE, this.kind.colour), this.mob.getX(), this.mob.getY() + 0.06, this.mob.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            this.open();
         }
         if (this.pattern == FALL && age <= 32 && age % 16 == 0) {
            this.fall(age);
         }
         if (age < WARN) {
            this.mob.getNavigation().stop();
            this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
            if (age % 4 == 0) {
               Fx.glyphs(this.level, this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() * 0.7, this.mob.getZ(), 3, this.mob.getBbWidth() * 0.6, 0.02, this.kind.colour);
            }
         }
         return this.run(age) || this.pattern == FALL && age < 32;
      }

      /** Draws the marks and lands those whose time has come. False once none is left. */
      boolean run(int age) {
         for (Iterator<Mark> it = this.marks.iterator(); it.hasNext();) {
            Mark mark = it.next();
            int since = age - mark.from;
            if (since < 0) {
               continue;
            }
            if (since < WARN) {
               if (since % 3 == 0) {
                  DeepBoss.circle(this.level, mark.at.x, mark.at.y + 0.15, mark.at.z, mark.radius, this.kind.colour, (int)(mark.radius * 7.0) + 4);
                  // a second ring closes in: when it reaches the middle, it lands
                  DeepBoss.circle(this.level, mark.at.x, mark.at.y + 0.12, mark.at.z, mark.radius * (1.0 - (double)since / WARN), this.kind.colour, 8);
               }
               if (since == 0) {
                  sound(this.level, mark.at, SoundEvents.AMETHYST_BLOCK_CHIME, 1.3F, 0.6F);
               }
               continue;
            }
            it.remove();
            this.land(mark, age);
         }
         return !this.marks.isEmpty();
      }

      private void land(Mark mark, int age) {
         Vec3 at = mark.at;
         Fx.ring(this.level, at.x, at.y + 0.2, at.z, this.kind.colour);
         Fx.shards(this.level, at.x, at.y + 0.5, at.z, 8 + (int)(mark.radius * 4.0), mark.radius * 0.4, 0.35, this.kind.colour);
         this.level.sendParticles(spark(this.kind), at.x, at.y + 0.4, at.z, 12 + (int)(mark.radius * 6.0), mark.radius * 0.45, 0.4, mark.radius * 0.45, 0.08);
         sound(this.level, at, blow(this.kind), 1.2F, this.kind == Wounds.Kind.DENT ? 0.6F : 0.8F);
         for (ServerPlayer player : java.util.List.copyOf(this.level.players())) {
            // the shares of Fight.burst, but not through walls, and with the wound
            double d = Math.hypot(player.getX() - at.x, player.getZ() - at.z);
            if (!Fight.fair(player) || d > mark.radius + Fight.SPLASH || player.getY() < at.y - 1.5 || player.getY() > at.y + 3.5 || age - this.hit.getOrDefault(player.getUUID(), -100) < 9
               || !clear(this.level, at.add(0.0, 0.9, 0.0), player.getEyePosition(), player)) {
               continue;
            }
            boolean inside = d <= mark.radius + 0.3;
            float share = d <= mark.radius * 0.5 ? 1.0F : inside ? Fight.EDGE_SHARE : Fight.SPLASH_SHARE;
            if (Fight.hurt(player, Fight.area(this.mob), MobJobs.power(this.mob, mark.power * share))) {
               if (inside) {
                  // the splash of one mark does not save from the next
                  this.hit.put(player.getUUID(), age);
                  Wounds.add(player, this.kind, this.mob, 1);
               }
               Fight.throwBack(player, at.x, at.z, Fight.blocks(this.mob) * (share == 1.0F ? 1.0 : inside ? 0.7 : 0.35), 0.3 + 0.15 * share);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the blink

   /** Where to: away from this hunter, five to eight blocks, no nearer to anybody else. Null if it cannot or there is no room. */
   private static Vec3 away(Mob mob, ServerLevel level, ServerPlayer from) {
      if (mob.getBbWidth() > 2.5F || !walks(mob)) {
         return null;
      }
      Vec3 way = flat(mob.position().subtract(from.position()));
      for (double far : new double[] {8.0, 6.5, 5.0}) {
         for (int turn : new int[] {0, 35, -35, 70, -70, 105, -105}) {
            Vec3 to = mob.position().add(turned(way, turn).scale(far));
            Vec3 at = stand(mob, level, to.x, to.z);
            if (at != null && lonely(level, at)) {
               return at;
            }
         }
      }
      return null;
   }

   private static boolean lonely(ServerLevel level, Vec3 at) {
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (Fight.fair(player) && player.position().distanceToSqr(at) < 4.5 * 4.5) {
            return false;
         }
      }
      return true;
   }

   /** Gone, and a mark where it stood. */
   private static final class Blink extends Areas {
      private Vec3 to;

      Blink(Mob mob, ServerLevel level, ServerPlayer from, Vec3 to) {
         super(mob, from, level, ROUND);
         this.to = to;
      }

      @Override
      public boolean tick(int age) {
         if (age < TELL) {
            this.mob.getNavigation().stop();
            if (age == 0) {
               sound(this.level, this.mob.position(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.4F, 1.2F);
            }
            if (age % 2 == 0) {
               double tall = this.mob.getBbHeight() * age / TELL;
               DeepBoss.circle(this.level, this.mob.getX(), this.mob.getY() + 0.1 + tall, this.mob.getZ(), this.mob.getBbWidth() * 0.5 + 0.4, this.kind.colour, 10);
               // where it is going shows too
               Fx.motes(this.level, this.to.x, this.to.y + 0.6, this.to.z, 3, 0.25, 0.02, this.kind.colour);
            }
            return true;
         }
         if (age == TELL) {
            Vec3 old = this.mob.position();
            // it may have been pushed, or somebody stands there now
            Vec3 now = stand(this.mob, this.level, this.to.x, this.to.z);
            if (now == null || !lonely(this.level, now)) {
               now = Fight.fair(this.target) ? away(this.mob, this.level, this.target) : null;
            }
            if (now == null || !walks(this.mob)) {
               return false;
            }
            Vec3 from = middle(this.mob);
            Vec3 mark = floor(this.level, this.mob.getEyePosition(), old.x, old.y, old.z, this.mob);
            this.mob.setDeltaMovement(Vec3.ZERO);
            this.mob.teleportTo(now.x, now.y, now.z);
            this.mob.fallDistance = 0.0F;
            line(this.level, from, middle(this.mob), this.kind.colour, 0.9F);
            Fx.ring(this.level, now.x, now.y + 0.2, now.z, this.kind.colour);
            Fx.shards(this.level, old.x, old.y + 1.0, old.z, 14, 0.3, 0.3, this.kind.colour);
            sound(this.level, old, SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.3F);
            sound(this.level, now, SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.3F);
            if (mark != null) {
               this.marks.add(new Mark(mark, this.radius, 0.7F, age));
            }
         }
         return this.run(age);
      }
   }

   // ---------------------------------------------------------------- help

   private static boolean being(Mob ally) {
      // one that left the world in the middle of a chant is not helping anybody
      HELPING.values().removeIf(help -> help.mob.isRemoved());
      return HELPING.values().stream().anyMatch(help -> help.ally == ally);
   }

   private static Help help(Mob mob, ServerPlayer target, ServerLevel level) {
      Mob worst = null, front = null;
      for (Mob ally : allies(mob, level, 12.0)) {
         // bosses and the descent's own need no nurse
         if (ally instanceof DeepBoss || Events.category(ally) == Events.Category.BOSS || being(ally) || !mob.hasLineOfSight(ally)) {
            continue;
         }
         float share = ally.getHealth() / ally.getMaxHealth();
         if (share < 0.7F && (worst == null || share < worst.getHealth() / worst.getMaxHealth())) {
            worst = ally;
         }
         MobJobs.Kind kind = MobJobs.of(ally);
         // no shield on top of a guard's own
         if (kind != MobJobs.Kind.GUARD && kind != MobJobs.Kind.CAST && !ally.isBlocking() && !warded(ally) && (front == null || ally.distanceToSqr(target) < front.distanceToSqr(target))) {
            front = ally;
         }
      }
      return worst != null ? new Help(mob, worst, level, true) : front != null ? new Help(mob, front, level, false) : null;
   }

   /** A chant for an ally. A hunter's hit on the caster ends it. */
   private static final class Help implements MobJobs.Act {
      final Mob mob, ally;
      final ServerLevel level;
      final boolean heal;
      final int colour;
      boolean broken;

      Help(Mob mob, Mob ally, ServerLevel level, boolean heal) {
         this.mob = mob;
         this.ally = ally;
         this.level = level;
         this.heal = heal;
         this.colour = heal ? 0x7CFF9A : wound(mob).colour;
      }

      @Override
      public boolean tick(int age) {
         if (this.broken) {
            Vec3 at = middle(this.mob);
            this.level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 10, 0.3, 0.3, 0.3, 0.02);
            Fx.shards(this.level, at.x, at.y, at.z, 14, 0.3, 0.35, this.colour);
            sound(this.level, at, SoundEvents.FIRE_EXTINGUISH, 1.2F, 1.1F);
            sound(this.level, at, SoundEvents.AMETHYST_BLOCK_BREAK, 1.4F, 0.7F);
            return false;
         }
         if (!this.ally.isAlive() || this.ally.isRemoved() || this.ally.level() != this.level || this.ally.distanceToSqr(this.mob) > 16.0 * 16.0 || !this.mob.hasLineOfSight(this.ally)) {
            return false;
         }
         if (age == 0) {
            HELPING.put(this.mob, this);
            this.mob.swing(InteractionHand.MAIN_HAND, true);
            sound(this.level, this.mob.position(), this.heal ? SoundEvents.EVOKER_PREPARE_WOLOLO : SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 1.2F);
            this.level.sendParticles(Fx.of(Fx.RUNE, this.colour), this.mob.getX(), this.mob.getY() + 0.06, this.mob.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
         }
         this.mob.getNavigation().stop();
         this.mob.getLookControl().setLookAt(this.ally, 30.0F, 30.0F);
         if (age < CHANT) {
            if (age % 4 == 0) {
               // the thread between them grows until it reaches the ally
               Vec3 from = middle(this.mob), way = middle(this.ally).subtract(from);
               line(this.level, from, from.add(way.scale((age + 4.0) / CHANT)), this.colour, 0.9F);
               Fx.glyphs(this.level, this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() + 0.2, this.mob.getZ(), 2, 0.3, 0.02, this.colour);
               DeepBoss.circle(this.level, this.ally.getX(), this.ally.getY() + 0.15, this.ally.getZ(), this.ally.getBbWidth() * 0.5 + 0.6, this.colour, 12);
            }
            if (age % 10 == 5) {
               sound(this.level, this.mob.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 0.8F + age * 0.02F);
            }
            return true;
         }
         Vec3 at = middle(this.ally);
         Fx.ring(this.level, at.x, this.ally.getY() + 0.2, at.z, this.colour);
         Fx.motes(this.level, at.x, at.y, at.z, 16, this.ally.getBbWidth() * 0.5, 0.05, this.colour);
         if (this.heal) {
            this.ally.heal(this.ally.getMaxHealth() * HEAL);
            sound(this.level, at, SoundEvents.BEACON_POWER_SELECT, 1.0F, 1.5F);
         } else if (!JobGuard.guarding(this.ally) && !warded(this.ally)) {
            Ward ward = new Ward();
            ward.by = this.mob;
            ward.until = this.level.getGameTime() + WARD_TICKS;
            ward.left = this.ally.getMaxHealth() * WARD_BEARS;
            ward.colour = this.colour;
            WARDS.put(this.ally, ward);
            sound(this.level, at, SoundEvents.BEACON_ACTIVATE, 1.0F, 1.6F);
         }
         return false;
      }

      @Override
      public void stop() {
         HELPING.remove(this.mob, this);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onIncoming(LivingIncomingDamageEvent event) {
      if (WARDS.isEmpty() || !(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel)) {
         return;
      }
      cutFor = null;
      if (event.getSource().getEntity() instanceof ServerPlayer && warded(mob) && !JobGuard.guarding(mob) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
         && !mob.isDamageSourceBlocked(event.getSource())) {
         event.setAmount(event.getAmount() * WARD_LANDS);
         cutFor = mob;
      }
   }

   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (!(event.getEntity() instanceof Mob mob) || !(event.getSource().getEntity() instanceof ServerPlayer) || !(mob.level() instanceof ServerLevel level) || event.getNewDamage() <= 0.0F) {
         return;
      }
      Help help = HELPING.get(mob);
      if (help != null) {
         help.broken = true;
      }
      if (cutFor == mob) {
         cutFor = null;
         Ward ward = WARDS.get(mob);
         if (ward != null) {
            ward.left -= event.getNewDamage() * (1.0F - WARD_LANDS) / WARD_LANDS;
            Vec3 at = middle(mob);
            Fx.shards(level, at.x, at.y, at.z, 8, mob.getBbWidth() * 0.5, 0.25, ward.colour);
            sound(level, at, SoundEvents.AMETHYST_BLOCK_BREAK, 1.0F, 1.3F);
         }
      }
   }

   /** Shields run out, and end with whoever made them. */
   @SubscribeEvent
   public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
      if (WARDS.isEmpty()) {
         return;
      }
      for (Iterator<Map.Entry<Mob, Ward>> it = WARDS.entrySet().iterator(); it.hasNext();) {
         Map.Entry<Mob, Ward> one = it.next();
         Mob mob = one.getKey();
         Ward ward = one.getValue();
         if (!mob.isAlive() || mob.isRemoved() || !(mob.level() instanceof ServerLevel level)) {
            it.remove();
            continue;
         }
         long left = ward.until - level.getGameTime();
         if (left <= 0L || ward.left <= 0.0F || !ward.by.isAlive() || ward.by.isRemoved() || ward.by.level() != level || Combat.staggered(ward.by)) {
            it.remove();
            Vec3 at = middle(mob);
            Fx.shards(level, at.x, at.y, at.z, 18, mob.getBbWidth() * 0.5, 0.35, ward.colour);
            sound(level, at, SoundEvents.GLASS_BREAK, 1.0F, 1.4F);
         } else if (left % 5 == 0L) {
            // three rings about it, one at the feet, one at the waist, one at the head
            for (int i = 0; i < 3; i++) {
               DeepBoss.circle(level, mob.getX(), mob.getY() + 0.15 + mob.getBbHeight() * 0.45 * i, mob.getZ(), mob.getBbWidth() * (i == 1 ? 0.75 : 0.6) + 0.3, ward.colour, 8 + (int)(mob.getBbWidth() * 3.0F));
            }
         }
      }
   }

   @SubscribeEvent
   public static void onServerStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
      WARDS.clear();
      HELPING.clear();
      MINDS.clear();
      cutFor = null;
   }
}
