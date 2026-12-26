package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * The beat of floor 6, one clock on the server for all that keeps its time: the pistons, the vents, every machine's blow,
 * the sound. Each beat has two strokes, lub from the west and dub from the east. Every lub is told to the hall's art by
 * its prop: {@link #state} says which step, which beat of four and which vents are hot, and {@code since} counts from
 * the lub. So what is seen is what hits.
 */
public final class Floor06Pump {
   /** Ticks of a beat, from its lub to its dub, and of a light blow's warning, at each step. */
   public static final int[] BEAT = {40, 34, 28, 24, 20}, DUB = {10, 9, 9, 8, 8}, LIGHT = {20, 17, 14, 12, 12};
   /** How the pumps go: with the beat, wild after the last machine, stuck, and taken up again. */
   public static final int RUN = 0, WILD = 1, STILL = 2, AGAIN = 3;
   public static final int WILD_BEAT = 10;
   /** Ticks after a lub that the machines' valves stand open. */
   public static final int OPEN = 10;
   private static final double VENT = 1.9;
   private static final int WARM = 0xFF9A3C;

   private final FloorStage stage;
   private final FloorProp hall;
   private final int machines;
   private long began;
   private int step, beat, mode;
   private int hot, lastWest, lastEast;
   boolean vents;
   private final long[] shut = new long[2], cool = new long[2];
   /** For each hunter, the tick a Turncock's blow lands on them: no second one takes the same. */
   private final Map<UUID, Long> claimed = new HashMap<>();

   Floor06Pump(FloorStage stage, FloorProp hall, int machines) {
      this.stage = stage;
      this.hall = hall;
      this.machines = machines;
      this.began = this.now();
      this.tell();
   }

   private long now() {
      return this.stage.level.getGameTime();
   }

   // ---------------------------------------------------------------- what the state says

   private void tell() {
      this.hall.state(this.step | (this.beat & 3) << 3 | this.mode << 5 | this.hot << 7 | (this.stage.won ? 1 << 21 : 0));
   }

   public static int step(int state) {
      return Math.min(4, state & 7);
   }

   public static int count(int state) {
      return state >> 3 & 3;
   }

   public static int mode(int state) {
      return state >> 5 & 3;
   }

   public static int hot(int state) {
      return state >> 7 & 0x3FFF;
   }

   // ---------------------------------------------------------------- what the machines ask

   int period() {
      return this.mode == WILD ? WILD_BEAT : BEAT[this.step];
   }

   int step() {
      return this.step;
   }

   int light() {
      return LIGHT[this.step];
   }

   /** Ticks since the last lub. */
   long in() {
      return Math.floorMod(this.now() - this.began, (long)this.period());
   }

   /** This very tick is a lub. */
   boolean lub() {
      return this.in() == 0;
   }

   boolean dub() {
      return this.in() == DUB[this.step];
   }

   /** Whether a wind-up of this many ticks begun now ends on a lub. */
   boolean fits(int ticks) {
      return Math.floorMod(this.in() + ticks, (long)this.period()) == 0;
   }

   /** How much of this beat is over, from 0 at its lub. */
   float part() {
      return (float)this.in() / this.period();
   }

   /** Ticks since the last stroke of either kind. */
   long stroke() {
      long in = this.in();
      return in >= DUB[this.step] ? in - DUB[this.step] : in;
   }

   /** Valves stand open. */
   boolean open() {
      return this.in() <= OPEN;
   }

   /** Takes a hunter's next beat for one Turncock; false if another has it. */
   boolean claim(ServerPlayer hunter, int ticks) {
      long at = this.now() + ticks;
      Long had = this.claimed.get(hunter.getUUID());
      if (had != null && Math.abs(had - at) < 6) {
         return false;
      }
      this.claimed.put(hunter.getUUID(), at);
      return true;
   }

   int down() {
      return this.machines - this.stage.standing();
   }

   // ---------------------------------------------------------------- one tick

   void tick() {
      if (this.mode == STILL) {
         return;
      }
      long past = this.now() - this.began;
      if (past >= this.period()) {
         this.beatNow();
         past = 0;
      } else if (past == (this.mode == WILD ? 4 : DUB[this.step])) {
         this.stroke(false);
         if (!this.stage.won && (this.beat & 3) == 1) {
            this.blow(this.hot & 0x3F80);
         }
      }
      if (!this.stage.won && this.hot != 0 && past % 4 == 0) {
         this.warn((int)past);
      }
      if (this.stage.age % 90 == 20 && this.mode != WILD) {
         this.stage.sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, -32, -5, -6, 2.2F, 0.5F);
         this.stage.sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 32, -5, -6, 2.2F, 0.6F);
         this.stage.sound(SoundEvents.CONDUIT_AMBIENT, 0, 4, -40, 2.4F, 0.5F);
      }
   }

   private void beatNow() {
      this.beat++;
      this.began = this.now();
      if (this.mode == AGAIN) {
         this.mode = RUN;
      }
      if (this.stage.won) {
         this.step = 0;
         this.hot = 0;
      } else {
         int down = this.down(), step = down >= 14 ? 4 : down >= 11 ? 3 : down >= 6 ? 2 : down >= 3 ? 1 : 0;
         if (step > this.step) {
            this.step = step;
            this.stage.sound(SoundEvents.ANVIL_LAND, 0, 16, -6, 2.5F, 0.5F);
            this.stage.sound(SoundEvents.GRINDSTONE_USE, 0, 20, -6, 3.0F, 0.6F);
         }
         switch (this.beat & 3) {
            case 0 -> this.hot = this.lastEast = this.choose(1, this.lastEast);
            case 2 -> this.hot = this.lastWest = this.choose(0, this.lastWest);
            case 3 -> this.blow(this.hot & 0x7F);
            default -> {
            }
         }
      }
      this.tell();
      this.stroke(true);
   }

   /** One stroke: west and deep, or east and lighter. The hunter hears the pump, and the beat itself close by. */
   private void stroke(boolean lub) {
      float loud = this.mode == WILD ? 1.6F : 1.0F + 0.12F * this.step;
      int x = lub ? -32 : 32;
      this.stage.sound(SoundEvents.WARDEN_HEARTBEAT, x, 6, -6, 5.0F * loud, lub ? 0.6F : 0.8F);
      if (lub) {
         this.stage.sound(SoundEvents.PISTON_CONTRACT, x, 8, -6, 3.0F * loud, 0.5F);
      } else {
         this.stage.sound(SoundEvents.HEAVY_CORE_PLACE, x, 8, -6, 3.0F * loud, 0.6F);
      }
      this.everyone(SoundEvents.WARDEN_HEARTBEAT, 0.35F * loud, lub ? 0.62F : 0.82F);
      if (lub && this.stage.won && this.mode == RUN) {
         // it answers from below for as long as they stay
         this.everyone(SoundEvents.WARDEN_HEARTBEAT, 0.8F, 0.5F);
      }
   }

   private void everyone(SoundEvent sound, float volume, float pitch) {
      for (ServerPlayer player : this.stage.everyone()) {
         player.playNotifySound(sound, SoundSource.HOSTILE, volume, pitch);
      }
   }

   // ---------------------------------------------------------------- the vents

   /** The two of a side nearest to hunters, never one that blew last time. */
   private int choose(int side, int last) {
      if (!this.vents || this.now() < this.shut[side]) {
         return 0;
      }
      List<Integer> all = new ArrayList<>();
      for (int i = side * 7; i < side * 7 + 7; i++) {
         if ((last & 1 << i) == 0 && this.near(i) < 24.0) {
            all.add(i);
         }
      }
      all.sort(Comparator.comparingDouble(this::near));
      int chosen = 0;
      for (int i = 0; i < Math.min(2, all.size()); i++) {
         chosen |= 1 << all.get(i);
      }
      return chosen;
   }

   private double near(int vent) {
      double[] v = Floor06Shapes.VENTS[vent];
      double best = 1e9;
      for (ServerPlayer player : this.stage.hunters()) {
         best = Math.min(best, Math.hypot(this.stage.x(player.getX()) - v[0], this.stage.z(player.getZ()) - v[2]));
      }
      return best;
   }

   private void warn(int past) {
      int count = this.beat & 3;
      // the east is hot from one dub to the next, the west from one lub to the next
      int now = count == 2 ? this.hot & 0x7F : count == 0 && past >= DUB[this.step] || count == 1 && past < DUB[this.step] ? this.hot & 0x3F80 : 0;
      boolean first = count == 2 && past == 0 || count == 0 && past - DUB[this.step] >= 0 && past - DUB[this.step] < 4;
      for (int i = 0; i < 14; i++) {
         if ((now & 1 << i) != 0) {
            Vec3 at = this.vent(i);
            DeepBoss.circle(this.stage.level, at.x, at.y + 0.15, at.z, VENT + 0.1, WARM, 18);
            this.stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 3, 0.7, 0.05, 0.7, 0.02);
            if (first) {
               this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.3F, 0.7F);
            }
         }
      }
   }

   Vec3 vent(int i) {
      double[] v = Floor06Shapes.VENTS[i];
      return this.stage.world(v[0], v[1], v[2]);
   }

   private void blow(int which) {
      for (int i = 0; i < 14; i++) {
         if ((which & 1 << i) != 0) {
            Vec3 at = this.vent(i);
            this.steam(at, true);
            for (ServerPlayer player : this.stage.hunters()) {
               if (over(at, player.position())) {
                  this.stage.hurt(player, 0.10F);
                  // straight up: a vent never throws anyone into a tank
                  player.setDeltaMovement(0.0, 0.78, 0.0);
                  player.hurtMarked = true;
               }
            }
            this.scald(at);
         }
      }
   }

   private static boolean over(Vec3 vent, Vec3 one) {
      return Math.hypot(one.x - vent.x, one.z - vent.z) <= VENT + 0.3 && one.y > vent.y - 0.6 && one.y < vent.y + 5.0;
   }

   /** Steam hurts machines too. */
   void scald(Vec3 at) {
      for (int group = 0; group <= 6; group++) {
         for (FloorMob mob : this.stage.group(group)) {
            if (mob instanceof Floor06Machines.Machine one && !one.asleep() && over(at, one.position())) {
               this.stage.hurt(one, 0.15F);
               one.jolt();
            }
         }
      }
   }

   /** A column of steam seven high; without force it is only a sigh. */
   void steam(Vec3 at, boolean force) {
      var level = this.stage.level;
      for (int k = 0; k < (force ? 34 : 6); k++) {
         double a = k * 2.4, r = 0.9 * Math.sqrt(Sculpt.hash(k, 3, 6));
         level.sendParticles(k % 5 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD, at.x + Math.cos(a) * r, at.y + 0.2 + (force ? k * 0.12 : 0), at.z + Math.sin(a) * r, 0, 0.0, 1.0, 0.0,
            force && k % 5 != 0 ? 0.55 + 0.3 * Sculpt.hash(k, 1, 6) : 0.09);
      }
      if (force) {
         Fx.ring(level, at.x, at.y + 0.2, at.z, WARM);
         Fx.shards(level, at.x, at.y + 0.6, at.z, 14, 0.7, 0.4, 0xC090FF);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 1.8F, 0.6F);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.4F, 0.5F);
      }
   }

   /** A hunter turns a side's valve wheel. */
   void shut(int side, FloorProp wheel, ServerPlayer hunter) {
      long now = this.now();
      if (this.stage.won) {
         return;
      }
      if (now < this.cool[side]) {
         hunter.displayClientMessage(Component.translatable(now < this.shut[side] ? "floor06.valve.shut" : "floor06.valve.hot"), true);
         return;
      }
      int beats = this.period();
      this.shut[side] = now + 12L * beats;
      this.cool[side] = now + 36L * beats;
      wheel.state(1);
      this.stage.after(12 * beats, () -> wheel.state(2));
      this.stage.after(36 * beats, () -> wheel.state(0));
      Vec3 at = wheel.position();
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.4F, 0.6F);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.4F, 0.5F);
      this.stage.say(side == 0 ? "valve.west" : "valve.east");
   }

   // ---------------------------------------------------------------- the moment

   /** Nothing holds the engine back: it races, sticks, and something far below gives it its time again. */
   void runaway() {
      this.mode = WILD;
      this.hot = 0;
      this.beatNow();
      for (int t = 6; t < 60; t += 9) {
         int at = t;
         this.stage.after(t, () -> {
            for (int i = 0; i < 14; i++) {
               this.steam(this.vent(i), false);
            }
            this.stage.sound(SoundEvents.CHAIN_PLACE, 0, 18, -6, 3.0F, 0.5F + at * 0.01F);
            this.stage.sound(SoundEvents.BREEZE_SLIDE, 0, 18, -6, 4.0F, 0.5F + at * 0.02F);
         });
      }
      this.stage.after(60, () -> {
         this.mode = STILL;
         this.tell();
         this.stage.sound(SoundEvents.ANVIL_LAND, 0, 12, -6, 6.0F, 0.5F);
         this.stage.sound(SoundEvents.IRON_DOOR_CLOSE, 0, 12, -6, 6.0F, 0.5F);
      });
      this.stage.after(150, () -> this.answer(false));
      this.stage.after(190, () -> this.answer(false));
      this.stage.after(230, () -> {
         this.answer(true);
         this.mode = AGAIN;
         this.beatNowAgain();
      });
   }

   private void beatNowAgain() {
      this.step = 0;
      this.beat++;
      this.began = this.now();
      this.tell();
      this.stroke(true);
   }

   /** One beat, from below. */
   private void answer(boolean last) {
      this.stage.sound(SoundEvents.WARDEN_HEARTBEAT, 0, -10, -40, 8.0F, 0.5F);
      this.everyone(SoundEvents.WARDEN_HEARTBEAT, 1.2F, 0.5F);
      for (ServerPlayer player : this.stage.everyone()) {
         this.stage.level.sendParticles(player, ParticleTypes.ASH, true, player.getX(), player.getY() + 6.0, player.getZ(), 60, 8.0, 2.0, 8.0, 0.0);
      }
      if (!last) {
         Vec3 at = this.stage.world(0, 3.2, -36);
         Fx.ring(this.stage.level, at.x, at.y, at.z, 0x8A48E0);
      }
   }
}
