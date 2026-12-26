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
   private static final List<Mob> STOOD = new ArrayList<>();
   private static String what = "";
   private static Mob foe;
   private static int ticks, hits, taken, act, form, struck, ended, stones;
   private static float health, heaviest;
   private static boolean listening, fighting, rose;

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

   public static void fight(ServerPlayer player) {
      if (!listening) {
         listening = true;
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, GateTrial::blow);
      }
      player.setGameMode(GameType.SURVIVAL);
      SEEN.clear();
      LEFT.clear();
      foe = null;
      fighting = true;
      rose = false;
      ticks = hits = taken = act = form = struck = ended = 0;
      heaviest = 0.0F;
      LOG.info(P + "{}: fight begins with {} creatures", what, SealedGates.mobsOf(player).size());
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
         // a moment for the chest's picture
         if (state == SealedGates.EXITING && ended++ < 60) {
            return false;
         }
         LOG.info(P + "RESULT {} {} after {} ticks: {} blows struck, {} taken (the heaviest {}); Lord rose {}; seen {}", what, state == SealedGates.EXITING ? "WON" : "NOT WON",
            ticks, hits, taken, heaviest, rose, SEEN);
         if (ticks > LONGEST && stage != null) {
            LOG.info(P + "{}: left alive {}", what, SealedGates.mobsOf(player).stream().filter(Mob::isAlive).map(m -> name(m) + " at " + place(stage, m)).toList());
         }
         fighting = false;
         return true;
      }
      player.setHealth(player.getMaxHealth());
      player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 40, 0, false, false));
      if (stage.won) {
         return false;
      }
      if (stage.lord() != null && !rose) {
         rose = true;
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
      if (ticks < 60 || ticks % 7 != 0 || foe.deathTime > 0) {
         return false;
      }
      double a = ticks * 0.02, r = 2.4 + foe.getBbWidth() * 0.5;
      double x = foe.getX() + Math.sin(a) * r, z = foe.getZ() + Math.cos(a) * r;
      player.teleportTo(player.serverLevel(), x, foe.getY() + 0.1, z, (float)Math.toDegrees(Math.atan2(foe.getZ() - z, foe.getX() - x)) - 90.0F, -12.0F);
      foe.invulnerableTime = 0;
      if (foe.hurt(player.serverLevel().damageSources().playerAttack(player), foe.getMaxHealth() * (foe == stage.lord() ? 0.012F : 0.08F))) {
         hits++;
      }
      return false;
   }

   private static String name(Mob mob) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
   }

   private static String place(GateStage stage, Mob mob) {
      return Math.round(stage.x(mob.getX())) + " " + Math.round(stage.y(mob.getY())) + " " + Math.round(stage.z(mob.getZ()));
   }
}
