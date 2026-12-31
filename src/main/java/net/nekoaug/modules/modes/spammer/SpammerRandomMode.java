package net.nekoaug.modules.modes.spammer;

import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.fun.Spammer;
import net.nekoaug.settings.SettingGroup;

public abstract class SpammerRandomMode extends AbstractSubMode {

   public SpammerRandomMode(Spammer spammer, SettingGroup doubleValue, String str) {
      super(spammer, doubleValue, str);
   }

   public abstract String generateRandomSuffix();



}
