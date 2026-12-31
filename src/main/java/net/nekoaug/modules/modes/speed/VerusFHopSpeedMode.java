package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class VerusFHopSpeedMode extends SpeedMode {
   public VerusFHopSpeedMode(String str, Speed speed2) {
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
      boolean diagonal = mc.thePlayer.movementInput.moveForward != 0.0F && mc.thePlayer.movementInput.moveStrafe != 0.0F;
      if (mc.thePlayer.onGround) {
         RefSpeedUtil.strafe(diagonal ? 0.4825 : 0.535);
         mc.thePlayer.jump();
      } else {
         RefSpeedUtil.strafe(diagonal ? 0.334 : 0.3345);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}