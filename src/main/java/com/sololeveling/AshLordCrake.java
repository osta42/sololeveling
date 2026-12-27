package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Tobit Crake, the Gravedigger, on the ground {@code open-graves} (docs/overhaul/WASTELAND.md, 5.6). The smallest and the
 * quickest of the Lords: a spade like a door, a grave for everyone, and three tombs that are joined below.
 */
public final class AshLordCrake extends AshPlan {
   /** The three tomb doors and the three graves his own size, in blocks from the middle. The place builds to the same numbers (WasteSiteOpenGraves). */
   static final int[][] DOORS = {{-20, -13}, {20, -13}, {0, 23}}, LARGE = {{-9, 6}, {9, 6}, {0, -13}};
   private static DeferredHolder<EntityType<?>, EntityType<Lord>> lord;
   private static DeferredHolder<EntityType<?>, EntityType<Buried>> buried;

   public AshLordCrake() {
      super("Crake");
   }

   @Override
   protected void register() {
      lord = AshLord.lord(this, Lord::new, 1.7F, 4.4F);
      buried = FloorMob.type("acr", "buried", Buried::new, 0.7F, 2.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(lord.get(), GateLord.lord(Rank.A, 1.6, 0.31).build());
      event.put(buried.get(), FloorMob.stats(0.35, 0.8, 0.27).build());
   }

   @Override
   protected ItemStack keepsake() {
      return this.keepsake(Items.IRON_SHOVEL);
   }

   @Override
   protected void shape(String name, SculptProps s) {
      AshLordCrakeShapes.make(name, s);
   }

   public static final class Lord extends AshLord {
      public static final int SPADE = FIRST, EARTH = FIRST + 1, GRAVE = FIRST + 2, HELPERS = FIRST + 3, TOMB = FIRST + 4, OWN = FIRST + 5;
      /** Open after his third blow was turned aside; down in a grave that fits. */
      public static final int OPEN = 40, FELL = 41;
      /** Below: nobody sees or strikes him. */
      public static final int BELOW = 1;
      /** The moments of his attacks, for his art too. */
      public static final int BLOW1 = 16, BLOW2 = 30, BLOW3 = 56, THROWS = 20, POINTS = 14, OPENS = 30, CALLS = 24, INSIDE = 22, SHOWS = 34, OUT = 56, OUTBLOW = 64, SINKS = 20, RINGS = 34, RISES = 84;
      private static final int EARTHEN = 0xC49A6C, PALE = 0xE8DCC0;
      private static final String NAMED = "acr_name";

      private record Sunk(Vec3 at, int until) {
      }

      private final int[] ready = new int[8];
      private final Map<UUID, Sunk> sunk = new HashMap<>();
      private final List<Entity> names = new ArrayList<>();
      /** Those he has dug up: they go when he does, however he goes. */
      private final List<Buried> raised = new ArrayList<>();
      /** Names to be shown as soon as their stones are up. */
      private final List<Runnable> cut = new ArrayList<>();
      private final List<FloorProp> candles = new ArrayList<>();
      private final int[] filled = new int[LARGE.length];
      private int last = -1, door;
      private boolean third;
      private Vec3 comes = Vec3.ZERO;

      public Lord(EntityType<? extends Lord> type, Level level) {
         super(type, level, BossEvent.BossBarColor.YELLOW);
      }

      @Override
      public String shape() {
         return "lord";
      }

      @Override
      protected int turns() {
         return 70;
      }

      // ---------------------------------------------------------------- his yard

      private Vec3 spot(int[] at) {
         double x = this.home.getX() + 0.5 + at[0], z = this.home.getZ() + 0.5 + at[1];
         return new Vec3(x, this.floorAt(x, z), z);
      }

      /** Just before a door, on the side towards the middle: the mausoleum itself has a roof, whose height is not the floor's. */
      private Vec3 before(int door) {
         int[] d = DOORS[door];
         double far = Math.hypot(d[0], d[1]), share = (far - 4.5) / far; // the porch reaches two blocks out
         return this.spot(new int[] {(int)Math.round(d[0] * share), (int)Math.round(d[1] * share)});
      }

      @Override
      protected void settles(ServerLevel level) {
         // names left over from a server that stopped in the middle of a fight
         for (Entity old : level.getEntitiesOfClass(net.minecraft.world.entity.Display.TextDisplay.class, new AABB(this.home).inflate(64.0), e -> e.getTags().contains(NAMED))) {
            old.discard();
         }
         for (int i = 0; i < DOORS.length; i++) {
            Vec3 at = this.before(i);
            FloorProp candle = this.prop("candle", DOORS[i][0], DOORS[i][1], 0.0F, 1.0F);
            candle.moveTo(this.home.getX() + 0.5 + DOORS[i][0] * 0.93, at.y + 4.0, this.home.getZ() + 0.5 + DOORS[i][1] * 0.93, (float)Math.toDegrees(Math.atan2(DOORS[i][0], -DOORS[i][1])), 0.0F);
            this.candles.add(candle);
         }
      }

      private void dig(ServerLevel level, double x, double y, double z, int count, double wide) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), x, y + 0.2, z, count, wide, 0.2, wide, 0.25);
      }

      private static net.minecraft.nbt.ListTag numbers(float... all) {
         net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
         for (float one : all) {
            list.add(net.minecraft.nbt.FloatTag.valueOf(one));
         }
         return list;
      }

      private void name(ServerLevel level, ServerPlayer hunter, Vec3 at, float yaw) {
         var text = EntityType.TEXT_DISPLAY.create(level);
         if (text == null) {
            return;
         }
         CompoundTag tag = new CompoundTag();
         text.saveWithoutId(tag);
         tag.putString("text", Component.Serializer.toJson(hunter.getName().copy().append("\n").append(Component.translatable("ashcrake.stone")).withColor(0xA9A294), level.registryAccess()));
         tag.putInt("background", 0);
         tag.putInt("line_width", 400);
         // cut to the stone's width, however long the name is
         float size = Math.min(0.62F, 6.8F / Math.max(11, hunter.getName().getString().length()));
         CompoundTag shape = new CompoundTag();
         shape.put("translation", numbers(0.0F, 0.0F, 0.0F));
         shape.put("scale", numbers(size, size, size));
         shape.put("left_rotation", numbers(0.0F, 0.0F, 0.0F, 1.0F));
         shape.put("right_rotation", numbers(0.0F, 0.0F, 0.0F, 1.0F));
         tag.put("transformation", shape);
         text.load(tag);
         double a = Math.toRadians(yaw);
         text.moveTo(at.x - Math.sin(a) * 0.2, at.y + 0.98, at.z + Math.cos(a) * 0.2, yaw, 0.0F);
         text.addTag(NAMED);
         level.addFreshEntity(text);
         this.names.add(text);
      }

      private void forget() {
         this.names.forEach(Entity::discard);
         this.names.clear();
         this.cut.clear();
      }

      @Override
      public void onRemovedFromLevel() {
         super.onRemovedFromLevel();
         this.forget();
         this.raised.forEach(Entity::discard);
         this.raised.clear();
         this.candles.clear();
      }

      // ---------------------------------------------------------------- being struck

      @Override
      protected boolean untouched(DamageSource source) {
         return this.flag(BELOW) || super.untouched(source);
      }

      @Override
      protected boolean canReel() {
         int act = this.act();
         return super.canReel() && !this.flag(BELOW) && act != TOMB && act != OWN && act < OPEN;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, !this.level().isClientSide && (this.act() == OPEN || this.act() == FELL) ? amount * 1.25F : amount);
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.third |= this.act() == SPADE && this.age >= BLOW3 - 1;
      }

      @Override
      protected void done(int gap) {
         this.flag(BELOW, false);
         this.third = false;
         super.done(gap);
      }

      // ---------------------------------------------------------------- what he does next

      private boolean ready(int act) {
         return this.tickCount >= this.ready[act - FIRST];
      }

      private void start(int act, int rest) {
         this.ready[act - FIRST] = this.tickCount + rest;
         this.last = act;
         this.third = false;
         this.getNavigation().stop();
         this.act(act);
      }

      private int helpers(ServerLevel level) {
         return level.getEntitiesOfClass(Buried.class, this.getBoundingBox().inflate(70.0), Buried::isAlive).size();
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 3.0, distance > 12.0 ? 1.25 : 1.0);
         if (this.gap > 0) {
            return;
         }
         double best = 0.0;
         int next = -1;
         for (int act = SPADE; act <= OWN; act++) {
            boolean may = this.ready(act) && switch (act) {
               case SPADE -> distance < 5.0;
               case EARTH -> distance > 2.0 && distance < 14.0;
               case GRAVE -> true;
               case HELPERS -> this.helpers(level) <= 2;
               case TOMB -> true;
               default -> this.phase() >= 2;
            };
            double weight = !may ? 0.0 : (act == SPADE ? 3.4 : act == OWN ? 3.0 : act == GRAVE ? 2.4 : act == TOMB && distance < 6.0 ? 1.4 : 2.0) * (act == this.last ? 0.3 : 1.0) * (0.4 + this.random.nextDouble());
            if (weight > best) {
               best = weight;
               next = act;
            }
         }
         if (next >= 0) {
            this.start(next, switch (next) {
               case SPADE -> 30;
               case EARTH -> 120;
               case GRAVE -> 200;
               case HELPERS -> 420;
               case TOMB -> 300;
               default -> 380;
            });
         }
      }

      // ---------------------------------------------------------------- his attacks

      @Override
      protected void strike(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SPADE -> this.spade(level, hunter);
            case EARTH -> this.earth(level, hunter);
            case GRAVE -> this.graves(level);
            case HELPERS -> this.helpers(level, hunter);
            case TOMB -> this.tomb(level, hunter);
            case OWN -> this.own(level, hunter);
            default -> {
               this.getNavigation().stop();
               if (this.age >= (act == FELL ? 100 : 50)) {
                  this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.6F, 0.6F);
                  this.done(14);
               }
            }
         }
      }

      /** Down, across, and then the late one that everybody walks into. */
      private void spade(ServerLevel level, ServerPlayer hunter) {
         int next = this.age <= BLOW1 ? BLOW1 : this.age <= BLOW2 ? BLOW2 : BLOW3;
         if (hunter != null && next - this.age > 5) {
            this.face(hunter.getX(), hunter.getZ(), 9.0F);
            if (flat(this.getX(), this.getZ(), hunter) > 3.4 && this.age % 3 == 0) {
               this.lunge(0.34, 0.0);
            }
         }
         if (this.age == 2) {
            this.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.4F, 0.5F);
         }
         if (this.age == BLOW3 - 12) {
            this.sound(SoundEvents.TRIDENT_RETURN, 1.8F, 0.5F); // it scrapes over the stone: now it comes
            level.sendParticles(ParticleTypes.CRIT, this.ahead(2.0).x, this.getY() + 4.0, this.ahead(2.0).z, 14, 0.4, 0.4, 0.4, 0.1);
         }
         if (this.age == next) {
            boolean late = this.age == BLOW3;
            this.sound(late ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.PLAYER_ATTACK_SWEEP, late ? 1.6F : 1.8F, late ? 0.8F : 0.6F);
            this.swing(late ? 5.6 : 4.8, late ? 70.0F : this.age == BLOW1 ? 80.0F : 150.0F, late ? 1.2F : 0.75F);
            if (late) {
               Vec3 at = this.ahead(3.6);
               this.dig(level, at.x, this.floorAt(at.x, at.z), at.z, 50, 0.9);
            }
         }
         if (this.age == BLOW3 + 3 && this.third) {
            this.sound(SoundEvents.ANVIL_LAND, 1.4F, 1.4F);
            this.act(OPEN);
         } else if (this.age >= BLOW3 + 24) {
            this.done(14);
         }
      }

      private void earth(ServerLevel level, ServerPlayer hunter) {
         if (hunter != null && this.age < THROWS - 7) {
            this.face(hunter.getX(), hunter.getZ(), 10.0F);
         }
         if (this.age == 5) {
            this.sound(SoundEvents.SHOVEL_FLATTEN, 1.8F, 0.6F);
            this.dig(level, this.ahead(2.0).x, this.getY(), this.ahead(2.0).z, 24, 0.5);
         }
         if (this.age < THROWS && this.age % 3 == 1) {
            for (int side = -1; side <= 1; side += 2) {
               double a = Math.toRadians(this.getYRot() + side * 17.0F);
               for (int far = 3; far <= 13; far += 2) {
                  double x = this.getX() - Math.sin(a) * far, z = this.getZ() + Math.cos(a) * far;
                  circle(level, x, this.floorAt(x, z) + 0.15, z, 0.1, EARTHEN, 1);
               }
            }
         }
         if (this.age == THROWS) {
            this.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.4F, 0.5F);
            for (int far = 2; far <= 13; far++) {
               Vec3 at = this.ahead(far);
               this.dig(level, at.x, this.floorAt(at.x, at.z) + 1.0, at.z, 12, far * 0.16);
            }
            for (ServerPlayer one : this.hunters(18.0)) {
               if (flat(this.getX(), this.getZ(), one) <= 13.5 && this.off(one) <= 17.0F && this.burnt(one, 0.55F)) {
                  one.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
                  one.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
               }
            }
         }
         if (this.age >= THROWS + 16) {
            this.done(14);
         }
      }

      /** He knows everybody's measure. A grave under each, a stone with the name; who stays in it is held. */
      private void graves(ServerLevel level) {
         if (this.age == POINTS) {
            this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.5F);
            for (ServerPlayer one : this.hunters(60.0)) {
               this.grave(level, one);
            }
         }
         if (this.age == POINTS + 12) {
            List.copyOf(this.cut).forEach(Runnable::run);
            this.cut.clear();
         }
         if (this.age >= POINTS + OPENS + 14) {
            this.done(16);
         }
      }

      private void grave(ServerLevel level, ServerPlayer one) {
         double x = one.getX(), z = one.getZ(), y = this.floorAt(x, z);
         if (Math.abs(y - one.getY()) > 6.0) {
            return; // down in the passages he finds nobody
         }
         float yaw = (float)Math.toDegrees(net.minecraft.util.Mth.atan2(this.getZ() - z, this.getX() - x)) - 90.0F;
         // the stone where its hunter sees it: ahead of them, beside the way to him, its face to them
         double a = Math.toRadians(yaw + (this.random.nextBoolean() ? 38.0 : -38.0));
         Vec3 stone = new Vec3(x - Math.sin(a) * 3.0, 0.0, z + Math.cos(a) * 3.0);
         stone = new Vec3(stone.x, this.floorAt(stone.x, stone.z), stone.z);
         float faces = (float)Math.toDegrees(a) + 180.0F;
         FloorProp.place(level, "acr/grave", x, y, z, yaw, 1.0F, 0).passing(OPENS + 60);
         FloorProp.place(level, "acr/stone", stone.x, stone.y, stone.z, faces, 1.0F, 0).passing(OPENS + 60);
         Vec3 at = stone;
         this.cut.add(() -> this.name(level, one, at, faces));
         this.markExactly(x, y, z, 2.3, OPENS, 0.0F, PALE, () -> this.closes(level, x, y, z));
      }

      private void closes(ServerLevel level, double x, double y, double z) {
         this.dig(level, x, y, z, 60, 1.1);
         level.playSound(null, x, y, z, SoundEvents.ROOTED_DIRT_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F);
         List<ServerPlayer> in = this.hunters(60.0);
         List<ServerPlayer> near = new ArrayList<>(in);
         in.removeIf(p -> flat(x, z, p) > 2.3 || Math.abs(p.getY() - y) > 1.6);
         if (in.isEmpty()) {
            return;
         }
         // in the second phase the names run together: who stands near takes a part of it off the one below
         near.removeIf(p -> flat(x, z, p) > 7.0);
         List<ServerPlayer> all = this.phase() >= 2 ? near : in;
         float each = this.phase() >= 2 ? 1.2F * (all.size() > 1 ? 1.4F : 1.0F) / all.size() : 0.8F;
         for (ServerPlayer one : all) {
            this.burnt(one, each);
         }
         for (ServerPlayer one : in) {
            if (Fight.fair(one)) {
               this.sunk.put(one.getUUID(), new Sunk(one.position(), this.tickCount + 40));
            }
         }
      }

      private void helpers(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 4) {
            this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, 0.6F);
         }
         if (this.age == CALLS - 14 || this.age == CALLS - 7 || this.age == CALLS) {
            this.sound(SoundEvents.SHOVEL_FLATTEN, 1.8F, 0.5F);
            this.dig(level, this.ahead(1.6).x, this.getY(), this.ahead(1.6).z, 14, 0.4);
         }
         if (this.age == CALLS) {
            int come = Math.min(2, 4 - this.helpers(level));
            for (int i = 0; i < come; i++) {
               double a = Math.toRadians(this.getYRot() + (i == 0 ? 60 : -60)), x = this.getX() - Math.sin(a) * 4.0, z = this.getZ() + Math.cos(a) * 4.0;
               Buried one = buried.get().create(level);
               if (one != null) {
                  one.moveTo(x, this.floorAt(x, z), z, this.getYRot(), 0.0F);
                  one.by = this;
                  level.addFreshEntity(one);
                  this.raised.removeIf(Entity::isRemoved);
                  this.raised.add(one);
                  this.dig(level, x, one.getY(), z, 40, 0.5);
               }
            }
         }
         if (this.age >= CALLS + 18) {
            this.done(12);
         }
      }

      /** In by one door and out by another. The candles over the right one burn a second before. */
      private void tomb(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.WITCH_CELEBRATE, 1.6F, 0.5F);
         }
         if (this.age < INSIDE) {
            this.dig(level, this.getX(), this.getY(), this.getZ(), 6, 0.7);
         }
         if (this.age == INSIDE) {
            this.flag(BELOW, true);
            this.sound(SoundEvents.IRON_DOOR_CLOSE, 2.0F, 0.5F);
            int near = 0;
            for (int i = 1; i < DOORS.length; i++) {
               if (this.before(i).distanceToSqr(this.position()) < this.before(near).distanceToSqr(this.position())) {
                  near = i;
               }
            }
            this.door = (near + 1 + this.random.nextInt(DOORS.length - 1)) % DOORS.length;
         }
         if (this.age == SHOWS) {
            Vec3 at = this.before(this.door);
            if (this.door < this.candles.size()) {
               this.candles.get(this.door).state(1);
            }
            level.playSound(null, at.x, at.y + 3.0, at.z, SoundEvents.FLINTANDSTEEL_USE, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.7F);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.IRON_DOOR_OPEN, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.5F);
            this.moveTo(at.x, at.y, at.z);
            this.setDeltaMovement(Vec3.ZERO);
         }
         if (this.age > SHOWS && this.age < OUT && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 40.0F);
         }
         if (this.age == OUT) {
            this.flag(BELOW, false);
            this.sound(SoundEvents.RAVAGER_ROAR, 1.2F, 1.4F);
            this.lunge(hunter == null ? 0.6 : Math.clamp(flat(this.getX(), this.getZ(), hunter) * 0.13, 0.5, 1.7), 0.22);
         }
         if (this.age == OUTBLOW) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.6F);
            this.swing(5.0, 100.0F, 0.95F);
            this.candles.forEach(c -> c.state(0));
         }
         if (this.age >= OUTBLOW + 30) {
            this.done(16);
         }
      }

      /** Down into his own, rings of earth from it, and up under whoever he is after. */
      private void own(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.comes = this.position();
            FloorProp.place(level, "acr/grave", this.getX(), this.floorAt(this.getX(), this.getZ()), this.getZ(), this.getYRot(), 1.25F, 0).passing(RINGS + 50);
            this.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.2F, 0.4F);
         }
         if (this.age == SINKS) {
            this.flag(BELOW, true);
            this.dig(level, this.getX(), this.getY(), this.getZ(), 70, 1.0);
         }
         for (int ring = 0; ring < 3; ring++) {
            int begins = RINGS - 14 + ring * 14;
            double radius = 4.0 + ring * 4.0;
            if (this.age == begins) {
               this.sound(SoundEvents.SHOVEL_FLATTEN, 2.0F, 0.5F + ring * 0.12F);
               int parts = 6 + ring * 5, gap = this.random.nextInt(parts);
               for (int i = 0; i < parts; i++) {
                  if (i == gap || i == (gap + parts / 2) % parts) {
                     continue; // two ways through every ring
                  }
                  double a = Math.PI * 2.0 * i / parts, x = this.comes.x + Math.cos(a) * radius, z = this.comes.z + Math.sin(a) * radius;
                  if (this.onGround(x, z)) {
                     this.markExactly(x, this.floorAt(x, z), z, 1.7, 22, 0.6F, EARTHEN, null);
                  }
               }
            }
         }
         if (this.age == RISES - 24 && hunter != null) {
            double x = hunter.getX(), z = hunter.getZ(), y = this.floorAt(x, z);
            if (Math.abs(y - hunter.getY()) < 6.0) {
               this.comes = new Vec3(x, y, z);
            }
            this.moveTo(this.comes.x, this.comes.y, this.comes.z);
            this.markExactly(this.comes.x, this.comes.y, this.comes.z, 3.2, 24, 1.15F, PALE, null);
            level.playSound(null, x, y, z, SoundEvents.WARDEN_DIG, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.8F);
         }
         if (this.age > RISES - 24 && this.age < RISES && this.age % 3 == 0) {
            this.dig(level, this.comes.x, this.comes.y, this.comes.z, 10, 0.9);
         }
         if (this.age == RISES) {
            this.flag(BELOW, false);
            this.dig(level, this.getX(), this.getY(), this.getZ(), 90, 1.4);
         }
         if (this.age >= RISES + 44) {
            this.done(16);
         }
      }

      // ---------------------------------------------------------------- always

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.setInvisible(false);
         if (this.flag(BELOW)) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0, Math.min(0.0, this.getDeltaMovement().y), 0.0);
         }
         this.sunk.entrySet().removeIf(e -> {
            Sunk held = e.getValue();
            if (!(level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer one) || this.tickCount >= held.until || !this.isAlive() || !Fight.fair(one) || one.position().distanceToSqr(held.at) > 16.0) {
               return true; // time is up, or a skill took them out of it
            }
            Vec3 way = held.at.subtract(one.position());
            one.setDeltaMovement(way.x * 0.6, Math.min(0.0, one.getDeltaMovement().y), way.z * 0.6);
            one.hurtMarked = true;
            return false;
         });
         if (this.names.size() > 0 && this.act() != GRAVE && this.tickCount % 10 == 0 && this.tickCount > this.ready[GRAVE - FIRST] - 200 + POINTS + OPENS + 50) {
            this.forget();
         }
         int act = this.act();
         if (this.phase() >= 2 && (act == REST || act == SPADE)) {
            for (int i = 0; i < LARGE.length; i++) {
               Vec3 at = this.spot(LARGE[i]);
               if (this.tickCount >= this.filled[i] && Math.abs(this.getX() - at.x) < 1.5 && Math.abs(this.getZ() - at.z) < 2.2) {
                  // one that fits
                  this.filled[i] = this.tickCount + 700;
                  this.getNavigation().stop();
                  this.setDeltaMovement(Vec3.ZERO);
                  this.moveTo(at.x, at.y, at.z);
                  this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
                  this.dig(level, at.x, at.y, at.z, 80, 1.2);
                  this.act(FELL);
                  return;
               }
            }
         }
         if (act != SLEEP && this.tickCount % 3 == 0 && !this.flag(BELOW)) {
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 4.6, this.getZ(), 1, 0.4, 0.1, 0.4, 0.005);
         }
      }

      @Override
      protected void turning(ServerLevel level, int phase) {
         this.getNavigation().stop();
         if (this.age == 1) {
            this.flag(BELOW, false);
            this.clearFloor();
            this.sunk.clear();
            this.sound(SoundEvents.WARDEN_DIG, 2.0F, 0.7F);
         }
         if (this.age < 50 && this.age % 8 == 0) {
            this.sound(SoundEvents.SHOVEL_FLATTEN, 1.8F, 0.5F);
            this.dig(level, this.ahead(1.8).x, this.getY(), this.ahead(1.8).z, 26, 0.6);
         }
         if (this.age == 52) {
            FloorProp.place(level, "acr/stone", this.ahead(2.6).x, this.floorAt(this.ahead(2.6).x, this.ahead(2.6).z), this.ahead(2.6).z, this.getYRot() + 180.0F, 1.2F, 0).passing(120);
            this.sound(SoundEvents.BELL_BLOCK, 2.4F, 0.4F);
            for (ServerPlayer one : this.hunters(7.0)) {
               Fight.throwBack(one, this.getX(), this.getZ(), 5.0, 0.4);
            }
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (this.dead && this.level() instanceof ServerLevel level) {
            this.sunk.clear();
            this.forget();
            this.candles.forEach(c -> c.state(1));
         }
      }
   }

   /** One who climbs out for him. Falls to any real blow, and goes when he goes. */
   public static final class Buried extends FloorMob {
      static final int CLAW = FIRST;
      Lord by;
      private int alone;

      public Buried(EntityType<? extends Buried> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "buried";
      }

      @Override
      protected double senses() {
         return 48.0;
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.by == null || !this.by.isAlive() || this.by.isRemoved()) {
            if (++this.alone > 10 && this.isAlive()) {
               level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), this.getX(), this.getY() + 0.6, this.getZ(), 30, 0.3, 0.6, 0.3, 0.1);
               this.discard();
            }
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.stalk(hunter, 1.6, 1.0);
         if (this.gap <= 0 && distance < 2.2) {
            this.act(CLAW);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.age == 2) {
            this.sound(SoundEvents.SKELETON_AMBIENT, 1.0F, 0.6F);
         }
         if (this.age == 16) {
            this.swing(2.4, 80.0F, 1.0F);
         }
         if (this.age >= 32) {
            this.done(24);
         }
      }
   }
}
