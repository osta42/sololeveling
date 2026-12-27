package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One evening on the Long Odds: the dealt cards and who breaks them, the two piles, cards in flight, chip towers, the closing (docs/gates/b7-long-odds.md, 2 and 8). */
final class GateB7Table {
   private static final Map<GateStage, GateB7Table> ALL = new WeakHashMap<>();
   static final int BOOT = 0, WHEEL = 1, EYE = 2, COIN = 3;
   static final String[] CARDS = {"boot", "wheel", "eye", "coin"};
   private static final int[] LIGHT = {0xF6F2EA, 0xFF4A38, 0x58B4FF, 0xFFB02E};
   /** Warnings; the house's money. */
   static final int VIOLET = 0xC890FF, GOLD = 0xFFD894;
   /** Ticks from a card to its rule; how long one lies. */
   static final int GRACE = 40, LASTS = 640;
   /** The Boot: how far is moving, when the ring begins to close, when it has. */
   static final double STEP = 1.3;
   static final int CLOSES = 20, STOOD = 50;
   /** The Wheel, in ticks of its round: the ball runs, the colour lights up, the bell. */
   static final int ROUND = 180, RUNS = 74, LIT = 124, BELL = 174;
   static final float PRICE = 0.5F;

   final GateStage stage;
   final GateB7Place place;
   FloorProp hall, grille, till, boat, piano;
   private FloorProp paddle, shore, left, right, theirs, ours, red, black, ball, leaving;
   private int house, yours, first = -1, second = -1, live, dealt = -LASTS, round, lit = -1, colour;
   /** The house's pile is full: he may collect. */
   boolean collect;
   /** The last blow through {@link #blow} was parried. */
   boolean parried;
   private boolean found;
   private final List<Integer> pack = new ArrayList<>();
   private final Map<UUID, Integer> free = new HashMap<>(), paidAt = new HashMap<>();
   private final Map<UUID, double[]> stood = new HashMap<>();
   private int hePaid = -1000;
   // the coin: with a hunter, or with him if null
   private UUID holder;
   private boolean coin;
   private int fuse, passed, next;
   private final Map<FloorMob, Integer> busy = new HashMap<>();
   private final List<Shot> shots = new ArrayList<>();
   private final List<Tower> towers = new ArrayList<>();

   GateB7Table(GateStage stage) {
      this.stage = stage;
      this.place = GateB7Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateB7Table of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- what stands about

   /** Two places by the hall's north wall: the great card at 20 degrees, the pile at 47. */
   private FloorProp north(String shape, double degrees, double r, int state) {
      double a = Math.toRadians(degrees), x = Math.sin(a) * r, z = GateB7Place.CZ - Math.cos(a) * r;
      return this.stage.prop(shape, x, 0, z, yaw(-x, GateB7Place.CZ - z), state);
   }

   void furnish() {
      GateStage s = this.stage;
      this.hall = s.prop("hall", 0, 0, 0, 0, s.arrangement);
      this.paddle = s.prop("paddle", 0, GateB7Place.AXLE, GateB7Place.WZ, 0, 1);
      this.shore = s.prop("shore", 0, 0, 0, 0, s.arrangement * 10);
      for (double[] t : this.place.tables) {
         s.prop("table", t[0], 0, t[1], (float)(t[0] * 31 + t[1] * 17), 0);
      }
      int i = 0;
      for (double[] m : this.place.machines) {
         s.prop("machine", m[0], 0, m[1], (float)m[2], ++i);
      }
      this.piano = s.prop("piano", this.place.side * 15.4, 0, 20, 90 * this.place.side, 1);
      s.prop("chandelier", 0, 13, 13.5, 0, 0);
      s.prop("chandelier", 0, 13, -8.5, 40, 0);
      this.left = this.north("card", -20, 16.1, 0);
      this.right = this.north("card", 20, 16.1, 0);
      this.theirs = this.north("chips", -47, 15.2, 0);
      this.ours = this.north("chips", 47, 15.2, 10);
      this.red = s.prop("red", 0, 0, GateB7Place.CZ, 0, 0);
      this.black = s.prop("black", 0, 0, GateB7Place.CZ, 0, 0);
      this.ball = s.prop("ball", 0, 0, GateB7Place.CZ, 0, 0);
      double side = -this.place.side;
      this.boat = s.prop("lifeboat", side * 24.4, 7.6, 10, side > 0 ? 0 : 180, 0, 2.6F, 2.2F, (prop, hunter) -> this.leave(hunter));
   }

   /** Somebody meant to leave. */
   private void leave(ServerPlayer hunter) {
      if (this.found || this.stage.won) {
         return;
      }
      this.found = true;
      this.boat.state(1);
      this.stage.sound(SoundEvents.FLINTANDSTEEL_USE, -this.place.side * 24.4, 9, 10, 1.2F, 0.9F);
      this.stage.sound(SoundEvents.LANTERN_PLACE, -this.place.side * 24.4, 9, 10, 1.6F, 0.8F);
      Fx.motes(this.stage.level, this.boat.getX(), this.boat.getY() + 1.6, this.boat.getZ(), 14, 0.4, 0.04, GOLD);
      this.stage.say("boat");
      this.stage.find(hunter);
   }

   /** The brass grille before the hall falls shut. */
   void shut() {
      double[] d = this.place.door();
      this.grille = this.stage.prop("grille", d[0], 0, d[1], d[3] > 0 ? 90 : 0, 0);
      this.bar(true);
   }

   private void bar(boolean shut) {
      double[] d = this.place.door();
      for (int k = -2; k <= 2; k++) {
         for (int y = 0; y <= 6; y++) {
            BlockPos at = this.stage.middle.offset((int)(d[0] + (d[2] > 0 ? k : 0)), y, (int)(d[1] + (d[3] > 0 ? k : 0)));
            if (shut ? this.stage.level.getBlockState(at).isAir() : this.stage.level.getBlockState(at).is(Blocks.BARRIER)) {
               this.stage.level.setBlock(at, (shut ? Blocks.BARRIER : Blocks.AIR).defaultBlockState(), 2);
            }
         }
      }
   }

   void letThrough() {
      if (this.grille != null && this.grille.state() == 0) {
         double[] d = this.place.door();
         this.grille.state(1);
         this.stage.sound(SoundEvents.CHAIN_BREAK, d[0], 2, d[1], 3.0F, 0.6F);
         this.stage.sound(SoundEvents.IRON_DOOR_OPEN, d[0], 2, d[1], 3.0F, 0.6F);
         this.stage.sound(SoundEvents.BELL_BLOCK, d[0], 2, d[1], 3.0F, 1.2F);
         this.stage.after(16, () -> this.bar(false));
      }
   }

   // ---------------------------------------------------------------- whose turn it is

   /** One more than there are hunters may begin something at a time. */
   boolean may(FloorMob mob, int ticks) {
      this.busy.entrySet().removeIf(e -> e.getValue() <= this.stage.age || !e.getKey().isAlive());
      if (this.busy.containsKey(mob) || this.busy.size() > this.stage.party) {
         return false;
      }
      this.busy.put(mob, this.stage.age + ticks);
      return true;
   }

   // ---------------------------------------------------------------- the cards

   GateB7Croupier he() {
      return this.stage.lord() instanceof GateB7Croupier he && he.isAlive() ? he : null;
   }

   boolean plays(int card) {
      return (this.first == card || this.second == card) && this.stage.age >= this.live;
   }

   int first() {
      return this.first;
   }

   int second() {
      return this.second;
   }

   boolean due() {
      return this.stage.age - this.dealt >= LASTS;
   }

   /** He turns up one card, or two. None comes twice before all have been seen; the Wheel only in the hall. */
   void deal(boolean two, boolean inHall) {
      this.endCard();
      this.first = this.draw(-1, inHall);
      this.second = two ? this.draw(this.first, inHall) : -1;
      this.dealt = this.stage.age;
      this.live = this.stage.age + GRACE;
      this.left.state(this.first + 1);
      this.right.state((two ? this.second : this.first) + 1);
      Component line = Component.translatable("gateb7." + CARDS[this.first]).withColor(LIGHT[this.first]);
      if (two) {
         line = Component.empty().append(line).append("  ").append(Component.translatable("gateb7." + CARDS[this.second]).withColor(LIGHT[this.second]));
      }
      for (ServerPlayer player : this.stage.everyone()) {
         player.displayClientMessage(line, true);
      }
      GateB7Croupier he = this.he();
      if (he != null) {
         he.shows(this.first, this.second);
         this.stage.level.playSound(null, he.getX(), he.getY() + 4, he.getZ(), SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.HOSTILE, 4.0F, 0.6F);
         this.stage.level.playSound(null, he.getX(), he.getY() + 4, he.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.7F + 0.15F * this.first);
      }
   }

   private int draw(int not, boolean inHall) {
      for (int again = 0; again < 2; again++) {
         for (Iterator<Integer> it = this.pack.iterator(); it.hasNext();) {
            int card = it.next();
            if (card != not && (inHall || card != WHEEL)) {
               it.remove();
               return card;
            }
         }
         this.pack.clear();
         this.pack.addAll(List.of(BOOT, WHEEL, EYE, COIN));
         Collections.shuffle(this.pack, new java.util.Random(this.stage.level.random.nextLong()));
         if (this.dealt < 0) {
            // the first card of all is one of the two plain ones
            this.pack.remove((Integer)BOOT);
            this.pack.add(0, BOOT);
         }
      }
      return not == BOOT ? EYE : BOOT;
   }

   private void endCard() {
      this.stood.clear();
      this.coin = false;
      this.holder = null;
      this.next = 0;
      this.round = 0;
      if (this.lit >= 0) {
         this.dark();
      }
      GateB7Croupier he = this.he();
      if (he != null) {
         he.coin(false);
      }
   }

   private void dark() {
      this.lit = -1;
      this.red.state(0);
      this.black.state(0);
      this.ball.state(0);
   }

   /** All cards back into the pack: he is broke, or he is no more. */
   void lift() {
      this.endCard();
      this.first = this.second = -1;
      this.left.state(0);
      this.right.state(0);
      if (this.he() != null) {
         this.he().shows(-1, -1);
      }
   }

   /** Whether this place in the hall is on the colour that is lit now: the green round it is lit with either. */
   boolean litAt(double worldX, double worldZ) {
      double x = this.stage.x(worldX), z = this.stage.z(worldZ);
      int here = GateB7Place.colour(x, z);
      return this.lit >= 0 && GateB7Place.hall(x, z) && (here < 0 || here == this.lit);
   }

   /** The colour the bell will ring for, or -1. */
   int lit() {
      return this.lit;
   }

   private void warn(ServerPlayer player, int card) {
      player.displayClientMessage(Component.translatable("gateb7." + CARDS[card] + "_now").withColor(LIGHT[card]), true);
   }

   /** A hunter has broken this card. The first time is free; it never costs more than some health, and never the last of it. */
   void pays(ServerPlayer player, int card) {
      GateB7Croupier he = this.he();
      if (he == null || this.stage.won || !Fight.fair(player) || this.stage.age - this.paidAt.getOrDefault(player.getUUID(), -1000) < 60) {
         return;
      }
      this.paidAt.put(player.getUUID(), this.stage.age);
      var at = player.position();
      int seen = this.free.getOrDefault(player.getUUID(), 0);
      if ((seen & 1 << card) == 0) {
         this.free.put(player.getUUID(), seen | 1 << card);
         this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.BELL_BLOCK, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 1.6F);
         player.displayClientMessage(Component.translatable("gateb7.free", Component.translatable("gateb7." + CARDS[card])).withColor(LIGHT[card]), true);
         return;
      }
      float most = player.getHealth() - 2.0F;
      if (most > 0) {
         Fight.hurt(player, Fight.area(he), Math.min(most, he.power(PRICE)));
      }
      Fx.shards(this.stage.level, at.x, at.y + 1, at.z, 16, 0.5, 0.3, VIOLET);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
      if (!this.collect) {
         this.house++;
         this.theirs.state(Math.min(this.house, 7));
         if (this.house >= this.full(true)) {
            this.collect = true;
         }
      }
      this.score();
   }

   private int full(boolean ofHouse) {
      GateB7Croupier he = this.he();
      int three = he != null && he.phase() >= 3 ? 2 : 3;
      return ofHouse ? three + this.stage.party - 1 : three;
   }

   private void score() {
      for (ServerPlayer player : this.stage.everyone()) {
         player.displayClientMessage(Component.translatable("gateb7.score", this.house, this.yours), true);
      }
   }

   /** The rule has caught him. True if he pays for it now. */
   boolean hePays(boolean anyway) {
      GateB7Croupier he = this.he();
      if (he == null || this.stage.won || !anyway && this.stage.age - this.hePaid < 100) {
         return false;
      }
      this.hePaid = this.stage.age;
      this.yours++;
      Vec3 at = he.position();
      Fx.shards(this.stage.level, at.x, at.y + 3.5, at.z, 40, 1.0, 0.5, VIOLET);
      Fx.motes(this.stage.level, at.x, at.y + 3, at.z, 24, 0.8, 0.1, GOLD);
      this.stage.level.playSound(null, at.x, at.y + 3, at.z, SoundEvents.PLAYER_LEVELUP, net.minecraft.sounds.SoundSource.HOSTILE, 1.2F, 1.4F);
      this.stage.level.playSound(null, at.x, at.y + 3, at.z, SoundEvents.CHAIN_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 1.2F);
      if (this.yours >= this.full(false)) {
         this.yours = 0;
         this.ours.state(10 + 9);
         this.stage.after(110, () -> this.ours.state(10 + this.yours));
         this.stage.say("broke");
         this.lift();
         // the next card comes when he is up again
         this.dealt = this.stage.age - LASTS + 130;
         he.broke();
      } else {
         this.ours.state(10 + this.yours);
         this.stage.say("pays");
         this.stage.after(30, this::score);
         he.owes();
      }
      return true;
   }

   /** The house has collected. */
   void collected() {
      this.collect = false;
      this.house = 0;
      this.theirs.state(0);
   }

   // ---------------------------------------------------------------- a blow of the house

   /** A blow that may come from behind: from where, how hard, and whether a weapon turns it aside. */
   boolean blow(DeepBoss by, ServerPlayer player, float power, Vec3 from, boolean parry, double back) {
      this.parried = false;
      boolean hit = Fight.hurt(player, parry ? by.damageSources().mobAttack(by) : Fight.area(by), by.power(power));
      if (!hit) {
         return false;
      }
      if (back > 0) {
         Fight.throwBack(player, from.x, from.z, back, 0.34);
      }
      double to = Math.toDegrees(Mth.atan2(from.z - player.getZ(), from.x - player.getX())) - 90;
      if (this.plays(EYE) && Math.abs(Mth.wrapDegrees(to - player.getYRot())) > 100) {
         this.pays(player, EYE);
      }
      if (by == this.he() && this.coin && this.holder == null && this.stage.age - this.passed > 20) {
         this.pass(player);
      }
      return true;
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      this.fly();
      this.stand();
      if (this.piano != null && this.piano.state() == 1) {
         this.tune();
      }
      if (this.stage.won) {
         return;
      }
      GateB7Croupier he = this.he();
      if (he == null || he.act() == GateLord.TURN || he.act() == GateB7Croupier.LADY || he.act() == GateB7Croupier.COLLECT) {
         // one thing at a time: the rules rest while he does something of his own to the whole table
         this.stood.clear();
         if (this.lit >= 0) {
            this.dark();
            this.round = 0;
         }
         return;
      }
      if (this.plays(BOOT)) {
         this.boot();
      }
      if (this.plays(WHEEL)) {
         this.wheel(he);
      }
      if (this.plays(COIN)) {
         this.coin(he);
      }
   }

   private void boot() {
      for (ServerPlayer player : this.stage.hunters()) {
         double[] at = this.stood.computeIfAbsent(player.getUUID(), id -> new double[] {player.getX(), player.getZ(), 0});
         if (Math.hypot(player.getX() - at[0], player.getZ() - at[1]) > STEP || Holds.held(player)) {
            at[0] = player.getX();
            at[1] = player.getZ();
            at[2] = 0;
            continue;
         }
         int t = (int)++at[2];
         if (t == CLOSES + 6) {
            this.warn(player, BOOT);
         }
         if (t >= CLOSES && t % 2 == 0) {
            DeepBoss.circle(this.stage.level, at[0], player.getY() + 0.12, at[1], STEP * (1.15 - 0.95 * (t - CLOSES) / (STOOD - CLOSES)), t > 38 ? VIOLET : LIGHT[BOOT], 18);
         }
         if (t >= CLOSES && t % 8 == 0) {
            this.stage.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WOODEN_BUTTON_CLICK_ON, net.minecraft.sounds.SoundSource.HOSTILE, 0.9F, 0.8F + t * 0.016F);
         }
         if (t >= STOOD) {
            at[2] = 0;
            this.pays(player, BOOT);
         }
      }
   }

   private void wheel(GateB7Croupier he) {
      int t = this.round++ % ROUND;
      if (t == RUNS) {
         this.colour = this.stage.level.random.nextInt(2);
         this.ball.state(1 + this.colour);
      }
      if (t >= RUNS && t < LIT && (t - RUNS) % (3 + (t - RUNS) / 8) == 0) {
         this.stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 0, 1, GateB7Place.CZ, 2.4F, 1.6F - (t - RUNS) * 0.012F);
      }
      if (t == LIT) {
         this.lit = this.colour;
         (this.lit == 0 ? this.red : this.black).state(1);
         this.stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, 1, GateB7Place.CZ, 3.0F, this.lit == 0 ? 1.4F : 0.8F);
         for (ServerPlayer player : this.stage.hunters()) {
            if (this.litAt(player.getX(), player.getZ())) {
               this.warn(player, WHEEL);
            }
         }
      }
      if (t > LIT && t < BELL && (t - LIT) % 10 == 0) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0, 1, GateB7Place.CZ, 2.4F, 1.0F + (t - LIT) * 0.012F);
      }
      if (t == BELL && this.lit >= 0) {
         this.stage.sound(SoundEvents.BELL_BLOCK, 0, 3, GateB7Place.CZ, 4.0F, 1.0F);
         for (ServerPlayer player : this.stage.hunters()) {
            if (this.litAt(player.getX(), player.getZ())) {
               this.pays(player, WHEEL);
            }
         }
         boolean him = this.litAt(he.getX(), he.getZ());
         this.dark();
         if (him) {
            this.hePays(false);
         }
      }
   }

   // ---------------------------------------------------------------- the coin

   private ServerPlayer holder() {
      for (ServerPlayer player : this.stage.hunters()) {
         if (player.getUUID().equals(this.holder)) {
            return player;
         }
      }
      return null;
   }

   private void pass(ServerPlayer to) {
      this.holder = to == null ? null : to.getUUID();
      this.passed = this.stage.age;
      GateB7Croupier he = this.he();
      if (he != null) {
         he.coin(to == null);
         Vec3 at = to == null ? he.position().add(0, 6, 0) : to.position().add(0, 2.2, 0);
         Fx.shards(this.stage.level, at.x, at.y, at.z, 14, 0.3, 0.3, LIGHT[COIN]);
         this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.EXPERIENCE_ORB_PICKUP, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, to == null ? 1.4F : 0.7F);
      }
      if (to != null) {
         this.warn(to, COIN);
      }
   }

   /** A hunter has struck him: with the coin in hand, it is his now. */
   void struck(ServerPlayer by) {
      if (this.coin && this.plays(COIN) && by.getUUID().equals(this.holder) && this.stage.age - this.passed > 20) {
         this.pass(null);
      }
   }

   /** Whether he has it: then he is in a hurry. */
   boolean hot() {
      return this.coin && this.holder == null;
   }

   private void coin(GateB7Croupier he) {
      if (!this.coin) {
         if (this.next-- <= 0 && he.hunted() instanceof ServerPlayer hunter && Fight.fair(hunter)) {
            this.coin = true;
            this.fuse = 150 + this.stage.level.random.nextInt(50);
            this.pass(hunter);
         }
         return;
      }
      ServerPlayer hunter = this.holder();
      if (this.holder != null && hunter == null) {
         // fallen or gone: it lies nowhere, it goes to him
         this.pass(null);
      }
      Vec3 at = hunter == null ? he.position().add(0, 6.6, 0) : hunter.position().add(0, 2.5, 0);
      if (hunter != null && this.stage.age % 2 == 0) {
         double a = this.stage.age * 0.35;
         this.stage.level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(LIGHT[COIN]).toVector3f(), 1.2F), at.x + Math.cos(a) * 0.28, at.y, at.z + Math.sin(a) * 0.28, 2, 0.02, 0.02, 0.02, 0);
         this.stage.level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y + 0.1, at.z, 1, 0.08, 0.04, 0.08, 0.004);
      }
      int beat = Math.max(3, this.fuse / 8);
      if (this.stage.age % beat == 0) {
         this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_HAT.value(), net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, this.fuse < 50 ? 1.8F : 1.2F);
      }
      if (--this.fuse > 0) {
         return;
      }
      this.coin = false;
      this.next = 90;
      he.coin(false);
      this.stage.level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0, 0, 0, 0);
      Fx.shards(this.stage.level, at.x, at.y, at.z, 24, 0.5, 0.5, LIGHT[COIN]);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.FIREWORK_ROCKET_BLAST, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.8F);
      if (hunter != null) {
         this.pays(hunter, COIN);
      } else {
         this.hePays(false);
      }
   }

   // ---------------------------------------------------------------- cards in flight

   /** Blocks a tick; ticks one sticks before it comes back; how long it flies home. */
   static final double SPEED = 0.85;
   static final int STICKS = 30;

   private static final class Shot {
      DeepBoss by;
      Vec3 from, way;
      double len;
      int age;
      float power;
      boolean back;
      FloorProp prop;
      final Set<UUID> hit = new HashSet<>();
   }

   /** For the art: how far out a card is, so many ticks after it was thrown. */
   static double out(double len, boolean back, double t) {
      double there = len / SPEED;
      return !back || t <= there + STICKS ? Math.min(len, t * SPEED) : Math.max(0, len - (t - there - STICKS) * SPEED);
   }

   /** Throws a card along where yaw and pitch look; one of the Croupier's comes back the way it went. */
   void throwCard(DeepBoss by, Vec3 from, float yaw, float pitch, double reach, float power, boolean back) {
      Shot s = new Shot();
      s.by = by;
      s.from = from;
      s.way = Vec3.directionFromRotation(pitch, yaw);
      s.power = power;
      s.back = back;
      Vec3 to = from.add(s.way.scale(reach));
      s.len = Math.max(1, this.stage.level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, by)).getLocation().distanceTo(from));
      s.prop = this.stage.prop("thrown", this.stage.x(from.x), this.stage.y(from.y), this.stage.z(from.z), yaw, state(s.len, pitch, back));
      s.prop.passing((int)(s.len / SPEED * (back ? 2 : 1)) + (back ? STICKS : 0) + 3);
      this.shots.add(s);
   }

   /** A card's way in one number: how far, how steep, whether it comes back. */
   private static int state(double len, float pitch, boolean back) {
      return (back ? 1_000_000 : 0) + (Math.round(pitch) + 90) * 1000 + (int)Math.min(999, Math.round(len * 10));
   }

   private void fly() {
      for (Iterator<Shot> it = this.shots.iterator(); it.hasNext();) {
         Shot s = it.next();
         s.age++;
         double was = out(s.len, s.back, s.age - 1), now = out(s.len, s.back, s.age);
         boolean home = s.back && s.age > s.len / SPEED + STICKS;
         if (!s.by.isAlive() || s.prop.isRemoved() || !s.back && now >= s.len || home && now <= 0) {
            s.prop.discard();
            it.remove();
            continue;
         }
         if (home && was >= s.len - 0.01) {
            s.hit.clear();
            this.stage.level.playSound(null, s.prop.getX() + s.way.x * s.len, s.prop.getY(), s.prop.getZ() + s.way.z * s.len, SoundEvents.TRIDENT_RETURN, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.6F);
         } else if (s.back && !home && s.age > s.len / SPEED + STICKS - 12 && s.age % 3 == 0) {
            // it trembles before it comes
            Vec3 at = s.from.add(s.way.scale(s.len - 0.3));
            Fx.motes(this.stage.level, at.x, at.y, at.z, 2, 0.1, 0.02, VIOLET);
         }
         if (was == now) {
            continue;
         }
         Vec3 a = s.from.add(s.way.scale(was)), b = s.from.add(s.way.scale(now));
         for (ServerPlayer player : this.stage.hunters()) {
            AABB body = player.getBoundingBox().inflate(0.35, 0.2, 0.35);
            if (!s.hit.contains(player.getUUID()) && (body.contains(a) || body.clip(a, b).isPresent()) && s.hit.add(player.getUUID())) {
               Vec3 came = player.position().add(s.way.scale(home ? 4 : -4));
               this.blow(s.by, player, s.power, came, true, 1.2);
               if (this.parried) {
                  // turned aside it stays away
                  s.prop.discard();
                  Fx.shards(this.stage.level, b.x, b.y, b.z, 8, 0.2, 0.3, 0xF2EAD8);
                  break;
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- towers of chips

   static final int STANDS = 280;

   static final class Tower {
      final Vec3 at;
      int left = STANDS;
      final FloorProp prop;
      final List<BlockPos> laid = new ArrayList<>();

      Tower(Vec3 at, FloorProp prop) {
         this.at = at;
         this.prop = prop;
      }
   }

   /** One comes down here after so many ticks: the art lets it fall, the caller marks the place. */
   FloorProp falling(double x, double y, double z) {
      return this.stage.prop("tower", this.stage.x(x), this.stage.y(y), this.stage.z(z), this.stage.level.random.nextInt(360), 0);
   }

   /** It is down, and stands. */
   void raise(FloorProp prop) {
      Tower t = new Tower(prop.position(), prop);
      prop.state(1);
      this.towers.add(t);
      this.stage.level.playSound(null, t.at.x, t.at.y, t.at.z, SoundEvents.CHAIN_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.5F);
      this.stage.level.playSound(null, t.at.x, t.at.y, t.at.z, SoundEvents.DEEPSLATE_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.8F);
      this.stage.after(4, () -> {
         if (!this.towers.contains(t)) {
            return;
         }
         BlockPos foot = BlockPos.containing(t.at.x, t.at.y + 0.2, t.at.z);
         for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
               for (int y = 0; y < 4; y++) {
                  BlockPos p = foot.offset(x, y, z);
                  if (Math.hypot(p.getX() + 0.5 - t.at.x, p.getZ() + 0.5 - t.at.z) < 1.1 && this.stage.level.getBlockState(p).isAir() && this.stage.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(p)).isEmpty()) {
                     this.stage.level.setBlock(p, Blocks.BARRIER.defaultBlockState(), 2);
                     t.laid.add(p);
                  }
               }
            }
         }
      });
   }

   private void stand() {
      for (Tower t : List.copyOf(this.towers)) {
         if (--t.left <= 0) {
            this.topple(t);
         }
      }
   }

   /** The tower that stands within this distance of a place, on the way there, or null. */
   Tower tower(Vec3 at, Vec3 way, double reach) {
      for (Tower t : this.towers) {
         double x = t.at.x - at.x, z = t.at.z - at.z, d = Math.hypot(x, z);
         if (t.left < STANDS - 6 && d < reach && Math.abs(t.at.y - at.y) < 3 && (x * way.x + z * way.z) / Math.max(0.01, d * way.horizontalDistance()) > 0.55) {
            return t;
         }
      }
      return null;
   }

   void topple(Tower t) {
      if (!this.towers.remove(t)) {
         return;
      }
      for (BlockPos p : t.laid) {
         if (this.stage.level.getBlockState(p).is(Blocks.BARRIER)) {
            this.stage.level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
         }
      }
      t.prop.state(2);
      t.prop.passing(34);
      this.stage.level.playSound(null, t.at.x, t.at.y, t.at.z, SoundEvents.CHAIN_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.4F, 0.7F);
   }

   void clear() {
      List.copyOf(this.towers).forEach(this::topple);
      this.shots.forEach(s -> s.prop.discard());
      this.shots.clear();
   }

   // ---------------------------------------------------------------- find the lady

   /** Ticks before the first change of places, of each change, of the pause after it, and how many. */
   static final int FOLDS = 14, SWAP = 17, PAUSE = 5, SWAPS = 4, SHUFFLED = FOLDS + SWAPS * (SWAP + PAUSE), APART = 5;

   /** Where one of the three cards is so many ticks after he folded up, from the hall's middle. The seed, 0 to 80, says who changes with whom. */
   static double[] cup(int seed, int card, double t) {
      int slot = card;
      for (int i = 0, s = seed; i < SWAPS; i++, s /= 3) {
         int pair = s % 3, a = pair == 1 ? 1 : 0, b = pair == 0 ? 1 : 2;
         double q = (t - FOLDS - i * (SWAP + PAUSE)) / SWAP;
         if (q <= 0) {
            break;
         }
         if (slot != a && slot != b) {
            continue;
         }
         int to = slot == a ? b : a;
         if (q < 1) {
            q = q * q * (3 - 2 * q);
            double mid = ((slot + to) / 2.0 - 1) * APART, half = (slot - to) / 2.0 * APART;
            return new double[] {mid + half * Math.cos(Math.PI * q), Math.sin(Math.PI * q) * Math.abs(half) * (slot < to ? 1 : -1)};
         }
         slot = to;
      }
      return new double[] {(slot - 1) * APART, 0};
   }

   // ---------------------------------------------------------------- the piano

   /** A tune of the boat's own, sixteen bars of four: semitones over the lowest note, -1 a rest. The left hand under it. */
   private static final int[] TUNE = {12, -1, 15, 17, 19, -1, 17, 15, 12, -1, 10, 12, 15, -1, -1, 12, 17, -1, 20, 19, 17, -1, 15, 12, 14, -1, 11, 14, 17, -1, -1, 14,
      12, -1, 15, 17, 19, -1, 24, 22, 20, -1, 17, 20, 19, -1, 15, 12, 14, 15, 17, -1, 19, 17, 14, 11, 12, -1, 7, -1, 12, -1, -1, -1};
   private static final int[] LEFT = {0, 7, 0, 7, 5, 12, 7, 11, 0, 7, 8, 5, 7, 11, 0, 0};

   private void tune() {
      int t = this.stage.age;
      double x = this.piano.getX(), y = this.piano.getY() + 1, z = this.piano.getZ();
      if (t % 5 != 0) {
         return;
      }
      int i = t / 5 % 96;
      if (i < TUNE.length && TUNE[i] >= 0) {
         // a little out of tune, and every key always in the same way
         this.stage.level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_HARP.value(), net.minecraft.sounds.SoundSource.AMBIENT, 1.3F, note(TUNE[i]) * (1 + ((TUNE[i] * 7) % 5 - 2) * 0.006F));
      }
      if (i < TUNE.length && i % 4 == 0) {
         this.stage.level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_BASS.value(), net.minecraft.sounds.SoundSource.AMBIENT, 1.0F, note(LEFT[i / 4] + 6));
      }
   }

   private static float note(int n) {
      return (float)Math.pow(2, (n - 12) / 12.0);
   }

   // ---------------------------------------------------------------- the house closes

   void ending(int t) {
      GateStage s = this.stage;
      if (t == 0) {
         this.clear();
         this.lift();
         if (this.grille != null) {
            this.letThrough();
         }
         s.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 0, 4, GateB7Place.CZ, 3.0F, 0.7F);
      }
      if (t == 20 || t == 27 || t == 36) {
         s.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 0, 4, GateB7Place.CZ, 3.0F, 1.1F - t * 0.01F);
      }
      if (t == 60 || t == 66) {
         s.sound(SoundEvents.BELL_BLOCK, 0, 6, 0, 6.0F, 0.9F);
      }
      if (t == 60) {
         s.say("closed");
      }
      if (t == GateB7.LAMPS) {
         s.mood(GateB7.CLOSING);
         this.paddle.state(2);
         this.shore.state(s.arrangement * 10 + 1);
         if (this.found) {
            this.boat.state(2);
         }
      }
      if (t > GateB7.LAMPS && t < GateB7.LAMPS + 104 && (t - GateB7.LAMPS) % 9 == 0) {
         // from the stern to the bow, a row at a time
         double z = 26 - (t - GateB7.LAMPS) * 0.8;
         s.sound(SoundEvents.LEVER_CLICK, 0, 6, z, 4.0F, 0.6F);
         s.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 6, z, 4.0F, 0.7F);
      }
      if (t == 130 && this.piano != null) {
         this.piano.state(0);
         s.sound(SoundEvents.NOTE_BLOCK_HARP.value(), this.place.side * 15.4, 1, 20, 3.0F, 0.5F);
      }
      if (t == GateB7.LAMPS + 150) {
         s.sound(SoundEvents.WOOD_PLACE, 0, -2, 0, 6.0F, 0.5F);
         s.sound(SoundEvents.BARREL_CLOSE, 0, -2, 0, 6.0F, 0.5F);
      }
      if (t == GateB7.LAMPS + 160) {
         this.leaving = s.prop("leaving", 0, 0, GateB7Place.CZ, this.place.side > 0 ? 0 : 180, 0);
      }
      if (t > 230 && t % 24 == 0) {
         s.sound(SoundEvents.PARROT_AMBIENT, s.level.random.nextInt(60) - 30, 12, s.level.random.nextInt(60) - 40, 2.2F, 1.5F + 0.4F * s.level.random.nextFloat());
      }
   }
}
