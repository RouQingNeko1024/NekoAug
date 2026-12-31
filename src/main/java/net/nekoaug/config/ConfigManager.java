package net.nekoaug.config;

import net.nekoaug.settings.Setting;
import java.util.ArrayList;

public class ConfigManager {
   public static final ArrayList CONFIG_FILES = new ArrayList();
   public final ModuleSettingsConfigSection moduleSettingsConfig;
   public final AccountConfigStorage accountConfig;
   public final ProxyConfigStorage proxyConfig;
   public final ClientSettingsConfigFile clientSettingsConfig;
   public final ModuleConfigStorage moduleConfigStorage;
   private static Setting[] cachedSettings;

   static {
      setCachedSettings(new Setting[1]);
   }

   public ConfigManager() {
      super();
      this.moduleSettingsConfig = new ModuleSettingsConfigSection();
      this.moduleConfigStorage = new ModuleConfigStorage();
      this.proxyConfig = new ProxyConfigStorage();
      this.accountConfig = new AccountConfigStorage();
      this.clientSettingsConfig = new ClientSettingsConfigFile();
   }

   public void loadAll() {
      ((java.util.List<JsonConfigFile>)CONFIG_FILES).forEach((JsonConfigFile jsonConfigFile) -> {
         if (jsonConfigFile.isAutoManaged()) {
            jsonConfigFile.load();
         }
      });

      // The branded title is part of the client's identity, so a stored config
      // that disabled WindowManager must not leave the plain vanilla title up:
      // re-enable it once every setting has been read back.
      try {
         net.nekoaug.NekoAug.getInstance().getModuleManager().windowManager.setToggled(true);
      } catch (Throwable throwable) {
         // Module manager may not be ready yet during very early loads.
      }
   }

   public void saveAll() {
      ((java.util.List<JsonConfigFile>)CONFIG_FILES).forEach((JsonConfigFile jsonConfigFile) -> saveConfigFile(jsonConfigFile));
   }

   private static void saveConfigFile(JsonConfigFile jsonConfigFile) {
      if (jsonConfigFile.isAutoManaged()) {
         jsonConfigFile.save();
      }
   }

   public void snapshotAll() {
      ((java.util.List<JsonConfigFile>)CONFIG_FILES).forEach((JsonConfigFile jsonConfigFile) -> snapshotConfigFile(jsonConfigFile));
   }

   private static void snapshotConfigFile(JsonConfigFile jsonConfigFile) {
      if (jsonConfigFile.isAutoManaged()) {
         jsonConfigFile.captureSnapshot();
      }
   }

   public static void setCachedSettings(Setting[] settings) {
      cachedSettings = settings;
   }

   public static Setting[] getCachedSettings() {
      return cachedSettings;
   }
}
