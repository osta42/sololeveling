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
 * Gate a5, the Serpent Stair (docs/gates/a5-serpent-stair.md): a mountain held together by the stone serpent round it, whose back is the
 * way up. Its Lord is the pack's Earthloong; what the great serpent does round it is the gate's.
 */
public final class GateA5 extends GatePlan {
   /** Moods: the storm that goes nowhere; its eyes are open; it moves; it has let go. */
   public static final int STORM = 0, OPEN = 1, MOVES = 2, CALM = 3;
   /** Ticks into the ending: it breathes out, it turns away, its eyes close. */
   static final int SIGHS = 20, TURNS = 70, CLOSES = 230;
   /** How long after it turns its eyes are shut. */
   public static final int CLOSED = CLOSES - TURNS;
   static final String EARTHLOONG = "threateningly_mobs:the_earthloong";
   private static DeferredHolder<EntityType<?>, EntityType<GateA5Keepers.Broom>> broom;
   private static DeferredHolder<EntityType<?>, EntityType<GateA5Keepers.Toller>> toller;
   private static DeferredHolder<EntityType<?>, EntityType<GateA5Keepers.Scaleling>> scaleling;
   private static DeferredHolder<EntityType<?>, EntityType<GateA5Keepers.Porter>> porter;
   private static DeferredHolder<EntityType<?>, EntityType<GateA5Keepers.CastSkin>> castskin;
   private static DeferredHolder<EntityType<?>, EntityType<GateA5Ormoro>> ormoro;

   public GateA5() {
      super("a5", 0x6FD8B4);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:emerald_block", 3, 4), GateSpoils.e("minecraft:turtle_scute", 6, 10), GateSpoils.e("jewelry:jade", 2, 4));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-84, -59, -84, 84, 60, 114);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, -40, 104);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 0);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateA5Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.WAXED_OXIDIZED_CUT_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WHITE_ASH;
   }

   /** Something very large breathes out through the ring, slowly. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      if (now % 120 < 45) {
         for (int s = -1; s <= 1; s += 2) {
            level.sendParticles(ParticleTypes.CLOUD, at.x + s * 0.4, at.y - ring * 0.5, at.z + (level.random.nextDouble() - 0.5) * ring, 0, s * 0.06, 0.01, 0, 1);
         }
      }
      if (now % 120 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_AMBIENT, net.minecraft.sounds.SoundSource.AMBIENT, 0.5F, 0.5F);
      }
   }

   @Override
   public int fallBelow() {
      return -46;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateA5Place.of(stage.arrangement).safe(x, y, z);
   }

   /** The serpent's back, the summit and the bronze are not dug away. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      double r = Math.hypot(at.getX(), at.getZ());
      if (r < 32) {
         return at.getY() >= 0 && r < 21;
      }
      double turn = GateA5Path.turn(at.getX(), at.getZ(), stage.arrangement);
      for (double t = turn - 360; t < 285; t += 360) {
         if (t > GateA5Path.TAIL && Math.abs(r - GateA5Path.far(t)) < 8 && at.getY() < GateA5Path.high(t)) {
            return false;
         }
      }
      return true;
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   /** It is where it is: the mountain cannot come out of the dark beside a hunter. */
   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateA5Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateA5Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return shape.startsWith("head") ? 200.0 : shape.equals("tail") || shape.equals("scale") ? 80.0 : shape.equals("cords") ? 60.0 : 24.0;
   }

   @Override
   public List<View> views() {
      return List.of(new View("arrive", 0, -39.5, 104, 180, -14), new View("road", -40, -39.5, 58, 100, -6), new View("foot", -60, -39.5, 33, 300, -14), new View("bells", -13, -31.5, 45, 270, -2), new View("east", 44, -23.5, 14, 200, 2), new View("eastback", 62, -23.5, -12, 30, 4),
         new View("north", 14, -15.5, -46, 100, 2), new View("cave", 9, -27.5, 21, 270, 4), new View("laststair", -38, -8.5, 0, 270, -8), new View("summit", -20, 0.5, 0, 270, -14), new View("face", 6, 0.5, -17, 8, -20), new View("rim", 10, 0.5, -12, 215, 8),
         new View("high", 60, 34, 84, 145, 32), new View("back", -70, 20, -66, 315, 24),
         new View("broom", 0, 0.5, 10, 180, 0, 16, "broom", GateA5Keepers.Broom.SWEEP), new View("jab", 0, 0.5, 10, 180, 0, 12, "broom", GateA5Keepers.Broom.JAB),
         new View("ram", 0, 0.5, 10, 180, 0, 13, "toller", GateA5Keepers.Toller.RAM), new View("toll", 0, 0.5, 10, 180, 0, 22, "toller", GateA5Keepers.Toller.TOLL),
         new View("spring", 0, 0.5, 10, 180, 0, 12, "scaleling", GateA5Keepers.Scaleling.SPRING), new View("nip", 0, 0.5, 10, 180, 0, 13, "scaleling", GateA5Keepers.Scaleling.NIP),
         new View("staff", 0, 0.5, 11, 180, -6, 16, "porter", GateA5Keepers.Porter.STAFF), new View("heap", 0, 0.5, 11, 180, -6, 14, "porter", GateA5Keepers.Porter.HEAP), new View("down", 0, 0.5, 11, 180, -6, 28, "porter", GateA5Keepers.Porter.DOWN),
         new View("lash", 0, 0.5, 11, 180, -6, 18, "castskin", GateA5Keepers.CastSkin.LASH), new View("wrap", 0, 0.5, 11, 180, -6, 30, "castskin", GateA5Keepers.CastSkin.WRAP), new View("rattle", 0, 0.5, 11, 180, -6, 20, "castskin", GateA5Keepers.CastSkin.RATTLE),
         new View("bite", 7, 0.5, 13, 152, -12, 18, "ormoro", GateA5Ormoro.BITE), new View("sweep", 7, 0.5, 13, 152, -12, 25, "ormoro", GateA5Ormoro.SWEEP), new View("slam", 7, 0.5, 13, 152, -12, 26, "ormoro", GateA5Ormoro.SLAM),
         new View("coil", 7, 0.5, 13, 152, -12, 26, "ormoro", GateA5Ormoro.COIL), new View("shed", 7, 0.5, 13, 152, -12, 12, "ormoro", GateA5Ormoro.SHED), new View("roar", 7, 0.5, 13, 152, -12, 34, "ormoro", GateA5Ormoro.ROAR),
         new View("rush", 7, 0.5, 13, 152, -12, 30, "ormoro", GateA5Ormoro.RUSH), new View("seize", 7, 0.5, 13, 152, -12, 34, "ormoro", GateA5Ormoro.SEIZE));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      broom = FloorMob.type("ga5", "broom", GateA5Keepers.Broom::new, 0.8F, 1.95F);
      toller = FloorMob.type("ga5", "toller", GateA5Keepers.Toller::new, 1.15F, 2.2F);
      scaleling = FloorMob.type("ga5", "scaleling", GateA5Keepers.Scaleling::new, 0.95F, 1.2F);
      porter = FloorMob.type("ga5", "porter", GateA5Keepers.Porter::new, 1.4F, 3.4F);
      castskin = FloorMob.type("ga5", "castskin", GateA5Keepers.CastSkin::new, 1.3F, 3.4F);
      ormoro = FloorMob.type("ga5", "ormoro", GateA5Ormoro::new, 2.6F, 6.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(broom.get(), FloorMob.stats(1.0, 1.0, 0.30).build());
      event.put(toller.get(), FloorMob.stats(1.7, 1.15, 0.21).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).build());
      event.put(scaleling.get(), FloorMob.stats(0.8, 0.95, 0.32).build());
      event.put(porter.get(), FloorMob.stats(7.0, 1.4, 0.26).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).build());
      event.put(castskin.get(), FloorMob.stats(6.0, 1.3, 0.29).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(ormoro.get(), GateLord.lord(Rank.A, 1.6, 0.25).build());
   }

   @Override
   public int enemies() {
      return 24;
   }

   @Override
   public int sight() {
      return 12;
   }

   @Override
   public int areas() {
      return 3;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateA5Serpent f = new GateA5Serpent(stage);
      GateA5Place place = f.place;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      f.head = stage.prop("head" + stage.arrangement, 0, 0, 0, 0, GateA5Serpent.ASLEEP);
      f.ribs = stage.prop("ribs", -place.side * GateA5Place.DOOR, 0, 0, -90 * place.side, 0);
      for (double[] at : GateA5Place.fins()) {
         f.fin(at[0], at[1]);
      }
      for (double[] p : GateA5Place.POSTS) {
         stage.prop("post", p[0], -40, p[1], p[0] < 0 ? -90 : 90, 0).size((float)(p[2] / 11.0));
      }
      stage.prop("cords", 0, -40, 0, 0, 0);
      int[] b = place.at(0, 0, -13);
      f.bell = stage.prop("bell", b[0], GateA5Place.floor(0), b[1], 0, 0, 2.2F, 5.0F, (prop, hunter) -> {
         if (prop.since(0) > 60 || prop.state() == 0) {
            prop.state(1);
            stage.sound(SoundEvents.BELL_BLOCK, b[0], GateA5Place.floor(0) + 3, b[1], 5.0F, 0.5F);
         }
      });
      double[] s = place.sleeper(), cave = place.cave();
      f.sleeper = stage.prop("sleeper", s[0], s[1], s[2], GateA5Serpent.yaw(cave[0] - s[0], cave[2] - s[2]), 0, 1.6F, 1.0F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.SNIFFER_EGG_PLOP, s[0], s[1] + 1, s[2], 1.4F, 1.4F);
            stage.say("sleeper");
            stage.find(hunter);
         }
      });
      if (hold) {
         f.open();
         f.lamp = stage.prop("lamp", 0, 0, 0, 0, 20);
         return;
      }
      if (hunt) {
         f.open();
      } else {
         f.shut();
      }
      int house = place.house, skin = place.skin;
      this.put(stage, f, 1, 0, broom.get(), stage.count(hunt ? 2 : 3), -4, new int[] {0});
      int[] k = {4};
      this.put(stage, f, 1, 0, scaleling.get(), stage.count(hunt ? 1 : 3), -5, k);
      this.put(stage, f, 1, 0, toller.get(), stage.count(hunt ? 0 : 1), -6, k);
      k = new int[] {0};
      this.put(stage, f, house + 1, house, scaleling.get(), stage.count(hunt ? 1 : 3), 6, k);
      this.put(stage, f, house + 1, house, broom.get(), stage.count(hunt ? 1 : 2), 5, k);
      this.put(stage, f, house + 1, house, toller.get(), stage.count(hunt ? 1 : 2), 6, k);
      k = new int[] {0};
      this.put(stage, f, skin + 1, skin, scaleling.get(), stage.count(hunt ? 2 : 4), 5, k);
      this.put(stage, f, skin + 1, skin, broom.get(), stage.count(hunt ? 0 : 2), 4, k);
      this.put(stage, f, skin + 1, skin, toller.get(), stage.count(hunt ? 0 : 1), 5, k);
      if (!hunt) {
         for (int i = 0; i < stage.elites(1); i++) {
            int[] p = place.at(house, i == 0 ? 0 : 8, 9), c = place.at(skin, i == 0 ? 4 : -9, i == 0 ? 12 : 10.5);
            stage.add(house + 1, porter.get(), p[0], GateA5Place.floor(house), p[1], GateA5Path.up(GateA5Path.LANDING[house], stage.arrangement) + 180);
            stage.add(skin + 1, castskin.get(), c[0], GateA5Place.floor(skin), c[1], GateA5Path.up(GateA5Path.LANDING[skin], stage.arrangement) + 180);
         }
      }
      if (stage.red) {
         Mob guest = stage.pack("threateningly_mobs:the_regalhart", cave[0], cave[1], cave[2], 0);
         if (guest == null) {
            stage.add(9, porter.get(), cave[0], cave[1], cave[2], 0);
         }
      }
   }

   /** Along a landing, on the stair itself and beside it. */
   private void put(GateStage stage, GateA5Serpent f, int group, int landing, EntityType<? extends FloorMob> type, int count, double out, int[] k) {
      for (int i = 0; i < count; i++) {
         k[0]++;
         double u = -13 + (k[0] * 5.7) % 26, o = k[0] % 2 == 0 ? out : (k[0] % 4 == 1 ? 2 : -2);
         int[] p = f.place.at(landing, u, o);
         stage.add(group, type, p[0], GateA5Place.floor(landing), p[1], GateA5Path.up(GateA5Path.LANDING[landing], stage.arrangement) + 180);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateA5Serpent f = GateA5Serpent.of(stage);
      if (f == null) {
         return;
      }
      int two = stage.elites(1) > 1 ? 1 : 0;
      int[] n = switch (wave) {
         case 1 -> new int[] {3, 0, 0, 0, 0};
         case 2 -> new int[] {1, 0, 3, 0, 0};
         case 3 -> new int[] {2, 1, 1, 0, 0};
         case 4 -> new int[] {0, 0, 3, 1 + two, 0};
         case 5 -> new int[] {2, 2, 0, 0, 0};
         default -> new int[] {2, 0, 1, 0, 1 + two};
      };
      int put = 0;
      for (int kind = 0; kind < 5; kind++) {
         EntityType<? extends FloorMob> type = kind == 0 ? broom.get() : kind == 1 ? toller.get() : kind == 2 ? scaleling.get() : kind == 3 ? porter.get() : castskin.get();
         int count = kind > 2 ? n[kind] : stage.count(n[kind]);
         for (int i = 0; i < count; i++, put++) {
            // up the last of the stair, two abreast
            double t = 270 - 3.4 * (put / 2), out = put % 2 == 0 ? 1.6 : -1.6;
            FloorMob mob = stage.add(stage.waveGroup(), type, GateA5Path.x(t, out, stage.arrangement), GateA5Path.high(t) + 0.6, GateA5Path.z(t, out), GateA5Path.up(t, stage.arrangement));
            if (mob != null) {
               mob.rouse();
            }
         }
      }
      stage.sound(SoundEvents.BELL_BLOCK, -20 * f.place.side, 4, 0, 6.0F, 0.5F + wave * 0.03F);
   }

   // ---------------------------------------------------------------- the Lord

   /** In a hunt it draws back up the stair: where it waits in each phase. */
   private static double[] waits(GateA5Serpent f, int phase) {
      if (phase >= 3) {
         return new double[] {0, 0, -5};
      }
      int[] p = f.place.at(phase - 1, 0, phase == 1 ? -4 : 5);
      return new double[] {p[0], GateA5Place.floor(phase - 1), p[1]};
   }

   @Override
   protected void lord(GateStage stage) {
      GateA5Serpent f = GateA5Serpent.of(stage);
      if (f == null) {
         return;
      }
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      f.open();
      double[] at = hunt ? waits(f, 1) : new double[] {0, 0, stage.clear == GateRoll.Clear.HOLD ? -9 : -5};
      Mob it = stage.lord(EARTHLOONG, at[0], at[1], at[2], hunt ? 0 : 90 * f.place.side);
      if (it == null) {
         it = stage.lord(ormoro.get(), at[0], at[1], at[2], hunt ? 0 : 90 * f.place.side);
      }
      // it comes up out of the coil laid in the floor
      stage.sound(SoundEvents.WARDEN_EMERGE, at[0], at[1], at[2], 5.0F, 0.6F);
      for (int i = 0; i < 6; i++) {
         double r = 6 - i;
         stage.after(1 + i * 5, () -> {
            Vec3 w = stage.world(at[0], at[1] + 0.2, at[2]);
            DeepBoss.circle(stage.level, w.x, w.y, w.z, r, GateA5Serpent.JADE, (int)(r * 9));
            Fx.shards(stage.level, w.x, w.y + 0.3, w.z, 14, r * 0.5, 0.4, 0x8A9088);
         });
      }
      if (!hunt) {
         for (GateA5Serpent.Fin fin : f.fins) {
            stage.after(10 + f.fins.indexOf(fin) * 6, () -> stage.sound(SoundEvents.BELL_BLOCK, fin.x, 2, fin.z, 3.0F, 0.5F + 0.05F * f.fins.indexOf(fin)));
         }
      }
   }

   @Override
   protected void opened(GateStage stage) {
      GateA5Serpent f = GateA5Serpent.of(stage);
      if (f != null) {
         f.open();
      }
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      GateA5Serpent f = GateA5Serpent.of(stage);
      if (f != null && f.bell != null && group <= 3) {
         f.bell.state(1);
         stage.sound(SoundEvents.BELL_BLOCK, 0, -10, 30, 8.0F, 0.4F);
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateA5Serpent f = GateA5Serpent.of(stage);
      if (f == null) {
         return;
      }
      f.phase(phase);
      stage.mood(phase >= 3 ? MOVES : OPEN);
      Mob lord = stage.lord();
      if (lord == null) {
         return;
      }
      if (stage.clear == GateRoll.Clear.HUNT) {
         double[] at = waits(f, phase);
         stage.after(34, () -> {
            if (!stage.won && lord.isAlive()) {
               Vec3 from = lord.position();
               Fx.shards(stage.level, from.x, from.y + 0.5, from.z, 40, 1.6, 0.4, 0x8A9088);
               stage.move(lord, at[0], at[1], at[2]);
               stage.sound(SoundEvents.WARDEN_DIG, at[0], at[1], at[2], 6.0F, 0.6F);
               stage.say("higher");
            }
         });
      }
      if (!(lord instanceof GateLord)) {
         // its own body has no turn to show: the mountain shows it
         Fx.ring(stage.level, lord.getX(), lord.getY() + 0.4, lord.getZ(), GateA5Serpent.JADE);
         for (var hunter : stage.hunters()) {
            if (hunter.distanceToSqr(lord) < 42) {
               Fight.throwBack(hunter, lord.getX(), lord.getZ(), 4, 0.35);
            }
         }
      }
      f.shed(3);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateA5Serpent f = GateA5Serpent.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0 && stage.clear != GateRoll.Clear.HOLD) {
         for (int i = 0; i < 3; i++) {
            int[] p = f.place.at(i, 0, i == 0 ? -4 : 5);
            f.call(i + 1, new double[] {p[0], p[1]}, GateA5Place.floor(i), 21);
         }
         if (stage.red) {
            double[] c = f.place.cave();
            f.call(9, new double[] {c[0], c[2]}, c[1], 8);
         }
      }
      if (f.lamp != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.lamp.state() != left) {
            f.lamp.state(left);
         }
      }
      // one feels it breathe, in and out, wherever one stands on it
      if (stage.age % 160 == 40) {
         stage.sound(SoundEvents.WARDEN_AMBIENT, 0, -8, 0, 7.0F, 0.5F);
      }
      if (stage.age % 11 == 0) {
         double a = stage.level.random.nextDouble() * Math.PI * 2, r = 20 + 45 * stage.level.random.nextDouble();
         Vec3 w = stage.world(Math.sin(a) * r, -30 + 34 * stage.level.random.nextDouble(), Math.cos(a) * r);
         stage.level.sendParticles(ParticleTypes.WHITE_ASH, w.x, w.y, w.z, 12, 5, 3, 5, 0.02);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 290;
   }

   /** It lets go of the mountain, and nothing falls. It turns to stone again, looking the other way. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateA5Serpent f = GateA5Serpent.of(stage);
      if (f == null) {
         return;
      }
      if (t == 0) {
         f.open();
         if (f.head.state() == GateA5Serpent.ASLEEP) {
            f.head.state(GateA5Serpent.WAKES);
         } else if (f.head.state() == GateA5Serpent.BREATH) {
            f.head.state(GateA5Serpent.WATCHES);
         }
      }
      if (t == SIGHS) {
         stage.sound(SoundEvents.WARDEN_AMBIENT, 0, 10, 12, 8.0F, 0.4F);
         stage.mood(CALM);
      }
      if (t > SIGHS && t < SIGHS + 40 && t % 2 == 0) {
         Vec3 w = stage.world(f.place.side * 2, 13, 13);
         stage.level.sendParticles(ParticleTypes.CLOUD, w.x, w.y, w.z, 0, (stage.level.random.nextDouble() - 0.5) * 0.4, -0.1, -0.5, 1);
      }
      if (t == TURNS) {
         f.head.state(GateA5Serpent.AWAY);
         stage.sound(SoundEvents.GRINDSTONE_USE, 0, 14, 12, 8.0F, 0.3F);
      }
      if (t > TURNS && t < CLOSES - 30 && t % 24 == 0) {
         stage.sound(SoundEvents.DEEPSLATE_STEP, 20 * f.place.side, 8, 6, 5.0F, 0.4F);
         Vec3 w = stage.world(26 * f.place.side, 4, 8);
         stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, w.x, w.y, w.z, 12, 3, 1, 3, 0.02);
      }
      if (t == CLOSES) {
         stage.sound(SoundEvents.DEEPSLATE_BRICKS_PLACE, 26 * f.place.side, 6, 8, 8.0F, 0.3F);
      }
      if (t == CLOSES + 20) {
         // the bell below, by itself, once: the last of them is up
         f.bell.state(1);
         stage.sound(SoundEvents.BELL_BLOCK, 0, -6, 20, 8.0F, 0.6F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateA5Serpent.forget(stage);
   }
}
