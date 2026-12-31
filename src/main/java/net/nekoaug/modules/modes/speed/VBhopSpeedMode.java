package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.modules.movement.Speed;

public class VBhopSpeedMode extends SpeedMode {
   public VBhopSpeedMode(String str, Speed speed2) {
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
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (this.isMovingOnGround()) {
         mc.thePlayer.motionY = (double)mc.thePlayer.getJumpUpwardsMotion() * this.speed.height.getValue();
         if (this.speed.strafe.getValue()) {
            MoveUtil.strafe();
         }
      } else if (this.isMoving()) {
         MoveUtil.setSpeed((float)(0.1 * this.speed.vanillaSpeed.getValue()), this.speed.strafe.getValue());
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
