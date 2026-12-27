package com.hollowcrown;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * The Westgate of the town that was carried off (docs/overhaul/VALLEY-JOURNEY.md, sections 5 and 9.3): the gate, two streets
 * of footings behind it and a street of cellars below. {@link WestgateBuild} draws it; here are its guards and the rule of its
 * captain.
 *
 * <p>The rule. When somebody hangs back (beyond the gate from the Gate Sergeant, far from him or up on a tower), and once in any
 * case when he has lost a third and two thirds of his health, he calls, steps back to his own side and the portcullis falls. While
 * it is down no blow from the other side reaches him, he gets his breath back if nobody is on his side, and two archers stand up
 * on the gate. One winch lifts it high enough to walk under and slips after a while, both raise it for good. It also comes up by
 * itself, and one can always walk round: the town wall is gone. So nobody is ever shut in or out.
 */
final class ValeSiteWestgate extends WasteSite {
   /** How near a hunter wakes him. */
   static final double WAKES = 9;
   /** The portcullis: its column, its five blocks of width, and its bottom row over the middle's ground when it is down. */
   static final int LINE = -18, NORTH = -6, SOUTH = -2, FOOT = -3, ROWS = 5;
   /** The two winches: dx, height over the middle's ground, dz of the drum's middle. */
   static final int[][] WINCHES = {{-20, 3, -8}, {-20, 0, 3}};
   /** Where the Sergeant stands behind it. */
   private static final double POST_X = -10, POST_Z = -4;
   /** Ticks from his call to the fall; the portcullis lies at most this long; one winch holds it this long; between two calls after it came up by itself and after it was raised. */
   static final int CALL = 40, LIES = 800, HOLDS = 300, AGAIN = 400, RAISED = 900;
   private static final double FAR = 11, HIGH = 5;
   private static final String ARCHER = LordGround.TAG + "archer";

   ValeSiteWestgate() {
      super("westgate");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   @Override
   int clearing() {
      return 3;
   }

   @Override
   void build(WasteKit k) {
      new WestgateBuild(k).all();
   }

   @Override
   List<Guards> companies() {
      WasteHostiles.Who guard = WasteHostiles.who(WasteHostiles.LM + "haunted_guard", EntityType.VINDICATOR), knight = WasteHostiles.who(WasteHostiles.LM + "haunted_knight", EntityType.WITHER_SKELETON),
            door = WasteHostiles.who(WasteHostiles.BIC + "door_knight", EntityType.VINDICATOR);
      return List.of(new Guards(false, guard, guard, WasteHostiles.DECREPIT, WasteHostiles.DECREPIT), new Guards(false, knight, guard, guard, WasteHostiles.THRASHER),
            new Guards(true, guard, guard, WasteHostiles.THRASHER), new Guards(true, door, guard, door));
   }

   @Override
   LordGround.Lord lord() {
      return new LordGround.Lord("gate-sergeant", WasteHostiles.LM + "haunted_knight", EntityType.WITHER_SKELETON, 12000, 150).at(POST_X, POST_Z, 90).back(72000).size(1.45).loot("waste/chests/ruin");
   }

   /** A thin smoke from the tower that still stands. */
   @Override
   void sign(FarSigns.Brush brush) {
      if (brush.now() % 3 == 0) {
         brush.smoke(-20.5, -11.5, 16, 0.04);
      }
   }

   // ---- the rule

   /** Rows the portcullis has come down: 0 up in its slot, 5 on the sill. */
   private int down;
   private int want, next, calls, lies, slips;
   private double healed;
   /** The tick at which it falls, 0 while he has not called; `free` is when he may call again. */
   private int falls, free;
   private final boolean[] turned = new boolean[2];

   int down() {
      return this.down;
   }

   boolean called() {
      return this.falls > 0;
   }

   private void still() {
      this.want = this.falls = this.free = this.next = this.calls = this.lies = this.slips = 0;
      this.healed = 0;
      this.turned[0] = this.turned[1] = false;
   }

   private int base() {
      return Terrain.height(this.x, this.z);
   }

   private BlockPos at(int dx, int up, int dz) {
      return new BlockPos(this.x + dx, this.base() + up, this.z + dz);
   }

   static BlockState bar(int dz) {
      return Blocks.IRON_BARS.defaultBlockState().setValue(CrossCollisionBlock.NORTH, true).setValue(CrossCollisionBlock.SOUTH, true);
   }

   /** Every block of the portcullis and its slot as it is when it has come down so many rows. */
   private void show(ServerLevel level, int rows) {
      this.down = rows;
      for (int h = 0; h < 2 * ROWS; h++) {
         boolean iron = h >= ROWS - rows && h < 2 * ROWS - rows;
         for (int dz = NORTH; dz <= SOUTH; dz++) {
            BlockPos p = this.at(LINE, FOOT + h, dz);
            BlockState should = iron ? bar(dz) : Blocks.AIR.defaultBlockState();
            if (level.getBlockState(p) != should) {
               level.setBlock(p, should, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
         }
      }
   }

   private boolean loaded(ServerLevel level) {
      return level.isLoaded(this.at(LINE, 0, NORTH)) && level.isLoaded(this.at(LINE, 0, SOUTH));
   }

   /** Whether it hangs in its slot, read from the world. */
   boolean up(ServerLevel level) {
      for (int h = 0; h < 2 * ROWS; h++) {
         for (int dz = NORTH; dz <= SOUTH; dz++) {
            if (level.getBlockState(this.at(LINE, FOOT + h, dz)).is(Blocks.IRON_BARS) != h >= ROWS) {
               return false;
            }
         }
      }
      return true;
   }

   /** After a restart in the middle of a fight nobody has told it that the fight is over: put right when somebody comes near. */
   @Override
   void seen(ServerLevel level) {
      LordGround.Fight f = LordGround.fight(this);
      if (!(f.begun && f.body != null) && this.loaded(level) && !this.up(level)) {
         this.show(level, 0);
      }
      if (f.body != null && !f.begun && Math.hypot(f.body.getX() - this.x - POST_X, f.body.getZ() - this.z - POST_Z) > 4) {
         f.body.getNavigation().moveTo(this.x + POST_X, this.base(), this.z + POST_Z, 1);
      }
   }

   @Override
   double wakes(Mob lord) {
      return WAKES;
   }

   /** He minds his gate and not who reads what is pasted up in the arch. */
   @Override
   void risen(ServerLevel level, Mob lord) {
      sight(lord, WAKES);
      lord.restrictTo(this.at((int)POST_X, 0, (int)POST_Z), 3); // or he would stroll into the arch, and wake there
   }

   private static void sight(Mob lord, double blocks) {
      AttributeInstance a = lord.getAttribute(Attributes.FOLLOW_RANGE);
      if (a != null) {
         a.setBaseValue(blocks);
      }
   }

   @Override
   void begun(ServerLevel level, Mob lord) {
      lord.clearRestriction();
      sight(lord, 48);
      this.still();
      this.show(level, 0);
      this.free = 160;
   }

   @Override
   void ended(ServerLevel level, boolean won) {
      this.still();
      if (this.loaded(level)) {
         if (this.down > 0) {
            this.sound(level, LINE, 1, -4, SoundEvents.CHAIN_PLACE, 2, 0.6F);
         }
         this.show(level, 0);
      }
   }

   /** On his side of the portcullis, by where one stands. */
   private boolean inside(double worldX) {
      return worldX > this.x + LINE + 0.5;
   }

   private boolean beside(Entity lord, Entity e) {
      return this.inside(lord.getX()) == this.inside(e.getX());
   }

   private boolean hangsBack(Mob lord, ServerPlayer p) {
      double off = Math.hypot(p.getX() - lord.getX(), p.getZ() - lord.getZ());
      // blade to blade across the line itself is not hanging back
      return off > FAR || off > 5 && !this.beside(lord, p) || p.getY() - lord.getY() > HIGH;
   }

   @Override
   void fighting(ServerLevel level, Mob lord, List<ServerPlayer> hunters, int tick) {
      this.next = tick;
      this.slide(level, tick);
      if (this.falls > 0) {
         this.calling(level, lord, hunters, tick);
         return;
      }
      if (this.want > 0) {
         this.lying(level, lord, hunters, tick);
         return;
      }
      double left = lord.getHealth() / lord.getMaxHealth();
      boolean must = this.calls == 0 && left < 0.67 || this.calls == 1 && left < 0.34;
      if (!hunters.isEmpty() && tick % 5 == 0 && (must || tick >= this.free && hunters.stream().anyMatch(p -> this.hangsBack(lord, p)))) {
         this.calls += must ? 1 : 0;
         this.falls = tick + CALL;
         this.sound(level, lord.getX() - this.x, lord.getY() - this.base() + 2, lord.getZ() - this.z, SoundEvents.BELL_BLOCK, 3, 0.7F);
         this.sound(level, LINE, 4, -4, SoundEvents.CHAIN_BREAK, 2.5F, 0.6F);
         if (!this.inside(lord.getX())) {
            lord.setTarget(null);
         }
      }
   }

   /** Two seconds in which one can still get through, or out of the way. */
   private void calling(ServerLevel level, Mob lord, List<ServerPlayer> hunters, int tick) {
      if (!this.inside(lord.getX()) || Math.hypot(lord.getX() - this.x - POST_X, lord.getZ() - this.z - POST_Z) > 7) {
         lord.getNavigation().moveTo(this.x + POST_X, this.base(), this.z + POST_Z, 1.7);
      }
      if (tick % 8 == 0) {
         this.sound(level, LINE, 4, -4, SoundEvents.CHAIN_STEP, 2, 0.5F);
      }
      BlockParticleOption dust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.ANDESITE.defaultBlockState());
      level.sendParticles(dust, this.x + LINE + 0.5, this.base() + FOOT + ROWS - 0.2, this.z - 3.5, 5, 0.1, 0.1, 1.5, 0);
      if (tick < this.falls) {
         return;
      }
      if (lord.getX() < this.x + LINE + 2.5) {
         // he was held up on the way, or stands in the gateway itself: he is back at his post all the same
         level.sendParticles(ParticleTypes.CLOUD, lord.getX(), lord.getY() + 1, lord.getZ(), 20, 0.4, 0.8, 0.4, 0.02);
         int px = this.x + (int)POST_X, pz = this.z + (int)POST_Z;
         lord.teleportTo(px + 0.5, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz), pz + 0.5);
      }
      this.falls = 0;
      this.want = ROWS;
      this.lies = tick + LIES;
      this.slips = 0;
      this.healed = 0;
      this.turned[0] = this.turned[1] = false;
      this.tell(hunters, "down", p -> !this.beside(lord, p) || p.getY() - lord.getY() > HIGH);
      if (hunters.stream().anyMatch(p -> this.hangsBack(lord, p))) {
         this.archers(level, hunters);
      }
   }

   private void lying(ServerLevel level, Mob lord, List<ServerPlayer> hunters, int tick) {
      if (this.slips > 0 && tick >= this.slips) {
         this.slips = 0;
         this.turned[0] = this.turned[1] = false;
         this.want = ROWS;
         this.sound(level, LINE, 3, -4, SoundEvents.CHAIN_BREAK, 2.5F, 0.6F);
      }
      if (tick >= this.lies) {
         this.raise(level, hunters, tick + AGAIN);
         return;
      }
      if (this.slips > 0) {
         return; // the way is open for now, and he fights whom he likes
      }
      if (lord.getTarget() != null && !this.beside(lord, lord.getTarget())) {
         lord.setTarget(null);
         lord.getNavigation().stop();
      }
      if (tick % 10 == 0 && hunters.stream().noneMatch(p -> this.beside(lord, p))) {
         if (this.healed < 0.05) { // no more than a twentieth each time
            this.healed += 0.0025;
            lord.heal(lord.getMaxHealth() * 0.0025F);
         }
         if (lord.getTarget() == null && Math.hypot(lord.getX() - this.x - POST_X, lord.getZ() - this.z - POST_Z) > 4) {
            lord.getNavigation().moveTo(this.x + POST_X, this.base(), this.z + POST_Z, 1);
         }
      }
   }

   private void raise(ServerLevel level, List<ServerPlayer> hunters, int until) {
      this.want = 0;
      this.slips = 0;
      this.free = until;
      this.tell(hunters, "both", p -> true);
      this.sound(level, LINE, 3, -4, SoundEvents.CHAIN_PLACE, 2.5F, 0.7F);
   }

   /** A row every other tick down, every fourth up. Nobody is left in the bars. */
   private void slide(ServerLevel level, int tick) {
      if (this.down == this.want || this.down > this.want && tick % 4 != 0 || this.down < this.want && tick % 2 != 0) {
         return;
      }
      if (this.down < this.want) {
         AABB way = AABB.encapsulatingFullBlocks(this.at(LINE, FOOT, NORTH), this.at(LINE, FOOT + ROWS - 1, SOUTH));
         for (Entity e : level.getEntities((Entity)null, way, e -> e.isAlive() && !e.isSpectator())) {
            double half = e.getBbWidth() / 2 + 0.05, to = this.inside(e.getX()) ? this.x + LINE + 1 + half : this.x + LINE - half;
            e.teleportTo(to, e.getY(), e.getZ());
         }
      }
      this.show(level, this.down + Integer.signum(this.want - this.down));
      if (this.down == ROWS) {
         this.sound(level, LINE, FOOT, -4, SoundEvents.ANVIL_LAND, 2.5F, 0.5F);
         level.sendParticles(ParticleTypes.CLOUD, this.x + LINE + 0.5, this.base() + FOOT + 0.2, this.z - 3.5, 24, 0.3, 0.1, 1.8, 0.04);
      } else if (this.down > 0) {
         this.sound(level, LINE, FOOT + ROWS, -4, SoundEvents.CHAIN_STEP, 1.6F, 0.6F);
      }
   }

   /** Two at most, on the gate's roof, for as long as the fight lasts. */
   private void archers(ServerLevel level, List<ServerPlayer> hunters) {
      List<Entity> all = LordGround.fight(this).things;
      all.removeIf(Entity::isRemoved);
      int there = (int)all.stream().filter(e -> e.getTags().contains(ARCHER) && e.isAlive()).count();
      for (int[] p : new int[][] {{-20, 9, -5}, {-20, 9, -3}}) {
         if (there >= 2) {
            return;
         }
         if (WasteHostiles.create(level, WasteHostiles.DECREPIT) instanceof Mob archer) {
            archer.moveTo(this.x + p[0] + 0.5, this.base() + p[1], this.z + p[2] + 0.5, 90, 0);
            if (WasteHostiles.enter(level, archer, WasteHostiles.DECREPIT, ARCHER, true)) {
               all.add(archer);
               sight(archer, 40);
               level.sendParticles(ParticleTypes.POOF, archer.getX(), archer.getY() + 1, archer.getZ(), 12, 0.3, 0.6, 0.3, 0.02);
               hunters.stream().min(java.util.Comparator.comparingDouble(archer::distanceToSqr)).ifPresent(archer::setTarget);
               there++;
            }
         }
      }
   }

   @Override
   boolean open(ServerLevel level, Mob lord, DamageSource source) {
      Entity by = source.getEntity();
      if (by == null) {
         return true;
      }
      boolean shut = this.want == ROWS && this.down >= 3 && !this.beside(lord, by), high = by.getY() - lord.getY() > HIGH;
      if (shut || high) {
         if (by instanceof ServerPlayer p && level.getGameTime() % 4 == 0) {
            level.playSound(null, lord.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.2F, 0.7F);
            this.tell(List.of(p), shut ? "down" : "high", q -> true);
         }
         return false;
      }
      return true;
   }

   /** Which winch this block belongs to, or -1. */
   private int winch(BlockPos at) {
      for (int i = 0; i < 2; i++) {
         int[] w = WINCHES[i];
         BlockPos p = this.at(w[0], w[1], w[2]);
         if (Math.abs(at.getX() - p.getX()) <= 1 && Math.abs(at.getZ() - p.getZ()) <= 0 && at.getY() == p.getY()) {
            return i;
         }
      }
      return -1;
   }

   @Override
   boolean used(ServerLevel level, ServerPlayer player, BlockPos at, BlockState state) {
      int i = this.winch(at);
      if (i < 0) {
         return false;
      }
      level.playSound(null, at, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.4F, 0.6F);
      level.playSound(null, at, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1, 0.5F);
      if (this.want == 0 && this.slips == 0 || this.turned[i] || !LordGround.fight(this).begun) {
         return true;
      }
      this.turned[i] = true;
      if (this.turned[1 - i]) {
         this.raise(level, List.of(player), this.next + RAISED);
      } else {
         this.want = ROWS - 3;
         this.slips = this.next + HOLDS;
         this.tell(List.of(player), "one", p -> true);
      }
      return true;
   }

   private void tell(List<ServerPlayer> hunters, String line, java.util.function.Predicate<ServerPlayer> who) {
      for (ServerPlayer p : hunters) {
         if (who.test(p) && p.connection != null) {
            p.displayClientMessage(Component.translatable("waste_westgate." + line).withStyle(ChatFormatting.AQUA), true);
         }
      }
   }

   private void sound(ServerLevel level, double dx, double up, double dz, SoundEvent what, float loud, float pitch) {
      level.playSound(null, this.x + dx + 0.5, this.base() + up, this.z + dz + 0.5, what, SoundSource.BLOCKS, loud, pitch);
   }
}
