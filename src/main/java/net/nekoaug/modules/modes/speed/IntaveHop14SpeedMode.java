package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class IntaveHop14SpeedMode extends SpeedMode {
   private static final float BOOST_CONSTANT = 0.003F;

   public IntaveHop14SpeedMode(String str, Speed speed2) {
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
      if (!RefSpeedUtil.moving() || RefSpeedUtil.isInLiquid() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         return;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.motionY = 0.42F - 1.7E-14F;
         if (mc.thePlayer.isSprinting()) {
            RefSpeedUtil.strafe(RefSpeedUtil.horizontalSpeed(), 0.29F);
         }
         mc.getTimer().timerSpeed = 0.5F;
      } else {
         mc.getTimer().timerSpeed = 1.09F;
      }
      if (mc.thePlayer.motionY > 0.003 && mc.thePlayer.isSprinting()) {
         mc.thePlayer.motionX *= 1.0F + BOOST_CONSTANT;
         mc.thePlayer.motionZ *= 1.0F + BOOST_CONSTANT;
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