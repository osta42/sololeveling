package com.huntercampaign.chapters;

import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.huntercampaign.scenes.Scenes;
import java.util.List;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** Emptyfold: the eleven scenes of docs/campaign/CHAPTER-2.md. The texts stand in talk/c2_*.json. */
final class Chapter2Scenes {
   static final List<String> STEPS = List.of("c2_plan", "c2_bar", "c2_road", "c2_village", "c2_cross", "c2_greer", "c2_wat", "c2_lodger", "c2_supper", "c2_choice", "c2_home");

   private Chapter2Scenes() {
   }

   static void init() {
      Talk.ACTS.put("c2.", Chapter2Scenes::act);
      plan();
      bar();
      road();
      village();
      cross();
      greer();
      wat();
      lodger();
      supper();
      choice();
      home();
   }

   /** Every word of the chapter forgotten, for a fresh beginning. */
   static void forget(ServerPlayer hunter) {
      for (String word : List.of("scene.mark", "c2.ready", "c2.bar", "c2.horse", "c2.receipt", "c2.moved", "c2.note", "c2.met", "c2.greer", "c2.like", "c2.nan", "c2.nan.end", "c2.voice", "c2.loft", "c2.falls", "c2.caught", "c2.wrong", "c2.same", "c2.truth",
         "c2.told", "c2.wat", "c2.chosen", "c2.bell", "c2.dog", "c2.ball", "c2.shut", "c2.saw.table", "c2.saw.smoke", "c2.saw.well", "c2.dog.met", "c2.shut.seen")) {
         Story.of(hunter).set(word, "");
      }
   }

   // ---------------------------------------------------------------- what the talks do

   private static void act(ServerPlayer hunter, String what) {
      ServerLevel level = hunter.serverLevel();
      switch (what) {
         case "c2.bread" -> {
            for (ItemStack stack : hunter.getInventory().items) {
               if (stack.has(DataComponents.FOOD)) {
                  stack.shrink(1);
                  return;
               }
            }
         }
         case "c2.candles1" -> candles(level, 2);
         case "c2.candles2" -> candles(level, 5);
         case "c2.candles3" -> candles(level, 7);
         default -> Chapter2Sides.act(hunter, what);
      }
   }

   /** So many of the seven candles on the long table burn, from Wat's end on. */
   static void candles(ServerLevel level, int many) {
      Spots.Spot seat = Spots.get(level, "c2.seat.1");
      if (seat == null) {
         return;
      }
      BlockPos first = BlockPos.containing(seat.at()).offset(2, 1, 3);
      for (int i = 0; i < 7; i++) {
         BlockPos p = first.offset(i * 6, 0, 0);
         BlockState s = level.getBlockState(p);
         if (s.getBlock() instanceof CandleBlock && s.getValue(CandleBlock.LIT) != i < many) {
            level.setBlock(p, s.setValue(CandleBlock.LIT, i < many), 3);
            if (i < many) {
               level.playSound(null, p, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.5F, 1.3F);
            }
         }
      }
   }

   /** The one candle before the free chair. */
   private static void yours(ServerLevel level, boolean lit) {
      Spots.Spot seat = Spots.get(level, "c2.seat.42");
      if (seat != null) {
         level.setBlock(BlockPos.containing(seat.at()).offset(0, 1, -2), lit ? Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true) : Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE.defaultBlockState(), 2 | 16);
      }
   }

   private static void ladder(ServerLevel level, boolean there) {
      Spots.Spot at = Spots.get(level, "c2.ladder");
      if (at != null) {
         BlockPos foot = BlockPos.containing(at.at()).offset(-1, 0, 0);
         for (int y = 0; y < 6; y++) {
            level.setBlock(foot.above(y), there ? Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST) : Blocks.AIR.defaultBlockState(), 2 | 16);
         }
      }
   }

   /** Straw people in all the chairs but the last one, or in none. */
   static void guests(ServerLevel level, boolean there) {
      List<Chapter2Straw> now = Chapter2Straw.of(level, "seat");
      if (there && now.size() == 41) {
         return;
      }
      now.forEach(net.minecraft.world.entity.Entity::discard);
      for (int n = 1; there && n <= 41; n++) {
         Spots.Spot at = Spots.get(level, "c2.seat." + n);
         if (at != null) {
            Chapter2Straw.make(level, at, n * 7 % 5, Chapter2Straw.SIT, "seat");
         }
      }
   }

   // ---------------------------------------------------------------- helpers of the scenes

   private static void dark(ServerPlayer hunter, int in, int hold, int out) {
      PacketDistributor.sendToPlayer(hunter, new Scenes.Dark(in, hold, out));
   }

   /** Both of them are there, as after a cut. The horse comes along if it is about. */
   private static void arrive(Play p, String spot) {
      Spots.Spot at = p.spot(spot);
      p.hunter.stopRiding();
      p.hunter.teleportTo(p.level(), at.at().x, at.at().y, at.at().z, at.yaw(), 0.0F);
      Vec3 side = Vec3.directionFromRotation(0.0F, at.yaw() + 90.0F);
      p.bring("tess", new Spots.Spot(at.at().add(side.scale(1.6)), at.yaw()));
      Horse horse = receipt(p.hunter);
      if (horse != null) {
         Vec3 to = at.at().subtract(Vec3.directionFromRotation(0.0F, at.yaw()).scale(3.0)).subtract(side.scale(1.5));
         horse.ejectPassengers();
         horse.teleportTo(to.x, to.y, to.z);
      }
   }

   static Horse receipt(ServerPlayer hunter) {
      String id = Story.of(hunter).get("c2.receipt");
      return id.isEmpty() ? null : hunter.serverLevel().getEntity(UUID.fromString(id)) instanceof Horse horse && horse.isAlive() ? horse : null;
   }

   private static Horse horse(Play p) {
      Horse horse = receipt(p.hunter);
      if (horse == null) {
         horse = EntityType.HORSE.create(p.level());
         Spots.Spot at = p.spot("c2.bar.horse");
         horse.moveTo(at.at().x, at.at().y, at.at().z, at.yaw(), 0.0F);
         horse.setVariant(net.minecraft.world.entity.animal.horse.Variant.CHESTNUT);
         horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.27);
         horse.getAttribute(Attributes.MAX_HEALTH).setBaseValue(28.0);
         horse.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.75);
         horse.setHealth(28.0F);
         horse.setCustomName(Component.literal("Receipt"));
         horse.setPersistenceRequired();
         horse.setNoAi(true);
         p.level().addFreshEntity(horse);
         p.story().set("c2.receipt", horse.getUUID().toString());
      }
      return horse;
   }

   /** The man at the plank: the one with the cold, if the hunter knows him. */
   private static Mob barman(Play p) {
      Mob man = Foes.make(p.level(), p.story().get("foes.cold").isEmpty() ? "toll_sword" : "toll_cold", p.spot("c2.bar.man"));
      man.getPersistentData().putString("campaign.who", "bar_man");
      man.getPersistentData().putBoolean("campaign.made", true);
      man.setInvulnerable(true);
      return p.bring("bar_man", "c2.bar.man");
   }

   /** Someone else's line, under a name of its own. */
   private static Scene says(Scene s, String name, String talk, String occasion, int ticks) {
      return s.run("says " + occasion, ticks, p -> Talk.passing(p.hunter, name, talk, occasion), p -> false, p -> {
      });
   }

   private static void folk(Play p, String who, String spot, String stance) {
      p.bring(who, spot);
      if (p.actor(who) instanceof Folk folk) {
         folk.hold(Stance.valueOf(stance));
      }
   }

   private static void built(Play p) {
      if (!p.has("c2.gate")) {
         Places.ALL.get("emptyfold").build(p.level());
      }
   }

   /** Hunters look where they like; for one moment they look there. */
   private static void glance(ServerPlayer hunter, Vec3 at) {
      hunter.lookAt(EntityAnchorArgument.Anchor.EYES, at);
   }

   // ---------------------------------------------------------------- 1. the east end of the street

   private static void plan() {
      Scene s = Scene.of("c2_plan").needs("town.streetend", "town.square");
      s.sky(1000L, 200, 0L, 9000L);
      s.card("EMPTYFOLD", "CHAPTER TWO").pause(70);
      s.bring("tess", "town.streetend");
      s.way("@tess");
      s.until("meet Tess", p -> p.hunter.distanceTo(p.actor("tess")) < 4.5);
      s.way().look("tess", "hunter");
      s.talk("tess", "c2_plan", "c2.ready");
      s.act(p -> {
         Vec3 from = p.hunter.position().subtract(p.hunter.getLookAngle().multiply(1, 0, 1).normalize().scale(5.0));
         p.bring("osbert", new Spots.Spot(ground(p.level(), from), p.hunter.getYRot()));
         p.actor("osbert").getLookControl().setLookAt(p.hunter);
         ((Folk)p.actor("osbert")).face(p.hunter);
      });
      s.say("osbert", "c2_osbert", "set").pause(30);
      s.when("!rank.d", in -> in.say("tess", "c2_plan", "trial"));
      s.say("tess", "c2_tess", "start").pause(20);
      s.act(p -> p.free("osbert"));
      s.done();
      s.add();
   }

   /** The top of the ground near this place. */
   static Vec3 ground(ServerLevel level, Vec3 at) {
      BlockPos p = BlockPos.containing(at.x, at.y + 2.0, at.z);
      for (int i = 0; i < 8 && level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty(); i++) {
         p = p.below();
      }
      return new Vec3(at.x, p.getY(), at.z);
   }

   // ---------------------------------------------------------------- 2. the plank

   private static void bar() {
      Scene s = Scene.of("c2_bar");
      s.act(p -> dark(p.hunter, 8, 70, 24)).pause(10);
      // never skipped and never given up: going on without the village would build it in one go, and the game would stand still for minutes
      s.until("the long way", p -> {
         boolean ready = Chapter2Ahead.ready(p.level());
         if (!ready && p.age % 50 == 0) {
            dark(p.hunter, 0, 70, 24); // still on the road: the land there is not made yet
         }
         if (!ready && p.age == 200) {
            p.aim("The road to Emptyfold is long");
         }
         return ready;
      });
      s.act(p -> {
         p.aim("");
         dark(p.hunter, 0, 70, 24);
      });
      s.pause(3);
      s.act(Chapter2Scenes::built);
      s.act(p -> {
         arrive(p, "c2.bar.from");
         dark(p.hunter, 0, 60, 24);
      });
      s.sky(4000L, 20, 2500L, 9500L).pause(50);
      s.act(p -> {
         horse(p);
         barman(p);
      });
      s.free("tess");
      s.say("tess", "c2_tess", "ride");
      s.way("@bar_man");
      s.until("the plank", p -> p.hunter.distanceTo(p.actor("bar_man")) < 9.0);
      s.look("bar_man", "hunter");
      says(s, "Toll man", "c2_bar", "halt", 45);
      s.until("nearer", p -> p.hunter.distanceTo(p.actor("bar_man")) < 5.5);
      s.way();
      s.talk("bar_man", "c2_bar", "c2.horse");
      s.act(p -> {
         Horse horse = horse(p);
         horse.setNoAi(false);
         horse.tameWithName(p.hunter);
         horse.equipSaddle(new ItemStack(Items.SADDLE), null);
         p.sound(SoundEvents.HORSE_AMBIENT, "c2.bar.horse", 1.0F, 1.0F);
         plank(p);
      });
      s.when("c2.bar=town", in -> says(in, "Toll man", "c2_bar", "off.town", 50));
      s.when("!c2.bar=town", in -> says(in, "Toll man", "c2_bar", "off", 40));
      s.act(p -> p.leave("bar_man", p.story().get("c2.bar").equals("town") ? "c2.bar.from" : "c2.bar.horse", 1.0));
      s.done();
      s.add();
   }

   /** The plank lies beside the road. */
   private static void plank(Play p) {
      BlockPos at = BlockPos.containing(p.spot("c2.bar.man").at()).offset(0, 1, -2);
      for (int x = -2; x <= 2; x++) {
         if (p.level().getBlockState(at.offset(x, 0, 0)).is(Blocks.SPRUCE_SLAB)) {
            p.level().setBlock(at.offset(x, 0, 0), Blocks.AIR.defaultBlockState(), 3);
         }
      }
      p.level().playSound(null, at, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.7F);
   }

   // ---------------------------------------------------------------- 3. the man in the field

   private static void road() {
      Scene s = Scene.of("c2_road").needs("c2.gate", "c2.bar");
      s.free("tess");
      s.act(p -> Chapter2Straw.of(p.level(), "road").forEach(one -> one.how(Chapter2Straw.FIELD)));
      s.way("c2.field");
      s.until("the field", p -> {
         // once they have seen him, and look away from him, it is the other arm
         boolean near = p.at("c2.field", 26.0);
         for (Chapter2Straw one : Chapter2Straw.of(p.level(), "road")) {
            boolean seen = Chapter2Lodger.seen(p.hunter, one);
            if (near && seen && !p.notes.containsKey("moved")) {
               p.notes.merge("saw", 1, (a, b) -> (int)a + 1);
            } else if (!seen && (int)p.notes.getOrDefault("saw", 0) > 20 && one.how() == Chapter2Straw.FIELD) {
               one.how(Chapter2Straw.FIELD_OTHER);
               one.setYRot(one.getYRot() + 25.0F);
               one.setYBodyRot(one.getYRot());
               p.notes.put("moved", p.age);
               p.sound(SoundEvents.GRASS_STEP, "c2.straw.0", 1.2F, 0.6F);
            } else if (seen && p.notes.containsKey("moved") && p.hunter.distanceTo(one) < 36.0 && (int)p.notes.merge("again", 1, (a, b) -> (int)a + 1) > 25) {
               return true;
            }
         }
         return p.hunter.getZ() > p.spot("c2.field").at().z + 24.0; // ridden past without a look
      });
      s.act(p -> p.notes.put("turned", p.notes.containsKey("moved")));
      s.run("what", 0, p -> {
         if ((boolean)p.notes.get("turned")) {
            p.open("tess", "c2_field");
         }
      }, p -> !p.talking(), Play::hush);
      s.act(p -> p.free("tess"));
      s.when("c2.moved", in -> in.say("tess", "c2_tess", "faster"));
      s.mark("stone");
      s.near("c2.stone", 11.0);
      s.say("tess", "c2_tess", "stone");
      s.near("c2.stone", 5.0);
      s.talk("tess", "c2_stone", "c2.note");
      s.free("tess");
      s.mark("hill");
      s.near("c2.hill", 9.0);
      s.pause(30).say("tess", "c2_tess", "hill").pause(20);
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 4. places laid

   private static void village() {
      Scene s = Scene.of("c2_village").needs("c2.gate", "c2.hill");
      s.sky(6000L, 200, 3000L, 9500L);
      s.stand(p -> {
         ladder(p.level(), false);
         yours(p.level(), false);
         candles(p.level(), 0);
         Chapter2Straw.clear(p.level(), "last");
      });
      s.act(p -> guests(p.level(), false));
      s.free("tess");
      s.near("c2.gate", 9.0);
      s.say("tess", "c2_tess", "gate");
      s.stand(p -> {
         p.list("The long table", "The house with the smoke", "The well");
         p.way("c2.table", "c2.smoke.door", "c2.well");
      });
      s.until("look about", p -> {
         String[] what = {"table", "smoke", "well"}, where = {"c2.table", "c2.smoke", "c2.well"};
         int done = 0;
         for (int i = 0; i < 3; i++) {
            String word = "c2.saw." + what[i];
            if (p.story().get(word).isEmpty() && p.at(where[i], i == 1 ? 4.5 : 5.0) && p.age > (int)p.notes.getOrDefault("quiet", 0)) {
               p.story().set(word, "yes");
               p.say("tess", "c2_tess", what[i]);
               p.notes.put("quiet", p.age + 110);
            }
            boolean is = !p.story().get(word).isEmpty();
            p.tick(i, is);
            done += is ? 1 : 0;
         }
         if (p.age % 10 == 0) {
            p.way(java.util.stream.IntStream.range(0, 3).filter(i -> p.story().get("c2.saw." + what[i]).isEmpty()).mapToObj(i -> i == 1 ? "c2.smoke.door" : where[i]).toArray(String[]::new));
         }
         return done == 3 && p.age > (int)p.notes.getOrDefault("quiet", 0);
      });
      s.mark("taken");
      s.list().way();
      s.say("tess", "c2_tess", "back");
      s.aim("Sit down at the long table").way("c2.seat.42");
      // they are there the moment nobody looks; whoever keeps looking blinks
      s.until("nobody looks", p -> {
         Vec3 table = p.spot("c2.table").at().add(0.0, 0.5, -6.0);
         boolean looks = p.hunter.getLookAngle().dot(table.subtract(p.hunter.getEyePosition()).normalize()) > 0.35 || p.at("c2.table", 24.0);
         if (!looks || p.age > 50) {
            if (looks) {
               dark(p.hunter, 2, 3, 3);
            }
            return true;
         }
         return false;
      });
      s.pause(3);
      s.act(p -> {
         guests(p.level(), true);
         yours(p.level(), true);
         p.sound(SoundEvents.CHAIN_HIT, "c2.table", 1.4F, 1.8F);
      });
      s.stand(p -> guests(p.level(), true));
      s.until("the free chair", p -> p.at("c2.seat.42", 13.0) || p.at("c2.table", 11.0));
      s.say("tess", "c2_tess", "taken").pause(20).say("tess", "c2_tess", "place");
      s.until("at the chair", p -> p.at("c2.seat.42", 5.5) || p.age > 260);
      s.way();
      s.act(p -> p.level().playSound(null, BlockPos.containing(p.spot("c2.barn").at().add(-8.0, 7.0, -4.0)), SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.NEUTRAL, 2.0F, 1.2F));
      says(s, "A voice from the barn", "c2_wat", "dont", 80);
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 5. across the green

   private static void cross() {
      Scene s = Scene.of("c2_cross").needs("c2.gate", "c2.seat.42");
      s.stand(p -> {
         ladder(p.level(), false);
         guests(p.level(), true);
      });
      s.free("tess");
      s.way("c2.barn");
      s.act(p -> {
         Spots.Spot seat = p.spot("c2.seat.21"); // the far end of the table's other side
         p.notes.put("it", p.prop(Chapter2Lodger.make(p.hunter, seat.at().add(4.0, 0.0, -1.0), Chapter2Lodger.STALK), seat.at().add(4.0, 0.0, -1.0), 0.0F));
         p.sound(SoundEvents.CHAIN_HIT, "c2.seat.21", 1.6F, 1.8F);
      });
      s.until("to the barn", p -> {
         Chapter2Lodger it = (Chapter2Lodger)p.notes.get("it");
         if (it == null || it.isRemoved()) {
            Vec3 at = p.spot("c2.seat.21").at().add(4.0, 0.0, -1.0);
            p.notes.put("it", p.prop(Chapter2Lodger.make(p.hunter, at, Chapter2Lodger.STALK), at, 0.0F));
            return false;
         }
         if (!p.notes.containsKey("first") && Chapter2Lodger.seen(p.hunter, it) && p.hunter.distanceTo(it) < 16.0) {
            p.notes.put("first", p.age);
            p.say("tess", "c2_tess", "what");
         } else if (p.notes.containsKey("first") && !p.notes.containsKey("second") && p.age > (int)p.notes.get("first") + 200) {
            p.notes.put("second", 1);
            p.say("tess", "c2_tess", "nothing");
         }
         return p.at("c2.barn", 4.5) || p.at("c2.barn.in", 9.0);
      });
      s.way();
      s.act(p -> {
         Chapter2Lodger it = (Chapter2Lodger)p.notes.get("it");
         p.bare(true);
         // behind them, whatever they did; on the side of the green
         Vec3 out = Vec3.directionFromRotation(0.0F, p.spot("c2.barn").yaw() + 180.0F), at = p.hunter.position().add(out.scale(2.5));
         it.teleportTo(at.x, p.spot("c2.barn").at().y, at.z);
         it.setYRot(p.spot("c2.barn").yaw());
         it.setYBodyRot(it.getYRot());
         it.act(Chapter2Lodger.RAISE);
         p.sound(SoundEvents.CHAIN_HIT, "", 1.6F, 1.9F);
         p.sound(SoundEvents.CHAIN_HIT, "", 1.6F, 1.7F);
         Vec3 side = Vec3.directionFromRotation(0.0F, p.spot("c2.barn").yaw() + 90.0F);
         p.bring("greer", new Spots.Spot(at.add(side.scale(-7.0)), it.getYRot() + 90.0F));
         p.hunter.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 30, 3, false, false, false));
      });
      s.pause(4);
      s.act(p -> glance(p.hunter, ((Chapter2Lodger)p.notes.get("it")).position().add(0.0, 2.1, 0.0)));
      s.pause(12);
      s.act(p -> {
         Chapter2Lodger it = (Chapter2Lodger)p.notes.get("it");
         Vec3 side = Vec3.directionFromRotation(0.0F, p.spot("c2.barn").yaw() + 90.0F), out = Vec3.directionFromRotation(0.0F, p.spot("c2.barn").yaw() + 180.0F);
         p.bring("greer", new Spots.Spot(it.position().add(side.scale(-1.7)).add(out.scale(0.3)), p.spot("c2.barn").yaw() + 90.0F));
         ((Folk)p.actor("greer")).hold(Stance.LUNGE);
         it.fling(side.add(out.scale(0.8)));
      });
      s.pause(34);
      s.act(p -> ((Folk)p.actor("greer")).hold(Stance.READY)).pause(18);
      s.act(p -> ((Folk)p.actor("greer")).hold(Stance.STAND));
      s.look("greer", "hunter").act(p -> p.bare(false)).pause(12);
      s.talk("greer", "c2_greer", "c2.met");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 6. grey coats

   private static void camp(Play p) {
      folk(p, "plough", "c2.camp.2", "SIT");
      folk(p, "lace", "c2.camp.3", "SIT");
   }

   private static void greer() {
      Scene s = Scene.of("c2_greer").needs("c2.camp", "c2.barn");
      s.act(Chapter2Scenes::camp);
      s.act(p -> {
         if (!(p.actor("greer") instanceof Folk folk && folk.distanceTo(p.hunter) < 40.0)) {
            p.bring("greer", "c2.barn");
         }
         p.free("tess");
      });
      s.say("greer", "c2_greer", "way");
      s.sky(12600L, 700, 12000L, 13500L);
      s.lead("greer", "c2.camp.1", 6.0);
      s.mark("fire");
      s.act(Chapter2Scenes::camp);
      s.act(p -> {
         p.bring("greer", "c2.camp.1");
         Spots.Spot by = p.spot("c2.camp.4");
         p.bring("tess", by);
      });
      s.sky(12600L, 200, 12000L, 13500L);
      s.look("greer", "hunter").look("tess", "greer").pause(20);
      s.talk("greer", "c2_camp", "c2.greer");
      s.act(p -> {
         p.hunter.getFoodData().eat(10, 0.8F);
         p.give(new ItemStack(Items.RABBIT_STEW));
         p.sound(SoundEvents.GENERIC_EAT, "", 0.8F, 1.0F);
      });
      s.look("greer", "tess");
      s.say("greer", "c2_greer", "tess").pause(16);
      s.say("tess", "c2_fire", "thanks");
      // the evening, and room to ask the other two
      s.act(p -> {
         for (String who : List.of("plough", "lace")) {
            ((Folk)p.actor(who)).quiet(false);
         }
      });
      s.aim("Sit by the fire until midnight");
      s.sky(17900L, 700, 17700L, 18300L);
      s.run("the evening", 2400, p -> {
      }, p -> p.age > 560 && !p.talking() && com.huntercampaign.scenes.Sky.hour(p.level()) > 17600L, p -> {
      });
      s.mark("midnight");
      s.act(Chapter2Scenes::camp);
      s.act(p -> {
         p.bring("greer", "c2.camp.1");
         p.bring("tess", "c2.camp.4");
         p.bare(true);
      });
      s.sky(18000L, 40, 17700L, 18500L);
      s.until("back at the fire", p -> p.at("c2.camp", 11.0));
      s.pause(50);
      s.bell(0.5F).act(p -> {
         for (String who : List.of("greer", "plough", "lace")) {
            ((Folk)p.actor(who)).hold(Stance.LOOK_UP);
         }
      });
      s.pause(75);
      s.look("lace", "hunter").say("lace", "c2_fire", "lace").pause(14);
      s.act(p -> {
         folk(p, "plough", "c2.camp.2", "SIT");
         folk(p, "lace", "c2.camp.3", "SIT");
      });
      s.say("plough", "c2_fire", "plough").pause(24);
      s.act(p -> p.bare(false)).aim("");
      s.look("tess", "hunter").talk("tess", "c2_fire", "c2.like");
      s.look("greer", "hunter").say("greer", "c2_greer", "boy").pause(16);
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 7. the boy in the loft

   private static void wat() {
      Scene s = Scene.of("c2_wat").needs("c2.barn.in", "c2.camp");
      s.act(p -> dark(p.hunter, 10, 50, 26)).pause(12);
      s.act(p -> {
         arrive(p, "c2.camp.5");
         camp(p);
         p.bring("greer", "c2.camp.1");
         guests(p.level(), true);
         ladder(p.level(), false);
      });
      s.sky(1500L, 4, 500L, 9000L).pause(70);
      s.free("tess");
      s.stand(p -> {
         guests(p.level(), true);
         ladder(p.level(), !p.story().get("c2.voice").isEmpty());
      });
      s.near("c2.barn.in", 6.0);
      s.act(p -> folk(p, "wat", "c2.wat", "STAND"));
      s.pause(14);
      s.talk("wat", "c2_wat", "c2.voice");
      s.act(p -> {
         ladder(p.level(), true);
         p.sound(SoundEvents.LADDER_PLACE, "c2.ladder", 1.2F, 0.8F);
         p.sound(SoundEvents.LADDER_STEP, "c2.ladder", 1.2F, 0.7F);
      });
      says(s, "A voice in the hay", "c2_wat", "ladder", 40);
      s.mark("up");
      s.act(p -> {
         ladder(p.level(), true);
         folk(p, "wat", "c2.wat", "STAND");
      });
      s.aim("Climb up to the loft").way("c2.loft");
      s.until("up the ladder", p -> p.at("c2.loft", 4.0) && p.hunter.getY() > p.spot("c2.loft").at().y - 1.2);
      s.way().aim("").look("wat", "hunter").pause(8);
      s.talk("wat", "c2_loft", "c2.loft");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 8. the Lodger

   private static void lodger() {
      Scene s = Scene.of("c2_lodger").needs("c2.lodger", "c2.barn");
      s.act(p -> p.hunter.setHealth(p.hunter.getMaxHealth()));
      s.sky(10800L, 300, 9000L, 11500L);
      s.stand(p -> {
         ladder(p.level(), true);
         p.bring("tess", "c2.barn.tess");
         folk(p, "wat", "c2.wat", "STAND");
         candles(p.level(), 0);
      });
      s.act(p -> guests(p.level(), true));
      s.aim("Go out to the long table").way("c2.green");
      s.until("out on the green", p -> p.at("c2.green", 10.0) || p.at("c2.lodger", 5.0));
      s.way().aim("Bring down the Lodger");
      s.act(p -> dark(p.hunter, 2, 4, 4)).pause(4);
      s.act(p -> { // the chairs are empty, and it stands at the head of the table
         guests(p.level(), false);
         Spots.Spot at = p.spot("c2.lodger");
         Chapter2Lodger it = p.prop(Chapter2Lodger.make(p.hunter, at.at(), Chapter2Lodger.WAITING), at.at(), at.yaw());
         p.notes.put("it", it);
         Chapter2Lodger.wakes(p.hunter, p.story().number("c2.falls") + 1);
         p.bring("tess", "c2.barn");
         folk(p, "wat", "c2.barn.tess", "STAND");
      });
      s.card("WHO KEEPS THE TABLES LAID", "THE LODGER").pause(50);
      s.act(p -> ((Chapter2Lodger)p.notes.get("it")).begin(p.hunter));
      says(s, "Wat", "c2_wat", "begin", 30);
      s.until("the fight", p -> {
         Chapter2Lodger it = (Chapter2Lodger)p.notes.get("it");
         if (it.isRemoved() && !it.beaten()) {
            Spots.Spot at = p.spot("c2.lodger");
            it = p.prop(Chapter2Lodger.make(p.hunter, at.at(), Chapter2Lodger.WAITING), at.at(), at.yaw());
            p.notes.put("it", it);
         }
         if (it.mode() == Chapter2Lodger.WAITING && (p.at("c2.green", 11.0) || p.at("c2.lodger", 9.0)) && p.age % 20 == 0) {
            p.way();
            it.begin(p.hunter);
         } else if (it.mode() == Chapter2Lodger.WAITING && p.age % 20 == 10) {
            p.way("c2.green");
         }
         if (it.part() == 3 && !p.notes.containsKey("evening")) {
            p.notes.put("evening", 1);
         }
         return it.part() == 3 || it.beaten();
      });
      s.sky(13700L, 60, 13500L, 14500L);
      s.until("lights out", p -> {
         Chapter2Lodger it = (Chapter2Lodger)p.notes.get("it");
         if (it.isRemoved() && !it.beaten()) {
            Spots.Spot at = p.spot("c2.lodger");
            p.notes.put("it", it = p.prop(Chapter2Lodger.make(p.hunter, at.at(), Chapter2Lodger.WAITING), at.at(), at.yaw()));
         }
         if (it.mode() == Chapter2Lodger.WAITING && p.age % 20 == 0) {
            boolean here = p.at("c2.green", 11.0) || p.at("c2.lodger", 9.0);
            p.way(here ? new String[0] : new String[]{"c2.green"});
            if (here) {
               it.begin(p.hunter);
            }
         }
         return it.beaten();
      });
      s.act(p -> {
         p.way();
         p.bare(true);
      });
      s.run("to its chair", 700, p -> {
      }, p -> ((Chapter2Lodger)p.notes.get("it")).seated(), p -> {
         if (Chapter2Straw.of(p.level(), "last").isEmpty()) {
            Chapter2Straw.make(p.level(), p.spot("c2.seat.42"), 4, Chapter2Straw.SIT, "last").scarf(true);
         }
         ((Chapter2Lodger)p.notes.get("it")).discard();
         Foes.noWake(p.hunter, "lodger");
      });
      s.pause(50).act(p -> p.bare(false));
      s.when("c2.shut", in -> in.say("tess", "c2_tess", "sat.shut"));
      s.when("!c2.shut", in -> in.say("tess", "c2_tess", "sat"));
      s.pause(16);
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 9. what was said at supper

   private static void supper() {
      Scene s = Scene.of("c2_supper").needs("c2.seat.3", "c2.green");
      s.sky(13000L, 20, 12800L, 14800L);
      s.stand(p -> {
         guests(p.level(), false);
         ladder(p.level(), true);
         if (Chapter2Straw.of(p.level(), "last").isEmpty()) {
            Chapter2Straw.make(p.level(), p.spot("c2.seat.42"), 4, Chapter2Straw.SIT, "last").scarf(p.story().get("c2.told").isEmpty());
         }
      });
      s.act(p -> {
         p.bring("tess", "c2.table.end");
         p.bring("wat", "c2.barn");
         Talk.passing(p.hunter, "Wat", "c2_wat", "done");
      });
      // he takes the scarf
      s.run("the scarf", 500, p -> ((Folk)p.actor("wat")).walk(beside(p.spot("c2.seat.42"), 1.6), p.spot("c2.seat.42").yaw() + 90.0F, 1.1), p -> p.age > 10 && ((Folk)p.actor("wat")).there(), p -> {
      });
      s.pause(24).act(p -> {
         Chapter2Straw.of(p.level(), "last").forEach(one -> one.scarf(false));
         p.sound(SoundEvents.WOOL_PLACE, "@wat", 1.0F, 1.2F);
      }).pause(20).say("wat", "c2_supper", "scarf");
      s.act(p -> ((Folk)p.actor("wat")).walk(p.spot("c2.seat.3")));
      s.free("tess");
      s.mark("table");
      s.act(p -> {
         Folk wat = (Folk)p.actor("wat");
         if (wat.distanceToSqr(p.spot("c2.seat.3").at()) > 50.0 * 50.0) {
            p.bring("wat", "c2.seat.3");
         }
      });
      s.aim("Sit down with Wat").way("c2.seat.3");
      s.until("by him", p -> {
         Folk wat = (Folk)p.actor("wat");
         boolean sits = wat.there();
         if (sits && !wat.stance().seated()) {
            wat.place(p.spot("c2.seat.3")).hold(Stance.SIT);
         }
         return sits && p.at("c2.seat.3", 4.5);
      });
      s.way().pause(20);
      s.talk("wat", "c2_supper", "c2.told");
      s.stand(p -> candles(p.level(), 7));
      s.pause(30);
      s.when("!c2.truth=look", in -> in.say("wat", "c2_supper", "cap"));
      s.act(p -> {
         ItemStack cap = new ItemStack(Items.LEATHER_HELMET);
         cap.set(DataComponents.ITEM_NAME, Component.literal("Ivo's post cap"));
         cap.set(DataComponents.DYED_COLOR, new DyedItemColor(0x6b3a2c, false));
         cap.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("In the lining, on a scrap of paper:"), Component.literal("Madder next."))));
         p.give(cap);
      });
      s.say("tess", "c2_tess", "cap").pause(30);
      s.done();
      s.add();
   }

   private static Vec3 beside(Spots.Spot spot, double far) {
      return spot.at().add(far, 0.0, 0.6);
   }

   // ---------------------------------------------------------------- 10. two roofs

   private static void choice() {
      Scene s = Scene.of("c2_choice").needs("c2.seat.3", "c2.green");
      s.stand(p -> candles(p.level(), 7));
      s.act(p -> {
         if (!(p.actor("wat") instanceof Folk wat) || wat.distanceToSqr(p.spot("c2.seat.3").at()) > 9.0) {
            p.bring("wat", "c2.seat.3");
         }
         ((Folk)p.actor("wat")).hold(Stance.SIT);
         p.bring("tess", new Spots.Spot(p.spot("c2.seat.1").at().add(-2.0, 0.0, 0.5), -90.0F));
         Spots.Spot by = p.spot("c2.seat.3");
         p.bring("greer", new Spots.Spot(p.spot("c2.gate").at().add(14.0, 0.0, 0.0), -90.0F));
         ((Folk)p.actor("greer")).walk(by.at().add(2.0, 0.0, -2.4), 30.0F, 1.2);
      });
      s.run("she comes", 300, p -> {
      }, p -> p.age > 10 && ((Folk)p.actor("greer")).there(), p -> {
      });
      s.look("greer", "wat").pause(30);
      s.look("greer", "hunter");
      s.talk("greer", "c2_choice", "c2.chosen");
      s.act(p -> ((Folk)p.actor("wat")).hold(Stance.STAND));
      s.when("c2.wat=greer", in -> {
         in.act(p -> p.give(coat()));
         in.say("greer", "c2_greer", "ours");
         in.say("tess", "c2_tess", "quiet");
         in.act(p -> {
            p.leave("wat", "c2.camp.5", 1.0);
            p.leave("greer", "c2.camp.1", 0.9);
         });
      });
      s.when("c2.wat=town", in -> {
         in.say("greer", "c2_greer", "theirs");
         in.say("greer", "c2_greer", "off");
         in.say("tess", "c2_tess", "brave");
         in.act(p -> p.leave("greer", "c2.camp.1", 0.9));
         in.look("wat", "tess");
      });
      s.pause(70);
      s.done();
      s.add();
   }

   private static ItemStack coat() {
      ItemStack coat = new ItemStack(Items.LEATHER_CHESTPLATE);
      coat.set(DataComponents.ITEM_NAME, Component.literal("Grey riding coat"));
      coat.set(DataComponents.DYED_COLOR, new DyedItemColor(0x8E949B, false));
      coat.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("One of theirs. It fits as if somebody had measured you."))));
      coat.set(DataComponents.MAX_DAMAGE, 420);
      coat.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
         .add(Attributes.ARMOR, new AttributeModifier(com.huntercampaign.Campaign.id("grey_coat"), 7.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
         .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(com.huntercampaign.Campaign.id("grey_coat"), 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
         .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(com.huntercampaign.Campaign.id("grey_coat"), 0.03, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.CHEST).build());
      return coat;
   }

   // ---------------------------------------------------------------- 11. chimneys

   /** What the chapter has changed in Threescore: who lives there now. Called again whenever somebody comes home. */
   static void grown(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      Story story = Story.of(hunter);
      if (Spots.get(level, "town.square") == null) {
         return;
      }
      if (story.get("c2.wat").equals("town")) {
         Spots.Spot at = Spots.get(level, "town.founders");
         if (at != null) {
            People.make(level, "wat", new Spots.Spot(ground(level, at.at().add(1.3, 0.0, 0.7)), at.yaw() + 30.0F)).hold(Stance.GROUND).quiet(false);
         }
      }
      if (story.get("c2.bar").equals("town")) {
         Spots.Spot at = Spots.get(level, "town.inn");
         if (at != null) {
            People.make(level, "doorman", new Spots.Spot(ground(level, at.at().add(0.0, 0.0, 1.5)), at.yaw())).hold(Stance.STAND).quiet(false);
         }
      }
   }

   private static void home() {
      Scene s = Scene.of("c2_home").needs("town.square", "c2.green");
      s.act(p -> dark(p.hunter, 12, 70, 30)).pause(14);
      s.act(p -> {
         arrive(p, p.has("road.hill") ? "road.hill" : "town.square");
         People.leaves(p.level(), "plough");
         People.leaves(p.level(), "lace");
         if (p.story().get("c2.wat").equals("greer")) {
            People.leaves(p.level(), "wat");
         }
         int chimneys = 13 + (p.story().get("c2.wat").equals("town") ? 1 : 0) + (p.story().get("c2.bar").equals("town") ? 1 : 0);
         p.story().set("town.chimneys", String.valueOf(chimneys));
      });
      s.sky(12700L, 10, 12300L, 13300L).pause(80);
      s.free("tess");
      s.say("tess", "c2_tess", "chimneys");
      s.mark("square");
      s.act(p -> grown(p.hunter));
      s.near("town.square", 12.0);
      s.act(p -> grown(p.hunter));
      s.when("c2.bar=town", in -> says(in, "The door man", "c2_doorman", "come", 50));
      s.act(p -> {
         p.bring("osbert", "town.bellpost");
         ((Folk)p.actor("osbert")).hold(Stance.PALM);
      });
      s.aim("Talk to Osbert at the bell post").way("@osbert");
      s.until("to Osbert", p -> p.hunter.distanceTo(p.actor("osbert")) < 4.5);
      s.way().look("osbert", "hunter");
      s.talk("osbert", "c2_osbert", "c2.bell");
      s.aim("");
      s.say("tess", "c2_tess", "madder").pause(20);
      s.sky(18000L, 220, 17900L, 18600L);
      s.run("midnight", 320, p -> {
      }, p -> p.age > 230, p -> {
      });
      s.act(p -> p.bare(true));
      s.when("c2.wat=town", in -> in.act(p -> { // he sits beside them
         Vec3 side = Vec3.directionFromRotation(0.0F, p.hunter.getYRot() + 35.0F);
         Vec3 at = ground(p.level(), p.hunter.position().add(side.scale(2.2)));
         p.bring("wat", new Spots.Spot(at, p.hunter.getYRot() + 180.0F));
         ((Folk)p.actor("wat")).hold(Stance.STAND);
      }).pause(30));
      s.bell(0.42F);
      s.when("c2.wat=town", in -> in.act(p -> ((Folk)p.actor("wat")).hold(Stance.LOOK_UP)).pause(50).look("wat", "hunter").pause(70));
      s.when("c2.wat=greer", in -> in.act(Chapter2Scenes::lamps).pause(160));
      s.card("EMPTYFOLD", "END OF CHAPTER TWO").pause(90);
      s.act(p -> {
         p.bare(false);
         grown(p.hunter);
      });
      s.done();
      s.add();
   }

   /** A row of lamps along the edge of the land; the last one is carried low. */
   private static void lamps(Play p) {
      Vec3 look = Vec3.directionFromRotation(0.0F, p.hunter.getYRot()), side = new Vec3(-look.z, 0.0, look.x);
      glance(p.hunter, p.hunter.getEyePosition().add(look.scale(20.0)).add(0.0, 4.0, 0.0));
      for (int i = 0; i < 6; i++) {
         var lamp = EntityType.ITEM_DISPLAY.create(p.level());
         net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
         tag.put("item", new ItemStack(Items.LANTERN).save(p.level().registryAccess()));
         tag.putString("billboard", "center");
         net.minecraft.nbt.CompoundTag bright = new net.minecraft.nbt.CompoundTag();
         bright.putInt("sky", 15);
         bright.putInt("block", 15);
         tag.put("brightness", bright);
         tag.putInt("teleport_duration", 20);
         tag.putFloat("view_range", 4.0F);
         lamp.load(tag);
         Vec3 at = p.hunter.position().add(look.scale(34.0)).add(side.scale(i * 2.6 - 6.5)).add(0.0, i == 5 ? 8.6 : 9.4, 0.0);
         p.prop(lamp, at, 0.0F);
      }
   }
}
