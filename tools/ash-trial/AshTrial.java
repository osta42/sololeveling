package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

/**
 * Vael in the game: pictures of his place and of each attack, and whole fights by a hunter of his level in plain gear of the
 * rank who walks, sees the warnings and answers most of them. Copied in by tools/ash-trial.sh for its run only.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class AshTrial {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[ash trial] ", PARTS = System.getProperty("sololeveling.ashtrial");
   private static final int X = -2380, Z = -560;
   private static final double WALK = 0.27;
   /** The client half reads and clears these. */
   public static volatile String shot;
   public static volatile boolean ready, over;
   public static volatile int settle = 8;

   private record Step(String name, BooleanSupplier done) {
   }

   private static final List<Step> STEPS = new ArrayList<>();
   private static int at, ticks;
   private static MinecraftServer server;
   private static ServerLevel level;
   private static ServerPlayer me;
   private static FakePlayer friend;
   private static boolean planned;

   private AshTrial() {
   }

   private static void add(String name, BooleanSupplier done) {
      STEPS.add(new Step(name, done));
   }

   private static void once(String name, Runnable act) {
      add(name, () -> {
         act.run();
         return true;
      });
   }

   private static void wait(int many) {
      add("wait", () -> ticks >= many);
   }

   private static double ground(double x, double z) {
      return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
   }

   private static AshLordVael.Lord lord() {
      List<AshLordVael.Lord> all = level.getEntitiesOfClass(AshLordVael.Lord.class, new AABB(X - 70, -60, Z - 70, X + 70, 300, Z + 70));
      return all.isEmpty() ? null : all.getFirst();
   }

   @SubscribeEvent
   static void tick(ServerTickEvent.Post event) {
      if (PARTS == null || over || !ready || event.getServer().getPlayerList().getPlayers().isEmpty()) {
         return;
      }
      server = event.getServer();
      level = server.overworld();
      me = server.getPlayerList().getPlayers().getFirst();
      try {
         if (!planned) {
            planned = true;
            plan();
         }
         if (at >= STEPS.size()) {
            LOG.info(P + "THE END");
            over = true;
            return;
         }
         ticks++;
         if (STEPS.get(at).done.getAsBoolean()) {
            at++;
            ticks = 0;
         } else if (ticks > 20 * 60 * 15) {
            LOG.error(P + "TRIAL ERROR: {} takes too long", STEPS.get(at).name);
            at++;
            ticks = 0;
         }
      } catch (Throwable t) {
         LOG.error(P + "TRIAL ERROR at " + (at < STEPS.size() ? STEPS.get(at).name : "?"), t);
         over = true;
      }
   }

   // ---------------------------------------------------------------- the plan

   private static void plan() {
      once("rules", () -> {
         GameRules rules = level.getGameRules();
         rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
         rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
         rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
         rules.getRule(GameRules.RULE_KEEPINVENTORY).set(true, server);
         level.setWeatherParameters(99999, 0, false, false);
         try { // the pack lifts the game's limit of 1,024 health
            var most = net.minecraft.world.entity.ai.attributes.RangedAttribute.class.getDeclaredField("maxValue");
            most.setAccessible(true);
            most.setDouble(Attributes.MAX_HEALTH.value(), 1000000.0);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
         level.setDayTime(3000);
         friend = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(UUID.nameUUIDFromBytes("ash-trial-friend".getBytes()), "Tamsin"));
         friend.setData(SoloLeveling.DATA, new PlayerData());
         friend.setGameMode(GameType.SURVIVAL);
         me.setGameMode(GameType.SPECTATOR);
         look(new double[] {0, 12, 66, 180, 14});
      });
      wait(500);
      once("friend", () -> friend(0, 44));
      add("the Lord comes", () -> lord() != null || ticks > 400);
      once("there", () -> LOG.info(P + "the Lord {} by itself", lord() == null ? "DID NOT COME: TRIAL ERROR" : "is there"));
      wait(60);
      if (PARTS.contains("sign")) {
         sign();
      }
      if (PARTS.contains("place")) {
         place();
      }
      if (PARTS.contains("acts")) {
         acts();
      }
      if (PARTS.contains("fight")) {
         fight("fight", false, 0);
      }
      if (PARTS.contains("two")) {
         fight("two", true, 0);
      }
      if (PARTS.contains("strong")) {
         fight("strong", false, 1500);
         fight("spell", false, 10000);
      }
      if (PARTS.contains("leave")) {
         leave();
      }
   }

   private static void friend(double dx, double dz) {
      double x = X + dx + 0.5, z = Z + dz + 0.5;
      friend.setPos(x, ground(x, z), z);
      friend.setHealth(friend.getMaxHealth());
      if (!level.players().contains(friend)) {
         level.players().add(friend);
      }
   }

   /** From the middle: x, height over the ground, z, yaw, pitch. */
   private static void look(double[] v) {
      look(false, v);
   }

   /** Inside something: the height counts from the floor of the pool. */
   private static void look(boolean in, double[] v) {
      double x = X + v[0] + 0.5, z = Z + v[2] + 0.5;
      me.teleportTo(level, x, (in ? ground(X - 8.5, Z + 0.5) : ground(x, z)) + v[1], z, (float)v[3], (float)v[4]);
   }

   private static void photo(String name, int after) {
      add(name, () -> {
         if (ticks == 1) {
            settle = after;
            shot = name;
         }
         return shot == null;
      });
   }

   /** The Lord's sign from far off: only a hunter is sent it, never a spectator. */
   private static void sign() {
      once("a hunter who flies", () -> {
         me.setGameMode(GameType.CREATIVE);
         me.getAbilities().flying = true;
         me.onUpdateAbilities();
      });
      for (int time : new int[] {3000, 18000}) {
         for (int far : new int[] {90, 200, 320}) {
            once("look", () -> {
               level.setDayTime(time);
               look(new double[] {0, 22, far, 180, 4});
               me.getAbilities().flying = true;
               me.onUpdateAbilities();
            });
            wait(300);
            photo("sign-" + (time == 3000 ? "day" : "night") + "-" + far, 6);
         }
      }
      once("a spectator again", () -> {
         me.setGameMode(GameType.SPECTATOR);
         level.setDayTime(3000);
      });
   }

   private static void place() {
      Object[][] views = {{"top", 0, 62, 46, 180, 56}, {"pier", 0, 3, 53, 180, 12}, {"steps", -12, 1.2, 22, -50, 0}, {"in-under-pier", 7, 1.2, 28, 30, -4}, {"in-lectern", 0, 1.2, 33.6, 0, 6},
         {"wash", 25, 1.4, -14, -90, 0}, {"in-wash", 36, 2.2, -15, -60, 14}, {"in-wash-back", 42, 2.2, -11, 130, 14}, {"rock", 8, 4, -2, -115, 20}, {"north", 6, 9, -52, 5, 12}, {"east", 52, 14, 24, 118, 18}, {"stones", -14, 3, 22, 62, 14}, {"far", 60, 26, 120, 153, 6}, {"way", 34, 4, -62, 28, 4}};
      for (int time : new int[] {3000, 12600, 18000}) {
         once("time", () -> level.setDayTime(time));
         for (Object[] v : views) {
            if (time == 12600 && !"pier top far".contains((String)v[0])) {
               continue;
            }
            once("look", () -> look(((String)v[0]).startsWith("in-"), new double[] {((Number)v[1]).doubleValue(), ((Number)v[2]).doubleValue(), ((Number)v[3]).doubleValue(), ((Number)v[4]).doubleValue(), ((Number)v[5]).doubleValue()}));
            wait(time == 3000 ? 130 : 50);
            photo("place-" + (time == 3000 ? "day" : time == 12600 ? "dusk" : "night") + "-" + v[0], 6);
         }
      }
      once("time", () -> level.setDayTime(3000));
   }

   // ---------------------------------------------------------------- the attacks

   private static void acts() {
      once("seat", () -> {
         look(new double[] {0, 6, 22, 180, 12});
         friend(0, 44);
      });
      wait(100);
      once("wake it", () -> lord().hurt(level.damageSources().playerAttack(friend), 1.0F));
      freeze("wake", GateLord.WAKE, 9, 5, 18, 24, 34, 46);
      add("awake", () -> lord().act() != GateLord.WAKE);
      act("fin", AshLordVael.Lord.FIN, 8, 0, 14, 20, 28, 36);
      act("breach", AshLordVael.Lord.BREACH, 8, 0, 10, 34, 42, 48, 54, 58, 62);
      act("stranded", AshLordVael.Lord.BREACH, -21, 0, 48, 58);
      freeze("stranded-on", AshLordVael.Lord.STRANDED, 10, 10, 30, 60, 74);
      act("lash", AshLordVael.Lord.LASH, 6, 0, 14, 20, 24, 42);
      act("undertow", AshLordVael.Lord.UNDERTOW, 9, 0, 12, 40, 66, 80);
      act("spit", AshLordVael.Lord.SPIT, 10, 0, 16, 24, 44, 60);
      act("jarred", AshLordVael.Lord.JARRED, 8, 0, 6, 26);
      once("down to the turn", () -> {
         AshLordVael.Lord lord = lord();
         lord.act(GateLord.REST);
         lord.invulnerableTime = 0;
         lord.hurt(level.damageSources().playerAttack(friend), 1.0E7F);
      });
      add("turn", () -> {
         if (lord().act() != GateLord.TURN && ticks % 20 == 0) {
            lord().invulnerableTime = 0;
            lord().hurt(level.damageSources().playerAttack(friend), 1.0E7F);
         }
         return lord().act() == GateLord.TURN;
      });
      freeze("turn", GateLord.TURN, 11, 10, 18, 30, 40, 60);
      add("turned", () -> lord().act() != GateLord.TURN);
      act("cloak", AshLordVael.Lord.CLOAK, 9, 0, 12, 22, 32, 42);
      add("cloth on", () -> lord().held() > 0 || ticks > 60);
      photo("act-cloth-lies", 6);
      once("struck", () -> {
         LOG.info(P + "under the cloth in the pictures: {}", lord().held());
         for (int i = 0; i < 3; i++) {
            lord().struckCloth(level, friend);
         }
      });
      wait(8);
      photo("act-cloth-off", 4);
      wait(60);
      act("skim", AshLordVael.Lord.SKIM, 12, 0, 16, 28, 34, 56, 66, 74);
      act("spit2", AshLordVael.Lord.SPIT, 10, 0, 24);
      once("night", () -> level.setDayTime(18000));
      act("night-breach", AshLordVael.Lord.BREACH, 8, 0, 34, 48, 58);
      act("night-skim", AshLordVael.Lord.SKIM, 12, 0, 28, 66);
      once("day", () -> level.setDayTime(3000));
      once("end it", () -> {
         AshLordVael.Lord lord = lord();
         lord.act(GateLord.REST);
         lord.setHealth(1.0F);
         lord.invulnerableTime = 0;
         CitadelSpoils.PACES.remove(lord);
         lord.hurt(level.damageSources().playerAttack(friend), 1.0E7F);
         dead = lord;
      });
      for (int when : new int[] {12, 40, 72, 90}) {
         add("dying " + when, () -> dead.deathTime >= when || dead.isRemoved());
         once("camera", () -> camera(dead, 11, 5));
         photo("act-dying-" + when, 5);
      }
      wait(120);
      once("chest", () -> look(new double[] {dead.getX() - X, 3, dead.getZ() - Z + 6, 180, 25}));
      wait(30);
      photo("act-chest", 6);
      once("again", AshTrial::again);
   }

   private static AshLordVael.Lord dead;

   /** Its rest is over: a new one for the next part. */
   private static void again() {
      level.getEntitiesOfClass(AshChest.class, new AABB(X - 70, -60, Z - 70, X + 70, 300, Z + 70)).forEach(net.minecraft.world.entity.Entity::discard);
      server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "hollowcrown waste return rays-shoal");
   }

   /** Beside it, a little before its middle. */
   private static void camera(AshLordVael.Lord lord, double away, double up) {
      double a = Math.toRadians(lord.getYRot() + 50), x = lord.getX() - Math.sin(a) * away, z = lord.getZ() + Math.cos(a) * away, y = Math.max(ground(x, z), lord.getY()) + up;
      Vec3 to = lord.position().add(0, 0.8, 0).subtract(x, y + 1.6, z);
      me.teleportTo(level, x, y, z, (float)Math.toDegrees(Math.atan2(to.z, to.x)) - 90, (float)-Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
   }

   private static void act(String name, int act, double dx, double dz, int... when) {
      once(name, () -> {
         if (dx < 0) {
            friend(-20, -6); // on a rock
         } else {
            // on loose ash, as far off as asked, towards the middle
            AshLordVael.Lord lord = lord();
            double a = Math.atan2(Z - lord.getZ(), X - lord.getX());
            friend(lord.getX() - X + Math.cos(a) * dx, lord.getZ() - Z + Math.sin(a) * dx);
         }
         lord().setHealth(lord().getMaxHealth() * (lord().phase() == 1 ? 1.0F : 0.45F));
         lord().act(act);
      });
      freeze(name, act, act == AshLordVael.Lord.SKIM ? 17 : 11, when);
   }

   private static void freeze(String name, int act, double away, int... when) {
      freeze(name, act, away, 5.0, when);
   }

   private static void freeze(String name, int act, double away, double up, int[] when) {
      boolean[] gone = new boolean[1];
      for (int tick : when) {
         add(name + " " + tick, () -> {
            AshLordVael.Lord lord = lord();
            gone[0] = lord == null || lord.act() != act;
            return gone[0] || lord.age >= tick;
         });
         add("hold", () -> {
            if (gone[0]) {
               if (ticks == 1) {
                  LOG.info(P + "no picture of {} at {}: it does {}", name, tick, lord() == null ? "-" : lord().act());
               }
               return true;
            }
            if (ticks == 1) {
               server.tickRateManager().setFrozen(true);
               camera(lord(), away, up);
               settle = 9;
               shot = "act-" + name + "-" + tick;
            }
            if (shot != null) {
               return false;
            }
            server.tickRateManager().setFrozen(false);
            return true;
         });
      }
   }

   // ---------------------------------------------------------------- the fight

   /** One who fights as people do: sees a warning a third of a second late, and misses one in four. */
   private static final class Hunter {
      final ServerPlayer who;
      double x, z, up;
      int next, jump, hits, taken, deaths, act = -1, form;
      boolean sees;
      float dealt, lost, heaviest, best;
      final Map<Integer, Integer> by = new HashMap<>();

      Hunter(ServerPlayer who) {
         this.who = who;
      }

      void walk(double tx, double tz, double speed) {
         double dx = tx - this.x, dz = tz - this.z, d = Math.hypot(dx, dz);
         if (d > 0.05) {
            double v = Math.min(speed, d);
            double nx = this.x + dx / d * v, nz = this.z + dz / d * v;
            double high = 0;
            for (int i = 0; i < 4; i++) {
               high = Math.max(high, ground(nx + (i % 2 == 0 ? 0.3 : -0.3), nz + (i < 2 ? 0.3 : -0.3)) - ground(this.x, this.z));
            }
            if (high < 1.6) {
               this.x = nx;
               this.z = nz;
            }
         }
      }

      void from(double fx, double fz, double speed) {
         double dx = this.x - fx, dz = this.z - fz, d = Math.max(0.1, Math.hypot(dx, dz));
         this.walk(this.x + dx / d * 3, this.z + dz / d * 3, speed);
      }

      void aside(AshLordVael.Lord lord, double speed) {
         double a = Math.toRadians(lord.getYRot()), ax = -Math.sin(a), az = Math.cos(a), dx = this.x - lord.getX(), dz = this.z - lord.getZ(), s = ax * dz - az * dx >= 0 ? 1 : -1;
         this.walk(this.x - az * s * 3, this.z + ax * s * 3, speed);
      }
   }

   private static final List<Hunter> HUNTERS = new ArrayList<>();
   private static int began;
   private static float most;
   private static final Map<Integer, Integer> DONE = new HashMap<>();
   private static int lastAct, freed;

   private static void dress(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      java.util.Arrays.fill(data.stats, 0);
      int rank = 87, points = Sys.pointsAt(rank), mastery = Math.min(Mastery.MAX_LEVEL, rank / 10);
      data.stats[Stat.STRENGTH.ordinal()] = BalanceSim.ranksFor(points / 2);
      data.stats[Stat.VITALITY.ordinal()] = BalanceSim.ranksFor(points / 4);
      data.stats[Stat.INTELLIGENCE.ordinal()] = BalanceSim.ranksFor(points / 4);
      data.num(Mastery.Weapon.SWORD.dataKey(), 100 * mastery * mastery);
      player.getInventory().clearContent();
      player.removeAllEffects();
      ItemStack[] set = GearBalance.ordinary(level, Rank.A);
      EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      player.getInventory().selected = 0;
      for (int i = 0; i < slots.length; i++) {
         player.setItemSlot(slots[i], set[i]);
         if (player instanceof FakePlayer) { // it has no tick of its own that would do this
            set[i].forEachModifier(slots[i], (attribute, modifier) -> {
               var own = player.getAttribute(attribute);
               if (own != null) {
                  own.removeModifier(modifier.id());
                  own.addTransientModifier(modifier);
               }
            });
         }
      }
      Sys.setLevel(player, rank);
      Sys.applyAttributes(player);
      GearGrades.refresh(player);
      player.setHealth(player.getMaxHealth());
      LOG.info(P + "HUNTER {} level {} health {} armour {} swing {} speed {}", player.getScoreboardName(), data.level, player.getMaxHealth(), player.getArmorValue(),
         player.getAttributeValue(Attributes.ATTACK_DAMAGE), player.getAttributeValue(Attributes.ATTACK_SPEED));
   }

   private static float bonus;

   /** Half beaten and left alone: it goes under and is whole again when somebody comes back. */
   private static void leave() {
      once("near", () -> {
         look(new double[] {0, 6, 22, 180, 12});
         friend(0, 12);
      });
      add("it is there", () -> lord() != null && lord().isAlive() || ticks > 1200);
      once("half", () -> {
         lord().hurt(level.damageSources().playerAttack(friend), 1.0F);
         lord().setHealth(lord().getMaxHealth() * 0.6F);
         dead = lord();
      });
      wait(100);
      once("away", () -> friend(0, 100));
      add("gone", () -> dead.isRemoved() || ticks > 1200);
      once("gone", () -> LOG.info(P + "leave: left alone it is {} after {} ticks", dead.isRemoved() ? "gone" : "STILL THERE", ticks));
      once("back", () -> friend(0, 40));
      add("back", () -> lord() != null && lord() != dead || ticks > 1200);
      once("whole", () -> LOG.info(P + "leave: when somebody comes back it has {} of {} health, asleep {}", lord() == null ? -1 : lord().getHealth(), lord() == null ? 0 : lord().getMaxHealth(), lord() != null && lord().asleep()));
   }

   private static void fight(String name, boolean two, float more) {
      once("take out the friend", () -> {
         level.players().remove(friend);
         look(new double[] {-22, 0, 20, 180, 0});
         me.setGameMode(GameType.SURVIVAL);
         dress(me);
         HUNTERS.clear();
         bonus = more;
         HUNTERS.add(new Hunter(me));
         if (two) {
            friend(-24, 18);
            dress(friend);
            HUNTERS.add(new Hunter(friend));
         }
         for (Hunter h : HUNTERS) {
            h.x = h.who.getX();
            h.z = h.who.getZ();
         }
      });
      add("it is there", () -> {
         me.teleportTo(level, HUNTERS.getFirst().x, ground(HUNTERS.getFirst().x, HUNTERS.getFirst().z), HUNTERS.getFirst().z, 180, 0);
         return lord() != null && lord().isAlive() || ticks > 1200;
      });
      once("dressed", () -> HUNTERS.forEach(h -> LOG.info(P + "{} dressed: health {} armour {} swing {} speed {}", h.who.getScoreboardName(), h.who.getMaxHealth(), h.who.getArmorValue(),
         h.who.getAttributeValue(Attributes.ATTACK_DAMAGE), h.who.getAttributeValue(Attributes.ATTACK_SPEED))));
      once("go", () -> {
         LOG.info(P + "{}: {} hunters against {} health", name, HUNTERS.size(), lord().getMaxHealth());
         began = 0;
         most = 0;
         freed = 0;
         DONE.clear();
         lastAct = -1;
      });
      add("the fight", () -> {
         AshLordVael.Lord lord = lord();
         began++;
         if (lord == null || !lord.isAlive()) {
            return true;
         }
         most = Math.max(most, lord.getMaxHealth());
         int now = lord.act() * 1000;
         if (now != lastAct || lord.age == 1 && lord.act() >= AshLordVael.Lord.FIN) {
            if (now != lastAct || lord.age == 1) {
               DONE.merge(lord.act(), 1, Integer::sum);
            }
            lastAct = now;
         }
         for (Hunter h : HUNTERS) {
            moves(h, lord);
         }
         if (shot == null && began % 240 == 100 && began < 4000) {
            settle = 2;
            shot = name + (began % 480 == 100 ? "-hud-back-" : "-hud-") + began;
         }
         return false;
      });
      once("won", () -> {
         int phases = 0;
         LOG.info(P + "{}: {} after {} seconds, {} health in all; acts {}; freed by another {}", name, lord() == null || !lord().isAlive() ? "WON" : "NOT WON", began / 20, most, DONE, freed);
         for (Hunter h : HUNTERS) {
            LOG.info(P + "{}: {} dealt {} in {} blows (best {}); took {} in {} blows (heaviest {}, of {} health), by act {}; fell {} times", name, h.who.getScoreboardName(), Math.round(h.dealt), h.hits, Math.round(h.best),
               Math.round(h.lost), h.taken, Math.round(h.heaviest), Math.round(h.who.getMaxHealth()), h.by, h.deaths);
         }
      });
      wait(170);
      once("spoils", () -> {
         List<AshChest> chests = level.getEntitiesOfClass(AshChest.class, new AABB(X - 70, -60, Z - 70, X + 70, 300, Z + 70));
         StringBuilder out = new StringBuilder();
         for (Hunter h : HUNTERS) {
            var box = chests.isEmpty() ? null : chests.getFirst().own(h.who);
            int filled = 0;
            for (int i = 0; box != null && i < box.getContainerSize(); i++) {
               filled += box.getItem(i).isEmpty() ? 0 : 1;
            }
            out.append(h.who.getScoreboardName()).append(' ').append(filled).append(", beaten ").append(Explored.beaten(h.who, "vael")).append("; ");
         }
         LOG.info(P + "{}: {} chest, spoils in it: {}", name, chests.size(), out);
         if (!chests.isEmpty()) {
            me.teleportTo(level, chests.getFirst().getX(), chests.getFirst().getY(), chests.getFirst().getZ() + 4, 180, 25);
         }
      });
      wait(20);
      photo(name + "-chest-hud", 5);
      once("again", () -> {
         again();
         me.setGameMode(GameType.SPECTATOR);
         friend(0, 44);
      });
      wait(40);
   }

   private static void moves(Hunter h, AshLordVael.Lord lord) {
      ServerPlayer who = h.who;
      int act = lord.act(), age = lord.age, pass = act == AshLordVael.Lord.SKIM ? age / 40 : 0, form = act * 10 + pass;
      if (form != h.form || age == 1) {
         h.form = form;
         h.sees = level.random.nextFloat() < 0.75F;
      }
      int t = act == AshLordVael.Lord.SKIM ? age % 40 : age;
      double far = Math.hypot(h.x - lord.getX(), h.z - lord.getZ()), reach = 2.4 + lord.getBbWidth() * 0.5;
      boolean held = lord.held() > 0 && lord.flag(AshLordVael.Lord.BARE) && who.getDeltaMovement().y <= 0 && Math.hypot(h.x - lord.aim().x, h.z - lord.aim().z) < 3.3 && lord.holds(who);
      boolean busy = false;
      if (held) {
         busy = true;
         if (began >= h.next) {
            lord.struckCloth(level, who);
            h.next = began + 12;
         }
      } else if (lord.held() > 0) {
         // a friend lies under it
         busy = true;
         if (Math.hypot(h.x - lord.aim().x, h.z - lord.aim().z) > 3.2) {
            h.walk(lord.aim().x, lord.aim().z, WALK);
         } else {
            freed++;
            lord.struckCloth(level, who);
         }
      } else if (h.sees && act == AshLordVael.Lord.BREACH && age > 6 && age <= 60) {
         busy = true;
         double[] rock = rock(h.x, h.z);
         double left = Math.hypot(rock[0] - h.x, rock[1] - h.z);
         if (age < 26 && left < 14) {
            h.walk(rock[0], rock[1], WALK);
         } else if (age >= 34) {
            h.from(lord.aim().x + 0.01, lord.aim().z, WALK);
         }
      } else if (h.sees && act == AshLordVael.Lord.FIN && age > 18 && age < 44) {
         busy = true;
         h.aside(lord, WALK);
      } else if (h.sees && act == AshLordVael.Lord.SKIM && t > 18 && pass < 3) {
         busy = true;
         if (pass != 1 && h.jump == 0 && far < 7.5 && t > 21) {
            h.jump = 1;
         }
      } else if (h.sees && act == AshLordVael.Lord.LASH && age > 16 && age < 44) {
         busy = true;
         if (far > 3.0 && far < 7) {
            h.walk(lord.getX(), lord.getZ(), WALK);
         } else if (far >= 7) {
            h.from(lord.getX(), lord.getZ(), WALK);
         }
      } else if (act == AshLordVael.Lord.UNDERTOW && age > 26 && age <= 80) {
         busy = h.sees;
         if (h.sees) {
            h.from(lord.getX(), lord.getZ(), WALK);
         }
         if (far > 1 && far < 24 && !lord.rock(h.x, h.z)) {
            h.walk(lord.getX(), lord.getZ(), 0.145);
         }
      } else if (h.sees && act == AshLordVael.Lord.CLOAK && age > 26 && age <= 40) {
         busy = true;
         h.from(lord.aim().x + 0.01, lord.aim().z, WALK);
      }
      if (!busy) {
         // out of the way of a cloud that comes at him
         for (FloorProp cloud : level.getEntitiesOfClass(FloorProp.class, new AABB(h.x - 5, who.getY() - 4, h.z - 5, h.x + 5, who.getY() + 4, h.z + 5), p -> p.shape().endsWith("/cloud"))) {
            double dx = cloud.getX() - cloud.xo, dz = cloud.getZ() - cloud.zo, l = Math.hypot(dx, dz), rx = h.x - cloud.getX(), rz = h.z - cloud.getZ();
            if (h.sees && !busy && l > 0.01 && rx * dx + rz * dz > 0) {
               double s = dx * rz - dz * rx >= 0 ? 1 : -1;
               h.walk(h.x - dz / l * s * 3, h.z + dx / l * s * 3, WALK);
               busy = true;
            }
         }
      }
      if (h.jump > 0) {
         h.up = Math.max(0, 0.42 * h.jump - 0.04 * h.jump * h.jump);
         h.jump = ++h.jump > 11 ? 0 : h.jump;
         if (h.jump == 0) {
            h.up = 0;
         }
      }
      if (!busy && far > reach) {
         h.walk(lord.getX(), lord.getZ(), WALK);
      }
      // he stays on the shoal
      double off = Math.hypot(h.x - X, h.z - Z);
      if (off > 38) {
         h.walk(X, Z, WALK * 1.2);
      }
      float yaw = (float)Math.toDegrees(Math.atan2(lord.getZ() - h.z, lord.getX() - h.x)) - 90;
      if (who == me) {
         me.teleportTo(level, h.x, ground(h.x, h.z) + h.up, h.z, yaw, far < 5 ? 14 : 4);
      } else {
         who.moveTo(h.x, ground(h.x, h.z) + h.up, h.z, yaw, 0);
         who.tickCount++;
         who.invulnerableTime = Math.max(0, who.invulnerableTime - 1);
      }
      if (!held && far <= reach + 0.6 && began >= h.next && lord.getY() - who.getY() < 3) {
         float swing = (float)who.getAttributeValue(Attributes.ATTACK_DAMAGE) + 2.0F + bonus; // Sharpness III
         who.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
         lord.hurt(level.damageSources().playerAttack(who), swing);
         h.next = began + Math.max(1, (int)Math.round(20.0 / Math.max(0.2, who.getAttributeValue(Attributes.ATTACK_SPEED))));
      }
   }

   private static double[] rock(double x, double z) {
      double[][] all = {{0, -21}, {-20, -6}, {20, -7}, {-13, 16}, {13, 15}};
      double[] best = null;
      for (double[] r : all) {
         double[] one = {X + r[0], Z + r[1]};
         if (best == null || Math.hypot(one[0] - x, one[1] - z) < Math.hypot(best[0] - x, best[1] - z)) {
            best = one;
         }
      }
      return best;
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   static void hurt(LivingDamageEvent.Post event) {
      if (PARTS == null) {
         return;
      }
      for (Hunter h : HUNTERS) {
         if (event.getSource().getMsgId().equals("inWall")) {
            return; // this hunter is moved by hand and may brush a post
         }
         if (event.getSource().getEntity() == h.who && event.getEntity() instanceof AshLordVael.Lord) {
            h.dealt += event.getNewDamage();
            h.best = Math.max(h.best, event.getNewDamage());
            h.hits++;
         }
         if (event.getEntity() == h.who) {
            h.lost += event.getNewDamage();
            h.heaviest = Math.max(h.heaviest, event.getNewDamage());
            h.taken++;
            if (!(event.getSource().getEntity() instanceof AshLordVael.Lord)) {
               LOG.info(P + "{} hurt by {} {}: {}", h.who.getScoreboardName(), event.getSource().getMsgId(), event.getSource().getEntity() == null ? "-" : event.getSource().getEntity().getType() + " " + event.getSource().getEntity().getTags(), event.getNewDamage());
            }
            h.by.merge(event.getSource().getEntity() instanceof AshLordVael.Lord lord ? lord.act() : -1, 1, Integer::sum);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void dies(LivingDeathEvent event) {
      if (PARTS == null) {
         return;
      }
      for (Hunter h : HUNTERS) {
         if (event.getEntity() == h.who) {
            h.deaths++;
            h.who.setHealth(h.who.getMaxHealth());
            event.setCanceled(true);
         }
      }
   }
}
