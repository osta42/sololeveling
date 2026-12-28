package com.sololeveling.client;

import com.sololeveling.Affixes;
import com.sololeveling.Mobs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The client test's look at the health bars over creatures ({@link MobBars}, docs/HEALTH-BARS.md): an archer in open land,
 * creatures from 9 to 100 blocks away, one behind a wall, a boss with a bar of his own, one within reach, and a crowd.
 * Pictures: run/client/screenshots/sl-bars-*.png. Alone, in about two minutes: runSelftestClient -Ponly=bars.
 */
final class BarShots {
   private static final double X = -300.5, Y = -60.0, Z = 300.5;
   private static final Map<String, Integer> IDS = new HashMap<>();
   private static final List<Integer> CROWD = new ArrayList<>();
   private static int view;

   private BarShots() {
   }

   private static void math(BiConsumer<String, Boolean> check) {
      check.accept("a bar is whole up to 112 blocks, half at 120, gone at 128", MobBars.alpha(60.0) == 1.0F && MobBars.alpha(112.0) == 1.0F
         && Math.abs(MobBars.alpha(120.0) - 0.5F) < 0.01F && MobBars.alpha(128.0) == 0.0F);
      MobBars.Shape far = new MobBars.Shape(400, 200, 214, 2);
      check.accept("the crosshair on a creature means it, one just beside it as well, one far beside it not", MobBars.score(far, 400, 207, 0) == 0.0F
         && MobBars.score(far, 408, 207, 0) > 0.0F && MobBars.score(far, 420, 207, 0) < 0.0F);
      check.accept("aiming high means the creature only with a weapon whose shot falls", MobBars.score(far, 400, 160, 0) < 0.0F && MobBars.score(far, 400, 160, 60) > 0.0F
         && MobBars.score(far, 400, 100, 60) < 0.0F);
      MarkLayout.Box box = new MarkLayout.Box(340, 170, 120, 27);
      check.accept("a bar makes way for the crosshair, and stays when that is far under or over it", MobBars.inTheWay(box, 170, 400, 200, false) && MobBars.inTheWay(box, 170, 400, 180, false)
         && !MobBars.inTheWay(box, 170, 400, 215, false) && !MobBars.inTheWay(box, 170, 400, 150, false) && !MobBars.inTheWay(box, 170, 300, 180, false));
   }

   private static ServerPlayer player(Minecraft mc) {
      return mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
   }

   private static void server(Minecraft mc, Runnable what) {
      mc.getSingleplayerServer().execute(what);
   }

   /** Beside the hunter's way south: {@code right} blocks to their right, {@code ahead} blocks away. */
   private static Mob put(ServerLevel level, String name, EntityType<? extends Mob> type, double right, double ahead, int mobLevel) {
      Mob mob = type.create(level);
      mob.setNoAi(true);
      mob.setPersistenceRequired();
      mob.moveTo(X - right, Y, Z + ahead, 180.0F, 0.0F);
      mob.setYBodyRot(180.0F);
      mob.setYHeadRot(180.0F);
      if (mobLevel > 0) {
         Mobs.setLevel(mob, mobLevel);
      }
      level.addFreshEntity(mob);
      IDS.put(name, mob.getId());
      return mob;
   }

   private static LivingEntity seen(Minecraft mc, String name) {
      return mc.level.getEntity(IDS.getOrDefault(name, -1)) instanceof LivingEntity living ? living : null;
   }

   private static MobBars.Drawn bar(Minecraft mc, String name) {
      LivingEntity entity = seen(mc, name);
      return entity == null ? null : MobBars.last.stream().filter(d -> d.entity() == entity).findFirst().orElse(null);
   }

   private static boolean full(Minecraft mc, String name) {
      MobBars.Drawn bar = bar(mc, name);
      return bar != null && bar.full() && bar.alpha() > 0.9F;
   }

   /** Turns the hunter's head to the middle of a creature, {@code high} blocks over it. */
   private static void aim(Minecraft mc, String name, double high) {
      LivingEntity entity = seen(mc, name);
      if (entity == null) {
         return;
      }
      Vec3 to = entity.getBoundingBox().getCenter().add(0.0, high, 0.0).subtract(mc.player.getEyePosition());
      mc.player.setYRot((float)Math.toDegrees(Math.atan2(-to.x, to.z)));
      mc.player.setXRot((float)-Math.toDegrees(Math.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z))));
      mc.player.yRotO = mc.player.getYRot();
      mc.player.xRotO = mc.player.getXRot();
   }

   private static void wound(Minecraft mc, float share, String... names) {
      server(mc, () -> {
         for (String name : names) {
            if (player(mc).serverLevel().getEntity(IDS.get(name)) instanceof Mob mob) {
               mob.setHealth(Math.max(1.0F, mob.getHealth() - mob.getMaxHealth() * share));
            }
         }
      });
   }

   /** Whether this client's numbers are the server's. */
   private static boolean same(Minecraft mc, String name) {
      return seen(mc, name) != null && player(mc).serverLevel().getEntity(IDS.get(name)) instanceof Mob mob && Math.abs(mob.getHealth() - seen(mc, name).getHealth()) < 0.01F
         && mob.getMaxHealth() == seen(mc, name).getMaxHealth() && Mobs.level(mob) == Mobs.level(seen(mc, name));
   }

   private static boolean clearOfCrosshair(Minecraft mc, String name) {
      MobBars.Drawn bar = bar(mc, name);
      float x = mc.getWindow().getGuiScaledWidth() / 2.0F, y = mc.getWindow().getGuiScaledHeight() / 2.0F;
      return bar != null && (x < bar.box().x || x > bar.box().x + bar.box().w || y < bar.box().y - 3.0F || y > bar.box().y + bar.box().h + 3.0F);
   }

   private static void scale(Minecraft mc, int scale) {
      mc.options.guiScale().set(scale);
      mc.resizeDisplay();
   }

   /** One tick of the run, counted from its start. True when it is over. */
   static boolean step(Minecraft mc, int t, BiConsumer<String, Boolean> check) {
      if (t > 1 && t < 200) {
         SystemHud.clear();
         mc.gui.getChat().clearMessages(true);
         mc.getToasts().clear();
      }
      switch (t) {
         case 1 -> {
            math(check);
            mc.setScreen(null);
            mc.options.hideGui = false;
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            view = mc.options.renderDistance().get();
            mc.options.renderDistance().set(10);
            scale(mc, 2);
            MobBars.clear();
            server(mc, () -> {
               ServerPlayer player = player(mc);
               ServerLevel level = player.serverLevel();
               level.setDayTime(6000L);
               level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, level.getServer());
               level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
               level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
               player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
               player.removeAllEffects();
               player.teleportTo(level, X, Y, Z, Set.of(), 0.0F, 0.0F);
               player.getAbilities().flying = false;
               player.onUpdateAbilities();
               player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
               player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            });
         }
         case 80 -> server(mc, () -> {
            ServerPlayer player = player(mc);
            ServerLevel level = player.serverLevel();
            level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(130.0)).forEach(Entity::discard);
            put(level, "near", EntityType.HUSK, 2.6, 9.0, 12);
            put(level, "middle", EntityType.SPIDER, -5.0, 28.0, 43);
            put(level, "elite", EntityType.VINDICATOR, -1.4, 26.0, 61).setData(Affixes.MASK, Affixes.Affix.SWIFT.bit() | Affixes.Affix.VAMPIRIC.bit());
            put(level, "far", EntityType.HUSK, 3.0, 60.0, 85);
            put(level, "far2", EntityType.HUSK, -9.0, 57.0, 85);
            put(level, "ravager", EntityType.RAVAGER, -14.0, 100.0, 120);
            Mob named = put(level, "named", EntityType.HUSK, 11.0, 30.0, 70);
            named.setCustomName(Component.literal("Ashen Warden"));
            named.setCustomNameVisible(true);
            put(level, "cow", EntityType.COW, -11.0, 20.0, 0);
            put(level, "walled", EntityType.HUSK, 17.0, 24.0, 30);
            for (int dx = -2; dx <= 2; dx++) {
               for (int dy = 0; dy < 4; dy++) {
                  level.setBlockAndUpdate(BlockPos.containing(X - 15.5 + dx, Y + dy, Z + 21), Blocks.STONE_BRICKS.defaultBlockState());
               }
            }
         });
         case 110 -> {
            aim(mc, "far", 0.0);
            check.accept("the creatures reached the client", List.of("near", "middle", "elite", "far", "far2", "ravager", "named", "cow", "walled").stream().allMatch(n -> seen(mc, n) != null));
         }
         case 125 -> {
            check.accept("aimed at 60 blocks away: it has the whole bar", full(mc, "far"));
            check.accept("nobody else has one, as nobody is hurt", MobBars.last.size() == 1);
            wound(mc, 0.35F, "far");
         }
         case 128 -> shoot(mc, "sl-bars-far-struck-scale2.png");
         case 145 -> {
            check.accept("60 blocks away the client has the server's health, most health and level", same(mc, "far") && seen(mc, "far").getHealth() < seen(mc, "far").getMaxHealth());
            check.accept("the bar does not hide the crosshair", clearOfCrosshair(mc, "far"));
            shoot(mc, "sl-bars-far-scale2.png");
            aim(mc, "far", 7.0);
         }
         case 165 -> {
            check.accept("a bow aimed high over a far creature still means it", full(mc, "far"));
            check.accept("and the crosshair is free there too", clearOfCrosshair(mc, "far"));
            shoot(mc, "sl-bars-far-high-scale2.png");
            aim(mc, "elite", 0.0);
         }
         case 185 -> {
            check.accept("another one aimed at takes the whole bar at once", full(mc, "elite") && !full(mc, "far"));
            wound(mc, 0.2F, "elite");
            shoot(mc, "sl-bars-middle-scale2.png");
         }
         case 187 -> wound(mc, 0.3F, "near", "middle", "elite", "far", "far2", "ravager", "named", "cow", "walled");
         case 191 -> shoot(mc, "sl-bars-struck-scale2.png");
         case 200 -> {
            // the two behind the spider find no room beside its bar
            check.accept("those that are hurt and in sight have a bar", List.of("near", "middle", "elite", "far", "named", "cow").stream().allMatch(n -> bar(mc, n) != null && bar(mc, n).alpha() > 0.1F));
            check.accept("the one behind the wall has none", bar(mc, "walled") == null);
            check.accept("one with a name of its own shows it", full(mc, "named"));
            check.accept("the others are small", !full(mc, "middle") && !full(mc, "ravager") && !full(mc, "near"));
            check.accept("health is the server's at every distance", List.of("near", "middle", "elite", "far", "far2", "ravager", "named", "cow", "walled").stream().allMatch(n -> same(mc, n)));
            check.accept("the bars do not lie on each other", apart());
            check.accept("the level plate gives way to the bar", MobBars.shown(seen(mc, "near")));
            shoot(mc, "sl-bars-all-scale2.png");
            aim(mc, "ravager", 0.0);
         }
         case 215 -> {
            check.accept("a big one is read 100 blocks away", full(mc, "ravager"));
            shoot(mc, "sl-bars-longest-scale2.png");
            scale(mc, 3);
         }
         case 225 -> {
            shoot(mc, "sl-bars-longest-scale3.png");
            aim(mc, "near", 0.3);
            wound(mc, 0.1F, "near", "middle", "elite", "far", "named");
         }
         case 240 -> {
            check.accept("nine blocks away, out of reach, it has the whole bar", full(mc, "near") && clearOfCrosshair(mc, "near"));
            shoot(mc, "sl-bars-near-scale3.png");
            scale(mc, 2);
         }
         case 246 -> shoot(mc, "sl-bars-near-scale2.png");
         case 250 -> {
            // midnight, then a field of snow at noon
            server(mc, () -> player(mc).serverLevel().setDayTime(18000L));
            aim(mc, "elite", 0.0);
         }
         case 268 -> {
            wound(mc, 0.05F, "near", "middle", "elite", "far", "far2", "named");
            check.accept("the bar is there by night", full(mc, "elite"));
         }
         case 274 -> {
            shoot(mc, "sl-bars-dark-scale2.png");
            server(mc, () -> {
               ServerLevel level = player(mc).serverLevel();
               level.setDayTime(6000L);
               for (int dx = -30; dx <= 30; dx++) {
                  for (int dz = 2; dz <= 75; dz++) {
                     level.setBlock(BlockPos.containing(X + dx, Y - 1, Z + dz), Blocks.SNOW_BLOCK.defaultBlockState(), 2);
                  }
               }
            });
         }
         case 310 -> wound(mc, 0.05F, "near", "middle", "elite", "far", "far2", "named");
         case 318 -> {
            shoot(mc, "sl-bars-snow-scale2.png");
            aim(mc, "cow", 0.0);
            MarkSettings.set(MarkSettings.ENEMY_BARS, false);
         }
         case 330 -> {
            check.accept("switched off: no bar, and the level plate is back", MobBars.last.isEmpty() && !MobBars.shown(seen(mc, "near")));
            shoot(mc, "sl-bars-off-scale2.png");
            MarkSettings.set(MarkSettings.ENEMY_BARS, true);
            MarkSettings.set(MarkSettings.ENEMY_SIZE, 2);
            aim(mc, "elite", 0.0);
         }
         case 345 -> {
            shoot(mc, "sl-bars-large-scale2.png");
            MarkSettings.set(MarkSettings.ENEMY_SIZE, 0);
         }
         case 355 -> {
            shoot(mc, "sl-bars-small-scale2.png");
            MarkSettings.set(MarkSettings.ENEMY_SIZE, 1);
            // away from everybody, the bars run out by themselves
            mc.player.setYRot(0.0F);
            mc.player.setXRot(-50.0F);
         }
         case 482 -> {
            aim(mc, "elite", 14.0);
            mc.player.setYRot(mc.player.getYRot() + 25.0F);
         }
         case 495 -> {
            check.accept("some seconds after the last wound the bars are gone", MobBars.last.isEmpty());
            server(mc, () -> {
               ServerLevel level = player(mc).serverLevel();
               IDS.values().forEach(id -> {
                  if (level.getEntity(id) != null) {
                     level.getEntity(id).discard();
                  }
               });
               put(level, "boss", EntityType.WITHER, 0.0, 30.0, 90);
               put(level, "reach", EntityType.HUSK, 0.0, 2.4, 20);
            });
         }
         case 520 -> {
            aim(mc, "boss", 0.0);
            mc.player.setYRot(mc.player.getYRot() + 6.0F);
            wound(mc, 0.2F, "boss");
         }
         case 535 -> {
            check.accept("a boss with a bar of its own gets no second one", seen(mc, "boss") != null && BossBars.hasBar(seen(mc, "boss")) && bar(mc, "boss") == null);
            shoot(mc, "sl-bars-boss-scale2.png");
            aim(mc, "reach", 0.0);
         }
         case 540 -> wound(mc, 0.2F, "reach");
         case 550 -> {
            check.accept("one within reach stands in the target frame and has no second bar", CombatHud.frames(seen(mc, "reach")) && bar(mc, "reach") == null);
            shoot(mc, "sl-bars-reach-scale2.png");
            server(mc, () -> {
               ServerLevel level = player(mc).serverLevel();
               level.getEntity(IDS.get("boss")).discard();
               level.getEntity(IDS.get("reach")).discard();
               CROWD.clear();
               for (int i = 0; i < 80; i++) {
                  put(level, "crowd" + i, EntityType.HUSK, i % 10 * 2.2 - 10.0, 14.0 + i / 10 * 4.0, 10 + i);
                  CROWD.add(IDS.get("crowd" + i));
               }
            });
         }
         case 575 -> {
            aim(mc, "crowd34", 0.0);
            wound(mc, 0.3F, java.util.stream.IntStream.range(0, 80).mapToObj(i -> "crowd" + i).toArray(String[]::new));
         }
         case 580 -> {
            MobBars.spent = MobBars.looked = 0L;
            MobBars.frames = 0;
         }
         case 600 -> {
            double each = MobBars.spent / 1.0E6 / Math.max(1, MobBars.frames);
            check.accept("of 80 wounded in sight no more than twelve have a bar, none on another (" + MobBars.last.size() + ")", MobBars.last.size() >= 5 && MobBars.last.size() <= MobBars.MOST && apart());
            check.accept("with 80 in sight the bars take under one millisecond a frame (" + String.format(java.util.Locale.ROOT, "%.3f ms, %.3f of it looking, %d frames", each, MobBars.looked / 1.0E6 / Math.max(1, MobBars.frames), MobBars.frames) + ")", each < 1.0);
            shoot(mc, "sl-bars-crowd-scale2.png");
            server(mc, () -> player(mc).serverLevel().getEntity(IDS.get("crowd34")).kill());
         }
         case 604 -> shoot(mc, "sl-bars-fallen-scale2.png");
         case 625 -> {
            check.accept("a fallen one loses its bar", bar(mc, "crowd34") == null);
            mc.setScreen(new StatusScreen(StatusScreen.Page.SETTINGS));
         }
         case 645 -> {
            shoot(mc, "sl-bars-settings-scale2.png");
            mc.setScreen(null);
            server(mc, () -> CROWD.forEach(id -> {
               if (player(mc).serverLevel().getEntity(id) != null) {
                  player(mc).serverLevel().getEntity(id).discard();
               }
            }));
            mc.options.renderDistance().set(view);
            MobBars.clear();
         }
         case 650 -> {
            return true;
         }
         default -> {
         }
      }
      return false;
   }

   private static boolean apart() {
      List<MobBars.Drawn> all = MobBars.last;
      for (int i = 0; i < all.size(); i++) {
         for (int j = 0; j < i; j++) {
            MarkLayout.Box a = all.get(i).box(), b = all.get(j).box();
            // they slide apart: a pixel or two is still on its way
            if (a.x + 2 < b.x + b.w && b.x + 2 < a.x + a.w && a.y + 3 < b.y + b.h && b.y + 3 < a.y + a.h) {
               return false;
            }
         }
      }
      return true;
   }

   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> {
      });
   }
}
