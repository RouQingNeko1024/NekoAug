package net.nekoaug.modules.modes.velocity;

import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.combat.Velocity;
import net.nekoaug.settings.SettingGroup;

public abstract class VelocityMode extends AbstractSubMode {

   public VelocityMode(Velocity velocity, SettingGroup doubleValue, String str) {
      super(velocity, doubleValue, str);
   }

   public boolean canApplyVelocity() {
      return mc.thePlayer == null
         ? false
         : (!((Velocity)this.parentModule).notWhileSPressed.getValue() || !((Velocity)this.parentModule).movingBackward) && (!mc.thePlayer.isBurning() || !((Velocity)this.parentModule).ignoreFire.getValue());
   }



}
