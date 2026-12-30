package com.sololeveling;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Affixes: some creatures are more than their level. An affix changes how the fight goes rather than how long it
 * takes, and its name shows on the target frame so the hunter can read the fight before it starts.
 */
public final class Affixes {
   public enum Affix {
      /** Moves a quarter faster. */
      SWIFT(0xFF7FE8FF),
      /** Takes a quarter less from every hit. */
      ARMORED(0xFFB8C4D0),
      /** Heals by 30% of the damage it deals to a hunter. */
      VAMPIRIC(0xFFE0507A),
      /** Regains 1.5% of its health every second. */
      REGENERATING(0xFF7AE08A),
      /** Bursts a moment after it dies. The blast spares blocks. */
      VOLATILE(0xFFFF9A3C),
      /** Its hits slow the hunter for three seconds. */
      CHILLING(0xFF9CC8FF);

      public final int color;

      Affix(int color) {
         this.color = color;
      }

      public int bit() {
         return 1 << this.ordinal();
      }

      public String key() {
         return "affix.solo_leveling." + this.name().toLowerCase(Locale.ROOT);
      }
   }

   /** Set once a creature has had its roll, with or without an affix. */
   static final int ROLLED = 1 << 30;
   public static final float SWIFT_SPEED = 0.25F;
   public static final float ARMORED_FACTOR = 0.75F;
   public static final float VAMPIRIC_SHARE = 0.3F;
   public static final float REGEN_SHARE = 0.015F;
   public static final int VOLATILE_FUSE = 30;
   public static final float VOLATILE_POWER = 2.5F;
   /** Each affix on a creature adds this share of the reward basis to its kill. */
   public static final float KILL_SHARE = 0.04F;
   private static final ResourceLocation SWIFT_ID = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "affix/swift");

   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MASK = SoloLeveling.ATTACHMENTS.register("affixes",
      () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).sync(ByteBufCodecs.VAR_INT).build());

   /** Off under the self-tests, so no test meets an affix it did not ask for. */
   private static final boolean RANDOM_ROLLS = !Boolean.getBoolean("sololeveling.selftest") && !Boolean.getBoolean("sololeveling.clienttest");
   private static final Set<Mob> REGENERATING = new HashSet<>();

   private record Blast(ServerLevel level, Vec3 at, long when) {
   }

   private static final List<Blast> BLASTS = new ArrayList<>();

   /** LordGround.GROUND in Hollow Crown. */
   static final String LORD = AshLord.GROUND;

   private Affixes() {
   }

   static void init() {
      // loads the class so the attachment registers
   }

   public static int mask(Entity entity) {
      return entity.getData(MASK) & ~ROLLED;
   }

   public static boolean has(Entity entity, Affix affix) {
      return (entity.getData(MASK) & affix.bit()) != 0;
   }

   public static List<Affix> of(Entity entity) {
      List<Affix> list = new ArrayList<>();
      for (Affix affix : Affix.values()) {
         if (has(entity, affix)) {
            list.add(affix);
         }
      }
      return list;
   }

   /** How many affixes a creature of this kind rolls; {@code roll} is a random number from 0 to 1. */
   public static int count(Events.Category category, float roll) {
      return switch (category) {
         case MONSTER -> roll < 0.08F ? 1 : 0;
         case ELITE -> roll < 0.12F ? 2 : roll < 0.45F ? 1 : 0;
         case BOSS -> roll < 0.5F ? 1 : 0;
         default -> 0;
      };
   }

   /** That many different affixes, picked at random, as a mask. */
   public static int pick(int count, net.minecraft.util.RandomSource random) {
      int mask = 0;
      Affix[] all = Affix.values();
      for (int i = 0; i < Math.min(count, all.length); i++) {
         int bit;
         do {
            bit = all[random.nextInt(all.length)].bit();
         } while ((mask & bit) != 0);
         mask |= bit;
      }
      return mask;
   }

   /**
    * Bosses by the tag, the Citadel's, every boss the families list names (Ignis is in no tag), and whatever stands as the Lord of a
    * place (Hollow Crown's LordGround marks it before it appears): that may be an ordinary knight, with 12,000 health.
    */
   private static boolean noHealer(Mob mob) {
      return Events.category(mob) == Events.Category.BOSS || Families.boss(mob.getType()) || mob.getPersistentData().contains(LORD);
   }

   /**
    * A boss never regenerates: a share of 21,000 health a second outdid the hunter's blows (test T9, 2026-12-24: 315 a second
    * on Ignis, no health lost in four minutes). It gets the first affix it has not got instead.
    */
   static int fitting(int mask, boolean boss) {
      if (!boss || (mask & Affix.REGENERATING.bit()) == 0) {
         return mask;
      }
      int rest = mask & ~Affix.REGENERATING.bit();
      for (Affix affix : Affix.values()) {
         if (affix != Affix.REGENERATING && (rest & affix.bit()) == 0) {
            return rest | affix.bit();
         }
      }
      return rest;
   }

   /** Gives the creature these affixes, all but the ones that do not fit its kind. */
   public static void apply(Mob mob, int mask) {
      mask = fitting(mask, noHealer(mob));
      mob.setData(MASK, mask | ROLLED);
      AttributeInstance speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed != null) {
         if ((mask & Affix.SWIFT.bit()) != 0) {
            speed.addOrReplacePermanentModifier(new AttributeModifier(SWIFT_ID, SWIFT_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         } else {
            speed.removeModifier(SWIFT_ID);
         }
      }
      if ((mask & Affix.REGENERATING.bit()) != 0) {
         REGENERATING.add(mob);
      } else {
         REGENERATING.remove(mob);
      }
   }

   /** After Mobs has given a new creature its level: its roll for affixes. A creature loaded back in keeps what it had. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!(event.getLevel() instanceof ServerLevel) || !(event.getEntity() instanceof Mob mob) || event.isCanceled()) {
         return;
      }
      int stored = mob.getData(MASK);
      if ((stored & ROLLED) != 0) {
         if ((stored & Affix.REGENERATING.bit()) != 0) {
            if (noHealer(mob)) {
               apply(mob, stored & ~ROLLED); // one that rolled it before bosses stopped
            } else {
               REGENERATING.add(mob);
            }
         }
      } else if (RANDOM_ROLLS && Mobs.level(mob) > 0 && (CalmRings.at(mob) != CalmRings.Calm.HOME || Events.category(mob) == Events.Category.BOSS)) {
         apply(mob, pick(count(Events.category(mob), mob.getRandom().nextFloat()), mob.getRandom()));
      }
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onIncoming(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof Mob mob && has(mob, Affix.ARMORED)) {
         event.setAmount(event.getAmount() * ARMORED_FACTOR);
      }
   }

   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || event.getNewDamage() <= 0.0F || !(event.getSource().getEntity() instanceof Mob mob)) {
         return;
      }
      if (has(mob, Affix.VAMPIRIC) && mob.isAlive()) {
         mob.heal(event.getNewDamage() * VAMPIRIC_SHARE);
      }
      if (has(mob, Affix.CHILLING)) {
         player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), mob);
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level) || mask(mob) == 0) {
         return;
      }
      REGENERATING.remove(mob);
      if (has(mob, Affix.VOLATILE)) {
         BLASTS.add(new Blast(level, mob.position().add(0.0, mob.getBbHeight() / 2.0, 0.0), level.getGameTime() + VOLATILE_FUSE));
         level.playSound(null, mob.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.0F, 1.2F);
      }
      Entity killer = event.getSource().getEntity();
      ServerPlayer hunter = killer instanceof ServerPlayer p ? p : null;
      if (hunter != null) {
         Sys.addXp(hunter, killBonus(Sys.data(hunter).level, Integer.bitCount(mask(mob))));
         hunter.syncData(SoloLeveling.DATA);
      }
   }

   public static long killBonus(int hunterLevel, int affixes) {
      return Math.round(Sys.rewardBasis(hunterLevel) * (double)KILL_SHARE * affixes);
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (event.getServer().getTickCount() % 20 == 0) {
         for (Iterator<Mob> it = REGENERATING.iterator(); it.hasNext();) {
            Mob mob = it.next();
            if (mob.isRemoved() || !mob.isAlive()) {
               it.remove();
            } else if (noHealer(mob)) {
               // the Citadel marks its bosses after they have appeared
               it.remove();
               apply(mob, mob.getData(MASK) & ~ROLLED);
            } else if (mob.getHealth() < mob.getMaxHealth()) {
               mob.heal(mob.getMaxHealth() * REGEN_SHARE);
            }
         }
      }
      // a copy: a blast that kills another volatile creature adds the next one while this runs
      for (Blast blast : List.copyOf(BLASTS)) {
         long left = blast.when() - blast.level().getGameTime();
         if (left <= 0L) {
            BLASTS.remove(blast);
            blast.level().explode(null, blast.at().x, blast.at().y, blast.at().z, VOLATILE_POWER, Level.ExplosionInteraction.NONE);
         } else if (left % 5L == 0L) {
            ((net.minecraft.server.level.ServerLevel) blast.level()).sendParticles(ParticleTypes.FLAME, blast.at().x, blast.at().y, blast.at().z, 10, 0.3, 0.3, 0.3, 0.03);
         }
      }
   }
}
