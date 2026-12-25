import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Draws the mod's item textures from pixel maps. Run from the repo root:
 * java tools/GenArt.java [preview folder]
 * It writes src/main/resources/assets/solo_leveling/textures/item/*.png, and 16x enlargements into the preview folder.
 */
public class GenArt {
   static final Map<String, String[]> ART = new LinkedHashMap<>();
   static final Map<String, Map<Character, Integer>> PALETTES = new LinkedHashMap<>();

   static Map<Character, Integer> palette(Object... pairs) {
      Map<Character, Integer> p = new LinkedHashMap<>();
      for (int i = 0; i < pairs.length; i += 2) {
         p.put((Character)pairs[i], (Integer)pairs[i + 1]);
      }
      return p;
   }

   static {
      // a slate tablet with a glowing sigil
      PALETTES.put("skill_rune", palette('o', 0xFF0B1220, 'a', 0xFF6F8FB4, 'b', 0xFF41597A, 'c', 0xFF2C3E5A, 'd', 0xFF1B2740, 'S', 0xFFD8FBFF, 's', 0xFF45CFF5));
      ART.put("skill_rune", new String[] {
         "................",
         ".....oooooo.....",
         "....oaaabbbo....",
         "...oaabbbbbco...",
         "..oabbbSsbbbco..",
         "..oabbsSSsbbco..",
         "..oabsSbbSsbco..",
         "..obbbsSSsbcco..",
         "..obbbbSsbbcco..",
         "..obbsbSsbsbdo..",
         "..obbbsSSsbcdo..",
         "..obbbbssbccdo..",
         "...obbbbbccdo...",
         "....occccddo....",
         ".....oooooo.....",
         "................"});
      // the Skill Rune's kin: a tablet broken in two, a gold half and a violet one, light in the break between them
      PALETTES.put("job_change_rune", palette('o', 0xFF0B1220, 'a', 0xFFFFE9A8, 'b', 0xFFE0AE45, 'c', 0xFFA8742A, 'd', 0xFF6B4520,
         'e', 0xFFD9C2FF, 'f', 0xFF9A6BE8, 'g', 0xFF6440B0, 'h', 0xFF3C2673, 'S', 0xFFF4FDFF, 's', 0xFF6FE4FF));
      ART.put("job_change_rune", new String[] {
         "................",
         "....ooooooSo....",
         "...oaaabbcSeo...",
         "..oaabbbcoSfeo..",
         ".oaabbbbcsoffeo.",
         ".oabbSSbcSofffo.",
         ".oabSbbbsoffffo.",
         ".oabSbbcSoffSfo.",
         ".obbSbcsoffSSSo.",
         ".obbbbcSoffgSgo.",
         ".obbbcsofgSSggo.",
         ".ocbbcSofgggggo.",
         "..ocdsogggggho..",
         "...ocSohgggho...",
         "....oSoooooo....",
         "................"});
      // a dark System crate: gold corners, a cyan seam and a bright lock
      PALETTES.put("reward_box", palette('o', 0xFF0B1220, 'a', 0xFF3C5C84, 'b', 0xFF27405F, 'c', 0xFF1A2B45, 'd', 0xFF111C30, 'g', 0xFFFFD866, 'h', 0xFFB8862B,
         'S', 0xFFD8FBFF, 's', 0xFF45CFF5, 't', 0xFF1E7FA8));
      ART.put("reward_box", new String[] {
         "................",
         "................",
         "..oooooooooooo..",
         ".oggaaaaaaaaggo.",
         ".ogabbbbbbbbbho.",
         ".oabbbbbbbbbbco.",
         ".oabbbbbbbbbcco.",
         ".ossssoSSosssto.",
         ".ottttoSsotttto.",
         ".obbbbossobbbco.",
         ".obbbbbooobbcco.",
         ".obbbbbbbbbccdo.",
         ".ogbbbbbbbccdho.",
         ".ohhccccccddhho.",
         "..oooooooooooo..",
         "................"});
      // a boss's Skill Scroll: gold rollers, a dark sheet and an ember sigil
      PALETTES.put("skill_scroll", palette('o', 0xFF0B1220, 'g', 0xFFFFD866, 'h', 0xFFB8862B, 'a', 0xFF6F8FB4, 'b', 0xFF2C3E5A, 'c', 0xFF1B2740,
         'S', 0xFFFFE9B0, 's', 0xFFFF9A3A));
      ART.put("skill_scroll", new String[] {
         "................",
         ".oooooooooooooo.",
         "ohggggggggggggho",
         "ohhhhhhhhhhhhhho",
         ".oaaaaaaaaaaaao.",
         ".oabbbbSSbbbbco.",
         ".oabbbsSSsbbbco.",
         ".oabbsSbbSsbbco.",
         ".oabsSbbbbSsbco.",
         ".oabbsSbbSsbbco.",
         ".oabbbsSSsbbbco.",
         ".oabbbbSSbbbbco.",
         ".occcccccccccco.",
         "ohggggggggggggho",
         "ohhhhhhhhhhhhhho",
         ".oooooooooooooo."});
      // Mana Vials, found in chests: one flask, three strengths. Cyan with a silver stopper; deep blue; violet with a gold
      // stopper and a spark in it
      String[] vial = {
         "................",
         "......oooo......",
         ".....oggggo.....",
         ".....ohhhho.....",
         "......okko......",
         "......okko......",
         ".....okwkko.....",
         "....okwllLko....",
         "...okwlLLLmko...",
         "...okllSLLmko...",
         "...okLLLLmmko...",
         "...okLLLmmmko...",
         "....okmmmmko....",
         ".....okkkko.....",
         "......oooo......",
         "................"};
      PALETTES.put("mana_vial_minor", palette('o', 0xFF0B1220, 'k', 0xFF4E6A8C, 'w', 0xFFE8FAFF, 'g', 0xFFC9D6E3, 'h', 0xFF7D8DA0,
         'l', 0xFFBDF4FF, 'L', 0xFF6FD8F5, 'm', 0xFF2F9CC8, 'S', 0xFFBDF4FF));
      ART.put("mana_vial_minor", vial);
      PALETTES.put("mana_vial_greater", palette('o', 0xFF0B1220, 'k', 0xFF4E6A8C, 'w', 0xFFE8FAFF, 'g', 0xFFC9D6E3, 'h', 0xFF7D8DA0,
         'l', 0xFF7FE0FF, 'L', 0xFF2F86E0, 'm', 0xFF1A4FA8, 'S', 0xFF7FE0FF));
      ART.put("mana_vial_greater", vial);
      PALETTES.put("mana_vial_supreme", palette('o', 0xFF0B1220, 'k', 0xFF4E6A8C, 'w', 0xFFE8FAFF, 'g', 0xFFFFD866, 'h', 0xFFB8862B,
         'l', 0xFFC8B8FF, 'L', 0xFF6E5AE8, 'm', 0xFF3A2A9C, 'S', 0xFFFFFFFF));
      ART.put("mana_vial_supreme", vial);
   }

   public static void main(String[] args) throws Exception {
      File out = new File("src/main/resources/assets/solo_leveling/textures/item");
      out.mkdirs();
      for (Map.Entry<String, String[]> e : ART.entrySet()) {
         String[] rows = e.getValue();
         Map<Character, Integer> palette = PALETTES.get(e.getKey());
         BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
         for (int y = 0; y < 16; y++) {
            if (rows[y].length() != 16) {
               throw new IllegalStateException(e.getKey() + " row " + y + " is " + rows[y].length() + " wide");
            }
            for (int x = 0; x < 16; x++) {
               char c = rows[y].charAt(x);
               image.setRGB(x, y, c == '.' ? 0 : palette.get(c));
            }
         }
         ImageIO.write(image, "png", new File(out, e.getKey() + ".png"));
         if (args.length > 0) {
            BufferedImage big = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 256; y++) {
               for (int x = 0; x < 256; x++) {
                  int argb = image.getRGB(x / 16, y / 16);
                  big.setRGB(x, y, argb >>> 24 == 0 ? 0xFF8B8B8B : argb);
               }
            }
            new File(args[0]).mkdirs();
            ImageIO.write(big, "png", new File(args[0], e.getKey() + ".png"));
         }
      }
   }
}
