import java.nio.file.*;

/** Teaches the class render-valley.sh makes about Hollow Crown's own blocks: registers them and reads their textures. Used by render-waste.sh. */
public class RenderOwn {
   static String text;

   static void swap(String old, String with) {
      if (!text.contains(old)) {
         throw new IllegalStateException("not found: " + old);
      }
      text = text.replace(old, with);
   }

   public static void main(String[] a) throws Exception {
      text = Files.readString(Path.of(a[0])).replace("\r", "");
      swap("      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {\n         // the game numbers", """
      var blocks = (net.minecraft.core.MappedRegistry<Block>) BuiltInRegistries.BLOCK;
      blocks.unfreeze();
      for (String own : new String[] {"ash_layer", "cinder_layer", "pale_ash_layer", "pale_ash"}) {
         net.minecraft.core.Registry.register(blocks, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("hollow_crown", own),
               own.equals("pale_ash") ? new Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of())
                     : new SnowLayerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()));
      }
      blocks.freeze();
      if (Block.getId(Blocks.STONE.defaultBlockState()) <= 0) {
         // the game numbers""".indent(0).stripTrailing());
      swap("String id = b == Blocks.SNOW ? \"light_gray_concrete_powder\" : BuiltInRegistries.BLOCK.getKey(b).getPath();",
            "String id = BuiltInRegistries.BLOCK.getKey(b).toString().replace(\"minecraft:\", \"\");");
      swap("read(\"blockstates/\" + id + \".json\")", "read(id.indexOf(':') > 0 ? id.replace(\":\", \":blockstates/\") + \".json\" : \"blockstates/\" + id + \".json\")");
      swap("read(\"models/\" + model.replace(\"minecraft:\", \"\") + \".json\")",
            "read(model.startsWith(\"hollow_crown:\") ? model.replace(\":\", \":models/\") + \".json\" : \"models/\" + model.replace(\"minecraft:\", \"\") + \".json\")");
      swap("Blocks.class.getResourceAsStream(\"/assets/minecraft/\" + path)",
            "(path.indexOf(':') > 0 ? RenderPlace.class.getResourceAsStream(\"/assets/\" + path.replace(':', '/')) : Blocks.class.getResourceAsStream(\"/assets/minecraft/\" + path))");
      swap("Blocks.class.getResourceAsStream(\"/assets/minecraft/textures/\" + name.replace(\"minecraft:\", \"\") + \".png\")",
            "(name.startsWith(\"hollow_crown:\") ? RenderPlace.class.getResourceAsStream(\"/assets/\" + name.replace(\":\", \"/textures/\") + \".png\") : Blocks.class.getResourceAsStream(\"/assets/minecraft/textures/\" + name.replace(\"minecraft:\", \"\") + \".png\"))");
      // less light than the castle tool gives: its sun burns pale ash out to white
      swap("Math.pow(Math.max(0, v), 1 / 2.2)", "Math.pow(Math.max(0, 0.55 * v), 1 / 2.2)");
      // grey-only pictures (stone) come out too bright through getRGB
      swap("px[y][x] = img.getRGB(x, y);", "px[y][x] = img.getRaster().getNumBands() == 1 && img.getType() == BufferedImage.TYPE_BYTE_GRAY ? 0xFF000000 | img.getRaster().getSample(x, y, 0) * 0x10101 : img.getRGB(x, y);");
      Files.writeString(Path.of(a[0]), text);
   }
}
