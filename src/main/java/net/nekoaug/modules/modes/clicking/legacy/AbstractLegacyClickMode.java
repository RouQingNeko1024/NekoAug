package net.nekoaug.modules.modes.clicking.legacy;

import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.entity.EntityLivingBase;

public abstract class AbstractLegacyClickMode extends AbstractSubMode {

   public AbstractLegacyClickMode(Module module, SettingGroup doubleValue, String str) {
      super(module, doubleValue, str);
   }

   public abstract int computeClicks(EntityLivingBase entity);

   public abstract void onClickPerformed(EntityLivingBase entity);

   public abstract void onTickUpdate(long l);




}
