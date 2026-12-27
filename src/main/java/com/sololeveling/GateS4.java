package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate s4, The Eclipse Wyrm (docs/gates/s4-eclipse-wyrm.md): the backs of two dragons in flight, and the back of the wyrm that
 * swallowed the light. The ground's shape is in {@link GateS4Backs}, its blocks in {@link GateS4Place}; nothing one stands on
 * ever moves. The flight is cloud, sky, wind and {@link GateS4Flight}.
 */
public final class GateS4 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateS4Kin.Underscale>> underscale;
   private static DeferredHolder<EntityType<?>, EntityType<GateS4Kin.Halfshade>> halfshade;
   private static DeferredHolder<EntityType<?>, EntityType<GateS4Kin.Gloamling>> gloamling;
   private static DeferredHolder<EntityType<?>, EntityType<GateS4Kin.Outrider>> outrider;
   private static DeferredHolder<EntityType<?>, EntityType<GateS4Kin.Noonleech>> noonleech;
   private static DeferredHolder<EntityType<?>, EntityType<GateS4Kin.Shed>> shed;
   private static DeferredHolder<EntityType<?>, EntityType<GateS4Umbral>> umbral;
   /** Moods ({@code FloorArt.mood}); ten more while the flight climbs, twenty while it dives. */
   public static final int WAY = 0, UP = 1, TOTAL = 2, LAST = 3, DAY = 4, CLIMB = 10, DIVE = 20;
   /** What {@link GateS4Backs#top} knows of the way over. */
   static final int WARN = 0xFF3B5C, GOLD = 0xFFE2A8, SHADE = 0x5A4A7C;
   private static final int GUEST = 50, SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   /** Ticks the wing or the tail takes to come down, and his back to come up. */
   public static final int LAYS = 60, RISES = 100;

   /** What one fight keeps in mind. */
   private static final class Run {
      int there, tipped = -400, laid, white;
      FloorProp over, veil, him, neck, ember;
      List<GateS4Place.Cell> lay, his;
      boolean open;
   }

   private static final Map<GateStage, Run> RUNS = new StageMap<>();

   public GateS4() {
      super("s4", 0xFFE2A8);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:dragon_breath", 8, 16), GateSpoils.e("minecraft:phantom_membrane", 16, 32), GateSpoils.e("minecraft:end_rod", 32, 64));
   }

   private static Run run(GateStage stage) {
      return RUNS.computeIfAbsent(stage, s -> new Run());
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-112, -34, -70, 112, 46, 120);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(-35, 0, 103);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(36, 0, -18);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(36, 0, -12);
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   @Override
   public int fallBelow() {
      return -12;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateS4Place.build(canvas, arrangement);
   }

   /** The backs are a skin over nothing: nobody digs through them. What stands on them may be cut down. */
   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      BlockPos at = place.subtract(stage.middle);
      double top = GateS4Backs.top(at.getX(), at.getZ(), stage.arrangement, GateS4Backs.WING | GateS4Backs.TAIL | GateS4Backs.HIM);
      return at.getY() >= top && !stage.level.getBlockState(place).is(Blocks.BARRIER);
   }

   private static int there(GateStage stage) {
      Run run = RUNS.get(stage);
      return run != null ? run.there : stage.arrangement == 0 ? GateS4Backs.WING : GateS4Backs.TAIL;
   }

   /** Where feet stand here now, in the gate's own numbers, or {@link GateS4Backs#NONE}. */
   static double ground(GateStage stage, double x, double z) {
      return GateS4Backs.top(x, z, stage.arrangement, there(stage));
   }

   /** Ground with ground round it, and no steep flank. */
   static boolean firm(GateStage stage, double x, double z, double round) {
      double h = ground(stage, x, z);
      if (h < -5) {
         return false;
      }
      for (int k = 0; k < 8; k++) {
         double by = ground(stage, x + Math.cos(Math.PI * k / 4) * round, z + Math.sin(Math.PI * k / 4) * round);
         if (by < -90 || Math.abs(by - h) > 0.55 * round + 0.6) {
            return false;
         }
      }
      return true;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return firm(stage, x, z, 1.8) && Math.abs(ground(stage, x, z) - y) < 1.3;
   }

   @Override
   protected BlockPos back(GateStage stage) {
      Run run = run(stage);
      return stage.lord() != null && (run.open || stage.clear != GateRoll.Clear.PURGE) || stage.clear == GateRoll.Clear.HOLD ? new BlockPos(36, 0, 0) : this.entry();
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.END_STONE_BRICKS, Blocks.DEEPSLATE_TILES, Blocks.OCHRE_FROGLIGHT);
   }

   @Override
   public ParticleOptions leak() {
      return new DustParticleOptions(Vec3.fromRGB24(0xFFD890).toVector3f(), 0.8F);
   }

   // ---------------------------------------------------------------- shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateS4Shapes.make(name, s);
   }

   @Override
   public List<String> shapes() {
      List<String> all = new ArrayList<>(List.of("hall", "wing", "tail", "him", "neck", "veil", "mark", "lane", "row", "glow", "coil", "lash", "lantern", "ember", "umbral", "maw"));
      all.addAll(GateS4Kin.names());
      return all;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "wing", "tail", "him", "neck", "veil" -> 130.0;
         case "mark", "lane", "lash" -> 60.0;
         case "umbral", "maw" -> 24.0;
         default -> 14.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", -35, 0.6, 103, 180, -2), new View("back", -36, 2, 60, 180, 2), new View("across", -27, 1, 24, 262, 4), new View("wing", -84, 7, 34, 236, 4), new View("dark", 36, 1.5, 34, 180, 0),
         new View("arena", 36, 0.6, 2, 180, -6), new View("above", 10, 60, 120, 180, 34),
         new View("underscale", 36, 0.6, -13, 180, 6, 16, "underscale", GateS4Kin.Underscale.UP), new View("halfshade", 36, 0.6, -13, 180, 0, 12, "halfshade", GateS4Kin.Halfshade.CUT),
         new View("gloamling", 36, 0.6, -13, 180, -6, 12, "gloamling", GateS4Kin.Gloamling.SPIT), new View("outrider", 36, 0.6, -13, 180, 0, 17, "outrider", GateS4Kin.Outrider.HOOK),
         new View("noonleech", 36, 0.6, -11, 180, 0, 30, "noonleech", GateS4Kin.Noonleech.DRAW), new View("shed", 36, 0.6, -10, 180, -4, 26, "shed", GateS4Kin.Shed.BILLOW),
         new View("umbral", 36, 0.6, -5, 180, -14, 12, "umbral", GateS4Umbral.BITE), new View("rake", 36, 0.6, -4, 180, -12, 16, "umbral", GateS4Umbral.RAKE), new View("swallow", 33, 0.6, -6, 194, -12, 40, "umbral", GateS4Umbral.SWALLOW));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      NeoForge.EVENT_BUS.addListener(GateS4Flight::slide);
      underscale = FloorMob.type("gs4", "underscale", GateS4Kin.Underscale::new, 1.3F, 0.9F);
      halfshade = FloorMob.type("gs4", "halfshade", GateS4Kin.Halfshade::new, 0.7F, 2.5F);
      gloamling = FloorMob.type("gs4", "gloamling", GateS4Kin.Gloamling::new, 1.3F, 1.1F);
      outrider = FloorMob.type("gs4", "outrider", GateS4Kin.Outrider::new, 0.9F, 2.3F);
      noonleech = FloorMob.type("gs4", "noonleech", GateS4Kin.Noonleech::new, 2.4F, 2.6F);
      shed = FloorMob.type("gs4", "shed", GateS4Kin.Shed::new, 1.8F, 3.4F);
      umbral = FloorMob.type("gs4", "umbral", GateS4Umbral::new, 4.0F, 7.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(underscale.get(), FloorMob.stats(0.7, 0.8, 0.28).build());
      event.put(halfshade.get(), FloorMob.stats(1.0, 0.9, 0.30).build());
      event.put(gloamling.get(), FloorMob.stats(0.8, 0.8, 0.30).build());
      event.put(outrider.get(), FloorMob.stats(1.4, 1.0, 0.23).build());
      event.put(noonleech.get(), FloorMob.stats(6.5, 1.2, 0.19).build());
      event.put(shed.get(), FloorMob.stats(6.0, 1.2, 0.24).build());
      event.put(umbral.get(), GateLord.lord(Rank.S, 1.6, 0.27).build());
   }

   private static EntityType<? extends GateS4Kin> type(char kind) {
      return switch (kind) {
         case 'h' -> halfshade.get();
         case 'g' -> gloamling.get();
         case 'o' -> outrider.get();
         case 'L' -> noonleech.get();
         case 'S' -> shed.get();
         default -> underscale.get();
      };
   }

   @Override
   public int enemies() {
      return 30;
   }

   @Override
   public int areas() {
      return 4;
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- the beginning

   private static final String[] GROUPS = {"uuuuugg", "hhoouug", "Lgghhuuu", "Soohhggu"};
   /** Where each group lies, for both arrangements: middle, half width, from z to z. */
   private static final double[][][] LIES = {{{-36, 11, 72, 90}, {-36, 13, 44, 62}, {-36, 13, 12, 36}, {36, 11, 10, 36}}, {{-36, 11, 72, 90}, {-36, 13, 42, 60}, {36, 8, 36, 52}, {36, 12, 9, 31}}};

   @Override
   protected void begin(GateStage stage) {
      Run run = run(stage);
      boolean purge = stage.clear == GateRoll.Clear.PURGE;
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      stage.mood(WAY);
      run.there = purge ? 0 : stage.arrangement == 0 ? GateS4Backs.WING : GateS4Backs.TAIL;
      run.open = !purge;
      run.tipped = 500;
      if (purge) {
         for (GateS4Place.Cell c : GateS4Place.over(stage.arrangement)) {
            put(stage, c.x(), c.y(), c.z(), Blocks.AIR.defaultBlockState());
         }
         run.over = stage.prop(stage.arrangement == 0 ? "wing" : "tail", 0, 0, 0, 0, 0);
         for (GateS4Place.Cell c : GateS4Place.veil(stage.arrangement)) {
            put(stage, c.x(), c.y(), c.z(), c.state());
         }
         run.veil = stage.prop("veil", 36, 0, 4, 0, 0);
      }
      if (stage.arrangement == 1) {
         // her other wing has nothing to carry: it beats
         stage.prop("wing", 0, 0, 0, 0, 0);
      }
      switch (stage.clear) {
         case PURGE -> {
            for (int group = 1; group <= 4; group++) {
               this.group(stage, group);
            }
         }
         case HUNT -> {
            this.group(stage, 1);
            this.group(stage, 4);
         }
         case HOLD -> run.ember = stage.prop("ember", 36, 0, -18, 0, 0);
      }
      this.lantern(stage);
      if (stage.red && purge) {
         double y = GateS4Backs.wingTop(0, -80, 26);
         if (stage.pack("threateningly_mobs:solscarab_maximus", -80, y, 26, 270) == null) {
            stage.add(GUEST, noonleech.get(), -80, y, 26, 270);
         }
      }
   }

   static void put(GateStage stage, int x, int y, int z, BlockState state) {
      stage.level.setBlock(stage.middle.offset(x, y, z), state, SET);
   }

   /** Free places, far from one another, the same each time. */
   private static List<double[]> spots(GateStage stage, double[] in, int many, int seed) {
      List<double[]> all = new ArrayList<>();
      for (double apart = 5.0; all.size() < many && apart > 1.0; apart -= 0.5) {
         for (int i = 0; i < 500 && all.size() < many; i++) {
            double x = Math.floor(in[0] + (GateS4Backs.hash(i, seed, 11) * 2 - 1) * in[1]) + 0.5, z = Math.floor(in[2] + GateS4Backs.hash(i, seed, 12) * (in[3] - in[2])) + 0.5, least = apart;
            BlockPos at = BlockPos.containing(x, 0, z);
            if (!firm(stage, at.getX(), at.getZ(), 1.6) || all.stream().anyMatch(p -> Math.hypot(p[0] - at.getX(), p[2] - at.getZ()) < least)) {
               continue;
            }
            double y = ground(stage, at.getX(), at.getZ());
            boolean free = true;
            for (int k = 0; k < 27 && free; k++) {
               // nothing of the plates, the horns or a tree
               free = stage.level.getBlockState(stage.middle.offset(at.getX() + k % 3 - 1, Mth.ceil(y) + 1 + k / 9, at.getZ() + k / 3 % 3 - 1)).isAir();
            }
            if (free) {
               for (int k = 0; k < 9; k++) {
                  // on a half step it stands on the higher side
                  y = Math.max(y, ground(stage, at.getX() + k % 3 - 1, at.getZ() + k / 3 - 1));
               }
               for (int k = 0; k < 18; k++) {
                  // or on what has grown there
                  BlockPos by = new BlockPos(at.getX() + k % 3 - 1, Mth.floor(y) + k / 9, at.getZ() + k / 3 % 3 - 1);
                  var body = stage.level.getBlockState(stage.middle.offset(by)).getCollisionShape(stage.level, stage.middle.offset(by));
                  y = body.isEmpty() ? y : Math.max(y, by.getY() + body.max(net.minecraft.core.Direction.Axis.Y));
               }
               if (y - ground(stage, at.getX(), at.getZ()) < 0.75) {
                  all.add(new double[]{at.getX(), y, at.getZ()});
               }
            }
         }
      }
      return all;
   }

   private void group(GateStage stage, int group) {
      this.put(stage, group, LIES[stage.arrangement][group - 1], GROUPS[group - 1], group * 7 + stage.arrangement);
   }

   private void put(GateStage stage, int group, double[] in, String who, int seed) {
      List<Character> come = new ArrayList<>();
      for (char kind : new char[]{'S', 'L', 'o', 'h', 'g', 'u'}) {
         int usual = (int)who.chars().filter(c -> c == kind).count();
         int many = usual == 0 ? 0 : Character.isUpperCase(kind) ? stage.elites(usual) : stage.count(usual);
         for (int i = 0; i < many; i++) {
            come.add(kind);
         }
      }
      List<double[]> at = spots(stage, in, come.size(), seed);
      for (int i = 0; i < come.size() && !at.isEmpty(); i++) {
         double[] p = at.get(i % at.size());
         stage.add(group, type(come.get(i)), p[0], p[1] + 0.02, p[2], (float)(360.0 * GateS4Backs.hash(i, seed, 13)));
      }
   }

   /** A rider's lantern under a loose scale. Touched, it goes to the hook where riders hung it when they were home. */
   private void lantern(GateStage stage) {
      double y = GateS4Backs.wingTop(0, -96, 29);
      stage.prop("lantern", -96, y, 29, 70, 0, 1.4F, 1.4F, (lantern, hunter) -> {
         if (lantern.state() == 0) {
            lantern.state(1);
            stage.sound(SoundEvents.LANTERN_PLACE, -96, y + 1, 29, 1.4F, 0.8F);
            stage.after(40, () -> stage.sound(SoundEvents.CHAIN_PLACE, -96, y + 2, 29, 1.0F, 1.2F));
            stage.find(hunter);
         }
      });
   }

   // ---------------------------------------------------------------- a hold

   private static final String[] WAVES = {"uuuuu", "uuugg", "hhoo", "Luug", "gghhoo", "Shhgu", "SLg"};
   /** The waves come up by the hips, from the west wing and from the east wing. */
   private static final double[][] COMES = {{36, 10, 8, 26}, {4, 10, -44, -28}, {64, 9, -42, -26}};

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      double[] in = COMES[wave % COMES.length];
      this.put(stage, stage.waveGroup(), in, WAVES[Math.min(wave, WAVES.length) - 1], 40 + wave);
      stage.sound(SoundEvents.ENDER_DRAGON_FLAP, in[0], 4, in[2], 6.0F, 0.5F);
   }

   // ---------------------------------------------------------------- the ways over

   @Override
   protected void cleared(GateStage stage, int group) {
      if (stage.clear != GateRoll.Clear.PURGE) {
         return;
      }
      int last = stage.arrangement == 0 ? 3 : 2;
      boolean all = true;
      for (int g = 1; g <= last; g++) {
         all &= stage.over(g);
      }
      this.call(stage, group % 2 == 0);
      if (all && run(stage).over != null) {
         this.lower(stage);
      }
   }

   /** One of the two dragons calls: she high, he low. */
   private void call(GateStage stage, boolean he) {
      stage.sound(SoundEvents.ENDER_DRAGON_AMBIENT, he ? 36 : -36, 10, he ? -70 : -30, 8.0F, he ? 0.45F : 0.75F);
   }

   /** The wing, or the tail, comes down between them; then it is ground. */
   private void lower(GateStage stage) {
      Run run = run(stage);
      FloorProp over = run.over;
      run.over = null;
      over.state(1);
      boolean wing = stage.arrangement == 0;
      double x = wing ? 4 : 6, z = wing ? 22 : 72;
      stage.sound(SoundEvents.ENDER_DRAGON_FLAP, x, 8, z, 8.0F, 0.4F);
      stage.after(LAYS / 2, () -> stage.sound(SoundEvents.ENDER_DRAGON_FLAP, x, 4, z, 8.0F, 0.35F));
      stage.after(LAYS, () -> {
         run.there |= wing ? GateS4Backs.WING : GateS4Backs.TAIL;
         for (GateS4Place.Cell c : GateS4Place.over(stage.arrangement)) {
            put(stage, c.x(), c.y(), c.z(), c.state());
         }
         over.passing(3);
         stage.sound(SoundEvents.RAVAGER_STEP, x, 0, z, 6.0F, 0.4F);
         Vec3 at = stage.world(wing ? 28 : -24, 0.5, wing ? 22 : 63);
         stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 60, 3.0, 0.4, 5.0, 0.06);
         for (ServerPlayer hunter : stage.hunters()) {
            // nobody is left inside what has just come down
            double hx = stage.x(hunter.getX()), hz = stage.z(hunter.getZ()), top = ground(stage, Mth.floor(hx + 0.5), Mth.floor(hz + 0.5));
            if (top > stage.y(hunter.getY()) + 0.4 && top < stage.y(hunter.getY()) + 6) {
               hunter.teleportTo(hunter.getX(), stage.world(0, top + 0.1, 0).y, hunter.getZ());
            }
         }
      });
   }

   @Override
   protected void opened(GateStage stage) {
      Run run = run(stage);
      if (run.over != null) {
         this.lower(stage);
      }
      if (run.veil != null) {
         FloorProp veil = run.veil;
         run.veil = null;
         veil.state(1);
         veil.passing(60);
         stage.sound(SoundEvents.WARDEN_DEATH, 36, 4, 4, 4.0F, 0.6F);
      }
      stage.after(30, () -> {
         for (GateS4Place.Cell c : GateS4Place.veil(stage.arrangement)) {
            put(stage, c.x(), c.y(), c.z(), Blocks.AIR.defaultBlockState());
         }
         run.open = true;
      });
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      stage.lord(umbral.get(), 36, 0, -34, 0);
      stage.mood(UP);
      stage.sound(SoundEvents.WARDEN_EMERGE, 36, 10, -40, 8.0F, 0.5F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      Run run = run(stage);
      this.level(stage);
      if (phase == 2) {
         stage.after(90, () -> this.tip(stage, true));
      } else if (phase == 3) {
         stage.mood(LAST);
         run.him = stage.prop("him", 0, 0, 0, 0, 0);
         stage.sound(SoundEvents.WARDEN_ROAR, 88, 0, -40, 9.0F, 0.4F);
         stage.after(40, () -> stage.sound(SoundEvents.ENDER_DRAGON_GROWL, 88, 0, -20, 9.0F, 0.4F));
         stage.after(RISES, () -> {
            run.his = GateS4Place.him();
            run.his.sort(Comparator.comparingInt(GateS4Place.Cell::z));
            run.lay = run.his;
            run.laid = 0;
         });
      }
   }

   /** His neck, from where his back ends to where his head is: its art finds the head. */
   void neck(GateStage stage) {
      Run run = run(stage);
      if (run.neck == null) {
         run.neck = stage.prop("neck", 0, 0, 0, 0, 0);
      }
   }

   // ---------------------------------------------------------------- climb and dive

   /** The flight climbs or dives. Not twice at once, and not in totality. */
   boolean tip(GateStage stage, boolean up) {
      Run run = run(stage);
      int base = stage.mood();
      if (stage.won || base >= 10 || base == TOTAL || stage.age - run.tipped < GateS4Flight.LASTS + 60) {
         return false;
      }
      run.tipped = stage.age;
      stage.mood(base + (up ? CLIMB : DIVE));
      this.call(stage, stage.age % 2 == 0);
      for (ServerPlayer hunter : stage.hunters()) {
         stage.level.playSound(null, hunter.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_1.value(), net.minecraft.sounds.SoundSource.AMBIENT, 0.9F, up ? 0.5F : 0.7F);
      }
      stage.after(GateS4Flight.LASTS, () -> this.level(stage));
      return true;
   }

   private void level(GateStage stage) {
      if (stage.mood() >= 10) {
         stage.mood(stage.mood() % 10);
      }
   }

   // ---------------------------------------------------------------- warnings

   /** A ring on the ground, as wide as it says; then the blow, if he who makes it still stands. The place is in the level. */
   static void mark(GateStage stage, DeepBoss by, Vec3 at, double radius, int ticks, float power, Runnable then) {
      double x = stage.x(at.x), z = stage.z(at.z), top = ground(stage, Mth.floor(x + 0.5), Mth.floor(z + 0.5));
      double y = top > -90 && Math.abs(top - stage.y(at.y)) < 4 ? top : stage.y(at.y);
      stage.prop("mark", x, y + 0.06, z, 0, ticks).size((float)radius).passing(ticks + 6);
      stage.after(ticks, () -> {
         if (!by.isAlive() || stage.won) {
            return;
         }
         Vec3 p = stage.world(x, y, z);
         Fx.ring(stage.level, p.x, p.y + 0.2, p.z, WARN);
         Fight.burst(by, p.x, p.y, p.z, radius, by.power(power), by.throwing());
         if (then != null) {
            then.run();
         }
      });
   }

   /** A strip on the ground where something will come through. */
   static void lane(GateStage stage, Vec3 from, float yaw, double far, double wide, int ticks) {
      int turn = Mth.floor(Mth.positiveModulo(yaw, 360.0F)), state = Math.min(ticks, 127) | turn << 7 | Math.min((int)Math.round(far), 127) << 16 | Math.min((int)Math.round(wide * 4), 63) << 23;
      stage.prop("lane", stage.x(from.x), stage.y(from.y) + 0.07, stage.z(from.z), 0, state).passing(ticks + 5);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Run run = run(stage);
      this.laying(stage, run);
      if (stage.won) {
         return;
      }
      if (stage.age % 3 == 0) {
         // the wind of the flight runs south past everyone; in a climb or a dive it comes from below or above
         for (ServerPlayer hunter : stage.watchers()) {
            var random = stage.level.random;
            for (int i = 0; i < 2; i++) {
               stage.level.sendParticles(hunter, ParticleTypes.WHITE_ASH, true, hunter.getX() + random.nextGaussian() * 9, hunter.getY() + 1 + random.nextDouble() * 6, hunter.getZ() - 12 - random.nextDouble() * 6, 0, 0.0, 0.0, 1.0, 1.4);
            }
         }
      }
      if (stage.age % 90 == 20) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.ELYTRA_FLYING, net.minecraft.sounds.SoundSource.AMBIENT, stage.mood() == TOTAL ? 0.02F : 0.12F, 0.5F);
         }
      }
      if (stage.age % 130 == 40) {
         stage.sound(SoundEvents.ENDER_DRAGON_FLAP, stage.age % 260 < 130 ? -60 : 10, 2, stage.age % 260 < 130 ? 30 : -30, 3.0F, 0.35F);
      }
      if (stage.lord() == null && stage.age - run.tipped > 800) {
         this.tip(stage, stage.age / 100 % 2 == 0);
      }
   }

   /** Blocks of his back, a few hundred a tick. */
   private void laying(GateStage stage, Run run) {
      if (run.lay == null) {
         return;
      }
      for (int i = 0; i < 700 && run.laid < run.lay.size(); i++) {
         GateS4Place.Cell c = run.lay.get(run.laid++);
         put(stage, c.x(), c.y(), c.z(), stage.won ? GateS4Place.cloud(c.state(), c.x(), c.y(), c.z()) : c.state());
      }
      if (run.laid >= run.lay.size()) {
         run.lay = null;
         run.there |= GateS4Backs.HIM;
         if (run.him != null) {
            run.him.passing(3);
            run.him = null;
         }
         stage.sound(SoundEvents.RAVAGER_STEP, 76, 0, -24, 6.0F, 0.4F);
      }
   }

   // ---------------------------------------------------------------- the ending: daylight

   @Override
   public int endingTicks() {
      return 280;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Run run = run(stage);
      if (t == 0) {
         this.level(stage);
         stage.sound(SoundEvents.BEACON_POWER_SELECT, 60, 6, -30, 6.0F, 0.5F);
         if (run.neck != null) {
            run.neck.state(1);
            run.neck.passing(200);
         }
      }
      if (t == 40) {
         stage.mood(DAY);
         stage.sound(SoundEvents.BEACON_ACTIVATE, 36, 20, -60, 8.0F, 0.6F);
      }
      if (run.his != null && run.lay == null && t >= 60 && t <= 160) {
         // from the neck to the tail he turns into cloud, and a cloud can be stood on
         int to = (int)((t - 59) / 101.0 * run.his.size());
         while (run.white < to) {
            GateS4Place.Cell c = run.his.get(run.white++);
            put(stage, c.x(), c.y(), c.z(), GateS4Place.cloud(c.state(), c.x(), c.y(), c.z()));
         }
         if (t % 4 == 0 && run.white < run.his.size()) {
            Vec3 at = stage.world(88, 1, run.his.get(run.white).z());
            stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 24, 7.0, 0.8, 1.0, 0.03);
         }
      }
      if (t == 100 || t == 150) {
         this.call(stage, t == 150);
      }
      if (t == 160) {
         stage.sound(SoundEvents.ENDER_DRAGON_FLAP, 0, 2, 0, 8.0F, 0.4F);
      }
      if (t == 240) {
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 36, 6, -18, 6.0F, 0.6F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      RUNS.remove(stage);
   }
}
