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
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Choirmaster and his four voices on a server with both mods, in the log as "[choir check]":
 * bash hollowcrown/tools/test-game.sh runAshServer -Pchoir, and then once more with -Pkeep for the same world after a
 * restart in the middle of a fight. Never in a real game.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class ChoirCheck {
   private static final boolean ON = Boolean.getBoolean("hollowcrown.choircheck"), AGAIN = Boolean.getBoolean("hollowcrown.westgatecheck.again");
   /** Ticks a hunter alone needs on foot from the Choirmaster to voice 3, on to 2, 1 and 4, and back to him, a little more than ChoirWalk counts. */
   private static final int[] WAY = {150, 320, 370, 350, 300}, ORDER = {2, 1, 0, 3};
   private static volatile boolean done;
   private static ServerPlayer one, two, mortal;
   private static ServerLevel level;
   private static ValeSiteChoirSteps site;
   private static LordGround.Fight f;
   private static Mob lord;
   private static WaitCheck wait;
   private static int step, t, failed, voice, silentAt, rounds, leg, sung;
   private static final int[] heard = new int[4], cast = new int[4];
   private static float lost;
   private static double stray;
   private static long began;
   private static int bySpell, byBlade;
   private static float hardest;

   private ChoirCheck() {
   }

   @EventBusSubscriber(modid = HollowCrown.MODID, bus = EventBusSubscriber.Bus.MOD)
   static final class Register {
      private Register() {
      }

      @SubscribeEvent
      static void onRegister(RegisterGameTestsEvent event) {
         if (ON) {
            event.register(ChoirCheck.class);
         }
      }
   }

   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 2000000)
   @PrefixGameTestTemplate(false)
   public static void choirCheck(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (!done) {
            throw new GameTestAssertException("the Choir Steps' check has not finished");
         }
      });
   }

   private static void say(String line) {
      HollowCrown.LOG.info("[choir check] {}", line);
   }

   private static void check(boolean ok, String what) {
      failed += ok ? 0 : 1;
      say((ok ? "PASS " : "FAIL ") + what);
   }

   private static ServerPlayer hunter(String name) {
      ServerPlayer p = FakePlayerFactory.get(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      p.setGameMode(GameType.SURVIVAL);
      return p;
   }

   /** A hunter who can be hurt, unlike the other two: 100000 health, no armour. */
   private static ServerPlayer mortal() throws ReflectiveOperationException {
      ServerPlayer p = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.nameUUIDFromBytes("ChoirMortal".getBytes()), "ChoirMortal"), net.minecraft.server.level.ClientInformation.createDefault());
      p.connection = one.connection;
      var safe = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
      safe.setAccessible(true);
      safe.setInt(p, 0);
      p.setGameMode(GameType.SURVIVAL);
      p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100000);
      p.setHealth(100000);
      return p;
   }

   private static int base() {
      return Terrain.height(site.x, site.z);
   }

   private static void put(ServerPlayer p, double dx, double up, double dz) {
      p.moveTo(site.x + dx + 0.5, base() + up, site.z + dz + 0.5, 0, 0);
      p.setDeltaMovement(0, 0, 0);
   }

   private static void by(ServerPlayer p, double side) {
      p.moveTo(lord.getX() + side, lord.getY(), lord.getZ() + 1.5, 0, 0);
   }

   private static void at(ServerPlayer p, int voice) {
      Vec3 v = site.spot(voice);
      p.moveTo(v.x + 1.2, v.y, v.z, 0, 0);
   }

   /** What a blow of this hunter takes off him. */
   private static float blow(ServerPlayer p, float hard) {
      float before = lord.getHealth();
      lord.invulnerableTime = 0;
      lord.hurt(level.damageSources().playerAttack(p), hard);
      return before - lord.getHealth();
   }

   private static void strike(ServerPlayer p, int voice) {
      if (site.voice(voice) != null) {
         site.voice(voice).invulnerableTime = 0;
         site.voice(voice).hurt(level.damageSources().playerAttack(p), 50);
      }
   }

   /** Three blows in this and the next ticks: true when the third has been struck. */
   private static boolean silence(ServerPlayer p, int voice, int since) {
      at(p, voice);
      if (since % 10 == 0 && since < 30) {
         strike(p, voice);
      }
      return since >= 30;
   }

   /** Everything of the fight that stands in the world: him, and his voices. */
   private static List<Mob> all() {
      return level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(site.x - 80, 60, site.z - 80, site.x + 80, 160, site.z + 80), e -> e.isAlive() && e.getTags().stream().anyMatch(s -> s.startsWith(LordGround.TAG)));
   }

   private static void whole(String when) {
      check(site.singing() == 0 && f.things.isEmpty() && all().size() <= 1, when + ": no voice is left over, " + all().size() + " of the fight stand there");
   }

   private static List<ItemEntity> spoils(ServerPlayer p) {
      return level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(site.x - 60, 60, site.z - 60, site.x + 60, 160, site.z + 60), e -> p.getUUID().equals(e.getTarget()));
   }

   private static String names(List<ItemEntity> items) {
      return items.stream().map(e -> e.getItem().getCount() + " " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).getPath()).sorted().toList().toString();
   }

   private static void go() {
      step++;
      t = -1;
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
         HollowCrown.LOG.error("[choir check] FAIL crashed in step " + step, e);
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

   private static void start(ServerLevel world) throws ReflectiveOperationException {
      lift();
      level = world;
      site = (ValeSiteChoirSteps)Places.of("choir-steps");
      f = LordGround.fight(site);
      level.getServer().setDifficulty(Difficulty.NORMAL, true);
      level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
      for (int cx = -7; cx <= 7; cx++) {
         for (int cz = -7; cz <= 7; cz++) {
            level.setChunkForced((site.x >> 4) + cx, (site.z >> 4) + cz, true);
         }
      }
      one = hunter("ChoirOne");
      two = hunter("ChoirTwo");
      mortal = mortal();
      began = System.currentTimeMillis();
      step = AGAIN ? 100 : 0;
   }

   /** What strikes the hunter who can be hurt, and how hard: his song or his blade. */
   @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
   static void onHurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
      if (ON && event.getEntity() == mortal && event.getSource().getEntity() == lord) {
         bySpell += event.getSource().getDirectEntity() == null ? 1 : 0;
         byBlade += event.getSource().getDirectEntity() == lord ? 1 : 0;
         hardest = Math.max(hardest, event.getContainer().getOriginalDamage());
      }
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

   private static void risen(String when) {
      lord = f.body;
      if (lord != null && (lord.getHealth() != lord.getMaxHealth() || f.begun)) { // why it is not a whole one: who struck it, whom it hunts, who of the valley stands near
         when += " [health " + lord.getHealth() + " of " + lord.getMaxHealth() + ", begun " + f.begun + ", target " + lord.getTarget() + ", struck by " + lord.getLastDamageSource() + " " + lord.getLastHurtByMob()
               + ", near " + level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, lord.getBoundingBox().inflate(48), m -> m != lord).stream().map(m -> m.getType().toShortString() + m.getTags() + " " + (int)m.distanceTo(lord)).toList() + "]";
      }
      check(lord != null && lord.isAlive() && lord.getHealth() == lord.getMaxHealth() && !f.begun, when);
      if (lord == null) {
         done = true;
      }
   }

   private static void run() {
      switch (step) {
         case 0 -> {
            if (!ready()) {
               return;
            }
            put(one, ChoirBuild.LECTERN[0], ChoirBuild.LECTERN[1], ChoirBuild.LECTERN[2] - 1);
            level.players().add(one);
            go();
         }
         case 1 -> { // reading at the lectern
            if (t == 100) {
               risen("the Choirmaster has risen");
               if (done) {
                  return;
               }
               check(Math.hypot(lord.getX() - site.x + 9.5, lord.getZ() - site.z - 0.5) < 3 && Math.abs(lord.getY() - base() - ChoirBuild.PIT - 1) < 1.6, "he stands before the stage: " + lord.blockPosition().toShortString());
               check(Math.abs(lord.getMaxHealth() - 12000) < 1 && Math.abs(lord.getAttributeValue(Attributes.ATTACK_DAMAGE) - 150) < 0.1, "health and attack are the plan's: " + lord.getMaxHealth() + ", " + lord.getAttributeValue(Attributes.ATTACK_DAMAGE));
               check(level.getBlockState(new BlockPos(site.x + ChoirBuild.LECTERN[0], base() + ChoirBuild.LECTERN[1], site.z + ChoirBuild.LECTERN[2])).is(Blocks.LECTERN), "the lectern stands on the stage");
            } else if (t > 100 && t < 700) {
               stray = Math.max(stray, Math.hypot(lord.getX() - site.x + 9.5, lord.getZ() - site.z - 0.5));
            } else if (t == 700) {
               check(!f.begun && lord.getTarget() == null, "thirty seconds of reading on the stage wake nobody");
               check(stray < 4, String.format("he keeps to his stone: at most %.1f from it", stray));
               whole("before the fight");
               put(one, -10 + 40 + 16 + 14, 4, 0);
               check(blow(one, 50) == 0, "a blow from beyond the ground does nothing");
            } else if (t == 720) {
               check(!f.begun, "and wakes nobody");
               wait = new WaitCheck(level, site, one, ValeSiteChoirSteps.SIGHT, ChoirCheck::check);
               step = 50;
            }
         }
         case 50 -> { // who wakes him
            if (wait.run()) {
               if (failed > 0) {
                  done = true;
                  return;
               }
               risen("a new one has risen");
               put(one, -2, 1, 0);
               check(blow(one, 1000000) == 0, "the first blow, however hard, only wakes him");
               step = 1;
               go();
            }
         }
         case 2 -> { // all four sing
            put(one, -9, -1, 6);
            if (t == 20) {
               check(f.begun && site.singing() == 4 && f.things.size() == 4 && all().size() == 5, "four voices sing: " + site.singing());
               boolean apart = true, lit = true;
               double near = 99;
               for (int i = 0; i < 4; i++) {
                  lit &= site.voice(i).isCurrentlyGlowing() && site.voice(i).position().distanceTo(site.spot(i)) < 0.2;
                  for (int j = 0; j < i; j++) {
                     near = Math.min(near, site.spot(i).distanceTo(site.spot(j)));
                     apart &= Math.abs(site.spot(i).y - site.spot(j).y) >= 2;
                  }
               }
               check(apart && near > 20, String.format("each in another corner and at another height: no two nearer than %.1f", near));
               check(lit, "each stands in its spot and is seen from afar");
               lost = 0;
               stray = 0;
            } else if (t > 20 && t < 620) {
               lost += t % 5 == 0 ? blow(one, 5000) : 0;
               stray = Math.max(stray, Math.hypot(lord.getX() - site.x + 9.5, lord.getZ() - site.z - 0.5));
            } else if (t == 620) {
               check(lost == 0 && lord.getHealth() == lord.getMaxHealth(), "thirty seconds of blows take nothing off him while they sing");
               check(stray < 5, String.format("he keeps to his stone while they sing: at most %.1f from it", stray));
               check(site.heard[0] > 10 && site.heard[1] > 10 && site.heard[2] > 10 && site.heard[3] > 10, "every part is sung: " + java.util.Arrays.toString(site.heard));
               check(site.cast[0] > 1 && site.cast[1] > 1 && site.cast[2] > 1 && site.cast[3] > 1, "he has a spell from each: " + java.util.Arrays.toString(site.cast));
               voice = 0;
               go();
            }
         }
         case 3 -> { // each voice silenced alone: its part and its spell are gone, he is still shut
            if (t == 0) {
               Vec3 v = site.spot(voice);
               one.moveTo(v.x + 12, v.y, v.z, 0, 0);
            } else if (t == 10 || t == 20 || t == 30 || t == 40) {
               strike(one, voice);
            } else if (t == 50) {
               check(site.singing() == 4, "voice " + (voice + 1) + ": four blows from twelve blocks off do nothing");
               at(one, voice);
            } else if (t == 60 || t == 62 || t == 64 || t == 70) {
               strike(one, voice);
            } else if (t == 71) {
               check(site.voice(voice) != null, "two blows, and two that came too fast to count, do not silence it");
            } else if (t == 80) {
               strike(one, voice);
               check(site.voice(voice) == null && site.singing() == 3 && f.things.size() == 3, "the third does, and only this one");
               System.arraycopy(site.heard, 0, heard, 0, 4);
               System.arraycopy(site.cast, 0, cast, 0, 4);
               lost = 0;
            } else if (t > 80 && t < 80 + ValeSiteChoirSteps.QUIET - 5) {
               put(one, -9, -1, 6);
               lost += t % 10 == 0 ? blow(one, 5000) : 0;
            } else if (t == 80 + ValeSiteChoirSteps.QUIET - 5) {
               boolean others = true;
               for (int i = 0; i < 4; i++) {
                  others &= i == voice || site.heard[i] > heard[i] && site.cast[i] > cast[i];
               }
               check(site.singing() == 3 && site.heard[voice] == heard[voice] && site.cast[voice] == cast[voice], "its part and its spell are gone for nearly 40 seconds");
               check(others, "the other three go on");
               check(lost == 0, "and nothing hurts him yet");
            } else if (t == 80 + ValeSiteChoirSteps.QUIET + 3) {
               check(site.singing() == 4, "after 40 seconds it sings again");
               if (++voice < 4) {
                  t = -1;
               } else {
                  go();
               }
            }
         }
         case 4 -> { // all four, one hunter who can be hurt near him
            int which = t / 40;
            if (t == 0) {
               level.players().add(mortal);
               bySpell = byBlade = 0;
               hardest = 0;
            }
            if (which < 4) {
               put(mortal, -9, -1, -6);
               if (t % 40 == 0) {
                  check(blow(two, 50) == 0, "with " + (4 - which) + " singing he cannot be hurt");
               }
               silence(one, which, t % 40);
               silentAt = 141;
            } else if (t == 160) {
               put(one, 0, 2, 30);
               check(site.singing() == 0, "all four are silent");
               put(two, -8, -1, 0);
               lost = blow(two, 50);
               check(lost > 0, "now a blow counts: " + lost);
               System.arraycopy(site.cast, 0, cast, 0, 4);
            } else if (t < silentAt + ValeSiteChoirSteps.QUIET - 6) {
               // out on the floor, six blocks from his stone: he has to leave it
               put(mortal, -9, -1, -6);
               mortal.invulnerableTime = 0; // nobody ticks this hunter
               sung += site.singing();
               if (t % 100 == 0) {
                  say(String.format("   t %d: he %.1f %.1f %.1f, the hunter %.1f %.1f %.1f, his target %s, on his way %s, struck %d", t, lord.getX() - site.x, lord.getY() - base(), lord.getZ() - site.z, mortal.getX() - site.x, mortal.getY() - base(), mortal.getZ() - site.z,
                        lord.getTarget() == null ? "nobody" : lord.getTarget().getName().getString(), !lord.getNavigation().isDone(), byBlade));
               }
            } else if (t == silentAt + ValeSiteChoirSteps.QUIET - 6) {
               check(sung == 0 && java.util.Arrays.equals(cast, site.cast), "nobody sings and he has no spell for 40 seconds");
               check(byBlade > 0, "he leaves his stone and strikes with his blade: " + byBlade + " times, at most " + hardest);
               check(blow(one, 50) > 0, "up to the end of them he can be hurt");
            } else if (t == silentAt + ValeSiteChoirSteps.QUIET + 4) {
               check(site.singing() == 4 && f.things.size() == 4 && all().size() == 5, "then all four sing again");
               check(blow(one, 50) == 0, "and he is shut again");
               java.util.Arrays.fill(site.hits, 0);
               bySpell = 0;
               hardest = 0;
            } else if (t > silentAt + ValeSiteChoirSteps.QUIET + 4 && t < silentAt + ValeSiteChoirSteps.QUIET + 1200) {
               put(mortal, -9, ChoirBuild.PIT + 1, -6); // stands still and dodges nothing
               mortal.setOnGround(true);
               mortal.invulnerableTime = 0;
            } else if (t == silentAt + ValeSiteChoirSteps.QUIET + 1200) {
               check(site.hits[0] > 0 && site.hits[1] > 0 && site.hits[2] > 0 && site.hits[3] > 0, "each of the four spells strikes whoever stands still: " + java.util.Arrays.toString(site.hits));
               check(bySpell > 0 && hardest > 60 && hardest < 130, "as hard as meant, before the System's own rules for levels: at most " + hardest + ", " + bySpell + " times");
               check(Math.hypot(lord.getX() - site.x + 9.5, lord.getZ() - site.z - 0.5) < 5, "he is back at his stone");
               level.players().remove(mortal);
               level.players().add(two);
               go();
            }
         }
         case 5 -> { // two hunters part the round between them
            if (t == 20) {
               check(Math.abs(lord.getMaxHealth() - 19200) < 1, "a second hunter makes six tenths more health: " + lord.getMaxHealth());
            } else if (t >= 40 && t < 80) {
               silence(one, 0, t - 40);
               silence(two, 2, t - 40);
            } else if (t >= 80 && t < 120) {
               silence(one, 3, t - 80);
               silence(two, 1, t - 80);
            } else if (t == 120) {
               by(one, 2);
               by(two, -2);
               check(blow(one, 50) > 0 && blow(two, 50) > 0, "two hunters, two voices each: both can hurt him");
               lord.setHealth(1);
               blow(one, 50);
               check(!lord.isAlive(), "he falls");
               check(site.singing() == 0 && f.things.isEmpty() && all().isEmpty(), "won: nobody of his is left");
               long away = LordGround.away(level, site);
               check(away > 71900 && away <= 72000, "he is away for " + away + " ticks");
               check(Explored.beaten(one, "choirmaster") && Explored.beaten(two, "choirmaster"), "it counts for both");
               List<ItemEntity> a = spoils(one), b = spoils(two);
               check(has(a, "reward_box") && has(b, "reward_box") && a.size() >= 5 && b.size() >= 5, "each has a first win's spoils of their own: " + names(a) + " " + names(b));
               a.forEach(Entity::discard);
               b.forEach(Entity::discard);
               level.players().remove(two);
            } else if (t == 300) {
               check(f.body == null && site.singing() == 0 && all().isEmpty(), "while he is away nobody stands there or sings");
               LordGround.State.of(level, site.area).back(site.name, 0);
               put(one, 0, 2, 44);
               go();
            }
         }
         case 6 -> { // one hunter alone, on foot: the round, then blows until the voices sing again, and round again
            if (t == 60) {
               risen("back again, whole, for one hunter");
               if (done) {
                  return;
               }
               check(Math.abs(lord.getMaxHealth() - 12000) < 1, "with the health for one");
               by(one, 2);
               blow(one, 50);
               rounds = 0;
               leg = 0;
               silentAt = t;
            } else if (t > 60 && lord.isAlive()) {
               int since = t - silentAt - WAY[Math.min(leg, 4)];
               if (leg < 4) { // on the way for as long as the way takes, then three blows
                  if (since < 0) {
                     put(one, 0, 2, 44);
                  } else if (silence(one, ORDER[leg], since)) {
                     leg++;
                     silentAt = t;
                     if (leg == 4) {
                        rounds++;
                        check(site.singing() == 0, "round " + rounds + ": one hunter alone has silenced all four");
                     }
                  }
               } else if (since >= 0) {
                  if (site.singing() > 0) {
                     say(String.format("   the voices sing again, he has %.0f left", lord.getHealth()));
                     leg = 0;
                     silentAt = t;
                  } else if (t % 12 == 0) { // a blow of 300 a little over half a second apart
                     by(one, 2);
                     float before = lord.getHealth();
                     if (blow(one, 50) > 0 && lord.isAlive()) {
                        lord.setHealth(Math.max(1, before - 300));
                        blow(one, 1);
                     }
                  }
               }
               if (t > 12000) {
                  check(false, String.format("one hunter alone has not won in ten minutes: %.0f left", lord.getHealth()));
                  done = true;
               }
            } else if (t > 60) {
               check(true, "one hunter alone won in " + (t - 60) / 20 + " s and " + rounds + " rounds");
               List<ItemEntity> a = spoils(one);
               check(!has(a, "reward_box") && a.size() == 2, "a second win pays less: " + names(a));
               a.forEach(Entity::discard);
               whole("after the second win");
               LordGround.State.of(level, site.area).back(site.name, 0);
               put(one, 0, 2, 44);
               go();
            }
         }
         case 7 -> { // everybody leaves with two voices silent
            if (t == 100) {
               risen("and once more");
               by(one, 2);
               blow(one, 50);
            } else if (t >= 120 && t < 160) {
               silence(one, 0, t - 120);
            } else if (t >= 160 && t < 200) {
               silence(one, 3, t - 160);
            } else if (t == 200) {
               check(site.singing() == 2, "two silent, two sing");
               put(one, 0, 2, 90);
            } else if (t == 200 + LordGround.ALONE + 40) {
               check(f.body != lord && lord.isRemoved(), "everybody gone: the fight is over");
               whole("everybody gone");
               put(one, 0, 2, 44);
            } else if (t == 200 + LordGround.ALONE + 140) {
               risen("and a whole one waits");
               go();
            }
         }
         case 8 -> { // the hunter dies with all silent
            if (t == 1) {
               by(one, 2);
               blow(one, 50);
            } else if (t >= 20 && t < 180) {
               silence(one, (t - 20) / 40, (t - 20) % 40);
            } else if (t == 180) {
               by(one, 2);
               check(site.singing() == 0 && blow(one, 50) > 0, "all silent before a defeat");
               one.setHealth(0);
            } else if (t == 180 + LordGround.ALONE + 40) {
               check(lord.isRemoved(), "lost: he waits anew");
               whole("after a defeat");
               one.setHealth(one.getMaxHealth());
               one.deathTime = 0;
               go();
            }
         }
         case 9 -> { // the guards, and that the voices' own rule leaves them alone
            put(one, 0, 2, 44);
            if (t == 20) {
               for (int[] at : new int[][] {{20, 11, 10}, {-24, 2, 17}, {-26, ChoirBuild.LOW + 1, 0}}) {
                  put(one, at[0], at[1], at[2]);
                  WasteHostiles.visit(level, one);
               }
            } else if (t == 60) {
               for (WasteHostiles.Company c : WasteHostiles.COMPANIES) {
                  if (c.site().equals(site.name)) {
                     List<Entity> up = WasteHostiles.standing(level, c);
                     check(up.size() == c.mobs().length && (!c.below() || up.stream().allMatch(e -> e.getY() < base() - 4)), "company " + (c.id() & 63) + (c.below() ? " below: " : " above: ") + up.size() + " of " + c.mobs().length);
                     if (!up.isEmpty() && up.get(0) instanceof Mob guard) {
                        float before = guard.getHealth();
                        guard.hurt(level.damageSources().playerAttack(one), 5);
                        check(guard.getHealth() < before, "one of them can be hurt");
                     }
                  }
               }
               go();
            }
         }
         case 10 -> { // the server stops in the middle of a fight, for the second run
            if (t == 60) {
               risen("whole for the last fight");
               by(one, 2);
               blow(one, 50);
            } else if (t >= 80 && t < 120) {
               silence(one, 1, t - 80);
            } else if (t == 120) {
               check(site.singing() == 3 && all().size() == 4, "left singing with one silent for the restart");
               level.getServer().saveEverything(true, true, true);
               done = true;
            }
         }
         case 100 -> { // after a restart: nobody is near yet
            if (!ready()) {
               return;
            }
            check(all().isEmpty(), "after the restart nobody of the broken off fight is there: " + all().size());
            put(one, 0, 2, 120);
            level.players().add(one);
            go();
         }
         case 101 -> {
            if (t == 60) {
               risen("a whole one waits as soon as somebody comes near");
               whole("after the restart");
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
