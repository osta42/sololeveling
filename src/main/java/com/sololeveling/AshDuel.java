package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Whole fights with one Lord of the ash on its own ground, in real ticks and with both mods: how long it lasts, which attacks
 * come and how often, what each of them takes. Four times: an ordinary hunter who stays in everything, one who steps aside,
 * one in the best plain gear, and two together. Bare weapon swings only: no skills, no classes, no gear of the pack's other mods.
 * Only for tests: {@code bash hollowcrown/tools/test-game.sh runAshDuelServer -Plord=Crake@open-graves}.
 */
public final class AshDuel {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final int LONGEST = 20 * 60 * 12;

   private record Case(String words, Rank gear, int level, int hunters, boolean careful) {
   }

   private static final class Hunter extends FakePlayer {
      int next, downs, hits;

      Hunter(ServerLevel level, String name) {
         super(level, new com.mojang.authlib.GameProfile(UUID.nameUUIDFromBytes(("ash-duel-" + name).getBytes()), name));
      }

      @Override
      public boolean isInvulnerableTo(DamageSource source) {
         return false;
      }
   }

   private final ServerLevel level;
   private final AshPlan plan;
   private final String place;
   private final Runnable done;
   private final List<Case> cases = List.of(new Case("ordinary gear, stays in everything", Rank.A, 86, 1, false), new Case("ordinary gear, steps aside", Rank.A, 86, 1, true),
      new Case("best plain gear, steps aside", Rank.S, 110, 1, true), new Case("two in ordinary gear, step aside", Rank.A, 86, 2, true));
   private final List<Hunter> hunters = new ArrayList<>();
   private final Map<String, Integer> acts = new TreeMap<>();
   private final Map<String, float[]> took = new TreeMap<>();
   private final Map<Integer, Integer> known = new java.util.HashMap<>();
   private BlockPos middle;
   private AshLord lord;
   private int at = -1, t, act, phase, turned, waits, failed;

   /** A Lord and its place: Crake@open-graves. */
   AshDuel(ServerLevel level, String which, Runnable done) {
      String name = which.split("@")[0];
      this.place = which.split("@")[1];
      this.level = level;
      this.done = done;
      this.plan = AshPlan.lords().stream().filter(p -> p.row.name().equalsIgnoreCase(name)).findFirst().orElseThrow(() -> new IllegalArgumentException("no Lord " + name));
   }

   void start() {
      AshLordTest.limit(1000000.0); // vanilla stops at 1,024 health, the pack does not
      this.middle = Explored.where(this.place);
      LOG.info("[ash duel] {} at {} {}", this.plan.row.name(), this.place, this.middle);
      this.level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
      this.level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, this.level.getServer());
      for (int i = -5; i <= 5; i++) {
         for (int k = -5; k <= 5; k++) {
            this.level.setChunkForced((this.middle.getX() >> 4) + i, (this.middle.getZ() >> 4) + k, true);
         }
      }
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::blow);
      NeoForge.EVENT_BUS.addListener(this::tick);
      this.next();
   }

   private void check(boolean ok, String what) {
      this.failed += ok ? 0 : 1;
      LOG.info("[ash duel] {} {}", ok ? "PASS" : "FAIL", what);
   }

   private int floor(double x, double z) {
      return this.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(x), (int)Math.floor(z));
   }

   private void next() {
      this.level.players().removeAll(this.hunters);
      this.hunters.clear();
      this.lord = null;
      this.at++;
      this.t = this.waits = this.turned = 0;
      this.act = this.phase = -1;
      this.acts.clear();
      this.took.clear();
      this.known.clear();
      if (this.at >= this.cases.size()) {
         LOG.info("[ash duel] ended, {}", this.failed == 0 ? "all passed" : "failed: " + this.failed);
         this.done.run();
         return;
      }
      Case c = this.cases.get(this.at);
      for (int i = 0; i < c.hunters; i++) {
         Hunter one = new Hunter(this.level, "Duel" + this.at + i);
         one.setData(SoloLeveling.DATA, new PlayerData());
         PlayerData data = Sys.data(one);
         int points = Sys.pointsAt(c.level), mastery = Math.min(Mastery.MAX_LEVEL, c.level / 10);
         data.stats[Stat.STRENGTH.ordinal()] = BalanceSim.ranksFor(points / 2);
         data.stats[Stat.VITALITY.ordinal()] = BalanceSim.ranksFor(points / 4);
         data.stats[Stat.INTELLIGENCE.ordinal()] = BalanceSim.ranksFor(points / 4);
         data.num(Mastery.Weapon.SWORD.dataKey(), 100 * mastery * mastery);
         ItemStack[] set = GearBalance.ordinary(this.level, c.gear);
         EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
         for (int k = 0; k < slots.length; k++) {
            one.setItemSlot(slots[k], set[k]);
            int slot = k;
            // a creature's tick would put on what the pieces give; this one has none
            set[k].forEachModifier(slots[k], (what, change) -> {
               var number = one.getAttribute(what);
               if (number != null && !number.hasModifier(change.id())) {
                  number.addTransientModifier(change);
               }
            });
         }
         Sys.setLevel(one, c.level);
         Sys.applyAttributes(one);
         one.setGameMode(GameType.SURVIVAL);
         one.setHealth(one.getMaxHealth());
         try {
            var spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
            spare.setAccessible(true);
            spare.setInt(one, 0);
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
         this.place(one, this.middle.getX() - 36 + 3 * i, this.middle.getZ() + 0.5);
         this.hunters.add(one);
         this.level.players().add(one);
      }
      var server = this.level.getServer();
      server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "hollowcrown waste return " + this.place);
      Hunter one = this.hunters.getFirst();
      LOG.info("[ash duel] ---- {}: level {}, health {}, armour {}, swing {}, {} a second", c.words, c.level, one.getMaxHealth(), one.getArmorValue(), one.getAttributeValue(Attributes.ATTACK_DAMAGE), one.getAttributeValue(Attributes.ATTACK_SPEED));
   }

   private void place(Hunter one, double x, double z) {
      one.moveTo(x, this.floor(x, z), z);
   }

   // ---------------------------------------------------------------- pictures (client.AshShots)

   private static volatile AshLord posing;
   private static volatile String shown = "";
   private static int posed;

   public static boolean posed() {
      return posing != null;
   }

   /** Phase and attack of this moment, for the picture's name. */
   public static String shown() {
      return shown;
   }

   /** One tick: the player stands before the Lord as a hunter nothing can hurt; from the middle picture on it is in its second phase, the last quarter is night. */
   public static void pose(ServerPlayer player, String which, int picture, int all) {
      if (player == null || !(player.level() instanceof ServerLevel level)) {
         return;
      }
      BlockPos middle = Explored.where(which.split("@")[1]);
      if (posed++ == 0) {
         AshLordTest.limit(1000000.0);
         level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
         level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
         player.setGameMode(GameType.SURVIVAL);
         player.setInvulnerable(true);
      }
      if (posing == null) {
         if (posed % 40 == 1) {
            player.teleportTo(level, middle.getX() - 16.5, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, middle.getX() - 17, middle.getZ()), middle.getZ() + 0.5, -90.0F, 5.0F);
         }
         posing = level.getEntitiesOfClass(AshLord.class, new AABB(middle).inflate(60.0)).stream().findFirst().orElse(null);
         return;
      }
      if (picture == all / 2 && posing.phase() == 1 && posing.act() != FloorMob.SLEEP) {
         posing.invulnerableTime = 0;
         posing.hurt(level.damageSources().playerAttack(player), 1.0E7F);
      }
      if (picture >= all * 3 / 4) {
         level.setDayTime(18000L);
      }
      shown = posing.phase() + "-" + posing.act();
      Vec3 to = posing.position().subtract(player.position());
      double far = to.horizontalDistance();
      float yaw = (float)Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0F;
      // small helpers would fill the picture; and a step back, so that all of the Lord is in it
      for (FloorMob other : level.getEntitiesOfClass(FloorMob.class, player.getBoundingBox().inflate(5.0), e -> e != posing)) {
         other.discard();
      }
      if (far < 6.5 && posing.act() != FloorMob.SLEEP && player.distanceToSqr(middle.getX(), player.getY(), middle.getZ()) < 900.0) {
         double x = player.getX() - to.x / Math.max(0.1, far) * 0.3, z = player.getZ() - to.z / Math.max(0.1, far) * 0.3;
         player.connection.teleport(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(x), (int)Math.floor(z)), z, yaw, -4.0F);
      } else if (far > 9.0 && posing.act() == FloorMob.REST) {
         player.teleportTo(level, player.getX() + to.x / far * 0.25, player.getY(), player.getZ() + to.z / far * 0.25, java.util.Set.of(), yaw, -4.0F);
      } else if (posed % 5 == 0) {
         player.connection.teleport(player.getX(), player.getY(), player.getZ(), yaw, far < 6.0 ? -12.0F : -2.0F);
      }
   }

   private String name(int act) {
      switch (act) {
         case FloorMob.REST: return "rest";
         case FloorMob.SLEEP: return "asleep";
         case FloorMob.WAKE: return "wakes";
         case FloorMob.REEL: return "reels";
         default: break;
      }
      for (Class<?> c = this.lord.getClass(); c != null && c != Entity.class; c = c.getSuperclass()) {
         for (var f : c.getDeclaredFields()) {
            try {
               if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == int.class && (act >= FloorMob.FIRST || c == FloorMob.class)) {
                  f.setAccessible(true);
                  if (f.getInt(null) == act && !f.getName().equals("FIRST")) {
                     return f.getName();
                  }
               }
            } catch (ReflectiveOperationException e) {
               // only a name
            }
         }
      }
      return "" + act;
   }

   private void blow(LivingDamageEvent.Pre event) {
      if (!(event.getEntity() instanceof Hunter one) || this.lord == null) {
         return;
      }
      Entity from = event.getSource().getEntity();
      String what = from == this.lord ? this.name(this.lord.act()) : from == null ? event.getSource().getMsgId() : from.getType().toShortString();
      float[] all = this.took.computeIfAbsent(what, k -> new float[3]);
      all[0]++;
      all[1] += event.getNewDamage();
      all[2] = Math.max(all[2], event.getNewDamage() / one.getMaxHealth());
      if (event.getNewDamage() >= one.getHealth()) {
         one.downs++;
         event.setNewDamage(0.0F);
         one.setHealth(one.getMaxHealth());
      }
   }

   private void tick(ServerTickEvent.Post event) {
      if (this.at >= this.cases.size()) {
         return;
      }
      Case c = this.cases.get(this.at);
      if (this.lord == null) {
         List<AshLord> there = this.level.getEntitiesOfClass(AshLord.class, new AABB(this.middle).inflate(60.0), e -> e.isAlive() && e.plan() == this.plan);
         if (!there.isEmpty() && this.level.isPositionEntityTicking(this.middle)) {
            this.lord = there.getFirst();
            LOG.info("[ash duel] it stands at {}, {} health", this.lord.blockPosition().toShortString(), this.lord.getMaxHealth());
            this.check(c.level > 100 ? this.lord.getMaxHealth() > this.plan.row.health() : Math.abs(this.lord.getMaxHealth() - this.plan.row.health()) < 1.0, "it has the health of its row, more for a hunter past 100");
         } else if (++this.waits > 20 * 600) {
            this.check(false, "the Lord came");
            this.next();
         }
         return;
      }
      this.t++;
      if (this.lord.isRemoved() || !this.lord.isAlive()) {
         this.ends(c, true);
         return;
      }
      if (this.t > LONGEST) {
         this.ends(c, false);
         return;
      }
      if (this.lord.act() != this.act) {
         this.act = this.lord.act();
         this.acts.merge(this.lord.phase() + ":" + this.name(this.act), 1, Integer::sum);
      }
      if (this.lord.phase() != this.phase) {
         this.phase = this.lord.phase();
         this.turned = this.t;
         LOG.info("[ash duel] phase {} after {} s", this.phase, this.t / 20);
      }
      for (Hunter one : this.hunters) {
         this.lives(one, c.careful);
      }
   }

   /** One tick of a hunter: out of what is marked if they are careful, to the Lord if it is far, a swing when the arm is ready. */
   private void lives(Hunter one, boolean careful) {
      one.tickCount++;
      if (one.invulnerableTime > 0) {
         one.invulnerableTime--;
      }
      Vec3 to = this.lord.position().subtract(one.position());
      double far = to.horizontalDistance(), reach = 2.4 + this.lord.getBbWidth() * 0.5;
      double x = one.getX(), z = one.getZ();
      if (careful && far < 6.0) {
         Combat.parry(one); // as often as the game lets them, not by the clock: some land
      }
      Vec3 out = careful ? this.danger(one) : null;
      if (out != null) {
         x += out.x * 0.28;
         z += out.z * 0.28;
      } else if (careful && this.lure(one) instanceof Vec3 spot && this.t - this.turned < 1200 && this.lord.act() < AshLordCrake.Lord.OPEN) {
         double lx = spot.x - x, lz = spot.z - z, l = Math.max(0.01, Math.hypot(lx, lz));
         x += lx / l * Math.min(0.28, l);
         z += lz / l * Math.min(0.28, l);
      } else if (far > reach) {
         x += to.x / far * Math.min(0.28, far - reach);
         z += to.z / far * Math.min(0.28, far - reach);
      }
      this.place(one, x, z);
      one.setYRot((float)Math.toDegrees(Math.atan2(to.z, to.x)) - 90.0F);
      if (--one.next <= 0 && far <= reach + 0.6 && Math.abs(to.y) < 3.0 && !this.lord.isInvisible()) {
         float before = this.lord.getHealth();
         this.lord.hurt(this.level.damageSources().playerAttack(one), (float)one.getAttributeValue(Attributes.ATTACK_DAMAGE));
         one.hits += this.lord.getHealth() < before ? 1 : 0;
         one.next = Math.max(1, (int)Math.round(20.0 / Math.max(0.2, one.getAttributeValue(Attributes.ATTACK_SPEED))));
      }
   }

   /** Crake's own weakness: until it has been seen once, the hunter keeps a grave of his size between them. */
   private Vec3 lure(Hunter one) {
      if (!(this.lord instanceof AshLordCrake.Lord) || this.phase < 2 || this.acts.keySet().stream().anyMatch(a -> a.endsWith("FELL"))) {
         return null;
      }
      Vec3 best = null;
      for (int[] g : AshLordCrake.LARGE) {
         Vec3 grave = new Vec3(this.middle.getX() + 0.5 + g[0], 0.0, this.middle.getZ() + 0.5 + g[1]);
         if (best == null || grave.distanceToSqr(this.lord.getX(), 0.0, this.lord.getZ()) < best.distanceToSqr(this.lord.getX(), 0.0, this.lord.getZ())) {
            best = grave;
         }
      }
      double dx = best.x - this.lord.getX(), dz = best.z - this.lord.getZ(), d = Math.max(0.01, Math.hypot(dx, dz));
      return new Vec3(best.x + dx / d * 3.4, 0.0, best.z + dz / d * 3.4);
   }

   /** The way out of the nearest mark about to go off, after a third of a second to see it; null if there is none. */
   private Vec3 danger(Hunter one) {
      try {
         var all = DeepBoss.class.getDeclaredField("marks");
         all.setAccessible(true);
         for (Object mark : (Iterable<?>)all.get(this.lord)) {
            double dx = one.getX() - number(mark, "x"), dz = one.getZ() - number(mark, "z"), d = Math.hypot(dx, dz);
            int seen = this.known.merge(System.identityHashCode(mark), 1, Integer::sum) / this.hunters.size();
            if (seen >= 7 && d < number(mark, "radius") + 0.5) {
               return d < 0.05 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(dx / d, 0.0, dz / d);
            }
         }
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      return null;
   }

   private static double number(Object mark, String name) throws ReflectiveOperationException {
      var f = mark.getClass().getDeclaredField(name);
      f.setAccessible(true);
      return f.getDouble(mark);
   }

   private void ends(Case c, boolean won) {
      this.check(won, String.format(Locale.ROOT, "%s: %s after %d s (phase %d began %d s before the end)", c.words, won ? "won" : "NOT WON, " + (int)this.lord.getHealth() + " health left", this.t / 20, this.phase, (this.t - this.turned) / 20));
      for (Hunter one : this.hunters) {
         LOG.info("[ash duel] {}: {} swings counted, down {} times", one.getScoreboardName(), one.hits, one.downs);
      }
      LOG.info("[ash duel] acts: {}", this.acts);
      this.took.forEach((what, n) -> LOG.info(String.format(Locale.ROOT, "[ash duel]   %-18s %3d blows, %6.0f damage, heaviest %3.0f percent of the health", what, (int)n[0], n[1], n[2] * 100.0F)));
      for (Class<?> k = this.lord.getClass(); k != AshLord.class; k = k.getSuperclass()) {
         for (var f : k.getDeclaredFields()) {
            try {
               if (won && java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == int.class && f.getName().equals(f.getName().toUpperCase(Locale.ROOT))) {
                  f.setAccessible(true);
                  int n = f.getInt(null);
                  String name = f.getName();
                  if (n >= FloorMob.FIRST && n < FloorMob.FIRST + 6 && this.name(n).equals(name) && this.acts.keySet().stream().noneMatch(a -> a.endsWith(":" + name))) {
                     LOG.info("[ash duel] NEVER SEEN here: {}", name);
                  }
               }
            } catch (ReflectiveOperationException e) {
               // only a name
            }
         }
      }
      if (!won) {
         this.lord.discard();
      }
      this.next();
   }
}
