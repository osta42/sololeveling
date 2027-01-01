package com.huntercampaign.client;

import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import java.util.ArrayList;
import java.util.List;

/**
 * The bodies of Ruddock's people as plain numbers, as {@link TessParts}, each on a sheet of its own. One can tell them apart
 * by outline alone: the bare-armed one with the cleaver, the one behind somebody's front door, the hooded thin one, the
 * bundled one with the lantern, the tall hat; and the Weigher, who is as wide as two.
 */
public final class FoeParts {
   public static final int W = 128, H = 128;

   private FoeParts() {
   }

   /** Head, trunk, arms and legs; {@code thin}: arms of three instead of four. */
   private static List<Part> body(boolean thin, float coat) {
      int arm = thin ? 3 : 4;
      return new ArrayList<>(List.of(
         new Part("head", "", 0, 0, 0, new Box(0, 0, -4, -8, -4, 8, 8, 8, 0)),
         new Part("hat", "", 0, 0, 0, new Box(32, 0, -4, -8, -4, 8, 8, 8, 0.3F)),
         new Part("body", "", 0, 0, 0, new Box(0, 16, -4, 0, -2, 8, 12, 4, 0)),
         new Part("coat", "body", 0, 0, 0, new Box(24, 16, -4, 0, -2, 8, 12, 4, coat)),
         new Part("right_arm", "", -5, 2, 0, new Box(48, 16, thin ? -2 : -3, -2, -2, arm, 12, 4, 0)),
         new Part("left_arm", "", 5, 2, 0, new Box(64, 16, -1, -2, -2, arm, 12, 4, 0)),
         new Part("right_cuff", "right_arm", 0, 0, 0, new Box(80, 16, thin ? -2 : -3, 5, -2, arm, 4, 4, 0.28F)),
         new Part("left_cuff", "left_arm", 0, 0, 0, new Box(96, 16, -1, 5, -2, arm, 4, 4, 0.28F)),
         new Part("right_leg", "", -1.9F, 12, 0, new Box(0, 32, -2, 0, -2, 4, 12, 4, 0)),
         new Part("left_leg", "", 1.9F, 12, 0, new Box(16, 32, -2, 0, -2, 4, 12, 4, 0)),
         new Part("right_boot", "right_leg", 0, 0, 0, new Box(32, 32, -2, 6, -2, 4, 6, 4, 0.3F)),
         new Part("left_boot", "left_leg", 0, 0, 0, new Box(48, 32, -2, 6, -2, 4, 6, 4, 0.28F)),
         new Part("belt", "body", 0, 0, 0, new Box(0, 48, -4, 9.6F, -2, 8, 2, 4, coat + 0.2F))));
   }

   /** A coat's tails, this long. */
   private static void tails(List<Part> to, int long_) {
      to.add(new Part("skirt_right", "body", -2.1F, 11.6F, -2.3F, new Box(64, 32, -2, 0, -0.5F, 4, long_, 1, 0)));
      to.add(new Part("skirt_left", "body", 2.1F, 11.6F, -2.3F, new Box(74, 32, -2, 0, -0.5F, 4, long_, 1, 0)));
      to.add(new Part("skirt_back", "body", 0, 11.6F, 2.3F, new Box(84, 32, -4, 0, -0.5F, 8, long_, 1, 0.1F)));
      to.add(new Part("side_right", "body", -4.4F, 11.6F, 0, new Box(102, 32, -0.5F, 0, -2, 1, long_, 4, 0.05F)));
      to.add(new Part("side_left", "body", 4.4F, 11.6F, 0, new Box(112, 32, -0.5F, 0, -2, 1, long_, 4, 0.05F)));
   }

   private static Part grip(int long_) {
      return new Part("handle", "right_arm", -1, 9.2F, 0, new Box(24, 48, -0.5F, -0.5F, -3, 1, 1, long_, 0.12F));
   }

   public static final List<Part> SWORD = sword(), SHIELD = shield(), WAITER = waiter(), COLD = cold(), OVERSEER = overseer(), CAPTIVE = captive(), WEIGHER = weigher();

   private static List<Part> sword() {
      List<Part> all = body(false, 0.35F);
      all.add(new Part("paunch", "body", 0, 4.6F, -2.3F, new Box(32, 64, -3.5F, 0, -1.6F, 7, 6, 2, 0.2F)));
      all.add(new Part("apron", "body", 0, 11.4F, -2.7F, new Box(56, 64, -3.5F, 0, -0.5F, 7, 7, 1, 0)));
      all.add(new Part("pad", "right_arm", 0, 0, 0, new Box(76, 64, -4, -2.9F, -2.5F, 5, 4, 5, 0.1F)));
      all.add(new Part("moustache", "head", 0, -2.1F, -4.2F, new Box(96, 64, -2.5F, 0, -0.5F, 5, 2, 1, 0)));
      all.add(grip(5));
      all.add(new Part("guard", "handle", 0, 0, 0, new Box(40, 48, -1, -1.5F, -4, 2, 3, 1, 0)));
      all.add(new Part("blade", "handle", 0, 0, -4, new Box(0, 64, -0.5F, -1.5F, -14, 1, 3, 14, -0.08F)));
      all.add(new Part("blade_tip", "handle", 0, 0, -18, new Box(0, 84, -0.5F, -1.0F, -3, 1, 3, 3, 0.05F)));
      return List.copyOf(all);
   }

   private static List<Part> shield() {
      List<Part> all = body(false, 0.45F);
      tails(all, 5);
      all.add(new Part("brim", "head", 0, -6.2F, 0, new Box(56, 64, -6, 0, -6, 12, 1, 12, 0)));
      all.add(new Part("crown", "head", 0, -9.6F, 0, new Box(56, 78, -4, 0, -4, 8, 4, 8, 0.55F)));
      all.add(new Part("door", "left_arm", 1.0F, 10.2F, -2.6F, new Box(0, 64, -5.5F, -9, -1, 11, 19, 1, 0)));
      all.add(new Part("knob", "door", 3.9F, 1.0F, -1.0F, new Box(26, 64, -0.5F, -0.5F, -1, 1, 1, 1, 0.15F)));
      all.add(grip(3));
      all.add(new Part("club", "handle", 0, 0, -3, new Box(0, 86, -1, -1, -9, 2, 2, 9, 0.1F)));
      return List.copyOf(all);
   }

   private static List<Part> waiter() {
      List<Part> all = body(true, 0.3F);
      tails(all, 10);
      all.add(new Part("hood", "head", 0, 0, 0, new Box(56, 64, -4, -8, -4, 8, 8, 8, 0.65F)));
      all.add(new Part("hood_tip", "head", 0, -7.0F, 4.2F, new Box(92, 64, -2, 0, 0, 4, 5, 3, 0)));
      all.add(new Part("cape", "body", 0, -0.4F, 0, new Box(56, 82, -5, 0, -3, 10, 4, 6, 0.1F)));
      all.add(grip(4));
      all.add(new Part("guard", "handle", 0, 0, 0, new Box(40, 48, -1.5F, -0.5F, -4, 3, 1, 1, 0)));
      all.add(new Part("blade", "handle", 0, 0, -4, new Box(0, 64, -0.5F, -1, -13, 1, 2, 13, -0.2F)));
      return List.copyOf(all);
   }

   private static List<Part> cold() {
      List<Part> all = body(false, 0.75F);
      tails(all, 7);
      all.add(new Part("cap", "head", 0, -9.2F, 0, new Box(64, 64, -4, 0, -4, 8, 4, 8, 0.5F)));
      all.add(new Part("bobble", "head", 0, -11.9F, 0, new Box(96, 64, -1.5F, 0, -1.5F, 3, 3, 3, 0)));
      all.add(new Part("nose", "head", 0, -3.9F, -4, new Box(108, 64, -1, 0, -1, 2, 2, 1, 0.1F)));
      all.add(new Part("scarf", "body", 0, 0, 0, new Box(64, 78, -5, -2.4F, -4, 10, 4, 8, 0.2F)));
      all.add(new Part("scarf_tail", "body", -2.4F, 1.4F, -3.9F, new Box(100, 78, -1.5F, 0, -0.5F, 3, 9, 1, 0)));
      all.add(new Part("rag", "left_arm", 0.9F, 9.6F, -1.2F, new Box(108, 70, -1.5F, 0, -0.5F, 3, 4, 1, 0)));
      all.add(grip(5));
      all.add(new Part("staff", "handle", 0, 0, 0, new Box(0, 64, -0.5F, -0.5F, -19, 1, 1, 28, 0.05F)));
      all.add(new Part("arm_iron", "staff", 0, 0, -18.5F, new Box(0, 94, -0.5F, -4, -0.5F, 1, 4, 1, -0.1F)));
      all.add(new Part("lantern", "staff", 0, -4.5F, -18.5F, new Box(8, 94, -2, -2, -6, 4, 4, 5, 0)));
      return List.copyOf(all);
   }

   private static List<Part> overseer() {
      List<Part> all = body(false, 0.35F);
      tails(all, 10);
      all.add(new Part("collar", "body", 0, 0, 0, new Box(64, 0, -4.5F, -2.2F, -2.6F, 9, 3, 6, 0.05F)));
      all.add(new Part("brim", "head", 0, -7.0F, 0, new Box(56, 64, -5, 0, -5, 10, 1, 10, 0.1F)));
      all.add(new Part("crown", "head", 0, -14.9F, 0, new Box(56, 76, -4, 0, -4, 8, 8, 8, 0.4F)));
      all.add(new Part("whiskers", "head", 0, -3.0F, 0, new Box(92, 76, -4, 0, -3, 8, 4, 3, 0.35F)));
      all.add(new Part("whistle", "body", 0.4F, 4.4F, -2.9F, new Box(100, 64, -0.5F, 0, -1, 1, 1, 2, 0.15F)));
      all.add(new Part("ledger", "body", 5.0F, 9.5F, 0.4F, new Box(108, 64, -0.5F, 0, -2, 2, 5, 4, 0)));
      all.add(grip(4));
      all.add(new Part("cane", "handle", 0, 0, 0, new Box(0, 64, -0.5F, -0.5F, -16, 1, 1, 16, 0)));
      all.add(new Part("knob", "handle", 0, 0, 1, new Box(40, 48, -1, -1, 0, 2, 2, 2, -0.1F)));
      return List.copyOf(all);
   }

   private static List<Part> captive() {
      List<Part> all = body(true, 0.2F);
      all.add(new Part("shackle", "right_leg", 0, 0, 0, new Box(0, 64, -2, 9, -2, 4, 2, 4, 0.55F)));
      return List.copyOf(all);
   }

   private static List<Part> weigher() {
      return List.of(
         new Part("head", "", 0, 0, 0, new Box(0, 0, -4, -8, -4, 8, 8, 8, 0)),
         new Part("hat", "", 0, 0, 0, new Box(32, 0, -4, -8, -4, 8, 8, 8, 0.35F)),
         new Part("jaw", "head", 0, -2.6F, -3.6F, new Box(64, 0, -4, 0, -1, 8, 4, 3, 0.15F)),
         new Part("body", "", 0, 0, 0, new Box(0, 16, -7, 0, -4, 14, 15, 8, 0)),
         new Part("hump", "body", 0, -1.6F, 0.8F, new Box(88, 0, -5, 0, -2.5F, 10, 4, 6, 0)),
         new Part("belly", "body", 0, 5.2F, -4.0F, new Box(44, 16, -6.5F, 0, -2.6F, 13, 9, 3, 0.2F)),
         new Part("belt", "body", 0, 0, 0, new Box(0, 72, -7, 12.6F, -4, 14, 3, 8, 0.45F)),
         new Part("apron", "body", 0, 14.8F, -5.2F, new Box(78, 40, -5.5F, 0, -0.5F, 11, 8, 1, 0)),
         new Part("apron_back", "body", 0, 14.8F, 4.2F, new Box(102, 40, -5.5F, 0, -0.5F, 11, 6, 1, 0)),
         new Part("right_arm", "", -8.5F, 2.6F, 0, new Box(80, 18, -4, -2.5F, -2.5F, 5, 15, 5, 0)),
         new Part("left_arm", "", 8.5F, 2.6F, 0, new Box(104, 18, -1, -2.5F, -2.5F, 5, 15, 5, 0)),
         new Part("right_pad", "right_arm", 0, 0, 0, new Box(44, 56, -4.5F, -3.4F, -3.5F, 7, 5, 7, 0.1F)),
         new Part("left_cuff", "left_arm", 0, 0, 0, new Box(44, 84, -1, 6.5F, -2.5F, 5, 4, 5, 0.35F)),
         new Part("right_cuff", "right_arm", 0, 0, 0, new Box(64, 84, -4, 6.5F, -2.5F, 5, 4, 5, 0.35F)),
         new Part("right_leg", "", -3.4F, 15, 0, new Box(0, 40, -2.5F, 0, -2.5F, 5, 9, 5, 0)),
         new Part("left_leg", "", 3.4F, 15, 0, new Box(20, 40, -2.5F, 0, -2.5F, 5, 9, 5, 0)),
         new Part("right_boot", "right_leg", 0, 0, 0, new Box(0, 56, -3, 5, -3.5F, 6, 4, 6, 0.1F)),
         new Part("left_boot", "left_leg", 0, 0, 0, new Box(0, 84, -3, 5, -3.5F, 6, 4, 6, 0.08F)),
         // the steelyard: a beam as long as a cart's pole, its hook, and the weight that slides on it
         new Part("handle", "right_arm", -1.5F, 11.6F, 0, new Box(0, 94, -1, -1, -24, 2, 2, 32, 0)),
         new Part("weight", "handle", 0, 0, -18, new Box(72, 94, -3, -3.5F, -3, 6, 7, 6, 0.1F)),
         new Part("end", "handle", 0, 0, -23, new Box(98, 94, -2, -2, -2, 4, 4, 3, 0.1F)),
         new Part("hook", "handle", 0, 1.2F, 6.4F, new Box(72, 110, -0.5F, 0, -1.5F, 1, 5, 3, 0)),
         new Part("pan_chain", "handle", 0, 1.0F, -8, new Box(84, 110, -0.5F, 0, -1.5F, 1, 6, 3, -0.1F)));
   }
}
