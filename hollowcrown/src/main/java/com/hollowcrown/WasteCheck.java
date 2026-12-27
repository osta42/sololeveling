package com.hollowcrown;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A check of the Greywaste's creatures in a running world, in the log as "[waste check]" (about three minutes): every
 * company is raised by a hunter at its place, stands free, dies and stays gone; the land's life and elites keep to
 * their lands and off camps; the roaming boss walks its round, is brought back when it strays, comes to its ring when
 * called, and stays away once it falls. Only with -Dhollowcrown.wastecheck=true:
 * JAVA_TOOL_OPTIONS=-Dhollowcrown.wastecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none
 * It also runs in an ordinary world, with the player who is in it, and closes the game at the end. So the pack's own monsters can be tried:
 * JAVA_TOOL_OPTIONS=-Dhollowcrown.wastecheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Pviews=hollowcrown/tools/waste-check-view.txt -Pwait=9999999 -Prd=12
 * (:hollowcrown:runShotsClient without -Prd: the mod alone).
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class WasteCheck {
   private static final boolean ON = Boolean.getBoolean("hollowcrown.wastecheck"), LATE = Boolean.getBoolean("hollowcrown.wastecheck.late");
   private static volatile boolean done;
   private static ServerPlayer hunter;
   private static int failed;

   /** What is being checked and for how many ticks. */
   private static int part, t, whole, gone, free, quiet;
   private static double along, far;
   /** When the wait for the land round the hunter began, in milliseconds; 0 while there is none. */
   private static long since;
   /** In an ordinary world: ticks its player has been there. The picture run puts them at its view first. */
   private static boolean real;
   private static int settled;
   private static final Map<Entity, Double> STOOD = new HashMap<>();

   private WasteCheck() {
   }

   @EventBusSubscriber(modid = HollowCrown.MODID, bus = EventBusSubscriber.Bus.MOD)
   static final class Register {
      private Register() {
      }

      @SubscribeEvent
      static void onRegister(RegisterGameTestsEvent event) {
         if (ON) {
            event.register(WasteCheck.class);
         }
      }
   }

   /** Keeps the test server up until the check has ended, and lends it a hunter the game knows. */
   @SuppressWarnings("removal")
   @GameTest(templateNamespace = HollowCrown.MODID, template = "proof", timeoutTicks = 2000000)
   @PrefixGameTestTemplate(false)
   public static void wasteCheck(GameTestHelper helper) {
      var players = helper.getLevel().getServer().getPlayerList();
      players.setViewDistance(4);
      players.setSimulationDistance(4);
      if (net.neoforged.fml.ModList.get().isLoaded("solo_leveling")) {
         // its messages cannot be sent to the test's own kind of player, so another kind stands in and the land is held awake
         ServerLevel level = helper.getLevel().getServer().overworld();
         hunter = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("waste-check".getBytes()), "WasteCheck"));
         level.players().add(hunter);
         for (int cx = -6; cx <= 9 && Places.WITH_SAMPLE; cx++) {
            for (int cz = -6; cz <= 6; cz++) {
               level.setChunkForced((Places.SAMPLE.x() >> 4) + cx, (Places.SAMPLE.z() >> 4) + cz, true);
            }
         }
      } else {
         hunter = helper.makeMockServerPlayerInLevel();
      }
      hunter.setGameMode(GameType.CREATIVE); // nothing hunts it, so what is seen is what they do by themselves
      helper.succeedWhen(() -> {
         if (!done) {
            throw new GameTestAssertException("the waste check has not finished");
         }
      });
   }

   private static void say(String line) {
      HollowCrown.LOG.info("[waste check] {}", line);
   }

   private static void check(boolean ok, String what) {
      failed += ok ? 0 : 1;
      say((ok ? "PASS " : "FAIL ") + what);
   }

   @SubscribeEvent
   static void onTick(ServerTickEvent.Post event) {
      if (!ON || done || hunter == null && !join(event.getServer())) {
         return;
      }
      ServerLevel level = event.getServer().overworld();
      if (t == 10 && part > 0 && !awake(level)) {
         return;
      }
      try {
         int companies = WasteHostiles.COMPANIES.size();
         if (LATE) {
            late(level);
         } else if (part == 0) {
            event.getServer().setDifficulty(Difficulty.NORMAL, true);
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, event.getServer());
            missing();
            plan();
            if (Boolean.getBoolean("hollowcrown.wastecheck.wanderer")) {
               part = companies + 8; // only the last part, the wanderer
            }
            if (Places.WITH_SAMPLE) {
               part = companies + 20; // only the frame of a Lord's ground
            }
            next();
         } else if (part == companies + 21) {
            if (WasteSiteSampleGround.CAPTAIN && first != null && WasteSiteSampleGround.won) {
               yard(level);
            } else if (WasteSiteSampleGround.CAPTAIN) {
               captain(level);
            } else {
               lord(level);
            }
         } else if (part <= companies) {
            company(level, WasteHostiles.COMPANIES.get(part - 1));
         } else if (part == companies + 1) {
            if (t == 0) {
               int wait = (int) WasteHostiles.COMPANIES.stream().filter(WasteCheck::waits).count(), rise = companies - wait;
               check(whole == rise, whole + " of " + rise + " companies whole");
               check(free == rise, free + " of " + rise + " stood free and stayed where they were put");
               check(gone == rise, gone + " of " + rise + " died once and stayed gone");
               if (wait > 0) {
                  check(quiet == wait, quiet + " of " + wait + " that do not rise by themselves stayed down on a visit");
               }
            }
            kind(level);
         } else if (part <= companies + 7) {
            land(level, part - companies - 2);
         } else if (part == companies + 8 && !strayed) {
            strays(level);
         } else if (part == companies + 8) {
            sun(level);
         } else {
            wanderer(level);
         }
      } catch (Throwable e) {
         HollowCrown.LOG.error("[waste check] FAIL crashed in part " + part, e);
         done = true;
      }
      t++;
      if (done) {
         say(failed == 0 ? "ended, all passed" : "ended, failed: " + failed);
         if (real && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            com.hollowcrown.client.QuitGame.now();
         }
      }
   }

   /**
    * True once creatures live in the land round the hunter. The test server runs its ticks as fast as it can, while chunks come
    * awake in their own time: a count of ticks alone looks too early on a busy PC. Gives up after a minute.
    */
   private static boolean awake(ServerLevel level) {
      BlockPos p = hunter.blockPosition();
      boolean ready = true;
      for (int dx = -48; dx <= 48; dx += 16) {
         for (int dz = -48; dz <= 48; dz += 16) {
            ready &= level.isPositionEntityTicking(p.offset(dx, 0, dz));
         }
      }
      since = since == 0 ? System.currentTimeMillis() : since;
      if (!ready && System.currentTimeMillis() - since < 60000) {
         return false;
      }
      if (!ready) {
         check(false, "the land round " + p.toShortString() + " did not come awake in a minute");
      }
      since = 0;
      return true;
   }

   /** Takes the player of an ordinary world as the hunter once they have been there ten seconds. */
   private static boolean join(net.minecraft.server.MinecraftServer server) {
      List<ServerPlayer> players = server.getPlayerList().getPlayers();
      if (server instanceof net.minecraft.gametest.framework.GameTestServer || players.isEmpty() || !WasteHostiles.ours(server.overworld()) || ++settled < 200) {
         return false;
      }
      real = true;
      hunter = players.get(0);
      hunter.setGameMode(GameType.CREATIVE);
      CitadelHostiles.saved(hunter).remove(WasteHostiles.CLEARED);
      say("in an ordinary world, with " + net.neoforged.fml.ModList.get().size() + " mods; difficulty was " + server.overworld().getDifficulty());
      return true;
   }

   private static String id(Entity e) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
   }

   /** What a creature stands in, blocks and solid bodies by name and place, and how large it is itself. */
   private static String what(ServerLevel level, Entity e) {
      var body = e.getBoundingBox().deflate(0.05);
      List<String> in = new java.util.ArrayList<>();
      BlockPos.betweenClosedStream(body).forEach(p -> {
         var s = level.getBlockState(p);
         if (s.getCollisionShape(level, p, net.minecraft.world.phys.shapes.CollisionContext.of(e)).toAabbs().stream().anyMatch(b -> b.move(p).intersects(body))) {
            in.add(BuiltInRegistries.BLOCK.getKey(s.getBlock()) + " at " + p.toShortString());
         }
      });
      level.getEntities(e, body, Entity::canBeCollidedWith).forEach(o -> in.add("the body of " + id(o) + " at " + o.blockPosition().toShortString()));
      return (in.isEmpty() ? "something unnamed" : String.join(" and ", in.subList(0, Math.min(4, in.size())))) + String.format(" (itself %.2f wide, %.2f high, feet at %.2f)", e.getBbWidth(), e.getBbHeight(), e.getY());
   }

   /** What burning or biting block a creature touches, or "". */
   private static String hot(ServerLevel level, Entity e) {
      return BlockPos.betweenClosedStream(e.getBoundingBox().inflate(0.05)).map(level::getBlockState)
            .filter(s -> s.is(BlockTags.FIRE) || s.is(BlockTags.CAMPFIRES) || s.is(Blocks.LAVA) || s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.WITHER_ROSE) || s.is(Blocks.CACTUS))
            .map(s -> BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath()).findFirst().orElse("");
   }

   /** Which of the wanted monsters no installed mod has: a vanilla stand-in takes their place. */
   private static void missing() {
      java.util.Set<String> all = new java.util.TreeSet<>(), none = new java.util.TreeSet<>();
      WasteHostiles.COMPANIES.forEach(c -> List.of(c.mobs()).forEach(w -> all.add(w.id())));
      WasteHostiles.LIFE.values().forEach(packs -> packs.forEach(p -> all.add(p.who().id())));
      List.of(WasteHostiles.ELITES).forEach(w -> all.add(w.id()));
      all.stream().filter(s -> BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(s)).isEmpty()).forEach(none::add);
      say(all.size() - none.size() + " of " + all.size() + " kinds of monster are installed" + (none.isEmpty() ? "" : "; stand-ins for " + String.join(", ", none)));
   }

   private static void next() {
      part++;
      t = -1;
      STOOD.clear();
   }

   /** Puts the hunter there; the stand-in kind has no client to be told. */
   private static void put(ServerLevel level, double x, double y, double z) {
      if (hunter instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         hunter.moveTo(x, y, z, 0, 0);
      } else {
         hunter.teleportTo(level, x, y, z, 0, 0);
      }
   }

   /** Moves the hunter, with the land round it made ready. */
   private static void go(ServerLevel level, double x, double z, int chunks) {
      int cx = (int) Math.floor(x) >> 4, cz = (int) Math.floor(z) >> 4;
      for (int i = -chunks; i <= chunks; i++) {
         for (int j = -chunks; j <= chunks; j++) {
            level.getChunk(cx + i, cz + j);
         }
      }
      put(level, x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)) + 0.1, z);
      moved(level); // its client would tell the game so
   }

   private static void moved(ServerLevel level) {
      if (!(hunter instanceof net.neoforged.neoforge.common.util.FakePlayer)) {
         level.getChunkSource().move(hunter);
      }
   }

   /** What can be told without a world. */
   private static void plan() {
      java.util.Set<Integer> bits = new java.util.HashSet<>();
      double camp = 1e9;
      for (WasteHostiles.Company c : WasteHostiles.COMPANIES) {
         bits.add(c.id());
         camp = Math.min(camp, toCamp(c.at().x(), c.at().z()) - c.at().reach());
      }
      long wanted = Waste.SITES.stream().filter(s -> Places.of(s.name()) != null ? !Places.of(s.name()).companies().isEmpty() : !s.name().equals("wanderers-ring")).count();
      long guarded = Waste.SITES.stream().filter(s -> WasteHostiles.COMPANIES.stream().anyMatch(c -> c.site().equals(s.name()))).count();
      check(bits.size() == WasteHostiles.COMPANIES.size() && guarded == wanted, "every place that should have a company has one, each with its own bit");
      var words = net.minecraft.locale.Language.getInstance();
      String unnamed = java.util.stream.Stream.concat(Waste.SITES.stream(), Places.sites(Places.Area.VALLEY).stream()).map(Waste.Site::name).filter(n -> !words.has("place.hollow_crown." + n)).reduce("", (a, b) -> a + " " + b);
      check(unnamed.isEmpty(), "every place has a name for players" + unnamed);
      check(camp > 48, String.format("the company nearest a camp is %.0f blocks from its build", camp));
      double ring = 0, road = 1e9;
      int steep = 0, wrong = 0, before = Integer.MIN_VALUE;
      camp = 1e9;
      for (double a = 0; a < WasteWanderer.LENGTH; a++) {
         double[] p = WasteWanderer.at(a);
         int x = (int) Math.floor(p[0]), z = (int) Math.floor(p[1]), y = Terrain.height(x, z), land = Waste.land(x, z);
         camp = Math.min(camp, toCamp(p[0], p[1]));
         ring = Math.max(ring, Math.hypot(p[0], p[1]));
         for (int route = 0; route < 4; route++) {
            for (double r : new double[] {1500, 3000}) {
               double q = Terrain.routeAngle(route, r);
               road = Math.min(road, Math.hypot(p[0] - r * Math.cos(q), p[1] - r * Math.sin(q)));
            }
         }
         wrong += land == Waste.DUNES || land == Waste.FLATS ? 0 : 1;
         steep += before != Integer.MIN_VALUE && Math.abs(y - before) > 1 ? 1 : 0;
         before = y;
      }
      double leash = WasteWanderer.LEASH + 40;
      check(camp > leash + 48 && road > leash + 48 && ring + leash < 2900 && wrong == 0, String.format("the round is %.0f blocks, on dunes and flats only; nearest camp %.0f, road's end %.0f, out to r %.0f; a fight leads it at most %.0f away",
            WasteWanderer.LENGTH, camp, road, ring, leash));
      check(steep < 20, steep + " steps of more than one block on the round");
   }

   private static double toCamp(double x, double z) {
      return Camps.ALL.stream().mapToDouble(c -> Math.hypot(x - c.x(), z - c.z()) - c.size().reach).min().orElse(1e9);
   }

   private static net.minecraft.world.entity.Mob first;
   private static Entity stray;
   private static float was;
   private static boolean vanilla;

   /** The frame of a Lord's ground, with the stand-in (gradle -Psample; with Solo Leveling's own: runAshServer): it rises, nobody hurts it from beyond, a fight left alone begins anew, it falls and comes back. */
   private static void lord(ServerLevel level) {
      WasteSite site = Places.of("sample-ground");
      LordGround.Fight f = LordGround.fight(site);
      double hx = site.x + site.lord().dx() + 0.5, hz = site.z + site.lord().dz() + 0.5;
      if (t == 0) {
         go(level, site.x + 30, site.z, 5);
      } else if (t == 40) {
         first = f.body;
         check(first != null && first.isAlive() && first.distanceToSqr(hx, first.getY(), hz) < 25, "the Lord stands on its ground: " + (first == null ? "none" : id(first) + " at " + first.blockPosition().toShortString()));
         if (first == null) {
            done = true;
            return;
         }
         check(first.getPersistentData().getCompound(LordGround.GROUND).getInt("reach") == site.reach && level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, first.getBoundingBox().inflate(80),
               e -> e.getTags().contains(LordGround.TAG + site.name)).size() == 1, "it is alone and knows its ground");
         check(!LordGround.fought(site.x, site.z, 0), "no fight yet");
         was = first.getHealth();
         vanilla = id(first).startsWith("minecraft:");
         if (!vanilla) {
            // the real one looks for hunters who can be fought
            hunter.setGameMode(GameType.SURVIVAL);
            hunter.setInvulnerable(true);
            var attack = first.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            check(attack == site.lord().attack(), "its attack is its own, " + attack);
         }
         put(level, site.x + site.reach + LordGround.EDGE + 4, first.getY(), site.z);
         first.hurt(level.damageSources().playerAttack(hunter), 50);
         check(first.getHealth() == was && !first.getPersistentData().getBoolean(LordGround.BEGUN), "a blow from beyond its ground does nothing");
         put(level, site.x + 30, first.getY(), site.z);
         if (!vanilla) {
            first.hurt(level.damageSources().playerAttack(hunter), 50);
            check(first.getHealth() < was && first.getPersistentData().getBoolean(LordGround.BEGUN), "the first blow on its ground wakes it");
         }
      } else if (t == 100) {
         stray = WasteHostiles.create(level, new WasteHostiles.Who("minecraft:husk", net.minecraft.world.entity.EntityType.HUSK, ""));
         stray.moveTo(site.x + 8, first.getY() + 1, site.z + 8);
         stray.addTag(WasteHostiles.LIFE_TAG);
         level.addFreshEntity(stray);
         first.hurt(level.damageSources().playerAttack(hunter), 50);
         check(first.getHealth() < was, String.format("a blow on its ground counts (%.0f of %.0f)", first.getHealth(), was));
      } else if (t == 130) {
         check(LordGround.fought(site.x + 60, site.z, 90) && stray.isRemoved(), "the fight is known, and a creature that strayed in is gone");
         first.teleportTo(site.x + site.reach + LordGround.EDGE + 10, first.getY(), site.z);
      } else if (t == 150) {
         check(first.isAlive() && first.distanceToSqr(hx, first.getY(), hz) < 100 && first.getHealth() < was, "thrown out, it is set back as hurt as it was");
         put(level, site.x + 74, first.getY(), site.z);
         moved(level);
      } else if (t == 520) {
         check(!first.isRemoved(), "eighteen seconds alone: the fight still stands");
      } else if (t == 590) {
         check(first.isRemoved() && f.body != first, "after twenty the ground is empty or has a new one");
         go(level, site.x + 30, site.z, 5);
      } else if (t == 660) {
         check(f.body != null && f.body != first && f.body.getHealth() == f.body.getMaxHealth() && !f.begun, "a whole one waits, asleep");
         if (f.body != null) {
            first = f.body;
            first.hurt(level.damageSources().playerAttack(hunter), 50); // the chest is for those who struck it
            first.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
         }
      } else if (t == 740) {
         if (!vanilla) {
            check(level.getEntities((Entity) null, first.getBoundingBox().inflate(30), e -> id(e).equals("solo_leveling:ash_chest")).size() == 1, "it left one chest");
            boolean read = false;
            try {
               Class<?> reader = Class.forName("com.sololeveling.Explored");
               read = (Boolean) reader.getMethod("beaten", ServerPlayer.class, String.class).invoke(null, hunter, "sample") && (Boolean) reader.getMethod("seen", ServerPlayer.class, String.class).invoke(null, hunter, site.name)
                     && reader.getMethod("where", String.class).invoke(null, site.name) != null;
            } catch (ReflectiveOperationException e) {
               HollowCrown.LOG.error("no reader", e);
            }
            check(read, "Solo Leveling can read that it was seen and beaten");
         }
         long away = LordGround.away(level, site);
         check(f.body == null && !first.isAlive() && away > LordGround.RETURN - 200 && away <= LordGround.RETURN, "fallen, it is away for " + away + " ticks");
         LordGround.State.of(level, site.area).back(site.name, level.getGameTime() + 20);
      } else if (t == 800) {
         check(f.body != null && f.body.isAlive(), "and it is back");
         event(level, Difficulty.PEACEFUL);
      } else if (t == 820) {
         check(f.body == null, "in a peaceful world it is not there");
         done = true;
      }
   }

   private static final List<String> HEARD = new java.util.ArrayList<>();
   private static ServerPlayer friend;

   private static void blow(ServerLevel level, float amount) {
      first.invulnerableTime = 0;
      first.hurt(level.damageSources().playerAttack(hunter), amount);
   }

   /** A ground whose holder is any creature, with every setting changed and a rule of the place (gradle -Psample -Pcaptain). */
   private static void captain(ServerLevel level) {
      WasteSite site = Places.of("sample-ground");
      LordGround.Fight f = LordGround.fight(site);
      if (t == 0) {
         Explored.listen((p, what) -> HEARD.add(what));
         check(!Explored.seen(hunter, site.name) && !Explored.at(hunter, site.name), "a place nobody has been to is not seen");
         for (String n : List.of("rays-shoal", "cairn-saddle", "dry-quay", "unlit-pyre", "pale-kneel", "open-graves", "vigil-field", site.name)) {
            Places.Row row = Places.row(n);
            WasteSite far = new WasteSite(n) {
               @Override
               void build(WasteKit k) {
               }
            };
            hunter.moveTo(row.x() + 200, 90, row.z());
            for (int i = 0; i < 30; i++) { // whatever it draws, it can be drawn
               far.sign(new FarSigns.Brush(level, hunter, far, i, i % 2 == 0, true));
            }
         }
         go(level, site.x + 30, site.z, 5);
      } else if (t == 60) {
         first = f.body;
         if (first == null) {
            check(false, "the captain stands on its ground");
            done = true;
            return;
         }
         check(Explored.seen(hunter, site.name) && Explored.at(hunter, site.name) && Explored.loaded(level, site.name) && HEARD.equals(List.of("seen/sample-ground")), "the place is seen, once, and the listener was told: " + HEARD);
         check(Math.abs(first.getMaxHealth() - 600) < 0.5 && first.getHealth() == first.getMaxHealth() && Math.abs(first.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) - 30) < 0.01
               && first.getScale() == 1.5F, "health, attack and size are the ground's: " + first.getMaxHealth() + ", " + first.getScale());
         blow(level, 50);
      } else if (t == 90) {
         was = first.getHealth();
         blow(level, 50);
         check(WasteSiteSampleGround.begun == 1 && WasteSiteSampleGround.ticks > 5 && f.things.size() == 1 && first.getHealth() == was, "the place's rule runs, and while the voice sings no blow counts");
         if (!f.things.isEmpty()) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.AttackEntityEvent(hunter, f.things.get(0)));
         }
         friend = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("waste-friend".getBytes()), "WasteFriend"));
         friend.moveTo(site.x + 25, first.getY(), site.z);
         level.players().add(friend);
      } else if (t == 110) {
         check(WasteSiteSampleGround.silenced && Math.abs(first.getMaxHealth() - 900) < 0.5, "a strike silences the voice, and a second hunter makes half as much health again: " + first.getMaxHealth());
         blow(level, 100000);
         check(first.isAlive() && Math.abs(first.getHealth() - first.getMaxHealth() / 2) < 1 && WasteSiteSampleGround.turned == 1, "no blow goes past its turn: " + first.getHealth());
         blow(level, 100000);
         check(first.isAlive(), "nothing hurts it while it turns");
      } else if (t == 160) {
         blow(level, 100000);
         check(!first.isAlive() && WasteSiteSampleGround.ended == 1 && WasteSiteSampleGround.won, "then it falls, and the place is told that it was won");
         long away = LordGround.away(level, site);
         check(away > 71900 && away <= 72000, "its own return time: " + away);
         String rests = LordGround.rest("open-graves", hunter.getName()).getString() + "|" + LordGround.rest("vigil-field", hunter.getName()).getString() + "|" + LordGround.rest(site.name, net.minecraft.network.chat.Component.literal("Somebody")).getString();
         check(rests.equals("[System] Tobit Crake may rest.|[System] The Cortege has set it down.|[System] Somebody may rest."), "the System's line for a fallen Lord: " + rests);
         check(Explored.beaten(hunter, "sample-captain") && Explored.beaten(friend, "sample-captain") && HEARD.contains("beaten/sample-captain"), "both hunters have beaten it, also the one who never struck");
         var items = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, first.getBoundingBox().inflate(6), e -> e.getTarget() != null);
         check(items.stream().anyMatch(e -> e.getTarget().equals(hunter.getUUID())) && items.stream().anyMatch(e -> e.getTarget().equals(friend.getUUID())), "each has spoils of their own (" + items.size() + " stacks)");
         level.players().remove(friend);
         // regions
         check(Places.Area.VALLEY.id(3) == 67 && Places.sites(Places.Area.VALLEY).stream().noneMatch(Waste.SITES::contains) && LordGround.State.of(level, Places.Area.VALLEY).back(site.name) == 0
               && LordGround.State.of(level, Places.Area.ASH).back(site.name) > 0, "each region has ids and a store of its own");
         t = -1; // on to the valley's place
      }
   }

   private static void points(ServerLevel level, WasteSite yard) {
      check(Pointing.wind(10, 0).equals("east") && Pointing.wind(0, -10).equals("north") && Pointing.wind(-10, 9).equals("south-west") && Pointing.area(0, 0) == null && Pointing.area(1000, 0) == Places.Area.VALLEY
            && Pointing.area(-1800, 0) == Places.Area.ASH && Pointing.area(3100, 0) == null, "winds and regions are told apart");
      check(!Pointing.hint(hunter, Places.Area.VALLEY) || Places.sites(Places.Area.VALLEY).size() > 1, "nothing is pointed at where all is seen");
      hunter.moveTo(1700, 90, 200);
      Pointing.WALKS.clear();
      long now = 1000000;
      boolean soon = Pointing.walk(hunter, now), first = Pointing.walk(hunter, now + 1000), again = Pointing.walk(hunter, now + 2000), later = Pointing.walk(hunter, now + 1000 + Places.Area.ASH.every);
      hunter.setLastHurtMob(net.minecraft.world.entity.EntityType.HUSK.create(level));
      boolean fight = Pointing.walk(hunter, now + 1000 + 3L * Places.Area.ASH.every);
      check(!soon && first && !again && later && !fight, "a hint on coming in, none too soon, the next after its time, none in a fight: " + soon + first + again + later + fight);
      int three = Pointing.nearest(hunter, Places.Area.ASH, 3), all = Pointing.all(hunter, Places.Area.ASH);
      WasteSite beacon = Places.of("beacon-north-west");
      hunter.moveTo(beacon.x, 90, beacon.z);
      int quarter = Pointing.quarter(hunter, beacon);
      check(three == 3 && all >= Waste.SITES.size() - 1 && quarter >= 4 && quarter < all / 2, "marks: the nearest " + three + ", all " + all + ", the beacon's quarter " + quarter);
      var hint = net.minecraft.network.chat.Component.translatable(Pointing.HINT, net.minecraft.network.chat.Component.literal("A great ruin"), 640L, net.minecraft.network.chat.Component.translatable("wind.hollow_crown.north-east"), net.minecraft.network.chat.Component.literal("-12, 80, 1900"));
      var marked = com.hollowcrown.client.PointingLine.shown(hint, true, true);
      var click = marked.getSiblings().get(marked.getSiblings().size() - 1).getStyle().getClickEvent();
      check(com.hollowcrown.client.PointingLine.shown(hint, true, false).getString().equals("[System] A great ruin, 640 blocks north-east (-12, 80, 1900)") && com.hollowcrown.client.PointingLine.shown(hint, false, true) == null
            && click != null && click.getValue().equals("/xaero_waypoint_add:A great ruin:G:-12:80:1900:11:false:0:Internal-overworld-waypoints"), "the hunter's own line: " + marked.getString());
      check(!Explored.lamp(hunter, beacon.name), "no lamp yet");
      Explored.lampOf(hunter, beacon);
      check(Explored.lamp(hunter, beacon.name) && HEARD.contains("lamp/beacon-north-west"), "a lamp is kept and told");
   }

   /** A place in the valley's wood: on the land as it is, no tree on it, its guards counted in the valley's own number. */
   private static void yard(ServerLevel level) {
      WasteSite site = Places.of("sample-yard");
      WasteHostiles.Company c = WasteHostiles.COMPANIES.stream().filter(k -> k.site().equals(site.name)).findFirst().orElseThrow();
      if (t == 0) {
         go(level, site.x, site.z + 10, 5);
      } else if (t == 60) {
         WasteHostiles.visit(level, hunter); // it has no ticks of its own
      } else if (t == 100) {
         boolean clear = !Camps.near(site.x, site.z, 30) && ValleyPaths.way(site.x, site.z) > 20;
         double moved = 0;
         int trunks = 0, beyond = 0;
         for (int dx = -40; dx <= 40; dx++) {
            for (int dz = -40; dz <= 40; dz++) {
               int x = site.x + dx, z = site.z + dz;
               clear &= Math.hypot(dx, dz) > site.reach || !Valley.locked(x, z);
               moved = Math.max(moved, Math.abs(Terrain.exact(x, z) - Terrain.bare(x, z)));
               boolean trunk = false;
               for (int y = 1; y < 6; y++) {
                  trunk |= level.getBlockState(new BlockPos(x, Terrain.height(x, z) + y, z)).is(net.minecraft.tags.BlockTags.LOGS);
               }
               trunks += trunk && Math.hypot(dx, dz) <= site.reach + site.clearing() ? 1 : 0;
               beyond += trunk && Math.hypot(dx, dz) > site.reach + site.clearing() ? 1 : 0;
            }
         }
         check(clear && moved == 0, "the valley's test place stands free and moves no ground: " + moved);
         check(trunks == 0 && beyond > 0, "no trunk within its clearing (" + trunks + "), trees round it (" + beyond + " columns)");
         check(level.getBlockState(new BlockPos(site.x, Terrain.height(site.x, site.z), site.z)).getBlock().getDescriptionId().contains("stone_bricks"), "it is built, class ValeSite");
         List<Entity> up = WasteHostiles.standing(level, c);
         check(c.id() == 124 && up.size() == 2 && Explored.seen(hunter, site.name) && Explored.places("valley").contains(site.name) && !Explored.places("ash").contains(site.name), "it is seen, listed for the valley alone, and its guards are up: " + up.size());
         up.forEach(e -> e.hurt(level.damageSources().playerAttack(hunter), 100000));
      } else if (t == 200) {
         CompoundTag saved = CitadelHostiles.saved(hunter);
         check(WasteHostiles.cleared(hunter, c) && saved.getLong("hc_vale_places") == 1L << 60 && saved.getLong("hc_waste_places") == 0, "its fallen guards are in the valley's number, the ash's is untouched");
         points(level, site);
         done = true;
      }
   }

   private static void event(ServerLevel level, Difficulty d) {
      level.getServer().setDifficulty(d, true);
   }

   /** Whether something must be done at its place before it rises ({@link WasteSite#rises}). */
   private static boolean waits(WasteHostiles.Company c) {
      WasteSite place = Places.of(c.site());
      return place != null && !place.rises();
   }

   private static void company(ServerLevel level, WasteHostiles.Company c) {
      Waste.Site s = c.at();
      if (t == 0) {
         WasteSite place = Places.of(s.name());
         level.setDayTime(6000);
         level.updateSkyBrightness();
         if (place != null && !place.guarded(level)) {
            level.setDayTime(18000); // it has guards at night only
            level.updateSkyBrightness();
         }
         // beside its first guard where a file of its own names one: from the far side of a large place the dead are too far off to vanish
         List<int[]> own = Places.of(s.name()) == null ? List.of() : WastePiece.of(s).guards.stream().filter(g -> g[3] == c.id() - Places.of(s.name()).area.id(Places.row(s.name()).firstId())).toList();
         go(level, own.isEmpty() ? s.x() + s.reach() * 0.8 : own.get(0)[0] + 10, own.isEmpty() ? s.z() : own.get(0)[2], (s.reach() >> 4) + 1);
      } else if (t == 20) {
         List<BlockPos> room = c.below() ? WasteHostiles.chamber(level, c) : List.of();
         if (!room.isEmpty()) {
            BlockPos p = room.get(0);
            hunter.teleportTo(level, p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, 0, 0);
            level.getChunkSource().move(hunter);
         }
         WasteHostiles.visit(level, hunter);
         List<Entity> up = WasteHostiles.standing(level, c);
         if (waits(c)) {
            quiet += up.isEmpty() ? 1 : 0;
            say(c.id() + " " + c.site() + ": does not rise by itself, " + up.size() + " up after a visit" + (c.below() ? " to its chamber (" + room.size() + " floor blocks)" : ""));
            next();
            return;
         }
         boolean ok = up.size() == c.mobs().length;
         whole += ok ? 1 : 0;
         StringBuilder where = new StringBuilder();
         for (Entity e : up) {
            STOOD.put(e, e.getX() * 4096 + e.getZ());
            where.append(' ').append(id(e)).append(" (").append(e.blockPosition().toShortString()).append(")");
         }
         say((ok ? "" : "SHORT ") + c.id() + " " + c.site() + (c.below() ? room.isEmpty() ? " (no chamber yet, on the ground)" : " (below, " + room.size() + " floor blocks)" : "") + ":" + where);
         List<String> want = new java.util.ArrayList<>(java.util.Arrays.stream(c.mobs()).map(WasteHostiles.Who::id).toList());
         up.forEach(e -> want.remove(id(e)));
         if (!want.isEmpty()) {
            say("   not here, or a stand-in: " + String.join(", ", want));
         }
      } else if (t == 26 && s.name().equals("caravanserai")) {
         List<net.minecraft.world.entity.Mob> guests = WasteHostiles.standing(level, c).stream().map(e -> (net.minecraft.world.entity.Mob) e).toList();
         guests.forEach(m -> m.setTarget(hunter));
         check(!guests.isEmpty() && guests.stream().allMatch(m -> m.getTarget() == null), "the caravanserai's guests turn on nobody");
         guests.get(0).hurt(level.damageSources().playerAttack(hunter), 1);
         check(guests.stream().allMatch(m -> m.getTarget() == hunter), "one of them struck, all of them mind");
         guests.forEach(m -> m.setHealth(m.getMaxHealth()));
      } else if (t == 30) {
         List<Entity> up = WasteHostiles.standing(level, c);
         boolean ok = up.size() == c.mobs().length;
         for (Entity e : up) {
            // not in a wall, not sunk or fallen, not burning
            LivingEntity body = (LivingEntity) e;
            boolean block = !id(e).equals("graveyard:reaper") /* it drifts through walls by nature */ && (e.isInWall() || !level.noCollision(e, e.getBoundingBox().deflate(0.05))), fire = e.isOnFire() && e.getType() != net.minecraft.world.entity.EntityType.BLAZE;
            String hot = hot(level, e);
            if (!e.isAlive() || block || fire || !hot.isEmpty() || body.getHealth() < body.getMaxHealth()) {
               ok = false;
               say(String.format("   not free: %s at %s%s%s%s%s, health %.0f of %.0f", id(e), e.blockPosition().toShortString(), e.isAlive() ? "" : ", dead", block ? ", in " + what(level, e) : "", fire ? ", burning" : "",
                     hot.isEmpty() ? "" : ", touches " + hot, body.getHealth(), body.getMaxHealth()));
            }
         }
         free += ok ? 1 : 0;
         up.forEach(e -> ((LivingEntity) e).hurt(level.damageSources().genericKill(), Float.MAX_VALUE));
      } else if (t == 31) {
         // in the moment of the last death no second company may stand up
         WasteHostiles.visit(level, hunter);
         if (WasteHostiles.standing(level, c).stream().anyMatch(e -> e.isAlive() && !STOOD.containsKey(e))) {
            say("   " + c.site() + ": a second company stood up at once");
            next();
         }
      } else if (t >= 90 && t < 600 && t % 20 == 10 && WasteHostiles.standing(level, c).stream().anyMatch(e -> !e.getTags().contains(WasteHostiles.FALLEN))) {
         // some of the pack's great ones do not die of one blow, and one gets up again until it is burnt
         for (Entity e : WasteHostiles.standing(level, c)) {
            if (!e.getTags().contains(WasteHostiles.FALLEN)) {
               say("   " + id(e) + (e.isAlive() ? " outlived a killing blow" : " lies there, but may rise again"));
               e.kill();
            }
         }
      } else if (t >= 74 && (t >= 600 || WasteHostiles.standing(level, c).isEmpty() && WasteHostiles.cleared(hunter, c))) {
         WasteHostiles.visit(level, hunter);
         boolean ok = WasteHostiles.cleared(hunter, c) && WasteHostiles.standing(level, c).isEmpty();
         gone += ok ? 1 : 0;
         if (!ok) {
            say("   " + c.site() + ": cleared " + WasteHostiles.cleared(hunter, c) + ", standing " + WasteHostiles.standing(level, c).size());
         }
         next();
      }
   }

   /** The two places that mean nobody harm: the caravanserai's guests go with the light, the terraces' water heals and keeps the ash's creatures off. */
   private static void kind(ServerLevel level) {
      WasteSite inn = Places.of("caravanserai"), spring = Places.of("steam-terraces");
      if (inn == null || spring == null) {
         next();
         return;
      }
      WasteHostiles.Company c = WasteHostiles.COMPANIES.stream().filter(k -> k.site().equals(inn.name)).findFirst().orElseThrow();
      if (t == 0) {
         level.setDayTime(18000);
         go(level, inn.x, inn.z + 10, 4);
      } else if (t == 20) {
         check(WasteHostiles.rouse(level, c, hunter) == c.mobs().length, "at night the guests are in");
      } else if (t == 60) {
         check(WasteHostiles.standing(level, c).size() == c.mobs().length, "and stay while it is dark");
         level.setDayTime(24000 + 1000);
      } else if (t == 120) {
         check(WasteHostiles.standing(level, c).isEmpty(), "with the light they are gone");
         go(level, spring.x, spring.z + 4, 4);
      } else if (t == 160) {
         int g = Terrain.height(spring.x, spring.z);
         BlockPos pool = BlockPos.betweenClosedStream(new BlockPos(spring.x - 12, g, spring.z - 12), new BlockPos(spring.x + 8, g + 10, spring.z + 12)).filter(p -> level.getFluidState(p).isSource() && level.getBlockState(p.above()).isAir()).map(BlockPos::immutable).findFirst().orElse(null);
         check(pool != null, "there is water in the terraces: " + pool);
         var foreign = net.minecraft.util.random.WeightedRandomList.create(new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(net.minecraft.world.entity.EntityType.CREEPER, 100, 1, 4));
         var spawns = net.neoforged.neoforge.event.EventHooks.getPotentialSpawns(level, net.minecraft.world.entity.MobCategory.MONSTER, new BlockPos(spring.x, g + 1, spring.z), foreign);
         check(Land.biome(spring.x, spring.z) == Land.B_SPRING && spawns.isEmpty(), "another mod's monster does not come to the terraces: " + spawns.unwrap().size());
         if (pool != null) {
            hunter.teleportTo(level, pool.getX() + 0.5, pool.getY() + 0.1, pool.getZ() + 0.5, 0, 0);
         }
         hunter.setHealth(hunter.getMaxHealth() / 2);
         var husk = net.minecraft.world.entity.EntityType.HUSK.create(level);
         husk.moveTo(hunter.position());
         husk.setTarget(hunter);
         boolean kept = husk.getTarget() == null;
         hunter.moveTo(spring.x + 60, hunter.getY(), spring.z);
         husk.setTarget(hunter);
         check(kept && husk.getTarget() == hunter, "nothing turns on a hunter in the water, and outside it does");
         if (pool != null) {
            hunter.teleportTo(level, pool.getX() + 0.5, pool.getY() + 0.1, pool.getZ() + 0.5, 0, 0);
         }
      } else if (t == 270) {
         float now = hunter.getHealth() / hunter.getMaxHealth();
         check(now > 0.55 && now < 0.75, "the water heals slowly: " + now + " after five seconds, from a half");
         hunter.setHealth(hunter.getMaxHealth());
         level.setDayTime(6000);
      } else if (t > 270) {
         fires(level, (t - 280) / 40, (t - 280) % 40);
      }
   }

   /** After a real restart, in the world the check before has left (-Plate): somebody comes to the cistern when its levers are long down. */
   private static void late(ServerLevel level) {
      WasteSiteCisternDeep c = (WasteSiteCisternDeep) Places.of("cistern-deep");
      if (t == 0 || t == 90) {
         go(level, c.x, c.z, 5);
      } else if (t == 140) {
         check(c.down(level) == 3 && !c.shut(level) && c.wet(level, 1) + c.wet(level, 2) + c.wet(level, 3) == 0,
               "after a restart the levers are down (" + c.down(level) + "), the hall is dry and the gate " + (c.shut(level) ? "shut" : "open"));
         BlockPos desk = new BlockPos(c.x + 36, 69, c.z - 5), start = c.lever(2);
         check(level.getBlockState(desk).is(Blocks.LECTERN), "the lectern stands beyond it");
         var seen = new java.util.HashSet<BlockPos>();
         var open = new java.util.ArrayDeque<BlockPos>();
         BlockPos.betweenClosedStream(start.offset(-2, -3, -2), start.offset(2, 1, 2)).map(BlockPos::immutable).filter(p -> stands(level, p)).forEach(open::add);
         boolean there = false;
         while (!open.isEmpty() && !there && seen.size() < 60000) {
            BlockPos p = open.poll();
            if (!seen.add(p)) {
               continue;
            }
            there = p.distManhattan(desk) <= 2;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               for (int up = 1; up >= -3; up--) {
                  BlockPos to = p.relative(d).above(up);
                  if (!seen.contains(to) && stands(level, to) && (up < 1 || level.getBlockState(p.above(2)).getCollisionShape(level, p.above(2)).isEmpty())) {
                     open.add(to);
                     break;
                  }
               }
            }
         }
         check(there, "from the last lever one walks to it, " + seen.size() + " steps looked at");
         done = true;
      }
   }

   private static boolean stands(ServerLevel level, BlockPos p) {
      return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
            && !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty();
   }

   /** The Cistern Deep: each lever lowers the water by a block, also if the server stops in the middle of it, and only the last opens the gate. */
   private static void cistern(ServerLevel level, int now) {
      if (!(Places.of("cistern-deep") instanceof WasteSiteCisternDeep c)) {
         next();
         return;
      }
      if (now == 0) {
         go(level, c.x, c.z, 5);
      } else if (now == 90) {
         go(level, c.x, c.z, 5); // ticks run faster here than chunks load
         check(c.down(level) == 0 && c.wet(level, 3) > 700 && c.wet(level, 2) > 700 && c.wet(level, 1) > 700 && c.shut(level), "the cistern is full and shut: " + c.wet(level, 3) + ", " + c.wet(level, 2) + ", " + c.wet(level, 1) + " blocks of water, levers down " + c.down(level));
      }
      for (int i = 0; i < 3; i++) {
         int from = 91 + 180 * i;
         if (now == from) {
            c.used(level, hunter, c.lever(i), level.getBlockState(c.lever(i)));
            c.used(level, hunter, c.lever(i), level.getBlockState(c.lever(i))); // a second pull changes nothing
         } else if (now == from + 60 && i == 1) {
            check(c.layer == 2 && c.wet(level, 2) > 0, "the water is on its way out");
            c.layer = 0; // what a restart forgets
            c.at = 0;
         } else if (now == from + 179) {
            boolean right = c.down(level) == i + 1 && c.shut(level) == i < 2;
            for (int y = 1; y <= 3; y++) {
               right &= y > 2 - i ? c.wet(level, y) == 0 : c.wet(level, y) > 700;
            }
            check(right, "lever " + (i + 1) + ": water " + c.wet(level, 3) + ", " + c.wet(level, 2) + ", " + c.wet(level, 1) + ", the gate " + (c.shut(level) ? "shut" : "open"));
         }
      }
      if (now > 91 + 540) {
         next();
      }
   }

   /** The four great baskets: dark before the king is at rest, lit once after it, and then left as hunters leave them, also over a restart. */
   private static void fires(ServerLevel level, int which, int now) {
      List<WasteSite> all = GreatFires.beacons();
      Clears clears = Clears.of(level);
      if (t < 280) {
         return;
      }
      if (which >= all.size()) {
         clears.rest = false;
         cistern(level, t - 280 - 40 * all.size());
         return;
      }
      WasteSite b = all.get(which);
      BlockPos top = GreatFires.top(b);
      var lit = net.minecraft.world.level.block.CampfireBlock.LIT;
      if (now == 0) {
         check(all.size() == 4, all.size() + " beacons");
         clears.rest = false;
         go(level, b.x + 20, b.z, 3);
      } else if (now == 25) {
         var before = level.getBlockState(top);
         check(before.is(Blocks.CAMPFIRE) && !before.getValue(lit) && !GreatFires.free(level, b) && !Explored.fire(hunter), b.name + ": before, it is laid and dark");
         clears.rest = true;
         if (which == 3) {
            level.setBlockAndUpdate(top, Blocks.STONE.defaultBlockState()); // somebody has built here
         }
      } else if (now == 37 && which == 3) {
         check(level.getBlockState(top).is(Blocks.STONE) && !Explored.fire(hunter), b.name + ": built over, it is left alone");
      } else if (now == 37) {
         var after = level.getBlockState(top);
         boolean burns = after.is(Blocks.CAMPFIRE) && after.getValue(lit) && after.getValue(net.minecraft.world.level.block.CampfireBlock.SIGNAL_FIRE), near = Explored.fire(hunter);
         hunter.moveTo(b.x + 62, hunter.getY(), b.z);
         boolean far = Explored.fire(hunter);
         hunter.moveTo(b.x + 20, hunter.getY(), b.z);
         clears.rest = false;
         boolean early = Explored.fire(hunter);
         clears.rest = true;
         check(burns && near && !far && !early, b.name + ": after, it burns with a signal's smoke; within 60 blocks " + near + ", beyond " + far + ", without the king's rest " + early);
         level.setBlockAndUpdate(top, after.setValue(lit, false));
         GreatFires.look(level);
         boolean stays = !level.getBlockState(top).getValue(lit);
         GreatFires.Lit.again(level);
         GreatFires.look(level);
         check(stays && GreatFires.free(level, b) && !level.getBlockState(top).getValue(lit) && !Explored.fire(hunter), b.name + ": put out it stays out, also once the world's notes are written and read again");
      }
   }

   /** The middle of a wide stretch of each land. */
   private static final int[][] OPEN = {{2250, 420}, {2050, -620}, {-520, -2330}, {-1800, -1150}, {2300, 1380}, {1800, 830}};

   private static void land(ServerLevel level, int kind) {
      int[] at = OPEN[kind];
      if (t == 0) {
         go(level, at[0], at[1], 5);
      } else if (t == 25) {
         // the hunter has stood here a second or two: the land may have sent something already
         level.getEntities((Entity) null, hunter.getBoundingBox().inflate(200), e -> e.getTags().contains(WasteHostiles.LIFE_TAG)).forEach(Entity::discard);
         int meetings = 0, creatures = 0, astray = 0;
         for (int i = 0; i < 400 && meetings < 12; i++) {
            BlockPos p = WasteHostiles.wild(level, hunter, level.random);
            int n = p == null ? 0 : WasteHostiles.life(level, p, level.random);
            meetings += n > 0 ? 1 : 0;
            creatures += n;
         }
         List<Entity> up = level.getEntities((Entity) null, hunter.getBoundingBox().inflate(120), e -> e.getTags().contains(WasteHostiles.LIFE_TAG));
         for (Entity e : up) {
            astray += e.distanceTo(hunter) < 24 || toCamp(e.getX(), e.getZ()) < 48 || !level.noCollision(e, e.getBoundingBox().deflate(0.02)) ? 1 : 0;
         }
         boolean natural = EventHooks.getPotentialSpawns(level, MobCategory.MONSTER, hunter.blockPosition(), level.getBiome(hunter.blockPosition()).value().getMobSettings().getMobs(MobCategory.MONSTER)).isEmpty();
         BlockPos deep = hunter.blockPosition().atY(30);
         boolean below = !EventHooks.getPotentialSpawns(level, MobCategory.MONSTER, deep, level.getBiome(deep).value().getMobSettings().getMobs(MobCategory.MONSTER)).isEmpty();
         check(meetings == 12 && creatures == up.size() && astray == 0 && natural && below, "land " + kind + ": " + meetings + " meetings, " + creatures + " creatures, " + up.size() + " of them there, astray " + astray + ", the game's own list empty above ground " + natural + ", life below " + below);
         up.forEach(Entity::discard);
         Entity elite = null;
         for (int i = 0; i < 200 && elite == null; i++) {
            BlockPos p = WasteHostiles.wild(level, hunter, level.random);
            elite = p == null || Waste.land(p.getX(), p.getZ()) != kind ? null : WasteHostiles.elite(level, p);
         }
         boolean ok = elite != null && WasteHostiles.elite(level, elite.blockPosition()) == null;
         BlockPos p = elite == null ? BlockPos.ZERO : elite.blockPosition();
         if (elite != null) {
            elite.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
            elite.discard();
         }
         long rest = WasteHostiles.State.of(level).eliteBack[kind] - level.getGameTime();
         check(ok && rest == WasteHostiles.ELITE_REST && WasteHostiles.elite(level, p) == null, "land " + kind + ": its elite stands once, and rests " + rest + " ticks after its death");
         next();
      }
   }

   /** Every kind that is set in the Greywaste stands three seconds under a clear noon sky: none may burn, be hurt or vanish. */
   private static boolean strayed;
   private static int late;
   private static final net.minecraft.world.entity.Mob[] STRAY = new net.minecraft.world.entity.Mob[2];

   /** Everyday creatures that stray into a place: over its edge they turn back, deep inside they are gone, and no Lord minds their blows. */
   private static void strays(ServerLevel level) {
      List<WasteSite> all = java.util.stream.Stream.of("open-graves", "rays-shoal", "waiting-town", "caravanserai").map(Places::of).filter(java.util.Objects::nonNull).toList();
      int which = t / 300, now = t % 300;
      if (which >= all.size()) {
         strayed = true;
         t = -1;
         return;
      }
      WasteSite s = all.get(which);
      if (now == 0) {
         go(level, s.x + s.reach + 10, s.z, 6);
      } else if (now == 40 && (!awake(level) || s.lord() != null && LordGround.fight(s).body == null && late++ < 2000)) {
         t--;
      } else if (now == 40) {
         for (int i = 0; i < 2; i++) {
            int x = s.x + s.reach - (i == 0 ? 3 : WasteHostiles.QUIET_DEEP + 5), z = s.z + 6;
            STRAY[i] = (net.minecraft.world.entity.Mob) WasteHostiles.create(level, new WasteHostiles.Who("minecraft:husk", net.minecraft.world.entity.EntityType.HUSK, ""));
            STRAY[i].moveTo(x + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 0.1, z + 0.5);
            WasteHostiles.enter(level, STRAY[i], new WasteHostiles.Who("minecraft:husk", net.minecraft.world.entity.EntityType.HUSK, ""), WasteHostiles.LIFE_TAG, true);
            STRAY[i].setTarget(hunter);
         }
         if (s.lord() != null) {
            net.minecraft.world.entity.Mob lord = LordGround.fight(s).body;
            float full = lord == null ? 0 : lord.getHealth();
            if (lord != null) {
               lord.hurt(level.damageSources().mobAttack(STRAY[1]), 50);
            }
            check(lord != null && lord.getHealth() == full, s.name + ": a stray's blow does nothing to its Lord");
         }
      } else if (now == 280) {
         double off = WasteHostiles.toPlace(STRAY[0].getX(), STRAY[0].getZ());
         check(STRAY[1].isRemoved(), s.name + ": one that got deep into it is gone");
         check(STRAY[0].isRemoved() || off >= 0, s.name + ": one that strayed over its edge has turned back" + (STRAY[0].isRemoved() ? " (gone)" : String.format(", %.0f blocks off", off)));
         check(s.lord() == null || LordGround.fight(s).body != null && !LordGround.fought(s.x, s.z, 0), s.name + ": no fight has begun");
         STRAY[0].discard();
      }
   }

   private static void sun(ServerLevel level) {
      int[] at = OPEN[Waste.FLATS];
      if (t == 0) {
         level.setDayTime(6000);
         level.setWeatherParameters(24000, 0, false, false);
         go(level, at[0], at[1], 5);
      } else if (t == 25) {
         java.util.Map<String, WasteHostiles.Who> kinds = new java.util.TreeMap<>();
         WasteHostiles.COMPANIES.forEach(c -> List.of(c.mobs()).forEach(w -> kinds.put(w.id(), w)));
         WasteHostiles.LIFE.values().forEach(packs -> packs.forEach(p -> kinds.put(p.who().id(), p.who())));
         List.of(WasteHostiles.ELITES).forEach(w -> kinds.put(w.id(), w));
         kinds.put(WasteWanderer.BOSS.id(), WasteWanderer.BOSS);
         int i = 0;
         for (WasteHostiles.Who who : kinds.values()) {
            int x = at[0] + (i % 7 - 3) * 10, z = at[1] + (i / 7 - 3) * 10;
            i++;
            Entity mob = WasteHostiles.create(level, who);
            if (mob instanceof net.minecraft.world.entity.Mob m) {
               m.moveTo(x + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 0.1, z + 0.5, 0, 0);
               if (WasteHostiles.enter(level, m, who, WasteHostiles.LIFE_TAG, true)) {
                  m.setNoAi(true); // they would fight each other
                  STOOD.put(m, (double) m.getMaxHealth());
               }
            }
         }
         check(STOOD.size() == kinds.size(), STOOD.size() + " of " + kinds.size() + " kinds stand under the noon sky; day " + level.isDay() + ", rain " + level.isRaining());
      } else if (t == 85) {
         int bad = 0;
         for (Entity e : STOOD.keySet()) {
            boolean burns = e.isOnFire() && e.getType() != net.minecraft.world.entity.EntityType.BLAZE;
            if (e.isRemoved() || !e.isAlive() || burns) {
               bad++;
               say("   " + id(e) + (e.isRemoved() ? " is gone" : !e.isAlive() ? " is dead" : " burns") + String.format(", health %.0f of %.0f", ((LivingEntity) e).getHealth(), ((LivingEntity) e).getMaxHealth()));
            }
         }
         check(bad == 0, bad + " of " + STOOD.size() + " kinds burn or vanish by day");
         List.copyOf(STOOD.keySet()).forEach(Entity::discard);
         next();
      }
   }

   private static int waited;

   private static void wanderer(ServerLevel level) {
      WasteHostiles.State state = WasteHostiles.State.of(level);
      Entity body = WasteWanderer.body;
      if (t == 0) {
         level.getServer().getPlayerList().setViewDistance(9);
         level.getServer().getPlayerList().setSimulationDistance(9);
         state.along = 620;
         state.restUntil = 0;
         double[] p = WasteWanderer.at(660);
         go(level, p[0] + 45, p[1], 5);
      } else if (t == 60 && body == null && waited++ < 1200) {
         t = 59; // a busy machine needs longer to load the land
      } else if (t == 60) {
         say("   waited " + waited + " ticks more for the land");
         check(body != null && body.isAlive(), "the wanderer stands on its round for a hunter in sight" + (body == null ? "" : ": " + body.blockPosition().toShortString()));
         if (body == null) {
            done = true;
            return;
         }
         along = WasteWanderer.nearest(body.getX(), body.getZ())[0];
         far = 0;
      } else if (t > 60 && t < 460 && body != null) {
         double[] n = WasteWanderer.nearest(body.getX(), body.getZ());
         far = Math.max(far, n[1]);
         if (t % 100 == 0) {
            say(String.format("   %.0f blocks along, %.1f off, %s", n[0], n[1], body.blockPosition().toShortString()));
         }
      } else if (t == 460) {
         double walked = body == null ? 0 : WasteWanderer.nearest(body.getX(), body.getZ())[0] - along;
         check(walked > 20 && walked < 120 && far < 12, String.format("it walked %.0f blocks of its round in 20 seconds, never more than %.1f off it", walked, far));
         // lured away
         double[] p = WasteWanderer.at(along);
         if (body != null) {
            body.moveTo(p[0] + 60, body.getY() + 20, p[1]);
            ((LivingEntity) body).setHealth(20);
         }
      } else if (t == 465 && body != null) {
         say(String.format("   put %.0f off its round: inside its leash, it walks back by itself", WasteWanderer.nearest(body.getX(), body.getZ())[1]));
         body.moveTo(body.getX() + 95, body.getY(), body.getZ());
      } else if (t == 490) {
         check(body != null && WasteWanderer.nearest(body.getX(), body.getZ())[1] < 20 && ((LivingEntity) body).getHealth() < ((LivingEntity) body).getMaxHealth() / 2, "lured past its leash it is back on its round, still hurt" + (body == null ? " (gone)" : String.format(", %.0f off, health %.0f of %.0f", WasteWanderer.nearest(body.getX(), body.getZ())[1], ((LivingEntity) body).getHealth(), ((LivingEntity) body).getMaxHealth())));
         check(WasteWanderer.barred(1570, -22) && WasteWanderer.barred(2898, -104) && !WasteWanderer.barred(2300, 1000), "camps and the fog are barred ground");
         go(level, WasteWanderer.ROUND[0][0], WasteWanderer.ROUND[0][1], 5);
      } else if (t == 530) {
         check(body == null, "with nobody near it is only a place on its round again");
      } else if (t == 860) {
         check(body != null && Math.hypot(body.getX() - WasteWanderer.ROUND[0][0], body.getZ() - WasteWanderer.ROUND[0][1]) < 90 && ((LivingEntity) body).getHealth() == ((LivingEntity) body).getMaxHealth(),
               "called from its ring it comes home, whole" + (body == null ? " (not there)" : ": " + body.blockPosition().toShortString()));
         if (body != null) {
            body.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
         }
      } else if (t == 1000) {
         check(WasteWanderer.body == null && state.deadUntil - level.getGameTime() > WasteWanderer.GONE - 200, "fallen, it stays away for " + (state.deadUntil - level.getGameTime()) + " more ticks");
         state.deadUntil = 0;
         state.along = WasteWanderer.LENGTH - 60;
      } else if (t == 1040) {
         check(WasteWanderer.body != null, "its time over, it walks again");
         done = true;
      }
   }
}
