package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class FrameSpeedMode extends SpeedMode {
   private int motionTicks = 0;
   private boolean move = false;
   private int tickTimer = 0;

   public FrameSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.motionTicks = 0;
      this.move = false;
      this.tickTimer = 0;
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
      if (RefSpeedUtil.moving()) {
         double speed = 4.25;
         if (mc.thePlayer.onGround) {
            mc.thePlayer.jump();
            if (this.motionTicks == 1) {
               this.tickTimer = 0;
               if (this.move) {
                  mc.thePlayer.motionX = 0.0;
                  mc.thePlayer.motionZ = 0.0;
                  this.move = false;
               }
               this.motionTicks = 0;
            } else {
               this.motionTicks = 1;
            }
         } else if (!this.move && this.motionTicks == 1 && this.tickTimer >= 5) {
            mc.thePlayer.motionX *= speed;
            mc.thePlayer.motionZ *= speed;
            this.move = true;
         }
         if (!mc.thePlayer.onGround) {
            RefSpeedUtil.strafe();
         }
         this.tickTimer++;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}