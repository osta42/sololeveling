import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Structure catalogue for the Hunter Pack (see docs/RAIDS.md, "Which structures are raids").
 *
 * Reads every jar in a mods folder (read only), finds every worldgen structure, walks its
 * template pools, reads the piece NBTs and writes one line per structure with a score, a
 * class (raid / site / scenery), a grade for raids and an "unclear" flag for the owner.
 *
 * Run:   java tools/Catalogue.java <mods folder> <output folder> [details file] [report file]
 * Writes <output folder>/structure-catalogue.tsv. The optional details file lists everything
 * the data showed per structure (biomes, loot tables, entities, markers); the optional report
 * file holds the generated tables used in docs/STRUCTURES.md.
 *
 * Class, grade and unclear come from the rules in classify(); the hand decisions are in
 * OVERRIDES; code-built structures are matched to their NBT files through ALIAS; vanilla
 * structures are a fixed table (VANILLA) because the vanilla jar is not in the mods folder.
 */
public class Catalogue {

    // ------------------------------------------------------------------ hand tables

    /** Code-built structures: structure id -> prefixes of the NBT paths (same namespace) it is built from. "-" = none. */
    static final Map<String, String[]> ALIAS = new HashMap<>();
    /** id -> class, grade, unclear, reason. Empty field = keep the rule's value. */
    static final Map<String, String[]> OVERRIDES = new LinkedHashMap<>();
    /** Entities that count as a boss when placed in a piece or named by a spawner. */
    static final Set<String> BOSSES = new HashSet<>();
    /** Strong named monsters that are not full bosses. */
    static final Set<String> MINI = new HashSet<>();
    /** Structure ids (regex) that are never counted (the owner's decision on Deadly Deadly Dungeon's spawner pieces). */
    static final List<String> NOT_STRUCTURES = new ArrayList<>();

    static void alias(String id, String... prefixes) { ALIAS.put(id, prefixes); }
    static void over(String id, String cls, String grade, String unclear, String reason) { OVERRIDES.put(id, new String[]{cls, grade, unclear, reason}); }

    static { HandTables.fill(); }

    // ------------------------------------------------------------------ index

    static class Loc { ZipFile zip; ZipEntry entry; byte[] bytes; String jar;
        byte[] read() throws IOException { if (bytes != null) return bytes; try (InputStream in = zip.getInputStream(entry)) { return in.readAllBytes(); } } }
    static class Def { String id; String jar; String mod; Object json; String prefix; List<String> alsoIn = new ArrayList<>(); }

    static final Map<String, Def> structures = new TreeMap<>();
    static final Map<String, List<Def>> sets = new TreeMap<>();
    static final Map<String, Def> pools = new HashMap<>();
    static final Map<String, Loc> pieceLocs = new HashMap<>();
    static final Map<String, List<String>> piecesByNs = new HashMap<>();
    static final Map<String, List<Object>> biomeTags = new HashMap<>();
    static final Map<String, List<Object>> structureTags = new HashMap<>();
    static final Set<String> modIds = new HashSet<>();
    static final Map<String, String> jarMod = new HashMap<>();
    static final List<String> problems = new ArrayList<>();
    static final List<String> skipped = new ArrayList<>();
    static int jarCount = 0;

    static final String[] KINDS = {"worldgen/structure/", "worldgen/structure_set/", "worldgen/template_pool/",
        "tags/worldgen/biome/", "tags/worldgen/structure/", "tags/entity_type/", "structure/", "structures/"};

    static void indexEntry(String name, Loc loc, String jar) {
        int di = name.startsWith("data/") ? 0 : name.indexOf("/data/");
        if (di < 0) return;
        String prefix = di == 0 ? "" : name.substring(0, di);
        String rest = name.substring(di == 0 ? 5 : di + 6);
        int s = rest.indexOf('/');
        if (s < 0) return;
        String ns = rest.substring(0, s);
        String path = rest.substring(s + 1);
        for (String k : KINDS) {
            if (!path.startsWith(k)) continue;
            String rel = path.substring(k.length());
            boolean nbt = k.equals("structure/") || k.equals("structures/");
            if (nbt) {
                if (!rel.endsWith(".nbt")) return;
                String id = ns + ":" + rel.substring(0, rel.length() - 4);
                if (!prefix.isEmpty() && pieceLocs.containsKey(id)) return;
                pieceLocs.put(id, loc);
                piecesByNs.computeIfAbsent(ns, x -> new ArrayList<>()).add(id);
                return;
            }
            if (!rel.endsWith(".json")) return;
            String id = ns + ":" + rel.substring(0, rel.length() - 5);
            Object json;
            try { json = new Json(new String(loc.read(), StandardCharsets.UTF_8)).parse(); }
            catch (Exception e) { problems.add("JSON not parsed: " + jar + " " + name + " (" + e.getMessage() + ")"); return; }
            Def d = new Def(); d.id = id; d.jar = jar; d.json = json; d.prefix = prefix;
            switch (k) {
                case "worldgen/structure/" -> {
                    Def old = structures.get(id);
                    if (old == null) structures.put(id, d);
                    else if (!old.prefix.isEmpty() && prefix.isEmpty()) { d.alsoIn.add(old.jar); d.alsoIn.addAll(old.alsoIn); structures.put(id, d); }
                    else old.alsoIn.add(jar);
                }
                case "worldgen/structure_set/" -> sets.computeIfAbsent(id, x -> new ArrayList<>()).add(d);
                case "worldgen/template_pool/" -> { if (prefix.isEmpty() || !pools.containsKey(id)) pools.put(id, d); }
                case "tags/worldgen/biome/" -> addTag(biomeTags, id, json);
                case "tags/worldgen/structure/" -> addTag(structureTags, id, json);
                case "tags/entity_type/" -> { if (id.endsWith(":bosses") || id.endsWith("/bosses") || id.endsWith(":boss")) for (Object v : list(get(json, "values"))) { String sv = tagValue(v); if (sv != null && !sv.startsWith("#")) BOSSES.add(sv); } }
            }
            return;
        }
    }

    static void addTag(Map<String, List<Object>> tags, String id, Object json) {
        tags.computeIfAbsent(id, x -> new ArrayList<>()).addAll(list(get(json, "values")));
    }
    static String tagValue(Object v) { if (v instanceof String s) return s; Object id = get(v, "id"); return id instanceof String s ? s : null; }

    static void indexJar(Path jar, List<ZipFile> open) throws IOException {
        String jn = jar.getFileName().toString();
        ZipFile zf = new ZipFile(jar.toFile());
        open.add(zf);
        jarCount++;
        String display = null;
        for (Enumeration<? extends ZipEntry> en = zf.entries(); en.hasMoreElements(); ) {
            ZipEntry e = en.nextElement();
            if (e.isDirectory()) continue;
            String n = e.getName();
            if (n.equals("META-INF/neoforge.mods.toml") || n.equals("META-INF/mods.toml")) {
                String t; try (InputStream in = zf.getInputStream(e)) { t = new String(in.readAllBytes(), StandardCharsets.UTF_8); }
                // mod ids declared in [[mods]] only: a dependency entry also has a modId line
                String section = "";
                for (String line : t.split("\n")) {
                    String tl = line.trim();
                    if (tl.startsWith("[")) section = tl;
                    else if (section.startsWith("[[mods]]")) { java.util.regex.Matcher mm = java.util.regex.Pattern.compile("^modId\\s*=\\s*[\"']([^\"']+)[\"']").matcher(tl); if (mm.find()) modIds.add(mm.group(1)); }
                }
                java.util.regex.Matcher m;
                m = java.util.regex.Pattern.compile("(?m)^\\s*displayName\\s*=\\s*\"([^\"]+)\"").matcher(t);
                if (m.find() && display == null) display = m.group(1);
            } else if (n.endsWith(".jar") && n.startsWith("META-INF/")) {
                try (ZipInputStream zin = new ZipInputStream(zf.getInputStream(e))) {
                    for (ZipEntry ne; (ne = zin.getNextEntry()) != null; ) {
                        if (ne.isDirectory()) continue;
                        String nn = ne.getName();
                        if (!(nn.contains("data/") && (nn.endsWith(".json") || nn.endsWith(".nbt")))) continue;
                        if (!nn.contains("worldgen/") && !nn.contains("/structure") && !nn.contains("tags/")) continue;
                        Loc l = new Loc(); l.bytes = zin.readAllBytes(); l.jar = jn;
                        indexEntry(nn, l, jn);
                    }
                } catch (IOException ex) { problems.add("Nested jar not read: " + jn + " " + n); }
            } else if (n.contains("data/") && (n.endsWith(".json") || n.endsWith(".nbt"))) {
                Loc l = new Loc(); l.zip = zf; l.entry = e; l.jar = jn;
                indexEntry(n, l, jn);
            }
        }
        if (display == null || display.contains("${")) display = jn.replaceAll("\\.jar$", "").replaceAll("\\.mod$", "").replaceAll("[-_ +]*[vV]?\\d[\\w.+\\- \\[\\]]*$", "").replace('_', ' ').replace('-', ' ').trim();
        jarMod.put(jn, display);
    }

    // ------------------------------------------------------------------ pieces

    static class Piece {
        String id; boolean ok; String err;
        int x, y, z;
        int spawners, loot, mobs, beds, work, bells, villagers, jigsawTotal;
        Map<String, Integer> spawnerMobs = new TreeMap<>();
        Set<String> lootTables = new TreeSet<>();
        Map<String, Integer> ents = new TreeMap<>();
        List<String> jigsawPools = new ArrayList<>();
        Set<String> altars = new TreeSet<>();
        Set<String> markers = new TreeSet<>();
    }
    static final Map<String, Piece> pieceCache = new HashMap<>();
    static int piecesParsed = 0, piecesFailed = 0;

    static final Set<String> DECO = Set.of("item_frame", "glow_item_frame", "armor_stand", "painting", "minecart", "chest_minecart", "furnace_minecart",
        "hopper_minecart", "tnt_minecart", "boat", "chest_boat", "item", "leash_knot", "end_crystal", "block_display", "item_display", "text_display",
        "marker", "interaction", "falling_block", "experience_orb", "area_effect_cloud", "tnt", "command_block_minecart", "spawner_minecart");
    static final Set<String> PASSIVE = Set.of("cow", "pig", "sheep", "chicken", "horse", "donkey", "mule", "cat", "wolf", "parrot", "rabbit", "fox",
        "llama", "trader_llama", "camel", "goat", "bee", "axolotl", "frog", "tadpole", "turtle", "cod", "salmon", "tropical_fish", "pufferfish", "squid",
        "glow_squid", "dolphin", "bat", "mooshroom", "panda", "polar_bear", "ocelot", "strider", "allay", "sniffer", "armadillo", "snow_golem",
        "iron_golem", "skeleton_horse", "zombie_horse");
    static final Set<String> WORK = Set.of("minecraft:composter", "minecraft:smithing_table", "minecraft:fletching_table", "minecraft:cartography_table",
        "minecraft:lectern", "minecraft:grindstone", "minecraft:loom", "minecraft:stonecutter", "minecraft:blast_furnace", "minecraft:smoker");

    static String entityKind(String id) {
        String p = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        if (DECO.contains(p) || p.contains("minecart") || p.contains("boat") || p.contains("display") || p.contains("painting") || p.contains("frame") || p.contains("seat") || p.contains("dummy")) return "deco";
        if (p.equals("villager") || p.equals("wandering_trader") || p.contains("villager") && !p.contains("zombie") || p.contains("merchant") || p.contains("trader")) return "villager";
        if (id.startsWith("minecraft:") && PASSIVE.contains(p)) return "passive";
        return "mob";
    }

    static boolean present(String id) { int c = id.indexOf(':'); return c < 0 || id.startsWith("minecraft:") || modIds.contains(id.substring(0, c)); }

    static Piece piece(String id) {
        Piece p = pieceCache.get(id);
        if (p != null) return p;
        p = new Piece(); p.id = id;
        pieceCache.put(id, p);
        Loc loc = pieceLocs.get(id);
        if (loc == null) { p.err = "missing"; return p; }
        try {
            Nbt nbt = new Nbt(loc.read());
            Map<String, Object> root = nbt.readRoot();
            List<Object> size = list(root.get("size"));
            if (size.size() == 3) { p.x = num(size.get(0)); p.y = num(size.get(1)); p.z = num(size.get(2)); }
            List<Object> palette = list(root.get("palette"));
            if (palette.isEmpty()) { List<Object> pp = list(root.get("palettes")); if (!pp.isEmpty()) palette = list(pp.get(0)); }
            int[] counts = nbt.stateCounts;
            for (int i = 0; i < palette.size() && i < counts.length; i++) {
                if (counts[i] == 0) continue;
                Object st = palette.get(i);
                String name = str(get(st, "Name"));
                if (name == null) continue;
                String path = name.substring(name.indexOf(':') + 1);
                if (name.equals("minecraft:spawner") || name.equals("minecraft:trial_spawner")) p.spawners += counts[i];
                else if (name.equals("minecraft:jigsaw")) p.jigsawTotal += counts[i];
                else if (name.equals("minecraft:bell")) p.bells += counts[i];
                else if (WORK.contains(name)) p.work += counts[i];
                else if (name.startsWith("minecraft:") && path.endsWith("_bed")) { if ("head".equals(str(get(get(st, "Properties"), "part")))) p.beds += counts[i]; }
                else if (!name.startsWith("minecraft:") && path.matches(".*(altar|summon|boss|respawn|spawner|ritual|sacrific).*")) p.altars.add(name + " x" + counts[i]);
            }
            for (Object b : list(root.get("blocks"))) {
                Object bn = get(b, "nbt");
                if (bn == null) continue;
                int state = num(get(b, "state"));
                String name = state < palette.size() ? str(get(palette.get(state), "Name")) : null;
                if (name == null) name = "?";
                String lt = str(get(bn, "LootTable"));
                if (lt == null) lt = str(get(bn, "loot_table"));
                if (lt == null) lt = str(get(get(bn, "config"), "loot_table"));
                if (lt != null && !lt.isEmpty()) { p.lootTables.add(lt); if (!name.contains("suspicious_")) p.loot++; }
                if (name.equals("minecraft:jigsaw")) {
                    String pool = str(get(bn, "pool"));
                    if (pool != null && !pool.isEmpty() && !pool.equals("minecraft:empty")) p.jigsawPools.add(pool.contains(":") ? pool : "minecraft:" + pool);
                } else if (name.equals("minecraft:structure_block")) {
                    String md = str(get(bn, "metadata"));
                    if ("DATA".equals(str(get(bn, "mode"))) && md != null && !md.isEmpty()) p.markers.add(md);
                } else if (name.equals("minecraft:spawner")) {
                    String e = str(get(get(get(bn, "SpawnData"), "entity"), "id"));
                    if (e != null) p.spawnerMobs.merge(e, 1, Integer::sum);
                    else {
                        boolean any = false;
                        for (Object sp : list(get(bn, "SpawnPotentials"))) { String e2 = str(get(get(get(sp, "data"), "entity"), "id")); if (e2 != null) { p.spawnerMobs.merge(e2, 1, Integer::sum); any = true; } }
                        if (!any) p.spawnerMobs.merge("(unset)", 1, Integer::sum);
                    }
                } else if (name.equals("minecraft:trial_spawner")) {
                    boolean any = false;
                    for (String key : new String[]{"normal_config", "ominous_config"}) {
                        Object cfg = get(bn, key);
                        if (cfg instanceof String s) { p.spawnerMobs.merge("trial:" + s, 1, Integer::sum); any = true; }
                        else for (Object sp : list(get(cfg, "spawn_potentials"))) { String e2 = str(get(get(get(sp, "data"), "entity"), "id")); if (e2 != null) { p.spawnerMobs.merge(e2, 1, Integer::sum); any = true; } }
                        if (any) break;
                    }
                    for (Object sp : list(get(bn, "spawn_potentials"))) { String e2 = str(get(get(get(sp, "data"), "entity"), "id")); if (e2 != null) { p.spawnerMobs.merge(e2, 1, Integer::sum); any = true; } }
                    if (!any) p.spawnerMobs.merge("(trial, unset)", 1, Integer::sum);
                } else if (!name.startsWith("minecraft:")) {
                    // a mod's own spawner or altar block entity that names an entity
                    for (String key : new String[]{"SpawnData", "entity", "Entity", "EntityId", "entity_type", "mob"}) {
                        Object v = get(bn, key);
                        String e = v instanceof String s ? s : str(get(get(v, "entity"), "id"));
                        if (e != null && e.contains(":")) p.altars.add(name + " -> " + e);
                    }
                }
            }
            for (Object en : list(root.get("entities"))) {
                String eid = str(get(get(en, "nbt"), "id"));
                if (eid == null) continue;
                if (!present(eid)) { p.ents.merge(eid + " (mod not in pack)", 1, Integer::sum); continue; }
                p.ents.merge(eid, 1, Integer::sum);
                String kind = entityKind(eid);
                if (kind.equals("mob")) p.mobs++;
                if (kind.equals("villager")) p.villagers++;
                String lt = str(get(get(en, "nbt"), "LootTable"));
                if (lt != null && !lt.isEmpty()) { p.loot++; p.lootTables.add(lt); }
            }
            p.ok = true; piecesParsed++;
        } catch (Throwable t) {
            p.err = "unreadable (" + t.getClass().getSimpleName() + ")"; piecesFailed++;
            problems.add("NBT not parsed: " + loc.jar + " " + id + " (" + t + ")");
        }
        return p;
    }

    // ------------------------------------------------------------------ structures

    static class Row {
        String id, mod, jar, type, typeRaw, dimension = "", biomes = "", step = "", terrain = "", startHeight = "", startPool = "";
        int depth = -1, maxDist = -1;
        String setId = "", spacing = "", separation = "", placement = "";
        int distinct; double expPieces, expArea, spawners, loot, mobs, beds, work, villagerCount;
        String topSpawnPiece = "", topLootPiece = ""; int topSpawn, topLoot; boolean mini;
        int startX, startY, startZ, maxH, maxSide;
        String footprint = "", height = "";
        Map<String, Integer> spawnerMobs = new TreeMap<>(), ents = new TreeMap<>();
        Set<String> lootTables = new TreeSet<>(), altars = new TreeSet<>(), markers = new TreeSet<>(), bossNames = new TreeSet<>();
        Set<String> missing = new TreeSet<>(), poolsSeen = new TreeSet<>();
        boolean villagers, bell, villagerPool, bossEntity, bossHint, vanilla, thin;
        String bossCol = "", villageCol = "";
        double score; String cls = "", grade = "", unclear = "", reason = "";
        List<String> notes = new ArrayList<>();
        boolean byHand; String vSpawners, vMobs, vLoot;
    }

    static final int V = 8; // pieces, area, spawners, loot, mobs, beds, work, villagers
    static double[] pieceVec(Piece p) { return new double[]{1, (double) p.x * p.z, p.spawners, p.loot, p.mobs, p.beds, p.work, p.villagers}; }

    static List<String> elementPieces(Object element, List<String> out) {
        if (element instanceof Map<?, ?> m) {
            Object loc = m.get("location");
            if (loc instanceof String s) out.add(s.contains(":") ? s : "minecraft:" + s);
            for (Map.Entry<?, ?> e : m.entrySet()) if (!"location".equals(e.getKey()) && !"processors".equals(e.getKey())) elementPieces(e.getValue(), out);
        } else if (element instanceof List<?> l) for (Object o : l) elementPieces(o, out);
        return out;
    }

    /** Share of the square allowed by max_distance_from_center that a jigsaw is assumed to fill. A guess. */
    static final double FILL = 0.3;

    static void absorb(Row r, Piece p) {
        p.spawnerMobs.forEach((k, v) -> r.spawnerMobs.merge(k, v, Integer::sum));
        p.ents.forEach((k, v) -> r.ents.merge(k, v, Integer::sum));
        r.lootTables.addAll(p.lootTables); r.altars.addAll(p.altars); r.markers.addAll(p.markers);
                if (p.bells > 0) r.bell = true;
        r.maxH = Math.max(r.maxH, p.y); r.maxSide = Math.max(r.maxSide, Math.max(p.x, p.z));
        if (p.spawners > r.topSpawn) { r.topSpawn = p.spawners; r.topSpawnPiece = p.id; }
        if (p.loot > r.topLoot) { r.topLoot = p.loot; r.topLootPiece = p.id; }
    }

    static Row analyse(Def def) {
        Row r = new Row();
        Object j = def.json;
        r.id = def.id; r.jar = def.jar; r.mod = jarMod.getOrDefault(def.jar, def.jar);
        if (def.id.startsWith("minecraft:")) r.mod += " (replaces vanilla)";
        if (!def.prefix.isEmpty()) r.notes.add("inside optional pack " + def.prefix);
        if (!def.alsoIn.isEmpty()) r.notes.add("also defined in " + String.join(", ", def.alsoIn));
        r.typeRaw = strOr(get(j, "type"), "?");
        r.step = strOr(get(j, "step"), "");
        r.terrain = strOr(get(j, "terrain_adaptation"), "none");
        Object sh = get(j, "start_height");
        r.startHeight = sh == null ? "" : Json.write(sh);
        Object sp = get(j, "start_pool");
        r.startPool = sp instanceof String s ? (s.contains(":") ? s : "minecraft:" + s) : "";
        for (String k : new String[]{"size", "max_depth", "depth"}) if (get(j, k) instanceof Double dd) { r.depth = dd.intValue(); break; }
        Object md = get(j, "max_distance_from_center");
        if (md instanceof Double dd) r.maxDist = dd.intValue();
        else if (get(md, "horizontal") instanceof Double dd) r.maxDist = dd.intValue();
        biomes(r, get(j, "biomes"));

        // placement
        for (Map.Entry<String, List<Def>> e : sets.entrySet()) {
            for (Def sd : e.getValue()) {
                boolean has = false;
                for (Object s : list(get(sd.json, "structures"))) if (def.id.equals(str(get(s, "structure")))) has = true;
                if (!has) continue;
                if (!r.setId.isEmpty() && !sd.jar.equals(def.jar)) continue;
                Object pl = get(sd.json, "placement");
                r.setId = e.getKey();
                r.placement = strOr(get(pl, "type"), "?");
                r.spacing = get(pl, "spacing") instanceof Double dd ? String.valueOf(dd.intValue()) : (get(pl, "distance") instanceof Double d2 ? "rings d" + d2.intValue() : "");
                r.separation = get(pl, "separation") instanceof Double dd ? String.valueOf(dd.intValue()) : (get(pl, "count") instanceof Double d2 ? "count " + d2.intValue() : "");
            }
        }
        if (r.setId.isEmpty()) r.notes.add("in no structure set");

        if (!r.startPool.isEmpty()) {
            r.type = "jigsaw";
            int size = r.depth < 0 ? 7 : r.depth;
            // reachable pieces, bounded by depth
            Set<String> pieces = new LinkedHashSet<>();
            Set<String> frontier = new LinkedHashSet<>(List.of(r.startPool));
            Set<String> seenPools = new HashSet<>();
            for (int d = 0; d <= size && !frontier.isEmpty() && d <= 40; d++) {
                Set<String> next = new LinkedHashSet<>();
                for (String pool : frontier) {
                    if (!seenPools.add(pool)) continue;
                    Def pd = pools.get(pool);
                    if (pd == null) { r.missing.add("pool " + pool); continue; }
                    r.poolsSeen.add(pool);
                    String fb = str(get(pd.json, "fallback"));
                    if (fb != null && !fb.equals("minecraft:empty") && !fb.equals("empty")) next.add(fb.contains(":") ? fb : "minecraft:" + fb);
                    for (Object el : list(get(pd.json, "elements"))) for (String pid : elementPieces(get(el, "element"), new ArrayList<>())) {
                        Piece p = piece(pid);
                        if (!p.ok) { r.missing.add("piece " + pid + " " + p.err); continue; }
                        if (pieces.add(pid)) { absorb(r, p); if (d == 0 && (long) p.x * p.z >= (long) r.startX * r.startZ) { r.startX = p.x; r.startY = p.y; r.startZ = p.z; } }
                        next.addAll(p.jigsawPools);
                    }
                }
                frontier = next;
            }
            for (String pool : seenPools) if (pool.matches(".*villager.*") && !pool.contains("zombie")) r.villagerPool = true;
            r.distinct = pieces.size();
            // expected content of one generated structure: fill level by level (as the game does) until the room runs out
            int md2 = r.maxDist > 0 ? r.maxDist : 80;
            double startArea = (double) r.startX * r.startZ;
            double cap = Math.max(startArea, FILL * Math.pow(2.0 * md2 + Math.max(r.startX, r.startZ), 2));
            double[] e = new double[V];
            Map<String, Double> cur = new HashMap<>();
            cur.put(r.startPool, 1.0);
            for (int d = 0; d <= size && !cur.isEmpty(); d++) {
                double[] level = new double[V];
                Map<String, Double> next = new HashMap<>();
                for (Map.Entry<String, Double> ce : cur.entrySet()) {
                    Def pd = pools.get(ce.getKey());
                    if (pd == null) continue;
                    List<Object> els = list(get(pd.json, "elements"));
                    double total = 0;
                    for (Object el : els) total += Math.max(1, numOr(get(el, "weight"), 1));
                    for (Object el : els) {
                        double w = ce.getValue() * Math.max(1, numOr(get(el, "weight"), 1)) / total;
                        for (String pid : elementPieces(get(el, "element"), new ArrayList<>())) {
                            Piece p = piece(pid);
                            if (!p.ok) continue;
                            double[] v = pieceVec(p);
                            for (int i = 0; i < V; i++) level[i] += w * v[i];
                            if (d < size) {
                                double f = d == 0 || p.jigsawTotal <= 1 ? 1.0 : (p.jigsawTotal - 1.0) / p.jigsawTotal;
                                for (String jp : p.jigsawPools) next.merge(jp, w * f, Double::sum);
                            }
                        }
                    }
                }
                if (d > 0 && e[1] + level[1] > cap) {
                    double frac = Math.max(0, (cap - e[1]) / level[1]);
                    for (int i = 0; i < V; i++) e[i] += frac * level[i];
                    break;
                }
                for (int i = 0; i < V; i++) e[i] += level[i];
                next.values().removeIf(x -> x < 1e-4);
                cur = next;
            }
            r.expPieces = Math.max(Math.min(1, r.distinct), e[0]); r.expArea = Math.max(startArea, e[1]);
            r.spawners = e[2]; r.loot = e[3]; r.mobs = e[4]; r.beds = e[5]; r.work = e[6]; r.villagerCount = e[7];
            if (r.distinct == 0) r.thin = true;
            if (r.expPieces <= 1.05 && r.distinct >= 1) r.footprint = r.startX + "x" + r.startZ;
            else { int side = (int) Math.round(Math.sqrt(r.expArea)); side = Math.max(side, Math.max(r.startX, r.startZ)); r.footprint = "~" + side + "x" + side; }
            r.height = r.maxH > 0 ? (r.expPieces <= 1.05 ? "" : "~") + r.maxH : "";
        } else {
            r.type = "code-built";
            String ns = def.id.substring(0, def.id.indexOf(':'));
            String name = def.id.substring(def.id.indexOf(':') + 1);
            String[] prefixes = ALIAS.get(def.id);
            if (prefixes == null) prefixes = new String[]{name};
            List<String> matched = new ArrayList<>();
            for (String pid : piecesByNs.getOrDefault(ns, List.of())) {
                String path = pid.substring(pid.indexOf(':') + 1);
                for (String pre : prefixes) if (!pre.equals("-") && (path.startsWith(pre) || path.contains("/" + pre))) { matched.add(pid); break; }
            }
            Collections.sort(matched);
            double area = 0;
            for (String pid : matched) {
                Piece p = piece(pid);
                if (!p.ok) { r.missing.add("piece " + pid + " " + p.err); continue; }
                absorb(r, p); r.distinct++;
                area += (double) p.x * p.z; r.spawners += p.spawners; r.loot += p.loot; r.mobs += p.mobs; r.beds += p.beds; r.work += p.work; r.villagerCount += p.villagers;
                if ((long) p.x * p.z >= (long) r.startX * r.startZ) { r.startX = p.x; r.startY = p.y; r.startZ = p.z; }
            }
            r.expPieces = r.distinct; r.expArea = area;
            if (r.distinct == 0) { r.thin = true; r.notes.add("no piece files matched"); }
            else if (r.distinct == 1) { r.type = "single template (code)"; r.footprint = r.startX + "x" + r.startZ; r.height = "" + r.maxH; }
            else { int side = (int) Math.round(Math.sqrt(area)); r.footprint = "~" + side + "x" + side + " (all " + r.distinct + " pieces)"; r.height = "~" + r.maxH; }
        }
        if (r.type.equals("jigsaw") && r.distinct == 1 && r.poolsSeen.size() == 1) r.type = "single template";
        finish(r);
        return r;
    }

    static void finish(Row r) {
        r.villagers = r.villagerCount >= 1.5;
        for (String e : r.ents.keySet()) { if (BOSSES.contains(e)) { r.bossEntity = true; r.bossNames.add(e); } else if (MINI.contains(e)) { r.mini = true; r.bossNames.add(e + " (mini)"); } }
        for (String e : r.spawnerMobs.keySet()) { if (!present(e)) continue; if (BOSSES.contains(e)) { r.bossEntity = true; r.bossNames.add(e + " (spawner)"); } else if (MINI.contains(e)) { r.mini = true; r.bossNames.add(e + " (mini, spawner)"); } }
        for (String a : r.altars) {
            r.bossHint = true; r.bossNames.add("block " + a);
            int i = a.indexOf(" -> "); if (i > 0 && BOSSES.contains(a.substring(i + 4))) r.bossEntity = true;
        }
        for (String m : r.markers) {
            String ml = m.toLowerCase(Locale.ROOT);
            for (String b : BOSSES) { String bp = b.substring(b.indexOf(':') + 1); if (bp.length() >= 4 && ml.contains(bp)) { r.bossHint = true; r.bossNames.add("marker " + m); } }
            if (ml.contains("boss")) { r.bossHint = true; r.bossNames.add("marker " + m); }
        }
        r.bossCol = String.join(", ", r.bossNames);
        List<String> vs = new ArrayList<>();
        if (r.villagerCount >= 0.5) vs.add("villagers " + fmt(r.villagerCount));
        if (r.villagerPool) vs.add("villager pool");
        if (r.bell) vs.add("bell");
        if (r.beds >= 0.5) vs.add("beds " + fmt(r.beds));
        if (r.work >= 0.5) vs.add("workstations " + fmt(r.work));
        r.villageCol = String.join(", ", vs);
        classify(r);
    }

    // ------------------------------------------------------------------ biomes and dimension

    static final Set<String> NETHER = Set.of("minecraft:nether_wastes", "minecraft:crimson_forest", "minecraft:warped_forest", "minecraft:soul_sand_valley", "minecraft:basalt_deltas");
    static final Set<String> END = Set.of("minecraft:the_end", "minecraft:end_highlands", "minecraft:end_midlands", "minecraft:small_end_islands", "minecraft:end_barrens");

    static void biomes(Row r, Object b) {
        List<String> top = new ArrayList<>();
        if (b instanceof String s) top.add(s);
        else if (b instanceof List<?> l) for (Object o : l) { String s = tagValue(o); if (s != null) top.add(s); }
        else if (b != null) top.add(Json.write(b));
        r.biomes = String.join(", ", top);
        Set<String> leaves = new TreeSet<>();
        for (String s : top) resolve(s, leaves, new HashSet<>());
        Set<String> dims = new TreeSet<>();
        for (String s : leaves) dims.add(dimOf(s));
        if (leaves.isEmpty()) { r.dimension = "none (no biomes)"; r.notes.add("biome list is empty: does not generate"); }
        else r.dimension = String.join("+", dims);
    }
    static void resolve(String s, Set<String> leaves, Set<String> seen) {
        if (!s.startsWith("#")) { leaves.add(s); return; }
        String tag = s.substring(1);
        // a tag that names its dimension is taken at its word
        if (tag.matches(".*[:/](is|in)_(the_)?(end|nether|overworld)$")) { leaves.add(s); return; }
        if (!seen.add(tag)) return;
        List<Object> vals = biomeTags.get(tag);
        if (vals == null) { leaves.add(s); return; }
        for (Object v : vals) {
            String sv = tagValue(v);
            if (sv == null) continue;
            // optional entries for mods that are not in the pack do not count
            boolean optional = Boolean.FALSE.equals(get(v, "required"));
            if (optional && (sv.startsWith("#") ? !biomeTags.containsKey(sv.substring(1)) : !present(sv))) continue;
            resolve(sv, leaves, seen);
        }
    }
    static String dimOf(String s) {
        String p = s.toLowerCase(Locale.ROOT);
        if (!p.contains(":")) p = "minecraft:" + p;
        if (NETHER.contains(p) || p.contains("nether") || p.startsWith("incendium:") || p.contains("bastion")) return "nether";
        if (END.contains(p) || p.contains("is_end") || p.contains("the_end") || p.contains("end_city") || p.matches(".*[:/_]end(_.*|$)") || p.startsWith("nullscape:") || p.startsWith("stellarity:") || p.contains("in_end")) return "end";
        return "overworld";
    }

    // ------------------------------------------------------------------ score, class, grade

    static double[] parts(Row r) {
        double side = Math.sqrt(Math.max(0, r.expArea));
        double size = Math.min(25, side / 4);
        double height = Math.min(8, r.maxH / 8.0);
        double pcs = Math.min(12, 3 * (Math.log(1 + r.expPieces) / Math.log(2)));
        double spawn = Math.min(20, 3 * r.spawners);
        double mobs = Math.min(10, r.mobs);
        double boss = r.bossEntity ? 25 : (r.mini || r.bossHint) ? 12 : 0;
        double loot = Math.min(15, 1.5 * r.loot);
        double village = villageStrong(r) ? -30 : (r.bell || r.villagerCount >= 0.5 || (r.beds >= 4 && r.work >= 2) ? -10 : 0);
        return new double[]{size, height, pcs, spawn, mobs, boss, loot, village};
    }
    static boolean villageStrong(Row r) { return r.villagers || r.villagerPool || (r.bell && r.beds >= 3); }

    static final java.util.regex.Pattern DUNGEONISH = java.util.regex.Pattern.compile("dungeon|crypt|tomb|catacomb|lair|vault|labyrinth|maze|mineshaft|stronghold|fortress|keep|citadel|castle|temple|pyramid|prison|sewer|bunker|nest|arena|palace|tower|bastion|monastery|mausoleum|mine$|mines|hideout|chamber");

    static void classify(Row r) {
        double[] p = parts(r);
        double s = 0; for (double v : p) s += v;
        r.score = Math.round(s * 10) / 10.0;
        boolean danger = r.spawners >= 0.5 || r.mobs >= 1 || r.bossEntity || r.mini || r.bossHint;
        boolean fight = r.spawners >= 0.8 || r.mobs >= 4 || r.mini || r.bossHint;
        boolean village = villageStrong(r);
        boolean under = r.step.contains("underground") || DUNGEONISH.matcher(r.id.substring(r.id.indexOf(':') + 1)).find();
        String why = "";
        r.cls = ""; r.grade = ""; r.unclear = "";
        if (r.thin && r.startPool.startsWith("minecraft:village/")) { r.cls = "scenery"; why = "a village made of vanilla pieces, not parsed"; }
        else if (r.thin && r.type.equals("jigsaw") && r.missing.isEmpty()) { r.cls = "scenery"; why = "no template pieces, only placed features"; }
        else if (r.thin) { r.cls = "site"; r.unclear = "yes"; why = r.type.equals("jigsaw") ? "piece files not found" : "no piece data (built by code)"; }
        else if (village && !r.bossEntity) {
            r.cls = "scenery";
            if (r.spawners >= 3) { double b = r.score + 30; r.cls = "raid"; r.grade = b < G2 ? "1" : b < G3 ? "2" : b < G4 ? "3" : "4"; r.unclear = "yes"; why = "village signs but " + fmt(r.spawners) + " spawners"; }
            else if (r.mini) { r.unclear = "yes"; why = "village signs but a strong monster"; }
        }
        else if (r.bossEntity) {
            if (r.expArea < 600 && r.expPieces < 3 && r.spawners < 1) { r.cls = "site"; r.unclear = "yes"; why = "boss in the open, no dungeon around it"; }
            else {
                r.cls = "raid"; r.grade = "5";
                if (r.score < 50) { r.unclear = "yes"; why = "boss in a small structure"; }
                else if (village) { r.unclear = "yes"; why = "boss and village signs together"; }
            }
        }
        else if (fight && (r.score >= RAID_SCORE || (r.spawners >= 0.8 && under && r.score >= ROOM_SCORE))) {
            r.cls = "raid";
            r.grade = r.score < G2 ? "1" : r.score < G3 ? "2" : r.score < G4 ? "3" : "4";
            if (r.bossHint) { r.unclear = "yes"; why = "boss only hinted by a block or marker"; }
            else if (r.score >= RAID_SCORE && r.score < RAID_SCORE + 2 && !under) { r.unclear = "yes"; why = "score on the raid/site line"; }
        }
        else if (danger || r.loot >= 0.5) {
            r.cls = "site";
            if (r.bossHint) { r.unclear = "yes"; why = "boss only hinted by a block or marker"; }
            else if (fight && r.score >= RAID_SCORE - 2 && !r.id.matches(".*(outpost|camp|campsite)(_.*|$)")) { r.unclear = "yes"; why = "score on the raid/site line"; }
        }
        else r.cls = "scenery";
        String nm = r.id.substring(r.id.indexOf(':') + 1);
        if (r.cls.equals("raid") && !r.bossEntity && !r.mini && !r.bossHint && r.score < G3 && nm.matches(".*(outpost|camp|campsite)(_.*|$)")) { r.cls = "site"; r.grade = ""; r.unclear = ""; why = "an outpost or camp: a site by the owner's definition"; }
        if (r.cls.equals("raid") && r.unclear.isEmpty() && nm.contains("village")) { r.unclear = "yes"; why = "named a village but hostile"; }
        if (!r.missing.isEmpty() && r.unclear.isEmpty() && !r.cls.equals("scenery")) {
            long miss = r.missing.stream().filter(m -> !m.startsWith("pool minecraft:") && !m.startsWith("piece minecraft:")).count();
            if (miss > 0 && r.distinct <= miss) { r.unclear = "yes"; why = "most piece files missing"; }
        }
        r.reason = why;
        if (r.dimension.startsWith("none")) { r.reason = (r.reason.isEmpty() ? "" : r.reason + "; ") + "has no biomes, does not generate"; }
        String[] o = OVERRIDES.get(r.id);
        if (o != null) {
            if (!o[0].isEmpty()) { r.cls = o[0]; r.grade = o[1]; }
            else if (!o[1].isEmpty()) r.grade = o[1];
            if (!o[2].isEmpty()) r.unclear = o[2].equals("no") ? "" : "yes";
            if (!o[3].isEmpty()) r.reason = o[3]; else if (o[2].equals("no")) r.reason = "";
            r.byHand = true;
        }
        if (r.cls.equals("raid") && r.grade.isEmpty()) r.grade = "1";
        if (!r.cls.equals("raid")) r.grade = "";
    }
    static final double ROOM_SCORE = 12, RAID_SCORE = 30, G2 = 30, G3 = 45, G4 = 60;

    // ------------------------------------------------------------------ output

    static String fmt(double d) {
        if (d >= 10 || Math.abs(d - Math.round(d)) < 0.05) return String.valueOf(Math.round(d));
        return String.format(Locale.ROOT, "%.1f", d);
    }
    static String clip(String s, int n) { return s.length() <= n ? s : s.substring(0, n - 3) + "..."; }
    static String mobsCol(Map<String, Integer> m) {
        List<Map.Entry<String, Integer>> l = new ArrayList<>(m.entrySet());
        l.sort((a, b) -> b.getValue() - a.getValue());
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (Map.Entry<String, Integer> e : l) { if (n++ == 6) { sb.append(", +").append(l.size() - 6).append(" more"); break; } if (sb.length() > 0) sb.append(", "); sb.append(e.getKey()); }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) { System.err.println("usage: java Catalogue.java <mods folder> <output folder> [details file] [report file]"); System.exit(2); }
        Path mods = Paths.get(args[0]), out = Paths.get(args[1]);
        List<Path> jars = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(mods)) { for (Path p : ds) { String n = p.getFileName().toString().toLowerCase(Locale.ROOT); if (n.endsWith(".jar") || n.endsWith(".zip")) jars.add(p); } }
        jars.sort(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)));
        List<ZipFile> open = new ArrayList<>();
        for (Path j : jars) { try { indexJar(j, open); } catch (IOException e) { problems.add("Jar not read: " + j.getFileName() + " (" + e.getMessage() + ")"); } }

        List<Row> rows = new ArrayList<>();
        for (Def d : structures.values()) {
            if (!conditionsMet(d.json)) { skipped.add(d.id + " (" + jarMod.get(d.jar) + "): needs a mod that is not in the pack"); continue; }
            boolean not = false;
            for (String rx : NOT_STRUCTURES) if (d.id.matches(rx)) not = true;
            if (not) { skipped.add(d.id + " (" + jarMod.get(d.jar) + "): not counted as a structure (owner's decision)"); continue; }
            rows.add(analyse(d));
        }
        Map<String, Row> van = new LinkedHashMap<>();
        for (Row v : HandTables.vanilla()) van.put(v.id, v);
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i), v = van.remove(r.id);
            if (v == null || !r.thin) continue;
            v.mod = r.mod; v.spacing = r.spacing; v.separation = r.separation; v.reason = v.reason.replace("vanilla, not parsed", "vanilla pieces, not parsed");
            rows.set(i, v);
        }
        rows.addAll(van.values());
        rows.sort(Comparator.comparing((Row r) -> r.mod.toLowerCase(Locale.ROOT)).thenComparing(r -> r.id));

        Files.createDirectories(out);
        StringBuilder tsv = new StringBuilder("id\tmod\tclass\tgrade\tunclear\treason\tdimension\ttype\tpieces\test_footprint\test_height\tspawners\tspawner_mobs\tloot_containers\tboss\tvillage_signs\tspacing\tseparation\tscore\n");
        for (Row r : rows) {
            tsv.append(String.join("\t", r.id, r.mod, r.cls, r.grade, r.unclear, r.reason, r.dimension, r.type, String.valueOf(r.distinct), r.footprint, r.height,
                r.vanilla ? r.vSpawners : fmt(r.spawners), r.vanilla ? r.vMobs : mobsCol(r.spawnerMobs), r.vanilla ? r.vLoot : fmt(r.loot), clip(r.bossCol, 160), r.villageCol, r.spacing, r.separation, r.vanilla ? "" : fmt1(r.score))).append('\n');
        }
        Files.writeString(out.resolve("structure-catalogue.tsv"), tsv.toString(), StandardCharsets.UTF_8);

        if (args.length > 2) Files.writeString(Paths.get(args[2]), details(rows), StandardCharsets.UTF_8);
        if (args.length > 3) Files.writeString(Paths.get(args[3]), report(rows), StandardCharsets.UTF_8);
        for (ZipFile z : open) z.close();
        System.out.println("jars read: " + jarCount + ", structures: " + rows.size() + ", skipped: " + skipped.size() + ", pieces read: " + piecesParsed + ", pieces unreadable: " + piecesFailed + ", problems: " + problems.size());
        Map<String, Integer> c = new TreeMap<>();
        for (Row r : rows) { c.merge("class " + r.cls, 1, Integer::sum); if (!r.grade.isEmpty()) c.merge("grade " + r.grade, 1, Integer::sum); if (!r.unclear.isEmpty()) c.merge("unclear", 1, Integer::sum); }
        System.out.println(c);
    }
    static String fmt1(double d) { return String.format(Locale.ROOT, "%.1f", d); }

    static boolean conditionsMet(Object json) {
        for (Object c : list(get(json, "neoforge:conditions"))) if (!cond(c)) return false;
        Object rm = get(json, "required_mods");
        if (rm instanceof String m && !modIds.contains(m)) return false;
        for (Object m : list(rm)) if (m instanceof String ms && !modIds.contains(ms)) return false;
        Object f = get(json, "fabric:load_conditions");
        for (Object c : list(f)) if (!cond(c)) return false;
        return true;
    }
    static boolean cond(Object c) {
        String t = strOr(get(c, "type"), strOr(get(c, "condition"), ""));
        if (t.endsWith("mod_loaded")) return modIds.contains(str(get(c, "modid")));
        if (t.endsWith(":not")) return !cond(get(c, "value"));
        if (t.endsWith(":and")) { for (Object v : list(get(c, "values"))) if (!cond(v)) return false; return true; }
        if (t.endsWith(":or")) { for (Object v : list(get(c, "values"))) if (cond(v)) return true; return list(get(c, "values")).isEmpty(); }
        if (t.endsWith("all_mods_loaded")) { for (Object v : list(get(c, "values"))) if (!modIds.contains(str(v))) return false; return true; }
        if (t.endsWith("any_mods_loaded")) { for (Object v : list(get(c, "values"))) if (modIds.contains(str(v))) return true; return false; }
        return true;
    }

    static String details(List<Row> rows) {
        StringBuilder sb = new StringBuilder();
        for (Row r : rows) {
            if (r.vanilla) { sb.append("== ").append(r.id).append("  [").append(r.mod).append("]  ").append(r.cls).append(r.grade.isEmpty() ? "" : " g" + r.grade).append("  (fixed table)\n"); continue; }
            double[] p = parts(r);
            sb.append("== ").append(r.id).append("  [").append(r.mod).append("]  ").append(r.cls).append(r.grade.isEmpty() ? "" : " g" + r.grade).append(r.unclear.isEmpty() ? "" : " UNCLEAR").append("  score ").append(r.score).append('\n');
            sb.append(String.format(Locale.ROOT, "   parts size %.1f height %.1f pieces %.1f spawners %.1f mobs %.1f boss %.1f loot %.1f village %.1f%n", p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7]));
            sb.append("   type ").append(r.typeRaw).append(" (").append(r.type).append(") step ").append(r.step).append(" terrain ").append(r.terrain).append(" start_height ").append(r.startHeight).append(" depth ").append(r.depth).append(" max_dist ").append(r.maxDist).append('\n');
            sb.append("   biomes ").append(clip(r.biomes, 300)).append(" -> ").append(r.dimension).append('\n');
            sb.append("   set ").append(r.setId).append(" ").append(r.placement).append(" spacing ").append(r.spacing).append(" separation ").append(r.separation).append('\n');
            sb.append("   start_pool ").append(r.startPool).append(" pools ").append(r.poolsSeen.size()).append(" distinct pieces ").append(r.distinct).append(" expected pieces ").append(fmt(r.expPieces)).append(" start ").append(r.startX + "x" + r.startY + "x" + r.startZ).append(" footprint ").append(r.footprint).append(" height ").append(r.height).append('\n');
            sb.append("   spawners ").append(fmt(r.spawners)).append(" ").append(r.spawnerMobs).append(" placed mobs ").append(fmt(r.mobs)).append(" loot ").append(fmt(r.loot)).append('\n');
            if (!r.ents.isEmpty()) sb.append("   entities ").append(r.ents).append('\n');
            if (r.topSpawn > 0 || r.topLoot > 0) sb.append("   top pieces: spawners ").append(r.topSpawn).append(" in ").append(r.topSpawnPiece).append("; loot ").append(r.topLoot).append(" in ").append(r.topLootPiece).append('\n');
            if (!r.lootTables.isEmpty()) sb.append("   loot tables ").append(clip(r.lootTables.toString(), 600)).append('\n');
            if (!r.altars.isEmpty()) sb.append("   special blocks ").append(r.altars).append('\n');
            if (!r.markers.isEmpty()) sb.append("   data markers ").append(clip(r.markers.toString(), 400)).append('\n');
            if (!r.villageCol.isEmpty()) sb.append("   village signs ").append(r.villageCol).append('\n');
            if (!r.missing.isEmpty()) sb.append("   missing ").append(clip(r.missing.toString(), 400)).append('\n');
            if (!r.notes.isEmpty()) sb.append("   notes ").append(r.notes).append('\n');
            if (!r.reason.isEmpty()) sb.append("   reason ").append(r.reason).append('\n');
        }
        sb.append("\n== SKIPPED\n"); for (String s : skipped) sb.append(s).append('\n');
        sb.append("\n== PROBLEMS\n"); for (String s : problems) sb.append(s).append('\n');
        sb.append("\n== BOSS IDS\n").append(new TreeSet<>(BOSSES)).append('\n');
        return sb.toString();
    }

    static String report(List<Row> rows) {
        StringBuilder sb = new StringBuilder();
        Map<String, int[]> perMod = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        int[] cls = new int[3], grades = new int[6]; int unclear = 0;
        for (Row r : rows) {
            int ci = r.cls.equals("raid") ? 0 : r.cls.equals("site") ? 1 : 2;
            cls[ci]++;
            int[] m = perMod.computeIfAbsent(r.mod, k -> new int[10]);
            m[ci]++;
            if (!r.grade.isEmpty()) { grades[Integer.parseInt(r.grade)]++; m[2 + Integer.parseInt(r.grade)]++; }
            if (!r.unclear.isEmpty()) { unclear++; m[8]++; }
        }
        sb.append("### Totals\n\n");
        sb.append("| | Count |\n|---|---|\n| Structures | ").append(rows.size()).append(" |\n| Raid | ").append(cls[0]).append(" |\n| Site | ").append(cls[1]).append(" |\n| Scenery | ").append(cls[2]).append(" |\n| Flagged unclear | ").append(unclear).append(" |\n\n");
        sb.append("| Grade | Raids |\n|---|---|\n");
        for (int g = 1; g <= 5; g++) sb.append("| ").append(g).append(" | ").append(grades[g]).append(" |\n");
        sb.append("\n### Per mod\n\n| Mod | Structures | Raid | Site | Scenery | G1 | G2 | G3 | G4 | G5 | Unclear |\n|---|---|---|---|---|---|---|---|---|---|---|\n");
        for (Map.Entry<String, int[]> e : perMod.entrySet()) { int[] m = e.getValue(); sb.append("| ").append(e.getKey()).append(" | ").append(m[0] + m[1] + m[2]).append(" | ").append(m[0]).append(" | ").append(m[1]).append(" | ").append(m[2]).append(" | ").append(m[3]).append(" | ").append(m[4]).append(" | ").append(m[5]).append(" | ").append(m[6]).append(" | ").append(m[7]).append(" | ").append(m[8]).append(" |\n"); }
        sb.append("\n### Raids by grade\n");
        for (int g = 5; g >= 1; g--) {
            sb.append("\n#### Grade ").append(g).append(" (").append(grades[g]).append(")\n\n| Structure | Mod | Where | Size (est.) | Pieces | Spawners | Loot | Boss | Score |\n|---|---|---|---|---|---|---|---|---|\n");
            List<Row> l = new ArrayList<>();
            for (Row r : rows) if (r.grade.equals(String.valueOf(g))) l.add(r);
            l.sort(Comparator.comparing((Row r) -> r.mod.toLowerCase(Locale.ROOT)).thenComparing(r -> -r.score));
            for (Row r : l) sb.append("| `").append(r.id).append("`").append(r.unclear.isEmpty() ? "" : " (?)").append(" | ").append(r.mod).append(" | ").append(r.dimension).append(" | ").append(r.footprint.isEmpty() ? "" : r.footprint + (r.height.isEmpty() ? "" : ", h " + r.height)).append(" | ").append(r.distinct).append(" | ").append(r.vanilla ? r.vSpawners : fmt(r.spawners)).append(" | ").append(r.vanilla ? r.vLoot : fmt(r.loot)).append(" | ").append(clip(r.bossCol.replace("|", "/"), 70)).append(" | ").append(r.vanilla ? "" : fmt1(r.score)).append(" |\n");
        }
        sb.append("\n### For the owner to decide\n\n| Structure | Mod | Best guess | Why unclear | Question |\n|---|---|---|---|---|\n");
        for (Row r : rows) if (!r.unclear.isEmpty()) sb.append("| `").append(r.id).append("` | ").append(r.mod).append(" | ").append(r.cls).append(r.grade.isEmpty() ? "" : " " + r.grade).append(" | ").append(r.reason).append(" | ").append(question(r)).append(" |\n");
        sb.append("\n### Skipped\n\n"); for (String s : skipped) sb.append("- ").append(s).append('\n');
        sb.append("\n### Problems\n\n"); for (String s : problems) sb.append("- ").append(s).append('\n');
        return sb.toString();
    }

    static String question(Row r) {
        String w = r.reason;
        if (w.contains("no piece data")) return "Built by code, nothing to measure. Raid, site or scenery?";
        if (w.contains("hinted")) return "Is there a real boss fight here? If yes it is a raid of grade 4 or 5.";
        if (w.contains("small structure")) return "A boss in a small place. Boss seat (5), small raid, or summoned boss only?";
        if (w.contains("village signs")) return "Beds, a bell or villagers next to real danger. Raid or scenery?";
        if (w.contains("line")) return "Small but dangerous. Raid (grade " + (r.grade.isEmpty() ? "1 or 2" : r.grade) + ") or just a site?";
        if (w.contains("hostile")) return "A hostile village. Raid, site or scenery?";
        if (w.contains("in the open")) return "A boss standing in the open. World boss site, or a grade 5 raid?";
        if (w.contains("knowledge")) return "Graded from what the mod is known to build, not from data. Confirm.";
        if (w.contains("missing")) return "Piece files were not found. Class by hand.";
        return "Confirm the class" + (r.grade.isEmpty() ? "." : " and the grade.");
    }

    // ------------------------------------------------------------------ small helpers

    static Object get(Object o, String k) { return o instanceof Map<?, ?> m ? m.get(k) : null; }
    static List<Object> list(Object o) { if (o instanceof List<?> l) { @SuppressWarnings("unchecked") List<Object> r = (List<Object>) l; return r; } return List.of(); }
    static String str(Object o) { return o instanceof String s ? s : null; }
    static String strOr(Object o, String d) { return o instanceof String s ? s : d; }
    static int num(Object o) { return o instanceof Number n ? n.intValue() : 0; }
    static double numOr(Object o, double d) { return o instanceof Number n ? n.doubleValue() : d; }

    // ------------------------------------------------------------------ JSON (objects -> LinkedHashMap, arrays -> ArrayList, numbers -> Double)

    static class Json {
        final String s; int i = 0;
        Json(String s) { this.s = s.startsWith("\uFEFF") ? s.substring(1) : s; }
        Object parse() { Object v = value(); return v; }
        void ws() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c <= ' ') i++;
                else if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '/') { while (i < s.length() && s.charAt(i) != '\n') i++; }
                else if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '*') { i = s.indexOf("*/", i + 2); i = i < 0 ? s.length() : i + 2; }
                else break;
            }
        }
        Object value() {
            ws();
            if (i >= s.length()) throw new RuntimeException("unexpected end");
            char c = s.charAt(i);
            if (c == '{') {
                i++; Map<String, Object> m = new LinkedHashMap<>();
                ws();
                if (s.charAt(i) == '}') { i++; return m; }
                while (true) {
                    ws(); String k = string(); ws();
                    if (s.charAt(i) != ':') throw new RuntimeException("expected : at " + i);
                    i++; m.put(k, value()); ws();
                    char d = s.charAt(i++);
                    if (d == '}') return m;
                    if (d != ',') throw new RuntimeException("expected , at " + i);
                    ws(); if (s.charAt(i) == '}') { i++; return m; }
                }
            }
            if (c == '[') {
                i++; List<Object> l = new ArrayList<>();
                ws();
                if (s.charAt(i) == ']') { i++; return l; }
                while (true) {
                    l.add(value()); ws();
                    char d = s.charAt(i++);
                    if (d == ']') return l;
                    if (d != ',') throw new RuntimeException("expected , at " + i);
                    ws(); if (s.charAt(i) == ']') { i++; return l; }
                }
            }
            if (c == '"') return string();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            int st = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            if (st == i) throw new RuntimeException("unexpected '" + c + "' at " + i);
            return Double.parseDouble(s.substring(st, i));
        }
        String string() {
            if (s.charAt(i) != '"') throw new RuntimeException("expected string at " + i);
            i++; StringBuilder sb = new StringBuilder();
            while (true) {
                char c = s.charAt(i++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    char e = s.charAt(i++);
                    switch (e) { case 'n' -> sb.append('\n'); case 't' -> sb.append('\t'); case 'r' -> sb.append('\r'); case 'b' -> sb.append('\b'); case 'f' -> sb.append('\f');
                        case 'u' -> { sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; } default -> sb.append(e); }
                } else sb.append(c);
            }
        }
        static String write(Object o) {
            if (o instanceof Map<?, ?> m) { StringBuilder sb = new StringBuilder("{"); for (Map.Entry<?, ?> e : m.entrySet()) { if (sb.length() > 1) sb.append(','); sb.append(e.getKey()).append(':').append(write(e.getValue())); } return sb.append('}').toString(); }
            if (o instanceof List<?> l) { StringBuilder sb = new StringBuilder("["); for (Object e : l) { if (sb.length() > 1) sb.append(','); sb.append(write(e)); } return sb.append(']').toString(); }
            if (o instanceof Double d && d == Math.rint(d)) return String.valueOf(d.longValue());
            return String.valueOf(o);
        }
    }

    // ------------------------------------------------------------------ NBT (tags 0-12), gzip or plain

    static class Nbt {
        final DataInputStream in;
        int[] stateCounts = new int[0];
        Nbt(byte[] raw) throws IOException {
            InputStream is = new ByteArrayInputStream(raw);
            if (raw.length > 2 && (raw[0] & 0xff) == 0x1f && (raw[1] & 0xff) == 0x8b) is = new GZIPInputStream(is, 1 << 16);
            in = new DataInputStream(new BufferedInputStream(is, 1 << 16));
        }
        Map<String, Object> readRoot() throws IOException {
            int t = in.readByte();
            if (t != 10) throw new IOException("root is not a compound");
            in.readUTF();
            return compound(0);
        }
        Map<String, Object> compound(int depth) throws IOException {
            Map<String, Object> m = new HashMap<>();
            while (true) {
                int t = in.readByte();
                if (t == 0) return m;
                String name = in.readUTF();
                m.put(name, payload(t, depth + 1, depth == 0 ? name : null));
            }
        }
        Object payload(int t, int depth, String rootName) throws IOException {
            switch (t) {
                case 1: return in.readByte();
                case 2: return in.readShort();
                case 3: return in.readInt();
                case 4: return in.readLong();
                case 5: return in.readFloat();
                case 6: return in.readDouble();
                case 7: { int n = in.readInt(); in.skipNBytes(n); return "[bytes]"; }
                case 8: return in.readUTF();
                case 9: {
                    int et = in.readByte(); int n = in.readInt();
                    boolean blocks = "blocks".equals(rootName) && et == 10;
                    List<Object> l = new ArrayList<>(blocks ? 16 : Math.max(0, Math.min(n, 1 << 16)));
                    for (int k = 0; k < n; k++) {
                        Object v = payload(et, depth + 1, null);
                        if (blocks) {
                            @SuppressWarnings("unchecked") Map<String, Object> b = (Map<String, Object>) v;
                            int st = num(b.get("state"));
                            if (st >= stateCounts.length) stateCounts = Arrays.copyOf(stateCounts, Math.max(st + 1, stateCounts.length * 2));
                            if (st >= 0) stateCounts[st]++;
                            if (b.containsKey("nbt")) l.add(b);
                        } else l.add(v);
                    }
                    return l;
                }
                case 10: return compound(depth);
                case 11: { int n = in.readInt(); in.skipNBytes(4L * n); return "[ints]"; }
                case 12: { int n = in.readInt(); in.skipNBytes(8L * n); return "[longs]"; }
                default: throw new IOException("unknown tag " + t);
            }
        }
    }

    // ------------------------------------------------------------------ hand tables (aliases, bosses, overrides, vanilla)

    static class HandTables {
        static void fill() {
            // ---- bosses (the mods' own "bosses" entity tags are added on top of this while the jars are read)
            for (String b : new String[]{"minecraft:wither", "minecraft:ender_dragon", "minecraft:warden",
                "legendary_monsters:ancient_guardian", "legendary_monsters:annihilation_pursuer", "legendary_monsters:dune_sentinel", "legendary_monsters:endersent",
                "legendary_monsters:frostbitten_golem", "legendary_monsters:lava_eater", "legendary_monsters:overgrown_colossus", "legendary_monsters:shulker_mimic",
                "legendary_monsters:skeletosaurus", "legendary_monsters:warped_fungussus", "legendary_monsters:withered_abomination"}) BOSSES.add(b);
            for (String b : new String[]{"cataclysm:amethyst_crab", "cataclysm:aptrgangr", "cataclysm:kobolediator", "cataclysm:wadjet", "cataclysm:the_prowler", "cataclysm:clawdian",
                "cataclysm:coralssus", "cataclysm:ender_golem", "cataclysm:ignited_revenant", "cataclysm:netherite_ministrosity", "cataclysm:cindaria", "cataclysm:hippocamtus",
                "threateningly_mobs:castylosaurus", "threateningly_mobs:ferox_iceworm", "threateningly_mobs:giant_seacucumber", "threateningly_mobs:ice_brood_mother",
                "threateningly_mobs:solscarab_maximus", "threateningly_mobs:scorch_golem", "threateningly_mobs:armor_desert", "threateningly_mobs:re_rock_snail",
                "friendsandfoes:illusioner", "friendsandfoes:iceologer", "born_in_chaos_v1:supreme_bonescaller_not_despawn", "born_in_chaos_v1:door_knight_not_despawn",
                "quark:forgotten", "legendary_monsters:hovering_hurricane", "legendary_monsters:beheaded_knight", "legendary_monsters:fractured_apostle",
                "minecraft:elder_guardian"}) MINI.add(b);

            // ---- code-built structures -> the NBT files they are assembled from
            for (String w : new String[]{"birch", "desert", "jungle", "mangrove", "oak", "savanna", "snowy", "taiga"}) alias("repurposed_structures:mansion_" + w, "mansions/" + w + "/");
            for (String w : new String[]{"desert", "icy", "jungle", "nether"}) alias("repurposed_structures:monument_" + w, "monuments/" + w + "/");
            alias("mowziesmobs:umvuthana_grove", "umvuthana/");
            alias("mowziesmobs:wrought_chamber", "wroughtnaut_chamber");
            alias("alexscaves:gingerbread_town", "gingerbread_house", "gingerbread_town_center");

            // ---- the owner's decision: Deadly Deadly Dungeon's spawner pieces are not structures
            // NOT_STRUCTURES.add("...");

            // ---- hand decisions: class, grade, unclear (yes / no / empty = keep), reason
            String k = "known boss arena of the mod; the boss is spawned by code or an altar";
            for (String c : new String[]{"burning_arena", "soul_black_smith", "ruined_citadel", "ancient_factory", "sunken_city", "cursed_pyramid", "frosted_prison", "acropolis"}) over("cataclysm:" + c, "raid", "5", "no", k);
            over("bosses_of_mass_destruction:void_blossom", "raid", "5", "yes", "boss in a small structure; cave built by code, graded from knowledge");
            over("bosses_of_mass_destruction:lich_tower", "raid", "5", "yes", "boss in a small structure; summoned at an altar");
            over("bosses_of_mass_destruction:gauntlet_arena", "raid", "5", "yes", "boss in a small structure; wakes from a block");
            over("bosses_of_mass_destruction:obsidilith_arena", "raid", "5", "yes", "boss in a small structure; summoned at an altar");
            over("dungeoncrawl:dungeon", "raid", "4", "yes", "built by code: many floors, spawners and loot, no boss; graded from knowledge");
            over("betterdungeons:spider_dungeon", "raid", "3", "yes", "built by code: a spider nest with spawners; graded from knowledge");
            over("stellarity:old_stronghold", "raid", "3", "yes", "the vanilla stronghold builder reused; graded from knowledge");
            for (String c : new String[]{"abyssal_vault", "drowned_reliquary", "infernal_forge", "storm_spire"}) over("sgexpansion:" + c, "raid", "5", "yes", "no piece data (built by code); the mod tags one boss per place");
            for (String c : new String[]{"acid_pit", "cake_cave", "dino_bowl", "donut_arch", "ferrocave", "forlorn_bridge", "forlorn_canyon", "ocean_trench", "volcano"}) over("alexscaves:" + c, "scenery", "", "no", "terrain shaper of a cave biome, not a building");
            String m = "minecraft:";
            over(m + "ancient_city", "raid", "4", "yes", "the Warden is summoned by noise, not a set boss fight");
            over(m + "bastion_remnant", "raid", "4", "no", "large and layered");
            over(m + "mansion", "raid", "4", "no", "large and layered");
            over(m + "monument", "raid", "4", "no", "three elder guardians");
            over(m + "trial_chambers", "raid", "3", "no", "a proper dungeon");
            over(m + "stronghold", "raid", "3", "no", "a proper dungeon; progression needs it findable");
            over(m + "fortress", "raid", "3", "no", "a proper dungeon");
            over(m + "end_city", "raid", "3", "no", "a proper dungeon");
            over(m + "mineshaft", "raid", "2", "no", "spawners and loot, sprawling");
            over(m + "mineshaft_mesa", "raid", "2", "no", "spawners and loot, sprawling");
            over(m + "monster_room (feature)", "raid", "1", "no", "the vanilla dungeon; a feature, so the structure hook cannot band it");
            for (String c : new String[]{"buried_treasure", "desert_pyramid", "igloo", "jungle_pyramid", "ocean_ruin_cold", "ocean_ruin_warm", "pillager_outpost", "ruined_portal", "ruined_portal_desert", "ruined_portal_jungle", "ruined_portal_mountain", "ruined_portal_nether", "ruined_portal_ocean", "ruined_portal_swamp", "shipwreck", "shipwreck_beached", "swamp_hut", "trail_ruins"}) over(m + c, "site", "", "no", "loot or light danger, not a dungeon");
            for (String c : new String[]{"nether_fossil", "village_desert", "village_plains", "village_savanna", "village_snowy", "village_taiga"}) over(m + c, "scenery", "", "no", "");
        }

        static Row v(String id, String dim, String type, String footprint, String height, int pieces, String spawners, String mobs, String loot, String boss, String village, String spacing, String separation) {
            Row r = new Row();
            r.id = id; r.mod = "Minecraft (vanilla, not parsed)"; r.vanilla = true; r.dimension = dim; r.type = type; r.footprint = footprint; r.height = height; r.distinct = pieces;
            r.vSpawners = spawners; r.vMobs = mobs; r.vLoot = loot; r.bossCol = boss; r.villageCol = village; r.spacing = spacing; r.separation = separation;
            r.cls = "scenery";
            String[] o = OVERRIDES.get(id);
            if (o != null) { r.cls = o[0]; r.grade = r.cls.equals("raid") ? o[1] : ""; r.unclear = o[2].equals("yes") ? "yes" : ""; r.reason = o[3]; }
            r.reason = r.reason.isEmpty() ? "vanilla, not parsed" : "vanilla, not parsed; " + r.reason;
            return r;
        }

        /** Vanilla 1.21.1 structures. Sizes and counts are from knowledge of the game, not from data. */
        static List<Row> vanilla() {
            List<Row> l = new ArrayList<>();
            l.add(v("minecraft:ancient_city", "overworld", "jigsaw", "~220x220", "~50", 0, "0", "", "~30", "minecraft:warden (summoned by shriekers)", "", "24", "8"));
            l.add(v("minecraft:bastion_remnant", "nether", "jigsaw", "~90x90", "~70", 0, "0-1", "minecraft:magma_cube", "~15", "minecraft:piglin_brute (mini)", "", "27", "4"));
            l.add(v("minecraft:buried_treasure", "overworld", "single template", "1x1", "1", 1, "0", "", "1", "", "", "1", "0"));
            l.add(v("minecraft:desert_pyramid", "overworld", "code-built", "21x21", "~25", 1, "0", "", "4", "", "", "32", "8"));
            l.add(v("minecraft:end_city", "end", "code-built", "~60x60", "~100", 0, "0", "", "~6", "", "", "20", "11"));
            l.add(v("minecraft:fortress", "nether", "code-built", "~150x150", "~30", 0, "1-2", "minecraft:blaze", "~3", "", "", "27", "4"));
            l.add(v("minecraft:igloo", "overworld", "code-built", "7x8", "~25", 3, "0", "", "1", "", "", "32", "8"));
            l.add(v("minecraft:jungle_pyramid", "overworld", "code-built", "12x15", "10", 1, "0", "", "2", "", "", "32", "8"));
            l.add(v("minecraft:mansion", "overworld", "code-built", "~70x70", "~30", 0, "0-1", "minecraft:spider", "~10", "minecraft:evoker (mini)", "beds", "80", "20"));
            l.add(v("minecraft:mineshaft", "overworld", "code-built", "~200x200", "~30", 0, "several", "minecraft:cave_spider", "several", "", "", "1", "0"));
            l.add(v("minecraft:mineshaft_mesa", "overworld", "code-built", "~200x200", "~30", 0, "several", "minecraft:cave_spider", "several", "", "", "1", "0"));
            l.add(v("minecraft:monument", "overworld", "code-built", "58x58", "23", 0, "0", "", "0", "minecraft:elder_guardian x3", "", "32", "5"));
            l.add(v("minecraft:nether_fossil", "nether", "single template", "~8x8", "~6", 1, "0", "", "0", "", "", "2", "1"));
            l.add(v("minecraft:ocean_ruin_cold", "overworld", "jigsaw", "~16x16", "~8", 0, "0", "", "1", "", "", "20", "8"));
            l.add(v("minecraft:ocean_ruin_warm", "overworld", "jigsaw", "~16x16", "~8", 0, "0", "", "1", "", "", "20", "8"));
            l.add(v("minecraft:pillager_outpost", "overworld", "jigsaw", "~40x40", "~24", 0, "0", "", "1", "", "", "32", "8"));
            for (String w : new String[]{"", "_desert", "_jungle", "_mountain", "_nether", "_ocean", "_swamp"})
                l.add(v("minecraft:ruined_portal" + w, w.equals("_nether") ? "nether" : "overworld", "single template", "~10x10", "~10", 1, "0", "", "1", "", "", "40", "15"));
            l.add(v("minecraft:shipwreck", "overworld", "single template", "~9x28", "~12", 1, "0", "", "1-3", "", "", "24", "4"));
            l.add(v("minecraft:shipwreck_beached", "overworld", "single template", "~9x28", "~12", 1, "0", "", "1-3", "", "", "24", "4"));
            l.add(v("minecraft:stronghold", "overworld", "code-built", "~110x110", "~40", 0, "1", "minecraft:silverfish", "~6", "", "", "rings d32", "count 128"));
            l.add(v("minecraft:swamp_hut", "overworld", "code-built", "7x9", "7", 1, "0", "", "0", "", "", "32", "8"));
            l.add(v("minecraft:trail_ruins", "overworld", "jigsaw", "~50x50", "~15", 0, "0", "", "many (archaeology)", "", "", "34", "8"));
            l.add(v("minecraft:trial_chambers", "overworld", "jigsaw", "~130x130", "~40", 0, "~15 (trial)", "minecraft:zombie, minecraft:skeleton, minecraft:breeze, minecraft:spider, +more", "~20 (vaults, pots)", "", "", "34", "12"));
            for (String w : new String[]{"desert", "plains", "savanna", "snowy", "taiga"})
                l.add(v("minecraft:village_" + w, "overworld", "jigsaw", "~150x150", "~20", 0, "0", "", "~5", "", "villagers, bell, beds, workstations", "34", "8"));
            l.add(v("minecraft:monster_room (feature)", "overworld", "feature, not a structure", "7x7", "6", 1, "1", "minecraft:zombie, minecraft:skeleton, minecraft:spider", "1-2", "", "", "", ""));
            return l;
        }
    }
}
