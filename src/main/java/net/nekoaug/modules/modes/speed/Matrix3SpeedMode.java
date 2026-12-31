package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;
import net.nekoaug.utils.MoveUtil;

public class Matrix3SpeedMode extends SpeedMode {
   public Matrix3SpeedMode(String str, Speed speed2) {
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
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }

   @Override
   public void onJumpMove(EventMove event) {
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (mc.thePlayer == null) {
         return;
      }
      if (!MoveUtil.isMoving()) {
         return;
      }
      if (mc.thePlayer.onGround) {
         MoveUtil.setSpeed2((float)MoveUtil.getSpeed());
         if (this.speed.autoJump.getValue()) {
            mc.thePlayer.jump();
         }
      }
      double speed = Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
      if (speed > 0.2 && mc.thePlayer.isCollidedHorizontally) {
         MoveUtil.setSpeed2(0.2F);
      }
      if (mc.thePlayer.hurtTime <= 0) {
         mc.thePlayer.motionY -= 0.0032;
      }
   }
}
