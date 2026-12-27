package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The Choir Steps on the Mourners' Way (docs/overhaul/VALLEY-JOURNEY.md, sections 5 and 9.5): twelve rows in a green bank, a
 * stage, two wings. {@link ChoirBuild} draws it; here are its guards, the music and the rule of its captain.
 *
 * <p>The rule. Four voices stand at four corners, each at another height, and sing in four parts. As long as one of them sings
 * nothing hurts the Choirmaster; he keeps to his stone, beats time and has one spell from each. Three blows silence a voice: its
 * part drops out of the music and its spell is gone. Forty seconds after the last one that was silenced all four begin again. So
 * with all four silent there are forty seconds in which he can be hurt; then he has no spells and comes with his blade.
 *
 * <p>No block is changed by any of it. The voices are never saved: after a restart there is nothing to put right.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
final class ValeSiteChoirSteps extends WasteSite {
   private static final double POST_X = -10, POST_Z = 0;
   /** How far he sees while he waits and while he beats time; how far a hunter may stand from a voice to silence it. */
   static final double SIGHT = 5, NEAR = 10;
   /** Ticks all is quiet for, counted from the last voice that fell silent; blows for one voice, and the ticks between two that count. */
   static final int QUIET = 800, BLOWS = 3, GAP = 8;
   /** Ticks between two spells of the same voice. */
   private static final int AGAIN = 200;
   private static final String VOICE = LordGround.TAG + "voice";

   ValeSiteChoirSteps() {
      super("choir-steps");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   @Override
   int clearing() {
      return 4;
   }

   @Override
   void build(WasteKit k) {
      new ChoirBuild(k).all();
   }

   @Override
   List<Guards> companies() {
      // no restless spirits: by day their own mod takes them away under open sky
      WasteHostiles.Who acolyte = WasteHostiles.who(WasteHostiles.GY + "acolyte", EntityType.VINDICATOR, "canBurn=0");
      return List.of(new Guards(false, WasteHostiles.WRAITH, WasteHostiles.WRAITH, acolyte, WasteHostiles.WRAITH), new Guards(false, acolyte, WasteHostiles.WRAITH, acolyte), new Guards(true, acolyte, WasteHostiles.WRAITH, acolyte));
   }

   @Override
   LordGround.Lord lord() {
      return new LordGround.Lord("choirmaster", WasteHostiles.GY + "acolyte", EntityType.VINDICATOR, 12000, 150).at(POST_X, POST_Z, 90).back(72000).size(1.45).loot("waste/chests/ruin");
   }

   /** Pale motes rise over the tower and drift off, one after another. */
   @Override
   void sign(FarSigns.Brush brush) {
      if (brush.now() % 3 == 0) {
         brush.smoke(-28, -19, 22, 0.03);
      }
      brush.light(ParticleTypes.END_ROD, -26.5, -18.5, 17, 1, 1.2, 1.5);
   }

   // ---- the music: four parts, half a second to a beat, eight beats to a line. Six lines, then a line in which nobody sings

   /** Ticks to a beat; beats of the six lines, and with the empty one after them. */
   static final int BEAT = 10, SUNG = 48, ROUND = 56;
   /** Notes as the note block counts them, 0 to 24; -1 is a rest. Written for this place. */
   static final int[][] PARTS = {
         {20, -1, 18, 20, 16, -1, 15, -1, 20, 22, 23, -1, 22, 18, 15, -1, 23, -1, 22, 18, 16, -1, 15, -1, 20, -1, 16, 13, 15, -1, -1, -1, 15, 20, 22, -1, 20, -1, 18, 15, 16, -1, 20, 15, 19, -1, -1, -1},
         {-1, 11, -1, 8, -1, 16, -1, 15, -1, 11, -1, 8, -1, 10, -1, 15, -1, 15, -1, 10, -1, 13, -1, 11, -1, 16, -1, 13, -1, 10, -1, 7, -1, 11, -1, 10, -1, 8, -1, 15, -1, 16, -1, 15, -1, 10, 7, -1},
         {15, 11, 8, 11, 13, 16, 15, 19, 20, 15, 16, 20, 18, 10, 15, 11, 11, 15, 18, 10, 16, 13, 11, 8, 8, 16, 13, 16, 15, 10, 7, 10, 8, 15, 10, 18, 16, 20, 18, 15, 13, 16, 15, 11, 10, 15, 19, -1},
         {8, -1, 8, -1, 1, -1, 3, -1, 8, -1, 4, -1, 6, -1, 11, -1, 11, -1, 6, -1, 1, -1, 8, -1, 4, -1, 1, -1, 3, -1, 3, -1, 8, -1, 6, -1, 4, -1, 11, -1, 1, -1, 8, -1, 3, -1, 3, -1}};

   @SuppressWarnings("unchecked")
   private static Holder<SoundEvent> tone(int part) {
      return (Holder<SoundEvent>)List.of(SoundEvents.NOTE_BLOCK_FLUTE, SoundEvents.NOTE_BLOCK_CHIME, SoundEvents.NOTE_BLOCK_HARP, SoundEvents.NOTE_BLOCK_DIDGERIDOO).get(part);
   }

   private static float pitch(int note) {
      return (float)Math.pow(2, (note - 12) / 12.0);
   }

   /** One part's note at this beat, sung from where its voice stands. */
   private void sing(ServerLevel level, List<ServerPlayer> hunters, int part, int beat) {
      int at = beat % ROUND, note = at < SUNG ? PARTS[part][at] : -1;
      if (note < 0) {
         return;
      }
      Vec3 p = this.spot(part);
      level.playSound(null, p.x, p.y + 1.5, p.z, tone(part).value(), SoundSource.RECORDS, part == 1 ? 2.2F : 3, pitch(note));
      this.heard[part]++;
      for (ServerPlayer h : hunters) {
         level.sendParticles(h, ParticleTypes.NOTE, true, p.x, p.y + 2.5, p.z, 0, note / 24.0, 0, 0, 1);
      }
   }

   // ---- the rule

   /** The four, null where one is silent, and the blows each has had. */
   private final Mob[] voices = new Mob[4];
   private final int[] blows = new int[4], lately = new int[4], spells = new int[4];
   /** How many notes each part has sung since the fight began, and spells each has given him: for the check. */
   final int[] heard = new int[4], cast = new int[4], hits = new int[4];
   /** Ticks of the fight: now, and when the silent ones begin again (0: all sing). */
   private int now, again, astray;
   private final List<Mark> marks = new ArrayList<>();
   private final java.util.Map<UUID, Integer> told = new java.util.HashMap<>();

   /** Something of his that is about to strike or strikes: which spell, where, which way, since when, and whom it has struck. */
   private record Mark(int spell, Vec3 at, Vec3 to, int from, Set<UUID> hit) {
   }

   private int base() {
      return Terrain.height(this.x, this.z);
   }

   /** Where a voice's feet are. */
   Vec3 spot(int voice) {
      int[] v = ChoirBuild.VOICES[voice];
      return new Vec3(this.x + v[0] + 0.5, this.base() + v[1] + 1, this.z + v[2] + 0.5);
   }

   int singing() {
      int n = 0;
      for (Mob v : this.voices) {
         n += v != null ? 1 : 0;
      }
      return n;
   }

   Mob voice(int i) {
      return this.voices[i];
   }

   private void still() {
      java.util.Arrays.fill(this.voices, null);
      java.util.Arrays.fill(this.blows, 0);
      java.util.Arrays.fill(this.lately, -GAP);
      java.util.Arrays.fill(this.heard, 0);
      java.util.Arrays.fill(this.cast, 0);
      java.util.Arrays.fill(this.hits, 0);
      this.now = this.again = this.astray = 0;
      this.marks.clear();
      this.told.clear();
   }

   @Override
   double wakes(Mob lord) {
      return SIGHT;
   }

   @Override
   void risen(ServerLevel level, Mob lord) {
      calm(lord);
      sight(lord, SIGHT);
      lord.restrictTo(BlockPos.containing(this.x + POST_X, this.base(), this.z + POST_Z), 1);
   }

   /** The Graveyard's walk off in hordes and burn by day unless told not to. */
   private static void calm(Mob mob) {
      if (!BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals("minecraft")) {
         CompoundTag saved = mob.saveWithoutId(new CompoundTag());
         for (String key : List.of("canBurn", "PatrolLeader", "Patrolling", "HordeCaptain")) {
            saved.putBoolean(key, false);
         }
         saved.remove("PatrolTarget");
         mob.load(saved);
      }
   }

   private static void sight(Mob lord, double blocks) {
      AttributeInstance a = lord.getAttribute(Attributes.FOLLOW_RANGE);
      if (a != null) {
         a.setBaseValue(blocks);
      }
   }

   private double fromPost(Entity e) {
      return Math.hypot(e.getX() - this.x - POST_X - 0.5, e.getZ() - this.z - POST_Z - 0.5);
   }

   /** Before the fight: once in a while he hums the first line to himself, a note a second. */
   @Override
   void seen(ServerLevel level) {
      LordGround.Fight f = LordGround.fight(this);
      if (f.body == null || !f.body.isAlive() || f.begun) {
         return;
      }
      if (this.fromPost(f.body) > 2.5) {
         f.body.getNavigation().moveTo(this.x + POST_X + 0.5, this.base() + ChoirBuild.PIT + 1, this.z + POST_Z + 0.5, 0.8);
      }
      int at = (int)(level.getGameTime() / 20 % 40), note = at < 8 ? PARTS[0][at] : -1;
      if (note >= 0) {
         level.playSound(null, f.body.getX(), f.body.getEyeY(), f.body.getZ(), tone(0).value(), SoundSource.RECORDS, 2, pitch(note));
         level.sendParticles(ParticleTypes.NOTE, f.body.getX(), f.body.getEyeY() + 0.8, f.body.getZ(), 0, note / 24.0, 0, 0, 1);
         f.body.swing(InteractionHand.MAIN_HAND);
      }
   }

   @Override
   void begun(ServerLevel level, Mob lord) {
      this.still();
      lord.clearRestriction();
      this.allSing(level, lord);
      this.tell(this.there(level), "begin");
   }

   private List<ServerPlayer> there(ServerLevel level) {
      return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && Math.hypot(p.getX() - this.x, p.getZ() - this.z) <= this.reach + LordGround.EDGE);
   }

   @Override
   void ended(ServerLevel level, boolean won) {
      this.still();
   }

   /** Every silent voice stands up again. */
   private void allSing(ServerLevel level, Mob lord) {
      this.again = 0;
      for (int i = 0; i < 4; i++) {
         this.blows[i] = 0;
         this.spells[i] = this.now + 60 + 50 * i;
         if (this.voices[i] == null) {
            this.voices[i] = this.raise(level, i);
         }
      }
      sight(lord, SIGHT);
      lord.setTarget(null);
   }

   private Mob raise(ServerLevel level, int i) {
      WasteHostiles.Who who = WasteHostiles.who(WasteHostiles.GY + "acolyte", EntityType.VINDICATOR, "canBurn=0");
      if (!(WasteHostiles.create(level, who) instanceof Mob voice)) {
         return null;
      }
      Vec3 p = this.spot(i);
      float yaw = (float)Math.toDegrees(Math.atan2(-(this.x + POST_X - p.x), this.z + POST_Z - p.z));
      voice.moveTo(p.x, p.y, p.z, yaw, 0);
      voice.yBodyRot = voice.yHeadRot = yaw;
      if (!WasteHostiles.enter(level, voice, who, VOICE, true)) {
         return null;
      }
      calm(voice);
      voice.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.item.ItemStack.EMPTY);
      voice.setCustomName(null);
      voice.setNoAi(true);
      voice.setSilent(true);
      voice.setGlowingTag(true); // seen through walls: which still sing, and where
      LordGround.fight(this).things.add(voice);
      level.sendParticles(ParticleTypes.END_ROD, p.x, p.y + 1, p.z, 16, 0.3, 0.8, 0.3, 0.03);
      return voice;
   }

   @Override
   void fighting(ServerLevel level, Mob lord, List<ServerPlayer> hunters, int tick) {
      this.now = tick;
      if (this.again > 0 && tick >= this.again) {
         this.allSing(level, lord);
         this.sound(level, lord.position(), SoundEvents.BELL_BLOCK, 2.5F, 1.2F);
         this.tell(hunters, "again");
      } else if (this.again > 0 && tick == this.again - 200 && this.singing() == 0) {
         this.tell(hunters, "soon");
      }
      for (int i = 0; i < 4; i++) {
         Mob v = this.voices[i];
         if (v != null && (v.isRemoved() || !v.isAlive())) {
            // taken away by something that is no hunter: it sings on
            this.voices[i] = v = this.raise(level, i);
         }
         if (v == null) {
            continue;
         }
         Vec3 p = this.spot(i);
         if (v.position().distanceToSqr(p) > 0.01) {
            v.setDeltaMovement(0, 0, 0);
            v.teleportTo(p.x, p.y, p.z);
         }
         if (tick % BEAT == 0) {
            this.sing(level, hunters, i, tick / BEAT);
         }
         if (tick >= this.spells[i]) {
            this.spells[i] = tick + AGAIN;
            this.cast(level, lord, hunters, i);
         }
      }
      if (this.singing() > 0) {
         this.beatTime(level, lord, hunters, tick);
      } else {
         sight(lord, 48);
         if (tick % 10 == 0 && !(lord.getTarget() instanceof ServerPlayer at && hunters.contains(at))) {
            // off his stone, at whoever is nearest, wherever on his ground that is
            hunters.stream().filter(p -> !p.isCreative() && lord.canAttack(p)).min(java.util.Comparator.comparingDouble(lord::distanceToSqr)).ifPresent(lord::setTarget);
         }
         if (tick % 10 == 0) {
            level.sendParticles(ParticleTypes.CRIT, lord.getX(), lord.getY() + 1.6, lord.getZ(), 5, 0.4, 0.8, 0.4, 0.05);
         }
      }
      this.strikes(level, lord, hunters, tick);
   }

   /** While anybody sings he keeps to his stone, and strikes only at whoever comes up to it. */
   private void beatTime(ServerLevel level, Mob lord, List<ServerPlayer> hunters, int tick) {
      double off = this.fromPost(lord);
      if (lord.getTarget() != null && (off > 3 || lord.distanceTo(lord.getTarget()) > SIGHT)) {
         lord.setTarget(null);
         lord.getNavigation().stop();
      }
      if (off > 1.2 && lord.getTarget() == null && tick % 5 == 0) {
         lord.getNavigation().moveTo(this.x + POST_X + 0.5, this.base() + ChoirBuild.PIT + 1, this.z + POST_Z + 0.5, 1.4);
      }
      this.astray = off > 5 ? this.astray + 1 : 0;
      if (this.astray > 120) {
         // he found no way back
         this.astray = 0;
         level.sendParticles(ParticleTypes.CLOUD, lord.getX(), lord.getY() + 1, lord.getZ(), 20, 0.4, 0.8, 0.4, 0.02);
         lord.getNavigation().stop();
         lord.teleportTo(this.x + POST_X + 0.5, this.base() + ChoirBuild.PIT + 1, this.z + POST_Z + 0.5);
         lord.setDeltaMovement(0, 0, 0);
         lord.fallDistance = 0;
      }
      if (off < 1.5 && lord.getTarget() == null && tick % (2 * BEAT) == 0) {
         lord.swing(InteractionHand.MAIN_HAND);
      }
      if (tick % 4 == 0) {
         // a thin ring of light round him for as long as nothing hurts him
         double a = tick * 0.12;
         for (int i = 0; i < this.singing(); i++) {
            double b = a + Math.PI / 2 * i;
            level.sendParticles(ParticleTypes.END_ROD, lord.getX() + 1.3 * Math.cos(b), lord.getY() + 1.4, lord.getZ() + 1.3 * Math.sin(b), 1, 0, 0, 0, 0);
         }
      }
   }

   @Override
   boolean open(ServerLevel level, Mob lord, DamageSource source) {
      if (!LordGround.fight(this).begun) {
         lord.getPersistentData().putBoolean(LordGround.BEGUN, true); // the first blow, however hard, only wakes him
         return false;
      }
      if (this.singing() == 0) {
         return true;
      }
      if (source.getEntity() instanceof ServerPlayer p && this.may(p, 20)) {
         level.playSound(null, lord.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.5F, 0.6F);
         for (int i = 0; i < 4; i++) {
            if (this.voices[i] != null) {
               this.thread(level, p, this.spot(i).add(0, 1.6, 0), lord.position().add(0, 1.5, 0));
            }
         }
         this.tell(List.of(p), "closed", this.singing());
      }
      return false;
   }

   /** A line of light from a voice to him, for whoever struck in vain. */
   private void thread(ServerLevel level, ServerPlayer to, Vec3 a, Vec3 b) {
      DustParticleOptions gold = new DustParticleOptions(new org.joml.Vector3f(1, 0.9F, 0.55F), 1.1F);
      int n = (int)(a.distanceTo(b) * 1.5);
      for (int i = 0; i <= n; i++) {
         Vec3 p = a.lerp(b, i / (double)n);
         level.sendParticles(to, gold, true, p.x, p.y, p.z, 1, 0, 0, 0, 0);
      }
   }

   /** Whether this hunter may be told something again; not more than once in so many ticks. */
   private boolean may(ServerPlayer p, int gap) {
      Integer last = this.told.get(p.getUUID());
      if (last != null && this.now - last < gap && this.now >= last) {
         return false;
      }
      this.told.put(p.getUUID(), this.now);
      return true;
   }

   /** Whatever strikes a voice, a blade, an arrow or a skill: nothing hurts it, but three blows from near by silence it. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void onVoiceHurt(LivingIncomingDamageEvent event) {
      if (!(event.getEntity().level() instanceof ServerLevel level) || !event.getEntity().getTags().contains(VOICE)) {
         return;
      }
      event.setCanceled(true);
      if (Places.of("choir-steps") instanceof ValeSiteChoirSteps site && event.getSource().getEntity() instanceof ServerPlayer player) {
         site.struck(level, player, event.getEntity());
      }
   }

   private void struck(ServerLevel level, ServerPlayer player, Entity body) {
      for (int i = 0; i < 4; i++) {
         if (this.voices[i] != body) {
            continue;
         }
         if (player.distanceTo(body) > NEAR) {
            if (this.may(player, 20)) {
               this.tell(List.of(player), "far");
            }
            return;
         }
         if (this.now - this.lately[i] < GAP) {
            return;
         }
         this.lately[i] = this.now;
         this.blows[i]++;
         Vec3 p = this.spot(i);
         level.sendParticles(ParticleTypes.CRIT, p.x, p.y + 1.4, p.z, 10, 0.3, 0.5, 0.3, 0.1);
         // it falters: a tone lower with every blow
         level.playSound(null, p.x, p.y + 1.5, p.z, tone(i).value(), SoundSource.RECORDS, 1.5F, pitch(12 - 3 * this.blows[i]));
         if (this.blows[i] >= BLOWS) {
            this.silence(level, i);
         }
         return;
      }
   }

   private void silence(ServerLevel level, int i) {
      Mob v = this.voices[i];
      Vec3 p = this.spot(i);
      this.voices[i] = null;
      LordGround.fight(this).things.remove(v);
      v.discard();
      this.again = this.now + QUIET;
      this.marks.removeIf(m -> m.spell == i);
      level.sendParticles(ParticleTypes.POOF, p.x, p.y + 1, p.z, 20, 0.3, 0.7, 0.3, 0.03);
      this.sound(level, p, SoundEvents.BELL_BLOCK, 3, 0.55F);
      List<ServerPlayer> hunters = this.there(level);
      int left = this.singing();
      if (left > 0) {
         this.tell(hunters, "silent", left);
      } else {
         this.tell(hunters, "open");
         Mob lord = LordGround.fight(this).body;
         if (lord != null) {
            this.sound(level, lord.position(), SoundEvents.BEACON_DEACTIVATE, 3, 0.8F);
            level.sendParticles(ParticleTypes.FLASH, lord.getX(), lord.getY() + 1.5, lord.getZ(), 1, 0, 0, 0, 0);
         }
      }
   }

   // ---- his four spells, one from each voice. Each shows where it will strike before it does

   /** Ticks of warning, and how long each lasts after that. */
   private static final int[] WARN = {28, 20, 28, 24}, LASTS = {1, 34, 1, 80};
   private static final float[] SHARE = {0.7F, 0.5F, 0.8F, 0.15F};

   private void cast(ServerLevel level, Mob lord, List<ServerPlayer> hunters, int spell) {
      List<ServerPlayer> near = new ArrayList<>(hunters.stream().filter(p -> !p.isCreative()).toList());
      if (near.isEmpty()) {
         return;
      }
      java.util.Collections.shuffle(near, new java.util.Random(level.random.nextLong()));
      Vec3 him = lord.position();
      this.cast[spell]++;
      switch (spell) {
         case 0, 3 -> { // a high note falls where a hunter stands; a low one lies on the ground there and drags at the feet
            for (ServerPlayer p : near.subList(0, Math.min(spell == 0 ? 3 : 2, near.size()))) {
               this.mark(spell, new Vec3(p.getX(), this.under(level, p), p.getZ()), null);
               this.sound(level, p.position(), spell == 0 ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 1.2F, spell == 0 ? 1.8F : 0.5F);
            }
         }
         case 1 -> { // a ring runs out from him over the ground: jump
            this.mark(spell, him, null);
            this.sound(level, him, SoundEvents.NOTE_BLOCK_CHIME.value(), 2, 0.6F);
         }
         default -> { // straight at one hunter: step aside
            Vec3 from = him.add(0, 1.4, 0), way = near.get(0).position().add(0, 0.9, 0).subtract(from);
            this.mark(spell, from, from.add(way.normalize().scale(Math.min(44, way.length() + 6))));
            this.sound(level, him, SoundEvents.NOTE_BLOCK_HARP.value(), 2, 0.5F);
         }
      }
   }

   private void mark(int spell, Vec3 at, Vec3 to) {
      this.marks.add(new Mark(spell, at, to, this.now, new HashSet<>()));
   }

   /** The floor under a hunter who may be in the air. */
   private double under(ServerLevel level, ServerPlayer p) {
      double y = WasteHostiles.floor(level, p.getBlockX(), p.getBlockZ(), p.getBlockY(), p.getBlockY() - 6);
      return Double.isNaN(y) ? p.getY() : y;
   }

   private void strikes(ServerLevel level, Mob lord, List<ServerPlayer> hunters, int tick) {
      this.marks.removeIf(m -> tick - m.from > WARN[m.spell] + LASTS[m.spell]);
      for (Mark m : this.marks) {
         int t = tick - m.from - WARN[m.spell];
         boolean warns = t < 0;
         switch (m.spell) {
            case 0 -> {
               if (warns && t % 3 == 0) {
                  this.circle(level, hunters, ParticleTypes.END_ROD, m.at, 2.2, 16);
                  this.dot(level, hunters, ParticleTypes.END_ROD, m.at.x, m.at.y - t * 0.3, m.at.z);
               } else if (t == 0) {
                  for (int i = 0; i < 10; i++) {
                     this.dot(level, hunters, ParticleTypes.FIREWORK, m.at.x, m.at.y + i * 0.5, m.at.z);
                  }
                  level.sendParticles(ParticleTypes.FIREWORK, m.at.x, m.at.y + 0.3, m.at.z, 24, 0.9, 0.1, 0.9, 0.08);
                  this.sound(level, m.at, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.4F, 1.3F);
                  this.strike(lord, hunters, m, p -> flat(p, m.at) < 2.2 && Math.abs(p.getY() - m.at.y) < 3);
               }
            }
            case 1 -> {
               if (warns) {
                  if (t % 4 == 0) {
                     this.circle(level, hunters, ParticleTypes.ENCHANTED_HIT, m.at.add(0, 0.2, 0), 1.6, 14);
                  }
               } else {
                  double r = 1.6 + 0.45 * t;
                  if (t % 2 == 0) {
                     this.circle(level, hunters, ParticleTypes.ENCHANTED_HIT, m.at.add(0, 0.25, 0), r, (int)(r * 5));
                  }
                  // it lies on the floor before the stage and washes a little way up the rows
                  this.strike(lord, hunters, m, p -> Math.abs(flat(p, m.at) - r) < 0.6 && p.onGround() && Math.abs(p.getY() - m.at.y) < 3.2);
               }
            }
            case 2 -> {
               if (warns && t % 3 == 0) {
                  int n = (int)m.at.distanceTo(m.to);
                  for (int i = 0; i <= n; i++) {
                     Vec3 q = m.at.lerp(m.to, i / (double)n);
                     this.dot(level, hunters, ParticleTypes.ENCHANT, q.x, q.y, q.z);
                     this.dot(level, hunters, ParticleTypes.WAX_ON, q.x, q.y, q.z);
                  }
               } else if (t == 0) {
                  int n = (int)m.at.distanceTo(m.to);
                  for (int i = 0; i <= n; i += 3) {
                     Vec3 q = m.at.lerp(m.to, i / (double)n);
                     this.dot(level, hunters, ParticleTypes.SONIC_BOOM, q.x, q.y, q.z);
                  }
                  this.sound(level, m.at, SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.2F, 1.4F);
                  this.strike(lord, hunters, m, p -> beside(p.position().add(0, 0.9, 0), m.at, m.to) < 1.4);
               }
            }
            default -> {
               if (tick % 6 == 0) {
                  this.circle(level, hunters, warns ? ParticleTypes.MYCELIUM : ParticleTypes.SOUL, m.at.add(0, 0.15, 0), 3.4, warns ? 26 : 14);
               }
               if (!warns && t % 20 == 0) {
                  this.sound(level, m.at, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 0.8F, 0.5F);
                  m.hit.clear();
                  this.strike(lord, hunters, m, p -> flat(p, m.at) < 3.4 && Math.abs(p.getY() - m.at.y) < 2.5);
               }
            }
         }
      }
   }

   private static double flat(Entity e, Vec3 at) {
      return Math.hypot(e.getX() - at.x, e.getZ() - at.z);
   }

   private static double beside(Vec3 p, Vec3 a, Vec3 b) {
      Vec3 d = b.subtract(a);
      return p.distanceTo(a.add(d.scale(Math.max(0, Math.min(1, p.subtract(a).dot(d) / d.lengthSqr())))));
   }

   private void strike(Mob lord, List<ServerPlayer> hunters, Mark m, java.util.function.Predicate<ServerPlayer> in) {
      for (ServerPlayer p : hunters) {
         if (!m.hit.contains(p.getUUID()) && in.test(p)) {
            m.hit.add(p.getUUID());
            this.hits[m.spell]++;
            // from him, but by no blade: it cannot be parried, only stepped out of
            DamageSource song = new DamageSource(p.serverLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), null, lord);
            p.hurt(song, (float)lord.getAttributeValue(Attributes.ATTACK_DAMAGE) * SHARE[m.spell]);
            if (m.spell == 3) {
               p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
            }
         }
      }
   }

   private void dot(ServerLevel level, List<ServerPlayer> hunters, ParticleOptions what, double x, double y, double z) {
      for (ServerPlayer p : hunters) {
         level.sendParticles(p, what, true, x, y, z, 1, 0, 0, 0, 0);
      }
   }

   private void circle(ServerLevel level, List<ServerPlayer> hunters, ParticleOptions what, Vec3 at, double r, int n) {
      for (int i = 0; i < n; i++) {
         double a = 2 * Math.PI * i / n;
         this.dot(level, hunters, what, at.x + r * Math.cos(a), at.y + 0.1, at.z + r * Math.sin(a));
      }
   }

   private void tell(List<ServerPlayer> hunters, String line, Object... with) {
      for (ServerPlayer p : hunters) {
         if (p.connection != null) {
            p.displayClientMessage(Component.translatable("waste_choir_steps." + line, with).withStyle(ChatFormatting.AQUA), true);
         }
      }
   }

   private void sound(ServerLevel level, Vec3 at, SoundEvent what, float loud, float pitch) {
      level.playSound(null, at.x, at.y, at.z, what, SoundSource.HOSTILE, loud, pitch);
   }
}
