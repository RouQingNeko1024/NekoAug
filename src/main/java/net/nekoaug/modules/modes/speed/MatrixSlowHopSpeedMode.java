package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class MatrixSlowHopSpeedMode extends SpeedMode {
   public MatrixSlowHopSpeedMode(String str, Speed speed2) {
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
      if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         return;
      }
      if (RefSpeedUtil.moving()) {
         if (!mc.thePlayer.onGround && mc.thePlayer.fallDistance > 2.0F) {
            mc.getTimer().timerSpeed = 1.0F;
            return;
         }
         if (mc.thePlayer.onGround) {
            mc.thePlayer.motionY = 0.42 - 3.48E-3;
            mc.getTimer().timerSpeed = 0.5195F;
            RefSpeedUtil.strafe(RefSpeedUtil.horizontalSpeed() + 0.2);
         } else {
            mc.getTimer().timerSpeed = 1.0973F;
         }
         mc.thePlayer.speedInAir = mc.thePlayer.fallDistance <= 0.4F && mc.thePlayer.moveStrafing == 0.0F ? 0.02035F : 0.02F;
      } else {
         mc.getTimer().timerSpeed = 1.0F;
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