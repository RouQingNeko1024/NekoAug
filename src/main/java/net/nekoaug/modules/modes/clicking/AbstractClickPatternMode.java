package net.nekoaug.modules.modes.clicking;

import net.minecraft.util.MovingObjectPosition;
import net.nekoaug.events.EventClick;
import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.SettingGroup;

public abstract class AbstractClickPatternMode extends AbstractSubMode {

   public AbstractClickPatternMode(Module module, SettingGroup doubleValue, String str) {
      super(module, doubleValue, str);
   }

   public abstract int computeClicks(EventClick event);

   public abstract void onTick2();

   public boolean simulatesMousePress() {
      return false;
   }

   public boolean isNotLookingAtEntity() {
      return mc.objectMouseOver == null || mc.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY;
   }

   public Module getParentModule() {
      return this.parentModule;
   }



}
