package net.nekoaug.modules.modes.faststop;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventSafeWalk;
import net.nekoaug.modules.movement.FastStop;
import net.nekoaug.settings.SettingGroup;

public class UnlegitFastStopMode extends FastStopMode {
   public UnlegitFastStopMode(FastStop fastStop, SettingGroup doubleValue) {
      super(fastStop, doubleValue, "Unlegit");
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onUpdate() {
      if (this.isNotInLiquid()) {
         if (this.justStoppedMoving()) {
            if (this.isPlayerMoving()) {
               mc.thePlayer.motionX = 0.0;
               mc.thePlayer.motionZ = 0.0;
            }
         }
      }
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
   }

   @Override
   public void onSafeWalk(EventSafeWalk event) {
   }

}
