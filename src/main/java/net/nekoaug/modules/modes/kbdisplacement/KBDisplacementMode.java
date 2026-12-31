package net.nekoaug.modules.modes.kbdisplacement;

import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.combat.KBDisplacement;
import net.nekoaug.settings.SettingGroup;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

public abstract class KBDisplacementMode extends AbstractSubMode {

   public KBDisplacementMode(KBDisplacement kbDisplacement, SettingGroup doubleValue, String str) {
      super(kbDisplacement, doubleValue, str);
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

   public abstract Float computeDisplacementYaw(EntityLivingBase entity, Vec3 vec);



}
