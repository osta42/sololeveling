package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.FightsHand;
import com.huntercampaign.FightsHand.Sight;
import com.huntercampaign.Steps;
import com.sololeveling.DeepBoss;
import com.sololeveling.FirstPatient;
import com.sololeveling.Floors;
import com.sololeveling.HallProp;
import com.sololeveling.Spire;
import com.sololeveling.Sys;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The fights of chapters 6 to 8 for {@link FightsTest}: the real creatures of the other mods, the castle's on bare ground and not in
 * their rooms, the floors whole. The story is only at their step, its scenes do not play.
 */
final class FightsLate {
   private FightsLate() {
   }

   static void lay() {
      for (int x = -40; x <= 40; x++) {
         for (int z = -40; z <= 40; z++) {
            BlockPos p = BlockPos.containing(FightsTest.at(x, z)).below();
            boolean rock = Math.abs(x - 10) <= 3 && Math.abs(z) <= 3;
            FightsTest.level.setBlock(p.below(), Blocks.STONE.defaultBlockState(), 2);
            FightsTest.level.setBlock(p, (rock || Math.hypot(x, z) > 26 ? Blocks.SMOOTH_SANDSTONE : Blocks.GRAVEL).defaultBlockState(), 2);
            for (int up = 1; up < 24; up++) {
               FightsTest.level.setBlock(p.above(up), Blocks.AIR.defaultBlockState(), 2);
            }
         }
      }
      Spire.raise(FightsTest.level);
      deep();
   }

   /** A test server makes no worlds but the first: the floors' own is opened here, as Solo Leveling's file says it is. */
   private static void deep() {
      var server = FightsTest.level.getServer();
      var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, ResourceLocation.parse("solo_leveling:spire"));
      if (server.getLevel(key) != null) {
         return;
      }
      try (var in = server.getResourceManager().openAsReader(ResourceLocation.parse("solo_leveling:dimension/spire.json"))) {
         var stem = net.minecraft.world.level.dimension.LevelStem.CODEC.parse(server.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), com.google.gson.JsonParser.parseReader(in)).getOrThrow();
         var access = (net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess)FightsTest.secret(server, net.minecraft.server.MinecraftServer.class, "storageSource");
         var threads = (java.util.concurrent.Executor)FightsTest.secret(server, net.minecraft.server.MinecraftServer.class, "executor");
         var world = new net.minecraft.server.level.ServerLevel(server, threads, access, new net.minecraft.world.level.storage.DerivedLevelData(server.getWorldData(), server.getWorldData().overworldData()), key, stem,
            net.minecraft.server.level.progress.LoggerChunkProgressListener.create(0), false, 0L, List.of(), false, null);
         server.forgeGetWorldMap().put(key, world);
         server.markWorldsDirty();
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.LevelEvent.Load(world));
      } catch (java.io.IOException e) {
         throw new IllegalStateException(e);
      }
   }


   /** One against one, on bare ground. */
   private abstract static class Lord extends FightsTest.Bout {
      Mob foe;
      int told;

      int alone;

      Lord(int chapter, String name, int strong) {
         super(chapter, name, strong, true, 3);
      }

      abstract Mob make();

      abstract String step();

      @Override
      void begin() {
         if (!Steps.jump(FightsTest.hunter, this.step())) {
            throw new IllegalStateException("no step " + this.step());
         }
         this.fell();
         this.stand();
         if (!"off".equals(System.getenv("FIGHTS_ALONE")) && FightsTest.hunter.skill.name().equals("clumsy") && this.told++ == 0) {
            boolean here = com.huntercampaign.Alone.weighs(FightsTest.hunter, this.foe);
            var story = com.huntercampaign.Story.of(FightsTest.hunter);
            boolean others = false;
            for (String step : new String[] {"", "ruddock", "c5_bird", "end"}) {
               story.set("step", step);
               others |= com.huntercampaign.Alone.weighs(FightsTest.hunter, this.foe);
            }
            story.set("step", this.step());
            FightsTest.check(this.name + ": lighter in its chapter, and as it always was before it, after the story and without one", here && !others);
         }
      }

      void stand() {
         this.foe = this.make();
         this.alone = 0;
         Campaign.LOG.info("[field fights] {} stands with {} health and {} attack, level {}", this.name, (int)this.foe.getMaxHealth(),
            this.foe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) == null ? 0 : (int)this.foe.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE), com.sololeveling.Mobs.level(this.foe));
      }

      @Override
      void fell() {
         FightsTest.hunter.setHealth(FightsTest.hunter.getMaxHealth());
         FightsTest.hunter.removeAllEffects();
         FightsTest.hunter.bread = 8;
         com.sololeveling.Wounds.heal(FightsTest.hunter);
         FightsTest.hunter.setPos(FightsTest.at(-28, 0));
      }

      @Override
      Sight see() {
         Sight s = new Sight();
         s.foe = this.foe;
         s.keep = 5.0;
         if (this.foe.position().subtract(FightsTest.at(0, 0)).horizontalDistance() > 40.0 || this.foe.getY() < FightsTest.at(0, 0).y - 7.0) {
            Vec3 in = FightsTest.at(0, 0);
            this.foe.moveTo(in.x, in.y, in.z);
         }
         if (FightsTest.hunter.getY() < FightsTest.at(0, 0).y - 4.0) { // over the edge of the test's ground, which the castle has not
            FightsTest.hunter.setPos(FightsTest.at(-10, 0));
         }
         if (this.foe.getTarget() == null && this.alone++ % 20 == 0) {
            this.foe.setTarget(FightsTest.hunter);
         }
         return reach(s);
      }

      @Override
      boolean won() {
         return this.foe != null && (this.foe.isDeadOrDying() || this.foe.isRemoved());
      }

      @Override
      void end() {
         if (this.foe != null) {
            this.foe.discard();
         }
         this.foe = null;
      }
   }

   /** Runs up to a foe that is far off or on another storey; then it is fought. */
   private static Sight reach(Sight s) {
      FightsHand hunter = FightsTest.hunter;
      Vec3 by = hunter.position().subtract(s.foe.position());
      double near = s.foe.getBbWidth() * 0.5 + 1.8;
      if (by.horizontalDistance() > near + 4.0 || by.horizontalDistance() > near && !hunter.hasLineOfSight(s.foe) || Math.abs(by.y) > 2.0 && by.horizontalDistance() > near - 1.0) {
         Vec3 way = by.multiply(1.0, 0.0, 1.0);
         way = way.lengthSqr() < 0.01 ? new Vec3(1.0, 0.0, 0.0) : way.normalize();
         hunter.glide(s.foe.position().add(way.scale(near - 0.4)), 0.28);
         FightsTest.walked = true;
      }
      return s;
   }

   static void bouts() {
      FightsTest.BOUTS.add(new Lord(6, "vael", 87) {
         @Override
         String step() {
            return "c6_ray";
         }

         @Override
         Mob make() {
            Mob lord = (Mob)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("solo_leveling:ava_lord")).create(FightsTest.level);
            Vec3 in = FightsTest.at(0, 0);
            lord.moveTo(in.x, in.y, in.z, 90.0F, 0.0F);
            CompoundTag ground = new CompoundTag();
            ground.putInt("x", lord.getBlockX());
            ground.putInt("y", lord.getBlockY());
            ground.putInt("z", lord.getBlockZ());
            ground.putInt("reach", 24);
            lord.getPersistentData().put("hc_lord_ground", ground);
            FightsTest.level.addFreshEntity(lord);
            try { // as the land's own keeper does when it has put it there
               var measure = Class.forName("com.sololeveling.AshLord").getDeclaredMethod("measure", int.class);
               measure.setAccessible(true);
               measure.invoke(lord, 1);
            } catch (ReflectiveOperationException e) {
               throw new IllegalStateException(e);
            }
            return lord;
         }

         @Override
         void fell() { // whoever comes back finds it whole again: that ground ends its fight when nobody is on it
            super.fell();
            if (this.foe != null) {
               this.foe.discard();
               this.stand();
            }
         }
      });
      String[] who = {"bosses_of_mass_destruction:void_blossom", "legendary_monsters:posessed_paladin", "cataclysm:aptrgangr", "legendary_monsters:fractured_apostle", "legendary_monsters:withered_abomination", "cataclysm:maledictus"};
      int[] strong = {92, 94, 95, 96, 97, 98};
      for (int i = 0; i < who.length; i++) {
         int n = i;
         FightsTest.BOUTS.add(new Lord(7, "lord" + n, strong[n]) {
            @Override
            String step() {
               return n == 0 ? "c7_bridge" : n < 3 ? "c7_doors" : "c7_up";
            }

            @Override
            Mob make() {
               EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(who[n])).orElseThrow(() -> new IllegalStateException(who[n] + " is not in this game: campaign/tools/fights.sh puts it there"));
               Mob lord = (Mob)type.create(FightsTest.level);
               Vec3 in = FightsTest.at(0, 0);
               lord.moveTo(in.x, in.y, in.z, 90.0F, 0.0F);
               lord.finalizeSpawn(FightsTest.level, FightsTest.level.getCurrentDifficultyAt(lord.blockPosition()), MobSpawnType.EVENT, null);
               lord.setPersistenceRequired();
               lord.addTag("hc_citadel_boss_" + n);
               FightsTest.level.addFreshEntity(lord);
               return lord;
            }
         });
      }
      int[] floors = {1, 5, 10, 12, 15, 18, 19, 20}, level = {100, 102, 104, 107, 108, 110, 111, 112};
      for (int i = 0; i < floors.length; i++) {
         FightsTest.BOUTS.add(floor(floors[i], level[i]));
      }
   }

   private static FightsTest.Bout floor(int floor, int strong) {
      return new FightsTest.Bout(8, "floor" + floor, strong, true, 3) {
         private final Map<Integer, Integer> left = new HashMap<>();
         private Mob foe;
         private float had;
         private int still, gone;

         @Override
         void begin() {
            if (!Steps.jump(FightsTest.hunter, Ending8.step(floor))) {
               throw new IllegalStateException("no step for floor " + floor);
            }
            this.left.clear();
            this.foe = null;
            this.in();
         }

         private void in() {
            ServerPlayer hunter = FightsTest.hunter;
            hunter.setHealth(hunter.getMaxHealth());
            hunter.removeAllEffects();
            FightsTest.hunter.bread = 8;
            Floors.setCleared(hunter.server, floor - 1);
            if (Floors.start(hunter, floor)) {
               Campaign.LOG.info("[field fights] floor {}: {} creatures, {}", floor, mobs().size(), mobs().stream().map(one -> one.getType().builtInRegistryHolder().key().location().getPath() + " " + (int)one.getMaxHealth()).distinct().toList());
            }
         }

         @Override
         void fell() {
            this.gone = 0;
            this.foe = null;
         }

         private List<Mob> mobs() {
            try {
               var all = Floors.class.getDeclaredMethod("mobs", ServerPlayer.class);
               all.setAccessible(true);
               @SuppressWarnings("unchecked")
               List<Mob> mobs = (List<Mob>)all.invoke(null, FightsTest.hunter);
               return mobs.stream().filter(one -> one.isAlive() && !one.isRemoved()).toList();
            } catch (ReflectiveOperationException e) {
               throw new IllegalStateException(e);
            }
         }

         @Override
         Sight see() {
            FightsHand hunter = FightsTest.hunter;
            Sight s = new Sight();
            if (Floors.floor(hunter) == 0) {
               if (++this.gone > 120) {
                  this.in();
               }
               return null;
            }
            // what has to be broken before anybody can be hurt
            HallProp prop = hunter.serverLevel().getEntitiesOfClass(HallProp.class, hunter.getBoundingBox().inflate(80.0), HallProp::isAttackable).stream().filter(one -> one.kind() != HallProp.CAR).min(Comparator.comparingDouble(hunter::distanceToSqr)).orElse(null);
            if (this.foe == null || !this.foe.isAlive() || this.foe.isRemoved() || this.still > 160) {
               if (this.foe != null && this.still > 160) {
                  if (this.foe.isAlive() && Math.abs(this.foe.getY() - hunter.getY()) > 3.0) { // this hand finds no stairs
                     hunter.setPos(this.foe.position());
                  }

                  this.left.merge(this.foe.getId(), 1, Integer::sum);
               }
               this.still = 0;
               this.foe = this.mobs().stream().min(Comparator.<Mob>comparingInt(one -> this.left.getOrDefault(one.getId(), 0)).thenComparingDouble(hunter::distanceToSqr)).orElse(null);
               this.had = this.foe == null ? 0.0F : this.foe.getHealth();
            }
            s.foe = this.foe;
            s.keep = 5.0;
            if (prop != null) {
               Vec3 to = prop.position().add(0.0, 0.0, 2.0);
               hunter.glide(to, 0.28);
               FightsTest.walked = true;
               if (hunter.position().distanceTo(to) < 1.5 && hunter.tickCount % 20 == 0) {
                  prop.hurt(hunter.damageSources().playerAttack(hunter), 10.0F);
               }
               return s;
            }
            if (this.foe == null) {
               return s;
            }
            if (this.foe instanceof FirstPatient he && he.form() == FirstPatient.RISEN) {
               if (he.act() != FirstPatient.OPEN) {
                  s.poke = false; // out of reach
                  s.go = hunter.position();
                  return s;
               }
               Vec3 to = he.position().add(0.0, 0.0, 5.0);
               if (hunter.position().distanceTo(to) > 1.5) {
                  hunter.glide(to, 0.28);
                  FightsTest.walked = true;
               }
               return s;
            }
            if (this.foe.getHealth() < this.had - 0.1F) {
               this.still = 0;
            } else {
               this.still++;
            }
            this.had = this.foe.getHealth();
            return reach(s);
         }

         @Override
         boolean runs(Sight s) {
            return Floors.floor(FightsTest.hunter) != 0;
         }

         @Override
         boolean won() {
            return EndingWatch.won(FightsTest.hunter, "floor." + floor) && Floors.cleared(FightsTest.hunter) >= floor;
         }

         @Override
         void end() {
            Campaign.LOG.info("[field fights] floor {}: the hunter comes up with level {}", floor, Sys.data(FightsTest.hunter).level);
            Floors.eject(FightsTest.hunter, "hall");
         }
      };
   }
}
