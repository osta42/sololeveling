package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate b4, Thornkeep (docs/gates/b4-thornkeep.md): a castle asleep in briars, its knights still at table. Its Lord is the pack's
 * Overgrown Colossus; the feast and the thorns round it are the gate's.
 */
public final class GateB4 extends GatePlan {
   /** Moods: the long dusk; its last hour; the roses open; every candle is out and it is evening at last. */
   public static final int DUSK = 0, LATE = 1, ROSES = 2, REST = 3;
   /** Ticks into the ending: the first rose, the last, and when they lie down. */
   static final int FIRST_ROSE = 24, LIE = 120;
   static final String COLOSSUS = "legendary_monsters:overgrown_colossus";
   private static DeferredHolder<EntityType<?>, EntityType<GateB4Folk.Trencherman>> trencherman;
   private static DeferredHolder<EntityType<?>, EntityType<GateB4Folk.Pricket>> pricket;
   private static DeferredHolder<EntityType<?>, EntityType<GateB4Folk.Rambler>> rambler;
   private static DeferredHolder<EntityType<?>, EntityType<GateB4Folk.Marshal>> marshal;
   private static DeferredHolder<EntityType<?>, EntityType<GateB4Seneschal>> seneschal;

   public GateB4() {
      super("b4", 0xA8C870);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:rose_bush", 16, 32), GateSpoils.e("minecraft:glow_berries", 24, 48), GateSpoils.e("silentgems:garnet", 4, 6));
   }

   static EntityType<GateB4Folk.Rambler> rambler() {
      return rambler.get();
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-64, -8, -70, 64, 58, 64);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 51);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateB4Place.HEART);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, 11);
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear) {
      return clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, 16) : this.heart();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateB4Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.MOSSY_STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.MANGROVE_ROOTS);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.SPORE_BLOSSOM_AIR;
   }

   /** Now and then a bell for a meal, from very far in. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x + (level.random.nextDouble() - 0.5) * ring, at.y + ring * 0.6, at.z, 1, 0.1, 0.1, 0.1, 0);
      if (now % 700 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.BELL_BLOCK, net.minecraft.sounds.SoundSource.AMBIENT, 0.6F, 0.6F);
      }
   }

   @Override
   public int fallBelow() {
      return -5;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateB4Place.edge(x, z) < 0.92 && y < 3;
   }

   /** The castle stands as it stood: only what lies on the lawn can be dug. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return at.getY() >= 0 && at.getZ() > GateB4Place.FRONT + 4 && GateB4Place.edge(at.getX(), at.getZ()) < 0.92;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateB4Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateB4Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return shape.startsWith("briar") ? 170.0 : switch (shape) {
         case "stand", "taper", "hedge" -> 70.0;
         default -> 44.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("drive", 0, 0.5, 51, 180, -9), new View("lawn", -22, 0.5, 50, 218, -10), new View("gate", 0, 0.5, 33, 180, -8), new View("court", 0, 0.5, 21, 180, -8), new View("courtside", -34, 0.5, 20, 246, -6),
         new View("courtwest", 34, 0.5, 20, 114, -6), new View("hall", 0, 0.5, 0, 180, -4), new View("table", -5, 0.5, -3, 140, 4), new View("hallback", 5, 0.5, -26, 20, -6), new View("kitchen", 40, 0.5, -7, 180, 0), new View("hearth", 33, 0.5, -10, 250, 0),
         new View("roses", -40, 0.5, -7, 170, 4), new View("turret", -46, 0.5, -15.5, 180, 4), new View("rosecourt", 0, 0.5, -31, 180, -14), new View("keep", 12, 0.5, -34, 158, -22), new View("back", 0, 0.5, -57, 0, -8), new View("high", 56, 48, 60, 137, 32),
         new View("hack", 0, 0.5, -36, 180, 0, 13, "trencherman", GateB4Folk.Trencherman.HACK), new View("turns", 0, 0.5, -36, 180, 0, 13, "trencherman", GateB4Folk.Trencherman.TURNS), new View("platter", 0, 0.5, -36, 180, 0, 12, "trencherman", GateB4Folk.Trencherman.PLATTER),
         new View("spill", 0, 0.5, -36, 180, 0, 12, "pricket", GateB4Folk.Pricket.SPILL), new View("flare", 0, 0.5, -36, 180, 0, 19, "pricket", GateB4Folk.Pricket.FLARE),
         new View("whip", 0, 0.5, -36, 180, 0, 19, "rambler", GateB4Folk.Rambler.WHIP), new View("pounce", 0, 0.5, -36, 180, 0, 14, "rambler", GateB4Folk.Rambler.POUNCE),
         new View("spit", 0, 0.5, -36, 180, -4, 16, "marshal", GateB4Folk.Marshal.SPIT), new View("round", 0, 0.5, -36, 180, -4, 20, "marshal", GateB4Folk.Marshal.ROUND), new View("seat", 0, 0.5, -36, 180, -4, 26, "marshal", GateB4Folk.Marshal.SEAT),
         new View("carve", 0, 0.5, -34, 180, -10, 17, "seneschal", GateB4Seneschal.CARVE), new View("slice", 0, 0.5, -34, 180, -10, 19, "seneschal", GateB4Seneschal.SLICE), new View("cover", 0, 0.5, -34, 180, -10, 12, "seneschal", GateB4Seneschal.COVER),
         new View("serve", 0, 0.5, -34, 180, -10, 22, "seneschal", GateB4Seneschal.SERVE), new View("wax", 0, 0.5, -34, 180, -10, 20, "seneschal", GateB4Seneschal.WAX), new View("toast", 0, 0.5, -34, 180, -10, 28, "seneschal", GateB4Seneschal.TOAST));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      trencherman = FloorMob.type("gb4", "trencherman", GateB4Folk.Trencherman::new, 0.95F, 2.5F);
      pricket = FloorMob.type("gb4", "pricket", GateB4Folk.Pricket::new, 0.8F, 1.7F);
      rambler = FloorMob.type("gb4", "rambler", GateB4Folk.Rambler::new, 1.1F, 1.2F);
      marshal = FloorMob.type("gb4", "marshal", GateB4Folk.Marshal::new, 1.3F, 3.3F);
      seneschal = FloorMob.type("gb4", "seneschal", GateB4Seneschal::new, 1.8F, 5.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(trencherman.get(), FloorMob.stats(1.5, 1.1, 0.23).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).build());
      event.put(pricket.get(), FloorMob.stats(0.9, 1.0, 0.27).build());
      event.put(rambler.get(), FloorMob.stats(1.1, 1.0, 0.31).build());
      event.put(marshal.get(), FloorMob.stats(3.4, 1.3, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
      event.put(seneschal.get(), GateLord.lord(Rank.B, 1.7, 0.23).build());
   }

   @Override
   public int enemies() {
      return 19;
   }

   @Override
   public int sight() {
      return 10;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateB4Feast f = new GateB4Feast(stage);
      int side = f.place.side;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT, purge = !hold && !hunt;
      for (int i = 0; i < GateB4Place.BRIARS.length; i++) {
         f.briars.add(stage.prop("briar" + i, 0, 0, 0, 0, 0));
      }
      for (int s = -1; s <= 1; s += 2) {
         f.lights.add(stage.prop("board", s * GateB4Place.BOARD, 0, (GateB4Place.BOARD0 + GateB4Place.BOARD1) / 2.0, 0, 0));
         f.lights.add(stage.prop("crown", s * 9, 7.4, -14, s * 20, 0));
      }
      for (double[] at : GateB4Place.STANDS) {
         f.stand(at[0], at[1], at[2]);
      }
      double[] t = f.place.turret();
      f.wheel = stage.prop("wheel", t[0], 0, t[1], 20 * side, 0, 1.6F, 1.8F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, t[0], 1, t[1], 1.2F, 0.6F);
            stage.say("wheel");
            stage.find(hunter);
         }
      });
      // who will not wake: every seat that no one gets up from
      int seated = hold ? 0 : stage.count(hunt ? 2 : 4);
      for (int i = 0; i < 9 && seated + i < GateB4Place.SEATS; i++) {
         double[] at = GateB4Place.seat(GateB4Place.SEATS - 1 - i);
         f.sitters.add(stage.prop("sitter", at[0], 0, at[1], (float)at[2], 0));
      }
      if (hold) {
         BlockPos at = this.anchor(stage.arrangement);
         f.taper = stage.prop("taper", at.getX(), at.getY(), at.getZ(), 0, 20);
         this.kitchen(stage, f, false);
         return;
      }
      if (purge) {
         f.hedge = stage.prop("hedge", 0, 0, GateB4Place.NORTH - 2, 0, 0);
         f.shut();
      }
      int[] k = {2};
      double cx = 14 * side, cz = 12;
      this.put(stage, f, 1, rambler.get(), stage.count(hunt ? 1 : 3), cx, cz, 10, k);
      this.put(stage, f, 1, pricket.get(), stage.count(hunt ? 1 : 2), cx, cz, 10, k);
      this.put(stage, f, 1, trencherman.get(), stage.count(hunt ? 1 : 2), cx, cz, 10, k);
      // at table
      for (int i = 0; i < seated; i++) {
         double[] at = GateB4Place.seat(i);
         stage.add(2, trencherman.get(), at[0], 0, at[1], (float)at[2]);
      }
      int[] m = {5};
      int elites = stage.elites(1);
      for (int i = 0; i < elites; i++) {
         stage.add(2, marshal.get(), (i % 2 == 0 ? 0 : 2.4) * side, 0, -21.5 + 4 * i, 0);
      }
      this.put(stage, f, 2, pricket.get(), Math.max(1, stage.count(hunt ? 1 : 2) - (elites - 1)), 0, -13, 7, m);
      this.put(stage, f, 2, rambler.get(), stage.count(1), 0, -13, 7, m);
      this.kitchen(stage, f, !hunt);
   }

   private void put(GateStage stage, GateB4Feast f, int group, EntityType<? extends FloorMob> type, int count, double x, double z, double r, int[] k) {
      for (int i = 0; i < count; i++) {
         double[] at = f.spot(x, z, r, k);
         stage.add(group, type, at[0], at[1], at[2], GateB4Feast.yaw(-at[0] * 0.3, 1));
      }
   }

   /** The side way: who is still cooking; in a red gate somebody from elsewhere has come in out of the dark. */
   private void kitchen(GateStage stage, GateB4Feast f, boolean folk) {
      double[] at = f.place.kitchen();
      if (stage.red) {
         Mob guest = stage.pack("cataclysm:coralssus", at[0], 0, at[1] - 3, 0);
         if (guest == null) {
            stage.add(3, marshal.get(), at[0], 0, at[1] - 3, 0);
         }
      } else if (folk) {
         int[] k = {3};
         this.put(stage, f, 3, trencherman.get(), stage.count(1), at[0], at[1], 6.5, k);
         this.put(stage, f, 3, pricket.get(), stage.count(2), at[0], at[1], 6.5, k);
         this.put(stage, f, 3, rambler.get(), stage.count(1), at[0], at[1], 6.5, k);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateB4Feast f = GateB4Feast.of(stage);
      if (f == null) {
         return;
      }
      int two = stage.elites(1) > 1 ? 1 : 0;
      // Trenchermen, Prickets, Ramblers, the Marshal
      int[] n = switch (wave) {
         case 1 -> new int[] {0, 1, 2, 0};
         case 2 -> new int[] {3, 1, 0, 0};
         case 3 -> new int[] {1, 2, 1, 0};
         case 4 -> new int[] {1, 1, 0, 1 + two};
         case 5 -> new int[] {2, 1, 2, 0};
         default -> new int[] {3, 2, 1, 0};
      };
      BlockPos taper = this.anchor(stage.arrangement);
      int[] k = {wave * 3};
      int put = 0;
      for (int kind = 0; kind < 4; kind++) {
         EntityType<? extends FloorMob> type = kind == 0 ? trencherman.get() : kind == 1 ? pricket.get() : kind == 2 ? rambler.get() : marshal.get();
         int count = kind == 3 ? n[kind] : stage.count(n[kind]);
         for (int i = 0; i < count; i++, put++) {
            // knights from the far end of the hall, so that there is time to meet them, the rest out of the thorns to both sides
            boolean hall = kind == 0 || kind == 3;
            double[] p = hall ? f.spot(0, -20, 6, k) : f.spot((put + wave) % 2 == 0 ? 33 : -33, 11, 7, k);
            FloorMob mob = stage.add(stage.waveGroup(), type, p[0], p[1], p[2], GateB4Feast.yaw(taper.getX() - p[0], taper.getZ() - p[2]));
            if (mob != null) {
               mob.rouse();
            }
         }
      }
      stage.sound(SoundEvents.BELL_BLOCK, 0, 6, -10, 4.0F, 0.6F + wave * 0.05F);
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateB4Feast f = GateB4Feast.of(stage);
      if (f == null) {
         return;
      }
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      // from here on the thorns come for the hunters, not for the candle
      if (hold) {
         stage.drawn = false;
      }
      f.open();
      double z = hold ? 3.5 : GateB4Place.HEART - 5;
      Mob he = stage.lord(COLOSSUS, 0, 0, z, 0);
      if (he == null) {
         he = stage.lord(seneschal.get(), 0, 0, z, 0);
      }
      stage.sound(SoundEvents.ROOTED_DIRT_BREAK, 0, 1, z, 5.0F, 0.4F);
      stage.sound(SoundEvents.RAVAGER_ROAR, 0, 3, z, 3.0F, 0.5F);
      for (int i = 0; i < 6; i++) {
         double r = 1.5 + i;
         stage.after(1 + i * 5, () -> {
            for (int n = 0; n < 12; n++) {
               double a = n * Math.PI / 6 + r;
               Vec3 at = stage.world(Math.cos(a) * r, 0.3, z + Math.sin(a) * r);
               stage.level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()), at.x, at.y, at.z, 6, 0.3, 0.5, 0.3, 0.1);
            }
            stage.sound(SoundEvents.SWEET_BERRY_BUSH_BREAK, 0, 1, z, 3.0F, 0.5F);
         });
      }
   }

   @Override
   protected void opened(GateStage stage) {
      GateB4Feast f = GateB4Feast.of(stage);
      if (f != null) {
         f.open();
      }
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      stage.sound(SoundEvents.BELL_BLOCK, 0, 14, -14, 5.0F, 0.6F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateB4Feast f = GateB4Feast.of(stage);
      if (f == null) {
         return;
      }
      f.phase(phase);
      stage.sound(SoundEvents.BELL_BLOCK, 0, 14, -30, 6.0F, 0.5F);
      Mob lord = stage.lord();
      if (lord == null) {
         return;
      }
      if (!(lord instanceof GateLord)) {
         // the pack's own body has no turn to show: the thorns show it
         Fx.ring(stage.level, lord.getX(), lord.getY() + 0.4, lord.getZ(), GateB4Feast.HIP);
         stage.level.sendParticles(ParticleTypes.CHERRY_LEAVES, lord.getX(), lord.getY() + 3, lord.getZ(), 80, 2.0, 1.5, 2.0, 0.05);
         stage.sound(SoundEvents.ROOTED_DIRT_BREAK, stage.x(lord.getX()), 1, stage.z(lord.getZ()), 5.0F, 0.4F);
         for (var hunter : stage.hunters()) {
            if (hunter.distanceToSqr(lord) < 49) {
               Fight.throwBack(hunter, lord.getX(), lord.getZ(), 4, 0.35);
            }
         }
      }
      double x = stage.x(lord.getX()), z = stage.z(lord.getZ());
      for (int i = 0; i < 8; i++) {
         double a = i * Math.PI / 4 + 0.3;
         f.sow(x + Math.cos(a) * 9, z + Math.sin(a) * 9, 30 + i * 2);
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateB4Feast f = GateB4Feast.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0 && stage.clear != GateRoll.Clear.HOLD) {
         double[] at = f.place.kitchen();
         f.call(1, 14 * f.place.side, 12, 17, 11);
         f.call(2, 0, -14, 26, 13);
         f.call(3, at[0], at[1], 9, 10);
      }
      if (f.taper != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.taper.state() != left) {
            f.taper.state(left);
         }
      }
      if (stage.age % 90 == 0) {
         stage.sound(SoundEvents.FIRE_AMBIENT, 48 * f.place.side, 1, -16, 1.6F, 0.9F);
      }
      if (stage.age % 520 == 200) {
         // someone at table turns over in his sleep
         stage.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), -12, 1, -14, 2.0F, 0.6F);
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.mood() == DUSK) {
         stage.mood(LATE);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 270;
   }

   /** The briars flower, and the knights lie down. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateB4Feast f = GateB4Feast.of(stage);
      if (f == null) {
         return;
      }
      if (t == 0) {
         f.open();
         stage.sound(SoundEvents.ROOTED_DIRT_BREAK, 0, 8, -40, 6.0F, 0.4F);
      }
      if (t == FIRST_ROSE) {
         stage.mood(ROSES);
      }
      if (t >= FIRST_ROSE && (t - FIRST_ROSE) % 9 == 0) {
         // from the keep outwards, one briar after another
         int i = (t - FIRST_ROSE) / 9;
         int[] order = {3, 9, 2, 6, 5, 4, 0, 1, 7, 8};
         if (i < order.length) {
            f.briars.get(order[i]).state(1);
            stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0, 14, -40 + i * 8, 5.0F, 0.6F + i * 0.07F);
         }
      }
      if (t >= FIRST_ROSE + 20 && t % 4 == 0) {
         for (var hunter : stage.watchers()) {
            stage.level.sendParticles(ParticleTypes.CHERRY_LEAVES, hunter.getX(), hunter.getY() + 7, hunter.getZ(), 10, 9, 2, 9, 0);
         }
      }
      if (t == LIE) {
         stage.mood(REST);
         stage.sound(SoundEvents.BELL_BLOCK, 0, 14, -14, 6.0F, 0.5F);
      }
      if (t >= LIE && (t - LIE) % 8 == 0) {
         int i = (t - LIE) / 8;
         if (i < f.sitters.size()) {
            f.sitters.get(i).state(1);
            stage.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), stage.x(f.sitters.get(i).getX()), 1, stage.z(f.sitters.get(i).getZ()), 3.0F, 0.5F);
         }
         if (i < f.lights.size()) {
            f.lights.get(i).state(1);
            stage.sound(SoundEvents.CANDLE_EXTINGUISH, stage.x(f.lights.get(i).getX()), 3, stage.z(f.lights.get(i).getZ()), 3.0F, 0.8F);
         }
         if (i < f.stands.size() && f.stands.get(i).at < 0) {
            f.stands.get(i).prop.state(3);
         }
      }
      if (t == LIE + 40) {
         f.wheel.state(2);
      }
      if (t == 190 || t == 206 || t == 226) {
         // a nightingale
         stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 14, 9, -34, 2.5F, t == 190 ? 1.2F : t == 206 ? 1.5F : 1.78F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateB4Feast.forget(stage);
   }
}
