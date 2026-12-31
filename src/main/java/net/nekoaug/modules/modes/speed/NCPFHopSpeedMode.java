package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class NCPFHopSpeedMode extends SpeedMode {
   public NCPFHopSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      mc.getTimer().timerSpeed = 1.0866F;
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         mc.thePlayer.speedInAir = 0.02F;
      }

      mc.getTimer().timerSpeed = 1.0F;
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }

      if (RefSpeedUtil.moving()) {
         if (mc.thePlayer.onGround) {
            mc.thePlayer.jump();
            mc.thePlayer.motionX *= 1.01;
            mc.thePlayer.motionZ *= 1.01;
            mc.thePlayer.speedInAir = 0.0223F;
         }

         mc.thePlayer.motionY -= 0.00099999;
         RefSpeedUtil.strafe();
      } else {
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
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
