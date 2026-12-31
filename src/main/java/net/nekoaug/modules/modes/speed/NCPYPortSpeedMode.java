package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class NCPYPortSpeedMode extends SpeedMode {
   private int jumps = 0;

   public NCPYPortSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.jumps = 0;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.thePlayer.isOnLadder()
         || RefSpeedUtil.isInLiquid()
         || mc.thePlayer.isInWeb
         || !RefSpeedUtil.moving()
         || mc.thePlayer.isInWater()) {
         return;
      }
      if (this.jumps >= 4 && mc.thePlayer.onGround) {
         this.jumps = 0;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.motionY = this.jumps <= 1 ? 0.42 : 0.4;
         double radians = Math.toRadians((double)mc.thePlayer.rotationYaw);
         mc.thePlayer.motionX -= Math.sin(radians) * 0.2F;
         mc.thePlayer.motionZ += Math.cos(radians) * 0.2F;
         this.jumps++;
      } else if (this.jumps <= 1) {
         mc.thePlayer.motionY = -5.0;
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