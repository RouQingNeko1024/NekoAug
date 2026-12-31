package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.modules.movement.Fly;

public class Minemora2FlyMode extends FlyMode {
   public Minemora2FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer.motionY > 0.0) {
         mc.thePlayer.motionY += 0.02F;
      }

      if (mc.thePlayer.ticksExisted % 4 == 0 && mc.thePlayer.motionY < 0.0) {
         mc.thePlayer.motionY = 0.02;
         mc.getTimer().timerSpeed = 0.6F;
      } else {
         mc.getTimer().timerSpeed = 0.8F;
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
