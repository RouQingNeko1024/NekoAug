package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class AACHop5SpeedMode extends SpeedMode {
   public AACHop5SpeedMode(String str, Speed speed2) {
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
      if (!RefSpeedUtil.moving()
         || RefSpeedUtil.isInLiquid()
         || mc.thePlayer.isOnLadder()
         || mc.thePlayer.isRiding()) {
         return;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
         mc.getTimer().timerSpeed = 0.9385F;
         mc.thePlayer.speedInAir = 0.0201F;
      }
      if (mc.thePlayer.fallDistance < 2.5F) {
         if (mc.thePlayer.fallDistance > 0.7F) {
            if (mc.thePlayer.ticksExisted % 3 == 0) {
               mc.getTimer().timerSpeed = 1.925F;
            } else if (mc.thePlayer.fallDistance < 1.25F) {
               mc.getTimer().timerSpeed = 1.7975F;
            }
         }
         mc.thePlayer.speedInAir = 0.02F;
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