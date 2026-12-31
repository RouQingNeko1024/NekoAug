package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;
import net.nekoaug.utils.world.BlockUtil;

public class MatrixHopSpeedMode extends SpeedMode {
   public MatrixHopSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }

      if (RefSpeedUtil.isInLiquid() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         return;
      }

      if (this.speed.matrixLowHop.getValue()) {
         mc.thePlayer.jumpMovementFactor = 0.026F;
      }

      if (RefSpeedUtil.moving()) {
         if (mc.thePlayer.onGround) {
            double currentSpeed = RefSpeedUtil.horizontalSpeed();
            RefSpeedUtil.strafe(!BlockUtil.isScaffoldActiveAndValid() ? currentSpeed + this.speed.extraGroundBoost.getValue() : currentSpeed);
            mc.thePlayer.motionY = 0.42 - (this.speed.matrixLowHop.getValue() ? 3.48E-3 : 0.0);
         } else if (!BlockUtil.isScaffoldActiveAndValid() && RefSpeedUtil.horizontalSpeed() < 0.19) {
            RefSpeedUtil.strafe();
         }

         if (mc.thePlayer.fallDistance <= 0.4F && mc.thePlayer.moveStrafing == 0.0F) {
            mc.thePlayer.speedInAir = 0.02035F;
         } else {
            mc.thePlayer.speedInAir = 0.02F;
         }
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
