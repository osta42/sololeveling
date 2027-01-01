package com.huntercampaign.client;

import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import java.util.List;

/** Ruddock's body as plain numbers, as {@link TessParts}: a spare man in a long slate-grey coat, the tallies of a town's debts on his belt, a steelyard's weight on the other side. */
public final class RuddockParts {
   public static final List<Part> ALL = List.of(
      new Part("head", "", 0, 0, 0, new Box(0, 0, -4, -8, -4, 8, 8, 8, 0)),
      new Part("hat", "", 0, 0, 0, new Box(32, 0, -4, -8, -4, 8, 8, 8, 0.25F)),
      new Part("body", "", 0, 0, 0, new Box(0, 16, -4, 0, -2, 8, 12, 4, 0)),
      new Part("coat", "body", 0, 0, 0, new Box(24, 16, -4, 0, -2, 8, 12, 4, 0.35F)),
      new Part("collar", "body", 0, 0, 0, new Box(64, 0, -4.5F, -2.2F, -2.6F, 9, 3, 6, 0.05F)),
      new Part("right_arm", "", -5, 2, 0, new Box(48, 16, -3, -2, -2, 4, 12, 4, 0)),
      new Part("left_arm", "", 5, 2, 0, new Box(64, 16, -1, -2, -2, 4, 12, 4, 0)),
      new Part("right_cuff", "right_arm", 0, 0, 0, new Box(96, 16, -3, 5, -2, 4, 4, 4, 0.3F)),
      new Part("glove", "left_arm", 0, 0, 0, new Box(80, 16, -1, 6.2F, -2, 4, 4, 4, 0.25F)),
      new Part("handle", "right_arm", -1, 9.2F, 0, new Box(32, 48, -0.5F, -0.5F, -3, 1, 1, 4, 0.1F)),
      new Part("guard", "handle", 0, 0, 0, new Box(42, 48, -1.5F, -1.5F, -4, 3, 3, 1, -0.1F)),
      new Part("blade", "handle", 0, 0, 0, new Box(50, 48, -0.5F, -1, -14, 1, 2, 10, -0.15F)),
      new Part("right_leg", "", -1.9F, 12, 0, new Box(0, 32, -2, 0, -2, 4, 12, 4, 0)),
      new Part("left_leg", "", 1.9F, 12, 0, new Box(16, 32, -2, 0, -2, 4, 12, 4, 0)),
      new Part("right_boot", "right_leg", 0, 0, 0, new Box(32, 32, -2, 6, -2, 4, 6, 4, 0.3F)),
      new Part("left_boot", "left_leg", 0, 0, 0, new Box(48, 32, -2, 6, -2, 4, 6, 4, 0.28F)),
      new Part("skirt_right", "body", -2.1F, 11.6F, -2.3F, new Box(64, 32, -2, 0, -0.5F, 4, 10, 1, 0)),
      new Part("skirt_left", "body", 2.1F, 11.6F, -2.3F, new Box(74, 32, -2, 0, -0.5F, 4, 10, 1, 0)),
      new Part("skirt_back", "body", 0, 11.6F, 2.3F, new Box(84, 32, -4, 0, -0.5F, 8, 11, 1, 0.1F)),
      new Part("side_right", "body", -4.4F, 11.6F, 0, new Box(102, 32, -0.5F, 0, -2, 1, 10, 4, 0.05F)),
      new Part("side_left", "body", 4.4F, 11.6F, 0, new Box(112, 32, -0.5F, 0, -2, 1, 10, 4, 0.05F)),
      new Part("belt", "body", 0, 0, 0, new Box(0, 48, -4, 9.6F, -2, 8, 2, 4, 0.55F)),
      new Part("tallies", "body", -2.6F, 11.0F, -3.1F, new Box(24, 48, -1.5F, 0, -0.5F, 3, 5, 1, 0.05F)),
      new Part("weight", "body", 5.0F, 11.2F, -0.6F, new Box(112, 16, -0.5F, 0, -1.5F, 3, 4, 3, 0)));

   private RuddockParts() {
   }
}
