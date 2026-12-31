package net.nekoaug;

import net.nekoaug.modules.ModuleRegistry;
import net.nekoaug.settings.SettingManager;
import net.nekoaug.utils.rotation.RotationController;
import net.nekoaug.modules.ModuleManager;

public class ClientManagers {
   public static ModuleManager moduleManager;
   public static ModuleRegistry moduleRegistry;
   public static SettingManager settingManager;
   public static RotationController rotationController;

   public static void init() {
      rotationController = NekoAug.getInstance().getRotationController();
      settingManager = NekoAug.getInstance().getSettingManager();
      moduleManager = NekoAug.getInstance().getModuleManager();
      moduleRegistry = NekoAug.getInstance().getModuleRegistry();
   }



   static {
      rotationController = NekoAug.getInstance().getRotationController();
      settingManager = NekoAug.getInstance().getSettingManager();
      moduleManager = NekoAug.getInstance().getModuleManager();
      moduleRegistry = NekoAug.getInstance().getModuleRegistry();
   }
}
