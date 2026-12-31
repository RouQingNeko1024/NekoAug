package net.nekoaug.modules.modes.fly;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.modules.movement.Fly;

public class Verus1FlyMode extends FlyMode {
   private double lastJumpY;

   public Verus1FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer.onGround) {
         this.lastJumpY = mc.thePlayer.posY;
         mc.thePlayer.jump();
      }

      if (mc.thePlayer.posY > this.lastJumpY + 0.76F) {
         if (mc.thePlayer.movementInput.moveForward > 0.0F) {
            MoveUtil.setMotionWithOffset(0.35, 45.0, MoveUtil.getMovementYaw());
         }

         mc.thePlayer.motionY = 0.42F;
         this.lastJumpY = mc.thePlayer.posY;
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
