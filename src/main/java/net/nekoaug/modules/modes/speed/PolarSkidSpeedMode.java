package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class PolarSkidSpeedMode extends SpeedMode {
   private int polarTick = 0;

   public PolarSkidSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.polarTick = 0;
   }

   @Override
   public void onDisable() {
      this.polarTick = 0;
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
      if (mc.thePlayer.motionY <= -0.1) {
         this.polarTick++;
         if (this.polarTick % 2 == 0) {
            mc.thePlayer.motionY = -0.1;
         } else {
            mc.thePlayer.motionY = -0.16;
         }
         mc.thePlayer.jumpMovementFactor = 0.0265F;
      } else {
         this.polarTick = 0;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
