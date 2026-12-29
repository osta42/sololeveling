package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.MageStage;
import com.sololeveling.Skills;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.stream.Stream;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

/**
 * The Mage in pictures (gradle --offline -PwithSpells runMageShotsClient): a flat world, spells cast from a staff with the
 * real keys, each pair of element marks, the new skills and the screens; run/mageshots/screenshots/mage-*.png.
 */
public final class MageShots {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling mageshots] ", WORLD = "sl-mageshots";
   private static final double SPOT = 20000.5;
   private static final String SKY = "sgexpansion:skyforged_alloy_ingot", ALL = "sgexpansion:equilibrium_alloy_ingot";

   /** One scene: set up on the server, then {@code play} runs on the client each tick from 0, and pictures are taken at {@code shots}. */
   private record View(String name, boolean behind, Consumer<ServerPlayer> setUp, IntConsumer play, int... shots) {
   }

   private final List<View> views = new ArrayList<>();
   private final AtomicBoolean ready = new AtomicBoolean();
   private boolean worldStarted, done;
   private int titleTicks, waitTicks, worldTicks, index, tick;

   public MageShots() {
      Minecraft mc = Minecraft.getInstance();
      if (Boolean.getBoolean("sololeveling.mageshots.anims")) {
         this.anims();
         return;
      }
      if (Boolean.getBoolean("sololeveling.mageshots.pairs")) {
         this.pairs();
         return;
      }
      this.views.add(new View("scroll", false, p -> {
         MageStage.hunter(p, SKY, "wizards:arcane_bolt");
         MageStage.scroll(p, "sgexpansion:thunderclap");
      }, t -> {
         if (t == 20) {
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
         }
      }, 15, 32));
      this.views.add(new View("choose", false, p -> MageStage.hunter(p, SKY, "wizards:arcane_bolt", "sgexpansion:static_dart", "sgexpansion:skybreak", "wizards:arcane_blast",
         "wizards:arcane_missile", "wizards:arcane_beam", "wizards:fire_scorch", "wizards:fireball", "wizards:fire_meteor", "wizards:fire_wall", "wizards:frost_shard",
         "wizards:frost_nova", "wizards:frost_blizzard", "sgexpansion:forked_arc", "sgexpansion:thunderclap", "paladins:heal", "paladins:holy_shock"), t -> {
            if (t == 0) {
               try {
                  mc.setScreen((Screen)Class.forName("com.sgexpansion.client.StaffSpellScreen").getConstructor().newInstance());
               } catch (ReflectiveOperationException e) {
                  LOG.error(P + "no spell screen", e);
               }
            }
         }, 15));
      this.cast("bolt", false, SKY, "wizards:arcane_bolt", null, 12, 24, 30);
      this.views.add(new View("no-mana", false, p -> {
         MageStage.hunter(p, SKY, "wizards:arcane_bolt", "sgexpansion:static_dart", "wizards:arcane_beam");
         MageStage.creature(p, 0.0, 7.0, null);
         MageStage.mana(p, 0.01F);
      }, t -> {
         if (t % 5 == 0) {
            // it comes back by itself
            mc.getSingleplayerServer().execute(() -> MageStage.mana(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst(), 0.01F));
         }
         key(0, t >= 20 && t < 26);
      }, 25, 32));
      this.cast("dart", true, SKY, "sgexpansion:static_dart", null, 14, 22, 25);
      this.cast("arc", true, SKY, "sgexpansion:forked_arc", null, 14, 22, 25);
      this.cast("thunderclap", true, SKY, "sgexpansion:thunderclap", null, 12, 18, 22);
      this.cast("skybreak", true, SKY, "sgexpansion:skybreak", null, 20, 45, 70);
      this.cast("burst", false, ALL, "wizards:frost_shard", "FIRE", 10, 26, 29, 33);
      this.cast("shatter", false, ALL, "wizards:arcane_bolt", "FROST", 26, 29, 33);
      this.cast("wildfire", false, ALL, "wizards:fire_scorch", "ARCANE", 28, 32, 40);
      this.cast("conduct", false, ALL, "sgexpansion:static_dart", "FROST", 24, 27, 31);
      this.cast("overload", false, ALL, "sgexpansion:static_dart", "FIRE", 24, 27, 31);
      this.cast("siphon", false, ALL, "sgexpansion:static_dart", "ARCANE", 24, 27, 31);
      this.skill("overchannel", Skills.Skill.OVERCHANNEL, true, 3, 12, 40);
      this.skill("ember", Skills.Skill.EMBER_FIELD, false, 4, 30, 90);
      this.skill("word", Skills.Skill.LAST_WORD, false, 6, 13, 17, 21);
      this.views.add(new View("shell", true, p -> MageStage.hunter(p, SKY, "wizards:arcane_bolt"), t -> {
         if (t == 5) {
            mc.getSingleplayerServer().execute(() -> {
               ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
               p.hurt(p.damageSources().generic(), 12.0F);
            });
         }
      }, 8, 11));
      this.supports("mending", Skills.Skill.MENDING_LIGHT, 2, 8);
      this.supports("warding", Skills.Skill.WARDING_SHELL, 2, 8, 30);
      this.supports("hymn", Skills.Skill.BATTLE_HYMN, 2, 14);
      this.supports("waters", Skills.Skill.CLEAR_WATERS, 2, 8);
      this.supports("aureole", Skills.Skill.AUREOLE, 2, 8);
      this.supports("none-shall-fall", Skills.Skill.NONE_SHALL_FALL, 3, 12, 40);
      this.page("path-attack", StatusScreen.Page.JOB);
      this.supportPage("path-support", StatusScreen.Page.JOB);
      this.supportPage("support-skills", StatusScreen.Page.SKILLS);
      this.page("skills", StatusScreen.Page.SKILLS);
      this.page("mastery", StatusScreen.Page.MASTERY);
   }

   private void cast(String name, boolean behind, String metal, String spell, String mark, int... shots) {
      int hold = shots[shots.length - 1] > 50 ? 110 : 21;
      this.views.add(new View(name, behind, p -> {
         MageStage.hunter(p, metal, spell);
         MageStage.creature(p, 0.0, 6.0, mark);
         MageStage.creature(p, 2.2, 7.0, null);
         MageStage.creature(p, -2.6, 7.6, null);
      }, t -> key(0, t < hold), shots));
   }

   /** Weapon skills frame by frame, from both cameras, with a log line for each tick an animation runs: -Panims. */
   private void anims() {
      if ("poses".equals(System.getProperty("sololeveling.mageshots.only"))) {
         this.poses();
         return;
      }
      if ("clips".equals(System.getProperty("sololeveling.mageshots.only"))) {
         // what Punchy's swings look like, to pick from
         for (String clip : "attack_1 attack_2 attack_3 attack_4 attack_5 attack_combo_double_1 attack_combo_double_2 attack_critical attack_mace attack_spear_v2 attack_trident use_trident_throw use_trident_throw_riptide new_punch_attack throw_item attack_test sword_pose hand_in_sword".split(" ")) {
            this.views.add(new View("clip-" + clip, false, p -> {
               MageStage.armed(p, "silentgear:katana=silentgear:katana_blueprint", null);
               MageStage.creature(p, 0.0, 2.6, null);
            }, t -> {
               if (t == 2) {
                  try {
                     SkillHands.play(clip, 0.08F);
                  } catch (ReflectiveOperationException e) {
                     LOG.error(P + "clip " + clip, e);
                  }
               }
            }, 3, 5, 7, 9, 11, 13, 16, 19, 23, 28, 34, 42));
         }
         return;
      }
      String katana = "silentgear:katana=silentgear:katana_blueprint", greatsword = "sgexpansion:greatsword=sgexpansion:greatsword_blueprint";
      boolean eyesOnly = "eyes".equals(System.getProperty("sololeveling.mageshots.only"));
      if ("all".equals(System.getProperty("sololeveling.mageshots.only"))) {
         // every skill through the eyes; the weapon moves share a cooldown, so a scroll's skill or two stands between them
         String claymore = "paladins:diamond_claymore", rapier = "sgexpansion:rapier=sgexpansion:rapier_blueprint", spear = "silentgear:spear=silentgear:spear_blueprint";
         String[][] all = {{"swift", katana, null}, {"slice", katana, "rogues:slice_and_dice"}, {"shadow", katana, "rogues:shadow_step"}, {"flurry", claymore, null},
            {"vanish", katana, "rogues:vanish"}, {"mutilate", katana, "rogues:mutilate"}, {"thrust", rapier, null}, {"powder", katana, "rogues:shock_powder"},
            {"shout", greatsword, "rogues:shout"}, {"impale", spear, null}, {"charge", greatsword, "rogues:charge"}, {"mortal", greatsword, "rogues:mortal_strike"},
            {"slam", "sgexpansion:warhammer=sgexpansion:warhammer_blueprint", null}, {"throw", greatsword, "rogues:throw"}, {"stand", greatsword, "rogues:last_stand"}, {"whirl", "rogues:diamond_double_axe", null},
            {"broken", greatsword, "rogues:mortal_strike"}, {"smash", "minecraft:mace", null}, {"trap", katana, "rogues:bear_trap"},
            {"net", katana, "rogues:throw_net"}, {"cleave", "silentgear:axe=silentgear:axe_blueprint", null}, {"knives", "silentgear:dagger=silentgear:dagger_blueprint", null},
            {"swipe", "sgexpansion:scythe=sgexpansion:scythe_blueprint", null}};
         String some = System.getProperty("sololeveling.mageshots.some", "");
         for (String[] one : all) {
            if (!some.isEmpty() && !List.of(some.split(",")).contains(one[0])) {
               continue;
            }
            this.anim(one[0], one[1], one[2], false);
         }
         return;
      }
      for (boolean behind : eyesOnly ? new boolean[] {false} : new boolean[] {true, false}) {
         String eye = behind ? "" : "-eyes";
         this.anim("move" + eye, katana, null, behind);
         this.anim("slice" + eye, katana, "rogues:slice_and_dice", behind);
         this.anim("mutilate" + eye, katana, "rogues:mutilate", behind);
         this.anim("shout" + eye, greatsword, "rogues:shout", behind);
         this.anim("mortal" + eye, greatsword, "rogues:mortal_strike", behind);
         this.anim("thrust" + eye, "sgexpansion:rapier=sgexpansion:rapier_blueprint", null, behind);
         this.anim("slam" + eye, greatsword, null, behind);
         this.anim("whirl" + eye, "sgexpansion:battleaxe=sgexpansion:battleaxe_blueprint", null, behind);
         this.anim("impale" + eye, "silentgear:spear=silentgear:spear_blueprint", null, behind);
         this.anim("throw" + eye, greatsword, "rogues:throw", behind);
      }
   }

   /** Our own arm clips by name, from poses.txt in the game directory: a line "view weapon clip" films one clip through, more clips a picture each. */
   private void poses() {
      List<String> lines;
      try {
         lines = java.nio.file.Files.readAllLines(java.nio.file.Path.of("poses.txt"));
      } catch (java.io.IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
      for (String line : lines) {
         String[] part = line.trim().split(" +");
         if (part.length < 3) {
            continue;
         }
         int clips = part.length - 2, every = clips == 1 ? 1000 : 10;
         int[] shots = new int[12];
         for (int i = 0; i < 12; i++) {
            shots[i] = clips == 1 ? 3 + i * 2 : 11 + i * 10;
         }
         this.views.add(new View(part[0], false, p -> {
            MageStage.armed(p, part[1], null);
            MageStage.creature(p, 0.0, 2.6, null);
         }, t -> {
            if (t >= 2 && (t - 2) % every == 0 && (t - 2) / every < clips) {
               try {
                  SkillHands.play(part[2 + (t - 2) / every], 0.08F);
               } catch (ReflectiveOperationException e) {
                  LOG.error(P + line, e);
               }
            }
         }, shots));
      }
   }

   private void anim(String name, String weapon, String skill, boolean behind) {
      this.views.add(new View(name, behind, p -> {
         MageStage.armed(p, weapon, skill);
         MageStage.creature(p, 0.0, 2.6, null);
      }, t -> {
         Minecraft mc = Minecraft.getInstance();
         KeyMapping key = skill == null ? mc.options.keyUse : mc.options.keyHotbarSlots[1];
         boolean down = t >= 10 && t < (name.startsWith("held") ? 24 : name.matches("(flurry|smash|stand|mortal|thrust|slam|whirl|impale|throw|net|cleave|trap).*") ? 32 : 14);
         if (t == 10) {
            KeyMapping.click(key.getKey());
         }
         key.setDown(down);
         try {
            Object anim = Class.forName("dev.kosmx.playerAnim.impl.IAnimatedPlayer").getMethod("playerAnimator_getAnimation").invoke(mc.player);
            if ((Boolean)anim.getClass().getMethod("isActive").invoke(anim)) {
               LOG.info(P + "{} tick {}: animating, first person {}", name, t, anim.getClass().getMethod("getFirstPersonMode").invoke(anim));
            }
         } catch (ReflectiveOperationException e) {
            LOG.error(P + "no animation state", e);
         }
      }, name.matches("impale|throw|stand|net") ? new int[] {12, 16, 22, 30, 32, 33, 34, 35, 37, 39, 42, 46} : new int[] {8, 12, 14, 16, 18, 20, 22, 24, 26, 30, 34, 38}));
   }

   /** Any two weapons as a pair (DualGrip), swung with the real attack key: -Ppairs. */
   private void pairs() {
      String katana = "silentgear:katana=silentgear:katana_blueprint", scythe = "sgexpansion:scythe=sgexpansion:scythe_blueprint";
      this.skills("skills-katana", katana, "rogues:slice_and_dice", "rogues:shadow_step", "rogues:vanish", "rogues:mutilate");
      this.skills("skills-greatsword", "sgexpansion:greatsword=sgexpansion:greatsword_blueprint", "rogues:throw", "rogues:charge", "rogues:mortal_strike", "rogues:last_stand");
      this.skills("skills-none", katana);
      this.swing("claymore-alone", "paladins:diamond_claymore", "", true);
      this.swing("claymores", "paladins:diamond_claymore", "paladins:diamond_claymore", true);
      this.swing("claymores-eyes", "paladins:diamond_claymore", "paladins:diamond_claymore", false);
      this.swing("hammers", "paladins:diamond_great_hammer", "paladins:diamond_great_hammer", true);
      this.swing("katanas", katana, katana, true);
      this.swing("katanas-eyes", katana, katana, false);
      this.swing("scythes", scythe, scythe, true);
      this.swing("claymore-sword", "paladins:diamond_claymore", "minecraft:diamond_sword", true);
   }

   /** The bar with the weapon's move and skills, one cast with the second number key, then the skill screen. */
   private void skills(String name, String weapon, String... skills) {
      this.views.add(new View(name, false, p -> MageStage.skills(p, weapon, skills), t -> {
         Minecraft mc = Minecraft.getInstance();
         if (t == 45 || t == 48) {
            mc.options.keyHotbarSlots[1].setDown(t == 45);
            KeyMapping.click(mc.options.keyHotbarSlots[1].getKey());
         } else if (t == 75) {
            try {
               mc.setScreen((Screen)Class.forName("com.sgexpansion.client.StaffSpellScreen").getConstructor().newInstance());
            } catch (ReflectiveOperationException e) {
               LOG.error(P + "no skill screen", e);
            }
         }
      }, 40, 52, 60, 90));
   }

   private void swing(String name, String main, String off, boolean behind) {
      int[] shots = {-1, 7, 10, 13, 16, 19, 22, 25, 28, 31, 34, 37, 40, 43, 46};
      float[] health = {-1.0F};
      this.views.add(new View(name, behind, p -> {
         MageStage.pair(p, main, off);
         MageStage.creature(p, 0.0, 2.4, null);
      }, t -> {
         Minecraft mc = Minecraft.getInstance();
         mc.options.keyAttack.setDown(t < 80);
         if (t < 80) {
            KeyMapping.click(mc.options.keyAttack.getKey());
         }
         for (var e : mc.level.entitiesForRendering()) {
            if (e instanceof net.minecraft.world.entity.monster.Husk husk && husk.getHealth() != health[0]) {
               LOG.info(P + "{} tick {}: husk {} -> {}, hands {} | {}", name, t, health[0], husk.getHealth(), mc.player.getMainHandItem(), mc.player.getOffhandItem());
               health[0] = husk.getHealth();
            }
         }
      }, shots[1], shots[2], shots[3], shots[4], shots[5], shots[6], shots[7], shots[8], shots[9], shots[10], shots[11], shots[12], shots[13], shots[14]));
   }

   private void skill(String name, Skills.Skill skill, boolean behind, int... shots) {
      this.views.add(new View(name, behind, p -> {
         MageStage.hunter(p, SKY, "wizards:arcane_bolt", "sgexpansion:static_dart", "wizards:arcane_beam");
         MageStage.creature(p, 0.0, 7.0, skill == Skills.Skill.EMBER_FIELD ? "FROST" : null);
         MageStage.creature(p, 2.2, 8.0, null);
      }, t -> {
         Minecraft mc = Minecraft.getInstance();
         if (t == 0) {
            mc.getSingleplayerServer().execute(() -> MageStage.skill(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst(), skill));
         }
      }, shots));
   }

   /** A Support Mage's skill, seen from behind on the caster. */
   private void supports(String name, Skills.Skill skill, int... shots) {
      this.views.add(new View(name, true, p -> {
         MageStage.hunter(p, SKY, "paladins:heal", "paladins:flash_heal", "paladins:circle_of_healing");
         MageStage.support(p);
      }, t -> {
         Minecraft mc = Minecraft.getInstance();
         if (t == 0) {
            mc.getSingleplayerServer().execute(() -> MageStage.skill(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst(), skill));
         }
      }, shots));
   }

   private void supportPage(String name, StatusScreen.Page page) {
      this.views.add(new View(name, false, p -> {
         MageStage.hunter(p, SKY, "paladins:heal");
         MageStage.support(p);
      }, t -> {
         if (t == 0) {
            Minecraft.getInstance().setScreen(new StatusScreen(page));
         }
      }, 20));
   }

   private void page(String name, StatusScreen.Page page) {
      this.views.add(new View(name, false, p -> MageStage.hunter(p, SKY, "wizards:arcane_bolt"), t -> {
         if (t == 0) {
            Minecraft.getInstance().setScreen(new StatusScreen(page));
         }
      }, 20));
   }

   /** Holds or lets go of the key of a spell on Spell Engine's bar, as a finger would. */
   private static void key(int slot, boolean down) {
      try {
         Class<?> bar = Class.forName("net.spell_engine.client.input.SpellHotbar");
         List<?> slots = (List<?>)bar.getField("slots").get(bar.getField("INSTANCE").get(null));
         if (slot >= slots.size()) {
            if (down) {
               LOG.warn(P + "the spell bar has no slot {}", slot + 1);
            }
            return;
         }
         Object s = slots.get(slot);
         KeyMapping key = (KeyMapping)s.getClass().getMethod("getKeyBinding", Options.class).invoke(s, Minecraft.getInstance().options);
         key.setDown(down);
      } catch (ReflectiveOperationException e) {
         LOG.error(P + "no spell bar", e);
      }
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (!this.worldStarted) {
         if (mc.getOverlay() == null && mc.level == null && ++this.titleTicks == 60) {
            this.worldStarted = true;
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1600, 900);
            this.startWorld(mc);
         }
         return;
      }
      if (this.done) {
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null || mc.screen instanceof LevelLoadingScreen) {
         if (++this.waitTicks > 20 * 300) {
            LOG.error(P + "the world did not load");
            this.done = true;
            mc.stop();
         }
         return;
      }
      if (mc.screen != null && mc.screen.getClass().getName().startsWith("punchy")) {
         mc.setScreen(null); // Punchy Moves offers its animation pack over the first pictures
      }
      if (this.worldTicks == 0) {
         // far from the middle of the world, where the Hollow Crown builds its Citadel in the whole pack
         mc.getSingleplayerServer().execute(() -> {
            ServerPlayer player = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
            player.teleportTo(player.serverLevel(), SPOT, -60.0, 0.5, Set.of(), 0.0F, 6.0F);
         });
      }
      if (++this.worldTicks < 200) {
         return;
      }
      if (this.index >= this.views.size()) {
         this.done = true;
         LOG.info(P + "done");
         mc.stop();
         return;
      }
      View view = this.views.get(this.index);
      if (this.tick == 0) {
         this.ready.set(false);
         mc.setScreen(null);
         mc.gui.getChat().clearMessages(true);
         mc.getToasts().clear();
         mc.options.renderDistance().set(8);
         mc.options.guiScale().set(3);
         mc.options.setCameraType(view.behind ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
         mc.resizeDisplay();
         mc.getSingleplayerServer().execute(() -> {
            try {
               ServerPlayer player = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
               player.setGameMode(GameType.SURVIVAL);
               player.serverLevel().setDayTime(6000);
               player.server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, player.server);
               player.server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, player.server);
               player.teleportTo(player.serverLevel(), SPOT, -60.0, 0.5, Set.of(), 0.0F, 6.0F);
               view.setUp.accept(player);
               LOG.info(P + "view {}", view.name);
            } catch (RuntimeException e) {
               LOG.error(P + "view " + view.name + " failed", e);
            }
            this.ready.set(true);
         });
         this.tick = -1;
         return;
      }
      if (this.tick == -1) {
         if (this.ready.get()) {
            this.tick = 1;
         }
         return;
      }
      mc.player.getInventory().selected = 0; // a turn of the wheel over the window must not empty the hand
      // 50 ticks for the staff to come up, the level-up banner to go and the world to be drawn
      int t = this.tick++ - 50;
      if (t < 0) {
         return;
      }
      view.play.accept(t);
      for (int i = 0; i < view.shots.length; i++) {
         if (view.shots[i] == t) {
            String name = String.format("mage-%02d-%s-%d.png", this.index + 1, view.name, i + 1);
            Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
         }
      }
      if (t > view.shots[view.shots.length - 1] + 5) {
         key(0, false);
         this.tick = 0;
         this.index++;
      }
   }

   private void startWorld(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            LOG.warn(P + "could not clear the old world", e);
         }
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(1L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }
}
