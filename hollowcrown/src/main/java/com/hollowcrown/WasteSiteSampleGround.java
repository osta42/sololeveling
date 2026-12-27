package com.hollowcrown;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;

/** For tests only (-Dhollowcrown.sampleplace=true): a bowl with the stand-in Lord, the smallest whole ground of a Lord. Never in a real game. */
final class WasteSiteSampleGround extends WasteSite {
   WasteSiteSampleGround() {
      super("sample-ground");
   }

   /** Six blocks deep, level for two thirds of its reach. */
   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(this.reach * 0.65, this.reach, Math.hypot(dx, dz));
      return (this.middle() - 6) * (1 - s) + land * s;
   }

   @Override
   LordGround.Lord lord() {
      // tests ask for a creature that is not an AshLord with -Dhollowcrown.samplecaptain=true: every setting changed, and a rule
      return CAPTAIN ? new LordGround.Lord("sample-captain", "minecraft:husk", EntityType.HUSK, 600, 30).at(0, -12, 0).back(72000).party(0.5).second(0.5).size(1.5).loot("waste/chests/cache")
            : LordGround.Lord.ash("sample", "asa", EntityType.HUSK, 26000, 190).at(0, -12, 0);
   }

   static final boolean CAPTAIN = Boolean.getBoolean("hollowcrown.samplecaptain");
   /** For the test: how often each hook was called, and whether the voice is silenced. */
   static int begun, ticks, turned, ended;
   static boolean silenced, won;

   /** The example of a rule: nothing hurts the captain while the voice sings; one blow silences it. */
   @Override
   void begun(ServerLevel level, Mob lord) {
      begun++;
      silenced = !CAPTAIN;
      if (CAPTAIN) {
         LordGround.thing(level, this, "voice", this.x + 6, lord.getY(), this.z, 1, 2);
      }
   }

   @Override
   void fighting(ServerLevel level, Mob lord, List<ServerPlayer> hunters, int tick) {
      ticks = tick;
   }

   @Override
   boolean open(ServerLevel level, Mob lord, DamageSource source) {
      return begun == ended || silenced;
   }

   @Override
   void struck(ServerLevel level, ServerPlayer player, String thing, Entity body, boolean used) {
      silenced = true;
      body.discard();
   }

   @Override
   void turned(ServerLevel level, Mob lord) {
      turned++;
   }

   @Override
   void ended(ServerLevel level, boolean won) {
      ended++;
      WasteSiteSampleGround.won = won;
   }

   @Override
   void build(WasteKit k) {
      for (int i = 0; i < 8; i++) {
         int x = (int) Math.round(30 * Math.cos(i * Math.PI / 4)), z = (int) Math.round(30 * Math.sin(i * Math.PI / 4));
         k.foot(x, z, k.g(x, z) + 4, k.worn(Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE));
      }
      k.drifts(0.6);
   }
}
