package com.hollowcrown;

import com.hollowcrown.WasteHostiles.Who;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.entity.EntityType;

/**
 * Every number and every creature of the fights in the Stillvale and the Wakewood (docs/overhaul/VALLEY-JOURNEY.md,
 * section 4), in one place to be changed. Distances are blocks, times are ticks unless a name says otherwise.
 * {@link ValeHostiles} is the everyday life, {@link ValeRoads} the thirty-two road fights.
 */
final class ValeRules {
   // ---- the everyday life

   /** How often a hunter (or a party that keeps together) meets something: once in this many seconds, on average. */
   static final double MEET_DAY = 40, MEET_NIGHT = 25;
   /** How many of the everyday creatures at once round one hunter, and round a party. */
   static final int LIFE_ONE = 8, LIFE_PARTY = 12;
   /** Hunters this near each other are a party here, whatever the System says. */
   static final int TOGETHER = 48;
   /** They come from this far, out of sight. */
   static final int FROM = 24, TO = 40;
   /** One that is not looked at may come out of the open, outside this half angle of the view. */
   static final double VIEW_HALF = 65;
   /** They leave a hunter alone who is this far off. */
   static final int LIFE_GIVES_UP = 56;
   /** No more than this many of ours, road fights counted in, within the reach. */
   static final int MOST = 20, MOST_REACH = 96;

   /** Quiet: from a camp's middle, and from the causeway's foot. */
   static final int QUIET_CAMP = 60, QUIET_FOOT = 40;
   /** Nothing of the everyday comes out nearer than this to the edge of a place, which has its own guards; one that strays so deep into it is gone. */
   static final int QUIET_PLACE = 14, QUIET_DEEP = 10;
   /** Quiet for a hunter who has stood still at a lookout for so long, and for this far round. */
   static final int LOOKOUT = 9, LOOKING = 200, QUIET_LOOK = 64;
   /** The castle's own ground has its own creatures. */
   static final int INNER = 240;
   /** The Wakewood begins here, and nothing of ours is further out than this. */
   static final int WAKEWOOD = 950, OUTER = 1560;

   /** The rare one: about once in so many seconds there, and how long it rests after its fall (three days). */
   static final double ELITE_EVERY = 600;
   static final long ELITE_REST = 72000;

   // ---- the road fights

   /** Blocks from the centre, outside to inside, for each road (Terrain's numbers: west, north, east, south). */
   static final int[][] SPOTS = {
         {1450, 1320, 1190, 1060, 840, 715, 600, 490},
         {1465, 1310, 1175, 1050, 835, 700, 585, 475},
         {1440, 1330, 1180, 1065, 845, 720, 595, 470},
         {1455, 1300, 1200, 1055, 830, 705, 590, 480}};
   /** Names in the language file: road.hollow_crown.<this>. */
   static final String[] ROADS = {"kings", "bearers", "physic", "mourners"};
   /** A day of play. A fight that has been won is back after it, but not with a hunter this near. */
   static final long DAY = 24000;
   static final int BACK_AWAY = 100;
   /** They take their places when a hunter is this near, unless one is nearer than CLOSE already; with nobody within GONE they leave, and come back whole. */
   static final int WAKE = 80, CLOSE = 30, GONE = 112;
   /** They give up a hunter this far from their place. */
   static final int GIVE_UP = 48;
   /** An ambush: warned from here, sprung from here. */
   static final int WARN = 34, SPRING = 9;
   /** A patrol walks this far either way. */
   static final int PATROL = 40;
   /** Two kinds that fight each other begin with a hunter this near, and turn on one who is this near. */
   static final int QUARREL_SEEN = 48, QUARREL_NEAR = 7;
   /** A blow between the two takes this share of the other's health, whoever strikes: some twenty seconds until one side has won. */
   static final float QUARREL_BLOW = 0.06F;
   /** Those in an ambush wait beside the road, no further above or below it than this. */
   static final int AMBUSH_SIDE = 11, AMBUSH_HIGH = 5;
   /** Who is still this near when the last one falls was in the fight, as is everyone who struck or was struck. */
   static final int WITNESS = 48;
   /** A cleared road pays the hunters who were in at least this many of its eight. */
   static final int ENOUGH = 4;

   // ---- strength: each creature's own health and attack are lifted to its rank's, before its level comes on top (section 4.4)

   enum Rank {
      SMALL(28, 6), ORDINARY(40, 9), STRONG(70, 12), ELITE(120, 15);

      final double health, attack;

      Rank(double health, double attack) {
         this.health = health;
         this.attack = attack;
      }
   }

   /** A creature, its rank, and whether it shoots from where it stands. */
   record Foe(Who who, Rank rank, boolean archer) {
   }

   private static Foe foe(Rank rank, String id, EntityType<?> standIn) {
      return new Foe(new Who(id, standIn, ""), rank, false);
   }

   /** One of the Graveyard's, which burns by day unless told not to. */
   private static Foe grave(Rank rank, String id, EntityType<?> standIn) {
      return new Foe(new Who(id, standIn, "canBurn=0"), rank, false);
   }

   private static Foe archer(String id, EntityType<?> standIn) {
      return new Foe(new Who(id, standIn, ""), Rank.ORDINARY, true);
   }

   private static final String BIC = "born_in_chaos_v1:", CA = "cataclysm:", LM = "legendary_monsters:", GY = "graveyard:", EZ = "enderzoology:";
   // the King's Road
   static final Foe GUARD = foe(Rank.STRONG, LM + "haunted_guard", EntityType.VINDICATOR), KNIGHT = foe(Rank.STRONG, LM + "haunted_knight", EntityType.WITHER_SKELETON);
   static final Foe THRASHER = foe(Rank.ORDINARY, BIC + "skeleton_thrasher", EntityType.WITHER_SKELETON), DOOR = foe(Rank.STRONG, BIC + "door_knight", EntityType.VINDICATOR);
   static final Foe BOWMAN = archer(EZ + "fallen_knight", EntityType.SKELETON), CHAOS = foe(Rank.ELITE, BIC + "fallen_chaos_knight", EntityType.RAVAGER);
   // the Bearers' Road
   static final Foe HOUND = foe(Rank.SMALL, BIC + "dread_hound", EntityType.SPIDER), WOLF = foe(Rank.ORDINARY, EZ + "dire_wolf", EntityType.SPIDER), LEADER = foe(Rank.ELITE, BIC + "dire_hound_leader", EntityType.RAVAGER);
   static final Foe DRAUGR = foe(Rank.ORDINARY, CA + "draugr", EntityType.HUSK), ELITE_DRAUGR = foe(Rank.STRONG, CA + "elite_draugr", EntityType.WITHER_SKELETON), COLD_BOW = archer("minecraft:stray", EntityType.STRAY);
   // the Physic Road
   static final Foe INFESTED = foe(Rank.ORDINARY, EZ + "infested_zombie", EntityType.HUSK), BRUISER = foe(Rank.STRONG, BIC + "zombie_bruiser", EntityType.VINDICATOR), FLY = foe(Rank.SMALL, BIC + "corpse_fly", EntityType.CAVE_SPIDER);
   static final Foe GADFLY = foe(Rank.SMALL, BIC + "bloody_gadfly", EntityType.CAVE_SPIDER), SWARMER = foe(Rank.SMALL, BIC + "swarmer", EntityType.CAVE_SPIDER);
   static final Foe SICK_BOW = archer("minecraft:bogged", EntityType.BOGGED), GROWN = foe(Rank.ELITE, LM + "mossy_golem", EntityType.RAVAGER);
   // the Mourners' Way
   static final Foe SPIRIT = foe(Rank.SMALL, BIC + "restless_spirit", EntityType.STRAY), MISSIONER = foe(Rank.STRONG, BIC + "missioner", EntityType.WITCH), LIGHT = foe(Rank.SMALL, BIC + "firelight", EntityType.STRAY);
   static final Foe WRAITH = grave(Rank.ORDINARY, GY + "wraith", EntityType.STRAY), ACOLYTE = foe(Rank.ORDINARY, GY + "acolyte", EntityType.VINDICATOR), PALE_BOW = archer("minecraft:skeleton", EntityType.SKELETON);
   static final Foe REAPER = grave(Rank.ELITE, GY + "reaper", EntityType.EVOKER);
   // the Wakewood
   static final Foe BEAR = foe(Rank.STRONG, "species:bewereager", EntityType.RAVAGER), LUMBER = foe(Rank.ORDINARY, BIC + "zombie_lumberjack", EntityType.VINDICATOR);
   static final Foe SPIDERLING = foe(Rank.SMALL, BIC + "baby_spider", EntityType.CAVE_SPIDER), MOTHER = foe(Rank.ELITE, BIC + "mother_spider", EntityType.RAVAGER);

   /** One kind of everyday meeting: how often against the others, how many, who. */
   record Pack(int weight, int min, int max, Foe foe) {
   }

   /** Everyday life in the valley, by road, and last the Wakewood's, where one meeting in five is of the road's own. */
   static final List<List<Pack>> LIFE = List.of(
         List.of(new Pack(4, 2, 4, THRASHER), new Pack(3, 2, 3, GUARD), new Pack(2, 2, 2, KNIGHT)),
         List.of(new Pack(5, 3, 5, HOUND), new Pack(3, 2, 4, WOLF), new Pack(3, 2, 4, DRAUGR)),
         List.of(new Pack(4, 2, 4, INFESTED), new Pack(3, 3, 5, FLY), new Pack(2, 3, 5, GADFLY), new Pack(2, 2, 2, BRUISER)),
         List.of(new Pack(4, 2, 4, SPIRIT), new Pack(3, 2, 4, WRAITH), new Pack(2, 2, 3, ACOLYTE)),
         List.of(new Pack(4, 2, 4, LUMBER), new Pack(3, 3, 5, SPIDERLING), new Pack(2, 2, 2, BEAR)));
   static final float ROADS_OWN = 0.2F;
   /** The rare one of each road's country, and the Wakewood's. */
   static final List<Foe> ELITES = List.of(CHAOS, LEADER, GROWN, REAPER, MOTHER);

   /** After the ending, by day: weight, how many, who. Nothing that fights. */
   record Calm(int weight, int min, int max, Who who) {
   }

   static final List<Calm> CALM = List.of(new Calm(4, 2, 4, new Who("minecraft:rabbit", EntityType.RABBIT, "")), new Calm(2, 1, 2, new Who("minecraft:fox", EntityType.FOX, "")),
         new Calm(4, 2, 4, new Who("naturalist:deer", EntityType.RABBIT, "")), new Calm(3, 2, 4, new Who("naturalist:bird", EntityType.PARROT, "")));

   // ---- who stands where

   /** The six kinds of fight. */
   enum Kind {
      /** They stand across the road in a line, archers behind. */
      BLOCK,
      /** The road looks empty; they come from both sides. */
      AMBUSH,
      /** They walk the road up and down. */
      PATROL,
      /** Archers on the highest ground near, the rest below. */
      WATCHERS,
      /** The first half fights the second. */
      QUARREL,
      /** Kill one of the small ones and the last named comes out. */
      DEN
   }

   /** One road fight: its number (0 to 31, road * 8 + place, saved with the world: never change), kind, and who. */
   record Fight(int id, Kind kind, List<Foe> foes) {
      int road() {
         return this.id / 8;
      }

      int r() {
         return SPOTS[this.id / 8][this.id % 8];
      }
   }

   private static Fight fight(int road, int place, Kind kind, Foe... foes) {
      return new Fight(road * 8 + place, kind, List.of(foes));
   }

   static final List<Fight> FIGHTS = Stream.of(
         // the King's Road, from the forest's foot inwards
         fight(0, 0, Kind.WATCHERS, BOWMAN, THRASHER, THRASHER),
         fight(0, 1, Kind.DEN, LUMBER, LUMBER, LUMBER, BEAR),
         fight(0, 2, Kind.BLOCK, THRASHER, GUARD, THRASHER, BOWMAN),
         fight(0, 3, Kind.AMBUSH, LUMBER, THRASHER, LUMBER, THRASHER),
         fight(0, 4, Kind.PATROL, GUARD, GUARD, THRASHER, BOWMAN),
         fight(0, 5, Kind.QUARREL, GUARD, KNIGHT, THRASHER, THRASHER, THRASHER),
         fight(0, 6, Kind.WATCHERS, BOWMAN, BOWMAN, DOOR, GUARD, THRASHER),
         fight(0, 7, Kind.BLOCK, GUARD, CHAOS, KNIGHT, GUARD, BOWMAN, BOWMAN),
         // the Bearers' Road
         fight(1, 0, Kind.DEN, HOUND, HOUND, HOUND, WOLF),
         fight(1, 1, Kind.AMBUSH, WOLF, SPIDERLING, WOLF, SPIDERLING),
         fight(1, 2, Kind.QUARREL, LUMBER, LUMBER, WOLF, WOLF),
         fight(1, 3, Kind.PATROL, DRAUGR, DRAUGR, HOUND, HOUND),
         fight(1, 4, Kind.AMBUSH, HOUND, HOUND, WOLF, HOUND, HOUND),
         fight(1, 5, Kind.WATCHERS, COLD_BOW, COLD_BOW, ELITE_DRAUGR, DRAUGR),
         fight(1, 6, Kind.DEN, HOUND, HOUND, HOUND, LEADER),
         fight(1, 7, Kind.BLOCK, DRAUGR, ELITE_DRAUGR, ELITE_DRAUGR, DRAUGR, COLD_BOW, COLD_BOW),
         // the Physic Road
         fight(2, 0, Kind.AMBUSH, SPIDERLING, SPIDERLING, SPIDERLING, INFESTED),
         fight(2, 1, Kind.WATCHERS, SICK_BOW, LUMBER, INFESTED),
         fight(2, 2, Kind.DEN, SPIDERLING, SPIDERLING, SPIDERLING, BEAR),
         fight(2, 3, Kind.QUARREL, LUMBER, LUMBER, INFESTED, INFESTED),
         fight(2, 4, Kind.PATROL, INFESTED, BRUISER, INFESTED, INFESTED),
         fight(2, 5, Kind.BLOCK, INFESTED, BRUISER, BRUISER, INFESTED, SICK_BOW),
         fight(2, 6, Kind.DEN, SWARMER, SWARMER, SWARMER, SWARMER, GROWN),
         fight(2, 7, Kind.AMBUSH, BRUISER, FLY, INFESTED, GADFLY, FLY, BRUISER),
         // the Mourners' Way
         fight(3, 0, Kind.PATROL, SPIRIT, SPIRIT, WRAITH),
         fight(3, 1, Kind.BLOCK, WRAITH, SPIRIT, WRAITH, PALE_BOW),
         fight(3, 2, Kind.AMBUSH, SPIRIT, SPIRIT, LUMBER, LUMBER),
         fight(3, 3, Kind.DEN, SPIDERLING, SPIDERLING, SPIDERLING, BEAR),
         fight(3, 4, Kind.WATCHERS, PALE_BOW, PALE_BOW, WRAITH, ACOLYTE),
         fight(3, 5, Kind.QUARREL, ACOLYTE, ACOLYTE, WRAITH, WRAITH, SPIRIT),
         fight(3, 6, Kind.PATROL, ACOLYTE, ACOLYTE, WRAITH, MISSIONER, ACOLYTE),
         fight(3, 7, Kind.BLOCK, ACOLYTE, REAPER, ACOLYTE, WRAITH, PALE_BOW, PALE_BOW)).toList();

   private ValeRules() {
   }
}
