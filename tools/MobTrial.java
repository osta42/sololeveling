package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * T33 and T34 of docs/TEST-QUEUE.md, in the whole pack: the numbers of 2026-12-26 (health, golems, bows, the bosses' limit), then two of
 * every creature that has a job against one hunter. Not part of the mod: tools/mob-trial.sh puts it in a jar of its own for the run.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID, value = Dist.CLIENT)
public final class MobTrial {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final boolean BOSSES_ONLY = System.getProperty("hollowcrown.shots.views", "").contains("bosses");
   private static final boolean NUMBERS_ONLY = BOSSES_ONLY || System.getProperty("hollowcrown.shots.views", "").contains("numbers");
   /** "creatures120": only the creatures, from the 121st on. */
   private static final int FROM = from(System.getProperty("hollowcrown.shots.views", ""));
   /** A fight: at least LEAST ticks, over once both have shown a move, at EACH if at least one has, at LONG in any case. */
   private static final int Y = 220, LEAST = 160, EACH = 400, LONG = 700;
   private static int step = -1, t, failures, index;
   private static BlockPos ground;
   private static LivingEntity watched;
   private static float lost, biggest;
   private static int landed, refused, shielded;
   private static final StringBuilder each = new StringBuilder();
   private static AbstractArrow loosed;
   private static final List<ResourceLocation> TODO = new ArrayList<>();
   private static final Map<String, int[]> KINDS = new TreeMap<>();
   private static final List<Mob> PAIR = new ArrayList<>();
   private static int acts, blows, below, y0;
   private static float hurt;
   private static boolean was0, was1, did0, did1, gravity, physics, unseen;
   private static int over;

   private static int from(String views) {
      java.util.regex.Matcher m = java.util.regex.Pattern.compile("creatures(\\d+)").matcher(views);
      return m.find() ? Integer.parseInt(m.group(1)) : -1;
   }

   private static void log(String s, Object... a) {
      LOG.info("[mob trial] " + String.format(Locale.ROOT, s, a));
   }

   private static void check(boolean ok, String s, Object... a) {
      failures += ok ? 0 : 1;
      log((ok ? "ok   " : "FAIL ") + s, a);
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void dealt(LivingDamageEvent.Post event) {
      if (event.getEntity() == watched) {
         lost += event.getNewDamage();
         landed++;
         each.append(Math.round(event.getNewDamage())).append(' ');
         biggest = Math.max(biggest, event.getNewDamage());
      }
   }

   /** The real hunter cannot die: a blow leaves at least one health, which fills up again. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void spare(LivingDamageEvent.Pre event) {
      if (step >= 0 && event.getEntity() instanceof ServerPlayer player && !(player instanceof FakePlayer)) {
         blows++;
         hurt += event.getNewDamage();
         event.setNewDamage(Math.min(event.getNewDamage(), Math.max(0.0F, player.getHealth() - 1.0F)));
      }
   }

   @SubscribeEvent
   public static void joined(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() instanceof FakePlayer) {
         loosed = arrow;
      }
   }

   private static ItemStack item(String id) {
      return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
   }

   private static ItemStack craft(ServerLevel level, ItemStack... in) {
      List<ItemStack> grid = new ArrayList<>();
      for (ItemStack stack : in) {
         grid.add(stack.copyWithCount(1));
      }
      while (grid.size() < 9) {
         grid.add(ItemStack.EMPTY);
      }
      CraftingInput input = CraftingInput.of(3, 3, grid);
      return level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).map(r -> r.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
   }

   @SubscribeEvent
   public static void tick(ServerTickEvent.Post event) {
      if (event.getServer().getPlayerList().getPlayers().isEmpty()) {
         return;
      }
      ServerPlayer player = event.getServer().getPlayerList().getPlayers().get(0);
      try {
         run(player, player.serverLevel());
      } catch (Throwable e) {
         LOG.error("[mob trial] FAIL the trial itself broke", e);
         failures++;
         finish();
      }
   }

   private static void run(ServerPlayer player, ServerLevel level) {
      t++;
      if (step == -1) {
         if (t < 200) {
            return;
         }
         ground = new BlockPos(player.getBlockX(), Y, player.getBlockZ());
         level.getServer().setDifficulty(Difficulty.HARD, true);
         level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
         level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
         level.getGameRules().getRule(GameRules.RULE_MOBGRIEFING).set(false, level.getServer());
         level.setDayTime(18000);
         arena(level, false);
         player.setGameMode(GameType.SURVIVAL);
         player.teleportTo(level, ground.getX() + 0.5, Y + 1, ground.getZ() + 0.5, 0, 0);
         step = 0;
         t = 0;
         return;
      }
      if (step == 0) {
         if (t < 40) {
            return;
         }
         if (!BOSSES_ONLY && FROM < 0) {
            health(level);
            golems(level);
            bows(level);
         }
         level.getServer().tickRateManager().setTickRate(60);
         step = FROM < 0 ? 1 : 2;
         t = 0;
         return;
      }
      if (step == 1) {
         if (limit(player, level)) {
            step = NUMBERS_ONLY ? 9 : 2;
            t = 0;
         }
         return;
      }
      if (step == 2) {
         for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            try {
               if (type.create(level) instanceof Mob mob && MobJobs.of(mob) != null) {
                  TODO.add(BuiltInRegistries.ENTITY_TYPE.getKey(type));
               }
            } catch (RuntimeException e) {
               // some mods' thrown weapons cannot be made on their own: no creature
               log("not made: %s", BuiltInRegistries.ENTITY_TYPE.getKey(type));
            }
         }
         index = Math.max(0, FROM);
         log("creatures with a job in this pack: %d, starting at %d", TODO.size(), index);
         level.getServer().tickRateManager().setTickRate(150);
         step = 3;
         t = 0;
         return;
      }
      if (step == 3) {
         try {
            jobs(player, level);
         } catch (RuntimeException e) {
            LOG.error("[mob trial] " + TODO.get(index), e);
            check(false, "%s broke: left out", TODO.get(index));
            sweep(level, player);
            PAIR.clear();
            index++;
            t = 0;
         }
         return;
      }
      finish();
   }

   private static void arena(ServerLevel level, boolean water) {
      for (BlockPos p : BlockPos.betweenClosed(ground.offset(-22, -7, -22), ground.offset(22, 9, 22))) {
         int dx = Math.abs(p.getX() - ground.getX()), dz = Math.abs(p.getZ() - ground.getZ()), dy = p.getY() - ground.getY();
         boolean pool = water && dx < 14 && dz < 14 && dy > -6 && dy <= 0;
         boolean wall = (dx == 22 || dz == 22) && dy > 0 && dy < 6;
         level.setBlock(p, pool ? Blocks.WATER.defaultBlockState() : dy <= 0 || wall ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
      }
   }

   private static void health(ServerLevel level) {
      for (int lv : new int[] {1, 10, 50, 100}) {
         Mob husk = EntityType.HUSK.create(level);
         Mobs.setLevel(husk, lv);
         double old = 20.0 * Mobs.healthFactor(lv, false) / Mobs.TOUGHER;
         check(Math.abs(husk.getMaxHealth() / old - 2.0) < 0.02, "a husk of level %d has twice its old health: %.0f, was %.0f", lv, husk.getMaxHealth(), old);
      }
      int dragons = 0, wrong = 0;
      for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
         if (BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals("saintsdragons") && type.create(level) instanceof Mob dragon) {
            double plain = dragon.getMaxHealth();
            Mobs.setLevel(dragon, 10);
            double old = plain * Mobs.healthFactor(10, Events.category(dragon) == Events.Category.BOSS) / Mobs.TOUGHER;
            dragons++;
            if (Math.abs(dragon.getMaxHealth() - Math.min(old, 1.0E6)) > 0.02 * old) {
               wrong++;
               log("   %s: %.0f at level 10, old rule %.0f", BuiltInRegistries.ENTITY_TYPE.getKey(type), dragon.getMaxHealth(), old);
            }
         }
      }
      check(dragons > 0 && wrong == 0, "Saint's Dragons keep their old health: %d creatures, %d wrong", dragons, wrong);
   }

   private static void golems(ServerLevel level) {
      for (String id : new String[] {"minecraft:iron_golem", "minecraft:snow_golem", "mutantmonsters:mutant_snow_golem", "legendary_monsters:mossy_golem"}) {
         Entity made = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).create(level);
         if (!(made instanceof Mob golem) || !BuiltInRegistries.ENTITY_TYPE.getKey(made.getType()).toString().equals(id)) {
            check(false, "%s is not in this pack", id);
            continue;
         }
         golem.setPos(ground.getX() + 5, Y + 1, ground.getZ());
         golem.setNoAi(true);
         level.addFreshEntity(golem);
         int land = Mobs.level(golem);
         float plain = golem.getMaxHealth();
         check(land > 0 && Events.category(golem) == Events.Category.NONE && MobJobs.of(golem) == null, "%s has the land's level %d (%.0f health), no XP and no job", id, land, plain);
         double[] share = new double[4];
         int at = 0;
         for (int lv : new int[] {1, 50}) {
            Mobs.setLevel(golem, lv);
            for (DamageSource source : new DamageSource[] {level.damageSources().lava(), level.damageSources().fall()}) {
               golem.setHealth(golem.getMaxHealth());
               golem.invulnerableTime = 0;
               golem.hurt(source, 1.0F);
               share[at++] = 1.0 - golem.getHealth() / golem.getMaxHealth();
            }
         }
         check(Math.abs(share[0] - share[2]) < 0.25 * share[0] && Math.abs(share[1] - share[3]) < 0.002, "   lava takes %.4f of it at level 1 and %.4f at 50, a fall %.4f and %.4f", share[0], share[2], share[1], share[3]);
         golem.discard();
      }
   }

   private static ItemStack bow(ServerLevel level) {
      ItemStack sky = item("sgexpansion:skyforged_alloy_ingot"), iron = new ItemStack(Items.IRON_INGOT), string = new ItemStack(Items.STRING);
      ItemStack limbs = craft(level, item("silentgear:bow_blueprint"), sky, sky, sky);
      ItemStack rod = craft(level, item("silentgear:rod_blueprint"), iron, iron), cord = craft(level, item("silentgear:cord_blueprint"), string, string, string);
      log("bow parts: %s, %s, %s", limbs, rod, cord);
      return craft(level, limbs, rod, cord);
   }

   private static void bows(ServerLevel level) {
      FakePlayer hunter = FakePlayerFactory.getMinecraft(level);
      hunter.setData(SoloLeveling.DATA, new PlayerData());
      PlayerData data = Sys.data(hunter);
      Sys.setLevel(hunter, 100);
      java.util.Arrays.fill(data.stats, 0);
      data.stats[Stat.PERCEPTION.ordinal()] = 100;
      for (Stat stat : new Stat[] {Stat.VITALITY, Stat.AGILITY, Stat.INTELLIGENCE}) {
         data.stats[stat.ordinal()] = 100;
      }
      data.points = 0;
      Jobs.grant(hunter, Jobs.Job.RANGER);
      Sys.applyAttributes(hunter);
      ItemStack sky = bow(level);
      check(!sky.isEmpty(), "the pack crafts a Skyforged bow: %s", sky);
      var power = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.POWER);
      // two of the pack's mods replace Power: which one is loaded (owner's pack, 2026-12-26)
      log("Power as loaded: %s", net.minecraft.world.item.enchantment.Enchantment.DIRECT_CODEC.encodeStart(level.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), power.value())
         .result().map(json -> String.valueOf(json.getAsJsonObject().get("effects"))).orElse("could not be read"));
      double full = 0, plain = 0, gain = 0, quickPlain = 0;
      for (int turn = 0; turn < 7; turn++) {
         ItemStack held = turn == 4 || turn == 5 ? new ItemStack(Items.BOW) : sky.copy();
         boolean strong = turn != 0 && turn != 2 && turn != 4;
         boolean quick = turn == 2 || turn == 3;
         if (strong) {
            held.enchant(power, 10);
         }
         data.num(Mastery.Weapon.BOW.dataKey(), turn == 6 ? 10000 : 0);
         double[] r = shots(level, hunter, held, quick);
         String what = (turn == 4 || turn == 5 ? "plain bow" : "Skyforged bow") + (strong ? ", Power 10" : ", no Power") + (quick ? ", quick shot" : ", full draw") + (turn == 6 ? ", mastery 10" : "");
         log("%s: %.0f to %.0f, average %.0f (arrow speed %.1f, draw attribute %.0f)", what, r[0], r[2], r[1], r[3], r[4]);
         if (turn == 0) {
            full = plain = r[1];
         } else if (turn == 2) {
            quickPlain = r[1];
         } else if (turn == 1) {
            gain = r[1] / plain;
            check(r[1] > full * 1.08, "Power counts on a full draw: average %.0f, without it %.0f", r[1], full);
            check(r[1] >= 1000 && r[1] <= 2000, "the owner's setup does 1,000 to 2,000 a full draw on average: %.0f (%.0f to %.0f with crits)", r[1], r[0], r[2]);
            full = r[1];
         } else if (turn == 3) {
            check(Math.abs(r[1] / quickPlain - gain) < 0.2, "Power 10 counts once on either shot: a full draw %.2f times, a quick shot %.2f times", gain, r[1] / quickPlain);
            check(r[1] < full, "a quick shot with Power 10 is weaker than a full draw: %.0f", r[1]);
         }
      }
      double haste = hunter.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("ranged_weapon:haste")).orElseThrow());
      check(Math.abs(haste - 175.0) < 1.0, "a Ranger with 100 Perception draws 1.75 times as fast: %.0f", haste);
   }

   private static double[] shots(ServerLevel level, FakePlayer hunter, ItemStack bow, boolean quick) {
      hunter.getInventory().clearContent();
      ItemStack old = hunter.getMainHandItem();
      var damage = hunter.getAttribute(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("ranged_weapon:damage")).orElseThrow());
      damage.getModifiers().stream().filter(m -> !m.id().getNamespace().equals(SoloLeveling.MODID)).toList().forEach(m -> damage.removeModifier(m.id()));
      hunter.setItemInHand(InteractionHand.MAIN_HAND, bow);
      for (int i = 0; i < 11; i++) {
         hunter.getInventory().add(new ItemStack(Items.ARROW, 64));
      }
      bow.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
         var instance = hunter.getAttribute(attribute);
         if (instance != null) {
            instance.addOrUpdateTransientModifier(modifier);
         }
      });
      log("   ranged damage attribute %.1f", damage.getValue());
      double least = 1.0E9, most = 0, sum = 0, speed = 0;
      int n = 600, hits = 0; // crits spread the numbers wide: with 150 the averages were off by a tenth and more
      for (int i = 0; i < n; i++) {
         Mob husk = EntityType.HUSK.create(level);
         husk.setPos(ground.getX() + 0.5, Y + 1, ground.getZ() + 6.5);
         husk.setNoAi(true);
         level.addFreshEntity(husk);
         Mobs.setLevel(husk, 100);
         husk.setData(Affixes.MASK, 0);
         husk.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "balance_tank"), 1000.0,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         husk.setHealth(husk.getMaxHealth());
         hunter.moveTo(ground.getX() + 0.5, Y + 1, ground.getZ() + 0.5, 0, 4);
         watched = husk;
         lost = 0;
         if (i % 50 == 49) {
            hunter.getInventory().add(new ItemStack(Items.ARROW, 64));
         }
         bow.setDamageValue(0); // a plain bow breaks after 384 shots
         loosed = null;
         bow.getItem().releaseUsing(bow, level, hunter, 72000 - (quick ? 7 : 60));
         if (loosed != null) {
            speed = loosed.getDeltaMovement().length();
            for (int k = 0; k < 20 && !loosed.isRemoved() && lost == 0; k++) {
               loosed.tick();
            }
            loosed.discard();
         }
         watched = null;
         husk.discard();
         if (lost > 0) {
            hits++;
            sum += lost;
            least = Math.min(least, lost);
            most = Math.max(most, lost);
         }
      }
      if (hits < n * 0.8) {
         check(false, "only %d of %d arrows hit", hits, n);
      }
      return new double[] {least, sum / Math.max(1, hits), most, speed, hunter.getAttributeValue(BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("ranged_weapon:haste")).orElseThrow())};
   }

   private static final Map<String, Integer> WHY = new java.util.TreeMap<>();
   private static int slept;

   /** What a creature of another mod says about itself. */
   private static String says(Mob mob, String method) {
      try {
         return String.valueOf(mob.getClass().getMethod(method).invoke(mob));
      } catch (ReflectiveOperationException e) {
         return "-";
      }
   }

   private static final String[] BOSSES = {"solo_leveling:head_surgeon", "solo_leveling:first_patient", "cataclysm:ignis", "cataclysm:maledictus", "legendary_monsters:cloud_golem", "legendary_monsters:posessed_paladin",
      "cataclysm:ender_guardian", "cataclysm:netherite_monstrosity", "cataclysm:the_harbinger", "cataclysm:the_leviathan", "cataclysm:ancient_remnant", "cataclysm:scylla", "cataclysm:clawdian"};
   private static Mob boss;
   private static int which, from;

   /** Steady heavy blows on one boss after another: ten seconds each after the first four. */
   private static boolean limit(ServerPlayer player, ServerLevel level) {
      if (boss == null) {
         if (which >= BOSSES.length) {
            return true;
         }
         if (!(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(BOSSES[which])).create(level) instanceof Mob made)) {
            which++;
            return false;
         }
         boss = made;
         boss.setPos(ground.getX() + 0.5, Y + 1, ground.getZ() + 10.5);
         tank(level, BOSSES[which].endsWith("leviathan"));
         level.addFreshEntity(boss);
         Mobs.setLevel(boss, 100);
         boss.setTarget(player);
         from = t;
         watched = boss;
         return false;
      }
      int age = t - from;
      hold(player, level);
      boss.setHealth(boss.getMaxHealth());
      if (BOSSES[which].startsWith("legendary")) {
         // these take no blow asleep, or from a hunter four blocks above or below them: wake them and stay at their feet
         if (age % 40 == 5 || Math.abs(player.getY() - boss.getY()) > 2) {
            player.teleportTo(level, boss.getX() + 3, boss.getY() + 0.1, boss.getZ(), 90, 0);
         }
         if (slept < 1200 && says(boss, "isSleep").equals("true")) {
            from = t - Math.min(age, 60);
            slept++;
         }
      }
      if (BOSSES[which].endsWith("leviathan")) {
         // it breaks blocks and leaps: the tank is mended and it stays in the middle, or nothing can hurt it
         if (age % 10 == 0) {
            tank(level, true);
         }
         boss.setPos(ground.getX() + 0.5, Y + 3, ground.getZ() + 11.5);
         if (age == 200) {
            log("   the Leviathan's eyes are in %s, invulnerable %s", boss.getEyeInFluidType(), boss.isInvulnerable());
         }
      }
      if (age == 160) {
         lost = biggest = 0;
         landed = refused = shielded = 0;
         each.setLength(0);
      }
      if (age > 60 && age % 5 == 0) {
         boss.invulnerableTime = 0;
         shielded += boss.isInvulnerable() || boss.isInvulnerableTo(level.damageSources().playerAttack(player)) ? 1 : 0;
         if (!boss.hurt(level.damageSources().playerAttack(player), 12000.0F)) {
            refused++;
            WHY.merge("asleep " + says(boss, "isSleep") + ", state " + says(boss, "getAttackState") + ", hunter " + Math.round(player.getY() - boss.getY()) + " higher", 1, Integer::sum);
         }
      }
      if (age >= 360) {
         // a boss's own guard and leaps may cost it less; never much more than the limit
         // one blow lands whole however heavy (owner) and is made up for in the seconds after
         check(lost / 10.0 > 1000 && lost / 10.0 < 3900 + Math.max(0, biggest - 3500) / 10.0, "%s loses %.0f a second under heavy blows", BOSSES[which], lost / 10.0);
         log("   %.0f health at level 100; blow by blow: %s", boss.getMaxHealth(), each);
         log("   of 40 blows %d landed, the biggest %.0f; %d refused, %d while it could not be hurt, armour %d", landed, biggest, refused, shielded, boss.getArmorValue());
         watched = null;
         boss.discard();
         log("   it stood at %.1f %.1f %.1f, in water %s, the arena's middle %s", boss.getX(), boss.getY(), boss.getZ(), boss.isInWater(), ground);
         log("   it slept %d ticks; refused when: %s", slept, WHY);
         slept = 0;
         WHY.clear();
         sweep(level, player);
         if (BOSSES[which].endsWith("leviathan")) {
            tank(level, false);
         }
         boss = null;
         which++;
      }
      return false;
   }

   /** The Leviathan cannot be hurt out of water: a closed tank round it, or the air back. */
   private static void tank(ServerLevel level, boolean full) {
      if (!full && !level.getBlockState(ground.offset(0, Y + 1 - ground.getY(), 10)).is(net.minecraft.world.level.block.Blocks.WATER)) {
         return;
      }
      for (int x = -9; x <= 9; x++) {
         for (int y = 1; y <= 12; y++) {
            for (int z = 2; z <= 20; z++) {
               boolean wall = Math.abs(x) == 9 || y == 12 || z == 2 || z == 20;
               var state = !full ? net.minecraft.world.level.block.Blocks.AIR : wall ? net.minecraft.world.level.block.Blocks.BARRIER : net.minecraft.world.level.block.Blocks.WATER;
               level.setBlock(new BlockPos(ground.getX() + x, Y + y, ground.getZ() + z), state.defaultBlockState(), 18);
            }
         }
      }
   }

   private static double lastX, lastY, lastZ;
   private static int stuck, knocked;

   /** Moves start from a distance, a boss's only at whoever is behind it: a hunter who stands still never sees them. */
   private static void step(ServerPlayer player, ServerLevel level, Mob a, Mob b) {
      Mob mob = a.isAlive() ? a : b;
      if (acts > 0 || over > 0 || !mob.isAlive() || level.getBlockState(ground).is(Blocks.WATER)) {
         return;
      }
      if (MobJobs.of(mob) == MobJobs.Kind.BOSS) {
         if (t > 60 && Math.abs(mob.getY() - Y - 1) < 3.0) {
            double yaw = Math.toRadians(mob.yBodyRot), far = Math.min(mob.getBbWidth(), 8.0F) * 0.5 + 1.8;
            player.teleportTo(level, mob.getX() + Math.sin(yaw) * far, Y + 1, mob.getZ() - Math.cos(yaw) * far, 0, 0);
         }
         return;
      }
      if (t % 100 != 99) {
         return;
      }
      double best = -1, x = 0, z = 0;
      for (int i = 0; i < 16; i++) {
         double px = mob.getX() + Math.cos(i * Math.PI / 8) * 7.5, pz = mob.getZ() + Math.sin(i * Math.PI / 8) * 7.5, d = b.isAlive() ? b.distanceToSqr(px, mob.getY(), pz) : 1;
         if (Math.abs(px - ground.getX()) < 19 && Math.abs(pz - ground.getZ()) < 19 && d > best) {
            best = d;
            x = px;
            z = pz;
         }
      }
      if (best >= 0) {
         player.teleportTo(level, x, Y + 1, z, 0, 0);
      }
   }

   /** The hunter in a block: Born in Chaos's Christmas hammer knocks its victim 0.3 blocks down, through stone too. Put back, or every fight after this one is void. */
   private static void wall(ServerPlayer player, ServerLevel level) {
      lastX = player.getX();
      lastY = player.getY();
      lastZ = player.getZ();
      stuck = player.isInWall() ? stuck + 1 : 0;
      if (stuck == 1) {
         log("   the hunter is in a block at %.2f %.2f %.2f, effects %s", lastX, lastY, lastZ, player.getActiveEffects());
      }
      if (stuck > 20) {
         stuck = 0;
         knocked++;
         player.stopRiding();
         player.teleportTo(level, ground.getX() + 0.5, level.getBlockState(ground).is(Blocks.WATER) ? Y - 1 : Y + 1, ground.getZ() + 0.5, 0, 0);
      }
   }

   private static void hold(ServerPlayer player, ServerLevel level) {
      wall(player, level);
      player.setHealth(player.getMaxHealth());
      player.getFoodData().setFoodLevel(20);
      player.clearFire();
      player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false));
      if (player.getY() < Y - 5 || player.getY() > Y + 25 || Math.abs(player.getX() - ground.getX()) > 18 || Math.abs(player.getZ() - ground.getZ()) > 18) {
         player.teleportTo(level, ground.getX() + 0.5, Y + 1, ground.getZ() + 0.5, 0, 0);
      }
   }

   private static void sweep(ServerLevel level, ServerPlayer player) {
      for (Entity e : level.getEntities(player, new AABB(ground).inflate(90, 60, 90), e -> !(e instanceof net.minecraft.world.entity.player.Player))) {
         e.discard();
      }
   }

   private static void jobs(ServerPlayer player, ServerLevel level) {
      if (PAIR.isEmpty()) {
         if (index >= TODO.size()) {
            log("the Christmas hammer put the hunter into the floor %d times, and they were put back", knocked);
            KINDS.forEach((k, v) -> log("job %s: %d of %d creatures made its move, %d never", k, v[1], v[0], v[0] - v[1]));
            step = 9;
            return;
         }
         EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(TODO.get(index));
         boolean water = MobJobs.of((Mob)type.create(level)) == MobJobs.Kind.SWIM;
         if (level.getBlockState(ground).is(Blocks.WATER) != water) {
            arena(level, water);
            player.teleportTo(level, ground.getX() + 0.5, water ? Y - 1 : Y + 1, ground.getZ() + 0.5, 0, 0);
         }
         // each pair meets the hunter at the same place, wherever the last one pushed them
         player.teleportTo(level, ground.getX() + 0.5, water ? Y - 1 : Y + 1, ground.getZ() + 0.5, 0, 0);
         for (int i = 0; i < 2; i++) {
            Mob mob = (Mob)type.create(level);
            mob.moveTo(ground.getX() + (i == 0 ? 7.5 : -6.5), water ? Y - 3 : Y + 1.0, ground.getZ() + 7.5, 0, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.COMMAND, null);
            level.addFreshEntity(mob);
            Mobs.setLevel(mob, 60);
            PAIR.add(mob);
         }
         gravity = PAIR.get(0).isNoGravity();
         physics = PAIR.get(0).noPhysics;
         unseen = PAIR.get(0).isInvisible();
         acts = blows = below = 0;
         hurt = 0;
         was0 = was1 = did0 = did1 = false;
         over = 0;
         t = 0;
         return;
      }
      hold(player, level);
      Mob a = PAIR.get(0), b = PAIR.get(1);
      step(player, level, a, b);
      for (Mob mob : PAIR) {
         if (mob.isAlive() && t % 10 == 0 && over == 0 && mob.getTarget() != player) {
            mob.setTarget(player);
         }
         if (mob.isAlive() && mob.getY() < Y - 8) {
            below++;
         }
      }
      boolean n0 = MobJobs.busy(a), n1 = MobJobs.busy(b);
      acts += (n0 && !was0 ? 1 : 0) + (n1 && !was1 ? 1 : 0);
      was0 = n0;
      was1 = n1;
      did0 |= n0;
      did1 |= n1;
      if (over == 0 && (t >= LONG || t >= EACH && acts > 0 || t >= LEAST && did0 && did1 && !n0 && !n1 || !a.isAlive() && !b.isAlive())) {
         over = t;
         // the fight is over: whatever goes on ends, and it must be itself again
         a.setTarget(null);
         b.setTarget(null);
      }
      if (over > 0 && t >= over + 30) {
         ResourceLocation id = TODO.get(index);
         MobJobs.Kind kind = MobJobs.of(a);
         int[] sum = KINDS.computeIfAbsent(kind.name().toLowerCase(Locale.ROOT), k -> new int[2]);
         sum[0]++;
         sum[1] += acts > 0 ? 1 : 0;
         String odd = "";
         for (Mob mob : PAIR) {
            if (mob.isAlive()) {
               odd += (mob.isNoGravity() != gravity ? " noGravity" : "") + (mob.noPhysics != physics ? " noPhysics" : "") + (mob.isInvisible() != unseen ? " invisible" : "") + (MobJobs.busy(mob) ? " still busy" : "")
                  + (mob.isInWall() ? " in a block" : "");
            }
         }
         log("%d %s %s: %d moves, %d blows, %.0f damage%s%s%s", index, kind.name().toLowerCase(Locale.ROOT), id, acts, blows, hurt, a.isAlive() || b.isAlive() ? "" : ", both gone", below > 0 ? ", fell off" : "", odd.isEmpty() ? "" : ", LEFT:" + odd);
         sweep(level, player);
         player.removeAllEffects();
         PAIR.clear();
         index++;
         t = 0;
      }
   }

   private static void finish() {
      if (step == 99) {
         return;
      }
      step = 99;
      log("%s, %d failures", failures == 0 ? "PASSED" : "FAILED", failures);
      Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
   }
}
