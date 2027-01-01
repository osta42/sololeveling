package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Scenes;
import com.huntercampaign.scenes.Sides;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The three side stories of Emptyfold: the dog who lies, old Nan's boy, and the shut door. None of them ever stands in the way. */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Chapter2Sides {
   private static final String DOG = "c2.dog";
   static final int DOG_XP = 500, NAN_XP = 300, SHUT_XP = 400;

   private Chapter2Sides() {
   }

   static void init() {
      lives("wat", 1, 1.2, true, Stance.LOOK_UP, Stance.GROUND);
      lives("plough", 2, 0.85, false, Stance.STAND, Stance.ARMS_FOLDED);
      lives("lace", 2, 1.0, false, Stance.STAND, Stance.CHAT);
      lives("doorman", 1, 0.9, false, Stance.LEAN, Stance.HEAD_DOWN);
      Sides.MARKS.add(Chapter2Sides::marks);
      Sides.LINES.add(Chapter2Sides::lines);
      People.TALKS.put("folk4", hunter -> !Story.of(hunter).get("c2.nan").isEmpty() && Story.of(hunter).get("c2.nan.end").isEmpty() ? "c2_nan" : null);
      People.TALKS.put("plough", hunter -> "c2_plough");
      People.TALKS.put("lace", hunter -> "c2_lace");
      People.TALKS.put("wat", hunter -> "c2_wat_town");
      People.TALKS.put("doorman", hunter -> "c2_doorman");
   }

   private static void lives(String who, int home, double pace, boolean child, Stance... habits) {
      People.lives(who, "emptyfold.", new People.Life("", null, false, home, pace, false, child, true, habits));
   }

   /** The dog as last seen: marks are asked for every tick. */
   private static java.lang.ref.WeakReference<Wolf> seen = new java.lang.ref.WeakReference<>(null);

   /** Open once met: 1 the ball is still to be found, 2 the hunter has it. */
   private static int dogAt(Story story) {
      return !story.get("c2.dog").isEmpty() ? 0 : !story.get("c2.ball").isEmpty() ? 2 : !story.get("c2.dog.met").isEmpty() ? 1 : 0;
   }

   private static boolean nan(Story story) {
      return !story.get("c2.nan").isEmpty() && story.get("c2.nan.end").isEmpty();
   }

   private static boolean shut(Story story) {
      return !story.get("c2.shut.seen").isEmpty() && story.get("c2.shut").isEmpty();
   }

   private static List<Scenes.Mark> marks(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      List<Scenes.Mark> marks = new ArrayList<>();
      if (dogAt(story) == 1) {
         mark(hunter, marks, "c2.ball", 1.2);
      } else if (dogAt(story) == 2 && seen.get() instanceof Wolf dog && !dog.isRemoved() && dog.level() == hunter.level()) {
         marks.add(new Scenes.Mark(dog.getX(), dog.getY() + 1.5, dog.getZ(), dog.getId(), Scenes.Mark.SIDE));
      }
      if (shut(story)) {
         mark(hunter, marks, "c2.shut.in", 2.2);
      }
      if (nan(story) && People.get(hunter.serverLevel(), "folk4") instanceof Folk her) {
         marks.add(new Scenes.Mark(her.getX(), her.getY() + her.getBbHeight() + 0.7, her.getZ(), her.getId(), Scenes.Mark.SIDE));
      }
      return marks;
   }

   private static void mark(ServerPlayer hunter, List<Scenes.Mark> marks, String spot, double over) {
      Spots.Spot at = Spots.get(hunter.serverLevel(), spot);
      if (at != null && hunter.position().distanceToSqr(at.at()) < 128.0 * 128.0) {
         marks.add(new Scenes.Mark(at.at().x, at.at().y + over, at.at().z, -1, Scenes.Mark.SIDE));
      }
   }

   private static List<String> lines(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      List<String> lines = new ArrayList<>();
      int dog = dogAt(story);
      if (dog > 0) {
         lines.add(dog == 1 ? "The dog at the east gate: find his ball" : "The dog at the east gate: give him his ball");
      }
      if (shut(story)) {
         lines.add("The shut door in Emptyfold: look inside");
      }
      if (nan(story)) {
         lines.add("Old Nan in Threescore: tell her about her son");
      }
      return lines;
   }

   static void act(ServerPlayer hunter, String what) {
      switch (what) {
         case "c2.dog" -> dog(hunter);
         case "c2.nan" -> Sys.addXp(hunter, NAN_XP, false);
         case "c2.shut" -> Sys.addXp(hunter, SHUT_XP, false);
         default -> Campaign.LOG.warn("[chapter2] nothing is called {}", what);
      }
   }

   /** From the village on, and for as long as anything here is open. */
   private static boolean on(ServerPlayer hunter) {
      String step = Steps.now(hunter);
      int at = Chapter2Scenes.STEPS.indexOf(step);
      return at >= Chapter2Scenes.STEPS.indexOf("c2_village") || at < 0 && !Story.of(hunter).get("c2.chosen").isEmpty();
   }

   private static boolean near(ServerPlayer hunter, String spot, double far) {
      Spots.Spot at = Spots.get(hunter.serverLevel(), spot);
      return at != null && hunter.position().distanceToSqr(at.at()) < far * far;
   }

   static Wolf dog(ServerLevel level) {
      return level.getEntities(EntityType.WOLF, one -> one.getPersistentData().getBoolean(DOG)).stream().map(one -> (Wolf)one).findFirst().orElse(null);
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer near && near.tickCount % 40 == 7 && (near(near, "c2.field", 120.0) || near(near, "c2.table", 120.0))) {
         Chapter2Emptyfold.men(near.serverLevel());
      }
      if (!(event.getEntity() instanceof ServerPlayer hunter) || hunter.tickCount % 10 != 0 || !near(hunter, "c2.table", 90.0) || !on(hunter)) {
         return;
      }
      tick(hunter);
   }

   static void tick(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      Story story = Story.of(hunter);
      // the dog at the east gate
      if (story.get("c2.dog").isEmpty()) {
         Wolf dog = dog(level);
         seen = new java.lang.ref.WeakReference<>(dog);
         Spots.Spot gate = Spots.get(level, "c2.dog");
         if (dog == null && gate != null) {
            dog = EntityType.WOLF.create(level);
            dog.moveTo(gate.at().x, gate.at().y, gate.at().z, gate.yaw(), 0.0F);
            dog.getPersistentData().putBoolean(DOG, true);
            dog.setPersistenceRequired();
            dog.setInvulnerable(true);
            dog.setNoAi(true);
            dog.setInSittingPose(true);
            level.addFreshEntity(dog);
         }
         if (dog != null && hunter.tickCount % 90 < 10 && hunter.distanceTo(dog) < 40.0) {
            level.playSound(null, dog.getX(), dog.getY(), dog.getZ(), SoundEvents.WOLF_AMBIENT, SoundSource.NEUTRAL, 1.6F, 1.0F);
         }
         if (dog != null && hunter.distanceTo(dog) < 7.0 && story.get("c2.ball").isEmpty() && story.get("c2.dog.met").isEmpty() && !Talk.talking(hunter)) {
            story.set("c2.dog.met", "yes");
            Talk.passing(hunter, "Tess", "c2_dog", "liar");
         }
         Spots.Spot lies = Spots.get(level, "c2.ball");
         if (story.get("c2.ball").isEmpty() && lies != null && hunter.distanceToSqr(lies.at()) < 48.0 * 48.0) {
            if (hunter.getInventory().contains(stack -> ball(stack))) {
               story.set("c2.ball", "yes");
               Talk.passing(hunter, "You", "c2_dog", "ball");
            } else if (level.getEntitiesOfClass(ItemEntity.class, hunter.getBoundingBox().inflate(64.0), one -> ball(one.getItem())).isEmpty()) {
               ItemStack ball = new ItemStack(Items.SLIME_BALL);
               ball.set(DataComponents.ITEM_NAME, Component.literal("A chewed leather ball"));
               ItemEntity item = new ItemEntity(level, lies.at().x, lies.at().y + 0.2, lies.at().z, ball, 0.0, 0.0, 0.0);
               item.setUnlimitedLifetime();
               level.addFreshEntity(item);
            }
         }
      }
      // the shut door
      if (story.get("c2.shut").isEmpty() && !Talk.talking(hunter)) {
         if (near(hunter, "c2.shut", 4.5) && story.get("c2.shut.seen").isEmpty()) {
            story.set("c2.shut.seen", "yes");
            Talk.passing(hunter, "Tess", "c2_shut", "door");
         } else if (near(hunter, "c2.shut.in", 2.6) && level.getEntities(Chapter2.LODGER.get(), one -> true).isEmpty()) {
            Talk.open(hunter, null, "c2_shut");
         }
      }
   }

   private static boolean ball(ItemStack stack) {
      return stack.is(Items.SLIME_BALL) && stack.getHoverName().getString().equals("A chewed leather ball");
   }

   /** He has his ball, and somewhere to be. */
   private static void dog(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      Wolf dog = dog(level);
      hunter.getInventory().clearOrCountMatchingItems(Chapter2Sides::ball, 1, hunter.inventoryMenu.getCraftSlots());
      Sys.addXp(hunter, DOG_XP, false);
      if (dog == null) {
         return;
      }
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, dog.getX(), dog.getY() + 0.9, dog.getZ(), 5, 0.3, 0.2, 0.3, 0.0);
      level.playSound(null, dog.getX(), dog.getY(), dog.getZ(), SoundEvents.WOLF_AMBIENT, SoundSource.NEUTRAL, 1.0F, 1.3F);
      if (Story.of(hunter).get("c2.dog").equals("mine")) {
         dog.setNoAi(false);
         dog.setInvulnerable(false);
         dog.tame(hunter);
         dog.setOrderedToSit(false);
         dog.setInSittingPose(false);
         dog.setCustomName(Component.literal("Liar"));
      } else if (Story.of(hunter).get("c2.dog").equals("wat")) {
         dog.setNoAi(false);
         dog.setInSittingPose(false);
         Spots.Spot barn = Spots.get(level, "c2.barn.in");
         if (barn != null) {
            Vec3 to = barn.at();
            dog.getNavigation().moveTo(to.x, to.y, to.z, 1.3);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onUse(PlayerInteractEvent.EntityInteract event) {
      if (!(event.getEntity() instanceof ServerPlayer hunter) || event.getHand() != InteractionHand.MAIN_HAND || !(event.getTarget() instanceof Wolf dog) || !dog.getPersistentData().getBoolean(DOG) || !Story.of(hunter).get("c2.dog").isEmpty()) {
         return;
      }
      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.SUCCESS);
      if (hunter.getInventory().contains(Chapter2Sides::ball)) {
         Talk.open(hunter, null, "c2_dog");
      }
   }
}
