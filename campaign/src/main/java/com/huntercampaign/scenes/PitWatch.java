package com.huntercampaign.scenes;

import com.huntercampaign.Campaign;
import com.huntercampaign.foes.Foe;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.foes.TollMan;
import com.huntercampaign.foes.Watch;
import com.huntercampaign.places.Spots;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * For the test (-Pfield=sceneswatch): the real Watch in the real Pit, one whole round of its posts and a bit, with the hunter high
 * above where nobody sees them. First as it is; then with the jump that a guard makes after 400 ticks on his way held back, so
 * that it shows how long the ways on foot truly take; then the same with a longer look ahead.
 */
final class PitWatch {
   private static final int WHISTLES = 8;
   private final ServerLevel level;
   private final ServerPlayer hunter;
   private final Map<TollMan, Vec3> was = new HashMap<>();
   private final Map<TollMan, Integer> there = new HashMap<>();
   private final Map<TollMan, Integer> from = new HashMap<>();
   private final List<String> jumps = new ArrayList<>(), late = new ArrayList<>();
   private final List<Integer> took = new ArrayList<>();
   private long began;
   private final int rounds;
   /** Of the first round, as it is: how many ways, how many ended before the next whistle, and the jumps. */
   int ways, ended, jumped;
   private int round, since, whistles, last;

   PitWatch(ServerLevel level, ServerPlayer hunter, int rounds) {
      this.rounds = rounds;
      this.level = level;
      this.hunter = hunter;
   }

   private final Map<TollMan, Vec3> still = new HashMap<>();
   private final Map<TollMan, Integer> stands = new HashMap<>();

   /** Stands on his way for 150 ticks: why? */
   private void look(TollMan man, Vec3 home) {
      net.minecraft.core.BlockPos zero = net.minecraft.core.BlockPos.containing(Spots.get(this.level, "pit.cage").at()).offset(-30, -7, -12), at = man.blockPosition();
      var path = man.getNavigation().getPath();
      StringBuilder said = new StringBuilder();
      if (path != null) {
         for (int i = Math.max(0, path.getNextNodeIndex() - 2); i < Math.min(path.getNodeCount(), path.getNextNodeIndex() + 4); i++) {
            said.append(i == path.getNextNodeIndex() ? " ->" : " ").append(path.getNodePos(i).subtract(zero).toShortString().replace(" ", "")).append(path.getNode(i).type);
         }
      }
      StringBuilder blocks = new StringBuilder();
      for (int y = -1; y <= 2; y++) {
         for (int z = -1; z <= 1; z++) {
            for (int x = -1; x <= 1; x++) {
               var state = this.level.getBlockState(at.offset(x, y, z));
               if (!state.isAir()) {
                  blocks.append(" [").append(x).append(",").append(y).append(",").append(z).append("] ").append(state.toString().replace("Block{minecraft:", "").replace("}", ""));
               }
            }
         }
      }
      long near = this.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, man.getBoundingBox().inflate(1.0), one -> one != man).size();
      Campaign.LOG.info("[watch] {} STANDS at {} (exactly {}), to post {} at {}, ground {}, wants {}, done {}, can reach {}, others within a block {}, act {}, notice {}; way{}; blocks{}", this.how(), at.subtract(zero).toShortString(), man.position(), (int)read(man, "post") + 1,
         net.minecraft.core.BlockPos.containing(home).subtract(zero).toShortString(), man.onGround(), man.getMoveControl().hasWanted(), man.getNavigation().isDone(), path != null && path.canReach(), near, man.act(), man.notice(), said, blocks);
   }

   private static Object read(TollMan man, String name) {
      try {
         Field field = (name.equals("home") ? Foe.class : TollMan.class).getDeclaredField(name);
         field.setAccessible(true);
         return field.get(man);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private final java.util.Set<TollMan> careful = new java.util.HashSet<>();

   /** Gives him a way finding that takes the steps and never a drop of more than one block. */
   private void careful(TollMan man) {
      if (!this.careful.add(man)) {
         return;
      }
      var navigation = new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(man, this.level) {
         @Override
         protected net.minecraft.world.level.pathfinder.PathFinder createPathFinder(int most) {
            this.nodeEvaluator = new net.minecraft.world.level.pathfinder.WalkNodeEvaluator() {
               @Override
               public int getNeighbors(net.minecraft.world.level.pathfinder.Node[] to, net.minecraft.world.level.pathfinder.Node from) {
                  int n = super.getNeighbors(to, from), kept = 0;
                  for (int i = 0; i < n; i++) {
                     if (to[i].y >= from.y - 1) {
                        to[kept++] = to[i];
                     }
                  }
                  return kept;
               }
            };
            this.nodeEvaluator.setCanPassDoors(true);
            return new net.minecraft.world.level.pathfinder.PathFinder(this.nodeEvaluator, most);
         }
      };
      navigation.setMaxVisitedNodesMultiplier(4.0F);
      try {
         Field field = net.minecraft.world.entity.Mob.class.getDeclaredField("navigation");
         field.setAccessible(true);
         field.set(man, navigation);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private String how() {
      return this.round == 0 ? "as it is" : this.round == 1 ? "without jumps" : this.round == 2 ? "without jumps, way finding 192 blocks far, to the very block, no drop of more than one block" : "the same, one guard alone";
   }

   /** One tick; true when all is measured. */
   boolean tick() {
      this.hunter.setPos(Spots.get(this.level, "pit.cage").at().add(-30.0, 70.0, -12.0));
      this.hunter.setDeltaMovement(Vec3.ZERO);
      this.hunter.fallDistance = 0.0F;
      if (this.since == 0) {
         Watch.begin(this.hunter);
         this.last = Watch.EVERY + 1;
         this.whistles = 0;
         this.was.clear();
         this.took.clear();
         this.late.clear();
         this.jumps.clear();
      }
      this.since++;
      if (this.since == 1) {
         this.began = System.nanoTime();
      }
      Foes.onPlayerTick(new PlayerTickEvent.Post(this.hunter));
      int until = Watch.until(this.hunter);
      AABB pit = new AABB(Spots.get(this.level, "pit.cage").at(), Spots.get(this.level, "pit.cage").at()).inflate(150.0, 90.0, 150.0);
      List<TollMan> all = this.level.getEntitiesOfClass(TollMan.class, pit, one -> one.isAlive() && (int)read(one, "post") >= 0);
      if (this.round == 3 && all.size() > 1) {
         TollMan one = all.stream().min(java.util.Comparator.comparingInt(net.minecraft.world.entity.Entity::getId)).get();
         all.stream().filter(man -> man != one).forEach(net.minecraft.world.entity.Entity::discard);
         all = List.of(one);
      }
      if (until > this.last) { // the whistle has gone
         if (this.whistles > 0) {
            this.sum(all);
         }
         this.whistles++;
         this.there.clear();
         if (this.whistles > WHISTLES) {
            Campaign.LOG.info("[watch] {}: {} guards, {} ways, {} walked to the end before the next whistle: median {} ticks, longest {}; late {}: {}; jumps {}: {}; {} s of real time", how(), all.size(), this.took.size() + this.late.size(),
               this.took.size(), this.took.isEmpty() ? 0 : this.took.stream().sorted().toList().get(this.took.size() / 2), this.took.stream().mapToInt(i -> i).max().orElse(0), this.late.size(), this.late, this.jumps.size(), this.jumps, (System.nanoTime() - this.began) / 1000000000L);
            Foes.clear(this.hunter, "pit");
            Watch.end(this.hunter);
            this.since = 0;
            if (this.round == 0) {
               this.ended = this.took.size();
               this.ways = this.ended + this.late.size();
               this.jumped = this.jumps.size();
            }
            return ++this.round >= this.rounds;
         }
      }
      this.last = until;
      for (TollMan man : all) {
         Vec3 home = (Vec3)read(man, "home"), before = this.was.put(man, man.position());
         if (before != null && before.distanceTo(man.position()) > 2.5) {
            this.jumps.add("to post " + ((int)read(man, "post") + 1) + " over " + (int)before.distanceTo(man.position()) + " blocks from " + (int)before.x + ", " + (int)before.y + ", " + (int)before.z + " after " + (Watch.EVERY - until));
         }
         if (this.round >= 2) { // would a longer look ahead do?
            man.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE).setBaseValue(192.0);
            this.careful(man);
            if (home != null && home.distanceToSqr(man.position()) > 1.0 && (man.getNavigation().isDone() || man.getNavigation().getPath().getDistToTarget() > 0.0F && man.tickCount % 40 == 0)) {
               man.getNavigation().moveTo(man.getNavigation().createPath(net.minecraft.core.BlockPos.containing(home), 0), 0.85);
            }
         }
         if (before != null && home != null && home.distanceTo(man.position()) > 2.0) {
            Vec3 stood = this.still.get(man);
            if (stood == null || stood.distanceTo(man.position()) > 0.6) {
               this.still.put(man, man.position());
               this.stands.put(man, 0);
            } else if (this.stands.merge(man, 1, Integer::sum) == 150 && this.round >= 1) {
               this.look(man, home);
            }
         }
         if (this.round >= 1) {
            try {
               Field lost = TollMan.class.getDeclaredField("lost");
               lost.setAccessible(true);
               lost.setInt(man, 0);
            } catch (ReflectiveOperationException e) {
               throw new IllegalStateException(e);
            }
         }
         this.from.put(man, (int)read(man, "post"));
         if (this.whistles > 0 && home != null && home.distanceToSqr(man.position()) <= 1.7) {
            this.there.putIfAbsent(man, Watch.EVERY - until);
         }
      }
      return false;
   }

   private void sum(List<TollMan> all) {
      for (TollMan man : all) {
         Integer ticks = this.there.get(man);
         int post = this.from.getOrDefault(man, -2) + 1;
         if (ticks == null) {
            this.late.add("whistle " + this.whistles + ", bound for post " + post + ", stood at " + man.blockPosition().toShortString());
         } else {
            this.took.add(ticks);
         }
         Campaign.LOG.info("[watch] {} whistle {}: to post {} {}", how(), this.whistles, post, ticks == null ? "HAD NOT ARRIVED" : "had arrived after " + ticks);
      }
   }
}
