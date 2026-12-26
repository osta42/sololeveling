package com.sololeveling;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

/**
 * The old class gear (staffs, robes, books and weapons of Wizards, Paladins, Archers, Rogues and Armory) out of circulation
 * (owner, 2026-12-26; docs/MAGIC.md, "Old gear"). One switch, {@code retire} in config/solo_leveling-old-gear.toml, off until the
 * runes and staff spells are in. With it on, no recipe, loot table or villager gives a piece from {@code old_gear.json}; pieces
 * somebody has are never touched, work as before, and can be crafted into the matching rune when their owner wants to. With it
 * off nothing here does anything. It works on what comes out in the end, so those mods' own configs cannot bring a piece back.
 */
public final class OldGear {
   private static final Logger LOG = LogUtils.getLogger();
   public static final ModConfigSpec SPEC;
   private static final ModConfigSpec.BooleanValue RETIRE;

   static {
      ModConfigSpec.Builder b = new ModConfigSpec.Builder();
      RETIRE = b.comment("Takes the old class gear (Wizards, Paladins, Archers, Rogues, Armory, spell books) out of crafting, loot and trades,",
         "and lets hunters craft an old piece into the matching rune. Nothing anybody owns is removed.",
         "Leave it off until the runes and the staff spells are installed. Restart after changing it.").gameRestart().define("retire", false);
      SPEC = b.build();
   }

   /** What stands in for a retired piece in a chest: this often its rune, this often a rune slate, otherwise the group's {@link #LOOT}. */
   static final float LOOT_RUNE = 0.25F, LOOT_SLATE = 0.25F;
   /** A villager who sold a piece of tier 2 or 3 sells its tier 1 rune for this many emeralds. */
   static final int RUNE_PRICE = 24;

   record Goods(String item, int min, int max) {
   }

   record Ware(String item, int count, int emeralds) {
   }

   static final Map<String, List<Goods>> LOOT = Map.of(
      "wizard", List.of(new Goods("runes:arcane_stone", 4, 12), new Goods("runes:fire_stone", 4, 12), new Goods("runes:frost_stone", 4, 12), new Goods("runes:lightning_stone", 4, 12)),
      "holy", List.of(new Goods("runes:healing_stone", 4, 12)),
      "archer", List.of(new Goods("minecraft:arrow", 8, 24), new Goods("minecraft:spectral_arrow", 4, 12)),
      "rogue", List.of(new Goods("minecraft:emerald", 2, 5), new Goods("minecraft:ender_pearl", 1, 3)),
      "warrior", List.of(new Goods("minecraft:emerald", 2, 5), new Goods("minecraft:iron_ingot", 3, 8)));
   /** What the four class villagers sell instead, first come first served; no villager gets the same thing twice while there is something left. */
   static final Map<String, List<Ware>> WARES = Map.of(
      "wizard", List.of(new Ware("runes:lightning_stone", 8, 2), new Ware("sgexpansion:rune_slate", 1, 8), new Ware("minecraft:experience_bottle", 4, 12),
         new Ware("minecraft:amethyst_shard", 8, 4), new Ware("runes:soul_stone", 4, 4), new Ware("minecraft:ender_pearl", 2, 10), new Ware("minecraft:glowstone", 4, 4),
         new Ware("minecraft:blaze_powder", 4, 8), new Ware("minecraft:book", 3, 4)),
      "holy", List.of(new Ware("sgexpansion:rune_slate", 1, 8), new Ware("runes:healing_stone", 16, 4), new Ware("minecraft:golden_apple", 1, 12),
         new Ware("minecraft:candle", 8, 3), new Ware("minecraft:experience_bottle", 4, 12), new Ware("minecraft:golden_carrot", 6, 6), new Ware("minecraft:milk_bucket", 1, 3),
         new Ware("minecraft:honey_bottle", 4, 4), new Ware("minecraft:bell", 1, 36)),
      "archer", List.of(new Ware("sgexpansion:rune_slate", 1, 8), new Ware("minecraft:spectral_arrow", 12, 4), new Ware("minecraft:feather", 12, 3),
         new Ware("minecraft:target", 1, 3), new Ware("minecraft:lead", 2, 6), new Ware("minecraft:string", 12, 3), new Ware("minecraft:name_tag", 1, 20),
         new Ware("minecraft:experience_bottle", 4, 12)),
      "rogue", List.of(new Ware("sgexpansion:rune_slate", 1, 8), new Ware("minecraft:ender_pearl", 2, 10), new Ware("minecraft:cooked_beef", 8, 4),
         new Ware("minecraft:chain", 4, 3), new Ware("minecraft:experience_bottle", 4, 12), new Ware("minecraft:tnt", 2, 8), new Ware("minecraft:saddle", 1, 8),
         new Ware("minecraft:golden_apple", 1, 12), new Ware("minecraft:lantern", 4, 3), new Ware("minecraft:obsidian", 4, 8)),
      "warrior", List.of(new Ware("sgexpansion:rune_slate", 1, 8), new Ware("minecraft:cooked_beef", 8, 4), new Ware("minecraft:iron_block", 1, 10),
         new Ware("minecraft:golden_apple", 1, 12), new Ware("minecraft:chain", 4, 3), new Ware("minecraft:tnt", 2, 8), new Ware("minecraft:experience_bottle", 4, 12),
         new Ware("minecraft:saddle", 1, 8), new Ware("minecraft:anvil", 1, 24), new Ware("minecraft:obsidian", 4, 8)));

   /**
    * One retired item. {@code alone}: what it becomes alone in a crafting grid; {@code with}: what it becomes beside another item
    * (pieces that fit several runes); both empty for books and workbenches, which are only taken out of circulation.
    */
   record Piece(String group, int tier, ResourceLocation alone, int count, Map<ResourceLocation, ResourceLocation> with) {
      List<ResourceLocation> runes() {
         return this.with.isEmpty() ? this.alone == null || this.count != 1 ? List.of() : List.of(this.alone) : List.copyOf(this.with.values());
      }
   }

   static final Map<ResourceLocation, Piece> PIECES = new LinkedHashMap<>();
   /** Items of those mods that stay, for the check that nothing was forgotten. */
   static final Set<ResourceLocation> KEPT = new TreeSet<>();
   /** The mods the list covers completely. */
   static final Set<String> MODS = Set.of("wizards", "paladins", "archers", "rogues", "armory_rpgs", "spell_engine");
   private static final ResourceLocation FIRST_RUNE = rune("arcane_beam", 1);
   private static final ResourceLocation AUTO_FIRE = ResourceLocation.fromNamespaceAndPath("archers", "afh"), HOOK = ResourceLocation.fromNamespaceAndPath("archers", "auto_fire_hook"),
      JOB_RUNE = ResourceLocation.fromNamespaceAndPath("sgexpansion", "job_rune"),
      KNOWN_SPELLS = ResourceLocation.fromNamespaceAndPath("sgexpansion", "known_spells");

   public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, SoloLeveling.MODID);
   static final java.util.function.Supplier<RecipeSerializer<OldGearRecipe>> RECIPE = SERIALIZERS.register("old_gear", OldGearRecipe.Serializer::new);

   /** For the self-tests: the switch without the file, and without the runes having to exist. */
   static Boolean forced;

   private OldGear() {
   }

   static void init(IEventBus modBus) {
      load();
      SERIALIZERS.register(modBus);
      modBus.addListener(EventPriority.LOWEST, OldGear::creativeTab);
   }

   static ResourceLocation rune(String version, int tier) {
      return ResourceLocation.fromNamespaceAndPath("sgexpansion", version + "_rune_" + tier);
   }

   /** The list is read from the jar, not as a data pack: the client needs it for tooltips and the item list. */
   private static void load() {
      try (var in = OldGear.class.getResourceAsStream("/data/solo_leveling/old_gear.json")) {
         JsonObject json = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
         for (JsonElement kept : json.getAsJsonArray("kept")) {
            KEPT.add(ResourceLocation.parse(kept.getAsString()));
         }
         for (Map.Entry<String, JsonElement> e : json.getAsJsonObject("items").entrySet()) {
            JsonObject o = e.getValue().getAsJsonObject();
            int tier = o.get("tier").getAsInt();
            Map<ResourceLocation, ResourceLocation> with = new LinkedHashMap<>();
            if (o.has("with")) {
               o.getAsJsonObject("with").entrySet().forEach(w -> with.put(ResourceLocation.parse(w.getKey()), rune(w.getValue().getAsString(), tier)));
            }
            ResourceLocation alone = o.has("rune") ? rune(o.get("rune").getAsString(), tier) : o.has("gives") ? ResourceLocation.parse(o.get("gives").getAsString()) : null;
            PIECES.put(ResourceLocation.parse(e.getKey()), new Piece(o.get("group").getAsString(), tier, alone, o.has("count") ? o.get("count").getAsInt() : 1, with));
         }
      } catch (java.io.IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
   }

   static boolean runesExist() {
      return BuiltInRegistries.ITEM.containsKey(FIRST_RUNE);
   }

   /** Whether the old gear is retired. Never before the runes exist, whatever the file says. */
   public static boolean on() {
      return forced != null ? forced : SPEC.isLoaded() && RETIRE.get() && runesExist();
   }

   static Piece piece(ItemStack stack) {
      return stack.isEmpty() ? null : PIECES.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
   }

   public static boolean retired(ItemStack stack) {
      return piece(stack) != null;
   }

   private static ItemStack stack(ResourceLocation id, int count) {
      return id != null && BuiltInRegistries.ITEM.containsKey(id) ? new ItemStack(BuiltInRegistries.ITEM.get(id), count) : ItemStack.EMPTY;
   }

   // ---------------------------------------------------------------- crafting

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      RecipeManager recipes = event.getServerResources().getRecipeManager();
      event.addListener((ResourceManagerReloadListener)resources -> recipes(recipes, event));
   }

   private static void recipes(RecipeManager manager, AddReloadListenerEvent event) {
      if (!on()) {
         return;
      }
      List<RecipeHolder<?>> left = new ArrayList<>();
      int before = 0;
      for (RecipeHolder<?> holder : manager.getRecipes()) {
         before++;
         if (!gives(holder, event)) {
            left.add(holder);
         }
      }
      int gone = before - left.size();
      List<RecipeHolder<?>> conversions = conversions();
      left.addAll(conversions);
      manager.replaceRecipes(left);
      LOG.info("Old gear is retired: {} recipes out, {} ways to turn a piece into a rune in", gone, conversions.size());
   }

   /** Only recipes of the game's own kinds are asked, and any recipe of those mods: another mod's own kind may not be ready to answer yet. */
   private static boolean gives(RecipeHolder<?> holder, AddReloadListenerEvent event) {
      Recipe<?> recipe = holder.value();
      return (recipe.getClass().getName().startsWith("net.minecraft.") || MODS.contains(holder.id().getNamespace())) && retired(recipe.getResultItem(event.getRegistryAccess()));
   }

   static List<RecipeHolder<?>> conversions() {
      List<RecipeHolder<?>> list = new ArrayList<>();
      PIECES.forEach((id, piece) -> {
         if (!BuiltInRegistries.ITEM.containsKey(id)) {
            return;
         }
         conversion(list, id, null, piece.alone, piece.count);
         piece.with.forEach((beside, rune) -> conversion(list, id, beside, rune, 1));
      });
      ItemStack hook = stack(HOOK, 1);
      Ingredient bows = Ingredient.of(PIECES.keySet().stream().filter(id -> id.getPath().endsWith("bow")).map(id -> stack(id, 1)).filter(s -> !s.isEmpty()));
      if (!hook.isEmpty() && !bows.isEmpty()) {
         list.add(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "old_gear/hook_off"),
            new OldGearRecipe("old_gear", CraftingBookCategory.MISC, hook, NonNullList.of(Ingredient.EMPTY, bows))));
      }
      return list;
   }

   private static void conversion(List<RecipeHolder<?>> list, ResourceLocation from, ResourceLocation beside, ResourceLocation to, int count) {
      ItemStack result = stack(to, count);
      if (result.isEmpty() || beside != null && !BuiltInRegistries.ITEM.containsKey(beside)) {
         return;
      }
      NonNullList<Ingredient> in = NonNullList.create();
      in.add(Ingredient.of(BuiltInRegistries.ITEM.get(from)));
      if (beside != null) {
         in.add(Ingredient.of(BuiltInRegistries.ITEM.get(beside)));
      }
      list.add(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID,
         "old_gear/" + from.getNamespace() + "/" + from.getPath() + (beside == null ? "" : "/" + beside.getPath())), new OldGearRecipe("old_gear", CraftingBookCategory.MISC, result, in)));
   }

   /** What is left in the grid of a piece that was turned into a rune: its enchantments, as a book. */
   static ItemStack remains(ItemStack piece) {
      if (!retired(piece) || !EnchantmentHelper.hasAnyEnchantments(piece)) {
         return ItemStack.EMPTY;
      }
      ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
      book.set(DataComponents.STORED_ENCHANTMENTS, EnchantmentHelper.getEnchantmentsForCrafting(piece));
      return book;
   }

   /** An Auto-Fire Hook on the piece would be lost with it, so such a piece first gives the hook back and only then becomes a rune. */
   static boolean hooked(ItemStack piece) {
      DataComponentType<?> hook = BuiltInRegistries.DATA_COMPONENT_TYPE.get(AUTO_FIRE);
      return hook != null && Boolean.TRUE.equals(piece.get(hook));
   }

   static boolean isHook(ItemStack stack) {
      return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(HOOK);
   }

   static ItemStack unhooked(ItemStack piece) {
      ItemStack bare = piece.copyWithCount(1);
      bare.remove(BuiltInRegistries.DATA_COMPONENT_TYPE.get(AUTO_FIRE));
      return bare;
   }

   // ---------------------------------------------------------------- loot

   /** Called after every mod's own loot changes (CommonHooksMixin). A broken block hands back what stood there, so those stay as they are. */
   public static void loot(ResourceLocation table, ObjectArrayList<ItemStack> loot, RandomSource random) {
      if (!on() || table != null && table.getPath().startsWith("blocks/")) {
         return;
      }
      for (int i = loot.size() - 1; i >= 0; i--) {
         Piece piece = piece(loot.get(i));
         if (piece != null) {
            ItemStack instead = instead(piece, random);
            if (instead.isEmpty()) {
               loot.remove(i);
            } else {
               loot.set(i, instead);
            }
         }
      }
   }

   private static ItemStack instead(Piece piece, RandomSource random) {
      float roll = random.nextFloat();
      ItemStack stack = ItemStack.EMPTY;
      List<ResourceLocation> runes = piece.runes();
      if (roll < LOOT_RUNE && !runes.isEmpty()) {
         stack = stack(runes.get(random.nextInt(runes.size())), 1);
      } else if (roll < LOOT_RUNE + LOOT_SLATE) {
         stack = stack(ResourceLocation.fromNamespaceAndPath("sgexpansion", "rune_slate"), 1);
      }
      if (stack.isEmpty()) {
         List<Goods> goods = LOOT.get(piece.group);
         Goods g = goods.get(random.nextInt(goods.size()));
         stack = stack(ResourceLocation.parse(g.item), Mth.nextInt(random, g.min, g.max));
      }
      return stack;
   }

   // ---------------------------------------------------------------- villagers

   /** New offers, however they were made (AbstractVillagerMixin). One for one, since other mods count them. */
   public static void offers(MerchantOffers offers) {
      if (!on()) {
         return;
      }
      for (int i = 0; i < offers.size(); i++) {
         Piece piece = piece(offers.get(i).getResult());
         if (piece != null) {
            offers.set(i, instead(piece, offers.get(i), offers));
         }
      }
   }

   private static MerchantOffer instead(Piece piece, MerchantOffer old, MerchantOffers all) {
      if (piece.tier >= 2 && !piece.runes().isEmpty()) {
         String path = piece.runes().get(0).getPath();
         ItemStack rune = stack(ResourceLocation.fromNamespaceAndPath("sgexpansion", path.substring(0, path.length() - 1) + "1"), 1);
         if (!rune.isEmpty() && !sold(rune, all)) {
            return new MerchantOffer(new ItemCost(Items.EMERALD, RUNE_PRICE), rune, 3, old.getXp(), old.getPriceMultiplier());
         }
      }
      MerchantOffer last = null;
      for (Ware ware : WARES.get(piece.group)) {
         ItemStack stack = stack(ResourceLocation.parse(ware.item), ware.count);
         if (!stack.isEmpty()) {
            last = new MerchantOffer(new ItemCost(Items.EMERALD, ware.emeralds), stack, 12, old.getXp(), old.getPriceMultiplier());
            if (!sold(stack, all)) {
               return last;
            }
         }
      }
      return last;
   }

   private static boolean sold(ItemStack stack, MerchantOffers all) {
      return all.stream().anyMatch(offer -> offer.getResult().is(stack.getItem()));
   }

   /** Villagers from before the switch keep the offers they once made: those change when somebody next talks to them. */
   @SubscribeEvent
   public static void onTalk(PlayerInteractEvent.EntityInteract event) {
      if (event.getTarget() instanceof AbstractVillager villager && !event.getLevel().isClientSide && on() && villager.isAlive() && !villager.isBaby()) {
         offers(villager.getOffers());
      }
   }

   // ---------------------------------------------------------------- the binding table's books

   private static boolean booksStopped;

   /** A placed Spell Binding Table still binds spells to books somebody has, but makes no new book from a plain one. */
   @SubscribeEvent
   public static void onServer(ServerAboutToStartEvent event) {
      if (SPEC.isLoaded() && RETIRE.get() && !runesExist()) {
         LOG.warn("solo_leveling-old-gear.toml retires the old class gear, but this Silent Gear Expansion has no job runes: it stays as it is");
      }
      books();
   }

   static void books() {
      if (on() == booksStopped) {
         return;
      }
      try {
         Object config = Class.forName("net.spell_engine.SpellEngineMod").getField("config").get(null);
         var field = config.getClass().getField("spell_book_creation_enabled");
         if (!booksStopped) {
            if (field.getBoolean(config)) {
               field.setBoolean(config, false);
               booksStopped = true;
            }
         } else {
            field.setBoolean(config, true);
            booksStopped = false;
         }
      } catch (ClassNotFoundException e) {
         // without Spell Engine there are no books
      } catch (ReflectiveOperationException | LinkageError e) {
         LOG.error("Spell Engine has changed: its binding table still makes spell books", e);
      }
   }

   // ---------------------------------------------------------------- what the player sees

   /** Out of the creative menu, and with it out of the item list of recipe viewers. */
   private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
      if (!on()) {
         return;
      }
      for (ItemStack stack : List.copyOf(event.getParentEntries())) {
         if (retired(stack)) {
            event.remove(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
         }
      }
      for (ItemStack stack : List.copyOf(event.getSearchEntries())) {
         if (retired(stack)) {
            event.remove(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
         }
      }
   }

   @SubscribeEvent
   public static void onTooltip(ItemTooltipEvent event) {
      if (on()) {
         event.getToolTip().addAll(tooltip(event.getItemStack()));
      }
   }

   static List<Component> tooltip(ItemStack stack) {
      Piece piece = piece(stack);
      if (piece == null) {
         return List.of();
      }
      List<Component> lines = new ArrayList<>();
      lines.add(Component.translatable("tooltip.solo_leveling.old_gear").withStyle(ChatFormatting.GRAY));
      int plain = lines.size();
      ItemStack alone = stack(piece.alone, piece.count);
      if (!alone.isEmpty()) {
         lines.add(Component.translatable("tooltip.solo_leveling.old_gear.alone", name(alone)).withStyle(ChatFormatting.GRAY));
      }
      piece.with.forEach((beside, rune) -> {
         ItemStack with = stack(beside, 1), result = stack(rune, 1);
         if (!with.isEmpty() && !result.isEmpty()) {
            lines.add(Component.translatable("tooltip.solo_leveling.old_gear.with", with.getHoverName(), name(result)).withStyle(ChatFormatting.GRAY));
         }
      });
      if (lines.size() > plain && stack.getMaxStackSize() == 1) {
         lines.add(Component.translatable("tooltip.solo_leveling.old_gear.lost").withStyle(ChatFormatting.RED));
         if (hooked(stack)) {
            lines.add(Component.translatable("tooltip.solo_leveling.old_gear.hook").withStyle(ChatFormatting.RED));
         }
      }
      return lines;
   }

   private static Component name(ItemStack stack) {
      Component name = stack.getHoverName().copy().withStyle(stack.getRarity().getStyleModifier());
      return stack.getCount() == 1 ? name : Component.literal(stack.getCount() + " ").append(name);
   }

   /** Whether the hunter has a job rune, loose or in a piece they carry or wear: a page of the quest book. */
   static boolean hasJobRune(ServerPlayer player) {
      DataComponentType<?> rune = BuiltInRegistries.DATA_COMPONENT_TYPE.get(JOB_RUNE);
      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (!stack.isEmpty() && (rune != null && stack.has(rune) || isJobRune(BuiltInRegistries.ITEM.getKey(stack.getItem())))) {
            return true;
         }
      }
      return false;
   }

   /** Whether the hunter knows a staff spell: Silent Gear Expansion keeps the list on the player. The saved number is a second way in, for other scrolls. */
   static boolean hasLearnedSpell(ServerPlayer player) {
      var known = net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES.get(KNOWN_SPELLS);
      return Sys.data(player).num("spell.learned") > 0
         || known != null && player.hasData(known) && player.getData(known) instanceof java.util.Collection<?> spells && !spells.isEmpty();
   }

   static boolean isJobRune(ResourceLocation item) {
      return item.getNamespace().equals("sgexpansion") && item.getPath().matches("(arcane|fire|frost|lightning|holy|archer|rogue|warrior)_[a-z]+_rune_[1-3]");
   }
}
