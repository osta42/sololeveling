package com.huntercampaign.scenes;

import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The three side stories of Threescore, open from the night at the post house on: the wrong map, a pot worth stealing, letters not
 * sent. They run beside the road and never hold it up; a small gold mark stands over whoever has something, and using them takes it up.
 * All they remember stands in the story's words: side.map, side.pot, side.letters, side.letter.NAME.
 */
public final class Sides {
   /** What lies about in the land for one hunter's side stories, and when a letter was last put off. */
   private static final class Mine {
      final Map<String, Entity> things = new HashMap<>();
      final Map<String, Integer> later = new HashMap<>();
   }

   private static final Set<String> BEFORE = Set.of("", "cart", "tollmen", "town", "toll");
   static final List<String> LETTERS = List.of("osbert", "cook", "folk6", "ansel", "posy");
   private static final Map<UUID, Mine> MINE = new HashMap<>();
   /** What later chapters add: marks over whoever has something (Scenes.Mark, kind SIDE), and dim lines under the goal. Asked every tick: be quick, and return nothing outside your chapter. */
   public static final List<java.util.function.Function<ServerPlayer, List<Scenes.Mark>>> MARKS = new ArrayList<>();
   public static final List<java.util.function.Function<ServerPlayer, List<String>>> LINES = new ArrayList<>();

   private Sides() {
   }

   static void init() {
      Talk.ACTS.put("scenes.", Sides::act);
   }

   private static boolean open(ServerPlayer hunter) {
      return !BEFORE.contains(Steps.now(hunter));
   }

   private static Mine mine(ServerPlayer hunter) {
      return MINE.computeIfAbsent(hunter.getUUID(), id -> new Mine());
   }

   /** Ivo's five letters are the hunter's now. */
   static void letters(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      if (story.get("side.letters").isEmpty()) {
         story.set("side.letters", "open");
         ItemStack letters = new ItemStack(Items.PAPER, 5);
         letters.set(DataComponents.ITEM_NAME, Component.literal("Letters from Ivo's bag"));
         letters.set(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(List.of(Component.literal("Two years late."))));
         hunter.getInventory().placeItemBackInInventory(letters);
      }
   }

   // ---------------------------------------------------------------- where

   /** The three places of the map: the town's own if it has built them, else off the road by a hill, the street's end and the bend. */
   static Vec3 place(ServerLevel level, int n) {
      Spots.Spot own = Spots.get(level, "side.map." + n);
      if (own != null) {
         return own.at();
      }
      Spots.Spot by = Spots.get(level, n == 1 ? "road.hill" : n == 2 ? "town.streetend" : "road.pitbend");
      if (by == null) {
         return null;
      }
      Vec3 side = Vec3.directionFromRotation(0.0F, by.yaw() + (n == 2 ? 180.0F : 90.0F)).scale(n == 2 ? 26.0 : 22.0);
      return by.at().add(side);
   }

   /** On the ground there; only where the land is loaded. */
   private static Vec3 ground(ServerLevel level, Vec3 at) {
      BlockPos p = BlockPos.containing(at);
      return !level.isLoaded(p) ? null : new Vec3(Math.floor(at.x) + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()), Math.floor(at.z) + 0.5);
   }

   /** The nearest open ground to a place nobody has built for us: grass or earth, three by three and level, no roof and no water. Found once, and kept in the story. */
   static Vec3 open(ServerLevel level, Story story, String key, Vec3 at) {
      if (at == null) {
         return null;
      }
      String kept = story.get("side.at." + key);
      if (!kept.isEmpty()) {
         String[] by = kept.split(" ");
         return new Vec3(Double.parseDouble(by[0]), Double.parseDouble(by[1]), Double.parseDouble(by[2]));
      }
      if (!level.isLoaded(BlockPos.containing(at))) {
         return null;
      }
      for (int r = 0; r <= 16; r++) {
         for (int a = -r; a <= r; a++) {
            for (int b = -r; b <= r; b++) {
               if (Math.max(Math.abs(a), Math.abs(b)) != r) {
                  continue;
               }
               Vec3 on = ground(level, at.add(a, 0.0, b));
               if (on != null && Math.abs(on.y - at.y) < 12.0 && free(level, BlockPos.containing(on))) {
                  story.set("side.at." + key, on.x + " " + on.y + " " + on.z);
                  return on;
               }
            }
         }
      }
      return ground(level, at);
   }

   private static boolean free(ServerLevel level, BlockPos p) {
      for (int a = -1; a <= 1; a++) {
         for (int b = -1; b <= 1; b++) {
            BlockPos q = p.offset(a, 0, b);
            BlockState under = level.getBlockState(q.below());
            if (!under.is(net.minecraft.tags.BlockTags.DIRT) || !level.getBlockState(q).canBeReplaced() || !level.getFluidState(q).isEmpty() || !level.getBlockState(q.above()).isAir()
               || level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, q.getX(), q.getZ()) != p.getY()) {
               return false;
            }
         }
      }
      return true;
   }

   static Vec3 den(ServerLevel level) {
      Spots.Spot own = Spots.get(level, "side.pot"), inn = Spots.get(level, "town.inn");
      return own != null ? own.at() : inn == null ? null : inn.at().add(Vec3.directionFromRotation(0.0F, inn.yaw() + 180.0F).scale(18.0));
   }

   // ---------------------------------------------------------------- the marks

   /** Who has something new for the hunter now. */
   private static boolean has(Story story, String who) {
      String map = story.get("side.map"), pot = story.get("side.pot");
      return switch (who) {
         case "posy" -> map.isEmpty() || map.equals("back") || letter(story, who);
         case "cook" -> pot.isEmpty() || pot.equals("badger") || pot.equals("tell") || letter(story, who);
         case "folk12" -> pot.equals("asked");
         default -> letter(story, who);
      };
   }

   private static boolean letter(Story story, String who) {
      return story.get("side.letters").equals("open") && LETTERS.contains(who) && story.get("side.letter." + who).isEmpty();
   }

   static List<Scenes.Mark> marks(ServerPlayer hunter) {
      if (!open(hunter)) {
         return List.of();
      }
      List<Scenes.Mark> marks = new ArrayList<>();
      Story story = Story.of(hunter);
      for (Mob one : hunter.serverLevel().getEntitiesOfClass(Mob.class, hunter.getBoundingBox().inflate(32.0, 12.0, 32.0), one -> !Cast.who(one).isEmpty() && one.isAlive())) {
         if (has(story, Cast.who(one))) {
            marks.add(new Scenes.Mark(one.getX(), one.getY() + one.getBbHeight() + 0.6, one.getZ(), one.getId(), Scenes.Mark.SIDE));
         }
      }
      if (story.get("side.map").equals("1")) {
         for (int n = 1; n <= 3; n++) {
            Vec3 at = place(hunter.serverLevel(), n);
            if (at != null && !story.get("side.maps").contains(String.valueOf(n))) {
               Vec3 on = open(hunter.serverLevel(), story, String.valueOf(n), at);
               Vec3 mark = on == null ? at : on;
               marks.add(new Scenes.Mark(mark.x, mark.y + 2.6, mark.z, -1, Scenes.Mark.SIDE));
            }
         }
      }
      return marks;
   }

   /** One dim line for each that is under way. */
   static List<String> lines(ServerPlayer hunter) {
      List<String> lines = new ArrayList<>();
      if (open(hunter)) {
         Story story = Story.of(hunter);
         switch (story.get("side.map")) {
            case "1" -> lines.add("Posy's map: " + story.get("side.maps").length() + " of 3 seen");
            case "back" -> lines.add("Tell Posy about her map");
            default -> {
            }
         }
         switch (story.get("side.pot")) {
            case "asked" -> lines.add("Follow the stew from the inn");
            case "badger", "tell" -> lines.add("Bring the cook the pot");
            default -> {
            }
         }
         if (story.get("side.letters").equals("open")) {
            lines.add("Ivo's letters: " + LETTERS.stream().filter(one -> letter(story, one)).count() + " left");
         }
      }
      return lines;
   }

   // ---------------------------------------------------------------- each tick

   static void tick(ServerPlayer hunter) {
      if (hunter.tickCount % 10 != 0 || !open(hunter)) {
         return;
      }
      ServerLevel level = hunter.serverLevel();
      Story story = Story.of(hunter);
      Mine mine = mine(hunter);
      if (story.get("side.map").equals("1")) {
         for (int n = 1; n <= 3; n++) {
            Vec3 at = place(level, n);
            if (at == null || story.get("side.maps").contains(String.valueOf(n)) || Stage.flat(at, hunter.position()) > 48.0 || shown(mine, "map" + n)) {
               continue;
            }
            Vec3 on = open(level, story, String.valueOf(n), at);
            if (on != null) {
               build(level, story, n, BlockPos.containing(on));
               thing(mine, level, "map" + n, new ItemStack(n == 1 ? Items.STONE : n == 2 ? Items.OAK_BOAT : Items.OAK_DOOR), n == 1 ? "A fallen stone" : n == 2 ? "A very small sea" : "A door", Thing.HIDDEN, on.add(0.0, n == 2 ? -0.2 : 0.2, 0.0));
            }
         }
      }
      Vec3 den = den(level);
      if (den != null && story.get("side.pot").equals("asked")) {
         if (Stage.flat(den, hunter.position()) < 48.0 && !shown(mine, "sexton")) {
            Vec3 on = open(level, story, "pot", den);
            if (on != null) {
               mine.things.put("sexton", Others.sexton(level, new Spots.Spot(on, 180.0F)));
               thing(mine, level, "pot", new ItemStack(Items.CAULDRON), "", Thing.BLOCK, on.add(0.8, 0.0, 0.4));
            }
         }
         Vec3 pot = open(level, story, "pot", den);
         drips(hunter, level, pot == null ? den : pot);
      }
      // the pot itself, once it has been handed over
      if (story.holds("side.pot=badger") || story.holds("side.pot=tell")) {
         if (story.get("side.pot.had").isEmpty() && !Talk.talking(hunter)) {
            story.set("side.pot.had", "yes");
            ItemStack pot = new ItemStack(Items.CAULDRON);
            pot.set(DataComponents.ITEM_NAME, Component.literal("The good pot"));
            hunter.getInventory().placeItemBackInInventory(pot);
            away(mine, "pot");
            Others.sextonGoes(mine.things.remove("sexton"));
            level.playSound(null, hunter.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8F, 0.7F);
         }
      }
      // one is for somebody whose widow has gone away: nobody is left to give it to
      if (letter(story, "ansel") && story.get("ruddock.end").equals("work") && Steps.past(hunter, "home")) {
         story.set("side.letter.ansel", "kept");
         letters(hunter, story);
      }
   }

   private static boolean shown(Mine mine, String what) {
      Entity one = mine.things.get(what);
      return one != null && !one.isRemoved();
   }

   private static void thing(Mine mine, ServerLevel level, String what, ItemStack item, String label, int how, Vec3 at) {
      Thing one = Thing.of(level, what, item, label, how);
      one.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
      level.addFreshEntity(one);
      mine.things.put(what, one);
   }

   private static void away(Mine mine, String what) {
      Entity one = mine.things.remove(what);
      if (one != null) {
         one.discard();
      }
   }

   /** Stew down the back step: drops of it on the ground all the way to where it went, for this hunter's eyes. */
   private static void drips(ServerPlayer hunter, ServerLevel level, Vec3 den) {
      Spots.Spot inn = Spots.get(level, "town.inn");
      if (inn == null || Stage.flat(inn.at(), hunter.position()) > 40.0 && Stage.flat(den, hunter.position()) > 40.0) {
         return;
      }
      DustParticleOptions stew = new DustParticleOptions(new Vector3f(0.55F, 0.32F, 0.12F), 1.3F);
      int drops = (int)(Stage.flat(inn.at(), den) / 1.6);
      for (int i = 0; i <= drops; i++) {
         Vec3 at = ground(level, inn.at().lerp(den, (double)i / Math.max(1, drops)).add(Math.sin(i * 2.3) * 0.5, 0.0, Math.cos(i * 1.7) * 0.5));
         if (at != null) {
            hunter.connection.send(new ClientboundLevelParticlesPacket(stew, false, at.x, at.y + 0.08, at.z, 0.08F, 0.0F, 0.08F, 0.0F, 2));
         }
      }
   }

   /** What stands at the three places; of the game's own blocks, and only on ground that gives way to nothing. */
   private static void build(ServerLevel level, Story story, int n, BlockPos at) {
      if (story.get("side.built").contains(String.valueOf(n))) {
         return;
      }
      story.set("side.built", story.get("side.built") + n);
      switch (n) {
         case 1 -> { // a milestone on its side, half in the grass
            put(level, at, Blocks.STONE_BRICK_SLAB.defaultBlockState());
            put(level, at.east(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            put(level, at.west(), Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState());
            put(level, at.east().north(), Blocks.SHORT_GRASS.defaultBlockState());
         }
         case 2 -> {
            for (BlockPos p : List.of(at, at.east(), at.south(), at.east().south())) {
               if (level.getBlockState(p.below(2)).isSolidRender(level, p.below(2))) {
                  put(level, p.below(), Blocks.WATER.defaultBlockState());
               }
            }
            put(level, at.north(), Blocks.OAK_FENCE.defaultBlockState());
            put(level, at.north().above(), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
            put(level, at.west(), Blocks.SPRUCE_TRAPDOOR.defaultBlockState());
         }
         default -> {
            put(level, at, Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH));
            put(level, at.above(), Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
         }
      }
   }

   private static void put(ServerLevel level, BlockPos at, BlockState state) {
      level.setBlock(at, state, 2 | 16);
   }

   // ---------------------------------------------------------------- used

   /** Somebody or something was used outside of what the scene wanted. True: a side story had an answer. */
   static boolean used(ServerPlayer hunter, Entity what, String who) {
      if (!open(hunter) || Talk.talking(hunter)) {
         return false;
      }
      Story story = Story.of(hunter);
      Mine mine = mine(hunter);
      if (who.startsWith("map") && who.length() == 4) {
         found(hunter, story, mine, who.charAt(3) - '0');
         return true;
      }
      String talk = switch (who) {
         case "posy" -> story.get("side.map").isEmpty() ? "scene_map" : story.get("side.map").equals("back") ? "scene_map2" : "";
         case "cook" -> story.get("side.pot").isEmpty() ? "scene_pot" : List.of("badger", "tell").contains(story.get("side.pot")) ? "scene_pot3" : "";
         case "folk12" -> story.get("side.pot").equals("asked") ? "scene_pot2" : "";
         default -> "";
      };
      if (talk.isEmpty() && letter(story, who)) {
         talk = "scene_letter_" + who;
      }
      // put off a moment ago: this time they have their own things to say
      if (talk.isEmpty() || hunter.tickCount - mine.later.getOrDefault(talk, -10000) < 300) {
         if (who.equals("cook") && story.get("side.pot").equals("asked") || who.equals("posy") && story.get("side.map").equals("1")) {
            say(hunter, who, who.equals("cook") ? "scene_pot" : "scene_map", "on");
            return true;
         }
         return false;
      }
      mine.later.put(talk, hunter.tickCount);
      return Talk.open(hunter, what, talk);
   }

   private static void say(ServerPlayer hunter, String who, String talk, String occasion) {
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(hunter, new Talk.Passing(Cast.name(who), Lines.pick(talk, occasion)));
   }

   private static void found(ServerPlayer hunter, Story story, Mine mine, int n) {
      away(mine, "map" + n);
      if (story.get("side.maps").contains(String.valueOf(n))) {
         return;
      }
      story.set("side.maps", story.get("side.maps") + n);
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(hunter, new Talk.Passing("", Lines.pick("scene_map", "find" + n)));
      hunter.level().playSound(null, hunter.blockPosition(), n == 3 ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.7F, n == 3 ? 0.6F : 1.2F);
      hunter.getInventory().placeItemBackInInventory(switch (n) {
         case 1 -> new ItemStack(Items.GOLDEN_APPLE);
         case 2 -> new ItemStack(Items.LANTERN, 2);
         default -> new ItemStack(Items.ENDER_PEARL, 2);
      });
      Sys.addXp(hunter, 25, false);
      if (story.get("side.maps").length() >= 3) {
         story.set("side.map", "back");
      }
   }

   private static void act(ServerPlayer hunter, String act) {
      Story story = Story.of(hunter);
      if (act.equals("scenes.map")) {
         Sys.addXp(hunter, 75, false);
         Spots.Spot square = Spots.get(hunter.serverLevel(), "town.square");
         BlockPos at = square == null ? hunter.blockPosition() : BlockPos.containing(square.at());
         ItemStack map = net.minecraft.world.item.MapItem.create(hunter.level(), at.getX(), at.getZ(), (byte)1, true, false);
         map.set(DataComponents.ITEM_NAME, Component.literal("Posy's map"));
         hunter.getInventory().placeItemBackInInventory(map);
      } else if (act.equals("scenes.pot")) {
         Sys.addXp(hunter, 120, false);
         take(hunter, "The good pot", 1);
         hunter.getInventory().placeItemBackInInventory(new ItemStack(Items.RABBIT_STEW));
         hunter.getInventory().placeItemBackInInventory(new ItemStack(Items.COOKED_BEEF, 8));
      } else if (act.startsWith("scenes.letter.")) {
         take(hunter, "Letters from Ivo's bag", 1);
         Sys.addXp(hunter, 20, false);
         letters(hunter, story);
      } else {
         com.huntercampaign.Campaign.LOG.warn("[campaign scenes] a talk wants {}, which nobody knows", act);
      }
   }

   private static void letters(ServerPlayer hunter, Story story) {
      if (LETTERS.stream().noneMatch(one -> letter(story, one))) {
         story.set("side.letters", "done");
         Sys.addXp(hunter, 50, false);
      }
   }

   private static void take(ServerPlayer hunter, String name, int count) {
      for (ItemStack one : hunter.getInventory().items) {
         Component called = one.get(DataComponents.ITEM_NAME);
         if (called != null && called.getString().equals(name)) {
            one.shrink(count);
            return;
         }
      }
   }

   static void close(ServerPlayer hunter) {
      Mine mine = MINE.remove(hunter.getUUID());
      if (mine != null) {
         mine.things.forEach((what, one) -> {
            if (what.equals("sexton")) {
               Others.sextonGoes(one);
            } else {
               one.discard();
            }
         });
      }
   }
}
