package com.sololeveling;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The last pages (docs/story/BUILDING.md, "z1", "z2", "z3"). Each is the hunter's own: nothing here goes into chat or log, and what
 * a page says of one hunter is worked out from that hunter's own data, on their own screen.
 */
public final class LoreEnd {
   /** How long after the last floor is won its page comes: a minute. */
   static final long QUIET = 1200;
   /** When this hunter's page comes, how many hunters were there, and what they wrote on the stone. */
   private static final String DUE = "lore.end.due", RIDE = "lore.end.ride", NAME = "lore.end.name";
   static final String SITE = "headstone-quarry";
   /** What the stone waits for, not in words: this repo is read by people who play. */
   private static final String WORD = "f4f4df4551461e5f39a949886585ce74000c4dc64be2f61292c48b229947e11a";
   private static final int FLOWERS = 12;
   private static final String[] NUMBERS = {"none", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve"};

   private LoreEnd() {
   }

   // ---------------------------------------------------------------- the page after the last floor

   /** The last floor is won with this hunter on it, one of so many. */
   static void won(ServerPlayer player, int hunters) {
      PlayerData data = Sys.data(player);
      if (!Lore.has(data, page()) && data.time(DUE) == 0L) {
         data.num(RIDE, hunters);
         data.time(DUE, player.level().getGameTime() + QUIET);
      }
   }

   private static Lore.Piece page() {
      return Lore.PIECES.get("z1");
   }

   @SubscribeEvent
   static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 7 && player.tickCount > 100) {
         due(player);
      }
   }

   /** Gives the page when its time has come; a hunter who won the floor before there was one gets it at once. True if it came now. */
   static boolean due(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      Lore.Piece page = page();
      if (!page.built() || !Floors.claimed(data, Floors.FLOORS) || Lore.has(data, page) || !player.isAlive() || player.level().getGameTime() < data.time(DUE)) {
         return false;
      }
      Lore.give(player, page);
      ItemStack paper = Lore.stack(page);
      if (!player.getInventory().add(paper)) {
         player.drop(paper, false);
      }
      return true;
   }

   // ---------------------------------------------------------------- what a last page says to this hunter

   /** A last page's words as this hunter reads them; every other piece's stay as they are. {@code letter}: what the porter adds, or null. */
   public static String words(Lore.Piece piece, String text, PlayerData data, String hunter, String letter) {
      switch (piece.id()) {
         case "z1" -> {
            int n = Math.max(1, data.num(RIDE));
            return text.replaceFirst("(?m)^Visitors: .*$", "Visitors: " + (n < NUMBERS.length ? NUMBERS[n] : Integer.toString(n)) + ".");
         }
         case "z2" -> {
            // only what is true once he rests; the other half is kept for a day that has not come
            String half = text.substring(text.indexOf("\n---\n") + 5);
            return half.substring(half.indexOf('\n') + 1);
         }
         case "z3" -> {
            return text.replaceFirst("\\(the name\\)", Matcher.quoteReplacement(data.extra.getString(NAME))).replaceFirst("\\(the finder\\)", Matcher.quoteReplacement(hunter))
               + (letter == null || letter.isEmpty() ? "" : "\n\n*" + letter + "*");
         }
         default -> {
            return text;
         }
      }
   }

   // ---------------------------------------------------------------- the stone

   /** Letters only, no case. */
   static String plain(String written) {
      return written.strip().replaceAll("\\P{L}", "").toLowerCase(Locale.ROOT);
   }

   static boolean right(String written) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(plain(written).getBytes(StandardCharsets.UTF_8))).equals(WORD);
      } catch (NoSuchAlgorithmException e) {
         throw new IllegalStateException(e);
      }
   }

   /** A block of the great stone, in a world that has it. */
   static boolean stone(ServerLevel level, BlockPos pos) {
      if (!LoreKeep.house(level)) {
         return false;
      }
      int[] mid = LoreKeep.middle(SITE);
      if (mid == null) {
         return false;
      }
      int x = pos.getX() - mid[0], z = pos.getZ() - mid[1];
      return x >= 23 && x <= 24 && z >= -3 && z <= 3 && pos.getY() >= 60 && pos.getY() <= 73 && level.getBlockState(new BlockPos(mid[0] + 23, 61, mid[1])).is(Blocks.POLISHED_BLACKSTONE);
   }

   /** Before the pieces' own hand (LoreKeep, registered after this): the sign before the stone is read, unless what is held bears the right name. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void onBlock(PlayerInteractEvent.RightClickBlock event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) {
         return;
      }
      Component name = event.getItemStack().get(DataComponents.CUSTOM_NAME);
      BlockPos pos = event.getPos();
      Lore.Piece sign = LoreKeep.at(player.level(), pos);
      boolean on = sign != null && sign.id().equals("v22");
      if (name == null || !(on ? right(name.getString()) : sign == null && stone(player.serverLevel(), pos))) {
         return;
      }
      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.SUCCESS);
      call(player, name.getString());
      player.containerMenu.sendAllDataToRemote(); // the hunter's own window may think a block was laid
   }

   /** The hunter calls him by this name. Only they see or hear what comes of it, but for a flower. */
   static boolean call(ServerPlayer player, String written) {
      if (!right(written)) {
         player.playNotifySound(SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 0.8F, 0.7F);
         return false;
      }
      Lore.Piece page = Lore.PIECES.get("z3");
      PlayerData data = Sys.data(player);
      boolean first = !Lore.has(data, page);
      if (first) {
         data.extra.putString(NAME, written.strip().replaceAll("\\P{L}", "").toUpperCase(Locale.ROOT));
      }
      Lore.open(player, page);
      if (first) {
         flower(player.serverLevel());
      }
      return true;
   }

   /** One more lily of the valley on free earth at its foot, up to twelve. */
   private static void flower(ServerLevel level) {
      int[] mid = LoreKeep.middle(SITE);
      LoreKeep.Kept kept = LoreKeep.Kept.of(level);
      if (mid == null || kept.flowers >= FLOWERS) {
         return;
      }
      List<BlockPos> free = new ArrayList<>();
      for (int x = 19; x <= 21; x++) {
         for (int z = -3; z <= 3; z++) {
            BlockPos pos = new BlockPos(mid[0] + x, 59, mid[1] + z);
            if (z != 0 && level.getBlockState(pos.below()).is(BlockTags.DIRT) && level.getBlockState(pos).canBeReplaced() && !level.getBlockState(pos).is(Blocks.LILY_OF_THE_VALLEY)) {
               free.add(pos);
            }
         }
      }
      if (!free.isEmpty()) {
         level.setBlock(free.get(level.getRandom().nextInt(free.size())), Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), Block.UPDATE_ALL);
         kept.flowers++;
         kept.setDirty();
      }
   }
}
