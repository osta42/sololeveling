package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.slf4j.Logger;

/**
 * Whether the old class gear is really gone ({@link OldGear}), against the real mods: run oldGearServer, or -Dsololeveling.oldgear=true
 * on any server. The world is looked at with the switch off, on, and off again. Off, the old pieces must turn up (so the check can
 * see them) and the second time must be the same as the first; on, none may be craftable, in loot, for sale or in the item list.
 */
final class OldGearCheck {
   private static final Logger LOG = LogUtils.getLogger();
   private static final int ROLLS = 40, VILLAGERS = 30;
   private int passed;
   private int failed;

   /** What one look at the world found. */
   private record Look(Set<ResourceLocation> recipes, Set<ResourceLocation> crafted, Set<ResourceLocation> looted, Set<ResourceLocation> sold, Set<ResourceLocation> shown, int tables, int broken) {
   }

   private void check(String name, boolean ok) {
      if (ok) {
         this.passed++;
      } else {
         this.failed++;
      }
      LOG.info("[old gear] {}: {}", ok ? "PASS" : "FAIL", name);
   }

   static void start(MinecraftServer server, Runnable done) {
      OldGearCheck check = new OldGearCheck();
      OldGear.forced = false;
      check.list();
      check.look(server, "off, first start");
      // the class mods leave their loot lists unfinished in the very first start of an install (their log says "needs a game restart"), so that one is compared
      reload(server, () -> check.compared(server, check.look(server, "off"), done));
   }

   private void compared(MinecraftServer server, Look off, Runnable done) {
      OldGearCheck check = this;
      OldGear.forced = true;
      reload(server, () -> {
         Look on = check.look(server, "on");
         check.compare(off, on);
         check.conversions(server.overworld());
         check.oldVillager(server.overworld());
         OldGear.books();
         check.check("the binding table makes no new books", Boolean.FALSE.equals(booksMade()));
         OldGear.forced = false;
         OldGear.books();
         check.check("the binding table makes books again with the switch off", Boolean.TRUE.equals(booksMade()));
         reload(server, () -> {
            Look again = check.look(server, "off again");
            check.check("off again: the very same recipes", again.recipes.equals(off.recipes));
            check.check("off again: old pieces crafted as before", again.crafted.equals(off.crafted));
            check.check("off again: the same item list", again.shown.equals(off.shown));
            check.check("off again: the same old pieces in loot (" + off.looted.size() + ", then " + again.looted.size() + ")", again.looted.equals(off.looted));
            LOG.info("[old gear] RESULT {}: {} passed, {} failed", check.failed == 0 ? "PASSED" : "FAILED", check.passed, check.failed);
            done.run();
         });
      });
   }

   private static void reload(MinecraftServer server, Runnable then) {
      server.reloadResources(server.getPackRepository().getSelectedIds()).whenCompleteAsync((ok, error) -> {
         if (error != null) {
            LOG.error("[old gear] RESULT FAILED: the reload broke", error);
         }
         then.run();
      }, server);
   }

   private static Object booksMade() {
      try {
         Object config = Class.forName("net.spell_engine.SpellEngineMod").getField("config").get(null);
         return config.getClass().getField("spell_book_creation_enabled").get(config);
      } catch (ReflectiveOperationException e) {
         return null;
      }
   }

   /** Every item of those mods is on one of the two lists, and every rune named there exists. */
   private void list() {
      List<ResourceLocation> forgotten = BuiltInRegistries.ITEM.keySet().stream()
         .filter(id -> OldGear.MODS.contains(id.getNamespace()) && !OldGear.PIECES.containsKey(id) && !OldGear.KEPT.contains(id)).toList();
      this.check("every item of the old mods is listed as retired or kept; not listed: " + forgotten, forgotten.isEmpty());
      List<ResourceLocation> missing = OldGear.PIECES.keySet().stream().filter(id -> !BuiltInRegistries.ITEM.containsKey(id)).toList();
      LOG.info("[old gear] {} retired, {} of them not in this game (made only beside other mods): {}", OldGear.PIECES.size(), missing.size(), missing);
      Set<ResourceLocation> runes = new TreeSet<>();
      OldGear.PIECES.values().forEach(p -> runes.addAll(p.runes()));
      List<ResourceLocation> none = runes.stream().filter(id -> !BuiltInRegistries.ITEM.containsKey(id)).toList();
      this.check(runes.size() + " kinds of rune come out of old pieces; missing: " + none, none.isEmpty());
      this.check("a retired piece is off without the switch", !OldGear.on());
   }

   private Look look(MinecraftServer server, String when) {
      ServerLevel level = server.overworld();
      Set<ResourceLocation> recipes = new TreeSet<>(), crafted = new TreeSet<>(), looted = new TreeSet<>(), sold = new TreeSet<>(), shown = new TreeSet<>();
      for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
         recipes.add(holder.id());
         note(holder.value().getResultItem(server.registryAccess()), crafted);
      }
      int[] tables = new int[2];
      Set<ResourceLocation> bad = new TreeSet<>();
      server.reloadableRegistries().get().registryOrThrow(Registries.LOOT_TABLE).entrySet().forEach(entry -> {
         ResourceLocation id = entry.getKey().location();
         if (id.getPath().startsWith("blocks/")) {
            return; // a broken block gives back what stood there
         }
         tables[0]++;
         try {
            LootParams params = params(level, entry.getValue().getParamSet());
            for (int i = 0; i < ROLLS; i++) {
               entry.getValue().getRandomItems(params, i * 7919L + 1).forEach(stack -> note(stack, looted));
            }
         } catch (RuntimeException e) {
            tables[1]++;
            bad.add(id);
         }
      });
      BlockPos at = level.getSharedSpawnPos();
      for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
         for (int rank = 1; rank <= 5; rank++) {
            for (int i = 0; i < VILLAGERS; i++) {
               Villager villager = EntityType.VILLAGER.create(level);
               villager.moveTo(at, 0, 0);
               villager.setVillagerData(villager.getVillagerData().setProfession(profession).setLevel(rank));
               offers(villager, sold);
            }
         }
      }
      for (int i = 0; i < VILLAGERS; i++) {
         AbstractVillager trader = EntityType.WANDERING_TRADER.create(level);
         trader.moveTo(at, 0, 0);
         offers(trader, sold);
      }
      // the other operator setting first, so that the lists are built anew each time
      CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), true, server.registryAccess());
      CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), false, server.registryAccess());
      for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
         tab.getDisplayItems().forEach(stack -> note(stack, shown));
         tab.getSearchTabDisplayItems().forEach(stack -> note(stack, shown));
      }
      LOG.info("[old gear] {}: {} recipes, {} loot tables rolled {} times ({} could not be rolled: {}); old pieces crafted {}, looted {}, sold {}, listed {}",
         when, recipes.size(), tables[0], ROLLS, tables[1], bad, crafted.size(), looted.size(), sold.size(), shown.size());
      return new Look(recipes, crafted, looted, sold, shown, tables[0], tables[1]);
   }

   private static void offers(AbstractVillager villager, Set<ResourceLocation> sold) {
      for (MerchantOffer offer : villager.getOffers()) {
         note(offer.getResult(), sold);
      }
   }

   private static void note(ItemStack stack, Set<ResourceLocation> found) {
      if (OldGear.retired(stack)) {
         found.add(BuiltInRegistries.ITEM.getKey(stack.getItem()));
      }
   }

   private static LootParams params(ServerLevel level, LootContextParamSet set) {
      var zombie = EntityType.ZOMBIE.create(level);
      BlockPos at = level.getSharedSpawnPos();
      zombie.moveTo(at, 0, 0);
      var hunter = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
      Map<LootContextParam<?>, Object> all = new java.util.IdentityHashMap<>();
      all.put(LootContextParams.THIS_ENTITY, zombie);
      all.put(LootContextParams.LAST_DAMAGE_PLAYER, hunter);
      all.put(LootContextParams.ATTACKING_ENTITY, hunter);
      all.put(LootContextParams.DIRECT_ATTACKING_ENTITY, hunter);
      all.put(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(hunter));
      all.put(LootContextParams.ORIGIN, at.getCenter());
      all.put(LootContextParams.BLOCK_STATE, Blocks.STONE.defaultBlockState());
      all.put(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD));
      all.put(LootContextParams.EXPLOSION_RADIUS, 1.0F);
      all.put(LootContextParams.ENCHANTMENT_LEVEL, 1);
      all.put(LootContextParams.ENCHANTMENT_ACTIVE, true);
      LootParams.Builder builder = new LootParams.Builder(level);
      all.forEach((param, value) -> {
         if (set.isAllowed(param)) {
            put(builder, param, value);
         }
      });
      return builder.create(set);
   }

   @SuppressWarnings("unchecked")
   private static <T> void put(LootParams.Builder builder, LootContextParam<T> param, Object value) {
      builder.withParameter(param, (T)value);
   }

   private void compare(Look off, Look on) {
      this.check("off: old pieces can be crafted (" + off.crafted.size() + ")", off.crafted.size() > 150);
      this.check("off: old pieces are in loot (" + off.looted.size() + ")", off.looted.size() > 100);
      this.check("off: old pieces are for sale (" + off.sold.size() + ")", !off.sold.isEmpty());
      this.check("off: old pieces are in the item list (" + off.shown.size() + ")", !off.shown.isEmpty());
      this.check("on: none can be crafted " + on.crafted, on.crafted.isEmpty());
      this.check("on: none in loot " + on.looted, on.looted.isEmpty());
      this.check("on: none for sale " + on.sold, on.sold.isEmpty());
      this.check("on: none in the item list " + on.shown, on.shown.isEmpty());
      this.check("every loot table could be rolled", off.broken == 0 && on.broken == 0);
      Set<ResourceLocation> gone = new HashSet<>(off.recipes);
      gone.removeAll(on.recipes);
      this.check("on: only recipes of the old mods are gone (" + gone.size() + ")", !gone.isEmpty() && gone.stream().allMatch(id -> OldGear.MODS.contains(id.getNamespace())));
   }

   /** Each way really works in a crafting grid, gives its rune, and leaves the enchantments. */
   private void conversions(ServerLevel level) {
      var sharp = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.UNBREAKING);
      Map<String, String> wrong = new TreeMap<>();
      int ways = 0;
      for (var e : OldGear.PIECES.entrySet()) {
         if (!BuiltInRegistries.ITEM.containsKey(e.getKey())) {
            continue;
         }
         List<ResourceLocation[]> all = new ArrayList<>();
         if (e.getValue().alone() != null) {
            all.add(new ResourceLocation[] {null, e.getValue().alone()});
         }
         e.getValue().with().forEach((beside, rune) -> all.add(new ResourceLocation[] {beside, rune}));
         for (ResourceLocation[] way : all) {
            ways++;
            ItemStack piece = new ItemStack(BuiltInRegistries.ITEM.get(e.getKey()));
            boolean gear = piece.getMaxStackSize() == 1;
            if (gear) {
               piece.enchant(sharp, 7);
               if (piece.isDamageableItem()) {
                  piece.setDamageValue(5);
               }
            }
            CraftingInput grid = way[0] == null ? CraftingInput.of(1, 1, List.of(piece)) : CraftingInput.of(2, 1, List.of(piece, new ItemStack(BuiltInRegistries.ITEM.get(way[0]), 3)));
            var found = level.getRecipeManager().getRecipesFor(RecipeType.CRAFTING, grid, level);
            if (found.size() != 1 || !BuiltInRegistries.ITEM.getKey(found.get(0).value().assemble(grid, level.registryAccess()).getItem()).equals(way[1])) {
               wrong.put(e.getKey() + "+" + way[0], found.stream().map(RecipeHolder::id).toList().toString());
               continue;
            }
            ItemStack left = found.get(0).value().getRemainingItems(grid).get(0);
            if (gear && (!left.is(Items.ENCHANTED_BOOK) || left.getOrDefault(DataComponents.STORED_ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).getLevel(sharp) != 7)) {
               wrong.put(e.getKey() + "+" + way[0], "enchantments not returned");
            }
         }
      }
      this.check(ways + " ways to turn a piece into a rune; wrong: " + wrong, ways > 200 && wrong.isEmpty());

      ItemStack bow = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("archers:royal_longbow")));
      bow.enchant(sharp, 7);
      bow.applyComponents(net.minecraft.core.component.DataComponentPatch.builder().set(hook(), true).build());
      CraftingInput grid = CraftingInput.of(1, 1, List.of(bow));
      var found = level.getRecipeManager().getRecipesFor(RecipeType.CRAFTING, grid, level);
      boolean off = found.size() == 1 && OldGear.isHook(found.get(0).value().assemble(grid, level.registryAccess()));
      ItemStack left = off ? found.get(0).value().getRemainingItems(grid).get(0) : ItemStack.EMPTY;
      this.check("a bow with an Auto-Fire Hook gives the hook back first and stays whole", off && left.is(bow.getItem()) && !OldGear.hooked(left) && left.getEnchantmentLevel(sharp) == 7);
      this.check("the piece itself says what becomes of it", OldGear.tooltip(bow).size() == 4 && OldGear.tooltip(new ItemStack(Items.BOW)).isEmpty());
   }

   @SuppressWarnings("unchecked")
   private static net.minecraft.core.component.DataComponentType<Boolean> hook() {
      return (net.minecraft.core.component.DataComponentType<Boolean>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse("archers:afh"));
   }

   /** A villager who made its offers before the switch: they change when a hunter talks to it, one for one. */
   private void oldVillager(ServerLevel level) {
      VillagerProfession arms = BuiltInRegistries.VILLAGER_PROFESSION.get(ResourceLocation.parse("rogues:arms_merchant"));
      int seen = 0, bad = 0;
      for (int i = 0; i < 20; i++) {
         Villager villager = EntityType.VILLAGER.create(level);
         villager.moveTo(level.getSharedSpawnPos(), 0, 0);
         villager.setVillagerData(villager.getVillagerData().setProfession(arms).setLevel(3));
         OldGear.forced = false;
         Set<ResourceLocation> before = new TreeSet<>(), after = new TreeSet<>();
         offers(villager, before);
         int size = villager.getOffers().size();
         OldGear.forced = true;
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract(
            net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level), net.minecraft.world.InteractionHand.MAIN_HAND, villager));
         offers(villager, after);
         seen += before.size();
         bad += after.size() + Math.abs(size - villager.getOffers().size());
      }
      this.check("a villager from before the switch sells something else when talked to (" + seen + " old offers)", seen > 0 && bad == 0);
   }
}
