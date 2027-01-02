package com.huntercampaign.scenes;

import com.huntercampaign.Company;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import com.sololeveling.Net;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Threescore: the eleven scenes of docs/campaign/CHAPTER-1.md. The texts stand in talk/scene_*.json. */
public final class Chapter1 {
   private Chapter1() {
   }

   static void init() {
      cart();
      tollmen();
      town();
      toll();
      roof();
      post();
      way();
      pit();
      ruddock();
      scales();
      home();
   }

   /** Every word the chapter has set, for a fresh beginning. */
   static void forget(ServerPlayer hunter) {
      Others.grown(hunter.serverLevel(), false);
      Story story = Story.of(hunter);
      for (String word : List.of("step", "where", "past", "weapon", "told.window", "bag.kind", "post.hand", "bell.like", "ivo.said", "pit.way", "pit.marrit", "pit.mended", "scene.road", "pit.ledger", "pit.freed", "ruddock.met", "ruddock.parried", "ruddock.falls", "ruddock.end",
         "home.said", "town.chimneys", "scene.mark", "tess", "tess.waits", "tess.met", "falls", "foes.cold", "foes.shed", "foes.weigher", "foes.overseer", "foes.watch", "foes.wake", "foes.xp", "foes.settled", "foes.drain", "foes.soup", "foes.falls",
         "side.map", "side.maps", "side.built", "side.at.1", "side.at.2", "side.at.3", "side.at.pot", "side.bed", "side.pot", "side.pot.had", "side.tools", "side.letters", "side.letter.osbert", "side.letter.cook", "side.letter.folk6", "side.letter.ansel", "side.letter.posy")) {
         story.set(word, "");
      }
   }

   // ---------------------------------------------------------------- 1. the cart

   /** The cart on its way: where it goes, how fast, and who pulls. */
   private static final class Ride {
      Wagon cart;
      final Horse[] team = new Horse[2];
      List<Vec3> way;
      double gone, speed, whole;
      boolean bolts, over;
      BlockPos lit;

      /** So far along the road, on the ground. */
      Vec3 along(ServerLevel level, double far) {
         double left = far;
         for (int i = 0; i + 1 < this.way.size(); i++) {
            Vec3 a = this.way.get(i), b = this.way.get(i + 1);
            double part = Stage.flat(a, b);
            if (left <= part || i + 2 == this.way.size()) {
               return ground(level, a.lerp(b, left / part));
            }
            left -= part;
         }
         return this.way.getFirst();
      }
   }

   private static Vec3 ground(ServerLevel level, Vec3 at) {
      // four columns about it, so that it rolls over a step instead of jumping
      double sum = 0.0;
      for (int i = 0; i < 4; i++) {
         int x = (int)Math.floor(at.x + (i % 2 == 0 ? 0.6 : -0.6)), z = (int)Math.floor(at.z + (i < 2 ? 0.6 : -0.6));
         int y = (int)Math.floor(at.y) + 3;
         while (y > at.y - 4.0 && level.getBlockState(new BlockPos(x, y - 1, z)).getCollisionShape(level, new BlockPos(x, y - 1, z)).isEmpty()) {
            y--;
         }
         sum += y;
      }
      return new Vec3(at.x, sum / 4.0, at.z);
   }

   /** The way of the cart: road.way.1 and on if the road names them, and to the ditch. */
   private static List<Vec3> road(Play p) {
      List<Vec3> way = new java.util.ArrayList<>();
      way.add(p.spot("road.cart").at());
      var named = Spots.under(p.level(), "road.way.");
      if (named.isEmpty()) {
         way.addAll(Others.trace(p.level(), way.getFirst(), p.spot("road.ditch").at()));
      }
      named.entrySet().stream().sorted(java.util.Comparator.comparingInt(e -> Integer.parseInt(e.getKey().substring(9)))).forEach(e -> way.add(e.getValue().at()));
      way.add(p.spot("road.ditch").at());
      return way;
   }

   private static Ride ride(Play p) {
      return (Ride)p.notes.get("ride");
   }

   /** Nothing in the hand: a new world of the whole pack begins with other mods' guide books in it. */
   private static void empty(net.minecraft.server.level.ServerPlayer hunter) {
      com.huntercampaign.Story story = com.huntercampaign.Story.of(hunter);
      if (!story.get("bar.tidy").equals("yes")) { // they go into the bag, once: what the hunter puts in the bar later stays there
         story.set("bar.tidy", "yes");
         var bag = hunter.getInventory();
         int to = bag.items.size() - 1;
         for (int i = 0; i < 9; i++) {
            while (to >= 9 && !bag.items.get(to).isEmpty()) {
               to--;
            }
            if (to >= 9 && !bag.items.get(i).isEmpty()) {
               bag.items.set(to, bag.items.get(i));
               bag.items.set(i, ItemStack.EMPTY);
            }
         }
      }
      for (int i = 0; i < 9; i++) {
         if (hunter.getInventory().getItem(i).isEmpty()) {
            hunter.getInventory().selected = i;
            hunter.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(i));
            return;
         }
      }
   }

   private static void saddle(Play p) {
      ServerLevel level = p.level();
      Others.road(level, false);
      Ride ride = new Ride();
      ride.way = road(p);
      for (int i = 0; i + 1 < ride.way.size(); i++) {
         ride.whole += Stage.flat(ride.way.get(i), ride.way.get(i + 1));
      }
      p.notes.put("ride", ride);
      p.closing.add(() -> light(ride, level, null));
      Vec3 from = ride.along(level, 0.0);
      empty(p.hunter);
      p.hunter.stopRiding();
      p.hunter.teleportTo(from.x, from.y + 1.0, from.z);
      ride.cart = p.prop(Wagon.of(level, Wagon.CART, 5), from, p.spot("road.cart").yaw());
      for (int i = 0; i < 2; i++) {
         Horse horse = EntityType.HORSE.create(level);
         horse.setVariant(i == 0 ? net.minecraft.world.entity.animal.horse.Variant.BROWN : net.minecraft.world.entity.animal.horse.Variant.DARK_BROWN);
         horse.setTamed(true);
         horse.setNoAi(true);
         horse.setInvulnerable(true);
         horse.setSilent(false);
         ride.team[i] = p.prop(horse, from, 0.0F);
      }
      Mob tess = p.actor("tess");
      Cast.stay(tess);
      tess.moveTo(from.x, from.y + 1.0, from.z, 0.0F, 0.0F);
      tess.startRiding(ride.cart, true);
      p.hunter.startRiding(ride.cart, true);
      ride.cart.locked = true;
      for (Horse horse : ride.team) {
         horse.setLeashedTo(tess, true); // the reins
      }
      roll(p);
      float yaw = ride.cart.getYRot();
      p.hunter.connection.teleport(p.hunter.getX(), p.hunter.getY(), p.hunter.getZ(), yaw, 4.0F);
      if (p.hunter.getVehicle() != ride.cart) {
         p.hunter.startRiding(ride.cart, true);
      }
   }

   /** One tick of the road. Returns true once it is over. */
   private static boolean roll(Play p) {
      Ride ride = ride(p);
      if (ride == null || ride.cart.isRemoved()) {
         return true;
      }
      // while they talk the horses take their time: the road is always longer than the talk
      double end = ride.whole, before = end - 34.0, left = before - ride.gone;
      double want = ride.bolts ? 0.52 : Math.clamp(left * 0.004, 0.0, 0.11);
      ride.speed += Math.clamp(want - ride.speed, -0.01, ride.bolts ? 0.03 : 0.004);
      ride.gone = Math.min(end, ride.gone + ride.speed);
      ServerLevel level = p.level();
      Vec3 at = ride.along(level, ride.gone), ahead = ride.along(level, Math.min(end, ride.gone + 2.0)), back = ride.along(level, Math.max(0.0, ride.gone - 1.5));
      Vec3 by = ahead.subtract(back);
      float yaw = by.horizontalDistanceSqr() < 0.01 ? ride.cart.getYRot() : (float)Math.toDegrees(Math.atan2(by.z, by.x)) - 90.0F;
      yaw = net.minecraft.util.Mth.approachDegrees(ride.cart.getYRot(), yaw, ride.bolts ? 8.0F : 4.0F);
      double y = ride.cart.getY() + Math.clamp(at.y - ride.cart.getY(), -0.25, 0.25), shake = ride.bolts ? Math.sin(p.hunter.tickCount * 1.9) * 0.05 : Math.sin(p.hunter.tickCount * 0.35) * 0.012 * Math.min(1.0, ride.speed * 12.0);
      float pitch = (float)-Math.toDegrees(Math.atan2(ahead.y - back.y, Math.max(0.1, by.horizontalDistance())));
      ride.cart.moveTo(at.x, y + shake, at.z, yaw, pitch);
      Vec3 side = Vec3.directionFromRotation(0.0F, yaw + 90.0F);
      for (int i = 0; i < 2; i++) {
         if (ride.team[i] != null && !ride.team[i].isRemoved()) {
            Vec3 front = ride.along(level, Math.min(end + 0.0, ride.gone + 3.6));
            Vec3 on = Stage.flat(front, at) < 2.6 ? at.add(Vec3.directionFromRotation(0.0F, yaw).scale(3.6)) : front;
            Vec3 foot = ground(level, on.add(side.scale(i == 0 ? 0.75 : -0.75)));
            double hy = ride.team[i].getY() + Math.clamp(foot.y - ride.team[i].getY(), -0.3, 0.3);
            ride.team[i].moveTo(foot.x, p.age == 0 && ride.gone < 0.2 ? foot.y : hy, foot.z, yaw, 0.0F);
            ride.team[i].setYBodyRot(yaw);
            ride.team[i].setYHeadRot(yaw);
         }
      }
      light(ride, level, BlockPos.containing(at.add(Vec3.directionFromRotation(0.0F, yaw).scale(2.0)).add(0.0, 2.5, 0.0)));
      int beat = ride.bolts ? 3 : 9;
      if (p.hunter.tickCount % beat == 0 && ride.speed > 0.02) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.HORSE_STEP_WOOD, SoundSource.NEUTRAL, ride.bolts ? 0.7F : 0.3F, 0.7F + p.hunter.getRandom().nextFloat() * 0.2F);
      }
      if (p.hunter.tickCount % (ride.bolts ? 7 : 26) == 0 && ride.speed > 0.02) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.NEUTRAL, ride.bolts ? 0.5F : 0.12F, 0.5F + p.hunter.getRandom().nextFloat() * 0.15F);
      }
      return ride.bolts && ride.gone >= end - 0.1;
   }

   /** The lantern's light goes along, as a light of the game's own that takes no room. */
   private static void light(Ride ride, ServerLevel level, BlockPos at) {
      if (at != null && at.equals(ride.lit)) {
         return;
      }
      if (ride.lit != null && level.getBlockState(ride.lit).is(Blocks.LIGHT)) {
         level.setBlock(ride.lit, Blocks.AIR.defaultBlockState(), 2);
      }
      ride.lit = at != null && level.getBlockState(at).isAir() ? at : null;
      if (ride.lit != null) {
         level.setBlock(ride.lit, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15), 2);
      }
   }

   private static void unsaddle(Play p) {
      Ride ride = ride(p);
      if (ride == null || ride.over) {
         return;
      }
      ride.over = true;
      ride.cart.locked = false;
      light(ride, p.level(), null);
      ride.cart.ejectPassengers();
      ride.cart.discard();
      for (Horse horse : ride.team) {
         horse.dropLeash(true, false);
         horse.discard();
      }
   }

   /** While the cart rolls: a beat of its own kind, with the road going on under it. */
   private static void rolling(Scene scene, String name, int ticks, java.util.function.Consumer<Play> start) {
      scene.run(name, 0, start, p -> {
         roll(p);
         return p.age >= Math.max(ticks, p.reading);
      }, p -> p.reading = 0);
   }

   private static void cart() {
      Scene s = Scene.of("cart").needs("road.cart", "road.cart");
      s.stand(p -> p.bare(true));
      s.act(p -> {
         p.story().set("where", "");
         Scenes.dark(p.hunter, 0, 70, 50);
      });
      s.sky(18600L, 1, 18300L, 20500L).rain(true);
      s.act(Chapter1::saddle);
      rolling(s, "rain", 130, p -> p.sound(SoundEvents.HORSE_BREATHE, "", 0.7F, 0.9F));
      s.run("talk cart", 0, p -> p.open("", "cart"), p -> {
         roll(p);
         return !p.talking();
      }, p -> {
         p.hush();
         if (p.story().get("past").isEmpty()) {
            p.story().set("past", "quiet");
         }
      });
      s.rain(false);
      rolling(s, "the rain thins", 90, p -> {
      });
      rolling(s, "one stroke", 75, p -> {
         p.bell(0.34F);
         ride(p).cart.lean();
      });
      rolling(s, "the horses", 24, p -> {
         for (Horse horse : ride(p).team) {
            horse.playSound(SoundEvents.HORSE_AMBIENT, 1.0F, 0.8F);
         }
      });
      rolling(s, "the roof", 60, p -> p.say("tess", "scene_road", "leak"));
      rolling(s, "they rear", 26, p -> {
         for (Horse horse : ride(p).team) {
            horse.setNoAi(false);
            horse.setStanding(true);
            horse.playSound(SoundEvents.HORSE_ANGRY, 1.2F, 0.9F);
         }
         p.say("tess", "scene_road", "whoa");
         p.reading = 0;
      });
      s.run("they bolt", 240, p -> {
         ride(p).bolts = true;
         for (Horse horse : ride(p).team) {
            horse.setStanding(false);
            horse.setNoAi(true);
         }
      }, p -> {
         if (p.age == 30) {
            p.say("tess", "scene_road", "hold");
         }
         return roll(p);
      }, p -> {
         Scenes.dark(p.hunter, 0, 30, 10);
         p.level().playSound(null, p.hunter.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.NEUTRAL, 1.0F, 0.6F);
         p.level().playSound(null, p.hunter.blockPosition(), SoundEvents.HORSE_ANGRY, SoundSource.NEUTRAL, 1.0F, 1.1F);
         unsaddle(p);
         Others.road(p.level(), true);
         wakes(p);
      });
      s.pause(18).card("CHAPTER ONE", "THREESCORE").done();
      s.add();
   }

   /** Wakes in the ditch, and looks out of it: not at its wall, but wherever there is most to see towards Tess and the road. */
   private static void wakes(Play p) {
      Spots.Spot at = p.spot("road.ditch");
      stand(p, "road.ditch");
      Vec3 eyes = at.at().add(0.0, 1.62, 0.0), tess = p.spot("road.tess").at().subtract(at.at());
      float toTess = (float)Math.toDegrees(Math.atan2(tess.z, tess.x)) - 90.0F, best = at.yaw(), up = 0.0F;
      double most = -1.0;
      for (int turn = -90; turn <= 90; turn += 10) {
         for (float tilt : new float[]{-4.0F, -12.0F, -20.0F}) {
            double free = 0.0;
            for (int by = -20; by <= 20; by += 20) { // not through a gap of one block
               Vec3 to = eyes.add(Vec3.directionFromRotation(tilt, toTess + turn + by).scale(14.0));
               free += p.level().clip(new net.minecraft.world.level.ClipContext(eyes, to, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, p.hunter)).getLocation().distanceTo(eyes) * (by == 0 ? 2.0 : 1.0);
            }
            double worth = free - Math.abs(turn) * 0.12 + tilt * 0.35;
            if (worth > most) {
               most = worth;
               best = toTess + turn;
               up = tilt;
            }
         }
      }
      p.hunter.connection.teleport(at.at().x, at.at().y, at.at().z, best, up);
      p.hunter.setYRot(best);
      p.hunter.setXRot(up);
      p.hunter.setYHeadRot(best);
   }

   /** The hunter stands here now. */
   private static void stand(Play p, String spot) {
      Spots.Spot at = p.spot(spot);
      p.hunter.stopRiding();
      p.hunter.setDeltaMovement(Vec3.ZERO);
      p.hunter.fallDistance = 0.0F;
      p.hunter.connection.teleport(at.at().x, at.at().y, at.at().z, at.yaw(), 0.0F);
      p.hunter.setPos(at.at());
   }

   // ---------------------------------------------------------------- 2. flour and blood

   private static final Map<String, String> WEAPONS = new LinkedHashMap<>();

   static {
      WEAPONS.put("sword", "A sword");
      WEAPONS.put("axe", "An axe");
      WEAPONS.put("bow", "A bow");
      WEAPONS.put("staff", "A staff");
      WEAPONS.put("shield", "A shield, and a short blade");
   }

   /** The staff of a spell mod of the pack if there is one, else the plainest thing that looks like a staff. */
   private static ItemStack staff() {
      for (String id : List.of("wizards:staff_wizard", "wizards:wand_novice", "spell_engine:staff")) {
         var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id));
         if (item.isPresent()) {
            return new ItemStack(item.get());
         }
      }
      ItemStack staff = new ItemStack(Items.BLAZE_ROD);
      staff.set(DataComponents.ITEM_NAME, Component.literal("Staff"));
      return staff;
   }

   private static ItemStack look(String weapon) {
      return switch (weapon) {
         case "sword" -> new ItemStack(Items.IRON_SWORD);
         case "axe" -> new ItemStack(Items.IRON_AXE);
         case "bow" -> new ItemStack(Items.BOW);
         case "staff" -> staff();
         default -> new ItemStack(Items.SHIELD);
      };
   }

   /** Takes this one up: into the hand, and the rest goes home with the cart. */
   static void arm(Play p, String weapon) {
      p.story().set("weapon", weapon);
      ItemStack held = p.hunter.getMainHandItem();
      if (!held.isEmpty()) {
         p.hunter.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         p.give(held);
      }
      p.hunter.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon.equals("shield") ? new ItemStack(Items.STONE_SWORD) : look(weapon));
      if (weapon.equals("shield")) {
         ItemStack off = p.hunter.getOffhandItem();
         p.hunter.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
         if (!off.isEmpty()) {
            p.give(off);
         }
      }
      if (weapon.equals("bow")) {
         p.give(new ItemStack(Items.ARROW, 48));
      }
      p.level().playSound(null, p.hunter.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
   }

   /**
    * Where a thing of the spilled load lies: along the road and never across it (there is a hedge on the far side), and where a
    * hunter who stands at the load sees it. along: blocks up the road; near: a little towards its middle.
    */
   public static Vec3 load(ServerLevel level, Spots.Spot load, double along, double near) {
      Vec3 ahead = Vec3.directionFromRotation(0.0F, load.yaw()), middle = Vec3.directionFromRotation(0.0F, load.yaw() - 90.0F);
      Vec3 first = low(level, load.at().add(ahead.scale(along)).add(middle.scale(0.9 + near)));
      for (double nearer : new double[] {0.0, 0.6, 1.2, 1.8}) {
         Vec3 to = low(level, load.at().add(ahead.scale(along)).add(middle.scale(0.9 + near + nearer)));
         if (seen(level, load, to)) {
            return to;
         }
      }
      return first;
   }

   /** Nothing solid between the eyes of somebody at the load and what lies there, and nothing solid around it. */
   public static boolean seen(ServerLevel level, Spots.Spot load, Vec3 to) {
      Vec3 eyes = load.at().add(Vec3.directionFromRotation(0.0F, load.yaw() - 90.0F).scale(1.5)).add(0.0, 1.6, 0.0), at = to.add(0.0, 0.3, 0.0);
      return level.getBlockState(BlockPos.containing(at)).getCollisionShape(level, BlockPos.containing(at)).isEmpty() && level.clip(new net.minecraft.world.level.ClipContext(eyes, at,
         net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getLocation().distanceTo(at) < 0.9;
   }

   private static void lay(Play p) {
      Spots.Spot at = p.spot("road.load");
      int i = 0;
      for (var one : WEAPONS.entrySet()) {
         Vec3 to = load(p.level(), at, (i - 2) * 1.25, i % 2 * 0.5);
         Thing thing = p.prop(Thing.of(p.level(), one.getKey(), look(one.getKey()), one.getValue(), Thing.FLAT), to, at.yaw() + 35.0F * i);
         p.notes.put("thing." + one.getKey(), thing);
         i++;
      }
   }

   /** On the ground there, if the ground is near that height. */
   static Vec3 low(ServerLevel level, Vec3 at) {
      for (int dy = 2; dy >= -3; dy--) {
         BlockPos q = BlockPos.containing(at.x, at.y + dy, at.z);
         if (!level.getBlockState(q.below()).getCollisionShape(level, q.below()).isEmpty() && level.getBlockState(q).getCollisionShape(level, q).isEmpty()) {
            return new Vec3(at.x, q.getY() - 1 + level.getBlockState(q.below()).getCollisionShape(level, q.below()).max(net.minecraft.core.Direction.Axis.Y), at.z);
         }
      }
      return at;
   }

   private static void takeAway(Play p, String... things) {
      for (String thing : things) {
         if (p.notes.remove("thing." + thing) instanceof Entity one) {
            one.discard();
         }
      }
   }

   /** The cart's lantern, thrown clear and still burning: whoever fights here sees whom. */
   private static void lamp(Play p) {
      if (p.notes.containsKey("lamp") || !p.has("road.load")) {
         return;
      }
      Spots.Spot load = p.spot("road.load");
      Vec3 at = low(p.level(), load.at().add(Vec3.directionFromRotation(0.0F, load.yaw()).scale(1.9)));
      p.notes.put("lamp", p.prop(Thing.of(p.level(), "lamp", new ItemStack(Items.LANTERN), "", Thing.BLOCK), at, load.yaw()));
      for (Vec3 by : List.of(at, p.spot("road.ditch").at(), p.spot("road.tess").at(), p.spot("road.tollmen.2").at())) {
         glow(p, by, 13);
      }
   }

   /** Light in the air above a place, gone when the scene is. */
   private static void glow(Play p, Vec3 by, int strong) {
      ServerLevel level = p.level();
      BlockPos light = BlockPos.containing(by.add(0.0, 2.0, 0.0));
      if (level.getBlockState(light).isAir()) {
         level.setBlock(light, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, strong), 2);
         p.closing.add(() -> {
            if (level.getBlockState(light).is(Blocks.LIGHT)) {
               level.setBlock(light, Blocks.AIR.defaultBlockState(), 2);
            }
         });
      }
   }

   /** The cart on its side, if the road was not built with one. */
   private static void wreck(Play p) {
      if (p.has("road.wreck") && !p.notes.containsKey("wreck")) {
         Spots.Spot at = p.spot("road.wreck");
         Wagon cart = p.prop(Wagon.of(p.level(), Wagon.CART, 2), at.at(), at.yaw());
         cart.tips(82.0F);
         p.notes.put("wreck", cart);
      }
   }

   private static void tollmen() {
      Scene s = Scene.of("tollmen").needs("road.ditch", "road.ditch");
      s.stand(Chapter1::wreck).stand(Chapter1::lamp);
      s.act(p -> {
         p.bare(true);
         Scenes.dark(p.hunter, 0, 20, 20);
         if (!p.at("road.ditch", 12.0)) {
            wakes(p);
         }
      });
      s.sky(18900L, 1, 18300L, 21500L);
      s.bring("tess", "road.tess").look("tess", "hunter");
      s.pause(76);
      s.act(p -> {
         // now it is there, in the middle of the air, and only the hunter sees it
         p.bare(false);
         Scenes.greet(p.hunter);
      });
      s.pause(110).talk("tess", "scene_road");
      s.mark("take");
      s.act(p -> {
         p.bare(false);
         if (p.story().get("weapon").isEmpty()) {
            lay(p);
         }
      });
      s.bring("tess", "road.tess");
      s.when("!weapon", w -> {
         w.aim("Take a weapon from the spilled load").way("road.load");
         w.act(p -> p.say("tess", "scene_road", "take"));
         w.until("use weapon", p -> {
            for (String one : WEAPONS.keySet()) {
               if (p.used(one)) {
                  arm(p, one);
                  p.say("tess", "scene_road", one);
                  takeAway(p, WEAPONS.keySet().toArray(String[]::new));
                  return true;
               }
            }
            if (p.age > 0 && p.age % 360 == 0) {
               p.say("tess", "scene_road", "take.again");
            }
            return false;
         });
      });
      s.mark("fight");
      s.stand(p -> {
         p.aim("");
         p.way();
      });
      s.free("tess");
      s.until("the three", Others::fight, Others::beaten);
      s.pause(50).done();
      s.add();
   }

   // ---------------------------------------------------------------- 3. nine chimneys

   private static final String FLOUR = "Pick up the flour sacks by the cart";

   private static void sack(Play p, int n) {
      Spots.Spot at = p.spot("road.load");
      p.notes.put("thing.sack" + n, p.prop(Thing.of(p.level(), "sack", new ItemStack(Blocks.WHITE_WOOL), "A sack of flour", Thing.SACK), load(p.level(), at, (n - 1) * 2.6, n == 1 ? 0.8 : 0.2), 30.0F * n));
   }

   /** The horse that came back: it goes after Tess on its lead, with the flour. */
   private static void packhorse(Play p) {
      if (p.notes.get("horse") instanceof Entity one && !one.isRemoved()) {
         return;
      }
      Mob tess = p.actor("tess");
      Horse horse = EntityType.HORSE.create(p.level());
      horse.setVariant(net.minecraft.world.entity.animal.horse.Variant.BROWN);
      horse.setTamed(true);
      horse.setInvulnerable(true);
      horse.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0.24);
      p.prop(horse, low(p.level(), tess.position().add(Vec3.directionFromRotation(0.0F, tess.getYRot() + 90.0F).scale(2.0))), tess.getYRot());
      horse.setLeashedTo(tess, true);
      p.notes.put("horse", horse);
   }

   private static void town() {
      Scene s = Scene.of("town").needs("town.square", "road.ditch");
      s.stand(Chapter1::wreck).stand(Chapter1::lamp);
      s.bring("tess", "road.tess").look("tess", "hunter");
      s.say("tess", "scene_road", "quick").pause(20);
      s.aim(FLOUR + " (0 of 3)");
      s.act(p -> {
         for (int i = 0; i < 3; i++) {
            sack(p, i);
         }
         packhorse(p);
         p.way("road.load");
         p.say("tess", "scene_road", "flour");
      });
      s.act(p -> p.way("#thing.sack0", "#thing.sack1", "#thing.sack2"));
      s.until("use sack", p -> {
         int had = (int)p.notes.getOrDefault("sacks", 0), before = had;
         for (int i = 0; i < 3; i++) {
            // a hand, a blow that also met somebody else, or a foot against it: all the same to a sack
            if (p.notes.get("thing.sack" + i) instanceof Thing thing && !thing.isRemoved() && (thing.touched() || Stage.flat(thing.position(), p.hunter.position()) < 0.9 && Math.abs(thing.getY() - p.hunter.getY()) < 1.5)) {
               thing.discard();
               had++;
            }
         }
         p.used = "";
         if (had > before) {
            p.notes.put("sacks", had);
            p.level().playSound(null, p.hunter.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.0F, 0.7F);
            p.aim(FLOUR + " (" + had + " of 3)");
            p.say("tess", "scene_road", "flour" + had);
         }
         return had >= 3;
      });
      s.sky(23500L, 500, 23400L, 11500L);
      s.mark("road");
      s.stand(p -> {
         p.aim("");
         p.way();
      });
      s.act(Chapter1::packhorse);
      s.sky(23500L, 320, 23400L, 11500L);
      s.act(p -> p.notes.put("says", "road"));
      s.lead("tess", "road.hill", 9.0);
      s.run("dawn", 200, p -> {
      }, p -> !Sky.moving(), p -> {
      });
      s.look("tess", "hunter").say("tess", "scene_town", "count").pause(70).say("tess", "scene_town", "nine");
      s.mark("gate");
      s.act(Others::roadClear);
      s.act(p -> Others.town(p, false));
      s.act(Chapter1::packhorse);
      s.lead("tess", "town.gate", 9.0).say("tess", "scene_town", "gate");
      s.mark("walk");
      s.act(p -> Others.town(p, false));
      s.act(p -> {
         if (p.notes.get("horse") instanceof Horse horse) {
            horse.dropLeash(true, false); // it knows the way to its stable
            p.props.remove(horse);
            Stage.stays(p, horse, 40.0);
         }
      });
      stop(s, "town.sign", "sign");
      stop(s, "town.founders", "founders");
      stop(s, "town.smithy", "smithy");
      s.act(p -> Others.meets(p, "osbert", "town.bellpost", "POLISH"));
      s.lead("tess", "town.bellpost", 8.0).look("tess", "hunter").say("tess", "scene_town", "post");
      s.look("osbert", "hunter").say("osbert", "scene_town", "osbert.nod").say("osbert", "scene_town", "sold");
      s.free("osbert");
      s.lead("tess", "town.posthouse.door", 8.0).look("tess", "hunter").talk("tess", "scene_town");
      s.done();
      s.add();
   }

   private static void stop(Scene s, String spot, String says) {
      s.lead("tess", spot, 8.0).say("tess", "scene_town", says);
   }

   // ---------------------------------------------------------------- 4. the toll is due

   private static void toll() {
      Scene s = Scene.of("toll").needs("town.square", "town.square");
      s.sky(1500L, 200, 23400L, 11500L);
      s.act(p -> p.say("tess", "scene_town", "square"));
      s.aim("Go back to the square with Tess");
      s.lead("tess", "town.square", 7.0);
      s.aim("");
      s.act(p -> {
         p.sound(SoundEvents.WOODEN_DOOR_CLOSE, "town.square", 0.8F, 0.8F);
         p.say("tess", "scene_toll", "quiet");
         // beside the hunter, out of the way between them and the road he comes by
         Spots.Spot from = p.spot("town.toll");
         Vec3 by = from.at().subtract(p.hunter.position()).multiply(1.0, 0.0, 1.0).normalize();
         Mob tess = p.actor("tess");
         Cast.walk(tess, new Spots.Spot(low(p.level(), p.hunter.position().add(new Vec3(-by.z, 0.0, by.x).scale(2.6)).subtract(by.scale(0.6))), (float)Math.toDegrees(Math.atan2(by.z, by.x)) - 90.0F), 1.1);
      });
      s.pause(24).sound(SoundEvents.WOODEN_DOOR_CLOSE, "town.toll", 1.2F, 0.7F).pause(16).sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, "town.founders", 1.0F, 0.6F);
      // he does the rest himself, and ends the step
      s.act(p -> {
         Spots.Spot from = p.spot("town.toll");
         Ruddock he = Ruddock.toll(p.hunter, from.at());
         p.notes.put("he", he);
         Vec3 back = Vec3.directionFromRotation(0.0F, from.yaw() + 180.0F), side = Vec3.directionFromRotation(0.0F, from.yaw() + 90.0F);
         for (int i = 0; i < 2; i++) {
            p.bring("toll_man" + (i + 1), new Spots.Spot(low(p.level(), from.at().add(back.scale(2.5)).add(side.scale(i == 0 ? 1.2 : -1.2))), from.yaw()));
         }
         p.notes.put("hand", p.prop(Wagon.of(p.level(), Wagon.HAND, 1), low(p.level(), from.at().add(back.scale(3.5))), from.yaw()));
      });
      s.until("the blow", p -> {
         Ruddock he = (Ruddock)p.notes.get("he");
         if (he.isRemoved()) { // the hunter ran off and came back: he comes again
            if (p.at("town.square", 24.0)) {
               p.notes.put("he", Ruddock.toll(p.hunter, p.spot("town.toll").at()));
            }
            return false;
         }
         Mob first = p.actor("toll_man1"), second = p.actor("toll_man2");
         Vec3 to = he.position();
         if (p.age % 10 == 0 && !p.notes.containsKey("took")) {
            // his men keep behind him, one with the handcart
            Vec3 back = to.subtract(p.hunter.position()).multiply(1.0, 0.0, 1.0).normalize(), side = new Vec3(-back.z, 0.0, back.x);
            follow(first, to.add(back.scale(3.0)).add(side.scale(1.6)), p.hunter);
            follow(second, to.add(back.scale(4.0)).subtract(side.scale(1.2)), p.hunter);
         }
         cart(p, second);
         if (!p.talking() && p.age > 700 && he.act() == 0 && he.distanceTo(p.hunter) > 4.0) {
            Vec3 near = Company.spot(p.hunter); // no way to the hunter: he is there all the same
            he.teleportTo(near.x, near.y, near.z);
            p.age = 400;
         }
         if (p.hunter.getHealth() <= 1.0F && he.act() != 0 && !p.notes.containsKey("took") && (int)p.notes.merge("lies", 1, (a, b) -> (int)a + 1) > 70) {
            p.notes.put("took", 1);
            ((Wagon)p.notes.get("hand")).load(6);
            p.sound(SoundEvents.WOOL_PLACE, "@toll_man2", 1.0F, 0.6F);
            p.leave("toll_man1", "town.toll", 1.0);
         }
         return false;
      });
      s.add();
   }

   private static void follow(Mob one, Vec3 to, Entity eyes) {
      if (Stage.flat(one.position(), to) > 1.6) {
         Cast.walk(one, new Spots.Spot(low((ServerLevel)one.level(), to), one.getYRot()), 0.95);
      } else if (Cast.there(one)) {
         Cast.face(one, eyes);
      }
   }

   /** The handcart before the man who pushes it. */
   private static void cart(Play p, Mob by) {
      if (p.notes.get("hand") instanceof Wagon hand && !hand.isRemoved()) {
         float yaw = by.yBodyRot;
         Vec3 at = by.position().add(Vec3.directionFromRotation(0.0F, yaw).scale(1.35));
         hand.moveTo(at.x, by.getY(), at.z, yaw, 0.0F);
      }
   }

   // ---------------------------------------------------------------- 5. a roof

   private static void roof() {
      Scene s = Scene.of("roof").needs("town.posthouse.bed", "town.square");
      s.act(p -> {
         p.bring("tess", new Spots.Spot(Company.spot(p.hunter), 0.0F));
         Cast.walk(p.actor("tess"), new Spots.Spot(p.hunter.position(), 0.0F), 1.1);
      });
      s.pause(95);
      s.look("tess", "hunter").talk("tess", "scene_toll");
      s.act(p -> {
         p.give(new ItemStack(Items.BREAD, 4));
         p.hunter.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, false, false, false));
      });
      s.mark("build");
      s.act(p -> Others.town(p, false));
      s.stand(p -> {
         boolean bed = House.look(p.level(), p.spot("town.posthouse.bed").at(), p.spot("town.posthouse.door").at()).bed();
         if (bed && p.story().get("side.bed").isEmpty()) {
            p.list("A door", "A roof over the bed", "A light", "A fire");
         } else {
            p.list("A door", "A roof over the bed", "A light", "A fire", "A bed");
         }
         p.way("town.posthouse.door");
      });
      s.free("tess");
      s.until("near the house", p -> p.at("town.posthouse.door", 14.0) || p.at("town.posthouse.bed", 14.0));
      s.act(p -> {
         if (p.story().get("side.tools").isEmpty()) {
            p.story().set("side.tools", "yes");
            p.give(new ItemStack(Items.STONE_AXE));
            p.give(new ItemStack(Items.STONE_PICKAXE));
            if (p.hud.lines().size() > 4) { // no bed has been left there: she has brought one
               p.story().set("side.bed", "yes");
               p.give(new ItemStack(Items.RED_BED));
            }
            p.say("tess", "scene_roof", p.hud.lines().size() > 4 ? "tools.bed" : "tools");
         }
      });
      s.pause(110).act(p -> p.say("tess", "scene_roof", "need"));
      s.until("the house", p -> {
         if (p.age % 20 != 0) {
            return false;
         }
         House house = House.look(p.level(), p.spot("town.posthouse.bed").at(), p.spot("town.posthouse.door").at());
         boolean near = p.at("town.posthouse.bed", 20.0);
         String[] what = {"door", "roof", "light", "fire", "bed"};
         boolean[] is = {house.door(), house.roof(), house.light(), house.fire(), house.bed()};
         for (int i = 0; i < p.hud.lines().size(); i++) {
            if (p.tick(i, is[i]) && near && p.age > 0) {
               p.say("tess", "scene_roof", what[i]);
               p.level().playSound(null, p.hunter.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.4F, 1.0F + 0.15F * Integer.bitCount(p.hud.ticked()));
            }
         }
         if (house.ready() && !house.bed() && p.age % 400 == 0) {
            p.say("tess", "scene_roof", "nobed");
         }
         return house.ready() && house.bed();
      });
      s.list().way();
      s.pause(80).say("tess", "scene_roof", "done");
      s.mark("board");
      s.list().aim("Look behind the loose board by the bed").way("town.posthouse.board");
      s.act(p -> {
         p.say("tess", "scene_roof", "draught");
         Spots.Spot at = p.spot("town.posthouse.board");
         p.notes.put("thing.board", p.prop(Thing.of(p.level(), "board", new ItemStack(Items.SPRUCE_TRAPDOOR), "A loose board", Thing.HIDDEN), low(p.level(), at.at()), at.yaw()));
      });
      s.until("use board", p -> {
         if (p.age % 50 == 25) {
            p.sound(SoundEvents.WOOD_STEP, "town.posthouse.board", 0.5F, 0.6F);
         }
         return p.used("board");
      });
      s.act(p -> {
         takeAway(p, "board");
         p.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, "town.posthouse.board", 1.0F, 0.7F);
         Spots.Spot at = p.spot("town.posthouse.board");
         p.notes.put("thing.bag", p.prop(Thing.of(p.level(), "bag", new ItemStack(Items.BUNDLE), "", Thing.LEANS), low(p.level(), at.at().add(Vec3.directionFromRotation(0.0F, at.yaw()).scale(0.2))), at.yaw()));
      });
      s.way();
      s.act(p -> {
         Mob tess = p.actor("tess");
         if (tess.distanceTo(p.hunter) > 6.0) {
            Company.fetch(p.hunter, (com.huntercampaign.Tess)tess);
         }
         Cast.walk(tess, new Spots.Spot(p.hunter.position(), 0.0F), 1.0);
      });
      s.pause(40).look("tess", "hunter").talk("tess", "scene_roof");
      s.act(p -> takeAway(p, "bag"));
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 6. what the post feels

   private static void post() {
      Scene s = Scene.of("post").needs("town.bellpost", "town.square");
      s.way("town.bellpost");
      s.until("at the post", p -> {
         if (p.at("town.bellpost", 7.0)) {
            return true;
         }
         return false;
      });
      s.way();
      s.act(p -> {
         Others.meets(p, "osbert", "town.bellpost", "PALM");
         p.actor("tess");
         if (Sky.hour(p.level()) < 17500L) {
            p.say("tess", "scene_post", "early");
         }
      });
      // the evening goes by while one sits there
      s.sky(18100L, 260, 17500L, 21500L);
      s.run("midnight", 400, p -> {
      }, p -> !Sky.moving(), p -> {
      });
      s.mark("midnight");
      s.act(p -> {
         Others.meets(p, "osbert", "town.bellpost", "PALM");
         Cast.face(p.actor("osbert"), p.hunter);
         behind(p, 7.0);
      });
      s.sky(18100L, 40, 17500L, 22500L);
      s.pause(30).talk("osbert", "scene_post", "post.hand");
      s.pause(24);
      s.act(p -> {
         p.bell(0.3F);
         Spots.Spot post = p.spot("town.bellpost");
         p.level().sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, Blocks.SPRUCE_LOG.defaultBlockState()), post.at().x, post.at().y + 1.3, post.at().z, 24, 0.5, 0.6, 0.5, 0.01);
         net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p.hunter, new Net.SystemMessage(Net.SystemMessage.SHAKE, 3, 0));
         Cast.hold(p.actor("osbert"), "LISTEN");
      });
      s.pause(80).talk("osbert", "scene_post2", "bell.like");
      s.when("bell.like=low", w -> w.say("osbert", "scene_post", "soft"));
      s.when("bell.like=sad", w -> w.say("osbert", "scene_post", "sad"));
      s.when("bell.like=calling", w -> w.pause(45).say("osbert", "scene_post", "calling"));
      s.act(p -> Cast.hold(p.actor("osbert"), "HEAD_DOWN"));
      s.pause(20);
      s.act(p -> Cast.walk(p.actor("tess"), new Spots.Spot(beside(p, 2.4), p.hunter.getYRot()), 0.7));
      s.say("tess", "scene_post", "tess").look("tess", "hunter").pause(20);
      s.talk("tess", "scene_post3", "ivo.said");
      s.pause(20).say("tess", "scene_post", "two").pause(20);
      s.act(p -> {
         p.say("tess", "scene_post", "letters");
         Sides.letters(p.hunter);
      });
      s.pause(110).done();
      s.add();
   }

   /** Tess in the dark behind her hunter. */
   private static void behind(Play p, double far) {
      Vec3 at = low(p.level(), p.hunter.position().subtract(Vec3.directionFromRotation(0.0F, p.hunter.getYRot()).scale(far)));
      Cast.place(p.actor("tess"), new Spots.Spot(at, p.hunter.getYRot()));
      Cast.face(p.actor("tess"), p.hunter);
   }

   private static Vec3 beside(Play p, double far) {
      return low(p.level(), p.hunter.position().add(Vec3.directionFromRotation(0.0F, p.hunter.getYRot() + 75.0F).scale(far)));
   }

   // ---------------------------------------------------------------- 7. the man with the cold

   private static final String[] WAYS = {"pit.gate", "pit.drain", "pit.crane"};

   private static void way() {
      Scene s = Scene.of("way").needs("road.pitbend", "town.square");
      s.free("tess");
      s.sky(1000L, 300, 23400L, 11000L);
      s.act(p -> Others.town(p, false));
      s.way("road.pitbend");
      s.until("near the bend", p -> inside(p) || p.at("road.pitbend", 40.0));
      s.act(Others::cold);
      s.until("past him", p -> !p.story().get("foes.cold").isEmpty() || inside(p));
      s.pause(60);
      s.when("foes.cold=friend", w -> w.say("tess", "scene_pit", "way.friend").way("pit.drain"));
      s.when("foes.cold=sneaked", w -> w.say("tess", "scene_pit", "way.keys").way(WAYS));
      s.when("foes.cold=beaten", w -> w.say("tess", "scene_pit", "way.any").way(WAYS));
      s.when("!foes.cold", w -> w.way(WAYS));
      s.until("in", Chapter1::inside);
      s.act(p -> p.story().set("pit.way", p.at("pit.drain", 9.0) ? "drain" : p.at("pit.crane", 9.0) ? "crane" : "front"));
      s.done();
      s.add();
   }

   private static boolean inside(Play p) {
      for (String way : WAYS) {
         if (p.has(way) && p.at(way, 8.0)) {
            return true;
         }
      }
      return false;
   }

   // ---------------------------------------------------------------- 8. the Toll Pit

   private static void pit() {
      Scene s = Scene.of("pit").needs("pit.shed", "pit.gate");
      s.act(Others::pit);
      s.act(p -> p.say("tess", "scene_pit", "rim"));
      s.mark("inside");
      s.list("Free the ten in the sorting shed", "Free Marrit", "Beat the Weigher", "Read the ledger in the counting house");
      s.act(Others::pitAgain);
      s.act(p -> {
         if (p.story().get("pit.marrit").isEmpty()) {
            Mob marrit = p.bring("marrit", "pit.cage");
            Cast.hold(marrit, "HAMMER");
         } else if (!p.story().get("pit.mended").equals("yes")) {
            p.bring("marrit", before(p)); // the game was left while she was at it
         }
         if (p.story().get("pit.ledger").isEmpty()) {
            Spots.Spot at = p.spot("pit.ledger");
            p.notes.put("thing.ledger", p.prop(Thing.of(p.level(), "ledger", new ItemStack(Items.WRITTEN_BOOK), "The ledger", Thing.FLAT), at.at(), at.yaw()));
         }
      });
      // four things in whatever order the hunter comes to them
      s.until("the Pit", Chapter1::inThePit);
      s.list().way();
      s.pause(40).act(p -> p.say("tess", "scene_pit", "bottom"));
      s.done();
      s.add();
   }

   private static boolean inThePit(Play p) {
      Story story = p.story();
      boolean shed = List.of("going", "gone").contains(story.get("foes.shed")), smith = story.get("pit.marrit").equals("free"), weigher = story.get("foes.weigher").equals("beaten"), ledger = story.get("pit.ledger").equals("read");
      Others.going(p);
      boolean[] is = {shed, smith, weigher, ledger};
      for (int i = 0; i < 4; i++) {
         p.tick(i, is[i]);
      }
      if (p.age % 20 == 0) {
         // the mark stands over the first thing not yet done; the Weigher stands before the counting house
         p.way(!shed ? "pit.shed" : !smith ? "pit.cage" : !weigher ? "pit.weigher" : "pit.ledger");
      }
      if (!smith) {
         marrit(p);
      } else if (!story.get("pit.mended").equals("yes")) {
         mending(p);
      }
      if (weigher && !p.notes.containsKey("others")) {
         p.notes.put("others", 1);
         p.say("marrit", "scene_pit", "others");
      }
      if (!ledger && p.used("ledger") && !p.talking()) {
         if (weigher) {
            p.open("", "scene_ledger");
         } else {
            p.say("marrit", "scene_pit", "weigher");
         }
      }
      if (ledger) {
         takeAway(p, "ledger");
      }
      return shed && smith && weigher && ledger && story.get("pit.mended").equals("yes") && !p.talking();
   }

   /** Saws at her cage until the hunter comes; then the last bar goes. */
   private static void marrit(Play p) {
      Mob marrit = p.actor("marrit");
      double far = p.hunter.distanceTo(marrit);
      if (!p.notes.containsKey("sawn")) {
         if (far < 24.0 && p.age % 14 == 0) {
            p.sound(SoundEvents.GRINDSTONE_USE, "pit.cage", 0.35F, 1.6F);
         }
         if (far < 5.0) {
            p.notes.put("sawn", p.age);
            p.say("marrit", "scene_pit", "saw");
         }
         return;
      }
      int since = p.age - (int)p.notes.get("sawn");
      if (since == 45) {
         p.sound(SoundEvents.CHAIN_BREAK, "pit.cage", 1.2F, 0.7F);
         Others.opens(p);
         Cast.walk(marrit, before(p), 1.0);
      }
      if (p.talking()) {
         p.notes.put("talked", p.age);
      }
      // by herself; a talk that a fight, a fall or the hunter has cut off begins again when they are near her and some seconds have gone by, or when she is used
      if (since > 60 && !p.talking() && (p.used("marrit") || far < 6.0 && p.age - (int)p.notes.getOrDefault("talked", -1000) > 140)) {
         p.open("marrit", "scene_pit");
      }
   }

   /** She has the weapon: a few strokes, and it is done. Also after the game was left in between. */
   private static void mending(Play p) {
      int since = (int)p.notes.merge("mends", 1, (a, b) -> (int)a + 1);
      if (since == 1) {
         if (p.story().get("pit.mended").isEmpty()) {
            p.story().set("pit.mended", "begun");
            com.huntercampaign.foes.Foes.freed(p.hunter, 1);
         }
         Cast.hold(p.actor("marrit"), "HAMMER");
         p.sound(SoundEvents.SMITHING_TABLE_USE, "@marrit", 1.0F, 1.0F);
      } else if (since == 50) {
         p.story().set("pit.mended", "yes");
         mend(p);
      }
   }

   /** The first real step up, just before it is needed: her edge on whatever the hunter has in hand. */
   private static void mend(Play p) {
      ItemStack held = weapon(p.hunter);
      if (!held.isEmpty()) {
         held.setDamageValue(0);
         var all = p.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
         boolean bow = held.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem;
         var edge = all.getHolderOrThrow(bow ? net.minecraft.world.item.enchantment.Enchantments.POWER : net.minecraft.world.item.enchantment.Enchantments.SHARPNESS);
         held.enchant(edge, Math.max(3, held.getEnchantmentLevel(edge)));
         held.set(DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(List.of(Component.literal("Mended by Marrit Cobb, in a hurry."))));
      }
      p.sound(SoundEvents.ANVIL_USE, "@marrit", 0.8F, 1.1F);
      p.say("marrit", "scene_pit", "mend");
      Cast.hold(p.actor("marrit"), "STAND");
   }

   /** Outside her cage, a step beside its door so that she does not stand in it. */
   private static Spots.Spot before(Play p) {
      Spots.Spot door = p.spot("pit.cage.door");
      if (door == null || !p.has("pit.cage.door")) {
         return p.spot("pit.cage");
      }
      for (int[] by : new int[][]{{0, 2}, {0, -2}, {-1, 2}, {-1, -2}, {0, 1}, {0, -1}}) {
         Vec3 at = door.at().add(by[0], 0.0, by[1]);
         BlockPos foot = BlockPos.containing(at);
         if (p.level().getBlockState(foot.below()).isFaceSturdy(p.level(), foot.below(), net.minecraft.core.Direction.UP) && p.level().getBlockState(foot).getCollisionShape(p.level(), foot).isEmpty() && p.level().getBlockState(foot.above()).getCollisionShape(p.level(), foot.above()).isEmpty()) {
            return new Spots.Spot(at, door.yaw());
         }
      }
      return door;
   }

   private static ItemStack weapon(ServerPlayer hunter) {
      ItemStack held = hunter.getMainHandItem();
      if (held.isDamageableItem() || held.is(Items.BLAZE_ROD)) {
         return held;
      }
      for (ItemStack one : hunter.getInventory().items) {
         if (one.isDamageableItem() && one.has(DataComponents.ATTRIBUTE_MODIFIERS)) {
            return one;
         }
      }
      return ItemStack.EMPTY;
   }

   // ---------------------------------------------------------------- 9. Ruddock

   private static Ruddock he(Play p) {
      Vec3 at = p.spot("pit.ruddock").at();
      return p.level().getEntitiesOfClass(Ruddock.class, new net.minecraft.world.phys.AABB(at, at).inflate(90.0)).stream().filter(Entity::isAlive).findFirst().orElse(null);
   }

   private static void ruddock() {
      Scene s = Scene.of("ruddock").needs("pit.ruddock", "pit.wake");
      s.free("tess");
      s.way("pit.ruddock");
      s.until("down there", p -> {
         if (p.age % 20 != 0 || !p.at("pit.ruddock", 70.0)) {
            return false;
         }
         if (he(p) == null) {
            Ruddock one = Ruddock.pit(p.hunter, p.spot("pit.ruddock").at());
            // a fall wakes at the crane, not wherever the hunter stood when he was set there
            Vec3 wake = p.spot("pit.wake").at();
            CompoundTag tag = new CompoundTag();
            one.addAdditionalSaveData(tag);
            tag.putDouble("BackX", wake.x);
            tag.putDouble("BackY", wake.y);
            tag.putDouble("BackZ", wake.z);
            one.readAdditionalSaveData(tag);
         } else if (he(p).fights()) {
            p.way();
         } else {
            p.way("pit.ruddock");
         }
         return false; // he ends the step himself
      });
      s.add();
   }

   // ---------------------------------------------------------------- 10. the scales

   private static Vec3 rim(Play p, double ahead, double side) {
      Spots.Spot at = p.spot("pit.rim");
      return low(p.level(), at.at().add(Vec3.directionFromRotation(0.0F, at.yaw()).scale(ahead)).add(Vec3.directionFromRotation(0.0F, at.yaw() + 90.0F).scale(side)));
   }

   /** Ruddock on his knees, wherever the scene needs him. */
   private static void kneels(Play p, Vec3 at, Vec3 towards) {
      Ruddock he = he(p);
      if (he == null) {
         he = Ruddock.pit(p.hunter, at);
         CompoundTag tag = new CompoundTag();
         he.addAdditionalSaveData(tag);
         tag.putInt("Mode", 3);
         he.readAdditionalSaveData(tag);
      }
      he.teleportTo(at.x, at.y, at.z);
      float yaw = (float)Math.toDegrees(Math.atan2(towards.z - at.z, towards.x - at.x)) - 90.0F;
      he.setYRot(yaw);
      he.setYBodyRot(yaw);
      he.setYHeadRot(yaw);
      p.cast.put("ruddock", he);
   }

   private static final List<String> CROWD = List.of("folk13", "folk14", "folk15", "folk16", "folk17", "folk18", "folk19", "folk20", "folk21", "folk22");

   private static void scales() {
      Scene s = Scene.of("scales").needs("pit.rim", "pit.rim");
      // his own talk, down on the slate, opens by itself; its last node has no answer
      s.run("his words", 900, p -> {
      }, p -> {
         return p.age > 70 && !p.talking();
      }, p -> {
      });
      s.say("marrit", "scene_scales", "up");
      s.aim("Go up to the rim, where everybody is");
      s.way("pit.rim");
      s.sky(12300L, 500, 11800L, 13200L);
      s.until("the rim", p -> p.at("pit.rim", 60.0) && p.age > 40 && (he(p) == null || he(p).distanceTo(p.hunter) > 12.0 || p.at("pit.rim", 14.0)));
      s.mark("rim");
      s.stand(p -> {
         p.aim("Go up to the rim, where everybody is");
         p.way("pit.rim");
      });
      s.act(p -> {
         kneels(p, rim(p, 5.0, 0.0), p.spot("pit.rim").at());
         p.bring("marrit", new Spots.Spot(rim(p, 4.6, -2.6), 0.0F));
         p.bring("ansel", new Spots.Spot(rim(p, 4.6, 2.6), 0.0F));
         int i = 0;
         for (String one : CROWD) {
            double turn = Math.toRadians(-62.0 + i * 13.8);
            p.bring(one, new Spots.Spot(rim(p, 1.0 + Math.cos(turn) * (7.0 + i % 2), Math.sin(turn) * (7.0 + i % 2)), 0.0F));
            i++;
         }
         for (String one : p.cast.keySet()) {
            if (!one.equals("tess")) {
               Cast.face(p.actor(one), p.spot("pit.rim").at().add(0.0, 1.6, 0.0));
            }
         }
      });
      s.sky(12300L, 300, 11800L, 13200L);
      s.until("there", p -> p.at("pit.rim", 4.5));
      s.stand(p -> {
         p.aim("");
         p.way();
      });
      s.act(p -> {
         Cast.walk(p.actor("tess"), new Spots.Spot(rim(p, 3.2, 4.2), 0.0F), 1.1);
         for (String one : p.cast.keySet()) {
            if (!one.equals("tess") && !one.equals("ruddock")) {
               Cast.face(p.actor(one), p.hunter);
            }
         }
      });
      s.pause(50);
      s.until("talk scene_scales", p -> p.open("marrit", "scene_scales"), p -> {
         speaker(p, Talk.node(p.hunter));
         return Stage.talk(p, "marrit", "scene_scales", "ruddock.end");
      });
      s.mark("after");
      s.stand(p -> {
         p.aim("");
         p.way();
      });
      s.act(p -> {
         if (!p.in("ruddock")) { // came back in the middle of it
            kneels(p, rim(p, 5.0, 0.0), p.spot("pit.rim").at());
            p.bring("marrit", new Spots.Spot(rim(p, 4.6, -2.6), 0.0F));
            p.bring("ansel", new Spots.Spot(rim(p, 4.6, 2.6), 0.0F));
         }
      });
      s.when("ruddock.end=work", w -> {
         w.say("marrit", "scene_scales", "work.marrit").say("ruddock", "scene_scales", "work.ruddock").look("ansel", "ruddock").say("ansel", "scene_scales", "work.ansel");
         w.leave("ansel", "pit.road", 1.0);
      });
      s.when("ruddock.end=town", w -> {
         w.say("ansel", "scene_scales", "town.ansel").say("ruddock", "scene_scales", "town.ruddock").say("tess", "scene_scales", "town.tess");
      });
      s.when("ruddock.end=walk", w -> {
         w.say("ruddock", "scene_scales", "walk.ruddock").act(Chapter1::map).say("ruddock", "scene_scales", "walk.ruddock2").say("marrit", "scene_scales", "walk.marrit");
         w.act(p -> walks(p, p.spot("pit.road").at()));
         w.pause(90).say("tess", "scene_scales", "walk.tess");
      });
      s.act(Chapter1::settled);
      s.say("tess", "scene_scales", "later");
      s.done();
      s.add();
   }

   /** Whoever speaks now is looked at, and takes a step forward. */
   private static void speaker(Play p, String node) {
      String who = node.equals("you") ? "ruddock" : node;
      if (!p.cast.containsKey(who) || who.equals(p.notes.get("speaks"))) {
         return;
      }
      p.notes.put("speaks", who);
      for (String one : List.copyOf(p.cast.keySet())) {
         if (!one.equals(who) && !one.equals("ruddock")) {
            Cast.face(p.actor(one), node.equals("you") ? p.hunter : p.actor(who));
         }
      }
      if (!who.equals("ruddock")) {
         Cast.face(p.actor(who), p.hunter);
      }
   }

   /** Up from his knees, and off over the land. */
   private static void walks(Play p, Vec3 to) {
      Mob he = p.cast.remove("ruddock");
      if (he != null) {
         CompoundTag tag = new CompoundTag();
         he.addAdditionalSaveData(tag);
         tag.putInt("Mode", -1);
         he.readAdditionalSaveData(tag);
         Stage.leaves(he, new Spots.Spot(to, 0.0F), 0.8);
      }
   }

   /** His map: the next village on it, marked. */
   private static void map(Play p) {
      ItemStack map = net.minecraft.world.item.MapItem.create(p.level(), -25048, 1314, (byte)3, true, true);
      net.minecraft.world.level.saveddata.maps.MapItemSavedData.addTargetDecoration(map, new BlockPos(-25048, 70, 1314), "emptyfold", net.minecraft.world.level.saveddata.maps.MapDecorationTypes.RED_X);
      map.set(DataComponents.ITEM_NAME, Component.literal("Ruddock's road"));
      p.give(map);
   }

   /** What the choice has done to the town, for good. */
   private static void settled(Play p) {
      Others.town(p, true);
   }

   // ---------------------------------------------------------------- 11. twelve chimneys

   private static void home() {
      Scene s = Scene.of("home").needs("town.square", "road.hill");
      s.act(p -> {
         p.story().set("town.chimneys", "12");
         p.say("tess", "scene_home", "road");
         Others.grown(p.level(), true);
         Others.after(p);
         Others.town(p, true);
      });
      s.free("tess");
      s.way("road.hill").sky(14200L, 700, 13600L, 17300L);
      s.until("the hill", p -> p.at("road.hill", 12.0) || p.at("town.square", 20.0));
      s.way().pause(120); // nobody says it
      s.mark("table");
      s.way("town.table.1");
      s.act(p -> {
         Others.town(p, true);
      });
      s.sky(14200L, 100, 13600L, 17300L);
      s.until("near the table", p -> p.at("town.table.1", 34.0) && p.age > 20);
      s.act(Others::table);
      s.until("the table", p -> {
         Tune.play(p);
         return p.at("town.table.1", 7.5);
      });
      s.way();
      tune(s, "tess", "table").tuned(s, 30);
      tune(s, "tess", "bread").tuned(s, 50);
      tune(s, "osbert", "osbert").tuned(s, 30);
      s.act(p -> Cast.face(p.actor("tess"), p.hunter));
      s.talk("tess", "scene_home", "home.said");
      tune(s, "tess", "trial").tuned(s, 20);
      s.sky(18100L, 160, 17900L, 19000L);
      s.run("midnight", 260, p -> {
      }, p -> !Sky.moving() && p.age > 40, p -> {
      });
      s.act(p -> {
         p.bell(0.34F);
         p.hunter.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(null, SoundSource.RECORDS));
         Others.greer(p);
         glow(p, p.actor("greer").position(), 11);
      });
      s.pause(70);
      s.act(p -> p.way("@greer"));
      // she is there until she has been seen, or long enough
      s.run("the woman in grey", 400, p -> {
      }, p -> {
         Mob greer = p.actor("greer");
         boolean sees = p.hunter.getLookAngle().dot(greer.getEyePosition().subtract(p.hunter.getEyePosition()).normalize()) > 0.94;
         return sees && (int)p.notes.merge("seen", 1, (a, b) -> (int)a + 1) > 30;
      }, p -> {
      });
      s.way();
      s.act(p -> Cast.hold(p.actor("greer"), "HAT")).pause(56);
      s.act(p -> {
         Scenes.dark(p.hunter, 2, 5, 4); // the lamp flickers
         p.sound(SoundEvents.FIRE_EXTINGUISH, "town.streetend", 0.5F, 0.7F);
      });
      s.pause(4).act(Others::greerGone).pause(60);
      s.card("THREESCORE", "END OF CHAPTER ONE").pause(90);
      s.done();
      s.add();
   }

   private record Tuned() {
      Tuned tuned(Scene s, int ticks) {
         s.run("music", 0, p -> {
         }, p -> {
            Tune.play(p);
            return p.age >= ticks;
         }, p -> {
         });
         return this;
      }
   }

   private static Tuned tune(Scene s, String who, String says) {
      s.run("say " + says, 300, p -> p.say(who, "scene_home", says), p -> {
         Tune.play(p);
         return p.age >= p.reading;
      }, p -> {
      });
      return new Tuned();
   }
}
