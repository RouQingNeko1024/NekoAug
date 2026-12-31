package net.nekoaug.modules.modes.speed;

import java.util.Random;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class SpartanYPortSpeedMode extends SpeedMode {
   private final Random random = new Random();
   private int airMoves = 0;

   public SpartanYPortSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.airMoves = 0;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.gameSettings.keyBindForward.isKeyDown()) {
         if (mc.thePlayer.onGround) {
            mc.thePlayer.jump();
            this.airMoves = 0;
         } else {
            mc.getTimer().timerSpeed = 1.08F;
            if (this.airMoves >= 3) {
               mc.thePlayer.jumpMovementFactor = 0.0275F;
            }
            if (this.airMoves >= 4 && this.airMoves % 2 == 0) {
               mc.thePlayer.motionY = -0.32 - this.random.nextDouble() * 0.009;
               mc.thePlayer.jumpMovementFactor = 0.0238F;
            }
            this.airMoves++;
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}