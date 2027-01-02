package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.Tess;
import com.huntercampaign.people.Folk;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Scenes;
import com.huntercampaign.scenes.Sides;
import com.huntercampaign.scenes.Thing;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The two side stories of Kingswake (docs/campaign/CHAPTER-7.md): three house numbers in the castle's walls, and a letter for a
 * house where nobody opens. What they remember: c7.houses (ask, done), c7.house.seen, c7.post (has; then nail or take), and where
 * the walls are, c7.at.NAME.
 */
final class EndingSides {
   /** A wall to look at: from which spot, which way first (from how the spot looks), and what must be won for it to be reached. */
   private record Wall(String name, String from, double ahead, double turn, String won) {
   }

   private static final List<Wall> HOUSES = List.of(new Wall("12", "keep.court", 0, 90, "boss.1"), new Wall("14", "keep.hall", 0, -90, "boss.2"), new Wall("13", "keep.chapel", 0, 90, "boss.3"));
   private static final Wall POST = new Wall("post", "keep.door", -3, 90, "boss.2");
   private static final int XP = 2900;
   private static final String TAG = "campaign.ending.house", MINE = "campaign.ending.side";
   private static final Map<UUID, Map<String, Thing>> THINGS = new HashMap<>();

   private EndingSides() {
   }

   static void init() {
      Talk.ACTS.put("endside.", EndingSides::act);
      Sides.MARKS.add(EndingSides::marks);
      Sides.LINES.add(EndingSides::lines);
   }

   // ---------------------------------------------------------------- what is open

   /** From the pass on, and for whoever comes back later. */
   private static boolean open(ServerPlayer hunter) {
      String step = Steps.now(hunter);
      return (step.startsWith("c7_") || step.startsWith("c8_") || step.equals("end")) && hunter.level().dimension().equals(Level.OVERWORLD);
   }

   private static boolean seen(Story story, String house) {
      return (" " + story.get("c7.house.seen") + " ").contains(" " + house + " ");
   }

   private static int count(Story story) {
      String seen = story.get("c7.house.seen").trim();
      return seen.isEmpty() ? 0 : seen.split(" ").length;
   }

   /** Who has something for the hunter now, and which talk; empty for nobody. */
   static String talk(ServerPlayer hunter, Entity one) {
      Story story = Story.of(hunter);
      String step = Steps.now(hunter);
      if (!step.startsWith("c7_")) {
         return "";
      }
      if (story.get("c7.post").isEmpty() && !step.equals("c7_west") && (story.holds("e.ivo=asked") ? one instanceof Folk folk && folk.who().equals(EndingFolk.of("ivo")) : one instanceof Tess)) {
         return story.holds("e.ivo=asked") ? "c7_post_ivo" : "c7_post_tess";
      }
      return story.get("c7.houses").isEmpty() && one instanceof Folk folk && folk.who().equals("folk13") ? "c7_slate" : "";
   }

   // ---------------------------------------------------------------- marks and lines: asked every tick

   static List<Scenes.Mark> marks(ServerPlayer hunter) {
      if (!open(hunter)) {
         return List.of();
      }
      Story story = Story.of(hunter);
      List<Scenes.Mark> marks = new ArrayList<>();
      if (Steps.now(hunter).startsWith("c7_") && (story.get("c7.post").isEmpty() || story.get("c7.houses").isEmpty())) {
         for (Mob one : hunter.serverLevel().getEntitiesOfClass(Mob.class, hunter.getBoundingBox().inflate(32.0, 10.0, 32.0), one -> one instanceof Folk || one instanceof Tess)) {
            if (!talk(hunter, one).isEmpty()) {
               marks.add(new Scenes.Mark(one.getX(), one.getY() + one.getBbHeight() + 0.6, one.getZ(), one.getId(), Scenes.Mark.SIDE));
            }
         }
      }
      THINGS.getOrDefault(hunter.getUUID(), Map.of()).forEach((name, thing) -> {
         if (!thing.isRemoved() && story.holds(name.equals("post") ? "c7.post=has" : "c7.houses=ask")) {
            marks.add(new Scenes.Mark(thing.getX(), thing.getY() + 1.3, thing.getZ(), -1, Scenes.Mark.SIDE));
         }
      });
      return marks;
   }

   static List<String> lines(ServerPlayer hunter) {
      if (!open(hunter)) {
         return List.of();
      }
      Story story = Story.of(hunter);
      List<String> lines = new ArrayList<>();
      if (story.holds("c7.houses=ask")) {
         lines.add("House numbers: " + count(story) + " of 3");
      }
      if (story.holds("c7.post=has")) {
         lines.add("A letter for the castle");
      }
      return lines;
   }

   // ---------------------------------------------------------------- the walls

   /** Once a second: what is near is there to be used. */
   static void tick(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      Map<String, Thing> things = THINGS.computeIfAbsent(hunter.getUUID(), id -> new HashMap<>());
      boolean open = open(hunter);
      for (Wall wall : HOUSES) {
         wall(hunter, things, wall, open && !seen(story, wall.name) && EndingWatch.won(hunter, wall.won), "A number, cut in the stone");
      }
      wall(hunter, things, POST, open && story.holds("c7.post=has") && EndingWatch.won(hunter, POST.won), "A bare bit of wall by the door");
   }

   private static void wall(ServerPlayer hunter, Map<String, Thing> things, Wall wall, boolean wanted, String label) {
      Thing thing = things.get(wall.name);
      Spots.Spot from = wanted ? Spots.get(hunter.serverLevel(), wall.from) : null;
      if (from == null || hunter.position().distanceTo(from.at()) > 44.0) {
         if (thing != null) {
            thing.discard();
            things.remove(wall.name);
         }
         return;
      }
      if (thing != null && !thing.isRemoved()) {
         return;
      }
      Spots.Spot at = find(hunter.serverLevel(), Story.of(hunter), wall, from);
      if (at == null) {
         return;
      }
      if (wall != POST) {
         carve(hunter.serverLevel(), wall.name, at);
      }
      Thing one = Thing.of(hunter.serverLevel(), "side." + wall.name, ItemStack.EMPTY, label, Thing.HIDDEN);
      one.getPersistentData().putString(MINE, wall.name);
      Vec3 out = at.at().add(Vec3.directionFromRotation(0.0F, at.yaw()).scale(0.3));
      one.moveTo(out.x, out.y - 0.25, out.z, at.yaw(), 0.0F);
      hunter.serverLevel().addFreshEntity(one);
      things.put(wall.name, one);
   }

   /** The face of the nearest plain wall, at the height of the eyes; kept once found. In the real castle columns and doors are in the way: then from a few steps further. */
   private static Spots.Spot find(ServerLevel level, Story story, Wall wall, Spots.Spot from) {
      String key = "c7.at." + wall.name, kept = story.get(key);
      if (!kept.isEmpty()) {
         String[] by = kept.split(" ");
         return new Spots.Spot(new Vec3(Double.parseDouble(by[0]), Double.parseDouble(by[1]), Double.parseDouble(by[2])), Float.parseFloat(by[3]));
      }
      Direction looks = Direction.fromYRot(from.yaw());
      Direction first = Direction.fromYRot(from.yaw() + wall.turn);
      for (double more : new double[] {0.0, 5.0, -5.0, 10.0, -10.0, 15.0, -15.0}) {
         BlockPos start = BlockPos.containing(from.at().add(Vec3.atLowerCornerOf(looks.getNormal()).scale(wall.ahead + more)));
         for (Direction way : new Direction[] {first, first.getOpposite(), looks, looks.getOpposite()}) {
            Spots.Spot at = face(level, start, way, from);
            if (at != null) {
               story.set(key, at.at().x + " " + at.at().y + " " + at.at().z + " " + at.yaw());
               return at;
            }
         }
      }
      return null;
   }

   private static Spots.Spot face(ServerLevel level, BlockPos start, Direction way, Spots.Spot from) {
      Direction along = way.getClockWise();
      for (int off : new int[] {0, 1, -1, 2, -2, 3, -3, 4, -4}) {
         BlockPos.MutableBlockPos p = start.relative(along, off).mutable();
         for (int i = 0; i < 40 && level.isLoaded(p); i++, p.move(way)) {
            if (!level.getBlockState(p).isAir() || !level.getBlockState(p.above()).isAir()) {
               break; // something stands in the way: not a wall one can walk up to
            }
            BlockPos eye = p.above().relative(way);
            if (level.getBlockState(eye).isAir()) {
               continue;
            }
            Vec3 at = Vec3.atCenterOf(eye).subtract(Vec3.atLowerCornerOf(way.getNormal()).scale(0.515));
            if (i > 1 && at.distanceTo(from.at()) < 42.0 && plain(level, eye, way) && plain(level, eye.below(), way) && plain(level, eye.above(), way)) {
               return new Spots.Spot(at, way.getOpposite().toYRot());
            }
            break;
         }
      }
      return null;
   }

   private static boolean plain(ServerLevel level, BlockPos p, Direction way) {
      var on = level.getBlockState(p);
      return on.isCollisionShapeFullBlock(level, p) && on.isFaceSturdy(level, p, way.getOpposite()) && !on.hasBlockEntity();
   }

   /** The figures stay in the stone: a dark cut, and the light on its lower edge. */
   private static void carve(ServerLevel level, String number, Spots.Spot at) {
      if (!level.getEntitiesOfClass(Display.TextDisplay.class, new AABB(at.at(), at.at()).inflate(1.5), one -> one.getTags().contains(TAG)).isEmpty()) {
         return;
      }
      Vec3 out = Vec3.directionFromRotation(0.0F, at.yaw());
      for (int i = 0; i < 2; i++) {
         Display.TextDisplay text = EntityType.TEXT_DISPLAY.create(level);
         CompoundTag tag = new CompoundTag();
         text.saveWithoutId(tag);
         tag.putString("text", Component.Serializer.toJson(Component.literal(number).withStyle(s -> s.withBold(true)).withColor(i == 0 ? 0xC9C4B8 : 0x17161A), level.registryAccess()));
         tag.putInt("background", 0);
         tag.putString("billboard", "fixed");
         text.load(tag);
         text.addTag(TAG);
         Vec3 to = at.at().add(out.scale(0.002 + i * 0.004)).add(0.0, -0.13 - (i == 0 ? 0.022 : 0.0), 0.0);
         text.moveTo(to.x, to.y, to.z, at.yaw(), 0.0F);
         level.addFreshEntity(text);
      }
   }

   // ---------------------------------------------------------------- what the hunter does

   /** Somebody or something was used. True: it was one of these, and nothing else happens. */
   static boolean used(ServerPlayer hunter, Entity one) {
      if (EndingLift.used(hunter, one)) {
         return true;
      }
      if (!open(hunter) || Talk.talking(hunter)) {
         return false;
      }
      String name = one.getPersistentData().getString(MINE);
      if (name.isEmpty()) {
         String talk = talk(hunter, one);
         return !talk.isEmpty() && Talk.open(hunter, one, talk);
      }
      if (THINGS.getOrDefault(hunter.getUUID(), Map.of()).get(name) != one) {
         return false; // another hunter's
      }
      if (name.equals("post")) {
         return Story.of(hunter).holds("c7.post=has") && Talk.open(hunter, one, "c7_post_wall");
      }
      house(hunter, name, one);
      return true;
   }

   private static void house(ServerPlayer hunter, String name, Entity one) {
      Story story = Story.of(hunter);
      if (seen(story, name)) {
         return;
      }
      story.set("c7.house.seen", (story.get("c7.house.seen") + " " + name).trim());
      one.discard();
      int n = count(story);
      story.set("c7.houses", n >= 3 ? "done" : "ask");
      hunter.level().playSound(null, hunter.blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.PLAYERS, 0.25F, 1.6F);
      Talk.passing(hunter, "Tess", "c7_houses", "find." + n);
      if (n >= 3) {
         pay(hunter, "houses");
      }
   }

   private static void pay(ServerPlayer hunter, String what) {
      Story story = Story.of(hunter);
      if (story.get("c7.paid." + what).isEmpty()) {
         story.set("c7.paid." + what, "yes");
         Sys.addXp(hunter, XP, false);
         hunter.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4F, 1.4F);
      }
   }

   private static void act(ServerPlayer hunter, String act) {
      Story story = Story.of(hunter);
      switch (act) {
         case "endside.nail" -> {
            nail(hunter);
            story.set("c7.post", "nail");
            pay(hunter, "post");
         }
         case "endside.take" -> {
            story.set("c7.post", "take");
            hunter.level().playSound(null, hunter.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 0.9F);
            pay(hunter, "post");
         }
         default -> Campaign.LOG.warn("[campaign ending] a talk wants {}, which nobody knows", act);
      }
   }

   /** The letter hangs by the door from then on. */
   private static void nail(ServerPlayer hunter) {
      Spots.Spot from = Spots.get(hunter.serverLevel(), POST.from);
      Spots.Spot at = from == null ? null : find(hunter.serverLevel(), Story.of(hunter), POST, from);
      if (at == null) {
         return;
      }
      ServerLevel level = hunter.serverLevel();
      Direction out = Direction.fromYRot(at.yaw());
      ItemFrame frame = new ItemFrame(level, BlockPos.containing(at.at().add(Vec3.atLowerCornerOf(out.getNormal()).scale(0.4))), out);
      ItemStack letter = new ItemStack(Items.PAPER);
      letter.set(DataComponents.ITEM_NAME, Component.literal("A letter for the castle"));
      frame.setItem(letter, false);
      CompoundTag tag = new CompoundTag();
      frame.addAdditionalSaveData(tag);
      tag.putBoolean("Fixed", true);
      tag.putBoolean("Invisible", true);
      frame.readAdditionalSaveData(tag);
      if (level.getEntitiesOfClass(ItemFrame.class, frame.getBoundingBox().inflate(0.2)).isEmpty()) {
         level.addFreshEntity(frame);
      }
      for (int i = 0; i < 3; i++) {
         level.playSound(null, frame.blockPosition(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.BLOCKS, 0.3F, 1.5F + i * 0.1F);
      }
   }

   static void forget(UUID who) {
      Map<String, Thing> mine = THINGS.remove(who);
      if (mine != null) {
         mine.values().forEach(Entity::discard);
      }
   }

   static void forget() {
      THINGS.clear();
   }
}
