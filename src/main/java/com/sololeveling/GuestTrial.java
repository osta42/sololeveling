package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * The bosses of other mods that ten gates and the red gates want, each stood in a real gate for half a minute before
 * anybody builds on it: does it come, stay, strike, leave the blocks alone, take blows, die, and what does it drop.
 * Only used by the run in the whole pack (tools/gate-pack.sh), which has those mods.
 */
public final class GuestTrial {
   public static final List<String> ALL = List.of("threateningly_mobs:tide_specter", "legendary_monsters:warped_fungussus", "threateningly_mobs:dracoscorpius",
      "legendary_monsters:cloud_golem", "legendary_monsters:posessed_paladin", "legendary_monsters:overgrown_colossus", "threateningly_mobs:moon_priest",
      "threateningly_mobs:basalt_wyvern", "threateningly_mobs:the_earthloong", "cataclysm:ancient_remnant", "mowziesmobs:ferrous_wroughtnaut",
      "mowziesmobs:frostmaw", "cataclysm:coralssus", "cataclysm:kobolediator", "threateningly_mobs:the_regalhart", "threateningly_mobs:solscarab_maximus");
   private static final Logger LOG = LogUtils.getLogger();
   private static final int WATCH = 440, LONGEST = 900;
   private static final Map<BlockPos, BlockState> GROUND = new HashMap<>();
   private static String id = "";
   private static Mob mob;
   private static int ticks, blows, down;
   private static float hardest, full, before;
   private static double far, low, high;
   private static boolean listening, watching;

   private GuestTrial() {
   }

   public static void start(ServerPlayer player, String name) {
      if (!listening) {
         listening = true;
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, GuestTrial::blow);
      }
      id = name;
      mob = null;
      ticks = blows = down = 0;
      hardest = 0.0F;
      far = low = high = 0.0;
      GateStage stage = SealedGates.stageOf(player);
      if (stage == null) {
         LOG.error(GateTrial.P + "GUEST {}: no gate to stand it in", id);
         return;
      }
      // the gate's own creatures sleep on, so that it neither helps nor ends
      for (Mob one : SealedGates.mobsOf(player)) {
         one.setNoAi(true);
         one.setInvulnerable(true);
      }
      BlockPos h = stage.gate.heart();
      Vec3 heart = stage.world(h.getX(), h.getY(), h.getZ());
      GROUND.clear();
      for (BlockPos at : BlockPos.betweenClosed(BlockPos.containing(heart).offset(-24, -6, -24), BlockPos.containing(heart).offset(24, 14, 24))) {
         GROUND.put(at.immutable(), stage.level.getBlockState(at));
      }
      player.setGameMode(GameType.SURVIVAL);
      player.teleportTo(player.serverLevel(), heart.x, heart.y + 0.1, heart.z + 9.0, 180.0F, -8.0F);
      mob = stage.pack(id, h.getX(), h.getY(), h.getZ(), 0.0F);
      watching = true;
      if (mob == null) {
         LOG.error(GateTrial.P + "GUEST {}: DOES NOT COME", id);
         return;
      }
      full = mob.getMaxHealth();
      LOG.info(GateTrial.P + "GUEST {}: stands, {} health, {} wide, {} high", id, full, mob.getBbWidth(), mob.getBbHeight());
   }

   /** One tick. True when all is known about it. */
   public static boolean step(ServerPlayer player) {
      GateStage stage = SealedGates.stageOf(player);
      if (mob == null || stage == null) {
         watching = false;
         return true;
      }
      ticks++;
      player.setHealth(player.getMaxHealth());
      BlockPos h = stage.gate.heart();
      Vec3 heart = stage.world(h.getX(), h.getY(), h.getZ());
      if (mob.isAlive() && !mob.isRemoved()) {
         far = Math.max(far, Math.hypot(mob.getX() - heart.x, mob.getZ() - heart.z));
         low = Math.min(low, mob.getY() - heart.y);
         high = Math.max(high, mob.getY() - heart.y);
      }
      if (ticks < WATCH) {
         if (mob.isRemoved() || player.level() != stage.level) {
            return report(stage, heart, "GONE after " + ticks + " ticks: " + mob.getRemovalReason());
         }
         return false;
      }
      if (ticks == WATCH) {
         // an ordinary blow of a strong hunter, then as many as it needs
         before = mob.getHealth();
         mob.invulnerableTime = 0;
         mob.hurt(player.serverLevel().damageSources().playerAttack(player), 100.0F);
         LOG.info(GateTrial.P + "GUEST {}: a blow of 100 took {} of {}", id, before - mob.getHealth(), before);
      } else if (mob.isAlive() && !mob.isRemoved()) {
         if (ticks % 5 == 0) {
            mob.invulnerableTime = 0;
            mob.hurt(player.serverLevel().damageSources().playerAttack(player), full * 0.1F);
         }
         down = ticks;
      }
      if (mob.isRemoved()) {
         return report(stage, heart, "fell after " + (down - WATCH) + " ticks of blows, gone " + (ticks - down) + " later");
      }
      return ticks > LONGEST && report(stage, heart, "NOT GONE: alive " + mob.isAlive() + ", health " + mob.getHealth());
   }

   private static boolean report(GateStage stage, Vec3 heart, String end) {
      Map<String, Integer> broken = new TreeMap<>(), left = new TreeMap<>();
      GROUND.forEach((at, was) -> {
         BlockState now = stage.level.getBlockState(at);
         if (now != was) {
            broken.merge(name(was) + ">" + name(now), 1, Integer::sum);
            stage.level.setBlock(at, was, 2);
         }
      });
      for (Entity one : stage.level.getEntities((Entity)null, new AABB(heart, heart).inflate(48.0), e -> !(e instanceof net.minecraft.world.entity.player.Player))) {
         if (one instanceof ItemEntity item) {
            left.merge("drop " + BuiltInRegistries.ITEM.getKey(item.getItem().getItem()), item.getItem().getCount(), Integer::sum);
            one.discard();
         } else if (!BuiltInRegistries.ENTITY_TYPE.getKey(one.getType()).getNamespace().equals(SoloLeveling.MODID)) {
            left.merge("" + BuiltInRegistries.ENTITY_TYPE.getKey(one.getType()), 1, Integer::sum);
            one.discard();
         }
      }
      LOG.info(GateTrial.P + "GUEST {}: {}; went {} from its place, {} to {} in height; struck {} times, the hardest {}; blocks changed {}; left behind {}", id, end,
         Math.round(far), Math.round(low), Math.round(high), blows, hardest, broken, left);
      watching = false;
      return true;
   }

   private static void blow(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
      if (watching && event.getEntity() instanceof ServerPlayer player) {
         blows++;
         hardest = Math.max(hardest, event.getNewDamage());
         event.setNewDamage(Math.min(event.getNewDamage(), player.getHealth() * 0.5F));
      }
   }

   private static String name(BlockState state) {
      return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
   }
}
