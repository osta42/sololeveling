package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.sololeveling.Combat;
import com.sololeveling.Fx;
import com.sololeveling.Mobs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Greer Averill in chapter 4. At the hunter's side: where her sabre goes in, a cold clinker cracks open, and the next blow is
 * the hunter's. On the casting floor: the three lessons, and later the same three in earnest. She begins everything in the back
 * foot, counts to three, and nobody should knock at a closed door.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Chapter4Greer extends Chapter4Body {
   /** Told by a scene; along with the hunter; under the roof; teaching; waiting to begin; in earnest; sat down. */
   static final int TOLD = 0, ALONG = 1, PINNED = 2, SPAR = 3, WAITS = 4, DUEL = 5, DONE = 6;
   /** What she is doing with the blade. */
   private enum Move { STALK, WIND, LUNGE, CUT, BACKCUT, LATE, THIRD, DOOR, OPEN, REEL, TIRED, ANSWER, SPARES, REST }

   static final int SIGN = 20, FAST_SIGN = 16, CUT_AT = 11, DOOR_FOR = 22, OPEN_FOR = 24, TIRED_FOR = 56, GLOWS = 30, BURNS = 44;
   static final float LUNGE_BLOW = 0.22F, CUT_BLOW = 0.11F, LATE_BLOW = 0.17F, FLOOR_BLOW = 0.18F, ANSWER_BLOW = 0.16F, TAP = 0.0001F;
   /** The most one blow takes of her while her guard is up. She is beaten in her openings; what comes between only wears her. */
   static final float SHUT_MOST = 0.006F;
   static final int LEVEL = 70;
   private static final EntityDataAccessor<Boolean> SPENT = SynchedEntityData.defineId(Chapter4Greer.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> HATLESS = SynchedEntityData.defineId(Chapter4Greer.class, EntityDataSerializers.BOOLEAN);
   private static final Map<UUID, Chapter4Greer> HERE = new HashMap<>();

   private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Greer Averill"), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
   private UUID hunter;
   private int mode, moveAt;
   private Move move = Move.STALK;
   private boolean struck;
   private Vec3 aim = Vec3.ZERO;

   // beside the hunter
   private Chapter4Clinker prey;
   private boolean finishing;
   private int breath, stab;
   /** How many of them were hers. */
   int hers;

   // on the floor
   private int thrown, part = 1, string,
 line, rest, near, chained;
   private float budget, opening;
   private int floor, floorAt = -1000;
   private final Map<BlockPos, BlockState> lit = new HashMap<>();
   /** The lesson (1 back foot, 2 late one, 3 door), how often it was understood, and whether she has just touched the hunter. */
   int lesson, learned, touched;
   private String lastBlow = "";

   public Chapter4Greer(EntityType<? extends Chapter4Greer> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SPENT, false).define(HATLESS, false);
   }

   /** Out of breath: blade down, she stands and breathes. */
   public boolean spent() {
      return this.entityData.get(SPENT);
   }

   public boolean hatless() {
      return this.entityData.get(HATLESS);
   }

   void hat(boolean on) {
      this.entityData.set(HATLESS, !on);
   }

   // ---------------------------------------------------------------- where she is

   static Chapter4Greer of(ServerPlayer hunter) {
      Chapter4Greer greer = HERE.get(hunter.getUUID());
      return greer == null || greer.isRemoved() || greer.level() != hunter.level() ? null : greer;
   }

   /** She is there; made at this spot if she is not. */
   static Chapter4Greer need(ServerPlayer hunter, Spots.Spot spot) {
      Chapter4Greer greer = of(hunter);
      if (greer == null) {
         greer = Chapter4.GREER.get().create(hunter.serverLevel());
         greer.hunter = hunter.getUUID();
         greer.who("greer");
         greer.place(spot);
         hunter.serverLevel().addFreshEntity(greer);
         HERE.put(hunter.getUUID(), greer);
      }
      return greer;
   }

   static void away(ServerPlayer hunter) {
      Chapter4Greer greer = HERE.remove(hunter.getUUID());
      if (greer != null) {
         greer.cool();
         greer.discard();
      }
   }

   int mode() {
      return this.mode;
   }

   int part() {
      return this.part;
   }

   boolean pinned() {
      return this.mode == PINNED;
   }

   /** For the test: what she is about to do. */
   String doing() {
      return this.move.name();
   }

   /** For pictures. */
   public void pose(Stance stance, boolean spent, boolean hatless) {
      this.setNoAi(true);
      this.who("greer");
      this.entityData.set(SPENT, spent);
      this.entityData.set(HATLESS, hatless);
      this.show(stance);
   }

   private void mode(int mode) {
      if (this.mode == DUEL && mode != DUEL) {
         this.bar.removeAllPlayers();
         this.cool();
      }
      this.mode = mode;
      this.entityData.set(SPENT, false);
      this.setTarget(null);
      this.prey = null;
      this.halt();
   }

   void told() {
      if (this.mode != TOLD) {
         this.mode(TOLD);
         this.show(Stance.STAND);
      }
   }

   void along() {
      if (this.mode != ALONG) {
         this.mode(ALONG);
         this.show(Stance.STAND);
      }
   }

   void say(ServerPlayer one, String talk, String occasion) {
      Talk.passing(one, "Greer", talk, occasion);
   }

   private void sound(SoundEvent what, float loud, float pitch) {
      this.level().playSound(null, this.getX(), this.getY(), this.getZ(), what, SoundSource.NEUTRAL, loud, pitch);
   }

   // ---------------------------------------------------------------- each tick

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      ServerPlayer one = this.hunter == null ? null : Chapter4.player((ServerLevel)this.level(), this.hunter);
      if (one == null) {
         if (this.hunter != null && this.tickCount % 100 == 99) {
            this.cool();
            this.discard();
         }
         return;
      }
      switch (this.mode) {
         case ALONG -> this.beside(one);
         case PINNED -> {
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
         }
         case SPAR, DUEL -> this.fight(one);
         case WAITS -> {
            this.turn(one.position(), 12.0F);
            if (this.distanceTo(one) < 9.0 && onFloor(one) && one.tickCount % 5 == 0) {
               this.begin(one);
            }
         }
         case DONE -> this.getNavigation().stop();
         default -> this.obey();
      }
   }

   // ---------------------------------------------------------------- at the hunter's side

   private void move(Move move, Stance stance) {
      this.move = move;
      this.moveAt = this.tickCount;
      this.opening = 0.17F;
      this.struck = false;
      this.entityData.set(SPENT, move == Move.TIRED);
      this.show(stance);
   }

   private int since() {
      return this.tickCount - this.moveAt;
   }

   /** Turned aside by the hunter: that one is hers. */
   void finish(Chapter4Clinker one) {
      if (this.mode == ALONG && this.distanceTo(one) < 24.0) {
         this.prey = one;
         this.finishing = true;
         this.breath = 0;
         this.move(Move.STALK, Stance.READY);
      }
   }

   private void beside(ServerPlayer one) {
      Chapter4Slagback beast = (Chapter4Slagback)Chapter4Slag.of(one, "").stream().filter(s -> s instanceof Chapter4Slagback && !s.asleep()).findFirst().orElse(null);
      if (beast != null) {
         this.against(one, beast);
         return;
      }
      if (this.distanceTo(one) > 30.0) {
         Vec3 at = Company.spot(one);
         this.teleportTo(at.x, at.y, at.z);
         this.prey = null;
      }
      this.breath--;
      if (this.prey != null && (this.prey.isRemoved() || !this.prey.isAlive() || this.prey.asleep() || !this.finishing && this.prey.soft() && this.move == Move.STALK)) {
         this.prey = null;
      }
      if (this.prey == null) {
         this.finishing = false;
         if (this.move == Move.STALK && this.breath <= 0) {
            this.prey = Chapter4Slag.of(one, "").stream().filter(s -> s instanceof Chapter4Clinker c && !c.asleep() && !c.soft() && c.distanceTo(one) < 15.0 && c.distanceTo(this) < 20.0).map(s -> (Chapter4Clinker)s)
               .min(java.util.Comparator.comparingDouble(c -> c.distanceToSqr(this))).orElse(null);
         }
      }
      switch (this.move) {
         case STALK -> {
            if (this.prey != null) {
               double far = this.distanceTo(this.prey);
               if (far < 3.6) {
                  this.getNavigation().stop();
                  this.move(Move.WIND, Stance.WIND);
               } else {
                  this.getNavigation().moveTo(this.prey, this.finishing ? 1.9 : 1.5);
                  if (this.stance() != Stance.READY) {
                     this.show(Stance.READY);
                  }
               }
            } else {
               this.follow(one);
            }
         }
         case WIND -> {
            if (this.prey == null) {
               this.move(Move.STALK, Stance.READY);
               return;
            }
            this.turn(this.prey.position(), 40.0F);
            if (this.since() >= (this.finishing ? 6 : 10)) {
               this.move(Move.LUNGE, Stance.LUNGE);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 0.9F);
               Vec3 by = this.prey.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
               if (by.length() > 1.6) {
                  by = by.normalize();
                  this.setDeltaMovement(by.x * 0.9, 0.05, by.z * 0.9);
               }
            }
         }
         case LUNGE -> {
            if (this.since() == 3 && this.prey != null) {
               Fx.slash((ServerLevel)this.level(), this.prey.getX(), this.prey.getY() + 0.6, this.prey.getZ(), 5, 0.3, 0xFFE2B0);
               if (this.finishing) {
                  this.hers++;
                  this.prey.ended(one);
               } else if (!this.prey.soft()) {
                  this.prey.crack(true);
               }
            }
            if (this.since() > 14) {
               this.breath = this.finishing ? 20 : 55;
               this.finishing = false;
               this.prey = null;
               this.move(Move.STALK, Stance.READY);
            }
         }
         default -> this.move(Move.STALK, Stance.READY);
      }
   }

   private void follow(ServerPlayer one) {
      double far = this.distanceTo(one);
      boolean fight = Chapter4Slag.of(one, "").stream().anyMatch(s -> !s.asleep() && s.distanceTo(one) < 20.0);
      Stance want = fight ? Stance.READY : Stance.STAND;
      if (this.stance() != want) {
         this.show(want);
      }
      if (far > 5.0) {
         if (this.tickCount % 8 == 0) {
            this.getNavigation().moveTo(one, far > 9.0 ? 1.5 : 1.05);
         }
      } else if (far < 3.5) {
         this.getNavigation().stop();
         this.getLookControl().setLookAt(one);
      }
   }

   // ---------------------------------------------------------------- the Slagback

   private void against(ServerPlayer one, Chapter4Slagback beast) {
      boolean mine = beast.mindsHunter();
      Vec3 ahead = Vec3.directionFromRotation(0.0F, beast.getYRot());
      this.stab--;
      if (this.stance() != Stance.READY && this.move == Move.STALK) {
         this.show(Stance.READY);
      }
      if (this.move == Move.LUNGE) {
         if (this.since() == 3 && this.distanceTo(beast) < 5.5) {
            beast.stabbed(beast.roof == 3 ? 0.022F : 0.016F);
            Fx.slash((ServerLevel)this.level(), beast.getX(), beast.getY() + 2.2, beast.getZ(), 6, 0.5, 0xFFE2B0);
         }
         if (this.since() > 12) {
            this.move(Move.STALK, Stance.READY);
         }
         return;
      }
      if (this.move == Move.WIND) {
         this.turn(beast.position(), 40.0F);
         if (this.since() >= 8) {
            this.move(Move.LUNGE, Stance.LUNGE);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F);
         }
         return;
      }
      // her back to nothing: before its face while it minds her, behind it while it does not
      Vec3 want = beast.position().add(ahead.scale(mine ? -3.6 : 5.0));
      if (this.position().subtract(want).horizontalDistance() > 1.4) {
         if (this.tickCount % 5 == 0) {
            this.getNavigation().moveTo(want.x, want.y, want.z, 1.7);
         }
      } else {
         this.getNavigation().stop();
      }
      this.turn(beast.position(), 30.0F);
      if (mine && this.stab <= 0 && this.distanceTo(beast) < 5.2) {
         this.stab = beast.roof == 3 ? 24 : 36;
         this.move(Move.WIND, Stance.WIND);
      }
   }

   void sidestep(Vec3 by) {
      this.setDeltaMovement(-by.z * 0.7, 0.2, by.x * 0.7);
      this.sound(SoundEvents.PLAYER_ATTACK_NODAMAGE, 0.8F, 1.2F);
   }

   private final List<BlockPos> under = new ArrayList<>();

   void pin() {
      this.mode(PINNED);
      this.hat(false);
      this.show(Stance.GROUND);
      BlockPos p = this.blockPosition();
      for (BlockPos q : new BlockPos[] {p.east(), p.west(), p.north(), p.east().above(), p.north().above()}) {
         if (this.level().getBlockState(q).isAir()) {
            this.level().setBlock(q, (q.getY() > p.getY() ? Blocks.COBBLED_DEEPSLATE_SLAB : Blocks.COBBLED_DEEPSLATE).defaultBlockState(), 3);
            this.under.add(q);
         }
      }
      this.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 2.0F, 0.5F);
   }

   /** Out from under it, and angry. */
   void freed(ServerPlayer one) {
      if (this.mode != PINNED) {
         return;
      }
      this.under.forEach(q -> this.level().destroyBlock(q, false));
      this.under.clear();
      this.along();
      this.move(Move.STALK, Stance.READY);
      Chapter4Slag.of(one, "").stream().filter(s -> s instanceof Chapter4Slagback).forEach(s -> ((Chapter4Slagback)s).up());
   }

   @Override
   public void remove(RemovalReason reason) {
      if (!this.level().isClientSide) {
         this.under.forEach(q -> this.level().setBlock(q, Blocks.AIR.defaultBlockState(), 3));
         this.under.clear();
         this.cool();
         this.bar.removeAllPlayers();
      }
      super.remove(reason);
   }

   // ---------------------------------------------------------------- the floor

   private static Vec3 middle(ServerLevel level) {
      Spots.Spot spot = Spots.get(level, "yard.floor");
      return spot == null ? null : spot.at();
   }

   static double off(Vec3 at, ServerLevel level) {
      Vec3 mid = middle(level);
      return mid == null ? 0.0 : at.subtract(mid).horizontalDistance();
   }

   static boolean onFloor(ServerPlayer one) {
      return off(one.position(), one.serverLevel()) < 13.5;
   }

   void spar(int lesson) {
      if (this.mode != SPAR) {
         this.mode(SPAR);
      }
      this.lesson = lesson;
      this.learned = this.touched = 0;
      this.rest = 30;
      this.move(Move.REST, Stance.READY);
   }

   /** She stands there and lets the hunter come. */
   void waits(ServerPlayer one) {
      this.mode(WAITS);
      this.hunter = one.getUUID();
      if (Mobs.level(this) != LEVEL) {
         Mobs.setLevel(this, LEVEL);
      }
      this.part = Math.clamp(Story.of(one).number("c4.part"), 1, 3);
      this.setHealth(this.getMaxHealth() * (this.part == 1 ? 1.0F : this.part == 2 ? 0.66F : 0.33F));
      Spots.Spot spot = Spots.get((ServerLevel)this.level(), "yard.floor.greer");
      if (spot != null) {
         this.place(spot, Stance.READY);
      }
      this.show(Stance.READY);
   }

   private void begin(ServerPlayer one) {
      this.mode(DUEL);
      this.string = 0;
      this.line = 0;
      this.budget = 0.125F;
      this.rest = 24;
      this.bar.addPlayer(one);
      this.setTarget(one);
      this.move(Move.REST, Stance.READY);
      if (Story.of(one).get("c4.met").isEmpty()) {
         Story.of(one).set("c4.met", "yes");
         Steps.card(one, "WHO TAUGHT YOU", "GREER AVERILL");
         this.rest = 70;
      }
   }

   /** What comes after what, in each part. f back foot, l late one, L late one with a back foot after it, d door, t the floor, s out of breath. */
   private static final String[][] STRINGS = {{}, {"f", "l", "d"}, {"t", "f", "L", "d", "t", "l", "f"}, {"ffs", "Lfs", "tffs", "dLs"}};
   private static final String[] LESSONS = {"", "f", "l", "d"};

   private char next() {
      if (this.mode == SPAR) {
         return LESSONS[this.lesson].charAt(0);
      }
      String[] all = STRINGS[this.part];
      String now = all[this.string % all.length];
      char one = now.charAt(Math.min(this.line, now.length() - 1));
      if (++this.line >= now.length()) {
         this.line = 0;
         this.string++;
      }
      return one;
   }

   private char todo;

   private void fight(ServerPlayer one) {
      ServerLevel level = (ServerLevel)this.level();
      boolean duel = this.mode == DUEL;
      if (this.touched > 0) {
         this.touched--;
      }
      if (duel) {
         this.bar.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));
         this.budget = Math.min(0.1F, this.budget + 0.1F / 20.0F);
         this.floorTick(one);
         if (this.distanceTo(one) > 60.0) {
            this.waits(one);
            return;
         }
         // a heavy blow can throw her off the floor, and she does not fight anywhere else: she springs back on
         this.thrown = off(this.position(), level) > 14.0 ? this.thrown + 1 : 0;
         if (this.thrown > 25) {
            this.back(level);
            return;
         }
         float left = this.getHealth() / this.getMaxHealth();
         int now = left > 0.66F ? 1 : left > 0.33F ? 2 : 3;
         if (now > this.part && this.move != Move.LUNGE) {
            this.part = now;
            Story.of(one).set("c4.part", String.valueOf(now));
            this.string = this.line = 0;
            this.rest = 34;
            this.move(Move.REST, Stance.READY);
            this.hop(one, 0.8);
            this.say(one, "c4_duel", "part" + now);
            return;
         }
         if (Combat.staggered(this) && this.move != Move.REEL && this.move != Move.TIRED && this.move != Move.SPARES) {
            this.move(Move.REEL, Stance.REEL);
            this.opening = 0.1F;
            return;
         }
      }
      int since = this.since();
      double far = this.distanceTo(one);
      boolean fast = duel && this.part == 3;
      switch (this.move) {
         case REST -> {
            this.turn(one.position(), 24.0F);
            if (far < 2.2) {
               this.getNavigation().stop();
            }
            if (since > this.rest) {
               this.todo = this.next();
               this.near = 0;
               this.move(Move.STALK, Stance.READY);
            }
         }
         case STALK -> this.stalk(one, far, fast);
         case WIND -> {
            int sign = fast ? FAST_SIGN : SIGN;
            if (since < sign - 4) {
               this.turn(one.position(), 30.0F);
               this.aim = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
            }
            if (since == sign - 6) {
               Vec3 hand = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot() + 60.0F).scale(0.5)).add(0.0, 1.0, 0.0);
               Fx.slash(level, hand.x, hand.y, hand.z, 3, 0.12, 0xFFFFFF);
               this.sound(SoundEvents.TRIDENT_RETURN, 0.9F, 1.8F);
            }
            if (since >= sign) {
               this.move(Move.LUNGE, Stance.LUNGE);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.8F);
            }
         }
         case LUNGE -> {
            Vec3 by = this.aim.lengthSqr() < 0.01 ? this.getLookAngle().multiply(1, 0, 1).normalize() : this.aim.normalize();
            if (since <= 6) {
               boolean edge = off(this.position().add(by.scale(1.3)), level) > 12.9;
               this.setDeltaMovement(edge ? Vec3.ZERO : new Vec3(by.x * 1.25, this.getDeltaMovement().y, by.z * 1.25));
               if (!this.struck && one.getBoundingBox().inflate(0.65, 0.3, 0.65).intersects(this.getBoundingBox())) {
                  this.strike(one, LUNGE_BLOW, "foot");
                  this.setDeltaMovement(by.scale(0.15));
               }
            } else {
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.3, 1.0, 0.3));
            }
            if (this.move == Move.LUNGE && since > (fast ? 12 : 18)) {
               this.over(one, "foot");
            }
         }
         case CUT, BACKCUT, THIRD -> {
            if (since < CUT_AT - 3) {
               this.turn(one.position(), 30.0F);
               if (far > 2.0) {
                  this.nudge(by(one).scale(far > 3.2 ? 0.16 : 0.08));
               }
            }
            if (since == CUT_AT) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, this.move == Move.THIRD ? 0.8F : 1.15F);
               Vec3 to = by(one);
               if (far < 3.1 && to.dot(Vec3.directionFromRotation(0.0F, this.getYRot())) > 0.3) {
                  this.strike(one, this.move == Move.THIRD ? LATE_BLOW : CUT_BLOW, this.move == Move.THIRD ? "late" : "cut");
               }
            }
            if (this.move == Move.CUT && since >= CUT_AT + 3) {
               this.move(Move.BACKCUT, Stance.BACKCUT);
            } else if (this.move == Move.BACKCUT && since >= CUT_AT + 3) {
               this.move(Move.LATE, Stance.READY);
            } else if (this.move == Move.THIRD && since >= CUT_AT + 7) {
               this.over(one, "late");
            }
         }
         case LATE -> { // the wait, in which everybody counts to two
            this.turn(one.position(), 30.0F);
            if (far > 2.4) {
               this.nudge(by(one).scale(0.07));
            }
            if (since >= (fast ? 11 : 15)) {
               this.lastBlow = "";
               this.move(Move.THIRD, Stance.CUT);
            }
         }
         case DOOR -> {
            this.getNavigation().stop();
            this.turn(one.position(), 30.0F);
            if (since > DOOR_FOR + (this.mode == SPAR ? 12 : 0)) {
               this.move(Move.OPEN, Stance.REEL);
               this.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.0F, 0.7F);
            }
         }
         case ANSWER -> {
            if (since == 1) {
               this.turn(one.position(), 180.0F);
               Vec3 to = by(one);
               this.setDeltaMovement(far > 2.5 && far < 9.0 ? to.scale(Math.min(1.3, far / 4.0)) : Vec3.ZERO);
            }
            if (since >= 3 && since <= 6 && !this.struck && one.getBoundingBox().inflate(0.9, 0.3, 0.9).intersects(this.getBoundingBox())) {
               this.strike(one, ANSWER_BLOW, "door");
            }
            if (this.move == Move.ANSWER && since > 14) {
               this.rest(20);
            }
         }
         case OPEN -> {
            if (since > OPEN_FOR + (this.mode == SPAR ? 20 : 0)) {
               this.rest(12);
            }
         }
         case REEL -> {
            if (since > 40 && !Combat.staggered(this)) {
               this.rest(10);
            }
         }
         case TIRED -> {
            this.getNavigation().stop();
            if (since % 12 == 2) {
               level.sendParticles(ParticleTypes.CLOUD, this.getX() + this.getLookAngle().x * 0.4, this.getEyeY() - 0.2, this.getZ() + this.getLookAngle().z * 0.4, 2, 0.05, 0.02, 0.05, 0.01);
               this.sound(SoundEvents.PLAYER_BREATH, 0.7F, 1.2F);
            }
            if (since > TIRED_FOR) {
               this.rest(10);
            }
         }
         case SPARES -> {
            this.getNavigation().stop();
            this.turn(one.position(), 30.0F);
            if (since > 70) {
               this.rest(30);
            }
         }
      }
   }

   private void back(ServerLevel level) {
      Vec3 mid = middle(level), out = this.position().subtract(mid).multiply(1.0, 0.0, 1.0), to = mid.add(out.normalize().scale(9.0));
      Fx.slash(level, this.getX(), this.getY() + 1.0, this.getZ(), 5, 0.4, 0xFFE2B0);
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      this.teleportTo(to.x, to.y, to.z);
      Fx.slash(level, to.x, to.y + 1.0, to.z, 5, 0.4, 0xFFE2B0);
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
      this.thrown = 0;
      this.rest(16);
   }

   private Vec3 by(ServerPlayer one) {
      Vec3 to = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
      return to.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0.0F, this.getYRot()) : to.normalize();
   }

   private void nudge(Vec3 by) {
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6).add(by));
   }

   /** A spring back, out of reach. */
   private void hop(ServerPlayer one, double far) {
      Vec3 by = by(one).scale(-far);
      if (off(this.position().add(by.scale(4.0)), (ServerLevel)this.level()) < 12.0) {
         this.setDeltaMovement(by.x, 0.2, by.z);
      }
   }

   private void rest(int ticks) {
      boolean fast = this.mode == DUEL && this.part == 3;
      this.rest = this.mode == SPAR ? 34 : fast ? Math.min(ticks, 6) : ticks;
      this.move(Move.REST, Stance.READY);
   }

   private void stalk(ServerPlayer one, double far, boolean fast) {
      this.turn(one.position(), 24.0F);
      this.near++;
      if (off(one.position(), (ServerLevel)this.level()) > 15.5 && this.todo != 'd') {
         this.getNavigation().stop(); // she does not leave the floor; she waits with the door shut
         if (this.near % 40 == 1) {
            this.todo = 'd';
         }
      }
      switch (this.todo) {
         case 'f' -> {
            if (far < 3.4 && this.near < 12) {
               if (this.near == 2) {
                  this.hop(one, 0.55);
               }
            } else if (far < 8.0) {
               this.getNavigation().stop();
               this.move(Move.WIND, Stance.WIND);
            } else {
               this.getNavigation().moveTo(one, 1.7);
            }
         }
         case 'l', 'L' -> {
            if (far < 2.9) {
               this.getNavigation().stop();
               this.chained = this.todo == 'L' ? 1 : 0;
               this.move(Move.CUT, Stance.CUT);
            } else if (this.near > 50) {
               this.todo = 'f';
            } else {
               this.getNavigation().moveTo(one, fast ? 2.3 : 1.9);
            }
         }
         case 'd' -> {
            this.getNavigation().stop();
            this.move(Move.DOOR, Stance.PARRY);
            this.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.0F, 1.4F);
         }
         case 't' -> {
            this.getNavigation().stop();
            this.tap();
            this.rest(14);
         }
         default -> {
            this.getNavigation().stop();
            this.move(Move.TIRED, Stance.HEAD_DOWN);
         }
      }
   }

   private void over(ServerPlayer one, String what) {
      if (this.mode == SPAR && !this.lastBlow.equals("took")) {
         this.learned++;
      }
      this.lastBlow = "";
      if (this.chained > 0 && what.equals("late")) {
         this.chained = 0;
         this.hop(one, 0.5);
         this.move(Move.WIND, Stance.WIND);
         return;
      }
      this.rest(this.part == 1 ? 24 : 18);
   }

   /** One blow, one try: stepped past, turned aside, or taken. */
   private void strike(ServerPlayer one, float much, String what) {
      this.struck = true;
      boolean duel = this.mode == DUEL;
      int how = Chapter4Slag.strike(this, one, duel ? much : TAP);
      if (how == Chapter4Slag.TAKEN) {
         if (this.mode == SPAR) {
            this.lastBlow = "took";
            this.touched = 60;
            this.sound(SoundEvents.PLAYER_ATTACK_WEAK, 1.0F, 1.2F);
         } else if (this.mode == DUEL) {
            Story.of(one).set("c4.by", what);
         }
         return;
      }
      if (how == Chapter4Slag.PARRIED) {
         Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + 1.2, this.getZ(), 8, 0.2, 0.2, 0xFFF2D0);
         if (what.equals("foot")) {
            this.line = 0;
            this.move(Move.REEL, Stance.REEL);
            this.opening = 0.055F; // a hand that parries well makes many of these
            if (duel && Story.of(one).get("c4.parried").isEmpty()) {
               Story.of(one).set("c4.parried", "yes");
               this.say(one, "c4_duel", "parried");
            }
            if (this.mode == SPAR) {
               this.learned++;
            }
         } else if (what.equals("late") || what.equals("door")) {
            if (this.mode == SPAR && what.equals("late")) {
               this.learned++;
            }
            this.move(Move.OPEN, Stance.REEL);
            this.opening = 0.08F;
         }
      }
   }

   // ---------------------------------------------------------------- the runs in the floor

   private void tap() {
      this.cool();
      this.floor = this.floor == 1 ? 2 : 1;
      this.floorAt = this.tickCount;
      this.sound(SoundEvents.ANVIL_LAND, 0.6F, 1.6F);
      this.sound(SoundEvents.LAVA_POP, 1.5F, 0.6F);
      this.paint(Blocks.MAGMA_BLOCK.defaultBlockState());
   }

   private void paint(BlockState state) {
      ServerLevel level = (ServerLevel)this.level();
      Vec3 mid = middle(level);
      if (mid == null) {
         return;
      }
      BlockPos zero = BlockPos.containing(mid).below();
      for (int u = -13; u <= 13; u++) {
         for (int v = -13; v <= 13; v++) {
            if (Chapter4Works.groove(Chapter4Shape.FU + u, Chapter4Shape.FV + v) == this.floor) {
               BlockPos p = zero.offset(u, 0, v);
               this.lit.putIfAbsent(p, level.getBlockState(p));
               level.setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
         }
      }
   }

   /** As it was. */
   private void cool() {
      this.lit.forEach((p, state) -> this.level().setBlock(p, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
      this.lit.clear();
      this.floorAt = -1000;
   }

   private void floorTick(ServerPlayer one) {
      int since = this.tickCount - this.floorAt;
      if (this.lit.isEmpty()) {
         return;
      }
      ServerLevel level = (ServerLevel)this.level();
      if (since == GLOWS) {
         this.paint(Blocks.SHROOMLIGHT.defaultBlockState());
         this.sound(SoundEvents.FIRECHARGE_USE, 1.2F, 0.6F);
      }
      if (since >= GLOWS && since < GLOWS + BURNS) {
         if (since % 2 == 0) {
            int i = 0;
            for (BlockPos p : this.lit.keySet()) {
               if ((i++ + since / 2) % 3 == 0) {
                  level.sendParticles(ParticleTypes.FLAME, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 1, 0.25, 0.25, 0.25, 0.03);
               }
            }
         }
         if (since % 22 == 8 && one.getY() < this.lit.keySet().iterator().next().getY() + 1.5 && this.lit.keySet().stream().anyMatch(p -> Math.abs(one.getX() - p.getX() - 0.5) < 0.62 && Math.abs(one.getZ() - p.getZ() - 0.5) < 0.62)) {
            Story.of(one).set("c4.by", "floor");
            Chapter4Slag.strike(this, one, FLOOR_BLOW);
         }
      } else if (since >= GLOWS + BURNS) {
         this.cool();
      }
   }

   // ---------------------------------------------------------------- what reaches her

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      if (!(source.getEntity() instanceof ServerPlayer one) || !one.getUUID().equals(this.hunter)) {
         return false;
      }
      if (this.mode == WAITS) {
         this.begin(one);
         return false;
      }
      if (this.mode != SPAR && this.mode != DUEL) {
         return false;
      }
      if (this.move == Move.DOOR || this.move == Move.ANSWER) {
         if (this.move == Move.DOOR) {
            this.sound(SoundEvents.SHIELD_BLOCK, 1.0F, 1.5F);
            Vec3 at = this.getEyePosition().add(this.getLookAngle().scale(0.6));
            Fx.shards((ServerLevel)this.level(), at.x, at.y - 0.3, at.z, 6, 0.1, 0.2, 0xFFF2D0);
            this.move(Move.ANSWER, Stance.LUNGE);
         }
         return false;
      }
      if (this.mode == SPAR) {
         if (this.move == Move.OPEN && this.lesson == 3) {
            this.learned++;
            this.rest(20);
         }
         return false;
      }
      if (this.move == Move.SPARES) {
         return false;
      }
      return this.reallyHurt(source, amount * (this.opened() ? 1.5F : 1.0F));
   }

   private boolean opened() {
      return this.move == Move.REEL || this.move == Move.OPEN || this.move == Move.TIRED;
   }



   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDamage(LivingDamageEvent.Pre event) {
      if (!(event.getEntity() instanceof Chapter4Greer greer) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      float whole = greer.getMaxHealth(), most = Math.min(greer.opened() ? greer.part == 3 ? 0.03F : 0.04F : SHUT_MOST, greer.budget), least = greer.opened() ? 0.014F : 0.004F;
      if (greer.opened()) { // one opening is worth so much, however fast one strikes: three good parries do not end her
         most = Math.min(most, Math.max(0.004F, greer.opening));
      }
      float much = whole * Mth.clamp(event.getNewDamage() / whole, Math.min(least, most), most);
      if (event.getSource().getEntity() instanceof ServerPlayer one) {
         much /= com.huntercampaign.Ease.brings(one);
      }
      greer.budget -= much / whole;
      greer.opening -= much / whole;
      if (greer.getHealth() - much <= 1.0F && event.getSource().getEntity() instanceof ServerPlayer one) {
         much = Math.max(0.0F, greer.getHealth() - 1.0F);
         greer.beaten(one);
      }
      event.setNewDamage(much);
   }

   private void beaten(ServerPlayer one) {
      this.mode(DONE);
      this.setDeltaMovement(Vec3.ZERO);
      this.show(Stance.WIND); // she goes to lunge, and the back foot does not come
      this.moveAt = this.tickCount;
      Story.of(one).set("c4.beaten", "yes");
      one.removeAllEffects();
      one.clearFire();
   }

   boolean beaten() {
      return this.mode == DONE;
   }

   /** The burning floor is dealt with here, not by the block. */
   @SubscribeEvent
   public static void onHot(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof ServerPlayer one && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR)) {
         Chapter4Greer greer = of(one);
         if (greer != null && greer.mode == DUEL) {
            event.setCanceled(true);
         }
      }
   }

   /** Nobody dies at Greer's. The first time she stops her blade; after that one wakes at the edge of the floor, and the part reached is kept. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer one) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      Chapter4Greer greer = of(one);
      if (greer == null || greer.mode != DUEL) {
         return;
      }
      event.setCanceled(true);
      one.clearFire();
      one.fallDistance = 0.0F;
      one.setDeltaMovement(Vec3.ZERO);
      Story story = Story.of(one);
      if (story.get("c4.spared").isEmpty()) {
         story.set("c4.spared", "yes");
         one.setHealth(one.getMaxHealth() * 0.6F);
         greer.cool();
         greer.setDeltaMovement(Vec3.ZERO);
         greer.move(Move.SPARES, Stance.POINT);
         greer.turn(one.position(), 180.0F);
         greer.say(one, "c4_duel", "owed");
         return;
      }
      one.setHealth(one.getMaxHealth());
      one.removeAllEffects();
      Spots.Spot wake = Spots.get(one.serverLevel(), "yard.wake");
      if (wake != null) {
         one.teleportTo(wake.at().x, wake.at().y, wake.at().z);
      }
      int falls = story.number("c4.falls") + 1;
      story.set("c4.falls", String.valueOf(falls));
      greer.waits(one);
      Steps.fell(one, 30);
      com.huntercampaign.Ruddock.say(one, "Greer", "c4_duel", "again", 34);
      String by = story.get("c4.by");
      com.huntercampaign.Ruddock.say(one, "Tess", "c4_duel", falls <= 5 ? "fell" + falls : by.isEmpty() ? "fell5" : "by." + by, 120);
   }
}
