package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The party ping and where the friends are (docs/PARTY-PING.md). The hunter's own game sends nothing but "ping" and the
 * way it looks: what that look meets is found here, on the server, so a ping can never lie behind a wall or farther off
 * than {@link #RANGE}. Four times a second every member gets the whole list of what they may see now
 * ({@link Net.Marks}); what is no longer in the list is gone from their screen.
 */
public final class PartyMarks {
   /** Blocks: how far a ping reaches, and how far off pings and friends are seen (owner, 2026-12-26). */
   public static final double RANGE = 150.0;
   /** How long a ping stays: 8 seconds. */
   public static final int LIFE = 160;
   /** At most one ping a second, and five in ten seconds. */
   static final int GAP = 20, BURST = 5, BURST_TICKS = 200;
   /** The list goes out this often, in ticks. */
   static final int EVERY = 5;

   /** Kinds of ping: a place, a creature to fight, something worth a look. */
   public static final int HERE = 0, DANGER = 1, LOOK = 2;

   enum Result {
      OK, NOTHING, TOO_OFTEN, CANNOT
   }

   /** Where a hunter is, finer than the world: two hunters see each other's marks only in the same run. */
   record Place(ResourceKey<Level> world, int floor, Object gate, String raid, boolean lost) {
      static Place of(ServerPlayer player) {
         int floor = Floors.floor(player);
         Object gate = SealedGates.layoutOf(player); // one object for each run
         PlayerData data = Sys.data(player);
         String raid = Raids.state(data) == Raids.INSIDE ? data.extra.getString("raid.id") + " " + data.extra.getString("raid.key") : "";
         ResourceKey<Level> world = player.level().dimension();
         return new Place(world, floor, gate, raid, floor == 0 && world == Pocket.DIMENSION || gate == null && world == GateSpace.DIMENSION);
      }

      boolean with(Place other) {
         return !this.lost && !other.lost && this.world == other.world && this.floor == other.floor && this.gate == other.gate && this.raid.equals(other.raid);
      }
   }

   /** One ping. {@code party} is 0 for a hunter without one; {@code follows} is the creature or item it hangs on. */
   static final class Ping {
      final int id;
      final UUID owner;
      final String name;
      final int party;
      final Place place;
      final int kind;
      final Entity follows;
      final long until;
      Vec3 at;

      private Ping(ServerPlayer owner, int kind, Entity follows, Vec3 at) {
         Party.Group group = Party.of(owner);
         this.id = next++;
         this.owner = owner.getUUID();
         this.name = owner.getGameProfile().getName();
         this.party = group == null ? 0 : group.id;
         this.place = Place.of(owner);
         this.kind = kind;
         this.follows = follows;
         this.at = at;
         this.until = ticks + LIFE;
      }
   }

   /** What a look meets. */
   record Found(int kind, Entity entity, Vec3 at) {
   }

   private record Fall(ResourceKey<Level> world, Vec3 at) {
   }

   /** One ping for each hunter at a time. */
   private static final Map<UUID, Ping> PINGS = new HashMap<>();
   private static final Map<UUID, Deque<Long>> TRIES = new HashMap<>();
   /** Where hunters fell who now watch as spectators until their run is over. */
   private static final Map<UUID, Fall> FELL = new HashMap<>();
   /** Hunters whose last list was not empty: they need one more, the empty one. */
   private static final Set<UUID> SHOWN = new HashSet<>();
   private static int next = 1;
   private static long ticks;

   private PartyMarks() {
   }

   static Ping pingOf(UUID owner) {
      return PINGS.get(owner);
   }

   // ---------------------------------------------------------------- pinging

   /** The hunter's ping key. {@code yaw} and {@code pitch} are the way their own screen looks. */
   static void press(ServerPlayer player, float yaw, float pitch) {
      Result result = ping(player, yaw, pitch);
      if (result == Result.NOTHING || result == Result.TOO_OFTEN) {
         Sys.overlay(player, Component.translatable(result == Result.NOTHING ? "ping.solo_leveling.nothing" : "ping.solo_leveling.wait", (int)RANGE).withColor(0x7FA6C4));
      }
   }

   static Result ping(ServerPlayer player, float yaw, float pitch) {
      if (!Float.isFinite(yaw) || !Float.isFinite(pitch) || !player.isAlive() || player.isSpectator() || Party.spectating(player)) {
         return Result.CANNOT;
      }
      // a look into the empty sky counts too: it costs the server the same
      Deque<Long> tries = TRIES.computeIfAbsent(player.getUUID(), id -> new ArrayDeque<>());
      while (!tries.isEmpty() && ticks - tries.peekFirst() >= BURST_TICKS) {
         tries.removeFirst();
      }
      if (tries.size() >= BURST || !tries.isEmpty() && ticks - tries.peekLast() < GAP) {
         return Result.TOO_OFTEN;
      }
      tries.addLast(ticks);
      Found found = look(player, yaw, Math.clamp(pitch, -90.0F, 90.0F));
      if (found == null) {
         return Result.NOTHING;
      }
      PINGS.put(player.getUUID(), new Ping(player, found.kind(), found.entity(), found.at()));
      push(player);
      return Result.OK;
   }

   /**
    * What this look meets within {@link #RANGE}: a creature or a dropped item before the first thing that hides the view,
    * else that thing itself; null for the open sky or land that is not loaded. Glass and grass hide nothing. Hunters and
    * the unseen are passed over: a ping must not give away an invisible creature.
    */
   static Found look(ServerPlayer player, float yaw, float pitch) {
      ServerLevel level = player.serverLevel();
      Vec3 eye = player.getEyePosition();
      Vec3 far = eye.add(Vec3.directionFromRotation(pitch, yaw).scale(RANGE));
      Stop stop = stop(level, player, eye, far);
      Vec3 end = stop == null ? far : stop.at();
      Entity best = null;
      double bestAt = Double.POSITIVE_INFINITY;
      for (Entity entity : level.getEntities(player, new AABB(eye, end).inflate(1.0), entity -> pingable(player, whole(entity)))) {
         AABB box = entity.getBoundingBox();
         double away = Math.sqrt(box.distanceToSqr(eye));
         Vec3 hit = box.contains(eye) ? eye : box.clip(eye, end).orElse(null);
         if (hit == null) {
            // far off a creature is thinner than the crosshair: a little room, but only if it can be seen itself
            double room = (entity instanceof ItemEntity ? 0.3 : 0.1) + Math.min(0.6, away * 0.004);
            hit = box.inflate(room).clip(eye, end).orElse(null);
            if (hit != null && !sees(level, player, eye, box.getCenter())) {
               hit = null;
            }
         }
         if (hit != null && hit.distanceToSqr(eye) < bestAt) {
            bestAt = hit.distanceToSqr(eye);
            best = whole(entity);
         }
      }
      if (best != null) {
         return new Found(dangerous(best, player) ? DANGER : LOOK, best, over(best));
      }
      if (stop == null || stop.pos() == null) {
         return null;
      }
      if (chest(level, stop.pos())) {
         return new Found(LOOK, null, Vec3.atCenterOf(stop.pos()));
      }
      Vec3 gate = gate(level, stop.pos());
      return gate != null ? new Found(LOOK, null, gate) : new Found(HERE, null, stop.at());
   }

   /** The first thing in the way: {@code pos} is null where the loaded land ends. */
   private record Stop(Vec3 at, BlockPos pos) {
   }

   private static Stop stop(ServerLevel level, Entity viewer, Vec3 from, Vec3 to) {
      ClipContext context = new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, viewer);
      return BlockGetter.traverseBlocks(from, to, context, (c, pos) -> {
         // a look must never make the server load or build land
         if (!level.hasChunkAt(pos)) {
            return new Stop(Vec3.atCenterOf(pos), null);
         }
         BlockState state = level.getBlockState(pos);
         if (state.isAir()) {
            return null;
         }
         BlockHitResult hit = c.getBlockShape(state, level, pos).clip(from, to, pos);
         return hit == null ? null : new Stop(hit.getLocation(), pos.immutable());
      }, c -> null);
   }

   private static boolean sees(ServerLevel level, Entity viewer, Vec3 from, Vec3 to) {
      return stop(level, viewer, from, to) == null;
   }

   /** A boss made of parts is one creature. */
   private static Entity whole(Entity entity) {
      return entity instanceof PartEntity<?> part ? part.getParent() : entity;
   }

   private static boolean pingable(Player player, Entity entity) {
      if (entity == null || entity == player || !entity.isAlive() || entity.isInvisible() || entity.isSpectator() || entity.getRootVehicle() == player.getRootVehicle()) {
         return false;
      }
      return entity instanceof ItemEntity || entity instanceof LivingEntity && !(entity instanceof Player) && !(entity instanceof ArmorStand);
   }

   /** A creature that fights: any monster, and a peaceful one that is angry. A cow or a villager is only worth a look. */
   private static boolean dangerous(Entity entity, Player player) {
      return entity instanceof LivingEntity living && (Events.category(living) != Events.Category.NONE || living instanceof NeutralMob angry && angry.isAngry()
         || living instanceof Mob mob && mob.getTarget() instanceof Player);
   }

   private static boolean chest(ServerLevel level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      return state.is(Tags.Blocks.CHESTS) || state.is(Tags.Blocks.BARRELS) || level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity;
   }

   /** The middle of the gate stone this block belongs to, or null. */
   private static Vec3 gate(ServerLevel level, BlockPos pos) {
      if (level.dimension() == Level.OVERWORLD) {
         for (SealedGates.Site site : SealedGates.sites(level.getServer())) {
            if (site.y != Integer.MIN_VALUE && Math.hypot(pos.getX() - site.x, pos.getZ() - site.z) <= 4.5 && pos.getY() >= site.y && pos.getY() <= site.y + 7) {
               return site.centre();
            }
         }
      }
      return null;
   }

   /** Over a creature's head, above its level plate; just over an item. */
   private static Vec3 over(Entity entity) {
      return new Vec3(entity.getX(), entity.getBoundingBox().maxY + (entity instanceof ItemEntity ? 0.5 : 1.1), entity.getZ());
   }

   // ---------------------------------------------------------------- who sees what

   /** In one party, in one world and in the same run. */
   static boolean together(ServerPlayer a, ServerPlayer b) {
      return a != b && Party.sameParty(a, b) && Place.of(a).with(Place.of(b));
   }

   private static boolean shown(ServerPlayer viewer, Place here, Ping ping) {
      if (ping.until <= ticks || ping.at.distanceToSqr(viewer.position()) > RANGE * RANGE) {
         return false;
      }
      Party.Group group = Party.of(viewer);
      boolean own = ping.owner.equals(viewer.getUUID());
      return (own || group != null && ping.party == group.id && group.members.contains(ping.owner)) && (own ? ping.place.world() == here.world() : ping.place.with(here));
   }

   /** Everything this hunter may see now. */
   static Net.Marks marks(ServerPlayer viewer) {
      Place here = Place.of(viewer);
      List<Net.Marks.Friend> friends = new ArrayList<>();
      Party.Group group = Party.of(viewer);
      if (group != null) {
         for (ServerPlayer member : Party.online(group)) {
            if (member == viewer || !here.with(Place.of(member))) {
               continue;
            }
            Fall fall = FELL.get(member.getUUID());
            boolean watching = member.isSpectator();
            if (watching && (fall == null || fall.world() != member.level().dimension())) {
               continue;
            }
            Vec3 at = watching ? fall.at() : member.position();
            if (at.distanceToSqr(viewer.position()) > RANGE * RANGE) {
               continue;
            }
            PlayerData data = Sys.data(member);
            boolean down = watching || !member.isAlive();
            friends.add(new Net.Marks.Friend(member.getUUID(), at.x, at.y, at.z, down ? 0.0F : member.getHealth(), member.getMaxHealth(), data.mana, Sys.maxMana(data),
               Jobs.of(data).ordinal(), down));
         }
      }
      List<Net.Marks.Ping> pings = new ArrayList<>();
      for (Ping ping : PINGS.values()) {
         if (shown(viewer, here, ping)) {
            pings.add(new Net.Marks.Ping(ping.id, ping.owner, ping.name, ping.kind, ping.follows == null ? -1 : ping.follows.getId(), ping.at.x, ping.at.y, ping.at.z,
               (int)(ping.until - ticks)));
         }
      }
      return new Net.Marks(friends, pings);
   }

   /** Sends one hunter their list; an empty one only to take the last marks away. */
   private static void send(ServerPlayer player) {
      if (Party.of(player) == null && !PINGS.containsKey(player.getUUID()) && !SHOWN.contains(player.getUUID())) {
         return;
      }
      Net.Marks marks = marks(player);
      boolean empty = marks.friends().isEmpty() && marks.pings().isEmpty();
      boolean last = SHOWN.remove(player.getUUID());
      if (!empty) {
         SHOWN.add(player.getUUID());
      }
      if (!empty || last) {
         PacketDistributor.sendToPlayer(player, marks);
      }
   }

   /** To the hunter and their whole party, at once. */
   private static void push(ServerPlayer player) {
      Party.Group group = Party.of(player);
      if (group == null) {
         send(player);
      } else {
         Party.online(group).forEach(PartyMarks::send);
      }
   }

   /** A hunter is out of the party: their marks go from the others' screens, and the others' from theirs, at once. */
   static void left(Party.Group group, UUID member) {
      PINGS.remove(member);
      ServerPlayer gone = Party.lookup.apply(member);
      if (gone != null && !gone.hasDisconnected()) {
         send(gone);
      }
      Party.online(group).forEach(PartyMarks::send);
   }

   // ---------------------------------------------------------------- upkeep

   /** Moves the pings along with what they hang on, and ends those that are over. */
   static void step() {
      ticks++;
      if (ticks % EVERY == 0L) {
         PINGS.values().removeIf(ping -> {
            Entity on = ping.follows;
            if (on != null) {
               if (!on.isAlive() || on.isRemoved() || on.isInvisible() || on.level().dimension() != ping.place.world()) {
                  return true;
               }
               ping.at = over(on);
            }
            return ping.until <= ticks;
         });
      }
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      step();
      if (ticks % EVERY == 0L) {
         for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (player.isAlive() && !player.isSpectator()) {
               FELL.remove(player.getUUID());
            }
            send(player);
         }
      }
   }

   /** On a floor and in a gate the death is called off and the hunter watches on: remember where they fell. */
   @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         FELL.put(player.getUUID(), new Fall(player.level().dimension(), player.position()));
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      forget(event.getEntity().getUUID());
   }

   private static void forget(UUID id) {
      PINGS.remove(id);
      TRIES.remove(id);
      FELL.remove(id);
      SHOWN.remove(id);
   }

   /** Forgets everything in memory. Between worlds, and in the self-test. */
   static void reset() {
      PINGS.clear();
      TRIES.clear();
      FELL.clear();
      SHOWN.clear();
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      reset();
   }
}
