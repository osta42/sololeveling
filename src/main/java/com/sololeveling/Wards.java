package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.PistonEvent;

/**
 * Protection in the Hollow Crown (owner, 2026-12-17: "protection only"): the palace and the camps cannot be broken or
 * built on, and explosions leave them whole. The tower has its own ({@link Spire}). In a secured camp players may place
 * their own blocks (a crafting table, a chest) and break those again; the camp itself stays as it is. Creative players
 * are not stopped, as in the Spire. Nothing else in the region is changed here: mountains, valley, beds, portals,
 * pearls and flying are left as they are.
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

   /** May this hunter break the block here? */
   static boolean mayBreak(ServerLevel level, BlockPos pos, Player player) {
      return player != null && player.isCreative() || !guarded(level, pos);
   }

   /** May this be placed here? A player may place in a secured camp; nobody else, and nowhere else protected. */
   static boolean mayPlace(ServerLevel level, BlockPos pos, Entity by) {
      if (by instanceof Player player && player.isCreative() || !overworld(level)) {
         return true;
      }
      if (palace(pos.getX(), pos.getZ())) {
         return false;
      }
      Camps.Site site = camp(pos);
      return site == null || by instanceof Player && Camps.secured(level, site);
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

   /** Stripping, tilling and path-making change a block too. */
   @SubscribeEvent
   public static void onToolChange(BlockEvent.BlockToolModificationEvent event) {
      if (event.getLevel() instanceof ServerLevel level && !(event.getPlayer() != null && event.getPlayer().isCreative()) && guarded(level, event.getPos())) {
         event.setCanceled(true);
      }
   }

   /** No pouring water or lava on the palace or a held camp. */
   @SubscribeEvent
   public static void onBucket(PlayerInteractEvent.RightClickBlock event) {
      if (!(event.getItemStack().getItem() instanceof BucketItem) || event.getEntity().isCreative() || !overworld(event.getLevel())) {
         return;
      }
      BlockPos pos = event.getPos();
      BlockPos beside = event.getFace() == null ? pos : pos.relative(event.getFace());
      boolean refused = palace(pos.getX(), pos.getZ()) || palace(beside.getX(), beside.getZ());
      if (!refused && event.getLevel() instanceof ServerLevel level) {
         Camps.Site site = camp(beside);
         refused = site != null && !Camps.secured(level, site);
      }
      if (refused) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onPiston(PistonEvent.Pre event) {
      if (overworld(event.getLevel()) && nearGuarded(event.getPos())) {
         event.setCanceled(true);
      }
   }
}
