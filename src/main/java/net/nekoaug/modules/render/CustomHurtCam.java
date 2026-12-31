package net.nekoaug.modules.render;

import java.awt.Color;
import net.nekoaug.modules.Categorys;
import net.nekoaug.modules.Module;
import net.nekoaug.settings.BooleanValue;
import net.nekoaug.settings.DoubleValue;

public class CustomHurtCam extends Module {
   private final BooleanValue removeHurtCamAtDeath;
   private final DoubleValue strength;

   public CustomHurtCam() {
       super("CustomHurtCam", "GegenSchmerzKamera", new Color(245, 162, 54), Categorys.RENDER);
      this.removeHurtCamAtDeath = new BooleanValue(this, "RemoveHurtCamAtDeath", true);
      this.strength = new DoubleValue(this, "Strength", 0.0, -35.0, 35.0, 1);
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void updateEventSubscriptions() {
   }

   public boolean shouldRemoveHurtCamAtDeath() {
      return this.removeHurtCamAtDeath.getValue() && this.isToggled();
   }

   public float getHurtCamStrength() {
      return !this.isToggled() ? 14.0F : (float)this.strength.getValue();
   }

}
