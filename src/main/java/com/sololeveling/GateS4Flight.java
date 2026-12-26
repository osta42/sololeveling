package com.sololeveling;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * A climb or a dive of gate s4 (docs/gates/s4-eclipse-wyrm.md, section 2). The gate's mood says it ({@code base + 10} a climb,
 * {@code base + 20} a dive), so sky, cloud and slide come from the same number. Each hunter's own game slides them, before
 * their own step; whoever crouches holds on.
 */
public final class GateS4Flight {
   /** Ticks of warning, ticks until it lets go, and until all is level again. */
   public static final int WARN = 30, LEVEL = 100, LASTS = 125;
   private static final double PULL = 0.043;

   private GateS4Flight() {
   }

   /** From 0 to 1: how far everything is tipped, so many ticks after it began. */
   public static float tipped(float since) {
      float in = Math.clamp(since / (WARN + 6), 0.0F, 1.0F), out = Math.clamp((since - LEVEL) / (LASTS - LEVEL), 0.0F, 1.0F);
      return in * in * (3 - 2 * in) * (1 - out * out * (3 - 2 * out));
   }

   /** Crouched, one holds on to the scales. */
   static boolean holds(Player player) {
      return player.isShiftKeyDown();
   }

   static void slide(PlayerTickEvent.Pre event) {
      Player player = event.getEntity();
      if (!player.level().isClientSide || !player.isLocalPlayer() || !GateSpace.is(player.level()) || player.isSpectator() || player.getAbilities().flying || holds(player)) {
         return;
      }
      PlayerData data = Sys.data(player);
      if (data.num("sgate.state") == 0 || !(GateRoll.Roll.unpack(data.num("sgate.roll")).plan() instanceof GateS4)) {
         return;
      }
      int tip = data.num("sgate.mood") / 10, since = (int)player.level().getGameTime() - data.num("sgate.moodat");
      Vec3 by = Vec3.ZERO;
      if ((tip == 1 || tip == 2) && since >= WARN && since <= LEVEL && player.onGround()) {
         by = by.add(0.0, 0.0, (tip == 1 ? PULL : -PULL) * tipped(since));
      }
      for (GateS4Umbral he : player.level().getEntitiesOfClass(GateS4Umbral.class, player.getBoundingBox().inflate(GateS4Umbral.PULL))) {
         if (he.isAlive() && he.act() == GateS4Umbral.SWALLOW) {
            by = by.add(drawn(player, he, GateS4Umbral.PULL, 3.4, GateS4Umbral.DRAWS, GateS4Umbral.BITES));
         }
      }
      for (GateS4Kin.Noonleech it : player.level().getEntitiesOfClass(GateS4Kin.Noonleech.class, player.getBoundingBox().inflate(GateS4Kin.Noonleech.PULL))) {
         if (it.isAlive() && it.act() == GateS4Kin.Noonleech.DRAW) {
            by = by.add(drawn(player, it, GateS4Kin.Noonleech.PULL, 2.0, 10, GateS4Kin.Noonleech.BITES));
         }
      }
      if (by.lengthSqr() > 0) {
         player.setDeltaMovement(player.getDeltaMovement().add(by));
      }
   }

   /** Something breathes in: towards its mouth, harder the nearer, and no nearer than so. */
   private static Vec3 drawn(Player player, FloorMob mob, double far, double near, int from, int to) {
      float t = mob.acting(0);
      Vec3 way = mob.position().subtract(player.position()).multiply(1, 0, 1);
      double d = way.length();
      if (t < from || t > to || d > far || d < near || !player.onGround()) {
         return Vec3.ZERO;
      }
      return way.scale((0.05 + 0.035 * (1 - d / far)) * Math.min(1.0, (t - from) / 12.0) / d);
   }
}
