package net.nekoaug.modules.modes.jesus;

import net.nekoaug.events.EventMoveInput;
import net.nekoaug.events.listeners.MoveInputListener;
import net.nekoaug.modules.movement.Jesus;
import net.nekoaug.settings.SettingGroup;

public class DolphinJesusMode extends AbstractJesusMode implements MoveInputListener {
   public DolphinJesusMode(Jesus jesus, SettingGroup doubleValue) {
      super(jesus, doubleValue, "Dolphin");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)21);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public void onMoveInput3(EventMoveInput event) {
      if ((mc.thePlayer.isInWater() || mc.thePlayer.isInLava()) && !mc.gameSettings.keyBindSneak.isKeyDown()) {
         event.setJump(true);
      }
   }

}
