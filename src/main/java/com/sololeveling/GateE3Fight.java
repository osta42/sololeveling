package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The one rule of The Tollbridge (docs/gates/e3-tollbridge.md, section 2): every push here goes through {@link #push}, and the parapet holds you once. */
final class GateE3Fight {
   private static final Map<GateStage, GateE3Fight> ALL = new WeakHashMap<>();
   /** Ticks from the crack to the fall of a piece, and what is left of a push for one who crouches. */
   static final int CRACKS = 10;
   static final double BRACED = 0.28;

   private final java.lang.ref.WeakReference<GateStage> stage;
   /** Ticks until a cracked piece goes; -1 whole, -2 gone. */
   private final int[] pieces = new int[GateE3Bridge.PIECES.size()];
   /** Who has been pushed, until when the parapet may still have to hold them. */
   private final Map<UUID, Integer> pushed = new HashMap<>();
   private final java.util.Set<UUID> told = new java.util.HashSet<>();
   private boolean once;

   private GateE3Fight(GateStage stage) {
      this.stage = new java.lang.ref.WeakReference<>(stage);
      for (GateE3Bridge.Piece p : GateE3Bridge.PIECES) {
         this.pieces[p.id()] = GateE3Bridge.gone(stage.arrangement, p) ? -2 : -1;
      }
   }

   static GateE3Fight of(GateStage stage) {
      return ALL.computeIfAbsent(stage, GateE3Fight::new);
   }

   static GateE3Fight of(FloorMob mob) {
      return mob.stage instanceof GateStage gate ? of(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   // ---------------------------------------------------------------- pushing

   /** The first time something here is about to push a hunter, they are told what to do about it. */
   static void warn(FloorMob by, ServerPlayer hunter) {
      GateE3Fight fight = of(by);
      if (fight != null && hunter != null && fight.told.add(hunter.getUUID())) {
         hunter.displayClientMessage(Component.translatable("gatee3.brace"), true);
      }
   }

   /** Pushes a hunter this many blocks away from a point: less than a third as far if they crouch. */
   static void push(FloorMob by, ServerPlayer hunter, double fromX, double fromZ, double blocks) {
      boolean braced = hunter.isShiftKeyDown() && hunter.onGround();
      if (braced) {
         blocks *= BRACED;
         Vec3 at = hunter.position();
         hunter.serverLevel().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE_BRICKS.defaultBlockState()), at.x, at.y + 0.1, at.z, 12, 0.3, 0.05, 0.3, 0.1);
         hunter.serverLevel().playSound(null, at.x, at.y, at.z, SoundEvents.GRINDSTONE_USE, net.minecraft.sounds.SoundSource.PLAYERS, 0.5F, 1.3F);
      }
      Fight.throwBack(hunter, fromX, fromZ, blocks, braced ? 0.06 : 0.32);
      GateE3Fight fight = of(by);
      if (fight != null) {
         fight.pushed.put(hunter.getUUID(), hunter.tickCount + 16);
      }
   }

   // ---------------------------------------------------------------- the parapet

   private boolean whole(GateE3Bridge.Piece p) {
      return this.pieces[p.id()] == -1;
   }

   /** The whole piece nearest to a place, if it is nearer than this. */
   GateE3Bridge.Piece at(double x, double z, double reach) {
      GateE3Bridge.Piece best = null;
      for (GateE3Bridge.Piece p : GateE3Bridge.PIECES) {
         double d = p.far(x, z);
         if (d < reach && this.pieces[p.id()] != -2) {
            reach = d;
            best = p;
         }
      }
      return best;
   }

   void crack(GateE3Bridge.Piece p) {
      GateStage stage = this.stage.get();
      if (stage == null || stage.won || !this.whole(p)) {
         return;
      }
      this.pieces[p.id()] = CRACKS;
      stage.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, p.x(), 0.5, p.z(), 1.6F, 0.6F);
      Vec3 at = stage.world(p.x(), 0.8, p.z());
      stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE_BRICKS.defaultBlockState()), at.x, at.y, at.z, 30, (p.x1() - p.x0()) * 0.3 + 0.1, 0.3, (p.z1() - p.z0()) * 0.3 + 0.1, 0.05);
   }

   /** Every piece within this distance of a place. */
   void crackAll(double x, double z, double reach) {
      for (GateE3Bridge.Piece p : GateE3Bridge.PIECES) {
         if (p.far(x, z) <= reach) {
            this.crack(p);
         }
      }
   }

   private void fall(GateStage stage, GateE3Bridge.Piece p) {
      this.pieces[p.id()] = -2;
      for (int x = p.x0(); x <= p.x1(); x++) {
         for (int z = p.z0(); z <= p.z1(); z++) {
            stage.level.setBlock(stage.middle.offset(x, 0, z), Blocks.AIR.defaultBlockState(), 2 | 16);
         }
      }
      float yaw = p.outZ() > 0 ? 0.0F : p.outX() > 0 ? -90.0F : 90.0F;
      stage.prop("wall", p.x(), 0, p.z(), yaw, Math.max(p.x1() - p.x0(), p.z1() - p.z0()) + 1).passing(50);
      stage.sound(SoundEvents.STONE_BREAK, p.x(), 0.5, p.z(), 2.0F, 0.5F);
      stage.after(34, () -> stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, p.x() + p.outX() * 4, -14, p.z(), 0.8F, 0.5F));
   }

   void tick() {
      GateStage stage = this.stage.get();
      if (stage == null || stage.won) {
         return;
      }
      for (GateE3Bridge.Piece p : GateE3Bridge.PIECES) {
         int left = this.pieces[p.id()];
         if (left > 0) {
            this.pieces[p.id()] = left - 1;
         } else if (left == 0) {
            this.fall(stage, p);
         }
      }
      if (this.pushed.isEmpty()) {
         return;
      }
      List<UUID> over = new ArrayList<>();
      for (ServerPlayer hunter : stage.hunters()) {
         Integer until = this.pushed.get(hunter.getUUID());
         if (until == null) {
            continue;
         }
         if (hunter.tickCount > until || until - hunter.tickCount > 20) {
            over.add(hunter.getUUID());
            continue;
         }
         // half a hunter's width is 0.3: this one is against it
         GateE3Bridge.Piece p = stage.y(hunter.getY()) < 1.4 ? this.at(stage.x(hunter.getX()), stage.z(hunter.getZ()), 0.42) : null;
         if (p != null && this.whole(p)) {
            this.crack(p);
            over.add(hunter.getUUID());
            if (!this.once) {
               this.once = true;
               stage.say("once");
            }
         }
      }
      over.forEach(this.pushed::remove);
   }

   // ---------------------------------------------------------------- the ending

   /** The part of an arch between these rows goes, from its road down to the stumps. */
   static void letGo(GateStage stage, int from, int to) {
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
      for (int z = from; z >= to; z--) {
         for (int x = -10; x <= 10; x++) {
            for (int y = 4; y >= -15; y--) {
               at.set(stage.middle.getX() + x, stage.middle.getY() + y, stage.middle.getZ() + z);
               if (!stage.level.getBlockState(at).isAir()) {
                  stage.level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
               }
            }
         }
      }
      // what is left of a pier is full of rubble, not hollow
      for (int pier : GateE3Bridge.PIERS) {
         if (pier > from || pier < to) {
            continue;
         }
         for (int x = -7; x <= 7; x++) {
            for (int z = pier - 1; z <= pier + 1; z++) {
               double h = Sculpt.hash(x, 517, z);
               for (int y = -18; y <= (h > 0.7 ? -15 : h > 0.2 ? -16 : -17); y++) {
                  at.set(stage.middle.getX() + x, stage.middle.getY() + y, stage.middle.getZ() + z);
                  if (stage.level.getBlockState(at).isAir()) {
                     stage.level.setBlock(at, (Sculpt.hash(x, y, z + 40) > 0.6 ? Blocks.MOSSY_COBBLESTONE : Sculpt.hash(x, y, z + 90) > 0.5 ? Blocks.COBBLESTONE : Blocks.ANDESITE).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                  }
               }
            }
         }
      }
   }

   /** Sets everyone who is south of this line down on the square, unhurt. */
   static void carry(GateStage stage, double line) {
      int n = 0;
      for (ServerPlayer player : stage.everyone()) {
         double x = stage.x(player.getX()), z = stage.z(player.getZ());
         n++;
         if (z <= line || player.isCreative() || player.isSpectator()) {
            continue;
         }
         stage.level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.8, player.getZ(), 30, 0.4, 0.7, 0.4, 0.06);
         Vec3 to = stage.world(Math.clamp(x, -5.0, 5.0), 0.1, -18.5 - n % 3 * 1.2);
         player.stopRiding();
         player.fallDistance = 0.0F;
         player.setDeltaMovement(Vec3.ZERO);
         player.teleportTo(stage.level, to.x, to.y, to.z, player.getYRot(), player.getXRot());
         player.fallDistance = 0.0F;
         stage.level.sendParticles(ParticleTypes.CLOUD, to.x, to.y + 0.8, to.z, 40, 0.5, 0.7, 0.5, 0.05);
         stage.level.playSound(null, to.x, to.y, to.z, SoundEvents.BREEZE_JUMP, net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 0.7F);
      }
   }
}
