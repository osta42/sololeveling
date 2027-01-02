package com.huntercampaign.chapters;

import com.huntercampaign.people.Folk;
import com.huntercampaign.people.Stance;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.Vec3;

/** Kingswake: docs/campaign/CHAPTER-7.md. The texts stand in talk/c7_*.json. */
final class Ending7 {
   private Ending7() {
   }

   static void init() {
      pass();
      west();
      bridge();
      doors();
      up();
      throne();
      who();
   }

   // ---------------------------------------------------------------- what they do for you

   /** "ending.mend", "ending.heal": out of a talk. */
   static void act(ServerPlayer hunter, String act) {
      switch (act) {
         case "ending.mend" -> mend(hunter);
         case "ending.heal" -> {
            heal(hunter);
            if (com.huntercampaign.Story.of(hunter).get("c7.bottles").isEmpty()) {
               com.huntercampaign.Story.of(hunter).set("c7.bottles", "4");
               for (int i = 0; i < 4; i++) {
                  hunter.getInventory().placeItemBackInInventory(PotionContents.createItemStack(Items.POTION, Potions.STRONG_HEALING));
               }
            }
         }
         default -> com.huntercampaign.Campaign.LOG.warn("[campaign ending] a talk wants {}, which nobody knows", act);
      }
   }

   /** What the hunter wears and holds is whole again. */
   static void mend(ServerPlayer hunter) {
      for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
         ItemStack one = hunter.getItemBySlot(slot);
         if (one.isDamageableItem() && one.has(DataComponents.DAMAGE)) {
            one.setDamageValue(0);
         }
      }
      hunter.level().playSound(null, hunter.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.7F, 1.0F);
   }

   static void heal(ServerPlayer hunter) {
      hunter.setHealth(hunter.getMaxHealth());
      hunter.getFoodData().eat(20, 1.0F);
      hunter.level().playSound(null, hunter.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.NEUTRAL, 0.8F, 1.1F);
   }

   // ---------------------------------------------------------------- 1. who came

   /** Everybody who is there by what was chosen, and the talk each has at this step; who stands where about a spot. */
   static Map<String, String> crowd(Play p, String spot, boolean camp) {
      return crowd(p, spot, camp, 1.0);
   }

   /** way: 1 before the spot as it looks, -1 behind it. They stand in a wide half circle, two deep. */
   static Map<String, String> crowd(Play p, String spot, boolean camp, double way) {
      Map<String, String> here = new LinkedHashMap<>();
      var story = p.story();
      here.put("marrit", "c7_marrit");
      here.put("hesper", "c7_hesper");
      if (!story.holds("e.ruddock=town")) {
         here.put("ruddock", "c7_ruddock");
      } else {
         here.put("folk10", "c7_keeper");
         here.put("ansel", "c7_ansel");
      }
      if (story.holds("e.wat=town")) {
         here.put("wat", "c7_wat");
      }
      if (story.holds("e.ivo=asked")) {
         here.put("ivo", "c7_ivo");
      }
      here.put("folk14", "c7_crane");
      here.put("folk13", "c7_slate");
      double[][] at = camp ? new double[][] {{5, 0}, {4, 4}, {3, -5}, {0, 6}, {7, 3}, {8, -3}, {1, -7}, {6, -6}, {-2, 8}} : arc(way);
      Stance[] holds = {Stance.ARMS_FOLDED, Stance.STAND, Stance.HANDS_BACK, Stance.STAND, Stance.STAND, Stance.LISTEN, Stance.CHAT, Stance.LEAN, Stance.STAND};
      int i = 0;
      for (String who : here.keySet()) {
         EndingFolk.bring(p, who, spot, at[i][0], at[i][1], holds[i]);
         i++;
      }
      return here;
   }

   private static double[][] arc(double way) {
      double[][] at = new double[9][];
      int[] order = {-20, 20, 50, -50, 0, 75, -75, 36, -36};
      for (int i = 0; i < 9; i++) {
         double a = Math.toRadians(order[i]), r = i == 4 || i > 6 ? 7.0 : 5.0;
         at[i] = new double[] {Math.cos(a) * r * way, Math.sin(a) * r};
      }
      return at;
   }

   private static void pass() {
      Scene s = Ending6.scene("c7_pass", "vale.mouth");
      s.way("vale.mouth");
      s.until("near the camp", p -> p.at("vale.mouth", 46.0));
      s.sky(1000L, 200, 300L, 10500L);
      s.stand(p -> p.notes.put("crowd", crowd(p, "vale.mouth", true)));
      s.until("in the camp", p -> p.at("vale.mouth", 13.0));
      s.way().card("CHAPTER SEVEN", "KINGSWAKE").pause(80);
      s.say("marrit", "c7_marrit", "late").say("tess", "c7_all", "army");
      s.stand(p -> {
         p.way("@marrit");
         p.aim("Talk to them, then tell Marrit you are ready");
      });
      s.until("use all", p -> {
      }, p -> round(p, "c7.go=yes"));
      s.aim("").way().say("marrit", "c7_marrit", "go");
      s.when("e.ivo=stays", w -> w.say("tess", "c7_all", "lamp"));
      s.when("e.work=used", w -> w.say("tess", "c7_all", "hill"));
      s.done().add();
   }

   /** One tick of a round: whoever is used has their talk; true once the story holds this and nobody speaks. */
   @SuppressWarnings("unchecked")
   private static boolean round(Play p, String holds) {
      if (p.talking()) {
         return false;
      }
      p.notes.put("talk.left", true); // whoever is used here is meant for the scene
      // the letter at the bottom of the bag comes first
      String bag = p.story().holds("e.ivo=asked") ? EndingFolk.of("ivo") : "tess", letter = EndingSides.talk(p.hunter, p.actor(bag));
      if (!letter.isEmpty() && p.used(bag)) {
         p.open(bag, letter);
         return false;
      }
      for (var one : ((Map<String, String>)p.notes.get("crowd")).entrySet()) {
         if (p.used(EndingFolk.of(one.getKey()))) {
            p.open(EndingFolk.of(one.getKey()), one.getValue());
            return false;
         }
      }
      if (p.story().holds(holds)) {
         p.notes.remove("talk.left");
         return true;
      }
      return false;
   }

   // ---------------------------------------------------------------- 2. to 5.

   private static void west() {
      Scene s = Ending6.scene("c7_west", "vale.gate");
      s.way("vale.gate");
      s.until("through the gate", p -> {
         if (p.at("vale.gate", 60.0) && p.notes.putIfAbsent("gate", 1) == null) {
            p.say("tess", "c7_all", "gate");
         }
         return p.hunter.position().horizontalDistance() < 640.0 || p.at("vale.gate", 8.0);
      });
      s.way().pause(40).say("tess", "c7_all", "pretty").say("tess", "c7_all", "leaf");
      s.done().add();
   }

   private static void bridge() {
      Scene s = Ending6.scene("c7_bridge", "keep.warden");
      s.way("keep.warden");
      s.until("before the causeway", p -> EndingWatch.won(p.hunter, "boss.0") || p.at("keep.front", 40.0) || p.at("keep.warden", 60.0));
      s.act(p -> {
         if (EndingWatch.won(p.hunter, "boss.0")) {
            p.say("tess", "c7_all", "been");
         } else {
            EndingProps.tread(p, "keep.front", 7);
            EndingFolk.bring(p, "hesper", "keep.front", 3.0, 4.0, Stance.ARMS_FOLDED);
            p.say(EndingFolk.of("hesper"), "c7_hesper", "wreath");
         }
      });
      s.pause(90);
      s.run("she says more", 2, p -> {
         if (!EndingWatch.won(p.hunter, "boss.0")) {
            p.say(EndingFolk.of("hesper"), "c7_hesper", "wreath2");
         }
      }, p -> false, p -> {
      });
      s.until("the causeway", p -> EndingWatch.won(p.hunter, "boss.0"));
      s.way().pause(60).done().add();
   }

   /** Fights in the small list, in any order; the mark goes on to the next one that stands. */
   private static boolean fights(Play p, int[] bosses, String... spots) {
      String next = "";
      boolean all = true;
      for (int i = 0; i < bosses.length; i++) {
         if (EndingWatch.won(p.hunter, "boss." + bosses[i])) {
            Ending6.box(p, i);
         } else {
            all = false;
            next = next.isEmpty() ? spots[i] : next;
         }
      }
      if (next.isEmpty()) {
         p.way();
      } else {
         p.way(next);
      }
      return all;
   }

   private static void doors() {
      Scene s = Ending6.scene("c7_doors", "keep.court");
      s.list("The courtyard", "The great hall");
      s.until("the front door", p -> fights(p, new int[] {1, 2}, "keep.court", "keep.hall"));
      s.list().way("keep.door");
      s.until("in the hall", p -> p.at("keep.door", 26.0) || p.at("keep.hall", 22.0));
      s.act(p -> crowd(p, "keep.door", false));
      s.way().pause(30).sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, "keep.door", 1.4F, 0.5F).pause(24);
      s.when("e.ruddock=town", w -> w.say("folk10", "c7_keeper", "door"));
      s.when("!e.ruddock=town", w -> w.say("ruddock", "c7_ruddock", "door"));
      s.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, "keep.door", 1.4F, 0.6F).say("marrit", "c7_marrit", "door");
      s.when("e.ivo=home", w -> EndingFolk.talk(w, "marrit", "c7_letter", "c7.letter"));
      s.done().add();
   }

   private static void up() {
      Scene s = Ending6.scene("c7_up", "keep.chapel");
      s.list("The chapel", "The upper hall", "The throne room");
      s.until("up", p -> {
         boolean all = fights(p, new int[] {3, 4, 5}, "keep.chapel", "keep.upper", "keep.throne");
         if (Ending6.boxed(p, 0) && !Ending6.boxed(p, 1) && p.at("keep.chapel", 18.0) && p.notes.putIfAbsent("rest", p.age) == null) {
            EndingFolk.bring(p, "hesper", "keep.chapel", -5.0, 3.0, Stance.LEAN);
         }
         if (p.notes.get("rest") instanceof Integer since && p.age == since + 30) {
            heal(p.hunter);
            p.say(EndingFolk.of("hesper"), "c7_hesper", "stairs");
         }
         return all;
      });
      s.list().way().done().add();
   }

   // ---------------------------------------------------------------- 6. by the throne

   private static void throne() {
      Scene s = Ending6.scene("c7_throne", "keep.throne");
      s.way("keep.throne");
      s.until("in the throne room", p -> p.at("keep.throne", 15.0));
      s.way().pause(50);
      s.mark("greer");
      s.act(p -> {
         EndingFolk.bring(p, "greer", "keep.steps", 0.0, 2.0, 0.0F, Stance.SIT);
         EndingProps.lamp(p, p.spot("keep.steps"), 0.6, 0.6);
      });
      s.pause(10).sound(SoundEvents.PLAYER_ATTACK_WEAK, "@greer", 1.0F, 0.6F).pause(14).sound(SoundEvents.PLAYER_ATTACK_WEAK, "@greer", 1.0F, 0.55F).pause(20);
      s.when("e.trust=yes", w -> EndingFolk.talk(w, "greer", "c7_greer_yes", "c7.greer"));
      s.when("e.trust=no,!c7.greer", w -> {
         EndingFolk.talk(w, "greer", "c7_greer_no", "c7.drew=yes");
         for (int i = 1; i <= 3; i++) {
            blow(w, i);
         }
         w.act(p -> EndingFolk.stance(p, "greer", Stance.YIELD)).pause(30);
         EndingFolk.talk(w, "greer", "c7_greer_end", "c7.greer");
      });
      s.when("e.wat=greer", w -> {
         w.act(p -> EndingFolk.bring(p, "wat", "keep.steps", -1.0, -4.0, 0.0F, Stance.STAND));
         w.say("wat", "c7_all", "counted");
      });
      s.pause(20).bell(1.0F).sound(SoundEvents.DEEPSLATE_BREAK, "", 1.0F, 0.5F).pause(50);
      s.say("tess", "c7_all", "floor").say("tess", "c7_all", "floor2");
      s.done().add();
   }

   /** One of her three blows: each can be read, each is slower than the one before, and none can kill. */
   private static void blow(Scene s, int n) {
      int wind = 16 + n * 8;
      s.run("blow " + n, 300, p -> {
         EndingFolk.stance(p, "greer", Stance.READY);
         if (p.actor("greer") instanceof Folk greer) {
            Vec3 by = p.hunter.position().subtract(greer.position()).multiply(1.0, 0.0, 1.0);
            if (by.length() > 2.6) {
               Vec3 to = EndingSpots.free(p.level(), p.hunter.position().subtract(by.normalize().scale(1.8)), 2);
               if (to != null) {
                  greer.walk(to, 0.0F, 2.4 - n * 0.4).hold(Stance.READY);
               }
            }
         }
         p.notes.remove("wound");
      }, p -> strike(p, wind), p -> {
      });
      s.say("greer", "c7_all", "blow." + n);
   }

   private static boolean strike(Play p, int wind) {
      if (!(p.actor("greer") instanceof Folk greer)) {
         return true;
      }
      if (!(p.notes.get("wound") instanceof Integer since)) {
         if (greer.there() || p.age > 120) {
            p.notes.put("wound", p.age);
            greer.face(p.hunter).hold(Stance.WIND);
            p.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), "@greer", 0.8F, 0.9F);
         }
         return false;
      }
      int on = p.age - since;
      if (on == wind) {
         greer.hold(Stance.LUNGE);
         p.sound(SoundEvents.PLAYER_ATTACK_SWEEP, "@greer", 1.0F, 0.8F);
         Vec3 by = p.hunter.position().subtract(greer.position());
         if (by.horizontalDistance() < 3.4 && Math.abs(by.y) < 2.0) {
            if (p.hunter.isBlocking()) {
               p.sound(SoundEvents.SHIELD_BLOCK, "", 1.0F, 1.0F);
            } else {
               p.hunter.setHealth(Math.max(p.hunter.getMaxHealth() * 0.1F, p.hunter.getHealth() - p.hunter.getMaxHealth() * 0.12F));
               p.hunter.level().broadcastDamageEvent(p.hunter, p.hunter.damageSources().generic());
               p.sound(SoundEvents.PLAYER_HURT, "", 1.0F, 1.0F);
            }
            p.hunter.knockback(0.5, -by.x, -by.z);
            p.hunter.hurtMarked = true;
         }
      } else if (on == wind + 8) {
         greer.hold(Stance.REEL);
      }
      return on > wind + 34;
   }

   // ---------------------------------------------------------------- 7. the last door

   private static void who() {
      Scene s = Ending6.scene("c7_who", "keep.stone");
      s.way("keep.stone");
      s.until("in the great hall", p -> p.at("keep.stone", 12.0) || p.at("keep.hall", 12.0));
      s.act(p -> {
         crowd(p, "keep.stone", false, -1.0);
         EndingProps.lamp(p, p.spot("keep.stone"), -3.6, 2.6);
         EndingProps.lamp(p, p.spot("keep.stone"), -3.6, -2.6);
         if (p.story().holds("e.trust=yes")) {
            EndingFolk.bring(p, "greer", "keep.stone", -7.5, 2.4, Stance.HANDS_BACK);
         }
         if (p.story().holds("e.wat=greer")) {
            EndingFolk.bring(p, "wat", "keep.stone", -7.5, 3.8, Stance.STAND);
         }
      });
      s.act(p -> EndingFolk.look(p));
      s.way().pause(30);
      EndingFolk.talk(s, "tess", "c7_who", "c7.with");
      for (String who : java.util.List.of("marrit", "ruddock", "greer", "ivo")) {
         s.when("c7.with=" + who, w -> EndingFolk.say(w, who, "c7_all", "chosen." + who));
      }
      s.when("!c7.with=tess", w -> w.say("tess", "c7_all", "lid"));
      s.when("c7.with=tess", w -> w.say("tess", "c7_all", "chosen.tess"));
      s.bell(1.0F).pause(40).card("KINGSWAKE", "END OF CHAPTER SEVEN").pause(90);
      s.done().add();
   }
}
