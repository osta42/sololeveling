import com.sololeveling.GateS7Ground;
import java.io.File;
import java.util.*;

/**
 * Concept art for gate s7, The Burning Minute, and its Lord (docs/gates/s7-burning-minute.md). It draws the gate's own city (GateS7Ground) and the
 * gate's own shapes: tools/gate-concept-s7.sh turns GateS7Shapes into ShapesS7 for the ray tracer, builds and runs this.
 */
public class GateConceptS7 extends GateConcept {
   double px, py, pz, pt, pk = 1;

   void bone(String name, String parent, double[] pivot) { }
   @Override void blocksAt(double x, double y, double z, double t) { super.at(px, py, pz, pt, 16 * pk); }
   @Override void at(double x, double y, double z, double t, double k) { super.at(px, py, pz, pt, k); }
   void put(String shape, double x, double y, double z, double turn) { px = x; py = y; pz = z; pt = turn; ShapesS7.make(shape, this); px = py = pz = pt = 0; }

   static final Map<Character, Mat> M = new HashMap<>();
   static void m(char c, int style, double glow, int... hex) { M.put(c, mat(style, glow, .12, hex)); }
   static {
      m('c', BRICK, 0, 0x55575f, 0x4c4e56, 0x5e6069); m('h', BRICK, 0, 0x55575f, 0x4c4e56, 0x5e6069); m('C', TILE, 0, 0x767a82, 0x6c7078); m('f', BRICK, 0, 0x4a4c52, 0x42444a); m('P', TILE, 0, 0x63666f, 0x5a5d66, 0x6b6e78); m('Q', TILE, 0, 0x9a9ca2, 0x909298);
      m('p', ROCK, 0, 0xe0d8c8, 0xd6cebe, 0xe8e0d0); m('q', ROCK, 0, 0xd8b878, 0xcead6e, 0xe0c084); m('r', ROCK, 0, 0xc89484, 0xbe8a7a, 0xd09c8c); m('t', PLANK, 0, 0x3a2818, 0x322214); m('b', PLANK, 0, 0x3a2818, 0x322214); m('B', PLANK, 0, 0x3a2818, 0x322214);
      m('w', TILE, 0, 0x2a3440, 0x242d38); m('z', TILE, 0, 0x101014); m('W', GLOW, .95, 0xff9a38); m('S', GLOW, .9, 0xffb04a); m('R', TILE, 0, 0x343c4c, 0x2d3442, 0x3c4556); m('e', TILE, 0, 0x343c4c, 0x2d3442); m('k', ROCK, 0, 0x231f22, 0x1b181a, 0x2b272a); m('K', PLANK, 0, 0x2a2224, 0x221b1d); m('m', GLOW, .6, 0xd8501c);
      m('T', BRICK, 0, 0xa09a8e, 0x969084); m('a', BRICK, 0, 0xd8d2c6, 0xcec8bc, 0xe0dace); m('o', GLOW, .8, 0xff8a26); m('y', GLOW, 1, 0xffc654); m('v', CRYSTAL, .2, 0x6cb4dc, 0x5aa2cc); m('x', PLANK, 0, 0x6e4e34, 0x62452e); m('n', PLANK, 0, 0x8a6a48, 0x7e603f); m('i', PLANK, 0, 0x5a4028);
      m('1', CLOTH, 0, 0xa83244); m('2', CLOTH, 0, 0x2f6a9c); m('3', CLOTH, 0, 0xd8a83c); m('4', CLOTH, 0, 0xe0d8c8);
   }

   void city() {
      super.blocksAt(0, 0, 0, 0);
      Map<Long, Character> all = new HashMap<>();
      GateS7Ground.city(0, (x, y, z, c) -> all.put(key(x, y, z), c));
      GateS7Ground.city(0, (x, y, z, c) -> {
         if (all.get(key(x, y, z)) == null) return;
         if (all.containsKey(key(x + 1, y, z)) && all.containsKey(key(x - 1, y, z)) && all.containsKey(key(x, y + 1, z)) && all.containsKey(key(x, y, z + 1)) && all.containsKey(key(x, y, z - 1))) return;
         char q = all.get(key(x, y, z)); double top = q == 'h' ? .5 : 1, low = q == 'e' ? .5 : 0;
         box(x - .5, y + low, z - .5, x + .5, y + top, z + .5, M.get(q));
      });
      System.out.println("blocks " + all.size());
   }

   public static void main(String[] args) throws Exception {
      File dir = new File(args[0]); dir.mkdirs(); double scale = Double.parseDouble(args[1]); int spp = Integer.parseInt(args[2]);
      for (String name : new String[] {"s7-burning-minute", "s7-street", "s7-cinderane", "s7-kin"}) {
         if (args.length > 3 && !Arrays.asList(args).subList(3, args.length).contains(name)) continue;
         GateConceptS7 c = new GateConceptS7(); boolean lord = name.endsWith("cinderane"), kin = name.endsWith("kin"), street = name.endsWith("street");
         c.city(); c.put("hall", 0, 0, 0, 0);
         if (!lord) { c.pk = 1.35; c.put("bird", 0, 80, GateS7Ground.TZ, 0); c.pk = 1; }
         c.put("spire", 3, 71, GateS7Ground.TZ + 2, 0);
         if (lord) {
            for (double[] f : GateS7Ground.STILLS[0]) c.put("blaze", f[0], 6, f[1], f[0] * 9);
            for (double[] f : GateS7Ground.STILLS[1]) c.put("sparks", f[0], 6, f[1], 0);
            c.put("cinderane", 0, 6, -38, 10); c.hunterAt(-4, 6, -23, 170); c.hunterAt(5, 6, -21, 200);
            c.eye = v(-7.5, 8, -16); c.look = v(.5, 13.4, -40); c.fov = 66; c.light(0, 14, -30, 0xffb060, 110, 3); c.light(0, 26, -52, 0xff8a40, 420, 6);
         } else if (kin) {
            c.put("firedog", -5.4, 0, 82, 20); c.put("firedog", -3.6, 0, 84.4, 50); c.put("flueswift", -2, 2.6, 80, 30); c.put("pailman", -1.2, 0, 81.6, 10); c.put("firehook", 1.6, 0, 79.6, -6); c.put("inglenook", 5.4, 0, 78, -14); c.put("weathercock", 9, 0, 81, -34);
            c.eye = v(1.4, 2.2, 90.5); c.look = v(1.4, 1.9, 80); c.fov = 72; c.light(0, 6, 90, 0xffd0a0, 110, 2);
         } else if (street) {
            c.hunterAt(-1.4, .5, 55, 178); c.eye = v(1.2, 2.8, 61); c.look = v(-1, 8, 30); c.fov = 74; c.light(0, 9, 48, 0xff9a50, 110, 3); c.light(0, 6, 30, 0xff8030, 120, 3);
         } else {
            c.hunterAt(-1.6, 0, 91, 180); c.hunterAt(1.2, 0, 90, 190); c.eye = v(1.5, 2.6, 98.5); c.look = v(-.5, 25, 40); c.fov = 74;
         }
         c.light(0, 100, -60, 0xff9448, 9000, 14); c.light(18, 9, 68, 0xff9040, 240, 4); c.light(-16, 11, 66, 0xff8a3a, 200, 4); c.sun(60, 90, 60, 0x8a7ab0, .5);
         c.ambient = v(.24, .17, .18); c.fog = v(.36, .15, .09); c.fogDepth = 520; c.exposure = 1.05;
         c.heaven = d -> grade(Math.max(0, d[1]), 0xd0642c, 0x5a2a26, 0x1c1318, .42);
         c.render(new File(dir, name + ".png"), (int) (1600 * scale), (int) (1000 * scale), spp);
      }
   }
}
