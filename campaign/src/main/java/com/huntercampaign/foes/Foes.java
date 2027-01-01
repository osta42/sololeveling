package com.huntercampaign.foes;

import com.huntercampaign.Campaign;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import com.sololeveling.Mobs;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Ruddock's people, and what holds for all their fights: who is made how, where a fallen hunter wakes, what it pays, and
 * what the story is told. Public interface in docs/campaign/FOES.md.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Foes {
   /** Every foe in a loaded chunk. */
   static final Set<Foe> LIVE = Collections.newSetFromMap(new WeakHashMap<>());
   private static final Map<String, DeferredHolder<EntityType<?>, ? extends EntityType<? extends Foe>>> KINDS = new HashMap<>();
   static final Map<String, String> NAMES = Map.of("toll_sword", "Toll man", "toll_shield", "Toll man with a door", "toll_waiter", "Patient toll man", "toll_cold", "Toll man with a cold", "toll_overseer", "The overseer",
      "weigher", "The Weigher");
   /** The level each stands at when nobody asks for another: the three of the road, then the Pit's. */
   private static final Map<String, Integer> LEVELS = Map.of("toll_sword", 2, "toll_shield", 2, "toll_waiter", 3, "toll_cold", 4, "toll_overseer", 7, "weigher", 9);

   public static final DeferredHolder<EntityType<?>, EntityType<TollMan>> SWORD = man("toll_sword", TollMan.SWORD), SHIELD = man("toll_shield", TollMan.SHIELD), WAITER = man("toll_waiter", TollMan.WAITER),
      OVERSEER = man("toll_overseer", TollMan.OVERSEER);
   public static final DeferredHolder<EntityType<?>, EntityType<Cold>> COLD = kept("toll_cold", EntityType.Builder.<Cold>of(Cold::new, MobCategory.MISC).sized(0.6F, 1.85F).eyeHeight(1.64F));
   public static final DeferredHolder<EntityType<?>, EntityType<Weigher>> WEIGHER = kept("weigher", EntityType.Builder.<Weigher>of(Weigher::new, MobCategory.MISC).sized(1.2F, 2.75F).eyeHeight(2.45F));

   /** The plain bodies in the shed. */
   public static final DeferredHolder<EntityType<?>, EntityType<Captive>> CAPTIVE = Campaign.TYPES.register("pit_captive",
      () -> EntityType.Builder.<Captive>of(Captive::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(10).updateInterval(2).build("pit_captive"));

   private static final Map<String, Consumer<ServerPlayer>> WON = new HashMap<>();
   private static final Map<UUID, Integer> LAST_BLOW = new HashMap<>();
   private static final Map<UUID, Foe> LAST_FOE = new HashMap<>();

   private Foes() {
   }

   private static DeferredHolder<EntityType<?>, EntityType<TollMan>> man(String name, int kind) {
      return kept(name, EntityType.Builder.<TollMan>of((type, level) -> new TollMan(type, level, kind), MobCategory.MISC).sized(0.6F, 1.85F).eyeHeight(1.64F));
   }

   private static <T extends Foe> DeferredHolder<EntityType<?>, EntityType<T>> kept(String name, EntityType.Builder<T> made) {
      DeferredHolder<EntityType<?>, EntityType<T>> one = Campaign.TYPES.register(name, () -> made.clientTrackingRange(10).updateInterval(1).build(name));
      KINDS.put(name, one);
      return one;
   }

   public static void init(IEventBus bus) {
      // before Solo Leveling rolls its random affixes (it listens late): nobody of the story gets one, or a boss could heal faster than it is hurt
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, (net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) -> {
         if (!event.getLevel().isClientSide() && event.getEntity() instanceof net.minecraft.world.entity.Mob mob && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals("hunter_campaign")) {
            plain(mob);
         }
      });
      // the story's creatures strike for a share of the hunter's health: Solo Leveling's wounds, which hurt by a fixed number, would come on top and kill
      boolean[] had = new boolean[1];
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, (LivingDamageEvent.Post event) -> {
         if (ours(event)) {
            had[0] = wounded((ServerPlayer)event.getEntity());
         }
      });
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (LivingDamageEvent.Post event) -> {
         if (ours(event) && !had[0] && wounded((ServerPlayer)event.getEntity())) {
            com.sololeveling.Wounds.heal((ServerPlayer)event.getEntity());
            ((ServerPlayer)event.getEntity()).displayClientMessage(Component.empty(), true); // nor its name on the screen
         }
      });
      bus.addListener((EntityAttributeCreationEvent event) -> {
         event.put(SWORD.get(), TollMan.attributes(14.0, 0.25).build());
         event.put(SHIELD.get(), TollMan.attributes(12.0, 0.23).build());
         event.put(WAITER.get(), TollMan.attributes(12.0, 0.28).build());
         event.put(OVERSEER.get(), TollMan.attributes(10.0, 0.25).build());
         event.put(COLD.get(), TollMan.attributes(11.0, 0.24).build());
         event.put(WEIGHER.get(), Weigher.attributes().build());
         event.put(CAPTIVE.get(), net.minecraft.world.entity.PathfinderMob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.28).add(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT, 1.1).build());
      });
      Talk.ACTS.put("foes.", Foes::told);
   }

   // ---------------------------------------------------------------- making them

   /** Stands there and does nothing until it is given a fight, or struck. */
   public static Mob make(ServerLevel level, String kind, Spots.Spot spot) {
      return make(level, kind, spot, LEVELS.getOrDefault(kind, 2));
   }

   public static Mob make(ServerLevel level, String kind, Spots.Spot spot, int strong) {
      var type = KINDS.get(kind);
      if (type == null) {
         throw new IllegalArgumentException("no foe of the kind " + kind);
      }
      Foe one = type.get().create(level);
      one.moveTo(spot.at().x, spot.at().y, spot.at().z, spot.yaw(), 0.0F);
      one.face(spot.yaw());
      one.home = spot.at();
      one.homeYaw = spot.yaw();
      if (kind.equals("toll_cold")) {
         one.group = "cold";
      } else if (kind.equals("weigher")) {
         one.group = "weigher";
      }
      plain(one);
      level.addFreshEntity(one);
      Mobs.setLevel(one, strong);
      LIVE.add(one);
      return one;
   }

   /** One of the story's own has struck a hunter. */
   private static boolean ours(LivingDamageEvent.Post event) {
      return event.getEntity() instanceof ServerPlayer && event.getSource().getEntity() instanceof Mob mob && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals(Campaign.MODID);
   }

   static boolean wounded(ServerPlayer hunter) {
      for (com.sololeveling.Wounds.Kind kind : com.sololeveling.Wounds.Kind.values()) {
         if (com.sololeveling.Wounds.stacks(hunter, kind) > 0) {
            return true;
         }
      }
      return false;
   }

   /** No affixes rolled on the story's own. */
   @SuppressWarnings("unchecked")
   private static void plain(net.minecraft.world.entity.Mob one) {
      var mask = NeoForgeRegistries.ATTACHMENT_TYPES.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("solo_leveling", "affixes"));
      if (mask != null) {
         one.setData((net.neoforged.neoforge.attachment.AttachmentType<Integer>)mask, 1 << 30);
      }
   }

   static String kind(Foe one) {
      return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(one.getType()).getPath();
   }

   // ---------------------------------------------------------------- the fights

   /** What the story does when a fight is over: "road", "weigher", "overseer". Set it in an init; it must not hang on anything that is not saved. */
   public static void onWon(String fight, Consumer<ServerPlayer> then) {
      WON.put(fight, then);
   }

   /**
    * Scene 2: the three of the road, one after the other. They come from road.tollmen.1 to .3; a fallen hunter wakes at
    * {@code wake} (behind the wheel). Over, it calls {@link #onWon} "road", or ends the step "tollmen" if nobody asked.
    */
   public static List<Mob> road(ServerPlayer hunter, Vec3 wake) {
      ServerLevel level = hunter.serverLevel();
      clear(hunter, "road");
      List<Mob> men = new ArrayList<>();
      String[] kinds = {"toll_sword", "toll_shield", "toll_waiter"};
      for (int i = 0; i < 3; i++) {
         Spots.Spot spot = Spots.get(level, "road.tollmen." + (i + 1));
         if (spot == null) {
            Campaign.LOG.warn("[foes] there is no road.tollmen.{}", i + 1);
            return men;
         }
         TollMan man = (TollMan)make(level, kinds[i], spot);
         man.belongTo(hunter, "road", i + 1);
         man.mode = Foe.TURN;
         men.add(man);
      }
      wake(hunter, "road", wake, "foe_road", "again");
      return men;
   }

   /** Scene 7: sets the man with the cold down at road.pitbend, or wherever asked. He does the rest himself. */
   public static Mob cold(ServerPlayer hunter, Spots.Spot spot) {
      clear(hunter, "cold");
      Cold man = (Cold)make(hunter.serverLevel(), "toll_cold", spot);
      man.belongTo(hunter, "cold", 0);
      man.flees = false;
      return man;
   }

   /** Scene 8: the Weigher at his place; he begins when the hunter comes near. In the Pit one wakes where the Pit says. */
   public static Mob weigher(ServerPlayer hunter, Spots.Spot spot) {
      clear(hunter, "weigher");
      Weigher he = (Weigher)make(hunter.serverLevel(), "weigher", spot);
      he.belongTo(hunter, "weigher", 0);
      if (Story.of(hunter).get("foes.wake").isEmpty()) {
         wake(hunter, "weigher", hunter.position(), "foe_pit", "again");
      }
      return he;
   }

   /** Takes away whoever is left of a fight, without anything happening. */
   public static void clear(ServerPlayer hunter, String group) {
      of(hunter, group).forEach(Foe::discard);
   }

   static List<Foe> of(ServerPlayer hunter, String group) {
      LIVE.removeIf(one -> one.isRemoved());
      return LIVE.stream().filter(one -> one.against(hunter) && one.group.equals(group)).toList();
   }

   /** Whether it is this one's turn: everybody before it in the same fight is beaten. */
   static boolean next(Foe one) {
      return LIVE.stream().noneMatch(other -> other != one && !other.isRemoved() && !other.beaten() && other.group.equals(one.group) && java.util.Objects.equals(other.hunter, one.hunter) && other.turn < one.turn);
   }

   /** Two at once do not strike at once: there is always time to answer the one before the other begins. */
   static boolean mayStrike(ServerPlayer hunter, Foe who) {
      int now = hunter.server.getTickCount();
      if (LAST_FOE.get(hunter.getUUID()) != who && now - LAST_BLOW.getOrDefault(hunter.getUUID(), -1000) < 30) {
         return false;
      }
      LAST_BLOW.put(hunter.getUUID(), now);
      LAST_FOE.put(hunter.getUUID(), who);
      return true;
   }

   static void beaten(ServerPlayer hunter, Foe one) {
      String kind = kind(one);
      switch (one.group) {
         case "road" -> {
            pay(hunter, ROAD_EACH);
            one.says(hunter, "foe_road", kind + "_down");
            if (of(hunter, "road").stream().allMatch(Foe::beaten)) {
               noWake(hunter, "road");
               won(hunter, "road", () -> Steps.done(hunter, "tollmen"));
            }
         }
         case "weigher" -> {
            pay(hunter, WEIGHER_XP);
            one.says(hunter, "foe_weigher", "down");
            noWake(hunter, "weigher");
            Story.of(hunter).set("foes.weigher", "beaten");
            freed(hunter, OTHERS);
            won(hunter, "weigher", () -> {
            });
         }
         case "pit" -> {
            if (kind.equals("toll_overseer")) {
               pay(hunter, OVERSEER_XP);
               Story.of(hunter).set("foes.overseer", "beaten");
               one.says(hunter, "foe_pit", "overseer_down");
               won(hunter, "overseer", () -> {
               });
            } else {
               pay(hunter, GUARD_EACH);
            }
         }
         default -> {
         }
      }
   }

   private static void won(ServerPlayer hunter, String fight, Runnable otherwise) {
      Consumer<ServerPlayer> then = WON.get(fight);
      if (then == null) {
         otherwise.run();
      } else {
         then.accept(hunter);
      }
   }

   // ---------------------------------------------------------------- the man with the cold

   static void cold(ServerPlayer hunter, Cold he, String way) {
      Story story = Story.of(hunter);
      if (!story.get("foes.cold").isEmpty()) {
         return;
      }
      story.set("foes.cold", way);
      story.set("foes.soup", "");
      noWake(hunter, "cold");
      pay(hunter, COLD_XP);
      switch (way) {
         case "friend" -> story.set("foes.drain", "known");
         case "sneaked" -> {
            give(hunter, keys());
            give(hunter, coat());
            hunter.serverLevel().playSound(null, hunter.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.6F, 1.6F);
            Talk.passing(hunter, "You", "foe_cold", "sneaked");
         }
         default -> {
            give(hunter, keys());
            he.says(hunter, "foe_cold", "beaten");
         }
      }
      won(hunter, "cold", () -> {
      });
   }

   private static void told(ServerPlayer hunter, String act) {
      Cold he = (Cold)of(hunter, "cold").stream().findFirst().orElse(null);
      switch (act) {
         case "foes.cold.soup" -> {
            int slot = soup(hunter);
            if (slot >= 0) {
               hunter.getInventory().getItem(slot).shrink(1);
               give(hunter, new ItemStack(Items.BOWL));
            }
            if (he != null) {
               cold(hunter, he, "friend");
            }
         }
         case "foes.cold.friend" -> {
            if (he != null) {
               cold(hunter, he, "friend");
            }
         }
         case "foes.cold.fight" -> {
            if (he != null) {
               he.begin(hunter);
            }
         }
         case "foes.shed.go" -> Shed.go(hunter);
         case "foes.shed.wait" -> Shed.stay(hunter);
         default -> Campaign.LOG.warn("[foes] a talk wants {}", act);
      }
   }

   /** Where in the hunter's bag there is soup; -1 if nowhere. */
   static int soup(ServerPlayer hunter) {
      var bag = hunter.getInventory();
      for (int i = 0; i < bag.getContainerSize(); i++) {
         ItemStack one = bag.getItem(i);
         if (one.is(Items.MUSHROOM_STEW) || one.is(Items.BEETROOT_SOUP) || one.is(Items.RABBIT_STEW) || one.is(Items.SUSPICIOUS_STEW)) {
            return i;
         }
      }
      return -1;
   }

   private static void give(ServerPlayer hunter, ItemStack what) {
      if (!hunter.getInventory().add(what)) {
         hunter.drop(what, false);
      }
   }

   private static ItemStack named(ItemStack what, String tag, String key, String name, String lore) {
      what.set(DataComponents.ITEM_NAME, Component.translatableWithFallback(key, name));
      what.set(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(List.of(Component.translatableWithFallback(key + ".lore", lore))));
      CompoundTag mark = new CompoundTag();
      mark.putBoolean(tag, true);
      what.set(DataComponents.CUSTOM_DATA, CustomData.of(mark));
      return what;
   }

   static ItemStack keys() {
      return named(new ItemStack(Items.TRIPWIRE_HOOK), "foes_keys", "campaign.foes.keys", "The toll men's keys", "Opens the chains in the Toll Pit without a sound.");
   }

   static ItemStack coat() {
      ItemStack coat = named(new ItemStack(Items.LEATHER_CHESTPLATE), "foes_coat", "campaign.foes.coat", "Toll man's coat", "While you wear it, guards look twice before they shout.");
      coat.set(DataComponents.DYED_COLOR, new DyedItemColor(0x3A4450, false));
      return coat;
   }

   private static boolean marked(ItemStack what, String tag) {
      CustomData data = what.get(DataComponents.CUSTOM_DATA);
      return data != null && data.contains(tag);
   }

   static boolean hasKeys(ServerPlayer hunter) {
      var bag = hunter.getInventory();
      for (int i = 0; i < bag.getContainerSize(); i++) {
         if (marked(bag.getItem(i), "foes_keys")) {
            return true;
         }
      }
      return false;
   }

   static boolean inCoat(ServerPlayer hunter) {
      return marked(hunter.getItemBySlot(EquipmentSlot.CHEST), "foes_coat");
   }

   // ---------------------------------------------------------------- where a fallen hunter wakes

   /**
    * From now on the hunter does not die near here: falling, they wake at {@code at}, whole, and somebody says a line (a
    * talk's passing lines). Kept with the story; {@code fight} names whose it is, and a later one takes its place.
    */
   public static void wake(ServerPlayer hunter, String fight, Vec3 at, String talk, String occasion) {
      Story.of(hunter).set("foes.wake", fight + ";" + at.x + ";" + at.y + ";" + at.z + ";" + talk + ";" + occasion);
   }

   /** Falling is dying again, if this fight was the one that said otherwise. */
   public static void noWake(ServerPlayer hunter, String fight) {
      if (Story.of(hunter).get("foes.wake").startsWith(fight + ";")) {
         Story.of(hunter).set("foes.wake", "");
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer one) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      String[] how = Story.of(one).get("foes.wake").split(";");
      if (how.length != 6) {
         return;
      }
      Vec3 at = new Vec3(Double.parseDouble(how[1]), Double.parseDouble(how[2]), Double.parseDouble(how[3]));
      if (one.level().dimension() != Level.OVERWORLD || one.position().distanceToSqr(at) > 160.0 * 160.0) {
         return; // somewhere else altogether
      }
      event.setCanceled(true);
      one.setHealth(one.getMaxHealth());
      one.removeAllEffects();
      one.clearFire();
      one.fallDistance = 0.0F;
      one.setDeltaMovement(Vec3.ZERO);
      one.stopRiding();
      one.teleportTo(at.x, at.y, at.z);
      Story story = Story.of(one);
      story.set("foes.falls", String.valueOf(story.number("foes.falls") + 1));
      for (Foe foe : List.copyOf(LIVE)) {
         if (foe.against(one) && !foe.isRemoved() && (foe.fights() || foe.mode() == Foe.DUTY)) {
            foe.again();
         }
      }
      Steps.fell(one, 30);
      Ruddock.say(one, "Tess", how[4], how[5], 30);
   }

   // ---------------------------------------------------------------- what it pays

   /** All of the road and the Pit together pay this, however one goes about it: who sneaks past is paid for that at the end. */
   public static final int ALL_XP = 900;
   static final int ROAD_EACH = 30, COLD_XP = 50, GUARD_EACH = 30, OVERSEER_XP = 60, WEIGHER_XP = 250, FREED_EACH = 10;
   /** Everybody cutting slate: ten in the shed, eleven about the Pit who walk out once the Weigher is down, and the smith. */
   public static final int ALL_PEOPLE = 22;
   static final int OTHERS = 11;

   static void pay(ServerPlayer hunter, int xp) {
      Story story = Story.of(hunter);
      int had = story.number("foes.xp"), now = Math.min(xp, ALL_XP - had);
      if (now > 0) {
         story.set("foes.xp", String.valueOf(had + now));
         Sys.addXp(hunter, now, false);
      }
   }

   /** The Pit is done: the guards run, falling is dying again, and what was not earned by fighting is paid for going unseen. Called by itself once the step "pit" is over. */
   public static void settle(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      if (!story.get("foes.settled").isEmpty()) {
         return;
      }
      story.set("foes.settled", "yes");
      pay(hunter, ALL_XP);
      Watch.end(hunter);
   }

   /** So many more of the Pit's people are free: counted as "pit.freed", 22 at most. */
   public static void freed(ServerPlayer hunter, int more) {
      Story story = Story.of(hunter);
      int had = story.number("pit.freed"), now = Math.min(ALL_PEOPLE, had + more);
      story.set("pit.freed", String.valueOf(now));
      pay(hunter, (now - had) * FREED_EACH);
   }

   // ---------------------------------------------------------------- events

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDamage(LivingDamageEvent.Pre event) {
      if (Foe.share > 0.0F && event.getEntity() instanceof ServerPlayer one) {
         event.setNewDamage(one.getMaxHealth() * Foe.share * (1.0F - Math.min(20, one.getArmorValue()) * 0.0175F));
      }
      if (event.getEntity() instanceof Foe foe && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         float most = Math.min(event.getNewDamage(), foe.getMaxHealth() * foe.most());
         if (foe.getHealth() - most <= 1.0F && event.getSource().getEntity() instanceof ServerPlayer one) {
            event.setNewDamage(0.0F);
            foe.fallen(one);
            return;
         }
         event.setNewDamage(most);
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         each(hunter);
      }
   }

   /** Once a tick for each hunter. */
   static void each(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      if (story.get("foes.watch").equals("on")) {
         if (hunter.server.getTickCount() % 20 == 0 && Steps.now(hunter).equals("ruddock")) {
            settle(hunter);
            return;
         }
         Watch.tick(hunter);
      }
      Shed.tick(hunter);
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      UUID id = event.getEntity().getUUID();
      LAST_BLOW.remove(id);
      LAST_FOE.remove(id);
      Watch.forget(id);
   }

   static ServerPlayer player(MinecraftServer server, UUID id) {
      ServerPlayer one = server.getPlayerList().getPlayer(id);
      return one != null ? one : server.overworld().getPlayerByUUID(id) instanceof ServerPlayer here ? here : null;
   }
}
