package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The second man at the anvil, begun and given up: no head, a sledge for one arm and an uncut plate for the other, which he holds before the others. */
public final class GateS1Striker extends GateS1Thing {
   public static final int PLATE = FIRST, SLEDGE = FIRST + 1, RUN = FIRST + 2, ANSWER = FIRST + 3;
   /** The plate is up; he is the First Striker, who stands where a guest should. */
   public static final int GUARD = 2, FIRST_ONE = 3;
   private static final ResourceLocation MORE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gs1_first");
   private final Set<UUID> hit = new HashSet<>();
   private float stopped;
   private long up, sledge, run;
   private int runs, last = -1;
   private boolean answer, struck;

   public GateS1Striker(EntityType<? extends GateS1Striker> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   @Override
   public String shape() {
      return "striker";
   }

   @Override
   protected boolean elite() {
      return true;
   }

   @Override
   public float scale() {
      return this.flag(FIRST_ONE) ? 1.3F : 1.0F;
   }

   @Override
   protected int waking() {
      return 34;
   }

   @Override
   protected int dying() {
      return 50;
   }

   @Override
   protected boolean kicks() {
      return true;
   }

   /** Twice the health, a third larger, and his run comes twice. */
   void first() {
      this.flag(FIRST_ONE, true);
      var health = this.getAttribute(Attributes.MAX_HEALTH);
      if (health != null && health.getModifier(MORE) == null) {
         health.addPermanentModifier(new AttributeModifier(MORE, 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         this.setHealth(this.getMaxHealth());
      }
      this.setCustomName(Component.translatable("gates1.guest"));
   }

   @Override
   protected void woken(ServerLevel level) {
      super.woken(level);
      this.sound(SoundEvents.ANVIL_LAND, 1.2F, 0.5F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.asleep() || !this.isAlive()) {
         return;
      }
      long now = level.getGameTime();
      boolean can = now >= this.up && !this.hot() && this.act() != SLEDGE && this.act() != OPEN && this.act() != QUENCHED && this.act() != REEL && this.act() != WAKE;
      if (this.flag(GUARD) != can) {
         this.flag(GUARD, can);
      }
      if (this.tickCount % 14 == 0 && this.walkAnimation.speed() > 0.15F) {
         this.sound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 0.6F);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      GateS1Thing ward = distance < 7.0 ? null : this.friend(16.0, m -> m instanceof GateS1Wheeze || m instanceof GateS1Riveter);
      if (ward != null && this.gap > 0) {
         // between them and those he covers
         Vec3 way = hunter.position().subtract(ward.position()).multiply(1, 0, 1).normalize().scale(3.0).add(ward.position());
         if (way.distanceToSqr(this.position()) > 2.5 && this.ground(way.x, way.z)) {
            if (this.tickCount % 8 == 0) {
               this.getNavigation().moveTo(way.x, way.y, way.z, 1.2);
            }
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 8.0F);
         }
      } else {
         this.stalk(hunter, 3.0, 1.0);
      }
      if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
         return;
      }
      if (now > this.run && distance > 7.0 && distance < 22.0 && this.hasLineOfSight(hunter)) {
         this.run = now + 200;
         this.runs = this.flag(FIRST_ONE) ? 2 : 1;
         this.act(RUN);
      } else if (distance < 4.4) {
         if (this.last != SLEDGE && now > this.sledge) {
            this.sledge = now + 70;
            this.act(SLEDGE);
         } else {
            this.act(PLATE);
         }
         this.last = this.act();
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      float power = this.flag(FIRST_ONE) ? 1.15F : 1.0F;
      switch (act) {
         case PLATE -> {
            this.turnTo(hunter, 9);
            if (this.age == 14) {
               this.lunge(0.3, 0.0);
               this.sound(SoundEvents.ANVIL_PLACE, 1.0F, 0.6F);
               this.cut(3.6, 90.0F, 0.6F * power, 5.0, null);
            }
            if (this.act() == PLATE && this.age >= 28) {
               this.over(40);
            }
         }
         case SLEDGE -> {
            this.turnTo(hunter, 14);
            if (this.age == 15) {
               Vec3 to = this.ahead(4.0);
               this.smash(to.x, this.getY(), to.z, 3.0 / WIDER, 11, 1.5F * power, 5.0, Wounds.Kind.DENT, () -> {
                  this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
                  level.sendParticles(ParticleTypes.LAVA, to.x, to.y + 0.4, to.z, 10, 0.8, 0.2, 0.8, 0.1);
                  // it sticks
                  this.soft(60);
               });
            }
            if (this.age == 4) {
               this.sound(SoundEvents.IRON_GOLEM_HURT, 1.0F, 0.5F);
            }
            if (this.age >= 72) {
               this.over(15);
            }
         }
         case RUN -> this.running(level, hunter, power);
         case ANSWER -> {
            this.turnTo(hunter, 12);
            if (this.age == 16) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.5F);
               this.cut(3.4, 200.0F, 0.7F * power, 5.0, null);
            }
            if (this.act() == ANSWER && this.age >= 30) {
               this.done(50);
            }
         }
         default -> this.done(20);
      }
   }

   private void turnTo(ServerPlayer hunter, int until) {
      if (hunter != null && this.age < until) {
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
      }
   }

   private void running(ServerLevel level, ServerPlayer hunter, float power) {
      this.turnTo(hunter, 19);
      if (this.age == 1) {
         this.hit.clear();
         this.struck = false;
      }
      if (this.age < 24) {
         if (this.age % 7 == 2) {
            this.sound(SoundEvents.GRINDSTONE_USE, 1.2F, 0.5F);
         }
         if (this.age % 3 == 1) {
            lane(level, this.position(), this.getYRot(), 22.0, 2.0, PALE);
         }
         return;
      }
      if (this.age < 56) {
         boolean on = this.dash(0.7);
         for (ServerPlayer player : this.hunters(6.0)) {
            if (flat(this.getX(), this.getZ(), player) < 2.7 && this.off(player) < 80.0F && Math.abs(player.getY() - this.getY()) < 3.0 && this.hit.add(player.getUUID())) {
               if (this.blow(player, 1.3F * power, 7.0, null)) {
                  this.struck = true;
               }
               if (this.act() != RUN) {
                  return;
               }
            }
         }
         if (this.age % 5 == 0) {
            this.sound(SoundEvents.IRON_GOLEM_STEP, 1.4F, 0.5F);
         }
         if (on) {
            return;
         }
         if (this.horizontalCollision && this.age > 26) {
            // into iron
            this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.6F);
            Vec3 at = this.ahead(1.6);
            Fx.shards(level, at.x, at.y + 2.0, at.z, 26, 0.6, 0.5, 0xFFC070);
            this.open(50, true);
            return;
         }
      }
      if (--this.runs > 0) {
         this.act(RUN);
      } else {
         this.over(this.struck ? 30 : 45);
      }
   }

   /** A blow is over: if it was parried he answers first. */
   private void over(int gap) {
      if (this.answer) {
         this.answer = false;
         this.act(ANSWER);
      } else {
         this.done(gap);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == ANSWER) {
         this.drop();
         this.open(45, true);
      } else if (this.act() != OPEN) {
         this.answer = true;
      }
   }

   private void drop() {
      this.stopped = 0.0F;
      this.up = this.level().getGameTime() + 200;
      this.flag(GUARD, false);
      this.sound(SoundEvents.SHIELD_BREAK, 1.2F, 0.5F);
   }

   /** From before him, three tenths while the plate is up; what it stops wears it down. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && this.flag(GUARD) && !this.asleep() && source.getEntity() instanceof ServerPlayer player && this.off(player) <= 80.0F) {
         this.stopped += Math.min(amount, this.getMaxHealth()) * 0.7F;
         amount *= 0.3F;
         this.sound(SoundEvents.SHIELD_BLOCK, 0.9F, 0.6F);
         if (this.stopped >= this.getMaxHealth() * 0.15F) {
            this.drop();
         }
      }
      return super.hurt(source, amount);
   }

   /** On his knees, the plate held out, he goes cold, and stays. */
   @Override
   public void die(DamageSource source) {
      boolean before = this.dead;
      super.die(source);
      if (!before && this.dead && this.stage != null && !this.level().isClientSide) {
         double x = this.stage.x(this.getX()), y = this.stage.y(this.getY()), z = this.stage.z(this.getZ());
         float yaw = this.getYRot(), size = this.scale();
         this.stage.after(this.dying(), () -> this.stage.prop("striker", x, y, z, yaw, 0).size(size));
      }
   }
}
