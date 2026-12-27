package com.hollowcrown;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Gate Sergeant and his portcullis on a server with both mods, in the log as "[westgate check]":
 * bash hollowcrown/tools/test-game.sh runAshServer -Pwestgate, and then once more with -Pkeep for the same world after a
 * restart in the middle of a fight. Never in a real game.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class WestgateCheck {
   private static final boolean ON = Boolean.getBoolean("hollowcrown.westgatecheck"), AGAIN = Boolean.getBoolean("hollowcrown.westgatecheck.again");
   private static volatile boolean done;
   private static ServerPlayer one, two;
   private static ServerLevel level;
   private static ValeSiteWestgate site;
   private static LordGround.Fight f;
   private static Mob lord, sheep;
   private static WaitCheck waits;
   private static int step, t, failed, seenDown, wait;
   private static float was;
   private static long began;
   private static boolean caught;
   private static double stray;

   private WestgateCheck() {
   }

   @EventBusSubscriber(modid = HollowCrown.MODID, bus = EventBusSubscriber.Bus.MOD)
   static final class Register {
      private Register() {
      }

      @SubscribeEvent
      static void onRegister(RegisterGameTestsEvent event) {
         if (ON) {
            event.register(WestgateCheck.class);
         }
      }
   }

   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 2000000)
   @PrefixGameTestTemplate(false)
   public static void westgateCheck(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (!done) {
            throw new GameTestAssertException("the Westgate's check has not finished");
         }
      });
   }

   private static void say(String line) {
      HollowCrown.LOG.info("[westgate check] {}", line);
   }

   private static void check(boolean ok, String what) {
      failed += ok ? 0 : 1;
      say((ok ? "PASS " : "FAIL ") + what);
   }

   private static ServerPlayer hunter(String name) {
      ServerPlayer p = FakePlayerFactory.get(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      p.setGameMode(GameType.SURVIVAL);
      p.setInvulnerable(true);
      return p;
   }

   /** Stands a hunter there, dx and dz from the middle, `up` over its ground. */
   private static void put(ServerPlayer p, double dx, double up, double dz) {
      p.moveTo(site.x + dx + 0.5, Terrain.height(site.x, site.z) + up, site.z + dz + 0.5, 0, 0);
      p.setDeltaMovement(0, 0, 0);
   }

   private static void by(ServerPlayer p, double side) {
      p.moveTo(lord.getX() + side, lord.getY(), lord.getZ() + 1.5, 0, 0);
   }

   /** What a blow of this hunter takes off him. */
   private static float blow(ServerPlayer p) {
      float before = lord.getHealth();
      lord.invulnerableTime = 0;
      lord.hurt(level.damageSources().playerAttack(p), 50);
      return before - lord.getHealth();
   }

   private static boolean bars(int down) {
      int y = Terrain.height(site.x, site.z) + ValeSiteWestgate.FOOT;
      for (int h = 0; h < 2 * ValeSiteWestgate.ROWS; h++) {
         for (int dz = ValeSiteWestgate.NORTH; dz <= ValeSiteWestgate.SOUTH; dz++) {
            boolean iron = h >= ValeSiteWestgate.ROWS - down && h < 2 * ValeSiteWestgate.ROWS - down;
            var s = level.getBlockState(new BlockPos(site.x + ValeSiteWestgate.LINE, y + h, site.z + dz));
            if (iron ? !s.is(Blocks.IRON_BARS) : !s.isAir()) {
               return false;
            }
         }
      }
      return true;
   }

   private static boolean turn(ServerPlayer p, int winch) {
      int[] w = ValeSiteWestgate.WINCHES[winch];
      BlockPos at = new BlockPos(site.x + w[0], Terrain.height(site.x, site.z) + w[1], site.z + w[2]);
      return site.used(level, p, at, level.getBlockState(at)) && level.getBlockState(at).is(Blocks.STRIPPED_DARK_OAK_LOG);
   }

   private static int archers() {
      return (int)f.things.stream().filter(e -> e.isAlive() && e.getTags().contains(LordGround.TAG + "archer")).count();
   }

   private static List<ItemEntity> spoils(ServerPlayer p) {
      return level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(site.x - 60, 60, site.z - 60, site.x + 60, 160, site.z + 60), e -> p.getUUID().equals(e.getTarget()));
   }

   private static String names(List<ItemEntity> items) {
      return items.stream().map(e -> e.getItem().getCount() + " " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).getPath()).sorted().toList().toString();
   }

   private static void where(String when) {
      say(String.format("   %s: he %.1f %.1f %.1f, hunter %.1f %.1f %.1f, health %.0f, portcullis %d, called %s", when, lord.getX() - site.x, lord.getY() - Terrain.height(site.x, site.z), lord.getZ() - site.z,
            one.getX() - site.x, one.getY() - Terrain.height(site.x, site.z), one.getZ() - site.z, lord.getHealth(), site.down(), site.called()));
   }

   private static void go() {
      step++;
      t = -1;
      wait = 0;
   }

   @SubscribeEvent
   static void onTick(ServerTickEvent.Post event) {
      if (!ON || done) {
         return;
      }
      try {
         if (level == null) {
            start(event.getServer().overworld());
         }
         run();
         t++;
      } catch (Throwable e) {
         HollowCrown.LOG.error("[westgate check] FAIL crashed in step " + step, e);
         failed++;
         done = true;
      }
      if (done) {
         say(failed == 0 ? "ended, all passed" : "ended, failed: " + failed);
      }
   }

   /** The pack lifts the game's limit of 1024 health; a bare server has to be told. */
   private static void lift() {
      try {
         for (var field : net.minecraft.world.entity.ai.attributes.RangedAttribute.class.getDeclaredFields()) {
            field.setAccessible(true);
            if (field.getType() == double.class && field.getDouble(Attributes.MAX_HEALTH.value()) == 1024) {
               field.setDouble(Attributes.MAX_HEALTH.value(), 1000000);
            }
         }
      } catch (ReflectiveOperationException e) {
         check(false, "the limit of health could not be lifted: " + e);
      }
   }

   private static void start(ServerLevel world) {
      lift();
      level = world;
      site = (ValeSiteWestgate)Places.of("westgate");
      f = LordGround.fight(site);
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
      for (int cx = -7; cx <= 7; cx++) {
         for (int cz = -7; cz <= 7; cz++) {
            level.setChunkForced((site.x >> 4) + cx, (site.z >> 4) + cz, true);
         }
      }
      one = hunter("WestgateOne");
      two = hunter("WestgateTwo");
      began = System.currentTimeMillis();
      step = AGAIN ? 100 : 0;
   }

   /** True once the land is awake round the gate; the server's ticks run faster than its chunks load. */
   private static boolean ready() {
      for (int dx = -64; dx <= 64; dx += 16) {
         for (int dz = -64; dz <= 64; dz += 16) {
            if (!level.isPositionEntityTicking(new BlockPos(site.x + dx, 100, site.z + dz))) {
               if (System.currentTimeMillis() - began > 180000) {
                  check(false, "the land did not come awake in three minutes");
                  done = true;
               }
               return false;
            }
         }
      }
      return true;
   }

   private static void run() {
      switch (step) {
         case 0 -> {
            if (!ready()) {
               return;
            }
            check(bars(0) && site.up(level), "the portcullis hangs in its slot in a new world");
            put(one, -22, -3, -2);
            level.players().add(one);
            go();
         }
         case 1 -> { // reading in the arch
            if (t == 100) {
               lord = f.body;
               check(lord != null && lord.isAlive(), "the Sergeant has risen");
               if (lord == null) {
                  done = true;
                  return;
               }
               check(Math.hypot(lord.getX() - site.x + 9.5, lord.getZ() - site.z + 3.5) < 4 && lord.getY() < Terrain.height(site.x, site.z) + 2, "he stands behind his gate, on the ground: " + lord.blockPosition().toShortString());
               check(Math.abs(lord.getMaxHealth() - 12000) < 1 && Math.abs(lord.getAttributeValue(Attributes.ATTACK_DAMAGE) - 150) < 0.1, "health and attack are the plan's: " + lord.getMaxHealth() + ", " + lord.getAttributeValue(Attributes.ATTACK_DAMAGE));
               check(level.getBlockState(new BlockPos(site.x + WestgateBuild.LECTERN[0], Terrain.height(site.x, site.z) + WestgateBuild.LECTERN[1], site.z + WestgateBuild.LECTERN[2])).is(Blocks.LECTERN), "the lectern stands in the arch");
            } else if (t > 100 && t < 500) {
               stray = Math.max(stray, Math.hypot(lord.getX() - site.x + 9.5, lord.getZ() - site.z + 3.5));
            } else if (t == 500) {
               check(!f.begun && lord.getTarget() == null, "twenty seconds of reading in the arch wake nobody");
               check(stray < 6.5, String.format("he keeps to his post: at most %.1f from it", stray));
               put(one, -42 - 16 - 6, -3, -4);
               blow(one);
               check(lord.getHealth() == lord.getMaxHealth(), "a blow from beyond the ground does nothing");
               waits = new WaitCheck(level, site, one, ValeSiteWestgate.WAKES, WestgateCheck::check);
               step = 50;
            }
         }
         case 50 -> { // who wakes him
            if (waits.run()) {
               if (failed > 0) {
                  done = true;
                  return;
               }
               lord = f.body;
               by(one, 2.5);
               check(blow(one) > 0, "a blow beside him counts");
               step = 1;
               go();
            }
         }
         case 2 -> { // close to him nobody hangs back
            by(one, 2.5);
            if (seenDown == 0 && (site.called() || site.down() > 0) || t % 60 == 0) {
               where("t " + t + (site.called() ? " CALLED" : ""));
            }
            seenDown += site.called() || site.down() > 0 ? 1 : 0;
            if (t == 300) {
               check(f.begun && seenDown == 0, "fifteen seconds with the only hunter beside him: he does not call");
               level.players().add(two);
               put(two, -34, -3, -4);
               go();
            }
         }
         case 3 -> { // one beside him, one hangs back
            by(one, 2.5);
            put(two, -34, -3, -4);
            if (t % 10 == 0 && t <= 80) {
               say(String.format("   t %d: he stands at %.2f, %.2f, portcullis %d", t, lord.getX() - site.x, lord.getZ() - site.z, site.down()));
            }
            if (t == 20) {
               check(Math.abs(lord.getMaxHealth() - 19200) < 1, "a second hunter makes six tenths more health: " + lord.getMaxHealth());
               check(site.called(), "he calls because one hangs back");
               sheep = EntityType.SHEEP.create(level);
               sheep.setNoAi(true);
               sheep.moveTo(site.x - 17.5, Terrain.height(site.x, site.z) + ValeSiteWestgate.FOOT, site.z - 3.5);
               level.addFreshEntity(sheep);
            } else if (t == 80) {
               check(site.down() == 5 && bars(5), "the portcullis is down, block for block");
               check(!sheep.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(new BlockPos(site.x - 18, sheep.getBlockY(), site.z - 4))), "whoever stood under it was put to one side");
               sheep.discard();
               check(lord.getX() > site.x - 17, String.format("he is on his own side: %.2f, %.2f, %.2f from the middle", lord.getX() - site.x, lord.getY() - Terrain.height(site.x, site.z), lord.getZ() - site.z));
               check(blow(two) == 0, "from outside no blow reaches him");
               check(blow(one) > 0, "from his own side one does");
               check(archers() == 2, "two archers on the gate: " + archers());
               put(two, -20, 3, -9);
               check(turn(two, 0), "the northern winch can be turned");
            } else if (t == 110) {
               check(site.down() == 2 && bars(2), "one winch lifts it three blocks, enough to walk under");
               put(two, -34, -3, -4);
               check(blow(two) > 0, "and blows get through");
            } else if (t == 80 + ValeSiteWestgate.HOLDS + 30) {
               check(site.down() == 5 && bars(5), "one winch alone slips again");
               turn(one, 1);
               turn(two, 0);
            } else if (t == 80 + ValeSiteWestgate.HOLDS + 70) {
               check(site.down() == 0 && bars(0), "both winches raise it whole");
               go();
            }
         }
         case 4 -> { // up on the tower
            put(one, -21, 15, -11);
            if (t == 5) {
               check(blow(one) == 0, "from the tower's top no blow reaches him");
               level.players().remove(two);
               lord.setHealth(lord.getMaxHealth() * 0.66F);
               go();
            }
         }
         case 5 -> { // he calls at two thirds, whoever is near
            by(one, 2.5);
            if (t == 120) {
               check(site.down() == 5 && bars(5), "at two thirds of his health it falls even with everybody beside him");
               was = lord.getHealth();
               put(one, -34, -3, -4);
               go();
            }
         }
         case 6 -> { // alone and shut out, doing nothing
            put(one, -34, -3, -4);
            if (t == 500) {
               float back = (lord.getHealth() - was) / lord.getMaxHealth();
               check(back > 0.03 && back < 0.056, String.format("he gets a little breath back while nobody is with him: %.3f", back));
               check(lord.getX() > site.x - 18 && site.down() == 5, "and stays behind it");
            } else if (t == 740) {
               check(site.down() == 0 && bars(0), "it comes up by itself: nobody is shut out for good");
               lord.setHealth(lord.getMaxHealth() * 0.3F);
               go();
            }
         }
         case 7 -> { // the second call, then the end, with the portcullis down
            by(one, 2.5);
            if (t == 90) {
               check(site.down() == 5, "at one third he calls again");
               level.players().add(two);
               put(two, -34, -3, -4);
               lord.setHealth(1);
               blow(one);
               check(!lord.isAlive(), "he falls");
               check(bars(0), "won: the portcullis is up at once");
               check(archers() == 0 && f.things.isEmpty(), "his archers are gone");
               long away = LordGround.away(level, site);
               check(away > 71900 && away <= 72000, "he is away for " + away + " ticks");
               check(Explored.beaten(one, "gate-sergeant") && Explored.beaten(two, "gate-sergeant"), "it counts for both, also for who stood outside");
               List<ItemEntity> a = spoils(one), b = spoils(two);
               check(has(a, "reward_box") && has(b, "reward_box") && a.size() >= 5 && b.size() >= 5, "each has a first win's spoils of their own: " + names(a) + " " + names(b));
               a.forEach(Entity::discard);
               b.forEach(Entity::discard);
               level.players().remove(two);
            } else if (t == 200) {
               check(f.body == null, "while he is away nobody stands there");
               LordGround.State.of(level, site.area).back(site.name, 0);
               put(one, 0, 2, -40);
               go();
            }
         }
         case 8 -> { // the whole fight alone: strikes when it can, walks to a winch when shut out
            if (t == 60) {
               lord = f.body;
               check(lord != null && lord.getHealth() == lord.getMaxHealth() && Math.abs(lord.getMaxHealth() - 12000) < 1, "back again, whole, for one hunter");
               if (lord == null) {
                  done = true;
                  return;
               }
               seenDown = 0;
            } else if (t > 60 && lord.isAlive()) {
               if (t % 400 == 0) {
                  where("t " + t + " caught " + caught + " wait " + wait);
               }
               if (site.called()) {
                  caught = true; // outside every time it falls, and stays there until it is up
                  wait = 0;
                  put(one, -30, -3, -4);
               } else if (caught) {
                  wait++;
                  if (wait == 180) { // nine seconds: round to the tower and up its stair
                     check(site.down() == 5 && blow(one) == 0, "shut out, his blows do nothing");
                     turn(one, 0);
                  } else if (wait == 400) { // eleven more: down again and up on the stump
                     turn(one, 1);
                  } else if (wait == 440) {
                     seenDown += site.down() == 0 ? 1 : 0;
                     caught = false;
                  }
               } else {
                  by(one, 2.5);
                  if (t % 10 == 0) {
                     lord.setHealth(Math.max(1, lord.getHealth() - 100));
                     blow(one);
                  }
               }
               if (t > 12000) {
                  check(false, String.format("one hunter alone has not won in ten minutes: %.0f left", lord.getHealth()));
                  done = true;
               }
            } else if (t > 60) {
               check(seenDown >= 2, "one hunter alone, shut out every time, won in " + (t - 60) / 20 + " s and raised it alone " + seenDown + " times");
               check(bars(0), "the portcullis is up");
               List<ItemEntity> a = spoils(one);
               check(!has(a, "reward_box") && a.size() == 2, "a second win pays less: " + names(a));
               a.forEach(Entity::discard);
               LordGround.State.of(level, site.area).back(site.name, 0);
               put(one, 0, 2, -40);
               go();
            }
         }
         case 9 -> { // everybody leaves while it is down
            if (t == 100) {
               lord = f.body;
               by(one, 2.5);
               blow(one);
               lord.setHealth(lord.getMaxHealth() * 0.6F);
            } else if (t > 100 && t < 190) {
               by(one, 2.5);
            } else if (t == 190) {
               check(site.down() == 5, "down once more");
               put(one, 0, 2, -90);
            } else if (t == 190 + LordGround.ALONE + 40) {
               check(bars(0) && f.body != lord && lord.isRemoved(), "everybody gone: he is gone and it is up");
               put(one, 0, 2, -40);
            } else if (t == 190 + LordGround.ALONE + 140) {
               lord = f.body;
               check(lord != null && lord.getHealth() == lord.getMaxHealth(), "and a whole one waits");
               go();
            }
         }
         case 10 -> { // the hunter dies
            if (t == 1) {
               by(one, 2.5);
               blow(one);
               lord.setHealth(lord.getMaxHealth() * 0.6F);
            } else if (t < 90) {
               by(one, 2.5);
            } else if (t == 90) {
               check(site.down() == 5, "down before a defeat");
               one.setHealth(0);
            } else if (t == 90 + LordGround.ALONE + 40) {
               check(bars(0) && lord.isRemoved(), "lost: it is up again and he waits anew");
               one.setHealth(one.getMaxHealth());
               one.deathTime = 0;
               go();
            }
         }
         case 11 -> { // the guards
            put(one, 0, 2, -40);
            if (t == 20) {
               WasteHostiles.visit(level, one);
            } else if (t == 40) {
               for (WasteHostiles.Company c : WasteHostiles.COMPANIES) {
                  if (c.site().equals(site.name) && !c.below()) {
                     int n = WasteHostiles.standing(level, c).size();
                     check(n == c.mobs().length, "company " + (c.id() & 63) + " above: " + n + " of " + c.mobs().length);
                  }
               }
               put(one, 22, -6, -25);
               WasteHostiles.visit(level, one);
            } else if (t == 60) {
               for (WasteHostiles.Company c : WasteHostiles.COMPANIES) {
                  if (c.site().equals(site.name) && c.below()) {
                     List<Entity> up = WasteHostiles.standing(level, c);
                     check(up.size() == c.mobs().length && up.stream().allMatch(e -> e.getY() < Terrain.height(site.x, site.z) - 4), "company " + (c.id() & 63) + " below: " + up.size() + " of " + c.mobs().length);
                  }
               }
               go();
            }
         }
         case 12 -> { // the server stops in the middle of a fight, for the second run
            if (t == 60) {
               lord = f.body;
               by(one, 2.5);
               blow(one);
               lord.setHealth(lord.getMaxHealth() * 0.6F);
            } else if (t > 60 && t < 150) {
               by(one, 2.5);
            } else if (t == 150) {
               check(site.down() == 5 && bars(5), "left lying down for the restart");
               level.getServer().saveEverything(true, true, true);
               done = true;
            }
         }
         case 100 -> { // after a restart: nobody is near yet
            if (!ready()) {
               return;
            }
            check(bars(5), "saved with the world as it was in the middle of the fight");
            put(one, 0, 2, -120);
            level.players().add(one);
            go();
         }
         case 101 -> {
            if (t == 60) {
               check(bars(0), "after the restart it is up as soon as somebody comes near");
               lord = f.body;
               check(lord != null && lord.getHealth() == lord.getMaxHealth() && !f.begun, "and a whole one waits");
               check(level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(site.x - 60, 60, site.z - 60, site.x + 60, 160, site.z + 60), e -> e.getTags().stream().anyMatch(s -> s.startsWith(LordGround.TAG))).size() == 1,
                     "nobody of the broken off fight is left over");
               done = true;
            }
         }
         default -> done = true;
      }
   }

   private static boolean has(List<ItemEntity> items, String what) {
      return items.stream().anyMatch(e -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).getPath().equals(what));
   }
}
