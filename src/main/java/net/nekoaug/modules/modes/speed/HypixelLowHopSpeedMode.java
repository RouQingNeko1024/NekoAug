package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMove;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class HypixelLowHopSpeedMode extends SpeedMode {
   public HypixelLowHopSpeedMode(String str, Speed speed2) {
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
      if (!RefSpeedUtil.moving() || mc.thePlayer.fallDistance > 1.2F) {
         return;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
         RefSpeedUtil.strafe();
         return;
      }

      switch (mc.thePlayer.airTicks) {
         case 1:
            RefSpeedUtil.strafe();
            break;
         case 4:
            mc.thePlayer.motionY -= 0.03;
            break;
         case 5:
            mc.thePlayer.motionY -= 0.1905189780583944;
            break;
         case 6:
            mc.thePlayer.motionY *= 1.01;
            break;
         case 7:
            mc.thePlayer.motionY /= 1.5;
            break;
      }

      if (mc.thePlayer.airTicks >= 7) {
         RefSpeedUtil.strafe(Math.max(RefSpeedUtil.horizontalSpeed(), 0.281), 0.7F);
      }
      if (mc.thePlayer.hurtTime == 9) {
         RefSpeedUtil.strafe();
      }
      if (RefSpeedUtil.moveSpeedAmplifier() == 2) {
         int airTicks = mc.thePlayer.airTicks;
         if (airTicks == 1 || airTicks == 2 || airTicks == 5 || airTicks == 6 || airTicks == 8) {
            mc.thePlayer.motionX *= 1.2;
            mc.thePlayer.motionZ *= 1.2;
         }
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

   @Override
   public void onJumpMove(EventMove event) {
      if (mc.thePlayer == null || !RefSpeedUtil.moving()) {
         return;
      }
      double atLeast = 0.281 + 0.13 * (double)RefSpeedUtil.moveSpeedAmplifier();
      RefSpeedUtil.strafe(Math.max(RefSpeedUtil.horizontalSpeed(), atLeast));
   }
}