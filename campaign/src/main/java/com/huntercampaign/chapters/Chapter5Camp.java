package com.huntercampaign.chapters;

import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scenes;
import com.huntercampaign.scenes.Sides;
import com.huntercampaign.scenes.Stage;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** What the camp does all day, by where the story stands, and who has what to say. */
final class Chapter5Camp {
   enum Hour { DAY, EVENING, DUSK, NIGHT, IRON }

   private record Task(String spot, Stance stance) {
   }

   /** Led by a scene just now, and by which. */
   private static final Map<String, Play> TAKEN = new HashMap<>();
   private static final Map<String, Task> GIVEN = new HashMap<>();
   private static final Map<String, Task> DAY = Map.ofEntries(Map.entry("c5_maud", new Task("maud", Stance.READ)), Map.entry("c5_hob", new Task("day.c5_hob", Stance.GROUND)), Map.entry("c5_sella", new Task("day.c5_sella", Stance.HEAD_DOWN)),
      Map.entry("c5_jory", new Task("tower.jory", Stance.HAMMER)), Map.entry("c5_fenn", new Task("day.c5_fenn", Stance.ARMS_FOLDED)), Map.entry("c5_oda", new Task("day.c5_oda", Stance.ARMS_FOLDED)),
      Map.entry("c5_carpenter", new Task("end.1", Stance.GROUND)), Map.entry("c5_knitter", new Task("end.2", Stance.GROUND)), Map.entry("c5_oldman", new Task("end.3", Stance.GROUND)), Map.entry("c5_girl", new Task("day.c5_girl", Stance.GARDEN)),
      Map.entry("c5_smith", new Task("day.c5_smith", Stance.HAMMER)), Map.entry("c5_mother", new Task("day.c5_mother", Stance.SWEEP)), Map.entry("ivo", new Task("pot", Stance.STIR)));

   private Chapter5Camp() {
   }

   static void init() {
      NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
         if (event.getServer().getTickCount() % 5 == 0) {
            tick(event.getServer().overworld());
         }
      });
      // no monster and no beast comes up by itself in the camp or on the causeway: the night there belongs to one thing
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent event) -> {
         if ((event.getSpawnType() == net.minecraft.world.entity.MobSpawnType.NATURAL || event.getSpawnType() == net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION) && (event.getEntity() instanceof net.minecraft.world.entity.monster.Enemy || event.getEntity() instanceof Animal) && event.getLevel() instanceof ServerLevel level) {
            Spots.Spot middle = Spots.get(level, "c5.cause.in");
            if (middle != null && middle.at().distanceToSqr(event.getX(), middle.at().y, event.getZ()) < 110.0 * 110.0) {
               event.setSpawnCancelled(true);
            }
         }
      });
      // who says what when they are spoken to
      for (String who : Chapter5Looks.EVERY) {
         People.TALKS.put(who, hunter -> switch (who) {
            case "ivo" -> Steps.now(hunter).startsWith("c5_") ? "c5_ivo" : null; // at home he has other things to say, folk_ivo
            case "c5_maud" -> "c5_maud";
            case "c5_hob" -> "c5_hob";
            case "c5_sella" -> "c5_sella";
            case "c5_jory" -> "c5_jory";
            case "c5_fenn" -> "c5_fenn";
            case "c5_oda" -> "c5_oda";
            case "c5_carpenter", "c5_knitter", "c5_oldman" -> "c5_three";
            default -> who.startsWith("c5_quiet") ? "c5_quiet" : who;
         });
      }
      Talk.ACTS.put("c5.", Chapter5Camp::act);
      Sides.MARKS.add(Chapter5Camp::marks);
      Sides.LINES.add(Chapter5Camp::lines);
   }

   /** A scene leads them now, until it is over or gives them back. */
   static Folk take(Play p, String who) {
      TAKEN.put(who, p);
      GIVEN.remove(who);
      Folk one = People.get(p.level(), who);
      if (one == null) {
         Task task = task(who, hour(p.hunter));
         Spots.Spot at = Spots.get(p.level(), "c5." + task.spot);
         one = People.make(p.level(), who, at == null ? new Spots.Spot(p.hunter.position(), 0.0F) : at);
      }
      return one.hide(false);
   }

   /** A new day, or a jump in time: everybody is where they belong, nobody walks there first. */
   static void begin() {
      GIVEN.clear();
   }

   static void give(String who) {
      TAKEN.remove(who);
   }

   static Hour hour(ServerPlayer hunter) {
      return switch (Steps.now(hunter)) {
         case "c5_road", "c5_camp", "c5_dawn" -> Hour.DUSK;
         case "c5_ivo" -> Hour.EVENING;
         case "c5_fire", "c5_night" -> Hour.NIGHT;
         case "c5_boss" -> {
            Chapter5Bird he = Chapter5Bird.of(hunter);
            yield he != null && he.part() == 3 || !Story.of(hunter).get("c5.beaten").isEmpty() ? Hour.IRON : Hour.NIGHT;
         }
         case "c5_day", "c5_after" -> Hour.DAY;
         default -> {
            long now = hunter.level().getDayTime() % 24000L;
            yield now < 11500L ? Hour.DAY : now < 13000L ? Hour.DUSK : now < 15500L ? Hour.EVENING : now < 23000L ? Hour.NIGHT : Hour.DUSK;
         }
      };
   }

   private static final Stance[] WORK = {Stance.SWEEP, Stance.HAMMER, Stance.READ, Stance.GARDEN, Stance.HANDS_BACK, Stance.ARMS_FOLDED};

   /** Those without names: six live by the two small fires, six by tents of their own. */
   private static Task quiet(int i, Hour hour) {
      return switch (hour) {
         case DUSK -> new Task("quiet." + i, i % 3 == 0 ? Stance.ARMS_FOLDED : Stance.LISTEN);
         case IRON -> new Task("quiet." + i, i % 2 == 0 ? Stance.HAMMER : Stance.LISTEN);
         default -> i <= 6 ? new Task("hearth." + i, i % 3 == 2 && hour == Hour.DAY ? Stance.CHAT : Stance.GROUND)
            : hour == Hour.DAY ? new Task("tent." + (i + 6), WORK[i - 7]) : hour == Hour.EVENING ? new Task("tent." + (i + 6), i % 2 == 0 ? Stance.GROUND : Stance.CHAT) : new Task("in." + (i + 6), Stance.GROUND);
      };
   }

   private static Task task(String who, Hour hour) {
      int q = Chapter5Looks.QUIET.indexOf(who);
      if (q >= 0) {
         return quiet(q + 1, hour);
      }
      int i = Chapter5Looks.ALL.indexOf(who); // Ivo is 0, the camp 1 to 12
      if (i == 0) {
         return switch (hour) {
            case NIGHT -> new Task("fire.1", Stance.SIT);
            case IRON -> new Task("iron", Stance.HAMMER);
            default -> DAY.get(who);
         };
      }
      return switch (hour) {
         case DAY -> DAY.get(who);
         case DUSK -> new Task("crowd." + i, i % 4 == 0 ? Stance.ARMS_FOLDED : i % 3 == 0 ? Stance.HANDS_BACK : Stance.LISTEN);
         case IRON -> new Task("crowd." + i, i % 2 == 0 ? Stance.HAMMER : Stance.LISTEN);
         case EVENING -> i <= 4 ? new Task("bench." + i, Stance.EAT) : i == 5 ? DAY.get(who) : new Task("tent." + i, i % 2 == 0 ? Stance.GROUND : Stance.STAND);
         case NIGHT -> new Task("in." + i, Stance.GROUND);
      };
   }

   private static void tick(ServerLevel level) {
      Spots.Spot middle = Spots.get(level, "c5.kitchen");
      if (middle == null) {
         return;
      }
      ServerPlayer hunter = null;
      for (ServerPlayer one : level.players()) {
         double far = one.position().subtract(middle.at()).horizontalDistance();
         if (far < 170.0 && !one.isSpectator() && (hunter == null || far < hunter.position().subtract(middle.at()).horizontalDistance())) {
            hunter = one;
         }
      }
      if (hunter == null || !level.isLoaded(net.minecraft.core.BlockPos.containing(middle.at()))) {
         return;
      }
      TAKEN.values().removeIf(p -> Stage.of(p.hunter) != p);
      Story story = Story.of(hunter);
      String end = story.get("ivo.end");
      boolean over = !end.isEmpty() && !Steps.now(hunter).equals("c5_dawn") && !Steps.now(hunter).equals("c5_after");
      Hour hour = hour(hunter);
      if (level.getServer().getTickCount() % 40 == 0 && Steps.now(hunter).startsWith("c5_")) {
         wild(level);
      }
      for (String who : Chapter5Looks.EVERY) {
         if (TAKEN.containsKey(who)) {
            continue;
         }
         Folk one = People.get(level, who);
         // who has gone home is not here any more
         if (over && (end.equals("leads") || end.equals("home") && who.equals("ivo"))) {
            if (one != null && one.position().subtract(middle.at()).horizontalDistance() < 200.0) {
               one.discard();
            }
            continue;
         }
         Task task = task(who, hour);
         if (over && end.equals("home") && who.equals("c5_maud") && hour != Hour.NIGHT && hour != Hour.DUSK) {
            task = new Task("pot", Stance.STIR); // she has the ladle now
         }
         Spots.Spot at = Spots.get(level, "c5." + task.spot);
         if (at == null) {
            continue;
         }
         boolean fresh = one == null;
         if (fresh) {
            one = People.make(level, who, at);
         }
         if (fresh || !one.told() || !task.equals(GIVEN.get(who))) {
            boolean high = Math.abs(one.getY() - at.at().y) > 5.0; // up and down ladders nobody sees them go
            boolean set = !GIVEN.containsKey(who) || one.position().distanceTo(at.at()) > 60.0 || high;
            GIVEN.put(who, task);
            (set ? one.place(at) : one.walk(at)).hold(task.stance).quiet(false);
            one.setNoGravity(task.stance.seated() && one.isNoGravity());
         }
      }
   }

   /** Cowbells mean one thing here. Beasts that came with the land go, and monsters made of them by lightning, while the chapter runs; whoever belongs to somebody stays. */
   static int wild(ServerLevel level) {
      BlockPos o = Chapter5Place.middle(level);
      int gone = 0;
      for (Mob one : level.getEntitiesOfClass(Mob.class, new AABB(o.getX() - 62, o.getY() - 12, o.getZ() - 52, o.getX() + 98, o.getY() + 30, o.getZ() + 52), Chapter5Camp::nobodys)) {
         one.discard();
         gone++;
      }
      return gone;
   }

   /** Only the game's own creatures: the story's people, Tess, bosses and other mods' creatures are never meant. */
   static boolean nobodys(Mob one) {
      return (one instanceof Animal || one instanceof net.minecraft.world.entity.monster.Enemy) && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(one.getType()).getNamespace().equals("minecraft") && !one.hasCustomName() && !one.isLeashed() && !one.isPassenger() && !one.isVehicle() && one.getTags().isEmpty()
         && !(one instanceof TamableAnimal pet && pet.isTame()) && !(one instanceof AbstractHorse horse && (horse.isTamed() || horse.isSaddled()));
   }

   static void forget() {
      TAKEN.clear();
      GIVEN.clear();
   }

   // ---------------------------------------------------------------- the three side stories: the bag, two places, number seven

   /** By day in the camp, as long as the camp is there; not while the road wants the hunter at the fire or in the fog. */
   private static boolean open(ServerPlayer hunter) {
      return switch (Steps.now(hunter)) {
         case "c5_day", "c5_after", "c5_wall" -> !Story.of(hunter).holds("ivo.end=leads");
         default -> false;
      };
   }

   /** Who has something for the hunter now. */
   private static List<String> waiting(Story story) {
      List<String> who = new ArrayList<>();
      if (story.get("c5.bag").isEmpty()) {
         who.add("c5_hob");
      }
      if (story.get("c5.sella").isEmpty()) {
         who.add("c5_sella");
      }
      if (story.get("c5.seven").isEmpty()) {
         who.add("c5_maud");
      } else if (story.holds("c5.seven=ask")) {
         who.add("c5_fenn");
         who.add("c5_oda");
      }
      return who;
   }

   static List<Scenes.Mark> marks(ServerPlayer hunter) {
      if (!open(hunter)) {
         return List.of();
      }
      List<Scenes.Mark> marks = new ArrayList<>();
      for (String who : waiting(Story.of(hunter))) {
         Folk one = People.get(hunter.serverLevel(), who);
         if (one != null && !one.gone() && !TAKEN.containsKey(who) && one.distanceToSqr(hunter) < 48.0 * 48.0) {
            marks.add(new Scenes.Mark(one.getX(), one.getY() + one.getBbHeight() + 0.6, one.getZ(), one.getId(), Scenes.Mark.SIDE));
         }
      }
      return marks;
   }

   static List<String> lines(ServerPlayer hunter) {
      return open(hunter) && Story.of(hunter).holds("c5.seven=ask") ? List.of("Ask Fenn or Oda who is number seven") : List.of();
   }

   // ---------------------------------------------------------------- what an answer does

   private static void act(ServerPlayer hunter, String act) {
      Story story = Story.of(hunter);
      if (act.startsWith("c5.pay.")) { // a side story is over: paid once
         String word = "c5.paid." + act.substring(7);
         if (story.get(word).isEmpty()) {
            story.set(word, "yes");
            Sys.addXp(hunter, 2900, false);
            hunter.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4F, 1.4F);
         }
      } else if (act.equals("c5.board")) {
         Spots.Spot at = Spots.get(hunter.serverLevel(), "c5.board");
         if (at != null) {
            var p = net.minecraft.core.BlockPos.containing(at.at());
            hunter.serverLevel().setBlock(p, Blocks.BIRCH_TRAPDOOR.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, net.minecraft.core.Direction.WEST).setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true), 3);
            for (int i = 0; i < 3; i++) {
               hunter.serverLevel().playSound(null, p, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.BLOCKS, 0.35F, 1.3F + i * 0.1F);
            }
         }
         story.set("c5.board", "yes");
      }
   }

   static List<String> people() {
      return Chapter5Looks.ALL.subList(1, Chapter5Looks.ALL.size());
   }
}
