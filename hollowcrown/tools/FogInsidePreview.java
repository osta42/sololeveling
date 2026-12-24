package com.hollowcrown.client;

import com.hollowcrown.Terrain;
import com.hollowcrown.client.FogInsideShapes.Mesh;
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
import org.lwjgl.opengl.GL33;

/**
 * Pictures of the storm within the fog without starting the game: the real storm code and the real shader over bare
 * rolling ground with a few trees, in a window that is never shown. See tools/fog-inside-preview.sh.
 * A shot is name:blocks deep:yaw:pitch:seconds since stepping in:day 0..1[:plain][:nofog]
 *  plain = the fallback without the storm's shader; nofog = as under a shader pack that ignores the game's fog.
 */
public final class FogInsidePreview implements FogInsideStorm.Painter {
   static final int W = 1280, H = 720;
   int storm, tex, colour, land, noise, atlas, vbo, fbo, copyFbo, depthCopy;
   Matrix4f view = new Matrix4f(), proj = new Matrix4f();
   FogInsideStorm s;
   double cx, cy, cz;
   boolean plain, nofog;

   public static void main(String[] args) throws Exception {
      new FogInsidePreview().run(args);
   }

   static int program(String vs, String fs) {
      int p = GL33.glCreateProgram();
      for (int i = 0; i < 2; i++) {
         int sh = GL33.glCreateShader(i == 0 ? GL33.GL_VERTEX_SHADER : GL33.GL_FRAGMENT_SHADER);
         GL33.glShaderSource(sh, i == 0 ? vs : fs);
         GL33.glCompileShader(sh);
         if (GL33.glGetShaderi(sh, GL33.GL_COMPILE_STATUS) == 0) {
            throw new IllegalStateException(GL33.glGetShaderInfoLog(sh));
         }
         GL33.glAttachShader(p, sh);
      }
      GL33.glBindAttribLocation(p, 0, "Position");
      GL33.glBindAttribLocation(p, 1, "UV0");
      GL33.glBindAttribLocation(p, 2, "Color");
      GL33.glLinkProgram(p);
      if (GL33.glGetProgrami(p, GL33.GL_LINK_STATUS) == 0) {
         throw new IllegalStateException(GL33.glGetProgramInfoLog(p));
      }
      return p;
   }

   static int texture(int[] argb, int w, int h, boolean repeat) {
      ByteBuffer b = BufferUtils.createByteBuffer(w * h * 4);
      for (int c : argb) {
         b.put((byte) c).put((byte) (c >> 8)).put((byte) (c >> 16)).put((byte) (c >> 24));
      }
      int t = GL33.glGenTextures();
      GL33.glBindTexture(GL33.GL_TEXTURE_2D, t);
      GL33.glTexImage2D(GL33.GL_TEXTURE_2D, 0, GL33.GL_RGBA8, w, h, 0, GL33.GL_RGBA, GL33.GL_UNSIGNED_BYTE, b.flip());
      GL33.glTexParameteri(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_MIN_FILTER, GL33.GL_LINEAR);
      GL33.glTexParameteri(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_MAG_FILTER, GL33.GL_LINEAR);
      int wrap = repeat ? GL33.GL_REPEAT : GL33.GL_CLAMP_TO_EDGE;
      GL33.glTexParameteri(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_WRAP_S, wrap);
      GL33.glTexParameteri(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_WRAP_T, wrap);
      return t;
   }

   void run(String[] args) throws Exception {
      GLFW.glfwInit();
      GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
      GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
      GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
      GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
      long window = GLFW.glfwCreateWindow(64, 64, "fog", 0, 0);
      GLFW.glfwMakeContextCurrent(window);
      GL.createCapabilities();
      Path dir = Path.of("src/main/resources/assets/hollow_crown/shaders/core");
      String head = "#version 150\n", vs = head + "in vec3 Position; in vec2 UV0; in vec4 Color; uniform mat4 ModelViewMat, ProjMat; out vec3 pos; out vec2 uv; out vec4 c;"
            + "void main(){gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);pos=Position;uv=UV0;c=Color;}";
      this.storm = program(Files.readString(dir.resolve("fog_inside.vsh")), Files.readString(dir.resolve("fog_inside.fsh")));
      this.tex = program(vs, head + "in vec2 uv; in vec4 c; uniform sampler2D Sampler0; out vec4 o; void main(){o=texture(Sampler0,uv)*c; if(o.a==0.0) discard;}");
      this.colour = program(vs, head + "in vec4 c; out vec4 o; void main(){if(c.a==0.0) discard; o=c;}");
      this.land = program(vs, head + "in vec3 pos; in vec4 c; uniform vec4 Fog; out vec4 o; void main(){float f=smoothstep(Fog.w*0.3,Fog.w,length(pos)); o=vec4(mix(c.rgb,Fog.rgb,f),1.0);}");
      this.noise = texture(FogInsideShapes.noise(), 256, 256, true);
      long t0 = System.nanoTime();
      this.atlas = texture(FogInsideShapes.atlas(), FogInsideShapes.ATLAS_W, FogInsideShapes.ATLAS_H, false);
      System.out.println("sprite picture " + (System.nanoTime() - t0) / 1000000 + " ms");
      this.fbo = GL33.glGenFramebuffers();
      int fbo = this.fbo, col = GL33.glGenRenderbuffers(), dep = GL33.glGenRenderbuffers();
      GL33.glBindFramebuffer(GL33.GL_FRAMEBUFFER, fbo);
      GL33.glBindRenderbuffer(GL33.GL_RENDERBUFFER, col);
      GL33.glRenderbufferStorage(GL33.GL_RENDERBUFFER, GL33.GL_RGBA8, W, H);
      GL33.glFramebufferRenderbuffer(GL33.GL_FRAMEBUFFER, GL33.GL_COLOR_ATTACHMENT0, GL33.GL_RENDERBUFFER, col);
      GL33.glBindRenderbuffer(GL33.GL_RENDERBUFFER, dep);
      GL33.glRenderbufferStorage(GL33.GL_RENDERBUFFER, GL33.GL_DEPTH_COMPONENT24, W, H);
      GL33.glFramebufferRenderbuffer(GL33.GL_FRAMEBUFFER, GL33.GL_DEPTH_ATTACHMENT, GL33.GL_RENDERBUFFER, dep);
      this.depthCopy = GL33.glGenTextures();
      GL33.glBindTexture(GL33.GL_TEXTURE_2D, this.depthCopy);
      GL33.glTexImage2D(GL33.GL_TEXTURE_2D, 0, GL33.GL_DEPTH_COMPONENT24, W, H, 0, GL33.GL_DEPTH_COMPONENT, GL33.GL_FLOAT, (ByteBuffer) null);
      GL33.glTexParameteri(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_MIN_FILTER, GL33.GL_NEAREST);
      GL33.glTexParameteri(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_MAG_FILTER, GL33.GL_NEAREST);
      this.copyFbo = GL33.glGenFramebuffers();
      GL33.glBindFramebuffer(GL33.GL_FRAMEBUFFER, this.copyFbo);
      GL33.glFramebufferTexture2D(GL33.GL_FRAMEBUFFER, GL33.GL_DEPTH_ATTACHMENT, GL33.GL_TEXTURE_2D, this.depthCopy, 0);
      GL33.glBindFramebuffer(GL33.GL_FRAMEBUFFER, fbo);
      GL33.glViewport(0, 0, W, H);
      GL33.glBindVertexArray(GL33.glGenVertexArrays());
      this.vbo = GL33.glGenBuffers();
      GL33.glBindBuffer(GL33.GL_ARRAY_BUFFER, this.vbo);
      for (int i = 0; i < 3; i++) {
         GL33.glEnableVertexAttribArray(i);
         GL33.glVertexAttribPointer(i, i == 0 ? 3 : i == 1 ? 2 : 4, GL33.GL_FLOAT, false, 36, i == 0 ? 0 : i == 1 ? 12 : 20);
      }
      new File(args[0]).mkdirs();
      for (int i = 1; i < args.length; i++) {
         this.shot(args[0], args[i].split(":"), args[i]);
      }
      GLFW.glfwDestroyWindow(window);
      GLFW.glfwTerminate();
   }

   void shot(String out, String[] a, String all) throws Exception {
      double deep = Double.parseDouble(a[1]), r = 3020 - deep, yaw = Math.toRadians(Double.parseDouble(a[2])), pitch = Math.toRadians(Double.parseDouble(a[3])), secs = Double.parseDouble(a[4]);
      float day = Float.parseFloat(a[5]);
      this.plain = all.contains(":plain");
      this.cx = r;
      this.cz = 0.5;
      this.cy = Terrain.height((int) r, 0) + 2.62;
      double dx = -Math.sin(yaw) * Math.cos(pitch), dy = -Math.sin(pitch), dz = Math.cos(yaw) * Math.cos(pitch);
      this.view.setLookAt(0, 0, 0, (float) dx, (float) dy, (float) dz, 0, 1, 0);
      this.proj.setPerspective((float) Math.toRadians(70), W / (float) H, 0.05F, 768);
      float r3 = (float) Math.max(0, Math.min(1, (3032 - r) / 15)), within = r3 * r3 * (3 - 2 * r3);
      this.s = new FogInsideStorm();
      double lead = 9;
      for (double t = 0; t < lead; t += 0.05) {
         this.s.step(0.05, this.cx, this.cy, this.cz, dx, dz, 0, day);
      }
      for (double t = 0; t < secs; t += 0.02) {
         this.s.step(0.02, this.cx, this.cy, this.cz, dx, dz, within, day);
      }
      float[] air = this.s.air();
      GL33.glDisable(GL33.GL_BLEND);
      GL33.glDepthMask(true);
      GL33.glEnable(GL33.GL_DEPTH_TEST);
      GL33.glDepthFunc(GL33.GL_LEQUAL);
      this.nofog = all.contains(":nofog");
      GL33.glClearColor(this.nofog ? 0.45F * day : air[0], this.nofog ? 0.62F * day : air[1], this.nofog ? 0.9F * day + 0.03F : air[2], 1);
      GL33.glClear(GL33.GL_COLOR_BUFFER_BIT | GL33.GL_DEPTH_BUFFER_BIT);
      Mesh m = new Mesh();
      float lit = 0.18F + 0.82F * day;
      for (int x = -64; x < 64; x++) {
         for (int z = -64; z < 64; z++) {
            int wx = (int) Math.floor(this.cx) + x, wz = z;
            double y = Terrain.height(wx, wz) + 1 - this.cy, px = wx - this.cx, pz = wz - this.cz;
            float g = (float) (0.42 + 0.16 * FogInsideShapes.hash(wx, wz, 1)) * lit;
            box(m, px, y - 6, pz, px + 1, y, pz + 1, g * 1.02F, g, g * 0.95F);
            if (FogInsideShapes.hash(wx, wz, 2) > 0.994) {
               box(m, px, y, pz, px + 1, y + 5, pz + 1, 0.22F * lit, 0.18F * lit, 0.15F * lit);
            }
         }
      }
      this.use(this.land, m, 0);
      GL33.glUniform4f(GL33.glGetUniformLocation(this.land, "Fog"), air[0], air[1], air[2], this.nofog ? 700 : FogInsideStorm.SIGHT);
      this.send(m);
      GL33.glEnable(GL33.GL_BLEND);
      GL33.glBlendFuncSeparate(GL33.GL_SRC_ALPHA, GL33.GL_ONE_MINUS_SRC_ALPHA, GL33.GL_ONE, GL33.GL_ZERO);
      GL33.glDepthMask(false);
      GL33.glBindFramebuffer(GL33.GL_DRAW_FRAMEBUFFER, this.copyFbo);
      GL33.glBlitFramebuffer(0, 0, W, H, 0, 0, W, H, GL33.GL_DEPTH_BUFFER_BIT, GL33.GL_NEAREST);
      GL33.glBindFramebuffer(GL33.GL_FRAMEBUFFER, this.fbo);
      GL33.glActiveTexture(GL33.GL_TEXTURE1);
      GL33.glBindTexture(GL33.GL_TEXTURE_2D, this.depthCopy);
      GL33.glActiveTexture(GL33.GL_TEXTURE0);
      long t0 = System.nanoTime();
      this.s.paint(this, this.cx, this.cy, this.cz, (x, z) -> Terrain.height((int) x, (int) z), 1, this.plain);
      long cpu = System.nanoTime() - t0;
      GL33.glFinish();
      System.out.println(a[0] + " painted in " + cpu / 1000 + " us of processor time, " + (System.nanoTime() - t0) / 1000 + " us in all");
      ByteBuffer px = BufferUtils.createByteBuffer(W * H * 4);
      GL33.glReadPixels(0, 0, W, H, GL33.GL_RGBA, GL33.GL_UNSIGNED_BYTE, px);
      BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
      for (int y = 0; y < H; y++) {
         for (int x = 0; x < W; x++) {
            int i = (y * W + x) * 4;
            img.setRGB(x, H - 1 - y, (px.get(i) & 255) << 16 | (px.get(i + 1) & 255) << 8 | px.get(i + 2) & 255);
         }
      }
      ImageIO.write(img, "png", new File(out, a[0] + ".png"));
      int e = GL33.glGetError();
      if (e != 0) {
         System.out.println("GL error " + e);
      }
   }

   static void box(Mesh m, double x0, double y0, double z0, double x1, double y1, double z1, float r, float g, float b) {
      double[][] c = {{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
      int[][] f = {{3, 2, 6, 7}, {0, 1, 2, 3}, {4, 5, 6, 7}, {0, 4, 7, 3}, {1, 5, 6, 2}};
      float[] shade = {1, 0.8F, 0.8F, 0.6F, 0.6F};
      for (int i = 0; i < 5; i++) {
         for (int k : f[i]) {
            m.add(c[k][0], c[k][1], c[k][2], 0, 0, r * shade[i], g * shade[i], b * shade[i], 1);
         }
      }
   }

   void use(int p, Mesh m, int texture) {
      GL33.glUseProgram(p);
      GL33.glUniformMatrix4fv(GL33.glGetUniformLocation(p, "ModelViewMat"), false, this.view.get(new float[16]));
      GL33.glUniformMatrix4fv(GL33.glGetUniformLocation(p, "ProjMat"), false, this.proj.get(new float[16]));
      GL33.glBindTexture(GL33.GL_TEXTURE_2D, texture);
   }

   void send(Mesh m) {
      FloatBuffer b = BufferUtils.createFloatBuffer(m.corners / 4 * 6 * 9);
      int[] order = {0, 1, 2, 2, 3, 0};
      for (int q = 0; q < m.corners / 4; q++) {
         for (int k : order) {
            b.put(m.v, (q * 4 + k) * 9, 9);
         }
      }
      GL33.glBufferData(GL33.GL_ARRAY_BUFFER, b.flip(), GL33.GL_STREAM_DRAW);
      GL33.glDrawArrays(GL33.GL_TRIANGLES, 0, m.corners / 4 * 6);
   }

   void uniforms(float mode) {
      int p = this.storm;
      GL33.glUniform1f(GL33.glGetUniformLocation(p, "Mode"), mode);
      GL33.glUniform1i(GL33.glGetUniformLocation(p, "Sampler1"), 1);
      GL33.glUniform1f(GL33.glGetUniformLocation(p, "Soft"), 1);
      GL33.glUniformMatrix4fv(GL33.glGetUniformLocation(p, "Inv"), false, new Matrix4f(this.proj).mul(this.view).invert().get(new float[16]));
      GL33.glUniform3f(GL33.glGetUniformLocation(p, "Cam"), FogInsideStorm.turn(this.cx), FogInsideStorm.turn(this.cy), FogInsideStorm.turn(this.cz));
      GL33.glUniform3f(GL33.glGetUniformLocation(p, "Drift"), FogInsideStorm.turn(this.s.driftX), FogInsideStorm.turn(this.s.driftY), FogInsideStorm.turn(this.s.driftZ));
      GL33.glUniform3fv(GL33.glGetUniformLocation(p, "Dark"), this.s.dark);
      GL33.glUniform3fv(GL33.glGetUniformLocation(p, "Light"), this.s.light);
      GL33.glUniform3f(GL33.glGetUniformLocation(p, "Flare"), (float) this.s.flareX, (float) this.s.flareZ, this.s.flare);
      GL33.glUniform1f(GL33.glGetUniformLocation(p, "Within"), this.s.within);
      GL33.glUniform1f(GL33.glGetUniformLocation(p, "Night"), 1 - this.s.day);
      GL33.glUniform1f(GL33.glGetUniformLocation(p, "Thick"), this.nofog ? FogInsideStorm.THICK : 0);
   }

   @Override
   public void sheet(float radius, float opacity, float floor, float ragged, int index) {
      Mesh m = new Mesh();
      if (this.plain) {
         this.s.dome(m, radius, opacity, index, this.cx, this.cy, this.cz);
         this.use(index == 0 ? this.colour : this.tex, m, this.atlas);
         this.send(m);
         return;
      }
      FogInsideStorm.box(m, 8);
      this.use(this.storm, m, this.noise);
      this.uniforms(0);
      GL33.glUniform4f(GL33.glGetUniformLocation(this.storm, "Sheet"), radius, opacity, floor, ragged);
      GL33.glUniform1f(GL33.glGetUniformLocation(this.storm, "Index"), index);
      this.send(m);
   }

   @Override
   public void shapes(Mesh m) {
      GL33.glDepthMask(true);
      if (this.plain) {
         this.s.haze(m);
         this.use(this.colour, m, 0);
      } else {
         this.use(this.storm, m, this.noise);
         this.uniforms(1);
      }
      GL33.glColorMask(false, false, false, false);
      this.send(m);
      GL33.glColorMask(true, true, true, true);
      GL33.glDepthMask(false);
      this.send(m);
   }

   @Override
   public void sprites(Mesh m) {
      this.use(this.plain ? this.tex : this.storm, m, this.atlas);
      if (!this.plain) {
         this.uniforms(2);
      }
      this.send(m);
   }

   @Override
   public void flakes(Mesh m) {
      this.use(this.colour, m, 0);
      this.send(m);
   }
}
