package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;

public class NoneNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public NoneNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "None");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onUpdate2() {
      mc.thePlayer.isInWeb = false;
   }
}