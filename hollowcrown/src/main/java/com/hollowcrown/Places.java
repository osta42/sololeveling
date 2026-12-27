package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * The places that live in files of their own (docs/overhaul/wasteland/HOW-TO-ADD.md): each is a class
 * {@code com.hollowcrown.WasteSite<Name>}, found by its name here, so no file is shared between two of them. A place
 * without a class is simply not in the game. They may stand anywhere on the map, not only in the ash. Those of the ash
 * are part of {@link Waste#SITES} like the old ones; what a place makes of its ground is joined to the land here.
 */
final class Places {
   /** The regions: what a place's surroundings allow, and where what belongs to it is saved. Names and keys are for ever. */
   enum Area {
      /** The ring from 1,500 to 3,000 blocks. Old and new places; each may shape its ground. */
      ASH("ash", "WasteSite", true, 7200, 60, WasteHostiles.CLEARED, "hc_ash_known", "hollow_crown_lords"),
      /** The valley and the wood round it, up to 1,500. The land stays as it is: places stand on footings. */
      VALLEY("valley", "ValeSite", false, 4800, 24, "hc_vale_places", "hc_vale_known", "hollow_crown_vale_lords");

      final String called, prefix;
      final boolean shapes;
      /** Ticks between two of the System's hints here (Pointing), and from how many blocks beyond its reach a place counts as seen. */
      final int every, sight;
      /** Where a hunter's fallen companies and all else about them is saved, and the world's own list of fallen Lords. */
      final String cleared, known, lords;

      Area(String called, String prefix, boolean shapes, int every, int sight, String cleared, String known, String lords) {
         this.called = called;
         this.prefix = prefix;
         this.shapes = shapes;
         this.every = every;
         this.sight = sight;
         this.cleared = cleared;
         this.known = known;
         this.lords = lords;
      }

      /** Each region counts its companies from 0 to 63; inside the game they follow on each other. */
      int id(int own) {
         return this.ordinal() * 64 + own;
      }

      static Area of(String called) {
         for (Area a : values()) {
            if (a.called.equals(called)) {
               return a;
            }
         }
         throw new IllegalArgumentException("no region is called " + called);
      }
   }

   /** A planned place: its region, its name, its middle, how far it may build, the first of its companies' ids and how many it has. */
   record Row(Area area, String name, int x, int z, int reach, int firstId, int ids) {
   }

   private static Row row(String name, int x, int z, int reach, int firstId, int ids) {
      return new Row(Area.ASH, name, x, z, reach, firstId, ids);
   }

   /** A place in the valley; its company ids are the valley's own, from 0 to 63. */
   private static Row vale(String name, int x, int z, int reach, int firstId, int ids) {
      return new Row(Area.VALLEY, name, x, z, reach, firstId, ids);
   }

   /**
    * Everything planned. One line for each place, so that two sessions can each add theirs. Company ids run from 32 to 63 and
    * are for ever (WasteHostiles); 55 to 63 are free. The valley's rows are written with vale(...), its ids start at 0.
    */
   static final Row[] PLAN = {
         // the seven Lords' grounds (WASTELAND.md, section 6)
         row("vigil-field", -1380, 2020, 72, 0, 0),
         row("rays-shoal", -2380, -560, 48, 0, 0),
         row("cairn-saddle", 600, -2480, 44, 0, 0),
         row("dry-quay", 1520, 1720, 52, 0, 0),
         row("unlit-pyre", -1706, 2006, 50, 0, 0),
         row("pale-kneel", 1200, -2150, 46, 0, 0),
         row("open-graves", 1700, 960, 46, 0, 0),
         // the other places
         row("waiting-town", -1500, 1250, 64, 32, 4),
         row("dry-aqueduct", -620, -2350, 78, 36, 2),
         row("headstone-quarry", 2380, -640, 52, 38, 3),
         row("caravanserai", -2080, 300, 36, 41, 1),
         row("cistern-deep", -760, 2010, 46, 42, 4),
         row("unfinished-king", -1250, -2250, 50, 46, 1),
         row("windmill-row", -650, 2520, 44, 47, 2),
         row("breakers-fort", 1900, -1520, 40, 49, 1),
         row("steam-terraces", -1960, -900, 34, 0, 0),
         row("bone-chapel", 280, -2180, 30, 50, 1),
         row("beacon-north-west", -1850, -1700, 16, 51, 1),
         row("beacon-north-east", 1600, -2050, 16, 52, 1),
         row("beacon-south-east", 1233, 2152, 16, 53, 1),
         row("beacon-south-west", -2229, 1471, 16, 54, 1),
         // the sixteen of the valley (VALLEY-JOURNEY.md, section 5): the town that was carried off. Ids 33 to 59 are free
         vale("westgate", -674, 130, 42, 0, 4),
         vale("stone-yard", -476, 28, 20, 4, 1),
         vale("schoolhouse", -722, -110, 24, 5, 1),
         vale("sledge-yard", -98, -770, 40, 6, 2),
         vale("lantern-tower", -56, -590, 16, 8, 2),
         vale("kings-barrow", 52, -500, 26, 10, 1),
         vale("physic-garden", 502, -62, 42, 11, 3),
         vale("fever-house", 616, -188, 24, 14, 3),
         vale("root-cellar", 472, 238, 18, 17, 2),
         vale("choir-steps", -128, 742, 40, 19, 3),
         vale("weavers-hall", 16, 790, 28, 22, 2),
         vale("wreath-house", -80, 526, 20, 24, 1),
         vale("hunting-lodge", -404, -530, 28, 25, 2),
         vale("stopped-dial", 268, -710, 30, 27, 1),
         vale("green-maze", 298, 550, 38, 28, 3),
         vale("night-bridge", -602, 268, 30, 31, 2),
   };

   /** For tests only: a ground with the stand-in Lord. Never in a real game. */
   static final Row SAMPLE = row("sample-ground", 2150, 700, 40, 0, 0);
   /** For tests only as well: a place in the valley's wood. */
   static final Row YARD = vale("sample-yard", 420, -420, 16, 60, 1);
   static final boolean WITH_SAMPLE = Boolean.getBoolean("hollowcrown.sampleplace");

   /** The places that have a class, in the order of the plan. */
   static final List<WasteSite> ALL = new ArrayList<>();
   /** Those of the valley, for which the ash's own rules do not run. */
   static final List<WasteSite> INNER = new ArrayList<>();
   private static final List<Waste.Site> VALE = new ArrayList<>();

   static {
      for (Row row : PLAN) {
         find(row);
      }
      if (WITH_SAMPLE) {
         find(SAMPLE);
         find(YARD);
      }
   }

   private Places() {
   }

   static Row row(String name) {
      for (Row row : PLAN) {
         if (row.name.equals(name)) {
            return row;
         }
      }
      if (SAMPLE.name.equals(name)) {
         return SAMPLE;
      }
      if (YARD.name.equals(name)) {
         return YARD;
      }
      throw new IllegalArgumentException("no place is planned under the name " + name);
   }

   /** beacon-north-west is built by WasteSiteBeaconNorthWest, the valley's stone-yard by ValeSiteStoneYard. */
   static String className(Row row) {
      StringBuilder s = new StringBuilder("com.hollowcrown.").append(row.area.prefix);
      for (String part : row.name.split("-")) {
         s.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
      }
      return s.toString();
   }

   private static void find(Row row) {
      try {
         WasteSite site = (WasteSite) Class.forName(className(row)).getDeclaredConstructor().newInstance();
         ALL.add(site);
         if (row.area == Area.VALLEY) {
            INNER.add(site);
            VALE.add(site.site());
         }
      } catch (ClassNotFoundException none) {
         // not built yet: not in the game
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("the place " + row.name + " cannot be made", e);
      }
   }

   /** All built places of a region, old ones too. */
   static List<Waste.Site> sites(Area area) {
      return area == Area.ASH ? Waste.SITES : VALE;
   }

   /** A built place of any region, or null. */
   static Waste.Site site(String name) {
      for (Area area : Area.values()) {
         for (Waste.Site s : sites(area)) {
            if (s.name().equals(name)) {
               return s;
            }
         }
      }
      return null;
   }

   /** The place of this name, or null: an old one, or one that is not built. */
   static WasteSite of(String name) {
      for (WasteSite s : ALL) {
         if (s.name.equals(name)) {
            return s;
         }
      }
      return null;
   }

   /** Trees and stones of the forest and the valley keep off the places there. */
   static boolean nearInner(int x, int z, int more) {
      for (WasteSite s : INNER) {
         if (Math.hypot(x - s.x, z - s.z) <= s.reach + s.clearing() + more) {
            return true;
         }
      }
      return false;
   }

   /** The land's height here once the places have shaped their grounds. */
   static double shape(int x, int z, double land) {
      double y = land;
      for (int i = 0; i < ALL.size(); i++) {
         WasteSite s = ALL.get(i);
         if (!s.area.shapes) {
            continue; // camps, the castle and the locked columns keep their heights
         }
         double dx = x - s.x, dz = z - s.z, far = s.reach + s.blend() + 8;
         if (Math.abs(dx) >= far || Math.abs(dz) >= far) {
            continue;
         }
         double k = share(s, x, z);
         if (k > 0) {
            y += (s.ground(dx, dz, y) - y) * k;
         }
      }
      return y;
   }

   /** 1 all over a place's own circle, then down to 0 over {@link WasteSite#blend} blocks along a wandering line: no step and no ring. */
   static double share(WasteSite s, int x, int z) {
      double d = Math.hypot(x - s.x, z - s.z);
      if (d <= s.reach) {
         return 1;
      }
      double wander = 7 * Terrain.noise(x / 23.0, z / 23.0, 1106) * Terrain.smooth(0, 12, d - s.reach);
      return 1 - Terrain.smooth(0, s.blend(), d - s.reach + wander);
   }
}
