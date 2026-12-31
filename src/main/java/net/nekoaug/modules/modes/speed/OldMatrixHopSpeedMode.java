package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class OldMatrixHopSpeedMode extends SpeedMode {
   public OldMatrixHopSpeedMode(String str, Speed speed2) {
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
      if (RefSpeedUtil.moving()) {
         if (mc.thePlayer.onGround) {
            mc.thePlayer.jump();
            mc.thePlayer.speedInAir = 0.02098F;
            mc.getTimer().timerSpeed = 1.055F;
         } else {
            RefSpeedUtil.strafe();
         }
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