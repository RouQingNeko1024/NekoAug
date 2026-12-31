package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.EventUpdate;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;

public class IgnoreNoWebMode extends AbstractNoWebMode {
   public IgnoreNoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
      super(noWeb, doubleValue, "Ignore");
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onUpdate(EventUpdate event) {
   }

   @Override
   public void updateEventSubscriptions() {
   }
}
