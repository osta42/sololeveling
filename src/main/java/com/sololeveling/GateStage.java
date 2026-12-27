package com.sololeveling;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** One party's time in one of the 48 gates: a floor's stage, and what a gate has besides (its roll, its Lord, its size of party). */
public final class GateStage extends FloorStage {
   private static final int WAVES = 100;
   public final GatePlan gate;
   public final GateRoll.Clear clear;
   public final GateRoll.Twist twist;
   public final boolean red;
   /** 0 or 1: which of its two arrangements this is. */
   public final int arrangement;
   /** Hunters who came in. */
   public final int party;
   private final List<Mob> creatures;
   private final Consumer<Mob> settler;
   private final Set<Integer> placed = new HashSet<>();
   private final Map<Mob, Vec3> spots = new HashMap<>();
   private final Set<Mob> guests = new HashSet<>();
   private final Supplier<List<ServerPlayer>> inside;
   private int wave;
   private int mood, moodAt;
   private boolean found;
   /** In a hold: whether creatures with no hunter near go for the anchor. False while it is out of their reach. */
   public boolean drawn = true;
   /** Kept by the gate's rules: what is left of the anchor, 100 to 0, and ticks left of the time limit, -1 for none. */
   int anchor = 100, timeLeft = -1;
   Mob lord;

   GateStage(ServerLevel level, GatePlan plan, BlockPos middle, List<Mob> mobs, Supplier<List<ServerPlayer>> players, Supplier<List<ServerPlayer>> inside, GateRoll.Roll roll,
      int party, Consumer<Mob> settler) {
      super(level, plan, middle, mobs, players);
      this.inside = inside;
      this.gate = plan;
      this.clear = roll.clear();
      this.twist = roll.twist();
      this.red = roll.red();
      this.arrangement = roll.arrangement();
      this.party = Math.max(1, party);
      this.creatures = mobs;
      this.settler = settler;
   }

   // ---------------------------------------------------------------- what the client is told

   /**
    * How the place looks from now on: any number of the gate's own. Its art sees it, with the ticks since it changed, in
    * sky, fog and light ({@code FloorArt.mood()}, {@code moodSince}). 0 at first.
    */
   public void mood(int mood) {
      if (mood != this.mood) {
         this.mood = mood;
         this.moodAt = (int)this.level.getGameTime();
         for (ServerPlayer player : this.watchers()) {
            this.tell(player);
         }
      }
   }

   public int mood() {
      return this.mood;
   }

   void tell(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      data.num("sgate.mood", this.mood);
      data.num("sgate.moodat", this.moodAt);
      player.syncData(SoloLeveling.DATA);
   }

   /** Everyone inside, the fallen who only watch too: {@link #everyone} are those on their feet. Move both when the place moves its hunters. */
   public List<ServerPlayer> watchers() {
      return this.inside.get();
   }

   /** What is left of the anchor of a hold, 100 to 0. */
   public int anchor() {
      return this.anchor;
   }

   /** Ticks left under the twist of a time limit, or -1. */
   public int timeLeft() {
      return this.timeLeft;
   }

   @Override
   int bottom() {
      return this.gate.fallBelow(this);
   }

   @Override
   boolean safe(double x, double y, double z) {
      return this.gate.safe(this, x, y, z);
   }

   @Override
   BlockPos back() {
      return this.gate.back(this);
   }

   // ---------------------------------------------------------------- how many

   /** So many for one hunter, and a third again for each hunter more. */
   public int count(int alone) {
      return (int)Math.round(alone * (1.0 + (this.party - 1) / 3.0));
   }

   /**
    * In a hold: what one creature at the anchor takes from it every ten ticks, of 100; an elite takes one more. One hunter
    * alone needs six or seven seconds for a creature while others stand there: measured on 2026-12-26, 12 of the 17 older
    * holds could not be won at 2 each.
    */
   public int wear() {
      return this.party <= 2 ? 1 : 2;
   }

   /** However many stand there, no more than this is taken in ten ticks. */
   public int mostWear() {
      return 2 * this.party;
   }

   /** What the anchor gets back each time a wave is beaten, for one or two hunters. */
   public int mends() {
      return this.party <= 2 ? 12 : 0;
   }

   /** So many elites, or twice that (two at least) under the twist of double elites. */
   public int elites(int usual) {
      return this.twist == GateRoll.Twist.DOUBLE_ELITES ? Math.max(2, usual * 2) : usual;
   }

   /** The most that should be awake together: six for one hunter, two more for each hunter more. */
   public int most() {
      return 4 + 2 * this.party;
   }

   public int awake() {
      return (int)this.creatures.stream().filter(m -> m.isAlive() && !(m instanceof FloorMob one && one.asleep())).count();
   }

   // ---------------------------------------------------------------- creatures

   @Override
   public <T extends FloorMob> T add(int group, EntityType<T> type, double x, double y, double z, float yaw) {
      T mob = super.add(group, type, x, y, z, yaw);
      if (mob != null) {
         this.placed.add(group);
         this.spots.put(mob, mob.position());
      }
      return mob;
   }

   @Override
   void settle(Mob mob) {
      this.settler.accept(mob);
   }

   /** This group has been put down and none of it is left. */
   boolean over(int group) {
      return this.placed.contains(group) && this.down(group);
   }

   /** The group of the wave that is coming now. */
   public int waveGroup() {
      return WAVES + this.wave;
   }

   void wave(int wave) {
      if (this.wave == 0) {
         // whoever stood here before the first wave (a guest in the side way) is no part of any
         this.guests.addAll(this.creatures);
      }
      this.wave = wave;
   }

   /** Nothing of the last wave is left. Before the first: always. */
   boolean waveOver() {
      return this.wave == 0 || this.creatures.stream().noneMatch(m -> m.isAlive() && !this.guests.contains(m));
   }

   /** Puts a creature somewhere else at once (a Lord drawing back in a hunt); if it later falls out of the place it comes back to there. */
   public void move(Mob mob, double x, double y, double z) {
      Vec3 at = this.world(x, y, z);
      mob.getNavigation().stop();
      mob.teleportTo(at.x, at.y, at.z);
      this.spots.put(mob, at);
   }

   /**
    * One of the pack's own creatures, by its id: {@code cataclysm:coralssus}. Null if its mod is not in this game, so there
    * must always be something of ours to take its place.
    */
   public Mob pack(String id, double x, double y, double z, float yaw) {
      ResourceLocation key = ResourceLocation.tryParse(id);
      if (key == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(key)) {
         return null;
      }
      Entity made = BuiltInRegistries.ENTITY_TYPE.get(key).create(this.level);
      if (!(made instanceof Mob mob)) {
         if (made != null) {
            made.discard();
         }
         return null;
      }
      Vec3 at = this.world(x, y, z);
      mob.moveTo(at.x, at.y, at.z, yaw, 0.0F);
      mob.yBodyRot = mob.yHeadRot = yaw;
      this.settle(mob);
      this.creatures.add(mob);
      this.spots.put(mob, mob.position());
      return mob;
   }

   /** Killing this one pays no XP and counts for nothing: a creature raised a second time, or one called without end. */
   public static void worthless(Mob mob) {
      mob.addTag(WORTHLESS);
   }

   static final String WORTHLESS = "sl_worthless";

   // ---------------------------------------------------------------- the Lord

   /** The Lord rises here, awake: a creature of ours. */
   public <T extends GateLord> T lord(EntityType<T> type, double x, double y, double z, float yaw) {
      T mob = type.create(this.level);
      if (mob == null) {
         return null;
      }
      this.lord = mob;
      mob.phases(this.gate.phases(this.red));
      mob.join(this, 0);
      Vec3 at = this.world(x, y, z);
      mob.moveTo(at.x, at.y, at.z, yaw, 0.0F);
      mob.yBodyRot = mob.yHeadRot = yaw;
      this.settle(mob);
      this.hardy(mob);
      this.creatures.add(mob);
      this.spots.put(mob, mob.position());
      mob.rouse();
      return mob;
   }

   /** The Lord rises here: a boss of the pack, by its id. Null if its mod is not in this game. */
   public Mob lord(String id, double x, double y, double z, float yaw) {
      Mob mob = this.pack(id, x, y, z, yaw);
      if (mob != null) {
         this.lord = mob;
         mob.setCustomName(this.gate.lordTitle().copy().withColor(this.gate.color & 0xFFFFFF));
         this.hardy(mob);
      }
      return mob;
   }

   /** The Lord, or null before it has risen. */
   public Mob lord() {
      return this.lord;
   }

   /** A Lord has six tenths more health for each hunter after the first. */
   private void hardy(Mob mob) {
      var health = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
      if (health != null && this.party > 1) {
         health.addOrReplacePermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_party"),
            0.6 * (this.party - 1), net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
      mob.setHealth(mob.getMaxHealth());
   }

   // ---------------------------------------------------------------- the gate

   /** The gate's one hidden thing has been found: the first time, one piece of the gate's own spoils for the finder. It counts for those who stand by them too. */
   public void find(ServerPlayer finder) {
      if (this.found) {
         return;
      }
      this.found = true;
      for (ServerPlayer hunter : this.hunters()) {
         if (hunter == finder || hunter.distanceToSqr(finder) < 24.0 * 24.0) {
            Sys.data(hunter).add("sgate.found", 1);
         }
      }
      ItemStack stack = GateSpoils.find(this.gate.rank, this.red, this.level.getRandom());
      if (!finder.getInventory().add(stack)) {
         finder.drop(stack, false);
      }
      this.level.playSound(null, finder.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.PLAYERS, 1.2F, 0.8F);
   }

   /** In a hold, creatures with no hunter near go for what is defended. Not once the Lord is there: from then on all come for the hunters. */
   @Override
   boolean draws(FloorMob mob, ServerPlayer hunter) {
      if (!this.drawn || this.lord != null || this.clear != GateRoll.Clear.HOLD || mob == this.lord || mob.distanceToSqr(hunter) < 10.0 * 10.0) {
         return false;
      }
      BlockPos anchor = this.gate.anchor(this.arrangement);
      Vec3 at = this.world(anchor.getX(), anchor.getY(), anchor.getZ());
      if (mob.isNoGravity()) {
         // what flies has no path over the ground: it steers straight for a point above the anchor
         if (mob.distanceToSqr(at.x, at.y + 2.0, at.z) > 6.0) {
            mob.getMoveControl().setWantedPosition(at.x, at.y + 2.0, at.z, 1.1);
         }
      } else if (mob.distanceToSqr(at) > 4.0 && (mob.tickCount % 10 == 0 || mob.getNavigation().isDone())) {
         mob.getNavigation().moveTo(at.x, at.y, at.z, 1.1);
      }
      return true;
   }

   @Override
   void tick() {
      super.tick();
      if (this.age % 20 == 0) {
         this.spots.keySet().removeIf(mob -> !mob.isAlive());
         // whatever has fallen out of the place comes back to where it stood: a gate must always be winnable
         this.spots.forEach((mob, at) -> {
            if (this.strayed(mob, at)) {
               mob.setDeltaMovement(Vec3.ZERO);
               mob.fallDistance = 0.0F;
               mob.teleportTo(at.x, at.y, at.z);
            }
         });
      }
      if (this.age % 40 == 1) {
         BlockPos heart = this.gate.heart();
         Floors.hold(this.level, this.middle.offset(heart));
      }
   }

   /** Out of the place, or stood where a hunter is set back at once and so could never get at it (a gully, a moat). */
   boolean strayed(Mob mob, Vec3 at) {
      double y = this.y(mob.getY());
      if (y < this.bottom() - 4) {
         return true;
      }
      return y < this.bottom() && this.y(at.y) >= this.bottom() && mob.onGround() && !mob.isNoGravity() && !mob.noPhysics
         && !(mob instanceof FloorMob one && one.act() > FloorMob.SLEEP);
   }
}
