package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The Citadel's room enemies (owner 2026-12-22: "an open dungeon where we clear floor by floor room by room and then
 * boss to boss", enemies the "Pack's biggest monsters", "Cleared stays cleared"). Each floor of each part of the
 * castle is one section with its own company from the approved roster. The company appears when a hunter who has not
 * cleared the section steps onto that floor; when the last of it dies, every hunter near has cleared the section for
 * good. A company nobody is near any more is taken away and comes back whole.
 */
final class CitadelHostiles {
   /** A section: its corners, its floor (blocks above the ground floor), its name, and who holds it (an id may repeat). */
   record Section(int id, String name, int x1, int z1, int x2, int z2, int up, String... mobs) {
      boolean holds(double x, double z) {
         return x >= this.x1 && x <= this.x2 + 1 && z >= this.z1 && z <= this.z2 + 1;
      }
   }

   private static final String LM = "legendary_monsters:", MM = "mutantmonsters:", CA = "cataclysm:";
   private static final String GUARD = LM + "guard", KNIGHT = LM + "knights_armor", H_GUARD = LM + "haunted_guard", BEHEADED = LM + "beheaded_knight";
   private static final String H_KNIGHT = LM + "haunted_knight", RISEN = LM + "resurrected_knight", EYE = LM + "wandering_eye", FRACTURED = LM + "fractured";
   private static final String M_ZOMBIE = MM + "mutant_zombie", M_SKELETON = MM + "mutant_skeleton", M_ENDERMAN = MM + "mutant_enderman", M_CREEPER = MM + "mutant_creeper";
   private static final String CRAB = CA + "amethyst_crab", DRAUGR = CA + "draugr", ELITE = CA + "elite_draugr", ROYAL = CA + "royal_draugr";
   static final List<Section> SECTIONS = new ArrayList<>();

   private static void wing(int block, String[] names, String[][] mobs) {
      for (Citadel.Block b : Citadel.BLOCKS) {
         if (b.id() == block) {
            for (int k = 0; k < names.length; k++) {
               SECTIONS.add(new Section(SECTIONS.size(), names[k], b.x1() + 2, b.z1() + 2, b.x2() - 2, b.z2() - 2, k == 0 ? 0 : b.levels()[k - 1], mobs[k]));
            }
         }
      }
   }

   static {
      // the healing wing (west)
      wing(Citadel.A, new String[] {"the infirmary ward", "the treatment rooms", "the surgery", "the upper ward"},
            new String[][] {{M_ZOMBIE, H_GUARD, H_GUARD}, {H_GUARD, H_GUARD, BEHEADED}, {M_SKELETON, BEHEADED}, {M_ZOMBIE, H_GUARD, BEHEADED}});
      wing(Citadel.B, new String[] {"the examination rooms", "the recovery suites", "the upper recovery suites"},
            new String[][] {{M_ZOMBIE, H_GUARD, H_GUARD, BEHEADED}, {M_SKELETON, H_GUARD, H_GUARD}, {M_ZOMBIE, BEHEADED, BEHEADED}});
      wing(Citadel.C, new String[] {"the kitchen and dining hall", "the guest rooms"}, new String[][] {{GUARD, GUARD, KNIGHT}, {H_GUARD, H_GUARD, BEHEADED}});
      // the research wing (east)
      wing(Citadel.D, new String[] {"the reception", "the alchemy laboratory", "the upper laboratory", "the study"},
            new String[][] {{GUARD, GUARD, KNIGHT}, {CRAB, EYE, EYE}, {FRACTURED, FRACTURED, EYE}, {FRACTURED, FRACTURED, EYE}});
      wing(Citadel.E, new String[] {"the storage rooms", "the research laboratories", "the restricted rooms"},
            new String[][] {{M_CREEPER, FRACTURED}, {FRACTURED, FRACTURED, EYE, EYE}, {M_ENDERMAN, EYE}});
      wing(Citadel.FF, new String[] {"the apothecary", "the archives"}, new String[][] {{EYE, EYE, FRACTURED}, {FRACTURED, FRACTURED, EYE}});
      // the south range and the gatehouse
      wing(Citadel.RANGE, new String[] {"the south range", "the south range's upper floor"}, new String[][] {{GUARD, GUARD, KNIGHT}, {GUARD, KNIGHT, KNIGHT}});
      wing(Citadel.GATE, new String[] {"the gatehouse"}, new String[][] {{GUARD, GUARD}});
      // the rooms behind the keep, and the keep's own
      wing(Citadel.NW, new String[] {"the north-west hall", "the north-west rooms", "the north-west upper rooms", "the north-west gallery", "the north-west attic"},
            new String[][] {{DRAUGR, DRAUGR, DRAUGR}, {ELITE, DRAUGR, DRAUGR}, {H_KNIGHT, H_KNIGHT}, {RISEN, RISEN, DRAUGR}, {ROYAL, ELITE}});
      wing(Citadel.NE, new String[] {"the north-east hall", "the north-east rooms", "the north-east upper rooms", "the north-east attic"},
            new String[][] {{DRAUGR, DRAUGR, DRAUGR}, {H_KNIGHT, H_KNIGHT}, {RISEN, DRAUGR, DRAUGR}, {ELITE, ELITE}});
      SECTIONS.add(new Section(SECTIONS.size(), "the physician's quarters", -17, -17, 17, 17, 48, ROYAL, ELITE, ELITE));
      SECTIONS.add(new Section(SECTIONS.size(), "the physician's upper quarters", -17, -17, 17, 17, 56, DRAUGR, DRAUGR, H_KNIGHT, RISEN));
      SECTIONS.add(new Section(SECTIONS.size(), "the bell chamber", -8, -8, 8, 8, 120, RISEN, RISEN));
   }

   private static final String CLEARED = "hc_citadel_rooms", TAG = "hc_citadel_room_";

   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

   private CitadelHostiles() {
   }

   private static CompoundTag saved(Player player) {
      CompoundTag root = player.getPersistentData();
      if (!root.contains(Player.PERSISTED_NBT_TAG)) {
         root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
      }
      return root.getCompound(Player.PERSISTED_NBT_TAG);
   }

   private static boolean in(Section s, Entity e, double grow) {
      int floor = Citadel.F + s.up + 1;
      return e.getX() >= s.x1 - grow && e.getX() <= s.x2 + 1 + grow && e.getZ() >= s.z1 - grow && e.getZ() <= s.z2 + 1 + grow && e.getY() >= floor - 1.5 - grow && e.getY() <= floor + 5 + grow;
   }

   /** Sections one of whose company has fallen: each is cleared once nothing of the company is left. */
   private static final java.util.Set<Integer> FOUGHT = new java.util.HashSet<>();

   /** Everything left of a section's company, bodies too: a Mutant Zombie that has fallen may get up again. */
   private static List<Entity> company(ServerLevel level, Section s) {
      int floor = Citadel.F + s.up + 1;
      return level.getEntities((Entity) null, new AABB(s.x1 - 48, floor - 40, s.z1 - 48, s.x2 + 48, floor + 40, s.z2 + 48), e -> !e.isRemoved() && e.getTags().contains(TAG + s.id));
   }

   static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 7 || player.level().dimension() != Level.OVERWORLD || player.isSpectator()
            || Math.abs(player.getX()) > 110 || Math.abs(player.getZ()) > 140) {
         return;
      }
      long cleared = saved(player).getLong(CLEARED);
      ServerLevel level = player.serverLevel();
      for (Section s : SECTIONS) {
         if ((cleared >> s.id & 1) == 0 && in(s, player, 0) && company(level, s).isEmpty()) {
            rouse(level, s, player);
         }
      }
   }

   private static void rouse(ServerLevel level, Section s, ServerPlayer player) {
      int floor = Citadel.F + s.up + 1, placed = 0;
      for (String name : s.mobs) {
         EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(name)).orElse(null);
         if (type == null) {
            continue;
         }
         // a clear place to stand on this floor, not on top of the hunter
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         for (int tries = 0; tries < 60; tries++) {
            int x = s.x1 + 1 + level.random.nextInt(Math.max(1, s.x2 - s.x1 - 1)), z = s.z1 + 1 + level.random.nextInt(Math.max(1, s.z2 - s.z1 - 1));
            if (player.distanceToSqr(x + 0.5, floor, z + 0.5) < (tries < 40 ? 49 : 16) || !level.getBlockState(pos.set(x, floor - 1, z)).isCollisionShapeFullBlock(level, pos)
                  || !level.getBlockState(pos.set(x, floor, z)).getCollisionShape(level, pos).isEmpty() || !level.getBlockState(pos.set(x, floor + 1, z)).isAir()
                  || !level.getBlockState(pos.set(x, floor + 2, z)).isAir()) {
               continue;
            }
            Entity mob = type.create(level);
            if (mob == null) {
               break;
            }
            mob.moveTo(x + 0.5, floor, z + 0.5, level.random.nextFloat() * 360, 0);
            if (mob instanceof Mob m) {
               m.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
               m.setPersistenceRequired();
            }
            mob.addTag(TAG + s.id);
            level.addFreshEntity(mob);
            placed++;
            break;
         }
      }
      LOG.info("Citadel section {} ({}): {} of {} placed", s.id, s.name, placed, s.mobs.length);
      if (placed > 0) {
         for (ServerPlayer near : level.getPlayers(p -> in(s, p, 6))) {
            near.displayClientMessage(Component.literal("Something stirs in " + s.name + "."), true);
         }
      }
   }

   static void onLevelTick(LevelTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
         return;
      }
      if (level.getGameTime() % 20 == 3 && !FOUGHT.isEmpty()) {
         FOUGHT.removeIf(id -> settle(level, SECTIONS.get(id)));
      }
      if (level.getGameTime() % 100 != 50) {
         return;
      }
      // nobody near the castle: every company still standing goes, and comes back whole when a hunter returns
      if (level.getPlayers(p -> !p.isSpectator() && Math.abs(p.getX()) < 200 && Math.abs(p.getZ()) < 230).isEmpty()) {
         for (Entity e : level.getEntities((Entity) null, new AABB(-120, Citadel.F - 30, -120, 120, Citadel.F + 200, 150), e -> e.getTags().stream().anyMatch(t -> t.startsWith(TAG)))) {
            e.discard();
         }
      }
   }

   static void onDeath(LivingDeathEvent event) {
      Entity dead = event.getEntity();
      if (!(dead.level() instanceof ServerLevel level)) {
         return;
      }
      for (String tag : dead.getTags()) {
         if (!tag.startsWith(TAG)) {
            continue;
         }
         int id;
         try {
            id = Integer.parseInt(tag.substring(TAG.length()));
         } catch (NumberFormatException e) {
            return;
         }
         if (id < 0 || id >= SECTIONS.size()) {
            return;
         }
         FOUGHT.add(id);
         return;
      }
   }

   /** Clears a fought section for the hunters near it once its whole company is gone; true when there is nothing more to wait for. */
   private static boolean settle(ServerLevel level, Section s) {
      List<ServerPlayer> near = level.getPlayers(p -> !p.isSpectator() && in(s, p, 40));
      if (near.isEmpty()) {
         return true;
      }
      if (!company(level, s).isEmpty()) {
         return false;
      }
      for (ServerPlayer player : near) {
         CompoundTag saved = saved(player);
         saved.putLong(CLEARED, saved.getLong(CLEARED) | 1L << s.id);
         player.displayClientMessage(Component.literal("Cleared: " + s.name), false);
      }
      return true;
   }
}
