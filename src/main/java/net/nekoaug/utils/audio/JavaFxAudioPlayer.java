package net.nekoaug.utils.audio;

import net.nekoaug.NekoAug;
import net.nekoaug.utils.file.ClientFileUtil;

/** FCL and non-FX JREs must be able to load the menu without resolving JavaFX. */
public class JavaFxAudioPlayer {
   private static final Class<?> CLIP = findClip();
   private Object audioClip;

   private static Class<?> findClip() {
      try {
         return Class.forName("javafx.scene.media.AudioClip");
      } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
         System.err.println("[NekoAug] JavaFX unavailable; optional media disabled");
         return null;
      }
   }

   public void playResource(String path, boolean overwrite) {
      if (CLIP == null) return;
      if (path.startsWith("assets/nekoaug/")) path = path.substring("assets/nekoaug/".length());
      int slash = path.lastIndexOf('/');
      String dir = NekoAug.getInstance().getName().toLowerCase() + "/temp/musicplayer/"
            + path.substring(0, slash + 1).replace("/", "");
      ClientFileUtil.extractResource("assets/nekoaug/" + path, dir, overwrite);
      playFile(ClientFileUtil.WORKING_DIR + dir + "/" + path.substring(slash + 1));
   }

   public void playFile(String path) {
      if (CLIP == null) return;
      try {
         audioClip = CLIP.getConstructor(String.class).newInstance(ClientFileUtil.toFileUri(path));
         invoke("play", null, null);
      } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
         audioClip = null;
         System.err.println("[NekoAug] Cannot play media: " + ex);
      }
   }

   private Object invoke(String name, Class<?> type, Object value) {
      if (audioClip == null) return null;
      try {
         return type == null ? CLIP.getMethod(name).invoke(audioClip) : CLIP.getMethod(name, type).invoke(audioClip, value);
      } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
         audioClip = null;
         return null;
      }
   }

   public void playResource(String path) { playResource(path, false); }
   public void stop() { invoke("stop", null, null); }
   public boolean isPlaying() { return Boolean.TRUE.equals(invoke("isPlaying", null, null)); }
   public void setCycleCount(int count) { invoke("setCycleCount", int.class, count); }
   public void setVolume(double volume) { invoke("setVolume", double.class, volume); }
}
