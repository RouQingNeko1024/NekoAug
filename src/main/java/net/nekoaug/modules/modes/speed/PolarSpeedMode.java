package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class PolarSpeedMode extends SpeedMode {
   public PolarSpeedMode(String str, Speed speed2) {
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
      if (RefSpeedUtil.isInLiquid() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder() || !RefSpeedUtil.moving()) {
         mc.getTimer().timerSpeed = 1.0F;
         return;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
         RefSpeedUtil.strafe(0.33);
         mc.getTimer().timerSpeed = 1.05F;
      } else if (mc.thePlayer.motionY < 0.0) {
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