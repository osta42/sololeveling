package com.sololeveling;

import com.sololeveling.Spells.Element;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Mage's measuring run: a level 100 Mage with 100 Intelligence casts every spell of the spell mods from a crafted
 * Silent Gear staff, through Spell Engine's own casting code, at a level 100 creature, and the damage and the mana paid
 * are counted. Then the Mage's skills and each pair of element marks. Writes a report in Markdown and stops.
 * Run with {@code gradle --offline -PwithSpells runMageServer}. Spell Engine and the gear mod are reached by reflection.
 */
public final class MageSim {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final int CHUNK = 40, FLOOR_Y = 250;
   /** The staff each school is measured with: one of its own element. */
   private static final Map<Element, String> METALS = Map.of(Element.ARCANE, "sgexpansion:skyforged_alloy_ingot", Element.LIGHTNING, "sgexpansion:skyforged_alloy_ingot",
      Element.FIRE, "sgexpansion:emberheart_alloy_ingot", Element.FROST, "sgexpansion:leviathan_scale", Element.HOLY, "sgexpansion:equilibrium_alloy_ingot");

   private final ServerLevel level;
   private final Path out;
   private final Runnable done;
   private final ServerPlayer player;
   /** A hunter who plays, in the whole pack, instead of one made for the run. */
   private final boolean real;
   /** The spells asked for; empty for all. */
   private Set<String> only = Set.of();
   private final List<Vindicator> dummies = new ArrayList<>();
   private final Map<Integer, Double> taken = new HashMap<>();
   private final Map<Integer, Integer> blows = new HashMap<>();
   private final List<Runnable> steps = new ArrayList<>();
   private final Map<Element, ItemStack> staves = new HashMap<>();
   private final List<String> lines = new ArrayList<>();
   private final List<String> skills = new ArrayList<>();
   private final List<String> marks = new ArrayList<>();
   private int step, wait;
   private float manaBefore;

   MageSim(ServerLevel level, Path out, Runnable done) {
      this.level = level;
      this.out = out;
      this.done = done;
      this.player = FakePlayerFactory.getMinecraft(level);
      this.player.setData(SoloLeveling.DATA, new PlayerData());
      this.real = false;
   }

   private MageSim(ServerPlayer player, Path out, Runnable done) {
      this.level = player.serverLevel();
      this.out = out;
      this.done = done;
      this.player = player;
      this.real = true;
   }

   // ---- in the whole pack

   private static boolean over;

   /** The same measuring with the hunter who plays, for a few spells, in a saved world of the whole pack (client.GateWorldShots, "mage"). */
   public static void pack(ServerPlayer player) {
      over = false;
      MageSim sim = new MageSim(player, player.getServer().getServerDirectory().resolve("mage-pack.md"), () -> over = true);
      sim.only = Set.of("wizards:arcane_explosion", "sgexpansion:static_dart", "sgexpansion:skybreak", "wizards:fire_hydra", "wizards:frost_blizzard", "wizards:arcane_barrage",
         "wizards:frost_elemental");
      bare(player);
      sim.start();
   }

   public static boolean packOver(ServerPlayer player) {
      return over;
   }

   /** Nothing worn, nothing in the bag, no charms, no effects. */
   private static void bare(ServerPlayer player) {
      player.getInventory().clearContent();
      player.removeAllEffects();
      player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
      if (net.neoforged.fml.ModList.get().isLoaded("curios")) {
         player.getServer().getCommands().performPrefixedCommand(player.getServer().createCommandSourceStack(), "curios clear " + player.getScoreboardName());
      }
   }

   // ---- against a gate's Lord

   private static MageSim fighter;
   private static final List<String> BAR = List.of("sgexpansion:skybreak", "wizards:arcane_barrage", "wizards:arcane_explosion", "sgexpansion:thunderclap", "sgexpansion:forked_arc",
      "wizards:arcane_beam", "sgexpansion:static_dart");
   private final Map<String, Integer> casts = new java.util.TreeMap<>();
   private final Map<String, Integer> ready = new HashMap<>();
   private Spells.Spell now;
   private int clock, until, begun;

   /** This hunter is the bench's Mage from now on: level 100, 100 Intelligence, a Skyforged staff, no robes. */
   static void enter(ServerPlayer player) {
      bare(player);
      fighter = new MageSim(player, null, () -> {
      });
      fighter.staves.put(Element.ARCANE, fighter.staff(METALS.get(Element.ARCANE)));
      fighter.arm(Element.ARCANE);
      for (Skills.Skill skill : new Skills.Skill[]{Skills.Skill.ARCANE_LANCE, Skills.Skill.LAST_WORD}) {
         Sys.data(player).num("skill." + skill.id() + ".lvl", Skills.MAX_LEVEL - 1);
      }
      fighter.hold(BAR.stream().map(ResourceLocation::parse).toArray(ResourceLocation[]::new));
   }

   /** One tick against this creature: the strongest that is ready and paid for, each with its own casting time. {@code skills}: Arcane Lance between the spells. */
   static void fight(LivingEntity foe, boolean skills) {
      fighter.turn(foe, skills);
   }

   static String told() {
      return fighter.casts.toString();
   }

   private void turn(LivingEntity foe, boolean skills) {
      this.clock++;
      this.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, foe.getBoundingBox().getCenter());
      this.player.setYHeadRot(this.player.getYRot());
      if (this.now != null) {
         int gone = this.clock - this.begun, whole = Math.max(1, Math.round(this.now.cast() * 20.0F));
         ResourceLocation id = ResourceLocation.parse(this.now.id());
         if (this.now.channel()) {
            int every = Math.max(1, whole / this.now.ticks());
            if (gone % every == 0 && gone <= every * this.now.ticks()) {
               this.perform(id, "CHANNEL", gone / (float)(every * this.now.ticks()), foe);
            }
         }
         if (gone >= whole) {
            this.perform(id, "RELEASE", 1.0F, foe);
            this.casts.merge(this.now.id(), 1, Integer::sum);
            this.ready.put(this.now.id(), this.clock + Math.round(this.now.cooldown() * 20.0F));
            this.now = null;
            this.until = this.clock + 4;
         }
         return;
      }
      if (this.clock < this.until) {
         return;
      }
      if (skills && Skills.cast(this.player, Skills.Skill.ARCANE_LANCE)) {
         this.casts.merge("arcane_lance", 1, Integer::sum);
         this.until = this.clock + 10;
         return;
      }
      for (String id : BAR) {
         Spells.Spell spell = Spells.get(ResourceLocation.parse(id));
         if (spell != null && this.ready.getOrDefault(id, 0) <= this.clock && this.attempt(ResourceLocation.parse(id))) {
            this.now = spell;
            this.begun = this.clock;
            return;
         }
      }
      this.casts.merge("ticks with nothing ready or no mana", 1, Integer::sum);
   }

   /** What stands behind a blow, for the report: its amount, and whose it was. */
   private final Map<String, Integer> kinds = new java.util.TreeMap<>();

   void start() {
      for (int i = -2; i <= 2; i++) {
         for (int k = -2; k <= 2; k++) {
            this.level.setChunkForced(CHUNK + i, CHUNK + k, true);
            this.level.getChunk(CHUNK + i, CHUNK + k);
         }
      }
      for (int x = -14; x <= 14; x++) {
         for (int z = -14; z <= 20; z++) {
            this.level.setBlockAndUpdate(new BlockPos(CHUNK * 16 + 8 + x, FLOOR_Y, CHUNK * 16 + 8 + z), Blocks.STONE.defaultBlockState());
         }
      }
      this.level.setDayTime(18000L);
      // a summon looks for its caster among the players of its world, and its bolts for him by his number: he must be in it as a real one is
      if (!this.real) {
         this.level.addNewPlayer(this.player);
      }
      this.level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, this.level.getServer());
      METALS.forEach((element, metal) -> this.staves.put(element, this.staff(metal)));
      for (Spells.Spell spell : Spells.all()) {
         if (spell.pays() && (this.only.isEmpty() || this.only.contains(spell.id()))) {
            this.measure(spell);
         }
      }
      if (!this.real) {
         this.rules();
      }
      this.skill(Skills.Skill.ARCANE_LANCE, 14000, 40);
      this.skill(Skills.Skill.RIMEBIND, 15000, 40);
      this.skill(Skills.Skill.EMBER_FIELD, 24000, 200);
      this.skill(Skills.Skill.LAST_WORD, 15000, 40);
      Map<Element, String> quick = new LinkedHashMap<>();
      quick.put(Element.FIRE, "wizards:fire_scorch");
      quick.put(Element.FROST, "wizards:frost_shard");
      quick.put(Element.ARCANE, "wizards:arcane_bolt");
      quick.put(Element.LIGHTNING, "sgexpansion:static_dart");
      if (!this.real) quick.forEach((a, first) -> quick.forEach((b, second) -> {
         if (a.ordinal() < b.ordinal()) {
            this.pair(a, first, b, second);
         }
      }));
      this.steps.add(this::write);
      NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Post.class, this::onDamage);
      NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, this::onTick);
      if (!this.real) {
         this.level.getServer().tickRateManager().requestGameToSprint(200_000);
      }
   }

   private void onTick(ServerTickEvent.Post event) {
      if (!this.kept) {
         this.dummies.forEach(z -> z.setData(Mobs.POSTURE, 0));
      }
      if (this.step >= this.steps.size() || this.wait-- > 0) {
         return;
      }
      this.wait = 0;
      try {
         this.steps.get(this.step++).run();
      } catch (Throwable t) {
         LOG.error("[magesim] step {} failed", this.step - 1, t);
      }
   }

   private void onDamage(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof Vindicator z && this.dummies.contains(z)) {
         this.taken.merge(z.getId(), (double)event.getNewDamage(), Double::sum);
         this.blows.merge(z.getId(), 1, Integer::sum);
         Entity by = event.getSource().getDirectEntity(), of = event.getSource().getEntity();
         this.kinds.merge(Math.round(event.getNewDamage()) + " " + event.getSource().getMsgId() + " by " + (by == null ? "nothing" : BuiltInRegistries.ENTITY_TYPE.getKey(by.getType()).getPath())
            + (of == this.player ? "" : ", not the hunter's"), 1, Integer::sum);
         z.setHealth(z.getMaxHealth());
      }
   }

   // ---- the hunter, the staff, the creature

   private ItemStack staff(String metal) {
      ItemStack rod = GearBalance.craft(this.level, "a rod", GearBalance.item("silentgear:rod_blueprint"), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_INGOT));
      ItemStack head = GearBalance.craft(this.level, "a staff's head", GearBalance.item("sgexpansion:staff_blueprint"), GearBalance.item(metal), GearBalance.item(metal), rod);
      LOG.info("[magesim] a staff of {}: {}, bolt {}", metal, head, StaffPower.class.getSimpleName());
      return head;
   }

   private PlayerData hunter(Element element) {
      PlayerData data = this.arm(element);
      double x = CHUNK * 16 + 8.5, y = FLOOR_Y + 1.0, z = CHUNK * 16 + 8.5;
      if (this.real) {
         this.player.teleportTo(this.level, x, y, z, 0.0F, 6.0F);
      } else {
         this.player.moveTo(x, y, z, 0.0F, 6.0F);
      }
      this.player.setYHeadRot(0.0F);
      this.player.setDeltaMovement(Vec3.ZERO);
      this.rested();
      return data;
   }

   private PlayerData arm(Element element) {
      PlayerData data = Sys.data(this.player);
      for (String key : List.copyOf(data.extra.getAllKeys())) {
         if (!key.startsWith("sgate.")) {
            data.extra.remove(key);
         }
      }
      Sys.setLevel(this.player, 100);
      java.util.Arrays.fill(data.stats, 0);
      data.stats[Stat.INTELLIGENCE.ordinal()] = 100;
      // a hunter's level only counts for the points spent, so the rest goes where it does nothing for spells
      for (Stat stat : new Stat[]{Stat.VITALITY, Stat.STRENGTH, Stat.AGILITY, Stat.PERCEPTION}) {
         while (Sys.spent(data) < Sys.pointsAt(100) && data.stats[stat.ordinal()] < Stat.MAX_RANK) {
            data.stats[stat.ordinal()]++;
         }
      }
      data.points = 0;
      Jobs.grant(this.player, Jobs.Job.MAGE);
      ItemStack old = this.player.getMainHandItem();
      old.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, modifier) -> {
         AttributeInstance instance = this.player.getAttribute(attribute);
         if (instance != null) {
            instance.removeModifier(modifier.id());
         }
      });
      ItemStack staff = this.staves.getOrDefault(element, this.staves.get(Element.HOLY)).copy();
      this.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, staff);
      // a fake hunter never ticks, so the staff's own modifiers are put on by hand
      staff.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, modifier) -> {
         AttributeInstance instance = this.player.getAttribute(attribute);
         if (instance != null) {
            instance.addOrUpdateTransientModifier(modifier);
         }
      });
      Sys.applyAttributes(this.player);
      // no critical hits
      BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("spell_power:critical_chance")).map(this.player::getAttribute).ifPresent(a -> a.setBaseValue(0.0));
      this.player.removeAllEffects();
      data.mana = Sys.maxMana(data);
      this.player.setHealth(this.player.getMaxHealth());
      return data;
   }

   /** A fake hunter never ticks, so its spells would never be ready again; and quick spells share one cooldown. */
   private void rested() {
      try {
         Object cooldowns = Class.forName("net.spell_engine.internals.casting.SpellCaster$Player").getMethod("getCooldownManager").invoke(this.player);
         Field entries = cooldowns.getClass().getDeclaredField("entries");
         entries.setAccessible(true);
         ((Map<?, ?>)entries.get(cooldowns)).clear();
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private Vindicator dummy(double dx, double dz) {
      Vindicator z = EntityType.VINDICATOR.create(this.level);
      z.setPos(this.player.getX() + dx, this.player.getY(), this.player.getZ() + dz);
      z.setNoAi(true);
      z.setPersistenceRequired();
      this.level.addFreshEntity(z);
      Mobs.setLevel(z, 100);
      z.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(
         ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "balance_tank"), 1000.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      z.setHealth(z.getMaxHealth());
      this.dummies.add(z);
      return z;
   }

   private void clear() {
      this.dummies.forEach(Entity::discard);
      this.dummies.clear();
      this.taken.clear();
      this.blows.clear();
      this.kinds.clear();
      this.level.getEntities((Entity)null, this.player.getBoundingBox().inflate(40.0), e -> !(e instanceof Player)).forEach(Entity::discard);
   }

   private double power(Element element) {
      String school = element == Element.HOLY ? "healing" : element.name().toLowerCase(Locale.ROOT);
      return BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.fromNamespaceAndPath("spell_power", school)).map(a -> this.player.getAttributeValue(a)).orElse(0.0);
   }

   // ---- one spell

   private void measure(Spells.Spell spell) {
      ResourceLocation id = ResourceLocation.parse(spell.id());
      int watch = Math.round(Math.max(3.0F, Set.of("wizards:frost_elemental", "wizards:fire_hydra", "wizards:arcane_barrage").contains(spell.id()) ? 34.0F : 5.0F) * 20.0F);
      this.steps.add(() -> {
         this.clear();
         this.hunter(spell.element());
         this.dummy(0.0, 3.0);
         this.hold(id);
         this.manaBefore = Sys.data(this.player).mana;
      });
      this.cast(spell, id);
      this.steps.add(() -> this.wait = watch);
      this.steps.add(() -> {
         double hurt = this.taken.values().stream().mapToDouble(d -> d).sum();
         int hits = this.blows.values().stream().mapToInt(i -> i).sum();
         double power = this.power(spell.element());
         if (hurt > 0.0 && spell.cooldown() >= MageNumbers.SHORT_FROM && (hurt < MageNumbers.SHORT || hurt > MageNumbers.LONG)) {
            this.outside.add(String.format(Locale.ROOT, "| %s | %.0f | %.0f |", spell.id(), hurt, spell.aim()));
         }
         LOG.info("[magesim] {}: {} in {} hits, power {}: {}", spell.id(), Math.round(hurt), hits, power, this.kinds);
         double bench = power <= 0.0 ? 0.0 : hurt * 69.3 / power;
         this.lines.add(String.format(Locale.ROOT, "| %s | %s | %s | %.1f s | %.0f s | %.0f | %.1f | %d | **%.0f** | %.0f | %.0f | %s |", spell.id(), spell.element().name().toLowerCase(Locale.ROOT),
            spell.channel() ? "held" : "cast", spell.cast(), spell.cooldown(), this.manaBefore - Sys.data(this.player).mana, power, hits, hurt, bench, spell.aim(),
            hurt <= 0.0 ? "nothing landed here" : String.format(Locale.ROOT, "%+.0f%%", 100.0 * (bench / spell.aim() - 1.0))));
      });
   }

   private void cast(Spells.Spell spell, ResourceLocation id) {
      if (spell.channel()) {
         int every = Math.max(1, Math.round(spell.cast() * 20.0F / spell.ticks()));
         for (int i = 1; i <= spell.ticks(); i++) {
            float progress = i / (float)spell.ticks();
            this.steps.add(() -> {
               this.perform(id, "CHANNEL", progress);
               this.wait = every - 1;
            });
         }
      }
      this.steps.add(() -> this.perform(id, "RELEASE", 1.0F));
   }

   // ---- Spell Engine and the gear mod

   private Holder<?> holder(ResourceLocation id) throws ReflectiveOperationException {
      @SuppressWarnings("unchecked")
      ResourceKey<Registry<Object>> key = (ResourceKey<Registry<Object>>)Class.forName("net.spell_engine.api.spell.registry.SpellRegistry").getField("KEY").get(null);
      return this.level.registryAccess().registryOrThrow(key).getHolder(id).orElseThrow();
   }

   /** Puts the spells into the staff in hand and tells Spell Engine. */
   private void hold(ResourceLocation... ids) {
      try {
         Method write = Class.forName("com.sgexpansion.SpellEngineLink").getDeclaredMethod("write", ItemStack.class, List.class, int.class);
         write.setAccessible(true);
         write.invoke(null, this.player.getMainHandItem(), List.of(ids), 8);
         Class<?> source = Class.forName("net.spell_engine.internals.container.SpellContainerSource");
         Field hand = source.getField("MAIN_HAND");
         for (Method m : source.getMethods()) {
            if (m.getName().equals("setDirty") && m.getParameterCount() == 2 && m.getParameterTypes()[1].isInstance(hand.get(null))) {
               m.invoke(null, this.player, hand.get(null));
            }
         }
         source.getMethod("update", Player.class).invoke(null, this.player);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private void perform(ResourceLocation id, String action, float progress) {
      this.perform(id, action, progress, this.dummies.get(0));
   }

   private void perform(ResourceLocation id, String action, float progress, Entity target) {
      try {
         Class<?> found = Class.forName("net.spell_engine.internals.target.SpellTarget$SearchResult");
         Class<?> actions = Class.forName("net.spell_engine.internals.casting.SpellCast$Action");
         Object at = found.getConstructor(List.class, Vec3.class).newInstance(List.of(target), target.position());
         for (Method m : Class.forName("net.spell_engine.internals.SpellExecution").getMethods()) {
            if (m.getName().equals("performSpell")) {
               m.invoke(null, this.level, this.player, this.holder(id), at, actions.getField(action).get(null), progress);
               return;
            }
         }
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(id + " " + action, e);
      }
   }

   // ---- the skills and the marks

   private void skill(Skills.Skill skill, int aim, int watch) {
      this.steps.add(() -> {
         this.clear();
         PlayerData data = this.hunter(Element.ARCANE);
         data.num("skill." + skill.id() + ".lvl", Skills.MAX_LEVEL - 1);
         MoreSkills.reset();
         Vindicator z = this.dummy(0.0, 4.0);
         this.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, z.getBoundingBox().getCenter());
         this.player.setYHeadRot(this.player.getYRot());
         this.manaBefore = data.mana;
         boolean cast = Skills.cast(this.player, skill);
         float paid = this.manaBefore - data.mana;
         this.wait = watch;
         this.steps.add(this.step, () -> {
            double hurt = this.taken.values().stream().mapToDouble(d -> d).sum();
            this.skills.add(String.format(Locale.ROOT, "| %s | %.0f | %.1f | **%.0f** | %d | %s |", skill.id(), paid, StaffPower.of(this.player), hurt, aim,
               !cast ? "not cast" : String.format(Locale.ROOT, "%+.0f%%", 100.0 * (hurt / aim - 1.0))));
         });
      });
   }

   /** Cooldown spells (8 s and more) that landed for less than {@link MageNumbers#SHORT} or more than {@link MageNumbers#LONG}. */
   private static final String RANGE = String.format(java.util.Locale.ROOT, "%,.0f to %,.0f", MageNumbers.SHORT, MageNumbers.LONG);
   private final List<String> outside = new ArrayList<>();
   private final List<String> rules = new ArrayList<>();

   private void rule(String name, boolean ok, Object got) {
      this.rules.add("| " + name + " | " + (ok ? "yes" : "**NO**") + " | " + got + " |");
      LOG.info("[magesim] {} {} ({})", ok ? "PASS" : "FAIL", name, got);
   }

   private boolean attempt(ResourceLocation id) {
      try {
         Object attempt = Class.forName("net.spell_engine.internals.casting.SpellCasting").getMethod("attempt", Player.class, ItemStack.class, ResourceLocation.class)
            .invoke(null, this.player, this.player.getMainHandItem(), id);
         return (boolean)attempt.getClass().getMethod("isSuccess").invoke(attempt);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   /** What only shows with real spells from a real staff: mana refused, mastery and combo once a cast, posture. */
   private void rules() {
      ResourceLocation bolt = ResourceLocation.parse("wizards:arcane_bolt"), beam = ResourceLocation.parse("wizards:arcane_beam");
      this.steps.add(() -> {
         this.clear();
         PlayerData data = this.hunter(Element.ARCANE);
         this.dummy(0.0, 3.0);
         this.hold(bolt, beam);
         this.rule("a staff is a staff to mastery", Mastery.of(this.player.getMainHandItem()) == Mastery.Weapon.STAFF, this.player.getMainHandItem());
         this.rule("a spell in the staff may be cast with no book and no rune", this.attempt(bolt), "arcane bolt");
         data.mana = 39.0F;
         this.rule("with 39 mana a spell of 40 is refused", !this.attempt(bolt), data.mana);
         this.perform(bolt, "RELEASE", 1.0F);
         this.rule("and costs nothing", data.mana == 39.0F, data.mana);
         data.mana = 40.0F;
         this.perform(bolt, "RELEASE", 1.0F);
         this.rule("with 40 it goes, and the mana is gone", data.mana == 0.0F, data.mana);
         this.wait = 30;
      });
      this.steps.add(() -> {
         PlayerData data = Sys.data(this.player);
         this.rule("a spell that lands trains the staff", Mastery.xp(data, Mastery.Weapon.STAFF) > 0, Mastery.xp(data, Mastery.Weapon.STAFF));
         this.rule("a spell leaves its mark", Mage.marked(this.dummies.get(0)) == Element.ARCANE, Mage.marked(this.dummies.get(0)));
         data.mana = Sys.maxMana(data);
         this.wait = 60;
      });
      for (String heal : List.of("paladins:heal", "paladins:flash_heal")) {
         this.steps.add(() -> {
            this.clear();
            PlayerData data = this.hunter(Element.HOLY);
            this.dummy(0.0, 3.0);
            ResourceLocation id = ResourceLocation.parse(heal);
            this.hold(id);
            this.player.setHealth(1.0F);
            float mana = data.mana;
            this.perform(id, "RELEASE", 1.0F, this.player);
            this.rule(heal + " heals its caster and costs mana", this.player.getHealth() > 1.0F && data.mana < mana, "health " + this.player.getHealth() + ", mana paid " + (mana - data.mana));
         });
      }
      this.steps.add(() -> {
         this.clear();
         this.hunter(Element.ARCANE);
         this.dummy(0.0, 3.0);
         this.hold(bolt, beam);
      });
      // the combo runs out
      this.steps.add(() -> this.wait = 200);
      Spells.Spell held = Spells.get(beam);
      if (held != null) {
         this.steps.add(() -> this.kept = true);
         this.cast(held, beam);
         this.steps.add(() -> {
            float posture = Combat.posture(this.dummies.get(0)), most = Combat.maxPosture(this.dummies.get(0));
            this.rule("a beam of " + held.ticks() + " ticks is one step of the combo", Mastery.combo(this.player) == 1, Mastery.combo(this.player));
            this.rule("and takes a fifth of the posture, which stays while it lands", Math.abs(posture - most * MageNumbers.POSTURE) < 0.01F, posture + " of " + most);
            this.kept = false;
         });
      }
   }

   /** Posture is left standing while this is on. */
   private boolean kept;

   /** The first element's spell at the creature, then the second's: what the second alone does, and what the mark adds, on it and on one beside it. */
   private void pair(Element a, String first, Element b, String second) {
      double[] alone = new double[1];
      ResourceLocation one = ResourceLocation.parse(first), two = ResourceLocation.parse(second);
      for (boolean marked : new boolean[]{false, true}) {
         this.steps.add(() -> {
            this.clear();
            this.hunter(Element.HOLY);
            this.dummy(0.0, 3.0);
            this.dummy(2.0, 4.0);
            this.hold(one, two);
            if (marked) {
               Mage.mark(this.dummies.get(0), a);
            }
            this.perform(two, "RELEASE", 1.0F);
            this.wait = 40;
         });
         this.steps.add(() -> {
            double hurt = this.taken.getOrDefault(this.dummies.get(0).getId(), 0.0);
            if (!marked) {
               alone[0] = hurt;
            } else {
               this.marks.add(String.format(Locale.ROOT, "| %s then %s | %s | %.0f | %.0f | %.0f | %s |", a.name().toLowerCase(Locale.ROOT), b.name().toLowerCase(Locale.ROOT),
                  Mage.Pair.of(a, b).name().toLowerCase(Locale.ROOT), alone[0], hurt - alone[0], this.taken.getOrDefault(this.dummies.get(1).getId(), 0.0),
                  Mage.marked(this.dummies.get(1)) == null ? "" : "marked"));
            }
         });
      }
   }

   // ---- the report

   private void write() {
      StringBuilder s = new StringBuilder("# The Mage's damage, measured\n\nWritten by `gradle --offline -PwithSpells runMageServer` (MageSim). A level 100 Mage, 100 Intelligence, no robes, "
         + "no runes, no critical hits, no combo, a plain staff of the spell's own element (Skyforged, Emberheart, Leviathan, Equilibrium for holy), every stat point spent, one level 100 vindicator 3 blocks away. "
         + "\"Measured\" is the whole cast on that one creature. \"On the bench\" is the same with the bench's 69.3 spell power, to compare with the aim in MageNumbers. The aim is before the Mage's last factor (`MageNumbers.DAMAGE`, 0.9), so a spell on its aim reads -10%.\n\n"
         + "| Spell | School | Kind | Time | Cooldown | Mana paid | Spell power | Hits | Measured | On the bench | Aim | Off by |\n|---|---|---|---|---|---|---|---|---|---|---|---|\n");
      this.lines.forEach(l -> s.append(l).append('\n'));
      s.append("\n## Cooldown spells outside " + RANGE + "\n\nThe owner tunes these while playing. Everything is in `src/main/java/com/sololeveling/MageNumbers.java`: `SHORT` and `LONG` move all cooldown spells, "
         + "`QUICK` and `QUICK_SLOW` the quick ones. For one spell alone, set its line in `LANDED` (add one if it has none): half the number there makes the spell twice as strong. "
         + "`BENCH` stands for 69.3 spell power; a staff with more hits harder in proportion. Judgement is a blow with a weapon, not magic: its damage follows the weapon in hand.\n\n"
         + "| Spell | Measured | Aim |\n|---|---|---|\n");
      this.outside.forEach(l -> s.append(l).append('\n'));
      s.append("\n## Rules checked on real spells\n\n| Rule | Holds | Seen |\n|---|---|---|\n");
      this.rules.forEach(l -> s.append(l).append('\n'));
      s.append("\n## The Mage's skills (skill level 10, Skyforged staff)\n\n| Skill | Mana paid | Staff power | Measured | Aim | Off by |\n|---|---|---|---|---|---|\n");
      this.skills.forEach(l -> s.append(l).append('\n'));
      s.append("\n## Element marks (quick spells, Equilibrium staff)\n\n| Mark, then spell | What it does | Spell alone | Mark adds on the target | On a creature 2 blocks beside | Its mark |\n|---|---|---|---|---|---|\n");
      this.marks.forEach(l -> s.append(l).append('\n'));
      try {
         Files.createDirectories(this.out.getParent());
         Files.writeString(this.out, s.toString());
         LOG.info("[magesim] written to {}", this.out);
      } catch (java.io.IOException e) {
         LOG.error("[magesim] could not write", e);
      }
      this.clear();
      this.done.run();
   }
}
