package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * A Lord who fights on a ground of its own out in the land ({@link AshPlan}). It is a {@link GateLord}: one attack at a
 * time, phases that no blow can skip and a turn between them, all in {@link #strike}, {@link #turning} and {@link #fight}.
 * Added here is what a gate gave: its phases, its exact numbers, a party's health, and the edge of its ground, beyond which
 * it sees nobody and nothing hurts it. The place, when it rises and when it comes back are the Hollow Crown's
 * ({@code LordGround}), which writes the ground into its data; without that its ground lies round where it was made.
 */
public abstract class AshLord extends GateLord {
   /** Shared with the Hollow Crown's LordGround by name only. */
   static final String GROUND = "hc_lord_ground", BEGUN = "hc_lord_begun";
   /** Blocks past its place's reach that still count as its ground. */
   static final int EDGE = 16;
   private static final ResourceLocation PARTY = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "ash_party");
   private int groundX, groundZ, reach;
   private boolean settled;
   private final Set<UUID> struck = new HashSet<>();
   private final List<FloorProp> props = new ArrayList<>();

   protected AshLord(EntityType<? extends AshLord> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
      this.phases(this.plan().row.phases());
   }

   /** Registers the Lord of a plan: the creature {@code <code>_lord}, its name for players {@code entity.solo_leveling.<code>_lord}. */
   protected static <T extends AshLord> DeferredHolder<EntityType<?>, EntityType<T>> lord(AshPlan plan, EntityType.EntityFactory<T> make, float wide, float high) {
      return FloorMob.type(plan.code(), "lord", make, wide, high);
   }

   public final AshPlan plan() {
      return AshPlan.of(this.getType().builtInRegistryHolder().key().location().getPath().substring(0, 3));
   }

   // ---------------------------------------------------------------- its ground

   @Override
   public void onAddedToLevel() {
      super.onAddedToLevel();
      if (!this.level().isClientSide && this.reach == 0) {
         CompoundTag ground = this.getPersistentData().getCompound(GROUND);
         boolean told = ground.getInt("reach") > 0;
         this.groundX = told ? ground.getInt("x") : this.getBlockX();
         this.groundZ = told ? ground.getInt("z") : this.getBlockZ();
         this.reach = told ? ground.getInt("reach") : 32;
         this.home = new BlockPos(this.groundX, told ? ground.getInt("y") : this.getBlockY(), this.groundZ);
      }
   }

   /** How far its place reaches from {@link #home}. */
   protected final int reach() {
      return this.reach;
   }

   protected final boolean onGround(double x, double z) {
      return this.reach == 0 || Math.hypot(x - this.groundX - 0.5, z - this.groundZ - 0.5) <= this.reach + EDGE;
   }

   /** The highest floor of this column: marks and props lie on the land, which is seldom level. */
   protected final double floorAt(double x, double z) {
      return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
   }

   /** A thing of its shapes on its ground, at blocks from the middle, on the floor there. It goes with the Lord. Make it {@code touchable} if hunters may strike it. */
   protected final FloorProp prop(String shape, double dx, double dz, float yaw, float size) {
      double x = this.home.getX() + 0.5 + dx, z = this.home.getZ() + 0.5 + dz;
      FloorProp prop = FloorProp.place((ServerLevel)this.level(), this.plan().code() + "/" + shape, x, this.floorAt(x, z), z, yaw, size, 0);
      this.props.add(prop);
      return prop;
   }

   /** It has just been put on its ground, asleep: stand its props. */
   protected void settles(ServerLevel level) {
   }

   /** Only those on its ground: whoever stands beyond is nobody to it. */
   @Override
   protected List<ServerPlayer> hunters(double reach) {
      List<ServerPlayer> all = super.hunters(reach);
      all.removeIf(p -> !this.onGround(p.getX(), p.getZ()));
      return all;
   }

   @Override
   protected ServerPlayer nearest() {
      ServerPlayer hunter = super.nearest();
      if (hunter != null && !this.onGround(hunter.getX(), hunter.getZ())) {
         this.prey(null);
         hunter = super.nearest();
      }
      return hunter;
   }

   @Override
   protected double reaches() {
      return 60.0;
   }

   /** It wakes for a hunter this near. */
   @Override
   protected double senses() {
      return 24.0;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || source.getEntity() != null && !this.onGround(source.getEntity().getX(), source.getEntity().getZ());
   }

   // ---------------------------------------------------------------- how strong it is

   /** Exactly its row's numbers; a hunter past level 100 lifts them as they lift the castle's bosses ({@link CitadelSpoils#level}). */
   final void measure(int hunter) {
      AshPlan.Row row = this.plan().row;
      int level = Math.max(row.level(), hunter), top = CitadelSpoils.TOP_LEVEL;
      Mobs.setLevel(this, level);
      // measured a second time, `exactly` would count the first time's modifier in
      for (var what : List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE)) {
         this.getAttribute(what).removeModifier(CitadelSpoils.RAISED);
      }
      CitadelSpoils.exactly(this, Attributes.MAX_HEALTH, row.health() * CitadelSpoils.past(Mobs.healthFactor(level, true), Mobs.healthFactor(top, true)));
      CitadelSpoils.exactly(this, Attributes.ATTACK_DAMAGE, row.attack() * CitadelSpoils.past(1.0 + Mobs.monsterDamage(level), 1.0 + Mobs.monsterDamage(top)));
      this.setHealth(this.getMaxHealth());
   }

   /** Six tenths more health for each hunter after the first, for the most that were on its ground at once: never twice, never less again. */
   final void party(int hunters) {
      var health = this.getAttribute(Attributes.MAX_HEALTH);
      double more = 0.6 * (Math.min(hunters, 8) - 1);
      AttributeModifier now = health.getModifier(PARTY);
      if (more <= 0.0 || now != null && now.amount() >= more - 1.0E-6) {
         return;
      }
      float share = this.getHealth() / this.getMaxHealth();
      health.addOrReplacePermanentModifier(new AttributeModifier(PARTY, more, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      this.setHealth(this.getMaxHealth() * share);
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected final void woken(ServerLevel level) {
      int strongest = this.hunters(200.0).stream().mapToInt(p -> Sys.data(p).level).max().orElse(1);
      if (strongest > Mobs.level(this) && this.getHealth() >= this.getMaxHealth()) {
         this.measure(strongest);
      }
      this.getPersistentData().putBoolean(BEGUN, true);
      this.begins(level);
   }

   /** It has just been woken, and the fight begins. */
   protected void begins(ServerLevel level) {
   }

   @Override
   protected void always(ServerLevel level) {
      if (!this.settled) {
         this.settled = true;
         this.settles(level);
      }
      super.always(level);
      if (!this.asleep() && this.tickCount % 20 == 0) {
         this.party(this.hunters(200.0).size());
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() != null && !this.onGround(source.getEntity().getX(), source.getEntity().getZ())) {
         return false; // from beyond it does not even wake
      }
      if (!this.level().isClientSide && source.getEntity() != null && source.getEntity().getTags().stream().anyMatch(t -> t.equals("hc_waste_life") || t.startsWith("hc_waste_elite_"))) {
         return false; // nor for the ash's everyday creatures (WasteHostiles): only hunters begin its fight
      }
      boolean hurt = super.hurt(source, amount);
      if (hurt && source.getEntity() instanceof ServerPlayer hunter) {
         this.struck.add(hunter.getUUID());
      }
      return hurt;
   }

   /** Who may open its chest: all who struck it in this fight, and those of their parties who stand on its ground. */
   private Set<UUID> earned(ServerLevel level) {
      Set<UUID> all = new HashSet<>(this.struck);
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         Party.Group group = Party.of(player);
         if (group != null && !player.isSpectator() && this.onGround(player.getX(), player.getZ()) && this.struck.stream().anyMatch(id -> Party.of(id) == group)) {
            all.add(player.getUUID());
         }
      }
      return all;
   }

   @Override
   public void die(DamageSource source) {
      boolean before = this.dead;
      if (!before && source.getEntity() instanceof ServerPlayer hunter) {
         this.struck.add(hunter.getUUID());
      }
      super.die(source);
      if (!before && this.dead && this.level() instanceof ServerLevel level) {
         this.clearFloor();
         Set<UUID> hunters = this.earned(level);
         if (!hunters.isEmpty()) {
            AshChest.leave(level, this, hunters);
         }
      }
   }

   @Override
   public void onRemovedFromLevel() {
      super.onRemovedFromLevel();
      this.props.forEach(FloorProp::discard);
      this.props.clear();
   }
}
