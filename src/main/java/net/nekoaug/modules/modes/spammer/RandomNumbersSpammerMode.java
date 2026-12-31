package net.nekoaug.modules.modes.spammer;

import net.nekoaug.utils.math.DefaultRandomGenerator;
import java.util.function.BiFunction;
import net.nekoaug.modules.fun.Spammer;
import net.nekoaug.settings.SettingGroup;

public class RandomNumbersSpammerMode extends SpammerRandomMode {

   public RandomNumbersSpammerMode(Spammer spammer, SettingGroup doubleValue) {
      super(spammer, doubleValue, "RandomNumbers");
   }

   @Override
   public String generateRandomSuffix() {
      return String.valueOf(DefaultRandomGenerator.instance.nextLong2(1000000000L, 100000000000000L));
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new RandomNumbersSpammerMode((Spammer)obj, (SettingGroup)obj2);
   }

}
