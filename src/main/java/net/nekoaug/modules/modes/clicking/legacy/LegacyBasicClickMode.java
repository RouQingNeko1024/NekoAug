package net.nekoaug.modules.modes.clicking.legacy;

import net.nekoaug.settings.RandomizedRangeSettings;
import java.util.function.BiFunction;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.TimeHelper;
import net.minecraft.entity.EntityLivingBase;

public class LegacyBasicClickMode extends AbstractLegacyClickMode {
   private final RandomizedRangeSettings basicDelay;
   private final TimeHelper timeHelper;

   public LegacyBasicClickMode(Module module, SettingGroup doubleValue) {
       super(module, doubleValue, "Basic");
      this.basicDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(this.parentModule, "BasicDelay", 50.0, 100.0, 0.0, 400.0, 0, this.modeSetting).withDisplayNamePrefix("Delay");
      this.timeHelper = new TimeHelper();
   }

   @Override
   public int computeClicks(EntityLivingBase entity) {
      boolean flag = this.timeHelper.reached2((long)this.basicDelay.getLastIntValue());
      if (flag) {
         this.timeHelper.reset();
      }

      return flag ? 1 : 0;
   }

   @Override
   public void onClickPerformed(EntityLivingBase entity) {
      this.basicDelay.nextValue();
   }

   @Override
   public void onTickUpdate(long l) {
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
      return (obj, obj2) -> new LegacyBasicClickMode((Module)obj, (SettingGroup)obj2);
   }

}
