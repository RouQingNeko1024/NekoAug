package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.modules.movement.Fly;

public class Minemora1FlyMode extends FlyMode {
   public Minemora1FlyMode(String str, Fly fly2) {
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
      mc.thePlayer.motionY += 0.02F;
      if (mc.thePlayer.motionY < -0.16) {
         mc.thePlayer.motionY = 0.0;
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
