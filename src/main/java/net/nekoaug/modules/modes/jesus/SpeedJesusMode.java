package net.nekoaug.modules.modes.jesus;

import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.modules.movement.Jesus;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.settings.DoubleValue;

public class SpeedJesusMode extends AbstractJesusMode implements TickListener {
   private final DoubleValue speedSpeed;
   private final BooleanValue speedModifyMotionY;

   public SpeedJesusMode(Jesus jesus, SettingGroup doubleValue) {
       super(jesus, doubleValue, "Speed");
      this.speedSpeed = new DoubleValue(this.parentModule, "SpeedSpeed", 1.0, 0.0, 20.0, 2, this.modeSetting).named("Speed").visibleWhen(() -> this.isSelected());
      this.speedModifyMotionY = (BooleanValue)((BooleanValue)new BooleanValue(this.parentModule, "SpeedModifyMotionY", true, this.modeSetting).withDisplayName("ModifyMotionY")).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onTick2() {
      if (this.shouldApplyJesus()) {
         if (mc.thePlayer.isInWater()) {
            if (!mc.gameSettings.keyBindJump.isKeyDown() && !mc.gameSettings.keyBindSneak.isKeyDown() && this.speedModifyMotionY.getValue()) {
               mc.thePlayer.motionY = 0.0;
            }

            mc.thePlayer.moveFlying(mc.thePlayer.moveStrafing, mc.thePlayer.moveForward, (float)(this.speedSpeed.getValue() / 100.0));
         }
      }
   }

}
