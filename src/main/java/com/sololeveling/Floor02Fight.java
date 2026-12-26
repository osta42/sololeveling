package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** One fight on floor 2: its lamps, its curtains, its board, who wakes when, and the moment the lamps go out. */
final class Floor02Fight {
   /** What the hall's state holds: bits 0 to 12 the lamps of bays 2 to 14 that are out; then the dim lamp's bay, and what the shadows do. */
   static final int DIM = 13, STAND = 17, HEADS = 18, FLICKER = 19;
   /** What the board's state holds besides the shutters of the fifteen that are down. */
   static final int BLINK = 15, OVER = 16;
   /** A front curtain: shut, open, down, a hand growing on it, dark with the Sister behind it. */
   static final int SHUT = 0, OPEN = 1, FALLEN = 2, HAND = 3, DARK = 4;
   /** The great curtains: open, shut, shut with her shadow passing. */
   static final int DRAWN = 0, RUN = 1, SHADOW = 2;
   private static final Map<FloorStage, Floor02Fight> ALL = new StageMap<>();
   /** Ticks into the moment at which each lamp goes, from bay 14 south to bay 9 and then from 2 north; the kept one is left out. */
   private static final int[] NORTH = {20, 44, 66, 86, 104, 120};
   private static final int PATIENCE = 1800;

   /** One front curtain and whoever has to do with it. */
   static final class Front {
      final int bay, side;
      final double x, z;
      FloorProp cloth;
      final List<FloorProp> touch = new ArrayList<>();
      Floor02Mobs.Bedridden sleeper;

      Front(int bay, int north, int side) {
         this.bay = bay;
         this.side = side;
         this.x = side * Floor02Ward.FRONT;
         this.z = Floor02Hall.bed(bay, north);
      }

      int state() {
         return this.cloth.state();
      }

      boolean hangs() {
         return this.cloth.state() != FALLEN && this.cloth.state() != OPEN;
      }

      void set(int state) {
         this.cloth.state(state);
         if (state == FALLEN || state == OPEN) {
            // nothing is left to strike
            this.touch.forEach(FloorProp::discard);
            this.touch.clear();
         }
      }
   }

   private record Change(BlockPos at, BlockState to) {
   }

   final FloorStage stage;
   final List<Front> fronts = new ArrayList<>();
   /** Whom a Bedridden holds now. */
   final Map<UUID, Floor02Mobs.Bedridden> held = new HashMap<>();
   private final List<FloorMob> all = new ArrayList<>();
   private final boolean[] fell = new boolean[15];
   private final ArrayDeque<Change> changes = new ArrayDeque<>();
   private final FloorProp hall, board;
   private final FloorProp[] great = new FloorProp[2];
   private int out, kept, moment = -1, quiet, next, told;
   private boolean momentOver;
   private final boolean[] woken = new boolean[8];
   Floor02Mobs.Sister sister;

   static Floor02Fight of(FloorStage stage) {
      return stage == null ? null : ALL.get(stage);
   }

   static void begin(FloorStage stage) {
      ALL.values().removeIf(old -> old.hall.isRemoved() || old.stage.level != stage.level);
      ALL.put(stage, new Floor02Fight(stage));
   }

   /** The fight this hunter is in, or null. */
   static Floor02Fight with(ServerPlayer player) {
      Floor02Fight fight = of(Floors.fightOn(2));
      return fight != null && !fight.hall.isRemoved() && player.level() == fight.stage.level && fight.stage.everyone().contains(player) ? fight : null;
   }

   private Floor02Fight(FloorStage stage) {
      this.stage = stage;
      // the last fight may have left it dark
      for (int bay = 2; bay <= 14; bay++) {
         this.light(bay, 1);
      }
      while (!this.changes.isEmpty()) {
         this.change();
      }
      this.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      this.board = stage.prop("board", 0, 4.6, -89.7, 0, 0);
      this.great[0] = stage.prop("great", 0, 0, 42.3, 0, DRAWN);
      this.great[1] = stage.prop("great", 0, 0, -18, 0, DRAWN);
      for (int bay : Floor02Hall.WARDS) {
         for (int side = -1; side <= 1; side += 2) {
            for (int north = 0; north < 2; north++) {
               if (Floor02Hall.loose(bay, north, side)) {
                  this.hang(new Front(bay, north, side));
               }
            }
         }
      }
      int[] groups = {1, 1, 1, 3, 4, 4, 7, 7};
      for (int i = 0; i < 8; i++) {
         int[] bed = Floor02Hall.SLEEPERS[i];
         Front front = this.at(bed[0], Floor02Hall.bed(bed[0], bed[1]), bed[2]);
         front.sleeper = this.add(groups[i], Floor02.bedridden.get(), bed[2] * Floor02Ward.BED, 1, front.z, bed[2] * 90);
         if (front.sleeper != null) {
            front.sleeper.front = front;
         }
      }
      this.add(2, Floor02.snuffer.get(), -8, 0, 27, -60);
      this.add(2, Floor02.snuffer.get(), 8, 0, 32, 70);
      this.add(4, Floor02.snuffer.get(), 0, 0, -15, 0);
      this.add(5, Floor02.snuffer.get(), -7, -2, -33, 0);
      this.add(3, Floor02.turner.get(), 0, 0, 0, 0);
      this.add(5, Floor02.turner.get(), 0, -2, -36, 0);
      this.sister = this.add(6, Floor02.sister.get(), 0, 0, -60, 0);
   }

   private <T extends FloorMob> T add(int group, EntityType<T> type, double x, double y, double z, float yaw) {
      T mob = this.stage.add(group, type, x, y, z, yaw);
      this.all.add(mob);
      return mob;
   }

   // ---------------------------------------------------------------- curtains

   private void hang(Front front) {
      front.cloth = this.stage.prop("front", front.x, 0, front.z, front.side * 90, SHUT);
      // the cloth is four wide and has no depth: three narrow things that can be struck stand in it, unseen
      for (int i = -1; i <= 1; i++) {
         front.touch.add(this.stage.prop("cloth", front.x + front.side * 0.55, 0, front.z + i * 1.25, 0, 0, 1.2F, 2.9F, (thing, hunter) -> this.struck(front, hunter)));
      }
      this.fronts.add(front);
   }

   Front at(int bay, double z, int side) {
      for (Front front : this.fronts) {
         if (front.bay == bay && front.side == side && Math.abs(front.z - z) < 0.1) {
            return front;
         }
      }
      return null;
   }

   /** A hunter's blow on a cloth goes through to whoever is behind it, and tears down a shadow. */
   private void struck(Front front, ServerPlayer hunter) {
      Vec3 at = this.stage.world(front.x, 1.6, front.z);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_HIT, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.7F);
      if (front.state() == HAND) {
         this.drop(front);
      } else if (front.state() == DARK && this.sister != null && this.sister.isAlive()) {
         this.sister.found(hunter);
      } else if (front.sleeper != null && front.sleeper.isAlive() && front.sleeper.abed()) {
         front.sleeper.hurt(this.stage.level.damageSources().playerAttack(hunter), (float)hunter.getAttributeValue(Attributes.ATTACK_DAMAGE));
      } else if (front.state() == SHUT) {
         // it only swings
         front.set(SHUT);
      }
   }

   void drop(Front front) {
      if (front.state() == FALLEN) {
         return;
      }
      front.set(FALLEN);
      this.stage.sound(SoundEvents.WOOL_BREAK, front.x, 1, front.z, 1.6F, 0.6F);
      this.stage.sound(SoundEvents.CHAIN_BREAK, front.x, 3, front.z, 0.9F, 1.4F);
      Vec3 at = this.stage.world(front.x, 1.4, front.z);
      this.stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 30, 0.3, 0.8, 1.2, 0.02);
   }

   void open(Front front) {
      if (front.hangs()) {
         front.set(OPEN);
         this.stage.sound(SoundEvents.WOOL_FALL, front.x, 2, front.z, 1.6F, 0.7F);
         this.stage.sound(SoundEvents.CHAIN_STEP, front.x, 3, front.z, 1.0F, 1.6F);
      }
   }

   /** The hanging curtains with nobody behind them, nearest to a place of the floor first. */
   List<Front> cloths(double x, double z, double reach) {
      return this.fronts.stream().filter(f -> f.state() == SHUT && (f.sleeper == null || !f.sleeper.isAlive() || !f.sleeper.abed()) && Math.hypot(f.x - x, f.z - z) <= reach)
         .sorted(Comparator.comparingDouble(f -> Math.hypot(f.x - x, f.z - z))).toList();
   }

   private void great(int which, int state) {
      if (this.great[which].state() == state) {
         return;
      }
      boolean ran = this.great[which].state() == DRAWN || state == DRAWN;
      this.great[which].state(state);
      if (ran) {
         double z = which == 0 ? 42.3 : -18;
         for (int i = 0; i < 8; i++) {
            int n = i;
            this.stage.after(1 + i * 5, () -> this.stage.sound(SoundEvents.CHAIN_STEP, (n - 3.5) * 3.4, 8, z, 2.4F, 1.1F + n * 0.06F));
         }
         this.stage.sound(SoundEvents.WOOL_FALL, 0, 4, z, 3.0F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- lamps

   boolean lit(int bay) {
      return bay < 2 || bay > 14 || (this.out & 1 << bay - 2) == 0;
   }

   /** Healing is whole here: under a lit lamp, in a side room, in the lobby and before the board. */
   boolean safe(double x, double z) {
      return Math.abs(x) >= 22.5 && !(z > 17 && z < 42) || this.lit(Floor02Hall.bayAt(z));
   }

   /** Puts in line the blocks of a lamp: 0 out, 1 lit, 2 at a third. */
   private void light(int bay, int how) {
      for (int[] l : Floor02Hall.lampLights(bay)) {
         BlockState to = how == 0 ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : Floor02Ward.light(how == 1 ? l[3] : l[3] - 5);
         this.changes.add(new Change(this.stage.middle.offset(l[0], l[1], l[2]), to));
      }
   }

   private void change() {
      Change c = this.changes.poll();
      if (c != null && this.stage.level.getBlockState(c.at) != c.to) {
         this.stage.level.setBlock(c.at, c.to, 2 | 16);
      }
   }

   private void show(int state) {
      if (this.hall.state() != state) {
         this.hall.state(state);
      }
   }

   private void bits(int which, boolean on) {
      this.show(on ? this.hall.state() | which : this.hall.state() & ~which);
   }

   private double[] lamp(int bay) {
      return new double[] {0, 7.6, Floor02Hall.lo(bay) + 5.5};
   }

   void douse(int bay, float loud) {
      if (!this.lit(bay)) {
         return;
      }
      this.out |= 1 << bay - 2;
      this.bits(1 << bay - 2, true);
      this.light(bay, 0);
      double[] at = this.lamp(bay);
      this.stage.sound(SoundEvents.LEVER_CLICK, at[0], at[1], at[2], loud * 2, 0.5F);
      this.stage.sound(SoundEvents.PISTON_CONTRACT, at[0], at[1], at[2], loud * 2.4F, 0.5F);
      this.stage.sound(SoundEvents.CANDLE_EXTINGUISH, at[0], at[1], at[2], loud * 2, 0.6F);
      Vec3 w = this.stage.world(at[0], at[1], at[2]);
      this.stage.level.sendParticles(ParticleTypes.SMOKE, w.x, w.y, w.z, 14, 0.2, 0.3, 0.2, 0.01);
      if (this.told++ == 0) {
         this.stage.say("hush");
      }
   }

   void relight(int bay, float pitch) {
      if (this.lit(bay)) {
         return;
      }
      this.out &= ~(1 << bay - 2);
      this.bits(1 << bay - 2, false);
      this.light(bay, 1);
      double[] at = this.lamp(bay);
      this.stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), at[0], at[1], at[2], 2.6F, pitch);
      this.stage.sound(SoundEvents.FIRECHARGE_USE, at[0], at[1], at[2], 0.9F, 1.5F);
      Vec3 w = this.stage.world(at[0], at[1], at[2]);
      this.stage.level.sendParticles(ParticleTypes.WAX_ON, w.x, w.y, w.z, 12, 0.7, 0.4, 0.7, 0.5);
   }

   /** The bay of the nearest lamp still lit within this reach, or 0. */
   int nearestLit(double z, double reach) {
      int best = 0;
      for (int bay = 2; bay <= 14; bay++) {
         double far = Math.abs(Floor02Hall.lo(bay) + 5.5 - z);
         if (this.lit(bay) && far <= reach && (best == 0 || far < Math.abs(Floor02Hall.lo(best) + 5.5 - z))) {
            best = bay;
         }
      }
      return best;
   }

   private void relightTwo(double z) {
      List<Integer> dark = new ArrayList<>();
      for (int bay = 2; bay <= 14; bay++) {
         if (!this.lit(bay)) {
            dark.add(bay);
         }
      }
      dark.sort(Comparator.comparingDouble(bay -> Math.abs(Floor02Hall.lo(bay) + 5.5 - z)));
      for (int i = 0; i < Math.min(2, dark.size()); i++) {
         int bay = dark.get(i);
         float pitch = 0.9F + i * 0.2F;
         this.stage.after(8 + i * 10, () -> this.relight(bay, pitch));
      }
   }

   // ---------------------------------------------------------------- the clock

   int awake() {
      return (int)this.all.stream().filter(m -> m != null && m.isAlive() && !m.asleep()).count();
   }

   private boolean room(int more) {
      int hunters = Math.max(1, this.stage.hunters().size());
      return this.awake() + more <= (hunters == 1 ? 6 : hunters == 2 ? 8 : 10);
   }

   void tick() {
      for (int i = 0; i < 5; i++) {
         this.change();
      }
      if (this.stage.won) {
         return;
      }
      this.count();
      this.great();
      this.groups();
      this.moment();
      this.settle();
      this.waited();
      this.air();
      this.held.entrySet().removeIf(e -> !e.getValue().isAlive() || !e.getValue().holds());
   }

   /** Each who falls puts out their number; a Snuffer gives back two lamps. */
   private void count() {
      int state = this.board.state();
      for (int i = 0; i < this.all.size(); i++) {
         FloorMob mob = this.all.get(i);
         if (this.fell[i] || mob != null && mob.isAlive()) {
            continue;
         }
         this.fell[i] = true;
         state |= 1 << i;
         this.stage.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 0, 10, -86, 5.0F, 0.7F);
         if (mob instanceof Floor02Mobs.Snuffer && this.moment < 0) {
            this.relightTwo(this.stage.z(mob.getZ()));
         }
         if (mob == this.sister) {
            this.next = this.stage.age + 40;
         }
      }
      if (state != this.board.state()) {
         this.board.state(state);
      }
   }

   private void great() {
      if (this.great[0].state() == DRAWN && !this.woken[0] && this.stage.past(62)) {
         this.woken[0] = true;
         this.great(0, RUN);
      } else if (this.great[0].state() != DRAWN && (this.stage.down(2) || this.stage.past(17))) {
         this.great(0, DRAWN);
      }
      // the second is let go once those behind the dark are down, or somebody walked through it
      if (this.momentOver && this.great[1].state() != DRAWN && (this.stage.down(4) || this.stage.past(-20))) {
         this.great(1, DRAWN);
      }
   }

   private void groups() {
      int age = this.stage.age;
      if (this.stage.past(62)) {
         this.woken[1] = true;
      }
      // one at a time, so that the rule is learned: watch the cloth
      if (this.woken[1] && !this.stage.down(1) && (age >= this.next || this.stage.group(1).stream().allMatch(FloorMob::asleep)) && this.room(1)) {
         for (FloorMob mob : this.stage.group(1)) {
            if (mob.asleep()) {
               mob.rouse();
               this.next = age + 100;
               break;
            }
         }
      }
      if (!this.woken[2] && (this.stage.near(0, Floor02Hall.STATION, 14) || this.stage.past(34)) && this.room(2)) {
         this.wake(2);
      }
      if (!this.woken[3] && this.stage.past(20) && this.room(2)) {
         this.wake(3);
      }
      if (!this.woken[5] && this.stage.past(-20) && this.moment < 0 && this.room(2)) {
         this.wake(5);
      }
      if (!this.woken[6] && this.stage.past(-44) && this.moment < 0 && this.room(1)) {
         this.wake(6);
         this.stage.sound(SoundEvents.NOTE_BLOCK_BASS.value(), 0, 4, -60, 3.0F, 0.6F);
      }
      // her own two wake by themselves once she is down
      if ((this.sister == null || !this.sister.isAlive()) && !this.stage.down(7) && age >= this.next && this.room(1)) {
         for (FloorMob mob : this.stage.group(7)) {
            if (mob.asleep()) {
               mob.rouse();
               this.next = age + 60;
               break;
            }
         }
      }
   }

   private void wake(int group) {
      this.woken[group] = true;
      this.stage.wake(group);
   }

   /** Nobody waits for ever: after a minute and a half with none awake the nearest sleepers come. */
   private void waited() {
      if (this.moment >= 0 || this.awake() > 0 || this.stage.hunters().isEmpty()) {
         this.quiet = 0;
         return;
      }
      if (++this.quiet < PATIENCE) {
         return;
      }
      this.quiet = 0;
      ServerPlayer hunter = this.stage.hunters().get(0);
      FloorMob best = null;
      for (FloorMob mob : this.all) {
         if (mob != null && mob.isAlive() && mob.asleep() && (best == null || mob.distanceToSqr(hunter) < best.distanceToSqr(hunter))) {
            best = mob;
         }
      }
      if (best == null) {
         return;
      }
      if (best.group() == 4 && !this.momentOver) {
         this.moment = 0;
         this.kept = 8;
      } else if (best.group() == 1 || best.group() == 7) {
         best.rouse();
      } else {
         this.wake(best.group());
      }
   }

   /** Breath behind the curtains, a drip, a clock that does not go. */
   private void air() {
      int age = this.stage.age;
      if (this.moment >= 0) {
         return;
      }
      if (age % 90 == 20) {
         FloorMob one = this.all.get(age / 90 % 8);
         if (one != null && one.isAlive() && one.asleep()) {
            this.stage.level.playSound(null, one.getX(), one.getY() + 0.5, one.getZ(), SoundEvents.PLAYER_BREATH, net.minecraft.sounds.SoundSource.AMBIENT, 0.7F, 0.5F);
         }
      }
      if (age % 40 == 0) {
         this.stage.sound(SoundEvents.COMPARATOR_CLICK, -29, 2.5, Floor02Hall.lo(8) + 5.5, 0.5F, age % 80 == 0 ? 0.7F : 0.8F);
      }
      if (age % 70 == 33) {
         this.stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 20, 1, 60 - age / 70 % 5 * 30, 1.2F, 0.8F);
      }
      if (age % 30 == 7) {
         int side = age / 30 % 2 * 2 - 1;
         Vec3 at = this.stage.world(side * 11, -0.8, -24 - age / 30 % 3 * 6);
         this.stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 3, 0.3, 0.05, 0.8, 0.004);
      }
      if (this.woken[2] && !this.stage.down(2) && age % 34 == 5) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 3, 5.5, Floor02Hall.STATION, 0.6F, 1.9F);
      }
   }

   // ---------------------------------------------------------------- the moment: the lamps go out

   private void moment() {
      if (this.moment < 0) {
         if (this.momentOver) {
            return;
         }
         double north = 200;
         for (ServerPlayer hunter : this.stage.hunters()) {
            north = Math.min(north, this.stage.z(hunter.getZ()));
         }
         boolean looked = this.stage.hunters().isEmpty() && this.stage.everyone().stream().anyMatch(p -> Math.abs(this.stage.z(p.getZ())) < 5 && this.stage.y(p.getY()) < 6);
         if (north < 3 && this.stage.down(3) || looked) {
            this.moment = 0;
            this.kept = looked ? 8 : Math.clamp(Floor02Hall.bayAt(north), 7, 9);
            this.board.state(this.board.state() | 1 << BLINK);
         }
         return;
      }
      int t = this.moment++;
      if (t == 12) {
         this.board.state(this.board.state() & ~(1 << BLINK));
      }
      int gone = 0;
      for (int bay = 14; bay > this.kept; bay--) {
         if (t == NORTH[Math.min(gone, NORTH.length - 1)] + Math.max(0, gone - NORTH.length + 1) * 14) {
            this.douse(bay, 0.8F + gone * 0.35F);
         }
         gone++;
      }
      // then behind them, rushing up from the lift
      for (int bay = 2; bay < this.kept; bay++) {
         if (t == 170 + (bay - 2) * 4) {
            this.douse(bay, 1.0F + bay * 0.2F);
         }
      }
      int dim = this.kept << DIM;
      switch (t) {
         case 140 -> this.stage.sound(SoundEvents.CHAIN_STEP, 0, 9, Floor02Hall.lo(this.kept) + 5.5, 1.5F, 0.5F);
         case 200 -> {
            this.show(this.hall.state() | dim | 1 << FLICKER);
            this.stage.sound(SoundEvents.BEACON_DEACTIVATE, 0, 7, Floor02Hall.lo(this.kept) + 5.5, 1.2F, 0.5F);
         }
         case 214 -> {
            this.bits(1 << FLICKER, false);
            this.light(this.kept, 2);
         }
         case 220 -> {
            this.bits(1 << STAND, true);
            for (int bay = 7; bay <= 9; bay++) {
               for (int side = -1; side <= 1; side += 2) {
                  this.stage.sound(SoundEvents.CHAIN_PLACE, side * 10, 1, Floor02Hall.lo(bay) + 5.5, 1.4F, 0.5F + 0.05F * bay);
               }
            }
         }
         case 240 -> {
            this.bits(1 << HEADS, true);
            this.stage.sound(SoundEvents.PLAYER_BREATH, -6, 2, Floor02Hall.lo(this.kept) + 5.5, 2.6F, 0.5F);
            this.stage.sound(SoundEvents.PLAYER_BREATH, 6, 2, Floor02Hall.lo(this.kept) + 5.5, 2.6F, 0.45F);
         }
         case 260 -> {
            this.bits(1 << STAND | 1 << HEADS, false);
            this.great(1, RUN);
         }
         case 300 -> {
            this.great(1, SHADOW);
            for (int i = 0; i < 5; i++) {
               int n = i;
               this.stage.after(i * 7, () -> this.stage.sound(SoundEvents.CHAIN_HIT, -9 + n * 4.5, 3, -21, 1.8F, 1.5F));
            }
         }
         case 330 -> this.wake(4);
         case 360 -> {
            this.moment = -1;
            this.momentOver = true;
         }
         default -> {
         }
      }
   }

   /** Called as the dark's own are down: the kept lamp burns whole again. */
   private void restore() {
      if (this.kept != 0) {
         this.show(this.hall.state() & ~(15 << DIM));
         if (this.lit(this.kept)) {
            this.light(this.kept, 1);
         }
         this.kept = 0;
      }
   }

   private void settle() {
      if (this.momentOver && this.kept != 0 && this.stage.down(4)) {
         this.restore();
      }
   }

   // ---------------------------------------------------------------- the win

   /** The lamps come back from the far end and run home to the lift. */
   void won() {
      this.count();
      this.moment = -1;
      this.momentOver = true;
      this.restore();
      this.show(this.hall.state() & 0x1FFF);
      this.great(0, DRAWN);
      this.great(1, DRAWN);
      for (Front front : this.fronts) {
         if (front.state() == HAND || front.state() == DARK) {
            front.set(SHUT);
         }
      }
      this.board.state(0x7FFF | 1 << OVER);
      for (int bay = 14; bay >= 2; bay--) {
         int one = bay, n = 14 - bay;
         this.stage.after(30 + n * 6, () -> {
            if (this.lit(one)) {
               double[] at = this.lamp(one);
               this.stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), at[0], at[1], at[2], 2.6F, 0.6F + n * 0.07F);
            } else {
               this.relight(one, 0.6F + n * 0.07F);
            }
         });
      }
   }
}
