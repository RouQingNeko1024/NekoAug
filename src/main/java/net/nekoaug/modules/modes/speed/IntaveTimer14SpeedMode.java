package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class IntaveTimer14SpeedMode extends SpeedMode {
   public IntaveTimer14SpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      mc.getTimer().timerSpeed = 1.0F;
      if (!RefSpeedUtil.moving() || RefSpeedUtil.isInLiquid() || mc.thePlayer.isOnLadder() || mc.thePlayer.isRiding()) {
         return;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
      } else if (mc.thePlayer.fallDistance <= 0.1F) {
         mc.getTimer().timerSpeed = 1.7F;
      } else if (mc.thePlayer.fallDistance < 1.3F) {
         mc.getTimer().timerSpeed = 0.8F;
      } else {
         mc.getTimer().timerSpeed = 1.0F;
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
}