package com.huntercampaign;

import com.mojang.authlib.GameProfile;
import com.sololeveling.Combat;
import com.sololeveling.Jobs;
import com.sololeveling.Mastery;
import com.sololeveling.Skills;

import com.sololeveling.Stat;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * For the test of the fights only: a hunter who plays like a person. Sees a blow coming late or not at all, answers it with a step,
 * a dodge, a parry or a jump, badly timed as often as their hands are bad, strikes as fast as the weapon allows when it looks open,
 * eats bread when it hurts, and gets better with every blow they have seen before. Moves by the game's own rules, not by being set down.
 * An estimate of a person, not one: docs/campaign/FIGHTS.md says what it leaves out.
 */
public final class FightsHand extends FakePlayer {
   /**
    * react, spread: ticks until a sign is acted on. sees: how many signs are noticed at all. timing: how far off a timed answer is.
    * parry, key: how often a blow is parried, or dodged with the key; else it is a step. hits: blows that land. rash: how often they strike
    * where they should not. slack: ticks lost between two blows. eats: below this share of health. aware: ticks between two looks about.
    */
   public record Skill(String name, double react, double spread, double sees, double timing, double parry, double key, double hits, double rash, int slack, float eats) {
   }

   public static final List<Skill> SKILLS = List.of(
      new Skill("clumsy", 10.0, 3.0, 0.55, 4.0, 0.12, 0.30, 0.70, 0.80, 8, 0.30F),
      new Skill("ordinary", 8.0, 2.0, 0.78, 2.6, 0.25, 0.45, 0.85, 0.45, 4, 0.45F),
      new Skill("good", 6.5, 1.3, 0.93, 1.5, 0.50, 0.45, 0.94, 0.20, 2, 0.50F));

   /** BLOW: reaches so far from there. LINE: comes along a line from there. RING: runs out from there, to be jumped. ZONE: a place to leave. LOOK: something behind one. */
   public enum Kind { BLOW, LINE, RING, ZONE, LOOK }

   /** What can be seen or heard coming. in: ticks until it lands. wide: how far it reaches, or how wide the line or place is. */
   public record Sign(String name, Object key, Kind kind, int in, Vec3 at, double wide, boolean parry) {
   }

   /** What a fight shows its hunter in this tick. */
   public static final class Sight {
      public final List<Sign> signs = new ArrayList<>();
      public LivingEntity foe;
      /** It stands open; it may be struck at all; striking it now is a mistake with this name. */
      public boolean open, poke = true;
      public String bait;
      public Object baitKey;
      /** How near to stand while it is not open and not to be struck. */
      public double keep = 3.6;
      /** Somewhere else to be first; where to look instead of at the foe. */
      public Vec3 go, look;
      /** Ground that burns, and what to remember it by. */
      public Predicate<Vec3> bad;
      public Object badKey;
      /** Stay this near to there. */
      public Vec3 middle;
      public double within;
   }

   private static final class Plan {
      int from, began = -1;
      double late;
      char how; // s step, k key, p parry, j jump, l look, - nothing
      double side;
      Sign sign;
   }

   public final Skill skill;
   private final Random chance;
   private final Map<Object, Plan> plans = new HashMap<>();
   private final Map<String, Integer> known = new HashMap<>(), baited = new HashMap<>();
   private final Map<Object, Boolean> baits = new HashMap<>();
   private final Set<Object> burning = new HashSet<>();
   private Vec3 speed = Vec3.ZERO;
   private int now, eating, nextBlow, strafe = 1, fled;
   private float had;
   // what is counted
   public int falls, spared, bread = 8, eaten, struck, landed;
   public double lost;
   public final Map<String, Double> by = new TreeMap<>();
   public final List<String> felled = new ArrayList<>();
   public final Map<String, int[]> answers = new TreeMap<>();
   public boolean justFell;
   private String last = "?";

   public FightsHand(ServerLevel level, String name, Skill skill, long seed) {
      super(level, new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
      this.skill = skill;
      this.chance = new Random(seed);
   }

   /**
    * In the fights of chapters 6 to 8 the signs of some forty creatures of other mods are not read one by one: whether a blow is
    * answered is drawn from the same numbers, and each answer costs breath and a moment without a blow of one's own.
    */
   public boolean draws;
   private Jobs.Job job = Jobs.Job.NONE;
   private int nextSkill;
   private double breath = 100.0;
   public int casts;

   private static final class Answer {
      int until;
      boolean good;
   }

   private final Map<Integer, Answer> drawn = new HashMap<>();
   private final List<String> blows = new ArrayList<>();
   private int tryAt;


   private static ItemStack[] set(String of) {
      var items = net.minecraft.core.registries.BuiltInRegistries.ITEM;
      List<ItemStack> all = new ArrayList<>();
      for (String what : List.of("sword", "helmet", "chestplate", "leggings", "boots")) {
         all.add(new ItemStack(items.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace((what.equals("sword") && of.equals("leather") ? "iron" : of.equals("iron") && what.equals("sword") ? "iron" : of) + "_" + what))));
      }
      return all.toArray(new ItemStack[0]);
   }

   /**
    * What a hunter who has followed the story is likely to own by this level, where the story itself gives nothing: armour of the land
    * they came through, the class of the trial in the lofts (level 40; each run another of the three that fight hand to hand), its skills
    * as often used as the way was long. "plain": the weapon of the level, and from 85 on diamond armour; no class.
    */
   public void outfit(String kit, int level, int sharp, int run) {
      boolean full = kit.equals("full");
      if (!full && level < 80) {
         return;
      }
      ItemStack[] set = null;
      if (full && level >= 80) { // the metal of that rank from the chests on the way, as Solo Leveling's own balance has it
         try {
            Class<?> rank = Class.forName("com.sololeveling.Rank");
            var ordinary = Class.forName("com.sololeveling.GearBalance").getDeclaredMethod("ordinary", ServerLevel.class, rank);
            ordinary.setAccessible(true);
            set = (ItemStack[])ordinary.invoke(null, this.serverLevel(), rank.getField(level < 100 ? "A" : "S").get(null));
         } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
         }
      }
      boolean made = set != null;
      if (set == null) {
         set = set(level >= 43 ? "diamond" : level >= 10 ? "iron" : "leather");
         var enchants = this.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
         set[0].enchant(enchants.getHolderOrThrow(Enchantments.SHARPNESS), Math.max(1, level >= 60 ? 4 : sharp));
         for (int i = 1; i < set.length && level >= 22; i++) {
            set[i].enchant(enchants.getHolderOrThrow(Enchantments.PROTECTION), level >= 60 ? 3 : 2);
         }
      }
      var slots = new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
         net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
      for (int i = 0; i < slots.length; i++) {
         var slot = slots[i];
         this.getItemBySlot(slot).forEachModifier(slot, (attribute, modifier) -> {
            if (this.getAttribute(attribute) != null) {
               this.getAttribute(attribute).removeModifier(modifier.id());
            }
         });
         this.setItemSlot(slot, set[i]);
         set[i].forEachModifier(slot, (attribute, modifier) -> {
            if (this.getAttribute(attribute) != null) {
               this.getAttribute(attribute).addOrUpdateTransientModifier(modifier);
            }
         });
      }
      var data = Sys.data(this);
      if (full) {
         int mastery = Math.min(Mastery.MAX_LEVEL, level / 10);
         data.num("mastery.sword", 100 * mastery * mastery);
      }
      if (full && level >= Jobs.JOB_LEVEL) {
         this.job = new Jobs.Job[] {Jobs.Job.BERSERKER, Jobs.Job.BLADE_DANCER, Jobs.Job.GUARDIAN}[run % 3];
         Jobs.grant(this, this.job);
      }
      if (full) {
         for (Skills.Skill one : Skills.Skill.values()) {
            data.num("skill." + one.id() + ".lvl", Math.min(5, level / 25));
         }
      }
      Sys.applyAttributes(this);
      data.mana = Sys.maxMana(data);
      this.setHealth(this.getMaxHealth());
      this.had = this.getHealth();
      this.casts = full ? 0 : -1;
      if (run == 0) {
         Campaign.LOG.info("[field fights] the {} {} hunter of level {}: {} ({}), {} damage, {} blows a second, {} health, {} armour", kit, this.skill.name, level, this.getMainHandItem().getHoverName().getString(), made ? "made" : "bought",
            String.format("%.1f", this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)), String.format("%.2f", this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED)), (int)this.getMaxHealth(), this.getArmorValue());
      }
   }

   private static final Set<Skills.Skill> USED = java.util.EnumSet.of(Skills.Skill.REND, Skills.Skill.TEMPEST, Skills.Skill.SUNDER, Skills.Skill.SEVERANCE, Skills.Skill.SECOND_WIND, Skills.Skill.ZENITH);

   /** Casts one skill that is ready, if the hand thinks of it. The rarest first, as the bar of six is filled from the top. */
   private void skills(LivingEntity foe) {
      if (this.casts < 0 || this.now < this.nextSkill || Skills.slot(Sys.data(this), 0) == null && this.job == Jobs.Job.NONE && Sys.data(this).level < 15) {
         return;
      }
      this.nextSkill = this.now + 20 + this.chance.nextInt(20);
      if (this.chance.nextDouble() > this.skill.sees) {
         return;
      }
      Skills.Skill[] all = Skills.Skill.values();
      for (int i = all.length - 1; i >= 0; i--) {
         Skills.Skill one = all[i];
         boolean hurt = this.getHealth() < this.getMaxHealth() * 0.5F;
         if (!USED.contains(one) && (one.job != this.job || this.job == Jobs.Job.NONE) || !Skills.unlocked(Sys.data(this), one) || one == Skills.Skill.SECOND_WIND && !hurt || one.id().equals("unbowed") && !hurt
            || one == Skills.Skill.BLOOD_OATH && hurt) {
            continue;
         }
         this.face(foe.getBoundingBox().getCenter(), 180.0F);
         if (Skills.cast(this, one)) {
            this.casts++;
            this.nextBlow = Math.max(this.nextBlow, this.now + 8);
            this.speed = this.getDeltaMovement();
            return;
         }
      }
   }

   /** Whether this blow finds them gone, or their blade in its way. */
   private boolean answered(net.minecraft.world.entity.Mob by, DamageSource source) {
      Answer one = this.drawn.computeIfAbsent(by.getId(), k -> new Answer());
      if (this.now <= one.until) {
         return one.good;
      }
      one.until = this.now + 12;
      String name = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(by.getType()).getPath();
      int seen = this.known.merge(name, 1, Integer::sum) - 1;
      double good = this.skill.sees * (this.skill.name.equals("clumsy") ? 0.65 : this.skill.name.equals("ordinary") ? 0.8 : 0.9) * (seen < 4 ? 0.65 : seen < 10 ? 0.85 : 1.0);
      int[] count = this.answers.computeIfAbsent(name, k -> new int[2]);
      count[0]++;
      one.good = this.breath >= 15.0 && this.chance.nextDouble() < good;
      if (one.good) {
         count[1]++;
         this.breath -= 15.0;
         this.eating = 0;
         this.nextBlow = Math.max(this.nextBlow, this.now + 8);
         if (source.getDirectEntity() != null && this.chance.nextDouble() < this.skill.parry) {
            Combat.addPosture(by, Combat.maxPosture(by) * Combat.PARRY_POSTURE, this);
         }
      }
      return one.good;
   }

   /** Level, points and weapon as the story has given them by then. share: how many of the points are spent. */
   public void equip(int level, String weapon, int sharp, double share) {
      try {
         var spare = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
         spare.setAccessible(true);
         spare.setInt(this, 0);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
      Sys.setLevel(this, level);
      int spend = (int)(Sys.data(this).points * share), keep = Sys.data(this).points - spend;
      Stat[] turn = {Stat.STRENGTH, Stat.VITALITY, Stat.STRENGTH, Stat.AGILITY};
      for (int i = 0; i < 2000 && Sys.data(this).points > keep; i++) {
         if (Sys.allocate(this, turn[i % turn.length], 1) == 0) {
            break;
         }
      }
      Sys.applyAttributes(this);
      ItemStack held = new ItemStack(switch (weapon) {
         case "axe" -> Items.IRON_AXE;
         case "shield" -> Items.STONE_SWORD;
         default -> Items.IRON_SWORD;
      });
      if (sharp > 0) {
         held.enchant(this.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS), sharp);
      }
      this.setItemInHand(InteractionHand.MAIN_HAND, held);
      held.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, modifier) -> {
         var one = this.getAttribute(attribute);
         if (one != null) {
            one.addOrUpdateTransientModifier(modifier); // the game does this in a tick, which this one has not
         }
      });
      this.setHealth(this.getMaxHealth());
      this.had = this.getHealth();
   }

   /** To another world, as a real hunter goes: gone from the one, there in the other. */
   @Override
   public void setServerLevel(ServerLevel to) {
      ServerLevel from = this.level() instanceof ServerLevel now && now.players().contains(this) ? now : null;
      if (from == null || from == to) {
         super.setServerLevel(to);
         return;
      }
      from.removePlayerImmediately(this, net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION);
      this.unsetRemoved();
      super.setServerLevel(to);
      to.addDuringTeleport(this);
   }

   @Override
   public void teleportTo(double x, double y, double z) {

      this.setPos(x, y, z);
      this.speed = Vec3.ZERO;
   }

   @Override
   public void teleportTo(ServerLevel to, double x, double y, double z, float yaw, float pitch) {
      this.teleportTo(x, y, z);
      this.setYRot(yaw);
      this.setXRot(pitch);
   }

   @Override
   public void die(DamageSource source) {
      // what the story does with it: wakes them somewhere, or spares them, and then they are whole enough
      boolean below = com.sololeveling.Floors.floor(this) != 0;
      net.neoforged.neoforge.common.CommonHooks.onLivingDeath(this, source);
      if (!below && this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth() * 0.9F) {
         this.spared++; // let off, and the fight goes on: no lost try
         return;
      }
      if (this.draws) {
         Campaign.LOG.info("[field fights] FALL {} after {} s by {}, eased {} times, blows of this try (share of a life): {}", this.falls + 1, (this.now - this.tryAt) / 20, this.last, Ease.of(this), this.blows);
         this.tryAt = this.now;
         this.blows.clear();
      }
      this.felled.add(this.last);
      this.falls++;
      this.justFell = true;
      this.plans.clear();
      this.eating = 0;
      if (this.getHealth() <= 0.0F) {
         if (!this.draws) {
            Campaign.LOG.warn("[field fights] nothing catches a fall here");
         }
         this.setHealth(this.getMaxHealth());
      }
   }

   @Override
   public boolean isInvulnerableTo(DamageSource source) {
      return source.is(net.minecraft.world.damagesource.DamageTypes.FALL);
   }

   @Override
   public boolean hurt(DamageSource source, float much) {
      float before = this.getHealth();
      int falls = this.falls;
      this.last = this.nearest();
      if (this.draws && source.getEntity() instanceof net.minecraft.world.entity.Mob by) {
         this.last = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(by.getType()).getPath() + (source.getDirectEntity() == null ? "'s ground" : "");
         boolean wound = (boolean)peek(null, com.sololeveling.Wounds.class, "ticking");
         if (!wound && this.answered(by, source)) {
            return false;
         }
         if (wound) {
            this.last = "wounds";
         }
      }
      boolean took = super.hurt(source, much);
      float gone = falls != this.falls ? before : Math.max(0.0F, before - this.getHealth());
      if (gone > 0.0F) {
         this.lost += gone / this.getMaxHealth();
         if (this.draws) {
            this.blows.add((this.now - this.tryAt) / 20 + "s " + this.last + " " + Math.round(100.0F * gone / this.getMaxHealth()) + "% of " + Math.round(much));
         }

         this.by.merge(this.last, (double)gone / this.getMaxHealth(), Double::sum);
         this.eating = 0;
      }
      return took;
   }

   private String nearest() {
      return this.shown.stream().min(java.util.Comparator.comparingInt(s -> Math.abs(s.in))).map(Sign::name).orElse("?");
   }

   private List<Sign> shown = List.of();

   // ---------------------------------------------------------------- a tick

   /** Time goes by for the body: hunger, effects, the arm. Also while nothing is fought. */
   public void live() {
      this.now++;
      this.tickCount++;
      this.breath = Math.min(100.0, this.breath + 0.6);
      this.setOldPosAndRot();
      this.attackStrengthTicker++;
      this.invulnerableTime = Math.max(0, this.invulnerableTime - 1);
      this.updateSwingTime();
      this.tickEffects();
      this.getFoodData().tick(this);
      NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(this));
      if (this.now % 10 == 0) {
         this.serverLevel().getChunkSource().move(this);
      }
   }

   /** Set down there, out of any fight. */
   public void glide(Vec3 to, double pace) {
      Vec3 by = to.subtract(this.position());
      double far = by.length();
      if (far > 0.01) {
         Vec3 at = this.position().add(by.scale(Math.min(1.0, pace / far)));
         this.setPos(at.x, at.y, at.z);
      }
      this.speed = Vec3.ZERO;
      this.setDeltaMovement(Vec3.ZERO);
      this.setOnGround(true);
      this.fallDistance = 0.0F;
   }

   private double wide() {
      return this.chance.nextGaussian();
   }

   private Plan plan(Sign sign) {
      Plan plan = new Plan();
      plan.sign = sign;
      int seen = this.known.merge(sign.name, 1, Integer::sum) - 1;
      double sees = this.skill.sees * (seen == 0 ? 0.65 : seen == 1 ? 0.85 : 1.0);
      if (this.eating > 0) {
         sees *= 0.85;
      }
      Vec3 to = sign.at.subtract(this.position()).multiply(1.0, 0.0, 1.0);
      if (sign.kind != Kind.LOOK && sign.kind != Kind.ZONE && to.lengthSqr() > 1.0 && to.normalize().dot(Vec3.directionFromRotation(0.0F, this.getYRot())) < 0.2) {
         sees *= 0.6; // from behind
      }
      plan.from = this.now + Math.max(4, (int)Math.round(this.skill.react + this.wide() * this.skill.spread));
      plan.late = this.wide() * this.skill.timing * (seen == 0 ? 1.5 : seen == 1 ? 1.2 : 1.0);
      plan.side = this.chance.nextBoolean() ? 1.0 : -1.0;
      int[] count = this.answers.computeIfAbsent(sign.name, k -> new int[2]);
      count[0]++;
      if (this.chance.nextDouble() > sees) {
         plan.how = '-';
         return plan;
      }
      count[1]++;
      double roll = this.chance.nextDouble();
      plan.how = switch (sign.kind) {
         case LOOK -> 'l';
         case RING -> 'j';
         case ZONE -> roll < this.skill.key * 0.5 ? 'k' : 's';
         default -> sign.parry && roll < this.skill.parry ? 'p' : roll < this.skill.parry + this.skill.key ? 'k' : 's';
      };
      return plan;
   }

   /** How often this has come at them by now. */
   public int met(String sign) {
      return this.known.getOrDefault(sign, 0);
   }

   /** One tick of a fight. */
   public void play(Sight sight) {
      this.shown = List.copyOf(sight.signs);
      Vec3 dm = this.getDeltaMovement();
      if (dm.lengthSqr() > 1.0E-6) {
         this.speed = dm; // pushed, or thrown by one's own dodge
      }
      LivingEntity foe = sight.foe;
      Vec3 look = sight.look != null ? sight.look : foe != null ? foe.getBoundingBox().getCenter() : null;
      Vec3 want = Vec3.ZERO;
      boolean run = false, jump = false, flees = false;

      // what comes
      Set<Object> keys = new HashSet<>();
      for (Sign sign : sight.signs) {
         keys.add(sign.key);
         Plan plan = this.plans.computeIfAbsent(sign.key, k -> this.plan(sign));
         plan.sign = sign;
      }
      this.plans.keySet().removeIf(key -> !keys.contains(key));
      Plan first = null;
      for (Plan plan : this.plans.values()) {
         if (plan.how != '-' && this.now >= plan.from && (first == null || plan.sign.in < first.sign.in)) {
            first = plan;
         }
      }
      if (first != null) {
         Sign sign = first.sign;
         Vec3 from = this.position().subtract(sign.at).multiply(1.0, 0.0, 1.0);
         double far = from.length();
         from = far < 0.05 ? Vec3.directionFromRotation(0.0F, this.getYRot() + 180.0F) : from.scale(1.0 / far);
         Vec3 aside = new Vec3(-from.z, 0.0, from.x).scale(first.side);
         if (sight.middle != null && this.position().add(aside.scale(2.0)).subtract(sight.middle).horizontalDistance() > sight.within) {
            first.side = -first.side;
            aside = aside.scale(-1.0);
         }
         Vec3 away = sign.kind == Kind.BLOW ? from.scale(0.8).add(aside.scale(0.6)) : sign.kind == Kind.ZONE ? from : aside;
         switch (first.how) {
            case 'l' -> look = sign.at;
            case 'p' -> {
               if (first.began < 0 && sign.in <= 4.0 + first.late) {
                  first.began = this.now;
                  Combat.parry(this);
               }
            }
            case 'j' -> {
               if (first.began < 0 && sign.in <= 5.0 + first.late && this.onGround()) {
                  first.began = this.now;
                  jump = true;
               }
            }
            case 'k' -> {
               if (first.began < 0 && sign.in <= 4.0 + first.late) {
                  first.began = this.now;
                  this.face(look, 180.0F);
                  float yaw = (float)Math.toDegrees(Math.atan2(away.z, away.x)) - 90.0F;
                  if (!Combat.dodge(this, Math.round(Mth.wrapDegrees(yaw - this.getYRot())))) {
                     first.how = 's';
                  } else {
                     this.speed = this.getDeltaMovement();
                  }
               }
            }
            default -> {
               boolean clear = sign.kind == Kind.ZONE && far > sign.wide + 0.6 || sign.kind == Kind.BLOW && far > sign.wide + 0.7;
               if (!clear && (sign.kind == Kind.ZONE || sign.in <= 14.0 + first.late)) {
                  want = away;
                  run = true;
                  flees = true;
               }
            }
         }
      }
      // ground that burns
      if (!flees && sight.bad != null) {
         if (sight.bad.test(this.position())) {
            if (this.burning.add(sight.badKey)) {
               this.fled = this.now + (int)Math.round(this.skill.react + this.chance.nextDouble() * (1.0 - this.skill.sees) * 60.0);
            }
            if (this.now >= this.fled) {
               Vec3 best = null;
               for (int i = 0; i < 16 && best == null; i++) {
                  for (double far = 0.9; far < 3.0 && best == null; far += 0.7) {
                     Vec3 by = Vec3.directionFromRotation(0.0F, i * 22.5F).scale(far), to = this.position().add(by);
                     best = !sight.bad.test(to) && (sight.middle == null || to.subtract(sight.middle).horizontalDistance() < sight.within) ? by : null;
                  }
               }
               want = best == null ? Vec3.ZERO : best.normalize();
               flees = best != null;
            }
         }
      }

      // bread
      if (this.eating > 0) {
         if (--this.eating == 0) {
            FoodProperties food = new ItemStack(Items.BREAD).getFoodProperties(this);
            this.getFoodData().eat(food);
            this.bread--;
            this.eaten++;
         }
      } else if (this.bread > 0 && !flees && first == null && !sight.open && this.getHealth() < this.getMaxHealth() * this.skill.eats && this.getFoodData().needsFood()
         && (foe == null || this.reach(foe) > 3.0)) {
         this.eating = 32;
      }

      // the foe
      if (foe != null && !flees && sight.look == null && sight.go == null) {
         double far = this.reach(foe);
         boolean baited = sight.bait != null && !this.bites(sight);
         boolean goes = (sight.open || sight.poke) && !baited && this.eating == 0;
         boolean low = !sight.open && this.getHealth() < this.getMaxHealth() * this.skill.eats && this.bread > 0 && this.getFoodData().needsFood();
         double keep = goes && !low ? 2.2 : sight.keep;
         Vec3 to = foe.getBoundingBox().getCenter().subtract(this.position()).multiply(1.0, 0.0, 1.0);
         to = to.lengthSqr() < 0.01 ? Vec3.ZERO : to.normalize();
         if (far > keep + 0.3) {
            want = to;
            run = far > 4.5;
         } else if (far < keep - 0.9 && !(goes && !low)) {
            want = to.scale(-1.0);
         } else if (!goes || low) {
            if (this.chance.nextInt(50) == 0) {
               this.strafe = -this.strafe;
            }
            want = new Vec3(-to.z, 0.0, to.x).scale(0.6 * this.strafe);
         }
         if (goes && far <= this.entityInteractionRange() + 0.5) {
            this.skills(foe);
         }
         if (goes && far <= this.entityInteractionRange() && this.now >= this.nextBlow) {
            this.strike(foe);
         }
      } else if (sight.go != null && !flees) {
         want = sight.go.subtract(this.position()).multiply(1.0, 0.0, 1.0);
         run = want.length() > 3.0;
         want = want.length() < 0.4 ? Vec3.ZERO : want.normalize();
         if (foe != null && (sight.open || sight.poke) && this.reach(foe) <= this.entityInteractionRange() && this.now >= this.nextBlow && !(sight.bait != null && !this.bites(sight))) {
            this.strike(foe);
         }
      }
      if (sight.middle != null && this.position().add(want).subtract(sight.middle).horizontalDistance() > sight.within) {
         Vec3 in = sight.middle.subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
         want = want.add(in.scale(Math.max(0.0, -want.dot(in)) + 0.1));
      }
      this.face(look, 24.0F);
      this.moves(want, run && this.eating == 0, jump);
   }

   /** From the eye to the body, as the game measures a blow. */
   private double reach(LivingEntity foe) {
      return Math.sqrt(foe.getBoundingBox().distanceToSqr(this.getEyePosition()));
   }

   /** Strikes where one should not: often at first, hardly ever once it has gone wrong a few times. */
   private boolean bites(Sight sight) {
      return this.baits.computeIfAbsent(sight.baitKey, k -> {
         int n = this.baited.getOrDefault(sight.bait, 0);
         boolean bites = this.chance.nextDouble() < (n == 0 ? Math.min(1.0, this.skill.rash * 1.6) : this.skill.rash * Math.pow(0.7, n));
         if (bites) {
            this.baited.put(sight.bait, n + 1);
         }
         return bites;
      });
   }

   private void strike(LivingEntity foe) {
      this.nextBlow = this.now + (int)Math.ceil(this.getCurrentItemAttackStrengthDelay()) + this.chance.nextInt(this.skill.slack + 1);
      this.struck++;
      this.swing(InteractionHand.MAIN_HAND, true);
      if (this.chance.nextDouble() > this.skill.hits) {
         this.resetAttackStrengthTicker();
         return;
      }
      this.landed++;
      this.face(foe.getBoundingBox().getCenter(), 180.0F);
      this.attack(foe);
   }

   private void face(Vec3 to, float most) {
      if (to == null) {
         return;
      }
      Vec3 by = to.subtract(this.getEyePosition());
      if (by.horizontalDistance() > 0.05) {
         this.setYRot(Mth.approachDegrees(this.getYRot(), (float)Math.toDegrees(Math.atan2(by.z, by.x)) - 90.0F, most));
         this.setXRot((float)-Math.toDegrees(Math.atan2(by.y, by.horizontalDistance())));
      }
      this.setYHeadRot(this.getYRot());
      this.setYBodyRot(this.getYRot());
   }

   /** The game's own walking: friction, steps, falling, water. */
   private void moves(Vec3 want, boolean run, boolean jump) {
      this.updateInWaterStateAndDoFluidPushing();
      this.setDeltaMovement(this.speed);
      boolean ahead = want.lengthSqr() > 0.01 && want.normalize().dot(Vec3.directionFromRotation(0.0F, this.getYRot())) > 0.6;
      // whoever runs from something turns to run
      this.setSprinting(run && this.getFoodData().getFoodLevel() > 6 && (ahead || this.chance.nextDouble() < 0.9));
      this.setSpeed((float)this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED));
      double much = this.eating > 0 ? 0.2 : 1.0;
      Vec3 by = want.lengthSqr() > 1.0 ? want.normalize() : want;
      double yaw = Math.toRadians(this.getYRot()), sin = Math.sin(yaw), cos = Math.cos(yaw);
      Vec3 input = new Vec3((by.x * cos + by.z * sin) * 0.98 * much, 0.0, (by.z * cos - by.x * sin) * 0.98 * much);
      if (jump && this.onGround()) {
         this.jumpFromGround();
      } else if (this.isInWater()) {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.04, 0.0));
         if (this.horizontalCollision) {
            this.setDeltaMovement(this.getDeltaMovement().x, 0.3, this.getDeltaMovement().z);
         }
      } else if (this.horizontalCollision && this.onGround() && by.lengthSqr() > 0.01) {
         this.jumpFromGround();
      }
      this.travel(input);
      this.speed = this.getDeltaMovement();
      this.fallDistance = 0.0F;
      this.setDeltaMovement(Vec3.ZERO); // what the server knows of a real one's speed
   }

   // ---------------------------------------------------------------- Ruddock

   public static Object peek(Object of, Class<?> in, String name) {
      try {
         var field = in.getDeclaredField(name);
         field.setAccessible(true);
         return field.get(of);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   /** What Ruddock shows. */
   public static Sight ruddock(Ruddock he, FightsHand one) {
      Sight s = new Sight();
      s.foe = he;
      if (!he.fights()) {
         return s;
      }
      int since = (int)he.since(0.0F), sign = he.part() == 3 ? Ruddock.WILD_SIGN : Ruddock.SIGN;
      double far = he.distanceTo(one);
      Object key = "r" + he.act() + (he.tickCount - since);
      switch (he.act()) {
         case Ruddock.WIND -> s.signs.add(new Sign("dash", "dash" + (he.tickCount - since), Kind.LINE, sign - since + (int)(Math.max(0.0, far - 1.0) / 1.25), he.position(), 1.2, true));
         case Ruddock.DASH -> s.signs.add(new Sign("dash", "dash" + (he.tickCount - since - sign), Kind.LINE, (int)(Math.max(0.0, far - 1.0) / 1.25), he.position(), 1.2, true));
         case Ruddock.CUT, Ruddock.BACKCUT -> {
            if (since <= Ruddock.CUT_AT) {
               s.signs.add(new Sign("cut", key, Kind.BLOW, Ruddock.CUT_AT - since, he.position(), 3.0, true));
            }
         }
         case Ruddock.OPEN, Ruddock.REEL -> s.open = true;
         default -> {
         }
      }
      for (Object slate : (List<?>)peek(he, Ruddock.class, "slates")) {
         s.signs.add(new Sign("slate", slate, Kind.ZONE, (int)peek(slate, slate.getClass(), "lands") - he.tickCount, (Vec3)peek(slate, slate.getClass(), "at"), 2.1, false));
      }
      return s;
   }
}
