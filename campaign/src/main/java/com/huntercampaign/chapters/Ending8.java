package com.huntercampaign.chapters;

import com.huntercampaign.Company;
import com.huntercampaign.Story;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.phys.Vec3;

/** The Bell: docs/campaign/CHAPTER-8.md. The texts stand in talk/c8_*.json. No word of it is said inside a floor. */
final class Ending8 {
   private Ending8() {
   }

   static void init() {
      for (int floor : EndingWatch.ROAD) {
         floor(floor);
      }
      up();
      home();
      ring();
      later();
   }

   static String step(int floor) {
      return floor == 1 ? "c8_down" : "c8_" + floor;
   }

   // ---------------------------------------------------------------- the floors

   private static String with(Play p) {
      String who = p.story().get("c7.with");
      return who.isEmpty() ? "tess" : who;
   }

   /** Whoever was chosen waits by the lift; Tess does so there or, if it is somebody else, in the hall above. */
   private static void waits(Play p) {
      if (p.notes.containsKey("waits") || !p.at("lift.hall", 40.0)) {
         return;
      }
      p.notes.put("waits", 1);
      String who = with(p);
      if (who.equals("tess")) {
         tess(p, EndingSpots.by(p.level(), p.spot("lift.wait"), 0.0, 0.0, 0.0F));
      } else {
         tess(p, EndingSpots.by(p.level(), p.spot("keep.stone"), 3.0, 2.0, 180.0F));
         EndingFolk.bring(p, who, "lift.wait", 0.0, 0.0, 0.0F, Stance.STAND);
      }
      EndingProps.camp(p, p.spot("lift.wait"), -0.2, 1.5, EndingLift.stage(p.hunter));
      EndingLift.thing(p, who, 0.15, 1.25);
   }

   private static void tess(Play p, Spots.Spot at) {
      p.bring("tess", at);
      Company.waits(p.hunter, Company.join(p.hunter), true);
   }

   private static void floor(int floor) {
      Scene s = Ending6.scene(step(floor), "lift.hall");
      int next = EndingWatch.ROAD.stream().filter(one -> one > floor).findFirst().orElse(0);
      if (floor == 1) {
         s.act(p -> {
            if (!EndingWatch.won(p.hunter, "floor.1")) {
               p.say("tess", "c8_all", "down");
            }
         });
      }
      s.way("lift.hall");
      if (floor == 20) {
         s.until("before the last door", p -> {
            waits(p);
            return EndingWatch.won(p.hunter, "floor.20") || p.at("lift.hall", 20.0);
         });
         s.run("talk c8_last", 0, p -> {
            if (!EndingWatch.won(p.hunter, "floor.20")) {
               p.open(EndingFolk.of(with(p)), "c8_last_" + with(p));
            }
         }, p -> !p.talking(), Play::hush);
         s.mark("the last door");
      }
      s.until("floor " + floor, p -> {
         waits(p);
         EndingLift.between(p, with(p), floor);
         return EndingWatch.won(p.hunter, "floor." + floor);
      });
      s.way();
      if (floor < 20) {
         s.aim("Floor " + floor + " is won. Come up for a rest, or go on");
      }
      if (floor < 20) {
         // one who goes on and on hears nothing late
         s.run("up again", 1200, Play::hush, p -> EndingWatch.won(p.hunter, "floor." + next) || p.at("lift.hall", 30.0), p -> {
         });
         s.run("what they say", 160, p -> {
            waits(p);
            if (here(p, next)) {
               p.say(EndingFolk.of(with(p)), EndingLift.TALK, EndingLift.line(p.story(), with(p), floor));
            }
         }, p -> p.age > 20 && !here(p, next), p -> {
            if (here(p, next) && with(p).equals("marrit")) {
               Ending7.mend(p.hunter);
            }
         });
         if (floor == 10 || floor == 18) {
            s.run("talk rest", 0, p -> {
               if (here(p, next)) {
                  p.open(EndingFolk.of(with(p)), (floor == 10 ? "c8_ten_" : "c8_window_") + with(p));
               }
            }, p -> !p.talking(), Play::hush);
         }
      }
      s.done().add();
   }

   private static boolean here(Play p, int next) {
      return !EndingWatch.won(p.hunter, "floor." + next) && p.at("lift.hall", 30.0);
   }

   // ---------------------------------------------------------------- up, and home

   private static void up() {
      Scene s = Ending6.scene("c8_up", "keep.front");
      s.act(p -> Company.waits(p.hunter, Company.join(p.hunter), false));
      s.way("keep.front");
      s.until("in the daylight", p -> p.at("keep.front", 44.0) || EndingScenes.home(p.hunter));
      s.sky(23600L, 400, 22900L, 1500L);
      s.mark("outside");
      s.stand(p -> {
         if (!EndingScenes.home(p.hunter)) {
            EndingProps.tread(p, "keep.front", 11);
            Ending7.crowd(p, "keep.front", false);
            p.bring("tess", EndingSpots.by(p.level(), p.spot("keep.front"), 2.0, 0.0, 180.0F));
            Entity cart = EndingBridge.cart(p.level());
            if (cart != null) {
               Spots.Spot at = EndingSpots.by(p.level(), p.spot("keep.front"), -6.0, 5.0, 0.0F);
               p.prop(cart, at.at(), at.yaw() + 180.0F);
            }
         }
      });
      s.until("among them", p -> p.at("keep.front", 9.0) || EndingScenes.home(p.hunter));
      s.way().pause(50);
      s.when("!c8.stopped", w -> EndingFolk.talk(w, "tess", "c8_up", "c8.stopped"));
      s.aim("Climb on the cart when you are ready");
      s.until("use cart", p -> p.used("cart") || EndingScenes.home(p.hunter));
      s.done().add();
   }

   private static void home() {
      Scene s = Ending6.scene("c8_home", "road.hill");
      s.act(p -> {
         if (!EndingScenes.home(p.hunter)) {
            EndingBridge.dark(p, 12, 110, 60);
            p.bare(true);
         }
      });
      s.run("the wheels", 90, p -> {
      }, p -> EndingScenes.home(p.hunter), p -> {
         if (!EndingScenes.home(p.hunter)) {
            put(p.hunter, p.spot("road.hill"));
         }
      });
      s.mark("the hill");
      s.sky(12300L, 10, 11900L, 13300L).rain(false);
      s.stand(p -> {
         EndingFolk.home(p);
         p.bare(false);
      });
      s.act(p -> {
         Spots.Spot hill = p.spot("road.hill");
         p.bring("tess", EndingSpots.by(p.level(), hill, 3.0, 2.8, 0.0F));
         hands(p);
      });
      s.pause(50).say("tess", "c8_all", "snore").pause(20).say("tess", "c8_all", "missed");
      EndingFolk.talk(s, "tess", "c8_smoke", "c8.smoke");
      s.free("tess");
      s.way("town.square");
      s.until("down the street", p -> p.at("town.square", 30.0));
      s.way().done().add();
   }

   /** Set down somewhere else in the land. */
   private static void put(ServerPlayer hunter, Spots.Spot at) {
      hunter.stopRiding();
      hunter.setDeltaMovement(Vec3.ZERO);
      hunter.fallDistance = 0.0F;
      hunter.serverLevel().getChunk(BlockPos.containing(at.at()));
      hunter.connection.teleport(at.at().x, at.at().y, at.at().z, at.yaw(), 0.0F);
      hunter.setPos(at.at());
   }

   // ---------------------------------------------------------------- the bell

   private static final String BELL = "ending.bell";

   private static void ring() {
      Scene s = Ending6.scene("c8_ring", "town.bellpost");
      s.sky(12900L, 200, 12700L, 13600L);
      s.stand(p -> {
         EndingFolk.home(p);
         if (!p.notes.containsKey("evening")) {
            p.notes.put("evening", 1);
            EndingBridge.table(p.level());
         }
         hang(p);
         EndingFolk.bring(p, "osbert", "town.bellpost", 1.0, 1.7, Stance.PALM);
         EndingFolk.bring(p, "marrit", "town.bellpost", 1.0, -3.0, Stance.ARMS_FOLDED);
         hands(p);
      });
      s.way("town.bellpost");
      EndingFolk.talk(s, "osbert", "c8_osbert", "c8.osbert");
      s.when("e.cistern=yes", w -> EndingFolk.talk(w, "osbert", "c8_strokes", "c8.strokes"));
      s.aim("Ring the bell");
      s.way("town.bellpost");
      s.until("the bell", p -> {
         Object rung = p.notes.get("rung");
         return rung != null || p.story().get("c8.rung").equals("yes");
      });
      s.aim("").way();
      s.act(p -> p.story().set("c8.rung", "yes"));
      s.pause(50).say("osbert", "c8_all", "felt").say("osbert", "c8_all", "felt2");
      s.mark("supper");
      s.act(Ending8::table);
      s.act(Ending8::cloth);
      s.act(Ending8::lights);
      s.act(Ending8::lamps);
      s.sky(13400L, 500, 12600L, 14500L);
      tuned(s, 160);
      s.aim("Sit down and eat");
      s.way("town.table.1");
      s.until("at the table", p -> {
         EndingBridge.tune(p);
         return p.at("town.table.1", 3.0);
      });
      s.act(p -> sit(p, p.hunter, "town.table.1", -0.35));
      s.act(Ending8::seated);
      s.aim("Eat, and hear how everybody is").way();
      for (String[] one : LINES) {
         if (one[2].equals(ASKS)) { // in the middle the hunter is asked something: nobody listens to a dozen people in a row
            s.when("e.trust=yes", w -> EndingFolk.talk(w, "greer", "c8_greer", "c8.greer"));
            s.when("e.trust=no", w -> EndingFolk.talk(w, "hesper", "c8_hesper", "c8.greer"));
         }
         if (one[2].equals("wat.mum")) {
            s.when(one[0], w -> w.act(Ending8::mother));
         }
         s.when(one[0], w -> tune(w, one[1], one[2]));
      }
      EndingFolk.talk(s, "tess", "c8_tess", "c8.after");
      tuned(s, 60);
      s.sky(14200L, 200, 13900L, 19000L);
      tuned(s, 100);
      s.act(p -> p.hunter.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(null, SoundSource.RECORDS)));
      s.sound(SoundEvents.WOODEN_DOOR_OPEN, "town.posthouse.door", 0.01F, 1.0F);
      s.pause(50).sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, "", 0.35F, 1.3F).pause(14).sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, "", 0.35F, 1.3F).pause(40);
      s.aim("There is a knock at your door");
      EndingFolk.talk(s, "tess", "c8_door", "c8.door");
      s.aim("");
      s.act(p -> EndingBridge.dark(p, 50, 30, 70)).pause(50);
      s.card("AND ONE", "THREESCORE").pause(110);
      s.done().add();
   }

   /** Before this line comes the talk with Greer, or about her. */
   private static final String ASKS = "cloth.colour";
   /** When, who, which line. In this order. */
   private static final String[][] LINES = {
      {"", "tess", "sit"},
      {"e.ruddock=work", "ruddock", "chair"},
      {"e.ruddock=work", "ansel", "chair.ansel"},
      {"e.ruddock=town", "osbert", "ruddock.town"},
      {"e.ruddock=town", "ansel", "head"},
      {"e.ruddock=walk", "ruddock", "soup"},
      {"e.wat=town", "wat", "wat.town"},
      {"e.wat=greer,e.trust=yes", "wat", "wat.greer"},
      {"e.wat=town", "wat", "wat.mum"},
      {"e.wat=greer,e.trust=yes", "wat", "wat.mum"},
      {"e.wat=town", "c5_sella", "sella"},
      {"e.wat=greer,e.trust=yes", "c5_sella", "sella"},
      {"e.ivo=home", "ivo", "ivo.home"},
      {"e.ivo=stays", "ivo", "ivo.stays"},
      {"e.ivo=asked", "ivo", "ivo.asked"},
      {"e.medicine=town", "folk2", "cloth.colour"},
      {"e.medicine=greer", "folk2", "cloth.pale"},
      {"c6.bill=invited", "cook", "bill"},
      {"e.work=used", "folk4", "nan.boy"},
      {"e.work=used", "plough", "plough"},
      {"e.work=used", "lace", "lace"},
      {"e.work=broken", "The sorter", "sorter"},
      {"e.work=broken", "The bellows boy", "bellows"},
      {"", "posy", "posy"}};

   private static void tune(Scene s, String who, String says) {
      s.run("say " + says, 110, p -> p.say(EndingFolk.of(who), "c8_table", says), p -> {
         EndingBridge.tune(p);
         return false;
      }, p -> {
      });
   }

   private static void tuned(Scene s, int ticks) {
      s.run("music", 0, p -> {
      }, p -> {
         EndingBridge.tune(p);
         return p.age >= ticks;
      }, p -> {
      });
   }

   /** What Madder has sent, over the boards: red, or pale with one red corner. Candles and plates stay where they are. */
   private static void cloth(Play p) {
      boolean colour = p.story().holds("e.medicine=town");
      for (int i = 1; i <= 14; i++) {
         if (!p.has("town.table." + i)) {
            continue;
         }
         Spots.Spot seat = p.spot("town.table." + i);
         BlockPos board = BlockPos.containing(seat.at().add(Vec3.directionFromRotation(0.0F, seat.yaw()).scale(1.0)).add(0.0, 0.1, 0.0));
         BlockState on = p.level().getBlockState(board.above());
         if (p.level().getBlockState(board).isFaceSturdy(p.level(), board, net.minecraft.core.Direction.UP) && (on.isAir() || on.is(net.minecraft.tags.BlockTags.WOOL_CARPETS))) {
            p.level().setBlock(board.above(), (colour || i == 7 ? Blocks.RED_CARPET : Blocks.WHITE_CARPET).defaultBlockState(), 3);
         }
      }
   }

   /** A chain from lamp to lamp above the boards, and lanterns on it: only where the town has put its two poles. */
   private static void lights(Play p) {
      if (!p.has("town.table.1") || !p.has("town.table.7")) {
         return;
      }
      BlockPos one = BlockPos.containing(p.spot("town.table.1").at()).offset(-1, 0, 1), two = BlockPos.containing(p.spot("town.table.7").at()).offset(1, 0, 1);
      int top = one.getY();
      while (top < one.getY() + 6 && !p.level().getBlockState(one.atY(top)).is(Blocks.LANTERN)) {
         top++;
      }
      if (!p.level().getBlockState(one.atY(top)).is(Blocks.LANTERN) || !p.level().getBlockState(two.atY(top)).is(Blocks.LANTERN)) {
         return;
      }
      for (int x = one.getX() + 1; x < two.getX(); x++) {
         BlockPos at = new BlockPos(x, top, one.getZ());
         p.level().setBlock(at, Blocks.CHAIN.defaultBlockState().setValue(net.minecraft.world.level.block.ChainBlock.AXIS, net.minecraft.core.Direction.Axis.X), 3);
         if ((x - one.getX()) % 2 == 0) {
            p.level().setBlock(at.below(), Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 3);
         }
      }
      for (BlockPos pole : List.of(one.atY(top), two.atY(top))) {
         p.level().setBlock(pole, Blocks.SPRUCE_FENCE.defaultBlockState(), 3);
         p.level().setBlock(pole.above(), Blocks.LANTERN.defaultBlockState(), 3);
      }
   }

   /** Everybody who is left to sit there, out of the doors and up the street. */
   private static void table(Play p) {
      Story story = p.story();
      List<String> who = new ArrayList<>(List.of("osbert", "marrit", "posy"));
      who.add("hesper");
      if (story.holds("e.trust=yes")) {
         who.add("greer");
      }
      if (story.holds("e.wat=town") || story.holds("e.trust=yes")) {
         who.add("wat");
      }
      // whoever set out after Greer's bell has come home; was it broken, some of her yard have
      boolean rung = story.holds("e.work=used");
      who.addAll(List.of("ivo", "ansel", "folk2", "folk4", rung ? "plough" : "sorter", rung ? "lace" : "bellows"));
      int spot = 2;
      for (String one : who) {
         while (spot <= 14 && (!p.has("town.table." + spot) || spot == ACROSS)) {
            spot++;
         }
         if (spot > 14) {
            break;
         }
         String name = "town.table." + spot++;
         if (Chapter4Hand.BODIES.containsKey(one)) {
            hand(p, one, p.spot(name));
            continue;
         }
         Folk body = People.get(p.level(), EndingFolk.of(one));
         if (body != null && body.distanceTo(p.hunter) < 40.0F) {
            Spots.Spot at = p.spot(name);
            p.actor(EndingFolk.of(one)); // the scene's own now, and given back at its end
            p.notes.put("sits." + name, body);
            body.walk(at.at(), at.yaw(), 1.3).hold(Stance.EAT);
         } else {
            EndingFolk.bring(p, one, name, 0.0, 0.0, 0.0F, Stance.EAT);
         }
      }
      if (!story.holds("e.ruddock=town")) {
         EndingFolk.bring(p, "ruddock", "town.table.1", 5.0, 5.0, Stance.STAND);
      }
      // and when it is over nobody is left standing on the bench
      EndingBridge.after(p, () -> {
         if (com.huntercampaign.Steps.now(p.hunter).equals("end")) { // it was the last word, not the last bite: they sit on until late
            List<Folk> sit = onBench(p.hunter, 0.8);
            sit.forEach(one -> one.hold(Stance.EAT));
            rise(p.hunter, onBench(p.hunter, 1.2).stream().filter(one -> !sit.contains(one)).toList()); // who only stands behind a chair
         } else {
            rise(p.hunter, onBench(p.hunter, 1.2));
         }
      });
      EndingFolk.bring(p, "cook", "town.table.7", -1.9, 0.0, 0.0F, Stance.STAND); // on her feet, she always is; and there is one chair too few
      String across = p.has("town.table." + ACROSS) ? "town.table." + ACROSS : "town.table.1";
      net.minecraft.world.entity.Mob tess = p.bring("tess", p.spot(across));
      hands(p);
      if (!across.endsWith(".1")) {
         sit(p, tess, across, -0.95);
      }
   }

   private static List<Folk> onBench(ServerPlayer hunter, double near) {
      List<Vec3> seats = java.util.stream.IntStream.rangeClosed(1, 14).mapToObj(i -> Spots.get(hunter.serverLevel(), "town.table." + i)).filter(java.util.Objects::nonNull).map(Spots.Spot::at).toList();
      if (seats.isEmpty()) {
         return List.of();
      }
      // about the table and not about the hunter, who may have left it in one step
      return hunter.serverLevel().getEntitiesOfClass(Folk.class, new net.minecraft.world.phys.AABB(seats.get(0), seats.get(0)).inflate(30.0, 20.0, 30.0), one -> seats.stream().anyMatch(at -> at.distanceTo(one.position()) < near));
   }

   /** Up from the bench, and behind it: each then goes their own way. */
   private static void rise(ServerPlayer hunter, List<Folk> who) {
      for (Folk one : who) {
         Vec3 down = EndingSpots.free(hunter.serverLevel(), one.position().subtract(Vec3.directionFromRotation(0.0F, one.getYRot()).scale(1.6)).subtract(0.0, 0.5, 0.0), 2);
         if (down != null) { // made anew there: whoever has no home here keeps to the place they were made at, and that was the bench
            People.make(hunter.serverLevel(), one.who(), new Spots.Spot(down, one.getYRot())).free();
         }
      }
   }

   private static final java.util.Map<java.util.UUID, Integer> LATE = new java.util.HashMap<>();

   /** After the last evening, once a second: they get up when the hunter has left the table, or after three minutes. */
   static void late(ServerPlayer hunter) {
      Spots.Spot table = Spots.get(hunter.serverLevel(), "town.table.4");
      if (table == null || com.huntercampaign.scenes.Stage.of(hunter) != null) {
         return;
      }
      boolean sit = onBench(hunter, 1.2).stream().anyMatch(one -> one.told() && one.stance() == Stance.EAT);
      boolean away = !hunter.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD) || hunter.position().distanceTo(table.at()) > 22.0;
      if (!sit) {
         if (!away) {
            LATE.remove(hunter.getUUID());
            // and whoever an older save still holds there with a spoon in the hand, beside the bench
            hunter.serverLevel().getEntitiesOfClass(Folk.class, new net.minecraft.world.phys.AABB(table.at(), table.at()).inflate(12.0, 4.0, 12.0), one -> one.told() && one.stance() == Stance.EAT).forEach(Folk::free);
         } else if (LATE.containsKey(hunter.getUUID())) { // gone so far that the town is not there: they get up as soon as it is again
            LATE.put(hunter.getUUID(), 181);
         }
         return;
      }
      if (away || LATE.merge(hunter.getUUID(), 1, Integer::sum) > 180) {
         LATE.remove(hunter.getUUID());
         rise(hunter, onBench(hunter, 1.2));
      }
   }

   /** Whoever is still on the way when the hunter sits down (the steps of the square can hold somebody up for ever) is at the table now. */
   private static void seated(Play p) {
      hands(p);
      for (int i = 1; i <= 14; i++) {
         if (p.notes.get("sits.town.table." + i) instanceof Folk late && !late.there()) {
            late.place(p.spot("town.table." + i)).hold(Stance.EAT);
         }
      }
   }

   /** Her place: the one across from the hunter's. */
   private static final int ACROSS = 8;

   /** On the bench, for as long as the scene goes on or one likes to. */
   private static void sit(Play p, Entity who, String spot, double up) {
      Entity seat = EndingBridge.thing(p.level(), "seat", net.minecraft.world.item.ItemStack.EMPTY, "", com.huntercampaign.scenes.Thing.HIDDEN);
      Spots.Spot at = p.spot(spot);
      p.prop(seat, at.at().add(0.0, up, 0.0), at.yaw());
      if (who instanceof ServerPlayer hunter) {
         hunter.connection.teleport(at.at().x, at.at().y, at.at().z, at.yaw(), 8.0F);
      }
      who.startRiding(seat, true);
   }

   /** Nobody brings a crossbow to supper. */
   private static void hands(Play p) {
      if (p.actor("tess") instanceof com.huntercampaign.Tess tess) {
         tess.emptyHanded = true;
         EndingBridge.after(p, () -> tess.emptyHanded = false);
      }
   }

   /** Lamps on the stones round the table, as far as the evening goes. */
   private static void lamps(Play p) {
      if (!p.has("town.table.4")) {
         return;
      }
      Spots.Spot mid = p.spot("town.table.4");
      for (double[] at : new double[][] {{-3.5, -5.5}, {-4.5, 0.5}, {-3.5, 5.5}, {5.5, -5.5}, {6.0, 0.0}, {5.5, 5.5}, {1.0, 7.5}, {1.0, -7.5}}) {
         EndingProps.lamp(p, mid, at[0], at[1]);
      }
   }

   /** Wat's mother comes up the square and stands behind his chair. She has eaten. */
   private static void mother(Play p) {
      Folk wat = People.get(p.level(), EndingFolk.of("wat"));
      if (wat == null || p.notes.containsKey("mother")) {
         return;
      }
      p.notes.put("mother", 1);
      float yaw = wat.getYRot();
      Vec3 back = Vec3.directionFromRotation(0.0F, yaw).scale(-1.0), by = wat.position().with(net.minecraft.core.Direction.Axis.Y, p.spot("town.table.1").at().y);
      Vec3 from = EndingSpots.free(p.level(), by.add(back.scale(6.0)), 3), at = EndingSpots.free(p.level(), by.add(back.scale(1.3)), 1);
      if (at != null && p.bring("c5_sella", new Spots.Spot(from == null ? at : from, yaw)) instanceof Folk she) {
         she.walk(at, yaw, 1.0).hold(Stance.HEAD_DOWN);
      }
   }

   /** Marrit's bell on Osbert's hook: a real one, and it stays. */
   private static void hang(Play p) {
      ServerLevel level = p.level();
      BlockPos at = hook(level, BlockPos.containing(p.spot("town.bellpost").at()));
      if (!level.getBlockState(at).is(Blocks.BELL)) {
         level.setBlock(at, Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING), 3);
      }
      p.story().set(BELL, at.getX() + " " + at.getY() + " " + at.getZ());
   }

   private static BlockPos hook(ServerLevel level, BlockPos by) {
      for (BlockPos q : BlockPos.betweenClosed(by.offset(-4, 0, -4), by.offset(4, 8, 4))) {
         BlockState s = level.getBlockState(q);
         if (s.is(Blocks.TRIPWIRE_HOOK) || s.is(Blocks.BELL)) {
            return q.immutable();
         }
      }
      return by.offset(1, 2, 1); // a post of another kind, or none
   }

   /** Somebody has put a hand to a bell. True: it was this one, and it rang. */
   static boolean rings(ServerPlayer hunter, BlockPos at) {
      if (!Story.of(hunter).get(BELL).equals(at.getX() + " " + at.getY() + " " + at.getZ()) || !hunter.level().getBlockState(at).is(Blocks.BELL)) {
         return false;
      }
      Play p = com.huntercampaign.scenes.Stage.of(hunter);
      if (p != null && p.scene.step.equals("c8_ring")) {
         p.notes.put("rung", 1);
      }
      hunter.level().playSound(null, at, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 0.7F, 1.1F);
      return true;
   }

   /** One of the yard of chapter 4, for this evening. */
   private static void hand(Play p, String who, Spots.Spot at) {
      Chapter4Hand one = Chapter4.HAND.get().create(p.level());
      one.who(who);
      p.prop(one, at.at(), at.yaw());
      one.place(at, Stance.EAT);
   }

   /** Spoken to after this evening, the two from Greer's fire no longer talk as they did there. */
   private static void later() {
      for (String who : List.of("plough", "lace")) {
         var before = People.TALKS.get(who);
         People.TALKS.put(who, hunter -> Story.of(hunter).holds("c8.rung=yes") || before == null ? "c8_" + who : before.apply(hunter));
      }
   }
}
