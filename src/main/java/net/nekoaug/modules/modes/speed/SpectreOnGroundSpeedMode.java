package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class SpectreOnGroundSpeedMode extends SpeedMode {
   private int speedUp = 0;

   public SpectreOnGroundSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.speedUp = 0;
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
      if (!RefSpeedUtil.moving() || mc.thePlayer.movementInput.jump) {
         return;
      }
      if (this.speedUp >= 10) {
         if (mc.thePlayer.onGround) {
            mc.thePlayer.motionX = 0.0;
            mc.thePlayer.motionZ = 0.0;
            this.speedUp = 0;
         }
         return;
      }
      if (mc.thePlayer.onGround && mc.gameSettings.keyBindForward.isKeyDown()) {
         double radians = Math.toRadians((double)mc.thePlayer.rotationYaw);
         mc.thePlayer.motionX -= Math.sin(radians) * 0.145F;
         mc.thePlayer.motionZ += Math.cos(radians) * 0.145F;
         event.setX(mc.thePlayer.motionX);
         event.setY(0.005);
         event.setZ(mc.thePlayer.motionZ);
         this.speedUp++;
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}