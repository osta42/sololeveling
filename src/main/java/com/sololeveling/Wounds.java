package com.sololeveling;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What a blow leaves behind (docs/MOB-OVERHAUL.md, section 3). Up to three of a kind at once; each is worth about three fifths of a small blow over its time. */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class Wounds {
   public enum Kind {
      BLEED(80, 1.0F, 0xC01020), ROT(100, 1.0F, 0x7A8A30), VENOM(120, 1.0F, 0x40B030), BURN(60, 1.2F, 0xFF7020), FROST(80, 0.25F, 0x90D8FF), UNMOORED(60, 0.0F, 0xB070FF), DENT(100, 0.0F, 0xB0B8C0);

      public final int ticks, colour;
      final float worth;

      Kind(int ticks, float worth, int colour) {
         this.ticks = ticks;
         this.worth = worth;
         this.colour = colour;
      }

      public String key() {
         return "wound.solo_leveling." + this.name().toLowerCase(java.util.Locale.ROOT);
      }
   }

   private static final class Wound {
      int stacks, left;
      float each;
      Mob by;
   }

   private static final ResourceLocation ROOT = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "wound_root");
   private static final Map<UUID, EnumMap<Kind, Wound>> ALL = new HashMap<>();
   private static final Map<UUID, Integer> ROOTED = new HashMap<>();

   private Wounds() {
   }

   /** Gives a hunter this many more of a wound, three at most, and begins its time anew. */
   public static void add(ServerPlayer player, Kind kind, Mob by, int stacks) {
      if (!MobRules.wounds() || !Fight.fair(player)) {
         return;
      }
      EnumMap<Kind, Wound> mine = ALL.computeIfAbsent(player.getUUID(), id -> new EnumMap<>(Kind.class));
      Wound wound = mine.get(kind);
      if (wound == null) {
         wound = new Wound();
         mine.put(kind, wound);
         player.displayClientMessage(Component.translatable(kind.key()).withColor(kind.colour), true);
      }
      wound.stacks = Math.min(3, wound.stacks + stacks);
      wound.left = kind.ticks;
      wound.by = by;
      // a small one's blow before armour, or what this creature has if that is less
      double small = Fight.ours(by) ? CitadelSpoils.FloorRank.SMALL.attack : Math.min(CitadelSpoils.FloorRank.SMALL.attack, by.getAttribute(Attributes.ATTACK_DAMAGE) == null ? 6.0 : by.getAttributeValue(Attributes.ATTACK_DAMAGE));
      wound.each = (float)(small * 0.6 * kind.worth * 20.0 / kind.ticks);
      if (kind == Kind.FROST && wound.stacks == 3) {
         mine.remove(kind);
         root(player, 20);
      }
   }

   /** Holds a hunter's feet where they are for this many ticks. */
   public static void root(ServerPlayer player, int ticks) {
      var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed != null) {
         speed.addOrUpdateTransientModifier(new AttributeModifier(ROOT, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         ROOTED.put(player.getUUID(), ticks);
      }
   }

   public static int stacks(ServerPlayer player, Kind kind) {
      EnumMap<Kind, Wound> mine = ALL.get(player.getUUID());
      Wound wound = mine == null ? null : mine.get(kind);
      return wound == null ? 0 : wound.stacks;
   }

   /** Ticks a wound still has, 0 without it. */
   public static int left(ServerPlayer player, Kind kind) {
      EnumMap<Kind, Wound> mine = ALL.get(player.getUUID());
      Wound wound = mine == null ? null : mine.get(kind);
      return wound == null ? 0 : wound.left;
   }

   /** Lets go of held feet at the next tick. */
   static void free(ServerPlayer player) {
      ROOTED.computeIfPresent(player.getUUID(), (id, left) -> 1);
   }

   public static void heal(ServerPlayer player) {
      ALL.remove(player.getUUID());
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      Integer root = ROOTED.get(player.getUUID());
      if (root != null) {
         if (root <= 1 || !player.isAlive()) {
            ROOTED.remove(player.getUUID());
            var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
               speed.removeModifier(ROOT);
            }
         } else {
            ROOTED.put(player.getUUID(), root - 1);
         }
      }
      EnumMap<Kind, Wound> mine = ALL.get(player.getUUID());
      if (mine == null) {
         return;
      }
      if (!Fight.fair(player)) {
         ALL.remove(player.getUUID());
         return;
      }
      for (Kind kind : Kind.values()) {
         Wound wound = mine.get(kind);
         if (wound == null) {
            continue;
         }
         int step = kind == Kind.BLEED && player.isSprinting() ? 10 : 20;
         if (kind == Kind.BURN && player.isInWaterOrRain() || --wound.left <= 0) {
            mine.remove(kind);
            continue;
         }
         if (wound.left % step == 0) {
            ((ServerLevel)player.level()).sendParticles(new DustParticleOptions(Vec3.fromRGB24(kind.colour).toVector3f(), 1.1F), player.getX(), player.getY() + 1.0, player.getZ(), 5 + 3 * wound.stacks, 0.3, 0.5, 0.3, 0.0);
            if (wound.each > 0.0F && wound.by != null) {
               // it neither pushes nor shields from the next blow
               int before = player.invulnerableTime;
               player.invulnerableTime = 0;
               ticking = true;
               try {
                  Fight.hurt(player, Fight.area(wound.by), wound.each * wound.stacks);
               } finally {
                  ticking = false;
                  player.invulnerableTime = Math.min(before, 10);
               }
               if (!player.isAlive()) {
                  return;
               }
            }
         }
      }
      if (mine.isEmpty()) {
         ALL.remove(player.getUUID());
      }
   }

   /** Set while a wound hurts: that is no blow. */
   static boolean ticking;

   @SubscribeEvent
   public static void onHeal(LivingHealEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && stacks(player, Kind.ROT) > 0) {
         event.setAmount(event.getAmount() * 0.5F);
      }
   }

   /** What a creature of another mod leaves with its bite or blade, by its family. */
   public static Kind of(Mob mob) {
      Families.Family family = Families.of(mob);
      if (family == null) {
         return Kind.BLEED;
      }
      return switch (family) {
         case UNDEAD -> Kind.ROT;
         case BEASTS -> venomous(mob) ? Kind.VENOM : Kind.BLEED;
         case CONSTRUCTS -> Kind.DENT;
         case DRAKES, FLAME -> Kind.BURN;
         case FROST -> Kind.FROST;
         case FOREST -> Kind.VENOM;
         case VOID -> Kind.UNMOORED;
      };
   }

   private static boolean venomous(Mob mob) {
      String name = mob.getType().builtInRegistryHolder().key().location().getPath();
      for (String word : new String[] {"spider", "recluse", "arachne", "naga", "komodo", "centipede", "bee", "scorp", "frog", "toad", "snake"}) {
         if (name.contains(word)) {
            return true;
         }
      }
      return false;
   }

   @SubscribeEvent
   public static void onStruck(LivingDamageEvent.Post event) {
      if (!ticking && event.getEntity() instanceof ServerPlayer player && event.getNewDamage() > 0.0F && event.getSource().getEntity() instanceof Mob mob && event.getSource().getDirectEntity() == mob
         && !(mob instanceof DeepBoss) && !Mobs.spared(mob) && !Guards.is(mob) && Mobs.level(mob) >= Fight.FROM && mob.getRandom().nextFloat() < 0.3F) {
         add(player, of(mob), mob, 1);
      }
   }

   @SubscribeEvent
   public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
      ALL.remove(event.getEntity().getUUID());
      ROOTED.remove(event.getEntity().getUUID());
   }
}
