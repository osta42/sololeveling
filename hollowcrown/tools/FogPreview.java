import com.hollowcrown.client.FogSheets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL30;

/**
 * Draws the fog wall without the game, with its real geometry and shader, over a bare ground and sky, in an unseen
 * window: seconds instead of a turn in the test game. See fog-preview.sh.
 *   args: out folder, shader folder, then views "name dist up yaw pitch hour rd open": dist = blocks outside the wall's
 *   middle (below 0: in the Greywaste), yaw 0 = at the wall, hour = day dusk night, open = seconds of the opening.
 */
public final class FogPreview {
   private static final int W = 1280, H = 720;
   private static int program;

   public static void main(String[] args) throws Exception {
      if (!GLFW.glfwInit()) throw new IllegalStateException("no glfw");
      GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, 0);
      GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
      GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 2);
      GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
      long window = GLFW.glfwCreateWindow(64, 64, "fog preview", 0, 0);
      GLFW.glfwMakeContextCurrent(window);
      GL.createCapabilities();
      int fbo = GL30.glGenFramebuffers(), tex = GL30.glGenTextures(), depth = GL30.glGenRenderbuffers();
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, tex);
      GL30.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_RGBA8, W, H, 0, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, (ByteBuffer) null);
      GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, depth);
      GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, GL30.GL_DEPTH_COMPONENT24, W, H);
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
      GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL30.GL_TEXTURE_2D, tex, 0);
      GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL30.GL_RENDERBUFFER, depth);
      GL30.glViewport(0, 0, W, H);
      int fog = link(Files.readString(Path.of(args[1], "fog_wall.vsh")), Files.readString(Path.of(args[1], "fog_wall.fsh")));
      int world = link("#version 150\nin vec3 Position; in vec4 Color; uniform mat4 ProjMat; uniform mat4 ModelViewMat; out vec3 p; void main(){p=Position; gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);}",
            "#version 150\nin vec3 p; uniform vec3 Sky; uniform vec3 Air; uniform float Land; uniform float Far; uniform vec3 Cam; uniform float Lit; out vec4 o; void main(){"
                  + "if(Land<0.5){float e=normalize(p).y; o=vec4(mix(Air,Sky,smoothstep(0.0,0.35,e)),1.0);return;} vec2 g=floor(p.xz+Cam.xz); float r=length(p.xz+Cam.xz);"
                  + "vec3 c=r>3000.0?vec3(0.36,0.50,0.24):vec3(0.50,0.49,0.47); c*=0.88+0.2*fract(sin(dot(g,vec2(12.9,78.2)))*43758.5);"
                  + "o=vec4(mix(c*Lit,Air,smoothstep(Far*0.75,Far,length(p.xz))),1.0);}");
      int haze = link("#version 150\nin vec3 Position; in vec4 Color; uniform mat4 ProjMat; uniform mat4 ModelViewMat; out float k; void main(){k=Color.r; gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);}",
            "#version 150\nin float k; uniform vec3 Air; out vec4 o; void main(){o=vec4(Air,k);}");
      worn = link("#version 150\nin vec3 Position; in vec2 UV0; in vec4 Color; uniform mat4 ProjMat; uniform mat4 ModelViewMat; out vec2 t; out vec4 c; void main(){t=UV0;c=Color; gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);}",
            "#version 150\nin vec2 t; in vec4 c; uniform sampler2D Sampler0; out vec4 o; void main(){o=texture(Sampler0,t)*c;}");
      int paintTex = GL30.glGenTextures(), paintFbo = GL30.glGenFramebuffers();
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, paintTex);
      GL30.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_RGBA8, PW, PB * FogSheets.BANDS, 0, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, (ByteBuffer) null);
      GL30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR);
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, paintFbo);
      GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL30.GL_TEXTURE_2D, paintTex, 0);
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
      int noise = GL30.glGenTextures();
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, noise);
      GL30.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_RGBA8, FogSheets.NOISE, FogSheets.NOISE, 0, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, FogSheets.noise());
      GL30.glGenerateMipmap(GL30.GL_TEXTURE_2D);
      GL30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR_MIPMAP_LINEAR);
      GL30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_LINEAR);
      GL30.glBindVertexArray(GL30.glGenVertexArrays());
      GL30.glBindBuffer(GL30.GL_ARRAY_BUFFER, GL30.glGenBuffers());
      new File(args[0]).mkdirs();
      int count = args.length - 2;
      BufferedImage sheet = new BufferedImage(1600, 450 * ((count + 1) / 2), BufferedImage.TYPE_INT_RGB);
      var paint = sheet.createGraphics();
      paint.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      for (int n = 2; n < args.length; n++) {
         String[] v = args[n].trim().split("\\s+");
         double dist = Double.parseDouble(v[1]), up = Double.parseDouble(v[2]);
         float yaw = Float.parseFloat(v[3]), pitch = Float.parseFloat(v[4]), rd = Float.parseFloat(v[6]) * 16, open = Float.parseFloat(v[7]);
         double turn = Double.parseDouble(System.getProperty("turn", "0")), r = 3000 + dist, camX = r * Math.cos(turn), camZ = r * Math.sin(turn), camY = 72 + up;
         float time = Float.parseFloat(System.getProperty("time", "500")) + open;
         // the game's own colours of sky and far air at these hours, and its daylight
         float[] sky, air;
         float day;
         switch (v[5]) {
            case "night" -> { sky = new float[]{0.0F, 0.0F, 0.01F}; air = new float[]{0.045F, 0.05F, 0.09F}; day = 0; }
            case "dusk" -> { sky = new float[]{0.24F, 0.32F, 0.55F}; air = new float[]{0.72F, 0.50F, 0.42F}; day = 0.42F; }
            default -> { sky = new float[]{0.47F, 0.65F, 1.0F}; air = new float[]{0.72F, 0.82F, 1.0F}; day = 1; }
         }
         // the air near the wall is thick with its ash (FogRender.onFogColour)
         float dull = dist > 0 ? FogSheets.gloom(dist) : 0;
         for (int i = 0; i < 3; i++) air[i] += (FogSheets.AIR[i] * (0.10F + 0.90F * day) - air[i]) * dull;
         Matrix4f proj = new Matrix4f().perspective((float) Math.toRadians(70), (float) W / H, 0.05F, 4096);
         Matrix4f view = new Matrix4f().rotateX((float) Math.toRadians(pitch)).rotateY((float) Math.toRadians(yaw + (dist > 0 ? -90 : 90) + Math.toDegrees(turn)));
         GL30.glDepthMask(true);
         GL30.glClear(GL30.GL_COLOR_BUFFER_BIT | GL30.GL_DEPTH_BUFFER_BIT);
         GL30.glDisable(GL30.GL_BLEND);
         use(world, proj, view);
         set("Sky", sky); set("Air", air); set("Far", rd); set("Cam", (float) camX, (float) camY, (float) camZ); set("Lit", 0.12F + 0.88F * day);
         GL30.glDisable(GL30.GL_DEPTH_TEST);
         set("Land", 0);
         float b = 50;
         draw(new float[]{-b, -b, -b, b, -b, -b, b, b, -b, -b, b, -b, b, -b, b, -b, -b, b, -b, b, b, b, b, b, -b, -b, b, -b, -b, -b, -b, b, -b, -b, b, b,
               b, -b, -b, b, -b, b, b, b, b, b, b, -b, -b, b, -b, b, b, -b, b, b, b, -b, b, b, -b, -b, b, b, -b, b, b, -b, -b, -b, -b, -b}, 3);
         FogSheets.View fv = new FogSheets.View(camX, camY, camZ, rd, time, open, turn);
         if (fv.seen) {
            float[] air2 = air;
            use(haze, proj, view);
            set("Air", air2);
            GL30.glEnable(GL30.GL_BLEND);
            GL30.glBlendFunc(GL30.GL_SRC_ALPHA, GL30.GL_ONE_MINUS_SRC_ALPHA);
            Mesh dome = new Mesh();
            FogSheets.veil(fv, FogSheets.strength(open), (x, y, z, thick) -> dome.point(x, y, z, 0, 0, thick, 0, 0, 0));
            dome.flush();
            GL30.glDisable(GL30.GL_BLEND);
            use(world, proj, view);
         }
         GL30.glEnable(GL30.GL_DEPTH_TEST);
         set("Land", 1);
         float g = (float) -up;
         draw(new float[]{-rd, g, -rd, rd, g, -rd, rd, g, rd, -rd, g, rd}, 3);

         long before = System.nanoTime();
         if (fv.seen) {
            use(fog, proj, view);
            GL30.glEnable(GL30.GL_BLEND);
            GL30.glBlendFunc(GL30.GL_SRC_ALPHA, GL30.GL_ONE_MINUS_SRC_ALPHA);
            GL30.glDepthMask(false);
            float bright = 0.20F + 0.80F * day, most = Math.max(air[0], Math.max(air[1], air[2]));
            float[] light = new float[3];
            float[] tint = {0.74F, 0.85F, 1.0F};
            for (int i = 0; i < 3; i++) light[i] = bright * (tint[i] + (1 - tint[i]) * day) * (1 + 0.35F * (air[i] / most - 1) * (day > 0 ? 1 : 0));
            String way = System.getProperty("way", "direct");
            if (way.equals("plain")) {
               plain(fv, light, air, proj, view, dist > 0);
            } else if (way.startsWith("bliss")) {
               bliss(args[1], fv, dist > 0, way.equals("blissold"), fog, noise, fbo, paintFbo, paintTex, light, proj, view);
            } else if (way.equals("painted")) {
               // as under a shader pack: painted flat first, then worn as a plain picture, the hour's light laid on after
               use(fog, new Matrix4f(), new Matrix4f());
               GL30.glBindTexture(GL30.GL_TEXTURE_2D, noise);
               GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, paintFbo);
               GL30.glViewport(0, 0, PW, PB * FogSheets.BANDS);
               GL30.glDisable(GL30.GL_BLEND);
               GL30.glDisable(GL30.GL_DEPTH_TEST);
               GL30.glClearColor(0, 0, 0, 0);
               GL30.glClear(GL30.GL_COLOR_BUFFER_BIT);
               FogSheets.common(fv, FogPreview::set, new float[]{1, 1, 1}, FogSheets.AIR, 0.5F, 0.05F, -1);
               each(fv, dist > 0, FogPreview::set, (band, flat, shape) -> {
                  Mesh mesh = new Mesh();
                  shape.accept((x, y, z, along, high, far, edge, column, row) -> mesh.point(2F * column / FogSheets.COLUMNS - 1,
                        2F * (band + FogSheets.band(flat, row, high)) / FogSheets.BANDS - 1, 0, along, high, far, edge, column, row));
                  mesh.flush();
               });
               GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
               GL30.glViewport(0, 0, W, H);
               GL30.glEnable(GL30.GL_BLEND);
               GL30.glEnable(GL30.GL_DEPTH_TEST);
               use(worn, proj, view);
               GL30.glBindTexture(GL30.GL_TEXTURE_2D, paintTex);
               Mesh mesh = new Mesh();
               float inset = 0.5F / PB;
               each(fv, dist > 0, (name, f) -> { }, (band, flat, shape) -> shape.accept((x, y, z, along, high, far, edge, column, row) -> mesh.add(x, y, z,
                     (float) column / FogSheets.COLUMNS, (band + Math.max(inset, Math.min(1 - inset, FogSheets.band(flat, row, high)))) / FogSheets.BANDS, light[0], light[1], light[2], 1)));
               mesh.flush();
               GL30.glBindTexture(GL30.GL_TEXTURE_2D, noise);
            } else {
               FogSheets.common(fv, FogPreview::set, light, air, 0.85F, 0.05F + 0.38F * (1 - day) * (1 - day), 0.004F);
               each(fv, dist > 0, FogPreview::set, (band, flat, shape) -> {
                  Mesh mesh = new Mesh();
                  shape.accept(mesh);
                  mesh.flush();
               });
            }
         }
         GL30.glFinish();
         System.out.printf("%s %.1f ms%n", v[0], (System.nanoTime() - before) / 1.0E6);
         ByteBuffer pixels = BufferUtils.createByteBuffer(W * H * 4);
         GL30.glReadPixels(0, 0, W, H, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, pixels);
         BufferedImage image = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
         for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            int i = ((H - 1 - y) * W + x) * 4;
            image.setRGB(x, y, (pixels.get(i) & 255) << 16 | (pixels.get(i + 1) & 255) << 8 | pixels.get(i + 2) & 255);
         }
         ImageIO.write(image, "png", new File(args[0], v[0] + ".png"));
         paint.drawImage(image, (n - 2) % 2 * 800, (n - 2) / 2 * 450, 800, 450, null);
         paint.setColor(java.awt.Color.RED);
         paint.drawString(args[n], (n - 2) % 2 * 800 + 8, (n - 2) / 2 * 450 + 16);
         int error = GL30.glGetError();
         if (error != 0) System.out.println("GL error " + error);
      }
      ImageIO.write(sheet, "png", new File(args[0], "sheet.png"));
      GLFW.glfwTerminate();
   }

   private static final int PW = 1536, PB = 176;
   private static int stillTex, worn;

   private interface Sheet {
      void draw(int band, boolean flat, java.util.function.Consumer<FogSheets.Sink> shape);
   }

   /** The order of FogRender.each. */
   private static void each(FogSheets.View v, boolean out, FogSheets.Settings settings, Sheet to) {
      FogSheets.Ground ground = (slot, x, z) -> 72 + (float) Math.floor(1.6 * Math.sin(x / 11) + 1.6 * Math.sin(z / 9) + 1.2);
      for (int side = 0; side < 2; side++) {
         boolean outer = side == 0 ? !out : out;
         if (side == 1) {
            if (FogSheets.lid(v, settings, null)) to.draw(FogSheets.LID_BAND, true, sink -> FogSheets.lid(v, (n, f) -> { }, sink));
            FogSheets.Layer[] order = FogSheets.sorted(v);
            for (int i = 0; i < order.length; i++) {
               FogSheets.Layer l = order[i];
               if (FogSheets.layer(v, l, order.length - 1 - i, settings)) to.draw(java.util.Arrays.asList(FogSheets.LAYERS).indexOf(l), false, sink -> FogSheets.wall(v, l, sink));
            }
         }
         for (int s = 0; s < 2; s++) {
            int n = s;
            if (FogSheets.mist(v, outer, n, settings, ground, null)) to.draw(FogSheets.MIST_BAND + (outer ? 0 : 2) + n, true, sink -> FogSheets.mist(v, outer, n, (x, f) -> { }, ground, sink));
         }
      }
   }

   private static int target(int wide, int high, int filter) {
      int t = GL30.glGenTextures();
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, t);
      GL30.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_RGBA8, wide, high, 0, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, (ByteBuffer) null);
      GL30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, filter);
      GL30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, filter);
      return t;
   }

   private static void into(int fbo, int tex, int wide, int high) {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
      GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL30.GL_TEXTURE_2D, tex, 0);
      GL30.glViewport(0, 0, wide, high);
   }

   /**
    * As under Bliss, by its rules read on 2026-12-24: Iris drops what is under 1 tenth; beyond 100 blocks nothing between 2
    * and 7 tenths is left; the clouds are laid over all the sky that has no depth. 16 frames of the grain are averaged, as
    * the pack's own smoothing would. `old`: FogRender as it was before (the painted sheets once, a hard limit in the depth).
    */
   private static void bliss(String folder, FogSheets.View fv, boolean out, boolean old, int fog, int noise, int fbo, int paintFbo, int paintTex,
         float[] light, Matrix4f proj, Matrix4f view) throws Exception {
      String quad = Files.readString(Path.of(folder, "fog_wall.vsh"));
      int share = link(quad, Files.readString(Path.of(folder, "fog_share.fsh")));
      int rule = link("#version 150\nin vec3 Position; in vec2 UV0; in vec4 Color; uniform mat4 ProjMat; uniform mat4 ModelViewMat; out vec2 t; out vec4 c; out vec3 p; void main(){p=Position;t=UV0;c=Color; gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);}",
            "#version 150\nin vec2 t; in vec4 c; in vec3 p; uniform float Seen; uniform sampler2D Sampler0; out vec4 o; void main(){o=texture(Sampler0,t)*c; float a=o.a; if(a<0.7&&a>0.2)o*=clamp(1.0-length(p)/100.0,0.0,1.0);"
                  + "if(o.a<0.1)discard; if(Seen>0.0)o=vec4(Seen);}");
      int clouds = link("#version 150\nin vec3 Position; in vec4 Color; in vec2 UV0; uniform mat4 ProjMat; uniform mat4 ModelViewMat; out vec3 p; void main(){p=Position; gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);}",
            "#version 150\nin vec3 p; uniform sampler2D Sampler0; uniform sampler2D Noise; out vec4 o; void main(){vec3 d=normalize(p); if(d.y<0.01)discard; vec2 at=d.xz/(d.y+0.12)*0.16;"
                  + "float n=textureLod(Noise,at,0.0).r*0.7+textureLod(Noise,at*3.1,0.0).g*0.3; float w=texelFetch(Sampler0,ivec2(gl_FragCoord.xy),0).a;"
                  + "o=vec4(vec3(0.95),smoothstep(0.42,0.58,n)*smoothstep(0.01,0.12,d.y)*0.9*(1.0-w));}");
      int high = old ? PB : 704, grained = target(PW, high, old ? GL30.GL_LINEAR : GL30.GL_NEAREST), hides = target(W, H, GL30.GL_NEAREST);
      int[] shares = new int[6];
      for (int i = 0; i < 6; i++) shares[i] = target(PW, PB * FogSheets.BANDS, GL30.GL_LINEAR);
      // the picture
      into(paintFbo, paintTex, PW, PB * FogSheets.BANDS);
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, noise);
      GL30.glDisable(GL30.GL_BLEND);
      GL30.glDisable(GL30.GL_DEPTH_TEST);
      GL30.glClearColor(0, 0, 0, 0);
      GL30.glClear(GL30.GL_COLOR_BUFFER_BIT);
      use(fog, new Matrix4f(), new Matrix4f());
      FogSheets.common(fv, FogPreview::set, new float[]{1, 1, 1}, FogSheets.AIR, 0.5F, 0.05F, -1);
      set("Grain", 0, 0);
      each(fv, out, FogPreview::set, (band, flat, shape) -> {
         Mesh mesh = new Mesh();
         shape.accept((x, y, z, along, up, far, edge, column, row) -> mesh.point(2F * column / FogSheets.COLUMNS - 1,
               2F * (band + FogSheets.band(flat, row, up)) / FogSheets.BANDS - 1, 0, along, up, far, edge, column, row));
         mesh.flush();
      });
      if (!old) {
         use(share, new Matrix4f(), new Matrix4f());
         GL30.glBindTexture(GL30.GL_TEXTURE_2D, paintTex);
         for (int i = 0; i < 6; i++) {
            into(paintFbo, shares[i], PW, PB * FogSheets.BANDS);
            set("Share", i + 1);
            Mesh all = new Mesh();
            for (int[] c : new int[][]{{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) all.point(c[0], c[1], 0, 0, 0, 1, 1, 0, 0);
            all.flush();
         }
      }
      // the sheets
      float inset = 0.5F / PB;
      into(fbo, colourOf(fbo), W, H);
      GL30.glEnable(GL30.GL_BLEND);
      GL30.glEnable(GL30.GL_DEPTH_TEST);
      use(rule, proj, view);
      set("Seen", 0);
      each(fv, out, (name, f) -> { }, (band, flat, shape) -> {
         for (int i = 0; i < (old ? 1 : band == 2 && fv.open <= 0 ? 6 : 5); i++) {
            GL30.glBindTexture(GL30.GL_TEXTURE_2D, old ? paintTex : shares[i]);
            Mesh mesh = new Mesh();
            shape.accept((x, y, z, along, up, far, edge, column, row) -> mesh.add(x, y, z, (float) column / FogSheets.COLUMNS,
                  (band + Math.max(inset, Math.min(1 - inset, FogSheets.band(flat, row, up)))) / FogSheets.BANDS, light[0], light[1], light[2], 1));
            mesh.flush();
         }
      });
      // where the wall is in the depth, over 16 frames
      int main = colourOf(fbo);
      into(fbo, hides, W, H);
      GL30.glClear(GL30.GL_COLOR_BUFFER_BIT);
      int frames = old ? 1 : 16;
      for (int k = 0; k < frames; k++) {
         into(paintFbo, grained, PW, high);
         GL30.glDisable(GL30.GL_BLEND);
         GL30.glDisable(GL30.GL_DEPTH_TEST);
         GL30.glClear(GL30.GL_COLOR_BUFFER_BIT);
         GL30.glBindTexture(GL30.GL_TEXTURE_2D, noise);
         use(fog, new Matrix4f(), new Matrix4f());
         set("Cut", old ? 0.5F + 0.4F * FogSheets.smooth(0.0, 1.2, fv.open) : 0.5F);
         set("Grain", old ? 0 : 0.8F, k);
         float filled = 0.25F * (1 - FogSheets.smooth(0.0, old ? 1.0 : 2.5, fv.open));
         each(fv, out, (name, f) -> {
            if (name.equals("Shape")) set(name, f[0], f[1], f[2] + filled, f[3]);
            else set(name, f);
         }, (band, flat, shape) -> {
            if (band != 2) return;
            Mesh mesh = new Mesh();
            shape.accept((x, y, z, along, up, far, edge, column, row) -> mesh.point(2F * column / FogSheets.COLUMNS - 1, 2F * FogSheets.band(false, row, up) - 1, 0, along, up, far, edge, column, row));
            mesh.flush();
         });
         into(fbo, hides, W, H);
         GL30.glEnable(GL30.GL_BLEND);
         GL30.glBlendFunc(GL30.GL_ONE, GL30.GL_ONE);
         GL30.glEnable(GL30.GL_DEPTH_TEST);
         use(rule, proj, view);
         set("Seen", 1F / frames);
         GL30.glBindTexture(GL30.GL_TEXTURE_2D, grained);
         each(fv, out, (name, f) -> { }, (band, flat, shape) -> {
            if (band != 2) return;
            Mesh mesh = new Mesh();
            shape.accept((x, y, z, along, up, far, edge, column, row) -> mesh.add(x, y, z, (float) column / FogSheets.COLUMNS, Math.max(inset, Math.min(1 - inset, FogSheets.band(false, row, up))), 1, 1, 1, 1));
            mesh.flush();
         });
      }
      into(fbo, main, W, H);
      GL30.glBlendFunc(GL30.GL_SRC_ALPHA, GL30.GL_ONE_MINUS_SRC_ALPHA);
      use(clouds, proj, view);
      GL30.glUniform1i(GL30.glGetUniformLocation(program, "Noise"), 1);
      GL30.glActiveTexture(GL30.GL_TEXTURE1);
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, noise);
      GL30.glActiveTexture(GL30.GL_TEXTURE0);
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, hides);
      float b = 2000;
      Mesh sky = new Mesh();
      float[][] box = {{-b, -b}, {b, -b}, {b, b}, {-b, b}};
      for (int i = 0; i < 4; i++) {
         float[] p = box[i], q = box[(i + 1) % 4];
         sky.add(p[0], 0, p[1], 0, 0, 1, 1, 1, 1);
         sky.add(q[0], 0, q[1], 0, 0, 1, 1, 1, 1);
         sky.add(q[0], b, q[1], 0, 0, 1, 1, 1, 1);
         sky.add(p[0], b, p[1], 0, 0, 1, 1, 1, 1);
      }
      for (float[] p : box) sky.add(p[0], b, p[1], 0, 0, 1, 1, 1, 1);
      sky.flush();
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, noise);
   }

   private static int colourOf(int fbo) {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
      return GL30.glGetFramebufferAttachmentParameteri(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_NAME);
   }

   private static void plain(FogSheets.View v, float[] light, float[] air, Matrix4f proj, Matrix4f view, boolean out) {
      if (stillTex == 0) {
         stillTex = GL30.glGenTextures();
         GL30.glBindTexture(GL30.GL_TEXTURE_2D, stillTex);
         GL30.glTexImage2D(GL30.GL_TEXTURE_2D, 0, GL30.GL_RGBA8, FogSheets.PLAIN_WIDE, FogSheets.PLAIN_BAND * FogSheets.BANDS, 0, GL30.GL_RGBA, GL30.GL_UNSIGNED_BYTE, FogSheets.plain());
         GL30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_LINEAR);
      }
      use(worn, proj, view);
      GL30.glBindTexture(GL30.GL_TEXTURE_2D, stillTex);
      Mesh mesh = new Mesh();
      float[] now = new float[3];
      float inset = 0.5F / FogSheets.PLAIN_BAND;
      int[] at = {0};
      each(v, out, (name, f) -> {
         if (name.equals("Shape")) now[0] = f[3];
         if (name.equals("Motion")) now[1] = f[1] * v.time / FogSheets.TILE;
         if (name.equals("Gap")) now[2] = f[0];
      }, (band, flat, shape) -> shape.accept((x, y, z, along, up, far, edge, column, row) -> {
         float a = now[0] / (band < 5 ? FogSheets.LAYERS[band].opacity() : 1) * FogSheets.plainFade(v, along, far, edge, now[2]), h = FogSheets.smooth(0.05, 0.85, far) * 0.85F;
         mesh.add(x, y, z, (along / FogSheets.TILE + now[1]) * 0.5F, (band + Math.max(inset, Math.min(1 - inset, FogSheets.band(flat, row, up)))) / FogSheets.BANDS,
               light[0] + (air[0] - light[0]) * h, light[1] + (air[1] - light[1]) * h, light[2] + (air[2] - light[2]) * h, a);
      }));
      mesh.flush();
   }

   private static final class Mesh implements FogSheets.Sink {
      float[] data = new float[1 << 16];
      int size;

      @Override
      public void point(float x, float y, float z, float along, float up, float far, float edge, int column, int row) {
         if (size + 9 > data.length) data = java.util.Arrays.copyOf(data, data.length * 2);
         for (float f : new float[]{x, y, z, along, up, far, edge, 1, 1}) data[size++] = f;
      }

      void add(float... p) {
         if (size + 9 > data.length) data = java.util.Arrays.copyOf(data, data.length * 2);
         for (float f : p) data[size++] = f;
      }

      void flush() {
         draw(java.util.Arrays.copyOf(data, size), 9);
         size = 0;
      }
   }

   private static void draw(float[] quads, int stride) {
      FloatBuffer out = BufferUtils.createFloatBuffer(quads.length * 6 / 4);
      for (int q = 0; q < quads.length; q += stride * 4) for (int corner : new int[]{0, 1, 2, 2, 3, 0}) out.put(quads, q + corner * stride, stride);
      out.flip();
      GL30.glBufferData(GL30.GL_ARRAY_BUFFER, out, GL30.GL_STREAM_DRAW);
      int[] sizes = {3, 2, 4};
      String[] names = {"Position", "UV0", "Color"};
      for (int i = 0, at = 0; i < 3; at += sizes[i++]) {
         int where = GL30.glGetAttribLocation(program, names[i]);
         if (where < 0 || stride == 3 && i > 0) continue;
         GL30.glEnableVertexAttribArray(where);
         GL30.glVertexAttribPointer(where, sizes[i], GL30.GL_FLOAT, false, stride * 4, at * 4L);
      }
      GL30.glDrawArrays(GL30.GL_TRIANGLES, 0, out.limit() / stride);
      for (int i = 0; i < 4; i++) GL30.glDisableVertexAttribArray(i);
   }

   private static void use(int which, Matrix4f proj, Matrix4f view) {
      program = which;
      GL30.glUseProgram(which);
      GL30.glUniformMatrix4fv(GL30.glGetUniformLocation(which, "ProjMat"), false, proj.get(new float[16]));
      GL30.glUniformMatrix4fv(GL30.glGetUniformLocation(which, "ModelViewMat"), false, view.get(new float[16]));
   }

   private static void set(String name, float... v) {
      int at = GL30.glGetUniformLocation(program, name);
      switch (v.length) {
         case 1 -> GL30.glUniform1f(at, v[0]);
         case 2 -> GL30.glUniform2f(at, v[0], v[1]);
         case 3 -> GL30.glUniform3f(at, v[0], v[1], v[2]);
         default -> GL30.glUniform4f(at, v[0], v[1], v[2], v[3]);
      }
   }

   private static int link(String vertex, String fragment) {
      int p = GL30.glCreateProgram();
      for (int i = 0; i < 2; i++) {
         int s = GL30.glCreateShader(i == 0 ? GL30.GL_VERTEX_SHADER : GL30.GL_FRAGMENT_SHADER);
         GL30.glShaderSource(s, i == 0 ? vertex : fragment);
         GL30.glCompileShader(s);
         if (GL30.glGetShaderi(s, GL30.GL_COMPILE_STATUS) == 0) throw new IllegalStateException(GL30.glGetShaderInfoLog(s));
         GL30.glAttachShader(p, s);
      }
      GL30.glLinkProgram(p);
      if (GL30.glGetProgrami(p, GL30.GL_LINK_STATUS) == 0) throw new IllegalStateException(GL30.glGetProgramInfoLog(p));
      return p;
   }
}
