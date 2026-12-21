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
      final List<Quest> quests = new ArrayList<>();

      Chapter(String file, String title, String subtitle, String icon) {
         this.file = file;
         this.title = title;
         this.subtitle = subtitle;
         this.icon = icon;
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

      c = new Chapter("spire", "The Spire", "Forty floors, four guardians.", "minecraft:quartz_pillar");
      c.add(new Quest("sp_enter", "The Spire", "Enter the Spire",
         "The tower on the palace terraces holds forty floors. Every hunter on the server climbs it together.")
         .task(milestone("spire_entered")).icon("minecraft:quartz_pillar"));
      c.add(new Quest("sp_10", "The First Guardian", "Clear floor 10",
         "Every tenth floor has a guardian. Each one drops graded materials and its own Silent Gear material.")
         .task(milestone("spire_10")).icon("minecraft:iron_block"));
      c.add(new Quest("sp_rank_a", "A-Rank Hunter", "Reach A rank",
         "A rank needs an A-rank boss cleared.")
         .task(milestone("rank_a")).icon("minecraft:gold_ingot"));
      c.add(new Quest("sp_20", "The Second Guardian", "Clear floor 20", "Halfway up.")
         .task(milestone("spire_20")).icon("minecraft:gold_block"));
      c.add(new Quest("sp_30", "The Third Guardian", "Clear floor 30", "The air is thin up here, and the guardians are old.")
         .task(milestone("spire_30")).icon("minecraft:diamond_block"));
      c.add(new Quest("sp_40", "The Top of the Spire", "Clear floor 40",
         "The last guardian waits at the top.")
         .task(milestone("spire_40")).icon("minecraft:netherite_block")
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
      c.add(new Quest("en_herald", "The Tempest Herald", "Defeat the Tempest Herald", "A storm given a body.")
         .task(kill("sgexpansion:tempest_herald", 1)).icon("minecraft:lightning_rod"));
      c.add(new Quest("en_ignis", "Forgemaster Ignis", "Defeat Forgemaster Ignis", "The smith of the deep forge.")
         .task(kill("sgexpansion:forgemaster_ignis", 1)).icon("minecraft:anvil"));
      c.add(new Quest("en_leviathan", "The Leviathan", "Defeat the Leviathan", "It waits in the deep water.")
         .task(kill("sgexpansion:leviathan", 1)).icon("minecraft:heart_of_the_sea"));
      c.add(new Quest("en_sovereign", "The Hollow Sovereign", "Defeat the Hollow Sovereign", "A king of the abyss, still on his throne.")
         .task(kill("sgexpansion:hollow_sovereign", 1)).icon("minecraft:wither_skeleton_skull"));
      c.add(new Quest("en_equilibrium", "The Equilibrium", "Defeat the Equilibrium", "Storm, void, fire and tide, balanced in one.")
         .task(kill("sgexpansion:the_equilibrium", 1)).icon("minecraft:end_crystal"));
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
      return book;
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
      String group = id("group/hunters_path");
      Files.writeString(OUT.resolve("chapter_groups.snbt"),
         "{\n\tchapter_groups: [\n\t\t{ id: " + q(group) + ", title: \"The Hunter's Path\" }\n\t]\n}\n", StandardCharsets.UTF_8);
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
         Files.writeString(chapters.resolve(c.file + ".snbt"), chapter(c, group, i).replace(", ]", " ]"), StandardCharsets.UTF_8);
         quests += c.quests.size();
      }
      System.out.println("wrote " + book.size() + " chapters, " + quests + " quests to " + OUT);
   }
}
