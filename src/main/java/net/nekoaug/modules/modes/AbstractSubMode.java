package net.nekoaug.modules.modes;

import net.nekoaug.config.NamedConfigComponent;
import net.nekoaug.events.EventManager;
import java.util.function.Supplier;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.interfaces.MC;

public abstract class AbstractSubMode implements MC, NamedConfigComponent {
   private boolean enabled;
   private Supplier visibilitySupplier;
   private final String name;
   public final Module parentModule;
   public final SettingGroup modeSetting;

   public void setEnabled(boolean flag) {
      if (this.enabled != flag) {
         this.updateEventSubscriptions();
         if (this.isEnabled()) {
            this.onDisable();
         } else {
            this.onEnable();
         }
      }

      this.enabled = flag;
   }

   public void setVisibilitySupplier(Supplier supplier) {
      this.visibilitySupplier = supplier;
   }

   public void toggleEventSubscription(int n, int n2) {
      if (this.isEnabled()) {
         EventManager.getEventBus().unsubscribe(n, this);
      } else {
         EventManager.getEventBus().subscribe(n, this, n2);
      }
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public abstract void updateEventSubscriptions();

   public AbstractSubMode(Module module, SettingGroup doubleValue, String str) {
      this.modeSetting = doubleValue;
      this.name = str;
      this.parentModule = module;
   }

   public String getName() {
      return this.name;
   }

   public void toggleEventSubscription(int n) {
      this.toggleEventSubscription(n, (byte)0);
   }

   public abstract void onDisable();

   public abstract void onEnable();

   public boolean isSelected() {
      return this.visibilitySupplier != null && (Boolean)this.visibilitySupplier.get();
   }



}
