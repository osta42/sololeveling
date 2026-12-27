package com.sololeveling;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate e6, Kite Hill (docs/gates/e6-kite-hill.md): a round green hill in full daylight, hundreds of kites in a gale, and the
 * one who made them. The wind is the fight: whoever is upwind has it behind them.
 */
public final class GateE6 extends GatePlan {
   /** Warnings, which nothing else here is coloured like. */
   static final int VIOLET = 0x9A2BFF;
   /** The Tatters that are cut loose in a red gate. */
   static final int LOOSE = 60;
   /** Moods, for the sky and the light: noon, the gale, and still air. */
   public static final int NOON = 0, GALE = 1, CALM = 2;

   private static DeferredHolder<EntityType<?>, EntityType<GateE6Beast.Tatter>> tatter;
   private static DeferredHolder<EntityType<?>, EntityType<GateE6Beast.Sailhare>> sailhare;
   private static DeferredHolder<EntityType<?>, EntityType<GateE6Beast.Thistleback>> thistleback;
   private static DeferredHolder<EntityType<?>, EntityType<GateE6Maker>> maker;
   private static final Map<GateStage, Hill> HILLS = new StageMap<>();

   public GateE6() {
      super("e6", 0x5AB4F0);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:feather", 12, 24), GateSpoils.e("minecraft:phantom_membrane", 2, 4));
   }

   static EntityType<GateE6Beast.Tatter> tatter() {
      return tatter.get();
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-31, -18, -34, 31, 34, 30);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 24);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateE6Place.TOP, GateE6Place.MIDDLE);
   }

   @Override
   public double lordReach() {
      return 10.0;
   }

   @Override
   public int fallBelow() {
      return -10;
   }

   /** Nobody can fall from this hill. Should somebody get under it all the same, it costs them nothing. */
   @Override
   public float fallCost() {
      return 0.0F;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return GateE6Place.inside(x, z);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE6Place.build(canvas, arrangement);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.WHITE_TERRACOTTA, Blocks.STRIPPED_SPRUCE_LOG, Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CLOUD;
   }

   @Override
   public List<String> shapes() {
      return GateE6Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateE6Shapes.make(name, s);
   }

   @Override
   public double reach(String shape) {
      return shape.equals("unflown") || shape.equals("maker") ? 40.0 : 24.0;
   }

   @Override
   public List<View> views() {
      double top = GateE6Place.TOP;
      return List.of(new View("entry", 0, 0.5, 24, 180, -10), new View("slope", 0, 2.5, 14, 180, -8), new View("side-way", -14, 3.5, 12, 215, -4), new View("top", 0, top, 3, 180, -10),
         new View("top-west", -10, top, -6, 270, -6), new View("top-east", 10, top, -4, 90, -6), new View("mill", 5, top, -8, 160, -16), new View("back", 7, top, -28, 40, -6), new View("stone", -4, top, 1, 135, 2),
         new View("tree", 12, 5, 7, 235, -8), new View("look-back", 0, top, -10, 0, 0), new View("sky", 0, top, 0, 200, -42), new View("country", -20, 3, -8, 70, 6), new View("above", 0, 30, 24, 180, 44),
         new View("tatter", 0, top, 0, 180, 0, 6, "tatter", FloorMob.REST), new View("sailhare", 0, top, 0, 180, 2, 6, "sailhare", FloorMob.REST), new View("thistleback", 0, top, 0, 180, 4, 6, "thistleback", FloorMob.REST),
         new View("maker", 0, top, 0, 180, -8, 8, "maker", FloorMob.REST), new View("maker-cut", 0, top, 0, 180, -8, 14, "maker", GateE6Maker.CUT), new View("maker-cut-blow", 0, top, 0, 180, -8, 21, "maker", GateE6Maker.CUT),
         new View("maker-prick", 0, top, 0, 180, -8, 12, "maker", GateE6Maker.PRICK), new View("maker-paper", 0, top, 0, 180, -8, 19, "maker", GateE6Maker.PAPER), new View("maker-opens", 0, top, 0, 180, -10, 30, "maker", GateE6Maker.OPENS),
         new View("maker-sails", 0, top, 0, 180, -10, 14, "maker", GateE6Maker.SAILS), new View("maker-taken", 0, top, 0, 180, -4, 60, "maker", GateE6Maker.TAKEN));
   }

   // ---------------------------------------------------------------- who is here

   @Override
   protected void register() {
      tatter = FloorMob.type("ge6", "tatter", GateE6Beast.Tatter::new, 0.8F, 2.1F);
      sailhare = FloorMob.type("ge6", "sailhare", GateE6Beast.Sailhare::new, 0.9F, 1.6F);
      thistleback = FloorMob.type("ge6", "thistleback", GateE6Beast.Thistleback::new, 1.3F, 1.5F);
      maker = FloorMob.type("ge6", "maker", GateE6Maker::new, 1.2F, 3.7F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(tatter.get(), FloorMob.stats(0.7, 0.8, 0.31).add(Attributes.SAFE_FALL_DISTANCE, 64.0).build());
      event.put(sailhare.get(), FloorMob.stats(0.9, 0.9, 0.30).add(Attributes.SAFE_FALL_DISTANCE, 64.0).build());
      event.put(thistleback.get(), FloorMob.stats(1.6, 1.0, 0.20).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
      event.put(maker.get(), GateLord.lord(Rank.E, 1.5, 0.25).build());
   }

   @Override
   public int enemies() {
      return 9;
   }

   @Override
   public int areas() {
      return 3;
   }

   // ---------------------------------------------------------------- the wind, as the server keeps it

   /** What is kept about one stage. */
   static final class Hill {
      final GateStage stage;
      final int arrangement;
      FloorProp hall, child;
      /** Which way the last wind told blew or blows, how many there have been, and when it was told. */
      int way, number, told;
      /** Ticks to the next gust; whether this one is followed at once by another from elsewhere. */
      int rest = 80;
      boolean gust, second, taught;
      final boolean[] woken = new boolean[4];

      Hill(GateStage stage) {
         this.stage = stage;
         this.arrangement = stage.arrangement;
      }

      boolean gusting() {
         return this.gust;
      }

      int since() {
         return this.stage.age - this.told;
      }

      /** On its way over the hill, with some of the hill still before it. */
      boolean coming() {
         return this.gust && this.since() < 70;
      }

      double feels(Entity one) {
         return this.gust ? GateE6Wind.feels(GateE6Wind.state(this.way, GateE6Wind.GUST, this.arrangement), this.since(), this.stage.x(one.getX()), this.stage.z(one.getZ())) : 0.0;
      }

      /** A blow struck with a gust behind it counts for more. */
      float backed(LivingEntity target, DamageSource source, float amount) {
         if (!this.gust || !(source.getEntity() instanceof ServerPlayer hunter)) {
            return amount;
         }
         double x = target.getX() - hunter.getX(), z = target.getZ() - hunter.getZ(), far = Math.hypot(x, z);
         if (far < 0.3 || (x * GateE6Wind.wx(this.way) + z * GateE6Wind.wz(this.way)) / far < 0.4 || this.feels(target) < 0.3) {
            return amount;
         }
         Fx.slash(this.stage.level, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 3, 0.5, 0xFFFFFF);
         this.stage.level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.6F);
         return amount * 1.35F;
      }

      private void tell(int what) {
         this.hall.state(GateE6Wind.state(this.way, what, this.arrangement));
      }

      private void blow(int way) {
         this.way = way & 7;
         this.gust = true;
         this.number++;
         this.told = this.stage.age;
         this.tell(GateE6Wind.GUST);
         double x = -GateE6Wind.wx(this.way) * 12.0, z = GateE6Place.MIDDLE - GateE6Wind.wz(this.way) * 12.0;
         this.stage.sound(SoundEvents.BREEZE_INHALE, x, GateE6Place.TOP, z, 3.0F, 0.6F);
         this.stage.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, 0, GateE6Place.CAP, GateE6Place.MILL_Z, 2.5F, 0.5F);
      }

      private void tick() {
         int age = this.stage.age;
         if (age % 180 == 20) {
            this.stage.sound(SoundEvents.ELYTRA_FLYING, 0, GateE6Place.TOP + 6, GateE6Place.MIDDLE, 0.22F, 0.7F);
         }
         if (!this.gust) {
            if (--this.rest <= 0) {
               int next = this.number == 0 ? 0 : this.way + 1 + this.stage.level.getRandom().nextInt(7);
               this.blow(next);
               if (!this.taught) {
                  this.taught = true;
                  this.stage.say("gust");
               }
            }
            return;
         }
         int t = this.since();
         if (t == (int)GateE6Wind.SETS_OUT) {
            this.stage.sound(SoundEvents.BREEZE_WHIRL, -GateE6Wind.wx(this.way) * 14.0, 4, GateE6Place.MIDDLE - GateE6Wind.wz(this.way) * 14.0, 2.5F, 0.6F);
         }
         if (t == (int)GateE6Wind.comes(this.way, 0, GateE6Place.MIDDLE)) {
            this.stage.sound(SoundEvents.ELYTRA_FLYING, 0, GateE6Place.TOP + 2, GateE6Place.MIDDLE, 0.8F, 1.1F);
            this.stage.sound(SoundEvents.BREEZE_SLIDE, 0, GateE6Place.TOP + 1, GateE6Place.MIDDLE, 2.0F, 0.6F);
         }
         // the front throws up a little of what lies in the grass
         double front = (t - GateE6Wind.SETS_OUT) * GateE6Wind.PACE - GateE6Wind.OUT;
         if (t % 2 == 0 && t > GateE6Wind.SETS_OUT && front < 26.0) {
            double wx = GateE6Wind.wx(this.way), wz = GateE6Wind.wz(this.way);
            for (int i = 0; i < 4; i++) {
               double beside = (this.stage.level.getRandom().nextDouble() - 0.5) * 46.0, x = wx * front - wz * beside, z = wz * front + wx * beside + GateE6Place.MIDDLE;
               if (GateE6Place.inside(x, z)) {
                  Vec3 at = this.stage.world(x, GateE6Place.feet(x, z) + 0.4, z);
                  this.stage.level.sendParticles(i == 0 ? ParticleTypes.SMALL_GUST : ParticleTypes.CLOUD, at.x, at.y, at.z, 0, wx, 0.12, wz, 0.32);
               }
            }
         }
         if (t > GateE6Wind.LASTS) {
            this.gust = false;
            boolean lord = this.stage.lord() != null, gale = this.stage.mood() == GALE;
            this.second = gale && !this.second;
            this.rest = this.second ? 20 : (lord ? 40 : 70) + this.stage.level.getRandom().nextInt(lord ? 40 : 60);
            this.tell(GateE6Wind.BREEZE);
         }
      }

      private void drops() {
         this.gust = false;
         this.tell(GateE6Wind.STILL);
         for (ServerPlayer player : this.stage.watchers()) {
            player.connection.send(new ClientboundStopSoundPacket(SoundEvents.ELYTRA_FLYING.getLocation(), null));
         }
      }
   }

   static Hill hill(GateStage stage) {
      return HILLS.computeIfAbsent(stage, Hill::new);
   }

   @Override
   protected void ended(GateStage stage) {
      HILLS.remove(stage);
   }

   // ---------------------------------------------------------------- one climb

   @Override
   protected void begin(GateStage stage) {
      HILLS.remove(stage);
      Hill hill = hill(stage);
      hill.told = stage.age;
      hill.hall = stage.prop("hall", 0, 0, 0, 0, GateE6Wind.state(0, GateE6Wind.BREEZE, stage.arrangement));
      int[] tree = GateE6Place.TREE[stage.arrangement];
      hill.child = stage.prop("unflown", tree[0] + 3.0, GateE6Place.halves(tree[0], tree[1]) / 2 + 2.3, tree[1] + 1.6, 0, 0, 1.5F, 2.0F, (child, hunter) -> {
         if (child.state() == 0) {
            child.state(1);
            stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), tree[0] + 3, 6, tree[1] + 1, 1.2F, 1.4F);
            stage.sound(SoundEvents.WOOL_PLACE, tree[0] + 3, 6, tree[1] + 1, 1.4F, 1.4F);
            stage.after(14, () -> stage.find(hunter));
         }
      });
      if (stage.clear != GateRoll.Clear.HOLD) {
         this.beasts(stage);
      }
   }

   /** Three groups on the way up: a third of all of them in each. */
   private void beasts(GateStage stage) {
      int n = stage.count(9);
      for (int g = 0; g < 3; g++) {
         int from = n * g / 3, to = n * (g + 1) / 3;
         double[] lair = GateE6Place.LAIRS[stage.arrangement][g];
         int spot = 0;
         for (int i = from; i < to; i++) {
            double x = lair[0], z = lair[1];
            for (; spot < 80; spot++) {
               double a = spot * 2.39996 + 0.6 + g, r = 2.4 + 0.62 * Math.sqrt(spot * 5.0);
               x = lair[0] + Math.cos(a) * r;
               z = lair[1] + Math.sin(a) * r;
               if (GateE6Place.free(x, z, stage.arrangement) && z < 19.0) {
                  spot++;
                  break;
               }
            }
            int kind = i - from;
            this.put(stage, g + 1, g == 0 || kind % 4 == 0 || kind % 4 == 3 ? 0 : kind % 4, x, z, (float)(Math.toDegrees(Math.atan2(24.0 - z, -x)) - 90.0 + 50.0 * (Sculpt.hash(i, 3, 77) - 0.5)));
         }
      }
   }

   private GateE6Beast put(GateStage stage, int group, int kind, double x, double z, float yaw) {
      double y = GateE6Place.stands(x, z, 1.3);
      return switch (kind) {
         case 1 -> stage.add(group, sailhare.get(), x, y, z, yaw);
         case 2 -> stage.add(group, thistleback.get(), x, y, z, yaw);
         default -> stage.add(group, tatter.get(), x, y, z, yaw);
      };
   }

   @Override
   protected void opened(GateStage stage) {
      stage.say("quiet");
   }

   @Override
   protected void lord(GateStage stage) {
      stage.lord(maker.get(), 0, GateE6Place.TOP, -10, 0);
      stage.sound(SoundEvents.WOOL_PLACE, 0, GateE6Place.CAP, GateE6Place.MILL_Z, 3.0F, 0.6F);
      stage.sound(SoundEvents.BREEZE_JUMP, 0, GateE6Place.CAP, GateE6Place.MILL_Z, 2.5F, 0.6F);
      Hill hill = hill(stage);
      if (!hill.gust) {
         // time to look at him before the first one
         hill.rest = Math.max(hill.rest, 110);
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(GALE);
   }

   /** Rank E never rolls a hold; a trial may ask for one all the same. They come down out of the sky round the top. */
   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int n = Math.min(stage.count(2 + wave), stage.most());
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2.0 * i / n + wave;
         for (int k = 0; k < 12; k++, a += 0.45) {
            double x = Math.cos(a) * 9.0, z = GateE6Place.MIDDLE + Math.sin(a) * 9.0;
            if (GateE6Place.free(x, z, stage.arrangement)) {
               GateE6Beast one = this.put(stage, stage.waveGroup(), i % 3, x, z, 0.0F);
               if (one != null) {
                  one.rouse();
               }
               break;
            }
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      Hill hill = hill(stage);
      if (hill.hall == null || stage.won) {
         return;
      }
      hill.tick();
      if (stage.clear == GateRoll.Clear.HOLD || stage.age % 10 != 0) {
         return;
      }
      for (int g = 1; g <= 3; g++) {
         double[] lair = GateE6Place.LAIRS[stage.arrangement][g - 1];
         List<FloorMob> group = stage.group(g);
         if (!hill.woken[g] && (stage.near(lair[0], lair[1], 11.0) || group.stream().anyMatch(m -> !m.asleep()))) {
            hill.woken[g] = true;
         }
         if (hill.woken[g]) {
            for (FloorMob one : group) {
               if (one.asleep() && stage.awake() < stage.most()) {
                  one.rouse();
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the end

   /** Kites touch the ground between these ticks after the Lord has fallen. */
   public static final int FIRST_DOWN = 30, LAST_DOWN = 200;

   @Override
   public int endingTicks() {
      return 270;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Hill hill = hill(stage);
      if (hill.hall == null) {
         return;
      }
      if (t == 0) {
         hill.drops();
         stage.mood(CALM);
      }
      if (t == 18 || t == 36) {
         stage.sound(SoundEvents.BAMBOO_WOOD_DOOR_CLOSE, 0, GateE6Place.CAP, GateE6Place.MILL_Z, 2.0F, 0.5F);
      }
      if (t >= FIRST_DOWN && t <= LAST_DOWN && t % 5 == 0) {
         double a = t * 1.7, r = 5 + 18 * Sculpt.hash(t, 2, 91);
         stage.sound(t % 15 == 0 ? SoundEvents.WOOL_FALL : SoundEvents.WOOL_PLACE, Math.cos(a) * r, 3, GateE6Place.MIDDLE + Math.sin(a) * r, 1.1F, 0.7F + 0.5F * (float)Sculpt.hash(t, 3, 91));
      }
      if (t == 175 && hill.child != null && hill.child.state() == 1) {
         hill.child.state(2);
      }
      // a lark, high up
      if (t >= 222 && t < 262 && t % 3 == 0 && Sculpt.hash(t, 4, 91) > 0.25) {
         stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 6, GateE6Place.TOP + 14, -14, 0.9F, 1.5F + 0.5F * (float)Sculpt.hash(t, 5, 91));
      }
   }
}
