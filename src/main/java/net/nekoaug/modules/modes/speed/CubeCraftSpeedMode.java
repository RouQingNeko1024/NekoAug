package net.nekoaug.modules.modes.speed;

import net.nekoaug.ClientManagers;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.modules.movement.Speed;

public class CubeCraftSpeedMode extends SpeedMode {
   public CubeCraftSpeedMode(String str, Speed speed2) {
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
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (MoveUtil.isMoving() && ClientManagers.moduleManager.killAura.target == null && !ClientManagers.moduleManager.longJump.isToggled()) {
         if (mc.thePlayer.isUsingItem()) {
            if (mc.thePlayer.isBlocking()) {
               mc.getTimer().timerSpeed = 1.23F;
            } else if (mc.getTimer().timerSpeed > 1.0F) {
               mc.getTimer().timerSpeed = 1.0F;
            }
         } else {
            mc.getTimer().timerSpeed = 1.23F;
         }
      } else if (mc.getTimer().timerSpeed > 1.0F) {
         mc.getTimer().timerSpeed = 1.0F;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
