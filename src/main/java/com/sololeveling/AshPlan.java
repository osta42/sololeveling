package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * A Lord who has a ground of its own out in the land, not a gate (docs/overhaul/WASTELAND.md, section 5; how to add one:
 * docs/overhaul/wasteland/HOW-TO-ADD.md). A class {@code com.sololeveling.AshLord<Name>} extends this one and holds the
 * creature, an {@link AshLord}, and its shapes; {@code com.sololeveling.client.AshLord<Name>Art} says how they move; its
 * words are in {@code assets/ash<name>}. All are found by the name in {@link #ROWS}. A Lord without a class is not in the game.
 *
 * <p>It is a {@link FloorPlan} only for its shapes, words and creatures: it has no room and no floor's fight.
 */
public abstract class AshPlan extends FloorPlan {
   /** Name, the three letters of its shapes and creatures, level, health and attack for one hunter, how many phases. */
   public record Row(String name, String code, int level, double health, double attack, int phases) {
   }

   /** The numbers of section 5. The Citadel's weakest boss has 42,000 and 270. */
   static final Row[] ROWS = {
      new Row("Crake", "acr", 86, 26000.0, 190.0, 2),
      new Row("Vael", "ava", 87, 27000.0, 195.0, 2),
      new Row("Morrow", "amo", 88, 28000.0, 200.0, 2),
      new Row("Cairn", "aca", 90, 32000.0, 205.0, 2),
      new Row("Ignace", "aig", 91, 30000.0, 215.0, 2),
      new Row("Veda", "ave", 93, 31000.0, 220.0, 2),
      new Row("Cortege", "aco", 96, 38000.0, 245.0, 3)};
   /** For tests only, with -Dsololeveling.samplefloor=true: never in a real game. */
   static final Row SAMPLE = new Row("Sample", "asa", 86, 26000.0, 190.0, 2);
   /** Its place in the numbering of plans: after the floors and the gates. */
   static final int NUMBERS = 300;
   private static final List<AshPlan> PLANS = new ArrayList<>();

   static {
      for (Row row : ROWS) {
         find(row);
      }
      if (Boolean.getBoolean("sololeveling.samplefloor")) {
         find(SAMPLE);
      }
   }

   private static void find(Row row) {
      try {
         PLANS.add((AshPlan)Class.forName("com.sololeveling.AshLord" + row.name).getDeclaredConstructor().newInstance());
      } catch (ClassNotFoundException none) {
         // not built yet: not in the game
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("The Lord " + row.name + " cannot be made", e);
      }
   }

   public final Row row;

   protected AshPlan(String name) {
      super(NUMBERS + index(name));
      this.row = name.equals(SAMPLE.name) ? SAMPLE : ROWS[index(name)];
   }

   private static int index(String name) {
      for (int i = 0; i < ROWS.length; i++) {
         if (ROWS[i].name.equals(name)) {
            return i;
         }
      }
      if (name.equals(SAMPLE.name)) {
         return ROWS.length + 50;
      }
      throw new IllegalArgumentException("No Lord is called " + name);
   }

   /** All that are built. */
   public static List<AshPlan> lords() {
      return List.copyOf(PLANS);
   }

   /** The plan of these three letters, or null. */
   static AshPlan of(String code) {
      for (AshPlan plan : PLANS) {
         if (plan.row.code.equals(code)) {
            return plan;
         }
      }
      return null;
   }

   @Override
   public final String code() {
      return this.row.code;
   }

   @Override
   public final String words() {
      return "ash" + this.row.name.toLowerCase(Locale.ROOT);
   }

   /** What a hunter takes home from their first win: an ordinary item, see {@link #keepsake(Item)}. */
   protected abstract ItemStack keepsake();

   /** This item with the Lord's own name for it and a line of text: {@code ash<name>.keepsake} and {@code ash<name>.keepsake.line}. */
   protected final ItemStack keepsake(Item item) {
      ItemStack stack = new ItemStack(item);
      stack.set(DataComponents.ITEM_NAME, Component.translatable(this.words() + ".keepsake"));
      stack.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable(this.words() + ".keepsake.line"))));
      return stack;
   }

   // ---------------------------------------------------------------- what only a floor has

   @Override
   public final BoundingBox room() {
      return new BoundingBox(0, 0, 0, 0, 0, 0);
   }

   @Override
   public final BlockPos entry() {
      return BlockPos.ZERO;
   }

   @Override
   public final BlockPos heart() {
      return BlockPos.ZERO;
   }

   @Override
   protected final void build(FloorCanvas canvas) {
   }

   @Override
   public final int enemies() {
      return 1;
   }

   @Override
   protected final void begin(FloorStage stage) {
   }
}
