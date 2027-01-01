import com.huntercampaign.chapters.Chapter2Looks;

/** Paints or shows the people of chapter 2 with FolkSkin and FolkView: bash campaign/tools/chapter2-paint.sh [view OUT.png 220 320 6 7 wat:STAND:25 ...] */
public final class Chapter2Folk {
   public static void main(String[] args) throws Exception {
      Chapter2Looks.init();
      if (args[0].equals("view")) {
         FolkView.main(java.util.Arrays.copyOfRange(args, 1, args.length));
         return;
      }
      for (String who : new String[]{"wat", "plough", "lace", "doorman"}) {
         FolkSkin.main(new String[]{args[0], who});
      }
   }
}
