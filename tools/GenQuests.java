import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes the quest book (FTB Quests 2101, owner's quiz 2026-12-21, docs/QUESTS.md) to pack/config/ftbquests/quests.
 * Run from the repo root: java tools/GenQuests.java
 *
 * <p>A trail, not a gate (owner, 2026-12-24: "guiding/well encouraged but not MANDATORY"): a line between two pages only
 * where the later one cannot be done first, flexible progression, every page pays a share of the hunter's level
 * ({@code /system reward}). Hunter milestones are Solo Leveling's hidden advancements ({@code solo_leveling:milestone/*},
 * Milestones.java); dragons use Saint's Dragons' own advancements; bosses are kill tasks. The story is in docs/STORY.md.
 * All text goes into the lang file: FTB Quests reads titles from there, and a stale one kept the forty floors on screen.
 *
 * <p>With a second argument, a folder holding lang.txt, data.txt and models.txt listed from the pack's jars, every item,
 * creature, biome and advancement is looked up: java tools/GenQuests.java check <folder>
 */
public class GenQuests {
   static final Path OUT = Path.of("pack/config/ftbquests/quests");

   // ---------------------------------------------------------------- tasks and rewards

   record Task(String type, Map<String, String> fields) {
   }

   static Task milestone(String id) {
      return adv("solo_leveling:milestone/" + id);
   }

   static Task adv(String id) {
      return new Task("advancement", map("advancement", q(id), "criterion", q("")));
   }

   static Task item(String id, int count) {
      return new Task("item", map("item", "{ count: " + count + ", id: " + q(id) + " }", "count", count + "L", "match_components", q("none")));
   }

   static Task kill(String entity, int count) {
      return new Task("kill", map("entity", q(entity), "value", count + "L"));
   }

   private static String a(String name) {
      return "AEIOU".indexOf(name.charAt(0)) >= 0 ? "an " : "a ";
   }

   static Task dimension(String dim) {
      return new Task("dimension", map("dimension", q(dim)));
   }

   static Task check() {
      return new Task("checkmark", map());
   }

   record Reward(String type, Map<String, String> fields) {
   }

   static Reward give(String id, int count) {
      return new Reward("item", map("item", "{ count: " + count + ", id: " + q(id) + " }"));
   }

   /** A share of the level the hunter is on. */
   static Reward share(int percent) {
      return new Reward("command", map("command", q("/system reward @p " + percent), "elevate_perms", "true", "silent", "true",
         "title", percent == 100 ? "A whole level" : percent + "% of a level", "icon", "{ count: 1, id: \"minecraft:experience_bottle\" }"));
   }

   static final String STORY = "hunters_path", WORLD = "the_world", READING = "reading_room", HUNTER = "the_hunter", SIDE = "side_books";

   // ---------------------------------------------------------------- quests and chapters

   static final class Quest {
      final String key;
      String title, subtitle;
      List<String> text;
      final List<Task> tasks = new ArrayList<>();
      final List<Reward> rewards = new ArrayList<>();
      final List<String> after = new ArrayList<>();
      /** Pages, of any chapter, that must be done before this one is there at all: no line, no title. */
      final List<String> waits = new ArrayList<>();
      String icon;
      boolean optional, hidden;
      int minDeps, pay, story;
      String shape;
      double size;
      double x, y;
      boolean placed;

      Quest(String key, String title, String subtitle, String... text) {
         this.key = key;
         this.title = title;
         this.subtitle = subtitle;
         this.text = List.of(text);
      }

      Quest task(Task t) {
         this.tasks.add(t);
         return this;
      }

      Quest reward(Reward r) {
         this.rewards.add(r);
         return this;
      }

      /** Not to be seen until it is done: its title would give an ending away. */
      Quest hidden() {
         this.hidden = true;
         return this;
      }

      /** Percent of the hunter's level this page pays. */
      Quest pay(int percent) {
         this.pay = percent;
         return this;
      }

      /** The first lines are the story's: they are set in grey italics. */
      Quest story(int lines) {
         this.story = lines;
         return this;
      }

      Quest icon(String id) {
         this.icon = id;
         return this;
      }

      Quest after(String... keys) {
         this.after.addAll(List.of(keys));
         return this;
      }

      /** Not in the book until that page is done, or, if it stands in another chapter, its deed; done early it still counts. */
      Quest waits(String key) {
         this.waits.add(key);
         return this;
      }

      Quest optional() {
         this.optional = true;
         return this;
      }

      Quest at(double x, double y) {
         this.x = x;
         this.y = y;
         this.placed = true;
         return this;
      }
   }

   static final class Chapter {
      final String file, subtitle, icon;
      String title;
      String group = SIDE;
      final List<Quest> quests = new ArrayList<>();

      Chapter(String file, String title, String subtitle, String icon) {
         this.file = file;
         this.title = title;
         this.subtitle = subtitle;
         this.icon = icon;
      }

      Chapter group(String group) {
         this.group = group;
         return this;
      }

      /** Adds a quest, placed on a winding road unless it has a place. Nothing is chained unless it says so. */
      Quest add(Quest quest) {
         if (quest.icon == null) {
            quest.icon = "minecraft:book";   // never the fallback wheat
         }
         if (!quest.placed) {
            int i = this.quests.size();
            int row = i / 5, col = i % 5;
            quest.at((row % 2 == 0 ? col : 4 - col) * 1.75, row * 1.75);
         }
         this.quests.add(quest);
         return quest;
      }
   }

   // ---------------------------------------------------------------- the book

   /** A quest on the story's spine: a hexagon, a little larger. */
   static Quest beat(Quest quest) {
      quest.shape = "hexagon";
      quest.size = 1.5;
      return quest;
   }

   /** Something to read: a diamond. */
   static Quest leaf(Quest quest) {
      quest.shape = "diamond";
      quest.size = 1.25;
      return quest;
   }

   /** An optional trial: a gear. */
   static Quest dare(Quest quest) {
      quest.shape = "gear";
      quest.size = 1.25;
      quest.optional = true;
      return quest;
   }

   static List<Chapter> book() {
      List<Chapter> book = new ArrayList<>();

      // ================================================================ the story: docs/STORY.md

      Chapter c = new Chapter("awakening", "First Steps", "What the System can do for you.", "minecraft:iron_sword").group(HUNTER);
      c.add(beat(new Quest("aw_start", "A Bell in the Night", "Read me first",
         "&lNothing in this book is required.&r It is a trail to follow when you want one. Do the pages in any order, skip what bores you, and live how you like: anything you do early still counts.",
         "&lThe Story&r at the top is one long trail from here to the bell. Everything below it is there for when you want it.",
         "Press &lK&r for the System. Every page you finish pays a share of the level you are on, so nothing gets worthless by waiting.",
         "Six-sided pages are the story, diamonds are things to read, gears are dares. Everything else is simply something to do."))
         .task(milestone("awake")).icon("minecraft:bell").pay(10).reward(give("minecraft:bread", 16)).at(0, 0));
      c.add(beat(new Quest("aw_level5", "The Window", "Reach level 5",
         "Every monster gives hunter XP; the number over its head is its level. Mining, farming, smithing and most other work pay too."))
         .task(milestone("level_5")).icon("minecraft:iron_sword").after("aw_start").pay(15).at(2.5, 0));
      c.add(beat(new Quest("aw_level10", "It Knows Your Name", "Reach level 10",
         "At level 10 the first gates start to find you, and the D-rank trial opens."))
         .task(milestone("level_10")).icon("minecraft:golden_sword").after("aw_level5").pay(15).at(5, 0));
      c.add(beat(new Quest("aw_rank_d", "Counted Among Hunters", "Reach D rank",
         "Take the trial from the Status page. The next chapter is the road inward, whenever you feel like walking it."))
         .task(milestone("rank_d")).icon("minecraft:emerald").after("aw_level10").pay(25)
         .reward(give("solo_leveling:reward_box", 1)).reward(give("solo_leveling:mana_vial_minor", 2)).at(7.5, 0));
      c.add(new Quest("aw_stats", "Spend Your Points", "Put a point into any stat",
         "Strength hits harder, Vitality gives health, Agility speeds your hands, Intelligence gives mana and spell power, Perception crits and bows.",
         "There is no wrong first choice.")
         .task(milestone("stats_spent")).icon("minecraft:experience_bottle").pay(10).at(0, 2.5));
      c.add(new Quest("aw_skill", "A Skill of Your Own", "Unlock your first skill",
         "Quickstep opens at level 5: a dash that nothing can hit. Put skills in slots on the Skills page.",
         "Using a skill trains it. From level 6 each step takes a Skill Rune, and every boss drops one.")
         .task(milestone("skill_learned")).icon("minecraft:blaze_powder").pay(10).at(2, 2.5));
      c.add(new Quest("aw_daily", "The Daily Quest", "Finish a daily quest",
         "A small list each day, on the Quest page. It pays XP, stat points and a Reward Box.")
         .task(milestone("daily_quest")).icon("minecraft:clock").pay(10).at(4, 2.5));
      c.add(new Quest("aw_streak", "Seven Days", "Keep a seven day streak",
         "Finish the daily quest seven days in a row.")
         .task(milestone("streak_7")).icon("minecraft:sunflower").optional().after("aw_daily").pay(25).reward(give("solo_leveling:reward_box", 1)).at(6, 2.5));
      c.add(new Quest("aw_home", "Somewhere to Come Back To", "Set up a home, then tick this",
         "A bed, a door, a chest. Sleep in one place for a few nights and the System treats it as your base: you wake up Rested.",
         "The country here is level 1 and always will be. It is a good place to keep the things you care about.")
         .task(check()).icon("minecraft:red_bed").pay(10).at(8, 2.5));
      book.add(c);

      c = new Chapter("crown", "", "", "minecraft:compass");
      c.add(beat(new Quest("cr_land10", "The Fallows", "Reach land level 10",
         "Nobody sows here any more.",
         "",
         "The land itself has a level, shown on your screen: 1 where you woke, 100 at the centre. Richer ore lies further in, and worse monsters."))
         .story(1).task(milestone("land_10")).icon("minecraft:dead_bush").pay(15).at(0, 0));
      c.add(beat(new Quest("cr_land30", "The Palereach", "Reach land level 30",
         "The colour is going out of things.",
         "",
         "You are in the Palereach between about 23,000 and 16,500 blocks from the centre. Travel light or bring a good horse."))
         .story(1).task(milestone("land_30")).icon("minecraft:calcite").after("cr_land10").pay(20).at(2, 0));
      c.add(beat(new Quest("cr_land60", "The Feverwold", "Reach land level 60",
         "The land itself has a fever.",
         "",
         "Everything out here can kill a careless hunter. Armour with a grade on it starts to matter."))
         .story(1).task(milestone("land_60")).icon("minecraft:magma_block").after("cr_land30").pay(25).at(4, 0));
      c.add(beat(new Quest("cr_land85", "The Dirgemoor", "Reach land level 85",
         "The last country before the wall of fog. Everything here is a match for a hunter in good armour, and it comes in numbers."))
         .task(milestone("land_85")).icon("minecraft:soul_lantern").after("cr_land60").pay(30).at(6, 0));
      c.add(beat(new Quest("cr_level85", "Ready for the Shroud", "Reach level 85",
         "At level 85 the System teaches you Mistward. It is always on; there is nothing to press."))
         .task(milestone("level_85")).task(milestone("mistward")).icon("minecraft:white_stained_glass").pay(25)
         .reward(give("solo_leveling:mana_vial_supreme", 1)).at(8, 0));
      c.add(beat(new Quest("cr_fog", "Through the Shroud", "Pass the wall of fog",
         "The bell is close now.",
         "",
         "The wall stands 3,000 blocks from the centre. Walk in. Behind it lies Kingswake."))
         .story(1).task(milestone("fog_passed")).icon("minecraft:gray_stained_glass").after("cr_level85").pay(50)
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:reward_box", 2)).at(10, 0));
      c.add(new Quest("cr_hunt", "A Marked Hunt", "Finish a hunt",
         "The System marks a target every twenty minutes or so. Follow the marker and bring it down.")
         .task(milestone("hunt_done")).icon("minecraft:bow").pay(10).at(0, 2.5));
      c.add(new Quest("cr_raid", "Somebody Else's Ruin", "Clear a raid",
         "Most dungeons in the world are raids: the System counts the guards, names the boss and pays you for clearing it.")
         .task(milestone("raid_cleared")).icon("minecraft:mossy_stone_bricks").pay(15).at(2.5, 2.5));
      c.add(new Quest("cr_nether", "Below the World", "Enter the Nether",
         "It opens to hunters of level 30. A block there is eight here, for distance and for danger: go in near home.")
         .task(dimension("minecraft:the_nether")).icon("minecraft:netherrack").pay(15).at(5, 2.5));
      c.add(new Quest("cr_end", "Outside the World", "Enter the End",
         "It opens at level 60. No bell can be heard there at all. Endermen gather in the open, so a farm works as you would expect.")
         .task(dimension("minecraft:the_end")).icon("minecraft:end_stone").pay(20).at(7.5, 2.5));
      c.add(new Quest("cr_level50", "Halfway to a Hundred", "Reach level 50",
         "By now you have a job and a way of fighting. If it does not suit you, look for a Job Change Rune.")
         .task(milestone("level_50")).icon("minecraft:diamond_sword").pay(15).reward(give("solo_leveling:reward_box", 1)).at(10, 2.5));
      book.add(c);

      c = new Chapter("kingswake", "Fires and Lintels", "Safe places, and old walls.", "minecraft:campfire").group(WORLD);
      c.add(beat(new Quest("kw_camp", "The First Fire", "Secure a camp",
         "They came for a funeral.",
         "",
         "Twenty camps stand inside the Shroud. Break a camp's garrison and it is safe for good, for everyone: a fire, a place to respawn, and travel to every other camp you hold."))
         .story(1).task(milestone("camp_secured")).icon("minecraft:campfire").pay(25).at(0, 0));
      c.add(beat(new Quest("cr_heart", "The Stillvale", "Reach the heart of the world",
         "Nothing here has moved on.",
         "",
         "The valley is level 95 to 100 and no wings work near the Citadel. The four roads are the good way in."))
         .story(1).task(milestone("land_100")).icon("minecraft:oxeye_daisy").pay(50).reward(give("solo_leveling:mana_vial_supreme", 2)).at(2.5, 0));
      c.add(beat(new Quest("kw_warden", "The Warden of the Road", "The warden on the causeway falls",
         "Who bars the causeway depends on the side you came from: the Wroughtnaut on the King's Road (west), the Frostmaw on the Bearers' Road (north), Ignis on the Physic Road (east), the Void Blossom on the Mourners' Way (south).",
         "Every boss of the Citadel counts for the whole world and stays beaten. Where one fell a bell is left: ring it and that boss comes back, for a friend who missed it or just for the fight. A boss beaten again rests for a day."))
         .task(milestone("citadel_warden")).icon("minecraft:iron_bars").after("cr_heart").pay(40).at(5, 0));
      c.add(beat(new Quest("kw_last", "Maledictus", "The one on the throne falls",
         "Somebody had to keep the throne warm.",
         "",
         "He waits at the top of the keep. Bring the best armour you have: grade A or S stops far more in here than anything ungraded."))
         .story(1).task(milestone("citadel_maledictus")).icon("minecraft:golden_helmet").pay(75)
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:reward_box", 2)).at(7.5, 0));
      c.add(beat(new Quest("kw_cleared", "Louder", "All six of the Citadel's bosses fall",
         "So why is the bell louder?",
         "",
         "When all six are down, the middle of the vault's floor opens on a basement, and in the basement stands a lift."))
         .story(1).task(milestone("citadel_cleared")).icon("minecraft:bell").after("kw_last").pay(75)
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:mana_vial_supreme", 2)).at(10, 0));
      c.add(new Quest("kw_paladin", "The Possessed Paladin", "Falls in the courtyard", "He holds the way in. Watch for the shield.")
         .task(milestone("citadel_paladin")).icon("minecraft:shield").pay(30).at(3, 2.5));
      c.add(new Quest("kw_aptrgangr", "The Aptrgangr", "Falls in the grand hall", "Slow, heavy, and it does not miss twice.")
         .task(milestone("citadel_aptrgangr")).icon("minecraft:iron_axe").pay(30).at(5, 2.5));
      c.add(new Quest("kw_apostle", "The Fractured Apostle", "Falls in the library", "Up among the books. Keep pillars between you.")
         .task(milestone("citadel_apostle")).icon("minecraft:lectern").pay(30).at(7, 2.5));
      c.add(new Quest("kw_abomination", "The Withered Abomination", "Falls in the chapel", "High in the keep. Bring something against wither.")
         .task(milestone("citadel_abomination")).icon("minecraft:wither_rose").pay(30).at(9, 2.5));
      c.add(new Quest("ex_camps3", "Holding the Road", "Secure 3 camps", "Three fires in a row make a road.")
         .task(milestone("camps_3")).icon("minecraft:soul_campfire").pay(20).at(0, 5));
      c.add(new Quest("ex_camps10", "Half the Fires", "Secure 10 camps", "Ten camps that answer to you now.")
         .task(milestone("camps_10")).icon("minecraft:lantern").after("ex_camps3").pay(40).at(2.5, 5));
      c.add(new Quest("ex_camps28", "Every Fire Lit", "Secure all 20 camps", "The whole ring is yours to travel.")
         .task(milestone("camps_20")).icon("minecraft:soul_lantern").optional().after("ex_camps10").pay(100).reward(give("solo_leveling:skill_rune", 1)).at(5, 5));
      c.add(new Quest("kw_hoards", "What They Hid", "Search the Citadel, then tick this",
         "Fourteen hoards stand in corners you cannot see from the way through a room, and the best metal in the world is in them.",
         "Its 158 chests are worth a second visit even after the bosses are gone.")
         .task(check()).icon("minecraft:chest").optional().pay(20).at(8.5, 5));
      c.add(new Quest("kw_lintels", "House Numbers", "Read three pieces in the Citadel, then look at its walls",
         "Books lie open on desks and lecterns all through the castle. Nothing asks you to read them. They are kept in your System's Records once you have.")
         .task(milestone("lore_house_3")).icon("minecraft:chiseled_stone_bricks").pay(15).at(10.25, 5));
      book.add(c);

      c = new Chapter("spire", "The Upper Floors", "One page for each floor, as far as you have come.", "minecraft:iron_door").group(WORLD);
      c.add(beat(new Quest("sp_enter", "Going Down", "Clear floor 1",
         "They are still waiting to be called.",
         "",
         "The dial in the lift chooses the floor. In a party, everyone standing in the car goes together. Nobody dies for good down here: if you fall you watch, and if everyone falls you try again.",
         "The floors open for the whole world, but each hunter has their own chest and their own first clear.",
         "Something to read lies in your chest the first time you clear a floor."))
         .story(1).task(milestone("spire_1")).icon("minecraft:bell").pay(20).at(0, 0));
      floor(c, 2, "The Long Ward", "minecraft:white_bed", "When the lamps start going out, something is walking toward you.");
      floor(c, 3, "The Instrument Works", "minecraft:piston", "The machines here are not on your side.");
      floor(c, 4, "The Kennels", "minecraft:chain", "Every cage was opened from the inside.");
      floor(c, 5, "The Mortuary", "minecraft:skeleton_skull", "The Mortician waits at the top. Mind the drawers above you.");
      floor(c, 6, "The Pump House", "minecraft:purple_stained_glass", "The pumps beat faster as you win.");
      floor(c, 7, "The Drowned Stables", "minecraft:saddle", "When the ripples start to circle, stand on something dry.");
      floor(c, 8, "The Physic Garden", "minecraft:flowering_azalea", "They planted the patients.");
      floor(c, 9, "The Root Chapel", "minecraft:mangrove_roots", "Look where the roots go.");
      Quest surgeon = new Quest("sp_10", "The Head Surgeon", "Clear floor 10",
         "\"I promised him.\"",
         "",
         "Four arms on his back, one attack each. Hit him while an arm is out and that arm breaks for the rest of the fight. The hook reaches far; the saw and the scalpel can be parried.")
         .story(1).task(milestone("spire_10")).icon("minecraft:shears").after("sp_9").pay(100).reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:reward_box", 2));
      c.add(beat(surgeon).at(0, 13.5));
      surgeon.size = 2.0;
      c.add(new Quest("sp_rank_a", "A-Rank Hunter", "Reach A rank", "A rank opens at level 60, once you have beaten the boss of an A-rank raid.")
         .task(milestone("rank_a")).icon("minecraft:gold_ingot").pay(30).at(5, 0));
      c.add(dare(new Quest("tr_together", "Everyone Rides Up", "Clear a floor as a party, nobody falls", "Two hunters or more go down. The same number stand at the end."))
         .task(milestone("floor_together")).icon("minecraft:totem_of_undying").pay(40).at(5, 3));
      c.add(dare(new Quest("tr_solo", "Visiting Hours Are Over", "Clear a floor alone", "One hunter in the car. Any floor, first time or not."))
         .task(milestone("floor_solo")).icon("minecraft:leather_boots").pay(40).at(5, 5.5));
      c.add(dare(new Quest("tr_swift", "House Call", "Clear a floor in under four minutes", "From the moment the fight begins. Any floor counts."))
         .task(milestone("floor_swift")).icon("minecraft:clock").pay(40).at(5, 8));
      c.add(leaf(new Quest("sp_pages1", "Ten Pages", "Read the pieces of floors 1 to 10",
         "One in your own chest on each floor. A floor you have cleared before gives its page the next time."))
         .task(milestone("lore_floors_10")).icon("minecraft:written_book").pay(40).at(5, 11));
      c.add(dare(new Quest("tr_surgeon", "Second Opinion", "Beat the Head Surgeon alone", "Just you, him, and the operating theatre."))
         .task(milestone("solo_surgeon")).icon("minecraft:netherite_axe").pay(100).reward(give("solo_leveling:skill_rune", 2)).at(5, 13.5));
      book.add(c);

      c = new Chapter("patient", "The Deep Floors", "Further down.", "minecraft:amethyst_cluster").group(WORLD);
      floor(c, 11, "The Cold Store", "minecraft:blue_ice", "One of them turns its head.");
      floor(c, 12, "The Frozen Reservoir", "minecraft:packed_ice", "The lights under the ice are still on.");
      floor(c, 13, "The Marrow Quarry", "minecraft:bone_block", "You walk in through the jaw.");
      floor(c, 14, "The Incinerator", "minecraft:blast_furnace", "Fire sweeps it lane by lane. Keep moving.");
      floor(c, 15, "The Bleeding Pens", "minecraft:lead", "The Broodmother breaks a chain at a time and reaches further each time.");
      floor(c, 16, "The Crown Foundry", "minecraft:raw_gold", "Every crown is one size.");
      floor(c, 17, "The Hall of Heirs", "minecraft:armor_stand", "The last plinth is empty.");
      floor(c, 18, "The Sleeping City", "minecraft:ender_eye", "Look up.");
      floor(c, 19, "The Last Corridor", "minecraft:white_candle", "Every bed is his.");
      Quest patient = new Quest("sp_20", "The First Patient", "Clear floor 20",
         "He only ever wanted someone to come.",
         "",
         "Cut the tubes to shorten the first part. When he stands up as a knight, parry and break his plates. When the floor tears, stay near the middle and jump the rings of light.")
         .story(1).task(milestone("spire_20")).icon("minecraft:nether_star").after("sp_19").pay(100).reward(give("solo_leveling:skill_rune", 2)).reward(give("solo_leveling:reward_box", 3));
      c.add(beat(patient).at(0, 13.5));
      patient.size = 2.0;
      Quest quiet = new Quest("sp_quiet", "The Bell Stops", "He is at rest",
         "The story of the bell is over. Another waits in the ash, and a third in your Records, if you like that kind of thing.",
         "The valley will be in flower the next time you walk through it.")
         .hidden().task(milestone("spire_20")).icon("minecraft:white_tulip").after("sp_20").pay(100);
      c.add(beat(quiet).at(0, 16));
      c.add(new Quest("sp_level100", "One Hundred", "Reach level 100", "The land stops at 100. You do not have to: the System counts to 999.")
         .task(milestone("level_100")).icon("minecraft:beacon").pay(50).reward(give("solo_leveling:reward_box", 2)).at(5, 0));
      c.add(leaf(new Quest("sp_pages2", "Bedside Reading", "Read the pieces of floors 11 to 20",
         "One in your own chest on each floor. A floor you have cleared before gives its page the next time."))
         .task(milestone("lore_floors_11")).icon("minecraft:writable_book").pay(60).reward(give("solo_leveling:skill_rune", 1)).at(5, 8));
      c.add(dare(new Quest("tr_patient", "At His Bedside", "Beat the First Patient alone", "He would have liked the company to be smaller."))
         .task(milestone("solo_patient")).icon("minecraft:netherite_sword").pay(100).reward(give("solo_leveling:skill_rune", 3)).at(5, 13.5));
      book.add(c);

      // owner, 2026-12-24: "And then it just turns into a regular forever world after the ending"
      c = new Chapter("forever", "The Forever World", "The story is done. Stay as long as you like.", "minecraft:grass_block").group(SIDE);
      c.add(beat(new Quest("fw_open", "No More Bells", "Finish the story, or don't",
         "From here on this is simply your world. Nothing closes and nothing resets: farms, gates, dungeons, the Citadel's empty halls and every floor of the descent stay open. Replayed floors pay about a quarter.",
         "&lThe Forever World&r, the last of the side books, is a list of ideas for a rainy day, in no order at all."))
         .hidden().task(milestone("spire_20")).icon("minecraft:white_tulip").pay(25).at(5, 0));
      c.add(new Quest("fw_build", "Something That Lasts", "Build something you are proud of, then tick this", "A town, a bridge, a silly statue. In the Halemark hardly anything strong will ever bother it.")
         .task(check()).icon("minecraft:bricks").optional().pay(25).at(0, 2.5));
      c.add(new Quest("fw_beacon", "A Light of Your Own", "Make a beacon", "This one does not call anybody. It is just nice to see from far away.")
         .task(item("minecraft:beacon", 1)).icon("minecraft:beacon").optional().pay(25).at(2.5, 2.5));
      c.add(new Quest("fw_stat", "Beyond Measure", "Raise any stat to 100", "Stats have no ceiling. Past 100 each rank counts for half.")
         .task(milestone("stat_100")).icon("minecraft:enchanted_golden_apple").optional().pay(25).at(5, 2.5));
      c.add(new Quest("fw_skill", "Mastery", "Raise a skill to level 10", "Casting carries a skill to level 5; Skill Runes carry it the rest of the way.")
         .task(milestone("skill_10")).icon("solo_leveling:skill_rune").optional().pay(25).at(7.5, 2.5));
      c.add(new Quest("fw_scroll", "Borrowed Techniques", "Learn a boss skill", "Raid bosses, the Citadel and the descent sometimes leave a Skill Scroll. It teaches you something of theirs, for good.")
         .task(milestone("boss_skill")).icon("solo_leveling:skill_scroll").optional().pay(25).at(10, 2.5));
      c.add(new Quest("fw_120", "Further", "Reach level 120", "Points enough to have every stat full.")
         .task(milestone("level_120")).icon("minecraft:diamond_block").optional().pay(25).reward(give("solo_leveling:reward_box", 2)).at(0, 5));
      c.add(new Quest("fw_150", "Further Still", "Reach level 150", "The floors below grow with you, so they never turn into a stroll.")
         .task(milestone("level_150")).icon("minecraft:netherite_block").optional().after("fw_120").pay(25).reward(give("solo_leveling:reward_box", 3)).at(2.5, 5));
      c.add(new Quest("fw_job", "Another Life", "Get a Job Change Rune", "Hold it to use it, choose another job and win its trial. You keep the old job until then.",
         "Craft one, or find it in the Citadel's last chests and with the bosses of the descent.")
         .task(item("solo_leveling:job_change_rune", 1)).icon("solo_leveling:job_change_rune").optional().pay(25).at(5, 5));
      c.add(new Quest("fw_grade", "S", "Get an S-grade material", "The best the world has. The Refinery can reach it too, at a price nobody pays twice.")
         .task(milestone("grade_s")).icon("sgexpansion:equilibrium_alloy_block").optional().pay(25).at(7.5, 5));
      c.add(new Quest("fw_beacons", "News from Home", "See a beacon burn, after the king is at rest",
         "Four towers stand in the ash, and each carries a great fire basket that was never used. Go and look at one now.")
         .task(milestone("beacons_after")).icon("minecraft:campfire").optional().pay(50).at(5, 7.5));
      c.add(new Quest("fw_table", "A Long Table", "Have everyone over, then tick this", "Cook a feast, set the table, invite the people you went down with.")
         .task(check()).icon("minecraft:cake").optional().pay(25).at(10, 5));
      book.add(c);

      book.add(table(new Chapter("reading", "The Reading List", "Everything anybody left lying about.", "minecraft:written_book").group(READING), "## The Reading List"));
      book.add(questions());
      book.add(vigil());
      book.add(lords());
      book.add(table(new Chapter("valley", "The Town That Isn't There", "Mind the doorsteps.", "minecraft:chiseled_stone_bricks").group(WORLD), "## The Town That"));

      // ================================================================ the hunter

      c = new Chapter("gates", "Gates, Raids and Ranks", "What the System sends you, and how it ranks you.", "minecraft:ender_eye").group(WORLD);
      c.add(new Quest("ga_gate", "Timed Gates", "Clear a gate", "From level 10 a gate opens near you every half hour or so. Step in, survive the waves, beat the Gate Lord. Ignore it and it goes away, or breaks open.")
         .task(milestone("gate_cleared")).icon("minecraft:ender_eye").pay(10).at(0, 0));
      c.add(new Quest("ga_gates10", "Regular Custom", "Clear 10 gates", "Red gates are rarer, longer and richer.")
         .task(milestone("gates_10")).icon("minecraft:ender_pearl").after("ga_gate").pay(25).at(2.5, 0));
      c.add(new Quest("ga_sealed", "Sealed Gates", "Clear a sealed gate", "Some gates stand out in the world and wait. Behind each ring is a place of its own, forty-eight in all, eight to a rank. The ring is dressed in what lies behind it.",
         "A wipe sends you back to the moment you entered.")
         .task(milestone("sealed_gate_cleared")).icon("minecraft:crying_obsidian").pay(25).at(5, 0));
      c.add(new Quest("ga_sealed5", "Lords of Nothing", "Clear 5 sealed gates", "A wipe sends you back to the moment you entered, so it is safe to try one above your rank. Once.")
         .task(milestone("sealed_5")).icon("minecraft:obsidian").after("ga_sealed").pay(50).reward(give("solo_leveling:skill_rune", 1)).at(7.5, 0));
      c.add(new Quest("ga_raid", "Raids", "Clear a raid", "Walk into almost any dungeon and the System offers it as a raid. The board's Raids page lists the ones you know.")
         .task(milestone("raid_cleared")).icon("minecraft:wither_skeleton_skull").pay(10).at(0, 2.5));
      c.add(new Quest("ga_raids10", "Raider", "Clear 10 raids", "Strongest guards, best chests: check a raid's rank before you go in.")
         .task(milestone("raids_10")).icon("minecraft:iron_sword").after("ga_raid").pay(25).at(2.5, 2.5));
      c.add(new Quest("ga_raids50", "Nothing Left Standing", "Clear 50 raids", "Dungeons somewhere are telling stories about you.")
         .task(milestone("raids_50")).icon("minecraft:netherite_sword").after("ga_raids10").optional().pay(50).reward(give("solo_leveling:reward_box", 2)).at(5, 2.5));
      c.add(new Quest("ga_hunts10", "Tracker", "Finish 10 hunts", "They come to you, wherever you live.")
         .task(milestone("hunts_10")).icon("minecraft:spectral_arrow").pay(25).at(7.5, 2.5));
      c.add(new Quest("ga_rank_c", "C Rank", "Reach C rank", "From level 25, with a boss raid cleared. Take the trial from the Status page.")
         .task(milestone("rank_c")).icon("minecraft:lapis_lazuli").pay(20).at(0, 5));
      c.add(new Quest("ga_rank_b", "B Rank", "Reach B rank", "From level 40. Each rank asks for the boss of a harder raid first.")
         .task(milestone("rank_b")).icon("minecraft:amethyst_shard").after("ga_rank_c").pay(30).reward(give("solo_leveling:reward_box", 1)).at(2.5, 5));
      c.add(new Quest("en_rank_s", "S Rank", "Reach S rank", "From level 80. There is no rank above it, and few beside it.")
         .task(milestone("rank_s")).icon("minecraft:nether_star").after("ga_rank_b").pay(50).reward(give("solo_leveling:skill_rune", 2)).at(5, 5));
      c.add(new Quest("ga_party", "Strength in Numbers", "Make or join a party", "Up to four hunters share XP, answer each other's calls and ride the lift together. Playing alone is just as valid.")
         .task(milestone("party_joined")).icon("minecraft:player_head").optional().pay(10).at(7.5, 5));
      book.add(c);

      // the programme: one page for each step of it, from the script's table
      table(c, "## Gates, Raids");
      for (Quest quest : c.quests) {
         if (GATE_ICONS.containsKey(quest.key)) {
            quest.icon(GATE_ICONS.get(quest.key));
            if (quest.key.matches("ga_kinds(24|48)")) {   // no line up to ga_sealed: it would cross three rows
               quest.after(quest.key.equals("ga_kinds24") ? "ga_kinds8" : "ga_kinds24");
            }
         }
      }

      c = new Chapter("jobs", "Five Ways to Fight", "Pick one at level 40. Read about all of them first.", "minecraft:armor_stand").group(HUNTER);
      c.add(beat(new Quest("ga_job", "A Job", "Choose a job",
         "At level 40 the System offers five jobs, each won by a short trial. A job is at full strength only in its own style: with any other weapon it does 40% of the damage.",
         "Before 40 you can use everything at full strength. Try a bow, a wand and a big axe before you decide."))
         .task(milestone("job_chosen")).icon("minecraft:book").pay(25).at(5, 0));
      String[][] jobs = {
         {"blade_dancer", "Blade Dancer", "silentgear:dagger", "Fast blades and long combos. Ribbon Cut goes through people; Mirrorstep makes them miss."},
         {"berserker", "Berserker", "sgexpansion:battleaxe", "Hits harder the closer it is to dying. Ruinous Blow is best saved for when things look bad."},
         {"mage", "Mage", "sgexpansion:staff", "The hardest hits in the game and the least health to take one. Keep things away from you, or freeze them with Rimebind."},
         {"ranger", "Ranger", "minecraft:bow", "Bows and crossbows, half as strong again. Fanfire looses a whole fan of arrows at once; up close, all of them hit."},
         {"guardian", "Guardian", "minecraft:shield", "Armour, health, and shields for the whole party. Holy spells count as its own style, so a paladin works."}};
      for (int i = 0; i < jobs.length; i++) {
         c.add(new Quest("jo_" + jobs[i][0], jobs[i][1], "Become a " + jobs[i][1], jobs[i][3])
            .task(milestone("job_" + jobs[i][0])).icon(jobs[i][2]).optional().after("ga_job").pay(20).at(i * 2.5, 2.5));
      }
      // owner, 2026-12-26: magic goes through Silent Gear (docs/MAGIC.md). The keys, and with them the ids and everybody's progress, are the old ones
      c.add(new Quest("jo_wand", "Magic, Step One", "Make a staff", "A Silent Gear staff is the one weapon spells are cast with. Its materials decide the element: Inferno burns, Tide freezes, Storm strikes, Abyss is arcane.")
         .task(item("sgexpansion:staff", 1)).icon("sgexpansion:staff").pay(10).at(0, 5));
      c.add(new Quest("jo_stones", "Magic, Step Two", "Get a job rune", "Job runes hold what robes and plate used to: fire, frost, holy, the bow, the blade. Set one into a piece of Silent Gear at an anvil. Two or four of the same kind, worn together, do more.",
         "Have an old robe or wand left? Hold it: the text says which rune it can become.")
         .task(milestone("job_rune")).icon("sgexpansion:rune_slate").pay(10).at(2.5, 5));
      c.add(new Quest("jo_binding", "Magic, Step Three", "Learn a spell", "Spells are learned from scrolls, once and for good. Pick some for your staff and cast them with the number keys. They cost mana, not stones.")
         .task(milestone("spell_learned")).icon("spell_engine:spell_scroll").pay(10).at(5, 5));
      c.add(new Quest("jo_archer", "Better Bows", "Make a Silent Gear bow", "Good materials make it draw faster and hit harder. An archer's rune in it opens skills such as Power Shot, Barrage and Rain of Arrows.")
         .task(item("silentgear:bow", 1)).icon("silentgear:bow").pay(10).at(7.5, 5));
      c.add(new Quest("jo_arms", "Heavier Things", "Make a warhammer", "Greatswords, battleaxes, warhammers and glaives hit slowly and hard. A warrior's rune, or a holy one, opens skills in them; light blades take a rogue's.")
         .task(item("sgexpansion:warhammer", 1)).icon("sgexpansion:warhammer").pay(10).at(10, 5));
      book.add(c);

      c = new Chapter("arms", "Arms of a Hunter", "Silent Gear, grades and the Refinery.", "silentgear:sword").group(HUNTER);
      c.add(new Quest("ar_blueprint", "Blueprints", "Make a sword blueprint", "The pack's best gear is Silent Gear: you make parts from materials and put them together. A blueprint is a part's plan, and you keep it.")
         .task(item("silentgear:sword_blueprint", 1)).icon("silentgear:sword_blueprint").pay(10).at(0, 0));
      c.add(new Quest("ar_sword", "Your Own Blade", "Build a Silent Gear sword", "A blade and a rod. The material decides everything, and mixing two can give you the best of both.")
         .task(item("silentgear:sword", 1)).icon("silentgear:sword").pay(10).at(2.5, 0));
      c.add(new Quest("ar_pickaxe", "Tools of the Trade", "Build a Silent Gear pickaxe", "Made the same way. A good one pays for itself: 100 ores are a level.")
         .task(item("silentgear:pickaxe", 1)).icon("silentgear:pickaxe").pay(10).at(5, 0));
      c.add(new Quest("ar_armour", "Plate and Mail", "Build a Silent Gear chestplate", "Armour comes from plates of any metal.")
         .task(item("silentgear:chestplate", 1)).icon("silentgear:chestplate").pay(10).at(7.5, 0));
      c.add(new Quest("ar_graded", "Graded Materials", "Get a graded material", "Bosses, raids and good chests give materials with a letter, E to S. Gear made from them is stronger and can carry System bonuses.")
         .task(milestone("graded_material")).icon("minecraft:iron_ingot").pay(15).at(0, 2.5));
      c.add(new Quest("ar_grade_a", "First Class", "Get an A-grade material", "In the Citadel and below, grade A armour stops up to 80% of a blow and S up to 90%. Anything less stops 70%.")
         .task(milestone("grade_a")).icon("minecraft:gold_ingot").after("ar_graded").pay(30).at(2.5, 2.5));
      c.add(new Quest("ar_refinery", "The System Refinery", "Build a System Refinery", "Raises a material one grade at a time.")
         .task(item("solo_leveling:refinery", 1)).icon("solo_leveling:refinery").pay(15).at(5, 2.5));
      c.add(new Quest("ar_refined", "Refining", "Refine a material", "Each step costs experience levels and Mana Vials, and the high ones can fail. Up to B is sensible. A is brave. S is a hobby.")
         .task(milestone("refined")).icon("solo_leveling:mana_vial_minor").pay(20).reward(give("solo_leveling:mana_vial_greater", 2)).at(7.5, 2.5));
      book.add(c);

      c = new Chapter("endgame", "The Great Hunts", "The old monsters of the world, and where to look for them.", "minecraft:dragon_head").group(HUNTER);
      String[][] hunts = {
         {"en_mzombie", "mutantmonsters:mutant_zombie", "Mutant Zombie", "minecraft:rotten_flesh", "Anywhere at night. It gets back up; burn it while it is down."},
         {"en_mcreeper", "mutantmonsters:mutant_creeper", "Mutant Creeper", "minecraft:creeper_head", "Anywhere at night. Bring a shield and some distance."},
         {"en_wrought", "mowziesmobs:ferrous_wroughtnaut", "Ferrous Wroughtnaut", "minecraft:iron_block", "Asleep in a chamber underground. Its armour is open only while it swings."},
         {"en_frostmaw", "mowziesmobs:frostmaw", "Frostmaw", "minecraft:snow_block", "Asleep in snowy country, and very attached to its crystal."},
         {"en_umvuthi", "mowziesmobs:umvuthi", "Umvuthi", "minecraft:sunflower", "The sun chief, in a grove in the savanna, among those who worship him."},
         {"en_lich", "bosses_of_mass_destruction:lich", "The Night Lich", "minecraft:blue_ice", "In a tower in the cold. He prefers to receive visitors at night."},
         {"en_blossom", "bosses_of_mass_destruction:void_blossom", "The Void Blossom", "minecraft:spore_blossom", "At the bottom of the deepest caves."},
         {"en_gauntlet", "bosses_of_mass_destruction:gauntlet", "The Gauntlet", "minecraft:nether_brick", "A fist without an owner, in the Nether."},
         {"en_elder", "minecraft:elder_guardian", "Elder Guardian", "minecraft:prismarine_shard", "Three to every ocean monument."},
         {"en_wither", "minecraft:wither", "The Wither", "minecraft:wither_skeleton_skull", "The only one here you have to build yourself."},
         {"en_monstrosity", "cataclysm:netherite_monstrosity", "Netherite Monstrosity", "minecraft:netherite_scrap", "In the soul blacksmith's forge, in the Nether."},
         {"en_harbinger", "cataclysm:the_harbinger", "The Harbinger", "minecraft:observer", "Switched off in an ancient factory. Leave it that way, or don't."},
         {"en_remnant", "cataclysm:ancient_remnant", "Ancient Remnant", "minecraft:chiseled_sandstone", "Under a cursed pyramid in the desert."},
         {"en_obsidilith", "bosses_of_mass_destruction:obsidilith", "The Obsidilith", "minecraft:obsidian", "It stands in the End and lets the sky do the fighting."},
         {"en_dragon", "minecraft:ender_dragon", "The Ender Dragon", "minecraft:dragon_head", "The oldest hunt of all."},
         {"en_warden", "minecraft:warden", "The Warden", "minecraft:sculk_shrieker", "You are not supposed to fight it. That has never stopped a hunter."}};
      for (int i = 0; i < hunts.length; i++) {
         c.add(new Quest(hunts[i][0], hunts[i][2], "Defeat it", hunts[i][4]).task(kill(hunts[i][1], 1)).icon(hunts[i][3]).optional().pay(i < 8 ? 15 : 25)
            .at((i % 8) * 1.75, (i / 8) * 1.75));
      }
      String[][] great = {
         {"en_herald", "cataclysm:scylla", "Scylla", "minecraft:lightning_rod", "A storm given a body, in the Acropolis out at sea. Leaves Storm Essence."},
         {"en_ignis", "cataclysm:ignis", "Ignis", "minecraft:magma_block", "Lord of the Burning Arena, in the Nether. Leaves Inferno Essence."},
         {"en_leviathan", "cataclysm:the_leviathan", "The Leviathan", "minecraft:heart_of_the_sea", "In the Sunken City, deep under the ocean. Leaves Tide Essence."},
         {"en_sovereign", "cataclysm:ender_guardian", "The Ender Guardian", "minecraft:end_crystal", "In the Ruined Citadel, in the End. Leaves Abyss Essence."},
         {"en_equilibrium", "cataclysm:maledictus", "Maledictus", "minecraft:soul_lantern", "In the Frosted Prison, long before anyone gave him a throne. Leaves an Equilibrium Core."}};
      for (int i = 0; i < great.length; i++) {
         Quest g = new Quest(great[i][0], great[i][2], "Defeat it", great[i][4]).task(kill(great[i][1], 1)).icon(great[i][3]).pay(40)
            .reward(give("solo_leveling:reward_box", 1)).at(i * 3.0 + 0.125, 4.75);
         c.add(beat(g));
      }
      book.add(c);
      book.addAll(sideBooks());
      voice(book);
      book = deal(book);
      if (!everything) {
         built(book);
      }
      line(book);
      return book;
   }

   /** One floor of the descent, one step further down the shaft: they lie one under the other, swinging a little. */
   static void floor(Chapter c, int n, String title, String icon, String text) {
      int down = (n - 1) % 10;
      Quest quest = new Quest("sp_" + n, title, "Clear floor " + n, text).story(1).task(milestone("spire_" + n)).icon(icon).pay(20)
         .at(down == 0 ? 0 : down % 2 == 0 ? -0.9 : 0.9, down * 1.5);
      if (n == 5 || n == 15) {
         quest.pay(40).reward(give("solo_leveling:reward_box", 1));
         quest.size = 1.5;
      }
      if (n != 11) {
         quest.after(n == 2 ? "sp_enter" : "sp_" + (n - 1));
      }
      quest.shape = "square";
      c.add(quest);
   }

   // ---------------------------------------------------------------- the words of docs/story/QUESTBOOK.md

   /** The pages that came with the second edition. */
   static final java.util.Set<String> NEW = new java.util.HashSet<>(List.of("cr_land85", "kw_lintels", "sp_pages1", "sp_pages2", "fw_beacons"));
   /** Pages whose place, Lord or event is not in the build: they are kept here and left out of the file. */
   static final List<String> WAITING = new ArrayList<>();

   private static List<String> script;

   /** The rows of a chapter's table, cell by cell, from its heading to the next one. */
   static List<String[]> rows(String heading) {
      try {
         if (script == null) {
            script = Files.readAllLines(Path.of("docs/story/QUESTBOOK.md"));
         }
      } catch (IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
      List<String[]> rows = new ArrayList<>();
      boolean in = false;
      for (String line : script) {
         if (line.startsWith("## ")) {
            in = line.startsWith(heading);
         } else if (in && line.startsWith("|") && line.contains("`")) {
            String[] cells = line.substring(1, line.lastIndexOf('|')).split("\\|");
            for (int i = 0; i < cells.length; i++) {
               cells[i] = cells[i].strip();
            }
            rows.add(cells);
         }
      }
      if (rows.isEmpty()) {
         throw new IllegalStateException("no table under " + heading);
      }
      return rows;
   }

   private static String first(String cell, String pattern) {
      java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern).matcher(cell);
      return m.find() ? m.group(1) : null;
   }

   /** Bold as the script writes it, in the book's own marks. */
   private static String marks(String text) {
      return text.replaceAll("\\*\\*([^*]+)\\*\\*", "&l$1&r");
   }

   /** The porter's grey line on every page of the story: it takes the place of the page's old one. */
   static void voice(List<Chapter> book) {
      Map<String, Quest> pages = new LinkedHashMap<>();
      book.forEach(c -> c.quests.forEach(quest -> pages.put(quest.key, quest)));
      for (String heading : List.of("## I. First Steps", "## II. The lands", "## III. Fires", "## IV. The Infirmary")) {
         for (String[] row : rows(heading)) {
            say(pages, first(row[0], "`([a-z]+_\\w+)`"), first(row[1], "^\\*(.+)\\*"));
         }
      }
      say(pages, "kw_lintels", "Good stone. It had been used before.");
      say(pages, "sp_pages1", "I did say it was a long night.");
      say(pages, "sp_pages2", "The last one is addressed to you.");
      say(pages, "fw_open", "Round finished.");
   }

   /** The seven acts (QUESTBOOK.md, "THE STORY"): pages of today moved over with their words, and new ones. */
   static final List<String> ACTS = List.of("I", "II", "III", "IV", "V", "VI", "VII");

   private static final Map<String, String> STORY_ICONS = map("st_page", "minecraft:written_book", "st_gate", "minecraft:ender_eye", "st_sealed", "minecraft:crying_obsidian",
      "st_lords3", "minecraft:black_candle", "st_lords6", "minecraft:black_candle", "st_cortege", "minecraft:soul_lantern", "st_captain", "minecraft:iron_helmet",
      "st_barrow", "minecraft:moss_block", "st_floor1", "minecraft:light_blue_bed", "st_floor5", "minecraft:white_bed", "st_floor10", "minecraft:red_bed",
      "st_floor15", "minecraft:purple_bed", "st_floor19", "minecraft:gray_bed", "st_floor20", "minecraft:white_tulip", "st_kneel", "minecraft:white_carpet");

   /** Deals the pages out: the acts take theirs, what stays closes up its rows, and the chapters go into the book's order. */
   static List<Chapter> deal(List<Chapter> book) {
      Map<String, Chapter> files = new LinkedHashMap<>();
      Map<String, Quest> pages = new LinkedHashMap<>();
      book.forEach(c -> files.put(c.file, c));
      book.forEach(c -> c.quests.forEach(quest -> pages.put(quest.key, quest)));
      List<Chapter> dealt = new ArrayList<>();
      for (String n : ACTS) {
         String heading = "## Act " + n + ". ";
         String title = null, about = null;
         for (int i = 0; i < script.size(); i++) {
            if (script.get(i).startsWith(heading)) {
               title = first(script.get(i), "^## (Act .+) \\(`");
               about = script.get(i + 1);
            }
         }
         Chapter act = new Chapter("story" + (ACTS.indexOf(n) + 1), title, first(about, "^\\*(.+?)\\* Icon"), first(about, "Icon `([\\w:]+)`")).group(STORY);
         for (String[] row : rows(heading)) {
            String key = first(row[0], "`(\\w+)`");
            if (!row[1].contains(" · ")) {
               continue;   // the words of the pages that come from chapters not built yet, further down
            }
            String[] name = row[1].split(" · ", 2);
            Quest quest = pages.get(key);
            if (quest == null) {
               String[] told = wordsOf(key);
               String[] text = (told == null ? row[2] : told[1]).split("(?<=\\*) / ", 2);
               quest = new Quest(key, name[0], name[1], first(text[0], "^\\*(.+)\\*$"), "", marks(text[1])).story(1).pay(told == null ? 10 : Integer.parseInt(told[3]))
                  .icon(told == null ? STORY_ICONS.get(key) : told[2].replace("`", ""));
               for (String task : row[3].split(", ")) {
                  quest.task(milestone(task.replace("`", "")));
               }
               NEW.add(key);
            } else {
               quest.title = name[0];
               quest.subtitle = name[1];
               for (Chapter c : book) {
                  c.quests.remove(quest);
               }
               if (quest.after.contains("sp_20")) {
                  quest.after.clear();
               }
            }
            if (row.length > 3 && !row[row.length - 1].isEmpty()) {
               List<String> more = new ArrayList<>(quest.text);
               more.add("");
               more.add(marks(row[row.length - 1]));
               quest.text = more;
            }
            quest.optional = false;
            act.quests.add(beat(quest));
         }
         dealt.add(act);
      }
      pages.get("sp_enter").waits("kw_cleared");
      TURNS.forEach((key, before) -> pages.get(key).waits(before));
      for (int n = 2; n <= 20; n++) {
         pages.get("sp_" + n).waits(n == 2 ? "sp_enter" : "sp_" + (n - 1));
      }
      Chapter steps = files.get("awakening"), road = files.get("crown"), fires = files.get("kingswake"), forever = files.get("forever");
      steps.quests.addAll(road.quests);
      steps.quests.sort(java.util.Comparator.comparingInt(quest -> FIRST_STEPS.indexOf(quest.key)));
      for (int i = 0; i < steps.quests.size(); i++) {
         Quest quest = steps.quests.get(i).at(i % 4 * 2.5, i / 4 * 2.5);
         quest.shape = null;   // six sides are the story's
         quest.size = 0;
      }
      for (int i = 0; i < fires.quests.size(); i++) {
         fires.quests.get(i).at(i * 2.5, 0);
      }
      forever.quests.forEach(quest -> quest.at(quest.x, quest.y - 2.5));
      for (String file : ORDER) {
         dealt.add(files.remove(file));
      }
      files.remove("crown");
      if (!files.isEmpty()) {
         throw new IllegalStateException("no place in the book for " + files.keySet());
      }
      for (Chapter c : dealt) {   // a line only between two pages of one chapter
         c.quests.forEach(quest -> quest.after.removeIf(key -> c.quests.stream().noneMatch(other -> other.key.equals(key))));
      }
      return dealt;
   }

   /** The side pages of the two chapters of floors, each with the floor it belongs to: none tells of a floor nobody has seen. */
   static final Map<String, String> TURNS = map("sp_rank_a", "sp_enter", "tr_together", "sp_enter", "tr_solo", "sp_enter", "tr_swift", "sp_enter", "sp_pages1", "sp_10", "tr_surgeon", "sp_10",
      "sp_level100", "sp_11", "sp_pages2", "sp_20", "tr_patient", "sp_20");

   static final List<String> FIRST_STEPS = List.of("aw_level5", "aw_stats", "aw_skill", "aw_rank_d", "aw_daily", "aw_streak", "aw_home", "cr_hunt", "cr_nether", "cr_level50", "cr_end");
   /** The chapters after the acts. */
   static final List<String> ORDER = List.of("vigil", "lords", "valley", "kingswake", "spire", "patient", "gates", "reading", "questions", "awakening", "jobs", "arms", "endgame",
      "lands", "exploring", "dragonkind", "smithing", "work", "cooking", "forever");

   private static String[] wordsOf(String key) {
      for (String[] row : rows("## Act VII. ")) {
         if (row[0].equals("`" + key + "`") && !row[1].contains(" · ")) {
            return row;
         }
      }
      return null;
   }

   /** Each act is one line of the pages that are there; what is not built leaves no hole, not even in the acts' numbers, and the last page names the next act. */
   static void line(List<Chapter> book) {
      for (int n = 0; n < book.size() && book.get(n).group.equals(STORY); n++) {
         book.get(n).title = book.get(n).title.replaceFirst("^Act \\w+", "Act " + ACTS.get(n));
      }
      for (int n = 0; n < book.size() && book.get(n).group.equals(STORY); n++) {
         Chapter act = book.get(n);
         String before = null;
         for (int i = 0; i < act.quests.size(); i++) {
            Quest quest = act.quests.get(i).at(i * 2.5, 0);
            quest.after.clear();
            if (before != null) {
               quest.after(before);
            }
            if (act.file.equals("story6") || act.file.equals("story7") && !quest.hidden) {
               quest.waits(before != null ? before : act.file.equals("story6") ? "kw_cleared" : "st_floor20");
            }
            if (!quest.key.equals("lo_seventh") && !quest.key.equals("fw_beacons")) {
               before = quest.key;   // a riddle that may stay open for ever holds nobody up, nor does a basket that may be out of the way: the last page asks for the last floor only
            }
         }
         Quest last = act.quests.getLast();
         last.size = 2.0;
         if (book.get(n + 1).group.equals(STORY)) {
            List<String> text = new ArrayList<>(last.text);
            text.add("");
            text.add("&7→ " + book.get(n + 1).title);
            last.text = text;
         }
      }
   }

   private static void say(Map<String, Quest> pages, String key, String line) {
      Quest quest = pages.get(key);
      if (quest == null || line == null) {
         throw new IllegalStateException("no page or no line for " + key);
      }
      List<String> text = new ArrayList<>(quest.text.subList(quest.story, quest.text.size()));
      if (!text.isEmpty() && !text.getFirst().isEmpty()) {
         text.addFirst("");
      }
      text.addFirst(line);
      quest.text = text;
      quest.story = 1;
   }

   /** A whole chapter from its table: key and shape, title and subtitle, text, then task, icon, pay and place wherever they stand. */
   static Chapter table(Chapter c, String heading) {
      for (String[] row : rows(heading)) {
         String key = first(row[0], "`(\\w+)`");
         String[] name = row[1].split(" · ", 2);
         String[] text = row[2].split("(?<=\\*) / ", 2);
         Quest quest = new Quest(key, name[0].replace("*", ""), name[1], first(text[0], "^\\*(.+)\\*$"), "", marks(text[1])).story(1);
         for (int i = 3; i < row.length; i++) {
            String cell = row[i];
            if (cell.matches("`minecraft:\\w+`")) {
               quest.icon(cell.replace("`", ""));
            } else if (cell.matches("`\\w+`")) {
               quest.task(milestone(cell.replace("`", "")));
            } else if (cell.matches("-?[\\d.]+, -?[\\d.]+")) {
               String[] at = cell.split(", ");
               quest.at(Double.parseDouble(at[0]), Double.parseDouble(at[1]));
            } else {
               String[] pay = cell.split(", ");
               quest.pay(Integer.parseInt(pay[0]));
               for (int r = 1; r < pay.length; r++) {
                  quest.reward(give(pay[r].contains("Skill Rune") ? "solo_leveling:skill_rune" : "solo_leveling:reward_box", Integer.parseInt(pay[r].split(" ")[0])));
               }
            }
         }
         for (String shape : List.of("hexagon", "gear", "octagon")) {
            if (row[0].contains(shape)) {
               quest.shape = shape;
               quest.size = shape.equals("gear") ? 1.25 : 1.5;
            }
         }
         if (c.file.equals("reading")) {
            leaf(quest).icon(READ_ICONS.get(key));
         }
         String size = first(row[0], "size ([\\d.]+)");
         if (size != null) {
            quest.size = Double.parseDouble(size);
         }
         NEW.add(key);
         c.add(quest);
      }
      return c;
   }

   /** What each page of the ash asks for; a page comes into the file with its place, once that is a milestone. */
   static final Map<String, String> ASH = map("va_ten", "places_10", "va_all", "places_all", "va_arch", "place_broken_arch", "va_tower", "place_sunken_tower", "va_trees", "place_petrified_giants",
      "va_bastion", "place_fallen_bastion", "va_town", "place_waiting_town", "va_quarry", "place_headstone_quarry", "va_cistern", "place_cistern_deep", "va_king", "place_unfinished_king",
      "va_aqueduct", "place_dry_aqueduct", "va_mills", "place_windmill_row", "va_fort", "place_breakers_fort", "va_chapel", "place_bone_chapel", "va_ring", "ring_mile", "va_table", "black_table",
      "va_cut", "long_cut", "va_rest", "terraces_and_bed");

   static Chapter vigil() {
      Chapter c = table(new Chapter("vigil", "The Ashen Vigil", "A funeral is waiting in the ash.", "minecraft:soul_lantern").group(WORLD), "## The Ashen Vigil");
      c.quests.forEach(quest -> quest.task(milestone(java.util.Objects.requireNonNull(ASH.get(quest.key), quest.key))));
      return c;
   }

   /** One page for each Lord of the ash; each comes into the file with its Lord, once lord_<name> is a milestone. */
   static Chapter lords() {
      Chapter c = table(new Chapter("lords", "The Lords of the Ash", "Six of them are out in the ash.", "minecraft:black_banner").group(WORLD), "## The Lords of the Ash");
      for (Quest quest : c.quests) {
         quest.task(milestone(quest.key.replaceFirst("^lo_", "lord_")));
         if (quest.shape == null) {
            quest.shape = "octagon";
            quest.size = Math.max(quest.size, 1.5);
         }
      }
      return c;
   }

   /** Eleven riddles in three rows, a page above and one below. The pages ask; the answers are the System's own (Lore.QUESTIONS), never here. */
   static Chapter questions() {
      Chapter c = new Chapter("questions", "Eleven Questions", "You need not ask. But some do.", "minecraft:spyglass").group(READING);
      c.add(beat(new Quest("qu_start", "Two Witnesses", "Read any two pieces",
         "They don't agree. They never do. That's how you know that somebody was there.",
         "",
         "Eleven things about this land can be worked out from what people left behind. Each page asks one.",
         "When you have read enough to know, a sealed answer waits in your Records. It is yours alone: guess first, or argue it out with your friends, and then open it. If you are stuck, the porter will give you a nudge there."))
         .story(1).task(milestone("lore_2")).icon("minecraft:spyglass").pay(10).at(3.75, 0));
      NEW.add("qu_start");
      String[] icons = {"minecraft:candle", "minecraft:oak_door", "minecraft:white_wool", "minecraft:paper", "minecraft:shears", "minecraft:painting", "minecraft:sponge", "minecraft:redstone",
         "minecraft:ender_eye", "minecraft:bell", "minecraft:name_tag"};
      Quest all = new Quest("qu_all", "Case Closed", "All eleven", "I have kept this desk for a long time, and nobody ever put it together. I had only the pieces myself.").story(1);
      for (String[] row : rows("## Eleven Questions")) {
         String key = first(row[0], "^`(qu_\\d+)`$");
         if (key == null) {
            continue;
         }
         int i = Integer.parseInt(key.substring(3)) - 1;
         java.util.regex.Matcher m = java.util.regex.Pattern.compile("^\\*\\*(.+)\\*\\* · ([^\"]+) \"(.+)\"$").matcher(row[1]);
         if (!m.find()) {
            throw new IllegalStateException("cannot read " + key);
         }
         c.add(leaf(new Quest(key, m.group(1), m.group(2), m.group(3))).story(1).task(milestone("lore_q" + (i + 1))).icon(icons[i]).pay(25)
            .at(i < 8 ? i % 4 * 2.5 : 1.25 + (i - 8) * 2.5, 2.5 + i / 4 * 2.5));
         NEW.add(key);
         all.task(milestone("lore_q" + (i + 1)));
         all.after(key);
      }
      NEW.add("qu_all");
      c.add(beat(all).icon("minecraft:writable_book").pay(100).reward(give("solo_leveling:skill_rune", 2)).reward(give("solo_leveling:reward_box", 2)).at(3.75, 10));
      return c;
   }

   static final Map<String, String> GATE_ICONS = map("ga_kinds8", "minecraft:paper", "ga_kinds24", "minecraft:map", "ga_kinds48", "minecraft:red_banner",
      "ga_rank_s_gate", "minecraft:end_crystal", "ga_kept", "minecraft:amethyst_shard");

   /** What each page of the reading list shows: the thing its pieces are written on, or where they lie. */
   static final Map<String, String> READ_ICONS = map("re_first", "minecraft:book", "re_leaves", "minecraft:paper", "re_fires", "minecraft:campfire",
      "re_ash", "minecraft:gray_dye", "re_ash_all", "minecraft:soul_lantern", "re_house", "minecraft:lectern", "re_house_all", "minecraft:chiseled_bookshelf",
      "re_floors", "minecraft:written_book", "re_town", "minecraft:oak_sign", "re_fifty", "minecraft:bookshelf", "re_all", "minecraft:enchanted_book");

   /** The milestones of the questions that nobody could answer yet, as one of their pieces lies nowhere. */
   static List<String> openQuestions() {
      try {
         Path lore = Path.of("src/main/resources/data/solo_leveling/lore");
         java.util.Set<String> missing = new java.util.HashSet<>();
         java.util.regex.Pattern.compile("\"id\": \"(\\w+)\"[^}]*\"built\": false").matcher(Files.readString(lore.resolve("pieces.json"))).results().forEach(m -> missing.add(m.group(1)));
         List<String> open = new ArrayList<>();
         java.util.regex.Pattern.compile("\"n\": (\\d+), \"pieces\": \\[([^]]*)]").matcher(Files.readString(lore.resolve("questions.json"))).results()
            .filter(m -> java.util.Arrays.stream(m.group(2).replace("\"", "").split(", ")).filter(id -> !(m.group(1).equals("4") && id.equals("v24")))   // asked without its last witness until the cistern stands, as in Lore
                  .anyMatch(missing::contains)).forEach(m -> open.add("milestone/lore_q" + m.group(1)));
         return open;
      } catch (IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
   }

   /** Takes out every page whose milestone the mod does not have yet, and every question with a piece still missing: what is not built cannot be asked for. */
   static void built(List<Chapter> book) {
      List<String> open = openQuestions();
      for (Chapter c : book) {
         c.quests.removeIf(quest -> {
            boolean waits = NEW.contains(quest.key) && quest.tasks.stream().map(t -> t.fields().getOrDefault("advancement", "")).filter(a -> a.contains("solo_leveling:"))
               .map(a -> a.replace("\"", "").split(":")[1]).anyMatch(a -> open.contains(a) || !Files.exists(Path.of("src/main/resources/data/solo_leveling/advancement/" + a + ".json")));
            if (waits) {
               WAITING.add(quest.key);
            }
            return waits;
         });
      }
      // a chapter begins with three pages, that of the Lords with two; until then what it has is left out too, though its milestones already count
      book.removeIf(c -> {
         boolean few = !c.group.equals(STORY) && c.quests.size() < (c.file.equals("lords") ? 2 : 3);
         if (few) {
            c.quests.forEach(quest -> WAITING.add(quest.key));
         }
         return few || c.quests.isEmpty();
      });
      if (!WAITING.isEmpty()) {
         System.out.println("not built yet, left out: " + String.join(" ", WAITING));
      }
   }

   /** The 209 keys of the first edition (21 December): a page that keeps its key keeps everybody's progress. */
   static List<String> keysOfOld() throws IOException {
      return Files.readAllLines(Path.of("tools/questbook-first-edition.txt"));
   }

   // ---------------------------------------------------------------- side books (docs/QUESTS.md, quiz round 3)

   static List<Chapter> sideBooks() {
      List<Chapter> side = new ArrayList<>();

      // every Silent Gear station, then the expansion's four elemental stations and the grinder
      Chapter c = new Chapter("smithing", "The Smithy", "Every Silent Gear station and what it is for.", "silentgear:gear_smithing_table");
      c.add(new Quest("sm_grader", "Material Grader", "Grade a material",
         "Feed it a material and a catalyst. Each grade, up to MAX, adds to every stat the material gives the gear.",
         "This is Silent Gear's own grading. The System's E to S grades come from bosses and dungeons instead.")
         .task(adv("silentgear:material_grader")).icon("silentgear:material_grader"));
      c.add(new Quest("sm_salvager", "Salvager", "Salvage some gear",
         "Breaks finished gear back into parts and materials. Broken or outgrown gear is never wasted.")
         .task(adv("silentgear:salvager")).icon("silentgear:salvager"));
      c.add(new Quest("sm_forge", "Alloy Forge", "Build an Alloy Forge",
         "Melts metals together into alloys: Crimson Steel, Azure Electrum, Tyrian Steel and the rest.")
         .task(item("silentgear:alloy_forge", 1)).icon("silentgear:alloy_forge"));
      c.add(new Quest("sm_charger", "Starlight Charger", "Build a Starlight Charger",
         "Charges gear and materials with starlight at night. Charged gear gains its traits' full strength.")
         .task(item("silentgear:starlight_charger", 1)).icon("silentgear:starlight_charger"));
      c.add(new Quest("sm_grinder", "Salvage Grinder", "Build a Salvage Grinder",
         "The expansion's grinder: salvage by the hopperful. Feed it from above, collect underneath.")
         .task(item("sgexpansion:salvage_grinder", 1)).icon("sgexpansion:salvage_grinder"));
      Quest storm = c.add(new Quest("sm_anvil", "Conductive Anvil", "Forge with a bolt of lightning",
         "Its Stormite comes from mountain peaks. Work it in a thunderstorm: the lightning does the forging.")
         .task(adv("sgexpansion:storm_station")).icon("sgexpansion:conductive_anvil").at(0, 3.5));
      Quest abyss = c.add(new Quest("sm_crucible", "Abyssal Crucible", "Alloy with a shriek",
         "Abyssium hides in the deep dark. The crucible only works when a shrieker cries nearby.")
         .task(adv("sgexpansion:abyss_station")).icon("sgexpansion:abyssal_crucible").at(1.75, 3.5));
      Quest inferno = c.add(new Quest("sm_kiln", "Infernal Kiln", "Quench over lava",
         "Infernite is a Nether ore. Set the kiln over lava and let it burn for ten seconds.")
         .task(adv("sgexpansion:inferno_station")).icon("sgexpansion:infernal_kiln").at(3.5, 3.5));
      Quest tide = c.add(new Quest("sm_basin", "Tidal Basin", "Work it under water",
         "Prismatic coral grows on deep ocean reefs. Sink the basin and leave it under water for fifteen seconds.")
         .task(adv("sgexpansion:tide_station")).icon("sgexpansion:tidal_basin").at(5.25, 3.5));
      Quest balance = c.add(new Quest("sm_equilibrium", "Perfect Balance", "Make Equilibrium Alloy",
         "Storm, abyss, flame and tide fused into one. The finest metal the smithy can make.")
         .task(adv("sgexpansion:equilibrium_alloy"))
         .icon("sgexpansion:equilibrium_alloy_block").at(2.625, 5.25)
         .reward(give("solo_leveling:mana_vial_supreme", 2)).reward(give("solo_leveling:reward_box", 2)).pay(40));
      side.add(c);

      // honest work: the seven trades, all paid by the System
      c = new Chapter("work", "Honest Work", "You can level without lifting a sword.", "minecraft:iron_pickaxe");
      String[][] trades = {{"mining", "Miner", "minecraft:iron_pickaxe", "100 ores are a level, whatever level you are, with no daily limit. Ore you placed yourself does not count."},
         {"smithing", "Smith", "minecraft:anvil", "Ten of your best pieces, crafted or repaired, are a level."}, {"farming", "Farmer", "minecraft:wheat", "200 ripe crops are a level, up to two levels a day."},
         {"cooking", "Cook", "minecraft:furnace", "400 things smelted or cooked are a level, up to one a day."}, {"fishing", "Angler", "minecraft:fishing_rod", "40 catches are a level. Bring a book."},
         {"logging", "Woodcutter", "minecraft:iron_axe", "250 logs are a level."}, {"taming", "Keeper", "minecraft:lead", "Ten animals tamed, or thirty bred, are a level."}};
      for (int i = 0; i < trades.length; i++) {
         c.add(new Quest("wo_" + trades[i][0], trades[i][1], "Reach level 5 in this trade", trades[i][3], "Each trade has its own level and a perk that grows with it. See the Work page.")
            .task(milestone("work_" + trades[i][0])).icon(trades[i][2]).pay(20).at(i * 1.75, 0));
      }
      c.add(new Quest("wo_ore", "Closer Is Richer", "Mine diamonds, then keep going", "The nearer the centre, the more each ore gives. Mining trips inward pay twice: in ore and in danger.")
         .task(item("minecraft:diamond", 16)).icon("minecraft:diamond_ore").at(1.75, 2.5));
      c.add(new Quest("wo_villager", "Fair Trade", "Trade with a villager", "Trading pays System XP as well.")
         .task(adv("minecraft:adventure/trade")).icon("minecraft:emerald").at(5.25, 2.5));
      c.add(new Quest("wo_breed", "Two by Two", "Breed any animal", "The start of a very long and very peaceful career.")
         .task(adv("minecraft:husbandry/breed_an_animal")).icon("minecraft:hay_block").at(8.75, 2.5));
      side.add(c);

      // hunter meals: Farmer's Delight and Croptopia, plain food to feasts
      c = new Chapter("cooking", "Hunter's Kitchen", "Good food keeps a hunter on their feet.", "farmersdelight:cooking_pot");
      c.add(new Quest("co_knife", "A Kitchen Knife", "Make a knife",
         "Knives cut crops, meat and fish into ingredients, and get more from every animal.")
         .task(item("farmersdelight:flint_knife", 1)).icon("farmersdelight:iron_knife"));
      c.add(new Quest("co_board", "Cutting Board", "Make a cutting board",
         "Place it, put food on it and cut with your knife.")
         .task(item("farmersdelight:cutting_board", 1)).icon("farmersdelight:cutting_board"));
      c.add(new Quest("co_pot", "The Cooking Pot", "Make a cooking pot",
         "Set it over a fire or a stove. Almost every hearty meal starts here.")
         .task(item("farmersdelight:cooking_pot", 1)).icon("farmersdelight:cooking_pot"));
      c.add(new Quest("co_soup", "Something Warm", "Cook a soup or stew",
         "Soups and stews give Comfort: you stop feeling the cold and shrug off slowness while you rest.")
         .task(item("farmersdelight:beef_stew", 1)).icon("farmersdelight:beef_stew"));
      c.add(new Quest("co_meal", "A Hunter's Meal", "Cook a hearty meal",
         "Hearty meals give Nourishment: your hunger stops draining while you heal. Eat one before a gate.")
         .task(item("farmersdelight:steak_and_potatoes", 1)).icon("farmersdelight:steak_and_potatoes"));
      c.add(new Quest("co_croptopia", "Further Afield", "Cook with Croptopia",
         "Croptopia's crops grow wild all over the world. Its frying pan and cooking pot open a hundred more dishes.")
         .task(item("croptopia:frying_pan", 1)).icon("croptopia:frying_pan"));
      c.add(new Quest("co_pizza", "Supreme Pizza", "Make a supreme pizza", "A party's worth of food in one dish.")
         .task(item("croptopia:supreme_pizza", 1)).icon("croptopia:supreme_pizza").optional());
      c.add(new Quest("co_feast", "A Feast", "Make a feast",
         "Feasts are placed on a table and served out a bowl at a time. Enough for a whole raid party.")
         .task(item("farmersdelight:roast_chicken_block", 1)).icon("farmersdelight:roast_chicken_block")
         .reward(give("solo_leveling:reward_box", 1)).pay(40));
      side.add(c);

      // the world: camps, raids by family, notable lands, the Nether and the End
      c = new Chapter("exploring", "The Wide World", "Every kind of raid, rare lands and other worlds.", "minecraft:filled_map");
      String[][] families = {{"undead", "The Restless Dead", "minecraft:skeleton_skull"}, {"beasts", "The Wild Hunt", "minecraft:bone"},
         {"constructs", "Broken Machines", "minecraft:iron_block"}, {"drakes", "Scale and Fang", "minecraft:dragon_breath"},
         {"frost", "Out of the Cold", "minecraft:blue_ice"}, {"flame", "Into the Fire", "minecraft:magma_block"},
         {"forest", "The Old Woods", "minecraft:moss_block"}, {"void", "Things from Elsewhere", "minecraft:ender_eye"}};
      List<String> raidKeys = new ArrayList<>();
      for (int i = 0; i < families.length; i++) {
         String f = families[i][0];
         Quest r = new Quest("ex_raid_" + f, families[i][1], "Clear a raid of " + f,
            "Every raided structure is held by one family of monsters. Clear one held by " + f + ".")
            .task(milestone("raid_" + f)).icon(families[i][2]).at((i % 4) * 1.75, (i / 4) * 1.75);
         c.add(r);
         raidKeys.add(r.key);
      }
      Quest allRaids = new Quest("ex_raids_all", "Seasoned Raider", "Clear a raid of every family",
         "Undead, beasts, constructs, drakes, frost, flame, forest and void: you have faced them all.")
         .task(check()).icon("minecraft:netherite_sword").at(7.0, 0.875)
         .reward(give("solo_leveling:reward_box", 2)).pay(40);
      allRaids.after.addAll(raidKeys);
      c.add(allRaids);
      String[][] lands = {{"terralith:moonlight_grove", "Moonlight Grove", "minecraft:glow_berries"},
         {"terralith:volcanic_peaks", "Volcanic Peaks", "minecraft:basalt"}, {"terralith:yellowstone", "Yellowstone", "minecraft:yellow_terracotta"},
         {"terralith:mirage_isles", "Mirage Isles", "minecraft:prismarine_crystals"}, {"terralith:sakura_valley", "Sakura Valley", "minecraft:cherry_sapling"},
         {"terralith:amethyst_canyon", "Amethyst Canyon", "minecraft:amethyst_cluster"},
         // Regions Unexplored (installed 2026-12-21, checklist A2)
         {"regions_unexplored:redwoods", "The Redwoods", "regions_unexplored:redwood_sapling"},
         {"regions_unexplored:prismachasm", "Prismachasm", "regions_unexplored:prismoss"},
         {"regions_unexplored:bioshroom_caves", "Bioshroom Caves", "regions_unexplored:blue_bioshroom"},
         {"regions_unexplored:wisteria_grove", "Wisteria Grove", "regions_unexplored:lavender_wisteria_sapling"},
         {"regions_unexplored:glistering_meadow", "Glistering Meadow", "regions_unexplored:glistering_bloom"},
         {"regions_unexplored:alpha_grove", "Alpha Grove", "regions_unexplored:alpha_grass_block"}};
      Chapter rare = new Chapter("lands", "Rare Lands", "Twelve places worth the walk.", "minecraft:cherry_sapling");
      for (int i = 0; i < lands.length; i++) {
         Quest l = new Quest("ex_land_" + lands[i][0].replace(':', '_'), lands[i][1], "Find " + lands[i][1],
            "One of the rare lands of this world.")
            .task(new Task("biome", map("biome", q(lands[i][0])))).icon(lands[i][2]).optional().at((i % 4) * 2.5, (i / 4) * 2.5);
         rare.add(l);
      }
      side.add(rare);
      Quest nether = c.add(new Quest("ex_nether", "The Nether", "Enter the Nether", "Fortresses, bastions and Infernite ore wait below.")
         .task(dimension("minecraft:the_nether")).icon("minecraft:netherrack").at(0, 4.5));
      c.add(new Quest("ex_fortress", "A Nether Fortress", "Find a Nether fortress")
         .task(adv("minecraft:nether/find_fortress")).icon("minecraft:nether_bricks").at(1.75, 4.5));
      c.add(new Quest("ex_bastion", "A Bastion", "Find a bastion remnant")
         .task(adv("minecraft:nether/find_bastion")).icon("minecraft:gilded_blackstone").at(3.5, 4.5));
      c.add(new Quest("ex_end", "The End", "Enter the End", "Find a stronghold, fill the portal and step through.")
         .task(dimension("minecraft:the_end")).icon("minecraft:end_stone").at(5.25, 4.5));
      c.add(new Quest("ex_city", "An End City", "Find an End city")
         .task(adv("minecraft:end/find_end_city")).icon("minecraft:purpur_block").at(7.0, 4.5));
      c.add(new Quest("ex_wings", "Wings", "Find an elytra")
         .task(adv("minecraft:end/elytra")).icon("minecraft:elytra").at(8.75, 4.5)
         .reward(give("solo_leveling:reward_box", 1)).pay(40));
      side.add(c);

      // every dragon: egg, hatch, tame; then the sets
      c = new Chapter("dragonkind", "Dragons", "Find, hatch, tame and ride every dragon of this world.", "saintsdragons:draconic_codex");
      c.add(new Quest("dr_meet", "Here Be Dragons", "Encounter a dragon", "Each kind lives in its own lands. You will know one when you see it.")
         .task(adv("saintsdragons:encounter_dragon")).icon("saintsdragons:dragon_encounter_icon").at(1.75, -2.5));
      c.add(new Quest("dr_scale", "Dragon Scale", "Get a dragon scale", "The start of everything dragon-made: binders, brushes and armour.")
         .task(adv("saintsdragons:acquire_dragon_scale")).icon("saintsdragons:dragon_scale_icon").at(5.25, -2.5));
      c.add(new Quest("dr_codex", "The Draconic Codex", "Craft the Draconic Codex", "Everything about every dragon: where it lives, what it eats, how to win it over.")
         .task(item("saintsdragons:draconic_codex", 1)).icon("saintsdragons:draconic_codex").at(8.75, -2.5));
      String[][] eggs = {{"ignivorus", "Ignivorus"}, {"cindervane", "Cindervane"}, {"raevyx", "Raevyx"}, {"atroxiia", "Atroxiia"},
         {"stegonaut", "Stegonaut"}, {"varasuchus", "Varasuchus"}, {"volitans", "Volitans"}};
      for (int i = 0; i < eggs.length; i++) {
         String k = eggs[i][0];
         Quest egg = new Quest("dk_egg_" + k, eggs[i][1] + " Egg", "Get " + a(eggs[i][1]) + eggs[i][1] + " egg", "Find one in its lands, or take one from a nest.")
            .task(adv("saintsdragons:acquire_" + k + "_egg")).icon("saintsdragons:" + k + "_egg").at(i * 1.75, 0);
         c.add(egg);
         c.add(new Quest("dk_hatch_" + k, "Hatch " + a(eggs[i][1]) + eggs[i][1], "Hatch it", "Keep the egg the way its kind likes until it hatches.")
            .task(adv("saintsdragons:hatch_" + k)).icon("saintsdragons:" + k + "_egg").at(i * 1.75, 1.75));
         c.add(new Quest("dk_tame_" + k, "Tame " + a(eggs[i][1]) + eggs[i][1], "Tame it", "Grown dragons can be tamed. The Codex says how.")
            .task(adv("saintsdragons:tame_" + k)).icon("saintsdragons:" + k + "_binder").at(i * 1.75, 3.5));
      }
      Quest nulljaw = c.add(new Quest("dk_tame_nulljaw", "Tame a Nulljaw", "Tame a Nulljaw", "The Nulljaw lays no egg you can carry. Tame one where it lives.")
         .task(adv("saintsdragons:tame_nulljaw")).icon("saintsdragons:nulljaw_binder").at(eggs.length * 1.75, 3.5));
      Quest all = new Quest("dk_all", "Master of Dragons", "Tame every kind of dragon", "Eight kinds of dragon, all of them yours.")
         .task(check()).icon("saintsdragons:dragon_binder_icon").at(6.125, 5.25)
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:reward_box", 2)).pay(40);
      for (String[] e : eggs) {
         all.after.add("dk_tame_" + e[0]);
      }
      all.after.add("dk_tame_nulljaw");
      c.add(all);
      Quest crucible = c.add(new Quest("dk_crucible", "Draconic Crucible", "Make a Draconic Crucible", "Dragon-made metal starts here: Dragonheart alloy and Worldroot.")
         .task(item("saintsdragons:draconic_crucible", 1)).icon("saintsdragons:draconic_crucible").at(0, 7.0));
      c.add(new Quest("dk_dragonheart", "Dragonheart Alloy", "Make Dragonheart alloy")
         .task(item("saintsdragons:dragonheart_alloy", 1)).icon("saintsdragons:dragonheart_alloy").at(1.75, 7.0));
      c.add(new Quest("dk_worldroot", "Worldroot", "Make a Worldroot ingot")
         .task(item("saintsdragons:worldroot_ingot", 1)).icon("saintsdragons:worldroot_ingot").at(3.5, 7.0));
      c.add(new Quest("dk_tempest", "Blood Tempest", "Wear the full Blood Tempest set")
         .task(adv("saintsdragons:blood_tempest_armor_set")).icon("saintsdragons:blood_tempest_chestplate").at(5.25, 7.0));
      c.add(new Quest("dk_lord", "Dragonlord", "Wear the full Dragonlord set", "The finest dragon-made armour there is.")
         .task(adv("saintsdragons:dragonlord_armor_set")).icon("saintsdragons:dragonlord_chestplate").at(7.0, 7.0)
         .reward(give("solo_leveling:mana_vial_supreme", 2)).pay(40));
      side.add(c);
      side.sort(java.util.Comparator.comparingInt(b -> List.of("lands", "exploring", "dragonkind", "smithing", "work", "cooking").indexOf(b.file)));
      return side;
   }

   // ---------------------------------------------------------------- SNBT

   static String q(String s) {
      return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
   }

   static Map<String, String> map(String... kv) {
      Map<String, String> m = new LinkedHashMap<>();
      for (int i = 0; i < kv.length; i += 2) {
         m.put(kv[i], kv[i + 1]);
      }
      return m;
   }

   /** A stable 16-digit hex id from a name, never zero. */
   static String id(String name) {
      long h = 1125899906842597L;
      for (char ch : ("sololeveling/" + name).toCharArray()) {
         h = 31 * h + ch;
      }
      h ^= h >>> 29;
      h *= 0xBF58476D1CE4E5B9L;
      h ^= h >>> 32;
      h &= Long.MAX_VALUE;   // positive: FTB Quests reads ids as signed numbers
      if (h == 0) {
         h = 1;
      }
      return String.format("%016X", h);
   }

   static String stack(String item) {
      return "{ count: 1, id: " + q(item) + " }";
   }

   /** Every page that is written: what one waits for must be among them. */
   static final java.util.Set<String> PAGES = new java.util.HashSet<>();

   /** Where a chapter opens that shows only its first pages for long: the book would open in the empty middle of all of them. */
   static final Map<String, String> FOCUS = map("spire", "sp_3", "patient", "sp_13", "story6", "st_floor10");

   static String chapter(Chapter c, String group, int order) {
      Map<String, String> keyToId = new LinkedHashMap<>();
      for (Quest quest : c.quests) {
         keyToId.put(quest.key, id("quest/" + quest.key));
      }
      StringBuilder b = new StringBuilder("{\n");
      b.append("\tdefault_hide_dependency_lines: false\n\tdefault_quest_shape: \"\"\n");
      if (FOCUS.containsKey(c.file)) {
         b.append("\tautofocus_id: ").append(q(id("quest/" + FOCUS.get(c.file)))).append("\n");
      }
      b.append("\tfilename: ").append(q(c.file)).append("\n");
      b.append("\tgroup: ").append(q(group)).append("\n");
      b.append("\ticon: ").append(stack(c.icon)).append("\n");
      b.append("\tid: ").append(q(id("chapter/" + c.file))).append("\n");
      b.append("\torder_index: ").append(order).append("\n");
      b.append("\tquest_links: [ ]\n\tquests: [\n");
      for (Quest quest : c.quests) {
         b.append("\t\t{\n");
         java.util.Set<String> before = new java.util.LinkedHashSet<>(quest.after);
         before.addAll(quest.waits);
         if (!before.isEmpty()) {
            b.append("\t\t\tdependencies: [");
            for (String dep : before) {
               // a page of another chapter: its deed itself (see below)
               String depId = keyToId.containsKey(dep) ? keyToId.get(dep) : quest.waits.contains(dep) && PAGES.contains(dep) ? id("task/" + dep + "/0") : null;
               if (depId == null) {
                  throw new IllegalStateException(quest.key + " depends on unknown " + dep);
               }
               b.append(q(depId)).append(", ");
            }
            b.append("]\n");
         }
         if (quest.waits.stream().anyMatch(dep -> !keyToId.containsKey(dep))) {
            // FTB counts a page, and its deed with it, only once every page before it is done, and one left out in another chapter
            // must not hide this one. A deed is "started" the moment it happens, though, and each of these is of one step.
            b.append("\t\t\tdependency_requirement: \"all_started\"\n");
         }
         if (quest.icon != null) {
            b.append("\t\t\ticon: ").append(stack(quest.icon)).append("\n");
         }
         b.append("\t\t\tid: ").append(q(keyToId.get(quest.key))).append("\n");
         if (quest.minDeps > 0) {
            b.append("\t\t\tmin_required_dependencies: ").append(quest.minDeps).append("\n");
         }
         if (quest.after.size() > 8 || !quest.after.containsAll(quest.waits)) {
            b.append("\t\t\thide_dependency_lines: true\n");   // a fan of lines over the pages between
         }
         if (!quest.waits.isEmpty()) {
            b.append("\t\t\thide_until_deps_complete: true\n");
         }
         if (quest.hidden) {
            b.append("\t\t\tinvisible: true\n");
         }
         if (quest.optional) {
            b.append("\t\t\toptional: true\n");
         }
         if (quest.shape != null) {
            b.append("\t\t\tshape: ").append(q(quest.shape)).append("\n");
         }
         if (quest.size > 0) {
            b.append("\t\t\tsize: ").append(quest.size).append("d\n");
         }
         if (!quest.rewards.isEmpty()) {
            b.append("\t\t\trewards: [\n");
            int i = 0;
            for (Reward r : quest.rewards) {
               b.append("\t\t\t\t{ id: ").append(q(id("reward/" + quest.key + "/" + i++))).append(", type: ").append(q(r.type()));
               r.fields().forEach((k, v) -> {
                  if (!k.equals("title")) {
                     b.append(", ").append(k).append(": ").append(v);
                  }
               });
               b.append(" }\n");
            }
            b.append("\t\t\t]\n");
         }
         b.append("\t\t\ttasks: [\n");
         int i = 0;
         for (Task t : quest.tasks) {
            b.append("\t\t\t\t{ id: ").append(q(id("task/" + quest.key + "/" + i++))).append(", type: ").append(q(t.type()));
            t.fields().forEach((k, v) -> b.append(", ").append(k).append(": ").append(v));
            if (t.type().equals("advancement") && quest.icon != null) {
               b.append(", icon: ").append(stack(quest.icon));
            }
            b.append(" }\n");
         }
         b.append("\t\t\t]\n");
         b.append("\t\t\tx: ").append(quest.x).append("d\n\t\t\ty: ").append(quest.y).append("d\n");
         b.append("\t\t}\n");
      }
      b.append("\t]\n");
      b.append("}\n");
      return b.toString();
   }

   /** Every word of the book, in the form FTB Quests keeps it. */
   static String lang(List<Chapter> book, Map<String, String> groups) {
      java.util.TreeMap<String, String> words = new java.util.TreeMap<>();
      words.put("file.0000000000000001.title", q("Hunter's Handbook"));
      groups.forEach((name, title) -> words.put("chapter_group." + id("group/" + name) + ".title", q(title)));
      for (Chapter c : book) {
         String at = "chapter." + id("chapter/" + c.file);
         words.put(at + ".title", q(c.title));
         words.put(at + ".chapter_subtitle", "[" + q(c.subtitle) + "]");
         for (Quest quest : c.quests) {
            String key = "quest." + id("quest/" + quest.key);
            words.put(key + ".title", q(quest.title));
            words.put(key + ".quest_subtitle", q(quest.subtitle));
            StringBuilder text = new StringBuilder("[\n");
            for (int i = 0; i < quest.text.size(); i++) {
               if (i > 0 && !quest.text.get(i).isEmpty() && !quest.text.get(i - 1).isEmpty()) {
                  text.append("\t\t\"\"\n");   // blocks with an empty line between
               }
               text.append("\t\t").append(q(i < quest.story ? "&7&o" + quest.text.get(i) : quest.text.get(i))).append("\n");
            }
            words.put(key + ".quest_desc", text.append("\t]").toString());
            for (int i = 0; i < quest.rewards.size(); i++) {
               String title = quest.rewards.get(i).fields().get("title");
               if (title != null) {
                  words.put("reward." + id("reward/" + quest.key + "/" + i) + ".title", q(title));
               }
            }
         }
      }
      StringBuilder b = new StringBuilder("{\n");
      words.forEach((k, v) -> b.append("\t").append(k).append(": ").append(v).append("\n"));
      return b.append("}\n").toString();
   }

   /** Looks every id in the book up in lists made from the pack's jars; says what is not there. */
   static int check(List<Chapter> book, Path lists) throws IOException {
      java.util.Set<String> lang = new java.util.HashSet<>(Files.readAllLines(lists.resolve("lang.txt")));
      java.util.Set<String> data = new java.util.HashSet<>(Files.readAllLines(lists.resolve("data.txt")));
      java.util.Set<String> models = new java.util.HashSet<>(Files.readAllLines(lists.resolve("models.txt")));
      java.util.Set<String> bad = new java.util.TreeSet<>();
      java.util.Set<String> seen = new java.util.HashSet<>();
      java.util.function.Consumer<String> thing = id -> {
         String[] n = id.split(":");
         if (!models.contains("assets/" + n[0] + "/models/item/" + n[1] + ".json")) {
            bad.add("item " + id);
         }
      };
      for (Chapter c : book) {
         thing.accept(c.icon);
         Map<String, String> places = new LinkedHashMap<>();
         for (Quest quest : c.quests) {
            if (!seen.add(quest.key)) {
               bad.add("twice: " + quest.key);
            }
            String other = places.put(quest.x + "," + quest.y, quest.key);
            if (other != null) {
               bad.add("same place: " + other + " and " + quest.key);
            }
            thing.accept(quest.icon);
            if (NEW.contains(quest.key)) {
               int words = String.join(" ", quest.text).split("\\s+").length;
               if (quest.title.length() > 26 || quest.subtitle.length() > 60 || words > 75) {
                  bad.add("too long: " + quest.key + " title " + quest.title.length() + ", subtitle " + quest.subtitle.length() + ", words " + words);
               }
            }
            for (Quest near : c.quests) {
               if (near != quest && !c.file.equals("dragonkind") && !c.file.equals("smithing") && Math.hypot(near.x - quest.x, near.y - quest.y) < 1.74) {
                  bad.add("too near: " + quest.key + " and " + near.key);
               }
            }
            List<Map<String, String>> fields = new ArrayList<>();
            quest.tasks.forEach(t -> fields.add(t.fields()));
            quest.rewards.forEach(r -> fields.add(r.fields()));
            for (Map<String, String> f : fields) {
               if (f.containsKey("item")) {
                  thing.accept(f.get("item").replaceAll(".*id: \"([^\"]*)\".*", "$1"));
               }
               for (String kind : List.of("entity", "biome", "advancement")) {
                  if (f.containsKey(kind)) {
                     String[] n = f.get(kind).replace("\"", "").split(":");
                     boolean there = switch (kind) {
                        case "entity" -> n[0].equals("minecraft") || lang.contains("entity." + n[0] + "." + n[1]);
                        case "biome" -> data.contains("data/" + n[0] + "/worldgen/biome/" + n[1] + ".json");
                        default -> n[0].equals("solo_leveling") ? Files.exists(Path.of("src/main/resources/data/solo_leveling/advancement/" + n[1] + ".json"))
                           : data.contains("data/" + n[0] + "/advancement/" + n[1] + ".json");
                     };
                     if (!there && !(everything && n[0].equals("solo_leveling"))) {
                        bad.add(kind + " " + n[0] + ":" + n[1]);
                     }
                  }
               }
            }
         }
      }
      for (String key : keysOfOld()) {
         if (!seen.contains(key)) {
            bad.add("a page of the first edition is gone: " + key);
         }
      }
      bad.forEach(b -> System.out.println("NOT RIGHT  " + b));
      return bad.size();
   }

   /** With "all" as the last word: the book as it will be when every place is built, to read and to check, never written. */
   static boolean everything;

   public static void main(String[] args) throws IOException {
      everything = args.length > 1 && args[args.length - 1].equals("all");
      List<Chapter> book = book();
      for (Chapter c : book) {
         for (Quest quest : c.quests) {
            quest.rewards.add(0, share(quest.pay > 0 ? quest.pay : 10));
         }
      }
      if (args.length > 0 && args[0].equals("story")) {
         for (Chapter c : book) {
            if (c.group.equals(STORY)) {
               System.out.println("\n" + c.title + " (" + c.file + ")  " + c.subtitle);
               c.quests.forEach(quest -> System.out.println("  " + quest.key + "  " + quest.title + " · " + quest.subtitle + "  " + quest.pay + "%  after " + quest.after + "\n     " + String.join("\n     ", quest.text)));
            }
         }
         return;
      }
      if (args.length > 1 && args[0].equals("check")) {
         System.out.println(check(book, Path.of(args[1])) + " faults");
         return;
      }
      Path chapters = OUT.resolve("chapters");
      Files.createDirectories(chapters);
      Files.createDirectories(OUT.resolve("lang"));
      try (var old = Files.list(chapters)) {
         for (Path p : old.toList()) {
            Files.delete(p);
         }
      }
      Map<String, String> groups = new LinkedHashMap<>();
      groups.put(STORY, "The Story");
      groups.put(WORLD, "The World");
      groups.put(READING, "The Reading Room");
      groups.put(HUNTER, "The Hunter");
      groups.put(SIDE, "Side Books");
      groups.keySet().removeIf(name -> book.stream().noneMatch(c -> c.group.equals(name)));   // an empty group is not shown
      StringBuilder g = new StringBuilder("{\n\tchapter_groups: [\n");
      groups.keySet().forEach(name -> g.append("\t\t{ id: ").append(q(id("group/" + name))).append(" }\n"));
      Files.writeString(OUT.resolve("chapter_groups.snbt"), g.append("\t]\n}\n").toString(), StandardCharsets.UTF_8);
      Files.writeString(OUT.resolve("data.snbt"), """
         {
         	default_autoclaim_rewards: "disabled"
         	default_consume_items: false
         	default_quest_shape: "circle"
         	default_reward_team: false
         	detection_delay: 20
         	drop_loot_crates: false
         	grid_scale: 0.5d
         	pause_game: false
         	progression_mode: "flexible"
         	version: 13
         }
         """, StandardCharsets.UTF_8);
      book.forEach(c -> c.quests.forEach(quest -> PAGES.add(quest.key)));
      int quests = 0;
      for (int i = 0; i < book.size(); i++) {
         Chapter c = book.get(i);
         Files.writeString(chapters.resolve(c.file + ".snbt"), chapter(c, id("group/" + c.group), i).replace(", ]", " ]"), StandardCharsets.UTF_8);
         quests += c.quests.size();
         System.out.println(String.format("%2d  %-12s %-32s %s", i + 1, c.file, c.title, c.quests.size()));
      }
      Files.writeString(OUT.resolve("lang/en_us.snbt"), lang(book, groups), StandardCharsets.UTF_8);
      System.out.println("wrote " + book.size() + " chapters, " + quests + " quests to " + OUT);
   }
}
