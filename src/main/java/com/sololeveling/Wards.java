package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * Protection in the Hollow Crown. Players may build and dig everywhere (owner, 2026-12-25: "allow building globally and
 * in dungeons and descent"), the palace and the camps too; only a camp's post stays, since the camp map opens at it.
 * Explosions and creatures still leave the palace and the camps whole, and what players built there with them.
 */
public final class Wards {
   /** PLACEHOLDERS. How far round a camp's post its own ground is protected, and from how far below to how far above. */
   public static final int CAMP_GUARD = 12;
   public static final int CAMP_BELOW = 6;
   public static final int CAMP_ABOVE = 20;
   /** A piston this near protected ground does not move. */
   public static final int PISTON_MARGIN = 13;
   /** How far from 0,0 the palace reaches (Hollow Crown's palace radius plus its outworks), or 0 without that mod. */
   static int palaceReach = -1;

   private Wards() {
   }

   static int palaceReach() {
      if (palaceReach < 0) {
         palaceReach = 0;
         if (ModList.get() != null && ModList.get().isLoaded("hollow_crown")) {
            try {
               // Palace.R is the curtain wall's outer face; its outworks reach 22 further (Palace.REACH)
               palaceReach = Class.forName("com.hollowcrown.Palace").getField("R").getInt(null) + 22;
            } catch (ReflectiveOperationException | RuntimeException e) {
               com.mojang.logging.LogUtils.getLogger().warn("Hollow Crown palace size not found, so it is not protected: {}", e.toString());
            }
         }
      }
      return palaceReach;
   }

   static boolean palace(int x, int z) {
      int reach = palaceReach();
      return reach > 0 && (long)x * x + (long)z * z <= (long)reach * reach;
   }

   /** The camp whose own ground this is, or null. */
   static Camps.Site camp(BlockPos pos) {
      Camps.Site site = Camps.near(pos.getX() + 0.5, pos.getZ() + 0.5, CAMP_GUARD);
      return site != null && pos.getY() >= site.y() - CAMP_BELOW && pos.getY() <= site.y() + CAMP_ABOVE ? site : null;
   }

   private static boolean overworld(LevelAccessor level) {
      return level instanceof Level world && world.dimension() == Level.OVERWORLD;
   }

   /** True for a place nobody may change: the palace, or a camp's own ground (not counting players' blocks in a secured one). */
   public static boolean guarded(ServerLevel level, BlockPos pos) {
      if (!overworld(level)) {
         return false;
      }
      if (palace(pos.getX(), pos.getZ())) {
         return true;
      }
      Camps.Site site = camp(pos);
      return site != null && !(Camps.secured(level, site) && placed(level, site, pos));
   }

   static boolean placed(ServerLevel level, Camps.Site site, BlockPos pos) {
      Set<Long> blocks = Camps.store(level).placed.get(site.index());
      return blocks != null && blocks.contains(pos.asLong());
   }

   /** The camp's post, where its map is opened ({@link Camps#onUse}). */
   private static boolean post(ServerLevel level, BlockPos pos) {
      Camps.Site site = overworld(level) ? Camps.near(pos.getX() + 0.5, pos.getZ() + 0.5, 1.5) : null;
      return site != null && pos.getY() > site.y() && pos.getY() <= site.y() + 5;
   }

   /** May this hunter break the block here? Everything but a camp's post. */
   static boolean mayBreak(ServerLevel level, BlockPos pos, Player player) {
      return player == null ? !guarded(level, pos) : player.isCreative() || !post(level, pos) || Camps.near(pos.getX() + 0.5, pos.getZ() + 0.5, 1.5) instanceof Camps.Site site && placed(level, site, pos);
   }

   /** May this be placed here? By a player anywhere, by nobody else where it is protected. */
   static boolean mayPlace(ServerLevel level, BlockPos pos, Entity by) {
      return by instanceof Player || !guarded(level, pos);
   }

   /** Notes a player's block in a secured camp, so they may break it again. */
   static void remember(ServerLevel level, BlockPos pos) {
      Camps.Site site = camp(pos);
      if (site != null && !palace(pos.getX(), pos.getZ())) {
         Camps.Store store = Camps.store(level);
         store.placed.computeIfAbsent(site.index(), i -> new HashSet<>()).add(pos.asLong());
         store.setDirty();
      }
   }

   static void forget(ServerLevel level, BlockPos pos) {
      Camps.Site site = camp(pos);
      if (site != null) {
         Camps.Store store = Camps.store(level);
         Set<Long> blocks = store.placed.get(site.index());
         if (blocks != null && blocks.remove(pos.asLong())) {
            store.setDirty();
         }
      }
   }

   /** Near enough protected ground that a piston could push into it. */
   static boolean nearGuarded(BlockPos pos) {
      int reach = palaceReach();
      if (reach > 0) {
         long r = reach + PISTON_MARGIN;
         if ((long)pos.getX() * pos.getX() + (long)pos.getZ() * pos.getZ() <= r * r) {
            return true;
         }
      }
      Camps.Site site = Camps.near(pos.getX() + 0.5, pos.getZ() + 0.5, CAMP_GUARD + PISTON_MARGIN);
      return site != null && pos.getY() >= site.y() - CAMP_BELOW - PISTON_MARGIN && pos.getY() <= site.y() + CAMP_ABOVE + PISTON_MARGIN;
   }

   @SubscribeEvent
   public static void onBreak(BlockEvent.BreakEvent event) {
      if (event.getLevel() instanceof ServerLevel level && overworld(level)) {
         if (!mayBreak(level, event.getPos(), event.getPlayer())) {
            event.setCanceled(true);
         } else {
            forget(level, event.getPos());
         }
      }
   }

   @SubscribeEvent
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (!(event.getLevel() instanceof ServerLevel level) || !overworld(level)) {
         return;
      }
      Set<BlockPos> all = new HashSet<>();
      all.add(event.getPos());
      if (event instanceof BlockEvent.EntityMultiPlaceEvent multi) {
         multi.getReplacedBlockSnapshots().forEach(snapshot -> all.add(snapshot.getPos()));
      }
      for (BlockPos pos : all) {
         if (!mayPlace(level, pos, event.getEntity())) {
            event.setCanceled(true);
            return;
         }
      }
      if (event.getEntity() instanceof Player) {
         for (BlockPos pos : all) {
            remember(level, pos);
         }
      }
   }

   @SubscribeEvent
   public static void onExplosion(ExplosionEvent.Detonate event) {
      if (event.getLevel() instanceof ServerLevel level && overworld(level)) {
         event.getAffectedBlocks().removeIf(pos -> guarded(level, pos));
      }
   }

   /** Withers, ravagers and the like break blocks without an explosion. */
   @SubscribeEvent
   public static void onMobBreak(LivingDestroyBlockEvent event) {
      if (event.getEntity().level() instanceof ServerLevel level && guarded(level, event.getPos())) {
         event.setCanceled(true);
      }
   }

}
