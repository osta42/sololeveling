package com.sololeveling;

import com.sololeveling.Floor17Mobs.Cadet;
import com.sololeveling.Floor17Mobs.Ninth;
import com.sololeveling.Floor17Mobs.Page;
import com.sololeveling.Floor17Mobs.Pretender;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Floor 17, the Hall of Heirs (docs/floors/17-hall-of-heirs.md): nine who grew because the crown did not. */
public final class Floor17 extends FloorPlan {
   /** Rows of candle stands, at 9 to each side of the runner. */
   static final int[] CANDLES = {66, 48, 34, 18, 4, -12, -26, -42, -56};
   static DeferredHolder<EntityType<?>, EntityType<Page>> PAGE;
   static DeferredHolder<EntityType<?>, EntityType<Cadet>> CADET;
   static DeferredHolder<EntityType<?>, EntityType<Pretender>> PRETENDER;
   static DeferredHolder<EntityType<?>, EntityType<Ninth>> NINTH;
   private static final Map<FloorStage, Floor17Fight> FIGHTS = new WeakHashMap<>();

   public Floor17() {
      super(17);
   }

   static Floor17Fight fight(FloorStage stage) {
      return stage == null ? null : FIGHTS.get(stage);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-50, -4, -100, 49, 66, 100);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 88);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 8, -58);
   }

   @Override
   protected void build(FloorCanvas canvas) {
      Floor17Room.build(canvas);
   }

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public double reach(String shape) {
      return shape.startsWith("cloth") ? 40 : switch (shape) {
         case "chain" -> 100;
         case "beam" -> 50;
         case "wreath" -> 24;
         default -> shape.startsWith("crown") ? 30 : 16;
      };
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor17Shapes.draw(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "robe", "page1", "page2", "page3", "page4", "cadet1", "cadet2", "cadet3", "pretender", "ninth", "crown1", "crown2", "crown3", "crown4", "cloth1", "cloth2", "cloth3", "cloth4", "chain", "lid", "beam", "quill", "candle", "wreath");
   }

   @Override
   protected void register() {
      PAGE = FloorMob.type(17, "page", Page::new, 0.7F, 1.3F);
      CADET = FloorMob.type(17, "cadet", Cadet::new, 0.8F, 2.7F);
      PRETENDER = FloorMob.type(17, "pretender", Pretender::new, 1.9F, 4.2F);
      NINTH = FloorMob.type(17, "ninth", Ninth::new, 1.8F, 5.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(PAGE.get(), FloorMob.stats(0.5, 1, 0.34).build());
      event.put(CADET.get(), FloorMob.stats(1.0, 1, 0.25).build());
      event.put(PRETENDER.get(), FloorMob.stats(2.5, 1, 0.19).build());
      event.put(NINTH.get(), FloorMob.stats(3.0, 1, 0.22).build());
   }

   @Override
   public int enemies() {
      return 14;
   }

   @Override
   protected void begin(FloorStage stage) {
      Floor17Fight fight = new Floor17Fight(stage);
      FIGHTS.put(stage, fight);
      fight.begin();
   }

   @Override
   protected void tick(FloorStage stage) {
      Floor17Fight fight = FIGHTS.get(stage);
      if (fight != null) {
         fight.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      Floor17Fight fight = FIGHTS.get(stage);
      if (fight != null) {
         fight.won();
      }
   }

   @Override
   public List<View> views() {
      return List.of(
         new View("lift", 0, 0.1, 87, 180, -6),
         new View("nave", 0, 2.1, 40, 180, -10),
         new View("statue5", -10, 6, 6, 118, -22),
         new View("sleeper", -8, 1, 57, 90, 2),
         new View("eighth", 8, 7, -34, -90, -4),
         new View("court", 0, 8.1, -50, 180, -14),
         new View("page_pluck", -4, 0, 60, 180, 4, 9, "f17_page", Page.PLUCK),
         new View("page_flit", -4, 0, 60, 180, 0, 15, "f17_page", Page.FLIT),
         new View("page_snatch", -4, 0, 60, 180, 2, 13, "f17_page", Page.SNATCH),
         new View("cadet_salute", -4, 0, 60, 180, 0, 9, "f17_cadet", Cadet.SALUTE),
         new View("cadet_triple", -4, 0, 60, 180, 0, 43, "f17_cadet", Cadet.TRIPLE),
         new View("pretender_ask", 0, 6, -24, 180, -6, 18, "f17_pretender", Pretender.ASK),
         new View("ninth_throw", 0, 8, -51, 180, -10, 34, "f17_ninth", Ninth.THROW),
         new View("ninth_order", 0, 8, -51, 180, -10, 22, "f17_ninth", Ninth.ORDER),
         new View("cadet_bow", -4, 0, 60, 180, 0, 11, "f17_cadet", Cadet.BOW),
         new View("cadet_lunge", -4, 0, 60, 160, 0, 20, "f17_cadet", Cadet.BOW),
         new View("cadet_guard", -4, 0, 60, 180, 0, 24, "f17_cadet", Cadet.GUARD),
         new View("cadet_descend", -4, 0, 56, 90, -14, 22, "f17_cadet", Cadet.DESCEND),
         new View("pretender_fan", 0, 6, -24, 180, -8, 17, "f17_pretender", Pretender.FAN),
         new View("pretender_waltz", 0, 6, -24, 180, -6, 32, "f17_pretender", Pretender.WALTZ),
         new View("pretender_curtsey", 0, 6, -24, 180, 0, 45, "f17_pretender", Pretender.CURTSEY),
         new View("ninth_hand", 0, 8, -51, 180, -10, 14, "f17_ninth", Ninth.HAND),
         new View("ninth_gilding", 0, 8, -51, 180, -10, 24, "f17_ninth", Ninth.GILDING),
         new View("ninth_audience", 12, 13, -46, 150, 26, 32, "f17_ninth", Ninth.AUDIENCE),
         new View("ninth_wakes", 0, 9, -53, 180, 0, 85, "f17_ninth", FloorMob.WAKE),
         new View("last_plinth", -9, 11, -66, 214, -4),
         new View("home", 0, 15.1, -81, 0, -10),
         new View("robes", -42, 0.1, 70, 180, 0),
         new View("frames", 42, 0.1, 70, 180, 0),
         new View("high", 26, 27, 38, 152, 26));
   }
}
