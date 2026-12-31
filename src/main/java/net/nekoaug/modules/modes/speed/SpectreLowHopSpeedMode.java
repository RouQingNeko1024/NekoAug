package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class SpectreLowHopSpeedMode extends SpeedMode {
   public SpectreLowHopSpeedMode(String str, Speed speed2) {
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
      if (!RefSpeedUtil.moving() || mc.thePlayer.movementInput.jump) {
         return;
      }
      if (mc.thePlayer.onGround) {
         RefSpeedUtil.strafe(1.1);
         mc.thePlayer.motionY = 0.15;
         return;
      }
      RefSpeedUtil.strafe();
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}