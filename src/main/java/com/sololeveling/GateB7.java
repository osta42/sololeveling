package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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

/** Gate b7, the Long Odds, and its Lord, the Croupier: he deals the rule of the fight, and it holds for him as well (docs/gates/b7-long-odds.md). */
public final class GateB7 extends GatePlan {
   /** Moods the art knows: the house is open; it closes. */
   static final int NIGHT = 0, CLOSING = 1;
   /** The tick of the ending at which the first lamps go out. */
   static final int LAMPS = 70;
   static DeferredHolder<EntityType<?>, EntityType<GateB7Folk.Punter>> PUNTER;
   static DeferredHolder<EntityType<?>, EntityType<GateB7Folk.Stake>> STAKE;
   static DeferredHolder<EntityType<?>, EntityType<GateB7Folk.Sleight>> SLEIGHT;
   static DeferredHolder<EntityType<?>, EntityType<GateB7Boss>> PITBOSS;
   static DeferredHolder<EntityType<?>, EntityType<GateB7Croupier>> CROUPIER;

   public GateB7() {
      super("b7", 0x3FC98A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:gold_block", 2, 4), GateSpoils.e("minecraft:emerald_block", 1, 3));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-GateB7Place.HALF, -8, -GateB7Place.HALF, GateB7Place.HALF, 46, GateB7Place.HALF);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 57);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateB7Place.CZ);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateB7Place.of(arrangement).build(canvas);
   }

   /** Over the rail, before the water. */
   @Override
   public int fallBelow() {
      return -4;
   }

   /** The table is what the rules are about, and the house round it: nobody digs there. The rest is only a boat. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return at.getY() > 0 && GateB7Place.out(at.getX(), at.getZ()) > GateB7Place.HALL + 3 && Math.abs(at.getX()) < GateB7Place.HOUSE && at.getY() < 14 && at.getZ() > -17;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.STRIPPED_MANGROVE_WOOD, Blocks.DARK_PRISMARINE, Blocks.STRIPPED_BIRCH_LOG);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.FALLING_WATER;
   }

   /** The stone has a landing's planks before it, two lamps and a barrel. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int far = (int)Math.ceil(ring);
      for (int side = -1; side <= 1; side += 2) {
         for (int front = -1; front <= 1; front += 2) {
            BlockPos at = foot.offset(side * 2, 0, front * (far + 1));
            if (level.getBlockState(at).isAir() && level.getBlockState(at.below()).isSolid()) {
               level.setBlock(at, Blocks.SPRUCE_FENCE.defaultBlockState(), 2);
               if (level.getBlockState(at.above()).isAir()) {
                  level.setBlock(at.above(), Blocks.LANTERN.defaultBlockState(), 2);
               }
            }
         }
         BlockPos cask = foot.offset(side * 3, 0, side * far);
         if (level.getBlockState(cask).isAir() && level.getBlockState(cask.below()).isSolid()) {
            level.setBlock(cask, side > 0 ? Blocks.BARREL.defaultBlockState() : Blocks.POTTED_FERN.defaultBlockState(), 2);
         }
      }
   }

   /** In its ring a wheel turns, red and black. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6 + now * 0.02, r = ring * 0.72;
         level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(i % 2 == 0 ? 0xD03038 : 0x3FC98A).toVector3f(), 1.0F), at.x + Math.cos(a) * r, at.y + Math.sin(a) * r, at.z, 1, 0, 0, 0, 0);
      }
   }

   // ---------------------------------------------------------------- for the art

   /** The hull's half width at a place along it, the wheel's axle and the hall's middle. */
   public static double hull(double z) {
      return GateB7Place.hull(z);
   }

   public static double[] cup(int seed, int card, double t) {
      return GateB7Table.cup(seed, card, t);
   }

   public static double out(double len, boolean back, double t) {
      return GateB7Table.out(len, back, t);
   }

   public static final int SHUFFLED = GateB7Table.SHUFFLED, FOLDS = GateB7Table.FOLDS, HALL_Z = GateB7Place.CZ, SEGMENTS = 34, CHIPS = GateB7Bodies.CHIPS, GROUPS = GateB7Shapes.GROUPS;

   // ---------------------------------------------------------------- its shapes

   @Override
   public List<String> shapes() {
      return GateB7Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateB7Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "shore" -> 250.0;
         case "paddle", "leaving" -> 120.0;
         case "red", "black", "wave", "ball" -> 60.0;
         default -> 40.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("raft", 0, 0.5, 57, 180, -12), new View("gangway", -15.5, 0.5, 48, 210, -10), new View("gangeast", 15.5, 0.5, 48, 150, -10), new View("side", -45, 6, 10, 250, 0), new View("deck", 0, 0.5, 27, 180, -4),
         new View("saloon", 0, 0.5, 22, 180, -8), new View("balcony", 14.5, 8.5, 20, 130, 12), new View("arcade", 0, 0.5, 0, 180, -2), new View("machines", 10.5, 0.5, -1, 170, 2), new View("cabinets", 0, 8.5, 0, 180, 2),
         new View("hall", 0, 0.5, -22, 180, -8), new View("halltop", 0, 12, -22, 180, 40), new View("gallery", -19.5, 8.5, 20, 180, 0), new View("boateast", 20, 8.5, 6, 330, 6), new View("boatwest", -20, 8.5, 6, 30, 6), new View("bow", 40, 14, -75, 40, 10), new View("above", 0, 44, 60, 180, 35),
         new View("punter", 0, 0.5, -26, 180, -2, 10, "punter", GateB7Folk.Punter.LUNGE), new View("boss", 0, 0.5, -24, 180, -6, 20, "pitboss", GateB7Boss.PULL),
         new View("rake", 0, 0.5, -24, 180, -12, 17, "croupier", GateB7Croupier.RAKE), new View("deals", 0, 0.5, -24, 180, -14, 20, "croupier", GateB7Croupier.DEALS));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      PUNTER = FloorMob.type("gb7", "punter", GateB7Folk.Punter::new, 0.7F, 2.0F);
      STAKE = FloorMob.type("gb7", "stake", GateB7Folk.Stake::new, 0.9F, 1.7F);
      SLEIGHT = FloorMob.type("gb7", "sleight", GateB7Folk.Sleight::new, 0.8F, 0.9F);
      PITBOSS = FloorMob.type("gb7", "pitboss", GateB7Boss::new, 1.4F, 3.2F);
      CROUPIER = FloorMob.type("gb7", "croupier", GateB7Croupier::new, 1.5F, 5.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(PUNTER.get(), FloorMob.stats(1.0, 1.0, 0.29).build());
      event.put(STAKE.get(), FloorMob.stats(1.3, 1.0, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).build());
      event.put(SLEIGHT.get(), FloorMob.stats(0.6, 0.8, 0.25).build());
      event.put(PITBOSS.get(), FloorMob.stats(7.0, 1.5, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).build());
      event.put(CROUPIER.get(), GateLord.lord(Rank.B, 1.6, 0.26).build());
   }

   @Override
   public int enemies() {
      return 19;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateB7Table t = new GateB7Table(stage);
      t.furnish();
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      List<double[]> used = new ArrayList<>();
      if (stage.clear == GateRoll.Clear.HOLD) {
         t.till = stage.prop("till", 0, 0, GateB7Place.CZ, 0, 20);
         this.sideWay(stage, t, used, false);
         return;
      }
      if (!hunt) {
         t.shut();
      }
      // the saloon
      this.put(stage, t, used, 1, PUNTER.get(), stage.count(hunt ? 2 : 4));
      this.put(stage, t, used, 1, STAKE.get(), stage.count(hunt ? 1 : 2));
      this.put(stage, t, used, 1, SLEIGHT.get(), stage.count(hunt ? 1 : 2));
      // the arcade, or the cabinets over it
      int elites = stage.elites(1), fewer = elites - 1;
      this.put(stage, t, used, 2, PITBOSS.get(), elites);
      this.put(stage, t, used, 2, PUNTER.get(), Math.max(1, stage.count(hunt ? 1 : 2) - fewer));
      this.put(stage, t, used, 2, STAKE.get(), Math.max(0, stage.count(hunt ? 1 : 2) - fewer));
      this.put(stage, t, used, 2, SLEIGHT.get(), stage.count(hunt ? 1 : 2));
      this.sideWay(stage, t, used, !hunt);
   }

   /** The rooms off the way: a few guests, or in a red gate somebody from elsewhere. */
   private void sideWay(GateStage stage, GateB7Table t, List<double[]> used, boolean folk) {
      if (stage.red) {
         double y = stage.arrangement == 0 ? GateB7Place.UP : 0;
         Mob guest = stage.pack("mowziesmobs:ferrous_wroughtnaut", 0, y, stage.arrangement == 0 ? -1.0 : -6.0, 0);
         if (guest == null) {
            this.put(stage, t, used, 3, PITBOSS.get(), 1);
         }
      } else if (folk) {
         this.put(stage, t, used, 3, PUNTER.get(), stage.count(2));
         this.put(stage, t, used, 3, STAKE.get(), stage.count(1));
         this.put(stage, t, used, 3, SLEIGHT.get(), stage.count(1));
      }
   }

   /** So many of one kind, each in free air, none too near another. */
   private void put(GateStage stage, GateB7Table t, List<double[]> used, int group, EntityType<? extends GateB7Folk> type, int many) {
      boolean up = group != 1 && (group == 2) == (stage.arrangement == 1);
      double y = up ? GateB7Place.UP : 0, cz = group == 1 ? 11 : -8, half = type == PITBOSS.get() ? 0.9 : 0.6;
      for (int i = 0; i < many; i++) {
         int from = type == PITBOSS.get() ? 0 : used.size() * 5;
         for (int k = from; k < from + 600; k++) {
            double a = k * 2.39996, r = 1.0 + (k % 240) * 0.056, x = Math.cos(a) * r, z = cz + Math.sin(a) * r * 0.8;
            boolean free = t.place.fits(x, y, z, half);
            for (double[] other : used) {
               free &= Math.abs(other[1] - y) > 4 || Math.hypot(other[0] - x, other[2] - z) > 1.9;
            }
            if (free) {
               used.add(new double[] {x, y, z});
               stage.add(group, type, x, type == SLEIGHT.get() ? y + 1.5 : y, z, GateB7Table.yaw(-x * 0.6, 24 - z) + (k * 47 % 90) - 45);
               break;
            }
         }
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateB7Table t = GateB7Table.of(stage);
      if (t == null) {
         return;
      }
      int more = stage.elites(1) > 1 ? 1 : 0;
      // punters, stakes, sleights, the Pit Boss
      int[] n = switch (wave) {
         case 1 -> new int[] {4, 0, 0, 0};
         case 2 -> new int[] {2, 1, 2, 0};
         case 3 -> new int[] {2, 3, 0, 0};
         case 4 -> new int[] {1, 1, 0, 1 + more};
         case 5 -> new int[] {3, 1, 2, 0};
         default -> new int[] {3, 2, 1, 0};
      };
      double[] door = t.place.door();
      double at = Math.toDegrees(Math.atan2(door[0], -(door[1] - GateB7Place.CZ)));
      int k = 0;
      for (int kind = 0; kind < 4; kind++) {
         int count = kind == 3 ? n[kind] : stage.count(n[kind]);
         EntityType<? extends GateB7Folk> type = kind == 0 ? PUNTER.get() : kind == 1 ? STAKE.get() : kind == 2 ? SLEIGHT.get() : PITBOSS.get();
         for (int i = 0; i < count; i++, k++) {
            // in by the door, and out from between the panels to both sides of it
            double a = Math.toRadians(at + (k % 2 == 0 ? 1 : -1) * (6 + k / 2 * 13)), r = 13.6 - k % 3 * 0.9;
            double x = Math.sin(a) * r, z = GateB7Place.CZ - Math.cos(a) * r;
            GateB7Folk mob = stage.add(stage.waveGroup(), type, x, kind == 2 ? 1.5 : 0, z, GateB7Table.yaw(-x, GateB7Place.CZ - z));
            if (mob != null) {
               mob.rouse();
               Fx.motes(stage.level, mob.getX(), mob.getY() + 1, mob.getZ(), 10, 0.4, 0.05, GateB7Table.VIOLET);
            }
         }
      }
      stage.sound(SoundEvents.BELL_BLOCK, door[0], 3, door[1], 3.0F, 1.1F);
      stage.sound(SoundEvents.CHAIN_PLACE, door[0], 3, door[1], 3.0F, 0.8F);
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateB7Table t = GateB7Table.of(stage);
      if (t == null) {
         return;
      }
      double x = 0, y = 0, z = GateB7Place.CZ - 9;
      if (stage.clear == GateRoll.Clear.HUNT) {
         // he goes about among the guests
         y = stage.arrangement == 1 ? GateB7Place.UP : 0;
         z = stage.arrangement == 1 ? -1.0 : -4;
      } else if (stage.clear == GateRoll.Clear.HOLD) {
         // nobody goes for the till any more
         stage.drawn = false;
         if (t.till != null) {
            t.till.state(100);
            t.till.passing(60);
            t.till = null;
         }
      }
      stage.lord(CROUPIER.get(), x, y, z, 0);
      // the boat's horn
      stage.sound(SoundEvents.RAID_HORN.value(), 0, 20, 0, 40.0F, 0.6F);
      stage.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 0, 20, 0, 6.0F, 0.5F);
      stage.say("bets");
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group <= 2) {
         stage.sound(SoundEvents.BELL_BLOCK, 0, 4, group == 1 ? 13 : -9, 4.0F, 1.4F - group * 0.2F);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      GateB7Table t = GateB7Table.of(stage);
      if (t != null) {
         t.letThrough();
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      if (stage.clear == GateRoll.Clear.HUNT && phase == 2 && stage.lord() != null) {
         // back to his table, where all the cards can be played
         stage.after(30, () -> {
            if (!stage.won && stage.lord() != null && stage.lord().isAlive()) {
               Vec3 was = stage.lord().position();
               Fx.motes(stage.level, was.x, was.y + 3, was.z, 40, 1.0, 0.1, GateB7Table.VIOLET);
               stage.move(stage.lord(), 0, 0, GateB7Place.CZ - 9);
               stage.sound(SoundEvents.BELL_BLOCK, 0, 4, GateB7Place.CZ, 8.0F, 0.6F);
               stage.say("table");
            }
         });
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateB7Table t = GateB7Table.of(stage);
      if (t == null) {
         return;
      }
      t.tick();
      if (t.till != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (t.till.state() != left) {
            t.till.state(left);
         }
      }
      if (stage.mood() == NIGHT && stage.age % 16 == 0) {
         // the great wheel, and what runs off it
         stage.sound(SoundEvents.PLAYER_SWIM, 0, 0, GateB7Place.WZ, 1.4F, 0.6F + 0.1F * stage.level.random.nextFloat());
         Vec3 at = stage.world(0, -4.6, GateB7Place.WZ + 5);
         stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 40, 6, 0.4, 2, 0.1);
         Vec3 top = stage.world(0, 7, GateB7Place.WZ - 5);
         stage.level.sendParticles(ParticleTypes.FALLING_WATER, top.x, top.y, top.z, 14, 6, 2, 1.4, 0);
      }
      if (stage.mood() == NIGHT && stage.age % 1900 == 900) {
         stage.sound(SoundEvents.RAID_HORN.value(), 0, 24, 0, 12.0F, 0.6F);
      }
      if (!stage.won && stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.age % 40 == 0) {
         stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0, 4, -20, 5.0F, 0.7F);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 340;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateB7Table table = GateB7Table.of(stage);
      if (table != null) {
         table.ending(t);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateB7Table.forget(stage);
   }
}
