package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;
import net.nekoaug.utils.MoveUtil;

public class Matrix2SpeedMode extends SpeedMode {
   public Matrix2SpeedMode(String str, Speed speed2) {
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
      if (!MoveUtil.isMoving()) {
         mc.getTimer().timerSpeed = 1.0F;
         return;
      }
      if (mc.thePlayer.isAirBorne && mc.thePlayer.fallDistance > 1.215F) {
         mc.getTimer().timerSpeed = 1.0F;
         return;
      }
      if (mc.thePlayer.onGround) {
         MoveUtil.setSpeed2(0.0F);
         mc.thePlayer.jump();
         if (mc.thePlayer.motionY > 0.0) {
            mc.getTimer().timerSpeed = 1.0953F;
         }
      } else if (mc.thePlayer.motionY < 0.0) {
         mc.getTimer().timerSpeed = 0.9185F;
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
