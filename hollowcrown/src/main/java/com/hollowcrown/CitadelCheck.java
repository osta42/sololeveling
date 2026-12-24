package com.hollowcrown;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * A check of the Citadel's loot tables, the vault's seal and the section list, in the log as "[citadel check]". Only with
 * -Dhollowcrown.citadelcheck=true:
 * JAVA_TOOL_OPTIONS=-Dhollowcrown.citadelcheck=true bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class CitadelCheck {
   private static boolean done = !Boolean.getBoolean("hollowcrown.citadelcheck");

   private CitadelCheck() {
   }

   private static void say(String line) {
      HollowCrown.LOG.info("[citadel check] {}", line);
   }

   private static void check(boolean ok, String what) {
      say((ok ? "PASS " : "FAIL ") + what);
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onTick(ServerTickEvent.Post event) {
      if (done) {
         return;
      }
      done = true;
      try {
         ServerLevel level = event.getServer().overworld();
         loot(level);
         places();
         standing(level);
         sections();
         seal(level);
         companies(level);
         pockets(level);
         maps(level);
      } catch (Throwable t) {
         HollowCrown.LOG.error("[citadel check] FAIL crashed", t);
      }
   }

   /** The grade on a material, or what a piece of gear gives its wearer, as Solo Leveling reads them; nothing without it. */
   private static String grade(ItemStack stack) {
      try {
         Class<?> grades = Class.forName("com.sololeveling.GearGrades");
         Object letter = grades.getMethod("gradeOf", ItemStack.class).invoke(null, stack), bonuses = grades.getMethod("of", ItemStack.class).invoke(null, stack);
         String damage = stack.getAttributeModifiers().modifiers().stream().filter(m -> m.attribute().is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
               || m.attribute().is(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)).map(m -> String.format(" +%.1f", m.modifier().amount())).findFirst().orElse("");
         return (letter == null ? "" : " [" + letter + "]") + damage + (((Map<?, ?>) bonuses).isEmpty() ? "" : " " + bonuses);
      } catch (ReflectiveOperationException | LinkageError e) {
         return "";
      }
   }

   private static void loot(ServerLevel level) {
      for (String kind : List.of("stash", "common", "medical", "research", "military", "rare", "hoard", "vault", "boss", "boss_last")) {
         String id = "citadel/chests/" + kind;
         var table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, id)));
         int rolls = 2000, stacks = 0, empty = 0, most = 0;
         Map<String, Integer> count = new TreeMap<>();
         for (int i = 0; i < rolls; i++) {
            List<ItemStack> items = table.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST));
            stacks += items.size();
            most = Math.max(most, items.size());
            empty += items.isEmpty() ? 1 : 0;
            items.forEach(item -> count.merge(item.getItem().toString().replace("minecraft:", ""), item.getCount(), Integer::sum));
         }
         check(empty == 0 && most <= 27, id + ": " + stacks / rolls + " stacks on average, most " + most + ", empty " + empty);
         StringBuilder top = new StringBuilder("   a chest:");
         count.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(14).forEach(e -> top.append(String.format(" %s %.2f,", e.getKey(), e.getValue() / (double) rolls)));
         for (String good : List.of("diamond", "netherite_scrap", "enchanted_golden_apple", "totem_of_undying", "golden_apple", "enchanted_book")) {
            top.append(String.format(" [%s %.3f]", good, count.getOrDefault(good, 0) / (double) rolls));
         }
         say(top.toString());
         for (int i = 0; i < 3; i++) {
            List<ItemStack> one = table.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST));
            say("   one chest: " + String.join("; ", one.stream().map(s -> s.getCount() + " " + s.getHoverName().getString() + grade(s)).toList()));
         }
      }
   }

   /** Every chest on the room pages: its kind and place. */
   static final String[] CHESTS = {"rare 6 161 -23", "research -4 145 -42", "medical 8 169 -15", "research -24 177 7", "rare 0 185 -44", "rare 7 241 -6", "rare 7 257 -6", "vault 8 108 0", "rare -8 108 0",
         "medical -56 131 35", "medical -59 141 35", "common -58 151 35", "medical -68 121 55", "common -50 131 69", "common -70 132 70", "common -68 141 55", "common -62 121 89", "common -58 131 84",
         "common 59 121 41", "research 47 131 42", "research 59 141 29", "research 59 151 21", "research 51 121 69", "research 39 131 76", "research 37 141 59", "rare 66 141 71", "research 54 131 91",
         "military 8 131 109", "rare -33 161 -38", "rare -21 226 -15", "medical 19 222 -13", "military -21 220 19", "research 21 218 15", "research -54 222 -44", "common 39 202 -41", "medical -53 182 116",
         "military -14 152 126", "military 18 152 116", "medical 65 121 110"};

   /** Every chest the room pages list, and the kind of loot it should hold. */
   private static void places() {
      int wrong = 0;
      List<String> all = new java.util.ArrayList<>(List.of(CHESTS));
      all.addAll(List.of(CitadelLoot.PLACED));
      all.addAll(List.of(CitadelLoot.ADDED));
      for (String line : all) {
         String[] p = line.split(" ");
         String got = CitadelLoot.table(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
         if (!got.equals("hollow_crown:citadel/chests/" + p[0])) {
            wrong++;
            say("   " + line + " gets " + got);
         }
      }
      check(wrong == 0, all.size() + " chest places, " + wrong + " with the wrong kind");
   }

   /** Every listed chest stands in the new world with its table; then the added ones are taken away and an older world's hunter gets them back. */
   private static void standing(ServerLevel level) {
      List<String> all = new java.util.ArrayList<>(List.of(CHESTS));
      all.addAll(List.of(CitadelLoot.PLACED));
      all.addAll(List.of(CitadelLoot.ADDED));
      check(all.stream().filter(line -> !stands(level, line)).count() == 0, all.size() + " chests stand in the world, each with its loot");
      FakePlayer hunter = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "check"));
      hunter.tickCount = 11;
      for (String line : CitadelLoot.ADDED) {
         level.setBlockAndUpdate(at(line), Blocks.AIR.defaultBlockState());
      }
      Clears.of(level).chests.clear();
      for (int i = 0; i < 2; i++) {
         for (String line : CitadelLoot.ADDED) {
            hunter.setPos(at(line).getCenter());
            CitadelLoot.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(hunter));
         }
         check(java.util.Arrays.stream(CitadelLoot.ADDED).filter(line -> stands(level, line)).count() == (i == 0 ? CitadelLoot.ADDED.length : CitadelLoot.ADDED.length - 1),
               i == 0 ? "a castle made before them gets all " + CitadelLoot.ADDED.length + " added chests" : "one that was taken away does not come back");
         level.setBlockAndUpdate(at(CitadelLoot.ADDED[0]), Blocks.AIR.defaultBlockState());
      }
      Clears.of(level).chests.clear(0);
      hunter.setPos(at(CitadelLoot.ADDED[0]).getCenter());
      CitadelLoot.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(hunter));
   }

   private static BlockPos at(String line) {
      String[] p = line.split(" ");
      return new BlockPos(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
   }

   private static boolean stands(ServerLevel level, String line) {
      BlockPos pos = at(line);
      level.getChunkAt(pos);
      var entity = level.getBlockEntity(pos);
      boolean good = level.getBlockState(pos).is(Blocks.CHEST) && entity != null && entity.saveWithoutMetadata(level.registryAccess()).getString("LootTable").equals("hollow_crown:citadel/chests/" + line.split(" ")[0]);
      if (!good) {
         say("   " + line + ": " + level.getBlockState(pos));
      }
      return good;
   }

   private static void sections() {
      long bits = 0;
      int near = 0;
      for (CitadelHostiles.Section s : CitadelHostiles.SECTIONS) {
         bits |= 1L << s.id();
         for (CitadelFights.Spot spot : CitadelFights.SPOTS) {
            if (spot.up() == s.up() && spot.x() >= s.x1() - 7 && spot.x() <= s.x2() + 8 && spot.z() >= s.z1() - 7 && spot.z() <= s.z2() + 8) {
               near++;
               say("   " + s.name() + " is within 7 blocks of " + spot.name());
            }
         }
      }
      check(Long.bitCount(bits) == CitadelHostiles.SECTIONS.size() && near == 0, CitadelHostiles.SECTIONS.size() + " sections, each with its own bit, none at a boss's place");
   }

   /** Every company called up once by a hunter standing in the room's corner, then taken away again. */
   private static void companies(ServerLevel level) {
      FakePlayer hunter = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "check"));
      int whole = 0;
      for (CitadelHostiles.Section s : CitadelHostiles.SECTIONS) {
         for (int cx = s.x1() - 4 >> 4; cx <= s.x2() + 4 >> 4; cx++) {
            for (int cz = s.z1() - 4 >> 4; cz <= s.z2() + 4 >> 4; cz++) {
               level.getChunk(cx, cz);
            }
         }
         hunter.moveTo(s.x1() + 0.5, Citadel.F + s.up() + 1, s.z1() + 0.5);
         int placed = CitadelHostiles.rouse(level, s, hunter);
         if (placed == s.mobs().length) {
            whole++;
         } else {
            say("   " + s.id() + " " + s.name() + ": " + placed + " of " + s.mobs().length);
         }
      }
      check(whole == CitadelHostiles.SECTIONS.size(), whole + " of " + CitadelHostiles.SECTIONS.size() + " companies whole, each on clear dry ground");
   }

   /**
    * The floor of a room for finding out where a monster gets stuck: O a big one (1.5 wide, 4 high) stands there, o only a
    * man-sized one (1 wide, 2.5 high), + a step of up to one block with room above it, # nothing. North is up, west left.
    */
   private static void maps(ServerLevel level) {
      // other places can be looked at too: -Dhollowcrown.citadelareas=x1:z1:x2:z2:up,...
      List<CitadelHostiles.Section> all = new java.util.ArrayList<>(CitadelHostiles.SECTIONS);
      String ids = System.getProperty("hollowcrown.citadelmaps", "");
      for (String area : System.getProperty("hollowcrown.citadelareas", "").split(",")) {
         if (!area.isEmpty()) {
            int[] n = java.util.Arrays.stream(area.split(":")).mapToInt(Integer::parseInt).toArray();
            all.add(new CitadelHostiles.Section(100 + all.size(), area, n[0], n[1], n[2], n[3], n[4], null));
            ids += "," + (99 + all.size());
            for (int cx = n[0] - 4 >> 4; cx <= n[2] + 4 >> 4; cx++) {
               for (int cz = n[1] - 4 >> 4; cz <= n[3] + 4 >> 4; cz++) {
                  level.getChunk(cx, cz);
               }
            }
         }
      }
      for (String id : ids.split(",")) {
         for (CitadelHostiles.Section s : all) {
            if (!id.equals("" + s.id())) {
               continue;
            }
            say("map of " + s.id() + " " + s.name() + ", x " + s.x1() + " to " + s.x2());
            int y = Citadel.F + s.up() + 1;
            for (int z = s.z1(); z <= s.z2(); z++) {
               StringBuilder row = new StringBuilder();
               for (int x = s.x1(); x <= s.x2(); x++) {
                  row.append(room(level, x, y + 0.13, z, 1.5, 3.8) ? 'O' : room(level, x, y + 0.13, z, 1, 2.4) ? 'o' : room(level, x, y + 1.01, z, 1, 2.4) ? '+' : '#');
               }
               say(String.format("%4d %s", z, row));
            }
         }
      }
   }

   /**
    * Whether a company could appear cut off from the rest of its room: every place in the open part where a body fits must
    * join the room's largest walkable floor (steps of one block count). For a man-sized body and for a big one.
    */
   private static void pockets(ServerLevel level) {
      int cut = 0;
      for (CitadelHostiles.Section s : CitadelHostiles.SECTIONS) {
         int y = Citadel.F + s.up() + 1, w = s.x2() - s.x1() + 1, d = s.z2() - s.z1() + 1;
         for (double[] body : new double[][] {{1, 2.4}, {1.5, 3.8}}) {
            boolean[] stand = new boolean[w * d], walk = new boolean[w * d];
            for (int i = 0; i < w * d; i++) {
               stand[i] = room(level, s.x1() + i % w, y + 0.13, s.z1() + i / w, body[0], body[1]);
               walk[i] = stand[i] || room(level, s.x1() + i % w, y + 1.01, s.z1() + i / w, body[0], body[1]);
            }
            int[] part = new int[w * d];
            int parts = 0, best = 0, most = 0;
            for (int i = 0; i < w * d; i++) {
               if (!walk[i] || part[i] != 0) {
                  continue;
               }
               java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>(List.of(i));
               part[i] = ++parts;
               int size = 0;
               while (!next.isEmpty()) {
                  int c = next.poll();
                  size++;
                  for (int[] go : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                     int cx = c % w + go[0], cz = c / w + go[1], to = cz * w + cx;
                     if (cx >= 0 && cx < w && cz >= 0 && cz < d && walk[to] && part[to] == 0) {
                        part[to] = parts;
                        next.add(to);
                     }
                  }
               }
               if (size > most) {
                  most = size;
                  best = parts;
               }
            }
            StringBuilder off = new StringBuilder();
            int[] o = s.open();
            for (int i = 0; i < w * d; i++) {
               int x = s.x1() + i % w, z = s.z1() + i / w;
               if (stand[i] && part[i] != best && x >= o[0] && x <= o[2] && z >= o[1] && z <= o[3]) {
                  off.append(' ').append(x).append(',').append(z);
               }
            }
            if (!off.isEmpty()) {
               cut++;
               say("   " + s.id() + " " + s.name() + ", body " + body[0] + " wide: cut off at" + off);
            }
         }
      }
      check(cut == 0, "no company can appear cut off from its room; rooms and sizes with such places: " + cut);
   }

   private static boolean room(ServerLevel level, int x, double y, int z, double wide, double high) {
      return level.noCollision(new AABB(x + 0.5 - wide / 2, y, z + 0.5 - wide / 2, x + 0.5 + wide / 2, y + high, z + 0.5 + wide / 2).deflate(0.001));
   }

   private static void seal(ServerLevel level) {
      BlockPos pos = CitadelLoot.SEALED;
      level.getChunkAt(pos);
      if (!level.getBlockState(pos).is(Blocks.CHEST)) {
         say("   no chest generated at " + pos.toShortString() + "; placing one");
         level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
         level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
      }
      FakePlayer hunter = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "check"));
      hunter.moveTo(pos.getX() - 1.5, pos.getY(), pos.getZ() + 0.5);
      BlockHitResult hit = new BlockHitResult(pos.getCenter(), Direction.WEST, pos, false);
      check(CommonHooks.onRightClickBlock(hunter, InteractionHand.MAIN_HAND, pos, hit).isCanceled(), "the sealed chest refuses a hunter who has not beaten Maledictus");
      check(!CommonHooks.onRightClickBlock(hunter, InteractionHand.MAIN_HAND, new BlockPos(-8, pos.getY(), 0), hit).isCanceled(), "the west chest opens for anyone");
      check(!hunter.gameMode.destroyBlock(pos) && !hunter.gameMode.destroyBlock(pos.below()) && level.getBlockState(pos).is(Blocks.CHEST), "neither it nor the floor under it can be broken");
      CompoundTag kept = new CompoundTag();
      kept.putInt("hc_citadel_cleared", 1 << 4);
      hunter.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
      check(CommonHooks.onRightClickBlock(hunter, InteractionHand.MAIN_HAND, pos, hit).isCanceled(), "beating another boss does not open it");
      kept.putInt("hc_citadel_cleared", 1 << CitadelLoot.MALEDICTUS);
      check(!CommonHooks.onRightClickBlock(hunter, InteractionHand.MAIN_HAND, pos, hit).isCanceled(), "beating Maledictus opens it");
   }
}
