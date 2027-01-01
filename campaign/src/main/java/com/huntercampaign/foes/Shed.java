package com.huntercampaign.foes;

import com.huntercampaign.Campaign;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The ten in the sorting shed, all on one chain. Hold use on any of them: with the toll men's keys it falls off at once and
 * without a sound, without them it takes three seconds. Then they ask where to go. Up the drain: gone and safe, but ten pair
 * of feet are heard. Wait: quiet, but at every whistle a man is sent to look into the shed.
 * The bodies are whoever {@link #bodies} makes; everything else goes by a mark on them.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Shed {
   @FunctionalInterface
   public interface Bodies {
      Mob make(ServerLevel level, int number, Spots.Spot spot);
   }

   public static final int PEOPLE = 10;
   static final int WITH_KEYS = 4, WITHOUT = 60;
   private static final String MARK = "foes_captive", WHOSE = "foes_captive_of";
   /** Who stands in the shed: plain stand-ins until somebody gives better ones, here. */
   public static Bodies bodies = Shed::plain;
   private static final Set<Mob> LIVE = Collections.newSetFromMap(new WeakHashMap<>());
   private static final Map<UUID, int[]> CHAIN = new HashMap<>(); // how far the chain is, and when it was last worked on

   private Shed() {
   }

   private static Mob plain(ServerLevel level, int number, Spots.Spot spot) {
      Captive one = new Captive(Foes.CAPTIVE.get(), level);
      one.look(number);
      one.moveTo(spot.at().x, spot.at().y, spot.at().z, spot.yaw(), 0.0F);
      one.setYBodyRot(spot.yaw());
      one.setYHeadRot(spot.yaw());
      level.addFreshEntity(one);
      return one;
   }

   /** Scene 8: puts the ten into the shed (pit.shed, in two rows about it). */
   public static List<Mob> fill(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      Spots.Spot spot = Spots.get(level, "pit.shed");
      of(hunter).forEach(Mob::discard);
      if (spot == null) {
         Campaign.LOG.warn("[foes] there is no pit.shed");
         return List.of();
      }
      Story.of(hunter).set("foes.shed", "chained");
      List<Mob> all = new java.util.ArrayList<>();
      Vec3 along = Vec3.directionFromRotation(0.0F, spot.yaw() + 90.0F), ahead = Vec3.directionFromRotation(0.0F, spot.yaw());
      for (int i = 0; i < PEOPLE; i++) {
         Vec3 at = free(level, spot.at().add(along.scale((i % 5 - 2) * 1.15)).add(ahead.scale(i < 5 ? 0.7 : -0.7)), spot.at());
         Mob one = bodies.make(level, i, new Spots.Spot(at, spot.yaw() + (i < 5 ? 180.0F : 0.0F)));
         one.getPersistentData().putInt(MARK, i + 1);
         one.getPersistentData().putUUID(WHOSE, hunter.getUUID());
         one.setPersistenceRequired();
         LIVE.add(one);
         all.add(one);
      }
      return all;
   }

   private static Vec3 free(ServerLevel level, Vec3 at, Vec3 otherwise) {
      for (int dy = 1; dy >= -1; dy--) {
         BlockPos p = BlockPos.containing(at.x, at.y + dy + 0.01, at.z);
         if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP) && level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) {
            return new Vec3(at.x, p.getY(), at.z);
         }
      }
      return otherwise;
   }

   static List<Mob> of(ServerPlayer hunter) {
      LIVE.removeIf(Mob::isRemoved);
      return LIVE.stream().filter(one -> one.getPersistentData().hasUUID(WHOSE) && one.getPersistentData().getUUID(WHOSE).equals(hunter.getUUID())).toList();
   }

   private static boolean captive(net.minecraft.world.entity.Entity one) {
      return one instanceof Mob && one.getPersistentData().contains(MARK);
   }

   // ---------------------------------------------------------------- the chain

   /** One moment of use on one of them; held, it comes round every four ticks. */
   static void use(ServerPlayer hunter, Mob one) {
      Story story = Story.of(hunter);
      switch (story.get("foes.shed")) {
         case "chained" -> {
            boolean keys = Foes.hasKeys(hunter);
            int now = hunter.server.getTickCount(), whole = keys ? WITH_KEYS : WITHOUT;
            int[] chain = CHAIN.computeIfAbsent(hunter.getUUID(), id -> new int[2]);
            if (now - chain[1] > 12) {
               chain[0] = 0; // let go: from the beginning
            }
            chain[0] += Math.clamp(now - chain[1], 1, 4);
            chain[1] = now;
            int full = Math.min(10, chain[0] * 10 / whole);
            hunter.displayClientMessage(Component.translatableWithFallback("campaign.foes.chain", "The chain").append("  " + "|".repeat(full) + ".".repeat(10 - full)), true);
            one.level().playSound(null, one.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 0.7F, 0.8F + full * 0.06F);
            if (chain[0] >= whole) {
               CHAIN.remove(hunter.getUUID());
               story.set("foes.shed", "free");
               one.level().playSound(null, one.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 1.2F, 0.7F);
               Talk.open(hunter, one, "foe_shed");
            }
         }
         case "free", "wait" -> Talk.open(hunter, one, "foe_shed");
         default -> {
         }
      }
   }

   @SubscribeEvent
   public static void onUse(PlayerInteractEvent.EntityInteract event) {
      if (captive(event.getTarget())) {
         if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer hunter) {
            use(hunter, (Mob)event.getTarget());
         }
         event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
         event.setCanceled(true);
      }
   }

   // ---------------------------------------------------------------- where to

   static void go(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      if (!List.of("free", "wait").contains(story.get("foes.shed"))) {
         return;
      }
      story.set("foes.shed", "going");
      Watch.noise(hunter);
   }

   static void stay(ServerPlayer hunter) {
      if (Story.of(hunter).get("foes.shed").equals("free")) {
         Story.of(hunter).set("foes.shed", "wait");
      }
   }

   /** At the whistle somebody is sent to look in, if they wait there unchained. */
   static void whistled(ServerPlayer hunter) {
      Spots.Spot shed = Spots.get(hunter.serverLevel(), "pit.shed");
      if (shed == null || !List.of("free", "wait").contains(Story.of(hunter).get("foes.shed"))) {
         return;
      }
      Foes.of(hunter, "pit").stream().filter(one -> one.mode() == Foe.DUTY && one instanceof TollMan man && man.kind != TollMan.OVERSEER && man.sent == null).min(java.util.Comparator.comparingDouble(one -> one.distanceToSqr(shed.at())))
         .ifPresent(one -> {
            ((TollMan)one).sent = shed.at();
            ((TollMan)one).looking = 0;
            Talk.passing(hunter, "You", "foe_pit", "shed");
         });
   }

   static void tick(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      String how = story.get("foes.shed");
      if (how.equals("wait") || how.equals("free")) {
         Spots.Spot shed = Spots.get(hunter.serverLevel(), "pit.shed");
         if (shed != null && !Talk.talking(hunter)) {
            for (Foe one : Foes.of(hunter, "pit")) {
               if (one.mode() == Foe.DUTY && one instanceof TollMan man && shed.at().equals(man.sent) && one.distanceToSqr(shed.at()) < 16.0) {
                  story.set("foes.shed", "chained"); // back on the chain; they can be freed again
                  man.sent = null;
                  one.sound(SoundEvents.CHAIN_PLACE, 1.5F, 0.7F);
                  one.says(hunter, "foe_pit", "chained");
                  break;
               }
            }
         }
      } else if (how.equals("going")) {
         Spots.Spot drain = Spots.get(hunter.serverLevel(), "pit.drain");
         List<Mob> left = of(hunter);
         for (Mob one : left) {
            CompoundTag data = one.getPersistentData();
            int gone = data.getInt("foes_gone") + 1;
            data.putInt("foes_gone", gone);
            int wait = data.getInt(MARK) * 8;
            if (gone < wait) {
               continue; // one after the other
            }
            // there, or no way to it: gone is gone
            if (drain == null || one.distanceToSqr(drain.at()) < 4.0 || gone > wait + 1000) {
               one.discard();
               Foes.freed(hunter, 1);
            } else if ((gone - wait) % 10 == 0) {
               one.getNavigation().moveTo(drain.at().x, drain.at().y, drain.at().z, 1.15);
            }
         }
         if (of(hunter).isEmpty() && !left.isEmpty()) {
            story.set("foes.shed", "gone");
            Talk.passing(hunter, "You", "foe_pit", "gone");
         }
      }
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.getLevel() instanceof ServerLevel && captive(event.getEntity())) {
         LIVE.add((Mob)event.getEntity());
      }
   }

   /** Nobody hurts them: what can go wrong with them is the chain. */
   @SubscribeEvent
   public static void onHurt(LivingIncomingDamageEvent event) {
      if (captive(event.getEntity()) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         event.setCanceled(true);
      }
   }
}
