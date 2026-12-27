package com.hollowcrown;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One place in a file of its own (docs/overhaul/wasteland/HOW-TO-ADD.md): a class {@code WasteSite<Name>} with a
 * constructor that takes nothing. Its middle, reach and ids are in {@link Places#PLAN}, its words in
 * {@code assets/waste_<name>/lang/en_us.json}.
 *
 * <p>dx, dz are blocks east and south of its middle. {@link #ground} is asked while land is made, on many threads and
 * without a world: the same numbers must always give the same answer. {@link #build} runs once, then every chunk takes
 * its part.
 */
abstract class WasteSite {
   /** One company: whether it stands in a chamber below (then it wakes for a hunter who is down there, not on the roof), and who. */
   record Guards(boolean below, WasteHostiles.Who... mobs) {
   }

   final Places.Area area;
   final String name;
   final int x, z, reach;
   private double level = Double.NaN;

   protected WasteSite(String name) {
      Places.Row row = Places.row(name);
      this.area = row.area();
      this.name = name;
      this.x = row.x();
      this.z = row.z();
      this.reach = row.reach();
   }

   /** How big it is in the traveller's eye. */
   Waste.Rank rank() {
      return Waste.Rank.MEDIUM;
   }

   /** What the System calls it before it is seen: a word of {@code kind.hollow_crown.*}. */
   String kind() {
      return this.lord() != null ? "lord" : this.rank().name().toLowerCase(java.util.Locale.ROOT);
   }

   /**
    * In the ash: true holds the land's own dunes and ridges level here before {@link #ground} is asked (it comes back over as
    * many blocks again as the place reaches), false leaves them. Means nothing elsewhere.
    */
   boolean held() {
      return true;
   }

   /** The height the ground should have here, where the land would have {@code land}. Asked beyond the reach too, as far as {@link #blend}. */
   double ground(double dx, double dz, double land) {
      return land;
   }

   /** In the valley and the wood: how many blocks beyond its reach stay free of trees. Within the reach they always do. */
   int clearing() {
      return 0;
   }

   /** Over how many blocks beyond its reach the ground goes back to the land. The deeper or higher it is at its edge, the more. */
   double blend() {
      return Math.max(16, this.reach);
   }

   /** The land's height at the middle before anything shaped it: what {@link #ground} can count from. */
   final double middle() {
      if (Double.isNaN(this.level)) {
         this.level = Terrain.bare(this.x, this.z);
      }
      return this.level;
   }

   /** All its blocks. Build inside the circle of its reach. {@code join()} is called afterwards. */
   abstract void build(WasteKit k);

   /**
    * Its companies, at most as many as its row has ids: the first gets the row's first id. Stand them with {@link WasteKit#guard(int, int, int, int)},
    * the company's number first.
    */
   List<Guards> companies() {
      return List.of();
   }

   /**
    * Whether its companies rise by themselves when a hunter comes. False for a place that raises them for something done there
    * ({@link WasteHostiles#rouse}): the waste check then sees that a visit wakes nobody and leaves them out of its count, so
    * such a place needs a check of its own for them.
    */
   boolean rises() {
      return true;
   }

   /** Whether its companies are about now: a place may be empty by day. */
   boolean guarded(ServerLevel level) {
      return this.rises();
   }

   /** The Lord whose ground this is, or null. */
   LordGround.Lord lord() {
      return null;
   }

   /** While a captain waits: how near a hunter wakes it without a blow. As far as it sees, if its place says nothing else. */
   double wakes(net.minecraft.world.entity.Mob lord) {
      return lord.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
   }

   /** Whether the Lord may stand here now, besides the general rules: at night only, or once something has been done. */
   boolean ready(ServerLevel level) {
      return true;
   }

   /** What shows its Lord's ground from far off, twice a second for one hunter while the Lord waits ({@link FarSigns}). */
   void sign(FarSigns.Brush brush) {
      FarSigns.draw(brush);
   }

   // ---- the place's own rule in its Lord's fight

   /** It has just risen and waits: how far it looks about, for example. */
   void risen(ServerLevel level, net.minecraft.world.entity.Mob lord) {
   }

   /** The fight has begun: lower a gate, stand the things to strike ({@link LordGround#thing}). */
   void begun(ServerLevel level, net.minecraft.world.entity.Mob lord) {
   }

   /** Every tick of the fight, `tick` counted from its beginning; `hunters` are those on the ground. */
   void fighting(ServerLevel level, net.minecraft.world.entity.Mob lord, List<ServerPlayer> hunters, int tick) {
   }

   /** Whether a blow counts now. False while something of the place protects the Lord. */
   boolean open(ServerLevel level, net.minecraft.world.entity.Mob lord, net.minecraft.world.damagesource.DamageSource source) {
      return true;
   }

   /** A Lord that has a second phase from the frame ({@link LordGround.Lord#second}) has come to it. */
   void turned(ServerLevel level, net.minecraft.world.entity.Mob lord) {
   }

   /** A hunter has struck or used (`used`) one of the place's things. */
   void struck(ServerLevel level, ServerPlayer player, String thing, net.minecraft.world.entity.Entity body, boolean used) {
   }

   /** The fight is over, won or broken off: set everything back as it was. Its things are gone already. */
   void ended(ServerLevel level, boolean won) {
   }

   /** Somebody has used a block inside its reach with a free hand or an item. True if that was answered here. */
   boolean used(ServerLevel level, ServerPlayer player, BlockPos at, BlockState state) {
      return false;
   }

   /** Whether a built block is part of a gate that something here opens: PlaceCheck takes it as open. y is the world's. */
   boolean gate(int dx, int y, int dz) {
      return false;
   }

   /** Once a second while a hunter is within 340 blocks: what is seen of it from far, in particles. Not for a Lord's ground while its Lord is away. */
   void seen(ServerLevel level) {
   }

   final Waste.Site site() {
      return new Waste.Site(this.name, this.rank(), this.x, this.z, this.reach, this.held() && this.area == Places.Area.ASH);
   }
}
