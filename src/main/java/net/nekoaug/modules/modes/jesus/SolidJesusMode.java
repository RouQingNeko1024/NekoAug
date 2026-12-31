package net.nekoaug.modules.modes.jesus;

import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.modules.movement.Jesus;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;

public class SolidJesusMode extends AbstractJesusMode {
   public final BooleanValue userWaterBlockBounds;

   public SolidJesusMode(Jesus jesus, SettingGroup doubleValue) {
       super(jesus, doubleValue, "Solid");
      this.userWaterBlockBounds = (BooleanValue)new BooleanValue(this.parentModule, "UserWaterBlockBounds", false, this.modeSetting).withVisibility(() -> this.isSelected());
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

}
