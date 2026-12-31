package net.nekoaug.modules.modes.jesus;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventOrientCamera;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.events.listeners.OrientCameraListener;
import net.nekoaug.events.listeners.TickListener;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.rotation.RotationUtil;
import net.nekoaug.modules.movement.Jesus;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.SettingGroup;

public class IntaveNewJesusMode extends AbstractJesusMode implements TickListener, MoveInputListener, OrientCameraListener {
   public final BooleanValue hideSneakAnimation;

   public IntaveNewJesusMode(Jesus jesus, SettingGroup doubleValue) {
       super(jesus, doubleValue, "IntaveNew");
      this.hideSneakAnimation = (BooleanValue)new BooleanValue(this.parentModule, "HideSneakAnimation", true, this.modeSetting).withVisibility(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)40);
      this.toggleEventSubscription((byte)21);
      this.toggleEventSubscription((byte)24);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onTick2() {
      if (this.shouldApplyJesus()
         && mc.thePlayer.onGround
         && !mc.thePlayer.isCollidedHorizontally
         && mc.thePlayer.isInWater()
         && RotationUtil.isNearCardinalYaw((float)Math.toDegrees(MoveUtil.getDirection(mc.thePlayer.rotationYaw)))
         && MoveUtil.isMoving()
         && mc.thePlayer.hurtTime < 7) {
         mc.thePlayer.moveFlying(mc.thePlayer.moveStrafing, mc.thePlayer.moveForward, 0.0995F);
      }
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      if (this.shouldApplyJesus()
         && mc.thePlayer.isInWater()
         && mc.thePlayer.hurtTime < 7
         && RotationUtil.isNearCardinalYaw((float)Math.toDegrees(MoveUtil.getDirection(mc.thePlayer.rotationYaw)))
         && (event.getMoveForward() != 0.0F || event.getMoveStrafe() != 0.0F)) {
         event.setSneak(true);
         event.setSneakForwardMultiplier(0.6);
      }
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (this.shouldApplyJesus() && mc.thePlayer.isInWater() && this.hideSneakAnimation.getValue()) {
         event.setEyeHeight(1.62F);
      }
   }

}
