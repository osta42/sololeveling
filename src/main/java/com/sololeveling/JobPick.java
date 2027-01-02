package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Throwers: pick something up and throw it (docs/MOB-OVERHAUL.md, section 6; docs/jobs/pick.md). */
final class JobPick implements MobJobs.Job {
   private static final double FAR = 7.0, MOST = 28.0;
   private static final int DANGER = 0xFF9030;

   /** What it throws: {@code what} null is the ground it stands on. */
   private record Load(Block what, Style style, Wounds.Kind wound) {
      static Load of(Block what) {
         return new Load(what, Style.ONE, null);
      }

      static Load of(Block what, Wounds.Kind wound) {
         return new Load(what, Style.ONE, wound);
      }
   }

   private enum Style {
      /** One, over its head. */
      ONE,
      /** Three small ones, one after another. */
      THREE,
      /** One that hangs in the air before it: nothing touches it. */
      FLOAT,
      /** One that goes up in a flash. */
      BLAST
   }

   private static final Block[] BALLS = {Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL};

   private static Load load(Mob mob) {
      return switch (JobGrabTools.id(mob)) {
         case "boundroid", "mtr_1" -> Load.of(Blocks.IRON_BLOCK, Wounds.Kind.DENT);
         case "magnetron" -> new Load(Blocks.RAW_IRON_BLOCK, Style.FLOAT, Wounds.Kind.DENT);
         case "teletor" -> new Load(Blocks.LODESTONE, Style.FLOAT, Wounds.Kind.DENT);
         case "caniac" -> Load.of(Blocks.PINK_CONCRETE);
         case "gumbeeper" -> new Load(Blocks.MAGENTA_CONCRETE, Style.THREE, null);
         case "gingerbread_man" -> new Load(Blocks.BROWN_TERRACOTTA, Style.THREE, null);
         case "deep_one" -> Load.of(Blocks.PRISMARINE);
         case "cowlin" -> Load.of(Blocks.GOLD_BLOCK);
         case "barrel_zombie", "goblin", "plunderer" -> Load.of(Blocks.BARREL);
         case "pumpkin_dunce" -> Load.of(Blocks.CARVED_PUMPKIN);
         case "skeleton_demoman", "bomber" -> new Load(Blocks.TNT, Style.BLAST, Wounds.Kind.BURN);
         case "cannon_crab" -> new Load(Blocks.COAL_BLOCK, Style.BLAST, null);
         case "zombie_clown" -> new Load(BALLS[0], Style.THREE, null);
         case "zombie_lumberjack" -> Load.of(Blocks.OAK_LOG);
         case "koboleton" -> new Load(Blocks.BONE_BLOCK, Style.THREE, null);
         case "surrendered" -> Load.of(Blocks.BONE_BLOCK, Wounds.Kind.ROT);
         case "cobble_golem", "cobblestone_golem" -> Load.of(Blocks.COBBLESTONE, Wounds.Kind.DENT);
         case "dungeon_guardian" -> Load.of(Blocks.STONE_BRICKS, Wounds.Kind.DENT);
         case "guardian_statue" -> Load.of(Blocks.CHISELED_STONE_BRICKS, Wounds.Kind.DENT);
         case "dune_sentinel" -> Load.of(Blocks.CUT_SANDSTONE, Wounds.Kind.DENT);
         case "re_rock_snail" -> Load.of(Blocks.STONE, Wounds.Kind.DENT);
         case "dwarf" -> Load.of(Blocks.ANVIL, Wounds.Kind.DENT);
         case "undead_miner" -> Load.of(Blocks.IRON_ORE);
         case "goblin_feral", "kobold", "tall_mouse" -> new Load(null, Style.THREE, null);
         case "mandragora" -> Load.of(Blocks.ROOTED_DIRT, Wounds.Kind.VENOM);
         case "creep" -> Load.of(Blocks.MOSS_BLOCK, Wounds.Kind.VENOM);
         case "jungle_zombie" -> Load.of(Blocks.JUNGLE_LOG, Wounds.Kind.VENOM);
         case "swampy" -> Load.of(Blocks.MUD, Wounds.Kind.VENOM);
         case "burned" -> Load.of(Blocks.MAGMA_BLOCK, Wounds.Kind.BURN);
         case "frostbitten" -> Load.of(Blocks.PACKED_ICE, Wounds.Kind.FROST);
         case "frozen_zombie" -> Load.of(Blocks.BLUE_ICE, Wounds.Kind.FROST);
         case "snow_servent" -> new Load(Blocks.SNOW_BLOCK, Style.THREE, Wounds.Kind.FROST);
         case "enderman" -> Load.of(null, Wounds.Kind.UNMOORED);
         case "decaying_zombie", "infested_zombie" -> Load.of(null, Wounds.Kind.ROT);
         default -> Load.of(null);
      };
   }

   /** A copy of the ground it stands on; if that is nothing to throw, what the world is made of. */
   private static BlockState underfoot(Mob mob, ServerLevel level) {
      BlockPos at = BlockPos.containing(mob.getX(), mob.getY() - 0.1, mob.getZ());
      for (int i = 0; i < 3; i++) {
         BlockPos pos = at.below(i);
         BlockState state = level.getBlockState(pos);
         if (state.getRenderShape() == RenderShape.MODEL && !state.hasBlockEntity() && state.getFluidState().isEmpty() && state.isCollisionShapeFullBlock(level, pos) && state.getDestroySpeed(level, pos) >= 0.0F) {
            return state;
         }
      }
      return (level.dimension() == Level.NETHER ? Blocks.NETHERRACK : level.dimension() == Level.END ? Blocks.END_STONE : Blocks.COBBLESTONE).defaultBlockState();
   }

   @Override
   public int rest(Mob mob) {
      return 130 + mob.getRandom().nextInt(90);
   }

   /** Far away, or where it cannot come. */
   private static boolean away(Mob mob, ServerPlayer player, boolean ask) {
      double d = Math.hypot(player.getX() - mob.getX(), player.getZ() - mob.getZ()) - mob.getBbWidth() * 0.5, up = player.getY() - mob.getY();
      if (d > MOST || Math.abs(up) > 24.0) {
         return false;
      }
      if (d > FAR || up > mob.getBbHeight() * 0.5 + 1.5) {
         return true;
      }
      if (!ask || d < 3.0 || !mob.onGround()) {
         return false;
      }
      // behind a moat or a fence: asking for a way costs something, so not every time
      var path = mob.getNavigation().createPath(player, 1);
      return path == null || !path.canReach();
   }

   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      if (mob.isPassenger() || !mob.onGround() && !mob.isInWater() && !mob.isNoGravity()) {
         return null;
      }
      RandomSource random = mob.getRandom();
      ServerPlayer at = away(mob, target, random.nextInt(3) == 0) && mob.hasLineOfSight(target) ? target : null;
      if (at == null && random.nextInt(3) == 0) {
         // somebody stands back while a friend keeps it busy
         double best = 0.0;
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            double d = player.distanceToSqr(mob);
            if (player != target && Fight.fair(player) && d > best && away(mob, player, false) && mob.hasLineOfSight(player)) {
               best = d;
               at = player;
            }
         }
      }
      if (at == null) {
         return null;
      }
      if (random.nextInt(4) == 0 && at.distanceTo(mob) < 18.0F) {
         Mob ally = ally(mob, level);
         if (ally != null) {
            return new Tossing(mob, at, level, ally);
         }
      }
      return new Throwing(mob, at, level, load(mob));
   }

   /** Somebody small enough to be thrown, close by, on its feet and in the same fight. */
   private static Mob ally(Mob mob, ServerLevel level) {
      double mine = mob.getBbWidth() * mob.getBbWidth() * mob.getBbHeight();
      if (mob.getBbHeight() < 1.4F) {
         return null;
      }
      for (Mob other : level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(4.0, 1.5, 4.0))) {
         if (other != mob && other.isAlive() && !(other instanceof DeepBoss) && other.getTarget() instanceof ServerPlayer && other.getBbHeight() <= 1.3F && other.getBbWidth() * other.getBbWidth() * other.getBbHeight() <= mine * 0.6
            && Events.category(other) != Events.Category.BOSS && !other.isPassenger() && !other.isVehicle() && !other.isNoGravity() && !other.isNoAi() && other.onGround() && !MobJobs.busy(other) && !Combat.staggered(other)) {
            return other;
         }
      }
      return null;
   }

   /** Over its head, or before its chest where the ceiling is low. */
   private static Vec3 over(Mob mob, double size, boolean front) {
      Vec3 ahead = JobGrabTools.way(mob.getYRot());
      Vec3 top = mob.position().add(0.0, mob.getBbHeight() + size * 0.5 + 0.1, 0.0);
      if (!front && JobGrabTools.clear(mob, mob.getEyePosition(), top.add(0.0, size * 0.5, 0.0))) {
         return top;
      }
      return mob.position().add(0.0, mob.getBbHeight() * 0.6, 0.0).add(ahead.scale(mob.getBbWidth() * 0.5 + size * 0.5));
   }

   private static Vec3 before(Mob mob, double size) {
      return mob.position().add(0.0, size * 0.5, 0.0).add(JobGrabTools.way(mob.getYRot()).scale(mob.getBbWidth() * 0.5 + size * 0.5 + 0.1));
   }

   // ---------------------------------------------------------------- a block

   private static final class Throwing implements MobJobs.Act {
      private final Mob mob;
      private final ServerPlayer who;
      private final ServerLevel level;
      private final Load load;
      private final BlockState ground;
      private final boolean heavy;
      private final float size, share;
      private final double radius;
      private final int stoop, aim, many;
      private JobPickHands hands;
      private Vec3 at;
      private int thrown, since, flying, last;
      private Vec3[] marks;
      private boolean freed;

      Throwing(Mob mob, ServerPlayer who, ServerLevel level, Load load) {
         this.mob = mob;
         this.who = who;
         this.level = level;
         this.load = load;
         this.ground = load.what == null ? underfoot(mob, level) : load.what.defaultBlockState();
         this.heavy = mob.getBbWidth() >= 1.3F;
         boolean three = load.style == Style.THREE;
         float whole = mob.getBbWidth() >= 2.2F ? 1.7F : this.heavy ? 1.3F : mob.getBbHeight() < 1.2F ? 0.5F : 0.8F;
         this.size = three ? Math.max(0.35F, whole * 0.5F) : whole;
         this.radius = 0.9 + this.size + (load.style == Style.BLAST ? 1.0 : 0.0);
         this.share = three ? 0.45F : this.heavy ? 1.3F : 0.9F;
         this.many = three ? 3 : 1;
         this.stoop = this.heavy ? 16 : 11;
         this.aim = this.heavy ? 16 : 11;
         this.marks = new Vec3[this.many];
         this.at = who.position();
      }

      private BlockState what(int number) {
         return this.load.what == BALLS[0] ? BALLS[number % BALLS.length].defaultBlockState() : this.ground;
      }

      @Override
      public boolean tick(int age) {
         this.rings(age);
         if (this.thrown >= this.many) {
            // its hands are empty: it fights on while the thing still flies
            if (++this.since > 8 && !this.freed) {
               this.freed = true;
               JobGrabTools.free(this.mob);
            } else if (!this.freed) {
               JobGrabTools.still(this.mob);
            }
            return !this.freed || this.flying > 0 && this.since < 45;
         }
         if (!Fight.fair(this.who) || this.who.level() != this.level) {
            return false;
         }
         JobGrabTools.still(this.mob);
         if (this.mob.hasLineOfSight(this.who)) {
            this.at = this.who.position();
         }
         float yaw = JobGrabTools.yaw(this.mob, this.at.x, this.at.z);
         if (age < this.stoop) {
            this.lift(age, yaw);
            return true;
         }
         int t = age - this.stoop - (this.thrown == 0 ? 0 : this.last), need = this.thrown == 0 ? this.aim : 8;
         JobGrabTools.face(this.mob, yaw, 30.0F, JobGrabTools.pitch(this.mob, this.at));
         boolean floats = this.load.style == Style.FLOAT;
         if (this.hands == null || this.hands.isRemoved()) {
            this.hands = new JobPickHands(this.level, this.mob, this.what(this.thrown), this.size, this.held());
         }
         Vec3 place = this.held();
         if (floats) {
            place = place.add(0.0, 0.25 + Math.sin(age * 0.5) * 0.15, 0.0);
         } else if (t > need - 5) {
            // the arm goes back
            place = place.subtract(JobGrabTools.way(this.mob.getYRot()).scale(0.12 * (t - need + 5)));
         }
         this.hands.carry(place, floats ? age * 20.0F : this.mob.getYRot());
         if (this.load.style == Style.BLAST && age % 2 == 0) {
            this.level.sendParticles(ParticleTypes.SMOKE, place.x, place.y + this.size * 0.5, place.z, 2, 0.05, 0.05, 0.05, 0.01);
         }
         if (floats && age % 2 == 0) {
            Fx.motes(this.level, place.x, place.y, place.z, 2, this.size * 0.6, 0.01, 0x6090FF);
         }
         if (t == 0 && this.thrown == 0) {
            this.mob.playAmbientSound();
            if (this.load.style == Style.BLAST) {
               JobGrabTools.sound(this.mob, SoundEvents.TNT_PRIMED, 1.3F, 0.9F);
            }
         }
         if (t % 3 == 0) {
            DeepBoss.circle(this.level, this.at.x, this.at.y + 0.1, this.at.z, this.radius, DANGER, (int)(this.radius * 9));
         }
         if (t >= need) {
            this.release(place);
            this.last = age + 1 - this.stoop;
         }
         return true;
      }

      private Vec3 held() {
         return over(this.mob, this.size, this.load.style == Style.THREE);
      }

      /** It bends down, digs its hands in, and brings the thing up. */
      private void lift(int age, float yaw) {
         JobGrabTools.face(this.mob, yaw, 20.0F, 65.0F);
         if (age == 0) {
            this.mob.swing(InteractionHand.MAIN_HAND);
         }
         BlockState what = this.what(0);
         Vec3 low = before(this.mob, this.size);
         if (age % 4 == 0) {
            this.level.playSound(null, low.x, low.y, low.z, what.getSoundType().getHitSound(), SoundSource.HOSTILE, 1.4F, 0.7F);
            this.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, what), low.x, low.y, low.z, 10, this.size * 0.35, 0.15, this.size * 0.35, 0.05);
         }
         int up = this.stoop / 3;
         if (age < up) {
            return;
         }
         if (this.hands == null) {
            this.hands = new JobPickHands(this.level, this.mob, what, this.size, low);
            this.level.playSound(null, low.x, low.y, low.z, what.getSoundType().getBreakSound(), SoundSource.HOSTILE, 1.5F, 0.6F);
         }
         double share = (age - up + 1.0) / (this.stoop - up);
         // out before it first, then up: not through its own body
         Vec3 to = this.held(), path = new Vec3(Mth.lerp(share * share, low.x, to.x), Mth.lerp(share, low.y, to.y), Mth.lerp(share * share, low.z, to.z));
         this.hands.carry(path, this.mob.getYRot());
      }

      private void release(Vec3 from) {
         Vec3 to = this.at.add(0.0, 0.4, 0.0);
         if (this.thrown > 0) {
            // the second and third to either side: whoever sidesteps the first must keep moving
            Vec3 way = to.subtract(from).multiply(1.0, 0.0, 1.0);
            if (way.lengthSqr() > 1.0) {
               Vec3 side = new Vec3(-way.z, 0.0, way.x).normalize().scale(this.thrown == 1 ? 1.3 : -1.3);
               to = to.add(side);
            }
         }
         BlockState what = this.what(this.thrown);
         this.drop();
         this.mob.swing(this.thrown % 2 == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
         // a thrown block is drawn a little above its own point
         Vec3 start = from.subtract(0.0, 0.4, 0.0);
         if (!JobGrabTools.clear(this.mob, this.mob.getEyePosition(), start)) {
            start = this.mob.getEyePosition();
         }
         int number = this.thrown++;
         this.marks[number] = to;
         this.flying++;
         boolean blast = this.load.style == Style.BLAST;
         Hurled thing = Fight.hurl(this.mob, start, to, what, this.size, MobJobs.power(this.mob, this.share), this.radius, number == 0 ? this.load.wound : null);
         thing.landed = where -> {
            this.marks[number] = null;
            this.flying--;
            if (blast) {
               this.level.sendParticles(ParticleTypes.EXPLOSION, where.x, where.y + 0.5, where.z, 4, this.radius * 0.35, 0.3, this.radius * 0.35, 0.0);
               this.level.playSound(null, where.x, where.y, where.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6F, 1.1F);
            }
         };
         JobGrabTools.sound(this.mob, SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, this.heavy ? 0.5F : 0.8F);
      }

      private void rings(int age) {
         if (age % 4 == 0) {
            for (Vec3 mark : this.marks) {
               if (mark != null) {
                  DeepBoss.circle(this.level, mark.x, mark.y - 0.3, mark.z, this.radius, 0xFF5030, (int)(this.radius * 9));
               }
            }
         }
      }

      private void drop() {
         if (this.hands != null) {
            this.hands.discard();
            this.hands = null;
         }
      }

      @Override
      public void stop() {
         if (this.hands != null && !this.hands.isRemoved()) {
            // it slips out of its hands
            this.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.hands.what), this.hands.getX(), this.hands.getY(), this.hands.getZ(), 16, 0.3, 0.3, 0.3, 0.05);
         }
         this.drop();
         if (!this.freed) {
            JobGrabTools.free(this.mob);
         }
      }
   }

   // ---------------------------------------------------------------- a small ally

   private static final class Tossing implements MobJobs.Act {
      private static final int UP = 12, THROW = 26;
      private final Mob mob, ally;
      private final ServerPlayer who;
      private final ServerLevel level;
      private final Vec3 from;
      private Vec3 at;
      private int flown = -1;

      Tossing(Mob mob, ServerPlayer who, ServerLevel level, Mob ally) {
         this.mob = mob;
         this.who = who;
         this.level = level;
         this.ally = ally;
         this.from = ally.position();
         this.at = who.position();
      }

      private boolean carry(Vec3 to) {
         if (!this.level.noCollision(this.ally, this.ally.getDimensions(this.ally.getPose()).makeBoundingBox(to))) {
            return false;
         }
         this.ally.setPos(to);
         this.ally.setDeltaMovement(Vec3.ZERO);
         this.ally.fallDistance = 0.0F;
         return true;
      }

      @Override
      public boolean tick(int age) {
         if (!this.ally.isAlive() || this.ally.isRemoved() || this.ally.isPassenger()) {
            return false;
         }
         JobGrabTools.still(this.ally);
         if (this.flown >= 0) {
            return this.fly();
         }
         if (!Fight.fair(this.who) || this.who.level() != this.level || Combat.staggered(this.ally)) {
            return false;
         }
         JobGrabTools.still(this.mob);
         if (this.mob.hasLineOfSight(this.who)) {
            this.at = this.who.position();
         }
         float yaw = JobGrabTools.yaw(this.mob, this.at.x, this.at.z);
         Vec3 top = this.mob.position().add(0.0, this.mob.getBbHeight() + 0.05, 0.0);
         if (age < UP) {
            JobGrabTools.face(this.mob, age < 5 ? JobGrabTools.yaw(this.mob, this.from.x, this.from.z) : yaw, 30.0F, age < 5 ? 45.0F : 0.0F);
            if (age == 0) {
               this.mob.swing(InteractionHand.MAIN_HAND);
               this.mob.playAmbientSound();
               JobGrabTools.sound(this.mob, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.6F);
            }
            double share = (age + 1.0) / UP;
            return this.carry(new Vec3(Mth.lerp(share * share, this.from.x, top.x), Mth.lerp(Math.sqrt(share), this.from.y, top.y), Mth.lerp(share * share, this.from.z, top.z)));
         }
         JobGrabTools.face(this.mob, yaw, 30.0F, JobGrabTools.pitch(this.mob, this.at));
         JobGrabTools.turn(this.ally, this.mob.getYRot(), 0.0F);
         if (age == UP) {
            this.ally.playAmbientSound();
         }
         if (age % 3 == 0) {
            DeepBoss.circle(this.level, this.at.x, this.at.y + 0.1, this.at.z, 1.5, DANGER, 14);
         }
         if (!this.carry(top)) {
            return false;
         }
         if (age >= THROW) {
            this.mob.swing(InteractionHand.MAIN_HAND);
            JobGrabTools.sound(this.mob, SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
            Fight.fling(this.ally, this.at, 0.9);
            this.flown = 0;
         }
         return true;
      }

      private boolean fly() {
         this.flown++;
         this.ally.fallDistance = 0.0F;
         if (this.flown == 8) {
            JobGrabTools.free(this.mob);
         } else if (this.flown < 8) {
            JobGrabTools.still(this.mob);
         }
         if (this.flown % 4 == 0) {
            DeepBoss.circle(this.level, this.at.x, this.at.y + 0.1, this.at.z, 1.5, 0xFF5030, 14);
            this.level.sendParticles(ParticleTypes.CLOUD, this.ally.getX(), this.ally.getY() + 0.3, this.ally.getZ(), 2, 0.1, 0.1, 0.1, 0.01);
         }
         boolean hit = this.flown > 2 && this.level.players().stream().anyMatch(p -> Fight.fair(p) && p.getBoundingBox().inflate(0.2).intersects(this.ally.getBoundingBox()));
         if (hit || this.flown > 3 && (this.ally.onGround() || this.ally.isInWater())) {
            Fight.burst(this.ally, this.ally.getX(), this.ally.getY(), this.ally.getZ(), 1.5, MobJobs.power(this.ally, 0.9F), 2.5);
            Fx.ring(this.level, this.ally.getX(), this.ally.getY() + 0.2, this.ally.getZ(), DANGER);
            JobGrabTools.sound(this.ally, SoundEvents.GENERIC_BIG_FALL, 1.4F, 0.8F);
            if (hit) {
               this.ally.setDeltaMovement(this.ally.getDeltaMovement().multiply(0.2, 1.0, 0.2));
            }
            this.ally.setTarget(this.who);
            return false;
         }
         return this.flown < 45;
      }

      @Override
      public void stop() {
         this.ally.fallDistance = 0.0F;
         JobGrabTools.free(this.ally);
         JobGrabTools.free(this.mob);
      }
   }
}
