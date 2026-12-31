package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.modules.modes.AbstractSubMode;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.SettingGroup;

public abstract class AbstractLongJumpMode extends AbstractSubMode implements MoveInputListener {

   public AbstractLongJumpMode(LongJump longJump, SettingGroup doubleValue, String str) {
      super(longJump, doubleValue, str);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)21);
   }

   @Override
   public void onMoveInput3(EventMoveInput event) {
      event.setMoveForward(1.0F);
   }



}
