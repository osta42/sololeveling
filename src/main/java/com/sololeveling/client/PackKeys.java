package com.sololeveling.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.slf4j.Logger;

/**
 * The pack's own default keys, for everyone who has the pack (owner, 2026-12-25). The list is config/hunter-pack-keys.txt;
 * without that file nothing changes. It becomes each key's default, so a new player starts with it and "Reset" returns to
 * it. A player who had the pack before is moved once per layout number, and only for keys they never changed themselves.
 *
 * <p>It also lets a Saint's Dragon share keys with the hunter: the dragon's keys work on a dragon only, the hunter's keys
 * under the same letters everywhere else. Ctrl + letter is no way out: Ctrl is sprint, and while it is held the game gives
 * Ctrl + X all of X, so a sprinting hunter lost skill 2, the weapon art and the Curios page.
 */
public final class PackKeys {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String FILE = "hunter-pack-keys.txt";
   private static final String DRAGONS = "saintsdragons";

   /** What the mixin on KeyMapping offers. */
   public interface Defaults {
      void solo_leveling$setDefault(InputConstants.Key key, KeyModifier modifier);
   }

   private static KeyLayout layout;
   private static final Map<String, String> MOD_DEFAULTS = new HashMap<>();

   private PackKeys() {
   }

   static boolean onDragon() {
      Minecraft mc = Minecraft.getInstance();
      Entity mount = mc.player == null ? null : mc.player.getVehicle();
      return mount != null && BuiltInRegistries.ENTITY_TYPE.getKey(mount.getType()).getNamespace().equals(DRAGONS);
   }

   /** The dragon mod's first ability key also swings the special move of its own two blades, on foot. */
   private static boolean dragonBlade() {
      Minecraft mc = Minecraft.getInstance();
      return mc.player != null && BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getNamespace().equals(DRAGONS);
   }

   /** Keys of the dragon: only while riding one. */
   private record Riding(boolean blades) implements IKeyConflictContext {
      @Override
      public boolean isActive() {
         return KeyConflictContext.IN_GAME.isActive() && (onDragon() || this.blades && dragonBlade());
      }

      @Override
      public boolean conflicts(IKeyConflictContext other) {
         return other instanceof Riding || !(other instanceof OnFoot) && KeyConflictContext.IN_GAME.conflicts(other);
      }
   }

   /** Keys of the hunter that share a letter with the dragon: as before, but not while riding one. */
   private record OnFoot(IKeyConflictContext before) implements IKeyConflictContext {
      @Override
      public boolean isActive() {
         return this.before.isActive() && !(KeyConflictContext.IN_GAME.isActive() && onDragon());
      }

      @Override
      public boolean conflicts(IKeyConflictContext other) {
         return !(other instanceof Riding) && this.before.conflicts(other instanceof OnFoot foot ? foot.before : other);
      }
   }

   private static final Map<String, Boolean> RIDING = Map.of("key.saintsdragons.ability_primary", true, "key.saintsdragons.ability_secondary", false,
      "key.saintsdragons.ability_tertiary", false, "key.saintsdragons.toggle_melee", false, "key.saintsdragons.descend", false);
   private static final java.util.Set<String> ON_FOOT = java.util.Set.of("key.sgexpansion.weapon_art", "key.curios.open.desc", "key.solo_leveling.skill_2",
      "key.solo_leveling.board", "key.solo_leveling.dodge");

   /** Keys that only do something in a menu or on a tooltip, whatever their mods say about them. */
   private static final java.util.List<String> MENU_ONLY = java.util.List.of("key.jei.", "key.ftbquests.gui_editor.", "key.silentgear.display");

   private static boolean ours(KeyMapping key) {
      return key.getKeyConflictContext() instanceof Riding || key.getKeyConflictContext() instanceof OnFoot;
   }

   private static boolean menuOnly(KeyMapping key) {
      return MENU_ONLY.stream().anyMatch(key.getName()::startsWith);
   }

   /** Two keys that can never be meant at the same time do not show as a clash in the Controls menu. */
   public static boolean apart(KeyMapping a, KeyMapping b) {
      if (!ours(a) && !ours(b)) {
         return false;
      }
      IKeyConflictContext one = a.getKeyConflictContext(), two = b.getKeyConflictContext();
      // the game marks any two keys on one letter, even when it has just found that they are never active together
      return menuOnly(a) || menuOnly(b) || !one.conflicts(two) && !two.conflicts(one);
   }

   static String text(InputConstants.Key key, KeyModifier modifier) {
      return key.getName() + (modifier == KeyModifier.NONE ? "" : ":" + modifier);
   }

   /** Every mod has named its keys, the player's own file is not read yet: the list becomes the defaults. */
   public static void beforeLoad(Options options) {
      try {
         for (KeyMapping key : options.keyMappings) {
            if (RIDING.containsKey(key.getName()) && !(key.getKeyConflictContext() instanceof Riding)) {
               key.setKeyConflictContext(new Riding(RIDING.get(key.getName())));
            } else if (ON_FOOT.contains(key.getName()) && !(key.getKeyConflictContext() instanceof OnFoot)) {
               key.setKeyConflictContext(new OnFoot(key.getKeyConflictContext()));
            }
         }
         Path file = FMLPaths.CONFIGDIR.get().resolve(FILE);
         if (layout != null || !Files.isRegularFile(file)) {
            return;
         }
         KeyLayout read = KeyLayout.parse(Files.readAllLines(file));
         int set = 0;
         for (KeyMapping key : options.keyMappings) {
            KeyLayout.Line line = read.lines.get(key.getName());
            if (line == null) {
               continue;
            }
            if (give(key, line)) {
               set++;
            }
         }
         KeyMapping.resetMapping();
         layout = read;
         LOG.info("[solo_leveling] pack keys: layout {}, {} keys", read.version, set);
      } catch (Exception e) {
         LOG.error("[solo_leveling] pack keys could not be read", e);
      }
   }

   /** The list's key becomes this key's default, and its value unless the player had changed it. */
   private static boolean give(KeyMapping key, KeyLayout.Line line) {
      String[] parts = line.key().split(":");
      InputConstants.Key to;
      KeyModifier modifier;
      try {
         to = InputConstants.getKey(parts[0]);
         modifier = parts.length > 1 ? KeyModifier.valueOf(parts[1]) : KeyModifier.NONE;
      } catch (IllegalArgumentException e) {
         LOG.warn("[solo_leveling] {}: {} is not a key ({})", FILE, line.key(), key.getName());
         return false;
      }
      // the game's own keys have been read from the player's file by now: those the player changed stay
      boolean untouched = key.isDefault();
      MOD_DEFAULTS.put(key.getName(), text(key.getDefaultKey(), key.getDefaultKeyModifier()));
      ((Defaults)(Object)key).solo_leveling$setDefault(to, modifier);
      if (untouched) {
         key.setToDefault();
      }
      return true;
   }

   /**
    * A key made after the list was read. Punchy and Punchy Moves make theirs only once the resources are loaded, and then
    * put back what the player had saved: so the list's value has to be there from the start, before they do (test T25).
    */
   public static void onCreated(KeyMapping key) {
      KeyLayout.Line line = layout == null ? null : layout.lines.get(key.getName());
      if (line != null && give(key, line)) {
         KeyMapping.resetMapping();
         LOG.info("[solo_leveling] pack keys: {} came late, default {}", key.getName(), line.key());
      }
   }

   /** The player's own file is read. Someone who had the pack before the list is moved to it, once. */
   public static void afterLoad(Options options) {
      if (layout == null) {
         return;
      }
      if (!owed()) {
         return;
      }
      move(options);
      // not saved yet: the file still holds keys whose mods have not made them, and saving now would drop them
      settling = SETTLE;
   }

   /** Ticks to wait once the loading screen is gone, for the mods that make their keys late. */
   private static final int SETTLE = 20;
   private static int settling;

   private static Path mark() {
      // beside the options, not in config: config travels with the pack, and what one player has had done is theirs alone
      return FMLPaths.GAMEDIR.get().resolve("local").resolve("solo_leveling").resolve("keys-layout.txt");
   }

   /** Has this player still to be moved to the list? */
   private static boolean owed() {
      try {
         return !Files.isRegularFile(mark()) || KeyLayout.number(Files.readString(mark())) < layout.version;
      } catch (java.io.IOException e) {
         LOG.error("[solo_leveling] pack keys: {} could not be read", mark(), e);
         return false;
      }
   }

   private static void move(Options options) {
      int moved = 0;
      for (KeyMapping key : options.keyMappings) {
         KeyLayout.Line line = layout.lines.get(key.getName());
         String before = MOD_DEFAULTS.get(key.getName());
         if (line != null && before != null) {
            String saved = text(key.getKey(), key.getKeyModifier());
            if (KeyLayout.moves(line, saved, before)) {
               key.setToDefault();
               LOG.info("[solo_leveling] pack keys: {} from {} to {}", key.getName(), saved, line.key());
               moved++;
            }
         }
      }
      KeyMapping.resetMapping();
      LOG.info("[solo_leveling] pack keys: moved {} keys to layout {}", moved, layout.version);
   }

   /** Every key is there now, the late ones with what the player had saved: move those too, then save, once. */
   private static void settle(Options options) {
      if (settling == 0 || Minecraft.getInstance().getOverlay() != null || --settling > 0) {
         return;
      }
      try {
         move(options);
         options.save();
         Files.createDirectories(mark().getParent());
         Files.writeString(mark(), Integer.toString(layout.version));
         LOG.info("[solo_leveling] pack keys: saved, layout {}", layout.version);
      } catch (Exception e) {
         LOG.error("[solo_leveling] pack keys could not be moved", e);
      }
   }

   /** A key held while mounting or dismounting is let go, or it would fire by itself the next time. */
   static void tick(Options options) {
      settle(options);
      if (Minecraft.getInstance().player == null) {
         return;
      }
      for (KeyMapping key : options.keyMappings) {
         IKeyConflictContext context = key.getKeyConflictContext();
         if ((context instanceof Riding || context instanceof OnFoot) && !context.isActive()) {
            key.setDown(false);
         }
      }
   }
}
