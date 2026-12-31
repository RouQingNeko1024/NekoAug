package net.nekoaug.modules.modes.targetesp;

import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.render.TargetESP;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.entity.EntityLivingBase;

public abstract class AbstractTargetEspMode extends AbstractSubMode {

   public AbstractTargetEspMode(TargetESP targetESP, SettingGroup doubleValue, String str) {
      super(targetESP, doubleValue, str);
   }

   public abstract void renderTargetEsp(EntityLivingBase entity);




}
