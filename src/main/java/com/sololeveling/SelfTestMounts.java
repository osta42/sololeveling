package com.sololeveling;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * {@link Mounts}. {@link #run} in every self-test: whose, which, room to stand, other dimensions, exactly one afterwards;
 * with -PwithDragons on all eight dragons. {@link #far} (runMountCheckServer) takes many ticks: places that are not
 * loaded, looked at again afterwards, and with -PwithWaystones real trips by waystone.
 */
final class SelfTestMounts {
   private static final org.slf4j.Logger LOG = LogUtils.getLogger();
   private static final List<String> DRAGONS = List.of("raevyx", "ignivorus", "atroxiia", "cindervane", "stegonaut", "varasuchus", "volitans", "nulljaw");
   private static final int CHUNK = 100, X = CHUNK * 16 + 8, Y = 150;
   /** What a journey may change. Everything else saved with an animal must be the same after it. */
   private static final List<String> JOURNEY = List.of("Pos", "Motion", "Rotation", "OnGround", "FallDistance", "PortalCooldown");
   private final MinecraftServer server;
   private final ServerLevel over, nether;
   private final BiConsumer<String, Boolean> check;
   private ServerPlayer owner, friend;

   SelfTestMounts(MinecraftServer server, BiConsumer<String, Boolean> check) {
      this.server = server;
      this.over = server.overworld();
      this.nether = server.getLevel(Level.NETHER);
      this.check = check;
   }

   private static void force(ServerLevel level, int chunk, int around, boolean on) {
      for (int i = -around; i <= around; i++) {
         for (int k = -around; k <= around; k++) {
            level.setChunkForced(chunk + i, chunk + k, on);
            if (on) {
               level.getChunk(chunk + i, chunk + k);
            }
         }
      }
   }

   /** On server start, so that the ground is live when the checks run. */
   static void prepare(MinecraftServer server) {
      for (ServerLevel level : new ServerLevel[] {server.overworld(), server.getLevel(Level.NETHER)}) {
         force(level, CHUNK, 2, true);
         floor(level, X, X, 34);
      }
   }

   private static void floor(ServerLevel level, int x, int z, int half) {
      for (BlockPos p : BlockPos.betweenClosed(x - half, Y - 1, z - half, x + half, Y - 1, z + half)) {
         level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
      }
   }

   private ServerPlayer player(String name) {
      GameProfile profile = new GameProfile(UUID.nameUUIDFromBytes(("sl-mount-" + name).getBytes()), name);
      ServerPlayer player = new ServerPlayer(this.server, this.over, profile, ClientInformation.createDefault());
      // a listener that moves the player for real and sends nothing
      Connection line = new Connection(PacketFlow.SERVERBOUND);
      new io.netty.channel.embedded.EmbeddedChannel(line);
      player.connection = new ServerGamePacketListenerImpl(this.server, line, player, CommonListenerCookie.createInitial(profile, false)) {
         @Override
         public void send(Packet<?> packet) {
            this.send(packet, null);
         }

         @Override
         public void send(Packet<?> packet, PacketSendListener listener) {
            if (packet instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket said) {
               LOG.info("[mounts] {} is told: {}", name, said.content().getString());
            }
         }

         @Override
         public void tick() {
         }
      };
      player.setGameMode(GameType.SURVIVAL);
      player.setData(SoloLeveling.DATA, new PlayerData());
      Sys.data(player).level = 100; // the Nether is closed to low levels (Realms)
      player.moveTo(X + 0.5, Y, X + 0.5, 0.0F, 0.0F);
      this.over.addNewPlayer(player);
      return player;
   }

   private void open() {
      this.owner = this.player("Rowan");
      this.friend = this.player("Tamsin");
   }

   private void close() {
      for (ServerPlayer player : new ServerPlayer[] {this.owner, this.friend}) {
         player.stopRiding();
         player.serverLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
      }
   }

   // ---------------------------------------------------------------- the animals

   private <T extends Mob> T add(T mob, ServerLevel level, double x, double z) {
      mob.moveTo(x, Y, z, 0.0F, 0.0F);
      mob.setNoAi(true);
      mob.setPersistenceRequired();
      level.addFreshEntity(mob);
      return mob;
   }

   private Horse horse(ServerLevel level, double x, double z, String name) {
      Horse horse = EntityType.HORSE.create(level);
      horse.setTamed(true);
      horse.setOwnerUUID(this.owner.getUUID());
      horse.setCustomName(Component.literal(name));
      horse.equipSaddle(new ItemStack(Items.SADDLE), null);
      horse.setBodyArmorItem(new ItemStack(Items.DIAMOND_HORSE_ARMOR));
      horse.setHealth(7.0F);
      return this.add(horse, level, x, z);
   }

   private TamableAnimal dragon(String kind, ServerLevel level, double x, double z, String name) {
      TamableAnimal dragon = (TamableAnimal)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("saintsdragons", kind)).create(level);
      Mobs.setLevel(dragon, 40);
      dragon.setTame(true, true);
      dragon.setOwnerUUID(this.owner.getUUID());
      dragon.setCustomName(Component.literal(name));
      Dragons.fit(dragon, 100);
      dragon.setHealth(dragon.getMaxHealth() * 0.4F);
      return this.add(dragon, level, x, z);
   }

   private int count(UUID id) {
      int count = 0;
      for (ServerLevel level : this.server.getAllLevels()) {
         for (Entity entity : level.getAllEntities()) {
            count += entity.getUUID().equals(id) && !entity.isRemoved() ? 1 : 0;
         }
      }
      return count;
   }

   private static CompoundTag saved(Entity entity) {
      CompoundTag tag = entity.saveWithoutId(new CompoundTag());
      JOURNEY.forEach(tag::remove);
      return tag;
   }

   /** Attributes nobody had asked for yet are written down at the first look: only those there before are compared, all of each. */
   private static boolean same(String key, net.minecraft.nbt.Tag before, net.minecraft.nbt.Tag after) {
      if (key.equals("attributes") && before instanceof net.minecraft.nbt.ListTag was && after instanceof net.minecraft.nbt.ListTag is) {
         return is.containsAll(was);
      }
      return java.util.Objects.equals(before, after);
   }

   private static String changed(CompoundTag before, CompoundTag after) {
      TreeSet<String> keys = new TreeSet<>(before.getAllKeys());
      keys.addAll(after.getAllKeys());
      keys.removeIf(k -> same(k, before.get(k), after.get(k)) || k.endsWith("DecayTicks"));
      StringBuilder line = new StringBuilder();
      keys.forEach(k -> line.append(k).append(": ").append(before.get(k)).append(" -> ").append(after.get(k)).append("; "));
      return line.toString();
   }

   private boolean fits(Entity entity) {
      AABB box = entity.getBoundingBox();
      return ((ServerLevel)entity.level()).noCollision(entity, box.deflate(0.01)) && !((ServerLevel)entity.level()).noBlockCollision(entity, box.move(0.0, -0.6, 0.0));
   }

   /** At most this much air between the two, on every side. */
   private boolean close(Entity mount, double air) {
      return mount.getBoundingBox().inflate(air).intersects(this.owner.getBoundingBox());
   }

   private Entity mine(UUID id) {
      return this.owner.serverLevel().getEntity(id);
   }

   private Mounts.Result call(String which) {
      Mounts.rested(this.owner);
      return Mounts.call(this.owner, which);
   }

   /** Called over from the other dimension: the same animal, once, standing free beside its owner. */
   private Entity comes(String what, Entity mount) {
      CompoundTag before = saved(mount);
      UUID id = mount.getUUID();
      Mounts.Result result = this.call(id.toString());
      Entity came = this.mine(id);
      this.check.accept(what + " comes from another dimension (" + result + ")", result == Mounts.Result.OK && came != null);
      if (came == null) {
         return mount;
      }
      this.check.accept(what + " is there once (" + this.count(id) + ")", this.count(id) == 1);
      String changed = changed(before, saved(came));
      this.check.accept(what + " keeps all that is saved with it, but for " + changed, changed.isEmpty());
      this.check.accept(what + " stands free on the ground near its owner (" + came.position() + ")", this.fits(came) && this.close(came, 0.5)
         && !came.getBoundingBox().intersects(this.owner.getBoundingBox()));
      return came;
   }

   // ---------------------------------------------------------------- in one tick

   void run() {
      this.open();
      List<Entity> made = new ArrayList<>();
      try {
         this.check.accept("a hunter without a mount is told so", this.call(null) == Mounts.Result.NONE);
         Wolf wolf = this.add(EntityType.WOLF.create(this.over), this.over, X + 5, X + 5);
         wolf.tame(this.owner);
         made.add(wolf);
         this.check.accept("a tame wolf is no mount", this.call(null) == Mounts.Result.NONE);

         Horse horse = this.horse(this.nether, X + 3, X, "Ember");
         Entity came = this.comes("a horse", horse);
         made.add(came);
         this.check.accept("the horse still has its name, health, saddle and armour", came instanceof Horse h && h.getName().getString().equals("Ember") && h.getHealth() == 7.0F && h.isSaddled()
            && h.getItemBySlot(EquipmentSlot.BODY).is(Items.DIAMOND_HORSE_ARMOR));
         this.check.accept("no second call at once", Mounts.call(this.owner, null) == Mounts.Result.COOLING);

         Donkey donkey = EntityType.DONKEY.create(this.nether);
         donkey.setTamed(true);
         donkey.setOwnerUUID(this.owner.getUUID());
         donkey.getSlot(499).set(new ItemStack(Items.CHEST));
         donkey.getSlot(501).set(new ItemStack(Items.DIAMOND, 17));
         came = this.comes("a donkey with a chest", this.add(donkey, this.nether, X - 3, X));
         made.add(came);
         this.check.accept("the donkey's chest holds what it held", came.getSlot(501).get().is(Items.DIAMOND) && came.getSlot(501).get().getCount() == 17);

         Entity ember = made.get(1);
         Vec3 stood = ember.position();
         this.check.accept("another hunter has no mount to call", Mounts.call(this.friend, null) == Mounts.Result.NONE && Mounts.call(this.friend, ember.getUUID().toString()) == Mounts.Result.NONE);
         this.check.accept("and cannot bring this one", Mounts.bring(this.friend, ember) == Mounts.Result.NOT_YOURS && ember.position().equals(stood));
         this.friend.startRiding(ember, true);
         this.check.accept("a mount a friend is riding stays with them", this.call("ember") == Mounts.Result.TAKEN && this.friend.getVehicle() == ember && ember.position().equals(stood));
         this.friend.stopRiding();
         this.owner.startRiding(ember, true);
         this.check.accept("one already ridden is not called", this.call("Ember") == Mounts.Result.RIDING && this.owner.getVehicle() == ember);
         this.owner.stopRiding();
         this.check.accept("the one ridden last is the one called", Mounts.of(this.owner).get(0).id.equals(ember.getUUID()) && this.call(null) == Mounts.Result.OK);
         this.check.accept("a name nobody has", this.call("Nobody") == Mounts.Result.UNKNOWN_NAME);

         this.owner.moveTo(X + 0.5, Y + 60.0, X + 0.5, 0.0F, 0.0F);
         stood = ember.position();
         this.check.accept("no room in the air, and the horse stays where it was", this.call("Ember") == Mounts.Result.NO_ROOM && ember.position().equals(stood));
         this.owner.moveTo(X + 0.5, Y, X + 0.5, 0.0F, 0.0F);

         Mounts.Store store = Mounts.store(this.server);
         CompoundTag file = store.save(new CompoundTag(), this.server.registryAccess());
         this.check.accept("the list is the same after saving and loading", !file.getList("mounts", 10).isEmpty() && Mounts.Store.load(file).save(new CompoundTag(), this.server.registryAccess()).equals(file));
         int known = Mounts.of(this.owner).size();
         ember.remove(Entity.RemovalReason.KILLED);
         this.check.accept("a dead mount is forgotten", Mounts.of(this.owner).size() == known - 1);

         if (ModList.get().isLoaded("saintsdragons")) {
            for (String kind : DRAGONS) {
               this.dragons(kind);
            }
         }
      } finally {
         made.forEach(Entity::discard);
         this.close();
      }
   }

   private void dragons(String kind) {
      Entity came = this.comes("a tamed " + kind, this.dragon(kind, this.nether, X, X + 6, "Cinder"));
      try {
         this.check.accept(kind + " keeps its levels", came instanceof TamableAnimal d && Mobs.level(d) == 40 && d.getData(Dragons.OWNER_LEVEL) == 100 && d.isOwnedBy(this.owner));
         this.lands(kind, came);
         // as a waystone leaves it: in a wall, its owner on its back
         BlockPos wall = BlockPos.containing(X + 0.5, Y, X + 12.5);
         BlockPos.betweenClosed(wall.offset(-1, 0, 0), wall.offset(1, 5, 0)).forEach(p -> this.over.setBlock(p, Blocks.STONE.defaultBlockState(), 2));
         came.teleportTo(X + 0.5, Y, X + 12.5);
         boolean on = this.owner.startRiding(came, true);
         boolean moved = Mounts.settle(came);
         this.check.accept(kind + " set down in a wall is put on free ground with its rider (" + came.position() + ", moved " + moved + ", free " + this.fits(came) + ", ridden " + (this.owner.getVehicle() == came) + ", rider at " + this.owner.position() + ")", on && moved && this.fits(came) && this.owner.getVehicle() == came
            && this.owner.distanceTo(came) < 16.0F);
         this.check.accept(kind + " that has room is left alone", !Mounts.settle(came));
         BlockPos.betweenClosed(wall.offset(-1, 0, 0), wall.offset(1, 5, 0)).forEach(p -> this.over.setBlock(p, Blocks.AIR.defaultBlockState(), 2));
      } finally {
         this.owner.stopRiding();
         this.owner.moveTo(X + 0.5, Y, X + 0.5, 0.0F, 0.0F);
         came.discard();
      }
   }

   /** The land of 2026-12-30, where a dragon came down 25 blocks away: slopes, trees and narrow places. */
   private void lands(String kind, Entity mount) {
      int width = (int)Math.ceil(mount.getBbWidth()), tall = (int)Math.ceil(mount.getBbHeight());
      List<BlockPos> put = new ArrayList<>();
      java.util.function.BiConsumer<BlockPos, net.minecraft.world.level.block.state.BlockState> set = (p, state) -> {
         this.over.setBlock(p, state, 2);
         put.add(p.immutable());
      };
      Runnable clear = () -> {
         put.forEach(p -> this.over.setBlock(p, Blocks.AIR.defaultBlockState(), 2));
         put.clear();
      };
      try {
         this.check.accept(kind + " lands in front of its owner", this.call(mount.getUUID().toString()) == Mounts.Result.OK && mount.getZ() > this.owner.getZ() && this.close(mount, 0.5));
         // a hillside: one block up for every two to the east, in steps
         for (int x = -30; x <= 30; x++) {
            for (int z = -14; z <= 14; z++) {
               for (int y = 0; y < Math.floorDiv(x, 2); y++) {
                  set.accept(new BlockPos(X + x, Y + y, X + z), Blocks.STONE.defaultBlockState());
               }
            }
         }
         this.owner.moveTo(X + 10.5, Y + 5, X + 0.5, 0.0F, 0.0F);
         Mounts.Result result = this.call(mount.getUUID().toString());
         this.check.accept(kind + " comes right to its owner on a hillside (" + result + ", " + mount.position() + ")", result == Mounts.Result.OK && this.close(mount, Mounts.GAP + 0.5));
         clear.run();
         // a thicket: leaves everywhere round the owner
         this.owner.moveTo(X + 0.5, Y, X + 0.5, 0.0F, 0.0F);
         for (BlockPos p : BlockPos.betweenClosed(X - 14, Y, X - 14, X + 14, Y + 6, X + 14)) {
            if (Math.abs(p.getX() - X) > 1 || Math.abs(p.getZ() - X) > 1) {
               set.accept(p, Blocks.OAK_LEAVES.defaultBlockState());
            }
         }
         result = this.call(mount.getUUID().toString());
         this.check.accept(kind + " comes right to its owner among leaves (" + result + ", " + mount.position() + ")", result == Mounts.Result.OK && this.close(mount, Mounts.GAP + 0.5));
         clear.run();
         // a yard just wide enough for it alone
         int half = width / 2 + 1;
         for (BlockPos p : BlockPos.betweenClosed(X - half - 4, Y, X - half - 4, X + half + 4, Y + tall + 4, X + half + 4)) {
            if (Math.abs(p.getX() - X) > half || Math.abs(p.getZ() - X) > half) {
               set.accept(p, Blocks.STONE.defaultBlockState());
            }
         }
         result = this.call(mount.getUUID().toString());
         this.check.accept(kind + " comes to the spot its owner stands on when there is no other (" + result + ", " + mount.position() + ")", result == Mounts.Result.OK && this.fits(mount) && this.close(mount, 0.5));
         // no space at all: a shaft of one block
         clear.run();
         Vec3 stood = mount.position();
         for (BlockPos p : BlockPos.betweenClosed(X - 14, Y, X - 14, X + 14, Y + 8, X + 14)) {
            if (p.getX() != X || p.getZ() != X) {
               set.accept(p, Blocks.STONE.defaultBlockState());
            }
         }
         this.check.accept(kind + " stays away from a shaft it does not fit in", this.call(mount.getUUID().toString()) == Mounts.Result.NO_ROOM && mount.position().equals(stood));
      } finally {
         clear.run();
         this.owner.moveTo(X + 0.5, Y, X + 0.5, 0.0F, 0.0F);
      }
   }

   // ---------------------------------------------------------------- over many ticks

   private record Step(String what, int limit, BooleanSupplier until, Runnable then) {
   }

   private final List<Step> steps = new ArrayList<>();
   private int waited;

   private void step(String what, int limit, BooleanSupplier until, Runnable then) {
      this.steps.add(new Step(what, limit, until, then));
   }

   /** Far places and waystones; calls {@code done} at the end. */
   void far(Runnable done) {
      this.open();
      // in a self-test the overworld stands in for the Spire, which sends strays to its hall every second, but nobody in creative
      this.owner.setGameMode(GameType.CREATIVE);
      this.friend.setGameMode(GameType.CREATIVE);
      this.away("horse", this.nether, 300);
      this.away("horse", this.over, 340);
      if (ModList.get().isLoaded("saintsdragons")) {
         this.away("ignivorus", this.nether, 380);
         this.away("raevyx", this.over, 420);
      }
      if (ModList.get().isLoaded("waystones")) {
         this.waystones();
      }
      Consumer<ServerTickEvent.Post> tick = new Consumer<>() {
         @Override
         public void accept(ServerTickEvent.Post event) {
            try {
               Thread.sleep(SelfTestMounts.this.steps.isEmpty() || !SelfTestMounts.this.steps.get(0).what.endsWith("/mount") ? 10L : 50L); // a test server runs its ticks flat out; loading takes real time
            } catch (InterruptedException e) {
               Thread.currentThread().interrupt();
            }
            SelfTestMounts me = SelfTestMounts.this;
            if (me.steps.isEmpty()) {
               NeoForge.EVENT_BUS.unregister(this);
               me.close();
               done.run();
               return;
            }
            Step step = me.steps.get(0);
            boolean ready = step.until.getAsBoolean();
            if (!ready && ++me.waited < step.limit) {
               return;
            }
            if (!ready) {
               me.check.accept(step.what, false);
            } else {
               LOG.info("[mounts] {} after {} ticks", step.what, me.waited);
            }
            me.waited = 0;
            me.steps.remove(0);
            try {
               step.then.run();
            } catch (RuntimeException e) {
               LOG.error("[mounts] " + step.what, e);
               me.check.accept(step.what + " without an error", false);
            }
         }
      };
      NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, tick);
   }

   private void away(String kind, ServerLevel level, int chunk) {
      String what = "a " + kind + " left in unloaded land (" + level.dimension().location().getPath() + ")";
      UUID[] id = new UUID[1];
      CompoundTag[] before = new CompoundTag[1];
      int x = chunk * 16 + 8;
      this.step(what + " is made", 1, () -> true, () -> {
         force(level, chunk, 1, true);
         floor(level, x, x, 12);
      });
      this.step(what + ": its land is live", 200, () -> this.waited > 20, () -> {
         Mob mob = kind.equals("horse") ? this.horse(level, x, x, "Far") : this.dragon(kind, level, x, x, "Far");
         id[0] = mob.getUUID();
         before[0] = saved(mob);
         force(level, chunk, 1, false);
      });
      this.step(what + " is gone from memory", 1200, () -> this.waited > 40 && this.count(id[0]) == 0 && !level.hasChunk(chunk, chunk), () -> {
         Mounts.rested(this.owner);
         // as an ordinary player types it
         this.server.getCommands().performPrefixedCommand(this.owner.createCommandSourceStack().withPermission(0), "mount Far");
      });
      this.step(what + " comes to /mount", 260, () -> this.mine(id[0]) != null, () -> {
         Entity came = this.mine(id[0]);
         if (came == null) {
            return;
         }
         String changed = changed(before[0], saved(came));
         this.check.accept(what + " keeps all that is saved with it, but for " + changed, changed.isEmpty());
         this.check.accept(what + " stands free near its owner (" + came.position() + ")", this.fits(came) && this.close(came, 0.5));
      });
      this.step(what + ": its old land is let go", 1200, () -> this.waited > 40 && !level.hasChunk(chunk, chunk), () -> force(level, chunk, 1, true));
      this.step(what + ": its old land is looked at again", 200, () -> this.waited > 60, () -> {
         this.check.accept(what + " is there once (" + this.count(id[0]) + ") and none is left behind", this.count(id[0]) == 1 && this.mine(id[0]) != null
            && level.getEntitiesOfClass(Mob.class, new AABB(x - 20, Y - 5, x - 20, x + 20, Y + 20, x + 20), e -> e.hasCustomName()).isEmpty());
         force(level, chunk, 1, false);
         if (this.mine(id[0]) != null) {
            this.mine(id[0]).discard();
         }
      });
   }

   // ---------------------------------------------------------------- real waystones, by reflection: the mod is not needed to build

   private Object waystone(ServerLevel level, BlockPos pos) throws ReflectiveOperationException {
      Class<?> api = Class.forName("net.blay09.mods.waystones.api.WaystonesAPI");
      Object style = Class.forName("net.blay09.mods.waystones.api.WaystoneStyles").getField("DEFAULT").get(null);
      for (Method m : api.getMethods()) {
         if (m.getName().equals("placeWaystone")) {
            return ((Optional<?>)m.invoke(null, level, pos, style)).orElseThrow();
         }
      }
      throw new NoSuchMethodException("placeWaystone");
   }

   private void trip(Object waystone) throws ReflectiveOperationException {
      Class<?> api = Class.forName("net.blay09.mods.waystones.api.WaystonesAPI");
      Object context = null;
      for (Method m : api.getMethods()) {
         if (m.getName().equals("createUncheckedDefaultTeleportContext")) {
            context = ((com.mojang.datafixers.util.Either<?, ?>)m.invoke(null, this.owner, waystone, (Consumer<Object>)c -> {
            })).left().orElseThrow();
         }
      }
      for (Method m : api.getMethods()) {
         if (m.getName().equals("forceTeleport")) {
            Object result = m.invoke(null, context);
            LOG.info("[mounts] waystone trip: {}", result);
         }
      }
   }

   private void waystones() {
      Object[] stone = new Object[2];
      this.step("two waystones", 1, () -> true, () -> {
         try {
            stone[0] = this.waystone(this.over, new BlockPos(X, Y, X + 20));
            stone[1] = this.waystone(this.nether, new BlockPos(X, Y, X + 20));
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
      });
      List<String> kinds = ModList.get().isLoaded("saintsdragons") ? List.of("horse", "raevyx", "ignivorus") : List.of("horse");
      for (String kind : kinds) {
         for (int to : new int[] {1, 0}) {
            UUID[] id = new UUID[1];
            CompoundTag[] before = new CompoundTag[1];
            ServerLevel from = to == 1 ? this.over : this.nether, target = to == 1 ? this.nether : this.over;
            String what = "a ridden " + kind + " through a waystone to the " + target.dimension().location().getPath();
            this.step(what + ": ready", 40, () -> this.waited > 5, () -> {
               Mob mob = kind.equals("horse") ? this.horse(from, X, X, "Rider") : this.dragon(kind, from, X, X, "Rider");
               id[0] = mob.getUUID();
               this.owner.teleportTo(from, X + 0.5, Y, X + 0.5, 0.0F, 0.0F);
               this.owner.startRiding(mob, true);
               this.check.accept(what + ": its owner steers it", mob.getControllingPassenger() == this.owner);
               before[0] = saved(mob);
               before[0].remove("Passengers");
               try {
                  this.trip(stone[to]);
               } catch (ReflectiveOperationException e) {
                  throw new IllegalStateException(e);
               }
            });
            this.step(what + ": arrived", 100, () -> this.waited > 5, () -> {
               Entity came = target.getEntity(id[0]);
               this.check.accept(what + " arrives, once (" + this.count(id[0]) + ")", came != null && this.count(id[0]) == 1 && this.owner.level() == target);
               if (came != null) {
                  this.check.accept(what + ": still ridden (health " + this.owner.getHealth() + ", at " + this.owner.position() + ", on " + this.owner.getVehicle() + ")", this.owner.getVehicle() == came);
                  this.check.accept(what + " stands free (" + came.position() + ")", this.fits(came));
                  CompoundTag after = saved(came);
                  after.remove("Passengers");
                  String changed = changed(before[0], after);
                  this.check.accept(what + " keeps all that is saved with it, but for " + changed, changed.isEmpty());
                  this.owner.stopRiding();
                  came.discard();
               }
            });
         }
      }
      // what the pack's own setting does (transportPets in waystones-common.toml): told in the log, not judged
      for (String kind : ModList.get().isLoaded("saintsdragons") ? List.of("raevyx standing", "raevyx sitting", "horse standing") : List.of("horse standing")) {
         UUID[] id = new UUID[1];
         this.step("a pet beside its owner", 40, () -> this.waited > 5, () -> {
            this.owner.teleportTo(this.over, X + 0.5, Y, X + 0.5, 0.0F, 0.0F);
            Mob mob = kind.startsWith("horse") ? this.horse(this.over, X + 4, X, "Pet") : this.dragon("raevyx", this.over, X + 6, X, "Pet");
            if (kind.endsWith("sitting")) {
               ((TamableAnimal)mob).setOrderedToSit(true);
            }
            id[0] = mob.getUUID();
            try {
               this.trip(stone[1]);
            } catch (ReflectiveOperationException e) {
               throw new IllegalStateException(e);
            }
         });
         this.step("a pet's trip", 40, () -> this.waited > 5, () -> {
            Entity came = this.nether.getEntity(id[0]);
            LOG.info("[mounts] transportPets: {} beside its owner {}", kind, came == null ? "stayed" : "came along, free: " + this.fits(came));
            this.check.accept(kind + " beside its owner is there once", this.count(id[0]) == 1);
            Entity now = came != null ? came : this.over.getEntity(id[0]);
            if (now != null) {
               now.discard();
            }
         });
      }
   }
}
