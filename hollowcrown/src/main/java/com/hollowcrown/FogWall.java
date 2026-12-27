package com.hollowcrown;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The fog wall's rules (docs/HOLLOW_CROWN.md, "The fog wall"): a ring of fog 40 blocks thick centred on
 * {@link Region#FOG_WALL}. A hunter it has not lifted for is warned, thrown back out, and hurt if they stay in it.
 * Whether it has lifted is kept per player. This mod does not know levels: another mod (Solo Leveling) calls
 * {@link #lift} when its skill is earned, and may set {@link #voice} to speak the warnings in its own way.
 * The drawing is in client/FogRender.
 */
public final class FogWall {
   public static final int THICKNESS = 40;
   public static final int INNER = Region.FOG_WALL - THICKNESS / 2, OUTER = Region.FOG_WALL + THICKNESS / 2;
   /** Blocks outside the fog at which the warning is given. */
   public static final int WARN = 28;
   /** Deeper than this the hunter is not shoved but set back outside: no speed carries anyone through. */
   public static final double SHOVE_DEPTH = 6.0;
   /** Ticks in the fog before it starts to hurt, and the share of maximum health each second after that. */
   public static final int HURT_AFTER = 40;
   public static final float HURT_SHARE = 0.15F;

   public static final String WARNED = "warn", THROWN = "throw", PEARL = "pearl", LIFTED_NOW = "lift";
   /**
    * How the fog speaks to a hunter. Another mod may put its own here; returning true means it has spoken and the
    * plain line above the hotbar is not shown. The kinds are {@link #WARNED}, {@link #THROWN}, {@link #PEARL}, {@link #LIFTED_NOW}.
    */
   public static volatile BiPredicate<ServerPlayer, String> voice;

   private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, HollowCrown.MODID);
   /** True once the fog has lifted for this player. Kept through death, saved, and sent to the player's own game. */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> LIFTED = ATTACHMENTS.register("fog_lifted",
         () -> AttachmentType.builder(() -> Boolean.FALSE).serialize(Codec.BOOL).copyOnDeath().sync((holder, to) -> holder == to, ByteBufCodecs.BOOL).build());
   private static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "fog"));

   /** What the wall remembers about a hunter near it. */
   private static final class Near {
      boolean warned;
      int ticksIn;
      long spokeAt = Long.MIN_VALUE;
   }

   private static final Map<UUID, Near> NEAR = new HashMap<>();
   /** Where a hunter died in the fog and when, so what they leave behind can be moved to the edge. */
   private static final Map<UUID, long[]> DEATHS = new HashMap<>();

   private FogWall() {
   }

   static void init(IEventBus modBus) {
      ATTACHMENTS.register(modBus);
      NeoForge.EVENT_BUS.addListener(FogWall::onTick);
      NeoForge.EVENT_BUS.addListener(FogWall::onPearl);
      NeoForge.EVENT_BUS.addListener(FogWall::onChorus);
      NeoForge.EVENT_BUS.addListener(FogWall::onDeath);
      NeoForge.EVENT_BUS.addListener(FogWall::onDrops);
      NeoForge.EVENT_BUS.addListener(FogWall::onJoin);
      NeoForge.EVENT_BUS.addListener(FogWall::commands);
      NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> NEAR.remove(event.getEntity().getUUID()));
   }

   public static boolean lifted(Player player) {
      return player.getData(LIFTED);
   }

   /** Lifts the fog for this hunter, or brings it back. Returns true when that changed anything. */
   public static boolean lift(ServerPlayer player, boolean lifted) {
      if (lifted(player) == lifted) {
         return false;
      }
      player.setData(LIFTED, lifted);
      player.syncData(LIFTED);
      if (lifted) {
         speak(player, LIFTED_NOW);
      }
      return true;
   }

   /** True where the fog stands, at any height. */
   public static boolean inFog(double x, double z) {
      double r2 = x * x + z * z;
      return r2 < (double) OUTER * OUTER && r2 > (double) INNER * INNER;
   }

   /** The fog does nothing to those it has lifted for, nor to creative players and spectators. */
   private static boolean passes(Player player) {
      return player.isCreative() || player.isSpectator() || lifted(player);
   }

   private static void speak(ServerPlayer player, String kind) {
      BiPredicate<ServerPlayer, String> other = voice;
      try {
         if (other != null && other.test(player, kind)) {
            return;
         }
      } catch (RuntimeException e) {
         voice = null;
         HollowCrown.LOG.warn("The fog's borrowed voice failed and was dropped: {}", e.toString());
      }
      player.displayClientMessage(Component.translatable("fog.hollow_crown." + kind), true);
   }

   private static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.level().dimension() != Level.OVERWORLD) {
         return;
      }
      double x = player.getX(), z = player.getZ(), r2 = x * x + z * z;
      double far = OUTER + WARN + 24.0, near = INNER - 8.0;
      if (r2 > far * far || r2 < near * near || passes(player)) {
         NEAR.remove(player.getUUID());
         return;
      }
      Near state = NEAR.computeIfAbsent(player.getUUID(), id -> new Near());
      double r = Math.sqrt(r2);
      long now = player.level().getGameTime();
      if (r >= OUTER) {
         state.ticksIn = 0;
         if (r < OUTER + WARN && !state.warned) {
            state.warned = true;
            speak(player, WARNED);
            player.playNotifySound(SoundEvents.WARDEN_NEARBY_CLOSER, SoundSource.AMBIENT, 0.7F, 0.6F);
         }
         return;
      }
      if (r <= INNER) {
         state.ticksIn = 0;
         return;
      }
      // in the fog: always thrown outwards, whichever side they came in from
      state.ticksIn++;
      double depth = OUTER - r, nx = x / r, nz = z / r;
      if (now - state.spokeAt > 100) {
         state.spokeAt = now;
         speak(player, THROWN);
         player.playNotifySound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.AMBIENT, 0.9F, 0.55F);
      }
      Entity mount = player.getRootVehicle();
      if (depth > SHOVE_DEPTH || mount != player) {
         // too deep or too fast to shove (a gallop, a glide, a fall): put back at the outer face, off any mount
         double out = OUTER + 1.5;
         if (mount != player) {
            player.stopRiding();
            mount.teleportTo(nx * (out + 2.0), groundOr(player.serverLevel(), mount, nx * (out + 2.0), nz * (out + 2.0)), nz * (out + 2.0));
            mount.setDeltaMovement(Vec3.ZERO);
         }
         player.stopFallFlying();
         player.teleportTo(nx * out, groundOr(player.serverLevel(), player, nx * out, nz * out), nz * out);
         player.setDeltaMovement(nx * 0.5, 0.2, nz * 0.5);
         player.hurtMarked = true;
         player.fallDistance = 0.0F;
      } else if (state.ticksIn % 3 == 1) {
         double push = 0.55 + 0.14 * depth;
         player.setDeltaMovement(nx * push, player.onGround() ? 0.28 : Math.max(player.getDeltaMovement().y, 0.0), nz * push);
         player.hurtMarked = true;
      }
      if (state.ticksIn > HURT_AFTER && state.ticksIn % 20 == 0) {
         var types = player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
         DamageSource source = types.getHolder(DAMAGE).map(DamageSource::new).orElseGet(() -> player.damageSources().magic());
         player.hurt(source, player.getMaxHealth() * HURT_SHARE);
      }
   }

   /** The entity's own height if it fits there, otherwise the top of the ground at that column. */
   private static double groundOr(ServerLevel level, Entity entity, double x, double z) {
      if (level.noCollision(entity, entity.getBoundingBox().move(x - entity.getX(), 0.0, z - entity.getZ()))) {
         return entity.getY();
      }
      return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
   }

   /** True when a jump from one place to another would end in the fog, or carry a hunter in through it. */
   private static boolean blocks(Entity entity, double toX, double toZ) {
      if (!(entity instanceof ServerPlayer player) || player.level().dimension() != Level.OVERWORLD || passes(player)) {
         return false;
      }
      double to = Math.sqrt(toX * toX + toZ * toZ), from = Math.sqrt(player.getX() * player.getX() + player.getZ() * player.getZ());
      return to < OUTER && (to > INNER || from >= INNER);
   }

   private static void onPearl(EntityTeleportEvent.EnderPearl event) {
      if (blocks(event.getEntity(), event.getTargetX(), event.getTargetZ())) {
         event.setCanceled(true);
         speak(event.getPlayer(), PEARL);
      }
   }

   private static void onChorus(EntityTeleportEvent.ChorusFruit event) {
      if (blocks(event.getEntity(), event.getTargetX(), event.getTargetZ())) {
         event.setCanceled(true);
      }
   }

   private static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && player.level().dimension() == Level.OVERWORLD && inFog(player.getX(), player.getZ()) && !lifted(player)) {
         DEATHS.put(player.getUUID(), new long[]{player.level().getGameTime(), Double.doubleToLongBits(player.getX()), Double.doubleToLongBits(player.getZ())});
      }
   }

   /** Without a corpse mod the hunter's things fall as items: those are set down at the fog's outer face. */
   private static void onDrops(LivingDropsEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && DEATHS.containsKey(player.getUUID())) {
         for (ItemEntity drop : event.getDrops()) {
            toEdge(player.serverLevel(), drop);
         }
      }
   }

   /** A corpse (the Corpse mod's entity) that appears in the fog where a hunter has just died is moved to the edge. */
   private static void onJoin(EntityJoinLevelEvent event) {
      Entity entity = event.getEntity();
      if (DEATHS.isEmpty() || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || !inFog(entity.getX(), entity.getZ())) {
         return;
      }
      long now = level.getGameTime();
      DEATHS.values().removeIf(death -> now - death[0] > 200);
      if (!"corpse".equals(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace())) {
         return;
      }
      for (long[] death : DEATHS.values()) {
         double dx = Double.longBitsToDouble(death[1]) - entity.getX(), dz = Double.longBitsToDouble(death[2]) - entity.getZ();
         if (dx * dx + dz * dz < 36.0) {
            toEdge(level, entity);
            return;
         }
      }
   }

   private static void toEdge(ServerLevel level, Entity entity) {
      double r = Math.max(1.0, Math.sqrt(entity.getX() * entity.getX() + entity.getZ() * entity.getZ())), out = OUTER + 3.0;
      double x = entity.getX() / r * out, z = entity.getZ() / r * out;
      entity.setPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)) + 0.1, z);
      entity.setDeltaMovement(Vec3.ZERO);
   }

   /** /hollowcrown fog lift|restore <players>, for operators and tests. */
   private static void commands(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("hollowcrown").requires(source -> source.hasPermission(2))
            .then(Commands.literal("fog")
                  .then(Commands.literal("lift").then(Commands.argument("targets", EntityArgument.players()).executes(c -> set(c, true))))
                  .then(Commands.literal("restore").then(Commands.argument("targets", EntityArgument.players()).executes(c -> set(c, false)))))
            .then(WasteCommands.waste())
            // the six boss fights, for the whole world: all won, or all to be fought again
            .then(Commands.literal("citadel")
                  .then(Commands.literal("clear").executes(c -> {
                     CitadelFights.clear(c.getSource().getServer().overworld(), Clears.ALL);
                     c.getSource().sendSuccess(() -> Component.literal("The Citadel is cleared: the middle of the vault's floor leads down"), true);
                     return 1;
                  }))
                  // the ending's flowers, for looking at them without the descent
                  .then(Commands.literal("rest").executes(c -> {
                     CitadelState.rest(c.getSource().getServer().overworld());
                     c.getSource().sendSuccess(() -> Component.literal("The king is at rest: the valley blooms"), true);
                     return 1;
                  }))
                  .then(Commands.literal("reset").executes(c -> {
                     CitadelFights.reset(c.getSource().getServer().overworld());
                     c.getSource().sendSuccess(() -> Component.literal("The Citadel's six bosses stand again"), true);
                     return 1;
                  }))));
   }

   private static int set(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, boolean lifted)
         throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      int changed = 0;
      for (ServerPlayer player : EntityArgument.getPlayers(c, "targets")) {
         changed += lift(player, lifted) ? 1 : 0;
      }
      int count = changed;
      c.getSource().sendSuccess(() -> Component.translatable(lifted ? "command.hollow_crown.fog.lift" : "command.hollow_crown.fog.restore", count), true);
      return changed;
   }
}
