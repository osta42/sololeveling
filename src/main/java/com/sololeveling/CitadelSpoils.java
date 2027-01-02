package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;

/**
 * The Hollow Crown's Citadel as an endgame dungeon (owner, 2026-12-23: "i want the SG expansion loot and endgame gear,
 * not cheap loot. this whole dungeon is supposed to be extremely difficult to clear so the loot must be strong enough to
 * supply the elevator phase because thats EVEN harder"). The one place whose chests go past the C grade ceiling and
 * hold finished Silent Gear; everywhere else keeps {@link GearGrades#chestCeiling}.
 *
 * <p>The castle's chests are told by their loot table ({@code hollow_crown:citadel/chests/<kind>}), its monsters by the
 * tags the Hollow Crown gives them, so neither mod needs the other. What each kind holds is in docs/GEAR.md.
 * The Spire bosses' own materials (Voidwarden Plate and the like) are never found here.
 */
public final class CitadelSpoils {
   static final String TABLES = "citadel/chests/", ROOM_TAG = "hc_citadel_room_", BOSS_TAG = "hc_citadel_boss_";

   /**
    * What a kind of chest holds. {@code stacks} of graded material, {@code most} in a stack; the odds that a metal is an
    * endgame alloy and that its grade is S or A (else B); pieces of finished gear and the odds of them; the highest
    * Guardbreaker and the odds of its book; Reward Boxes and Supreme Mana Vials; the odds of Skill Runes (2.0 is two),
    * of a Skill Scroll and of an Awakening Catalyst. A share like 0.5 of a box is the odds of one.
    */
   record Tier(int stacks, int most, float endgame, float s, float a, int gear, float gearChance, int breaker, float book, float boxes, float vials, float runes, float scroll, float catalyst) {
   }

   /** The odds of a Job Change Rune in a hoard. */
   static final float CHANGE_RUNE = 0.10F;

   /*
    * Raised on 2026-12-24 (owner: "make the citadel loot stronger and add more chests, some with weaker loot some with
    * stronger loot. exploring it isnt very rewrading"). A stash is the small find of a quiet room, a hoard the big one of
    * a hidden corner; before that a room's chest was one stack, a rare one two, a boss's three.
    */
   static final Tier STASH = new Tier(1, 3, 0.10F, 0.0F, 0.25F, 1, 0.12F, 2, 0.06F, 0.35F, 0.50F, 0.08F, 0.0F, 0.0F);
   static final Tier ROOM = new Tier(2, 3, 0.40F, 0.08F, 0.47F, 1, 0.45F, 3, 0.18F, 0.50F, 0.65F, 0.18F, 0.03F, 0.0F);
   static final Tier RARE = new Tier(3, 3, 0.75F, 0.30F, 0.70F, 1, 0.80F, 4, 0.50F, 1.0F, 2.0F, 0.50F, 0.15F, 0.0F);
   static final Tier HOARD = new Tier(4, 4, 1.0F, 0.60F, 0.40F, 2, 1.0F, 4, 0.75F, 2.0F, 2.0F, 1.0F, 0.35F, 0.15F);
   static final Tier BOSS = new Tier(4, 4, 1.0F, 0.65F, 0.35F, 2, 1.0F, 4, 0.90F, 3.0F, 3.0F, 2.0F, 0.50F, 0.10F);
   static final Tier LAST = new Tier(5, 6, 1.0F, 1.0F, 0.0F, 3, 1.0F, 5, 1.0F, 4.0F, 3.0F, 3.0F, 1.0F, 1.0F);

   /*
    * The descent's floors (owner, 2026-12-24: "yes better floor rewards"): better with every five floors, and both
    * bosses above Maledictus. An Elite's floor (5 and 15) pays like the five below it. The bosses' Skill Runes are not
    * counted here: Floors.runes adds them. The numbers are the builder's, see docs/GEAR.md.
    */
   static final Tier FLOOR_1 = new Tier(3, 3, 0.75F, 0.35F, 0.65F, 1, 0.70F, 4, 0.40F, 1.0F, 1.0F, 0.50F, 0.10F, 0.0F);
   static final Tier FLOOR_6 = new Tier(3, 4, 0.90F, 0.50F, 0.50F, 1, 0.90F, 4, 0.50F, 1.0F, 2.0F, 0.75F, 0.15F, 0.03F);
   static final Tier FLOOR_11 = new Tier(4, 4, 1.0F, 0.65F, 0.35F, 1, 1.0F, 4, 0.65F, 2.0F, 2.0F, 1.0F, 0.25F, 0.08F);
   static final Tier FLOOR_16 = new Tier(4, 5, 1.0F, 0.80F, 0.20F, 2, 1.0F, 5, 0.80F, 2.0F, 3.0F, 1.0F, 0.35F, 0.15F);
   static final Tier SURGEON = new Tier(5, 7, 1.0F, 1.0F, 0.0F, 3, 1.0F, 5, 1.0F, 5.0F, 4.0F, 0.0F, 1.0F, 1.0F);
   static final Tier PATIENT = new Tier(6, 8, 1.0F, 1.0F, 0.0F, 4, 1.0F, 5, 1.0F, 6.0F, 5.0F, 0.0F, 1.0F, 2.0F);

   /** What a floor of the descent pays; on a replay one stack and a quarter of the odds of everything else, no scroll. */
   static Tier floor(int floor, boolean first) {
      Tier t = floor >= Floors.FLOORS ? PATIENT : floor == 10 ? SURGEON : floor >= 15 ? FLOOR_16 : floor > 10 ? FLOOR_11 : floor >= 5 ? FLOOR_6 : FLOOR_1;
      float q = (float)Floors.REPLAY;
      return first ? t : new Tier(1, t.most, t.endgame, t.s, t.a, 1, t.gearChance * q, t.breaker, t.book * q, t.boxes * q, t.vials * q, t.runes * q, 0.0F, t.catalyst * q);
   }

   /** A piece of gear: the recipes for its main part and for the piece, its blueprint, how much material, whether it has a rod. */
   record Piece(String part, String gear, String blueprint, int count, boolean rod) {
   }

   private static Piece piece(String mod, String part, String gear, int count, boolean rod) {
      return new Piece(mod + ":gear/" + part, mod + ":gear/" + gear, mod + ":" + gear + "_blueprint", count, rod);
   }

   static final List<Piece> WEAPONS = List.of(piece("silentgear", "sword_head", "sword", 2, true), piece("silentgear", "katana_head", "katana", 3, true),
      piece("sgexpansion", "greatsword_blade", "greatsword", 4, true), piece("sgexpansion", "battleaxe_head", "battleaxe", 4, true),
      piece("sgexpansion", "glaive_blade", "glaive", 3, true), piece("sgexpansion", "warhammer_head", "warhammer", 5, true),
      piece("sgexpansion", "rapier_blade", "rapier", 2, true), piece("sgexpansion", "scythe_blade", "scythe", 3, true),
      piece("sgexpansion", "twinblade_blades", "twinblades", 4, true));
   static final List<Piece> ARMOUR = List.of(piece("silentgear", "helmet_plates", "helmet", 5, false), piece("silentgear", "chestplate_plates", "chestplate", 8, false),
      piece("silentgear", "legging_plates", "leggings", 7, false), piece("silentgear", "boot_plates", "boots", 4, false));

   private CitadelSpoils() {
   }

   // ---- chests

   /** The kind of Citadel chest a loot table is, or null for any other table. */
   public static String kind(ResourceLocation table) {
      return table != null && table.getNamespace().equals("hollow_crown") && table.getPath().startsWith(TABLES) ? table.getPath().substring(TABLES.length()) : null;
   }

   static Tier tier(String kind) {
      return switch (kind) {
         case "stash" -> STASH;
         case "rare" -> RARE;
         case "hoard" -> HOARD;
         case "boss" -> BOSS;
         case "boss_last", "vault" -> LAST;
         default -> ROOM;
      };
   }

   /** Everything the System adds to a Citadel chest of this kind. Without Silent Gear only the System's own items. */
   public static List<ItemStack> roll(ServerLevel level, RandomSource random, String kind, Player player) {
      return roll(level, random, tier(kind), player);
   }

   static List<ItemStack> roll(ServerLevel level, RandomSource random, Tier tier, Player player) {
      List<ItemStack> loot = new ArrayList<>();
      for (int i = 0; i < tier.stacks; i++) {
         ItemStack material = GearGrades.graded(material(tier, random), grade(tier, random), random);
         if (!material.isEmpty()) {
            material.setCount(Math.min(material.getMaxStackSize(), 2 + random.nextInt(tier.most - 1)));
            loot.add(material);
         }
      }
      if (random.nextFloat() < tier.gearChance) {
         // more than one: a weapon and a piece of armour by turns
         boolean weapon = random.nextBoolean();
         for (int i = 0; i < tier.gear; i++, weapon = !weapon) {
            ItemStack gear = smith(level, weapon ? WEAPONS : ARMOUR, tier.endgame < 0.5F ? Rank.A : Rank.S, grade(tier, random), random);
            if (!gear.isEmpty()) {
               loot.add(gear);
            }
         }
      }
      // Guardbreaker: a book, and half the time also on the weapon found with it
      int breaker = tier.breaker < 4 ? 1 + random.nextInt(tier.breaker) : tier.breaker == 4 && tier.endgame < 1.0F ? 3 + random.nextInt(2) : tier.breaker;
      level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(Mobs.GUARDBREAKER_KEY).ifPresent(enchantment -> {
         loot.stream().filter(stack -> stack.isEnchantable() && enchantment.value().canEnchant(stack) && random.nextBoolean()).forEach(stack -> stack.enchant(enchantment, breaker));
         if (random.nextFloat() < tier.book) {
            loot.add(net.minecraft.world.item.EnchantedBookItem.createForEnchantment(new net.minecraft.world.item.enchantment.EnchantmentInstance(enchantment, breaker)));
         }
      });
      Item catalyst = BuiltInRegistries.ITEM.get(ResourceLocation.parse("sgexpansion:awakening_catalyst"));
      if (catalyst != Items.AIR) {
         add(loot, catalyst, tier.catalyst, random);
      }
      add(loot, ModItems.REWARD_BOX.get(), tier.boxes, random);
      add(loot, ModItems.MANA_VIAL_SUPREME.get(), tier.vials, random);
      add(loot, ModItems.SKILL_RUNE.get(), tier.runes, random);
      // a way out of a job: sure in the last chest, now and then in a hidden hoard
      if (tier == LAST || tier == HOARD && random.nextFloat() < CHANGE_RUNE) {
         loot.add(new ItemStack(ModItems.JOB_CHANGE_RUNE.get()));
      }
      if (random.nextFloat() < tier.scroll) {
         Skills.Skill skill = SystemLoot.scroll(random, player);
         if (skill != null) {
            loot.add(ModItems.SkillScroll.of(skill));
         }
      }
      SpellLoot.add(loot, level, SpellLoot.odds(tier), random);
      return loot;
   }

   /** A whole number of an item, or below one the odds of a single one. */
   private static void add(List<ItemStack> loot, Item item, float share, RandomSource random) {
      if (share >= 1.0F || random.nextFloat() < share) {
         loot.add(new ItemStack(item, Math.max(1, (int)share)));
      }
   }

   /** S here means the expansion's endgame alloys, A the metals just below them (see GearGrades.MATERIALS). */
   static Rank material(Tier tier, RandomSource random) {
      return random.nextFloat() < tier.endgame ? Rank.S : Rank.A;
   }

   /** The grade: S or A by the kind's odds, else B; never lower. */
   static Rank grade(Tier tier, RandomSource random) {
      float roll = random.nextFloat();
      return roll < tier.s ? Rank.S : roll < tier.s + tier.a ? Rank.A : Rank.B;
   }

   // ---- finished gear, made by the pack's own recipes as a hunter would make it

   static ItemStack smith(ServerLevel level, List<Piece> pieces, Rank materialRank, Rank grade, RandomSource random) {
      Piece piece = pieces.get(random.nextInt(pieces.size()));
      ItemStack material = GearGrades.graded(materialRank, grade, random);
      if (material.isEmpty()) {
         return ItemStack.EMPTY;
      }
      ItemStack part = assemble(level, piece.part, item(piece.blueprint), material, piece.count);
      if (part.isEmpty() || !piece.rod) {
         return part.isEmpty() ? part : assemble(level, piece.gear, part, ItemStack.EMPTY, 0);
      }
      ItemStack rod = assemble(level, "silentgear:part/rod", item("silentgear:rod_blueprint"), item("silentgear:tyrian_steel_ingot"), 2);
      if (rod.isEmpty()) {
         rod = assemble(level, "silentgear:part/rod", item("silentgear:rod_blueprint"), new ItemStack(Items.IRON_INGOT), 2);
      }
      return rod.isEmpty() ? rod : assemble(level, piece.gear, part, rod, 1);
   }

   private static ItemStack item(String id) {
      Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
      return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
   }

   /** One crafting by its recipe's id: {@code first} and {@code count} of {@code rest}; empty if the pack has no such recipe or it does not fit. */
   private static ItemStack assemble(ServerLevel level, String recipe, ItemStack first, ItemStack rest, int count) {
      if (first.isEmpty() || count > 0 && rest.isEmpty()) {
         return ItemStack.EMPTY;
      }
      List<ItemStack> grid = new ArrayList<>();
      grid.add(first.copyWithCount(1));
      for (int i = 0; i < 8; i++) {
         grid.add(i < count ? rest.copyWithCount(1) : ItemStack.EMPTY);
      }
      CraftingInput input = CraftingInput.of(3, 3, grid);
      return level.getServer().getRecipeManager().byKey(ResourceLocation.parse(recipe)).map(holder -> holder.value() instanceof CraftingRecipe craft && craft.matches(input, level)
         ? craft.assemble(input, level.registryAccess()) : ItemStack.EMPTY).orElse(ItemStack.EMPTY);
   }

   // ---- how strong the castle's monsters are

   /**
    * The level the bosses' health and attack below are meant for. A stronger hunter lifts the whole castle past it (owner,
    * 2026-12-24: "the system levels up the mobs as we progress [...] it can be more then that and thats intetional"; until
    * then nothing here went past 100).
    */
   static final int TOP_LEVEL = 100;
   /** Each boss's level, in the order they are met: the Gate Warden first, Maledictus last. */
   static final int[] BOSS_LEVELS = {88, 91, 93, 95, 97, 100};
   /** A room's monsters have this much more health than their level gives, for fights that are few and hard. */
   static final double ROOM_HEALTH = 0.5;
   /**
    * The least health of each boss, in the order they are met (owner, 2026-12-23 and 24: the bridge guardian had 500 health
    * and its guards 8000, "the bosses seem to have weaker stats then some monsters"). A boss mod's own health can be tiny:
    * the Wroughtnaut has 40, the Apostle 50. Ignis, Maledictus, the Paladin and the Abomination also have a limit on what
    * they can lose, in their mods' settings (14 a second, 21 a blow): the pack has to raise it with this, see docs/GEAR.md.
    */
   static final double[] BOSS_HEALTH = {42000.0, 42000.0, 44000.0, 46000.0, 48000.0, 50000.0};
   /** And the least attack of each, before armour (both raised on the owner's word, 2026-12-24: "upscale all the damage they do and upscale the health more", then "between 21-25k is enogh for citadel"; 12,000 to 16,000 and 90 before). */
   static final double[] BOSS_BLOW = {270.0, 275.0, 280.0, 290.0, 300.0, 320.0};
   /** A fixed blow never does more than this share of the attack: the Abomination's slam would nearly kill a hunter in graded gear at once. */
   static final double HEAVIEST = 1.6;
   /** What a boss's blow that goes past armour does at most, as a share of its attack: the Apostle's thrown dagger. */
   static final double PAST_ARMOUR = 0.25;
   /**
    * Every real blow of the castle's and the descent's monsters does at least this much before armour (owner, 2026-12-24:
    * "i want them all to do min 50 dmg, a player with specced vitality and high enchanted armor needs to feel some pressure
    * until they satrted crafting loot with teh citadel loot"). It also kills a hunter without armour at once (20 health).
    * A floor's own creature has at least this attack too; a touch worth less than {@link #TOUCH} of its attack stays light.
    */
   static final double LEAST_BLOW = 50.0, TOUCH = 0.45;
   /** And this much more for each level past 100, so the last floors press a hunter in the castle's gear too: 55 on floor 5, 68 on 15, 74 on 19. */
   static final double LEAST_PER_LEVEL = 0.25;

   static double leastBlow(int level) {
      return LEAST_BLOW + LEAST_PER_LEVEL * Math.max(0, level - TOP_LEVEL);
   }
   /** The castle's bosses whose own mods give them no boss bar. The Paladin has one of his own, which the
    * System draws: with ours he had two (owner, 2026-12-25). The two saints of Threateningly Mobs only had a picture of their mod's. */
   private static final java.util.Set<ResourceLocation> NO_BAR = java.util.Set.of(ResourceLocation.parse("cataclysm:aptrgangr"),
      ResourceLocation.parse("legendary_monsters:fractured_apostle"), ResourceLocation.parse("legendary_monsters:withered_abomination"),
      ResourceLocation.parse("threateningly_mobs:hypocritical_saint"), ResourceLocation.parse("threateningly_mobs:corrupted_heroicsoul"));
   /** How near a hunter sees the bar, in blocks. */
   private static final double BAR_REACH = 48.0;
   private static final java.util.Map<Mob, net.minecraft.server.level.ServerBossEvent> BARS = new java.util.HashMap<>();
   /** And everything in the castle hits this much harder. */
   static final double DAMAGE = 0.2;
   private static final ResourceLocation HARDER = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "citadel");
   static final ResourceLocation RAISED = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "citadel_boss");

   /**
    * The least level of a monster with this tag, or 0 if it is not the Citadel's: the grounds 86, the wings 90, the keep
    * 95 (the Hollow Crown gives the grounds section ids 32 to 47, the keep 48 to 63), the bosses their own.
    */
   static int levelOf(String tag) {
      boolean boss = tag.startsWith(BOSS_TAG);
      if (!boss && !tag.startsWith(ROOM_TAG)) {
         return 0;
      }
      try {
         int id = Integer.parseInt(tag.substring((boss ? BOSS_TAG : ROOM_TAG).length()));
         return boss ? BOSS_LEVELS[Math.clamp(id, 0, BOSS_LEVELS.length - 1)] : id >= 48 ? 95 : id >= 32 ? 86 : 90;
      } catch (NumberFormatException e) {
         return 0;
      }
   }

   /** Gives one of the Citadel's own monsters its level and strength, instead of the land's random one. False for any other. */
   static boolean level(Mob mob, Player near) {
      int least = mob.getTags().stream().mapToInt(CitadelSpoils::levelOf).max().orElse(0);
      if (least == 0) {
         return false;
      }
      boolean room = mob.getTags().stream().anyMatch(tag -> tag.startsWith(ROOM_TAG));
      int hunter = near instanceof ServerPlayer player ? Sys.data(player).level : 1;
      int level = Math.max(least + (room ? mob.getRandom().nextInt(4) : 0), hunter);
      harder(mob, Attributes.ATTACK_DAMAGE, DAMAGE);
      if (room) {
         harder(mob, Attributes.MAX_HEALTH, ROOM_HEALTH);
      }
      Mobs.setLevel(mob, level);
      if (!room) {
         // exactly this: since bosses climb like other monsters their own health and attack could pass what the owner set
         exactly(mob, Attributes.MAX_HEALTH, bossHealth(mob) * past(Mobs.healthFactor(level, true), Mobs.healthFactor(TOP_LEVEL, true)));
         exactly(mob, Attributes.ATTACK_DAMAGE, bossBlow(mob) * past(1.0 + Mobs.monsterDamage(level), 1.0 + Mobs.monsterDamage(TOP_LEVEL)));
         mob.setHealth(mob.getMaxHealth());
         bar(mob);
      }
      return true;
   }

   /** One of the six bosses the Hollow Crown puts in its castle. Known on the server only: tags are not sent. */
   static boolean boss(net.minecraft.world.entity.LivingEntity entity) {
      return entity.getTags().stream().anyMatch(tag -> tag.startsWith(BOSS_TAG) && levelOf(tag) > 0);
   }

   private static double bossHealth(Mob mob) {
      return ofBoss(mob, BOSS_HEALTH);
   }

   static double past(double now, double top) {
      return Math.max(1.0, now / top);
   }

   private static double bossBlow(Mob mob) {
      return ofBoss(mob, BOSS_BLOW);
   }

   private static double ofBoss(Mob mob, double[] each) {
      return mob.getTags().stream().filter(tag -> tag.startsWith(BOSS_TAG) && levelOf(tag) > 0)
         .mapToDouble(tag -> each[Math.clamp(Integer.parseInt(tag.substring(BOSS_TAG.length())), 0, each.length - 1)]).max().orElse(0.0);
   }

   /**
    * What a creature of the descent's floors has on floor 1 by its rank, a little more than the castle's creature of that rank
    * at level 100 (owner, 2026-12-24: "make the floor 1s marginally stronger then a citadel mob of simialr rank"): small ones
    * the draugr (1,680 to 1,920 health, 50 a blow), soldiers the Haunted Guard (2,990, 50), heavies the Mutant Zombie (8,980,
    * 71), the floor's leader the Mutant Enderman and the crab (11,980, 77). An elite has its own numbers.
    */
   enum FloorRank {
      // the blows since 2.76.0 (docs/MOB-OVERHAUL.md): hunters have 350 health and more by now
      // and twice the health (owner, 2026-12-26)
      SMALL(4100.0, 60.0), SOLDIER(6600.0, 95.0), HEAVY(19800.0, 170.0), LEADER(26400.0, 210.0);

      final double health, attack;

      FloorRank(double health, double attack) {
         this.health = health;
         this.attack = attack;
      }

      /** By its health as a multiple of an ordinary monster ({@link FloorMob#stats}); null for an elite. */
      static FloorRank of(double share) {
         return share < 0.95 ? SMALL : share < 2.0 ? SOLDIER : share < 2.9 ? HEAVY : share < 3.5 ? LEADER : null;
      }
   }

   /**
    * How much more health a floor's creatures have than those of floor 1: gently up to the last floor, or as the castle's own
    * grow with the strongest hunter's level, whichever is more, and a hundredth more a floor. Plain level growth would
    * give the last leaders more than the last boss has.
    */
   static double deeper(int floor, int hunter) {
      double own = 1.0 + 0.6 * (Floors.mobLevel(floor) - 101) / 94.0;
      double grown = Mobs.healthFactor(Math.max(101, hunter), false) / Mobs.healthFactor(101, false);
      return Math.max(own, grown) * (1.0 + 0.01 * (floor - 1));
   }

   /**
    * The least health of the descent's two bosses for this strongest hunter: 2.24 and 2.4 times what Maledictus has for
    * the same hunter (twice as much since 2026-12-26, "the descent bosses could take another health double"; owner, 2026-12-24: "Shouldn't head surgeon and first patient be stronger than maledictus"). Their floors' own
    * levels give them more than this on a first descent.
    */
   static double deepHealth(boolean last, int hunter) {
      return BOSS_HEALTH[5] * (last ? 2.4 : 2.24) * past(Mobs.healthFactor(hunter, true), Mobs.healthFactor(TOP_LEVEL, true));
   }

   /**
    * And their least attack: with it their heaviest blows (1.26 and 1.35 times the attack) land about a tenth and a fifth above
    * Maledictus' attack. What {@link Mobs#gapDamage} adds for a boss above the hunter counts, or a first descent would double it.
    */
   static double deepBlow(boolean last, int level, int hunter) {
      return (last ? 385.0 : 360.0) * past(1.0 + Mobs.monsterDamage(hunter), 1.0 + Mobs.monsterDamage(TOP_LEVEL)) / Mobs.gapDamage(level, hunter);
   }

   /**
    * Everything that fights in the descent has twice the health and hits 15% harder than its rank gives (owner, 2026-12-27: "tune all
    * mobs with 15 percent more damage and double health"), both bosses too. The last boss has half as much health again and hits
    * another 30% harder ("make the final boss ALOT stronger up to you"). Neither changes what a kill pays.
    */
   static final double DEEP_HEALTH = 2.0, DEEP_DAMAGE = 1.15, LAST_HEALTH = 1.5, LAST_DAMAGE = 1.3;
   private static final ResourceLocation DESCENT = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "descent");

   /** How many times the health this creature has for being one of the descent's; 1 for any other. */
   static double descentHealth(net.minecraft.world.entity.LivingEntity entity) {
      var health = entity.getAttribute(Attributes.MAX_HEALTH);
      AttributeModifier more = health == null ? null : health.getModifier(DESCENT);
      return more == null ? 1.0 : 1.0 + more.amount();
   }

   /** How many times as hard this creature hits for being one of the descent's: counted when a blow arrives, so for areas, thrown things and wounds alike. */
   static double descentDamage(Mob mob) {
      return descentHealth(mob) <= 1.0 ? 1.0 : mob instanceof FirstPatient ? DEEP_DAMAGE * LAST_DAMAGE : DEEP_DAMAGE;
   }

   /** A creature of the descent's floors gets its strength. Called once it has its level. */
   static void deadly(Mob mob, int floor, int hunter) {
      var health = mob.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.removeModifier(DESCENT); // the least of each rank is measured without it
      }
      ranked(mob, floor, hunter);
      if (health != null) {
         health.addOrReplacePermanentModifier(new AttributeModifier(DESCENT, DEEP_HEALTH * (mob instanceof FirstPatient ? LAST_HEALTH : 1.0) - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         mob.setHealth(mob.getMaxHealth());
      }
   }

   /** The health and attack of its rank. */
   private static void ranked(Mob mob, int floor, int hunter) {
      int level = Mobs.level(mob);
      // three fifths harder by floor 10 and nine tenths by the last, with what the gap in levels adds counted in
      double grown = (floor <= 10 ? 1.0 + 0.6 * (floor - 1) / 9.0 : 1.6 + 0.03 * (floor - 10)) / Mobs.gapDamage(level, hunter);
      FloorRank rank = mob instanceof FloorMob ? FloorRank.of(mob.getAttributeBaseValue(Attributes.MAX_HEALTH) / 20.0) : null;
      if (rank == null) {
         // the floors' creatures grow with the hunter from level 101 on, whatever the floor's own level: so do the elites and
         // bosses, from the point where a leader would come near them (the largest has 385 times the factor)
         if (mob instanceof DeepBoss) {
            boolean last = mob instanceof FirstPatient;
            atLeast(mob, Attributes.MAX_HEALTH, deepHealth(last, hunter));
            atLeast(mob, Attributes.ATTACK_DAMAGE, deepBlow(last, level, hunter));
            mob.setHealth(mob.getMaxHealth());
            return;
         }
         if (mob instanceof FloorMob) {
            atLeast(mob, Attributes.MAX_HEALTH, 400.0 * Mobs.healthFactor(Math.max(TOP_LEVEL + 1, hunter), false));
            mob.setHealth(mob.getMaxHealth());
         }
         atLeast(mob, Attributes.ATTACK_DAMAGE, mob instanceof FloorMob ? ELITE_BLOW * grown : leastBlow(level));
         return;
      }
      atLeast(mob, Attributes.MAX_HEALTH, rank.health * deeper(floor, hunter));
      atLeast(mob, Attributes.ATTACK_DAMAGE, rank.attack * grown);
      mob.setHealth(mob.getMaxHealth());
   }

   /** What a blow of this creature does to a hunter, before armour. Creatures from elsewhere keep theirs. */
   static float blow(Mob mob, net.minecraft.world.damagesource.DamageSource source, float amount) {
      if (amount <= 0.0F) {
         return amount;
      }
      if (boss(mob)) {
         // an area or a thrown thing of ours is worked out already: a light splash is not one of that mod's fixed numbers
         return fixedBlows(mob) && source.getDirectEntity() != null && !(source.getDirectEntity() instanceof Hurled) ? raised(amount, mob.getAttributeValue(Attributes.ATTACK_DAMAGE), mob.getAttributeBaseValue(Attributes.ATTACK_DAMAGE),
            source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) : amount;
      }
      if (mob instanceof AshLord) {
         return amount; // its attack is set exactly, and its blows are written as shares of it
      }
      if (mob instanceof FloorMob) {
         // an area's edge and splash are meant to be light
         boolean area = source.getDirectEntity() == null || source.getDirectEntity() instanceof Hurled;
         return floorBlow(amount, area ? 0.0 : Math.min(leastBlow(Mobs.level(mob)), mob.getAttributeValue(Attributes.ATTACK_DAMAGE)), mob.getAttributeValue(Attributes.ATTACK_DAMAGE), mob.getAttribute(Attributes.ATTACK_DAMAGE).hasModifier(RAISED), source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR));
      }
      // burning and poison only tick
      if (mob instanceof DeepBoss || !Floors.isFloorMob(mob) && mob.getTags().stream().noneMatch(tag -> tag.startsWith(ROOM_TAG))
         || source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) || source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC)
         || source.is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC) || source.is(net.minecraft.world.damagesource.DamageTypes.WITHER)) {
         return amount;
      }
      if (source.getDirectEntity() == null || source.getDirectEntity() instanceof Hurled) {
         return amount; // an area or a thrown thing: already worked out
      }
      return Math.max(amount, (float)roomBlow(mob));
   }

   /** An elite's usual blow on floor 1's scale. */
   static final double ELITE_BLOW = 240.0;

   /** What a blow of one of the Citadel's room monsters does before armour: that of floor 1's rank with as much health. Floors' guests keep the least. */
   static double roomBlow(Mob mob) {
      if (mob.getTags().stream().noneMatch(tag -> tag.startsWith(ROOM_TAG))) {
         return leastBlow(Mobs.level(mob));
      }
      double health = mob.getAttributeBaseValue(Attributes.MAX_HEALTH) * (1.0 + ROOM_HEALTH) * Mobs.healthFactor(TOP_LEVEL, false) / Mobs.TOUGHER;
      FloorRank rank = health < 2400.0 ? FloorRank.SMALL : health < 6000.0 ? FloorRank.SOLDIER : health < 11000.0 ? FloorRank.HEAVY : FloorRank.LEADER;
      return rank.attack;
   }

   /** A floor creature's blow: at least {@link #leastBlow} unless it is a mere touch. What goes past armour counts as if its attack were 25, however far it was raised. */
   static float floorBlow(float amount, double least, double attack, boolean lifted, boolean pastArmour) {
      if (pastArmour) {
         return lifted ? (float)(amount * LEAST_BLOW * 0.5 / attack) : amount;
      }
      if (lifted && amount > attack) {
         // only part of what a heavy blow adds counts: an ordinary creature does not reach the descent's bosses
         return (float)(attack + (amount - attack) * 0.3);
      }
      return amount >= attack * TOUCH ? Math.max(amount, (float)least) : amount;
   }

   /** Legendary Monsters writes each blow's damage as a fixed number (4 to 21) and never asks for the creature's attack. */
   private static boolean fixedBlows(Mob mob) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals("legendary_monsters");
   }

   /** A fixed blow grows by what the attack has grown. One that is near the attack already came from it and stays. */
   static float raised(float amount, double attack, double own, boolean pastArmour) {
      if (own <= 0.0 || amount >= attack * 0.5) {
         return amount;
      }
      double grown = Math.min(amount * Math.max(1.0, attack / own), attack * HEAVIEST);
      return (float)(pastArmour ? Math.max(amount, Math.min(grown, attack * PAST_ARMOUR)) : Math.max(amount, grown));
   }

   /** Raises a creature's attribute to this much if its level gave it less. */
   private static void atLeast(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double least) {
      var instance = mob.getAttribute(attribute);
      if (instance != null && instance.getValue() < least) {
         exactly(mob, attribute, least);
      }
   }

   static void exactly(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
      var instance = mob.getAttribute(attribute);
      if (instance != null && instance.getValue() > 0.0) {
         instance.addOrReplacePermanentModifier(new AttributeModifier(RAISED, value / instance.getValue() - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
   }

   /**
    * What a second of blows may take from the strongest bosses. One blow has no limit of its own (owner, 2026-12-24: "remove the
    * damage limit but keep a damage per second limit"): it lands whole, but counts against the seconds after it.
    */
   static final float A_SECOND = 3500.0F;
   /** And from the descent's own two. Both 3,500 since the owner measured 800 and more a swing (2026-12-26; were 1,250 and 600). */
   static final float DEEP_SECOND = 3500.0F;
   static final java.util.Set<ResourceLocation> PACED = java.util.Set.of(ResourceLocation.parse("cataclysm:ignis"), ResourceLocation.parse("cataclysm:maledictus"),
      ResourceLocation.parse("legendary_monsters:posessed_paladin"), ResourceLocation.parse("legendary_monsters:withered_abomination"),
      ResourceLocation.parse("legendary_monsters:cloud_golem"), ResourceLocation.parse("legendary_monsters:the_obliterator"),
      // the seven Cataclysm bosses outside the Citadel (owner, 2026-12-26: "Yes, raise them too"); their own caps of 12 to 25 are lifted in pack/config
      ResourceLocation.parse("cataclysm:ender_guardian"), ResourceLocation.parse("cataclysm:netherite_monstrosity"), ResourceLocation.parse("cataclysm:the_harbinger"),
      ResourceLocation.parse("cataclysm:the_leviathan"), ResourceLocation.parse("cataclysm:ancient_remnant"), ResourceLocation.parse("cataclysm:scylla"),
      ResourceLocation.parse("cataclysm:clawdian"));

   /** What a boss lost lately and has not made up for: it drains by {@link #A_SECOND} every second. */
   static final class Pace {
      private final float second;
      private long at;
      private float owed;

      Pace() {
         this(A_SECOND);
      }

      Pace(float second) {
         this.second = second;
      }

      /** What lands of a blow: all of it while no more than a second's worth is owed, less and less up to two, then nothing. */
      float lands(float blow, long now) {
         this.owed = Math.max(0.0F, this.owed - Math.max(0L, now - this.at) * this.second / 20.0F);
         this.at = now;
         float left = Math.max(0.0F, blow) * Math.clamp(2.0F - this.owed / this.second, 0.0F, 1.0F);
         this.owed += left;
         return left;
      }
   }

   static final java.util.Map<Mob, Pace> PACES = new java.util.WeakHashMap<>();

   /** After armour and everything else, so the limit is on what the boss really loses. A Mage's magic has no limit and uses up nobody else's (owner, 2026-12-26: "remove the damage boss cap for mage damage"). */
   @net.neoforged.bus.api.SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
   public static void onBossHurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
      if (event.getEntity() instanceof Mob boss && (boss instanceof DeepBoss || PACED.contains(BuiltInRegistries.ENTITY_TYPE.getKey(boss.getType()))) && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
         && !Jobs.mageDamage(event.getSource())) {
         event.setNewDamage(PACES.computeIfAbsent(boss, b -> new Pace(b instanceof HeadSurgeon || b instanceof FirstPatient ? DEEP_SECOND : A_SECOND)).lands(event.getNewDamage(), boss.level().getGameTime()));
      }
   }

   // ---- armour against the Citadel and the descent (owner, 2026-12-24: a geared hunter "needs to feel some pressure" until the Citadel's loot)

   /** The most armour and Protection together stop of a blow there, in gear up to grade B, in A and in S. */
   static final double STOPS_B = 0.65, STOPS_A = 0.72, STOPS_S = 0.80;

   /** What one piece in an armour slot is good for; an ungraded or missing piece counts as B. */
   static double stops(Rank grade) {
      return grade == Rank.S ? STOPS_S : grade == Rank.A ? STOPS_A : STOPS_B;
   }

   /** The average of the four slots, so a mixed set lies in between. */
   private static double stops(Player hunter) {
      return (stops(GearGrades.gradeOf(hunter.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD)))
         + stops(GearGrades.gradeOf(hunter.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)))
         + stops(GearGrades.gradeOf(hunter.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS)))
         + stops(GearGrades.gradeOf(hunter.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET)))) / 4.0;
   }

   /** What lands of a blow when armour and Protection may stop only so much; Resistance still takes its own share off the rest. */
   static float lands(float now, float armour, float resistance, float protection, double stops) {
      float whole = now + armour + resistance + protection;
      float worn = whole - armour;
      double left = worn <= 0.0F ? 1.0 : 1.0 - resistance / worn;
      return Math.max(now, (float)(whole * (1.0 - stops) * left));
   }

   /** One of the Citadel's own creatures or bosses, or anything on a floor of the descent. */
   static boolean ours(Mob mob) {
      return mob instanceof DeepBoss || Floors.isFloorMob(mob) || mob.getTags().stream().anyMatch(tag -> tag.startsWith(ROOM_TAG) || tag.startsWith(BOSS_TAG));
   }

   /** First of all, so shields of other kinds and dodges still work on what is left. */
   @net.neoforged.bus.api.SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
   public static void onHunterHurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
      if (event.getEntity() instanceof ServerPlayer hunter && event.getSource().getEntity() instanceof Mob mob && ours(mob)) {
         var blow = event.getContainer();
         event.setNewDamage(lands(event.getNewDamage(), blow.getReduction(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.ARMOR),
            blow.getReduction(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.MOB_EFFECTS),
            blow.getReduction(net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction.ENCHANTMENTS), stops(hunter) - (Wounds.stacks(hunter, Wounds.Kind.DENT) > 0 ? 0.1 : 0.0)));
      }
   }

   // ---- boss bars for the bosses whose mods have none (owner, 2026-12-24: "give the 'bosses' boss bars so they feel like a boss")

   /** The two saints have their bar wherever they are met; the castle's bosses get theirs with their level. */
   @net.neoforged.bus.api.SubscribeEvent
   public static void onSaint(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob
         && BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals("threateningly_mobs")) {
         bar(mob);
      }
   }

   private static void bar(Mob mob) {
      if (!BARS.containsKey(mob) && NO_BAR.contains(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()))) {
         // the name has to be the creature's own: the client finds the creature behind a bar by it
         BARS.put(mob, new net.minecraft.server.level.ServerBossEvent(mob.getDisplayName(), net.minecraft.world.BossEvent.BossBarColor.RED,
            net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS));
      }
   }

   @net.neoforged.bus.api.SubscribeEvent
   public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
      if (BARS.isEmpty() || event.getServer().getTickCount() % 5 != 0) {
         return;
      }
      BARS.entrySet().removeIf(entry -> {
         Mob mob = entry.getKey();
         var bar = entry.getValue();
         if (mob.isRemoved() || !mob.isAlive() || !(mob.level() instanceof ServerLevel level)) {
            bar.removeAllPlayers();
            return true;
         }
         bar.setProgress(Math.clamp(mob.getHealth() / mob.getMaxHealth(), 0.0F, 1.0F));
         for (ServerPlayer player : List.copyOf(bar.getPlayers())) {
            if (player.level() != level || player.isRemoved() || player.distanceToSqr(mob) > BAR_REACH * BAR_REACH) {
               bar.removePlayer(player);
            }
         }
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            if (player.distanceToSqr(mob) <= BAR_REACH * BAR_REACH) {
               bar.addPlayer(player);
            }
         }
         return false;
      });
   }

   @net.neoforged.bus.api.SubscribeEvent
   public static void onServerStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
      BARS.clear();
   }

   private static void harder(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double amount) {
      var instance = mob.getAttribute(attribute);
      if (instance != null) {
         instance.addOrReplacePermanentModifier(new AttributeModifier(HARDER, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
   }
}
