package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.SoloLeveling;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

/**
 * Weapon skills in first person (docs/CLASSES.md, "Weapon moves"). Spell Engine animates the body, but with Punchy the
 * arms on screen are Punchy's, and it knows nothing of a skill: the blow landed and the weapon stood still. So when a
 * skill's animation starts on the player, the arm plays the Punchy clip that fits it, through Punchy's public API.
 * Both mods are optional and reached by name; one failure turns this off and nothing else.
 */
public final class SkillHands {
   private static final Logger LOG = LogUtils.getLogger();

   /**
    * A Punchy clip and how fast. {@code freeze}: a wind-up, which stands still at this second of the clip until the blow.
    * {@code cut}: stopped after so many ticks. {@code again}: begun anew every so many ticks while the cast lasts.
    */
   record Move(String clip, float speed, float freeze, int cut, int again) {
      static Move of(String clip, float speed) {
         return new Move(clip, speed, 0.0F, 0, 0);
      }

      static Move windUp(String clip, float speed, float freeze) {
         return new Move(clip, speed, freeze, 0, 0);
      }

      /** Has to be stopped; a blow plays out by itself. */
      boolean lasts() {
         return this.freeze > 0.0F || this.cut > 0 || this.again > 0;
      }
   }

   private static final Move RAISED = Move.windUp("attack_test", 1.8F, 0.85F), LOW = Move.windUp("sword_pose", 1.0F, 0.25F),
      THROWING = Move.windUp("use_trident", 1.5F, 1.0F), FLOURISH = Move.of("hand_in_sword", 1.3F), LUNGE = Move.of("attack_3", 1.2F), TOSS = Move.of("throw_item", 1.0F),
      REST = Move.of("attack_1", 1.2F);

   /** Spell Engine's animation to the arm's move. Animations not named here leave the arm alone. */
   static final Map<String, Move> MOVES = Map.ofEntries(
      Map.entry("weapon_twinstrike_slash_1", Move.of("attack_1", 1.3F)),
      Map.entry("weapon_twinstrike_slash_2", Move.of("attack_2", 1.2F)),
      Map.entry("weapon_slash_uncross_swipe", Move.of("attack_1", 1.0F)),
      Map.entry("weapon_dual_slash_cross", Move.of("attack_2", 1.0F)),
      Map.entry("weapon_cleave", Move.of("attack_critical", 1.1F)),
      Map.entry("weapon_flurry_2h_charge", RAISED),
      Map.entry("weapon_flurry_2h_slash_1", Move.of("attack_1", 1.3F)),
      Map.entry("weapon_flurry_2h_slash_2", Move.of("attack_2", 1.3F)),
      Map.entry("weapon_slam_jump", RAISED),
      Map.entry("weapon_slam_end", Move.of("attack_mace", 1.0F)),
      Map.entry("weapon_mace_uppercut_start", LOW),
      Map.entry("weapon_mace_uppercut_end", Move.of("attack_1", 1.0F)),
      Map.entry("weapon_thrust_charge", LOW),
      Map.entry("weapon_thrust_full", LUNGE),
      Map.entry("weapon_spearthrow_ready", THROWING),
      Map.entry("weapon_spearthrow_toss", Move.of("use_trident_throw", 1.2F)),
      Map.entry("weapon_dual_throw", TOSS),
      Map.entry("two_handed_spin_static", new Move("attack_2", 1.4F, 0.0F, 0, 9)),
      Map.entry("two_handed_slash_vertical_windup", RAISED),
      Map.entry("two_handed_slash_vertical_slash", Move.of("attack_critical", 1.0F)),
      Map.entry("dual_handed_weapon_charge", FLOURISH),
      Map.entry("dual_handed_weapon_cross", FLOURISH),
      Map.entry("dual_handed_ground_release", TOSS),
      Map.entry("one_handed_throw_charge", THROWING),
      Map.entry("one_handed_throw_release_instant", TOSS),
      Map.entry("one_handed_area_release", LUNGE),
      Map.entry("one_handed_shout_release", new Move("attack_test", 1.8F, 0.0F, 14, 0)),
      Map.entry("one_handed_ground_charge", LOW),
      Map.entry("one_handed_weapon_channel_overhead", RAISED));

   /** A blow starts a tick or two after its wind-up ends; only when none comes does the arm go back to rest. */
   private static final int REST_AFTER = 4;

   /** Spell Engine's layers on the player: the cast, then the blow. */
   private static final String[] LAYERS = {"castingAnimation", "releaseAnimation"};
   private static final Field[] FIELDS = new Field[LAYERS.length];
   private static final Object[] LAST = new Object[LAYERS.length];
   private static Field base;
   private static Method animation, data, named, speed, startAt, blendIn, play;
   private static Boolean on;
   private static Move move;
   private static int age, rest;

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
               speed = request.getMethod("speed", float.class);
               startAt = request.getMethod("startAt", float.class);
               blendIn = request.getMethod("blendIn", float.class);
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
            if (i == 0 || now != null) {
               end(); // the blow, the next skill, or the cast was broken off
            }
            Move next = now == null || !mc.options.getCameraType().isFirstPerson() || !swings(player.getMainHandItem()) ? null : MOVES.get(name(now));
            if (next != null) {
               move = next;
               rest = 0;
               play(next, next.speed, 0.0F);
               age = 0;
            }
         }
         if (rest > 0 && --rest == 0) {
            play(REST, REST.speed, 0.5F);
         }
         if (move != null) {
            age++;
            if (move.cut > 0 && age == move.cut) {
               end();
            } else if (move.again > 0 && age % move.again == 0) {
               play(move, move.speed, 0.0F);
            } else if (move.freeze > 0.0F && age == Math.round(move.freeze * 20.0F / move.speed)) {
               play(move, 0.001F, move.freeze);
            }
         }
      } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
         on = false;
         LOG.warn("[solo_leveling] weapon skills no longer move the arms in first person", e);
      }
   }

   /** The end of a move. Punchy lets a clip play on when asked to stop it, but a new one takes its place: the last part of a swing, back to rest. */
   private static void end() throws ReflectiveOperationException {
      if (move != null && move.lasts()) {
         rest = REST_AFTER;
      }
      move = null;
   }

   /** Staffs and wands share a few animations with the weapons, and are not swung. */
   private static boolean swings(ItemStack stack) {
      String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
      return !stack.isEmpty() && !path.contains("staff") && !path.contains("wand");
   }

   static void play(Move move, float pace, float from) throws ReflectiveOperationException {
      if (!ready()) {
         return;
      }
      Object request = named.invoke(null, move.clip);
      speed.invoke(request, pace);
      startAt.invoke(request, from);
      blendIn.invoke(request, 0.08F);
      play.invoke(null, SoloLeveling.MODID, request);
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
