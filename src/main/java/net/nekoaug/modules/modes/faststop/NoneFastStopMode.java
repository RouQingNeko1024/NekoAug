package net.nekoaug.modules.modes.faststop;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.EventSafeWalk;
import net.nekoaug.modules.movement.FastStop;
import net.nekoaug.settings.SettingGroup;

public class NoneFastStopMode extends FastStopMode {
   public NoneFastStopMode(FastStop fastStop, SettingGroup doubleValue) {
      super(fastStop, doubleValue, "None");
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
   }
}
