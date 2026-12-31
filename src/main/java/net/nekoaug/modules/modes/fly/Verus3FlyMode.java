package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMotion;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.modules.movement.Fly;

public class Verus3FlyMode extends GroundCollisionFlyMode {
   public Verus3FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.collisionFloorY = mc.thePlayer.posY - 0.5;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (MoveUtil.isMoving() && !mc.thePlayer.onGround) {
         MoveUtil.addMotion(0.0083, true);
      }

      MoveUtil.strafe();
   }
}
