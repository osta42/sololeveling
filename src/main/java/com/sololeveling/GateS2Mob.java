package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What the crew of the Stilled Storm share: between two moves they stand still as a picture, and no hunter ever has more
 * than two warnings laid on them ({@link GateS2Fight#may}). The static helpers serve their captain too.
 */
public abstract class GateS2Mob extends FloorMob {
   /** How near a hunter wakes it. */
   double sense = 12.0;
   /** Ticks it still stands like a picture. */
   protected int still;
   /** The last blow of its own was turned aside. */
   protected boolean turned;

   protected GateS2Mob(EntityType<? extends GateS2Mob> type, Level level) {
      super(type, level);
   }

   protected GateS2Mob(EntityType<? extends GateS2Mob> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   protected final GateS2Fight storm() {
      return GateS2Fight.of(this.stage);
   }

   @Override
   protected double senses() {
      return this.sense;
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.turned = true;
   }

   /** The move is over: it stands as it is for a moment, and then does the next thing sooner than one thinks. */
   protected void rest(int gap) {
      this.done(gap);
      this.still = 8 + this.random.nextInt(9);
   }

   /** Begins an attack on this hunter, if they have not two warnings on them already. */
   protected boolean begin(int act, ServerPlayer hunter, int warning) {
      GateS2Fight storm = this.storm();
      if (storm != null && !storm.may(hunter, warning)) {
         this.gap = 8;
         return false;
      }
      this.prey(hunter);
      this.turned = false;
      this.act(act);
      return true;
   }

   @Override
   protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.still > 0) {
         this.still--;
         this.getNavigation().stop();
         return;
      }
      this.move(level, hunter, distance);
   }

   /** Awake and free to move: walk, or begin something. */
   protected abstract void move(ServerLevel level, ServerPlayer hunter, double distance);

   /** How much of a blow lands on it now. */
   protected float open(DamageSource source) {
      return 1.0F;
   }

   /** Under the twist of bursting dead, cracks show for a second where it will be. */
   @Override
   public void die(DamageSource source) {
      boolean was = this.isDeadOrDying() && !this.isRemoved() && !this.dead;
      super.die(source);
      GateStage stage = this.gate();
      if (was && stage != null && stage.twist == GateRoll.Twist.BURST_ON_DEATH) {
         stage.prop("star", stage.x(this.getX()), stage.y(this.getY()), stage.z(this.getZ()), this.random.nextInt(360), 0).passing(24);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, source.getEntity() instanceof ServerPlayer ? amount * this.open(source) : amount);
   }

   @Override
   public boolean causeFallDamage(float distance, float share, DamageSource source) {
      return false;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.fallDistance = 0.0F;
   }

   // ---------------------------------------------------------------- blows, for all of them

   /** A blow with a weapon, from {@code inner} out to {@code reach}: it can be parried. Returns how many it landed on. */
   static int blow(FloorMob mob, double inner, double reach, float arc, float power, double blocks, Consumer<ServerPlayer> then) {
      int hit = 0;
      for (ServerPlayer player : mob.hunters(reach + 6.0)) {
         double d = flat(mob.getX(), mob.getZ(), player);
         if (d >= inner && d <= reach + 0.4 && (d < 0.7 || mob.off(player) <= arc / 2.0F) && Math.abs(player.getY() - mob.getY()) < 4.0 && land(mob, player, power, blocks)) {
            hit++;
            if (then != null) {
               then.accept(player);
            }
         }
      }
      return hit;
   }

   /** One such blow on one hunter. */
   static boolean land(FloorMob mob, ServerPlayer player, float power, double blocks) {
      if (!Fight.hurt(player, mob.damageSources().mobAttack(mob), mob.power(power))) {
         return false;
      }
      if (blocks > 0.0) {
         Fight.throwBack(player, mob.getX(), mob.getZ(), blocks, 0.36);
      }
      return true;
   }

   /** Everyone in a lane before it. */
   static List<ServerPlayer> before(FloorMob mob, double reach, double half) {
      double a = Math.toRadians(mob.getYRot()), sx = -Math.sin(a), sz = Math.cos(a);
      List<ServerPlayer> all = new ArrayList<>();
      for (ServerPlayer player : mob.hunters(reach + 6.0)) {
         double dx = player.getX() - mob.getX(), dz = player.getZ() - mob.getZ(), along = dx * sx + dz * sz, side = Math.abs(dx * sz - dz * sx);
         if (along > -0.6 && along < reach + 0.3 && side < half + 0.3 && Math.abs(player.getY() - mob.getY()) < 3.0) {
            all.add(player);
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- warnings

   private static ParticleOptions dust(GateStage stage, double size) {
      // where the sky's own light is gone, warnings are half as bright again
      return new DustParticleOptions(Vec3.fromRGB24(GateS2Fight.ORANGE).toVector3f(), (float)(size * (stage != null && stage.twist == GateRoll.Twist.DARKNESS ? 1.5 : 1.0)));
   }

   private static void spot(GateStage stage, ParticleOptions dust, double x, double y, double z) {
      for (ServerPlayer player : java.util.List.copyOf(stage.level.players())) {
         if (player.distanceToSqr(x, y, z) < 80 * 80) {
            stage.level.sendParticles(player, dust, true, x, y, z, 1, 0, 0, 0, 0);
         }
      }
   }

   /** An orange ring on the ice, as wide as what lands there. World places. */
   static void ring(GateStage stage, double x, double y, double z, double radius, int points) {
      ParticleOptions dust = dust(stage, 1.5);
      double from = stage.level.random.nextDouble() * Math.PI;
      for (int i = 0; i < points; i++) {
         double a = from + Math.PI * 2 * i / points;
         spot(stage, dust, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius);
      }
   }

   /** Two orange lines, as far apart as what will come between them. World places. */
   static void lane(GateStage stage, Vec3 from, Vec3 to, double half, double size) {
      ParticleOptions dust = dust(stage, size);
      Vec3 d = to.subtract(from);
      double len = Math.max(0.1, d.length()), h = Math.max(0.01, d.horizontalDistance()), sx = -d.z / h * half, sz = d.x / h * half;
      for (double t = 0.5; t < len; t += 0.9) {
         Vec3 p = from.add(d.scale(t / len));
         spot(stage, dust, p.x + sx, p.y, p.z + sz);
         spot(stage, dust, p.x - sx, p.y, p.z - sz);
      }
   }

   /** An orange arc round a creature: what its blow will sweep. */
   static void arc(FloorMob mob, GateStage stage, double reach, float arc) {
      ParticleOptions dust = dust(stage, 1.5);
      for (float a = -arc / 2; a <= arc / 2; a += 9) {
         double r = Math.toRadians(mob.getYRot() + a);
         spot(stage, dust, mob.getX() - Math.sin(r) * reach, mob.getY() + 0.2, mob.getZ() + Math.cos(r) * reach);
      }
   }

   protected final GateStage gate() {
      return (GateStage)this.stage;
   }

   /** The lane before it, drawn every fourth tick. */
   protected final void warn(double reach, double half) {
      if (this.stage != null && this.age % 4 == 1) {
         Vec3 up = new Vec3(0, 0.2, 0);
         lane(this.gate(), this.position().add(up), this.ahead(reach).add(up), half, 1.5);
      }
   }
}
