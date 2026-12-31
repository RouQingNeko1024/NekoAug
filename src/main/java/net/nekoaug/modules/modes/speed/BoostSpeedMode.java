package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class BoostSpeedMode extends SpeedMode {
   private int motionDelay = 0;
   private float ground = 0.0F;

   public BoostSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.motionDelay = 0;
      this.ground = 0.0F;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.thePlayer == null) {
         return;
      }
      double speed = 3.1981;
      double offset = 4.69;
      boolean shouldOffset = true;

      if (mc.theWorld != null
         && !mc.theWorld.getCollidingBoundingBoxes(
               mc.thePlayer,
               mc.thePlayer.getEntityBoundingBox().offset(mc.thePlayer.motionX / offset, 0.0, mc.thePlayer.motionZ / offset)
            ).isEmpty()) {
         shouldOffset = false;
      }

      if (mc.thePlayer.onGround && this.ground < 1.0F) {
         this.ground += 0.2F;
      }
      if (!mc.thePlayer.onGround) {
         this.ground = 0.0F;
      }

      if (this.ground == 1.0F && this.shouldSpeedUp()) {
         if (!mc.thePlayer.isSprinting()) {
            offset += 0.8;
         }
         if (mc.thePlayer.moveStrafing != 0.0F) {
            speed -= 0.1;
            offset += 0.5;
         }
         if (mc.thePlayer.isInWater()) {
            speed -= 0.1;
         }

         this.motionDelay++;
         switch (this.motionDelay) {
            case 1:
               mc.thePlayer.motionX *= speed;
               mc.thePlayer.motionZ *= speed;
               break;
            case 2:
               mc.thePlayer.motionX /= 1.458;
               mc.thePlayer.motionZ /= 1.458;
               break;
            case 4:
               if (shouldOffset) {
                  mc.thePlayer.setPosition(
                     mc.thePlayer.posX + mc.thePlayer.motionX / offset,
                     mc.thePlayer.posY,
                     mc.thePlayer.posZ + mc.thePlayer.motionZ / offset
                  );
               }
               this.motionDelay = 0;
         }
      }
   }

   private boolean shouldSpeedUp() {
      return !mc.thePlayer.isInLava()
         && !mc.thePlayer.isInWater()
         && !mc.thePlayer.isOnLadder()
         && !mc.thePlayer.isSneaking()
         && RefSpeedUtil.moving();
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}