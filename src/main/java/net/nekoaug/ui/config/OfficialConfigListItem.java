package net.nekoaug.ui.config;



import net.nekoaug.NekoAug;
import net.nekoaug.config.ConfigManager;
public class OfficialConfigListItem extends AbstractConfigListItem {

   public OfficialConfigListItem(String str, String str2, String str3, String str4, boolean flag) {
       super(str, str2, str3, str4, flag);
   }

   @Override
   public void loadConfig() {
      NekoAug.getInstance().getConfigManager().snapshotAll();
   }
}
