package com.sololeveling;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What one fight in the Unreaped Field has besides its creatures: its wheat, who sees what, whose turn it is, and the harvest. */
final class GateE2Fight {
   private static final Map<GateStage, GateE2Fight> ALL = new WeakHashMap<>();
   /** Mawkins Old Straw has set out: in no area, and gone with him. */
   static final int RAISED = 9;
   /** Moods the art knows: evening; the harvest and the sunset after it. */
   static final int EVENING = 0, HARVEST = 1;
   final GateStage stage;
   final GateE2Place place;
   final GateE2Wheat.Field wheat;
   final GateE2Sight sight;
   FloorProp hall, hurdle, hung, fall, doll;
   private boolean found;
   private final Set<String> said = new HashSet<>();
   private final Map<UUID, Integer> swings = new HashMap<>(), struckAt = new HashMap<>();
   private final Set<UUID> swung = new HashSet<>();

   GateE2Fight(GateStage stage) {
      this.stage = stage;
      this.place = GateE2Place.of(stage.arrangement);
      this.wheat = new GateE2Wheat.Field(stage, this.place);
      this.sight = new GateE2Sight(stage);
      ALL.put(stage, this);
   }

   static GateE2Fight of(GateStage stage) {
      return ALL.get(stage);
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   /** Says a line the first time only. */
   void once(String key) {
      if (this.said.add(key)) {
         this.stage.say(key);
      }
   }

   // ---------------------------------------------------------------- whose turn it is

   /** So many attack together as there are hunters; and nobody is raked from behind twice within a second and a half. */
   boolean turn(GateE2Folk mob, ServerPlayer hunter) {
      if (mob instanceof GateE2Folk.Mawkin && this.stage.age - this.struckAt.getOrDefault(hunter.getUUID(), -100) < 30) {
         return false;
      }
      int busy = 0;
      for (int group : new int[] {1, RAISED}) {
         for (FloorMob other : this.stage.group(group)) {
            busy += other != mob && other.isAlive() && (other instanceof GateE2Folk.Mawkin ? other.act() == GateE2Folk.Mawkin.RAKE : other.act() == GateE2Folk.Stook.CHAFF || other.act() == GateE2Folk.Stook.LEAP) ? 1 : 0;
         }
      }
      if (busy >= Math.max(1, this.stage.party)) {
         return false;
      }
      if (mob instanceof GateE2Folk.Mawkin) {
         this.struckAt.put(hunter.getUUID(), this.stage.age);
      }
      return true;
   }

   /** A mawkin's arm has come down: the pause until the next counts from here. */
   void struck(GateE2Folk.Mawkin mob) {
      for (ServerPlayer hunter : this.stage.hunters()) {
         if (hunter.distanceToSqr(mob) < 25) {
            this.struckAt.put(hunter.getUUID(), this.stage.age);
         }
      }
   }

   void dust(ServerPlayer hunter) {
      this.sight.dust(hunter, 40);
      hunter.displayClientMessage(net.minecraft.network.chat.Component.translatable("gatee2.dust"), true);
   }

   /** This hunter has begun a blow in this tick. */
   boolean swung(ServerPlayer hunter) {
      return this.swung.contains(hunter.getUUID());
   }

   /** Somewhere seven to eleven blocks from a hunter that no hunter sees now: for a mawkin that finds no way. */
   void elsewhere(FloorMob mob, ServerPlayer hunter) {
      double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
      for (int i = 0; i < 40; i++) {
         double a = this.stage.level.random.nextDouble() * Math.PI * 2, r = 7 + this.stage.level.random.nextDouble() * 4, x = hx + Math.cos(a) * r, z = hz + Math.sin(a) * r;
         if (GateE2Place.away(x, z) > -1.5 || !this.place.fits(x, z, 0.5) || GateE2Place.onFloor(x, z) != GateE2Place.onFloor(hx, hz)) {
            continue;
         }
         Vec3 at = this.stage.world(x, 1.6, z);
         boolean seen = false;
         for (ServerPlayer one : this.stage.hunters()) {
            seen |= GateE2Sight.inView(one.getYRot(), one.getXRot(), at.subtract(one.getEyePosition())) && GateE2Sight.clear(this.stage.level, one.getEyePosition(), at);
         }
         if (!seen) {
            this.stage.move(mob, x, 0, z);
            return;
         }
      }
   }

   // ---------------------------------------------------------------- Old Straw's own

   int raised() {
      return (int)this.stage.group(RAISED).stream().filter(Mob::isAlive).count();
   }

   /** Two are set out by the wall, as far from the hunters as may be. */
   void plant(GateE2Straw lord) {
      int many = this.stage.count(2);
      for (int i = 0; i < many; i++) {
         double best = -1, bx = 0, bz = 0;
         for (int k = 0; k < 24; k++) {
            double a = Math.PI * 2 * k / 24 + i, x = Math.sin(a) * 9.4, z = GateE2Place.CZ + Math.cos(a) * 9.4, near = 99;
            for (ServerPlayer hunter : this.stage.hunters()) {
               near = Math.min(near, Math.hypot(this.stage.x(hunter.getX()) - x, this.stage.z(hunter.getZ()) - z));
            }
            for (FloorMob other : this.stage.group(RAISED)) {
               near = Math.min(near, Math.hypot(this.stage.x(other.getX()) - x, this.stage.z(other.getZ()) - z) * 1.5);
            }
            if (near > best && this.place.fits(x, z, 0.5)) {
               best = near;
               bx = x;
               bz = z;
            }
         }
         if (best < 0) {
            continue;
         }
         GateE2Folk.Mawkin mob = this.stage.add(RAISED, GateE2.MAWKIN.get(), bx, 0, bz, yaw(-bx, GateE2Place.CZ - bz));
         if (mob != null) {
            GateStage.worthless(mob);
            mob.rouse();
            Vec3 at = mob.position();
            this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), at.x, at.y + 0.3, at.z, 20, 0.4, 0.3, 0.4, 0.1);
         }
      }
      this.stage.sound(SoundEvents.ROOTED_DIRT_BREAK, 0, 1, GateE2Place.CZ, 2.0F, 0.5F);
   }

   // ---------------------------------------------------------------- the gap in the wall

   private void gap(BlockState state) {
      for (int x = -2; x <= 2; x++) {
         for (int y = 0; y < 4; y++) {
            this.stage.level.setBlock(this.stage.middle.offset(x, y, -1), state, 2);
         }
      }
   }

   void shut() {
      this.gap(Blocks.BARRIER.defaultBlockState());
      this.hurdle = this.stage.prop("hurdle", 0, 0, -1, 0, 0);
   }

   void letThrough() {
      if (this.hurdle != null && this.hurdle.state() == 0) {
         this.hurdle.state(1);
         this.gap(Blocks.AIR.defaultBlockState());
         this.stage.sound(SoundEvents.FENCE_GATE_OPEN, 0, 1, -1, 2.4F, 0.5F);
         this.stage.after(9, () -> this.stage.sound(SoundEvents.WOOD_FALL, 0, 0, -3, 2.4F, 0.6F));
         this.stage.say("open");
      }
   }

   // ---------------------------------------------------------------- each tick

   void find(FloorProp prop, ServerPlayer hunter) {
      if (this.found || this.stage.won) {
         return;
      }
      this.found = true;
      this.stage.find(hunter);
      this.stage.say("doll");
      prop.state(1);
      this.stage.after(20, prop::discard);
   }

   void tick() {
      ServerLevel level = this.stage.level;
      this.swung.clear();
      for (ServerPlayer hunter : this.stage.hunters()) {
         int now = hunter.swinging ? Math.max(0, hunter.swingTime) : -1, was = this.swings.getOrDefault(hunter.getUUID(), -1);
         this.swings.put(hunter.getUUID(), now);
         if (now >= 0 && (was < 0 || now < was)) {
            this.swung.add(hunter.getUUID());
            if (!this.stage.won && this.stage.y(hunter.getY()) < 2) {
               this.wheat.mow(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()), 0, 2.6, hunter.getYRot(), 120);
            }
         }
         if (this.sight.dusty(hunter) && this.stage.age % 3 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.HAY_BLOCK.defaultBlockState()), hunter.getX(), hunter.getEyeY(), hunter.getZ(), 4, 0.35, 0.25, 0.35, 0);
         }
      }
      if (this.stage.won) {
         return;
      }
      this.wheat.tick();
      if (this.stage.lord() == null && this.stage.age % 60 == 0) {
         List<FloorMob> left = this.stage.group(1).stream().filter(Mob::isAlive).toList();
         if (!left.isEmpty() && left.size() <= 2) {
            for (FloorMob mob : left) {
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), mob.getX(), mob.getY() + 4.6, mob.getZ(), 26, 0.2, 0.9, 0.2, 0.02);
               level.playSound(null, mob.getX(), mob.getY() + 4, mob.getZ(), SoundEvents.PARROT_AMBIENT, net.minecraft.sounds.SoundSource.HOSTILE, 2.2F, 0.5F);
            }
         }
      }
      if (this.hung != null && this.stage.age % 170 == 0) {
         this.stage.sound(SoundEvents.LEASH_KNOT_PLACE, 0, 7, GateE2Place.CZ - 8, 2.0F, 0.5F);
      }
      if (this.stage.age % 230 == 40) {
         double a = level.random.nextDouble() * 6.28;
         this.stage.sound(SoundEvents.PARROT_AMBIENT, this.place.doll[0] + Math.cos(a) * 4, 9, this.place.doll[1] + Math.sin(a) * 4, 1.6F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- the ending

   void ending(int t) {
      GateStage s = this.stage;
      if (t == 0) {
         for (int group : new int[] {1, RAISED}) {
            for (FloorMob mob : s.group(group)) {
               mob.roomHurt(mob.getMaxHealth() * 9);
            }
         }
         if (this.hung != null) {
            this.hung.discard();
            this.hung = null;
         }
         this.letThrough();
         // stands unseen until its moment, and looks which of its plants are still there (GateE2Art)
         this.fall = s.prop("fall" + s.arrangement, 0, 0, 0, 0, 0);
      }
      if (t == 6) {
         s.sound(SoundEvents.TRIDENT_HIT_GROUND, 0, 1, GateE2Place.CZ, 3.0F, 0.5F);
      }
      if (t == 24) {
         this.fall.state(1);
         this.wheat.fall();
         this.hall.state(s.arrangement + 2);
         s.mood(HARVEST);
         for (ServerPlayer p : s.watchers()) {
            s.level.playSound(null, p.blockPosition(), SoundEvents.CROP_BREAK, net.minecraft.sounds.SoundSource.AMBIENT, 2.0F, 0.5F);
            s.level.playSound(null, p.blockPosition(), SoundEvents.GRASS_BREAK, net.minecraft.sounds.SoundSource.AMBIENT, 2.0F, 0.5F);
            s.level.playSound(null, p.blockPosition(), SoundEvents.ELYTRA_FLYING, net.minecraft.sounds.SoundSource.AMBIENT, 0.25F, 0.7F);
         }
      }
      if (t == 34) {
         for (ServerPlayer p : s.watchers()) {
            s.level.playSound(null, p.blockPosition(), SoundEvents.AZALEA_LEAVES_FALL, net.minecraft.sounds.SoundSource.AMBIENT, 2.0F, 0.5F);
         }
      }
      if (t >= 24 && t < 90 && t % 2 == 0) {
         // chaff over everything, blown the way the wheat fell
         for (int i = 0; i < 5; i++) {
            Vec3 at = s.world(s.level.random.nextDouble() * 48 - 24, 0.6 + s.level.random.nextDouble() * 3, s.level.random.nextDouble() * 50 - 24);
            s.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), at.x, at.y, at.z, 4, 1.4, 0.5, 1.4, 0.1);
         }
      }
      if (t == 60) {
         s.prop("coat", 0, GateE2Place.HANG, GateE2Place.CZ - 8 + GateE2Place.BEFORE, 0, 0);
         if (this.found) {
            s.prop("doll", 1.5, GateE2Place.HANG + 1.6, GateE2Place.CZ - 7, 0, 2);
         }
         s.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0, 7, GateE2Place.CZ - 7, 2.0F, 0.6F);
      }
      if (t >= 40 && t % 44 == 0) {
         s.sound(SoundEvents.FENCE_GATE_OPEN, GateE2Place.MX, 10, GateE2Place.MZ + 5, 3.0F, 0.5F);
      }
      if (t == 130 || t == 142 || t == 151) {
         s.sound(SoundEvents.PARROT_AMBIENT, -8, 12, -20, 3.0F, 0.5F);
      }
      if (t == 170) {
         s.say("in");
      }
   }
}
