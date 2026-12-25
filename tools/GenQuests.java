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
 * <p>The owner's rules: the hunter's path in seven chapters, all chapters open, quests chained inside each; a plain
 * guide voice; rewards only on each chapter's last quest. Hunter milestones are Solo Leveling's hidden advancements
 * ({@code solo_leveling:milestone/*}, Milestones.java); dragons use Saint's Dragons' own advancements; bosses are kill
 * tasks. Text is written inline: FTB Quests moves it into its lang files on first load.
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

   static Reward hunterXp(int amount) {
      return new Reward("command", map("command", q("/system xp @p " + amount), "elevate_perms", "true", "silent", "true",
         "title", q("+" + amount + " hunter XP"), "icon", "{ count: 1, id: \"minecraft:experience_bottle\" }"));
   }

   // ---------------------------------------------------------------- quests and chapters

   static final class Quest {
      final String key, title, subtitle;
      final List<String> text;
      final List<Task> tasks = new ArrayList<>();
      final List<Reward> rewards = new ArrayList<>();
      final List<String> after = new ArrayList<>();
      String icon;
      boolean optional;
      int minDeps;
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
      boolean side;
      final List<Quest> quests = new ArrayList<>();

      Chapter(String file, String title, String subtitle, String icon) {
         this.file = file;
         this.title = title;
         this.subtitle = subtitle;
         this.icon = icon;
      }

      /** A side book: its own group, after the main road. */
      Chapter side() {
         this.side = true;
         return this;
      }

      /** Adds a quest chained to the one before it (unless it names its own), placed on a winding road. */
      Quest add(Quest quest) {
         if (quest.icon == null) {
            quest.icon = "minecraft:book";   // never the fallback wheat
         }
         if (quest.after.isEmpty() && !this.quests.isEmpty()) {
            quest.after.add(this.quests.get(this.quests.size() - 1).key);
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

   static List<Chapter> book() {
      List<Chapter> book = new ArrayList<>();

      Chapter c = new Chapter("awakening", "Awakening", "You woke up with a System. Learn what it does.", "solo_leveling:reward_box");
      c.add(new Quest("aw_start", "A New Hunter", "Welcome to the pack",
         "You have woken up with the System: a window only you can see that tracks your level, stats and skills.",
         "Press the Status key (default: the key shown in Controls under Solo Leveling) to open it.",
         "This book follows the hunter's path from here to the heart of the world. Tick this quest to begin.")
         .task(check()).icon("solo_leveling:reward_box"));
      c.add(new Quest("aw_level5", "First Steps", "Reach level 5",
         "Every monster you defeat gives hunter XP. Stronger monsters, the ones with a higher level over their heads, give more.")
         .task(milestone("level_5")).icon("minecraft:iron_sword"));
      c.add(new Quest("aw_stats", "Spend Your Points", "Put stat points into the Status window",
         "Each level gives stat points. Strength hits harder, Vitality gives health, Agility speed and dodging,",
         "Intelligence mana and spell power, Perception crits and finding things. You can respec later.")
         .task(milestone("stats_spent")).icon("minecraft:experience_bottle"));
      c.add(new Quest("aw_daily", "The Daily Quest", "Finish a daily quest",
         "The System sets a small daily quest. Finishing it every day keeps a streak going and pays out.")
         .task(milestone("daily_quest")).icon("minecraft:clock"));
      c.add(new Quest("aw_skill", "A Skill of Your Own", "Learn a skill",
         "Skills unlock as you level. Open the Skills page, learn one, and put it on your skill bar.")
         .task(milestone("skill_learned")).icon("minecraft:blaze_powder"));
      c.add(new Quest("aw_level10", "Getting Stronger", "Reach level 10",
         "Keep hunting. Your rank follows your level, and the world gets tougher the further you travel from spawn.")
         .task(milestone("level_10")).icon("minecraft:golden_sword"));
      c.add(new Quest("aw_rank_d", "D-Rank Hunter", "Reach D rank",
         "Ranks go from E to S. D is the first step up. Good work, hunter.")
         .task(milestone("rank_d")).icon("minecraft:emerald")
         .reward(give("solo_leveling:reward_box", 1)).reward(give("solo_leveling:mana_vial_minor", 2)).reward(hunterXp(500)));
      book.add(c);

      c = new Chapter("arms", "Arms of a Hunter", "Silent Gear, graded materials and the System Refinery.", "silentgear:sword");
      c.add(new Quest("ar_blueprint", "Blueprints", "Make a sword blueprint",
         "Weapons and armour in this pack are built with Silent Gear: you make the parts from materials, then put them together.",
         "Start with a blueprint. Look up the Sword Blueprint in JEI.")
         .task(item("silentgear:sword_blueprint", 1)).icon("silentgear:sword_blueprint"));
      c.add(new Quest("ar_sword", "Your Own Blade", "Build a Silent Gear sword",
         "A sword is a blade and a rod. The material you use decides its stats; better materials make better gear.")
         .task(item("silentgear:sword", 1)).icon("silentgear:sword"));
      c.add(new Quest("ar_pickaxe", "Tools of the Trade", "Build a Silent Gear pickaxe",
         "Tools work the same way. A good pickaxe opens up the better ores further inland.")
         .task(item("silentgear:pickaxe", 1)).icon("silentgear:pickaxe"));
      c.add(new Quest("ar_armour", "Plate and Mail", "Build a Silent Gear chestplate",
         "Armour is made from plates of any metal. Mix materials to balance protection and weight.")
         .task(item("silentgear:chestplate", 1)).icon("silentgear:chestplate"));
      c.add(new Quest("ar_graded", "Graded Materials", "Get a graded material",
         "Bosses, and sometimes chests, give graded materials: an ingot or gem with a grade from E to S.",
         "Gear made from graded materials is stronger and can carry System bonuses like Strength or crit chance.")
         .task(milestone("graded_material")).icon("minecraft:iron_ingot"));
      c.add(new Quest("ar_refinery", "The System Refinery", "Build a System Refinery",
         "The Refinery raises a plain material one grade at a time, up to B. It is made from deepslate tiles,",
         "amethyst shards, a diamond and polished deepslate.")
         .task(item("solo_leveling:refinery", 1)).icon("solo_leveling:refinery"));
      c.add(new Quest("ar_refined", "Refining", "Refine a material",
         "Hold a material and use the Refinery. Each step costs levels and a Mana Vial; the higher steps can fail.")
         .task(milestone("refined")).icon("solo_leveling:mana_vial_minor")
         .reward(give("solo_leveling:reward_box", 1)).reward(give("solo_leveling:mana_vial_greater", 2)).reward(hunterXp(2000)));
      book.add(c);

      c = new Chapter("gates", "Gates and Raids", "Hunts, gates, raids and the rank trials.", "minecraft:end_portal_frame");
      c.add(new Quest("ga_hunt", "The Hunt", "Finish a hunt",
         "The System sometimes marks a hunt: a group of monsters to take down. Follow the marker and clear them.")
         .task(milestone("hunt_done")).icon("minecraft:bow"));
      c.add(new Quest("ga_party", "Strength in Numbers", "Make or join a party",
         "Up to four hunters can form a party and share XP. Open the Hunter Board to find one. Optional.")
         .task(milestone("party_joined")).icon("minecraft:shield").optional());
      c.quests.get(c.quests.size() - 1).after.clear();
      c.quests.get(c.quests.size() - 1).after.add("ga_hunt");
      c.add(new Quest("ga_gate", "Timed Gates", "Clear a timed gate",
         "Rifts open around the world. Step through, survive the waves and beat the gate before time runs out.")
         .after("ga_hunt").task(milestone("gate_cleared")).icon("minecraft:ender_eye"));
      c.add(new Quest("ga_raid", "Boss Raids", "Clear a boss raid",
         "Many dungeons and structures in the world are raids: clear the guards, find the boss, and claim the chest.",
         "The Hunter Board's RAIDS page lists the ones you know about.")
         .task(milestone("raid_cleared")).icon("minecraft:wither_skeleton_skull"));
      c.add(new Quest("ga_rank_c", "C-Rank Trial", "Reach C rank",
         "Rank trials ask for proof: C needs a cleared boss raid. Then take the trial from the Status window.")
         .task(milestone("rank_c")).icon("minecraft:diamond"));
      c.add(new Quest("ga_job", "A Job", "Choose a job",
         "At level 40 the System offers a job trial. A job shapes your skills and stats for the rest of the game.")
         .task(milestone("job_chosen")).icon("minecraft:book"));
      c.add(new Quest("ga_sealed", "Sealed Gates", "Clear a sealed gate",
         "Sealed gates are deep dungeons with a Lord at the bottom: the Barrow, the Forge Deep, the Frozen Reach and the Hive.")
         .task(milestone("sealed_gate_cleared")).icon("minecraft:crying_obsidian"));
      c.add(new Quest("ga_rank_b", "B-Rank Hunter", "Reach B rank",
         "B rank needs a B-rank boss cleared. You are one of the strong ones now.")
         .task(milestone("rank_b")).icon("minecraft:netherite_scrap")
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:reward_box", 2)).reward(hunterXp(5000)));
      book.add(c);

      c = new Chapter("crown", "The Road to the Crown", "Travel inward, through the fog, to the Hollow Crown.", "minecraft:compass");
      c.add(new Quest("cr_land10", "Leaving the Outskirts", "Reach land level 10",
         "The world has levels too. Hunters start on the outer ring; the land gets stronger, and richer, toward the centre.",
         "Your land level shows on screen.")
         .task(milestone("land_10")).icon("minecraft:map"));
      c.add(new Quest("cr_land30", "Deeper In", "Reach land level 30",
         "Better ores grow in the inner rings. So do worse monsters.")
         .task(milestone("land_30")).icon("minecraft:iron_ore"));
      c.add(new Quest("cr_nether", "The Nether", "Enter the Nether",
         "The Nether opens to hunters of level 30 and above.")
         .task(dimension("minecraft:the_nether")).icon("minecraft:netherrack"));
      c.add(new Quest("cr_camp", "Secure a Camp", "Help secure a camp",
         "Camps dot the road inward. Clear one with the other hunters there to secure it; secured camps can be travelled to.")
         .task(milestone("camp_secured")).icon("minecraft:campfire"));
      c.add(new Quest("cr_land60", "The Inner Rings", "Reach land level 60",
         "Past level 60 the land is wild and old. Travel with good gear.")
         .task(milestone("land_60")).icon("minecraft:diamond_ore"));
      c.add(new Quest("cr_level85", "Ready for the Fog", "Reach level 85",
         "A wall of fog surrounds the Hollow Crown. At level 85 the System teaches you Mistward, which lets you through.")
         .task(milestone("level_85")).task(milestone("mistward")).icon("minecraft:white_stained_glass"));
      c.add(new Quest("cr_fog", "Through the Fog", "Pass the fog wall",
         "Use Mistward and walk through the fog. On the other side is the Hollow Crown.")
         .task(milestone("fog_passed")).icon("minecraft:gray_stained_glass"));
      c.add(new Quest("cr_heart", "The Hollow Crown", "Reach the heart of the world",
         "At the centre stands the palace and its tower: the Spire. The land here is level 100.")
         .task(milestone("land_100")).icon("minecraft:gold_block")
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:mana_vial_supreme", 2)).reward(hunterXp(15000)));
      book.add(c);

      c = new Chapter("spire", "The Descent", "Twenty floors, two bosses.", "minecraft:quartz_pillar");
      c.add(new Quest("sp_enter", "The Secret Basement", "Find the lift under the Citadel",
         "Under the cleared Citadel is a basement, and in it a lift. Its dial chooses the floor. The whole server clears the floors together.")
         .task(milestone("spire_entered")).icon("minecraft:quartz_pillar"));
      c.add(new Quest("sp_5", "The First Elite", "Clear floor 5",
         "Every floor is held by one family of monsters. The fifth has an elite at their head.")
         .task(milestone("spire_5")).icon("minecraft:iron_block"));
      c.add(new Quest("sp_rank_a", "A-Rank Hunter", "Reach A rank",
         "A rank needs an A-rank boss cleared.")
         .task(milestone("rank_a")).icon("minecraft:gold_ingot"));
      c.add(new Quest("sp_10", "The Head Surgeon", "Clear floor 10",
         "He works in the Great Theatre, with four arms on his back. Strike while an arm is out and it breaks.")
         .task(milestone("spire_10")).icon("minecraft:gold_block"));
      c.add(new Quest("sp_15", "Colder, Hotter", "Clear floor 15", "Frost and flame take turns down here.")
         .task(milestone("spire_15")).icon("minecraft:diamond_block"));
      c.add(new Quest("sp_20", "The First Patient", "Clear floor 20",
         "The Citadel was built to keep one man alive. He is still down there.")
         .task(milestone("spire_20")).icon("minecraft:netherite_block")
         .reward(give("solo_leveling:skill_rune", 2)).reward(give("solo_leveling:reward_box", 3)).reward(hunterXp(40000)));
      book.add(c);

      c = new Chapter("dragons", "Dragons", "Find, hatch, tame and ride the dragons of this world.", "saintsdragons:ignivorus_egg");
      c.add(new Quest("dr_meet", "Here Be Dragons", "Encounter a dragon",
         "Dragons live out in the world, each kind in its own lands. You will know one when you see it.")
         .task(adv("saintsdragons:encounter_dragon")).icon("saintsdragons:dragon_encounter_icon"));
      c.add(new Quest("dr_scale", "Dragon Scale", "Get a dragon scale",
         "Scales are the start of everything dragon-made: binders, brushes and armour.")
         .task(adv("saintsdragons:acquire_dragon_scale")).icon("saintsdragons:dragon_scale_icon"));
      c.add(new Quest("dr_codex", "The Draconic Codex", "Craft the Draconic Codex",
         "The Codex tells you about every dragon: where it lives, what it eats, how to tame it.")
         .task(item("saintsdragons:draconic_codex", 1)).icon("saintsdragons:draconic_codex"));
      String[][] kinds = {{"ignivorus", "Ignivorus"}, {"cindervane", "Cindervane"}, {"raevyx", "Raevyx"}, {"atroxiia", "Atroxiia"},
         {"stegonaut", "Stegonaut"}, {"varasuchus", "Varasuchus"}, {"volitans", "Volitans"}, {"nulljaw", "Nulljaw"}};
      List<String> tames = new ArrayList<>();
      for (int i = 0; i < kinds.length; i++) {
         String k = kinds[i][0];
         Quest t = new Quest("dr_tame_" + k, "Tame a " + kinds[i][1], "Tame a " + kinds[i][1],
            "Any one tamed dragon finishes the next quest; the rest are there for collectors.")
            .after("dr_codex").task(adv("saintsdragons:tame_" + k)).optional()
            .at((i % 4) * 1.75 + 0.875, 3.5 + (i / 4) * 1.5);
         String egg = k.equals("nulljaw") || k.equals("stegonaut") || k.equals("varasuchus") || k.equals("volitans") ? k + "_binder" : k + "_egg";
         t.icon("saintsdragons:" + egg);
         c.add(t);
         tames.add(t.key);
      }
      Quest rider = new Quest("dr_rider", "Dragon Rider", "Tame any dragon",
         "You have a dragon of your own. Feed it, look after it, and take to the sky.")
         .task(check()).at(3.5, 7.0).icon("saintsdragons:dragon_binder_icon");
      rider.after.addAll(tames);
      rider.minDeps = 1;
      c.add(rider);
      c.add(new Quest("dr_lord", "Dragonlord", "Wear the full Dragonlord set",
         "The finest dragon-made armour in the world.")
         .after("dr_rider").task(adv("saintsdragons:dragonlord_armor_set")).at(5.25, 7.0).icon("saintsdragons:dragonlord_chestplate")
         .reward(give("solo_leveling:reward_box", 2)).reward(give("solo_leveling:mana_vial_supreme", 2)).reward(hunterXp(20000)));
      book.add(c);

      c = new Chapter("endgame", "Endgame", "The great bosses, S rank and level 100.", "minecraft:nether_star");
      c.add(new Quest("en_herald", "Scylla", "Defeat Scylla", "A storm given a body. She waits in the Acropolis, out in the ocean.")
         .task(kill("cataclysm:scylla", 1)).icon("minecraft:lightning_rod"));
      c.add(new Quest("en_ignis", "Ignis", "Defeat Ignis", "The lord of the flame. He waits in the Burning Arena, in the Nether.")
         .task(kill("cataclysm:ignis", 1)).icon("minecraft:anvil"));
      c.add(new Quest("en_leviathan", "The Leviathan", "Defeat the Leviathan", "It waits in the Sunken City, deep under the ocean.")
         .task(kill("cataclysm:the_leviathan", 1)).icon("minecraft:heart_of_the_sea"));
      c.add(new Quest("en_sovereign", "The Ender Guardian", "Defeat the Ender Guardian", "It guards the Ruined Citadel, in the End.")
         .task(kill("cataclysm:ender_guardian", 1)).icon("minecraft:wither_skeleton_skull"));
      c.add(new Quest("en_equilibrium", "Maledictus", "Defeat Maledictus", "The cursed king. He waits in the Frosted Prison.")
         .task(kill("cataclysm:maledictus", 1)).icon("minecraft:end_crystal"));
      c.add(new Quest("en_end", "The End", "Enter the End", "The End opens to hunters of level 60 and above.")
         .after("en_herald").task(dimension("minecraft:the_end")).icon("minecraft:end_stone").at(0, 3.5));
      c.add(new Quest("en_dragon", "The Ender Dragon", "Defeat the Ender Dragon", "The oldest dragon of all.")
         .task(kill("minecraft:ender_dragon", 1)).icon("minecraft:dragon_head").at(1.75, 3.5));
      c.add(new Quest("en_rank_s", "S-Rank Hunter", "Reach S rank", "S rank needs an S-rank boss cleared. Few ever get here.")
         .after("en_equilibrium").task(milestone("rank_s")).icon("minecraft:nether_star").at(8.75, 1.75));
      Quest top = new Quest("en_100", "Level 100", "Reach level 100",
         "The end of the hunter's path, and the start of whatever comes next. The System goes on to level 999.")
         .task(milestone("level_100")).icon("minecraft:beacon").at(8.75, 3.5);
      top.after.add("en_rank_s");
      top.after.add("en_dragon");
      top.reward(give("solo_leveling:skill_rune", 3)).reward(give("solo_leveling:reward_box", 3)).reward(hunterXp(100000));
      c.add(top);
      book.add(c);
      book.addAll(sideBooks());
      return book;
   }

   // ---------------------------------------------------------------- side books (docs/QUESTS.md, quiz round 3)

   static List<Chapter> sideBooks() {
      List<Chapter> side = new ArrayList<>();

      // every Silent Gear station, then the expansion's four elemental stations and the grinder
      Chapter c = new Chapter("smithing", "The Smithy", "Every Silent Gear station and what it is for.", "silentgear:gear_smithing_table").side();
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
      storm.after.clear();
      storm.after.add("sm_grinder");
      Quest abyss = c.add(new Quest("sm_crucible", "Abyssal Crucible", "Alloy with a shriek",
         "Abyssium hides in the deep dark. The crucible only works when a shrieker cries nearby.")
         .task(adv("sgexpansion:abyss_station")).icon("sgexpansion:abyssal_crucible").at(1.75, 3.5));
      abyss.after.clear();
      abyss.after.add("sm_grinder");
      Quest inferno = c.add(new Quest("sm_kiln", "Infernal Kiln", "Quench over lava",
         "Infernite is a Nether ore. Set the kiln over lava and let it burn for ten seconds.")
         .task(adv("sgexpansion:inferno_station")).icon("sgexpansion:infernal_kiln").at(3.5, 3.5));
      inferno.after.clear();
      inferno.after.add("sm_grinder");
      Quest tide = c.add(new Quest("sm_basin", "Tidal Basin", "Work it under water",
         "Prismatic coral grows on deep ocean reefs. Sink the basin and leave it under water for fifteen seconds.")
         .task(adv("sgexpansion:tide_station")).icon("sgexpansion:tidal_basin").at(5.25, 3.5));
      tide.after.clear();
      tide.after.add("sm_grinder");
      Quest balance = c.add(new Quest("sm_equilibrium", "Perfect Balance", "Make Equilibrium Alloy",
         "Storm, abyss, flame and tide fused into one. The finest metal the smithy can make.")
         .after("sm_anvil", "sm_crucible", "sm_kiln", "sm_basin").task(adv("sgexpansion:equilibrium_alloy"))
         .icon("sgexpansion:equilibrium_alloy_block").at(2.625, 5.25)
         .reward(give("solo_leveling:mana_vial_supreme", 2)).reward(give("solo_leveling:reward_box", 2)).reward(hunterXp(10000)));
      side.add(c);

      // hunter meals: Farmer's Delight and Croptopia, plain food to feasts
      c = new Chapter("cooking", "Hunter's Kitchen", "Good food keeps a hunter on their feet.", "farmersdelight:cooking_pot").side();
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
         .after("co_meal").reward(give("solo_leveling:reward_box", 1)).reward(hunterXp(3000)));
      side.add(c);

      // the world: camps, raids by family, notable lands, the Nether and the End
      c = new Chapter("exploring", "The Wide World", "Camps, raids, far lands and other worlds.", "minecraft:filled_map").side();
      c.add(new Quest("ex_camp", "A Camp Taken", "Secure a camp",
         "Camps sit along the roads to the Crown. Clear one and it becomes yours: a fire, a bed and a place to rest.")
         .task(milestone("camp_secured")).icon("minecraft:campfire"));
      c.add(new Quest("ex_camps3", "Holding the Road", "Secure 3 camps", "Each secured camp makes the next stretch of road safer.")
         .task(milestone("camps_3")).icon("minecraft:soul_campfire"));
      c.add(new Quest("ex_camps10", "Warden of the Roads", "Secure 10 camps", "Ten camps along the roads, all held.")
         .task(milestone("camps_10")).icon("minecraft:lantern"));
      // the key keeps its old number: the ids come from it, and with them the progress in existing worlds
      c.add(new Quest("ex_camps28", "Every Fire Lit", "Secure all 20 camps", "Every camp in the land, held.")
         .task(milestone("camps_20")).icon("minecraft:soul_lantern").optional()
         .reward(give("solo_leveling:skill_rune", 1)).reward(hunterXp(15000)));
      String[][] families = {{"undead", "The Restless Dead", "minecraft:skeleton_skull"}, {"beasts", "The Wild Hunt", "minecraft:bone"},
         {"constructs", "Broken Machines", "minecraft:iron_block"}, {"drakes", "Scale and Fang", "minecraft:dragon_breath"},
         {"frost", "Out of the Cold", "minecraft:blue_ice"}, {"flame", "Into the Fire", "minecraft:magma_block"},
         {"forest", "The Old Woods", "minecraft:moss_block"}, {"void", "Things from Elsewhere", "minecraft:ender_eye"}};
      List<String> raidKeys = new ArrayList<>();
      for (int i = 0; i < families.length; i++) {
         String f = families[i][0];
         Quest r = new Quest("ex_raid_" + f, families[i][1], "Clear a raid of " + f,
            "Every raided structure is held by one family of monsters. Clear one held by " + f + ".")
            .task(milestone("raid_" + f)).icon(families[i][2]).at((i % 4) * 1.75, 3.5 + (i / 4) * 1.75);
         c.add(r).after.clear(); // any time: no lines from the camps
         raidKeys.add(r.key);
      }
      Quest allRaids = new Quest("ex_raids_all", "Seasoned Raider", "Clear a raid of every family",
         "Undead, beasts, constructs, drakes, frost, flame, forest and void: you have faced them all.")
         .task(check()).icon("minecraft:netherite_sword").at(7.0, 4.375)
         .reward(give("solo_leveling:reward_box", 2)).reward(hunterXp(8000));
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
            .task(new Task("biome", map("biome", q(lands[i][0])))).icon(lands[i][2]).optional().at((i % 6) * 1.75, 8.75 + (i / 6) * 1.75);
         l.after.clear();
         c.add(l).after.clear();
      }
      Quest nether = c.add(new Quest("ex_nether", "The Nether", "Enter the Nether", "Fortresses, bastions and Infernite ore wait below.")
         .task(dimension("minecraft:the_nether")).icon("minecraft:netherrack").at(0, 13.125));
      nether.after.clear();
      c.add(new Quest("ex_fortress", "A Nether Fortress", "Find a Nether fortress")
         .task(adv("minecraft:nether/find_fortress")).icon("minecraft:nether_bricks").at(1.75, 13.125));
      c.add(new Quest("ex_bastion", "A Bastion", "Find a bastion remnant")
         .task(adv("minecraft:nether/find_bastion")).icon("minecraft:gilded_blackstone").at(3.5, 13.125));
      c.add(new Quest("ex_end", "The End", "Enter the End", "Find a stronghold, fill the portal and step through.")
         .task(dimension("minecraft:the_end")).icon("minecraft:end_stone").at(5.25, 13.125)).after.add("ex_nether");
      c.add(new Quest("ex_city", "An End City", "Find an End city")
         .task(adv("minecraft:end/find_end_city")).icon("minecraft:purpur_block").at(7.0, 13.125));
      c.add(new Quest("ex_wings", "Wings", "Find an elytra")
         .task(adv("minecraft:end/elytra")).icon("minecraft:elytra").at(8.75, 13.125)
         .reward(give("solo_leveling:reward_box", 1)).reward(hunterXp(5000)));
      side.add(c);

      // every dragon: egg, hatch, tame; then the sets
      c = new Chapter("dragonkind", "Dragonkind", "Every dragon of this world, egg to rider.", "saintsdragons:draconic_codex").side();
      String[][] eggs = {{"ignivorus", "Ignivorus"}, {"cindervane", "Cindervane"}, {"raevyx", "Raevyx"}, {"atroxiia", "Atroxiia"},
         {"stegonaut", "Stegonaut"}, {"varasuchus", "Varasuchus"}, {"volitans", "Volitans"}};
      for (int i = 0; i < eggs.length; i++) {
         String k = eggs[i][0];
         Quest egg = new Quest("dk_egg_" + k, eggs[i][1] + " Egg", "Get a " + eggs[i][1] + " egg", "Find one in its lands, or take one from a nest.")
            .task(adv("saintsdragons:acquire_" + k + "_egg")).icon("saintsdragons:" + k + "_egg").at(i * 1.75, 0);
         c.add(egg).after.clear();
         c.add(new Quest("dk_hatch_" + k, "Hatch a " + eggs[i][1], "Hatch it", "Keep the egg the way its kind likes until it hatches.")
            .after("dk_egg_" + k).task(adv("saintsdragons:hatch_" + k)).icon("saintsdragons:" + k + "_egg").at(i * 1.75, 1.75));
         c.add(new Quest("dk_tame_" + k, "Tame a " + eggs[i][1], "Tame it", "Grown dragons can be tamed. The Codex says how.")
            .after("dk_hatch_" + k).task(adv("saintsdragons:tame_" + k)).icon("saintsdragons:" + k + "_binder").at(i * 1.75, 3.5));
      }
      Quest nulljaw = c.add(new Quest("dk_tame_nulljaw", "Tame a Nulljaw", "Tame a Nulljaw", "The Nulljaw lays no egg you can carry. Tame one where it lives.")
         .task(adv("saintsdragons:tame_nulljaw")).icon("saintsdragons:nulljaw_binder").at(eggs.length * 1.75, 3.5));
      nulljaw.after.clear();
      Quest all = new Quest("dk_all", "Master of Dragons", "Tame every kind of dragon", "Eight kinds of dragon, all of them yours.")
         .task(check()).icon("saintsdragons:dragon_binder_icon").at(6.125, 5.25)
         .reward(give("solo_leveling:skill_rune", 1)).reward(give("solo_leveling:reward_box", 2)).reward(hunterXp(25000));
      for (String[] e : eggs) {
         all.after.add("dk_tame_" + e[0]);
      }
      all.after.add("dk_tame_nulljaw");
      c.add(all);
      Quest crucible = c.add(new Quest("dk_crucible", "Draconic Crucible", "Make a Draconic Crucible", "Dragon-made metal starts here: Dragonheart alloy and Worldroot.")
         .task(item("saintsdragons:draconic_crucible", 1)).icon("saintsdragons:draconic_crucible").at(0, 7.0));
      crucible.after.clear();
      c.add(new Quest("dk_dragonheart", "Dragonheart Alloy", "Make Dragonheart alloy")
         .task(item("saintsdragons:dragonheart_alloy", 1)).icon("saintsdragons:dragonheart_alloy").at(1.75, 7.0));
      c.add(new Quest("dk_worldroot", "Worldroot", "Make a Worldroot ingot")
         .task(item("saintsdragons:worldroot_ingot", 1)).icon("saintsdragons:worldroot_ingot").at(3.5, 7.0));
      c.add(new Quest("dk_tempest", "Blood Tempest", "Wear the full Blood Tempest set")
         .task(adv("saintsdragons:blood_tempest_armor_set")).icon("saintsdragons:blood_tempest_chestplate").at(5.25, 7.0));
      c.add(new Quest("dk_lord", "Dragonlord", "Wear the full Dragonlord set", "The finest dragon-made armour there is.")
         .task(adv("saintsdragons:dragonlord_armor_set")).icon("saintsdragons:dragonlord_chestplate").at(7.0, 7.0)
         .reward(give("solo_leveling:mana_vial_supreme", 2)).reward(hunterXp(10000)));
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
         b.append("\t\t\tdescription: [");
         for (String line : quest.text) {
            b.append(q(line)).append(", ");
         }
         b.append("]\n");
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
         if (!quest.rewards.isEmpty()) {
            b.append("\t\t\trewards: [\n");
            int i = 0;
            for (Reward r : quest.rewards) {
               b.append("\t\t\t\t{ id: ").append(q(id("reward/" + quest.key + "/" + i++))).append(", type: ").append(q(r.type()));
               r.fields().forEach((k, v) -> b.append(", ").append(k).append(": ").append(v));
               b.append(" }\n");
            }
            b.append("\t\t\t]\n");
         }
         b.append("\t\t\tsubtitle: ").append(q(quest.subtitle)).append("\n");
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
         b.append("\t\t\ttitle: ").append(q(quest.title)).append("\n");
         b.append("\t\t\tx: ").append(quest.x).append("d\n\t\t\ty: ").append(quest.y).append("d\n");
         b.append("\t\t}\n");
      }
      b.append("\t]\n");
      b.append("\tsubtitle: [").append(q(c.subtitle)).append("]\n");
      b.append("\ttitle: ").append(q(c.title)).append("\n}\n");
      return b.toString();
   }

   public static void main(String[] args) throws IOException {
      List<Chapter> book = book();
      Path chapters = OUT.resolve("chapters");
      Files.createDirectories(chapters);
      try (var old = Files.list(chapters)) {
         for (Path p : old.toList()) {
            Files.delete(p);
         }
      }
      String group = id("group/hunters_path"), sideGroup = id("group/side_books");
      Files.writeString(OUT.resolve("chapter_groups.snbt"), "{\n\tchapter_groups: [\n\t\t{ id: " + q(group) + ", title: \"The Hunter's Path\" }\n\t\t{ id: "
         + q(sideGroup) + ", title: \"Side Books\" }\n\t]\n}\n", StandardCharsets.UTF_8);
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
         	progression_mode: "default"
         	title: "Hunter's Handbook"
         	version: 13
         }
         """, StandardCharsets.UTF_8);
      int quests = 0;
      for (int i = 0; i < book.size(); i++) {
         Chapter c = book.get(i);
         Files.writeString(chapters.resolve(c.file + ".snbt"), chapter(c, c.side ? sideGroup : group, i).replace(", ]", " ]"), StandardCharsets.UTF_8);
         quests += c.quests.size();
      }
      System.out.println("wrote " + book.size() + " chapters, " + quests + " quests to " + OUT);
   }
}
