package com.sololeveling;

import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** The Lords of the ash in the self-test: each one built, and the frame proved with {@link AshLordSample}. */
final class AshLordTest {
   private AshLordTest() {
   }

   @SuppressWarnings("unchecked")
   private static AshLord make(ServerLevel level, AshPlan plan, FakePlayer near, int reach) {
      var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, plan.row.code() + "_lord"));
      if (!(type.create(level) instanceof AshLord lord)) {
         return null;
      }
      lord.moveTo(near.getX() + 5.0, near.getY(), near.getZ(), 0.0F, 0.0F);
      CompoundTag ground = new CompoundTag();
      ground.putInt("x", lord.getBlockX());
      ground.putInt("y", lord.getBlockY());
      ground.putInt("z", lord.getBlockZ());
      ground.putInt("reach", reach);
      lord.getPersistentData().put(AshLord.GROUND, ground);
      level.addFreshEntity(lord);
      return lord;
   }

   /** Runs its own mind only: the level's tick is one long test. */
   private static void step(AshLord lord, int ticks) {
      for (int i = 0; i < ticks && !lord.isRemoved(); i++) {
         lord.tickCount++;
         lord.customServerAiStep();
      }
   }

   static void run(ServerLevel level, FakePlayer player, BiConsumer<String, Boolean> check) {
      List<AshPlan> all = AshPlan.lords();
      check.accept("the stand-in Lord is there for tests and only so", all.stream().anyMatch(p -> p.row == AshPlan.SAMPLE) == Boolean.getBoolean("sololeveling.samplefloor"));
      check.accept("without the Hollow Crown no place is seen and nothing breaks", !Explored.seen(player, "dry-quay") && !Explored.beaten(player, "cortege") && Explored.allBeaten(player).isEmpty()
         && Explored.where("dry-quay") == null && !Explored.loaded(level, "dry-quay") && Explored.places("ash").isEmpty());
      for (AshPlan.Row row : AshPlan.ROWS) {
         check.accept("Lord " + row.name() + " is weaker than the Citadel's weakest boss", row.health() < CitadelSpoils.BOSS_HEALTH[0] && row.attack() < CitadelSpoils.BOSS_BLOW[0]);
      }
      int was = Sys.data(player).level;
      Sys.data(player).level = 80;
      level.players().add(player);
      // vanilla's own limit is 1,024 health; the pack lifts it, and so does this test, or none of the numbers could be seen
      Double limit = limit(null);
      limit(1000000.0);
      try {
         for (AshPlan plan : all) {
            one(level, player, plan, check);
         }
      } finally {
         limit(limit);
         level.players().remove(player);
         Sys.data(player).level = was;
      }
   }

   /** The most health a creature can have; a number sets it. */
   static Double limit(Double to) {
      try {
         var field = net.minecraft.world.entity.ai.attributes.RangedAttribute.class.getDeclaredField("maxValue");
         field.setAccessible(true);
         if (to != null) {
            field.setDouble(Attributes.MAX_HEALTH.value(), to);
         }
         return field.getDouble(Attributes.MAX_HEALTH.value());
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void one(ServerLevel level, FakePlayer player, AshPlan plan, BiConsumer<String, Boolean> check) {
      AshPlan.Row row = plan.row;
      String what = "Lord " + row.name();
      player.setHealth(player.getMaxHealth());
      AshLord lord = make(level, plan, player, 20);
      check.accept(what + " is registered as " + row.code() + "_lord", lord != null);
      if (lord == null) {
         return;
      }
      check.accept(what + " has a name and a keepsake with words", net.minecraft.locale.Language.getInstance().has("entity.solo_leveling." + row.code() + "_lord")
         && net.minecraft.locale.Language.getInstance().has(plan.words() + ".keepsake") && net.minecraft.locale.Language.getInstance().has(plan.words() + ".keepsake.line") && !plan.keepsake().isEmpty());
      check.accept(what + " has exactly its row's numbers (" + lord.getMaxHealth() + ", " + lord.getAttributeValue(Attributes.ATTACK_DAMAGE) + ", level " + Mobs.level(lord) + ")",
         Math.abs(lord.getMaxHealth() - row.health()) < 1.0 && Math.abs(lord.getAttributeValue(Attributes.ATTACK_DAMAGE) - row.attack()) < 0.1 && Mobs.level(lord) == row.level() && lord.getHealth() == lord.getMaxHealth());
      check.accept(what + " counts as a boss, and its blows are not cut", Events.category(lord) == Events.Category.BOSS && CitadelSpoils.blow(lord, level.damageSources().mobAttack(lord), 900.0F) == 900.0F);
      lord.measure(1);
      check.accept(what + " keeps its numbers when it is measured again", Math.abs(lord.getMaxHealth() - row.health()) < 1.0 && Math.abs(lord.getAttributeValue(Attributes.ATTACK_DAMAGE) - row.attack()) < 0.1);
      lord.measure(110);
      check.accept(what + " grows with a hunter past level 100 (" + lord.getMaxHealth() + ")", lord.getMaxHealth() > row.health() * 1.01 && lord.getMaxHealth() < row.health() * 2.0);
      lord.measure(1);
      var blow = level.damageSources().playerAttack(player);
      check.accept(what + " sleeps (" + lord.act() + ")", lord.asleep());
      var stray = net.minecraft.world.entity.EntityType.HUSK.create(lord.level());
      stray.moveTo(lord.getX() + 2, lord.getY(), lord.getZ());
      stray.addTag("hc_waste_life");
      check.accept(what + " sleeps on when a stray creature strikes it", !lord.hurt(lord.damageSources().mobAttack(stray), 50.0F) && lord.asleep() && lord.getHealth() == lord.getMaxHealth());
      boolean hurt = lord.hurt(blow, 500.0F);
      check.accept(what + " is woken by the first blow, which counts, as for a gate's Lord (" + hurt + ", " + lord.getHealth() + " of " + lord.getMaxHealth() + ", act " + lord.act() + ")", hurt && lord.getHealth() < lord.getMaxHealth() && lord.act() == GateLord.WAKE);
      check.accept(what + " stands as firm as a gate's Lord (" + Combat.maxPosture(lord) + ")", Combat.maxPosture(lord) >= lord.getMaxHealth() * Combat.HARD_POSTURE - 1.0F);
      lord.setHealth(lord.getMaxHealth());
      step(lord, 200);
      check.accept(what + " wakes for a hunter and says that its fight has begun", !lord.asleep() && lord.getPersistentData().getBoolean(AshLord.BEGUN));
      // the edge of its ground
      double x = player.getX();
      player.setPos(lord.getPersistentData().getCompound(AshLord.GROUND).getInt("x") + 20 + AshLord.EDGE + 3, player.getY(), player.getZ());
      float full = lord.getHealth();
      lord.invulnerableTime = 0;
      check.accept(what + " sees nobody beyond its ground and takes nothing from there", lord.hunters(200.0).isEmpty() && !lord.hurt(blow, 500.0F) && lord.getHealth() == full);
      player.setPos(x, player.getY(), player.getZ());
      lord.setPos(player.getX() + 5.0, player.getY(), player.getZ()); // back beside its hunter: Crake may have stepped away in the 200 ticks above (see below)
      check.accept(what + " sees the hunter on it", lord.hunters(200.0).contains(player));
      // a party
      FakePlayer friend = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(UUID.nameUUIDFromBytes("ash-friend".getBytes()), "AshFriend"));
      friend.setPos(player.getX(), player.getY(), player.getZ() + 1.0);
      level.players().add(friend);
      // the test can hang in the air, 200 blocks over the land: an attack that steps to a place on the floor (Crake's Tomb)
      // takes the Lord out of sight of its hunters, which cannot happen on a real ground
      for (int i = 0; i < 21; i++) {
         lord.setPos(player.getX() + 5.0, player.getY(), player.getZ());
         step(lord, 1);
      }
      float two = lord.getMaxHealth();

      String state = "tick " + lord.tickCount + ", act " + lord.act() + ", " + lord.hunters(200.0).size() + " hunters seen of " + level.players().size() + ", it at " + lord.position() + ", removed " + lord.isRemoved()
         + ", hunter at " + player.position() + " alive " + player.isAlive() + ", friend at " + friend.position() + " alive " + friend.isAlive() + " mode " + friend.gameMode.getGameModeForPlayer();
      step(lord, 40);
      level.players().remove(friend);
      step(lord, 40);
      check.accept(what + " has six tenths more health for a second hunter, once, and keeps it (" + full + ", " + two + ", " + lord.getHealth() + " of " + lord.getMaxHealth() + "; " + state + ")", Math.abs(two - full * 1.6F) < 2.0F && lord.getMaxHealth() == two && Math.abs(lord.getHealth() - two) < 2.0F);
      // no blow skips a phase
      StringBuilder path = new StringBuilder();
      boolean held = true;
      for (int phase = 1; phase < row.phases(); phase++) {
         player.setHealth(player.getMaxHealth());
         lord.invulnerableTime = 0;
         lord.hurt(blow, 1.0E7F);
         float floor = lord.getMaxHealth() * (1.0F - phase / (float)row.phases());
         held &= lord.isAlive() && Math.abs(lord.getHealth() - floor) < 2.0F;
         // the world's clock stands still in this test: it would reel for ever, and what it lost in this second would shield it for ever
         Combat.POSTURE.remove(lord.getUUID());
         CitadelSpoils.PACES.remove(lord);
         for (int i = 0; i < 200 && lord.phase() == phase; i++) {
            step(lord, 1);
         }
         held &= lord.phase() == phase + 1 && lord.act() == GateLord.TURN;
         lord.invulnerableTime = 0;
         held &= !lord.hurt(blow, 1.0E7F) && lord.isAlive();
         path.append(lord.phase()).append(':').append(lord.getHealth()).append(' ');
         for (int i = 0; i < 400 && lord.act() == GateLord.TURN; i++) {
            step(lord, 1);
         }
         held &= lord.act() != GateLord.TURN;
      }
      check.accept(what + ": a blow of ten million ends no more than a phase, and none lands while it turns (" + path + ")", held);
      // the end, and what it leaves
      lord.invulnerableTime = 0;
      lord.hurt(blow, 1.0E7F);
      List<AshChest> chests = level.getEntitiesOfClass(AshChest.class, lord.getBoundingBox().inflate(12.0));
      check.accept(what + " falls in its last phase and leaves one chest (" + lord.getHealth() + " left, act " + lord.act() + ", " + chests.size() + " chests)", !lord.isAlive() && chests.size() == 1);
      if (chests.size() == 1) {
         chest(level, player, friend, plan, chests.get(0), what, check);
      }
      lord.discard();
      // the raid's checks count every monster near them, and no tick passes before they do
      long left = level.getEntitiesOfClass(FloorMob.class, lord.getBoundingBox().inflate(100.0), one -> !one.isRemoved()).size();
      check.accept(what + " takes all it raised along when it goes (" + left + " left)", left == 0);
      rolls(level, player, plan, what, check);
   }

   private static void chest(ServerLevel level, FakePlayer player, FakePlayer friend, AshPlan plan, AshChest chest, String what, BiConsumer<String, Boolean> check) {
      Sys.data(player).extra.remove("ash.won." + plan.row.name());
      SimpleContainer mine = chest.own(player);
      int filled = 0;
      for (int i = 0; mine != null && i < mine.getContainerSize(); i++) {
         filled += mine.getItem(i).isEmpty() ? 0 : 1;
      }
      check.accept(what + "'s chest holds the hunter's own spoils and nothing for one who took no part (" + filled + ")", filled >= 8 && chest.own(friend) == null && chest.own(player) == mine);
      CompoundTag saved = new CompoundTag();
      chest.addAdditionalSaveData(saved);
      AshChest again = Deep.ASH_CHEST.get().create(level);
      again.readAdditionalSaveData(saved);
      SimpleContainer kept = again.own(player);
      boolean same = kept != null;
      for (int i = 0; same && i < mine.getContainerSize(); i++) {
         same = ItemStack.matches(mine.getItem(i), kept.getItem(i));
      }
      check.accept(what + "'s chest is the same after a save", same);
      chest.discard();
      Sys.data(player).extra.remove("ash.won." + plan.row.name());
   }

   private static void rolls(ServerLevel level, FakePlayer player, AshPlan plan, String what, BiConsumer<String, Boolean> check) {
      for (boolean first : new boolean[] {true, false}) {
         AshSpoils.Line line = AshSpoils.line(plan, first);
         int scrolls = 0, wrong = 0, runs = 1000;
         for (int i = 0; i < runs; i++) {
            int boxes = 0, runes = 0, vials = 0, scroll = 0, dear = 0;
            List<ItemStack> loot = AshSpoils.roll(plan, first, level.random, player);
            for (ItemStack stack : loot) {
               boxes += stack.is(ModItems.REWARD_BOX.get()) ? stack.getCount() : 0;
               runes += stack.is(ModItems.SKILL_RUNE.get()) ? stack.getCount() : 0;
               vials += stack.is(ModItems.MANA_VIAL_SUPREME.get()) ? stack.getCount() : 0;
               scroll += stack.is(ModItems.SKILL_SCROLL.get()) ? 1 : 0;
               dear += GateSpoils.DEAR.contains(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()) ? 1 : 0;
            }
            scrolls += scroll;
            wrong += boxes != line.boxes() || runes != line.runes() || vials < line.vials() || scroll > 1 || dear > line.dear() || loot.size() > 27 || loot.stream().anyMatch(ItemStack::isEmpty) ? 1 : 0;
         }
         check.accept(what + "'s spoils keep their limits in " + runs + " rolls (" + wrong + " wrong, " + scrolls + " scrolls)", wrong == 0 && Math.abs(scrolls / (float)runs - line.scroll()) < 0.06F);
      }
   }
}
