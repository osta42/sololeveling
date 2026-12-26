package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What one fight in the Kiln Village has besides its creatures: the kilns, the clay in the gate, the crowd, and the rain. */
final class GateD1Fight {
   private static final Map<GateStage, GateD1Fight> ALL = new WeakHashMap<>();
   /** What the Potter makes during the fight: in no area, and gone with the Potter. */
   static final int RAISED = 9;
   /** Moods the art knows: as it was; the fires are out; it rains; the cloud opens. */
   static final int BURNS = 0, GREY = 1, RAINS = 2, CLEARS = 3;

   /** A kiln in use: what is behind its bars, its lever, and when it last breathed. */
   final class Oven {
      static final int BREATH = 40, AGAIN = 200;
      final GateD1Place.Kiln kiln;
      final FloorProp flame, damper;
      /** Ticks since it was opened; past {@link #AGAIN} it is ready. */
      int since = 1000;

      Oven(GateD1Place.Kiln kiln) {
         GateStage s = GateD1Fight.this.stage;
         this.kiln = kiln;
         float yaw = yaw(kiln.to().getStepX(), kiln.to().getStepZ());
         this.flame = s.prop(kiln.half() > 1 ? "greatflame" : "flame", kiln.outX(kiln.r() - 0.55, 0), 0, kiln.outZ(kiln.r() - 0.55, 0), yaw, 0);
         double side = kiln.half() + 2.4, out = kiln.r() + 1.3;
         this.damper = s.prop("damper", kiln.outX(out, side), 0, kiln.outZ(out, side), yaw, 0, 1.5F, 2.4F, (prop, hunter) -> this.pull());
      }

      /** Someone has used the lever. */
      void pull() {
         GateStage s = GateD1Fight.this.stage;
         if (s.won) {
            return;
         }
         if (this.since < AGAIN) {
            s.sound(SoundEvents.CHAIN_HIT, this.kiln.heatX(), 1, this.kiln.heatZ(), 0.8F, 0.6F);
            return;
         }
         this.open();
      }

      void open() {
         GateStage s = GateD1Fight.this.stage;
         this.since = 0;
         this.flame.state(1);
         this.damper.state(1);
         s.sound(SoundEvents.IRON_TRAPDOOR_OPEN, this.kiln.heatX(), 1.5, this.kiln.heatZ(), 1.6F, 0.5F);
         s.sound(SoundEvents.BLAZE_SHOOT, this.kiln.heatX(), 1.5, this.kiln.heatZ(), 2.6F, 0.4F);
      }

      void tick(ServerLevel level) {
         GateStage s = GateD1Fight.this.stage;
         this.since++;
         if (this.since <= BREATH) {
            for (int i = 0; i < 7; i++) {
               double out = this.kiln.r() + 0.8 + level.random.nextDouble() * 2, side = (level.random.nextDouble() - 0.5) * 2 * this.kiln.half();
               Vec3 at = s.world(this.kiln.outX(out, side), 0.4 + level.random.nextDouble() * this.kiln.mouth() * 0.8, this.kiln.outZ(out, side));
               level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 0, this.kiln.to().getStepX() + (level.random.nextDouble() - 0.5) * 0.5, 0.02, this.kiln.to().getStepZ() + (level.random.nextDouble() - 0.5) * 0.5,
                  0.35 + level.random.nextDouble() * 0.25);
            }
            if (this.since % 5 == 3) {
               this.bake(level);
            }
         } else if (this.since == BREATH + 1) {
            this.flame.state(2);
            this.damper.state(2);
         } else if (this.since == AGAIN) {
            this.flame.state(0);
            this.damper.state(0);
            s.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, this.kiln.heatX(), 1.5, this.kiln.heatZ(), 1.0F, 0.6F);
            s.sound(SoundEvents.FLINTANDSTEEL_USE, this.kiln.heatX(), 1.5, this.kiln.heatZ(), 1.4F, 0.6F);
         }
         if (s.age % 8 == 0) {
            // the air over the tiles
            double a = level.random.nextDouble() * Math.PI * 2, r = GateD1Place.HEAT * Math.sqrt(level.random.nextDouble());
            Vec3 at = s.world(this.kiln.heatX() + Math.cos(a) * r, 0.1, this.kiln.heatZ() + Math.sin(a) * r);
            level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 1, 0.1, 0, 0.1, 0.01);
         }
         if ((s.age + this.kiln.x() * 7) % 50 == 0) {
            s.sound(SoundEvents.CAMPFIRE_CRACKLE, this.kiln.heatX(), 1, this.kiln.heatZ(), 1.6F, 0.7F);
         }
      }

      private final List<Mob> done = new ArrayList<>();

      /** All clay before it, nine blocks out: each once in a breath. */
      private void bake(ServerLevel level) {
         if (this.since <= 5) {
            this.done.clear();
         }
         Vec3 at = GateD1Fight.this.stage.world(this.kiln.outX(this.kiln.r() + 5, 0), 1, this.kiln.outZ(this.kiln.r() + 5, 0));
         for (FloorMob mob : level.getEntitiesOfClass(FloorMob.class, new net.minecraft.world.phys.AABB(at, at).inflate(9, 4, 9), m -> m instanceof GateD1Clay.Of && m.isAlive())) {
            double dx = GateD1Fight.this.stage.x(mob.getX()) - this.kiln.x(), dz = GateD1Fight.this.stage.z(mob.getZ()) - this.kiln.z();
            double out = dx * this.kiln.to().getStepX() + dz * this.kiln.to().getStepZ() - this.kiln.r(), side = Math.abs(dx * this.kiln.to().getStepZ() + dz * this.kiln.to().getStepX());
            if (out > -1 && out < 9.8 && side < 2.6 + out * 0.42 && !this.done.contains(mob)) {
               this.done.add(mob);
               ((GateD1Clay.Of)mob).breath(level);
            }
         }
      }
   }

   final GateStage stage;
   final GateD1Place place;
   final List<Oven> ovens = new ArrayList<>();
   FloorProp crowd, plug, seated, sitter, lastPotter;
   private int opening = -1;

   GateD1Fight(GateStage stage) {
      this.stage = stage;
      this.place = GateD1Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateD1Fight of(GateStage stage) {
      return ALL.get(stage);
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- the fight

   /** This creature stands in the heat before a kiln. */
   boolean hot(Mob mob) {
      return this.stage.y(mob.getY()) < 3 && this.place.heat(this.stage.x(mob.getX()), this.stage.z(mob.getZ())) != null;
   }

   /** Two press at a time, one more for each hunter more: whether this one may begin now. */
   boolean turn(GateD1Folk mob) {
      int busy = 0;
      for (FloorMob other : GateD1Clay.near(mob, 24)) {
         busy += !(other instanceof GateD1Potter) && other.act() >= FloorMob.FIRST && other.act() < GateD1Folk.OPEN ? 1 : 0;
      }
      return busy < 1 + this.stage.party;
   }

   /** The crowd: 0 watches, 1 has its hands before its face. */
   void look(int state) {
      if (this.crowd != null && !this.stage.won && this.crowd.state() != state) {
         this.crowd.state(state);
      }
   }

   void breatheAll() {
      for (Oven oven : this.ovens) {
         if (oven.kiln.yard()) {
            oven.open();
         }
      }
   }

   void block(int[] at, BlockState state) {
      this.stage.level.setBlock(this.stage.middle.offset(at[0], at[1], at[2]), state, 2);
   }

   BlockState at(int[] at) {
      return this.stage.level.getBlockState(this.stage.middle.offset(at[0], at[1], at[2]));
   }

   void stopUp() {
      for (int[] cell : GateD1Place.plug()) {
         if (this.at(cell).isAir() || this.at(cell).is(Blocks.LIGHT)) {
            this.block(cell, Blocks.CLAY.defaultBlockState());
         }
      }
      this.plug = this.stage.prop("plug", 0, 0, 0, 0, 0);
   }

   boolean stopped(BlockPos place) {
      return this.plug != null && !this.plug.isRemoved() && Math.abs(place.getX()) <= 3 && place.getZ() >= 0 && place.getZ() <= 1 && place.getY() <= GateD1Place.PLUG;
   }

   void letThrough() {
      if (this.plug != null && this.opening < 0) {
         this.opening = 0;
         this.plug.state(1);
         this.stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, 2, 1, 2.0F, 0.6F);
         this.stage.say("open");
      }
   }

   void tick() {
      ServerLevel level = this.stage.level;
      if (!this.stage.won) {
         for (Oven oven : this.ovens) {
            oven.tick(level);
         }
         if (this.seated != null && this.stage.age % 26 == 0) {
            this.stage.sound(SoundEvents.GRINDSTONE_USE, 0, 1, GateD1Place.CZ, 1.6F, 0.5F);
         }
      }
      if (this.opening >= 0 && this.plug != null) {
         this.dry(level);
      }
   }

   /** The clay in the gate dries from its edges in, cracks, and falls. */
   private void dry(ServerLevel level) {
      int t = this.opening++;
      if (t <= 50 && t % 5 == 0) {
         for (int[] cell : GateD1Place.plug()) {
            double in = Math.min(3 - Math.abs(cell[0]), GateD1Place.PLUG - cell[1]);
            if (in <= t / 12.0 && this.at(cell).is(Blocks.CLAY)) {
               this.block(cell, (Sculpt.hash(cell[0], cell[1], cell[2]) < 0.4 ? Blocks.PACKED_MUD : Blocks.TERRACOTTA).defaultBlockState());
            }
         }
         this.stage.sound(SoundEvents.DECORATED_POT_HIT, 0, 2, 1, 1.4F, 0.5F + t * 0.01F);
      }
      if (t == 64) {
         for (int[] cell : GateD1Place.plug()) {
            this.block(cell, Blocks.AIR.defaultBlockState());
            Vec3 at = this.stage.world(cell[0], cell[1] + 0.5, cell[2]);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.TERRACOTTA.defaultBlockState()), at.x, at.y, at.z, 7, 0.3, 0.3, 0.3, 0.1);
         }
         this.stage.sound(SoundEvents.DECORATED_POT_SHATTER, 0, 2, 1, 3.0F, 0.5F);
         this.stage.sound(SoundEvents.GRAVEL_BREAK, 0, 1, 1, 3.0F, 0.5F);
         this.plug.discard();
         this.plug = null;
      }
   }

   // ---------------------------------------------------------------- the ending

   private static final BlockState COLD = Blocks.DEEPSLATE_BRICKS.defaultBlockState();

   /** Puts out what burns within so many blocks of a kiln's middle; with null all that is left. */
   private void out(GateD1Place.Kiln kiln) {
      for (int[] at : this.place.fires) {
         if ((kiln == null || Math.hypot(at[0] - kiln.x(), at[2] - kiln.z()) < kiln.r() + 2) && this.at(at).is(Blocks.CAMPFIRE)) {
            this.block(at, this.at(at).setValue(CampfireBlock.LIT, false));
         }
      }
      for (int[] at : this.place.glows) {
         if ((kiln == null || Math.hypot(at[0] - kiln.x(), at[2] - kiln.z()) < kiln.r() + 2) && this.at(at).is(Blocks.SHROOMLIGHT)) {
            this.block(at, COLD);
         }
      }
      for (int[] at : this.place.lamps) {
         if ((kiln == null || Math.hypot(at[0] - kiln.x(), at[2] - kiln.z()) < kiln.r() + 8) && this.at(at).is(Blocks.LIGHT)) {
            this.block(at, this.at(at).setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 7));
         }
      }
   }

   void ending(int t) {
      GateStage s = this.stage;
      ServerLevel level = s.level;
      if (t == 0) {
         for (int group : new int[] {1, 2, RAISED}) {
            for (FloorMob mob : s.group(group)) {
               mob.roomHurt(mob.getMaxHealth() * 9);
            }
         }
         s.mood(GREY);
         if (this.seated != null) {
            this.seated.discard();
            this.seated = null;
         }
         if (this.plug != null && this.opening < 0) {
            this.opening = 50;
         }
         this.look(0);
      }
      this.runDown(t);
      // the fires: nearest first, the Mother Kiln last
      List<Oven> order = new ArrayList<>(this.ovens);
      order.sort(java.util.Comparator.comparingDouble(o -> o.kiln.r() > 6 ? 1000 : Math.hypot(o.kiln.x(), o.kiln.z() - GateD1Place.CZ)));
      for (int i = 0; i < order.size(); i++) {
         if (t == 8 + i * 13) {
            Oven oven = order.get(i);
            oven.flame.state(3);
            oven.damper.state(3);
            this.out(oven.kiln);
            s.sound(SoundEvents.FIRE_EXTINGUISH, oven.kiln.heatX(), 2, oven.kiln.heatZ(), 2.6F, 0.4F);
            Vec3 at = s.world(oven.kiln.outX(oven.kiln.r() + 1, 0), 1.5, oven.kiln.outZ(oven.kiln.r() + 1, 0));
            level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 40, 0.8, 0.8, 0.8, 0.02);
         }
      }
      if (t == 66) {
         this.out(null);
      }
      if (t == 78) {
         s.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, 2, 1, GateD1Place.CZ, 4.0F, 0.9F);
      }
      if (t == 90) {
         s.mood(RAINS);
         // one sheet goes with each who is here (client: it hangs round whoever looks)
         s.prop("rain", 0, 0, GateD1Place.CZ, 0, 0);
         this.crowd.state(2);
      }
      if (t >= 90 && t < 235 && t % 8 == 0) {
         for (var p : s.watchers()) {
            level.playSound(null, p.getX(), p.getY() + 6, p.getZ(), SoundEvents.WEATHER_RAIN, net.minecraft.sounds.SoundSource.AMBIENT, t < 200 ? 0.8F : 0.4F, 0.9F);
         }
         for (Oven oven : this.ovens) {
            Vec3 at = s.world(oven.kiln.x(), oven.kiln.h() * 0.4, oven.kiln.z());
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 3, oven.kiln.r() * 0.7, 3, oven.kiln.r() * 0.7, 0.01);
         }
      }
      if (t >= 100 && t < 200 && t % 7 == 0) {
         s.sound(SoundEvents.MUD_STEP, Sculpt.hash(t, 1, 1) * 50 - 25, 4, GateD1Place.CZ - 18 * Sculpt.hash(t, 2, 1), 1.6F, 0.5F);
      }
      if (t == 196) {
         s.sound(SoundEvents.DECORATED_POT_PLACE, 0, 1, GateD1Place.CZ, 1.6F, 1.4F);
         s.prop("wetbowl", 2.3, 0.02, GateD1Place.CZ - 0.2, 0, 0);
         if (this.sitter != null) {
            this.sitter.state(3);
         }
      }
      if (t == 202) {
         s.mood(CLEARS);
         s.say("rain");
      }
   }

   /** The Potter comes to the middle as a top does that runs down, and goes into the wheel. */
   private void runDown(int t) {
      GateStage s = this.stage;
      Mob lord = s.lord();
      if (this.lastPotter != null) {
         return;
      }
      if (lord != null && !lord.isRemoved() && t < 66) {
         Vec3 to = s.world(0, 0, GateD1Place.CZ), at = lord.position();
         double k = Math.min(1, 1.7 / Math.max(1, 58 - t));
         lord.setPos(at.x + (to.x - at.x) * k, at.y + (to.y - at.y) * k, at.z + (to.z - at.z) * k);
         lord.setYRot(net.minecraft.util.Mth.approachDegrees(lord.getYRot(), 0, 5));
         return;
      }
      boolean china = lord instanceof GateD1Potter p && p.flag(GateD1Potter.CHINA);
      if (t > 1) {
         this.lastPotter = s.prop(china ? "potter_china" : "potter", 0, 0, GateD1Place.CZ, 0, 2);
      }
   }
}
