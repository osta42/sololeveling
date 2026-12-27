package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * The server's half of the picture and fight run of the 48 gates (client.GateWorldShots, runGateWorldsClient): opens a
 * real gate, stands the camera and the creatures of its {@link FloorPlan#views views}, and fights one through to its
 * chest with a hunter who cannot fall. Only used by that run.
 */
public final class GateTrial {
   public static final String P = "[solo_leveling gateworlds] ";
   private static final Logger LOG = LogUtils.getLogger();
   private static final int LONGEST = 20 * 900;
   private static final Map<String, Integer> SEEN = new TreeMap<>();
   private static final Map<Integer, Integer> LEFT = new HashMap<>();
   /** Where the hunter stood at the last blow that counted, and whether the newest one did. */
   private static Vec3 stand;
   private static boolean counted = true;
   private static final List<Mob> STOOD = new ArrayList<>();
   private static String what = "";
   private static Mob foe;
   private static int ticks, hits, taken, act, form, struck, ended, stones;
   private static float health, heaviest;
   private static boolean listening, fighting, rose;
   /** What a blow on the Lord does and how many ticks lie between two; 0 takes a small share of its health instead. */
   private static float blow;
   private static int each = 7, up, down;
   private static String chest = "", home = "";
   /** An ordinary hunter of the gate's rank: real swings of a sword of that rank, and the way between two foes takes time. */
   private static boolean plain, running;
   /** 1: the bench's Mage with scroll spells alone, 2: with Arcane Lance as well; the Lord is his, the rest falls as before. */
   private static int mage;
   private static int next;

   private GateTrial() {
   }

   /** Out of whatever gate they are in, and home. */
   public static void leave(ServerPlayer player) {
      fighting = false;
      foe = null;
      STOOD.clear();
      SealedGates.dropAll();
      ServerLevel home = player.getServer().overworld();
      BlockPos at = home.getSharedSpawnPos();
      player.setGameMode(GameType.CREATIVE);
      player.teleportTo(home, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, Set.of(), 0.0F, 0.0F);
      PlayerData data = Sys.data(player);
      data.num("sgate.in", 0);
      data.num("sgate.ban", 0);
      data.num("sgate.state", 0);
      data.extra.remove("sgate.snap");
      player.syncData(SoloLeveling.DATA);
   }

   /** A stone of this gate is raised by the hunter and opened. */
   public static void open(ServerPlayer player, GatePlan plan, GateRoll.Clear clear, GateRoll.Twist twist, int arrangement, boolean red) {
      Sys.setLevel(player, 160);
      Sys.data(player).num("sgate.ban", 0);
      what = plan.id + " " + clear + " " + twist + " arrangement " + arrangement + (red ? " red" : "");
      BlockPos at = player.blockPosition().offset(24 + 40 * stones++, 0, 24);
      player.serverLevel().getChunk(at);
      at = player.serverLevel().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
      SealedGates.Site site = SealedGates.placeAt(player.serverLevel(), at, plan.rank,
         new GateRoll.Roll(GateRoll.Environment.BARROW, clear, twist, red, plan.index, arrangement));
      LOG.info(P + "{}: opened {}", what, SealedGates.open(player, site));
   }

   // ---------------------------------------------------------------- in a world saved by an earlier version

   private static SealedGates.Site goal;
   private static int goalX, goalZ;

   /** To a gate the world already had: one from before the 48 places. */
   public static void toOld(ServerPlayer player) {
      Map<String, Integer> all = new TreeMap<>();
      goal = null;
      dice = -1;
      for (SealedGates.Site site : SealedGates.sites(player.getServer())) {
         all.merge("state " + site.state + (site.roll.world() == 0 ? " old" : " of the 48"), 1, Integer::sum);
         if (site.roll.world() == 0 && site.state <= SealedGates.OPEN
            && (goal == null || player.distanceToSqr(site.x, player.getY(), site.z) < player.distanceToSqr(goal.x, player.getY(), goal.z))) {
            goal = site;
         }
      }
      LOG.info(P + "the world's own gates: {}", all);
      if (goal == null) {
         LOG.info(P + "none of them can be entered: an old one is placed");
         BlockPos at = player.blockPosition().offset(24, 0, 24);
         player.serverLevel().getChunk(at);
         at = player.serverLevel().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
         goal = SealedGates.placeAt(player.serverLevel(), at, Rank.D,
            new GateRoll.Roll(GateRoll.Environment.BARROW, GateRoll.Clear.PURGE, GateRoll.Twist.NONE, false));
      }
      go(player, goal.x, goal.z);
   }

   /** Which chunk of the search was named last, -1 while an old gate is looked for; how many were tried; since when the ground is there. */
   private static int dice = -1, tries, waiting;
   /** Land the world already had when it was opened: no dice are thrown there. */
   private static final Set<String> KNOWN = new java.util.HashSet<>();
   private static final int TRIES = 5, PATIENCE = 20 * 30;

   /** A hunter saved dead cannot enter anything. */
   public static void revive(ServerPlayer player) {
      if (player.isDeadOrDying()) {
         LOG.info(P + "the hunter was saved dead: revived");
         player.connection.player = player.getServer().getPlayerList().respawn(player, false, net.minecraft.world.entity.Entity.RemovalReason.KILLED);
      }
   }

   /** To land nobody has seen, where the world's own dice put a gate. */
   public static void toNew(ServerPlayer player) {
      dice = tries = 0;
      KNOWN.clear();
      String[] files = player.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("region").toFile().list();
      KNOWN.addAll(files == null ? List.of() : List.of(files));
      nextNew(player);
   }

   /** The next chunk the dice name. As in play a gate may move off water, stay away where all is water, or yield to one close by. */
   private static void nextNew(ServerPlayer player) {
      goal = null;
      waiting = 0;
      long seed = player.serverLevel().getSeed();
      for (; tries < TRIES && dice < 40000; dice++) {
         int x = 420 + dice % 200, z = 420 + dice / 200;
         // only ground that was never made: the dice are thrown when a chunk is new
         if (SealedGates.holdsGate(seed, x, z) && !KNOWN.contains("r." + (x >> 5) + "." + (z >> 5) + ".mca")) {
            dice++;
            tries++;
            LOG.info(P + "the dice put a gate at {} {} (try {} of {})", x * 16 + 8, z * 16 + 8, tries, TRIES);
            go(player, x * 16 + 8, z * 16 + 8);
            return;
         }
      }
      LOG.error(P + "FAULT: no gate of the dice stood after {} tries", tries);
      dice = -2;
   }

   private static void go(ServerPlayer player, int x, int z) {
      goalX = x;
      goalZ = z;
      Sys.setLevel(player, 160);
      Sys.data(player).num("sgate.ban", 0);
      player.setGameMode(GameType.CREATIVE);
      player.getAbilities().flying = true;
      player.onUpdateAbilities();
      player.teleportTo(player.getServer().overworld(), x - 13.0, 150.0, z - 13.0, Set.of(), -45.0F, 20.0F);
   }

   /** Its stones stand; the hunter is set before them. */
   public static boolean built(ServerPlayer player) {
      if (dice == -2) {
         return false;
      }
      // off water a gate moves by up to 12 blocks, and is written down anew
      goal = SealedGates.sites(player.getServer()).stream().filter(s -> Math.abs(s.x - goalX) <= 12 && Math.abs(s.z - goalZ) <= 12)
         .min(Comparator.comparingInt(s -> Math.abs(s.x - goalX) + Math.abs(s.z - goalZ))).orElse(null);
      if (goal == null || goal.state != SealedGates.OPEN) {
         boolean ground = player.serverLevel().getChunkSource().getChunkNow(goalX >> 4, goalZ >> 4) != null;
         if (ground && waiting == 0) {
            waiting = player.getServer().getTickCount();
         }
         boolean late = waiting > 0 && player.getServer().getTickCount() - waiting > PATIENCE;
         if (goal != null && goal.state == SealedGates.SKIPPED) {
            LOG.info(P + "left {} {}: SKIPPED, water at all seven spots", goalX, goalZ);
         } else if (goal == null && late) {
            var close = SealedGates.sites(player.getServer()).stream().filter(s -> Math.abs(s.x - goalX) < SealedGates.SPACING && Math.abs(s.z - goalZ) < SealedGates.SPACING).findFirst();
            if (close.isPresent()) {
               LOG.info(P + "left {} {}: none recorded, the gate at {} {} (state {}) is closer than {}", goalX, goalZ, close.get().x, close.get().z, close.get().state, SealedGates.SPACING);
            } else {
               LOG.error(P + "FAULT: {} {}: none recorded, and no other gate near", goalX, goalZ);
            }
         } else {
            if (late && (player.getServer().getTickCount() - waiting) % 200 == 1) {
               LOG.error(P + "FAULT: {} {}: recorded and not built, state {}", goalX, goalZ, goal.state);
            }
            return false;
         }
         if (dice >= 0) {
            nextNew(player);
         } else {
            toOld(player);
         }
         return false;
      }
      if (goal.x != goalX || goal.z != goalZ) {
         LOG.info(P + "it moved off water, from {} {}", goalX, goalZ);
      }
      what = "rank " + goal.rank + " " + goal.roll;
      LOG.info(P + "stones at {} {} {}: {}", goal.x, goal.y, goal.z, what);
      player.teleportTo(player.serverLevel(), goal.x - 10.0, goal.y + 5.0, goal.z - 10.0, Set.of(), -45.0F, 12.0F);
      return true;
   }

   private static Vec3 from;
   private static int steps;

   /** Into an old gate, from its entrance towards its hall: each room's creatures come when a hunter is near. */
   public static void walk(ServerPlayer player) {
      from = player.position();
      steps = 0;
      player.getAbilities().flying = true;
      player.onUpdateAbilities();
   }

   /** Creatures have come. */
   public static boolean met(ServerPlayer player) {
      BlockPos to = SealedGates.chestSpot(player);
      if (to == null || from == null) {
         return false;
      }
      List<Mob> mobs = SealedGates.mobsOf(player);
      if (!mobs.isEmpty()) {
         LOG.info(P + "{}: {} creatures {} blocks from the entrance: {}", what, mobs.size(), Math.round(player.position().distanceTo(from)), mobs.stream().map(GateTrial::name).distinct().toList());
         return true;
      }
      if (steps++ % 10 == 0 && steps < 600) {
         Vec3 at = from.lerp(Vec3.atBottomCenterOf(to), steps / 600.0);
         player.teleportTo(player.serverLevel(), at.x, at.y + 1.0, at.z, Set.of(), -90.0F, 5.0F);
      }
      return false;
   }

   public static void enter(ServerPlayer player) {
      if (goal == null || goal.state != SealedGates.OPEN) {
         LOG.error(P + "FAULT: no open gate to enter");
         return;
      }
      LOG.info(P + "{}: opened {}", what, SealedGates.open(player, goal));
   }

   public static boolean stands(ServerPlayer player) {
      boolean in = SealedGates.runState(player) == SealedGates.ACTIVE;
      if (in) {
         LOG.info(P + "{}: entered, {} creatures, one of the 48: {}", what, SealedGates.mobsOf(player).size(), SealedGates.stageOf(player) != null);
      }
      return in;
   }

   /** The hunter stands in it and its fight has begun. */
   public static boolean in(ServerPlayer player) {
      return SealedGates.runState(player) == SealedGates.ACTIVE && SealedGates.stageOf(player) != null;
   }

   /** One of the gate's own views, with its creature stood six blocks before the camera, as on the floors. */
   public static void view(ServerPlayer player, GatePlan plan, FloorPlan.View view) {
      GateStage stage = SealedGates.stageOf(player);
      if (stage == null) {
         LOG.error(P + "{}: no gate for view {}", what, view.name());
         return;
      }
      STOOD.forEach(Mob::discard);
      STOOD.clear();
      player.setGameMode(GameType.CREATIVE);
      player.getAbilities().flying = true;
      player.onUpdateAbilities();
      Vec3 eye = stage.world(view.x(), view.y(), view.z());
      player.teleportTo(player.serverLevel(), eye.x, eye.y, eye.z, Set.of(), view.yaw(), view.pitch());
      if (view.act() < 0 || view.creature() == null) {
         return;
      }
      FloorMob one = creature(stage, plan, view);
      if (one == null) {
         LOG.error(P + "{}: no creature {}", what, view.creature());
         return;
      }
      double a = Math.toRadians(view.yaw()), far = Math.max(6.0, one.getBbWidth() + one.getBbHeight() * 1.1);
      one.rouse();
      one.moveTo(eye.x - Math.sin(a) * far, eye.y, eye.z + Math.cos(a) * far, view.yaw() + 180.0F, 0.0F);
      one.yBodyRot = view.yaw() + 180.0F;
      one.setYHeadRot(view.yaw() + 180.0F);
      one.show(view.act());
   }

   @SuppressWarnings("unchecked")
   private static FloorMob creature(GateStage stage, GatePlan plan, FloorPlan.View view) {
      String name = plan.code() + "_" + view.creature().replaceFirst("^" + plan.code() + "_", "");
      for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
         var key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
         if (key.getNamespace().equals(SoloLeveling.MODID) && key.getPath().equals(name)) {
            if (stage.lord() != null && stage.lord().getType() == type) {
               return (FloorMob)stage.lord();
            }
            if (type.create(stage.level) instanceof GateLord probe) {
               probe.discard();
               plan.lord(stage);
               return stage.lord() instanceof FloorMob lord ? lord : null;
            }
            FloorMob made = stage.add(99, (EntityType<? extends FloorMob>)type, view.x(), view.y(), view.z(), 0.0F);
            if (made != null) {
               STOOD.add(made);
            }
            return made;
         }
      }
      return null;
   }

   // ---------------------------------------------------------------- a whole fight

   private static void blow(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
      if (fighting && event.getEntity() instanceof ServerPlayer player) {
         taken++;
         heaviest = Math.max(heaviest, event.getNewDamage());
         String from = event.getSource().getEntity() instanceof FloorMob mob ? name(mob) + " " + mob.form() + ":" + mob.act() : event.getSource().getMsgId();
         SEEN.merge("hit by " + from, 1, Integer::sum);
         event.setNewDamage(Math.min(event.getNewDamage(), player.getHealth() * 0.5F));
      }
   }

   /** As {@link #fight(ServerPlayer)}, with the blows of a strong hunter: how long the Lord lasts is what is asked. */
   public static void fight(ServerPlayer player, float damage, int ticksEach) {
      fight(player);
      blow = damage;
      each = ticksEach;
   }

   public static void fight(ServerPlayer player) {
      blow = 0.0F;
      each = 7;
      up = down = 0;
      chest = home = "not reached";
      if (!listening) {
         listening = true;
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, GateTrial::blow);
      }
      player.setGameMode(GameType.SURVIVAL);
      SEEN.clear();
      LEFT.clear();
      plain = running = false;
      mage = 0;
      next = 0;
      stand = null;
      counted = true;
      foe = null;
      fighting = true;
      rose = false;
      ticks = hits = taken = act = form = struck = ended = 0;
      heaviest = 0.0F;
      LOG.info(P + "{}: fight begins with {} creatures", what, SealedGates.mobsOf(player).size());
      wears(player);
   }

   /** A hunter who has just reached the gate's rank, in plain gear of it, no skills, no job, nothing in the bag. */
   public static void plain(ServerPlayer player, GatePlan plan) {
      PlayerData data = Sys.data(player);
      for (String key : List.copyOf(data.extra.getAllKeys())) {
         if (!key.startsWith("sgate.") && !key.startsWith("summon.")) { // summon: where the way out leads
            data.extra.remove(key);
         }
      }
      java.util.Arrays.fill(data.stats, 0);
      int level = plan.rank.level, points = Sys.pointsAt(level), mastery = Math.min(Mastery.MAX_LEVEL, level / 10);
      data.stats[Stat.STRENGTH.ordinal()] = BalanceSim.ranksFor(points / 2);
      data.stats[Stat.VITALITY.ordinal()] = BalanceSim.ranksFor(points / 4);
      data.stats[Stat.INTELLIGENCE.ordinal()] = BalanceSim.ranksFor(points / 4);
      data.num(Mastery.Weapon.SWORD.dataKey(), 100 * mastery * mastery);
      player.getInventory().clearContent();
      player.removeAllEffects();
      if (net.neoforged.fml.ModList.get().isLoaded("curios")) {
         player.getServer().getCommands().performPrefixedCommand(player.getServer().createCommandSourceStack(), "curios clear " + player.getScoreboardName());
      }
      net.minecraft.world.item.ItemStack[] set = GearBalance.ordinary(player.serverLevel(), plan.rank);
      net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.entity.EquipmentSlot.HEAD,
         net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
      player.getInventory().selected = 0;
      for (int i = 0; i < slots.length; i++) {
         player.setItemSlot(slots[i], set[i]);
      }
      Sys.setLevel(player, level);
      Sys.applyAttributes(player);
      GearGrades.refresh(player);
      player.setHealth(player.getMaxHealth());
      fight(player);
      plain = true;
   }

   /** How long the Lord stands against the bench's Mage alone. */
   public static void mage(ServerPlayer player, boolean skills) {
      MageSim.enter(player);
      fight(player);
      blow = 1.0F;
      mage = skills ? 2 : 1;
   }

   private static void wears(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      List<String> worn = new java.util.ArrayList<>();
      player.getAllSlots().forEach(stack -> worn.add(stack.isEmpty() ? "-" : BuiltInRegistries.ITEM.getKey(stack.getItem()) + " \"" + stack.getHoverName().getString() + "\""));
      LOG.info(P + "{}: HUNTER level {} stats {} health {} armour {} swing {} speed {} wears {}", what, data.level, java.util.Arrays.toString(data.stats), player.getMaxHealth(),
         player.getArmorValue(), player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
         player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED), worn);
   }

   /** One tick of an ordinary hunter: he runs there (5.6 blocks a second), then swings when his arm is ready, and the swing takes everything before him. */
   private static void swings(ServerPlayer player, GateStage stage) {
      if (ticks < next) {
         return;
      }
      if (ticks == 60 || ticks == 100) {
         wears(player);
      }
      double reach = 2.4 + foe.getBbWidth() * 0.5, far = player.position().distanceTo(foe.position()) - reach - 1.0;
      if (!running && far > 0.5) {
         running = true;
         next = ticks + (int)Math.ceil(far / 0.28);
         return;
      }
      running = false;
      Vec3 to = foe.position().subtract(player.position());
      double l = Math.max(0.1, to.horizontalDistance());
      double x = foe.getX() - to.x / l * reach, z = foe.getZ() - to.z / l * reach;
      player.teleportTo(player.serverLevel(), x, foe.getY() + 0.1, z, (float)Math.toDegrees(Math.atan2(foe.getZ() - z, foe.getX() - x)) - 90.0F, -12.0F);
      // Sharpness III, as an ordinary sword has it
      float swing = (float)player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) + 2.0F;
      counted = false;
      for (Mob one : List.copyOf(SealedGates.mobsOf(player))) {
         Vec3 at = one.position().subtract(player.position());
         double d = at.horizontalDistance();
         if (one != foe && (!one.isAlive() || Math.abs(at.y) > 3.0 || d - one.getBbWidth() * 0.5 > 3.0 || d > 0.5 && (at.x * to.x + at.z * to.z) / (d * l) < 0.5)) {
            continue;
         }
         boolean hit = one.hurt(player.serverLevel().damageSources().playerAttack(player), swing);
         hits += hit ? 1 : 0;
         counted |= hit && one == foe;
      }
      if (counted) {
         stand = player.position();
      }
      next = ticks + Math.max(1, (int)Math.round(20.0 / Math.max(0.2, player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED))));
   }

   /** The Lord is down and the place is ending. */
   public static boolean ending(ServerPlayer player) {
      GateStage stage = SealedGates.stageOf(player);
      return stage != null && stage.won;
   }

   /** One tick of the fight. True when it is over, or has gone on too long. */
   public static boolean step(ServerPlayer player) {
      GateStage stage = SealedGates.stageOf(player);
      int state = SealedGates.runState(player);
      ticks++;
      if (stage == null || state != SealedGates.ACTIVE || ticks > LONGEST) {
         // the chest is opened as a hunter would, then the way out is taken
         if (state == SealedGates.EXITING && ended++ < 400) {
            out(player, ended);
            return false;
         }
         if (ended > 0) {
            home = player.level() == player.getServer().overworld() && SealedGates.stageOf(player) == null ? "home" : "NOT HOME, in " + player.level().dimension().location();
         }
         LOG.info(P + "RESULT {} {} after {} ticks: {} blows struck, {} taken (the heaviest {}); Lord rose {}; seen {}", what, ended > 0 ? "WON" : "NOT WON",
            ticks, hits, taken, heaviest, rose, SEEN);
         LOG.info(P + "OUT {}: chest {}; way out: {}", what, chest, home);
         if (up > 0 && down > 0) {
            LOG.info(P + "LORD {}: {} seconds from rising to falling, blows of {}", what, (down - up) / 20.0F, blow > 0.0F ? blow + " every " + each + " ticks" : "a share of its health");
         }
         if (mage > 0) {
            LOG.info(P + "{}: the Mage cast {}", what, MageSim.told());
         }
         if (ticks > LONGEST && stage != null) {
            LOG.info(P + "{}: left alive {}", what, SealedGates.mobsOf(player).stream().filter(Mob::isAlive).map(m -> name(m) + " at " + place(stage, m)).toList());
         }
         fighting = false;
         return true;
      }
      player.setHealth(player.getMaxHealth());
      player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 40, 0, false, false));
      if (up > 0 && down == 0 && (stage.won || !stage.lord().isAlive())) {
         down = ticks;
      }
      if (stage.won) {
         if (ticks % 30 == 0) {
            LOG.info(P + "{}: t{} ending, mood {}, the hunter at {}", what, ticks, stage.mood(), place(stage, player));
         }
         return false;
      }
      if (stage.clear == GateRoll.Clear.HOLD && ticks % 200 == 0) {
         LOG.info(P + "{}: t{} the anchor has {} left", what, ticks, stage.anchor());
      }
      if (stage.lord() != null && !rose) {
         rose = true;
         up = ticks;
         LOG.info(P + "{}: t{} the Lord rises with {} health at {}", what, ticks, stage.lord().getHealth(), place(stage, stage.lord()));
      }
      if (foe == null || !foe.isAlive()) {
         foe = SealedGates.mobsOf(player).stream().filter(Mob::isAlive)
            .min(Comparator.<Mob>comparingInt(m -> LEFT.getOrDefault(m.getId(), 0)).thenComparingDouble(player::distanceToSqr)).orElse(null);
         if (foe == null) {
            // all down: to the Lord's ground, or to what is held, and wait
            if (ticks % 40 == 0) {
               BlockPos go = stage.clear == GateRoll.Clear.HOLD ? stage.gate.anchor(stage.arrangement) : stage.gate.heart();
               Vec3 at = stage.world(go.getX(), go.getY(), go.getZ());
               player.teleportTo(player.serverLevel(), at.x + 2.0, at.y + 0.1, at.z, player.getYRot(), -10.0F);
            }
            return false;
         }
         health = foe.getHealth();
         struck = ticks;
      }
      if (foe instanceof FloorMob one && (one.act() != act || one.form() != form)) {
         act = one.act();
         form = one.form();
         SEEN.merge(name(foe) + " " + form + ":" + act, 1, Integer::sum);
         if (foe == stage.lord()) {
            LOG.info(P + "{}: t{} Lord form {} act {} health {} at {}", what, ticks, form, act, foe.getHealth(), place(stage, foe));
         }
      }
      if (foe.getHealth() < health) {
         struck = ticks;
      } else if (ticks - struck > 200) {
         LOG.info(P + "{}: t{} no blow counts on {} at {}, left for now", what, ticks, name(foe), place(stage, foe));
         LEFT.merge(foe.getId(), 1, Integer::sum);
         foe = null;
         return false;
      }
      health = foe.getHealth();
      if (mage > 0 && ticks >= 60 && foe == stage.lord() && foe.deathTime == 0) {
         if (ticks % 20 == 0) {
            Vec3 to = foe.position().subtract(player.position());
            if (to.length() > 9.0 + foe.getBbWidth() || to.length() < 2.0 + foe.getBbWidth() * 0.5) {
               player.teleportTo(player.serverLevel(), foe.getX(), foe.getY() + 0.1, foe.getZ() + 6.0 + foe.getBbWidth() * 0.5, 180.0F, 0.0F);
            }
         }
         MageSim.fight(foe, mage == 2);
         return false;
      }
      if (ticks < 60 || !plain && ticks % each != 0 || foe.deathTime > 0) {
         return false;
      }
      if (!counted && stand != null && foe.getY() > stand.y + 12.0) {
         // gone up where nobody can follow: he comes back only to a hunter who stands on ground
         player.teleportTo(player.serverLevel(), stand.x, stand.y, stand.z, player.getYRot(), -30.0F);
         if (ticks % 200 < each) {
            LOG.info(P + "{}: t{} {} is up and away, the hunter waits at {}", what, ticks, name(foe), place(stage, player));
         }
         return false;
      }
      if (plain) {
         swings(player, stage);
         return false;
      }
      double a = ticks * 0.02, r = 2.4 + foe.getBbWidth() * 0.5;
      double x = foe.getX() + Math.sin(a) * r, z = foe.getZ() + Math.cos(a) * r;
      player.teleportTo(player.serverLevel(), x, foe.getY() + 0.1, z, (float)Math.toDegrees(Math.atan2(foe.getZ() - z, foe.getX() - x)) - 90.0F, -12.0F);
      foe.invulnerableTime = 0;
      counted = foe.hurt(player.serverLevel().damageSources().playerAttack(player), foe == stage.lord() && blow > 0.0F ? blow : foe.getMaxHealth() * (foe == stage.lord() ? 0.012F : blow > 0.0F ? 0.5F : 0.08F));
      if (counted) {
         hits++;
         stand = player.position();
      }
      return false;
   }

   /** The chest by a right click, then yes to the question at the way out. */
   private static void out(ServerPlayer player, int tick) {
      if (tick == 20) {
         BlockPos at = SealedGates.chestSpot(player);
         if (at == null) {
            chest = "MISSING";
            return;
         }
         player.teleportTo(player.serverLevel(), at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, player.getYRot(), 60.0F);
         player.gameMode.useItemOn(player, player.level(), net.minecraft.world.item.ItemStack.EMPTY, net.minecraft.world.InteractionHand.MAIN_HAND,
            new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(at), net.minecraft.core.Direction.UP, at, false));
         if (player.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu) {
            List<String> held = new ArrayList<>();
            for (int i = 0; i < menu.getContainer().getContainerSize(); i++) {
               var stack = menu.getContainer().getItem(i);
               if (!stack.isEmpty()) {
                  held.add(stack.getCount() + " " + BuiltInRegistries.ITEM.getKey(stack.getItem()));
               }
            }
            chest = held.isEmpty() ? "EMPTY" : held.toString();
         } else {
            chest = "DID NOT OPEN on " + player.level().getBlockState(at);
         }
      } else if (tick == 80) {
         player.closeContainer();
      } else if (tick == 100) {
         int asked = Party.promptOf(player.getUUID());
         home = Party.answer(player, asked, true) ? "asked" : "NOBODY ASKED";
         // the hunter's own game closes the question when they press the key; here nobody presses one
         net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new Net.Prompt(asked, Party.PROMPT_CLOSE, 0, 0, 0, 0, ""));
      }
   }

   private static String name(Mob mob) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
   }

   private static String place(GateStage stage, net.minecraft.world.entity.Entity mob) {
      return Math.round(stage.x(mob.getX())) + " " + Math.round(stage.y(mob.getY())) + " " + Math.round(stage.z(mob.getZ()));
   }
}
