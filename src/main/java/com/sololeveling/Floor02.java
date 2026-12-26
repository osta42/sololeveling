package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 2, the Long Ward (docs/floors/02-long-ward.md). Its blocks and fittings are in {@link Floor02Hall}, the ward's own
 * module in {@link Floor02Ward}, what moves in {@link Floor02Shapes}, the fight in {@link Floor02Fight}, those who hold it
 * in {@link Floor02Mobs}.
 */
public final class Floor02 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor02Mobs.Bedridden>> bedridden;
   static DeferredHolder<EntityType<?>, EntityType<Floor02Mobs.Snuffer>> snuffer;
   static DeferredHolder<EntityType<?>, EntityType<Floor02Mobs.Turner>> turner;
   static DeferredHolder<EntityType<?>, EntityType<Floor02Mobs.Sister>> sister;

   public Floor02() {
      super(2);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-31, -6, -92, 31, 31, 91);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 84);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -60);
   }

   @Override
   protected void build(FloorCanvas c) {
      Floor02Hall.build(c);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "bedridden", "snuffer", "turner", "sister", "front", "great", "board", "arc", "line", "ring", "lane", "hatch", "hush", "cone", "wreck", "bedfall", "low", "bundle", "oil", "cot", "shade");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor02Shapes.shape(name, s);
   }

   /** The floor as it is lit first, then each kind in each attack, and the lamps going out last: they do not come back for a picture. */
   @Override
   public List<View> views() {
      List<View> all = new ArrayList<>();
      all.add(new View("lift", 0, 0.5, 84, 180, -4, 80, null, -1));
      all.add(new View("ward-door", 0, 0.5, 76, 180, -8));
      all.add(new View("beds", 2, 0.5, 67, 145, 4));
      all.add(new View("cubicle", -4.5, 0.5, 68.5, 90, 6));
      all.add(new View("lamp", 2, 0.5, 70, 180, -42));
      all.add(new View("linen", -18, 0.5, 74, 180, 0));
      all.add(new View("sluice", 24, 0.5, 59.5, 270, 8));
      all.add(new View("great-shut", 0, 0.5, 57, 180, -6, 90, null, -1));
      all.add(new View("sit-up", 0, 0.5, 50, 180, 2, 24, "bedridden", FloorMob.WAKE));
      all.add(new View("grab", 0, 0.5, 58, 180, 12, 13, "bedridden", Floor02Mobs.Bedridden.GRAB));
      all.add(new View("tangled", 0, 0.5, 58, 180, 12, 14, "bedridden", Floor02Mobs.Bedridden.TANGLED));
      all.add(new View("crawl", 0, 0.5, 58, 180, 12, 20, "bedridden", Floor02Mobs.Bedridden.CRAWL));
      all.add(new View("station", 0, 0.5, 40, 180, -2, 80, null, -1));
      all.add(new View("crossing-arm", 5, 0.5, 34, 250, -8));
      all.add(new View("thrust", 9, 0.5, 40, 180, 0, 13, "snuffer", Floor02Mobs.Snuffer.THRUST));
      all.add(new View("hook", 9, 0.5, 40, 180, 0, 16, "snuffer", Floor02Mobs.Snuffer.HOOK));
      all.add(new View("snuff", 9, 0.5, 40, 180, 4, 22, "snuffer", Floor02Mobs.Snuffer.SNUFF));
      all.add(new View("douse", 0, 0.5, 62, 180, -14, 22, "snuffer", Floor02Mobs.Snuffer.DOUSE));
      all.add(new View("low-sweep", 9, 0.5, 40, 180, 6, 23, "snuffer", Floor02Mobs.Snuffer.LOW));
      all.add(new View("charge", 1.5, 0.5, 18, 180, 4, 22, "turner", Floor02Mobs.Turner.CHARGE));
      all.add(new View("sweep", 0, 0.5, 18, 180, 0, 18, "turner", Floor02Mobs.Turner.SWEEP));
      all.add(new View("turn-over", 0, 0.5, 18, 180, 2, 20, "turner", Floor02Mobs.Turner.TURN));
      all.add(new View("bed-drop", 0, 0.5, 18, 180, -4, 24, "turner", Floor02Mobs.Turner.DROP));
      all.add(new View("hurl", 0, 0.5, 18, 180, -4, 22, "turner", Floor02Mobs.Turner.HURL));
      all.add(new View("shove", 0, 0.5, 18, 180, 2, 26, "turner", Floor02Mobs.Turner.SHOVE));
      all.add(new View("wash", 0, -1.5, -23, 180, -2, 80, null, -1));
      all.add(new View("wash-side", -16, -1.5, -38, 330, 4));
      all.add(new View("missing-bed", 2, 0.5, -73, 90, 4));
      all.add(new View("board", 0, 0.5, -62, 180, -16));
      all.add(new View("swing", 0, 0.5, -48, 180, 0, 15, "sister", Floor02Mobs.Sister.SWING));
      all.add(new View("long-shadow", 0, 0.5, -48, 180, 0, 22, "sister", Floor02Mobs.Sister.SHADOW));
      all.add(new View("hush", 0, 0.5, -48, 180, 4, 34, "sister", Floor02Mobs.Sister.HUSH));
      all.add(new View("rounds", 0, 0.5, -48, 180, 0, 40, "sister", Floor02Mobs.Sister.ROUND));
      all.add(new View("oil", 0, 0.5, -48, 180, 4, 34, "sister", Floor02Mobs.Sister.OIL));
      all.add(new View("swap", 0, 0.5, -48, 180, 0, 14, "sister", Floor02Mobs.Sister.SWAP));
      all.add(new View("above", 0, 14, 10, 180, 24));
      // the moment begins when someone who only looks stands in bay 8
      all.add(new View("moment-0", 0, 0.5, 2, 180, -4, 30, null, -1));
      all.add(new View("moment-6", 0, 0.5, 2, 180, -4, 100, null, -1));
      all.add(new View("moment-12", 1, 0.5, 3, 215, 0, 110, null, -1));
      all.add(new View("moment-14", 0, 0.5, -3, 180, -8, 36, null, -1));
      all.add(new View("dark-back", 0, 0.5, -8, 0, 0, 80, null, -1));
      return all;
   }

   /** Grave Hush holds only where the ward's lamps are out ({@link Floor02Hush}). */
   @Override
   public boolean ownTwist() {
      return true;
   }

   /** The bed's lane runs 24 blocks out from the one who charges. */
   @Override
   public double reach(String shape) {
      return shape.equals("lane") ? 27.0 : super.reach(shape);
   }

   @Override
   protected void register() {
      NeoForge.EVENT_BUS.register(Floor02Hush.class);
      bedridden = FloorMob.type(2, "bedridden", Floor02Mobs.Bedridden::new, 0.9F, 1.1F);
      snuffer = FloorMob.type(2, "snuffer", Floor02Mobs.Snuffer::new, 0.8F, 2.8F);
      turner = FloorMob.type(2, "turner", Floor02Mobs.Turner::new, 1.5F, 3.2F);
      sister = FloorMob.type(2, "sister", Floor02Mobs.Sister::new, 1.1F, 3.1F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(bedridden.get(), FloorMob.stats(0.5, 1.0, 0.30).build());
      event.put(snuffer.get(), FloorMob.stats(1.0, 1.0, 0.23).build());
      event.put(turner.get(), FloorMob.stats(2.5, 1.0, 0.20).build());
      event.put(sister.get(), FloorMob.stats(2.5, 1.0, 0.26).build());
   }

   /** Its far end was missing at 8 chunks (test T10, 2026-12-24). */
   @Override
   public int sight() {
      return 12;
   }

   @Override
   public int enemies() {
      return 15;
   }

   @Override
   protected void begin(FloorStage stage) {
      Floor02Fight.begin(stage);
   }

   @Override
   protected void tick(FloorStage stage) {
      Floor02Fight fight = Floor02Fight.of(stage);
      if (fight != null) {
         fight.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      Floor02Fight fight = Floor02Fight.of(stage);
      if (fight != null) {
         fight.won();
      }
   }
}
