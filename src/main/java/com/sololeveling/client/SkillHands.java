package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.SoloLeveling;
import com.sololeveling.Spells;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

/**
 * Weapon skills in first person (docs/CLASSES.md, "Weapon moves"). Spell Engine animates the body, but with Punchy the
 * arms on screen are Punchy's, and it knows nothing of a skill: the blow landed and the weapon stood still. So when a
 * skill's animation starts on the player, the arms play our own motion for that skill (tools/skill-clips.txt), handed to
 * Punchy through its public API. Both mods are optional and reached by name; one failure turns this off and nothing else.
 */
public final class SkillHands {
   private static final Logger LOG = LogUtils.getLogger();

   /** A blow starts a tick or two after its wind-up ends; only when none comes does the arm go back to rest. */
   private static final int REST_AFTER = 4;

   /** The clips' names begin with this and end with the arm, "_right" or "_left". */
   private static final String OURS = "sololeveling_";

   /** For a skill without a motion of its own, one of ours by the body's animation; others leave the arms alone. */
   private static final Map<String, String> LIKE = Map.ofEntries(
      Map.entry("weapon_twinstrike_slash_1", "swift_strikes_1"), Map.entry("weapon_twinstrike_slash_2", "swift_strikes_2"),
      Map.entry("weapon_slash_uncross_swipe", "swipe"), Map.entry("weapon_dual_slash_cross", "mutilate"), Map.entry("weapon_cleave", "cleave"),
      Map.entry("weapon_flurry_2h_charge", "flurry_cast"), Map.entry("weapon_flurry_2h_slash_1", "flurry_1"), Map.entry("weapon_flurry_2h_slash_2", "flurry_2"),
      Map.entry("weapon_slam_jump", "ground_slam_cast"), Map.entry("weapon_slam_end", "ground_slam"),
      Map.entry("weapon_mace_uppercut_start", "smash_cast"), Map.entry("weapon_mace_uppercut_end", "smash"),
      Map.entry("weapon_thrust_charge", "thrust_cast"), Map.entry("weapon_thrust_full", "thrust"),
      Map.entry("weapon_spearthrow_ready", "impale_cast"), Map.entry("weapon_spearthrow_toss", "impale"), Map.entry("weapon_dual_throw", "fan_of_knives"),
      Map.entry("two_handed_spin_static", "whirlwind_cast"), Map.entry("two_handed_slash_vertical_windup", "mortal_strike_cast"),
      Map.entry("two_handed_slash_vertical_slash", "mortal_strike"), Map.entry("one_handed_throw_charge", "throw_cast"),
      Map.entry("one_handed_throw_release_instant", "throw"), Map.entry("one_handed_shout_release", "shout"));

   /** Spell Engine's layers on the player: the cast, then the blow. */
   private static final String[] LAYERS = {"castingAnimation", "releaseAnimation"};
   private static final Field[] FIELDS = new Field[LAYERS.length];
   private static final Object[] LAST = new Object[LAYERS.length];
   private static Field base;
   private static Method animation, data, exists, named, kick, blendIn, hold, loop, play;
   private static Boolean on;
   /** The layer whose wind-up or spin holds the arms, or -1. */
   private static int holding = -1;
   private static int rest;

   private SkillHands() {
   }

   private static boolean ready() {
      if (on == null) {
         on = false;
         if (ModList.get().isLoaded("punchy") && ModList.get().isLoaded("spell_engine")) {
            try {
               base = Class.forName("net.spell_engine.client.animation.AnimationSubStack").getField("base");
               animation = base.getType().getMethod("getAnimation");
               data = Class.forName("dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer").getMethod("getData");
               Class<?> api = Class.forName("punchy.api.PunchyApi"), request = Class.forName("punchy.api.PunchyApi$ClipRequest");
               named = request.getMethod("named", String.class);
               kick = request.getMethod("kick", boolean.class);
               exists = api.getMethod("clipExists", String.class);
               blendIn = request.getMethod("blendIn", float.class);
               hold = request.getMethod("holdLastFrame");
               loop = request.getMethod("loop");
               play = api.getMethod("playClip", String.class, request);
               on = true;
            } catch (ReflectiveOperationException | LinkageError e) {
               LOG.warn("[solo_leveling] weapon skills do not move the arms in first person: Punchy or Spell Engine changed", e);
            }
         }
      }
      return on;
   }

   /** Once a client tick. */
   static void tick(Minecraft mc) {
      LocalPlayer player = mc.player;
      if (player == null || !ready()) {
         return;
      }
      try {
         for (int i = 0; i < LAYERS.length; i++) {
            if (FIELDS[i] == null) {
               FIELDS[i] = field(player.getClass(), LAYERS[i]);
            }
            Object now = animation.invoke(base.get(FIELDS[i].get(player)));
            if (now == LAST[i]) {
               continue;
            }
            LAST[i] = now;
            if (now != null || holding == i) {
               end(); // the blow, the next skill, or the cast was broken off
            }
            String next = now == null || !mc.options.getCameraType().isFirstPerson() || !swings(player.getMainHandItem()) ? null
               : clip(name(now), i == 0, weapon(player.getOffhandItem()));
            if (next != null) {
               boolean holds = next.endsWith("_cast");
               play(own(next), holds ? 0.1F : 0.05F);
               holding = holds ? i : -1;
               rest = 0;
            }
         }
         if (rest > 0 && --rest == 0) {
            play(own("rest"), 0.2F);
         }
      } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
         on = false;
         LOG.warn("[solo_leveling] weapon skills no longer move the arms in first person", e);
      }
   }

   /** The end of a wind-up, which holds until something takes its place: the blow, or the way back to rest. */
   private static void end() {
      if (holding >= 0) {
         rest = REST_AFTER;
      }
      holding = -1;
   }

   /** The skill's own motion for this part of it, or that of a skill whose body moves alike; null for none. */
   private static String clip(String animation, boolean windUp, boolean pair) throws ReflectiveOperationException {
      if (animation.isEmpty()) {
         return null;
      }
      char last = animation.charAt(animation.length() - 1);
      String skill = Spells.lastTried, own = skill + (windUp ? "_cast" : last == '1' || last == '2' ? "_" + last : "");
      if (!has(own) && !windUp) {
         own = skill;
      }
      if (pair && has(own + "_pair")) {
         own += "_pair";
      }
      return has(own) ? own : LIKE.get(animation);
   }

   private static String own(String clip) {
      return OURS + clip + (Minecraft.getInstance().player.getMainArm() == HumanoidArm.LEFT ? "_left" : "_right");
   }

   private static boolean has(String clip) throws ReflectiveOperationException {
      return (Boolean)exists.invoke(null, own(clip));
   }

   /** Staffs and wands share a few animations with the weapons, and are not swung. */
   private static boolean swings(ItemStack stack) {
      String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
      return !stack.isEmpty() && !path.contains("staff") && !path.contains("wand");
   }

   private static boolean weapon(ItemStack stack) {
      return swings(stack) && stack.getAttributeModifiers().modifiers().stream().anyMatch(one -> one.attribute().is(Attributes.ATTACK_DAMAGE));
   }

   static void play(String clip, float blend) throws ReflectiveOperationException {
      if (!ready()) {
         return;
      }
      Object request = named.invoke(null, clip);
      kick.invoke(request, false); // the motion has its own
      blendIn.invoke(request, blend);
      if (clip.contains("_cast_")) { // until the blow; the spin goes round and round
         (clip.contains("whirlwind") ? loop : hold).invoke(request);
      }
      if ((Long)play.invoke(null, SoloLeveling.MODID, request) == 0L) {
         LOG.debug("[solo_leveling] Punchy would not play {}", clip);
      }
   }

   /** The animation's name; empty when it is of another kind. */
   private static String name(Object player) throws ReflectiveOperationException {
      if (!data.getDeclaringClass().isInstance(player)) {
         return "";
      }
      Object frames = data.invoke(player);
      Object name = ((Map<?, ?>)frames.getClass().getField("extraData").get(frames)).get("name");
      return name == null ? "" : name.toString().replace("\"", "");
   }

   private static Field field(Class<?> type, String name) throws NoSuchFieldException {
      for (Class<?> c = type; c != null; c = c.getSuperclass()) {
         try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f;
         } catch (NoSuchFieldException e) {
            // further up
         }
      }
      throw new NoSuchFieldException(name);
   }
}
