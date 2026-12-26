package com.sololeveling;

import com.sololeveling.CitadelMoveKit.Move;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Moves more than one of the Citadel's creatures makes, each in its own colours, sounds and matter. */
final class CitadelMoveShared {
   private CitadelMoveShared() {
   }

   /** How a creature's moves look and sound, and the wound they leave. */
   record Style(int colour, Wounds.Kind wound, SoundEvent warn, SoundEvent hit, ParticleOptions dust, BlockState block) {
   }

   /** Reaches out, closes its hands, holds for a good second and throws. A parry as the hands close stops it. */
   static final class Grab extends Move {
      private final Style style;
      private final double blocks;
      private float yaw;
      private boolean held, tossed;
      private int after;

      Grab(Mob mob, ServerPlayer prey, Style style, double blocks) {
         super(mob, prey);
         this.style = style;
         this.blocks = blocks;
      }

      @Override
      boolean step(int age) {
         if (this.after > 0) {
            this.halt();
            return --this.after > 0;
         }
         if (this.held) {
            if (this.tossed || Holds.of(this.mob) == null) {
               // thrown, or a friend broke the hold: a moment to recover either way
               this.after = this.tossed ? 10 : 16;
               if (!this.tossed) {
                  this.sound(SoundEvents.SHIELD_BREAK, 0.8F, 0.7F);
               }
               return true;
            }
            this.halt();
            this.turn(this.yaw, 12.0F);
            if (age % 5 == 0) {
               this.puff(ParticleTypes.CRIT, this.prey.position().add(0.0, 1.0, 0.0), 6, 0.3, 0.1);
               this.sound(this.style.hit, 0.5F, 0.6F);
            }
            return true;
         }
         double reach = this.half() + 1.9;
         if (age < 16) {
            this.face(this.prey.position(), 20.0F);
            if (age == 0) {
               this.sound(this.style.warn, 1.6F, 0.7F);
            }
            if (age % 3 == 0) {
               this.fan(this.mob.getYRot(), reach + 1.4, 70.0, this.style.colour);
               this.puff(this.style.dust, this.hands(-0.5), 5, 0.4, 0.02);
            }
            if (CitadelMoveKit.flat(this.mob, this.prey) > reach) {
               this.push(this.to(this.prey.position()), 0.17);
            } else {
               this.halt();
            }
            return true;
         }
         if (age > 25) {
            this.halt();
            return age < 38;
         }
         Vec3 way = this.prey.position().subtract(this.mob.position());
         if (way.horizontalDistance() > this.half() + 0.9) {
            this.push(this.ahead(), 0.5);
         } else {
            this.halt();
         }
         if (way.horizontalDistance() <= reach && Math.abs(way.y) < 2.6 && this.to(this.prey.position()).dot(this.ahead()) > 0.4 && this.mob.hasLineOfSight(this.prey)) {
            this.halt();
            this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            if (!this.strike(this.prey, 0.6F, 0.0, null)) {
               this.after = 16;
               return true;
            }
            this.yaw = this.lane(this.blocks);
            this.held = Holds.seize(this.mob, this.prey, 26, this.half() + 0.7, Math.min(this.mob.getBbHeight() * 0.35, 1.4), player -> {
               this.tossed = true;
               this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
               this.sound(this.style.warn, 1.4F, 1.1F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
               Holds.toss(this.mob, player, this.free, this.power(1.1F));
            });
            if (!this.held) {
               Fight.throwBack(this.prey, this.mob.getX(), this.mob.getZ(), Fight.blocks(this.mob), 0.35);
               this.after = 12;
            }
         }
         return true;
      }
   }

   /** Tears something off the floor, holds it over its head and throws it, once or at one hunter after another. */
   static final class Boulder extends Move {
      private final Style style;
      private final BlockState what;
      private final float size, share;
      private final double radius;
      private int left, at;
      private Display shown;
      private Vec3 before;

      Boulder(Mob mob, ServerPlayer prey, Style style, BlockState what, float size, float share, double radius, int count) {
         super(mob, prey);
         this.style = style;
         this.what = what;
         this.size = size;
         this.share = share;
         this.radius = radius;
         this.left = count;
      }

      @Override
      boolean step(int age) {
         this.halt();
         int t = age - this.at;
         if (this.left == 0) {
            return t < 12;
         }
         this.face(this.prey.position(), 18.0F);
         int wind = this.at == 0 ? 22 : 15;
         Vec3 hands = this.hands(this.size * 0.6);
         if (t == 0) {
            Vec3 from = this.mob.position().add(this.ahead().scale(this.half() + 0.5));
            this.shown = this.show(this.what, this.size, from);
            this.dust(this.what, from, 25, 0.5);
            this.sound(this.what.getSoundType().getBreakSound(), 1.6F, 0.6F);
            this.sound(this.style.warn, 1.2F, 0.8F);
         }
         if (this.shown != null) {
            double up = Math.min(1.0, t / 10.0);
            this.shown.setPos(this.mob.position().add(this.ahead().scale(this.half() + 0.5)).lerp(hands, up));
         }
         Vec3 now = this.prey.position(), moved = this.before == null ? Vec3.ZERO : now.subtract(this.before).multiply(1.0, 0.0, 1.0);
         this.before = now;
         if (t % 3 == 0) {
            DeepBoss.circle(this.level, now.x, now.y + 0.15, now.z, this.radius, this.style.colour, (int)(this.radius * 7.0) + 4);
            this.dust(this.what, hands, 3, 0.3);
         }
         if (t < wind) {
            return true;
         }
         this.hide(this.shown);
         this.shown = null;
         this.left--;
         this.at = age + 1;
         if (this.mob.hasLineOfSight(this.prey)) {
            // a little ahead of a runner, never far
            Vec3 lead = moved.scale(7.0), aim = now.add(lead.length() > 2.5 ? lead.normalize().scale(2.5) : lead).add(0.0, 0.3, 0.0);
            this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
            boolean legend = CitadelSpoils.boss(this.mob);
            // a boss's own splash (see burst); the thing itself then does nothing
            Hurled thing = Fight.hurl(this.mob, hands, aim, this.what, this.size, legend ? 0.0F : this.power(this.share), this.radius, this.style.wound);
            if (legend) {
               thing.landed = at -> this.burst(at, 0.0, this.radius, this.share, Fight.blocks(this.mob), this.style.wound);
            }
            this.mark(aim.add(0.0, -0.3, 0.0), this.radius, Math.max(6, (int)(aim.subtract(hands).horizontalDistance() / 1.1)), 0.0F, 0.0, this.style.colour, null, null);
         }
         // the next one at somebody else, if there is somebody
         List<ServerPlayer> others = CitadelMoveKit.hunters(this.mob, 26.0);
         others.remove(this.prey);
         if (this.left > 0 && !others.isEmpty()) {
            this.prey = others.get(this.mob.getRandom().nextInt(others.size()));
            this.before = null;
         }
         return true;
      }
   }

   /** Crouches, leaps at where the hunter stood and comes down hard. */
   static final class Leap extends Move {
      private final Style style;
      private final int wind;
      private final double radius, blocks;
      private final float share;
      private final Consumer<Vec3> effect;
      private Vec3 aim;
      private int down;

      Leap(Mob mob, ServerPlayer prey, Style style, int wind, double radius, float share, double blocks, Consumer<Vec3> effect) {
         super(mob, prey);
         this.style = style;
         this.wind = wind;
         this.radius = radius;
         this.share = share;
         this.blocks = blocks;
         this.effect = effect;
      }

      @Override
      boolean step(int age) {
         if (this.down > 0) {
            this.halt();
            return --this.down > 0;
         }
         if (age < this.wind) {
            this.halt();
            this.face(this.prey.position(), 20.0F);
            if (age == 0) {
               this.sound(this.style.warn, 1.6F, 0.8F);
            }
            if (age % 3 == 0) {
               Vec3 at = this.prey.position();
               DeepBoss.circle(this.level, at.x, at.y + 0.15, at.z, this.radius, this.style.colour, (int)(this.radius * 7.0) + 4);
               this.puff(this.style.dust, this.mob.position().add(0.0, 0.3, 0.0), 8, this.half(), 0.03);
            }
            return true;
         }
         if (age == this.wind) {
            this.aim = CitadelMoveKit.toward(this.mob, this.prey.position(), 1.0, 1.5);
            if (this.aim == null) {
               this.aim = this.mob.position();
            }
            Fight.fling(this.mob, this.aim, 0.75);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.4F);
            this.dust(this.ground(), this.mob.position(), 30, this.half());
         }
         int air = age - this.wind;
         if (air % 3 == 0) {
            DeepBoss.circle(this.level, this.aim.x, this.aim.y + 0.15, this.aim.z, this.radius, this.style.colour, (int)(this.radius * 9.0) + 4);
            this.puff(this.style.dust, this.mob.position(), 4, 0.3, 0.02);
         }
         if (air > 5 && (this.mob.onGround() || air > 32)) {
            Vec3 at = this.mob.position();
            this.halt();
            this.dust(this.ground(), at.add(0.0, 0.2, 0.0), 50, this.radius * 0.5);
            this.sound(this.style.hit, 1.8F, 0.7F);
            Fx.ring(this.level, at.x, at.y + 0.2, at.z, this.style.colour);
            if (this.effect != null) {
               this.effect.accept(at);
            }
            this.burst(at, 0.0, this.radius, this.share, this.blocks, this.style.wound);
            this.down = 16;
         }
         return true;
      }
   }

   /** Draws back, then runs straight through. Whoever is in the way is struck once. */
   static final class Lunge extends Move {
      private final Style style;
      private final int wind;
      private final double longest, speed, blocks;
      private final float share;
      private Vec3 way;
      private double run, went;
      private int rest;

      Lunge(Mob mob, ServerPlayer prey, Style style, int wind, double longest, double speed, float share, double blocks) {
         super(mob, prey);
         this.style = style;
         this.wind = wind;
         this.longest = longest;
         this.speed = speed;
         this.share = share;
         this.blocks = blocks;
      }

      private double length() {
         Vec3 end = CitadelMoveKit.toward(this.mob, this.mob.position().add(this.ahead().scale(this.longest)), 0.6, 0.6);
         return end == null ? 0.6 : end.subtract(this.mob.position()).horizontalDistance();
      }

      @Override
      boolean step(int age) {
         if (this.rest > 0) {
            this.halt();
            return --this.rest > 0;
         }
         if (age < this.wind) {
            if (age < this.wind - 4) {
               this.face(this.prey.position(), 20.0F);
            }
            // a step back first, to be seen
            if (age > 2 && age < 8) {
               this.push(this.ahead().scale(-1.0), 0.09);
            } else {
               this.halt();
            }
            if (age == 0) {
               this.sound(this.style.warn, 1.4F, 1.0F);
            }
            if (age % 3 == 0) {
               this.lane(this.mob.position(), this.ahead(), this.length() + 1.0, this.half() + 0.5, this.style.colour);
               this.puff(this.style.dust, this.mob.position().add(0.0, 0.2, 0.0), 5, 0.3, 0.02);
            }
            return true;
         }
         if (this.way == null) {
            this.way = this.ahead();
            this.run = this.length();
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
         }
         if (this.went < this.run && this.push(this.way, Math.min(this.speed, this.run - this.went + 0.05))) {
            this.went += this.speed;
            this.puff(this.style.dust, this.mob.position().add(0.0, 0.8, 0.0), 4, 0.3, 0.02);
            if (this.swing(this.half() + 1.3, 150.0, this.share, this.blocks, this.style.wound) > 0) {
               this.sound(this.style.hit, 1.4F, 0.8F);
               this.sweep(this.half() + 1.3, 120.0, this.style.colour);
            }
         } else {
            this.halt();
            this.sweep(this.half() + 1.6, 130.0, this.style.colour);
            this.swing(this.half() + 1.8, 150.0, this.share, this.blocks, this.style.wound);
            this.rest = 14;
         }
         return true;
      }
   }

   /** Runs round to a hunter's back, then strikes once or twice and springs away. */
   static final class Flank extends Move {
      private final Style style;
      private final boolean twice;
      private int there = -1;
      private double side;

      Flank(Mob mob, ServerPlayer prey, Style style, boolean twice) {
         super(mob, prey);
         this.style = style;
         this.twice = twice;
         this.side = mob.getRandom().nextBoolean() ? 1.0 : -1.0;
      }

      @Override
      boolean step(int age) {
         if (this.there < 0) {
            Vec3 way = this.to(this.prey.position());
            this.face(this.prey.position(), 40.0F);
            if (age == 0) {
               this.sound(this.style.warn, 1.0F, 1.2F);
            }
            this.puff(this.style.dust, this.mob.position().add(0.0, 0.4, 0.0), 3, 0.2, 0.01);
            double away = CitadelMoveKit.flat(this.mob, this.prey), wish = this.half() + 1.8;
            boolean back = way.dot(Vec3.directionFromRotation(0.0F, this.prey.getYRot())) > 0.6 && away < wish + 1.0;
            Vec3 round = new Vec3(-way.z, 0.0, way.x).scale(this.side).add(way.scale(Math.clamp((away - wish) * 0.6, -0.8, 1.6))).normalize();
            if (back || age > 24) {
               this.there = age;
            } else if (!this.push(round, 0.42)) {
               // a wall or an edge: the other way round, or from here
               this.side = -this.side;
               if (age > 8) {
                  this.there = age;
               }
            }
            return true;
         }
         int t = age - this.there;
         double reach = this.half() + 2.3;
         if (t < 12) {
            this.halt();
            if (t < 9) {
               this.face(this.prey.position(), 15.0F);
            }
            if (t == 0) {
               this.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.2F, 0.7F);
            }
            if (t % 3 == 0) {
               this.fan(this.mob.getYRot(), reach, 110.0, this.style.colour);
            }
         } else if (t == 12 || t == 24 && this.twice) {
            this.struck.clear();
            this.push(this.ahead(), 0.3);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, t == 12 ? 1.1F : 0.8F);
            this.sweep(reach, 100.0, this.style.colour);
            // the first of two keeps them near for the second, which comes only once the game lets a second hit count
            this.swing(reach, 110.0, this.twice && t == 12 ? 0.6F : 1.0F, this.twice && t == 12 ? 0.8 : Fight.blocks(this.mob), this.style.wound);
         } else if (this.twice && t < 24) {
            this.halt();
            this.face(this.prey.position(), 12.0F);
            if (t % 3 == 0) {
               this.fan(this.mob.getYRot(), reach, 110.0, this.style.colour);
            }
         } else {
            int gone = t - (this.twice ? 24 : 12);
            if (gone > 2 && gone < 9) {
               this.push(this.to(this.prey.position()).scale(-1.0), 0.42);
            } else {
               this.halt();
            }
            return gone < 13;
         }
         return true;
      }
   }

   /** Wheels round on whoever will not leave its back. */
   static final class Back extends Move {
      private final Style style;
      private final double blocks;

      Back(Mob mob, ServerPlayer prey, Style style) {
         super(mob, prey);
         this.style = style;
         this.blocks = Fight.blocks(mob) + 1.0;
         CitadelMoveKit.answered(mob);
      }

      @Override
      boolean step(int age) {
         this.halt();
         double reach = this.half() + 3.4;
         if (age < 14) {
            if (age == 0) {
               this.sound(this.style.warn, 1.6F, 1.2F);
            }
            if (age % 3 == 0) {
               this.fan(this.mob.getYRot() + 180.0F, reach, 200.0, this.style.colour);
               this.puff(this.style.dust, this.mob.position().subtract(this.ahead().scale(this.half() + 0.6)).add(0.0, 0.3, 0.0), 8, 0.4, 0.03);
            }
         } else if (age < 18) {
            this.face(this.prey.position(), 50.0F);
         } else if (age == 18) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
            this.sound(this.style.hit, 1.4F, 0.9F);
            this.sweep(reach, 200.0, this.style.colour);
            this.puff(this.style.dust, this.mob.position().add(this.ahead().scale(reach * 0.6)).add(0.0, 0.8, 0.0), 25, 0.9, 0.08);
            this.swing(reach, 210.0, 1.0F, this.blocks, this.style.wound);
         }
         return age < 30;
      }
   }

   /** Things thrown side by side: bones, shards, axes. Each volley strikes a hunter once. */
   static final class Volley extends Move {
      private final Style style;
      private final ItemStack what;
      private final int count, wind;
      private final double apart, speed, gravity;
      private final float size, spin;
      private int volleys, at;
      private Display shown;

      Volley(Mob mob, ServerPlayer prey, Style style, ItemStack what, float size, int count, double apart, double speed, double gravity, float spin, int wind, int volleys) {
         super(mob, prey);
         this.style = style;
         this.what = what;
         this.size = size;
         this.count = count;
         this.apart = apart;
         this.speed = speed;
         this.gravity = gravity;
         this.spin = spin;
         this.wind = wind;
         this.volleys = volleys;
      }

      @Override
      boolean step(int age) {
         int t = age - this.at;
         if (this.volleys == 0) {
            this.halt();
            return t < 10;
         }
         this.face(this.prey.position(), t < this.wind - 3 ? 25.0F : 0.0F);
         // out of reach first
         if (t < 8 && CitadelMoveKit.flat(this.mob, this.prey) < 7.0) {
            this.push(this.to(this.prey.position()).scale(-1.0), 0.38);
         } else {
            this.halt();
         }
         Vec3 hand = this.hands(0.2);
         if (t == 0) {
            this.sound(this.style.warn, 1.4F, 0.9F);
            this.shown = this.show(this.what, this.size * 1.2F, hand);
         }
         if (this.shown != null) {
            this.shown.setPos(hand);
         }
         if (t % 3 == 0) {
            for (int i = 0; i < this.count; i++) {
               this.lane(this.mob.position(), Vec3.directionFromRotation(0.0F, this.mob.getYRot() + this.turn(i)), 9.0, 0.0, this.style.colour);
            }
         }
         if (t < this.wind) {
            return true;
         }
         this.hide(this.shown);
         this.shown = null;
         this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.3F, 0.9F);
         this.sound(this.style.hit, 1.0F, 1.2F);
         Vec3 from = this.mob.position().add(0.0, Math.min(this.mob.getEyeHeight(), 2.2), 0.0);
         Vec3 aim = this.prey.position().add(0.0, 1.0, 0.0).subtract(from);
         double far = Math.max(2.0, aim.horizontalDistance()), ticks = far / this.speed, rise = aim.y / ticks + this.gravity * ticks * 0.5;
         Set<UUID> hit = new HashSet<>();
         for (int i = 0; i < this.count; i++) {
            Vec3 way = Vec3.directionFromRotation(0.0F, this.mob.getYRot() + this.turn(i)).scale(this.speed);
            this.loose(this.what, this.size, from, new Vec3(way.x, rise, way.z), this.gravity, 26, 1.0F, Fight.blocks(this.mob), this.spin, false, this.style.wound, hit);
         }
         this.volleys--;
         this.at = age + 1;
         List<ServerPlayer> others = CitadelMoveKit.hunters(this.mob, 24.0);
         others.remove(this.prey);
         if (this.volleys > 0 && !others.isEmpty()) {
            this.prey = others.get(this.mob.getRandom().nextInt(others.size()));
         }
         return true;
      }

      private float turn(int i) {
         return (float)((i - (this.count - 1) * 0.5) * this.apart);
      }
   }

   /** Gone, and behind whoever stood back: the place glows first. */
   static final class Blink extends Move {
      private final Style style;
      private Vec3 there;

      Blink(Mob mob, ServerPlayer prey, Style style, Vec3 there) {
         super(mob, prey);
         this.style = style;
         this.there = there;
      }

      /** A free place behind a hunter that it can see them from, or null. */
      static Vec3 place(Mob mob, ServerPlayer prey) {
         for (double a : new double[] {0.0, 0.7, -0.7, 1.4, -1.4}) {
            Vec3 want = prey.position().add(Vec3.directionFromRotation(0.0F, prey.getYRot() + 180.0F + (float)Math.toDegrees(a)).scale(mob.getBbWidth() * 0.5 + 2.0));
            Vec3 at = CitadelMoveKit.stands(mob, want.x, want.y, want.z);
            if (at != null && Math.abs(at.y - mob.getY()) < 4.0 && mob.level().clip(new net.minecraft.world.level.ClipContext(at.add(0.0, 1.5, 0.0), prey.getEyePosition(),
               net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, mob)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
               return at;
            }
         }
         return null;
      }

      @Override
      boolean step(int age) {
         this.halt();
         if (age < 16) {
            if (age == 0) {
               this.sound(this.style.warn, 1.4F, 0.8F);
               this.sound(this.there, this.style.warn, 1.4F, 1.2F);
            }
            this.puff(this.style.dust, this.mob.position().add(0.0, this.mob.getBbHeight() * 0.5, 0.0), 8, 0.6, 0.1);
            this.puff(this.style.dust, this.there.add(0.0, 1.0, 0.0), 8, 0.5, 0.1);
            if (age % 3 == 0) {
               DeepBoss.circle(this.level, this.there.x, this.there.y + 0.15, this.there.z, this.half() + 0.4, this.style.colour, 14);
            }
            return true;
         }
         double reach = this.half() + 2.6;
         if (age == 16) {
            // somebody may have closed the place since
            Vec3 at = CitadelMoveKit.stands(this.mob, this.there.x, this.there.y, this.there.z);
            if (at == null) {
               return false;
            }
            this.mob.teleportTo(at.x, at.y, at.z);
            this.sound(SoundEvents.ENDERMAN_TELEPORT, 1.4F, 0.8F);
         }
         if (age < 30) {
            this.face(this.prey.position(), age < 26 ? 40.0F : 0.0F);
            if (age % 3 == 0) {
               this.fan(this.mob.getYRot(), reach, 140.0, this.style.colour);
            }
         } else if (age == 30) {
            this.sound(this.style.hit, 1.5F, 0.8F);
            this.sweep(reach, 140.0, this.style.colour);
            this.swing(reach, 140.0, 1.0F, Fight.blocks(this.mob), this.style.wound);
         }
         return age < 42;
      }
   }

   /** Two long sweeps, one after the other, and a step back into the line. */
   static final class Combination extends Move {
      private final Style style;

      Combination(Mob mob, ServerPlayer prey, Style style) {
         super(mob, prey);
         this.style = style;
      }

      @Override
      boolean step(int age) {
         double reach = this.half() + 2.5;
         if (age == 14 || age == 27) {
            this.struck.clear();
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, age == 14 ? 0.8F : 0.6F);
            this.sound(this.style.hit, 0.8F, 1.0F);
            this.sweep(reach, 150.0, this.style.colour);
            this.swing(reach, 150.0, 1.0F, age == 14 ? 1.0 : Fight.blocks(this.mob) + 1.0, age == 27 ? this.style.wound : null);
            return true;
         }
         if (age < 27) {
            if (age == 0) {
               this.sound(this.style.warn, 1.2F, 0.9F);
            }
            this.face(this.prey.position(), age < 11 || age > 15 && age < 24 ? 18.0F : 0.0F);
            if (age % 3 == 0) {
               this.fan(this.mob.getYRot(), reach, 150.0, this.style.colour);
            }
            // it presses on between the two
            if (age > 15 && age < 21 && CitadelMoveKit.flat(this.mob, this.prey) > this.half() + 1.2) {
               this.push(this.ahead(), 0.32);
            } else {
               this.halt();
            }
            return true;
         }
         if (age > 31 && age < 39) {
            this.face(this.prey.position(), 20.0F);
            this.push(this.to(this.prey.position()).scale(-1.0), 0.4);
         } else {
            this.halt();
         }
         return age < 44;
      }
   }

   /** Breaks out of the floor in a line towards a hunter, one place after another. */
   static final class Wave extends Move {
      private final Style style;
      private final float share;
      private final int count;
      private final boolean twice;
      private Vec3 way;

      Wave(Mob mob, ServerPlayer prey, Style style, float share, int count, boolean twice) {
         super(mob, prey);
         this.style = style;
         this.share = share;
         this.count = count;
         this.twice = twice;
      }

      @Override
      boolean step(int age) {
         this.halt();
         if (age < 18) {
            if (age < 14) {
               this.face(this.prey.position(), 18.0F);
            }
            if (age == 0) {
               this.sound(this.style.warn, 1.6F, 0.7F);
            }
            if (age % 3 == 0) {
               this.lane(this.mob.position(), this.ahead(), this.half() + this.count * 1.9, 1.7, this.style.colour);
               this.puff(this.style.dust, this.hands(0.0), 6, 0.4, 0.03);
            }
            return true;
         }
         if (age == 18 || age == 40 && this.twice) {
            if (age == 40) {
               // again, from the side, at somebody else if there is one
               List<ServerPlayer> others = CitadelMoveKit.hunters(this.mob, 24.0);
               others.remove(this.prey);
               if (!others.isEmpty()) {
                  this.prey = others.get(0);
               }
               this.face(this.prey.position(), 180.0F);
            }
            this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.sound(this.style.hit, 1.8F, 0.6F);
            this.way = this.ahead();
            Vec3 before = this.mob.position();
            for (int i = 0; i < this.count; i++) {
               Vec3 want = this.mob.position().add(this.way.scale(this.half() + 1.0 + i * 1.9)), at = CitadelMoveKit.floor(this.mob, want.x, before.y, want.z);
               if (at == null || !CitadelMoveRooms.allows(this.mob, at.x, at.z) || this.level.clip(new net.minecraft.world.level.ClipContext(before.add(0.0, 1.0, 0.0), at.add(0.0, 1.0, 0.0),
                  net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this.mob)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
                  break;
               }
               before = at;
               this.mark(at, 1.7, 12 + i * 2, this.share, Fight.blocks(this.mob) * 0.7, this.style.colour, i % 2 == 0 ? this.style.wound : null, done -> rise(this, this.style, done));
            }
         }
         return age < (this.twice ? 62 : 44);
      }
   }

   /** What stands up out of the floor for a moment where something breaks through. */
   private static void rise(Move move, Style style, Vec3 at) {
      if (style.block != null) {
         move.show(style.block, 1.3F, at.add(0.0, 0.5, 0.0));
         move.dust(style.block, at.add(0.0, 0.3, 0.0), 20, 0.5);
      }
      move.puff(style.dust, at.add(0.0, 0.8, 0.0), 12, 0.4, 0.05);
      move.sound(at, style.hit, 0.8F, 1.0F);
   }

   /** Comes down on, or up under, everyone who stands back; again and again where they are by then. */
   static final class Rain extends Move {
      private static final int WARN = 20;

      private static final class Drop {
         Display shown;
         Vec3 from, to;
         int left;
      }

      private final Style style;
      private final ItemStack what;
      private final int times, every;
      private final double radius;
      private final float share;
      private final List<Drop> drops = new ArrayList<>();

      /** With {@code what} it falls from above, with null it comes up from below. */
      Rain(Mob mob, ServerPlayer prey, Style style, ItemStack what, int times, int every, double radius, float share) {
         super(mob, prey);
         this.style = style;
         this.what = what;
         this.times = times;
         this.every = every;
         this.radius = radius;
         this.share = share;
      }

      @Override
      boolean step(int age) {
         this.halt();
         this.face(this.prey.position(), 12.0F);
         if (age == 0) {
            this.sound(this.style.warn, 1.8F, 0.8F);
         }
         if (age < 14 || age % 6 == 0) {
            this.puff(this.style.dust, this.hands(0.4), 5, 0.4, 0.04);
         }
         int n = age - 8;
         if (n >= 0 && n % this.every == 0 && n / this.every < this.times) {
            this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            boolean any = false;
            for (ServerPlayer player : CitadelMoveKit.hunters(this.mob, 26.0)) {
               if (player == this.prey || CitadelMoveKit.flat(this.mob, player) > 7.0) {
                  any |= this.on(player);
               }
            }
            if (any) {
               this.sound(this.style.warn, 0.8F, 1.3F);
            }
         }
         for (Drop drop : List.copyOf(this.drops)) {
            drop.left--;
            if (drop.left <= 0) {
               this.hide(drop.shown);
               this.drops.remove(drop);
            } else if (drop.left <= 7) {
               drop.shown.setPos(drop.from.lerp(drop.to, 1.0 - drop.left / 8.0));
            }
         }
         return age < 8 + this.every * (this.times - 1) + WARN + 8;
      }

      private boolean on(ServerPlayer player) {
         Vec3 at = CitadelMoveKit.floor(this.mob, player.getX(), player.getY(), player.getZ());
         if (at == null) {
            return false;
         }
         this.mark(at, this.radius, WARN, this.share, Fight.blocks(this.mob) * 0.7, this.style.colour, this.style.wound, done -> {
            if (this.what == null) {
               rise(this, this.style, done);
            } else {
               this.puff(this.style.dust, done.add(0.0, 0.5, 0.0), 20, 0.6, 0.08);
               this.sound(done, this.style.hit, 1.0F, 0.9F);
            }
         });
         if (this.what != null) {
            Drop drop = new Drop();
            Vec3 low = at.add(0.0, 1.0, 0.0), high = at.add(0.0, 7.0, 0.0);
            var roof = this.level.clip(new net.minecraft.world.level.ClipContext(low, high, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this.mob));
            drop.from = roof.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? high : roof.getLocation().add(0.0, -0.4, 0.0);
            drop.to = at.add(0.0, 0.6, 0.0);
            drop.left = WARN;
            drop.shown = this.show(this.what, 1.5F, drop.from);
            drop.shown.setXRot(90.0F);
            this.drops.add(drop);
         }
         return true;
      }
   }

   /** Strikes the floor: a wide blow round it, then one ring after another going out. Jump them, or stand between. */
   static final class Rings extends Move {
      private final Style style;
      private final double first;
      private final int more;
      private final float share;

      Rings(Mob mob, ServerPlayer prey, Style style, double first, int more, float share) {
         super(mob, prey);
         this.style = style;
         this.first = first;
         this.more = more;
         this.share = share;
      }

      @Override
      boolean step(int age) {
         this.halt();
         if (age == 0) {
            this.sound(this.style.warn, 1.8F, 0.6F);
            Vec3 at = this.mob.position();
            this.mark(at, this.first, 22, this.share, Fight.blocks(this.mob), this.style.colour, this.style.wound, done -> {
               this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
               this.sound(this.style.hit, 2.0F, 0.6F);
               this.dust(this.ground(), done.add(0.0, 0.3, 0.0), 60, this.first * 0.5);
               this.puff(this.style.dust, done.add(0.0, 0.6, 0.0), 40, this.first * 0.4, 0.1);
            });
         }
         if (age < 20) {
            this.face(this.prey.position(), 10.0F);
            this.puff(this.style.dust, this.hands(0.2), 4, 0.5, 0.02);
         }
         // each ring's own warning begins only as the one before it lands, so that they can be told apart
         int n = (age - 22) / 13;
         if (age >= 22 && (age - 22) % 13 == 0 && n < this.more) {
            double inner = this.first + 0.4 + n * 2.8;
            this.ring(this.mob.position(), inner, inner + 2.4, 13, this.share * 0.75F, Fight.blocks(this.mob) * 0.6, this.style.colour, null, done -> {
               this.sound(this.style.hit, 1.2F, 1.0F);
               for (int i = 0; i < 16; i++) {
                  double a = Math.PI * i / 8.0;
                  this.puff(this.style.dust, done.add(Math.cos(a) * (inner + 1.2), 0.5, Math.sin(a) * (inner + 1.2)), 4, 0.3, 0.05);
               }
            });
         }
         return age < 34 + this.more * 13;
      }
   }
}
