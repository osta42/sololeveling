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

   static final String STORY = "hunters_path", HUNTER = "the_hunter", SIDE = "side_books";

   // ---------------------------------------------------------------- quests and chapters

   static final class Quest {
      final String key, title, subtitle;
      final List<String> text;
      final List<Task> tasks = new ArrayList<>();
      final List<Reward> rewards = new ArrayList<>();
      final List<String> after = new ArrayList<>();
      String icon;
      boolean optional;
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
      final String file, title, subtitle, icon;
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

      Chapter c = new Chapter("awakening", "I. The Bell", "Somebody is ringing. You can hear it.", "minecraft:bell").group(STORY);
      c.add(beat(new Quest("aw_start", "A Bell in the Night", "Read me first",
         "You woke in good green country with a window in front of your eyes that nobody else can see, and a bell in your ears that nobody else can hear. It comes from the centre of the world. It has been ringing for a very long time.",
         "",
         "&lNothing in this book is required.&r It is a trail to follow when you want one. Do the pages in any order, skip what bores you, and live how you like: anything you do early still counts.",
         "The first six chapters are the story. &lThe Hunter&r explains your powers, and the &lSide Books&r are for everything else.",
         "Press &lK&r for the System. Every page you finish pays a share of the level you are on, so nothing gets worthless by waiting."))
         .story(1).task(milestone("awake")).icon("minecraft:bell").pay(10).reward(give("minecraft:bread", 16)).at(0, 0));
      c.add(beat(new Quest("aw_level5", "The Window", "Reach level 5",
         "The window calls itself the System. It counts what you kill and calls it growth.",
         "",
         "Every monster gives hunter XP; the number over its head is its level. Mining, farming, smithing and most other work pay too."))
         .story(1).task(milestone("level_5")).icon("minecraft:iron_sword").after("aw_start").pay(15).at(2.5, 0));
      c.add(beat(new Quest("aw_level10", "It Knows Your Name", "Reach level 10",
         "Last night the bell paused, just for a moment, as though somebody had noticed you listening.",
         "",
         "At level 10 the first gates start to find you, and the D-rank trial opens."))
         .story(1).task(milestone("level_10")).icon("minecraft:golden_sword").after("aw_level5").pay(15).at(5, 0));
      c.add(beat(new Quest("aw_rank_d", "Counted Among Hunters", "Reach D rank",
         "Ranks are not a prize. They are how the System sorts those who might make it to the middle.",
         "",
         "Take the trial from the Status page. The next chapter is the road inward, whenever you feel like walking it."))
         .story(1).task(milestone("rank_d")).icon("minecraft:emerald").after("aw_level10").pay(25)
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

      c = new Chapter("crown", "II. The Sickening Road", "The land gets worse the closer you get to the bell.", "minecraft:compass").group(STORY);
      c.add(beat(new Quest("cr_land10", "The Fallows", "Reach land level 10",
         "Good soil, and no field has been sown in it for a hundred years. The few who pass through walk quickly and will not say why.",
         "",
         "The land itself has a level, shown on your screen: 1 where you woke, 100 at the centre. Richer ore lies further in, and worse monsters."))
         .story(1).task(milestone("land_10")).icon("minecraft:dead_bush").pay(15).at(0, 0));
      c.add(beat(new Quest("cr_land30", "The Palereach", "Reach land level 30",
         "Here the colour has begun to leave things. An old boundary stone reads: HE IS IMPROVING.",
         "",
         "You are in the Palereach between about 23,000 and 16,500 blocks from the centre. Travel light or bring a good horse."))
         .story(1).task(milestone("land_30")).icon("minecraft:calcite").after("cr_land10").pay(20).at(2.5, 0));
      c.add(beat(new Quest("cr_land60", "The Feverwold", "Reach land level 60",
         "A sick man's fever has to go somewhere. Someone found a way to send it here. Another stone, newer: HE IS IMPROVING.",
         "",
         "Everything out here can kill a careless hunter. Armour with a grade on it starts to matter."))
         .story(1).task(milestone("land_60")).icon("minecraft:magma_block").after("cr_land30").pay(25).at(5, 0));
      c.add(beat(new Quest("cr_level85", "Ready for the Shroud", "Reach level 85",
         "The mourners drew a Shroud round the middle of the world so that nobody would see what was being done there. It turns back everyone except those the bell has made ready.",
         "",
         "At level 85 the System teaches you Mistward. It is always on; there is nothing to press."))
         .story(1).task(milestone("level_85")).task(milestone("mistward")).icon("minecraft:white_stained_glass").pay(25)
         .reward(give("solo_leveling:mana_vial_supreme", 1)).at(7.5, 0));
      c.add(beat(new Quest("cr_fog", "Through the Shroud", "Pass the wall of fog",
         "Inside there is no wind. You can hear the bell with your real ears now.",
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
         "It opens at level 50. No bell can be heard there at all. Endermen gather in the open, so a farm works as you would expect.")
         .task(dimension("minecraft:the_end")).icon("minecraft:end_stone").pay(20).at(7.5, 2.5));
      c.add(new Quest("cr_level50", "Halfway to a Hundred", "Reach level 50",
         "By now you have a job and a way of fighting. If it does not suit you, look for a Job Change Rune.")
         .task(milestone("level_50")).icon("minecraft:diamond_sword").pay(15).reward(give("solo_leveling:reward_box", 1)).at(10, 2.5));
      book.add(c);

      c = new Chapter("kingswake", "III. Kingswake", "A wake was held here for a king. He did not die, so it never ended.", "minecraft:candle").group(STORY);
      c.add(beat(new Quest("kw_camp", "The First Fire", "Secure a camp",
         "They came along four roads to bury him: heralds, bearers, physicians, mourners. Then word came that he was improving. So they waited, and what waits long enough here stops being people.",
         "",
         "Twenty camps stand inside the Shroud. Break a camp's garrison and it is safe for good, for everyone: a fire, a place to respawn, and travel to every other camp you hold."))
         .story(1).task(milestone("camp_secured")).icon("minecraft:campfire").pay(25).at(0, 0));
      c.add(beat(new Quest("cr_heart", "The Stillvale", "Reach the heart of the world",
         "Past the ash and the Wakewood lies the valley. It is beautiful. Nothing in it has moved on since the day he should have died.",
         "",
         "The valley is level 95 to 100 and no wings work near the Citadel. The four roads are the good way in."))
         .story(1).task(milestone("land_100")).icon("minecraft:oxeye_daisy").pay(50).reward(give("solo_leveling:mana_vial_supreme", 2)).at(2.5, 0));
      c.add(beat(new Quest("kw_warden", "The Warden of the Road", "The warden on the causeway falls",
         "Nobody told it the king was receiving visitors.",
         "",
         "Who bars the causeway depends on the side you came from: the Wroughtnaut on the King's Road (west), the Frostmaw on the Bearers' Road (north), Ignis on the Physic Road (east), the Void Blossom on the Mourners' Way (south).",
         "Every boss of the Citadel counts for the whole world and falls once."))
         .story(1).task(milestone("citadel_warden")).icon("minecraft:iron_bars").after("cr_heart").pay(40).at(5, 0));
      c.add(beat(new Quest("kw_last", "Maledictus", "The one on the throne falls",
         "A throne cannot stand empty while its king is ill. Someone was asked to keep it warm. That was a long time ago, and nobody ever came to relieve him.",
         "",
         "He waits at the top of the keep. Bring the best armour you have: grade A or S stops far more in here than anything ungraded."))
         .story(1).task(milestone("citadel_maledictus")).icon("minecraft:golden_helmet").pay(75)
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:reward_box", 2)).at(7.5, 0));
      c.add(beat(new Quest("kw_cleared", "Louder", "All six of the Citadel's bosses fall",
         "The castle is quiet, floor by floor, all the way down to the vault. So why is the bell louder?",
         "",
         "When all six are down, the middle of the vault's floor opens on a basement, and in the basement stands a lift."))
         .story(1).task(milestone("citadel_cleared")).icon("minecraft:bell").after("kw_last").pay(75)
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:mana_vial_supreme", 2)).at(10, 0));
      c.add(new Quest("kw_paladin", "The Possessed Paladin", "Falls in the courtyard", "He swore to let nobody disturb the king's rest. The oath is the only part of him left.")
         .task(milestone("citadel_paladin")).icon("minecraft:shield").pay(30).at(3, 2.5));
      c.add(new Quest("kw_aptrgangr", "The Aptrgangr", "Falls in the grand hall", "It came to a feast in the king's honour and has not been excused from the table.")
         .task(milestone("citadel_aptrgangr")).icon("minecraft:iron_axe").pay(30).at(5, 2.5));
      c.add(new Quest("kw_apostle", "The Fractured Apostle", "Falls in the library", "He read everything ever written about dying, looking for the page that said it was optional.")
         .task(milestone("citadel_apostle")).icon("minecraft:lectern").pay(30).at(7, 2.5));
      c.add(new Quest("kw_abomination", "The Withered Abomination", "Falls in the chapel", "The first attempts were made in the chapel. It seemed respectful.")
         .task(milestone("citadel_abomination")).icon("minecraft:wither_rose").pay(30).at(9, 2.5));
      c.add(new Quest("ex_camps3", "Holding the Road", "Secure 3 camps", "Three fires in a row make a road.")
         .task(milestone("camps_3")).icon("minecraft:soul_campfire").pay(20).at(0, 5));
      c.add(new Quest("ex_camps10", "Half the Fires", "Secure 10 camps", "Ten camps that answer to you now.")
         .task(milestone("camps_10")).icon("minecraft:lantern").after("ex_camps3").pay(40).at(2.5, 5));
      c.add(new Quest("ex_camps28", "Every Fire Lit", "Secure all 20 camps", "From the air it looks like the wake has begun again. This time somebody is keeping it properly.")
         .task(milestone("camps_20")).icon("minecraft:soul_lantern").optional().after("ex_camps10").pay(100).reward(give("solo_leveling:skill_rune", 1)).at(5, 5));
      c.add(new Quest("kw_hoards", "What They Hid", "Search the Citadel, then tick this",
         "The household hid things as it went mad. Fourteen hoards stand in corners you cannot see from the way through a room, and the best metal in the world is in them.",
         "Its 158 chests are worth a second visit even after the bosses are gone.")
         .task(check()).icon("minecraft:chest").optional().pay(20).at(8.5, 5));
      book.add(c);

      c = new Chapter("spire", "IV. The Infirmary", "Under the castle is a hospital. It has one patient.", "minecraft:iron_door").group(STORY);
      c.add(beat(new Quest("sp_enter", "Going Down", "Clear floor 1",
         "Rows of benches, a desk, a brass bell on the desk. The people on the benches have been waiting for their names to be called for longer than your country has had one.",
         "",
         "The dial in the lift chooses the floor. In a party, everyone standing in the car goes together. Nobody dies for good down here: if you fall you watch, and if everyone falls you try again.",
         "The floors open for the whole world, but each hunter has their own chest and their own first clear."))
         .story(1).task(milestone("spire_1")).icon("minecraft:bell").pay(20).at(0, 0));
      floor(c, 2, "The Long Ward", "minecraft:white_bed", "Curtained beds without an end. Watch the lamps: when they start going out, it is because something is walking toward you.");
      floor(c, 3, "The Instrument Works", "minecraft:piston", "They built the surgeon's tools here, and kept building after he had enough hands to hold them.");
      floor(c, 4, "The Kennels", "minecraft:chain", "Every cage has been bent open from the inside. The largest is empty, and still warm.");
      floor(c, 5, "The Mortuary", "minecraft:skeleton_skull", "A tower of drawers with a stair round it. The Mortician keeps it in order. Mind the drawers above you while you fight.");
      floor(c, 6, "The Pump House", "minecraft:purple_stained_glass", "Violet water, driven always downward. The pumps beat like a heart, faster as you win.");
      floor(c, 7, "The Drowned Stables", "minecraft:saddle", "Black water to the knee. When the ripples start to circle, stand on something dry.");
      floor(c, 8, "The Physic Garden", "minecraft:flowering_azalea", "They planted the patients. It took.");
      floor(c, 9, "The Root Chapel", "minecraft:mangrove_roots", "The staff prayed here until one tree filled the room. Look where its roots go, and what they are drinking.");
      Quest surgeon = new Quest("sp_10", "The Head Surgeon", "Clear floor 10",
         "\"I promised him,\" says the brass face, and it is not an excuse. It is the only thing he has left to say. He told a dying king that he would not let him die, and he was very, very good at his work.",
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
      c.add(dare(new Quest("tr_surgeon", "Second Opinion", "Beat the Head Surgeon alone", "Just you, him, and the operating theatre."))
         .task(milestone("solo_surgeon")).icon("minecraft:netherite_axe").pay(100).reward(give("solo_leveling:skill_rune", 2)).at(5, 13.5));
      book.add(c);

      c = new Chapter("patient", "V. The Patient", "He never asked to live forever.", "minecraft:amethyst_cluster").group(STORY);
      floor(c, 11, "The Cold Store", "minecraft:blue_ice", "A figure in every block of ice, kept in case he needed the parts. One of them turns its head.");
      floor(c, 12, "The Frozen Reservoir", "minecraft:packed_ice", "A lake with a ward sunk beneath it. The lights are still on down there.");
      floor(c, 13, "The Marrow Quarry", "minecraft:bone_block", "You walk in through the jaw. They mined it for what was inside the bones.");
      floor(c, 14, "The Incinerator", "minecraft:blast_furnace", "Fire sweeps it lane by lane, so keep moving. On the far wall are the names of everyone he outlived.");
      floor(c, 15, "The Bleeding Pens", "minecraft:lead", "The Broodmother, in harness. She breaks a chain at a time and reaches further each time. You have seen her cage: it was on the fourth floor.");
      floor(c, 16, "The Crown Foundry", "minecraft:raw_gold", "Hundreds of crowns, all rejected, all one size. They would not fit him any more, and nobody dared to say it was not the crown that had changed.");
      floor(c, 17, "The Hall of Heirs", "minecraft:armor_stand", "Statues of children he never had, each less human than the last. The final plinth is empty.");
      floor(c, 18, "The Sleeping City", "minecraft:ender_eye", "His dream of the city overhead: streets that end in stars, and the Citadel, tiny, under a dome of glass. In his dream he can still go out.");
      floor(c, 19, "The Last Corridor", "minecraft:white_candle", "The ward from the second floor, torn to pieces and floating. Every bed is his. On the last table stands the bell.");
      Quest patient = new Quest("sp_20", "The First Patient", "Clear floor 20",
         "Every night since the promise he has reached out of bed and rung for someone to come and let him go. Nobody could hear it who was strong enough. So the bell learned to teach them.",
         "That is what the System is. That is why you.",
         "",
         "Cut the tubes to shorten the first part. When he stands up as a knight, parry and break his plates. When the floor tears, stay near the middle and jump the rings of light.")
         .story(2).task(milestone("spire_20")).icon("minecraft:nether_star").after("sp_19").pay(100).reward(give("solo_leveling:skill_rune", 2)).reward(give("solo_leveling:reward_box", 3));
      c.add(beat(patient).at(0, 13.5));
      patient.size = 2.0;
      Quest quiet = new Quest("sp_quiet", "The Bell Stops", "He is at rest",
         "It is so quiet. It takes you a while to notice that the window is still there.",
         "The bell was his. What it taught you is yours. Go home, or go anywhere. The story is over and the world is not.")
         .story(2).task(milestone("spire_20")).icon("minecraft:white_tulip").after("sp_20").pay(100);
      c.add(beat(quiet).at(0, 16));
      c.add(new Quest("sp_level100", "One Hundred", "Reach level 100", "The land stops at 100. You do not have to: the System counts to 999.")
         .task(milestone("level_100")).icon("minecraft:beacon").pay(50).reward(give("solo_leveling:reward_box", 2)).at(5, 0));
      c.add(dare(new Quest("tr_patient", "At His Bedside", "Beat the First Patient alone", "He would have liked the company to be smaller."))
         .task(milestone("solo_patient")).icon("minecraft:netherite_sword").pay(100).reward(give("solo_leveling:skill_rune", 3)).at(5, 13.5));
      book.add(c);

      // owner, 2026-12-24: "And then it just turns into a regular forever world after the ending"
      c = new Chapter("forever", "VI. The Forever World", "The story is done. Stay as long as you like.", "minecraft:grass_block").group(STORY);
      c.add(beat(new Quest("fw_open", "No More Bells", "Finish the story, or don't",
         "Nobody is calling you anywhere.",
         "",
         "From here on this is simply your world. Nothing closes and nothing resets: farms, gates, dungeons, the Citadel's empty halls and every floor of the descent stay open. Replayed floors pay about a quarter.",
         "What follows is a list of ideas for a rainy day, in no order at all."))
         .story(1).task(milestone("spire_20")).icon("minecraft:white_tulip").pay(25).at(5, 0));
      c.add(new Quest("fw_build", "Something That Lasts", "Build something you are proud of, then tick this", "A town, a bridge, a silly statue. In the Halemark nothing stronger than level 1 will ever bother it.")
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
      c.add(new Quest("fw_table", "A Long Table", "Have everyone over, then tick this", "Cook a feast, set the table, invite the people you went down with.")
         .task(check()).icon("minecraft:cake").optional().pay(25).at(10, 5));
      book.add(c);

      // ================================================================ the hunter

      c = new Chapter("gates", "Gates, Raids and Ranks", "What the System sends you, and how it ranks you.", "minecraft:ender_eye").group(HUNTER);
      c.add(new Quest("ga_gate", "Timed Gates", "Clear a gate", "From level 10 a gate opens near you every half hour or so. Step in, survive the waves, beat the Gate Lord. Ignore it and it goes away, or breaks open.")
         .task(milestone("gate_cleared")).icon("minecraft:ender_eye").pay(10).at(0, 0));
      c.add(new Quest("ga_gates10", "Regular Custom", "Clear 10 gates", "Red gates are rarer, longer and richer.")
         .task(milestone("gates_10")).icon("minecraft:ender_pearl").after("ga_gate").pay(25).at(2.5, 0));
      c.add(new Quest("ga_sealed", "Sealed Gates", "Clear a sealed gate", "Some gates stand out in the world and wait. Behind the ring is a whole dungeon: the Barrow, the Forge Deep, the Frozen Reach or the Hive, each with its own Lord and its own twist.")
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

      c = new Chapter("jobs", "Five Ways to Fight", "Pick one at level 40. Read about all of them first.", "minecraft:armor_stand").group(HUNTER);
      c.add(beat(new Quest("ga_job", "A Job", "Choose a job",
         "At level 40 the System offers five jobs, each won by a short trial. A job is at full strength only in its own style: with any other weapon it does 40% of the damage.",
         "Before 40 you can use everything at full strength. Try a bow, a wand and a big axe before you decide."))
         .task(milestone("job_chosen")).icon("minecraft:book").pay(25).at(5, 0));
      String[][] jobs = {
         {"blade_dancer", "Blade Dancer", "rogues:iron_dagger", "Fast blades and long combos. Ribbon Cut goes through people; Mirrorstep makes them miss."},
         {"berserker", "Berserker", "rogues:iron_double_axe", "Hits harder the closer it is to dying. Ruinous Blow is best saved for when things look bad."},
         {"mage", "Mage", "wizards:wand_novice", "The hardest hits in the game and the least health to take one. Keep things away from you, or freeze them with Rimebind."},
         {"ranger", "Ranger", "minecraft:bow", "Bows and crossbows, half as strong again. Fanfire looses a whole fan of arrows at once; up close, all of them hit."},
         {"guardian", "Guardian", "minecraft:shield", "Armour, health, and shields for the whole party. Holy spells count as its own style, so a paladin works."}};
      for (int i = 0; i < jobs.length; i++) {
         c.add(new Quest("jo_" + jobs[i][0], jobs[i][1], "Become a " + jobs[i][1], jobs[i][3])
            .task(milestone("job_" + jobs[i][0])).icon(jobs[i][2]).optional().after("ga_job").pay(20).at(i * 2.5, 2.5));
      }
      c.add(new Quest("jo_stones", "Magic, Step One", "Make fire stones", "Spells burn rune stones the way a bow burns arrows. A cobblestone and a coal make two fire stones; a snowball makes frost, an amethyst shard arcane.")
         .task(item("runes:fire_stone", 1)).icon("runes:fire_stone").pay(10).at(0, 5));
      c.add(new Quest("jo_wand", "Magic, Step Two", "Make a wand", "Hold it, hold right-click, let go. Any novice wand will do; the better ones belong to a school.")
         .task(item("wizards:wand_novice", 1)).icon("wizards:wand_novice").pay(10).at(2.5, 5));
      c.add(new Quest("jo_binding", "Magic, Step Three", "Make a Spell Binding Table", "Makes spell books and fills them, for levels and lapis. Wear a book in its slot and cast with the number keys while you hold a wand or staff.")
         .task(item("spell_engine:spell_binding", 1)).icon("spell_engine:spell_binding").pay(10).at(5, 5));
      c.add(new Quest("jo_archer", "Better Bows", "Make an Archer's Workbench", "Shortbows, longbows, rapid and heavy crossbows, quivers, and archery spells such as Power Shot, Barrage and Rain of Arrows.")
         .task(item("archers:archers_workbench", 1)).icon("archers:archers_workbench").pay(10).at(7.5, 5));
      c.add(new Quest("jo_arms", "Heavier Things", "Make an Arms Workbench", "Daggers, sickles, glaives and double axes. A claymore or a great hammer comes from the Monk's Workbench instead.")
         .task(item("rogues:arms_workbench", 1)).icon("rogues:arms_workbench").pay(10).at(10, 5));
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
      for (int i = 0; i < lands.length; i++) {
         Quest l = new Quest("ex_land_" + lands[i][0].replace(':', '_'), lands[i][1], "Find " + lands[i][1],
            "One of the rare lands of this world.")
            .task(new Task("biome", map("biome", q(lands[i][0])))).icon(lands[i][2]).optional().at((i % 6) * 1.75, 4.5 + (i / 6) * 1.75);
         c.add(l);
      }
      Quest nether = c.add(new Quest("ex_nether", "The Nether", "Enter the Nether", "Fortresses, bastions and Infernite ore wait below.")
         .task(dimension("minecraft:the_nether")).icon("minecraft:netherrack").at(0, 9.0));
      c.add(new Quest("ex_fortress", "A Nether Fortress", "Find a Nether fortress")
         .task(adv("minecraft:nether/find_fortress")).icon("minecraft:nether_bricks").at(1.75, 9.0));
      c.add(new Quest("ex_bastion", "A Bastion", "Find a bastion remnant")
         .task(adv("minecraft:nether/find_bastion")).icon("minecraft:gilded_blackstone").at(3.5, 9.0));
      c.add(new Quest("ex_end", "The End", "Enter the End", "Find a stronghold, fill the portal and step through.")
         .task(dimension("minecraft:the_end")).icon("minecraft:end_stone").at(5.25, 9.0));
      c.add(new Quest("ex_city", "An End City", "Find an End city")
         .task(adv("minecraft:end/find_end_city")).icon("minecraft:purpur_block").at(7.0, 9.0));
      c.add(new Quest("ex_wings", "Wings", "Find an elytra")
         .task(adv("minecraft:end/elytra")).icon("minecraft:elytra").at(8.75, 9.0)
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
         Quest egg = new Quest("dk_egg_" + k, eggs[i][1] + " Egg", "Get a " + eggs[i][1] + " egg", "Find one in its lands, or take one from a nest.")
            .task(adv("saintsdragons:acquire_" + k + "_egg")).icon("saintsdragons:" + k + "_egg").at(i * 1.75, 0);
         c.add(egg);
         c.add(new Quest("dk_hatch_" + k, "Hatch a " + eggs[i][1], "Hatch it", "Keep the egg the way its kind likes until it hatches.")
            .task(adv("saintsdragons:hatch_" + k)).icon("saintsdragons:" + k + "_egg").at(i * 1.75, 1.75));
         c.add(new Quest("dk_tame_" + k, "Tame a " + eggs[i][1], "Tame it", "Grown dragons can be tamed. The Codex says how.")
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

   static String chapter(Chapter c, String group, int order) {
      Map<String, String> keyToId = new LinkedHashMap<>();
      for (Quest quest : c.quests) {
         keyToId.put(quest.key, id("quest/" + quest.key));
      }
      StringBuilder b = new StringBuilder("{\n");
      b.append("\tdefault_hide_dependency_lines: false\n\tdefault_quest_shape: \"\"\n");
      b.append("\tfilename: ").append(q(c.file)).append("\n");
      b.append("\tgroup: ").append(q(group)).append("\n");
      b.append("\ticon: ").append(stack(c.icon)).append("\n");
      b.append("\tid: ").append(q(id("chapter/" + c.file))).append("\n");
      b.append("\torder_index: ").append(order).append("\n");
      b.append("\tquest_links: [ ]\n\tquests: [\n");
      for (Quest quest : c.quests) {
         b.append("\t\t{\n");
         if (!quest.after.isEmpty()) {
            b.append("\t\t\tdependencies: [");
            for (String dep : quest.after) {
               String depId = keyToId.get(dep);
               if (depId == null) {
                  throw new IllegalStateException(quest.key + " depends on unknown " + dep);
               }
               b.append(q(depId)).append(", ");
            }
            b.append("]\n");
         }
         if (quest.icon != null) {
            b.append("\t\t\ticon: ").append(stack(quest.icon)).append("\n");
         }
         b.append("\t\t\tid: ").append(q(keyToId.get(quest.key))).append("\n");
         if (quest.minDeps > 0) {
            b.append("\t\t\tmin_required_dependencies: ").append(quest.minDeps).append("\n");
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
                     if (!there) {
                        bad.add(kind + " " + n[0] + ":" + n[1]);
                     }
                  }
               }
            }
         }
      }
      bad.forEach(b -> System.out.println("NOT RIGHT  " + b));
      return bad.size();
   }

   public static void main(String[] args) throws IOException {
      List<Chapter> book = book();
      for (Chapter c : book) {
         for (Quest quest : c.quests) {
            quest.rewards.add(0, share(quest.pay > 0 ? quest.pay : 10));
         }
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
      groups.put(STORY, "The Bell");
      groups.put(HUNTER, "The Hunter");
      groups.put(SIDE, "Side Books");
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
      int quests = 0;
      for (int i = 0; i < book.size(); i++) {
         Chapter c = book.get(i);
         Files.writeString(chapters.resolve(c.file + ".snbt"), chapter(c, id("group/" + c.group), i).replace(", ]", " ]"), StandardCharsets.UTF_8);
         quests += c.quests.size();
      }
      Files.writeString(OUT.resolve("lang/en_us.snbt"), lang(book, groups), StandardCharsets.UTF_8);
      System.out.println("wrote " + book.size() + " chapters, " + quests + " quests to " + OUT);
   }
}
