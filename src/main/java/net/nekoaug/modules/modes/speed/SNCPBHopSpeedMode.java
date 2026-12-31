package net.nekoaug.modules.modes.speed;

import net.minecraft.util.MovementInput;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class SNCPBHopSpeedMode extends SpeedMode {
   private int level = 1;
   private double moveSpeed = 0.2873;
   private double lastDist = 0.0;
   private int timerDelay = 0;

   public SNCPBHopSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      mc.getTimer().timerSpeed = 1.0F;
      this.lastDist = 0.0;
      this.moveSpeed = 0.0;
      this.level = 4;
   }

   @Override
   public void onDisable() {
      mc.getTimer().timerSpeed = 1.0F;
      this.moveSpeed = RefSpeedUtil.baseSpeed();
      this.level = 0;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      double xDist = mc.thePlayer.posX - mc.thePlayer.prevPosX;
      double zDist = mc.thePlayer.posZ - mc.thePlayer.prevPosZ;
      this.lastDist = Math.sqrt(xDist * xDist + zDist * zDist);
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      double base = RefSpeedUtil.baseSpeed();
      this.timerDelay = RefSpeedUtil.updateBHopTimer(this.timerDelay);
      if (mc.thePlayer.onGround && RefSpeedUtil.moving()) {
         this.level = 2;
      }
      if (RefSpeedUtil.roundedBHopValue(mc.thePlayer.posY - (double)(int)mc.thePlayer.posY) == RefSpeedUtil.roundedBHopValue(0.138)) {
         mc.thePlayer.motionY -= 0.08;
         event.setY(event.getY() - 0.09316090325960147);
         mc.thePlayer.posY -= 0.09316090325960147;
      }
      if (this.level == 1 && RefSpeedUtil.moving()) {
         this.level = 2;
         this.moveSpeed = 1.35 * base - 0.01;
      } else if (this.level == 2) {
         this.level = 3;
         mc.thePlayer.motionY = 0.399399995803833;
         event.setY(0.399399995803833);
         this.moveSpeed *= 2.149;
      } else if (this.level == 3) {
         this.level = 4;
         double difference = 0.66 * (this.lastDist - base);
         this.moveSpeed = this.lastDist - difference;
      } else if (this.level == 88) {
         this.moveSpeed = base;
         this.lastDist = 0.0;
         this.level = 89;
      } else if (this.level == 89) {
         if (!mc.theWorld.getCollidingBoundingBoxes(
               mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(0.0, mc.thePlayer.motionY, 0.0)
            ).isEmpty()
            || mc.thePlayer.isCollidedVertically) {
            this.level = 1;
         }
         this.lastDist = 0.0;
         this.moveSpeed = base;
         return;
      } else {
         if (!mc.theWorld.getCollidingBoundingBoxes(
               mc.thePlayer, mc.thePlayer.getEntityBoundingBox().offset(0.0, mc.thePlayer.motionY, 0.0)
            ).isEmpty()
            || mc.thePlayer.isCollidedVertically) {
            this.moveSpeed = base;
            this.lastDist = 0.0;
            this.level = 88;
            return;
         }
         this.moveSpeed = this.lastDist - this.lastDist / 159.0;
      }
      this.moveSpeed = Math.max(this.moveSpeed, base);
      MovementInput input = mc.thePlayer.movementInput;
      RefSpeedUtil.applyBHopDirection(
         event, this.moveSpeed, input.moveForward, input.moveStrafe, mc.thePlayer.rotationYaw
      );
      mc.thePlayer.stepHeight = 0.6F;
      if (!RefSpeedUtil.moving()) {
         event.setX(0.0);
         event.setZ(0.0);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}