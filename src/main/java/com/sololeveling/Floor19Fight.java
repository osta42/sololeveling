package com.sololeveling;

import static com.sololeveling.Floor19Map.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** One fight on floor 19: who has weight, who wakes when, the bell, the end, and the door that skips the way back. */
final class Floor19Fight {
   /** What the hall does, in its state's lowest two bits: hangs in the wind, the moment, after it, the end. */
   static final int REST = 0, MOMENT = 1, AFTER = 2, END = 3;
   /** And above them: the lamp the Shade has put out. */
   static final int SNUFFED = 4;
   /** Ticks into the moment. */
   static final int STRIKE = 44, SIT = 60, TURN = 80, RISE = 140, RUN = 150, MEET = 250;
   /** Ticks into the end: the wire goes slack, the first lamp goes, each next one, the curtain parts and how long that takes. */
   static final int SLACK = 60, DARK = 100, EACH = 8, PART = 180, PARTING = 50;
   /** The lamps in the order in which they go out at the end; one that is out already is only passed over. */
   static final int[] ORDER = {0, 1, 2, 4, 5, 7, 8, 9, 10};
   private static final int[] LINES = {0, 86, 64, 34, -4};
   private static final Map<FloorStage, Floor19Fight> ALL = new StageMap<>();
   /** The desk bell of floor 1: the same two sounds, under this floor's own name. */
   private static final SoundEvent BELL = SoundEvent.createFixedRangeEvent(ResourceLocation.fromNamespaceAndPath("floor19", "desk_bell"), 160.0F);
   private static final SoundEvent BELL_TAIL = SoundEvent.createFixedRangeEvent(ResourceLocation.fromNamespaceAndPath("floor19", "desk_bell_tail"), 160.0F);

   private record Change(BlockPos at, BlockState to) {
   }

   private static final class Wet {
      double x, y, z;
      int left;
   }

   final FloorStage stage;
   private final FloorProp hall, bell, board;
   private final ArrayDeque<Change> changes = new ArrayDeque<>();
   private final List<Wet> wets = new ArrayList<>();
   private final Set<UUID> light = new HashSet<>();
   private int out = DEAD, moment = -1, quiet, idle;
   private boolean rung, open, ended;

   static Floor19Fight of(FloorStage stage) {
      return stage == null ? null : ALL.get(stage);
   }

   static void begin(FloorStage stage) {
      ALL.values().removeIf(old -> old.hall.isRemoved() || old.stage.level != stage.level);
      ALL.put(stage, new Floor19Fight(stage));
   }

   private Floor19Fight(FloorStage stage) {
      this.stage = stage;
      // the last fight left it dark and open
      for (int i = 0; i < LAMPS.length; i++) {
         if ((DEAD & 1 << i) == 0) {
            this.lamp(i, true);
         }
      }
      this.curtain(false);
      while (!this.changes.isEmpty()) {
         this.change();
      }
      this.hall = stage.prop("hall", 0, 0, 0, 0, REST);
      this.bell = stage.prop("bell", 0, 1.05, -50.5, 0, 0);
      this.board = stage.prop("board", -16, 10.4, -54.3, 0, 0).size(0.667F);
      this.visitor(1, 0);
      this.visitor(1, 1);
      this.visitor(2, 2);
      this.visitor(2, 3);
      this.visitor(4, 4);
      this.visitor(4, 5);
      if (stage.everyone().size() > 2) {
         this.visitor(2, 6);
         this.visitor(4, 7);
      }
      this.stand(2, Floor19.feeder.get(), 0, 0);
      this.stand(3, Floor19.bearer.get(), 1, 180);
      this.stand(3, Floor19.feeder.get(), 2, -45);
      this.stand(3, Floor19.feeder.get(), 3, 45);
      this.stand(4, Floor19.bearer.get(), 4, 180);
      // the last one stands up when the bell has rung
      stage.owe(1);
   }

   private void visitor(int group, int seat) {
      double[] s = SEATS[seat];
      this.stage.add(group, Floor19.visitor.get(), s[0], s[1], s[2], (float)s[3]);
   }

   private <T extends FloorMob> void stand(int group, EntityType<T> type, int post, float yaw) {
      double[] p = POSTS[post];
      this.stage.add(group, type, p[0], p[1], p[2], yaw);
   }

   // ---------------------------------------------------------------- light

   int out() {
      return this.out;
   }

   private void lamp(int i, boolean on) {
      for (int[] l : Floor19Room.lampLights(i)) {
         this.changes.add(new Change(this.stage.middle.offset(l[0], l[1], l[2]), on ? Floor19Room.light(l[3]) : Blocks.AIR.defaultBlockState()));
      }
   }

   /** The two walls nobody sees, behind the red cloth. */
   private void curtain(boolean open) {
      for (int x = -4; x <= 4; x++) {
         for (int y = 0; y <= 9; y++) {
            if (Floor19Room.way(x, y)) {
               for (int z = -93; z <= -91; z += 2) {
                  this.changes.add(new Change(this.stage.middle.offset(x, y, z), (open ? Blocks.AIR : Blocks.BARRIER).defaultBlockState()));
               }
            }
         }
      }
   }

   private void change() {
      Change c = this.changes.poll();
      if (c == null) {
         return;
      }
      BlockState now = this.stage.level.getBlockState(c.at);
      // only air, light and the unseen wall are ever changed: never a piece of the floor
      if (now != c.to && (now.isAir() || now.getBlock() instanceof LightBlock || now.is(Blocks.BARRIER))) {
         this.stage.level.setBlock(c.at, c.to, 2 | 16);
      }
   }

   void douse(int i, float loud) {
      if ((this.out & 1 << i) != 0) {
         return;
      }
      this.out |= 1 << i;
      this.lamp(i, false);
      double[] l = LAMPS[i];
      this.stage.sound(SoundEvents.LEVER_CLICK, l[0], l[1] + 7, l[2], loud * 2, 0.5F);
      this.stage.sound(SoundEvents.PISTON_CONTRACT, l[0], l[1] + 7, l[2], loud * 2, 0.5F);
      if (i == SHADE_LAMP && !this.ended) {
         this.stage.sound(SoundEvents.CANDLE_EXTINGUISH, l[0], l[1] + 7, l[2], loud * 2, 0.5F);
         this.hall.state(this.hall.state() | SNUFFED);
      }
   }

   // ---------------------------------------------------------------- the clock

   void tick() {
      for (int i = 0; i < 12; i++) {
         this.change();
      }
      if (this.stage.age % 5 == 0) {
         this.weight();
         this.wetness();
      }
      this.air();
      if (this.stage.won) {
         if (this.open) {
            this.door();
         }
         return;
      }
      if (this.moment >= 0) {
         this.moment();
      } else if (!this.rung) {
         this.groups();
         this.waited();
      } else if (!this.ended && this.stage.hunters().isEmpty() && this.stage.near(0, -84, 1.5)) {
         // for whoever only looks: the end, with the Shade still about
         this.won();
      }
   }

   /** Under a lit lamp one is as heavy as ever; away from it one falls slowly and jumps far. */
   private void weight() {
      for (ServerPlayer player : this.stage.everyone()) {
         if (player.isSpectator()) {
            continue;
         }
         double x = this.stage.x(player.getX()), y = this.stage.y(player.getY()), z = this.stage.z(player.getZ());
         if (y < -3 || !lit(x, z, this.out)) {
            this.light.add(player.getUUID());
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 30, 1, true, false, false));
         } else if (this.light.remove(player.getUUID())) {
            this.heavy(player, MobEffects.SLOW_FALLING);
            this.heavy(player, MobEffects.JUMP);
            player.fallDistance = 0;
         }
      }
   }

   /** Takes away what this floor gave, never a potion somebody drank. */
   private void heavy(ServerPlayer player, Holder<MobEffect> effect) {
      MobEffectInstance has = player.getEffect(effect);
      if (has != null && has.isAmbient() && has.getDuration() <= 30) {
         player.removeEffect(effect);
      }
   }

   /** The spot of a drop: it slows for three seconds. */
   void wet(Vec3 at) {
      Wet wet = new Wet();
      wet.x = at.x;
      wet.y = at.y;
      wet.z = at.z;
      wet.left = 60;
      this.wets.add(wet);
      this.stage.prop("wet", this.stage.x(at.x), this.stage.y(at.y) + 0.02, this.stage.z(at.z), 0, 0).passing(64);
   }

   private void wetness() {
      this.wets.removeIf(w -> (w.left -= 5) <= 0);
      for (Wet w : this.wets) {
         for (ServerPlayer player : this.stage.hunters()) {
            if (Math.hypot(player.getX() - w.x, player.getZ() - w.z) < 0.95 && Math.abs(player.getY() - w.y) < 0.6) {
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 1, true, false, false));
            }
         }
      }
   }

   // ---------------------------------------------------------------- who wakes when

   private int awake() {
      int n = 0;
      for (int group = 1; group <= 5; group++) {
         n += (int)this.stage.group(group).stream().filter(m -> !m.asleep()).count();
      }
      return n;
   }

   private boolean sleeps(int group) {
      return this.stage.group(group).stream().anyMatch(FloorMob::asleep);
   }

   private boolean cleared() {
      return this.stage.down(1) && this.stage.down(2) && this.stage.down(3) && this.stage.down(4);
   }

   private void groups() {
      if (this.cleared()) {
         if (this.stage.past(-41)) {
            this.ring();
         }
         return;
      }
      int awake = this.awake(), many = this.stage.hunters().size();
      for (int group = 1; group <= 4; group++) {
         if (this.stage.past(LINES[group]) && this.sleeps(group) && (awake <= 2 || many > 2 && awake + this.stage.group(group).size() <= 8)) {
            this.stage.wake(group);
            return;
         }
      }
      // whoever only looks: the bell rings for them as they stand before the desk
      if (this.stage.hunters().isEmpty() && this.stage.everyone().stream().anyMatch(p -> Math.abs(this.stage.z(p.getZ()) + 44) < 2 && this.stage.y(p.getY()) < 6)) {
         this.ring();
      }
   }

   /** Nobody waits for ever, neither they nor the hunter. */
   private void waited() {
      if (this.awake() > 0 || this.stage.hunters().isEmpty()) {
         this.quiet = this.idle = 0;
         return;
      }
      this.idle++;
      this.quiet = this.stage.hunters().stream().anyMatch(p -> this.stage.z(p.getZ()) < 94) ? this.quiet + 1 : 0;
      if (this.quiet < 500 && this.idle < 1200) {
         return;
      }
      this.quiet = this.idle = 0;
      if (this.cleared()) {
         this.ring();
         return;
      }
      FloorMob best = null;
      double near = 0;
      for (int group = 1; group <= 4; group++) {
         for (FloorMob mob : this.stage.group(group)) {
            for (ServerPlayer hunter : this.stage.hunters()) {
               double far = mob.distanceToSqr(hunter);
               if (mob.asleep() && (best == null || far < near)) {
                  best = mob;
                  near = far;
               }
            }
         }
      }
      if (best != null) {
         this.stage.wake(best.group());
      }
   }

   // ---------------------------------------------------------------- the moment: the bell rings

   private void ring() {
      if (!this.rung) {
         this.rung = true;
         this.moment = 0;
      }
   }

   private void moment() {
      int t = this.moment++;
      if (t >= TURN && t < TURN + 35 && (t - TURN) % 7 == 0) {
         int wheel = (t - TURN) / 7;
         this.stage.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, -20.5 + wheel * 2.3, 10, -54, 3.0F, 0.6F + wheel * 0.03F);
         this.stage.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, -20.5 + wheel * 2.3, 10, -54, 2.0F, 0.7F);
      }
      if (t >= RUN && t < MEET - 30 && t % 6 == 0) {
         // it comes from behind and goes on before
         double z = 90 - (t - RUN) * 2.6;
         this.stage.sound(SoundEvents.ELYTRA_FLYING, 0, 1, Math.max(-85, z), 0.5F, 1.6F);
         this.stage.sound(SoundEvents.WOOL_STEP, 0, 1, Math.max(-85, z), 3.0F, 0.5F);
      }
      switch (t) {
         case 0 -> this.hall.state(MOMENT);
         case 30 -> {
            for (int i = 0; i < 5; i++) {
               int n = i;
               this.stage.after(1 + i * 3, () -> this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 2.4, -91 + n * 10, 1.6F, 0.6F + n * 0.12F));
            }
         }
         case STRIKE -> {
            this.bell.state(1);
            this.stage.sound(BELL, 0, 1.6, -50.5, 1.0F, 1.0F);
            this.stage.after(3, () -> this.stage.sound(BELL_TAIL, 0, 1.6, -50.5, 1.0F, 1.0F));
         }
         case SIT -> {
            for (ServerPlayer player : this.stage.everyone()) {
               double near = this.stage.z(player.getZ());
               for (double[] bed : BEDS) {
                  if (Math.abs(bed[2] - near) < 26) {
                     this.stage.sound(SoundEvents.CHAIN_PLACE, bed[0], bed[1] + 1, bed[2], 1.6F, 0.5F);
                  }
               }
               player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(Holder.direct(SoundEvents.WOOL_PLACE), SoundSource.AMBIENT, player.getX(), player.getY(), player.getZ(), 1.4F, 0.5F, 7L));
            }
         }
         case TURN -> this.board.state(1);
         case RISE -> {
            for (int z = 84; z > -40; z -= 24) {
               this.stage.sound(SoundEvents.WOOL_FALL, 0, 1, z, 2.4F, 0.5F);
            }
         }
         case RUN -> this.stage.prop("runners", 0, 0, -40, 0, 0).passing(MEET - RUN + 14);
         case MEET -> {
            FloorMob shade = this.stage.add(5, Floor19.shade.get(), 0, 0, -85, 0);
            this.stage.paid();
            if (shade != null) {
               shade.rouse();
            }
            this.stage.sound(SoundEvents.WOOL_BREAK, 0, 3, -85, 3.0F, 0.4F);
         }
         case 262 -> this.stage.sound(SoundEvents.PLAYER_BREATH, 0, 4, -85, 4.0F, 0.4F);
         case 280 -> {
            this.moment = -1;
            this.hall.state(AFTER);
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- the end

   /** The Shade is down here: he folds, lies on the floor, and slips home under the doors. */
   void goes(double x, double z) {
      double to = -92.6, far = Math.hypot(x, z - to);
      float yaw = (float)Math.toDegrees(Math.atan2(x, z - to));
      this.stage.after(16, () -> {
         // its own north points at the doors; how far they are is its state
         this.stage.prop("home", x, 0.02, z, -yaw, (int)(far * 8)).passing(50);
         this.stage.sound(SoundEvents.WOOL_PLACE, x, 0.5, z, 2.0F, 0.5F);
      });
      this.stage.after(26, () -> this.stage.sound(SoundEvents.WOOL_FALL, x, 0.5, (z + to) / 2, 2.4F, 0.4F));
   }

   void won() {
      if (this.ended) {
         return;
      }
      this.ended = true;
      this.moment = -1;
      this.rung = true;
      this.hall.state(END | this.hall.state() & SNUFFED);
      this.stage.after(SLACK, () -> {
         this.bell.state(2);
         this.stage.sound(SoundEvents.CHAIN_FALL, 0, 2, -60, 2.0F, 0.6F);
         this.stage.sound(SoundEvents.LEASH_KNOT_BREAK, 0, 2, -52, 1.4F, 0.5F);
      });
      for (int k = 0; k < ORDER.length; k++) {
         int lamp = ORDER[k];
         float loud = 0.7F + 0.25F * k;
         this.stage.after(DARK + k * EACH, () -> this.douse(lamp, loud));
      }
      this.stage.after(PART, () -> {
         this.stage.sound(SoundEvents.WOOL_FALL, 0, 6, -91, 3.0F, 0.5F);
         for (int i = 0; i < 6; i++) {
            int n = i;
            this.stage.after(1 + i * 7, () -> this.stage.sound(SoundEvents.CHAIN_STEP, (n % 2 * 2 - 1) * (2 + n), 12, -91, 2.6F, 0.8F + n * 0.05F));
         }
      });
      this.stage.after(PART + PARTING - 10, () -> {
         this.curtain(true);
         this.open = true;
      });
   }

   /**
    * The last door is the first door: the lobby behind the curtain is the lift's own, turned half round. Whoever comes
    * through is set, in that step, on the same spot before the real car, turned as they were. Only a hunter is moved,
    * never the car, so the lift knows nothing of it.
    */
   private void door() {
      for (ServerPlayer player : List.copyOf(this.stage.everyone())) {
         double x = this.stage.x(player.getX()), y = this.stage.y(player.getY()), z = this.stage.z(player.getZ());
         if (player.isSpectator() || !player.isAlive() || z >= -95 || z < -110 || Math.abs(x) > 10.5 || y < -1 || y > 10) {
            continue;
         }
         player.stopRiding();
         Vec3 to = this.stage.world(-x, Math.max(0, y), -z), going = player.getDeltaMovement();
         player.teleportTo(this.stage.level, to.x, to.y, to.z, player.getYRot() + 180.0F, player.getXRot());
         player.setDeltaMovement(-going.x, going.y, -going.z);
         player.hurtMarked = true;
         player.fallDistance = 0;
      }
   }

   // ---------------------------------------------------------------- its air

   /** One sleeper's breath, the same from every bed; a low tone under it; dust that goes north. */
   private void air() {
      int age = this.stage.age;
      boolean end = this.stage.won, hush = this.rung && !end;
      if (age % 120 == 40 || age % 120 == 92) {
         boolean in = age % 120 == 40;
         for (ServerPlayer player : this.stage.everyone()) {
            double px = this.stage.x(player.getX()), pz = this.stage.z(player.getZ());
            Vec3 from = null;
            if (end) {
               from = new Vec3(px, -4, pz);
            } else if (!hush) {
               double near = 40;
               for (double[] bed : BEDS) {
                  double far = Math.hypot(bed[0] - px, bed[2] - pz);
                  if (far < near) {
                     near = far;
                     from = new Vec3(bed[0], bed[1] + 1, bed[2]);
                  }
               }
            }
            if (from != null) {
               Vec3 at = this.stage.world(from.x, from.y, from.z);
               player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(Holder.direct(SoundEvents.PLAYER_BREATH), SoundSource.AMBIENT, at.x, at.y, at.z, end ? 1.6F : 0.9F, in ? 0.5F : 0.42F, age));
            }
         }
      }
      if (age % 1040 == 20) {
         for (ServerPlayer player : this.stage.everyone()) {
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundEntityPacket(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP, SoundSource.AMBIENT, player, 0.12F, 0.6F, 1L));
         }
      }
      if (age % 7 == 0) {
         int i = this.stage.level.random.nextInt(LAMPS.length);
         double[] l = LAMPS[i];
         if ((this.out & 1 << i) == 0) {
            Vec3 at = this.stage.world(l[0] + this.stage.level.random.nextGaussian() * 2, l[1] + 2 + 4 * this.stage.level.random.nextDouble(), l[2] + 2 + this.stage.level.random.nextGaussian() * 2);
            // no count: the numbers are a speed, and it goes north
            this.stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 0, 0, 0, -1, 0.08);
         }
      }
      if (age % 11 == 0) {
         double side = this.stage.level.random.nextBoolean() ? 1 : -1;
         Vec3 at = this.stage.world(side * (24 + 10 * this.stage.level.random.nextDouble()), -6 + 24 * this.stage.level.random.nextDouble(), 80 - 170 * this.stage.level.random.nextDouble());
         this.stage.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 0, 0, 0, -1, 0.03);
      }
   }
}
