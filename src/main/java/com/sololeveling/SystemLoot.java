package com.sololeveling;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * System loot in structure chests (owner, 2026-12-20, polish: pack-wide fit). Every chest from any structure, vanilla or
 * modded, Lootr's included, may hold System loot; the chance rises with the land's level, from 1 in 5 at the coast to
 * 1 in 2 at the Spire. A chest that has it always gets a Reward Box, often a Mana Vial (stronger deeper in), now and
 * then a Skill Rune, and near the Spire, very rarely, a Skill Scroll.
 */
public class SystemLoot extends LootModifier {
   public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
      DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, SoloLeveling.MODID);
   public static final MapCodec<SystemLoot> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, SystemLoot::new));
   static {
      SERIALIZERS.register("system_loot", () -> CODEC);
   }

   /** Land level at which the chance and the vials reach their top. */
   static final int SPIRE_LEVEL = 85;
   static final int SCROLL_LEVEL = 60;
   /** Folders of loot tables that are never chests, even when "chest" is in the name. */
   private static final List<String> NOT_CHESTS = List.of("entities/", "blocks/", "gameplay/", "archaeology/", "equipment/", "shearing/", "pots/", "spawners/");

   public SystemLoot(LootItemCondition[] conditions) {
      super(conditions);
   }

   static void init(IEventBus modBus) {
      SERIALIZERS.register(modBus);
   }

   /** Whether a loot table is a chest's: any namespace, "chest" in its path, outside the folders that never are. */
   public static boolean isChest(ResourceLocation table) {
      if (table == null) {
         return false;
      }
      String path = table.getPath();
      return path.contains("chest") && NOT_CHESTS.stream().noneMatch(path::startsWith);
   }

   /** The chance that a chest on land of this level holds System loot. */
   public static float chance(int landLevel) {
      return 0.20F + 0.30F * depth(landLevel);
   }

   /** 0 at the coast, 1 at the Spire. */
   static float depth(int landLevel) {
      return Mth.clamp((landLevel - 1) / (float)(SPIRE_LEVEL - 1), 0.0F, 1.0F);
   }

   /** What a chest holds when it holds System loot. {@code player} picks a scroll they don't know yet; it may be null. */
   public static List<ItemStack> roll(RandomSource random, int landLevel, Player player) {
      List<ItemStack> loot = new ArrayList<>();
      loot.add(new ItemStack(ModItems.REWARD_BOX.get()));
      if (random.nextFloat() < 0.5F) {
         loot.add(new ItemStack(vial(random, landLevel)));
      }
      if (random.nextFloat() < 0.04F + 0.08F * depth(landLevel)) {
         loot.add(new ItemStack(ModItems.SKILL_RUNE.get()));
      }
      ItemStack graded = GearGrades.chestFind(random, landLevel);
      if (!graded.isEmpty()) {
         loot.add(graded);
      }
      if (landLevel >= SCROLL_LEVEL && random.nextFloat() < 0.03F) {
         Skills.Skill skill = scroll(random, player);
         if (skill != null) {
            loot.add(ModItems.SkillScroll.of(skill));
         }
      }
      return loot;
   }

   /** Minor near the coast; greater from level 30; supreme, half the time, from level 60. */
   static Item vial(RandomSource random, int landLevel) {
      if (landLevel >= SCROLL_LEVEL) {
         return (random.nextBoolean() ? ModItems.MANA_VIAL_SUPREME : ModItems.MANA_VIAL_GREATER).get();
      }
      if (landLevel >= 30) {
         return (random.nextFloat() < 0.75F ? ModItems.MANA_VIAL_GREATER : ModItems.MANA_VIAL_MINOR).get();
      }
      return ModItems.MANA_VIAL_MINOR.get();
   }

   /** Any boss skill, one the player doesn't know yet if there is one. */
   static Skills.Skill scroll(RandomSource random, Player player) {
      List<Skills.Skill> pool = Stream.concat(MoreSkills.scrollPool(true, false).stream(), MoreSkills.scrollPool(false, true).stream()).toList();
      if (pool.isEmpty()) {
         return null;
      }
      List<Skills.Skill> unknown = player == null ? pool : pool.stream().filter(s -> !Skills.learned(Sys.data(player), s)).toList();
      List<Skills.Skill> from = unknown.isEmpty() ? pool : unknown;
      return from.get(random.nextInt(from.size()));
   }

   @Override
   protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generated, LootContext context) {
      if (!isChest(context.getQueriedLootTableId())) {
         return generated;
      }
      String citadel = CitadelSpoils.kind(context.getQueriedLootTableId());
      if (citadel != null) {
         generated.addAll(CitadelSpoils.roll(context.getLevel(), context.getRandom(), citadel,
            context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Player player ? player : null));
         return generated;
      }
      Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
      if (origin == null) {
         return generated;
      }
      int land = Ores.landLevel(context.getLevel(), BlockPos.containing(origin));
      RandomSource random = context.getRandom();
      if (random.nextFloat() >= chance(land)) {
         return generated;
      }
      Entity opener = context.getParamOrNull(LootContextParams.THIS_ENTITY);
      generated.addAll(roll(random, land, opener instanceof Player player ? player : null));
      return generated;
   }

   @Override
   public MapCodec<? extends IGlobalLootModifier> codec() {
      return CODEC;
   }
}
