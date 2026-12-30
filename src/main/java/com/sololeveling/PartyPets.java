package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Pets and mounts in the party list (owner, 2026-12-29: "show then as a party member and if anyone joins with pets they also have
 * the pet as a party member"). docs/PETS.md has the choices. A pet is only ever shown: it is in no {@link Party.Group}, so it takes
 * no hunter's place and no share of XP, loot or a fight's size.
 */
public final class PartyPets {
   /** A pet is listed while it is this near its hunter, in the same world. */
   public static final double RANGE = 128.0;
   /** How many of their own pets a hunter sees, and how many of each other member's. */
   public static final int OWN = 3;
   public static final int OTHERS = 2;
   /** How long a fallen pet stays in the list, in ticks. */
   static final int FALLEN = 200;
   private static final int EVERY = 10;

   private record Fallen(UUID owner, Component name, int level, long until) {
   }

   /**
    * Every creature that can have an owner. One whose chunk goes quiet stays, as the game does not announce it again when it comes back;
    * once it is really unloaded or gone it is dropped.
    */
   private static final Set<LivingEntity> KNOWN = new HashSet<>();
   private static final List<Fallen> GONE = new ArrayList<>();
   /** What each hunter was last sent. */
   private static final Map<UUID, List<Net.PetList.Pet>> SENT = new HashMap<>();
   private static long ticks;

   private PartyPets() {
   }

   /** The owner of a tamed animal or horse; null for anything else. Summons have owners too, but are no pets. */
   static UUID owner(LivingEntity entity) {
      return entity instanceof TamableAnimal animal && animal.isTame() || entity instanceof AbstractHorse horse && horse.isTamed() ? ((OwnableEntity)entity).getOwnerUUID() : null;
   }

   /** What the hunter rides, if it is a mount: somebody's own, or steered by them. Not a boss that has caught them. */
   static LivingEntity mount(Player player) {
      return player.getVehicle() instanceof LivingEntity ridden && !(ridden instanceof Player) && (owner(ridden) != null || ridden.getControllingPassenger() == player) ? ridden : null;
   }

   private static boolean withFriend(ServerPlayer hunter, LivingEntity mount) {
      UUID owner = owner(mount);
      ServerPlayer friend = owner == null || Party.of(owner) == null || Party.of(owner) != Party.of(hunter) ? null : Party.lookup.apply(owner);
      return friend != null && friend.level() == mount.level() && friend.distanceToSqr(mount) <= RANGE * RANGE;
   }

   private static boolean ridden(LivingEntity one) {
      return one.isVehicle() && one.hasPassenger(p -> p instanceof Player);
   }

   /** This hunter's pets, the most important first: those somebody rides, those that follow before those told to sit, the strongest. */
   static List<Net.PetList.Pet> of(ServerPlayer hunter, int most) {
      List<LivingEntity> near = new ArrayList<>();
      for (LivingEntity one : KNOWN) {
         // the entity lookup knows only what is in a loaded chunk
         if (one.isAlive() && one.level() == hunter.level() && hunter.serverLevel().getEntity(one.getId()) == one && hunter.getUUID().equals(owner(one)) && one.distanceToSqr(hunter) <= RANGE * RANGE) {
            near.add(one);
         }
      }
      LivingEntity mount = mount(hunter);
      // a friend's dragon stands with that friend, also while somebody else is on it
      if (mount != null && mount.isAlive() && !near.contains(mount) && !withFriend(hunter, mount)) {
         near.add(mount);
      }
      near.sort(Comparator.comparingInt((LivingEntity one) -> one == mount || ridden(one) ? 0 : one instanceof TamableAnimal animal && animal.isOrderedToSit() ? 2 : 1)
         .thenComparing(Comparator.comparingDouble(LivingEntity::getMaxHealth).reversed()).thenComparingInt(LivingEntity::getId));
      List<Net.PetList.Pet> list = new ArrayList<>();
      for (Fallen one : GONE) {
         if (list.size() < most && one.until > ticks && one.owner.equals(hunter.getUUID())) {
            list.add(new Net.PetList.Pet(one.owner, one.name, one.level, 0.0F, Net.PetList.DOWN));
         }
      }
      for (LivingEntity one : near) {
         if (list.size() < most) {
            list.add(new Net.PetList.Pet(hunter.getUUID(), one.getName(), Mobs.shownLevel(one),
               Math.clamp(one.getHealth() / Math.max(1.0F, one.getMaxHealth()), 0.0F, 1.0F), ridden(one) ? Net.PetList.RIDDEN : 0));
         }
      }
      return list;
   }

   /** What a hunter's screen shows: their own pets, then those of each member in the same world. */
   static List<Net.PetList.Pet> state(ServerPlayer viewer) {
      List<Net.PetList.Pet> list = new ArrayList<>(of(viewer, OWN));
      Party.Group group = Party.of(viewer);
      if (group != null) {
         for (ServerPlayer member : Party.online(group)) {
            if (member != viewer && member.level() == viewer.level()) {
               list.addAll(of(member, OTHERS));
            }
         }
      }
      return list;
   }

   static void fallen(LivingEntity pet) {
      UUID owner = owner(pet);
      if (owner != null) {
         GONE.add(new Fallen(owner, pet.getName(), Mobs.shownLevel(pet), ticks + FALLEN));
      }
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (++ticks % EVERY != 0) {
         return;
      }
      GONE.removeIf(one -> one.until <= ticks);
      KNOWN.removeIf(LivingEntity::isRemoved);
      for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
         List<Net.PetList.Pet> now = state(player);
         if (!now.equals(SENT.getOrDefault(player.getUUID(), List.of()))) {
            SENT.put(player.getUUID(), now);
            PacketDistributor.sendToPlayer(player, new Net.PetList(now));
         }
      }
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide() && event.getEntity() instanceof LivingEntity living && living instanceof OwnableEntity) {
         KNOWN.add(living);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDeath(LivingDeathEvent event) {
      if (!event.getEntity().level().isClientSide()) {
         fallen(event.getEntity());
      }
   }

   /** Their screen starts empty again. */
   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      SENT.remove(event.getEntity().getUUID());
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      SENT.remove(event.getEntity().getUUID());
   }

   @SubscribeEvent
   public static void onStop(ServerStoppedEvent event) {
      KNOWN.clear();
      GONE.clear();
      SENT.clear();
   }

   /** For the self-test: lets this much time pass for the fallen. */
   static void pass(int more) {
      ticks += more;
   }
}
