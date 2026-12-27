package com.sololeveling;

import com.sololeveling.Skills.Skill;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.slf4j.Logger;

/**
 * TRIAL ONLY (tools/class-pack.sh puts it in a jar of its own). The close fighters in the whole pack: a hunter saved by an older
 * version keeps their level, job, skills and slots; then the boss of floor 10, first the nine later skills one at a time, then
 * all of them without cooldowns and swings on top, which must stay inside the limit a second.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class ClassPack {
   public static final boolean ON = Boolean.getBoolean("sololeveling.classpack");
   public static final String P = "[class pack] ";
   private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final Skill[] NINE = {Skill.GATEBREAKER, Skill.SANCTUM, Skill.OATHWALL, Skill.WARPATH, Skill.RED_HARVEST, Skill.UNBOWED, Skill.SLIPSTREAM, Skill.RAZOR_WALTZ, Skill.LAST_DANCE};
   /** Ticks a skill has to itself: long enough for the longest (the Oathwall bursts at its end). */
   private static final int ALONE = 100;
   private static int failures, passed, ticks, rushed, deaths, swings;
   private static CompoundTag saved;
   private static DeepBoss boss;
   private static float last, lost, all, most;
   private static final float[] SECOND = new float[20 * 240];
   private static final Map<String, Float> TOOK = new TreeMap<>();

   private ClassPack() {
   }

   public static void log(String s, Object... a) {
      LOG.info(P + String.format(Locale.ROOT, s, a));
   }

   public static void check(boolean ok, String s, Object... a) {
      if (ok) {
         passed++;
      } else {
         failures++;
      }
      log((ok ? "ok   " : "FAIL ") + s, a);
   }

   public static void result() {
      log("RESULT %s: %d passed, %d went wrong", failures == 0 ? "PASSED" : "NOT PASSED", passed, failures);
   }

   /** What the old world holds of the hunter, before this version has touched it. */
   public static void remember(java.nio.file.Path world) throws java.io.IOException {
      saved = NbtIo.readCompressed(world.resolve("level.dat"), NbtAccounter.unlimitedHeap()).getCompound("Data").getCompound("Player").getCompound("neoforge:attachments")
         .getCompound(SoloLeveling.MODID + ":player");
   }

   public static void old(ServerPlayer host) {
      PlayerData data = Sys.data(host);
      CompoundTag was = saved.getCompound("extra");
      check(data.level == saved.getInt("level") && data.level > 1, "the level is as it was (%d)", data.level);
      check(was.getInt("job") == data.num("job") && Jobs.of(data) != Jobs.Job.NONE, "the job is as it was (%s)", Jobs.of(data));
      StringBuilder slots = new StringBuilder();
      boolean same = true;
      for (int i = 0; i < Skills.SLOTS; i++) {
         same &= was.getInt("slot." + i) == data.num("slot." + i) && was.getInt("slot." + i) > 0 && Skills.slot(data, i).ordinal() + 1 == was.getInt("slot." + i);
         slots.append(Skills.slot(data, i)).append(' ');
      }
      check(same, "every slot is as it was: %s", slots);
      boolean levels = true;
      StringBuilder known = new StringBuilder();
      for (Skill skill : Skill.values()) {
         levels &= was.getInt("skill." + skill.id() + ".lvl") == data.num("skill." + skill.id() + ".lvl");
         if (Skills.unlocked(data, skill)) {
            known.append(skill).append(' ');
         }
      }
      check(levels, "every skill has the level it had; known: %s", known);
      for (Skill skill : NINE) {
         if (skill.job == Jobs.of(data)) {
            check(Skills.unlocked(data, skill), "%s is theirs at level %d", skill, data.level);
         }
      }
   }

   private static void become(ServerPlayer host, Jobs.Job job) {
      if (Jobs.of(Sys.data(host)) != job) {
         Jobs.grant(host, job);
         host.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(job == Jobs.Job.BERSERKER ? Items.NETHERITE_AXE : Items.NETHERITE_SWORD));
         host.setItemInHand(InteractionHand.OFF_HAND, job == Jobs.Job.GUARDIAN ? new ItemStack(Items.SHIELD) : ItemStack.EMPTY);
         Sys.applyAttributes(host);
      }
      ClassKit.set(host, 100.0F);
      MageStage.mana(host, 1.0F);
   }

   public static void go(ServerPlayer host) {
      host.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
      ClassStage.hunter(host, Jobs.Job.GUARDIAN, 100.0F);
      host.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
      if (!Spire.state(host.server.overworld()).complete()) {
         Spire.test(host.server.overworld());
      }
      Floors.setCleared(host.server, 9);
      check(Floors.start(host, 10), "onto floor 10");
   }

   public static void begin(ServerPlayer host) {
      boss = Floors.mobs(host).stream().filter(DeepBoss.class::isInstance).map(DeepBoss.class::cast).findFirst().orElse(null);
      check(boss != null, "the boss of floor 10 stands");
      if (boss != null) {
         last = boss.getHealth();
         check(boss.getMaxHealth() > 140000.0F, "it has its doubled health: %.0f", boss.getMaxHealth());
      }
   }

   public static Vec3 aim() {
      return boss == null ? Vec3.ZERO : boss.getBoundingBox().getCenter();
   }

   /** Nobody falls here (a fall would end the floor): what would have killed the hunter is counted. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void spare(LivingDamageEvent.Pre event) {
      if (ON && boss != null && event.getEntity() instanceof ServerPlayer player) {
         float most = Math.max(0.0F, player.getHealth() - 1.0F) + player.getAbsorptionAmount();
         if (event.getNewDamage() > most) {
            event.setNewDamage(most);
            deaths++;
         }
      }
   }

   /** One tick of the fight; true when it is over. */
   public static boolean fight(ServerPlayer host) {
      if (boss == null) {
         return true;
      }
      host.setHealth(host.getMaxHealth());
      float down = Math.max(0.0F, last - Math.max(0.0F, boss.getHealth()));
      last = Math.max(0.0F, boss.getHealth());
      int fought = ticks - 60;
      boolean won = Floors.cleared(host.server) >= 10;
      if (!won && Floors.floor(host) != 10) {
         check(false, "the hunter is off the floor after %.0f s", ticks / 20.0F);
         boss = null;
         return true;
      }
      if (won || ticks >= SECOND.length - 1) {
         end(won);
         return true;
      }
      SECOND[ticks] = down;
      ticks++;
      if (ticks % 5 == 0 && boss.deathTime == 0) {
         Vec3 at = new Vec3(boss.getX(), boss.getY() + 0.1, boss.getZ() + boss.getBbWidth() / 2.0 + 1.6);
         if (host.position().distanceTo(at) > 1.5) {
            host.teleportTo(host.serverLevel(), at.x, at.y, at.z, 180.0F, 0.0F);
         }
         host.setYRot(180.0F);
         host.setYHeadRot(180.0F);
      }
      if (fought < 0 || boss.deathTime > 0) {
         return false;
      }
      int turn = fought / ALONE;
      if (turn < NINE.length) {
         if (fought % ALONE == 0) {
            lost = 0.0F;
            become(host, NINE[turn].job);
         }
         if (fought % ALONE == 5) {
            MageStage.skill(host, NINE[turn]);
         }
         lost += down;
         if (fought % ALONE == ALONE - 1) {
            TOOK.put(NINE[turn].name(), lost);
            log("%s alone: %.0f from the boss", NINE[turn], lost);
         }
         return false;
      }
      // then everything at once: a job every ten seconds, a skill every six ticks as if none had to be waited for, and swings
      rushed++;
      all += down;
      Jobs.Job job = new Jobs.Job[]{Jobs.Job.GUARDIAN, Jobs.Job.BERSERKER, Jobs.Job.BLADE_DANCER}[rushed / 200 % 3];
      become(host, job);
      if (rushed % 6 == 0) {
         Skill[] own = java.util.Arrays.stream(NINE).filter(s -> s.job == job).toArray(Skill[]::new);
         MageStage.skill(host, own[rushed / 6 % own.length]);
      }
      if (rushed % 8 == 0) {
         boss.invulnerableTime = 0;
         host.attack(boss);
         swings++;
      }
      return false;
   }

   private static void end(boolean won) {
      for (int from = 0; from + 200 <= ticks; from++) {
         float sum = 0.0F;
         for (int i = 0; i < 200; i++) {
            sum += SECOND[from + i];
         }
         most = Math.max(most, sum);
      }
      float seconds = rushed / 20.0F;
      check(won, "the boss of floor 10 falls to the close fighters after %.0f s", ticks / 20.0F);
      int hit = 0;
      for (float took : TOOK.values()) {
         hit += took > 0.0F ? 1 : 0;
      }
      check(hit >= 6, "%d of the nine skills took health from the boss by themselves: %s", hit, TOOK);
      // two seconds' worth may be owed, and the blow that owes it lands whole
      check(all > 0.0F && all <= 3500.0F * seconds + 14000.0F, "everything at once took %.0f in %.1f s, %.0f a second (%d swings)", all, seconds, all / Math.max(0.05F, seconds), swings);
      check(most <= 3500.0F * 10.0F + 14000.0F, "the most in any ten seconds: %.0f", most);
      log("blows that would have killed the hunter: %d", deaths);
      boss = null;
   }

   public static void leave(ServerPlayer host) {
      if (Floors.floor(host) != 0) {
         Floors.eject(host, "hall");
      }
   }
}
