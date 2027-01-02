package com.huntercampaign.chapters;

import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.Look;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.huntercampaign.places.Town;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Stage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Threescore shows what the hunter has done (docs/campaign/TOWN.md, "What later chapters change"): a house with a fire for everybody
 * who came because of them, and those people in it. It reads the words the chapters keep and asks nothing of them. Houses are opened
 * while the hunter is far away, people come out of their door when nobody looks.
 */
public final class TownLater {
   /** So far from the square nobody sees a house change; so near its people are looked after. */
   static final double AWAY = 200.0, NEAR = 150.0;

   /** Who lives there, since when, behind which door, and how they spend the day. */
   private record One(String who, Predicate<ServerPlayer> since, int home, People.Life life) {
   }

   private static final List<One> ALL = new ArrayList<>();

   private TownLater() {
   }

   public static void start() {
      looks();
      one("wat", 13, "school", Stance.LOOK_UP, 1.2, true, h -> wat(h), Stance.COUNT, Stance.GROUND, Stance.LOOK_UP);
      one("doorman", 14, "innstep", Stance.STAND, 0.9, false, h -> Story.of(h).holds("c2.bar=town") && Steps.past(h, "c2_home"), Stance.LEAN, Stance.HANDS_BACK);
      one("hesper", 2, "doctor", Stance.READ, 1.05, false, h -> Story.of(h).holds("c3.home=yes"), Stance.ARMS_FOLDED, Stance.READ);
      one("ivo", 20, "streetend", Stance.LEAN, 0.95, false, TownLater::ivo, Stance.STIR, Stance.HEAD_DOWN, Stance.LOOK_UP);
      yard("later_rigger", 15, Stance.LEAN, 1.05, false, "c4.end=broken", Stance.LOOK_UP, Stance.ARMS_FOLDED);
      yard("later_sorter", 16, Stance.STAND, 0.95, false, "c4.end=broken", Stance.COUNT, Stance.ARMS_FOLDED);
      yard("later_bellows", 16, Stance.GROUND, 1.4, true, "c4.end=broken", Stance.WAVE, Stance.COUNT);
      yard("later_carter", 17, Stance.LEAN, 1.0, false, "c4.end", Stance.HANDS_BACK, Stance.STAND);
      yard("later_spoonman", 18, Stance.SIT, 0.6, false, "c4.end", Stance.LEAN, Stance.STAND);
      yard("later_cook", 19, Stance.ARMS_FOLDED, 0.95, false, "c4.end=broken", Stance.STAND, Stance.LOOK_UP);
      // a class has a teacher
      People.TURNS.put("folk6", one -> one.level() instanceof ServerLevel level && Town.isOpen(level, "school") ? new People.Life("school", Stance.READ, false, 7, 1.0, true, false, false, Stance.READ, Stance.HANDS_BACK) : null);
      NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> tick(event.getServer()));
   }

   private static void yard(String who, int home, Stance at, double pace, boolean child, String word, Stance... habits) {
      People.lives(who, "town.", new People.Life("home." + home, at, false, home, pace, false, child, true, habits));
      one(who, home, "home." + home, at, pace, child, h -> Story.of(h).holds(word) && Steps.past(h, "c4_choice"), habits);
   }

   private static void one(String who, int home, String work, Stance at, double pace, boolean child, Predicate<ServerPlayer> since, Stance... habits) {
      // two at one spot would stand in each other: Wat is before the school, its mistress at the door
      String spot = who.equals("wat") ? "schoolyard" : work;
      People.Life life = new People.Life(spot, at, false, home, pace, false, child, true, habits);
      ALL.add(new One(who, since, home, life));
      People.TURNS.put(who, folk -> folk.place().equals("town.") ? life : null);
   }

   private static boolean end(ServerPlayer hunter) {
      return Steps.now(hunter).equals("end");
   }

   private static boolean wat(ServerPlayer hunter) {
      return Story.of(hunter).holds("c2.wat=town") && Steps.past(hunter, "c2_home") || sundays(hunter);
   }

   /** He went with Greer, and in the end is sent to school here. */
   private static boolean sundays(ServerPlayer hunter) {
      return Story.of(hunter).holds("c2.wat=greer,e.trust=yes") && end(hunter);
   }

   /** Home with the hunter, or when all is over, whatever he did before. */
   private static boolean ivo(ServerPlayer hunter) {
      return Story.of(hunter).holds("ivo.end=home") && Steps.past(hunter, "c5_after") || !Story.of(hunter).get("ivo.end").isEmpty() && end(hunter);
   }

   // ---------------------------------------------------------------- what stands

   /** Every part and house that the hunter's words have earned. */
   static List<String> wants(ServerLevel level, ServerPlayer hunter) {
      Story story = Story.of(hunter);
      List<String> want = new ArrayList<>();
      if (!Steps.past(hunter, "home")) {
         return want; // chapter 1 dresses the town itself
      }
      want.add(Town.HOMES);
      want.add(Town.SMITHY);
      if (story.holds("c2.wat=town") || sundays(hunter)) {
         want.add("school");
      }
      if (story.holds("c2.bar=town")) {
         want.add("doorman");
      }
      if (story.holds("hesper.with=yes")) {
         want.add(Town.DOCTOR);
         if (!Chapter3Ground.of(level).cloths) {
            want.add(Town.LINE);
         }
      }
      if (!story.get("c4.end").isEmpty()) {
         want.addAll(story.holds("c4.end=broken") ? List.of("yard1", "yard2", "yard3", "yard4", "yard5") : List.of("yard3", "yard4"));
      }
      return want;
   }

   private static void tick(MinecraftServer server) {
      if (server.getTickCount() % 20 != 0) {
         return;
      }
      ServerLevel level = server.overworld();
      List<ServerPlayer> hunters = new ArrayList<>();
      server.getAllLevels().forEach(one -> hunters.addAll(one.players()));
      hunters.removeIf(one -> one instanceof FakePlayer && !Stage.TESTED.contains(one.getUUID()) || Steps.now(one).isEmpty());
      if (!hunters.isEmpty() && Town.stands(level)) {
         look(level, hunters);
      }
   }

   /** Once a second. */
   static void look(ServerLevel level, List<ServerPlayer> hunters) {
      look(level, hunters, true);
   }

   /** quietly: drawn beside the game, a moment later, and nobody feels it. */
   static void look(ServerLevel level, List<ServerPlayer> hunters, boolean quietly) {
      boolean away = hunters.stream().allMatch(one -> Town.far(level, one) > AWAY);
      for (ServerPlayer hunter : hunters) {
         if (away) {
            build(level, hunter, quietly);
         } else if (Town.far(level, hunter) < NEAR && level.isLoaded(Spots.get(level, "town.square") == null ? hunter.blockPosition() : BlockPos.containing(Spots.get(level, "town.square").at()))) {
            folk(level, hunter);
            cloths(level, hunter);
            cap(level, hunter);
         }
      }
   }

   static void build(ServerLevel level, ServerPlayer hunter, boolean quietly) {
      String step = Steps.now(hunter);
      List<String> want = wants(level, hunter);
      boolean school = Town.isOpen(level, "school");
      if (quietly) {
         Town.addQuietly(level, want);
      } else {
         Town.add(level, want);
      }
      if (want.contains(Town.LINE) && Town.has(level, Town.LINE)) {
         Chapter3Ground.of(level).cloths = true; // chapter 3 need not look for a place of its own
         Chapter3Ground.of(level).setDirty();
      }
      if (!school && sundays(hunter) && Town.isOpen(level, "school")) {
         Story.of(hunter).set("town.chimneys", String.valueOf(Story.of(hunter).number("town.chimneys") + 1));
      }
      if (Steps.past(hunter, "home") && !step.startsWith("c8_") && !step.equals("end")) {
         Town.clearTable(level);
      }
   }

   /** For the pictures (places/TownShots): everything that can come, at once; the people follow by themselves. */
   public static void show(ServerLevel level, ServerPlayer hunter, boolean table) {
      Story story = Story.of(hunter);
      if (!story.holds("c4.end=broken")) {
         Steps.jump(hunter, "c5_wall");
         for (String word : List.of("c2.wat", "c2.bar")) {
            story.set(word, "town");
         }
         for (String word : List.of("hesper.with", "c3.home")) {
            story.set(word, "yes");
         }
         story.set("c4.end", "broken");
         story.set("ivo.end", "home");
         build(level, hunter, false);
         Spots.Spot nail = Spots.get(level, "nail.posthouse");
         ItemStack cap = new ItemStack(Items.LEATHER_HELMET);
         cap.set(DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(0x6b3a2c, false));
         hang(level, nail, cap);
         Chapter4Later.trophy(level, story, true);
      }
      if (table && !Town.has(level, Town.TABLE)) {
         Steps.jump(hunter, "c8_ring");
         Town.table(level);
      }
   }

   // ---------------------------------------------------------------- who lives there

   private static void folk(ServerLevel level, ServerPlayer hunter) {
      Play play = Stage.of(hunter);
      for (One one : ALL) {
         Folk there = People.get(level, one.who);
         if (play != null && there != null && (play.in(one.who) || there.told() && Steps.now(hunter).startsWith("c8_"))) {
            continue; // a scene has them, or they sit at the last table; whom chapter 2 has left standing is called home all the same
         }
         if (!one.since.test(hunter)) {
            if (there != null && there.place().equals("town.") && !there.told() && !one.who.equals("hesper")) {
               People.leaves(level, one.who); // of another story than this one
            }
         } else if (there == null || !there.place().equals("town.")) {
            People.settles(level, one.who, one.home == 20 ? "town.posthouse.door" : "town.home." + one.home);
         }
      }
      // after the last evening everybody gets up from the table some time
      if (end(hunter) && play == null) {
         People.loaded(level).stream().filter(one -> one.told() && one.stance() != Stance.EAT && one.place().equals("town.")).forEach(Folk::free); // whoever still sits there: Ending8.late
      }
   }

   /** Who should live there now, by name. */
   static List<String> due(ServerPlayer hunter) {
      return ALL.stream().filter(one -> one.since.test(hunter)).map(One::who).toList();
   }

   // ---------------------------------------------------------------- what hangs there

   private static boolean loaded(ServerLevel level, Vec3 at) {
      return level.areEntitiesLoaded(ChunkPos.asLong(BlockPos.containing(at)));
   }

   private static final int[] SIX = {Chapter3Cloth.RED, Chapter3Cloth.BLUE, Chapter3Cloth.YELLOW, Chapter3Cloth.GREEN, Chapter3Cloth.ORANGE, Chapter3Cloth.PURPLE};

   /** Madder's six cloths, on the line that was put up for them: as chapter 3 hangs them, but where the long table and the doors stay free. */
   private static void cloths(ServerLevel level, ServerPlayer hunter) {
      Spots.Spot line = Spots.get(level, "line.town");
      if (!Town.has(level, Town.LINE) || line == null || !Story.of(hunter).get("later.cloths").isEmpty() || !loaded(level, line.at()) || !loaded(level, line.at().add(14.0, 0.0, 0.0))) {
         return;
      }
      Story.of(hunter).set("later.cloths", "yes");
      Vec3 o = line.at();
      double high = 4.85, sag = 0.35;
      Chapter3Cloth.make(level, new Chapter3Cloth.Spec(Chapter3Cloth.ROPE, 7.0, high, 0.5, 0.0F, 13.0, 1.0, sag, 0.0, 0, Chapter3Cloth.AWAY, 0), o, 0);
      for (int i = 0; i < 6; i++) {
         double at = 1.45 + i * 2.02, t = at / 13.0;
         Chapter3Cloth.make(level, new Chapter3Cloth.Spec(Chapter3Cloth.HANG, 0.5 + at, high - 4 * sag * t * (1 - t), 0.5, 0.0F, 1.6, 2.2 + i % 3 * 0.3, 0.0, 0.05, SIX[i], Chapter3Cloth.AWAY, 0), o, 0);
      }
   }

   static final String CAP = "Ivo's post cap";

   /** Tess takes his cap out of the hunter's bag and hangs it on the nail by the post house door. Whoever wears it keeps it. */
   private static void cap(ServerLevel level, ServerPlayer hunter) {
      Spots.Spot nail = Spots.get(level, "nail.posthouse");
      if (nail == null || !Story.of(hunter).get("later.cap").isEmpty() || !Steps.past(hunter, "c2_home") || hunter.position().distanceToSqr(nail.at()) > 100.0 || !loaded(level, nail.at())) {
         return;
      }
      BlockPos at = BlockPos.containing(nail.at()), wall = at.relative(net.minecraft.core.Direction.fromYRot(nail.yaw()).getOpposite());
      if (!level.getBlockState(at).isAir() || level.getBlockState(wall).getCollisionShape(level, wall).isEmpty()) {
         return; // the player has built there
      }
      for (ItemStack stack : hunter.getInventory().items) {
         if (stack.is(Items.LEATHER_HELMET) && stack.has(DataComponents.ITEM_NAME) && stack.get(DataComponents.ITEM_NAME).getString().equals(CAP) && !stack.isEnchanted()) {
            hang(level, nail, stack.split(1));
            Story.of(hunter).set("later.cap", "yes");
            level.playSound(null, at, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 0.8F, 1.0F);
            Talk.passing(hunter, "Tess", "town_later", "cap");
            return;
         }
      }
   }

   static void hang(ServerLevel level, Spots.Spot nail, ItemStack cap) {
      ArmorStand on = EntityType.ARMOR_STAND.create(level);
      CompoundTag tag = new CompoundTag();
      on.addAdditionalSaveData(tag);
      tag.putBoolean("Invisible", true);
      tag.putBoolean("Small", true);
      tag.putBoolean("Marker", true);
      on.readAdditionalSaveData(tag);
      on.setNoGravity(true);
      on.setInvulnerable(true);
      on.setItemSlot(EquipmentSlot.HEAD, cap);
      on.addTag("later.cap");
      Vec3 back = Vec3.directionFromRotation(0.0F, nail.yaw() + 180.0F).scale(0.24);
      on.moveTo(nail.at().x + back.x, nail.at().y - 0.85, nail.at().z + back.z, nail.yaw(), 0.0F);
      level.addFreshEntity(on);
   }

   // ---------------------------------------------------------------- how those of the yard look

   private static final Map<String, String> BODIES = new LinkedHashMap<>();

   /** The same people as in the yard: their bodies, and copies of their pictures (textures/entity/folk/later_*.png are those of c4). */
   private static void looks() {
      BODIES.put("rigger", "rigger");
      BODIES.put("sorter", "sorter");
      BODIES.put("bellows", "bellows");
      BODIES.put("carter", "carter");
      BODIES.put("spoonman", "spoonman");
      BODIES.put("cook", "yardcook");
      BODIES.forEach((name, hand) -> {
         if (!Look.ALL.containsKey("later_" + name)) {
            Look of = Look.of(Chapter4Hand.BODIES.get(hand)), to = new Look("later_" + name, Chapter4Hand.NAMES.get(hand));
            for (java.lang.reflect.Field field : Look.class.getFields()) {
               if (!java.lang.reflect.Modifier.isStatic(field.getModifiers()) && !java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                  try {
                     field.set(to, field.get(of));
                  } catch (IllegalAccessException e) {
                     throw new IllegalStateException(e);
                  }
               }
            }
         }
      });
   }
}
