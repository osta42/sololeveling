package com.huntercampaign.chapters;

import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** One of the four hundred. Bodies are those of people/Look, painted anew for the yard by tools/Chapter4Skin.java. */
public final class Chapter4Hand extends Chapter4Body {
   /** Name of a hand, and whose body it has. */
   public static final Map<String, String> BODIES = new java.util.LinkedHashMap<>();
   static final Map<String, String> NAMES = new HashMap<>(Map.of("greer", "Greer Averill", "sorter", "The sorter", "bellows", "The bellows boy", "rigger", "The rigger", "carter", "The carter", "yardcook", "The yard's cook", "spoonman", "The man with the spoon"));

   static {
      BODIES.put("sorter", "folk2");
      BODIES.put("bellows", "folk7");
      BODIES.put("rigger", "folk14");
      BODIES.put("carter", "folk20");
      BODIES.put("yardcook", "folk5");
      BODIES.put("spoonman", "folk22");
      String[] of = {"folk13", "folk15", "folk9", "folk16", "folk1", "folk19", "folk3", "folk17", "folk11", "folk5", "folk12", "folk20", "folk18", "folk14"};
      for (int i = 0; i < of.length; i++) {
         BODIES.put("hand" + (i + 1), of[i]);
      }
   }

   /** Which of the yard's places is theirs. */
   String home = "";
   Stance work = Stance.STAND;
   /** To and fro between two spots, something in their arms one way. */
   Spots.Spot[] haul;
   private boolean back;
   private int rest;

   public Chapter4Hand(EntityType<? extends Chapter4Hand> type, Level level) {
      super(type, level);
   }

   static Chapter4Hand make(ServerLevel level, String who, Spots.Spot spot, Stance stance) {
      Chapter4Hand one = Chapter4.HAND.get().create(level);
      one.who(who);
      one.place(spot, stance);
      one.work = stance;
      level.addFreshEntity(one);
      return one;
   }

   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.haul != null && this.there() && --this.rest <= 0) {
         this.back = !this.back;
         this.rest = 50 + this.getRandom().nextInt(50);
         Spots.Spot to = this.haul[this.back ? 0 : 1];
         this.walk(to.at(), to.yaw(), 1.2, this.back ? Stance.STAND : Stance.CARRY);
      }
      this.obey();
      if (this.there() && this.stance() == Stance.HAMMER && this.tickCount % 24 == this.getId() % 24 && this.level().getNearestPlayer(this, 24.0) != null) {
         this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.12F, 1.5F + this.getId() % 5 * 0.1F);
      }
   }
}
