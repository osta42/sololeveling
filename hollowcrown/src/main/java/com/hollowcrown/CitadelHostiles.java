package com.hollowcrown;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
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
 * boss to boss", enemies the "Pack's biggest monsters", "fewer and much harder per room", "Cleared stays cleared").
 * Each guarded room is one section with its own company from the approved roster; every other room is quiet. The company
 * appears when a hunter who has not cleared the room steps into it; when the last of it dies, every hunter near has
 * cleared the room for good. A company nobody is near any more is taken away and comes back whole.
 *
 * What a hunter has cleared is one 64-bit number, a bit for each section's id. AN ID IS FOR EVER once a version with it
 * is installed: never change or reuse one, only add (docs/overhaul/enemies.md has the list). West wing 0 to 15, east
 * wing 16 to 31, grounds 32 to 47, keep 48 to 63.
 */
final class CitadelHostiles {
   /**
    * A guarded room: its id (0 to 63), its name, its corners inside the walls, its floor (blocks above the ground
    * floor), the open part of it where the company appears (x1, z1, x2, z2), and who holds it.
    */
   record Section(int id, String name, int x1, int z1, int x2, int z2, int up, int[] open, String... mobs) {
   }

   private static final String LM = "legendary_monsters:", MM = "mutantmonsters:", CA = "cataclysm:";
   private static final String GUARD = LM + "guard", KNIGHT = LM + "knights_armor", H_GUARD = LM + "haunted_guard", BEHEADED = LM + "beheaded_knight";
   private static final String H_KNIGHT = LM + "haunted_knight", RISEN = LM + "resurrected_knight", EYE = LM + "wandering_eye", FRACTURED = LM + "fractured";
   private static final String M_ZOMBIE = MM + "mutant_zombie", M_SKELETON = MM + "mutant_skeleton", M_ENDERMAN = MM + "mutant_enderman", M_CREEPER = MM + "mutant_creeper";
   private static final String CRAB = CA + "amethyst_crab", DRAUGR = CA + "draugr", ELITE = CA + "elite_draugr", ROYAL = CA + "royal_draugr";
   /** Who stands in when a monster's mod is missing; any other name becomes a wither skeleton. */
   private static final Map<String, EntityType<?>> STAND_IN = Map.of(M_ZOMBIE, EntityType.HUSK, M_SKELETON, EntityType.STRAY, M_ENDERMAN, EntityType.ENDERMAN, M_CREEPER, EntityType.CREEPER,
         CRAB, EntityType.SPIDER, EYE, EntityType.WITCH, FRACTURED, EntityType.STRAY, GUARD, EntityType.VINDICATOR, KNIGHT, EntityType.VINDICATOR);
   static final List<Section> SECTIONS = new ArrayList<>();

   /** A guarded room whose whole floor will do. */
   private static void room(int id, String name, int x1, int z1, int x2, int z2, int up, String... mobs) {
      room(id, name, x1, z1, x2, z2, up, open(x1, z1, x2, z2), mobs);
   }

   private static void room(int id, String name, int x1, int z1, int x2, int z2, int up, int[] open, String... mobs) {
      if (id < 0 || id > 63 || byId(id) != null) {
         throw new IllegalArgumentException("Citadel section id " + id);
      }
      SECTIONS.add(new Section(id, name, x1, z1, x2, z2, up, open, mobs));
   }

   private static int[] open(int x1, int z1, int x2, int z2) {
      return new int[] {x1, z1, x2, z2};
   }

   static {
      // the healing wing (west), 0 to 15
      room(0, "the infirmary ward", -60, 14, -36, 22, 0, M_ZOMBIE, H_GUARD);
      room(1, "the baths", -60, 24, -36, 32, 10, H_GUARD, BEHEADED);
      room(2, "the operating theatre", -60, 14, -36, 32, 20, open(-55, 19, -41, 27), M_SKELETON, BEHEADED);
      room(3, "the long ward", -60, 14, -36, 22, 30, M_ZOMBIE, M_ZOMBIE);
      room(4, "the examination room", -53, 47, -36, 56, 0, H_GUARD, H_GUARD);
      room(5, "the consulting room", -72, 58, -55, 67, 0, open(-66, 59, -56, 65), BEHEADED, H_GUARD);
      room(6, "the soldier's room", -53, 47, -36, 56, 10, BEHEADED, BEHEADED);
      room(7, "the scholar's room", -72, 58, -55, 67, 10, open(-72, 59, -55, 66), M_SKELETON);
      room(8, "the fallen suite", -53, 58, -36, 67, 20, M_ZOMBIE);
      room(9, "the general's suite", -72, 58, -55, 67, 20, open(-72, 59, -55, 66), BEHEADED, BEHEADED, H_GUARD);
      room(10, "the kitchen", -62, 83, -36, 92, 0, open(-47, 84, -37, 91), M_ZOMBIE);
      room(11, "the dining hall", -62, 94, -36, 104, 0, open(-47, 99, -37, 102), H_GUARD, H_GUARD, BEHEADED); // this side of the barricade: they are too wide to get past it
      room(12, "the ambassador's rooms", -62, 83, -36, 92, 10, H_GUARD, BEHEADED);
      room(13, "the bone-setter's room", -53, 58, -36, 67, 0, open(-52, 60, -37, 64), M_SKELETON, H_GUARD);
      room(14, "the leech room", -53, 69, -36, 78, 0, open(-52, 72, -37, 75), BEHEADED, H_GUARD);
      room(15, "the visiting physician's rooms", -62, 94, -36, 104, 10, open(-49, 96, -37, 101), M_ZOMBIE, BEHEADED);
      // the research wing (east), 16 to 31
      room(16, "the reception", 36, 14, 60, 22, 0, open(39, 14, 50, 22), FRACTURED, FRACTURED);
      room(17, "the great laboratory", 36, 24, 60, 32, 10, open(39, 25, 50, 31), CRAB, EYE);
      room(18, "the broken cell", 36, 24, 60, 32, 20, open(39, 25, 50, 31), M_ENDERMAN);
      room(19, "the collection", 36, 34, 60, 42, 30, open(38, 35, 57, 41), FRACTURED, FRACTURED, EYE);
      room(20, "the loading hall", 55, 58, 72, 67, 0, open(60, 59, 69, 65), M_CREEPER);
      room(21, "the enchantment room", 55, 58, 72, 67, 10, open(60, 59, 68, 65), EYE, EYE);
      room(22, "the creature containment", 55, 47, 72, 56, 20, open(56, 50, 70, 56), M_ENDERMAN, FRACTURED);
      room(23, "the circle", 55, 58, 72, 67, 20, open(60, 59, 67, 66), FRACTURED, EYE);
      room(24, "the herb room", 36, 91, 58, 100, 0, open(40, 92, 54, 98), EYE, FRACTURED);
      room(25, "the archives", 36, 81, 58, 89, 10, open(39, 82, 49, 88), FRACTURED, FRACTURED, EYE);
      room(26, "the cold store", 55, 47, 72, 56, 0, open(56, 50, 71, 54), FRACTURED, FRACTURED, EYE);
      room(27, "the hall of the charged stone", 36, 47, 53, 56, 10, open(37, 51, 52, 54), M_CREEPER, EYE);
      room(28, "the threshold", 36, 47, 53, 56, 20, open(37, 49, 52, 54), M_ENDERMAN, FRACTURED);
      room(29, "the proving room", 36, 34, 60, 42, 20, open(46, 35, 56, 39), CRAB, FRACTURED);
      // the grounds, 32 to 47
      room(32, "the gate passage", -8, 106, 8, 122, 0, open(-5, 112, 5, 120), GUARD, GUARD);
      room(33, "the guard hall", -8, 106, 8, 122, 10, open(-5, 109, 5, 120), KNIGHT, KNIGHT, GUARD);
      room(34, "the arms store", -25, 100, -11, 108, 0, open(-22, 101, -11, 107), KNIGHT);
      room(35, "the quartermaster's workshop", 11, 100, 25, 108, 10, open(11, 101, 24, 107), GUARD, KNIGHT);
      room(36, "the hall of petitions", -48, -38, -30, -14, 0, open(-40, -22, -31, -15), DRAUGR, DRAUGR, DRAUGR);
      room(37, "the war room", -48, -38, -30, -14, 20, open(-37, -24, -31, -15), H_KNIGHT, H_KNIGHT);
      room(38, "the sealed council", -48, -38, -30, -14, 40, open(-47, -22, -40, -16), ROYAL, ELITE);
      room(39, "the medical registry", 30, -36, 48, -14, 0, open(31, -29, 41, -15), H_KNIGHT, DRAUGR, DRAUGR);
      room(40, "the inquest", 30, -36, 48, -14, 30, open(31, -30, 38, -24), ELITE, ELITE);
      room(41, "the hall of the great balance", 28, -9, 40, 9, 0, open(28, -8, 34, 8), RISEN, RISEN);
      room(42, "the restricted records", 30, -36, 48, -14, 20, open(35, -31, 41, -16), H_KNIGHT, H_KNIGHT);
      room(43, "the cabinet of relics", -48, -38, -30, -14, 30, open(-46, -33, -36, -29), ROYAL, ELITE);
      room(44, "the music room", 28, -9, 40, 9, 56, open(30, -1, 38, 7), RISEN, RISEN);
      // the keep, 48 to 63
      room(48, "the physicians' common room", -8, -8, 8, 8, 48, ELITE, ELITE);
      room(49, "the royal antechamber", -8, -8, 8, 8, 56, ROYAL, H_KNIGHT);
      room(50, "the bell chamber", -10, -10, 10, 10, 120, open(-4, -2, 4, 7), RISEN, RISEN); // the middle: the corners lie behind the eight-sided wall
      room(51, "the winter garden", -12, -43, 12, -20, 48, open(-7, -32, 7, -21), H_KNIGHT, H_KNIGHT);
      room(52, "the royal guest chamber", -12, -42, 12, -20, 56, open(-7, -33, 7, -22), ROYAL, H_KNIGHT);
      room(53, "the archive behind the grille", -11, -45, 11, -26, 24, open(-10, -32, 10, -27), RISEN, RISEN);
      room(54, "the stone king's apse", -11, -32, 11, -24, 0, open(-8, -30, 8, -24), ROYAL, ELITE, ELITE);
   }

   static final String CLEARED = "hc_citadel_rooms", TAG = "hc_citadel_room_";

   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

   private CitadelHostiles() {
   }

   static CompoundTag saved(Player player) {
      CompoundTag root = player.getPersistentData();
      if (!root.contains(Player.PERSISTED_NBT_TAG)) {
         root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
      }
      return root.getCompound(Player.PERSISTED_NBT_TAG);
   }

   /** Which sections a hunter has cleared, a bit for each id. */
   static long cleared(Player player) {
      return saved(player).getLong(CLEARED);
   }

   static boolean in(Section s, Entity e, double grow) {
      int floor = Citadel.F + s.up + 1;
      return e.getX() >= s.x1 - grow && e.getX() <= s.x2 + 1 + grow && e.getZ() >= s.z1 - grow && e.getZ() <= s.z2 + 1 + grow && e.getY() >= floor - 1.5 - grow && e.getY() <= floor + 5 + grow;
   }

   /** Sections one of whose company has fallen: each is cleared once nothing of the company is left. */
   private static final Set<Integer> FOUGHT = new HashSet<>();

   /** Sections already reported as short of clear ground, so the log says it once. */
   private static final Set<Integer> TOLD = new HashSet<>();

   private static Section byId(int id) {
      for (Section s : SECTIONS) {
         if (s.id == id) {
            return s;
         }
      }
      return null;
   }

   /** Everything left of a section's company, bodies too: a Mutant Zombie that has fallen may get up again. */
   static List<Entity> company(ServerLevel level, Section s) {
      int floor = Citadel.F + s.up + 1;
      return level.getEntities((Entity) null, new AABB(s.x1 - 48, floor - 40, s.z1 - 48, s.x2 + 48, floor + 40, s.z2 + 48), e -> !e.isRemoved() && e.getTags().contains(TAG + s.id));
   }

   static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 7 || player.level().dimension() != Level.OVERWORLD || player.isSpectator()
            || player.level().getDifficulty() == Difficulty.PEACEFUL || Math.abs(player.getX()) > 110 || Math.abs(player.getZ()) > 140) {
         return;
      }
      long cleared = cleared(player);
      ServerLevel level = player.serverLevel();
      for (Section s : SECTIONS) {
         // one being fought waits for settle(), or a fresh company would stand up in the moment between the last death and the clearing
         if ((cleared >> s.id & 1) == 0 && !FOUGHT.contains(s.id) && in(s, player, 0) && company(level, s).isEmpty()) {
            rouse(level, s, player);
         }
      }
   }

   /** Puts a section's company in its room; how many found a place. */
   static int rouse(ServerLevel level, Section s, Player player) {
      List<Entity> placed = new ArrayList<>();
      for (String name : s.mobs) {
         EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(name)).orElse(null);
         if (type == null) {
            type = STAND_IN.getOrDefault(name, EntityType.WITHER_SKELETON);
         }
         Entity mob = type.create(level);
         if (mob == null || !stand(level, s, mob, player, placed)) {
            continue;
         }
         if (mob instanceof Mob m) {
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
            m.setPersistenceRequired();
         }
         mob.addTag(TAG + s.id);
         if (level.addFreshEntity(mob)) {
            placed.add(mob);
         }
      }
      if (placed.size() == s.mobs.length || TOLD.add(s.id)) {
         LOG.info("Citadel section {} ({}): {} of {} placed", s.id, s.name, placed.size(), s.mobs.length);
      }
      if (!placed.isEmpty()) {
         for (ServerPlayer near : level.getPlayers(p -> in(s, p, 6))) {
            near.displayClientMessage(Component.literal("Something stirs in " + s.name + "."), true);
         }
      }
      return placed.size();
   }

   /** Moves a monster to clear ground: in the room's open part and well away from the hunter if it can, else closer, else anywhere in the room. */
   private static boolean stand(ServerLevel level, Section s, Entity mob, Player player, List<Entity> placed) {
      int[][] boxes = {s.open, s.open, open(s.x1, s.z1, s.x2, s.z2)};
      int[] away = {7, 4, 4};
      for (int pass = 0; pass < boxes.length; pass++) {
         int[] b = boxes[pass];
         List<BlockPos> spots = new ArrayList<>();
         for (int x = b[0]; x <= b[2]; x++) {
            for (int z = b[1]; z <= b[3]; z++) {
               spots.add(new BlockPos(x, Citadel.F + s.up + 1, z));
            }
         }
         Collections.shuffle(spots, new java.util.Random(level.random.nextLong()));
         for (BlockPos spot : spots) {
            if (player.distanceToSqr(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5) >= away[pass] * away[pass] && fits(level, mob, spot, placed)) {
               return true;
            }
         }
      }
      return false;
   }

   /** Whether the whole of a monster fits at a spot, on solid ground, dry, and clear of the rest; it is left standing there if so. */
   private static boolean fits(ServerLevel level, Entity mob, BlockPos spot, List<Entity> placed) {
      if (!level.getBlockState(spot.below()).isCollisionShapeFullBlock(level, spot.below())) {
         return false;
      }
      // a carpet lifts it a little; anything higher is furniture
      var cover = level.getBlockState(spot).getCollisionShape(level, spot);
      double lift = cover.isEmpty() ? 0 : cover.max(Direction.Axis.Y);
      if (lift > 0.13) {
         return false;
      }
      mob.moveTo(spot.getX() + 0.5, spot.getY() + lift, spot.getZ() + 0.5, level.random.nextFloat() * 360, 0);
      AABB body = mob.getBoundingBox();
      // from a hand's breadth up, so a carpet's edge does not count
      AABB clear = new AABB(body.minX, body.minY + 0.13, body.minZ, body.maxX, body.maxY, body.maxZ);
      return level.noCollision(mob, clear) && !level.containsAnyLiquid(clear) && placed.stream().noneMatch(e -> e.getBoundingBox().intersects(body));
   }

   static void onLevelTick(LevelTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
         return;
      }
      if (level.getGameTime() % 20 == 3 && !FOUGHT.isEmpty()) {
         FOUGHT.removeIf(id -> settle(level, byId(id)));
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
         if (byId(id) == null) {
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
