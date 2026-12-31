package net.nekoaug.mmd;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

/**
 * Loads PMX textures straight into GL from the model directory.
 *
 * <p>Model archives in the wild reference textures with every separator and casing imaginable
 * ({@code tex\\face.png}, {@code ./tex/face.png}, {@code TeX/FACE.PNG}), and some ship the folder
 * under a different name than the reference. Resolution therefore degrades gracefully: exact path,
 * normalised path, case-insensitive walk, then a basename lookup anywhere under the model folder.
 * Every attempt is appended to {@code logs/nekoaug-mmd.log} so a broken model can be diagnosed
 * without a debugger.
 */
public final class MmdTextureCache {
   private static final Map<String, Integer> GL_CACHE = new HashMap<String, Integer>();
   private static final Map<String, String> DIR_INDEX = new HashMap<String, String>();
   private static final List<String> DIAGNOSTICS = new ArrayList<String>();
   private static final SimpleDateFormat STAMP = new SimpleDateFormat("HH:mm:ss");
   private static int counter;

   private MmdTextureCache() {
   }

   private static void diag(String message) {
      String line = STAMP.format(new Date()) + " " + message;
      System.out.println("[MMD] " + message);

      synchronized (DIAGNOSTICS) {
         DIAGNOSTICS.add(line);
      }
   }

   /** Writes the collected texture diagnostics next to the other game logs. */
   public static void flushDiagnostics() {
      List<String> copy;

      synchronized (DIAGNOSTICS) {
         if (DIAGNOSTICS.isEmpty()) {
            return;
         }

         copy = new ArrayList<String>(DIAGNOSTICS);
         DIAGNOSTICS.clear();
      }

      try {
         Minecraft minecraft = Minecraft.getMinecraft();
         File logs = minecraft == null || minecraft.mcDataDir == null
               ? new File("logs")
               : new File(minecraft.mcDataDir, "logs");
         logs.mkdirs();
         File target = new File(logs, "nekoaug-mmd.log");
         PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(target, true), "UTF-8"));
         writer.println("---- " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + " ----");

         for (String line : copy) {
            writer.println(line);
         }

         writer.close();
      } catch (Throwable throwable) {
         ;
      }
   }

   private static String normalise(String path) {
      String value = path.trim().replace('\\', '/');

      while (value.startsWith("./")) {
         value = value.substring(2);
      }

      if (value.startsWith("/")) {
         value = value.substring(1);
      }

      return value;
   }

   /** Case-insensitive directory walk, so TeX/FACE.PNG matches tex/face.png. */
   private static File walk(File baseDir, String relative) {
      File current = baseDir;
      String[] parts = relative.split("/");

      for (int i = 0; i < parts.length; i++) {
         String part = parts[i];

         if (part.isEmpty() || part.equals(".")) {
            continue;
         }

         if (part.equals("..")) {
            current = current.getParentFile();
            continue;
         }

         File exact = new File(current, part);

         if (exact.exists()) {
            current = exact;
            continue;
         }

         File[] children = current.listFiles();

         if (children == null) {
            return null;
         }

         File match = null;

         for (int c = 0; c < children.length; c++) {
            if (children[c].getName().equalsIgnoreCase(part)) {
               match = children[c];
               break;
            }
         }

         if (match == null) {
            return null;
         }

         current = match;
      }

      return current;
   }

   /** Last resort: find a file with the same name anywhere under the model folder. */
   private static File searchByName(File baseDir, String relative) {
      String key = baseDir.getAbsolutePath();
      String indexed;

      synchronized (DIR_INDEX) {
         indexed = DIR_INDEX.get(key);
      }

      if (indexed == null) {
         StringBuilder builder = new StringBuilder();
         collect(baseDir, builder, 0);
         indexed = builder.toString();

         synchronized (DIR_INDEX) {
            DIR_INDEX.put(key, indexed);
         }
      }

      String base = new File(relative).getName().toLowerCase(Locale.ROOT);
      String[] entries = indexed.split("\n");

      for (int i = 0; i < entries.length; i++) {
         if (entries[i].isEmpty()) {
            continue;
         }

         File file = new File(entries[i]);

         if (file.getName().toLowerCase(Locale.ROOT).equals(base)) {
            return file;
         }
      }

      return null;
   }

   private static void collect(File dir, StringBuilder builder, int depth) {
      if (dir == null || depth > 4) {
         return;
      }

      File[] children = dir.listFiles();

      if (children == null) {
         return;
      }

      for (int i = 0; i < children.length; i++) {
         if (children[i].isDirectory()) {
            collect(children[i], builder, depth + 1);
         } else {
            builder.append(children[i].getAbsolutePath()).append('\n');
         }
      }
   }

   public static File resolve(File baseDir, String path) {
      if (path == null || path.trim().isEmpty()) {
         return null;
      }

      String relative = normalise(path);
      File direct = new File(relative);

      if (direct.isAbsolute()) {
         return direct.isFile() ? direct : null;
      }

      if (baseDir == null) {
         return null;
      }

      File candidate = new File(baseDir, relative);

      if (candidate.isFile()) {
         return candidate;
      }

      File walked = walk(baseDir, relative);

      if (walked != null && walked.isFile()) {
         diag("texture resolved by walk: " + relative + " -> " + walked.getAbsolutePath());
         return walked;
      }

      File byName = searchByName(baseDir, relative);

      if (byName != null) {
         diag("texture resolved by name: " + relative + " -> " + byName.getAbsolutePath());
         return byName;
      }

      diag("texture NOT FOUND: " + relative + " under " + baseDir.getAbsolutePath());
      return null;
   }

   /** Magenta/black checker used when a texture cannot be resolved, so failures are obvious. */
   private static int checkerTexture() {
      Integer cached = GL_CACHE.get("<checker>");

      if (cached != null) {
         return cached.intValue();
      }

      int size = 16;
      ByteBuffer buffer = ByteBuffer.allocateDirect(size * size * 4);

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            boolean magenta = (x / 4 + y / 4) % 2 == 0;
            buffer.put((byte)(magenta ? 255 : 0));
            buffer.put((byte)0);
            buffer.put((byte)(magenta ? 255 : 0));
            buffer.put((byte)255);
         }
      }

      buffer.flip();
      int id = GL11.glGenTextures();
      GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
      GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
      GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, size, size, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
      GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
      GL_CACHE.put("<checker>", Integer.valueOf(id));
      return id;
   }

   /**
    * Raw GL texture id straight from the model directory, bypassing the resource pipeline.
    * Must be called on the render thread.
    */
   public static int glId(File baseDir, String path) {
      File file = resolve(baseDir, path);

      if (file == null) {
         return checkerTexture();
      }

      String key = file.getAbsolutePath();
      Integer cached = GL_CACHE.get(key);

      if (cached != null && cached.intValue() > 0) {
         if (isTextureValid(cached.intValue())) {
            return cached.intValue();
         }

         GL_CACHE.remove(key);
         diag("texture lost (context changed), re-uploading: " + key);
      }

      int textureId = 0;

      try {
         BufferedImage image = ImageIO.read(file);

         if (image == null) {
            diag("texture undecodable: " + key);
            return checkerTexture();
         }

         int width = image.getWidth();
         int height = image.getHeight();
         int[] pixels = new int[width * height];
         image.getRGB(0, 0, width, height, pixels, 0, width);
         ByteBuffer buffer = ByteBuffer.allocateDirect(width * height * 4);

         for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            buffer.put((byte)(p >> 16 & 255));
            buffer.put((byte)(p >> 8 & 255));
            buffer.put((byte)(p & 255));
            buffer.put((byte)(p >>> 24));
         }

         buffer.flip();
         textureId = GL11.glGenTextures();
         GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
         GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
         GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, width, height, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
         GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
         diag("texture loaded: " + file.getName() + " -> " + textureId + " (" + width + "x" + height + ")");
         GL_CACHE.put(key, Integer.valueOf(textureId));
         return textureId;
      } catch (Throwable throwable) {
         diag("texture failed: " + key + " (" + throwable + ")");
         return checkerTexture();
      }
   }

   public static void clear() {
      for (Integer id : GL_CACHE.values()) {
         if (id.intValue() > 0) {
            GL11.glDeleteTextures(id.intValue());
         }
      }

      GL_CACHE.clear();

      synchronized (DIR_INDEX) {
         DIR_INDEX.clear();
      }
   }
   /** A cached id can become stale when the GL context is recreated (window resize/fullscreen). */
   private static boolean isTextureValid(int textureId) {
      try {
         return textureId > 0 && GL11.glIsTexture(textureId);
      } catch (Throwable throwable) {
         return false;
      }
   }

}
