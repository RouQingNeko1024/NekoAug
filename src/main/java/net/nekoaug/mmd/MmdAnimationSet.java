package net.nekoaug.mmd;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import net.nekoaug.mmd.core.animation.VmdAnimation;
import net.nekoaug.mmd.core.io.VmdParser;

/**
 * Lazily loads the default action animations (idle / walk / sprint / sneak / swim / ...) from a
 * directory, keyed by the VMD file name without extension.
 *
 * <p>Loading is deferred until an action is actually requested so start-up only pays for the
 * animations the player really uses.
 */
public final class MmdAnimationSet {
   private final File directory;
   private final Map<String, VmdAnimation> loaded = new HashMap<String, VmdAnimation>();
   private final Map<String, File> files = new HashMap<String, File>();

   public MmdAnimationSet(File directory) {
      this.directory = directory;
      this.scan();
   }

   private void scan() {
      if (this.directory == null || !this.directory.isDirectory()) {
         return;
      }

      File[] children = this.directory.listFiles();

      if (children == null) {
         return;
      }

      for (int i = 0; i < children.length; i++) {
         File child = children[i];

         if (!child.isFile()) {
            continue;
         }

         String name = child.getName();
         int dot = name.lastIndexOf('.');

         if (dot <= 0) {
            continue;
         }

         if (!name.substring(dot + 1).equalsIgnoreCase("vmd")) {
            continue;
         }

         this.files.put(name.substring(0, dot), child);
      }
   }

   public File getDirectory() {
      return this.directory;
   }

   public int size() {
      return this.files.size();
   }

   public boolean has(String action) {
      return this.files.containsKey(action);
   }

   /** Returns the parsed animation for an action, or null when the file is missing or unreadable. */
   public VmdAnimation get(String action) {
      VmdAnimation cached = this.loaded.get(action);

      if (cached != null) {
         return cached;
      }

      File file = this.files.get(action);

      if (file == null && action != null) {
         for (String key : this.files.keySet()) {
            if (key.equalsIgnoreCase(action)) {
               file = this.files.get(key);
               break;
            }
         }
      }

      if (file == null) {
         return null;
      }

      try {
         VmdAnimation animation = new VmdParser().parse(file);
         this.loaded.put(action, animation);
         System.out.println("[MMD] default animation loaded: " + action + " ("
               + animation.boneKeyframes.size() + " bone tracks)");
         return animation;
      } catch (Throwable throwable) {
         System.out.println("[MMD] default animation failed: " + action + " " + throwable);
         return null;
      }
   }
}
