package net.nekoaug.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;

/**
 * Periodic + shutdown auto-save.
 *
 * Writes one complete snapshot (every auto-managed config file: module settings, toggled states,
 * keybinds, client settings) into nekoaug/configs/autosave.json, replacing the previous file.
 */
public final class AutoSaveManager {
   public static final AutoSaveManager INSTANCE = new AutoSaveManager();
   private static final String FILE_NAME = "autosave.json";
   private static final long INTERVAL_MS = 60000L;
   private final AtomicBoolean saving = new AtomicBoolean(false);
   private volatile long lastSaveAt;
   private volatile String lastStatus = "idle";
   private volatile int lastFileCount;
   private Thread worker;
   private boolean started;

   private AutoSaveManager() {
   }

   public static File configsDirectory() {
      // Prefer the version/game directory: the JVM working directory depends on how the launcher
      // started us, while mcDataDir is always <versions>/<profile>.
      try {
         Minecraft minecraft = Minecraft.getMinecraft();

         if (minecraft != null && minecraft.mcDataDir != null) {
            return new File(minecraft.mcDataDir, "nekoaug/configs");
         }
      } catch (Throwable throwable) {
         ;
      }

      return new File(JsonConfigFile.BASE_CONFIG_DIR, "configs");
   }

   public static File autosaveFile() {
      return new File(configsDirectory(), FILE_NAME);
   }

   public synchronized void start() {
      if (this.started) {
         return;
      }

      this.started = true;
      File dir = configsDirectory();

      if (!dir.exists() && !dir.mkdirs()) {
         System.out.println("[AutoSave] cannot create " + dir.getAbsolutePath());
      }

      this.worker = new Thread(new Runnable() {
         @Override
         public void run() {
            while (true) {
               try {
                  Thread.sleep(INTERVAL_MS);
               } catch (InterruptedException interruptedException) {
                  return;
               }

               AutoSaveManager.this.saveAsync("interval");
            }
         }
      }, "NekoAug-AutoSave");
      this.worker.setDaemon(true);
      this.worker.start();

      try {
         Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
               AutoSaveManager.this.saveBlocking("shutdown");
            }
         }, "NekoAug-AutoSave-Shutdown"));
      } catch (Throwable throwable) {
         System.out.println("[AutoSave] shutdown hook failed: " + throwable);
      }

      System.out.println("[AutoSave] started, target=" + autosaveFile().getAbsolutePath()
            + " interval=" + (INTERVAL_MS / 1000L) + "s");
   }

   /** Interval path: hop to the client thread, where settings are safe to read, then write. */
   public void saveAsync(final String reason) {
      Minecraft minecraft = Minecraft.getMinecraft();

      if (minecraft == null) {
         this.saveBlocking(reason);
         return;
      }

      minecraft.addScheduledTask(new Runnable() {
         @Override
         public void run() {
            AutoSaveManager.this.saveBlocking(reason);
         }
      });
   }

   public boolean saveBlocking(String reason) {
      if (!this.saving.compareAndSet(false, true)) {
         return false;
      }

      try {
         JsonElement snapshot = this.snapshot();

         if (snapshot == null) {
            this.lastStatus = "no config files";
            return false;
         }

         JsonFileStorageHandler handler = new JsonFileStorageHandler(null, null);
         File file = autosaveFile();
         handler.write(file, snapshot, GsonConstants.PRETTY_GSON);
         this.lastSaveAt = System.currentTimeMillis();
         this.lastStatus = "ok (" + reason + ")";
         System.out.println("[AutoSave] saved " + this.lastFileCount + " config sections -> "
               + file.getAbsolutePath() + " (" + reason + ")");
         return true;
      } catch (Throwable throwable) {
         this.lastStatus = "failed: " + throwable;
         System.out.println("[AutoSave] save failed (" + reason + "): " + throwable);
         return false;
      } finally {
         this.saving.set(false);
      }
   }

   /** Full config snapshot: every auto-managed file plus an explicit toggled/keybind index. */
   private JsonElement snapshot() {
      JsonObject root = new JsonObject();
      root.addProperty("savedAt", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(new Date()));
      root.addProperty("client", "NekoAug");
      root.addProperty("reason", this.lastStatus);
      JsonObject configs = new JsonObject();
      int count = 0;

      for (Object object : ConfigManager.CONFIG_FILES) {
         if (!(object instanceof JsonConfigFile)) {
            continue;
         }

         JsonConfigFile configFile = (JsonConfigFile)object;

         if (!configFile.isAutoManaged()) {
            continue;
         }

         try {
            JsonElement element = configFile.serialize();

            if (element != null) {
               configs.add(configFile.getName(), element);
               count++;
            }
         } catch (Throwable throwable) {
            System.out.println("[AutoSave] section " + configFile.getName() + " failed: " + throwable);
         }
      }

      this.lastFileCount = count;

      if (count == 0) {
         return null;
      }

      root.add("configs", configs);
      return root;
   }

   public long getLastSaveAt() {
      return this.lastSaveAt;
   }

   /**
    * Restores the snapshot written by the previous session. Runs after the regular config files are
    * loaded, so the autosave wins when the two disagree (the autosave is always the newest state).
    */
   public boolean restoreIfPresent() {
      File file = autosaveFile();

      if (!file.isFile()) {
         System.out.println("[AutoSave] no snapshot at " + file.getAbsolutePath());
         return false;
      }

      try {
         JsonElement root = new JsonFileStorageHandler(null, null)
               .read(file, GsonConstants.PRETTY_GSON, JsonObject.class);

         if (root == null || !root.isJsonObject()) {
            System.out.println("[AutoSave] snapshot is not a JSON object: " + file);
            return false;
         }

         JsonElement configs = root.getAsJsonObject().get("configs");

         if (configs == null || !configs.isJsonObject()) {
            System.out.println("[AutoSave] snapshot has no configs section");
            return false;
         }

         JsonObject sections = configs.getAsJsonObject();
         int restored = 0;

         for (Object key : sections.keySet()) {
            String name = String.valueOf(key);
            JsonElement section = sections.get(name);

            for (Object object : ConfigManager.CONFIG_FILES) {
               if (!(object instanceof JsonConfigFile)) {
                  continue;
               }

               JsonConfigFile configFile = (JsonConfigFile)object;

               if (!name.equals(configFile.getName())) {
                  continue;
               }

               try {
                  configFile.deserialize(section);
                  configFile.setCachedJson(section);
                  // Rewrite the regular config file too, otherwise a missing/deleted file stays
                  // missing even though the client runs on restored values.
                  configFile.save(true);
                  restored++;
               } catch (Throwable throwable) {
                  System.out.println("[AutoSave] restore " + name + " failed: " + throwable);
               }

               break;
            }
         }

         System.out.println("[AutoSave] restored " + restored + "/" + sections.size()
               + " sections from " + file.getAbsolutePath());
         return restored > 0;
      } catch (Throwable throwable) {
         System.out.println("[AutoSave] restore failed: " + throwable);
         return false;
      }
   }

   public String getLastStatus() {
      return this.lastStatus;
   }

   public int getLastFileCount() {
      return this.lastFileCount;
   }
}
