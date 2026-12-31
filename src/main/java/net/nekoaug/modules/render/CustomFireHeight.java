package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.SettingVisibilityCondition;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;

public class CustomFireHeight extends Module {
   public final BooleanValue removeFire;
   public final DoubleValue fireHeight;

   public CustomFireHeight() {
       super("CustomFireHeight", "EinstellbareFeureHöhe", new Color(235, 229, 52), Categorys.RENDER);
      this.removeFire = new BooleanValue(this, "RemoveFire", false);
      this.fireHeight = new DoubleValue(this, "FireHeight", -0.3, -0.7, 0.0, 2).visibleWhen(() -> this.isFireHeightVisible());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   private boolean isFireHeightVisible() {
      return !this.removeFire.getValue();
   }

}
