package net.nekoaug.modules.misc;

import net.nekoaug.settings.MultiOptionSetting;
import net.nekoaug.settings.SelectableOption;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.SettingGroup;

public class DisablerOutgoingPacketCancelSetting extends MultiOptionSetting {
   public final Disabler disabler;

   public DisablerOutgoingPacketCancelSetting(Disabler disabler2, Module module, String str, SelectableOption[] selectableOptions, SettingGroup doubleValue) {
       super(module, str, selectableOptions, doubleValue);
       this.disabler = disabler2;
   }

   @Override
   public String getDisplayName() {
      return "PacketsToCancel";
   }
}
