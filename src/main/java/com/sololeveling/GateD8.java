package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * Gate d8, Cloud Moorings (docs/gates/d8-cloud-moorings.md): a harbour in the clouds where the storm warning was never
 * taken down, so that the storm had to come and no boat may leave. Lightning takes the highest. Its Lord is the pack's Cumulonimbus.
 */
public final class GateD8 extends GatePlan {
   /** Moods: a grey evening; black, from half his health; it clears; the boats sail into the gold. */
   public static final int EVENING = 0, BLACK = 1, CLEARS = 2, GOLD = 3;
   /** Ticks into the ending: the cones come down, the first rope slips, how far apart, the ferry goes. */
   public static final int DOWN = 20, SLIPS = 84, APART = 9, FERRY = 162;
   static final String CLOUD = "legendary_monsters:cloud_golem";
   private static DeferredHolder<EntityType<?>, EntityType<GateD8Hands.Fender>> fender;
   private static DeferredHolder<EntityType<?>, EntityType<GateD8Hands.Oilskin>> oilskin, master;
   private static DeferredHolder<EntityType<?>, EntityType<GateD8Warning>> warning;

   public GateD8() {
      super("d8", GateD8Storm.SKY);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:wind_charge", 8, 16), GateSpoils.e("minecraft:white_wool", 16, 32));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-46, -22, -48, 46, 34, 42);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 31);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, (int)GateD8Place.MID);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateD8Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.STRIPPED_SPRUCE_WOOD, Blocks.OAK_PLANKS, Blocks.WAXED_WEATHERED_CUT_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CLOUD;
   }

   /** Cloud runs out at its foot; behind it a harbour bell, and sometimes thunder a long way off. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double a = level.random.nextDouble() * Math.PI * 2;
      level.sendParticles(ParticleTypes.CLOUD, at.x + Math.cos(a) * ring * 0.6, at.y - ring * 0.8, at.z, 0, Math.cos(a) * 0.05, -0.01, 0.05 * Math.sin(a), 1);
      if (now % 70 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.BELL_BLOCK, SoundSource.AMBIENT, 0.35F, 0.6F);
      } else if (now % 330 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.AMBIENT, 0.25F, 0.6F);
      }
   }

   @Override
   public int fallBelow() {
      return -9;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateD8Place.of(stage.arrangement).safe(x, y, z);
   }

   /** The masts stay up, and what one stands on. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return at.getY() >= 0 && GateD8Place.far(at.getX(), at.getZ()) > GateD8Place.EDGE + 1 && GateD8Place.of(stage.arrangement).half(at.getX(), at.getZ()) == 0 && !mast(stage, at);
   }

   private static boolean mast(GateStage stage, BlockPos at) {
      for (int[] m : GateD8Place.of(stage.arrangement).masts) {
         if (m[0] == at.getX() && m[1] == at.getZ()) {
            return true;
         }
      }
      return false;
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateD8Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateD8Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "storm" -> 600.0;
         case "boat", "ferry" -> 500.0;
         case "ropes0", "ropes1", "cones", "bolt" -> 90.0;
         case "swell" -> 50.0;
         default -> 24.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("landing", 0, 0.5, 31, 180, -4), new View("way", -12, 0.5, 29, 160, 2), new View("quay", -11, 0.5, 8, 60, 4), new View("quayback", -14, 0.5, 6, 20, 0), new View("low", -31, -1.5, 19, 200, 0), new View("deck", 0, 0.5, -3, 180, -6),
         new View("step", 12, -1.5, -3, 100, -8), new View("south", 0, 0.5, -24, 0, 2), new View("pier", 2, -1.5, -30, 172, -10), new View("ferryview", 14, -1.5, -26, 145, -6), new View("jetty", 8, 0.5, 32, 268, 8), new View("west", -10, 0.5, -14, 90, -4), new View("high", 40, 34, 40, 140, 32),
         new View("roll", 0, 0.5, -6, 180, 4, 18, "fender", GateD8Hands.Fender.ROLL), new View("lash", 0, 0.5, -6, 180, 4, 14, "fender", GateD8Hands.Fender.LASH), new View("hook", 0, 0.5, -6, 180, 2, 19, "oilskin", GateD8Hands.Oilskin.HOOK), new View("jab", 0, 0.5, -6, 180, 2, 13, "oilskin", GateD8Hands.Oilskin.JAB),
         new View("fork", 0, 0.5, -4, 180, -8, 17, "warning", GateD8Warning.FORK), new View("gust", 0, 0.5, -4, 180, -8, 21, "warning", GateD8Warning.GUST), new View("hail", 0, 0.5, -4, 180, -8, 22, "warning", GateD8Warning.HAIL), new View("pour", 0, 0.5, -4, 180, -8, 14, "warning", GateD8Warning.POUR));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      fender = FloorMob.type("gd8", "fender", GateD8Hands.Fender::new, 1.1F, 1.3F);
      oilskin = FloorMob.type("gd8", "oilskin", GateD8Hands.Oilskin::new, 0.9F, 2.3F);
      master = FloorMob.type("gd8", "master", GateD8Hands.Oilskin::new, 1.2F, 3.1F);
      warning = FloorMob.type("gd8", "warning", GateD8Warning::new, 1.9F, 4.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(fender.get(), FloorMob.stats(0.9, 0.9, 0.27).build());
      event.put(oilskin.get(), FloorMob.stats(1.0, 1.0, 0.25).build());
      event.put(master.get(), FloorMob.stats(4, 1.4, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).build());
      event.put(warning.get(), GateLord.lord(Rank.D, 1.6, 0.24).build());
   }

   @Override
   public int enemies() {
      return 11;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   public int areas() {
      return 1;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateD8Storm f = new GateD8Storm(stage);
      GateD8Place p = f.place;
      int s = p.side;
      f.storm = stage.prop("storm", 0, 0, 0, 0, 0);
      f.cones = stage.prop("cones", 0, 0, GateD8Place.SIGNAL_Z, 0, 0);
      f.ropes = stage.prop("ropes" + stage.arrangement, 0, 0, 0, 0, 0);
      for (int i = 0; i < p.boats.length; i++) {
         double[] b = p.boats[i];
         f.boats.add(stage.prop(i == p.boats.length - 1 ? "ferry" : "boat", b[0], b[2], b[1], (float)b[3], 10 * (i % 3)));
      }
      stage.prop("case", -s * 16, 0.5, 32, 180, 0, 1.4F, 1.0F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.BOOK_PAGE_TURN, -s * 16, 1, 32, 1.4F, 0.8F);
            stage.say("ticket");
            stage.find(hunter);
         }
      });
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      int[] k = {2};
      this.group(stage, f, fender.get(), stage.count(hunt ? 1 : 3), s * 19, 13, 1, k);
      this.group(stage, f, oilskin.get(), stage.count(hunt ? 1 : 3), s * 19, 13, 1, k);
      this.group(stage, f, master.get(), stage.elites(0), s * 19, 13, 1, k);
      k[0] = 3;
      this.group(stage, f, fender.get(), stage.count(hunt ? 1 : 2), 0, GateD8Place.MID, 1, k);
      this.group(stage, f, oilskin.get(), stage.count(hunt ? 1 : 2), 0, GateD8Place.MID, 1, k);
   }

   private void group(GateStage stage, GateD8Storm f, EntityType<? extends FloorMob> type, int count, double x, double z, int wide, int[] k) {
      for (int i = 0; i < count; i++) {
         double[] p = f.spot(x, z, 8, wide, 4, k);
         stage.add(1, type, p[0], p[1], p[2], GateD8Storm.yaw(-p[0], 31 - p[2]));
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateD8Storm f = GateD8Storm.of(stage);
      if (f == null) {
         return;
      }
      double x = 0, z = GateD8Place.MID;
      Mob he = stage.lord(CLOUD, x, 0, z, 0);
      if (he == null) {
         stage.lord(warning.get(), x, 0, z, 0);
      }
      // the storm in the north puts a finger down
      stage.prop("bolt", x, 0, z, 0, 2).passing(30);
      stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, x, 2, z, 7.0F, 0.8F);
      stage.sound(SoundEvents.BELL_BLOCK, 0, 8, GateD8Place.SIGNAL_Z, 6.0F, 0.6F);
      Vec3 at = stage.world(x, 0.3, z);
      stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 1, at.z, 120, 2, 1.4, 2, 0.12);
      for (int t = 0; t < 30; t += 3) {
         int i = t;
         stage.after(1 + t, () -> {
            for (int n = 0; n < 12; n++) {
               double a = Math.PI * n / 6 + i * 0.1, r = 10 * (1 - i / 30.0) + 1;
               stage.level.sendParticles(ParticleTypes.CLOUD, at.x + Math.cos(a) * r, at.y, at.z + Math.sin(a) * r, 1, 0.1, 0.1, 0.1, 0.01);
            }
         });
      }
   }

   @Override
   protected void opened(GateStage stage) {
      stage.sound(SoundEvents.BELL_BLOCK, 0, 8, GateD8Place.SIGNAL_Z, 8.0F, 0.5F);
      stage.after(14, () -> stage.sound(SoundEvents.BELL_BLOCK, 0, 8, GateD8Place.SIGNAL_Z, 8.0F, 0.5F));
      stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, 20, -60, 8.0F, 0.5F);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateD8Storm f = GateD8Storm.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0) {
         f.call(1, f.place.side * 19, 13, 15);
      }
      if (stage.age % 110 == 0) {
         // they pull
         double[] b = f.place.boats[stage.age / 110 % f.place.boats.length];
         stage.sound(SoundEvents.LEASH_KNOT_PLACE, b[0], b[2] + 1, b[1], 2.0F, 0.5F);
         stage.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, b[0], b[2] + 1, b[1], 1.0F, 0.4F);
      }
      if (stage.age % 260 == 40) {
         stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, 20, -70, f.dark() ? 7.0F : 4.0F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 290;
   }

   /** The warning is taken down. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateD8Storm f = GateD8Storm.of(stage);
      if (f == null) {
         return;
      }
      int last = f.boats.size() - 1;
      if (t == 0) {
         f.still();
         stage.mood(CLEARS);
         f.storm.state(2);
         stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, 20, -90, 6.0F, 0.4F);
      }
      if (t == DOWN) {
         f.cones.state(1);
      }
      if (t >= DOWN && t < DOWN + 44 && t % 6 == 0) {
         stage.sound(SoundEvents.CHAIN_STEP, 0, 8, GateD8Place.SIGNAL_Z, 4.0F, 0.7F);
      }
      if (t == DOWN + 46) {
         stage.sound(SoundEvents.WOOL_FALL, 0, 0, GateD8Place.SIGNAL_Z, 5.0F, 0.5F);
      }
      if (t == SLIPS - 12) {
         stage.mood(GOLD);
         stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, 4, GateD8Place.MID, 8.0F, 0.75F);
      }
      int one = (t - SLIPS) / APART;
      if (t >= SLIPS && (t - SLIPS) % APART == 0 && one < last) {
         this.sails(stage, f, one, (float)Math.pow(2, new int[] {-5, -3, -1, 0, 2, 4, 5, 7}[one % 8] / 12.0));
      }
      if (t == FERRY - 20 || t == FERRY - 8 || t == FERRY + 60) {
         stage.sound(SoundEvents.BELL_BLOCK, 0, 6, -46, 9.0F, 0.9F);
      }
      if (t == FERRY) {
         this.sails(stage, f, last, 0.5F);
      }
      if (t > SLIPS && t % 34 == 0) {
         stage.sound(SoundEvents.WOOL_PLACE, -12, 4, -10, 4.0F, 0.5F);
      }
   }

   /** Its rope slips, its sail is shaken out. */
   private void sails(GateStage stage, GateD8Storm f, int i, float note) {
      double[] b = f.place.boats[i];
      if (i == 0) {
         // from here its art lets go one rope after another by itself
         f.ropes.state(1);
      }
      FloorProp boat = f.boats.get(i);
      boat.state(boat.state() / 10 * 10 + 1);
      stage.sound(SoundEvents.LEASH_KNOT_BREAK, b[0], b[2] + 1, b[1], 4.0F, 0.6F);
      stage.sound(SoundEvents.ENDER_DRAGON_FLAP, b[0], b[2] + 4, b[1], 1.0F, 1.2F);
      stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), b[0], b[2] + 2, b[1], 5.0F, note);
      Vec3 at = stage.world(b[0], b[2], b[1]);
      stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 24, 1.5, 0.3, 1.5, 0.05);
   }

   @Override
   protected void ended(GateStage stage) {
      GateD8Storm.forget(stage);
   }
}
