package net.nekoaug.modules.modes.faststop;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventSafeWalk;
import net.nekoaug.modules.movement.FastStop;
import net.nekoaug.settings.SettingGroup;

public class UnlegitEdgeFastStopMode extends FastStopMode {
   private boolean safeWalkActive = false;

   public UnlegitEdgeFastStopMode(FastStop fastStop, SettingGroup doubleValue) {
      super(fastStop, doubleValue, "UnlegitEdge");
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
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
   }

   @Override
   public void onSafeWalk(EventSafeWalk event) {
      if (this.isPlayerMoving()) {
         if (this.justStoppedMoving()) {
            this.safeWalkActive = true;
         }

         if (this.safeWalkActive) {
            event.setSafeWalk(true);
         }
      } else {
         this.safeWalkActive = false;
      }
   }

}
