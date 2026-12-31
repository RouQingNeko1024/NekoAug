package net.nekoaug.modules.modes.velocity;

import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;

public class PushVelocityHurtTimeEntry {
   private final DoubleValue pushMotionSetting;
   private final BooleanValue pushOnGroundSetting;
   public final PushVelocityMode pushVelocityMode;

   public PushVelocityHurtTimeEntry(PushVelocityMode pushVelocityMode2, DoubleValue stringValue, BooleanValue booleanValue) {
      this.pushVelocityMode = pushVelocityMode2;
      this.pushMotionSetting = stringValue;
      this.pushOnGroundSetting = booleanValue;
   }

   public double getPushMotionFactor() {
      return this.pushMotionSetting.getValue() / 100.0;
   }

   public boolean shouldSpoofOnGround() {
      return this.pushOnGroundSetting.getValue();
   }
}
