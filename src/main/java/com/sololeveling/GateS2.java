package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate s2, the Stilled Storm: a sea in the worst second of a storm, and that second has not passed. Each time a group falls
 * the storm gets one heartbeat of its time back ({@link GateS2Fight#clock}). Plan: docs/gates/s2-stilled-storm.md.
 * This class only says what there is; the place is {@link GateS2Ground}, the fight {@link GateS2Fight}.
 */
public final class GateS2 extends GatePlan {
   static DeferredHolder<EntityType<?>, EntityType<GateS2Crew.Stillhand>> STILLHAND;
   static DeferredHolder<EntityType<?>, EntityType<GateS2Crew.Spindrift>> SPINDRIFT;
   static DeferredHolder<EntityType<?>, EntityType<GateS2Crew.Leadsman>> LEADSMAN;
   static DeferredHolder<EntityType<?>, EntityType<GateS2Crew.Bulkhead>> BULKHEAD;
   static DeferredHolder<EntityType<?>, EntityType<GateS2Elites.Prow>> PROW;
   static DeferredHolder<EntityType<?>, EntityType<GateS2Elites.Trawl>> TRAWL;
   static DeferredHolder<EntityType<?>, EntityType<GateS2Ysveld>> YSVELD;
   /** What the mood is when the wave comes down and the morning after. */
   public static final int MORNING = 20;

   public GateS2() {
      super("s2", GateS2Fight.AURORA);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:blue_ice", 32, 64), GateSpoils.e("minecraft:heart_of_the_sea", 1, 1), GateSpoils.e("minecraft:dark_oak_log", 48, 64));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-100, -24, -114, 100, 64, 100);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 6, 88);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -34);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, -14);
   }

   @Override
   public double lordReach() {
      return 24.0;
   }

   @Override
   public int fallBelow() {
      return -20;
   }

   @Override
   public float fallCost() {
      return 0.1F;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return stage.won ? new BlockPos(0, 0, -16) : stage.clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, -8) : this.entry();
   }

   /** The floor of the Lee is what the fight hangs on: its leads, and the ice between them. */
   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return place.getY() >= 0 || Math.hypot(place.getX(), place.getZ() - GateS2Ground.LEE_Z) > 31.0;
   }

   @Override
   protected void build(FloorCanvas c, int arrangement) {
      GateS2Sea.build(c, arrangement);
   }

   @Override
   public List<Block> stone() {
      // clear ice of ours and not packed ice: nobody slips before it
      return List.of(FloorBlocks.CLEAR_ICE.get(), Blocks.SNOW_BLOCK, Blocks.DARK_OAK_PLANKS);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.SNOWFLAKE;
   }

   // ---------------------------------------------------------------- what is carved

   @Override
   public List<String> shapes() {
      return List.of("hall", "wave", "constancy", "patience", "masts", "bolt", "strike", "surge", "calm", "roll", "spar", "ball", "breaker", "lamp", "boat", "star", "rope", "spill", "coat", "depth",
         "lead", "float", "anchor", "wheel", "stillhand", "spindrift", "leadsman", "bulkhead", "prow", "trawl", "ysveld");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      switch (name) {
         case "hall" -> GateS2Shapes.hall(s);
         case "wave" -> GateS2Shapes.wave(s);
         case "constancy" -> GateS2Shapes.constancy(s);
         case "patience" -> GateS2Shapes.patience(s);
         case "masts" -> GateS2Shapes.masts(s);
         case "bolt" -> GateS2Shapes.bolt(s);
         case "strike" -> GateS2Shapes.strike(s);
         case "surge" -> GateS2Shapes.surge(s);
         case "calm" -> GateS2Shapes.calm(s);
         case "roll" -> GateS2Shapes.roll(s);
         case "spar" -> GateS2Shapes.spar(s);
         case "ball" -> GateS2Shapes.ball(s);
         case "breaker" -> GateS2Shapes.breaker(s);
         case "lamp" -> GateS2Shapes.lamp(s);
         case "boat" -> GateS2Shapes.boat(s);
         case "star" -> GateS2Shapes.star(s);
         case "rope" -> GateS2Shapes.rope(s);
         case "spill" -> GateS2Shapes.spill(s);
         case "coat" -> GateS2Shapes.coat(s);
         case "depth" -> GateS2Shapes.depth(s);
         case "lead" -> GateS2Bodies.lead(s);
         case "float" -> GateS2Bodies.floats(s);
         case "anchor" -> GateS2Bodies.anchor(s);
         case "wheel" -> GateS2Bodies.loose(s);
         case "stillhand" -> GateS2Bodies.stillhand(s);
         case "spindrift" -> GateS2Bodies.spindrift(s);
         case "leadsman" -> GateS2Bodies.leadsman(s);
         case "bulkhead" -> GateS2Bodies.bulkhead(s);
         case "prow" -> GateS2Bodies.prow(s);
         case "trawl" -> GateS2Bodies.trawl(s);
         case "ysveld" -> GateS2Bodies.ysveld(s);
         default -> {
         }
      }
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "wave", "surge", "calm" -> 240.0;
         case "constancy", "bolt" -> 130.0;
         case "strike" -> 64.0;
         case "roll", "spill", "spar", "wheel", "ball" -> 40.0;
         case "masts", "patience", "anchor" -> 34.0;
         default -> 24.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 6.5, 88, 180, -10), new View("crest", 18, 7.5, 58, 180, -6), new View("saddle", 0, 3.5, 12, 180, -10), new View("lee", 0, 0.5, -10, 180, -18),
         new View("hulk", -50, 1.5, 46, 200, -2), new View("spout", -44, 1.5, 4, 145, -14), new View("whirl", 34, 2.5, 26, -60, 14), new View("masts", 50, 0.5, 6, 190, -8),
         new View("ysveld", 0, 0.5, -20, 180, -16, 20, "ysveld", FloorMob.REST), new View("broadside", 0, 0.5, -20, 180, -16, 20, "ysveld", GateS2Ysveld.BROADSIDE),
         new View("letgo", 3, 0.5, -20, 180, -20, 24, "ysveld", GateS2Ysveld.LETGO), new View("cast", 3, 0.5, -20, 180, -14, 27, "ysveld", GateS2Ysveld.CAST),
         new View("cold", 3, 0.5, -20, 180, -14, 32, "ysveld", GateS2Ysveld.COLD), new View("bring", 0, 0.5, -16, 180, -22, 40, "ysveld", GateS2Ysveld.BRING),
         new View("stillhand", 0, 0.5, -24, 180, -4, 13, "stillhand", GateS2Crew.Stillhand.GAFF), new View("spindrift", 0, 0.5, -24, 180, -8, 10, "spindrift", GateS2Crew.Spindrift.STOOP),
         new View("leadsman", 0, 0.5, -24, 180, -8, 12, "leadsman", GateS2Crew.Leadsman.CAST), new View("bulkhead", 0, 0.5, -24, 180, -8, 20, "bulkhead", GateS2Crew.Bulkhead.DOOR),
         new View("prow", 0, 0.5, -22, 180, -8, 24, "prow", GateS2Elites.Prow.FOUNDER), new View("trawl", 0, 0.5, -22, 180, -6, 16, "trawl", GateS2Elites.Trawl.DRAG));
   }

   // ---------------------------------------------------------------- who is there

   @Override
   protected void register() {
      STILLHAND = FloorMob.type("gs2", "stillhand", GateS2Crew.Stillhand::new, 0.8F, 2.2F);
      SPINDRIFT = FloorMob.type("gs2", "spindrift", GateS2Crew.Spindrift::new, 1.4F, 0.9F);
      LEADSMAN = FloorMob.type("gs2", "leadsman", GateS2Crew.Leadsman::new, 0.9F, 3.1F);
      BULKHEAD = FloorMob.type("gs2", "bulkhead", GateS2Crew.Bulkhead::new, 2.0F, 3.6F);
      PROW = FloorMob.type("gs2", "prow", GateS2Elites.Prow::new, 2.8F, 4.4F);
      TRAWL = FloorMob.type("gs2", "trawl", GateS2Elites.Trawl::new, 3.0F, 2.4F);
      YSVELD = FloorMob.type("gs2", "ysveld", GateS2Ysveld::new, 2.8F, 9.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(STILLHAND.get(), FloorMob.stats(1.0, 1.0, 0.29).build());
      event.put(SPINDRIFT.get(), FloorMob.stats(0.5, 0.8, 0.3).build());
      event.put(LEADSMAN.get(), FloorMob.stats(1.0, 1.0, 0.24).build());
      event.put(BULKHEAD.get(), FloorMob.stats(2.5, 1.2, 0.2).build());
      event.put(PROW.get(), FloorMob.stats(7.0, 1.4, 0.3).build());
      event.put(TRAWL.get(), FloorMob.stats(6.0, 1.2, 0.28).build());
      event.put(YSVELD.get(), GateLord.lord(Rank.S, 1.6, 0.25).build());
   }

   @Override
   public int enemies() {
      return 26;
   }

   @Override
   public int areas() {
      return 4;
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void begin(GateStage stage) {
      GateS2Fight.of(stage).begin();
   }

   @Override
   protected void lord(GateStage stage) {
      GateS2Fight.of(stage).lord();
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateS2Fight.of(stage).wave(wave);
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      GateS2Fight.of(stage).cleared(group);
   }

   @Override
   protected void opened(GateStage stage) {
      GateS2Fight.of(stage).opened();
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateS2Fight.of(stage).turned(phase);
      if (stage.lord() instanceof GateS2Ysveld him) {
         him.goes(phase);
      }
   }

   @Override
   protected void tick(GateStage stage) {
      GateS2Fight fight = GateS2Fight.of(stage);
      fight.tick();
      fight.keep();
      if (!stage.won && stage.age % 5 == 0) {
         this.still(stage);
      }
   }

   /** One held note, no wind, and drops that ring where a shoulder brushes them. */
   private void still(GateStage stage) {
      for (ServerPlayer player : stage.watchers()) {
         if (stage.age % 100 == 0) {
            player.playNotifySound(SoundEvents.BEACON_AMBIENT, SoundSource.AMBIENT, 0.4F, 0.5F);
         }
         double x = stage.x(player.getX()), z = stage.z(player.getZ());
         boolean drops = Math.hypot(x, z - 86) < 14 || Math.hypot(x - GateS2Ground.RAIN_X, z - GateS2Ground.RAIN_Z) < 20;
         if (drops && player.getKnownMovement().horizontalDistanceSqr() > 0.004 && player.getRandom().nextInt(7) == 0) {
            stage.level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT, 0.5F, 1.4F + player.getRandom().nextFloat() * 0.6F);
         }
         // snow that hangs
         stage.level.sendParticles(player, ParticleTypes.SNOWFLAKE, false, player.getX(), player.getY() + 3.0, player.getZ(), 3, 9.0, 3.0, 9.0, 0.0);
      }
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateS2Fight.of(stage).ending(t);
   }

   @Override
   public int endingTicks() {
      return 440;
   }

   /** He goes by water. */
   @Override
   public boolean ambushes() {
      return false;
   }
}
