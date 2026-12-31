package net.nekoaug.font;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.awt.Font;
import java.awt.FontFormatException;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

public class DynamicFontUtil extends CustomFontUtil {
   private File fontFile;
   private String resourcePath;
   private final Int2ObjectMap sizedFontCache;
   private int currentFontSize;

   public DynamicFontUtil(String str, String str2, int n) {
       super(str, FontManager.loadFontResource(str2, n));
      this.sizedFontCache = new Int2ObjectOpenHashMap();
      this.currentFontSize = this.awtFont.getSize();
      this.resourcePath = str2;
      this.preloadFontSizes(Integer.MAX_VALUE);
   }

   public DynamicFontUtil(String str, File file, int n, int n2) {
       super(str, FontManager.loadFontFile(file, n), n2);
      this.sizedFontCache = new Int2ObjectOpenHashMap();
      this.currentFontSize = this.awtFont.getSize();
      this.fontFile = file;
      CompletableFuture.runAsync(() -> this.preloadFileFontsAsync(n2));
   }

   private void preloadFileFontsAsync(int n) {
      this.preloadFontSizes(n);
   }

   /**
    * Sizes are built on demand by {@link #setFontSize(int)}; the old eager warm-up
    * created one UnicodeFont atlas for every point size from 16 to 79 (and did so on a
    * ForkJoinPool thread, i.e. without a current GL context) which cost seconds of
    * startup time and a lot of VRAM for sizes that are never used. Kept as a no-op so
    * the constructor contract stays unchanged.
    */
   private void preloadFontSizes(int n) {
   }

   public void setFontSize(int n) {
      if (n != this.currentFontSize) {
         UnicodeFontRenderer unicodeFontRenderer2 = (UnicodeFontRenderer)this.sizedFontCache.get(n);
         if (unicodeFontRenderer2 != null) {
            this.unicodeFontRenderer = unicodeFontRenderer2;
         } else {
            Font font;
            if (this.fontFile != null) {
               font = FontManager.loadFontFile(this.fontFile, n);
            } else {
               font = FontManager.loadFontResource(this.resourcePath, n);
            }

            if (this.scaleOverride == Integer.MAX_VALUE) {
               this.unicodeFontRenderer = new UnicodeFontRenderer(font);
            } else {
               this.unicodeFontRenderer = new UnicodeFontRenderer(font, (float)this.scaleOverride);
            }
         }

         this.awtFont = this.unicodeFontRenderer.getAwtFont();
         String str = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqurstuvwxyz1234567890";
         this.fontHeight = (float)this.unicodeFontRenderer.getStringHeight(str);
         this.currentFontSize = this.awtFont.getSize();
      }
   }

   public DynamicFontUtil(String str, String str2, int n, int n2) {
       super(str, FontManager.loadFontResource(str2, n), n2);
      this.sizedFontCache = new Int2ObjectOpenHashMap();
      this.currentFontSize = this.awtFont.getSize();
      this.resourcePath = str2;
      CompletableFuture.runAsync(() -> this.preloadResourceFontsAsync(n2));
   }

   private void preloadResourceFontsAsync(int n) {
      this.preloadFontSizes(n);
   }

}
