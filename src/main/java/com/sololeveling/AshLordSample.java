package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The smallest whole Lord with a ground of its own, for sessions to read and for the tests to prove the frame with. Never in
 * a real game: only with -Dsololeveling.samplefloor=true.
 */
public final class AshLordSample extends AshPlan {
   private static DeferredHolder<EntityType<?>, EntityType<Lord>> lord;

   public AshLordSample() {
      super("Sample");
   }

   @Override
   protected void register() {
      lord = AshLord.lord(this, Lord::new, 1.6F, 4.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(lord.get(), GateLord.lord(Rank.A, 1.6, 0.27).build());
   }

   @Override
   protected ItemStack keepsake() {
      return this.keepsake(Items.BELL);
   }

   @Override
   protected void shape(String name, SculptProps s) {
      if (name.equals("post")) {
         s.limb(Sculpt.v(0, 0, 0), Sculpt.v(0, 40, 0), 5, Sculpt.COAT);
         return;
      }
      // units of 1/16 block, its feet at 0 and its face to the south
      s.bone("body", "root", Sculpt.v(0, 14, 0));
      s.box(-5, 14, -3, 5, 28, 3, Sculpt.COAT);
      s.bone("head", "body", Sculpt.v(0, 28, 0));
      s.box(-4, 28, -4, 4, 36, 4, Sculpt.BONE);
      for (int side = -1; side <= 1; side += 2) {
         s.bone(side < 0 ? "legL" : "legR", "root", Sculpt.v(side * 2.5, 14, 0));
         s.limb(Sculpt.v(side * 2.5, 14, 0), Sculpt.v(side * 2.5, 0, 0), 4, Sculpt.COAT);
         s.bone(side < 0 ? "armL" : "armR", "body", Sculpt.v(side * 7, 27, 0));
         s.limb(Sculpt.v(side * 7, 27, 0), Sculpt.v(side * 7, 13, 1), 3.4, Sculpt.BONE);
      }
   }

   /** One blow that can be parried, one ring that cannot; in its second phase three rings. */
   public static final class Lord extends AshLord {
      static final int BLOW = FIRST, RING = FIRST + 1;

      public Lord(EntityType<? extends Lord> type, Level level) {
         super(type, level, BossEvent.BossBarColor.WHITE);
      }

      @Override
      public String shape() {
         return "lord";
      }

      @Override
      public float scale() {
         return 2.0F;
      }

      @Override
      protected void settles(ServerLevel level) {
         for (int side = -1; side <= 1; side += 2) {
            this.prop("post", side * 12, 0, 0.0F, 1.0F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.2, 1.0);
         if (this.gap <= 0) {
            if (distance < 4.4) {
               this.act(BLOW);
            } else if (distance > 7.0) {
               this.act(RING);
            }
         }
      }

      @Override
      protected void strike(ServerLevel level, int act) {
         if (this.age == 1) {
            this.sound(SoundEvents.RAVAGER_ROAR, 1.2F, act == BLOW ? 1.2F : 0.7F);
            if (act == RING) {
               for (ServerPlayer hunter : this.hunters(40.0)) {
                  for (int i = 0; i < (this.phase() > 1 ? 3 : 1); i++) {
                     double x = hunter.getX() + 4.0 * i, z = hunter.getZ();
                     this.mark(x, this.floorAt(x, z), z, 2.5, 20 + 8 * i, 1.0F, 0xE8E0D0, null);
                  }
               }
            }
         }
         if (act == BLOW && this.age == 18) {
            this.swing(4.8, 120.0F, 1.0F);
         }
         if (this.age >= 44) {
            this.done(24);
         }
      }

      @Override
      protected void turning(ServerLevel level, int phase) {
         if (this.age == 1) {
            this.sound(SoundEvents.WITHER_SPAWN, 1.5F, 0.7F);
         }
      }
   }
}
